package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import com.example.encroach.entity.infected.SpineDartEntity;
import com.example.encroach.entity.infected.ElderShockwaveEntity;
import com.example.encroach.entity.infected.ResonanceCoreEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * 모델 없이 직접 그리는 투사체 렌더러.
 *  - 음파: 진행 방향에 수직인 하늘빛 고리 두 겹 (점점 커짐)
 *  - 스파크 충격파: 조준 중엔 입 앞 빛 덩어리, 발사되면 7칸 길이의 하얀 심 + 푸른 테
 *  - 붉은 파동 / 해일: 수평으로 퍼지는 붉은 고리 / 하얀 물보라 고리
 *  - 복어 가시: 0.6칸 길이의 가는 뼈 가시
 *  - 심연의 공명체: 반투명 뼈 껍질 속 푸른 핵. 공명할수록 밝아지고 빨리 돌며, 활성화되면 위로 빛 기둥
 */
public class BeamRenderer<T extends Entity> extends EntityRenderer<T> {
    private static final ResourceLocation TEX = EncroachMod.id("textures/entity/beam.png");

    public BeamRenderer(EntityRendererProvider.Context ctx) { super(ctx); }

    @Override public ResourceLocation getTextureLocation(T e) { return TEX; }

    @Override
    public void render(T e, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucentEmissive(TEX));
        ps.pushPose();
        if (e instanceof ElderShockwaveEntity w) {
            Vec3 dir = w.dir();
            float r = w.radius(pt), fade = 1.0F - Math.min(1.0F, (e.tickCount + pt) / 36.0F) * 0.6F;
            switch (w.kind()) {
                case ElderShockwaveEntity.SONIC -> {                                    // 진행 방향에 수직인 음파 고리 두 겹
                    orient(ps, dir);
                    ring(vc, ps.last(), r, 0.35F, 0.0F, 0.75F, 0.9F, 1.0F, 0.55F * fade);
                    ring(vc, ps.last(), r * 0.7F, 0.2F, -0.8F, 0.9F, 0.95F, 1.0F, 0.35F * fade);
                }
                case ElderShockwaveEntity.SPARK -> {
                    orient(ps, dir);
                    if (!w.firing()) box(vc, ps.last(), 0.6F, 0.6F, 0.7F, 0.9F, 1.0F, 0.9F);
                    else {
                        box(vc, ps.last(), 0.5F, 7.0F, 0.85F, 0.95F, 1.0F, 1.0F);      // 하얀 심
                        box(vc, ps.last(), 1.5F, 7.2F, 0.35F, 0.6F, 1.0F, 0.35F);      // 푸른 테
                    }
                }
                case ElderShockwaveEntity.RED -> {                                      // 수평으로 퍼지는 붉은 고리
                    ps.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90));
                    ring(vc, ps.last(), r, 1.0F, 0.0F, 1.0F, 0.1F, 0.08F, 0.6F * fade);
                    ring(vc, ps.last(), r * 0.92F, 0.5F, 0.3F, 1.0F, 0.4F, 0.3F, 0.35F * fade);
                }
                default -> {                                                            // 해일: 하얀 물보라 고리
                    ps.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90));
                    ring(vc, ps.last(), r, 1.4F, 0.0F, 0.8F, 0.92F, 1.0F, 0.55F * fade);
                    ring(vc, ps.last(), r * 0.88F, 0.8F, -0.6F, 0.4F, 0.6F, 0.8F, 0.4F * fade);
                }
            }
        } else if (e instanceof ResonanceCoreEntity c) {                                // 공명체: 뼈 껍질 속 푸른 핵, 공명할수록 밝고 빠르게 돎
            float t = e.tickCount + pt;
            float lvl = c.state() == ResonanceCoreEntity.ACTIVE ? 1.0F : c.state() == ResonanceCoreEntity.CHARGING ? c.charge() / (float) ResonanceCoreEntity.CHARGE_TICKS : 0.0F;
            ps.translate(0, 0.5 + Math.sin(t * 0.08) * 0.1, 0);
            ps.mulPose(com.mojang.math.Axis.YP.rotation(t * (0.03F + lvl * 0.25F)));
            ps.mulPose(com.mojang.math.Axis.XP.rotationDegrees(45));
            ps.translate(0, 0, 0.3);
            float pulse = 0.5F + 0.5F * (float) Math.sin(t * (0.15F + lvl * 0.6F));
            box(vc, ps.last(), 0.45F + lvl * 0.15F, 0.6F, 0.35F + lvl * 0.5F, 0.7F + lvl * 0.3F, 1.0F, 0.6F + pulse * 0.4F);   // 핵
            box(vc, ps.last(), 0.9F, 0.9F, 0.75F, 0.72F, 0.6F, 0.25F + lvl * 0.15F);                                           // 뼈 껍질(반투명)
            if (c.state() == ResonanceCoreEntity.ACTIVE) {                                 // 위로 빛 기둥
                ps.popPose(); ps.pushPose();
                ps.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-90));
                box(vc, ps.last(), 0.3F, 12.0F, 0.7F, 0.95F, 1.0F, 0.5F);
            }
        } else if (e instanceof com.example.encroach.entity.infected.boss.WormProjectile w) {      // 보스의 털(가늘고 긴 갈색 털) / 산성 덩어리(누런 초록 방울)
            Vec3 dir = e.getDeltaMovement().lengthSqr() > 1.0E-6 ? e.getDeltaMovement().normalize() : new Vec3(0, 0, 1);
            orient(ps, dir);
            if (w.kind() == com.example.encroach.entity.infected.boss.WormProjectile.BRISTLE) box(vc, ps.last(), 0.05F, 0.7F, 0.42F, 0.34F, 0.22F, 1.0F);
            else box(vc, ps.last(), 0.32F, 0.4F, 0.6F, 0.78F, 0.14F, 0.9F);
        } else if (e instanceof SpineDartEntity) {
            Vec3 dir = e.getDeltaMovement().lengthSqr() > 1.0E-6 ? e.getDeltaMovement().normalize() : new Vec3(0, 0, 1);
            orient(ps, dir);
            box(vc, ps.last(), 0.05F, 0.6F, 0.86F, 0.82F, 0.66F, 1.0F);
        }
        ps.popPose();
        super.render(e, yaw, pt, ps, buf, light);
    }

    /** 로컬 +z 가 dir 을 향하도록 회전 */
    private static void orient(PoseStack ps, Vec3 dir) {
        ps.mulPose(com.mojang.math.Axis.YP.rotation((float) Math.atan2(dir.x, dir.z)));
        ps.mulPose(com.mojang.math.Axis.XP.rotation((float) Math.asin(-dir.y)));
    }

    /** 로컬 xy 평면에 반지름 r, 폭 w 인 고리 (z 위치 z0), 양면 */
    private static void ring(VertexConsumer vc, PoseStack.Pose p, float r, float w, float z0, float cr, float cg, float cb, float a) {
        int n = 40;
        for (int i = 0; i < n; i++) {
            double a0 = i * Math.PI * 2 / n, a1 = (i + 1) * Math.PI * 2 / n;
            float ri = Math.max(0, r - w / 2), ro = r + w / 2;
            float[] q = {(float) Math.cos(a0) * ri, (float) Math.sin(a0) * ri, (float) Math.cos(a0) * ro, (float) Math.sin(a0) * ro,
                         (float) Math.cos(a1) * ro, (float) Math.sin(a1) * ro, (float) Math.cos(a1) * ri, (float) Math.sin(a1) * ri};
            for (int side = 0; side < 2; side++)
                for (int k = 0; k < 4; k++) {
                    int j = side == 0 ? k : 3 - k;
                    vc.addVertex(p, q[j * 2], q[j * 2 + 1], z0).setColor(cr, cg, cb, a).setUv(j == 1 || j == 2 ? 1 : 0, j >= 2 ? 1 : 0)
                            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(p, 0, 0, 1);
                }
        }
    }

    /** z = 0(머리) 에서 z = -len(꼬리) 까지 가로세로 w 인 상자 */
    private static void box(VertexConsumer vc, PoseStack.Pose p, float w, float len, float r, float g, float b, float a) {
        float h = w / 2;
        float[][] q = {
                {-h, -h, 0, h, -h, 0, h, h, 0, -h, h, 0},
                {-h, -h, -len, -h, h, -len, h, h, -len, h, -h, -len},
                {-h, h, 0, h, h, 0, h, h, -len, -h, h, -len},
                {-h, -h, 0, -h, -h, -len, h, -h, -len, h, -h, 0},
                {h, -h, 0, h, -h, -len, h, h, -len, h, h, 0},
                {-h, -h, 0, -h, h, 0, -h, h, -len, -h, -h, -len}};
        for (float[] f : q)
            for (int i = 0; i < 4; i++)
                vc.addVertex(p, f[i * 3], f[i * 3 + 1], f[i * 3 + 2]).setColor(r, g, b, a).setUv(i == 1 || i == 2 ? 1 : 0, i >= 2 ? 1 : 0)
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(p, 0, 1, 0);
    }
}
