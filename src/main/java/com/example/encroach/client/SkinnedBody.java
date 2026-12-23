package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.PlayerJointConfig;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.server.packs.resources.Resource;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

/**
 * 살 메시 (요구 #248) — 몸을 상자 부위 대신 관절에 가중치로 묶인 메시로 그려 팔꿈치 · 무릎 · 허리에서 살이 자연스럽게 휘어짐.
 * 메시: assets/encroach/rig/body_wide.json · body_slim.json (직접 만듦 — tools/gunanim/ourmesh.py: 바닐라 플레이어 상자 12개(머리 · 모자 · 몸통 · 겉옷 · 팔 · 소매 · 다리 · 바지)를
 *   관절 근처(팔꿈치 4~8 · 무릎 16~20 · 가슴 4~8 px)에서 1px 띠로 나누고 두 관절 가중치를 부드럽게(smoothstep) 넘김). 스킨 그림 배치는 마크 64x64 그대로.
 * 관절: HumanRig.Skeleton(관절 계층) 의 세계 변환으로 스키닝 — 꼭짓점 = Σ 가중치 · (회전 · (꼭짓점 − 쉼 관절점) + 관절 위치).
 * 쓰는 곳: 플레이어 3인칭(PlayerJoints.finish 가 뼈대를 맡김) · 사람 NPC(PmcRenderer). 겉옷 층은 스킨 설정(모자 · 겉옷 · 소매 · 바지 보이기) 그대로.
 * 갑옷 · 장비 층은 예전처럼 상자 부위 자세를 따름.
 */
public final class SkinnedBody {
    private SkinnedBody() {}

    static final class Mesh {
        float[] pos, uv, nor;
        int[][] wj; float[][] ww;                 // 꼭짓점별 관절 · 가중치
        Map<String, int[]> parts = new java.util.HashMap<>();
    }
    private static Mesh WIDE, SLIM;
    private static boolean failed;
    private static final Map<Object, HumanRig.Skeleton> SKEL = new WeakHashMap<>();

    /** 이번 프레임 이 모델을 살 메시로 그림 (뼈대는 fk 를 마친 것) */
    public static void set(Object model, HumanRig.Skeleton sk) { if (enabled()) SKEL.put(model, sk); else SKEL.remove(model); }
    public static void clear(Object model) { SKEL.remove(model); }
    public static boolean enabled() { return PlayerJointConfig.SKINNED.get() && !failed; }

    /** AgeableListModel.renderToBuffer 머리에서: 그렸으면 true (상자 부위는 안 그림) */
    public static boolean draw(Object model, PoseStack pose, VertexConsumer vc, int light, int overlay, int color) {
        HumanRig.Skeleton sk = SKEL.get(model);
        if (sk == null || !(model instanceof HumanoidModel<?> hm) || !enabled()) return false;
        if (model instanceof PlayerModel<?> && !PlayerJoints.active()) return false;    // 1인칭 · 바닐라 경로는 상자 그대로
        Mesh m = sk.slim ? slim() : wide();
        if (m == null) return false;
        if (sk.wR[0] == null) sk.fk();
        boolean player = model instanceof PlayerModel<?>;
        PlayerModel<?> pm = player ? (PlayerModel<?>) model : null;
        // 부위 보이기 (바닐라 부위 visible 을 그대로 따름 — 투명 · 스킨 겉옷 설정 · 머리 숨김 등)
        draw(m, sk, "head", hm.head.visible, pose, vc, light, overlay, color);
        draw(m, sk, "hat", hm.hat.visible, pose, vc, light, overlay, color);
        draw(m, sk, "torso", hm.body.visible, pose, vc, light, overlay, color);
        draw(m, sk, "rightArm", hm.rightArm.visible, pose, vc, light, overlay, color);
        draw(m, sk, "leftArm", hm.leftArm.visible, pose, vc, light, overlay, color);
        draw(m, sk, "rightLeg", hm.rightLeg.visible, pose, vc, light, overlay, color);
        draw(m, sk, "leftLeg", hm.leftLeg.visible, pose, vc, light, overlay, color);
        if (player) {
            draw(m, sk, "jacket", pm.jacket.visible, pose, vc, light, overlay, color);
            draw(m, sk, "rightSleeve", pm.rightSleeve.visible, pose, vc, light, overlay, color);
            draw(m, sk, "leftSleeve", pm.leftSleeve.visible, pose, vc, light, overlay, color);
            draw(m, sk, "rightPants", pm.rightPants.visible, pose, vc, light, overlay, color);
            draw(m, sk, "leftPants", pm.leftPants.visible, pose, vc, light, overlay, color);
        }
        return true;
    }

    private static void draw(Mesh m, HumanRig.Skeleton sk, String part, boolean visible, PoseStack pose, VertexConsumer vc, int light, int overlay, int color) {
        int[] tri = m.parts.get(part);
        if (!visible || tri == null) return;
        PoseStack.Pose last = pose.last();
        Matrix4f M = last.pose(); Matrix3f N = last.normal();
        Vector3f p = new Vector3f(), n = new Vector3f();
        float[] sp = new float[3], sn = new float[3];
        for (int t = 0; t + 8 < tri.length; t += 9) {
            for (int k = 0; k < 4; k++) {                                       // 삼각형 → 사각형(마지막 꼭짓점 두 번, 엔티티 그리기 방식이 사각형)
                int c = Math.min(k, 2) * 3;
                int pi = tri[t + c], ti = tri[t + c + 1], ni = tri[t + c + 2];
                skin(m, sk, pi, ni, sp, sn);
                M.transformPosition(sp[0] / 16F, sp[1] / 16F, sp[2] / 16F, p);
                N.transform(sn[0], sn[1], sn[2], n);
                vc.addVertex(p.x, p.y, p.z, color, m.uv[ti * 2], m.uv[ti * 2 + 1], overlay, light, n.x, n.y, n.z);
            }
        }
    }

    // ---------------------------------------------------------------- 치장 의상 (12/7, cosmetic.Cosmetics)
    private static final String[] BASE = {"torso", "rightArm", "leftArm", "rightLeg", "leftLeg"};
    private static final String[] OUTER = {"jacket", "rightSleeve", "leftSleeve", "rightPants", "leftPants"};
    private static final Map<Mesh, Map<String, float[]>> BOUNDS = new WeakHashMap<>();
    /** 의상: 이 모델(플레이어)의 뼈대로 살 메시를 다시 그림 — 몸 층은 base, 겉옷 층은 outer px 만큼 부풀림(상자 바깥으로, 모서리도 붙어 있음).
     *  텍스처는 의상 그림(플레이어 스킨 배치 64x64). 그렸으면 true (살 메시를 안 쓰는 중이면 false → 상자 모델로) */
    public static boolean drawOutfit(Object model, PoseStack pose, VertexConsumer vc, int light, int overlay, int color, float base, float outer) {
        HumanRig.Skeleton sk = SKEL.get(model);
        if (sk == null || !enabled() || !PlayerJoints.active()) return false;
        Mesh m = sk.slim ? slim() : wide();
        if (m == null) return false;
        if (sk.wR[0] == null) sk.fk();
        for (String s : BASE) drawInflated(m, sk, s, base, pose, vc, light, overlay, color);
        for (String s : OUTER) drawInflated(m, sk, s, outer, pose, vc, light, overlay, color);
        return true;
    }
    private static void drawInflated(Mesh m, HumanRig.Skeleton sk, String part, float g, PoseStack pose, VertexConsumer vc, int light, int overlay, int color) {
        int[] tri = m.parts.get(part);
        if (tri == null) return;
        float[] b = BOUNDS.computeIfAbsent(m, k -> new java.util.HashMap<>()).computeIfAbsent(part, k -> bounds(m, tri));
        PoseStack.Pose last = pose.last();
        Matrix4f M = last.pose(); Matrix3f N = last.normal();
        Vector3f p = new Vector3f(), n = new Vector3f();
        float[] sp = new float[3], sn = new float[3], v = new float[3];
        for (int t = 0; t + 8 < tri.length; t += 9) {
            for (int k = 0; k < 4; k++) {
                int c = Math.min(k, 2) * 3;
                int pi = tri[t + c], ti = tri[t + c + 1], ni = tri[t + c + 2];
                for (int a = 0; a < 3; a++) {                                       // 상자 면 위의 꼭짓점을 바깥으로 (CubeDeformation 과 같음)
                    float x = m.pos[pi * 3 + a];
                    v[a] = Math.abs(x - b[a]) < 1e-3F ? x - g : Math.abs(x - b[a + 3]) < 1e-3F ? x + g : x;
                }
                skin(m, sk, v[0], v[1], v[2], pi, ni, sp, sn);
                M.transformPosition(sp[0] / 16F, sp[1] / 16F, sp[2] / 16F, p);
                N.transform(sn[0], sn[1], sn[2], n);
                vc.addVertex(p.x, p.y, p.z, color, m.uv[ti * 2], m.uv[ti * 2 + 1], overlay, light, n.x, n.y, n.z);
            }
        }
    }
    private static float[] bounds(Mesh m, int[] tri) {
        float[] b = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
        for (int t = 0; t < tri.length; t += 3) for (int a = 0; a < 3; a++) {
            float x = m.pos[tri[t] * 3 + a];
            b[a] = Math.min(b[a], x); b[a + 3] = Math.max(b[a + 3], x);
        }
        return b;
    }

    /** 꼭짓점 pi 를 뼈대로 옮김 (모델 px) · 법선은 가장 무거운 관절 회전으로 */
    static void skin(Mesh m, HumanRig.Skeleton sk, int pi, int ni, float[] out, float[] nout) {
        skin(m, sk, m.pos[pi * 3], m.pos[pi * 3 + 1], m.pos[pi * 3 + 2], pi, ni, out, nout);
    }
    static void skin(Mesh m, HumanRig.Skeleton sk, float vx, float vy, float vz, int pi, int ni, float[] out, float[] nout) {
        float x = 0, y = 0, z = 0, best = -1; float[] bR = null;
        int[] js = m.wj[pi]; float[] ws = m.ww[pi];
        for (int i = 0; i < js.length; i++) {
            int j = js[i]; float w = ws[i];
            float[] R = sk.wR[j], P = sk.wP[j], r = HumanRig.rest(j, sk.slim);
            float dx = vx - r[0], dy = vy - r[1], dz = vz - r[2];
            x += w * (R[0] * dx + R[1] * dy + R[2] * dz + P[0]);
            y += w * (R[3] * dx + R[4] * dy + R[5] * dz + P[1]);
            z += w * (R[6] * dx + R[7] * dy + R[8] * dz + P[2]);
            if (w > best) { best = w; bR = R; }
        }
        out[0] = x; out[1] = y; out[2] = z;
        float nx = m.nor[ni * 3], ny = m.nor[ni * 3 + 1], nz = m.nor[ni * 3 + 2];
        nout[0] = bR[0] * nx + bR[1] * ny + bR[2] * nz;
        nout[1] = bR[3] * nx + bR[4] * ny + bR[5] * nz;
        nout[2] = bR[6] * nx + bR[7] * ny + bR[8] * nz;
    }

    // ---------------------------------------------------------------- 메시 읽기
    private static Mesh wide() { if (WIDE == null && !failed) WIDE = load("rig/body_wide.json"); return WIDE; }
    private static Mesh slim() { if (SLIM == null && !failed) SLIM = load("rig/body_slim.json"); return SLIM; }
    public static void reload() { WIDE = null; SLIM = null; failed = false; }
    private static Mesh load(String path) {
        try {
            Optional<Resource> r = Minecraft.getInstance().getResourceManager().getResource(EncroachMod.id(path));
            if (r.isEmpty()) { failed = true; return null; }
            try (Reader rd = new InputStreamReader(r.get().open(), StandardCharsets.UTF_8)) {
                JsonObject o = JsonParser.parseReader(rd).getAsJsonObject();
                Mesh m = new Mesh();
                m.pos = floats(o.getAsJsonArray("positions")); m.uv = floats(o.getAsJsonArray("uvs")); m.nor = floats(o.getAsJsonArray("normals"));
                JsonArray w = o.getAsJsonArray("weights");
                m.wj = new int[w.size()][]; m.ww = new float[w.size()][];
                for (int i = 0; i < w.size(); i++) {
                    JsonArray e = w.get(i).getAsJsonArray();
                    int n = e.size() / 2; m.wj[i] = new int[n]; m.ww[i] = new float[n];
                    for (int k = 0; k < n; k++) { m.wj[i][k] = e.get(k * 2).getAsInt(); m.ww[i][k] = e.get(k * 2 + 1).getAsFloat(); }
                }
                for (Map.Entry<String, JsonElement> en : o.getAsJsonObject("parts").entrySet()) {
                    JsonArray a = en.getValue().getAsJsonArray();
                    int[] t = new int[a.size()];
                    for (int i = 0; i < t.length; i++) t[i] = a.get(i).getAsInt();
                    m.parts.put(en.getKey(), t);
                }
                return m;
            }
        } catch (Exception e) {
            failed = true;
            com.mojang.logging.LogUtils.getLogger().warn("살 메시 읽기 실패 " + path + ": " + e);
            return null;
        }
    }
    private static float[] floats(JsonArray a) { float[] f = new float[a.size()]; for (int i = 0; i < f.length; i++) f[i] = a.get(i).getAsFloat(); return f; }
}
