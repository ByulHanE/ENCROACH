package com.example.encroach.item;

import com.example.encroach.DogConfig;
import com.example.encroach.effect.ModEffects;
import com.example.encroach.entity.pet.CompanionDogEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** 수제 개 사료: 개에게 먹이거나 반려 그릇에 담음. 사람이 먹으면 허기 +3 · '개밥 체기' 10초 (겹쳐 먹으면 시간만 다시 10초) */
public class DogFoodItem extends Item {
    public DogFoodItem(Properties p) { super(p); }

    @Override
    public ItemStack finishUsingItem(ItemStack st, Level l, LivingEntity e) {
        ItemStack r = super.finishUsingItem(st, l, e);
        if (!l.isClientSide && e instanceof Player p) {
            int t = DogConfig.GUT_TICKS.get();
            if (t > 0) { p.removeEffect(ModEffects.KIBBLE_GUT); p.addEffect(new MobEffectInstance(ModEffects.KIBBLE_GUT, t, 0)); }
            for (CompanionDogEntity d : l.getEntitiesOfClass(CompanionDogEntity.class, p.getBoundingBox().inflate(8))) d.tilt(p);   // 개가 고개를 갸웃
        }
        return r;
    }

    @Override
    public void appendHoverText(ItemStack st, TooltipContext ctx, List<Component> tip, TooltipFlag f) {
        tip.add(Component.translatable("item.encroach.dog_food.desc").withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
