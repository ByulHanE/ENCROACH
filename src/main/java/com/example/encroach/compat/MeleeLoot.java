package com.example.encroach.compat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetCustomDataFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.LootTableLoadEvent;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 잠식 근접무기(LR Tactical 근접무기: lrtactical:melee + custom_data MeleeWeaponId)를 건물 상자 전리품에 넣음 — 요구 #294 (근접무기는 전리품 위주).
 * 상자 표(JSON)에 lrtactical 아이템을 직접 쓰면 LR 이 없을 때 표 전체가 깨지므로, 표를 불러올 때 코드로 한 칸(pool)을 덧붙임. LR 이 없으면 아무것도 안 함.
 * 한 칸 = 1번 뽑기: 무기 가중치 + 빈칸(100 − 합) → 가중치 = 상자 하나에서 나올 확률(%).
 */
public final class MeleeLoot {
    private MeleeLoot() {}
    /** 상자 표 → (근접무기 id → 확률 %) */
    static final Map<String, Map<String, Integer>> TABLES = new LinkedHashMap<>();
    /** 상자 표 → (의약품 id → 확률 %) — static 블록보다 먼저 만들어야 함 (요구 #304 시작 오류: MEDS null) */
    static final Map<String, Map<String, Integer>> MEDS = new LinkedHashMap<>();
    static void put(String table, String melee, int pct) { TABLES.computeIfAbsent(table, k -> new LinkedHashMap<>()).put(melee, pct); }
    static {
        put("encroach:chests/city_warehouse", "encroach_gun:fire_axe", 6);           // 소방도끼: 창고 · 관공서
        put("encroach:chests/city_government", "encroach_gun:fire_axe", 8);
        // 근접무기 12종 (요구 #305) — 연구 시트 '얻는 곳'. 나무 창은 제작만.
        String[][] m12 = {
                {"city_office", "box_cutter", "6"}, {"city_warehouse", "box_cutter", "5"}, {"city_house", "box_cutter", "3"},
                {"city_house", "sashimi", "3"}, {"city_apartment", "sashimi", "3"},
                {"city_house", "cleaver", "3"}, {"city_apartment", "cleaver", "3"}, {"city_fridge", "cleaver", "2"},
                {"city_warehouse", "machete", "4"}, {"acr_supply", "machete", "5"},
                {"city_warehouse", "claw_hammer", "6"}, {"city_house", "claw_hammer", "3"}, {"city_government", "claw_hammer", "3"},
                {"city_warehouse", "pipe_wrench", "5"}, {"city_government", "pipe_wrench", "3"},
                {"city_house", "frying_pan", "3"}, {"city_apartment", "frying_pan", "3"},
                {"city_warehouse", "sledgehammer", "3"}, {"city_government", "sledgehammer", "2"},
                {"city_warehouse", "boxing_gloves", "2"}, {"city_house", "boxing_gloves", "1"}, {"city_apartment", "boxing_gloves", "1"},
                {"city_warehouse", "sickle", "4"}, {"city_house", "sickle", "2"},
                {"city_warehouse", "pitchfork", "3"}, {"city_house", "pitchfork", "1"}};
        for (String[] e : m12) put("encroach:chests/" + e[0], "encroach_gun:" + e[1], Integer.parseInt(e[2]));
        // 잠식 의료품 (요구 #304, 전리품만) — 상자 하나에서 나올 확률 %
        med("encroach:chests/city_medicine", 32, 14, 10, 6, 10, 5);                 // 약국 · 병원
        med("encroach:chests/acr_supply", 10, 20, 15, 10, 4, 8);                    // ACR 보급
        med("encroach:chests/state_shelter", 16, 8, 5, 3, 6, 2);                    // 국가 대피소
        med("encroach:chests/city_government", 8, 6, 5, 2, 4, 1);
        med("encroach:chests/city_house", 10, 2, 1, 0, 3, 0);
        med("encroach:chests/city_apartment", 10, 2, 1, 0, 3, 0);
        med("encroach:chests/city_office", 7, 1, 1, 0, 2, 0);
        med("encroach:chests/city_warehouse", 5, 2, 2, 0, 4, 3);
        med("encroach:chests/arche_lab", 8, 0, 2, 6, 2, 1);
        med("encroach:chests/supply_basic", 10, 0, 0, 0, 0, 0);                         // 보급 (12/9 · 63)
        med("encroach:chests/supply_medical", 12, 8, 6, 6, 5, 3);
        med("encroach:chests/supply_military", 4, 8, 6, 4, 0, 3);
        med("encroach:chests/supply_special", 4, 10, 8, 8, 0, 5);
    }
    static void med(String table, int bandage, int army, int tq, int hemo, int splint, int alu) {
        Map<String, Integer> m = MEDS.computeIfAbsent(table, k -> new LinkedHashMap<>());
        String[] ids = {"aseptic_bandage", "army_bandage", "tourniquet", "hemostatic", "splint", "alu_splint"}; int[] p = {bandage, army, tq, hemo, splint, alu};
        for (int i = 0; i < ids.length; i++) if (p[i] > 0) m.put("encroach_gun:" + ids[i], p[i]);
    }

    public static void init() {
        if (!ModList.get().isLoaded("lrtactical")) return;
        NeoForge.EVENT_BUS.addListener(MeleeLoot::onLoad);
    }

    static void onLoad(LootTableLoadEvent e) {
        Map<String, Integer> md = MEDS.get(e.getName().toString());
        if (md != null) addPool(e, "consumable", "ConsumableId", "encroach_meds", md);
        Map<String, Integer> m = TABLES.get(e.getName().toString());
        if (m == null) return;
        Item melee = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("lrtactical", "melee"));
        if (melee == Items.AIR) return;
        LootPool.Builder b = LootPool.lootPool().name("encroach_melee").setRolls(ConstantValue.exactly(1));
        int sum = 0;
        for (var en : m.entrySet()) {
            CompoundTag t = new CompoundTag(); t.putString("MeleeWeaponId", en.getKey());
            b.add(LootItem.lootTableItem(melee).setWeight(en.getValue()).apply(SetCustomDataFunction.setCustomData(t)));
            sum += en.getValue();
        }
        if (sum < 100) b.add(EmptyLootItem.emptyItem().setWeight(100 - sum));
        e.getTable().addPool(b.build());
    }

    /** lrtactical:<base> + custom_data {key: id} 한 칸 (확률 합 100 넘으면 두 칸으로 나눔) */
    static void addPool(LootTableLoadEvent e, String base, String key, String name, Map<String, Integer> m) {
        Item it = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("lrtactical", base));
        if (it == Items.AIR) return;
        LootPool.Builder b = LootPool.lootPool().name(name).setRolls(ConstantValue.exactly(1));
        int sum = 0;
        for (var en : m.entrySet()) {
            CompoundTag t = new CompoundTag(); t.putString(key, en.getKey());
            b.add(LootItem.lootTableItem(it).setWeight(en.getValue()).apply(SetCustomDataFunction.setCustomData(t)));
            sum += en.getValue();
        }
        if (sum < 100) b.add(EmptyLootItem.emptyItem().setWeight(100 - sum));
        e.getTable().addPool(b.build());
    }
}
