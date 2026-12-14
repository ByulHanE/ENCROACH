package com.example.encroach.skill;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/encroach-skills.toml — 분야별 지식·기술 (좀보이드식 레벨). 게임을 끄고 고치면 반영 */
public final class SkillConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    private static ModConfigSpec.DoubleValue d(String n, String c, double v, double lo, double hi) { return B.comment(c).defineInRange(n, v, lo, hi); }

    static { B.comment("공통").push("general"); }
    public static final ModConfigSpec.BooleanValue KEEP_ON_DEATH = B.comment("죽어도 레벨·읽은 데이터칩을 유지 (false = 좀보이드처럼 죽으면 처음부터)").define("keepOnDeath", true);
    public static final ModConfigSpec.ConfigValue<String> XP_TABLE = B.comment("레벨 0→1, 1→2 … 9→10 에 필요한 경험치 (쉼표로 10개)").define("xpTable", "50,100,200,350,550,800,1100,1450,1850,2300");
    public static final ModConfigSpec.DoubleValue XP_MULT = d("xpMult", "모든 경험치 배율", 1.0, 0, 100);
    public static final ModConfigSpec.ConfigValue<String> CHIP_MULT = B.comment("데이터칩 Vol.1~5 를 읽었을 때 그 레벨 구간(Vol.1 = Lv0~1, Vol.2 = Lv2~3 …)의 경험치 배율 (쉼표로 5개)").define("chipMult", "3,4,5,6,8");
    public static final ModConfigSpec.IntValue READ_TICKS = B.comment("데이터칩 업로드 시간: Vol.1 (틱, 20틱 = 1초) — 칩을 꽂은 뒤 이 시간이 지나면 업로드 완료").defineInRange("uploadTicks", 100, 1, 6000);
    public static final ModConfigSpec.IntValue READ_TICKS_PER_VOL = B.comment("데이터칩 업로드 시간: Vol 하나 올라갈 때마다 더함(틱) — 기본값이면 Vol.1 5초 ~ Vol.5 10초").defineInRange("uploadTicksPerVol", 25, 0, 6000);
    static { B.pop(); }

    static { B.comment("레벨당 효과").push("effects"); }
    public static final ModConfigSpec.DoubleValue DIAG_HEAL = d("diagnosisHeal", "진단: 레벨당 회복량 +", 0.02, 0, 1);
    public static final ModConfigSpec.DoubleValue INF_RESIST = d("infectionResist", "감염학: 레벨당 균사 침투가 쌓이지 않을 확률 +", 0.04, 0, 1);
    public static final ModConfigSpec.IntValue INF_EXTRA_AT = B.comment("감염학: 이 레벨부터 균사 억제제·해독제가 1단계 더 낮춤 (0 = 끔)").defineInRange("infectionExtraAt", 7, 0, 10);
    public static final ModConfigSpec.DoubleValue TOX_SLOW = d("toxicologySlow", "독성학: 레벨당 식중독 진행 속도 −", 0.05, 0, 1);
    public static final ModConfigSpec.IntValue TOX_FIRSTAID_AT = B.comment("독성학: 이 레벨부터 구급약이 1단계 더 높은 식중독까지 고침 (0 = 끔)").defineInRange("toxicologyFirstAidAt", 5, 0, 10);
    public static final ModConfigSpec.IntValue TOX_IMMUNE_AT = B.comment("독성학: 이 레벨부터 오염 음식을 먹어도 일정 확률로 탈이 나지 않음 (0 = 끔)").defineInRange("toxicologyResistAt", 8, 0, 10);
    public static final ModConfigSpec.DoubleValue TOX_IMMUNE = d("toxicologyResist", "독성학: 위 레벨부터 오염 음식에 탈이 나지 않을 확률", 0.25, 0, 1);
    public static final ModConfigSpec.DoubleValue PHARMA_BAD = d("pharmaSideEffect", "약리학: 레벨당 약물 부작용·후유증 시간 −", 0.05, 0, 1);
    public static final ModConfigSpec.DoubleValue PHARMA_GOOD = d("pharmaBenefit", "약리학: 레벨당 약물 좋은 효과 시간 +", 0.03, 0, 1);
    public static final ModConfigSpec.DoubleValue MELEE_DMG = d("meleeDamage", "근접 전투: 레벨당 근접 피해 +", 0.03, 0, 1);
    public static final ModConfigSpec.DoubleValue GUN_DMG = d("firearmsDamage", "사격: 레벨당 투사체(총·활) 피해 +", 0.025, 0, 1);
    public static final ModConfigSpec.DoubleValue STEALTH_SNEAK = d("stealthSneak", "은신: 레벨당 웅크린 동안 감염체 발견 거리 −", 0.06, 0, 1);
    public static final ModConfigSpec.DoubleValue STEALTH_WALK = d("stealthWalk", "은신: 레벨당 평소 감염체 발견 거리 −", 0.02, 0, 1);
    public static final ModConfigSpec.DoubleValue FIT_SPEED = d("fitnessSpeed", "체력 단련: 레벨당 이동 속도 +", 0.006, 0, 1);
    public static final ModConfigSpec.DoubleValue FIT_HEALTH = d("fitnessHealth", "체력 단련: 레벨당 최대 체력 +", 0.5, 0, 10);
    public static final ModConfigSpec.DoubleValue CRAFT_BONUS = d("craftingBonus", "제작: 레벨당 결과물을 하나 더 얻을 확률 +", 0.02, 0, 1);
    public static final ModConfigSpec.DoubleValue COOK_FOOD = d("cookingFood", "요리: 레벨당 음식으로 차는 허기·포만 +", 0.04, 0, 1);
    static { B.pop(); }

    static { B.comment("행동 경험치").push("xp"); }
    public static final ModConfigSpec.DoubleValue XP_DIAG = d("diagnose", "진단: 잠식 측정기에서 의료용 스마트 워치 진단을 열어 이상을 진단할 때 이상 하나당 (1분에 한 번)", 3, 0, 1000);
    public static final ModConfigSpec.DoubleValue XP_INF_HIT = d("infected", "감염학: 균사 침투가 쌓일 때", 3, 0, 1000);
    public static final ModConfigSpec.DoubleValue XP_INF_MED = d("infectionMedicine", "감염학: 균사 억제제(×0.7)·해독제·고농축 해독제(×1.6)", 12, 0, 1000);
    public static final ModConfigSpec.DoubleValue XP_TOX_MED = d("toxicologyMedicine", "독성학: 구급약 / 해독 주사(×1.6)", 10, 0, 1000);
    public static final ModConfigSpec.DoubleValue XP_TOX_STAGE = d("poisonStage", "독성학: 식중독 단계가 오를 때", 5, 0, 1000);
    public static final ModConfigSpec.DoubleValue XP_PHARMA = d("injector", "약리학: 인젝터 사용 (재생 촉진제 ×0.4)", 15, 0, 1000);
    public static final ModConfigSpec.DoubleValue XP_MELEE = d("meleeHit", "근접 전투: 근접 공격이 맞을 때", 1.2, 0, 1000);
    public static final ModConfigSpec.DoubleValue XP_GUN = d("projectileHit", "사격: 총·활이 맞을 때", 1.0, 0, 1000);
    public static final ModConfigSpec.DoubleValue XP_KILL = d("killBonus", "근접·사격: 감염체를 처치할 때 추가", 5, 0, 1000);
    public static final ModConfigSpec.DoubleValue XP_STEALTH = d("stealthSecond", "은신: 웅크린 채 16칸 안 감염체에게 들키지 않은 1초마다", 0.6, 0, 1000);
    public static final ModConfigSpec.DoubleValue XP_FIT = d("sprintSecond", "체력 단련: 달린 1초마다", 0.25, 0, 1000);
    public static final ModConfigSpec.DoubleValue XP_CRAFT = d("craft", "제작: 한 번 만들 때 (이 모드 아이템은 ×3)", 1.0, 0, 1000);
    public static final ModConfigSpec.DoubleValue XP_COOK = d("cook", "요리: 음식을 구워 꺼낼 때 하나당", 1.5, 0, 1000);
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();
    private SkillConfig() {}

    static int[] ints(String s, int n, int def) {
        int[] out = new int[n];
        String[] p = s.split(",");
        for (int i = 0; i < n; i++) {
            try { out[i] = Math.max(1, Integer.parseInt(p[Math.min(i, p.length - 1)].trim())); } catch (Exception e) { out[i] = def; }
        }
        return out;
    }
}
