package com.example.encroach.item;

import com.example.encroach.horde.HordeConfig;
import com.example.encroach.horde.HordeManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 신호 플레어 — 터뜨리면 불빛·연기에 감염체가 몰려든다(작은 호드). 쓰면 1개 소모 + 재사용 대기. */
public class HordeFlareItem extends Item {
    public HordeFlareItem(Properties p) { super(p); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack st = player.getItemInHand(hand);
        if (level instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
            if (HordeManager.playerHorde(sl, sp)) {
                player.getCooldowns().addCooldown(this, HordeConfig.FLARE_CD.get());
                if (!player.getAbilities().instabuild) st.shrink(1);   // 창의 모드가 아니면 1개 소모
            }
        }
        return InteractionResultHolder.sidedSuccess(st, level.isClientSide);
    }
}
