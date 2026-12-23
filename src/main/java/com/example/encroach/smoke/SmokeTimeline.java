package com.example.encroach.smoke;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 흡연 연출 시간표 (assets/encroach/smoke_anim.json — 서버 · 클라 공용, 단위 틱. tools/smoke/anim_build.py 가 만듦).
 *   불붙이기(라이터 / 성냥 — 따로) → puff × n(들이마심 · 내뿜음) → outro(튕겨 버리기)
 * 손 자세 [px,py,pz, rx,ry,rz]: 주먹 가운데의 시점 공간 위치(블록) + 회전(RY·RX·RZ·기본 방향). 왼손은 좌우 거울.
 * 소품 grip [x,y,z(px), rx,ry,rz, 크기]: 주먹 틀에서 소품 모델을 붙이는 자리.
 */
public final class SmokeTimeline {
    public record Kf(int t, float[] v, String name) {}
    public record Ev(int t, String s) {}

    /** 불붙이기 구간 (라이터 · 성냥 각각) */
    public static final class Intro {
        public int len, packAt, fireAt, lit;
        public List<Kf> r, l, out, lid, flame, tray, cm;
        public List<Ev> ritem, litem, cig, sounds, firstSounds;
        public int[] firstExhale;
        /** 헛긋기(성냥): at 틱에 len 틱짜리 구간을 k 번 끼워 넣음 */
        public int restrikeAt = -1, restrikeLen;
        public List<Kf> restrikeR;
        public List<Ev> restrikeSounds;
        public int len(int k) { return len + (restrikeLen > 0 ? Math.max(0, k) * restrikeLen : 0); }
        /** 헛긋기 구간 안이면 그 안의 시간, 아니면 -1 */
        public float loopLocal(float t, int k) {
            if (restrikeLen <= 0 || k <= 0 || t < restrikeAt || t >= restrikeAt + k * restrikeLen) return -1;
            return (t - restrikeAt) % restrikeLen;
        }
        /** 실제 시간 → 시간표 시간 (헛긋기 구간은 at 에 멈춤, 그 뒤는 끼워 넣은 만큼 당김) */
        public float map(float t, int k) {
            if (restrikeLen <= 0 || k <= 0 || t < restrikeAt) return t;
            return t < restrikeAt + k * restrikeLen ? restrikeAt : t - k * restrikeLen;
        }
    }
    /** 진짜 손 뼈 (tools/smoke/rig.py): 이름 · 부모 번호 · 회전 중심(px) · 기본 회전(도) · 상자(px, 없으면 null) · 텍스처 종류 */
    public record Bone(String name, int parent, float[] pivot, float[] rot, float[] box, String uv) {}
    public final List<Bone> bones = new ArrayList<>();
    /** 쥐는 모양: 손가락 4 × [벌림, 첫마디, 둘째, 끝] + 엄지 [벌림, 밑, 가운데, 끝] (도) */
    public final Map<String, float[]> grips = new HashMap<>();
    /** 손에 든 소품 → 쥐는 모양 이름 */
    public final Map<String, String> itemGrip = new HashMap<>();
    public float wrist = -2.7F, gripBlend = 4;

    public final Map<String, float[]> poses = new HashMap<>();
    public final Map<String, float[]> grip = new HashMap<>();
    public final Intro lighter, match;
    public int puffLen, outroLen, release;
    public List<Kf> puffR, outroR, puffCm;
    public List<Ev> puffSounds, outroSounds;
    public int[] inhale, exhale;

    private static SmokeTimeline INSTANCE;
    public static SmokeTimeline get() {
        if (INSTANCE == null) {
            try (var in = SmokeTimeline.class.getResourceAsStream("/assets/encroach/smoke_anim.json")) {
                INSTANCE = new SmokeTimeline(JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject());
            } catch (Exception e) { throw new IllegalStateException("smoke_anim.json", e); }
        }
        return INSTANCE;
    }

    private SmokeTimeline(JsonObject j) {
        JsonObject p = j.getAsJsonObject("poses");
        for (String k : p.keySet()) poses.put(k, floats(p.getAsJsonArray(k), 0));
        JsonObject g = j.getAsJsonObject("grip");
        for (String k : g.keySet()) if (g.get(k).isJsonArray()) grip.put(k, floats(g.getAsJsonArray(k), 0));
        JsonObject h = j.has("hand") ? j.getAsJsonObject("hand") : new JsonObject();          // 손가락 손(요구 #171) 자료 — 바닐라 손(#173)에선 안 씀, 없어도 됨
        if (h.has("wrist")) wrist = h.get("wrist").getAsFloat();
        if (h.has("blend")) gripBlend = h.get("blend").getAsFloat();
        if (h.has("bones"))
        for (JsonElement e : h.getAsJsonArray("bones")) {
            JsonArray b = e.getAsJsonArray();
            boolean box = b.size() > 9;
            float[] box6 = null;
            if (box) { box6 = new float[6]; for (int i = 0; i < 6; i++) box6[i] = b.get(8 + i).getAsFloat(); }
            bones.add(new Bone(b.get(0).getAsString(), b.get(1).getAsInt(),
                    new float[]{b.get(2).getAsFloat(), b.get(3).getAsFloat(), b.get(4).getAsFloat()},
                    new float[]{b.get(5).getAsFloat(), b.get(6).getAsFloat(), b.get(7).getAsFloat()}, box6, b.get(b.size() - 1).getAsString()));
        }
        if (h.has("grips")) { JsonObject gs = h.getAsJsonObject("grips"); for (String k : gs.keySet()) grips.put(k, floats(gs.getAsJsonArray(k), 0)); }
        if (h.has("item_grip")) { JsonObject ig = h.getAsJsonObject("item_grip"); for (String k : ig.keySet()) itemGrip.put(k, ig.get(k).getAsString()); }
        lighter = intro(j.getAsJsonObject("lighter"));
        match = intro(j.getAsJsonObject("match"));
        JsonObject pf = j.getAsJsonObject("puff"), ou = j.getAsJsonObject("outro");
        puffLen = pf.get("len").getAsInt(); puffR = kfs(pf.getAsJsonArray("R")); puffSounds = evs(pf.getAsJsonArray("sounds"));
        inhale = ints(pf.getAsJsonArray("inhale")); exhale = ints(pf.getAsJsonArray("exhale"));
        puffCm = kfs(pf.getAsJsonArray("cm"));
        outroLen = ou.get("len").getAsInt(); release = ou.get("release").getAsInt();
        outroR = kfs(ou.getAsJsonArray("R")); outroSounds = evs(ou.getAsJsonArray("sounds"));
    }

    private static Intro intro(JsonObject o) {
        Intro i = new Intro();
        i.len = o.get("len").getAsInt(); i.packAt = o.get("pack_at").getAsInt(); i.fireAt = o.get("fire_at").getAsInt(); i.lit = o.get("lit").getAsInt();
        i.r = kfs(o.getAsJsonArray("R")); i.l = kfs(o.getAsJsonArray("L"));
        i.out = kfs(o.getAsJsonArray("out")); i.flame = kfs(o.getAsJsonArray("flame"));
        i.lid = o.has("lid") ? kfs(o.getAsJsonArray("lid")) : null;
        i.tray = o.has("tray") ? kfs(o.getAsJsonArray("tray")) : null;
        i.cm = kfs(o.getAsJsonArray("cm"));
        i.ritem = evs(o.getAsJsonArray("Ritem")); i.litem = evs(o.getAsJsonArray("Litem")); i.cig = evs(o.getAsJsonArray("cig"));
        i.sounds = evs(o.getAsJsonArray("sounds")); i.firstSounds = evs(o.getAsJsonArray("first_sounds"));
        i.firstExhale = ints(o.getAsJsonArray("first_exhale"));
        if (o.has("restrike")) {
            JsonObject r = o.getAsJsonObject("restrike");
            i.restrikeAt = r.get("at").getAsInt(); i.restrikeLen = r.get("len").getAsInt();
            i.restrikeR = kfs(r.getAsJsonArray("R")); i.restrikeSounds = evs(r.getAsJsonArray("sounds"));
        }
        return i;
    }
    public Intro intro(boolean match) { return match ? this.match : this.lighter; }

    private static float[] floats(JsonArray a, int from) {
        float[] o = new float[a.size() - from];
        for (int i = from; i < a.size(); i++) o[i - from] = a.get(i).getAsFloat();
        return o;
    }
    private static int[] ints(JsonArray a) { return new int[]{a.get(0).getAsInt(), a.get(1).getAsInt()}; }
    private static List<Kf> kfs(JsonArray a) {
        List<Kf> o = new ArrayList<>();
        for (JsonElement e : a) {
            JsonArray k = e.getAsJsonArray();
            if (k.get(1).isJsonPrimitive() && k.get(1).getAsJsonPrimitive().isString()) o.add(new Kf(k.get(0).getAsInt(), null, k.get(1).getAsString()));
            else o.add(new Kf(k.get(0).getAsInt(), floats(k, 1), null));
        }
        return o;
    }
    private static List<Ev> evs(JsonArray a) {
        List<Ev> o = new ArrayList<>();
        for (JsonElement e : a) { JsonArray k = e.getAsJsonArray(); o.add(new Ev(k.get(0).getAsInt(), k.get(1).getAsString())); }
        return o;
    }

    // ---------------------------------------------------------------- 표본 뽑기
    private float[] val(Kf k) { return k.v() != null ? k.v() : poses.get(k.name()); }
    /** 키프레임 사이를 부드럽게(smoothstep) 잇기 */
    public float[] track(List<Kf> kf, float t) {
        if (t <= kf.get(0).t()) return val(kf.get(0));
        for (int i = 0; i < kf.size() - 1; i++) {
            Kf a = kf.get(i), b = kf.get(i + 1);
            if (t <= b.t()) {
                float u = (t - a.t()) / Math.max(1e-6F, b.t() - a.t());
                u = u * u * (3 - 2 * u);
                float[] x = val(a), y = val(b), o = new float[x.length];
                for (int j = 0; j < x.length; j++) o[j] = x[j] + (y[j] - x[j]) * u;
                return o;
            }
        }
        return val(kf.get(kf.size() - 1));
    }
    public static String step(List<Ev> ev, float t) {
        String v = ev.get(0).s();
        for (Ev e : ev) if (t >= e.t()) v = e.s();
        return v;
    }

    /** 손에 든 소품 바뀜 → 지금 쥐는 모양 (바뀐 뒤 gripBlend 틱 동안 이어 바꿈, rig.grip_at 과 같음) */
    public float[] gripAt(List<Ev> items, float t) {
        String cur = items.get(0).s(), prev = cur;
        float at = -1e9F;
        for (Ev e : items) if (t >= e.t() && !e.s().equals(cur)) { prev = cur; cur = e.s(); at = e.t(); }
        float u = Math.max(0, Math.min(1, (t - at) / gripBlend));
        u = u * u * (3 - 2 * u);
        float[] a = grips.get(itemGrip.getOrDefault(prev, "RELAX")), b = grips.get(itemGrip.getOrDefault(cur, "RELAX")), o = new float[a.length];
        for (int i = 0; i < a.length; i++) o[i] = a[i] + (b[i] - a[i]) * u;
        return o;
    }
    public static final List<Ev> CIG_ONLY = List.of(new Ev(0, "cig"));
    public static final List<Ev> NONE = List.of(new Ev(0, "none"));
    public List<Ev> outroItems() { return List.of(new Ev(0, "cig"), new Ev(release, "open")); }

    // ---------------------------------------------------------------- 진행 계산 (시작 시각 · 모금 수 · 성냥? · 헛긋기 횟수 · 중단 시각)
    public long outroStart(long start, int puffs, boolean match, int k, long abort) { return abort >= 0 ? abort : start + intro(match).len(k) + (long) puffLen * puffs; }
    public long end(long start, int puffs, boolean match, int k, long abort) { return outroStart(start, puffs, match, k, abort) + outroLen; }
    /** 0 → 1 (다 탐). 첫 모금 전 0 */
    public float burn(long start, int puffs, boolean match, int k, long abort, float now) {
        Intro in = intro(match);
        float t = in.map(Math.min(now, outroStart(start, puffs, match, k, abort)) - start, k);
        if (t < in.len) return 0;
        return Math.min(1, (t - in.len) / (puffLen * (float) puffs));
    }
}
