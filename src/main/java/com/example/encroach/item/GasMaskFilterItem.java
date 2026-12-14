package com.example.encroach.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** 방독면 필터 (12/11) — 들고 우클릭: 쓰고 있는(없으면 다른 손에 든) 방독면의 필터를 새것으로 */
public class GasMaskFilterItem extends Item {
    public GasMaskFilterItem(Properties p) { super(p.stacksTo(16)); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
        ItemStack f = p.getItemInHand(h);
        ItemStack m = p.getItemBySlot(EquipmentSlot.HEAD);
        if (!(m.getItem() instanceof GasMaskItem)) m = p.getItemInHand(h == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (!(m.getItem() instanceof GasMaskItem)) {
            if (!l.isClientSide) p.displayClientMessage(Component.translatable("message.encroach.gas_mask.no_mask").withStyle(ChatFormatting.GRAY), true);
            return InteractionResultHolder.fail(f);
        }
        if (m.getDamageValue() == 0) {
            if (!l.isClientSide) p.displayClientMessage(Component.translatable("message.encroach.gas_mask.full").withStyle(ChatFormatting.GRAY), true);
            return InteractionResultHolder.fail(f);
        }
        if (!l.isClientSide) {
            m.setDamageValue(0);
            if (!p.isCreative()) f.shrink(1);
            l.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ARMOR_EQUIP_CHAIN.value(), SoundSource.PLAYERS, 0.8F, 1.3F);
            p.displayClientMessage(Component.translatable("message.encroach.gas_mask.swapped").withStyle(ChatFormatting.DARK_AQUA), true);
        }
        p.getCooldowns().addCooldown(this, 20);
        return InteractionResultHolder.sidedSuccess(f, l.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack st, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("tooltip.encroach.gas_mask_filter").withStyle(ChatFormatting.GRAY));
    }
}
