package com.example.encroach.entity.infected;

import com.example.encroach.client.model.MutantTumorColonyModel;
import com.example.encroach.entity.ModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class MutantTumorColonyEntity extends MutantEntity implements MutantTumorColonyModel.Animated {
    public MutantTumorColonyEntity(EntityType<? extends Monster> type, Level level) { super(type, level); }
    public static AttributeSupplier.Builder createAttributes() { return base(200, 6); }
    @Override protected int deathLen() { return 60; }
    @Override protected int composeStage() { return 6; }
    @Override @Nullable protected EntityType<? extends MutantEntity> nextStage() {
        return null;
    }
}
