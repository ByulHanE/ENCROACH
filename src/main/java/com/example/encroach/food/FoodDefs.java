package com.example.encroach.food;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.core.Holder;

import java.util.List;

/**
 * 잠식 음식 목록 (등록·기본값). 허기·포만과 보관 기간은 config/encroach-food.toml 에서 바꿀 수 있음.
 *  kind: SEALED = 통조림·포장(밀봉, 오염·부패 없음) / FRESH = 신선식품(시간이 지나면 상함) / DISH = 요리(상함, 요리 기술 연동)
 *  요리는 설치한 휴대용 가스버너(cooking.CampStoveBlock)에서 냄비·프라이팬으로 만듦 (레시피: data/encroach/recipe/stove/)
 *  ret : 다 먹으면 남는 것 (CAN 빈 깡통, BOWL 그릇)
 */
public final class FoodDefs {
    private FoodDefs() {}

    public enum Kind { SEALED, FRESH, DISH }
    public enum Ret { NONE, CAN, BOWL }

    public record Eff(Holder<MobEffect> effect, int ticks, int amp) {}

    /**
     * @param nutrition 허기 칸(반 칸 단위)   @param sat 포만 배율 (바닐라 saturationModifier)
     * @param seconds  먹는 시간(초)          @param days 보관 기간(게임 일, 0 = 상하지 않음)
     */
    public record Def(String id, Kind kind, int nutrition, float sat, float seconds, boolean drink, boolean always, Ret ret,
                      int stack, double days, List<Eff> effects) {}

    private static Def d(String id, Kind k, int n, float s, float sec, Ret r, int stack, double days, Eff... e) {
        return new Def(id, k, n, s, sec, false, false, r, stack, days, List.of(e));
    }
    private static Def drink(String id, int n, float s, float sec, Eff... e) {
        return new Def(id, Kind.SEALED, n, s, sec, true, true, Ret.NONE, 16, 0, List.of(e));
    }
    /** 상하는 음료 (우유 등) */
    private static Def drinkFresh(String id, int n, float s, float sec, double days, Eff... e) {
        return new Def(id, Kind.FRESH, n, s, sec, true, true, Ret.NONE, 16, days, List.of(e));
    }

    public static final List<Def> ALL = List.of(
            // ── 통조림·밀봉 식량 (오염·부패 없음, 깡통이 남음)
            d("canned_tuna", Kind.SEALED, 5, 0.7F, 1.6F, Ret.CAN, 16, 0),
            d("canned_beans", Kind.SEALED, 6, 0.6F, 1.6F, Ret.CAN, 16, 0),
            d("canned_meat", Kind.SEALED, 7, 0.8F, 1.6F, Ret.CAN, 16, 0),
            d("canned_peaches", Kind.SEALED, 4, 0.5F, 1.4F, Ret.CAN, 16, 0, new Eff(MobEffects.REGENERATION, 60, 0)),
            d("mre", Kind.SEALED, 10, 0.9F, 3.2F, Ret.NONE, 8, 0),
            d("hardtack", Kind.SEALED, 3, 0.4F, 1.2F, Ret.NONE, 32, 0),
            d("energy_bar", Kind.SEALED, 4, 0.6F, 0.8F, Ret.NONE, 32, 0),
            drink("bottled_water", 1, 0.3F, 1.6F),
            drink("energy_drink", 2, 0.2F, 1.2F, new Eff(MobEffects.MOVEMENT_SPEED, 600, 0), new Eff(MobEffects.DIG_SPEED, 600, 0)),
            // ── 생활 음식
            d("cup_noodle", Kind.SEALED, 3, 0.3F, 1.6F, Ret.NONE, 16, 0),
            d("potato_chips", Kind.SEALED, 3, 0.2F, 1.2F, Ret.NONE, 16, 0),
            d("chocolate_bar", Kind.SEALED, 3, 0.4F, 0.8F, Ret.NONE, 32, 0, new Eff(MobEffects.MOVEMENT_SPEED, 200, 0)),
            drink("soda_can", 2, 0.2F, 1.2F),
            d("sliced_bread", Kind.FRESH, 5, 0.6F, 1.6F, Ret.NONE, 16, 5),
            d("rice_ball", Kind.FRESH, 5, 0.7F, 1.2F, Ret.NONE, 16, 2),
            // ── 요리 (휴대용 버너로 조합, 요리 기술 경험치·보관 기간 보너스)
            d("cooked_cup_noodle", Kind.DISH, 8, 0.7F, 2.0F, Ret.NONE, 8, 1),
            d("meat_stew", Kind.DISH, 12, 1.0F, 2.4F, Ret.BOWL, 4, 3, new Eff(MobEffects.REGENERATION, 200, 0)),
            d("bean_soup", Kind.DISH, 9, 0.8F, 2.0F, Ret.BOWL, 4, 3),
            d("scrap_stew", Kind.DISH, 16, 1.0F, 3.0F, Ret.BOWL, 4, 3, new Eff(MobEffects.REGENERATION, 300, 0), new Eff(MobEffects.DAMAGE_RESISTANCE, 600, 0)),
            d("tuna_sandwich", Kind.DISH, 9, 0.8F, 1.6F, Ret.NONE, 8, 2),
            // ── 요리 재료 (먹을 수 있는 것) — 쌀·밀가루·식용유는 cooking.Cooking 의 일반 아이템
            d("onion", Kind.FRESH, 2, 0.3F, 1.2F, Ret.NONE, 32, 10),
            d("sausage", Kind.FRESH, 4, 0.5F, 1.2F, Ret.NONE, 16, 3),
            d("instant_ramen", Kind.SEALED, 3, 0.3F, 1.6F, Ret.NONE, 16, 0),
            // ── 가스버너 요리 (냄비)
            d("cooked_rice", Kind.DISH, 6, 0.7F, 1.6F, Ret.BOWL, 8, 2),
            d("cooked_ramen", Kind.DISH, 9, 0.7F, 2.0F, Ret.BOWL, 4, 1),
            d("egg_ramen", Kind.DISH, 11, 0.8F, 2.0F, Ret.BOWL, 4, 1),
            d("fish_soup", Kind.DISH, 10, 0.9F, 2.2F, Ret.BOWL, 4, 2, new Eff(MobEffects.REGENERATION, 100, 0)),
            d("mixed_stew", Kind.DISH, 8, 0.6F, 2.0F, Ret.BOWL, 4, 2),
            // ── 가스버너 요리 (프라이팬)
            d("fried_egg", Kind.DISH, 4, 0.6F, 1.0F, Ret.NONE, 16, 2),
            d("fried_rice", Kind.DISH, 12, 0.9F, 2.2F, Ret.BOWL, 4, 2),
            d("fried_sausage", Kind.DISH, 8, 0.8F, 1.6F, Ret.NONE, 8, 2),
            d("pancake", Kind.DISH, 9, 0.7F, 1.8F, Ret.NONE, 8, 2),
            d("grilled_spam", Kind.DISH, 9, 0.9F, 1.6F, Ret.NONE, 8, 3),
            d("mixed_stir_fry", Kind.DISH, 7, 0.6F, 1.8F, Ret.NONE, 8, 2),
            // ── 세계 요리 재료 (신선식품) — 도시 냉장고·집·상인, 문어는 오징어에게서
            d("tofu", Kind.FRESH, 3, 0.5F, 1.2F, Ret.NONE, 16, 4),
            d("bok_choy", Kind.FRESH, 1, 0.3F, 1.0F, Ret.NONE, 32, 4),
            d("green_onion", Kind.FRESH, 1, 0.2F, 1.0F, Ret.NONE, 32, 6),
            d("garlic", Kind.FRESH, 1, 0.2F, 0.8F, Ret.NONE, 32, 20),
            d("tomato", Kind.FRESH, 3, 0.4F, 1.2F, Ret.NONE, 32, 6),
            d("lettuce", Kind.FRESH, 2, 0.3F, 1.0F, Ret.NONE, 32, 4),
            d("kimchi", Kind.FRESH, 2, 0.4F, 1.2F, Ret.NONE, 16, 30),
            d("cheese", Kind.FRESH, 3, 0.6F, 1.0F, Ret.NONE, 16, 12),
            d("raw_octopus", Kind.FRESH, 2, 0.3F, 1.4F, Ret.NONE, 16, 1.5),
            d("burger_bun", Kind.FRESH, 4, 0.5F, 1.2F, Ret.NONE, 16, 4),
            // ── 세계 요리 중간 단계 (먹을 수 있는 것)
            d("grilled_patty", Kind.DISH, 8, 0.8F, 1.6F, Ret.NONE, 8, 2),
            d("boiled_pasta", Kind.DISH, 5, 0.5F, 1.4F, Ret.NONE, 8, 1),
            // ── 세계 요리 (조리 순서가 정해진 레시피)
            d("mala_tang", Kind.DISH, 14, 1.0F, 2.4F, Ret.BOWL, 4, 2, new Eff(MobEffects.DAMAGE_RESISTANCE, 600, 0)),
            d("mala_xiang_guo", Kind.DISH, 15, 1.0F, 2.4F, Ret.NONE, 4, 2, new Eff(MobEffects.DAMAGE_BOOST, 600, 0)),
            d("guo_bao_rou", Kind.DISH, 13, 0.9F, 2.0F, Ret.NONE, 4, 2, new Eff(MobEffects.MOVEMENT_SPEED, 600, 0)),
            d("jjajangmyeon", Kind.DISH, 14, 0.9F, 2.4F, Ret.BOWL, 4, 1, new Eff(MobEffects.REGENERATION, 200, 0)),
            d("hamburger", Kind.DISH, 14, 0.9F, 2.0F, Ret.NONE, 8, 2, new Eff(MobEffects.ABSORPTION, 1200, 0)),
            d("pizza", Kind.DISH, 16, 0.9F, 2.4F, Ret.NONE, 4, 3, new Eff(MobEffects.ABSORPTION, 1200, 0)),
            d("fried_chicken", Kind.DISH, 14, 1.0F, 2.0F, Ret.NONE, 8, 2, new Eff(MobEffects.HEALTH_BOOST, 1200, 0)),
            d("kimchi_jjigae", Kind.DISH, 15, 1.1F, 2.4F, Ret.BOWL, 4, 3, new Eff(MobEffects.REGENERATION, 300, 0)),
            d("takoyaki", Kind.DISH, 10, 0.8F, 1.6F, Ret.NONE, 8, 1, new Eff(MobEffects.DIG_SPEED, 600, 0)),
            d("tomato_pasta", Kind.DISH, 13, 0.9F, 2.2F, Ret.NONE, 4, 2, new Eff(MobEffects.REGENERATION, 100, 0)),
            // ── 놓는 요리에서 덜어 낸 한 조각 (4조각 합이 통째보다 조금 많음 — 나눠 먹는 보람)
            d("pizza_slice", Kind.DISH, 5, 0.9F, 1.2F, Ret.NONE, 16, 3, new Eff(MobEffects.ABSORPTION, 300, 0)),
            d("fried_chicken_piece", Kind.DISH, 4, 1.0F, 1.2F, Ret.NONE, 16, 2, new Eff(MobEffects.HEALTH_BOOST, 300, 0)),
            d("guo_bao_rou_piece", Kind.DISH, 4, 0.9F, 1.0F, Ret.NONE, 16, 2, new Eff(MobEffects.MOVEMENT_SPEED, 200, 0)),
            // ── 12/7 추가: 통조림·포장 (밀봉)
            d("canned_tomato_soup", Kind.SEALED, 5, 0.5F, 1.6F, Ret.CAN, 16, 0),
            d("canned_beef_stew", Kind.SEALED, 8, 0.8F, 1.8F, Ret.CAN, 16, 0),
            d("canned_herring", Kind.SEALED, 6, 0.8F, 1.6F, Ret.CAN, 16, 0),
            d("canned_duck_pate", Kind.SEALED, 5, 1.0F, 1.2F, Ret.CAN, 16, 0),
            d("beef_jerky", Kind.SEALED, 4, 0.8F, 1.0F, Ret.NONE, 32, 0),
            // ── 12/7 추가: 음료 (수분·지구력은 survival.Survival 기본값)
            drink("canned_green_tea", 1, 0.2F, 1.4F),
            drink("hot_rod", 2, 0.2F, 1.0F, new Eff(MobEffects.MOVEMENT_SPEED, 900, 0), new Eff(MobEffects.DIG_SPEED, 900, 0), new Eff(MobEffects.JUMP, 600, 0)),
            drink("cola", 2, 0.3F, 1.2F, new Eff(MobEffects.MOVEMENT_SPEED, 160, 0)),
            drinkFresh("milk_carton", 3, 0.5F, 1.6F, 4),                                   // 마시면 독·멀미(숙취) 풀림 (item.FoodItem)
            drink("vodka", 1, 0.1F, 2.0F, new Eff(MobEffects.CONFUSION, 400, 0), new Eff(MobEffects.DAMAGE_RESISTANCE, 600, 0)),
            drink("whiskey", 1, 0.1F, 2.0F, new Eff(MobEffects.CONFUSION, 300, 0), new Eff(MobEffects.DAMAGE_BOOST, 400, 0), new Eff(MobEffects.REGENERATION, 80, 0)),
            drink("canned_beer", 2, 0.2F, 1.6F, new Eff(MobEffects.CONFUSION, 140, 0), new Eff(MobEffects.ABSORPTION, 400, 0)),
            // ── 12/7 추가: 샌드위치 · 김밥 (조합대, 구운 치즈는 팬)
            d("ham_sandwich", Kind.DISH, 10, 0.8F, 1.6F, Ret.NONE, 8, 2),
            d("egg_sandwich", Kind.DISH, 9, 0.8F, 1.6F, Ret.NONE, 8, 2),
            d("cheese_sandwich", Kind.DISH, 9, 0.8F, 1.6F, Ret.NONE, 8, 2),
            d("blt_sandwich", Kind.DISH, 11, 0.9F, 1.8F, Ret.NONE, 8, 2),
            d("gimbap", Kind.DISH, 12, 0.9F, 2.0F, Ret.NONE, 8, 1),
            // ── 12/7 추가: 빵 (팬, 반죽)
            d("toast", Kind.DISH, 6, 0.7F, 1.2F, Ret.NONE, 16, 3),
            d("garlic_bread", Kind.DISH, 7, 0.7F, 1.2F, Ret.NONE, 16, 4),
            d("baguette", Kind.DISH, 8, 0.6F, 1.6F, Ret.NONE, 16, 4),
            d("croissant", Kind.DISH, 6, 0.8F, 1.2F, Ret.NONE, 16, 3),
            d("soboro_bread", Kind.DISH, 7, 0.7F, 1.2F, Ret.NONE, 16, 3),
            // ── 12/7 추가: 생선 요리
            d("grilled_fish", Kind.DISH, 9, 0.9F, 1.8F, Ret.NONE, 8, 2),
            d("fish_cutlet", Kind.DISH, 11, 0.9F, 1.8F, Ret.NONE, 8, 2),
            d("braised_fish", Kind.DISH, 12, 1.0F, 2.2F, Ret.BOWL, 4, 3, new Eff(MobEffects.REGENERATION, 100, 0)),
            d("fish_and_chips", Kind.DISH, 13, 0.9F, 2.0F, Ret.NONE, 8, 1),
            d("salmon_sushi", Kind.DISH, 8, 0.8F, 1.2F, Ret.NONE, 16, 1));

    /**
     * 먹을 수 없는 요리 재료 (cooking.Cooking 에서 일반 아이템으로 등록, 태그 cooking_ingredients).
     * 보관일 0 = 밀봉(상하지 않음), 그 밖엔 신선식품처럼 상함. 설정 perishables 에 같은 id 를 적으면 그 값이 우선.
     */
    public static final List<String> INGREDIENTS = List.of(
            // 밀봉 양념·건면·가루
            "mala_sauce=0", "chunjang=0", "glass_noodles=0", "dry_pasta=0", "potato_starch=0", "soy_sauce=0", "vinegar=0",
            // 손질한 재료 (조합대) — 금방 상함
            "dough=1", "batter=0.5", "fresh_noodles=1", "raw_patty=1", "coated_chicken=0.5", "coated_pork=0.5",
            // 불로 만든 중간 재료
            "mala_broth=2", "fried_chunjang=10", "jjajang_sauce=2", "tomato_sauce=4");

    public static Def byId(String id) {
        for (Def d : ALL) if (d.id().equals(id)) return d;
        return null;
    }

    /** 바닐라 신선식품의 기본 보관 기간(게임 일) — 설정 perishables 기본값 */
    public static final List<String> VANILLA_LIFE = List.of(
            "minecraft:beef=2", "minecraft:porkchop=2", "minecraft:chicken=1.5", "minecraft:mutton=2", "minecraft:rabbit=2",
            "minecraft:cod=1.5", "minecraft:salmon=1.5", "minecraft:tropical_fish=1.5",
            "minecraft:cooked_beef=4", "minecraft:cooked_porkchop=4", "minecraft:cooked_chicken=3", "minecraft:cooked_mutton=4",
            "minecraft:cooked_rabbit=4", "minecraft:cooked_cod=3", "minecraft:cooked_salmon=3",
            "minecraft:bread=5", "minecraft:baked_potato=4", "minecraft:pumpkin_pie=4", "minecraft:cookie=8",
            "minecraft:mushroom_stew=3", "minecraft:rabbit_stew=3", "minecraft:beetroot_soup=3",
            "minecraft:apple=8", "minecraft:carrot=8", "minecraft:potato=10", "minecraft:beetroot=8",
            "minecraft:melon_slice=3", "minecraft:sweet_berries=4", "minecraft:glow_berries=4");
}
