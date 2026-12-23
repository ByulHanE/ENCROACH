package com.example.encroach.item;

import com.example.encroach.smoke.Smoking;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 담배 한 갑 (내구도 = 남은 개비). 주 손에 들고 우클릭:
 *   인벤토리에 라이터나 성냥이 있으면 → 갑을 털어 한 개비 꺼내 불붙이고 3~4 모금 피운 뒤 꽁초를 튕겨 버림 (Smoking)
 *   없으면 → '불이 없다' 안내
 */
public class CigarettePackItem extends Item {
    public CigarettePackItem(Properties p) { super(p); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack st = p.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND) return InteractionResultHolder.pass(st);
        if (Smoking.busy(p)) return InteractionResultHolder.fail(st);
        if (Smoking.fire(p) == null) {
            if (!level.isClientSide) p.displayClientMessage(Component.translatable("item.encroach.cigarette_pack.no_fire").withStyle(ChatFormatting.GRAY), true);
            return InteractionResultHolder.fail(st);
        }
        if (p instanceof ServerPlayer sp) Smoking.start(sp);
        return InteractionResultHolder.consume(st);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("item.encroach.cigarette_pack.left", s.getMaxDamage() - s.getDamageValue()).withStyle(ChatFormatting.GRAY));
        t.add(Component.translatable("item.encroach.cigarette_pack.desc").withStyle(ChatFormatting.DARK_GRAY));
    }
}
