package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.network.MobPayloads;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** 몸에 건 장비 키 (Curios 칸): 목걸이 칸 개 호루라기 불기 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class ModKeys {
    private ModKeys() {}
    public static final KeyMapping WHISTLE = new KeyMapping("key.encroach.whistle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, "key.categories.encroach");

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent e) { e.register(WHISTLE); }

    /** 탄 설명창 탄도 그래프 (12/7 · 11차, ZeroContact 없을 때) */
    @SubscribeEvent
    public static void tooltipFactories(net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent e) {
        if (EncroachMod.TACZ) com.example.encroach.compat.AmmoTrajectoryTooltip.factories(e);
    }
    @SubscribeEvent
    public static void tooltipGather(net.neoforged.neoforge.client.event.RenderTooltipEvent.GatherComponents e) {
        if (EncroachMod.TACZ) com.example.encroach.compat.AmmoTrajectoryTooltip.gather(e);
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) {
        if (EncroachMod.TACZ) com.example.encroach.compat.AmmoSelectClient.tick();                       // R 꾹 → 탄 종류 원형 창 (12/7 · 5차)
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;
        while (WHISTLE.consumeClick()) PacketDistributor.sendToServer(new MobPayloads.Whistle(true));
    }
}
