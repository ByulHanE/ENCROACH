package com.example.encroach.mixin.tacz;

import com.example.encroach.client.gun.KatanaArms;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.util.RenderHelper;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 카타나 (2026-12-20): TaCZ · LR 1인칭 곧은 팔 대신 잠식 관절 팔 ({@link KatanaArms}) — 다른 무기는 그대로 */
@Mixin(value = RenderHelper.class, remap = false)
public abstract class FirstPersonArmMixin {
    @Inject(method = "renderFirstPersonArm(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/entity/HumanoidArm;Lcom/mojang/blaze3d/vertex/PoseStack;ILnet/minecraft/client/renderer/MultiBufferSource;)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private static void encroach$katanaArm(LocalPlayer player, HumanoidArm arm, PoseStack ps, int light, MultiBufferSource buf, CallbackInfo ci) {
        if (KatanaArms.draw(player, arm, ps, light, buf)) ci.cancel();
    }
}
