package com.example.encroach;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * config/encroach-mother.toml — 군체의 어머니(리워크) + 잠식 종양.
 * 시간은 모두 틱(20틱 = 1초). 게임을 끄고 파일을 고치면 반영된다. 공격 판정 위치는 모델 동작에서 잰 값이 기본값.
 */
public final class MotherConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    private static ModConfigSpec.DoubleValue d(String key, String c, double v, double lo, double hi) { return B.comment(c).defineInRange(key, v, lo, hi); }
    private static ModConfigSpec.IntValue i(String key, String c, int v, int lo, int hi) { return B.comment(c).defineInRange(key, v, lo, hi); }

    // ---------- 기본 ----------
    static { B.comment("기본 능력치").push("stats"); }
    public static final ModConfigSpec.DoubleValue HEALTH = d("health", "체력", 600, 1, 100000);
    public static final ModConfigSpec.DoubleValue DAMAGE = d("attackDamage", "공격력 (A 앞손 내려찍기 피해)", 14, 0, 1000);
    public static final ModConfigSpec.DoubleValue ARMOR = d("armor", "방어", 10, 0, 30);
    public static final ModConfigSpec.DoubleValue FOLLOW = d("followRange", "추적 거리", 40, 4, 128);
    static { B.pop(); }

    // ---------- 감염 지대 ----------
    static { B.comment("감염 지대 규칙: 위에서는 빠르고 재생, 밖에서는 느리고 재생 없음").push("zone"); }
    public static final ModConfigSpec.DoubleValue SPEED_ON = d("speedOnZone", "감염 지대 위 이동 속도", 0.24, 0.01, 2);
    public static final ModConfigSpec.DoubleValue SPEED_OFF = d("speedOffZone", "감염 지대 밖 이동 속도 (절뚝임, 3페이즈부터는 안 느려짐)", 0.12, 0.01, 2);
    public static final ModConfigSpec.DoubleValue REGEN = d("regenPerSecond", "감염 지대 위 초당 재생", 1.0, 0, 100);
    public static final ModConfigSpec.IntValue LEASH = i("leashOutside", "1~2페이즈: 감염 지대 밖으로 이 칸 이상 나가지 않음", 3, 0, 64);
    public static final ModConfigSpec.IntValue SPREAD = i("spreadRadius", "둥지 한가운데 둘레를 천천히 감염 지대로 (반경)", 10, 0, 64);
    static { B.pop(); }

    // ---------- 지휘 오라 ----------
    static { B.comment("지휘 오라 (상시): 주변 감염체 신속·힘, 그녀의 적을 우선 공격").push("aura"); }
    public static final ModConfigSpec.DoubleValue AURA_RADIUS = d("radius", "오라 반경", 24, 0, 128);
    public static final ModConfigSpec.IntValue AURA_SPEED = i("speedLevel", "신속 단계 (1 = I, 2페이즈부터 +1)", 1, 0, 5);
    public static final ModConfigSpec.IntValue AURA_STRENGTH = i("strengthLevel", "힘 단계", 1, 0, 5);
    public static final ModConfigSpec.IntValue CRY_INTERVAL = i("spotCryInterval", "상대를 발견했을 때 망토를 펼치고 우는 최소 간격(틱)", 600, 20, 72000);
    static { B.pop(); }

    // ---------- 공격 ----------
    // v4 네 발 짐승: 타격 틱·타격점은 ColonyMotherAnimations 에서 잰 값. 판정 상자 = 타격점 기준 가로 반지름, 세로 아래 0.5 ~ 위 1.8칸
    static { B.comment("공격 A~D (v4: 예비 동작 → 타격 틱에만 판정, 대상당 한 타에 한 번)").push("attacks_v4"); }
    public static final ModConfigSpec.BooleanValue TELEGRAPH = B.comment("예비 동작 동안 바닥에 공격 범위 표시").define("showAttackRange", true);
    public static final ModConfigSpec.BooleanValue DEBUG_HITBOX = B.comment("타격 틱에 판정 상자를 입자로 그림 (확인용)").define("debug_attack_hitbox", false);
    public static final ModConfigSpec.DoubleValue A_RANGE = d("clawStart", "A 앞손 내려찍기: 시작 거리 (몸 중심끼리, 가로)", 2.7, 0.5, 16);
    public static final ModConfigSpec.DoubleValue A_ANGLE = d("clawWarnAngle", "A 예비 표시 부채꼴 반각(도)", 40, 5, 180);
    public static final ModConfigSpec.DoubleValue A_WARN_LEN = d("clawWarnLength", "A 예비 표시 길이", 3.0, 0.5, 16);
    public static final ModConfigSpec.DoubleValue A_SIDE = d("clawHitRight", "A 타격점 옆 (쓰는 앞손 쪽, 가운뎃손가락 끝)", 0.57, 0, 8);
    public static final ModConfigSpec.DoubleValue A_UP = d("clawHitUp", "A 타격점 높이", 0.11, -2, 8);
    public static final ModConfigSpec.DoubleValue A_FORWARD = d("clawHitForward", "A 타격점 앞", 2.26, 0, 16);
    public static final ModConfigSpec.DoubleValue A_RADIUS = d("clawRadius", "A 판정 반지름", 1.0, 0.1, 16);
    public static final ModConfigSpec.IntValue A_INFECT = i("clawInfect", "A 균사 침투 단계 (피해 = 공격력 속성, 모성 분노 반영)", 1, 0, 10);
    public static final ModConfigSpec.IntValue A_COOLDOWN = i("clawCooldown", "A 재사용 대기", 80, 1, 72000);
    public static final ModConfigSpec.IntValue A_SECOND = i("clawSecondStart", "A 2연타(3페이즈·모성 분노): 첫 동작 시작 뒤 두 번째 앞손을 드는 틱 (타격 간격 12틱 이상)", 18, 12, 40);
    public static final ModConfigSpec.DoubleValue B_DAMAGE = d("sweepDamage", "B 몸통·꼬리 휩쓸기 피해", 10, 0, 1000);
    public static final ModConfigSpec.DoubleValue B_START = d("sweepStart", "B 시작 거리", 2.5, 0.5, 16);
    public static final ModConfigSpec.DoubleValue B_RADIUS = d("sweepRadius", "B 원형 판정 반지름 (꼬리 끝 2.0 + 여유)", 3.0, 0.5, 16);
    public static final ModConfigSpec.DoubleValue B_KNOCK = d("sweepKnockback", "B 밀쳐내기 세기", 1.8, 0, 10);
    public static final ModConfigSpec.IntValue B_CROWD = i("sweepCrowd", "B: 3칸 안 상대가 이 수 이상이면 씀 (뒤에서 맞아도 씀)", 2, 1, 20);
    public static final ModConfigSpec.IntValue B_COOLDOWN = i("sweepCooldown", "B 재사용 대기", 160, 1, 72000);
    public static final ModConfigSpec.DoubleValue C_DAMAGE = d("quillDamage", "C 뼈 바늘 한 발 피해", 5, 0, 1000);
    public static final ModConfigSpec.IntValue C_POISON = i("quillPoison", "C 독(틱)", 40, 0, 6000);
    public static final ModConfigSpec.IntValue C_COUNT = i("quillCount", "C 한 번에 바늘 수", 6, 1, 40);
    public static final ModConfigSpec.DoubleValue C_SPREAD = d("quillSpread", "C 부채꼴 반각(도)", 20, 0, 90);
    public static final ModConfigSpec.DoubleValue C_MIN = d("quillMinRange", "C 최소 거리", 6, 0, 64);
    public static final ModConfigSpec.DoubleValue C_MAX = d("quillMaxRange", "C 최대 거리", 24, 1, 128);
    public static final ModConfigSpec.DoubleValue C_SPEED = d("quillSpeed", "C 바늘 속도", 1.3, 0.1, 8);
    public static final ModConfigSpec.IntValue C_COOLDOWN = i("quillCooldown", "C 재사용 대기", 100, 1, 72000);
    public static final ModConfigSpec.DoubleValue D_DAMAGE = d("stabDamage", "D 주입 침 피해", 8, 0, 1000);
    public static final ModConfigSpec.IntValue D_INFECT = i("stabInfect", "D 균사 침투 단계", 2, 0, 10);
    public static final ModConfigSpec.IntValue D_NAUSEA = i("stabNausea", "D 메스꺼움(틱)", 80, 0, 6000);
    public static final ModConfigSpec.DoubleValue D_MIN = d("stabMinRange", "D 최소 거리", 4, 0, 64);
    public static final ModConfigSpec.DoubleValue D_MAX = d("stabMaxRange", "D 최대 거리 (시작)", 6.5, 1, 64);
    public static final ModConfigSpec.DoubleValue D_REACH = d("stabReach", "D 침 선분 끝 (몸 중심에서 앞으로)", 7, 1, 32);
    public static final ModConfigSpec.DoubleValue D_RADIUS = d("stabRadius", "D 침 끝 반지름", 0.5, 0.1, 8);
    public static final ModConfigSpec.IntValue D_COOLDOWN = i("stabCooldown", "D 재사용 대기", 180, 1, 72000);
    static { B.pop(); }

    // ---------- 모성 본능 ----------
    static { B.comment("모성 본능: 새끼(태그 encroach:colony_brood · 둥지의 알)를 해치면 보복·분노, 위험한 새끼는 몸으로 감싸 줌").push("maternal"); }
    public static final ModConfigSpec.DoubleValue BROOD_RANGE = d("broodWatchRange", "이 거리 안 새끼가 맞으면 그 공격자를 최우선 표적으로 (지대 밖까지 쫓아감)", 32, 1, 128);
    public static final ModConfigSpec.IntValue RETALIATE_TICKS = i("retaliateTicks", "보복 표적을 쫓는 최대 시간(틱)", 1200, 20, 72000);
    public static final ModConfigSpec.DoubleValue RAGE_RADIUS = d("rageRadius", "이 반경 안에서 새끼가 죽거나 알이 부서지면 모성 분노 1스택", 24, 1, 128);
    public static final ModConfigSpec.IntValue RAGE_MAX = i("rageMax", "모성 분노 최대 스택 (다 차면 포효 + 주변 새끼 무료 치유)", 5, 1, 20);
    public static final ModConfigSpec.IntValue RAGE_TICKS = i("rageTicks", "모성 분노 유지(틱, 쌓일 때마다 갱신)", 600, 20, 72000);
    public static final ModConfigSpec.DoubleValue RAGE_ATTACK = d("rageAttackPerStack", "스택당 공격력 +비율", 0.10, 0, 5);
    public static final ModConfigSpec.DoubleValue RAGE_SPEED = d("rageSpeedPerStack", "스택당 이동 속도 +비율", 0.05, 0, 5);
    public static final ModConfigSpec.IntValue RAGE_P3_MIN = i("phase3MinRage", "3페이즈부터 고정되는 최소 스택", 3, 0, 20);
    public static final ModConfigSpec.DoubleValue PROTECT_BELOW = d("protectBelow", "감싸기: 체력이 이 비율 이하인 새끼", 0.3, 0, 1);
    public static final ModConfigSpec.DoubleValue PROTECT_RANGE = d("protectRange", "감싸기: 이 거리 안 새끼", 5, 0.5, 32);
    public static final ModConfigSpec.IntValue PROTECT_TICKS = i("protectTicks", "감싸기 시간(틱, 그동안 새끼 무적 · 어머니가 대신 맞음)", 40, 1, 600);
    public static final ModConfigSpec.IntValue PROTECT_COOLDOWN = i("protectCooldown", "감싸기 재사용 대기", 300, 1, 72000);
    public static final ModConfigSpec.IntValue GRUDGE_EGGS = i("grudgeEggs", "알을 이 개수 이상 부순 플레이어에게 원한 표식", 3, 1, 100);
    public static final ModConfigSpec.IntValue GRUDGE_TICKS = i("grudgeTicks", "원한 표식 시간(틱) — 어머니가 끝까지 추적, 다른 감염체도 우선 노림", 6000, 20, 720000);
    public static final ModConfigSpec.IntValue NUZZLE_INTERVAL = i("nuzzleInterval", "대기 중 등의 새끼에 코끝을 대는 간격(틱)", 200, 20, 72000);
    public static final ModConfigSpec.DoubleValue WOMB = d("wombMult", "알주머니에 맞은 피해 배율 (맞을 때마다 모성 분노 1스택, 산란 주입 중엔 layWombDamageMult 를 곱함)", 1.2, 0, 10);
    static { B.pop(); }

    // ---------- 군체 관리 ----------
    static { B.comment("군체 관리 능력").push("colony"); }
    public static final ModConfigSpec.DoubleValue HEAL_RANGE = d("healRange", "치유 주입: 이 반경 안 감염체", 12, 0, 64);
    public static final ModConfigSpec.DoubleValue HEAL_BELOW = d("healBelow", "치유 주입: 체력이 이 비율 이하일 때", 0.5, 0, 1);
    public static final ModConfigSpec.DoubleValue HEAL_AMOUNT = d("healAmount", "치유 주입: 최대 체력의 이 비율 즉시 회복", 0.5, 0, 1);
    public static final ModConfigSpec.IntValue HEAL_REGEN = i("healRegenTicks", "치유 주입 뒤 재생(틱)", 100, 0, 6000);
    public static final ModConfigSpec.IntValue HEAL_TIME = i("healTime", "치유 주입 시간(틱, 제자리 고정)", 40, 1, 600);
    public static final ModConfigSpec.IntValue HEAL_COOLDOWN = i("healCooldown", "치유 주입 재사용 대기", 240, 1, 72000);
    public static final ModConfigSpec.IntValue LAY_TIME = i("layTime", "산란 주입 시간(틱)", 30, 1, 600);
    public static final ModConfigSpec.IntValue LAY_HATCH = i("layHatchTicks", "산란 주입 뒤 알이 부화하기까지(틱)", 300, 1, 72000);
    public static final ModConfigSpec.IntValue LAY_COOLDOWN = i("layCooldown", "산란 주입 재사용 대기", 500, 1, 72000);
    public static final ModConfigSpec.DoubleValue LAY_TAIL_MULT = d("layWombDamageMult", "산란 주입 중 알주머니 받는 피해 배율", 2.0, 0, 10);
    public static final ModConfigSpec.IntValue EGGS = i("nestEggs", "둥지에 알이 이보다 적으면 새 알을 낳음", 4, 0, 40);
    public static final ModConfigSpec.IntValue TUMOR_MAX = i("tumorMax", "잠식 종양 최대 수", 6, 0, 40);
    public static final ModConfigSpec.IntValue TUMOR_COOLDOWN = i("tumorCooldown", "종양 심기 재사용 대기", 400, 1, 72000);
    public static final ModConfigSpec.IntValue REVIVE_COOLDOWN = i("reviveCooldown", "재탄생 재사용 대기", 400, 1, 72000);
    public static final ModConfigSpec.DoubleValue REVIVE_RADIUS = d("reviveRadius", "재탄생: 시체를 찾는 반경", 24, 1, 64);
    public static final ModConfigSpec.IntValue REVIVE_HIT_LOSS = i("reviveHitLoss", "재탄생 중 시체가 맞으면 줄어드는 진행도(틱)", 30, 0, 600);
    static { B.pop(); }

    // ---------- 잠식 종양 ----------
    static { B.comment("잠식 종양 (어머니 부속 오브젝트)").push("tumor"); }
    public static final ModConfigSpec.DoubleValue TUMOR_HEALTH = d("health", "체력", 20, 1, 1000);
    public static final ModConfigSpec.IntValue TUMOR_RADIUS = i("zoneRadius", "감염 지대로 바꾸고 유지하는 반경", 9, 0, 32);
    public static final ModConfigSpec.IntValue TUMOR_PUDDLE = i("puddleTicks", "터지면 남는 고름 웅덩이(틱)", 80, 0, 6000);
    static { B.pop(); }

    // ---------- 페이즈 ----------
    static { B.comment("페이즈 (체력 비율 경계)").push("phases"); }
    public static final ModConfigSpec.DoubleValue P2 = d("phase2At", "2페이즈 (소집) 시작 체력 비율", 0.75, 0, 1);
    public static final ModConfigSpec.DoubleValue P3 = d("phase3At", "3페이즈 (분노한 어미)", 0.5, 0, 1);
    public static final ModConfigSpec.DoubleValue P4 = d("phase4At", "4페이즈 (최후의 군체)", 0.25, 0, 1);
    public static final ModConfigSpec.DoubleValue SHOCK_DAMAGE = d("shockwaveDamage", "전환 충격파 피해", 6, 0, 1000);
    public static final ModConfigSpec.DoubleValue SHOCK_RADIUS = d("shockwaveRadius", "전환 충격파 반경", 8, 0, 64);
    public static final ModConfigSpec.IntValue SHIFT_SHARDS = i("shiftShards", "전환 때 떨어지는 군체 핵 조각", 3, 0, 64);
    public static final ModConfigSpec.IntValue SHIFT_MAGGOTS = i("shiftMaggots", "전환 때 쏟아내는 알구더기", 4, 0, 64);
    public static final ModConfigSpec.IntValue BURROW_COOLDOWN = i("burrowCooldown", "2페이즈~: 종양 잠행 재사용 대기", 300, 1, 72000);
    public static final ModConfigSpec.DoubleValue BURROW_DAMAGE = d("burrowDamage", "종양에서 솟아오를 때 주변 피해", 10, 0, 1000);
    public static final ModConfigSpec.DoubleValue BURROW_RADIUS = d("burrowRadius", "솟아오를 때 피해 반경", 3, 0, 32);
    public static final ModConfigSpec.IntValue P3_MAGGOT_INTERVAL = i("phase3MaggotInterval", "3페이즈: 알구더기를 떨어뜨리는 간격(틱)", 200, 1, 72000);
    public static final ModConfigSpec.IntValue P3_MAGGOTS = i("phase3Maggots", "3페이즈: 한 번에 떨어뜨리는 알구더기", 2, 0, 20);
    public static final ModConfigSpec.DoubleValue P4_HEAL_PER_TUMOR = d("phase4HealPerTumor", "4페이즈: 살아 있는 종양 하나당 초당 회복", 2, 0, 100);
    public static final ModConfigSpec.IntValue P4_ROOT_INTERVAL = i("phase4RootInterval", "4페이즈: 플레이어 발밑 뿌리 간격(틱)", 160, 1, 72000);
    public static final ModConfigSpec.DoubleValue P4_ROOT_DAMAGE = d("phase4RootDamage", "뿌리 피해", 10, 0, 1000);
    public static final ModConfigSpec.DoubleValue RESIST = d("finalResist", "4페이즈: 정화탄이 아니면 받는 피해 배율 (TaCZ 있을 때)", 0.05, 0, 1);
    public static final ModConfigSpec.DoubleValue TUBE_HEALTH = d("tubeHealth", "탯줄 관 하나 체력", 40, 1, 1000);
    public static final ModConfigSpec.IntValue TUBE_STAGGER = i("tubeStaggerTicks", "관 2개 이상 끊기면 경직(틱)", 100, 0, 6000);
    public static final ModConfigSpec.DoubleValue TUBE_VULN = d("tubeCutDamageMult", "관 2개 이상 끊긴 뒤 받는 피해 배율", 1.5, 1, 10);
    static { B.pop(); }

    // ---------- 타격 부위 ----------
    static { B.comment("타격 부위 피해 배율").push("hitzones"); }
    public static final ModConfigSpec.DoubleValue HEAD_OPEN = d("headOpenMult", "머리: 부름·포효 중 턱이 벌어져 있을 때", 1.5, 0, 10);
    public static final ModConfigSpec.DoubleValue HEART = d("heartMult", "몸통: 3페이즈부터 앞에서 심장에 맞을 때", 1.5, 0, 10);
    public static final ModConfigSpec.DoubleValue TAIL = d("tailMult", "꼬리", 1.0, 0, 10);
    static { B.pop(); }

    // ---------- 사망 ----------
    static { B.comment("사망 뒤").push("death"); }
    public static final ModConfigSpec.IntValue SHRINK_TICKS = i("zoneShrinkTicks", "둥지 감염 지대가 줄어드는 시간(틱)", 1200, 1, 72000);
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();
    private MotherConfig() {}
}
