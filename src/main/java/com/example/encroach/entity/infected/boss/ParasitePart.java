package com.example.encroach.entity.infected.boss;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.entity.PartEntity;

/**
 * 그라프비트니르의 타격 부위 (엔더 드래곤 몸 조각과 같은 방식).
 *  index: 0 머리(입이 벌어져 있으면 약점), 1 들린 앞몸, 2~7 땅에 깔린 뒤 몸
 */
public class ParasitePart extends PartEntity<GiantParasiteEntity> {
    public final int index;
    private final EntityDimensions size;

    public ParasitePart(GiantParasiteEntity parent, int index, float w, float h) {
        super(parent);
        this.index = index;
        this.size = EntityDimensions.scalable(w, h);
        this.refreshDimensions();
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {}
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
    @Override public boolean isPickable() { return getParent().partPickable(index); }
    @Override public ItemStack getPickResult() { return getParent().getPickResult(); }
    @Override public boolean hurt(DamageSource src, float amount) { return !this.isInvulnerableTo(src) && getParent().hurtPart(this, src, amount); }
    @Override public boolean is(Entity e) { return this == e || getParent() == e; }
    @Override public EntityDimensions getDimensions(Pose pose) { return size; }
    @Override public boolean shouldBeSaved() { return false; }
}
