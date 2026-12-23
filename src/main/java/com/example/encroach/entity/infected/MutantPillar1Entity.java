package com.example.encroach.entity.infected;

import com.example.encroach.client.model.MutantPillar1Model;
import com.example.encroach.entity.ModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class MutantPillar1Entity extends MutantEntity implements MutantPillar1Model.Animated {
    public MutantPillar1Entity(EntityType<? extends Monster> type, Level level) { super(type, level); }
    public static AttributeSupplier.Builder createAttributes() { return base(40, 2); }
    @Override protected int deathLen() { return 50; }
    @Override protected int composeStage() { return 1; }
    @Override @Nullable protected EntityType<? extends MutantEntity> nextStage() {
        return ModEntities.MUTANT_PILLAR_2.get();
    }
}
