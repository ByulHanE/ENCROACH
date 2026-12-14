package com.example.encroach.entity.infected.ai;

import com.example.encroach.EncroachConfig;
import com.example.encroach.core.NoiseEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/** 기억해 둔 소리 위치로 걸어간다. 싸울 상대가 생기면 그쪽 행동에 자리를 내준다. */
public class InvestigateNoiseGoal extends Goal {
    private final PathfinderMob mob;
    private BlockPos target;
    private int repath;

    public InvestigateNoiseGoal(PathfinderMob mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    private boolean readNoise() {
        CompoundTag d = mob.getPersistentData();
        if (!d.contains(NoiseEvents.KEY_UNTIL)) return false;
        if (mob.level().getGameTime() > d.getLong(NoiseEvents.KEY_UNTIL)) {
            d.remove(NoiseEvents.KEY_POS);
            d.remove(NoiseEvents.KEY_UNTIL);
            return false;
        }
        target = BlockPos.of(d.getLong(NoiseEvents.KEY_POS));
        return true;
    }

    private int lookAround;                                                                // 2-4 A 조사: 도착 후 4초 두리번

    @Override
    public boolean canUse() {
        return mob.getTarget() == null && readNoise() && !arrived();
    }

    @Override
    public boolean canContinueToUse() {
        if (mob.getTarget() != null || !readNoise()) return false;
        if (arrived()) {
            if (lookAround == 0) lookAround = 80;
            return --lookAround > 0;
        }
        return true;
    }

    @Override
    public void start() {
        repath = 0; lookAround = 0;
    }

    @Override
    public void tick() {
        if (lookAround > 0) {                                                              // 도착: 제자리에서 두리번
            mob.getNavigation().stop();
            if (lookAround % 20 == 0) mob.getLookControl().setLookAt(mob.getX() + mob.getRandom().nextGaussian() * 4, mob.getEyeY(), mob.getZ() + mob.getRandom().nextGaussian() * 4);
            return;
        }
        // 새 총소리가 나면 목표가 바뀌므로 주기적으로 경로를 다시 잡는다
        if (--repath <= 0) {
            repath = 20;
            mob.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, EncroachConfig.NOISE_SPEED.get());
        }
        mob.getLookControl().setLookAt(target.getX() + 0.5, target.getY() + 1.0, target.getZ() + 0.5);
    }

    @Override
    public void stop() {
        mob.getNavigation().stop();
        if (arrived()) {   // 도착하면 기억을 지운다(그 자리를 두리번거리는 건 원래 AI 가 함)
            mob.getPersistentData().remove(NoiseEvents.KEY_POS);
            mob.getPersistentData().remove(NoiseEvents.KEY_UNTIL);
        }
    }

    private boolean arrived() {
        return target != null && mob.blockPosition().closerThan(target, 3.0);
    }
}
