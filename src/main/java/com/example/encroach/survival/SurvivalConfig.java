package com.example.encroach.survival;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/**
 * 요구 #220 지구력 · 수분 · 에너지 (타르코프 참고) — config/encroach-survival.toml.
 *  지구력: 빠른 달리기(달리기 키 두 번) · 헤엄 · 점프 · 근접 공격에 닳고, 쉬면 참. 0 이 되면 다시 일정량 찰 때까지 빠른 달리기 불가 · 점프 낮아짐.
 *  멀티: 서버 값이 기준 (서버가 접속한 플레이어에게 보냄) · 싱글: 이 파일을 고치면 적용.
 *  수분: 시간이 지나면 닳고(달리기 · 더운 곳에서 더), 마실 것으로 참. 0 이면 탈수 피해.
 *  에너지: 바닐라 허기를 0~100 으로 보여 주는 이름 (허기 1칸 = 에너지 5). 시간이 지나도 조금씩 닳게 함.
 */
public final class SurvivalConfig {
    private SurvivalConfig() {}
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    private static ModConfigSpec.DoubleValue d(String n, String c, double v, double lo, double hi) { return B.comment(c).defineInRange(n, v, lo, hi); }

    // ---------------------------------------------------------------- 지구력
    static { B.comment("지구력 (0 ~ 최대)").push("stamina"); }
    public static final ModConfigSpec.BooleanValue STAMINA = B.comment("지구력 켜기").define("enabled", true);
    public static final ModConfigSpec.DoubleValue ST_MAX = d("max", "최대 지구력", 100, 1, 10000);
    // 요구 #234 빠른 달리기: 달리기 키를 빠르게 두 번 이상 누르면 빠른 달리기 — 이때만 지구력이 닳음. 일반 달리기는 바닐라 그대로.
    // (쉬움 → 어려움 추천값은 각 줄 설명 끝 [쉬움 / 하드코어])
    public static final ModConfigSpec.DoubleValue ST_FAST_SPEED = d("fastRunSpeed", "빠른 달리기 속도 보너스 (일반 달리기 대비, 0.10 = +10%) [쉬움 0.15 / 하드코어 0.06]", 0.10, 0, 0.3);
    public static final ModConfigSpec.DoubleValue ST_FAST_DRAIN = d("fastRunDrain", "빠른 달리기 1초에 닳는 양 (100 기준 12 = 약 8초) [쉬움 8 / 하드코어 18]", 12, 1, 50);
    public static final ModConfigSpec.DoubleValue ST_SPRINT = d("runDrain", "일반 달리기 1초에 닳는 양 (0 = 바닐라처럼 안 닳음) [쉬움 0 / 하드코어 2]", 0, 0, 20);
    public static final ModConfigSpec.DoubleValue ST_REGEN_RUN = d("regenRunning", "일반 달리기 중 1초에 차는 양 (0 = 멈추거나 걸어야 참) [쉬움 3 / 하드코어 0]", 0, 0, 20);
    public static final ModConfigSpec.DoubleValue ST_SWIM = d("swimDrain", "헤엄(빠른 수영) 동안 1초에 닳는 양", 6, 0, 50);
    public static final ModConfigSpec.DoubleValue ST_JUMP = d("jumpCost", "점프 한 번에 닳는 양 [쉬움 3 / 하드코어 10]", 6, 0, 30);
    public static final ModConfigSpec.DoubleValue ST_ATTACK = d("attackCost", "근접 공격 한 번에 닳는 양", 4, 0, 30);
    public static final ModConfigSpec.DoubleValue ST_DELAY = d("regenDelaySec", "닳은 뒤 차기 시작할 때까지 (초) [쉬움 1 / 하드코어 2.5]", 1.5, 0, 10);
    public static final ModConfigSpec.DoubleValue ST_REGEN_STAND = d("regenIdle", "가만히 있을 때 1초에 차는 양 [쉬움 20 / 하드코어 10]", 15, 0, 50);
    public static final ModConfigSpec.DoubleValue ST_REGEN_WALK = d("regenWalking", "걷는 동안 1초에 차는 양 [쉬움 12 / 하드코어 5]", 8, 0, 50);
    public static final ModConfigSpec.DoubleValue ST_RESUME = d("resumeAt", "지쳤을 때(0) 다시 빠른 달리기를 할 수 있는 지구력 (일반 달리기는 지쳐도 됨) [쉬움 20 / 하드코어 45]", 30, 0, 100);
    public static final ModConfigSpec.DoubleValue ST_JUMP_MUL = d("exhaustedJump", "지구력이 모자랄 때 점프 높이 배율", 0.6, 0, 1);
    public static final ModConfigSpec.DoubleValue ST_LEG_MUL = d("legInjuryDrain", "다리 골절 · 마비 때 닳는 양 배율 (부위 피격)", 1.5, 1, 10);
    public static final ModConfigSpec.DoubleValue ST_LOW = d("lowThreshold", "에너지 · 수분이 이 값(0~100) 아래면 지구력이 느리게 참", 20, 0, 100);
    public static final ModConfigSpec.DoubleValue ST_LOW_MUL = d("lowRegen", "에너지 · 수분 부족 하나당 차는 속도 배율", 0.5, 0, 1);
    public static final ModConfigSpec.DoubleValue ST_ADRENALINE = d("adrenalineDrain", "아드레날린 효과 중 닳는 양 배율", 0.3, 0, 1);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ST_ITEMS = B.comment("먹거나 마시면 지구력이 차는 아이템 \"id=양\"")
            .defineListAllowEmpty("items", List.of("encroach:energy_drink=60", "encroach:chocolate_bar=20", "encroach:energy_bar=25"), o -> o instanceof String);
    static { B.pop(); }

    // ---------------------------------------------------------------- 파쿠르 (요구 #237 — ParCool! 참고, 지구력과 연동)
    // 모든 동작은 지구력을 '한 번에' 쓰고(매달리기는 매달린 동안 계속), 지쳤거나(지구력 0 → resumeAt 까지) 모자라면 안 됨.
    // 다리 골절 · 마비 = 뛰어넘기 · 벽 차기 · 기어오르기 · 슬라이딩 불가 (진통제 + leg_run.fastRunWithPainkiller 면 됨, 대신 legInjuryDrain 배율),
    // 팔 골절 · 마비 = 매달리기 · 기어오르기 불가. 아드레날린 = adrenalineDrain 배율, 에너지 · 수분 부족 = lowVitalsCost 배율.
    static { B.comment("파쿠르 (뛰어넘기 · 매달리기/기어오르기 · 벽 차기 · 낙법 구르기 · 슬라이딩) — 지구력을 씀").push("parkour"); }
    public static final ModConfigSpec.BooleanValue PK = B.comment("파쿠르 켜기").define("enabled", true);
    public static final ModConfigSpec.BooleanValue PK_VAULT = B.comment("뛰어넘기: 달리면서 1칸 높이 장애물에 부딪히면 짚고 넘어감").define("vault", true);
    public static final ModConfigSpec.DoubleValue PK_VAULT_COST = d("vaultCost", "뛰어넘기 한 번 [쉬움 3 / 하드코어 8]", 5, 0, 50);
    public static final ModConfigSpec.BooleanValue PK_CLIMB = B.comment("매달리기 · 기어오르기: 공중에서 점프 키를 누른 채 2~3칸 벽 끝을 잡음 → 점프 = 기어오름, 웅크리기 = 놓음").define("climb", true);
    public static final ModConfigSpec.DoubleValue PK_GRAB_COST = d("grabCost", "벽 끝을 잡을 때 [쉬움 2 / 하드코어 6]", 4, 0, 50);
    public static final ModConfigSpec.DoubleValue PK_HANG_DRAIN = d("hangDrain", "매달려 있는 동안 1초에 닳는 양 [쉬움 5 / 하드코어 14]", 8, 0, 50);
    public static final ModConfigSpec.DoubleValue PK_HANG_MAX = d("hangMaxSec", "최대로 매달려 있을 수 있는 시간(초) — 지구력이 남아도 놓침", 8, 1, 60);
    public static final ModConfigSpec.DoubleValue PK_CLIMB_COST = d("climbCost", "기어오르기 한 번 [쉬움 5 / 하드코어 14]", 9, 0, 50);
    public static final ModConfigSpec.BooleanValue PK_WALL = B.comment("벽 차기: 공중에서 벽에 붙은 채 점프 키를 새로 누르면 벽을 차고 반대쪽으로 뜀").define("wallJump", true);
    public static final ModConfigSpec.DoubleValue PK_WALL_COST = d("wallJumpCost", "벽 차기 한 번 [쉬움 5 / 하드코어 12]", 8, 0, 50);
    public static final ModConfigSpec.IntValue PK_WALL_MAX = B.comment("땅에 닿기 전까지 벽 차기 횟수").defineInRange("wallJumpMax", 2, 0, 10);
    public static final ModConfigSpec.BooleanValue PK_ROLL = B.comment("낙법 구르기: 떨어지는 중 착지 직전(0.5초 안)에 웅크리기 키 → 앞으로 구르며 낙하 피해 줄임").define("roll", true);
    public static final ModConfigSpec.DoubleValue PK_ROLL_COST = d("rollCost", "구르기 한 번 [쉬움 3 / 하드코어 10]", 6, 0, 50);
    public static final ModConfigSpec.DoubleValue PK_ROLL_REDUCE = d("rollReduceBlocks", "구르면 낙하 높이에서 빼 주는 칸 수 (다리 다쳤으면 절반) [쉬움 5 / 하드코어 2.5]", 4, 0, 20);
    public static final ModConfigSpec.DoubleValue PK_ROLL_MUL = d("rollDamageMul", "구른 뒤 남은 낙하 피해 배율 [쉬움 0.4 / 하드코어 0.8]", 0.6, 0, 1);
    public static final ModConfigSpec.BooleanValue PK_SLIDE = B.comment("슬라이딩: 달리는 중 웅크리기 키 → 몸을 낮춰 미끄러짐(1칸 틈 통과, 끝나고 막혀 있으면 기어가기)").define("slide", true);
    public static final ModConfigSpec.DoubleValue PK_SLIDE_COST = d("slideCost", "슬라이딩 한 번 [쉬움 5 / 하드코어 12]", 8, 0, 50);
    public static final ModConfigSpec.DoubleValue PK_SLIDE_SPEED = d("slideSpeed", "슬라이딩 처음 속도 (블록/틱, 달리기 ≈ 0.28)", 0.55, 0.2, 1.2);
    public static final ModConfigSpec.IntValue PK_SLIDE_TICKS = B.comment("슬라이딩 길이(틱)").defineInRange("slideTicks", 14, 4, 40);
    public static final ModConfigSpec.DoubleValue PK_LOW_COST = d("lowVitalsCost", "에너지 · 수분이 lowThreshold 아래면 파쿠르 지구력 배율 (부족 하나당)", 1.25, 1, 5);
    static { B.pop(); }

    // ---------------------------------------------------------------- 수분
    static { B.comment("수분 (0 ~ 최대)").push("hydration"); }
    public static final ModConfigSpec.BooleanValue HYDRATION = B.comment("수분 켜기").define("enabled", true);
    public static final ModConfigSpec.DoubleValue HY_MAX = d("max", "최대 수분", 100, 1, 10000);
    public static final ModConfigSpec.DoubleValue HY_START = d("startValue", "처음 · 되살아날 때 수분", 100, 0, 10000);
    public static final ModConfigSpec.DoubleValue HY_DRAIN = d("drainPerMinute", "1분(현실)에 닳는 양", 2.0, 0, 1000);
    public static final ModConfigSpec.DoubleValue HY_SPRINT = d("sprintMul", "빠른 달리기 동안 닳는 양 배율 (일반 달리기는 영향 없음)", 2.0, 1, 20);
    public static final ModConfigSpec.DoubleValue HY_HOT = d("hotMul", "더운 곳(사막 · 메사 · 네더 등 기온 1 이상) 배율", 1.5, 1, 20);
    public static final ModConfigSpec.DoubleValue HY_DMG = d("dehydrationDamage", "수분 0 일 때 탈수 피해", 1.0, 0, 100);
    public static final ModConfigSpec.IntValue HY_DMG_EVERY = B.comment("탈수 피해 간격(틱)").defineInRange("dehydrationInterval", 80, 1, 72000);
    public static final ModConfigSpec.DoubleValue HY_WATER_BOTTLE = d("waterBottle", "물병(바닐라 물 포션)", 35, -10000, 10000);
    public static final ModConfigSpec.DoubleValue HY_POTION = d("otherPotion", "그 밖의 포션", 10, -10000, 10000);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> HY_DRINKS = B.comment("먹거나 마시면 수분이 바뀌는 아이템 \"id=양\" (음수 = 목마르게 함, 짠 음식 등)")
            .defineListAllowEmpty("drinks", List.of(
                    "encroach:bottled_water=45", "encroach:soda_can=25", "encroach:energy_drink=20",
                    "minecraft:milk_bucket=25", "minecraft:honey_bottle=12",
                    "minecraft:mushroom_stew=10", "minecraft:beetroot_soup=12", "minecraft:rabbit_stew=10", "minecraft:suspicious_stew=10",
                    "minecraft:melon_slice=5", "minecraft:sweet_berries=2", "minecraft:glow_berries=2", "minecraft:apple=3",
                    "encroach:meat_stew=10", "encroach:bean_soup=12", "encroach:fish_soup=12", "encroach:mixed_stew=8",
                    "encroach:cooked_ramen=8", "encroach:egg_ramen=8", "encroach:cooked_cup_noodle=8", "encroach:kimchi_jjigae=12", "encroach:mala_tang=10",
                    "encroach:canned_peaches=8", "encroach:tomato=4", "encroach:lettuce=3",
                    "encroach:potato_chips=-6", "encroach:hardtack=-4", "encroach:canned_meat=-3", "encroach:mre=-3", "encroach:instant_ramen=-5"),
                    o -> o instanceof String);
    public static final ModConfigSpec.BooleanValue HY_SOURCE = B.comment("빈손으로 물(물 블록)을 우클릭해서 떠 마시기").define("drinkFromWater", true);
    public static final ModConfigSpec.DoubleValue HY_SOURCE_AMOUNT = d("sourceAmount", "물 블록에서 한 번 마실 때", 8, 0, 10000);
    public static final ModConfigSpec.IntValue HY_SOURCE_COOLDOWN = B.comment("물 블록 마시기 간격(틱)").defineInRange("sourceCooldown", 20, 0, 1200);
    public static final ModConfigSpec.DoubleValue HY_SOURCE_SICK = d("sourceSickChance", "물 블록을 마시면 배탈(허기 효과)이 날 확률", 0.3, 0, 1);
    public static final ModConfigSpec.IntValue HY_SOURCE_SICK_SEC = B.comment("배탈 시간(초)").defineInRange("sourceSickSeconds", 15, 0, 3600);
    static { B.pop(); }

    // ---------------------------------------------------------------- 에너지
    static { B.comment("에너지 = 바닐라 허기 (허기 1칸 = 에너지 5, 0~100 으로 표시)").push("energy"); }
    public static final ModConfigSpec.DoubleValue EN_PASSIVE = d("passivePerMinute", "가만히 있어도 1분(현실)에 닳는 에너지 (포만감부터 깎임, 0 = 바닐라처럼 움직일 때만)", 1.5, 0, 100);
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();
}
