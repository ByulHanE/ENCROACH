package com.example.encroach.cooking;

import com.example.encroach.food.FoodConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** 부탄가스 캔: 가스버너의 연료. 남은 가스 = 내구도 (초 단위, 설정 gasPerCan). 다 쓰면 빈 깡통이 됨 */
public class ButaneItem extends Item {
    public ButaneItem(Properties p) { super(p); }

    @Override public int getMaxDamage(ItemStack stack) { return FoodConfig.GAS_PER_CAN.get(); }
    @Override public boolean isDamageable(ItemStack stack) { return true; }
    @Override public boolean isBarVisible(ItemStack stack) { return stack.getDamageValue() > 0; }
    @Override public int getBarColor(ItemStack stack) { return 0x4FA8FF; }

    public static int left(ItemStack st) { return st.isEmpty() ? 0 : Math.max(0, st.getMaxDamage() - st.getDamageValue()); }

    @Override
    public void appendHoverText(ItemStack st, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        int l = left(st);
        tip.add(Component.translatable("item.encroach.butane_canister.gas", l / 60, l % 60).withStyle(ChatFormatting.GRAY));
        tip.add(Component.translatable("item.encroach.butane_canister.howto").withStyle(ChatFormatting.DARK_AQUA));
    }
}
