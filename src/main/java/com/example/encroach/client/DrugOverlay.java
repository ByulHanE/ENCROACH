package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.effect.ModEffects;
import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * 인젝터 약물 효과의 화면 연출 (클라이언트).
 *  - 시야 협착: 시야각을 좁히고(단계당 12%) 화면 가장자리를 어둡게 + 숨쉬듯 천천히 조였다 풀림
 *  - 수전증: 화면이 미세하게 떨림
 *  - 부정맥: 박동에 맞춰 가장자리가 붉게 번쩍
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class DrugOverlay {
    private DrugOverlay() {}

    @SubscribeEvent
    public static void fov(ComputeFovModifierEvent e) {
        MobEffectInstance t = e.getPlayer().getEffect(ModEffects.TUNNEL);
        if (t == null) return;
        float k = 1.0F - 0.12F * (t.getAmplifier() + 1) * fade(t);
        e.setNewFovModifier(e.getNewFovModifier() * k);
    }

    @SubscribeEvent
    public static void shake(ViewportEvent.ComputeCameraAngles e) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null || Minecraft.getInstance().options.getCameraType() != CameraType.FIRST_PERSON) return;
        MobEffectInstance t = p.getEffect(ModEffects.TREMOR);
        if (t == null) return;
        float time = p.tickCount + (float) e.getPartialTick();
        float a = 0.18F * (t.getAmplifier() + 1) * fade(t);
        e.setYaw(e.getYaw() + (Mth.sin(time * 1.9F) + Mth.sin(time * 3.7F) * 0.5F) * a);
        e.setPitch(e.getPitch() + (Mth.sin(time * 2.3F + 1.0F) + Mth.sin(time * 4.1F) * 0.5F) * a);
    }

    /** 효과가 끝나기 직전 2초 동안 서서히 사라짐 */
    private static float fade(MobEffectInstance i) {
        return i.isInfiniteDuration() ? 1 : Mth.clamp(i.getDuration() / 40.0F, 0, 1);
    }

    public static void register(RegisterGuiLayersEvent e) {
        e.registerBelow(VanillaGuiLayers.CROSSHAIR, EncroachMod.id("drug_vignette"), DrugOverlay::render);
    }

    private static void render(GuiGraphics g, DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.options.hideGui) return;
        MobEffectInstance tun = p.getEffect(ModEffects.TUNNEL), arr = p.getEffect(ModEffects.ARRHYTHMIA), fp = p.getEffect(ModEffects.FOOD_POISONING);
        MobEffectInstance bile = p.getEffect(ModEffects.BILE_SPLASH), blood = p.getEffect(ModEffects.BLOOD_SPLASH);
        boolean fever = fp != null && fp.getAmplifier() >= 2;                  // 식중독 3단계(고열) 이상
        if (tun == null && arr == null && !fever && bile == null && blood == null) return;
        if (blood != null) {                                                   // 피 병: 화면이 붉게 번졌다가 마지막 1초에 빠짐 (12/12)
            float k = Mth.clamp((blood.getDuration() - dt.getGameTimeDeltaPartialTick(false)) / 20.0F, 0, 1);
            vignette(g, g.guiWidth(), g.guiHeight(), 1.15F * k, 0x7A0A0A);
        }
        if (bile != null) {                                                    // 음식 오염: 가장자리가 0.5초 누렇게 번졌다 빠짐
            float k = Mth.clamp((bile.getDuration() - dt.getGameTimeDeltaPartialTick(false)) / 10.0F, 0, 1);
            vignette(g, g.guiWidth(), g.guiHeight(), 0.9F * k, 0x9FAE4A);
        }
        int w = g.guiWidth(), h = g.guiHeight();
        float time = p.tickCount + dt.getGameTimeDeltaPartialTick(false);
        if (fever) {                                                           // 고열: 화면 가장자리가 붉게 일렁임 (느린 숨 + 잔떨림)
            float wave = 0.5F + 0.5F * Mth.sin(time * 0.07F) + 0.15F * Mth.sin(time * 0.31F + 1.3F);
            vignette(g, w, h, 0.35F + 0.35F * wave + 0.1F * (fp.getAmplifier() - 2), 0x9A1408);
        }
        if (tun != null) {
            float s = (0.55F + 0.12F * tun.getAmplifier() + Mth.sin(time * 0.08F) * 0.05F) * fade(tun);
            vignette(g, w, h, s, 0x000000);
        }
        if (arr != null) {
            float beat = (time % 60) / 60.0F;                                  // 3초 박동: 쿵-쿵
            float pulse = Math.max(0, 1 - Math.abs(beat - 0.02F) * 12) + Math.max(0, 1 - Math.abs(beat - 0.14F) * 14) * 0.7F;
            if (pulse > 0.01F) vignette(g, w, h, 0.35F * pulse * fade(arr), 0x8A0010);
        }
    }

    /** 가장자리에서 안쪽으로 옅어지는 띠를 여러 겹 그려 비네트 */
    public static void vignette(GuiGraphics g, int w, int h, float strength, int rgb) {
        int bands = 24, depthX = (int) (w * 0.32F), depthY = (int) (h * 0.32F);
        for (int i = 0; i < bands; i++) {
            float f = 1 - i / (float) bands;
            int a = (int) (255 * Mth.clamp(strength * f * f * 0.22F, 0, 1));
            if (a <= 0) continue;
            int c = a << 24 | rgb;
            int x0 = depthX * i / bands, y0 = depthY * i / bands;
            int x1 = depthX * (i + 1) / bands, y1 = depthY * (i + 1) / bands;
            g.fill(x0, y0, w - x0, y1, c);                 // 위
            g.fill(x0, h - y1, w - x0, h - y0, c);         // 아래
            g.fill(x0, y1, x1, h - y1, c);                 // 왼쪽
            g.fill(w - x1, y1, w - x0, h - y1, c);         // 오른쪽
        }
    }
}
