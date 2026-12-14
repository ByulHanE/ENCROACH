package com.example.encroach.entity.infected.land;

import com.example.encroach.entity.infected.InfectedHumanEntity;
import com.example.encroach.entity.infected.ai.InvestigateNoiseGoal;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * 지상 감염체 6차 공용 바탕 (담즙 짐꾼, 가시털 유충).
 *  - 공격은 '동작 → 모델에서 잰 순간·자리에서 판정' (바다 감염체와 같은 방식). 예비 동작(windup) 동안 쫓기를 멈춤
 *  - 사망: 옆으로 쓰러지지 않고 모델이 자기 사망 동작 (SeaRenderer), deathTicks() 뒤 사라짐
 *  - 감염체끼리 같은 편, 총소리를 들으면 가 봄
 */
public abstract class LandInfected extends Monster {
    private float aggroA, aggroAO;
    private final int[] fxStart = {-10000, -10000, -10000, -10000, -10000, -10000, -10000, -10000};
    protected int strikeT = -1, strikeCd;
    protected LivingEntity strikeTarget;

    protected LandInfected(EntityType<? extends Monster> type, Level level) { super(type, level); }

    protected void stats(double health, double damage, double speed) {
        var h = this.getAttribute(Attributes.MAX_HEALTH); if (h != null) { h.setBaseValue(health); this.setHealth((float) health); }
        var d = this.getAttribute(Attributes.ATTACK_DAMAGE); if (d != null) d.setBaseValue(damage);
        var s = this.getAttribute(Attributes.MOVEMENT_SPEED); if (s != null) s.setBaseValue(speed);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new StrikeGoal(this, 1.15));
        this.goalSelector.addGoal(5, new InvestigateNoiseGoal(this));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false, InfectedHumanEntity::isPrey));
    }

    // ---------------------------------------------------------------- 공격 동작
    /** 이 거리(몸 중심끼리) 안이면 동작 시작 */
    protected double strikeStart() { return 2.0; }
    /** 동작 시작부터 판정까지 틱 */
    protected int strikeWindup() { return 8; }
    /** 판정 뒤 동작이 끝날 때까지 틱 (그동안 멈춤) */
    protected int strikeRecover() { return 8; }
    protected int strikeCooldown() { return 20; }
    /** 동작 시작 (fx 재생 등) */
    protected void beginStrike(LivingEntity t) {}
    /** 판정 순간 */
    protected void strikeImpact(LivingEntity t) {}
    /** 동작 중 매 틱 (예비 동작 연출) */
    protected void strikeTick(LivingEntity t, int tick) {}

    public boolean striking() { return strikeT >= 0; }
    /** 2-4 L 헤드샷 경직: 진행 중인 공격 취소 (재사용 대기는 이미 소모) */
    public void cancelStrike() { strikeT = -1; strikeTarget = null; strikeHold = 0; }
    /** 2-4 L 팔 맞음: 이번 공격 예비 동작 + 틱 (판정 전에 멈춰 기다림) */
    protected int strikeHold;

    private void tickStrike() {
        if (strikeCd > 0) strikeCd--;
        if (strikeT < 0) return;
        if (strikeHold > 0 && strikeT == strikeWindup() - 1) { strikeHold--; strikeTick(strikeTarget, strikeT); return; }
        strikeT++;
        LivingEntity t = strikeTarget;
        if (t != null && t.isAlive() && strikeT <= strikeWindup()) this.getLookControl().setLookAt(t, 30, 30);
        strikeTick(t, strikeT);
        if (strikeT == strikeWindup()) strikeImpact(t);
        if (strikeT > strikeWindup() + strikeRecover()) { strikeT = -1; strikeTarget = null; }
    }

    public static class StrikeGoal extends Goal {
        private final LandInfected mob; private final double speed; private int repath;
        public StrikeGoal(LandInfected mob, double speed) { this.mob = mob; this.speed = speed; this.setFlags(java.util.EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() { LivingEntity t = mob.getTarget(); return t != null && t.isAlive(); }
        @Override public boolean canContinueToUse() { return canUse(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void stop() { mob.getNavigation().stop(); }
        @Override public void tick() {
            LivingEntity t = mob.getTarget();
            if (t == null) return;
            if (mob.striking()) { mob.getNavigation().stop(); return; }
            if (com.example.encroach.ai.EncroachAi.frozen(mob)) return;                 // 2-4 L 경직 · 몸 쌓기
            mob.getLookControl().setLookAt(t, 30, 30);
            double d = mob.distanceTo(t);
            boolean token = d >= mob.strikeStart() + 1.5 || com.example.encroach.ai.AiGroup.meleeToken(mob, t);   // 2-4 E 공격 토큰
            if (--repath <= 0) {
                repath = 4 + mob.getRandom().nextInt(4);
                Vec3 slot = com.example.encroach.ai.AiGroup.slot(mob, t, token ? mob.strikeStart() * 0.8 : mob.strikeStart() + 1.5);   // 포위 자리 (토큰 없으면 2~3칸 밖)
                if (slot == null && !token) {                                                // 토큰 없음 · 포위 전 단계: 정면 2~3칸 밖에서 맴돎
                    Vec3 back = mob.position().subtract(t.position()).multiply(1, 0, 1);
                    slot = t.position().add((back.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : back.normalize()).scale(mob.strikeStart() + 1.5));
                }
                if (slot == null || !mob.getNavigation().moveTo(slot.x, slot.y, slot.z, speed)) mob.getNavigation().moveTo(t, speed);
            }
            if (token && mob.strikeCd <= 0 && d < mob.strikeStart() && mob.hasLineOfSight(t)) {
                mob.strikeT = 0; mob.strikeTarget = t;
                mob.strikeCd = (int) Math.round(mob.strikeCooldown() * com.example.encroach.ai.EncroachAi.cooldownMul(mob));   // 2-4 K · L
                mob.strikeHold = com.example.encroach.ai.EncroachAi.windupExtra(mob);
                mob.getNavigation().stop();
                mob.beginStrike(t);
            }
        }
    }

    // ---------------------------------------------------------------- 사망 모션
    protected int deathTicks() { return 30; }
    @Override
    protected void tickDeath() {
        ++this.deathTime;
        if (this.deathTime >= deathTicks() && !this.level().isClientSide() && !this.isRemoved()) {
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.remove(Entity.RemovalReason.KILLED);
        }
    }
    public float getDeathAnim(float pt) { return this.deathTime <= 0 ? 0 : Mth.clamp((this.deathTime + Mth.clamp(pt, 0, 1)) / deathTicks(), 0, 1); }

    // ---------------------------------------------------------------- 틱 · 연출 신호
    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) { aggroAO = aggroA; aggroA += ((this.isAggressive() ? 1.0F : 0.0F) - aggroA) * 0.2F; }
        else if (this.isAlive()) tickStrike();
    }

    protected void pulse(int i) { this.level().broadcastEntityEvent(this, (byte) (70 + i)); }
    @Override
    public void handleEntityEvent(byte id) {
        if (id >= 70 && id < 78) fxStart[id - 70] = this.tickCount;
        else super.handleEntityEvent(id);
    }
    public float getFxT(int i, float pt) { return Math.min(10000.0F, this.tickCount - fxStart[i] + Mth.clamp(pt, 0, 1)); }
    public float getAggroAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0, 1), aggroAO, aggroA); }

    /** 몸 기준 (앞 f, 위 u, 오른쪽 r) 블록 단위 → 월드 */
    protected Vec3 local(double f, double u, double r) {
        float yr = (this.level().isClientSide ? this.yBodyRot : this.getYRot()) * Mth.DEG_TO_RAD;
        double fx = -Mth.sin(yr), fz = Mth.cos(yr);
        return new Vec3(this.getX() + fx * f - fz * r, this.getY() + u, this.getZ() + fz * f + fx * r);
    }
    protected Vec3 forward() { float yr = this.getYRot() * Mth.DEG_TO_RAD; return new Vec3(-Mth.sin(yr), 0, Mth.cos(yr)); }

    protected void blood(Vec3 at, int n, double spread) {
        if (this.level() instanceof ServerLevel sl)
            sl.sendParticles(new DustParticleOptions(new Vector3f(0.45F, 0.02F, 0.05F), 1.3F), at.x, at.y, at.z, n, spread, spread, spread, 0.0);
    }

    @Override public boolean isAlliedTo(Entity other) { return InfectedHumanEntity.isInfected(other) || super.isAlliedTo(other); }
    @Override public boolean canAttack(LivingEntity t) { return !InfectedHumanEntity.isInfected(t) && super.canAttack(t); }
}
