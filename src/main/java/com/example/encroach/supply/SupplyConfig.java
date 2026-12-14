package com.example.encroach.supply;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/encroach-supply.toml — 보급 이벤트 (12/9 · 63, 잠식 보급 이벤트 기획서). 시간은 틱 (1초 = 20틱 · 1분 = 1200틱) */
public final class SupplyConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    static { B.comment("보급 이벤트 — 켜진 단파 라디오 근처 사람만 방송을 듣고, 몇 분 뒤 낙하산 보급 상자가 떨어짐").push("supply"); }
    public static final ModConfigSpec.BooleanValue ENABLED = B.comment("보급 이벤트 켜기").define("enabled", true);
    public static final ModConfigSpec.IntValue INTERVAL_MIN = B.comment("다음 방송까지 최소 (틱, 24000 = 마크 하루)").defineInRange("intervalMin", 24000, 1200, 10_000_000);
    public static final ModConfigSpec.IntValue INTERVAL_MAX = B.comment("다음 방송까지 최대 (틱)").defineInRange("intervalMax", 48000, 1200, 10_000_000);
    public static final ModConfigSpec.IntValue LISTEN = B.comment("라디오 소리를 듣는 거리 (칸)").defineInRange("listenRange", 48, 4, 256);
    public static final ModConfigSpec.IntValue DIST_MIN = B.comment("투하 지점: 듣는 사람에게서 최소 (칸)").defineInRange("distanceMin", 80, 8, 2000);
    public static final ModConfigSpec.IntValue DIST_MAX = B.comment("투하 지점: 최대 (칸)").defineInRange("distanceMax", 200, 8, 4000);
    public static final ModConfigSpec.IntValue COUNTDOWN = B.comment("방송부터 투하까지 (틱, 6000 = 5분)").defineInRange("countdown", 6000, 200, 200_000);
    public static final ModConfigSpec.IntValue EXPIRE = B.comment("착륙 뒤 이 시간이 지나도 안 열면 다른 생존자 · NPC 가 가져감 = 상자 사라짐 (틱, 24000 = 20분)").defineInRange("expire", 24000, 1200, 1_000_000);
    public static final ModConfigSpec.IntValue FLARE = B.comment("신호 연막 시간 (틱, 3600 = 3분)").defineInRange("flare", 3600, 200, 100_000);
    public static final ModConfigSpec.IntValue HOSTS_MIN = B.comment("착륙 직후 몰려오는 감염체 최소").defineInRange("hostsMin", 4, 0, 64);
    public static final ModConfigSpec.IntValue HOSTS_MAX = B.comment("착륙 직후 몰려오는 감염체 최대").defineInRange("hostsMax", 8, 0, 64);
    public static final ModConfigSpec.DoubleValue PMC = B.comment("군용 · 특수 상자에 무장 세력이 경쟁하러 올 확률").defineInRange("armedChance", 0.3, 0, 1);
    public static final ModConfigSpec.IntValue UNLOCK = B.comment("잠금 풀기 (틱, 100 = 5초 누르기)").defineInRange("unlock", 100, 0, 2000);
    static { B.pop(); }
    public static final ModConfigSpec SPEC = B.build();
    private SupplyConfig() {}
}
