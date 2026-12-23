package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** 재블린 조준 장치 화면 · 잠금 (요구 #263 · #265) — TaCZ 가 있을 때만 compat.JavelinClient 를 부름 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class JavelinHud {
    private JavelinHud() {}

    /** 3인칭 자세 등록 (요구 #268) */
    @SubscribeEvent
    public static void setup(FMLClientSetupEvent e) {
        if (EncroachMod.TACZ) e.enqueueWork(com.example.encroach.compat.JavelinThirdPerson::register);
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) {
        if (EncroachMod.TACZ) { com.example.encroach.compat.JavelinClient.tick(); com.example.encroach.compat.IglaClient.tick(); }
    }

    /** 화면 좌표 계산용 최종 시야각 (TaCZ 확대 포함) */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void fov(ViewportEvent.ComputeFov e) {
        if (EncroachMod.TACZ) com.example.encroach.compat.JavelinClient.fov = (float) e.getFOV();
    }

    /** 조준 장치에 눈을 대면 1인칭 총(발사관 · 눈가리개)을 그리지 않음 — CLU 화면이 대신 보임 */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void hand(RenderHandEvent e) {
        if (EncroachMod.TACZ && (com.example.encroach.compat.JavelinClient.scoped(e.getPartialTick()) || com.example.encroach.compat.IglaClient.scoped(e.getPartialTick()) || com.example.encroach.compat.Pr7Client.scoped(e.getPartialTick()))) e.setCanceled(true);   // 이글라 조준경 (요구 #273)
    }

    public static void render(GuiGraphics g, DeltaTracker dt) {
        if (EncroachMod.TACZ) { com.example.encroach.compat.JavelinClient.render(g, dt); com.example.encroach.compat.IglaClient.render(g, dt); com.example.encroach.compat.Pr7Client.render(g, dt); }   // 철관 저격총 조준경 (12/11)
    }
}
