package com.example.encroach.entity.infected.land;

import com.example.encroach.NachzehrerConfig;
import com.example.encroach.client.animation.NachzehrerAnimations;
import com.example.encroach.client.model.NachzehrerModel;
import com.example.encroach.core.EncroachData;
import com.example.encroach.core.PhaseGate;
import com.example.encroach.effect.MyceliumEffect;
import com.example.encroach.entity.ModEntities;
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
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/**
 * 나흐체러 (nachzehrer) — 죽은 광부의 시체 속에 든 기생체. 지상(동굴·지하) · 중급, 잠식 3단계부터.
 *  - 감염체 탐지(측정기 레이더·개수)에 절대 잡히지 않음: 태그 encroach:detector_immune → core.DetectorUtil. 투명 처리 없음(눈으로는 보임)
 *  - 시체 흉내(기본): 엎어진 광부 시체. 히트박스 1.4×0.5, 움직이지 않고 무음, 초당 1 회복
 *  - 깨어남: 플레이어 4칸 안 / 맞음 / 플레이어가 6초 바라봄 → 다리 4개가 등을 찢고 솟음(20틱, 판정 없음) → 1.6×1.5 로 바꾼 뒤 곧바로 A
 *  - 추격: 거미처럼 벽을 탐. 밝기 8 이상인 곳으로는 쫓지 않고 가장자리에서 기다림
 *  - 숨기: 24칸 넘게 멀어지거나 20초 동안 못 때리면 가장 가까운 빛 0 자리로 가서 다시 시체 흉내
 *  - 공격(타격 틱에만 판정, 대상당 한 타에 한 번): A 솟구쳐 찌르기 · B 다리 찌르기 2연타 · C 등 아가리 물기
 *  - 맞은 곳: 시체 70% · 다리 100% · 등의 눈(아가리가 열렸을 때만) 200%
 *  모든 수치: config/encroach-nachzehrer.toml
 */
public class NachzehrerEntity extends Monster implements NachzehrerModel.Animated {
    private static final EntityDataAccessor<Boolean> FEIGN = SynchedEntityData.defineId(NachzehrerEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> CLIMBING = SynchedEntityData.defineId(NachzehrerEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataDimensions FEIGN_DIM = new EntityDataDimensions(1.4F, 0.5F);

    // 엔티티 이벤트 (서버 → 클라이언트 애니메이션 시작)
    private static final byte EV_WAKE = 81, EV_A = 82, EV_B = 83, EV_C = 84, EV_HURT = 85, EV_STOP = 86;
    private static final int K_NONE = 0, K_A = 1, K_B = 2, K_C = 3;

    private static final DustParticleOptions WARN = new DustParticleOptions(new Vector3f(0.85F, 0.05F, 0.05F), 1.1F);
    private static final DustParticleOptions DEBUG = new DustParticleOptions(new Vector3f(1.0F, 0.9F, 0.1F), 0.7F);
    private static final DustParticleOptions BLOOD = new DustParticleOptions(new Vector3f(0.45F, 0.02F, 0.05F), 1.3F);

    // 클라이언트 애니메이션 상태
    public final AnimationState idle = new AnimationState(), wake = new AnimationState(), atkA = new AnimationState(),
            atkB = new AnimationState(), atkC = new AnimationState(), hurt = new AnimationState(), death = new AnimationState();
    private final int[] startTick = new int[5];   // wake, A, B, C, hurt

    // 서버
    private int wakeT = -1, stareT, atk = K_NONE, atkT, cdA, cdB, cdC, gap, noHitT, lostT, hideT;
    private float lockYaw;
    private LivingEntity atkTarget, waker;
    private final Set<Integer> hitThisSwing = new HashSet<>();
    private boolean hiding;
    private BlockPos hideAt;

    public NachzehrerEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 12;
        set(Attributes.MAX_HEALTH, NachzehrerConfig.HEALTH.get());
        this.setHealth(this.getMaxHealth());
        set(Attributes.ATTACK_DAMAGE, NachzehrerConfig.ATTACK.get());
        set(Attributes.ARMOR, NachzehrerConfig.ARMOR.get());
        set(Attributes.MOVEMENT_SPEED, NachzehrerConfig.SPEED_WALK.get());
        if (com.example.encroach.AiConfig.ENABLED.get()) set(Attributes.FOLLOW_RANGE, com.example.encroach.AiConfig.NZ_SIGHT.get());   // 깨어난 뒤 시야 20
    }
    private void set(net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a, double v) {
        var i = this.getAttribute(a); if (i != null) i.setBaseValue(v);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 34.0).add(Attributes.MOVEMENT_SPEED, 0.26)
                .add(Attributes.ATTACK_DAMAGE, 6.0).add(Attributes.ARMOR, 2.0).add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3).add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(FEIGN, true);
        b.define(CLIMBING, false);
    }

    @Override protected PathNavigation createNavigation(Level level) {
        return new WallClimberNavigation(this, level) {
            private BlockPos goal;
            @Override public net.minecraft.world.level.pathfinder.Path createPath(Entity e, int acc) { goal = e.blockPosition(); return super.createPath(e, acc); }
            @Override public net.minecraft.world.level.pathfinder.Path createPath(BlockPos p, int acc) { goal = p; return super.createPath(p, acc); }
            /** 테스트 1차 A-3 원인: 거미식 길찾기는 경로(빛 앞에서 끊긴 부분 경로)가 끝나면 목표로 '곧장' 걸어감 → 빛 속으로 들어감.
             *  곧장 가는 줄에 빛 기준 이상 칸(블록빛 · 손빛)이 있으면 곧장 가지 않고 멈춤 */
            @Override public void tick() {
                if (this.isDone() && goal != null && NachzehrerEntity.this.avoidLight() && !NachzehrerEntity.this.darkLine(NachzehrerEntity.this.position(), Vec3.atBottomCenterOf(goal))) {
                    goal = null; return;
                }
                super.tick();
            }
            @Override protected net.minecraft.world.level.pathfinder.PathFinder createPathFinder(int max) {
                this.nodeEvaluator = new DarkNodes();
                this.nodeEvaluator.setCanPassDoors(true);
                return new net.minecraft.world.level.pathfinder.PathFinder(this.nodeEvaluator, max);
            }
        };
    }
    /** 3단계 빛 규칙: 빛 기준 이상 블록으로는 경로를 만들지 않음 (노드 비용 무한 = 막힘). 손빛은 움직이므로 여기선 세지 않고 몹 틱에서 따로 봄 */
    static class DarkNodes extends net.minecraft.world.level.pathfinder.WalkNodeEvaluator {
        @Override
        public net.minecraft.world.level.pathfinder.PathType getPathTypeOfMob(net.minecraft.world.level.pathfinder.PathfindingContext ctx, int x, int y, int z, net.minecraft.world.entity.Mob mob) {
            net.minecraft.world.level.pathfinder.PathType t = super.getPathTypeOfMob(ctx, x, y, z, mob);
            if (mob instanceof NachzehrerEntity n && com.example.encroach.AiConfig.ENABLED.get() && com.example.encroach.AiConfig.NZ_PATH_LIGHT.get()
                    && t != net.minecraft.world.level.pathfinder.PathType.BLOCKED && n.light(new BlockPos(x, y, z)) >= n.lightLimit()) return net.minecraft.world.level.pathfinder.PathType.BLOCKED;
            return t;
        }
    }
    /** 빛 기준: 평소 lightLimit(8) · Q-022 레드 문 밤에는 12 */
    public int lightLimit() {
        return com.example.encroach.AiConfig.ENABLED.get() && com.example.encroach.core.RedMoon.active() ? com.example.encroach.AiConfig.NZ_LIGHT_RED.get() : NachzehrerConfig.LIGHT_LIMIT.get();
    }
    boolean avoidLight() { return com.example.encroach.AiConfig.ENABLED.get() && com.example.encroach.AiConfig.NZ_PATH_LIGHT.get(); }
    /** a → b 직선 위 모든 칸이 빛 기준 아래인가 (블록빛 · 하늘빛 큰 값 + 손빛) */
    boolean darkLine(Vec3 a, Vec3 b) {
        int lim = lightLimit(); double len = a.distanceTo(b);
        for (double s = 0; s <= len; s += 0.5) {
            Vec3 p = a.add(b.subtract(a).scale(s / Math.max(0.01, len)));
            if (effLight(BlockPos.containing(p.x, p.y + 0.2, p.z)) >= lim) return false;
        }
        return true;
    }
    /** 블록 빛 + 손빛 (Q-023) */
    private int effLight(BlockPos p) { return Math.max(light(p), com.example.encroach.ai.HandLight.at(this.level(), Vec3.atCenterOf(p))); }

    // ---------------------------------------------------------------- Q-023 손빛 반응: 비명 → 뒷걸음 → 기어 달아남 → 대상 둘레 8~12칸 어둠에 매복 → 빛이 꺼지면 20틱 뒤 다시 추격
    private int recoilT = -1, ambushT, offT, moveT;
    private BlockPos ambushAt;
    private LivingEntity lightFrom;
    public boolean ambushing() { return recoilT >= 0; }
    private void startRecoil(LivingEntity from) {
        recoilT = 0; ambushT = 0; offT = 0; moveT = 0; ambushAt = null; lightFrom = from;
        atk = K_NONE; atkTarget = null;
        this.getNavigation().stop();
        this.playSound(ModSounds.GLUTTON_RAGE.get(), 1.8F, 1.6F);                            // 비명
        this.playSound(SoundEvents.SPIDER_HURT, 1.4F, 0.5F);
        this.level().broadcastEntityEvent(this, EV_HURT);
    }
    private void tickAmbush(ServerLevel sl) {
        LivingEntity t = this.getTarget();
        if (t == null || !t.isAlive()) { recoilT = -1; ambushAt = null; return; }
        recoilT++;
        int back = com.example.encroach.AiConfig.NZ_RECOIL.get(), flee = back + com.example.encroach.AiConfig.NZ_FLEE.get();
        LivingEntity src = lightFrom != null && lightFrom.isAlive() ? lightFrom : t;
        Vec3 away = this.position().subtract(src.position()).multiply(1, 0, 1);
        away = away.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : away.normalize();
        if (recoilT <= back) {                                                              // 뒷걸음 (빛 쪽을 본 채)
            this.getNavigation().stop();
            this.getLookControl().setLookAt(src, 30, 30);
            Vec3 v = this.getDeltaMovement();
            this.setDeltaMovement(away.x * 0.12, v.y, away.z * 0.12);
            return;
        }
        if (recoilT <= flee) {                                                              // 등을 돌려 기어 달아남
            if (recoilT == back + 1) { Vec3 g = this.position().add(away.scale(8)); this.getNavigation().moveTo(g.x, g.y, g.z, 1.4); }
            return;
        }
        boolean lit = com.example.encroach.ai.HandLight.emits(t) && this.lightLimit() <= com.example.encroach.AiConfig.NZ_HAND_LEVEL.get();
        if (!lit) {                                                                         // 빛이 꺼짐 → 20틱 뒤 다시 다가옴
            if (++offT >= com.example.encroach.AiConfig.NZ_LIGHT_OFF.get()) { recoilT = -1; ambushAt = null; noHitT = 0; return; }
        } else offT = 0;
        if (lit && ++ambushT >= com.example.encroach.AiConfig.NZ_AMBUSH_GIVEUP.get()) { recoilT = -1; ambushAt = null; beginHide(); return; }   // 10초 넘게 비춤 → 숨기
        if (ambushAt == null || (lit && ++moveT >= com.example.encroach.AiConfig.NZ_AMBUSH_MOVE.get())) { moveT = 0; ambushAt = ambushSpot(t); }
        if (ambushAt != null && this.blockPosition().distSqr(ambushAt) > 2.0) {
            if (this.tickCount % 10 == 0) this.getNavigation().moveTo(ambushAt.getX() + 0.5, ambushAt.getY(), ambushAt.getZ() + 0.5, 1.0);
        } else {                                                                            // 매복: 엎드려 대상 쪽을 계속 봄
            this.getNavigation().stop();
            this.setDeltaMovement(this.getDeltaMovement().multiply(0, 1, 0));
        }
        this.getLookControl().setLookAt(t, 20, 20);
    }
    /** 대상 둘레 8~12칸, 빛 3 이하이고 손빛이 닿지 않는 자리 */
    private BlockPos ambushSpot(LivingEntity t) {
        double lo = com.example.encroach.AiConfig.NZ_AMBUSH_MIN.get(), hi = Math.max(lo, com.example.encroach.AiConfig.NZ_AMBUSH_MAX.get());
        int dark = com.example.encroach.AiConfig.NZ_AMBUSH_DARK.get();
        BlockPos best = null; double bd = Double.MAX_VALUE;
        for (int i = 0; i < 40; i++) {
            double a = this.random.nextDouble() * Math.PI * 2, r = lo + this.random.nextDouble() * (hi - lo);
            BlockPos p = BlockPos.containing(t.getX() + Math.cos(a) * r, t.getY() + this.random.nextInt(5) - 2, t.getZ() + Math.sin(a) * r);
            for (int k = 0; k < 4 && this.level().getBlockState(p.below()).isAir(); k++) p = p.below();
            if (!this.level().getBlockState(p).getCollisionShape(this.level(), p).isEmpty()) continue;
            if (effLight(p) > dark) continue;
            double d = p.distSqr(this.blockPosition());
            if (d < bd) { bd = d; best = p.immutable(); }
        }
        return best;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new HideGoal(this));
        this.goalSelector.addGoal(2, new ChaseGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
                e -> !isFeigning() && InfectedHumanEntity.isPrey(e)));
    }

    // ================================================================ Animated (모델)
    @Override public boolean isFeigning() { return this.entityData.get(FEIGN); }
    @Override public AnimationState idleState() { return idle; }
    @Override public AnimationState wakeState() { return wake; }
    @Override public AnimationState attackAState() { return atkA; }
    @Override public AnimationState attackBState() { return atkB; }
    @Override public AnimationState attackCState() { return atkC; }
    @Override public AnimationState hurtState() { return hurt; }
    @Override public AnimationState deathState() { return death; }

    // ================================================================ 크기 · 벽 타기
    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        return isFeigning() ? EntityDimensions.scalable(FEIGN_DIM.w, FEIGN_DIM.h) : super.getDefaultDimensions(pose);
    }
    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (FEIGN.equals(key)) {
            this.refreshDimensions();
            if (this.level().isClientSide && isFeigning()) stopActions();
        }
    }
    @Override public boolean onClimbable() { return !isFeigning() && this.entityData.get(CLIMBING); }
    @Override public boolean isPushable() { return !isFeigning() && super.isPushable(); }

    // ================================================================ 틱
    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) { clientTick(); return; }
        this.entityData.set(CLIMBING, !isFeigning() && wakeT < 0 && atk == K_NONE && this.horizontalCollision);
        if (onClimbable() && this.horizontalCollision) {                                   // 벽 타기 속도 (설정)
            Vec3 v = this.getDeltaMovement();
            this.setDeltaMovement(v.x, Math.max(v.y, NachzehrerConfig.SPEED_CLIMB.get()), v.z);
        }
    }

    private void clientTick() {
        if (this.isDeadOrDying()) { death.startIfStopped(this.tickCount); return; }
        if (isFeigning()) { idle.stop(); return; }
        idle.startIfStopped(this.tickCount);
        stopAfter(wake, 0, NachzehrerAnimations.WAKE_LENGTH_TICKS);
        stopAfter(atkA, 1, NachzehrerAnimations.ATTACK_A_LENGTH_TICKS);
        stopAfter(atkB, 2, NachzehrerAnimations.ATTACK_B_LENGTH_TICKS);
        stopAfter(atkC, 3, NachzehrerAnimations.ATTACK_C_LENGTH_TICKS);
        stopAfter(hurt, 4, NachzehrerAnimations.HURT_LENGTH_TICKS);
    }
    private void stopAfter(AnimationState s, int i, int len) { if (s.isStarted() && this.tickCount - startTick[i] >= len) s.stop(); }
    private void play(AnimationState s, int i) { startTick[i] = this.tickCount; s.start(this.tickCount); }
    private void stopActions() { wake.stop(); atkA.stop(); atkB.stop(); atkC.stop(); hurt.stop(); }

    @Override
    public void handleEntityEvent(byte id) {
        switch (id) {
            case EV_WAKE -> { stopActions(); play(wake, 0); }
            case EV_A -> { atkB.stop(); atkC.stop(); play(atkA, 1); }
            case EV_B -> { atkA.stop(); atkC.stop(); play(atkB, 2); }
            case EV_C -> { atkA.stop(); atkB.stop(); play(atkC, 3); }
            case EV_HURT -> play(hurt, 4);
            case EV_STOP -> stopActions();
            case 3 -> { stopActions(); death.start(this.tickCount); super.handleEntityEvent(id); }
            default -> super.handleEntityEvent(id);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(this.level() instanceof ServerLevel sl)) return;
        if (cdA > 0) cdA--; if (cdB > 0) cdB--; if (cdC > 0) cdC--; if (gap > 0) gap--;

        if (avoidLight() && this.tickCount % 4 == 0 && lightCheck(sl)) return;
        if (isFeigning()) { tickFeign(sl); return; }
        if (wakeT >= 0) {                                                                 // 깨어나는 중: 판정 없음, 움직이지 않음
            this.getNavigation().stop();
            this.setDeltaMovement(this.getDeltaMovement().multiply(0, 1, 0));
            if (wakeT % 5 == 0) blood(local(0, 1.0, 0), 6, 0.3);
            if (wakeT == 4) this.playSound(ModSounds.GLUTTON_RIP.get(), 1.3F, 0.7F);
            if (++wakeT >= NachzehrerAnimations.WAKE_LENGTH_TICKS) {
                wakeT = -1;
                LivingEntity t = waker != null && waker.isAlive() ? waker : this.getTarget();
                if (t == null) t = sl.getNearestPlayer(this, 16) instanceof Player p && InfectedHumanEntity.isPrey(p) ? p : null;
                waker = null;
                if (t != null) { this.setTarget(t); startAttack(K_A, t); }                // 깨어나는 순간 곧바로 A
            }
            return;
        }
        if (ambushing()) { tickAmbush(sl); return; }
        if (atk != K_NONE) { tickAttack(sl); return; }
        if (hiding) return;                                                                 // 숨으러 가는 중 (HideGoal)
        if (com.example.encroach.AiConfig.ENABLED.get() && this.getTarget() != null && this.tickCount % 4 == 0) {   // Q-023 손빛에 비춰짐 → 비명 지르며 물러남
            LivingEntity by = com.example.encroach.ai.HandLight.litBy(this);
            if (by != null && com.example.encroach.AiConfig.NZ_HAND_LEVEL.get() >= lightLimit() && light(this.blockPosition()) < lightLimit()) { startRecoil(by); return; }
        }

        LivingEntity t = this.getTarget();
        if (t == null || !t.isAlive()) {
            if (++lostT > 100 && !hiding) beginHide();                                     // 대상을 놓침 → 숨으러 감
            return;
        }
        lostT = 0;
        if (++noHitT > NachzehrerConfig.HIDE_NO_HIT.get() || this.distanceTo(t) > NachzehrerConfig.HIDE_DISTANCE.get()) { beginHide(); return; }
        if (gap <= 0 && this.hasLineOfSight(t) && (!avoidLight() || effLight(t.blockPosition()) < lightLimit())) {   // A-3: 빛 속 대상에게는 공격을 시작하지 않음
            double d = hdist(t);
            boolean under = Math.abs(t.getX() - this.getX()) < 0.8 && Math.abs(t.getZ() - this.getZ()) < 0.8;
            if (cdC <= 0 && (d <= NachzehrerConfig.C_START.get() || under)) startAttack(K_C, t);
            else if (cdA <= 0 && d <= NachzehrerConfig.A_START.get()) startAttack(K_A, t);
            else if (cdB <= 0 && d <= NachzehrerConfig.B_START.get()) startAttack(K_B, t);
        }
    }
    private double hdist(Entity t) { double dx = t.getX() - this.getX(), dz = t.getZ() - this.getZ(); return Math.sqrt(dx * dx + dz * dz); }

    // ================================================================ 시체 흉내 · 깨어남 · 숨기
    private void tickFeign(ServerLevel sl) {
        this.getNavigation().stop();
        this.setTarget(null);
        this.setDeltaMovement(this.getDeltaMovement().multiply(0, 1, 0));
        if (this.tickCount % 20 == 0 && this.getHealth() < this.getMaxHealth()) this.heal(NachzehrerConfig.FEIGN_REGEN.get().floatValue());
        double wr = NachzehrerConfig.WAKE_RADIUS.get();
        Player stare = null;
        for (Player p : sl.players()) {
            if (!InfectedHumanEntity.isPrey(p) || p.distanceToSqr(this) > 32 * 32) continue;
            if (p.distanceToSqr(this) <= wr * wr) { wake(p); return; }
            Vec3 to = this.position().add(0, 0.25, 0).subtract(p.getEyePosition());
            double cone = com.example.encroach.AiConfig.ENABLED.get() ? Math.cos(Math.toRadians(com.example.encroach.AiConfig.NZ_STARE_CONE.get())) : 0.97;   // 시야각 10° 안
            if (to.normalize().dot(p.getViewVector(1.0F)) > cone && p.hasLineOfSight(this)) stare = p;
        }
        if (stare != null) { if (++stareT >= NachzehrerConfig.WAKE_STARE.get()) wake(stare); }
        else stareT = Math.max(0, stareT - 2);
    }

    public void wake(LivingEntity by) {
        if (!isFeigning() || this.level().isClientSide) return;
        this.entityData.set(FEIGN, false);
        this.refreshDimensions();                                                          // 1.4×0.5 → 1.6×1.5 를 먼저 바꾼 뒤 A
        stareT = 0; wakeT = 0; hiding = false; hideAt = null; noHitT = 0; lostT = 0;
        waker = by;
        this.level().broadcastEntityEvent(this, EV_WAKE);
        this.playSound(SoundEvents.SPIDER_AMBIENT, 1.2F, 0.6F);
    }

    public void feign() {
        if (isFeigning() || this.level().isClientSide) return;
        atk = K_NONE; atkTarget = null; wakeT = -1; hiding = false; hideAt = null;
        this.getNavigation().stop();
        this.setTarget(null);
        this.entityData.set(FEIGN, true);
        this.refreshDimensions();
        this.level().broadcastEntityEvent(this, EV_STOP);
    }

    private void beginHide() {
        if (hiding) return;
        LivingEntity from = this.getTarget();
        hiding = true; hideT = 0; lostT = 0; noHitT = 0; edgeT = 0; recoilT = -1;
        this.setTarget(null);
        hideAt = com.example.encroach.AiConfig.ENABLED.get() ? findDarkFar(from) : findDark();
    }
    private int edgeT;
    /** 테스트 1차 A-3: 모든 상태(시체 흉내 · 매복 · 추격 · 공격)에서 빛 회피 — 지금 선 칸이 빛 기준 이상이면 어두운 쪽으로 물러남.
     *  debug_ai 머리 위: 빛 지금 n / 기준 8(레드 문 12) / 손빛 O·X */
    private boolean lightCheck(ServerLevel sl) {
        BlockPos here = this.blockPosition();
        int blk = light(here), hand = com.example.encroach.ai.HandLight.at(sl, this.position().add(0, 0.5, 0)), lim = lightLimit();
        LivingEntity by = hand > 0 ? com.example.encroach.ai.HandLight.litBy(this) : null;
        com.example.encroach.ai.AiMind md = com.example.encroach.ai.EncroachAi.peek(this);
        if (md != null) md.debugExtra = "빛 지금 " + Math.max(blk, hand) + " / 기준 " + lim + (lim != NachzehrerConfig.LIGHT_LIMIT.get() ? "(레드 문)" : "") + " / 손빛 " + (hand > 0 ? "O" : "X");
        if (Math.max(blk, hand) < lim || wakeT >= 0) return false;
        if (isFeigning()) {                                                                 // 시체 흉내 자리가 밝아짐 → 조용히 일어나 어두운 곳으로
            this.entityData.set(FEIGN, false); this.refreshDimensions(); this.level().broadcastEntityEvent(this, EV_STOP);
            beginHide(); return true;
        }
        if (atk != K_NONE) { atk = K_NONE; atkTarget = null; this.level().broadcastEntityEvent(this, EV_STOP); }
        if (ambushing() && recoilT <= com.example.encroach.AiConfig.NZ_RECOIL.get() + com.example.encroach.AiConfig.NZ_FLEE.get()) return false;   // 이미 물러나는 중
        if (by != null) { startRecoil(by); return true; }
        // 블록 빛: 둘레 6칸에서 가장 어두운 쪽으로 기어 물러남
        BlockPos best = null; int bl = blk;
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI / 12, r = 3 + (i % 3) * 1.5;
            BlockPos p = BlockPos.containing(this.getX() + Math.cos(a) * r, this.getY(), this.getZ() + Math.sin(a) * r);
            for (int k = 0; k < 3 && this.level().getBlockState(p.below()).isAir(); k++) p = p.below();
            int lv = effLight(p);
            if (lv < bl) { bl = lv; best = p; }
        }
        if (best != null) { this.getNavigation().stop(); this.getMoveControl().setWantedPosition(best.getX() + 0.5, best.getY(), best.getZ() + 0.5, 1.4); }
        if (this.tickCount % 40 == 0) this.playSound(SoundEvents.SPIDER_HURT, 1.0F, 0.5F);
        return true;
    }
    /** 3단계 숨기: 32칸 안 빛 0 자리 중 대상에서 가장 먼 곳 (대상이 없으면 가까운 곳) */
    private BlockPos findDarkFar(LivingEntity from) {
        if (from == null) return findDark();
        Level l = this.level();
        int R = (int) Math.round(com.example.encroach.AiConfig.NZ_HIDE_RADIUS.get());
        BlockPos me = this.blockPosition(), best = null;
        double bd = -1;
        for (int i = 0; i < 96; i++) {
            BlockPos p = me.offset(this.random.nextInt(2 * R + 1) - R, this.random.nextInt(13) - 6, this.random.nextInt(2 * R + 1) - R);
            if (p.distSqr(me) > (double) R * R || !darkFloor(l, p)) continue;
            double d = p.distToCenterSqr(from.position());
            if (d > bd) { bd = d; best = p; }
        }
        return best != null ? best : findDark();
    }

    /** 가장 가까운 빛 0 자리 (발밑이 단단하고 머리 위가 빈 곳) */
    private BlockPos findDark() {
        Level l = this.level();
        BlockPos me = this.blockPosition(), best = null;
        double bd = Double.MAX_VALUE;
        for (int i = 0; i < 64; i++) {
            BlockPos p = me.offset(this.random.nextInt(33) - 16, this.random.nextInt(13) - 6, this.random.nextInt(33) - 16);
            if (!darkFloor(l, p)) continue;
            double d = p.distSqr(me);
            if (d < bd) { bd = d; best = p; }
        }
        if (best == null && darkFloor(l, me)) best = me;
        return best;
    }
    private static boolean darkFloor(Level l, BlockPos p) {
        BlockState below = l.getBlockState(p.below());
        return below.isFaceSturdy(l, p.below(), net.minecraft.core.Direction.UP) && l.getBlockState(p).getCollisionShape(l, p).isEmpty()
                && l.getBlockState(p.above()).getCollisionShape(l, p.above()).isEmpty()
                && l.getBrightness(LightLayer.BLOCK, p) == 0 && l.getBrightness(LightLayer.SKY, p) == 0;
    }
    private int light(BlockPos p) { return this.level().getMaxLocalRawBrightness(p); }

    // ================================================================ 공격
    private void startAttack(int k, LivingEntity t) {
        atk = k; atkT = 0; atkTarget = t; hitThisSwing.clear();
        lockYaw = yawTo(t);
        this.getNavigation().stop();
        switch (k) {
            case K_A -> { cdA = NachzehrerConfig.A_COOLDOWN.get(); this.level().broadcastEntityEvent(this, EV_A); this.playSound(SoundEvents.SPIDER_AMBIENT, 1.1F, 0.7F); }
            case K_B -> { cdB = NachzehrerConfig.B_COOLDOWN.get(); this.level().broadcastEntityEvent(this, EV_B); }
            default -> { cdC = NachzehrerConfig.C_COOLDOWN.get(); this.level().broadcastEntityEvent(this, EV_C); this.playSound(ModSounds.GLUTTON_MAW.get(), 1.0F, 0.7F); }
        }
    }
    private float yawTo(Entity t) { return (float) (Mth.atan2(t.getZ() - this.getZ(), t.getX() - this.getX()) * Mth.RAD_TO_DEG) - 90.0F; }
    private int length() { return atk == K_A ? NachzehrerAnimations.ATTACK_A_LENGTH_TICKS : atk == K_B ? NachzehrerAnimations.ATTACK_B_LENGTH_TICKS : NachzehrerAnimations.ATTACK_C_LENGTH_TICKS; }
    /** 방향 고정: A 9틱부터, B 4~7틱·16~19틱 (그 사이는 다시 돎), C 는 원형이라 없음 */
    private boolean locked() {
        return switch (atk) {
            case K_A -> atkT >= NachzehrerAnimations.ATTACK_A_HIT_TICK - 3;
            case K_B -> (atkT >= NachzehrerAnimations.ATTACK_B_HIT_1_TICK - 3 && atkT <= NachzehrerAnimations.ATTACK_B_HIT_1_TICK)
                    || atkT >= NachzehrerAnimations.ATTACK_B_HIT_2_TICK - 3;
            default -> true;
        };
    }
    /** 등 아가리가 열려 눈이 드러나 있는가 (A·C 애니메이션에서 아가리가 벌어지는 구간) */
    public boolean mawOpen() { return (atk == K_A && atkT >= 4 && atkT <= 20) || (atk == K_C && atkT >= 3 && atkT <= 22); }

    private void tickAttack(ServerLevel sl) {
        atkT++;
        this.getNavigation().stop();
        this.setDeltaMovement(this.getDeltaMovement().multiply(0, 1, 0));
        LivingEntity t = atkTarget;
        if (!locked() && t != null && t.isAlive()) lockYaw = yawTo(t);                     // 예비 동안 대상 쪽으로 돎
        this.setYRot(lockYaw); this.yBodyRot = lockYaw; this.yHeadRot = lockYaw; this.yRotO = lockYaw; this.yBodyRotO = lockYaw;

        boolean tg = NachzehrerConfig.TELEGRAPH.get();
        switch (atk) {
            case K_A -> {
                if (tg && atkT <= 10 && atkT % 2 == 0) fan(sl, 2.9, 30);
                if (atkT == 6) this.playSound(SoundEvents.SPIDER_STEP, 1.2F, 0.6F);
                if (atkT == NachzehrerAnimations.ATTACK_A_HIT_TICK) {
                    this.playSound(ModSounds.GLUTTON_CLAW.get(), 1.3F, 0.7F);
                    double R = NachzehrerConfig.A_RADIUS.get();
                    Vec3 r = hitPoint(0.62, 0.05, 2.03), l = hitPoint(-0.62, 0.05, 2.03);
                    for (LivingEntity e : foes(sl, r.add(l).scale(0.5), 2.5)) {
                        if (!hitBox(r, R).intersects(e.getBoundingBox()) && !hitBox(l, R).intersects(e.getBoundingBox())) continue;
                        if (!hitThisSwing.add(e.getId())) continue;                          // 대상당 한 번
                        if (e.hurt(this.damageSources().mobAttack(this), NachzehrerConfig.A_DAMAGE.get().floatValue())) {
                            for (int i = 0; i < NachzehrerConfig.A_INFECT.get(); i++) MyceliumEffect.stack(e);
                            int s = NachzehrerConfig.A_SLOW.get();
                            if (s > 0) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, s, 1));
                            landed(e, 16);
                        }
                    }
                    debugBox(sl, r, R); debugBox(sl, l, R);
                }
            }
            case K_B -> {
                if (tg && atkT <= 5 && atkT % 2 == 1) line(sl, 0.58, 3.0);
                if (tg && atkT >= 13 && atkT <= 18 && atkT % 2 == 1) line(sl, -0.58, 3.0);
                if (atkT == NachzehrerAnimations.ATTACK_B_HIT_1_TICK) bHit(sl, 0.58);
                if (atkT == NachzehrerAnimations.ATTACK_B_HIT_2_TICK) bHit(sl, -0.58);
            }
            default -> {
                if (tg && atkT <= 6 && atkT % 2 == 0) ring(sl, NachzehrerConfig.C_RADIUS.get());
                if (atkT == NachzehrerAnimations.ATTACK_C_HIT_1_TICK || atkT == NachzehrerAnimations.ATTACK_C_HIT_2_TICK) {
                    hitThisSwing.clear();
                    this.playSound(ModSounds.GLUTTON_BITE.get(), 1.3F, 0.6F);
                    double R = NachzehrerConfig.C_RADIUS.get();
                    Vec3 c = hitPoint(0, 0.59, 0.19);
                    for (LivingEntity e : foes(sl, c, R + 1)) {
                        if (!hitBox(c, R).intersects(e.getBoundingBox()) || !hitThisSwing.add(e.getId())) continue;
                        if (e.hurt(this.damageSources().mobAttack(this), NachzehrerConfig.C_DAMAGE.get().floatValue())) {
                            int h = NachzehrerConfig.C_HOLD.get();
                            if (h > 0) { e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, h, 6)); e.setDeltaMovement(0, Math.min(0, e.getDeltaMovement().y), 0); e.hurtMarked = true; }
                            landed(e, 20);
                        }
                    }
                    debugBox(sl, c, R);
                }
            }
        }
        if (atkT >= length()) { atk = K_NONE; atkTarget = null; gap = 6; }
    }

    private void bHit(ServerLevel sl, double side) {
        hitThisSwing.clear();
        this.playSound(ModSounds.GLUTTON_CLAW.get(), 1.1F, 0.8F + this.random.nextFloat() * 0.2F);
        double R = NachzehrerConfig.B_RADIUS.get();
        Vec3 p = hitPoint(side, 0.75, 2.18);
        for (LivingEntity e : foes(sl, p, R + 1)) {
            if (!hitBox(p, R).intersects(e.getBoundingBox()) || !hitThisSwing.add(e.getId())) continue;
            if (e.hurt(this.damageSources().mobAttack(this), NachzehrerConfig.B_DAMAGE.get().floatValue())) landed(e, 10);
        }
        debugBox(sl, p, R);
    }
    private void landed(LivingEntity e, int n) {
        noHitT = 0;
        blood(e.position().add(0, e.getBbHeight() * 0.55, 0), n, 0.25);
    }

    /** 몸 중심 기준 (오른쪽 r, 위 u, 앞 f) 칸 → 월드. 몸 방향은 yBodyRot */
    public Vec3 hitPoint(double r, double u, double f) {
        float yr = this.yBodyRot * Mth.DEG_TO_RAD;
        double fx = -Mth.sin(yr), fz = Mth.cos(yr);
        return new Vec3(this.getX() + fx * f - fz * r, this.getY() + u, this.getZ() + fz * f + fx * r);
    }
    /** 판정 상자: 타격점 기준 가로 반지름, 세로 아래 0.5 ~ 위 1.8 (키 큰 대상·한 칸 위아래도 맞음) */
    private static AABB hitBox(Vec3 p, double r) { return new AABB(p.x - r, p.y - 0.5, p.z - r, p.x + r, p.y + 1.8, p.z + r); }
    private java.util.List<LivingEntity> foes(ServerLevel sl, Vec3 c, double R) {
        return sl.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(R + 2), e -> e != this && e.isAlive() && InfectedHumanEntity.isPrey(e));
    }
    private void debugBox(ServerLevel sl, Vec3 p, double r) {
        if (!NachzehrerConfig.DEBUG_HITBOX.get()) return;
        AABB b = hitBox(p, r);
        for (double y = b.minY; y <= b.maxY + 0.01; y += 0.46)
            for (int i = 0; i < 16; i++) {
                double a = i * Math.PI / 8;
                sl.sendParticles(DEBUG, p.x + Math.cos(a) * r, y, p.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
            }
    }

    // 바닥 공격 범위 표시
    private Vec3 local(double r, double u, double f) { return hitPoint(r, u, f); }
    private void fan(ServerLevel sl, double R, double deg) {
        for (int e = -1; e <= 1; e += 2) for (double s = 0.6; s <= R; s += 0.45) { Vec3 p = rotPt(s, e * deg); sl.sendParticles(WARN, p.x, this.getY() + 0.12, p.z, 1, 0, 0, 0, 0); }
        for (int i = 0; i <= 8; i++) { Vec3 p = rotPt(R, -deg + 2 * deg * i / 8); sl.sendParticles(WARN, p.x, this.getY() + 0.12, p.z, 1, 0, 0, 0, 0); }
    }
    private Vec3 rotPt(double dist, double deg) {
        double a = Math.toRadians(deg);
        return hitPoint(-Math.sin(a) * dist, 0, Math.cos(a) * dist);
    }
    private void line(ServerLevel sl, double side, double len) {
        for (double s = 0.6; s <= len; s += 0.35) { Vec3 p = hitPoint(side, 0, s); sl.sendParticles(WARN, p.x, this.getY() + 0.12, p.z, 1, 0, 0, 0, 0); }
    }
    private void ring(ServerLevel sl, double R) {
        Vec3 c = hitPoint(0, 0, 0.19);
        int n = Math.max(10, (int) (R * 10));
        for (int i = 0; i < n; i++) { double a = i * Math.PI * 2 / n; sl.sendParticles(WARN, c.x + Math.cos(a) * R, this.getY() + 0.12, c.z + Math.sin(a) * R, 1, 0, 0, 0, 0); }
    }
    private void blood(Vec3 at, int n, double spread) {
        if (this.level() instanceof ServerLevel sl) sl.sendParticles(BLOOD, at.x, at.y, at.z, n, spread, spread, spread, 0.0);
    }

    // ================================================================ 맞음 (부위 배율)
    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (this.level().isClientSide) return super.hurt(src, amount);
        if (isFeigning()) wake(src.getEntity() instanceof LivingEntity le ? le : null);   // 시체를 때리면 깨어남
        float mult = zoneMult(src);
        boolean ok = super.hurt(src, amount * mult);
        if (ok && this.isAlive()) {
            if (atk == K_NONE && wakeT < 0) this.level().broadcastEntityEvent(this, EV_HURT);
            if (mult > 1.01F) blood(hitPoint(0, 1.16, 0.16), 16, 0.15);                     // 등의 눈이 터짐
        }
        return ok;
    }

    /** 맞은 자리: 투사체(총알·화살)는 그 위치, 근접은 공격자 시선이 히트박스에 닿은 곳 */
    private float zoneMult(DamageSource src) {
        Vec3 at = null;
        Entity direct = src.getDirectEntity();
        if (direct instanceof Projectile || (direct != null && direct != src.getEntity())) at = direct.getBoundingBox().getCenter();
        else if (src.getEntity() instanceof LivingEntity a) {
            Vec3 eye = a.getEyePosition();
            Optional<Vec3> hit = this.getBoundingBox().inflate(0.1).clip(eye, eye.add(a.getViewVector(1.0F).scale(8)));
            at = hit.orElse(null);
        }
        if (at == null) return 1.0F;
        if (isFeigning()) return NachzehrerConfig.CORPSE_DAMAGE_MULT.get().floatValue();
        float yr = this.yBodyRot * Mth.DEG_TO_RAD;
        double fx = -Mth.sin(yr), fz = Mth.cos(yr);
        double dx = at.x - this.getX(), dz = at.z - this.getZ();
        double f = dx * fx + dz * fz, r = dx * -fz + dz * fx, u = at.y - this.getY();
        if (mawOpen() && (r * r + (u - 1.16) * (u - 1.16) + (f - 0.16) * (f - 0.16)) <= 0.45 * 0.45)
            return NachzehrerConfig.EYE_DAMAGE_MULT.get().floatValue();
        if (Math.abs(r) <= 0.45 && u >= 0.35 && u <= 1.1 && f >= -0.95 && f <= 0.8)        // 매달린 시체 (몸통·머리·팔다리)
            return NachzehrerConfig.CORPSE_DAMAGE_MULT.get().floatValue();
        return 1.0F;                                                                        // 기생체 다리
    }

    // ================================================================ 사망
    @Override
    protected void tickDeath() {
        ++this.deathTime;
        if (this.deathTime >= NachzehrerAnimations.DEATH_LENGTH_TICKS && !this.level().isClientSide() && !this.isRemoved()) {
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.remove(Entity.RemovalReason.KILLED);
        }
    }

    // ================================================================ 소리
    @Override protected SoundEvent getAmbientSound() { return isFeigning() ? null : SoundEvents.SPIDER_AMBIENT; }
    @Override public int getAmbientSoundInterval() { return 160; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return ModSounds.GLUTTON_HURT.get(); }
    @Override protected SoundEvent getDeathSound() { return ModSounds.GLUTTON_DEATH.get(); }
    @Override public float getVoicePitch() { return 0.65F + this.random.nextFloat() * 0.1F; }
    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        if (isFeigning()) return;
        this.playSound(SoundEvents.SPIDER_STEP, 0.35F, 1.3F);                               // 다리 끝이 돌을 긁는 딸깍
        if (this.random.nextInt(3) == 0) this.playSound(SoundEvents.CHAIN_STEP, 0.4F, 0.6F);     // 시체 헬멧 덜그럭
    }
    @Override public boolean isSilent() { return isFeigning() || super.isSilent(); }

    // ================================================================ 저장 · 스폰
    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putBoolean("Feign", isFeigning());
        t.putInt("CdA", cdA); t.putInt("CdB", cdB); t.putInt("CdC", cdC);
    }
    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        if (t.contains("Feign")) this.entityData.set(FEIGN, t.getBoolean("Feign"));
        cdA = t.getInt("CdA"); cdB = t.getInt("CdB"); cdC = t.getInt("CdC");
        this.refreshDimensions();
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor l, DifficultyInstance d, MobSpawnType r, SpawnGroupData g) {
        this.entityData.set(FEIGN, true);                                                   // 언제나 시체 흉내로 나타남
        this.setYRot(this.random.nextFloat() * 360); this.yBodyRot = this.getYRot();
        this.refreshDimensions();
        return super.finalizeSpawn(l, d, r, g);
    }
    @Override public boolean removeWhenFarAway(double d) { return isFeigning() ? d > 128 * 128 : super.removeWhenFarAway(d); }

    /** 자연 스폰: 잠식 단계(PhaseGate) · y 50 아래 · 빛 0 · 하늘이 안 보임 · 반경 48칸 안 최대 2마리 */
    public static boolean spawnRule(EntityType<NachzehrerEntity> t, ServerLevelAccessor l, MobSpawnType r, BlockPos p, RandomSource rnd) {
        if (l.getDifficulty() == Difficulty.PEACEFUL || !Monster.checkMonsterSpawnRules(t, l, r, p, rnd)) return false;
        if (r != MobSpawnType.NATURAL && r != MobSpawnType.CHUNK_GENERATION) return true;
        if (p.getY() >= NachzehrerConfig.SPAWN_MAX_Y.get() || l.canSeeSky(p)) return false;
        if (l.getBrightness(LightLayer.BLOCK, p) > 0 || l.getBrightness(LightLayer.SKY, p) > 0) return false;
        return l.getEntitiesOfClass(NachzehrerEntity.class, new AABB(p).inflate(48)).size() < NachzehrerConfig.SPAWN_MAX_NEAR.get();
    }

    /** 플레이어·주민이 동굴(하늘 안 보이는 지하)에서 죽으면 그 근처에 시체 흉내로 나타남 */
    public static void onDeath(net.neoforged.neoforge.event.entity.living.LivingDeathEvent e) {
        LivingEntity dead = e.getEntity();
        if (!(dead.level() instanceof ServerLevel sl) || !(dead instanceof Player || dead instanceof AbstractVillager)) return;
        BlockPos at = dead.blockPosition();
        if (at.getY() >= NachzehrerConfig.SPAWN_MAX_Y.get() || sl.canSeeSky(at) || sl.getDifficulty() == Difficulty.PEACEFUL) return;
        if (EncroachData.get(sl.getServer()).phase() < PhaseGate.requiredPhase(ModEntities.NACHZEHRER.get())) return;
        if (sl.random.nextDouble() >= NachzehrerConfig.DEATHSITE_CHANCE.get()) return;
        for (int i = 0; i < 12; i++) {
            BlockPos p = at.offset(sl.random.nextInt(7) - 3, sl.random.nextInt(3) - 1, sl.random.nextInt(7) - 3);
            BlockState below = sl.getBlockState(p.below());
            if (!below.isFaceSturdy(sl, p.below(), net.minecraft.core.Direction.UP) || !sl.getBlockState(p).getCollisionShape(sl, p).isEmpty()) continue;
            NachzehrerEntity n = ModEntities.NACHZEHRER.get().create(sl);
            if (n == null) return;
            n.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, sl.random.nextFloat() * 360, 0);
            if (!sl.noCollision(n)) continue;
            n.finalizeSpawn(sl, sl.getCurrentDifficultyAt(p), MobSpawnType.EVENT, null);
            sl.addFreshEntity(n);
            return;
        }
    }

    // ================================================================ 행동
    /** 추격: 밝기 8 이상인 곳으로는 들어가지 않고 그 가장자리까지만 */
    static class ChaseGoal extends Goal {
        private final NachzehrerEntity m; private int repath;
        ChaseGoal(NachzehrerEntity m) { this.m = m; this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() { LivingEntity t = m.getTarget(); return !m.isFeigning() && !m.hiding && m.wakeT < 0 && !m.ambushing() && t != null && t.isAlive(); }
        @Override public boolean canContinueToUse() { return canUse(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void stop() { m.getNavigation().stop(); }
        @Override public void tick() {
            LivingEntity t = m.getTarget();
            if (t == null || m.atk != K_NONE) return;
            m.getLookControl().setLookAt(t, 30, 30);
            if (--repath > 0) return;
            repath = 5 + m.random.nextInt(4);
            double sp = NachzehrerConfig.SPEED_CHASE.get() / Math.max(0.01, NachzehrerConfig.SPEED_WALK.get());
            boolean ai = com.example.encroach.AiConfig.ENABLED.get();
            int lim = ai ? m.lightLimit() : NachzehrerConfig.LIGHT_LIMIT.get();
            if ((ai ? m.effLight(t.blockPosition()) : m.light(t.blockPosition())) < lim) { m.edgeT = 0; m.getNavigation().moveTo(t, sp); return; }
            Vec3 a = m.position(), b = t.position();                                         // 밝은 곳: 그 앞 어두운 가장자리(빛 3 이하)까지만
            double len = a.distanceTo(b);
            int dark = ai ? com.example.encroach.AiConfig.NZ_EDGE_DARK.get() : lim - 1;
            Vec3 edge = null;
            for (double s = 0; s <= len; s += 0.5) {
                Vec3 p = a.add(b.subtract(a).scale(s / Math.max(0.01, len)));
                int lv = ai ? m.effLight(BlockPos.containing(p)) : m.light(BlockPos.containing(p));
                if (lv >= lim) break;
                if (lv <= dark) edge = p;
            }
            if (edge != null && edge.distanceToSqr(a) > 1.0) m.getNavigation().moveTo(edge.x, edge.y, edge.z, sp);
            else m.getNavigation().stop();
            if (ai && (m.edgeT += repath) >= com.example.encroach.AiConfig.NZ_EDGE_WAIT.get()) m.beginHide();   // 10초 기다려도 밝은 곳 → HIDE_SEEK
        }
    }

    /** 숨기: 가장 가까운 빛 0 자리로 가서 다시 시체 흉내 */
    static class HideGoal extends Goal {
        private final NachzehrerEntity m;
        HideGoal(NachzehrerEntity m) { this.m = m; this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() { return m.hiding && !m.isFeigning() && m.wakeT < 0 && m.atk == K_NONE; }
        @Override public boolean canContinueToUse() { return canUse(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void tick() {
            m.hideT++;
            LivingEntity t = m.getTarget();
            if (t != null && t.isAlive() && m.distanceTo(t) < NachzehrerConfig.WAKE_RADIUS.get()) { m.hiding = false; return; }   // 따라붙으면 다시 싸움
            BlockPos h = m.hideAt;
            if (h == null || m.hideT > (com.example.encroach.AiConfig.ENABLED.get() ? 600 : 300)) { m.feign(); return; }
            if (m.blockPosition().distSqr(h) <= 2.5) { m.feign(); return; }
            if (m.hideT % 10 == 1) m.getNavigation().moveTo(h.getX() + 0.5, h.getY(), h.getZ() + 0.5, 1.0);
        }
    }

    private record EntityDataDimensions(float w, float h) {}
}
