package com.example.encroach.cosmetic;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** 치장 아이템 — 오른쪽 클릭 = 그 칸에 바로 입기(입고 있던 것과 맞바꿈), 또는 U 키 치장 창에 넣기 */
public class CosmeticItem extends Item {
    public final String id;
    public final Cosmetics.Slot slot;
    public CosmeticItem(String id, Cosmetics.Slot slot, Properties p) { super(p); this.id = id; this.slot = slot; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack st = p.getItemInHand(hand);
        if (!level.isClientSide && p instanceof ServerPlayer sp) {
            var h = Cosmetics.slots(sp);
            ItemStack old = h.getStackInSlot(slot.ordinal()).copy();
            h.setStackInSlot(slot.ordinal(), st.copyWithCount(1));
            p.setItemInHand(hand, old);
            level.playSound(null, p.blockPosition(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 0.8F, 1.1F);
            Cosmetics.sync(sp, true);
        }
        return InteractionResultHolder.sidedSuccess(p.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("tooltip.encroach.cosmetic.slot", Component.translatable("gui.encroach.cosmetic.slot." + slot.name().toLowerCase()))
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        tip.add(Component.translatable("tooltip.encroach.cosmetic.how").withStyle(ChatFormatting.DARK_GRAY));
    }
}
