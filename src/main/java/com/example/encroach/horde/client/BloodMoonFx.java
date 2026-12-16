package com.example.encroach.horde.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.DrugOverlay;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** 블러드 문 붉은 연출: 화면 가장자리 붉은 비네트 + 안개/하늘색 붉게. */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class BloodMoonFx {
    private BloodMoonFx() {}

    @SubscribeEvent
    public static void clientTick(ClientTickEvent.Post e) {
        float target = BloodMoonClient.active() && Minecraft.getInstance().level != null ? 1F : 0F;
        float f = BloodMoonClient.fade + (target - BloodMoonClient.fade) * 0.04F;   // 부드럽게 들고남
        if (Math.abs(target - f) < 0.01F) f = target;
        BloodMoonClient.fade = Mth.clamp(f, 0F, 1F);
    }

    @SubscribeEvent
    public static void registerGui(RegisterGuiLayersEvent e) {
        e.registerBelow(VanillaGuiLayers.CROSSHAIR, EncroachMod.id("bloodmoon_vignette"), (g, dt) -> {
            float k = BloodMoonClient.fade;
            if (k <= 0.01F) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui) return;
            float time = mc.player.tickCount + dt.getGameTimeDeltaPartialTick(false);
            float pulse = 0.78F + 0.22F * Mth.sin(time * 0.05F);   // 느린 맥동
            DrugOverlay.vignette(g, g.guiWidth(), g.guiHeight(), 0.9F * k * pulse, 0x8A0A0A);
        });
    }

    @SubscribeEvent
    public static void fogColor(ViewportEvent.ComputeFogColor e) {
        float k = BloodMoonClient.fade;
        if (k <= 0.01F) return;
        // 하늘·안개 색을 어두운 핏빛으로 당김
        e.setRed(Mth.lerp(k * 0.75F, e.getRed(), 0.42F));
        e.setGreen(Mth.lerp(k * 0.75F, e.getGreen(), 0.04F));
        e.setBlue(Mth.lerp(k * 0.75F, e.getBlue(), 0.05F));
    }
}
