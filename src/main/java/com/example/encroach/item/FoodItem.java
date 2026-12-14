package com.example.encroach.item;

import com.example.encroach.food.FoodDefs;
import com.example.encroach.food.Foods;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;

import java.util.Optional;

/** 잠식 음식 (food.FoodDefs 의 한 줄). 허기·포만은 설정값, 음료는 마시는 동작, 통조림은 조합에 쓰면 빈 깡통이 남음 */
public class FoodItem extends Item {
    public final FoodDefs.Def def;

    public FoodItem(FoodDefs.Def def, Properties p) { super(p); this.def = def; }

    /** 기본 음식 값 (등록용). 남는 것(깡통·그릇)과 먹는 시간까지 넣음 */
    public static FoodProperties base(FoodDefs.Def d, Item can) {
        FoodProperties.Builder b = new FoodProperties.Builder().nutrition(d.nutrition()).saturationModifier(d.sat());
        if (d.always()) b.alwaysEdible();
        for (FoodDefs.Eff e : d.effects()) b.effect(() -> new net.minecraft.world.effect.MobEffectInstance(e.effect(), e.ticks(), e.amp()), 1.0F);
        if (d.ret() == FoodDefs.Ret.CAN) b.usingConvertsTo(can);
        if (d.ret() == FoodDefs.Ret.BOWL) b.usingConvertsTo(net.minecraft.world.item.Items.BOWL);
        FoodProperties f = b.build();
        return new FoodProperties(f.nutrition(), f.saturation(), f.canAlwaysEat(), d.seconds(), f.usingConvertsTo(), f.effects());
    }

    @Override public FoodProperties getFoodProperties(ItemStack stack, LivingEntity entity) { return Foods.props(this); }
    @Override public UseAnim getUseAnimation(ItemStack stack) { return def.drink() ? UseAnim.DRINK : UseAnim.EAT; }
    @Override public SoundEvent getEatingSound() { return def.drink() ? SoundEvents.GENERIC_DRINK : super.getEatingSound(); }

    /** 놓는 요리(피자·치킨·꿔바로우): 웅크리고 바닥에 오른쪽 클릭 → 상에 올려놓음 (먹기는 그냥 오른쪽 클릭) */
    @Override
    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext ctx) {
        var feast = com.example.encroach.cooking.Cooking.FEASTS.get(def.id());
        net.minecraft.world.entity.player.Player p = ctx.getPlayer();
        if (feast == null || p == null || !p.isShiftKeyDown()) return super.useOn(ctx);
        ItemStack st = ctx.getItemInHand();
        if (com.example.encroach.core.Contamination.isContaminated(st)) {                       // 오염된 요리는 상에 못 올림 (조각으로 씻겨 나가지 않게)
            if (!ctx.getLevel().isClientSide) p.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.encroach.feast.tainted"), true);
            return net.minecraft.world.InteractionResult.FAIL;
        }
        net.minecraft.world.item.context.BlockPlaceContext bc = new net.minecraft.world.item.context.BlockPlaceContext(ctx);
        if (!bc.canPlace()) return net.minecraft.world.InteractionResult.FAIL;
        net.minecraft.world.level.block.state.BlockState s = feast.get().getStateForPlacement(bc);
        if (s == null || !s.canSurvive(ctx.getLevel(), bc.getClickedPos())) return net.minecraft.world.InteractionResult.FAIL;
        if (!ctx.getLevel().isClientSide) {
            ctx.getLevel().setBlock(bc.getClickedPos(), s, 11);
            ctx.getLevel().playSound(null, bc.getClickedPos(), net.minecraft.sounds.SoundEvents.WOOD_PLACE, net.minecraft.sounds.SoundSource.BLOCKS, 0.8F, 1.2F);
            if (!p.getAbilities().instabuild) st.shrink(1);
        }
        return net.minecraft.world.InteractionResult.sidedSuccess(ctx.getLevel().isClientSide);
    }

    /** 조합·버너에 쓰면 깡통·그릇이 남음 (12/7: 그릇 요리 — 밥으로 김밥·초밥·볶음밥 만들 때 그릇 돌려받음) */
    @Override public boolean hasCraftingRemainingItem(ItemStack stack) { return def.ret() != FoodDefs.Ret.NONE; }
    @Override public ItemStack getCraftingRemainingItem(ItemStack stack) {
        return switch (def.ret()) {
            case CAN -> new ItemStack(ModItems.EMPTY_CAN.get());
            case BOWL -> new ItemStack(net.minecraft.world.item.Items.BOWL);
            default -> ItemStack.EMPTY;
        };
    }

    /** 우유: 독·멀미(술 숙취) 풀림 (12/7) */
    @Override
    public ItemStack finishUsingItem(ItemStack stack, net.minecraft.world.level.Level level, LivingEntity entity) {
        ItemStack r = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide && "milk_carton".equals(def.id())) {
            entity.removeEffect(net.minecraft.world.effect.MobEffects.POISON);
            entity.removeEffect(net.minecraft.world.effect.MobEffects.CONFUSION);
        }
        return r;
    }
}
