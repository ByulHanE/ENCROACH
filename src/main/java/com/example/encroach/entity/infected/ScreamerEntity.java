package com.example.encroach.entity.infected;

import com.example.encroach.effect.MyceliumEffect;
import com.example.encroach.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * 비명자: 감염 박쥐 넷 이상이 한데 녹아 엉겨 붙은 거대한 비행 괴물. 눈 없음.
 * 근접 공격 3종 — 매번 무작위(같은 걸 두 번 연속으로는 잘 안 씀), 준비 → 타격 → 회복이 부드럽게 이어짐
 *  ① 날개 할퀴기: 두 날개를 높이 치켜들었다가 앞으로 내리찍음 (앞쪽 부채꼴 3.5칸, 피해 8)
 *  ② 목 뻗어 물기: 목을 뒤로 젖혔다가 쭉 늘여 물어뜯으며 앞으로 돌진 (한 명, 피해 10 + 균사 침투 40%)
 *  ③ 촉수 휘두르기: 몸을 비틀었다가 홱 돌며 배 밑 촉수 다발로 주변을 쓸어버림 (주변 3.5칸, 피해 6 + 크게 밀침)
 * 특수 공격 2종 — 비명
 *  ④ 광역 비명: 울음주머니를 부풀렸다가 몸을 젖히며 비명 → 붉은 음파가 여섯 겹으로 퍼짐.
 *     10칸 안 피해·밀침, 16칸 안 플레이어 시야 어둠·어지러움, 음파가 닿는 24칸 안의 감염체·변이체를 끌어모으고 신속 II·힘 I,
 *     주변 약한 블록 파괴 (12초)
 *  ⑤ 집중 음파: 머리를 앞으로 쭉 내밀고 날개를 뒤로 접은 채 일직선으로 음파 발사 (24칸, 피해 12, 방어구 무시,
 *     맞은 줄을 따라 약한 블록도 뚫림) (8초). 맞은 대상엔 15초간 '음파 표식' — 주변 감염체가 끝까지 추적하며 강해지고,
 *     맞은 대상은 빛나고 느려짐. 총소리가 나면 그쪽으로 바로 발사해 반격
 */
public class ScreamerEntity extends FlyingInfected {
    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(ScreamerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(ScreamerEntity.class, EntityDataSerializers.INT);
    static final int IDLE = 0, ATTACK = 1, SWELL = 2, SCREAM = 3, FOCUS = 4;
    private static final int[] ATTACK_LEN = {0, 22, 20, 24};               // 공격별 길이(틱)
    private static final float HIT_AT = 0.45F;                              // 이 시점에 타격
    private static final int SWELL_TICKS = 25, SCREAM_TICKS = 30, FOCUS_CHARGE = 14, FOCUS_TICKS = 26;
    private static final int SCREAM_CD = 240, FOCUS_CD = 160, MELEE_CD = 12, MARK_TICKS = 300;
    /** 광역 비명 음파가 퍼지는 반경 = 감염체를 끌어모으고 강화하는 범위 */
    private static final double WAVE_RADIUS = 24.0;

    private int stateTicks, screamCd = 60, focusCd = 40, meleeCd, lastKind, dodgeTicks, dodgeCd, evadeTicks, jukeTicks;
    private double jukeDir = 1, jukeUp;
    private Player threat;
    private boolean hitDone;
    private Vec3 aimAt;
    private float swellA, swellAO, screamA, screamAO, focusA, focusAO;
    private float prog, progO;                                              // 공격 진행도 0~1 (클라이언트)

    public ScreamerEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 30;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 70.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.FLYING_SPEED, 0.9)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    protected float getFlyingSpeed() {
        if (dodgeTicks > 0) return 0.12F;                                  // 회피: 순간적으로 확 꺾음
        if (evadeTicks > 0 && getState() == IDLE) return 0.095F;            // 조준당하는 중: 계속 도망
        return getState() == IDLE ? (this.isAggressive() ? 0.08F : 0.05F) : 0.015F;   // 아주 빠르게 날아다님
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new CombatGoal(this));
        this.goalSelector.addGoal(5, new HighWanderGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false, InfectedHumanEntity::isPrey));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(STATE, IDLE);
        b.define(KIND, 0);
    }

    int getState() { return this.entityData.get(STATE); }
    private void setState(int s) { this.entityData.set(STATE, s); stateTicks = 0; hitDone = false; }

    /** 박쥐들이 합쳐져 막 태어났을 때: 바로 광역 비명 */
    public void bornFromBats() { screamCd = 0; startSwell(); }

    /** 총소리를 들음 (NoiseEvents) → 그쪽으로 집중 음파 반격 */
    public void hearGunfire(Vec3 pos) {
        if (!this.isAlive() || getState() != IDLE || focusCd > 0) return;
        aimAt = pos.add(0, 1.0, 0);
        startFocus();
    }

    private void startSwell() {
        setState(SWELL);
        this.playSound(SoundEvents.WARDEN_TENDRIL_CLICKS, 1.5F, 0.6F);
        this.playSound(SoundEvents.PUFFER_FISH_BLOW_UP, 1.5F, 0.5F);
    }

    private void startFocus() {
        setState(FOCUS);
        this.playSound(SoundEvents.WARDEN_SONIC_CHARGE, 1.5F, 1.3F);
    }

    private void startAttack() {
        int k;
        do { k = 1 + this.random.nextInt(3); } while (k == lastKind && this.random.nextFloat() < 0.75F);   // 같은 공격 연속은 드물게
        lastKind = k;
        this.entityData.set(KIND, k);
        setState(ATTACK);
        this.playSound(k == 2 ? SoundEvents.PHANTOM_BITE : SoundEvents.PHANTOM_FLAP, 1.2F, 0.5F);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) { clientAnim(); return; }
        if (!(this.level() instanceof ServerLevel sl)) return;
        if (screamCd > 0) screamCd--;
        if (focusCd > 0) focusCd--;
        if (meleeCd > 0) meleeCd--;
        if (dodgeTicks > 0) dodgeTicks--;
        if (dodgeCd > 0) dodgeCd--;
        if (evadeTicks > 0) evadeTicks--;
        if (this.tickCount % 2 == 0 && getState() == IDLE) checkAimed(sl);
        if (evadeTicks > 0 && getState() == IDLE) evade();
        else threat = null;
        stateTicks++;
        LivingEntity t = this.getTarget();
        switch (getState()) {
            case ATTACK -> {
                int k = this.entityData.get(KIND), len = ATTACK_LEN[Math.max(1, Math.min(3, k))];
                if (!hitDone && stateTicks >= len * HIT_AT) { hitDone = true; meleeHit(sl, k, t); }
                if (stateTicks >= len) { setState(IDLE); meleeCd = MELEE_CD + this.random.nextInt(10); }
            }
            case SWELL -> {
                hover();
                if (t != null) this.getLookControl().setLookAt(t, 30.0F, 30.0F);
                if (stateTicks % 6 == 0) this.playSound(SoundEvents.WARDEN_HEARTBEAT, 1.2F, 1.3F);
                if (stateTicks >= SWELL_TICKS) { setState(SCREAM); wideScream(sl); }
            }
            case SCREAM -> {
                hover();
                if (stateTicks % 5 == 0 && stateTicks <= 25) wave(sl, 1.5 + stateTicks * (WAVE_RADIUS - 1.5) / 25.0);   // 음파가 24칸까지 퍼짐
                if (stateTicks >= SCREAM_TICKS) { setState(IDLE); screamCd = SCREAM_CD; }
            }
            case FOCUS -> {
                hover();
                Vec3 aim = aimAt != null ? aimAt : (t != null ? t.getEyePosition() : null);
                if (aim != null) this.getLookControl().setLookAt(aim.x, aim.y, aim.z, 40.0F, 40.0F);
                if (stateTicks == FOCUS_CHARGE && aim != null) focusShot(sl, aim);
                if (stateTicks >= FOCUS_TICKS) { setState(IDLE); focusCd = FOCUS_CD; aimAt = null; }
            }
            default -> {}
        }
    }

    private void hover() {
        this.getNavigation().stop();
        this.setDeltaMovement(this.getDeltaMovement().scale(0.6));
    }

    // ------------------------------------------------------------------ 조준 회피
    /** 총(TaCZ)·활·쇠뇌 등 원거리 무기를 든 플레이어가 나를 겨누고 있는지 */
    private static boolean aimingAt(Player p, ScreamerEntity me) {
        var stack = p.getMainHandItem();
        var id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
        boolean gun = id != null && "tacz".equals(id.getNamespace());
        boolean bow = stack.getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem
                || stack.getItem() instanceof net.minecraft.world.item.TridentItem;
        if (!gun && !bow) return false;
        if (bow && !p.isUsingItem() && !(stack.getItem() instanceof net.minecraft.world.item.CrossbowItem && net.minecraft.world.item.CrossbowItem.isCharged(stack))) return false;
        Vec3 eye = p.getEyePosition(), to = me.getBoundingBox().getCenter().subtract(eye);
        double dist = to.length();
        if (dist > 64.0 || dist < 1.5) return false;
        double cos = p.getViewVector(1.0F).dot(to.normalize());
        double tol = Math.max(0.985, Math.cos(Math.atan2(1.6, dist)));     // 몸통 크기만큼의 조준 원
        return cos > tol && p.hasLineOfSight(me);
    }

    /** 누가 나를 겨누면: 조준이 풀릴 때까지(+1.5초) 계속 도망 다님. 0.4~0.7초마다 시선과 직각으로 홱 꺾는 회피도 섞음 */
    private void checkAimed(ServerLevel sl) {
        for (Player p : sl.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(64.0))) {
            if (p.isSpectator() || !aimingAt(p, this)) continue;
            if (threat != p || evadeTicks <= 0) { jukeTicks = 0; }
            threat = p;
            evadeTicks = 30;
            if (dodgeCd <= 0) {
                Vec3 side = sideOf(p);
                jukeDir = this.random.nextFloat() < 0.7 ? -jukeDir : jukeDir;          // 대부분 반대로 꺾어 예측을 어렵게
                double up = (this.random.nextDouble() - 0.35) * 0.9;
                this.getNavigation().stop();
                this.setDeltaMovement(this.getDeltaMovement().scale(0.35).add(side.scale(jukeDir * 1.15)).add(0, up, 0));
                dodgeTicks = 5;
                dodgeCd = 8 + this.random.nextInt(6);
                jukeTicks = 0;
                this.playSound(SoundEvents.PHANTOM_FLAP, 1.5F, 0.6F + this.random.nextFloat() * 0.2F);
            }
            return;
        }
    }

    private Vec3 sideOf(Player p) {
        Vec3 side = p.getViewVector(1.0F).cross(new Vec3(0, 1, 0));
        return side.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : side.normalize();
    }

    /**
     * 조준당하는 동안의 도주 비행: 겨누는 사람에게서 멀어지면서(18칸 밖이면 거리 유지) 좌우로 지그재그,
     * 높이도 계속 바꿔 조준선에 오래 머물지 않음. 엄폐(시야 밖)로 빠지면 곧 다시 사냥으로 돌아감
     */
    private void evade() {
        Player p = threat;
        if (p == null || !p.isAlive()) { evadeTicks = 0; return; }
        if (--jukeTicks <= 0) {                                               // 0.3~0.6초마다 방향 전환
            jukeTicks = 6 + this.random.nextInt(7);
            jukeDir = -jukeDir;
            jukeUp = (this.random.nextDouble() - 0.4) * 4.0;
        }
        Vec3 me = this.position();
        Vec3 away = me.subtract(p.position()).multiply(1, 0, 1);
        double d = away.length();
        away = d < 1.0E-3 ? new Vec3(1, 0, 0) : away.scale(1.0 / d);
        double back = d < 18.0 ? 5.0 : (d > 26.0 ? -2.0 : 0.5);
        double hgt = me.y - p.getEyeY();
        double up = jukeUp + (hgt < 5.0 ? 2.5 : (hgt > 14.0 ? -2.0 : 0.0));    // 높은 곳 선호
        Vec3 goal = me.add(away.scale(back)).add(sideOf(p).scale(jukeDir * 6.0)).add(0, up, 0);
        for (int i = 0; i < 3 && !this.level().isEmptyBlock(BlockPos.containing(goal)); i++) goal = goal.add(0, 2.0, 0).add(sideOf(p).scale(-jukeDir * 2.0));
        this.getNavigation().stop();
        this.getMoveControl().setWantedPosition(goal.x, goal.y, goal.z, 2.0);
        if (!p.hasLineOfSight(this) && evadeTicks > 8) evadeTicks = 8;
    }

    // ------------------------------------------------------------------ 근접 3종
    private void meleeHit(ServerLevel sl, int k, LivingEntity t) {
        Vec3 fwd = Vec3.directionFromRotation(0, this.getYRot());
        switch (k) {
            case 1 -> {                                                    // 날개 할퀴기: 펼친 날개(양옆 2.5칸)를 앞으로 감싸듯 내리찍음 → 앞쪽 넓은 반원 3칸
                this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.6F);
                for (LivingEntity e : victims(3.0, 2.5)) {
                    Vec3 to = e.position().subtract(this.position()).multiply(1, 0, 1).normalize();
                    if (to.dot(fwd) > -0.15 && e.distanceTo(this) < 3.6) strike(e, 8.0F, 0.5, false);
                }
            }
            case 2 -> {                                                    // 목 뻗어 물기: 목이 늘어나는 만큼(정면 좁게 2.8칸) + 앞으로 돌진
                this.setDeltaMovement(this.getDeltaMovement().add(fwd.scale(0.6)));
                if (t != null && t.isAlive() && this.distanceTo(t) < 3.4 && this.hasLineOfSight(t)) {
                    Vec3 to = t.position().subtract(this.position()).multiply(1, 0, 1).normalize();
                    if (to.dot(fwd) > 0.5) {
                        strike(t, 10.0F, 0.3, true);
                        this.playSound(SoundEvents.PHANTOM_BITE, 1.5F, 0.4F);
                    }
                }
            }
            default -> {                                                   // 촉수 휘두르기: 배 밑으로 늘어진 촉수 다발이 한 바퀴 → 주변 2.8칸, 아래쪽으로 더 깊게
                this.playSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.2F, 0.5F);
                this.playSound(SoundEvents.SLIME_ATTACK, 1.0F, 0.5F);
                for (LivingEntity e : victims(2.8, 3.5)) if (e.distanceTo(this) < 3.6) strike(e, 6.0F, 1.2, false);
                sl.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX(), this.getY() - 0.3, this.getZ(), 3, 1.0, 0.2, 1.0, 0);
            }
        }
    }

    private java.util.List<LivingEntity> victims(double r) { return victims(r, 1.5); }

    private java.util.List<LivingEntity> victims(double r, double down) {
        return this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(r, 1.5, r).expandTowards(0, -down, 0),
                e -> e != this && e.isAlive() && !InfectedHumanEntity.isInfected(e) && !(e instanceof Player p && (p.isCreative() || p.isSpectator())));
    }

    private void strike(LivingEntity e, float dmg, double knock, boolean infect) {
        if (e.hurt(this.damageSources().mobAttack(this), dmg)) {
            Vec3 push = e.position().subtract(this.position()).multiply(1, 0, 1).normalize().scale(knock);
            e.setDeltaMovement(e.getDeltaMovement().add(push.x, 0.2 + knock * 0.15, push.z));
            e.hurtMarked = true;
            if (infect && this.random.nextFloat() < 0.4F) MyceliumEffect.stack(e);
        }
    }

    // ------------------------------------------------------------------ 특수 ④ 광역 비명
    private void wideScream(ServerLevel sl) {
        this.playSound(ModSounds.SCREAMER_SCREAM.get(), 4.0F, 0.95F + this.random.nextFloat() * 0.1F);
        Vec3 c = this.position().add(0, 0.8, 0);
        sl.sendParticles(ParticleTypes.SONIC_BOOM, c.x, c.y, c.z, 1, 0, 0, 0, 0);
        for (LivingEntity e : victims(10.0)) {
            double d = e.distanceTo(this);
            if (d > 10.0) continue;
            e.hurt(this.damageSources().sonicBoom(this), (float) (8.0 * (1.0 - d / 10.0)) + 1.0F);
            Vec3 push = e.position().subtract(this.position()).normalize().scale(1.2 * (1.0 - d / 10.0) + 0.3);
            e.setDeltaMovement(e.getDeltaMovement().add(push.x, 0.35, push.z));
            e.hurtMarked = true;
        }
        for (Player p : sl.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(16.0))) {
            if (p.isCreative() || p.isSpectator()) continue;
            p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0, false, false));
            p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80, 0, false, false));
            com.example.encroach.core.Sanity.add(p, -com.example.encroach.SanityConfig.SCREAM.get());   // 정신력 (요구 #180)
        }
        // 음파가 닿는 범위(24칸)의 감염체·변이체를 끌어모으고 신속 II · 힘 I (10초)
        LivingEntity t = this.getTarget();
        for (Mob m : sl.getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(WAVE_RADIUS),
                e -> e != this && e.isAlive() && InfectedHumanEntity.isInfected(e) && e.distanceTo(this) <= WAVE_RADIUS)) {
            m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 1));
            m.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 0));
            if (t != null) {
                double follow = m.getAttributeValue(Attributes.FOLLOW_RANGE);
                if (m.getTarget() == null && m.distanceToSqr(t) < follow * follow) m.setTarget(t);
                else if (m.getTarget() == null) m.getNavigation().moveTo(t.getX(), t.getY(), t.getZ(), 1.3);
            } else if (m.getTarget() == null) {
                m.getNavigation().moveTo(this.getX(), this.getY(), this.getZ(), 1.3);                   // 사냥감이 없으면 비명자 곁으로 모임
            }
            sl.sendParticles(ParticleTypes.ANGRY_VILLAGER, m.getX(), m.getY() + m.getBbHeight() + 0.3, m.getZ(), 1, 0, 0, 0, 0);
        }
        if (sl.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            BlockPos o = this.blockPosition();
            int broken = 0;
            for (BlockPos p : BlockPos.betweenClosed(o.offset(-6, -4, -6), o.offset(6, 6, 6))) {
                if (broken >= 40) break;
                if (p.distSqr(o) <= 36 && shatter(sl, p)) broken++;
            }
        }
    }

    // ------------------------------------------------------------------ 특수 ⑤ 집중 음파
    private void focusShot(ServerLevel sl, Vec3 aim) {
        Vec3 from = this.position().add(0, 0.8, 0).add(Vec3.directionFromRotation(0, this.getYRot()).scale(1.2));
        Vec3 dir = aim.subtract(from).normalize();
        this.playSound(ModSounds.BAT_SCREECH.get(), 3.0F, 0.6F);
        this.playSound(SoundEvents.WARDEN_SONIC_BOOM, 2.0F, 1.2F);
        var dust = new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(0.75F, 0.03F, 0.07F), 1.6F);
        java.util.Set<LivingEntity> hit = new java.util.HashSet<>();
        boolean grief = sl.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
        int broken = 0;
        for (double s = 0; s < 24.0; s += 0.5) {
            Vec3 p = from.add(dir.scale(s));
            if ((int) (s * 2) % 3 == 0) sl.sendParticles(ParticleTypes.SONIC_BOOM, p.x, p.y, p.z, 1, 0, 0, 0, 0);
            for (int i = 0; i < 6; i++) {                                    // 음파 고리
                double a = i * Math.PI / 3 + s;
                Vec3 side = dir.cross(new Vec3(0, 1, 0)).normalize();
                if (side.lengthSqr() < 1.0E-4) side = new Vec3(1, 0, 0);
                Vec3 up = side.cross(dir).normalize();
                Vec3 q = p.add(side.scale(Math.cos(a) * 0.6)).add(up.scale(Math.sin(a) * 0.6));
                sl.sendParticles(dust, q.x, q.y, q.z, 1, 0, 0, 0, 0);
            }
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(p, p).inflate(1.2),
                    e -> e != this && e.isAlive() && !InfectedHumanEntity.isInfected(e))) {
                if (e instanceof Player pl && (pl.isCreative() || pl.isSpectator())) continue;
                if (hit.add(e)) {
                    e.hurt(this.damageSources().sonicBoom(this), 12.0F);
                    com.example.encroach.effect.SonicMarkEffect.mark(e, MARK_TICKS);           // 표식: 주변 감염체가 끝까지 추적
                    if (this.getTarget() == null || !(this.getTarget().hasEffect(com.example.encroach.effect.ModEffects.SONIC_MARK))) this.setTarget(e);
                    e.setDeltaMovement(e.getDeltaMovement().add(dir.x * 1.2, 0.4, dir.z * 1.2));
                    e.hurtMarked = true;
                }
            }
            BlockPos bp = BlockPos.containing(p);
            if (grief && broken < 20 && shatter(sl, bp)) broken++;
            if (!sl.getBlockState(bp).getCollisionShape(sl, bp).isEmpty() && !fragile(sl.getBlockState(bp), sl.getBlockState(bp).getDestroySpeed(sl, bp))) break;   // 단단한 벽에서 멈춤
        }
    }

    private static boolean fragile(BlockState st, float hard) {
        if (st.isAir() || hard < 0) return false;
        return (hard > 0 && hard <= 0.6F) || st.is(BlockTags.WOODEN_DOORS) || st.is(BlockTags.WOODEN_TRAPDOORS) || st.is(BlockTags.LEAVES)
                || st.is(BlockTags.IMPERMEABLE) || st.is(BlockTags.ICE);
    }

    private boolean shatter(ServerLevel sl, BlockPos p) {
        BlockState st = sl.getBlockState(p);
        if (!fragile(st, st.getDestroySpeed(sl, p)) || st.getFluidState().isSource()) return false;
        return sl.destroyBlock(p.immutable(), true, this);
    }

    /** 광역 비명 음파 한 겹 */
    private void wave(ServerLevel sl, double r) {
        var dust = new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(0.7F, 0.03F, 0.07F), 2.2F);
        int n = (int) Math.min(300, 30 * r);
        double cy = this.getY() + 0.8;
        for (int i = 0; i < n; i++) {
            double a = i * 2.399963, y = (1.0 - (i + 0.5) / n * 2.0) * 0.5, rr = Math.sqrt(Math.max(0, 1 - y * y / 0.25));
            sl.sendParticles(dust, this.getX() + Math.cos(a) * rr * r, cy + y * r, this.getZ() + Math.sin(a) * rr * r, 1, 0, 0, 0, 0);
        }
    }

    // ------------------------------------------------------------------ 애니메이션 값 (클라이언트)
    private void clientAnim() {
        swellAO = swellA; screamAO = screamA; focusAO = focusA; progO = prog;
        int st = getState();
        swellA += ((st == SWELL ? 1.0F : 0.0F) - swellA) * 0.15F;
        screamA += ((st == SCREAM ? 1.0F : 0.0F) - screamA) * (st == SCREAM ? 0.35F : 0.1F);
        focusA += ((st == FOCUS ? 1.0F : 0.0F) - focusA) * 0.25F;
        if (st == ATTACK) {
            int k = Math.max(1, Math.min(3, this.entityData.get(KIND)));
            prog = Math.min(1.0F, prog + 1.0F / ATTACK_LEN[k]);
        } else prog = 0.0F;
        if (this.random.nextInt(4) == 0) {
            this.level().addParticle(ParticleTypes.CRIMSON_SPORE, this.getRandomX(1.0), this.getRandomY(), this.getRandomZ(1.0), 0, 0, 0);
        }
        if (this.random.nextInt(12) == 0) {                                 // 배에서 떨어지는 핏물
            this.level().addParticle(ParticleTypes.DRIPPING_DRIPSTONE_LAVA, this.getRandomX(0.5), this.getY(), this.getRandomZ(0.5), 0, 0, 0);
        }
    }

    private float progAt(float pt) { return Mth.lerp(Mth.clamp(pt, 0.0F, 1.0F), progO, prog); }
    private static float smooth(float x) { x = Mth.clamp(x, 0.0F, 1.0F); return x * x * (3 - 2 * x); }

    /** 공격 k 의 준비 자세 (0~1): 진행도 0~0.4 에 걸쳐 들어가고, 타격 순간 빠르게 풀림 */
    public float getWind(int k, float pt) {
        if (getState() != ATTACK || this.entityData.get(KIND) != k) return 0.0F;
        float p = progAt(pt);
        return p < 0.4F ? smooth(p / 0.4F) : 1.0F - smooth((p - 0.4F) / 0.12F);
    }

    /** 공격 k 의 타격 자세 (0~1): 0.38~0.5 에 확 들어갔다가 끝까지 천천히 회복 */
    public float getStrike(int k, float pt) {
        if (getState() != ATTACK || this.entityData.get(KIND) != k) return 0.0F;
        float p = progAt(pt);
        if (p < 0.38F) return 0.0F;
        return p < 0.5F ? smooth((p - 0.38F) / 0.12F) : 1.0F - smooth((p - 0.5F) / 0.5F);
    }

    public float getSwellAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0.0F, 1.0F), swellAO, swellA); }
    public float getScreamAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0.0F, 1.0F), screamAO, screamA); }
    public float getFocusAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0.0F, 1.0F), focusAO, focusA); }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putInt("ScreamCd", screamCd); tag.putInt("FocusCd", focusCd); }
    @Override
    public void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag); screamCd = tag.getInt("ScreamCd"); focusCd = tag.getInt("FocusCd"); }

    @Override protected SoundEvent getAmbientSound() { return ModSounds.SCREAMER_IDLE.get(); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return ModSounds.SCREAMER_HURT.get(); }
    @Override protected SoundEvent getDeathSound() { return ModSounds.SCREAMER_SCREAM.get(); }
    @Override public float getVoicePitch() { return 0.9F + this.random.nextFloat() * 0.2F; }
    @Override public int getAmbientSoundInterval() { return 120; }
    @Override protected float getSoundVolume() { return 1.5F; }

    /**
     * 싸움 판단: 사냥감 주변 3~5칸, 머리 높이보다 2칸 위에서 맴돌다가
     *  - 광역 비명 준비됨 + 14칸 안 → 광역 비명 / 집중 음파 준비됨 + 6~24칸 + 보임 → 집중 음파 (둘 다 되면 무작위)
     *  - 가까우면(4.5칸 안) 근접 3종 중 무작위
     */
    static class CombatGoal extends Goal {
        private final ScreamerEntity mob;
        private float orbit;
        private int repath, dive;

        CombatGoal(ScreamerEntity mob) { this.mob = mob; this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }

        @Override public boolean canUse() { LivingEntity t = mob.getTarget(); return t != null && t.isAlive(); }
        @Override public boolean canContinueToUse() { return canUse(); }
        @Override public void start() { mob.setAggressive(true); orbit = mob.getRandom().nextFloat() * Mth.TWO_PI; }
        @Override public void stop() { mob.setAggressive(false); mob.getNavigation().stop(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }

        @Override
        public void tick() {
            LivingEntity t = mob.getTarget();
            if (t == null) return;
            mob.getLookControl().setLookAt(t, 30.0F, 30.0F);
            if (mob.getState() != IDLE) return;
            double d = mob.distanceTo(t);
            boolean see = mob.hasLineOfSight(t);
            boolean canWide = mob.screamCd <= 0 && d < 14.0;
            boolean canFocus = mob.focusCd <= 0 && d > 6.0 && d < 24.0 && see;
            if (mob.evadeTicks > 0) {                                       // 도망 중: 가끔 멀리서 집중 음파로 맞받아침, 근접·급강하는 안 함
                dive = 0;
                if (canFocus && mob.getRandom().nextInt(25) == 0) mob.startFocus();
                return;
            }
            if (canWide && (!canFocus || mob.getRandom().nextBoolean())) { mob.startSwell(); return; }
            if (canFocus) { mob.startFocus(); return; }
            if (d < 3.6 && mob.meleeCd <= 0 && see) { mob.startAttack(); dive = 0; return; }
            // 평소엔 사냥감 머리 위 6~9칸 높이에서 빠르게 원을 그리며 흔들리듯 날다가(겨누기 힘듦),
            // 근접 쿨타임이 끝나면 가끔 급강하해 붙어서 공격하고 다시 높이 올라감
            if (dive <= 0 && mob.meleeCd <= 0 && mob.getRandom().nextInt(40) == 0) dive = 60;
            boolean diving = dive > 0;
            if (dive > 0) dive--;
            orbit += diving ? 0.05F : 0.14F;
            double r = diving ? 2.0 : 6.0 + Mth.sin(orbit * 0.7F) * 2.0;
            double h = diving ? 1.2 : 6.0 + Mth.sin(orbit * 1.9F) * 1.5 + Mth.sin(orbit * 4.3F) * 0.8;
            Vec3 goal = new Vec3(t.getX() + Mth.sin(orbit) * r, t.getEyeY() + h, t.getZ() + Mth.cos(orbit) * r);
            if (!mob.level().isEmptyBlock(BlockPos.containing(goal))) goal = goal.add(0, -Math.min(h - 1.0, 4.0), 0);   // 천장이 낮으면 낮춤
            if (--repath <= 0) {
                repath = diving ? 2 : 4;
                mob.getNavigation().stop();
                mob.getMoveControl().setWantedPosition(goal.x, goal.y, goal.z, diving ? 2.0 : 1.7);
            }
        }
    }

    /** 높은 곳을 좋아함: 떠돌 때 주변의 더 높은 빈 공간(최대 20칸 위)을 골라 빠르게 옮겨 다님 */
    static class HighWanderGoal extends Goal {
        private final ScreamerEntity mob;
        HighWanderGoal(ScreamerEntity mob) { this.mob = mob; this.setFlags(EnumSet.of(Flag.MOVE)); }
        @Override public boolean canUse() { return mob.getTarget() == null && mob.evadeTicks <= 0 && mob.getState() == IDLE && mob.getNavigation().isDone() && mob.getRandom().nextInt(15) == 0; }
        @Override public void start() {
            Vec3 best = null;
            for (int i = 0; i < 6; i++) {                                   // 후보 중 가장 높은 곳
                Vec3 p = mob.randomAirSpot(14, 8, 22);
                if (p != null && (best == null || p.y > best.y)) best = p;
            }
            if (best != null) mob.getMoveControl().setWantedPosition(best.x, best.y, best.z, 1.5);
        }
    }
}
