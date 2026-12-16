package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.model.MutantTumorColonyModel;
import com.example.encroach.entity.infected.MutantTumorColonyEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class MutantTumorColonyRenderer extends MobRenderer<MutantTumorColonyEntity, MutantTumorColonyModel<MutantTumorColonyEntity>> {
    private static final ResourceLocation TEXTURE = EncroachMod.id("textures/entity/mutant_tumor_colony.png");
    public MutantTumorColonyRenderer(EntityRendererProvider.Context c) { super(c, new MutantTumorColonyModel<>(c.bakeLayer(MutantTumorColonyModel.LAYER_LOCATION)), 1.0F); }
    @Override public ResourceLocation getTextureLocation(MutantTumorColonyEntity e) { return TEXTURE; }
    @Override protected float getFlipDegrees(MutantTumorColonyEntity e) { return 0.0F; }
}
