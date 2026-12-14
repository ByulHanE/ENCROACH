package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.model.InfectedChickenModel;
import com.example.encroach.entity.infected.land.InfectedChickenEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** 코카트리스: 모델이 사망 동작을 직접 함. 오른 눈 발광 — 사망 15틱 뒤(배 주머니가 터진 다음) 꺼짐. 그림자 0.3 */
public class InfectedChickenRenderer extends MobRenderer<InfectedChickenEntity, InfectedChickenModel<InfectedChickenEntity>> {
    private static final ResourceLocation TEX = EncroachMod.id("textures/entity/infected_chicken.png");

    public InfectedChickenRenderer(EntityRendererProvider.Context c) {
        super(c, new InfectedChickenModel<>(c.bakeLayer(InfectedChickenModel.LAYER_LOCATION)), 0.3F);
        this.addLayer(new GlowingEyesLayer<>(this, EncroachMod.id("textures/entity/infected_chicken_eyes.png")) {
            @Override
            public void render(PoseStack pose, MultiBufferSource buf, int light, InfectedChickenEntity e, float a, float b, float pt, float age, float yaw, float pitch) {
                if (e.deathTime > 15) return;
                super.render(pose, buf, light, e, a, b, pt, age, yaw, pitch);
            }
        });
    }

    @Override public ResourceLocation getTextureLocation(InfectedChickenEntity e) { return TEX; }
    @Override protected float getFlipDegrees(InfectedChickenEntity e) { return 0.0F; }
}
