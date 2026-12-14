package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.EncroachClient;
import com.example.encroach.client.model.InfectedHumanModel;
import com.example.encroach.entity.infected.InfectedHumanEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class InfectedHumanRenderer extends MobRenderer<InfectedHumanEntity, InfectedHumanModel> {
    private static final ResourceLocation TEXTURE = EncroachMod.id("textures/entity/infected_human.png");
    private static final ResourceLocation EYES = EncroachMod.id("textures/entity/infected_human_eyes.png");

    public InfectedHumanRenderer(EntityRendererProvider.Context context) {
        super(context, new InfectedHumanModel(context.bakeLayer(EncroachClient.INFECTED_HUMAN_LAYER)), 0.5F);
        this.addLayer(new GlowingEyesLayer<>(this, EYES));
    }

    @Override
    public ResourceLocation getTextureLocation(InfectedHumanEntity entity) {
        return TEXTURE;
    }
}
