package com.example.encroach.compat;

import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/** 저격소총 규칙의 클라 쪽 (요구 #253) — 클라에서만 불림 */
final class SniperRuleClient {
    private SniperRuleClient() {}
    private static long lastHint;

    static boolean aimed(Player p) {
        if (!(p instanceof LocalPlayer lp)) return true;
        return IClientPlayerGunOperator.fromLocalPlayer(lp).getClientAimingProgress(1.0F) >= 0.9F;
    }

    static void hint() {
        long now = System.currentTimeMillis();
        if (now - lastHint < 1500) return;
        lastHint = now;
        LocalPlayer p = Minecraft.getInstance().player;
        if (p != null) p.displayClientMessage(Component.translatable("encroach.sniper.need_aim"), true);
    }
}
