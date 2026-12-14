package com.example.encroach.food;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.ArrayList;
import java.util.List;

/** config/encroach-food.toml — 음식·부패. 게임을 끄고 고치면 반영 */
public final class FoodConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    private static ModConfigSpec.DoubleValue d(String n, String c, double v, double lo, double hi) { return B.comment(c).defineInRange(n, v, lo, hi); }

    static { B.comment("부패 (신선식품만 상함 — 통조림·포장 식품은 상하지 않음)").push("spoilage"); }
    public static final ModConfigSpec.BooleanValue ENABLED = B.comment("부패 켜기").define("enabled", true);
    public static final ModConfigSpec.IntValue DAY_TICKS = B.comment("보관 기간 1일 = 몇 틱 (24000 = 마인크래프트 하루, 현실 20분)").defineInRange("dayTicks", 24000, 20, 10_000_000);
    public static final ModConfigSpec.IntValue BUCKET = B.comment("만든 시각을 이 틱 단위로 묶음 — 클수록 같은 음식이 잘 겹쳐짐 (6000 = 게임 6시간)").defineInRange("stampBucket", 6000, 1, 1_000_000);
    public static final ModConfigSpec.DoubleValue STALE_AT = d("staleAt", "보관 기간의 이만큼이 지나면 '시들함' (0~1)", 0.6, 0, 1);
    public static final ModConfigSpec.DoubleValue STALE_FOOD = d("staleFood", "시든 음식으로 차는 허기·포만 배율", 0.75, 0, 1);
    public static final ModConfigSpec.DoubleValue SPOILED_POISON = d("spoiledPoison", "상한 음식을 먹었을 때 식중독에 걸릴 확률", 1.0, 0, 1);
    public static final ModConfigSpec.IntValue CHECK_EVERY = B.comment("인벤토리 부패 검사 간격(틱)").defineInRange("checkEvery", 20, 1, 1200);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> PERISHABLES = B.comment(
            "다른 모드·바닐라 음식의 보관 기간: \"아이템 id=일\" (이 모드의 신선식품·요리는 아래 foods 에서)")
            .defineListAllowEmpty("perishables", FoodDefs.VANILLA_LIFE, () -> "minecraft:bread=5", o -> o instanceof String s && s.contains("="));
    static { B.pop(); }

    static { B.comment("요리").push("cooking"); }
    public static final ModConfigSpec.DoubleValue COOK_FRESH = d("freshPerLevel", "요리 기술 레벨당 만든 요리의 보관 기간 +", 0.10, 0, 10);
    public static final ModConfigSpec.DoubleValue XP_DISH = d("xpDish", "요리 하나 만들 때 요리 기술 경험치", 6.0, 0, 1000);
    public static final ModConfigSpec.IntValue GAS_PER_CAN = B.comment("부탄가스 캔 하나로 불을 켤 수 있는 시간(초)").defineInRange("gasPerCan", 600, 1, 1_000_000);
    public static final ModConfigSpec.DoubleValue COOK_TIME_MULT = d("cookTimeMult", "모든 요리 시간 배율 (레시피 time × 이 값)", 1.0, 0.01, 100);
    public static final ModConfigSpec.DoubleValue COOK_SPEED = d("speedPerLevel", "요리 기술 레벨당 익는 속도 +", 0.05, 0, 10);
    public static final ModConfigSpec.BooleanValue FREE_COMBO = B.comment("레시피에 없는 재료 조합도 요리 (냄비 = 잡탕 스튜, 팬 = 잡탕 볶음, 영양 고정). false = 레시피만").define("freeCombo", true);
    static { B.pop(); }

    static { B.comment("이 모드 음식 값: \"id=허기,포만배율,보관일\" (보관일 0 = 상하지 않음, 허기는 반 칸 단위)").push("foods"); }
    public static final ModConfigSpec.ConfigValue<List<? extends String>> FOODS;
    static {
        List<String> def = new ArrayList<>();
        for (FoodDefs.Def f : FoodDefs.ALL) def.add(f.id() + "=" + f.nutrition() + "," + f.sat() + "," + f.days());
        FOODS = B.defineListAllowEmpty("values", def, () -> "canned_tuna=5,0.7,0", o -> o instanceof String s && s.contains("="));
    }
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();
    private FoodConfig() {}
}
