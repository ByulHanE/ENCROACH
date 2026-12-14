package com.example.encroach.client;

import com.example.encroach.BodyConfig;
import com.example.encroach.EncroachMod;
import com.example.encroach.body.BodyPart;
import com.example.encroach.effect.ModEffects;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.lwjgl.glfw.GLFW;

/**
 * 요구 #206 부위 피격 — 화면 쪽: 받은 상태 · 미니 인체 HUD(왼쪽 위) · 출혈 · 통증 · 뇌진탕 가장자리 효과 · 팔 부상/통증 손 떨림 · [H] 상세 창.
 * 인체 그림은 뒤에서 본 모양(왼쪽 = 왼팔 · 왼다리). 색: 초록 → 노랑 → 주황 → 빨강, 마비 = 검정만, 출혈 = 빨간 점(심하면 깜빡임), 골절 = 흰 사선.
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class BodyClient {
    private BodyClient() {}
    public static final KeyMapping KEY = new KeyMapping("key.encroach.body", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, "key.categories.encroach");

    public static final float[] HP = new float[BodyPart.N], MAX = new float[BodyPart.N], LOSS = new float[BodyPart.N];
    static final long[] HIT = new long[BodyPart.N];
    /** 맞은 부위 번쩍임 (0 ~ 1, 0.35초) */
    static float flash(int i, long now) { long d = now - HIT[i]; return HIT[i] == 0 || d > 350 ? 0 : 1 - d / 350F; }
    public static int lightBleed, heavyBleed, fracture, selected = -1;
    /** 내 물린 상처 (12/11): 묶음 값(body.Bite) · 부위마다 다음 단계까지 남은 틱 */
    public static int bites; public static final int[] BITE_NEXT = new int[BodyPart.N];
    public static boolean has;
    static int contusion; static long contusionAt;
    static float hitFlash; static float lastSum = -1;

    public static void receive(CompoundTag t) {
        float sum = 0;
        long now = System.currentTimeMillis();
        for (int i = 0; i < BodyPart.N; i++) {
            float nh = t.getFloat("hp" + i);
            if (has && nh < HP[i] - 0.5F) HIT[i] = now;                                       // 이 부위가 맞음 → 번쩍
            HP[i] = nh; MAX[i] = t.getFloat("max" + i); LOSS[i] = t.getFloat("loss" + i); sum += Math.max(0, HP[i]);
        }
        lightBleed = t.getInt("lb"); heavyBleed = t.getInt("hb"); fracture = t.getInt("fr");
        selected = t.contains("sel") ? t.getInt("sel") : -1;
        bites = t.getInt("bitePack");
        int[] bn = t.getIntArray("biteNext"); for (int i = 0; i < BodyPart.N; i++) BITE_NEXT[i] = i < bn.length ? bn[i] : 0;
        int c = t.getInt("contusionLeft");
        if (c > 0) { contusion = c; contusionAt = System.currentTimeMillis(); }
        if (lastSum >= 0 && sum < lastSum - 0.5F) hitFlash = 1;
        lastSum = sum;
        has = true;
    }
    public static boolean blacked(int i) { return HP[i] <= 0; }
    public static float ratio(int i) { return MAX[i] <= 0 ? 0 : Mth.clamp(HP[i] / MAX[i], 0, 1); }
    public static boolean bit(int m, int i) { return (m & (1 << i)) != 0; }
    static boolean pain() {
        if (fracture != 0) return true;
        double th = BodyConfig.PAIN_BELOW.get();
        for (int i = 0; i < BodyPart.N; i++) if (MAX[i] > 0 && ratio(i) < th) return true;
        return false;
    }
    static float contusionLeft() { return contusion <= 0 ? 0 : Math.max(0, contusion - (System.currentTimeMillis() - contusionAt) / 50F); }

    @SubscribeEvent public static void keys(RegisterKeyMappingsEvent e) { e.register(KEY); }
    /** 부위 체력이 하트를 대신하므로 체력 표시(바닐라 하트 · 생존 HUD 체력 막대)는 항상 숨김 · 바닐라 방어구 · 숨 방울도 숨김 · 상태 HUD 가 켜져 있으면 에너지 막대 · 정신력 창도 숨김 */
    @SubscribeEvent
    public static void hideHealth(RenderGuiLayerEvent.Pre e) {
        if (e.getName().equals(VanillaGuiLayers.PLAYER_HEALTH) || e.getName().equals(HEALTH_BAR)) e.setCanceled(true);
        else if (e.getName().equals(VanillaGuiLayers.ARMOR_LEVEL) || e.getName().equals(VanillaGuiLayers.AIR_LEVEL)) e.setCanceled(true);   // 바닐라 방어구 · 물속 숨 방울도 숨김
        // 왼쪽 아래 상태 HUD 가 켜져 있으면 핫바 오른쪽 위 에너지(허기) 막대 · 정신력 심박 창도 숨김 (같은 값이 상태 HUD 에 있음)
        else if (BodyConfig.STATUS_HUD.get() && (e.getName().equals(VanillaGuiLayers.FOOD_LEVEL) || e.getName().equals(FOOD_BAR) || e.getName().equals(SANITY_BAR)))
            e.setCanceled(true);
    }
    static final net.minecraft.resources.ResourceLocation HEALTH_BAR = EncroachMod.id("vitals_health"), FOOD_BAR = EncroachMod.id("vitals_food"), SANITY_BAR = EncroachMod.id("sanity_bar");
    @SubscribeEvent
    public static void layers(RegisterGuiLayersEvent e) {
        e.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, EncroachMod.id("body_overlay"), BodyClient::overlay);
        e.registerAbove(VanillaGuiLayers.HOTBAR, EncroachMod.id("body_hud"), BodyClient::hud);
    }

    // ================================================================== 인체 그림 = BodyArt (마크 캐릭터 실루엣 32 × 64 칸)
    public static int color(int i) {
        if (blacked(i)) return 0xFF000000;
        float r = ratio(i);
        if (r >= 0.75F) return 0xFF49D08E;      // 스캐너 초록
        if (r >= 0.5F) return 0xFFC8D84A;
        if (r >= 0.25F) return 0xFFF0A030;
        return 0xFFFF3A2A;
    }
    static boolean survival(Minecraft mc) { return mc.player != null && !mc.options.hideGui && mc.gameMode != null && mc.gameMode.canHurtPlayer(); }

    static void hud(GuiGraphics g, net.minecraft.client.DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        if (!has || !BodyConfig.HUD.get() || !survival(mc)) return;
        float s = (float) (double) BodyConfig.HUD_SCALE.get();
        int sw = Math.round(BodyArt.W * s), sh = Math.round(BodyArt.H * s);
        int W = sw, H = sh;
        int sx = BodyConfig.HUD_X.get(), sy = BodyConfig.HUD_Y.get(), x = sx >= 0 ? sx : g.guiWidth() + sx - W, y = sy >= 0 ? sy : g.guiHeight() + sy - H;   // 기본 왼쪽 위
        float a = (float) (double) BodyConfig.HUD_ALPHA.get();
        BodyArt.drawGhost(g, x, y, s, a);                                                  // 배경 없이 반투명 유령 인체, 부위별 체력 색 (타르코프식)
        hitFlash = Math.max(0, hitFlash - 0.04F);
    }

    // ================================================================== 가장자리 효과
    static void overlay(GuiGraphics g, net.minecraft.client.DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        if (!has || !BodyConfig.OVERLAY.get() || !survival(mc)) return;
        int W = g.guiWidth(), H = g.guiHeight();
        double t = System.currentTimeMillis() / 1000.0;
        boolean painless = mc.player.hasEffect(ModEffects.PAINLESS);
        float red = heavyBleed != 0 ? 0.35F + 0.25F * (float) Math.max(0, Math.sin(t * 5)) : lightBleed != 0 ? 0.12F : 0;
        float dark = pain() && !painless ? 0.25F : 0;
        float con = Math.min(1, contusionLeft() / 40F);
        if (red > 0) edges(g, W, H, 0xA00000, red);
        if (dark > 0) edges(g, W, H, 0x000000, dark);
        if (con > 0) { g.fill(0, 0, W, H, ((int) (con * 70) << 24) | 0xE8E8E8); edges(g, W, H, 0x101010, con * 0.6F); }
        if (painPulse > 0) edges(g, W, H, 0x6A0000, (float) Math.min(0.8, 0.45 * painPulse * BodyConfig.PAIN_STEP.get()));   // 골절 다리 달리기 걸음 통증
    }
    /** 화면 가장자리에서 안쪽으로 옅어지는 띠 */
    static void edges(GuiGraphics g, int W, int H, int rgb, float a) {
        int n = 12, band = Math.max(4, Math.min(W, H) / 7);
        for (int k = 0; k < n; k++) {
            int al = (int) (255 * a * (1 - k / (float) n) * (1 - k / (float) n));
            if (al <= 0) continue;
            int c = (al << 24) | rgb, o = band * k / n, o2 = band * (k + 1) / n;
            g.fill(0, o, W, o2, c); g.fill(0, H - o2, W, H - o, c);
            g.fill(o, o2, o2, H - o2, c); g.fill(W - o2, o2, W - o, H - o2, c);
        }
    }

    // ================================================================== 골절된 다리로 달리기: 걸음마다 통증 (요구 #234)
    static float painPulse;
    static int lastStep, stepSide = 1;
    static void painStep(Minecraft mc) {
        var p = mc.player;
        painPulse = Math.max(0, painPulse - 0.12F);
        if (BodyConfig.PAIN_STEP.get() <= 0 || !p.isSprinting() || !p.onGround() || p.hasEffect(ModEffects.PAINLESS)) return;
        boolean hurt = false;
        for (int i : new int[]{BodyPart.LEFT_LEG.ordinal(), BodyPart.RIGHT_LEG.ordinal()}) if (!blacked(i) && bit(fracture, i)) hurt = true;
        if (!hurt) return;
        int step = (int) (p.walkDist * 1.5F);
        if (step != lastStep) { lastStep = step; painPulse = 1; stepSide = -stepSide; }
    }
    @SubscribeEvent
    public static void painCamera(net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles e) {
        if (painPulse <= 0) return;
        float k = (float) (double) BodyConfig.PAIN_STEP.get() * painPulse;
        e.setPitch(e.getPitch() + 1.6F * k);
        e.setRoll(e.getRoll() + 0.8F * k * stepSide);
    }

    // ================================================================== 손 떨림 · 창 열기
    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        while (KEY.consumeClick()) if (mc.screen == null) mc.setScreen(new com.example.encroach.client.gui.BodyScreen());
        if (!has || mc.screen != null || !survival(mc) || mc.isPaused()) return;
        painStep(mc);
        double sway = BodyConfig.SWAY.get();
        if (sway <= 0) return;
        boolean painless = mc.player.hasEffect(ModEffects.PAINLESS);
        float a = 0;
        for (int i : new int[]{BodyPart.LEFT_ARM.ordinal(), BodyPart.RIGHT_ARM.ordinal()}) if (blacked(i)) a += 0.35F; else if (bit(fracture, i)) a += 0.22F;
        if (pain() && !painless) a += 0.1F;
        a += contusionLeft() > 0 ? 0.5F : 0;
        if (mc.player.hasEffect(ModEffects.STEADY)) a *= 0.4F;
        if (a <= 0) return;
        a *= (float) sway * (mc.player.isUsingItem() || mc.options.keyUse.isDown() ? 1.4F : 1);
        double t = mc.player.tickCount * 0.35;
        mc.player.setYRot(mc.player.getYRot() + (float) (Math.sin(t) * Math.cos(t * 0.7)) * a * 0.6F);
        mc.player.setXRot(Mth.clamp(mc.player.getXRot() + (float) (Math.cos(t * 1.3) * Math.sin(t * 0.45)) * a * 0.45F, -90, 90));
    }
}
