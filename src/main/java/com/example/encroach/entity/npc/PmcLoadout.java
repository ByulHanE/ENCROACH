package com.example.encroach.entity.npc;

import net.minecraft.util.RandomSource;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * ACR 대원 장비표 — 병과마다 총(부착물 무작위 조합)과 ZeroContact 기본 장비 조합.
 *  - 헬멧+방탄복은 '세트'로만 입음 (같은 계열 색). 분대는 한 세트 계열(위장 테마)을 공유 → 같은 부대처럼 보이고, 마스크·리그·배낭·전투복으로 개인차
 *  - 수류탄(LesRaisins M67·RGN·섬광·연막)과 의약품(AI-2·CAR·혈액팩·아목시실린·이부프로펜·금성 연고·바셀린) 개수도 여기서 정함
 */
public final class PmcLoadout {
    /** 총: id, 탄창, 부착물 후보 (칸 → 후보들, null = 비움 가능) */
    record Gun(String id, int mag, Map<String, String[]> att) {}

    static final String[] SIGHT = {"tacz:sight_exp3", "tacz:sight_t2", "tacz:sight_uh1", "tacz:sight_coyote"};
    static final String[] MID = {"tacz:scope_hamr", "tacz:scope_elcan_4x", "tacz:scope_lpvo_1_6", "tacz:scope_acog_ta31"};
    static final String[] SUPP = {"tacz:muzzle_silencer_knight_qd", "tacz:muzzle_silencer_socom_rc1", "tacz:muzzle_silencer_phantom_s1"};
    static final String[] BRAKE = {"tacz:muzzle_compensator_trident", "tacz:muzzle_brake_cyclone_d2"};
    static final String[] GRIP = {"tacz:grip_magpul_afg_2", "tacz:grip_vertical_ranger", "tacz:grip_td", "tacz:grip_vertical_military"};
    static final String[] LASER = {"tacz:laser_peq15", "tacz:laser_ngal", null};
    static final String[] SG_MUZZLE = {"tacz:muzzle_choke_sg", "tacz:muzzle_brake_mastiff_sg", null};

    static Map<String, String[]> rifle() {
        Map<String, String[]> m = new HashMap<>();
        m.put("scope", cat(SIGHT, MID)); m.put("muzzle", cat(SUPP, BRAKE)); m.put("grip", GRIP); m.put("laser", LASER);
        return m;
    }

    static final Map<PmcEntity.Role, List<Gun>> GUNS = Map.of(
            PmcEntity.Role.RIFLEMAN, List.of(
                    new Gun("tacz:hk416d", 30, rifle()), new Gun("tacz:mk18", 30, rifle()), new Gun("tacz:scar_l", 30, rifle()),
                    new Gun("tacz:g36k", 30, rifle()), new Gun("tacz:mcx_spear_lt", 30, rifle()),
                    new Gun("tacz:hk_mp7a1", 20, Map.of("scope", SIGHT, "muzzle", SUPP, "laser", LASER))),
            PmcEntity.Role.SHOTGUNNER, List.of(
                    new Gun("tacz:m1014", 6, Map.of("scope", new String[]{"tacz:sight_t2", "tacz:sight_uh1", null}, "muzzle", SG_MUZZLE)),
                    new Gun("tacz:spas_12", 5, Map.of("scope", new String[]{"tacz:sight_t2", null}, "muzzle", SG_MUZZLE)),
                    new Gun("tacz:aa12", 8, Map.of("scope", new String[]{"tacz:sight_exp3", "tacz:sight_t2"}, "grip", GRIP, "muzzle", SG_MUZZLE)),
                    new Gun("tacz:m870", 5, Map.of("muzzle", SG_MUZZLE))),
            PmcEntity.Role.SNIPER, List.of(
                    new Gun("tacz:ai_awp", 5, Map.of("scope", new String[]{"tacz:scope_standard_8x", "tacz:scope_mk5hd", "tacz:scope_vudu"}, "muzzle", new String[]{"tacz:muzzle_silencer_ursus", "tacz:muzzle_silencer_knight_qd", null})),
                    new Gun("tacz:mk14", 10, Map.of("scope", new String[]{"tacz:scope_lpvo_1_6", "tacz:scope_mk5hd", "tacz:scope_elcan_4x"}, "muzzle", SUPP, "grip", GRIP)),
                    new Gun("tacz:scar_h", 20, Map.of("scope", new String[]{"tacz:scope_acog_ta31", "tacz:scope_elcan_4x", "tacz:scope_lpvo_1_6"}, "muzzle", cat(SUPP, BRAKE), "grip", GRIP, "laser", LASER))),
            PmcEntity.Role.PURIFIER, List.of(),
            // ---- 국가 세력: 부착물은 가볍게 (경찰은 순정)
            PmcEntity.Role.POLICE, List.of(new Gun("tacz:glock_17", 17, Map.of()), new Gun("tacz:p320", 12, Map.of()),
                    new Gun("tacz:m9a4", 15, Map.of()), new Gun("tacz:rhino357", 6, Map.of())),
            PmcEntity.Role.POLICE_RIOT, List.of(new Gun("tacz:m870", 5, Map.of()), new Gun("tacz:hk_mp5a5", 30, Map.of("scope", new String[]{"tacz:sight_t2", null}))),
            PmcEntity.Role.SOLDIER, List.of(
                    new Gun("tacz:m16a4", 30, Map.of("scope", new String[]{"tacz:scope_acog_ta31", "tacz:sight_exp3", null}, "grip", new String[]{"tacz:grip_vertical_military", null})),
                    new Gun("tacz:m4a1", 30, Map.of("scope", new String[]{"tacz:sight_exp3", "tacz:sight_coyote", "tacz:scope_acog_ta31"}, "grip", new String[]{"tacz:grip_vertical_military", null}))),
            PmcEntity.Role.SOLDIER_MG, List.of(new Gun("tacz:m249", 75, Map.of("scope", new String[]{"tacz:sight_exp3", null}))),
            PmcEntity.Role.CITIZEN, List.of(), PmcEntity.Role.TRADER, List.of());

    /** 분대 위장 테마: 헬멧+방탄복 세트 (헬멧, 방탄복 후보들) — 같은 계열끼리만 */
    static final String[][][] SETS = {
            {{"helmet_bastion_multicam"}, {"armor_jpc_v2", "armor_jpc_v1", "armor_jpc_v2_swimmer_cut"}},   // 0 멀티캠
            {{"helmet_bastion_black"}, {"armor_thor_black", "armor_hexgrid_black"}},                      // 1 블랙
            {{"helmet_bastion_green"}, {"armor_defender_2", "armor_6b43"}},                               // 2 올리브
            {{"helmet_airframe", "helmet_tbh_iiia"}, {"armor_avs", "armor_jpc_v2_swimmer_cut"}},           // 3 탠
    };
    static final String[] RIGS_ASSAULT = {"rigs_fast_tac", "rigs_thunderbolt_gray", "rigs_sop_mr_desert"};
    static final String[] RIGS_LIGHT = {"rigs_alice_olive", "rigs_cr498_desert"};
    static final String[] PACKS = {"backpack_t20_multicam", "backpack_t20_umbra", "backpack_vkbo_olive", "backpack_6sh118"};
    static final String[] GASMASK = {"mask_m50", "mask_pmk2", "mask_zk", "mask_mp5"};

    /** 한 대원의 ZeroContact 장비 (칸 → id) */
    public static Map<String, String> gear(PmcEntity.Role role, int theme, RandomSource r) {
        Map<String, String> g = new LinkedHashMap<>();
        switch (role) {
            case POLICE, CITIZEN, TRADER -> { return g; }                    // 경찰 제복·사복은 스킨이 맡음
            case POLICE_RIOT -> {                                    // 기동대: 검은 헬멧+방탄복 세트
                g.put("head", "helmet_bastion_black"); g.put("chest", "armor_thor_black");
                return g;
            }
            case SOLDIER, SOLDIER_MG -> {                            // 방역군: 올리브 세트 + 방독면 + 탄띠 조끼
                g.put("head", "helmet_bastion_green"); g.put("chest", pick(new String[]{"armor_defender_2", "armor_6b43"}, r));
                g.put("zc_mask", pick(GASMASK, r));
                g.put("zc_rigs", role == PmcEntity.Role.SOLDIER_MG ? "rigs_cr498_desert" : "rigs_alice_olive");
                if (r.nextFloat() < 0.5F) g.put("zc_backpack", "backpack_vkbo_olive");
                return g;
            }
            default -> {}
        }
        String[][] set = SETS[Math.floorMod(theme, SETS.length)];
        g.put("head", pick(set[0], r));
        g.put("chest", pick(set[1], r));
        // 전투복은 ZeroContact 대신 스킨이 맡음 — ZeroContact 전투복은 팔꿈치·무릎에서 굽지 않아서
        g.put("zc_armband", "armband_black");
        switch (role) {
            case RIFLEMAN -> {
                g.put("zc_front_plate", "plate_steel"); g.put("zc_back_plate", "plate_steel");
                g.put("zc_rigs", pick(RIGS_ASSAULT, r));
                if (r.nextFloat() < 0.5F) g.put("zc_backpack", pick(PACKS, r));
                float m = r.nextFloat();
                if (m < 0.3F) g.put("zc_mask", "mask_cold_fear"); else if (m < 0.45F) g.put("zc_mask", pick(GASMASK, r));
            }
            case SHOTGUNNER -> {                                     // 돌입조: 판 두껍게, 얼굴 보호
                g.put("zc_front_plate", "plate_ballistic_convoy"); g.put("zc_back_plate", "plate_ballistic_convoy");
                g.put("zc_rigs", "rigs_thunderbolt_gray");
                float m = r.nextFloat();
                g.put("zc_mask", m < 0.35F ? "mask_tagilla_ybey" : m < 0.75F ? "mask_cold_fear" : pick(GASMASK, r));
            }
            case SNIPER -> {                                         // 가볍게: 판 없음, 배낭 필수
                g.put("zc_rigs", pick(RIGS_LIGHT, r));
                g.put("zc_backpack", pick(new String[]{"backpack_vkbo_olive", "backpack_6sh118", "backpack_t20_multicam"}, r));
                if (r.nextFloat() < 0.4F) g.put("zc_mask", "mask_cold_fear");
            }
            case PURIFIER -> {                                       // 정화병: 방독면 필수, 연료 배낭
                g.put("zc_front_plate", "plate_steel");
                g.put("zc_rigs", "rigs_cr498_desert");
                g.put("zc_backpack", pick(new String[]{"backpack_t20_umbra", "backpack_t20_multicam"}, r));
                g.put("zc_mask", pick(GASMASK, r));
            }
        }
        return g;
    }

    /** 총 하나 + 무작위 부착물 */
    public static Object[] gun(PmcEntity.Role role, RandomSource r) {
        List<Gun> l = GUNS.get(role);
        if (l == null || l.isEmpty()) return null;
        Gun gn = l.get(r.nextInt(l.size()));
        Map<String, String> att = new HashMap<>();
        for (Map.Entry<String, String[]> e : gn.att().entrySet()) {
            if (r.nextFloat() < 0.15F) continue;                     // 가끔 그 칸은 비움
            String v = pick(e.getValue(), r);
            if (v != null) att.put(e.getKey(), v);
        }
        return new Object[]{gn.id(), gn.mag(), att};
    }

    /** 수류탄 꾸러미: [M67, RGN, 섬광, 연막] */
    public static int[] grenades(PmcEntity.Role role, RandomSource r) {
        return switch (role) {
            case RIFLEMAN -> new int[]{1, 0, r.nextFloat() < 0.5F ? 1 : 0, 1};
            case SHOTGUNNER -> new int[]{0, 1, 2, 0};
            case SNIPER -> new int[]{0, 0, 0, 1};
            case PURIFIER -> new int[]{0, 1, 0, 1};
            case POLICE -> new int[]{0, 0, 0, 0};
            case POLICE_RIOT -> new int[]{0, 0, 1, 1};               // 기동대: 섬광·연막만
            case SOLDIER -> new int[]{r.nextFloat() < 0.5F ? 1 : 0, 0, 0, 1};
            case SOLDIER_MG -> new int[]{0, 0, 0, 1};
            case CITIZEN, TRADER -> new int[]{0, 0, 0, 0};
            case GANG_LEADER, GANG_GUNNER, GANG_RUSHER, GANG_MELEE, GANG_DECOY, CROW, WHEEL_LEADER, WHEEL_GUNNER, WHEEL_TOOL, WHEEL_SNIPER, FANG_LEADER, FANG_BEATER, FANG_TRAPPER, FANG_SHOOTER, VIGIL_PRIEST, VIGIL_GUIDE, VIGIL_KEEPER, VIGIL_FOLLOWER, BOSS_VIDA -> new int[]{0, 0, 0, 0};   // 갱단 · 까마귀 · 보스 비다: 수류탄 없음
        };
    }

    /** 의약품 꾸러미: [AI-2, CAR, 혈액팩, 아목시실린, 이부프로펜, 금성 연고, 바셀린] */
    public static int[] meds(PmcEntity.Role role, RandomSource r) {
        if (role == PmcEntity.Role.CITIZEN || role == PmcEntity.Role.TRADER) return new int[]{0, 0, 0, 0, r.nextInt(2), 0, 0, r.nextInt(2), 0, 0};
        if (role.faction == PmcEntity.Faction.STATE) return new int[]{1, r.nextFloat() < 0.5F ? 1 : 0, 1, 0, 1, 0, 0, 1 + r.nextInt(2), r.nextFloat() < 0.6F ? 1 : 0, r.nextFloat() < 0.3F ? 1 : 0};
        return new int[]{1 + r.nextInt(2), 1, 1 + (role == PmcEntity.Role.RIFLEMAN ? 1 : 0), 1, 1 + r.nextInt(2), r.nextFloat() < 0.6F ? 1 : 0, r.nextFloat() < 0.5F ? 1 : 0,
                2 + r.nextInt(2), 1 + r.nextInt(2), 1};   // 붕대 · 지혈 · 부목 (요구 #304)
    }

    static String pick(String[] a, RandomSource r) { return a[r.nextInt(a.length)]; }
    static String[] cat(String[] a, String[] b) { String[] c = new String[a.length + b.length]; System.arraycopy(a, 0, c, 0, a.length); System.arraycopy(b, 0, c, a.length, b.length); return c; }

    private PmcLoadout() {}
}
