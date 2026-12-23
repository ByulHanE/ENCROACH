package com.example.encroach.mixin.tacz;

import com.example.encroach.melee.BatTraits;
import me.xjqsh.lrtactical.api.melee.MeleeAction;
import me.xjqsh.lrtactical.item.MeleeItem;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/** 야구 방망이 특성 (2026-12-20): LR 근접 공격(서버) 동안 무기 · 좌/우를 {@link BatTraits} 에 알림 — 다른 근접무기는 영향 없음 */
@Mixin(value = MeleeItem.class, remap = false)
public abstract class LrMeleeAttackMixin {
    @Inject(method = "attack(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;Lme/xjqsh/lrtactical/api/melee/MeleeAction;Ljava/util/List;I)V",
            at = @At("HEAD"), require = 0)
    private void encroach$batBegin(Player p, ItemStack stack, MeleeAction action, List<Entity> targets, int count, CallbackInfo ci) {
        BatTraits.begin(stack, action.getId());
    }

    @Inject(method = "attack(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;Lme/xjqsh/lrtactical/api/melee/MeleeAction;Ljava/util/List;I)V",
            at = @At("RETURN"), require = 0)
    private void encroach$batEnd(Player p, ItemStack stack, MeleeAction action, List<Entity> targets, int count, CallbackInfo ci) {
        BatTraits.end();
    }
}
