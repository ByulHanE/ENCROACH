package com.example.encroach.compat.create.electric;

import com.example.encroach.EncroachMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.OrientedRotatingVisual;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * 전기 (12/8) 클라: 전선 그리기(늘어진 고무 전선 · 벽 클립), 배선 중 미리보기, 전선을 들면 단자 표시(빨강 입력 · 파랑 출력),
 * 풍력 날개 · 충전 중인 아이템, Create 축(반쪽 축 Visual).
 */
public final class ElecClient {
    private ElecClient() {}
    static final ResourceLocation WHITE = EncroachMod.id("textures/block/electric/white.png");

    static void init(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
            e.registerBlockEntityRenderer(Electric.DEVICE_BE.get(), DeviceRenderer::new);
            e.registerBlockEntityRenderer(Electric.KINETIC_BE.get(), KineticRenderer::new);
            e.registerEntityRenderer(Electric.PEDAL_SEAT.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);   // 보이지 않는 안장 (12/10 · 69)
        });
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLClientSetupEvent e) -> e.enqueueWork(() ->
                SimpleBlockEntityVisualizer.builder(Electric.KINETIC_BE.get()).factory(OrientedRotatingVisual.of(AllPartialModels.SHAFT_HALF)).neverSkipVanillaRender().apply()));
        modBus.addListener((net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Block e) -> e.register((st, lvl, pos, tint) ->      // 잔디로 덮인 지중 전선: 잔디 색
                tint == 0 && st.getValue(BuriedCableBlock.COVER) == BuriedCableBlock.Cover.GRASS_BLOCK
                        ? (lvl != null && pos != null ? net.minecraft.client.renderer.BiomeColors.getAverageGrassColor(lvl, pos) : net.minecraft.world.level.GrassColor.getDefaultColor()) : -1,
                Electric.BURIED_CABLE.get()));
        NeoForge.EVENT_BUS.addListener(ElecClient::world);
    }

    // ---------------------------------------------------------------- 블록 엔티티 그리기
    static final class DeviceRenderer extends SafeBlockEntityRenderer<DeviceBE> {
        DeviceRenderer(BlockEntityRendererProvider.Context c) {}
        @Override public int getViewDistance() { return com.example.encroach.client.BeLod.viewDistance(); }
        @Override
        protected void renderSafe(DeviceBE be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            cables(be, ps, buf);
            if (be.kind == DeviceBlock.Kind.WIND) rotor(be, pt, ps, buf, light);
            if (be.kind == DeviceBlock.Kind.PEDAL_GEN) pedals(be, pt, ps, buf, light);
            if (be.kind == DeviceBlock.Kind.MICROWAVE) item(be, be.slot, ps, buf, light, 0.1, -0.29, 0.02, 0.28F, false);      // 문 창 너머 안쪽
            if (be.kind == DeviceBlock.Kind.SEALER) item(be, be.slot, ps, buf, light, 0.0, -0.27, -0.02, 0.32F, true);         // 투명 뚜껑 아래
            if (be.kind == DeviceBlock.Kind.GRILL)
                for (int i = 0; i < 4; i++) item(be, be.grill[i], ps, buf, light, (i % 2 == 0 ? -0.2 : 0.2), -0.22, (i < 2 ? -0.2 : 0.2), 0.3F, true);
            if (be.kind == DeviceBlock.Kind.CHARGER && !be.charging.isEmpty()) {
                ps.pushPose();
                ps.translate(0.5, 0.5, 0.5);
                ps.mulPose(Axis.YP.rotationDegrees(-be.facing().toYRot()));
                ps.translate(0, 0.02, 0.05); ps.mulPose(Axis.XP.rotationDegrees(90)); ps.scale(0.45F, 0.45F, 0.45F);
                Minecraft.getInstance().getItemRenderer().renderStatic(be.charging, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, ps, buf, be.getLevel(), 0);
                ps.popPose();
            }
        }
        /** 생활 기기 위 · 안 물건 (북쪽 기준 x · y(블록 가운데 0) · z, 눕힘) */
        private static void item(DeviceBE be, ItemStack st, PoseStack ps, MultiBufferSource buf, int light, double x, double y, double z, float sc, boolean flat) {
            if (st == null || st.isEmpty()) return;
            ps.pushPose();
            ps.translate(0.5, 0.5, 0.5);
            ps.mulPose(Axis.YP.rotationDegrees(-be.facing().toYRot()));
            ps.translate(x, y, z);
            if (flat) ps.mulPose(Axis.XP.rotationDegrees(90));
            ps.scale(sc, sc, sc);
            Minecraft.getInstance().getItemRenderer().renderStatic(st, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, ps, buf, be.getLevel(), 0);
            ps.popPose();
        }
        @Override public AABB getRenderBoundingBox(DeviceBE be) { return box(be, be.kind == DeviceBlock.Kind.WIND ? 1.6 : 0.2); }
    }
    static final class KineticRenderer extends KineticBlockEntityRenderer<KineticElecBE> {
        KineticRenderer(BlockEntityRendererProvider.Context c) { super(c); }
        @Override public int getViewDistance() { return com.example.encroach.client.BeLod.viewDistance(); }
        @Override protected SuperByteBuffer getRotatedModel(KineticElecBE be, BlockState state) { return CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state); }
        @Override
        protected void renderSafe(KineticElecBE be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            super.renderSafe(be, pt, ps, buf, light, overlay);
            cables(be, ps, buf);
        }
        @Override public AABB getRenderBoundingBox(KineticElecBE be) { return box(be, 0.2); }
    }
    static AABB box(ElecHolder h, double grow) {
        AABB bb = new AABB(h.pos()).inflate(grow);
        for (int i = 0; i < h.node().spec.outs(); i++) { Vec3 q = h.node().portPos(true, i); bb = bb.minmax(new AABB(q, q).inflate(0.5)); }   // 높은 단자 (전신주)
        for (Cable c : h.node().out) {
            if (c == null) continue;
            for (Vec3 p : c.points()) bb = bb.minmax(new AABB(p, p).inflate(0.5));
            bb = bb.minmax(new AABB(c.to()));
        }
        return bb;
    }

    // ---------------------------------------------------------------- 전선
    static List<Vec3> path(Level l, ElecHolder h, int port, Cable c) {
        List<Vec3> pts = new ArrayList<>();
        pts.add(h.node().portPos(true, port));
        pts.addAll(c.points());
        ElecNode t = Electric.nodeAt(l, c.to());
        pts.add(t != null && c.toPort() < t.spec.ins() ? t.portPos(false, c.toPort()) : Vec3.atCenterOf(c.to()));
        return pts;
    }
    public static void cables(ElecHolder h, PoseStack ps, MultiBufferSource buf) {
        Level l = Minecraft.getInstance().level;
        if (l == null) return;
        VertexConsumer vc = buf.getBuffer(RenderType.entitySolid(WHITE));
        Vec3 o = Vec3.atLowerCornerOf(h.pos());
        for (int i = 0; i < h.node().out.length; i++) {
            Cable c = h.node().out[i];
            if (c == null) continue;
            List<Vec3> pts = path(l, h, i, c);
            polyline(vc, ps.last(), l, pts, o, 0.028F, 0xFF1C1C1E, true);
            for (Vec3 a : c.points()) cubeL(vc, ps.last(), a.subtract(o), 0.045F, 0xFF8A8E92, LevelRenderer.getLightColor(l, BlockPos.containing(a)));   // 벽 클립
        }
    }
    /** 점들을 잇는 고무 전선 (sag: 허공 구간은 살짝 늘어짐) */
    static void polyline(VertexConsumer vc, PoseStack.Pose pose, Level l, List<Vec3> pts, Vec3 o, float r, int argb, boolean sag) {
        for (int k = 0; k + 1 < pts.size(); k++) {
            Vec3 a = pts.get(k), b = pts.get(k + 1);
            double len = a.distanceTo(b);
            int n = sag && len > 1.2 ? Math.min(12, (int) (len * 2)) : 1;
            double s = sag ? Math.min(0.3, len * 0.03) * (1 - Math.abs(b.y - a.y) / Math.max(len, 1e-3)) : 0;
            Vec3 prev = a;
            for (int i = 1; i <= n; i++) {
                double t = (double) i / n;
                Vec3 p = a.lerp(b, t).subtract(0, s * 4 * t * (1 - t), 0);
                int light = LevelRenderer.getLightColor(l, BlockPos.containing(prev.lerp(p, 0.5)));
                tube(vc, pose, prev.subtract(o), p.subtract(o), r, argb, light);
                prev = p;
            }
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
            Vec3 nn = p0.add(p1).normalize();
            quad(vc, pose, a.add(p0), a.add(p1), b.add(p1), b.add(p0), nn, argb, light);
        }
    }
    static void cubeL(VertexConsumer vc, PoseStack.Pose pose, Vec3 c, float r, int argb, int light) {
        for (Direction f : Direction.values()) {
            Vec3 n = Vec3.atLowerCornerOf(f.getNormal());
            Vec3 u = Math.abs(n.y) > 0.5 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
            Vec3 v = n.cross(u);
            Vec3 m = c.add(n.scale(r));
            quad(vc, pose, m.add(u.scale(-r)).add(v.scale(-r)), m.add(u.scale(r)).add(v.scale(-r)), m.add(u.scale(r)).add(v.scale(r)), m.add(u.scale(-r)).add(v.scale(r)), n, argb, light);
        }
    }
    static void quad(VertexConsumer vc, PoseStack.Pose pose, Vec3 a, Vec3 b, Vec3 c, Vec3 d, Vec3 n, int argb, int light) {
        Matrix4f m = pose.pose();
        Vector3f nn = pose.normal().transform((float) n.x, (float) n.y, (float) n.z, new Vector3f());
        Vec3[] ps = {a, b, c, d};
        float[][] uv = {{0, 0}, {1, 0}, {1, 1}, {0, 1}};
        for (int i = 0; i < 4; i++) {
            Vector3f p = m.transformPosition((float) ps[i].x, (float) ps[i].y, (float) ps[i].z, new Vector3f());
            vc.addVertex(p.x, p.y, p.z, argb, uv[i][0], uv[i][1], OverlayTexture.NO_OVERLAY, light, nn.x, nn.y, nn.z);
        }
        for (int i = 3; i >= 0; i--) {                                                         // 뒷면도 (안 보이는 면 없게)
            Vector3f p = m.transformPosition((float) ps[i].x, (float) ps[i].y, (float) ps[i].z, new Vector3f());
            vc.addVertex(p.x, p.y, p.z, argb, uv[i][0], uv[i][1], OverlayTexture.NO_OVERLAY, light, -nn.x, -nn.y, -nn.z);
        }
    }

    // ---------------------------------------------------------------- 풍력 날개
    static void rotor(DeviceBE be, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        Level l = be.getLevel();
        float speed = l == null ? 0 : be.windRate() * 0.9F;
        float ang = ((l == null ? 0 : l.getGameTime()) + pt) * speed % 360;
        VertexConsumer vc = buf.getBuffer(RenderType.entitySolid(WHITE));
        ps.pushPose();
        ps.translate(0.5, 0.78, 0.5);
        ps.mulPose(Axis.YP.rotationDegrees(-be.facing().toYRot() + 180));
        ps.translate(0, 0, -0.36);                                                              // 앞 (모델 앞쪽 허브)
        ps.mulPose(Axis.ZP.rotationDegrees(ang));
        cubeL(vc, ps.last(), Vec3.ZERO, 0.08F, 0xFFD8D8D2, light);
        for (int k = 0; k < 3; k++) {
            ps.pushPose();
            ps.mulPose(Axis.ZP.rotationDegrees(k * 120));
            PoseStack.Pose p = ps.last();
            float w = 0.07F, t = 0.012F, L = 1.35F;
            Vec3 a = new Vec3(0, 0.06, 0), b = new Vec3(0, L, 0);
            for (float s : new float[]{-1, 1}) quad(vc, p, a.add(-w, 0, s * t), a.add(w, 0, s * t), b.add(w * 0.4, 0, s * t), b.add(-w * 0.4, 0, s * t), new Vec3(0, 0, s), 0xFFEDEDE6, light);
            quad(vc, p, a.add(w, 0, -t), a.add(w, 0, t), b.add(w * 0.4, 0, t), b.add(w * 0.4, 0, -t), new Vec3(1, 0, 0), 0xFFC8C8C0, light);
            ps.popPose();
        }
        ps.popPose();
    }

    /** 페달 자전거 크랭크 · 페달 (12/10 · 69): 탄 사람이 밟는 동안 PedalSeat 의 크랭크 각으로 돎 — 다리 동작(client.PedalAnim)과 같은 각.
     *  모델 px(북쪽 = 앞) 기준: 크랭크 중심 (8, 5, 7) · 반지름 2.6 · 오른쪽 = x 큰 쪽(탄 사람의 오른발) */
    static void pedals(DeviceBE be, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        Level l = be.getLevel();
        if (l != null) {
            var seats = l.getEntitiesOfClass(PedalSeat.class, new AABB(be.getBlockPos()).inflate(0.4));
            if (!seats.isEmpty()) be.crankShow = Mth.lerp(pt, seats.get(0).crankO, seats.get(0).crank);
        }
        float th0 = -be.crankShow;
        VertexConsumer vc = buf.getBuffer(RenderType.entitySolid(WHITE));
        ps.pushPose();
        ps.translate(0.5, 0.5, 0.5);
        ps.mulPose(Axis.YP.rotationDegrees(-be.facing().toYRot() + 180));
        ps.translate(0, (PedalSeat.CRANK_Y - 8) / 16.0, (PedalSeat.CRANK_Z - 8) / 16.0);
        float R = PedalSeat.CRANK_R / 16F, px = 1 / 16F;
        boxL(vc, ps.last(), -1.2F * px, -0.45F * px, -0.45F * px, 1.2F * px, 0.45F * px, 0.45F * px, 0xFFB8BEC4, light);   // 축
        for (int side = 0; side < 2; side++) {
            float th = th0 + (side == 0 ? 0 : Mth.PI), sx = side == 0 ? 1 : -1;
            float ax0 = sx > 0 ? 0.5F * px : -1.2F * px, ax1 = sx > 0 ? 1.2F * px : -0.5F * px;
            ps.pushPose();
            ps.mulPose(Axis.XP.rotation(th));
            boxL(vc, ps.last(), ax0, -0.4F * px, -R - 0.3F * px, ax1, 0.4F * px, 0.4F * px, 0xFFB8BEC4, light);            // 크랭크 팔
            ps.popPose();
            float py = R * Mth.sin(th), pz = -R * Mth.cos(th);
            float x0 = sx > 0 ? 1.2F * px : -3.8F * px, x1 = sx > 0 ? 3.8F * px : -1.2F * px;
            boxL(vc, ps.last(), x0, py - 0.35F * px, pz - 1.3F * px, x1, py + 0.35F * px, pz + 1.3F * px, 0xFF1E1E22, light);   // 페달 (늘 수평)
            boxL(vc, ps.last(), x0 + 0.2F * px, py + 0.35F * px, pz - 1.1F * px, x1 - 0.2F * px, py + 0.45F * px, pz + 1.1F * px, 0xFF3A3E44, light);
        }
        ps.popPose();
    }
    /** 상자 (블록 단위, 지금 틀 기준) */
    static void boxL(VertexConsumer vc, PoseStack.Pose p, float x0, float y0, float z0, float x1, float y1, float z1, int argb, int light) {
        Vec3 a = new Vec3(x0, y0, z0), b = new Vec3(x1, y0, z0), c = new Vec3(x1, y1, z0), d = new Vec3(x0, y1, z0);
        Vec3 e = new Vec3(x0, y0, z1), f = new Vec3(x1, y0, z1), g = new Vec3(x1, y1, z1), h = new Vec3(x0, y1, z1);
        int dark = (argb & 0xFF000000) | (((argb >> 16 & 255) * 3 / 4) << 16) | (((argb >> 8 & 255) * 3 / 4) << 8) | ((argb & 255) * 3 / 4);
        quad(vc, p, d, c, b, a, new Vec3(0, 0, -1), dark, light);
        quad(vc, p, e, f, g, h, new Vec3(0, 0, 1), dark, light);
        quad(vc, p, a, e, h, d, new Vec3(-1, 0, 0), dark, light);
        quad(vc, p, b, c, g, f, new Vec3(1, 0, 0), dark, light);
        quad(vc, p, d, h, g, c, new Vec3(0, 1, 0), argb, light);
        quad(vc, p, a, b, f, e, new Vec3(0, -1, 0), dark, light);
    }

    // ---------------------------------------------------------------- 배선 중 미리보기 · 단자 표시
    private static void world(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        ItemStack held = mc.player.getMainHandItem();
        if (!(held.getItem() instanceof WireItem) && !(held.getItem() instanceof WireCutterItem)) {
            held = mc.player.getOffhandItem();
            if (!(held.getItem() instanceof WireItem) && !(held.getItem() instanceof WireCutterItem)) return;
        }
        Vec3 cam = e.getCamera().getPosition();
        PoseStack ps = e.getPoseStack();
        ps.pushPose();
        ps.translate(-cam.x, -cam.y, -cam.z);
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        RenderType rt = RenderType.entityTranslucent(WHITE);
        VertexConsumer vc = buf.getBuffer(rt);
        int full = 0xF000F0;
        for (ElecHolder h : List.copyOf(ElecClientHooks.LOADED)) {                              // 단자: 빨강 입력 · 파랑 출력 (꽂혀 있으면 흐리게)
            if (h.pos().distSqr(mc.player.blockPosition()) > 16 * 16) continue;
            ElecNode n = h.node();
            for (int i = 0; i < n.spec.ins(); i++) cubeL(vc, ps.last(), n.portPos(false, i), 0.06F, n.inFrom[i] == null ? 0xE0FF3A3A : 0x90603030, full);
            for (int i = 0; i < n.spec.outs(); i++) cubeL(vc, ps.last(), n.portPos(true, i), 0.06F, n.out[i] == null ? 0xE03A8AFF : 0x90304060, full);
        }
        WireItem.Route r = held.getItem() instanceof WireItem ? WireItem.route(held) : null;
        if (r != null) {
            ElecNode src = Electric.nodeAt(mc.level, r.from());
            if (src != null && r.port() < src.spec.outs()) {
                List<Vec3> pts = new ArrayList<>();
                pts.add(src.portPos(true, r.port()));
                pts.addAll(r.pts());
                HitResult hr = mc.hitResult;
                int col = 0xE0F2C21E;
                if (hr instanceof BlockHitResult bh && hr.getType() == HitResult.Type.BLOCK) {
                    ElecNode t = Electric.nodeAt(mc.level, bh.getBlockPos());
                    WireItem.Hit in = t == null || t == src ? null : WireItem.nearestPort(t, bh.getDirection(), bh.getLocation(), false);
                    Vec3 end = in != null ? in.pos() : bh.getLocation().add(Vec3.atLowerCornerOf(bh.getDirection().getNormal()).scale(0.035));
                    if (in != null) col = 0xE04AE05A;
                    pts.add(end);
                }
                if (Cable.length(pts.get(0), pts.subList(1, pts.size()), null) > WireItem.maxLen(src, null)) col = 0xE0FF4040;
                polyline(vc, ps.last(), mc.level, pts, Vec3.ZERO, 0.022F, col, false);
                for (Vec3 a : r.pts()) cubeL(vc, ps.last(), a, 0.045F, 0xF0B0B4B8, full);
            }
        }
        ps.popPose();
        buf.endBatch(rt);
    }
}
