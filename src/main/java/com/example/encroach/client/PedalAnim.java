package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.compat.create.electric.PedalSeat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/**
 * 페달 자전거 타는 동작 (12/10 · 69) — 잠식 플레이어 관절(HumanRig 뼈대 · 팔꿈치 · 무릎)로 만듦.
 *  다리: 엉덩이(안장)에서 돌아가는 페달까지 두 마디 IK (허벅지 6 · 정강이 6px, 무릎은 앞으로). 오른발 = 크랭크 각, 왼발 = 반대편.
 *  팔: 어깨에서 손잡이까지 두 마디 IK (위팔 4 · 아래팔 4.5px, 팔꿈치는 아래 · 뒤로). 몸통은 앞으로 숙임, 고개는 보던 방향 그대로.
 *  3인칭: PlayerJoints.finish 에서 이 자세를 뼈대에 얹음. 1인칭: 내 다리 · 팔을 월드에 직접 그림 (바닐라 1인칭 손은 숨김).
 *  자전거 치수는 PedalSeat 상수 (모델 px, 플레이어 모델은 0.9375 배라 px 를 나눠서 씀).
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class PedalAnim {
    private PedalAnim() {}
    private static final float LEAN = 22F;                      // 몸통 숙임(도)
    private static final float THIGH = 6F, SHIN = 6F, UPPER = 4F, FORE = 4.5F;

    public static PedalSeat seat(LivingEntity e) { return e.getVehicle() instanceof PedalSeat s ? s : null; }
    public static boolean riding(LivingEntity e) { return seat(e) != null; }

    /** 지금 크랭크 각 (라디안, 부분 틱 보간) */
    public static float crank(PedalSeat s, float pt) { return Mth.lerp(pt, s.crankO, s.crank); }
    static float pt() { return Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false); }

    /** PlayerJoints.finish 의 자세 단계 (3인칭) */
    public static void pose(LivingEntity e, HumanRig.Skeleton sk) {
        PedalSeat s = seat(e);
        if (s != null) pose(sk, crank(s, pt()));
    }

    /** 뼈대에 자전거 자세를 씀 (crank = 오른발 크랭크 각) */
    public static void pose(HumanRig.Skeleton sk, float crank) {
        float[] headWorld = HumanRig.mm(sk.local[HumanRig.TORSO], sk.local[HumanRig.HEAD]);    // 보던 방향 (몸통 기준 → 모델 기준)
        float lean = LEAN * Mth.DEG_TO_RAD;
        sk.local[HumanRig.TORSO] = HumanRig.rot(lean, 0, 0);
        sk.local[HumanRig.CHEST] = HumanRig.I();
        sk.local[HumanRig.HEAD] = HumanRig.mm(HumanRig.tr(sk.local[HumanRig.TORSO]), headWorld);
        // ---- 다리: 엉덩이 기준 페달 (모델 px: 아래 +, 앞 +)
        leg(sk, HumanRig.THIGH_R, HumanRig.LEG_R, -crank, -1);
        leg(sk, HumanRig.THIGH_L, HumanRig.LEG_L, -crank + Mth.PI, 1);
        // ---- 팔: 어깨 → 손잡이
        float bob = Mth.sin(crank * 2) * 0.25F;                 // 페달 따라 몸이 살짝 흔들림
        for (int side = -1; side <= 1; side += 2) {
            int arm = side < 0 ? HumanRig.ARM_R : HumanRig.ARM_L, hand = side < 0 ? HumanRig.HAND_R : HumanRig.HAND_L;
            float shUp = 1 + 9 * Mth.cos(lean) + bob, shFwd = 9 * Mth.sin(lean);                 // 어깨 (허리 관절 1px 위에서 9px)
            float gUp = (PedalSeat.GRIP_Y - PedalSeat.SEAT_Y) / PedalSeat.SCALE, gFwd = (PedalSeat.SEAT_Z - PedalSeat.GRIP_Z) / PedalSeat.SCALE;
            float down = shUp - gUp, fwd = gFwd - shFwd;
            float[] ik = ik(down, fwd, UPPER, FORE);
            // 팔꿈치는 아래 · 뒤로: 위팔 = 목표선 - α, 아래팔이 앞으로 접힘. 모델 축: 앞 = 음수 xRot · 가슴이 숙인 만큼 빼 줌
            float upperFwd = ik[0] - ik[1];
            sk.local[HumanRig.SHOULDER_R + (side < 0 ? 0 : 5)] = HumanRig.I();
            sk.local[arm] = HumanRig.rot(-upperFwd - lean, 0, side * 0.08F);
            sk.local[hand] = HumanRig.rot(-ik[2], 0, 0);
        }
        sk.fk();
    }
    /** 한쪽 다리: th = 페달 각 (크랭크 중심 기준, 0 = 앞쪽 수평) */
    private static void leg(HumanRig.Skeleton sk, int thigh, int knee, float th, int side) {
        float py = PedalSeat.CRANK_Y + PedalSeat.CRANK_R * Mth.sin(th) + 0.5F;          // 페달 윗면 (블록 px)
        float pz = PedalSeat.CRANK_Z - PedalSeat.CRANK_R * Mth.cos(th);
        float down = (PedalSeat.SEAT_Y - py) / PedalSeat.SCALE, fwd = (PedalSeat.SEAT_Z - pz) / PedalSeat.SCALE;
        float[] ik = ik(down, fwd, THIGH, SHIN);
        // 무릎은 앞으로: 허벅지 = 목표선 + α, 정강이가 뒤로 접힘(무릎 굽힘 = 양수)
        sk.local[thigh] = HumanRig.rot(-(ik[0] + ik[1]), 0, side * 0.03F);
        sk.local[knee] = HumanRig.rot(ik[2], 0, 0);
    }
    /** 두 마디 IK (평면): 아래 · 앞 거리 → {목표선 각(아래에서 앞으로), 첫 마디가 목표선과 벌어진 각, 관절 굽힘} (라디안) */
    static float[] ik(float down, float fwd, float a, float b) {
        float d = Mth.clamp(Mth.sqrt(down * down + fwd * fwd), Math.abs(a - b) + 0.01F, a + b - 0.01F);
        float phi = (float) Math.atan2(fwd, down);
        float alpha = (float) Math.acos(Mth.clamp((a * a + d * d - b * b) / (2 * a * d), -1, 1));
        float gamma = (float) Math.acos(Mth.clamp((a * a + b * b - d * d) / (2 * a * b), -1, 1));
        return new float[]{phi, alpha, Mth.PI - gamma};
    }

    // ================================================================ 1인칭: 내 다리 · 팔을 월드에 그림
    @SubscribeEvent
    public static void hand(RenderHandEvent e) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p != null && riding(p)) e.setCanceled(true);          // 손은 아래에서 자전거 손잡이를 잡은 채로 그림
    }

    @SubscribeEvent
    public static void level(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || !mc.options.getCameraType().isFirstPerson() || p.isInvisible()) return;
        PedalSeat s = seat(p);
        if (s == null || !(mc.getEntityRenderDispatcher().getRenderer(p) instanceof PlayerRenderer r)) return;
        float pt = e.getPartialTick().getGameTimeDeltaPartialTick(false);
        PlayerModel<AbstractClientPlayer> m = r.getModel();
        ModelPart[] parts = {m.rightArm, m.leftArm, m.rightLeg, m.leftLeg, m.rightSleeve, m.leftSleeve, m.rightPants, m.leftPants, m.body, m.head};
        PartPose[] saved = new PartPose[parts.length * 2];
        for (int i = 0; i < parts.length; i++) {
            saved[i * 2] = parts[i].storePose();
            ModelPart lo = PlayerJoints.lower(parts[i]);
            saved[i * 2 + 1] = lo != null ? lo.storePose() : null;
        }
        boolean slim = p.getSkin().model() == net.minecraft.client.resources.PlayerSkin.Model.SLIM;
        HumanRig.Skeleton sk = new HumanRig.Skeleton(slim);
        pose(sk, crank(s, pt));
        sk.apply(m.head, m.body, m.rightArm, m.leftArm, m.rightLeg, m.leftLeg);
        copy(m.rightSleeve, m.rightArm); copy(m.leftSleeve, m.leftArm); copy(m.rightPants, m.rightLeg); copy(m.leftPants, m.leftLeg);

        PoseStack ps = e.getPoseStack();
        Vec3 cam = e.getCamera().getPosition();
        ps.pushPose();
        ps.translate(Mth.lerp(pt, p.xo, p.getX()) - cam.x, Mth.lerp(pt, p.yo, p.getY()) - cam.y, Mth.lerp(pt, p.zo, p.getZ()) - cam.z);
        ps.mulPose(Axis.YP.rotationDegrees(180.0F - Mth.rotLerp(pt, p.yBodyRotO, p.yBodyRot)));
        ps.scale(-1.0F, -1.0F, 1.0F);
        ps.scale(PedalSeat.SCALE, PedalSeat.SCALE, PedalSeat.SCALE);
        ps.translate(0.0F, -1.501F, 0.0F);
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        RenderType rt = RenderType.entityTranslucent(p.getSkin().texture());
        VertexConsumer vc = buf.getBuffer(rt);
        int light = mc.getEntityRenderDispatcher().getPackedLightCoords(p, pt);
        for (ModelPart part : new ModelPart[]{m.rightLeg, m.leftLeg, m.rightArm, m.leftArm}) part.render(ps, vc, light, OverlayTexture.NO_OVERLAY);
        for (ModelPart part : new ModelPart[]{m.rightPants, m.leftPants, m.rightSleeve, m.leftSleeve}) if (part.visible) part.render(ps, vc, light, OverlayTexture.NO_OVERLAY);
        buf.endBatch(rt);
        ps.popPose();

        for (int i = 0; i < parts.length; i++) {                     // 3인칭 · 다른 화면에 영향 없게 되돌림
            parts[i].loadPose(saved[i * 2]);
            ModelPart lo = PlayerJoints.lower(parts[i]);
            if (lo != null && saved[i * 2 + 1] != null) lo.loadPose(saved[i * 2 + 1]);
        }
    }
    private static void copy(ModelPart outer, ModelPart part) {
        outer.copyFrom(part);
        ModelPart a = PlayerJoints.lower(part), b = PlayerJoints.lower(outer);
        if (a != null && b != null) b.loadPose(a.storePose());
    }
}
