package com.example.encroach.casino;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/**
 * config/encroach-casino.toml — ㈜임도혁 전용 단말기(태블릿)·룰렛 머신.
 * 관리자 닉네임을 적으면 그 플레이어의 단말기에 [관리자] 메뉴가 생겨 종목마다 열기/닫기 · 배당률 · 최소/최대 베팅 · 다음 판 결과를 정할 수 있다.
 * (단말기에서 바꾼 값은 월드에 저장되어 이 파일의 기본값보다 우선. 시간은 초)
 */
public final class CasinoConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    static { B.comment("관리자").push("admin"); }
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ADMINS = B.comment("관리자 닉네임 목록 (대소문자 무시). 예: [\"Steve\", \"Alex\"]")
            .defineListAllowEmpty("admins", List.of(), () -> "Steve", o -> o instanceof String);
    static { B.pop(); }

    static { B.comment("포인트 (배급표 ↔ 포인트)").push("points"); }
    public static final ModConfigSpec.IntValue RATE = B.comment("배급표 1장 = 포인트").defineInRange("pointsPerTicket", 100, 1, 1_000_000);
    public static final ModConfigSpec.IntValue FEE = B.comment("포인트 → 배급표 환전 수수료(%)").defineInRange("cashOutFeePercent", 10, 0, 95);
    public static final ModConfigSpec.IntValue FIRST_BONUS = B.comment("첫 충전 보너스(%) — 메인화면 광고에 나옴. 0 = 없음").defineInRange("firstChargeBonusPercent", 10, 0, 1000);
    static { B.pop(); }

    static { B.comment("회차 (서버 공용, 모든 플레이어가 같은 판을 봄)").push("rounds"); }
    public static final ModConfigSpec.IntValue HORSE_BET = B.comment("경마: 베팅 시간").defineInRange("horseBetSeconds", 90, 10, 3600);
    public static final ModConfigSpec.IntValue HORSE_RUN = B.comment("경마: 경주 시간").defineInRange("horseRaceSeconds", 20, 8, 120);
    public static final ModConfigSpec.IntValue ARENA_BET = B.comment("투기장: 베팅 시간").defineInRange("arenaBetSeconds", 80, 10, 3600);
    public static final ModConfigSpec.IntValue ARENA_RUN = B.comment("투기장: 싸움 시간").defineInRange("arenaFightSeconds", 20, 8, 120);
    public static final ModConfigSpec.IntValue LADDER_BET = B.comment("사다리: 베팅 시간").defineInRange("ladderBetSeconds", 60, 10, 3600);
    public static final ModConfigSpec.IntValue LADDER_RUN = B.comment("사다리: 내려가는 시간").defineInRange("ladderRunSeconds", 8, 4, 60);
    public static final ModConfigSpec.IntValue RESULT = B.comment("결과를 보여 주는 시간 (모든 회차 공통)").defineInRange("resultSeconds", 10, 3, 120);
    public static final ModConfigSpec.IntValue LOTTO_EVERY = B.comment("로또: 추첨 간격").defineInRange("lottoDrawSeconds", 600, 30, 86400);
    public static final ModConfigSpec.IntValue LOTTO_PRICE = B.comment("로또: 한 장 값(포인트)").defineInRange("lottoTicketPrice", 100, 1, 1_000_000);
    static { B.pop(); }

    static { B.comment("베팅 기본값 (종목마다 단말기 관리자 메뉴에서 따로 바꿀 수 있음)").push("bets"); }
    public static final ModConfigSpec.IntValue MIN_BET = B.comment("최소 베팅(포인트)").defineInRange("minBet", 10, 1, 1_000_000_000);
    public static final ModConfigSpec.IntValue MAX_BET = B.comment("최대 베팅(포인트)").defineInRange("maxBet", 50_000, 1, 1_000_000_000);
    public static final ModConfigSpec.IntValue ODDS = B.comment("배당률 배율(%) — 100 = 기본 배당").defineInRange("oddsPercent", 100, 10, 1000);
    static { B.pop(); }

    static { B.comment("룰렛 머신 (단말기와 따로 — 배급표를 직접 걸고 배급표로 받음, 관리자 조작 없음)").push("machine"); }
    public static final ModConfigSpec.IntValue M_MIN = B.comment("최소 베팅(배급표)").defineInRange("minTickets", 1, 1, 10000);
    public static final ModConfigSpec.IntValue M_MAX = B.comment("최대 베팅(배급표)").defineInRange("maxTickets", 64, 1, 100000);
    public static final ModConfigSpec.IntValue M_ODDS = B.comment("배당률 배율(%) — 100 = 숫자 36배 · 12칸 3배 · 빨강/검정 등 2배").defineInRange("oddsPercent", 100, 10, 1000);
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();
    private CasinoConfig() {}
}
