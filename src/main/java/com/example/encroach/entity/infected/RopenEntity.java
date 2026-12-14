package com.example.encroach.entity.infected;

import com.example.encroach.RopenConfig;
import com.example.encroach.client.animation.RopenAnimations;
import com.example.encroach.client.model.RopenModel;
import com.example.encroach.core.EncroachData;
import com.example.encroach.core.PhaseGate;
import com.example.encroach.effect.MyceliumEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCandleBlock;
import net.minecraft.world.level.block.BaseTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.*;

/**
 * 로펜 (ropen) — 감염 팬텀의 진화형. 하늘에서 크게 맴돌다 공격 패턴을 하나 고름 (같은 패턴 연속 금지).
 *  ① 급강하 갈퀴 → ② 맞으면 낚아채 끌고 올라감 · ③ 포자 폭격 (등 주머니 3개) · ④ 날개 돌풍 · ⑤ 꼬리 독침 (대상 바로 위에 멈춰 섰을 때만)
 *  - 판정은 RopenAnimations 의 *_TICK 에만. 판정 자리는 '몸 중심' 기준 (앞 f, 위 u, 오른쪽 r) 칸 — 몸 중심 = 발 위 0.45칸 (렌더러가 모델을 그만큼 내려 그림)
 *  - 대상이 지붕 아래면 포자 폭격만, 30초 넘게 숨으면 날아가 버림
 *  - 등 포자 주머니 3개는 따로 맞출 수 있음 (각 체력 8): 터지면 본체 피해 10 + 포자 구름, 폭격 덩어리 −1
 * 모든 수치: config/encroach-ropen.toml
 */
public class RopenEntity extends Monster implements RopenModel.Animated, com.example.encroach.ai.EncroachAi.FlyingStun {
    private static final EntityDataAccessor<Byte> SACS = SynchedEntityData.defineId(RopenEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> FLAP = SynchedEntityData.defineId(RopenEntity.class, EntityDataSerializers.BOOLEAN);
    private static final byte EV_DIVE = 81, EV_RAKE = 82, EV_CARRY = 83, EV_BOMB = 84, EV_GUST = 85, EV_STING = 86, EV_HURT = 87, EV_EVOLVE = 88, EV_STOP = 89;
    private static final int CIRCLE = 0, DIVE = 1, RAKE = 2, CARRY = 3, BOMB = 4, GUST = 5, STING = 6, LEAVE = 7, EVOLVE = 8;
    public static final double CENTER = 0.45;                                            // 몸 중심 높이 (발 기준)
    /** 등 포자 주머니 자리 (앞, 위, 오른쪽) — 오른쪽 큰 것 · 가운데 · 왼쪽 작은 것 */
    private static final double[][] SAC_AT = {{0.06, 0.19, 0.22}, {-0.19, 0.19, 0.0}, {-0.38, 0.19, -0.22}};
    private static final DustParticleOptions DEBUG = new DustParticleOptions(new Vector3f(1.0F, 0.9F, 0.1F), 0.7F);
    private static final DustParticleOptions SPORE = new DustParticleOptions(new Vector3f(0.75F, 0.12F, 0.22F), 1.2F);
    private static final DustParticleOptions BLOOD = new DustParticleOptions(new Vector3f(0.45F, 0.02F, 0.05F), 1.3F);

    // 클라이언트 애니메이션
    public final AnimationState fly = new AnimationState(), glide = new AnimationState(), dive = new AnimationState(), rake = new AnimationState(),
            carry = new AnimationState(), bomb = new AnimationState(), gust = new AnimationState(), sting = new AnimationState(),
            hurtA = new AnimationState(), death = new AnimationState(), evolve = new AnimationState();
    private final int[] startTick = new int[8];

    // 서버
    private int mode = CIRCLE, t, gap, last = -1, hiddenT, approachT;
    private int cdDive, cdGrab, cdBomb, cdGust, cdSting;
    private double orbit = Math.random() * Math.PI * 2;
    private int orbitDir = Math.random() < 0.5 ? 1 : -1;
    private Vec3 dir = Vec3.ZERO, prevMid;
    private float lockYaw;
    private boolean approaching;
    private LivingEntity atk, held;
    private final float[] sacHp = new float[3];
    private final Set<Integer> hitOnce = new HashSet<>();
    private Vec3 home;

    public RopenEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 20;
        this.setNoGravity(true);
        this.moveControl = new net.minecraft.world.entity.ai.control.MoveControl(this) { @Override public void tick() {} };
        set(Attributes.MAX_HEALTH, RopenConfig.HEALTH.get()); this.setHealth(this.getMaxHealth());
        set(Attributes.ARMOR, RopenConfig.ARMOR.get());
        set(Attributes.FOLLOW_RANGE, RopenConfig.DETECT.get());
        Arrays.fill(sacHp, RopenConfig.SAC_HEALTH.get().floatValue());
    }
    private void set(net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a, double v) { var i = this.getAttribute(a); if (i != null) i.setBaseValue(v); }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 70).add(Attributes.ARMOR, 4).add(Attributes.ATTACK_DAMAGE, 9)
                .add(Attributes.FOLLOW_RANGE, 48).add(Attributes.FLYING_SPEED, 0.6).add(Attributes.MOVEMENT_SPEED, 0.4).add(Attributes.KNOCKBACK_RESISTANCE, 0.6);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(SACS, (byte) 7);
        b.define(FLAP, true);
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, false, false,
                e -> InfectedHumanEntity.isPrey(e) && (e.level().isNight() || e.level().getMaxLocalRawBrightness(e.blockPosition()) < 8 || this.getTarget() == e)));
    }

    // ================================================================ Animated
    @Override public AnimationState flyState() { return fly; }
    @Override public AnimationState glideState() { return glide; }
    @Override public AnimationState diveState() { return dive; }
    @Override public AnimationState rakeState() { return rake; }
    @Override public AnimationState grab_carryState() { return carry; }
    @Override public AnimationState bombState() { return bomb; }
    @Override public AnimationState gustState() { return gust; }
    @Override public AnimationState stingState() { return sting; }
    @Override public AnimationState hurtState() { return hurtA; }
    @Override public AnimationState deathState() { return death; }
    @Override public AnimationState evolveState() { return evolve; }
    @Override public int sacMask() { return this.entityData.get(SACS); }
    public int sacsLeft() { return Integer.bitCount(sacMask() & 7); }

    // ================================================================ 비행
    @Override public boolean causeFallDamage(float d, float m, DamageSource s) { return false; }
    @Override protected void checkFallDamage(double y, boolean g, BlockState s, BlockPos p) {}
    @Override public boolean isSunBurnTick() { return false; }
    @Override public boolean isPushable() { return false; }
    @Override
    public void travel(Vec3 in) {
        if (this.isControlledByLocalInstance()) {
            if (this.isDeadOrDying()) { this.setDeltaMovement(this.getDeltaMovement().multiply(0.9, 1, 0.9).add(0, -0.04, 0)); }
            this.move(MoverType.SELF, this.getDeltaMovement());
        }
        this.calculateEntityAnimation(false);
    }
    /** goal 쪽으로 속도를 부드럽게 맞춤 */
    private void steer(Vec3 goal, double speed, double accel) {
        Vec3 to = goal.subtract(center());
        double len = to.length();
        Vec3 want = len < 1e-3 ? Vec3.ZERO : to.scale(Math.min(speed, len * 0.25 + 0.05) / len);
        Vec3 v = this.getDeltaMovement();
        this.setDeltaMovement(v.add(want.subtract(v).scale(accel)));
    }
    private void faceVelocity() {
        Vec3 v = this.getDeltaMovement();
        if (v.horizontalDistanceSqr() > 1e-4) face((float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0F, 12);
        float pitch = (float) (-Mth.atan2(v.y, Math.sqrt(v.horizontalDistanceSqr()) + 0.05) * Mth.RAD_TO_DEG);
        this.setXRot(Mth.clamp(this.getXRot() + Mth.clamp(pitch * 0.7F - this.getXRot(), -6, 6), -60, 60));
    }
    private void face(float yaw, float maxStep) {
        float y = Mth.approachDegrees(this.getYRot(), yaw, maxStep);
        this.setYRot(y); this.yBodyRot = y; this.yHeadRot = y;
    }
    private void lockFace(float yaw) { this.setYRot(yaw); this.yRotO = yaw; this.yBodyRot = yaw; this.yBodyRotO = yaw; this.yHeadRot = yaw; }
    private float yawTo(Entity e) { return (float) (Mth.atan2(e.getZ() - this.getZ(), e.getX() - this.getX()) * Mth.RAD_TO_DEG) - 90.0F; }
    public Vec3 center() { return this.position().add(0, CENTER, 0); }

    // ================================================================ 틱
    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) { clientTick(); return; }
        if (home == null) home = this.position();
    }
    private void clientTick() {
        if (this.isDeadOrDying()) { death.startIfStopped(this.tickCount); return; }
        boolean busy = dive.isStarted() || rake.isStarted() || carry.isStarted() || bomb.isStarted() || gust.isStarted() || sting.isStarted() || evolve.isStarted();
        if (this.entityData.get(FLAP) || busy) { fly.startIfStopped(this.tickCount); glide.stop(); }
        else { glide.startIfStopped(this.tickCount); fly.stop(); }
        stopAfter(rake, 1, RopenAnimations.RAKE_LENGTH_TICKS);
        stopAfter(bomb, 2, RopenAnimations.BOMB_LENGTH_TICKS);
        stopAfter(gust, 3, RopenAnimations.GUST_LENGTH_TICKS);
        stopAfter(sting, 4, RopenAnimations.STING_LENGTH_TICKS);
        stopAfter(hurtA, 5, RopenAnimations.HURT_LENGTH_TICKS);
        stopAfter(evolve, 6, RopenAnimations.EVOLVE_LENGTH_TICKS);
        if (this.random.nextInt(4) == 0)
            this.level().addParticle(ParticleTypes.CRIMSON_SPORE, this.getRandomX(0.8), this.getY() + 0.4, this.getRandomZ(0.8), 0, -0.02, 0);
    }
    private void stopAfter(AnimationState s, int i, int len) { if (s.isStarted() && this.tickCount - startTick[i] >= len) s.stop(); }
    private void play(AnimationState s, int i) { startTick[i] = this.tickCount; s.start(this.tickCount); }
    private void stopActs() { dive.stop(); rake.stop(); carry.stop(); bomb.stop(); gust.stop(); sting.stop(); }

    @Override
    public void handleEntityEvent(byte id) {
        switch (id) {
            case EV_DIVE -> { stopActs(); play(dive, 0); }
            case EV_RAKE -> { dive.stop(); play(rake, 1); }
            case EV_CARRY -> { rake.stop(); dive.stop(); play(carry, 7); }
            case EV_BOMB -> { stopActs(); play(bomb, 2); }
            case EV_GUST -> { stopActs(); play(gust, 3); }
            case EV_STING -> { stopActs(); play(sting, 4); }
            case EV_HURT -> play(hurtA, 5);
            case EV_EVOLVE -> { stopActs(); play(evolve, 6); }
            case EV_STOP -> stopActs();
            case 3 -> { stopActs(); death.start(this.tickCount); super.handleEntityEvent(id); }
            default -> super.handleEntityEvent(id);
        }
    }

    /** 감염 팬텀이 진화해 막 태어남: 3초 동안 공중에 멈춰 경련 → 포자 폭발 */
    public void startEvolve() { mode = EVOLVE; t = 0; this.level().broadcastEntityEvent(this, EV_EVOLVE); }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(this.level() instanceof ServerLevel sl) || this.isDeadOrDying()) return;
        if (cdDive > 0) cdDive--; if (cdGrab > 0) cdGrab--; if (cdBomb > 0) cdBomb--; if (cdGust > 0) cdGust--; if (cdSting > 0) cdSting--;
        t++;
        LivingEntity tg = this.getTarget();
        if (tg != null && (!tg.isAlive() || !InfectedHumanEntity.isPrey(tg) || tg.distanceTo(this) > RopenConfig.DETECT.get() * 1.5)) { this.setTarget(null); tg = null; }
        boolean hidden = tg != null && hiddenUnderRoof(tg);
        hiddenT = hidden ? hiddenT + 1 : Math.max(0, hiddenT - 2);
        flap(mode != CIRCLE || this.getDeltaMovement().y > 0.03);
        if (this.tickCount % 10 == 0) { var md = com.example.encroach.ai.EncroachAi.peek(this); if (md != null) md.debugExtra = "로펜 " + new String[]{"맴돌기", "급강하", "갈퀴", "낚아채기", "폭격", "돌풍", "독침", "떠남", "진화"}[mode] + " · 낚아채기 쿨 " + cdGrab / 20 + "초" + (rakeNote == null ? "" : " · " + rakeNote); }
        switch (mode) {
            case EVOLVE -> {
                this.setDeltaMovement(this.getDeltaMovement().scale(0.8));
                if (t % 4 == 0) sl.sendParticles(SPORE, this.getX(), this.getY() + CENTER, this.getZ(), 6, 0.8, 0.3, 0.8, 0);
                if (t == RopenAnimations.EVOLVE_BURST_TICK) {
                    sl.sendParticles(ParticleTypes.CRIMSON_SPORE, this.getX(), this.getY() + CENTER, this.getZ(), 120, 1.5, 0.6, 1.5, 0.05);
                    sl.sendParticles(BLOOD, this.getX(), this.getY() + CENTER, this.getZ(), 40, 1.0, 0.4, 1.0, 0);
                    this.playSound(SoundEvents.PHANTOM_DEATH, 2.0F, 0.4F);
                }
                if (t >= RopenAnimations.EVOLVE_LENGTH_TICKS) toCircle(20);
            }
            case LEAVE -> {
                Vec3 away = home == null ? this.getLookAngle() : this.position().subtract(home).multiply(1, 0, 1);
                if (away.lengthSqr() < 1e-3) away = this.getLookAngle();
                Vec3 v = away.normalize().scale(0.55).add(0, 0.25, 0);
                this.setDeltaMovement(this.getDeltaMovement().add(v.subtract(this.getDeltaMovement()).scale(0.1)));
                faceVelocity();
                if (t > 200 && !this.isPersistenceRequired()) this.discard();
            }
            case DIVE -> tickDive(sl, tg);
            case RAKE -> tickRake(sl, tg);
            case CARRY -> tickCarry(sl);
            case BOMB -> tickBomb(sl, tg);
            case GUST -> tickGust(sl, tg);
            case STING -> tickSting(sl, tg);
            default -> tickCircle(sl, tg, hidden);
        }
    }
    private void flap(boolean on) { if (this.entityData.get(FLAP) != on) this.entityData.set(FLAP, on); }
    private void toCircle(int g) {
        if (mode != CIRCLE) this.level().broadcastEntityEvent(this, EV_STOP);
        mode = CIRCLE; t = 0; gap = Math.max(gap, g); atk = null; approaching = false;
    }
    /** 대상 머리 위로 하늘이 막혀 있나 (지붕 아래) */
    private boolean hiddenUnderRoof(LivingEntity e) { return !e.level().canSeeSky(BlockPos.containing(e.getX(), e.getEyeY() + 0.5, e.getZ())); }

    // ---------------------------------------------------------------- 맴돌기 · 패턴 고르기
    private void tickCircle(ServerLevel sl, LivingEntity tg, boolean hidden) {
        Vec3 c = tg != null ? tg.position() : (home != null ? home : this.position());
        double R = tg != null ? 12 : 18, H = tg != null ? 15 + 2.5 * Math.sin(this.tickCount * 0.03) : 22;
        orbit += orbitDir * 0.028;
        Vec3 goal = c.add(Math.cos(orbit) * R, H, Math.sin(orbit) * R);
        steer(goal, RopenConfig.SPEED.get(), 0.06);
        faceVelocity();
        if (tg == null) return;
        if (hiddenT > RopenConfig.HIDE_LEAVE.get()) { mode = LEAVE; t = 0; this.setTarget(null); return; }   // 30초 넘게 숨음 → 날아가 버림
        if (--gap > 0) return;
        { var md = com.example.encroach.ai.EncroachAi.peek(this); if (md != null && this.level().getGameTime() < md.stunUntil) { gap = 5; return; } }   // 경직 중엔 새 공격 안 고름
        double hd = hdist(tg), dy = this.getY() - tg.getY();
        List<Integer> opts = new ArrayList<>();
        if (hidden) { if (sacsLeft() > 0 && cdBomb <= 0) opts.add(BOMB); }
        else {
            if (cdDive <= 0 && hd >= 8 && hd <= 20 && dy >= 5) opts.add(DIVE);
            if (sacsLeft() > 0 && cdBomb <= 0) opts.add(BOMB);
            if (cdGust <= 0) { opts.add(GUST); if (sacsLeft() == 0) opts.add(GUST); }          // 주머니가 다 터지면 돌풍을 더 자주
            if (cdSting <= 0) opts.add(STING);
        }
        if (opts.size() > 1) opts.removeIf(o -> o == last);                                  // 같은 패턴 연속 금지
        if (opts.isEmpty()) { gap = 10; return; }
        int p = opts.get(this.random.nextInt(opts.size()));
        last = p; atk = tg; t = 0; approaching = true; approachT = 0; hitOnce.clear();
        switch (p) {
            case DIVE -> { mode = DIVE; cdDive = RopenConfig.RAKE_COOLDOWN.get(); this.level().broadcastEntityEvent(this, EV_DIVE); this.playSound(SoundEvents.PHANTOM_SWOOP, 2.0F, 0.6F); }
            case BOMB -> { mode = BOMB; cdBomb = RopenConfig.BOMB_COOLDOWN.get(); dir = horiz(tg.position().subtract(this.position())); }
            case GUST -> { mode = GUST; cdGust = RopenConfig.GUST_COOLDOWN.get(); }
            default -> { mode = STING; cdSting = RopenConfig.STING_COOLDOWN.get(); }
        }
    }
    private double hdist(Entity e) { double dx = e.getX() - this.getX(), dz = e.getZ() - this.getZ(); return Math.sqrt(dx * dx + dz * dz); }
    private static Vec3 horiz(Vec3 v) { Vec3 h = new Vec3(v.x, 0, v.z); return h.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : h.normalize(); }

    // ---------------------------------------------------------------- ① 급강하 → 갈퀴
    private void tickDive(ServerLevel sl, LivingEntity tg) {
        if (tg == null) { toCircle(20); return; }
        if (t < RopenAnimations.DIVE_FOLD_TICK) {                                                       // 날개를 접는 0.5초 (신호): 대상 쪽으로 돌며 살짝 멈칫
            this.setDeltaMovement(this.getDeltaMovement().scale(0.7).add(0, 0.02, 0));
            face(yawTo(tg), 25);
            return;
        }
        if (t == RopenAnimations.DIVE_FOLD_TICK) {                                                      // 방향 고정: 현재 위치 + 속도 × 6틱 쪽으로 일직선
            Vec3 aim = tg.position().add(0, tg.getBbHeight() * 0.5, 0).add(tg.getDeltaMovement().multiply(6, 0, 6));
            dir = aim.subtract(center()).normalize();
            lockFace((float) (Mth.atan2(dir.z, dir.x) * Mth.RAD_TO_DEG) - 90.0F);
            prevMid = center();
        }
        this.setDeltaMovement(dir.scale(RopenConfig.DIVE_SPEED.get()));
        this.setXRot((float) Mth.clamp(-Mth.atan2(dir.y, Math.sqrt(dir.x * dir.x + dir.z * dir.z)) * Mth.RAD_TO_DEG, -60, 60));
        Vec3 c = center(), nxt = c.add(this.getDeltaMovement());
        AABB tb = tg.getBoundingBox();
        boolean close = c.distanceTo(tb.getCenter()) <= 2.5 || tb.inflate(1.2).clip(c, nxt).isPresent();   // 틱 사이로 지나치는 것 방지
        if (close) { mode = RAKE; t = 0; rakeNote = null; prevMid = c; this.level().broadcastEntityEvent(this, EV_RAKE); this.playSound(SoundEvents.PHANTOM_BITE, 1.6F, 0.6F); return; }
        Vec3 to = tg.position().subtract(c);
        if (t > RopenAnimations.DIVE_FOLD_TICK + 40 || this.horizontalCollision || this.verticalCollision || to.dot(dir) < -3) pullUp();
    }
    private void pullUp() {
        Vec3 h = horiz(this.getDeltaMovement());
        this.setDeltaMovement(h.scale(0.6).add(0, 0.5, 0));
        toCircle(30);
    }
    private void tickRake(ServerLevel sl, LivingEntity tg) {
        Vec3 v = this.getDeltaMovement();
        if (t <= RopenAnimations.RAKE_HIT_TICK + 1) {                                                   // 지나치며 긁기: 속도를 줄여 대상 곁을 훑음
            Vec3 want = dir.scale(0.42);
            if (tg != null && this.getY() + CENTER < tg.getY() + tg.getBbHeight() * 0.6) want = new Vec3(want.x, Math.max(0.05, want.y), want.z);
            this.setDeltaMovement(v.add(want.subtract(v).scale(0.5)));
        } else this.setDeltaMovement(v.add(horiz(dir).scale(0.6).add(0, 0.45, 0).subtract(v).scale(0.25)));   // 다시 솟구침
        Vec3 mid = hitPoint(0.9, -0.3, 0);
        if ((t == RopenAnimations.RAKE_HIT_TICK || (t == RopenAnimations.RAKE_HIT_TICK + 1 && hitOnce.isEmpty())) && atk != null) {
            double rh = RopenConfig.RAKE_HAND_RADIUS.get(), rm = RopenConfig.RAKE_MID_RADIUS.get();
            Vec3 hr = hitPoint(0.93, -0.27, 0.92), hl = hitPoint(0.93, -0.27, -0.92);
            this.playSound(SoundEvents.PHANTOM_BITE, 1.4F, 0.7F);
            for (LivingEntity e : foes(sl, mid, 4)) {
                AABB b = e.getBoundingBox();
                boolean in = box(hr, rh).intersects(b) || box(hl, rh).intersects(b) || box(mid, rm).intersects(b)
                        || (prevMid != null && b.inflate(rm).clip(prevMid, mid).isPresent());
                if (!in || !hitOnce.add(e.getId())) continue;
                boolean hurt = e.hurt(this.damageSources().mobAttack(this), RopenConfig.RAKE_DAMAGE.get().floatValue());
                if (e == atk) rakeNote = !hurt ? "갈퀴 막힘(무적 · 방패)" : cdGrab > 0 ? "갈퀴 명중 · 낚아채기 쿨 " + cdGrab / 20 + "초" : !grabbable(e) ? "갈퀴 명중 · 못 잡는 대상(크기 · 크리에이티브 · 탑승)" : "갈퀴 명중 → 낚아챔";
                if (hurt) {
                    int s = RopenConfig.RAKE_SLOW.get();
                    if (s > 0) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, s, 0));
                    blood(e.position().add(0, e.getBbHeight() * 0.6, 0), 14);
                    if (e == atk && cdGrab <= 0 && grabbable(e)) { grab(e); return; }
                }
            }
            debugBox(sl, hr, rh); debugBox(sl, hl, rh); debugBox(sl, mid, rm);
        }
        prevMid = mid;
        if (t >= RopenAnimations.RAKE_LENGTH_TICKS) { if (rakeNote == null) rakeNote = "갈퀴 빗나감"; toCircle(RopenConfig.PATTERN_GAP.get()); }
    }
    /** 공통 L 경직 (비행 몹): 하던 급강하 · 갈퀴는 취소 — 급강하 쿨다운은 쓰지 않은 것으로 돌려줌, 낚아채기 쿨다운은 그대로 (잡지 않았으므로 안 씀) */
    @Override public void onAiStun() {
        if (mode == DIVE || mode == RAKE) { cdDive = 0; rakeNote = "경직으로 급강하 취소"; toCircle(10); }
    }
    /** 테스트 1차 C: 낚아채기 진단 — debug_ai 머리 위에 마지막 갈퀴 결과 · 낚아채기 쿨 */
    private String rakeNote;
    private static boolean grabbable(LivingEntity e) {
        boolean free = !(e instanceof Player p) || (!p.isCreative() && !p.isSpectator());
        return free && e.getBbWidth() <= 1.0F && e.getBbHeight() <= 2.1F && !e.isPassenger();
    }

    // ---------------------------------------------------------------- ② 낚아채기
    private void grab(LivingEntity e) {
        held = e; mode = CARRY; t = 0; cdGrab = RopenConfig.GRAB_COOLDOWN.get();
        this.level().broadcastEntityEvent(this, EV_CARRY);
        this.playSound(SoundEvents.PHANTOM_BITE, 2.0F, 0.45F);
        this.playSound(SoundEvents.PHANTOM_FLAP, 2.0F, 0.5F);
    }
    private void tickCarry(ServerLevel sl) {
        LivingEntity e = held;
        int len = RopenConfig.GRAB_TICKS.get();
        if (e == null || !e.isAlive() || e.isRemoved() || e.distanceTo(this) > 6) { release(false); return; }
        double rise = RopenConfig.GRAB_RISE.get() / len;
        Vec3 fwd = horiz(this.getLookAngle());
        this.setDeltaMovement(fwd.x * 0.15, rise, fwd.z * 0.15);
        faceVelocity();
        Vec3 hold = hitPoint(0.73, -1.6, 0).subtract(0, e.getBbHeight() * 0.5, 0);           // 잡힌 대상 = 몸 중심 앞 0.73 · 아래 1.6
        Vec3 pull = hold.subtract(e.position());
        e.setDeltaMovement(pull.scale(0.6).add(this.getDeltaMovement()));
        e.hurtMarked = true;
        e.fallDistance = 0;
        if (t % 20 == RopenAnimations.GRAB_CARRY_BITE_TICK) {                                          // 1초마다 물어뜯음
            e.hurt(this.damageSources().mobAttack(this), RopenConfig.GRAB_BITE.get().floatValue());
            blood(e.position().add(0, e.getBbHeight() * 0.7, 0), 8);
            this.playSound(SoundEvents.PHANTOM_BITE, 1.2F, 0.6F);
        }
        if (t >= len) release(true);
    }
    /** 놓기. throwIt = 일행 쪽으로 던짐 */
    private void release(boolean throwIt) {
        LivingEntity e = held; held = null;
        if (e != null && e.isAlive()) {
            Vec3 v = e.getDeltaMovement().multiply(0.3, 0, 0.3);
            if (throwIt && this.level() instanceof ServerLevel sl) {
                Player mate = null; double best = 24 * 24;
                for (Player p : sl.players()) {
                    if (p == e || !InfectedHumanEntity.isPrey(p)) continue;
                    double d = p.distanceToSqr(e.getX(), p.getY(), e.getZ());
                    if (d < best) { best = d; mate = p; }
                }
                if (mate != null) { Vec3 h = horiz(mate.position().subtract(e.position())); v = h.scale(Math.min(1.2, Math.sqrt(best) * 0.06 + 0.3)); }
            }
            e.setDeltaMovement(v); e.hurtMarked = true;
            this.playSound(SoundEvents.PHANTOM_FLAP, 1.6F, 0.5F);
            // 놓은 직후 바로 아래에 있으면 꼬리 독침
            double hd = hdist(e), dy = center().y - (e.getY() + e.getBbHeight());
            if (cdSting <= 0 && hd <= 1.5 && dy >= 0.5 && dy <= 2.0) { atk = e; mode = STING; t = 0; approaching = true; approachT = 0; hitOnce.clear(); cdSting = RopenConfig.STING_COOLDOWN.get(); last = STING; return; }
        }
        toCircle(RopenConfig.PATTERN_GAP.get());
    }

    // ---------------------------------------------------------------- ③ 포자 폭격
    private static final double BOMB_SPEED = 0.26;
    private void tickBomb(ServerLevel sl, LivingEntity tg) {
        if (tg == null) { toCircle(20); return; }
        double H = 13;
        if (approaching) {                                                                  // 출발점: 두 번째 덩어리가 대상 바로 위에서 떨어지게
            Vec3 aimC = tg.position().add(tg.getDeltaMovement().multiply(26, 0, 26));
            Vec3 start = aimC.subtract(dir.scale(RopenAnimations.BOMB_DROP_2_TICK * BOMB_SPEED)).add(0, H, 0);
            steer(start, RopenConfig.SPEED.get() * 1.3, 0.12);
            faceVelocity();
            if (center().distanceTo(start) < 2.0 || ++approachT > 160) {
                approaching = false; t = 0;
                lockFace((float) (Mth.atan2(dir.z, dir.x) * Mth.RAD_TO_DEG) - 90.0F);
                this.level().broadcastEntityEvent(this, EV_BOMB);
            }
            return;
        }
        double wantY = tg.getY() + Mth.clamp(this.getY() - tg.getY(), 10, 16);                    // 대상 위 10~16칸을 일직선으로 가로지름
        this.setDeltaMovement(dir.x * BOMB_SPEED, Mth.clamp((wantY - this.getY()) * 0.1, -0.15, 0.15), dir.z * BOMB_SPEED);
        lockFace((float) (Mth.atan2(dir.z, dir.x) * Mth.RAD_TO_DEG) - 90.0F);
        int[] drops = {RopenAnimations.BOMB_DROP_1_TICK, RopenAnimations.BOMB_DROP_2_TICK, RopenAnimations.BOMB_DROP_3_TICK};
        for (int i = 0; i < 3; i++) if (t == drops[i] && (sacMask() & (1 << i)) != 0) dropSpore(sl, tg);   // 터진 주머니 틱은 건너뜀
        if (t >= RopenAnimations.BOMB_LENGTH_TICKS) toCircle(RopenConfig.PATTERN_GAP.get());
    }
    private void dropSpore(ServerLevel sl, LivingEntity tg) {
        Vec3 from = hitPoint(0, -0.4, 0);
        // 떨어지는 시간 계산 (투사체 중력 0.03 · 공기 저항 0.99) → 대상 예상 위치 위에서 투하
        double y = from.y, vy = 0; int T = 0;
        while (y > tg.getY() + 0.5 && T < 120) { vy = (vy - 0.03) * 0.99; y += vy; T++; }
        Vec3 pred = tg.position().add(tg.getDeltaMovement().multiply(Math.min(T, 30), 0, Math.min(T, 30)));
        double k = (1 - Math.pow(0.99, T)) / 0.01;
        RopenSporeProjectile p = new RopenSporeProjectile(this.level(), this);
        p.setPos(from.x, from.y, from.z);
        p.setDeltaMovement((pred.x - from.x) / k, 0, (pred.z - from.z) / k);
        sl.addFreshEntity(p);
        this.playSound(SoundEvents.SLIME_SQUISH, 1.6F, 0.5F);
        sl.sendParticles(SPORE, from.x, from.y, from.z, 10, 0.2, 0.1, 0.2, 0);
    }

    // ---------------------------------------------------------------- ④ 날개 돌풍
    private void tickGust(ServerLevel sl, LivingEntity tg) {
        if (tg == null) { toCircle(20); return; }
        if (approaching) {                                                                  // 대상 앞 8칸 공중으로
            Vec3 side = horiz(center().subtract(tg.position()));
            Vec3 spot = tg.position().add(side.scale(7.5)).add(0, tg.getEyeHeight() + 1.5, 0);
            steer(spot, RopenConfig.SPEED.get() * 1.2, 0.12);
            face(yawTo(tg), 15);
            double hd = hdist(tg), dy = center().y - tg.getEyeY();
            boolean ok = hd >= 4 && hd <= 9 && Math.abs(dy) <= 4;
            if ((ok && center().distanceTo(spot) < 2.0) || (ok && approachT > 60)) {
                approaching = false; t = 0;
                this.level().broadcastEntityEvent(this, EV_GUST);
                this.playSound(SoundEvents.PHANTOM_FLAP, 2.0F, 0.4F);
            } else if (++approachT > 140) toCircle(20);
            return;
        }
        this.setDeltaMovement(this.getDeltaMovement().scale(0.6));
        if (t < RopenAnimations.GUST_HIT_TICK - 3) face(yawTo(tg), 20);                         // 9틱에 방향 고정
        if (t == RopenAnimations.GUST_HIT_TICK) gustHit(sl, tg);
        if (t >= RopenAnimations.GUST_LENGTH_TICKS) toCircle(RopenConfig.PATTERN_GAP.get());
    }
    private void gustHit(ServerLevel sl, LivingEntity tg) {
        Vec3 head = hitPoint(1.31, 0.17, 0);
        double R = RopenConfig.GUST_RANGE.get(), ang = Math.toRadians(RopenConfig.GUST_ANGLE.get()), vang = Math.toRadians(40);
        float yr = this.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 fwd = new Vec3(-Mth.sin(yr), 0, Mth.cos(yr));
        this.playSound(SoundEvents.ENDER_DRAGON_FLAP, 2.5F, 0.7F);
        for (int i = 0; i < 24; i++) {                                                          // 바람 입자
            double a = (this.random.nextDouble() * 2 - 1) * ang, s = 1 + this.random.nextDouble() * R;
            Vec3 d = new Vec3(fwd.x * Math.cos(a) - fwd.z * Math.sin(a), 0, fwd.x * Math.sin(a) + fwd.z * Math.cos(a));
            Vec3 p = head.add(d.scale(s)).add(0, -1 + this.random.nextDouble() * 2, 0);
            sl.sendParticles(ParticleTypes.CLOUD, p.x, p.y, p.z, 1, d.x * 0.6, 0, d.z * 0.6, 0.3);
        }
        for (Entity e : sl.getEntities(this, new AABB(head, head).inflate(R + 1), x -> x.isAlive())) {
            Vec3 to = e.getBoundingBox().getCenter().subtract(head);
            double dist = to.length();
            if (dist > R + e.getBbWidth() * 0.5) continue;
            Vec3 h = new Vec3(to.x, 0, to.z);
            double hl = h.length();
            if (hl > 0.3 && Math.acos(Mth.clamp(h.normalize().dot(fwd), -1, 1)) > ang) continue;      // 좌우 ±35°
            if (Math.abs(Math.atan2(to.y, Math.max(0.3, hl))) > vang) continue;                         // 위아래 ±40°
            if (e instanceof Projectile pr) { pr.setDeltaMovement(pr.getDeltaMovement().scale(-0.6).add(fwd.scale(0.5))); pr.hurtMarked = true; continue; }   // 날아오는 화살 튕김
            if (!(e instanceof LivingEntity le) || !InfectedHumanEntity.isPrey(le) || !hitOnce.add(le.getId())) continue;
            le.hurt(this.damageSources().mobAttack(this), RopenConfig.GUST_DAMAGE.get().floatValue());
            double kb = RopenConfig.GUST_KNOCK.get();
            le.setDeltaMovement(le.getDeltaMovement().add(fwd.scale(kb * 0.8)).add(0, 0.35 + kb * 0.1, 0));
            le.hurtMarked = true;
        }
        if (RopenConfig.GUST_TORCHES.get() && net.neoforged.neoforge.event.EventHooks.canEntityGrief(sl, this)) {   // 횃불·촛불 꺼짐
            BlockPos c = BlockPos.containing(head);
            int r = (int) Math.ceil(R);
            for (BlockPos p : BlockPos.betweenClosed(c.offset(-r, -4, -r), c.offset(r, 2, r))) {
                Vec3 to = Vec3.atCenterOf(p).subtract(head);
                Vec3 h = new Vec3(to.x, 0, to.z);
                if (to.length() > R || (h.length() > 0.5 && Math.acos(Mth.clamp(h.normalize().dot(fwd), -1, 1)) > ang)) continue;
                BlockState st = sl.getBlockState(p);
                if (st.getBlock() instanceof BaseTorchBlock) sl.destroyBlock(p, true, this);
                else if (st.getBlock() instanceof AbstractCandleBlock && st.hasProperty(AbstractCandleBlock.LIT) && st.getValue(AbstractCandleBlock.LIT))
                    AbstractCandleBlock.extinguish(null, st, sl, p);
            }
        }
        debugBox(sl, head.add(fwd.scale(R * 0.5)), R * 0.5);
    }

    // ---------------------------------------------------------------- ⑤ 꼬리 독침
    private void tickSting(ServerLevel sl, LivingEntity tg) {
        LivingEntity e = atk != null && atk.isAlive() ? atk : tg;
        if (e == null || hiddenUnderRoof(e)) { toCircle(20); return; }
        double hd = hdist(e), dy = center().y - (e.getY() + e.getBbHeight());
        if (approaching) {                                                                  // 대상 바로 위에 멈춰 섬
            Vec3 spot = e.position().add(0, e.getBbHeight() + 1.2 - CENTER, 0);
            steer(spot.add(0, CENTER, 0), RopenConfig.SPEED.get() * 1.1, 0.15);
            face(yawTo(e), 15);
            if (hd <= 1.5 && dy >= 0.5 && dy <= 2.0) {
                approaching = false; t = 0;
                this.level().broadcastEntityEvent(this, EV_STING);
                this.playSound(SoundEvents.PHANTOM_AMBIENT, 1.6F, 0.5F);
            } else if (++approachT > 90) toCircle(20);                                      // 조건이 안 맞으면 쓰지 않음 (헛찌르기 금지)
            return;
        }
        Vec3 spot = e.position().add(0, e.getBbHeight() + 1.2, 0);
        if (t < RopenAnimations.STING_HIT_TICK - 3) { steer(spot, 0.25, 0.2); face(yawTo(e), 20); }     // 7틱에 방향 고정
        else this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
        if (t == RopenAnimations.STING_HIT_TICK || (t == RopenAnimations.STING_HIT_TICK + 1 && hitOnce.isEmpty())) {
            double R = RopenConfig.STING_RADIUS.get();
            Vec3 p = hitPoint(0.3, -0.6, 0);
            for (LivingEntity v : foes(sl, p, R + 1)) {
                AABB b = new AABB(p.x - R, p.y - 2.0, p.z - R, p.x + R, p.y + 0.6, p.z + R);  // 아래로 길게 (대상이 0.5~2칸 아래)
                if (!b.intersects(v.getBoundingBox()) || !hitOnce.add(v.getId())) continue;
                if (v.hurt(this.damageSources().mobAttack(this), RopenConfig.STING_DAMAGE.get().floatValue())) {
                    int pt = RopenConfig.STING_POISON.get();
                    if (pt > 0) v.addEffect(new MobEffectInstance(MobEffects.POISON, pt, 1));
                    if (this.random.nextDouble() < RopenConfig.STING_INFECT.get()) MyceliumEffect.stack(v);
                    blood(v.position().add(0, v.getBbHeight() * 0.8, 0), 10);
                }
            }
            if (t == RopenAnimations.STING_HIT_TICK) this.playSound(SoundEvents.BEE_STING, 1.6F, 0.5F);
            debugBox(sl, p, R);
        }
        if (t >= RopenAnimations.STING_LENGTH_TICKS) { this.setDeltaMovement(this.getDeltaMovement().add(0, 0.4, 0)); toCircle(RopenConfig.PATTERN_GAP.get()); }
    }

    // ---------------------------------------------------------------- 판정 도구
    /** 몸 중심 기준 (앞 f, 위 u, 오른쪽 r) 칸 → 월드. 몸 방향은 yBodyRot */
    public Vec3 hitPoint(double f, double u, double r) {
        float yr = this.yBodyRot * Mth.DEG_TO_RAD;
        double fx = -Mth.sin(yr), fz = Mth.cos(yr);
        return new Vec3(this.getX() + fx * f - fz * r, this.getY() + CENTER + u, this.getZ() + fz * f + fx * r);
    }
    /** 날아다니는 몹: 판정 상자를 아래로 길게 (아래 1.8 ~ 위 0.8) — 대상은 보통 아래에 있음 */
    private static AABB box(Vec3 p, double r) { return new AABB(p.x - r, p.y - 1.8, p.z - r, p.x + r, p.y + 0.8, p.z + r); }
    private List<LivingEntity> foes(ServerLevel sl, Vec3 c, double R) {
        return sl.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(R + 2), e -> e != this && e.isAlive() && InfectedHumanEntity.isPrey(e));
    }
    private void debugBox(ServerLevel sl, Vec3 p, double r) {
        if (!RopenConfig.DEBUG_HITBOX.get()) return;
        for (double y = -1.8; y <= 0.81; y += 0.52)
            for (int i = 0; i < 16; i++) { double a = i * Math.PI / 8; sl.sendParticles(DEBUG, p.x + Math.cos(a) * r, p.y + y, p.z + Math.sin(a) * r, 1, 0, 0, 0, 0); }
    }
    private void blood(Vec3 at, int n) { if (this.level() instanceof ServerLevel sl) sl.sendParticles(BLOOD, at.x, at.y, at.z, n, 0.25, 0.25, 0.25, 0); }

    // ================================================================ 맞음 · 포자 주머니
    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (this.level().isClientSide) return super.hurt(src, amount);
        int sac = sacHit(src);
        if (sac >= 0) {                                                                     // 주머니가 대신 맞음
            sacHp[sac] -= amount;
            blood(sacPos(sac), 6);
            this.playSound(SoundEvents.SLIME_HURT, 1.2F, 0.6F);
            if (sacHp[sac] <= 0) burstSac(sac, src);
            if (held != null && amount >= RopenConfig.GRAB_BREAK.get()) release(false);
            return true;
        }
        boolean ok = super.hurt(src, amount);
        if (ok && this.isAlive()) {
            this.level().broadcastEntityEvent(this, EV_HURT);
            if (held != null && amount >= RopenConfig.GRAB_BREAK.get()) release(false);      // 잡힌 동안 세게 맞으면 놓침
            if (mode == CIRCLE && src.getEntity() instanceof LivingEntity le && InfectedHumanEntity.isPrey(le)) this.setTarget(le);
        }
        return ok;
    }
    private Vec3 sacPos(int i) { return hitPoint(SAC_AT[i][0], SAC_AT[i][1], SAC_AT[i][2]); }
    /** 맞은 자리: 투사체(총알·화살)는 그 위치, 근접은 공격자 시선 → 살아 있는 주머니 판정 상자(0.5칸)에 닿았나 */
    private int sacHit(DamageSource src) {
        int mask = sacMask();
        if ((mask & 7) == 0) return -1;
        Entity direct = src.getDirectEntity();
        Vec3 a = null, b = null;
        if (direct instanceof Projectile || (direct != null && direct != src.getEntity())) {
            Vec3 v = direct.getDeltaMovement();
            b = direct.position().add(v.scale(0.5)); a = direct.position().subtract(v.scale(1.0));
        } else if (src.getEntity() instanceof LivingEntity at) { a = at.getEyePosition(); b = a.add(at.getViewVector(1.0F).scale(6)); }
        if (a == null) return -1;
        int best = -1; double bd = Double.MAX_VALUE;
        for (int i = 0; i < 3; i++) {
            if ((mask & (1 << i)) == 0) continue;
            Vec3 c = sacPos(i);
            var hit = new AABB(c, c).inflate(0.3).clip(a, b);
            if (hit.isPresent() && hit.get().distanceTo(a) < bd) { bd = hit.get().distanceTo(a); best = i; }
        }
        return best;
    }
    private void burstSac(int i, DamageSource src) {
        this.entityData.set(SACS, (byte) (sacMask() & ~(1 << i)));
        Vec3 c = sacPos(i);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.CRIMSON_SPORE, c.x, c.y, c.z, 60, 0.6, 0.3, 0.6, 0.05);
            sl.sendParticles(BLOOD, c.x, c.y, c.z, 20, 0.4, 0.3, 0.4, 0);
            RopenClouds.add(sl, c.subtract(0, 0.5, 0), RopenConfig.CLOUD_RADIUS.get(), RopenConfig.CLOUD_TICKS.get());
        }
        this.playSound(SoundEvents.SLIME_DEATH, 2.0F, 0.5F);
        this.invulnerableTime = 0;
        super.hurt(this.damageSources().generic(), RopenConfig.SAC_BURST.get().floatValue());
        this.level().broadcastEntityEvent(this, EV_HURT);
    }

    // ================================================================ 사망 · 저장
    @Override
    protected void tickDeath() {
        ++this.deathTime;
        if (held != null) release(false);
        if (this.deathTime >= RopenAnimations.DEATH_LENGTH_TICKS && !this.level().isClientSide() && !this.isRemoved()) {
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.remove(RemovalReason.KILLED);
        }
    }
    @Override public void remove(RemovalReason r) { if (held != null) release(false); super.remove(r); }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("Sacs", (byte) sacMask());
        for (int i = 0; i < 3; i++) tag.putFloat("SacHp" + i, sacHp[i]);
    }
    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Sacs")) this.entityData.set(SACS, tag.getByte("Sacs"));
        for (int i = 0; i < 3; i++) if (tag.contains("SacHp" + i)) sacHp[i] = tag.getFloat("SacHp" + i);
    }

    @Override protected net.minecraft.sounds.SoundEvent getAmbientSound() { return SoundEvents.PHANTOM_AMBIENT; }
    @Override protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource s) { return SoundEvents.PHANTOM_HURT; }
    @Override protected net.minecraft.sounds.SoundEvent getDeathSound() { return SoundEvents.PHANTOM_DEATH; }
    @Override public float getVoicePitch() { return 0.4F + this.random.nextFloat() * 0.1F; }
    @Override protected float getSoundVolume() { return 2.0F; }
    @Override public boolean isAlliedTo(Entity other) { return InfectedHumanEntity.isInfected(other) || super.isAlliedTo(other); }
    @Override public boolean canAttack(LivingEntity t) { return !InfectedHumanEntity.isInfected(t) && super.canAttack(t); }

    /** 자연 스폰: 밤하늘 (잠식 단계는 PhaseGate) */
    public static boolean spawnRule(EntityType<RopenEntity> type, net.minecraft.world.level.ServerLevelAccessor l, MobSpawnType reason, BlockPos p, net.minecraft.util.RandomSource r) {
        return l.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL && l.canSeeSky(p) && Monster.isDarkEnoughToSpawn(l, p, r);
    }
    /** 감염 팬텀 → 로펜 진화 (체력 비율 유지) */
    public static void evolveFrom(Mob phantom) {
        if (!(phantom.level() instanceof ServerLevel sl) || phantom.isRemoved()) return;
        RopenEntity r = com.example.encroach.entity.ModEntities.ROPEN.get().create(sl);
        if (r == null) return;
        float ratio = phantom.getHealth() / Math.max(1, phantom.getMaxHealth());
        r.moveTo(phantom.getX(), phantom.getY(), phantom.getZ(), phantom.getYRot(), 0);
        r.setHealth(Math.max(1, r.getMaxHealth() * ratio));
        if (phantom.isPersistenceRequired()) r.setPersistenceRequired();
        if (phantom.getTarget() != null) r.setTarget(phantom.getTarget());
        sl.addFreshEntity(r);
        r.startEvolve();
        sl.sendParticles(ParticleTypes.CRIMSON_SPORE, phantom.getX(), phantom.getY() + 0.4, phantom.getZ(), 40, 0.8, 0.3, 0.8, 0.02);
        phantom.discard();
    }
    static int phase(ServerLevel sl) { return EncroachData.get(sl.getServer()).phase(); }
}
