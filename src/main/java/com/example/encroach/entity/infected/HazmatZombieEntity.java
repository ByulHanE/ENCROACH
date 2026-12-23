package com.example.encroach.entity.infected;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/** 방호복 좀비 — 감염 인간 변종(방호복). 모션 v3(공격12/타격7/사망52). */
public class HazmatZombieEntity extends InfectedHumanEntity implements HazmatZombieAnimated {
    public HazmatZombieEntity(EntityType<? extends Zombie> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return InfectedHumanEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 28.0).add(Attributes.ARMOR, 4.0);
    }
}
