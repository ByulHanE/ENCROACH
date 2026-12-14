package com.example.encroach.caravan;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/encroach-caravan.toml — 캐러밴 장터 (12/10 · 76, 「잠식 떠돌이 상인 기획서」 수치 표). 시간은 틱 (1초 = 20틱 · 1분 = 1200틱) */
public final class CaravanConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    static { B.comment("캐러밴 장터 — 켜진 라디오가 '○○ 근처에 장이 선다'고 방송하면 5분 뒤 캐러밴 상인 캠프가 10분 동안 열림").push("caravan"); }
    public static final ModConfigSpec.BooleanValue ENABLED = B.comment("캐러밴 장터 켜기").define("enabled", true);
    public static final ModConfigSpec.IntValue INTERVAL_MIN = B.comment("다음 장까지 최소 (틱, 24000 = 마크 하루)").defineInRange("intervalMin", 48000, 1200, 10_000_000);
    public static final ModConfigSpec.IntValue INTERVAL_MAX = B.comment("다음 장까지 최대 (틱)").defineInRange("intervalMax", 72000, 1200, 10_000_000);
    public static final ModConfigSpec.IntValue LEAD = B.comment("예고 방송부터 개장까지 (틱, 6000 = 5분)").defineInRange("announceLead", 6000, 200, 200_000);
    public static final ModConfigSpec.IntValue OPEN = B.comment("영업 시간 (틱, 12000 = 10분)").defineInRange("openTime", 12000, 1200, 200_000);
    public static final ModConfigSpec.IntValue OPEN_FROM = B.comment("개장할 수 있는 마크 시각 처음 (0 = 아침 6시, 6000 = 정오)").defineInRange("openDayFrom", 0, 0, 23999);
    public static final ModConfigSpec.IntValue OPEN_TO = B.comment("개장할 수 있는 마크 시각 끝 — 낮에만 장이 서게").defineInRange("openDayTo", 6000, 0, 23999);
    public static final ModConfigSpec.IntValue WARN = B.comment("마감 알림: 끝나기 몇 틱 전 (1200 = 1분)").defineInRange("closingWarn", 1200, 0, 100_000);
    public static final ModConfigSpec.IntValue DIST_MIN = B.comment("캠프: 방송 들은 사람에게서 최소 (칸)").defineInRange("distanceMin", 80, 8, 2000);
    public static final ModConfigSpec.IntValue DIST_MAX = B.comment("캠프: 최대 (칸)").defineInRange("distanceMax", 200, 8, 4000);
    public static final ModConfigSpec.IntValue GUARDS = B.comment("호위 병사 수").defineInRange("guards", 2, 0, 6);
    public static final ModConfigSpec.IntValue RAIDS_MIN = B.comment("감염체 습격 횟수 최소").defineInRange("raidsMin", 1, 0, 6);
    public static final ModConfigSpec.IntValue RAIDS_MAX = B.comment("감염체 습격 횟수 최대").defineInRange("raidsMax", 2, 0, 6);
    public static final ModConfigSpec.IntValue RAID_START = B.comment("습격은 개장 몇 틱 뒤부터 (2400 = 2분)").defineInRange("raidStart", 2400, 0, 100_000);
    public static final ModConfigSpec.IntValue RAID_HOSTS_MIN = B.comment("습격 한 번 감염체 최소").defineInRange("raidHostsMin", 4, 1, 32);
    public static final ModConfigSpec.IntValue RAID_HOSTS_MAX = B.comment("습격 한 번 감염체 최대").defineInRange("raidHostsMax", 6, 1, 32);
    public static final ModConfigSpec.DoubleValue ARMED = B.comment("무장 세력 습격 확률 (한 장에 한 번)").defineInRange("armedChance", 0.15, 0, 1);
    public static final ModConfigSpec.IntValue BAN = B.comment("상인을 때린 사람: 다음 몇 번의 장에서 거래 거절").defineInRange("banMarkets", 2, 0, 20);
    public static final ModConfigSpec.IntValue DEATH_DELAY = B.comment("상인이 죽으면 다음 장을 이만큼 늦춤 (틱)").defineInRange("deathDelay", 24000, 0, 1_000_000);
    public static final ModConfigSpec.IntValue DEATH_STOCK = B.comment("상인이 죽으면 짐수레에 남는 재고 (%)").defineInRange("deathStockPercent", 30, 0, 100);
    public static final ModConfigSpec.IntValue DISCOUNT = B.comment("습격을 막아 준 사람 할인 (%, 이번 장만)").defineInRange("helpDiscount", 10, 0, 90);
    public static final ModConfigSpec.IntValue JITTER = B.comment("장마다 값 흔들림 (±%)").defineInRange("priceJitter", 10, 0, 50);
    public static final ModConfigSpec.IntValue RED_MOON = B.comment("붉은 달 다음 장 값 오름 (%)").defineInRange("redMoonMarkup", 20, 0, 200);
    static { B.pop(); }
    public static final ModConfigSpec SPEC = B.build();
    private CaravanConfig() {}
}
