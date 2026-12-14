package com.example.encroach;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * config/encroach-cockatrice.toml — 코카트리스(infected_chicken): 알을 품느라 배가 터진 닭. 떼로 다니며 감염 알을 퍼뜨림.
 * 시간은 틱(20틱 = 1초). 판정 자리는 모델 애니메이션에서 잰 값(코카트리스_검수.md).
 */
public final class CockatriceConfig {
    private CockatriceConfig() {}
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    private static ModConfigSpec.DoubleValue d(String k, String c, double v, double lo, double hi) { return B.comment(c).defineInRange(k, v, lo, hi); }
    private static ModConfigSpec.IntValue i(String k, String c, int v, int lo, int hi) { return B.comment(c).defineInRange(k, v, lo, hi); }

    static { B.comment("기본 능력치 · 떼").push("stats"); }
    public static final ModConfigSpec.DoubleValue HEALTH = d("health", "체력", 8, 1, 1000);
    public static final ModConfigSpec.DoubleValue DAMAGE = d("attackDamage", "쪼기 피해", 2, 0, 100);
    public static final ModConfigSpec.DoubleValue SPEED = d("speed", "이동 속도", 0.28, 0.01, 2);
    public static final ModConfigSpec.DoubleValue SIGHT = d("sightRadius", "시야(칸) — 밤엔 6칸", 14, 2, 64);
    public static final ModConfigSpec.IntValue FLOCK_MIN = i("flockAttackMin", "이 수 이상 모여 있어야 덤빔 (아니면 울고 도망)", 3, 1, 20);
    public static final ModConfigSpec.DoubleValue ALARM_R = d("alarmRadius", "경보 울음이 닿는 거리", 16, 2, 64);
    public static final ModConfigSpec.DoubleValue SAC_MULT = d("sacWeakMultiplier", "배 주머니(낮은 곳)를 맞히면 피해 배율", 1.5, 1, 10);
    public static final ModConfigSpec.DoubleValue PLAY_DEAD = d("playDeadHealthRatio", "혼자 남고 체력이 이 비율 아래면 죽은 척", 0.3, 0, 1);
    public static final ModConfigSpec.IntValue FRENZY = i("nestFrenzySeconds", "둥지(알)가 공격받으면 광란(초)", 15, 0, 600);
    public static final ModConfigSpec.IntValue SPAWN_PHASE = i("spawnPhase", "잠식 몇 단계부터 자연 스폰", 1, 0, 10);
    static { B.pop(); }

    static { B.comment("기술 (판정 틱 · 지점은 애니메이션 고정, 사거리는 검수에서 잰 값)").push("moves"); }
    public static final ModConfigSpec.DoubleValue PECK_RANGE = d("peckRange", "쪼기 거리 (부리 끝 0.52 + 반경 0.5)", 1.0, 0.3, 4);
    public static final ModConfigSpec.DoubleValue PECK_INFECT = d("peckInfectChance", "쪼기 균사 침투 확률 (감염 수치 '소')", 0.3, 0, 1);
    public static final ModConfigSpec.IntValue PECK_CD = i("peckCooldown", "쪼기 재사용(틱)", 16, 0, 1200);
    public static final ModConfigSpec.DoubleValue POUNCE_RANGE = d("pounceRange", "덮치기 거리", 2.5, 0.5, 8);
    public static final ModConfigSpec.IntValue POUNCE_CD = i("pounceCooldown", "덮치기 재사용(틱)", 80, 0, 2400);
    public static final ModConfigSpec.DoubleValue KICK_RANGE = d("kickRange", "발톱 차기 거리 (발 끝 0.29 + 반경 0.5 — 프롬프트 1.2 에서 줄임)", 0.8, 0.3, 4);
    public static final ModConfigSpec.DoubleValue KICK_DMG = d("kickDamage", "발톱 차기 피해", 3, 0, 100);
    public static final ModConfigSpec.IntValue KICK_BLEED = i("kickBleedTicks", "발톱 차기 출혈(틱)", 40, 0, 1200);
    public static final ModConfigSpec.IntValue KICK_CD = i("kickCooldown", "발톱 차기 재사용(틱)", 60, 0, 2400);
    public static final ModConfigSpec.DoubleValue TAIL_RANGE = d("tailRange", "꼬리 휘감기 — 뒤쪽 거리 (꼬리 끝 0.68 + 반경 0.6 — 프롬프트 2 에서 줄임)", 1.3, 0.3, 4);
    public static final ModConfigSpec.IntValue TAIL_ROOT = i("tailRootTicks", "꼬리에 감기면 묶임(틱)", 20, 0, 600);
    public static final ModConfigSpec.IntValue TAIL_CD = i("tailCooldown", "꼬리 휘감기 재사용(틱)", 120, 0, 2400);
    public static final ModConfigSpec.IntValue ALARM_CD = i("alarmCooldown", "경보 울음 재사용(틱)", 400, 0, 6000);
    static { B.pop(); }

    static { B.comment("알 · 둥지 · 무리 불리기").push("eggs"); }
    public static final ModConfigSpec.IntValue EGG_INTERVAL = i("eggIntervalSeconds", "알 낳기 간격(초) — 배 주머니가 다시 차오르는 시간", 120, 5, 36000);
    public static final ModConfigSpec.IntValue EGG_HATCH = i("eggHatchSeconds", "알이 알구더기로 깨는 시간(초)", 30, 1, 36000);
    public static final ModConfigSpec.IntValue NEST_MAX = i("nestMaxEggs", "둥지에 모아 두는 알 최대 수", 6, 0, 64);
    public static final ModConfigSpec.IntValue BROOD = i("broodConvertSeconds", "일반 닭이 감염 알 옆(1.5칸)에 이만큼 있으면 코카트리스로 변함(초)", 30, 1, 36000);
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();
}
