package com.example.encroach.entity.infected.sea;

import com.example.encroach.entity.infected.AquaticInfected;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * 수중 감염체 2세대 공용 바탕.
 *  - 체력·공격력은 설정 파일 값으로 (몹이 생길 때 적용)
 *  - 사망 모션: 바닐라처럼 옆으로 쓰러지지 않고(렌더러 SeaRenderer), deathTicks() 동안 모델이 자기 사망 동작을 하며
 *    천천히 가라앉거나(기본) 떠오름(deathBuoyancy > 0)
 *  - 피 튀김 입자 도우미
 */
public abstract class SeaInfected extends AquaticInfected {
    protected SeaInfected(EntityType<? extends Monster> type, Level level) { super(type, level); }

    /** 설정값 적용 (생성자에서) */
    protected void stats(double health, double damage) {
        var h = this.getAttribute(Attributes.MAX_HEALTH);
        if (h != null) { h.setBaseValue(health); this.setHealth((float) health); }
        var d = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (d != null) d.setBaseValue(damage);
    }

    // ---------------------------------------------------------------- 사망 모션
    protected int deathTicks() { return 40; }
    /** 죽는 동안 한 틱에 오르내리는 속도 (음수 = 가라앉음) */
    protected double deathBuoyancy() { return -0.03; }

    @Override
    protected void tickDeath() {
        ++this.deathTime;
        if (this.isInWater()) this.setDeltaMovement(this.getDeltaMovement().multiply(0.6, 0.0, 0.6).add(0, deathBuoyancy(), 0));
        if (this.deathTime >= deathTicks() && !this.level().isClientSide() && !this.isRemoved()) {
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.remove(Entity.RemovalReason.KILLED);
        }
    }

    /** 사망 모션 진행 0~1 */
    public float getDeathAnim(float pt) {
        if (this.deathTime <= 0) return 0.0F;
        return Mth.clamp((this.deathTime + Mth.clamp(pt, 0, 1)) / deathTicks(), 0.0F, 1.0F);
    }

    // ---------------------------------------------------------------- 도우미
    protected void blood(Vec3 at, int n, double spread) {
        if (this.level() instanceof ServerLevel sl)
            sl.sendParticles(new DustParticleOptions(new Vector3f(0.45F, 0.02F, 0.05F), 1.3F), at.x, at.y, at.z, n, spread, spread, spread, 0.0);
    }

    /** 이 위치 위로 물이 몇 칸 있는지 (최대 max) */
    protected int waterAbove(BlockPos p, int max) {
        int n = 0;
        while (n < max && this.level().getFluidState(p.above(n + 1)).is(FluidTags.WATER)) n++;
        return n;
    }

    /** 물속 바닥 블록 (발 아래로 처음 나오는 물이 아닌 칸) */
    protected BlockPos floorBelow() {
        BlockPos p = this.blockPosition();
        for (int i = 0; i < 12 && this.level().getFluidState(p).is(FluidTags.WATER); i++) p = p.below();
        return p;
    }
}
