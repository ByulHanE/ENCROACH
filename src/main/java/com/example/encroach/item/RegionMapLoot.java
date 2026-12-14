package com.example.encroach.item;

import com.example.encroach.SpawnMapConfig;
import com.example.encroach.core.Contamination;
import com.example.encroach.food.AgeFood;
import com.example.encroach.world.city.RegionMap;
import com.example.encroach.world.geo.Places;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;

/** 루트 함수 encroach:region_map — 지역 지도 칩의 도시를 상자 자리로 정함 (대개 그 도시, 가끔 1500km 안 다른 도시) */
public class RegionMapLoot extends LootItemConditionalFunction {
    public static final MapCodec<RegionMapLoot> CODEC = RecordCodecBuilder.mapCodec(i -> commonFields(i).apply(i, RegionMapLoot::new));
    public static final DeferredHolder<LootItemFunctionType<?>, LootItemFunctionType<RegionMapLoot>> TYPE = AgeFood.FUNCTIONS.register("region_map", () -> new LootItemFunctionType<>(CODEC));
    protected RegionMapLoot(List<LootItemCondition> c) { super(c); }

    @Override
    protected ItemStack run(ItemStack s, LootContext ctx) {
        Vec3 o = ctx.getParamOrNull(LootContextParams.ORIGIN);
        Places.City c = o == null ? Places.CITIES.get(0) : RegionMap.nearest((int) o.x, (int) o.z);
        if (ctx.getRandom().nextDouble() > SpawnMapConfig.MAP_LOOT_LOCAL.get()) {
            List<Places.City> near = new ArrayList<>();
            for (Places.City q : Places.CITIES) if (q != c && Math.hypot(q.x - c.x, q.z - c.z) < 1_500_000) near.add(q);
            if (!near.isEmpty()) c = near.get(ctx.getRandom().nextInt(near.size()));
        }
        s.set(Contamination.MAP_CHIP.get(), MapChipItem.MapChip.of(c));
        return s;
    }
    @Override public LootItemFunctionType<RegionMapLoot> getType() { return TYPE.get(); }
    /** 클래스를 불러 등록되게 함 */
    public static void init() {}
}
