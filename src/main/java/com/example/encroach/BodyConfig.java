package com.example.encroach;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/**
 * config/encroach-body.toml — 부위별 피격 (요구 #206, Escape From Tarkov 참고 · 잠식에 맞춤).
 * 부위 7곳: 머리 · 흉부 · 복부 · 왼팔 · 오른팔 · 왼다리 · 오른다리. 플레이어는 부위 체력이 하트를 대신함(하트 줄 = 부위 합계 비율).
 * 머리 · 흉부 0 = 사망, 팔 · 다리 · 복부 0 = 마비(검게) — 마비된 부위에 들어오는 피해는 배율을 곱해 다른 부위로 퍼짐.
 * 인간형 몹(태그 encroach:body_parts + 아래 목록)도 부위를 가짐: 바닐라 체력은 그대로, 머리 · 흉부 0 이면 즉사 · 다리 0 이면 절뚝임 · 팔 0 이면 공격 약해짐 · 출혈.
 */
public final class BodyConfig {
    private BodyConfig() {}
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    private static ModConfigSpec.DoubleValue d(String k, String c, double v, double lo, double hi) { return B.comment(c).defineInRange(k, v, lo, hi); }
    private static ModConfigSpec.IntValue i(String k, String c, int v, int lo, int hi) { return B.comment(c).defineInRange(k, v, lo, hi); }

    public static final ModConfigSpec.BooleanValue ENABLED = B.comment("부위별 피격 사용 (끄면 바닐라 체력)").define("enabled", true);
    public static final ModConfigSpec.BooleanValue MOBS = B.comment("인간형 몹도 부위 판정").define("humanoidMobs", true);

    static { B.comment("플레이어 부위 최대 체력 (부위 단위)").push("player_hp"); }
    public static final ModConfigSpec.DoubleValue HP_HEAD = d("head", "머리", 35, 1, 1000);
    public static final ModConfigSpec.DoubleValue HP_THORAX = d("thorax", "흉부", 85, 1, 1000);
    public static final ModConfigSpec.DoubleValue HP_STOMACH = d("stomach", "복부", 70, 1, 1000);
    public static final ModConfigSpec.DoubleValue HP_ARM = d("arm", "팔 (한쪽)", 60, 1, 1000);
    public static final ModConfigSpec.DoubleValue HP_LEG = d("leg", "다리 (한쪽)", 65, 1, 1000);
    public static final ModConfigSpec.DoubleValue DAMAGE_SCALE = d("damageScale", "바닐라 피해 1 = 부위 피해 몇 (방어구 · 저항으로 줄어든 뒤 값에 곱함)", 8, 0.1, 100);
    public static final ModConfigSpec.DoubleValue REGEN_MUL = d("naturalRegenMul", "자연 회복(배부름) 효율 — 0 이면 의료품으로만 회복", 1.0, 0, 10);
    public static final ModConfigSpec.BooleanValue REGEN_BLACKED = B.comment("자연 회복이 마비된 부위도 살리는지 (타르코프처럼 수술 키트가 필요하면 false)").define("regenBlacked", false);
    static { B.pop(); }

    static { B.comment("인간형 몹 부위 체력 = 바닐라 최대 체력 × 배율 (바닐라 체력은 그대로 깎임)").push("mob_hp"); }
    public static final ModConfigSpec.DoubleValue MOB_HEAD = d("head", "머리", 0.35, 0.01, 10);
    public static final ModConfigSpec.DoubleValue MOB_THORAX = d("thorax", "흉부", 0.7, 0.01, 10);
    public static final ModConfigSpec.DoubleValue MOB_STOMACH = d("stomach", "복부", 0.55, 0.01, 10);
    public static final ModConfigSpec.DoubleValue MOB_ARM = d("arm", "팔", 0.4, 0.01, 10);
    public static final ModConfigSpec.DoubleValue MOB_LEG = d("leg", "다리", 0.45, 0.01, 10);
    public static final ModConfigSpec.DoubleValue MOB_LEG_SLOW = d("legBlackedSlow", "다리 하나 마비 시 이동 속도 감소 (둘이면 두 배, 최대 0.85)", 0.35, 0, 0.95);
    public static final ModConfigSpec.DoubleValue MOB_ARM_WEAK = d("armBlackedWeak", "팔 하나 마비 시 공격력 감소", 0.3, 0, 0.95);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> MOB_LIST = B.comment("부위 판정할 몹 (태그 encroach:body_parts 에 더해짐)")
            .defineListAllowEmpty("extraMobs", List.of("encroach:infected_human", "encroach:headless", "encroach:splitface",
                    "encroach:acr_rifleman", "encroach:acr_shotgunner", "encroach:acr_sniper", "encroach:acr_purifier", "encroach:state_police",
                    "minecraft:zombie", "minecraft:husk", "minecraft:drowned", "minecraft:zombie_villager", "minecraft:skeleton", "minecraft:stray",
                    "minecraft:pillager", "minecraft:vindicator", "minecraft:evoker", "minecraft:witch", "minecraft:villager", "minecraft:wandering_trader"),
                    o -> o instanceof String);
    static { B.pop(); }

    static { B.comment("피해 퍼짐 — 마비된 부위에 들어온 피해 × 배율을 남은 부위에 고르게").push("spread"); }
    public static final ModConfigSpec.DoubleValue SPREAD_LIMB = d("limb", "팔 · 다리", 0.7, 0, 5);
    public static final ModConfigSpec.DoubleValue SPREAD_STOMACH = d("stomach", "복부", 1.5, 0, 5);
    public static final ModConfigSpec.DoubleValue W_HEAD = d("envHead", "위치 없는 피해(폭발 · 불 · 독 · 굶주림 등)를 나눌 때 머리 몫", 0.05, 0, 1);
    public static final ModConfigSpec.DoubleValue W_THORAX = d("envThorax", "흉부 몫", 0.25, 0, 1);
    public static final ModConfigSpec.DoubleValue W_STOMACH = d("envStomach", "복부 몫", 0.2, 0, 1);
    public static final ModConfigSpec.DoubleValue W_ARM = d("envArm", "팔 하나 몫", 0.1, 0, 1);
    public static final ModConfigSpec.DoubleValue W_LEG = d("envLeg", "다리 하나 몫", 0.15, 0, 1);
    static { B.pop(); }

    static { B.comment("맞은 위치 → 부위 (몸 높이 비율 0 = 발, 1 = 머리 끝)").push("zones"); }
    public static final ModConfigSpec.DoubleValue Z_HEAD = d("headFrom", "이 높이 위 = 머리", 0.82, 0.5, 1);
    public static final ModConfigSpec.DoubleValue Z_STOMACH = d("stomachFrom", "이 높이 위 = 복부 (그 위 머리 아래 = 흉부)", 0.45, 0.1, 0.9);
    public static final ModConfigSpec.DoubleValue Z_THORAX = d("thoraxFrom", "이 높이 위 = 흉부", 0.58, 0.2, 0.95);
    public static final ModConfigSpec.DoubleValue Z_ARM = d("armSide", "몸통 높이에서 옆으로 이 비율(반폭 기준) 넘으면 팔", 0.55, 0.1, 1);
    public static final ModConfigSpec.DoubleValue MELEE_JITTER = d("meleeJitter", "근접 공격 맞는 높이 흔들림 (몸 높이 비율)", 0.12, 0, 0.5);
    public static final ModConfigSpec.DoubleValue TACZ_HEADSHOT_MUL = d("taczHeadshotMul", "부위 판정 대상에게 TaCZ 헤드샷 배율 (머리 체력이 낮으므로 1 권장)", 1.0, 0.1, 10);
    static { B.pop(); }

    static { B.comment("출혈 · 골절 · 통증 · 뇌진탕 (확률 = 기본 확률 × 부위 피해/20, 최대 1)").push("status"); }
    public static final ModConfigSpec.DoubleValue LB_BULLET = d("lightBleedBullet", "총알 · 화살 — 가벼운 출혈", 0.45, 0, 1);
    public static final ModConfigSpec.DoubleValue HB_BULLET = d("heavyBleedBullet", "총알 · 화살 — 심한 출혈", 0.2, 0, 1);
    public static final ModConfigSpec.DoubleValue LB_MELEE = d("lightBleedMelee", "물기 · 할퀴기 · 근접 — 가벼운 출혈", 0.35, 0, 1);
    public static final ModConfigSpec.DoubleValue HB_MELEE = d("heavyBleedMelee", "근접 — 심한 출혈", 0.08, 0, 1);
    public static final ModConfigSpec.DoubleValue LB_BLAST = d("lightBleedBlast", "폭발 — 가벼운 출혈", 0.4, 0, 1);
    public static final ModConfigSpec.DoubleValue HB_BLAST = d("heavyBleedBlast", "폭발 — 심한 출혈", 0.15, 0, 1);
    public static final ModConfigSpec.DoubleValue FR_BULLET = d("fractureBullet", "총알 — 팔 · 다리 골절", 0.12, 0, 1);
    public static final ModConfigSpec.DoubleValue FR_MELEE = d("fractureMelee", "근접 — 골절", 0.04, 0, 1);
    public static final ModConfigSpec.DoubleValue FR_BLAST = d("fractureBlast", "폭발 — 골절", 0.2, 0, 1);
    public static final ModConfigSpec.DoubleValue FR_FALL = d("fractureFall", "낙하 — 다리 골절 (부위 피해가 fallFractureMin 넘을 때)", 0.6, 0, 1);
    public static final ModConfigSpec.DoubleValue FALL_FR_MIN = d("fallFractureMin", "낙하 골절이 생기는 다리 하나 피해 (부위 단위)", 18, 0, 1000);
    public static final ModConfigSpec.DoubleValue LB_DRAIN = d("lightBleedPerSec", "가벼운 출혈 — 초당 부위 체력", 0.6, 0, 50);
    public static final ModConfigSpec.DoubleValue HB_DRAIN = d("heavyBleedPerSec", "심한 출혈 — 초당 부위 체력", 2.2, 0, 50);
    public static final ModConfigSpec.DoubleValue MOB_BLEED_MUL = d("mobBleedMul", "몹 출혈 피해 배율 (바닐라 체력 단위로 바꾼 뒤)", 1.0, 0, 10);
    public static final ModConfigSpec.DoubleValue PAIN_BELOW = d("painBelow", "부위 체력이 이 비율 아래면 통증", 0.5, 0, 1);
    public static final ModConfigSpec.IntValue CONTUSION_TICKS = i("contusionTicks", "머리 피격 뇌진탕 (화면 흔들림 · 귀 울림) 틱, 부위 피해 10 이상일 때", 60, 0, 1200);
    static { B.pop(); }

    static { B.comment("플레이어 상태 효과").push("effects"); }
    public static final ModConfigSpec.DoubleValue LEG_FRACTURE_SLOW = d("legFractureSlow", "다리 골절 하나당 이동 속도 감소", 0.12, 0, 0.9);
    public static final ModConfigSpec.DoubleValue LEG_BLACKED_SLOW = d("legBlackedSlow", "다리 마비 하나당 이동 속도 감소", 0.25, 0, 0.9);
    public static final ModConfigSpec.DoubleValue LEG_JUMP = d("legJumpLoss", "다리 골절 · 마비 하나당 점프 감소", 0.2, 0, 0.9);
    public static final ModConfigSpec.DoubleValue ARM_ATTACK_SPEED = d("armAttackSpeedLoss", "팔 골절 · 마비 하나당 공격 속도 감소", 0.15, 0, 0.9);
    public static final ModConfigSpec.DoubleValue ARM_MINING = d("armMiningLoss", "팔 골절 · 마비 하나당 블록 캐기 속도 감소", 0.2, 0, 0.9);
    public static final ModConfigSpec.DoubleValue STOMACH_EXHAUST = d("stomachBlackedExhaustion", "복부 마비 시 초당 추가 허기 소모", 0.25, 0, 10);
    public static final ModConfigSpec.BooleanValue NO_SPRINT_FRACTURE = B.comment("다리 골절이면 달리기 못 함 (진통제 · 무통 효과 중엔 가능) — 아래 legRun 이 켜져 있으면 쓰지 않음").define("noSprintOnLegFracture", true);
    static { B.pop(); }

    // 요구 #234 골절된 다리로 달리기: 달릴 수는 있지만 그 다리 체력이 닳아 결국 마비(블랙아웃). 걸을 땐 안 닳음, 다른 부위로 넘어가지 않음.
    // (쉬움 → 어려움 추천값은 각 줄 끝 [쉬움 / 하드코어]) — 멀티는 서버 값
    static { B.comment("골절된 다리로 달리기 (멀티는 서버 값)").push("leg_run"); }
    public static final ModConfigSpec.BooleanValue LEG_RUN = B.comment("켜면 골절된 다리로도 일반 달리기 가능 — 대신 그 다리 체력이 닳음 (끄면 예전처럼 달리기 못 함)").define("enabled", true);
    public static final ModConfigSpec.DoubleValue LEG_RUN_DRAIN = d("drainPerSec", "달리는 동안 골절된 다리 체력이 1초에 닳는 양 (다리 최대 65 기준) [쉬움 0.5 / 하드코어 1.2]", 0.8, 0, 10);
    public static final ModConfigSpec.DoubleValue LEG_RUN_LOW = d("holdLine", "유지선: 다리 체력이 이 비율 아래면 닳는 속도가 줄어듦 [쉬움 0.4 / 하드코어 0.2]", 0.3, 0, 1);
    public static final ModConfigSpec.DoubleValue LEG_RUN_LOW_MUL = d("holdLineMul", "유지선 아래에서 닳는 속도 배율 [쉬움 0.35 / 하드코어 0.7]", 0.5, 0, 1);
    public static final ModConfigSpec.DoubleValue LEG_RUN_PK_MUL = d("painkillerMul", "진통제(무통) 중 닳는 속도 배율 — 아프진 않지만 다리는 계속 상함 [쉬움 0.3 / 하드코어 0.8]", 0.5, 0, 1);
    public static final ModConfigSpec.DoubleValue LEG_RUN_FAST_MUL = d("fastRunMul", "빠른 달리기 중 닳는 속도 배율 (진통제 중에만 가능)", 2.0, 1, 5);
    public static final ModConfigSpec.BooleanValue FAST_RUN_PAINKILLER = B.comment("골절이어도 진통제(무통) 중이면 빠른 달리기 허용 (끄면 골절이면 빠른 달리기 못 함)").define("fastRunWithPainkiller", true);
    public static final ModConfigSpec.IntValue LEG_RUN_GROAN = B.comment("앓는 소리 간격(틱, 0 = 끔) — 소리만, 감염체는 듣지 않음").defineInRange("groanEvery", 50, 0, 400);
    static { B.pop(); }

    static { B.comment("치료 아이템 연결 — 새 의료품을 만들지 않고, NPC 가 맞았을 때 쓰는 아이템(LesRaisins Tactical 의약품 등)을 플레이어 · NPC 가 같이 씀",
            "한 줄 = \"아이템 = 효과, 효과 …\". 아이템: 보통 아이템 id(예 minecraft:golden_apple), lrtactical 의약품은 lrtactical:<의약품 id>(예 lrtactical:carfak)",
            "효과: LIGHT_BLEED[:개수] 가벼운 출혈 멈춤 · HEAVY_BLEED[:개수] 심한 출혈 멈춤 · FRACTURE[:개수] 골절 고정 · HP:양 부위 체력 회복(부위 단위)",
            "      BLACKED[:개수] 마비 부위 살림(수술) · PAIN:초 무통(통증 · 떨림 없음, 골절이어도 달림) · LIMBS 팔 · 다리만",
            "아이템 자체 효과(바닐라 체력 회복 등)는 그대로 일어나고 — 바닐라 체력 회복은 부위에 고르게 나뉨 — 여기 효과가 더해짐.",
            "치료 부위: [H] 창에서 고른 곳이 맞으면 그곳, 아니면 급한 곳(심한 출혈 → 가벼운 출혈 → 체력 낮은 곳)").push("medical");}
    public static final ModConfigSpec.ConfigValue<List<? extends String>> MED_MAP = B.defineListAllowEmpty("items", List.of(
            "lrtactical:carfak = LIGHT_BLEED",
            "lrtactical:ibuprofen = PAIN:280",
            "lrtactical:goldenstar = PAIN:350",
            "lrtactical:vaseline = PAIN:350",
            "encroach_gun:aseptic_bandage = LIGHT_BLEED",
            "encroach_gun:army_bandage = LIGHT_BLEED",
            "encroach_gun:tourniquet = HEAVY_BLEED, LIMBS",
            "encroach_gun:hemostatic = HEAVY_BLEED",
            "encroach_gun:splint = FRACTURE, LIMBS",
            "encroach_gun:alu_splint = FRACTURE, LIMBS"), o -> o instanceof String);
    public static final ModConfigSpec.DoubleValue SURGERY_MAX_LOSS = d("blackedMaxLoss", "BLACKED 로 살린 부위 최대 체력 감소 비율 (자연히 회복)", 0.4, 0, 0.95);
    public static final ModConfigSpec.DoubleValue SURGERY_RECOVER = d("blackedRecoverPerMin", "줄어든 최대 체력 분당 회복 (부위 단위)", 3, 0, 1000);
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();

    // ---------------------------------------------------------------- 클라 (encroach-body-client.toml)
    private static final ModConfigSpec.Builder C = new ModConfigSpec.Builder();
    public static final ModConfigSpec.BooleanValue HUD = C.comment("화면 구석 미니 인체 HUD").define("hud", true);
    public static final ModConfigSpec.IntValue HUD_X = C.comment("HUD 가로 위치 (왼쪽에서, 음수면 오른쪽에서)").defineInRange("hudX", 6, -4000, 4000);
    public static final ModConfigSpec.IntValue HUD_Y = C.comment("HUD 세로 위치 (위에서, 음수면 아래에서)").defineInRange("hudY", 6, -4000, 4000);
    public static final ModConfigSpec.DoubleValue HUD_SCALE = C.comment("미니 HUD 크기 (인체 한 칸 = 픽셀, 32 × 64 칸)").defineInRange("miniHudScale", 0.75, 0.25, 4);
    public static final ModConfigSpec.DoubleValue HUD_ALPHA = C.comment("미니 HUD 캐릭터 불투명도 (배경 없음, 0 = 안 보임 · 1 = 불투명)").defineInRange("hudAlpha", 0.6, 0.05, 1);
    public static final ModConfigSpec.BooleanValue STATUS_HUD = C.comment("왼쪽 아래 상태 HUD (타르코프 참고): 자세 인형 · 체력 · 수분 · 에너지 · 정신력(변화량/분) · 소음 · 지구력").define("statusHud", true);
    public static final ModConfigSpec.IntValue STATUS_X = C.comment("상태 HUD 가로 위치 (왼쪽에서)").defineInRange("statusX", 4, 0, 4000);
    public static final ModConfigSpec.IntValue STATUS_Y = C.comment("상태 HUD 세로 위치 (아래에서)").defineInRange("statusY", 4, 0, 4000);
    public static final ModConfigSpec.DoubleValue STATUS_SCALE = C.comment("상태 HUD 크기 배율").defineInRange("statusHudScale", 0.7, 0.25, 4);
    public static final ModConfigSpec.BooleanValue OVERLAY = C.comment("출혈 · 통증 화면 가장자리 효과").define("overlay", true);
    public static final ModConfigSpec.DoubleValue SWAY = C.comment("팔 부상 · 통증 손 떨림 세기 (0 = 끔)").defineInRange("sway", 1.0, 0, 5);
    public static final ModConfigSpec.IntValue FAST_RUN_TAP_MS = C.comment("빠른 달리기: 달리기 키를 두 번 누르는 간격으로 인정하는 시간 (밀리초)").defineInRange("fastRunTapMs", 300, 150, 600);
    public static final ModConfigSpec.DoubleValue FAST_RUN_SHAKE = C.comment("빠른 달리기 걸음 진동(시점 흔들림) 세기 (0 = 끔)").defineInRange("fastRunShake", 1.0, 0, 3);
    public static final ModConfigSpec.DoubleValue PAIN_STEP = C.comment("골절된 다리로 달릴 때 걸음마다 통증(붉은 가장자리 · 시점 덜컹) 세기 (0 = 끔)").defineInRange("painStep", 1.0, 0, 3);
    public static final ModConfigSpec.DoubleValue PARKOUR_CAMERA = C.comment("파쿠르 시점 연출(기울기 · 덜컹) 세기 (0 = 끔)").defineInRange("parkourCamera", 1.0, 0, 3);
    public static final ModConfigSpec.BooleanValue PARKOUR_ROLL_SPIN = C.comment("낙법 구르기 때 1인칭 시점이 한 바퀴 돎 (끄면 살짝 숙이기만)").define("parkourRollSpin", true);
    public static final ModConfigSpec CLIENT_SPEC = C.build();
}
