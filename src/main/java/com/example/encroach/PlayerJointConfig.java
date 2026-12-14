package com.example.encroach;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/encroach-player-joints-client.toml — 플레이어 팔꿈치 · 무릎 관절 애니메이션 (3인칭 · 다른 플레이어 · 인벤토리 화면). 각도 단위 도 */
public final class PlayerJointConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    private static ModConfigSpec.DoubleValue d(String k, String c, double v, double lo, double hi) { return B.comment(c).defineInRange(k, v, lo, hi); }

    public static final ModConfigSpec.BooleanValue ENABLED = B.comment("플레이어 모델에 팔꿈치 · 무릎 관절 사용 (끄면 바닐라와 같음)").define("enabled", true);
    public static final ModConfigSpec.BooleanValue SKINNED = B.comment("Epic Fight 식 살 메시로 몸 그리기 — 팔꿈치 · 무릎 · 허리에서 살이 휘어짐 (끄면 상자 부위)").define("skinnedBody", true);
    static { B.comment("팔꿈치").push("elbow"); }
    public static final ModConfigSpec.DoubleValue ELBOW_IDLE = d("idle", "서 있을 때 팔꿈치 굽힘", 12, 0, 120);
    public static final ModConfigSpec.DoubleValue ELBOW_WALK = d("walk", "걸을 때 더 굽힘 (걸음 세기 1 기준)", 28, 0, 120);
    public static final ModConfigSpec.DoubleValue ELBOW_SPRINT = d("sprint", "달릴 때 더 굽힘 (걸음 세기 1 기준)", 48, 0, 120);
    public static final ModConfigSpec.DoubleValue ELBOW_SWING = d("swingBack", "팔이 뒤로 갈 때 더 굽힘 (걸음 세기 1 기준)", 22, 0, 120);
    public static final ModConfigSpec.DoubleValue ELBOW_HOLD = d("holdItem", "손에 물건을 들고 있을 때 더 굽힘", 8, 0, 120);
    static { B.pop(); }
    static { B.comment("무릎").push("knee"); }
    public static final ModConfigSpec.DoubleValue KNEE_WALK = d("walk", "걸을 때 다리가 앞으로 나올 때 굽힘 (걸음 세기 1 기준)", 50, 0, 150);
    public static final ModConfigSpec.DoubleValue KNEE_SPRINT = d("sprint", "달릴 때 더 굽힘 (뒤로 차올림 포함)", 45, 0, 150);
    public static final ModConfigSpec.DoubleValue KNEE_CROUCH = d("crouch", "웅크릴 때 굽힘", 24, 0, 150);
    public static final ModConfigSpec.DoubleValue KNEE_AIR = d("air", "공중(점프 · 낙하)에서 굽힘", 16, 0, 150);
    public static final ModConfigSpec.DoubleValue KNEE_RIDE = d("ride", "탈것에 앉았을 때 굽힘 (종아리가 아래로)", 80, 0, 150);
    static { B.pop(); }
    static { B.comment("3인칭 총기 동작 (요구 #244 · #249, 잠식 전용 동작)").push("gun"); }
    public static final ModConfigSpec.BooleanValue GUN_ANIM = B.comment("TaCZ 총을 들면 3인칭 총기 동작 사용 (끄면 TaCZ 기본 팔 자세)").define("enabled", true);
    public static final ModConfigSpec.DoubleValue GUN_PITCH_CHEST = d("pitchToChest", "총을 겨눌 때 위아래 시선 중 가슴이 따라가는 비율 (나머지는 머리)", 0.85, 0, 1);
    public static final ModConfigSpec.DoubleValue GUN_BLEND = d("blendTicks", "동작이 바뀔 때 섞는 시간(틱)", 4, 0, 20);
    public static final ModConfigSpec.DoubleValue GUN_SCALE = d("gunScale", "3인칭 동작 중 총 크기 배율 — TaCZ 3인칭 총은 마크 몸에 비해 1.5 배쯤 커서 개머리를 어깨에 붙이면 손이 닿지 않음. 0.66 = 실제 비율(소총 ≈ 키의 절반). 1 = TaCZ 그대로(견착이 맞지 않음)", 0.66, 0.3, 1.5);
    static { B.pop(); }
    static { B.comment("잠식 몹 세부 줄이기 (요구 #251) — 멀리 있거나 그림자로 그릴 때 작은 장식 큐브(이빨 · 상처 · 촉수 끝 등)를 건너뜀").push("mobLod"); }
    public static final ModConfigSpec.BooleanValue MOB_LOD = B.comment("켜면 멀리 있는 잠식 몹 · 셰이더 그림자에서 작은 큐브를 생략 (끄면 늘 전부 그림)").define("enabled", true);
    public static final ModConfigSpec.DoubleValue MOB_LOD_NEAR = d("fullDetail", "이 거리(블록) 안의 몹은 전부 그림 — 늘리면 더 멀리까지 자세히, 대신 무거움", 14, 0, 128);
    public static final ModConfigSpec.DoubleValue MOB_LOD_SHADOW = d("shadowFullDetail", "셰이더 그림자에서 전부 그리는 거리(블록)", 6, 0, 128);
    public static final ModConfigSpec.DoubleValue MOB_LOD_SHADOW_MAX = d("shadowMaxDistance", "셰이더 그림자를 그리는 최대 거리(블록) — 이보다 먼 몹(플레이어 빼고 바닐라 포함)은 그림자 생략", 32, 0, 256);
    public static final ModConfigSpec.IntValue MOB_LOD_CROWD = B.comment("화면에 잠식 몹이 이 수보다 많으면 거리를 더 줄여 계산(몰려 있을 때 가볍게)").defineInRange("crowd", 8, 1, 200);
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();
    private PlayerJointConfig() {}
}
