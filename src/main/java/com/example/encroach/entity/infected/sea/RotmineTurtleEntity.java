package com.example.encroach.entity.infected.sea;

import com.example.encroach.SeaConfig;
import com.example.encroach.core.EncroachEvents;
import com.example.encroach.effect.MyceliumEffect;
import com.example.encroach.entity.infected.CorpseEntity;
import com.example.encroach.entity.infected.GasClouds;
import com.example.encroach.entity.infected.InfectedHumanEntity;
import com.example.encroach.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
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
import net.minecraft.world.entity.Entity;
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
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.EnumSet;

/**
 * 아스피도켈론 (rotmine_turtle, 구 물집 거북 blister_turtle — 기존 월드의 것은 자동으로 옮겨짐) — 바다 · 중급 · 잠식 3단계.
 *  바다 밑에서 오래 썩은 바다거북 시체를 균사가 차지해 되살린 것. 썩으며 생긴 부패 가스를 등껍질 틈의 가스 주머니 4개에 모아,
 *  몸 전체가 떠다니는 '살아 있는 기뢰'. 사냥감에게 돌진해 들러붙은 뒤 주머니를 터뜨린다. 주머니는 터뜨린 만큼 줄고 20초마다 하나씩 다시 차오름.
 *  기뢰 돌진: 조준(주머니가 먼저 부풂, 바닥에 경로) 0~10 → 목 집어넣기 10~20 → 돌진(틱당 0.6칸) → 부착·팽창 0.75초(1.5칸 멀어지면 풀림)
 *   → 폭발(반경 3 · 균사 · 부패 가스 구름) → 복귀. 빗나가면 돌아서 재조준, 벽에 부딪히면 기절, 연속 3번 뒤 지침(뒤집힘, 피해 2배)
 *  회전 돌진: 주머니 0개 또는 상대가 2칸 안 — 팽이처럼 돌며 굴러감(폭발 없음, 피해 5 + 밀침)
 *  방어: 앞·위 피해 50% 감소 (회전 중엔 모든 방향). 가스 주머니(각 체력 6)를 맞혀 터뜨리면 작은 폭발 + 거북도 피해 8 + 휘청
 *  위장 대기: 상대가 없으면 바닥에 내려앉아 지느러미·목을 접음 (가라앉은 기뢰처럼) → 8칸 안에 오면 떠오름
 *  사망 50틱: 늘어짐 → 남은 주머니 연쇄 폭발 → 판이 떨어지며 가라앉음. 1분 동안 시체로 남음. 드롭 없음. 모든 값: encroach-sea.toml [rotmine_turtle]
 */
public class RotmineTurtleEntity extends SeaInfected {
    public static final int FX_AIM = 0, FX_ATTACH = 1, FX_BLAST = 2, FX_POP = 3;
    static final int IDLE = 0, AIM = 1, RETRACT = 2, DASH = 3, ATTACH = 4, RECOVER = 5, TURN = 6, STUN = 7, SPINW = 8, SPIN = 9, DIZZY = 10, TIRED = 11, CAMO = 12, WAKE = 13, STAGGER = 14;
    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(RotmineTurtleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SACS = SynchedEntityData.defineId(RotmineTurtleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ACTIVE = SynchedEntityData.defineId(RotmineTurtleEntity.class, EntityDataSerializers.INT);
    /** 주머니 자리 (앞 f, 위 u, 오른쪽 r 블록): 0 앞 왼쪽 · 1 앞 오른쪽 · 2 뒤 왼쪽 · 3 뒤 오른쪽 (모델 sock0~3) */
    private static final double[][] SAC_AT = {{0.41, 0.87, -0.35}, {0.41, 0.87, 0.35}, {-0.41, 0.87, -0.35}, {-0.41, 0.87, 0.35}};
    private static final DustParticleOptions WARN = new DustParticleOptions(new Vector3f(0.85F, 0.05F, 0.05F), 1.1F);
    private static final DustParticleOptions GAS = new DustParticleOptions(new Vector3f(0.62F, 0.68F, 0.29F), 1.6F);

    private int stateT, dashes, spinCd = 60, rechargeT, idleT, stunLen;
    private final float[] sacHp = new float[4];
    private Vec3 dashDir = Vec3.ZERO, spinFrom;
    private LivingEntity grip;
    // 클라이언트 연출
    private float retA, retAO, tiredA, tiredAO, spinA, spinAO, camoA, camoAO, stunA, stunAO, spinAng, spinAngO;
    private final float[] fillA = new float[4], fillAO = new float[4], swellA = new float[4], swellAO = new float[4];

    public RotmineTurtleEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 12;
        stats(SeaConfig.TUR_HEALTH.get(), 0);
        var a = this.getAttribute(Attributes.ARMOR); if (a != null) a.setBaseValue(SeaConfig.TUR_ARMOR.get());
        var s = this.getAttribute(Attributes.MOVEMENT_SPEED); if (s != null) s.setBaseValue(SeaConfig.TUR_SPEED.get() * 0.9);
        var f = this.getAttribute(Attributes.FOLLOW_RANGE); if (f != null) f.setBaseValue(SeaConfig.TUR_FOLLOW.get());
        for (int k = 0; k < 4; k++) { sacHp[k] = SeaConfig.TUR_SAC_HP.get().floatValue(); fillA[k] = fillAO[k] = 1; }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 40.0).add(Attributes.MOVEMENT_SPEED, 0.9)
                .add(Attributes.ATTACK_DAMAGE, 0.0).add(Attributes.FOLLOW_RANGE, 20.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.5).add(Attributes.ARMOR, 6.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(STATE, IDLE);
        b.define(SACS, 15);
        b.define(ACTIVE, -1);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new ReturnToWaterGoal(this, 1.2));
        this.goalSelector.addGoal(2, new MineGoal());
        this.goalSelector.addGoal(6, new RandomSwimmingGoal(this, 0.7, 80) {
            @Override public boolean canUse() { return state() == IDLE && super.canUse(); }
        });
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false, InfectedHumanEntity::isPrey));
    }

    // ---------------------------------------------------------------- 상태 · 주머니
    int state() { return this.entityData.get(STATE); }
    private void setState(int s) { this.entityData.set(STATE, s); stateT = 0; }
    private int sacMask() { return this.entityData.get(SACS); }
    private boolean hasSac(int k) { return ((sacMask() >> k) & 1) != 0; }
    public int sacCount() { return Integer.bitCount(sacMask() & 15); }
    private void setSac(int k, boolean on) {
        int m = sacMask();
        this.entityData.set(SACS, on ? (m | (1 << k)) : (m & ~(1 << k)));
        if (on) sacHp[k] = SeaConfig.TUR_SAC_HP.get().floatValue();
    }
    private Vec3 sacPos(int k) { return local(SAC_AT[k][0], SAC_AT[k][1], SAC_AT[k][2]); }
    /** 돌진 방향에 가장 가까운 남은 주머니 */
    private int pickSac(Vec3 dir) {
        int best = -1; double bd = -9;
        for (int k = 0; k < 4; k++) {
            if (!hasSac(k)) continue;
            Vec3 d = sacPos(k).subtract(this.position()).multiply(1, 0, 1);
            double v = d.lengthSqr() < 1.0E-4 ? 0 : d.normalize().dot(dir);
            if (v > bd) { bd = v; best = k; }
        }
        return best;
    }
    private boolean tired() { return state() == TIRED; }
    private boolean spinning() { int s = state(); return s == SPIN || s == SPINW; }
    private boolean telegraph() { return SeaConfig.TUR_TELEGRAPH.get(); }

    // ---------------------------------------------------------------- 판단
    private class MineGoal extends Goal {
        MineGoal() { this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() { return true; }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void tick() {
            if (!(level() instanceof ServerLevel sl)) return;
            LivingEntity t = getTarget();
            if (t != null && (!t.isAlive() || !InfectedHumanEntity.isPrey(t))) { setTarget(null); t = null; }
            stateT++;
            switch (state()) {
                case IDLE -> idle(sl, t);
                case CAMO -> {
                    getNavigation().stop();
                    setDeltaMovement(getDeltaMovement().multiply(0.2, 1.0, 0.2).add(0, isInWater() ? -0.01 : 0, 0));
                    LivingEntity near = t != null ? t : sl.getNearestPlayer(getX(), getY(), getZ(), SeaConfig.TUR_CAMO.get(), true);
                    if (near != null && near.distanceTo(RotmineTurtleEntity.this) <= SeaConfig.TUR_CAMO.get() && InfectedHumanEntity.isPrey(near)) {
                        if (t == null) setTarget(near);
                        setState(WAKE); playSound(SoundEvents.TURTLE_SWIM, 1.2F, 0.6F);
                    }
                }
                case WAKE -> { setDeltaMovement(getDeltaMovement().add(0, 0.02, 0)); if (stateT >= 10) setState(IDLE); }
                case AIM -> aim(sl, t);
                case RETRACT -> {
                    getNavigation().stop(); setDeltaMovement(getDeltaMovement().scale(0.5));
                    if (stateT % 3 == 0) bubbles(sl, sacPos(entityData.get(ACTIVE) < 0 ? 0 : entityData.get(ACTIVE)), 3);
                    if (stateT >= 10) { setState(DASH); dashes++; playSound(ModSounds.ASPIDO_DASH.get(), 1.4F, 1.0F); }
                }
                case DASH -> dash(sl, t);
                case ATTACH -> attach(sl, t);
                case RECOVER -> { setDeltaMovement(getDeltaMovement().scale(0.8)); if (stateT >= 10) afterCharge(); }
                case TURN -> {                                                              // 지느러미를 펼쳐 급제동 → 몸을 크게 돌림
                    setDeltaMovement(getDeltaMovement().scale(0.6));
                    if (t != null) faceTo(t.position(), 18);
                    if (stateT >= 10) afterCharge();
                }
                case STUN, STAGGER, DIZZY -> { getNavigation().stop(); setDeltaMovement(getDeltaMovement().scale(0.7)); if (stateT >= stunLen) setState(IDLE); }
                case SPINW -> {                                                             // 머리·지느러미를 집어넣고 점점 빨리 돌기 시작 (0.6초)
                    getNavigation().stop(); setDeltaMovement(getDeltaMovement().scale(0.5));
                    if (telegraph() && stateT % 3 == 0) ring(sl, position(), 1.3);
                    if (stateT >= 12) { setState(SPIN); spinFrom = position(); playSound(ModSounds.ASPIDO_SPIN.get(), 1.3F, 1.0F); }
                }
                case SPIN -> spin(sl, t);
                case TIRED -> {
                    getNavigation().stop(); setDeltaMovement(getDeltaMovement().multiply(0.3, 1.0, 0.3));
                    if (stateT == 1 || stateT == SeaConfig.TUR_TIRED.get() + 10) playSound(ModSounds.ASPIDO_FLIP.get(), 1.2F, 1.0F);
                    if (stateT >= SeaConfig.TUR_TIRED.get() + 20) { dashes = 0; setState(IDLE); }
                }
                default -> {}
            }
        }
    }

    private void idle(ServerLevel sl, LivingEntity t) {
        if (t == null || !mayEngage(t)) {
            if (++idleT > 100 && isInWater() && floorBelow() != null && floorBelow().distSqr(blockPosition()) <= 4) { idleT = 0; setState(CAMO); getNavigation().stop(); }
            return;
        }
        idleT = 0;
        getLookControl().setLookAt(t, 30, 30);
        double d = distanceTo(t);
        boolean close = d <= SeaConfig.TUR_SPIN_CLOSE.get();
        if (spinCd <= 0 && (sacCount() == 0 || close) && d <= SeaConfig.TUR_SPIN_RANGE.get() + 2) {
            setState(SPINW); spinCd = SeaConfig.TUR_SPIN_COOLDOWN.get(); return;
        }
        if (sacCount() == 0) {                                                                 // 주머니 0개: 다른 감염체 뒤로 물러나려 함
            if (tickCount % 15 == 0) {
                LivingEntity ally = null; double bd = 400;
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(20), e -> e != this && e.isAlive() && EncroachEvents.isInfected(e))) {
                    double dd = e.distanceToSqr(this); if (dd < bd) { bd = dd; ally = e; }
                }
                Vec3 away = position().subtract(t.position()).multiply(1, 0, 1).normalize().scale(6);
                Vec3 goal = ally != null ? ally.position().add(away.scale(0.5)) : position().add(away);
                getNavigation().moveTo(goal.x, goal.y, goal.z, 1.0);
            }
            return;
        }
        if (d >= SeaConfig.TUR_MIN.get() && d <= SeaConfig.TUR_MAX.get() && hasLineOfSight(t)) {
            getNavigation().stop();
            setState(AIM);
            dashDir = t.position().add(0, t.getBbHeight() * 0.5, 0).subtract(position().add(0, getBbHeight() * 0.5, 0)).normalize();
            entityData.set(ACTIVE, pickSac(dashDir.multiply(1, 0, 1).normalize()));
            pulse(FX_AIM);
            playSound(ModSounds.ASPIDO_HISS.get(), 1.0F, 1.2F);
            return;
        }
        if (tickCount % 8 == 0) {
            if (d > SeaConfig.TUR_MAX.get()) getNavigation().moveTo(t, 1.0);
            else {                                                                              // 너무 가까움: 거리를 벌림
                Vec3 away = position().add(position().subtract(t.position()).multiply(1, 0, 1).normalize().scale(4));
                getNavigation().moveTo(away.x, away.y, away.z, 1.0);
            }
        }
    }

    /** 1. 조준: 멈춰서 머리를 상대 쪽으로, 쓸 주머니가 먼저 부풂, 바닥에 돌진 경로 (일직선, 폭 1.4) */
    private void aim(ServerLevel sl, LivingEntity t) {
        getNavigation().stop(); setDeltaMovement(getDeltaMovement().scale(0.6));
        if (t != null && stateT < 10) {
            faceTo(t.position(), 20);
            dashDir = t.position().add(0, t.getBbHeight() * 0.5, 0).subtract(position().add(0, getBbHeight() * 0.5, 0)).normalize();
        }
        int k = entityData.get(ACTIVE);
        if (k >= 0 && stateT % 2 == 0) bubbles(sl, sacPos(k).add(0, 0.4, 0), 2);
        if (telegraph() && stateT % 2 == 0) {
            Vec3 side = new Vec3(-dashDir.z, 0, dashDir.x).normalize().scale(0.7);
            double L = SeaConfig.TUR_DASH.get() * SeaConfig.TUR_MISS.get();
            for (double s = 0.5; s <= L; s += 0.6) for (int e = -1; e <= 1; e += 2) {
                Vec3 q = position().add(dashDir.scale(s)).add(side.scale(e));
                sl.sendParticles(WARN, q.x, q.y + 0.15, q.z, 1, 0, 0, 0, 0);
            }
        }
        if (stateT >= 10) setState(RETRACT);
    }

    /** 3. 돌진: 몸을 일직선으로 쏘아 보냄. 닿으면 부착, 벽에 부딪히면 기절, 오래 빗나가면 돌아서 재조준 */
    private void dash(ServerLevel sl, LivingEntity t) {
        setDeltaMovement(dashDir.scale(SeaConfig.TUR_DASH.get()));
        hasImpulse = true;
        setYRot((float) (Mth.atan2(dashDir.z, dashDir.x) * Mth.RAD_TO_DEG) - 90.0F); yBodyRot = getYRot();
        if (stateT % 2 == 0) { Vec3 b = local(-0.9, 0.4, 0); sl.sendParticles(ParticleTypes.BUBBLE, b.x, b.y, b.z, 4, 0.2, 0.2, 0.2, 0.02); }
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.25), this::isFoe)) {
            grip = e; setState(ATTACH); pulse(FX_ATTACH); setDeltaMovement(Vec3.ZERO);
            playSound(ModSounds.ASPIDO_HISS.get(), 1.4F, 0.9F); playSound(SoundEvents.TURTLE_SHAMBLE, 1.2F, 0.6F);
            return;
        }
        if (horizontalCollision && stateT > 2) {                                               // 벽에 정면으로 부딪힘: 터지지 않고 기절
            playSound(SoundEvents.SHIELD_BLOCK, 1.2F, 0.5F);
            stunLen = SeaConfig.TUR_STUN.get(); setState(STUN); entityData.set(ACTIVE, -1);
            if (dashes >= SeaConfig.TUR_CHARGES.get()) { dashes = 0; setState(TIRED); }
            return;
        }
        if (stateT > SeaConfig.TUR_MISS.get()) { setState(TURN); entityData.set(ACTIVE, -1); }
    }

    /** 4. 부착·팽창 (0.75초): 상대에게 등껍질 앞을 들이밀고 앞지느러미로 감음 → 주머니 1.0 → 1.6배. 멀어지면 풀림 */
    private void attach(ServerLevel sl, LivingEntity t) {
        LivingEntity g = grip;
        int k = entityData.get(ACTIVE);
        if (g == null || !g.isAlive() || k < 0 || !hasSac(k)) { grip = null; entityData.set(ACTIVE, -1); setState(RECOVER); return; }
        double reach = SeaConfig.TUR_DETACH.get() + (g.getBbWidth() + getBbWidth()) * 0.5;
        if (distanceTo(g) > reach) { grip = null; entityData.set(ACTIVE, -1); setState(RECOVER); playSound(SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 1.0F, 1.4F); return; }   // 피함: 주머니 안 씀
        faceTo(g.position(), 30);
        Vec3 want = g.position().add(0, g.getBbHeight() * 0.4 - getBbHeight() * 0.5, 0).subtract(dashDir.multiply(1, 0, 1).normalize().scale((g.getBbWidth() + getBbWidth()) * 0.5));
        setDeltaMovement(want.subtract(position()).scale(0.35));
        if (stateT % 2 == 0) { Vec3 p = sacPos(k); sl.sendParticles(GAS, p.x, p.y + 0.2, p.z, 3, 0.2, 0.2, 0.2, 0); bubbles(sl, p.add(0, 0.3, 0), 2); }
        if (stateT >= SeaConfig.TUR_SWELL.get()) {
            blast(sl, k, SeaConfig.TUR_BLAST_RADIUS.get(), SeaConfig.TUR_BLAST_DAMAGE.get().floatValue(), SeaConfig.TUR_GAS_TICKS.get(), true);
            setDeltaMovement(dashDir.multiply(1, 0, 1).normalize().scale(-0.5).add(0, 0.05, 0));       // 등껍질이 뒤로 튕겨 나감
            grip = null; setState(RECOVER);
        }
    }

    /** 주머니 k 가 터짐: 반경 안 감염체 아닌 것에 피해 (가운데일수록 셈) + 균사 + 부패 가스 구름 */
    private void blast(ServerLevel sl, int k, double R, float dmgMax, int gasTicks, boolean main) {
        Vec3 c = sacPos(k);
        setSac(k, false);
        if (main) entityData.set(ACTIVE, -1);
        pulse(main ? FX_BLAST : FX_POP);
        playSound(main ? ModSounds.ASPIDO_BLAST.get() : ModSounds.ASPIDO_POP.get(), main ? 2.5F : 1.6F, 0.9F + random.nextFloat() * 0.2F);
        if (main && SeaConfig.TUR_BREAK.get()) sl.explode(this, c.x, c.y, c.z, (float) R, Level.ExplosionInteraction.MOB);   // 설정에서만: 바닐라 폭발 (블록 파괴)
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(R + 1), this::isFoe)) {
            double d = e.getBoundingBox().getCenter().distanceTo(c) - e.getBbWidth() * 0.5;
            if (d > R) continue;
            float f = (float) Mth.clamp(1.0 - Math.max(0, d - 0.8) / R, 0.25, 1.0);
            if (!e.hurt(this.damageSources().explosion(this, this), dmgMax * f)) continue;
            Vec3 kb = e.position().subtract(c).multiply(1, 0, 1);
            if (kb.lengthSqr() > 1.0E-4) { kb = kb.normalize().scale(0.8 * f); e.push(kb.x, 0.35 * f, kb.z); e.hurtMarked = true; }
            if (main) for (int i = 0; i < SeaConfig.TUR_BLAST_INFECT.get(); i++) MyceliumEffect.stack(e);
        }
        boolean water = isInWater();
        if (water) {                                                                            // 물속: 기포 기둥
            sl.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, c.x, c.y, c.z, main ? 60 : 25, R * 0.3, 0.4, R * 0.3, 0.3);
            sl.sendParticles(ParticleTypes.BUBBLE, c.x, c.y, c.z, main ? 40 : 15, R * 0.4, 0.4, R * 0.4, 0.2);
        } else sl.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y, c.z, main ? 2 : 1, 0.3, 0.3, 0.3, 0);
        sl.sendParticles(GAS, c.x, c.y, c.z, main ? 50 : 20, R * 0.4, 0.4, R * 0.4, 0);
        blood(c, main ? 20 : 8, 0.4);
        GasClouds.add(sl, c, main ? SeaConfig.TUR_GAS_RADIUS.get() : SeaConfig.TUR_GAS_RADIUS.get() * 0.8, gasTicks, SeaConfig.TUR_GAS_NAUSEA.get());
    }

    private void afterCharge() {
        entityData.set(ACTIVE, -1);
        if (dashes >= SeaConfig.TUR_CHARGES.get()) { dashes = 0; setState(TIRED); return; }  // 연속 3번 → 지침
        LivingEntity t = getTarget();
        if (t != null && sacCount() > 0 && mayEngage(t) && distanceTo(t) >= SeaConfig.TUR_MIN.get() * 0.6 && distanceTo(t) <= SeaConfig.TUR_MAX.get() + 4) {
            setState(AIM);                                                                     // 다시 조준 (주머니는 안 씀)
            dashDir = t.position().subtract(position()).normalize();
            entityData.set(ACTIVE, pickSac(dashDir.multiply(1, 0, 1).normalize()));
            pulse(FX_AIM);
        } else setState(IDLE);
    }

    /** 회전 돌진: 팽이처럼 돌며(초당 3바퀴) 상대 쪽으로 굴러감, 2초 · 최대 8칸. 닿으면 피해 5 + 크게 밀쳐냄 (폭발 없음) */
    private void spin(ServerLevel sl, LivingEntity t) {
        if (t != null) {
            Vec3 d = t.position().subtract(position()).multiply(1, 0.3, 1);
            if (d.lengthSqr() > 1.0E-4) setDeltaMovement(d.normalize().scale(0.22));
        }
        if (stateT % 4 == 0) sl.sendParticles(ParticleTypes.BUBBLE, getX(), getY() + 0.3, getZ(), 4, 0.5, 0.2, 0.5, 0.05);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.3), this::isFoe)) {
            if (e.hurt(this.damageSources().mobAttack(this), SeaConfig.TUR_SPIN_DAMAGE.get().floatValue())) {
                Vec3 d = e.position().subtract(position());
                e.knockback(SeaConfig.TUR_SPIN_KNOCK.get(), -d.x, -d.z); e.hurtMarked = true;
                playSound(SoundEvents.SHIELD_BLOCK, 1.2F, 0.6F);
            }
            stunLen = 10; setState(DIZZY); return;
        }
        if (stateT >= SeaConfig.TUR_SPIN_TICKS.get() || (spinFrom != null && position().distanceTo(spinFrom) > SeaConfig.TUR_SPIN_RANGE.get())) { stunLen = 10; setState(DIZZY); }
    }

    // ---------------------------------------------------------------- 매 틱 · 재충전 · 입자
    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) return;
        if (!(this.level() instanceof ServerLevel sl) || !this.isAlive()) return;
        if (spinCd > 0) spinCd--;
        int max = SeaConfig.TUR_SACS.get();
        if (sacCount() < max && isInWaterOrBubble() && !tired() && ++rechargeT >= SeaConfig.TUR_RECHARGE.get()) {   // 20초마다 하나 (물속에서만)
            rechargeT = 0;
            for (int k = 0; k < max; k++) if (!hasSac(k)) { setSac(k, true); playSound(ModSounds.ASPIDO_HISS.get(), 0.8F, 0.7F); bubbles(sl, sacPos(k), 6); break; }
        }
        for (int k = max; k < 4; k++) if (hasSac(k)) setSac(k, false);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) return;
        retAO = retA; tiredAO = tiredA; spinAO = spinA; camoAO = camoA; stunAO = stunA; spinAngO = spinAng;
        int s = state();
        boolean ret = s == RETRACT || s == DASH || s == SPINW || s == SPIN || s == CAMO;
        retA += ((ret ? 1.0F : 0.0F) - retA) * 0.3F;
        tiredA += ((s == TIRED ? 1.0F : 0.0F) - tiredA) * 0.15F;
        spinA += ((s == SPIN ? 1.0F : s == SPINW ? 0.5F : 0.0F) - spinA) * 0.15F;
        spinAng += spinA * 0.94F;                                                              // 초당 3바퀴
        if (spinA < 0.02F) { spinAng = spinAng % (Mth.PI * 2); spinAngO = spinAng; }
        camoA += ((s == CAMO ? 1.0F : 0.0F) - camoA) * 0.1F;
        stunA += ((s == STUN || s == DIZZY || s == STAGGER ? 1.0F : 0.0F) - stunA) * 0.25F;
        int act = this.entityData.get(ACTIVE);
        for (int k = 0; k < 4; k++) {
            fillAO[k] = fillA[k]; swellAO[k] = swellA[k];
            fillA[k] += ((hasSac(k) ? 1.0F : 0.0F) - fillA[k]) * (hasSac(k) ? 0.08F : 0.6F);
            float want = 0;
            if (k == act) {
                if (s == ATTACH) want = 0.3F + 0.7F * Math.min(1.0F, getFxT(FX_ATTACH, 0) / SeaConfig.TUR_SWELL.get());
                else if (s == AIM || s == RETRACT || s == DASH) want = 0.3F;
            }
            swellA[k] += (want - swellA[k]) * 0.35F;
        }
        if (this.isAlive() && this.tickCount % 40 == 0)                                         // 주머니 꼭지에서 기포 한두 개
            for (int k = 0; k < 4; k++) if (hasSac(k) && this.random.nextBoolean()) { Vec3 p = sacPos(k); this.level().addParticle(ParticleTypes.BUBBLE, p.x, p.y + 0.45, p.z, 0, 0.05, 0); }
        if (this.isAlive() && this.getSwimAnim(0) > 0.3F && this.tickCount % 3 == 0) {           // 꼬리 실 다발 뒤로 탁한 물 자국
            Vec3 p = local(-1.2, 0.4, 0);
            this.level().addParticle(ParticleTypes.SQUID_INK, p.x, p.y, p.z, 0, 0, 0);
        }
    }

    @Override
    protected void onPulse(int i) {
        if (i == FX_AIM) for (int k = 0; k < 8; k++) this.level().addParticle(ParticleTypes.BUBBLE, this.getRandomX(0.6), this.getY() + 1.0, this.getRandomZ(0.6), 0, 0.12, 0);
    }

    // ---------------------------------------------------------------- 피해: 주머니 맞히기 · 등껍질 방어 · 지침
    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (this.level().isClientSide) return false;
        if (this.isAlive() && !src.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION) && src.getEntity() != this) {
            int k = sacHit(src);
            if (k >= 0 && this.level() instanceof ServerLevel sl) {                              // 가스 주머니를 맞힘
                sacHp[k] -= amount;
                pulse(FX_POP);
                if (sacHp[k] <= 0) {
                    blast(sl, k, SeaConfig.TUR_POP_RADIUS.get(), SeaConfig.TUR_POP_DAMAGE.get().floatValue(), 30, false);
                    if (state() == ATTACH && this.entityData.get(ACTIVE) == k) { grip = null; this.entityData.set(ACTIVE, -1); }
                    stunLen = SeaConfig.TUR_POP_STAGGER.get(); if (stunLen > 0 && !tired()) setState(STAGGER);
                    super.hurt(this.damageSources().explosion(this, this), SeaConfig.TUR_POP_SELF.get().floatValue());
                } else playSound(SoundEvents.SLIME_SQUISH, 1.0F, 1.3F);
                return true;
            }
        }
        if (tired()) amount *= SeaConfig.TUR_TIRED_MULT.get().floatValue();                    // 배딱지가 드러남
        else {
            Vec3 from = src.getSourcePosition();
            if (from != null) {
                float yr = this.yBodyRot * Mth.DEG_TO_RAD;
                Vec3 fwd = new Vec3(-Mth.sin(yr), 0, Mth.cos(yr));
                Vec3 d = from.subtract(this.position());
                boolean above = d.y > this.getBbHeight() + 0.3 && d.y > Math.sqrt(d.x * d.x + d.z * d.z) * 0.8;
                boolean front = d.multiply(1, 0, 1).lengthSqr() > 1.0E-4 && d.multiply(1, 0, 1).normalize().dot(fwd) > 0.5;
                if (above || front || spinning() || state() == CAMO) {
                    amount *= 1.0F - SeaConfig.TUR_GUARD.get().floatValue();
                    this.playSound(SoundEvents.TURTLE_HURT, 0.8F, 0.6F);
                }
            }
        }
        boolean ok = super.hurt(src, amount);
        if (ok && state() == CAMO) setState(WAKE);
        return ok;
    }

    /** 이번 공격이 어느 가스 주머니에 맞았나 (화살·탄환은 맞은 자리, 근접은 시선이 지나는 자리). 없으면 -1 */
    private int sacHit(DamageSource src) {
        Entity direct = src.getDirectEntity(), att = src.getEntity();
        Vec3 a, b;
        if (direct instanceof Projectile p) { a = p.position().subtract(p.getDeltaMovement()); b = p.position().add(p.getDeltaMovement()); }
        else if (att instanceof LivingEntity le) { a = le.getEyePosition(); b = a.add(le.getLookAngle().scale(6)); }
        else return -1;
        int best = -1; double bt = Double.MAX_VALUE;
        for (int k = 0; k < 4; k++) {
            if (!hasSac(k)) continue;
            Vec3 c = sacPos(k).add(0, -0.1, 0);                                              // 히트박스(높이 0.8) 윗부분과 겹치는 주머니 아래쪽
            Vec3 ab = b.subtract(a);
            double t = Mth.clamp(c.subtract(a).dot(ab) / Math.max(1.0E-6, ab.lengthSqr()), 0, 1);
            double dist = a.add(ab.scale(t)).distanceTo(c);
            if (dist < 0.45 && t < bt) { bt = t; best = k; }
        }
        return best;
    }

    // ---------------------------------------------------------------- 사망 (50틱): 늘어짐 → 남은 주머니 연쇄 폭발 → 판이 떨어지며 가라앉음 → 시체
    @Override protected int deathTicks() { return 50; }
    @Override protected double deathBuoyancy() { return -0.02; }
    @Override
    protected void tickDeath() {
        super.tickDeath();
        if (!(this.level() instanceof ServerLevel sl)) return;
        int iv = SeaConfig.TUR_CHAIN_INTERVAL.get();
        if (this.deathTime >= 10 && (this.deathTime - 10) % iv == 0) {
            for (int k = 0; k < 4; k++) if (hasSac(k)) {
                blast(sl, k, SeaConfig.TUR_CHAIN_RADIUS.get(), SeaConfig.TUR_CHAIN_DAMAGE.get().floatValue(), 40, false);
                break;
            }
        }
        if (this.deathTime == 30) sl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.MUD.defaultBlockState()),
                getX(), getY() + 0.5, getZ(), 20, 0.5, 0.2, 0.5, 0.1);                         // 등껍질 판이 떨어져 나감
        if (this.deathTime == deathTicks() - 1) CorpseEntity.spawnFrom(sl, this);                // 1분 동안 시체 (재탄생 · 탐식자 대상)
    }
    @Override protected boolean shouldDropLoot() { return false; }

    // ---------------------------------------------------------------- 모델이 읽는 값
    private float lp(float pt, float o, float n) { return Mth.lerp(Mth.clamp(pt, 0, 1), o, n); }
    public float getRetractAnim(float pt) { return lp(pt, retAO, retA); }
    public float getTiredAnim(float pt) { return lp(pt, tiredAO, tiredA); }
    public float getSpinAnim(float pt) { return lp(pt, spinAO, spinA); }
    public float getSpinAngle(float pt) { return lp(pt, spinAngO, spinAng); }
    public float getCamoAnim(float pt) { return lp(pt, camoAO, camoA); }
    public float getStunAnim(float pt) { return lp(pt, stunAO, stunA); }
    public float getSacFill(int k, float pt) { return lp(pt, fillAO[k], fillA[k]); }
    public float getSacSwell(int k, float pt) { return lp(pt, swellAO[k], swellA[k]); }

    // ---------------------------------------------------------------- 도우미
    private boolean isFoe(LivingEntity e) { return e != this && e.isAlive() && InfectedHumanEntity.isPrey(e); }
    private void faceTo(Vec3 p, float step) {
        float yaw = (float) (Mth.atan2(p.z - getZ(), p.x - getX()) * Mth.RAD_TO_DEG) - 90.0F;
        setYRot(Mth.approachDegrees(getYRot(), yaw, step)); yBodyRot = getYRot(); yHeadRot = getYRot();
    }
    private void bubbles(ServerLevel sl, Vec3 p, int n) {
        sl.sendParticles(isInWater() ? ParticleTypes.BUBBLE : ParticleTypes.SMOKE, p.x, p.y, p.z, n, 0.12, 0.12, 0.12, 0.03);
    }
    private void ring(ServerLevel sl, Vec3 c, double R) {
        int n = Math.max(10, (int) (R * 10));
        for (int i = 0; i < n; i++) { double a = i * Math.PI * 2 / n; sl.sendParticles(WARN, c.x + Math.cos(a) * R, c.y + 0.12, c.z + Math.sin(a) * R, 1, 0, 0, 0, 0); }
    }

    @Override protected SoundEvent getAmbientSound() { return state() == CAMO ? null : SoundEvents.TURTLE_AMBIENT_LAND; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.TURTLE_HURT; }
    @Override protected SoundEvent getDeathSound() { return ModSounds.ASPIDO_POP.get(); }
    @Override public float getVoicePitch() { return super.getVoicePitch() * 0.6F; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Sacs", sacMask());
        tag.putInt("Dashes", dashes);
    }
    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Sacs")) this.entityData.set(SACS, tag.getInt("Sacs") & 15);
        dashes = tag.getInt("Dashes");
    }

    /** 자연 스폰: 수심 6칸 이상 바다 바닥 근처. 난파선·해저 폐허(구조물) 근처면 확률 2배 */
    public static boolean spawnRule(EntityType<RotmineTurtleEntity> t, ServerLevelAccessor l, MobSpawnType r, BlockPos p, RandomSource rnd) {
        if (l.getDifficulty() == Difficulty.PEACEFUL || !checkWaterSpawn(SeaConfig.TUR_DEPTH.get(), l, p)) return false;
        if (r != MobSpawnType.NATURAL && r != MobSpawnType.CHUNK_GENERATION) return true;
        double chance = SeaConfig.TUR_CHANCE.get();
        if (l.getLevel().structureManager().hasAnyStructureAt(p)) chance *= SeaConfig.TUR_WRECK.get();
        return rnd.nextDouble() < chance;
    }
}
