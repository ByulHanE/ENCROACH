package com.example.encroach.entity.prop;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 갱단 '녹슨 바퀴' 검문소 소품 — 견인차 (12/12 모델 단계). 움직이지 않는 소품 (붐대 · 갈고리는 장식).
 * 모델: tools/mobdocs/gangs/tow_truck_design.py → assets/encroach/baked/tow_truck.quads.json (geo/ 폴더는 GeckoLib 이 모두 읽어서 안 됨, 12/12) (TowTruckRenderer).
 * 운전석 뒤 배기관에서 공회전 연기 · 엔진 공회전 소리 (client.sound.TruckSounds, 24칸). 검문소에 세우기 · 걷기는 wheel.WheelMod (12/12 AI 단계).
 * 부술 수 없음 (명령어 /kill 로만 치움). 충돌: 단단함 (보트처럼 올라설 수 있음).
 */
public class TowTruckEntity extends Entity {
    public TowTruckEntity(EntityType<? extends TowTruckEntity> t, Level l) { super(t, l); this.blocksBuilding = true; }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {}
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
    @Override public boolean canBeCollidedWith() { return true; }
    @Override public boolean isPickable() { return true; }
    @Override public boolean isPushable() { return false; }
    @Override public boolean hurt(DamageSource s, float amount) { return false; }
    @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 160 * 160; }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            if (this.tickCount % 100 == 37 && com.example.encroach.wheel.WheelMod.consumeRetired(this)) { this.discard(); return; }   // 끝난 검문소 차
            if (!this.onGround()) { this.setDeltaMovement(this.getDeltaMovement().add(0, -0.08, 0)); this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement()); this.setDeltaMovement(this.getDeltaMovement().multiply(0, 0.98, 0)); }
            return;
        }
        com.example.encroach.client.sound.TruckSounds.tick(this);                // 엔진 공회전 소리 (24칸, 12/12)
        // 공회전 연기: 배기관 끝 (차 가운데 기준 앞 0.19칸 · 왼쪽 0.81칸 · 위 3칸)
        if (this.tickCount % 3 == 0) {
            float yr = -this.getYRot() * Mth.DEG_TO_RAD;
            double fx = Math.sin(yr), fz = Math.cos(yr);                  // 앞
            double lx = fz, lz = -fx;                                    // 왼쪽 (+Z 모델 → 화면)
            Vec3 p = this.position().add(fx * 0.19 + lx * -0.81, 3.0, fz * 0.19 + lz * -0.81);
            this.level().addParticle(ParticleTypes.SMOKE, p.x, p.y, p.z, (this.random.nextDouble() - 0.5) * 0.01, 0.05 + this.random.nextDouble() * 0.03, (this.random.nextDouble() - 0.5) * 0.01);
            if (this.tickCount % 12 == 0) this.level().addParticle(ParticleTypes.LARGE_SMOKE, p.x, p.y + 0.1, p.z, 0, 0.04, 0);
        }
    }
}
