package com.example.encroach.wheel;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/encroach-wheel.toml — 갱단 3 '녹슨 바퀴' 도로 검문 (12/12) */
public final class WheelConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    static { B.comment("도로 검문: 마크 2~3일마다 한 플레이어에게서 120~200칸 떨어진 포장도로에 검문소가 섬 (붉은 달엔 안 섬)").push("checkpoint"); }
    public static final ModConfigSpec.BooleanValue ON = B.comment("녹슨 바퀴 검문 켜기").define("enabled", true);
    public static final ModConfigSpec.IntValue MIN_PHASE = B.comment("이 잠식 단계부터 나옴").defineInRange("minPhase", 1, 0, 8);
    public static final ModConfigSpec.IntValue EVERY_MIN = B.comment("검문 간격 최소 (틱, 48000 = 마크 2일)").defineInRange("everyMin", 48000, 1200, 10_000_000);
    public static final ModConfigSpec.IntValue EVERY_MAX = B.comment("검문 간격 최대 (72000 = 마크 3일)").defineInRange("everyMax", 72000, 1200, 10_000_000);
    public static final ModConfigSpec.IntValue DIST_MIN = B.comment("검문소 거리 최소 (칸)").defineInRange("distMin", 120, 16, 512);
    public static final ModConfigSpec.IntValue DIST_MAX = B.comment("검문소 거리 최대 (칸)").defineInRange("distMax", 200, 16, 512);
    public static final ModConfigSpec.IntValue LIFE = B.comment("검문을 여는 시간 (24000 = 마크 하루). 끝나면 근처(48칸)에 아무도 없을 때 걷어 감").defineInRange("life", 24000, 1200, 10_000_000);
    static { B.pop(); B.comment("통행료").push("toll"); }
    public static final ModConfigSpec.DoubleValue TOLL_MIN = B.comment("가진 배급표의 이만큼 (최소)").defineInRange("tollMin", 0.20, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue TOLL_MAX = B.comment("가진 배급표의 이만큼 (최대)").defineInRange("tollMax", 0.35, 0.0, 1.0);
    public static final ModConfigSpec.IntValue TOLL_FLOOR = B.comment("배급표 최소 장수").defineInRange("tollFloor", 3, 0, 640);
    public static final ModConfigSpec.IntValue AMMO_FLOOR = B.comment("탄약으로 낼 때 최소 발수").defineInRange("ammoFloor", 15, 1, 640);
    public static final ModConfigSpec.IntValue FOOD_FLOOR = B.comment("식량으로 낼 때 최소 개수").defineInRange("foodFloor", 2, 1, 64);
    public static final ModConfigSpec.DoubleValue DISCOUNT_MIN = B.comment("흥정 성공: 깎아 주는 비율 최소").defineInRange("discountMin", 0.20, 0.0, 0.9);
    public static final ModConfigSpec.DoubleValue DISCOUNT_MAX = B.comment("흥정 성공: 최대").defineInRange("discountMax", 0.40, 0.0, 0.9);
    public static final ModConfigSpec.DoubleValue RAISE = B.comment("흥정에 화가 남: 이만큼 올림").defineInRange("raise", 0.30, 0.0, 2.0);
    static { B.pop(); B.comment("저격수").push("sniper"); }
    public static final ModConfigSpec.IntValue AIM = B.comment("쏘기 전에 겨누는 시간 (틱, 40 = 2초) — 그동안 렌즈가 번쩍임").defineInRange("aimTicks", 40, 0, 400);
    public static final ModConfigSpec.IntValue RANGE = B.comment("저격수가 쏘는 거리 (칸)").defineInRange("range", 96, 16, 256);
    public static final ModConfigSpec.IntValue SPOT_MIN = B.comment("저격 자리: 검문소에서 최소 (칸)").defineInRange("spotMin", 40, 8, 128);
    public static final ModConfigSpec.IntValue SPOT_MAX = B.comment("최대 (칸)").defineInRange("spotMax", 60, 8, 128);
    static { B.pop(); }
    public static final ModConfigSpec SPEC = B.build();
    private WheelConfig() {}
}
