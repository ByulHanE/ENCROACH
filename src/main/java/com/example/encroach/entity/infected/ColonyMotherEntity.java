package com.example.encroach.entity.infected;

import com.example.encroach.EncroachConfig;
import com.example.encroach.MotherConfig;
import com.example.encroach.block.Infestation;
import com.example.encroach.block.InfestedEggBlock;
import com.example.encroach.block.ModBlocks;
import com.example.encroach.client.animation.ColonyMotherAnimations;
import com.example.encroach.client.model.ColonyMotherModel;
import com.example.encroach.core.ModTags;
import com.example.encroach.core.EncroachEvents;
import com.example.encroach.effect.MyceliumEffect;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;

/**
 * 군체의 어머니 (v4 네 발 짐승 · 모성 본능, 외형 v5) — 둥지와 감염 지대를 돌보는 보육형 보스.
 *  v4: 모델·애니메이션은 ColonyMotherModel / ColonyMotherAnimations 를 그대로 씀. 서버가 동작을 시작하는 틱에 엔티티 이벤트(90+i 시작, 110+i 멈춤)
 *   → 클라이언트 AnimationState. 히트박스 3.0×3.2, 스텝 1.5, 점프 없음, 걸음(gait): 걷기 / 속보(3페이즈) / 절뚝(지대 밖)
 *  공격(타격 틱에만 판정): A 앞손 내려찍기(16틱, 3페이즈·분노는 양손 2연타) · B 몸통·꼬리 휩쓸기(19틱, 원 3칸) · C 뼈 바늘(16틱 발사) · D 주입 침(15틱, 7칸 선분)
 *  모성 본능: 새끼(태그 colony_brood)를 친 자 최우선 추적(지대 밖까지) · 모성 분노 스택(최대 5, 공격 +10%·속도 +5%) · 위험한 새끼 감싸기 · 알 파괴 원한 표식 · 산란 방해 시 A 반격
 *  (아래는 이전 판 설명 — 군체 관리·페이즈·종양 규칙은 그대로)
 * 군체의 어머니 (리워크) — 둥지와 감염 지대를 돌보는 보육형 보스. 4페이즈: 보육 → 소집 → 분노한 어미 → 최후의 군체.
 *  생김새: 키 4.5칸 · 길이 7칸, 굽은 상체 + 역관절 두 다리 + 뒤로 끌리는 알 꼬리. 길쭉한 두개골의 세 갈래 턱 속 주입 침, 갈비뼈 우리 속 심장 2,
 *   희생자 피부를 이어 붙인 살 망토 좌우 3장, 낫 팔 2 · 손 팔 2, 등 뼈 바늘 다발 2, 골반 밑 탯줄 관 4. (모델: ColonyMotherModel)
 *  감염 지대(감염된 땅 · 둥지 반경 · 잠식 종양 반경) 위에서는 빠르고 재생, 밖에서는 절뚝이며 재생이 멈춤. 1~2페이즈는 지대 밖으로 3칸 이상 안 나감.
 *  공격: A 낫 교차 베기 · B 알 꼬리 휩쓸기(2페이즈~) · C 뼈 바늘 일제 사격 · D 주입 침 찌르기
 *  군체 관리: 치유 주입(감염체 회복) · 산란 주입(알 → 15초 뒤 부화) · 잠식 종양 심기(최대 6) · 재탄생(시체 → 감염체) · 지휘 오라
 *  페이즈 전환: 3초 무적 포효 → 충격파 → 군체 핵 조각 → 알구더기. 2: 알 전부 부화·종양 잠행 / 3: 망토가 찢김·지대 밖에서도 추격·3연타·바늘 2연속·알구더기
 *   4: 둥지 한가운데로 돌아가 탯줄 관을 꽂고 고정, 종양 하나당 회복, 발밑 뿌리, 정화탄이 아니면 피해 5%·숨통을 끊지 못함
 *  타격 부위: 머리(턱 벌림 1.5배) · 몸통(3페이즈부터 앞에서 심장 1.5배) · 알 꼬리(0.8배, 산란 중 2배) · 주입 침(치유 주입 중단) · 탯줄 관 4(각 40, 2개↑ 경직 + 1.5배)
 *  모든 수치: config/encroach-mother.toml
 */
public class ColonyMotherEntity extends Monster implements ColonyMotherModel.Animated {
    // ---------------------------------------------------------------- 상태 · 신호
    static final int IDLE = 0, A = 1, B = 2, C = 3, D = 4, HEAL = 5, LAY = 6, TUMOR = 7, REVIVE = 8, SHIFT = 9, BURROW = 10, ROOTING = 11, STAGGER = 12, CALL = 13, CLIMB = 14, NUZZLE = 15, PROTECT = 16, RAGE = 17;
    public static final int FX_A = 0, FX_B = 1, FX_C = 2, FX_D = 3, FX_CLAW = 4, FX_CALL = 5, FX_ROAR = 6, FX_BURROW = 7, FX_PLANT = 8, FX_SPOT = 9, FX_CLIMB = 10, FX_LAND = 11;
    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(ColonyMotherEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(ColonyMotherEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> ZONE = SynchedEntityData.defineId(ColonyMotherEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> ROOTED = SynchedEntityData.defineId(ColonyMotherEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> CUT = SynchedEntityData.defineId(ColonyMotherEntity.class, EntityDataSerializers.INT);
    /** 최종(4) 페이즈 기본 배율 (설정 finalResist) */
    public static final float FINAL_RESIST = 0.05F;
    public static final double COMMAND_RADIUS = 24.0, REVIVE_RADIUS = 24.0;
    private static final int DEATH_TICKS = 100, NEST_R = 16;

    private static final DustParticleOptions WARN = new DustParticleOptions(new Vector3f(0.85F, 0.05F, 0.05F), 1.3F);
    private static final DustParticleOptions YELLOW = new DustParticleOptions(new Vector3f(0.88F, 0.77F, 0.42F), 1.3F);
    private static final DustParticleOptions BLOOD = new DustParticleOptions(new Vector3f(0.55F, 0.05F, 0.1F), 1.6F);

    private final ServerBossEvent bossBar = (ServerBossEvent) new ServerBossEvent(
            Component.translatable("entity.encroach.colony_mother"), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10).setDarkenScreen(true);

    // ---------------------------------------------------------------- 타격 부위
    private final MotherPart head, tail, injector;
    private final MotherPart[] tubes = new MotherPart[4];
    private final MotherPart[] parts;
    private final float[] tubeHp = new float[4];
    private boolean staggeredOnce;

    // ---------------------------------------------------------------- 서버 상태
    private int stateT, aCd = 40, bCd = 60, cCd = 60, dCd = 60, healCd = 100, layCd = 200, tumorCd = 160, reviveCd = 100, burrowCd = 200, rootCd = 80, cryCd;
    private int purgeHitTick = -100, warnTick = -1000, lastHurtFromBehind = -1000, maggotT;
    private BlockPos home;
    private LivingEntity healTarget;
    private CorpseEntity reviving;
    private BlockPos taskPos, burrowTo;
    private int task = IDLE, taskT;
    private final List<long[]> eggs = new ArrayList<>();                       // {알 자리, 부화 시각}
    private final List<Object[]> eruptions = new ArrayList<>();                // {자리, 터질 틱}
    private final List<EncroachTumorEntity> tumorCache = new ArrayList<>();
    private Vec3 quillAim;
    private LivingEntity hadTarget;

    // ---------------------------------------------------------------- 클라이언트 연출
    private final int[] fxStart = new int[12];
    private float zoneA = 1, zoneAO = 1, rootA, rootAO, injA, injAO, layA, layAO, revA, revAO;
    /** 제자리 회전 때 발을 번갈아 디디는 걸음 (클라이언트) */
    private float turnA, turnAO, turnPh, turnPhO;
    // 걸음 · 기어오르기 · 착지 (서버)
    private float lastStepPh;
    private int stuckT, climbH;
    private Vec3 lastPos = Vec3.ZERO, climbDir = Vec3.ZERO;
    private boolean wasOnGround = true;
    private float fallPeak;

    // ---------------------------------------------------------------- v4 애니메이션 (클라이언트 AnimationState, 서버가 이벤트로 시작)
    static final int AN_IDLE = 0, AN_NUZZLE = 1, AN_NOTICE = 2, AN_RAGE = 3, AN_A = 4, AN_AL = 5, AN_B = 6, AN_C = 7, AN_D = 8,
            AN_HEAL = 9, AN_LAY = 10, AN_PROTECT = 11, AN_CLIMB = 12, AN_HURT = 13, AN_DEATH = 14, AN_NEST = 15;
    /** 동작 길이(틱). 0 = 멈춤 신호까지 반복 · 유지 */
    private static final int[] AN_LEN = {0, ColonyMotherAnimations.NUZZLE_LENGTH_TICKS, ColonyMotherAnimations.NOTICE_ROAR_LENGTH_TICKS,
            ColonyMotherAnimations.RAGE_ROAR_LENGTH_TICKS, ColonyMotherAnimations.ATTACK_A_LENGTH_TICKS, ColonyMotherAnimations.ATTACK_A_LEFT_LENGTH_TICKS,
            ColonyMotherAnimations.ATTACK_B_LENGTH_TICKS, ColonyMotherAnimations.ATTACK_C_LENGTH_TICKS, ColonyMotherAnimations.ATTACK_D_LENGTH_TICKS,
            0, 0, ColonyMotherAnimations.PROTECT_LENGTH_TICKS, ColonyMotherAnimations.CLIMB_LENGTH_TICKS, ColonyMotherAnimations.HURT_LENGTH_TICKS, 0, 0};
    private final AnimationState[] anims = makeAnims();
    private final int[] anStart = new int[16];
    private static AnimationState[] makeAnims() { AnimationState[] a = new AnimationState[16]; for (int i = 0; i < 16; i++) a[i] = new AnimationState(); return a; }

    // ---------------------------------------------------------------- 공격 · 모성 본능 (서버)
    private boolean aLeft, aDouble;
    private int cRound, lastHurtAnim = -100;
    private final java.util.Set<Integer> swingHit = new java.util.HashSet<>();
    private int rage, rageT, protectCd = 100, nuzzleT, retaliateT;
    private boolean rageRoarPending;
    private LivingEntity retaliate, protecting;
    private final java.util.Map<java.util.UUID, Integer> eggKills = new HashMap<>();
    private final java.util.Map<java.util.UUID, Long> grudge = new HashMap<>();
    private static final net.minecraft.resources.ResourceLocation RAGE_ATK = com.example.encroach.EncroachMod.id("mother_rage_attack");
    private static final net.minecraft.resources.ResourceLocation RAGE_SPD = com.example.encroach.EncroachMod.id("mother_rage_speed");

    public ColonyMotherEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 150;
        this.setPersistenceRequired();
        java.util.Arrays.fill(fxStart, -10000);
        head = new MotherPart(this, "head", 1.1F, 0.9F);
        tail = new MotherPart(this, "tail", 1.0F, 1.0F);
        injector = new MotherPart(this, "inject", 0.6F, 0.6F);
        for (int k = 0; k < 4; k++) tubes[k] = new MotherPart(this, "tube" + k, 0.7F, 1.0F);
        parts = new MotherPart[]{head, tail, injector, tubes[0], tubes[1], tubes[2], tubes[3]};
        this.setId(ENTITY_COUNTER.getAndAdd(parts.length + 1) + 1);
        this.moveControl = new WalkControl(this);                                                   // 점프 없이 걷기 · 크게 돌 땐 제자리에서
        this.jumpControl = new net.minecraft.world.entity.ai.control.JumpControl(this) {
            @Override public void jump() {}
            @Override public void tick() {}
        };
        var st = this.getAttribute(Attributes.STEP_HEIGHT); if (st != null) st.setBaseValue(1.5);
        resetTubes();
        var h = this.getAttribute(Attributes.MAX_HEALTH); if (h != null) { h.setBaseValue(MotherConfig.HEALTH.get()); this.setHealth((float) h.getBaseValue()); }
        var dmg = this.getAttribute(Attributes.ATTACK_DAMAGE); if (dmg != null) dmg.setBaseValue(MotherConfig.DAMAGE.get());
        var ar = this.getAttribute(Attributes.ARMOR); if (ar != null) ar.setBaseValue(MotherConfig.ARMOR.get());
        var fo = this.getAttribute(Attributes.FOLLOW_RANGE); if (fo != null) fo.setBaseValue(MotherConfig.FOLLOW.get());
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 600.0).add(Attributes.ARMOR, 10.0).add(Attributes.ARMOR_TOUGHNESS, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.22).add(Attributes.ATTACK_DAMAGE, 14.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 40.0).add(Attributes.STEP_HEIGHT, 1.5);   // 1.5칸 턱은 디뎌 올라섬 (점프 안 함)
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new BrainGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false, InfectedHumanEntity::isPrey));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(STATE, IDLE);
        b.define(PHASE, 1);
        b.define(ZONE, true);
        b.define(ROOTED, false);
        b.define(CUT, 0);
    }

    // ---------------------------------------------------------------- 여러 부위 엔티티 (NeoForge PartEntity)
    @Override public boolean isMultipartEntity() { return true; }
    @Override public PartEntity<?>[] getParts() { return parts; }
    @Override public void setId(int id) { super.setId(id); if (parts != null) for (int k = 0; k < parts.length; k++) parts[k].setId(id + k + 1); }
    public boolean partActive(MotherPart p) {
        if (!this.isAlive()) return false;
        if (p == injector) return getState() == HEAL;
        for (int k = 0; k < 4; k++) if (p == tubes[k]) return isRooted() && tubeAlive(k) > 0.5F;
        return getState() != BURROW;
    }
    /** 부위 자리 (모델 실측): 머리 앞 2.4~3.3·위 1.6~2.3 / 꼬리 끝 뒤 2.4 / 주입 침 입 앞 / 탯줄 관(둥지 자세에서 펴서 꽂음) 몸 양옆 */
    private void placeParts() {
        place(head, 2.85, 1.5, 0); place(tail, -2.45, 1.05, 0);
        place(injector, 3.55, 1.35, 0);
        double[][] tp = {{0.3, -1.75}, {0.3, 1.75}, {-1.2, -1.75}, {-1.2, 1.75}};
        for (int k = 0; k < 4; k++) place(tubes[k], tp[k][0], 0.0, tp[k][1]);
    }
    private void place(MotherPart p, double f, double u, double r) {
        Vec3 w = local(f, u, r);
        p.xo = p.getX(); p.yo = p.getY(); p.zo = p.getZ(); p.xOld = p.getX(); p.yOld = p.getY(); p.zOld = p.getZ();
        p.setPos(w.x, w.y, w.z);
    }

    // ---------------------------------------------------------------- 모델이 읽는 값
    public int getPhase() { return this.entityData.get(PHASE); }
    int getState() { return this.entityData.get(STATE); }
    public boolean isRooted() { return this.entityData.get(ROOTED); }
    public float tubeAlive(int k) { return ((this.entityData.get(CUT) >> k) & 1) == 0 ? 1.0F : 0.0F; }
    private int cutCount() { return Integer.bitCount(this.entityData.get(CUT) & 15); }
    public float getFxT(int i, float pt) { return Math.min(10000.0F, this.tickCount - fxStart[i] + Mth.clamp(pt, 0, 1)); }
    public float getDeathAnim(float pt) { return this.deathTime <= 0 ? 0 : Mth.clamp((this.deathTime + Mth.clamp(pt, 0, 1)) / DEATH_TICKS, 0, 1); }
    private float lerp(float pt, float o, float n) { return Mth.lerp(Mth.clamp(pt, 0, 1), o, n); }
    public float getZoneAnim(float pt) { return lerp(pt, zoneAO, zoneA); }
    public float getRootAnim(float pt) { return lerp(pt, rootAO, rootA); }
    public float getInjectAnim(float pt) { return lerp(pt, injAO, injA); }
    public float getLayAnim(float pt) { return lerp(pt, layAO, layA); }
    public float getReviveAnim(float pt) { return lerp(pt, revAO, revA); }
    public float getAggroAnim(float pt) { return 0.0F; }
    public float getTurnAnim(float pt) { return lerp(pt, turnAO, turnA); }
    public float getTurnPhase(float pt) { return lerp(pt, turnPhO, turnPh); }

    /**
     * 무거운 짐승 걸음 (2-2절 · ⑤-1): 점프 없음, 몸 방향은 틱당 최대 6°.
     * 목표 방향과 30° 넘게 어긋나면 멈춰 서서 제자리에서 돈다 (발은 모델이 번갈아 디딤). 30° 미만이면 걸으면서 돈다.
     */
    static class WalkControl extends net.minecraft.world.entity.ai.control.MoveControl {
        WalkControl(Mob m) { super(m); }
        @Override
        public void tick() {
            if (this.operation != Operation.MOVE_TO) { this.mob.setZza(0); if (this.operation != Operation.WAIT) super.tick(); return; }
            this.operation = Operation.WAIT;
            double dx = this.wantedX - this.mob.getX(), dz = this.wantedZ - this.mob.getZ();
            if (dx * dx + dz * dz < 2.5E-5) { this.mob.setZza(0); return; }
            float want = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
            float diff = Mth.wrapDegrees(want - this.mob.getYRot());
            this.mob.setYRot(this.rotlerp(this.mob.getYRot(), want, 6.0F));
            this.mob.yBodyRot = this.mob.getYRot();
            if (Math.abs(diff) > 30.0F) { this.mob.setSpeed(0); this.mob.setZza(0); return; }     // 제자리 회전
            float sp = (float) (this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED));
            this.mob.setSpeed(sp * (1.0F - Math.abs(diff) / 60.0F));
        }
    }

    private void pulse(int i) { this.level().broadcastEntityEvent(this, (byte) (70 + i)); }
    /** v4 애니메이션 시작 / 멈춤 신호 (서버 → 클라이언트) */
    private void anim(int i) { this.level().broadcastEntityEvent(this, (byte) (90 + i)); }
    private void animStop(int i) { this.level().broadcastEntityEvent(this, (byte) (110 + i)); }
    @Override
    public void handleEntityEvent(byte id) {
        if (id >= 70 && id < 82) fxStart[id - 70] = this.tickCount;
        else if (id >= 90 && id < 106) startAnim(id - 90);
        else if (id >= 110 && id < 126) anims[id - 110].stop();
        else if (id == 3) { for (AnimationState a : anims) a.stop(); anStart[AN_DEATH] = this.tickCount; anims[AN_DEATH].start(this.tickCount); super.handleEntityEvent(id); }
        else super.handleEntityEvent(id);
    }
    private void startAnim(int i) {
        if (i >= AN_A && i <= AN_D || i == AN_HEAL || i == AN_LAY || i == AN_PROTECT || i == AN_CLIMB || i == AN_NOTICE || i == AN_RAGE || i == AN_NUZZLE)
            for (int k : new int[]{AN_NUZZLE, AN_NOTICE, AN_RAGE, AN_A, AN_AL, AN_B, AN_C, AN_D, AN_PROTECT, AN_CLIMB}) if (k != i) anims[k].stop();
        anStart[i] = this.tickCount;
        anims[i].start(this.tickCount);
    }

    // ---- ColonyMotherModel.Animated
    /** 모델 페이즈: 4페이즈 둥지 자세는 실제로 탯줄 관을 꽂은 뒤부터 (둥지로 돌아가는 동안은 걷는 모습) */
    @Override public int phase() { return isRooted() ? 4 : Math.min(3, getPhase()); }
    @Override public int gait() { return getPhase() >= 3 ? 1 : onZone() ? 0 : 2; }
    @Override public AnimationState idleState() { return anims[AN_IDLE]; }
    @Override public AnimationState nuzzleState() { return anims[AN_NUZZLE]; }
    @Override public AnimationState noticeRoarState() { return anims[AN_NOTICE]; }
    @Override public AnimationState rageRoarState() { return anims[AN_RAGE]; }
    @Override public AnimationState attackAState() { return anims[AN_A]; }
    @Override public AnimationState attackALeftState() { return anims[AN_AL]; }
    @Override public AnimationState attackBState() { return anims[AN_B]; }
    @Override public AnimationState attackCState() { return anims[AN_C]; }
    @Override public AnimationState attackDState() { return anims[AN_D]; }
    @Override public AnimationState healInjectState() { return anims[AN_HEAL]; }
    @Override public AnimationState ovipositState() { return anims[AN_LAY]; }
    @Override public AnimationState protectState() { return anims[AN_PROTECT]; }
    @Override public AnimationState climbState() { return anims[AN_CLIMB]; }
    @Override public AnimationState hurtState() { return anims[AN_HURT]; }
    @Override public AnimationState deathState() { return anims[AN_DEATH]; }
    @Override public AnimationState nestState() { return anims[AN_NEST]; }

    /** 상태 전환 = 그 동작의 애니메이션 시작 (반복 동작은 끝날 때 멈춤 신호) */
    private void setState(int s) {
        int old = getState();
        if (old == HEAL || old == REVIVE) animStop(AN_HEAL);
        if (old == LAY || old == TUMOR) animStop(AN_LAY);
        if (old == PROTECT) protecting = null;
        this.entityData.set(STATE, s); stateT = 0;
        switch (s) {
            case A -> anim(aLeft ? AN_AL : AN_A);
            case B -> anim(AN_B);
            case C -> anim(AN_C);
            case D -> anim(AN_D);
            case HEAL, REVIVE -> anim(AN_HEAL);
            case LAY, TUMOR -> anim(AN_LAY);
            case SHIFT, RAGE -> anim(AN_RAGE);
            case CALL -> anim(AN_NOTICE);
            case CLIMB -> anim(AN_CLIMB);
            case NUZZLE -> anim(AN_NUZZLE);
            case PROTECT -> anim(AN_PROTECT);
            case STAGGER -> anim(AN_HURT);
            default -> {}
        }
    }

    // ---------------------------------------------------------------- 고정 · 보스 바
    @Override public boolean isPushable() { return false; }
    @Override public void push(Entity e) {}
    @Override public void knockback(double s, double x, double z) {}
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override public boolean isAlliedTo(Entity other) { return EncroachEvents.isInfected(other) || super.isAlliedTo(other); }
    @Override public AABB getBoundingBoxForCulling() { return this.getBoundingBox().inflate(5.0, 1.5, 5.0); }
    @Override public void travel(Vec3 v) { super.travel(canMove() ? v : Vec3.ZERO); }
    private boolean canMove() { int s = getState(); return (s == IDLE || s == CLIMB) && !isRooted() && this.isAlive(); }

    @Override public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); bossBar.removePlayer(p); }
    @Override public void remove(RemovalReason r) { super.remove(r); bossBar.removeAllPlayers(); }
    private void updateBossBar(ServerLevel sl) {
        bossBar.setProgress(this.getHealth() / this.getMaxHealth());
        if (this.tickCount % 20 != 0) return;
        for (ServerPlayer p : new ArrayList<>(bossBar.getPlayers())) if (p.distanceToSqr(this) > 56 * 56 || !p.isAlive()) bossBar.removePlayer(p);
        for (ServerPlayer p : sl.players()) if (p.distanceToSqr(this) < 48 * 48) bossBar.addPlayer(p);
    }

    /** TaCZ 정화 소총(정화탄) 탄환이 이번 틱에 맞음 → 최종 페이즈에서도 제대로 들어감 */
    public void markPurgeHit() { purgeHitTick = this.tickCount; }
    private boolean purgeNow() { return this.tickCount - purgeHitTick <= 1; }

    // ---------------------------------------------------------------- 감염 지대
    private void cacheTumors(ServerLevel sl) {
        tumorCache.clear();
        tumorCache.addAll(sl.getEntitiesOfClass(EncroachTumorEntity.class, this.getBoundingBox().inflate(64), t -> t.isAlive() && t.ownedBy(this)));
    }
    /** 이 자리가 감염 지대인가: 감염된 땅 · 둥지 반경 · 종양 반경 */
    private boolean isZone(BlockPos p) {
        BlockState s = this.level().getBlockState(p), b = this.level().getBlockState(p.below());
        if (Infestation.isInfestedGround(s) || Infestation.isInfestedGround(b)) return true;
        if (home != null && p.distSqr(home) <= (double) MotherConfig.SPREAD.get() * MotherConfig.SPREAD.get()) return true;
        double tr = MotherConfig.TUMOR_RADIUS.get();
        for (EncroachTumorEntity t : tumorCache) if (t.blockPosition().distSqr(p) <= tr * tr) return true;
        return false;
    }
    private boolean zoneNear(BlockPos p, int r) {
        if (isZone(p)) return true;
        for (int dx = -r; dx <= r; dx += Math.max(1, r / 2))
            for (int dz = -r; dz <= r; dz += Math.max(1, r / 2))
                if (isZone(p.offset(dx, 0, dz))) return true;
        return false;
    }
    private boolean onZone() { return this.entityData.get(ZONE); }

    // ---------------------------------------------------------------- 피해 · 타격 부위
    @Override
    public boolean hurt(DamageSource src, float amount) { return hurtZone(null, src, amount); }
    boolean hurtPart(MotherPart p, DamageSource src, float amount) { return hurtZone(p, src, amount); }

    private boolean hurtZone(MotherPart p, DamageSource src, float amount) {
        if (this.level().isClientSide) return false;
        boolean bypass = src.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY);
        if (getState() == SHIFT && !bypass) return false;                                      // 페이즈 전환 중 무적
        if (getState() == BURROW && stateT > 18 && stateT < 42 && !bypass) return false;        // 땅속
        boolean wombHit = false;
        if (p != null) {
            if (p.name.startsWith("tube")) { hitTube(p.name.charAt(4) - '0', src, amount); return true; }
            if (p == injector) { interruptHeal(); amount *= 1.0F; }
            else if (p == head) { int st = getState(); if (st == CALL || st == SHIFT || st == RAGE) amount *= MotherConfig.HEAD_OPEN.get().floatValue(); }
            else amount *= MotherConfig.TAIL.get().floatValue();
        } else {
            // 몸통 안쪽 부위는 맞은 줄(투사체 진행 방향 · 근접 시선)이 지나간 자리로 가름: 알주머니(뒤 0.5·위 0.86, 반지름 0.6) · 심장(앞 1.38·위 2.0, 3페이즈부터)
            Vec3[] ray = hitRay(src);
            if (ray != null) {
                if (segDist(ray[0], ray[1], local(-0.5, 0.86, 0)) <= 0.75) {
                    wombHit = true;
                    amount *= MotherConfig.WOMB.get().floatValue();
                    if (getState() == LAY) amount *= MotherConfig.LAY_TAIL_MULT.get().floatValue();
                } else if (getPhase() >= 3 && segDist(ray[0], ray[1], local(1.38, 2.0, 0)) <= 0.55) amount *= MotherConfig.HEART.get().floatValue();
            }
        }
        if (src.getEntity() != null && !bypass) {                                                // 뒤에서 맞음 → 알 꼬리 휩쓸기
            Vec3 to = src.getEntity().position().subtract(this.position()).multiply(1, 0, 1);
            if (to.lengthSqr() > 1.0E-4 && to.normalize().dot(forward()) < -0.4) lastHurtFromBehind = this.tickCount;
        }
        if (cutCount() >= 2) amount *= MotherConfig.TUBE_VULN.get().floatValue();
        if (getPhase() >= 4 && com.example.encroach.EncroachMod.TACZ && !purgeNow() && !bypass) {  // 최후의 군체: 정화탄이 아니면 거의 안 통함, 숨통을 끊지 못함
            amount *= MotherConfig.RESIST.get().floatValue();
            amount = Math.min(amount, Math.max(0.0F, this.getHealth() - 1.0F));
            if (this.tickCount - warnTick > 100 && src.getEntity() instanceof Player pl) {
                warnTick = this.tickCount;
                pl.displayClientMessage(Component.translatable("message.encroach.mother_resist").withStyle(net.minecraft.ChatFormatting.DARK_RED), true);
            }
            if (amount <= 0.0F) { this.playSound(SoundEvents.SLIME_BLOCK_HIT, 1.5F, 0.5F); return false; }
        }
        boolean ok = super.hurt(src, amount);
        if (ok) {
            checkPhase();
            LivingEntity att = src.getEntity() instanceof LivingEntity le && !EncroachEvents.isInfected(le) ? le : null;
            if (att != null) rally(att, false);
            if (wombHit) { addRage(); if (getState() == IDLE) anim(AN_PROTECT); }                // 알주머니를 맞음 → 감싸는 팔이 급히 끌어안음
            if (getState() == LAY && att != null && this.isAlive()) {                              // 산란 방해 → 즉시 중단, 대기 무시하고 A 로 반격
                taskPos = null; layCd = MotherConfig.LAY_COOLDOWN.get();
                this.setTarget(att);
                startA(att);
            } else if (getState() == IDLE && this.tickCount - lastHurtAnim > 12) { lastHurtAnim = this.tickCount; anim(AN_HURT); }
        }
        return ok;
    }

    /** 맞은 줄: 투사체는 진행 방향으로 몸을 꿰뚫는 선, 근접은 공격자 눈 → 시선 */
    private Vec3[] hitRay(DamageSource src) {
        Entity direct = src.getDirectEntity();
        if (direct != null && direct != src.getEntity()) {
            Vec3 v = direct.getDeltaMovement();
            Vec3 c = direct.getBoundingBox().getCenter();
            if (v.lengthSqr() < 1.0E-4) return new Vec3[]{c, c};
            Vec3 n = v.normalize();
            return new Vec3[]{c.subtract(n.scale(2.0)), c.add(n.scale(3.5))};
        }
        if (src.getEntity() instanceof LivingEntity a) {
            Vec3 eye = a.getEyePosition();
            return new Vec3[]{eye, eye.add(a.getViewVector(1.0F).scale(8.0))};
        }
        return null;
    }
    private static double segDist(Vec3 a, Vec3 b, Vec3 p) {
        Vec3 ab = b.subtract(a);
        double l2 = ab.lengthSqr();
        double t = l2 < 1.0E-8 ? 0 : Mth.clamp(p.subtract(a).dot(ab) / l2, 0, 1);
        return a.add(ab.scale(t)).distanceTo(p);
    }

    private void hitTube(int k, DamageSource src, float amount) {
        if (k < 0 || k > 3 || tubeAlive(k) < 0.5F) return;
        tubeHp[k] -= amount;
        Vec3 at = tubes[k].position();
        if (this.level() instanceof ServerLevel sl) sl.sendParticles(BLOOD, at.x, at.y + 0.4, at.z, 8, 0.2, 0.3, 0.2, 0);
        this.playSound(SoundEvents.SLIME_HURT, 1.2F, 0.6F);
        if (tubeHp[k] > 0) return;
        this.entityData.set(CUT, this.entityData.get(CUT) | (1 << k));                          // 관이 끊김
        this.playSound(ModSounds.MOTHER_HURT.get(), 3.0F, 0.7F);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(BLOOD, at.x, at.y + 0.5, at.z, 50, 0.4, 0.6, 0.4, 0);
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.NETHER_WART_BLOCK.defaultBlockState()), at.x, at.y + 0.5, at.z, 30, 0.3, 0.4, 0.3, 0.2);
        }
        if (cutCount() >= 2 && !staggeredOnce) { staggeredOnce = true; setState(STAGGER); this.playSound(SoundEvents.WARDEN_HURT, 3.0F, 0.6F); }
    }
    private void resetTubes() { for (int k = 0; k < 4; k++) tubeHp[k] = MotherConfig.TUBE_HEALTH.get().floatValue(); }

    // ---------------------------------------------------------------- 페이즈
    private void checkPhase() {
        float f = this.getHealth() / this.getMaxHealth();
        int want = f <= MotherConfig.P4.get() ? 4 : f <= MotherConfig.P3.get() ? 3 : f <= MotherConfig.P2.get() ? 2 : 1;
        if (want <= getPhase() || !this.isAlive()) return;
        this.entityData.set(PHASE, want);
        endTask();
        setState(SHIFT);
        pulse(FX_ROAR);
        bossBar.setColor(want == 2 ? BossEvent.BossBarColor.PINK : want == 3 ? BossEvent.BossBarColor.PURPLE : BossEvent.BossBarColor.RED);
        bossBar.setOverlay(want >= 4 ? BossEvent.BossBarOverlay.NOTCHED_20 : BossEvent.BossBarOverlay.NOTCHED_10);
        bossBar.setName(Component.translatable("entity.encroach.colony_mother").append(Component.translatable("boss.encroach.phase", want)));
        this.playSound(ModSounds.MOTHER_CALL.get(), 5.0F, 0.7F);
        this.playSound(SoundEvents.WARDEN_ROAR, 3.0F, 0.6F);
    }

    /** 전환: 3초 무적 포효 → 반경 8칸 충격파 → 군체 핵 조각 → 알 꼬리에서 알구더기 */
    private void shiftTick(ServerLevel sl) {
        if (stateT % 6 == 0) sl.sendParticles(ParticleTypes.CRIMSON_SPORE, this.getX(), this.getY() + 3.5, this.getZ(), 10, 1.2, 0.8, 1.2, 0.02);
        if (stateT == 25) {
            double R = MotherConfig.SHOCK_RADIUS.get();
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(R), this::isFoe)) {
                if (e.distanceTo(this) > R + 1.2) continue;
                e.hurt(this.damageSources().mobAttack(this), MotherConfig.SHOCK_DAMAGE.get().floatValue());
                Vec3 d = e.position().subtract(this.position()).multiply(1, 0, 1).normalize();
                e.push(d.x * 2.0, 0.7, d.z * 2.0); e.hurtMarked = true;
                if (e instanceof Player) e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0));
            }
            for (int k = 0; k < 5; k++) {
                double r = 1.5 + k * R / 5;
                for (int i = 0; i < 40; i++) { double a = i / 40.0 * Math.PI * 2; sl.sendParticles(BLOOD, this.getX() + Math.cos(a) * r, this.getY() + 0.3, this.getZ() + Math.sin(a) * r, 1, 0, 0.1, 0, 0); }
            }
            int shards = MotherConfig.SHIFT_SHARDS.get();
            if (shards > 0) this.spawnAtLocation(new net.minecraft.world.item.ItemStack(com.example.encroach.item.ModItems.COLONY_CORE_SHARD.get(), shards), 2.5F);
            if (getPhase() == 2) {                                                                  // 등의 새끼 4마리가 내려옴 (모델은 2페이즈부터 등이 빈 채)
                double[][] bp = {{0.25, 2.75, -0.25}, {0.625, 2.75, 0.25}, {-0.5, 2.44, -0.19}, {-0.81, 2.44, 0.25}};
                for (int k = 0; k < Math.min(4, MotherConfig.SHIFT_MAGGOTS.get()); k++) spawnMaggots(sl, 1, local(bp[k][0], bp[k][1], bp[k][2]));
            } else spawnMaggots(sl, MotherConfig.SHIFT_MAGGOTS.get(), local(-0.5, 0.9, 0));       // 그 뒤로는 알주머니에서
            LivingEntity t = this.getTarget();
            if (t != null) rally(t, true);
            int ph = getPhase();
            if (ph == 2) hatchAllEggs(sl);                                                          // 소집: 둥지의 알 전부 즉시 부화
            if (ph == 3) {                                                                          // 분노한 어미: 살 망토 아래 두 장씩 찢겨 떨어짐
                this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.4F);
                for (int s = -1; s <= 1; s += 2) {
                    Vec3 c = local(-0.5, 2.1, s * 0.8);
                    sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MUD.defaultBlockState()), c.x, c.y, c.z, 40, 0.4, 0.6, 0.4, 0.1);
                    sl.sendParticles(BLOOD, c.x, c.y, c.z, 30, 0.4, 0.6, 0.4, 0);
                }
            }
        }
        if (stateT == 40) anim(AN_RAGE);                                                            // 포효를 한 번 더 (3초 무적 동안)
        if (stateT >= 60) { setState(IDLE); aCd = Math.min(aCd, 10); if (getPhase() >= 3) setRage(Math.max(rage, MotherConfig.RAGE_P3_MIN.get())); }
    }

    // ---------------------------------------------------------------- 매 틱
    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) { clientTick(); placeParts(); return; }
        placeParts();
        if (!(this.level() instanceof ServerLevel sl) || !this.isAlive()) return;
        if (home == null) home = this.blockPosition();
        updateBossBar(sl);
        tickGait(sl);
        if (this.tickCount % 20 == 0) cacheTumors(sl);
        if (this.tickCount % 5 == 0) this.entityData.set(ZONE, isZone(this.blockPosition()));
        aCd = Math.max(0, aCd - 1); bCd = Math.max(0, bCd - 1); cCd = Math.max(0, cCd - 1); dCd = Math.max(0, dCd - 1);
        healCd = Math.max(0, healCd - 1); layCd = Math.max(0, layCd - 1); tumorCd = Math.max(0, tumorCd - 1); reviveCd = Math.max(0, reviveCd - 1);
        burrowCd = Math.max(0, burrowCd - 1); rootCd = Math.max(0, rootCd - 1); cryCd = Math.max(0, cryCd - 1);
        // 이동 속도: 지대 위 빠름 / 밖 절뚝 (3페이즈부터 안 느려짐)
        var sp = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (sp != null) sp.setBaseValue(onZone() || getPhase() >= 3 || unleashed(this.getTarget()) ? MotherConfig.SPEED_ON.get() : MotherConfig.SPEED_OFF.get());
        // 재생: 지대 위에서만
        if (this.tickCount % 20 == 0 && onZone() && getPhase() < 4) this.heal(MotherConfig.REGEN.get().floatValue());
        // 4페이즈: 종양 하나당 회복 (관 4개 다 끊기면 멈춤) · 발밑 뿌리
        if (getPhase() >= 4 && isRooted()) {
            if (this.tickCount % 20 == 0 && cutCount() < 4) this.heal(tumorCache.size() * MotherConfig.P4_HEAL_PER_TUMOR.get().floatValue());
            if (this.tickCount % MotherConfig.P4_ROOT_INTERVAL.get() == 0)
                for (Player p : sl.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(24.0), p -> !p.isSpectator() && !p.isCreative()))
                    eruptions.add(new Object[]{p.position(), this.tickCount + 20});
            if (this.tickCount % 3 == 0) for (int k = 0; k < 4; k++) if (tubeAlive(k) > 0.5F) {
                Vec3 at = tubes[k].position();
                sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ModBlocks.INFESTED_DIRT.get().defaultBlockState()), at.x, at.y + 0.05, at.z, 1, 0.3, 0.02, 0.3, 0);
            }
        }
        // 3페이즈: 10초마다 알 꼬리에서 알구더기
        if (getPhase() == 3 && ++maggotT >= MotherConfig.P3_MAGGOT_INTERVAL.get()) { maggotT = 0; spawnMaggots(sl, MotherConfig.P3_MAGGOTS.get(), local(-0.6, 0.7, 0)); }
        tickMaternal(sl);
        tickEruptions(sl);
        tickEggs(sl);
        if (this.tickCount % 20 == 0) aura(sl);
        if (this.tickCount % 40 == 0) spreadHome(sl);
        // 상대 발견: 망토를 펼치고 낮게 울음
        LivingEntity t = this.getTarget();
        if (t != null && t != hadTarget && cryCd <= 0 && getState() == IDLE) {
            cryCd = MotherConfig.CRY_INTERVAL.get(); setState(CALL); pulse(FX_SPOT); this.playSound(ModSounds.MOTHER_CALL.get(), 3.0F, 0.8F);
        }
        hadTarget = t;
        stateT++;
        switch (getState()) {
            case A -> tickA(sl, t);
            case B -> tickB(sl);
            case C -> tickC(sl, t);
            case D -> tickD(sl, t);
            case HEAL -> tickHeal(sl);
            case LAY -> tickLay(sl);
            case TUMOR -> tickTumor(sl);
            case REVIVE -> tickRevive(sl, t);
            case SHIFT -> shiftTick(sl);
            case BURROW -> tickBurrow(sl);
            case ROOTING -> { if (stateT == 18) rootIn(sl); if (stateT >= 30) setState(IDLE); }
            case STAGGER -> { if (stateT % ColonyMotherAnimations.HURT_LENGTH_TICKS == 0 && stateT > 0) anim(AN_HURT); if (stateT % 5 == 0) sl.sendParticles(BLOOD, this.getX(), this.getY() + 2.5, this.getZ(), 6, 0.8, 0.8, 0.8, 0); if (stateT >= MotherConfig.TUBE_STAGGER.get()) setState(IDLE); }
            case CALL -> { if (stateT == 10) aura(sl); if (stateT >= 40) setState(IDLE); }
            case CLIMB -> tickClimb(sl);
            case NUZZLE -> { if (stateT >= ColonyMotherAnimations.NUZZLE_LENGTH_TICKS) setState(IDLE); }
            case PROTECT -> tickProtect(sl);
            case RAGE -> tickRageRoar(sl);
            default -> {}
        }
    }

    // ================================================================ 공격 (v4) — 타격 틱에만 판정, 예비 동안 대상 쪽으로 돌다가 타격 3틱 전 방향 고정
    /** 몸 중심 기준 (오른쪽 r, 위 u, 앞 f) 칸 → 월드. 몸 방향은 yBodyRot (공격 중에는 yRot = yBodyRot = yHeadRot) */
    private Vec3 hitPoint(double r, double u, double f) {
        float yr = this.yBodyRot * Mth.DEG_TO_RAD;
        double fx = -Mth.sin(yr), fz = Mth.cos(yr);
        return new Vec3(this.getX() + fx * f - fz * r, this.getY() + u, this.getZ() + fz * f + fx * r);
    }
    /** 판정 상자: 타격점 기준 가로 반지름, 세로 아래 0.5 ~ 위 1.8칸 */
    private static AABB hitBox(Vec3 p, double r) { return new AABB(p.x - r, p.y - 0.5, p.z - r, p.x + r, p.y + 1.8, p.z + r); }
    private List<LivingEntity> foesIn(ServerLevel sl, AABB box) { return sl.getEntitiesOfClass(LivingEntity.class, box.inflate(0.5), e -> isFoe(e) && e.getBoundingBox().intersects(box)); }
    private void debugBox(ServerLevel sl, AABB b) {
        if (!MotherConfig.DEBUG_HITBOX.get()) return;
        for (double y = b.minY; y <= b.maxY + 0.01; y += 0.46) {
            for (double x = b.minX; x <= b.maxX + 0.01; x += 0.4) { sl.sendParticles(YELLOW, x, y, b.minZ, 1, 0, 0, 0, 0); sl.sendParticles(YELLOW, x, y, b.maxZ, 1, 0, 0, 0, 0); }
            for (double z = b.minZ; z <= b.maxZ + 0.01; z += 0.4) { sl.sendParticles(YELLOW, b.minX, y, z, 1, 0, 0, 0, 0); sl.sendParticles(YELLOW, b.maxX, y, z, 1, 0, 0, 0, 0); }
        }
    }
    private void lockFace() { this.yBodyRot = this.getYRot(); this.yHeadRot = this.getYRot(); this.yBodyRotO = this.getYRot(); }
    private static double hdist(Entity a, Entity b) { double dx = a.getX() - b.getX(), dz = a.getZ() - b.getZ(); return Math.sqrt(dx * dx + dz * dz); }

    // ---------------------------------------------------------------- A: 앞손(사람 손) 내려찍기 28틱, 16틱 타격 · 3페이즈·모성 분노는 반대 손으로 한 번 더
    private void startA(LivingEntity t) {
        Vec3 to = t.position().subtract(this.position());
        float yr = this.getYRot() * Mth.DEG_TO_RAD;
        double right = to.x * -Mth.cos(yr) + to.z * -Mth.sin(yr);
        aLeft = right < 0;                                                                         // 대상이 있는 쪽 앞손
        aDouble = getPhase() >= 3 || rage > 0;
        swingHit.clear();
        aCd = MotherConfig.A_COOLDOWN.get();
        this.getNavigation().stop();
        setState(A);
        this.playSound(ModSounds.MOTHER_SCYTHE.get(), 2.0F, 0.9F);
    }
    private void tickA(ServerLevel sl, LivingEntity t) {
        int second = MotherConfig.A_SECOND.get();
        boolean two = aDouble && stateT >= second;
        int st = two ? stateT - second : stateT;                                                  // 지금 휘두르는 손의 타이머
        int hit = ColonyMotherAnimations.ATTACK_A_HIT_TICK;
        if (aDouble && stateT == second) { aLeft = !aLeft; swingHit.clear(); anim(aLeft ? AN_AL : AN_A); this.playSound(ModSounds.MOTHER_SCYTHE.get(), 1.8F, 1.1F); }
        if (t != null && t.isAlive() && st < hit - 3) faceTo(t.position(), 10);
        lockFace();
        if (st < hit - 3 && st % 3 == 0 && MotherConfig.TELEGRAPH.get()) cone(sl, MotherConfig.A_WARN_LEN.get(), MotherConfig.A_ANGLE.get());
        if (st == hit) {
            this.playSound(SoundEvents.RAVAGER_ATTACK, 2.0F, 0.6F);
            double side = aLeft ? -MotherConfig.A_SIDE.get() : MotherConfig.A_SIDE.get();
            Vec3 c = hitPoint(side, MotherConfig.A_UP.get(), MotherConfig.A_FORWARD.get());
            AABB box = hitBox(c, MotherConfig.A_RADIUS.get());
            float dmg = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
            for (LivingEntity e : foesIn(sl, box)) {
                if (!swingHit.add(e.getId())) continue;
                if (two) e.invulnerableTime = 0;                                                    // 2타째는 무적 시간에 막히지 않게
                if (!e.hurt(this.damageSources().mobAttack(this), dmg)) continue;
                for (int i = 0; i < MotherConfig.A_INFECT.get(); i++) MyceliumEffect.stack(e);
                bleed(sl, e, 14);
            }
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, sl.getBlockState(BlockPos.containing(c).below())), c.x, c.y + 0.1, c.z, 20, 0.5, 0.05, 0.5, 0.1);
            debugBox(sl, box);
        }
        int end = aDouble ? second + ColonyMotherAnimations.ATTACK_A_LEFT_LENGTH_TICKS : ColonyMotherAnimations.ATTACK_A_LENGTH_TICKS;
        if (stateT >= end) setState(IDLE);
    }

    // ---------------------------------------------------------------- B: 몸통·꼬리 휩쓸기 30틱, 19틱 타격 (몸 중심 원 3칸)
    private void startB() {
        swingHit.clear();
        this.getNavigation().stop(); bCd = MotherConfig.B_COOLDOWN.get();
        setState(B);
        this.playSound(ModSounds.MOTHER_TAIL.get(), 1.5F, 1.2F);
    }
    private void tickB(ServerLevel sl) {
        double R = MotherConfig.B_RADIUS.get();
        int hit = ColonyMotherAnimations.ATTACK_B_HIT_TICK;
        lockFace();
        if (stateT < hit && stateT % 3 == 0 && MotherConfig.TELEGRAPH.get()) ring(sl, this.position(), R);
        if (stateT == hit) {
            this.playSound(ModSounds.MOTHER_TAIL.get(), 2.2F, 0.8F);
            Vec3 c = this.position();
            AABB box = hitBox(c, R);
            for (LivingEntity e : foesIn(sl, box)) {
                Vec3 to = e.position().subtract(c).multiply(1, 0, 1);
                if (to.length() > R + e.getBbWidth() * 0.5 || !swingHit.add(e.getId())) continue;    // 원 안만
                if (!e.hurt(this.damageSources().mobAttack(this), MotherConfig.B_DAMAGE.get().floatValue())) continue;
                Vec3 k = to.lengthSqr() > 1.0E-4 ? to.normalize() : forward();
                double s = MotherConfig.B_KNOCK.get();
                e.push(k.x * s, 0.55, k.z * s); e.hurtMarked = true;
                bleed(sl, e, 8);
            }
            for (int i = 0; i < 36; i++) { double a = i / 36.0 * Math.PI * 2; sl.sendParticles(ParticleTypes.CLOUD, c.x + Math.cos(a) * R * 0.8, c.y + 0.3, c.z + Math.sin(a) * R * 0.8, 1, 0, 0.05, 0, 0.02); }
            debugBox(sl, box);
        }
        if (stateT >= ColonyMotherAnimations.ATTACK_B_LENGTH_TICKS) setState(IDLE);
    }

    // ---------------------------------------------------------------- C: 뼈 바늘 30틱, 16틱 발사 (발사점 ±0.38·위 2.91·앞 0.63) · 3페이즈는 두 번 연속
    private void startC(LivingEntity t) {
        cRound = 0; quillAim = t.position();
        this.getNavigation().stop(); cCd = MotherConfig.C_COOLDOWN.get();
        setState(C);
    }
    private void tickC(ServerLevel sl, LivingEntity t) {
        int len = ColonyMotherAnimations.ATTACK_C_LENGTH_TICKS, hit = ColonyMotherAnimations.ATTACK_C_HIT_TICK;
        int st = stateT - cRound * len;
        if (t != null && t.isAlive() && st < hit - 3) { faceTo(t.position(), 10); quillAim = t.position(); }
        lockFace();
        if (quillAim != null && st < hit && st % 3 == 0 && MotherConfig.TELEGRAPH.get()) ring(sl, quillAim, 1.6);
        if (st == hit) fireQuills(sl);
        if (st >= len) {
            if (getPhase() >= 3 && cRound == 0) { cRound = 1; anim(AN_C); }                         // 3페이즈: 바늘 2연속
            else setState(IDLE);
        }
    }
    private void fireQuills(ServerLevel sl) {
        if (quillAim == null) return;
        this.playSound(ModSounds.MOTHER_QUILLS.get(), 2.2F, 1.0F);
        int n = MotherConfig.C_COUNT.get();
        double spread = Math.toRadians(MotherConfig.C_SPREAD.get()), sp = MotherConfig.C_SPEED.get();
        int k = 0;
        for (int i = 0; i < n; i++) {
            int s = (i % 2 == 0) ? 1 : -1;                                                        // 좌우 뼈 바늘 다발에서 번갈아
            Vec3 from = hitPoint(s * 0.38, 2.91, 0.63);
            Vec3 aim = quillAim.add(0, 1.0, 0).subtract(from);
            double dist = aim.horizontalDistance();
            double a = n == 1 ? 0 : -spread + 2 * spread * (k++) / (n - 1) + (this.random.nextDouble() - 0.5) * 0.05;   // ±20° 부채꼴
            Vec3 dir = new Vec3(aim.x * Math.cos(a) - aim.z * Math.sin(a), aim.y + dist * 0.012, aim.x * Math.sin(a) + aim.z * Math.cos(a)).normalize();
            SpineDartEntity dart = SpineDartEntity.shoot(sl, this, from, dir.scale(sp));
            dart.damage = MotherConfig.C_DAMAGE.get().floatValue(); dart.poison = MotherConfig.C_POISON.get(); dart.infectChance = 0.1F;
            dart.setDeltaMovement(dir.scale(sp));
            sl.addFreshEntity(dart);
        }
        Vec3 b = hitPoint(0, 2.91, 0.63);
        sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState()), b.x, b.y, b.z, 12, 0.4, 0.3, 0.4, 0.1);
    }

    // ---------------------------------------------------------------- D: 주입 침 26틱, 15틱 타격 — 침 끝(앞 3.83·위 1.34)에서 몸 중심 기준 앞 7칸까지 선분, 첫 대상 하나
    private Vec3 stabDir;
    private void startD() {
        swingHit.clear(); stabDir = null;
        this.getNavigation().stop(); dCd = MotherConfig.D_COOLDOWN.get();
        setState(D);
        this.playSound(ModSounds.MOTHER_STAB.get(), 1.2F, 1.4F);
    }
    private void tickD(ServerLevel sl, LivingEntity t) {
        int hit = ColonyMotherAnimations.ATTACK_D_HIT_TICK;
        Vec3 tip = hitPoint(0, 1.34, 3.83);
        if (t != null && t.isAlive() && stateT < hit - 3) faceTo(t.position(), 10);
        lockFace();
        if (stateT < hit - 3 || stabDir == null) {                                               // 방향 고정 전까지 대상 가슴 높이를 겨눔 (가로는 몸 방향)
            double L = MotherConfig.D_REACH.get() - 3.83;
            double dy = t != null ? Mth.clamp((t.getY() + t.getBbHeight() * 0.55) - tip.y, -2.0, 2.0) : 0;
            stabDir = forward().scale(Math.max(0.5, L)).add(0, dy, 0);
        }
        Vec3 end = tip.add(stabDir);
        if (stateT < hit && stateT % 2 == 0 && MotherConfig.TELEGRAPH.get())
            for (double s = 0; s <= 1.0001; s += 0.12) { Vec3 q = tip.lerp(end, s); sl.sendParticles(WARN, q.x, this.getY() + 0.12, q.z, 1, 0, 0, 0, 0); }
        if (stateT == hit) {
            this.playSound(ModSounds.MOTHER_STAB.get(), 2.0F, 1.0F);
            double R = MotherConfig.D_RADIUS.get();
            LivingEntity first = null; double best = Double.MAX_VALUE;
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(tip, end).inflate(R + 1.8), this::isFoe)) {
                AABB bb = e.getBoundingBox().inflate(R, R + 0.3, R);
                java.util.Optional<Vec3> at = bb.clip(tip, end);
                double d = bb.contains(tip) ? 0 : at.map(v -> v.distanceToSqr(tip)).orElse(Double.MAX_VALUE);
                if (d < best) { best = d; first = e; }
            }
            if (first != null && first.hurt(this.damageSources().mobAttack(this), MotherConfig.D_DAMAGE.get().floatValue())) {
                for (int i = 0; i < MotherConfig.D_INFECT.get(); i++) MyceliumEffect.stack(first);
                int n = MotherConfig.D_NAUSEA.get(); if (n > 0) first.addEffect(new MobEffectInstance(MobEffects.CONFUSION, n, 0));
                bleed(sl, first, 10);
            }
            for (double s = 0; s <= 1.0001; s += 0.1) { Vec3 q = tip.lerp(end, s); sl.sendParticles(YELLOW, q.x, q.y, q.z, 1, 0.03, 0.03, 0.03, 0); }
            if (MotherConfig.DEBUG_HITBOX.get()) for (double s = 0; s <= 1.0001; s += 0.05) { Vec3 q = tip.lerp(end, s); sl.sendParticles(YELLOW, q.x, q.y + R, q.z, 1, 0, 0, 0, 0); sl.sendParticles(YELLOW, q.x, q.y - R, q.z, 1, 0, 0, 0, 0); }
        }
        if (stateT >= ColonyMotherAnimations.ATTACK_D_LENGTH_TICKS) { setState(IDLE); stabDir = null; }
    }

    // ---------------------------------------------------------------- 치유 주입 (2초 제자리 고정, 주입 침을 맞히면 중단)
    private void tickHeal(ServerLevel sl) {
        LivingEntity h = healTarget;
        if (h == null || !h.isAlive() || h.distanceTo(this) > 6) { interruptHeal(); return; }
        faceTo(h.position(), 6);
        h.setDeltaMovement(0, h.getDeltaMovement().y, 0);
        if (stateT % 3 == 0) {                                                                   // 노란 체액이 관을 따라 흘러 들어감
            Vec3 a = local(3.4, 1.7, 0), b = h.position().add(0, h.getBbHeight() * 0.6, 0);
            for (int i = 0; i <= 6; i++) { Vec3 q = a.lerp(b, i / 6.0); sl.sendParticles(YELLOW, q.x, q.y, q.z, 1, 0.02, 0.02, 0.02, 0); }
        }
        if (stateT % 10 == 0) this.playSound(ModSounds.MOTHER_INJECT.get(), 1.2F, 0.9F + this.random.nextFloat() * 0.2F);
        if (stateT >= MotherConfig.HEAL_TIME.get()) {
            h.heal(h.getMaxHealth() * MotherConfig.HEAL_AMOUNT.get().floatValue());
            int r = MotherConfig.HEAL_REGEN.get(); if (r > 0) h.addEffect(new MobEffectInstance(MobEffects.REGENERATION, r, 1));
            sl.sendParticles(ParticleTypes.HEART, h.getX(), h.getY() + h.getBbHeight() + 0.3, h.getZ(), 3, 0.3, 0.2, 0.3, 0);
            healTarget = null; healCd = MotherConfig.HEAL_COOLDOWN.get(); setState(IDLE);
        }
    }
    private void interruptHeal() {
        if (getState() != HEAL) return;
        healTarget = null; healCd = MotherConfig.HEAL_COOLDOWN.get() / 2; setState(IDLE);
        this.playSound(ModSounds.MOTHER_HURT.get(), 2.0F, 1.3F);
    }

    // ---------------------------------------------------------------- 산란 주입 (1.5초, 그 알이 15초 뒤 부화) · 알이 모자라면 새로 낳음
    private void tickLay(ServerLevel sl) {
        BlockPos p = taskPos;
        if (p == null) { setState(IDLE); return; }
        faceAway(Vec3.atCenterOf(p));
        Vec3 tip = local(-2.2, 0.2, 0);                                                      // 산란관 (꼬리 끝을 낮춰 꽂음)
        if (stateT % 3 == 0) sl.sendParticles(ParticleTypes.ITEM_SLIME, tip.x, tip.y, tip.z, 2, 0.1, 0.1, 0.1, 0.02);
        if (stateT == MotherConfig.LAY_TIME.get() / 2) {
            BlockState s = sl.getBlockState(p);
            if (!(s.getBlock() instanceof InfestedEggBlock)) {                                       // 새 알을 낳음
                BlockState egg = ModBlocks.INFESTED_EGG.get().defaultBlockState();
                if (s.isAir() && egg.canSurvive(sl, p)) sl.setBlockAndUpdate(p, egg); else p = null;
            }
            if (p != null) {
                eggs.add(new long[]{p.asLong(), sl.getGameTime() + MotherConfig.LAY_HATCH.get()});
                Vec3 c = Vec3.atCenterOf(p);
                for (int i = 0; i <= 8; i++) { Vec3 q = tip.lerp(c, i / 8.0); sl.sendParticles(YELLOW, q.x, q.y, q.z, 1, 0.03, 0.03, 0.03, 0); }
                sl.playSound(null, p, SoundEvents.TURTLE_LAY_EGG, this.getSoundSource(), 1.4F, 0.5F);
                this.playSound(ModSounds.MOTHER_LAY.get(), 2.0F, 1.0F);
            }
        }
        if (stateT >= MotherConfig.LAY_TIME.get()) { taskPos = null; layCd = MotherConfig.LAY_COOLDOWN.get(); setState(IDLE); }
    }
    private void tickEggs(ServerLevel sl) {
        if (eggs.isEmpty() || this.tickCount % 10 != 0) return;
        long now = sl.getGameTime();
        eggs.removeIf(e -> {
            BlockPos p = BlockPos.of(e[0]);
            BlockState s = sl.getBlockState(p);
            if (!(s.getBlock() instanceof InfestedEggBlock)) return true;
            if (now % 40 == 0) sl.sendParticles(YELLOW, p.getX() + 0.5, p.getY() + 0.6, p.getZ() + 0.5, 2, 0.15, 0.15, 0.15, 0);
            if (now < e[1]) return false;
            if (s.getValue(InfestedEggBlock.STAGE) < 3) ((InfestedEggBlock) s.getBlock()).burst(sl, p, s);
            return true;
        });
    }
    private void hatchAllEggs(ServerLevel sl) {
        if (home == null) return;
        BlockPos.betweenClosedStream(home.offset(-NEST_R, -6, -NEST_R), home.offset(NEST_R, 6, NEST_R)).forEach(p -> {
            BlockState s = sl.getBlockState(p);
            if (s.getBlock() instanceof InfestedEggBlock egg && s.getValue(InfestedEggBlock.STAGE) < 3) egg.burst(sl, p.immutable(), s);
        });
        eggs.clear();
    }

    // ---------------------------------------------------------------- 잠식 종양 심기 (1초)
    private void tickTumor(ServerLevel sl) {
        if (taskPos != null) faceAway(Vec3.atCenterOf(taskPos));
        if (stateT == 1) pulse(FX_PLANT);
        if (stateT == 14) {
            Vec3 tip = local(-2.4, 0, 0);
            BlockPos at = sl.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(tip));
            EncroachTumorEntity tu = ModEntities.ENCROACH_TUMOR.get().create(sl);
            if (tu != null && tumorCache.size() < MotherConfig.TUMOR_MAX.get()) {
                tu.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, this.random.nextFloat() * 360, 0);
                tu.setOwner(this.getUUID());
                sl.addFreshEntity(tu); tumorCache.add(tu);
                sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ModBlocks.INFESTED_DIRT.get().defaultBlockState()), at.getX() + 0.5, at.getY() + 0.2, at.getZ() + 0.5, 30, 0.4, 0.2, 0.4, 0.1);
                this.playSound(ModSounds.MOTHER_PLANT.get(), 1.8F, 1.0F);
            }
        }
        if (stateT >= 20) { taskPos = null; tumorCd = MotherConfig.TUMOR_COOLDOWN.get(); setState(IDLE); }
    }

    // ---------------------------------------------------------------- 재탄생 (손 팔로 시체를 들고 주입 침을 꽂음)
    private void tickRevive(ServerLevel sl, LivingEntity t) {
        CorpseEntity c = reviving;
        boolean threatened = t != null && t.distanceTo(this) < 6.0;
        if (c != null && c.isAlive()) c.reserve(this);                                      // Q-020 어머니가 가장 먼저
        if (c == null || !c.isAlive() || !c.revivableBy(this) || stateT > CorpseEntity.REVIVE_TICKS + 60 || threatened) {
            reviving = null; reviveCd = 80; setState(IDLE); return;
        }
        faceTo(c.position(), 6);
        if (stateT % 2 == 0) {
            Vec3 a = local(3.4, 1.7, 0), b = c.position().add(0, 0.3, 0);
            for (int i = 0; i <= 8; i++) { if (this.random.nextBoolean()) continue; Vec3 q = a.lerp(b, i / 8.0); sl.sendParticles(BLOOD, q.x, q.y, q.z, 1, 0.03, 0.03, 0.03, 0); }
        }
        if (c.feed(sl)) { reviving = null; reviveCd = MotherConfig.REVIVE_COOLDOWN.get(); setState(IDLE); }
    }

    // ---------------------------------------------------------------- 종양 잠행 (2페이즈~): 가라앉음 → 상대와 가장 가까운 다른 종양에서 솟아오름
    private void tickBurrow(ServerLevel sl) {
        if (stateT % 3 == 0 && stateT < 22)
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ModBlocks.INFESTED_DIRT.get().defaultBlockState()), this.getX(), this.getY() + 0.2, this.getZ(), 20, 1.2, 0.1, 1.2, 0.1);
        if (stateT == 20 && burrowTo != null) {
            this.teleportTo(burrowTo.getX() + 0.5, burrowTo.getY(), burrowTo.getZ() + 0.5);
            for (EncroachTumorEntity tu : tumorCache) if (tu.blockPosition().closerThan(burrowTo, 3)) tu.emerge();
            this.playSound(ModSounds.MOTHER_BURROW.get(), 2.5F, 0.8F);
        }
        if (stateT > 26 && stateT < 40 && stateT % 3 == 0)
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ModBlocks.INFESTED_DIRT.get().defaultBlockState()), this.getX(), this.getY() + 0.2, this.getZ(), 15, 1.0, 0.1, 1.0, 0.1);
        if (stateT == 40) {                                                                          // 솟아오름: 주변 피해
            double R = MotherConfig.BURROW_RADIUS.get();
            this.playSound(SoundEvents.ROOTED_DIRT_BREAK, 2.5F, 0.5F);
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ModBlocks.INFESTED_DIRT.get().defaultBlockState()), this.getX(), this.getY() + 0.5, this.getZ(), 80, R * 0.5, 0.5, R * 0.5, 0.3);
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(R, 1, R), this::isFoe)) {
                if (e.distanceTo(this) > R + 1.5) continue;
                if (e.hurt(this.damageSources().mobAttack(this), MotherConfig.BURROW_DAMAGE.get().floatValue())) {
                    Vec3 k = e.position().subtract(this.position()).multiply(1, 0, 1).normalize();
                    e.push(k.x * 0.8, 0.6, k.z * 0.8); e.hurtMarked = true;
                }
            }
        }
        if (stateT >= 60) { burrowTo = null; burrowCd = MotherConfig.BURROW_COOLDOWN.get(); setState(IDLE); }
    }

    // ---------------------------------------------------------------- 4페이즈: 탯줄 관을 땅에 꽂음
    private void rootIn(ServerLevel sl) {
        this.entityData.set(ROOTED, true);
        resetTubes(); this.entityData.set(CUT, 0); staggeredOnce = false;
        this.playSound(SoundEvents.ROOTED_DIRT_BREAK, 3.0F, 0.4F);
        this.playSound(ModSounds.MOTHER_CALL.get(), 4.0F, 0.6F);
        for (MotherPart t : tubes) {
            Vec3 at = t.position();
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ModBlocks.INFESTED_DIRT.get().defaultBlockState()), at.x, at.y + 0.1, at.z, 30, 0.3, 0.1, 0.3, 0.15);
            Infestation.seed(sl, BlockPos.containing(at).below(), 3, this.random);
        }
    }

    // ---------------------------------------------------------------- 뿌리 (4페이즈 발밑)
    private void tickEruptions(ServerLevel sl) {
        eruptions.removeIf(o -> {
            Vec3 at = (Vec3) o[0]; int when = (int) o[1];
            if (this.tickCount < when) {
                if (this.tickCount % 2 == 0) {                                                        // 예비: 땅이 갈라짐 (1초)
                    sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ModBlocks.INFESTED_DIRT.get().defaultBlockState()), at.x, at.y + 0.1, at.z, 4, 0.8, 0.05, 0.8, 0.05);
                    sl.sendParticles(WARN, at.x, at.y + 0.15, at.z, 3, 0.7, 0.02, 0.7, 0);
                }
                return false;
            }
            sl.playSound(null, BlockPos.containing(at), SoundEvents.EVOKER_FANGS_ATTACK, this.getSoundSource(), 2.0F, 0.5F);
            for (int i = 0; i < 7; i++) {
                double a = i / 7.0 * Math.PI * 2, r = i == 0 ? 0 : 1.0;
                for (int h = 0; h < 6; h++)
                    sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.NETHER_WART_BLOCK.defaultBlockState()), at.x + Math.cos(a) * r, at.y + h * 0.4, at.z + Math.sin(a) * r, 3, 0.1, 0.1, 0.1, 0.05);
            }
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(1.8, 2.0, 1.8), this::isFoe)) {
                if (e.hurt(this.damageSources().mobAttack(this), MotherConfig.P4_ROOT_DAMAGE.get().floatValue())) {
                    e.setDeltaMovement(e.getDeltaMovement().add(0, 0.85, 0)); e.hurtMarked = true;
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
                }
            }
            return true;
        });
    }


    // ================================================================ 모성 본능
    /** 새끼: 태그 encroach:colony_brood */
    public static boolean isBrood(Entity e) { return e != null && e.getType().is(ModTags.COLONY_BROOD); }
    /** 이 표적은 감염 지대 밖까지 쫓아감 (새끼를 친 자 · 원한 표식) */
    boolean unleashed(LivingEntity t) { return t != null && (t == retaliate || hasGrudge(t)); }
    private boolean hasGrudge(LivingEntity t) {
        Long until = grudge.get(t.getUUID());
        return until != null && until > this.level().getGameTime();
    }
    private LivingEntity weakBrood(ServerLevel sl) {
        double R = MotherConfig.PROTECT_RANGE.get();
        LivingEntity best = null; float worst = 2;
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(R), e -> e.isAlive() && isBrood(e) && hdist(this, e) <= R + 1.5
                && e.getHealth() <= e.getMaxHealth() * MotherConfig.PROTECT_BELOW.get())) {
            float f = e.getHealth() / e.getMaxHealth();
            if (f < worst) { worst = f; best = e; }
        }
        return best;
    }
    /** 새끼를 친 자 → 즉시 최우선 표적 */
    void retaliate(LivingEntity att) {
        if (att == null || !isFoe(att) || !this.isAlive()) return;
        retaliate = att; retaliateT = MotherConfig.RETALIATE_TICKS.get();
        this.setTarget(att);
        rally(att, false);
    }
    void addRage() {
        int max = MotherConfig.RAGE_MAX.get();
        boolean wasMax = rage >= max;
        setRage(rage + 1);
        rageT = MotherConfig.RAGE_TICKS.get();
        if (!wasMax && rage >= max) rageRoarPending = true;                                         // 5스택 순간 포효
    }
    private void setRage(int n) {
        rage = Mth.clamp(n, 0, MotherConfig.RAGE_MAX.get());
        var atk = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (atk != null) { atk.removeModifier(RAGE_ATK); if (rage > 0) atk.addTransientModifier(new AttributeModifier(RAGE_ATK, rage * MotherConfig.RAGE_ATTACK.get(), AttributeModifier.Operation.ADD_MULTIPLIED_BASE)); }
        var spd = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (spd != null) { spd.removeModifier(RAGE_SPD); if (rage > 0) spd.addTransientModifier(new AttributeModifier(RAGE_SPD, rage * MotherConfig.RAGE_SPEED.get(), AttributeModifier.Operation.ADD_MULTIPLIED_BASE)); }
    }
    public int getRage() { return rage; }

    private void tickMaternal(ServerLevel sl) {
        protectCd = Math.max(0, protectCd - 1);
        // 모성 분노: 30초 유지 (3페이즈부터 최소 3스택 고정)
        int floor = getPhase() >= 3 ? MotherConfig.RAGE_P3_MIN.get() : 0;
        if (rageT > 0 && --rageT == 0) setRage(floor);
        if (rage < floor) setRage(floor);
        if (rage > 0 && this.tickCount % 8 == 0) sl.sendParticles(ParticleTypes.ANGRY_VILLAGER, this.getX(), this.getY() + 3.3, this.getZ(), 1, 0.6, 0.2, 0.6, 0);
        if (rageRoarPending && getState() == IDLE) { rageRoarPending = false; this.getNavigation().stop(); setState(RAGE); }
        // 보복 표적
        if (retaliate != null) {
            if (!retaliate.isAlive() || --retaliateT <= 0 || retaliate.distanceToSqr(this) > 96 * 96) retaliate = null;
            else if (this.getTarget() != retaliate && getState() == IDLE) this.setTarget(retaliate);
        }
        // 원한 표식: 머리 위 붉은 입자, 어머니가 끝까지 추적
        if (!grudge.isEmpty() && this.tickCount % 10 == 0) {
            long now = sl.getGameTime();
            grudge.values().removeIf(u -> u <= now);
            for (ServerPlayer p : sl.players()) {
                if (!hasGrudge(p) || p.distanceToSqr(this) > 96 * 96) continue;
                sl.sendParticles(WARN, p.getX(), p.getY() + p.getBbHeight() + 0.5, p.getZ(), 4, 0.2, 0.1, 0.2, 0);
                if (retaliate == null && this.getTarget() != p && isFoe(p) && getState() == IDLE) this.setTarget(p);
            }
        }
    }

    /** 감싸기: 앞몸·뒷몸을 낮추고 다리를 벌려 새끼 위를 덮음. 그 새끼는 무적, 대신 어머니가 맞음 */
    private void tickProtect(ServerLevel sl) {
        LivingEntity b = protecting;
        if (b == null || !b.isAlive()) { setState(IDLE); return; }
        this.getNavigation().stop();
        b.setDeltaMovement(0, Math.min(0, b.getDeltaMovement().y), 0);
        if (b instanceof Mob bm) bm.getNavigation().stop();
        if (stateT % 10 == 0) sl.sendParticles(ParticleTypes.ITEM_SLIME, b.getX(), b.getY() + 0.3, b.getZ(), 3, 0.3, 0.1, 0.3, 0.02);
        if (stateT >= MotherConfig.PROTECT_TICKS.get()) setState(IDLE);
    }
    boolean shields(LivingEntity b) { return getState() == PROTECT && protecting == b; }

    /** 모성 분노 5스택 포효: 머리를 들고 턱을 최대로 · 왕좌 혈관 곤두섬 → 주변 새끼 전부 무료 치유 주입 1회 */
    private void tickRageRoar(ServerLevel sl) {
        this.getNavigation().stop();
        if (stateT == 1) { this.playSound(SoundEvents.WARDEN_ROAR, 3.0F, 0.8F); this.playSound(ModSounds.MOTHER_CALL.get(), 4.0F, 0.6F); }
        if (stateT == 12) {
            double R = MotherConfig.RAGE_RADIUS.get();
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(R), e -> e.isAlive() && isBrood(e))) {
                e.heal(e.getMaxHealth() * MotherConfig.HEAL_AMOUNT.get().floatValue());
                int r = MotherConfig.HEAL_REGEN.get(); if (r > 0) e.addEffect(new MobEffectInstance(MobEffects.REGENERATION, r, 1));
                sl.sendParticles(YELLOW, e.getX(), e.getY() + e.getBbHeight() * 0.6, e.getZ(), 8, 0.2, 0.2, 0.2, 0);
            }
            aura(sl);
        }
        if (stateT % 4 == 0) sl.sendParticles(ParticleTypes.CRIMSON_SPORE, this.getX(), this.getY() + 2.6, this.getZ(), 6, 1.0, 0.6, 1.0, 0.02);
        if (stateT >= ColonyMotherAnimations.RAGE_ROAR_LENGTH_TICKS) setState(IDLE);
    }

    /** 근처 어머니들 (모성 본능 이벤트용) */
    private static List<ColonyMotherEntity> mothersNear(Entity e, double r) {
        return e.level().getEntitiesOfClass(ColonyMotherEntity.class, e.getBoundingBox().inflate(r), ColonyMotherEntity::isAlive);
    }
    /** 새끼가 맞으려 함: 감싸는 중이면 막고 어머니가 대신 맞음 · 공격자를 보복 표적으로 */
    public static void onIncomingDamage(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent e) {
        LivingEntity b = e.getEntity();
        if (b.level().isClientSide || !isBrood(b)) return;
        LivingEntity att = e.getSource().getEntity() instanceof LivingEntity le && !EncroachEvents.isInfected(le) ? le : null;
        for (ColonyMotherEntity m : mothersNear(b, MotherConfig.BROOD_RANGE.get())) {
            if (m.shields(b)) {
                e.setCanceled(true);
                m.hurt(e.getSource(), e.getAmount());
            }
            if (att != null) m.retaliate(att);
        }
    }
    /** 새끼가 죽음 → 모성 분노 */
    public static void onDeath(net.neoforged.neoforge.event.entity.living.LivingDeathEvent e) {
        LivingEntity b = e.getEntity();
        if (b.level().isClientSide || !isBrood(b)) return;
        for (ColonyMotherEntity m : mothersNear(b, MotherConfig.RAGE_RADIUS.get())) m.addRage();
    }
    /** 둥지의 알이 부서짐 → 모성 분노 · 알을 여러 개 부순 플레이어에게 원한 표식 */
    public static void onBlockBreak(net.neoforged.neoforge.event.level.BlockEvent.BreakEvent e) {
        if (!(e.getState().getBlock() instanceof InfestedEggBlock) || !(e.getLevel() instanceof ServerLevel sl)) return;
        Vec3 at = Vec3.atCenterOf(e.getPos());
        for (ColonyMotherEntity m : sl.getEntitiesOfClass(ColonyMotherEntity.class, new AABB(at, at).inflate(MotherConfig.RAGE_RADIUS.get()), ColonyMotherEntity::isAlive)) {
            m.addRage();
            Player p = e.getPlayer();
            if (p == null || p.isCreative() || p.isSpectator()) continue;
            int n = m.eggKills.merge(p.getUUID(), 1, Integer::sum);
            if (n >= MotherConfig.GRUDGE_EGGS.get()) {
                m.grudge.put(p.getUUID(), sl.getGameTime() + MotherConfig.GRUDGE_TICKS.get());
                p.displayClientMessage(Component.translatable("message.encroach.mother_grudge").withStyle(net.minecraft.ChatFormatting.DARK_RED), true);
                m.retaliate(p);
            }
        }
    }
    /** 원한 표식이 붙은 플레이어 (다른 감염체도 우선 노림) */
    public static boolean grudged(ServerLevel sl, Player p) {
        for (ColonyMotherEntity m : sl.getEntitiesOfClass(ColonyMotherEntity.class, p.getBoundingBox().inflate(96), ColonyMotherEntity::isAlive))
            if (m.hasGrudge(p)) return true;
        return false;
    }

    // ---------------------------------------------------------------- 오라 · 확산 · 도움
    private void aura(ServerLevel sl) {
        LivingEntity t = this.getTarget();
        double R = MotherConfig.AURA_RADIUS.get();
        int spd = MotherConfig.AURA_SPEED.get() + (getPhase() >= 2 ? 1 : 0), str = MotherConfig.AURA_STRENGTH.get();
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(R), e -> e != this && EncroachEvents.isInfected(e) && !(e instanceof EncroachTumorEntity))) {
            if (spd > 0) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 50, spd - 1, true, false));
            if (str > 0) e.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 50, str - 1, true, false));
            if (t != null && e instanceof Mob m && m.getTarget() == null) m.setTarget(t);
        }
        if (!grudge.isEmpty()) for (ServerPlayer p : sl.players()) {                               // 원한 표식: 오라 안 감염체가 우선 노림
            if (!hasGrudge(p) || p.distanceToSqr(this) > (R + 16) * (R + 16) || !isFoe(p)) continue;
            for (Mob e : sl.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(R), e -> e != this && EncroachEvents.isInfected(e) && !(e instanceof EncroachTumorEntity)))
                if (e.getTarget() != p) e.setTarget(p);
        }
    }
    private void rally(LivingEntity enemy, boolean strong) {
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(COMMAND_RADIUS + 8), e -> e != this && EncroachEvents.isInfected(e))) {
            if (e instanceof Mob m && !(e instanceof EncroachTumorEntity)) m.setTarget(enemy);
            if (strong) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 1));
        }
    }
    private void spreadHome(ServerLevel sl) {
        if (home == null || !EncroachConfig.SPREAD_ENABLED.get()) return;
        int R = MotherConfig.SPREAD.get();
        if (R <= 0) return;
        for (int i = 0; i < 3; i++) {
            BlockPos p = sl.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, home.offset(this.random.nextInt(R * 2 + 1) - R, 0, this.random.nextInt(R * 2 + 1) - R)).below();
            if (Infestation.tryConvert(sl, p, this.random) && this.random.nextInt(3) == 0) Infestation.decorate(sl, p.above(), this.random);
        }
    }
    private void spawnMaggots(ServerLevel sl, int n, Vec3 at) {
        Player near = sl.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 32, true);
        for (int i = 0; i < n; i++) {
            Mob m = ModEntities.BROOD_MAGGOT.get().create(sl);
            if (m == null) break;
            m.moveTo(at.x, at.y, at.z, this.random.nextFloat() * 360, 0);
            m.finalizeSpawn(sl, sl.getCurrentDifficultyAt(this.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
            m.setDeltaMovement((this.random.nextDouble() - 0.5) * 0.7, 0.4, (this.random.nextDouble() - 0.5) * 0.7);
            sl.addFreshEntity(m);
            if (near != null && !near.isCreative() && !near.isSpectator()) m.setTarget(near);
        }
        sl.sendParticles(ParticleTypes.ITEM_SLIME, at.x, at.y, at.z, 10 + n * 3, 0.3, 0.2, 0.3, 0.1);
    }

    // ---------------------------------------------------------------- 도우미
    Vec3 local(double f, double u, double r) {
        float yr = (this.level().isClientSide ? this.yBodyRot : this.getYRot()) * Mth.DEG_TO_RAD;
        double fx = -Mth.sin(yr), fz = Mth.cos(yr);
        return new Vec3(this.getX() + fx * f - fz * r, this.getY() + u, this.getZ() + fz * f + fx * r);
    }
    private Vec3 forward() { float yr = this.getYRot() * Mth.DEG_TO_RAD; return new Vec3(-Mth.sin(yr), 0, Mth.cos(yr)); }
    private void faceTo(Vec3 p, float step) {
        float yaw = (float) (Mth.atan2(p.z - this.getZ(), p.x - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
        this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, step));
        this.yBodyRot = this.getYRot(); this.yHeadRot = this.getYRot();
    }
    private void faceAway(Vec3 p) { faceTo(this.position().multiply(2, 1, 2).subtract(p.multiply(1, 0, 1)).add(0, 0, 0).multiply(1, 0, 1).add(0, this.getY(), 0), 6); }
    private boolean isFoe(LivingEntity e) { return e != this && e.isAlive() && !EncroachEvents.isInfected(e) && !(e instanceof Player p && (p.isCreative() || p.isSpectator())); }
    private List<LivingEntity> inCone(ServerLevel sl, double R, double deg, double lo, double hi) {
        double cosA = Math.cos(Math.toRadians(deg));
        Vec3 f = forward();
        List<LivingEntity> out = new ArrayList<>();
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(R + 1, 3, R + 1), this::isFoe)) {
            Vec3 d = e.position().subtract(this.position()).multiply(1, 0, 1);
            double len = d.length();
            if (len > R + e.getBbWidth() * 0.5 || (len > 1.2 && d.normalize().dot(f) < cosA)) continue;
            if (e.getY() + e.getBbHeight() < this.getY() + lo - 0.5 || e.getY() > this.getY() + hi + 0.5) continue;
            out.add(e);
        }
        return out;
    }
    private void bleed(ServerLevel sl, LivingEntity e, int n) { sl.sendParticles(BLOOD, e.getX(), e.getY() + e.getBbHeight() * 0.6, e.getZ(), n, 0.2, 0.3, 0.2, 0); }
    private static Vec3 rot(Vec3 v, double a) { double c = Math.cos(a), s = Math.sin(a); return new Vec3(v.x * c - v.z * s, 0, v.x * s + v.z * c); }
    private void ring(ServerLevel sl, Vec3 c, double R) {
        int n = Math.max(10, (int) (R * 10));
        for (int i = 0; i < n; i++) { double a = i * Math.PI * 2 / n; sl.sendParticles(WARN, c.x + Math.cos(a) * R, c.y + 0.12, c.z + Math.sin(a) * R, 1, 0, 0, 0, 0); }
    }
    private void cone(ServerLevel sl, double R, double deg) {
        double A_ = Math.toRadians(deg);
        Vec3 o = this.position(), f = forward();
        for (int e = -1; e <= 1; e += 2) { Vec3 d = rot(f, e * A_); for (double s = 1.0; s <= R; s += 0.5) sl.sendParticles(WARN, o.x + d.x * s, o.y + 0.12, o.z + d.z * s, 1, 0, 0, 0, 0); }
        for (int i = 0; i <= 12; i++) { Vec3 d = rot(f, -A_ + 2 * A_ * i / 12); sl.sendParticles(WARN, o.x + d.x * R, o.y + 0.12, o.z + d.z * R, 1, 0, 0, 0, 0); }
    }
    private void endTask() { task = IDLE; taskPos = null; healTarget = null; reviving = null; if (getState() != PROTECT) protecting = null; this.getNavigation().stop(); }

    // ---------------------------------------------------------------- 걸음 · 기어오르기 · 착지
    /** 디딤마다 무거운 축축한 발소리 + 감염 지대 위면 끈적한 실 · 1.5~3칸 벽은 기어오름 · 3칸 넘게 떨어지면 착지 동작 */
    private void tickGait(ServerLevel sl) {
        float rate = (float) ((1.208 - 0.335 * Mth.clamp(getPhase() - 2.5, 0, 1)) / (Math.PI * 2));
        float ph = this.walkAnimation.position() * rate;
        if (this.walkAnimation.speed() > 0.15F && this.onGround()) {
            for (float foot : new float[]{0.0F, 0.5F}) {
                float a = lastStepPh - foot, b = ph - foot;
                if (Mth.floor(a) != Mth.floor(b)) {                                                       // 이 발이 디딤
                    Vec3 at = local(-0.2, 0.05, foot == 0.0F ? -0.4 : 0.4);
                    this.playSound(SoundEvents.SLIME_BLOCK_STEP, 1.6F, 0.45F + this.random.nextFloat() * 0.1F);
                    this.playSound(SoundEvents.RAVAGER_STEP, 0.7F, 0.6F);
                    if (onZone()) sl.sendParticles(ParticleTypes.ITEM_SLIME, at.x, at.y, at.z, 6, 0.2, 0.05, 0.2, 0.02);
                    BlockState under = sl.getBlockState(BlockPos.containing(at).below());
                    if (!under.isAir()) sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, under), at.x, at.y, at.z, 6, 0.3, 0.02, 0.3, 0.05);
                }
            }
        }
        lastStepPh = ph;
        // 착지
        if (!this.onGround()) fallPeak = Math.max(fallPeak, this.fallDistance);
        if (this.onGround() && !wasOnGround && fallPeak > 3.0F && getState() != BURROW) {
            pulse(FX_LAND);
            this.playSound(SoundEvents.RAVAGER_STEP, 2.5F, 0.4F);
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, sl.getBlockState(this.blockPosition().below())), this.getX(), this.getY() + 0.1, this.getZ(), 40, 1.2, 0.1, 1.2, 0.15);
        }
        if (this.onGround()) fallPeak = 0;
        wasOnGround = this.onGround();
        // 길이 막힘: 벽이 1.5~3칸이면 기어오르기, 아니면 길 다시 찾기
        if (getState() == IDLE && this.getNavigation().isInProgress() && !isRooted()) {
            if (this.position().distanceToSqr(lastPos) < 0.0025) {
                if (++stuckT > 12 && this.horizontalCollision && this.onGround()) tryClimb(sl);
                if (stuckT > 40) { this.getNavigation().recomputePath(); stuckT = 0; }
            } else stuckT = 0;
        } else stuckT = 0;
        lastPos = this.position();
    }
    private void tryClimb(ServerLevel sl) {
        Vec3 f = forward();
        BlockPos base = BlockPos.containing(this.position().add(f.scale(this.getBbWidth() * 0.5 + 0.6)));
        int h = 0;
        while (h < 4 && !sl.getBlockState(base.above(h)).getCollisionShape(sl, base.above(h)).isEmpty()) h++;
        if (h < 2 || h > 3) return;                                                                      // 1~1.5칸은 디뎌 올라서고, 3칸 넘으면 못 오름
        for (int y = h; y < h + 5; y++) if (!sl.getBlockState(base.above(y)).getCollisionShape(sl, base.above(y)).isEmpty()) return;   // 위에 설 자리
        climbH = h; climbDir = f; stuckT = 0;
        this.getNavigation().stop();
        setState(CLIMB); pulse(FX_CLIMB);
        this.playSound(SoundEvents.RAVAGER_STEP, 1.5F, 0.5F);
    }
    /** 기어오르기 20틱: 낫 팔을 위에 박아 넣고 → 몸을 끌어올리며 다리로 벽을 긁어 차고 → 위에서 알 꼬리를 끌어 올림 */
    private void tickClimb(ServerLevel sl) {
        if (stateT <= 16) this.setDeltaMovement(climbDir.scale(0.02).add(0, (climbH + 0.4) / 16.0, 0));   // 앞손을 박고 몸을 끌어올림 (CLIMB 24틱)
        else this.setDeltaMovement(climbDir.scale(0.12).add(0, 0.02, 0));
        this.hasImpulse = true;
        if (stateT % 4 == 0) {
            Vec3 w = local(1.9, 0.5 + stateT * 0.08, 0);
            BlockState bs = sl.getBlockState(BlockPos.containing(w));
            if (!bs.isAir()) sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, bs), w.x, w.y, w.z, 8, 0.4, 0.3, 0.4, 0.1);
        }
        if (stateT >= ColonyMotherAnimations.CLIMB_LENGTH_TICKS) setState(IDLE);
    }

    // ---------------------------------------------------------------- 클라이언트
    private void clientTick() {
        if (this.isDeadOrDying()) anims[AN_DEATH].startIfStopped(this.tickCount);
        else {
            if (!isRooted()) anims[AN_IDLE].startIfStopped(this.tickCount); else anims[AN_IDLE].stop();
            if (isRooted()) anims[AN_NEST].startIfStopped(this.tickCount); else anims[AN_NEST].stop();   // 둥지 자세 30틱 뒤 유지
            for (int i = 0; i < 16; i++) if (AN_LEN[i] > 0 && anims[i].isStarted() && this.tickCount - anStart[i] >= AN_LEN[i]) anims[i].stop();
        }
        turnAO = turnA; turnPhO = turnPh;
        float dyaw = Math.abs(Mth.wrapDegrees(this.yBodyRot - this.yBodyRotO));
        boolean inPlace = this.walkAnimation.speed() < 0.15F && dyaw > 0.5F;
        turnA += ((inPlace ? 1.0F : 0.0F) - turnA) * 0.25F;
        turnPh += dyaw * 0.209F * (this.walkAnimation.speed() < 0.15F ? 1.0F : 0.0F);         // 30° 돌 때 두 발을 한 번씩 디딤
        zoneAO = zoneA; rootAO = rootA; injAO = injA; layAO = layA; revAO = revA;
        int st = getState();
        zoneA += ((onZone() ? 1.0F : 0.0F) - zoneA) * 0.15F;
        rootA += ((isRooted() ? 1.0F : 0.0F) - rootA) * 0.12F;
        injA += ((st == HEAL ? 1.0F : 0.0F) - injA) * 0.2F;
        layA += ((st == LAY ? 1.0F : 0.0F) - layA) * 0.2F;
        revA += ((st == REVIVE ? 1.0F : 0.0F) - revA) * 0.15F;
        if (this.isAlive() && this.random.nextInt(3) == 0) {                                         // 낫 끝·망토 끝·산란관 진물
            Vec3 p = this.random.nextBoolean() ? local(0.2, 1.6 + this.random.nextDouble() * 0.8, (this.random.nextDouble() > 0.5 ? 1 : -1) * 0.75) : local(-2.9, 1.5, 0);   // 망토 끝 · 산란관 진물
            this.level().addParticle(ParticleTypes.DRIPPING_DRIPSTONE_LAVA, p.x, p.y, p.z, 0, 0, 0);
        }
    }

    @Override protected SoundEvent getAmbientSound() { return ModSounds.MOTHER_IDLE.get(); }
    @Override public int getAmbientSoundInterval() { return 160; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return ModSounds.MOTHER_HURT.get(); }
    @Override protected SoundEvent getDeathSound() { return ModSounds.MOTHER_DEATH.get(); }
    @Override protected float getSoundVolume() { return 3.0F; }

    // ---------------------------------------------------------------- 사망 (100틱, 옆으로 쓰러지지 않음)
    @Override
    public void die(DamageSource src) {
        super.die(src);
        endTask();
        if (!(this.level() instanceof ServerLevel sl)) return;
        this.spawnAtLocation(new net.minecraft.world.item.ItemStack(com.example.encroach.item.ModItems.COLONY_CORE_SHARD.get(), 3 + this.random.nextInt(3)), 2.0F);
        cacheTumors(sl);
        for (EncroachTumorEntity t : tumorCache) t.wither();                                          // 종양이 모두 시들어 사라짐
        if (home != null) {
            BlockPos.betweenClosedStream(home.offset(-NEST_R, -6, -NEST_R), home.offset(NEST_R, 6, NEST_R)).forEach(p -> {   // 남은 알은 부화하지 않고 터짐
                BlockState s = sl.getBlockState(p);
                if (s.getBlock() instanceof InfestedEggBlock) {
                    sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.NETHER_WART_BLOCK.defaultBlockState()), p.getX() + 0.5, p.getY() + 0.4, p.getZ() + 0.5, 20, 0.3, 0.3, 0.3, 0.2);
                    sl.removeBlock(p.immutable(), false);
                }
            });
            NestShrink.add(sl, home, Math.max(MotherConfig.SPREAD.get(), NEST_R) + MotherConfig.TUMOR_RADIUS.get(), MotherConfig.SHRINK_TICKS.get());
        }
    }
    @Override
    protected void tickDeath() {
        ++this.deathTime;
        placeParts();
        if (this.level() instanceof ServerLevel sl) {
            if (this.deathTime % 4 == 0 && this.deathTime < 25) {                                     // 낫이 땅을 긁음
                Vec3 p = local(2.0, 0.1, 0);                                                     // 손가락이 땅을 긁음
                sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ModBlocks.INFESTED_DIRT.get().defaultBlockState()), p.x, p.y, p.z, 6, 0.8, 0.05, 0.5, 0.05);
            }
            if (this.deathTime == 50) {                                                              // 알주머니가 터지며 배아가 흘러나옴 (50~80)
                Vec3 t = local(-0.5, 0.6, 0);                                                    // 알주머니가 터짐
                this.playSound(SoundEvents.SLIME_BLOCK_BREAK, 3.0F, 0.4F);
                sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.NETHER_WART_BLOCK.defaultBlockState()), t.x, t.y, t.z, 120, 1.2, 0.4, 0.8, 0.3);
                sl.sendParticles(ParticleTypes.ITEM_SLIME, t.x, t.y, t.z, 50, 1.0, 0.3, 0.6, 0.15);
                sl.sendParticles(YELLOW, t.x, t.y, t.z, 40, 1.2, 0.3, 0.8, 0);
            }
            if (this.deathTime > 50 && this.deathTime < 80 && this.deathTime % 5 == 0) {           // 꿈틀대다 굳음
                Vec3 t = local(-0.6 - this.random.nextDouble() * 0.8, 0.15, (this.random.nextDouble() - 0.5) * 1.6);
                sl.sendParticles(ParticleTypes.ITEM_SLIME, t.x, t.y, t.z, 4, 0.3, 0.05, 0.3, 0.02);
            }
            if (this.deathTime >= DEATH_TICKS && !this.isRemoved()) {
                sl.sendParticles(ParticleTypes.ASH, this.getX(), this.getY() + 1.5, this.getZ(), 80, 1.5, 1.0, 1.5, 0.02);
                this.remove(RemovalReason.KILLED);
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Phase", getPhase());
        tag.putBoolean("Rooted", isRooted());
        tag.putInt("Cut", this.entityData.get(CUT));
        if (home != null) tag.putLong("Home", home.asLong());
        long[] e = new long[eggs.size() * 2];
        for (int i = 0; i < eggs.size(); i++) { e[i * 2] = eggs.get(i)[0]; e[i * 2 + 1] = eggs.get(i)[1]; }
        tag.putLongArray("Eggs", e);
        for (int k = 0; k < 4; k++) tag.putFloat("Tube" + k, tubeHp[k]);
        tag.putInt("Rage", rage); tag.putInt("RageT", rageT);
        CompoundTag g = new CompoundTag();
        grudge.forEach((u, t) -> g.putLong(u.toString(), t));
        tag.put("Grudge", g);
    }
    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Phase")) this.entityData.set(PHASE, Math.max(1, tag.getInt("Phase")));
        this.entityData.set(ROOTED, tag.getBoolean("Rooted"));
        this.entityData.set(CUT, tag.getInt("Cut"));
        if (tag.contains("Home")) home = BlockPos.of(tag.getLong("Home"));
        long[] e = tag.getLongArray("Eggs");
        eggs.clear();
        for (int i = 0; i + 1 < e.length; i += 2) eggs.add(new long[]{e[i], e[i + 1]});
        for (int k = 0; k < 4; k++) if (tag.contains("Tube" + k)) tubeHp[k] = tag.getFloat("Tube" + k);
        staggeredOnce = cutCount() >= 2;
        rageT = tag.getInt("RageT"); setRage(tag.getInt("Rage"));
        grudge.clear();
        CompoundTag g = tag.getCompound("Grudge");
        for (String k : g.getAllKeys()) try { grudge.put(java.util.UUID.fromString(k), g.getLong(k)); } catch (IllegalArgumentException ignored) {}
        if (this.hasCustomName()) bossBar.setName(this.getDisplayName());
    }

    /** 근처(반경 r)에 살아 있는 어머니가 있는가 */
    public static boolean near(ServerLevel sl, Vec3 pos, double r) {
        return !sl.getEntitiesOfClass(ColonyMotherEntity.class, new AABB(pos, pos).inflate(r), Entity::isAlive).isEmpty();
    }

    // ================================================================ 판단
    /**
     * 우선순위: 4페이즈 → 둥지로 돌아가 관을 꽂음 / 상대가 있으면 공격(A·B·C·D·잠행) 또는 다가감(1~2페이즈는 지대 밖 3칸까지, 막히면 종양을 그쪽으로)
     *  / 그 밖에 군체 관리(치유 주입 → 재탄생 → 산란 주입 → 종양 심기) / 할 일 없으면 둥지 안을 천천히 돌아다님
     */
    static class BrainGoal extends Goal {
        private final ColonyMotherEntity m;
        private int wander, repath;
        BrainGoal(ColonyMotherEntity m) { this.m = m; this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() { return m.isAlive(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }

        @Override
        public void tick() {
            if (!(m.level() instanceof ServerLevel sl) || m.getState() != IDLE) return;
            LivingEntity t = m.getTarget();
            if (t != null && (!t.isAlive() || !m.isFoe(t))) { m.setTarget(null); t = null; }
            if (t != null) m.getLookControl().setLookAt(t, 20, 20);
            // 4페이즈: 둥지 한가운데로 돌아가 관을 꽂음
            if (m.getPhase() >= 4 && !m.isRooted()) {
                BlockPos h = m.home != null ? m.home : m.blockPosition();
                if (m.blockPosition().distSqr(h) > 4) { if (--repath <= 0) { repath = 10; m.getNavigation().moveTo(h.getX() + 0.5, h.getY(), h.getZ() + 0.5, 1.2); } return; }
                m.getNavigation().stop(); m.setState(ROOTING); return;
            }
            // 감싸기: 체력이 낮은 새끼가 가까우면 다가가 몸으로 덮음 (싸우는 중에도)
            if (m.task != PROTECT && m.protectCd <= 0 && m.tickCount % 10 == 0 && !m.isRooted()) {
                LivingEntity b = m.weakBrood(sl);
                if (b != null) { m.endTask(); m.task = PROTECT; m.protecting = b; }
            }
            if (m.task == PROTECT && approach(sl)) return;
            if (t != null && attack(sl, t)) return;
            // 대기 중 200틱마다 등의 새끼에 코끝을 댐 (1페이즈 — 등에 새끼가 있을 때)
            if (t == null && m.task == IDLE && m.getPhase() == 1 && ++m.nuzzleT >= MotherConfig.NUZZLE_INTERVAL.get()) {
                m.nuzzleT = 0; m.getNavigation().stop(); m.setState(NUZZLE); return;
            }
            // 군체 관리 (진행 중인 일 먼저)
            if (m.task != IDLE && approach(sl)) return;
            if (m.tickCount % 10 == 0 && !m.isRooted() && pickTask(sl, t)) return;
            if (t != null) { chase(sl, t); return; }
            if (m.isRooted()) return;
            if (--wander <= 0 && m.home != null) {
                wander = 160 + m.random.nextInt(160);
                int R = Math.max(3, MotherConfig.SPREAD.get() - 2);
                BlockPos p = m.home.offset(m.random.nextInt(R * 2 + 1) - R, 0, m.random.nextInt(R * 2 + 1) - R);
                m.getNavigation().moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0.7);
            }
        }

        private boolean attack(ServerLevel sl, LivingEntity t) {
            double d = hdist(m, t);                                                                  // 몸 중심끼리 가로 거리
            boolean los = m.hasLineOfSight(t);
            int ph = m.getPhase();
            if (ph >= 2 && m.bCd <= 0) {
                double R = MotherConfig.B_RADIUS.get();
                int crowd = sl.getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(R, 1.5, R), e -> m.isFoe(e) && hdist(m, e) <= R).size();
                boolean behind = m.tickCount - m.lastHurtFromBehind < 40 && d <= R;
                if ((crowd >= MotherConfig.B_CROWD.get() && d <= MotherConfig.B_START.get() + 0.5) || behind) { m.startB(); return true; }
            }
            if (d <= MotherConfig.A_RANGE.get() && m.aCd <= 0) { m.startA(t); return true; }
            if (d >= MotherConfig.D_MIN.get() && d <= MotherConfig.D_MAX.get() && m.dCd <= 0 && los) { m.startD(); return true; }
            if (d >= MotherConfig.C_MIN.get() && d <= MotherConfig.C_MAX.get() && m.cCd <= 0 && los) { m.startC(t); return true; }
            if (ph >= 2 && !m.isRooted() && m.burrowCd <= 0 && d > 8 && m.tumorCache.size() >= 2) {    // 종양 잠행
                EncroachTumorEntity best = null; double bd = Double.MAX_VALUE;
                for (EncroachTumorEntity tu : m.tumorCache) {
                    if (tu.distanceTo(m) < 4) continue;
                    double dd = tu.distanceToSqr(t);
                    if (dd < bd) { bd = dd; best = tu; }
                }
                if (best != null && best.distanceTo(t) < d - 3) {
                    Vec3 off = t.position().subtract(best.position()).multiply(1, 0, 1);
                    off = off.lengthSqr() > 1.0E-4 ? off.normalize().scale(1.5) : Vec3.ZERO;
                    m.burrowTo = BlockPos.containing(best.position().add(off));
                    for (EncroachTumorEntity tu : m.tumorCache) if (tu.distanceTo(m) < 10) tu.emerge();
                    m.getNavigation().stop(); m.setState(BURROW); m.pulse(FX_BURROW); m.playSound(ModSounds.MOTHER_BURROW.get(), 2.0F, 1.0F);
                    return true;
                }
            }
            return false;
        }

        /** 다가감. 1~2페이즈는 감염 지대 밖으로 3칸 이상 안 나감 → 막히면 그쪽으로 종양을 심어 지대를 넓힘 */
        private void chase(ServerLevel sl, LivingEntity t) {
            if (m.isRooted()) return;
            double d = hdist(m, t);
            if (d < MotherConfig.A_RANGE.get() - 0.3) { m.getNavigation().stop(); m.faceTo(t.position(), 6); return; }
            if (m.getPhase() <= 2 && !m.unleashed(t)) {                                                 // 새끼를 친 자 · 원한 표식은 지대 밖까지 쫓아감
                Vec3 dir = t.position().subtract(m.position()).multiply(1, 0, 1).normalize();
                BlockPos ahead = BlockPos.containing(m.position().add(dir.scale(2.0)));
                if (!m.zoneNear(ahead, MotherConfig.LEASH.get())) {
                    m.getNavigation().stop(); m.faceTo(t.position(), 6);
                    if (m.tumorCd <= 0 && m.tumorCache.size() < MotherConfig.TUMOR_MAX.get()) {        // 상대 쪽으로 종양을 심음
                        m.task = TUMOR; m.taskPos = BlockPos.containing(m.position().add(dir.scale(-1.0)));
                        m.getNavigation().stop(); m.setState(TUMOR);
                    }
                    return;
                }
            }
            if (--repath <= 0) { repath = 6; m.getNavigation().moveTo(t, 1.0); }
        }

        /** 일감 고르기: 치유 주입 → 재탄생 → 산란 주입 → 종양 심기 */
        private boolean pickTask(ServerLevel sl, LivingEntity t) {
            boolean busy = t != null && t.distanceTo(m) < 10;
            if (m.healCd <= 0) {
                double R = MotherConfig.HEAL_RANGE.get();
                LivingEntity best = null; float worst = 2;
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(R), e -> e != m && e.isAlive() && EncroachEvents.isInfected(e)
                        && !(e instanceof EncroachTumorEntity) && e.getHealth() <= e.getMaxHealth() * MotherConfig.HEAL_BELOW.get())) {
                    float f = e.getHealth() / e.getMaxHealth();
                    if (f < worst) { worst = f; best = e; }
                }
                if (best != null) { m.task = HEAL; m.healTarget = best; return true; }
            }
            if (busy) return false;
            if (m.reviveCd <= 0) {
                double R = MotherConfig.REVIVE_RADIUS.get();
                CorpseEntity best = null; double bd = Double.MAX_VALUE;
                for (CorpseEntity c : sl.getEntitiesOfClass(CorpseEntity.class, m.getBoundingBox().inflate(R), c -> c.revivableBy(m))) {
                    if (c.reviveTicks() > 0) continue;
                    double dd = c.distanceToSqr(m);
                    if (dd < bd) { bd = dd; best = c; }
                }
                if (best != null) { m.task = REVIVE; m.reviving = best; best.reserve(m); return true; }
                m.reviveCd = 40;
            }
            if (m.layCd <= 0 && m.home != null) {
                BlockPos egg = findEgg(sl);
                if (egg != null) { m.task = LAY; m.taskPos = egg; return true; }
                m.layCd = 100;
            }
            if (m.tumorCd <= 0 && m.home != null && m.tumorCache.size() < MotherConfig.TUMOR_MAX.get()) {
                BlockPos edge = findEdge(sl);
                if (edge != null) { m.task = TUMOR; m.taskPos = edge; return true; }
                m.tumorCd = 100;
            }
            return false;
        }

        /** 진행 중인 일감 쪽으로 감, 닿으면 그 동작 시작 */
        private boolean approach(ServerLevel sl) {
            if (++m.taskT > 400) { m.endTask(); m.taskT = 0; return false; }
            Vec3 goal; double reach;
            switch (m.task) {
                case HEAL -> { if (m.healTarget == null || !m.healTarget.isAlive()) { m.endTask(); return false; } goal = m.healTarget.position(); reach = 4.2; }
                case REVIVE -> { if (m.reviving == null || !m.reviving.revivable()) { m.endTask(); return false; } goal = m.reviving.position(); reach = 3.2; }
                case LAY, TUMOR -> { if (m.taskPos == null) { m.endTask(); return false; } goal = Vec3.atBottomCenterOf(m.taskPos); reach = 3.2; }
                case PROTECT -> { if (m.protecting == null || !m.protecting.isAlive()) { m.endTask(); return false; } goal = m.protecting.position(); reach = 1.6; }
                default -> { m.endTask(); return false; }
            }
            double d = m.position().distanceTo(goal);
            if (d > reach) {
                if (--repath <= 0) { repath = 8; m.getNavigation().moveTo(goal.x, goal.y, goal.z, 0.9); }
                return true;
            }
            m.getNavigation().stop(); m.taskT = 0;
            int k = m.task; m.task = IDLE;
            switch (k) {
                case HEAL -> { m.setState(HEAL); m.playSound(ModSounds.MOTHER_INJECT.get(), 1.5F, 0.8F); }
                case REVIVE -> { m.setState(REVIVE); m.playSound(ModSounds.MOTHER_CALL.get(), 2.5F, 1.3F); }
                case LAY -> m.setState(LAY);
                case TUMOR -> m.setState(TUMOR);
                case PROTECT -> { LivingEntity b = m.protecting; m.setState(PROTECT); m.protecting = b; m.protectCd = MotherConfig.PROTECT_COOLDOWN.get(); m.playSound(ModSounds.MOTHER_CALL.get(), 1.5F, 1.5F); }
                default -> {}
            }
            return true;
        }

        /** 둥지의 감염 알 (아직 주입 안 한 것) · 모자라면 새로 낳을 빈자리 */
        private BlockPos findEgg(ServerLevel sl) {
            List<BlockPos> found = new ArrayList<>();
            BlockPos h = m.home;
            BlockPos.betweenClosedStream(h.offset(-NEST_R, -4, -NEST_R), h.offset(NEST_R, 4, NEST_R)).forEach(p -> {
                BlockState s = sl.getBlockState(p);
                if (s.getBlock() instanceof InfestedEggBlock && s.getValue(InfestedEggBlock.STAGE) < 2) found.add(p.immutable());
            });
            found.removeIf(p -> m.eggs.stream().anyMatch(e -> e[0] == p.asLong()));
            if (!found.isEmpty()) return found.get(m.random.nextInt(found.size()));
            if (m.eggs.size() + found.size() >= MotherConfig.EGGS.get()) return null;
            for (int i = 0; i < 16; i++) {                                                           // 새 알 자리
                double a = m.random.nextDouble() * Math.PI * 2, r = 3 + m.random.nextDouble() * 7;
                BlockPos p = sl.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, h.offset((int) (Math.cos(a) * r), 0, (int) (Math.sin(a) * r)));
                if (sl.getBlockState(p).isAir() && ModBlocks.INFESTED_EGG.get().defaultBlockState().canSurvive(sl, p) && Math.abs(p.getY() - h.getY()) < 5) return p;
            }
            return null;
        }

        /** 감염 지대 가장자리 (지대 안인데 바깥 몇 칸이 지대 밖인 자리) */
        private BlockPos findEdge(ServerLevel sl) {
            for (int i = 0; i < 24; i++) {
                double a = m.random.nextDouble() * Math.PI * 2, r = MotherConfig.SPREAD.get() + 2 + m.random.nextDouble() * 10;
                for (EncroachTumorEntity tu : m.tumorCache) { if (m.random.nextInt(3) == 0) { r = MotherConfig.TUMOR_RADIUS.get() + 1; break; } }
                BlockPos c = m.random.nextInt(3) == 0 && !m.tumorCache.isEmpty() ? m.tumorCache.get(m.random.nextInt(m.tumorCache.size())).blockPosition() : m.home;
                BlockPos p = sl.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, c.offset((int) (Math.cos(a) * r), 0, (int) (Math.sin(a) * r)));
                if (Math.abs(p.getY() - m.home.getY()) > 6) continue;
                boolean near = m.tumorCache.stream().anyMatch(tu -> tu.blockPosition().closerThan(p, 6));
                if (near) continue;
                BlockPos out = p.offset((int) (Math.cos(a) * 4), 0, (int) (Math.sin(a) * 4));
                if (m.isZone(p) && !m.isZone(out)) return p;
                if (!m.isZone(p) && m.zoneNear(p, 3)) return p;
            }
            return null;
        }
    }
}
