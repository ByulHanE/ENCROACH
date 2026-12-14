package com.example.encroach.entity.infected;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

/**
 * 바다 감염체 공용 바탕 (먹물 포자충, 부패 돌고래, 균사 등대).
 *  - 물속 이동(돌고래와 같은 매끄러운 헤엄), 물살에 밀리지 않음 (물속 숨쉬기는 태그 minecraft:can_breathe_under_water)
 *  - 물 밖으로 나오면 퍼덕이다 5초 뒤부터 말라 감 (1초에 1)
 *  - 감염체끼리는 같은 편, 모델 애니메이션용 공격·헤엄 값을 부드럽게 올리고 내림
 *  - 뭍(해안)으로 올라오면 싸움보다 물로 돌아가는 것이 먼저 (ReturnToWaterGoal)
 *  - 수면 가까이 올라오지 않고 머리 위로 늘 surfaceGap() 칸 이상의 물을 남김
 */
public abstract class AquaticInfected extends Monster {
    private float aggroA, aggroAO, swimA, swimAO, landA, landAO;
    private int dryT;
    /** 순간 동작(덮치기·물기·발사 등) 시작 틱 (클라이언트). 서버가 엔티티 이벤트 70+i 로 알림 */
    private final int[] fxStart = {-10000, -10000, -10000, -10000};
    /** 공격 동작: 서버 타이머. strikeT >= 0 이면 동작 중, strikeWindup() 틱째에 맞았는지 판정 */
    protected int strikeT = -1, strikeCd;
    protected LivingEntity strikeTarget;
    /** 서버: 물 밖에 있던 틱 수 / 돌아갈 물 자리 */
    private int outT, waterScanT;
    private BlockPos waterDest;
    /** 서버: 수면 높이(물 위 첫 칸의 y)와 바닥 높이 캐시 */
    private int surfT;
    private double surfY = Double.NaN, floorY = Double.NEGATIVE_INFINITY;

    protected AquaticInfected(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.moveControl = new SmoothSwimmingMoveControl(this, 85, 20, 0.02F, amphibious() ? 0.6F : 0.1F, true);
        this.lookControl = new SmoothSwimmingLookControl(this, 20);
    }

    // ---------------------------------------------------------------- 공격 동작 (모델 동작과 타이밍·거리를 맞춤)
    /** 이 거리(블록, 몸 중심끼리) 안이면 공격 동작 시작 */
    protected double strikeStart() { return 2.5; }
    /** 동작 시작부터 판정까지 틱 (모델에서 촉수·턱이 끝까지 뻗는 순간) */
    protected int strikeWindup() { return 4; }
    /** 판정 지점 (동작이 끝까지 뻗었을 때 촉수 끝·턱 끝의 월드 위치) */
    protected Vec3 strikePoint() { return local(1.0, 0.4, 0); }
    /** 판정 지점에서 상대 몸(히트박스)까지 허용 거리 */
    protected double strikeReach() { return 0.6; }
    protected int strikeCooldown() { return 20; }
    /** 이 상대에게 근접 공격 동작을 쓸지 (예: 배에 탄 상대는 돌고래가 따로 들이받음) */
    protected boolean canStrike(LivingEntity t) { return true; }
    /** 동작을 시작할 때 (fx 재생, 앞으로 튀어 나가기 등) */
    protected void beginStrike(LivingEntity t) {}
    /** 판정에 맞았을 때 (기본: 근접 피해) */
    protected void strikeHit(LivingEntity t) { this.doHurtTarget(t); }

    public boolean striking() { return strikeT >= 0; }

    private void tickStrike() {
        if (strikeCd > 0) strikeCd--;
        if (strikeT < 0) return;
        strikeT++;
        LivingEntity t = strikeTarget;
        if (t != null && t.isAlive()) this.getLookControl().setLookAt(t, 60, 60);
        if (strikeT == strikeWindup()) {
            if (t != null && t.isAlive() && t.getBoundingBox().inflate(strikeReach()).contains(strikePoint())) strikeHit(t);
        }
        if (strikeT > strikeWindup() + 6) { strikeT = -1; strikeTarget = null; }
    }

    /** 사냥감을 쫓다 거리가 맞으면 공격 동작 (MeleeAttackGoal 대신: 동작이 끝까지 뻗은 순간에 판정) */
    public static class StrikeGoal extends net.minecraft.world.entity.ai.goal.Goal {
        private final AquaticInfected mob; private final double speed; private int repath;
        public StrikeGoal(AquaticInfected mob, double speed) {
            this.mob = mob; this.speed = speed;
            this.setFlags(java.util.EnumSet.of(Flag.MOVE, Flag.LOOK));
        }
        @Override public boolean canUse() { LivingEntity t = mob.getTarget(); return t != null && t.isAlive(); }
        @Override public boolean canContinueToUse() { return canUse(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void stop() { mob.getNavigation().stop(); }
        @Override public void tick() {
            LivingEntity t = mob.getTarget();
            if (t == null) return;
            mob.getLookControl().setLookAt(t, 30, 30);
            if (mob.busy()) return;
            boolean chase = mob.mayEngage(t);
            if (--repath <= 0) {
                repath = 4 + mob.getRandom().nextInt(4);
                if (chase) mob.getNavigation().moveTo(t, speed);
                else mob.getNavigation().stop();                                   // 뭍의 상대는 물가에서 노려보기만 함
            }
            if (mob.strikeT < 0 && mob.strikeCd <= 0 && mob.canStrike(t) && mob.distanceTo(t) < mob.strikeStart() && mob.hasLineOfSight(t)) {
                mob.strikeT = 0; mob.strikeTarget = t; mob.strikeCd = mob.strikeCooldown();
                mob.beginStrike(t);
            }
        }
    }
    /** 붙잡기 등 다른 동작 중이면 true (추적·공격 멈춤) */
    protected boolean busy() { return false; }

    // ---------------------------------------------------------------- 물로 복귀 · 수심 유지
    /** 물 밖에 나와 있어 물로 돌아가야 하는지 (도약 등 잠깐 뜬 것은 제외) */
    public boolean returning() { return outT > 6 && (this.onGround() || outT > 30); }

    /** 이 상대를 쫓아가도 되는지: 물로 돌아가는 중이면 안 되고, 물속에 있으면 뭍의 상대를 쫓아 물을 떠나지 않음 */
    public boolean mayEngage(LivingEntity t) {
        if (returning()) return false;
        if (!this.isInWaterOrBubble()) return true;
        boolean inWater = t.isInWaterOrBubble() || t.getVehicle() instanceof Boat;
        return inWater || this.distanceTo(t) < strikeStart() + 0.5;
    }

    /** 머리 위로 남길 물 깊이(블록). 음수면 제한 없음 */
    protected double surfaceGap() { return striking() ? 0.8 : 2.0; }

    /** 물 밖일 때 돌아갈 물 자리 (서버) */
    public BlockPos waterDest() { return waterDest; }

    /** 가까운 물 찾기: 깊이 2칸 이상인 물을 우선, 없으면 아무 물 */
    protected BlockPos findWater(int r) {
        BlockPos me = this.blockPosition();
        BlockPos deep = null, any = null; double dd = Double.MAX_VALUE, ad = Double.MAX_VALUE;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                if ((Math.abs(dx) > 6 || Math.abs(dz) > 6) && ((dx + dz) & 1) != 0) continue;   // 멀리는 듬성듬성
                double hd = dx * dx + dz * dz;
                if (hd > r * r || hd >= dd) continue;
                for (int dy = 3; dy >= -5; dy--) {
                    p.set(me.getX() + dx, me.getY() + dy, me.getZ() + dz);
                    if (!this.level().getFluidState(p).is(FluidTags.WATER)) continue;
                    double d = hd + dy * dy * 0.5;
                    boolean isDeep = this.level().getFluidState(p.below()).is(FluidTags.WATER);
                    if (isDeep && d < dd) { dd = d; deep = p.immutable(); }
                    else if (!isDeep && d < ad) { ad = d; any = p.immutable(); }
                    break;
                }
            }
        }
        return deep != null ? deep : any;
    }

    private void tickReturn() {
        if (this.isInWaterOrBubble()) { outT = 0; return; }
        outT++;
        if (!returning()) return;
        if (waterDest == null || --waterScanT <= 0) {
            waterScanT = 20;
            BlockPos w = findWater(16);
            if (w == null) w = findWater(32);
            waterDest = w;
        }
    }

    /** 물속: 수면에서 surfaceGap() 칸 아래로 머리를 유지 (물이 얕으면 바닥에 붙음) */
    private void keepDepth() {
        double gap = surfaceGap();
        if (gap < 0) return;
        if (--surfT <= 0) {
            surfT = 5;
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(this.getBlockX(), Mth.floor(this.getY()), this.getBlockZ());
            int y0 = p.getY(), top = Integer.MIN_VALUE, bottom = y0;
            for (int i = 0; i < 48; i++) { p.setY(y0 + i); if (!this.level().getFluidState(p).is(FluidTags.WATER)) { top = y0 + i; break; } }
            for (int i = 1; i < 48; i++) { p.setY(y0 - i); if (!this.level().getFluidState(p).is(FluidTags.WATER)) { bottom = y0 - i + 1; break; } }
            surfY = top == Integer.MIN_VALUE ? Double.NaN : top;
            floorY = bottom;
        }
        if (Double.isNaN(surfY)) return;
        double h = this.getBbHeight();
        double maxTop = Math.max(surfY - gap, floorY + h + 0.05);                  // 얕은 물: 바닥에 붙어서
        double over = this.getY() + h - maxTop;
        Vec3 v = this.getDeltaMovement();
        if (over > 0) this.setDeltaMovement(v.x, Math.min(v.y, 0) - Math.min(0.3, 0.02 + over * 0.15), v.z);
        else if (over > -0.6 && v.y > 0) this.setDeltaMovement(v.x, v.y * 0.3, v.z);  // 경계 가까이: 위로 가는 힘을 죽임
    }

    /** 뭍에 올라오면 싸움보다 물로 돌아가는 게 먼저 */
    public static class ReturnToWaterGoal extends net.minecraft.world.entity.ai.goal.Goal {
        private final AquaticInfected mob; private final double speed; private int repath, t;
        public ReturnToWaterGoal(AquaticInfected mob, double speed) {
            this.mob = mob; this.speed = speed;
            this.setFlags(java.util.EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }
        @Override public boolean canUse() { return mob.returning() && mob.waterDest() != null; }
        @Override public boolean canContinueToUse() {
            if (t > 400 || mob.waterDest() == null) return false;
            if (!mob.isInWaterOrBubble()) return true;
            return mob.blockPosition().distSqr(mob.waterDest()) > 2 * 2 && t < 120;  // 물에 닿아도 깊은 쪽까지 조금 더
        }
        @Override public void start() { t = 0; repath = 0; }
        @Override public void stop() { mob.getNavigation().stop(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void tick() {
            t++;
            BlockPos w = mob.waterDest();
            if (w == null) return;
            mob.getLookControl().setLookAt(w.getX() + 0.5, w.getY() + 0.5, w.getZ() + 0.5, 30, 30);
            if (--repath <= 0) { repath = 10; mob.getNavigation().moveTo(w.getX() + 0.5, w.getY(), w.getZ() + 0.5, speed); }
            if (mob.getNavigation().isDone() && !mob.isInWaterOrBubble()) {           // 길이 안 나오면 직접 밀고 감
                Vec3 d = Vec3.atBottomCenterOf(w).subtract(mob.position()).multiply(1, 0, 1);
                if (d.lengthSqr() > 1.0E-3) mob.getMoveControl().setWantedPosition(w.getX() + 0.5, w.getY(), w.getZ() + 0.5, speed);
            }
        }
    }

    /** 물 밖에서 말라 죽는지 (보스는 false) */
    protected boolean driesOut() { return !amphibious(); }

    /** 뭍에서도 걷는 녀석(거북·아홀로틀): 물·뭍 겸용 길찾기, 퍼덕이지 않음, 말라 죽지 않음.
     *  (생성자 안에서 불리므로 필드가 아니라 상수를 돌려줄 것) */
    protected boolean amphibious() { return false; }

    /** 헤엄 박동: 서버 이동 속도에 곱함 (모델의 분사·종 수축 박동과 같은 주기) */
    protected float speedPulse() { return 1.0F; }

    @Override protected PathNavigation createNavigation(Level level) { return amphibious() ? new net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation(this, level) : new WaterBoundPathNavigation(this, level); }
    @Override public boolean isPushedByFluid() { return false; }
    @Override public boolean checkSpawnObstruction(LevelReader level) { return level.isUnobstructed(this); }
    @Override public boolean isAlliedTo(Entity other) { return InfectedHumanEntity.isInfected(other) || super.isAlliedTo(other); }
    @Override public boolean canAttack(LivingEntity target) { return !InfectedHumanEntity.isInfected(target) && super.canAttack(target); }

    /** 물속에 있거나 물 위 배에 탄 사냥감 */
    public static boolean waterPrey(LivingEntity e) {
        return InfectedHumanEntity.isPrey(e) && (e.isInWater() || e.getVehicle() instanceof Boat);
    }

    @Override
    public void travel(Vec3 input) {
        if (this.isControlledByLocalInstance() && this.isInWater()) {
            if (!this.level().isClientSide) keepDepth();
            this.moveRelative(this.getSpeed() * speedPulse(), input);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
            if (this.getTarget() == null) this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.005, 0.0));
        } else super.travel(input);
    }

    @Override
    public void aiStep() {
        if (!amphibious() && !this.isInWater() && this.onGround() && this.verticalCollision) {               // 뭍에서 퍼덕임
            double fx = (this.random.nextFloat() * 2 - 1) * 0.05, fz = (this.random.nextFloat() * 2 - 1) * 0.05;
            if (waterDest != null) {                                                                         // 물 쪽으로 튀어 오름
                Vec3 d = Vec3.atBottomCenterOf(waterDest).subtract(this.position()).multiply(1, 0, 1);
                if (d.lengthSqr() > 1.0E-3) { d = d.normalize(); fx += d.x * 0.18; fz += d.z * 0.18; this.setYRot((float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90.0F); }
            }
            this.setDeltaMovement(this.getDeltaMovement().add(fx, 0.4, fz));
            this.setOnGround(false);
            this.hasImpulse = true;
            this.playSound(SoundEvents.GUARDIAN_FLOP, this.getSoundVolume(), this.getVoicePitch());
        }
        super.aiStep();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            aggroAO = aggroA; swimAO = swimA;
            aggroA += ((this.isAggressive() ? 1.0F : 0.0F) - aggroA) * 0.2F;
            Vec3 v = this.getDeltaMovement();
            swimA += (Mth.clamp((float) v.length() * 8.0F, 0.0F, 1.0F) - swimA) * 0.15F;
            landAO = landA;
            landA += ((this.isInWaterOrBubble() ? 0.0F : 1.0F) - landA) * 0.2F;
            if (this.isAlive()) clientEffects();
        } else {
            tickStrike();
            tickReturn();
            if (this.isInWaterOrBubble()) dryT = 0;
            else if (driesOut() && ++dryT > 100 && this.tickCount % 20 == 0) this.hurt(this.damageSources().dryOut(), 1.0F);
        }
    }

    /** 서버에서 호출: 순간 동작 i(0~3)를 모든 클라이언트에 재생 */
    protected void pulse(int i) { this.level().broadcastEntityEvent(this, (byte) (70 + i)); }

    @Override
    public void handleEntityEvent(byte id) {
        if (id >= 70 && id < 74) { fxStart[id - 70] = this.tickCount; onPulse(id - 70); }
        else super.handleEntityEvent(id);
    }

    /** 클라이언트: 순간 동작이 시작될 때 (입자 터뜨리기 등) */
    protected void onPulse(int i) {}
    /** 클라이언트: 살아 있는 동안 매 틱 (헤엄 거품, 포자 떨어짐 등) */
    protected void clientEffects() {}

    /** 앞으로 튀어 나감 (공격 동작과 함께) */
    protected void dashAt(LivingEntity t, double speed) {
        Vec3 d = t.position().add(0, t.getBbHeight() * 0.5, 0).subtract(this.position().add(0, this.getBbHeight() * 0.5, 0));
        if (d.lengthSqr() < 1.0E-4) return;
        this.setDeltaMovement(this.getDeltaMovement().scale(0.3).add(d.normalize().scale(speed)));
        this.hasImpulse = true;
    }

    /** 붙잡은 상대를 내 몸의 한 점(블록 단위 local 좌표: 앞, 위)에 상대 몸 가운데가 오도록 끌어당김 */
    protected void holdAt(LivingEntity prey, double fwd, double up, double pull) {
        Vec3 want = local(fwd, up, 0).subtract(0, prey.getBbHeight() * 0.5, 0);
        prey.setDeltaMovement(want.subtract(prey.position()).scale(pull));
        prey.hurtMarked = true;
    }

    /** 몸 기준 (앞 f, 위 u, 오른쪽 r) 블록 단위 위치 → 월드 좌표 */
    protected Vec3 local(double f, double u, double r) {
        float yr = (this.level().isClientSide ? this.yBodyRot : this.getYRot()) * Mth.DEG_TO_RAD;
        double fx_ = -Mth.sin(yr), fz = Mth.cos(yr);
        return new Vec3(this.getX() + fx_ * f - fz * r, this.getY() + u, this.getZ() + fz * f + fx_ * r);
    }

    /** 순간 동작 i 가 시작된 뒤 지난 틱 (부분 틱 포함). 한 번도 안 했으면 아주 큰 값 */
    public float getFxT(int i, float pt) { return Math.min(10000.0F, this.tickCount - fxStart[i] + Mth.clamp(pt, 0.0F, 1.0F)); }
    public float getLandAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0.0F, 1.0F), landAO, landA); }
    public float getAggroAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0.0F, 1.0F), aggroAO, aggroA); }
    public float getSwimAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0.0F, 1.0F), swimAO, swimA); }

    /** 자연 스폰: 평화로움이 아니고, 물속(위아래 모두 물)이며 해수면보다 minDepth 칸 이상 아래 */
    public static boolean checkWaterSpawn(int minDepth, ServerLevelAccessor level, BlockPos pos) {
        return level.getDifficulty() != Difficulty.PEACEFUL
                && level.getFluidState(pos).is(FluidTags.WATER) && level.getFluidState(pos.above()).is(FluidTags.WATER)
                && pos.getY() <= level.getSeaLevel() - minDepth;
    }
    public static boolean shallow(EntityType<? extends AquaticInfected> t, ServerLevelAccessor l, MobSpawnType r, BlockPos p, RandomSource rnd) { return checkWaterSpawn(2, l, p); }
    public static boolean deep(EntityType<? extends AquaticInfected> t, ServerLevelAccessor l, MobSpawnType r, BlockPos p, RandomSource rnd) { return checkWaterSpawn(12, l, p); }

    /** 이 근처 물속 빈 자리 하나 (소환용) */
    protected BlockPos waterSpot(int r) {
        for (int i = 0; i < 10; i++) {
            BlockPos p = this.blockPosition().offset(this.random.nextInt(r * 2 + 1) - r, this.random.nextInt(5) - 2, this.random.nextInt(r * 2 + 1) - r);
            if (this.level().getFluidState(p).is(FluidTags.WATER) && this.level().getFluidState(p.above()).is(FluidTags.WATER)) return p;
        }
        return null;
    }

    protected static boolean sameLevel(Entity a, Entity b) { return a.level() == b.level() && a.level() instanceof ServerLevel; }
}
