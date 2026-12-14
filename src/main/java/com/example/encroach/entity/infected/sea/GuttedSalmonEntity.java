package com.example.encroach.entity.infected.sea;

import com.example.encroach.SeaConfig;
import com.example.encroach.effect.MyceliumEffect;
import com.example.encroach.entity.infected.CorpseEntity;
import com.example.encroach.entity.infected.InfectedHumanEntity;
import com.example.encroach.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

/**
 * 아귀어 (餓鬼魚, 등록 id gutted_salmon — 구 찢긴 연어). 하급 · 강과 얕은 바다(수심 2~8칸)에 3~5마리 무리.
 *  배가 머리 밑부터 꼬리 앞까지 텅 빈 연어. 빈 배 천장에서 진홍 촉수 실이 늘어져 나부낌. 모델은 사용자가 전달한 파일 그대로.
 *  ⑦ 무리 행동
 *   - 상대 없음: 무리가 느슨하게 모여(1.5~3칸 간격) 같은 방향으로 헤엄. 근처 촉수 포박충이 있으면 그 곁으로 (오래 붙으면 합체 → 조수 아가리)
 *   - 상대 발견: 첫 마리가 몸을 떨며 아래턱을 쩍 벌림(10틱, 무리 신호) → 무리 전체가 그 상대로 방향 전환
 *   - 한 마리 사망 → 나머지가 3초 동안 사방으로 흩어졌다가 돌아옴
 *   - 굶주림(상대 체력 50% 이하): 헤엄 +20%, 도망 2초 → 1초, 매달려 뜯기 사용
 *   - 울음 돌고래 초음파 반경 안이면 가장 먼저 몰려옴 (빠른 헤엄)
 *  ⑧ 공격 (판정 위치는 모델에서 잰 값: 아래턱 끝 = 앞 0.65칸, 위 0.25칸, 반지름 0.45)
 *   1) 히트앤런 1~5칸: S자로 감으며 턱 쩍(5틱, 물 밑에 일직선 표시) → 돌진해 7틱째 묾(3) → C자 급선회 → 도망 2초 → 4초 뒤 다시
 *   2) 소용돌이: 같은 상대를 노리는 무리 3마리 이상 → 상대 둘레 2.5→1.5칸을 점점 빠르게 돎(3.5초, 탁한 물 입자로 시야 가림)
 *      → 모두 동시에 안쪽으로 돌진해 묾(3 + 구속 I 1초). 무리 전체 12초 대기
 *   3) 매달려 뜯기: 굶주림 + 2칸 안 → 턱 최대 · 뒤로 젖힘(6틱) → 8틱째 물고 매달림(최대 2초), 0.5초마다 1 + 10% 균사 침투.
 *      매달린 동안 받는 피해 1.5배, 한 번 맞으면 떨어짐. 8초 대기
 *  ⑨ 물 밖: 옆으로 누워 퍼덕이며 2칸 안을 묾(2), 초당 체력 1씩 마름(점점 바램). 사망 40틱: 경련 → 배 뒤집혀 떠오름 → 1분 시체. 드롭 없음
 */
public class GuttedSalmonEntity extends SeaInfected {
    private static final EntityDataAccessor<Boolean> ORBIT = SynchedEntityData.defineId(GuttedSalmonEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> LATCHED = SynchedEntityData.defineId(GuttedSalmonEntity.class, EntityDataSerializers.BOOLEAN);
    public static final int FX_BITE = 0, FX_LATCH = 1, FX_SIGNAL = 2, FX_TURN = 3;
    private static final DustParticleOptions WARN = new DustParticleOptions(new Vector3f(0.85F, 0.05F, 0.05F), 0.9F);
    private static final DustParticleOptions MURK = new DustParticleOptions(new Vector3f(0.30F, 0.27F, 0.18F), 2.0F);

    private int fleeT, scatterT, vortexStart = -1, vortexCd, latchT = -1, latchCd, signalT, landBiteCd, dryTick, rushT;
    private boolean vortexBite, signalling;
    private Vec3 scatterFrom, rushTo;
    private LivingEntity latchTarget;
    // 클라이언트 연출
    private float orbA, orbAO, latA, latAO, turnA, turnAO, dryA, dryAO;
    private int outTicks;

    public GuttedSalmonEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 2;
        stats(SeaConfig.SAL_HEALTH.get(), SeaConfig.SAL_DAMAGE.get());
        var s = this.getAttribute(Attributes.MOVEMENT_SPEED); if (s != null) s.setBaseValue(SeaConfig.SAL_SPEED.get());
        var f = this.getAttribute(Attributes.FOLLOW_RANGE); if (f != null) f.setBaseValue(SeaConfig.SAL_FOLLOW.get());
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 10.0).add(Attributes.MOVEMENT_SPEED, 1.1)
                .add(Attributes.ATTACK_DAMAGE, 3.0).add(Attributes.FOLLOW_RANGE, 16.0);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(ORBIT, false); b.define(LATCHED, false); }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new ReturnToWaterGoal(this, 1.5));
        this.goalSelector.addGoal(2, new StrikeGoal(this, 1.0));
        this.goalSelector.addGoal(3, new RushGoal());
        this.goalSelector.addGoal(4, new BinderGoal());
        this.goalSelector.addGoal(5, new SchoolGoal());
        this.goalSelector.addGoal(6, new RandomSwimmingGoal(this, 0.8, 20));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false, InfectedHumanEntity::isPrey));
    }

    // ---------------------------------------------------------------- 상태
    private boolean orbiting() { return this.entityData.get(ORBIT); }
    public boolean latched() { return this.entityData.get(LATCHED); }
    /** 굶주림: 상대 체력이 설정 비율 이하 */
    private boolean hungry() {
        LivingEntity t = this.getTarget();
        return t != null && t.isAlive() && t.getHealth() <= t.getMaxHealth() * SeaConfig.SAL_HUNGER_HEALTH.get();
    }
    @Override protected float speedPulse() { return hungry() ? 1.0F + SeaConfig.SAL_HUNGER_SPEED.get().floatValue() : 1.0F; }
    private double dash() { return SeaConfig.SAL_DASH.get() / Math.max(0.01, SeaConfig.SAL_SPEED.get()); }   // 빠른 헤엄 배수

    private List<GuttedSalmonEntity> pack(LivingEntity t) {
        double R = SeaConfig.SAL_PACK_RADIUS.get();
        return this.level().getEntitiesOfClass(GuttedSalmonEntity.class, this.getBoundingBox().inflate(R), x -> x.isAlive() && x.getTarget() == t);
    }

    // ---------------------------------------------------------------- 1) 히트앤런 (모델: 0~5 S자 예비 · 5틱 돌진 · 7틱 물기)
    @Override protected double strikeStart() { return SeaConfig.SAL_RUSH_RANGE.get(); }
    @Override protected int strikeWindup() { return 7; }
    @Override protected Vec3 strikePoint() { return local(SeaConfig.SAL_BITE_FORWARD.get(), SeaConfig.SAL_BITE_UP.get(), 0); }
    @Override protected double strikeReach() { return SeaConfig.SAL_BITE_RADIUS.get(); }
    @Override protected int strikeCooldown() { return Math.max(SeaConfig.SAL_FLEE.get(), SeaConfig.SAL_RECHARGE.get()); }
    @Override protected boolean busy() { return fleeT > 0 || scatterT > 0 || orbiting() || latchT >= 0 || signalT > 0; }
    @Override protected boolean canStrike(LivingEntity t) { return !busy() && this.distanceTo(t) >= 0.6; }

    @Override
    protected void beginStrike(LivingEntity t) {
        pulse(FX_BITE);
        this.getNavigation().stop();
        this.setDeltaMovement(this.getDeltaMovement().scale(0.3));                     // 예비 동안 멈칫
    }

    @Override
    protected void strikeHit(LivingEntity t) {
        if (this.doHurtTarget(t)) {
            this.playSound(ModSounds.SEA_BITE.get(), 1.0F, 1.3F + this.random.nextFloat() * 0.2F);
            blood(t.position().add(0, t.getBbHeight() * 0.5, 0), 6, 0.2);
            if (vortexBite) t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, SeaConfig.SAL_VORTEX_SLOW.get(), 0));
        }
    }

    /** 물고 나면 C자로 꺾어 급선회 → 도망 (굶주림이면 짧게) */
    private void startFlee() {
        fleeT = hungry() ? SeaConfig.SAL_FLEE_HUNGRY.get() : SeaConfig.SAL_FLEE.get();
        pulse(FX_TURN);
        LivingEntity t = this.getTarget();
        if (t != null) {
            Vec3 away = this.position().subtract(t.position()).multiply(1, 0.3, 1);
            if (away.lengthSqr() > 1.0E-4) this.setDeltaMovement(away.normalize().scale(0.25));
        }
    }

    private void tickRush(ServerLevel sl) {
        LivingEntity t = strikeTarget;
        if (strikeT < 0 || t == null) return;
        if (strikeT < 5) {                                                             // 예비: S자 + 턱 쩍, 물 밑에 일직선 표시
            this.getNavigation().stop();
            this.setDeltaMovement(this.getDeltaMovement().scale(0.6));
            if (SeaConfig.SAL_TELEGRAPH.get() && strikeT % 2 == 0) line(sl, t);
        } else if (strikeT == 5) {                                                     // 돌진
            double d = this.distanceTo(t);
            dashAt(t, Mth.clamp(d * 0.28, 0.3, 1.1));
            this.playSound(SoundEvents.FISH_SWIM, 0.8F, 0.7F);
        }
        if (strikeT == strikeWindup() + 1) {                                           // 물고 난 직후
            if (vortexBite) vortexBite = false;
            startFlee();
        }
    }
    /** 물 밑(바닥)에 나 → 상대 일직선 표시 */
    private void line(ServerLevel sl, LivingEntity t) {
        BlockPos f = floorBelow();
        double y = f.getY() + 1.05;
        Vec3 a = this.position(), b = t.position();
        int n = (int) Math.max(3, a.distanceTo(b) * 3);
        for (int i = 0; i <= n; i++) {
            double s = i / (double) n;
            sl.sendParticles(WARN, Mth.lerp(s, a.x, b.x), Math.max(y, Mth.lerp(s, a.y, b.y) - 1.6), Mth.lerp(s, a.z, b.z), 1, 0, 0, 0, 0);
        }
    }

    // ---------------------------------------------------------------- 3) 매달려 뜯기
    private void tryLatch(LivingEntity t) {
        if (latchT >= 0 || latchCd > 0 || !hungry() || this.distanceTo(t) > SeaConfig.SAL_LATCH_RANGE.get() || strikeT >= 0) return;
        latchT = 0; latchTarget = t; latchCd = SeaConfig.SAL_LATCH_COOLDOWN.get();
        pulse(FX_LATCH);
        this.getNavigation().stop();
        this.playSound(ModSounds.SEA_BITE.get(), 0.8F, 0.6F);
    }
    private void tickLatch(ServerLevel sl) {
        LivingEntity t = latchTarget;
        if (t == null || !t.isAlive() || t.level() != this.level()) { endLatch(false); return; }
        latchT++;
        this.getLookControl().setLookAt(t, 60, 60);
        if (latchT < 8) {                                                              // 예비: 턱 최대 · 몸을 뒤로 젖힘
            this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
            if (latchT == 7) dashAt(t, 0.5);
            return;
        }
        if (latchT == 8) {                                                             // 물고 매달림 (닿아야)
            if (this.distanceTo(t) > SeaConfig.SAL_LATCH_RANGE.get() + 0.6) { endLatch(true); return; }
            this.entityData.set(LATCHED, true);
            this.playSound(ModSounds.SEA_BITE.get(), 1.2F, 0.9F);
        }
        // 매달린 동안: 상대 옆구리에 붙어 몸 전체를 좌우로 흔들며 뜯음
        Vec3 dir = this.position().subtract(t.position()).multiply(1, 0, 1);
        if (dir.lengthSqr() < 1.0E-4) dir = new Vec3(1, 0, 0);
        dir = dir.normalize();
        Vec3 want = t.position().add(dir.scale(t.getBbWidth() * 0.5 + 0.45)).add(0, t.getBbHeight() * 0.45, 0);
        this.setPos(want.x, want.y, want.z);
        this.setDeltaMovement(Vec3.ZERO);
        float yaw = (float) (Mth.atan2(-dir.z, -dir.x) * Mth.RAD_TO_DEG) - 90.0F;
        this.setYRot(yaw); this.yBodyRot = yaw; this.yHeadRot = yaw;
        int every = SeaConfig.SAL_LATCH_EVERY.get();
        if ((latchT - 8) % every == every - 1) {
            if (t.hurt(this.damageSources().mobAttack(this), SeaConfig.SAL_LATCH_DAMAGE.get().floatValue())) {
                blood(t.position().add(0, t.getBbHeight() * 0.5, 0), 5, 0.15);
                if (this.random.nextDouble() < SeaConfig.SAL_LATCH_INFECT.get()) MyceliumEffect.stack(t);
            }
            this.playSound(ModSounds.SEA_BITE.get(), 0.7F, 1.4F);
        }
        if (latchT - 8 >= SeaConfig.SAL_LATCH_MAX.get()) endLatch(true);
    }
    private void endLatch(boolean flee) {
        latchT = -1; latchTarget = null;
        if (latched()) this.entityData.set(LATCHED, false);
        if (flee) startFlee();
    }

    // ---------------------------------------------------------------- 무리 신호 (첫 마리가 몸을 떨며 턱을 벌림 → 무리 전체가 방향 전환)
    @Override
    public void setTarget(LivingEntity t) {
        LivingEntity old = this.getTarget();
        super.setTarget(t);
        if (t == null || t == old || signalling || !(this.level() instanceof ServerLevel)) return;
        double R = SeaConfig.SAL_PACK_RADIUS.get();
        List<GuttedSalmonEntity> mates = this.level().getEntitiesOfClass(GuttedSalmonEntity.class, this.getBoundingBox().inflate(R), x -> x != this && x.isAlive());
        if (mates.stream().anyMatch(m -> m.getTarget() == t)) return;                  // 이미 무리가 알고 있음
        signalT = SeaConfig.SAL_SIGNAL_TICKS.get();
        pulse(FX_SIGNAL);
        this.playSound(SoundEvents.SALMON_FLOP, 1.0F, 0.6F);
        for (GuttedSalmonEntity m : mates) {
            if (m.getTarget() != null) continue;
            m.signalling = true; m.setTarget(t); m.signalling = false;
            m.getLookControl().setLookAt(t, 60, 60);
        }
    }

    /** 울음 돌고래 초음파: 반경 안의 아귀어가 가장 먼저 빠르게 몰려옴 */
    public static void onSonar(ServerLevel sl, Vec3 at, double R) {
        for (GuttedSalmonEntity s : sl.getEntitiesOfClass(GuttedSalmonEntity.class, new net.minecraft.world.phys.AABB(at, at).inflate(R), GuttedSalmonEntity::isAlive)) {
            s.rushTo = at; s.rushT = SeaConfig.SAL_SONAR_RUSH.get();
        }
    }

    // ---------------------------------------------------------------- 틱
    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel sl) || !this.isAlive()) return;
        if (latchCd > 0) latchCd--;
        if (vortexCd > 0) vortexCd--;
        if (landBiteCd > 0) landBiteCd--;
        if (rushT > 0) rushT--;
        if (!this.isInWaterOrBubble()) { tickLand(sl); return; }
        dryTick = 0;
        LivingEntity t = this.getTarget();
        if (latchT >= 0) { tickLatch(sl); return; }
        tickRush(sl);
        if (signalT > 0) {                                                              // 무리 신호: 제자리에서 몸을 떪
            signalT--;
            this.getNavigation().stop();
            this.setDeltaMovement(this.getDeltaMovement().scale(0.7));
            if (t != null) this.getLookControl().setLookAt(t, 60, 60);
            return;
        }
        if (scatterT > 0) {                                                             // 동료가 죽음: 사방으로 흩어짐
            scatterT--;
            Vec3 from = scatterFrom != null ? scatterFrom : this.position();
            Vec3 away = this.position().subtract(from).add(this.random.nextGaussian() * 0.3, 0, this.random.nextGaussian() * 0.3);
            if (away.lengthSqr() < 1.0E-3) away = new Vec3(1, 0, 0);
            away = away.normalize();
            if (this.tickCount % 5 == 0) this.getNavigation().moveTo(this.getX() + away.x * 8, this.getY() + away.y * 3, this.getZ() + away.z * 8, dash());
            return;
        }
        if (fleeT > 0) {                                                                // 히트앤런: 도망 (빠른 헤엄)
            fleeT--;
            if (t != null && this.tickCount % 4 == 0) {
                Vec3 away = this.position().subtract(t.position()).normalize();
                this.getNavigation().moveTo(this.getX() + away.x * 7, this.getY() + away.y * 2, this.getZ() + away.z * 7, dash());
            }
            return;
        }
        if (t == null || !t.isAlive()) { setOrbit(false); vortexStart = -1; return; }
        if (strikeT < 0 && !orbiting()) tryLatch(t);
        if (latchT >= 0) return;
        tickVortex(sl, t);
    }

    // ---- 2) 소용돌이
    private void setOrbit(boolean b) { if (orbiting() != b) this.entityData.set(ORBIT, b); }
    private void tickVortex(ServerLevel sl, LivingEntity t) {
        if (!t.isInWaterOrBubble()) { setOrbit(false); vortexStart = -1; return; }
        List<GuttedSalmonEntity> p = pack(t);
        p.removeIf(x -> x.latchT >= 0 || x.fleeT > 0);
        if (!p.contains(this)) p.add(this);
        p.sort(Comparator.comparingInt(GuttedSalmonEntity::getId));
        GuttedSalmonEntity leader = p.get(0);
        if (p.size() < SeaConfig.SAL_VORTEX_MIN.get() || leader.vortexCd > 0) {
            if (orbiting()) { setOrbit(false); }
            if (leader == this) vortexStart = -1;
            return;
        }
        if (leader.vortexStart < 0) leader.vortexStart = (int) sl.getGameTime();
        int el = (int) (sl.getGameTime() - leader.vortexStart), T = SeaConfig.SAL_VORTEX_TICKS.get();
        if (el < T) {
            setOrbit(true);
            strikeT = -1;
            float k = el / (float) T;                                                   // 점점 빨라지고 좁아짐 (피할 타이밍이 보이게)
            double R = Mth.lerp(k, SeaConfig.SAL_VORTEX_RADIUS_MAX.get(), SeaConfig.SAL_VORTEX_RADIUS_MIN.get());
            int idx = p.indexOf(this);
            double a = idx * (Math.PI * 2 / p.size()) + (0.08 * el + 0.12 * el * k);
            Vec3 want = t.position().add(Math.cos(a) * R, t.getBbHeight() * 0.55 + Math.sin(el * 0.3 + idx) * 0.3, Math.sin(a) * R);
            Vec3 d = want.subtract(this.position());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.5).add(d.scale(0.2 + 0.15 * k)));
            this.getLookControl().setLookAt(want.x + -Math.sin(a), want.y, want.z + Math.cos(a));
            if (leader == this && el % 2 == 0) {                                        // 탁한 물: 상대 눈앞을 가림
                Vec3 eye = t.getEyePosition();
                sl.sendParticles(MURK, eye.x, eye.y, eye.z, 5 + (int) (k * 8), 0.9, 0.5, 0.9, 0);
                sl.sendParticles(ParticleTypes.BUBBLE, t.getX(), t.getY() + 0.5, t.getZ(), 4, R * 0.5, 0.4, R * 0.5, 0.05);
            }
        } else if (orbiting()) {                                                        // 모두 동시에 안쪽으로 돌진해 묾
            setOrbit(false);
            if (strikeT < 0) { strikeT = 0; strikeTarget = t; strikeCd = strikeCooldown(); vortexBite = true; beginStrike(t); }
            if (leader == this) { vortexStart = -1; vortexCd = SeaConfig.SAL_VORTEX_COOLDOWN.get(); }
        }
    }

    // ---- ⑨ 물 밖: 퍼덕이며 2칸 안을 묾, 초당 체력 1씩 마름
    private void tickLand(ServerLevel sl) {
        setOrbit(false);
        if (latchT >= 0) endLatch(false);
        if (++dryTick % 20 == 0) this.hurt(this.damageSources().dryOut(), SeaConfig.SAL_DRY_DAMAGE.get().floatValue());
        if (landBiteCd <= 0) {
            LivingEntity v = this.level().getNearestEntity(LivingEntity.class, net.minecraft.world.entity.ai.targeting.TargetingConditions.forCombat().selector(InfectedHumanEntity::isPrey),
                    this, this.getX(), this.getY(), this.getZ(), this.getBoundingBox().inflate(SeaConfig.SAL_LAND_BITE_RANGE.get()));
            if (v != null && this.distanceTo(v) <= SeaConfig.SAL_LAND_BITE_RANGE.get()) {
                pulse(FX_BITE);
                if (v.hurt(this.damageSources().mobAttack(this), SeaConfig.SAL_LAND_BITE_DAMAGE.get().floatValue()))
                    this.playSound(ModSounds.SEA_BITE.get(), 0.8F, 1.5F);
                landBiteCd = 20;
            }
        }
    }
    @Override protected boolean driesOut() { return false; }                          // 마름은 tickLand 에서 (바로 초당 1)

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (latched()) amount *= SeaConfig.SAL_LATCH_DAMAGE_MULT.get().floatValue();
        boolean ok = super.hurt(src, amount);
        if (ok && !this.level().isClientSide && latchT >= 0) endLatch(true);          // 매달린 채 한 번 맞으면 떨어짐
        if (ok && this.level() instanceof ServerLevel && this.isAlive()) blood(this.position().add(0, 0.3, 0), 6, 0.15);
        return ok;
    }

    @Override
    public void die(DamageSource src) {
        super.die(src);
        if (latchT >= 0) endLatch(false);
        if (this.level() instanceof ServerLevel sl)                                     // 동료가 죽으면 흩어짐
            for (GuttedSalmonEntity s : sl.getEntitiesOfClass(GuttedSalmonEntity.class, this.getBoundingBox().inflate(SeaConfig.SAL_PACK_RADIUS.get() + 2), x -> x != this && x.isAlive())) {
                s.scatterT = SeaConfig.SAL_SCATTER.get(); s.scatterFrom = this.position(); s.setOrbit(false);
                if (s.latchT >= 0) s.endLatch(false);
            }
    }

    @Override protected int deathTicks() { return 40; }
    @Override protected double deathBuoyancy() { return 0.04; }                          // 배를 뒤집으며 떠오름
    @Override
    protected void tickDeath() {
        super.tickDeath();
        if (this.deathTime == deathTicks() - 1 && this.level() instanceof ServerLevel sl && SeaConfig.SAL_CORPSE.get())
            CorpseEntity.spawnFrom(sl, this);                                           // 1분 시체 (재탄생 · 탐식자 대상)
    }
    @Override protected boolean shouldDropLoot() { return false; }

    // ---------------------------------------------------------------- 행동 목표
    /** 초음파를 듣고 빠르게 몰려감 */
    private class RushGoal extends Goal {
        private int repath;
        RushGoal() { this.setFlags(EnumSet.of(Flag.MOVE)); }
        @Override public boolean canUse() { return rushT > 0 && rushTo != null && getTarget() == null; }
        @Override public boolean canContinueToUse() { return canUse() && position().distanceToSqr(rushTo) > 4.0; }
        @Override public void tick() { if (--repath <= 0) { repath = 8; getNavigation().moveTo(rushTo.x, rushTo.y, rushTo.z, dash()); } }
        @Override public void stop() { rushTo = null; rushT = 0; }
    }
    /** 상대가 없으면 근처(10칸) 촉수 포박충 곁으로 모여듦 (오래 붙어 있으면 합체 → 조수 아가리) */
    private class BinderGoal extends Goal {
        private TentacleBinderEntity host; private int repath;
        BinderGoal() { this.setFlags(EnumSet.of(Flag.MOVE)); }
        @Override public boolean canUse() {
            if (getTarget() != null || random.nextInt(20) != 0) return false;
            host = level().getEntitiesOfClass(TentacleBinderEntity.class, getBoundingBox().inflate(SeaConfig.SAL_PACK_RADIUS.get()), TentacleBinderEntity::isAlive).stream().findFirst().orElse(null);
            return host != null;
        }
        @Override public boolean canContinueToUse() { return host != null && host.isAlive() && getTarget() == null && distanceTo(host) > 1.5; }
        @Override public void tick() { if (--repath <= 0) { repath = 10; getNavigation().moveTo(host, 1.0); } }
        @Override public void stop() { host = null; }
    }
    /** 상대가 없으면 무리가 느슨하게 모여(1.5~3칸 간격) 같은 방향으로 헤엄 */
    private class SchoolGoal extends Goal {
        private int repath;
        SchoolGoal() { this.setFlags(EnumSet.of(Flag.MOVE)); }
        private List<GuttedSalmonEntity> mates() {
            return level().getEntitiesOfClass(GuttedSalmonEntity.class, getBoundingBox().inflate(SeaConfig.SAL_PACK_RADIUS.get()), x -> x != GuttedSalmonEntity.this && x.isAlive());
        }
        @Override public boolean canUse() { return getTarget() == null && random.nextInt(10) == 0 && !mates().isEmpty(); }
        @Override public boolean canContinueToUse() { return getTarget() == null && !getNavigation().isDone(); }
        @Override public void start() { repath = 0; tick(); }
        @Override public void tick() {
            if (--repath > 0) return;
            repath = 15 + random.nextInt(10);
            List<GuttedSalmonEntity> m = mates();
            if (m.isEmpty()) return;
            Vec3 c = Vec3.ZERO, v = Vec3.ZERO;
            for (GuttedSalmonEntity x : m) { c = c.add(x.position()); v = v.add(x.getDeltaMovement()); }
            c = c.scale(1.0 / m.size()); v = v.scale(1.0 / m.size());
            Vec3 me = position(), to = c.subtract(me);
            double d = to.length();
            Vec3 heading = v.lengthSqr() > 1.0E-4 ? v.normalize() : getLookAngle();
            Vec3 goal;
            if (d > 3.0) goal = c.add(heading.scale(2.0));                              // 너무 멀면 무리 쪽으로
            else if (d < 1.5 && d > 1.0E-3) goal = me.subtract(to.normalize().scale(2.0)).add(heading.scale(3.0));   // 너무 가까우면 벌림
            else goal = me.add(heading.scale(4.0)).add(random.nextGaussian(), random.nextGaussian() * 0.3, random.nextGaussian());
            getNavigation().moveTo(goal.x, goal.y, goal.z, 0.9);
        }
    }

    // ---------------------------------------------------------------- 클라이언트 연출 값
    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            orbAO = orbA; orbA += ((orbiting() ? 1.0F : 0.0F) - orbA) * 0.2F;
            latAO = latA; latA += ((latched() ? 1.0F : 0.0F) - latA) * 0.3F;
            turnAO = turnA;                                                             // 몸이 도는 속도 → 꼬리가 늦게 따라옴
            float yd = Mth.wrapDegrees(this.yBodyRot - this.yBodyRotO) * Mth.DEG_TO_RAD;
            turnA += (Mth.clamp(yd * 3.0F, -0.8F, 0.8F) - turnA) * 0.35F;
            outTicks = this.isInWaterOrBubble() ? 0 : outTicks + 1;
            dryAO = dryA; dryA = Mth.clamp(outTicks / 200.0F, 0.0F, 1.0F);
        }
    }
    public float getOrbitAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0, 1), orbAO, orbA); }
    public float getLatchAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0, 1), latAO, latA); }
    public float getTurnAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0, 1), turnAO, turnA); }
    public float getDryAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0, 1), dryAO, dryA); }
    /** 마리마다 물결 박자를 0~6틱 어긋나게 (12틱 주기 기준 라디안) */
    public float wavePhase() { return (Math.floorMod(this.getId() * 37, 7)) * (Mth.TWO_PI / 12.0F); }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.SALMON_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.SALMON_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.SALMON_DEATH; }
    @Override public float getVoicePitch() { return super.getVoicePitch() * 0.65F; }

    /** 자연 스폰: 물속, 수심 2~8칸 (강 · 얕은 바다) */
    public static boolean spawnRule(EntityType<GuttedSalmonEntity> t, ServerLevelAccessor l, MobSpawnType r, BlockPos p, RandomSource rnd) {
        if (l.getDifficulty() == Difficulty.PEACEFUL || !checkWaterSpawn(2, l, p)) return false;
        if (r != MobSpawnType.NATURAL && r != MobSpawnType.CHUNK_GENERATION) return true;
        int depth = 0;
        BlockPos q = p;
        while (depth < 12 && l.getFluidState(q).is(net.minecraft.tags.FluidTags.WATER)) { depth++; q = q.above(); }
        BlockPos b = p;
        while (depth < 12 && l.getFluidState(b.below()).is(net.minecraft.tags.FluidTags.WATER)) { depth++; b = b.below(); }
        return depth <= SeaConfig.SAL_MAX_DEPTH.get();
    }
}
