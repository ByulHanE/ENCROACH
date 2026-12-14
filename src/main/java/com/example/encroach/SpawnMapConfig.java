package com.example.encroach;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/encroach-spawnmap.toml — 처음 들어올 때 시작 위치(도시)를 고르는 지도 (요구 #186) */
public final class SpawnMapConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    static { B.comment("시작 위치 선택 지도").push("spawn_map"); }
    public static final ModConfigSpec.BooleanValue ENABLED = B.comment("처음 들어온 플레이어에게 시작 위치 선택 지도를 띄움 (도시 세계에서만)").define("enabled", true);
    public static final ModConfigSpec.DoubleValue MIN_POPULATION = B.comment("고를 수 있는 도시의 최소 인구 (백만 명). 0 = 모든 도시").defineInRange("minPopulation", 0.0, 0.0, 30.0);
    public static final ModConfigSpec.BooleanValue ALLOW_RANDOM = B.comment("'무작위 도시' 버튼 보이기").define("allowRandom", true);
    public static final ModConfigSpec.BooleanValue SET_RESPAWN = B.comment("고른 도시를 부활 지점으로 정함 (침대 · 정박기처럼 죽으면 그 도시에서 다시 시작)").define("setRespawn", true);
    public static final ModConfigSpec.IntValue PROTECT_SECONDS = B.comment("도착한 뒤 피해 저항 · 천천히 떨어지기 시간(초)").defineInRange("protectSeconds", 10, 0, 600);
    public static final ModConfigSpec.IntValue SKIP_IF_PLAYED_MINUTES = B.comment("이 시간(분) 넘게 이미 플레이한 플레이어는 묻지 않음 (기존 세계에 이 기능이 새로 들어온 경우)").defineInRange("skipIfPlayedMinutes", 2, 0, 100000);
    static { B.pop(); }

    static { B.comment("지역 지도 칩 (요구 #187)").push("region_map"); }
    public static final ModConfigSpec.IntValue MAP_UPLOAD_TICKS = B.comment("지역 지도 칩 업로드 기본 시간(틱, 20 = 1초). 도시 인구에 따라 0.75~1.5배").defineInRange("uploadTicks", 120, 20, 2400);
    public static final ModConfigSpec.BooleanValue MAP_OPEN_AFTER = B.comment("업로드가 끝나면 잠식 측정기 [F3] 지역 지도를 그 도시로 열어 줌").define("openAfterUpload", true);
    public static final ModConfigSpec.DoubleValue MAP_LOOT_LOCAL = B.comment("상자에서 나온 지도 칩이 그 자리 도시(가장 가까운 도시) 지도일 확률. 나머지는 1500km 안 다른 도시").defineInRange("lootLocalChance", 0.75, 0.0, 1.0);
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();
    private SpawnMapConfig() {}
}
