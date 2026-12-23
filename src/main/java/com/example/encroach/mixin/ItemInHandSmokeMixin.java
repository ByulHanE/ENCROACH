package com.example.encroach.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 담배 3인칭: 피우는 동안 손에 든 아이템(담뱃갑)은 그리지 않음 — 손 · 소품은 SmokeClient.CigLayer 가 그림 */
@Mixin(ItemInHandLayer.class)
public abstract class ItemInHandSmokeMixin {
    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true, require = 0)
    private void encroach$hideWhileSmoking(LivingEntity e, ItemStack stack, ItemDisplayContext ctx, HumanoidArm arm, PoseStack ps, MultiBufferSource buf, int light, CallbackInfo ci) {
        if (com.example.encroach.client.SmokeClient.hidesHeld(e)) ci.cancel();
    }
}
