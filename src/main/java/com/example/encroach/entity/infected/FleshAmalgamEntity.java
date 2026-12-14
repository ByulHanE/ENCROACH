package com.example.encroach.entity.infected;

import com.example.encroach.effect.MyceliumEffect;
import com.example.encroach.entity.infected.ai.InfectedChaseGoal;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * 응집체 (오리지널): 살점 다섯 개가 녹아 붙어 생긴 거대한 살덩이. 심장 다섯 개가 제각각 뛰고, 눈은 없음.
 *  - 느리지만 단단하고 세게 침 (짓눌러 때리기)
 *  - 채찍 촉수: 3~7칸 거리의 사냥감을 촉수 두 가닥으로 후려쳐 자기 쪽으로 끌어당김 (4초마다), 균사 침투 확률
 *  - 근처(4칸)의 살점을 빨아들여 체력을 크게 회복, 평소에도 천천히 재생
 *  - 죽으면 다시 살점 3개로 흩어짐 (다른 살점과 다시 모이면 또 응집체가 됨)
 */
public class FleshAmalgamEntity extends Monster implements com.example.encroach.entity.infected.ai.InfectedChaseGoal.Hooks {
    private float aggroAnim, aggroAnimO, lashAnim, lashAnimO;
    private int lashCooldown, lashWindup, absorbTimer;

    public FleshAmalgamEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 20;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 60.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new InfectedChaseGoal(this, 1.2, 1.0, 0.85, 12.0, 4.0) {
            @Override protected int attackInterval() { return 30; }
        });
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7) { @Override public boolean canUse() { return waitAt == null && super.canUse(); } });
        boolean aiOn; try { aiOn = com.example.encroach.AiConfig.ENABLED.get(); } catch (Throwable e) { aiOn = true; }
        if (!aiOn) {                                                                         // 공통 AI 를 끄면 예전처럼 눈으로 찾음
            this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0F));
            this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
            this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false, InfectedHumanEntity::isPrey));
        }
        // 4단계 Q-029: 눈 없음 — 진동으로만 대상을 정함 (vibrationTick)
    }

    /** 살점들이 녹아 붙어 막 생겨났을 때: 잠깐 부풀어 오르며 울부짖음 */
    public void formFromChunks() {
        this.playSound(SoundEvents.WARDEN_ROAR, 1.2F, 1.4F);
        this.lashCooldown = 40;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            aggroAnimO = aggroAnim; lashAnimO = lashAnim;
            aggroAnim += ((this.isAggressive() ? 1.0F : 0.0F) - aggroAnim) * 0.15F;
            lashAnim = Math.max(0.0F, lashAnim - 0.06F);
            if (this.random.nextInt(6) == 0) {
                this.level().addParticle(ParticleTypes.CRIMSON_SPORE, this.getRandomX(0.8), this.getRandomY(), this.getRandomZ(0.8), 0, 0, 0);
            }
            return;
        }
        if (this.tickCount % 20 == 0) this.playSound(SoundEvents.WARDEN_HEARTBEAT, 0.8F, 0.8F + this.random.nextFloat() * 0.3F);
        if (this.tickCount % 40 == 0 && this.getHealth() < this.getMaxHealth()) this.heal(1.0F);     // 천천히 재생
        if (++absorbTimer >= 40) { absorbTimer = 0; absorb(); }
        if (com.example.encroach.AiConfig.ENABLED.get()) { vibrationTick(); feedTick(); }
        tickLash();
    }

    // ================================================================ 4단계 AI: 진동 감지 (Q-029) · 살점 흡수 우선 · 포기 없음
    private final java.util.Map<Integer, double[]> lastSeen = new java.util.HashMap<>();   // 사람 id → [x, z, 땅에 있었나]
    private net.minecraft.world.phys.Vec3 vibAt, waitAt; private long vibT;
    private FleshChunkEntity feeding;
    /** 걷기 · 달리기 · 착지 = 진동 (웅크려 걷기 · 제자리는 0). 폭발 진동은 공통 소리 체계(폭발만 12칸)로 받음 */
    private void vibrationTick() {
        long now = this.level().getGameTime();
        if (this.tickCount % 5 == 0) {
            double R = com.example.encroach.AiConfig.AM_VIBRATION.get(), mv = com.example.encroach.AiConfig.AM_MOVE_MIN.get() * 5;
            LivingEntity best = null; double bd = Double.MAX_VALUE;
            java.util.Set<Integer> live = new java.util.HashSet<>();
            for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(R), InfectedHumanEntity::isPrey)) {
                if (e instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
                live.add(e.getId());
                double[] l = lastSeen.get(e.getId());
                boolean ground = e.onGround();
                lastSeen.put(e.getId(), new double[]{e.getX(), e.getZ(), ground ? 1 : 0});
                if (l == null || e.distanceTo(this) > R) continue;
                double moved = Math.hypot(e.getX() - l[0], e.getZ() - l[1]);
                boolean landed = ground && l[2] == 0;
                boolean step = ground && !e.isCrouching() && moved >= mv;
                if (!landed && !step) continue;
                double d = e.distanceToSqr(this);
                if (d < bd) { bd = d; best = e; }
            }
            lastSeen.keySet().retainAll(live);
            if (best != null) {
                vibAt = best.position(); vibT = now; waitAt = null;
                if (this.getTarget() != best && (this.getTarget() == null || best.distanceTo(this) < this.getTarget().distanceTo(this) - 2)) {
                    var md = com.example.encroach.ai.EncroachAi.mind(this); md.pendingReason = "진동 감지";
                    com.example.encroach.ai.EncroachAi.forceTarget(this, best);
                }
            }
        }
        LivingEntity t = this.getTarget();
        if (t != null && vibT > 0 && now - vibT > com.example.encroach.AiConfig.AM_LOSE.get() && this.getLastHurtByMob() != t) {   // 진동이 끊김 → 위치를 잃음
            var md = com.example.encroach.ai.EncroachAi.mind(this); md.pendingReason = "진동 끊김 — 마지막 진동 자리에서 기다림";
            waitAt = vibAt; this.setTarget(null);
        }
        if (this.getTarget() == null && waitAt != null) {
            if (this.position().distanceTo(waitAt) > 1.5) { if (this.tickCount % 20 == 0) this.getNavigation().moveTo(waitAt.x, waitAt.y, waitAt.z, 0.9); }
            else this.getNavigation().stop();
        }
    }
    /** 체력 70% 이하면 4칸 안 살점을 찾아 가서 빨아들임 (목표 우선순위 2 — 공격 중이 아니면 추격보다 먼저) */
    private void feedTick() {
        boolean hungry = this.getHealth() <= this.getMaxHealth() * com.example.encroach.AiConfig.AM_ABSORB_HP.get();
        if (feeding != null && (!feeding.isAlive() || !hungry)) feeding = null;
        if (feeding == null && hungry && this.tickCount % 10 == 0 && lashWindup <= 0) {
            FleshChunkEntity best = null; double bd = 16.0;
            for (FleshChunkEntity c : this.level().getEntitiesOfClass(FleshChunkEntity.class, this.getBoundingBox().inflate(4.0))) {
                double d = c.distanceToSqr(this);
                if (c.isAlive() && d < bd) { bd = d; best = c; }
            }
            feeding = best;
        }
        if (feeding == null) return;
        if (this.distanceTo(feeding) > 1.8) { if (this.tickCount % 10 == 0) this.getNavigation().moveTo(feeding, 1.0); }
        else { absorbTimer = 0; absorb(); feeding = null; }
    }
    @Override public boolean chaseHold() {
        if (!com.example.encroach.AiConfig.ENABLED.get()) return false;
        if (feeding != null) return true;
        LivingEntity t = this.getTarget();
        return t != null && this.distanceTo(t) > com.example.encroach.AiConfig.AM_IDLE_RANGE.get();   // 24칸 밖: 그 자리에서 흡수 · 재생 대기
    }
    /** 실제 위치가 아니라 마지막 진동 자리로 감 */
    @Override public net.minecraft.world.phys.Vec3 chaseWaypoint(LivingEntity t, double d) {
        if (!com.example.encroach.AiConfig.ENABLED.get() || vibAt == null) return null;
        return vibAt.distanceTo(t.position()) > 1.5 ? vibAt : null;
    }

    /** 근처 살점을 빨아들임 */
    private void absorb() {
        for (FleshChunkEntity c : this.level().getEntitiesOfClass(FleshChunkEntity.class, this.getBoundingBox().inflate(4.0))) {
            if (!c.isAlive()) continue;
            c.discard();
            this.heal(12.0F);
            this.playSound(SoundEvents.SLIME_SQUISH, 1.2F, 0.5F);
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.NETHER_WART_BLOCK.defaultBlockState()), c.getX(), c.getY() + 0.3, c.getZ(), 20, 0.2, 0.2, 0.2, 0.1);
            }
            return;
        }
    }

    /** 채찍 촉수: 0.5초 휘두르는 준비 → 후려치고 끌어당김 */
    private void tickLash() {
        if (lashCooldown > 0) lashCooldown--;
        LivingEntity t = this.getTarget();
        if (lashWindup > 0) {
            if (--lashWindup == 0 && t != null && t.isAlive() && this.distanceToSqr(t) < 8.5 * 8.5 && this.hasLineOfSight(t)) {
                t.hurt(this.damageSources().mobAttack(this), 4.0F);
                Vec3 pull = this.position().subtract(t.position()).normalize().scale(0.9);
                t.setDeltaMovement(t.getDeltaMovement().add(pull.x, 0.35, pull.z));
                t.hurtMarked = true;
                if (this.random.nextFloat() < 0.4F) MyceliumEffect.stack(t);
                this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.5F);
                this.playSound(SoundEvents.SLIME_ATTACK, 1.0F, 0.5F);
            }
            return;
        }
        if (t == null || lashCooldown > 0) return;
        double d = this.distanceToSqr(t);
        if (d > 3.0 * 3.0 && d < 7.0 * 7.0 && this.hasLineOfSight(t)) {
            lashWindup = 10;
            lashCooldown = 80;
            this.level().broadcastEntityEvent(this, (byte) 62);
            this.playSound(SoundEvents.WARDEN_ATTACK_IMPACT, 0.6F, 1.6F);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 62) lashAnim = 1.0F;
        else super.handleEntityEvent(id);
    }

    public float getAggroAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0.0F, 1.0F), aggroAnimO, aggroAnim); }
    public float getLashAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0.0F, 1.0F), lashAnimO, lashAnim); }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity le && !this.level().isClientSide) {
            if (this.random.nextFloat() < 0.3F) MyceliumEffect.stack(le);
            this.playSound(SoundEvents.SLIME_ATTACK, 1.2F, 0.4F);
        }
        return hit;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel sl) {                            // 다시 살점으로 흩어짐
            FleshChunkEntity.scatter(sl, this.position(), 3);
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.NETHER_WART_BLOCK.defaultBlockState()), this.getX(), this.getY() + 0.8, this.getZ(), 60, 0.6, 0.6, 0.6, 0.15);
        }
    }

    @Override public boolean isAlliedTo(Entity other) { return InfectedHumanEntity.isInfected(other) || super.isAlliedTo(other); }
    @Override public boolean canAttack(LivingEntity target) { return !InfectedHumanEntity.isInfected(target) && super.canAttack(target); }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.WARDEN_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.SLIME_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.SLIME_DEATH; }
    @Override public float getVoicePitch() { return 0.6F + this.random.nextFloat() * 0.15F; }
    @Override protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState s) { this.playSound(SoundEvents.SLIME_SQUISH, 0.6F, 0.5F); }
}
