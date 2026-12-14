package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.model.InfectedPigModel;
import com.example.encroach.entity.infected.land.InfectedPigEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** 토르크 트리아스: 모델이 사망 동작을 직접 함(바닐라 옆으로 쓰러짐 끔). 오른쪽 눈 발광 — 분노 폭주 중 맥동, 사망 30틱부터 꺼짐. 그림자 1.0 */
public class InfectedPigRenderer extends MobRenderer<InfectedPigEntity, InfectedPigModel<InfectedPigEntity>> {
    private static final ResourceLocation TEX = EncroachMod.id("textures/entity/infected_pig.png");

    public InfectedPigRenderer(EntityRendererProvider.Context c) {
        super(c, new InfectedPigModel<>(c.bakeLayer(InfectedPigModel.LAYER_LOCATION)), 1.0F);
        this.addLayer(new GlowingEyesLayer<>(this, EncroachMod.id("textures/entity/infected_pig_eyes.png")) {
            @Override
            public void render(PoseStack pose, MultiBufferSource buf, int light, InfectedPigEntity e, float a, float b, float pt, float age, float yaw, float pitch) {
                if (e.deathTime > 30) return;
                if (e.isRaging() && ((e.tickCount + pt) % 10) > 6) return;                    // 분노: 붉은 눈이 맥동
                super.render(pose, buf, light, e, a, b, pt, age, yaw, pitch);
            }
        });
    }
    @Override public ResourceLocation getTextureLocation(InfectedPigEntity e) { return TEX; }
    @Override protected float getFlipDegrees(InfectedPigEntity e) { return 0.0F; }
}
