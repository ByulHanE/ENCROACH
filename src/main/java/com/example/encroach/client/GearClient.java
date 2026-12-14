package com.example.encroach.client;

import com.example.encroach.EncroachConfig;
import com.example.encroach.EncroachMod;
import com.example.encroach.client.gui.GearScreen;
import com.example.encroach.gear.GearPayloads;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** 격자 인벤토리 (요구 #255): E 로 바닐라 인벤토리 대신 장비 화면을 엶 (창작 모드 · 설정 끔 · [기본 인벤토리] 버튼은 바닐라) */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class GearClient {
    private GearClient() {}

    @SubscribeEvent
    public static void opening(ScreenEvent.Opening e) {
        if (!(e.getNewScreen() instanceof InventoryScreen)) return;
        if (GearScreen.skipOnce) { GearScreen.skipOnce = false; return; }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.isCreative() || mc.getConnection() == null || !EncroachConfig.GRID_INVENTORY.get()) return;
        e.setCanceled(true);
        PacketDistributor.sendToServer(new GearPayloads.Open());
    }
}
