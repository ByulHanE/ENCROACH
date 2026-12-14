package com.example.encroach.entity.infected.land;

import com.example.encroach.EncroachMod;
import com.example.encroach.TsuchikorobiConfig;
import com.example.encroach.client.animation.TsuchikorobiAnimations;
import com.example.encroach.client.model.TsuchikorobiModel;
import com.example.encroach.core.RedMoon;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.entity.infected.InfectedHumanEntity;
import com.example.encroach.entity.infected.ai.InvestigateNoiseGoal;
import com.example.encroach.core.NoiseEvents;
import com.example.encroach.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.*;

/**
 * 츠치코로비 v3 (tsuchikorobi) — 감염 인간 7명 이상이 모이면 서로를 짓누르며 뭉쳐 생기는 공 (자연 스폰 없음). 가운데 머리 14개, 바깥으로 감염 인간 몸 14개.
 *  다리로 땅을 디디며 바퀴처럼 굴러다니고(공 회전 · 다리 디딤 · 팔다리 중력 늘어짐은 모델 setupAnim), 구르는 내내 40~80틱마다 머리들이 한꺼번에 비명(소음 16칸).
 *  - 합체: 감염 인간 계열이 반경 4칸에 7명 이상 5초(붉은 달 6칸 · 3초) → FUSE 60틱 (50틱에 원래 감염 인간 제거, 54틱 첫 합창 비명). 합체 중 맞으면 25% 로 멈춤
 *  - 이동: 배회 0.15, 추격 0.2 에서 1초마다 +0.02 → 최대 0.55 (5초 넘게 놓치거나 급제동 · 정지 공격 뒤 0.2), 내리막 +30% · 오르막 −40% · 물속 ×0.5, 빠를수록 천천히 돎.
 *    빠르게 구르다 대상을 지나치면 1초 급제동 (다리가 땅을 긁고 피 자국) → 다시 방향을 잡음.
 *  - ① 깔아뭉개기: 속도 0.25 이상일 때 매 틱, 히트박스 + 이전 틱 → 현재 틱 쓸고 간 상자. 같은 대상 20틱에 한 번. 울타리 · 유리 · 판자 · 횃불 부숨
 *  - ② 붙잡기(GRAB 20틱, 판정 10) → 붙잡은 채 굴러다님(HOLD, 최대 5초, 1초마다 물기 3). 한 번에 8 이상 맞으면 놓침. 붙잡힌 대상이 죽으면 흡수
 *  - ③ 튀어 올라 내려찍기(BOUNCE 34틱, 점프 10 · 판정 22, 8틱에 착지 지점 고정) · ④ 합창 비명(SCREAM 32틱, 8틱)
 *  - 붙잡기 · 튀기 · 비명 전엔 6틱 동안 공을 '기본 방향'(구른 각 60° 배수)으로 맞춤 (EV_ALIGN) — 모델 애니메이션 기준과 판정이 맞게
 *  - 가운데 머리 무리(공 중심 반경 0.6칸)에 맞으면 피해 ×1.5. 사망: 분열 (기는 감염체 2 + 감염 인간 1 + 흡수한 수)
 * 판정 자리는 발밑 기준 (앞 f, 위 u, 오른쪽 r) 칸 × 성장 크기. 모든 수치: config/encroach-tsuchikorobi.toml
 */
public class TsuchikorobiEntity extends Monster implements TsuchikorobiModel.Animated {
    private static final byte EV_GRAB = 81, EV_HOLD = 82, EV_BOUNCE = 83, EV_SCREAM = 84, EV_HURT = 85, EV_ALIGN = 86, EV_STOP = 87, EV_ABSORB = 88, EV_ROLL_SCREAM = 89, EV_FUSE = 90;
    private static final int ROLL = 0, BRAKE = 1, ALIGN = 2, GRAB = 3, HOLD = 4, BOUNCE = 5, SCREAM = 6, FUSE = 7;
    private static final String FUSING = "encroach_tsuchi_fusing";
    /** 공 중심 높이 · 구르는 반지름 (칸, 크기 1 기준) */
    public static final double CENTER = 1.75, RADIUS = 1.64;
    private static final float STEP = Mth.PI / 4.0F;
    private static final ResourceLocation M_HEALTH = EncroachMod.id("tsuchikorobi_absorb_health"), M_SCALE = EncroachMod.id("tsuchikorobi_absorb_scale"),
            M_FUSED = EncroachMod.id("tsuchikorobi_fused_health");
    private static final DustParticleOptions BLOOD = new DustParticleOptions(new Vector3f(0.45F, 0.02F, 0.05F), 1.3F);
    private static final DustParticleOptions DEBUG = new DustParticleOptions(new Vector3f(1.0F, 0.9F, 0.1F), 0.7F);

    // ---------------------------------------------------------------- 클라이언트
    public final AnimationState idle = new AnimationState(), roll = new AnimationState(), grab = new AnimationState(), hold = new AnimationState(),
            bounce = new AnimationState(), scream = new AnimationState(), hurtA = new AnimationState(), death = new AnimationState(),
            rollScream = new AnimationState(), fuse = new AnimationState();
    private final int[] startTick = new int[8];
    private float rollAngle, rollAngleO;
    private int alignT;
    private float alignFrom, alignTo;

    // ---------------------------------------------------------------- 서버
    private int mode = ROLL, t, pending = -1;
    private double cur;                       // 지금 구르는 속도 (가속 중)
    private double eff;                       // 지형 · 물 배율까지 곱한 실제 속도 값
    private int cdGrab, cdBounce, cdScream, retryAt = -1, rollSound;
    private boolean grabApproach, decided;
    private float lockYaw;
    private LivingEntity atk, held, lastTarget;
    private float sRoll, sRollHold, sAlignFrom, sAlignTo;
    private Vec3 bounceFrom, bounceTo;
    private boolean bounceHit;
    private AABB prevBox;
    private double lastY;
    private int absorbed, fused = 7, lostT, rsT = 60, cryAt = -1;
    private int stunT, waterT; private boolean wasWet, downhill; private double lastD;
    private final Set<Integer> allyRolled = new HashSet<>();
    static boolean ai() { return com.example.encroach.AiConfig.ENABLED.get(); }
    /** Q-025 내리막: 앞 2칸 땅이 지금 발밑보다 1칸 이상 낮음 */
    private boolean slopeAhead() {
        Vec3 f = fwd();
        int n = com.example.encroach.AiConfig.TS_DOWN_AHEAD.get();
        double drop = com.example.encroach.AiConfig.TS_DOWN_DROP.get();
        Vec3 p = this.position().add(f.scale(n + this.getBbWidth() * 0.5));
        BlockPos b = BlockPos.containing(p.x, this.getY() - 0.01, p.z);
        int k = 0;
        while (k < 8 && this.level().getBlockState(b.below()).getCollisionShape(this.level(), b.below()).isEmpty()) { b = b.below(); k++; }
        return this.getY() - b.getY() >= drop;
    }
    private boolean fewAllies() {
        return this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(16), x -> x != this && x.isAlive() && com.example.encroach.ai.EncroachAi.infected(x)).size() < com.example.encroach.AiConfig.TS_FEW.get();
    }
    /** 다른 감염체는 진행 경로(앞 3칸)에서 비켜남 */
    private void dodge() {
        if (eff < 0.2 || this.tickCount % 4 != 0) return;
        Vec3 f = fwd(), side = new Vec3(-f.z, 0, f.x);
        AABB lane = this.getBoundingBox().move(f.scale(1.5 + this.getBbWidth() * 0.5)).inflate(0.5, 0, 0.5).expandTowards(f.scale(1.5));
        double k = com.example.encroach.AiConfig.TS_DODGE.get();
        for (Mob o : this.level().getEntitiesOfClass(Mob.class, lane, x -> x != this && x.isAlive() && com.example.encroach.ai.EncroachAi.infected(x) && !(x instanceof TsuchikorobiEntity))) {
            double s = o.position().subtract(this.position()).dot(side) >= 0 ? 1 : -1;
            o.setDeltaMovement(o.getDeltaMovement().add(side.scale(s * k)));
            o.hurtMarked = true;
        }
    }
    private boolean split;
    private final List<Mob> members = new ArrayList<>();
    private final Set<Integer> hitOnce = new HashSet<>();
    private final Map<Integer, Long> crushed = new HashMap<>();

    public TsuchikorobiEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 20;
        this.moveControl = new RollControl(this);
        this.lookControl = new LookControl(this) { @Override public void tick() {} };    // 머리 따로 회전 없음
        set(Attributes.MAX_HEALTH, TsuchikorobiConfig.HEALTH.get()); this.setHealth(this.getMaxHealth());
        set(Attributes.ARMOR, TsuchikorobiConfig.ARMOR.get());
        set(Attributes.KNOCKBACK_RESISTANCE, TsuchikorobiConfig.KNOCKBACK_RES.get());
        set(Attributes.FOLLOW_RANGE, TsuchikorobiConfig.DETECT.get());
        cur = 0;
    }
    private void set(Holder<Attribute> a, double v) { var i = this.getAttribute(a); if (i != null) i.setBaseValue(v); }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 90).add(Attributes.ARMOR, 3).add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.FOLLOW_RANGE, 32).add(Attributes.MOVEMENT_SPEED, 0.18).add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
                .add(Attributes.STEP_HEIGHT, 1.1);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(5, new InvestigateNoiseGoal(this) {
            @Override public boolean canUse() { return mode == ROLL && super.canUse(); }
        });
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0) {
            @Override public boolean canUse() { return mode == ROLL && TsuchikorobiEntity.this.getTarget() == null && super.canUse(); }
            @Override public boolean canContinueToUse() { return mode == ROLL && TsuchikorobiEntity.this.getTarget() == null && super.canContinueToUse(); }
        });
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false, InfectedHumanEntity::isPrey));
    }

    @Override protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) { @Override public void clientTick() { yBodyRot = getYRot(); yHeadRot = getYRot(); } };
    }
    @Override public int getMaxHeadYRot() { return 0; }
    @Override public int getHeadRotSpeed() { return 0; }

    // ================================================================ Animated
    @Override public AnimationState idleState() { return idle; }
    @Override public AnimationState rollState() { return roll; }
    @Override public AnimationState grabState() { return grab; }
    @Override public AnimationState holdState() { return hold; }
    @Override public AnimationState bounceState() { return bounce; }
    @Override public AnimationState screamState() { return scream; }
    @Override public AnimationState hurtState() { return hurtA; }
    @Override public AnimationState deathState() { return death; }
    @Override public AnimationState roll_screamState() { return rollScream; }
    @Override public AnimationState fuseState() { return fuse; }
    @Override public float rollAngle(float pt) { return Mth.lerp(pt, rollAngleO, rollAngle); }

    // ================================================================ 이동 — 앞으로만 구르고 방향은 천천히
    /** 지금 속도에서 한 틱에 돌 수 있는 각도 */
    private float turnRate() {
        if (ai()) {                                                                          // 3단계 조향: 초당 최대 회전 = 120° × (1 − 속도/0.7)
            double k = 1.0 - eff / Math.max(1e-3, com.example.encroach.AiConfig.TS_TURN_REF.get());
            return (float) Math.max(0.5, com.example.encroach.AiConfig.TS_TURN.get() / 20.0 * k);
        }
        double s0 = TsuchikorobiConfig.START_SPEED.get(), s1 = TsuchikorobiConfig.MAX_SPEED.get();
        double k = Mth.clamp((cur - s0) / Math.max(1e-3, s1 - s0), 0, 1);
        return (float) Mth.lerp(k, TsuchikorobiConfig.TURN.get(), TsuchikorobiConfig.TURN_FAST.get());
    }
    private void turnTo(float yaw, float rate) {
        float y = Mth.approachDegrees(this.getYRot(), yaw, rate);
        this.setYRot(y); this.yBodyRot = y; this.yHeadRot = y;
    }
    private void lockFace(float yaw) { this.setYRot(yaw); this.yRotO = yaw; this.yBodyRot = yaw; this.yBodyRotO = yaw; this.yHeadRot = yaw; }
    private float yawTo(Vec3 p) { return (float) (Mth.atan2(p.z - this.getZ(), p.x - this.getX()) * Mth.RAD_TO_DEG) - 90.0F; }

    static class RollControl extends MoveControl {
        private final TsuchikorobiEntity e;
        RollControl(TsuchikorobiEntity e) { super(e); this.e = e; }
        @Override public void tick() {
            if (e.mode != ROLL) { this.operation = Operation.WAIT; return; }                // 제동 · 동작 중엔 엔티티가 직접 속도를 정함
            if (this.operation != Operation.MOVE_TO) { e.setZza(0); e.setSpeed(0); return; }
            this.operation = Operation.WAIT;
            double dx = this.wantedX - e.getX(), dz = this.wantedZ - e.getZ();
            if (dx * dx + dz * dz < 0.3) { e.setZza(0); e.setSpeed(0); return; }
            e.turnTo((float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F, e.turnRate());
            e.setSpeed((float) e.eff);
        }
    }
    /** 이번 틱에 굴러가려는지 (MoveControl 이 목표를 가짐) */
    private boolean wantsMove() { return this.moveControl.hasWanted(); }

    private void updateSpeed(boolean chasing) {
        double s0 = TsuchikorobiConfig.START_SPEED.get(), s1 = TsuchikorobiConfig.MAX_SPEED.get();
        boolean down = ai() && downhill && chasing;
        if (!wantsMove() && !down) cur *= 0.6;
        else if (chasing || down) {                                                          // 추격할수록 빨라짐: 0.2 + 1초마다 0.02 · Q-025 내리막 +0.04/초 (최대 0.7)
            double cap = down ? com.example.encroach.AiConfig.TS_DOWN_MAX.get() : grabApproach && atk != null && hdist(atk) < 6 ? Math.min(s1, 0.2) : s1;
            double gain = down ? com.example.encroach.AiConfig.TS_DOWN_GAIN.get() : TsuchikorobiConfig.CHASE_GAIN.get();
            if (cur > cap) cur = Math.max(cap, cur - 0.01);                                  // 내리막이 끝나면 천천히 원래 최고 속도로
            else cur = Math.min(cap, Math.max(cur, chasing ? s0 : cur) + gain / 20.0);
        } else cur = Mth.lerp(0.2, cur, TsuchikorobiConfig.WANDER_SPEED.get());
        double m = 1.0, dy = this.getY() - lastY;
        if (this.onGround() && dy < -0.05) m = TsuchikorobiConfig.DOWNHILL.get();
        else if (dy > 0.05) m = TsuchikorobiConfig.UPHILL.get();
        if (this.isInWater()) m *= TsuchikorobiConfig.WATER.get();
        if (waterT > 0) m *= com.example.encroach.AiConfig.TS_WATER_MUL.get();                                         // Q-025 물에 빠짐: 기어 나오는 4초
        eff = cur * m;
    }

    // ================================================================ 틱
    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) { clientTick(); return; }
        // 서버 쪽 구른 각 (붙잡은 대상을 공과 같이 돌리려고) — 클라이언트와 같은 식
        if (mode == ALIGN && t < 6) sRoll = Mth.lerp((t + 1) / 6.0F, sAlignFrom, sAlignTo);
        else sRoll += forwardMove() / (float) (RADIUS * this.getScale());
        if (mode != HOLD && Math.abs(sRoll) > 1000) sRoll = Mth.wrapDegrees(sRoll * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD;
    }
    private float forwardMove() {
        double dx = this.getX() - this.xo, dz = this.getZ() - this.zo;
        float yr = this.yBodyRot * Mth.DEG_TO_RAD;
        return (float) (dx * -Mth.sin(yr) + dz * Mth.cos(yr));
    }
    private void clientTick() {
        rollAngleO = rollAngle;
        if (this.isDeadOrDying()) { death.startIfStopped(this.tickCount); return; }
        if (alignT > 0) { alignT--; rollAngle = Mth.lerp(1.0F - alignT / 6.0F, alignFrom, alignTo); }
        else rollAngle += forwardMove() / (float) (RADIUS * this.getScale());
        if (rollAngle > 1000 || rollAngle < -1000) { float w = Mth.wrapDegrees(rollAngle * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD; rollAngleO += w - rollAngle; rollAngle = w; }
        idle.startIfStopped(this.tickCount);
        roll.startIfStopped(this.tickCount);
        stopAfter(grab, 0, TsuchikorobiAnimations.GRAB_LENGTH_TICKS);
        stopAfter(bounce, 2, TsuchikorobiAnimations.BOUNCE_LENGTH_TICKS);
        stopAfter(scream, 3, TsuchikorobiAnimations.SCREAM_LENGTH_TICKS);
        stopAfter(hurtA, 4, TsuchikorobiAnimations.HURT_LENGTH_TICKS);
        stopAfter(rollScream, 5, TsuchikorobiAnimations.ROLL_SCREAM_LENGTH_TICKS);
        stopAfter(fuse, 6, TsuchikorobiAnimations.FUSE_LENGTH_TICKS);
        if (this.random.nextInt(5) == 0)
            this.level().addParticle(ParticleTypes.CRIMSON_SPORE, this.getRandomX(0.9), this.getY() + this.random.nextDouble() * 2.5, this.getRandomZ(0.9), 0, -0.02, 0);
    }
    private void stopAfter(AnimationState s, int i, int len) { if (s.isStarted() && this.tickCount - startTick[i] >= len) s.stop(); }
    private void play(AnimationState s, int i) { startTick[i] = this.tickCount; s.start(this.tickCount); }
    private void stopActs() { grab.stop(); hold.stop(); bounce.stop(); scream.stop(); fuse.stop(); }

    @Override
    public void handleEntityEvent(byte id) {
        switch (id) {
            case EV_ALIGN -> { alignT = 6; alignFrom = rollAngle; alignTo = Math.round(rollAngle / STEP) * STEP; }
            case EV_GRAB -> { stopActs(); play(grab, 0); }
            case EV_HOLD -> { grab.stop(); play(hold, 1); }
            case EV_BOUNCE -> { stopActs(); play(bounce, 2); }
            case EV_SCREAM -> { stopActs(); play(scream, 3); }
            case EV_HURT -> play(hurtA, 4);
            case EV_ROLL_SCREAM -> play(rollScream, 5);
            case EV_FUSE -> { stopActs(); play(fuse, 6); }
            case EV_STOP -> stopActs();
            case EV_ABSORB -> {
                for (int i = 0; i < 30; i++) this.level().addParticle(BLOOD, this.getRandomX(1.0), this.getY() + this.random.nextDouble() * 3, this.getRandomZ(1.0), 0, 0, 0);
            }
            case 3 -> { stopActs(); death.start(this.tickCount); super.handleEntityEvent(id); }
            default -> super.handleEntityEvent(id);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(this.level() instanceof ServerLevel sl) || this.isDeadOrDying()) return;
        if (cdGrab > 0) cdGrab--; if (cdBounce > 0) cdBounce--; if (cdScream > 0) cdScream--;
        t++;
        LivingEntity tg = this.getTarget();
        if (tg != null && (!tg.isAlive() || !InfectedHumanEntity.isPrey(tg))) { this.setTarget(null); tg = null; }
        if (tg != null && mode == ROLL) { lostT = this.hasLineOfSight(tg) ? 0 : lostT + 1; if (lostT > TsuchikorobiConfig.LOST_RESET.get()) { cur = Math.min(cur, TsuchikorobiConfig.START_SPEED.get()); lostT = 0; } }
        if (mode == FUSE) { tickFuse(sl); lastY = this.getY(); return; }
        if (ai()) {
            if (this.isInWater() && !wasWet && mode != HOLD) { waterT = com.example.encroach.AiConfig.TS_WATER_TICKS.get(); cur = Math.min(cur, TsuchikorobiConfig.START_SPEED.get()); }
            wasWet = this.isInWater();
            if (waterT > 0 && !this.isInWater()) waterT--;
            downhill = (mode == ROLL || mode == BRAKE) && this.getTarget() != null && this.onGround() && slopeAhead();   // 추격 중(CHASE_ROLL)일 때만 — 배회 땐 평소처럼 4칸 낙하 회피 · 가속 없음
            if (stunT > 0) {                                                                 // Q-025 추락 기절: 팔다리 축 늘어짐 · 공격 · 이동 없음
                stunT--;
                if (mode == HOLD) release();
                if (mode != ROLL) toRoll();
                hold();
                lastY = this.getY(); prevBox = this.getBoundingBox();
                return;
            }
        }
        if (tg != lastTarget) { lastTarget = tg; decided = false; if (tg != null && mode == ROLL && cdScream <= 0 && hdist(tg) <= TsuchikorobiConfig.SCREAM_START.get()) startAlign(SCREAM, tg); }
        switch (mode) {
            case BRAKE -> tickBrake(sl);
            case ALIGN -> tickAlign(tg);
            case GRAB -> tickGrab(sl);
            case HOLD -> tickHold(sl);
            case BOUNCE -> tickBounce(sl);
            case SCREAM -> tickScream(sl);
            default -> tickRoll(sl, tg);
        }
        if ((mode == ROLL || mode == BRAKE) && eff >= TsuchikorobiConfig.CRUSH_MIN_SPEED.get()) crush(sl);
        if (ai()) dodge();
        prevBox = this.getBoundingBox();
        rollNoise(sl);
        rollScream(sl);
        lastY = this.getY();
    }
    private void toRoll() {
        if (mode != ROLL) this.level().broadcastEntityEvent(this, EV_STOP);
        mode = ROLL; t = 0; atk = null; retryAt = -1; this.setNoGravity(false);
    }
    private double hdist(Entity e) { double dx = e.getX() - this.getX(), dz = e.getZ() - this.getZ(); return Math.sqrt(dx * dx + dz * dz); }
    private Vec3 fwd() { float yr = this.yBodyRot * Mth.DEG_TO_RAD; return new Vec3(-Mth.sin(yr), 0, Mth.cos(yr)); }
    /** 대상이 정면에서 몇 도 옆에 있나 */
    private float offAngle(Entity e) { return Math.abs(Mth.wrapDegrees(yawTo(e.position()) - this.getYRot())); }

    // ---------------------------------------------------------------- 구르기 · 쫓기 · 공격 고르기
    private void tickRoll(ServerLevel sl, LivingEntity tg) {
        if (tg == null) { updateSpeed(false); return; }
        double d = hdist(tg), dy = tg.getY() - this.getY();
        if (!decided && d < 8) { decided = true; grabApproach = cdGrab <= 0 && this.random.nextBoolean(); }
        if (d >= 10) decided = false;
        atk = tg;
        // 지나쳐 버림 → 급제동 (빠를수록 급회전 못 함)
        boolean brake = ai() ? !downhill && cur >= com.example.encroach.AiConfig.TS_BRAKE_SPEED.get() && d < 10 && offAngle(tg) > com.example.encroach.AiConfig.TS_BRAKE_ANGLE.get() && d > lastD + 0.01   // 옆 60° 밖 + 거리가 벌어짐 (내리막에선 못 멈춤)
                : cur >= 0.3 && d < 10 && offAngle(tg) > 100;
        lastD = d;
        if (brake) { mode = BRAKE; t = 0; lockYaw = this.getYRot(); this.playSound(SoundEvents.GRAVEL_BREAK, 1.6F, 0.5F); return; }
        if (ai() && d < 8) com.example.encroach.ai.AiGroup.meleeToken(this, tg);           // 토큰 차지 (몸이 커서 2개)
        // 공격 고르기 (붙잡기 · 튀기 · 비명은 먼저 공을 기본 방향으로 맞춤)
        float s = this.getScale();
        if (cdGrab <= 0 && cur <= 0.25 && d <= TsuchikorobiConfig.GRAB_START.get() * s + tg.getBbWidth() * 0.5 + 0.3 && Math.abs(dy) <= 1.5 && offAngle(tg) < 45 && grabbable(tg)) { startAlign(GRAB, tg); return; }
        int bw = ai() && dy >= com.example.encroach.AiConfig.TS_HIGH.get() ? 10 : 30;                                   // 튀기: 대상이 높은 곳이면 가중 ×3
        if (cdBounce <= 0 && this.onGround() && d >= TsuchikorobiConfig.BOUNCE_MIN.get() && d <= TsuchikorobiConfig.BOUNCE_MAX.get() && this.random.nextInt(bw) == 0) { startAlign(BOUNCE, tg); return; }
        int sw = ai() && fewAllies() ? 40 : 80;                                              // 비명: 주변 감염체 3마리 미만이면 가중 ×2
        if (cdScream <= 0 && d <= TsuchikorobiConfig.SCREAM_START.get() && this.random.nextInt(sw) == 0) { startAlign(SCREAM, tg); return; }
        // 쫓기: 보이면 곧장, 안 보이면 길 찾기 · 테스트 1차 A-2: 대상이 아래쪽이면 경로 대신 대상 방향으로 직접 구름 (경로가 없거나 부분 경로여도, 낙하 회피 없음)
        if (ai() && dy <= -com.example.encroach.AiConfig.TS_DOWN_STEER.get()) { this.getNavigation().stop(); this.moveControl.setWantedPosition(tg.getX(), tg.getY(), tg.getZ(), 1.0); }
        else if (this.hasLineOfSight(tg) && Math.abs(dy) < 3) { this.getNavigation().stop(); this.moveControl.setWantedPosition(tg.getX(), tg.getY(), tg.getZ(), 1.0); }
        else if (this.tickCount % 10 == 0 || this.getNavigation().isDone()) this.getNavigation().moveTo(tg, 1.0);
        updateSpeed(true);
    }
    private static boolean grabbable(LivingEntity e) {
        boolean free = !(e instanceof Player p) || (!p.isCreative() && !p.isSpectator());
        return free && e.getBbWidth() <= 1.2F && e.getBbHeight() <= 2.2F && !e.isPassenger();
    }
    private void tickBrake(ServerLevel sl) {
        int T = TsuchikorobiConfig.BRAKE_TICKS.get();
        lockFace(lockYaw);
        this.getNavigation().stop();
        double k = 1.0 - (double) t / T;
        eff = cur * k;
        this.setSpeed((float) eff); this.setZza((float) eff);
        if (t % 2 == 0) {                                                                    // 다리가 땅을 긁음 + 피 자국
            BlockState below = this.level().getBlockState(this.blockPosition().below());
            Vec3 p = this.position();
            if (!below.isAir()) sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, below), p.x, p.y + 0.1, p.z, 8, 1.0, 0.05, 1.0, 0.1);
            sl.sendParticles(BLOOD, p.x, p.y + 0.15, p.z, 6, 0.9, 0.05, 0.9, 0);
        }
        if (t % 5 == 0) this.playSound(SoundEvents.GRAVEL_STEP, 1.4F, 0.5F);
        if (t >= T) { cur = TsuchikorobiConfig.START_SPEED.get(); eff = cur; toRoll(); }   // 급제동 뒤 추격 속도 초기화
    }

    // ---------------------------------------------------------------- 기본 방향 맞추기 (6틱)
    private void startAlign(int next, LivingEntity tg) {
        mode = ALIGN; t = 0; pending = next; atk = tg;
        sAlignFrom = sRoll; sAlignTo = Math.round(sRoll / STEP) * STEP;
        this.getNavigation().stop();
        this.level().broadcastEntityEvent(this, EV_ALIGN);
    }
    private void tickAlign(LivingEntity tg) {
        LivingEntity e = atk != null && atk.isAlive() ? atk : tg;
        if (e != null) turnTo(yawTo(e.position()), 15);
        cur = 0.05; eff = 0.05;
        this.setSpeed(0.05F); this.setZza(0.05F);
        if (t < 6) return;
        if (e == null) { toRoll(); return; }
        atk = e; t = 0; hitOnce.clear(); retryAt = -1;
        switch (pending) {
            case GRAB -> { mode = GRAB; cdGrab = TsuchikorobiConfig.GRAB_COOLDOWN.get(); this.level().broadcastEntityEvent(this, EV_GRAB); this.playSound(ModSounds.GLUTTON_RAGE.get(), 1.6F, 0.7F); }
            case BOUNCE -> { mode = BOUNCE; cdBounce = TsuchikorobiConfig.BOUNCE_COOLDOWN.get(); bounceHit = false; this.level().broadcastEntityEvent(this, EV_BOUNCE); this.playSound(SoundEvents.SLIME_SQUISH, 2.0F, 0.4F); }
            default -> { mode = SCREAM; cdScream = TsuchikorobiConfig.SCREAM_COOLDOWN.get(); this.level().broadcastEntityEvent(this, EV_SCREAM); }
        }
        cur = 0; eff = 0;
    }
    /** 공격 동작 중엔 제자리 */
    private void hold() { this.getNavigation().stop(); this.setSpeed(0); this.setZza(0); cur = 0; eff = 0; }

    // ---------------------------------------------------------------- ① 깔아뭉개기
    private void crush(ServerLevel sl) {
        AABB now = this.getBoundingBox();
        AABB sweep = prevBox == null ? now : now.minmax(prevBox);
        sweep = sweep.inflate(0.25);
        long gt = sl.getGameTime();
        double s0 = TsuchikorobiConfig.CRUSH_MIN_SPEED.get(), s1 = TsuchikorobiConfig.MAX_SPEED.get();
        float dmg = (float) Mth.lerp(Mth.clamp((eff - s0) / Math.max(1e-3, s1 - s0), 0, 1), TsuchikorobiConfig.CRUSH_MIN.get(), TsuchikorobiConfig.CRUSH_MAX.get());
        int rep = TsuchikorobiConfig.CRUSH_REPEAT.get();
        Vec3 f = fwd();
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, sweep, x -> x != this && x.isAlive() && InfectedHumanEntity.isPrey(x))) {
            Long last = crushed.get(e.getId());
            if (last != null && gt - last < rep) continue;
            crushed.put(e.getId(), gt);
            if (e.hurt(this.damageSources().mobAttack(this), dmg)) {
                int kd = TsuchikorobiConfig.CRUSH_SLOW.get();
                if (kd > 0) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, kd, 2));
                e.setDeltaMovement(e.getDeltaMovement().add(f.scale(0.4 + eff)).add(0, 0.25, 0));
                e.hurtMarked = true;
                blood(e.position().add(0, e.getBbHeight() * 0.4, 0), 16);
                this.playSound(SoundEvents.PLAYER_ATTACK_CRIT, 1.4F, 0.5F);
                this.playSound(ModSounds.GLUTTON_BITE.get(), 1.2F, 0.6F);
            }
        }
        if (ai() && absorbed < TsuchikorobiConfig.ABSORB_MAX.get()) {                        // Q-024 깔아뭉갠 감염 인간 계열 20% 흡수 (개체마다 닿을 때 1번)
            for (Mob a : sl.getEntitiesOfClass(Mob.class, sweep, x -> x != this && x.isAlive() && com.example.encroach.ai.EncroachAi.humanoid(x) && !x.getPersistentData().contains(FUSING))) {
                if (!allyRolled.add(a.getId())) continue;
                if (this.random.nextDouble() >= com.example.encroach.AiConfig.TS_ALLY_ABSORB.get()) continue;
                blood(a.position().add(0, a.getBbHeight() * 0.5, 0), 20);
                absorb(sl, a);
                a.discard();
                if (absorbed >= TsuchikorobiConfig.ABSORB_MAX.get()) break;
            }
            if (allyRolled.size() > 128) allyRolled.clear();
        }
        if (crushed.size() > 64) crushed.values().removeIf(v -> gt - v > 200);
        debugBox(sl, sweep);
        if (TsuchikorobiConfig.CRUSH_BLOCKS.get() && this.tickCount % 2 == 0 && net.neoforged.neoforge.event.EventHooks.canEntityGrief(sl, this)) {
            AABB b = now.inflate(0.3, 0, 0.3).move(f.scale(0.4));
            int y0 = Mth.floor(now.minY), y1 = Mth.floor(now.minY + 2.0);
            for (BlockPos p : BlockPos.betweenClosed(Mth.floor(b.minX), y0, Mth.floor(b.minZ), Mth.floor(b.maxX), y1, Mth.floor(b.maxZ))) {
                BlockState st = sl.getBlockState(p);
                if (crushable(st)) sl.destroyBlock(p, false, this);
            }
        }
    }
    private static boolean crushable(BlockState st) {
        Block b = st.getBlock();
        return b instanceof FenceBlock || b instanceof FenceGateBlock || b instanceof BaseTorchBlock || b instanceof TransparentBlock
                || b instanceof StainedGlassPaneBlock || (b instanceof IronBarsBlock && st.getSoundType() == net.minecraft.world.level.block.SoundType.GLASS)
                || st.is(BlockTags.PLANKS) || st.is(BlockTags.WOODEN_FENCES) || st.is(net.neoforged.neoforge.common.Tags.Blocks.GLASS_BLOCKS)
                || st.is(net.neoforged.neoforge.common.Tags.Blocks.GLASS_PANES);
    }

    // ---------------------------------------------------------------- ② 붙잡기 → 붙잡은 채 굴러다님
    private void tickGrab(ServerLevel sl) {
        hold();
        LivingEntity e = atk;
        if (e != null && e.isAlive() && t < TsuchikorobiAnimations.GRAB_HIT_TICK - 3) turnTo(yawTo(e.position()), 20);   // 7틱에 방향 고정
        if (t == TsuchikorobiAnimations.GRAB_HIT_TICK || t == retryAt) {
            if (grabHit(sl)) return;
            if (t == TsuchikorobiAnimations.GRAB_HIT_TICK) retryAt = t + 1;                    // 빗나가면 +1틱에 한 번 더
        }
        if (t >= TsuchikorobiAnimations.GRAB_LENGTH_TICKS) toRoll();
    }
    private boolean grabHit(ServerLevel sl) {
        float s = this.getScale();
        double R = TsuchikorobiConfig.GRAB_R.get() * s;
        Vec3 c = local(TsuchikorobiConfig.GRAB_F.get() * s, TsuchikorobiConfig.GRAB_U.get() * s, 0);
        AABB box = new AABB(c.x - R, c.y - 0.5, c.z - R, c.x + R, c.y + 1.8, c.z + R);
        debugBox(sl, box);
        LivingEntity best = null; double bd = Double.MAX_VALUE;
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box, x -> x != this && x.isAlive() && InfectedHumanEntity.isPrey(x) && grabbable(x))) {
            double dd = e.position().distanceToSqr(c);
            if (dd < bd) { bd = dd; best = e; }
        }
        if (best == null || !hitOnce.add(best.getId())) return false;
        held = best; mode = HOLD; t = 0; sRollHold = sRoll;
        this.level().broadcastEntityEvent(this, EV_HOLD);
        this.playSound(ModSounds.GLUTTON_BITE.get(), 1.6F, 0.6F);
        blood(best.position().add(0, best.getBbHeight() * 0.6, 0), 14);
        return true;
    }
    private void tickHold(ServerLevel sl) {
        LivingEntity e = held;
        if (e == null || e.isRemoved()) { release(); return; }
        if (!e.isAlive()) { absorb(sl, e); release(); return; }
        if (e.distanceTo(this) > 6) { release(); return; }
        // 붙잡은 채 천천히 굴러다님 (앞으로, 조금씩 방향을 바꿈)
        if (t % 30 == 0) lockYaw = this.getYRot() + (this.random.nextFloat() - 0.5F) * 90.0F;
        turnTo(lockYaw, 3);
        cur = TsuchikorobiConfig.HOLD_SPEED.get(); eff = cur;
        this.getNavigation().stop();
        this.setSpeed((float) eff); this.setZza((float) eff);
        // 대상 = 머리 무리 앞 (1.3, 1.0) — 구를 때 공과 같이 돎
        float s = this.getScale();
        double cy = CENTER * s, f0 = 1.3 * s, u0 = 1.0 * s - cy, a = sRoll - sRollHold;
        double f = f0 * Math.cos(a) + u0 * Math.sin(a), u = -f0 * Math.sin(a) + u0 * Math.cos(a);
        Vec3 want = local(f, cy + u, 0);
        Vec3 pull = want.subtract(e.position());
        e.setDeltaMovement(pull.scale(0.7).add(this.getDeltaMovement()));
        e.hurtMarked = true;
        e.fallDistance = 0;
        if (t % 20 == 0) e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 60, 0));         // 같이 구르며 어지러움
        if (t % 20 == TsuchikorobiAnimations.HOLD_BITE_TICK) {                                    // 1초마다 물어뜯음
            e.invulnerableTime = 0;
            if (e.hurt(this.damageSources().mobAttack(this), TsuchikorobiConfig.HOLD_BITE.get().floatValue())) {
                blood(e.position().add(0, e.getBbHeight() * 0.6, 0), 10);
                this.playSound(ModSounds.GLUTTON_BITE.get(), 1.3F, 0.7F);
            }
            if (!e.isAlive()) { absorb(sl, e); release(); return; }
        }
        if (t >= TsuchikorobiConfig.HOLD_TICKS.get()) release();
    }
    private void release() {
        LivingEntity e = held; held = null;
        if (e != null && e.isAlive()) {
            e.setDeltaMovement(fwd().scale(0.5).add(0, 0.3, 0)); e.hurtMarked = true;
        }
        cdGrab = TsuchikorobiConfig.GRAB_COOLDOWN.get();
        toRoll();
    }
    private void absorb(ServerLevel sl, LivingEntity e) {
        if (absorbed >= TsuchikorobiConfig.ABSORB_MAX.get()) return;
        absorbed++;
        applyAbsorb();
        this.heal(TsuchikorobiConfig.ABSORB_HEALTH.get().floatValue());
        this.level().broadcastEntityEvent(this, EV_ABSORB);
        sl.sendParticles(BLOOD, this.getX(), this.getY() + CENTER * this.getScale(), this.getZ(), 40, 0.9, 0.9, 0.9, 0);
        this.playSound(SoundEvents.SLIME_SQUISH, 2.0F, 0.4F);
        this.playSound(SoundEvents.ZOMBIE_INFECT, 1.6F, 0.5F);
    }
    private void applyAbsorb() {
        mod(Attributes.MAX_HEALTH, M_HEALTH, absorbed * TsuchikorobiConfig.ABSORB_HEALTH.get());
        mod(Attributes.SCALE, M_SCALE, absorbed * TsuchikorobiConfig.ABSORB_SIZE.get());
    }
    private void mod(Holder<Attribute> attr, ResourceLocation id, double v) {
        var inst = this.getAttribute(attr);
        if (inst == null) return;
        inst.removeModifier(id);
        if (v != 0) inst.addPermanentModifier(new AttributeModifier(id, v, attr == Attributes.SCALE ? AttributeModifier.Operation.ADD_MULTIPLIED_BASE : AttributeModifier.Operation.ADD_VALUE));
    }

    // ---------------------------------------------------------------- ③ 튀어 올라 내려찍기
    private void tickBounce(ServerLevel sl) {
        LivingEntity e = atk;
        int J = TsuchikorobiAnimations.BOUNCE_JUMP_TICK, H = TsuchikorobiAnimations.BOUNCE_HIT_TICK;
        if (t < J) {                                                                         // 몸을 납작하게 눌렀다 (0.5초, 신호)
            hold();
            if (e != null && e.isAlive() && t < 8) turnTo(yawTo(e.position()), 20);
            if (t == 8) {                                                                    // 착지 지점 고정 = 대상 현재 위치 + 속도 × 12틱
                Vec3 at = e != null && e.isAlive() ? e.position().add(e.getDeltaMovement().multiply(12, 0, 12)) : this.position().add(fwd().scale(5));
                bounceTo = new Vec3(at.x, e != null ? e.getY() : this.getY(), at.z);
                lockFace(yawTo(bounceTo));
            }
            if (t % 3 == 0) sl.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + 0.2, this.getZ(), 6, 1.2, 0.05, 1.2, 0);
            return;
        }
        if (t == J) { bounceFrom = this.position(); this.setNoGravity(true); this.playSound(SoundEvents.SLIME_JUMP, 2.0F, 0.4F); }
        if (!bounceHit && t >= J && t <= H && bounceFrom != null && bounceTo != null) {
            double s = Math.min(1.0, (t + 1 - J) / (double) (H - J));
            double h = TsuchikorobiConfig.BOUNCE_HEIGHT.get();
            Vec3 want = bounceFrom.lerp(bounceTo, s).add(0, 4 * h * s * (1 - s), 0);
            this.setDeltaMovement(want.subtract(this.position()));
            this.hurtMarked = true;
            boolean landed = t > J + (H - J) / 2 && (this.onGround() || this.verticalCollisionBelow);
            if (t == H || landed) { bounceImpact(sl); }
        }
        if (bounceHit && retryAt == t) { bounceImpact(sl); retryAt = -1; }
        if (t >= TsuchikorobiAnimations.BOUNCE_LENGTH_TICKS) { this.setNoGravity(false); toRoll(); }
    }
    private void bounceImpact(ServerLevel sl) {
        boolean first = !bounceHit;
        bounceHit = true;
        this.setNoGravity(false);
        this.setDeltaMovement(0, -0.3, 0);
        double R = TsuchikorobiConfig.BOUNCE_RADIUS.get() * this.getScale();
        Vec3 c = this.position();
        if (first) {
            this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.4F, 0.6F);
            this.playSound(SoundEvents.SLIME_SQUISH, 2.0F, 0.3F);
            BlockState below = this.level().getBlockState(BlockPos.containing(c).below());
            if (!below.isAir()) sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, below), c.x, c.y + 0.1, c.z, 80, R * 0.5, 0.1, R * 0.5, 0.2);
            sl.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y + 0.3, c.z, 2, 0.5, 0, 0.5, 0);
            sl.sendParticles(BLOOD, c.x, c.y + 0.5, c.z, 30, R * 0.4, 0.2, R * 0.4, 0);
        }
        boolean any = false;
        AABB box = new AABB(c.x - R, c.y - 0.5, c.z - R, c.x + R, c.y + 1.5 + 1.8, c.z + R);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box, x -> x != this && x.isAlive() && InfectedHumanEntity.isPrey(x))) {
            double dist = Math.sqrt(e.distanceToSqr(c.x, e.getY(), c.z)) - e.getBbWidth() * 0.5;
            if (dist > R || e.getY() > c.y + 1.5 || !hitOnce.add(e.getId())) continue;
            float dmg = (float) Mth.lerp(Mth.clamp(dist / R, 0, 1), TsuchikorobiConfig.BOUNCE_CENTER.get(), TsuchikorobiConfig.BOUNCE_EDGE.get());
            if (e.hurt(this.damageSources().mobAttack(this), dmg)) {
                any = true;
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, TsuchikorobiConfig.CRUSH_SLOW.get(), 2));
                Vec3 out = e.position().subtract(c).multiply(1, 0, 1);
                if (out.lengthSqr() > 1e-4) e.setDeltaMovement(e.getDeltaMovement().add(out.normalize().scale(0.5)).add(0, 0.3, 0));
                e.hurtMarked = true;
            }
        }
        debugBox(sl, box);
        if (first && !any) retryAt = t + 1;                                                  // 빗나가면 +1틱에 한 번 더
    }

    // ---------------------------------------------------------------- ④ 합창 비명
    private void tickScream(ServerLevel sl) {
        hold();
        LivingEntity e = atk;
        if (e != null && e.isAlive() && t < TsuchikorobiAnimations.SCREAM_CALL_TICK - 3) turnTo(yawTo(e.position()), 15);
        if (t == 1) { this.playSound(ModSounds.SCREAMER_SCREAM.get(), 3.0F, 0.55F); this.playSound(ModSounds.BILE_SCREAM.get(), 2.5F, 0.6F); }
        if (t == TsuchikorobiAnimations.SCREAM_CALL_TICK) screamEffect(sl, e);
        if (t >= TsuchikorobiAnimations.SCREAM_LENGTH_TICKS) toRoll();
    }
    /** 합창 비명 효과: 반경 10칸 멀미 + 구속 I, 주변 감염체를 대상에게 부름 */
    private void screamEffect(ServerLevel sl, LivingEntity e) {
        {
            double R = TsuchikorobiConfig.SCREAM_RADIUS.get();
            int dur = TsuchikorobiConfig.SCREAM_EFFECT.get();
            Vec3 c = this.position().add(0, CENTER * this.getScale(), 0);
            for (LivingEntity v : sl.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(R), x -> x != this && x.isAlive() && InfectedHumanEntity.isPrey(x))) {
                if (v.getBoundingBox().getCenter().distanceTo(c) > R) continue;                 // 반경 10칸 구, 벽 상관없음
                if (dur > 0) { v.addEffect(new MobEffectInstance(MobEffects.CONFUSION, dur, 0)); v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, dur, 0)); }
            }
            double C = TsuchikorobiConfig.SCREAM_CALL.get();
            LivingEntity prey = e != null && e.isAlive() ? e : this.getTarget();
            if (prey != null && C > 0)
                for (Mob m : sl.getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(C), m -> m != this && m.isAlive() && InfectedHumanEntity.isInfected(m)))
                    if (m.getTarget() == null) m.setTarget(prey);
            sl.sendParticles(ParticleTypes.SONIC_BOOM, c.x, c.y, c.z, 1, 0, 0, 0, 0);
            sl.sendParticles(BLOOD, c.x, c.y, c.z, 20, 1.0, 1.0, 1.0, 0);
            debugBox(sl, new AABB(c, c).inflate(R));
            NoiseEvents.emit(sl, c, TsuchikorobiConfig.RS_NOISE.get(), NoiseEvents.Kind.SCREAM, this);
        }
    }

    // ---------------------------------------------------------------- 구르며 비명 (40~80틱마다, 빠르면 20~40틱)
    private void rollScream(ServerLevel sl) {
        if (cryAt >= 0 && --cryAt == 0) {                                                    // 동작 3틱에 소리 + 소음
            cryAt = -1;
            this.playSound(ModSounds.SCREAMER_SCREAM.get(), 2.2F, 0.5F + this.random.nextFloat() * 0.15F);
            Vec3 c = this.position().add(0, CENTER * this.getScale(), 0);
            NoiseEvents.emit(sl, c, TsuchikorobiConfig.RS_NOISE.get(), NoiseEvents.Kind.SCREAM, this);
        }
        if (mode != ROLL || eff < TsuchikorobiConfig.RS_MIN_SPEED.get()) return;
        if (--rsT > 0) return;
        boolean fast = eff >= TsuchikorobiConfig.RS_FAST_SPEED.get();
        int a = fast ? TsuchikorobiConfig.RS_FAST_MIN.get() : TsuchikorobiConfig.RS_MIN.get(), b = fast ? TsuchikorobiConfig.RS_FAST_MAX.get() : TsuchikorobiConfig.RS_MAX.get();
        rsT = a + this.random.nextInt(Math.max(1, b - a + 1));
        this.level().broadcastEntityEvent(this, EV_ROLL_SCREAM);
        cryAt = TsuchikorobiAnimations.ROLL_SCREAM_CRY_TICK;
    }

    // ---------------------------------------------------------------- 구르는 소리 (16칸 밖에서도 들림)
    private void rollNoise(ServerLevel sl) {
        if (eff < 0.08 || !this.onGround()) { rollSound = 0; return; }
        int every = Mth.clamp((int) (6 / Math.max(0.1, eff * 2.5)), 3, 16);
        if (++rollSound >= every) {
            rollSound = 0;
            this.playSound(SoundEvents.SLIME_SQUISH, 1.8F, 0.45F + this.random.nextFloat() * 0.1F);
            this.playSound(SoundEvents.SKELETON_STEP, 1.6F, 0.5F + this.random.nextFloat() * 0.2F);
        }
    }

    // ---------------------------------------------------------------- 판정 도구
    /** 발밑 기준 (앞 f, 위 u, 오른쪽 r) 칸 → 월드 (몸 방향 yBodyRot) */
    public Vec3 local(double f, double u, double r) {
        float yr = this.yBodyRot * Mth.DEG_TO_RAD;
        double fx = -Mth.sin(yr), fz = Mth.cos(yr);
        return new Vec3(this.getX() + fx * f - fz * r, this.getY() + u, this.getZ() + fz * f + fx * r);
    }
    private void debugBox(ServerLevel sl, AABB b) {
        if (!TsuchikorobiConfig.DEBUG_HITBOX.get()) return;
        for (double x : new double[]{b.minX, b.maxX}) for (double y : new double[]{b.minY, b.maxY}) for (double z : new double[]{b.minZ, b.maxZ})
            sl.sendParticles(DEBUG, x, y, z, 1, 0, 0, 0, 0);
        for (int i = 0; i <= 8; i++) {
            double k = i / 8.0;
            sl.sendParticles(DEBUG, Mth.lerp(k, b.minX, b.maxX), b.minY, b.minZ, 1, 0, 0, 0, 0);
            sl.sendParticles(DEBUG, Mth.lerp(k, b.minX, b.maxX), b.maxY, b.maxZ, 1, 0, 0, 0, 0);
            sl.sendParticles(DEBUG, b.minX, b.minY, Mth.lerp(k, b.minZ, b.maxZ), 1, 0, 0, 0, 0);
            sl.sendParticles(DEBUG, b.maxX, b.maxY, Mth.lerp(k, b.minZ, b.maxZ), 1, 0, 0, 0, 0);
        }
    }
    private void blood(Vec3 at, int n) { if (this.level() instanceof ServerLevel sl) sl.sendParticles(BLOOD, at.x, at.y, at.z, n, 0.3, 0.3, 0.3, 0); }

    // ================================================================ 맞음 · 약점
    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (this.level().isClientSide) return super.hurt(src, amount);
        if (weakHit(src)) {
            amount *= TsuchikorobiConfig.WEAK_MULT.get().floatValue();
            if (this.level() instanceof ServerLevel sl) { Vec3 c = this.position().add(0, CENTER * this.getScale(), 0); sl.sendParticles(ParticleTypes.CRIT, c.x, c.y, c.z, 12, 0.3, 0.3, 0.3, 0.2); }
        }
        if (mode == FUSE && this.random.nextDouble() < TsuchikorobiConfig.FUSE_CANCEL.get()) { cancelFuse(); return true; }   // 합체 중 맞으면 멈출 수 있음
        if (stunT > 0 && !src.is(net.minecraft.tags.DamageTypeTags.IS_FALL)) amount *= com.example.encroach.AiConfig.TS_STUN_TAKEN.get().floatValue();   // Q-025 기절 중 받는 피해 +25%
        boolean ok = super.hurt(src, amount);
        if (ok && this.isAlive()) {
            this.level().broadcastEntityEvent(this, EV_HURT);
            if (held != null && amount >= TsuchikorobiConfig.HOLD_BREAK.get()) release();       // 붙잡힌 동안 세게 맞으면 놓침
        }
        return ok;
    }
    /** 맞은 자리가 가운데 머리 무리(공 중심 반경 0.6칸)인지: 투사체는 그 길, 근접은 공격자 시선 */
    private boolean weakHit(DamageSource src) {
        double R = TsuchikorobiConfig.WEAK_RADIUS.get() * this.getScale();
        if (R <= 0) return false;
        Entity direct = src.getDirectEntity();
        Vec3 a = null, b = null;
        if (direct instanceof Projectile || (direct != null && direct != src.getEntity())) {
            Vec3 v = direct.getDeltaMovement();
            b = direct.position().add(v.scale(1.0)); a = direct.position().subtract(v.scale(1.5));
        } else if (src.getEntity() instanceof LivingEntity at) { a = at.getEyePosition(); b = a.add(at.getViewVector(1.0F).scale(6)); }
        if (a == null) return false;
        Vec3 c = this.position().add(0, CENTER * this.getScale(), 0);
        return new AABB(c, c).inflate(R).clip(a, b).isPresent();
    }
    @Override public boolean causeFallDamage(float d, float m, DamageSource s) {
        if (mode == BOUNCE) return false;
        if (ai() && d >= com.example.encroach.AiConfig.TS_FALL_MIN.get()) {                                            // Q-025 4칸 이상 떨어짐: 자기 피해(칸 × 3, 최대 체력 40%까지) + 2초 기절
            float dmg = (float) Math.min(d * com.example.encroach.AiConfig.TS_FALL_DMG.get(), this.getMaxHealth() * com.example.encroach.AiConfig.TS_FALL_CAP.get());
            stunT = com.example.encroach.AiConfig.TS_STUN.get();
            cur = 0; eff = 0;
            com.example.encroach.ai.AiMind md = com.example.encroach.ai.EncroachAi.mind(this);
            md.stunUntil = Math.max(md.stunUntil, this.level().getGameTime() + stunT);
            md.pendingReason = "추락 " + (int) d + "칸 — 기절";
            this.playSound(SoundEvents.SLIME_SQUISH, 2.0F, 0.3F);
            if (this.level() instanceof ServerLevel sl) sl.sendParticles(BLOOD, this.getX(), this.getY() + 0.5, this.getZ(), 40, 1.2, 0.3, 1.2, 0);
            this.hurt(this.damageSources().fall(), dmg);
            return true;
        }
        return super.causeFallDamage(d, m, s);
    }
    @Override public int getMaxFallDistance() { return ai() && this.getTarget() != null ? 256 : super.getMaxFallDistance(); }   // Q-025 · 테스트 1차 A-2: 추격 중(CHASE_ROLL)엔 낙하 회피 끔 — 배회(대상 없음) 때만 4칸 낙하 회피
    @Override public boolean isPushable() { return mode != HOLD && super.isPushable(); }
    /** 붙잡은 대상은 몸에서 밀어내지 않음 (머리 무리 앞에 끼워 둠) */
    @Override protected void doPush(Entity e) { if (e != held) super.doPush(e); }

    // ================================================================ 사망 — 분열
    @Override
    protected void tickDeath() {
        ++this.deathTime;
        if (held != null) release();
        if (!members.isEmpty()) freeMembers();
        if (!this.level().isClientSide && this.deathTime == TsuchikorobiAnimations.DEATH_SPLIT_TICK && !split) splitApart();
        if (this.deathTime >= TsuchikorobiAnimations.DEATH_LENGTH_TICKS && !this.level().isClientSide() && !this.isRemoved()) {
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.remove(RemovalReason.KILLED);
        }
    }
    private void splitApart() {
        split = true;
        if (!(this.level() instanceof ServerLevel sl)) return;
        int crawlers = TsuchikorobiConfig.SPLIT_CRAWLERS.get(), humans = TsuchikorobiConfig.SPLIT_HUMANS.get();
        int extra = Math.min(absorbed, TsuchikorobiConfig.SPLIT_EXTRA_MAX.get());
        List<EntityType<? extends Mob>> out = new ArrayList<>();
        for (int i = 0; i < crawlers; i++) out.add(ModEntities.INFECTED_CRAWLER.get());
        for (int i = 0; i < humans + extra; i++) out.add(ModEntities.INFECTED_HUMAN.get());
        int n = out.size();
        for (int i = 0; i < n; i++) {
            Mob m = out.get(i).create(sl);
            if (m == null) continue;
            double a = (i + 0.5) / n * Math.PI * 2 + this.random.nextDouble() * 0.4;
            double r = 1.2 * this.getScale();
            m.moveTo(this.getX() + Math.cos(a) * r, this.getY() + 0.1, this.getZ() + Math.sin(a) * r, (float) Math.toDegrees(a) - 90.0F, 0);
            m.finalizeSpawn(sl, sl.getCurrentDifficultyAt(m.blockPosition()), MobSpawnType.CONVERSION, null);
            if (this.getTarget() != null) m.setTarget(this.getTarget());
            sl.addFreshEntity(m);
        }
        sl.sendParticles(BLOOD, this.getX(), this.getY() + 1.2, this.getZ(), 60, 1.2, 0.8, 1.2, 0);
        sl.sendParticles(ParticleTypes.CRIMSON_SPORE, this.getX(), this.getY() + 1.2, this.getZ(), 50, 1.2, 0.8, 1.2, 0.03);
        this.playSound(SoundEvents.SLIME_DEATH, 2.0F, 0.4F);
        this.playSound(ModSounds.GLUTTON_BITE.get(), 1.6F, 0.5F);
    }
    @Override public void remove(RemovalReason r) { if (held != null) release(); if (!members.isEmpty()) freeMembers(); super.remove(r); }

    // ================================================================ 저장
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Absorbed", absorbed);
        tag.putInt("Fused", fused);
    }
    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        absorbed = tag.getInt("Absorbed");
        if (tag.contains("Fused")) fused = tag.getInt("Fused");
        applyAbsorb(); applyFused();
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.ZOMBIE_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.ZOMBIE_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ZOMBIE_DEATH; }
    @Override public float getVoicePitch() { return 0.45F + this.random.nextFloat() * 0.15F; }
    @Override protected float getSoundVolume() { return 2.0F; }
    @Override public boolean isAlliedTo(Entity other) { return InfectedHumanEntity.isInfected(other) || super.isAlliedTo(other); }
    @Override public boolean canAttack(LivingEntity t) { return !InfectedHumanEntity.isInfected(t) && super.canAttack(t); }

    // ================================================================ 등장
    /** 자연 스폰 없음 — 감염 인간 7명 이상이 모이면 합체로만 생김 (생성 알 · 명령은 됨) */
    public static boolean spawnRule(EntityType<TsuchikorobiEntity> type, ServerLevelAccessor l, MobSpawnType reason, BlockPos p, RandomSource r) {
        if (l.getDifficulty() == Difficulty.PEACEFUL) return false;
        return reason != MobSpawnType.NATURAL && reason != MobSpawnType.CHUNK_GENERATION;
    }

    // ================================================================ 합체 (감염 인간 계열 7명 이상이 모이면)
    private void applyFused() {
        mod(Attributes.MAX_HEALTH, M_FUSED, Math.max(0, fused - TsuchikorobiConfig.FUSE_COUNT.get()) * TsuchikorobiConfig.HEALTH_PER_EXTRA.get());
    }
    /** 합체 시작: 모인 감염 인간들은 멈춰 떨다가 가운데로 끌려 들어옴 */
    public void startFuse(List<Mob> ms) {
        members.clear(); members.addAll(ms);
        fused = Math.max(TsuchikorobiConfig.FUSE_COUNT.get(), ms.size());
        mode = FUSE; t = 0;
        long now = this.level().getGameTime();
        for (Mob m : ms) { m.setNoAi(true); m.getPersistentData().putLong(FUSING, now); }
        this.level().broadcastEntityEvent(this, EV_FUSE);
        this.playSound(SoundEvents.ZOMBIE_INFECT, 2.0F, 0.5F);
    }
    private void tickFuse(ServerLevel sl) {
        hold();
        Vec3 c = this.position().add(0, CENTER * 0.6, 0);
        for (Mob m : members) {
            if (!m.isAlive()) continue;
            Vec3 to = c.subtract(m.position());                                              // 점점 세게 끌려 들어감 (멈춘 몸이라 자리를 직접 옮김)
            Vec3 p = m.position().add(to.scale(Math.min(0.25, 0.02 + t * 0.004)));
            m.setPos(p.x, Math.max(m.getY(), this.getY()), p.z);
            if (t % 4 == 0) sl.sendParticles(BLOOD, m.getX(), m.getY() + 1.0, m.getZ(), 4, 0.2, 0.4, 0.2, 0);
        }
        if (t % 6 == 0) { this.playSound(SoundEvents.SKELETON_HURT, 1.6F, 0.4F + this.random.nextFloat() * 0.3F); this.playSound(SoundEvents.SLIME_SQUISH, 1.4F, 0.5F); }
        if (t == TsuchikorobiAnimations.FUSE_DONE_TICK) {                                     // 원래 감염 인간들 제거
            int n = 0;
            for (Mob m : members) if (m.isAlive()) { m.discard(); n++; }
            members.clear();
            fused = Math.max(TsuchikorobiConfig.FUSE_COUNT.get(), Math.min(TsuchikorobiConfig.FUSE_MAX.get(), Math.max(n, fused)));
            applyFused(); this.setHealth(this.getMaxHealth());
            sl.sendParticles(BLOOD, this.getX(), this.getY() + CENTER, this.getZ(), 60, 1.2, 1.0, 1.2, 0);
            sl.sendParticles(ParticleTypes.CRIMSON_SPORE, this.getX(), this.getY() + CENTER, this.getZ(), 40, 1.2, 1.0, 1.2, 0.02);
        }
        if (t == TsuchikorobiAnimations.FUSE_DONE_TICK + 4) {                                 // 첫 합창 비명
            this.playSound(ModSounds.SCREAMER_SCREAM.get(), 3.0F, 0.55F);
            screamEffect(sl, this.getTarget());
            cdScream = TsuchikorobiConfig.SCREAM_COOLDOWN.get();
        }
        if (t >= TsuchikorobiAnimations.FUSE_LENGTH_TICKS) { cur = TsuchikorobiConfig.START_SPEED.get(); toRoll(); }
    }
    private void freeMembers() {
        for (Mob m : members) if (m.isAlive()) { m.setNoAi(false); m.getPersistentData().remove(FUSING); }
        members.clear();
    }
    /** 합체 중 맞아서 멈춤: 감염 인간들은 풀려나고 공은 흩어짐 */
    private void cancelFuse() {
        freeMembers();
        if (this.level() instanceof ServerLevel sl) sl.sendParticles(BLOOD, this.getX(), this.getY() + 1, this.getZ(), 30, 1.0, 0.6, 1.0, 0);
        this.playSound(SoundEvents.SLIME_DEATH, 1.6F, 0.5F);
        this.discard();
    }

    /** 1초마다: 감염 인간 계열이 반경 안에 7명 이상 모여 5초 → 그 자리에서 합체 (잠식 3단계 이상, 48칸 안에 다른 츠치코로비 없음) */
    public static void onServerTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post e) {
        var server = e.getServer();
        int every = ai() ? Math.max(1, com.example.encroach.AiConfig.TS_FUSE_EVERY.get()) : 20;                         // 3단계: 10틱마다 묶음 검사
        if (server.getTickCount() % every != 0) return;
        ServerLevel sl = server.overworld();
        if (sl == null || sl.getDifficulty() == Difficulty.PEACEFUL) return;
        long now = sl.getGameTime();
        boolean phaseOk = com.example.encroach.core.EncroachData.get(server).phase() >= TsuchikorobiConfig.SPAWN_PHASE.get();
        boolean red = RedMoon.active();
        double R = red ? TsuchikorobiConfig.FUSE_RADIUS_RED.get() : TsuchikorobiConfig.FUSE_RADIUS.get();
        int need = red ? TsuchikorobiConfig.FUSE_TICKS_RED.get() : TsuchikorobiConfig.FUSE_TICKS.get(), count = TsuchikorobiConfig.FUSE_COUNT.get();
        Set<EntityType<?>> types = fuseTypes();
        List<Mob> cand = new ArrayList<>();
        for (Entity en : sl.getAllEntities()) if (en instanceof Mob m && types.contains(m.getType()) && m.isAlive()) cand.add(m);
        Set<Mob> used = new HashSet<>();
        for (Mob m : cand) {
            CompoundTag d = m.getPersistentData();
            if (d.contains(FUSING)) {                                                        // 합체하다 남겨진 몸 (공이 사라짐) → 풀어 줌
                if (now - d.getLong(FUSING) > 200) { m.setNoAi(false); d.remove(FUSING); }
                continue;
            }
            if (!phaseOk || used.contains(m)) { d.remove("encroach_tsuchi_gather"); continue; }
            List<Mob> near = sl.getEntitiesOfClass(Mob.class, m.getBoundingBox().inflate(R), o -> o != m && o.isAlive() && types.contains(o.getType())
                    && !o.getPersistentData().contains(FUSING) && !used.contains(o) && o.distanceToSqr(m) <= R * R);
            if (near.size() + 1 < count) { d.remove("encroach_tsuchi_gather"); continue; }
            int g = d.getInt("encroach_tsuchi_gather") + every;
            d.putInt("encroach_tsuchi_gather", g);
            if (g < need) continue;
            if (ai() && (com.example.encroach.entity.infected.LandInfectedHooks.striking(m) || near.stream().anyMatch(com.example.encroach.entity.infected.LandInfectedHooks::striking))) continue;   // 한 명이라도 공격 중이면 끝날 때까지 미룸
            double ex = TsuchikorobiConfig.FUSE_EXCLUDE.get();
            if (ex > 0 && !sl.getEntitiesOfClass(TsuchikorobiEntity.class, m.getBoundingBox().inflate(ex)).isEmpty()) continue;
            near.sort(Comparator.comparingDouble(o -> o.distanceToSqr(m)));
            List<Mob> group = new ArrayList<>();
            group.add(m);
            for (Mob o : near) if (group.size() < TsuchikorobiConfig.FUSE_MAX.get()) group.add(o);
            double cx = 0, cz = 0, cy = Double.MAX_VALUE;
            for (Mob o : group) { cx += o.getX(); cz += o.getZ(); cy = Math.min(cy, o.getY()); }
            cx /= group.size(); cz /= group.size();
            TsuchikorobiEntity t = ModEntities.TSUCHIKOROBI.get().create(sl);
            if (t == null) continue;
            t.moveTo(cx, cy, cz, m.getYRot(), 0);
            if (!sl.noCollision(t, t.getBoundingBox())) t.moveTo(m.getX(), m.getY(), m.getZ(), m.getYRot(), 0);
            t.setTarget(m.getTarget());
            sl.addFreshEntity(t);
            t.startFuse(group);
            used.addAll(group);
            for (Mob o : group) o.getPersistentData().remove("encroach_tsuchi_gather");
        }
    }
    private static Set<EntityType<?>> fuseTypes() {
        Set<EntityType<?>> out = new HashSet<>();
        for (String id : TsuchikorobiConfig.FUSE_TYPES.get()) {
            var rl = ResourceLocation.tryParse(id);
            if (rl != null) net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getOptional(rl).ifPresent(out::add);
        }
        return out;
    }
}
