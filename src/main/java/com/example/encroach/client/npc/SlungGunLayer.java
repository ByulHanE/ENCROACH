package com.example.encroach.client.npc;

import com.example.encroach.entity.npc.PmcEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * 보스 비다: 수류탄을 던지는 동안 등에 멘 RPK-16 (12/13 사용자: 총을 집어넣고 → 던진 뒤 다시 듦).
 * 서버(Vida.Brain)가 총을 BODY 칸에 넣어 두면 그 칸을 등에 그림 — 총구는 왼쪽 어깨 위 · 옆면이 등에 붙게 (TaCZ 3인칭 손 모델 그대로).
 */
public class SlungGunLayer extends RenderLayer<PmcEntity, PmcRenderer.PmcModel> {
    public SlungGunLayer(RenderLayerParent<PmcEntity, PmcRenderer.PmcModel> p) { super(p); }

    @Override
    public void render(PoseStack pose, MultiBufferSource buf, int light, PmcEntity e, float ls, float la, float pt, float age, float hy, float hp) {
        if (e.isInvisible() || !e.boss()) return;
        ItemStack st = e.getItemBySlot(EquipmentSlot.BODY);
        if (st.isEmpty()) return;
        PmcRenderer.PmcModel m = this.getParentModel();
        if (!m.body.visible) return;
        pose.pushPose();
        m.body.translateAndRotate(pose);
        pose.translate(0.0F, 0.36F, 0.24F);                                   // 등 가운데 (몸 뒤 +z)
        pose.mulPose(Axis.ZP.rotationDegrees(25.0F));                          // 비스듬히: 총구는 왼쪽 어깨 위
        pose.mulPose(Axis.YP.rotationDegrees(90.0F));                          // 옆면이 등에 붙게
        pose.mulPose(Axis.XP.rotationDegrees(-90.0F));                         // 총구를 위로
        pose.mulPose(Axis.XP.rotationDegrees(-90.0F));                         // ↓ 손에 든 것과 같은 바탕 (ItemInHandLayer)
        pose.mulPose(Axis.YP.rotationDegrees(180.0F));
        pose.translate(0.0F, 0.0F, 0.12F);                                     // 손잡이를 조금 아래로
        Minecraft.getInstance().getItemRenderer().renderStatic(e, st, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, false, pose, buf, e.level(), light,
                LivingEntityRenderer.getOverlayCoords(e, 0.0F), e.getId() + 7);
        pose.popPose();
    }
}
