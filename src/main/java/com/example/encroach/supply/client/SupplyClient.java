package com.example.encroach.supply.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.supply.Supply;
import com.example.encroach.supply.SupplyCrateBlock;
import com.example.encroach.supply.SupplyData;
import com.example.encroach.supply.SupplyDropEntity;
import com.example.encroach.supply.SupplyEvents;
import com.example.encroach.supply.SupplyPayloads;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * 보급 이벤트 화면 (12/9 · 63): 낙하 중인 상자 + 둥근 흰 낙하산 (렌더러가 직접 그림 — 12조각 돔 · 조각마다 부풀어 오른 천 · 꼭대기 통풍구 · 아래로 말린 치마 · 줄 12가닥 → 모음점 → 상자 네 모서리)
 * + 화면 위 가운데 보급 화살표 (방향 · 거리 · 남은 시간).
 */
public final class SupplyClient {
    private SupplyClient() {}
    public static final ResourceLocation WHITE = EncroachMod.id("textures/block/electric/white.png");

    public static void init(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(Supply.DROP.get(), DropRenderer::new));
        // 12/10 · 74: 화면 위 보급 화살표 · 거리 · 남은 시간 상자는 사용자 요청으로 뺌 (방송 · 라디오 상태 글은 그대로). 되살리려면 아래 줄 주석 해제
        // modBus.addListener((RegisterGuiLayersEvent e) -> e.registerAbove(VanillaGuiLayers.BOSS_OVERLAY, EncroachMod.id("supply_hud"), SupplyClient::render));
    }

    // ================================================================== 화살표
    static SupplyPayloads.Hud state;
    static long at;
    public static void hud(SupplyPayloads.Hud m) { state = m.phase() == 0 ? null : m; at = System.currentTimeMillis(); }

    static void render(GuiGraphics g, DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        SupplyPayloads.Hud s = state;
        if (p == null || s == null || mc.options.hideGui || System.currentTimeMillis() - at > 3000) return;
        double dx = s.x() + 0.5 - p.getX(), dz = s.z() + 0.5 - p.getZ();
        int dist = (int) Math.sqrt(dx * dx + dz * dz);
        float target = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90F;
        float rel = Mth.wrapDegrees(target - p.getYRot());
        int col = 0xFF000000 | SupplyEvents.TIER_COLOR[s.tier()];
        int cx = g.guiWidth() / 2, cy = 30;
        long passed = (System.currentTimeMillis() - at) / 50;
        int left = (int) Math.max(0, s.left() - passed);
        Font f = mc.font;
        // 바탕
        g.fill(cx - 92, cy - 18, cx + 92, cy + 26, 0x90101214);
        g.fill(cx - 92, cy - 18, cx + 92, cy - 17, col);
        // 화살표 (가리키는 쪽으로 돎)
        g.pose().pushPose();
        g.pose().translate(cx, cy - 4, 0);
        g.pose().mulPose(Axis.ZP.rotationDegrees(rel));
        for (int k = 0; k <= 6; k++) g.fill(-k, -10 + k, k + 1, -9 + k, col);                    // 머리
        g.fill(-2, -3, 3, 8, col);                                                                // 몸통
        g.pose().popPose();
        Component tier = Component.translatable("supply.encroach.tier." + SupplyEvents.TIERS[s.tier()]);
        Component line = switch (s.phase()) {
            case SupplyData.COUNTDOWN -> Component.translatable("hud.encroach.supply.count", tier, String.format("%d:%02d", left / 1200, (left / 20) % 60), dist);
            case SupplyData.FALLING -> Component.translatable("hud.encroach.supply.fall", tier, dist);
            default -> Component.translatable("hud.encroach.supply.land", tier, dist, Math.max(1, left / 1200));
        };
        g.drawCenteredString(f, line, cx, cy + 12, 0xFFFFFFFF);
    }

    // ================================================================== 낙하 상자 · 낙하산
    static final class DropRenderer extends EntityRenderer<SupplyDropEntity> {
        DropRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = 0.6F; }
        @Override public ResourceLocation getTextureLocation(SupplyDropEntity e) { return WHITE; }
        @Override public boolean shouldRender(SupplyDropEntity e, net.minecraft.client.renderer.culling.Frustum f, double x, double y, double z) { return true; }

        @Override public void render(SupplyDropEntity e, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
            float t = e.tickCount + pt;
            ps.pushPose();
            ps.mulPose(Axis.YP.rotationDegrees(-e.getYRot()));
            ps.translate(0, 1.0, 0);                                                              // 흔들림 중심 = 상자 위
            ps.mulPose(Axis.XP.rotationDegrees(Mth.sin(t / 18F) * (e.torn() ? 14F : 6F)));
            ps.mulPose(Axis.ZP.rotationDegrees(Mth.cos(t / 23F) * (e.torn() ? 12F : 5F)));
            ps.translate(0, -1.0, 0);
            // 상자
            ps.pushPose();
            ps.translate(-0.5, 0, -0.5);
            BlockState st = Supply.CRATE.get().defaultBlockState().setValue(SupplyCrateBlock.TIER, e.tier()).setValue(SupplyCrateBlock.FACING, Direction.NORTH);
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(st, ps, buf, light, OverlayTexture.NO_OVERLAY);
            ps.popPose();
            // 낙하산
            VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(WHITE));
            chute(vc, ps.last(), e.torn(), t, light);
            ps.popPose();
            super.render(e, yaw, pt, ps, buf, light);
        }
    }

    static final int GORES = 12, SEG = GORES * 2, RINGS = 8;
    static final float R = 2.3F, SKIRT = 4.0F, DOME = 1.5F, CONF = 1.9F;

    /** 둥근 흰 낙하산: 조각(gore) 12개 — 이음매는 살짝 들어가고 가운데는 부풀어 오름 · 꼭대기 통풍구 · 치마는 아래 안쪽으로 말림. 찢어지면 조각 몇 개가 없고 오그라듦 */
    public static void chute(VertexConsumer vc, PoseStack.Pose pose, boolean torn, float t, int light) {
        float breathe = 1F + Mth.sin(t / 9F) * 0.025F;                                             // 바람에 천이 숨쉬듯
        float shrink = torn ? 0.62F : 1F;
        Vec3[][] g = new Vec3[RINGS + 2][SEG];
        for (int i = 0; i <= RINGS + 1; i++) {
            float u = i == 0 ? -0.12F : (i - 1) / (float) RINGS * 0.93F;                           // 0 = 말린 치마 끝 · 1 = 통풍구 가장자리
            float rr = i == 0 ? 0.92F : (float) Math.sqrt(Math.max(0, 1 - u * u));
            float y = SKIRT + (i == 0 ? -0.16F : DOME * (float) Math.sin(u * Math.PI / 2));
            for (int j = 0; j < SEG; j++) {
                double a = j * Math.PI * 2 / SEG;
                float bulge = (j % 2 == 1) ? 1.045F : 0.975F;                                       // 조각 가운데 부풂
                float r = R * rr * bulge * breathe * shrink;
                g[i][j] = new Vec3(Math.cos(a) * r, y * (torn ? 0.85F : 1F), Math.sin(a) * r);
            }
        }
        for (int i = 0; i <= RINGS; i++) for (int j = 0; j < SEG; j++) {
            int gore = j / 2;
            if (torn && (gore == 2 || gore == 7 || gore == 8) && i > 1) continue;                  // 찢어진 조각
            int c = (gore % 2 == 0 ? 0xFFF4F4EE : 0xFFE6E6DE);
            if (i == 0) c = 0xFFD8D8D0;                                                             // 말린 치마 (그늘)
            float shade = 0.82F + 0.18F * i / RINGS;                                                // 위로 갈수록 밝음
            int cc = 0xFF000000 | ((int) ((c >> 16 & 255) * shade) << 16) | ((int) ((c >> 8 & 255) * shade) << 8) | (int) ((c & 255) * shade);
            Vec3 a = g[i][j], b = g[i][(j + 1) % SEG], cq = g[i + 1][(j + 1) % SEG], d = g[i + 1][j];
            quad(vc, pose, a, b, cq, d, cc, light);
        }
        // 줄: 이음매마다 한 가닥 → 모음점 · 모음점 → 상자 네 모서리
        Vec3 conf = new Vec3(0, CONF, 0);
        int line = 0xFFB8B4A8;
        for (int j = 0; j < SEG; j += 2) {
            if (torn && (j / 2 == 2 || j / 2 == 8)) continue;
            tube(vc, pose, g[1][j], conf, 0.012F, line, light);
        }
        for (int k = 0; k < 4; k++) {
            Vec3 corner = new Vec3((k % 2 == 0 ? -0.42 : 0.42), 0.78, (k < 2 ? -0.38 : 0.38));
            tube(vc, pose, conf, corner, 0.018F, 0xFF6A6458, light);
        }
    }

    static void quad(VertexConsumer vc, PoseStack.Pose pose, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int argb, int light) {
        Vec3 n = b.subtract(a).cross(d.subtract(a));
        if (n.lengthSqr() < 1e-9) n = new Vec3(0, 1, 0);
        n = n.normalize();
        Matrix4f m = pose.pose();
        Vector3f nn = pose.normal().transform((float) n.x, (float) n.y, (float) n.z, new Vector3f());
        Vec3[] q = {a, b, c, d};
        float[][] uv = {{0, 0}, {1, 0}, {1, 1}, {0, 1}};
        for (int i = 0; i < 4; i++) {
            Vector3f p = m.transformPosition((float) q[i].x, (float) q[i].y, (float) q[i].z, new Vector3f());
            vc.addVertex(p.x, p.y, p.z, argb, uv[i][0], uv[i][1], OverlayTexture.NO_OVERLAY, light, nn.x, nn.y, nn.z);
        }
    }
    static void tube(VertexConsumer vc, PoseStack.Pose pose, Vec3 a, Vec3 b, float r, int argb, int light) {
        Vec3 d = b.subtract(a);
        if (d.lengthSqr() < 1e-8) return;
        d = d.normalize();
        Vec3 up = Math.abs(d.y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 u = d.cross(up).normalize().scale(r), v = d.cross(u).normalize().scale(r);
        Vec3[] ring = {u.add(v), u.subtract(v), u.scale(-1).subtract(v), u.scale(-1).add(v)};
        for (int i = 0; i < 4; i++) {
            Vec3 p0 = ring[i], p1 = ring[(i + 1) % 4];
            quad(vc, pose, a.add(p0), a.add(p1), b.add(p1), b.add(p0), argb, light);
        }
    }
}
