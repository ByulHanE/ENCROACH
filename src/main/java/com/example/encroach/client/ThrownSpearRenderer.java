package com.example.encroach.client;

import com.example.encroach.entity.ThrownSpearEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * 던진 나무 창 그리기 (요구 #305): 근접무기 아이템 모델(LR 렌더러)을 '바닥' 표시로 그리되, 창 끝이 날아가는 방향을 보게 돌림.
 * 표시 transforms ground = X 45° · 위 6px → 되돌린 뒤 모델 +y(창 끝)를 진행 방향으로. 크기 0.45 (모델 66.5단위 → 약 1.8블록).
 */
public class ThrownSpearRenderer extends EntityRenderer<ThrownSpearEntity> {
    private final ItemRenderer items;

    public ThrownSpearRenderer(EntityRendererProvider.Context ctx) { super(ctx); this.items = ctx.getItemRenderer(); }

    @Override
    public void render(ThrownSpearEntity e, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        ItemStack st = e.getItem();
        if (st.isEmpty()) return;
        ps.pushPose();
        ps.mulPose(Axis.YP.rotationDegrees(Mth.lerp(pt, e.yRotO, e.getYRot()) - 90.0F));
        ps.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(pt, e.xRotO, e.getXRot()) - 90.0F));     // 모델 +y 를 진행 방향(+x)으로
        ps.scale(0.45F, 0.45F, 0.45F);                                                              // 근접무기 1단위 = 2.7cm → 창 약 1.8블록
        ps.mulPose(Axis.XP.rotationDegrees(-45.0F));                                                // ground 표시 회전 되돌림
        ps.translate(0.0, -0.375, 0.0);                                                             // ground 표시 위 6px 되돌림
        items.renderStatic(st, ItemDisplayContext.GROUND, light, OverlayTexture.NO_OVERLAY, ps, buf, e.level(), e.getId());
        ps.popPose();
        super.render(e, yaw, pt, ps, buf, light);
    }

    @Override
    public ResourceLocation getTextureLocation(ThrownSpearEntity e) { return net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS; }
}
