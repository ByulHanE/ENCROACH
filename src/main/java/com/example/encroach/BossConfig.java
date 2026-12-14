package com.example.encroach;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * config/encroach-boss.toml — 그라프비트니르 (땅속을 기어다니는 연가시형 지상 보스, 예전 이름 그라프비트니르). 시간은 틱(20틱 = 1초), 거리는 블록.
 * 체력·속도는 보스가 새로 생길 때 적용됨. (예전 촉수형 보스 설정은 쓰지 않음 — 파일을 지우면 새 기본값으로 다시 만들어짐)
 */
public final class BossConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    private static ModConfigSpec.DoubleValue d(String n, String c, double v, double lo, double hi) { return B.comment(c).defineInRange(n, v, lo, hi); }
    private static ModConfigSpec.IntValue i(String n, String c, int v, int lo, int hi) { return B.comment(c).defineInRange(n, v, lo, hi); }
    private static ModConfigSpec.BooleanValue b(String n, String c, boolean v) { return B.comment(c).define(n, v); }

    static { B.comment("그라프비트니르 — 기본").push("giant_parasite"); }
    public static final ModConfigSpec.DoubleValue HEALTH = d("health", "체력", 600, 1, 100000);
    public static final ModConfigSpec.DoubleValue SPEED = d("speed", "땅 위 기어가는 속도", 0.2, 0.01, 2);
    public static final ModConfigSpec.DoubleValue UNDER_SPEED = d("underSpeed", "땅속 추적 속도 배율", 1.6, 0.1, 10);
    public static final ModConfigSpec.DoubleValue ARMOR = d("armor", "방어력", 6, 0, 30);
    public static final ModConfigSpec.DoubleValue MOUTH_MULT = d("mouthWeakMult", "입이 벌어져 있을 때 머리를 맞히면 피해 배율", 1.5, 1, 100);
    public static final ModConfigSpec.IntValue CORPSE_TICKS = i("corpseTicks", "사망 모션 뒤 사체가 남는 시간", 200, 0, 12000);
    public static final ModConfigSpec.BooleanValue TELEGRAPH = b("showAttackRange", "공격 예비 동작 동안 바닥에 공격 범위 표시 (빨간 가루)", true);
    public static final ModConfigSpec.BooleanValue BREAK_BLOCKS = b("breakBlocks", "공격이 블록을 부수는지 (기본 꺼짐. 켜면 솟구침·내리치기가 부서지기 쉬운 블록만 부숨)", false);
    static { B.pop(); }

    static { B.comment("개미지옥 함정: 상대가 없으면 땅속에 숨어 함정을 팜. 함정 안의 생물은 가운데로 미끄러져 내려감").push("trap"); }
    public static final ModConfigSpec.BooleanValue TRAP_ENABLED = b("enabled", "함정을 파는지", true);
    public static final ModConfigSpec.DoubleValue TRAP_RADIUS = d("radius", "함정 반경", 6, 2, 24);
    public static final ModConfigSpec.DoubleValue TRAP_PULL = d("pull", "가운데로 끌어당기는 힘 (틱당, 가운데에 가까울수록 셈)", 0.06, 0, 1);
    public static final ModConfigSpec.DoubleValue TRAP_LURE_RADIUS = d("lureRadius", "이 반경 안의 동물을 함정 쪽으로 꾀어 들임", 16, 0, 64);
    public static final ModConfigSpec.IntValue TRAP_IDLE = i("idleBeforeTrap", "상대가 없을 때 이만큼 지나면 함정을 팜", 200, 20, 60000);
    public static final ModConfigSpec.DoubleValue TRAP_BITE_DAMAGE = d("biteDamage", "함정 가운데에서 솟아 물 때 피해", 12, 0, 1000);
    static { B.pop(); }

    static { B.comment("공격 1 혓바닥: 주둥이를 오므렸다 쩍 벌리며 혀가 튀어나감 (모델에서 잰 혀 끝: 앞 8.3칸)").push("tongue"); }
    public static final ModConfigSpec.DoubleValue TONGUE_RANGE = d("range", "혀 사거리 (몸 중심부터)", 8.0, 2, 32);
    public static final ModConfigSpec.DoubleValue TONGUE_DAMAGE = d("damage", "혀 피해", 7, 0, 1000);
    public static final ModConfigSpec.DoubleValue LEECH_CHANCE = d("leechChance", "맞으면 흡혈이 걸릴 확률", 0.4, 0, 1);
    public static final ModConfigSpec.IntValue LEECH_TICKS = i("leechTicks", "흡혈 시간", 80, 1, 6000);
    public static final ModConfigSpec.DoubleValue LEECH_DAMAGE = d("leechDamage", "흡혈 피해 (0.5초마다)", 1, 0, 1000);
    public static final ModConfigSpec.DoubleValue LEECH_HEAL = d("leechHealMult", "흡혈로 보스가 회복하는 비율 (피해 × 이 값)", 1.5, 0, 100);
    public static final ModConfigSpec.IntValue TONGUE_COOLDOWN = i("cooldown", "혓바닥 쿨타임", 70, 1, 60000);
    static { B.pop(); }

    static { B.comment("공격 2 땅속 추적 기습: 받은 피해가 쌓이면 땅속으로 숨어 상대를 쫓아가 발밑에서 솟구침").push("burrow"); }
    public static final ModConfigSpec.DoubleValue BURROW_AT_DAMAGE = d("damageToBurrow", "이만큼 피해를 받으면 땅속으로", 60, 1, 100000);
    public static final ModConfigSpec.IntValue BURROW_CHASE = i("chaseTicks", "땅속에서 쫓는 최대 시간", 100, 10, 6000);
    public static final ModConfigSpec.IntValue BURROW_WARN = i("warnTicks", "솟구치기 전 발밑 균열 경고", 16, 1, 200);
    public static final ModConfigSpec.DoubleValue ERUPT_DAMAGE = d("eruptDamage", "솟구칠 때 피해 (반경 2.5)", 14, 0, 1000);
    public static final ModConfigSpec.DoubleValue CRASH_DAMAGE = d("crashDamage", "이어서 앞으로 덮칠 때 피해 (앞 3.8칸, 반경 2)", 8, 0, 1000);
    public static final ModConfigSpec.DoubleValue GRAB_CHANCE = d("grabChance", "덮친 상대를 입으로 물어 올려 흔들어 던질 확률", 0.4, 0, 1);
    static { B.pop(); }

    static { B.comment("물어 흔들어 던지기 (공격 2·3의 추가 동작)").push("grab"); }
    public static final ModConfigSpec.DoubleValue GRAB_DAMAGE = d("shakeDamage", "흔드는 동안 피해 (0.5초마다)", 2, 0, 1000);
    public static final ModConfigSpec.DoubleValue THROW_DAMAGE = d("throwDamage", "던질 때 피해", 4, 0, 1000);
    public static final ModConfigSpec.DoubleValue THROW_SPEED = d("throwSpeed", "던지는 세기", 1.6, 0, 6);
    public static final ModConfigSpec.IntValue GRAB_RELEASE_HITS = i("releaseHits", "물린 동안 머리를 이만큼 때리면 놓침", 3, 1, 100);
    static { B.pop(); }

    static { B.comment("공격 3 물기: 입을 크게 벌렸다 빠르고 크게 닫음 (모델에서 잰 턱 끝: 앞 3.9칸)").push("bite"); }
    public static final ModConfigSpec.DoubleValue BITE_RANGE = d("range", "물기 시작 거리", 4.6, 1, 16);
    public static final ModConfigSpec.DoubleValue BITE_DAMAGE = d("damage", "물기 피해 (앞 3.6칸, 반경 1.7)", 11, 0, 1000);
    public static final ModConfigSpec.DoubleValue BITE_GRAB_CHANCE = d("grabChance", "물린 상대를 물어 올려 흔들어 던질 확률", 0.25, 0, 1);
    public static final ModConfigSpec.IntValue BITE_COOLDOWN = i("cooldown", "물기 쿨타임", 50, 1, 60000);
    static { B.pop(); }

    static { B.comment("공격 4 털 털기: 받은 피해가 쌓이면 젖은 개가 물을 털듯 머리부터 꼬리까지 몸을 격렬하게 비틀며 털을 양옆으로 흩뿌림").push("bristles"); }
    public static final ModConfigSpec.DoubleValue HAIR_AT_DAMAGE = d("damageToSpin", "이만큼 피해를 받으면 털 털기", 90, 1, 100000);
    public static final ModConfigSpec.IntValue HAIR_COUNT = i("count", "한 번에 쏘는 털 수", 48, 1, 400);
    public static final ModConfigSpec.DoubleValue HAIR_DAMAGE = d("damage", "털 한 가닥 피해", 2, 0, 1000);
    public static final ModConfigSpec.IntValue HAIR_POISON_MIN = i("poisonMin", "털에 맞으면 독 + 가시털 박힘 (최소 틱)", 60, 0, 6000);
    public static final ModConfigSpec.IntValue HAIR_POISON_MAX = i("poisonMax", "독 + 가시털 박힘 (최대 틱)", 80, 0, 6000);
    public static final ModConfigSpec.DoubleValue LARVA_CHANCE = d("larvaChance", "땅에 떨어진 털이 가시털 유충으로 깨어날 확률", 0.12, 0, 1);
    public static final ModConfigSpec.IntValue LARVA_MAX = i("larvaMax", "보스 근처(32칸) 유충 최대 수", 8, 0, 100);
    static { B.pop(); }

    static { B.comment("2페이즈: 체력이 이 비율 아래로 내려가면 한 번 — 하늘을 보며 비명 → 앞뒤좌우로 머리를 마구 내리침 (땅 흔들림)").push("phase2"); }
    public static final ModConfigSpec.DoubleValue PHASE2_AT = d("healthRatio", "2페이즈가 시작되는 체력 비율", 0.5, 0, 1);
    public static final ModConfigSpec.IntValue SLAM_COUNT_MIN = i("slamsMin", "머리 내리치기 최소 횟수", 4, 1, 20);
    public static final ModConfigSpec.IntValue SLAM_COUNT_MAX = i("slamsMax", "머리 내리치기 최대 횟수", 6, 1, 20);
    public static final ModConfigSpec.DoubleValue SLAM_DAMAGE = d("slamDamage", "머리 내리치기 피해 (반경 3)", 10, 0, 1000);
    public static final ModConfigSpec.DoubleValue SLAM_RADIUS = d("slamRadius", "머리 내리치기 반경", 3, 0.5, 16);
    public static final ModConfigSpec.DoubleValue SHAKE_RADIUS = d("shakeRadius", "땅 흔들림이 닿는 반경", 16, 0, 64);
    public static final ModConfigSpec.DoubleValue PHASE2_SPEED = d("speedMult", "2페이즈 이동 속도 배율", 1.25, 1, 10);
    public static final ModConfigSpec.IntValue LEAP_COOLDOWN = i("leapCooldown", "추가 공격 1 솟구쳐 털기 쿨타임", 360, 1, 60000);
    public static final ModConfigSpec.DoubleValue LEAP_POWER = d("leapPower", "솟구치는 높이 (속도)", 1.5, 0.2, 5);
    public static final ModConfigSpec.IntValue ACID_COOLDOWN = i("acidCooldown", "추가 공격 2 산성 분비물 쿨타임", 220, 1, 60000);
    public static final ModConfigSpec.IntValue ACID_GLOBS = i("acidGlobs", "산성 덩어리 수", 5, 1, 40);
    public static final ModConfigSpec.DoubleValue ACID_DAMAGE = d("acidDamage", "산성 덩어리 직격 피해", 6, 0, 1000);
    public static final ModConfigSpec.DoubleValue PUDDLE_DAMAGE = d("puddleDamage", "산성 웅덩이 피해 (1초마다)", 1.5, 0, 1000);
    public static final ModConfigSpec.IntValue PUDDLE_TICKS = i("puddleTicks", "산성 웅덩이가 남는 시간", 160, 1, 6000);
    public static final ModConfigSpec.IntValue ACID_BURN_TICKS = i("acidBurnTicks", "웅덩이를 밟으면 산성 화상 시간", 100, 0, 6000);
    static { B.pop(); }

    static { B.comment("등장").push("spawn"); }
    public static final ModConfigSpec.DoubleValue RED_MOON_CHANCE = d("redMoonChance", "레드 문 밤에 자연 스폰 후보 자리에서 실제로 나올 확률 (낮게)", 0.01, 0, 1);
    static { B.pop(); }

    static { B.comment("가시털 유충 (보스의 털이 땅에서 깨어난 작은 기생충)").push("bristle_larva"); }
    public static final ModConfigSpec.DoubleValue LARVA_HEALTH = d("health", "체력", 6, 1, 1000);
    public static final ModConfigSpec.DoubleValue LARVA_DAMAGE = d("damage", "물기 피해", 2, 0, 1000);
    public static final ModConfigSpec.DoubleValue LARVA_SPEED = d("speed", "이동 속도", 0.3, 0.01, 2);
    public static final ModConfigSpec.IntValue LARVA_LIFE = i("lifeTicks", "이 시간이 지나면 말라 죽음 (0 = 안 죽음)", 1200, 0, 1000000);
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();
    private BossConfig() {}
}
