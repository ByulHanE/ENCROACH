package com.example.encroach;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/** config/encroach-common.toml 로 저장되는 설정값. 게임을 끄고 파일을 고치면 바로 반영된다. */
public final class EncroachConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    // ---------- 잠식도 ----------
    static { B.comment("잠식도(월드 진화 단계)").push("phases"); }
    public static final ModConfigSpec.ConfigValue<List<? extends Number>> PHASE_POINTS = B
            .comment("각 단계(0~8)에 들어가는 데 필요한 점수. 반드시 9개, 오름차순.")
            .defineList("phasePoints", List.<Number>of(0L, 100L, 500L, 2_000L, 8_000L, 30_000L, 100_000L, 300_000L, 1_000_000L),
                    () -> 0L, o -> o instanceof Number n && n.longValue() >= 0);   // 작은 수는 파일에서 Integer 로 읽히므로 Number 로 받음
    public static final ModConfigSpec.IntValue PHASE_LOCK_TICKS = B
            .comment("단계가 오른 뒤 점수가 움직이지 않는 시간(틱). 24000 = 20분")
            .defineInRange("phaseLockTicks", 24000, 0, 1_000_000);
    public static final ModConfigSpec.IntValue POINTS_KILL = B
            .comment("감염체가 생물을 죽였을 때 얻는 점수")
            .defineInRange("pointsKill", 2, 0, 10_000);
    public static final ModConfigSpec.IntValue POINTS_INFECT = B
            .comment("생물이 감염체로 되살아났을 때 얻는 점수")
            .defineInRange("pointsInfect", 5, 0, 10_000);
    public static final ModConfigSpec.IntValue POINTS_LOST_KILLED = B
            .comment("플레이어가 감염체를 죽였을 때 잃는 점수(등급이 높은 몹은 나중에 따로 정함)")
            .defineInRange("pointsLostKilled", 1, 0, 10_000);
    static { B.pop(); }

    // ---------- 균사 침투 ----------
    static { B.comment("균사 침투(감염 효과)").push("infection"); }
    public static final ModConfigSpec.DoubleValue INFECTION_CHANCE_PLAYER = B
            .comment("플레이어가 감염체에게 한 번 맞을 때 균사 침투가 쌓일 확률(0~1)")
            .defineInRange("chancePlayer", 0.25, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue INFECTION_CHANCE_MOB = B
            .comment("플레이어가 아닌 생물이 감염체에게 한 번 맞을 때 균사 침투가 쌓일 확률(0~1)")
            .defineInRange("chanceMob", 1.0, 0.0, 1.0);
    public static final ModConfigSpec.IntValue INFECTION_HIT_TICKS = B
            .comment("감염체에게 한 번 맞을 때 붙는 효과 시간(틱)")
            .defineInRange("hitTicks", 2400, 20, 1_000_000);
    public static final ModConfigSpec.IntValue INFECTION_MAX_LEVEL = B
            .comment("효과가 쌓이는 최대 단계(0부터 셈). 이 단계에서 죽으면 감염체로 되살아남")
            .defineInRange("maxLevel", 4, 0, 9);
    public static final ModConfigSpec.IntValue TAKEOVER_TICKS = B
            .comment("머리 기생체가 파고든 숙주가 감염 인간으로 변하기까지 걸리는 시간(틱). 6000 = 5분")
            .defineInRange("takeoverTicks", 6000, 20, 1_000_000);
    public static final ModConfigSpec.IntValue TAKEOVER_RANDOM = B
            .comment("위 시간에 무작위로 더해지는 최대 시간(틱)")
            .defineInRange("takeoverRandom", 2400, 0, 1_000_000);
    public static final ModConfigSpec.DoubleValue HEAD_DROP_CHANCE = B
            .comment("머리가 있는 감염체가 죽을 때 머리 기생체가 떨어져 나올 확률(0~1)")
            .defineInRange("headDropChance", 0.3, 0.0, 1.0);
    public static final ModConfigSpec.IntValue ANTIDOTE_LEVELS = B
            .comment("해독제 하나가 낮추는 단계 수")
            .defineInRange("antidoteLevels", 2, 1, 10);
    static { B.pop(); }

    // ---------- 총소리 (TaCZ) ----------
    static { B.comment("총소리(TaCZ 가 있을 때만 사용)").push("gunfire"); }
    public static final ModConfigSpec.DoubleValue NOISE_RADIUS = B
            .comment("총소리를 듣고 감염체가 몰려오는 거리(블록)")
            .defineInRange("radius", 48.0, 0.0, 256.0);
    public static final ModConfigSpec.DoubleValue NOISE_RADIUS_SUPPRESSED = B
            .comment("소음기를 달았을 때의 거리(블록)")
            .defineInRange("radiusSuppressed", 12.0, 0.0, 256.0);
    public static final ModConfigSpec.IntValue NOISE_MEMORY_TICKS = B
            .comment("소리 난 곳을 기억하고 찾아가는 시간(틱)")
            .defineInRange("memoryTicks", 400, 20, 24000);
    public static final ModConfigSpec.DoubleValue NOISE_SPEED = B
            .comment("소리 난 곳으로 갈 때 속도 배율")
            .defineInRange("speed", 1.15, 0.5, 3.0);
    static { B.pop(); }

    // ---------- 감염 지역 ----------
    static { B.comment("감염 지역(땅이 번지는 감염)").push("spread"); }
    public static final ModConfigSpec.BooleanValue SPREAD_ENABLED = B
            .comment("감염된 잔디가 주변 땅으로 번질지 여부")
            .define("enabled", true);
    public static final ModConfigSpec.IntValue SPREAD_MIN_PHASE = B
            .comment("이 잠식 단계부터 땅이 번진다(0 = 처음부터)")
            .defineInRange("minPhase", 0, 0, 8);
    public static final ModConfigSpec.DoubleValue SPREAD_CHANCE = B
            .comment("감염된 잔디가 무작위 틱마다 옆 땅을 먹을 확률(단계마다 25%씩 빨라짐)")
            .defineInRange("chance", 0.3, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue MOB_SEED_CHANCE = B
            .comment("감염체가 5초마다 발밑 땅을 감염시킬 확률")
            .defineInRange("mobSeedChance", 0.15, 0.0, 1.0);
    public static final ModConfigSpec.IntValue MOB_SEED_MIN_PHASE = B
            .comment("이 잠식 단계부터 감염체가 발밑 땅을 감염시킨다")
            .defineInRange("mobSeedMinPhase", 1, 0, 8);
    public static final ModConfigSpec.DoubleValue SPORE_INFECT_CHANCE = B
            .comment("포자 꽃이 터질 때 근처 생물에게 균사 침투가 쌓일 확률")
            .defineInRange("sporeInfectChance", 0.5, 0.0, 1.0);
    public static final ModConfigSpec.IntValue SPORE_RECHARGE = B
            .comment("포자 꽃이 다시 부풀기까지 걸리는 시간(틱)")
            .defineInRange("sporeRecharge", 600, 20, 72000);
    public static final ModConfigSpec.DoubleValue GOLEM_BLIND_CHARGE_CHANCE = B
            .comment("철골렘이 벽 너머 상대를 감지했을 때, 못 부수는 벽(철 이상)이어도 그대로 돌진할 확률 (2초마다 다시 굴림)")
            .defineInRange("golemBlindChargeChance", 0.25, 0.0, 1.0);
    public static final ModConfigSpec.IntValue MAGGOT_GROW_TICKS = B
            .comment("알구더기가 싸우지 않고 이만큼(틱) 살아남으면 '감염된 기어다니는 놈'으로 탈바꿈. 4800 = 4분")
            .defineInRange("maggotGrowTicks", 4800, 200, 1_000_000);
    static { B.pop(); }

    // ---------- 차원 ----------
    static { B.comment("차원 봉쇄 (구조물 자연 생성 막기는 데이터 태그로 항상 적용)").push("dimensions"); }
    public static final ModConfigSpec.BooleanValue BLOCK_NETHER = B
            .comment("지옥(네더)으로 갈 수 없음 + 네더 차원문이 열리지 않음")
            .define("blockNether", true);
    public static final ModConfigSpec.BooleanValue BLOCK_END = B
            .comment("공허(엔드)로 갈 수 없음")
            .define("blockEnd", true);
    static { B.pop(); }

    // ---------- 인벤토리 ----------
    static { B.comment("타르코프식 격자 인벤토리 (요구 #255)").push("inventory"); }
    public static final ModConfigSpec.BooleanValue GRID_INVENTORY = B
            .comment("E 키로 장비 화면(조끼 · 배낭 격자 + 바닐라 인벤토리)을 엶. 끄면 바닐라 인벤토리 (조끼 · 배낭 내용은 그대로 남음, 창작 모드는 늘 바닐라)")
            .define("gridInventory", true);
    static { B.pop(); }

    // ---------- 인터체인지 v15 (실측 재건축 테스트) ----------
    static { B.comment("인터체인지(몰) v15 — 실측 기반 재건축 테스트").push("interchange"); }
    public static final ModConfigSpec.BooleanValue USE_V15 = B
            .comment("켜면 실측 기반 v15 몰 뼈대(site_v15.bin)를 대신 불러옴. 끄면 기존 몰 그대로 (기본). 바꾼 뒤 월드에 다시 들어가야 적용됨")
            .define("useV15", false);
    static { B.pop(); }
    /** 인터체인지 v15 토글 — 설정 로드 전이면 안전하게 false */
    public static boolean useV15() { try { return USE_V15.get(); } catch (Throwable t) { return false; } }

    // ---------- TaCZ 규칙 ----------
    static { B.comment("TaCZ 총기 규칙 (요구 #253)").push("tacz"); }
    public static final ModConfigSpec.BooleanValue SNIPER_RULE = B
            .comment("저격소총(TaCZ 종류 sniper): 조준해야만 쏠 수 있음 + 쏜 뒤 노리쇠가 저절로 당겨지지 않고 마우스 왼쪽을 한 번 눌러야 장전(볼트식) → 그다음에 다시 쏠 수 있음. 플레이어만")
            .define("sniperAimAndManualBolt", true);
    public static final ModConfigSpec.DoubleValue JAM_CHANCE = B
            .comment("철관 카빈 PK-9 탄 걸림 확률 (한 발마다, 0 = 끔). 걸리면 남은 탄은 탄약으로 돌려받고 재장전으로 풂 (요구 #257)")
            .defineInRange("pk9JamChance", 0.006, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue JAVELIN_DIRECT_DAMAGE = B
            .comment("FGM-148 재블린 미사일: 맞은 대상 피해 (요구 #263)").defineInRange("javelinDirectDamage", 90.0, 0.0, 10000.0);
    public static final ModConfigSpec.DoubleValue JAVELIN_SPLASH_DAMAGE = B
            .comment("재블린 폭발 반경 피해 (가운데 최대, 가장자리 30%)").defineInRange("javelinSplashDamage", 25.0, 0.0, 10000.0);
    public static final ModConfigSpec.DoubleValue JAVELIN_SPLASH_RADIUS = B
            .comment("재블린 폭발 반경 (칸)").defineInRange("javelinSplashRadius", 3.0, 0.5, 16.0);
    public static final ModConfigSpec.BooleanValue JAVELIN_BREAK_BLOCKS = B
            .comment("재블린 미사일이 맞으면 폭발이 블록도 부숨 (기본 켬, 요구 #268)").define("javelinExplosionBreaksBlocks", true);
    public static final ModConfigSpec.DoubleValue JAVELIN_LOCK_SECONDS = B
            .comment("재블린 잠금(록온)에 걸리는 시간 (초) — 사격 키를 누른 채 조준하고 대상을 가운데(10° 안) 두고 있어야 함").defineInRange("javelinHoldLockSeconds", 1.0, 0.2, 20.0);
    public static final ModConfigSpec.DoubleValue JAVELIN_RANGE = B
            .comment("재블린 잠금 · 유도 최대 거리 (칸)").defineInRange("javelinLockRange", 256.0, 16.0, 512.0);
    public static final ModConfigSpec.DoubleValue IGLA_DIRECT_DAMAGE = B
            .comment("9K38 이글라 미사일: 맞은 대상 피해 (요구 #273)").defineInRange("iglaDirectDamage", 260.0, 0.0, 10000.0);
    public static final ModConfigSpec.DoubleValue IGLA_SPLASH_DAMAGE = B
            .comment("이글라 폭발 반경 피해").defineInRange("iglaSplashDamage", 90.0, 0.0, 10000.0);
    public static final ModConfigSpec.DoubleValue IGLA_SPLASH_RADIUS = B
            .comment("이글라 폭발 반경 (칸)").defineInRange("iglaSplashRadius", 6.0, 0.5, 16.0);
    public static final ModConfigSpec.DoubleValue IGLA_LOCK_SECONDS = B
            .comment("이글라 잠금 시간 (초) — 조준한 채 날아다니는 대상을 가운데(20° 안) 두고 있어야 함").defineInRange("iglaLockSeconds", 1.5, 0.2, 20.0);
    public static final ModConfigSpec.DoubleValue IGLA_RANGE = B
            .comment("이글라 잠금 · 유도 최대 거리 (칸)").defineInRange("iglaRange", 384.0, 16.0, 512.0);
    public static final ModConfigSpec.DoubleValue IGLA_SPEED = B
            .comment("이글라 미사일 최고 속도 (초당 칸)").defineInRange("iglaSpeed", 80.0, 10.0, 200.0);
    public static final ModConfigSpec.IntValue PIPE_SHOTGUN_DURABILITY = B
            .comment("사제 파이프 샷건 내구도 — 이만큼 쏘면 부서짐 (요구 #278, SBW 수제 산탄총 24)").defineInRange("pipeShotgunDurability", 24, 1, 10000);
    public static final ModConfigSpec.IntValue PR7_DURABILITY = B
            .comment("철관 저격총 PR-7 내구도 — 이만큼 쏘면 부서짐 (12/11)").defineInRange("pr7Durability", 120, 1, 10000);
    public static final ModConfigSpec.DoubleValue JAVELIN_SPEED = B
            .comment("재블린 미사일 최고 속도 (초당 칸)").defineInRange("javelinSpeed", 60.0, 10.0, 200.0);
    static { B.pop(); }

    // ── 잠식 몹 유지 (요구 #275) ──
    static { B.comment("잠식 몹 유지").push("mobs"); }
    public static final ModConfigSpec.BooleanValue KEEP_MOD_MOBS = B
            .comment("켜면 잠식 몹(감염체 · NPC)이 플레이어가 멀리 가도 사라지지 않음 — 돌아오면 그 자리에 있음 (평화로움 난이도는 원래대로 사라짐)").define("keepModMobs", true);
    static { B.pop(); }

    // ── 감염체 수 조절 (프레임 저하 대응) ──
    static { B.comment("감염체 수 조절 (프레임 저하 대응). 스폰 단계에서 막기 + 주기 정리.").push("mobCull"); }
    public static final ModConfigSpec.BooleanValue MC_ENABLED = B.comment("감염체 수 조절 전체 켜기").define("enabled", true);
    public static final ModConfigSpec.BooleanValue MC_SPAWN_BLOCK = B.comment("주변 감염체가 상한 넘으면 새 자연 스폰 막기").define("spawnBlock", true);
    public static final ModConfigSpec.BooleanValue MC_CLEANUP = B.comment("주기마다 월드 전체 상한 초과분을 먼 것부터 정리").define("cleanup", true);
    public static final ModConfigSpec.IntValue MC_CAP_BASE = B.comment("스폰 막기: 주변 감염체 상한 기본값").defineInRange("spawnCapBase", 40, 0, 1000);
    public static final ModConfigSpec.IntValue MC_CAP_PER_PLAYER = B.comment("스폰 막기: 주변 플레이어 1명당 상한 추가").defineInRange("spawnCapPerPlayer", 5, 0, 200);
    public static final ModConfigSpec.IntValue MC_CHECK_RADIUS = B.comment("스폰 막기: '주변'을 세는 반경(블록)").defineInRange("spawnCheckRadius", 48, 8, 128);
    public static final ModConfigSpec.IntValue MC_WORLD_CAP = B.comment("주기 정리: 한 차원의 감염체 상한(초과분 삭제)").defineInRange("worldCap", 80, 0, 5000);
    public static final ModConfigSpec.IntValue MC_INTERVAL = B.comment("주기 정리 간격(틱, 1200 = 60초)").defineInRange("cleanupIntervalTicks", 1200, 100, 72000);
    static { B.pop(); }

    // ── 블록 엔티티 렌더 성능 (프레임 저하 대응) ──
    static { B.comment("블록 엔티티 렌더 성능").push("blockEntityRender"); }
    public static final ModConfigSpec.BooleanValue BE_CULL = B
            .comment("켜면 잠식 블록 엔티티(기계 · 장치 · 감염 알 · 룰렛 등)를 가까이에서만 그려 먼 곳의 프레임 저하를 줄임").define("cull", true);
    public static final ModConfigSpec.IntValue BE_RENDER_DISTANCE = B
            .comment("블록 엔티티를 그리는 최대 거리(블록). 기본 64에서 줄일수록 프레임이 올라가지만 멀리서 안 보임").defineInRange("renderDistance", 40, 16, 64);
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();

    private EncroachConfig() {}

    /** 설정의 단계별 점수를 안전하게 읽는다(개수가 틀리면 기본값). */
    public static long[] phasePoints() {
        List<? extends Number> l = PHASE_POINTS.get();
        if (l.size() != 9) return new long[]{0, 100, 500, 2_000, 8_000, 30_000, 100_000, 300_000, 1_000_000};
        long[] out = new long[9];
        for (int i = 0; i < 9; i++) out[i] = l.get(i).longValue();
        return out;
    }
}
