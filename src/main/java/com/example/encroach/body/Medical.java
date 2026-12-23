package com.example.encroach.body;

import com.example.encroach.BodyConfig;
import com.example.encroach.compat.LrPmc;
import com.example.encroach.effect.ModEffects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 치료 아이템 → 부위 치료 (요구 #206). 새 의료품은 만들지 않고, NPC 가 맞았을 때 쓰는 아이템(LesRaisins Tactical 의약품 등)을
 * 플레이어와 NPC 가 같이 씀 — 어떤 아이템이 무엇을 고치는지는 설정 encroach-body.toml [medical] items (용도 재정의는 거기서).
 * 플레이어: 아이템을 다 쓰면(사용 끝 이벤트) 적용. NPC: PmcEntity 가 의약품을 쓸 때 applyKey 로 적용.
 * NPC AI 문서: tools/mobdocs/ai/의료품_용도_NPC.md
 */
public final class Medical {
    private Medical() {}

    /** 치료 용도 */
    public enum Need { LIGHT_BLEED, HEAVY_BLEED, FRACTURE, HP, BLACKED, PAIN }

    /** 한 아이템의 치료 효과 (용도 → 값: 개수 · 회복량 · 초) */
    public record Def(Map<Need, Integer> fx, boolean limbsOnly) {
        public Set<Need> needs() { return fx.isEmpty() ? EnumSet.noneOf(Need.class) : EnumSet.copyOf(fx.keySet()); }
    }

    // ---------------------------------------------------------------- 설정 읽기
    private static List<? extends String> lastList; private static Map<String, Def> table = Map.of();
    static Map<String, Def> table() {
        List<? extends String> l = BodyConfig.MED_MAP.get();
        if (l == lastList) return table;
        Map<String, Def> m = new HashMap<>();
        for (String line : l) {
            int eq = line.indexOf('=');
            if (eq <= 0) continue;
            String key = line.substring(0, eq).trim().toLowerCase(Locale.ROOT);
            Map<Need, Integer> fx = new java.util.EnumMap<>(Need.class);
            boolean limbs = false;
            for (String tok : line.substring(eq + 1).split(",")) {
                String t = tok.trim().toUpperCase(Locale.ROOT);
                if (t.isEmpty()) continue;
                if (t.equals("LIMBS")) { limbs = true; continue; }
                String[] kv = t.split(":");
                try {
                    Need n = Need.valueOf(kv[0].trim());
                    int v = kv.length > 1 ? Integer.parseInt(kv[1].trim()) : n == Need.PAIN ? 240 : n == Need.HP ? 50 : 1;
                    fx.put(n, v);
                } catch (IllegalArgumentException ignored) {}
            }
            if (!fx.isEmpty()) m.put(key, new Def(fx, limbs));
        }
        for (String[] d : BUILTIN) {                                   // 잠식 의료품 6종 (요구 #304) — 설정 표에 같은 키가 없을 때만
            if (m.containsKey(d[0])) continue;
            Map<Need, Integer> fx = new java.util.EnumMap<>(Need.class); boolean limbs = false;
            for (String tok : d[1].split(",")) { String t = tok.trim(); if (t.equals("LIMBS")) { limbs = true; continue; } String[] kv = t.split(":"); fx.put(Need.valueOf(kv[0]), kv.length > 1 ? Integer.parseInt(kv[1]) : 1); }
            m.put(d[0], new Def(fx, limbs));
        }
        table = m; lastList = l;
        return m;
    }

    /** 잠식 의료품 기본 효과 (요구 #304): 붕대 = 가벼운 출혈, 지혈대 = 팔다리 심한 출혈, 지혈 과립 주입기 = 어디든 심한 출혈, 부목 = 골절. 한 번 쓸 때마다 한 곳. */
    static final String[][] BUILTIN = {
        {"encroach_gun:aseptic_bandage", "LIGHT_BLEED"}, {"encroach_gun:army_bandage", "LIGHT_BLEED"},
        {"encroach_gun:tourniquet", "HEAVY_BLEED, LIMBS"}, {"encroach_gun:hemostatic", "HEAVY_BLEED"},
        {"encroach_gun:splint", "FRACTURE, LIMBS"}, {"encroach_gun:alu_splint", "FRACTURE, LIMBS"}};

    /** 이 효과로 지금 고칠 곳이 하나라도 있는지 (잠식 의료품: 없으면 쓰기 시작을 막아 낭비 방지) */
    public static boolean canTreat(LivingEntity e, Def d) {
        if (d == null || !Body.tracked(e)) return true;
        BodyState s = Body.state(e);
        for (Need n : d.fx().keySet()) {
            if (n == Need.PAIN) return true;
            if (target(s, n, -1, d.limbsOnly()) != null) return true;
        }
        return false;
    }

    /** 아이템의 표 키: lrtactical 의약품 = lrtactical:<의약품 id>, 나머지 = 아이템 id */
    public static String key(ItemStack st) {
        if (st.isEmpty()) return null;
        String lr = LrPmc.consumableId(st);
        if (lr != null) return lr;
        return BuiltInRegistries.ITEM.getKey(st.getItem()).toString();
    }
    public static Def def(ItemStack st) { String k = key(st); return k == null ? null : table().get(k); }
    public static Def def(String key) { return key == null ? null : table().get(key.toLowerCase(Locale.ROOT)); }
    /** 이 아이템이 부위 치료로 고치는 것 (없으면 빈 집합) */
    public static Set<Need> treats(ItemStack st) { Def d = def(st); return d == null ? EnumSet.noneOf(Need.class) : d.needs(); }

    // ---------------------------------------------------------------- 무엇이 필요한가
    public static Set<Need> needs(LivingEntity e) {
        Set<Need> out = EnumSet.noneOf(Need.class);
        if (!Body.tracked(e)) return out;
        BodyState s = Body.state(e);
        if (s.heavyBleed != 0) out.add(Need.HEAVY_BLEED);
        if (s.lightBleed != 0) out.add(Need.LIGHT_BLEED);
        if (s.fracture != 0) out.add(Need.FRACTURE);
        for (BodyPart p : BodyPart.ALL) {
            if (s.blacked(p)) out.add(Need.BLACKED);
            else if (s.hp[p.ordinal()] < s.effMax(p) - 0.5F) out.add(Need.HP);
        }
        if (Body.pain(s) && !e.hasEffect(ModEffects.PAINLESS)) out.add(Need.PAIN);
        return out;
    }

    static final BodyPart[] ORDER = {BodyPart.THORAX, BodyPart.HEAD, BodyPart.STOMACH, BodyPart.LEFT_LEG, BodyPart.RIGHT_LEG, BodyPart.LEFT_ARM, BodyPart.RIGHT_ARM};
    static final BodyPart[] SURGERY_ORDER = {BodyPart.STOMACH, BodyPart.LEFT_LEG, BodyPart.RIGHT_LEG, BodyPart.LEFT_ARM, BodyPart.RIGHT_ARM};
    static boolean ok(BodyState s, Need n, BodyPart p, boolean limbs) {
        if (limbs && !p.limb()) return false;
        return switch (n) {
            case LIGHT_BLEED -> s.has(s.lightBleed, p) || Bite.coverable(s, p);   // 물린 상처도 붕대로 덮음 (12/11)
            case HEAVY_BLEED -> s.has(s.heavyBleed, p);
            case FRACTURE -> s.has(s.fracture, p);
            case BLACKED -> s.blacked(p) && !p.vital();
            case HP -> !s.blacked(p) && s.hp[p.ordinal()] < s.effMax(p) - 0.5F;
            case PAIN -> true;
        };
    }
    /** 용도 하나로 고칠 부위 (고른 부위가 맞으면 그것) — 없으면 null */
    public static BodyPart target(BodyState s, Need n, int preferred, boolean limbs) {
        BodyPart pref = BodyPart.of(preferred);
        if (pref != null && ok(s, n, pref, limbs)) return pref;
        if (n == Need.HP) {
            BodyPart best = null; float br = 2;
            for (BodyPart p : ORDER) if (ok(s, n, p, limbs)) { float r = s.ratio(p); if (r < br) { br = r; best = p; } }
            return best;
        }
        if (n == Need.LIGHT_BLEED) for (BodyPart p : ORDER) if (s.has(s.lightBleed, p) && (!limbs || p.limb())) return p;   // 피 나는 곳 먼저, 그다음 물린 상처 덮기
        for (BodyPart p : n == Need.BLACKED ? SURGERY_ORDER : ORDER) if (ok(s, n, p, limbs)) return p;
        return null;
    }

    /**
     * 치료 실행 (아이템 소모 · 기다리는 시간은 부른 쪽이). 효과가 하나라도 들었으면 true, 고친 부위 목록은 out 에.
     * 순서: 심한 출혈 → 가벼운 출혈 → 골절 → 마비 → 체력 → 무통.
     */
    public static boolean apply(LivingEntity target, Def d, List<BodyPart> out) {
        if (d == null || !Body.tracked(target)) return false;
        BodyState s = Body.state(target);
        boolean any = false;
        for (Need n : new Need[]{Need.HEAVY_BLEED, Need.LIGHT_BLEED, Need.FRACTURE, Need.BLACKED, Need.HP, Need.PAIN}) {
            Integer v = d.fx().get(n);
            if (v == null) continue;
            switch (n) {
                case PAIN -> { target.addEffect(new MobEffectInstance(ModEffects.PAINLESS, v * 20, 0, false, true, true)); any = true; }
                case HP -> {
                    float left = v;
                    for (int k = 0; k < BodyPart.N && left > 0.01F; k++) {
                        BodyPart p = target(s, n, k == 0 ? s.selected : -1, d.limbsOnly());
                        if (p == null) break;
                        left -= Body.heal(s, p, left, false);
                        if (out != null && !out.contains(p)) out.add(p);
                        any = true;
                    }
                }
                default -> {
                    for (int c = 0; c < v; c++) {
                        BodyPart p = target(s, n, c == 0 ? s.selected : -1, d.limbsOnly());
                        if (p == null) break;
                        int i = p.ordinal();
                        switch (n) {
                            case LIGHT_BLEED -> { s.lightBleed &= ~p.bit(); Bite.bandage(s, p); }
                            case HEAVY_BLEED -> { s.heavyBleed &= ~p.bit(); Bite.bandage(s, p); }
                            case FRACTURE -> s.fracture &= ~p.bit();
                            case BLACKED -> { s.hp[i] = 1; s.maxLoss[i] = (float) (s.max[i] * BodyConfig.SURGERY_MAX_LOSS.get()); s.fracture &= ~p.bit(); }
                            default -> {}
                        }
                        if (out != null && !out.contains(p)) out.add(p);
                        any = true;
                    }
                }
            }
        }
        if (any) { s.dirty = true; if (target instanceof Player p) Body.syncHealth(p, s); }
        return any;
    }
    /** 아이템으로 치료 (아이템은 이미 쓴 것으로 봄) */
    public static boolean applyStack(LivingEntity target, ItemStack st, List<BodyPart> out) { return apply(target, def(st), out); }
    /** 표 키로 치료 (NPC: "lrtactical:carfak" 등) */
    public static boolean applyKey(LivingEntity target, String key) { return apply(target, def(key), new ArrayList<>()); }
}
