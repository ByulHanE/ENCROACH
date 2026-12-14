package com.example.encroach.item;

import com.example.encroach.core.Contamination;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** 상한 음식: 원래 음식 이름을 기억해 '상한 ○○'로 보임. 먹으면 식중독 (food.Foods) */
public class SpoiledFoodItem extends Item {
    public SpoiledFoodItem(Properties p) { super(p); }

    @Override
    public Component getName(ItemStack st) {
        ResourceLocation id = st.get(Contamination.SPOILED_FROM.get());
        if (id == null) return super.getName(st);
        Item it = BuiltInRegistries.ITEM.get(id);
        if (it == Items.AIR) return super.getName(st);
        return Component.translatable("item.encroach.spoiled_food.of", it.getDescription());
    }
}
