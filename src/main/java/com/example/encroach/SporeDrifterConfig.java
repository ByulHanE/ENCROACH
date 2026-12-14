package com.example.encroach;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * config/encroach-spore-drifter.toml — 마나낭갈(spore_drifter): 감염된 살로 부풀린 거대한 가스 주머니 · 공중 확산자.
 * 시간은 틱(20틱 = 1초)이라고 적힌 것 말고는 초. 판정 자리는 모델 애니메이션에서 잰 값(마나낭갈_검수결과.md).
 */
public final class SporeDrifterConfig {
    private SporeDrifterConfig() {}
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    private static ModConfigSpec.DoubleValue d(String k, String c, double v, double lo, double hi) { return B.comment(c).defineInRange(k, v, lo, hi); }
    private static ModConfigSpec.IntValue i(String k, String c, int v, int lo, int hi) { return B.comment(c).defineInRange(k, v, lo, hi); }

    static { B.comment("기본 능력치 · 비행").push("stats"); }
    public static final ModConfigSpec.DoubleValue HEALTH = d("health", "체력", 40, 1, 1000);
    public static final ModConfigSpec.DoubleValue DRIFT = d("driftSpeed", "떠다니기 속도(바람 따라)", 0.06, 0.005, 1);
    public static final ModConfigSpec.DoubleValue DESCEND = d("descendSpeed", "내려오기 · 쫓기 속도", 0.12, 0.01, 1);
    public static final ModConfigSpec.IntValue CRUISE_MIN = i("cruiseHeightMin", "떠도는 높이(땅에서) 최소 — 비 오면 8", 12, 3, 100);
    public static final ModConfigSpec.IntValue CRUISE_MAX = i("cruiseHeightMax", "떠도는 높이 최대 — 비 오면 12, 맑은 낮엔 +20", 20, 4, 120);
    public static final ModConfigSpec.IntValue SPAWN_PHASE = i("spawnPhase", "잠식 몇 단계부터 자연 스폰 (밤 · 비) — 한 단계 위부터는 흐린 낮에도", 3, 0, 10);
    static { B.pop(); }

    static { B.comment("감각").push("senses"); }
    public static final ModConfigSpec.DoubleValue LIGHT = d("lightSenseRadius", "빛 · 열 · 사람 무리(3명 이상)에 끌리는 거리(아래로)", 32, 0, 96);
    public static final ModConfigSpec.DoubleValue SIGHT = d("sightRadius", "아래쪽 원뿔 시야 — 위쪽은 거의 못 봄", 24, 1, 96);
    static { B.pop(); }

    static { B.comment("기술").push("moves"); }
    public static final ModConfigSpec.DoubleValue RAIN_R = d("sporeRainRadius", "① 포자 비 원기둥 반경 — 지붕 아래는 안 맞음", 4, 1, 16);
    public static final ModConfigSpec.DoubleValue RAIN_REBIRTH = d("sporeRainRebirthBonus", "① 포자 비를 맞은 땅에서 30초 안에 죽으면 감염체로 깨어날 확률(감염이 덜 됐어도)", 0.25, 0, 1);
    public static final ModConfigSpec.IntValue RAIN_CD = i("sporeRainCooldown", "① 재사용(틱)", 300, 0, 12000);
    public static final ModConfigSpec.DoubleValue STING_DMG = d("stingDamage", "② 촉수 쏘기 피해", 4, 0, 100);
    public static final ModConfigSpec.IntValue STING_CD = i("stingCooldown", "② 재사용(틱)", 40, 0, 2400);
    public static final ModConfigSpec.IntValue LIFT_CD = i("liftCooldown", "③ 휘감아 들어 올리기 재사용(틱)", 240, 0, 6000);
    public static final ModConfigSpec.IntValue CARGO_MAX = i("cargoMax", "④ 매달린 알구더기 덩어리 수", 3, 0, 3);
    public static final ModConfigSpec.IntValue CARGO_REGROW = i("cargoRegrowSeconds", "④ 덩어리가 다시 맺히는 시간(초)", 120, 1, 3600);
    public static final ModConfigSpec.IntValue DROP_CD = i("dropCooldown", "④ 투하 재사용(틱)", 400, 0, 12000);
    public static final ModConfigSpec.IntValue JET_CD = i("jetCooldown", "⑤ 가스 분사 회피 재사용(틱)", 120, 0, 2400);
    public static final ModConfigSpec.IntValue VEIL_MIN = i("veilMinCount", "⑥ 포자 장막: 32칸 안 이 수 이상이 같이 포자 비", 3, 2, 20);
    public static final ModConfigSpec.DoubleValue VEIL_R = d("veilRadius", "⑥ 포자 구름 반경", 24, 4, 96);
    public static final ModConfigSpec.IntValue VEIL_SECONDS = i("veilSeconds", "⑥ 포자 구름 시간(초) — 아래는 낮에도 감염체 기준 밤", 60, 1, 1200);
    public static final ModConfigSpec.DoubleValue BURST_R = d("deathBurstRadius", "⑦ 터지는 죽음 반경", 5, 0, 16);
    public static final ModConfigSpec.IntValue BURN_FUSE = i("burnFuseSeconds", "불붙으면 이 시간 뒤 터짐(초)", 3, 1, 30);
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();
}
