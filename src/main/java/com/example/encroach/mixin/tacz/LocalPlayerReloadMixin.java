package com.example.encroach.mixin.tacz;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.gameplay.LocalPlayerReload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 파이프 샷건 (요구 #283): 탄 2발이 모두 들어 있으면 R 을 눌러도 장전하지 않고
 * 총을 한 번 들어 바라보는 동작(reload_full)만 함 — TaCZ 윈체스터 1866 처럼.
 * 장전 요청 자체를 보내지 않으므로 서버 쪽 장전 · 소리도 없음.
 */
@Mixin(value = LocalPlayerReload.class, remap = false)
public abstract class LocalPlayerReloadMixin {
    private static final ResourceLocation ENCROACH$PIPE = ResourceLocation.fromNamespaceAndPath("encroach_gun", "pipe_shotgun");

    @Shadow @Final private LocalPlayer player;

    @Inject(method = "reload", at = @At("HEAD"), cancellable = true, require = 0)
    private void encroach$fullGlance(CallbackInfo ci) {
        if (player == null) return;
        var st = player.getMainHandItem();
        IGun gun = IGun.getIGunOrNull(st);
        if (gun == null || !ENCROACH$PIPE.equals(gun.getGunId(st))) return;
        int max = TimelessAPI.getCommonGunIndex(ENCROACH$PIPE).map(i -> i.getGunData().getAmmoAmount()).orElse(2);
        if (gun.getCurrentAmmoCount(st) < max) return;                 // 덜 찼으면 원래대로 장전
        TimelessAPI.getGunDisplay(st).ifPresent(d -> {
            var sm = d.getAnimationStateMachine();
            if (sm != null) sm.trigger("encroach_glance");
        });
        ci.cancel();
    }
}
