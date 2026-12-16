package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.model.HazmatZombieModel;
import com.example.encroach.entity.infected.HazmatZombieEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class HazmatZombieRenderer extends MobRenderer<HazmatZombieEntity, HazmatZombieModel<HazmatZombieEntity>> {
    private static final ResourceLocation TEXTURE = EncroachMod.id("textures/entity/hazmat_zombie.png");
    public HazmatZombieRenderer(EntityRendererProvider.Context c) { super(c, new HazmatZombieModel<>(c.bakeLayer(HazmatZombieModel.LAYER_LOCATION)), 0.5F); }
    @Override public ResourceLocation getTextureLocation(HazmatZombieEntity e) { return TEXTURE; }
    @Override protected float getFlipDegrees(HazmatZombieEntity e) { return 0.0F; }
}
