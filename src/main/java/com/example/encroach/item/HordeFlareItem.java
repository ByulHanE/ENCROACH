package com.example.encroach.item;

import com.example.encroach.entity.FlareProjectile;
import com.example.encroach.horde.HordeConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * 신호 플레어 — 손에 들고 우클릭을 누르고 있으면 입구의 뚜껑을 연다(아직 미발동). 놓으면 바라보는 방향에서
 * 조금 위로 플레어를 쏘아 올린다. 플레어는 붉게 타며 아주 천천히 떨어지고, 땅에 닿으면 한동안 빛나며
 * 감염체를 끌어모은다. 쓰면 1개 소모 + 재사용 대기.
 */
public class HordeFlareItem extends Item {
    public static final int USE_MAX = 72000;      // 계속 '사용 중'으로 두고 (뚜껑 연 채 대기)
    public static final int OPEN_TICKS = 10;      // 뚜껑이 다 열리는 데 걸리는 틱 — 이보다 짧게 놓으면 발사 안 함

    public HordeFlareItem(Properties p) { super(p); }

    @Override public UseAnim getUseAnimation(ItemStack s) { return UseAnim.NONE; }   // 평범하게 든 채 뚜껑만 열림(모델로 연출)
    @Override public int getUseDuration(ItemStack s, LivingEntity e) { return USE_MAX; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);                                                  // 뚜껑 열기 시작
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public void releaseUsing(ItemStack st, Level level, LivingEntity entity, int timeLeft) {
        int opened = USE_MAX - timeLeft;
        if (opened < OPEN_TICKS || !(level instanceof ServerLevel) || !(entity instanceof Player player)) return;
        FlareProjectile flare = new FlareProjectile(level, player);
        flare.shootFromRotation(player, player.getXRot() - 22F, player.getYRot(), 0F, 1.3F, 1.0F);   // 바라보는 방향 + 조금 위로
        level.addFreshEntity(flare);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.1F, 0.8F);
        player.getCooldowns().addCooldown(this, HordeConfig.FLARE_CD.get());
        if (!player.getAbilities().instabuild) st.shrink(1);
    }
}
