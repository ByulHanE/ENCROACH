package com.example.encroach.supply;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * 낙하산 보급 상자 (낙하 중, 12/9 · 63): 초당 4칸으로 내려오며 흔들림 · 빨간 연막 꼬리.
 * 화살 · 총알 등 날아오는 것에 맞으면 낙하산이 찢어져 빨리 떨어지고 (초당 12칸) 상자 일부가 부서짐 (내용물 30% 잃음).
 * 땅에 닿으면 SupplyEvents.landed → 보급 상자 블록.
 */
public class SupplyDropEntity extends Entity {
    static final EntityDataAccessor<Integer> TIER = SynchedEntityData.defineId(SupplyDropEntity.class, EntityDataSerializers.INT);
    static final EntityDataAccessor<Boolean> TORN = SynchedEntityData.defineId(SupplyDropEntity.class, EntityDataSerializers.BOOLEAN);
    static final Vector3f RED = new Vector3f(0.95F, 0.15F, 0.12F);

    public SupplyDropEntity(EntityType<? extends SupplyDropEntity> t, Level l) { super(t, l); noPhysics = false; }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(TIER, 0); b.define(TORN, false); }
    public int tier() { return entityData.get(TIER); }
    public void setTier(int t) { entityData.set(TIER, t); }
    public boolean torn() { return entityData.get(TORN); }

    @Override public void tick() {
        super.tick();
        double vy = torn() ? -0.6 : -0.2;
        double sway = Math.sin(tickCount / 18.0) * 0.03;
        setDeltaMovement(sway, vy, Math.cos(tickCount / 23.0) * 0.02);
        move(MoverType.SELF, getDeltaMovement());
        if (level().isClientSide) {
            for (int i = 0; i < 2; i++) level().addParticle(new DustParticleOptions(RED, 2.2F), getX() + (random.nextDouble() - .5) * .4, getY() - .1, getZ() + (random.nextDouble() - .5) * .4, 0, 0.02, 0);
            if (tickCount % 3 == 0) level().addParticle(ParticleTypes.SMOKE, getX(), getY() - .2, getZ(), 0, 0.01, 0);
            return;
        }
        boolean wet = !level().getFluidState(blockPosition()).isEmpty();
        if (onGround() || verticalCollisionBelow || wet || getY() < level().getMinBuildHeight() + 2) {
            SupplyEvents.landed((ServerLevel) level(), blockPosition(), tier(), torn());
            discard();
        }
    }
    @Override public boolean hurt(DamageSource s, float amount) {
        if (level().isClientSide || torn()) return false;
        if (s.getDirectEntity() instanceof Projectile || s.is(DamageTypeTags.IS_PROJECTILE) || (s.getDirectEntity() != null && s.getDirectEntity().getType().toString().contains("bullet"))) {
            entityData.set(TORN, true);
            level().playSound(null, blockPosition(), SoundEvents.WOOL_BREAK, SoundSource.NEUTRAL, 1.5F, 0.6F);
            level().playSound(null, blockPosition(), SoundEvents.WOOD_BREAK, SoundSource.NEUTRAL, 1.0F, 0.8F);
            return true;
        }
        return false;
    }
    @Override public boolean isPickable() { return !isRemoved(); }
    @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 256 * 256; }
    @Override protected void readAdditionalSaveData(CompoundTag t) { setTier(t.getInt("Tier")); entityData.set(TORN, t.getBoolean("Torn")); }
    @Override protected void addAdditionalSaveData(CompoundTag t) { t.putInt("Tier", tier()); t.putBoolean("Torn", torn()); }
    @Override public boolean isNoGravity() { return true; }
    @Override public Vec3 getDeltaMovement() { return super.getDeltaMovement(); }
}
