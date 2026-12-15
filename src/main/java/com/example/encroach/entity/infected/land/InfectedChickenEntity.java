package com.example.encroach.entity.infected.land;

import com.example.encroach.CockatriceConfig;
import com.example.encroach.entity.infected.ai.InvestigateNoiseGoal;
import com.example.encroach.body.Body;
import com.example.encroach.body.BodyPart;
import com.example.encroach.body.BodyState;
import com.example.encroach.client.animation.InfectedChickenAnimations;
import com.example.encroach.client.model.InfectedChickenModel;
import com.example.encroach.effect.MyceliumEffect;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.entity.infected.InfectedHumanEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;

/**
 * 코카트리스 (infected_chicken) — 알을 품느라 배가 터진 닭. 하급 떼 · 알 퍼뜨리기.
 *  떼(3마리 이상)일 때만 덤빔, 혼자면 경보 울음 → 도망. 쪼기 8틱 · 날갯짓 덮치기 14틱 · 발톱 차기 10틱 · 꼬리 휘감기 12틱(뒤쪽).
 *  2분마다 알 1개를 낳아 둥지에 묻음(최대 6) → 30초 뒤 알구더기, 알 옆 일반 닭은 30초 뒤 코카트리스가 됨.
 *  둥지 · 알이 공격받으면 8칸 안 전부 광란. 혼자 남고 체력 30% 아래면 한 번 죽은 척. 배 주머니(낮은 곳) ×1.5. 수치: config/encroach-cockatrice.toml
 */
public class InfectedChickenEntity extends LandInfected implements InfectedChickenModel.Animated {
    private static final EntityDataAccessor<Float> SAC = SynchedEntityData.defineId(InfectedChickenEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Byte> FLAGS = SynchedEntityData.defineId(InfectedChickenEntity.class, EntityDataSerializers.BYTE);
    private static final int F_DEAD = 1, F_ROOST = 2, F_BATH = 4, F_FLEE = 8;
    private static final byte EV_PECK = 81, EV_POUNCE = 82, EV_KICK = 83, EV_TAIL = 84, EV_ALARM = 85, EV_STARTLE = 86, EV_LAY = 87, EV_BURY = 88, EV_SCRATCH = 89;
    static final int PECK = 0, POUNCE = 1, KICK = 2, TAIL = 3;

    public final AnimationState idle = new AnimationState(), scratch = new AnimationState(), peck = new AnimationState(), pounce = new AnimationState(),
            kick = new AnimationState(), tail = new AnimationState(), alarm = new AnimationState(), startle = new AnimationState(), bath = new AnimationState(),
            lay = new AnimationState(), bury = new AnimationState(), playDead = new AnimationState(), roost = new AnimationState(), death = new AnimationState();
    private final int[] endAt = new int[9];                                                // 한 번 재생하는 동작의 끝 틱 (클라이언트)

    private int move, peckCd, pounceCd, kickCd, tailCd, alarmCd, eggT, layT = -1, buryT = -1, bathT, deadT, flock = 1, fleeT, frenzyT, bleedT, scratchT;
    private boolean playedDead;
    private LivingEntity bleedVictim;
    private CockatriceEggEntity lastEgg;
    private BlockPos nest;

    public InfectedChickenEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 3;
        stats(CockatriceConfig.HEALTH.get(), CockatriceConfig.DAMAGE.get(), CockatriceConfig.SPEED.get());
        eggT = this.random.nextInt(Math.max(1, CockatriceConfig.EGG_INTERVAL.get() * 20));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 8).add(Attributes.MOVEMENT_SPEED, 0.28).add(Attributes.ATTACK_DAMAGE, 2)
                .add(Attributes.FOLLOW_RANGE, 14).add(Attributes.SAFE_FALL_DISTANCE, 8);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(SAC, 1.0F); b.define(FLAGS, (byte) 0); }
    private boolean flag(int bit) { return (this.entityData.get(FLAGS) & bit) != 0; }
    private void flag(int bit, boolean on) { byte f = this.entityData.get(FLAGS); byte n = (byte) (on ? f | bit : f & ~bit); if (n != f) this.entityData.set(FLAGS, n); }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new FleeGoal(this));
        this.goalSelector.addGoal(2, new StrikeGoal(this, 1.2));
        this.goalSelector.addGoal(4, new NestGoal(this));
        this.goalSelector.addGoal(5, new InvestigateNoiseGoal(this));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false, InfectedHumanEntity::isPrey));
    }
    @Override protected int deathTicks() { return 20; }
    @Override public boolean isImmobile() { return super.isImmobile() || flag(F_DEAD) || layT >= 0 || buryT >= 0; }
    @Override public boolean causeFallDamage(float d, float m, DamageSource s) { return false; }
    @Override protected void checkFallDamage(double y, boolean g, net.minecraft.world.level.block.state.BlockState s, BlockPos p) {}
    @Override public boolean shouldShowName() { return !flag(F_DEAD) && super.shouldShowName(); }

    // ================================================================ Animated
    @Override public AnimationState idleState() { return idle; }
    @Override public AnimationState scratchPeckState() { return scratch; }
    @Override public AnimationState peckState() { return peck; }
    @Override public AnimationState pounceState() { return pounce; }
    @Override public AnimationState kickState() { return kick; }
    @Override public AnimationState tailWrapState() { return tail; }
    @Override public AnimationState alarmState() { return alarm; }
    @Override public AnimationState startleState() { return startle; }
    @Override public AnimationState dustBathState() { return bath; }
    @Override public AnimationState layEggState() { return lay; }
    @Override public AnimationState buryEggState() { return bury; }
    @Override public AnimationState playDeadState() { return playDead; }
    @Override public AnimationState roostState() { return roost; }
    @Override public AnimationState deathState() { return death; }
    @Override public boolean isRunning() { return this.isAggressive() || flag(F_FLEE); }
    @Override public float sacFill() { return this.entityData.get(SAC); }
    @Override public int eggsShown() { return sacFill() >= 0.97F ? 3 : 2; }

    @Override
    public void handleEntityEvent(byte id) {
        switch (id) {
            case EV_PECK -> once(peck, 0, InfectedChickenAnimations.PECK_LENGTH_TICKS);
            case EV_POUNCE -> once(pounce, 1, InfectedChickenAnimations.POUNCE_LENGTH_TICKS);
            case EV_KICK -> once(kick, 2, InfectedChickenAnimations.SPUR_KICK_LENGTH_TICKS);
            case EV_TAIL -> once(tail, 3, InfectedChickenAnimations.TAIL_WRAP_LENGTH_TICKS);
            case EV_ALARM -> once(alarm, 4, InfectedChickenAnimations.ALARM_LENGTH_TICKS);
            case EV_STARTLE -> once(startle, 5, InfectedChickenAnimations.STARTLE_LENGTH_TICKS);
            case EV_LAY -> once(lay, 6, InfectedChickenAnimations.LAY_EGG_LENGTH_TICKS);
            case EV_BURY -> once(bury, 7, InfectedChickenAnimations.BURY_EGG_LENGTH_TICKS);
            case EV_SCRATCH -> once(scratch, 8, InfectedChickenAnimations.SCRATCH_PECK_LENGTH_TICKS);
            default -> super.handleEntityEvent(id);
        }
    }
    private void once(AnimationState s, int i, int len) { s.start(this.tickCount); endAt[i] = this.tickCount + len; }
    private void clientAnim() {
        if (!this.isAlive()) { death.startIfStopped(this.tickCount); return; }
        AnimationState[] one = {peck, pounce, kick, tail, alarm, startle, lay, bury, scratch};
        for (int i = 0; i < one.length; i++) if (this.tickCount >= endAt[i]) one[i].stop();
        if (flag(F_DEAD)) playDead.startIfStopped(this.tickCount); else playDead.stop();
        if (flag(F_ROOST)) roost.startIfStopped(this.tickCount); else roost.stop();
        if (flag(F_BATH)) bath.startIfStopped(this.tickCount); else bath.stop();
        boolean still = this.getDeltaMovement().horizontalDistanceSqr() < 1.0E-4 && !this.isAggressive() && !flag(F_ROOST) && !flag(F_BATH);
        if (still) idle.startIfStopped(this.tickCount); else idle.stop();
        if (flag(F_BATH) && this.random.nextInt(3) == 0)
            this.level().addParticle(ParticleTypes.WHITE_ASH, this.getX() + (this.random.nextDouble() - 0.5) * 0.6, this.getY() + 0.2, this.getZ() + (this.random.nextDouble() - 0.5) * 0.6, 0, 0.05, 0);
    }
    private void ev(byte id) { this.level().broadcastEntityEvent(this, id); }

    // ================================================================ 기술 고르기
    private boolean frenzy() { return frenzyT > 0; }
    @Override protected double strikeStart() { return pounceCd <= 0 ? CockatriceConfig.POUNCE_RANGE.get() : CockatriceConfig.PECK_RANGE.get() + 0.3; }
    @Override protected int strikeWindup() { return switch (move) { case POUNCE -> InfectedChickenAnimations.POUNCE_HIT_TICK; case KICK -> InfectedChickenAnimations.KICK_HIT_TICK; case TAIL -> InfectedChickenAnimations.TAIL_HIT_TICK; default -> InfectedChickenAnimations.PECK_HIT_TICK; }; }
    @Override protected int strikeRecover() { return switch (move) { case POUNCE -> 2; case KICK -> 4; case TAIL -> 6; default -> 2; }; }
    @Override protected int strikeCooldown() { return frenzy() ? 4 : 8; }
    @Override
    protected void beginStrike(LivingEntity t) {
        double d = this.distanceTo(t);
        Vec3 to = t.position().subtract(this.position()).multiply(1, 0, 1);
        boolean behind = to.lengthSqr() > 1e-4 && to.normalize().dot(forward()) < -0.3;
        if (behind && tailCd <= 0 && d <= CockatriceConfig.TAIL_RANGE.get() + 0.3) { move = TAIL; tailCd = CockatriceConfig.TAIL_CD.get(); ev(EV_TAIL); }
        else if (d <= CockatriceConfig.KICK_RANGE.get() + 0.3 && kickCd <= 0 && this.random.nextInt(3) == 0) { move = KICK; kickCd = CockatriceConfig.KICK_CD.get(); ev(EV_KICK); }
        else if (d > 1.5 && pounceCd <= 0) { move = POUNCE; pounceCd = CockatriceConfig.POUNCE_CD.get(); ev(EV_POUNCE); this.playSound(SoundEvents.CHICKEN_HURT, 0.8F, 0.5F); }
        else if (peckCd <= 0 && d <= CockatriceConfig.PECK_RANGE.get() + 0.3) { move = PECK; peckCd = frenzy() ? 10 : CockatriceConfig.PECK_CD.get(); ev(EV_PECK); }
        else cancelStrike();
    }
    @Override
    protected void strikeTick(LivingEntity t, int tick) {
        if (move == POUNCE && tick == 8 && this.onGround()) {                                // 8틱에 뛰어오름 (1.5칸)
            Vec3 f = t != null ? t.position().subtract(this.position()).multiply(1, 0, 1) : forward();
            f = f.lengthSqr() < 1e-4 ? forward() : f.normalize();
            this.setDeltaMovement(f.x * 0.42, 0.36, f.z * 0.42);
            this.hasImpulse = true;
            this.playSound(SoundEvents.CHICKEN_STEP, 1.0F, 0.6F);
        }
    }
    @Override
    protected void strikeImpact(LivingEntity t) {
        if (!(this.level() instanceof ServerLevel sl)) return;
        switch (move) {
            case PECK -> {                                                                     // 부리 끝 (오른 0.26 · 높이 0.25 · 앞 0.52) 반경 0.5
                for (LivingEntity e : victims(local(0.52, 0.25, 0.26), 0.5)) if (e.hurt(this.damageSources().mobAttack(this), (float) (double) CockatriceConfig.DAMAGE.get())) {
                    double ch = CockatriceConfig.PECK_INFECT.get() * (rooted(e) ? 3 : 1);   // 꼬리에 감긴 대상은 ×3
                    if (this.random.nextDouble() < ch) MyceliumEffect.stack(e);
                    blood(e.position().add(0, 0.2, 0), 4, 0.15);
                }
                this.playSound(SoundEvents.CHICKEN_STEP, 0.8F, 1.6F);
            }
            case POUNCE -> {                                                                   // 몸 앞 (앞 0.74 · 높이 0.97) 반경 0.6
                for (LivingEntity e : victims(local(0.74, 0.97, -0.1), 0.6)) if (e.hurt(this.damageSources().mobAttack(this), (float) (double) CockatriceConfig.DAMAGE.get())) {
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 1));
                    if (this.random.nextDouble() < CockatriceConfig.PECK_INFECT.get()) MyceliumEffect.stack(e);
                }
            }
            case KICK -> {                                                                     // 발 끝 (앞 0.29 · 높이 0.21) 반경 0.5
                for (LivingEntity e : victims(local(0.29, 0.21, 0.05), 0.5)) if (e.hurt(this.damageSources().mobAttack(this), (float) (double) CockatriceConfig.KICK_DMG.get())) {
                    bleed(e);
                    blood(e.position().add(0, 0.2, 0), 8, 0.2);
                }
                this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.4F, 1.8F);
            }
            case TAIL -> {                                                                     // 꼬리 끝 (뒤 0.68 · 높이 0.19) 반경 0.6 — 발목을 감아 묶음
                for (LivingEntity e : victims(local(-0.68, 0.19, 0.19), 0.6)) {
                    int r = CockatriceConfig.TAIL_ROOT.get();
                    if (r > 0) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, r, 6));
                    e.hurt(this.damageSources().mobAttack(this), 0.5F);
                }
                this.playSound(SoundEvents.SLIME_SQUISH_SMALL, 0.8F, 0.8F);
            }
        }
    }
    private static boolean rooted(LivingEntity e) { var s = e.getEffect(MobEffects.MOVEMENT_SLOWDOWN); return s != null && s.getAmplifier() >= 5; }
    private List<LivingEntity> victims(Vec3 c, double r) {
        return this.level().getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r + 1),
                e -> e != this && e.isAlive() && !InfectedHumanEntity.isInfected(e) && e.getBoundingBox().distanceToSqr(c) <= r * r);
    }
    /** 발톱 차기 출혈: 부위 체계가 있으면 다리에 가벼운 출혈, 아니면 짧은 지속 피해 */
    private void bleed(LivingEntity e) {
        if (Body.tracked(e)) {
            BodyState s = Body.state(e);
            if (s != null) { s.lightBleed |= (this.random.nextBoolean() ? BodyPart.LEFT_LEG : BodyPart.RIGHT_LEG).bit(); s.dirty = true; }
            return;
        }
        bleedVictim = e; bleedT = CockatriceConfig.KICK_BLEED.get();
    }

    // ================================================================ 틱
    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) { clientAnim(); return; }
        if (!(this.level() instanceof ServerLevel sl) || !this.isAlive()) return;
        if (peckCd > 0) peckCd--;
        if (pounceCd > 0) pounceCd--;
        if (kickCd > 0) kickCd--;
        if (tailCd > 0) tailCd--;
        if (alarmCd > 0) alarmCd--;
        if (frenzyT > 0) frenzyT--;
        if (fleeT > 0 && --fleeT == 0) flag(F_FLEE, false);
        if (bleedT > 0 && bleedVictim != null) {
            if (--bleedT % 20 == 0 && bleedVictim.isAlive()) bleedVictim.hurt(Body.bleeding(sl), 0.5F);
            if (bleedT <= 0) bleedVictim = null;
        }
        if (this.tickCount % 20 == 0) {
            flock = sl.getEntitiesOfClass(InfectedChickenEntity.class, this.getBoundingBox().inflate(8), Entity::isAlive).size();
            var fr = this.getAttribute(Attributes.FOLLOW_RANGE);
            if (fr != null) fr.setBaseValue(sl.isNight() ? Math.min(6, CockatriceConfig.SIGHT.get()) : CockatriceConfig.SIGHT.get());
        }
        // 배 주머니: 알을 낳은 뒤 EGG_INTERVAL 동안 0.6 → 1.0
        int interval = Math.max(20, CockatriceConfig.EGG_INTERVAL.get() * 20);
        if (eggT < interval) eggT++;
        float sac = 0.6F + 0.4F * Math.min(1F, eggT / (float) interval);
        if (Math.abs(sac - this.entityData.get(SAC)) > 0.02F) this.entityData.set(SAC, sac);
        LivingEntity t = this.getTarget();
        tickPlayDead(sl, t);
        tickLay(sl);
        tickIdle(sl, t);
    }

    // ---------------------------------------------------------------- 알 낳기 · 숨기기
    boolean readyToLay() { return eggT >= Math.max(20, CockatriceConfig.EGG_INTERVAL.get() * 20) && this.getTarget() == null && !flag(F_DEAD) && layT < 0 && buryT < 0; }
    BlockPos nest() { if (nest == null) nest = this.blockPosition(); return nest; }
    int nestEggs() { return this.level().getEntitiesOfClass(CockatriceEggEntity.class, new AABB(nest()).inflate(5)).size(); }
    void startLay() {
        if (!this.onGround()) return;
        layT = 0; flag(F_ROOST, false); flag(F_BATH, false);
        this.getNavigation().stop();
        ev(EV_LAY);
        this.playSound(SoundEvents.CHICKEN_EGG, 1.0F, 0.6F);
    }
    private void tickLay(ServerLevel sl) {
        if (layT >= 0) {
            layT++;
            this.getNavigation().stop();
            if (layT == InfectedChickenAnimations.EGG_SPAWN_TICK) {
                lastEgg = CockatriceEggEntity.lay(sl, local(-0.35, 0.1, 0), this);
                eggT = 0;
                blood(this.position().add(0, 0.2, 0), 6, 0.15);
            }
            if (layT >= InfectedChickenAnimations.LAY_EGG_LENGTH_TICKS) { layT = -1; buryT = 0; ev(EV_BURY); }
            return;
        }
        if (buryT >= 0) {
            buryT++;
            this.getNavigation().stop();
            if (buryT % 6 == 0) sl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, sl.getBlockState(this.blockPosition().below())),
                    this.getX(), this.getY() + 0.1, this.getZ(), 6, 0.2, 0.05, 0.2, 0.05);
            if (buryT >= InfectedChickenAnimations.BURY_EGG_LENGTH_TICKS) {
                buryT = -1;
                if (lastEgg != null && lastEgg.isAlive()) lastEgg.setBuried(true);
                lastEgg = null;
            }
        }
    }

    // ---------------------------------------------------------------- 평상시 · 밤
    private void tickIdle(ServerLevel sl, LivingEntity t) {
        if (t != null || flag(F_DEAD)) { flag(F_ROOST, false); flag(F_BATH, false); bathT = 0; return; }
        boolean night = sl.isNight() && sl.canSeeSky(this.blockPosition()) || sl.getMaxLocalRawBrightness(this.blockPosition()) < 4;
        flag(F_ROOST, night && layT < 0 && buryT < 0 && (flag(F_ROOST) || this.getNavigation().isDone()));   // 한 번 웅크리면 아침 · 대상이 생길 때까지
        if (flag(F_ROOST)) { this.getNavigation().stop(); return; }
        if (bathT > 0) {
            this.getNavigation().stop();
            if (--bathT == 0) flag(F_BATH, false);
            return;
        }
        if (layT >= 0 || buryT >= 0 || !this.getNavigation().isDone()) return;
        if (++scratchT > 60 && this.random.nextInt(120) == 0) { scratchT = 0; ev(EV_SCRATCH); }
        else if (this.random.nextInt(1500) == 0 && sl.getBlockState(this.blockPosition().below()).is(BlockTags.SAND) || this.random.nextInt(3000) == 0 && sl.getBlockState(this.blockPosition().below()).is(BlockTags.DIRT)) {
            bathT = InfectedChickenAnimations.DUST_BATH_LENGTH_TICKS * 2; flag(F_BATH, true);
        }
    }

    // ---------------------------------------------------------------- ⑨ 죽은 척
    private void tickPlayDead(ServerLevel sl, LivingEntity t) {
        if (!flag(F_DEAD)) return;
        deadT++;
        this.getNavigation().stop();
        this.setDeltaMovement(this.getDeltaMovement().multiply(0, 1, 0));
        LivingEntity near = t != null && t.distanceToSqr(this) < 4 ? t : null;
        if (near == null) for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(2), InfectedHumanEntity::isPrey)) { near = e; break; }
        if (near != null || deadT >= 200) {                                                  // 벌떡 → 다가온 쪽에 알 쏟음 → 꼬리 휘감기 → 도망
            flag(F_DEAD, false); deadT = 0;
            ev(EV_STARTLE);
            this.playSound(SoundEvents.CHICKEN_HURT, 1.2F, 0.5F);
            if (near != null) {
                Vec3 to = near.position().subtract(this.position()).multiply(1, 0, 1);
                Vec3 at = this.position().add(to.lengthSqr() < 1e-4 ? Vec3.ZERO : to.normalize().scale(0.5)).add(0, 0.1, 0);
                CockatriceEggEntity.lay(sl, at, this);
                for (LivingEntity e : victims(local(-0.68, 0.19, 0.19), 1.0)) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, CockatriceConfig.TAIL_ROOT.get(), 6));
                if (to.lengthSqr() > 1e-4) ev(EV_TAIL);
            }
            fleeT = 100; flag(F_FLEE, true);
        }
    }
    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (this.level().isClientSide) return super.hurt(src, amount);
        if (src.getDirectEntity() instanceof Projectile p && p.getY() < this.getY() + 0.38) amount *= (float) (double) CockatriceConfig.SAC_MULT.get();   // 배 주머니
        if (flag(F_DEAD)) amount *= 0.5F;
        boolean ok = super.hurt(src, amount);
        if (ok && this.isAlive()) {
            flag(F_ROOST, false); flag(F_BATH, false); bathT = 0;
            if (layT >= 0 || buryT >= 0) { layT = -1; buryT = -1; }
            if (!playedDead && !flag(F_DEAD) && flock <= 1 && this.getHealth() <= this.getMaxHealth() * CockatriceConfig.PLAY_DEAD.get()) {
                playedDead = true; flag(F_DEAD, true); deadT = 0; cancelStrike();
                this.playSound(SoundEvents.CHICKEN_DEATH, 1.0F, 0.7F);
            } else if (this.getTarget() == null && this.random.nextInt(2) == 0) {
                ev(EV_STARTLE);
                Vec3 away = src.getSourcePosition() != null ? this.position().subtract(src.getSourcePosition()).multiply(1, 0, 1) : forward().scale(-1);
                if (away.lengthSqr() > 1e-4) { away = away.normalize(); this.setDeltaMovement(away.x * 0.35, 0.3, away.z * 0.35); this.hasImpulse = true; }
            }
        }
        return ok;
    }

    // ---------------------------------------------------------------- ⑦ 경보 울음 · ⑧ 광란
    boolean alarm(LivingEntity t) {
        if (alarmCd > 0) return false;
        alarmCd = CockatriceConfig.ALARM_CD.get();
        ev(EV_ALARM);
        this.playSound(SoundEvents.CHICKEN_HURT, 1.6F, 0.4F);
        double R = CockatriceConfig.ALARM_R.get();
        for (Mob m : this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(R), m -> m != this && m.isAlive()
                && (m instanceof InfectedChickenEntity || m.getType() == ModEntities.INFECTED_SHEEP.get() || m.getType() == ModEntities.INFECTED_COW.get() || m.getType() == ModEntities.INFECTED_PIG.get() || m.getType() == ModEntities.INFECTED_HOG.get()))) {
            if (m.getTarget() == null && t != null) m.setTarget(t);
            m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 0));
        }
        return true;
    }
    /** 둥지(알)가 공격받음: 8칸 안 코카트리스 전부 광란 */
    public static void nestAttacked(ServerLevel sl, Vec3 at, LivingEntity by) {
        int t = CockatriceConfig.FRENZY.get() * 20;
        if (t <= 0) return;
        for (InfectedChickenEntity c : sl.getEntitiesOfClass(InfectedChickenEntity.class, new AABB(at, at).inflate(8), Entity::isAlive)) {
            if (c.frenzyT > 0) continue;
            c.frenzyT = t; c.flag(F_DEAD, false); c.flag(F_FLEE, false); c.fleeT = 0;
            c.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, t, 1));
            if (by != null && by.isAlive() && !InfectedHumanEntity.isInfected(by) && !(by instanceof Player p && (p.isCreative() || p.isSpectator()))) c.setTarget(by);
            c.ev(EV_ALARM);
        }
    }

    // ================================================================ 목표
    /** 혼자(떼 3마리 미만)면 경보 울음 → 도망 (광란 중엔 안 함) */
    static class FleeGoal extends Goal {
        private final InfectedChickenEntity c;
        private int repath;
        FleeGoal(InfectedChickenEntity c) { this.c = c; this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() {
            if (c.flag(F_DEAD)) return true;
            if (c.fleeT > 0) return true;
            LivingEntity t = c.getTarget();
            return t != null && t.isAlive() && !c.frenzy() && c.flock < CockatriceConfig.FLOCK_MIN.get() && !c.striking();
        }
        @Override public boolean canContinueToUse() { return canUse(); }
        @Override public void start() { repath = 0; LivingEntity t = c.getTarget(); if (t != null && !c.flag(F_DEAD)) c.alarm(t); }
        @Override public void tick() {
            if (c.flag(F_DEAD)) { c.getNavigation().stop(); return; }
            c.flag(F_FLEE, true);
            if (--repath > 0) return;
            repath = 10;
            LivingEntity t = c.getTarget();
            Vec3 from = t != null ? t.position() : c.position().subtract(c.forward());
            Vec3 p = DefaultRandomPos.getPosAway(c, 12, 5, from);
            if (p != null) c.getNavigation().moveTo(p.x, p.y, p.z, 1.45);
        }
        @Override public void stop() { if (c.fleeT <= 0) c.flag(F_FLEE, false); }
    }
    /** 알을 낳을 때가 되면 둥지로 돌아가 낳고 묻음 (둥지 가득 차면 새 자리) */
    static class NestGoal extends Goal {
        private final InfectedChickenEntity c;
        NestGoal(InfectedChickenEntity c) { this.c = c; this.setFlags(EnumSet.of(Flag.MOVE)); }
        @Override public boolean canUse() { return c.readyToLay() && c.onGround(); }
        @Override public boolean canContinueToUse() { return c.readyToLay(); }
        @Override public void start() { if (c.nestEggs() >= CockatriceConfig.NEST_MAX.get()) c.nest = c.blockPosition(); }
        @Override public void tick() {
            BlockPos n = c.nest();
            if (c.distanceToSqr(Vec3.atBottomCenterOf(n)) > 4) { if (c.getNavigation().isDone()) c.getNavigation().moveTo(n.getX() + 0.5, n.getY(), n.getZ() + 0.5, 0.9); }
            else c.startLay();
        }
    }

    // ================================================================ 저장 · 소리 · 스폰
    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putInt("EggT", eggT);
        t.putBoolean("PlayedDead", playedDead);
        if (nest != null) t.put("Nest", NbtUtils.writeBlockPos(nest));
    }
    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        eggT = t.getInt("EggT");
        playedDead = t.getBoolean("PlayedDead");
        NbtUtils.readBlockPos(t, "Nest").ifPresent(p -> nest = p);
    }
    @Override protected SoundEvent getAmbientSound() { return flag(F_DEAD) ? null : SoundEvents.CHICKEN_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.CHICKEN_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.CHICKEN_DEATH; }
    @Override public float getVoicePitch() { return 0.55F + this.random.nextFloat() * 0.15F; }
    @Override protected void playStepSound(BlockPos p, net.minecraft.world.level.block.state.BlockState s) { this.playSound(SoundEvents.CHICKEN_STEP, 0.15F, 0.8F); }
    @Override
    protected void tickDeath() {
        if (this.deathTime == 12 && this.level() instanceof ServerLevel sl) {                 // 배 주머니가 터지며 깨진 알이 굴러 나옴
            sl.sendParticles(new net.minecraft.core.particles.ItemParticleOption(ParticleTypes.ITEM, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.EGG)),
                    this.getX(), this.getY() + 0.2, this.getZ(), 10, 0.15, 0.1, 0.15, 0.08);
            blood(this.position().add(0, 0.15, 0), 10, 0.2);
        }
        super.tickDeath();
    }

    /** 마을 · 농장 · 평원 (잠식 1단계부터, 3~5마리 떼) */
    public static boolean spawnRule(EntityType<InfectedChickenEntity> type, ServerLevelAccessor l, MobSpawnType r, BlockPos p, RandomSource rnd) {
        if (r == MobSpawnType.SPAWNER || r == MobSpawnType.SPAWN_EGG || r == MobSpawnType.COMMAND || r == MobSpawnType.CONVERSION) return true;
        return l.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL && l.getBlockState(p.below()).isFaceSturdy(l, p.below(), net.minecraft.core.Direction.UP)
                && Mth.abs(p.getY() - l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.getX(), p.getZ())) <= 1;
    }
}
