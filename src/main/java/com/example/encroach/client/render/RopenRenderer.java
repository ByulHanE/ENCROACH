package com.example.encroach.client.render;

import com.example.encroach.client.model.RopenModel;
import com.example.encroach.entity.infected.RopenEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

/** 로펜: 몸 중심(모델 기준 높이 1칸)을 히트박스 가운데(발 위 0.45칸)에 맞춰 그리고, 급강하 · 솟구칠 때 몸을 앞뒤로 기울임. 오른눈 1픽셀 발광 */
public class RopenRenderer extends SeaRenderer<RopenEntity, RopenModel<RopenEntity>> {
    public RopenRenderer(EntityRendererProvider.Context c) { super(c, new RopenModel<>(c.bakeLayer(RopenModel.LAYER_LOCATION)), "ropen", 1.0F); }

    @Override
    protected void setupRotations(RopenEntity e, PoseStack ps, float bob, float yBodyRot, float pt, float scale) {
        super.setupRotations(e, ps, bob, yBodyRot, pt, scale);
        float pitch = Mth.lerp(pt, e.xRotO, e.getXRot());
        ps.translate(0, RopenEntity.CENTER, 0);
        ps.mulPose(Axis.XP.rotationDegrees(pitch));
        ps.translate(0, -1.0, 0);                                     // 모델 몸 중심(1칸) → 히트박스 가운데
    }
}
