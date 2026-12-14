package com.example.encroach.cooking;

import com.example.encroach.EncroachMod;
import com.example.encroach.core.Contamination;
import com.example.encroach.food.FoodConfig;
import com.example.encroach.item.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.Optional;

/**
 * 가스버너 요리.
 *  휴대용 가스버너를 바닥에 설치 → 냄비·프라이팬을 올리고(오른쪽 클릭) → 열어서(UI) 부탄가스·재료·그릇을 넣고 [점화]
 *  레시피(data/encroach/recipe/stove)에 맞으면 그 요리, 없으면 자유 조합(설정 freeCombo): 냄비 = 잡탕 스튜, 팬 = 잡탕 볶음 (영양 고정)
 */
public final class Cooking {
    private Cooking() {}

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EncroachMod.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EncroachMod.MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, EncroachMod.MOD_ID);
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, EncroachMod.MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, EncroachMod.MOD_ID);

    public static final DeferredBlock<CampStoveBlock> STOVE = BLOCKS.register("camp_stove", () -> new CampStoveBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).strength(1.5F, 3.0F).sound(SoundType.METAL).noOcclusion().pushReaction(PushReaction.DESTROY)
            .lightLevel(s -> s.getValue(CampStoveBlock.LIT) ? 9 : 0)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CampStoveBlockEntity>> STOVE_BE = BLOCK_ENTITIES.register("camp_stove",
            () -> BlockEntityType.Builder.of(CampStoveBlockEntity::new, STOVE.get()).build(null));
    public static final DeferredHolder<MenuType<?>, MenuType<StoveMenu>> STOVE_MENU = MENUS.register("camp_stove",
            () -> IMenuTypeExtension.create(StoveMenu::new));
    public static final DeferredHolder<RecipeType<?>, RecipeType<StoveRecipe>> STOVE_TYPE = RECIPE_TYPES.register("stove",
            () -> RecipeType.simple(EncroachMod.id("stove")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<StoveRecipe>> STOVE_SERIALIZER = SERIALIZERS.register("stove", StoveRecipe.Serializer::new);

    // 아이템 (ModItems.ITEMS 에 같이 등록)
    public static final DeferredItem<BlockItem> STOVE_ITEM = ModItems.ITEMS.register("camp_stove", () -> new StoveBlockItem(STOVE.get(), new Item.Properties().stacksTo(1)));
    public static final DeferredItem<CookwareItem> POT = ModItems.ITEMS.register("cooking_pot", () -> new CookwareItem("pot", new Item.Properties().stacksTo(1)));
    public static final DeferredItem<CookwareItem> PAN = ModItems.ITEMS.register("frying_pan", () -> new CookwareItem("pan", new Item.Properties().stacksTo(1)));
    public static final DeferredItem<ButaneItem> BUTANE = ModItems.ITEMS.register("butane_canister", () -> new ButaneItem(new Item.Properties().stacksTo(1).durability(600)));
    public static final DeferredItem<Item> RICE = ModItems.ITEMS.register("rice_bag", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> FLOUR = ModItems.ITEMS.register("flour_bag", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> OIL = ModItems.ITEMS.register("cooking_oil", () -> new Item(new Item.Properties().stacksTo(16)));

    /** 놓는 요리 (FeastBlock): 완성 요리 id → 블록. 웅크리고 바닥에 오른쪽 클릭으로 놓고, 한 조각씩 덜어 먹음 */
    public static final java.util.Map<String, DeferredBlock<FeastBlock>> FEASTS = new java.util.LinkedHashMap<>();
    private static DeferredBlock<FeastBlock> feast(String dish, String serving, double h) {
        DeferredBlock<FeastBlock> b = BLOCKS.register("placed_" + dish, () -> new FeastBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD).strength(0.5F).sound(SoundType.WOOL).noOcclusion().pushReaction(PushReaction.DESTROY),
                () -> ModItems.FOODS.get(serving).get(), h));
        FEASTS.put(dish, b);
        return b;
    }
    public static final DeferredBlock<FeastBlock> PLACED_PIZZA = feast("pizza", "pizza_slice", 3);
    public static final DeferredBlock<FeastBlock> PLACED_CHICKEN = feast("fried_chicken", "fried_chicken_piece", 9);
    public static final DeferredBlock<FeastBlock> PLACED_GUO_BAO_ROU = feast("guo_bao_rou", "guo_bao_rou_piece", 4);

    /** 세계 요리 재료 (양념·건면·손질한 재료·중간 재료) — food.FoodDefs.INGREDIENTS */
    public static final java.util.Map<String, DeferredItem<Item>> INGR = new java.util.LinkedHashMap<>();
    static {
        for (String s : com.example.encroach.food.FoodDefs.INGREDIENTS) {
            String id = s.split("=", 2)[0];
            INGR.put(id, ModItems.ITEMS.register(id, () -> new Item(new Item.Properties().stacksTo(16))));
        }
    }

    /** 자유 조합에 넣을 수 있는 먹을 수 없는 재료 (쌀·밀가루·식용유·달걀 등) */
    public static final TagKey<Item> INGREDIENTS = TagKey.create(Registries.ITEM, EncroachMod.id("cooking_ingredients"));

    public static void init(IEventBus modBus) {
        BLOCKS.register(modBus); BLOCK_ENTITIES.register(modBus); MENUS.register(modBus);
        RECIPE_TYPES.register(modBus); SERIALIZERS.register(modBus);
    }

    public static String tool(ItemStack s) {
        if (s.getItem() instanceof CookwareItem c) return c.kind;
        return isMeleePan(s) ? "pan" : null;
    }
    /** 조리도구인가 (냄비 · 팬 + 근접무기 프라이팬, 요구 #305) */
    public static boolean isCookware(ItemStack s) { return tool(s) != null; }
    /** 근접무기 프라이팬 (lrtactical:melee + MeleeWeaponId encroach_gun:frying_pan) — 요리에도 씀 */
    public static boolean isMeleePan(ItemStack s) {
        if (s.isEmpty() || !"lrtactical:melee".equals(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).toString())) return false;
        net.minecraft.world.item.component.CustomData cd = s.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        return cd != null && "encroach_gun:frying_pan".equals(cd.copyTag().getString("MeleeWeaponId"));
    }

    /** 지금 재료로 만들어질 것 (서버·화면 둘 다 씀) */
    public record Plan(ItemStack result, int time, boolean bowl, boolean free, String problem) {
        public boolean ok() { return problem == null; }
        static Plan fail(String why) { return new Plan(ItemStack.EMPTY, 0, false, false, why); }
    }

    public static Plan plan(Level level, ItemStack cookware, List<ItemStack> ingr) {
        String tool = tool(cookware);
        if (tool == null) return Plan.fail("no_tool");
        StoveRecipe.Input in = new StoveRecipe.Input(tool, ingr);
        List<ItemStack> f = in.filled();
        if (f.isEmpty()) return Plan.fail("empty");
        Optional<RecipeHolder<StoveRecipe>> r = level.getRecipeManager().getRecipeFor(STOVE_TYPE.get(), in, level);
        double mult = FoodConfig.COOK_TIME_MULT.get();
        if (r.isPresent()) {
            StoveRecipe rc = r.get().value();
            return new Plan(rc.assemble(in, level.registryAccess()), Math.max(1, (int) Math.round(rc.time() * mult)), rc.bowl(), false, null);
        }
        for (RecipeHolder<StoveRecipe> h : level.getRecipeManager().getAllRecipesFor(STOVE_TYPE.get()))   // 재료는 맞는데 순서가 틀림
            if (h.value().wrongOrder(in)) return Plan.fail("wrong_order");
        if (!FoodConfig.FREE_COMBO.get()) return Plan.fail("no_recipe");
        if (f.size() < 2) return Plan.fail("too_few");
        for (ItemStack s : f) if (!s.has(DataComponents.FOOD) && !s.is(INGREDIENTS)) return Plan.fail("not_food");
        boolean pot = "pot".equals(tool);
        ItemStack res = new ItemStack(ModItems.FOODS.get(pot ? "mixed_stew" : "mixed_stir_fry").get());
        return new Plan(res, Math.max(1, (int) Math.round((pot ? 300 : 240) * mult)), pot, true, null);
    }

    /** 재료 중 하나라도 오염됐거나 상했으면 요리도 오염 */
    public static boolean tainted(List<ItemStack> ingr) {
        for (ItemStack s : ingr) if (!s.isEmpty() && (Contamination.isContaminated(s) || s.is(ModItems.SPOILED_FOOD.get()))) return true;
        return false;
    }
}
