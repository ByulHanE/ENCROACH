package com.example.encroach.client.render;

import com.example.encroach.client.model.JavelinMissileModel;
import com.example.encroach.entity.JavelinMissileEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** 재블린 미사일: 날아가는 방향으로 머리를 돌려 그림, 점화 뒤 꼬리는 밝게 */
public class JavelinMissileRenderer extends EntityRenderer<JavelinMissileEntity> {
    private static final ResourceLocation TEX = ResourceLocation.fromNamespaceAndPath("encroach", "textures/entity/javelin_missile.png");
    private static final ResourceLocation TEX_IGLA = ResourceLocation.fromNamespaceAndPath("encroach", "textures/entity/igla_missile.png");   // 요구 #273
    private final JavelinMissileModel model;

    public JavelinMissileRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new JavelinMissileModel(ctx.bakeLayer(JavelinMissileModel.LAYER_LOCATION));
        this.shadowRadius = 0.0F;
    }

    @Override
    public void render(JavelinMissileEntity e, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        ps.pushPose();
        ps.translate(0.0F, 0.15F, 0.0F);
        ps.mulPose(Axis.YP.rotationDegrees(Mth.lerp(pt, e.yRotO, e.getYRot())));
        ps.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(pt, e.xRotO, e.getXRot())));
        // 날개가 X 모양으로 천천히 돎
        ps.mulPose(Axis.ZP.rotationDegrees((e.tickCount + pt) * 4.0F));
        // 모양: SBW 재블린 미사일 바탕 (요구 #270, client.model.JavelinMissileMesh)
        boolean ig = e.isIgla();
        com.mojang.blaze3d.vertex.VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(ig ? TEX_IGLA : TEX));
        PoseStack.Pose pose = ps.last();
        int li = e.ignited() ? 0xF000F0 : light;
        float[] d = ig ? com.example.encroach.client.model.IglaMissileMesh.DATA : com.example.encroach.client.model.JavelinMissileMesh.DATA;
        for (int i = 0; i < d.length; i += 8)
            vc.addVertex(pose, d[i], d[i + 1], d[i + 2]).setColor(-1).setUv(d[i + 3], d[i + 4])
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(li).setNormal(pose, d[i + 5], d[i + 6], d[i + 7]);
        ps.popPose();
        super.render(e, yaw, pt, ps, buf, light);
    }

    @Override public ResourceLocation getTextureLocation(JavelinMissileEntity e) { return e.isIgla() ? TEX_IGLA : TEX; }
}
