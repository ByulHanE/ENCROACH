package com.example.encroach.entity.infected.land;

import com.example.encroach.PigConfig;
import com.example.encroach.client.animation.InfectedPigAnimations;
import com.example.encroach.client.model.InfectedPigModel;
import com.example.encroach.effect.MyceliumEffect;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.entity.infected.CorpseEntity;
import com.example.encroach.entity.infected.InfectedHumanEntity;
import com.example.encroach.entity.infected.ai.InvestigateNoiseGoal;
import com.example.encroach.core.NoiseEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.*;

/**
 * 토르크 트리아스 (infected_pig) — 진흙 갑옷을 두른 거대한 감염 멧돼지 · 중급 엘리트 돌격병.
 *  코로 사는 괴수: 냄새 16칸(벽 너머) · 피 흘리는(체력 50% 이하) 대상 32칸 · 물을 건너거나 2칸 넘게 뛰어내리면 냄새가 끊김 · 소리에 멈춰 귀를 기울임 · 시야 8칸.
 *  기술(판정 = 애니메이션에서 잰 자리): ① 엄니 들이받기 10틱 · ② 갈아엎기 돌진(땅 긁기 16틱 → 6칸 질주) · ③ 엄니 휘두르기 11틱 · ④ 짓밟기 10 · 16틱(넘어진 대상) ·
 *  ⑤ 흙 뿌리기 12틱(뒤쪽, 실명) · ⑥ 위협 돌진(처음 만난 대상 — 물러나면 놓아줌) · ⑦ 빗나가면 급선회 재돌진 1번 · ⑧ 진흙탕 매복 · ⑨ 꽥(감염 가축 부르기).
 *  흙 갑옷 최대 3겹(겹당 −13%, 맞으면 1겹씩 떨어짐, 물에 빠지면 몸을 털며 0겹) · 감염 흙 · 몸 비벼 영역 · 시체 · 음식 먹기 · 체력 40% 아래 분노 폭주 → 4초 헐떡임.
 *  약점: 위에서 등 틈 · 찢긴 왼쪽 옆구리 ×1.5. 수치: config/encroach-pig.toml
 */
public class InfectedPigEntity extends LandInfected implements InfectedPigModel.Animated {
    private static final EntityDataAccessor<Byte> FLAGS = SynchedEntityData.defineId(InfectedPigEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> GAIT = SynchedEntityData.defineId(InfectedPigEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> MUD = SynchedEntityData.defineId(InfectedPigEntity.class, EntityDataSerializers.BYTE);
    private static final int F_RAGE = 1, F_PANT = 2, F_AMBUSH = 4, F_WALLOW = 8, F_EAT = 16, F_RUB = 32;
    private static final byte EV_GORE = 81, EV_SWEEP = 82, EV_TRAMPLE = 83, EV_DIRT = 84, EV_PREP = 85, EV_SKID = 86, EV_THREAT = 87, EV_SQUEAL = 88, EV_SHAKE = 89, EV_SNIFF = 90, EV_LISTEN = 91;
    static final int GORE = 0, SWEEP = 1, TRAMPLE = 2, DIRT = 3;
    private static final ResourceLocation RAGE_SPEED = ResourceLocation.fromNamespaceAndPath("encroach", "pig_rage_speed");
    private static final ResourceLocation RAGE_KB = ResourceLocation.fromNamespaceAndPath("encroach", "pig_rage_knockback");
    private static final ResourceLocation TERR_SPEED = ResourceLocation.fromNamespaceAndPath("encroach", "pig_territory_speed");

    public final AnimationState idle = new AnimationState(), sniff = new AnimationState(), listen = new AnimationState(), threat = new AnimationState(),
            prep = new AnimationState(), skid = new AnimationState(), gore = new AnimationState(), sweep = new AnimationState(), trample = new AnimationState(),
            dirt = new AnimationState(), rub = new AnimationState(), wallow = new AnimationState(), shake = new AnimationState(), squeal = new AnimationState(),
            rage = new AnimationState(), eat = new AnimationState(), ambush = new AnimationState(), pant = new AnimationState(), hurtA = new AnimationState(),
            death = new AnimationState();
    private final int[] endAt = new int[12];

    // ---- 서버 상태
    private int move, goreCd, sweepCd, trampleCd, dirtCd, chargeCd = 60, fakeCd, squealCd;
    private int chargeT = -1, chargeTicks, skidT, threatT, watchT, listenT, sniffT, squealT, shakeT, wallowT, rubT, eatT, rageT, pantT, rainT;
    private boolean fake, recharged, chargeHit, rageDone, wetShake, ambushBoost, squealed;
    private double watchDist;
    private Vec3 chargeDir = Vec3.ZERO, chargeFrom = Vec3.ZERO;
    private long lastNoise, terrUntil;
    private BlockPos terrCenter;
    private Entity food;
    private final Set<Integer> threatened = new HashSet<>();
    private final Map<LivingEntity, Long> downed = new WeakHashMap<>();
    private int lostScent;

    public InfectedPigEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 15;
        stats(PigConfig.HEALTH.get(), PigConfig.DAMAGE.get(), PigConfig.SPEED.get());
        var a = this.getAttribute(Attributes.ARMOR); if (a != null) a.setBaseValue(PigConfig.ARMOR.get());
        var k = this.getAttribute(Attributes.KNOCKBACK_RESISTANCE); if (k != null) k.setBaseValue(PigConfig.KNOCKBACK.get());
        var f = this.getAttribute(Attributes.FOLLOW_RANGE); if (f != null) f.setBaseValue(Math.max(PigConfig.BLOOD.get(), PigConfig.SMELL.get()));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 60).add(Attributes.MOVEMENT_SPEED, 0.22).add(Attributes.ATTACK_DAMAGE, 9)
                .add(Attributes.ARMOR, 5).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).add(Attributes.FOLLOW_RANGE, 32).add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(FLAGS, (byte) 0); b.define(GAIT, (byte) 0); b.define(MUD, (byte) 0); }
    private boolean flag(int bit) { return (this.entityData.get(FLAGS) & bit) != 0; }
    private void flag(int bit, boolean on) { byte f = this.entityData.get(FLAGS); byte n = (byte) (on ? f | bit : f & ~bit); if (n != f) this.entityData.set(FLAGS, n); }
    private void gait(int g) { if (this.entityData.get(GAIT) != g) this.entityData.set(GAIT, (byte) g); }
    public int mud() { return this.entityData.get(MUD); }
    private void mud(int n) { this.entityData.set(MUD, (byte) Mth.clamp(n, 0, 3)); }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new StrikeGoal(this, 1.15));
        this.goalSelector.addGoal(4, new FoodGoal(this));
        this.goalSelector.addGoal(5, new InvestigateNoiseGoal(this));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
    }
    @Override protected int deathTicks() { return 40; }
    @Override public boolean causeFallDamage(float d, float m, DamageSource s) { return d > 6 && super.causeFallDamage(d - 3, m, s); }
    @Override public boolean shouldShowName() { return !flag(F_AMBUSH) && super.shouldShowName(); }

    // ================================================================ Animated
    @Override public AnimationState idleState() { return idle; }
    @Override public AnimationState sniffState() { return sniff; }
    @Override public AnimationState listenState() { return listen; }
    @Override public AnimationState threatState() { return threat; }
    @Override public AnimationState chargePrepState() { return prep; }
    @Override public AnimationState skidState() { return skid; }
    @Override public AnimationState goreState() { return gore; }
    @Override public AnimationState sweepState() { return sweep; }
    @Override public AnimationState trampleState() { return trample; }
    @Override public AnimationState dirtKickState() { return dirt; }
    @Override public AnimationState rubState() { return rub; }
    @Override public AnimationState wallowState() { return wallow; }
    @Override public AnimationState shakeState() { return shake; }
    @Override public AnimationState squealState() { return squeal; }
    @Override public AnimationState rageState() { return rage; }
    @Override public AnimationState eatState() { return eat; }
    @Override public AnimationState ambushState() { return ambush; }
    @Override public AnimationState pantState() { return pant; }
    @Override public AnimationState hurtState() { return hurtA; }
    @Override public AnimationState deathState() { return death; }
    @Override public int gaitKind() { return this.entityData.get(GAIT); }
    @Override public int armorLayers() { return mud(); }
    public boolean isRaging() { return flag(F_RAGE); }

    @Override
    public void handleEntityEvent(byte id) {
        switch (id) {
            case EV_GORE -> once(gore, 0, InfectedPigAnimations.GORE_LENGTH_TICKS);
            case EV_SWEEP -> once(sweep, 1, InfectedPigAnimations.TUSK_SWEEP_LENGTH_TICKS);
            case EV_TRAMPLE -> once(trample, 2, InfectedPigAnimations.TRAMPLE_LENGTH_TICKS);
            case EV_DIRT -> once(dirt, 3, InfectedPigAnimations.DIRT_KICK_LENGTH_TICKS);
            case EV_PREP -> once(prep, 4, InfectedPigAnimations.CHARGE_PREP_LENGTH_TICKS);
            case EV_SKID -> once(skid, 5, InfectedPigAnimations.SKID_TURN_LENGTH_TICKS);
            case EV_THREAT -> once(threat, 6, InfectedPigAnimations.THREAT_LENGTH_TICKS);
            case EV_SQUEAL -> once(squeal, 7, InfectedPigAnimations.SQUEAL_LENGTH_TICKS);
            case EV_SHAKE -> once(shake, 8, InfectedPigAnimations.SHAKE_LENGTH_TICKS);
            case EV_SNIFF -> once(sniff, 9, InfectedPigAnimations.SNIFF_AIR_LENGTH_TICKS);
            case EV_LISTEN -> once(listen, 10, InfectedPigAnimations.LISTEN_LENGTH_TICKS);
            default -> super.handleEntityEvent(id);
        }
    }
    @Override public void handleDamageEvent(DamageSource src) { super.handleDamageEvent(src); once(hurtA, 11, InfectedPigAnimations.HURT_LENGTH_TICKS); }
    private void once(AnimationState s, int i, int len) { s.start(this.tickCount); endAt[i] = this.tickCount + len; }
    private void clientAnim() {
        if (!this.isAlive()) { death.startIfStopped(this.tickCount); return; }
        AnimationState[] one = {gore, sweep, trample, dirt, prep, skid, threat, squeal, shake, sniff, listen, hurtA};
        for (int i = 0; i < one.length; i++) if (this.tickCount >= endAt[i]) one[i].stop();
        loop(rage, F_RAGE); loop(pant, F_PANT); loop(ambush, F_AMBUSH); loop(wallow, F_WALLOW); loop(eat, F_EAT); loop(rub, F_RUB);
        boolean still = this.getDeltaMovement().horizontalDistanceSqr() < 1.0E-4 && !flag(F_PANT | F_AMBUSH | F_WALLOW | F_EAT | F_RUB);
        if (still) idle.startIfStopped(this.tickCount); else idle.stop();
        if (gaitKind() == 2 && this.onGround() && this.random.nextInt(2) == 0) {              // 돌진: 흙이 튐
            BlockState s = this.level().getBlockState(this.blockPosition().below());
            if (!s.isAir()) this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, s), this.getX() + (this.random.nextDouble() - 0.5), this.getY() + 0.1, this.getZ() + (this.random.nextDouble() - 0.5), 0, 0.2, 0);
        }
        if (flag(F_RAGE) && this.random.nextInt(4) == 0)                                     // 분노: 등 생살에서 피가 흐름
            this.level().addParticle(ParticleTypes.CRIMSON_SPORE, this.getX() + (this.random.nextDouble() - 0.5) * 0.6, this.getY() + 1.3, this.getZ() + (this.random.nextDouble() - 0.5) * 0.6, 0, 0, 0);
    }
    private void loop(AnimationState s, int bit) { if (flag(bit)) s.startIfStopped(this.tickCount); else s.stop(); }
    private void ev(byte id) { this.level().broadcastEntityEvent(this, id); }

    /** 다른 일을 하느라 멈춰 있음 (걷기 · 기술 안 함) */
    private boolean busy() {
        return listenT > 0 || sniffT > 0 || squealT > 0 || threatT > 0 || skidT > 0 || shakeT > 0 || (chargeT >= 0 && chargeT < 16)
                || flag(F_PANT | F_AMBUSH | F_WALLOW | F_EAT | F_RUB);
    }
    @Override public boolean isImmobile() { return super.isImmobile() || busy(); }

    // ================================================================ 기술 고르기 (LandInfected 동작 틀: ① ③ ④ ⑤)
    @Override protected double strikeStart() { return chargeT >= 0 || busy() ? 0 : Math.max(PigConfig.GORE_RANGE.get(), 2.6); }
    @Override protected int strikeWindup() { return switch (move) { case SWEEP -> InfectedPigAnimations.SWEEP_HIT_TICK; case TRAMPLE -> InfectedPigAnimations.TRAMPLE_HIT_TICK; case DIRT -> InfectedPigAnimations.DIRT_HIT_TICK; default -> InfectedPigAnimations.GORE_HIT_TICK; }; }
    @Override protected int strikeRecover() { return switch (move) { case SWEEP -> 5; case TRAMPLE -> 8; case DIRT -> 4; default -> 4; }; }
    @Override protected int strikeCooldown() { return 6; }
    @Override
    protected void beginStrike(LivingEntity t) {
        if (busy() || chargeT >= 0) { cancelStrike(); return; }
        double d = this.distanceTo(t);
        Vec3 to = t.position().subtract(this.position()).multiply(1, 0, 1);
        double ang = to.lengthSqr() < 1e-4 ? 0 : Math.toDegrees(Math.acos(Mth.clamp(to.normalize().dot(forward()), -1, 1)));
        if (isDowned(t) && trampleCd <= 0 && d <= 2.0) { move = TRAMPLE; trampleCd = PigConfig.TRAMPLE_CD.get(); ev(EV_TRAMPLE); }
        else if (ang > 35 && d <= 2.6 && sweepCd <= 0) { move = SWEEP; sweepCd = PigConfig.SWEEP_CD.get(); ev(EV_SWEEP); }
        else if (goreCd <= 0 && d <= PigConfig.GORE_RANGE.get() + 0.2) { move = GORE; goreCd = PigConfig.GORE_CD.get(); ev(EV_GORE); this.playSound(SoundEvents.HOGLIN_ANGRY, 1.2F, 0.7F); }
        else if (sweepCd <= 0 && d <= 2.6) { move = SWEEP; sweepCd = PigConfig.SWEEP_CD.get(); ev(EV_SWEEP); }
        else cancelStrike();
    }
    @Override
    protected void strikeTick(LivingEntity t, int tick) {
        if (move == TRAMPLE && tick == InfectedPigAnimations.TRAMPLE_HIT2_TICK) trampleHit();       // 두 번째 내리찍기
        if (move == TRAMPLE && tick == InfectedPigAnimations.TRAMPLE_HIT_TICK - 1) this.playSound(SoundEvents.HOGLIN_ANGRY, 1.3F, 0.6F);
    }
    @Override
    protected void strikeImpact(LivingEntity t) {
        if (!(this.level() instanceof ServerLevel sl)) return;
        switch (move) {
            case GORE -> {                                                                      // 머리 앞 1.5 · 높이 1.1, 반경 0.9 — 아래에서 위로 쳐올려 띄움
                float dmg = (float) (double) PigConfig.DAMAGE.get() * (ambushBoost ? (float) (double) PigConfig.AMBUSH_MULT.get() : 1F);
                ambushBoost = false;
                for (LivingEntity e : victims(local(1.5, 1.1, 0), 0.9)) if (e.hurt(this.damageSources().mobAttack(this), dmg)) {
                    Vec3 f = forward();
                    e.setDeltaMovement(e.getDeltaMovement().add(f.x * 0.35, PigConfig.GORE_LAUNCH.get(), f.z * 0.35)); e.hurtMarked = true;
                    if (this.random.nextFloat() < 0.5F) MyceliumEffect.stack(e);                // 감염 수치 '소'
                    blood(e.position().add(0, e.getBbHeight() * 0.5, 0), 12, 0.3);
                }
                this.playSound(SoundEvents.HOGLIN_ATTACK, 1.4F, 0.7F);
            }
            case SWEEP -> {                                                                     // 엄니 끝 경로 세 점 (오른쪽으로 휘두름), 반경 0.8 — 옆으로 밀쳐냄
                Set<LivingEntity> hit = new HashSet<>();
                Vec3 right = local(0, 0, 1).subtract(this.position());
                for (Vec3 c : new Vec3[]{local(1.79, 0.77, 0.24), local(1.65, 0.69, 0.62), local(0.98, 0.51, 1.08)})
                    for (LivingEntity e : victims(c, 0.8)) if (hit.add(e) && e.hurt(this.damageSources().mobAttack(this), (float) (double) PigConfig.SWEEP_DMG.get())) {
                        e.setDeltaMovement(e.getDeltaMovement().add(right.x * 0.9, 0.25, right.z * 0.9)); e.hurtMarked = true;
                        blood(e.position().add(0, e.getBbHeight() * 0.5, 0), 8, 0.25);
                    }
                this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.6F);
            }
            case TRAMPLE -> trampleHit();
            case DIRT -> {                                                                      // 뒷발 뒤 1.0 · 높이 0.35 에서 흙덩이 3개 (뒤쪽 부채꼴 60°)
                Vec3 at = local(-1.0, 0.35, 0);
                Vec3 back = forward().scale(-1);
                for (int k = -1; k <= 1; k++) {
                    double a = Math.toRadians(25 * k + (this.random.nextDouble() - 0.5) * 8);
                    Vec3 d = new Vec3(back.x * Math.cos(a) - back.z * Math.sin(a), 0, back.x * Math.sin(a) + back.z * Math.cos(a));
                    MudClodEntity c = new MudClodEntity(sl, this);
                    c.setPos(at.x, at.y, at.z);
                    c.shoot(d.x, 0.32, d.z, 0.95F, 3.0F);
                    sl.addFreshEntity(c);
                }
                sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MUD.defaultBlockState()), at.x, at.y, at.z, 20, 0.4, 0.2, 0.4, 0.1);
                this.playSound(SoundEvents.MUD_BREAK, 1.2F, 0.7F);
                chargeCd = 0;                                                                   // 그 뒤 바로 돌진 ② 우선
            }
        }
    }
    private void trampleHit() {
        if (!(this.level() instanceof ServerLevel sl)) return;
        for (LivingEntity e : victims(local(0.6, 0.2, 0), 0.9)) if (e.hurt(this.damageSources().mobAttack(this), (float) (double) PigConfig.TRAMPLE_DMG.get())) {
            MyceliumEffect.stack(e);                                                            // 감염 수치 '중'
            if (this.random.nextBoolean()) MyceliumEffect.stack(e);
            blood(e.position().add(0, 0.3, 0), 10, 0.3);
        }
        BlockState s = sl.getBlockState(this.blockPosition().below());
        Vec3 at = local(0.6, 0.05, 0);
        if (!s.isAir()) sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, s), at.x, at.y, at.z, 24, 0.5, 0.05, 0.5, 0.1);
        this.playSound(SoundEvents.RAVAGER_STEP, 1.4F, 0.7F);
    }
    private List<LivingEntity> victims(Vec3 c, double r) {
        return this.level().getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r + 1),
                e -> e != this && e.isAlive() && !InfectedHumanEntity.isInfected(e) && e.getBoundingBox().distanceToSqr(c) <= r * r);
    }
    private boolean isDowned(LivingEntity e) { Long u = downed.get(e); return u != null && this.level().getGameTime() < u; }

    // ================================================================ 틱
    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) { clientAnim(); return; }
        if (!(this.level() instanceof ServerLevel sl) || !this.isAlive()) return;
        if (goreCd > 0) goreCd--;
        if (sweepCd > 0) sweepCd--;
        if (trampleCd > 0) trampleCd--;
        if (dirtCd > 0) dirtCd--;
        if (chargeCd > 0) chargeCd--;
        if (fakeCd > 0) fakeCd--;
        if (squealCd > 0) squealCd--;
        if (listenT > 0) { listenT--; if (listenT == 0) { sniffT = InfectedPigAnimations.SNIFF_AIR_LENGTH_TICKS; ev(EV_SNIFF); this.playSound(SoundEvents.PIG_AMBIENT, 0.9F, 0.5F); } }
        else if (sniffT > 0) sniffT--;
        if (squealT > 0) squealT--;
        if (shakeT > 0) shakeT--;
        if (skidT > 0 && --skidT == 0) { chargeT = 16; chargeTicks = 0; chargeFrom = this.position(); chargeHit = false; aimCharge(); }   // ⑦ 급선회 뒤 다시 돌진
        LivingEntity t = this.getTarget();
        if (t != null && (!t.isAlive() || t instanceof Player p && (p.isCreative() || p.isSpectator()))) { this.setTarget(null); t = null; }
        tickRage(sl);
        tickMud(sl);
        tickSenses(sl, t);
        t = this.getTarget();
        tickCharge(sl, t);
        tickThreat(sl, t);
        tickIdle(sl, t);
        // 걸음 종류 (애니메이션)
        if (chargeT >= 16) gait(2);
        else if (t == null) gait(this.getNavigation().isInProgress() && !flag(F_RAGE) ? 4 : 0);
        else gait(this.hasLineOfSight(t) ? 1 : 3);
        if (gaitKind() == 4 && this.tickCount % 30 == 0 && this.random.nextInt(3) == 0) PigSoil.mark(sl, BlockPos.containing(local(1.3, 0, 0)));   // 파헤치기 자국
        // ⑨ 꽥: 체력 70% 아래 처음
        if (!squealed && t != null && this.getHealth() < this.getMaxHealth() * 0.7F && squealCd <= 0 && !busy() && !striking() && chargeT < 0) squeal(sl, t);
    }

    // ---------------------------------------------------------------- 감각: 냄새 · 소리
    private void tickSenses(ServerLevel sl, LivingEntity t) {
        // 소리: 새 소리가 나면 그 자리에 굳어 귀를 기울임 → 코를 들어 킁킁 → 확인하러 감 (InvestigateNoiseGoal)
        long nu = this.getPersistentData().getLong(NoiseEvents.KEY_UNTIL);
        if (t == null && nu != lastNoise && nu > sl.getGameTime() && !busy() && chargeT < 0) {
            listenT = InfectedPigAnimations.LISTEN_LENGTH_TICKS; ev(EV_LISTEN); this.getNavigation().stop();
            if (flag(F_WALLOW)) { flag(F_WALLOW, false); wallowT = 0; }
        }
        lastNoise = nu;
        if (lostScent > 0) lostScent--;
        if (this.tickCount % 20 != 0) return;
        if (t != null) {                                                                        // 냄새 자국이 끊김: 물을 건넘 · 2칸 넘게 뛰어내림 (보이지 않을 때)
            if (!this.hasLineOfSight(t) && (t.isInWater() || t.fallDistance > 2.0F || this.distanceTo(t) > PigConfig.BLOOD.get() + 4)) {
                this.setTarget(null); lostScent = PigConfig.TRAIL.get() > 0 ? 100 : 0; return;
            }
            return;
        }
        if (lostScent > 0 || flag(F_AMBUSH)) return;
        // 냄새로 찾기: 피 흘리는 대상(32칸)을 먼저, 아니면 16칸 — 벽 너머도
        double smell = PigConfig.SMELL.get(), blood = PigConfig.BLOOD.get();
        LivingEntity best = null; double bd = Double.MAX_VALUE;
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(Math.max(smell, blood)), InfectedHumanEntity::isPrey)) {
            if (e instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
            double d = e.distanceTo(this);
            boolean bleeding = e.getHealth() <= e.getMaxHealth() * 0.5F;
            boolean seen = d <= PigConfig.SIGHT.get() && this.hasLineOfSight(e) && (e.getDeltaMovement().horizontalDistanceSqr() > 1e-4 || d < PigConfig.SIGHT.get() * 0.6);
            if (!(bleeding && d <= blood) && d > smell && !seen) continue;
            double score = bleeding ? d - 100 : d;
            if (score < bd) { bd = score; best = e; }
        }
        if (best != null) {
            this.setTarget(best);
            if (!this.hasLineOfSight(best) && !busy() && chargeT < 0) { sniffT = InfectedPigAnimations.SNIFF_AIR_LENGTH_TICKS; ev(EV_SNIFF); }   // 냄새를 맡고 고개를 듦
            this.playSound(SoundEvents.HOGLIN_AMBIENT, 1.0F, 0.6F);
        }
    }

    // ---------------------------------------------------------------- ② 돌진 · ⑥ 위협 돌진 · ⑦ 급선회
    private void tickCharge(ServerLevel sl, LivingEntity t) {
        if (skidT > 0) { this.getNavigation().stop(); return; }                                  // 급선회 중 (끝나면 재돌진)
        if (chargeT == -2) chargeT = -1;
        if (chargeT < 0) {
            if (t == null || striking() || busy() || chargeCd > 0 || skidT > 0 || !this.onGround()) return;
            double d = this.distanceTo(t);
            if (d < 3.5 || d > PigConfig.CHARGE_DIST.get() + 3 || !this.hasLineOfSight(t) || !clearLine(t)) {
                // ⑤ 흙 뿌리기: 대상이 뒤쪽 5칸 안
                Vec3 to = t.position().subtract(this.position()).multiply(1, 0, 1);
                if (dirtCd <= 0 && d <= 5 && to.lengthSqr() > 1e-4 && to.normalize().dot(forward()) < -0.5) {
                    move = DIRT; dirtCd = PigConfig.DIRT_CD.get(); strikeT = 0; strikeTarget = t; ev(EV_DIRT); this.getNavigation().stop();
                }
                return;
            }
            fake = !flag(F_RAGE) && !inTerritory() && fakeCd <= 0 && !threatened.contains(t.getId());
            chargeT = 0; recharged = false; chargeHit = false;
            ev(EV_PREP); this.playSound(SoundEvents.HOGLIN_ANGRY, 1.3F, 0.6F);
            this.getNavigation().stop();
            return;
        }
        chargeT++;
        if (chargeT < 16) {                                                                     // 땅 긁기 2번 (돌진 준비)
            this.getNavigation().stop();
            if (t != null) { this.getLookControl().setLookAt(t, 30, 30); faceTo(t.position()); }
            if (chargeT % 6 == 3) {
                BlockState s = sl.getBlockState(this.blockPosition().below());
                Vec3 at = local(0.7, 0.05, -0.3);
                if (!s.isAir()) sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, s), at.x, at.y, at.z, 10, 0.2, 0.05, 0.2, 0.08);
            }
            return;
        }
        if (chargeT == 16) { chargeFrom = this.position(); chargeTicks = 0; aimCharge(); }
        // 질주
        chargeTicks++;
        this.getNavigation().stop();
        double sp = PigConfig.CHARGE_SPEED.get() * (flag(F_RAGE) ? 1.25 : 1.0);
        this.setDeltaMovement(chargeDir.x * sp, this.getDeltaMovement().y, chargeDir.z * sp);
        float yaw = (float) (Mth.atan2(chargeDir.z, chargeDir.x) * Mth.RAD_TO_DEG) - 90F;
        this.setYRot(yaw); this.yBodyRot = yaw; this.yHeadRot = yaw;
        if (chargeTicks % 2 == 0) PigSoil.mark(sl, this.blockPosition());                      // 지나간 자리 감염 흙
        if (chargeTicks % 6 == 0) this.playSound(SoundEvents.RAVAGER_STEP, 0.8F, 0.9F);
        double went = this.position().subtract(chargeFrom).horizontalDistance();
        if (fake && t != null && (this.distanceTo(t) <= 1.5 + this.getBbWidth() / 2 || went >= PigConfig.CHARGE_DIST.get())) {   // ⑥ 1.5칸 앞에서 흙을 튀기며 멈춤 → 위협
            endCharge(sl, false);
            threatT = InfectedPigAnimations.THREAT_LENGTH_TICKS; ev(EV_THREAT); watchT = 60; watchDist = this.distanceTo(t);
            fakeCd = PigConfig.FAKE_CD.get(); threatened.add(t.getId());
            this.playSound(SoundEvents.HOGLIN_ANGRY, 1.5F, 0.5F);
            return;
        }
        if (!fake) {
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.35).move(chargeDir.scale(0.4)),
                    e -> e != this && e.isAlive() && !InfectedHumanEntity.isInfected(e))) {
                if (e instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
                if (e.hurt(this.damageSources().mobAttack(this), (float) (double) PigConfig.DAMAGE.get() * (flag(F_RAGE) ? 1.1F : 1F))) {
                    double k = PigConfig.CHARGE_KNOCK.get();
                    e.setDeltaMovement(e.getDeltaMovement().add(chargeDir.x * k, 0.45, chargeDir.z * k)); e.hurtMarked = true;
                    int down = PigConfig.CHARGE_DOWN.get();
                    if (down > 0) { e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, down + 10, 6)); downed.put(e, sl.getGameTime() + down + 40); }
                    blood(e.position().add(0, e.getBbHeight() * 0.5, 0), 14, 0.3);
                    this.playSound(SoundEvents.HOGLIN_ATTACK, 1.6F, 0.6F);
                    chargeHit = true;
                }
            }
            if (chargeHit) { endCharge(sl, true); return; }
        }
        boolean wall = this.horizontalCollision;
        if (wall || went >= PigConfig.CHARGE_DIST.get() * 1.6 || chargeTicks > 40) {
            if (wall) { this.playSound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 1.0F, 0.6F); this.setDeltaMovement(this.getDeltaMovement().multiply(-0.3, 1, -0.3)); }
            if (!fake && !recharged && !wall && t != null && t.isAlive()) {                   // ⑦ 빗나감: 미끄러지며 급선회 → 한 번만 다시 돌진
                recharged = true; chargeT = -2;                                                // -2 = 급선회 중 (재돌진 대기)
                skidT = InfectedPigAnimations.SKID_TURN_LENGTH_TICKS; ev(EV_SKID);
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.3, 1, 0.3));
                gait(0);
                return;
            }
            endCharge(sl, true);
        }
    }
    private void aimCharge() {
        LivingEntity t = this.getTarget();
        Vec3 to = t != null ? t.position().subtract(this.position()).multiply(1, 0, 1) : forward();
        chargeDir = to.lengthSqr() < 1e-4 ? forward() : to.normalize();
    }
    private void endCharge(ServerLevel sl, boolean real) {
        chargeT = -1;
        chargeCd = flag(F_RAGE) ? 80 : PigConfig.CHARGE_CD.get();
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.2, 1, 0.2));
        BlockState s = sl.getBlockState(this.blockPosition().below());
        if (!s.isAir()) sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, s), this.getX(), this.getY() + 0.1, this.getZ(), 20, 0.6, 0.1, 0.6, 0.12);
    }
    private void faceTo(Vec3 p) {
        Vec3 to = p.subtract(this.position());
        float yaw = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90F;
        float y = Mth.approachDegrees(this.getYRot(), yaw, 12F);
        this.setYRot(y); this.yBodyRot = y;
    }
    /** 돌진 길이 비었나 (발 · 몸 높이 블록) */
    private boolean clearLine(LivingEntity t) {
        Vec3 a = this.position(), b = t.position();
        double len = a.distanceTo(b);
        for (double s = 1.0; s < len; s += 0.5) {
            Vec3 p = a.add(b.subtract(a).scale(s / len));
            for (double h : new double[]{0.5, 1.2}) {
                BlockPos bp = BlockPos.containing(p.x, p.y + h, p.z);
                if (!this.level().getBlockState(bp).getCollisionShape(this.level(), bp).isEmpty()) return false;
            }
        }
        return true;
    }

    // ---------------------------------------------------------------- ⑥ 위협 뒤 지켜봄
    private void tickThreat(ServerLevel sl, LivingEntity t) {
        if (threatT > 0) { threatT--; this.getNavigation().stop(); if (t != null) this.getLookControl().setLookAt(t, 30, 30); if (threatT % 8 == 6) this.playSound(SoundEvents.RAVAGER_STEP, 1.0F, 0.8F); return; }
        if (watchT > 0) {
            watchT--;
            this.getNavigation().stop();
            if (t == null) { watchT = 0; return; }
            this.getLookControl().setLookAt(t, 30, 30);
            if (this.distanceTo(t) > watchDist + 2.0 && !inTerritory()) { this.setTarget(null); watchT = 0; return; }   // 물러남 → 쫓지 않음
            if (watchT == 0) chargeCd = 0;                                                    // 버팀 → 진짜 돌진
        }
    }

    // ---------------------------------------------------------------- 분노 폭주 · 헐떡임
    private void tickRage(ServerLevel sl) {
        if (!rageDone && rageT == 0 && this.getHealth() < this.getMaxHealth() * PigConfig.RAGE.get()) {
            rageT = PigConfig.RAGE_SECONDS.get() * 20; flag(F_RAGE, true);
            var s = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (s != null && !s.hasModifier(RAGE_SPEED)) s.addTransientModifier(new AttributeModifier(RAGE_SPEED, 0.25, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            var k = this.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
            if (k != null && !k.hasModifier(RAGE_KB)) k.addTransientModifier(new AttributeModifier(RAGE_KB, 1.0, AttributeModifier.Operation.ADD_VALUE));
            flag(F_WALLOW, false); flag(F_EAT, false); flag(F_RUB, false); wallowT = rubT = eatT = 0;
            this.playSound(SoundEvents.HOGLIN_ANGRY, 2.0F, 0.4F);
            ev(EV_SQUEAL); squealT = 10;
        }
        if (rageT > 0 && --rageT == 0) {
            flag(F_RAGE, false); rageDone = true;
            var s = this.getAttribute(Attributes.MOVEMENT_SPEED); if (s != null) s.removeModifier(RAGE_SPEED);
            var k = this.getAttribute(Attributes.KNOCKBACK_RESISTANCE); if (k != null) k.removeModifier(RAGE_KB);
            pantT = 80; flag(F_PANT, true); cancelStrike(); if (chargeT >= 0) endCharge(sl, true);
        }
        if (pantT > 0) {
            this.getNavigation().stop();
            if (pantT % 20 == 0) this.playSound(SoundEvents.PIG_AMBIENT, 1.0F, 0.4F);
            if (--pantT == 0) flag(F_PANT, false);
        }
    }

    // ---------------------------------------------------------------- 흙 갑옷 · 뒹굴기 · 몸 털기
    private void tickMud(ServerLevel sl) {
        if (this.isInWater()) {
            if (mud() > 0) { mud(0); wetShake = true; }
            if (flag(F_WALLOW)) { flag(F_WALLOW, false); wallowT = 0; }
        } else if (wetShake && this.onGround() && !busy() && chargeT < 0) {                     // 물에서 나오면 개처럼 부르르
            wetShake = false; shakeT = InfectedPigAnimations.SHAKE_LENGTH_TICKS; ev(EV_SHAKE);
            sl.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 1.0, this.getZ(), 40, 0.7, 0.4, 0.7, 0.2);
        }
        if (this.isInWaterOrRain() && !this.isInWater() && mud() > 0 && ++rainT >= 200) { rainT = 0; dropMud(sl, 1); }   // 비에 씻겨 10초에 1겹
        if (flag(F_WALLOW)) {
            this.getNavigation().stop();
            if (wallowT % 10 == 0) {
                BlockState s = sl.getBlockState(this.blockPosition().below());
                if (!s.isAir()) sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, s), this.getX(), this.getY() + 0.3, this.getZ(), 10, 0.6, 0.2, 0.6, 0.05);
                this.playSound(SoundEvents.MUD_STEP, 0.8F, 0.7F);
            }
            if (--wallowT <= 0) {
                flag(F_WALLOW, false);
                if (mud() < PigConfig.MUD_MAX.get()) mud(mud() + 1);
                shakeT = 0;
            }
        }
    }
    private static boolean wallowable(BlockState s) {
        return s.is(Blocks.MUD) || s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.DIRT) || s.is(Blocks.COARSE_DIRT) || s.is(Blocks.PODZOL) || s.is(Blocks.ROOTED_DIRT) || s.is(Blocks.MUDDY_MANGROVE_ROOTS) || s.is(Blocks.FARMLAND);
    }
    private void dropMud(ServerLevel sl, int n) {
        int m = mud(); if (m <= 0) return;
        mud(m - n);
        sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MUD.defaultBlockState()), this.getX(), this.getY() + 0.9, this.getZ(), 16 * n, 0.6, 0.4, 0.6, 0.1);
        this.playSound(SoundEvents.MUD_BREAK, 1.0F, 0.8F);
    }

    // ---------------------------------------------------------------- 평상시: 파헤치기 · 공기 냄새 · 몸 비비기(영역) · 뒹굴기 · 매복
    private boolean inTerritory() { return terrCenter != null && this.level().getGameTime() < terrUntil && this.blockPosition().closerThan(terrCenter, PigConfig.TERRITORY_R.get()); }
    private void tickIdle(ServerLevel sl, LivingEntity t) {
        if (this.tickCount % 20 == 0) {                                                         // 영역 안 이동 +15%
            var s = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (s != null) {
                boolean in = inTerritory();
                if (in && !s.hasModifier(TERR_SPEED)) s.addTransientModifier(new AttributeModifier(TERR_SPEED, 0.15, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
                else if (!in && s.hasModifier(TERR_SPEED)) s.removeModifier(TERR_SPEED);
            }
        }
        if (flag(F_RUB)) {
            this.getNavigation().stop();
            if (rubT % 10 == 0) this.playSound(SoundEvents.WOOD_HIT, 0.6F, 0.6F);
            if (--rubT <= 0) {
                flag(F_RUB, false);
                terrCenter = this.blockPosition(); terrUntil = sl.getGameTime() + PigConfig.TERRITORY.get() * 20L;
                Vec3 side = local(0, 0.9, 0.9);
                sl.sendParticles(ParticleTypes.CRIMSON_SPORE, side.x, side.y, side.z, 20, 0.2, 0.4, 0.2, 0);   // 감염 수액 자국
            }
            if (t != null) { flag(F_RUB, false); rubT = 0; }
            return;
        }
        if (flag(F_AMBUSH)) {                                                                   // ⑧ 진흙탕 매복: 4칸 안에 오면 솟구쳐 들이받기
            this.getNavigation().stop();
            if (this.tickCount % 5 == 0) {
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(4), InfectedHumanEntity::isPrey)) {
                    if (e instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
                    flag(F_AMBUSH, false); this.setTarget(e); ambushBoost = true;
                    faceTo(e.position()); this.setYRot(this.yBodyRot);
                    this.setDeltaMovement(this.getDeltaMovement().add(0, 0.35, 0));
                    sl.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.6, this.getZ(), 40, 0.8, 0.3, 0.8, 0.2);
                    move = GORE; goreCd = PigConfig.GORE_CD.get(); strikeT = 0; strikeTarget = e; ev(EV_GORE);
                    this.playSound(SoundEvents.HOGLIN_ANGRY, 1.8F, 0.5F);
                    break;
                }
            }
            if (this.tickCount % 2400 == 0) flag(F_AMBUSH, false);
            return;
        }
        if (t != null || busy() || chargeT >= 0 || striking() || flag(F_RAGE)) { if (t != null && flag(F_WALLOW)) { flag(F_WALLOW, false); wallowT = 0; } return; }
        if (!this.onGround() && !this.isInWater()) return;
        BlockState below = sl.getBlockState(this.blockPosition().below());
        BlockState at = sl.getBlockState(this.blockPosition());
        // 매복: 진흙 · 물 웅덩이 (물이 얕고 바닥이 진흙/흙)
        if ((below.is(Blocks.MUD) || at.is(Blocks.WATER) && wallowable(sl.getBlockState(this.blockPosition().below()))) && this.random.nextInt(300) == 0) {
            flag(F_AMBUSH, true); this.getNavigation().stop(); return;
        }
        if (this.random.nextInt(500) == 0) { sniffT = InfectedPigAnimations.SNIFF_AIR_LENGTH_TICKS; ev(EV_SNIFF); this.playSound(SoundEvents.PIG_AMBIENT, 0.8F, 0.5F); return; }
        if (!rageDone && mud() < PigConfig.MUD_MAX.get() && wallowable(below) && !this.isInWater() && this.random.nextInt(400) == 0) {
            wallowT = PigConfig.WALLOW.get() * 20; flag(F_WALLOW, true); this.getNavigation().stop(); return;
        }
        if (!inTerritory() && this.random.nextInt(300) == 0 && nearRubbable(sl)) { rubT = 80; flag(F_RUB, true); this.getNavigation().stop(); }
    }
    private boolean nearRubbable(ServerLevel sl) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos p = this.blockPosition().relative(d, 1);
            for (BlockPos q : new BlockPos[]{p, p.relative(d), p.above()}) {
                BlockState s = sl.getBlockState(q);
                if (s.is(BlockTags.LOGS) || s.is(BlockTags.FENCES) || s.is(BlockTags.WALLS)) return true;
            }
        }
        return false;
    }

    // ---------------------------------------------------------------- ⑨ 꽥
    private void squeal(ServerLevel sl, LivingEntity t) {
        squealed = true; squealCd = PigConfig.SQUEAL_CD.get(); squealT = InfectedPigAnimations.SQUEAL_LENGTH_TICKS;
        ev(EV_SQUEAL); this.getNavigation().stop();
        this.playSound(SoundEvents.PIG_DEATH, 2.5F, 0.4F); this.playSound(SoundEvents.HOGLIN_ANGRY, 2.0F, 0.5F);
        double R = PigConfig.SQUEAL_R.get();
        for (Mob m : sl.getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(R), m -> m != this && m.isAlive()
                && (m instanceof InfectedPigEntity || m instanceof InfectedChickenEntity || m.getType() == ModEntities.INFECTED_SHEEP.get() || m.getType() == ModEntities.INFECTED_COW.get() || m.getType() == ModEntities.INFECTED_HOG.get()))) {
            if (m.getTarget() == null) m.setTarget(t);
            m.getNavigation().moveTo(this, 1.2);
        }
    }

    // ---------------------------------------------------------------- 맞음 · 약점 · 흙 갑옷
    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (this.level().isClientSide) return super.hurt(src, amount);
        Vec3 at = src.getSourcePosition();
        if (at != null) {
            Vec3 to = at.subtract(this.position().add(0, 0.9, 0));
            Vec3 left = this.position().subtract(local(0, 0, 1));
            double h = to.horizontalDistance();
            if (to.y > 0.8 && to.y > h * 0.9) amount *= (float) (double) PigConfig.WEAK.get();                          // 위에서 = 등 틈 생살
            else if (h > 1e-3 && to.multiply(1, 0, 1).normalize().dot(left) > 0.7) amount *= (float) (double) PigConfig.WEAK.get();   // 찢긴 왼쪽 옆구리
        }
        int m = mud();
        if (m > 0 && !src.is(net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR)) amount *= (float) (1.0 - PigConfig.MUD_RED.get() * m);
        boolean ok = super.hurt(src, amount);
        if (ok && this.isAlive() && this.level() instanceof ServerLevel sl) {
            if (m > 0) dropMud(sl, 1);                                                          // 맞을 때마다 1겹 떨어짐
            if (flag(F_AMBUSH)) flag(F_AMBUSH, false);
            if (flag(F_WALLOW) || flag(F_EAT) || flag(F_RUB)) { flag(F_WALLOW, false); flag(F_EAT, false); flag(F_RUB, false); wallowT = eatT = rubT = 0; }
            listenT = 0; sniffT = 0;
            this.playSound(SoundEvents.PIG_HURT, 1.4F, 0.5F);
        }
        return ok;
    }

    // ---------------------------------------------------------------- 먹기 (시체 · 떨어진 음식) — 먹는 5초는 무방비
    static class FoodGoal extends Goal {
        private final InfectedPigEntity pig;
        private int scan;
        FoodGoal(InfectedPigEntity pig) { this.pig = pig; this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() {
            if (pig.getTarget() != null || pig.busy() || pig.flag(F_RAGE) || pig.chargeT >= 0) return false;
            if (--scan > 0) return false;
            scan = 40;
            pig.food = null;
            ServerLevel sl = (ServerLevel) pig.level();
            double bd = 64;
            for (CorpseEntity c : sl.getEntitiesOfClass(CorpseEntity.class, pig.getBoundingBox().inflate(8), c -> !c.isBones() && c.eatableBy(pig, 0))) {
                double d = c.distanceToSqr(pig); if (d < bd) { bd = d; pig.food = c; }
            }
            for (ItemEntity it : sl.getEntitiesOfClass(ItemEntity.class, pig.getBoundingBox().inflate(8), it -> it.getItem().has(DataComponents.FOOD))) {
                double d = it.distanceToSqr(pig); if (d < bd) { bd = d; pig.food = it; }
            }
            return pig.food != null;
        }
        @Override public boolean canContinueToUse() { return pig.food != null && pig.food.isAlive() && pig.getTarget() == null && !pig.flag(F_RAGE); }
        @Override public void tick() {
            Entity f = pig.food;
            if (f == null) return;
            pig.getLookControl().setLookAt(f, 30, 30);
            if (pig.flag(F_EAT)) {
                pig.getNavigation().stop();
                if (f instanceof CorpseEntity c) { c.claim(pig); c.markBitten(); }
                if (pig.eatT % 15 == 0) pig.playSound(SoundEvents.GENERIC_EAT, 1.0F, 0.6F);
                if (pig.eatT % 10 == 0 && pig.level() instanceof ServerLevel sl) sl.sendParticles(ParticleTypes.DAMAGE_INDICATOR, f.getX(), f.getY() + 0.3, f.getZ(), 2, 0.2, 0.1, 0.2, 0);
                if (--pig.eatT <= 0) finish(f);
                return;
            }
            if (pig.distanceToSqr(f) > 2.2 * 2.2) { if (pig.getNavigation().isDone()) pig.getNavigation().moveTo(f, 0.9); return; }
            pig.eatT = 100; pig.flag(F_EAT, true);
        }
        private void finish(Entity f) {
            pig.flag(F_EAT, false);
            pig.heal((float) (double) PigConfig.EAT_HEAL.get());
            if (pig.level() instanceof ServerLevel sl) {
                if (f instanceof CorpseEntity c) { c.toBones(); c.release(); PigSoil.mark(sl, c.blockPosition()); }   // 먹힌 시체는 재탄생하지 않음 — 그 자리 감염 흙
                else if (f instanceof ItemEntity it) { it.getItem().shrink(1); if (it.getItem().isEmpty()) it.discard(); }
            }
            pig.food = null;
        }
        @Override public void stop() { if (pig.flag(F_EAT)) { pig.flag(F_EAT, false); if (pig.food instanceof CorpseEntity c) c.release(); } pig.eatT = 0; pig.food = null; }
    }

    // ================================================================ 저장 · 소리 · 스폰
    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putInt("Mud", mud()); t.putBoolean("RageDone", rageDone); t.putBoolean("Squealed", squealed);
        if (terrCenter != null) { t.putLong("Terr", terrCenter.asLong()); t.putLong("TerrUntil", terrUntil); }
    }
    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        mud(t.getInt("Mud")); rageDone = t.getBoolean("RageDone"); squealed = t.getBoolean("Squealed");
        if (t.contains("Terr")) { terrCenter = BlockPos.of(t.getLong("Terr")); terrUntil = t.getLong("TerrUntil"); }
    }
    @Override protected SoundEvent getAmbientSound() { return flag(F_AMBUSH) ? null : (this.random.nextBoolean() ? SoundEvents.HOGLIN_AMBIENT : SoundEvents.PIG_AMBIENT); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.HOGLIN_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.HOGLIN_DEATH; }
    @Override public float getVoicePitch() { return 0.6F + this.random.nextFloat() * 0.1F; }
    @Override protected void playStepSound(BlockPos p, BlockState s) { this.playSound(SoundEvents.HOGLIN_STEP, 0.5F, 0.8F); }

    /** 들판 · 농장 · 진흙탕 (잠식 2단계부터) */
    public static boolean spawnRule(EntityType<InfectedPigEntity> type, ServerLevelAccessor l, MobSpawnType r, BlockPos p, RandomSource rnd) {
        if (r == MobSpawnType.SPAWNER || r == MobSpawnType.SPAWN_EGG || r == MobSpawnType.COMMAND || r == MobSpawnType.CONVERSION) return true;
        if (l.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) return false;
        BlockState b = l.getBlockState(p.below());
        return (b.is(Blocks.GRASS_BLOCK) || b.is(Blocks.DIRT) || b.is(Blocks.MUD) || b.is(Blocks.COARSE_DIRT) || b.is(Blocks.PODZOL)) && l.canSeeSky(p);
    }
}
