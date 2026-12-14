package com.example.encroach.compat.create.machine;

import com.example.encroach.EncroachMod;
import com.example.encroach.compat.create.machine.Machines.Kind;
import com.example.encroach.core.Contamination;
import com.example.encroach.skill.Skill;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.*;

/**
 * 기계 처리 표 (12/8). 시간은 64 RPM 기준 틱 — 128 RPM 이면 절반, 256 RPM 이면 4분의 1.
 * find(...) 는 지금 넣은 것으로 할 수 있는 일 하나를 돌려줌 (없으면 null).
 */
public final class Recipes {
    private Recipes() {}

    /** take = 넣는 칸마다 쓸 개수, fluid = 쓸 유체 mB, out = 나올 것, ticks = 64 RPM 기준 시간 */
    public record Match(int[] take, int fluid, List<ItemStack> out, int ticks) {
        Match(int a, int b, int fluid, List<ItemStack> out, int ticks) { this(new int[]{a, b}, fluid, out, ticks); }
    }

    static final RandomSource RNG = RandomSource.create();
    static Item enc(String id) { return BuiltInRegistries.ITEM.get(EncroachMod.id(id)); }
    static Item mc(String id) { return BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(id)); }
    static boolean is(ItemStack s, String encId) { return !s.isEmpty() && s.is(enc(encId)); }

    // ---------------------------------------------------------------- 통조림 기계: 재료 + 빈 깡통 + 물 100 mB → 통조림
    static final Map<String, String> CANNING = new LinkedHashMap<>();
    static {
        CANNING.put("minecraft:beef", "canned_beef_stew");
        CANNING.put("minecraft:porkchop", "canned_meat");
        CANNING.put("minecraft:chicken", "canned_duck_pate");
        CANNING.put("minecraft:cod", "canned_herring");
        CANNING.put("minecraft:salmon", "canned_tuna");
        CANNING.put("minecraft:tropical_fish", "canned_tuna");
        CANNING.put("minecraft:apple", "canned_peaches");
        CANNING.put("minecraft:sweet_berries", "canned_peaches");
        CANNING.put("encroach:tomato", "canned_tomato_soup");
        CANNING.put("encroach:tofu", "canned_beans");
    }
    public static Item canned(ItemStack food) {
        if (food.isEmpty()) return null;
        String v = CANNING.get(BuiltInRegistries.ITEM.getKey(food.getItem()).toString());
        return v == null ? null : enc(v);
    }

    // ---------------------------------------------------------------- 조직 분석기: 표본 + 종이 → 감염체 분석 보고서
    /** 감염체가 떨군 재료도 표본으로 씀 */
    static final Map<String, String> DROP_SPECIMEN = Map.of(
            "encroach:screamer_vocal_sac", "encroach:screamer", "encroach:amalgam_heart", "encroach:flesh_amalgam",
            "encroach:ropen_spore_sac", "encroach:ropen", "encroach:bile_bladder", "encroach:bile_porter",
            "encroach:parasite_leg_segment", "encroach:nachzehrer", "encroach:alp_carcass", "encroach:alp_mite",
            "encroach:colony_core_shard", "encroach:colony_mother");
    public static ResourceLocation specimen(ItemStack s) {
        if (s.isEmpty()) return null;
        if (s.is(Machines.TISSUE.get())) return s.get(Machines.SPECIMEN.get());
        String v = DROP_SPECIMEN.get(BuiltInRegistries.ITEM.getKey(s.getItem()).toString());
        return v == null ? null : ResourceLocation.parse(v);
    }

    // ---------------------------------------------------------------- 바이오 연료: 유기물 → 점수 (16 점 + 빈 깡통 = 휘발유 통)
    public static int biomass(ItemStack s) {
        if (s.isEmpty()) return 0;
        if (is(s, "spoiled_food")) return 4;
        if (is(s, "bile_bladder")) return 16;
        if (is(s, "taint_gland")) return 8;
        if (s.is(Items.ROTTEN_FLESH) || s.is(Items.POISONOUS_POTATO) || s.is(Items.SPIDER_EYE)) return 2;
        if (s.is(Items.FERMENTED_SPIDER_EYE)) return 3;
        if (s.is(Items.SUGAR_CANE) || s.is(Items.KELP) || s.is(Items.WHEAT) || s.is(Items.POTATO) || s.is(Items.CARROT) || s.is(Items.BEETROOT)
                || s.is(Items.MELON_SLICE) || s.is(Items.PUMPKIN) || s.is(Items.CACTUS) || s.is(Items.BAMBOO) || s.is(Items.SHORT_GRASS) || s.is(Items.TALL_GRASS)) return 1;
        return 0;
    }
    /** 휘발유 통 하나에 드는 유기물 점수 (연비 나쁨 — 상한 음식 16개 또는 담즙 방광 4개) */
    public static final int FUEL_POINTS = 64;

    // ---------------------------------------------------------------- 고물 분해기: 연장 · 갑옷(남은 내구도만큼) · 고물 → 재료
    record Scrap(Item unit, Item nugget, int per) {}                       // per = 주괴 1개 = 조각 몇 개
    static Scrap material(Ingredient rep) {
        if (rep == null || rep.isEmpty()) return null;
        if (rep.test(new ItemStack(Items.IRON_INGOT))) return new Scrap(Items.IRON_INGOT, Items.IRON_NUGGET, 9);
        if (rep.test(new ItemStack(Items.GOLD_INGOT))) return new Scrap(Items.GOLD_INGOT, Items.GOLD_NUGGET, 9);
        if (rep.test(new ItemStack(Items.NETHERITE_INGOT))) return new Scrap(Items.NETHERITE_SCRAP, Items.NETHERITE_SCRAP, 1);
        if (rep.test(new ItemStack(Items.DIAMOND))) return new Scrap(Items.DIAMOND, Items.DIAMOND, 1);
        if (rep.test(new ItemStack(Items.LEATHER))) return new Scrap(Items.LEATHER, Items.LEATHER, 1);
        if (rep.test(new ItemStack(Items.COPPER_INGOT))) return new Scrap(Items.COPPER_INGOT, BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("create", "copper_nugget")), 9);
        if (rep.test(new ItemStack(Items.STRING))) return new Scrap(Items.STRING, Items.STRING, 1);
        if (rep.test(new ItemStack(Items.TURTLE_SCUTE))) return new Scrap(Items.TURTLE_SCUTE, Items.TURTLE_SCUTE, 1);
        return null;
    }
    static int units(ItemStack s) {
        Item i = s.getItem();
        if (i instanceof ArmorItem a) return switch (a.getType()) { case HELMET -> 5; case CHESTPLATE -> 8; case LEGGINGS -> 7; case BOOTS -> 4; default -> 4; };
        String p = BuiltInRegistries.ITEM.getKey(i).getPath();
        if (p.endsWith("_pickaxe") || p.endsWith("_axe")) return 3;
        if (p.endsWith("_sword") || p.endsWith("_hoe")) return 2;
        if (p.endsWith("_shovel")) return 1;
        return 2;
    }
    static List<ItemStack> scrap(ItemStack s, RandomSource r) {
        if (s.isEmpty()) return null;
        if (is(s, "empty_can")) return List.of(new ItemStack(Items.IRON_NUGGET, 2));
        if (is(s, "burnt_bulb")) return List.of(new ItemStack(Items.IRON_NUGGET), new ItemStack(Items.GLASS_PANE));   // 탄 전구
        if (is(s, "broken_miner_helmet")) return List.of(new ItemStack(Items.IRON_NUGGET, 6), new ItemStack(Items.GLASS_PANE));
        if (is(s, "injector_spent")) return List.of(new ItemStack(Items.IRON_NUGGET, 1), new ItemStack(Items.GLASS_PANE));
        if (s.is(Items.CHAINMAIL_HELMET) || s.is(Items.CHAINMAIL_CHESTPLATE) || s.is(Items.CHAINMAIL_LEGGINGS) || s.is(Items.CHAINMAIL_BOOTS))
            return List.of(new ItemStack(Items.IRON_NUGGET, Math.max(1, Math.round(units(s) * 4 * left(s)))));
        if (s.is(Items.BUCKET)) return List.of(new ItemStack(Items.IRON_NUGGET, 18));
        if (s.is(Items.SHEARS)) return List.of(new ItemStack(Items.IRON_NUGGET, 12));
        if (s.is(Items.IRON_BARS)) return List.of(new ItemStack(Items.IRON_NUGGET, 3));
        if (s.is(Items.CHAIN)) return List.of(new ItemStack(Items.IRON_NUGGET, 9));
        if (s.is(Items.MINECART) || s.is(Items.CAULDRON)) return List.of(new ItemStack(Items.IRON_INGOT, 3), new ItemStack(Items.IRON_NUGGET, 6));
        Ingredient rep = null;
        if (s.getItem() instanceof TieredItem t) rep = t.getTier().getRepairIngredient();
        else if (s.getItem() instanceof ArmorItem a) rep = a.getMaterial().value().repairIngredient().get();
        Scrap m = material(rep);
        if (m == null) return null;
        float back = units(s) * left(s) * 0.6F;                                  // 남은 내구도 × 60 %
        int pieces = Math.round(back * m.per);
        if (pieces <= 0) pieces = r.nextFloat() < back * m.per + 0.3F ? 1 : 0;
        if (pieces <= 0) return List.of(new ItemStack(m.nugget));
        List<ItemStack> out = new ArrayList<>();
        if (m.per > 1 && pieces >= m.per) { out.add(new ItemStack(m.unit, pieces / m.per)); pieces %= m.per; }
        if (pieces > 0) out.add(new ItemStack(m.nugget, pieces));
        return out;
    }
    static float left(ItemStack s) { return s.isDamageableItem() ? 1F - s.getDamageValue() / (float) Math.max(1, s.getMaxDamage()) : 1F; }

    // ---------------------------------------------------------------- 찾기
    static boolean water(FluidStack f) { return !f.isEmpty() && (f.getFluid().is(FluidTags.WATER) || com.example.encroach.farming.PurifiedWater.is(f)); }
    static boolean clean(FluidStack f) { return com.example.encroach.farming.PurifiedWater.is(f); }

    // ---------------------------------------------------------------- Create 10종 · 전기 10종 (12/8 · 36)
    static boolean anyMeat(ItemStack s) { return s.is(Items.BEEF) || s.is(Items.PORKCHOP) || s.is(Items.MUTTON) || s.is(Items.CHICKEN) || s.is(Items.RABBIT); }
    /** 퇴비가 되는 정도 (0~100, NeoForge 퇴비 데이터 맵) */
    static int compost(ItemStack s) {
        if (s.isEmpty()) return 0;
        var c = s.getItemHolder().getData(net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps.COMPOSTABLES);
        return c == null ? 0 : Math.round(c.chance() * 100);
    }
    /** 레시피 찾기용 세계 (서버) — 손님 쪽(창)에서는 없음 → 넣기를 막지 않음 */
    static net.minecraft.world.level.Level recipeLevel() {
        var srv = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
        return srv == null ? null : srv.overworld();
    }
    @SuppressWarnings({"unchecked", "rawtypes"})
    static net.minecraft.world.item.crafting.Recipe<?> createRecipe(com.simibubi.create.AllRecipeTypes t, ItemStack s, net.minecraft.world.level.Level l) {
        if (s.isEmpty() || l == null) return null;
        Optional o = t.find(new net.minecraft.world.item.crafting.SingleRecipeInput(s), l);
        return o.isPresent() ? ((net.minecraft.world.item.crafting.RecipeHolder<?>) o.get()).value() : null;
    }
    static net.minecraft.world.item.crafting.SmeltingRecipe smelt(ItemStack s, net.minecraft.world.level.Level l) {
        if (s.isEmpty() || l == null) return null;
        return l.getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.SMELTING, new net.minecraft.world.item.crafting.SingleRecipeInput(s), l).map(h -> h.value()).orElse(null);
    }
    static com.example.encroach.cooking.StoveRecipe pot(List<ItemStack> items, net.minecraft.world.level.Level l) {
        if (l == null) return null;
        return l.getRecipeManager().getRecipeFor(com.example.encroach.cooking.Cooking.STOVE_TYPE.get(), new com.example.encroach.cooking.StoveRecipe.Input("pot", items), l).map(h -> h.value()).orElse(null);
    }

    public static Match find(Kind k, MachineBE be) {
        var inv = be.inv; var l = be.getLevel(); RandomSource r = l.random;
        ItemStack a = k.ins > 0 ? inv.getStackInSlot(0) : ItemStack.EMPTY, b = k.ins > 1 ? inv.getStackInSlot(1) : ItemStack.EMPTY;
        FluidStack fl = be.tank.getFluid();
        switch (k) {
            case MEAT_GRINDER -> {
                if (a.is(Items.BEEF)) return new Match(1, 0, 0, List.of(new ItemStack(enc("raw_patty"), 2)), 80);
                if (anyMeat(a)) return new Match(1, 0, 0, List.of(new ItemStack(enc("sausage"), 2)), 80);
            }
            case DOUGH_MIXER -> {
                if (is(a, "flour_bag") && water(fl) && fl.getAmount() >= 250) {
                    if (b.is(Items.EGG)) return new Match(1, 1, 250, List.of(new ItemStack(enc("batter"), 3)), 100);
                    if (is(b, "cooking_oil")) return new Match(1, 1, 250, List.of(new ItemStack(enc("dough"), 3)), 100);
                    if (b.isEmpty()) return new Match(1, 0, 250, List.of(new ItemStack(enc("dough"), 1)), 100);
                }
            }
            case NOODLE_MAKER -> {
                if (is(a, "dough") && is(b, "flour_bag")) return new Match(1, 1, 0, List.of(new ItemStack(enc("fresh_noodles"), 3)), 80);
                if (is(a, "dough") && b.isEmpty()) return new Match(1, 0, 0, List.of(new ItemStack(enc("fresh_noodles"), 1)), 80);
                if (is(a, "potato_starch")) return new Match(1, 0, 0, List.of(new ItemStack(enc("glass_noodles"), 2)), 80);
            }
            case ICE_MAKER -> {
                if (water(fl) && fl.getAmount() >= 1000) return new Match(new int[0], 1000, List.of(new ItemStack(Items.ICE)), 200);
            }
            case COMPOST_PRESS -> {
                if (is(a, "spoiled_food") && a.getCount() >= 2) return new Match(2, 0, 0, List.of(new ItemStack(Items.BONE_MEAL, 2)), 100);
                if (a.is(Items.ROTTEN_FLESH) && a.getCount() >= 4) return new Match(4, 0, 0, List.of(new ItemStack(Items.BONE_MEAL)), 100);
                if (compost(a) > 0 && a.getCount() >= 8) return new Match(8, 0, 0, List.of(new ItemStack(Items.DIRT), new ItemStack(Items.BONE_MEAL)), 120);
            }
            default -> { return find(k, a, b, fl, r); }
        }
        return null;
    }

    public static Match find(Kind k, ItemStack a, ItemStack b, FluidStack fl, RandomSource r) {
        switch (k) {
            case CANNING_MACHINE -> {
                Item c = canned(a);
                if (c != null && is(b, "empty_can") && water(fl) && fl.getAmount() >= 100) return new Match(1, 1, 100, List.of(new ItemStack(c)), 120);
            }
            case SCRAP_RECYCLER -> {
                List<ItemStack> o = scrap(a, r);
                if (o != null) return new Match(1, 0, 0, o, 100);
            }
            case TISSUE_ANALYZER -> {
                ResourceLocation id = specimen(a);
                if (id != null && b.is(Items.PAPER)) {
                    ItemStack rep = new ItemStack(Machines.REPORT.get());
                    rep.set(Machines.SPECIMEN.get(), id);
                    return new Match(1, 1, 0, List.of(rep), 900);
                }
            }
            default -> {}
        }
        return null;
    }

    /** 넣는 칸에 받아도 되는가 (깔때기 · 손) */
    public static boolean accepts(Kind k, int slot, ItemStack s) {
        return switch (k) {
            case CANNING_MACHINE -> slot == 0 ? canned(s) != null : is(s, "empty_can");
            case SCRAP_RECYCLER -> scrap(s, RNG) != null;
            case BIOFUEL_REFINERY -> slot == 0 ? biomass(s) > 0 : is(s, "empty_can");
            case TISSUE_ANALYZER -> slot == 0 ? specimen(s) != null : s.is(Items.PAPER);
            case REFRIGERATOR -> s.has(net.minecraft.core.component.DataComponents.FOOD) || com.example.encroach.food.Foods.perishable(s);
            case SENTRY_TURRET -> MachineBE.ammo(s) > 0;
            case MEAT_GRINDER -> anyMeat(s);
            case DOUGH_MIXER -> slot == 0 ? is(s, "flour_bag") : s.is(Items.EGG) || is(s, "cooking_oil");
            case NOODLE_MAKER -> slot == 0 ? is(s, "dough") || is(s, "potato_starch") : is(s, "flour_bag");
            case COMPOST_PRESS -> is(s, "spoiled_food") || s.is(Items.ROTTEN_FLESH) || compost(s) > 0;
            default -> false;
        };
    }
}
