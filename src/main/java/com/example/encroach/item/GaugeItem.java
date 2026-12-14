package com.example.encroach.item;

import com.example.encroach.core.EncroachData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 잠식 측정기: 우클릭하면 전용 단말기 화면(잠식 현황·레이더 / 생체 정보 / 지역 지도)을 연다. describe 는 /encroach info 용 */
public class GaugeItem extends Item {
    public GaugeItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer sp) com.example.encroach.core.GaugeData.send(sp, true);       // 전용 단말기 화면 열기
        player.playSound(net.minecraft.sounds.SoundEvents.BEACON_POWER_SELECT, 0.5F, 1.8F);
        player.getCooldowns().addCooldown(this, 10);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    public static Component describe(EncroachData d) {
        long next = d.nextPhasePoints();
        Component base = next < 0
                ? Component.translatable("message.encroach.gauge_max", d.phase(), d.points())
                : Component.translatable("message.encroach.gauge", d.phase(), d.points(), next);
        if (d.lockTicks() > 0) {
            return base.copy().append(Component.translatable("message.encroach.gauge_locked", d.lockTicks() / 20));
        }
        return base;
    }
}
