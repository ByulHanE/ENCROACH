package com.example.encroach;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * config/encroach-pig.toml — 토르크 트리아스(infected_pig): 진흙 갑옷을 두른 거대한 감염 멧돼지 (중급 엘리트 · 돌격병).
 * 시간은 틱(20틱 = 1초)이라고 적힌 것 말고는 초. 판정 자리는 모델 애니메이션에서 잰 값(토르크트리아스_검수.md).
 */
public final class PigConfig {
    private PigConfig() {}
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    private static ModConfigSpec.DoubleValue d(String k, String c, double v, double lo, double hi) { return B.comment(c).defineInRange(k, v, lo, hi); }
    private static ModConfigSpec.IntValue i(String k, String c, int v, int lo, int hi) { return B.comment(c).defineInRange(k, v, lo, hi); }

    static { B.comment("기본 능력치").push("stats"); }
    public static final ModConfigSpec.DoubleValue HEALTH = d("health", "체력", 60, 1, 2000);
    public static final ModConfigSpec.DoubleValue ARMOR = d("armor", "방어", 5, 0, 30);
    public static final ModConfigSpec.DoubleValue DAMAGE = d("attackDamage", "엄니 들이받기 · 돌진 피해", 9, 0, 200);
    public static final ModConfigSpec.DoubleValue SPEED = d("speed", "걷기 속도", 0.22, 0.01, 2);
    public static final ModConfigSpec.DoubleValue CHARGE_SPEED = d("chargeSpeed", "돌진 속도(칸/틱)", 0.40, 0.05, 2);
    public static final ModConfigSpec.DoubleValue KNOCKBACK = d("knockbackResistance", "넉백 저항", 0.8, 0, 1);
    public static final ModConfigSpec.DoubleValue WEAK = d("weakMultiplier", "약점(위에서 등 틈 · 찢긴 왼쪽 옆구리) 피해 배율", 1.5, 1, 10);
    public static final ModConfigSpec.IntValue SPAWN_PHASE = i("spawnPhase", "잠식 몇 단계부터 자연 스폰", 2, 0, 10);
    static { B.pop(); }

    static { B.comment("감각 — 코로 사는 괴수").push("senses"); }
    public static final ModConfigSpec.DoubleValue SMELL = d("smellRadius", "냄새로 대상을 찾는 거리(벽 너머도)", 16, 0, 64);
    public static final ModConfigSpec.DoubleValue BLOOD = d("bloodSmellRadius", "체력 50% 이하(피 흘리는) 대상 냄새 거리 — 먼저 노림", 32, 0, 96);
    public static final ModConfigSpec.IntValue TRAIL = i("scentTrailSeconds", "냄새 발자국이 남는 시간(초) — 물을 건너면 끊김", 60, 0, 600);
    public static final ModConfigSpec.DoubleValue HEARING = d("hearingRadius", "발소리를 듣는 거리 (웅크리면 절반)", 12, 0, 64);
    public static final ModConfigSpec.DoubleValue SIGHT = d("sightRadius", "시야(칸, 약함)", 8, 1, 64);
    static { B.pop(); }

    static { B.comment("기술 (판정 틱 · 지점은 애니메이션 고정)").push("moves"); }
    public static final ModConfigSpec.DoubleValue GORE_RANGE = d("goreRange", "① 엄니 들이받기 거리 (머리 앞 1.5 + 반경 0.9)", 2.2, 0.5, 6);
    public static final ModConfigSpec.DoubleValue GORE_LAUNCH = d("goreLaunch", "① 띄우기 세기 (0.5 ≈ 2칸)", 0.55, 0, 3);
    public static final ModConfigSpec.IntValue GORE_CD = i("goreCooldown", "① 재사용(틱)", 30, 0, 2400);
    public static final ModConfigSpec.DoubleValue CHARGE_DIST = d("chargeDistance", "② 갈아엎기 돌진 거리(칸)", 6, 2, 24);
    public static final ModConfigSpec.DoubleValue CHARGE_KNOCK = d("chargeKnockback", "② 돌진 넉백 세기", 1.6, 0, 6);
    public static final ModConfigSpec.IntValue CHARGE_DOWN = i("chargeDownTicks", "② 돌진에 맞으면 넘어짐(틱) — 이때 짓밟기④", 10, 0, 200);
    public static final ModConfigSpec.IntValue CHARGE_CD = i("chargeCooldown", "② 돌진 재사용(틱) — 분노 폭주 중 80", 140, 0, 6000);
    public static final ModConfigSpec.DoubleValue SWEEP_DMG = d("sweepDamage", "③ 엄니 휘두르기 피해", 7, 0, 200);
    public static final ModConfigSpec.IntValue SWEEP_CD = i("sweepCooldown", "③ 재사용(틱)", 60, 0, 2400);
    public static final ModConfigSpec.DoubleValue TRAMPLE_DMG = d("trampleDamage", "④ 짓밟기 피해(2번)", 5, 0, 200);
    public static final ModConfigSpec.IntValue TRAMPLE_CD = i("trampleCooldown", "④ 재사용(틱)", 100, 0, 2400);
    public static final ModConfigSpec.DoubleValue DIRT_DMG = d("dirtDamage", "⑤ 흙 뿌리기 흙덩이 피해", 2, 0, 50);
    public static final ModConfigSpec.IntValue DIRT_BLIND = i("dirtBlindTicks", "⑤ 맞으면 실명(틱)", 40, 0, 600);
    public static final ModConfigSpec.IntValue DIRT_CD = i("dirtCooldown", "⑤ 재사용(틱)", 200, 0, 6000);
    public static final ModConfigSpec.IntValue FAKE_CD = i("fakeChargeCooldown", "⑥ 위협 돌진 재사용(틱)", 240, 0, 6000);
    public static final ModConfigSpec.DoubleValue AMBUSH_MULT = d("ambushMultiplier", "⑧ 진흙탕 매복에서 솟구친 첫 들이받기 피해 배율", 1.3, 1, 5);
    public static final ModConfigSpec.DoubleValue SQUEAL_R = d("squealRadius", "⑨ 꽥 — 감염 가축을 부르는 거리", 24, 0, 96);
    public static final ModConfigSpec.IntValue SQUEAL_CD = i("squealCooldown", "⑨ 재사용(틱)", 600, 0, 12000);
    static { B.pop(); }

    static { B.comment("기믹").push("gimmicks"); }
    public static final ModConfigSpec.IntValue MUD_MAX = i("mudArmorMax", "흙 갑옷 최대 겹수", 3, 0, 3);
    public static final ModConfigSpec.DoubleValue MUD_RED = d("mudArmorReductionPerLayer", "흙 갑옷 1겹당 받는 피해 감소", 0.13, 0, 0.33);
    public static final ModConfigSpec.IntValue WALLOW = i("wallowSeconds", "흙 · 풀 위에서 이만큼 뒹굴면 1겹", 10, 1, 120);
    public static final ModConfigSpec.IntValue SOIL = i("infectedSoilSeconds", "돌진 · 파헤치기로 생긴 감염 흙이 남는 시간(초) — 잠식 3단계부터는 계속 남음", 60, 0, 3600);
    public static final ModConfigSpec.DoubleValue TERRITORY_R = d("territoryRadius", "몸을 비빈 자리의 영역 반경", 12, 0, 64);
    public static final ModConfigSpec.IntValue TERRITORY = i("territorySeconds", "영역이 유지되는 시간(초)", 300, 0, 3600);
    public static final ModConfigSpec.DoubleValue RAGE = d("rageHealthRatio", "체력이 이 비율 아래면 분노 폭주", 0.4, 0, 1);
    public static final ModConfigSpec.IntValue RAGE_SECONDS = i("rageSeconds", "분노 폭주 시간(초) — 끝나면 4초 헐떡임", 30, 1, 600);
    public static final ModConfigSpec.DoubleValue EAT_HEAL = d("eatHeal", "시체 · 음식을 먹으면 회복", 10, 0, 200);
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();
}
