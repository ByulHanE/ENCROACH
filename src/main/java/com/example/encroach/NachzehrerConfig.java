package com.example.encroach;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * config/encroach-nachzehrer.toml — 나흐체러(nachzehrer): 죽은 광부 시체 속에 든 기생체. 감염체 탐지(측정기 레이더·개수)에 절대 잡히지 않음.
 * 시간은 틱(20틱 = 1초). 공격 판정 자리(오른쪽·위·앞, 블록)는 모델 애니메이션에서 잰 값이 기본값.
 */
public final class NachzehrerConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    static { B.comment("기본 능력치").push("stats"); }
    public static final ModConfigSpec.DoubleValue HEALTH = B.comment("체력").defineInRange("health", 34.0, 1.0, 10000.0);
    public static final ModConfigSpec.DoubleValue ATTACK = B.comment("공격력 속성 (실제 피해는 공격별 값)").defineInRange("attack", 6.0, 0.0, 1000.0);
    public static final ModConfigSpec.DoubleValue ARMOR = B.comment("방어").defineInRange("armor", 2.0, 0.0, 30.0);
    public static final ModConfigSpec.DoubleValue SPEED_WALK = B.comment("걷기 속도").defineInRange("speedWalk", 0.26, 0.01, 2.0);
    public static final ModConfigSpec.DoubleValue SPEED_CHASE = B.comment("추격 속도").defineInRange("speedChase", 0.34, 0.01, 2.0);
    public static final ModConfigSpec.DoubleValue SPEED_CLIMB = B.comment("벽 타기 속도 (위로)").defineInRange("speedClimb", 0.2, 0.01, 2.0);
    public static final ModConfigSpec.DoubleValue CORPSE_DAMAGE_MULT = B.comment("시체(몸통·머리·팔다리)에 맞은 피해 배율").defineInRange("corpseDamageMult", 0.7, 0.0, 10.0);
    public static final ModConfigSpec.DoubleValue EYE_DAMAGE_MULT = B.comment("등의 눈(아가리가 열렸을 때만)에 맞은 피해 배율").defineInRange("eyeDamageMult", 2.0, 0.0, 10.0);
    public static final ModConfigSpec.DoubleValue FEIGN_REGEN = B.comment("시체 흉내 중 초당 회복").defineInRange("feignRegen", 1.0, 0.0, 100.0);
    static { B.pop(); }

    static { B.comment("스폰").push("spawn"); }
    public static final ModConfigSpec.IntValue SPAWN_PHASE = B.comment("이 잠식 단계부터 등장").defineInRange("phase", 3, 0, 10);
    public static final ModConfigSpec.IntValue SPAWN_MAX_Y = B.comment("이 높이보다 아래에서만 등장").defineInRange("maxY", 50, -64, 320);
    public static final ModConfigSpec.IntValue SPAWN_MAX_NEAR = B.comment("반경 48칸 안 최대 수").defineInRange("maxNear", 2, 1, 64);
    public static final ModConfigSpec.DoubleValue DEATHSITE_CHANCE = B.comment("플레이어·주민이 동굴(지하)에서 죽으면 그 근처에 시체 흉내로 나타날 확률").defineInRange("deathsiteChance", 0.10, 0.0, 1.0);
    static { B.pop(); }

    static { B.comment("깨어남 · 숨기 · 빛").push("wake"); }
    public static final ModConfigSpec.DoubleValue WAKE_RADIUS = B.comment("플레이어가 이 거리 안에 오면 깨어남").defineInRange("radius", 4.0, 0.5, 32.0);
    public static final ModConfigSpec.IntValue WAKE_STARE = B.comment("플레이어가 시체를 바라본 채 이만큼(틱) 지나면 깨어남").defineInRange("stareTicks", 120, 1, 6000);
    public static final ModConfigSpec.DoubleValue HIDE_DISTANCE = B.comment("대상이 이보다 멀어지면 숨으러 감").defineInRange("hideDistance", 24.0, 4.0, 128.0);
    public static final ModConfigSpec.IntValue HIDE_NO_HIT = B.comment("이만큼(틱) 동안 한 번도 못 때리면 숨으러 감").defineInRange("hideNoHitTicks", 400, 20, 72000);
    public static final ModConfigSpec.IntValue LIGHT_LIMIT = B.comment("이 밝기 이상인 곳으로는 쫓아가지 않고 가장자리에서 기다림").defineInRange("lightLimit", 8, 1, 16);
    static { B.pop(); }

    static { B.comment("공격 (예비 동작 → 타격 틱에만 판정). 판정 상자 = 타격점 기준 반지름, 높이는 아래 0.5 ~ 위 1.8").push("attacks"); }
    public static final ModConfigSpec.BooleanValue TELEGRAPH = B.comment("예비 동작 동안 바닥에 공격 범위 표시").define("showAttackRange", true);
    public static final ModConfigSpec.BooleanValue DEBUG_HITBOX = B.comment("타격 틱에 판정 상자를 입자로 그림 (확인용)").define("debug_attack_hitbox", false);
    public static final ModConfigSpec.DoubleValue A_START = B.comment("A 솟구쳐 찌르기: 시작 거리").defineInRange("aStart", 2.4, 0.5, 16.0);
    public static final ModConfigSpec.DoubleValue A_DAMAGE = B.comment("A 피해").defineInRange("aDamage", 8.0, 0.0, 1000.0);
    public static final ModConfigSpec.IntValue A_INFECT = B.comment("A 균사 침투 단계").defineInRange("aInfect", 1, 0, 10);
    public static final ModConfigSpec.IntValue A_SLOW = B.comment("A 구속 II 시간(틱)").defineInRange("aSlowTicks", 40, 0, 6000);
    public static final ModConfigSpec.DoubleValue A_RADIUS = B.comment("A 판정 반지름 (두 앞다리 끝 각각)").defineInRange("aRadius", 0.8, 0.1, 8.0);
    public static final ModConfigSpec.IntValue A_COOLDOWN = B.comment("A 재사용 대기(틱)").defineInRange("aCooldown", 160, 1, 72000);
    public static final ModConfigSpec.DoubleValue B_START = B.comment("B 다리 찌르기 2연타: 시작 거리").defineInRange("bStart", 2.6, 0.5, 16.0);
    public static final ModConfigSpec.DoubleValue B_DAMAGE = B.comment("B 1타 피해").defineInRange("bDamage", 5.0, 0.0, 1000.0);
    public static final ModConfigSpec.DoubleValue B_RADIUS = B.comment("B 판정 반지름").defineInRange("bRadius", 0.7, 0.1, 8.0);
    public static final ModConfigSpec.IntValue B_COOLDOWN = B.comment("B 재사용 대기(틱)").defineInRange("bCooldown", 50, 1, 72000);
    public static final ModConfigSpec.DoubleValue C_START = B.comment("C 등 아가리 물기: 시작 거리").defineInRange("cStart", 1.3, 0.2, 16.0);
    public static final ModConfigSpec.DoubleValue C_DAMAGE = B.comment("C 1타 피해").defineInRange("cDamage", 7.0, 0.0, 1000.0);
    public static final ModConfigSpec.DoubleValue C_RADIUS = B.comment("C 판정 반지름").defineInRange("cRadius", 1.5, 0.1, 8.0);
    public static final ModConfigSpec.IntValue C_HOLD = B.comment("C 붙잡기(틱)").defineInRange("cHoldTicks", 20, 0, 600);
    public static final ModConfigSpec.IntValue C_COOLDOWN = B.comment("C 재사용 대기(틱)").defineInRange("cCooldown", 120, 1, 72000);
    static { B.pop(); }

    static { B.comment("탐지기").push("detector"); }
    public static final ModConfigSpec.BooleanValue DETECTOR_STATIC = B.comment("나흐체러 8칸 안에서는 측정기 레이더의 다른 감염체 표시가 지직거림 (나흐체러 자신은 끝까지 안 보임)").define("detector_static", true);
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();
    private NachzehrerConfig() {}
}
