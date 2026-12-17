package com.example.encroach.compat.create;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;

/**
 * 정수 필터 그림 (12/7 · 3차, 큰 구조물 — 구조물 모양은 블록 모델, 여기서는 물 · 톱니):
 * (2차 설명) 가운데 톱니(Create 톱니 부품 — Flywheel 이 켜져 있으면 Visual 이 그림) +
 *  위 큰 유리 물통 안 물 (높이 = 탱크 물 양, 흐린 물) + 켜져 있으면 아래 작은 투명관 속 맑은 물 흐름 (물 흐름 그림이 저절로 움직임) + 필터 위로 떨어지는 물줄기.
 */
public class WaterFilterRenderer extends KineticBlockEntityRenderer<WaterFilterBlockEntity> {
    static final ResourceLocation STILL = ResourceLocation.withDefaultNamespace("block/water_still"), FLOW = ResourceLocation.withDefaultNamespace("block/water_flow");
    static final int DIRTY = 0xD8587A8C, FILTERED = 0xD870A0C8, CLEAN = 0xE04AA8F0;                 // 흐린 원수 · 거른 물 · 맑은 물                                          // 흐린 물 · 맑은 물

    public WaterFilterRenderer(BlockEntityRendererProvider.Context c) { super(c); }
    @Override public int getViewDistance() { return com.example.encroach.client.BeLod.viewDistance(); }
    @Override protected SuperByteBuffer getRotatedModel(WaterFilterBlockEntity be, BlockState state) { return CachedBuffers.partial(AllPartialModels.SHAFTLESS_COGWHEEL, state); }

    @Override protected void renderSafe(WaterFilterBlockEntity be, float pt, PoseStack ms, MultiBufferSource buf, int light, int overlay) {
        super.renderSafe(be, pt, ms, buf, light, overlay);                                                  // 앞 톱니 (Flywheel 이 없을 때만 그려짐)
        var atlas = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
        TextureAtlasSprite still = atlas.apply(STILL), flow = atlas.apply(FLOW);
        VertexConsumer vc = buf.getBuffer(RenderType.translucent());
        BlockState st = be.getBlockState();
        float yRot = st.hasProperty(WaterFilterBlock.FACING) ? st.getValue(WaterFilterBlock.FACING).toYRot() - 180F : 0F;   // 북 0 · 동 90 · 남 180 · 서 270 (블록스테이트 돌림과 같게)
        ms.pushPose();
        ms.translate(0.5F, 0, 0.5F); ms.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-yRot)); ms.translate(-0.5F, 0, -0.5F);
        Matrix4f m = ms.last().pose();
        float fill = be.clientFill();
        boolean on = be.clientActive();
        long now = System.currentTimeMillis();                                                              // 맑은 물 탱크 = 정수된 물 양 (부드럽게 따라감)
        float dt = Math.min(0.2F, (now - be.visAt) / 1000F); be.visAt = now;
        be.cleanVis += (be.clientClean() - be.cleanVis) * Math.min(1F, dt * 3F);
        if (fill > 0.01F) box(vc, m, -14F, 2.5F, 2F, -2F, 2.5F + 25.8F * fill, 30F, still, DIRTY, light, true);          // 큰 원수 탱크
        if (be.cleanVis > 0.01F) box(vc, m, 18.5F, 19F, 3.5F, 30.5F, 19F + 10.8F * be.cleanVis, 27.5F, still, CLEAN, light, true);   // 맑은 물 탱크
        if (on) {
            if (fill > 0.01F) box(vc, m, -1.4F, 26.2F, 21.7F, 1.9F, 27.8F, 23.3F, flow, DIRTY, light, false);    // 원수 → 여과탑
            box(vc, m, 14.1F, 6.2F, 21.7F, 18.4F, 7.8F, 23.3F, flow, FILTERED, light, false);                       // 펌프 → 막
            box(vc, m, 26.7F, 16.6F, 23.7F, 28.3F, 18.9F, 25.3F, flow, CLEAN, light, false);                       // 막 → 맑은 물 탱크
            box(vc, m, 23.3F, 12.8F, 0.5F, 24.7F, 19F, 1.3F, flow, CLEAN, light, false);                              // 맑은 물 → 배출구 (12/9 · 64)
        }
        ms.popPose();
    }

    /** 블록 좌표(0~16) 상자 — 윗면 + 옆 4면 */
    static void box(VertexConsumer vc, Matrix4f m, float x0, float y0, float z0, float x1, float y1, float z1, TextureAtlasSprite s, int argb, int light, boolean topOnlyStill) {
        x0 /= 16; y0 /= 16; z0 /= 16; x1 /= 16; y1 /= 16; z1 /= 16;
        float u0 = s.getU0(), u1 = s.getU(Math.min(1F, (x1 - x0))), v0 = s.getV0(), v1 = s.getV(Math.min(1F, (z1 - z0)));
        quad(vc, m, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, u0, v0, u1, v1, argb, light, 0, 1, 0);   // 위
        float vh = s.getV(Math.min(1F, (y1 - y0) * 0.5F));
        quad(vc, m, x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0, u0, vh, u1, v0, argb, light, 0, 0, -1);  // 북
        quad(vc, m, x1, y0, z1, x1, y1, z1, x0, y1, z1, x0, y0, z1, u0, vh, u1, v0, argb, light, 0, 0, 1);   // 남
        quad(vc, m, x0, y0, z1, x0, y1, z1, x0, y1, z0, x0, y0, z0, u0, vh, u1, v0, argb, light, -1, 0, 0);  // 서
        quad(vc, m, x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1, u0, vh, u1, v0, argb, light, 1, 0, 0);   // 동
    }

    static void quad(VertexConsumer vc, Matrix4f m, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz,
                     float u0, float v0, float u1, float v1, int argb, int light, float nx, float ny, float nz) {
        vc.addVertex(m, ax, ay, az).setColor(argb).setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
        vc.addVertex(m, bx, by, bz).setColor(argb).setUv(u0, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
        vc.addVertex(m, cx, cy, cz).setColor(argb).setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
        vc.addVertex(m, dx, dy, dz).setColor(argb).setUv(u1, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
    }
}
