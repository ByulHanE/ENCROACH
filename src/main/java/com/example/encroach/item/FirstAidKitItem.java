package com.example.encroach.item;

import com.example.encroach.ContaminationConfig;
import com.example.encroach.core.Contamination;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 상비약품(구급약): 꾹 눌러 알약을 삼킴. 식중독 1~2단계(설정값)를 고침.
 * 3단계(고열)부터는 듣지 않음 — 이때는 쓰지 않고 그대로 남음(해독 주사가 필요하다고 알려 줌).
 */
public class FirstAidKitItem extends Item {
    public FirstAidKitItem(Properties p) { super(p); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack s = player.getItemInHand(hand);
        int st = Contamination.stageOf(Contamination.poison(player).t());
        if (st > com.example.encroach.skill.Skills.firstAidMax(player, ContaminationConfig.FIRST_AID_MAX_STAGE.get())) {                // 이미 고열: 듣지 않음
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.encroach.first_aid_too_late").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(s);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(s);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (!level.isClientSide && user instanceof ServerPlayer p) {
            boolean ok = Contamination.cure(p, com.example.encroach.skill.Skills.firstAidMax(p, ContaminationConfig.FIRST_AID_MAX_STAGE.get()), 0);
            if (ok) com.example.encroach.skill.Skills.xp(p, com.example.encroach.skill.Skill.TOXICOLOGY, com.example.encroach.skill.SkillConfig.XP_TOX_MED.get());
            level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.6F, 1.3F);
            if (!ok) return stack;
            if (!p.getAbilities().instabuild) stack.shrink(1);
        }
        return stack;
    }

    @Override public int getUseDuration(ItemStack stack, LivingEntity e) { return 30; }
    @Override public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.EAT; }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("item.encroach.first_aid_kit.desc", ContaminationConfig.FIRST_AID_MAX_STAGE.get()).withStyle(ChatFormatting.GRAY));
    }
}
