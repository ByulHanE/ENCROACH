package com.example.encroach.client.gui;

import com.example.encroach.EncroachMod;
import com.example.encroach.network.StrugglePayloads;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 힘겨루기 화면: 줄다리기 게이지 + "스페이스 연타!" + 붉은 테두리.
 * 붙잡혀 있는 동안 스페이스(점프 키)를 누를 때마다 서버로 '연타' 패킷을 보냄.
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class StruggleHud {
    private StruggleHud() {}

    private static float shown;
    private static int ticks;
    private static float pulse; // 누를 때 게이지가 번쩍

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (!StruggleClientState.active) return;
        if (++StruggleClientState.sinceUpdate > 20 || mc.player == null) { StruggleClientState.active = false; return; } // 소식이 끊기면 닫음
        if (StruggleClientState.justStarted) { StruggleClientState.justStarted = false; shown = StruggleClientState.meter; ticks = 0; }
        ticks++;
        pulse = Math.max(0, pulse - 0.2F);
        while (mc.options.keyJump.consumeClick()) {
            PacketDistributor.sendToServer(StrugglePayloads.Mash.INSTANCE);
            pulse = 1.0F;
            mc.player.playSound(SoundEvents.PLAYER_ATTACK_WEAK, 0.4F, 0.8F + StruggleClientState.meter * 0.6F);
        }
    }

    public static void render(GuiGraphics g, DeltaTracker delta) {
        if (!StruggleClientState.active) return;
        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;
        int W = g.guiWidth(), H = g.guiHeight();
        float pt = delta.getGameTimeDeltaPartialTick(false);
        shown = Mth.lerp(0.35F, shown, StruggleClientState.meter);

        // 붉은 테두리: 감염체가 이길수록 진해지고 맥박치듯 떨림
        float danger = 1.0F - shown;
        int a = (int) (Mth.clamp(danger * 0.55F + Mth.sin((ticks + pt) * 0.5F) * 0.08F, 0, 0.7F) * 255);
        int edge = (a << 24) | 0x7A0010;
        int t = 18;
        g.fillGradient(0, 0, W, t, edge, 0x007A0010);
        g.fillGradient(0, H - t, W, H, 0x007A0010, edge);
        g.fill(0, 0, 6, H, edge);
        g.fill(W - 6, 0, W, H, edge);

        // 줄다리기 게이지: 왼쪽 = 감염체(빨강), 오른쪽 = 나(흰색). 노란 표시가 경계
        int bw = 180, bh = 10;
        int shake = danger > 0.7F && !com.example.encroach.client.Comfort.motion() ? (int) (Mth.sin((ticks + pt) * 2.3F) * 2) : 0;
        int x0 = W / 2 - bw / 2 + shake, y0 = H * 3 / 4 - 10; // 얼굴을 가리지 않게 화면 아래쪽
        int split = x0 + (int) (bw * shown);
        g.fill(x0 - 2, y0 - 2, x0 + bw + 2, y0 + bh + 2, 0xCC000000);
        g.fill(x0, y0, split, y0 + bh, 0xFFB01020);
        g.fill(split, y0, x0 + bw, y0 + bh, pulse > 0 ? 0xFFFFFFFF : 0xFFD8D0C8);
        g.fill(split - 1, y0 - 4, split + 1, y0 + bh + 4, 0xFFFFE070);
        g.fill(x0, y0 + bh + 4, x0 + (int) (bw * StruggleClientState.timeLeft), y0 + bh + 5, 0xAAFFFFFF); // 남은 시간

        boolean blink = (ticks / 4) % 2 == 0;
        int bump = (int) (pulse * 3);
        g.drawCenteredString(font, Component.translatable("hud.encroach.struggle_title"), W / 2, y0 - 26, 0xFFFF4040);
        g.drawCenteredString(font, Component.translatable("hud.encroach.struggle_mash", mc.options.keyJump.getTranslatedKeyMessage()),
                W / 2, y0 - 14 - bump, blink ? 0xFFFFFFFF : 0xFFFFE070);
    }
}
