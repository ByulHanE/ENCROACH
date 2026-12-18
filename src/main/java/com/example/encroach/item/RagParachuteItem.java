package com.example.encroach.item;

import com.example.encroach.effect.ModEffects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 넝마 낙하산 — 일회용 소모품. 공중에서 쓰면 전개되어 느긋하게 내려오며 바라보는 쪽으로 어느 정도(과하지 않게) 방향을 조절할 수 있다.
 * 쓰는 즉시 1개 소모되고, 전개 중에는 다시 쓸 수 없다(공중 재사용 불가). 착지 여부와 상관없이 아이템은 이미 소모된 상태다.
 * 보급 낙하산처럼 맞으면 빠르게 추락하는 동작은 없다.
 */
public class RagParachuteItem extends Item {
    public RagParachuteItem(Properties p) { super(p); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack st = player.getItemInHand(hand);
        if (player.onGround() || player.isInWater() || player.isFallFlying() || player.hasEffect(ModEffects.PARACHUTING))
            return InteractionResultHolder.pass(st);                                  // 공중에서만 · 전개 중 재사용 불가
        if (!level.isClientSide) {
            player.addEffect(new MobEffectInstance(ModEffects.PARACHUTING, 1200, 0, false, false, false));
            player.resetFallDistance();
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.WOOL_BREAK, SoundSource.PLAYERS, 1.3F, 0.65F);         // 천이 펼쳐지는 '펄럭'
            if (!player.getAbilities().instabuild) st.shrink(1);                      // 일회용 — 바로 소모
        }
        return InteractionResultHolder.sidedSuccess(st, level.isClientSide);
    }
}
