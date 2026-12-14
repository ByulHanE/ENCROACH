package com.example.encroach.client.render;

import com.example.encroach.client.model.AlpMiteModel;
import com.example.encroach.entity.infected.AlpMiteEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/** 알프: 모델 좌표가 실제의 4배 → 0.25 로 줄여 그림(약 0.15칸). 벽에 붙어 숨으면 배를 벽에 대고 머리를 위로, 빗나가 기절하면 뒤집힘. 등 눈 1픽셀 발광 */
public class AlpMiteRenderer extends SeaRenderer<AlpMiteEntity, AlpMiteModel<AlpMiteEntity>> {
    public AlpMiteRenderer(EntityRendererProvider.Context c) { super(c, new AlpMiteModel<>(c.bakeLayer(AlpMiteModel.LAYER_LOCATION)), "alp_mite", 0.08F); }

    @Override
    protected void scale(AlpMiteEntity e, PoseStack ps, float pt) { ps.scale(0.25F, 0.25F, 0.25F); }

    @Override
    protected void setupRotations(AlpMiteEntity e, PoseStack ps, float bob, float yBodyRot, float pt, float scale) {
        super.setupRotations(e, ps, bob, yBodyRot, pt, scale);
        if (e.state() == AlpMiteEntity.STUNNED) { ps.translate(0, 0.08, 0); ps.mulPose(Axis.ZP.rotationDegrees(180)); }
        else if (e.state() == AlpMiteEntity.HIDE && e.isNoGravity()) { ps.translate(0, 0.08, 0.02); ps.mulPose(Axis.XP.rotationDegrees(-90)); }
    }
}
