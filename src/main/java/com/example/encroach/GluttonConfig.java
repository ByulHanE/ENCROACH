package com.example.encroach;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * config/encroach-glutton.toml — 지키닌키(corpse_glutton, 구 탐식자, 별명 '시체 청소부').
 * 모든 시체(동족까지)를 먹고 자라는 굶주린 귀신. 네 발 원숭이 질주 · 덮치기 · 벽 넘기 · 벽 타기로 먹잇감을 놓치지 않음. 시간은 모두 틱(20틱 = 1초). 게임을 끄고 파일을 고치면 반영된다.
 * 공격 판정 위치(앞·위·반경)는 모델 동작에서 잰 값이 기본값.
 */
public final class GluttonConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    // ---------- 기본 능력치 ----------
    static { B.comment("기본 능력치 (먹이 스택 0)").push("stats"); }
    public static final ModConfigSpec.DoubleValue HEALTH = B.comment("체력").defineInRange("health", 34.0, 1.0, 10000.0);
    public static final ModConfigSpec.DoubleValue DAMAGE = B.comment("공격력 속성. 실제 피해는 아래 공격별 값 × 성장 배율").defineInRange("attackDamage", 5.0, 0.0, 1000.0);
    public static final ModConfigSpec.DoubleValue SPEED = B.comment("이동 속도 (좀비 0.23)").defineInRange("speed", 0.27, 0.01, 2.0);
    public static final ModConfigSpec.DoubleValue ARMOR = B.comment("방어").defineInRange("armor", 2.0, 0.0, 30.0);
    public static final ModConfigSpec.DoubleValue FOLLOW = B.comment("추적 거리(블록)").defineInRange("trackRange", 48.0, 2.0, 128.0);
    static { B.pop(); }

    // ---------- 원숭이 걸음 · 발견 비명 · 질주 ----------
    static { B.comment("원숭이처럼 네 발로 움직임: 평소엔 느리게 어슬렁, 적을 발견하면 비명을 지르고 네 발로 질주").push("movement"); }
    public static final ModConfigSpec.DoubleValue IDLE_MULT = B.comment("대상이 없을 때 이동 속도 배율 (speed × 이 값)").defineInRange("idleSpeedMult", 0.6, 0.05, 2.0);
    public static final ModConfigSpec.DoubleValue RUN_SPEED = B.comment("적을 쫓아 질주하는 실제 속도 (도망치는 시민 약 0.40 → 따라잡도록 더 빠르게)").defineInRange("runSpeed", 0.46, 0.05, 2.0);
    public static final ModConfigSpec.DoubleValue RUN_STOP = B.comment("대상과 이 거리 안이면 질주를 멈추고 일어서서 공격").defineInRange("runStopDistance", 3.0, 0.5, 16.0);
    public static final ModConfigSpec.IntValue SCREAM_TICKS = B.comment("발견 비명 동작(틱): 멈춰 서서 상체를 일으키고 팔을 벌리며 비명").defineInRange("screamTicks", 20, 0, 200);
    public static final ModConfigSpec.IntValue SCREAM_COOLDOWN = B.comment("발견 비명 최소 간격(틱)").defineInRange("screamCooldown", 300, 0, 72000);
    public static final ModConfigSpec.DoubleValue SCREAM_ALERT = B.comment("비명이 들리는 반경 — 안의 다른 감염체도 같은 대상을 노림 (0 = 끔)").defineInRange("screamAlertRadius", 12.0, 0.0, 64.0);
    static { B.pop(); }

    // ---------- 시체 냄새 · 먹기 ----------
    static { B.comment("시체 냄새 · 먹기").push("eating"); }
    public static final ModConfigSpec.DoubleValue SCENT_RADIUS = B.comment("시체 냄새를 맡는 반경(블록, 벽 너머도 — 개의 코)").defineInRange("smellRadius", 32.0, 1.0, 96.0);
    public static final ModConfigSpec.DoubleValue CRAWL_BONUS = B.comment("시체 냄새를 쫓아 네 발로 기어갈 때 속도 증가 (0.3 = +30%)").defineInRange("crawlSpeedBonus", 0.3, 0.0, 5.0);
    public static final ModConfigSpec.IntValue CORPSE_MAX_AGE = B.comment("이보다 오래된 시체는 먹지 않음(틱). 0 = 제한 없음 — 지키닌키는 모든 시체(감염체·다른 탐식자·뼈만 남은 것 포함)를 먹음").defineInRange("corpseMaxAgeTicks", 0, 0, 72000);
    public static final ModConfigSpec.DoubleValue INFECTED_CORPSE = B.comment("감염체가 죽을 때 시체를 남길 확률 (지키닌키 먹이, 재탄생은 안 됨). 원래 시체를 남기는 몹·보스는 제외").defineInRange("infectedCorpseChance", 0.35, 0.0, 1.0);
    public static final ModConfigSpec.IntValue EAT_TICKS = B.comment("먹는 데 걸리는 시간(틱). 동작은 이 길이에 맞춰 늘거나 줄어듦 (기본 160 = 8초)").defineInRange("eatTicks", 160, 40, 1200);
    public static final ModConfigSpec.DoubleValue BITE_HEAL = B.comment("한 입 뜯을 때마다 회복 (4입)").defineInRange("biteHeal", 3.0, 0.0, 1000.0);
    public static final ModConfigSpec.DoubleValue EAT_DAMAGE_MULT = B.comment("먹는 동안 받는 피해 배율").defineInRange("eatDamageTakenMult", 1.3, 0.0, 10.0);
    public static final ModConfigSpec.DoubleValue INTERRUPT_DAMAGE = B.comment("한 번에 이 이상 맞으면 먹기를 멈춤").defineInRange("interruptDamage", 6.0, 0.0, 1000.0);
    public static final ModConfigSpec.DoubleValue COMBAT_EAT_HEALTH = B.comment("싸우는 중 체력이 이 비율 이하면 대상을 버리고 가까운 시체로 감 (0.5 = 50%)").defineInRange("combatEatHealth", 0.5, 0.0, 1.0);
    public static final ModConfigSpec.IntValue RAGE_TICKS = B.comment("먹다가 끊기면 분노 지속(틱)").defineInRange("rageTicks", 100, 0, 6000);
    public static final ModConfigSpec.DoubleValue RAGE_MULT = B.comment("분노 중 다음 공격 피해 배율").defineInRange("rageDamageMult", 1.5, 1.0, 10.0);
    public static final ModConfigSpec.BooleanValue SNAP_TO_DEATH = B.comment("근처에서 무언가 죽으면 고개를 홱 돌림").define("snapToDeath", true);
    static { B.pop(); }

    // ---------- 성장 ----------
    static { B.comment("성장: 시체 하나 = 1단계 (영구). 다 차면 시체를 무시하고 먹잇감만 쫓음").push("growth"); }
    public static final ModConfigSpec.IntValue STACK_MAX = B.comment("최대 단계 (시체 수)").defineInRange("maxCorpses", 10, 0, 50);
    public static final ModConfigSpec.DoubleValue STACK_HEALTH = B.comment("단계당 최대 체력 + (기본 34 × 3.6% = 1.224 → 10구 +36%)").defineInRange("healthPerStack", 1.224, 0.0, 1000.0);
    public static final ModConfigSpec.DoubleValue STACK_DAMAGE = B.comment("단계당 모든 공격 피해 배율 + (0.012 → 10구 +12%)").defineInRange("damageMultPerStack", 0.012, 0.0, 10.0);
    public static final ModConfigSpec.DoubleValue STACK_SIZE = B.comment("단계당 크기 + (0.02 → 10구 +20%, 히트박스도 커짐)").defineInRange("sizePerStack", 0.02, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue STACK_SLOW = B.comment("단계당 이동 속도 - (0 = 커져도 빠름)").defineInRange("slowPerStack", 0.0, 0.0, 0.9);
    public static final ModConfigSpec.BooleanValue VOMIT_CONSUMES = B.comment("토하기가 1단계를 소모함 (기본 끔 — 성장은 영구)").define("vomitConsumesStack", false);
    static { B.pop(); }

    // ---------- 추적 · 덮치기 · 벽 ----------
    static { B.comment("놓치지 않는 추적: 덮치기(질주 끝) · 벽 넘기 · 벽 타기 · 벽에서 떨어지며 덮치기").push("hunt"); }
    public static final ModConfigSpec.IntValue LOST_TICKS = B.comment("대상이 추적 거리 밖에 이만큼(틱) 있어야 포기 (그 전엔 냄새로 방향을 알고 쫓음)").defineInRange("giveUpTicks", 3600, 20, 720000);
    public static final ModConfigSpec.DoubleValue POUNCE_MIN = B.comment("덮치기: 질주 중 대상이 이 거리 이상").defineInRange("pounceMinRange", 3.0, 0.5, 16.0);
    public static final ModConfigSpec.DoubleValue POUNCE_MAX = B.comment("덮치기: 이 거리 이하").defineInRange("pounceMaxRange", 6.0, 1.0, 32.0);
    public static final ModConfigSpec.IntValue POUNCE_COOLDOWN = B.comment("덮치기 재사용 대기(틱)").defineInRange("pounceCooldown", 100, 1, 72000);
    public static final ModConfigSpec.DoubleValue POUNCE_DAMAGE = B.comment("덮치기 피해 (14틱, × 성장 배율)").defineInRange("pounceDamage", 7.0, 0.0, 1000.0);
    public static final ModConfigSpec.DoubleValue POUNCE_SPEED = B.comment("덮치기 도약: 앞으로").defineInRange("pounceLeap", 0.9, 0.0, 4.0);
    public static final ModConfigSpec.DoubleValue POUNCE_LIFT = B.comment("덮치기 도약: 위로").defineInRange("pounceLift", 0.42, 0.0, 2.0);
    public static final ModConfigSpec.DoubleValue POUNCE_RADIUS = B.comment("덮치기 판정 반경 (중심 앞 1.1 · 위 0.6)").defineInRange("pounceRadius", 1.1, 0.1, 8.0);
    public static final ModConfigSpec.IntValue KNOCKDOWN_TICKS = B.comment("덮치기·벽 덮치기 넘어뜨림(구속 III, 틱)").defineInRange("knockdownTicks", 30, 0, 600);
    public static final ModConfigSpec.DoubleValue POUNCE_INFECT = B.comment("덮치기 균사 침투 확률").defineInRange("pounceInfectChance", 0.2, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue DROP_DAMAGE = B.comment("벽에서 떨어지며 덮치기 피해 (10틱)").defineInRange("wallDropDamage", 8.0, 0.0, 1000.0);
    public static final ModConfigSpec.DoubleValue DROP_BELOW = B.comment("벽 덮치기: 대상이 이만큼 아래 안").defineInRange("wallDropBelow", 3.0, 0.5, 16.0);
    public static final ModConfigSpec.DoubleValue DROP_SIDE = B.comment("벽 덮치기: 대상이 옆으로 이만큼 안").defineInRange("wallDropSide", 2.0, 0.5, 16.0);
    public static final ModConfigSpec.DoubleValue CLIMB_SPEED = B.comment("벽 타기 속도 (위로)").defineInRange("climbSpeed", 0.3, 0.05, 2.0);
    public static final ModConfigSpec.IntValue STUCK_TICKS = B.comment("길이 막힌 채 이만큼(틱) 지나면 벽을 넘거나 탐").defineInRange("stuckTicks", 20, 1, 600);
    public static final ModConfigSpec.BooleanValue DEBUG_HITBOX = B.comment("타격 틱에 판정 상자를 입자로 그림 (확인용)").define("debug_attack_hitbox", false);
    static { B.pop(); }

    // ---------- 공격 ----------
    static { B.comment("공격 (예비 동작 → 판정, 판정 상자 높이는 중심 아래 0.5 ~ 위 1.8). 위치는 새 모델 동작에서 잰 값. chance = 쓸 수 있을 때 고를 확률").push("attacks_v2"); }
    public static final ModConfigSpec.BooleanValue TELEGRAPH = B.comment("예비 동작 동안 바닥에 공격 범위 표시").define("showAttackRange", true);
    public static final ModConfigSpec.DoubleValue CLAW_DAMAGE = B.comment("할퀴기 연타: 한 대 피해 (오른손 8틱, 왼손 19틱)").defineInRange("clawDamage", 4.0, 0.0, 1000.0);
    public static final ModConfigSpec.DoubleValue CLAW_INFECT = B.comment("할퀴기 한 대마다 균사 침투 확률").defineInRange("clawInfectChance", 0.2, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue CLAW_RANGE = B.comment("할퀴기를 시작하는 거리").defineInRange("clawRange", 2.0, 0.5, 8.0);
    public static final ModConfigSpec.DoubleValue CLAW_FORWARD = B.comment("할퀴기 판정 중심: 앞(블록)").defineInRange("clawForward", 1.5, 0.0, 8.0);
    public static final ModConfigSpec.DoubleValue CLAW_UP = B.comment("할퀴기 판정 중심: 높이").defineInRange("clawUp", 0.95, 0.0, 8.0);
    public static final ModConfigSpec.DoubleValue CLAW_SIDE = B.comment("할퀴기 판정 중심: 옆(블록, 오른손은 오른쪽 · 왼손은 왼쪽)").defineInRange("clawSide", 0.48, 0.0, 4.0);
    public static final ModConfigSpec.DoubleValue CLAW_RADIUS = B.comment("할퀴기 판정 반경").defineInRange("clawRadius", 0.85, 0.1, 8.0);
    public static final ModConfigSpec.IntValue CLAW_COOLDOWN = B.comment("할퀴기 재사용 대기(틱)").defineInRange("clawCooldown", 40, 1, 60000);

    public static final ModConfigSpec.DoubleValue BITE_DAMAGE = B.comment("물기 피해 (12틱)").defineInRange("biteDamage", 6.0, 0.0, 1000.0);
    public static final ModConfigSpec.DoubleValue BITE_LIFESTEAL = B.comment("물기가 맞으면 회복").defineInRange("biteHeal", 3.0, 0.0, 1000.0);
    public static final ModConfigSpec.DoubleValue BITE_RANGE = B.comment("물기를 시작하는 거리").defineInRange("biteRange", 1.5, 0.5, 8.0);
    public static final ModConfigSpec.DoubleValue BITE_CHANCE = B.comment("물기를 고를 확률").defineInRange("biteChance", 0.5, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue BITE_FORWARD = B.comment("물기 판정 중심: 앞").defineInRange("biteForward", 1.0, 0.0, 8.0);
    public static final ModConfigSpec.DoubleValue BITE_UP = B.comment("물기 판정 중심: 높이").defineInRange("biteUp", 1.25, 0.0, 8.0);
    public static final ModConfigSpec.DoubleValue BITE_RADIUS = B.comment("물기 판정 반경").defineInRange("biteRadius", 0.85, 0.1, 8.0);
    public static final ModConfigSpec.IntValue BITE_COOLDOWN = B.comment("물기 재사용 대기(틱)").defineInRange("biteCooldown", 120, 1, 60000);

    public static final ModConfigSpec.DoubleValue MAW_DAMAGE = B.comment("배 아가리 돌진 피해 (14틱, 스택 1 이상)").defineInRange("mawDamage", 8.0, 0.0, 1000.0);
    public static final ModConfigSpec.IntValue MAW_HOLD = B.comment("배 아가리에 물리면 붙잡힘(틱, 구속 IV)").defineInRange("mawHoldTicks", 40, 0, 6000);
    public static final ModConfigSpec.IntValue MAW_SLOW_LEVEL = B.comment("붙잡힘 구속 단계 (4 = 구속 IV)").defineInRange("mawSlowLevel", 4, 1, 10);
    public static final ModConfigSpec.IntValue MAW_INFECT = B.comment("배 아가리에 물리면 오르는 균사 침투 단계").defineInRange("mawInfectStages", 1, 0, 10);
    public static final ModConfigSpec.IntValue MAW_MIN_STACK = B.comment("배 아가리를 쓰는 최소 스택").defineInRange("mawMinStack", 1, 0, 20);
    public static final ModConfigSpec.DoubleValue MAW_RANGE = B.comment("배 아가리 돌진을 시작하는 거리").defineInRange("mawRange", 1.5, 0.5, 8.0);
    public static final ModConfigSpec.DoubleValue MAW_CHANCE = B.comment("배 아가리를 고를 확률").defineInRange("mawChance", 0.6, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue MAW_FORWARD = B.comment("배 아가리 판정 중심: 앞").defineInRange("mawForward", 0.7, 0.0, 8.0);
    public static final ModConfigSpec.DoubleValue MAW_UP = B.comment("배 아가리 판정 중심: 높이").defineInRange("mawUp", 0.85, 0.0, 8.0);
    public static final ModConfigSpec.DoubleValue MAW_RADIUS = B.comment("배 아가리 판정 반경").defineInRange("mawRadius", 1.0, 0.1, 8.0);
    public static final ModConfigSpec.IntValue MAW_COOLDOWN = B.comment("배 아가리 재사용 대기(틱)").defineInRange("mawCooldown", 200, 1, 60000);

    public static final ModConfigSpec.DoubleValue VOMIT_DAMAGE = B.comment("토하기 피해 (16틱, 2단계 이상)").defineInRange("vomitDamage", 4.0, 0.0, 1000.0);
    public static final ModConfigSpec.IntValue VOMIT_NAUSEA = B.comment("토사물을 맞으면 메스꺼움(틱)").defineInRange("vomitNausea", 80, 0, 6000);
    public static final ModConfigSpec.IntValue VOMIT_PUDDLE = B.comment("고름 웅덩이가 남는 시간(틱)").defineInRange("vomitPuddleTicks", 80, 0, 6000);
    public static final ModConfigSpec.IntValue VOMIT_MIN_STACK = B.comment("토하기를 쓰는 최소 스택").defineInRange("vomitMinStack", 2, 0, 20);
    public static final ModConfigSpec.DoubleValue VOMIT_MIN = B.comment("토하기: 대상이 이 거리 이상일 때").defineInRange("vomitMinRange", 3.0, 0.0, 16.0);
    public static final ModConfigSpec.DoubleValue VOMIT_MAX = B.comment("토하기: 대상이 이 거리 이하일 때").defineInRange("vomitMaxRange", 6.0, 0.5, 32.0);
    public static final ModConfigSpec.DoubleValue VOMIT_LENGTH = B.comment("토하기 부채꼴 길이").defineInRange("vomitLength", 5.0, 0.5, 32.0);
    public static final ModConfigSpec.DoubleValue VOMIT_ANGLE = B.comment("토하기 부채꼴 반각(도)").defineInRange("vomitAngle", 30.0, 5.0, 90.0);
    public static final ModConfigSpec.DoubleValue VOMIT_CHANCE = B.comment("토하기를 고를 확률").defineInRange("vomitChance", 0.5, 0.0, 1.0);
    public static final ModConfigSpec.IntValue VOMIT_COOLDOWN = B.comment("토하기 재사용 대기(틱)").defineInRange("vomitCooldown", 240, 1, 60000);
    static { B.pop(); }

    // ---------- 사망 ----------
    static { B.comment("사망: 먹은 만큼 배가 터지며 알구더기가 나옴. 시체도 남고 다른 지키닌키도 먹음. 드롭 없음").push("death"); }
    public static final ModConfigSpec.IntValue MAGGOTS_PER_STACK = B.comment("성장 3단계마다 나오는 알구더기 수").defineInRange("maggotsPer3Stacks", 1, 0, 20);
    public static final ModConfigSpec.BooleanValue LEAVE_CORPSE = B.comment("죽으면 자기 시체를 남김").define("leaveCorpse", true);
    static { B.pop(); }

    // ---------- 스폰 ----------
    static { B.comment("자연 스폰: 밤, 동굴 입구 · 마을 근처. 주변에 시체가 많으면 더 자주").push("spawn"); }
    public static final ModConfigSpec.IntValue PHASE = B.comment("이 잠식 단계부터 나옴").defineInRange("phase", 3, 0, 10);
    public static final ModConfigSpec.DoubleValue CHANCE = B.comment("스폰 시도 성공 확률 (바이옴 가중치와 별개)").defineInRange("chance", 0.5, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue CORPSE_BONUS = B.comment("근처에 시체가 많을 때 스폰 확률 배율").defineInRange("corpseBonus", 2.0, 1.0, 20.0);
    public static final ModConfigSpec.IntValue CORPSE_COUNT = B.comment("배율이 붙는 시체 수 (이상)").defineInRange("corpseCount", 3, 1, 100);
    public static final ModConfigSpec.DoubleValue CORPSE_SEARCH = B.comment("시체를 세는 반경").defineInRange("corpseSearchRadius", 32.0, 1.0, 128.0);
    public static final ModConfigSpec.BooleanValue NIGHT_ONLY = B.comment("지상에선 밤에만 (동굴 입구 · 지하는 낮에도)").define("nightOnly", true);
    public static final ModConfigSpec.DoubleValue VILLAGE_BONUS = B.comment("마을(주민) 근처 스폰 확률 배율").defineInRange("villageBonus", 1.5, 1.0, 20.0);
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();
    private GluttonConfig() {}
}
