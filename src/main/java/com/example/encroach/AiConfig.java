package com.example.encroach;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/**
 * config/encroach-ai.toml — 몹 데이터 통합 문서 2-4절 'AI 공통 규칙 A~L' 의 모든 수치.
 * 키 이름은 문서의 `ai.xxx` 를 [ai] 칸 아래 xxx 로 그대로 씀 (debug_ai 는 맨 위).
 * 시간은 문서대로 초 / 틱을 같이 적음 (20틱 = 1초).
 */
public final class AiConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    private static ModConfigSpec.DoubleValue d(String k, String c, double v, double lo, double hi) { return B.comment(c).defineInRange(k, v, lo, hi); }
    private static ModConfigSpec.IntValue i(String k, String c, int v, int lo, int hi) { return B.comment(c).defineInRange(k, v, lo, hi); }
    private static ModConfigSpec.BooleanValue b(String k, String c, boolean v) { return B.comment(c).define(k, v); }
    @SuppressWarnings("unchecked")
    private static ModConfigSpec.ConfigValue<List<? extends Double>> dl(String k, String c, Double... v) {
        return (ModConfigSpec.ConfigValue<List<? extends Double>>) (Object) B.comment(c).defineList(k, List.of(v), o -> o instanceof Number);
    }
    @SuppressWarnings("unchecked")
    private static ModConfigSpec.ConfigValue<List<? extends Integer>> il(String k, String c, Integer... v) {
        return (ModConfigSpec.ConfigValue<List<? extends Integer>>) (Object) B.comment(c).defineList(k, List.of(v), o -> o instanceof Number);
    }

    /** J. 디버그: 머리 위 상태 글자 · 시야 원뿔 · 경로 입자 */
    public static final ModConfigSpec.BooleanValue DEBUG_AI = b("debug_ai", "J. 머리 위에 '상태 · 대상 · 위협 점수 · 남은 재사용 대기', 시야 원뿔 입자, 경로 선 입자 (시험용)", false);
    public static final ModConfigSpec.BooleanValue ENABLED = b("enabled", "2-4 공통 AI 틀 전체 켜기 (끄면 예전 AI 그대로)", true);

    static { B.comment("2-4절 AI 공통 규칙").push("ai"); }
    // ---- B. 감지
    public static final ModConfigSpec.DoubleValue SIGHT_RANGE = d("sight_range", "B. 시야 기본 거리 (몹의 followRange 가 없을 때)", 24, 4, 128);
    public static final ModConfigSpec.DoubleValue SIGHT_HALF_ANGLE = d("sight_half_angle", "B. 시야각 (± 도, 뒤는 못 봄)", 60, 10, 180);
    public static final ModConfigSpec.DoubleValue CROUCH_MUL = d("crouch_sight_mul", "B. 대상 웅크림 시야 배율", 0.5, 0, 1);
    public static final ModConfigSpec.DoubleValue DARK_MUL = d("dark_sight_mul", "B. 빛 4 이하 시야 배율 (어둠 몹은 1.0)", 0.7, 0, 1);
    public static final ModConfigSpec.IntValue DARK_LIGHT = i("dark_light_level", "B. 이 빛 이하면 어두운 곳", 4, 0, 15);
    public static final ModConfigSpec.DoubleValue INVIS_MUL = d("invisible_sight_mul", "B. 투명 효과 시야 배율", 0.2, 0, 1);
    public static final ModConfigSpec.DoubleValue NIGHT_SIGHT = d("night_sight_mul", "B. 밤 · 대상이 어두운 곳: 시야 배율", 0.8, 0, 2);
    public static final ModConfigSpec.DoubleValue NIGHT_HEARING = d("night_hearing_mul", "B. 밤 · 대상이 어두운 곳: 소리 반경 배율", 1.3, 0, 3);
    public static final ModConfigSpec.IntValue BRIGHT_LIGHT = i("bright_light_level", "B. 대상 칸 블록 빛이 이 이상이면 밝은 곳 (손에 빛나는 아이템도 밝은 곳)", 10, 0, 15);
    public static final ModConfigSpec.DoubleValue STEALTH_SIGHT = d("stealth_sight_per_level", "B. 은신 레벨당 시야 감지 거리 −", 0.04, 0, 0.2);
    public static final ModConfigSpec.DoubleValue STEALTH_STEP = d("stealth_step_per_level", "B. 은신 레벨당 발소리 반경 −", 0.05, 0, 0.2);
    public static final ModConfigSpec.IntValue STEALTH_MAX = i("stealth_max_level", "B. 은신 최대 레벨", 10, 0, 50);
    public static final ModConfigSpec.BooleanValue TOUCH_SENSE = b("touch_sense", "B (문서 밖 추가 규칙): 1.5칸 안은 몸이 닿아 시야각 · 빛과 상관없이 알아챔. 응집체 · 머리 없는 감염체는 제외 (자기 진동 규칙)", true);
    public static final ModConfigSpec.DoubleValue TOUCH_RANGE = d("touch_sense_range", "B: 몸이 닿아 알아채는 거리", 1.5, 0, 4);
    public static final ModConfigSpec.IntValue SENSE_INTERVAL = i("sense_interval", "B. 대상이 없을 때 감지 검사 주기 (틱)", 10, 1, 100);
    // 소리 반경
    public static final ModConfigSpec.DoubleValue N_GUN = d("noise_gunfire", "B. 총성 반경", 48, 0, 256);
    public static final ModConfigSpec.DoubleValue N_GUN_SUP = d("noise_gunfire_suppressed", "B. 소음기 총성 반경", 16, 0, 256);
    public static final ModConfigSpec.DoubleValue N_EXPLOSION = d("noise_explosion", "B. 폭발 반경", 32, 0, 256);
    public static final ModConfigSpec.DoubleValue N_BREAK = d("noise_block_break", "B. 블록 부수기 반경 (유리 깨짐 포함)", 12, 0, 128);
    public static final ModConfigSpec.DoubleValue N_DOOR = d("noise_door", "B. 문 여닫기 · 문 두드리기 반경", 10, 0, 128);
    public static final ModConfigSpec.DoubleValue N_SPRINT = d("noise_sprint", "B. 달리기 발소리 반경", 8, 0, 64);
    public static final ModConfigSpec.DoubleValue N_FASTRUN = d("noise_fastrun", "B. 빠른 달리기 발소리 반경 (요구 #234, 6틱마다)", 14, 0, 64);
    public static final ModConfigSpec.DoubleValue N_WALK = d("noise_walk", "B. 걷기 발소리 반경 (웅크림 0)", 4, 0, 64);
    public static final ModConfigSpec.DoubleValue N_LAND = d("noise_landing", "B. 착지 발소리 반경 (3칸 이상 떨어졌을 때)", 8, 0, 64);
    public static final ModConfigSpec.DoubleValue N_PARKOUR = d("noise_parkour", "B. 파쿠르(뛰어넘기 · 기어오르기 · 벽 차기) 소리 반경 (요구 #237)", 10, 0, 64);
    public static final ModConfigSpec.DoubleValue N_SLIDE = d("noise_slide", "B. 슬라이딩 소리 반경 (요구 #237)", 9, 0, 64);
    public static final ModConfigSpec.DoubleValue WALL_LOSS = d("noise_wall_loss", "B. 벽 한 겹(단단한 블록)마다 소리 반경 −", 0.25, 0, 1);
    // 경보
    public static final ModConfigSpec.BooleanValue ALERT = b("alert_share", "B. 대상을 처음 본 개체가 같은 편에게 위치를 알림", true);
    // ---- C. 기억 · 위협
    public static final ModConfigSpec.IntValue MEMORY_SLOTS = i("memory_slots", "C. 대상 기억 목록 최대 수", 4, 1, 16);
    public static final ModConfigSpec.IntValue MEMORY_SECONDS = i("memory_seconds", "C. 마지막으로 본 뒤 기억 유지 (초, 몹 표가 덮어씀)", 30, 1, 3600);
    public static final ModConfigSpec.DoubleValue SWITCH_RATIO = d("target_switch_ratio", "C. 새 후보 점수가 지금 대상의 이 배수 이상일 때만 대상 바꿈", 1.5, 1, 10);
    public static final ModConfigSpec.IntValue SWITCH_LOCK = i("target_lock_ticks", "C. 대상을 바꾼 뒤 고정 (틱)", 60, 0, 1200);
    public static final ModConfigSpec.DoubleValue T_DAMAGE = d("threat_damage_mul", "C. 위협: 나에게 준 피해 ×", 2, 0, 100);
    public static final ModConfigSpec.DoubleValue T_NEAR = d("threat_near", "C. 위협: 가까움 (이 값 − 거리, 0 이상)", 10, 0, 100);
    public static final ModConfigSpec.DoubleValue T_GUN = d("threat_gunfire", "C. 위협: 총성 (10초 동안)", 5, 0, 100);
    public static final ModConfigSpec.DoubleValue T_LOWHP = d("threat_low_health", "C. 위협: 체력 50% 이하 보너스", 3, 0, 100);
    public static final ModConfigSpec.DoubleValue T_MARK = d("threat_mark", "C. 위협: 표식 (원한 · 음파 표식 · 보복)", 20, 0, 100);
    public static final ModConfigSpec.BooleanValue FACTION_WAR = b("faction_war", "C. 감염체 ↔ 세력 NPC(ACR · 국가 무장 NPC) 가 플레이어 없이도 싸움", true);
    // ---- D. 길찾기 · 막힘
    public static final ModConfigSpec.IntValue STUCK_TICKS = i("stuck_ticks", "D. 이 틱 동안 0.5칸 미만 진전이면 막힘", 20, 5, 200);
    public static final ModConfigSpec.IntValue STUCK_FAILS = i("stuck_fails", "D. 막힘이 이 횟수 연속이면 대체 행동", 3, 1, 20);
    public static final ModConfigSpec.IntValue DOOR_MOBS = i("door_break_mobs", "D. 나무 문을 부수려면 문 1블록 안에 모여야 하는 감염체 수", 3, 1, 20);
    public static final ModConfigSpec.DoubleValue DOOR_RADIUS = d("door_break_radius", "D. 문 기준 거리 (블록)", 1, 0.5, 4);
    public static final ModConfigSpec.IntValue DOOR_TICKS = i("door_break_ticks", "D. 두드려 부수는 시간 (틱, 300 = 15초)", 300, 20, 12000);
    public static final ModConfigSpec.IntValue DOOR_KNOCK = i("door_knock_interval", "D. 두드리는 간격 (틱)", 20, 5, 200);
    public static final ModConfigSpec.IntValue DOOR_RESET = i("door_progress_reset", "D. 모인 수가 모자란 채 이 틱이 지나면 진행도 0 (200 = 10초)", 200, 20, 12000);
    public static final ModConfigSpec.BooleanValue IRON_DOOR = b("iron_door_breakable", "D. 철문 · 철 다락문도 부서짐 (기본 끔 — 파괴 불가)", false);
    public static final ModConfigSpec.BooleanValue GOLEM_IRON_DOOR = b("golem_iron_door_breakable", "D. 확인 사항 1: 감염된 철골렘만 철문을 부숨 (기본 끔 — 공통 규칙 우선)", false);
    public static final ModConfigSpec.BooleanValue GLASS = b("glass_break", "D. 감염 인간 계열이 유리 · 유리판 · 색유리를 깸", true);
    public static final ModConfigSpec.IntValue GLASS_TICKS = i("glass_break_ticks", "D. 유리를 두드려 깨는 시간 (틱)", 40, 1, 1200);
    public static final ModConfigSpec.DoubleValue GLASS_HARD = d("glass_max_hardness", "D. 경도가 이 값 이상인 유리(다른 모드 강화 유리)는 안 깸", 3, 0, 100);
    public static final ModConfigSpec.DoubleValue FLIER_STUN_SPEED = d("flier_stun_speed_mul", "L. 비행 몹이 경직될 때 속도 배율 (가로 0 으로 멈추지 않고 이만큼만 줄임)", 0.3, 0, 1);
    public static final ModConfigSpec.BooleanValue PILE = b("pile_enabled", "D. 몸 쌓기 (높은 곳 대응)", true);
    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> PILE_COUNTS = il("pile_tier_counts", "D. 1~5단을 쌓는 데 필요한 모인 수 (대상 아래 반경 6칸)", 4, 8, 15, 25, 40);
    public static final ModConfigSpec.IntValue PILE_MAX = i("pile_max_tiers", "D. 최대 단 수", 5, 1, 10);
    public static final ModConfigSpec.DoubleValue PILE_SECONDS = d("pile_tier_seconds", "D. 한 마리가 아래 개체를 밟고 올라서는 데 (초, 위층일수록 ×1.25씩 느림 · 최대 2초)", 1.2, 0.1, 30);
    public static final ModConfigSpec.DoubleValue PILE_MIN_HEIGHT = d("pile_min_height", "D. 대상이 땅에서 이 높이 이상이면 몸 쌓기 대상", 3, 1, 20);
    public static final ModConfigSpec.DoubleValue PILE_START_XZ = d("pile_start_horizontal", "D. 몸 쌓기 시작: 대상과의 가로 거리가 이 안 (칸)", 3, 0.5, 16);
    public static final ModConfigSpec.DoubleValue PILE_START_SECONDS = d("pile_start_seconds", "D. 몸 쌓기 시작: 닿는 길 없음이 이만큼 이어지면 (초)", 2, 0, 30);
    public static final ModConfigSpec.DoubleValue PILE_RADIUS = d("pile_gather_radius", "D. 모인 수를 세는 반경", 6, 2, 24);
    public static final ModConfigSpec.IntValue PILE_LIMIT = i("pile_max_mobs", "D. 더미 하나 최대 마리 수", 40, 4, 100);
    public static final ModConfigSpec.DoubleValue PILE_CALL = d("pile_call_radius", "D. 쌓인 무리가 동료를 부르는 소리 반경", 24, 0, 128);
    public static final ModConfigSpec.IntValue REPATH_TICKS = i("repath_min_ticks", "D. 같은 몹의 경로 재계산 최소 간격 (틱)", 10, 1, 100);
    // ---- E. 무리 · 토큰 · 우두머리
    public static final ModConfigSpec.IntValue RANGED_TOKENS = i("ranged_tokens", "E. 한 대상에게 동시에 원거리 공격하는 수 (근접 토큰은 K 표)", 2, 1, 20);
    public static final ModConfigSpec.DoubleValue TOKEN_LARGE_WIDTH = d("token_large_width", "E. 히트박스 폭이 이 이상이면 토큰 2개", 2, 0.5, 10);
    public static final ModConfigSpec.DoubleValue SEPARATION = d("separation_force", "E. 같은 편끼리 비켜 가는 힘", 0.05, 0, 1);
    public static final ModConfigSpec.IntValue LEADER_STAGE = i("leader_stage", "E. 이 잠식 단계부터 감염된 철골렘이 우두머리", 4, 0, 8);
    public static final ModConfigSpec.DoubleValue LEADER_RADIUS = d("leader_radius", "E. 우두머리를 따르는 거리", 24, 4, 128);
    public static final ModConfigSpec.IntValue LEADER_FOLLOWERS = i("leader_max_followers", "E. 따르는 최대 수", 20, 1, 200);
    public static final ModConfigSpec.DoubleValue LEADER_CALL = d("leader_call_radius", "E. 우두머리 포효 경보 반경", 32, 4, 128);
    public static final ModConfigSpec.DoubleValue LEADER_DEATH_SCATTER = d("leader_death_scatter", "E. 우두머리가 죽으면 흩어지는 시간 (초)", 5, 0, 120);
    // ---- F. 보스 거리별 기술
    public static final ModConfigSpec.DoubleValue BOSS_FAR = d("boss_far_distance", "F. 이 거리 밖에서 5초 안에 보스를 맞힌 플레이어 = 원거리", 10, 2, 128);
    public static final ModConfigSpec.DoubleValue BOSS_NEAR = d("boss_near_distance", "F. 이 거리 안 = 근접", 4, 1, 64);
    public static final ModConfigSpec.DoubleValue BOSS_WEIGHT = d("boss_range_weight", "F. 거리에 맞는 기술 가중 배율", 2, 1, 10);
    // ---- G. 포기 · 포위 대기
    public static final ModConfigSpec.DoubleValue GIVEUP_RANGE = d("giveup_range_mul", "G. 대상이 followRange × 이 배수 밖이면", 1.5, 1, 10);
    public static final ModConfigSpec.IntValue GIVEUP_SECONDS = i("giveup_seconds", "G. 그 상태로 이 초가 지나면 추적 포기", 10, 1, 600);
    public static final ModConfigSpec.IntValue SEARCH_SECONDS = i("search_seconds", "G. 놓친 뒤 찾기 시간 (초)", 8, 1, 600);
    public static final ModConfigSpec.IntValue SIEGE_SECONDS = i("siege_wait_seconds", "G. 들어갈 길이 없을 때 건물 둘레에서 기다리는 시간 (초)", 180, 0, 3600);
    public static final ModConfigSpec.DoubleValue SIEGE_MIN = d("siege_radius_min", "G. 포위 대기 반경 (안)", 6, 1, 64);
    public static final ModConfigSpec.DoubleValue SIEGE_MAX = d("siege_radius_max", "G. 포위 대기 반경 (밖)", 10, 2, 64);
    public static final ModConfigSpec.BooleanValue WINDOW_SCARE = b("window_scare", "G. 창문 공포 연출", true);
    public static final ModConfigSpec.IntValue WINDOW_INTERVAL = i("window_scare_interval", "G. 같은 대상에게 최소 간격 (초)", 40, 1, 3600);
    public static final ModConfigSpec.IntValue WINDOW_MAX = i("window_scare_max", "G. 대기 한 번에 최대 횟수", 3, 0, 50);
    // ---- H. 환경
    public static final ModConfigSpec.DoubleValue SWIM_MUL = d("land_swim_mul", "H. 지상 감염체 헤엄 속도 배율", 0.5, 0, 1);
    public static final ModConfigSpec.BooleanValue BOAT_RAM = b("boat_ram", "H. 보트 뒤집기 (아코로카무이 · 조수 아가리 · 울음 돌고래 · 심연의 장로)", true);
    public static final ModConfigSpec.IntValue BOAT_HITS = i("boat_ram_hits", "H. 이 횟수 들이받으면 보트가 뒤집힘", 3, 1, 20);
    public static final ModConfigSpec.IntValue BOAT_HITS_ELDER = i("boat_ram_hits_elder", "H. 심연의 장로는 이 횟수", 1, 1, 20);
    public static final ModConfigSpec.IntValue BOAT_CD = i("boat_ram_cooldown", "H. 들이받기 재사용 (틱)", 80, 1, 2400);
    public static final ModConfigSpec.IntValue BOAT_CD_ELDER = i("boat_ram_cooldown_elder", "H. 장로 재사용 (틱)", 160, 1, 2400);
    public static final ModConfigSpec.IntValue BOAT_RESET = i("boat_ram_reset", "H. 이 틱 동안 안 맞으면 횟수 0", 400, 20, 24000);
    public static final ModConfigSpec.BooleanValue LIVESTOCK = b("livestock_rebirth", "H. 감염체에게 죽은 가축이 감염 가축으로 되살아남", true);
    public static final ModConfigSpec.DoubleValue LIVESTOCK_CHANCE = d("livestock_rebirth_chance", "H. 기본 확률", 0.35, 0, 1);
    public static final ModConfigSpec.DoubleValue LIVESTOCK_PER = d("livestock_rebirth_per_stage", "H. 잠식 단계 1마다 +", 0.05, 0, 1);
    public static final ModConfigSpec.DoubleValue LIVESTOCK_MAX = d("livestock_rebirth_max", "H. 최대 확률", 0.75, 0, 1);
    public static final ModConfigSpec.IntValue LIVESTOCK_DELAY = i("livestock_rebirth_ticks", "H. 경련 뒤 일어나기까지 (틱)", 60, 1, 1200);
    // ---- I. 성능
    public static final ModConfigSpec.IntValue PATH_BUDGET = i("path_budget", "I. 한 틱에 서버 전체 새 경로 계산 최대 수 (몸 쌓기 · 포위 대기 이동)", 8, 1, 200);
    public static final ModConfigSpec.DoubleValue FAR_PLAYER = d("far_player_distance", "I. 플레이어가 이 거리 밖이면 공통 AI 처리를 4틱에 한 번", 64, 16, 512);
    // ---- K. 잠식 단계 연동 (0 ~ 8단계, 9칸)
    public static final ModConfigSpec.BooleanValue STAGE = b("stage_scaling", "K. 잠식 단계가 오를수록 AI 가 강해짐", true);
    public static final ModConfigSpec.ConfigValue<List<? extends Double>> K_SENSE = dl("stage_sense_mul", "K. 감지 거리 배율 (시야 · 청각 · 냄새)", 0.85, 0.90, 0.95, 1.00, 1.05, 1.10, 1.15, 1.20, 1.25);
    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> K_REACT = il("stage_reaction_ticks", "K. 반응 지연 (처음 본 뒤 추격 시작까지 틱)", 12, 11, 10, 9, 8, 7, 6, 5, 4);
    public static final ModConfigSpec.ConfigValue<List<? extends Double>> K_MEMORY = dl("stage_memory_mul", "K. 대상 기억 · 찾기 시간 배율", 0.7, 0.8, 0.9, 1.0, 1.1, 1.2, 1.35, 1.5, 1.7);
    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> K_TOKENS = il("stage_melee_tokens", "K. 동시 근접 공격 수", 2, 2, 3, 3, 3, 4, 4, 4, 5);
    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> K_ALERT = il("stage_alert_radius", "K. 경보 반경", 12, 14, 16, 16, 18, 20, 22, 24, 28);
    public static final ModConfigSpec.ConfigValue<List<? extends Double>> K_COOLDOWN = dl("stage_cooldown_mul", "K. 공격 재사용 대기 배율", 1.15, 1.10, 1.05, 1.00, 0.97, 0.94, 0.91, 0.88, 0.85);
    public static final ModConfigSpec.IntValue K_SURROUND = i("stage_surround_from", "K. 이 단계부터 포위 (0~1단계는 각자 정면으로)", 2, 0, 9);
    public static final ModConfigSpec.IntValue K_DETOUR = i("stage_detour_from", "K. 이 단계부터 막힘 시 다른 길 탐색 반경 ×1.5", 4, 0, 9);
    public static final ModConfigSpec.IntValue K_CHAIN = i("stage_alert_chain_from", "K. 이 단계부터 경보 받은 개체도 한 번 더 전달 (사슬 2단)", 5, 0, 9);
    public static final ModConfigSpec.IntValue K_PREDICT = i("stage_predict_from", "K. 이 단계부터 놓친 대상의 이동 방향을 예측해 찾음", 6, 0, 9);
    public static final ModConfigSpec.IntValue K_CROUCH = i("stage_crouch_from", "K. 이 단계부터 웅크림 보정이 약해짐", 7, 0, 9);
    public static final ModConfigSpec.DoubleValue K_CROUCH_MUL = d("stage_crouch_mul", "K. 그때 웅크림 시야 배율", 0.65, 0, 1);
    public static final ModConfigSpec.IntValue K_HIDE = i("stage_hide_memory_from", "K. 이 단계부터 대상이 자주 숨는 자리를 기억", 8, 0, 9);
    public static final ModConfigSpec.IntValue K_HIDE_MIN = i("stage_hide_memory_count", "K. 같은 곳(반경 6)으로 이 횟수 이상 숨으면 기억", 3, 1, 20);
    public static final ModConfigSpec.IntValue K_HIDE_MIN_SEC = i("stage_hide_memory_seconds", "K. 숨는 자리 기억 시간 (초)", 1800, 1, 86400);
    // ---- L. 맞은 부위 반응
    public static final ModConfigSpec.BooleanValue HIT_ZONES = b("hit_zone_reactions", "L. 맞은 부위 반응 (일반 몹만)", true);
    public static final ModConfigSpec.IntValue HEADSHOT_STUN = i("headshot_stun_ticks", "L. 헤드샷 경직 (틱)", 10, 0, 200);
    public static final ModConfigSpec.IntValue HEADSHOT_IMMUNE = i("headshot_immune_ticks", "L. 경직 뒤 다시 경직되지 않는 시간 (틱)", 60, 0, 1200);
    public static final ModConfigSpec.DoubleValue LEG_SLOW = d("leg_slow", "L. 다리: 이동 속도 −", 0.3, 0, 1);
    public static final ModConfigSpec.DoubleValue LEG_SLOW_MAX = d("leg_slow_max", "L. 다리: 다시 맞으면 최대 −", 0.4, 0, 1);
    public static final ModConfigSpec.DoubleValue ARM_CD = d("arm_cooldown_mul", "L. 팔: 공격 재사용 대기 배율", 1.25, 1, 5);
    public static final ModConfigSpec.IntValue ARM_WINDUP = i("arm_windup_ticks", "L. 팔: 예비 동작 +틱", 3, 0, 40);
    public static final ModConfigSpec.DoubleValue ZONE_SECONDS = d("hit_zone_seconds", "L. 팔 · 다리 반응 지속 (초)", 5, 0, 120);
    public static final ModConfigSpec.DoubleValue HEAD_FRACTION = d("head_fraction", "L. 머리 = 히트박스 위 이 비율", 0.22, 0, 1);
    public static final ModConfigSpec.DoubleValue LEG_FRACTION = d("leg_fraction", "L. 다리 = 히트박스 아래 이 비율", 0.37, 0, 1);
    public static final ModConfigSpec.DoubleValue ARM_FRACTION = d("arm_fraction", "L. 팔 = 몸통 높이 중 가로 바깥쪽 이 비율씩", 0.25, 0, 0.5);
    static { B.pop(); }

    // ================================================================== 2단계: 몹별 'AI 상세' — 지상 기본 감염체
    static { B.comment("감염 인간 (infected_human) AI 상세").push("human"); }
    public static final ModConfigSpec.DoubleValue H_SIGHT = d("sight", "시야 거리", 24, 1, 128);
    public static final ModConfigSpec.DoubleValue H_START = d("attack_start", "근접 공격 시작 거리 (내 몸 중심 → 대상 몸 가장자리)", 1.6, 0.5, 6);
    public static final ModConfigSpec.DoubleValue H_RING = d("token_wait_ring", "토큰이 없을 때 으르렁거리며 기다리는 거리", 2.5, 1, 8);
    public static final ModConfigSpec.DoubleValue H_LIVESTOCK_FREE = d("livestock_no_player_radius", "가축은 플레이어가 이 거리 안에 없을 때만 노림", 10, 0, 64);
    public static final ModConfigSpec.IntValue H_SWARM_MOBS = i("swarm_alert_mobs", "이 수 이상 모이면 (8칸 안) 경보 반경을 넓힘", 3, 1, 50);
    public static final ModConfigSpec.DoubleValue H_SWARM_RADIUS = d("swarm_alert_radius", "그때 경보 반경 (최소)", 16, 1, 128);
    public static final ModConfigSpec.IntValue H_MERGE_MOBS = i("merge_mobs", "츠치코로비 합체 후보: 이 수 이상이 4칸 안에 모이면", 7, 2, 50);
    public static final ModConfigSpec.DoubleValue H_MERGE_RADIUS = d("merge_radius", "합체 후보 반경", 4, 1, 16);
    public static final ModConfigSpec.DoubleValue H_MERGE_PULL = d("merge_pull", "합체 조건 중 서로 가까이 붙으려는 힘", 0.02, 0, 1);
    static { B.pop(); }
    static { B.comment("기는 감염체 (infected_crawler) AI 상세").push("crawler"); }
    public static final ModConfigSpec.DoubleValue C_SIGHT = d("sight", "시야 거리 (눈높이가 낮아 반 블록 턱 · 울타리 너머 못 봄)", 16, 1, 128);
    public static final ModConfigSpec.DoubleValue C_START = d("attack_start", "발목 물기 시작 거리", 1.2, 0.3, 6);
    public static final ModConfigSpec.DoubleValue C_BELOW = d("hit_below", "판정 높이: 내 발 아래", 0.5, 0, 3);
    public static final ModConfigSpec.DoubleValue C_ABOVE = d("hit_above", "판정 높이: 내 발 위 (대상이 웅크려도 그대로)", 0.8, 0, 3);
    public static final ModConfigSpec.DoubleValue C_AMBUSH = d("ambush_chance", "대상이 없을 때 엎드려 매복할 확률 (쉬는 틈마다)", 0.3, 0, 1);
    public static final ModConfigSpec.DoubleValue C_WAKE = d("ambush_wake_radius", "이 거리 안 발소리에 깸", 6, 0, 32);
    public static final ModConfigSpec.IntValue C_SEARCH = i("search_seconds", "찾기 시간 (느려서 김)", 12, 1, 600);
    static { B.pop(); }
    static { B.comment("머리 없는 감염체 (headless) AI 상세 — 눈 · 귀 대신 발소리 · 진동").push("headless"); }
    public static final ModConfigSpec.DoubleValue HL_STEP_MUL = d("step_hearing_mul", "발소리 반경 배율 (걷기 6 · 달리기 12)", 1.5, 0, 5);
    public static final ModConfigSpec.IntValue HL_LOSE = i("lose_ticks", "대상이 소리를 안 내면 이 틱 뒤 위치를 잃음", 40, 1, 1200);
    public static final ModConfigSpec.DoubleValue HL_VIBRATION = d("vibration_range", "이 거리 안은 진동으로 항상 감지 (웅크려 멈춰도)", 1.5, 0, 6);
    public static final ModConfigSpec.DoubleValue HL_FOLLOW = d("follow_range", "추적 거리", 10, 1, 64);
    public static final ModConfigSpec.DoubleValue HL_LEAP_MIN = d("leap_min", "덮쳐 붙잡기 최소 거리", 2.5, 0, 16);
    public static final ModConfigSpec.DoubleValue HL_LEAP_MAX = d("leap_max", "덮쳐 붙잡기 최대 거리", 5, 0.5, 16);
    public static final ModConfigSpec.DoubleValue HL_LEAP_DY = d("leap_height", "높이 차 ± 이내", 1.5, 0, 8);
    public static final ModConfigSpec.IntValue HL_LEAP_CD = i("leap_cooldown", "덮치기 재사용 (틱)", 120, 0, 2400);
    public static final ModConfigSpec.DoubleValue HL_HELD_THREAT = d("held_threat", "붙잡힌 대상을 노리는 다른 감염체의 위협 +", 10, 0, 100);
    public static final ModConfigSpec.IntValue HL_SEARCH = i("search_seconds", "찾기 시간", 6, 1, 600);
    public static final ModConfigSpec.IntValue HL_FALL_TICKS = i("hold_end_fall_ticks", "붙잡기가 끝난 뒤 고꾸라짐 (STUNNED, 틱)", 20, 0, 200);
    public static final ModConfigSpec.IntValue HL_GETUP_TICKS = i("hold_end_getup_ticks", "고꾸라진 뒤 일어남 (틱) — 이동 · 공격 없음", 40, 0, 200);
    static { B.pop(); }
    static { B.comment("갈라진 감염체 (splitface) AI 상세").push("splitface"); }
    public static final ModConfigSpec.DoubleValue S_SIGHT = d("sight", "시야 거리 (눈이 여러 개)", 28, 1, 128);
    public static final ModConfigSpec.DoubleValue S_FOV = d("sight_half_angle", "시야각 ±", 75, 10, 180);
    public static final ModConfigSpec.DoubleValue S_START = d("attack_start", "낫 내려찍기 시작 거리", 1.8, 0.5, 6);
    public static final ModConfigSpec.DoubleValue S_SWEEP_ANGLE = d("sweep_side_angle", "대상이 정면 이 각도 밖이면 옆 휘두르기 가중", 30, 0, 180);
    public static final ModConfigSpec.DoubleValue S_SWEEP_MUL = d("sweep_weight", "옆 휘두르기 가중 (옆 · 둘러싸였을 때)", 2, 1, 10);
    public static final ModConfigSpec.DoubleValue S_BITE_HP = d("bite_health", "자기 체력이 이 비율 이하면 물어뜯기 가중", 0.6, 0, 1);
    public static final ModConfigSpec.DoubleValue S_BITE_MUL = d("bite_weight", "물어뜯기 가중", 2, 1, 10);
    public static final ModConfigSpec.DoubleValue S_RECENT = d("recent_weight", "방금 쓴 공격 가중", 0.3, 0, 1);
    public static final ModConfigSpec.DoubleValue S_BURST_MIN = d("gap_close_min", "갭 클로저: 대상이 이 거리부터", 2, 0, 16);
    public static final ModConfigSpec.DoubleValue S_BURST_MAX = d("gap_close_max", "갭 클로저: 이 거리까지 멀어질 때", 3.5, 0, 16);
    public static final ModConfigSpec.DoubleValue S_BURST_MUL = d("gap_close_speed", "갭 클로저 속도 배율", 1.4, 1, 5);
    public static final ModConfigSpec.IntValue S_BURST_TICKS = i("gap_close_ticks", "갭 클로저 지속 (틱)", 10, 1, 200);
    public static final ModConfigSpec.IntValue S_BURST_CD = i("gap_close_cooldown", "갭 클로저 재사용 (틱)", 40, 0, 1200);
    static { B.pop(); }
    static { B.comment("머리 기생체 · 갈라진 머리 기생체 (head_crawler · split_head) AI 상세 — 싸우지 않음, 숙주 찾기").push("head_crawler"); }
    public static final ModConfigSpec.DoubleValue HC_HOST = d("host_sense", "숙주 후보 감지 (시야)", 24, 1, 128);
    public static final ModConfigSpec.DoubleValue HC_THREAT = d("threat_sense", "위협(플레이어 · 무장 NPC) 감지", 12, 1, 64);
    public static final ModConfigSpec.DoubleValue HC_FLEE = d("flee_radius", "위협이 이 거리 안이면 도망 (위협 반대 + 숙주 쪽 섞음)", 6, 1, 32);
    public static final ModConfigSpec.DoubleValue HC_FLEE_HOST = d("flee_host_mix", "도망 방향에 숙주 쪽을 섞는 비율", 0.35, 0, 1);
    public static final ModConfigSpec.DoubleValue HC_NPC_HP = d("armed_npc_host_health", "무장 NPC 는 체력이 이 비율 이하로 쓰러지면 숙주 후보 (Q-018)", 0.3, 0, 1);
    public static final ModConfigSpec.DoubleValue HC_SPLIT_CHARGE = d("split_head_charge", "갈라진 머리 기생체: 숙주가 이 거리 안이면 위협이 있어도 돌진", 8, 0, 64);
    public static final ModConfigSpec.IntValue HC_HIDE_LIGHT = i("hide_light", "숙주가 없으면 이 빛 이하인 곳에 숨어 기다림", 4, 0, 15);
    public static final ModConfigSpec.IntValue HC_HIDE_RADIUS = i("hide_radius", "숨을 곳을 찾는 반경", 16, 2, 64);
    static { B.pop(); }

    // ================================================================ 3단계
    static { B.comment("지키닌키 (corpse_glutton) AI 상세 — 시체 청소부").push("corpse_glutton"); }
    public static final ModConfigSpec.DoubleValue GL_SIGHT = d("sight", "시야 거리", 24, 1, 128);
    public static final ModConfigSpec.DoubleValue GL_SMELL = d("smell_range", "냄새 거리 (벽 통과): 피 흘리는 대상(체력 50% 이하) · 다친 동족", 32, 0, 128);
    public static final ModConfigSpec.DoubleValue GL_SMELL_LOWHP = d("smell_low_health", "이 체력 비율 이하면 '피 흘리는 대상'", 0.5, 0, 1);
    public static final ModConfigSpec.DoubleValue GL_RAIN = d("smell_rain_mul", "비 올 때 냄새 거리 배율", 0.7, 0, 1);
    public static final ModConfigSpec.IntValue GL_MEMORY = i("memory_seconds", "기억 (초) — 놓쳐도 이 시간 동안 냄새 방향으로 추적", 180, 1, 3600);
    public static final ModConfigSpec.DoubleValue GL_CORPSE_FIRST = d("corpse_first_range", "성장 < 최대일 때 이 거리 안 시체를 사냥보다 먼저", 16, 0, 64);
    public static final ModConfigSpec.DoubleValue GL_HUNT_CLOSE = d("hunt_close_range", "단, 대상이 이 거리 안이면 사냥", 6, 0, 32);
    public static final ModConfigSpec.BooleanValue GL_EAT_ANY_HIT = b("eat_interrupt_any_hit", "먹는 중 맞으면 (피해 크기 상관없이) 먹기 중단 → 분노", true);
    public static final ModConfigSpec.DoubleValue GL_RAGE_SPEED = d("rage_speed", "분노 중 이동 속도 + (0.1 = +10%)", 0.1, 0, 2);
    public static final ModConfigSpec.IntValue GL_RAGE_TICKS = i("rage_ticks", "분노 지속 (틱)", 200, 0, 6000);
    public static final ModConfigSpec.DoubleValue GL_KIN_RING = d("kin_wait_ring", "동족이 먹는 시체 둘레에서 맴도는 거리", 3, 1, 16);
    public static final ModConfigSpec.BooleanValue GL_PRIORITY = b("corpse_priority", "Q-020 시체 쟁탈 우선순위: 군체의 어머니 > 지키닌키 > 담즙 짐꾼 (높은 쪽이 오면 넘겨줌)", true);
    public static final ModConfigSpec.DoubleValue GL_MOTHER_RANGE = d("mother_corpse_range", "Q-020 군체의 어머니 이 거리 안의 시체는 지키닌키가 포기", 24, 0, 128);
    public static final ModConfigSpec.IntValue GL_RESERVE = i("corpse_reserve_ticks", "시체 예약 유지 (틱) — 가는 동안 매 틱 다시 예약", 40, 1, 1200);
    public static final ModConfigSpec.BooleanValue GL_BATTLE_SMELL = b("battle_smell", "Q-021 전투 뒤 시체 냄새 사건", true);
    public static final ModConfigSpec.IntValue GL_BS_COUNT = i("battle_smell_corpses", "Q-021 이 수 이상 시체가", 5, 1, 100);
    public static final ModConfigSpec.DoubleValue GL_BS_CLUSTER = d("battle_smell_cluster", "Q-021 이 거리 안에 모여", 16, 1, 64);
    public static final ModConfigSpec.IntValue GL_BS_TICKS = i("battle_smell_ticks", "Q-021 이 시간(틱) 넘게 쌓여 있으면 (1200 = 1분)", 1200, 0, 72000);
    public static final ModConfigSpec.DoubleValue GL_BS_RADIUS = d("battle_smell_radius", "Q-021 냄새 반경 (벽 통과)", 64, 1, 512);
    public static final ModConfigSpec.DoubleValue GL_BS_PER = d("battle_smell_per_corpse", "Q-021 기준 수를 넘는 시체 1구당 반경 +", 8, 0, 64);
    public static final ModConfigSpec.DoubleValue GL_BS_MAX = d("battle_smell_max", "Q-021 반경 최대", 96, 1, 512);
    static { B.pop(); }
    static { B.comment("나흐체러 (nachzehrer) AI 상세 — 빛 규칙 · 손빛 반응 (나머지 수치는 encroach-nachzehrer.toml)").push("nachzehrer"); }
    public static final ModConfigSpec.DoubleValue NZ_SIGHT = d("sight", "깨어난 뒤 시야 거리", 20, 1, 128);
    public static final ModConfigSpec.DoubleValue NZ_GUN = d("gunfire_hearing", "총성 듣는 거리 (동굴 울림)", 32, 0, 256);
    public static final ModConfigSpec.DoubleValue NZ_STARE_CONE = d("stare_cone", "시체 흉내 중 '바라봄' 판정: 플레이어 시야각 (±도)", 10, 1, 90);
    public static final ModConfigSpec.IntValue NZ_LIGHT_RED = i("light_limit_red_moon", "Q-022 레드 문 밤에는 이 빛 이상만 피함 (평소 값은 nachzehrer.toml lightLimit 8)", 12, 1, 16);
    public static final ModConfigSpec.BooleanValue NZ_PATH_LIGHT = b("path_avoid_light", "빛 기준 이상 블록으로는 경로를 만들지 않음 (노드 막힘)", true);
    public static final ModConfigSpec.IntValue NZ_EDGE_DARK = i("edge_dark", "밝은 곳 가장자리에서 기다리는 자리의 빛 (이하)", 3, 0, 15);
    public static final ModConfigSpec.IntValue NZ_EDGE_WAIT = i("edge_wait_ticks", "대상이 밝은 곳에 있으면 이만큼 기다린 뒤 HIDE_SEEK", 200, 1, 6000);
    public static final ModConfigSpec.DoubleValue NZ_HIDE_RADIUS = d("hide_radius", "숨기: 이 반경 안 빛 0 자리 중 대상에서 가장 먼 곳", 32, 4, 128);
    public static final ModConfigSpec.BooleanValue NZ_HAND = b("hand_light", "Q-023 손에 든 빛 · 손전등도 빛으로 침", true);
    public static final ModConfigSpec.IntValue NZ_HAND_LEVEL = i("hand_light_level", "Q-023 손빛 밝기", 10, 0, 15);
    public static final ModConfigSpec.DoubleValue NZ_HAND_RADIUS = d("hand_light_radius", "Q-023 빛나는 아이템: 든 사람 둘레 (칸)", 3, 0, 16);
    public static final ModConfigSpec.DoubleValue NZ_TORCH_RANGE = d("flashlight_range", "Q-023 손전등: 정면 거리 (칸)", 6, 0, 32);
    public static final ModConfigSpec.DoubleValue NZ_TORCH_CONE = d("flashlight_cone", "Q-023 손전등: 원뿔 (±도)", 20, 1, 90);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> NZ_TORCH_ITEMS = B.comment("Q-023 손전등으로 칠 아이템 id (TaCZ 총은 레이저 · 전술등 칸에 부착물이 있으면 자동으로 손전등)")
            .defineListAllowEmpty("flashlight_items", List.of(), () -> "", o -> o instanceof String);
    public static final ModConfigSpec.IntValue NZ_RECOIL = i("recoil_back_ticks", "Q-023 비명 뒤 뒷걸음 (틱)", 20, 0, 200);
    public static final ModConfigSpec.IntValue NZ_FLEE = i("recoil_flee_ticks", "Q-023 등을 돌려 기어 달아남 (틱)", 30, 0, 400);
    public static final ModConfigSpec.DoubleValue NZ_AMBUSH_MIN = d("ambush_min", "Q-023 매복 거리 최소 (대상 둘레)", 8, 1, 64);
    public static final ModConfigSpec.DoubleValue NZ_AMBUSH_MAX = d("ambush_max", "Q-023 매복 거리 최대", 12, 1, 64);
    public static final ModConfigSpec.IntValue NZ_AMBUSH_DARK = i("ambush_dark", "Q-023 매복 자리 빛 (이하)", 3, 0, 15);
    public static final ModConfigSpec.IntValue NZ_AMBUSH_MOVE = i("ambush_move_ticks", "Q-023 비추는 동안 매복 자리를 바꾸는 간격 (틱)", 80, 10, 2400);
    public static final ModConfigSpec.IntValue NZ_AMBUSH_GIVEUP = i("ambush_giveup_ticks", "Q-023 이만큼 계속 비추면 HIDE_SEEK", 200, 20, 6000);
    public static final ModConfigSpec.IntValue NZ_LIGHT_OFF = i("light_off_delay", "Q-023 빛이 꺼지고 이만큼 뒤 다시 다가옴 (틱)", 20, 0, 400);
    static { B.pop(); }
    static { B.comment("츠치코로비 (tsuchikorobi) AI 상세 (나머지 수치는 encroach-tsuchikorobi.toml)").push("tsuchikorobi"); }
    public static final ModConfigSpec.DoubleValue TS_SIGHT = d("sight", "시야 거리 (머리 14개 — 시야각 360°)", 32, 1, 128);
    public static final ModConfigSpec.DoubleValue TS_ALLY_ABSORB = d("ally_absorb_chance", "Q-024 깔아뭉갠 감염 인간 계열을 흡수할 확률 (개체마다 닿을 때 1번)", 0.2, 0, 1);
    public static final ModConfigSpec.DoubleValue TS_DOWN_GAIN = d("downhill_gain", "Q-025 내리막 가속 (초당 +)", 0.04, 0, 1);
    public static final ModConfigSpec.DoubleValue TS_DOWN_MAX = d("downhill_max", "Q-025 내리막 최고 속도", 0.7, 0.01, 3);
    public static final ModConfigSpec.IntValue TS_DOWN_AHEAD = i("downhill_ahead", "Q-025 내리막 판정: 앞 이 칸이", 2, 1, 8);
    public static final ModConfigSpec.DoubleValue TS_DOWN_DROP = d("downhill_drop", "Q-025 이만큼 이상 낮으면 내리막", 1, 0.5, 8);
    public static final ModConfigSpec.DoubleValue TS_DOWN_STEER = d("downhill_steer_below", "추격 중 대상이 이만큼(칸) 아래에 있으면 길찾기 대신 대상 방향으로 직접 구름", 1.5, 0.5, 16);
    public static final ModConfigSpec.DoubleValue TS_FALL_MIN = d("fall_min", "Q-025 이 칸 이상 떨어지면 착지 때 자기 피해 + 기절", 4, 1, 64);
    public static final ModConfigSpec.DoubleValue TS_FALL_DMG = d("fall_damage_per_block", "Q-025 낙하 칸당 자기 피해", 3, 0, 100);
    public static final ModConfigSpec.DoubleValue TS_FALL_CAP = d("fall_damage_cap", "Q-025 자기 피해 최대 (최대 체력 비율)", 0.4, 0, 1);
    public static final ModConfigSpec.IntValue TS_STUN = i("fall_stun_ticks", "Q-025 기절 (틱) — 공격 · 이동 없음", 40, 0, 1200);
    public static final ModConfigSpec.DoubleValue TS_STUN_TAKEN = d("stun_damage_taken", "Q-025 기절 중 받는 피해 배율", 1.25, 1, 5);
    public static final ModConfigSpec.IntValue TS_WATER_TICKS = i("water_crawl_ticks", "Q-025 물에 빠지면 기어 나오는 시간 (틱)", 80, 0, 1200);
    public static final ModConfigSpec.DoubleValue TS_WATER_MUL = d("water_crawl_mul", "Q-025 그동안 이동 배율", 0.3, 0, 1);
    public static final ModConfigSpec.DoubleValue TS_TURN = d("turn_per_second", "조향: 초당 최대 회전 = 이 값 × (1 − 속도/기준)", 120, 1, 720);
    public static final ModConfigSpec.DoubleValue TS_TURN_REF = d("turn_reference_speed", "조향 기준 속도", 0.7, 0.05, 3);
    public static final ModConfigSpec.DoubleValue TS_BRAKE_ANGLE = d("brake_angle", "대상이 옆 이 각도 밖으로 벗어나 거리가 벌어지면 급제동", 60, 10, 180);
    public static final ModConfigSpec.DoubleValue TS_BRAKE_SPEED = d("brake_min_speed", "급제동은 이 속도 이상일 때", 0.3, 0, 3);
    public static final ModConfigSpec.DoubleValue TS_DODGE = d("dodge_push", "다른 감염체가 진행 경로(앞 3칸)에서 비켜나는 힘", 0.12, 0, 1);
    public static final ModConfigSpec.DoubleValue TS_HIGH = d("bounce_high", "튀기: 대상이 이만큼 위면 가중 ×3", 1.5, 0, 16);
    public static final ModConfigSpec.IntValue TS_FEW = i("scream_few_allies", "비명: 주변 감염체가 이 수 미만이면 가중 ×2", 3, 0, 100);
    public static final ModConfigSpec.IntValue TS_FUSE_EVERY = i("fuse_check_ticks", "합체 감시 간격 (틱)", 10, 1, 200);
    static { B.pop(); }
    static { B.comment("알프 (alp_mite) AI 상세 (나머지 수치는 encroach-alp.toml)").push("alp_mite"); }
    public static final ModConfigSpec.DoubleValue ALP_RUN = d("sense_chance_run", "달려 지나가면 감지 확률", 1.0, 0, 1);
    public static final ModConfigSpec.DoubleValue ALP_WALK = d("sense_chance_walk", "걸어 지나가면 감지 확률", 0.7, 0, 1);
    public static final ModConfigSpec.DoubleValue ALP_SNEAK = d("sense_chance_sneak", "웅크려 지나가면 감지 확률", 0.3, 0, 1);
    public static final ModConfigSpec.DoubleValue ALP_BOOST = d("latch_boost", "한 마리가 붙으면 근처 다른 알프 감지 범위 +", 0.5, 0, 4);
    public static final ModConfigSpec.IntValue ALP_BOOST_TICKS = i("latch_boost_ticks", "그 지속 (틱)", 600, 0, 12000);
    public static final ModConfigSpec.DoubleValue ALP_BOOST_RADIUS = d("latch_boost_radius", "그 반경", 16, 0, 64);
    public static final ModConfigSpec.IntValue ALP_BACK = i("crawl_back_radius", "CRAWL_BACK: 숨을 벽 · 나무를 찾는 반경", 8, 2, 32);
    public static final ModConfigSpec.IntValue ALP_SHADE = i("shade_light", "그늘 (이 빛 이하) 자리 선호", 10, 0, 15);
    public static final ModConfigSpec.DoubleValue ALP_GAP_MIN = d("spread_min", "무리: 다른 알프와 이 거리 이상 떨어져 숨음", 2, 0, 16);
    public static final ModConfigSpec.DoubleValue ALP_GAP_MAX = d("spread_max", "무리: 이 거리 안에 동료가 있는 자리 선호", 4, 0, 16);
    static { B.pop(); }

    static { B.comment("감염 크리퍼 (infected_creeper) AI 상세 — 4단계").push("infected_creeper"); }
    public static final ModConfigSpec.DoubleValue CR_SIGHT = d("sight", "시야 (칸)", 16, 0, 128);
    public static final ModConfigSpec.DoubleValue CR_GUN = d("hear_gunfire", "총성 듣는 거리", 48, 0, 256);
    public static final ModConfigSpec.DoubleValue CR_FUSE_RANGE = d("fuse_range", "이 거리 안이면 맥동 시작", 3, 0.5, 16);
    public static final ModConfigSpec.IntValue CR_FUSE = i("fuse_ticks", "맥동(예비) 시간 (틱, 30 = 1.5초)", 30, 4, 200);
    public static final ModConfigSpec.DoubleValue CR_CANCEL = d("fuse_cancel_range", "예비 중 대상이 이 거리 밖이면 맥동 멈춤", 5, 1, 32);
    public static final ModConfigSpec.IntValue CR_RETRY = i("fuse_retry_ticks", "맥동을 멈춘 뒤 다시 추격하기까지 (틱)", 40, 0, 400);
    public static final ModConfigSpec.DoubleValue CR_FLANK = d("flank_cost_cut", "Q-027 대상이 정면을 보면 옆으로 돌아 들어가는 경로 비용 감소 (0.3 = −30%)", 0.3, 0, 1);
    public static final ModConfigSpec.DoubleValue CR_FLANK_COS = d("flank_facing_deg", "대상이 크리퍼를 이 각도(도) 안으로 보고 있으면 '정면'", 45, 1, 180);
    public static final ModConfigSpec.BooleanValue CR_WALL = b("wall_press", "Q-028 벽 붙어 터지기 (호드 · 레드 문 중에만)", true);
    public static final ModConfigSpec.DoubleValue CR_WALL_RANGE = d("wall_press_range", "벽 너머 대상이 이 거리 안", 4, 1, 16);
    public static final ModConfigSpec.IntValue CR_WALL_THICK = i("wall_press_thickness", "벽 두께 최대 (칸)", 2, 1, 4);
    public static final ModConfigSpec.IntValue CR_WALL_TICKS = i("wall_press_ticks", "벽에 몸을 문대는 동작 (틱)", 20, 1, 200);
    public static final ModConfigSpec.IntValue CR_WALL_FUSE = i("wall_press_fuse", "벽 쪽으로 부푼 맥동 (틱)", 30, 1, 200);
    public static final ModConfigSpec.DoubleValue CR_WALL_DMG = d("wall_press_damage", "벽 너머 피해 (기본 폭발 피해 기준)", 14, 0, 100);
    public static final ModConfigSpec.DoubleValue CR_WALL_MUL = d("wall_press_mul", "벽 너머 피해 배율", 0.6, 0, 2);
    public static final ModConfigSpec.DoubleValue CR_WALL_RADIUS = d("wall_press_radius", "벽 너머 피해 반경", 3, 0.5, 16);
    public static final ModConfigSpec.DoubleValue CR_JOIN = d("join_fight_radius", "다른 감염체가 대상과 붙어 싸우면 그쪽으로 (반경)", 16, 0, 64);
    public static final ModConfigSpec.IntValue CR_CHUNK_BONUS = i("chunk_bonus_max", "감염체 무리 한가운데서 터지면 살점 추가 최대", 3, 0, 10);
    static { B.pop(); }

    static { B.comment("살점 · 응집체 (flesh_chunk · flesh_amalgam) AI 상세 — 4단계").push("flesh"); }
    public static final ModConfigSpec.DoubleValue AM_VIBRATION = d("vibration_range", "Q-029 응집체: 진동 감지 거리 (걷기 · 달리기 · 착지 · 폭발)", 12, 0, 64);
    public static final ModConfigSpec.DoubleValue AM_MOVE_MIN = d("vibration_move_min", "이 속도(칸/틱) 이상 움직여야 걷기 진동", 0.03, 0, 1);
    public static final ModConfigSpec.IntValue AM_LOSE = i("lose_ticks", "진동이 이만큼 끊기면 위치를 잃음 (틱)", 30, 1, 1200);
    public static final ModConfigSpec.DoubleValue AM_ABSORB_HP = d("absorb_first_health", "체력이 이 비율 이하면 살점 흡수가 최우선", 0.7, 0, 1);
    public static final ModConfigSpec.DoubleValue AM_LASH_FAR = d("lash_far_weight", "대상이 3칸 밖이면 채찍 촉수 가중", 3, 0, 10);
    public static final ModConfigSpec.DoubleValue AM_IDLE_RANGE = d("rest_range", "대상이 이 거리 밖이면 추격 대신 그 자리에서 흡수 · 재생 대기", 24, 4, 128);
    static { B.pop(); }

    static { B.comment("감염된 철골렘 (infected_golem) AI 상세 — 4단계").push("infected_golem"); }
    public static final ModConfigSpec.DoubleValue GO_SIGHT = d("sight", "시야 (칸)", 32, 0, 128);
    public static final ModConfigSpec.DoubleValue GO_GUN = d("hear_gunfire", "총성 듣는 거리", 48, 0, 256);
    public static final ModConfigSpec.DoubleValue GO_THROW_RANGE = d("throw_target_range", "Q-030 던질 곳 찾는 반경 (무리 · 다른 플레이어)", 16, 4, 64);
    public static final ModConfigSpec.IntValue GO_THROW_HORDE = i("throw_horde_min", "던질 무리: 이 수 이상 몰린 곳", 3, 2, 50);
    public static final ModConfigSpec.IntValue GO_THROW_LEAD = i("throw_lead_ticks", "다른 플레이어 쪽: 이동 예측 (틱)", 20, 0, 100);
    public static final ModConfigSpec.DoubleValue GO_HIT_DMG = d("throw_hit_damage", "던져진 사람에 맞은 사람 피해", 6, 0, 100);
    public static final ModConfigSpec.DoubleValue GO_HIT_KB = d("throw_hit_knockback", "맞은 사람 넉백", 1.2, 0, 10);
    public static final ModConfigSpec.IntValue GO_HIT_DOWN = i("throw_hit_down_ticks", "맞은 사람 넘어짐 (구속 III, 틱)", 20, 0, 400);
    public static final ModConfigSpec.DoubleValue GO_THROWN_DMG = d("throw_thrown_damage", "던져진 사람 충돌 피해 (낙하 피해 대신)", 4, 0, 100);
    public static final ModConfigSpec.IntValue GO_HIT_MAX = i("throw_hit_max", "한 번 던질 때 맞는 최대 사람 수", 2, 0, 10);
    public static final ModConfigSpec.DoubleValue GO_HIT_SLOW = d("throw_hit_slow", "첫 충돌 뒤 날아가는 속도 배율", 0.5, 0, 1);
    static { B.pop(); }

    static { B.comment("알구더기 (brood_maggot) AI 상세 — 4단계").push("brood_maggot"); }
    public static final ModConfigSpec.DoubleValue BM_SIGHT = d("sight", "시야 (칸)", 12, 0, 64);
    public static final ModConfigSpec.DoubleValue BM_GUN = d("hear_gunfire", "총성 듣는 거리", 24, 0, 256);
    public static final ModConfigSpec.IntValue BM_LEAP_MAX = i("leap_max_per_target", "한 대상에 동시에 도약하는 최대 수", 3, 1, 20);
    public static final ModConfigSpec.DoubleValue BM_SEP = d("separation", "떼 분리 힘 (서로 겹치지 않게)", 0.04, 0, 1);
    public static final ModConfigSpec.DoubleValue BM_MOTHER = d("mother_range", "군체의 어머니 연계 반경", 24, 0, 128);
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();

    private AiConfig() {}
}
