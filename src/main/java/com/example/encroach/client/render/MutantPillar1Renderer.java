package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.model.MutantPillar1Model;
import com.example.encroach.entity.infected.MutantPillar1Entity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class MutantPillar1Renderer extends MobRenderer<MutantPillar1Entity, MutantPillar1Model<MutantPillar1Entity>> {
    private static final ResourceLocation TEXTURE = EncroachMod.id("textures/entity/mutant_pillar_1.png");
    public MutantPillar1Renderer(EntityRendererProvider.Context c) { super(c, new MutantPillar1Model<>(c.bakeLayer(MutantPillar1Model.LAYER_LOCATION)), 0.5F); }
    @Override public ResourceLocation getTextureLocation(MutantPillar1Entity e) { return TEXTURE; }
    @Override protected float getFlipDegrees(MutantPillar1Entity e) { return 0.0F; }
}
