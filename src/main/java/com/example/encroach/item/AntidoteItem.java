package com.example.encroach.item;

import com.example.encroach.EncroachConfig;
import com.example.encroach.effect.ModEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 주사기 약 (해독제 계열). 꾹 누르고 있으면 자기 몸에 놓고, 다른 생물을 우클릭하면 그 생물에게 놓아 줌.
 *  - 균사 억제제: 균사 침투 1단계 낮춤 (싸고 빠름)
 *  - 해독제: 설정값(기본 2)단계 낮춤
 *  - 고농축 해독제: 균사 침투를 모두 지우고 60초 동안 '접종'(새로 감염되지 않음)
 *  - 재생 촉진제: 재생 II 10초 + 감염으로 생긴 나약함·구속 해제 (균사는 그대로)
 *  - 해독 주사: 식중독 모든 단계 제거 + 잠시 오염 음식 면역 (core.Contamination)
 */
public class AntidoteItem extends Item {
    public enum Kind { SUPPRESSANT, ANTIDOTE, CONCENTRATED, REGEN, DETOX }
    private final Kind kind;

    public AntidoteItem(Kind kind, Properties props) {
        super(props);
        this.kind = kind;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (!level.isClientSide) inject(user, true);
        if (!(user instanceof Player p && p.getAbilities().instabuild)) stack.shrink(1);
        return stack;
    }

    /** 다른 생물에게 놓아 줌 (주민·동료·늑대 등) */
    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!player.level().isClientSide) {
            inject(target, false);
            giveXp(player);
            if (!player.getAbilities().instabuild) stack.shrink(1);
        }
        return InteractionResult.sidedSuccess(player.level().isClientSide);
    }

    /** 자기 몸에 놓는 동작 중 소리: 바늘 튕기기(2번) → 찌름 → 밀대 누름 (동작 타이밍은 client.SyringeAnim 과 같음) */
    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        if (level.isClientSide) return;
        int dur = getUseDuration(stack, user), el = dur - remaining;
        if (el == Math.round(dur * 0.17F) || el == Math.round(dur * 0.25F))
            level.playSound(null, user.getX(), user.getEyeY(), user.getZ(), SoundEvents.GLASS_HIT, SoundSource.PLAYERS, 0.35F, 1.9F);
        if (el == Math.round(dur * 0.50F))
            level.playSound(null, user.getX(), user.getEyeY(), user.getZ(), SoundEvents.BEE_STING, SoundSource.PLAYERS, 0.8F, 1.6F);
        if (el == Math.round(dur * 0.58F))
            level.playSound(null, user.getX(), user.getEyeY(), user.getZ(), SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 0.5F, 1.5F);
    }

    /** 감염학 레벨이 높으면 억제제·해독제가 한 단계 더 낮춤 (남에게 놓을 땐 놓는 사람 기준이 아니라 그 대상이 플레이어일 때만) */
    private static int skillUser(LivingEntity e) { return com.example.encroach.skill.Skills.antidoteExtra(e); }

    /** 의약품을 쓰면 해당 분야 경험치 */
    private void giveXp(Player p) {
        switch (kind) {
            case SUPPRESSANT -> com.example.encroach.skill.Skills.xp(p, com.example.encroach.skill.Skill.INFECTION, com.example.encroach.skill.SkillConfig.XP_INF_MED.get() * 0.7);
            case ANTIDOTE -> com.example.encroach.skill.Skills.xp(p, com.example.encroach.skill.Skill.INFECTION, com.example.encroach.skill.SkillConfig.XP_INF_MED.get());
            case CONCENTRATED -> com.example.encroach.skill.Skills.xp(p, com.example.encroach.skill.Skill.INFECTION, com.example.encroach.skill.SkillConfig.XP_INF_MED.get() * 1.6);
            case REGEN -> com.example.encroach.skill.Skills.xp(p, com.example.encroach.skill.Skill.PHARMA, com.example.encroach.skill.SkillConfig.XP_PHARMA.get() * 0.4);
            case DETOX -> com.example.encroach.skill.Skills.xp(p, com.example.encroach.skill.Skill.TOXICOLOGY, com.example.encroach.skill.SkillConfig.XP_TOX_MED.get() * 1.6);
        }
    }

    private void inject(LivingEntity e, boolean self) {
        Level level = e.level();
        switch (kind) {
            case SUPPRESSANT -> lower(e, 1 + skillUser(e));
            case ANTIDOTE -> lower(e, EncroachConfig.ANTIDOTE_LEVELS.get() + skillUser(e));
            case CONCENTRATED -> {
                e.removeEffect(ModEffects.MYCELIUM);
                e.addEffect(new MobEffectInstance(ModEffects.INOCULATED, 1200, 0, false, true, true));
            }
            case REGEN -> {
                e.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
                e.removeEffect(MobEffects.WEAKNESS);
                e.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            }
            case DETOX -> com.example.encroach.core.Contamination.cure(e, 4, com.example.encroach.ContaminationConfig.DETOX_IMMUNE_TICKS.get());
        }
        if (self && e instanceof Player p) giveXp(p);
        if (!self) {                                                                     // 남에게 놓을 땐 바로
            level.playSound(null, e.blockPosition(), SoundEvents.BEE_STING, SoundSource.PLAYERS, 0.8F, 1.6F);
            level.playSound(null, e.blockPosition(), SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 0.6F, 1.4F);
        }
        if (level instanceof ServerLevel sl) {
            sl.sendParticles(kind == Kind.REGEN ? ParticleTypes.HEART : kind == Kind.DETOX ? ParticleTypes.GLOW : ParticleTypes.HAPPY_VILLAGER, e.getX(), e.getY() + e.getBbHeight() * 0.6, e.getZ(), 6, 0.3, 0.3, 0.3, 0.02);
        }
    }

    private static void lower(LivingEntity e, int levels) {
        MobEffectInstance cur = e.getEffect(ModEffects.MYCELIUM);
        if (cur == null) return;
        int lower = cur.getAmplifier() - levels;
        e.removeEffect(ModEffects.MYCELIUM);
        if (lower >= 0) e.addEffect(new MobEffectInstance(ModEffects.MYCELIUM, cur.getDuration(), lower, false, true, true));
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) { return kind == Kind.SUPPRESSANT ? 24 : 32; }

    /** 1인칭·3인칭 동작은 client.SyringeAnim 이 직접 그림 */
    @Override
    public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.NONE; }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("item.encroach." + switch (kind) {
            case SUPPRESSANT -> "mycelium_suppressant"; case ANTIDOTE -> "antidote"; case CONCENTRATED -> "concentrated_antidote"; case REGEN -> "regen_stimulant";
            case DETOX -> "detox_injection";
        } + ".desc", kind == Kind.DETOX ? com.example.encroach.ContaminationConfig.DETOX_IMMUNE_TICKS.get() / 20 : EncroachConfig.ANTIDOTE_LEVELS.get()).withStyle(ChatFormatting.GRAY));
        tip.add(Component.translatable("item.encroach.syringe.hint").withStyle(ChatFormatting.DARK_GRAY));
    }
}
