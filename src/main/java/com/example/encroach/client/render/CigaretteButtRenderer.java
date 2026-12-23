package com.example.encroach.client.render;

import com.example.encroach.client.SmokeClient;
import com.example.encroach.smoke.CigaretteButtEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** 꽁초: 소품 모델 smoke_butt 을 날아가는 동안 빙글빙글, 땅에서는 옆으로 누워 굴러가다 멈춤 */
public class CigaretteButtRenderer extends EntityRenderer<CigaretteButtEntity> {
    public CigaretteButtRenderer(EntityRendererProvider.Context c) { super(c); this.shadowRadius = 0; }

    @Override
    public void render(CigaretteButtEntity e, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        ps.pushPose();
        ps.translate(0, 0.022, 0);
        ps.mulPose(Axis.YP.rotationDegrees(-e.yawR));
        float spin = Mth.lerp(pt, e.spinO, e.spin);
        if (!e.onGround()) ps.mulPose(Axis.ZP.rotationDegrees(spin * 0.7F));    // 공중: 끝을 축으로 빙글
        ps.mulPose(Axis.XP.rotationDegrees(spin));                               // 길이 방향으로 구름
        ps.scale(0.36F, 0.36F, 0.36F);
        SmokeClient.drawProp(ps, buf, "smoke_butt", net.minecraft.world.item.ItemDisplayContext.NONE, false, light);
        ps.popPose();
        super.render(e, yaw, pt, ps, buf, light);
    }

    @Override public ResourceLocation getTextureLocation(CigaretteButtEntity e) { return TextureAtlas.LOCATION_BLOCKS; }
}
