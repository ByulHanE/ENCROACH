package com.example.encroach.entity.infected;

import com.example.encroach.effect.MyceliumEffect;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;

/**
 * 감염 크리퍼 (새퍼): 감염된 채 죽은 크리퍼가 되살아난 것 (잠식 2단계부터 자연 스폰).
 * 배에 부풀어 오른 살 주머니를 달고 다가와, 가까워지면 주머니가 부풀며 맥동하다가 터짐.
 * 터질 때 블록은 부수지 않지만 주변 생물에게 피해를 주고 균사(감염)를 두 단계 쌓음.
 * 터지기 전에 죽여도 주머니가 터지며 가까이 있던 생물에게 감염을 한 단계 퍼뜨림.
 */
public class InfectedCreeperEntity extends InfectedHumanEntity implements com.example.encroach.entity.infected.ai.InfectedChaseGoal.Hooks {
    private static final EntityDataAccessor<Integer> SWELL_DIR = SynchedEntityData.defineId(InfectedCreeperEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FUSE_LEN = SynchedEntityData.defineId(InfectedCreeperEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> PRESS = SynchedEntityData.defineId(InfectedCreeperEntity.class, EntityDataSerializers.BOOLEAN);
    public static final int FUSE = 30;
    private int swell, swellO;
    private float pressA, pressAO;
    // 4단계 AI: 맥동 취소 뒤 대기 · 벽 붙어 터지기(WALL_PRESS) · 옆으로 돌아 들어가기
    private int retryT, pressT = -1, flankSide;
    private boolean wallFuse;
    private net.minecraft.core.BlockPos pressWall;
    private net.minecraft.world.phys.Vec3 flankAt; private int flankT;

    public InfectedCreeperEntity(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
        this.xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return InfectedHumanEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 22.0)
                .add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.ATTACK_DAMAGE, 0.0)
                .add(Attributes.ARMOR, 0.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SWELL_DIR, -1);
        builder.define(FUSE_LEN, FUSE);
        builder.define(PRESS, false);
    }

    /** 0 ~ 1: 주머니가 얼마나 부풀었나 (모델 애니메이션용) */
    public float getSwell(float partialTick) {
        return Mth.lerp(Mth.clamp(partialTick, 0.0F, 1.0F), (float) swellO, (float) swell) / (float) Math.max(1, fuseLen() - 2);
    }
    private int fuseLen() { return Math.max(4, this.entityData.get(FUSE_LEN)); }
    /** 0 ~ 1: 벽에 몸을 문대는 동작 (Q-028 WALL_PRESS, 모델용) */
    public float getPress(float partialTick) { return Mth.lerp(Mth.clamp(partialTick, 0.0F, 1.0F), pressAO, pressA); }
    private boolean ai() { return com.example.encroach.AiConfig.ENABLED.get(); }

    /** 근접 공격 대신 점화 (대기 중이 아니면) */
    @Override
    public boolean doHurtTarget(Entity target) {
        if (!ai() || retryT <= 0) this.entityData.set(SWELL_DIR, 1);
        return false;
    }

    @Override
    public void tick() {
        if (this.isAlive()) {
            swellO = swell; pressAO = pressA;
            pressA += ((this.entityData.get(PRESS) ? 1.0F : 0.0F) - pressA) * 0.3F;
            if (!this.level().isClientSide) {
                LivingEntity t = this.getTarget();
                if (ai()) serverAi(t);
                else if (t == null || !t.isAlive() || this.distanceToSqr(t) > 36.0) this.entityData.set(SWELL_DIR, -1);
                else if (this.distanceToSqr(t) < 7.0) this.entityData.set(SWELL_DIR, 1);
            }
            int dir = this.entityData.get(SWELL_DIR);
            if (dir > 0 && swell == 0) this.playSound(SoundEvents.CREEPER_PRIMED, 1.0F, wallFuse ? 0.8F : 0.6F);
            if (dir > 0 && wallFuse && swell % 5 == 0 && !this.level().isClientSide) this.playSound(SoundEvents.WARDEN_HEARTBEAT, 1.4F, 1.4F);   // 빠른 심장박동
            swell = Mth.clamp(swell + dir, 0, fuseLen());
            if (swell >= fuseLen() && !this.level().isClientSide) {
                if (wallFuse) wallBurst(); else burst(3.0F, 2, 5.0);
                return;
            }
        }
        super.tick();
    }

    // ================================================================ 4단계 AI (2-4 공통 위 '감염 크리퍼 AI 상세')
    private void serverAi(LivingEntity t) {
        this.entityData.set(FUSE_LEN, wallFuse ? com.example.encroach.AiConfig.CR_WALL_FUSE.get() : com.example.encroach.AiConfig.CR_FUSE.get());
        if (retryT > 0) retryT--;
        if (pressT >= 0) { tickPress(t); return; }
        int dir = this.entityData.get(SWELL_DIR);
        if (t == null || !t.isAlive()) { if (dir > 0 && !wallFuse) this.entityData.set(SWELL_DIR, -1); return; }
        double d = this.distanceTo(t);
        if (wallFuse) return;                                                                // 벽 쪽 맥동은 끝까지
        if (dir > 0 && d > com.example.encroach.AiConfig.CR_CANCEL.get()) {                 // 예비 중 5칸 밖 → 맥동 멈추고 2초 대기
            this.entityData.set(SWELL_DIR, -1); retryT = com.example.encroach.AiConfig.CR_RETRY.get();
            note("대상이 멀어짐 — 맥동 멈춤");
            return;
        }
        if (dir <= 0 && retryT <= 0 && d <= com.example.encroach.AiConfig.CR_FUSE_RANGE.get() && this.hasLineOfSight(t)) {
            this.entityData.set(SWELL_DIR, 1); note("맥동");
            return;
        }
        if (dir <= 0 && retryT <= 0 && this.tickCount % 10 == 0 && wallPressAllowed()) tryWallPress(t);
    }
    private void note(String why) { var md = com.example.encroach.ai.EncroachAi.peek(this); if (md != null) md.pendingReason = why; }

    /** Q-028: 호드(습격 웨이브) · 레드 문 이벤트 중에만 */
    private boolean wallPressAllowed() {
        if (!com.example.encroach.AiConfig.CR_WALL.get()) return false;
        if (com.example.encroach.core.RedMoon.active()) return true;
        return this.level() instanceof ServerLevel sl && sl.isRaided(this.blockPosition());
    }
    /** 대상이 벽(두께 1~2) 너머 4칸 안 + 닿는 길 없음 → 벽에 붙어 문댐 */
    private void tryWallPress(LivingEntity t) {
        if (this.distanceTo(t) > com.example.encroach.AiConfig.CR_WALL_RANGE.get() || this.hasLineOfSight(t)) return;
        var path = this.getNavigation().createPath(t, 0);
        if (path != null && path.canReach()) return;
        net.minecraft.world.phys.Vec3 a = this.position().add(0, 0.5, 0), b = t.position().add(0, 0.5, 0);
        net.minecraft.world.phys.Vec3 dir = b.subtract(a).multiply(1, 0, 1).normalize();
        int solid = 0; net.minecraft.core.BlockPos first = null;
        for (double s = 0.5; s <= a.distanceTo(b); s += 0.5) {
            net.minecraft.core.BlockPos p = net.minecraft.core.BlockPos.containing(a.add(dir.scale(s)));
            if (!this.level().getBlockState(p).getCollisionShape(this.level(), p).isEmpty()) { if (first == null) first = p; solid++; }
        }
        int cells = (solid + 1) / 2;
        if (first == null || cells < 1 || cells > com.example.encroach.AiConfig.CR_WALL_THICK.get()) return;
        pressWall = first; pressT = 0; this.entityData.set(PRESS, true);
        this.getNavigation().moveTo(first.getX() + 0.5 - dir.x * 0.7, this.getY(), first.getZ() + 0.5 - dir.z * 0.7, 1.0);
        note("WALL_PRESS — 벽에 몸을 붙임");
    }
    private void tickPress(LivingEntity t) {
        pressT++;
        if (pressWall != null) this.getLookControl().setLookAt(pressWall.getX() + 0.5, pressWall.getY() + 0.5, pressWall.getZ() + 0.5);
        if (pressT % 4 == 0) this.playSound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 0.35F, 1.5F);     // 앞발로 벽을 긁음
        if (pressT >= com.example.encroach.AiConfig.CR_WALL_TICKS.get()) {
            pressT = -1; this.entityData.set(PRESS, false);
            wallFuse = true; swell = 0;
            this.entityData.set(FUSE_LEN, com.example.encroach.AiConfig.CR_WALL_FUSE.get());
            this.entityData.set(SWELL_DIR, 1);
            this.getNavigation().stop();
            note("벽 쪽으로 부풀어 맥동");
        }
    }
    /** 벽 쪽 터짐: 블록 파괴 설정은 그대로(기본 꺼짐) · 벽 너머 3칸 안 대상에게 피해 ×0.6 */
    private void wallBurst() {
        if (!(this.level() instanceof ServerLevel sl)) return;
        net.minecraft.world.phys.Vec3 c = pressWall != null ? net.minecraft.world.phys.Vec3.atCenterOf(pressWall) : this.position();
        float dmg = (float) (com.example.encroach.AiConfig.CR_WALL_DMG.get() * com.example.encroach.AiConfig.CR_WALL_MUL.get());
        double r = com.example.encroach.AiConfig.CR_WALL_RADIUS.get();
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(c, c).inflate(r + 1), e -> e != this && InfectedHumanEntity.isPrey(e))) {
            double dd = e.position().distanceTo(c);
            if (dd > r) continue;
            e.hurt(this.damageSources().explosion(this, this), (float) (dmg * (1.0 - 0.5 * dd / r)));
            MyceliumEffect.stack(e);
        }
        burst(3.0F, 2, 5.0);
    }

    // ---- 추격 덧붙임 (InfectedChaseGoal.Hooks)
    @Override public boolean chaseHold() { return ai() && (retryT > 0 || pressT >= 0 || wallFuse || this.entityData.get(SWELL_DIR) > 0); }
    @Override public net.minecraft.world.phys.Vec3 chaseWaypoint(LivingEntity t, double d) {
        if (!ai()) return null;
        // 무리: 다른 감염체가 대상과 붙어 싸우는 중이면 그 싸움 쪽으로 (같은 편 무해 → 살점 많이 남김)
        double jr = com.example.encroach.AiConfig.CR_JOIN.get();
        if (d > 6 && jr > 0) {
            for (net.minecraft.world.entity.Mob o : this.level().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, t.getBoundingBox().inflate(3),
                    o -> o != this && o.isAlive() && com.example.encroach.ai.EncroachAi.infected(o) && o.getTarget() == t))
                if (o.distanceTo(this) <= jr) return o.position();
        }
        // Q-027: 대상이 정면을 보고 있으면 옆으로 돌아 들어감 (대상 시야 밖 경로 비용 −30%: 옆길이 곧은 길의 1/0.7 배 안이면 옆길)
        if (d < 5 || d > 20) { flankAt = null; return null; }
        net.minecraft.world.phys.Vec3 look = t.getLookAngle().multiply(1, 0, 1), to = this.position().subtract(t.position()).multiply(1, 0, 1);
        if (look.lengthSqr() < 1e-4 || to.lengthSqr() < 1e-4) return null;
        boolean facing = look.normalize().dot(to.normalize()) > Math.cos(Math.toRadians(com.example.encroach.AiConfig.CR_FLANK_COS.get()));
        if (!facing) { flankAt = null; return null; }
        if (flankAt == null || ++flankT > 60 || flankAt.distanceTo(this.position()) < 1.5) {
            flankT = 0;
            net.minecraft.world.phys.Vec3 n = to.normalize(), side = new net.minecraft.world.phys.Vec3(-n.z, 0, n.x);
            if (flankSide == 0) flankSide = this.random.nextBoolean() ? 1 : -1;
            net.minecraft.world.phys.Vec3 p = t.position().add(side.scale(flankSide * Math.min(6, d * 0.6))).add(n.scale(-1.0));
            double around = this.position().distanceTo(p) + p.distanceTo(t.position());
            if (around > d / Math.max(0.05, 1 - com.example.encroach.AiConfig.CR_FLANK.get())) { flankAt = null; return null; }
            flankAt = p;
            note("정면 — 옆으로 돌아 들어감");
        }
        return flankAt;
    }

    private void burst(float power, int stacks, double radius) {
        Level level = this.level();
        this.dead = true;
        level.explode(this, this.getX(), this.getY() + 0.6, this.getZ(), power, Level.ExplosionInteraction.NONE);
        spores(stacks, radius);
        if (level instanceof ServerLevel sl && this.random.nextFloat() < 0.7F) {   // 70% 확률로 살점 1~3개를 흩뿌림 (+ 감염체 무리 한가운데면 2마리마다 1개 더)
            int allies = ai() ? sl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, this.getBoundingBox().inflate(4), o -> o != this && o.isAlive() && com.example.encroach.ai.EncroachAi.infected(o)).size() : 0;
            FleshChunkEntity.scatter(sl, this.position(), 1 + this.random.nextInt(3) + Math.min(com.example.encroach.AiConfig.CR_CHUNK_BONUS.get(), allies / 2));
        }
        this.discard();
    }

    private void spores(int stacks, double radius) {
        if (!(this.level() instanceof ServerLevel sl)) return;
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(radius),
                e -> e != this && InfectedHumanEntity.isPrey(e))) {
            MyceliumEffect.inhale(e, stacks);                                            // 포자 = 숨으로 (방독면이 막음 · 12/11)
        }
        sl.sendParticles(new DustParticleOptions(new Vector3f(0.55F, 0.05F, 0.08F), 2.0F),
                this.getX(), this.getY() + 0.8, this.getZ(), 80, radius * 0.4, 0.6, radius * 0.4, 0.05);
        sl.sendParticles(new DustParticleOptions(new Vector3f(0.75F, 0.72F, 0.25F), 1.4F),
                this.getX(), this.getY() + 0.8, this.getZ(), 40, radius * 0.35, 0.5, radius * 0.35, 0.03);
    }

    @Override
    public void die(DamageSource source) {
        if (!this.level().isClientSide && !this.dead) {
            spores(1, 3.0);                         // 죽어도 주머니가 터지며 포자를 뿌림
            this.playSound(SoundEvents.SLIME_SQUISH, 1.2F, 0.5F);
        }
        super.die(source);
    }

    @Override
    protected boolean shouldDropHeadCrawler() {
        return false;
    }

    @Override protected SoundEvent getAmbientSound() { return null; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.CREEPER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.CREEPER_DEATH; }
    @Override public float getVoicePitch() { return 0.7F; }
}
