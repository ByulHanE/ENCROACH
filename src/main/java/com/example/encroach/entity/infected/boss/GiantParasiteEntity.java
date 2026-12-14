package com.example.encroach.entity.infected.boss;

import com.example.encroach.BossConfig;
import com.example.encroach.core.RedMoon;
import com.example.encroach.effect.ModEffects;
import com.example.encroach.entity.infected.InfectedHumanEntity;
import com.example.encroach.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 그라프비트니르 (Grafvitnir, 북유럽 신화의 세계수 뿌리를 갉는 뱀에서 따옴. 등록 id 는 giant_parasite 그대로) — 땅속을 기어다니는 거대한 연가시형 기생충. 지상 감염체 최상위 보스.
 *  외형: 길이 약 13칸의 짙은 고동색 끈 몸(마디 고리·흉터·썩은 자국) 전체에 가는 털이 여러 가닥씩 돋음.
 *        광어처럼 한쪽(왼쪽 위)으로 몰린 툭 튀어나온 두 눈, 길고 뾰족한 주둥이(벌리면 위아래로 겹겹 이빨), 입 속 가시 혓바닥.
 *  개미지옥: 상대가 없으면 땅속에 숨어 함정을 팜(머리 끝만 내놓음) — 반경 6 안의 생물이 가운데로 미끄러져 내려가고
 *            근처 동물을 꾀어 들임. 가운데까지 오면 솟구쳐 물어 버림
 *  공격 (예비 → 공격 → 복귀, 판정 위치는 모델에서 잰 값. 예비 동안 바닥에 범위 표시)
 *   1 혓바닥   주둥이를 꽉 오므림(0.7초) → 16틱째 쩍 벌리며 혀가 8칸 앞까지 튀어나감. 맞으면 확률로 흡혈(틱 피해 + 보스 회복)
 *   2 땅속 기습 받은 피해가 쌓이면 코부터 땅에 처박고 땅속으로 상대를 쫓아감(무적) → 발밑 균열 경고 → 솟구침 + 앞으로 덮침
 *              덮친 상대를 확률로 입에 물고 머리를 세게 흔들다 던짐
 *   3 물기     입을 크게 벌리고 몸을 젖힘(0.6초) → 덮치며 15틱째 쾅 닫힘. 확률로 물어 흔들어 던지기
 *   4 털 털기  받은 피해가 쌓이면 몸을 낮추고 털이 곤두섬 → 한쪽으로 비틀어 힘을 모음(0.9초) → 젖은 개가 물을 털듯 머리부터 꼬리까지
 *              몸통이 양옆으로 부드럽게 돌아가며 비틀려(초당 약 2.4번) 털을 양옆으로 흩뿌림 (독 + 가시털 박힘 3~4초).
 *              못 맞힌 털은 땅에 떨어져 확률로 가시털 유충이 됨
 *  2페이즈 (체력 50%): 하늘을 보며 비명 → 앞뒤좌우로 머리를 마구 내리침 (땅이 흔들림)
 *   추가 1 솟구쳐 털기: 땅속으로 들어갔다 공중으로 솟구침(무적) → 몸을 털며 털 발사 → 착지 → 다시 땅속으로 → 솟아오름
 *   추가 2 산성 분비물: 목이 부풀고(0.8초) → 산성 덩어리 5개 → 떨어진 자리에 웅덩이 (밟으면 산성 화상)
 *  타격 부위 (ParasitePart): 0 머리(입이 벌어져 있으면 약점), 1 앞몸, 2~7 뒤 몸
 *  자연 스폰 없음: 레드 문 밤에 낮은 확률 / 마을 웨이브 보스 자리(spawnWaveBoss). 총소리 반응. 드롭 테이블 비움
 */
public class GiantParasiteEntity extends Monster {
    // ---------------------------------------------------------------- 동기화 값
    private static final EntityDataAccessor<Boolean> UNDER = SynchedEntityData.defineId(GiantParasiteEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> TRAP = SynchedEntityData.defineId(GiantParasiteEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> HOLD = SynchedEntityData.defineId(GiantParasiteEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FRENZY = SynchedEntityData.defineId(GiantParasiteEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> SLAMYAW = SynchedEntityData.defineId(GiantParasiteEntity.class, EntityDataSerializers.FLOAT);
    public static final int FX_TONGUE = 0, FX_BITE = 1, FX_SPIN = 2, FX_DIVE = 3, FX_ERUPT = 4, FX_GRAB = 5, FX_ROAR = 6, FX_SLAM = 7, FX_LEAP = 8, FX_ACID = 9, FX_CONVULSE = 10;
    private static final int NFX = 11;
    private static final int A_NONE = 0, A_TONGUE = 1, A_BITE = 2, A_SPIN = 3, A_DIVE = 4, A_CHASE = 5, A_ERUPT = 6, A_GRAB = 7, A_ROAR = 8, A_SLAMS = 9,
            A_LEAP = 10, A_ACID = 11, A_TRAPDIG = 12, A_TRAP = 13;
    private static final ResourceLocation PHASE2_SPEED = ResourceLocation.fromNamespaceAndPath("encroach", "parasite_phase2");

    // ---------------------------------------------------------------- 타격 부위
    private final ParasitePart[] parts;

    // ---------------------------------------------------------------- 서버 상태
    private int attack = A_NONE, atkT, tongueCd = 40, biteCd = 20, leapCd = 200, acidCd = 120, deepCd, idleT, chaseLimit, slamsLeft, grabHits, warnT;
    private float dmgBurrow, dmgHair;
    private boolean phase2, phase2Pending, invuln, landed;
    private Vec3 atkDir = new Vec3(0, 0, 1), burrowPos, trapPos, tongueAim;
    private LivingEntity held;
    private final Set<Integer> hitOnce = new HashSet<>();
    private final List<Vec3> acidPts = new ArrayList<>();
    private final Map<Integer, Integer> leech = new HashMap<>();             // 흡혈 중인 상대 id → 남은 틱
    private final List<double[]> puddles = new ArrayList<>();              // x, y, z, 남은 틱
    private final ServerBossEvent bossBar = new ServerBossEvent(Component.translatable("entity.encroach.giant_parasite"), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);

    // ---------------------------------------------------------------- 클라이언트 모션 값
    private final int[] fxStart = new int[NFX];
    private float underA, underAO, trapA, trapAO, holdA, holdAO, frenzyA, frenzyAO;

    public GiantParasiteEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 150;
        java.util.Arrays.fill(fxStart, -10000);
        parts = new ParasitePart[8];
        parts[0] = new ParasitePart(this, 0, 1.7F, 1.4F);
        parts[1] = new ParasitePart(this, 1, 1.3F, 1.7F);
        for (int k = 0; k < 6; k++) parts[2 + k] = new ParasitePart(this, 2 + k, 1.0F - k * 0.08F, 0.8F - k * 0.07F);
        this.setId(ENTITY_COUNTER.getAndAdd(parts.length + 1) + 1);            // 몸 조각 id 를 바로 뒤에 예약 (엔더 드래곤과 같은 방식)
        var h = this.getAttribute(Attributes.MAX_HEALTH); if (h != null) { h.setBaseValue(BossConfig.HEALTH.get()); this.setHealth(BossConfig.HEALTH.get().floatValue()); }
        var s = this.getAttribute(Attributes.MOVEMENT_SPEED); if (s != null) s.setBaseValue(BossConfig.SPEED.get());
        var a = this.getAttribute(Attributes.ARMOR); if (a != null) a.setBaseValue(BossConfig.ARMOR.get());
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 600.0).add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.ATTACK_DAMAGE, 10.0).add(Attributes.FOLLOW_RANGE, 48.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.ARMOR, 6.0).add(Attributes.STEP_HEIGHT, 1.5);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(UNDER, false); b.define(TRAP, false); b.define(HOLD, -1); b.define(FRENZY, false); b.define(SLAMYAW, 0.0F);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new BossGoal());
        this.goalSelector.addGoal(7, new RandomStrollGoal(this, 0.7, 160) { @Override public boolean canUse() { return attack == A_NONE && super.canUse(); } });
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, false, false, InfectedHumanEntity::isPrey));
    }

    // ================================================================ 멀티파트
    @Override public boolean isMultipartEntity() { return true; }
    @Override public PartEntity<?>[] getParts() { return parts; }
    @Override public void setId(int id) { super.setId(id); for (int i = 0; i < parts.length; i++) parts[i].setId(id + i + 1); }
    @Override public void recreateFromPacket(ClientboundAddEntityPacket p) { super.recreateFromPacket(p); for (int i = 0; i < parts.length; i++) parts[i].setId(p.getId() + i + 1); }
    @Override public AABB getBoundingBoxForCulling() { return this.getBoundingBox().inflate(10.0, 4.0, 10.0); }
    @Override public boolean canBeCollidedWith() { return false; }
    @Override public boolean isPushable() { return false; }

    public boolean under() { return this.entityData.get(UNDER); }
    public boolean trapped() { return this.entityData.get(TRAP); }

    boolean partPickable(int idx) {
        if (!this.isAlive() || under()) return false;
        return !trapped() || idx == 0;
    }

    /** 몸 기준 (앞 f, 위 u, 오른쪽 r) → 월드 */
    private Vec3 local(double f, double u, double r) {
        float yr = (this.level().isClientSide ? this.yBodyRot : this.getYRot()) * Mth.DEG_TO_RAD;
        double fx = -Mth.sin(yr), fz = Mth.cos(yr);
        return new Vec3(this.getX() + fx * f - fz * r, this.getY() + u, this.getZ() + fz * f + fx * r);
    }

    /** 모델에서 잰 자리: 머리 앞 3.2·위 1.7, 앞몸 1.4·1.0, 뒤 몸은 1.5칸 간격으로 땅에 깔림. 함정 속에선 머리만 가운데에 */
    private void placeParts() {
        boolean dead = !this.isAlive();
        if (trapped()) { setPart(0, local(-0.2, -0.4, 0)); for (int i = 1; i < parts.length; i++) setPart(i, local(0, -6, 0)); return; }
        double sink = under() ? -6 : dead ? -0.6 : 0;
        setPart(0, local(3.2, 1.6 + sink, 0));
        setPart(1, local(1.4, 0.9 + sink, 0));
        for (int k = 0; k < 6; k++) setPart(2 + k, local(-1.0 - 1.45 * k, sink, 0));
    }
    private void setPart(int i, Vec3 p) {
        ParasitePart e = parts[i];
        e.xo = e.getX(); e.yo = e.getY(); e.zo = e.getZ(); e.xOld = e.getX(); e.yOld = e.getY(); e.zOld = e.getZ();
        e.setPos(p.x, p.y, p.z);
    }

    // ================================================================ 피해
    boolean hurtPart(ParasitePart part, DamageSource src, float amount) {
        if (this.level().isClientSide || !this.isAlive()) return false;
        if (part.index == 0) {
            if (mouthOpen()) {                                                                    // 약점: 벌어진 입
                amount *= BossConfig.MOUTH_MULT.get().floatValue();
                if (this.level() instanceof ServerLevel sl) sl.sendParticles(ParticleTypes.CRIT, part.getX(), part.getY() + 0.7, part.getZ(), 12, 0.4, 0.4, 0.4, 0.2);
            }
            if (held != null && ++grabHits >= BossConfig.GRAB_RELEASE_HITS.get()) release(false);
        }
        return this.hurt(src, amount);
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (!this.level().isClientSide && (under() || invuln) && !src.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        boolean ok = super.hurt(src, amount);
        if (ok && !this.level().isClientSide) {
            dmgBurrow += amount; dmgHair += amount;
            if (amount >= 15) fx(FX_CONVULSE);
            if (!phase2 && this.getHealth() <= this.getMaxHealth() * BossConfig.PHASE2_AT.get()) { phase2 = true; phase2Pending = true; }
            if (src.getEntity() instanceof LivingEntity l && l != this && this.getTarget() == null) this.setTarget(l);
            if (attack == A_TRAP) exitTrap();
        }
        return ok;
    }

    @Override public boolean canBeAffected(MobEffectInstance e) {
        MobEffect m = e.getEffect().value();
        return !(m == ModEffects.ACID_BURN.get() || m == ModEffects.BRISTLED.get() || m == MobEffects.POISON.value()) && super.canBeAffected(e);
    }

    /** 입이 벌어져 있는지 (약점): 혀·물기 예비·비명·산성·잡기·함정 속 */
    public boolean mouthOpen() {
        return (attack == A_TONGUE && atkT >= 14) || (attack == A_BITE && atkT < 15) || attack == A_ROAR || (attack == A_ACID && atkT >= 14)
                || attack == A_GRAB || attack == A_TRAP || !this.isAlive();
    }

    // ================================================================ 공격 선택
    private class BossGoal extends Goal {
        private int repath;
        BossGoal() { this.setFlags(java.util.EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP)); }
        @Override public boolean canUse() { return GiantParasiteEntity.this.isAlive(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void tick() {
            if (!(level() instanceof ServerLevel sl)) return;
            LivingEntity t = getTarget();
            if (t != null && !t.isAlive()) { setTarget(null); t = null; }
            if (attack != A_NONE) { tickAttack(sl, t); return; }
            if (t == null) { idle(); return; }
            idleT = 0;
            double dist = distanceTo(t);
            lookAt(t);
            if (phase2Pending) { begin(A_ROAR, t); return; }
            if (dmgHair >= BossConfig.HAIR_AT_DAMAGE.get()) { dmgHair = 0; begin(A_SPIN, t); return; }
            if (dmgBurrow >= BossConfig.BURROW_AT_DAMAGE.get() || (dist > 18 && deepCd <= 0)) { dmgBurrow = 0; deepCd = 200; chaseLimit = BossConfig.BURROW_CHASE.get(); begin(A_DIVE, t); return; }
            if (phase2 && leapCd <= 0 && dist < 16 && random.nextInt(3) == 0) { begin(A_LEAP, t); return; }
            if (phase2 && acidCd <= 0 && dist > 4.5 && dist < 18 && hasLineOfSight(t)) { begin(A_ACID, t); return; }
            if (biteCd <= 0 && dist <= BossConfig.BITE_RANGE.get()) { begin(A_BITE, t); return; }
            if (tongueCd <= 0 && dist <= BossConfig.TONGUE_RANGE.get() && dist > 3.0 && hasLineOfSight(t)) { begin(A_TONGUE, t); return; }
            if (--repath <= 0) { repath = 6; getNavigation().moveTo(t, dist > 6 ? 1.0 : 0.8); }
        }
    }

    private void lookAt(LivingEntity t) {
        Vec3 d = t.position().subtract(this.position()).multiply(1, 0, 1);
        if (d.lengthSqr() > 1.0E-4) atkDir = d.normalize();
        this.getLookControl().setLookAt(t, 20, 20);
    }

    private void idle() {
        if (!BossConfig.TRAP_ENABLED.get() || !this.onGround() || this.isInWater()) { idleT = 0; return; }
        if (++idleT >= BossConfig.TRAP_IDLE.get()) { idleT = 0; begin(A_TRAPDIG, null); }
    }

    private void begin(int a, LivingEntity t) {
        attack = a; atkT = 0; hitOnce.clear();
        this.getNavigation().stop();
        if (t != null) lookAt(t);
        faceAtk();
        switch (a) {
            case A_TONGUE -> { fx(FX_TONGUE); tongueCd = cd(BossConfig.TONGUE_COOLDOWN.get()); this.playSound(ModSounds.BOSS_TONGUE.get(), 2.0F, 0.8F); }
            case A_BITE -> { fx(FX_BITE); biteCd = cd(BossConfig.BITE_COOLDOWN.get()); this.playSound(ModSounds.BOSS_IDLE.get(), 2.0F, 1.3F); }
            case A_SPIN -> { fx(FX_SPIN); this.playSound(ModSounds.BOSS_HAIR.get(), 2.5F, 0.7F); }
            case A_DIVE, A_TRAPDIG -> { fx(FX_DIVE); this.playSound(ModSounds.BOSS_BURROW.get(), 2.5F, 0.8F); }
            case A_ROAR -> { phase2Pending = false; fx(FX_ROAR); this.entityData.set(FRENZY, true); applyPhase2Speed(); }
            case A_LEAP -> { leapCd = cd(BossConfig.LEAP_COOLDOWN.get()); landed = false; fx(FX_DIVE); this.playSound(ModSounds.BOSS_BURROW.get(), 2.5F, 1.1F); }
            case A_ACID -> {
                acidCd = cd(BossConfig.ACID_COOLDOWN.get()); fx(FX_ACID); acidPts.clear();
                this.playSound(ModSounds.BOSS_SPIT.get(), 1.5F, 0.6F);
                Vec3 c = t != null ? t.position() : local(8, 0, 0);
                for (int i = 0; i < BossConfig.ACID_GLOBS.get(); i++)
                    acidPts.add(i == 0 ? c : c.add((random.nextDouble() - 0.5) * 6, 0, (random.nextDouble() - 0.5) * 6));
            }
            default -> {}
        }
    }

    private void faceAtk() {
        float yaw = (float) (Mth.atan2(atkDir.z, atkDir.x) * Mth.RAD_TO_DEG) - 90.0F;
        this.setYRot(yaw); this.yBodyRot = yaw; this.yHeadRot = yaw;
    }

    private int cd(int base) { return phase2 ? Math.max(1, (int) (base * 0.75)) : base; }

    private void endAttack() { attack = A_NONE; atkT = 0; }

    private void applyPhase2Speed() {
        var s = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (s != null && s.getModifier(PHASE2_SPEED) == null)
            s.addPermanentModifier(new AttributeModifier(PHASE2_SPEED, BossConfig.PHASE2_SPEED.get() - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
    }

    // ================================================================ 공격 진행
    private void tickAttack(ServerLevel sl, LivingEntity t) {
        atkT++;
        if (attack != A_CHASE && attack != A_TRAP && attack != A_LEAP) { this.getNavigation().stop(); faceAtk(); }
        switch (attack) {
            case A_TONGUE -> {                                                                         // 1 혓바닥
                if (atkT <= 12 && t != null) { lookAt(t); tongueAim = t.position().add(0, t.getBbHeight() * 0.5, 0).subtract(mouth()).normalize(); }
                if (atkT >= 2 && atkT <= 15 && atkT % 3 == 0 && tongueAim != null) warnLine(sl, this.position(), new Vec3(tongueAim.x, 0, tongueAim.z).normalize(), BossConfig.TONGUE_RANGE.get());
                if (atkT == 14) this.playSound(ModSounds.BOSS_TONGUE.get(), 2.5F, 1.2F);
                if (atkT == 16 && tongueAim != null) tongueHit(sl);
                if (atkT >= 30) endAttack();
            }
            case A_BITE -> {                                                                           // 3 물기
                if (atkT <= 10 && t != null) lookAt(t);
                if (atkT >= 2 && atkT <= 14 && atkT % 3 == 0) warnRing(sl, local(3.3, 0, 0), 1.7);
                if (atkT == 11) { this.setDeltaMovement(atkDir.scale(0.45).add(0, 0.05, 0)); this.hasImpulse = true; }
                if (atkT == 15) {
                    this.playSound(ModSounds.BOSS_BITE.get(), 2.5F, 0.9F);
                    LivingEntity first = hitArea(sl, local(3.3, 0, 0), 1.7, -0.5, 2.8, BossConfig.BITE_DAMAGE.get().floatValue(), 0.3, 0.2);
                    if (first != null && random.nextDouble() < BossConfig.BITE_GRAB_CHANCE.get()) { startGrab(first); return; }
                }
                if (atkT >= 26) endAttack();
            }
            case A_SPIN -> {                                                                           // 4 털 털기 (젖은 개처럼 몸을 비틀어 털을 흩뿌림)
                if (atkT <= 18 && atkT % 3 == 0) warnRing(sl, this.position(), 7.0);
                if (atkT % 4 == 0 && atkT <= 18) sl.sendParticles(ParticleTypes.ASH, this.getX(), this.getY() + 1, this.getZ(), 20, 3, 0.5, 3, 0);
                if (atkT >= 18 && atkT <= 58) {
                    int per = Math.max(1, BossConfig.HAIR_COUNT.get() / 20);
                    if (atkT % 2 == 0) for (int i = 0; i < per; i++) shakeHair(sl, bodyPoint(), 0.75 + random.nextDouble() * 0.45, 0.15 + random.nextDouble() * 0.35);
                    if (atkT % 8 == 0) this.playSound(ModSounds.BOSS_HAIR.get(), 2.0F, 1.0F + random.nextFloat() * 0.3F);
                    if (atkT % 10 == 0) this.playSound(ModSounds.BOSS_SWEEP.get(), 2.0F, 0.8F);
                }
                if (atkT >= 64) endAttack();
            }
            case A_DIVE -> {                                                                           // 2 땅속으로 → 추적
                if (atkT % 3 == 0) dust(sl, local(3.0, 0, 0), 12);
                if (atkT == 12) { this.entityData.set(UNDER, true); }
                if (atkT == 22) { this.setInvisible(true); attack = A_CHASE; atkT = 0; warnT = 0; burrowPos = null; }
            }
            case A_CHASE -> tickChase(sl, t);
            case A_ERUPT -> {
                if (atkT == 10) {                                                                      // 앞으로 덮침 (모델: 턱 끝 앞 3.8)
                    this.playSound(ModSounds.BOSS_SLAM.get(), 2.5F, 1.1F);
                    LivingEntity first = hitArea(sl, local(3.8, 0, 0), 2.0, -0.5, 2.5, BossConfig.CRASH_DAMAGE.get().floatValue(), 0.6, 0.3);
                    dust(sl, local(3.8, 0, 0), 30);
                    if (first == null && burrowFirst != null && burrowFirst.isAlive()) first = burrowFirst;
                    if (first != null && first.isAlive() && random.nextDouble() < BossConfig.GRAB_CHANCE.get()) { burrowFirst = null; startGrab(first); return; }
                }
                if (atkT >= 26) { burrowFirst = null; endAttack(); }
            }
            case A_GRAB -> tickGrab(sl);
            case A_ROAR -> {                                                                           // 2페이즈 비명
                if (atkT == 8) { this.playSound(ModSounds.BOSS_ROAR.get(), 4.0F, 0.7F); shake(sl, 60); }
                if (atkT % 5 == 0 && atkT > 8 && atkT < 42) sl.sendParticles(ParticleTypes.SONIC_BOOM, this.getX(), this.getY() + 5, this.getZ(), 1, 0, 0, 0, 0);
                if (atkT >= 48) {
                    int lo = BossConfig.SLAM_COUNT_MIN.get(), hi = Math.max(lo, BossConfig.SLAM_COUNT_MAX.get());
                    slamsLeft = lo + random.nextInt(hi - lo + 1); attack = A_SLAMS; atkT = 0;
                }
            }
            case A_SLAMS -> {                                                                          // 앞뒤좌우로 머리 내리치기
                int c = (atkT - 1) % 18;
                if (c == 0) {
                    float y = (float) (random.nextInt(4) * Math.PI / 2);                                // 0 앞, π/2 오른쪽, π 뒤, 3π/2 왼쪽
                    this.entityData.set(SLAMYAW, y > Math.PI ? y - (float) (Math.PI * 2) : y);
                    fx(FX_SLAM);
                }
                Vec3 p = slamPoint();
                if (c >= 1 && c <= 8 && c % 3 == 1) warnRing(sl, p, BossConfig.SLAM_RADIUS.get());
                if (c == 9) {
                    this.playSound(ModSounds.BOSS_SLAM.get(), 3.0F, 0.75F + random.nextFloat() * 0.2F);
                    hitArea(sl, p, BossConfig.SLAM_RADIUS.get(), -1.0, 3.0, BossConfig.SLAM_DAMAGE.get().floatValue(), 0.5, 0.45);
                    dust(sl, p, 50); ringDust(sl, p, BossConfig.SLAM_RADIUS.get());
                    shake(sl, 30);
                    breakAround(sl, p);
                }
                if (c == 17 && --slamsLeft <= 0) endAttack();
            }
            case A_LEAP -> tickLeap(sl, t);
            case A_ACID -> {                                                                           // 2페이즈 추가 2: 산성 분비물
                if (atkT <= 16 && atkT % 3 == 0) for (Vec3 q : acidPts) warnRing(sl, q, 1.3);
                if (atkT % 4 == 0 && atkT < 16) sl.sendParticles(new DustParticleOptions(new Vector3f(0.55F, 0.7F, 0.1F), 1.5F), mouth().x, mouth().y, mouth().z, 4, 0.4, 0.3, 0.4, 0);
                int k = (atkT - 16) / 3;
                if (atkT >= 16 && (atkT - 16) % 3 == 0 && k < acidPts.size()) {
                    if (k == 0) this.playSound(ModSounds.BOSS_SPIT.get(), 2.5F, 1.0F);
                    lob(sl, mouth(), acidPts.get(k));
                }
                if (atkT >= 16 + acidPts.size() * 3 + 10) endAttack();
            }
            case A_TRAPDIG -> {                                                                        // 개미지옥: 땅을 파고 들어가 머리 끝만 내놓음
                if (atkT % 3 == 0) dust(sl, this.position(), 16);
                if (atkT == 12) this.entityData.set(UNDER, true);
                if (atkT == 26) { trapPos = this.position(); this.entityData.set(UNDER, false); this.entityData.set(TRAP, true); attack = A_TRAP; atkT = 0; }
            }
            case A_TRAP -> tickTrap(sl, t);
            default -> endAttack();
        }
    }

    private LivingEntity burrowFirst;

    /** 땅속 추적: 상대 발밑까지 기어가 균열 경고 → 솟구침 */
    private void tickChase(ServerLevel sl, LivingEntity t) {
        if (burrowPos == null) {
            if (t != null && t.isAlive()) {
                this.getNavigation().moveTo(t, BossConfig.UNDER_SPEED.get());
                if (this.getNavigation().isDone()) this.getMoveControl().setWantedPosition(t.getX(), t.getY(), t.getZ(), BossConfig.UNDER_SPEED.get());
            }
            if (atkT % 12 == 0) sl.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ROOTED_DIRT_BREAK, this.getSoundSource(), 1.5F, 0.5F);
            boolean near = t != null && this.position().subtract(t.position()).horizontalDistance() < 1.5;
            if (near || atkT >= chaseLimit || t == null) {
                burrowPos = t != null ? t.position() : this.position();
                if (t != null) lookAt(t);
                warnT = 0; this.getNavigation().stop();
            }
            return;
        }
        this.getNavigation().stop();
        warnT++;
        if (warnT % 3 == 0) { warnRing(sl, burrowPos, 2.5); dust(sl, burrowPos, 10); }
        if (warnT % 6 == 0) sl.playSound(null, burrowPos.x, burrowPos.y, burrowPos.z, SoundEvents.ROOTED_DIRT_BREAK, this.getSoundSource(), 1.5F, 0.5F);
        if (warnT >= BossConfig.BURROW_WARN.get()) erupt(sl, burrowPos, t, BossConfig.ERUPT_DAMAGE.get().floatValue());
    }

    /** 솟구침: 자리로 옮겨 수직으로 튀어나오며 반경 2.5 피해 + 띄움, 10틱째 앞으로 덮침 */
    private void erupt(ServerLevel sl, Vec3 at, LivingEntity t, float dmg) {
        this.moveTo(at.x, at.y, at.z, this.getYRot(), 0);
        if (t != null) lookAt(t);
        faceAtk();
        this.entityData.set(UNDER, false); this.entityData.set(TRAP, false); this.setInvisible(false);
        fx(FX_ERUPT);
        this.playSound(ModSounds.BOSS_EMERGE.get(), 3.0F, 0.9F);
        sl.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y + 0.5, at.z, 3, 0.6, 0.3, 0.6, 0);
        dust(sl, at, 80); ringDust(sl, at, 2.5);
        burrowFirst = hitArea(sl, at, 2.5, -1.0, 3.0, dmg, 0.2, 0.85);
        breakAround(sl, at);
        attack = A_ERUPT; atkT = 0;
    }

    // ---------------------------------------------------------------- 물어 흔들어 던지기
    private void startGrab(LivingEntity e) {
        if (e.getBbWidth() > 2.0F) return;
        held = e; grabHits = 0;
        if (e.getVehicle() != null) e.stopRiding();
        this.entityData.set(HOLD, e.getId());
        fx(FX_GRAB);
        this.playSound(ModSounds.BOSS_BITE.get(), 2.5F, 0.7F);
        attack = A_GRAB; atkT = 0;
    }

    private void tickGrab(ServerLevel sl) {
        LivingEntity g = held;
        if (g == null || !g.isAlive() || g.distanceTo(this) > 8) { release(false); endAttack(); return; }
        if (atkT <= 30) {
            double side = Math.sin(this.tickCount * 1.7) * 1.4;                                        // 머리를 세게 흔듦 (모델과 같은 주기)
            Vec3 want = local(2.0, 1.8, side).subtract(0, g.getBbHeight() * 0.5, 0);           // 모델에서 잰 턱 끝 (앞 1.1~2.5, 위 2.5)
            g.setDeltaMovement(want.subtract(g.position()).scale(0.55)); g.hurtMarked = true; g.fallDistance = 0;
            if (atkT % 10 == 0) { g.invulnerableTime = 0; g.hurt(this.damageSources().mobAttack(this), BossConfig.GRAB_DAMAGE.get().floatValue()); blood(g.position().add(0, 1, 0), 10, 0.4); }
            if (atkT % 8 == 0) this.playSound(ModSounds.BOSS_HURT.get(), 1.2F, 1.4F);
        }
        if (atkT == 31) release(true);
        if (atkT >= 40) endAttack();
    }

    private void release(boolean thrown) {
        LivingEntity g = held;
        held = null; this.entityData.set(HOLD, -1);
        if (g != null && thrown && g.isAlive()) {
            float yr = this.getYRot() * Mth.DEG_TO_RAD;
            double a = yr + (random.nextBoolean() ? 1 : -1) * (Math.PI * 0.5 + random.nextDouble() * 0.6);
            double sp = BossConfig.THROW_SPEED.get();
            g.invulnerableTime = 0;
            g.hurt(this.damageSources().mobAttack(this), BossConfig.THROW_DAMAGE.get().floatValue());
            g.setDeltaMovement(-Math.sin(a) * sp, 0.55 + sp * 0.2, Math.cos(a) * sp); g.hurtMarked = true;
            this.playSound(ModSounds.BOSS_SWEEP.get(), 2.0F, 1.2F);
        }
    }

    // ---------------------------------------------------------------- 2페이즈 추가 1: 솟구쳐 털기
    private void tickLeap(ServerLevel sl, LivingEntity t) {
        if (atkT < 20) { this.getNavigation().stop(); if (atkT % 3 == 0) dust(sl, local(3, 0, 0), 12); }
        if (atkT == 10) this.entityData.set(UNDER, true);
        if (atkT == 20) {                                                                              // 공중으로 솟구침 (무적)
            this.entityData.set(UNDER, false); this.setInvisible(false); invuln = true;
            fx(FX_LEAP);
            this.playSound(ModSounds.BOSS_EMERGE.get(), 3.0F, 1.1F);
            dust(sl, this.position(), 60); ringDust(sl, this.position(), 3);
            hitArea(sl, this.position(), 2.5, -1.0, 3.0, BossConfig.ERUPT_DAMAGE.get().floatValue() * 0.6F, 0.2, 0.9);
            this.setDeltaMovement(0, BossConfig.LEAP_POWER.get(), 0); this.hasImpulse = true;
        }
        if (atkT > 20 && !landed) {
            if (atkT >= 30 && atkT <= 48 && atkT % 2 == 0) {                                            // 몸을 털며 털 발사
                for (int i = 0; i < 4; i++) shakeHair(sl, this.position().add(0, 1.5 + random.nextDouble() * 3, 0), 0.6 + random.nextDouble() * 0.4, -0.25 + random.nextDouble() * 0.4);
                if (atkT % 6 == 0) this.playSound(ModSounds.BOSS_HAIR.get(), 2.0F, 1.2F);
            }
            if ((atkT > 28 && this.onGround()) || atkT > 140) {                                        // 착지
                landed = true; invuln = false;
                this.playSound(ModSounds.BOSS_SLAM.get(), 3.0F, 0.7F);
                dust(sl, this.position(), 60); ringDust(sl, this.position(), 3.5); shake(sl, 30);
                hitArea(sl, this.position(), 3.5, -1.0, 2.5, BossConfig.SLAM_DAMAGE.get().floatValue() * 0.6F, 0.6, 0.4);
                atkT = 100;
            }
        }
        if (landed && atkT == 104) { fx(FX_DIVE); this.playSound(ModSounds.BOSS_BURROW.get(), 2.5F, 0.9F); }   // 다시 땅속으로 → 짧게 추적 후 솟아오름
        if (landed && atkT == 116) this.entityData.set(UNDER, true);
        if (landed && atkT == 126) { this.setInvisible(true); attack = A_CHASE; atkT = 0; burrowPos = null; chaseLimit = 40; }
    }

    // ---------------------------------------------------------------- 개미지옥
    private void tickTrap(ServerLevel sl, LivingEntity t) {
        this.getNavigation().stop();
        if (trapPos == null) trapPos = this.position();
        double R = BossConfig.TRAP_RADIUS.get();
        if (atkT % 2 == 0) {                                                                           // 가운데로 흘러내리는 흙
            double a = random.nextDouble() * Math.PI * 2, r = R * (0.3 + random.nextDouble() * 0.7);
            Vec3 p = trapPos.add(Math.cos(a) * r, 0.1, Math.sin(a) * r);
            Vec3 v = trapPos.subtract(p).normalize().scale(0.12);
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, groundAt(sl, p)), p.x, p.y, p.z, 0, v.x, -0.02, v.z, 1.0);
        }
        if (atkT % 40 == 0) {
            sl.playSound(null, trapPos.x, trapPos.y, trapPos.z, SoundEvents.SAND_STEP, this.getSoundSource(), 1.0F, 0.6F);
            double L = BossConfig.TRAP_LURE_RADIUS.get();                                             // 동물을 꾀어 들임
            if (L > 0) for (Animal an : sl.getEntitiesOfClass(Animal.class, new AABB(trapPos, trapPos).inflate(L, 4, L)))
                an.getNavigation().moveTo(trapPos.x, trapPos.y, trapPos.z, 1.0);
        }
        LivingEntity victim = null;
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(trapPos, trapPos).inflate(R, 3, R),
                e -> e != this && e.isAlive() && !InfectedHumanEntity.isInfected(e) && !(e instanceof GiantParasiteEntity) && !e.isSpectator())) {
            if (e instanceof net.minecraft.world.entity.player.Player pl && pl.isCreative()) continue;
            Vec3 d = trapPos.subtract(e.position()).multiply(1, 0, 1);
            double dist = d.length();
            if (dist > R) continue;
            if (dist < 1.8) { victim = e; continue; }
            double f = BossConfig.TRAP_PULL.get() * (0.4 + (1.0 - dist / R));
            e.setDeltaMovement(e.getDeltaMovement().add(d.normalize().scale(f)).add(0, -0.02, 0)); e.hurtMarked = true;
            if (e.tickCount % 10 == 0) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 15, 1, false, false));
        }
        if (victim != null) { erupt(sl, trapPos, victim, BossConfig.TRAP_BITE_DAMAGE.get().floatValue()); if (InfectedHumanEntity.isPrey(victim)) this.setTarget(victim); return; }
        if (t != null) {                                                                               // 상대가 함정 밖에서 버티면 결국 솟아나옴
            if (t.position().subtract(trapPos).horizontalDistance() > R) { if (++warnT > 80) exitTrap(); }
            else warnT = 0;
        }
    }

    private void exitTrap() {
        if (!(this.level() instanceof ServerLevel sl) || trapPos == null) { this.entityData.set(TRAP, false); endAttack(); return; }
        LivingEntity t = getTarget();
        erupt(sl, trapPos, t, BossConfig.ERUPT_DAMAGE.get().floatValue() * 0.5F);
    }

    // ---------------------------------------------------------------- 판정 도우미
    private Vec3 mouth() { return local(3.8, 1.8, 0); }

    /** 2페이즈 머리 내리치기 자리 (모델: 머리 2.6칸, sdy 방향 — 0 앞, +π/2 오른쪽) */
    private Vec3 slamPoint() {
        double y = this.entityData.get(SLAMYAW);
        return local(Math.cos(y) * 2.5, 0, Math.sin(y) * 2.5);
    }

    /** 원기둥 안의 상대에게 피해 + 밀치기/띄우기. 처음 맞은 상대를 돌려줌 */
    private LivingEntity hitArea(ServerLevel sl, Vec3 c, double R, double y0, double y1, float dmg, double push, double up) {
        LivingEntity first = null;
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(c.x - R - 1, c.y + y0, c.z - R - 1, c.x + R + 1, c.y + y1, c.z + R + 1), this::isFoe)) {
            if (e.position().subtract(c).horizontalDistance() > R + e.getBbWidth() * 0.5) continue;
            if (e.hurt(this.damageSources().mobAttack(this), dmg)) {
                Vec3 k = e.position().subtract(c).multiply(1, 0, 1);
                k = k.lengthSqr() > 1.0E-4 ? k.normalize() : atkDir;
                e.setDeltaMovement(e.getDeltaMovement().add(k.x * push, up, k.z * push)); e.hurtMarked = true;
                blood(e.position().add(0, e.getBbHeight() * 0.6, 0), 10, 0.3);
                if (first == null) first = e;
            }
        }
        return first;
    }

    private void tongueHit(ServerLevel sl) {
        Vec3 a = mouth(), b = a.add(tongueAim.scale(Math.max(0.5, BossConfig.TONGUE_RANGE.get() - 3.8)));
        for (double s = 0; s <= 1.0; s += 0.08) { Vec3 p = a.lerp(b, s); sl.sendParticles(new DustParticleOptions(new Vector3f(0.6F, 0.08F, 0.1F), 1.5F), p.x, p.y, p.z, 1, 0.05, 0.05, 0.05, 0); }
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(a, b).inflate(1.0), this::isFoe)) {
            if (e.getBoundingBox().inflate(0.6).clip(a, b).isEmpty() && !e.getBoundingBox().inflate(0.6).contains(a)) continue;
            if (e.hurt(this.damageSources().mobAttack(this), BossConfig.TONGUE_DAMAGE.get().floatValue())) {
                blood(e.position().add(0, e.getBbHeight() * 0.6, 0), 14, 0.3);
                if (random.nextDouble() < BossConfig.LEECH_CHANCE.get()) {
                    leech.put(e.getId(), BossConfig.LEECH_TICKS.get());
                    this.playSound(ModSounds.BOSS_TONGUE.get(), 1.5F, 0.6F);
                }
            }
        }
    }

    private void tickLeech(ServerLevel sl) {
        if (leech.isEmpty()) return;
        var it = leech.entrySet().iterator();
        while (it.hasNext()) {
            var en = it.next();
            Entity e = sl.getEntity(en.getKey());
            int left = en.getValue() - 1;
            if (!(e instanceof LivingEntity le) || !le.isAlive() || le.distanceTo(this) > 24 || left <= 0 || !this.isAlive()) { it.remove(); continue; }
            en.setValue(left);
            Vec3 from = le.position().add(0, le.getBbHeight() * 0.6, 0), to = under() ? this.position() : local(3.2, 1.6, 0);
            if (left % 2 == 0) { Vec3 p = from.lerp(to, random.nextDouble()); sl.sendParticles(new DustParticleOptions(new Vector3f(0.7F, 0.04F, 0.08F), 1.0F), p.x, p.y, p.z, 1, 0.05, 0.05, 0.05, 0); }
            if (left % 10 == 0) {
                float d = BossConfig.LEECH_DAMAGE.get().floatValue();
                le.invulnerableTime = 0;
                if (le.hurt(this.damageSources().indirectMagic(this, this), d)) this.heal(d * BossConfig.LEECH_HEAL.get().floatValue());
            }
        }
    }

    private Vec3 bodyPoint() {
        double f = -7.0 + random.nextDouble() * 10.5;
        return local(f, 0.8 + random.nextDouble() * (f > 0 ? 1.6 : 0.4), 0);
    }

    /** 개가 물을 털듯: 몸이 지금 돌아가는 쪽(모델의 털기와 같은 주기, 초당 약 2.4번)으로 몸통 옆으로 흩뿌림 */
    private void shakeHair(ServerLevel sl, Vec3 from, double sp, double up) {
        double side = Math.sin(this.tickCount * 0.75) >= 0 ? -1 : 1;                 // 몸이 지금 돌아가는 쪽 (+1 오른쪽)
        if (random.nextInt(4) == 0) side = -side;
        double yaw = (this.getYRot() + 90.0) * Mth.DEG_TO_RAD;                       // 몸 앞 방향 각 (월드 atan2 기준)
        double ang = yaw - side * Math.PI / 2 + (random.nextDouble() - 0.5) * 1.4;
        shootHair(sl, from, ang, sp, up);
    }

    private void shootHair(ServerLevel sl, Vec3 from, double ang, double sp, double up) {
        WormProjectile.shoot(sl, this, WormProjectile.BRISTLE, from, new Vec3(Math.cos(ang) * sp, up, Math.sin(ang) * sp));
    }

    /** 포물선: 18틱 뒤에 그 자리에 떨어지도록 */
    private void lob(ServerLevel sl, Vec3 from, Vec3 to) {
        double T = 18, g = 0.045;
        Vec3 v = new Vec3((to.x - from.x) / T, (to.y - from.y + 0.5 * g * T * T) / T, (to.z - from.z) / T);
        WormProjectile.shoot(sl, this, WormProjectile.ACID, from, v);
    }

    public void addPuddle(Vec3 p) { puddles.add(new double[]{p.x, Math.floor(p.y + 0.01), p.z, BossConfig.PUDDLE_TICKS.get()}); }

    /** 보스가 없을 때 떨어진 산성 덩어리: 바닐라 효과 구름 */
    public static void orphanPuddle(ServerLevel sl, Vec3 p) {
        var c = new net.minecraft.world.entity.AreaEffectCloud(sl, p.x, p.y, p.z);
        c.setRadius(1.3F); c.setDuration(BossConfig.PUDDLE_TICKS.get()); c.setRadiusPerTick(0);
        c.setParticle(new DustParticleOptions(new Vector3f(0.5F, 0.66F, 0.08F), 1.2F));
        c.addEffect(new MobEffectInstance(ModEffects.ACID_BURN, BossConfig.ACID_BURN_TICKS.get(), 0));
        sl.addFreshEntity(c);
    }

    private void tickPuddles(ServerLevel sl) {
        for (int i = puddles.size() - 1; i >= 0; i--) {
            double[] p = puddles.get(i);
            if (--p[3] <= 0) { puddles.remove(i); continue; }
            if (((int) p[3]) % 3 == 0) sl.sendParticles(new DustParticleOptions(new Vector3f(0.5F, 0.66F, 0.08F), 1.2F), p[0], p[1] + 0.05, p[2], 3, 0.6, 0.0, 0.6, 0);
            if (((int) p[3]) % 10 == 0) sl.sendParticles(ParticleTypes.BUBBLE_POP, p[0], p[1] + 0.1, p[2], 2, 0.5, 0, 0.5, 0);
            if (((int) p[3]) % 20 == 0)
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(p[0] - 1.3, p[1] - 0.5, p[2] - 1.3, p[0] + 1.3, p[1] + 1.0, p[2] + 1.3), this::isFoe)) {
                    e.invulnerableTime = 0;
                    e.hurt(this.damageSources().magic(), BossConfig.PUDDLE_DAMAGE.get().floatValue());
                    int bt = BossConfig.ACID_BURN_TICKS.get();
                    if (bt > 0) e.addEffect(new MobEffectInstance(ModEffects.ACID_BURN, bt, 0));
                }
        }
    }

    /** 땅 흔들림: 근처 플레이어 화면·손 떨림 + 잠깐 느려짐 */
    private void shake(ServerLevel sl, int ticks) {
        double R = BossConfig.SHAKE_RADIUS.get();
        for (ServerPlayer p : sl.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(R))) {
            p.addEffect(new MobEffectInstance(ModEffects.TREMOR, ticks, 0, false, false, true));
            if (p.onGround() && p.distanceTo(this) < R * 0.5) { p.setDeltaMovement(p.getDeltaMovement().add(0, 0.25, 0)); p.hurtMarked = true; }
        }
    }

    private void breakAround(ServerLevel sl, Vec3 p) {
        if (!BossConfig.BREAK_BLOCKS.get() || !net.neoforged.neoforge.event.EventHooks.canEntityGrief(sl, this)) return;
        BlockPos c = BlockPos.containing(p);
        for (BlockPos b : BlockPos.betweenClosed(c.offset(-1, -1, -1), c.offset(1, 1, 1))) {
            BlockState st = sl.getBlockState(b);
            if (!st.isAir() && st.getDestroySpeed(sl, b) >= 0 && st.getDestroySpeed(sl, b) <= 0.6F) sl.destroyBlock(b, false, this);
        }
    }

    private boolean isFoe(LivingEntity e) { return e != this && e.isAlive() && InfectedHumanEntity.isPrey(e); }

    private BlockState groundAt(ServerLevel sl, Vec3 p) {
        BlockState st = sl.getBlockState(BlockPos.containing(p).below());
        return st.isAir() ? Blocks.DIRT.defaultBlockState() : st;
    }
    private void dust(ServerLevel sl, Vec3 p, int n) {
        sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, groundAt(sl, p)), p.x, p.y + 0.2, p.z, n, 0.7, 0.2, 0.7, 0.15);
    }
    private void ringDust(ServerLevel sl, Vec3 c, double R) {
        for (int i = 0; i < 24; i++) { double a = i * Math.PI / 12; sl.sendParticles(ParticleTypes.CLOUD, c.x + Math.cos(a) * R, c.y + 0.2, c.z + Math.sin(a) * R, 1, 0, 0.02, 0, 0.01); }
    }
    private void blood(Vec3 at, int n, double spread) {
        if (this.level() instanceof ServerLevel sl) sl.sendParticles(new DustParticleOptions(new Vector3f(0.45F, 0.02F, 0.05F), 1.6F), at.x, at.y, at.z, n, spread, spread, spread, 0.0);
    }

    private static final DustParticleOptions WARN = new DustParticleOptions(new Vector3f(0.85F, 0.05F, 0.05F), 1.3F);
    private void warnRing(ServerLevel sl, Vec3 c, double R) {
        if (!BossConfig.TELEGRAPH.get()) return;
        int n = Math.max(8, (int) (R * 9));
        for (int i = 0; i < n; i++) { double a = i * Math.PI * 2 / n; sl.sendParticles(WARN, c.x + Math.cos(a) * R, c.y + 0.15, c.z + Math.sin(a) * R, 1, 0, 0, 0, 0); }
    }
    private void warnLine(ServerLevel sl, Vec3 c, Vec3 dir, double L) {
        if (!BossConfig.TELEGRAPH.get()) return;
        for (double d = 1.0; d <= L; d += 0.6) sl.sendParticles(WARN, c.x + dir.x * d, c.y + 0.15, c.z + dir.z * d, 1, 0, 0, 0, 0);
    }

    // ================================================================ 틱
    @Override
    public void aiStep() {
        super.aiStep();
        placeParts();
        if (!(this.level() instanceof ServerLevel sl)) return;
        if (tongueCd > 0) tongueCd--; if (biteCd > 0) biteCd--; if (leapCd > 0) leapCd--; if (acidCd > 0) acidCd--; if (deepCd > 0) deepCd--;
        tickLeech(sl);
        tickPuddles(sl);
        bossBar.setProgress(this.getHealth() / this.getMaxHealth());
        if (this.tickCount % 140 == 0 && attack == A_NONE && random.nextInt(3) == 0) this.playSound(ModSounds.BOSS_IDLE.get(), 1.5F, 0.7F + random.nextFloat() * 0.3F);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            underAO = underA; trapAO = trapA; holdAO = holdA; frenzyAO = frenzyA;
            underA += ((under() ? 1.0F : 0.0F) - underA) * 0.25F;
            trapA += ((trapped() ? 1.0F : 0.0F) - trapA) * (trapped() ? 0.08F : 0.4F);
            holdA += ((this.entityData.get(HOLD) >= 0 ? 1.0F : 0.0F) - holdA) * 0.3F;
            frenzyA += ((this.entityData.get(FRENZY) ? 1.0F : 0.0F) - frenzyA) * 0.1F;
            trackTravel();
            if (this.isAlive()) trailParticles();
        }
    }

    /** 클라이언트: 실제로 움직인 거리 (몸의 기어가는 물결을 이 거리에 맞춰 돌림 → 발이 미끄러지지 않음) */
    private double travel, travelO;
    private float moveA, moveAO;
    private double stepX, stepZ;                                                        // 이번 틱에 실제로 움직인 양 (블록)

    private void trackTravel() {
        travelO = travel; moveAO = moveA;
        double dx = this.getX() - this.xo, dz = this.getZ() - this.zo;
        double d = Math.sqrt(dx * dx + dz * dz);
        if (d > 1.0) { d = 0; dx = 0; dz = 0; }                                         // 순간이동(솟구침 자리 옮김)은 빼고
        stepX = dx; stepZ = dz;
        travel += d;
        moveA += ((float) Math.min(1.0, d / 0.15) - moveA) * 0.3F;
    }
    public float getTravel(float pt) { return (float) Mth.lerp(Mth.clamp(pt, 0, 1), travelO, travel); }
    public float getMoveAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0, 1), moveAO, moveA); }

    /** 클라이언트: 흙 입자가 몸을 따라다님 — 몸이 이번 틱에 실제로 움직인 만큼의 속도로 함께 흘러가고,
     *  빨리 움직일수록 많이 튐 (멈추면 거의 없음) */
    private void trailParticles() {
        if (trapped()) return;
        double sp = Math.sqrt(stepX * stepX + stepZ * stepZ);
        BlockState st = this.level().getBlockState(this.blockPosition().below());
        if (st.isAir()) st = Blocks.DIRT.defaultBlockState();
        BlockParticleOption o = new BlockParticleOption(ParticleTypes.BLOCK, st);
        int n = (int) Math.min(6, Math.round(sp * 20));
        if (under()) {                                                                  // 땅속: 지나가는 자리 위로 흙이 불룩
            if (sp < 0.01) { if (this.tickCount % 4 != 0) return; n = 1; }
            for (int i = 0; i < n + 2; i++)
                com.example.encroach.client.WormTrailFx.spawn(o, this.getX() + random.nextGaussian() * 0.45, this.getY() + 0.05, this.getZ() + random.nextGaussian() * 0.45,
                        stepX, 0.10 + random.nextDouble() * 0.10, stepZ, 10 + random.nextInt(6));
        } else if (sp > 0.005 && this.onGround() && attack != A_SPIN) {                 // 땅 위: 배가 끌리는 자리마다
            for (int i = 0; i < Math.max(1, n); i++) {
                Vec3 p = local(1.0 - random.nextDouble() * 10.0, 0.05, random.nextGaussian() * 0.3);
                com.example.encroach.client.WormTrailFx.spawn(o, p.x, p.y, p.z, stepX * (0.9 + random.nextDouble() * 0.2), 0.03 + random.nextDouble() * 0.04,
                        stepZ * (0.9 + random.nextDouble() * 0.2), 8 + random.nextInt(6));
            }
        }
    }

    @Override public boolean isNoGravity() { return under() || super.isNoGravity(); }
    @Override protected void checkFallDamage(double y, boolean onGround, BlockState st, BlockPos p) {}
    @Override public boolean causeFallDamage(float d, float m, DamageSource s) { return false; }

    // ---------------------------------------------------------------- 사망: 몸부림치다 둘둘 말림 → 사체
    private static final int DEATH_ANIM = 80;
    @Override
    protected void tickDeath() {
        ++this.deathTime;
        placeParts();
        if (this.deathTime == 1) {
            bossBar.setProgress(0); this.playSound(ModSounds.BOSS_DEATH.get(), 3.0F, 1.0F);
            release(false); attack = A_NONE; this.entityData.set(UNDER, false); this.entityData.set(TRAP, false); this.setInvisible(false); leech.clear();
        }
        if (this.deathTime % 8 == 0 && this.deathTime < DEATH_ANIM) blood(this.position().add(0, 1.0, 0), 12, 1.5);
        if (this.deathTime >= DEATH_ANIM + BossConfig.CORPSE_TICKS.get() && !this.level().isClientSide && !this.isRemoved()) {
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.remove(Entity.RemovalReason.KILLED);
        }
    }
    public float getDeathAnim(float pt) { return this.deathTime <= 0 ? 0 : Mth.clamp((this.deathTime + Mth.clamp(pt, 0, 1)) / DEATH_ANIM, 0, 1); }

    // ---------------------------------------------------------------- 연출 신호 · 모델용 값
    private void fx(int i) { this.level().broadcastEntityEvent(this, (byte) (100 + i)); }
    @Override
    public void handleEntityEvent(byte id) {
        if (id >= 100 && id < 100 + NFX) fxStart[id - 100] = this.tickCount;
        else super.handleEntityEvent(id);
    }
    public float getFxT(int i, float pt) { return Math.min(10000.0F, this.tickCount - fxStart[i] + Mth.clamp(pt, 0, 1)); }
    public float getUnderAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0, 1), underAO, underA); }
    public float getTrapAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0, 1), trapAO, trapA); }
    public float getHoldAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0, 1), holdAO, holdA); }
    public float getFrenzyAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0, 1), frenzyAO, frenzyA); }
    public float getSlamYaw() { return this.entityData.get(SLAMYAW); }

    // ---------------------------------------------------------------- 보스 바 · 저장 · 소리 · 스폰
    @Override public void startSeenByPlayer(ServerPlayer p) { super.startSeenByPlayer(p); bossBar.addPlayer(p); }
    @Override public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); bossBar.removePlayer(p); }
    @Override public void setCustomName(Component c) { super.setCustomName(c); if (c != null) bossBar.setName(c); }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Phase2", phase2); tag.putBoolean("Phase2Pending", phase2Pending);
        tag.putFloat("DmgBurrow", dmgBurrow); tag.putFloat("DmgHair", dmgHair);
    }
    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        phase2 = tag.getBoolean("Phase2"); phase2Pending = tag.getBoolean("Phase2Pending");
        dmgBurrow = tag.getFloat("DmgBurrow"); dmgHair = tag.getFloat("DmgHair");
        if (phase2 && !phase2Pending) { this.entityData.set(FRENZY, true); applyPhase2Speed(); }
        if (this.hasCustomName()) bossBar.setName(this.getDisplayName());
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance diff, MobSpawnType reason, SpawnGroupData data) {
        SpawnGroupData d = super.finalizeSpawn(level, diff, reason, data);
        this.playSound(ModSounds.BOSS_APPEAR.get(), 4.0F, 1.0F);                               // 등장: 땅 울림
        if (level instanceof ServerLevel sl) { dust(sl, this.position(), 80); shake(sl, 60); }
        return d;
    }

    @Override protected SoundEvent getAmbientSound() { return null; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return ModSounds.BOSS_HURT.get(); }
    @Override protected SoundEvent getDeathSound() { return null; }
    @Override protected float getSoundVolume() { return 2.0F; }
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override public boolean canChangeDimensions(Level from, Level to) { return false; }
    @Override protected boolean canRide(Entity e) { return false; }
    @Override public boolean isAlliedTo(Entity other) { return InfectedHumanEntity.isInfected(other) || super.isAlliedTo(other); }
    @Override public boolean canAttack(LivingEntity t) { return !InfectedHumanEntity.isInfected(t) && super.canAttack(t); }
    @Override protected boolean shouldDropLoot() { return true; }                               // 드롭 테이블은 비어 있음 (보류)

    /** 자연 스폰: 레드 문 밤에만, 낮은 확률 */
    public static boolean spawnRule(EntityType<GiantParasiteEntity> t, ServerLevelAccessor l, MobSpawnType r, BlockPos p, RandomSource rnd) {
        return l.getDifficulty() != Difficulty.PEACEFUL && RedMoon.active() && l.getLevel().isNight()
                && Monster.isDarkEnoughToSpawn(l, p, rnd) && rnd.nextDouble() < BossConfig.RED_MOON_CHANCE.get();
    }

    /** 마을 웨이브 마지막 보스로 부를 때 (웨이브 기능이 생기면 여기서 부름) */
    public static GiantParasiteEntity spawnWaveBoss(ServerLevel level, BlockPos pos) {
        GiantParasiteEntity e = com.example.encroach.entity.ModEntities.GIANT_PARASITE.get().create(level);
        if (e == null) return null;
        e.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.random.nextFloat() * 360, 0);
        e.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
        level.addFreshEntity(e);
        return e;
    }
}
