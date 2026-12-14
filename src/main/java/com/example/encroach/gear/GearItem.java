package com.example.encroach.gear;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * 조끼 · 배낭 (요구 #255) — 장비 칸에 입으면 격자 칸이 생김. 내용은 아이템에 그대로 담김(벗어도 안 사라짐, 남에게 줘도 같이 감).
 * 다른 조끼 · 배낭 안에는 못 넣음(겹쳐 넣기 금지).
 */
public class GearItem extends Item {
    public enum Kind { VEST, BACKPACK }
    public final Kind kind;
    public final int gw, gh;

    public GearItem(Kind kind, int gw, int gh, Properties p) {
        super(p.stacksTo(1));
        this.kind = kind; this.gw = gw; this.gh = gh;
    }
    /** 들고 다닐 때 크기 (격자에는 못 넣지만 표시용) */
    public int[] foldedSize() { return kind == Kind.VEST ? new int[]{2, 3} : new int[]{3, 3}; }

    @Override
    public void appendHoverText(ItemStack st, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        GridContents g = st.getOrDefault(Gear.GRID.get(), GridContents.EMPTY);
        tip.add(Component.translatable(kind == Kind.VEST ? "tooltip.encroach.gear.vest" : "tooltip.encroach.gear.backpack").withStyle(ChatFormatting.GRAY));
        tip.add(Component.translatable("tooltip.encroach.gear.grid", gw, gh, g.used(), gw * gh).withStyle(ChatFormatting.DARK_AQUA));
        if (!g.isEmpty()) tip.add(Component.translatable("tooltip.encroach.gear.items", g.entries().size()).withStyle(ChatFormatting.DARK_GRAY));
    }
}
