package com.example.encroach.cooking;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;

/** 휴대용 가스버너 (설치형) */
public class StoveBlockItem extends BlockItem {
    public StoveBlockItem(Block b, Properties p) { super(b, p); }

    @Override
    public void appendHoverText(ItemStack st, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("item.encroach.camp_stove.howto").withStyle(ChatFormatting.DARK_AQUA));
        tip.add(Component.translatable("item.encroach.camp_stove.howto2").withStyle(ChatFormatting.GRAY));
    }
}
