package com.example.encroach.entity.blackdivision;

import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/** 경호원: 표적이 없을 때 웨지 곁(6블록 안)을 지킴 */
public class BdFollowLeaderGoal extends Goal {
    private final BlackDivisionNpc mob;
    private BlackDivisionNpc leader;
    private int recheck;

    public BdFollowLeaderGoal(BlackDivisionNpc mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (mob.getTarget() != null || mob.isCorpse()) return false;
        if (--recheck <= 0) { leader = BdSquad.leader(mob); recheck = 40; }
        return leader != null && !leader.isCorpse() && mob.distanceToSqr(leader) > 36;
    }

    @Override
    public boolean canContinueToUse() {
        return mob.getTarget() == null && leader != null && !leader.isCorpse() && mob.distanceToSqr(leader) > 9;
    }

    @Override
    public void tick() {
        if (mob.tickCount % 10 == 0) mob.getNavigation().moveTo(leader, 1.0);
    }

    @Override
    public void stop() { mob.getNavigation().stop(); }
}
