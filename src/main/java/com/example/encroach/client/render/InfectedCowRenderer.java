package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.model.InfectedCowModel;
import com.example.encroach.entity.infected.land.InfectedLivestockEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class InfectedCowRenderer extends MobRenderer<InfectedLivestockEntity, InfectedCowModel<InfectedLivestockEntity>> {
    private static final ResourceLocation TEXTURE = EncroachMod.id("textures/entity/infected_cow.png");

    public InfectedCowRenderer(EntityRendererProvider.Context context) {
        super(context, new InfectedCowModel<>(context.bakeLayer(InfectedCowModel.LAYER_LOCATION)), 0.6F);
    }

    @Override public ResourceLocation getTextureLocation(InfectedLivestockEntity entity) { return TEXTURE; }

    // 바닐라 죽음 눕힘(옆으로 90°) 끔 — 사망 애니메이션이 쓰러지는 동작을 직접 재생함
    @Override protected float getFlipDegrees(InfectedLivestockEntity entity) { return 0.0F; }
}
