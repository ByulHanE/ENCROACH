package com.example.encroach.entity.infected;

import com.example.encroach.effect.MyceliumEffect;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 감염 팬텀: 썩어 가는 팬텀에 기생체가 자리 잡음. 팬텀처럼 하늘을 크게 맴돌다 급강하해 들이받음.
 *  - 잠을 안 잔 플레이어만 노리는 게 아니라, 밤하늘 아래 있으면 누구든 노림 (일반 몬스터처럼 스폰)
 *  - 날 때 등의 포자 주머니에서 포자를 흩뿌리며 다님
 *  - 들이받히면 확률적으로 균사 침투 + 잠깐 어지러움
 *  - 햇빛에 타지 않음 (기생체 막이 덮고 있음)
 *  - 죽으면 포자가 터져 주변 플레이어에게 균사가 옮을 수 있음
 *  - 능력 '낚아채기': 급강하로 들이받는 순간 배 밑 뼈 갈고리로 사냥감을 움켜쥐고(15초에 한 번)
 *    2초 동안 하늘로 끌고 올라갔다가 떨어뜨림 → 낙하 피해. 잡혀 있는 동안 세게 때리면(한 번에 3 이상) 놓침
 */
public class InfectedPhantomEntity extends Phantom {
    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> GRABBING =
            net.minecraft.network.syncher.SynchedEntityData.defineId(InfectedPhantomEntity.class, net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
    private static final int SNATCH_TICKS = 40, SNATCH_COOLDOWN = 300;
    private float aggroAnim, aggroAnimO, bank, bankO, grabAnim, grabAnimO;
    private LivingEntity snatched;
    private int snatchTicks, snatchCooldown;
    private int kills;                       // 사냥 수 (낚아채 떨어뜨려 죽인 것 포함) → 로펜으로 진화
    private boolean redRolled;                // 이번 붉은 달 밤에 진화 굴림을 했나

    public InfectedPhantomEntity(EntityType<? extends Phantom> type, Level level) {
        super(type, level);
        this.xpReward = 7;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 24.0)
                .add(Attributes.FOLLOW_RANGE, 48.0);
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(GRABBING, false);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.isAlive() && this.level() instanceof ServerLevel sl) {      // 로펜 진화
            if (kills >= com.example.encroach.RopenConfig.EVOLVE_KILLS.get()) { RopenEntity.evolveFrom(this); return; }
            boolean red = com.example.encroach.core.RedMoon.active() && sl.isNight();
            if (!red) redRolled = false;
            else if (!redRolled && this.tickCount % 100 == 0 && RopenEntity.phase(sl) >= com.example.encroach.RopenConfig.SPAWN_PHASE.get()) {
                redRolled = true;
                if (this.random.nextDouble() < com.example.encroach.RopenConfig.EVOLVE_REDMOON.get()) { RopenEntity.evolveFrom(this); return; }
            }
        }
        if (this.level().isClientSide) {
            bankO = bank; grabAnimO = grabAnim;
            float turn = Mth.wrapDegrees(this.yBodyRot - this.yBodyRotO);
            bank += (Mth.clamp(turn * 0.05F, -0.8F, 0.8F) - bank) * 0.25F;        // 선회할 때 몸을 기울임
            grabAnim += ((this.entityData.get(GRABBING) ? 1.0F : 0.0F) - grabAnim) * 0.25F;
            aggroAnimO = aggroAnim;
            boolean diving = this.yo - this.getY() > 0.12;                  // 급강하 중이면 날개를 접음
            aggroAnim += ((diving ? 1.0F : 0.0F) - aggroAnim) * 0.15F;
            if (this.random.nextInt(3) == 0) {                                // 포자 꼬리
                this.level().addParticle(ParticleTypes.CRIMSON_SPORE, this.getRandomX(0.6), this.getY() + 0.3, this.getRandomZ(0.6), 0, -0.02, 0);
            }
        }
    }

    public float getBank(float pt) { return Mth.lerp(Mth.clamp(pt, 0.0F, 1.0F), bankO, bank); }
    public float getGrabAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0.0F, 1.0F), grabAnimO, grabAnim); }

    /** 낚아채는 동안엔 평소 팬텀 비행(맴돌기·급강하)을 멈추고, 사냥감을 매단 채 위로 솟구침 */
    @Override
    protected void customServerAiStep() {
        if (snatchCooldown > 0) snatchCooldown--;
        if (snatched == null) { super.customServerAiStep(); return; }
        if (!snatched.isAlive() || snatched.isRemoved() || --snatchTicks <= 0 || this.distanceToSqr(snatched) > 16.0) { release(); super.customServerAiStep(); return; }
        Vec3 hold = this.position().add(0, -snatched.getBbHeight() - 0.15, 0);
        Vec3 pull = hold.subtract(snatched.position()).scale(0.6);
        snatched.setDeltaMovement(pull);
        snatched.hurtMarked = true;
        snatched.fallDistance = 0;                                                   // 놓는 순간부터 떨어진 높이만큼 피해
        if (snatchTicks % 10 == 0) {
            snatched.hurt(this.damageSources().mobAttack(this), 1.0F);
            this.playSound(SoundEvents.PHANTOM_BITE, 0.8F, 0.6F);
        }
    }

    /** 팬텀 비행 조종이 매 틱 속도를 덮어쓰므로, 낚아채는 동안엔 이동 자체를 직접 처리 */
    @Override
    public void travel(Vec3 input) {
        if (snatched != null && !this.level().isClientSide) {
            Vec3 fwd = Vec3.directionFromRotation(0, this.getYRot()).scale(0.18);
            this.setDeltaMovement(fwd.x, 0.32, fwd.z);                               // 앞으로 날며 솟구침
            this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
            return;
        }
        super.travel(input);
    }

    private void snatch(LivingEntity t) {
        snatched = t; snatchTicks = SNATCH_TICKS; snatchCooldown = SNATCH_COOLDOWN;
        this.entityData.set(GRABBING, true);
        this.playSound(SoundEvents.PHANTOM_BITE, 1.5F, 0.5F);
        this.playSound(SoundEvents.PHANTOM_SWOOP, 1.5F, 0.6F);
        MyceliumEffect.stack(t);
    }

    private void release() {
        if (snatched != null) {
            snatched.getPersistentData().putInt("encroach_snatcher", this.getId());          // 떨어져 죽으면 이 팬텀의 사냥으로 셈
            snatched.getPersistentData().putLong("encroach_snatch_t", this.level().getGameTime());
            snatched.setDeltaMovement(snatched.getDeltaMovement().multiply(0.3, 0, 0.3));
            snatched.hurtMarked = true;
            this.playSound(SoundEvents.PHANTOM_FLAP, 1.5F, 0.5F);
        }
        snatched = null;
        this.entityData.set(GRABBING, false);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean r = super.hurt(source, amount);
        if (r && snatched != null && amount >= 3.0F) release();                      // 세게 맞으면 놓침
        return r;
    }

    @Override
    public void remove(RemovalReason reason) {
        release();
        super.remove(reason);
    }

    public float getAggroAnim(float partialTick) {
        return Mth.lerp(Mth.clamp(partialTick, 0.0F, 1.0F), aggroAnimO, aggroAnim);
    }

    @Override protected boolean isSunBurnTick() { return false; }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity le && !this.level().isClientSide) {
            if (this.random.nextFloat() < 0.4F) MyceliumEffect.stack(le);
            le.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80, 0));
            boolean light = le.getBbWidth() <= 1.0F && le.getBbHeight() <= 2.0F;
            boolean free = !(le instanceof Player p) || (!p.isCreative() && !p.isSpectator());
            if (snatched == null && snatchCooldown <= 0 && light && free && !le.isPassenger()) snatch(le);
        }
        return hit;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.CRIMSON_SPORE, this.getX(), this.getY() + 0.3, this.getZ(), 80, 1.2, 0.6, 1.2, 0.02);
            sl.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, this.getX(), this.getY() + 0.3, this.getZ(), 30, 1.0, 0.5, 1.0, 0.0);
            for (Player p : sl.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(3.0))) {
                if (!p.isCreative() && !p.isSpectator() && this.random.nextFloat() < 0.4F) MyceliumEffect.stack(p);
            }
        }
    }

    /** 사냥 수 세기: 직접 죽였거나, 낚아채 떨어뜨린 지 15초 안에 죽음 */
    public static void onKill(net.neoforged.neoforge.event.entity.living.LivingDeathEvent e) {
        LivingEntity v = e.getEntity();
        if (!(v.level() instanceof ServerLevel sl)) return;
        if (e.getSource().getEntity() instanceof InfectedPhantomEntity ph) { ph.kills++; return; }
        var d = v.getPersistentData();
        if (d.contains("encroach_snatcher") && sl.getGameTime() - d.getLong("encroach_snatch_t") < 300
                && sl.getEntity(d.getInt("encroach_snatcher")) instanceof InfectedPhantomEntity ph) ph.kills++;
    }
    @Override public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag t) { super.addAdditionalSaveData(t); t.putInt("RopenKills", kills); }
    @Override public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag t) { super.readAdditionalSaveData(t); kills = t.getInt("RopenKills"); }

    @Override public boolean isAlliedTo(Entity other) { return InfectedHumanEntity.isInfected(other) || super.isAlliedTo(other); }
    @Override public boolean canAttack(LivingEntity target) { return !InfectedHumanEntity.isInfected(target) && super.canAttack(target); }
    @Override public float getVoicePitch() { return 0.55F + this.random.nextFloat() * 0.15F; }
}
