package com.example.encroach.mixin.tacz;

import com.example.encroach.compat.AmmoSelectClient;
import com.tacz.guns.client.input.ReloadKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 재장전 키(R) 길게 누르기 → 탄 종류 고르기 원형 창 (12/7 · 5차).
 * R 을 누르는 순간의 TaCZ 재장전을 잠시 붙잡아 두고, 짧게 떼면 원래대로 재장전 · 0.25초 넘게 누르고 있으면 원형 창.
 */
@Mixin(value = ReloadKey.class, remap = false)
public abstract class ReloadKeyHoldMixin {
    @Inject(method = "onReloadPress", at = @At("HEAD"), cancellable = true, require = 0)
    private static void encroach$holdForWheel(CallbackInfoReturnable<Boolean> cir) {
        if (AmmoSelectClient.interceptPress()) cir.setReturnValue(true);
    }
}
