package com.example.encroach.entity.infected;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

/** 감염 주민 — 감염 인간 변종(주민형). 옷 3종(기본/붉은/올리브)을 스폰 때 무작위로 고름(지형 구분 없음). */
public class InfectedVillagerEntity extends InfectedHumanEntity implements InfectedVillagerAnimated {
    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(InfectedVillagerEntity.class, EntityDataSerializers.INT);

    public InfectedVillagerEntity(EntityType<? extends Zombie> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() { return InfectedHumanEntity.createAttributes(); }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(VARIANT, 0);
    }

    public int getVariant() { return this.entityData.get(VARIANT); }
    public void setVariant(int v) { this.entityData.set(VARIANT, Math.floorMod(v, 3)); }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putInt("ClothVariant", getVariant()); }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag); if (tag.contains("ClothVariant")) setVariant(tag.getInt("ClothVariant")); }

    @Override
    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData data) {
        setVariant(this.random.nextInt(3));
        return super.finalizeSpawn(level, difficulty, spawnType, data);
    }
}
