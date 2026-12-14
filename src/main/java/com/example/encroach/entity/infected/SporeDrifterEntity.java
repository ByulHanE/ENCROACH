package com.example.encroach.entity.infected;

import com.example.encroach.SporeDrifterConfig;
import com.example.encroach.client.animation.SporeDrifterAnimations;
import com.example.encroach.client.model.SporeDrifterModel;
import com.example.encroach.core.EncroachData;
import com.example.encroach.core.NoiseEvents;
import com.example.encroach.effect.MyceliumEffect;
import com.example.encroach.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.*;

/**
 * 마나낭갈 (spore_drifter) — 감염된 살로 부풀린 거대한 가스 주머니 · 공중 확산자. 해파리처럼 떠서 바람 따라 마을 위를 떠돌며
 * 늘어뜨린 촉수로 쏘고 숨구멍에서 포자를 비처럼 뿌린다. '머리 위가 안전하지 않다'.
 *  감각: 빛 · 사람 무리(3명 이상)에 끌림(아래 32칸) · 소리 쪽으로 천천히 내려옴 · 아래쪽 원뿔 시야 24칸(위는 못 봄).
 *  기술(판정 = 애니메이션에서 잰 자리, 모델은 렌더러가 1.75칸 내려 그림 → 엔티티 발 = 주머니 밑):
 *  ① 포자 비(대상 위 4~8칸, 20틱부터 10틱마다 반경 4 원기둥 · 지붕 아래 안전) ② 촉수 쏘기 12틱(앞 1.5 · 아래 2.4) ③ 휘감아 들어 올리기 12틱(바로 아래)
 *  ④ 구더기 투하 14틱 ⑤ 가스 분사 회피 3틱 ⑥ 포자 장막(3마리 이상) ⑦ 터지는 죽음 30틱 / 불붙으면 3초 뒤 불꽃으로 터짐.
 *  약점: 열린 숨구멍(포자 비 중) · 눈 ×2 · 불. 넉백 저항 0. 수치: config/encroach-spore-drifter.toml
 */
public class SporeDrifterEntity extends Monster implements SporeDrifterModel.Animated {
    private static final EntityDataAccessor<Byte> FLAGS = SynchedEntityData.defineId(SporeDrifterEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> CARGO = SynchedEntityData.defineId(SporeDrifterEntity.class, EntityDataSerializers.BYTE);
    private static final int F_DESCEND = 1, F_LIFT = 2, F_BURN = 4;
    private static final byte EV_RAIN = 81, EV_STING = 82, EV_DROP = 83, EV_JET = 84;
    /** 렌더러가 모델을 이만큼(칸) 내려 그림 — 판정 높이 계산에도 씀 */
    public static final double MODEL_DOWN = 1.75;

    public final AnimationState drift = new AnimationState(), descend = new AnimationState(), rain = new AnimationState(), sting = new AnimationState(),
            lift = new AnimationState(), drop = new AnimationState(), jet = new AnimationState(), hurtA = new AnimationState(), burning = new AnimationState(),
            death = new AnimationState();

    private int rainT = -1, stingT = -1, liftT = -1, dropT = -1, jetT = -1, burnT = -1;
    private int rainCd = 100, stingCd, liftCd = 100, dropCd = 200, jetCd, regrowT, retarget;
    private LivingEntity held;
    private Vec3 jetDir = Vec3.ZERO, lure;
    private boolean burned;

    public SporeDrifterEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 12;
        this.setNoGravity(true);
        this.moveControl = new net.minecraft.world.entity.ai.control.FlyingMoveControl(this, 10, true);
        var h = this.getAttribute(Attributes.MAX_HEALTH); if (h != null) { h.setBaseValue(SporeDrifterConfig.HEALTH.get()); this.setHealth(SporeDrifterConfig.HEALTH.get().floatValue()); }
        var d = this.getAttribute(Attributes.ATTACK_DAMAGE); if (d != null) d.setBaseValue(SporeDrifterConfig.STING_DMG.get());
    }
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.06).add(Attributes.FLYING_SPEED, 0.12)
                .add(Attributes.ATTACK_DAMAGE, 4).add(Attributes.FOLLOW_RANGE, 40).add(Attributes.KNOCKBACK_RESISTANCE, 0);
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(FLAGS, (byte) 0); b.define(CARGO, (byte) 3); }
    private boolean flag(int bit) { return (this.entityData.get(FLAGS) & bit) != 0; }
    private void flag(int bit, boolean on) { byte f = this.entityData.get(FLAGS); byte n = (byte) (on ? f | bit : f & ~bit); if (n != f) this.entityData.set(FLAGS, n); }
    @Override protected void registerGoals() { }                                               // 떠다니기 · 기술은 아래 tick 에서 직접
    @Override public boolean causeFallDamage(float d, float m, DamageSource s) { return false; }
    @Override protected void checkFallDamage(double y, boolean g, net.minecraft.world.level.block.state.BlockState s, BlockPos p) {}
    @Override public boolean onClimbable() { return false; }
    @Override public boolean isPushedByFluid() { return false; }
    @Override public boolean removeWhenFarAway(double d) { return held == null && super.removeWhenFarAway(d); }
    @Override
    public void travel(Vec3 in) {                                                              // 중력 없이 둥실: 속도를 그대로 쓰고 공기 저항만
        if (!this.isEffectiveAi() && !this.level().isClientSide) return;
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
        this.calculateEntityAnimation(false);
    }

    // ================================================================ Animated
    @Override public AnimationState driftState() { return drift; }
    @Override public AnimationState descendState() { return descend; }
    @Override public AnimationState spore_rainState() { return rain; }
    @Override public AnimationState stingState() { return sting; }
    @Override public AnimationState liftState() { return lift; }
    @Override public AnimationState drop_cargoState() { return drop; }
    @Override public AnimationState jetState() { return jet; }
    @Override public AnimationState hurtState() { return hurtA; }
    @Override public AnimationState burningState() { return burning; }
    @Override public AnimationState deathState() { return death; }
    @Override public int cargoShown() { return this.entityData.get(CARGO); }

    @Override
    public void handleEntityEvent(byte id) {
        switch (id) {
            case EV_RAIN -> rain.start(this.tickCount);
            case EV_STING -> sting.start(this.tickCount);
            case EV_DROP -> drop.start(this.tickCount);
            case EV_JET -> jet.start(this.tickCount);
            default -> super.handleEntityEvent(id);
        }
    }
    @Override public void handleDamageEvent(DamageSource src) { super.handleDamageEvent(src); hurtA.start(this.tickCount); }
    private void ev(byte id) { this.level().broadcastEntityEvent(this, id); }
    private int hurtEnd;
    private void clientAnim() {
        if (!this.isAlive()) { death.startIfStopped(this.tickCount); return; }
        drift.startIfStopped(this.tickCount);
        if (flag(F_DESCEND)) descend.startIfStopped(this.tickCount); else descend.stop();
        if (flag(F_LIFT)) lift.startIfStopped(this.tickCount); else lift.stop();
        if (flag(F_BURN)) burning.startIfStopped(this.tickCount); else burning.stop();
        if (hurtA.isStarted() && hurtA.getAccumulatedTime() > SporeDrifterAnimations.HURT_LENGTH_TICKS * 50L) hurtA.stop();
        if (this.random.nextInt(6) == 0) {                                                     // 숨구멍에서 새는 포자
            Vec3 p = this.position().add((this.random.nextDouble() - 0.5) * 1.6, 0.6 + this.random.nextDouble() * 1.4, (this.random.nextDouble() - 0.5) * 1.6);
            this.level().addParticle(ParticleTypes.CRIMSON_SPORE, p.x, p.y, p.z, 0, -0.01, 0);
        }
        if (rain.isStarted() && rain.getAccumulatedTime() > SporeDrifterAnimations.SPORE_RAIN_SPRAY_START_TICK * 50L && rain.getAccumulatedTime() < SporeDrifterAnimations.SPORE_RAIN_LENGTH_TICKS * 50L)
            for (int i = 0; i < 4; i++) {                                                     // 포자 비
                double a = this.random.nextDouble() * Math.PI * 2, r = this.random.nextDouble() * SporeDrifterConfig.RAIN_R.get();
                this.level().addParticle(ParticleTypes.CRIMSON_SPORE, this.getX() + Math.cos(a) * r, this.getY() - this.random.nextDouble() * 3, this.getZ() + Math.sin(a) * r, 0, -0.12, 0);
                this.level().addParticle(new DustParticleOptions(new Vector3f(0.55F, 0.47F, 0.35F), 1.2F), this.getX() + Math.cos(a) * r * 0.8, this.getY() + 0.2, this.getZ() + Math.sin(a) * r * 0.8, 0, -0.2, 0);
            }
        if (flag(F_BURN) && this.random.nextInt(2) == 0) this.level().addParticle(ParticleTypes.FLAME, this.getX() + (this.random.nextDouble() - 0.5) * 1.6, this.getY() + 0.5 + this.random.nextDouble() * 1.5, this.getZ() + (this.random.nextDouble() - 0.5) * 1.6, 0, 0.03, 0);
    }

    // ================================================================ 틱
    private boolean busy() { return rainT >= 0 || stingT >= 0 || liftT >= 0 || dropT >= 0 || jetT >= 0 || burnT >= 0; }
    @Override
    public void tick() {
        super.tick();
        this.setNoGravity(true);
        if (this.level().isClientSide) { clientAnim(); return; }
        if (!(this.level() instanceof ServerLevel sl) || !this.isAlive()) return;
        if (rainCd > 0) rainCd--;
        if (stingCd > 0) stingCd--;
        if (liftCd > 0) liftCd--;
        if (dropCd > 0) dropCd--;
        if (jetCd > 0) jetCd--;
        int cargo = this.entityData.get(CARGO);                                                  // 덩어리가 다시 맺힘
        if (cargo < SporeDrifterConfig.CARGO_MAX.get() && ++regrowT >= SporeDrifterConfig.CARGO_REGROW.get() * 20) { regrowT = 0; this.entityData.set(CARGO, (byte) (cargo + 1)); }
        // 불붙음: 3초 뒤 불꽃으로 터짐
        if (burnT < 0 && !burned && (this.isOnFire() || this.isInLava())) { burnT = 0; flag(F_BURN, true); releaseHeld(); rainT = stingT = dropT = jetT = -1; this.playSound(SoundEvents.CREEPER_PRIMED, 1.2F, 0.5F); }
        if (burnT >= 0) {
            burnT++;
            this.setDeltaMovement(this.getDeltaMovement().add((this.random.nextDouble() - 0.5) * 0.05, 0.01, (this.random.nextDouble() - 0.5) * 0.05));
            if (burnT >= SporeDrifterConfig.BURN_FUSE.get() * 20) { fireBurst(sl); return; }
            return;
        }
        LivingEntity t = this.getTarget();
        if (t != null && (!t.isAlive() || t instanceof Player p && (p.isCreative() || p.isSpectator()) || t.distanceTo(this) > 48)) { this.setTarget(null); t = null; }
        if (--retarget <= 0) { retarget = 20; if (t == null) t = acquire(sl); }
        tickJet(sl);
        tickLift(sl, t);
        tickSting(sl, t);
        tickRain(sl, t);
        tickDrop(sl, t);
        if (!busy()) steer(sl, t);
        else if (liftT < 0 && jetT < 0) this.setDeltaMovement(this.getDeltaMovement().scale(0.6));
        flag(F_DESCEND, t != null && !busy() && this.getY() - t.getY() < 9 && this.getDeltaMovement().y < -0.01);
        if (this.tickCount % 60 == 17) this.playSound(SoundEvents.SLIME_SQUISH, 0.4F, 0.4F);
    }

    // ---------------------------------------------------------------- 감각: 아래 원뿔 시야 · 빛과 사람 무리 · 소리
    private LivingEntity acquire(ServerLevel sl) {
        double sight = SporeDrifterConfig.SIGHT.get();
        LivingEntity best = null; double bd = Double.MAX_VALUE;
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(sight, sight + 8, sight), InfectedHumanEntity::isPrey)) {
            if (e instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
            double dy = this.getY() - e.getEyeY(), h = Math.hypot(e.getX() - this.getX(), e.getZ() - this.getZ());
            if (dy < 1.0 || dy < h * 0.35) continue;                                          // 위쪽 · 옆 높이는 거의 못 봄 (아래 원뿔)
            if (e.distanceTo(this) > sight || !this.hasLineOfSight(e)) continue;
            double d = e.distanceTo(this);
            if (d < bd) { bd = d; best = e; }
        }
        if (best != null) { this.setTarget(best); this.playSound(SoundEvents.SLIME_SQUISH, 1.2F, 0.3F); return best; }
        lure = null;
        // 빛 · 사람 무리(3명 이상): 그 위로 흘러감
        double L = SporeDrifterConfig.LIGHT.get();
        List<LivingEntity> prey = sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(L, L + 16, L), e -> InfectedHumanEntity.isPrey(e) && e.getY() < this.getY());
        for (LivingEntity e : prey) {
            int near = 0; for (LivingEntity o : prey) if (o.distanceToSqr(e) < 64) near++;
            boolean lit = sl.getBrightness(LightLayer.BLOCK, e.blockPosition()) >= 10 || e.isOnFire();
            if (near >= 3 || lit) { lure = e.position(); break; }
        }
        // 소리: 들은 자리 쪽으로 천천히 내려옴
        var pd = this.getPersistentData();
        if (lure == null && pd.contains(NoiseEvents.KEY_UNTIL) && pd.getLong(NoiseEvents.KEY_UNTIL) > sl.getGameTime()) lure = Vec3.atCenterOf(BlockPos.of(pd.getLong(NoiseEvents.KEY_POS)));
        return null;
    }

    // ---------------------------------------------------------------- 이동: 바람 · 높이 · 대상 위로
    private static Vec3 wind(ServerLevel sl) {
        long k = sl.getGameTime() / 12000L;                                                    // 10분마다 바뀌는 바람
        double a = (new Random(k * 0x9E3779B97F4A7C15L ^ sl.getSeed()).nextDouble()) * Math.PI * 2;
        return new Vec3(Math.cos(a), 0, Math.sin(a));
    }
    private double ground(ServerLevel sl, double x, double z) { return sl.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z)); }
    private void steer(ServerLevel sl, LivingEntity t) {
        Vec3 goal; double speed;
        if (t != null) {
            boolean alone = sl.getEntitiesOfClass(LivingEntity.class, t.getBoundingBox().inflate(6), e -> e != t && InfectedHumanEntity.isPrey(e)).isEmpty();
            boolean group = !alone && this.entityData.get(CARGO) > 0 && dropCd <= 0;
            double above;                                                                     // 대상 위 어디에 설지
            if (liftCd <= 0 && alone && highUp(sl, t)) above = t.getBbHeight() + 0.9;           // ③ 바로 위 (머리 위 약 1칸)
            else if (stingCd <= 0 && alone && rainCd > 0) above = 2.3;                          // ② 쏘기: 촉수 끝이 대상 높이에
            else if (group) above = 7;                                                          // ④ 무리 위
            else above = rainCd <= 0 ? 6 : 8;                                                    // ① 포자 비 높이(4~8)
            Vec3 tp = t.position();
            Vec3 off = Vec3.ZERO;
            if (above < 3 && stingCd <= 0 && !(liftCd <= 0 && alone && highUp(sl, t))) {       // 쏘기: 대상을 몸 앞 1.5칸에 둠
                Vec3 to = tp.subtract(this.position()).multiply(1, 0, 1);
                off = to.lengthSqr() < 1e-4 ? Vec3.ZERO : to.normalize().scale(-1.5);
            }
            goal = new Vec3(tp.x + off.x, tp.y + above, tp.z + off.z);
            speed = SporeDrifterConfig.DESCEND.get();
            face(tp);
        } else {
            boolean day = sl.isDay() && !sl.isRaining() && EncroachData.get(sl.getServer()).phase() < SporeDrifterConfig.SPAWN_PHASE.get() + 1;
            int lo = sl.isRaining() ? 8 : SporeDrifterConfig.CRUISE_MIN.get(), hi = sl.isRaining() ? 12 : SporeDrifterConfig.CRUISE_MAX.get();
            if (day) { lo += 20; hi += 20; }                                                    // 맑은 낮: 구름 높이로 올라가 거의 안 움직임
            double g = ground(sl, this.getX(), this.getZ());
            Vec3 w = wind(sl);
            if (lure != null) { w = lure.subtract(this.position()).multiply(1, 0, 1); w = w.lengthSqr() < 4 ? Vec3.ZERO : w.normalize(); g = Math.max(g, lure.y); lo = Math.min(lo, 10); hi = Math.min(hi, 14); }
            double y = Mth.clamp(this.getY(), g + lo, g + hi);
            goal = this.position().add(w.scale(day ? 0.3 : 3)).with(net.minecraft.core.Direction.Axis.Y, y + Math.sin(this.tickCount * 0.05) * 0.5);
            speed = SporeDrifterConfig.DRIFT.get() * (day ? 0.3 : 1);
            if (w.lengthSqr() > 1e-4) face(this.position().add(w));
        }
        Vec3 to = goal.subtract(this.position());
        double len = to.length();
        Vec3 want = len < 1e-3 ? Vec3.ZERO : to.scale(Math.min(speed, len * 0.2) / len);
        this.setDeltaMovement(this.getDeltaMovement().scale(0.85).add(want.scale(0.25)));     // 공기 저항(×0.9)과 합쳐 거의 want 속도
    }
    private void face(Vec3 p) {
        Vec3 to = p.subtract(this.position());
        if (to.horizontalDistanceSqr() < 1e-4) return;
        float yaw = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90F;
        float y = Mth.approachDegrees(this.getYRot(), yaw, 4F);                                 // 지느러미로 천천히 방향을 틂
        this.setYRot(y); this.yBodyRot = y; this.yHeadRot = y;
    }
    /** 대상이 높은 곳(벽 · 탑 위, 아래가 3칸 넘게 비었음) */
    private boolean highUp(ServerLevel sl, LivingEntity t) {
        double g = t.getY();
        for (int[] o : new int[][]{{2, 0}, {-2, 0}, {0, 2}, {0, -2}}) {
            BlockPos p = BlockPos.containing(t.getX() + o[0], g - 1, t.getZ() + o[1]);
            int air = 0; while (air < 4 && sl.isEmptyBlock(p.below(air))) air++;
            if (air >= 3) return true;
        }
        return false;
    }
    /** 몸 기준 (앞 f, 위 u, 오른쪽 r) 칸 → 월드 */
    private Vec3 local(double f, double u, double r) {
        float yr = this.getYRot() * Mth.DEG_TO_RAD;
        double fx = -Mth.sin(yr), fz = Mth.cos(yr);
        return new Vec3(this.getX() + fx * f - fz * r, this.getY() + u, this.getZ() + fz * f + fx * r);
    }
    private List<LivingEntity> victims(Vec3 c, double r) {
        return this.level().getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r + 1),
                e -> e != this && e.isAlive() && !InfectedHumanEntity.isInfected(e) && e.getBoundingBox().distanceToSqr(c) <= r * r);
    }

    // ---------------------------------------------------------------- ① 포자 비 · ⑥ 포자 장막
    private void tickRain(ServerLevel sl, LivingEntity t) {
        if (rainT >= 0) {
            rainT++;
            int s = SporeDrifterAnimations.SPORE_RAIN_SPRAY_START_TICK;
            if (rainT >= s && (rainT - s) % 10 == 0) {
                double R = SporeDrifterConfig.RAIN_R.get();
                double g = ground(sl, this.getX(), this.getZ());
                AABB col = new AABB(this.getX() - R, Math.min(g, this.getY()) - 3, this.getZ() - R, this.getX() + R, this.getY(), this.getZ() + R);
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, col, e -> !InfectedHumanEntity.isInfected(e) && e.isAlive()
                        && Math.hypot(e.getX() - this.getX(), e.getZ() - this.getZ()) <= R)) {
                    if (e instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
                    if (!underOpen(sl, e)) continue;                                             // 지붕 아래는 안전
                    MyceliumEffect.inhale(e, 1);                                                 // 포자 비: 방독면이 막음 (12/11)
                }
                markRained(sl, this.position(), R);
            }
            if (rainT >= SporeDrifterAnimations.SPORE_RAIN_LENGTH_TICKS) rainT = -1;
            return;
        }
        if (t == null || busy() || rainCd > 0) return;
        double dy = this.getY() - t.getY(), h = Math.hypot(t.getX() - this.getX(), t.getZ() - this.getZ());
        if (dy < 3.5 || dy > 9.5 || h > SporeDrifterConfig.RAIN_R.get() * 0.8) return;
        rainT = 0; rainCd = SporeDrifterConfig.RAIN_CD.get(); ev(EV_RAIN);
        this.playSound(SoundEvents.PUFFER_FISH_BLOW_UP, 1.5F, 0.4F);
        // ⑥ 32칸 안에 동료가 충분하면 함께 뿜어 포자 구름
        List<SporeDrifterEntity> pack = sl.getEntitiesOfClass(SporeDrifterEntity.class, this.getBoundingBox().inflate(32), SporeDrifterEntity::isAlive);
        if (pack.size() >= SporeDrifterConfig.VEIL_MIN.get() && !veiled(sl, this.position())) {
            for (SporeDrifterEntity o : pack) if (o != this && !o.busy() && o.burnT < 0) { o.rainT = 0; o.rainCd = SporeDrifterConfig.RAIN_CD.get(); o.ev(EV_RAIN); }
            VEILS.computeIfAbsent(sl, k -> new ArrayList<>()).add(new Zone(this.position(), SporeDrifterConfig.VEIL_R.get(), sl.getGameTime() + SporeDrifterConfig.VEIL_SECONDS.get() * 20L));
            sl.playSound(null, this.blockPosition(), SoundEvents.ELDER_GUARDIAN_CURSE, net.minecraft.sounds.SoundSource.HOSTILE, 1.5F, 0.4F);
        }
    }
    private static boolean underOpen(ServerLevel sl, LivingEntity e) {
        return sl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, e.getBlockX(), e.getBlockZ()) <= e.getEyeY() + 0.5;
    }

    // ---------------------------------------------------------------- ② 촉수 쏘기
    private void tickSting(ServerLevel sl, LivingEntity t) {
        if (stingT >= 0) {
            stingT++;
            if (t != null && stingT < SporeDrifterAnimations.STING_HIT_TICK) face(t.position());
            if (stingT == SporeDrifterAnimations.STING_HIT_TICK) {                           // 촉수 끝: 앞 1.52 · 모델 발 아래 0.65 → 엔티티 기준 아래 2.4
                for (LivingEntity e : victims(local(1.52, -MODEL_DOWN - 0.65, 0), 0.9)) {
                    if (e.hurt(this.damageSources().mobAttack(this), (float) (double) SporeDrifterConfig.STING_DMG.get())) {
                        MyceliumEffect.stack(e);
                        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 10));   // 0.5초 마비
                        e.addEffect(new MobEffectInstance(MobEffects.JUMP, 10, 250, false, false));
                    }
                }
                this.playSound(SoundEvents.TRIDENT_HIT, 0.9F, 0.6F);
            }
            if (stingT >= SporeDrifterAnimations.STING_LENGTH_TICKS) stingT = -1;
            return;
        }
        if (t == null || busy() || stingCd > 0) return;
        Vec3 tip = local(1.52, -MODEL_DOWN - 0.65, 0);
        if (t.getBoundingBox().distanceToSqr(tip) > 1.6 * 1.6) return;                         // 대상이 쏘는 자리 근처 (3칸 안)
        stingT = 0; stingCd = SporeDrifterConfig.STING_CD.get(); ev(EV_STING);
    }

    // ---------------------------------------------------------------- ③ 휘감아 들어 올리기
    private void tickLift(ServerLevel sl, LivingEntity t) {
        if (liftT >= 0) {
            liftT++;
            this.setDeltaMovement(Vec3.ZERO);
            if (liftT == SporeDrifterAnimations.LIFT_GRAB_TICK) {                             // 갈고리 끝: 몸통 바로 아래 (모델 발 위 0.8~1.3칸)
                List<LivingEntity> v = victims(local(0.25, -MODEL_DOWN + 1.07, 0), 0.9);
                if (v.isEmpty()) { liftT = -1; flag(F_LIFT, false); return; }
                held = v.get(0);
                this.playSound(SoundEvents.SLIME_ATTACK, 1.0F, 0.5F);
            }
            if (held != null) {
                if (!held.isAlive()) { releaseHeld(); return; }
                int k = liftT - SporeDrifterAnimations.LIFT_GRAB_TICK;
                if (k <= 20) this.setDeltaMovement(0, 0.15, 0);                                 // 3칸 들어 올림
                Vec3 at = local(0.2, -MODEL_DOWN + 0.6 - held.getBbHeight(), 0);
                held.setDeltaMovement(at.subtract(held.position()).scale(0.5));
                held.hurtMarked = true; held.resetFallDistance();
                if (k >= 60) { held.fallDistance = 0; releaseHeld(); }                          // 3초 뒤 놓음 (낙하 피해는 바닐라)
            }
            return;
        }
        if (t == null || busy() || liftCd > 0) return;
        Vec3 grab = local(0.25, -MODEL_DOWN + 1.07, 0);
        if (t.getBoundingBox().distanceToSqr(grab) > 1.0) return;                              // 바로 아래 1칸
        liftT = 0; liftCd = SporeDrifterConfig.LIFT_CD.get(); flag(F_LIFT, true);
    }
    private void releaseHeld() {
        if (held != null) { held.setDeltaMovement(held.getDeltaMovement().multiply(1, 0, 1)); held.hurtMarked = true; }
        held = null;
        if (liftT >= 0) { liftT = -1; flag(F_LIFT, false); }
    }

    // ---------------------------------------------------------------- ④ 구더기 투하
    private void tickDrop(ServerLevel sl, LivingEntity t) {
        if (dropT >= 0) {
            dropT++;
            if (dropT == SporeDrifterAnimations.DROP_CARGO_DROP_TICK) {
                int n = this.entityData.get(CARGO);
                for (int i = 0; i < n; i++) {
                    BroodMaggotEntity m = ModEntities.BROOD_MAGGOT.get().create(sl);
                    if (m == null) continue;
                    Vec3 at = local(-0.37 + (i - 1) * 0.3, -MODEL_DOWN + 0.94, -0.6 + i * 0.4);
                    m.moveTo(at.x, at.y, at.z, this.random.nextFloat() * 360, 0);
                    m.finalizeSpawn(sl, sl.getCurrentDifficultyAt(m.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
                    m.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0));             // 덩어리째 떨어져 땅에서 터짐
                    if (t != null) m.setTarget(t);
                    sl.addFreshEntity(m);
                }
                this.entityData.set(CARGO, (byte) 0); regrowT = 0;
                this.playSound(SoundEvents.SLIME_SQUISH, 1.2F, 0.5F);
            }
            if (dropT >= SporeDrifterAnimations.DROP_CARGO_LENGTH_TICKS) dropT = -1;
            return;
        }
        if (t == null || busy() || dropCd > 0 || this.entityData.get(CARGO) <= 0) return;
        double dy = this.getY() - t.getY(), h = Math.hypot(t.getX() - this.getX(), t.getZ() - this.getZ());
        int group = sl.getEntitiesOfClass(LivingEntity.class, t.getBoundingBox().inflate(6), InfectedHumanEntity::isPrey).size();
        if (group < 2 || dy < 4 || dy > 12 || h > 3) return;                                   // 대상 무리 바로 위
        dropT = 0; dropCd = SporeDrifterConfig.DROP_CD.get(); ev(EV_DROP);
    }

    // ---------------------------------------------------------------- ⑤ 가스 분사 회피
    private void tickJet(ServerLevel sl) {
        if (jetT < 0) return;
        jetT++;
        if (jetT == SporeDrifterAnimations.JET_JET_TICK) {
            this.setDeltaMovement(jetDir.x * 0.42, 0.32, jetDir.z * 0.42);                    // 반대쪽 4칸 · 위로 3칸
            sl.sendParticles(ParticleTypes.CRIMSON_SPORE, this.getX() - jetDir.x, this.getY() + 1, this.getZ() - jetDir.z, 30, 0.3, 0.3, 0.3, 0.1);
            this.playSound(SoundEvents.PUFFER_FISH_BLOW_OUT, 1.4F, 0.5F);
        }
        if (jetT >= SporeDrifterAnimations.JET_LENGTH_TICKS) jetT = -1;
    }

    // ---------------------------------------------------------------- 맞음 · 약점
    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (this.level().isClientSide) return super.hurt(src, amount);
        if (src.is(net.minecraft.tags.DamageTypeTags.IS_FIRE) && burnT < 0 && !burned && this.level() instanceof ServerLevel) { this.igniteForSeconds(4); }
        Vec3 at = src.getSourcePosition();
        if (at != null && src.getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile) {
            Vec3 eye = local(0, -MODEL_DOWN + 46 / 16.0, 15 / 16.0);
            if (at.distanceTo(eye) < 0.6) amount *= 2;                                         // 오른쪽 틈 속 눈
            else if (rainT >= SporeDrifterAnimations.SPORE_RAIN_SPRAY_START_TICK) amount *= 2; // 열린 숨구멍
        } else if (rainT >= SporeDrifterAnimations.SPORE_RAIN_SPRAY_START_TICK) amount *= 1.5F;
        boolean ok = super.hurt(src, amount);
        if (ok && this.isAlive() && this.level() instanceof ServerLevel) {
            if (held != null) releaseHeld();                                                    // 공격받으면 즉시 놓침
            if (src.getEntity() instanceof LivingEntity le && !InfectedHumanEntity.isInfected(le) && this.getTarget() == null) this.setTarget(le);
            if (jetCd <= 0 && burnT < 0 && at != null) {
                Vec3 away = this.position().subtract(at).multiply(1, 0, 1);
                jetDir = away.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : away.normalize();
                jetT = 0; jetCd = SporeDrifterConfig.JET_CD.get(); rainT = stingT = dropT = -1; ev(EV_JET);
            }
        }
        return ok;
    }

    // ---------------------------------------------------------------- ⑦ 터지는 죽음 · 불꽃 폭발
    @Override
    protected void tickDeath() {
        this.deathTime++;
        this.setDeltaMovement(this.getDeltaMovement().add(0, this.deathTime < 30 ? 0.0 : -0.04, 0));
        if (this.deathTime == SporeDrifterAnimations.DEATH_BURST_TICK && this.level() instanceof ServerLevel sl && !burned) sporeBurst(sl);
        if (this.deathTime >= 60 && !this.level().isClientSide && !this.isRemoved()) { this.level().broadcastEntityEvent(this, (byte) 60); this.remove(RemovalReason.KILLED); }
    }
    @Override public void die(DamageSource src) { releaseHeld(); super.die(src); this.setNoGravity(false); }
    private void sporeBurst(ServerLevel sl) {
        double R = SporeDrifterConfig.BURST_R.get();
        Vec3 c = this.position().add(0, 1.0, 0);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(R), e -> e.isAlive() && !InfectedHumanEntity.isInfected(e) && e.distanceToSqr(c) <= R * R)) {
            if (e instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
            e.hurt(this.damageSources().explosion(this, this), 4F);
            MyceliumEffect.stack(e); MyceliumEffect.inhale(e, 2);                               // 감염 수치 '대' — 방독면을 쓰면 들이마신 2 는 막음 (터진 조각 1 은 그대로 · 12/11)
        }
        sl.sendParticles(ParticleTypes.CRIMSON_SPORE, c.x, c.y, c.z, 160, R * 0.4, R * 0.3, R * 0.4, 0.05);
        sl.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y, c.z, 3, 0.5, 0.5, 0.5, 0);
        sl.playSound(null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, 0.6F);
        BlockPos g = BlockPos.containing(this.getX(), ground(sl, this.getX(), this.getZ()), this.getZ());
        PUDDLES.computeIfAbsent(sl, k -> new ArrayList<>()).add(new Zone(Vec3.atBottomCenterOf(g), 2.5, sl.getGameTime() + 600));   // 포자 웅덩이 30초
    }
    private void fireBurst(ServerLevel sl) {
        burned = true; burnT = -1; flag(F_BURN, false);
        double R = SporeDrifterConfig.BURST_R.get();
        Vec3 c = this.position().add(0, 1.0, 0);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(R), e -> e != this && e.isAlive() && e.distanceToSqr(c) <= R * R)) {
            if (InfectedHumanEntity.isInfected(e)) { e.hurt(this.damageSources().explosion(this, this), 8F); e.igniteForSeconds(5); }   // 주변 감염체까지 태움
            else e.igniteForSeconds(2);
        }
        sl.sendParticles(ParticleTypes.FLAME, c.x, c.y, c.z, 120, R * 0.35, R * 0.3, R * 0.35, 0.06);
        sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y, c.z, 1, 0, 0, 0, 0);
        sl.playSound(null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.8F);
        this.hurt(this.damageSources().onFire(), Float.MAX_VALUE);
    }

    // ================================================================ 구역: 포자 비 맞은 땅 · 포자 장막 · 포자 웅덩이
    private record Zone(Vec3 c, double r, long until) {}
    private static final Map<ServerLevel, List<Zone>> RAINED = new WeakHashMap<>(), VEILS = new WeakHashMap<>(), PUDDLES = new WeakHashMap<>();
    private static void markRained(ServerLevel sl, Vec3 c, double r) {
        List<Zone> l = RAINED.computeIfAbsent(sl, k -> new ArrayList<>());
        if (l.size() < 256) l.add(new Zone(c, r + 1, sl.getGameTime() + 600));
    }
    private static boolean in(Map<ServerLevel, List<Zone>> m, Level l, Vec3 p, boolean horizOnly) {
        if (!(l instanceof ServerLevel sl)) return false;
        List<Zone> z = m.get(sl);
        if (z == null) return false;
        long now = sl.getGameTime();
        for (Zone q : z) if (q.until > now && (horizOnly ? Math.hypot(p.x - q.c.x, p.z - q.c.z) : p.distanceTo(q.c)) <= q.r) return true;
        return false;
    }
    /** ① 포자 비를 맞은 땅(30초) — 여기서 죽으면 재탄생 확률 + */
    public static boolean rainedOn(Level l, Vec3 p) { return in(RAINED, l, p, true); }
    /** ⑥ 포자 구름 아래 — 감염체 기준 밤 */
    public static boolean veiled(Level l, Vec3 p) { return in(VEILS, l, p, true); }
    public static void onServerTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post e) {
        for (var m : List.of(RAINED, VEILS, PUDDLES)) for (var en : m.entrySet()) { long now = en.getKey().getGameTime(); en.getValue().removeIf(z -> z.until <= now); }
        for (var en : PUDDLES.entrySet()) {
            ServerLevel sl = en.getKey();
            if (sl.getGameTime() % 10 != 0) continue;
            for (Zone z : en.getValue()) {
                sl.sendParticles(ParticleTypes.CRIMSON_SPORE, z.c.x, z.c.y + 0.1, z.c.z, 4, z.r * 0.5, 0.05, z.r * 0.5, 0);
                if (sl.getGameTime() % 40 == 0)
                    for (LivingEntity le : sl.getEntitiesOfClass(LivingEntity.class, new AABB(z.c, z.c).inflate(z.r, 1, z.r), x -> x.onGround() && !InfectedHumanEntity.isInfected(x)))
                        MyceliumEffect.stack(le);                                               // 밟으면 감염 수치 '소'
            }
        }
        for (var en : VEILS.entrySet()) {
            ServerLevel sl = en.getKey();
            if (sl.getGameTime() % 5 != 0) continue;
            for (Zone z : en.getValue()) for (ServerPlayer p : sl.players()) if (Math.hypot(p.getX() - z.c.x, p.getZ() - z.c.z) < z.r + 16) {
                sl.sendParticles(p, ParticleTypes.CRIMSON_SPORE, true, z.c.x + (sl.random.nextDouble() - 0.5) * z.r * 2, z.c.y + 2, z.c.z + (sl.random.nextDouble() - 0.5) * z.r * 2, 8, 2, 1, 2, 0);
                if (Math.hypot(p.getX() - z.c.x, p.getZ() - z.c.z) < z.r && !p.hasEffect(MobEffects.DARKNESS)) p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, true, false));
            }
        }
    }

    // ================================================================ 저장 · 소리 · 스폰
    @Override
    public void addAdditionalSaveData(CompoundTag t) { super.addAdditionalSaveData(t); t.putByte("Cargo", this.entityData.get(CARGO)); t.putInt("Regrow", regrowT); }
    @Override
    public void readAdditionalSaveData(CompoundTag t) { super.readAdditionalSaveData(t); if (t.contains("Cargo")) this.entityData.set(CARGO, t.getByte("Cargo")); regrowT = t.getInt("Regrow"); }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.SLIME_SQUISH_SMALL; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.SLIME_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.PUFFER_FISH_BLOW_UP; }
    @Override public float getVoicePitch() { return 0.4F + this.random.nextFloat() * 0.1F; }
    @Override public int getAmbientSoundInterval() { return 160; }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor l, DifficultyInstance d, MobSpawnType r, SpawnGroupData g) {
        if (r == MobSpawnType.NATURAL || r == MobSpawnType.CHUNK_GENERATION) {                 // 땅에서 뽑혀도 하늘 12~20칸 위로
            int h = SporeDrifterConfig.CRUISE_MIN.get() + l.getRandom().nextInt(Math.max(1, SporeDrifterConfig.CRUISE_MAX.get() - SporeDrifterConfig.CRUISE_MIN.get()));
            BlockPos up = this.blockPosition().above(h);
            if (l.isEmptyBlock(up) && l.isEmptyBlock(up.above(2))) this.moveTo(this.getX(), up.getY(), this.getZ(), this.getYRot(), 0);
        }
        return super.finalizeSpawn(l, d, r, g);
    }
    /** 밤 · 비 오는 날 하늘 (잠식 3단계부터, 한 단계 위부터는 흐린 낮에도) */
    public static boolean spawnRule(EntityType<SporeDrifterEntity> type, ServerLevelAccessor l, MobSpawnType r, BlockPos p, RandomSource rnd) {
        if (r == MobSpawnType.SPAWNER || r == MobSpawnType.SPAWN_EGG || r == MobSpawnType.COMMAND) return true;
        if (l.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL || !l.canSeeSky(p)) return false;
        Level lv = l.getLevel();
        boolean night = !lv.isDay();
        return night || lv.isRaining();
    }
}
