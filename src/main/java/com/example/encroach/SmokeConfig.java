package com.example.encroach;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/encroach-smoke.toml — 담배 · 라이터 · 성냥 · 꽁초. 시간은 틱(20틱 = 1초). 연출 키프레임은 assets/encroach/smoke_anim.json */
public final class SmokeConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    private static ModConfigSpec.IntValue i(String k, String c, int v, int lo, int hi) { return B.comment(c).defineInRange(k, v, lo, hi); }
    private static ModConfigSpec.DoubleValue d(String k, String c, double v, double lo, double hi) { return B.comment(c).defineInRange(k, v, lo, hi); }
    private static ModConfigSpec.BooleanValue b(String k, String c, boolean v) { return B.comment(c).define(k, v); }

    static { B.comment("피우기").push("smoke"); }
    public static final ModConfigSpec.IntValue PUFFS_MIN = i("puffsMin", "한 개비 모금 수 (최소)", 3, 1, 10);
    public static final ModConfigSpec.IntValue PUFFS_MAX = i("puffsMax", "한 개비 모금 수 (최대)", 4, 1, 10);
    public static final ModConfigSpec.IntValue PACK_COST = i("packCost", "한 번에 줄어드는 갑 내구도 (개비)", 1, 0, 20);
    public static final ModConfigSpec.IntValue LIGHTER_COST = i("lighterCost", "한 번 켤 때 줄어드는 라이터 내구도", 1, 0, 100);
    public static final ModConfigSpec.IntValue MATCH_COST = i("matchCost", "한 번 그을 때 줄어드는 성냥 내구도 (개비)", 1, 0, 20);
    public static final ModConfigSpec.DoubleValue MATCH_OK_FULL = d("matchStrikeChanceFull", "새 성냥갑일 때 한 번에 불붙을 확률", 0.9, 0, 1);
    public static final ModConfigSpec.DoubleValue MATCH_OK_EMPTY = d("matchStrikeChanceEmpty", "성냥이 거의 없을 때(마찰면이 닳음) 한 번에 불붙을 확률", 0.3, 0, 1);
    public static final ModConfigSpec.IntValue MATCH_MAX_FAILS = i("matchMaxFails", "헛긋기 최대 횟수", 4, 0, 10);
    public static final ModConfigSpec.BooleanValue PREFER_LIGHTER = b("preferLighter", "라이터와 성냥이 다 있으면 라이터를 먼저 씀", true);
    public static final ModConfigSpec.BooleanValue SWITCH_ABORTS = b("switchAborts", "피우는 중 단축키 칸을 바꾸면 그만 피우고 꽁초를 버림", true);
    public static final ModConfigSpec.BooleanValue HURT_ABORTS = b("hurtAborts", "피우는 중 피해를 입으면 그만 피움", false);
    static { B.pop(); }

    static { B.comment("다 피운 뒤 (0 이면 효과 없음)").push("after"); }
    public static final ModConfigSpec.IntValue CALM_TICKS = i("calmTicks", "다 피우면 잠깐 손떨림 가라앉음: 채굴 속도 I (틱)", 0, 0, 72000);
    static { B.pop(); }

    static { B.comment("꽁초").push("butt"); }
    public static final ModConfigSpec.DoubleValue FLICK_SPEED = d("flickSpeed", "튕겨 나가는 빠르기", 0.32, 0.05, 2);
    public static final ModConfigSpec.IntValue SMOLDER_TICKS = i("smolderTicks", "땅에서 연기 나는 시간", 120, 0, 2400);
    public static final ModConfigSpec.IntValue LIFE_TICKS = i("lifeTicks", "꽁초가 사라질 때까지", 1200, 20, 72000);
    static { B.pop(); }

    static { B.comment("연기").push("particles"); }
    public static final ModConfigSpec.IntValue EXHALE_PER_TICK = i("exhalePerTick", "내뿜을 때 틱마다 연기 알갱이 수", 2, 0, 10);
    public static final ModConfigSpec.IntValue TIP_EVERY = i("tipEvery", "불 끝에서 피어오르는 연기 간격 (틱, 0 끔)", 4, 0, 100);
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();
    private SmokeConfig() {}
}
