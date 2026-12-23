package com.example.encroach.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

/** 탄 걸림 안내 (클라에서만 불림) */
final class JamRuleClient {
    private JamRuleClient() {}
    private static long last;
    static void hint(boolean canReload) {
        long now = System.currentTimeMillis();
        if (now - last < 1200) return;
        last = now;
        LocalPlayer p = Minecraft.getInstance().player;
        if (p != null) p.displayClientMessage(Component.translatable(canReload ? "encroach.gun.jammed" : "encroach.gun.jammed_noammo"), true);
    }
}
