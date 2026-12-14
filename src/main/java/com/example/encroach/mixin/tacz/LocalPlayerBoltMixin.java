package com.example.encroach.mixin.tacz;

import com.tacz.guns.client.gameplay.LocalPlayerBolt;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 저격소총 규칙 (요구 #253): TaCZ 가 매 틱 부르는 노리쇠 자동 당기기(tickAutoBolt → bolt())를 저격소총이면 건너뜀.
 * → 약실이 비면 플레이어가 마우스 왼쪽을 눌러야 TaCZ 사격 처리(preCheck: 수동 노리쇠 · 약실 빔 → bolt)로 장전됨.
 * TaCZ 가 없으면 이 믹스인 설정(encroach.tacz.mixins.json, required=false)은 그냥 건너뜀.
 */
@Mixin(value = LocalPlayerBolt.class, remap = false)
public abstract class LocalPlayerBoltMixin {
    @Redirect(method = "tickAutoBolt", at = @At(value = "INVOKE", target = "Lcom/tacz/guns/client/gameplay/LocalPlayerBolt;bolt()V"), require = 0)
    private void encroach$manualBolt(LocalPlayerBolt self) {
        if (com.example.encroach.compat.SniperRule.manualBolt(Minecraft.getInstance().player)) return;
        var p = Minecraft.getInstance().player;                                     // 재블린: 앞 덮개는 사격 키로 직접 벗김 (요구 #264)
        if (p != null && com.example.encroach.compat.JavelinRule.is(p.getMainHandItem())) return;
        self.bolt();
    }
}
