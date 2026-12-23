package com.example.encroach.food;

import com.example.encroach.EncroachMod;
import com.example.encroach.core.Contamination;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

/**
 * 루트 함수 encroach:age_food {"min":0.3,"max":1.2}: 상자 속 음식이 이미 그만큼 묵어 있음 (보관 기간 대비 비율, 1 이상 = 주울 때 이미 상함).
 * 신선식품이 아니면 아무 일도 안 함.
 */
public class AgeFood extends LootItemConditionalFunction {
    public static final DeferredRegister<LootItemFunctionType<?>> FUNCTIONS = DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, EncroachMod.MOD_ID);
    public static final MapCodec<AgeFood> CODEC = RecordCodecBuilder.mapCodec(i -> commonFields(i).and(i.group(
            Codec.FLOAT.fieldOf("min").forGetter(f -> f.min), Codec.FLOAT.fieldOf("max").forGetter(f -> f.max))).apply(i, AgeFood::new));
    public static final DeferredHolder<LootItemFunctionType<?>, LootItemFunctionType<AgeFood>> TYPE = FUNCTIONS.register("age_food", () -> new LootItemFunctionType<>(CODEC));

    private final float min, max;
    protected AgeFood(List<LootItemCondition> c, float min, float max) { super(c); this.min = min; this.max = max; }

    @Override
    protected ItemStack run(ItemStack s, LootContext ctx) {
        if (s.has(DataComponents.FOOD)) s.set(Contamination.FRESH.get(), new Foods.Fresh(-1, 0, min + ctx.getRandom().nextFloat() * Math.max(0, max - min)));
        return s;
    }

    @Override public LootItemFunctionType<AgeFood> getType() { return TYPE.get(); }
}
