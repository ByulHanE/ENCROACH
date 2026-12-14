package com.example.encroach.compat.create.machine;

import com.example.encroach.EncroachMod;
import com.example.encroach.compat.create.machine.Machines.Kind;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.OrientedRotatingVisual;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import org.joml.Matrix4f;

import java.util.EnumMap;
import java.util.Map;

/**
 * 기계 클라 (12/8): 창 · 축 반쪽(아래, Create Visual) · 움직이는 부품(포탑 머리 · 탐조등 머리와 빛줄기 · 레이더 접시 · 칼날 · 원심 회전자 · 정화 팬).
 */
public final class MachineClient {
    private MachineClient() {}

    static PartialModel part(String n) { return PartialModel.of(EncroachMod.id("block/machine/" + n)); }
    static final Map<Kind, PartialModel> MOVING = new EnumMap<>(Kind.class);
    static {
        MOVING.put(Kind.SENTRY_TURRET, part("sentry_turret_head"));
        MOVING.put(Kind.SEARCHLIGHT, part("searchlight_head"));
        MOVING.put(Kind.INFECTED_RADAR, part("infected_radar_dish"));
        MOVING.put(Kind.BIOFUEL_REFINERY, part("biofuel_refinery_mixer"));
        MOVING.put(Kind.DOUGH_MIXER, part("dough_mixer_whisk"));
    }
    static final ResourceLocation WHITE = EncroachMod.id("textures/block/electric/white.png");

    static void init(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> { e.registerBlockEntityRenderer(Machines.BE.get(), Renderer::new); e.registerBlockEntityRenderer(Machines.EBE.get(), Renderer::new); });
        modBus.addListener((RegisterMenuScreensEvent e) -> e.register(Machines.MENU.get(), MachineScreen::new));
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLClientSetupEvent e) -> e.enqueueWork(() ->
                SimpleBlockEntityVisualizer.builder(Machines.BE.get())
                        .factory((ctx, be, pt) -> new OrientedRotatingVisual<>(ctx, be, pt, Direction.SOUTH, Direction.DOWN, Models.partial(AllPartialModels.SHAFT_HALF)))
                        .neverSkipVanillaRender().apply()));
    }

    static final class Renderer extends KineticBlockEntityRenderer<MachineBE> {
        Renderer(BlockEntityRendererProvider.Context c) { super(c); }
        @Override protected SuperByteBuffer getRotatedModel(MachineBE be, BlockState s) { return CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, s, Direction.DOWN); }

        @Override
        protected void renderSafe(MachineBE be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            if (!be.kind.elec) super.renderSafe(be, pt, ps, buf, light, overlay);                // 축 반쪽 (전기 기기는 없음)
            com.example.encroach.compat.create.electric.ElecClient.cables(be, ps, buf);        // 잠식 전선
            PartialModel pm = MOVING.get(be.kind);
            if (pm == null || be.getLevel() == null) return;
            BlockState s = be.getBlockState();
            float face = -s.getValue(MachineBlock.FACING).toYRot() + 180;        // 모델은 북쪽이 앞
            float time = be.getLevel().getGameTime() + pt;
            float spin = time * be.visSpeed() * 0.3F % 360;                     // Create 와 같은 빠르기 (RPM × 6°/초 ÷ 20)
            ps.pushPose();
            ps.translate(0.5, 0, 0.5);
            switch (be.kind) {
                case SENTRY_TURRET -> {
                    aim(be, pt);
                    ps.translate(0, 0.62, 0);
                    ps.mulPose(Axis.YP.rotationDegrees(be.cYaw));
                    ps.mulPose(Axis.XP.rotationDegrees(be.cPitch));
                    ps.translate(-0.5, -0.62, -0.5);
                }
                case SEARCHLIGHT -> {
                    float sw = s.getValue(MachineBlock.ACTIVE) ? be.sweep(pt) : 0;
                    ps.mulPose(Axis.YP.rotationDegrees(face - sw));
                    ps.translate(-0.5, 0, -0.5);
                }
                case INFECTED_RADAR, DOUGH_MIXER -> { ps.mulPose(Axis.YP.rotationDegrees(face + spin)); ps.translate(-0.5, 0, -0.5); }
                case BIOFUEL_REFINERY -> { ps.mulPose(Axis.YP.rotationDegrees(face)); ps.translate(-0.5, 0, -0.5); ps.translate(0.5, 0, 0.5); ps.mulPose(Axis.YP.rotationDegrees(spin * 0.5F)); ps.translate(-0.5, 0, -0.5); }
                default -> ps.translate(-0.5, 0, -0.5);
            }
            Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ps.last(), buf.getBuffer(RenderType.cutout()), s, pm.get(), 1, 1, 1, light, OverlayTexture.NO_OVERLAY);
            ps.popPose();
            if (be.kind == Kind.SEARCHLIGHT && s.getValue(MachineBlock.ACTIVE)) beam(be, pt, ps, buf, face);
        }
        @Override public AABB getRenderBoundingBox(MachineBE be) { return new AABB(be.getBlockPos()).inflate(be.kind == Kind.SEARCHLIGHT ? 34 : be.kind.big() ? 2 : 1); }
        @Override public boolean shouldRenderOffScreen(MachineBE be) { return be.kind == Kind.SEARCHLIGHT; }
    }

    /** 포탑 머리: 표적 쪽으로 부드럽게 (없으면 천천히 두리번) */
    static void aim(MachineBE be, float pt) {
        float wantYaw, wantPitch = 0;
        Entity t = be.targetId >= 0 ? be.getLevel().getEntity(be.targetId) : null;
        Vec3 m = Vec3.atBottomCenterOf(be.getBlockPos()).add(0, 0.62, 0);
        if (t != null) {
            Vec3 d = t.getPosition(pt).add(0, t.getBbHeight() * 0.6, 0).subtract(m);
            wantYaw = (float) Math.toDegrees(Math.atan2(-d.x, -d.z));                 // 북쪽(-z) = 0
            wantPitch = (float) Math.toDegrees(Math.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)));
        } else {
            float base = -be.getBlockState().getValue(MachineBlock.FACING).toYRot() + 180;
            wantYaw = be.visSpeed() != 0 ? base + Mth.sin((be.getLevel().getGameTime() + pt) * 0.02F) * 45 : base;
        }
        if (Float.isNaN(be.cYaw)) be.cYaw = wantYaw;
        long now = System.nanoTime();
        float dt = be.cLast == 0 ? 0.05F : Math.min(0.1F, (now - be.cLast) / 1e9F);
        be.cLast = now;
        float k = Math.min(1F, dt * (t != null ? 12F : 2F));
        be.cYaw += Mth.wrapDegrees(wantYaw - be.cYaw) * k;
        be.cPitch += (Mth.clamp(wantPitch, -35, 50) - be.cPitch) * k;
    }

    /** 탐조등 빛줄기 (12/8 2판): 빛 기둥 둘레로 얇은 판 8장을 별 모양으로 세워, 가운데(축)는 밝고 가장자리 · 끝으로 갈수록 투명하게
     *  → 겉면이 딱딱한 원뿔 대신 부옇게 퍼지는 빛. 셰이더에서도 비콘 빛줄기처럼 다룸. 닿은 자리에는 동그랗게 번진 빛 자국. */
    static void beam(MachineBE be, float pt, PoseStack ps, MultiBufferSource buf, float face) {
        var l = be.getLevel();
        Vec3 o = be.lensPos(), dir = be.beamDir(pt);
        var hit = l.clip(new net.minecraft.world.level.ClipContext(o.add(dir.scale(0.8)), o.add(dir.scale(be.lightRange())),
                net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty()));
        boolean hitSomething = hit.getType() != net.minecraft.world.phys.HitResult.Type.MISS;
        float L = (float) (hitSomething ? hit.getLocation().distanceTo(o) : be.lightRange() * 0.7);
        float flick = (0.95F + 0.05F * Mth.sin((l.getGameTime() + pt) * 0.7F)) * (be.daylight() ? 0.35F : 1F);   // 낮에는 햇빛에 묻혀 흐림
        VertexConsumer vc = buf.getBuffer(RenderType.beaconBeam(WHITE, true));
        ps.pushPose();
        ps.translate(0.5, 0.66, 0.5);
        ps.mulPose(Axis.YP.rotationDegrees(face - be.sweep(pt)));
        ps.mulPose(Axis.XP.rotationDegrees(-8));
        Matrix4f m = ps.last().pose();
        float z0 = -0.32F, z1 = z0 - L;
        float r0 = 0.12F, r1 = 0.35F + L * 0.11F;                                    // 끝에서 넓게 퍼짐
        int a0 = (int) (0x46 * flick), aMid = (int) (0x1C * flick);
        int planes = 8;
        for (int i = 0; i < planes; i++) {
            double t = Math.PI * i / planes;
            float ex = (float) Math.cos(t), ey = (float) Math.sin(t);
            for (int sgn = -1; sgn <= 1; sgn += 2) {                                   // 축 → 한쪽 가장자리 (두 번, 양쪽으로)
                float x0e = ex * r0 * sgn, y0e = ey * r0 * sgn, x1e = ex * r1 * sgn, y1e = ey * r1 * sgn;
                float zm = z0 - L * 0.45F, rm = r0 + (r1 - r0) * 0.45F;
                // 앞 절반 (렌즈 쪽 진함) + 뒤 절반 (흐려짐)
                quad(vc, m, 0, 0, z0, a0, x0e, y0e, z0, 0, ex * rm * sgn, ey * rm * sgn, zm, 0, 0, 0, zm, aMid);
                quad(vc, m, 0, 0, zm, aMid, ex * rm * sgn, ey * rm * sgn, zm, 0, x1e, y1e, z1, 0, 0, 0, z1, 0);
            }
        }
        ps.popPose();
        if (hitSomething && hit instanceof net.minecraft.world.phys.BlockHitResult bh) {                // 닿은 자리 빛 자국 (면에 붙임)
            Vec3 hp = bh.getLocation(), n = Vec3.atLowerCornerOf(bh.getDirection().getNormal());
            BlockPos bp = be.getBlockPos();
            ps.pushPose();
            ps.translate(hp.x - bp.getX() + n.x * 0.02, hp.y - bp.getY() + n.y * 0.02, hp.z - bp.getZ() + n.z * 0.02);
            Vec3 u = Math.abs(n.y) > 0.5 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
            Vec3 w = n.cross(u).normalize(); u = w.cross(n).normalize();
            float R = r1 * 1.15F;
            Matrix4f mm = ps.last().pose();
            int seg = 16, ac = (int) (0x50 * flick);
            for (int i = 0; i < seg; i++) {
                double t0 = i * Math.PI * 2 / seg, t1 = (i + 1) * Math.PI * 2 / seg;
                float ax = (float) ((u.x * Math.cos(t0) + w.x * Math.sin(t0)) * R), ay = (float) ((u.y * Math.cos(t0) + w.y * Math.sin(t0)) * R), az = (float) ((u.z * Math.cos(t0) + w.z * Math.sin(t0)) * R);
                float bx = (float) ((u.x * Math.cos(t1) + w.x * Math.sin(t1)) * R), by = (float) ((u.y * Math.cos(t1) + w.y * Math.sin(t1)) * R), bz = (float) ((u.z * Math.cos(t1) + w.z * Math.sin(t1)) * R);
                quad(vc, mm, 0, 0, 0, ac, ax, ay, az, 0, bx, by, bz, 0, 0, 0, 0, ac);
            }
            ps.popPose();
        }
    }
    /** 네 점 (위치 + 알파) 사각형 — 앞뒤 두 번 (안 잘리게) */
    static void quad(VertexConsumer vc, Matrix4f m, float x0, float y0, float z0, int a0, float x1, float y1, float z1, int a1,
                     float x2, float y2, float z2, int a2, float x3, float y3, float z3, int a3) {
        int rgb = 0xFFF0C8;
        v(vc, m, x0, y0, z0, (a0 << 24) | rgb); v(vc, m, x1, y1, z1, (a1 << 24) | rgb); v(vc, m, x2, y2, z2, (a2 << 24) | rgb); v(vc, m, x3, y3, z3, (a3 << 24) | rgb);
        v(vc, m, x3, y3, z3, (a3 << 24) | rgb); v(vc, m, x2, y2, z2, (a2 << 24) | rgb); v(vc, m, x1, y1, z1, (a1 << 24) | rgb); v(vc, m, x0, y0, z0, (a0 << 24) | rgb);
    }
    static void v(VertexConsumer vc, Matrix4f m, float x, float y, float z, int argb) {
        vc.addVertex(m, x, y, z).setColor(argb).setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0, 1, 0);
    }
}
