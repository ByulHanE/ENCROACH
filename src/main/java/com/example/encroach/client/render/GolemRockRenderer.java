package com.example.encroach.client.render;

import com.example.encroach.entity.infected.GolemRockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;

/** 던져진 바위: 조약돌 블록을 1.4배 크기로 빙글빙글 돌리며 그림. */
public class GolemRockRenderer extends EntityRenderer<GolemRockEntity> {
    private final BlockRenderDispatcher blocks;

    public GolemRockRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.blocks = ctx.getBlockRenderDispatcher();
        this.shadowRadius = 0.5F;
    }

    @Override
    public void render(GolemRockEntity e, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        ps.pushPose();
        ps.translate(0.0, e.getBbHeight() / 2.0, 0.0);          // 충돌 상자 한가운데에 그려서 보이는 바위 = 맞는 범위
        float t = (e.tickCount + pt) * 18.0F;
        ps.mulPose(Axis.XP.rotationDegrees(t));
        ps.mulPose(Axis.YP.rotationDegrees(t * 0.7F));
        ps.scale(1.3F, 1.3F, 1.3F);
        ps.translate(-0.5, -0.5, -0.5);
        blocks.renderSingleBlock(Blocks.COBBLESTONE.defaultBlockState(), ps, buf, light, OverlayTexture.NO_OVERLAY);
        ps.popPose();
        super.render(e, yaw, pt, ps, buf, light);
    }

    @Override
    public ResourceLocation getTextureLocation(GolemRockEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
