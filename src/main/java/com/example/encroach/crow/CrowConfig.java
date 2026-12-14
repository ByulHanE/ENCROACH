package com.example.encroach.crow;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/encroach-crow.toml — 갱단 2 '까마귀 우편' 정보상 (12/11) */
public final class CrowConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    static { B.comment("까마귀 표식: 밤에 플레이어 근처 시가지 벽에 생김 → 밤에 6칸 안에 가면 정보상이 걸어 나옴").push("mark"); }
    public static final ModConfigSpec.BooleanValue ON = B.comment("까마귀 우편 켜기").define("enabled", true);
    public static final ModConfigSpec.IntValue MIN_PHASE = B.comment("이 잠식 단계부터 나옴").defineInRange("minPhase", 1, 0, 8);
    public static final ModConfigSpec.IntValue EVERY_MIN = B.comment("표식이 생기는 간격 최소 (틱, 48000 = 마크 2일)").defineInRange("everyMin", 48000, 1200, 10_000_000);
    public static final ModConfigSpec.IntValue EVERY_MAX = B.comment("표식이 생기는 간격 최대 (72000 = 마크 3일)").defineInRange("everyMax", 72000, 1200, 10_000_000);
    public static final ModConfigSpec.IntValue DIST_MIN = B.comment("표식 거리 최소 (칸)").defineInRange("distMin", 80, 8, 512);
    public static final ModConfigSpec.IntValue DIST_MAX = B.comment("표식 거리 최대 (칸)").defineInRange("distMax", 160, 8, 512);
    public static final ModConfigSpec.IntValue LIFE = B.comment("표식이 바래 사라지기까지 (72000 = 마크 3일, 4단계로 옅어짐)").defineInRange("life", 72000, 1200, 10_000_000);
    public static final ModConfigSpec.IntValue MEET_RADIUS = B.comment("표식에서 이 칸 안에 들면 만남").defineInRange("meetRadius", 6, 1, 32);
    public static final ModConfigSpec.IntValue MEET_DELAY_MIN = B.comment("들어선 뒤 정보상이 나오기까지 최소 (틱)").defineInRange("meetDelayMin", 200, 0, 12000);
    public static final ModConfigSpec.IntValue MEET_DELAY_MAX = B.comment("최대 (틱)").defineInRange("meetDelayMax", 400, 0, 12000);
    static { B.pop(); B.comment("정보상").push("crow"); }
    public static final ModConfigSpec.IntValue WAIT = B.comment("말이 없으면 이만큼 기다리다 떠남 (2400 = 2분)").defineInRange("wait", 2400, 200, 100_000);
    public static final ModConfigSpec.IntValue CUTOFF = B.comment("정보상을 때리면 거래가 끊기는 기간 (168000 = 마크 7일)").defineInRange("cutoff", 168000, 0, 10_000_000);
    public static final ModConfigSpec.DoubleValue PRICE_SWING = B.comment("만날 때마다 값이 ± 이만큼 흔들림").defineInRange("priceSwing", 0.3, 0.0, 0.9);
    public static final ModConfigSpec.DoubleValue BUMP_CHANCE = B.comment("'요즘 시세가 올랐어' 1.5배 확률").defineInRange("bumpChance", 0.1, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue WRONG_CHANCE = B.comment("낯선 사이일 때 정보 일부가 틀릴 확률").defineInRange("wrongChance", 0.25, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue RUMOR_CHANCE = B.comment("단골에게 덤으로 소문 한 줄 확률").defineInRange("rumorChance", 0.35, 0.0, 1.0);
    static { B.pop(); }
    public static final ModConfigSpec SPEC = B.build();
    private CrowConfig() {}
}
