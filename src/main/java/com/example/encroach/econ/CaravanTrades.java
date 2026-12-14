package com.example.encroach.econ;

import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * 캐러밴 상인(상인 2번) 물건 — 「잠식 떠돌이 상인 기획서」 거래 표. 고물상(배급표 1~35장)보다 한 단계 위 물건.
 *  파는 것: 생필품 3~4 (2~10) · 의약품 2~3 (12~40) · 장비 2~3 (15~45) · 탄약 1~2 (TaCZ, 10~30) · 특별품 50% 1개 (40~80)
 *  사 주는 것 4~5: 감염체 부산물 · 귀금속 · 구리 (받는 값 2~18). 재고는 품목마다 1~3, 장마다 새로 고름 (다 팔리면 그 장은 끝)
 *  값: 장마다 ±jitter%, 붉은 달 다음 장은 +markup% (파는 값만)
 */
public final class CaravanTrades {
    private CaravanTrades() {}

    /** {id, 개수, 값} 표에서 n 개 */
    private static void pick(List<Trades.Offer> l, String[][] pool, int n, boolean sell, RandomSource r, float mult, int jitter) {
        List<String[]> p = new ArrayList<>(List.of(pool));
        for (int i = 0; i < n && !p.isEmpty(); i++) {
            String[] o = p.remove(r.nextInt(p.size()));
            Trades.add(l, o[0], Integer.parseInt(o[1]), price(Integer.parseInt(o[2]), r, mult, jitter), sell, 1 + r.nextInt(3));
        }
    }
    static int price(int base, RandomSource r, float mult, int jitter) {
        float j = 1F + (r.nextFloat() * 2F - 1F) * jitter / 100F;
        return Math.max(1, Math.round(base * j * mult));
    }

    public static List<Trades.Offer> roll(RandomSource r, int markupPct, int jitter, int camp_x, int camp_z) {
        List<Trades.Offer> l = new ArrayList<>();
        float mult = 1F + markupPct / 100F;
        String[][] basics = {{"encroach:bottled_water", "3", "4"}, {"encroach:canned_beans", "2", "4"}, {"encroach:canned_meat", "2", "5"}, {"encroach:canned_tuna", "2", "4"},
                {"encroach:mre", "1", "9"}, {"encroach:energy_bar", "3", "5"}, {"encroach:canned_peaches", "2", "5"}, {"encroach:canned_beef_stew", "2", "6"},
                {"encroach:hardtack", "4", "3"}, {"encroach:beef_jerky", "3", "5"}};
        String[][] meds = {{"encroach:first_aid_kit", "1", "14"}, {"encroach:concentrated_antidote", "1", "28"}, {"encroach:purge_serum", "1", "36"},
                {"encroach:mycelium_suppressant", "2", "16"}, {"encroach:detox_injection", "1", "22"}, {"encroach:regen_stimulant", "1", "30"}};
        String[][] gear = {{"encroach:tactical_vest", "1", "40"}, {"encroach:chest_rig", "1", "28"}, {"encroach:gasoline_can", "1", "18"},
                {"encroach:car_battery", "1", "24"}, {"encroach:camp_stove", "1", "15"}, {"encroach:butane_canister", "3", "10"},
                {"encroach:gas_mask", "1", "34"}, {"encroach:gas_mask_filter", "3", "8"}};                                     // 12/11 방독면
        pick(l, basics, 3 + r.nextInt(2), false, r, mult, jitter);
        pick(l, meds, 2 + r.nextInt(2), false, r, mult, jitter);
        pick(l, gear, 2 + r.nextInt(2), false, r, mult, jitter);
        if (com.example.encroach.EncroachMod.TACZ) com.example.encroach.compat.AmmoGrade.caravanOffers(l, r, mult);
        if (r.nextFloat() < 0.5F) {                                             // 특별품 1개
            int k = r.nextInt(3);
            ItemStack s = ItemStack.EMPTY; int base = 60;
            if (k == 0) {
                var cities = com.example.encroach.world.geo.Places.CITIES;
                if (!cities.isEmpty()) { s = com.example.encroach.item.MapChipItem.of(cities.get(r.nextInt(cities.size()))); base = 48; }
            } else if (k == 1) {
                var sk = com.example.encroach.skill.Skill.values();
                s = com.example.encroach.item.SkillChipItem.of(sk[r.nextInt(sk.length)], 1); base = 62;
            }
            if (s.isEmpty()) {
                String[] dev = {"encroach:solar_panel", "encroach:gas_generator", "encroach:wind_turbine"};
                List<Trades.Offer> one = new ArrayList<>();
                Trades.add(one, dev[r.nextInt(dev.length)], 1, price(72, r, mult, jitter), false, 1);
                l.addAll(one);
            } else Trades.addStack(l, s, price(base, r, mult, jitter), false, 1);
        }
        String[][] buy = {{"encroach:screamer_vocal_sac", "1", "14"}, {"encroach:amalgam_heart", "1", "18"}, {"encroach:taint_gland", "2", "10"},
                {"encroach:ropen_spore_sac", "1", "12"}, {"encroach:spore_crystal", "2", "12"}, {"encroach:pulsing_heartstone", "1", "18"},
                {"minecraft:gold_ingot", "2", "5"}, {"minecraft:copper_ingot", "8", "3"}, {"minecraft:diamond", "1", "17"}, {"minecraft:redstone", "16", "3"}};
        List<String[]> b = new ArrayList<>(List.of(buy));
        for (int i = 0, n = 4 + r.nextInt(2); i < n && !b.isEmpty(); i++) {
            String[] o = b.remove(r.nextInt(b.size()));
            Trades.add(l, o[0], Integer.parseInt(o[1]), price(Integer.parseInt(o[2]), r, 1F, jitter), true, 3 + r.nextInt(4));
        }
        return l;
    }
}
