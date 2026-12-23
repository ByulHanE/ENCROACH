package com.example.encroach.entity.npc;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * config/encroach-npc.toml — 사람 NPC 공통 바탕 (12/11, 기획서 'NPC AI 공통 바탕'): 감각 · 기억 · 사기 · 개인 성향 5수치.
 * 시간은 틱 (1초 = 20틱).
 */
public final class NpcConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    static { B.comment("감각: 시야 · 청각 · 기억").push("sense"); }
    public static final ModConfigSpec.BooleanValue ON = B.comment("공통 바탕 켜기 (끄면 예전처럼 사방을 다 봄 · 사기 없음)").define("enabled", true);
    public static final ModConfigSpec.IntValue FOV = B.comment("시야각 (도) — 이 각도 밖(뒤쪽)은 못 봄").defineInRange("fov", 120, 30, 360);
    public static final ModConfigSpec.DoubleValue NEAR = B.comment("이 거리 안은 시야각과 상관없이 알아챔 (몸이 닿을 만큼)").defineInRange("nearSense", 2.5, 0.0, 8.0);
    public static final ModConfigSpec.DoubleValue DARK_MUL = B.comment("어두운 곳(밝기 7 이하 — 밤 · 동굴)의 표적은 이 배율 거리까지만 보임").defineInRange("darkRangeMul", 0.5, 0.1, 1.0);
    public static final ModConfigSpec.IntValue MEMORY = B.comment("놓친 적의 마지막 자리를 기억하는 시간 (600 = 30초)").defineInRange("memoryTicks", 600, 60, 12000);
    public static final ModConfigSpec.DoubleValue STEP_RUN = B.comment("뛰는 발소리가 들리는 거리").defineInRange("stepRun", 12.0, 0.0, 48.0);
    public static final ModConfigSpec.DoubleValue STEP_WALK = B.comment("걷는 발소리가 들리는 거리").defineInRange("stepWalk", 6.0, 0.0, 48.0);
    public static final ModConfigSpec.DoubleValue STEP_SNEAK = B.comment("웅크려 걷는 발소리가 들리는 거리").defineInRange("stepSneak", 2.0, 0.0, 48.0);
    public static final ModConfigSpec.IntValue LISTEN = B.comment("소리를 들으면 그쪽을 살피는 시간").defineInRange("listenTicks", 120, 20, 2400);
    public static final ModConfigSpec.DoubleValue INVESTIGATE = B.comment("소리 난 곳이 이보다 가까우면 확인하러 감 (무장 인원, 싸우지 않을 때)").defineInRange("investigateRange", 24.0, 0.0, 96.0);
    static { B.pop(); }

    static { B.comment("사기 (0~100): 판단은 0.5초마다").push("morale"); }
    public static final ModConfigSpec.DoubleValue ALLY_DOWN = B.comment("가까운(24칸) 동료가 쓰러짐").defineInRange("allyDown", 12.0, 0.0, 100.0);
    public static final ModConfigSpec.DoubleValue GANG_LEADER_DOWN = B.comment("갱단 우두머리가 쓰러짐 (졸개 대부분이 흩어짐)").defineInRange("gangLeaderDown", 50.0, 0.0, 100.0);
    public static final ModConfigSpec.DoubleValue LEADER_DOWN = B.comment("분대장 · 우두머리가 쓰러짐").defineInRange("leaderDown", 30.0, 0.0, 100.0);
    public static final ModConfigSpec.DoubleValue HURT = B.comment("내가 맞음: 피해 1 마다").defineInRange("hurtPerDamage", 2.5, 0.0, 50.0);
    public static final ModConfigSpec.DoubleValue SURROUND = B.comment("8칸 안에 적 3명 이상 (1초마다)").defineInRange("surrounded", 3.0, 0.0, 50.0);
    public static final ModConfigSpec.DoubleValue OUTNUMBER = B.comment("기억 중인 적이 분대원의 2배 넘음 (1초마다)").defineInRange("outnumbered", 1.5, 0.0, 50.0);
    public static final ModConfigSpec.DoubleValue GUNFIRE = B.comment("가까이(24칸)서 총소리 · 폭발 (시민만)").defineInRange("gunfireCivilian", 6.0, 0.0, 100.0);
    public static final ModConfigSpec.DoubleValue KILL = B.comment("적을 쓰러뜨림").defineInRange("kill", 10.0, 0.0, 100.0);
    public static final ModConfigSpec.DoubleValue ADVANTAGE = B.comment("분대원이 적보다 많음 (1초마다)").defineInRange("advantage", 0.6, 0.0, 50.0);
    public static final ModConfigSpec.DoubleValue COVER = B.comment("엄폐 뒤에 있음 (1초마다)").defineInRange("cover", 0.4, 0.0, 50.0);
    public static final ModConfigSpec.DoubleValue CALM = B.comment("싸움이 없으면 평소 값으로 돌아감 (1초마다)").defineInRange("calm", 1.0, 0.0, 50.0);
    public static final ModConfigSpec.DoubleValue BREAK = B.comment("이 아래면 사기가 꺾임 — 군인: 엄폐로 물러나며 사격 / 시민: 도망 · 항복 / 갱단: 흩어짐").defineInRange("breakBelow", 20.0, 0.0, 100.0);
    static { B.pop(); }

    static { B.comment("개인 성향: 사람마다 0~100, 세력 평균 ± 흩어짐").push("traits"); }
    public static final ModConfigSpec.IntValue SPREAD = B.comment("세력 평균에서 사람마다 흩어지는 정도 (표준편차)").defineInRange("spread", 12, 0, 50);
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();
    private NpcConfig() {}
}
