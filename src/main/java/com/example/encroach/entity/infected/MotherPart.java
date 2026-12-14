package com.example.encroach.entity.infected;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.entity.PartEntity;

/** 군체의 어머니 타격 부위 (머리 · 알 꼬리 2 · 주입 침 · 탯줄 관 4). 맞으면 어머니가 부위별 배율로 받음 */
public class MotherPart extends PartEntity<ColonyMotherEntity> {
    public final String name;
    private final EntityDimensions size;

    public MotherPart(ColonyMotherEntity parent, String name, float w, float h) {
        super(parent);
        this.name = name;
        this.size = EntityDimensions.scalable(w, h);
        this.refreshDimensions();
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {}
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
    @Override public boolean isPickable() { return getParent().partActive(this); }
    @Override public ItemStack getPickResult() { return getParent().getPickResult(); }
    @Override public boolean hurt(DamageSource src, float amount) { return !this.isInvulnerableTo(src) && getParent().hurtPart(this, src, amount); }
    @Override public boolean is(Entity e) { return this == e || getParent() == e; }
    @Override public EntityDimensions getDimensions(Pose pose) { return size; }
    @Override public boolean shouldBeSaved() { return false; }
}
