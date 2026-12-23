package com.example.encroach.mixin.tacz;

import com.example.encroach.client.gun.MeleeAnim;
import com.example.encroach.melee.MeleeInspectNet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 근접무기 3인칭 살펴보기 (2026-12-20): TaCZ 살펴보기 키가 눌려 LocalPlayerInspect.inspect() 가 불릴 때
 * (1인칭 살펴보기 동작이 시작되는 그 자리) 자기 캐릭터의 3인칭 inspect 를 틀고, 틀었으면 서버에 알려 다른 사람에게도 보이게 함.
 * 총이나 inspect 클립이 없는 무기는 아무것도 안 함 (알림도 안 보냄).
 */
@Pseudo
@Mixin(targets = "com.tacz.guns.client.gameplay.LocalPlayerInspect", remap = false)
public abstract class LocalPlayerInspectMixin {
    @Inject(method = "inspect()V", at = @At("HEAD"), require = 0)
    private void encroach$meleeInspect(CallbackInfo ci) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null) return;
        if (MeleeAnim.onInspect(p)) {
            try {
                MeleeInspectNet.sendInspect();
            } catch (Throwable ignored) {          // 서버에 이 모드가 없거나 연결 전이면 혼자만 봄
            }
        }
    }
}
