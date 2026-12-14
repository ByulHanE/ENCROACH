package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.model.SporeDrifterModel;
import com.example.encroach.entity.infected.SporeDrifterEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * 마나낭갈: 모델 원점(촉수 끝)이 아니라 주머니 밑이 엔티티 발이 되게 1.75칸 내려 그림 (촉수는 히트박스 아래로 늘어짐).
 * 오른쪽 틈 속 눈만 발광. 사망 · 불붙음은 모델이 직접 함(바닐라 쓰러짐 끔). 그림자 없음(하늘에 떠 있음).
 */
public class SporeDrifterRenderer extends MobRenderer<SporeDrifterEntity, SporeDrifterModel<SporeDrifterEntity>> {
    private static final ResourceLocation TEX = EncroachMod.id("textures/entity/spore_drifter.png");

    public SporeDrifterRenderer(EntityRendererProvider.Context c) {
        super(c, new SporeDrifterModel<>(c.bakeLayer(SporeDrifterModel.LAYER_LOCATION)), 0.0F);
        this.addLayer(new GlowingEyesLayer<>(this, EncroachMod.id("textures/entity/spore_drifter_eyes.png")) {
            @Override
            public void render(PoseStack pose, MultiBufferSource buf, int light, SporeDrifterEntity e, float a, float b, float pt, float age, float yaw, float pitch) {
                if (e.deathTime > 28) return;                                                   // 터지면 눈이 꺼짐
                super.render(pose, buf, light, e, a, b, pt, age, yaw, pitch);
            }
        });
    }
    @Override
    public void render(SporeDrifterEntity e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
        pose.pushPose();
        pose.translate(0, -SporeDrifterEntity.MODEL_DOWN, 0);
        super.render(e, yaw, pt, pose, buf, light);
        pose.popPose();
    }
    @Override public ResourceLocation getTextureLocation(SporeDrifterEntity e) { return TEX; }
    @Override protected float getFlipDegrees(SporeDrifterEntity e) { return 0.0F; }
}
