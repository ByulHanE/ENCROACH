package com.example.encroach.entity.infected;

import com.example.encroach.client.model.MutantPillar4Model;
import com.example.encroach.entity.ModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class MutantPillar4Entity extends MutantEntity implements MutantPillar4Model.Animated {
    public MutantPillar4Entity(EntityType<? extends Monster> type, Level level) { super(type, level); }
    public static AttributeSupplier.Builder createAttributes() { return base(160, 6); }
    @Override protected int deathLen() { return 50; }
    @Override protected int composeStage() { return 7; }
    @Override @Nullable protected EntityType<? extends MutantEntity> nextStage() {
        return null;
    }
}
