package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.model.InfectedWolfModel;
import com.example.encroach.entity.infected.land.InfectedWolfEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class InfectedWolfRenderer extends MobRenderer<InfectedWolfEntity, InfectedWolfModel<InfectedWolfEntity>> {
    private static final ResourceLocation TEXTURE = EncroachMod.id("textures/entity/infected_wolf.png");
    public InfectedWolfRenderer(EntityRendererProvider.Context c) { super(c, new InfectedWolfModel<>(c.bakeLayer(InfectedWolfModel.LAYER_LOCATION)), 0.4F); }
    @Override public ResourceLocation getTextureLocation(InfectedWolfEntity e) { return TEXTURE; }
    @Override protected float getFlipDegrees(InfectedWolfEntity e) { return 0.0F; }
}
