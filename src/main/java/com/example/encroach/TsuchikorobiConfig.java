package com.example.encroach;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * config/encroach-tsuchikorobi.toml — 츠치코로비(tsuchikorobi) v3: 감염 인간 7명 이상이 뭉친 공 · 늘어진 팔다리로 굴러다니며 비명 (자연 스폰 없음, 합체로만).
 * 시간은 틱(20틱 = 1초). 판정 자리(앞 f · 위 u, 발밑 기준 칸)는 모델을 움직여 잰 값이 기본값 (성장 크기 배율을 곱함).
 */
public final class TsuchikorobiConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    private static ModConfigSpec.DoubleValue d(String k, String c, double v, double lo, double hi) { return B.comment(c).defineInRange(k, v, lo, hi); }
    private static ModConfigSpec.IntValue i(String k, String c, int v, int lo, int hi) { return B.comment(c).defineInRange(k, v, lo, hi); }

    static { B.comment("기본 능력치 · 구르기").push("stats"); }
    public static final ModConfigSpec.DoubleValue HEALTH = d("health", "체력 (감염 인간 7명이 뭉쳤을 때)", 90, 1, 10000);
    public static final ModConfigSpec.DoubleValue HEALTH_PER_EXTRA = d("healthPerExtra", "합체 인원이 7명을 넘는 1명당 체력 + (최대 14명)", 6, 0, 1000);
    public static final ModConfigSpec.DoubleValue ARMOR = d("armor", "방어", 3, 0, 30);
    public static final ModConfigSpec.DoubleValue KNOCKBACK_RES = d("knockbackResistance", "넉백 저항", 0.8, 0, 1);
    public static final ModConfigSpec.DoubleValue DETECT = d("detectRange", "대상 찾는 거리", 32, 4, 128);
    public static final ModConfigSpec.DoubleValue WANDER_SPEED = d("wanderSpeed", "배회할 때 구르는 속도", 0.15, 0.01, 2);
    public static final ModConfigSpec.DoubleValue START_SPEED = d("chaseStartSpeed", "추격 시작 속도 (급제동 · 정지 공격 · 대상을 놓치면 여기로 돌아감)", 0.2, 0.01, 2);
    public static final ModConfigSpec.DoubleValue CHASE_GAIN = d("chaseGainPerSecond", "추격 중 1초마다 오르는 속도", 0.02, 0, 1);
    public static final ModConfigSpec.DoubleValue MAX_SPEED = d("maxSpeed", "최고 속도", 0.55, 0.01, 3);
    public static final ModConfigSpec.IntValue LOST_RESET = i("lostResetTicks", "대상을 이만큼 못 보면 추격 속도 초기화(틱)", 100, 1, 6000);
    public static final ModConfigSpec.DoubleValue DOWNHILL = d("downhillMult", "내리막 속도 배율", 1.3, 0.1, 5);
    public static final ModConfigSpec.DoubleValue UPHILL = d("uphillMult", "오르막 속도 배율", 0.6, 0.1, 5);
    public static final ModConfigSpec.DoubleValue WATER = d("waterMult", "물속(가라앉아 바닥을 구름) 속도 배율", 0.5, 0.05, 5);
    public static final ModConfigSpec.DoubleValue TURN = d("turnRate", "느릴 때 방향 바꾸기 (도/틱, 6 = 초당 120°)", 6, 0.5, 90);
    public static final ModConfigSpec.DoubleValue TURN_FAST = d("turnRateFast", "최고 속도일 때 방향 바꾸기 (도/틱)", 2.0, 0.5, 90);
    public static final ModConfigSpec.IntValue BRAKE_TICKS = i("brakeTicks", "대상을 지나쳐 급제동하는 시간(틱) — 이때가 공격 기회", 20, 1, 200);
    public static final ModConfigSpec.DoubleValue WEAK_RADIUS = d("weakRadius", "가운데 머리 무리 약점 반지름(칸)", 0.6, 0, 3);
    public static final ModConfigSpec.DoubleValue WEAK_MULT = d("weakMult", "머리 무리에 맞은 피해 배율", 1.5, 1, 10);
    static { B.pop(); }

    static { B.comment("① 깔아뭉개기 (굴러가며 몸에 닿은 모든 것)").push("crush"); }
    public static final ModConfigSpec.DoubleValue CRUSH_MIN_SPEED = d("minSpeed", "이 속도 이상일 때만", 0.25, 0, 3);
    public static final ModConfigSpec.DoubleValue CRUSH_MIN = d("damageMin", "최저 피해 (최소 속도)", 6, 0, 1000);
    public static final ModConfigSpec.DoubleValue CRUSH_MAX = d("damageMax", "최고 피해 (최고 속도)", 12, 0, 1000);
    public static final ModConfigSpec.IntValue CRUSH_SLOW = i("knockdownTicks", "넘어뜨림 (구속 III) 시간(틱)", 20, 0, 600);
    public static final ModConfigSpec.IntValue CRUSH_REPEAT = i("sameTargetTicks", "같은 대상은 이만큼에 한 번", 20, 1, 600);
    public static final ModConfigSpec.BooleanValue CRUSH_BLOCKS = B.comment("울타리 · 유리 · 판자 · 횃불을 부수며 지나감 (몹 그리핑 규칙도 따름)").define("breakBlocks", true);
    static { B.pop(); }

    static { B.comment("② 붙잡아 끼워 넣기").push("grab"); }
    public static final ModConfigSpec.DoubleValue GRAB_START = d("startRange", "멈춰 선 상태에서 대상이 정면 이 안 (칸)", 2.2, 0.5, 8);
    public static final ModConfigSpec.DoubleValue GRAB_F = d("hitForward", "판정 중심 앞 (칸)", 1.3, 0, 6);
    public static final ModConfigSpec.DoubleValue GRAB_U = d("hitUp", "판정 중심 높이 (칸)", 1.6, 0, 6);
    public static final ModConfigSpec.DoubleValue GRAB_R = d("hitRadius", "판정 반지름 (칸)", 1.1, 0.1, 6);
    public static final ModConfigSpec.IntValue GRAB_COOLDOWN = i("cooldown", "재사용(틱)", 300, 1, 72000);
    public static final ModConfigSpec.IntValue HOLD_TICKS = i("holdTicks", "붙잡고 같이 굴러다니는 최대 시간(틱)", 100, 20, 1200);
    public static final ModConfigSpec.DoubleValue HOLD_BITE = d("biteDamage", "붙잡은 동안 물기 피해 (1초마다)", 3, 0, 1000);
    public static final ModConfigSpec.DoubleValue HOLD_BREAK = d("breakDamage", "붙잡힌 동안 한 번에 이만큼 이상 맞으면 놓침", 8, 0, 1000);
    public static final ModConfigSpec.DoubleValue HOLD_SPEED = d("holdSpeed", "붙잡고 굴러다니는 속도 (칸/틱)", 0.16, 0, 2);
    static { B.pop(); }

    static { B.comment("③ 튀어 올라 내려찍기").push("bounce"); }
    public static final ModConfigSpec.DoubleValue BOUNCE_MIN = d("minRange", "대상과 최소 거리", 4, 0, 32);
    public static final ModConfigSpec.DoubleValue BOUNCE_MAX = d("maxRange", "대상과 최대 거리", 10, 1, 32);
    public static final ModConfigSpec.DoubleValue BOUNCE_HEIGHT = d("height", "튀어 오르는 높이(칸)", 3, 0.5, 16);
    public static final ModConfigSpec.DoubleValue BOUNCE_RADIUS = d("radius", "충격파 반경(칸)", 3, 0.5, 16);
    public static final ModConfigSpec.DoubleValue BOUNCE_CENTER = d("damageCenter", "가운데 피해", 10, 0, 1000);
    public static final ModConfigSpec.DoubleValue BOUNCE_EDGE = d("damageEdge", "가장자리 피해", 5, 0, 1000);
    public static final ModConfigSpec.IntValue BOUNCE_COOLDOWN = i("cooldown", "재사용(틱)", 200, 1, 72000);
    static { B.pop(); }

    static { B.comment("④ 합창 비명").push("scream"); }
    public static final ModConfigSpec.DoubleValue SCREAM_START = d("startRange", "대상이 이 안일 때", 12, 1, 64);
    public static final ModConfigSpec.DoubleValue SCREAM_RADIUS = d("radius", "멀미 · 구속 반경", 10, 1, 64);
    public static final ModConfigSpec.IntValue SCREAM_EFFECT = i("effectTicks", "멀미 · 구속 I 시간(틱)", 80, 0, 6000);
    public static final ModConfigSpec.DoubleValue SCREAM_CALL = d("callRange", "주변 감염체 부르는 거리", 24, 0, 128);
    public static final ModConfigSpec.IntValue SCREAM_COOLDOWN = i("cooldown", "재사용(틱)", 400, 1, 72000);
    static { B.pop(); }

    static { B.comment("구르며 비명 (머리 14개가 한꺼번에, 주변 감염체가 소리를 따라옴)").push("rollScream"); }
    public static final ModConfigSpec.DoubleValue RS_MIN_SPEED = d("minSpeed", "이 속도 이상 굴러갈 때", 0.12, 0, 3);
    public static final ModConfigSpec.IntValue RS_MIN = i("intervalMin", "간격 최소(틱)", 40, 1, 6000);
    public static final ModConfigSpec.IntValue RS_MAX = i("intervalMax", "간격 최대(틱)", 80, 1, 6000);
    public static final ModConfigSpec.DoubleValue RS_FAST_SPEED = d("fastSpeed", "이 속도 이상이면 빠른 간격", 0.4, 0, 3);
    public static final ModConfigSpec.IntValue RS_FAST_MIN = i("fastIntervalMin", "빠를 때 간격 최소(틱)", 20, 1, 6000);
    public static final ModConfigSpec.IntValue RS_FAST_MAX = i("fastIntervalMax", "빠를 때 간격 최대(틱)", 40, 1, 6000);
    public static final ModConfigSpec.DoubleValue RS_NOISE = d("noiseRadius", "소음 반경 (감염체가 따라옴)", 16, 0, 128);
    static { B.pop(); }

    static { B.comment("흡수 (붙잡은 대상이 죽으면 공 속으로)").push("absorb"); }
    public static final ModConfigSpec.DoubleValue ABSORB_HEALTH = d("healthPer", "한 번에 체력 +", 10, 0, 1000);
    public static final ModConfigSpec.IntValue ABSORB_MAX = i("maxCount", "최대 흡수 수 (체력 +50 · 크기 +20% = 5)", 5, 0, 50);
    public static final ModConfigSpec.DoubleValue ABSORB_SIZE = d("sizePer", "한 번에 크기 +", 0.04, 0, 1);
    static { B.pop(); }

    static { B.comment("사망 — 분열 (다시 7명 이상 모이면 또 뭉칠 수 있음)").push("split"); }
    public static final ModConfigSpec.IntValue SPLIT_CRAWLERS = i("crawlers", "기는 감염체 수", 2, 0, 10);
    public static final ModConfigSpec.IntValue SPLIT_HUMANS = i("humans", "감염 인간 수", 2, 0, 10);
    public static final ModConfigSpec.IntValue SPLIT_EXTRA_MAX = i("extraMax", "흡수한 수만큼 더 (최대)", 3, 0, 10);
    static { B.pop(); }

    static { B.comment("등장 — 감염 인간 계열이 모이면 합체 (자연 스폰 없음)").push("fuse"); }
    public static final ModConfigSpec.IntValue SPAWN_PHASE = i("phase", "합체가 일어나는 잠식 단계", 3, 0, 10);
    public static final ModConfigSpec.IntValue FUSE_COUNT = i("count", "모여야 하는 수", 7, 2, 50);
    public static final ModConfigSpec.IntValue FUSE_MAX = i("maxMembers", "한 번에 뭉치는 최대 수", 14, 2, 50);
    public static final ModConfigSpec.DoubleValue FUSE_RADIUS = d("radius", "모인 반경(칸)", 4, 1, 32);
    public static final ModConfigSpec.IntValue FUSE_TICKS = i("ticks", "모여 있어야 하는 시간(틱)", 100, 1, 6000);
    public static final ModConfigSpec.DoubleValue FUSE_RADIUS_RED = d("redMoonRadius", "붉은 달 밤 반경", 6, 1, 32);
    public static final ModConfigSpec.IntValue FUSE_TICKS_RED = i("redMoonTicks", "붉은 달 밤 시간(틱)", 60, 1, 6000);
    public static final ModConfigSpec.DoubleValue FUSE_EXCLUDE = d("exclusionRange", "이 안에 다른 츠치코로비가 있으면 합체 안 함", 48, 0, 512);
    public static final ModConfigSpec.DoubleValue FUSE_CANCEL = d("cancelChance", "합체 중 맞으면 합체가 멈출 확률", 0.25, 0, 1);
    public static final ModConfigSpec.ConfigValue<java.util.List<? extends String>> FUSE_TYPES = B.comment("합체하는 감염 인간 계열 몹 (엔티티 id)")
            .defineList("types", java.util.List.of("encroach:infected_human", "encroach:splitface", "encroach:headless", "encroach:infected_crawler"), o -> o instanceof String);
    static { B.pop(); }

    public static final ModConfigSpec.BooleanValue DEBUG_HITBOX = B.comment("타격 틱에 판정 상자를 입자로 그림").define("debug_attack_hitbox", false);

    public static final ModConfigSpec SPEC = B.build();
    private TsuchikorobiConfig() {}
}
