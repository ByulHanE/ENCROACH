package com.example.encroach.client.gun;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.HumanRig;
import com.example.encroach.compat.LrPmc;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.entity.LivingEntity;

import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

/**
 * 3인칭 의료품 사용 동작 (요구 #304) — 잠식 의료품(encroach_gun:* 의약품)을 쓰는 동안 두 팔 · 가슴 · 머리를 관절로 움직임.
 * LR 의 의약품 표시(display)의 third_person_animation 은 근접 무기에만 쓰여서, 의료품 3인칭은 잠식 관절(IK 팔꿈치) 방식으로 만듦.
 * 자세 = GunPose 와 같은 값 36개 (tools/medmodel/med_tp.py 가 assets/encroach/medpose/<id>.json 으로 만듦).
 * 시간 = 사용 틱 (첫 키 0 = 사용 시작). 시작 4틱 동안 바닐라 자세에서 섞여 들어오고, 끝나거나 취소되면 5틱 동안 풀림.
 */
public final class MedAnim {
    private MedAnim() {}

    private static final float IN = 4F, OUT = 5F;
    private static final Map<String, Optional<GunPose.Event>> CACHE = new HashMap<>();
    private static final Map<LivingEntity, State> STATES = new WeakHashMap<>();

    private static final class State {
        final String id; final float start; float end = -1, lastT;
        State(String id, float start) { this.id = id; this.start = start; }
    }

    static GunPose.Event get(String path) {
        return CACHE.computeIfAbsent(path, k -> {
            ResourceLocation rl = EncroachMod.id("medpose/" + k + ".json");
            try {
                Optional<Resource> r = Minecraft.getInstance().getResourceManager().getResource(rl);
                if (r.isEmpty()) return Optional.empty();
                try (Reader rd = r.get().openAsReader()) { return Optional.of(new GunPose.Event(JsonParser.parseReader(rd).getAsJsonObject())); }
            } catch (Exception e) {
                com.mojang.logging.LogUtils.getLogger().warn("[잠식] 의료품 자세 읽기 실패 {}: {}", rl, e.toString());
                return Optional.empty();
            }
        }).orElse(null);
    }

    /** 지금 쓰는 잠식 의료품의 자세 파일 이름(encroach_gun:aseptic_bandage → aseptic_bandage), 없으면 null */
    private static String using(LivingEntity e) {
        if (!e.isUsingItem()) return null;
        String id = LrPmc.consumableId(e.getUseItem());
        if (id == null || !id.startsWith("encroach_gun:")) return null;
        String p = id.substring("encroach_gun:".length());
        return get(p) == null ? null : p;
    }

    /** 이 엔티티에 의료품 동작을 얹어야 함 (사용 중이거나 풀리는 중) */
    public static boolean active(LivingEntity e) { return STATES.containsKey(e) || using(e) != null; }

    /** PlayerJoints.finish 의 자세 단계 — age · 시선(도)은 setupAnim 인자 그대로 */
    public static void pose(LivingEntity e, HumanRig.Skeleton sk, float age, float headYaw, float headPitch) {
        String id = using(e);
        State st = STATES.get(e);
        if (id != null && (st == null || !id.equals(st.id) || st.end >= 0)) {
            st = new State(id, age - e.getTicksUsingItem());
            STATES.put(e, st);
        } else if (id == null && st != null && st.end < 0) st.end = age;
        if (st == null) return;
        GunPose.Event ev = get(st.id);
        if (ev == null) { STATES.remove(e); return; }
        if (st.end < 0) st.lastT = Math.min(Math.max(0, age - st.start), ev.len);
        float w = GunPose.smooth((age - st.start) / IN);
        if (st.end >= 0) {
            w = Math.min(w, 1 - GunPose.smooth((age - st.end) / OUT));
            if (w <= 0) { STATES.remove(e); return; }
        }
        // 바닐라 자세(시선 포함)를 남겨 두고 동작 자세를 풀어서 관절마다 섞음
        float[][] before = new float[sk.local.length][];
        for (int j = 0; j < before.length; j++) before[j] = sk.local[j].clone();
        float[] root = sk.root.clone();
        float[] v = ev.at(st.lastT).clone();
        v[1] += headYaw * 0.15F;                                   // 몸이 시선 쪽으로 살짝 돎
        GunPose.apply(sk, v, 0);
        if (w < 1) {
            for (int j = 0; j < before.length; j++)
                sk.local[j] = HumanRig.fromQuat(HumanRig.nlerp(HumanRig.toQuat(before[j]), HumanRig.toQuat(sk.local[j]), w));
            for (int i = 0; i < 3; i++) sk.root[i] = root[i] + (sk.root[i] - root[i]) * w;
        }
        // 시선: 치료하는 곳을 내려다보는 동작 위에 고개 돌림 · 위아래를 조금만
        sk.addWorld(HumanRig.HEAD, headPitch * 0.25F * w, headYaw * 0.7F * w, 0);
        sk.fk();
    }
}
