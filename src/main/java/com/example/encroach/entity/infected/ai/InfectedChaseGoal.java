package com.example.encroach.entity.infected.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * 감염체 공통 추격·근접 공격 AI (좀비 기본 공격 AI 대신).
 *  - 멀든 가깝든 같은 속도로 달려와 그대로 덮침 (가까이 와서 갑자기 느려지지 않음)
 *  - 같은 상대를 여러 마리가 쫓으면 정면으로 줄지어 오지 않고 양옆으로 벌려 둘러쌈
 *  - 상대가 시야에서 사라지면 마지막으로 본 자리까지 가서 두리번거림 (SearchLastKnownGoal 과 함께)
 *  - 길이 막혀 못 가면 잠시 뒤 다른 길을 다시 찾음
 */
public class InfectedChaseGoal extends Goal {
    /** 몹별 추격 덧붙임 (4단계 감염 크리퍼: 맥동 뒤 대기 · 옆으로 돌아 들어가기 · 벽 붙기) */
    public interface Hooks {
        /** true 면 이번 틱 추격하지 않음 (제자리) */
        default boolean chaseHold() { return false; }
        /** 대상 대신 먼저 갈 자리 (null = 대상 쪽 그대로) */
        default Vec3 chaseWaypoint(LivingEntity t, double d) { return null; }
    }
    protected final PathfinderMob mob;
    private final double runSpeed, walkSpeed, stalkSpeed;
    private final double runDist, stalkDist;
    private int repath, attackCooldown, stuckTicks;
    private Vec3 lastPos = Vec3.ZERO;
    private LivingEntity strikeTarget;
    private int strikeIn;

    public InfectedChaseGoal(PathfinderMob mob, double runSpeed, double walkSpeed, double stalkSpeed, double runDist, double stalkDist) {
        this.mob = mob;
        this.runSpeed = runSpeed; this.walkSpeed = walkSpeed; this.stalkSpeed = stalkSpeed;
        this.runDist = runDist; this.stalkDist = stalkDist;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    /** 기본값: 12칸 밖이면 달림, 4칸 안이면 걸음 */
    public InfectedChaseGoal(PathfinderMob mob) { this(mob, 1.45, 1.05, 0.8, 12.0, 4.0); }

    @Override
    public boolean canUse() {
        LivingEntity t = mob.getTarget();
        return t != null && t.isAlive() && mob.canAttack(t);
    }

    @Override
    public boolean canContinueToUse() { return canUse(); }

    @Override
    public void start() {
        mob.setAggressive(true);
        repath = 0;
    }

    @Override
    public void stop() {
        this.strikeTarget = null;
        mob.setAggressive(false);
        mob.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() { return true; }

    /** 지금 거리에서 낼 속도 배율 — 가까워져도 속도를 줄이지 않고 그대로 달려들어 덮침 (예전엔 가까이 오면 걸음으로 바뀌었음) */
    protected double speedFor(double d) {
        if (d < 2.2) return runSpeed * 1.05;                                      // 코앞: 덤벼듦
        return runSpeed;
    }

    @Override
    public void tick() {
        this.tickStrike();
        LivingEntity t = mob.getTarget();
        if (t == null) return;
        if (com.example.encroach.ai.EncroachAi.frozen(mob)) return;                     // 2-4 L 경직 · 몸 쌓기
        if (mob instanceof Hooks hk && hk.chaseHold()) { mob.getNavigation().stop(); mob.getLookControl().setLookAt(t, 30.0F, 30.0F); return; }
        double d = mob.distanceTo(t);
        boolean token = d > 3.5 || com.example.encroach.ai.AiGroup.meleeToken(mob, t);   // 2-4 E 공격 토큰 (없으면 2~3칸 밖에서 맴돎)
        boolean sees = mob.getSensing().hasLineOfSight(t);
        mob.getLookControl().setLookAt(t, 30.0F, 30.0F);
        double speed = speedFor(d);

        if (!token) {
            if (--repath <= 0) {
                repath = 6 + mob.getRandom().nextInt(4);
                Vec3 slot = com.example.encroach.ai.AiGroup.slot(mob, t, 2.6);
                if (slot == null) {                                                          // 포위 전 단계: 정면 2.6칸 밖에서 으르렁거리며 맴돎
                    Vec3 back = mob.position().subtract(t.position()).multiply(1, 0, 1);
                    back = back.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : back.normalize();
                    slot = t.position().add(back.scale(2.6));
                }
                mob.getNavigation().moveTo(slot.x, slot.y, slot.z, speed * 0.7);
            }
        } else if (d < 4.0 && sees && Math.abs(t.getY() - mob.getY()) < 1.5) {
            // 가까우면 길찾기(목표 지점에 닿을 때마다 잠깐 멈칫함) 대신 상대에게 곧장 달려듦 → 끝까지 같은 속도
            mob.getNavigation().stop();
            mob.getMoveControl().setWantedPosition(t.getX(), t.getY(), t.getZ(), speed);
            repath = 0;
        } else if (--repath <= 0) {
            repath = 4 + mob.getRandom().nextInt(4) + (d > 24 ? 10 : 0);
            Vec3 goal = t.position();
            Vec3 wp = mob instanceof Hooks hk ? hk.chaseWaypoint(t, d) : null;
            if (wp != null) goal = wp;
            Vec3 aiSlot = wp == null && com.example.encroach.AiConfig.ENABLED.get() && d < 14.0 ? com.example.encroach.ai.AiGroup.slot(mob, t, 1.2) : null;   // 2-4 E 포위 자리
            if (aiSlot != null) goal = aiSlot;
            // 둘러싸기: 같은 상대를 쫓는 동료가 있으면 내 자리(id 로 정한 각도)로 벌려서 접근
            int allies = mob.level().getEntitiesOfClass(PathfinderMob.class, mob.getBoundingBox().inflate(16.0),
                    e -> e != mob && e.getTarget() == t).size();
            if (wp == null && aiSlot == null && allies > 0 && d > 6.0 && d < 14.0) {
                Vec3 toMe = mob.position().subtract(t.position()).multiply(1, 0, 1).normalize();
                double spread = ((mob.getId() * 37) % 5 - 2) * 0.55;                // -1.1 ~ +1.1 rad
                double cs = Math.cos(spread), sn = Math.sin(spread);
                Vec3 dir = new Vec3(toMe.x * cs - toMe.z * sn, 0, toMe.x * sn + toMe.z * cs);
                goal = t.position().add(dir.scale(Math.min(3.0, d * 0.35)));
            }
            boolean ok = mob.getNavigation().moveTo(goal.x, goal.y, goal.z, speed);
            if (!ok) mob.getNavigation().moveTo(t, speed);
        } else {
            mob.getNavigation().setSpeedModifier(speed);
        }

        // 막혔는지 확인: 1초 동안 거의 안 움직였으면 길을 새로 찾고, 앞이 1칸 턱이면 뛰어오름
        if (mob.tickCount % 20 == 0) {
            if (mob.position().distanceToSqr(lastPos) < 0.04 && d > 2.5) {
                stuckTicks++;
                repath = 0;
                if (mob.horizontalCollision && mob.onGround()) mob.getJumpControl().jump();
            } else stuckTicks = 0;
            lastPos = mob.position();
        }

        if (attackCooldown > 0) attackCooldown--;
        if (token && sees && attackCooldown <= 0 && mob.isWithinMeleeAttackRange(t)) {
            attackCooldown = (int) Math.round(attackInterval() * com.example.encroach.ai.EncroachAi.cooldownMul(mob));   // 2-4 K · L
            mob.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            if (this.hitDelay() <= 0) {
                this.mob.doHurtTarget(t);
            } else {
                this.strikeTarget = t;
                this.strikeIn = this.hitDelay();
            }
        }
    }

    protected int attackInterval() { return 20; }

    /** 팔을 휘두르기 시작한 뒤 피해가 들어가기까지의 틱. 0이면 바로 들어감. */
    protected int hitDelay() {
        return 0;
    }

    /** hitDelay 가 지난 순간, 팔이 대상에 닿는지. */
    protected boolean strikeLands(LivingEntity t) {
        return this.mob.isWithinMeleeAttackRange(t);
    }

    private void tickStrike() {
        LivingEntity t = this.strikeTarget;
        if (t == null) {
            return;
        }
        if (com.example.encroach.ai.EncroachAi.frozen(this.mob)) {
            this.strikeTarget = null;
        } else if (--this.strikeIn <= 0) {
            this.strikeTarget = null;
            if (t.isAlive() && this.mob.canAttack(t) && this.strikeLands(t) && this.mob.getSensing().hasLineOfSight(t)) {
                this.mob.doHurtTarget(t);
            }
        }
    }
}
