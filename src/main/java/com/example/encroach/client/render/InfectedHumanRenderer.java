package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.EncroachClient;
import com.example.encroach.client.model.InfectedHumanModel;
import com.example.encroach.entity.infected.InfectedHumanEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class InfectedHumanRenderer extends MobRenderer<InfectedHumanEntity, InfectedHumanModel<InfectedHumanEntity>> {
    private static final ResourceLocation TEXTURE = EncroachMod.id("textures/entity/infected_human.png");

    public InfectedHumanRenderer(EntityRendererProvider.Context context) {
        super(context, new InfectedHumanModel<>(context.bakeLayer(EncroachClient.INFECTED_HUMAN_LAYER)), 0.5F);
        // 새 모델(2026-12-14 교체)은 발광 눈 텍스처가 새 UV(128x64)에 맞춰 따로 오지 않아, 기존 눈빛 레이어는 뺌.
    }

    @Override
    public ResourceLocation getTextureLocation(InfectedHumanEntity entity) {
        return TEXTURE;
    }

    // 바닐라 죽음 눕힘(옆으로 90°) 끔 — 사망 애니메이션이 쓰러지는 동작을 직접 재생함
    @Override
    protected float getFlipDegrees(InfectedHumanEntity entity) {
        return 0.0F;
    }
}
