package com.example.encroach.entity.infected;

import com.example.encroach.effect.MyceliumEffect;
import net.minecraft.core.BlockPos;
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
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.*;

/**
 * 심연의 장로 (Abyssal Elder) — 바다 보스. 체력 1500, 렌더러 4배 (몸통 약 4칸, 꼬리까지 약 14칸), 히트박스 4.5 × 4.8.
 * 오랜 세월 썩은 늙은 가디언의 시체를 균사가 차지해 되살린 것. 눈 대신 네 갈래로 갈라지는 아가리, 그 안 목구멍 핵에서 음파·스파크.
 *
 * ■ 기본 지침 — 식별: 96칸 안 바다(물속·물 위 배)에 들어온 모든 생명체를 시야와 상관없이 알아챔.
 *   처음 들어온 플레이어에게는 "무언가 당신을 인식했다" 문구 + 먼 울음. 위협 거리 밖이면 공격하지 않고 30칸 둘레를 맴돌며 따라다님(스토킹)
 * ■ 예외 — 위협: 24칸 안으로 들어오거나 먼저 공격하면 선제 공격. 56칸 밖으로 벗어나면 다시 스토킹
 * ■ 공격 지침 — 교란 기동: 공격 사이에는 대상 둘레 8~14칸을 매우 빠르게 맴돌며(1페이즈 틱당 0.95, 2페이즈 1.25칸) 수시로 방향을 뒤집고
 *   위아래로 출렁여 움직임을 읽기 어렵게 함
 * ■ 1페이즈 기술 (2.5초마다 하나)
 *   교란  : 대상을 스치듯 3번 가로지름(20틱씩). 지나갈 때 6칸 안: 피해 6 + 구속 II 2초 + 어둠 2.5초 + 옆으로 휩쓸림 + 거품 장막
 *   돌진  : 16틱 예비(몸을 빼고 꼬리를 맒) → 14틱 돌진(틱당 1.9칸). 아가리 앞(앞 5칸·위 3칸, 반지름 2.4)과 몸에 닿으면 피해 16 + 크게 밀림
 *   음파  : 10틱 동안 목구멍을 부풀렸다 11틱째 음파 고리 발사 (피해 10, 밀림, 메스꺼움)
 * ■ 2페이즈 돌입 (체력 60% 미만, 한 번): 2.5초 무적 포효 — 15틱째 14칸 안의 적을 밀쳐내고 붉은 파동 1회 (반지름 18칸)
 * ■ 2페이즈: 위 기술 + 기동이 더 빠르고(1.3배) 기술 간격 1.5초, 돌진 2연속, 음파 3갈래. 추가 기술:
 *   스파크 충격파: 입 주변에 스파크를 34틱 모으며 대상 추적(28틱째 고정, 조준선 표시) → 일직선 충격파 (피해 22)
 *   광폭화 (체력 35% 미만, 한 번, 미니게임): 최대 30초, 무적. 주변 바다 생물(물고기 10마리를 불러옴 + 근처 물속 동물)과
 *     28칸 안의 감염체·변이체(체력 200 이하)를 쫓아가 삼킴. 물고기 1마리 = 체력 45, 감염체 = 최대 체력 × 2 (최소 45) 회복.
 *     입 앞에 있는 플레이어도 물어뜯음(피해 12).
 *     파훼: 둘레 12~16칸 물속에 떠오른 '심연의 공명체' 3개를 우클릭해 공명시킴 (각각 2초 동안 4칸 안에 머물러야 함).
 *     3개 모두 활성화 → 공명 파동이 장로에게 꽂혀 광폭화가 깨지고 5초 기절(받는 피해 1.5배).
 *     감염체를 미리 처치해 먹잇감을 줄이는 것도 회복을 막는 방법
 *   고래 도약 (체력 10% 미만, 40초마다): 바다 밑바닥까지 내려갔다가 → 수면을 향해 솟구쳐 → 물 밖으로 고래처럼 뛰어올라 대상 쪽으로 날아감
 *     → 다시 물에 떨어지는 순간 해일 (반지름 16칸, 피해 14, 크게 밀쳐 띄움 + 바닐라 디버프 8종)
 */
public class AbyssalElderEntity extends AquaticInfected {
    /** 최대 체력 (MaxHealthCapMixin 으로 바닐라 상한 1024 를 4096 까지 올려 둠) */
    public static final double MAX_HP = 1500.0;
    /** 렌더러 크기 배율 — 모델 측정값(px)에 곱해 블록 위치를 냄 */
    public static final float SCALE = 4.0F;
    public static final double AWARE = 96, THREAT = 24, LOSE = 56;
    public static final int FX_DASH = 0, FX_SONIC = 1, FX_ROAR = 2, FX_BITE = 3;

    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(AbyssalElderEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SPARKING = SynchedEntityData.defineId(AbyssalElderEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> FRENZY = SynchedEntityData.defineId(AbyssalElderEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> STAGGER = SynchedEntityData.defineId(AbyssalElderEntity.class, EntityDataSerializers.BOOLEAN);

    private enum Skill { NONE, FEINT, DASH, SONIC, SPARK, ROAR, FRENZY, STAGGER, BREACH }
    private Skill skill = Skill.NONE;
    private int skillT, skillCd = 40, dashLeft, breachStage, breachCd;
    private Vec3 aim = Vec3.ZERO, passEnd = Vec3.ZERO;
    private final Set<Integer> skillHit = new HashSet<>();
    private double orbitA, orbitDir = 1;
    private boolean frenzyUsed;
    private int curseCd = 600;
    private final Map<UUID, Long> warned = new HashMap<>();
    private List<LivingEntity> intruders = new ArrayList<>();

    private final ServerBossEvent bossBar = new ServerBossEvent(Component.translatable("entity.encroach.abyssal_elder"),
            BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);
    private float phaseA, phaseAO, sparkA, sparkAO, frenzyA, frenzyAO, stagA, stagAO;

    public AbyssalElderEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 500;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, MAX_HP)
                .add(Attributes.ARMOR, 14.0)
                .add(Attributes.ARMOR_TOUGHNESS, 6.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.MOVEMENT_SPEED, 0.6)
                .add(Attributes.ATTACK_DAMAGE, 16.0)
                .add(Attributes.FOLLOW_RANGE, AWARE);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(PHASE, 1); b.define(SPARKING, false); b.define(FRENZY, false); b.define(STAGGER, false);
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));                     // 먼저 때리면 바로 반격 (위협 예외)
    }

    public int phase() { return this.entityData.get(PHASE); }
    private boolean p2() { return phase() == 2; }
    @Override protected boolean driesOut() { return false; }
    /** 수면에서 4.5칸 아래를 유지. 돌진 중엔 2칸까지, 고래 도약(BREACH)만 예외 */
    @Override protected double surfaceGap() { return skill == Skill.BREACH ? -1 : skill == Skill.DASH ? 2.0 : 4.5; }
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override public boolean canChangeDimensions(Level from, Level to) { return false; }
    @Override public AABB getBoundingBoxForCulling() { return super.getBoundingBoxForCulling().inflate(9.0, 6.0, 9.0); }   // 꼬리·가시까지 화면에 남게

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance diff, MobSpawnType reason, SpawnGroupData data) {
        this.setPersistenceRequired();
        return super.finalizeSpawn(level, diff, reason, data);
    }

    // ------------------------------------------------------------------ 위치 (모델 측정값 × 4)
    /** 목구멍 핵 (모델: 앞 0.5~0.7, 위 0.71) → 음파·스파크가 나오는 곳 */
    public Vec3 mawPos() { return local(2.6, 2.85, 0); }
    /** 몸통 한가운데 */
    private Vec3 core() { return local(0, 3.0, 0); }

    // ------------------------------------------------------------------ 보스 바
    @Override public void startSeenByPlayer(ServerPlayer p) { super.startSeenByPlayer(p); bossBar.addPlayer(p); }
    @Override public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); bossBar.removePlayer(p); }
    @Override public void setCustomName(Component name) { super.setCustomName(name); bossBar.setName(this.getDisplayName()); }

    // ------------------------------------------------------------------ 피격 · 페이즈
    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean bypass = src.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY);
        if (skill == Skill.ROAR && !bypass) { immune(); return false; }                  // 2페이즈 돌입 포효: 무적
        if (skill == Skill.FRENZY && !bypass) { immune(); return false; }               // 광폭화: 무적 (공명체로만 깰 수 있음)
        float a = skill == Skill.STAGGER ? amount * 1.5F : amount;                       // 기절 중 1.5배
        boolean ok = super.hurt(src, a);
        if (!ok || this.level().isClientSide || !this.isAlive()) return ok;
        float hp = this.getHealth() / this.getMaxHealth();
        if (phase() == 1 && hp < 0.6F) start(Skill.ROAR);
        else if (p2() && !frenzyUsed && hp < 0.35F && skill != Skill.ROAR && skill != Skill.BREACH) start(Skill.FRENZY);
        return ok;
    }

    /** 무적 표시: 맞아도 튕겨 냄 (방패 막는 소리 + 빛 가루) */
    private void immune() {
        if (!(this.level() instanceof ServerLevel sl) || this.tickCount % 4 != 0) return;
        Vec3 c = core();
        sl.sendParticles(ParticleTypes.ENCHANTED_HIT, c.x, c.y, c.z, 12, 2.0, 1.5, 2.0, 0.2);
        this.playSound(SoundEvents.SHIELD_BLOCK, 2.0F, 0.5F);
    }

    // ------------------------------------------------------------------ 메인 루프
    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel sl)) return;
        bossBar.setProgress(this.getHealth() / this.getMaxHealth());
        if (breachCd > 0) breachCd--;
        if (skillCd > 0) skillCd--;
        if (this.tickCount % 20 == 0) scan(sl);

        LivingEntity t = this.getTarget();
        if (t != null && (!t.isAlive() || !InfectedHumanEntity.isPrey(t) || this.distanceTo(t) > LOSE)) { this.setTarget(null); t = null; }
        if (t == null) t = pickThreat();                                                  // 위협 거리 안에 들어온 대상에게 선제 공격
        if (t != null) this.setTarget(t);

        if (skill != Skill.NONE) { tickSkill(sl, t); return; }
        if (t == null) { stalk(); return; }
        // 체력 10% 미만: 고래 도약
        if (p2() && this.getHealth() < this.getMaxHealth() * 0.1F && breachCd <= 0 && this.isInWater()) { start(Skill.BREACH); return; }
        orbit(t);
        if (skillCd <= 0 && this.distanceTo(t) < 40) chooseSkill(t);
        curse(sl);
    }

    /** 식별: 96칸 안 바다에 들어온 모든 생명체 목록 (시야 무관) */
    private void scan(ServerLevel sl) {
        intruders = sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(AWARE, 48, AWARE),
                e -> e != this && e.isAlive() && !e.isSpectator() && !InfectedHumanEntity.isInfected(e) && !(e instanceof WaterAnimal)
                        && (e.isInWaterOrBubble() || (e.getVehicle() instanceof Boat b && b.isInWater())));
        long now = sl.getGameTime();
        for (LivingEntity e : intruders) {
            if (!(e instanceof ServerPlayer p) || p.isCreative()) continue;
            Long last = warned.get(p.getUUID());
            if (last != null && now - last < 1200) continue;
            warned.put(p.getUUID(), now);
            p.displayClientMessage(Component.translatable("boss.encroach.sensed"), true);
            sl.playSound(null, p.blockPosition(), SoundEvents.ELDER_GUARDIAN_AMBIENT, this.getSoundSource(), 0.6F, 0.4F);
        }
    }

    private LivingEntity pickThreat() {
        LivingEntity best = null; double bd = THREAT * THREAT;
        for (LivingEntity e : intruders) {
            if (!e.isAlive() || !InfectedHumanEntity.isPrey(e)) continue;
            double d = e.distanceToSqr(this);
            if (d < bd) { bd = d; best = e; }
        }
        return best;
    }

    /** 위협 밖: 가장 가까운 침입자 둘레 30칸을 느리게 맴돌며 따라다님 */
    private void stalk() {
        LivingEntity near = null; double bd = Double.MAX_VALUE;
        for (LivingEntity e : intruders) { double d = e.distanceToSqr(this); if (e.isAlive() && d < bd) { bd = d; near = e; } }
        if (near == null) { this.setDeltaMovement(this.getDeltaMovement().scale(0.9)); return; }
        orbitA += 0.01 * orbitDir;
        Vec3 want = near.position().add(Math.cos(orbitA) * 30, -6 + Math.sin(this.tickCount * 0.02) * 3, Math.sin(orbitA) * 30);
        steer(want, 0.35, 0.08, true);
    }

    private void orbitNearest() {
        LivingEntity t = this.getTarget();
        if (t != null) orbit(t); else stalk();
    }

    /** 교란 기동: 대상 둘레를 매우 빠르게 맴돌며 수시로 방향을 뒤집음 */
    private void orbit(LivingEntity t) {
        if (this.random.nextInt(p2() ? 40 : 60) == 0) orbitDir = -orbitDir;
        orbitA += (p2() ? 0.09 : 0.065) * orbitDir;
        double r = 11 + Math.sin(this.tickCount * 0.05) * 3;
        Vec3 want = t.position().add(Math.cos(orbitA) * r, -2.0 + Math.sin(this.tickCount * 0.07) * 3, Math.sin(orbitA) * r);
        steer(want, p2() ? 1.25 : 0.95, 0.3, true);
    }

    /** 원하는 지점으로 빠르게 방향 전환 (agility: 이번 틱에 새 방향을 얼마나 섞을지) */
    private void steer(Vec3 want, double speed, double agility, boolean faceMove) {
        Vec3 d = want.subtract(this.position());
        double len = d.length();
        Vec3 v = len < 0.3 ? Vec3.ZERO : d.scale(Math.min(speed, len * 0.35) / len);
        if (!this.isInWater()) v = new Vec3(v.x, this.getDeltaMovement().y, v.z);
        this.setDeltaMovement(this.getDeltaMovement().lerp(v, agility));
        this.hasImpulse = true;
        if (faceMove && this.getDeltaMovement().horizontalDistanceSqr() > 0.01) face(this.getDeltaMovement());
    }

    private void face(Vec3 dir) {
        float yaw = (float) (Mth.atan2(dir.z, dir.x) * Mth.RAD_TO_DEG) - 90.0F;
        float cur = this.getYRot();
        float y = cur + Mth.clamp(Mth.wrapDegrees(yaw - cur), -12.0F, 12.0F);
        this.setYRot(y); this.yBodyRot = y; this.yHeadRot = y;
    }
    private void faceNow(Vec3 dir) {
        float yaw = (float) (Mth.atan2(dir.z, dir.x) * Mth.RAD_TO_DEG) - 90.0F;
        this.setYRot(yaw); this.yBodyRot = yaw; this.yHeadRot = yaw;
    }
    private Vec3 toward(LivingEntity t, Vec3 from) { return t.position().add(0, t.getBbHeight() * 0.5, 0).subtract(from).normalize(); }

    private void chooseSkill(LivingEntity t) {
        int r = this.random.nextInt(100);
        Skill s;
        if (!p2()) s = r < 30 ? Skill.FEINT : r < 70 ? Skill.DASH : Skill.SONIC;
        else s = r < 20 ? Skill.FEINT : r < 50 ? Skill.DASH : r < 75 ? Skill.SONIC : Skill.SPARK;
        if (s == Skill.SPARK && !this.hasLineOfSight(t)) s = Skill.SONIC;
        start(s);
    }

    private void start(Skill s) {
        skill = s; skillT = 0; skillHit.clear();
        this.entityData.set(SPARKING, false);
        switch (s) {
            case DASH -> { dashLeft = p2() ? 2 : 1; pulse(FX_DASH); this.playSound(SoundEvents.ELDER_GUARDIAN_AMBIENT, 4.0F, 0.4F); }
            case SONIC -> { pulse(FX_SONIC); this.playSound(SoundEvents.WARDEN_SONIC_CHARGE, 4.0F, 0.6F); }
            case SPARK -> { this.entityData.set(SPARKING, true); this.playSound(SoundEvents.BEACON_POWER_SELECT, 4.0F, 0.5F); }
            case ROAR -> {
                this.entityData.set(PHASE, 2);
                pulse(FX_ROAR);
                this.playSound(SoundEvents.WARDEN_ROAR, 6.0F, 0.45F);
                this.playSound(SoundEvents.ELDER_GUARDIAN_CURSE, 5.0F, 0.4F);
                bossBar.setDarkenScreen(true);
            }
            case FRENZY -> startFrenzy();
            case STAGGER -> { this.entityData.set(STAGGER, true); this.playSound(SoundEvents.ELDER_GUARDIAN_HURT, 5.0F, 0.35F); }
            case BREACH -> { breachStage = 0; this.setNoGravity(true); this.playSound(SoundEvents.ELDER_GUARDIAN_AMBIENT, 5.0F, 0.3F); }
            default -> {}
        }
    }

    private void end(int cd) {
        if (skill == Skill.STAGGER) this.entityData.set(STAGGER, false);
        if (skill == Skill.BREACH) { this.setNoGravity(false); this.setXRot(0); }
        skill = Skill.NONE;
        this.entityData.set(SPARKING, false);
        skillCd = cd;
    }
    private int baseCd() { return p2() ? 30 : 50; }

    private void tickSkill(ServerLevel sl, LivingEntity t) {
        skillT++;
        switch (skill) {
            case FEINT -> tickFeint(sl, t);
            case DASH -> tickDash(sl, t);
            case SONIC -> tickSonic(sl, t);
            case SPARK -> tickSpark(sl, t);
            case ROAR -> tickRoar(sl);
            case FRENZY -> tickFrenzy(sl);
            case STAGGER -> {
                this.setDeltaMovement(this.getDeltaMovement().scale(0.7).add(0, -0.02, 0));
                if (skillT % 6 == 0) { Vec3 c = core(); sl.sendParticles(ParticleTypes.BUBBLE, c.x, c.y, c.z, 10, 2, 1.5, 2, 0.05); }
                if (skillT >= 100) end(baseCd());
            }
            case BREACH -> tickBreach(sl, t);
            default -> end(baseCd());
        }
    }

    // ---- 교란: 대상을 스치듯 세 번 가로지름
    private void tickFeint(ServerLevel sl, LivingEntity t) {
        if (t == null) { end(baseCd()); return; }
        int pass = (skillT - 1) / 20;
        if ((skillT - 1) % 20 == 0) {
            Vec3 to = t.position().subtract(this.position()); to = new Vec3(to.x, to.y * 0.5, to.z).normalize();
            Vec3 side = new Vec3(-to.z, 0, to.x).scale(pass % 2 == 0 ? 3 : -3);
            passEnd = t.position().add(to.scale(11)).add(side);
            skillHit.clear();
            this.playSound(SoundEvents.DOLPHIN_SPLASH, 3.0F, 0.4F);
        }
        steer(passEnd, p2() ? 2.0 : 1.7, 0.45, true);
        Vec3 c = core();
        sl.sendParticles(ParticleTypes.BUBBLE, c.x, c.y, c.z, 12, 2.5, 1.5, 2.5, 0.1);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(6), this::enemy)) {
            if (skillHit.contains(e.getId())) continue;
            skillHit.add(e.getId());
            Vec3 v = this.getDeltaMovement().normalize();
            e.hurt(this.damageSources().mobAttack(this), 6.0F);
            e.push(v.x * 1.1, 0.2, v.z * 1.1);
            e.hurtMarked = true;
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
            e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 50, 0));
        }
        if (skillT >= 60) end(baseCd());
    }

    // ---- 돌진 (모델: dt 0~16 예비, 16~30 돌진)
    private static final int DASH_WINDUP = 16, DASH_LEN = 14;
    private void tickDash(ServerLevel sl, LivingEntity t) {
        if (skillT < DASH_WINDUP) {
            if (t != null) { aim = toward(t, core()); faceNow(aim); }
            this.setDeltaMovement(aim.scale(-0.08));
            return;
        }
        if (skillT < DASH_WINDUP + DASH_LEN) {
            double sp = this.isInWater() ? 1.9 : 0.7;
            this.setDeltaMovement(aim.scale(sp));
            this.hasImpulse = true;
            Vec3 front = local(5.0, 3.0, 0);
            sl.sendParticles(ParticleTypes.BUBBLE, front.x, front.y, front.z, 16, 1.5, 1.5, 1.5, 0.1);
            AABB box = this.getBoundingBox().inflate(0.5).minmax(new AABB(front, front).inflate(2.4));
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box, this::enemy)) {
                if (skillHit.contains(e.getId())) continue;
                skillHit.add(e.getId());
                e.hurt(this.damageSources().mobAttack(this), (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE));
                e.push(aim.x * 2.2, 0.6, aim.z * 2.2);
                e.hurtMarked = true;
                if (this.random.nextFloat() < 0.4F) MyceliumEffect.stack(e);
                this.playSound(SoundEvents.RAVAGER_ATTACK, 4.0F, 0.5F);
            }
            if (this.horizontalCollision && skillT > DASH_WINDUP + 2) {
                this.playSound(SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, 4.0F, 0.4F);
                sl.sendParticles(ParticleTypes.EXPLOSION, front.x, front.y, front.z, 3, 1, 1, 1, 0);
                skill = Skill.STAGGER; skillT = 80; this.entityData.set(STAGGER, true);    // 벽에 박으면 1초 기절
                return;
            }
            return;
        }
        this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
        if (--dashLeft > 0 && t != null) { skillT = 0; skillHit.clear(); pulse(FX_DASH); return; }   // 2페이즈: 한 번 더
        end(baseCd());
    }

    // ---- 음파 (모델: st 0~10 목구멍을 부풂, 10~12 발사)
    private void tickSonic(ServerLevel sl, LivingEntity t) {
        this.setDeltaMovement(this.getDeltaMovement().scale(0.6));
        if (t != null) faceNow(toward(t, core()));
        if (skillT == 11 && t != null) {
            Vec3 m = mawPos(), d = toward(t, m);
            int n = p2() ? 3 : 1;
            for (int i = 0; i < n; i++) {
                Vec3 di = n == 1 ? d : d.yRot((i - 1) * 0.35F);
                sl.addFreshEntity(ElderShockwaveEntity.create(sl, this, ElderShockwaveEntity.SONIC, m, di, t, 0));
            }
            this.playSound(SoundEvents.WARDEN_SONIC_BOOM, 5.0F, 0.6F);
        }
        if (skillT >= 22) end(baseCd());
    }

    // ---- 스파크 충격파 (2페이즈): 34틱 모음, 28틱째 조준 고정
    private void tickSpark(ServerLevel sl, LivingEntity t) {
        this.setDeltaMovement(this.getDeltaMovement().scale(0.7));
        Vec3 m = mawPos();
        if (skillT < 28 && t != null) { aim = toward(t, m); faceNow(aim); }
        if (skillT % 2 == 0) sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, m.x, m.y, m.z, 8 + skillT / 2, 1.2, 1.2, 1.2, 0.15);
        if (skillT >= 28 && skillT % 2 == 0) {                                          // 조준선
            DustParticleOptions dust = new DustParticleOptions(new Vector3f(0.7F, 0.9F, 1.0F), 1.0F);
            for (int i = 1; i < 30; i++) { Vec3 p = m.add(aim.scale(i * 1.4)); sl.sendParticles(dust, p.x, p.y, p.z, 1, 0, 0, 0, 0); }
        }
        if (skillT == 34) {
            sl.addFreshEntity(ElderShockwaveEntity.create(sl, this, ElderShockwaveEntity.SPARK, m, aim, t, 0));
            this.entityData.set(SPARKING, false);
            this.setDeltaMovement(aim.scale(-0.6));
            this.playSound(SoundEvents.LIGHTNING_BOLT_IMPACT, 5.0F, 0.6F);
            this.playSound(SoundEvents.WARDEN_SONIC_BOOM, 4.0F, 1.3F);
        }
        if (skillT >= 44) end(baseCd());
    }

    // ---- 2페이즈 돌입 포효 (50틱 무적)
    private void tickRoar(ServerLevel sl) {
        this.setDeltaMovement(this.getDeltaMovement().scale(0.3));
        bossBar.setColor(skillT / 4 % 2 == 0 ? BossEvent.BossBarColor.RED : BossEvent.BossBarColor.PURPLE);
        Vec3 c = core();
        if (skillT % 5 == 0) sl.sendParticles(new DustParticleOptions(new Vector3f(0.85F, 0.05F, 0.05F), 3.0F), c.x, c.y, c.z, 50, 3, 2.5, 3, 0.05);
        if (skillT == 15) {
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(14), this::enemy)) {
                Vec3 away = e.position().subtract(this.position()).normalize().scale(2.4);
                e.push(away.x, 0.6, away.z);
                e.hurtMarked = true;
            }
            sl.addFreshEntity(ElderShockwaveEntity.create(sl, this, ElderShockwaveEntity.RED, c, new Vec3(0, 0, 1), null, 0));
            this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 4.0F, 0.5F);
        }
        if (skillT >= 50) { bossBar.setColor(BossEvent.BossBarColor.PURPLE); end(20); }
    }

    // ---- 광폭화 미니게임
    private final List<LivingEntity> prey = new ArrayList<>();

    private void startFrenzy() {
        if (!(this.level() instanceof ServerLevel sl)) return;
        frenzyUsed = true; coresActive = 0;
        this.entityData.set(FRENZY, true);
        prey.clear();
        clearCores();
        for (int i = 0; i < 3; i++) {                                                    // 공명체 3개: 120° 간격, 12~16칸, 물속
            double a = this.random.nextDouble() * Math.PI * 2 / 3 + i * Math.PI * 2 / 3, d = 12 + this.random.nextDouble() * 4;
            Vec3 want = this.position().add(Math.cos(a) * d, 1.0 + this.random.nextDouble() * 3, Math.sin(a) * d);
            BlockPos bp = BlockPos.containing(want);
            if (!this.level().getFluidState(bp).is(FluidTags.WATER)) { bp = waterSpot(14); if (bp == null) continue; want = Vec3.atCenterOf(bp); }
            cores.add(ResonanceCoreEntity.spawn(sl, want));
        }
        EntityType<?>[] kinds = {EntityType.COD, EntityType.SALMON, EntityType.TROPICAL_FISH};
        for (int i = 0; i < 10; i++) {                                                   // 물고기 떼를 불러옴
            BlockPos p = waterSpot(12);
            if (p == null) continue;
            var f = kinds[i % 3].create(sl);
            if (!(f instanceof LivingEntity le)) continue;
            le.moveTo(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, this.random.nextFloat() * 360, 0);
            le.getPersistentData().putBoolean("encroach_prey", true);
            sl.addFreshEntity(le);
            prey.add(le);
        }
        prey.addAll(sl.getEntitiesOfClass(WaterAnimal.class, this.getBoundingBox().inflate(28), e -> e.isAlive() && !prey.contains(e)));
        addInfectedPrey(sl);
        for (ServerPlayer p : sl.players())
            if (p.distanceToSqr(this) < 80 * 80) p.displayClientMessage(Component.translatable("boss.encroach.frenzy_start"), false);
        this.playSound(SoundEvents.WARDEN_ROAR, 6.0F, 0.7F);
    }

    private final List<ResonanceCoreEntity> cores = new ArrayList<>();
    private int coresActive;

    /** 주변 감염체·변이체도 먹잇감 (보스급 덩치는 제외) */
    private void addInfectedPrey(ServerLevel sl) {
        prey.addAll(sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(28),
                e -> e != this && e.isAlive() && InfectedHumanEntity.isInfected(e) && e.getMaxHealth() <= 200 && !prey.contains(e)));
    }

    private void clearCores() {
        for (ResonanceCoreEntity c : cores) if (!c.isRemoved()) c.discard();
        cores.clear();
    }

    private void tellNear(ServerLevel sl, Component msg, boolean bar) {
        for (ServerPlayer p : sl.players()) if (p.distanceToSqr(this) < 80 * 80) p.displayClientMessage(msg, bar);
    }

    private void tickFrenzy(ServerLevel sl) {
        // ---- 파훼: 공명체 3개 활성화
        int act = 0;
        for (ResonanceCoreEntity c : cores) if (c.isAlive() && c.active()) act++;
        if (act != coresActive) {
            coresActive = act;
            tellNear(sl, Component.translatable("boss.encroach.core_count", act, cores.size()), true);
        }
        if (!cores.isEmpty() && act >= cores.size()) {                                   // 공명 파동: 공명체마다 장로에게 빛줄기
            Vec3 c = core();
            for (ResonanceCoreEntity k : cores) {
                Vec3 from = k.position().add(0, 0.5, 0), d = c.subtract(from);
                int n = (int) (d.length() * 2);
                for (int i = 0; i <= n; i++) { Vec3 p = from.add(d.scale(i / (double) n)); sl.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0); }
            }
            sl.sendParticles(ParticleTypes.FLASH, c.x, c.y, c.z, 3, 0, 0, 0, 0);
            this.playSound(SoundEvents.BEACON_DEACTIVATE, 6.0F, 0.5F);
            this.playSound(SoundEvents.WARDEN_SONIC_BOOM, 5.0F, 1.6F);
            breakFrenzy(true);
            return;
        }
        if (skillT % 40 == 0) addInfectedPrey(sl);                                        // 새로 다가온 감염체도 먹잇감에 추가
        prey.removeIf(e -> !e.isAlive() || e.isRemoved());
        if (skillT >= 600) { breakFrenzy(false); return; }                               // 30초 버팀 → 광폭화 끝
        Vec3 m = mawPos();
        LivingEntity next = null; double bd = Double.MAX_VALUE;
        for (LivingEntity e : prey) { double d = e.distanceToSqr(m.x, m.y, m.z); if (d < bd) { bd = d; next = e; } }
        if (next == null) { orbitNearest(); return; }                                    // 먹을 게 없으면 대상 주변을 미친 듯 맴돎
        Vec3 mouthOff = m.subtract(this.position());                                     // 입이 먹이에 닿도록 몸 위치를 잡음
        steer(next.position().add(0, next.getBbHeight() * 0.5, 0).subtract(mouthOff), p2() ? 1.5 : 1.3, 0.35, false);
        faceNow(next.position().subtract(this.position()));
        if (skillT % 3 == 0) sl.sendParticles(new DustParticleOptions(new Vector3f(0.6F, 0.02F, 0.04F), 2.0F), m.x, m.y, m.z, 6, 1, 1, 1, 0);
        if (next.getBoundingBox().inflate(2.0).contains(m)) {                            // 삼킴
            pulse(FX_BITE);
            float gain = InfectedHumanEntity.isInfected(next) ? Math.max(45.0F, next.getMaxHealth() * 2.0F) : 45.0F;   // 감염체는 덩치만큼 더 회복
            next.discard();
            this.heal(gain);
            sl.sendParticles(new DustParticleOptions(new Vector3f(0.6F, 0.02F, 0.04F), 2.5F), m.x, m.y, m.z, 30, 0.8, 0.8, 0.8, 0);
            this.playSound(SoundEvents.GENERIC_EAT, 4.0F, 0.4F);
            this.playSound(SoundEvents.RAVAGER_ATTACK, 3.0F, 0.6F);
        }
        if (skillT % 10 == 0) for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(m, m).inflate(2.5), this::enemy)) {
            pulse(FX_BITE);
            e.hurt(this.damageSources().mobAttack(this), 12.0F);
        }
    }

    private void breakFrenzy(boolean stopped) {
        this.entityData.set(FRENZY, false);
        clearCores();
        for (LivingEntity e : prey) if (e.isAlive() && e.getPersistentData().getBoolean("encroach_prey")) e.discard();
        prey.clear();
        if (this.level() instanceof ServerLevel sl)
            for (ServerPlayer p : sl.players())
                if (p.distanceToSqr(this) < 80 * 80)
                    p.displayClientMessage(Component.translatable(stopped ? "boss.encroach.frenzy_broken" : "boss.encroach.frenzy_end"), false);
        if (stopped) { skill = Skill.STAGGER; skillT = 0; this.entityData.set(STAGGER, true); this.playSound(SoundEvents.ELDER_GUARDIAN_HURT, 5.0F, 0.35F); }
        else end(baseCd());
    }

    // ---- 고래 도약 (체력 10% 미만)
    private double floorY, surfaceY;
    private void tickBreach(ServerLevel sl, LivingEntity t) {
        Vec3 flat = t == null ? Vec3.ZERO : new Vec3(t.getX() - this.getX(), 0, t.getZ() - this.getZ());
        Vec3 dirXZ = flat.lengthSqr() < 1.0E-4 ? Vec3.ZERO : flat.normalize();
        switch (breachStage) {
            case 0 -> {                                                                  // 바닥 찾기
                BlockPos p = this.blockPosition();
                int d = 0;
                while (d < 64 && this.level().getFluidState(p.below()).is(FluidTags.WATER)) { p = p.below(); d++; }
                floorY = p.getY() + 1;
                breachStage = 1; skillT = 0;
            }
            case 1 -> {                                                                  // 잠수: 바닥까지 내려감
                this.setDeltaMovement(this.getDeltaMovement().lerp(new Vec3(0, -1.2, 0), 0.3));
                this.setXRot(60);
                if (this.getY() <= floorY + 0.5 || skillT > 60 || this.verticalCollision) {
                    BlockPos p = this.blockPosition();
                    int u = 0;
                    while (u < 96 && this.level().getFluidState(p.above()).is(FluidTags.WATER)) { p = p.above(); u++; }
                    surfaceY = p.getY() + 1;
                    breachStage = 2; skillT = 0;
                    this.playSound(SoundEvents.ELDER_GUARDIAN_CURSE, 5.0F, 0.3F);
                }
            }
            case 2 -> {                                                                  // 솟구침
                this.setDeltaMovement(this.getDeltaMovement().lerp(new Vec3(dirXZ.x * 0.5, 2.0, dirXZ.z * 0.5), 0.3));
                this.setXRot(-75);
                Vec3 c = core();
                sl.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, c.x, c.y, c.z, 20, 2, 2, 2, 0.2);
                if (!this.isInWater() || this.getY() > surfaceY - 0.5 || skillT > 80) {
                    this.setDeltaMovement(dirXZ.x * 0.75, 1.9, dirXZ.z * 0.75);
                    breachStage = 3; skillT = 0;
                    sl.sendParticles(ParticleTypes.SPLASH, this.getX(), surfaceY, this.getZ(), 200, 4, 0.5, 4, 0.5);
                    this.playSound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 6.0F, 0.4F);
                }
            }
            case 3 -> {                                                                  // 공중: 고래처럼 포물선
                Vec3 v = this.getDeltaMovement();
                this.setDeltaMovement(v.x, v.y - 0.09, v.z);
                this.setXRot((float) (-Mth.atan2(v.y, Math.sqrt(v.x * v.x + v.z * v.z)) * Mth.RAD_TO_DEG));
                if (skillT > 6 && v.y < 0 && (this.isInWater() || this.onGround() || skillT > 80)) {
                    Vec3 at = new Vec3(this.getX(), Math.max(surfaceY, this.getY()), this.getZ());
                    sl.addFreshEntity(ElderShockwaveEntity.create(sl, this, ElderShockwaveEntity.TIDE, at, new Vec3(0, 0, 1), null, 0));
                    sl.sendParticles(ParticleTypes.SPLASH, at.x, at.y, at.z, 400, 7, 1, 7, 0.8);
                    sl.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 1, at.z, 80, 6, 1, 6, 0.15);
                    this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 6.0F, 0.4F);
                    this.playSound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 6.0F, 0.3F);
                    breachCd = 800;
                    end(baseCd());
                }
            }
            default -> end(baseCd());
        }
    }

    private boolean enemy(LivingEntity x) { return x != this && x.isAlive() && !InfectedHumanEntity.isInfected(x); }

    /** 엘더 가디언처럼 1분마다 근처 플레이어에 채굴 피로 */
    private void curse(ServerLevel sl) {
        if (--curseCd > 0) return;
        curseCd = 1200;
        for (ServerPlayer p : sl.players()) {
            if (p.isCreative() || p.isSpectator() || p.distanceToSqr(this) > 50 * 50) continue;
            p.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 1200, 2));
            sl.playSound(null, p.blockPosition(), SoundEvents.ELDER_GUARDIAN_CURSE, this.getSoundSource(), 1.0F, 0.6F);
        }
    }

    // ------------------------------------------------------------------ 클라이언트
    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            phaseAO = phaseA; sparkAO = sparkA; frenzyAO = frenzyA; stagAO = stagA;
            phaseA += ((phase() == 2 ? 1.0F : 0.0F) - phaseA) * 0.1F;
            sparkA += ((this.entityData.get(SPARKING) ? 1.0F : 0.0F) - sparkA) * 0.2F;
            frenzyA += ((this.entityData.get(FRENZY) ? 1.0F : 0.0F) - frenzyA) * 0.15F;
            stagA += ((this.entityData.get(STAGGER) ? 1.0F : 0.0F) - stagA) * 0.2F;
        }
    }

    @Override
    protected void clientEffects() {
        boolean p2 = phase() == 2;
        if (this.random.nextInt(p2 ? 1 : 3) == 0) {
            Vector3f col = p2 ? new Vector3f(0.9F, 0.1F, 0.08F) : new Vector3f(0.75F, 1.0F, 0.55F);
            this.level().addParticle(new DustParticleOptions(col, 1.6F), this.getRandomX(1.0), this.getRandomY(), this.getRandomZ(1.0), 0, 0.03, 0);
        }
        if (getSparkAnim(1.0F) > 0.2F) {                                                 // 입 주변 스파크
            Vec3 m = mawPos();
            for (int i = 0; i < 3; i++)
                this.level().addParticle(ParticleTypes.ELECTRIC_SPARK, m.x + (this.random.nextDouble() - 0.5) * 3, m.y + (this.random.nextDouble() - 0.5) * 3,
                        m.z + (this.random.nextDouble() - 0.5) * 3, 0, 0, 0);
        }
    }

    @Override
    protected void onPulse(int i) {
        if (i == FX_DASH) for (int k = 0; k < 30; k++) {
            Vec3 p = local(4.0, 3.0 + (this.random.nextDouble() - 0.5) * 2, (this.random.nextDouble() - 0.5) * 4);
            this.level().addParticle(ParticleTypes.BUBBLE, p.x, p.y, p.z, 0, 0.05, 0);
        }
    }

    public float getPhaseAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0.0F, 1.0F), phaseAO, phaseA); }
    public float getSparkAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0.0F, 1.0F), sparkAO, sparkA); }
    public float getFrenzyAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0.0F, 1.0F), frenzyAO, frenzyA); }
    public float getStaggerAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0.0F, 1.0F), stagAO, stagA); }

    // ------------------------------------------------------------------ 저장
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("BossPhase", phase());
        tag.putBoolean("FrenzyUsed", frenzyUsed);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("BossPhase")) this.entityData.set(PHASE, tag.getInt("BossPhase"));
        frenzyUsed = tag.getBoolean("FrenzyUsed");
        if (this.hasCustomName()) bossBar.setName(this.getDisplayName());
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        bossBar.removeAllPlayers(); clearCores();
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.ELDER_GUARDIAN_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.ELDER_GUARDIAN_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ELDER_GUARDIAN_DEATH; }
    @Override public float getVoicePitch() { return super.getVoicePitch() * 0.45F; }
    @Override protected float getSoundVolume() { return 5.0F; }
}
