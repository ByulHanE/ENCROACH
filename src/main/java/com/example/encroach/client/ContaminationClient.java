package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.core.Contamination;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.IItemDecorator;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * 오염된 음식 표시 (클라이언트):
 *  - 설명에 '오염됨' 줄
 *  - 칸 안의 아이콘 위에 검보라 얼룩을 덮음 (색이 어두워지고 군데군데 곰팡이 얼룩)
 */
public final class ContaminationClient {
    private ContaminationClient() {}

    @EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
    public static final class Game {
        @SubscribeEvent
        public static void tooltip(ItemTooltipEvent e) {
            if (!Contamination.isContaminated(e.getItemStack())) return;
            e.getToolTip().add(1, Component.translatable("tooltip.encroach.contaminated").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD));
            e.getToolTip().add(2, Component.translatable("tooltip.encroach.contaminated.desc").withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    @EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static final class Mod {
        @SubscribeEvent
        public static void decorations(RegisterItemDecorationsEvent e) {
            for (Item it : BuiltInRegistries.ITEM)                                   // 음식이 될 수 있는 모든 아이템
                if (it.components().has(DataComponents.FOOD)) { e.register(it, STAIN); e.register(it, FRESH_BAR); }
        }
    }

    /** 얼룩 무늬 (16×16 안의 점): 가장자리에서 번져 들어오는 곰팡이 자국 */
    private static final int[][] BLOTS = {{1, 2, 3}, {4, 1, 2}, {11, 3, 3}, {13, 9, 2}, {2, 11, 3}, {7, 13, 2}, {9, 7, 2}, {5, 6, 1}, {12, 13, 2}};

    static final IItemDecorator STAIN = (GuiGraphics g, Font font, ItemStack stack, int x, int y) -> {
        if (!Contamination.isContaminated(stack)) return false;
        g.pose().pushPose();
        g.pose().translate(0, 0, 190);
        g.fill(x, y, x + 16, y + 16, 0x5A1A0820);                                // 전체를 어둡게
        for (int[] b : BLOTS) {
            int r = b[2];
            for (int dy = -r; dy <= r; dy++) for (int dx = -r; dx <= r; dx++) {
                if (dx * dx + dy * dy > r * r) continue;
                int px = x + b[0] + dx, py = y + b[1] + dy;
                if (px < x || py < y || px >= x + 16 || py >= y + 16) continue;
                int c = dx * dx + dy * dy < (r - 1) * (r - 1) ? 0xB0301038 : 0x90502060;   // 진한 속 + 옅은 테
                g.fill(px, py, px + 1, py + 1, c);
            }
        }
        g.pose().popPose();
        return true;
    };

    /** 신선도 막대: 보관 기간의 절반이 지나면 칸 아래에 남은 기간 (초록 → 노랑 → 빨강) */
    static final IItemDecorator FRESH_BAR = (GuiGraphics g, Font font, ItemStack stack, int x, int y) -> {
        net.minecraft.client.multiplayer.ClientLevel lv = net.minecraft.client.Minecraft.getInstance().level;
        if (lv == null || stack.isDamageableItem() || !com.example.encroach.food.Foods.perishable(stack)) return false;
        float a = com.example.encroach.food.Foods.age(stack, lv.getGameTime());
        if (a < 0.5F) return false;
        float left = Math.max(0, 1 - a);
        int w = Math.round(13 * left * 2);                                         // 절반 지점 = 가득
        int col = net.minecraft.util.Mth.hsvToRgb(Math.max(0, left * 2) / 3.0F, 1.0F, 1.0F);
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        g.fill(x + 2, y + 13, x + 15, y + 15, 0xFF000000);
        g.fill(x + 2, y + 13, x + 2 + Math.min(13, w), y + 14, 0xFF000000 | col);
        g.pose().popPose();
        return true;
    };
}
