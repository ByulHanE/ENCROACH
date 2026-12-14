package com.example.encroach.entity.infected;

import com.example.encroach.EncroachConfig;
import com.example.encroach.effect.MyceliumEffect;
import com.example.encroach.entity.ModEntities;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 알구더기: 감염 알에서 부화하는 전용 몹. 퉁퉁 불은 구더기가 꿈틀거리며 떼로 몰려옴.
 *  - 멀리선 빠르게 꿈틀대며 달려오고, 가까이 오면 머리를 쳐들고 노리다가 덤벼듦(도약)
 *  - 물면 살 속으로 알을 쑤셔 넣음: 균사 침투 + 허기 (구역질 나는 체액)
 *  - 죽으면 고름을 터뜨리고, 가끔 그 자리에 고름 웅덩이가 남음
 *  - 오래(기본 4분) 살아남으면 고치를 틀어 '감염된 기어다니는 놈'으로 탈바꿈함
 */
public class BroodMaggotEntity extends Monster implements com.example.encroach.entity.infected.ai.InfectedChaseGoal.Hooks {
    /** 머리 쳐드는 신호 — 엔티티 이벤트 번호. 21 · 35 · 63 은 바닐라 ClientPacketListener 가 먼저 가로채므로(가디언 · 불사의 토템 · 스니퍼) 쓰면 안 됨 */
    private static final byte EV_AGGRO = 81;
    private int grownTicks;
    private float aggroAnim, aggroAnimO;

    public BroodMaggotEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 2;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 7.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 2.0)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MaggotLeapGoal());                                // 4단계: 예비 6틱 머리 쳐듦 → 1.5~2.5칸 도약 물기, 한 대상에 동시 3마리까지
        this.goalSelector.addGoal(3, new com.example.encroach.entity.infected.ai.InfectedChaseGoal(this, 1.5, 1.15, 0.7, 9.0, 3.5) {
            @Override protected int attackInterval() { return 14; }
        });
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false, InfectedHumanEntity::isPrey));
    }

    // ================================================================ 4단계 AI: 떼 몰림 · 동시 도약 제한 · 어머니 연계
    static final java.util.Map<Integer, java.util.Set<Integer>> LEAPING = new java.util.HashMap<>();   // 대상 id → 도약 중인 구더기 id
    private int leapCd, rearT = -1;
    private net.minecraft.world.phys.Vec3 guardAt; private long guardUntil;
    private boolean aiOn() { try { return com.example.encroach.AiConfig.ENABLED.get(); } catch (Throwable e) { return false; } }
    class MaggotLeapGoal extends net.minecraft.world.entity.ai.goal.Goal {
        MaggotLeapGoal() { this.setFlags(java.util.EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK)); }
        @Override public boolean canUse() {
            LivingEntity t = getTarget();
            if (t == null || !t.isAlive() || !onGround() || leapCd > 0) return false;
            double d = distanceTo(t);
            if (d < 1.5 || d > 2.5) return false;
            if (!aiOn()) return true;
            java.util.Set<Integer> set = LEAPING.get(t.getId());
            if (set != null) set.removeIf(id -> !(level().getEntity(id) instanceof BroodMaggotEntity b) || !b.isAlive() || b.onGround() && b.rearT < 0);
            return set == null || set.size() < com.example.encroach.AiConfig.BM_LEAP_MAX.get();
        }
        @Override public boolean canContinueToUse() { return rearT >= 0; }
        @Override public void start() {
            rearT = 0; getNavigation().stop();
            LivingEntity t = getTarget();
            if (t != null) LEAPING.computeIfAbsent(t.getId(), k -> new java.util.HashSet<>()).add(getId());
            level().broadcastEntityEvent(BroodMaggotEntity.this, EV_AGGRO);           // 머리 쳐듦 (63 은 바닐라가 스니퍼 소리로 가로채 튕김 — 12/7)
        }
        @Override public void tick() {
            LivingEntity t = getTarget();
            if (t == null) { rearT = -1; return; }
            getLookControl().setLookAt(t, 30, 30);
            if (++rearT == 6) {
                net.minecraft.world.phys.Vec3 v = t.position().subtract(position()).multiply(1, 0, 1);
                if (v.lengthSqr() > 1e-4) v = v.normalize().scale(0.5);
                setDeltaMovement(v.x, 0.32, v.z);
                playSound(net.minecraft.sounds.SoundEvents.SILVERFISH_AMBIENT, 0.9F, 0.6F);
            }
            if (rearT > 6 && (onGround() || rearT > 30)) { rearT = -1; leapCd = 24; }
        }
        @Override public void stop() { LivingEntity t = getTarget(); if (t != null && LEAPING.containsKey(t.getId())) LEAPING.get(t.getId()).remove(getId()); rearT = -1; }
    }
    @Override public net.minecraft.world.phys.Vec3 chaseWaypoint(LivingEntity t, double d) {
        return guardAt != null && this.level().getGameTime() < guardUntil ? guardAt : null;
    }
    /** 어머니 연계: 24칸 안 군체의 어머니 대상 우선, 어머니가 다치면 어머니와 공격자 사이로 모여 막음 */
    private void motherLink() {
        double R = com.example.encroach.AiConfig.BM_MOTHER.get();
        ColonyMotherEntity mom = null; double bd = R * R;
        for (ColonyMotherEntity m : this.level().getEntitiesOfClass(ColonyMotherEntity.class, this.getBoundingBox().inflate(R))) {
            double d = m.distanceToSqr(this); if (m.isAlive() && d <= bd) { bd = d; mom = m; }
        }
        if (mom == null) return;
        LivingEntity att = mom.getLastHurtByMob();
        boolean hurt = att != null && att.isAlive() && mom.getLastHurtByMobTimestamp() > mom.tickCount - 60;
        if (hurt && InfectedHumanEntity.isPrey(att)) {
            net.minecraft.world.phys.Vec3 dir = att.position().subtract(mom.position()).multiply(1, 0, 1);
            if (dir.lengthSqr() > 1e-4) dir = dir.normalize();
            guardAt = mom.position().add(dir.scale(mom.getBbWidth() * 0.5 + 1.5)); guardUntil = this.level().getGameTime() + 60;
            if (this.getTarget() != att) com.example.encroach.ai.EncroachAi.forceTarget(this, att);
            return;
        }
        LivingEntity mt = mom.getTarget();
        if (mt != null && mt.isAlive() && this.getTarget() != mt) com.example.encroach.ai.EncroachAi.forceTarget(this, mt);
    }
    /** 떼: 포위 자리 없이 한 덩어리로 — 서로 겹치지 않게 분리 힘만 */
    private void separate() {
        double k = com.example.encroach.AiConfig.BM_SEP.get();
        for (BroodMaggotEntity o : this.level().getEntitiesOfClass(BroodMaggotEntity.class, this.getBoundingBox().inflate(0.6), o -> o != this)) {
            net.minecraft.world.phys.Vec3 away = this.position().subtract(o.position()).multiply(1, 0, 1);
            if (away.lengthSqr() < 1e-4) away = new net.minecraft.world.phys.Vec3(this.random.nextGaussian(), 0, this.random.nextGaussian());
            this.setDeltaMovement(this.getDeltaMovement().add(away.normalize().scale(k)));
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EV_AGGRO) { aggroAnim = 1.0F; aggroAnimO = 1.0F; }
        else super.handleEntityEvent(id);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && aiOn()) {
            if (leapCd > 0) leapCd--;
            if ((this.tickCount + this.getId()) % 20 == 0) motherLink();
            if (this.getTarget() != null) separate();
        }
        if (this.level().isClientSide) {
            aggroAnimO = aggroAnim;
            aggroAnim += ((this.isAggressive() ? 1.0F : 0.0F) - aggroAnim) * 0.15F;
            if (this.random.nextInt(12) == 0) {                                 // 몸에서 떨어지는 끈적한 체액
                this.level().addParticle(ParticleTypes.DRIPPING_HONEY, this.getRandomX(0.4), this.getY() + 0.2, this.getRandomZ(0.4), 0, 0, 0);
            }
            return;
        }
        // 탈바꿈: 오래 살아남은 구더기는 싸우지 않는 틈에 고치를 틀고 성체가 됨
        if (this.getTarget() == null) grownTicks++;
        if (grownTicks > EncroachConfig.MAGGOT_GROW_TICKS.get() && this.onGround() && this.level() instanceof ServerLevel sl) {
            var adult = ModEntities.INFECTED_CRAWLER.get().create(sl);
            if (adult != null) {
                adult.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0);
                adult.finalizeSpawn(sl, sl.getCurrentDifficultyAt(this.blockPosition()), MobSpawnType.CONVERSION, null);
                sl.addFreshEntity(adult);
                burst(sl, 40);
                this.playSound(SoundEvents.TURTLE_EGG_HATCH, 1.2F, 0.4F);
                this.discard();
            }
        }
    }

    public float getAggroAnim(float partialTick) {
        return net.minecraft.util.Mth.lerp(net.minecraft.util.Mth.clamp(partialTick, 0.0F, 1.0F), aggroAnimO, aggroAnim);
    }

    /** 물면: 살 속에 알을 쑤셔 넣음 → 균사 침투(확률) + 허기 */
    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity le && !this.level().isClientSide) {
            if (this.random.nextFloat() < 0.35F) MyceliumEffect.stack(le);
            le.addEffect(new MobEffectInstance(MobEffects.HUNGER, 100, 0));
            this.playSound(SoundEvents.SLIME_ATTACK, 0.8F, 1.6F);
        }
        return hit;
    }

    private void burst(ServerLevel sl, int n) {
        sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SLIME_BLOCK.defaultBlockState()), this.getX(), this.getY() + 0.2, this.getZ(), n, 0.25, 0.15, 0.25, 0.15);
        sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.NETHER_WART_BLOCK.defaultBlockState()), this.getX(), this.getY() + 0.2, this.getZ(), n / 2, 0.25, 0.15, 0.25, 0.12);
        sl.sendParticles(ParticleTypes.ITEM_SLIME, this.getX(), this.getY() + 0.3, this.getZ(), n / 3, 0.2, 0.1, 0.2, 0.1);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel sl) {
            burst(sl, 30);
            this.playSound(SoundEvents.SLIME_SQUISH, 1.0F, 1.3F);
            if (this.random.nextInt(3) == 0) {                                  // 고름 웅덩이를 남김
                var pos = this.blockPosition();
                BlockState pus = com.example.encroach.block.ModBlocks.PUS_PUDDLE.get().defaultBlockState();
                if (sl.getBlockState(pos).isAir() && pus.canSurvive(sl, pos)) sl.setBlockAndUpdate(pos, pus);
            }
        }
    }

    @Override public boolean isAlliedTo(Entity other) { return InfectedHumanEntity.isInfected(other) || super.isAlliedTo(other); }
    @Override public boolean canAttack(LivingEntity target) { return !InfectedHumanEntity.isInfected(target) && super.canAttack(target); }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.SILVERFISH_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.SLIME_SQUISH_SMALL; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.SLIME_DEATH_SMALL; }
    @Override public float getVoicePitch() { return 0.55F + this.random.nextFloat() * 0.2F; }
    @Override protected void playStepSound(net.minecraft.core.BlockPos pos, BlockState state) { this.playSound(SoundEvents.SILVERFISH_STEP, 0.2F, 0.6F); }
}
