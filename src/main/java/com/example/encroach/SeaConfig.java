package com.example.encroach;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * config/encroach-sea.toml — 수중 감염체 2세대 5종 (촉수 포박충 · 찢긴 연어 · 조수 아가리 · 울음 돌고래 · 물집 거북).
 * 체력·공격력은 몹이 새로 생길 때 적용됨. 시간은 틱(20틱 = 1초), 거리는 블록.
 */
public final class SeaConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    private static ModConfigSpec.DoubleValue d(String name, String c, double def, double lo, double hi) { return B.comment(c).defineInRange(name, def, lo, hi); }
    private static ModConfigSpec.IntValue i(String name, String c, int def, int lo, int hi) { return B.comment(c).defineInRange(name, def, lo, hi); }

    // ---------- 촉수 포박충 ----------
    static { B.comment("촉수 포박충 (일반 등급)").push("tentacle_binder"); }
    public static final ModConfigSpec.DoubleValue OCT_HEALTH = d("health", "체력", 30, 1, 10000);
    public static final ModConfigSpec.DoubleValue OCT_DAMAGE = d("damage", "공격력 (잡는 순간)", 4, 0, 1000);
    public static final ModConfigSpec.IntValue OCT_GRAB_TICKS = i("grabTicks", "잡고 끌고 내려가는 시간", 60, 1, 6000);
    public static final ModConfigSpec.IntValue OCT_GRAB_DEPTH = i("grabDepth", "잡은 상대를 끌고 내려가는 최대 깊이(블록)", 5, 0, 64);
    public static final ModConfigSpec.IntValue OCT_AIR_EXTRA = i("airDrainExtra", "잡혀 있는 동안 산소가 한 틱에 더 줄어드는 양 (1 = 2배 빠름)", 1, 0, 20);
    public static final ModConfigSpec.DoubleValue OCT_SQUEEZE = d("squeezeDamage", "조이기: 한 번의 피해", 1.5, 0, 1000);
    public static final ModConfigSpec.IntValue OCT_SQUEEZE_EVERY = i("squeezeEvery", "조이기 피해 간격", 20, 1, 6000);
    public static final ModConfigSpec.IntValue OCT_RELEASE_HITS = i("releaseHits", "잡혀 있을 때 이만큼 때리면 풀려남", 2, 1, 100);
    public static final ModConfigSpec.IntValue OCT_INK_BLIND = i("inkBlindTicks", "먹물 실명 시간", 60, 0, 6000);
    public static final ModConfigSpec.IntValue OCT_INK_COOLDOWN = i("inkCooldown", "먹물 재사용 대기", 300, 20, 60000);
    public static final ModConfigSpec.DoubleValue OCT_INK_HEALTH = d("inkHealthRatio", "체력이 이 비율 아래로 떨어지면 먹물(위험할 때)", 0.5, 0, 1);
    public static final ModConfigSpec.DoubleValue OCT_AMBUSH_RANGE = d("ambushRange", "위장한 채 이 거리 안으로 오면 덮침", 4.0, 1, 32);
    public static final ModConfigSpec.DoubleValue OCT_DAY_SPAWN = d("daySpawnChance", "낮에 자연 스폰이 통과될 확률 (밤엔 항상)", 0.3, 0, 1);
    static { B.pop(); }

    // ---------- 찢긴 연어 ----------
    static { B.comment("아귀어 (등록 id gutted_salmon, 구 찢긴 연어) — 하급, 강·얕은 바다 3~5마리 무리").push("gutted_salmon"); }
    public static final ModConfigSpec.DoubleValue SAL_HEALTH = d("health", "체력", 10, 1, 10000);
    public static final ModConfigSpec.DoubleValue SAL_DAMAGE = d("damage", "공격력 (히트앤런 · 소용돌이 물기)", 3, 0, 1000);
    public static final ModConfigSpec.DoubleValue SAL_SPEED = d("swimSpeed", "헤엄 속도", 1.1, 0.05, 10);
    public static final ModConfigSpec.DoubleValue SAL_DASH = d("dashSpeed", "빠른 헤엄 속도 (돌진 · 도망 · 흩어짐 · 초음파)", 1.8, 0.05, 10);
    public static final ModConfigSpec.DoubleValue SAL_FOLLOW = d("followRange", "추적 거리", 16, 1, 128);
    public static final ModConfigSpec.DoubleValue SAL_PACK_RADIUS = d("packRadius", "무리 인식 반경 (신호 · 모이기 · 흩어짐)", 10, 1, 64);
    public static final ModConfigSpec.DoubleValue SAL_RUSH_RANGE = d("hitRunRange", "히트앤런: 이 거리 안이면 돌진 (1~5칸)", 5, 1, 16);
    public static final ModConfigSpec.DoubleValue SAL_BITE_FORWARD = d("biteForward", "물기 판정: 아래턱 끝 앞 거리 (모델에서 잰 값)", 0.65, 0, 4);
    public static final ModConfigSpec.DoubleValue SAL_BITE_UP = d("biteUp", "물기 판정: 높이", 0.25, 0, 4);
    public static final ModConfigSpec.DoubleValue SAL_BITE_RADIUS = d("biteRadius", "물기 판정: 반지름", 0.45, 0.05, 4);
    public static final ModConfigSpec.BooleanValue SAL_TELEGRAPH = B.comment("히트앤런 예비 동안 물 밑에 일직선 표시").define("showAttackRange", true);
    public static final ModConfigSpec.IntValue SAL_FLEE = i("fleeTicks", "물고 나서 도망치는 시간 (히트앤런)", 40, 0, 6000);
    public static final ModConfigSpec.IntValue SAL_RECHARGE = i("rechargeTicks", "물고 나서 다시 돌진하기까지 (도망 시간 포함, 공격 사이 간격)", 80, 0, 6000);
    public static final ModConfigSpec.IntValue SAL_VORTEX_MIN = i("vortexMin", "소용돌이를 시작하는 무리 수", 3, 2, 20);
    public static final ModConfigSpec.IntValue SAL_VORTEX_TICKS = i("vortexTicks", "소용돌이로 도는 시간 (끝나면 한꺼번에 묾)", 70, 10, 6000);
    public static final ModConfigSpec.DoubleValue SAL_VORTEX_RADIUS_MAX = d("vortexRadiusStart", "소용돌이: 처음 도는 반지름", 2.5, 0.5, 16);
    public static final ModConfigSpec.DoubleValue SAL_VORTEX_RADIUS_MIN = d("vortexRadiusEnd", "소용돌이: 마지막 반지름 (점점 좁아짐)", 1.5, 0.5, 16);
    public static final ModConfigSpec.IntValue SAL_VORTEX_SLOW = i("vortexSlowTicks", "소용돌이 물기에 맞으면 구속 I 시간", 20, 0, 6000);
    public static final ModConfigSpec.IntValue SAL_VORTEX_COOLDOWN = i("vortexCooldown", "소용돌이: 무리 전체 재사용 대기", 240, 1, 60000);
    public static final ModConfigSpec.IntValue SAL_SCATTER = i("scatterTicks", "동료가 죽으면 흩어지는 시간", 60, 0, 6000);
    public static final ModConfigSpec.IntValue SAL_SIGNAL_TICKS = i("signalTicks", "상대를 처음 본 마리가 몸을 떨며 무리에 알리는 시간", 10, 0, 200);
    public static final ModConfigSpec.DoubleValue SAL_HUNGER_HEALTH = d("hungerHealthRatio", "굶주림: 상대 체력이 이 비율 이하면", 0.5, 0, 1);
    public static final ModConfigSpec.DoubleValue SAL_HUNGER_SPEED = d("hungerSpeedBonus", "굶주림: 헤엄 속도 보너스 (0.2 = +20%)", 0.2, 0, 5);
    public static final ModConfigSpec.IntValue SAL_FLEE_HUNGRY = i("hungerFleeTicks", "굶주림: 물고 도망치는 시간", 20, 0, 6000);
    public static final ModConfigSpec.DoubleValue SAL_LATCH_RANGE = d("latchRange", "매달려 뜯기: 이 거리 안이면 (굶주림일 때만)", 2, 0.5, 8);
    public static final ModConfigSpec.IntValue SAL_LATCH_MAX = i("latchMaxTicks", "매달려 뜯기: 최대 매달리는 시간", 40, 1, 6000);
    public static final ModConfigSpec.IntValue SAL_LATCH_EVERY = i("latchEvery", "매달려 뜯기: 피해 간격", 10, 1, 6000);
    public static final ModConfigSpec.DoubleValue SAL_LATCH_DAMAGE = d("latchDamage", "매달려 뜯기: 한 번의 피해", 1, 0, 1000);
    public static final ModConfigSpec.DoubleValue SAL_LATCH_INFECT = d("latchInfectChance", "매달려 뜯기: 한 번마다 균사 침투 확률", 0.1, 0, 1);
    public static final ModConfigSpec.DoubleValue SAL_LATCH_DAMAGE_MULT = d("latchedDamageTaken", "매달린 동안 이 아귀어가 받는 피해 배수 (한 번 맞으면 떨어짐)", 1.5, 0, 10);
    public static final ModConfigSpec.IntValue SAL_LATCH_COOLDOWN = i("latchCooldown", "매달려 뜯기: 재사용 대기", 160, 1, 60000);
    public static final ModConfigSpec.IntValue SAL_SONAR_RUSH = i("sonarRushTicks", "울음 돌고래 초음파를 듣고 몰려가는 시간", 100, 0, 6000);
    public static final ModConfigSpec.DoubleValue SAL_DRY_DAMAGE = d("dryDamage", "물 밖: 1초마다 마르는 체력", 1, 0, 100);
    public static final ModConfigSpec.DoubleValue SAL_LAND_BITE_RANGE = d("landBiteRange", "물 밖: 퍼덕이며 무는 거리", 2, 0.5, 8);
    public static final ModConfigSpec.DoubleValue SAL_LAND_BITE_DAMAGE = d("landBiteDamage", "물 밖: 무는 피해", 2, 0, 1000);
    public static final ModConfigSpec.BooleanValue SAL_CORPSE = B.comment("죽으면 1분 시체를 남김 (재탄생 · 탐식자 대상)").define("leaveCorpse", true);
    public static final ModConfigSpec.IntValue SAL_MAX_DEPTH = i("maxSpawnDepth", "자연 스폰: 수심 이 칸 이하 (강 · 얕은 바다)", 8, 2, 64);
    static { B.pop(); }

    // ---------- 조수 아가리 ----------
    static { B.comment("조수 아가리 = 문어·연어 합체 (상급)").push("tidemaw"); }
    public static final ModConfigSpec.DoubleValue TM_HEALTH = d("health", "체력", 80, 1, 10000);
    public static final ModConfigSpec.DoubleValue TM_DAMAGE = d("damage", "공격력 (물기)", 10, 0, 1000);
    public static final ModConfigSpec.DoubleValue TM_SHORE_RANGE = d("shoreRange", "물가의 플레이어를 촉수로 잡는 거리", 6.0, 1, 32);
    public static final ModConfigSpec.IntValue TM_STUN = i("stunTicks", "물리면 기절하는 시간", 40, 0, 6000);
    public static final ModConfigSpec.DoubleValue TM_TENTACLE_HEALTH = d("tentacleHealth", "촉수 하나의 체력 (끊을 수 있음)", 12, 1, 10000);
    public static final ModConfigSpec.DoubleValue TM_BODY_SHARE = d("bodyShare", "촉수를 맞혔을 때 몸통도 받는 피해 비율", 0.5, 0, 1);
    public static final ModConfigSpec.IntValue TM_FUSE_TICKS = i("fuseHoldTicks", "촉수 포박충 곁에 아귀어가 이만큼 붙어 있으면 합체 (1200 = 60초)", 1200, 20, 60000);
    public static final ModConfigSpec.IntValue TM_FUSE_SALMON = i("fuseSalmon", "합체에 필요한 연어 수", 3, 1, 20);
    public static final ModConfigSpec.IntValue TM_LEAP_COOLDOWN = i("leapCooldown", "수면 도약 재사용 대기", 160, 20, 60000);
    static { B.pop(); }

    // ---------- 울음 돌고래 ----------
    static { B.comment("울음 돌고래 (중급)").push("wailing_dolphin"); }
    public static final ModConfigSpec.DoubleValue DOL_HEALTH = d("health", "체력", 25, 1, 10000);
    public static final ModConfigSpec.DoubleValue DOL_DAMAGE = d("damage", "공격력", 5, 0, 1000);
    public static final ModConfigSpec.DoubleValue DOL_ORBIT = d("orbitRadius", "돌며 노리는 반경", 6.0, 2, 32);
    public static final ModConfigSpec.IntValue DOL_DASH_MIN = i("dashMin", "돌진 간격(최소)", 60, 5, 6000);
    public static final ModConfigSpec.IntValue DOL_DASH_MAX = i("dashMax", "돌진 간격(최대)", 100, 5, 6000);
    public static final ModConfigSpec.IntValue DOL_SLAM_COOLDOWN = i("slamCooldown", "꼬리 내려치기 재사용 대기", 140, 20, 60000);
    public static final ModConfigSpec.IntValue DOL_SONAR_CHARGE = i("sonarCharge", "초음파: 머리가 부푸는 시간 (이때 맞히면 취소)", 30, 1, 600);
    public static final ModConfigSpec.DoubleValue DOL_SONAR_RADIUS = d("sonarRadius", "초음파로 감염체를 불러 모으는 반경", 24, 1, 256);
    public static final ModConfigSpec.IntValue DOL_SONAR_COOLDOWN = i("sonarCooldown", "초음파 재사용 대기", 600, 20, 60000);
    static { B.pop(); }

    // ---------- 아스피도켈론 (구 물집 거북) ----------
    static { B.comment("아스피도켈론 (rotmine_turtle, 구 물집 거북 · 중급): 가스 주머니 4개를 단 썩은 거북 기뢰").push("rotmine_turtle"); }
    public static final ModConfigSpec.DoubleValue TUR_HEALTH = d("health", "체력", 40, 1, 10000);
    public static final ModConfigSpec.DoubleValue TUR_ARMOR = d("armor", "방어", 6, 0, 30);
    public static final ModConfigSpec.DoubleValue TUR_SPEED = d("swimSpeed", "헤엄 속도", 1.0, 0.05, 5);
    public static final ModConfigSpec.DoubleValue TUR_DASH = d("dashSpeed", "돌진 속도 (틱당 칸)", 0.6, 0.05, 3);
    public static final ModConfigSpec.DoubleValue TUR_FOLLOW = d("followRange", "추적 거리", 20, 2, 128);
    public static final ModConfigSpec.DoubleValue TUR_GUARD = d("guardReduction", "앞이나 위에서 맞을 때 줄어드는 피해 비율 (가스 주머니·배딱지는 제외)", 0.5, 0, 1);
    public static final ModConfigSpec.BooleanValue TUR_TELEGRAPH = B.comment("예비 동작 동안 돌진 경로·회전 범위 표시").define("showAttackRange", true);
    public static final ModConfigSpec.IntValue TUR_SACS = i("sacs", "가스 주머니 수 (모델은 4개까지)", 4, 0, 4);
    public static final ModConfigSpec.DoubleValue TUR_SAC_HP = d("sacHealth", "주머니 하나 체력 (맞혀 터뜨릴 수 있음)", 6, 0.5, 1000);
    public static final ModConfigSpec.IntValue TUR_RECHARGE = i("rechargeTicks", "주머니 하나가 다시 차오르는 시간 (물속에서만)", 400, 1, 72000);
    public static final ModConfigSpec.DoubleValue TUR_POP_RADIUS = d("sacPopRadius", "주머니를 맞혀 터뜨렸을 때 작은 폭발 반경", 1.5, 0, 16);
    public static final ModConfigSpec.DoubleValue TUR_POP_DAMAGE = d("sacPopDamage", "작은 폭발 피해", 6, 0, 1000);
    public static final ModConfigSpec.DoubleValue TUR_POP_SELF = d("sacPopSelfDamage", "주머니가 터질 때 거북이 받는 피해", 8, 0, 1000);
    public static final ModConfigSpec.IntValue TUR_POP_STAGGER = i("sacPopStagger", "주머니가 터질 때 휘청이는 시간", 20, 0, 600);
    public static final ModConfigSpec.DoubleValue TUR_MIN = d("chargeMinRange", "기뢰 돌진: 상대가 이 거리 이상", 4, 0, 64);
    public static final ModConfigSpec.DoubleValue TUR_MAX = d("chargeMaxRange", "기뢰 돌진: 상대가 이 거리 이하", 14, 1, 64);
    public static final ModConfigSpec.IntValue TUR_MISS = i("missTicks", "돌진이 아무것에도 닿지 않고 이만큼 지나면 빗나감 → 돌아서 재조준", 40, 5, 600);
    public static final ModConfigSpec.IntValue TUR_SWELL = i("swellTicks", "부착 뒤 터지기까지 (팽창 시간)", 15, 1, 200);
    public static final ModConfigSpec.DoubleValue TUR_DETACH = d("detachDistance", "팽창 중 상대가 이만큼 멀어지면 부착이 풀림 (주머니 안 씀)", 1.5, 0.1, 16);
    public static final ModConfigSpec.DoubleValue TUR_BLAST_RADIUS = d("blastRadius", "폭발 반경", 3, 0.5, 16);
    public static final ModConfigSpec.DoubleValue TUR_BLAST_DAMAGE = d("blastDamage", "폭발 가운데 피해 (크리퍼급, 멀수록 줄어듦)", 20, 0, 1000);
    public static final ModConfigSpec.IntValue TUR_BLAST_INFECT = i("blastInfect", "폭발 균사 침투 단계", 1, 0, 10);
    public static final ModConfigSpec.BooleanValue TUR_BREAK = B.comment("폭발이 블록을 부수는지 (기본 꺼짐, 켜면 바닐라 폭발)").define("explosionBreaksBlocks", false);
    public static final ModConfigSpec.DoubleValue TUR_GAS_RADIUS = d("gasRadius", "부패 가스 구름 반경 (감염체에겐 무해)", 2.5, 0, 16);
    public static final ModConfigSpec.IntValue TUR_GAS_TICKS = i("gasTicks", "부패 가스 구름 시간", 60, 0, 6000);
    public static final ModConfigSpec.IntValue TUR_GAS_NAUSEA = i("gasNausea", "가스 구름 메스꺼움", 80, 0, 6000);
    public static final ModConfigSpec.IntValue TUR_STUN = i("wallStunTicks", "돌진 중 벽에 부딪히면 기절", 30, 0, 600);
    public static final ModConfigSpec.IntValue TUR_CHARGES = i("maxCharges", "연속 돌진 횟수 (뒤 지침)", 3, 1, 20);
    public static final ModConfigSpec.IntValue TUR_TIRED = i("tiredTicks", "지침: 뒤집혀 있는 시간", 100, 1, 6000);
    public static final ModConfigSpec.DoubleValue TUR_TIRED_MULT = d("tiredDamageMult", "지쳤을 때 받는 피해 배율", 2.0, 1, 100);
    public static final ModConfigSpec.DoubleValue TUR_SPIN_CLOSE = d("spinCloseRange", "회전 돌진: 상대가 이 거리 안이면 (또는 주머니 0개)", 2.0, 0, 16);
    public static final ModConfigSpec.IntValue TUR_SPIN_COOLDOWN = i("spinCooldown", "회전 돌진 재사용 대기", 120, 1, 60000);
    public static final ModConfigSpec.IntValue TUR_SPIN_TICKS = i("spinTicks", "회전 돌진 시간", 40, 1, 600);
    public static final ModConfigSpec.DoubleValue TUR_SPIN_RANGE = d("spinRange", "회전 돌진 최대 거리", 8, 0.5, 64);
    public static final ModConfigSpec.DoubleValue TUR_SPIN_DAMAGE = d("spinDamage", "회전 돌진 피해", 5, 0, 1000);
    public static final ModConfigSpec.DoubleValue TUR_SPIN_KNOCK = d("spinKnockback", "회전 돌진 밀쳐내기", 1.8, 0, 10);
    public static final ModConfigSpec.DoubleValue TUR_CHAIN_DAMAGE = d("deathChainDamage", "사망 연쇄 폭발 하나 피해", 6, 0, 1000);
    public static final ModConfigSpec.DoubleValue TUR_CHAIN_RADIUS = d("deathChainRadius", "사망 연쇄 폭발 반경", 2, 0, 16);
    public static final ModConfigSpec.IntValue TUR_CHAIN_INTERVAL = i("deathChainInterval", "사망 연쇄 폭발 간격", 10, 1, 100);
    public static final ModConfigSpec.DoubleValue TUR_CAMO = d("camoWakeRange", "위장 대기 중 이 거리 안에 상대가 오면 떠오름", 8, 1, 64);
    public static final ModConfigSpec.IntValue TUR_PHASE = i("spawnPhase", "이 잠식 단계부터 나옴", 3, 0, 10);
    public static final ModConfigSpec.DoubleValue TUR_CHANCE = d("spawnChance", "스폰 시도 성공 확률", 0.5, 0, 1);
    public static final ModConfigSpec.DoubleValue TUR_WRECK = d("wreckBonus", "난파선·해저 폐허 근처 스폰 확률 배율", 2.0, 1, 20);
    public static final ModConfigSpec.IntValue TUR_DEPTH = i("minDepth", "수심 이 칸 이상에서만 스폰", 6, 0, 128);
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();
    private SeaConfig() {}
}
