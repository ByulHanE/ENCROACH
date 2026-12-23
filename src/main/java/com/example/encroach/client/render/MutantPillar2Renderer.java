package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.model.MutantPillar2Model;
import com.example.encroach.entity.infected.MutantPillar2Entity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class MutantPillar2Renderer extends MobRenderer<MutantPillar2Entity, MutantPillar2Model<MutantPillar2Entity>> {
    private static final ResourceLocation TEXTURE = EncroachMod.id("textures/entity/mutant_pillar_2.png");
    public MutantPillar2Renderer(EntityRendererProvider.Context c) { super(c, new MutantPillar2Model<>(c.bakeLayer(MutantPillar2Model.LAYER_LOCATION)), 0.7F); }
    @Override public ResourceLocation getTextureLocation(MutantPillar2Entity e) { return TEXTURE; }
    @Override protected float getFlipDegrees(MutantPillar2Entity e) { return 0.0F; }
}
