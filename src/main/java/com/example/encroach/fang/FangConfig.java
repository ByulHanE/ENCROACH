package com.example.encroach.fang;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/encroach-fang.toml — 갱단 4 '굶주린 송곳니' 밤 사냥터 (12/12) */
public final class FangConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    static { B.comment("밤 사냥터: 마크 2~3일마다, 해가 지면 한 플레이어 근처 80~150칸 교외(숲 · 들판)에 가짜 보급 + 덫 (붉은 달엔 안 생김, 해 뜨면 걷음)").push("hunt"); }
    public static final ModConfigSpec.BooleanValue ON = B.comment("굶주린 송곳니 사냥터 켜기").define("enabled", true);
    public static final ModConfigSpec.IntValue MIN_PHASE = B.comment("이 잠식 단계부터 나옴").defineInRange("minPhase", 1, 0, 8);
    public static final ModConfigSpec.IntValue EVERY_MIN = B.comment("사냥 간격 최소 (틱, 48000 = 마크 2일)").defineInRange("everyMin", 48000, 1200, 10_000_000);
    public static final ModConfigSpec.IntValue EVERY_MAX = B.comment("사냥 간격 최대 (72000 = 마크 3일)").defineInRange("everyMax", 72000, 1200, 10_000_000);
    public static final ModConfigSpec.IntValue DIST_MIN = B.comment("사냥터 거리 최소 (칸)").defineInRange("distMin", 80, 16, 512);
    public static final ModConfigSpec.IntValue DIST_MAX = B.comment("사냥터 거리 최대 (칸)").defineInRange("distMax", 150, 16, 512);
    public static final ModConfigSpec.IntValue START = B.comment("가짜 보급 상자에서 이만큼 안에 들어오면 뿔나팔 (칸)").defineInRange("startRadius", 30, 6, 96);
    public static final ModConfigSpec.IntValue DRIVE_FAIL = B.comment("몰이가 이만큼 실패하면 직접 덮침 (틱, 1200 = 60초)").defineInRange("driveFail", 1200, 100, 24000);
    public static final ModConfigSpec.IntValue BROKEN_RUSH = B.comment("덫을 이만큼 부수면 직접 덮침").defineInRange("brokenRush", 3, 1, 20);
    static { B.pop(); B.comment("덫").push("trap"); }
    public static final ModConfigSpec.IntValue TRAP_HOLD = B.comment("발덫: 못 움직이는 시간 (틱, 60 = 3초) · 덫 우클릭 4번이면 먼저 풀림").defineInRange("bearHold", 60, 0, 1200);
    public static final ModConfigSpec.DoubleValue TRAP_DMG = B.comment("발덫 피해").defineInRange("bearDamage", 3.0, 0.0, 40.0);
    public static final ModConfigSpec.IntValue SNARE_HOLD = B.comment("올가미: 묶이는 시간 (틱, 40 = 2초)").defineInRange("snareHold", 40, 0, 1200);
    public static final ModConfigSpec.IntValue SLOW = B.comment("풀린 뒤 느려짐 (틱, 100 = 5초)").defineInRange("slowAfter", 100, 0, 1200);
    static { B.pop(); B.comment("'먹을 거 내놔'").push("demand"); }
    public static final ModConfigSpec.DoubleValue TAKE_MIN = B.comment("가진 식량 · 물의 이만큼 (최소)").defineInRange("takeMin", 0.40, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue TAKE_MAX = B.comment("최대").defineInRange("takeMax", 0.60, 0.0, 1.0);
    static { B.pop(); B.comment("약점").push("weakness"); }
    public static final ModConfigSpec.IntValue LIGHT = B.comment("손에 든 횃불 · 랜턴 · 신호탄, 근처 불: 이 거리 안이면 다가오지 못하고 움찔 (칸)").defineInRange("lightRadius", 8, 0, 32);
    public static final ModConfigSpec.DoubleValue GUNFIRE = B.comment("24칸 안 총소리 한 발마다 사기 깎임").defineInRange("gunfire", 10.0, 0.0, 100.0);
    public static final ModConfigSpec.DoubleValue EXPLOSION = B.comment("폭발 한 번에 사기 깎임").defineInRange("explosion", 30.0, 0.0, 100.0);
    static { B.pop(); }
    public static final ModConfigSpec SPEC = B.build();
    private FangConfig() {}
}
