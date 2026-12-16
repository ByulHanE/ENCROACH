package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.model.SoldierZombieModel;
import com.example.encroach.entity.infected.SoldierZombieEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class SoldierZombieRenderer extends MobRenderer<SoldierZombieEntity, SoldierZombieModel<SoldierZombieEntity>> {
    private static final ResourceLocation TEXTURE = EncroachMod.id("textures/entity/soldier_zombie.png");
    public SoldierZombieRenderer(EntityRendererProvider.Context c) { super(c, new SoldierZombieModel<>(c.bakeLayer(SoldierZombieModel.LAYER_LOCATION)), 0.5F); }
    @Override public ResourceLocation getTextureLocation(SoldierZombieEntity e) { return TEXTURE; }
    @Override protected float getFlipDegrees(SoldierZombieEntity e) { return 0.0F; }
}
