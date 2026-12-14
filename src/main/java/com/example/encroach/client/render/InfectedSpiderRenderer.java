package com.example.encroach.client.render;

import com.example.encroach.client.model.InfectedSpiderModel;
import com.example.encroach.entity.infected.land.InfectedSpiderEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/** 조로구모: 모델이 사망 동작을 직접 함(옆으로 안 쓰러짐). 벽을 탈 때 몸을 벽 쪽으로 세움. 그림자 1.0, 입 속 눈 · 오른 눈 발광 */
public class InfectedSpiderRenderer extends SeaRenderer<InfectedSpiderEntity, InfectedSpiderModel<InfectedSpiderEntity>> {
    public InfectedSpiderRenderer(EntityRendererProvider.Context c) { super(c, new InfectedSpiderModel<>(c.bakeLayer(InfectedSpiderModel.LAYER_LOCATION)), "infected_spider", 1.0F); }

    @Override
    protected void setupRotations(InfectedSpiderEntity e, PoseStack pose, float bob, float yBodyRot, float pt, float scale) {
        super.setupRotations(e, pose, bob, yBodyRot, pt, scale);
        float k = e.getClimb(pt);
        if (k > 0.001F) {                                                                     // 몸통 중심(높이 0.45)을 축으로 머리를 위로
            pose.translate(0, 0.45, 0);
            pose.mulPose(Axis.XP.rotationDegrees(-80.0F * k));
            pose.translate(0, -0.45, -0.25 * k);
        }
    }
}
