package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.model.MutantPillar4Model;
import com.example.encroach.entity.infected.MutantPillar4Entity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class MutantPillar4Renderer extends MobRenderer<MutantPillar4Entity, MutantPillar4Model<MutantPillar4Entity>> {
    private static final ResourceLocation TEXTURE = EncroachMod.id("textures/entity/mutant_pillar_4.png");
    public MutantPillar4Renderer(EntityRendererProvider.Context c) { super(c, new MutantPillar4Model<>(c.bakeLayer(MutantPillar4Model.LAYER_LOCATION)), 1.1F); }
    @Override public ResourceLocation getTextureLocation(MutantPillar4Entity e) { return TEXTURE; }
    @Override protected float getFlipDegrees(MutantPillar4Entity e) { return 0.0F; }
}
