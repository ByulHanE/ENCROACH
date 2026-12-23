package com.example.encroach.cooking;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.RecipeMatcher;

import java.util.ArrayList;
import java.util.List;

/**
 * 가스버너 레시피 (data/encroach/recipe/stove/*.json, type "encroach:stove").
 *  {"tool":"pot"|"pan", "ingredients":[재료…(칸마다 하나)], "result":{…}, "time":틱, "bowl":그릇 필요, "ordered":순서대로}
 *  재료 칸에 정확히 이 재료들만 있어야 맞음 (칸마다 1개씩 씀).
 *  ordered = true 면 실제 조리 순서대로 — 재료 칸 왼쪽 위부터(1줄 → 2줄) 채워진 칸이 이 순서여야 함 (빈칸은 건너뜀)
 */
public record StoveRecipe(String tool, List<Ingredient> ingredients, ItemStack result, int time, boolean bowl, boolean ordered) implements Recipe<StoveRecipe.Input> {

    /** 조리도구 종류 + 재료 칸들 */
    public record Input(String tool, List<ItemStack> items) implements RecipeInput {
        @Override public ItemStack getItem(int i) { return items.get(i); }
        @Override public int size() { return items.size(); }
        public List<ItemStack> filled() { List<ItemStack> l = new ArrayList<>(); for (ItemStack s : items) if (!s.isEmpty()) l.add(s); return l; }
    }

    public static final MapCodec<StoveRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.STRING.fieldOf("tool").forGetter(StoveRecipe::tool),
            Ingredient.CODEC_NONEMPTY.listOf().fieldOf("ingredients").forGetter(StoveRecipe::ingredients),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(StoveRecipe::result),
            Codec.INT.optionalFieldOf("time", 200).forGetter(StoveRecipe::time),
            Codec.BOOL.optionalFieldOf("bowl", false).forGetter(StoveRecipe::bowl),
            Codec.BOOL.optionalFieldOf("ordered", false).forGetter(StoveRecipe::ordered)).apply(i, StoveRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, StoveRecipe> STREAM = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, StoveRecipe::tool,
            Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), StoveRecipe::ingredients,
            ItemStack.STREAM_CODEC, StoveRecipe::result,
            ByteBufCodecs.VAR_INT, StoveRecipe::time,
            ByteBufCodecs.BOOL, StoveRecipe::bowl,
            ByteBufCodecs.BOOL, StoveRecipe::ordered, StoveRecipe::new);

    @Override
    public boolean matches(Input in, Level level) {
        if (!tool.equals(in.tool())) return false;
        List<ItemStack> f = in.filled();
        if (f.size() != ingredients.size()) return false;
        if (ordered) {
            for (int k = 0; k < f.size(); k++) if (!ingredients.get(k).test(f.get(k))) return false;
            return true;
        }
        return RecipeMatcher.findMatches(f, ingredients) != null;
    }

    /** 재료는 다 맞는데 순서만 틀림 (순서 레시피) */
    public boolean wrongOrder(Input in) {
        if (!ordered || !tool.equals(in.tool())) return false;
        List<ItemStack> f = in.filled();
        return f.size() == ingredients.size() && RecipeMatcher.findMatches(f, ingredients) != null && !matches(in, null);
    }

    @Override public ItemStack assemble(Input in, HolderLookup.Provider reg) { return result.copy(); }
    @Override public boolean canCraftInDimensions(int w, int h) { return true; }
    @Override public ItemStack getResultItem(HolderLookup.Provider reg) { return result; }
    @Override public RecipeSerializer<?> getSerializer() { return Cooking.STOVE_SERIALIZER.get(); }
    @Override public RecipeType<?> getType() { return Cooking.STOVE_TYPE.get(); }
    @Override public boolean isSpecial() { return true; }                               // 레시피 책에 안 나옴

    public static class Serializer implements RecipeSerializer<StoveRecipe> {
        @Override public MapCodec<StoveRecipe> codec() { return CODEC; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, StoveRecipe> streamCodec() { return STREAM; }
    }
}
