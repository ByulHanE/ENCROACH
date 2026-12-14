package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.EncroachClient;
import com.example.encroach.client.model.BilePorterModel;
import com.example.encroach.entity.infected.land.BilePackEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * 내려놓은 뼈 지게 (장식): 담즙 짐꾼 모델의 지게 부분(frame — 뼈 기둥 · 가로 뼈 · 방광 · 끊긴 관)을 그대로 눕혀 그림.
 * 방광은 터져 납작하게, 마지막 3초 동안 썩어 내려앉음.
 */
public class BilePackRenderer extends EntityRenderer<BilePackEntity> {
    private static final ResourceLocation TEX = EncroachMod.id("textures/entity/bile_porter.png");
    private final BilePorterModel model;

    public BilePackRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new BilePorterModel(ctx.bakeLayer(EncroachClient.BILE_PORTER_LAYER));
        this.shadowRadius = 0.6F;
    }

    @Override
    public void render(BilePackEntity e, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        float rot = e.getRotAnim(pt);
        ModelPart frame = model.frame();
        for (ModelPart p : frame.getAllParts().toList()) { p.resetPose(); p.xScale = 1.0F; p.yScale = 1.0F; p.zScale = 1.0F; p.visible = true; }
        frame.x = 0.0F; frame.z = 2.0F; frame.y = 23.4F + rot * 2.0F;                    // 등쪽(방광)이 위로 가게 눕힘
        frame.xRot = Mth.HALF_PI;
        squash(frame, "bladder_main", rot); squash(frame, "bladder_left", rot); squash(frame, "bladder_right", rot);
        ps.pushPose();
        ps.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        ps.scale(-1.0F, -1.0F, 1.0F);
        ps.translate(0.0F, -1.501F, 0.0F);
        frame.render(ps, buf.getBuffer(RenderType.entityCutoutNoCull(TEX)), light, OverlayTexture.NO_OVERLAY);
        ps.popPose();
        super.render(e, yaw, pt, ps, buf, light);
    }
    /** 터진 방광: 찢긴 막만 납작하게 (썩으며 더 줄어듦) */
    private static void squash(ModelPart frame, String name, float rot) {
        if (!frame.hasChild(name)) return;
        ModelPart b = frame.getChild(name);
        b.zScale = 0.35F * (1.0F - rot * 0.6F);
        b.xScale = 1.1F - rot * 0.4F; b.yScale = 1.0F - rot * 0.4F;
    }

    @Override public ResourceLocation getTextureLocation(BilePackEntity e) { return TEX; }
}
