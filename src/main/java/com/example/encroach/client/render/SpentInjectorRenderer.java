package com.example.encroach.client.render;

import com.example.encroach.entity.SpentInjectorEntity;
import com.example.encroach.item.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** 빈 인젝터: 3D 모델을 앞뒤로 빙글빙글 돌리다가, 바닥에 닿으면 옆으로 눕혀 몸통 축으로 굴림 */
public class SpentInjectorRenderer extends EntityRenderer<SpentInjectorEntity> {
    private final ItemRenderer items;
    private ItemStack stack;

    public SpentInjectorRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.items = ctx.getItemRenderer();
        this.shadowRadius = 0.08F;
        this.shadowStrength = 0.5F;
    }

    @Override
    public void render(SpentInjectorEntity e, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        Minecraft mc = Minecraft.getInstance();
        // 던진 사람의 1인칭: 처음 몇 틱은 손에서 날아가는 1인칭 연출(client.InjectorAnim)이 대신 보여 줌
        if (mc.player != null && e.ownerId() == mc.player.getId() && e.tickCount < 9 && mc.options.getCameraType().isFirstPerson()) return;
        if (stack == null) stack = new ItemStack(ModItems.INJECTOR_SPENT.get());
        float lie = Mth.lerp(pt, e.lieO, e.lie);
        ps.pushPose();
        ps.translate(0.0F, 0.04F + (1.0F - lie) * 0.12F, 0.0F);
        ps.mulPose(Axis.YP.rotationDegrees(e.yaw0 - e.getYRot()));
        ps.mulPose(Axis.XP.rotationDegrees(Mth.lerp(pt, e.tumbleO, e.tumble)));
        ps.mulPose(Axis.YP.rotationDegrees(Mth.lerp(pt, e.rollO, e.roll)));
        float fade = Mth.clamp((SpentInjectorEntity.LIFE - e.tickCount - pt) / 20.0F, 0.0F, 1.0F);    // 사라질 때 작아지며
        ps.scale(0.42F * fade, 0.42F * fade, 0.42F * fade);
        items.renderStatic(stack, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, ps, buf, e.level(), e.getId());
        ps.popPose();
        super.render(e, yaw, pt, ps, buf, light);
    }

    @Override public ResourceLocation getTextureLocation(SpentInjectorEntity e) { return InventoryMenu.BLOCK_ATLAS; }
}
