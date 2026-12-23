package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.model.InfectedHorseModel;
import com.example.encroach.entity.infected.land.InfectedHorseEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class InfectedHorseRenderer extends MobRenderer<InfectedHorseEntity, InfectedHorseModel<InfectedHorseEntity>> {
    private static final ResourceLocation TEXTURE = EncroachMod.id("textures/entity/infected_horse.png");
    public InfectedHorseRenderer(EntityRendererProvider.Context c) { super(c, new InfectedHorseModel<>(c.bakeLayer(InfectedHorseModel.LAYER_LOCATION)), 0.7F); }
    @Override public ResourceLocation getTextureLocation(InfectedHorseEntity e) { return TEXTURE; }
    @Override protected float getFlipDegrees(InfectedHorseEntity e) { return 0.0F; }
}
