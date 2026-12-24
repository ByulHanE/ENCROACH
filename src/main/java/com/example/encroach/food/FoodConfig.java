package com.example.encroach.food;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/** config/encroach-food.toml — 음식 부패. 게임을 끄고 고치면 반영 */
public final class FoodConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    private static ModConfigSpec.DoubleValue d(String n, String c, double v, double lo, double hi) { return B.comment(c).defineInRange(n, v, lo, hi); }

    /** 기본 보관 기간 목록 (바닐라 음식). 다른 모드 음식은 설정에서 추가 */
    private static final List<String> DEFAULT_PERISHABLES = List.of(
            "minecraft:beef=2", "minecraft:porkchop=2", "minecraft:chicken=1.5", "minecraft:mutton=2", "minecraft:rabbit=2",
            "minecraft:cod=1.5", "minecraft:salmon=1.5", "minecraft:tropical_fish=1.5",
            "minecraft:cooked_beef=4", "minecraft:cooked_porkchop=4", "minecraft:cooked_chicken=3", "minecraft:cooked_mutton=4",
            "minecraft:cooked_rabbit=4", "minecraft:cooked_cod=3", "minecraft:cooked_salmon=3",
            "minecraft:bread=5", "minecraft:baked_potato=4", "minecraft:pumpkin_pie=4", "minecraft:cookie=8",
            "minecraft:mushroom_stew=3", "minecraft:rabbit_stew=3", "minecraft:beetroot_soup=3",
            "minecraft:apple=8", "minecraft:carrot=8", "minecraft:potato=10", "minecraft:beetroot=8",
            "minecraft:melon_slice=3", "minecraft:sweet_berries=4", "minecraft:glow_berries=4");

    static { B.comment("부패 (목록의 신선식품만 상함 — 목록에 없는 음식은 상하지 않음)").push("spoilage"); }
    public static final ModConfigSpec.BooleanValue ENABLED = B.comment("부패 켜기").define("enabled", true);
    public static final ModConfigSpec.IntValue DAY_TICKS = B.comment("보관 기간 1일 = 몇 틱 (24000 = 마인크래프트 하루, 현실 20분)").defineInRange("dayTicks", 24000, 20, 10_000_000);
    public static final ModConfigSpec.IntValue BUCKET = B.comment("만든 시각을 이 틱 단위로 묶음 — 클수록 같은 음식이 잘 겹쳐짐 (6000 = 게임 6시간)").defineInRange("stampBucket", 6000, 1, 1_000_000);
    public static final ModConfigSpec.DoubleValue STALE_AT = d("staleAt", "보관 기간의 이만큼이 지나면 '시들함' (0~1)", 0.6, 0, 1);
    public static final ModConfigSpec.DoubleValue STALE_FOOD = d("staleFood", "시든 음식으로 차는 허기·포만 배율", 0.75, 0, 1);
    public static final ModConfigSpec.DoubleValue SPOILED_POISON = d("spoiledPoison", "상한 음식을 먹었을 때 식중독에 걸릴 확률", 1.0, 0, 1);
    public static final ModConfigSpec.IntValue CHECK_EVERY = B.comment("인벤토리 부패 검사 간격(틱)").defineInRange("checkEvery", 20, 1, 1200);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> PERISHABLES = B.comment(
            "음식의 보관 기간: \"아이템 id=일\" (바닐라·다른 모드 음식 모두. 미등록 또는 0 = 상하지 않음)")
            .defineListAllowEmpty("perishables", DEFAULT_PERISHABLES, () -> "minecraft:bread=5", o -> o instanceof String s && s.contains("="));
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();
    private FoodConfig() {}
}
