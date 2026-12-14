package com.example.encroach.entity.infected.land;

import com.example.encroach.ContaminationConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;

/**
 * 담즙 짐꾼이 짐 내리기 때 내리꽂은 뼈 지게 (장식). 담즙 짐꾼 모델의 지게 부분(frame: 뼈 기둥 · 방광 · 관)을 그대로 눕혀 그림.
 * 설정 시간(기본 30초) 동안 그 자리에 놓였다가 썩어 내려앉으며 사라짐. 판정 · 충돌 · 드롭 없음.
 */
public class BilePackEntity extends Entity {
    private int life;

    public BilePackEntity(EntityType<?> type, Level level) { super(type, level); }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {}

    @Override
    public void tick() {
        super.tick();
        life++;
        if (!this.onGround()) {                                                   // 땅까지 떨어짐
            this.setDeltaMovement(this.getDeltaMovement().add(0, -0.04, 0).scale(0.98));
            this.move(MoverType.SELF, this.getDeltaMovement());
        }
        if (this.level() instanceof ServerLevel sl) {
            int max = ContaminationConfig.PACK_DECOR_TICKS.get();
            if (life % 30 == 0 && life < max - 40)                                // 남은 담즙이 스며 나옴
                sl.sendParticles(ParticleTypes.FALLING_HONEY, this.getX() + (this.random.nextDouble() - 0.5), this.getY() + 0.3, this.getZ() + (this.random.nextDouble() - 0.5), 1, 0, 0, 0, 0);
            if (life >= max) {
                sl.sendParticles(ParticleTypes.ASH, this.getX(), this.getY() + 0.2, this.getZ(), 20, 0.6, 0.1, 0.9, 0.01);
                this.discard();
            }
        }
    }
    /** 썩어 사라지는 정도 0~1 (마지막 3초) */
    public float getRotAnim(float pt) {
        int max = ContaminationConfig.PACK_DECOR_TICKS.get();
        return Mth.clamp((life + Mth.clamp(pt, 0, 1) - (max - 60)) / 60.0F, 0, 1);
    }
    public int life() { return life; }

    @Override public boolean hurt(DamageSource src, float amount) { return false; }
    @Override public boolean isPickable() { return false; }
    @Override public boolean isPushable() { return false; }
    @Override public boolean canBeCollidedWith() { return false; }
    @Override protected void readAdditionalSaveData(CompoundTag t) { life = t.getInt("Life"); }
    @Override protected void addAdditionalSaveData(CompoundTag t) { t.putInt("Life", life); }
}
