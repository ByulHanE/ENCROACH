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
 * 잠식 관절로 미리 풀어 둔 3인칭 근접 동작 (2026-12-20, 소방도끼부터).
 * meleepose/&lt;무기&gt;_joint.json 이 있는 무기만: 관절(허리 · 가슴 · 머리 · 어깨 · 위팔 · 아래팔) 쿼터니언 + 무기 틀(오른손 기준)을 프레임마다.
 * 동작 고르기는 예전 MeleeAnim 과 같음: 우클릭 = right, 좌클릭 = LR actionCount 홀짝 → left1 / left2, 평소 = hold.
 * 살펴보기(TaCZ 살펴보기 키) = inspect (2026-12-20) — {@link MeleeAnim#onInspect} 가 부름 (자기 캐릭터 · 서버 알림으로 다른 사람).
 * 무기는 {@link JointMeleeLayer} 가 총기팩 geo 상자 모델({@link MeleeBoxes})로 그림.
 */
public final class JointMelee {
    private static final Map<String, Optional<Motion>> CACHE = new HashMap<>();
    private static final Map<Integer, Att> ATT = new HashMap<>();
    private static final Map<Integer, Frame> FRAMES = new HashMap<>();

    private JointMelee() {}

    static final class Clip {
        final float len;
        final float[][][] j;   // [틀][관절][xyzw]
        final float[][] k;     // [틀][x y z qx qy qz qw] 무기 (오른손 기준)
        final float[][] rootOffset; // optional authored additive pelvis translation (model px)

        Clip(JsonObject o) {
            len = o.get("len").getAsFloat();
            JsonArray fr = o.getAsJsonArray("frames");
            j = new float[fr.size()][][];
            k = new float[fr.size()][];
            rootOffset = new float[fr.size()][];
            for (int i = 0; i < fr.size(); i++) {
                JsonObject f = fr.get(i).getAsJsonObject();
                JsonArray ja = f.getAsJsonArray("j");
                j[i] = new float[ja.size()][];
                for (int q = 0; q < ja.size(); q++) j[i][q] = floats(ja.get(q).getAsJsonArray());
                k[i] = floats(f.getAsJsonArray("k"));
                rootOffset[i] = f.has("rootOffset") ? floats(f.getAsJsonArray("rootOffset")) : null;
            }
        }
    }

    static final class Motion {
        final float fps, scale, grip;
        final int[] joints;
        final Map<String, Clip> clips = new HashMap<>();

        Motion(JsonObject o) {
            fps = o.get("fps").getAsFloat();
            scale = o.get("scale").getAsFloat();
            grip = o.has("grip") ? o.get("grip").getAsFloat() : 0F;     // 관절이 꺼졌을 때 오른손이 쥐는 자리 (geo y, px)
            JsonArray names = o.getAsJsonArray("joints");
            joints = new int[names.size()];
            for (int i = 0; i < joints.length; i++) joints[i] = joint(names.get(i).getAsString());
            JsonObject a = o.getAsJsonObject("anims");
            for (String key : a.keySet()) clips.put(key, new Clip(a.getAsJsonObject(key)));
        }
    }

    /** 자료의 관절 이름 → HumanRig 번호 */
    static int joint(String n) {
        return switch (n) {
            case "root" -> HumanRig.ROOT;
            case "pelvis" -> HumanRig.PELVIS;
            case "wrist_r" -> HumanRig.WRIST_R;
            case "wrist_l" -> HumanRig.WRIST_L;
            case "thigh_r" -> HumanRig.THIGH_R;
            case "leg_r" -> HumanRig.LEG_R;
            case "knee_r" -> HumanRig.KNEE_R;
            case "thigh_l" -> HumanRig.THIGH_L;
            case "leg_l" -> HumanRig.LEG_L;
            case "knee_l" -> HumanRig.KNEE_L;
            case "tool_r" -> HumanRig.TOOL_R;
            case "elbow_r" -> HumanRig.ELBOW_R;
            case "tool_l" -> HumanRig.TOOL_L;
            case "elbow_l" -> HumanRig.ELBOW_L;
            case "torso" -> HumanRig.TORSO;
            case "chest" -> HumanRig.CHEST;
            case "head" -> HumanRig.HEAD;
            case "shoulder_r" -> HumanRig.SHOULDER_R;
            case "arm_r" -> HumanRig.ARM_R;
            case "hand_r" -> HumanRig.HAND_R;
            case "shoulder_l" -> HumanRig.SHOULDER_L;
            case "arm_l" -> HumanRig.ARM_L;
            case "hand_l" -> HumanRig.HAND_L;
            default -> throw new IllegalArgumentException("관절 이름 " + n);
        };
    }

    record Att(String clip, float start, String weapon) {}

    /** 그리기 한 번분 — 모델 공간(px, y 아래) */
    static final class Frame {
        final Vector3f pos = new Vector3f();
        final Quaternionf rot = new Quaternionf();
        float stamp, scale;
        String id;
    }

    private static float[] floats(JsonArray a) {
        float[] r = new float[a.size()];
        for (int i = 0; i < r.length; i++) r[i] = a.get(i).getAsFloat();
        return r;
    }

    static Motion motion(String id) {
        if (id == null) return null;
        return CACHE.computeIfAbsent(id, k -> {
            Optional<Resource> r = Minecraft.getInstance().getResourceManager()
                    .getResource(EncroachMod.id("meleepose/" + k + "_joint.json"));
            if (r.isEmpty()) return Optional.empty();
            try (Reader rd = r.get().openAsReader()) {
                return Optional.of(new Motion(JsonParser.parseReader(rd).getAsJsonObject()));
            } catch (Throwable t) {
                LogUtils.getLogger().warn("[잠식] 근접 관절 동작 {} 읽기 실패: {}", k, t.toString());
                return Optional.empty();
            }
        }).orElse(null);
    }

    static boolean has(String id) {
        return motion(id) != null;
    }

    /** 다리 · 골반 관절 (걷는 중엔 바닐라 다리를 남김) */
    static boolean isLeg(int j) {
        return j == HumanRig.ROOT || j == HumanRig.PELVIS || j == HumanRig.THIGH_R || j == HumanRig.LEG_R || j == HumanRig.KNEE_R
                || j == HumanRig.THIGH_L || j == HumanRig.LEG_L || j == HumanRig.KNEE_L;
    }

    /**
     * 전신 동작의 다리 · 골반 무게 (2026-12-21): 서 있으면 1 (동작의 발 디딤 그대로), 걸을수록 0 (바닐라 걷기 · 달리기 다리).
     * 탈것 · 수영 · 겉날개 · 기어가기 · 웅크리기 중에는 0 — 이때 다리를 덮으면 앉은 다리 · 헤엄 다리가 굳음.
     */
    static float legWeight(LivingEntity e) {
        if (e.isPassenger() || e.isSwimming() || e.isFallFlying() || e.isVisuallyCrawling() || e.isCrouching()) return 0F;
        float w = 1F - Math.min(1F, e.walkAnimation.speed() * 3F);
        return w * w * (3F - 2F * w);
    }

    static boolean isFullBodyBat(String id) {
        return "baseball_bat".equals(id) || "baseball_bat_nailed".equals(id) || "baseball_bat_banded".equals(id);
    }

    // Both cameras use ATT (the same attack/inspect event, player clock and stored start tick).
    private record Sample(Clip clip, float seconds) {}

    private static Sample current(LivingEntity entity, String id, Motion motion, float now) {
        Att att = ATT.get(entity.getId());
        if (att == null || !id.equals(att.weapon())) return null;
        Clip clip = motion.clips.get(att.clip());
        float sec = (now - att.start()) / 20F;
        return clip == null || sec < 0 || sec > clip.len ? null : new Sample(clip, sec);
    }

    static Frame firstPerson(LivingEntity entity, String id, HumanRig.Skeleton rig, float now) {
        Motion m = motion(id);
        if (m == null || !isFullBodyBat(id)) return null;
        Sample sample = current(entity, id, m, now);
        if (sample == null || sample.clip().rootOffset[0] == null) return null;
        Frame frame = new Frame();
        applySample(m, sample.clip(), sample.seconds(), rig, now, null, 0F, 0F, id, frame, 1F);   // 1인칭: 새 뼈대라 바닐라 다리 없음
        return frame;
    }

    static void clear() {
        CACHE.clear();
        ATT.clear();
        FRAMES.clear();
        JointMeleeLayer.clear();
        MeleeBoxes.clear();
    }

    static void forget(int id) {
        ATT.remove(id);
        FRAMES.remove(id);
    }

    /** LR 공격 사건 — 예전 MeleeAnim 과 같은 고르기 */
    static void onAttack(LivingEntity e, boolean right, int count, float now) {
        ATT.put(e.getId(), new Att(right ? "right" : ((count & 1) == 1 ? "left1" : "left2"), now, MeleeAnim.weaponId(e.getMainHandItem())));
    }

    /** 살펴보기 키 (자기 캐릭터) — 그 무기에 inspect 동작이 있을 때만. 공격하면 공격 동작이 덮어씀 */
    static boolean onInspect(LivingEntity e, float now) {
        String id = MeleeAnim.weaponId(e.getMainHandItem());
        Motion m = motion(id);
        if (m == null || !m.clips.containsKey("inspect")) return false;
        ATT.put(e.getId(), new Att("inspect", now, id));
        return true;
    }

    static void pose(LivingEntity e, String id, HumanRig.Skeleton skel, float t, Object model, float headYaw, float headPitch) {
        Motion m = motion(id);
        if (m == null) return;
        Sample sample = current(e, id, m, t);
        Clip c = sample == null ? m.clips.get("hold") : sample.clip();
        if (c == null) return;
        Att old = ATT.get(e.getId());
        if (sample == null && old != null && (!id.equals(old.weapon()) || t >= old.start())) ATT.remove(e.getId());
        Frame frame = FRAMES.computeIfAbsent(e.getId(), key -> new Frame());
        applySample(m, c, sample == null ? 0F : sample.seconds(), skel, t, model, headYaw, headPitch, id, frame, legWeight(e));
    }

    private static void applySample(Motion m, Clip c, float sec, HumanRig.Skeleton skel, float t,
                                    Object model, float headYaw, float headPitch, String id, Frame fr, float legW) {
        float f = Math.max(0, sec * m.fps);
        int n = c.j.length, i0 = Math.min((int) f, n - 1), i1 = Math.min(i0 + 1, n - 1);
        float w = Math.min(1, f - i0);
        for (int q = 0; q < m.joints.length; q++) {
            int jt = m.joints[q];
            float[] aq = HumanRig.nlerp(c.j[i0][q], c.j[i1][q], w);
            if (isLeg(jt)) {                                   // 다리 · 골반: 걸을 땐 바닐라 다리 (legW 만큼만 덮음)
                if (legW <= 0F) continue;
                if (legW < 1F) aq = HumanRig.nlerp(skel.quat(jt), aq, legW);
            }
            skel.quat(jt, aq);
        }
        if (c.rootOffset[i0] != null && c.rootOffset[i1] != null) {
            for (int a = 0; a < 3; a++) skel.root[a] += (c.rootOffset[i0][a] + (c.rootOffset[i1][a] - c.rootOffset[i0][a]) * w) * legW;
        } else {
            // Preserve pre-existing look offsets on all other melee sets. The authored bat motion
            // must not have a second camera-dependent offset on the torso or weapon chain.
            skel.addWorld(HumanRig.TORSO, 0, headYaw * 0.2F, 0);
            skel.addWorld(HumanRig.HEAD, headPitch * 0.7F, headYaw * 0.75F, 0);
        }
        skel.fk();
        if (model != null) GunAnim.setTool(model, new float[][]{skel.quat(HumanRig.TOOL_R), skel.quat(HumanRig.TOOL_L)});
        float[] r0 = c.k[i0], r1 = c.k[i1];
        // 관절 v2: 무기는 손목(Wrist_R)을 따름. 동작 자료의 값은 아래팔(Hand_R) 기준이라 쉼 거리(팔꿈치 → 손목)를 빼서 맞춤 — 손목을 안 꺾으면 예전과 같은 자리
        float[] W = skel.rotm(HumanRig.WRIST_R), P = skel.pos(HumanRig.WRIST_R), d = HumanRig.restDelta(HumanRig.HAND_R, HumanRig.WRIST_R, skel.slim);
        float lx = r0[0] + (r1[0] - r0[0]) * w - d[0], ly = r0[1] + (r1[1] - r0[1]) * w - d[1], lz = r0[2] + (r1[2] - r0[2]) * w - d[2];
        fr.pos.set(P[0] + W[0] * lx + W[1] * ly + W[2] * lz,
                P[1] + W[3] * lx + W[4] * ly + W[5] * lz,
                P[2] + W[6] * lx + W[7] * ly + W[8] * lz);
        float[] wq = HumanRig.toQuat(W);
        float[] lq = HumanRig.nlerp(new float[]{r0[3], r0[4], r0[5], r0[6]}, new float[]{r1[3], r1[4], r1[5], r1[6]}, w);
        fr.rot.set(wq[0], wq[1], wq[2], wq[3]).mul(new Quaternionf(lq[0], lq[1], lq[2], lq[3])).normalize();
        fr.stamp = t;
        fr.scale = m.scale;
        fr.id = id;
    }

    /** 레이어용: 이번 그리기에 맞춰 계산된 틀 (오래됐거나 없으면 null) */
    static Frame frame(LivingEntity e, String id, float ageInTicks) {
        Frame f = FRAMES.get(e.getId());
        return f != null && id.equals(f.id) && Math.abs(f.stamp - ageInTicks) < 0.01F ? f : null;
    }
}
