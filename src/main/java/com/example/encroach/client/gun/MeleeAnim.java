package com.example.encroach.client.gun;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.HumanRig;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;

import java.io.Reader;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * LR Tactical 근접 무기 3인칭 자세 (meleepose/&lt;무기&gt;.json).
 * 0.104 과 같은 동작 + 카타나는 {@link KatanaAnim} 이 따로 맡음 (발도 · 3연격 · 거합 · 칼집),
 * 잠식 관절로 풀어 둔 동작이 있는 무기(meleepose/&lt;무기&gt;_joint.json — 야구방망이 …)는 {@link JointMelee}.
 * 살펴보기 (2026-12-20): 자세 파일의 inspect 클립(있을 때만)을 TaCZ 살펴보기 키에 연결 — 자기 캐릭터는 바로,
 * 다른 사람에게는 서버를 거쳐 ({@link com.example.encroach.melee.MeleeInspectNet}) 같은 동작을 틂.
 */
public final class MeleeAnim {
    private static final Map<String, Optional<Data>> CACHE = new HashMap<>();
    private static final Map<Integer, Att> ATT = new HashMap<>();
    private static boolean hooked;
    private static Method mId, mState, mCount;

    private MeleeAnim() {}

    /** LR 의 공격 사건을 (있을 때만) 반사로 잡음 — LR 없이도 본체가 돌게 */
    static void hook() {
        if (hooked) return;
        hooked = true;
        if (!ModList.get().isLoaded("lrtactical")) return;
        try {
            @SuppressWarnings("unchecked")
            Class<Event> c = (Class<Event>) Class.forName("me.xjqsh.lrtactical.api.event.MeleePreAttackEvent");
            mId = c.getMethod("getPlayerId");
            mState = c.getMethod("getState");
            mCount = c.getMethod("getActionCount");
            NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL, true, c, MeleeAnim::onAttack);
        } catch (Throwable t) {
            LogUtils.getLogger().warn("[잠식] LR 근접 공격 사건을 못 잡아 3인칭 근접 동작이 꺼짐: {}", t.toString());
        }
    }

    private static void onAttack(Event ev) {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) return;
            Entity en = mc.level.getEntity((Integer) mId.invoke(ev));
            if (!(en instanceof LivingEntity e)) return;
            String id = weaponId(e.getMainHandItem());
            boolean right = "RIGHT".equals(((Enum<?>) mState.invoke(ev)).name());
            float now = e.tickCount + mc.getTimer().getGameTimeDeltaPartialTick(true);
            if (KatanaAnim.ID.equals(id)) { KatanaAnim.onAttack(e, right, now); return; }
            int count = (Integer) mCount.invoke(ev);
            if (JointMelee.has(id)) { JointMelee.onAttack(e, right, count, now); return; }   // 잠식 관절로 풀어 둔 동작 (소방도끼 …)
            Data d = data(id);
            if (d == null) return;
            GunPose.Event pick = right ? d.r : ((count & 1) == 1 ? d.l1 : d.l2);
            ATT.put(e.getId(), new Att(pick, now, id));
        } catch (Throwable ignored) {
        }
    }

    /** lrtactical:melee + MeleeWeaponId "encroach_gun:xxx" → "xxx" */
    static String weaponId(ItemStack st) {
        if (st.isEmpty()) return null;
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(st.getItem());
        if (!"lrtactical".equals(key.getNamespace()) || !"melee".equals(key.getPath())) return null;
        CustomData cd = st.get(DataComponents.CUSTOM_DATA);
        if (cd == null) return null;
        String w = cd.copyTag().getString("MeleeWeaponId");
        return w.startsWith("encroach_gun:") ? w.substring("encroach_gun:".length()) : null;
    }

    static Data data(String id) {
        if (id == null) return null;
        return CACHE.computeIfAbsent(id, k -> {
            ResourceLocation rl = EncroachMod.id("meleepose/" + k + ".json");
            Optional<Resource> r = Minecraft.getInstance().getResourceManager().getResource(rl);
            if (r.isEmpty()) return Optional.empty();
            try (Reader rd = r.get().openAsReader()) {
                return Optional.of(new Data(JsonParser.parseReader(rd).getAsJsonObject()));
            } catch (Throwable t) {
                LogUtils.getLogger().warn("[잠식] 근접 자세 {} 읽기 실패: {}", rl, t.toString());
                return Optional.empty();
            }
        }).orElse(null);
    }

    /** 살펴보기 시작 (자기 캐릭터: 살펴보기 키 · 다른 사람: 서버 알림). @return 이 무기에 살펴보기 동작이 있어 틀었으면 true */
    public static boolean onInspect(LivingEntity e) {
        hook();
        String id = weaponId(e.getMainHandItem());
        if (id == null) return false;
        Minecraft mc = Minecraft.getInstance();
        float now = e.tickCount + mc.getTimer().getGameTimeDeltaPartialTick(true);
        if (KatanaAnim.ID.equals(id) && KatanaAnim.ready()) return KatanaAnim.onInspect(e, now);
        if (JointMelee.has(id)) return JointMelee.onInspect(e, now);
        Data d = data(id);
        if (d == null || d.insp == null) return false;
        ATT.put(e.getId(), new Att(d.insp, now, id));
        return true;
    }

    /** 자세 파일(meleepose/&lt;무기&gt;.json)의 inspect 클립 (없으면 null) — 카타나 3인칭 살펴보기가 씀 */
    static GunPose.Event inspectEvent(String id) {
        Data d = data(id);
        return d == null ? null : d.insp;
    }

    public static void clear() {
        CACHE.clear();
        KatanaAnim.clear();
        JointMelee.clear();
    }

    public static boolean active(LivingEntity e) {
        hook();
        if (e.getMainArm() != HumanoidArm.RIGHT) return false;
        String id = weaponId(e.getMainHandItem());
        if (KatanaAnim.ID.equals(id) && KatanaAnim.ready()) return true;
        return JointMelee.has(id) || data(id) != null;
    }

    public static void pose(LivingEntity e, HumanRig.Skeleton skel, float t, Object model, float headYaw, float headPitch) {
        String id = weaponId(e.getMainHandItem());
        if (KatanaAnim.ID.equals(id) && KatanaAnim.ready()) {
            KatanaAnim.pose(e, skel, t, model, headYaw, headPitch);
            return;
        }
        if (JointMelee.has(id)) {
            JointMelee.pose(e, id, skel, t, model, headYaw, headPitch);
            return;
        }
        Data d = data(id);
        if (d == null) return;
        float[] p = d.hold.clone();
        Att a = ATT.get(e.getId());
        if (a != null && !id.equals(a.weapon())) {      // 무기를 바꾸면 하던 동작은 버림
            ATT.remove(e.getId());
            a = null;
        }
        if (a != null) {
            float dt = t - a.start();
            if (dt < 0 || dt > a.ev().len + 1) ATT.remove(e.getId());
            else p = a.ev().at(Math.min(dt, a.ev().len)).clone();
        }
        p[1] += headYaw * 0.2F;
        GunPose.apply(skel, p, d.full ? JointMelee.legWeight(e) : 0F);   // 전신 자세면 서 있을 때 다리도 (걸으면 바닐라 다리)
        skel.addWorld(HumanRig.HEAD, headPitch * 0.7F, headYaw * 0.75F, 0);
        skel.fk();
        GunAnim.setTool(model, new float[][]{skel.quat(HumanRig.TOOL_R), skel.quat(HumanRig.TOOL_L)});
    }

    record Att(GunPose.Event ev, float start, String weapon) {}

    static final class Data {
        final float[] hold;
        final GunPose.Event l1, l2, r;
        final GunPose.Event insp;      // 살펴보기 (없으면 null)
        final boolean full;            // full_body: 다리 값(19–26)도 씀 — 서 있을 때만 (2026-12-21)

        Data(JsonObject o) {
            JsonArray h = o.getAsJsonArray("hold");
            hold = new float[h.size()];
            for (int i = 0; i < hold.length; i++) hold[i] = h.get(i).getAsFloat();
            l1 = new GunPose.Event(o.getAsJsonObject("left1"));
            l2 = new GunPose.Event(o.getAsJsonObject("left2"));
            r = new GunPose.Event(o.getAsJsonObject("right"));
            insp = o.has("inspect") ? new GunPose.Event(o.getAsJsonObject("inspect")) : null;
            full = o.has("full_body") && o.get("full_body").getAsBoolean();
        }
    }
}
