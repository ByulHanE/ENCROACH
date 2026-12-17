package com.example.encroach.client.casino;

import com.example.encroach.EncroachMod;
import com.example.encroach.casino.RouletteMachineBlock;
import com.example.encroach.casino.RouletteMachineBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;

/** 룰렛 머신 그릇 안 휠·공 (머신 화면과 같은 RouletteAnim 연출 — 주변 모두에게 같은 결과로 돌아감) */
public class RouletteMachineRenderer implements BlockEntityRenderer<RouletteMachineBlockEntity> {
    private static final ResourceLocation WHEEL = EncroachMod.id("textures/gui/casino/wheel.png"), BALL = EncroachMod.id("textures/gui/casino/ball.png");
    private static final float CX = 8 / 16F, CZ = 9 / 16F, Y = 14.7F / 16F, R = 6.3F / 16F;

    public RouletteMachineRenderer(BlockEntityRendererProvider.Context c) {}

    @Override public int getViewDistance() { return com.example.encroach.client.BeLod.viewDistance(); }

    @Override
    public void render(RouletteMachineBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        if (be.getLevel() == null) return;
        Direction f = be.getBlockState().hasProperty(RouletteMachineBlock.FACING) ? be.getBlockState().getValue(RouletteMachineBlock.FACING) : Direction.NORTH;
        float yRot = switch (f) { case EAST -> 90; case SOUTH -> 180; case WEST -> 270; default -> 0; };
        double u = Math.min(1, (be.getLevel().getGameTime() + pt - be.spinStart) / RouletteMachineBlockEntity.SPIN_TICKS);
        double wa = RouletteAnim.wheel(u);
        ps.pushPose();
        ps.translate(0.5, 0, 0.5); ps.mulPose(Axis.YP.rotationDegrees(-yRot)); ps.translate(-0.5, 0, -0.5);   // 블록 모델과 같은 방향
        // 휠: 위에서 보면 시계 방향으로 wa 만큼
        ps.pushPose();
        ps.translate(CX, Y, CZ); ps.mulPose(Axis.YP.rotation((float) -wa));
        quadUp(ps, buf.getBuffer(RenderType.entityCutoutNoCull(WHEEL)), R, light);
        ps.popPose();
        if (be.spinStart > 0) {
            double ba = RouletteAnim.ball(u, be.result), br = RouletteAnim.ballRadius(u) * R;
            float bx = (float) (CX + Math.cos(ba) * br), bz = (float) (CZ + Math.sin(ba) * br);
            float hop = u < 0.9 && u > 0.62 ? (float) Math.abs(Math.sin((u - 0.62) / 0.28 * Math.PI * 3)) * 0.02F : 0;
            ps.pushPose();
            ps.translate(bx, Y + 0.012 + hop, bz);
            VertexConsumer v = buf.getBuffer(RenderType.entityCutoutNoCull(BALL));
            float s = 0.028F;
            quadUp(ps, v, s, light);
            ps.mulPose(Axis.XP.rotationDegrees(90)); quadUp(ps, v, s, light);                     // 옆에서도 보이게 십자
            ps.mulPose(Axis.ZP.rotationDegrees(90)); quadUp(ps, v, s, light);
            ps.popPose();
        }
        ps.popPose();
    }

    /** 원점 가운데, 반지름 r 짜리 위를 보는 정사각 (텍스처 u → x, v → z) */
    private static void quadUp(PoseStack ps, VertexConsumer v, float r, int light) {
        PoseStack.Pose p = ps.last();
        v.addVertex(p, -r, 0, -r).setColor(255, 255, 255, 255).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, 0, 1, 0);
        v.addVertex(p, -r, 0, r).setColor(255, 255, 255, 255).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, 0, 1, 0);
        v.addVertex(p, r, 0, r).setColor(255, 255, 255, 255).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, 0, 1, 0);
        v.addVertex(p, r, 0, -r).setColor(255, 255, 255, 255).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, 0, 1, 0);
    }

    @Override public AABB getRenderBoundingBox(RouletteMachineBlockEntity be) { return be.getRenderBoundingBox(); }
}
