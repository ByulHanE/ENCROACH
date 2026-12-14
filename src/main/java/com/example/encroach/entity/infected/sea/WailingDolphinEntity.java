package com.example.encroach.entity.infected.sea;

import com.example.encroach.SeaConfig;
import com.example.encroach.core.NoiseEvents;
import com.example.encroach.effect.ModEffects;
import com.example.encroach.entity.infected.InfectedHumanEntity;
import com.example.encroach.sound.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * 울음 돌고래 — 체력 25 / 공격력 5 / 중급. 따뜻한 바다.
 *  관절: 머리(위·아래 턱) + 목 + 몸통 3 + 꼬리 2 + 가슴지느러미 2 + 부푸는 이마(멜론, 크기 조절 관절)
 *  패턴 (판정 위치는 모델에서 잰 값: 주둥이 끝 = 앞 1.43, 위 0.25):
 *  1) 치고 빠지기: 상대 둘레 6칸을 몸을 기울이며 돌다가 3~5초마다 무작위로 — 주둥이를 쩍 벌리고 움츠렸다(예비 0.3초) 돌진해 8틱째 묾
 *  2) 꼬리 내려치기: 상대가 수면 가까이(배 위 포함) 있으면 꼬리를 높이 치켜들었다(0.4초) 10틱째 수면을 내려침 → 넉백 + 물보라(시야 차단)
 *  3) 초음파: 이마를 1.5초 동안 부풀렸다가 쏨. 반경 24칸 안의 감염체를 불러 모으고(소리 이벤트) 근처 플레이어의 화면이 흔들림. 30초 대기
 *     대응: 이마가 부푸는 동안 맞히면 초음파가 취소됨
 */
public class WailingDolphinEntity extends SeaInfected {
    private static final EntityDataAccessor<Boolean> CHARGING = SynchedEntityData.defineId(WailingDolphinEntity.class, EntityDataSerializers.BOOLEAN);
    public static final int FX_DASH = 0, FX_SLAM = 1, FX_SONAR = 2;
    private int dashTimer = 80, slamCd = 60, slamT = -1, sonarCd = 200, chargeT = -1;
    private float bankA, bankAO, lastYaw;

    public WailingDolphinEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 10;
        stats(SeaConfig.DOL_HEALTH.get(), SeaConfig.DOL_DAMAGE.get());
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 25.0).add(Attributes.MOVEMENT_SPEED, 1.5)
                .add(Attributes.ATTACK_DAMAGE, 5.0).add(Attributes.FOLLOW_RANGE, 28.0);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(CHARGING, false); }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new ReturnToWaterGoal(this, 1.6));
        this.goalSelector.addGoal(2, new CircleGoal());
        this.goalSelector.addGoal(6, new RandomSwimmingGoal(this, 1.0, 20));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false, InfectedHumanEntity::isPrey));
    }

    // ---- 1) 돌진 물기 (모델: dt 0~6 예비, 8틱째 판정)
    @Override protected int strikeWindup() { return 8; }
    @Override protected Vec3 strikePoint() { return local(1.45, 0.3, 0); }
    @Override protected double strikeReach() { return 0.9; }
    @Override protected void strikeHit(LivingEntity t) {
        if (this.doHurtTarget(t)) { this.playSound(ModSounds.SEA_BITE.get(), 1.2F, 1.0F); blood(t.position().add(0, t.getBbHeight() * 0.5, 0), 8, 0.25); }
    }

    private boolean charging() { return this.entityData.get(CHARGING); }

    /** 상대 둘레를 돌다가 무작위로 돌진 / 꼬리 내려치기 / 초음파 */
    private class CircleGoal extends Goal {
        private double ang;
        CircleGoal() { this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() { LivingEntity t = getTarget(); return t != null && t.isAlive(); }
        @Override public boolean canContinueToUse() { return canUse(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void start() { ang = Math.atan2(getZ() - getTarget().getZ(), getX() - getTarget().getX()); }
        @Override public void stop() { getNavigation().stop(); }
        @Override public void tick() {
            LivingEntity t = getTarget();
            if (t == null || strikeT >= 0 || slamT >= 0) return;
            if (charging()) { getNavigation().stop(); setDeltaMovement(getDeltaMovement().scale(0.8)); getLookControl().setLookAt(t, 30, 30); return; }
            if (!mayEngage(t)) { getNavigation().stop(); return; }
            double r = SeaConfig.DOL_ORBIT.get();
            ang += 0.06;
            Vec3 c = t.position().add(0, Math.max(0, t.getBbHeight() * 0.3), 0);
            Vec3 want = c.add(Math.cos(ang) * r, Math.sin(ang * 0.7) * 1.0, Math.sin(ang) * r);
            if (tickCount % 3 == 0) getNavigation().moveTo(want.x, want.y, want.z, 1.4);
            double dist = distanceTo(t);
            // 초음파 (30초마다)
            if (sonarCd <= 0 && dist < 20) { startSonar(); return; }
            // 꼬리 내려치기: 수면 가까이·배 위의 상대
            boolean nearSurface = t.getVehicle() instanceof Boat || (t.isInWater() && !t.isUnderWater());
            if (slamCd <= 0 && nearSurface && dist < 4.5) { slamT = 0; slamCd = SeaConfig.DOL_SLAM_COOLDOWN.get(); pulse(FX_SLAM); return; }
            // 치고 빠지기
            if (--dashTimer <= 0 && dist < r + 3 && hasLineOfSight(t)) {
                int lo = SeaConfig.DOL_DASH_MIN.get(), hi = Math.max(lo, SeaConfig.DOL_DASH_MAX.get());
                dashTimer = lo + random.nextInt(hi - lo + 1);
                strikeT = 0; strikeTarget = t; strikeCd = 20;
                pulse(FX_DASH);
                playSound(ModSounds.SEA_CLICK.get(), 1.2F, 0.9F);
            }
        }
    }

    private void startSonar() {
        chargeT = 0; sonarCd = SeaConfig.DOL_SONAR_COOLDOWN.get();
        this.entityData.set(CHARGING, true);
        pulse(FX_SONAR);
        this.playSound(ModSounds.SEA_SONAR_CHARGE.get(), 2.0F, 1.0F);
    }

    private void cancelSonar() {
        chargeT = -1; this.entityData.set(CHARGING, false);
        sonarCd = SeaConfig.DOL_SONAR_COOLDOWN.get() / 2;
        this.playSound(ModSounds.SEA_SONAR_BREAK.get(), 1.5F, 1.2F);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel sl) || !this.isAlive()) return;
        if (slamCd > 0) slamCd--;
        if (sonarCd > 0) sonarCd--;
        LivingEntity t = this.getTarget();
        // 돌진: 예비 2틱 뒤 튀어 나감 (8틱째 주둥이 끝 판정)
        if (strikeT == 2 && t != null) dashAt(t, 1.25);
        // 꼬리 내려치기
        if (slamT >= 0) {
            slamT++;
            this.setDeltaMovement(this.getDeltaMovement().scale(0.7));
            if (slamT == 10) {
                this.playSound(SoundEvents.GENERIC_SPLASH, 2.0F, 0.6F);
                Vec3 tail = local(-1.6, 0.6, 0);
                sl.sendParticles(ParticleTypes.SPLASH, tail.x, tail.y + 1, tail.z, 80, 1.5, 0.6, 1.5, 0.4);
                sl.sendParticles(ParticleTypes.BUBBLE_POP, tail.x, tail.y, tail.z, 40, 1.2, 0.5, 1.2, 0.1);
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(3.5), InfectedHumanEntity::isPrey)) {
                    Vec3 d = e.position().subtract(this.position());
                    if (e.getVehicle() instanceof Boat) e.getVehicle().push(d.x * 0.3, 0.2, d.z * 0.3);
                    e.knockback(1.2, -d.x, -d.z);
                    e.hurtMarked = true;
                    e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0, false, false, true));     // 물보라에 시야 차단
                }
            }
            if (slamT > 16) slamT = -1;
        }
        // 초음파 충전 → 발사
        if (chargeT >= 0) {
            chargeT++;
            if (chargeT == SeaConfig.DOL_SONAR_CHARGE.get() + 2) {
                chargeT = -1; this.entityData.set(CHARGING, false);
                double R = SeaConfig.DOL_SONAR_RADIUS.get();
                this.playSound(ModSounds.SEA_SONAR.get(), 4.0F, 1.0F);
                NoiseEvents.emit(sl, this.position(), R, NoiseEvents.Kind.SCREAM, this);                                    // 감염체를 불러 모음 (총소리와 같은 방식)
                GuttedSalmonEntity.onSonar(sl, this.position(), R);                          // 아귀어가 가장 먼저 빠르게 몰려옴
                sl.sendParticles(ParticleTypes.SONIC_BOOM, this.getX(), this.getY() + 0.5, this.getZ(), 1, 0, 0, 0, 0);
                for (Player p : sl.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(R)))
                    if (InfectedHumanEntity.isPrey(p)) p.addEffect(new MobEffectInstance(ModEffects.TREMOR, 60, 1, false, false, true));   // 화면 흔들림
            }
        }
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean ok = super.hurt(src, amount);
        if (ok && !this.level().isClientSide && chargeT >= 0) cancelSonar();               // 부푸는 동안 맞으면 취소
        return ok;
    }

    @Override
    public void die(DamageSource src) {
        super.die(src);
        if (!this.level().isClientSide) this.playSound(ModSounds.SEA_SONAR_BREAK.get(), 2.0F, 0.7F);   // 끊기는 초음파
    }

    @Override protected int deathTicks() { return 45; }
    @Override protected double deathBuoyancy() { return -0.02; }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            bankAO = bankA;
            float dy = Mth.wrapDegrees(this.yBodyRot - lastYaw); lastYaw = this.yBodyRot;
            bankA += (Mth.clamp(dy / 8.0F, -1.0F, 1.0F) - bankA) * 0.15F;
            if (charging() && this.random.nextInt(3) == 0)
                this.level().addParticle(ParticleTypes.GLOW, this.getX(), this.getY() + 0.6, this.getZ(), 0, 0.02, 0);
        }
    }
    public float getBankAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0, 1), bankAO, bankA); }

    @Override protected SoundEvent getAmbientSound() { return ModSounds.SEA_CLICK.get(); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.DOLPHIN_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.DOLPHIN_DEATH; }
    @Override public float getVoicePitch() { return super.getVoicePitch() * 0.7F; }
}
