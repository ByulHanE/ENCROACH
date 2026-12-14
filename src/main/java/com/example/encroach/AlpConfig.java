package com.example.encroach;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * config/encroach-alp.toml — 알프(alp_mite): 숨어 있다가 몸에 올라타는 진드기. 숙주는 스스로 못 떼고 남이 떼어 줘야 함.
 * 시간은 초(단계·반전) 또는 틱(20틱 = 1초) — 이름에 적음.
 */
public final class AlpConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    private static ModConfigSpec.DoubleValue d(String k, String c, double v, double lo, double hi) { return B.comment(c).defineInRange(k, v, lo, hi); }
    private static ModConfigSpec.IntValue i(String k, String c, int v, int lo, int hi) { return B.comment(c).defineInRange(k, v, lo, hi); }

    static { B.comment("진드기 (땅 · 벽)").push("mite"); }
    public static final ModConfigSpec.DoubleValue HEALTH = d("health", "체력 (땅에 있을 때)", 2, 0.5, 100);
    public static final ModConfigSpec.DoubleValue SENSE = d("senseRange", "지나가는 생명체 감지 거리", 1.8, 0.3, 8);
    public static final ModConfigSpec.DoubleValue SENSE_SNEAK = d("senseRangeSneaking", "웅크리고 걸을 때 감지 거리", 1.0, 0.1, 8);
    public static final ModConfigSpec.DoubleValue LEAP = d("leapRange", "뛰어오르기 최대 거리", 2.0, 0.5, 8);
    public static final ModConfigSpec.IntValue STUN = i("missStunTicks", "빗나가면 뒤집혀 기절하는 시간(틱)", 60, 0, 1200);
    public static final ModConfigSpec.IntValue SPAWN_PHASE = i("phase", "자연 스폰이 시작되는 잠식 단계", 2, 0, 10);
    public static final ModConfigSpec.DoubleValue DETECTOR_SIGNAL = d("detectorSignal", "붙어 있지 않을 때 잠식 탐지기에 잡힐 확률 (아주 약한 신호)", 0.2, 0, 1);
    static { B.pop(); }

    static { B.comment("기생 단계 (초)").push("stages"); }
    public static final ModConfigSpec.IntValue STAGE2 = i("stage2", "2단계(역행) 시작", 60, 1, 36000);
    public static final ModConfigSpec.IntValue STAGE3 = i("stage3", "3단계(악몽) 시작", 180, 1, 36000);
    public static final ModConfigSpec.IntValue STAGE4 = i("stage4", "4단계(말라 감) 시작", 300, 1, 36000);
    public static final ModConfigSpec.IntValue MAX_PER_HOST = i("maxPerHost", "숙주 하나에 붙는 최대 마리 수", 3, 1, 10);
    public static final ModConfigSpec.DoubleValue EXTRA_SPEED = d("extraMiteSpeed", "한 마리 더 붙을 때마다 시간 가속", 0.3, 0, 5);
    public static final ModConfigSpec.DoubleValue SLEEP_MULT = d("sleepMult", "잠자는 동안 진행 배율", 2.0, 1, 10);
    public static final ModConfigSpec.DoubleValue BITE_INFECT = d("biteInfect", "처음 붙을 때 감염 확률", 0.10, 0, 1);
    public static final ModConfigSpec.DoubleValue INFECT_3 = d("infectStage3", "3단계: 1분마다 감염 확률", 0.15, 0, 1);
    public static final ModConfigSpec.DoubleValue INFECT_4 = d("infectStage4", "4단계: 1분마다 감염 확률", 0.35, 0, 1);
    public static final ModConfigSpec.DoubleValue MAX_HP_LOSS = d("stage4MaxHealthLoss", "4단계 최대 체력 감소", 4, 0, 40);
    static { B.pop(); }

    static { B.comment("이동 키 반전 (초) — 단계별 '간격 최소,최대,길이 최소,최대'").push("reverse"); }
    public static final ModConfigSpec.ConfigValue<String> REV_2 = B.comment("2단계").define("stage2", "20,40,4,6");
    public static final ModConfigSpec.ConfigValue<String> REV_3 = B.comment("3단계").define("stage3", "15,25,6,8");
    public static final ModConfigSpec.ConfigValue<String> REV_4 = B.comment("4단계").define("stage4", "10,15,8,8");
    public static final ModConfigSpec.IntValue SCRATCH_MIN = i("scratchMin", "1단계: 목 긁기 간격 최소(초)", 10, 1, 3600);
    public static final ModConfigSpec.IntValue SCRATCH_MAX = i("scratchMax", "1단계: 목 긁기 간격 최대(초)", 20, 1, 3600);
    static { B.pop(); }

    static { B.comment("떼어 내기 (남이 웅크리고 우클릭을 누르고 있기)").push("remove"); }
    public static final ModConfigSpec.IntValue REMOVE_TICKS = i("ticks", "떼는 데 걸리는 시간(틱)", 60, 1, 6000);
    public static final ModConfigSpec.IntValue REMOVE_TWEEZERS = i("tweezersTicks", "핀셋으로 떼는 시간(틱)", 30, 1, 6000);
    public static final ModConfigSpec.IntValue REMOVE_NPC = i("npcTicks", "NPC 동료가 떼는 시간(틱)", 40, 1, 6000);
    public static final ModConfigSpec.DoubleValue THRASH = d("thrashChance", "1초마다 몸부림 확률 (진행 −15%, 숙주 피해 1)", 0.40, 0, 1);
    public static final ModConfigSpec.DoubleValue BITE = d("biteChance", "1초마다 떼는 사람 손을 물 확률 (피해 2)", 0.20, 0, 1);
    public static final ModConfigSpec.DoubleValue JUMP = d("jumpChance", "물었을 때 떼는 사람에게 옮겨 붙을 확률", 0.10, 0, 1);
    public static final ModConfigSpec.DoubleValue STAGE3_MULT = d("stage3StruggleMult", "3단계 이상 발악 배율", 1.5, 0, 10);
    public static final ModConfigSpec.DoubleValue TWEEZERS_MULT = d("tweezersStruggleMult", "핀셋 발악 배율", 0.5, 0, 10);
    public static final ModConfigSpec.DoubleValue CARCASS = d("carcassChance", "떼어 내면 '알프 사체'가 떨어질 확률", 0.3, 0, 1);
    public static final ModConfigSpec.DoubleValue NPC_HELP = d("npcHelpRange", "NPC 동료가 와서 떼어 주는 거리", 6, 0, 32);
    static { B.pop(); }

    static { B.comment("떼어 낸 뒤 '알프의 흔적' (틱)").push("trace"); }
    public static final ModConfigSpec.IntValue TRACE_HOLD = i("hold", "제거 순간 단계를 그대로 유지", 600, 0, 72000);
    public static final ModConfigSpec.IntValue TRACE_STEP = i("step", "그다음 한 단계씩 내려가는 간격", 200, 1, 72000);
    public static final ModConfigSpec.IntValue TRACE_ANTIDOTE = i("antidoteHold", "해독제를 먹으면 유지 시간을 이만큼으로 줄임", 200, 0, 72000);
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();
    private AlpConfig() {}

    /** "a,b,c,d" → int[4] */
    public static int[] rev(int stage) {
        String s = stage >= 4 ? REV_4.get() : stage == 3 ? REV_3.get() : REV_2.get();
        int[] o = {20, 40, 4, 6};
        String[] p = s.split(",");
        for (int k = 0; k < 4 && k < p.length; k++) try { o[k] = Integer.parseInt(p[k].trim()); } catch (Exception ignored) {}
        return o;
    }
}
