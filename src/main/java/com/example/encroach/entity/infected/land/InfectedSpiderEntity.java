package com.example.encroach.entity.infected.land;

import com.example.encroach.SpiderConfig;
import com.example.encroach.client.animation.InfectedSpiderAnimations;
import com.example.encroach.client.model.InfectedSpiderModel;
import com.example.encroach.effect.MyceliumEffect;
import com.example.encroach.entity.infected.CorpseEntity;
import com.example.encroach.entity.infected.InfectedHumanEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * 조로구모 (infected_spider) — 안에서부터 터진 거미. 덫술사: 둥지(처음 자리)에 거미줄 덫을 치고 진동으로 사냥감을 알아챔,
 * 시체를 고치로 감싸 감염체로 깨움, 벽 · 천장을 타고 머리 위로 돌아 들어옴.
 *  공격(판정 = 애니메이션에서 잰 자리): ① 4갈래 입 물기 12틱 · ② 앞다리 찍기 10틱 · ③ 거미줄 쏘기 14틱 · ④ 끌어올리기 12틱 (벽 위에서 아래 대상).
 *  약점: 물기 예비 동작 중 정면(입 속 눈) ×2 · 위에서(등 틈) ×1.5. 체력 30% 아래면 둥지로 물러남. 수치: config/encroach-spider.toml
 */
public class InfectedSpiderEntity extends LandInfected implements InfectedSpiderModel.Animated {
    private static final EntityDataAccessor<Byte> FLAGS = SynchedEntityData.defineId(InfectedSpiderEntity.class, EntityDataSerializers.BYTE);
    // 엔티티 이벤트 (LandInfected 60 · 70~77 다음)
    private static final byte EV_BITE = 81, EV_STAB = 82, EV_WEB = 83, EV_HOIST = 84, EV_HOIST_END = 85, EV_COCOON = 86, EV_COCOON_END = 87;
    static final int BITE = 1, STAB = 2;

    public final AnimationState idle = new AnimationState(), bite = new AnimationState(), stab = new AnimationState(), web = new AnimationState(),
            hoist = new AnimationState(), cocoon = new AnimationState(), hurtA = new AnimationState(), death = new AnimationState();

    private int move, webT = -1, webCd, hoistT = -1, hoistCd, stabCd, biteCd, trapT, cocoonFeed;
    private LivingEntity hoistVictim;
    private Vec3 hoistAt;
    private BlockPos home;
    private final List<BlockPos> traps = new ArrayList<>();
    private CorpseEntity wrapping;

    public InfectedSpiderEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 10;
        stats(SpiderConfig.HEALTH.get(), SpiderConfig.BITE_DMG.get(), SpiderConfig.SPEED.get());
        var a = this.getAttribute(Attributes.ARMOR); if (a != null) a.setBaseValue(SpiderConfig.ARMOR.get());
        var k = this.getAttribute(Attributes.KNOCKBACK_RESISTANCE); if (k != null) k.setBaseValue(SpiderConfig.KNOCKBACK.get());
        var f = this.getAttribute(Attributes.FOLLOW_RANGE); if (f != null) f.setBaseValue(SpiderConfig.HUNT.get());
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 34).add(Attributes.MOVEMENT_SPEED, 0.28).add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.ARMOR, 3).add(Attributes.KNOCKBACK_RESISTANCE, 0.3).add(Attributes.FOLLOW_RANGE, 16).add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(FLAGS, (byte) 0); }
    @Override protected PathNavigation createNavigation(Level level) { return new WallClimberNavigation(this, level); }
    private boolean flag(int bit) { return (this.entityData.get(FLAGS) & bit) != 0; }
    private void flag(int bit, boolean on) { byte f = this.entityData.get(FLAGS); this.entityData.set(FLAGS, (byte) (on ? f | bit : f & ~bit)); }
    @Override public boolean onClimbable() { return flag(1); }
    @Override public void makeStuckInBlock(net.minecraft.world.level.block.state.BlockState s, Vec3 m) { if (!s.is(Blocks.COBWEB)) super.makeStuckInBlock(s, m); }   // 자기 거미줄엔 안 걸림
    @Override public boolean causeFallDamage(float d, float m, DamageSource s) { return false; }
    @Override protected int deathTicks() { return 40; }

    // ================================================================ Animated
    @Override public AnimationState idleState() { return idle; }
    @Override public AnimationState biteState() { return bite; }
    @Override public AnimationState stabState() { return stab; }
    @Override public AnimationState webState() { return web; }
    @Override public AnimationState hoistState() { return hoist; }
    @Override public AnimationState cocoonState() { return cocoon; }
    @Override public AnimationState hurtState() { return hurtA; }
    @Override public AnimationState deathState() { return death; }
    @Override public boolean isRunning() { return this.isAggressive(); }
    @Override public boolean isClimbing() { return flag(1) && !this.onGround(); }
    private float climb, climbO;
    /** 렌더러: 벽에 붙은 정도 0~1 (몸을 벽 쪽으로 세움) */
    public float getClimb(float pt) { return Mth.lerp(Mth.clamp(pt, 0, 1), climbO, climb); }

    /** 한 번 재생하는 동작은 길이가 지나면 멈춤 (멈추지 않으면 마지막 자세가 남음) */
    private int biteEnd, stabEnd, webEnd, hurtEnd;
    @Override
    public void handleEntityEvent(byte id) {
        switch (id) {
            case EV_BITE -> { bite.start(this.tickCount); biteEnd = this.tickCount + InfectedSpiderAnimations.BITE_LENGTH_TICKS; }
            case EV_STAB -> { stab.start(this.tickCount); stabEnd = this.tickCount + InfectedSpiderAnimations.STAB_LENGTH_TICKS; }
            case EV_WEB -> { web.start(this.tickCount); webEnd = this.tickCount + InfectedSpiderAnimations.SHOOT_WEB_LENGTH_TICKS; }
            case EV_HOIST -> hoist.start(this.tickCount);
            case EV_HOIST_END -> hoist.stop();
            case EV_COCOON -> cocoon.startIfStopped(this.tickCount);
            case EV_COCOON_END -> cocoon.stop();
            default -> super.handleEntityEvent(id);
        }
    }
    @Override public void handleDamageEvent(DamageSource src) { super.handleDamageEvent(src); hurtA.start(this.tickCount); hurtEnd = this.tickCount + InfectedSpiderAnimations.HURT_LENGTH_TICKS; }

    // ================================================================ 공격 고르기 (LandInfected 동작 틀)
    @Override protected double strikeStart() { return stabCd <= 0 ? SpiderConfig.STAB_RANGE.get() : SpiderConfig.BITE_RANGE.get(); }
    @Override protected int strikeWindup() { return move == STAB ? InfectedSpiderAnimations.STAB_HIT_TICK : InfectedSpiderAnimations.BITE_HIT_TICK; }
    @Override protected int strikeRecover() { return move == STAB ? InfectedSpiderAnimations.STAB_LENGTH_TICKS - InfectedSpiderAnimations.STAB_HIT_TICK : InfectedSpiderAnimations.BITE_LENGTH_TICKS - InfectedSpiderAnimations.BITE_HIT_TICK; }
    @Override protected int strikeCooldown() { return 10; }
    @Override
    protected void beginStrike(LivingEntity t) {
        double d = this.distanceTo(t);
        if (d > SpiderConfig.BITE_RANGE.get() && stabCd <= 0) { move = STAB; stabCd = SpiderConfig.STAB_CD.get(); this.level().broadcastEntityEvent(this, EV_STAB); }
        else if (biteCd <= 0 && d <= SpiderConfig.BITE_RANGE.get() + 0.3) { move = BITE; biteCd = SpiderConfig.BITE_CD.get(); this.level().broadcastEntityEvent(this, EV_BITE); this.playSound(SoundEvents.SPIDER_AMBIENT, 1.0F, 0.6F); }
        else { cancelStrike(); }
    }
    @Override
    protected void strikeImpact(LivingEntity t) {
        if (!(this.level() instanceof ServerLevel sl)) return;
        if (move == BITE) {                                                              // 협각 끝 앞 1.3 · 높이 0.35, 반경 0.8
            Vec3 c = local(1.3, 0.35, 0);
            for (LivingEntity e : victims(c, 0.8)) {
                float dmg = (float) (double) SpiderConfig.BITE_DMG.get();
                if (e.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && e.getEffect(MobEffects.MOVEMENT_SLOWDOWN).getAmplifier() >= 5) dmg *= 1.5F;   // 묶인 대상
                if (e.hurt(this.damageSources().mobAttack(this), dmg)) {
                    for (int i = 0; i < SpiderConfig.BITE_INFECT.get(); i++) MyceliumEffect.stack(e);
                    if (this.random.nextDouble() < SpiderConfig.BITE_INFECT_EXTRA.get()) MyceliumEffect.stack(e);
                    blood(e.position().add(0, e.getBbHeight() * 0.5, 0), 10, 0.25);
                }
            }
            this.playSound(SoundEvents.SPIDER_STEP, 1.2F, 0.5F);
        } else if (move == STAB) {                                                       // 앞다리 끝 2곳: 앞 2.12 · 좌우 ±0.48, 반경 0.6
            java.util.Set<LivingEntity> hit = new java.util.HashSet<>();
            for (double side : new double[]{-0.48, 0.48})
                for (LivingEntity e : victims(local(2.12, 0.1, side), 0.6)) if (hit.add(e) && e.hurt(this.damageSources().mobAttack(this), (float) (double) SpiderConfig.STAB_DMG.get())) {
                    if (SpiderConfig.STAB_SLOW.get() > 0) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, SpiderConfig.STAB_SLOW.get(), 2));
                    blood(e.position().add(0, 0.3, 0), 6, 0.2);
                }
            this.playSound(SoundEvents.ANVIL_LAND, 0.25F, 1.8F);
        }
    }
    /** 판정 구 안의 사냥감 (감염체 · 같은 편 제외) */
    private List<LivingEntity> victims(Vec3 c, double r) {
        return this.level().getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r + 1),
                e -> e != this && e.isAlive() && !InfectedHumanEntity.isInfected(e) && e.getBoundingBox().distanceToSqr(c) <= r * r);
    }

    // ================================================================ 틱
    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) { clientAnim(); return; }
        if (!(this.level() instanceof ServerLevel sl) || !this.isAlive()) return;
        flag(1, this.horizontalCollision);
        if (home == null) home = this.blockPosition();
        if (stabCd > 0) stabCd--;
        if (biteCd > 0) biteCd--;
        if (webCd > 0) webCd--;
        if (hoistCd > 0) hoistCd--;
        LivingEntity t = this.getTarget();
        tickWeb(sl, t);
        tickHoist(sl, t);
        if (t == null) { tickNest(sl); tickCocoon(sl); }
        else if (wrapping != null) stopCocoon();
        if (this.tickCount % 10 == 0) checkTraps(sl);
        if (t != null && this.getHealth() < this.getMaxHealth() * SpiderConfig.RETREAT.get() && home != null && this.distanceToSqr(Vec3.atCenterOf(home)) > 9 && !striking()) {
            this.getNavigation().moveTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 1.2);       // 둥지 · 고치 곁으로 물러남
        }
    }
    private void clientAnim() {
        if (!this.isAlive()) { death.startIfStopped(this.tickCount); return; }
        if (this.tickCount >= biteEnd) bite.stop();
        if (this.tickCount >= stabEnd) stab.stop();
        if (this.tickCount >= webEnd) web.stop();
        if (this.tickCount >= hurtEnd) hurtA.stop();
        climbO = climb; climb += ((isClimbing() ? 1F : 0F) - climb) * 0.25F;
        boolean still = this.getDeltaMovement().horizontalDistanceSqr() < 1.0E-4 && !this.isAggressive();
        if (still) idle.startIfStopped(this.tickCount); else idle.stop();
    }

    // ---------------------------------------------------------------- ③ 거미줄 쏘기
    private void tickWeb(ServerLevel sl, LivingEntity t) {
        if (webT >= 0) {
            webT++;
            this.getNavigation().stop();
            if (t != null) this.getLookControl().setLookAt(t, 30, 30);
            if (webT == InfectedSpiderAnimations.WEB_FIRE_TICK && t != null && t.isAlive()) {
                Vec3 from = local(-0.8, 1.23, 0);
                SpiderWebEntity w = new SpiderWebEntity(sl, this);
                w.setPos(from.x, from.y, from.z);
                Vec3 to = t.getEyePosition().add(t.getDeltaMovement().scale(this.distanceTo(t) / SpiderConfig.WEB_SPEED.get())).subtract(from);
                w.shoot(to.x, to.y + to.horizontalDistance() * 0.05, to.z, (float) (double) SpiderConfig.WEB_SPEED.get(), 2.0F);
                sl.addFreshEntity(w);
                this.playSound(SoundEvents.SLIME_SQUISH_SMALL, 1.0F, 0.6F);
            }
            if (webT >= InfectedSpiderAnimations.SHOOT_WEB_LENGTH_TICKS) webT = -1;
            return;
        }
        if (t == null || striking() || hoistT >= 0 || webCd > 0) return;
        double d = this.distanceTo(t);
        if (d >= SpiderConfig.WEB_MIN.get() && d <= SpiderConfig.WEB_MAX.get() && this.hasLineOfSight(t) && this.random.nextInt(10) == 0) {
            webT = 0; webCd = SpiderConfig.WEB_CD.get();
            this.level().broadcastEntityEvent(this, EV_WEB);
        }
    }
    @Override public boolean isImmobile() { return super.isImmobile() || webT >= 0 || hoistT >= 0; }

    // ---------------------------------------------------------------- ④ 끌어올리기 (벽 · 높은 곳에서 아래 대상을 실로 붙잡아 매닮)
    private void tickHoist(ServerLevel sl, LivingEntity t) {
        if (hoistT >= 0) {
            hoistT++;
            this.setDeltaMovement(Vec3.ZERO);
            int grab = InfectedSpiderAnimations.HOIST_GRAB_TICK;
            if (hoistT == grab) {
                if (t != null && t.isAlive() && canHoist(t)) { hoistVictim = t; hoistAt = new Vec3(t.getX(), Math.min(this.getY() - 0.5, t.getY() + SpiderConfig.HOIST_LIFT.get()), t.getZ()); this.playSound(SoundEvents.SPIDER_HURT, 0.8F, 0.4F); }
                else endHoist();
            }
            if (hoistVictim != null && hoistT > grab) {
                LivingEntity v = hoistVictim;
                if (!v.isAlive() || v.distanceToSqr(this) > 100) { endHoist(); return; }
                Vec3 to = hoistAt.subtract(v.position());
                v.setDeltaMovement(to.scale(0.3));
                v.hurtMarked = true;
                v.resetFallDistance();
                if ((hoistT - grab) % 20 == 0) {
                    if (v.hurt(this.damageSources().mobAttack(this), (float) (double) SpiderConfig.HOIST_DMG.get()) && this.random.nextFloat() < 0.35F) MyceliumEffect.stack(v);
                }
                if (hoistT - grab >= SpiderConfig.HOIST_HOLD.get()) endHoist();
                if (this.tickCount % 2 == 0) sl.sendParticles(ParticleTypes.WHITE_ASH, (this.getX() + v.getX()) / 2, (this.getY() + v.getY() + v.getBbHeight()) / 2, (this.getZ() + v.getZ()) / 2, 3, 0.05, 0.6, 0.05, 0);
            }
            return;
        }
        if (t == null || striking() || webT >= 0 || hoistCd > 0 || this.onGround()) return;
        if (canHoist(t)) { hoistT = 0; hoistCd = SpiderConfig.HOIST_CD.get(); this.level().broadcastEntityEvent(this, EV_HOIST); }
    }
    private boolean canHoist(LivingEntity t) {
        double dy = this.getY() - t.getY();
        return (flag(1) || !this.onGround()) && dy >= 2 && dy <= SpiderConfig.HOIST_DOWN.get() + 1 && Math.hypot(this.getX() - t.getX(), this.getZ() - t.getZ()) <= SpiderConfig.HOIST_SIDE.get();
    }
    private void endHoist() { hoistT = -1; hoistVictim = null; this.level().broadcastEntityEvent(this, EV_HOIST_END); }
    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (!this.level().isClientSide) {
            Vec3 at = src.getSourcePosition();
            if (at != null) {
                Vec3 to = at.subtract(this.position().add(0, 0.45, 0));
                if (to.y > 1.0 && to.y > to.horizontalDistance() * 0.8) amount *= (float) (double) SpiderConfig.WEAK_BACK.get();          // 위에서 = 등 틈 속살
                else if (striking() && move == BITE && strikeT >= 4 && strikeT <= InfectedSpiderAnimations.BITE_HIT_TICK
                        && to.multiply(1, 0, 1).normalize().dot(forward()) > 0.8) amount *= (float) (double) SpiderConfig.WEAK_MOUTH.get();   // 벌어진 입 속 붉은 눈
            }
            if (hoistVictim != null) endHoist();                                                 // 맞으면 놓침
            if (wrapping != null) stopCocoon();
        }
        return super.hurt(src, amount);
    }

    // ---------------------------------------------------------------- 둥지: 거미줄 덫
    private void tickNest(ServerLevel sl) {
        traps.removeIf(p -> !sl.getBlockState(p).is(Blocks.COBWEB));
        if (++trapT < SpiderConfig.TRAP_EVERY.get() || traps.size() >= SpiderConfig.TRAP_MAX.get() || home == null) return;
        trapT = 0;
        int R = SpiderConfig.TRAP_RADIUS.get();
        for (int k = 0; k < 12; k++) {                                                    // 복도 · 문틀: 양옆(또는 위)이 막힌 빈칸
            BlockPos p = home.offset(this.random.nextInt(2 * R + 1) - R, this.random.nextInt(3) - 1, this.random.nextInt(2 * R + 1) - R);
            if (!sl.isEmptyBlock(p) || !sl.getBlockState(p.below()).isFaceSturdy(sl, p.below(), Direction.UP) && !sl.getBlockState(p.above()).isFaceSturdy(sl, p.above(), Direction.DOWN)) continue;
            boolean ew = solid(sl, p.east()) && solid(sl, p.west()), ns = solid(sl, p.north()) && solid(sl, p.south());
            if (!ew && !ns) continue;
            if (!sl.getEntitiesOfClass(LivingEntity.class, new AABB(p)).isEmpty()) continue;
            sl.setBlockAndUpdate(p, Blocks.COBWEB.defaultBlockState());
            traps.add(p.immutable());
            this.playSound(SoundEvents.SPIDER_STEP, 0.6F, 0.7F);
            break;
        }
    }
    private static boolean solid(ServerLevel sl, BlockPos p) { return sl.getBlockState(p).isCollisionShapeFullBlock(sl, p); }
    /** 덫에 걸린 생물: 묶고 진동으로 알아챔 */
    private void checkTraps(ServerLevel sl) {
        for (BlockPos p : traps) {
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(p), x -> x.isAlive() && !InfectedHumanEntity.isInfected(x) && !(x instanceof InfectedSpiderEntity))) {
                if (SpiderConfig.TRAP_ROOT.get() > 0 && !e.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, SpiderConfig.TRAP_ROOT.get(), 6));
                if (this.getTarget() == null && (!(e instanceof net.minecraft.world.entity.player.Player pl) || !pl.isCreative() && !pl.isSpectator())) {
                    this.setTarget(e);
                    this.playSound(SoundEvents.SPIDER_AMBIENT, 1.0F, 0.5F);
                }
            }
        }
    }

    // ---------------------------------------------------------------- 고치: 시체를 감싸 감염체로 깨움
    private void tickCocoon(ServerLevel sl) {
        if (wrapping != null && (!wrapping.isAlive() || !wrapping.revivableBy(this))) { stopCocoon(); return; }
        if (wrapping == null) {
            if (this.tickCount % 40 != 0) return;
            double R = SpiderConfig.COCOON_SEARCH.get();
            CorpseEntity best = null; double bd = R * R;
            for (CorpseEntity c : sl.getEntitiesOfClass(CorpseEntity.class, this.getBoundingBox().inflate(R), c -> c.revivableBy(this) && !c.reservedByOther(this))) {
                double d = c.distanceToSqr(this); if (d < bd) { bd = d; best = c; }
            }
            if (best == null) return;
            wrapping = best; best.reserve(this);
            return;
        }
        wrapping.reserve(this);
        if (this.distanceToSqr(wrapping) > 2.6 * 2.6) { this.getNavigation().moveTo(wrapping, 1.0); return; }
        this.getNavigation().stop();
        this.getLookControl().setLookAt(wrapping, 30, 30);
        if (!cocoon.isStarted() && cocoonFeed == 0) this.level().broadcastEntityEvent(this, EV_COCOON);
        int every = Math.max(1, Math.min(19, SpiderConfig.COCOON_SECONDS.get() * 20 / CorpseEntity.REVIVE_TICKS));    // 시체 재탄생 칸을 이만큼마다 한 칸 (60초 기본)
        if (++cocoonFeed % every == 0) {
            if (wrapping.feed(sl)) stopCocoon();                                              // 터지며 감염체가 깨어남
            else if (this.random.nextInt(6) == 0) sl.sendParticles(ParticleTypes.WHITE_ASH, wrapping.getX(), wrapping.getY() + 0.4, wrapping.getZ(), 6, 0.3, 0.3, 0.3, 0);
        }
    }
    private void stopCocoon() { wrapping = null; cocoonFeed = 0; this.level().broadcastEntityEvent(this, EV_COCOON_END); }

    // ================================================================ 저장 · 소리 · 스폰
    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        if (home != null) t.put("Home", NbtUtils.writeBlockPos(home));
        ListTag l = new ListTag();
        for (BlockPos p : traps) l.add(NbtUtils.writeBlockPos(p));
        t.put("Traps", l);
    }
    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        NbtUtils.readBlockPos(t, "Home").ifPresent(p -> home = p);
        traps.clear();
        ListTag l = t.getList("Traps", 11);
        for (int i = 0; i < l.size(); i++) { int[] a = l.getIntArray(i); if (a.length == 3) traps.add(new BlockPos(a[0], a[1], a[2])); }
    }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.SPIDER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.SPIDER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.SPIDER_DEATH; }
    @Override public float getVoicePitch() { return 0.65F + this.random.nextFloat() * 0.1F; }
    @Override protected void playStepSound(BlockPos p, net.minecraft.world.level.block.state.BlockState s) { this.playSound(SoundEvents.SPIDER_STEP, 0.15F, 0.8F); }
    @Override public boolean removeWhenFarAway(double d) { return traps.isEmpty() && super.removeWhenFarAway(d); }

    /** 폐건물 · 동굴의 어두운 곳 (밤) */
    public static boolean spawnRule(EntityType<InfectedSpiderEntity> type, ServerLevelAccessor l, MobSpawnType r, BlockPos p, RandomSource rnd) {
        if (!Monster.checkMonsterSpawnRules(type, l, r, p, rnd)) return false;
        if (r != MobSpawnType.NATURAL && r != MobSpawnType.CHUNK_GENERATION) return true;
        return l.getBrightness(LightLayer.BLOCK, p) <= 3 && (!l.canSeeSky(p) || l.getBrightness(LightLayer.SKY, p) <= 7 || rnd.nextInt(3) == 0);
    }
}
