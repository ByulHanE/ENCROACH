package com.example.encroach.casino;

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

/** ㈜임도혁 전용 단말기 (휴대용 태블릿): 들고 오른쪽 클릭 → 화면 켜짐 → 로딩 → 메인 → 룰렛·경마·로또·투기장·사다리·충전/환전 */
public class TabletItem extends Item {
    public TabletItem(Properties p) { super(p); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) com.example.encroach.client.ClientHooks.openTablet(-1, 0L);
        else if (player instanceof ServerPlayer sp) {
            Casino.send(sp, new net.minecraft.nbt.CompoundTag());
            level.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.25F, 2.0F);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> tip, TooltipFlag f) {
        tip.add(Component.translatable("item.encroach.idh_tablet.howto").withStyle(ChatFormatting.GOLD));
    }
}
