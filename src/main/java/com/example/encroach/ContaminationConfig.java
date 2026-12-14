package com.example.encroach;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * config/encroach-contamination.toml — 음식 오염 · 식중독 · 의약품.
 * 시간은 모두 틱(20틱 = 1초). 게임을 끄고 파일을 고치면 반영된다.
 */
public final class ContaminationConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    // ---------- 오염 ----------
    static { B.comment("음식 오염 (오염 감염체의 공격)").push("contamination"); }
    public static final ModConfigSpec.DoubleValue HIT_CHANCE = B
            .comment("오염 감염체의 공격이 맞았을 때 음식이 오염될 확률(0~1)")
            .defineInRange("hitChance", 0.25, 0.0, 1.0);
    public static final ModConfigSpec.IntValue SLOTS_MIN = B
            .comment("한 번에 오염되는 음식 칸 수(최소). 칸 안의 묶음 전체가 오염됨")
            .defineInRange("slotsMin", 1, 1, 36);
    public static final ModConfigSpec.IntValue SLOTS_MAX = B
            .comment("한 번에 오염되는 음식 칸 수(최대)")
            .defineInRange("slotsMax", 3, 1, 36);
    static { B.pop(); }

    // ---------- 담즙 짐꾼 (오염 감염체, 리워크: 감염의 보급병) ----------
    static { B.comment("담즙 짐꾼: 뼈 지게에 담즙 방광 3개를 진 오염 감염체. 담즙량(0~100)을 써서 원거리 공격, 고름 웅덩이·시체에서 보급").push("bile_porter"); }
    private static ModConfigSpec.DoubleValue d(String c, String k, double v, double lo, double hi) { return B.comment(c).defineInRange(k, v, lo, hi); }
    private static ModConfigSpec.IntValue i(String c, String k, int v, int lo, int hi) { return B.comment(c).defineInRange(k, v, lo, hi); }
    public static final ModConfigSpec.DoubleValue BP_HEALTH = d("체력", "health", 30.0, 1.0, 10000.0);
    public static final ModConfigSpec.DoubleValue BP_ATTACK = d("기본 공격력", "attack", 4.0, 0.0, 1000.0);
    public static final ModConfigSpec.DoubleValue BP_ARMOR = d("방어", "armor", 2.0, 0.0, 30.0);
    public static final ModConfigSpec.DoubleValue BP_FOLLOW = d("추적 거리(블록)", "followRange", 20.0, 1.0, 128.0);
    public static final ModConfigSpec.DoubleValue BP_SPEED = d("이동 속도: 짐을 진 상태 (좀비 0.23)", "speedLoaded", 0.20, 0.01, 2.0);
    public static final ModConfigSpec.DoubleValue BP_SPEED_BARE = d("이동 속도: 짐을 내린 뒤", "speedUnloaded", 0.30, 0.01, 2.0);
    public static final ModConfigSpec.DoubleValue BP_KB_RES = d("넉백 저항: 짐을 진 상태(0~1)", "knockbackResLoaded", 0.4, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue BP_KB_RES_BARE = d("넉백 저항: 짐을 내린 뒤(0~1)", "knockbackResUnloaded", 0.0, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue BP_TURN = d("짐을 진 상태에서 몸을 돌리는 최대 속도(도/틱)", "turnSpeedLoaded", 8.0, 1.0, 90.0);
    public static final ModConfigSpec.DoubleValue BP_TURN_BARE = d("짐을 내린 뒤 몸을 돌리는 최대 속도(도/틱)", "turnSpeedUnloaded", 20.0, 1.0, 90.0);
    public static final ModConfigSpec.BooleanValue BP_TELEGRAPH = B.comment("예비 동작 동안 바닥에 공격 범위 표시").define("showAttackRange", true);
    public static final ModConfigSpec.IntValue BILE_MAX = i("담즙량 최대 (스폰 때 가득)", "bileMax", 100, 1, 10000);
    public static final ModConfigSpec.IntValue BILE_RANGED_MIN = i("이 담즙량 미만이면 원거리 스킬을 못 쓰고 보급하러 감", "bileLow", 30, 0, 10000);
    public static final ModConfigSpec.IntValue BILE_PER_FOOD = i("음식 1칸을 오염시킬 때마다 채워지는 담즙량", "bilePerFood", 10, 0, 10000);
    public static final ModConfigSpec.DoubleValue PALM_RANGE = d("담즙 손바닥: 이 거리 안이면 씀", "palmRange", 2.0, 0.5, 8.0);
    public static final ModConfigSpec.DoubleValue PALM_DAMAGE = d("담즙 손바닥: 1타 피해", "palmDamage", 4.0, 0.0, 1000.0);
    public static final ModConfigSpec.DoubleValue PALM_FORWARD = d("담즙 손바닥: 판정 중심 앞 거리 (모델에서 잰 값)", "palmForward", 0.9, 0.0, 4.0);
    public static final ModConfigSpec.DoubleValue PALM_UP = d("담즙 손바닥: 판정 중심 높이", "palmUp", 1.1, 0.0, 4.0);
    public static final ModConfigSpec.DoubleValue PALM_RADIUS = d("담즙 손바닥: 판정 반지름", "palmRadius", 0.6, 0.1, 4.0);
    public static final ModConfigSpec.IntValue PALM_NAUSEA = i("담즙 손바닥: 메스꺼움(틱)", "palmNausea", 40, 0, 6000);
    public static final ModConfigSpec.IntValue PALM_COST = i("담즙 손바닥: 1타당 담즙 소모", "palmCost", 5, 0, 10000);
    public static final ModConfigSpec.IntValue PALM_COOLDOWN = i("담즙 손바닥: 재사용 대기(틱)", "palmCooldown", 50, 1, 60000);
    public static final ModConfigSpec.DoubleValue SPRAY_MIN = d("담즙 분사: 최소 거리", "sprayMin", 3.0, 0.0, 16.0);
    public static final ModConfigSpec.DoubleValue SPRAY_MAX = d("담즙 분사: 최대 거리(부채꼴 길이)", "sprayMax", 6.0, 1.0, 16.0);
    public static final ModConfigSpec.DoubleValue SPRAY_ANGLE = d("담즙 분사: 부채꼴 반각(도)", "sprayAngle", 30.0, 5.0, 90.0);
    public static final ModConfigSpec.DoubleValue SPRAY_DAMAGE = d("담즙 분사: 맞을 때마다 피해 (4틱마다 판정)", "sprayDamage", 1.5, 0.0, 1000.0);
    public static final ModConfigSpec.IntValue SPRAY_NAUSEA = i("담즙 분사: 메스꺼움(틱)", "sprayNausea", 80, 0, 6000);
    public static final ModConfigSpec.IntValue SPRAY_COST = i("담즙 분사: 담즙 소모", "sprayCost", 30, 0, 10000);
    public static final ModConfigSpec.IntValue SPRAY_COOLDOWN = i("담즙 분사: 재사용 대기(틱)", "sprayCooldown", 160, 1, 60000);
    public static final ModConfigSpec.DoubleValue THROW_MIN = d("방광 투척: 최소 거리", "throwMin", 6.0, 0.0, 32.0);
    public static final ModConfigSpec.DoubleValue THROW_MAX = d("방광 투척: 최대 거리", "throwMax", 14.0, 1.0, 48.0);
    public static final ModConfigSpec.DoubleValue THROW_RADIUS = d("방광 투척: 떨어진 자리 반지름", "throwRadius", 2.5, 0.5, 8.0);
    public static final ModConfigSpec.DoubleValue THROW_DAMAGE = d("방광 투척: 피해", "throwDamage", 5.0, 0.0, 1000.0);
    public static final ModConfigSpec.IntValue THROW_NAUSEA = i("방광 투척: 메스꺼움(틱)", "throwNausea", 80, 0, 6000);
    public static final ModConfigSpec.IntValue THROW_COST = i("방광 투척: 담즙 소모", "throwCost", 25, 0, 10000);
    public static final ModConfigSpec.IntValue THROW_COOLDOWN = i("방광 투척: 재사용 대기(틱)", "throwCooldown", 200, 1, 60000);
    public static final ModConfigSpec.IntValue THROW_REGROW = i("뜯어 던진 작은 방광이 다시 자라는 시간(틱)", "bladderRegrow", 400, 1, 60000);
    public static final ModConfigSpec.DoubleValue RAM_TRIGGER = d("지게 들이받기: 등 뒤 이 거리 안에 적이 있으면 씀", "ramTrigger", 2.0, 0.5, 8.0);
    public static final ModConfigSpec.IntValue RAM_SURROUND = i("지게 들이받기: 이 수 이상에게 둘러싸이면(2.5칸 안) 씀", "ramSurround", 3, 2, 50);
    public static final ModConfigSpec.DoubleValue RAM_RADIUS = d("지게 들이받기: 뒤쪽 반원 반지름", "ramRadius", 2.5, 0.5, 8.0);
    public static final ModConfigSpec.DoubleValue RAM_DAMAGE = d("지게 들이받기: 피해", "ramDamage", 5.0, 0.0, 1000.0);
    public static final ModConfigSpec.DoubleValue RAM_KNOCKBACK = d("지게 들이받기: 밀쳐내는 세기", "ramKnockback", 1.4, 0.0, 10.0);
    public static final ModConfigSpec.IntValue RAM_COOLDOWN = i("지게 들이받기: 재사용 대기(틱)", "ramCooldown", 120, 1, 60000);
    public static final ModConfigSpec.IntValue SUPPLY_TICKS = i("보급: 걸리는 시간(틱)", "supplyTicks", 100, 20, 6000);
    public static final ModConfigSpec.IntValue SUPPLY_AMOUNT = i("보급: 채워지는 담즙량", "supplyAmount", 70, 1, 10000);
    public static final ModConfigSpec.DoubleValue SUPPLY_SEARCH = d("보급: 보급원(고름 웅덩이 · 시체)을 찾는 반경", "supplySearch", 16.0, 2.0, 64.0);
    public static final ModConfigSpec.DoubleValue SUPPLY_SAFE = d("보급: 상대가 이 거리 밖이거나 없을 때만 보급하러 감", "supplySafe", 6.0, 0.0, 64.0);
    public static final ModConfigSpec.IntValue SUPPLY_CORPSE_AGE = i("보급: 이 나이(틱)보다 어린 시체만 씀", "supplyCorpseAge", 1200, 1, 100000);
    public static final ModConfigSpec.DoubleValue SUPPLY_DAMAGE_MULT = d("보급 중 받는 피해 배수", "supplyDamageMult", 1.5, 0.0, 10.0);
    public static final ModConfigSpec.DoubleValue SUPPLY_INTERRUPT = d("보급 중 한 번에 이만큼 맞으면 끊고 반격", "supplyInterrupt", 6.0, 0.0, 1000.0);
    public static final ModConfigSpec.DoubleValue DROP_HEALTH = d("짐 내리기: 체력이 이 비율 이하가 되면 (한 번)", "dropHealth", 0.35, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue DROP_RADIUS = d("짐 내리기: 방광이 터지는 반지름", "dropRadius", 3.0, 0.5, 10.0);
    public static final ModConfigSpec.DoubleValue DROP_BASE = d("짐 내리기: 피해 = 기본 + 남은 담즙량 × 계수 (최대)", "dropBase", 4.0, 0.0, 1000.0);
    public static final ModConfigSpec.DoubleValue DROP_PER_BILE = d("짐 내리기: 담즙량 1당 더해지는 피해", "dropPerBile", 0.08, 0.0, 100.0);
    public static final ModConfigSpec.DoubleValue DROP_MAX = d("짐 내리기: 피해 최대", "dropMax", 12.0, 0.0, 1000.0);
    public static final ModConfigSpec.IntValue DROP_NAUSEA = i("짐 내리기: 메스꺼움(틱)", "dropNausea", 120, 0, 6000);
    public static final ModConfigSpec.DoubleValue DROP_CONTAMINATE = d("짐 내리기: 음식 오염 확률 (이때만)", "dropContaminateChance", 0.5, 0.0, 1.0);
    public static final ModConfigSpec.IntValue PACK_DECOR_TICKS = i("내려놓은 지게가 남아 있는 시간(틱)", "packDecorTicks", 600, 20, 72000);
    public static final ModConfigSpec.DoubleValue CLAW_RANGE = d("맨손 연타: 이 거리 안이면 씀", "clawRange", 2.0, 0.5, 8.0);
    public static final ModConfigSpec.DoubleValue CLAW_DAMAGE = d("맨손 연타: 1타 피해", "clawDamage", 3.0, 0.0, 1000.0);
    public static final ModConfigSpec.DoubleValue CLAW_INFECT = d("맨손 연타: 마지막 타에 균사 침투 확률", "clawInfect", 0.2, 0.0, 1.0);
    public static final ModConfigSpec.IntValue CLAW_COOLDOWN = i("맨손 연타: 재사용 대기(틱)", "clawCooldown", 40, 1, 60000);
    public static final ModConfigSpec.DoubleValue PUDDLE_SPRAY_R = d("웅덩이 반지름: 분사", "puddleSprayRadius", 1.5, 0.5, 8.0);
    public static final ModConfigSpec.IntValue PUDDLE_SPRAY_T = i("웅덩이 시간(틱): 분사", "puddleSprayTicks", 100, 0, 6000);
    public static final ModConfigSpec.DoubleValue PUDDLE_THROW_R = d("웅덩이 반지름: 방광 투척", "puddleThrowRadius", 2.5, 0.5, 8.0);
    public static final ModConfigSpec.IntValue PUDDLE_THROW_T = i("웅덩이 시간(틱): 방광 투척", "puddleThrowTicks", 120, 0, 6000);
    public static final ModConfigSpec.DoubleValue PUDDLE_DROP_R = d("웅덩이 반지름: 짐 내리기", "puddleDropRadius", 3.0, 0.5, 8.0);
    public static final ModConfigSpec.IntValue PUDDLE_DROP_T = i("웅덩이 시간(틱): 짐 내리기", "puddleDropTicks", 160, 0, 6000);
    public static final ModConfigSpec.DoubleValue PUDDLE_DEATH_R = d("웅덩이 반지름: 사망 (방광이 터짐)", "puddleDeathRadius", 2.0, 0.5, 8.0);
    public static final ModConfigSpec.IntValue PUDDLE_DEATH_T = i("웅덩이 시간(틱): 사망", "puddleDeathTicks", 120, 0, 6000);
    public static final ModConfigSpec.DoubleValue PUDDLE_LEAK_R = d("웅덩이 반지름: 방광에 맞아 샐 때", "puddleLeakRadius", 1.0, 0.3, 8.0);
    public static final ModConfigSpec.IntValue PUDDLE_LEAK_T = i("웅덩이 시간(틱): 방광에 맞아 샐 때", "puddleLeakTicks", 40, 0, 6000);
    public static final ModConfigSpec.DoubleValue PUDDLE_CHANCE = d("웅덩이 위에 선 플레이어 음식 오염 확률 (2초마다)", "puddleContaminateChance", 0.10, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue DEATH_CONTAMINATE = d("사망 때 방광이 터지며 근처 플레이어 음식 오염 확률", "deathContaminateChance", 0.10, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue SPAWN_CHANCE = d("자연 스폰 기본 확률 (스폰 시도 중)", "spawnChance", 0.35, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue SPAWN_VILLAGE = d("마을 · 농장 · 상자 근처 스폰 배수", "spawnFoodBonus", 2.5, 1.0, 20.0);
    public static final ModConfigSpec.DoubleValue SPAWN_PUS = d("고름 웅덩이 근처 스폰 배수", "spawnPusBonus", 2.0, 1.0, 20.0);
    static { B.pop(); }

    // ---------- 식중독 ----------
    static { B.comment("식중독 (오염된 음식을 먹었을 때). 치료하지 않으면 단계가 오름. 우유로는 풀리지 않음").push("food_poisoning"); }
    public static final ModConfigSpec.IntValue STAGE2_AT = B
            .comment("2단계(탈수·쇠약)가 시작되는 때: 먹은 뒤 틱. 2400 = 2분")
            .defineInRange("stage2At", 2400, 20, 10_000_000);
    public static final ModConfigSpec.IntValue STAGE3_AT = B
            .comment("3단계(고열)가 시작되는 때: 먹은 뒤 틱. 6000 = 5분")
            .defineInRange("stage3At", 6000, 20, 10_000_000);
    public static final ModConfigSpec.IntValue STAGE4_AT = B
            .comment("4단계(감염 진행)가 시작되는 때: 먹은 뒤 틱. 12000 = 10분")
            .defineInRange("stage4At", 12000, 20, 10_000_000);
    public static final ModConfigSpec.DoubleValue FOOD_FACTOR = B
            .comment("1단계 동안 음식으로 차는 배고픔·포만감 비율 (0.5 = 절반만 참)")
            .defineInRange("foodFactor", 0.5, 0.0, 1.0);
    public static final ModConfigSpec.IntValue NAUSEA_EVERY = B
            .comment("1단계 메스꺼움(화면 울렁임)이 찾아오는 간격(틱)")
            .defineInRange("nauseaEvery", 600, 20, 1_000_000);
    public static final ModConfigSpec.IntValue NAUSEA_TICKS = B
            .comment("메스꺼움 한 번의 길이(틱)")
            .defineInRange("nauseaTicks", 140, 0, 1_000_000);
    public static final ModConfigSpec.DoubleValue STAGE2_EXHAUSTION = B
            .comment("2단계: 1초마다 더해지는 허기(exhaustion). 4.0 = 배고픔 반 칸")
            .defineInRange("stage2Exhaustion", 0.12, 0.0, 40.0);
    public static final ModConfigSpec.IntValue FEVER_EVERY = B
            .comment("3단계 이상: 독 피해가 들어오는 간격(틱)")
            .defineInRange("feverEvery", 100, 10, 1_000_000);
    public static final ModConfigSpec.DoubleValue FEVER_DAMAGE = B
            .comment("3단계 이상: 독 피해 한 번의 양 (체력 1 = 하트 반 칸). 체력 1 아래로는 깎지 않음")
            .defineInRange("feverDamage", 1.0, 0.0, 100.0);
    public static final ModConfigSpec.IntValue INFECT_EVERY = B
            .comment("4단계: 감염 판정 간격(틱). 1200 = 1분")
            .defineInRange("infectEvery", 1200, 20, 10_000_000);
    public static final ModConfigSpec.DoubleValue INFECT_CHANCE = B
            .comment("4단계: 판정 한 번에 감염될 확률(0~1). 성공할 때마다 균사 침투 1단계가 쌓임")
            .defineInRange("infectChance", 0.15, 0.0, 1.0);
    static { B.pop(); }

    // ---------- 의약품 ----------
    static { B.comment("의약품").push("medicine"); }
    public static final ModConfigSpec.IntValue FIRST_AID_MAX_STAGE = B
            .comment("상비약품(구급약)이 고칠 수 있는 가장 높은 단계")
            .defineInRange("firstAidMaxStage", 2, 1, 4);
    public static final ModConfigSpec.IntValue DETOX_IMMUNE_TICKS = B
            .comment("해독 주사를 맞은 뒤 오염 음식을 먹어도 식중독에 걸리지 않는 시간(틱). 3600 = 3분")
            .defineInRange("detoxImmuneTicks", 3600, 0, 10_000_000);
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();
    private ContaminationConfig() {}
}
