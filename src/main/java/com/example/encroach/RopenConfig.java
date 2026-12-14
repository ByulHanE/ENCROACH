package com.example.encroach;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * config/encroach-ropen.toml — 로펜(ropen): 감염 팬텀의 진화형. 하늘에서 맴돌다 5가지 공격.
 * 시간은 틱(20틱 = 1초). 공격 판정 자리(앞·위·오른쪽, 몸 중심 기준 칸)는 모델 애니메이션에서 잰 값이 기본값.
 */
public final class RopenConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    private static ModConfigSpec.DoubleValue d(String k, String c, double v, double lo, double hi) { return B.comment(c).defineInRange(k, v, lo, hi); }
    private static ModConfigSpec.IntValue i(String k, String c, int v, int lo, int hi) { return B.comment(c).defineInRange(k, v, lo, hi); }

    static { B.comment("기본 능력치").push("stats"); }
    public static final ModConfigSpec.DoubleValue HEALTH = d("health", "체력", 70, 1, 10000);
    public static final ModConfigSpec.DoubleValue ARMOR = d("armor", "방어", 4, 0, 30);
    public static final ModConfigSpec.DoubleValue SPEED = d("flySpeed", "맴돌 때 비행 속도 (칸/틱, 감염 팬텀 × 1.3 정도)", 0.42, 0.05, 3);
    public static final ModConfigSpec.DoubleValue DETECT = d("detectRange", "대상 찾는 거리", 48, 8, 128);
    public static final ModConfigSpec.IntValue HIDE_LEAVE = i("hiddenLeaveTicks", "대상이 지붕 아래 이만큼 숨어 있으면 날아가 버림", 600, 20, 72000);
    public static final ModConfigSpec.IntValue PATTERN_GAP = i("patternGap", "공격과 공격 사이 맴도는 시간(틱)", 50, 0, 1200);
    static { B.pop(); }

    static { B.comment("① 급강하 갈퀴 · ② 낚아채기").push("dive"); }
    public static final ModConfigSpec.DoubleValue DIVE_SPEED = d("diveSpeed", "급강하 속도 (칸/틱)", 1.6, 0.2, 5);
    public static final ModConfigSpec.DoubleValue RAKE_DAMAGE = d("rakeDamage", "갈퀴 피해", 9, 0, 1000);
    public static final ModConfigSpec.IntValue RAKE_SLOW = i("rakeSlowTicks", "출혈 대신 구속 I 시간(틱)", 60, 0, 6000);
    public static final ModConfigSpec.IntValue RAKE_COOLDOWN = i("rakeCooldown", "급강하 재사용(틱)", 120, 1, 72000);
    public static final ModConfigSpec.DoubleValue RAKE_HAND_RADIUS = d("rakeHandRadius", "두 손끝 판정 반지름", 0.9, 0.1, 8);
    public static final ModConfigSpec.DoubleValue RAKE_MID_RADIUS = d("rakeMidRadius", "가운데 판정 반지름", 1.2, 0.1, 8);
    public static final ModConfigSpec.IntValue GRAB_COOLDOWN = i("grabCooldown", "낚아채기 재사용(틱)", 360, 1, 72000);
    public static final ModConfigSpec.IntValue GRAB_TICKS = i("grabTicks", "붙잡고 끌고 올라가는 시간(틱)", 60, 10, 600);
    public static final ModConfigSpec.DoubleValue GRAB_RISE = d("grabRise", "끌고 올라가는 높이(칸)", 20, 2, 100);
    public static final ModConfigSpec.DoubleValue GRAB_BITE = d("grabBite", "잡힌 동안 물기 피해 (1초마다)", 2, 0, 1000);
    public static final ModConfigSpec.DoubleValue GRAB_BREAK = d("grabBreak", "한 번에 이만큼 이상 맞으면 놓침", 5, 0, 1000);
    static { B.pop(); }

    static { B.comment("③ 포자 폭격").push("bomb"); }
    public static final ModConfigSpec.IntValue BOMB_COOLDOWN = i("cooldown", "재사용(틱)", 280, 1, 72000);
    public static final ModConfigSpec.DoubleValue BOMB_DAMAGE = d("damage", "덩어리 직격 피해", 4, 0, 1000);
    public static final ModConfigSpec.DoubleValue CLOUD_RADIUS = d("cloudRadius", "포자 구름 반경", 2.5, 0.5, 16);
    public static final ModConfigSpec.IntValue CLOUD_TICKS = i("cloudTicks", "포자 구름 유지(틱)", 120, 1, 6000);
    public static final ModConfigSpec.DoubleValue CLOUD_INFECT = d("cloudInfect", "구름 안 1초마다 균사 침투 확률", 0.25, 0, 1);
    public static final ModConfigSpec.IntValue CLOUD_BLIND = i("cloudBlindTicks", "구름 안 실명 시간(틱)", 40, 0, 6000);
    static { B.pop(); }

    static { B.comment("④ 날개 돌풍").push("gust"); }
    public static final ModConfigSpec.IntValue GUST_COOLDOWN = i("cooldown", "재사용(틱)", 240, 1, 72000);
    public static final ModConfigSpec.DoubleValue GUST_DAMAGE = d("damage", "피해", 3, 0, 1000);
    public static final ModConfigSpec.DoubleValue GUST_KNOCK = d("knockback", "넉백 세기", 2.0, 0, 10);
    public static final ModConfigSpec.DoubleValue GUST_RANGE = d("range", "부채꼴 길이(칸)", 10, 1, 32);
    public static final ModConfigSpec.DoubleValue GUST_ANGLE = d("angle", "부채꼴 좌우 각도(°)", 35, 1, 90);
    public static final ModConfigSpec.BooleanValue GUST_TORCHES = B.comment("돌풍에 횃불·촛불이 꺼짐").define("blowOutTorches", true);
    static { B.pop(); }

    static { B.comment("⑤ 꼬리 독침").push("sting"); }
    public static final ModConfigSpec.IntValue STING_COOLDOWN = i("cooldown", "재사용(틱)", 100, 1, 72000);
    public static final ModConfigSpec.DoubleValue STING_DAMAGE = d("damage", "피해", 7, 0, 1000);
    public static final ModConfigSpec.IntValue STING_POISON = i("poisonTicks", "독 II 시간(틱)", 80, 0, 6000);
    public static final ModConfigSpec.DoubleValue STING_INFECT = d("infect", "균사 침투 확률", 0.3, 0, 1);
    public static final ModConfigSpec.DoubleValue STING_RADIUS = d("radius", "판정 반지름", 1.1, 0.1, 8);
    static { B.pop(); }

    static { B.comment("등 포자 주머니 (따로 맞출 수 있음)").push("sacs"); }
    public static final ModConfigSpec.DoubleValue SAC_HEALTH = d("health", "주머니 하나 체력", 8, 1, 1000);
    public static final ModConfigSpec.DoubleValue SAC_BURST = d("burstDamage", "터질 때 본체 피해", 10, 0, 1000);
    static { B.pop(); }

    static { B.comment("진화 · 스폰").push("spawn"); }
    public static final ModConfigSpec.IntValue EVOLVE_KILLS = i("evolveKills", "감염 팬텀이 이만큼 사냥(낚아채기 포함)하면 로펜으로 진화", 3, 1, 100);
    public static final ModConfigSpec.DoubleValue EVOLVE_REDMOON = d("evolveRedMoonChance", "잠식 4단계 이상 붉은 달 밤에 감염 팬텀이 진화할 확률", 0.3, 0, 1);
    public static final ModConfigSpec.IntValue SPAWN_PHASE = i("phase", "자연 스폰 · 붉은 달 진화가 시작되는 잠식 단계", 4, 0, 10);
    static { B.pop(); }

    static { B.comment("확인용").push("debug"); }
    public static final ModConfigSpec.BooleanValue DEBUG_HITBOX = B.comment("타격 틱에 판정 상자를 입자로 그림").define("debug_attack_hitbox", false);
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();
    private RopenConfig() {}
}
