package com.example.encroach;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/**
 * 정신력 (요구 #179) — config/encroach-sanity.toml (서버 · 게임 규칙) + config/encroach-sanity-client.toml (화면 · 소리 연출).
 * 정신력 0~100. 감염체 · 어둠 · 피해 · 죽음을 보면 떨어지고, 담배 · 잠 · 불 곁 · 안전한 곳 · 사람 곁 · 음식으로 오름.
 * 단계: 불안(≤70) · 공황(≤50) · 착란(≤30) · 붕괴(≤10). 시간 단위가 '초당'인 값은 1초마다 더하거나 뺌.
 */
public final class SanityConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    private static ModConfigSpec.IntValue i(String k, String c, int v, int lo, int hi) { return B.comment(c).defineInRange(k, v, lo, hi); }
    private static ModConfigSpec.DoubleValue d(String k, String c, double v, double lo, double hi) { return B.comment(c).defineInRange(k, v, lo, hi); }
    private static ModConfigSpec.BooleanValue b(String k, String c, boolean v) { return B.comment(c).define(k, v); }

    public static final ModConfigSpec.BooleanValue ENABLED;
    public static final ModConfigSpec.DoubleValue START, RESPAWN;
    // 떨어지는 것
    public static final ModConfigSpec.IntValue INFECTED_RADIUS, INFECTED_MAX;
    public static final ModConfigSpec.DoubleValue INFECTED_PER, BOSS_PER, BOSS_HEALTH, DARK_PER, HUNGRY_PER, ALP_PER, THUNDER_PER, HURT_PER_HP, HURT_MAX;
    public static final ModConfigSpec.BooleanValue INFECTED_SIGHT;
    public static final ModConfigSpec.IntValue DARK_LIGHT, HUNGRY_FOOD, WITNESS_RADIUS;
    public static final ModConfigSpec.DoubleValue WITNESS_HUMAN, WITNESS_PET;
    // 오르는 것
    public static final ModConfigSpec.DoubleValue SMOKE_LIT, SMOKE_PUFF, SMOKE_FINISH, SLEEP, EAT_PER_FOOD;
    public static final ModConfigSpec.DoubleValue SAFE_PER, SAFE_CAP, FIRE_PER, FIRE_CAP, COMPANY_PER, COMPANY_CAP;
    public static final ModConfigSpec.IntValue SAFE_LIGHT, SAFE_FOOD, FIRE_RADIUS, COMPANY_RADIUS;
    // 단계 · 불이익
    public static final ModConfigSpec.IntValue T_UNEASY, T_PANIC, T_DELIRIUM, T_BREAKDOWN;
    public static final ModConfigSpec.DoubleValue BREAK_PANIC, BREAK_DELIRIUM, BREAK_BREAKDOWN, ATTACK_DELIRIUM, ATTACK_BREAKDOWN;
    // 환각
    public static final ModConfigSpec.BooleanValue HAL_ENABLED;
    public static final ModConfigSpec.IntValue HAL_DELIRIUM_MIN, HAL_DELIRIUM_MAX, HAL_BREAKDOWN_MIN, HAL_BREAKDOWN_MAX;
    public static final ModConfigSpec.DoubleValue HAL_LUNGE_CHANCE, HAL_LUNGE_DAMAGE;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> HAL_ENTITIES;
    // 모드 연결 (요구 #180)
    public static final ModConfigSpec.DoubleValue ADRENALINE_FEAR, PAINLESS_HURT, DRUG_HAL_PER, WITHDRAWAL_PER, MYCELIUM_PER, REDMOON_MULT, REDMOON_PER, SCREAM;
    public static final ModConfigSpec.IntValue DRUG_HAL_MIN, DRUG_HAL_MAX;

    static {
        B.comment("정신력 기본").push("general");
        ENABLED = b("enabled", "정신력 사용 (끄면 늘 100, 효과 없음)", true);
        START = d("start", "처음 들어왔을 때 정신력", 100, 0, 100);
        RESPAWN = d("respawn", "죽고 다시 살아났을 때 정신력", 60, 0, 100);
        B.pop();

        B.comment("떨어지는 것 (초당 값은 1초마다)").push("drain");
        INFECTED_RADIUS = i("infectedRadius", "감염체를 느끼는 거리 (블록)", 16, 1, 64);
        INFECTED_SIGHT = b("infectedNeedSight", "보이는(가리지 않은) 감염체만 셈", true);
        INFECTED_PER = d("infectedPer", "감염체 한 마리당 초당 감소", 0.12, 0, 10);
        INFECTED_MAX = i("infectedMax", "셈하는 감염체 최대 수", 6, 1, 100);
        BOSS_PER = d("bossPer", "보스급(최대 체력이 bossHealth 이상) 한 마리당 초당 감소", 0.6, 0, 10);
        BOSS_HEALTH = d("bossHealth", "보스급으로 치는 최대 체력", 150, 1, 100000);
        DARK_LIGHT = i("darkLight", "이 밝기 이하면 어둠 (0~15, 횃불 · 랜턴을 들었거나 야간 투시면 아님)", 3, 0, 15);
        DARK_PER = d("darkPer", "어둠 속 초당 감소", 0.08, 0, 10);
        HUNGRY_FOOD = i("hungryFood", "허기가 이 값 이하면 굶주림 (20 = 가득)", 6, 0, 20);
        HUNGRY_PER = d("hungryPer", "굶주릴 때 초당 감소", 0.03, 0, 10);
        ALP_PER = d("alpNightmarePer", "알프 기생 3단계(악몽) 이상일 때 초당 감소", 0.15, 0, 10);
        THUNDER_PER = d("thunderPer", "뇌우가 칠 때 하늘 아래 초당 감소", 0.03, 0, 10);
        HURT_PER_HP = d("hurtPerHp", "받은 피해 1(반 칸)당 감소", 0.6, 0, 20);
        HURT_MAX = d("hurtMaxPerHit", "한 번 맞을 때 최대 감소", 8, 0, 100);
        WITNESS_RADIUS = i("witnessRadius", "죽음을 보는 거리 (블록)", 12, 1, 64);
        WITNESS_HUMAN = d("witnessHuman", "사람(플레이어 · NPC · 주민)이 죽는 걸 봄", 6, 0, 100);
        WITNESS_PET = d("witnessPet", "내 반려동물이 죽음", 10, 0, 100);
        B.pop();

        B.comment("오르는 것").push("recover");
        SMOKE_LIT = d("smokeLit", "담배에 불을 붙여 첫 모금", 4, 0, 100);
        SMOKE_PUFF = d("smokePuff", "담배 한 모금마다", 3, 0, 100);
        SMOKE_FINISH = d("smokeFinish", "담배 한 개비를 끝까지 피움 (중간에 버리면 없음)", 6, 0, 100);
        SLEEP = d("sleep", "침대에서 밤을 넘기고 일어남", 35, 0, 100);
        EAT_PER_FOOD = d("eatPerFood", "음식을 먹을 때 허기 회복 1당", 0.4, 0, 10);
        SAFE_PER = d("safePer", "안전할 때(근처 감염체 없음 · 밝음 · 배부름) 초당 회복", 0.05, 0, 10);
        SAFE_CAP = d("safeCap", "안전함만으로 오를 수 있는 최대", 70, 0, 100);
        SAFE_LIGHT = i("safeLight", "안전으로 치는 밝기", 8, 0, 15);
        SAFE_FOOD = i("safeFood", "안전으로 치는 허기", 14, 0, 20);
        FIRE_RADIUS = i("fireRadius", "불 곁: 켜진 모닥불 · 캠핑 버너와의 거리", 4, 1, 16);
        FIRE_PER = d("firePer", "불 곁 초당 회복 (감염체가 보이면 없음)", 0.15, 0, 10);
        FIRE_CAP = d("fireCap", "불 곁으로 오를 수 있는 최대", 90, 0, 100);
        COMPANY_RADIUS = i("companyRadius", "사람 곁: 다른 플레이어 · 내 반려동물과의 거리", 6, 1, 32);
        COMPANY_PER = d("companyPer", "사람 곁 초당 회복", 0.05, 0, 10);
        COMPANY_CAP = d("companyCap", "사람 곁으로 오를 수 있는 최대", 85, 0, 100);
        B.pop();

        B.comment("단계 (이 값 이하) · 불이익").push("tiers");
        T_UNEASY = i("uneasy", "불안: 가장자리가 어두워지고 가끔 심장 소리", 70, 0, 100);
        T_PANIC = i("panic", "공황: + 손떨림(조준 흔들림) · 속삭임 · 헛소리, 채굴 느려짐", 50, 0, 100);
        T_DELIRIUM = i("delirium", "착란: + 화면 일렁임 · 환각 감염체가 보임, 공격 느려짐", 30, 0, 100);
        T_BREAKDOWN = i("breakdown", "붕괴: + 붉은 시야 · 달려드는 환각(실제 피해) · 귀울림", 10, 0, 100);
        BREAK_PANIC = d("breakSlowPanic", "공황 채굴 속도 감소 비율", 0.10, 0, 1);
        BREAK_DELIRIUM = d("breakSlowDelirium", "착란 채굴 속도 감소 비율", 0.25, 0, 1);
        BREAK_BREAKDOWN = d("breakSlowBreakdown", "붕괴 채굴 속도 감소 비율", 0.40, 0, 1);
        ATTACK_DELIRIUM = d("attackSlowDelirium", "착란 공격 속도 감소 비율", 0.10, 0, 1);
        ATTACK_BREAKDOWN = d("attackSlowBreakdown", "붕괴 공격 속도 감소 비율", 0.20, 0, 1);
        B.pop();

        B.comment("환각 (착란 이하)").push("hallucination");
        HAL_ENABLED = b("enabled", "환각 감염체 사용", true);
        HAL_DELIRIUM_MIN = i("deliriumMinSec", "착란: 환각 간격 최소 (초)", 40, 1, 3600);
        HAL_DELIRIUM_MAX = i("deliriumMaxSec", "착란: 환각 간격 최대 (초)", 120, 1, 3600);
        HAL_BREAKDOWN_MIN = i("breakdownMinSec", "붕괴: 환각 간격 최소 (초)", 15, 1, 3600);
        HAL_BREAKDOWN_MAX = i("breakdownMaxSec", "붕괴: 환각 간격 최대 (초)", 45, 1, 3600);
        HAL_LUNGE_CHANCE = d("lungeChance", "붕괴: 환각이 달려들 확률", 0.35, 0, 1);
        HAL_LUNGE_DAMAGE = d("lungeDamage", "달려든 환각에 닿을 때 실제 피해 (방어구 무시, 0 = 없음)", 2.0, 0, 100);
        HAL_ENTITIES = B.comment("환각으로 보이는 몹 (내 화면에만 보임)").defineList("entities",
                List.of("encroach:infected_human", "encroach:splitface", "encroach:headless", "encroach:screamer", "encroach:infected_crawler"),
                o -> o instanceof String);
        B.pop();

        B.comment("모드 연결: 약물 · 균사 · 붉은 달 · 비명꾼").push("links");
        ADRENALINE_FEAR = d("adrenalineFear", "아드레날린 과다(약물) 중 감염체로 떨어지는 양 배율", 0.5, 0, 2);
        PAINLESS_HURT = d("painlessHurt", "통증 차단(약물) 중 맞아서 떨어지는 양 배율", 0.5, 0, 2);
        DRUG_HAL_PER = d("drugHallucinationPer", "환각(약물 · 과다 복용) 중 초당 감소", 0.05, 0, 10);
        DRUG_HAL_MIN = i("drugHallucinationMinSec", "환각(약물) 중엔 정신력이 높아도 환각 감염체가 보임: 간격 최소 (초)", 30, 1, 3600);
        DRUG_HAL_MAX = i("drugHallucinationMaxSec", "환각(약물): 간격 최대 (초)", 70, 1, 3600);
        WITHDRAWAL_PER = d("withdrawalPer", "금단(약물 후유증) 중 초당 감소", 0.05, 0, 10);
        MYCELIUM_PER = d("myceliumPer", "균사 침투 단계 1당 초당 감소", 0.03, 0, 10);
        REDMOON_MULT = d("redMoonMult", "붉은 달: 감염체 · 어둠으로 떨어지는 양 배율", 1.5, 0, 10);
        REDMOON_PER = d("redMoonPer", "붉은 달: 하늘 아래 있으면 초당 감소", 0.05, 0, 10);
        SCREAM = d("screamerScream", "비명꾼 광역 비명을 들음 (16블록)", 8, 0, 100);
        B.pop();
    }
    public static final ModConfigSpec SPEC = B.build();

    // ---------------------------------------------------------------- 클라이언트 (사람마다)
    private static final ModConfigSpec.Builder C = new ModConfigSpec.Builder();
    public static final ModConfigSpec.BooleanValue HUD, HUD_ALWAYS, CAMERA, AIM_SWAY, SOUNDS, HAL_VISUAL, VITALS_HUD;
    public static final ModConfigSpec.IntValue HUD_X, HUD_Y;
    public static final ModConfigSpec.DoubleValue VIGNETTE, SWAY;
    static {
        C.comment("정신력 화면 · 소리 연출 (내 화면에만)").push("sanity");
        HUD = C.comment("정신력 막대 표시 (허기 줄 위)").define("hud", true);
        HUD_ALWAYS = C.comment("정신력이 가득일 때도 막대 표시").define("hudAlways", true);
        VITALS_HUD = C.comment("모드 생존 HUD (요구 #196): 바닐라 하트 · 허기 아이콘 대신 단말기풍 체력 · 허기 막대, 정신력은 심박 모니터. 끄면 바닐라 + 정신력 아이콘").define("vitalsHud", true);
        HUD_X = C.comment("막대 가로 옮김 (px)").defineInRange("hudOffsetX", 0, -1000, 1000);
        HUD_Y = C.comment("막대 세로 옮김 (px, + 아래)").defineInRange("hudOffsetY", 0, -1000, 1000);
        VIGNETTE = C.comment("가장자리 어두움 · 붉은 시야 세기 (0 끔)").defineInRange("vignette", 1.0, 0, 2);
        CAMERA = C.comment("화면 기울어짐 · 일렁임 · 시야각 숨쉬기 (멀미 완화를 켜면 자동으로 꺼짐)").define("camera", true);
        AIM_SWAY = C.comment("손떨림: 공황 이하에서 조준이 조금씩 흔들림 (실제 시선이 움직임)").define("aimSway", true);
        SWAY = C.comment("손떨림 세기").defineInRange("aimSwayScale", 1.0, 0, 3);
        SOUNDS = C.comment("심장 소리 · 속삭임 · 헛소리 · 귀울림").define("sounds", true);
        HAL_VISUAL = C.comment("환각 감염체 보이기 (끄면 달려드는 환각은 소리 · 번쩍임만)").define("hallucinationVisual", true);
        C.pop();
    }
    public static final ModConfigSpec CLIENT_SPEC = C.build();

    private SanityConfig() {}
}
