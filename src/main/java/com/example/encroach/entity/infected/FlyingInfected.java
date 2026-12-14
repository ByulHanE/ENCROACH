package com.example.encroach.entity.infected;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * 날아다니는 감염체 공용 바탕 (감염 박쥐, 운반충).
 *  - 하늘을 나는 이동(벌·알레이와 같은 방식): 3차원 길찾기, 중력 없음, 낙하 피해 없음
 *  - 감염체끼리는 같은 편
 *  - 모델 애니메이션용 공격 자세 값(aggroAnim)을 부드럽게 올리고 내림
 */
public abstract class FlyingInfected extends Monster {
    private float aggroAnim, aggroAnimO;

    protected FlyingInfected(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.setNoGravity(true);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanOpenDoors(false);
        nav.setCanFloat(true);
        nav.setCanPassDoors(true);
        return nav;
    }

    @Override
    public void tick() {
        super.tick();
        this.setNoGravity(true);
        if (this.level().isClientSide) {
            aggroAnimO = aggroAnim;
            aggroAnim += ((this.isAggressive() ? 1.0F : 0.0F) - aggroAnim) * 0.2F;
        }
    }

    public float getAggroAnim(float partialTick) {
        return Mth.lerp(Mth.clamp(partialTick, 0.0F, 1.0F), aggroAnimO, aggroAnim);
    }

    @Override public boolean causeFallDamage(float dist, float mul, DamageSource src) { return false; }
    @Override protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {}
    @Override public boolean isAlliedTo(Entity other) { return InfectedHumanEntity.isInfected(other) || super.isAlliedTo(other); }
    @Override public boolean canAttack(LivingEntity target) { return !InfectedHumanEntity.isInfected(target) && super.canAttack(target); }

    /** 공중의 빈 곳 하나 고르기: 지금 위치에서 가로 h, 세로 v 블록 안. 너무 높이 뜨지 않게 아래 maxAbove 칸 안에 땅이 있어야 함 */
    public Vec3 randomAirSpot(int h, int v, int maxAbove) {
        for (int i = 0; i < 12; i++) {
            BlockPos p = this.blockPosition().offset(this.random.nextInt(h * 2 + 1) - h, this.random.nextInt(v * 2 + 1) - v, this.random.nextInt(h * 2 + 1) - h);
            if (!this.level().isEmptyBlock(p) || !this.level().isEmptyBlock(p.above())) continue;
            boolean ground = false;
            for (int d = 1; d <= maxAbove; d++) {
                if (!this.level().getBlockState(p.below(d)).isAir()) { ground = true; break; }
            }
            if (ground) return Vec3.atCenterOf(p);
        }
        return null;
    }

    /** 목표 없을 때 이리저리 날아다님 */
    public static class WanderGoal extends Goal {
        private final FlyingInfected mob;
        private final int h, v, maxAbove, chance;
        private final double speed;

        public WanderGoal(FlyingInfected mob, double speed, int h, int v, int maxAbove, int chance) {
            this.mob = mob; this.speed = speed; this.h = h; this.v = v; this.maxAbove = maxAbove; this.chance = chance;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override public boolean canUse() {
            return mob.getTarget() == null && mob.getNavigation().isDone() && mob.getRandom().nextInt(chance) == 0;
        }
        @Override public boolean canContinueToUse() { return mob.getTarget() == null && mob.getNavigation().isInProgress(); }
        @Override public void start() {
            Vec3 p = mob.randomAirSpot(h, v, maxAbove);
            if (p != null) mob.getNavigation().moveTo(p.x, p.y, p.z, speed);
        }
    }
}
