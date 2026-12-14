package com.example.encroach.client.gun;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.HumanRig;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.entity.Entity;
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
 * 3인칭 근접무기 관절 동작 (12/7 모션 개편) — 잠식 근접무기(encroach_gun:*)를 든 사람의 두 팔 · 가슴 · 머리를 관절로 움직임.
 * 들고 있는 동안 = '쥔 자세' (긴 두 손 무기는 오른손 = 자루 끝, 왼손 = 자루 가운데 쪽), 공격 = LR 이 모든 사람에게 보내는 근접 공격 신호
 * (me.xjqsh.lrtactical.api.event.MeleePreAttackEvent: 누가 · 왼쪽/오른쪽 · 몇 번째)를 받아 왼①/왼②/오른 동작을 틂.
 * 자세 = GunPose 와 같은 값 36개 (tools/melee/mrw_tp.py 가 assets/encroach/meleepose/<무기>.json 으로 만듦).
 * 무기 방향: LR 근접 모델은 총과 같은 길로 그려져 모델 +y(자루 → 머리) = 총 틀 '위', 모델 −z(날) = 총 틀 '앞' → 손잡이(Tool) 회전으로 줌.
 * LR 이 없거나 잠식 무기가 아니면 아무것도 안 함 (클래스를 직접 부르지 않고 리플렉션만).
 */
public final class MeleeAnim {
    private MeleeAnim() {}

    private static final class Data {
        final float[] hold; final GunPose.Event l1, l2, r;
        Data(JsonObject o) {
            com.google.gson.JsonArray h = o.getAsJsonArray("hold"); hold = new float[h.size()];
            for (int i = 0; i < hold.length; i++) hold[i] = h.get(i).getAsFloat();
            l1 = new GunPose.Event(o.getAsJsonObject("left1")); l2 = new GunPose.Event(o.getAsJsonObject("left2")); r = new GunPose.Event(o.getAsJsonObject("right"));
        }
    }
    private record Att(GunPose.Event ev, float start) {}

    private static final Map<String, Optional<Data>> CACHE = new HashMap<>();
    private static final Map<Integer, Att> ATT = new HashMap<>();
    private static boolean hooked;
    private static Method mId, mState, mCount;

    // ---------------------------------------------------------------- LR 공격 신호
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void hook() {
        if (hooked) return;
        hooked = true;
        if (!ModList.get().isLoaded("lrtactical")) return;
        try {
            Class c = Class.forName("me.xjqsh.lrtactical.api.event.MeleePreAttackEvent");
            mId = c.getMethod("getPlayerId"); mState = c.getMethod("getState"); mCount = c.getMethod("getActionCount");
            NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL, true, c, (java.util.function.Consumer) (Object e) -> onAttack((Event) e));
        } catch (Throwable t) {
            com.mojang.logging.LogUtils.getLogger().warn("[잠식] LR 근접 공격 신호를 못 찾음 — 3인칭 근접 동작은 쥔 자세만: {}", t.toString());
        }
    }

    private static void onAttack(Event e) {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) return;
            Entity en = mc.level.getEntity((Integer) mId.invoke(e));
            if (!(en instanceof LivingEntity le)) return;
            Data d = data(weaponId(le.getMainHandItem()));
            if (d == null) return;
            boolean right = "RIGHT".equals(((Enum<?>) mState.invoke(e)).name());
            int n = (Integer) mCount.invoke(e);
            GunPose.Event ev = right ? d.r : ((n & 1) == 1 ? d.l1 : d.l2);
            ATT.put(le.getId(), new Att(ev, le.tickCount + mc.getTimer().getGameTimeDeltaPartialTick(true)));
        } catch (Throwable ignored) {}
    }

    // ---------------------------------------------------------------- 자료
    /** 손에 든 LR 근접무기 id 가 잠식 것이면 이름(fire_axe 등), 아니면 null */
    static String weaponId(ItemStack s) {
        if (s.isEmpty()) return null;
        ResourceLocation k = BuiltInRegistries.ITEM.getKey(s.getItem());
        if (!"lrtactical".equals(k.getNamespace()) || !"melee".equals(k.getPath())) return null;
        CustomData cd = s.get(DataComponents.CUSTOM_DATA);
        if (cd == null) return null;
        String id = cd.copyTag().getString("MeleeWeaponId");
        return id.startsWith("encroach_gun:") ? id.substring("encroach_gun:".length()) : null;
    }

    static Data data(String w) {
        if (w == null) return null;
        return CACHE.computeIfAbsent(w, k -> {
            ResourceLocation rl = EncroachMod.id("meleepose/" + k + ".json");
            try {
                Optional<Resource> r = Minecraft.getInstance().getResourceManager().getResource(rl);
                if (r.isEmpty()) return Optional.empty();
                try (Reader rd = r.get().openAsReader()) { return Optional.of(new Data(JsonParser.parseReader(rd).getAsJsonObject())); }
            } catch (Exception ex) {
                com.mojang.logging.LogUtils.getLogger().warn("[잠식] 근접무기 자세 읽기 실패 {}: {}", rl, ex.toString());
                return Optional.empty();
            }
        }).orElse(null);
    }

    public static void clear() { CACHE.clear(); }

    // ---------------------------------------------------------------- 자세
    /** 이 사람에게 근접 관절 동작을 얹어야 함 (잠식 근접무기를 오른손에 듦) */
    public static boolean active(LivingEntity e) {
        hook();
        return e.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT && data(weaponId(e.getMainHandItem())) != null;
    }

    /** PlayerJoints.finish 의 자세 단계 — age · 시선(도)은 setupAnim 인자 그대로 */
    public static void pose(LivingEntity e, HumanRig.Skeleton sk, float age, Object model, float headYaw, float headPitch) {
        Data d = data(weaponId(e.getMainHandItem()));
        if (d == null) return;
        float[] v = d.hold.clone();
        Att a = ATT.get(e.getId());
        if (a != null) {
            float t = age - a.start();
            if (t < 0 || t > a.ev().len + 1) ATT.remove(e.getId());
            else v = a.ev().at(Math.min(t, a.ev().len)).clone();
        }
        v[1] += headYaw * 0.2F;                                     // 허리가 시선 쪽으로 조금 돎
        GunPose.apply(sk, v, 0);
        sk.addWorld(HumanRig.HEAD, headPitch * 0.7F, headYaw * 0.75F, 0);
        sk.fk();
        GunAnim.setTool(model, new float[][]{sk.quat(HumanRig.TOOL_R), sk.quat(HumanRig.TOOL_L)});
    }
}
