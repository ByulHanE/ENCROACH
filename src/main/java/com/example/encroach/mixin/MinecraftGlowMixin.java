package com.example.encroach.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 반려견이 짖어서 알린 적: 주인 화면에서만 3초 동안 테두리 빛 (서버 발광 효과를 쓰지 않아 다른 사람에겐 안 보임) */
@Mixin(Minecraft.class)
public abstract class MinecraftGlowMixin {
    @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true, require = 0)
    private void encroach$dogSpotted(Entity e, CallbackInfoReturnable<Boolean> cir) {
        if (com.example.encroach.client.MobClient.spotted(e)) cir.setReturnValue(true);
    }
}
