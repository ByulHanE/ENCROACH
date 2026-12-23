package com.example.encroach.cooking;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** 조리도구: 가스버너 위에 올려 요리. kind = 레시피의 "tool" ("pot" 냄비 / "pan" 프라이팬) */
public class CookwareItem extends Item {
    public final String kind;
    public CookwareItem(String kind, Properties p) { super(p); this.kind = kind; }

    @Override
    public void appendHoverText(ItemStack st, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("item.encroach." + kind + ".desc").withStyle(ChatFormatting.GRAY));
        tip.add(Component.translatable("item.encroach.cookware.howto").withStyle(ChatFormatting.DARK_AQUA));
    }
}
