package com.example.encroach;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/encroach-dog.toml — 반려견(companion_dog) · 개 사료 · 반려 그릇. 시간은 틱(20틱 = 1초) */
public final class DogConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    private static ModConfigSpec.DoubleValue d(String k, String c, double v, double lo, double hi) { return B.comment(c).defineInRange(k, v, lo, hi); }
    private static ModConfigSpec.IntValue i(String k, String c, int v, int lo, int hi) { return B.comment(c).defineInRange(k, v, lo, hi); }

    static { B.comment("능력치").push("stats"); }
    public static final ModConfigSpec.DoubleValue HEALTH = d("health", "체력 (떠돌이)", 24, 1, 1000);
    public static final ModConfigSpec.DoubleValue HEALTH_TAME = d("healthTame", "체력 (길들인 뒤)", 30, 1, 1000);
    public static final ModConfigSpec.DoubleValue WALK = d("walkSpeed", "걷기 속도", 0.3, 0.05, 2);
    public static final ModConfigSpec.DoubleValue RUN = d("runSpeed", "뛰기 속도 (주인보다 빠름)", 0.55, 0.05, 3);
    static { B.pop(); }

    static { B.comment("견종별 스폰 가중치 (진돗개 백구 · 황구 · 허스키 · 리트리버 · 비글)").push("breeds"); }
    public static final ModConfigSpec.IntValue W_JINDO_WHITE = i("jindoWhite", "진돗개 백구", 20, 0, 1000);
    public static final ModConfigSpec.IntValue W_JINDO_YELLOW = i("jindoYellow", "진돗개 황구", 20, 0, 1000);
    public static final ModConfigSpec.IntValue W_HUSKY = i("husky", "시베리안 허스키 (눈 덮인 곳에서 3배)", 12, 0, 1000);
    public static final ModConfigSpec.IntValue W_RETRIEVER = i("retriever", "골든 리트리버", 16, 0, 1000);
    public static final ModConfigSpec.IntValue W_BEAGLE = i("beagle", "비글", 16, 0, 1000);
    static { B.pop(); }

    static { B.comment("따라오기 · 구역 · 짖기").push("behavior"); }
    public static final ModConfigSpec.DoubleValue FOLLOW_RANGE = d("followPathRange", "경로 탐색 범위 (텔레포트 없음)", 64, 16, 256);
    public static final ModConfigSpec.IntValue GUARD_RADIUS = i("guardRadius", "구역 지키기 반경", 8, 4, 24);
    public static final ModConfigSpec.DoubleValue BARK_OWNER = d("barkOwnerRange", "주인 곁 이 거리 안에서만 짖으며 막아섬", 20, 4, 64);
    public static final ModConfigSpec.DoubleValue SENSE = d("senseRange", "적 감지 거리", 24, 4, 64);
    public static final ModConfigSpec.DoubleValue BARK_NOISE = d("barkNoise", "짖는 소리가 감염체를 부르는 반경 (0 = 끔)", 12, 0, 64);
    public static final ModConfigSpec.IntValue SPOT_TICKS = i("spotTicks", "짖어서 알린 적의 테두리 빛 (주인에게만)", 60, 0, 1200);
    public static final ModConfigSpec.BooleanValue ATTACK = B.comment("적을 항상 물어뜯음 (끄면 주인 가까이 왔을 때만 — autoAttack)").define("attackEnemies", false);
    public static final ModConfigSpec.BooleanValue AUTO_ATTACK = B.comment("적이 주인 가까이(attackOwnerRange) 오면 스스로 달려들어 물어뜯음").define("autoAttack", true);
    public static final ModConfigSpec.DoubleValue BITE = d("biteDamage", "물기 피해", 4, 0, 100);
    public static final ModConfigSpec.IntValue BITE_CD = i("biteCooldown", "물기 간격(틱)", 18, 2, 200);
    public static final ModConfigSpec.DoubleValue BARK_KEEP = d("barkKeepDistance", "짖을 때 적 앞에 서는 거리", 6, 2, 20);
    public static final ModConfigSpec.DoubleValue LVL1_RANGE = d("barkLevel1Range", "적과 주인 거리가 이보다 가까우면 짖기 1단계(조금 빠르게)", 16, 2, 64);
    public static final ModConfigSpec.DoubleValue LVL2_RANGE = d("barkLevel2Range", "… 2단계(세게 · 빠르게, 뛰면서도 짖음)", 10, 2, 64);
    public static final ModConfigSpec.DoubleValue ATTACK_OWNER_RANGE = d("attackOwnerRange", "… 3단계(맹렬히 짖고 달려들어 물기)", 6, 1, 64);
    static { B.pop(); }

    static { B.comment("떠돌이 경계 · 길들이기 (반려 그릇)").push("stray"); }
    public static final ModConfigSpec.DoubleValue WARY_RANGE = d("waryRange", "사람 · NPC 를 피하는 거리 (신뢰 0)", 12, 2, 48);
    public static final ModConfigSpec.DoubleValue WARY_STEP = d("waryStepPerTrust", "신뢰 1마다 줄어드는 경계 거리", 1.5, 0, 10);
    public static final ModConfigSpec.DoubleValue WARY_MIN = d("waryMin", "경계 거리 최소", 4, 1, 48);
    public static final ModConfigSpec.DoubleValue EAT_SAFE = d("eatSafeDistance", "그릇 둘레에 사람 · NPC 가 이 거리 안에 있으면 먹으러 오지 않음", 8, 1, 48);
    public static final ModConfigSpec.IntValue STRAY_BOWL_RANGE = i("bowlSearchRange", "떠돌이가 그릇을 찾는 거리", 20, 4, 48);
    public static final ModConfigSpec.DoubleValue TAME_TRUST = d("tameTrust", "길들여지는 신뢰 (사료 1회분 +1 · 물 1회분 +0.5)", 5, 0.5, 100);
    static { B.pop(); }

    static { B.comment("휘슬").push("whistle"); }
    public static final ModConfigSpec.DoubleValue WHISTLE_RANGE = d("whistleRange", "휘슬이 들리는 거리 (불러진 개는 텔레포트 없이 뛰어옴, 청크가 로드된 개만)", 160, 8, 1024);
    public static final ModConfigSpec.IntValue WHISTLE_RUN = i("whistleRunTicks", "부른 뒤 뛰어오는 시간 한도(틱)", 2400, 100, 72000);
    public static final ModConfigSpec.IntValue WHISTLE_NO_BARK = i("whistleNoBarkTicks", "부른 뒤 적이 보여도 다시 짖으러 나가지 않는 시간(틱, 200 = 10초)", 200, 0, 2400);
    public static final ModConfigSpec.IntValue WHISTLE_CD = i("whistleCooldown", "휘슬 재사용 대기(틱)", 40, 0, 1200);
    static { B.pop(); }

    static { B.comment("배고픔 · 목마름 (0~100)").push("needs"); }
    public static final ModConfigSpec.DoubleValue HUNGER_DAY = d("hungerPerDay", "게임 하루(20분)에 줄어드는 포만감", 60, 0, 1000);
    public static final ModConfigSpec.DoubleValue THIRST_DAY = d("thirstPerDay", "게임 하루(20분)에 줄어드는 갈증", 80, 0, 1000);
    public static final ModConfigSpec.DoubleValue BOWL_FILL = d("bowlServing", "그릇 1회분으로 오르는 양", 30, 1, 100);
    public static final ModConfigSpec.DoubleValue HAND_FEED = d("handFeed", "개 사료를 직접 먹일 때 오르는 포만감", 20, 1, 100);
    public static final ModConfigSpec.DoubleValue HAND_HEAL = d("handHeal", "개 사료를 직접 먹일 때 회복", 4, 0, 100);
    public static final ModConfigSpec.DoubleValue PUDDLE_SICK = d("puddleSickChance", "생수 대신 물웅덩이를 마시면 식중독 확률", 0.3, 0, 1);
    static { B.pop(); }

    static { B.comment("개 사료를 사람이 먹으면 '개밥 체기'").push("kibble"); }
    public static final ModConfigSpec.IntValue GUT_TICKS = i("gutTicks", "개밥 체기 시간(틱)", 200, 0, 12000);
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();
    private DogConfig() {}
}
