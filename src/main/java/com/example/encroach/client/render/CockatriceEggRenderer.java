package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.model.CockatriceEggModel;
import com.example.encroach.entity.infected.land.CockatriceEggEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * 감염 알: 숨 쉬듯 살짝 부풂, 부화가 가까울수록 꿈틀거림이 커짐.
 * 묻힌 알은 땅속으로 내려가 윗부분만 — 그마저도 4칸 안에 다가와야 꿈틀거림이 보임.
 */
public class CockatriceEggRenderer extends EntityRenderer<CockatriceEggEntity> {
    private static final ResourceLocation TEX = EncroachMod.id("textures/entity/cockatrice_egg.png");
    private final ModelPart egg;

    public CockatriceEggRenderer(EntityRendererProvider.Context c) {
        super(c);
        this.egg = CockatriceEggModel.egg(c.bakeLayer(CockatriceEggModel.LAYER_LOCATION));
        this.shadowRadius = 0.12F;
    }

    @Override
    public void render(CockatriceEggEntity e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
        float t = e.tickCount + pt;
        boolean buried = e.isBuried();
        if (buried) {
            var cam = Minecraft.getInstance().getCameraEntity();
            if (cam == null || cam.distanceToSqr(e) > 16) return;                              // 묻힌 알: 4칸 밖에선 안 보임
        }
        float hatch = Mth.clamp(e.age() / (float) Math.max(1, com.example.encroach.CockatriceConfig.EGG_HATCH.get() * 20), 0, 1);
        float wob = (float) Math.sin(t * (0.25 + hatch * 0.6)) * (2 + hatch * 10) * (buried ? 1.5F : 1F);
        float breathe = 1 + (float) Math.sin(t * 0.12) * 0.03F;
        pose.pushPose();
        pose.translate(0, buried ? -0.22 : 0, 0);
        pose.mulPose(Axis.YP.rotationDegrees(-e.getYRot()));
        pose.mulPose(Axis.ZP.rotationDegrees(wob));
        pose.scale(-breathe, -breathe, breathe);                                              // 모델 좌표(위 −y) → 월드
        egg.render(pose, buf.getBuffer(RenderType.entityCutoutNoCull(TEX)), light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(e, yaw, pt, pose, buf, light);
    }

    @Override public ResourceLocation getTextureLocation(CockatriceEggEntity e) { return TEX; }
}
