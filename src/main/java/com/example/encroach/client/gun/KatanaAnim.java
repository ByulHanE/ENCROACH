package com.example.encroach.client.gun;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.HumanRig;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 카타나 3인칭 — 칼집 발도 자세 · 3연격 · 거합 · 5초 뒤 납도.
 * 관절 자세는 meleepose/katana_motion.json (1인칭과 같은 키로 미리 풀어 둔 관절 · 칼 · 칼집 틀),
 * 칼 · 칼집 상자는 meleepose/katana_cubes.json, 그리기는 {@link KatanaLayer}.
 * 1인칭 Lua(katana_state_machine) 와 같은 규칙: 연격 끊김 2초 · 칼집 복귀 5초 · 거합은 칼집 자세에서만.
 */
public final class KatanaAnim {
    public static final String ID = "katana";
    static final float COMBO_T = 40F;    // 2초 (틱)
    static final float SHEATHE_T = 100F; // 5초 (틱)

    /** 자료에 관절 이름이 없을 때 (옛 7관절 자료) */
    static final int[] JOINTS = {HumanRig.TORSO, HumanRig.CHEST, HumanRig.HEAD,
            HumanRig.ARM_R, HumanRig.HAND_R, HumanRig.ARM_L, HumanRig.HAND_L};
    private static final float[] QI = {0, 0, 0, 1};

    private static Optional<Motion> motion;
    private static final Map<Integer, St> STATES = new HashMap<>();
    private static final Map<Integer, Frame> FRAMES = new HashMap<>();

    private KatanaAnim() {}

    // ───── 자료 ─────

    static final class Clip {
        final float len;
        final float[][][] j;   // [틀][관절][xyzw]
        final float[][] k, s;  // [틀][x y z qx qy qz qw]  칼(오른손 기준) · 칼집(몸통 기준)
        final boolean[] b;     // 칼날 보임
        final float[][] r;     // [틀][x y z] 골반 이동 (px, 없으면 null) — 2026-12-21 전신 동작

        Clip(JsonObject o) {
            len = o.get("len").getAsFloat();
            JsonArray fr = o.getAsJsonArray("frames");
            int n = fr.size();
            j = new float[n][][];
            k = new float[n][];
            s = new float[n][];
            b = new boolean[n];
            r = new float[n][];
            for (int i = 0; i < n; i++) {
                JsonObject f = fr.get(i).getAsJsonObject();
                JsonArray ja = f.getAsJsonArray("j");
                j[i] = new float[ja.size()][];
                for (int q = 0; q < ja.size(); q++) j[i][q] = floats(ja.get(q).getAsJsonArray());
                k[i] = floats(f.getAsJsonArray("k"));
                s[i] = floats(f.getAsJsonArray("s"));
                b[i] = f.get("b").getAsInt() != 0;
                r[i] = f.has("r") ? floats(f.getAsJsonArray("r")) : null;
            }
        }
    }

    static final class Motion {
        final float fps, scale;
        final int[] joints;    // 틀의 j 순서 = 자료의 joints 이름 순서 (11관절: 다리 4개 더함)
        final Map<String, Clip> clips = new HashMap<>();

        Motion(JsonObject o) {
            fps = o.get("fps").getAsFloat();
            scale = o.get("scale").getAsFloat();
            if (o.has("joints")) {
                JsonArray names = o.getAsJsonArray("joints");
                joints = new int[names.size()];
                for (int i = 0; i < joints.length; i++) joints[i] = JointMelee.joint(names.get(i).getAsString());
            } else joints = JOINTS;
            JsonObject a = o.getAsJsonObject("anims");
            for (String key : a.keySet()) clips.put(key, new Clip(a.getAsJsonObject(key)));
        }
    }

    private static float[] floats(JsonArray a) {
        float[] r = new float[a.size()];
        for (int i = 0; i < r.length; i++) r[i] = a.get(i).getAsFloat();
        return r;
    }

    static Motion motion() {
        if (motion == null) {
            motion = Optional.empty();
            Optional<Resource> r = Minecraft.getInstance().getResourceManager()
                    .getResource(EncroachMod.id("meleepose/katana_motion.json"));
            if (r.isPresent()) {
                try (Reader rd = r.get().openAsReader()) {
                    motion = Optional.of(new Motion(JsonParser.parseReader(rd).getAsJsonObject()));
                } catch (Throwable t) {
                    LogUtils.getLogger().warn("[잠식] 카타나 3인칭 동작 읽기 실패: {}", t.toString());
                }
            }
        }
        return motion.orElse(null);
    }

    static boolean ready() {
        return motion() != null;
    }

    static void clear() {
        motion = null;
        hold = null;
        KatanaLayer.clear();
    }

    // ───── 개체별 상태 ─────

    static final class St {
        boolean drawn;   // 칼을 뽑은 상태
        float last = -1e9F;
        int combo;
        String clip;     // 지금 도는 동작 (없으면 기본 자세)
        float start;
    }

    /** 그리기 한 번분 — 모델 공간(px, y 아래) */
    static final class Frame {
        final Vector3f kPos = new Vector3f(), sPos = new Vector3f();
        final Quaternionf kRot = new Quaternionf(), sRot = new Quaternionf();
        boolean blade;
        float stamp;
        float scale;
    }

    private static void play(St s, String clip, float now) {
        s.clip = clip;
        s.start = now;
    }

    /** 카타나를 막 들었을 때 (틱 처리에서 부름) — 1인칭처럼 칼집 자세 + 꺼내 드는 동작 */
    static void equip(LivingEntity e, float now) {
        St s = new St();
        play(s, "draw", now);
        STATES.put(e.getId(), s);
    }

    static boolean tracked(int id) {
        return STATES.containsKey(id);
    }

    static void forget(int id) {
        STATES.remove(id);
        FRAMES.remove(id);
    }

    /** 이번 틱에 카타나를 든 사람만 남김 (떠난 사람 정리) */
    static void retain(java.util.Collection<Integer> ids) {
        STATES.keySet().retainAll(ids);
        FRAMES.keySet().retainAll(ids);
    }

    static void forgetAll() {
        STATES.clear();
        FRAMES.clear();
    }

    static void onAttack(LivingEntity e, boolean right, float now) {
        St s = STATES.computeIfAbsent(e.getId(), k -> new St());
        if (s.drawn && now - s.last > SHEATHE_T) { s.drawn = false; s.combo = 0; }
        if (right) {
            if (!s.drawn) {                        // 거합: 칼집 자세에서만 (칼은 도로 칼집에 — 계속 칼집 자세)
                play(s, "iai", now);
                KatanaIai.begin(e);                // 지나온 길 판정용 시작 자리
            }
            return;
        }
        String clip;
        if (!s.drawn) {
            clip = "melee_1_draw";                 // 칼집에서 바로 1타
            s.combo = 1;
            s.drawn = true;
        } else {
            s.combo = now - s.last <= COMBO_T ? s.combo % 3 + 1 : 1;
            clip = "melee_" + s.combo;
        }
        s.last = now;
        play(s, clip, now);
    }

    static final String INSPECT = "@inspect";

    /**
     * 살펴보기 — 1인칭과 같이 칼집 상태일 때만.
     * 자세: katana_motion.json 의 inspect (관절 동작, 2026-12-21) — 없으면 meleepose/katana.json 의 inspect (GunPose 형식).
     */
    static boolean onInspect(LivingEntity e, float now) {
        Motion m = motion();
        boolean joint = m != null && m.clips.containsKey("inspect");
        if (!joint && MeleeAnim.inspectEvent(ID) == null) return false;
        St s = STATES.computeIfAbsent(e.getId(), k -> new St());
        if (s.drawn && now - s.last <= SHEATHE_T) return false;
        s.drawn = false;
        s.combo = 0;
        play(s, joint ? "inspect" : INSPECT, now);
        return true;
    }

    /** 살펴보기 한 틀: GunPose 자세 → 관절, 칼 = 오른손 손잡이(Tool) 틀, 칼집 = 대기 자세 자리(몸통 기준) */
    private static boolean inspectPose(St s, HumanRig.Skeleton skel, float t, Object model, float headYaw, float headPitch, int eid) {
        GunPose.Event ev = MeleeAnim.inspectEvent(ID);
        Motion m = motion();
        Clip hc = m.clips.get("hold");
        float dt = t - s.start;
        if (ev == null || hc == null || dt < 0 || dt > ev.len) {
            s.clip = null;
            return false;
        }
        float[] p = ev.at(Math.min(dt, ev.len)).clone();
        p[1] += headYaw * 0.2F;
        GunPose.apply(skel, p, 0F);
        skel.addWorld(HumanRig.HEAD, headPitch * 0.7F, headYaw * 0.75F, 0);
        skel.fk();
        GunAnim.setTool(model, new float[][]{skel.quat(HumanRig.TOOL_R), skel.quat(HumanRig.TOOL_L)});
        Frame fr = FRAMES.computeIfAbsent(eid, k -> new Frame());
        // GunPose 손잡이 틀: 열 = {왼쪽, 앞(총구), −위} → 칼 틀: x = −열0, y(손잡이→칼끝) = −열2, z(칼등) = −열1
        float[] W = skel.rotm(HumanRig.TOOL_R), P = skel.pos(HumanRig.TOOL_R);
        float[] M = {-W[0], -W[2], -W[1], -W[3], -W[5], -W[4], -W[6], -W[8], -W[7]};
        float[] q = HumanRig.toQuat(M);
        fr.kRot.set(q[0], q[1], q[2], q[3]).normalize();
        float up = INSPECT_GRIP * m.scale;                   // 손 = 칼 틀 기준 아래 4px (KatanaLayer 와 같은 쥐는 자리)
        fr.kPos.set(P[0] + M[1] * up, P[1] + M[4] * up, P[2] + M[7] * up);
        place(skel, HumanRig.TORSO, hc.s[0], hc.s[0], 0F, fr.sPos, fr.sRot);
        fr.blade = true;
        fr.stamp = t;
        fr.scale = m.scale;
        return true;
    }

    private static final float INSPECT_GRIP = 4.0F;

    /** 칼을 뽑은 상태라 우클릭(거합)을 막아야 하는지 — 1인칭 Lua 와 같은 판단 */
    public static boolean blocksRight(LivingEntity e, float now) {
        St s = STATES.get(e.getId());
        return s != null && s.drawn && now - s.last <= SHEATHE_T;
    }

    // ───── 자세 ─────

    static void pose(LivingEntity e, HumanRig.Skeleton skel, float t, Object model, float headYaw, float headPitch) {
        Motion m = motion();
        St s = STATES.get(e.getId());
        if (s == null) {          // 틱 처리보다 먼저 그려지면 여기서 꺼내 드는 동작부터
            equip(e, t);
            s = STATES.get(e.getId());
        }
        if (INSPECT.equals(s.clip) && inspectPose(s, skel, t, model, headYaw, headPitch, e.getId())) return;
        Clip c = s.clip == null ? null : m.clips.get(s.clip);
        if (c != null && (t < s.start || (t - s.start) / 20F > c.len)) {
            s.clip = null;
            c = null;
        }
        if (c == null && s.drawn && t - s.last > SHEATHE_T) {   // 5초 동안 안 휘두르면 납도
            s.drawn = false;
            s.combo = 0;
            play(s, "sheathe", t);
            c = m.clips.get("sheathe");
        }
        float sec;
        if (c == null) {
            c = m.clips.get(s.drawn ? "guard" : "hold");
            sec = 0;
        } else sec = (t - s.start) / 20F;
        if (c == null) return;

        float f = Math.max(0, sec * m.fps);
        int n = c.j.length, i0 = Math.min((int) f, n - 1), i1 = Math.min(i0 + 1, n - 1);
        float a = Math.min(1, f - i0);

        float legW = JointMelee.legWeight(e);
        int nj = Math.min(m.joints.length, c.j[i0].length);
        for (int q = 0; q < nj; q++) {
            int jt = m.joints[q];
            float[] aq = HumanRig.nlerp(c.j[i0][q], c.j[i1][q], a);
            if (JointMelee.isLeg(jt)) {                          // 다리: 서 있을 때만 동작의 발 디딤 (걸으면 바닐라 다리)
                if (legW <= 0F) continue;
                if (legW < 1F) aq = HumanRig.nlerp(skel.quat(jt), aq, legW);
            }
            skel.quat(jt, aq);
        }
        if (c.r[i0] != null && c.r[i1] != null && legW > 0F)
            for (int x = 0; x < 3; x++) skel.root[x] += (c.r[i0][x] + (c.r[i1][x] - c.r[i0][x]) * a) * legW;
        skel.quat(HumanRig.SHOULDER_R, QI);
        skel.quat(HumanRig.SHOULDER_L, QI);
        skel.addWorld(HumanRig.TORSO, 0, headYaw * 0.2F, 0);
        skel.addWorld(HumanRig.HEAD, headPitch * 0.7F, headYaw * 0.75F, 0);
        skel.fk();
        GunAnim.setTool(model, new float[][]{skel.quat(HumanRig.TOOL_R), skel.quat(HumanRig.TOOL_L)});

        Frame fr = FRAMES.computeIfAbsent(e.getId(), k -> new Frame());
        place(skel, HumanRig.HAND_R, c.k[i0], c.k[i1], a, fr.kPos, fr.kRot);
        place(skel, HumanRig.TORSO, c.s[i0], c.s[i1], a, fr.sPos, fr.sRot);
        fr.blade = a < 0.5F ? c.b[i0] : c.b[i1];
        fr.stamp = t;
        fr.scale = m.scale;
    }

    /** 관절 세계 틀 × (미리 푼 상대 틀) → 모델 공간 위치 · 회전 */
    private static void place(HumanRig.Skeleton skel, int joint, float[] r0, float[] r1, float a, Vector3f pos, Quaternionf rot) {
        // 관절 v2: 아래팔(Hand_*) 기준 값은 손목(Wrist_*)에 붙임 — 쉼 거리를 빼서 손목을 안 꺾으면 예전과 같은 자리
        float[] d = {0, 0, 0};
        if (joint == HumanRig.HAND_R || joint == HumanRig.HAND_L) {
            int wr = HumanRig.wristOf(joint);
            d = HumanRig.restDelta(joint, wr, skel.slim);
            joint = wr;
        }
        float[] W = skel.rotm(joint), P = skel.pos(joint);
        float lx = r0[0] + (r1[0] - r0[0]) * a - d[0], ly = r0[1] + (r1[1] - r0[1]) * a - d[1], lz = r0[2] + (r1[2] - r0[2]) * a - d[2];
        pos.set(P[0] + W[0] * lx + W[1] * ly + W[2] * lz,
                P[1] + W[3] * lx + W[4] * ly + W[5] * lz,
                P[2] + W[6] * lx + W[7] * ly + W[8] * lz);
        float[] wq = HumanRig.toQuat(W);
        float[] lq = HumanRig.nlerp(new float[]{r0[3], r0[4], r0[5], r0[6]}, new float[]{r1[3], r1[4], r1[5], r1[6]}, a);
        rot.set(wq[0], wq[1], wq[2], wq[3]).mul(new Quaternionf(lq[0], lq[1], lq[2], lq[3])).normalize();
    }

    private static Frame hold;

    /** 관절이 꺼졌을 때 쓰는 대기 자세 칼집 자리 — 몸통 조각(목 기준) 안, 허리(0,11,0) · 대기 몸통 비틀림 포함 */
    static Frame holdFrame() {
        Motion m = motion();
        if (m == null) return null;
        if (hold == null) {
            Clip c = m.clips.get("hold");
            if (c == null) return null;
            int ti = 0;
            for (int q = 0; q < m.joints.length; q++) if (m.joints[q] == HumanRig.TORSO) ti = q;
            float[] tq = c.j[0][ti], sr = c.s[0];
            Quaternionf t = new Quaternionf(tq[0], tq[1], tq[2], tq[3]);
            Frame f = new Frame();
            f.sPos.set(sr[0], sr[1], sr[2]);
            t.transform(f.sPos);
            f.sPos.add(0.0F, 11.0F, 0.0F);
            f.sRot.set(t).mul(new Quaternionf(sr[3], sr[4], sr[5], sr[6])).normalize();
            f.scale = m.scale;
            hold = f;
        }
        return hold;
    }

    /** 레이어용: 이번 그리기에 맞춰 계산된 틀 (오래됐거나 없으면 null) */
    static Frame frame(LivingEntity e, float ageInTicks) {
        Frame f = FRAMES.get(e.getId());
        return f != null && Math.abs(f.stamp - ageInTicks) < 0.01F ? f : null;
    }
}
