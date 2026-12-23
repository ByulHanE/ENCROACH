package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.model.InfectedVillagerModel;
import com.example.encroach.entity.infected.InfectedVillagerEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class InfectedVillagerRenderer extends MobRenderer<InfectedVillagerEntity, InfectedVillagerModel<InfectedVillagerEntity>> {
    private static final ResourceLocation[] TEX = {
            EncroachMod.id("textures/entity/infected_villager.png"),
            EncroachMod.id("textures/entity/infected_villager_red.png"),
            EncroachMod.id("textures/entity/infected_villager_olive.png") };
    public InfectedVillagerRenderer(EntityRendererProvider.Context c) { super(c, new InfectedVillagerModel<>(c.bakeLayer(InfectedVillagerModel.LAYER_LOCATION)), 0.5F); }
    @Override public ResourceLocation getTextureLocation(InfectedVillagerEntity e) { return TEX[Math.floorMod(e.getVariant(), 3)]; }
    @Override protected float getFlipDegrees(InfectedVillagerEntity e) { return 0.0F; }
}
