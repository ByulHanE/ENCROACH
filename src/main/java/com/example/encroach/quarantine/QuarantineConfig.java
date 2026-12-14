package com.example.encroach.quarantine;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/**
 * config/encroach-quarantine.toml — 방역 봉쇄선 이벤트 + 물린 상처(교상) (12/11, 포자 폭풍을 대신함). 시간은 틱 (1초 = 20틱, 마크 하루 = 24000틱)
 */
public final class QuarantineConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    // ------------------------------------------------------------------ 교상
    static { B.comment("물린 상처 (교상): 감염체의 '물기' 근접 공격에 맞은 부위에 남음. 생상처 → 딱지 → 흉터 → 사라짐").push("bite"); }
    public static final ModConfigSpec.BooleanValue BITE_ON = B.comment("물린 상처 켜기").define("enabled", true);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> BITERS = B.comment(
            "물기 공격을 하는 감염체와, 근접 공격 한 번이 물기일 확률 (\"몹 id=확률\"). 목록에 없는 몹은 물지 않음 (할퀴기·후려치기)")
            .defineListAllowEmpty("biters", List.of(
                    "encroach:infected_human=0.35", "encroach:infected_crawler=0.5", "encroach:splitface=0.35", "encroach:head_crawler=1.0",
                    "encroach:split_head=1.0", "encroach:infected_pig=0.5", "encroach:infected_spider=0.6", "encroach:corpse_glutton=0.6",
                    "encroach:nachzehrer=0.4", "encroach:gutted_salmon=1.0", "encroach:tidemaw=1.0", "encroach:mimic_axolotl=0.8",
                    "encroach:infected_bat=0.8", "encroach:infected_chicken=0.5", "encroach:brood_maggot=0.6", "encroach:infected_phantom=0.4",
                    "encroach:ropen=0.3", "encroach:tsuchikorobi=0.3", "encroach:alp_mite=0.5", "encroach:screamer=0.3", "encroach:colony_mother=0.5"),
                    () -> "encroach:infected_human=0.35", o -> o instanceof String s && s.contains("="));
    public static final ModConfigSpec.IntValue FRESH = B.comment("생상처로 보이는 시간").defineInRange("freshTicks", 24000, 20, 10_000_000);
    public static final ModConfigSpec.IntValue SCAB = B.comment("딱지가 앉아 있는 시간 (생상처 뒤)").defineInRange("scabTicks", 48000, 20, 10_000_000);
    public static final ModConfigSpec.IntValue SCAR = B.comment("흉터가 남아 있는 시간 (딱지 뒤, 그 뒤엔 사라짐)").defineInRange("scarTicks", 240000, 20, 100_000_000);
    public static final ModConfigSpec.DoubleValue BANDAGE_MUL = B.comment("붕대를 감은 상처가 낫는 빠르기 (배)").defineInRange("bandageHealMul", 2.0, 1, 20);
    public static final ModConfigSpec.BooleanValue BLEED = B.comment("물리면 그 부위에 가벼운 출혈").define("bleed", true);
    static { B.pop(); }

    // ------------------------------------------------------------------ 봉쇄선
    static { B.comment("방역 봉쇄선: 라디오 예보 → 국가 방역군이 감염이 번진 구역을 둘러싸고 검문소를 세움 → 시간이 지나면 해제").push("blockade"); }
    public static final ModConfigSpec.BooleanValue ON = B.comment("봉쇄선 이벤트 켜기").define("enabled", true);
    public static final ModConfigSpec.IntValue INTERVAL_MIN = B.comment("다음 봉쇄까지 최소").defineInRange("intervalMin", 96000, 1200, 10_000_000);
    public static final ModConfigSpec.IntValue INTERVAL_MAX = B.comment("다음 봉쇄까지 최대").defineInRange("intervalMax", 144000, 1200, 10_000_000);
    public static final ModConfigSpec.IntValue WARN = B.comment("예보부터 봉쇄 시작까지 (2400 = 2분)").defineInRange("warnLead", 2400, 0, 100_000);
    public static final ModConfigSpec.IntValue LENGTH_MIN = B.comment("봉쇄 길이 최소 (9600 = 8분)").defineInRange("lengthMin", 9600, 600, 1_000_000);
    public static final ModConfigSpec.IntValue LENGTH_MAX = B.comment("봉쇄 길이 최대").defineInRange("lengthMax", 14400, 600, 1_000_000);
    public static final ModConfigSpec.IntValue RADIUS = B.comment("봉쇄 구역 반경 (칸) — 검문소는 이 원 위에 섬").defineInRange("radius", 64, 24, 512);
    public static final ModConfigSpec.IntValue CHECKPOINTS = B.comment("검문소 수 (원 위에 고르게)").defineInRange("checkpoints", 4, 1, 8);
    public static final ModConfigSpec.IntValue GUARDS = B.comment("검문소마다 방역군 수 (경찰 1명 포함)").defineInRange("guards", 3, 1, 6);
    public static final ModConfigSpec.BooleanValue PATROL = B.comment("검문소 사이를 도는 순찰 분대").define("patrol", true);
    public static final ModConfigSpec.IntValue INSPECT_RADIUS = B.comment("검문소 가운데에서 이 거리 안에 들어오면 검사 시작").defineInRange("inspectRadius", 5, 2, 16);
    public static final ModConfigSpec.IntValue INSPECT_TICKS = B.comment("정지 · 측정기 검사 시간").defineInRange("inspectTicks", 100, 20, 1200);
    public static final ModConfigSpec.IntValue STRIP_TICKS = B.comment("장비를 벗으라는 요구에 따를 시간 (넘기면 거부 = 적대)").defineInRange("stripTicks", 300, 40, 2400);
    public static final ModConfigSpec.IntValue DEEP_TICKS = B.comment("정밀 검사 시간").defineInRange("deepTicks", 100, 20, 1200);
    public static final ModConfigSpec.IntValue INFECT_SHOOT = B.comment("측정기에 이 단계 이상(1부터 셈)이면 바로 사격. 그 아래로 감염돼 있으면 통과 거부").defineInRange("infectShootStage", 3, 1, 10);
    public static final ModConfigSpec.IntValue CROSS_SIGHT = B.comment("검문을 받지 않고 봉쇄선을 넘을 때, 이 거리 안 병사가 보면 적대").defineInRange("crossSight", 32, 0, 128);
    public static final ModConfigSpec.IntValue SPAWN_EVERY = B.comment("봉쇄 안쪽에 감염체가 몰려드는 간격").defineInRange("insideSpawnEvery", 900, 100, 100_000);
    public static final ModConfigSpec.IntValue SPAWN_COUNT = B.comment("한 번에 몰려드는 감염체 수 (봉쇄 안 플레이어마다)").defineInRange("insideSpawnCount", 2, 0, 16);
    public static final ModConfigSpec.IntValue SPAWN_MAX = B.comment("봉쇄 안 플레이어 48칸 안 감염체가 이 수 이상이면 더 안 생김").defineInRange("insideSpawnMax", 12, 0, 200);
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();
    private QuarantineConfig() {}
}
