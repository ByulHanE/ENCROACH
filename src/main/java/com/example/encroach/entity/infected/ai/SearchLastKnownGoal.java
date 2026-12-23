package com.example.encroach.entity.infected.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * 상대를 놓치면 바로 포기하지 않고: 마지막으로 본 자리까지 가서 → 주위를 두리번거리며 잠깐 서성이다 → 그래도 없으면 돌아감.
 * (추격 중 상대 위치를 계속 기억해 둠)
 */
public class SearchLastKnownGoal extends Goal {
    private final PathfinderMob mob;
    private BlockPos lastKnown;
    private long lostAt = -1;
    private int lookTimer, phase;
    private static final int GIVE_UP = 300;          // 15초

    public SearchLastKnownGoal(PathfinderMob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    /** 매 틱 몹 쪽에서 부름: 상대가 보이면 위치를 기억, 상대가 사라진 순간을 기록 */
    public void track() {
        LivingEntity t = mob.getTarget();
        if (t != null && t.isAlive()) {
            if (mob.getSensing().hasLineOfSight(t)) lastKnown = t.blockPosition();
            lostAt = -1;
        } else if (lastKnown != null && lostAt < 0) {
            lostAt = mob.level().getGameTime();
        }
    }

    /** 2-4 G: 찾기 시간 = search_seconds(8초) × 잠식 단계 기억 배율 (공통 AI 를 끄면 예전 15초) */
    private long giveUp() {
        return com.example.encroach.AiConfig.ENABLED.get()
                ? (long) (com.example.encroach.ai.MobAi.searchSeconds(mob) * 20 * com.example.encroach.ai.EncroachAi.memoryMul()) : GIVE_UP;
    }

    @Override
    public boolean canUse() {
        var d = com.example.encroach.ai.EncroachAi.peek(mob);
        if (d != null && (d.siegeTarget != null || d.pile != null)) return false;          // 포위 대기 · 몸 쌓기 중엔 공통 AI 가 움직임
        return mob.getTarget() == null && lastKnown != null && lostAt >= 0 && mob.level().getGameTime() - lostAt < giveUp();
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public void start() {
        phase = 0;
        mob.getNavigation().moveTo(lastKnown.getX() + 0.5, lastKnown.getY(), lastKnown.getZ() + 0.5, 1.1);
    }

    @Override
    public void stop() {
        lastKnown = null; lostAt = -1;
        mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (phase == 0) {
            if (mob.getNavigation().isDone() || mob.blockPosition().distSqr(lastKnown) < 4) { phase = 1; lookTimer = 0; }
            return;
        }
        // 도착: 두리번거리며 근처를 조금씩 서성임
        if (--lookTimer <= 0) {
            lookTimer = 25 + mob.getRandom().nextInt(25);
            double a = mob.getRandom().nextDouble() * Math.PI * 2;
            mob.getLookControl().setLookAt(mob.getX() + Math.cos(a) * 6, mob.getEyeY() + mob.getRandom().nextGaussian(), mob.getZ() + Math.sin(a) * 6);
            if (mob.getRandom().nextInt(3) == 0)
                mob.getNavigation().moveTo(lastKnown.getX() + mob.getRandom().nextInt(9) - 4, lastKnown.getY(), lastKnown.getZ() + mob.getRandom().nextInt(9) - 4, 0.8);
        }
    }
}
