package com.example.encroach.mixin.tacz;

import com.tacz.guns.api.entity.ShootResult;
import com.tacz.guns.client.gameplay.LocalPlayerShoot;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 재블린 사격 키 누르고 있기 (요구 #267, SBW 방식): 앞 덮개를 벗긴 재블린이면 사격 키를 눌렀을 때 TaCZ 가 바로 쏘지 않게 막고
 * 잠금을 시작함. 키를 떼면 JavelinClient.tick 이 직접 쏨. TaCZ 가 없으면 이 믹스인 설정(required=false)은 건너뜀.
 */
@Mixin(value = LocalPlayerShoot.class, remap = false)
public abstract class LocalPlayerShootMixin {
    @Inject(method = "shoot", at = @At("HEAD"), cancellable = true, require = 0)
    private void encroach$javelinHold(CallbackInfoReturnable<ShootResult> cir) {
        var p = Minecraft.getInstance().player;
        if (com.example.encroach.compat.JavelinClient.interceptShoot(p) || com.example.encroach.compat.IglaClient.interceptShoot(p))   // 이글라: 안 잠기면 안 쏨 (요구 #273)
            cir.setReturnValue(ShootResult.COOL_DOWN);
    }
}
