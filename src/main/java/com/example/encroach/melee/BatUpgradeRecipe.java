package com.example.encroach.melee;

import com.example.encroach.EncroachMod;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * 야구 방망이 개조 조합 (2026-12-20, 택기어) — 제작대, 모양 없음:
 * <ul>
 *   <li>encroach:bat_nailed — 나무 야구 방망이 1 + 철 조각 4 + 실 1 → 못 박은 야구 방망이</li>
 *   <li>encroach:bat_banded — 나무 야구 방망이 1 + 철 주괴 2 → 쇠띠 감은 야구 방망이</li>
 * </ul>
 * 기본 방망이의 닳은 비율을 그대로 이어받음 (사용자 결정 — 최대 내구가 달라서 비율로).
 * 레시피 파일은 data/encroach/recipe/baseball_bat_nailed.json · baseball_bat_banded.json ({"type": "encroach:bat_nailed", "category": "equipment"}).
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class BatUpgradeRecipe extends CustomRecipe {
    static final ResourceLocation MELEE = ResourceLocation.parse("lrtactical:melee");
    static final String BASE = "encroach_gun:baseball_bat";

    public static final RecipeSerializer<BatUpgradeRecipe> NAILED = new SimpleCraftingRecipeSerializer<>(c ->
            new BatUpgradeRecipe(c, BatTraits.NAILED, new Item[]{Items.IRON_NUGGET, Items.STRING}, new int[]{4, 1}));
    public static final RecipeSerializer<BatUpgradeRecipe> BANDED = new SimpleCraftingRecipeSerializer<>(c ->
            new BatUpgradeRecipe(c, BatTraits.BANDED, new Item[]{Items.IRON_INGOT}, new int[]{2}));

    private final String result;
    private final Item[] mats;
    private final int[] counts;

    public BatUpgradeRecipe(CraftingBookCategory cat, String result, Item[] mats, int[] counts) {
        super(cat);
        this.result = result;
        this.mats = mats;
        this.counts = counts;
    }

    @SubscribeEvent
    public static void register(RegisterEvent e) {
        e.register(Registries.RECIPE_SERIALIZER, h -> {
            h.register(EncroachMod.id("bat_nailed"), NAILED);
            h.register(EncroachMod.id("bat_banded"), BANDED);
        });
    }

    static String weaponId(ItemStack s) {
        if (s.isEmpty() || !MELEE.equals(BuiltInRegistries.ITEM.getKey(s.getItem()))) return null;
        CustomData cd = s.get(DataComponents.CUSTOM_DATA);
        return cd == null ? null : cd.copyTag().getString("MeleeWeaponId");
    }

    private ItemStack base(CraftingInput in) {
        ItemStack found = ItemStack.EMPTY;
        for (ItemStack s : in.items()) {
            if (!BASE.equals(weaponId(s))) continue;
            if (!found.isEmpty()) return ItemStack.EMPTY;           // 방망이 두 개면 안 됨
            found = s;
        }
        return found;
    }

    @Override
    public boolean matches(CraftingInput in, Level level) {
        if (base(in).isEmpty()) return false;
        int[] need = counts.clone();
        boolean baseSeen = false;
        for (ItemStack s : in.items()) {
            if (s.isEmpty()) continue;
            if (!baseSeen && BASE.equals(weaponId(s))) { baseSeen = true; continue; }
            boolean used = false;
            for (int i = 0; i < mats.length && !used; i++)
                if (need[i] > 0 && s.is(mats[i])) { need[i]--; used = true; }
            if (!used) return false;
        }
        for (int n : need) if (n != 0) return false;
        return true;
    }

    @Override
    public ItemStack assemble(CraftingInput in, HolderLookup.Provider reg) {
        ItemStack b = base(in);
        ItemStack out = make();
        if (out.isEmpty() || b.isEmpty()) return out;
        if (b.isDamageableItem() && b.getMaxDamage() > 0 && out.isDamageableItem() && out.getMaxDamage() > 0) {
            float worn = (float) b.getDamageValue() / b.getMaxDamage();
            out.setDamageValue(Mth.clamp(Math.round(worn * out.getMaxDamage()), 0, out.getMaxDamage() - 1));
        }
        return out;
    }

    private ItemStack make() {
        ItemStack s = new ItemStack(BuiltInRegistries.ITEM.get(MELEE));
        if (s.isEmpty()) return ItemStack.EMPTY;
        CompoundTag t = new CompoundTag();
        t.putString("MeleeWeaponId", result);
        s.set(DataComponents.CUSTOM_DATA, CustomData.of(t));
        return s;
    }

    @Override
    public boolean canCraftInDimensions(int w, int h) {
        int n = 1;
        for (int c : counts) n += c;
        return w * h >= n;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return BatTraits.NAILED.equals(result) ? NAILED : BANDED;
    }
}
