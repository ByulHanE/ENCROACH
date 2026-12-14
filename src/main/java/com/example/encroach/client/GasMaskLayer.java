package com.example.encroach.client;

import com.example.encroach.client.npc.CaravanPackLayer;
import com.example.encroach.item.GasMaskItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

/**
 * 방독면 아이템을 머리 칸에 쓰면 얼굴에 입체 방독면을 그림 (12/11) — 캐러밴 상인과 같은 모델(CaravanPackLayer 의 head 부위: 고무 몸통 · 밸브 · 볼 연결부 · 양 볼 필터).
 * 아이템 모델의 head 표시는 크기 0 이라 CustomHeadLayer 는 아무것도 안 그림.
 */
public class GasMaskLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
    private ModelPart mask;
    public GasMaskLayer(RenderLayerParent<T, M> p) { super(p); }

    @Override
    public void render(PoseStack pose, MultiBufferSource buf, int light, T e, float ls, float la, float pt, float age, float hy, float hp) {
        if (e.isInvisible() || !(e.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof GasMaskItem)) return;
        M m = this.getParentModel();
        if (!m.head.visible) return;
        if (mask == null) mask = Minecraft.getInstance().getEntityModels().bakeLayer(CaravanPackLayer.LAYER).getChild("head");
        pose.pushPose();
        m.head.translateAndRotate(pose);
        mask.render(pose, buf.getBuffer(RenderType.entityCutoutNoCull(CaravanPackLayer.TEX)), light, LivingEntityRenderer.getOverlayCoords(e, 0.0F));
        pose.popPose();
    }
}
