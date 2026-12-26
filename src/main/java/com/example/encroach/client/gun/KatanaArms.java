package com.example.encroach.client.gun;

import com.example.encroach.client.PlayerJoints;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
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
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelPart;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;

/**
 * 잠식 근접무기 1인칭 관절 팔 (2026-12-20: 카타나 · 소방도끼 · 야구 방망이 → 잠식 근접무기 전부): TaCZ 가 손 뼈 자리에 곧은 팔을 그리는 대신
 * (RenderHelper.renderFirstPersonArm → mixin), 잠식 관절 팔(PlayerJoints 위팔 · 아래팔)로 어깨(화면 밖 고정) → 팔꿈치(바깥 아래) →
 * 손바닥(곧은 팔이 쥐던 자리 = 그 무기 1인칭 동작의 손 뼈)을 이음 — 동작마다 손 뼈를 그대로 따라감.
 * 어깨 · 마디 길이 · 팔꿈치 방향은 바이저 손 1인칭 관절 팔과 같은 값.
 * 카타나 손목 (2026-12-26): 손 뼈의 y축 = 손끝 쪽(손잡이를 쥔 주먹의 방향). 아래팔은 어깨 → 팔꿈치 → 손목으로 따로 잇고,
 * 손목 아래 손은 손 뼈 방향 그대로 그려서 손이 손잡이를 따라 돎 (1인칭 katana.animation.json 과 한 벌).
 * 손이 팔 길이보다 멀면 아래팔 · 손은 제 길이 그대로 두고 위팔(화면 밖 쪽)만 늘림. 동작이 손을 숨긴 틀(손 뼈 크기 0)은 팔을 안 그림.
 */
@EventBusSubscriber(modid = "encroach", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class KatanaArms {
    /**
     * 손 그리기 바탕 (2026-12-21 택기어 — 1인칭 팔이 안 보이던 원인 수정).
     * 1.21 의 손 그리기는 PoseStack 맨 아래에 "카메라 회전의 역행렬(+화면 흔들림)"을 깔고, 대신 모델뷰 행렬에 카메라 회전을 넣음.
     * 예전 코드는 팔을 빈 PoseStack(단위 행렬)로 그려서 팔에 카메라 회전이 한 번 더 걸림 → 보는 방향에 따라 팔이 화면 밖으로 사라짐.
     * 이제 손 그리기 사건 맨 처음의 바탕 행렬을 받아 두고, 카메라 공간 ↔ 그리기 공간을 그 행렬로 오감.
     */
    private static final Matrix4f BASE = new Matrix4f();
    /**
     * 2026-12-21 (GitHub 관리 요청 ②-A 점검): 바탕 행렬을 받은 화면 번호. 이번 화면에 받은 것만 씀.
     * TaCZ 의 손 그리기 처리기가 우리 처리기보다 먼저 불리면 BASE 는 앞 화면의 것 (카메라를 돌리는 중엔 팔이 한 화면 늦게 따라와 어긋남)
     * → 그때는 모델뷰 행렬의 역행렬을 씀. 1.21 손 그리기에서 모델뷰 = 카메라 회전, PoseStack 바탕 = 그 역행렬이라
     *   둘 다 같은 카메라 공간을 줌 (모델뷰 쪽은 어깨가 화면 흔들림을 안 따라갈 뿐).
     */
    private static long frame, baseFrame = -1L;

    @SubscribeEvent
    public static void countFrame(RenderFrameEvent.Pre event) {
        frame++;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public static void captureBase(RenderHandEvent event) {
        BASE.set(event.getPoseStack().last().pose());
        baseFrame = frame;
    }

    private static final float UPPER = 0.45F, LOWER = 0.55F, PALM = 0.47F;   // 위팔 · 아래팔 길이, 팔꿈치 → 손바닥 (블록)
    private static final Vector3f SHOULDER = new Vector3f(0.46F, -0.62F, -0.04F);
    private static final Vector3f POLE = new Vector3f(0.8F, -0.6F, 0.0F);     // 팔꿈치가 빠지는 쪽 (바깥 아래)
    /** 곧은 팔 (어깨 축 (∓5, 2, 0)px, 상자 가운데 x ∓1) 의 손바닥: 어깨 아래 4 + 5.1 px */
    private static final float PALM_X = 6.0F, PALM_Y = 11.1F;


    /** 카타나 팔: 기본 1인칭 팔(ItemInHandRenderer.renderPlayerArm)의 어깨 끝 자리. x 는 고정, y 와 z 는 손 기준 (블록) */
    private static final float VANILLA_X = 0.475F, VANILLA_Y = 0.33125F, VANILLA_Z = 0.53125F;
    /** 팔꿈치 → 손목, 손목 → 주먹 가운데, 손목 → 손끝, 위팔의 가장 짧은 길이 (블록). 굵기와 길이 비율은 기본 팔(12px)과 같음 */
    private static final float FOREARM = 0.1875F, HAND_PALM = 0.09375F, HAND = 0.1875F, UPPER_MIN = 0.46875F;

    private KatanaArms() {}

    /** @return true 면 그렸음 (TaCZ 곧은 팔은 안 그림) */
    public static boolean draw(LocalPlayer p, HumanoidArm side, PoseStack ps, int light, MultiBufferSource buf) {
        if (p == null) return false;
        String wid = MeleeAnim.weaponId(p.getMainHandItem());
        if (wid == null) return false;                                        // 잠식 근접무기만 (LR 기본 근접무기 = id 없음 → 곧은 팔) — 0.108 널 가드 유지
        if (!(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(p) instanceof PlayerRenderer r)) return false;
        PlayerModel<AbstractClientPlayer> model = r.getModel();
        boolean right = side == HumanoidArm.RIGHT;
        float f = right ? 1.0F : -1.0F;
        ModelPart arm = right ? model.rightArm : model.leftArm;
        ModelPart sleeve = right ? model.rightSleeve : model.leftSleeve;
        ModelPart armLow = PlayerJoints.lower(arm), sleeveLow = PlayerJoints.lower(sleeve);
        if (armLow == null) return false;                                     // 관절 없는 몸이면 TaCZ 곧은 팔 그대로

        // TaCZ 가 곧은 팔을 그릴 틀 → 카메라 공간으로 (바탕 행렬의 역) → 손바닥 자리 · 팔 비틀림 축
        Matrix4f base = baseFrame == frame ? new Matrix4f(BASE) : new Matrix4f(RenderSystem.getModelViewMatrix()).invert();
        Matrix4f m = new Matrix4f(base).invert().mul(ps.last().pose());
        Vector3f hinge = m.transformDirection(new Vector3f(1.0F, 0.0F, 0.0F), new Vector3f());
        if (hinge.lengthSquared() < 1.0E-6F) return true;                    // 이 틀은 동작이 손을 숨김 (손 뼈 크기 0) → 팔도 안 그림
        hinge.normalize();
        Vector3f h = m.transformPosition(new Vector3f(-PALM_X * f / 16.0F, PALM_Y / 16.0F, 0.0F), new Vector3f());

        Vector3f s = new Vector3f(SHOULDER.x * f, SHOULDER.y, SHOULDER.z);
        if (KatanaAnim.ID.equals(wid)) {                                      // 카타나: 손목이 있는 팔
            drawWristArm(p, right, f, arm, sleeve, armLow, sleeveLow, base, m, hinge, h, s, light, buf);
            return true;
        }
        float dist = h.distance(s);
        float up = UPPER, lo = LOWER;
        Vector3f elbow;
        if (dist >= UPPER + PALM - 1.0E-4F) {                                 // 멀면 곧게 펴고 위팔만 늘림 (아래팔 · 손은 제 길이)
            Vector3f dir = new Vector3f(h).sub(s).normalize();
            elbow = new Vector3f(h).sub(new Vector3f(dir).mul(PALM));
            up = dist - PALM;
        } else {
            Vector3f pole = new Vector3f(POLE.x * f, POLE.y, POLE.z);
            elbow = solveElbow(s, h, pole.add(s), UPPER, PALM);
        }
        Vector3f lowerDir = new Vector3f(h).sub(elbow).normalize();
        Vector3f end = new Vector3f(lowerDir).mul(lo).add(elbow);

        ResourceLocation skin = p.getSkin().texture();
        VertexConsumer solid = buf.getBuffer(RenderType.entitySolid(skin));
        VertexConsumer clear = buf.getBuffer(RenderType.entityTranslucent(skin));
        boolean showSleeve = p.isModelPartShown(right ? PlayerModelPart.RIGHT_SLEEVE : PlayerModelPart.LEFT_SLEEVE);
        int overlay = OverlayTexture.NO_OVERLAY;
        PoseStack w = new PoseStack();                                        // TaCZ 손 그림과 같은 바탕 → 그 위는 카메라 공간
        w.mulPose(base);

        segment(w, s, elbow, hinge, up, 4.0F);                                // 위팔: 어깨 → 팔꿈치 (모델 4픽셀)
        w.translate(f, 0.0F, 0.0F);                                           // 팔 상자 가운데를 선 위로 (바닐라 팔 상자 x 는 오른 -3~1 · 왼 -1~3, 가운데 ∓1px)
        drawPart(w, arm, armLow, solid, light, overlay);
        if (showSleeve) drawPart(w, sleeve, sleeveLow, clear, light, overlay);
        w.popPose();
        segment(w, elbow, end, hinge, lo, 6.0F);                              // 아래팔: 팔꿈치 → 손끝 (모델 6픽셀)
        w.translate(f, 0.0F, 0.0F);                                           // 주먹 가운데를 손바닥 점 위로 — 손잡이가 주먹 한가운데를 지나게 (2026-12-21)
        drawPart(w, armLow, null, solid, light, overlay);
        if (showSleeve && sleeveLow != null) drawPart(w, sleeveLow, null, clear, light, overlay);
        w.popPose();
        return true;
    }

    /** 카타나 팔: 위팔(상자) + 팔꿈치 → 손목 → 손끝(손목에서 이어진 채 꺾이는 관). 손은 손 뼈의 방향을 그대로 따름 */
    private static void drawWristArm(LocalPlayer p, boolean right, float f, ModelPart arm, ModelPart sleeve, ModelPart armLow, ModelPart sleeveLow,
                                     Matrix4f base, Matrix4f m, Vector3f hx, Vector3f h, Vector3f s, int light, MultiBufferSource buf) {
        Vector3f hy = m.transformDirection(new Vector3f(0.0F, 1.0F, 0.0F), new Vector3f()).normalize();
        Vector3f wrist = new Vector3f(hy).mul(-HAND_PALM).add(h);
        Vector3f tip = new Vector3f(hy).mul(HAND).add(wrist);
        Vector3f u, fy, elbow, root;                                          // u 위팔 방향, fy 아래팔 방향
        float up;
        if (right) {                                                          // 기본 1인칭 팔 방향에서 손목과 팔꿈치가 반씩만 꺾임
            Vector3f line = new Vector3f(h.x - VANILLA_X, VANILLA_Y, -VANILLA_Z);
            float reach = line.length();
            u = line.div(reach);
            fy = new Vector3f(u).add(hy);
            if (fy.lengthSquared() > 1.0E-8F) fy.normalize(); else fy.set(u);
            elbow = new Vector3f(fy).mul(-FOREARM).add(wrist);
            up = Math.max(UPPER_MIN, reach - FOREARM - HAND_PALM) / 1.5F;     // 위팔 상자(6px)는 segment 길이의 1.5배
            root = new Vector3f(u).mul(-up).add(elbow);
        } else {
            u = new Vector3f(wrist).sub(s).normalize();
            fy = u;
            elbow = new Vector3f(fy).mul(-FOREARM).add(wrist);
            up = elbow.distance(s);
            root = new Vector3f(s);
        }
        Vector3f fx = new Vector3f(hx).sub(new Vector3f(fy).mul(hx.dot(fy)));   // 아래팔도 손과 같은 쪽으로 돎
        if (fx.lengthSquared() < 1.0E-6F) fx.set(1.0F, 0.0F, 0.0F).sub(new Vector3f(fy).mul(fy.x));
        fx.normalize();

        ResourceLocation skin = p.getSkin().texture();
        VertexConsumer solid = buf.getBuffer(RenderType.entityCutoutNoCull(skin));
        boolean showSleeve = p.isModelPartShown(right ? PlayerModelPart.RIGHT_SLEEVE : PlayerModelPart.LEFT_SLEEVE);
        int overlay = OverlayTexture.NO_OVERLAY;
        boolean slim = p.getSkin().model() == PlayerSkin.Model.SLIM;
        PoseStack w = new PoseStack();
        w.mulPose(base);
        segment(w, root, elbow, fx, up, 4.0F);
        w.translate(f, 0.0F, 0.0F);
        drawPart(w, arm, armLow, solid, light, overlay);
        w.popPose();
        tube(w.last(), solid, elbow, wrist, tip, fx, fy, hx, hy, slim, 0.0F, right ? 40 : 32, right ? 16 : 48, light, overlay);
        if (showSleeve) {
            VertexConsumer clear = buf.getBuffer(RenderType.entityTranslucent(skin));
            segment(w, root, elbow, fx, up, 4.0F);
            w.translate(f, 0.0F, 0.0F);
            drawPart(w, sleeve, sleeveLow, clear, light, overlay);
            w.popPose();
            tube(w.last(), clear, elbow, wrist, tip, fx, fy, hx, hy, slim, 0.25F, right ? 40 : 48, right ? 32 : 48, light, overlay);
        }
    }

    /** 팔꿈치 · 손목 · 손끝 세 고리를 잇는 관. 스킨의 팔 아래 절반(6px)을 아래팔 3px · 손 3px 로 나눠 씀 */
    private static void tube(PoseStack.Pose pose, VertexConsumer vc, Vector3f elbow, Vector3f wrist, Vector3f tip,
                             Vector3f fx, Vector3f fy, Vector3f hx, Vector3f hy, boolean slim, float grow, int u, int v, int light, int overlay) {
        int wide = slim ? 3 : 4;
        float ax = (wide * 0.5F + grow) / 16.0F, az = (2.0F + grow) / 16.0F;
        Vector3f fz = new Vector3f(fx).cross(fy), hz = new Vector3f(hx).cross(hy);
        float half = Math.max(0.8F, (float) Math.sqrt(Math.max(0.0F, (1.0F + fy.dot(hy)) * 0.5F)));   // 꺾인 자리가 홀쭉해지지 않게
        Vector3f end = new Vector3f(hy).mul(grow / 16.0F).add(tip);
        float[] sx = {-1, -1, 1, 1, -1}, sz = {1, -1, -1, 1, 1};
        int[] us = {u, u + 4, u + 4 + wide, u + 8 + wide, u + 8 + wide * 2};
        Vector3f[][] ring = new Vector3f[3][5];
        for (int i = 0; i < 5; i++) {
            Vector3f a = new Vector3f(fx).mul(sx[i] * ax).add(new Vector3f(fz).mul(sz[i] * az));
            Vector3f b = new Vector3f(hx).mul(sx[i] * ax).add(new Vector3f(hz).mul(sz[i] * az));
            ring[0][i] = new Vector3f(a).add(elbow);
            ring[1][i] = new Vector3f(a).add(b).mul(0.5F / half).add(wrist);
            ring[2][i] = new Vector3f(b).add(end);
        }
        for (int k = 0; k < 2; k++) {
            float v0 = v + 10 + k * 3, v1 = v0 + 3;                            // 팔 옆면은 v+4 부터 12px, 아래 절반은 v+10 부터
            for (int i = 0; i < 4; i++) {
                quad(pose, vc, ring[k][i], ring[k][i + 1], ring[k + 1][i + 1], ring[k + 1][i], us[i], us[i + 1], v0, v1, light, overlay);
            }
        }
        quad(pose, vc, ring[2][1], ring[2][2], ring[2][3], ring[2][0], u + 4 + wide, u + 4 + wide * 2, v, v + 4, light, overlay);   // 손끝 면
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer vc, Vector3f a, Vector3f b, Vector3f c, Vector3f d,
                             float u0, float u1, float v0, float v1, int light, int overlay) {
        Vector3f n = new Vector3f(b).sub(a).cross(new Vector3f(d).sub(a)).normalize().negate();      // 바깥쪽
        Vector3f[] q = {a, b, c, d};
        float[] uu = {u0, u1, u1, u0}, vv = {v0, v0, v1, v1};
        for (int i = 0; i < 4; i++) {
            vc.addVertex(pose, q[i].x, q[i].y, q[i].z).setColor(-1).setUv(uu[i] / 64.0F, vv[i] / 64.0F)
                    .setOverlay(overlay).setLight(light).setNormal(pose, n.x, n.y, n.z);
        }
    }

    /** 2-뼈: 어깨 s 에서 손바닥 h 로, 팔꿈치는 pole 쪽으로 */
    private static Vector3f solveElbow(Vector3f s, Vector3f h, Vector3f pole, float up, float palm) {
        Vector3f d = new Vector3f(h).sub(s);
        float dist = Math.min(d.length(), up + palm - 1.0E-4F);
        d.normalize();
        float a = (float) Math.acos(Mth.clamp((up * up + dist * dist - palm * palm) / (2.0F * up * dist), -1.0F, 1.0F));
        Vector3f q = new Vector3f(pole).sub(s);
        q.sub(new Vector3f(d).mul(q.dot(d)));
        if (q.lengthSquared() < 1.0E-8F) q.set(0.0F, -1.0F, 0.0F);
        q.normalize();
        return new Vector3f(d).mul(up * Mth.cos(a)).add(new Vector3f(q).mul(up * Mth.sin(a))).add(s);
    }

    /** from → to 를 모델 +y 로 잇는 좌표 (굵기 평소, 길이는 모델 px 를 len 에 맞춤) — popPose 는 부른 쪽에서 */
    private static void segment(PoseStack ps, Vector3f from, Vector3f to, Vector3f hinge, float len, float px) {
        Vector3f y = new Vector3f(to).sub(from).normalize();
        Vector3f x = new Vector3f(hinge).sub(new Vector3f(y).mul(hinge.dot(y)));
        if (x.lengthSquared() < 1.0E-8F) x.set(1.0F, 0.0F, 0.0F).sub(new Vector3f(y).mul(y.x));
        x.normalize();
        Vector3f z = new Vector3f(x).cross(y);
        ps.pushPose();
        ps.translate(from.x, from.y, from.z);
        ps.mulPose(new Quaternionf().setFromNormalized(new Matrix3f(x, y, z)));
        ps.scale(1.0F / 16.0F, len / px, 1.0F / 16.0F);
    }

    /** 모델 조각을 제자리 회전 · 위치 없이 그림 (child 는 잠깐 숨김) */
    private static void drawPart(PoseStack ps, ModelPart part, ModelPart hideChild, VertexConsumer vc, int light, int overlay) {
        PartPose saved = part.storePose();
        boolean vis = part.visible, childVis = hideChild != null && hideChild.visible;
        part.setPos(0.0F, 0.0F, 0.0F);
        part.setRotation(0.0F, 0.0F, 0.0F);
        part.visible = true;
        if (hideChild != null) hideChild.visible = false;
        part.render(ps, vc, light, overlay);
        part.loadPose(saved);
        part.visible = vis;
        if (hideChild != null) hideChild.visible = childVis;
    }
}
