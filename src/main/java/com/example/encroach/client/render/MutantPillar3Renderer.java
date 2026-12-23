package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.model.MutantPillar3Model;
import com.example.encroach.entity.infected.MutantPillar3Entity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class MutantPillar3Renderer extends MobRenderer<MutantPillar3Entity, MutantPillar3Model<MutantPillar3Entity>> {
    private static final ResourceLocation TEXTURE = EncroachMod.id("textures/entity/mutant_pillar_3.png");
    public MutantPillar3Renderer(EntityRendererProvider.Context c) { super(c, new MutantPillar3Model<>(c.bakeLayer(MutantPillar3Model.LAYER_LOCATION)), 0.9F); }
    @Override public ResourceLocation getTextureLocation(MutantPillar3Entity e) { return TEXTURE; }
    @Override protected float getFlipDegrees(MutantPillar3Entity e) { return 0.0F; }
}
