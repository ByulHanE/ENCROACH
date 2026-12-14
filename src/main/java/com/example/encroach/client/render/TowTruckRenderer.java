package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import com.example.encroach.entity.prop.TowTruckEntity;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * 견인차 소품 그리기 (12/12). geo 모델을 미리 사각형으로 구운 목록(assets/encroach/baked/tow_truck.quads.json (geo/ 폴더는 GeckoLib 이 모두 읽어서 안 됨, 12/12))을 그대로 그림.
 * 사각형 = 꼭짓점 4개(x y z u v, 블록 단위 · 차 가운데 원점 · 앞 −z) + 법선 — tools/mobdocs/gangs/tow_truck_bake.py 가 만듦.
 */
public class TowTruckRenderer extends EntityRenderer<TowTruckEntity> {
    public static final ResourceLocation QUADS = EncroachMod.id("baked/tow_truck.quads.json");
    public static final ResourceLocation TEX = EncroachMod.id("textures/entity/prop/tow_truck.png");
    private static float[] data;          // 사각형마다 23개 (4 × 5 + 법선 3)

    public TowTruckRenderer(EntityRendererProvider.Context ctx) { super(ctx); this.shadowRadius = 1.6F; }

    private static float[] load() {
        if (data != null) return data;
        try {
            var res = Minecraft.getInstance().getResourceManager().getResource(QUADS);
            if (res.isEmpty()) return data = new float[0];
            try (var rd = res.get().openAsReader()) {
                JsonObject o = JsonParser.parseReader(rd).getAsJsonObject();
                JsonArray qs = o.getAsJsonArray("quads");
                float[] f = new float[qs.size() * 23];
                for (int i = 0; i < qs.size(); i++) {
                    JsonArray q = qs.get(i).getAsJsonArray();
                    for (int k = 0; k < 23; k++) f[i * 23 + k] = q.get(k).getAsFloat();
                }
                return data = f;
            }
        } catch (Exception ex) {
            System.err.println("[잠식] 견인차 모델을 못 읽음: " + ex);
            return data = new float[0];
        }
    }

    @Override
    public void render(TowTruckEntity e, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        float[] f = load();
        ps.pushPose();
        ps.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        PoseStack.Pose last = ps.last();
        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(TEX));
        for (int i = 0; i + 23 <= f.length; i += 23) {
            float nx = f[i + 20], ny = f[i + 21], nz = f[i + 22];
            for (int k = 0; k < 4; k++) {
                int b = i + k * 5;
                vc.addVertex(last, f[b], f[b + 1], f[b + 2]).setColor(255, 255, 255, 255).setUv(f[b + 3], f[b + 4])
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(last, nx, ny, nz);
            }
        }
        ps.popPose();
        super.render(e, yaw, pt, ps, buf, light);
    }

    @Override public ResourceLocation getTextureLocation(TowTruckEntity e) { return TEX; }
}
