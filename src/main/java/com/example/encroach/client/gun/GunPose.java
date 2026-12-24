package com.example.encroach.client.gun;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.HumanRig;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 3인칭 총기 자세 — 자세 값 방식 (요구 #252, tools/gunanim/gunpose.py 와 같은 식).
 * 자세 = 몸 각도 · 총 손잡이 위치 · 총 방향 · 왼손 위치 같은 값 36개. 상태(평소 · 사격 준비 · 조준 · 달리기)와 사건(재장전 등)을
 * 이 값으로 섞은 뒤 매 프레임 두 팔을 해석적 IK 로 풀어서, 섞는 중간에도 두 손이 늘 총에 붙어 있음.
 * 값 배열: 0-2 Torso · 3-5 Chest · 6-8 Head (도) · 9-11 grip (px) · 12-14 총 yaw · pitch · roll (도) · 15 왼손 방식(0 총 위, 1 모델 좌표) · 16-18 왼손 ·
 *   (grip = 오른 어깨 주머니 POCKET 기준 — 몸이 숙거나 비틀려도 개머리가 어깨에 붙어 있음)
 *   19-21 Thigh_R · 22-24 Thigh_L · 25 Leg_R · 26 Leg_L · 27-29 루트 이동 · 30-32 오른 팔꿈치 방향 · 33-35 왼 팔꿈치 방향(가슴 기준).
 */
public final class GunPose {
    private GunPose() {}
    public static final int NP = 36;

    // ---------------------------------------------------------------- 자료
    public static final class Event {
        public final float len; public final boolean loop, additive;
        final float[] t; final float[][] k;
        Event(JsonObject o) {
            len = o.get("len").getAsFloat(); loop = o.get("loop").getAsBoolean(); additive = o.get("additive").getAsBoolean();
            JsonArray ks = o.getAsJsonArray("keys");
            t = new float[ks.size()]; k = new float[ks.size()][];
            for (int i = 0; i < ks.size(); i++) { JsonArray e = ks.get(i).getAsJsonArray(); t[i] = e.get(0).getAsFloat(); k[i] = floats(e.get(1).getAsJsonArray()); }
        }
        /** t(틱)에서의 값 (구간마다 smoothstep, 반복이면 되감기) */
        public float[] at(float time) {
            if (loop && len > 0) { time %= len; if (time < 0) time += len; }
            if (time <= t[0]) return k[0];
            for (int i = 0; i + 1 < t.length; i++)
                if (time <= t[i + 1]) { float d = t[i + 1] - t[i]; return lerp(k[i], k[i + 1], smooth(d <= 0 ? 1 : (time - t[i]) / d)); }
            return k[k.length - 1];
        }
    }
    public static final class Style {
        public final float[] low, ready, aim, port, crouch, legStand, legKneel;
        public final Map<String, Event> events = new HashMap<>();
        Style(JsonObject o) {
            JsonObject s = o.getAsJsonObject("states");
            low = floats(s.getAsJsonArray("low")); ready = floats(s.getAsJsonArray("ready")); aim = floats(s.getAsJsonArray("aim")); port = floats(s.getAsJsonArray("port"));
            crouch = floats(o.getAsJsonArray("crouch"));
            JsonObject l = o.getAsJsonObject("legs");
            legStand = floats(l.getAsJsonArray("stand")); legKneel = floats(l.getAsJsonArray("kneel"));
            for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("events").entrySet()) events.put(e.getKey(), new Event(e.getValue().getAsJsonObject()));
        }
    }
    private static float[] floats(JsonArray a) { float[] f = new float[a.size()]; for (int i = 0; i < f.length; i++) f[i] = a.get(i).getAsFloat(); return f; }

    private static final Map<String, Optional<Style>> CACHE = new HashMap<>();
    public static void clear() { CACHE.clear(); }
    public static Style get(String style) {
        return CACHE.computeIfAbsent(style, k -> {
            ResourceLocation rl = EncroachMod.id("gunpose/" + k + ".json");
            try {
                Optional<Resource> r = Minecraft.getInstance().getResourceManager().getResource(rl);
                if (r.isEmpty()) return Optional.empty();
                try (Reader rd = r.get().openAsReader()) { return Optional.of(new Style(JsonParser.parseReader(rd).getAsJsonObject())); }
            } catch (Exception e) {
                com.mojang.logging.LogUtils.getLogger().warn("[잠식] 총기 자세 읽기 실패 {}: {}", rl, e.toString());
                return Optional.empty();
            }
        }).orElse(null);
    }

    // ---------------------------------------------------------------- 값 섞기
    public static float smooth(float x) { x = Math.max(0, Math.min(1, x)); return x * x * (3 - 2 * x); }
    /** 오른 어깨 앞 오목한 곳(쉼 자세 모델 px) — 손잡이 값은 이 점(가슴을 따라 움직임) 기준. 개머리판이 여기 붙음 (gunpose.POCKET) */
    static final float[] POCKET = {-3.4F, 0.6F, -2.4F};
    /** 허리 · 가슴 각도만 준 쉼 자세에서 주머니 세계 위치 (gunpose.chest_point) */
    static float[] pocketAt(float[] v) {
        float[] R = HumanRig.REST[HumanRig.ROOT], T = HumanRig.REST[HumanRig.TORSO], C = HumanRig.REST[HumanRig.CHEST];
        float[] Rt = r3(v[0], v[1], v[2]), Rc = mm(Rt, r3(v[3], v[4], v[5]));
        float[] pTorso = {R[0] + (T[0] - R[0]), R[1] + (T[1] - R[1]), R[2] + (T[2] - R[2])};
        float[] pChest = addv(pTorso, mv(Rt, sub(C, T)));
        return addv(pChest, mv(Rc, sub(POCKET, C)));
    }
    /** 왼손 '총 위' 좌표 → 모델 좌표 */
    static float[] toFree(float[] v) {
        if (v[15] > 0.5F) return v;
        float[][] g = gunFrame(v[12], v[13], v[14]);
        float[] pk = pocketAt(v);
        float[] w = v.clone(); w[15] = 1;
        for (int i = 0; i < 3; i++) w[16 + i] = pk[i] + v[9 + i] + g[2][i] * v[16] + g[1][i] * v[17] + g[0][i] * v[18];
        return w;
    }
    public static float[] lerp(float[] a, float[] b, float t) {
        if (a[15] != b[15]) { a = toFree(a); b = toFree(b); }
        float[] r = new float[NP];
        for (int i = 0; i < NP; i++) r[i] = a[i] + (b[i] - a[i]) * t;
        r[15] = a[15];
        return r;
    }
    /** 더하기 (반동 · 웅크림 보정): 왼손은 둘 다 '총 위' 방식일 때만 */
    public static void addTo(float[] v, float[] d, float w) {
        for (int i = 0; i < NP; i++) {
            if (i == 15) continue;
            if (i >= 16 && i <= 18 && v[15] > 0.5F) continue;
            v[i] += d[i] * w;
        }
    }

    // ---------------------------------------------------------------- 회전 (도 → 행 우선 3x3)
    static float[] rx(float a) { float c = (float) Math.cos(a), s = (float) Math.sin(a); return new float[]{1, 0, 0, 0, c, -s, 0, s, c}; }
    static float[] ry(float a) { float c = (float) Math.cos(a), s = (float) Math.sin(a); return new float[]{c, 0, s, 0, 1, 0, -s, 0, c}; }
    static float[] rz(float a) { float c = (float) Math.cos(a), s = (float) Math.sin(a); return new float[]{c, -s, 0, s, c, 0, 0, 0, 1}; }
    static final float D = (float) (Math.PI / 180);
    /** R3(x, y, z) 도 = Rz · Ry · Rx (ModelPart 와 같은 순서) */
    static float[] r3(float x, float y, float z) { return mm(rz(z * D), mm(ry(y * D), rx(x * D))); }
    static float[] mm(float[] a, float[] b) {
        float[] r = new float[9];
        for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) r[i * 3 + j] = a[i * 3] * b[j] + a[i * 3 + 1] * b[3 + j] + a[i * 3 + 2] * b[6 + j];
        return r;
    }
    static float[] tr(float[] a) { return new float[]{a[0], a[3], a[6], a[1], a[4], a[7], a[2], a[5], a[8]}; }
    static float[] mv(float[] m, float x, float y, float z) { return new float[]{m[0] * x + m[1] * y + m[2] * z, m[3] * x + m[4] * y + m[5] * z, m[6] * x + m[7] * y + m[8] * z}; }
    static float[] mv(float[] m, float[] v) { return mv(m, v[0], v[1], v[2]); }
    static float[] sub(float[] a, float[] b) { return new float[]{a[0] - b[0], a[1] - b[1], a[2] - b[2]}; }
    static float[] addv(float[] a, float[] b) { return new float[]{a[0] + b[0], a[1] + b[1], a[2] + b[2]}; }
    static float[] scl(float[] a, float s) { return new float[]{a[0] * s, a[1] * s, a[2] * s}; }
    static float dot(float[] a, float[] b) { return a[0] * b[0] + a[1] * b[1] + a[2] * b[2]; }
    static float len(float[] a) { return (float) Math.sqrt(dot(a, a)); }
    static float[] cross(float[] a, float[] b) { return new float[]{a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]}; }

    /** 총 방향 → {캐릭터 왼쪽(right), 총 위(up), 총구(fwd)} */
    static float[][] gunFrame(float yaw, float pitch, float roll) {
        float[] R = mm(ry(yaw * D), mm(rx(-pitch * D), rz(roll * D)));
        float[] fwd = mv(R, 0, 0, -1), up = mv(R, 0, -1, 0);
        return new float[][]{cross(up, fwd), up, fwd};
    }

    // ---------------------------------------------------------------- 해석적 팔 IK (gunpose.solve_arm 과 같은 식)
    static void solveArm(HumanRig.Skeleton sk, boolean right, float[] target, float px, float py, float pz) {
        int c = HumanRig.CHEST, sh = right ? HumanRig.SHOULDER_R : HumanRig.SHOULDER_L, arm = right ? HumanRig.ARM_R : HumanRig.ARM_L,
                hand = right ? HumanRig.HAND_R : HumanRig.HAND_L, tool = right ? HumanRig.TOOL_R : HumanRig.TOOL_L;
        boolean slim = sk.slim;
        float[] Rc = sk.rotm(c), Pc = sk.pos(c);
        float[] Ps = addv(Pc, mv(Rc, sub(HumanRig.rest(sh, slim), HumanRig.rest(c, slim))));
        float[] off = sub(HumanRig.rest(arm, slim), HumanRig.rest(sh, slim));
        float a = len(sub(HumanRig.rest(hand, slim), HumanRig.rest(arm, slim))), b = len(sub(HumanRig.rest(tool, slim), HumanRig.rest(hand, slim))), reach = a + b;
        float sign = right ? -1 : 1, s = 0, bestD = Float.MAX_VALUE; float[] A = null;
        for (int k = 0; k <= 10; k++) {                                   // 어깨 앞으로 내밀기 0 · 3 · … 30°
            float sk2 = sign * 3.0F * k;
            float[] Ak = addv(Ps, mv(mm(Rc, ry(sk2 * D)), off));
            float d = len(sub(target, Ak));
            if (d <= reach - 0.15F) { s = sk2; A = Ak; break; }
            if (d < bestD) { bestD = d; s = sk2; A = Ak; }
        }
        float[] Rs = mm(Rc, ry(s * D));
        float[] Dv = sub(target, A);
        float d = len(Dv);
        float[] dir = d > 1e-6F ? scl(Dv, 1 / d) : mv(Rs, 0, 1, 0);
        d = Math.min(Math.max(d, Math.abs(a - b) + 0.3F), reach - 1e-3F);
        float x = (a * a - b * b + d * d) / (2 * d), r = (float) Math.sqrt(Math.max(0, a * a - x * x));
        float[] P = mv(Rc, px, py, pz); P = sub(P, scl(dir, dot(P, dir)));
        if (len(P) < 1e-6F) { P = mv(Rc, 0, 0, 1); P = sub(P, scl(dir, dot(P, dir))); }
        P = scl(P, 1 / len(P));
        float[] E = addv(addv(A, scl(dir, x)), scl(P, r));
        float[] T = addv(A, scl(dir, d));
        float[] u = scl(sub(E, A), 1 / a), f = scl(sub(T, E), 1 / b);
        float cos = Math.max(-1, Math.min(1, dot(u, f)));
        float[] w = sub(f, scl(u, cos)); float nw = len(w);
        w = nw > 1e-6F ? scl(w, 1 / nw) : scl(mv(Rc, 0, 0, 1), -1);
        float[] zc = scl(w, -1), xc = cross(u, zc);
        float[] Rarm = {xc[0], u[0], zc[0], xc[1], u[1], zc[1], xc[2], u[2], zc[2]};
        float theta = -(float) Math.acos(cos);
        sk.local[sh] = ry(s * D);
        sk.local[arm] = mm(tr(Rs), Rarm);
        sk.local[hand] = rx(theta);
    }

    /**
     * 자세 값 v 를 뼈대에 씀: 허리 · 가슴 · 머리 · 두 팔(IK) · 오른 손잡이(Tool_R). 다리 값은 legW 만큼 (0 이면 바닐라 다리 그대로).
     * 손잡이 · 왼손 목표는 루트(몸 전체 위치)를 따라감.
     */
    public static void apply(HumanRig.Skeleton sk, float[] v, float legW) { apply(sk, v, legW, 0); }
    /** stockExtra: 이 총의 개머리가 자세 표(종류별 STOCK)보다 긴 길이(모델 px) — 그만큼 손잡이를 총구 쪽으로 밀어 개머리 끝이 어깨에 맞게 */
    public static void apply(HumanRig.Skeleton sk, float[] v, float legW, float stockExtra) {
        sk.local[HumanRig.TORSO] = r3(v[0], v[1], v[2]);
        sk.local[HumanRig.CHEST] = r3(v[3], v[4], v[5]);
        sk.local[HumanRig.HEAD] = r3(v[6], v[7], v[8]);
        if (legW > 0) {
            float[][] ours = {r3(v[19], v[20], v[21]), r3(v[22], v[23], v[24]), rx(v[25] * D), rx(v[26] * D)};
            int[] js = {HumanRig.THIGH_R, HumanRig.THIGH_L, HumanRig.LEG_R, HumanRig.LEG_L};
            for (int i = 0; i < 4; i++)
                sk.local[js[i]] = HumanRig.fromQuat(HumanRig.nlerp(HumanRig.toQuat(sk.local[js[i]]), HumanRig.toQuat(ours[i]), legW));
            sk.local[HumanRig.ROOT] = HumanRig.fromQuat(HumanRig.nlerp(HumanRig.toQuat(sk.local[HumanRig.ROOT]), new float[]{0, 0, 0, 1}, legW));
            for (int i = 0; i < 3; i++) sk.root[i] += (HumanRig.REST[HumanRig.ROOT][i] - sk.root[i]) * legW;
        }
        for (int i = 0; i < 3; i++) sk.root[i] += v[27 + i];
        float[] shift = sub(sk.root, HumanRig.REST[HumanRig.ROOT]);
        sk.fk();
        float[][] g = gunFrame(v[12], v[13], v[14]);
        float[] pk = addv(sk.pos(HumanRig.CHEST), mv(sk.rotm(HumanRig.CHEST), sub(POCKET, HumanRig.rest(HumanRig.CHEST, sk.slim))));
        float[] grip = {pk[0] + v[9] + g[2][0] * stockExtra, pk[1] + v[10] + g[2][1] * stockExtra, pk[2] + v[11] + g[2][2] * stockExtra};
        float[] left = v[15] < 0.5F
                ? new float[]{grip[0] + g[2][0] * v[16] + g[1][0] * v[17] + g[0][0] * v[18], grip[1] + g[2][1] * v[16] + g[1][1] * v[17] + g[0][1] * v[18], grip[2] + g[2][2] * v[16] + g[1][2] * v[17] + g[0][2] * v[18]}
                : new float[]{v[16] + shift[0], v[17] + shift[1], v[18] + shift[2]};
        solveArm(sk, true, grip, v[30], v[31], v[32]);
        solveArm(sk, false, left, v[33], v[34], v[35]);
        sk.fk();
        float[] up = g[1], fw = g[2], cr = cross(up, fw);
        float[] Rt = {cr[0], fw[0], -up[0], cr[1], fw[1], -up[1], cr[2], fw[2], -up[2]};
        sk.local[HumanRig.TOOL_R] = mm(tr(sk.rotm(HumanRig.PARENT[HumanRig.TOOL_R])), Rt);   // 관절 v2: Tool 의 부모 = Wrist_R
    }
}
