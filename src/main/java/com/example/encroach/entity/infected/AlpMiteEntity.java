package com.example.encroach.entity.infected;

import com.example.encroach.AlpConfig;
import com.example.encroach.client.animation.AlpMiteAnimations;
import com.example.encroach.client.model.AlpMiteModel;
import com.example.encroach.core.AlpParasite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * 알프 (alp_mite) — 쌀알보다 작은 감염 진드기. 나무껍질 · 벽에 붙어 숨어 있다가 곁을 지나는 사람에게 뛰어올라 목덜미에 파고듦.
 *  숨기(벽에 붙어 정지) → 감지(1.8칸, 웅크리면 1칸, 시야) → 웅크림 10틱 → 뛰어오르기(목덜미 예상 위치로 포물선) → 닿으면 숙주에게 '알프 기생'(core.AlpParasite)
 *  빗나가면 땅에 떨어져 3초 뒤집혀 기절. 체력 2 — 밟거나 때리면 죽음. 붙은 뒤엔 엔티티가 사라지고 숙주 데이터로만 남음.
 *  모든 수치: config/encroach-alp.toml
 */
public class AlpMiteEntity extends Monster implements AlpMiteModel.Animated {
    private static final EntityDataAccessor<Byte> STATE = SynchedEntityData.defineId(AlpMiteEntity.class, EntityDataSerializers.BYTE);
    public static final byte HIDE = 0, CRAWL = 1, CROUCH = 2, LEAP = 3, STUNNED = 4;
    private static final DustParticleOptions GLINT = new DustParticleOptions(new Vector3f(0.9F, 0.1F, 0.08F), 0.35F);

    // 클라이언트 애니메이션 (숙주 레이어로 그릴 때도 이 객체를 씀)
    public final AnimationState hide = new AnimationState(), crouch = new AnimationState(), leap = new AnimationState(), latched = new AnimationState(),
            scratch = new AnimationState(), struggle = new AnimationState(), burst = new AnimationState();
    public boolean layer; public int layerStage = 1;

    // 서버
    private int stT, searchT, leapT, leapLen;
    private LivingEntity prey;
    private Vec3 leapFrom, leapTo, prev;
    private BlockPos wall;

    public AlpMiteEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 1;
        var h = this.getAttribute(Attributes.MAX_HEALTH); if (h != null) { h.setBaseValue(AlpConfig.HEALTH.get()); this.setHealth(this.getMaxHealth()); }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 2).add(Attributes.MOVEMENT_SPEED, 0.1).add(Attributes.ATTACK_DAMAGE, 0)
                .add(Attributes.FOLLOW_RANGE, 8).add(Attributes.STEP_HEIGHT, 0.6);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(STATE, CRAWL); }
    @Override protected PathNavigation createNavigation(Level level) { return new WallClimberNavigation(this, level); }
    @Override protected void registerGoals() { this.goalSelector.addGoal(0, new FloatGoal(this)); }
    public byte state() { return this.entityData.get(STATE); }
    private void state(byte s) { if (state() != s) { this.entityData.set(STATE, s); stT = 0; } }

    // ================================================================ Animated
    @Override public AnimationState hideState() { return hide; }
    @Override public AnimationState crouchState() { return crouch; }
    @Override public AnimationState leapState() { return leap; }
    @Override public AnimationState latchedState() { return latched; }
    @Override public AnimationState scratchState() { return scratch; }
    @Override public AnimationState struggleState() { return struggle; }
    @Override public AnimationState burstState() { return burst; }
    @Override public boolean isLatchedLayer() { return layer; }
    @Override public int stage() { return layerStage; }

    @Override public boolean onClimbable() { return state() == CRAWL && this.horizontalCollision; }
    @Override public boolean isPushable() { return false; }
    @Override protected void doPush(Entity e) {}
    @Override public boolean causeFallDamage(float d, float m, DamageSource s) { return false; }

    // ================================================================ 틱
    @Override
    public void tick() {
        super.tick();
        stT++;
        if (this.level().isClientSide) { clientTick(); return; }
        if (!(this.level() instanceof ServerLevel sl) || !this.isAlive()) return;
        switch (state()) {
            case HIDE -> tickHide(sl);
            case CROUCH -> tickCrouch(sl);
            case LEAP -> tickLeap(sl);
            case STUNNED -> { this.setNoGravity(false); this.getNavigation().stop(); if (stT >= AlpConfig.STUN.get()) state(CRAWL); }
            default -> tickCrawl(sl);
        }
        if (this.tickCount % 20 == 0) glint(sl);
    }
    private void clientTick() {
        byte s = state();
        if (s == HIDE) hide.startIfStopped(this.tickCount); else hide.stop();
        if (s == CROUCH) crouch.startIfStopped(this.tickCount); else crouch.stop();
        if (s == LEAP) leap.startIfStopped(this.tickCount); else leap.stop();
    }

    /** 웅크린 채 3칸 안에서 바라보는 플레이어에게만 아주 옅은 붉은 반짝임 */
    private void glint(ServerLevel sl) {
        for (ServerPlayer p : sl.players()) {
            if (!p.isShiftKeyDown() || p.distanceToSqr(this) > 9) continue;
            Vec3 to = this.position().add(0, 0.08, 0).subtract(p.getEyePosition()).normalize();
            if (to.dot(p.getViewVector(1.0F)) < 0.9) continue;
            sl.sendParticles(p, GLINT, true, this.getX(), this.getY() + 0.1, this.getZ(), 1, 0.02, 0.02, 0.02, 0);
        }
    }

    // ---------------------------------------------------------------- 숨기 · 기어가기
    private void tickHide(ServerLevel sl) {
        this.setDeltaMovement(Vec3.ZERO);
        this.getNavigation().stop();
        if (this.tickCount % 3 == 0) sense(sl);
    }
    private void tickCrawl(ServerLevel sl) {
        this.setNoGravity(false);
        if (this.tickCount % 3 == 0 && sense(sl)) return;
        if (++searchT > 400) { hideHere(); return; }                                     // 벽을 못 찾으면 그 자리에 숨음
        if (wall == null || this.tickCount % 60 == 0) wall = findWall(sl);
        if (wall == null) { if (searchT > 100) hideHere(); return; }
        // 벽 앞까지 기어가서 0.8~1.8칸 높이까지 타고 올라가 붙음
        double dy = this.getY() - wall.getY();
        if (this.horizontalCollision && dy >= 0.8) { hideHere(); return; }
        if (this.getNavigation().isDone()) this.getNavigation().moveTo(wall.getX() + 0.5, wall.getY() + 1, wall.getZ() + 0.5, 1.0);
        if (this.horizontalCollision) this.setDeltaMovement(this.getDeltaMovement().x, 0.08, this.getDeltaMovement().z);
    }
    private void hideHere() {
        state(HIDE); searchT = 0;
        for (Direction d : Direction.Plane.HORIZONTAL) {                                    // 벽 쪽을 바라보고 붙음
            BlockPos side = this.blockPosition().relative(d);
            if (this.level().getBlockState(side).isCollisionShapeFullBlock(this.level(), side)
                    && this.getBoundingBox().inflate(0.12).intersects(new AABB(side))) {
                float yaw = d.toYRot(); this.setYRot(yaw); this.yBodyRot = yaw; this.yHeadRot = yaw; break;
            }
        }
        this.setNoGravity(this.horizontalCollision || this.getY() - Math.floor(this.getY()) > 0.01 && !this.onGround());
        this.setDeltaMovement(Vec3.ZERO);
    }
    /** 가까운 나무 기둥 · 단단한 벽 면 (옆이 비어 있는 곳) */
    private BlockPos findWall(ServerLevel sl) {
        BlockPos me = this.blockPosition(), best = null;
        double bd = Double.MAX_VALUE;
        boolean ai = ai();
        int R = ai ? com.example.encroach.AiConfig.ALP_BACK.get() : 6;
        java.util.List<AlpMiteEntity> mates = ai ? sl.getEntitiesOfClass(AlpMiteEntity.class, this.getBoundingBox().inflate(R + 4), a -> a != this && a.isAlive() && a.state() == HIDE) : java.util.List.of();
        for (BlockPos p : BlockPos.betweenClosed(me.offset(-R, -2, -R), me.offset(R, 2, R))) {
            BlockState s = sl.getBlockState(p);
            boolean bark = s.is(BlockTags.LOGS);
            if (!bark && !s.isCollisionShapeFullBlock(sl, p)) continue;
            if (!bark && sl.canSeeSky(p.above()) && this.random.nextInt(3) != 0) continue;  // 벽은 그늘진 곳을 더 좋아함
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos side = p.relative(d);
                if (!sl.getBlockState(side).getCollisionShape(sl, side).isEmpty()) continue;
                double dist = side.distSqr(me) - (bark ? 6 : 0);
                if (ai) {                                                                    // CRAWL_BACK 숨는 자리: 그늘 · 사람이 다니는 길 가까이 · 동료와 2~4칸 간격
                    double gmin = com.example.encroach.AiConfig.ALP_GAP_MIN.get(), gmax = com.example.encroach.AiConfig.ALP_GAP_MAX.get();
                    boolean tooClose = false, mate = false;
                    for (AlpMiteEntity a : mates) { double dd = a.blockPosition().distSqr(side); if (dd < gmin * gmin) tooClose = true; else if (dd <= gmax * gmax) mate = true; }
                    if (tooClose) continue;
                    if (sl.getMaxLocalRawBrightness(side) <= com.example.encroach.AiConfig.ALP_SHADE.get()) dist -= 8;
                    if (nearPath(sl, side)) dist -= 6;
                    if (mate) dist -= 3;
                }
                if (dist < bd) { bd = dist; best = side.immutable(); }
            }
        }
        return best;
    }

    /** 사람이 지나다니는 길: 3칸 안 바닥이 흙길 · 자갈 · 조약돌 · 석재 벽돌 · 판자 */
    private static boolean nearPath(ServerLevel sl, BlockPos p) {
        for (BlockPos q : BlockPos.betweenClosed(p.offset(-3, -3, -3), p.offset(3, 0, 3))) {
            BlockState s = sl.getBlockState(q);
            if (s.is(net.minecraft.world.level.block.Blocks.DIRT_PATH) || s.is(net.minecraft.world.level.block.Blocks.GRAVEL) || s.is(net.minecraft.world.level.block.Blocks.COBBLESTONE)
                    || s.is(BlockTags.STONE_BRICKS) || s.is(BlockTags.PLANKS)) {
                if (sl.getBlockState(q.above()).isAir()) return true;
            }
        }
        return false;
    }

    // ---------------------------------------------------------------- 감지 → 웅크림 → 뛰어오르기
    private final java.util.Map<Integer, Long> passing = new java.util.HashMap<>();       // 3단계: 지나가는 생명체마다 한 번만 감지 굴림
    private long boostUntil;
    static boolean ai() { return com.example.encroach.AiConfig.ENABLED.get(); }
    /** 한 마리가 붙으면 근처 다른 알프 감지 범위 +0.5칸 30초 (숙주 곁에 있던 사람을 노림) */
    public static void onLatch(LivingEntity host) {
        if (!ai() || !(host.level() instanceof ServerLevel sl)) return;
        double R = com.example.encroach.AiConfig.ALP_BOOST_RADIUS.get();
        long until = sl.getGameTime() + com.example.encroach.AiConfig.ALP_BOOST_TICKS.get();
        for (AlpMiteEntity a : sl.getEntitiesOfClass(AlpMiteEntity.class, host.getBoundingBox().inflate(R))) a.boostUntil = until;
    }
    private boolean sense(ServerLevel sl) {
        LivingEntity best = null; double bd = Double.MAX_VALUE;
        boolean ai = ai();
        long now = sl.getGameTime();
        double boost = ai && now < boostUntil ? com.example.encroach.AiConfig.ALP_BOOST.get() : 0;
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(3 + boost), AlpParasite::canHost)) {
            boolean sneak = e.isShiftKeyDown() || e.isCrouching();
            double r = (sneak ? AlpConfig.SENSE_SNEAK.get() : AlpConfig.SENSE.get()) + boost;
            double d = e.getBoundingBox().distanceToSqr(this.position().add(0, 0.08, 0));
            if (d > r * r || d >= bd) continue;
            if (ai) {                                                                        // 시야 · 청각 없음 — 진동만: 달리기 100% · 걷기 70% · 웅크림 30% (지나갈 때 한 번)
                Long seen = passing.get(e.getId());
                boolean ok;
                if (seen != null) ok = seen > 0;                                             // 이번에 지나가는 동안은 처음 굴린 결과 그대로
                else {
                    double c = e.isSprinting() ? com.example.encroach.AiConfig.ALP_RUN.get() : sneak ? com.example.encroach.AiConfig.ALP_SNEAK.get() : com.example.encroach.AiConfig.ALP_WALK.get();
                    ok = this.random.nextDouble() < c;
                }
                passing.put(e.getId(), ok ? now : -now);
                if (!ok) continue;
            } else if (!this.hasLineOfSight(e)) continue;
            best = e; bd = d;
        }
        if (ai && this.tickCount % 20 == 0) passing.values().removeIf(v -> now - Math.abs(v) > 40);   // 범위를 벗어난 지 2초 → 다음에 지나가면 다시 굴림
        if (best == null) return false;
        prey = best; state(CROUCH);
        this.getNavigation().stop();
        this.playSound(SoundEvents.SILVERFISH_AMBIENT, 0.3F, 2.0F);
        return true;
    }
    private void tickCrouch(ServerLevel sl) {
        this.setDeltaMovement(Vec3.ZERO);
        if (prey == null || !prey.isAlive()) { state(HIDE); return; }
        this.getLookControl().setLookAt(prey, 60, 60);
        float yaw = (float) (Mth.atan2(prey.getZ() - this.getZ(), prey.getX() - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
        this.setYRot(yaw); this.yBodyRot = yaw; this.yHeadRot = yaw;
        if (stT >= AlpMiteAnimations.CROUCH_LENGTH_TICKS) { state(LEAP); leapT = 0; }
    }
    private void tickLeap(ServerLevel sl) {
        leapT++;
        if (leapT == AlpMiteAnimations.LEAP_JUMP_TICK) {                                     // 발사: 대상 목덜미의 1~10틱 뒤 예상 위치
            if (prey == null || !prey.isAlive()) { miss(); return; }
            Vec3 neck = neck(prey);
            double dist = neck.distanceTo(this.position());
            if (dist > AlpConfig.LEAP.get() + 1.5) { miss(); return; }
            leapLen = Mth.clamp((int) Math.ceil(dist / 0.32), 2, AlpMiteAnimations.LEAP_LENGTH_TICKS);
            leapFrom = this.position();
            leapTo = neck.add(prey.getDeltaMovement().scale(leapLen));
            Vec3 d = leapTo.subtract(leapFrom);
            if (d.length() > AlpConfig.LEAP.get() + 0.6) leapTo = leapFrom.add(d.normalize().scale(AlpConfig.LEAP.get() + 0.6));   // 최대 2칸 포물선
            prev = this.position();
            this.setNoGravity(true);
            this.playSound(SoundEvents.SILVERFISH_STEP, 0.5F, 1.8F);
        }
        if (leapFrom == null) return;
        int k = leapT - AlpMiteAnimations.LEAP_JUMP_TICK + 1;
        double u = Math.min(1.0, k / (double) leapLen);
        Vec3 want = leapFrom.add(leapTo.subtract(leapFrom).scale(u)).add(0, 0.45 * 4 * u * (1 - u), 0);
        this.setDeltaMovement(want.subtract(this.position()));
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(Vec3.ZERO);
        // 붙기 판정: 히트박스를 0.35칸 넓혀 대상과 교차 + 이전 위치 → 현재 위치 선분 검사
        if (prey != null && prey.isAlive()) {
            AABB pb = prey.getBoundingBox();
            if (this.getBoundingBox().inflate(0.35).intersects(pb) || pb.inflate(0.35).clip(prev, this.position()).isPresent()) {
                if (AlpParasite.attach(prey, 0)) { onLatch(prey); this.discard(); return; }
            }
        }
        prev = this.position();
        if (leapT >= AlpMiteAnimations.LEAP_LENGTH_TICKS || u >= 1.0 && leapT > leapLen + 1) miss();
    }
    /** 목덜미: 눈높이 −0.25칸, 몸 뒤쪽 0.2칸 */
    public static Vec3 neck(LivingEntity e) {
        float yr = e.yBodyRot * Mth.DEG_TO_RAD;
        return e.position().add(Mth.sin(yr) * 0.2, e.getEyeHeight() - 0.25, -Mth.cos(yr) * 0.2);
    }
    private void miss() {
        leapFrom = null; prey = null; wall = null;
        this.setNoGravity(false);
        state(STUNNED);
    }

    // ================================================================ 맞음 · 스폰
    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (!this.level().isClientSide && state() == HIDE) this.setNoGravity(false);          // 맞으면 벽에서 떨어짐
        return super.hurt(src, amount);
    }
    @Override protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource s) { return SoundEvents.SILVERFISH_HURT; }
    @Override protected net.minecraft.sounds.SoundEvent getDeathSound() { return SoundEvents.SILVERFISH_DEATH; }
    @Override protected net.minecraft.sounds.SoundEvent getAmbientSound() { return null; }
    @Override protected float getSoundVolume() { return 0.4F; }
    @Override public float getVoicePitch() { return 1.8F; }
    @Override public boolean isAlliedTo(Entity other) { return InfectedHumanEntity.isInfected(other) || super.isAlliedTo(other); }
    @Override public boolean removeWhenFarAway(double d) { return state() != HIDE && super.removeWhenFarAway(d); }

    /** 숲 · 정글 · 습지 · 폐건물 그늘. 낮에도 있음 */
    public static boolean spawnRule(EntityType<AlpMiteEntity> type, ServerLevelAccessor l, MobSpawnType reason, BlockPos p, RandomSource r) {
        return l.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL && l.getBlockState(p.below()).isFaceSturdy(l, p.below(), Direction.UP);
    }
    /** 탐지기: 붙어 있지 않을 때 아주 약한 신호 (확률적으로만 잡힘) */
    public boolean faintSignal() { return ((this.tickCount / 20) * 31 + this.getId()) % 100 < AlpConfig.DETECTOR_SIGNAL.get() * 100; }
    /** 땅에서는 히트박스도 작게 (0.2 × 0.15) */
    @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 24 * 24; }
}
