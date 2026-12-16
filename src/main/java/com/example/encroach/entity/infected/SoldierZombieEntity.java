package com.example.encroach.entity.infected;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/** 군인 좀비 — 감염 인간 변종(플레이어형). 더 단단함. 모션 v3(공격10/타격5/사망48). */
public class SoldierZombieEntity extends InfectedHumanEntity implements SoldierZombieAnimated {
    public SoldierZombieEntity(EntityType<? extends Zombie> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return InfectedHumanEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 34.0).add(Attributes.ARMOR, 6.0).add(Attributes.ATTACK_DAMAGE, 5.0);
    }
}
