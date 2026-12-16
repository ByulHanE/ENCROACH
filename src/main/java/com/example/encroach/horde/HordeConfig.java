package com.example.encroach.horde;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/encroach-horde.toml — 호드(떼) 이벤트. 시간은 틱(20틱 = 1초), 하루 = 24000틱. */
public final class HordeConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    private static ModConfigSpec.IntValue i(String k, String c, int v, int lo, int hi) { return B.comment(c).defineInRange(k, v, lo, hi); }
    private static ModConfigSpec.BooleanValue b(String k, String c, boolean v) { return B.comment(c).define(k, v); }

    static { B.comment("호드 공통").push("general"); }
    public static final ModConfigSpec.BooleanValue ENABLED = b("enabled", "호드 기능 전체 켜기", true);
    public static final ModConfigSpec.IntValue START_TIME = i("startTime", "호드가 시작되는 시각(틱, 18000 = 자정)", 18000, 0, 24000);
    public static final ModConfigSpec.IntValue DAWN_TIME = i("dawnTime", "호드가 끝나는 시각(틱, 23500 = 새벽 직전)", 23500, 0, 24000);
    public static final ModConfigSpec.IntValue WAVE_INTERVAL = i("waveInterval", "웨이브 간격(틱, 1300 = 65초)", 1300, 100, 12000);
    public static final ModConfigSpec.IntValue SPAWN_MIN = i("spawnRadiusMin", "플레이어로부터 스폰 최소 거리", 16, 4, 64);
    public static final ModConfigSpec.IntValue SPAWN_MAX = i("spawnRadiusMax", "플레이어로부터 스폰 최대 거리", 28, 6, 96);
    public static final ModConfigSpec.IntValue CAP_PER_PLAYER = i("capPerPlayer", "플레이어 1명 주변 호드 감염체 최대 수(초과 시 그 웨이브 스폰 중단)", 40, 4, 200);
    public static final ModConfigSpec.BooleanValue ANNOUNCE = b("announce", "호드 시작·종료를 플레이어에게 알림", true);
    static { B.pop(); }

    static { B.comment("정기 호드 (월드 생성 후 N일째 밤마다)").push("periodic"); }
    public static final ModConfigSpec.BooleanValue PERIODIC = b("enabled", "정기 호드 켜기", true);
    public static final ModConfigSpec.IntValue PERIOD_DAYS = i("periodDays", "며칠째마다 호드 (7 = 7·14·21일째 밤)", 7, 1, 100);
    static { B.pop(); }

    static { B.comment("블러드 문 (밤마다 낮은 확률 → 붉은 밤 + 대규모 호드 + 감염체 강화 + 상시 스폰)").push("bloodmoon"); }
    public static final ModConfigSpec.BooleanValue BM_ENABLED = b("enabled", "블러드 문 켜기", true);
    public static final ModConfigSpec.IntValue BM_CHANCE10K = i("chancePer10k", "밤마다 발생 확률(1/10000 단위, 500 = 5%)", 500, 0, 10000);
    public static final ModConfigSpec.IntValue BM_TRICKLE = i("trickleInterval", "상시 스폰 간격(틱)", 200, 40, 6000);
    public static final ModConfigSpec.IntValue BM_SPEED_AMP = i("speedAmp", "감염체 이동속도 강화 세기(0 = 신속 I)", 0, 0, 4);
    static { B.pop(); }

    static { B.comment("규모 (잠식 단계 0~8 연동). 웨이브 수 = base + floor(stage * perStage), 마리 수도 동일 공식.").push("scale"); }
    public static final ModConfigSpec.IntValue WAVE_BASE = i("waveBase", "웨이브 수 기본", 2, 1, 20);
    public static final ModConfigSpec.IntValue WAVE_PER_STAGE10 = i("wavePerStageX10", "단계당 추가 웨이브 ×10 (예: 4 = 단계당 +0.4)", 4, 0, 50);
    public static final ModConfigSpec.IntValue MOB_BASE = i("mobBase", "웨이브당·플레이어당 감염체 기본 수", 4, 1, 60);
    public static final ModConfigSpec.IntValue MOB_PER_STAGE10 = i("mobPerStageX10", "단계당 추가 감염체 ×10 (예: 12 = 단계당 +1.2)", 12, 0, 100);
    public static final ModConfigSpec.IntValue SMALL_STAGE_DOWN = i("playerHordeStageDown", "플레이어 발동 '작은 호드'는 이 단계만큼 낮춰 계산", 1, 0, 8);
    public static final ModConfigSpec.IntValue FLARE_CD = i("flareCooldown", "신호 플레어 재사용 대기(틱, 600 = 30초)", 600, 20, 24000);
    public static final ModConfigSpec.IntValue PLAYER_CD = i("playerHordeMinGap", "플레이어 발동 최소 간격(틱, 연타 방지 백스톱)", 100, 0, 24000);
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();
    private HordeConfig() {}
}
