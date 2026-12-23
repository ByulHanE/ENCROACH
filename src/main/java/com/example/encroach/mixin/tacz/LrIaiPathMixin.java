package com.example.encroach.mixin.tacz;

import com.example.encroach.client.gun.KatanaIai;
import me.xjqsh.lrtactical.api.melee.MeleeAction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/** 카타나 거합 (2026-12-20): LR 이 고른 대상(끝 자리 둘레) 대신 지나온 길 전체 ({@link KatanaIai}) — LR 이 없으면 적용 안 됨 */
@Pseudo
@Mixin(targets = "me.xjqsh.lrtactical.item.MeleeItem", remap = false)
public abstract class LrIaiPathMixin {
    @Inject(method = "collectTargets(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;Lme/xjqsh/lrtactical/api/melee/MeleeAction;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)Ljava/util/List;",
            at = @At("RETURN"), cancellable = true, require = 0)
    private void encroach$iaiPath(Player player, ItemStack stack, MeleeAction action, Vec3 eye, Vec3 look, CallbackInfoReturnable<List<Entity>> cir) {
        if (action != MeleeAction.RIGHT || !player.level().isClientSide()) return;
        List<Entity> path = KatanaIai.targets(player);
        if (path != null) cir.setReturnValue(path);
    }
}
