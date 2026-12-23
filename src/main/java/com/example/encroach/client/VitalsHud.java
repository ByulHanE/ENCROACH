package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.SanityConfig;
import com.example.encroach.effect.ModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * 생존 HUD (요구 #196 → #198 심플: 텍스처 없이 반투명 검은 판 + 평평한 막대 + 작은 픽셀 아이콘 — 의료 십자 · 통조림 · 뛰는 심장): 바닐라 하트 · 허기 아이콘 대신 막대 — 같은 자리 · 같은 크기(81×9)라 방어력 · 산소 · 탈것 체력은 그대로 위에 쌓임.
 *  체력(왼쪽): 어두운 판 + 2칸마다 눈금, 진홍 → 상태 따라 색(독 · 시듦 · 얼어붙음), 흡수는 금색 윗줄, 맞으면 잃은 만큼 흰 잔상이 줄어듦, 30% 아래면 맥동, 회복 중엔 빛이 훑고 지나감, 숫자.
 *  허기(오른쪽, 오른쪽부터 참): 호박색 + 포만감 아랫줄(노랑), 허기 효과면 탁한 녹색, 6 아래면 흔들림, 숫자.
 *  정신력(허기 위, SanityClient 가 부름): 심박 모니터 — 심장 아이콘이 박동마다 뜀, 심전도가 심박수(정신력 연동)대로 흐르고, 정신력 단계 따라 색 · 잡음, 아랫줄 = 정신력.
 * 설정(클라): encroach-sanity-client.toml [sanity] vitalsHud = false 면 바닐라 하트 · 허기로 돌아감.
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class VitalsHud {
    private VitalsHud() {}
    static final int W = 81, H = 9;
    static final int BG = 0xD0061214, EDGE = 0xFF1E5A66, EDGE_HI = 0xFF8AF0FF, TICK = 0x55000000, TXT = 0xFFE8F8F0;
    static float lagHp = -1, lastHp = -1; static long hitAt;

    static boolean on() { return SanityConfig.VITALS_HUD.get(); }

    @SubscribeEvent
    public static void layers(RegisterGuiLayersEvent e) {
        e.registerAbove(VanillaGuiLayers.PLAYER_HEALTH, EncroachMod.id("vitals_health"), VitalsHud::health);
        e.registerAbove(VanillaGuiLayers.FOOD_LEVEL, EncroachMod.id("vitals_food"), VitalsHud::food);
    }
    /** 바닐라 하트 · 허기 끄기 */
    @SubscribeEvent
    public static void hideVanilla(RenderGuiLayerEvent.Pre e) {
        if (!on()) return;
        if (e.getName().equals(VanillaGuiLayers.PLAYER_HEALTH) || e.getName().equals(VanillaGuiLayers.FOOD_LEVEL)) e.setCanceled(true);
    }
    static boolean survival(Minecraft mc) { return mc.player != null && !mc.options.hideGui && mc.gameMode != null && mc.gameMode.canHurtPlayer(); }

    // ---------------------------------------------------------------- 공통 판
    static void panel(GuiGraphics g, int x, int y, int edge) {
        g.fill(x, y, x + W, y + H, BG);
        g.fill(x, y, x + W, y + 1, edge); g.fill(x, y + H - 1, x + W, y + H, edge);
        g.fill(x, y, x + 1, y + H, edge); g.fill(x + W - 1, y, x + W, y + H, edge);
    }
    static int shade(int c, float k) {
        int r = (int) Mth.clamp((c >> 16 & 255) * k, 0, 255), gg = (int) Mth.clamp((c >> 8 & 255) * k, 0, 255), b = (int) Mth.clamp((c & 255) * k, 0, 255);
        return (c & 0xFF000000) | r << 16 | gg << 8 | b;
    }
    /** 작은 숫자 (0.6배) */
    static void num(GuiGraphics g, Font f, String s, float x, float y, int col, boolean right) {
        g.pose().pushPose();
        g.pose().translate(right ? x - f.width(s) * 0.6F : x, y, 0);
        g.pose().scale(0.6F, 0.6F, 1);
        g.drawString(f, s, 0, 0, col, true);
        g.pose().popPose();
    }

    // ---------------------------------------------------------------- 요구 #198 심플 HUD: 텍스처 없이 평평한 막대 + 작은 픽셀 아이콘 (반투명 검은 판 · 1칸 테두리)
    static final int NUM = 0xFFE6E0D4, FRAME = 0xFF2B2B2B, BACK = 0xA0000000, GHOST = 0x99F2E6DA;
    /** 막대 판: (x0..x1) × (y0..y1) 테두리 + 반투명 바탕 */
    static void well(GuiGraphics g, int x0, int y0, int x1, int y1) {
        g.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, FRAME);
        g.fill(x0, y0, x1, y1, BACK);
    }
    /** 평평한 채움 + 윗줄 밝게 + 아랫줄 어둡게 (입체감 1칸) */
    static void bar(GuiGraphics g, float x0, int y0, float x1, int y1, int c) {
        if (x1 - x0 <= 0) return;
        int a = Math.round(x0), b = Math.round(x1);
        g.fill(a, y0, b, y1, c);
        g.fill(a, y0, b, y0 + 1, shade(c, 1.35F));
        g.fill(a, y1 - 1, b, y1, shade(c, 0.6F));
    }
    /** 칸 눈금 (가는 세로선) */
    static void ticks(GuiGraphics g, int x0, int y0, int x1, int y1, int n) {
        for (int i = 1; i < n; i++) { int sx = x0 + Math.round((x1 - x0) * i / (float) n); g.fill(sx, y0, sx + 1, y1, 0x50000000); }
    }
    /** 아이콘: 의료 십자 (체력) */
    static void iconCross(GuiGraphics g, int x, int y, int c) {
        g.fill(x + 2, y, x + 5, y + 7, c); g.fill(x, y + 2, x + 7, y + 5, c);
        g.fill(x + 3, y + 1, x + 4, y + 6, shade(c, 1.4F)); g.fill(x + 1, y + 3, x + 6, y + 4, shade(c, 1.4F));
    }
    /** 아이콘: 번개 (에너지) */
    static void iconBolt(GuiGraphics g, int x, int y, int c) {
        g.fill(x + 3, y, x + 6, y + 1, c); g.fill(x + 2, y + 1, x + 5, y + 2, c); g.fill(x + 1, y + 2, x + 4, y + 3, c); g.fill(x + 1, y + 3, x + 6, y + 4, c);
        g.fill(x + 3, y + 4, x + 5, y + 5, c); g.fill(x + 2, y + 5, x + 4, y + 6, c); g.fill(x + 1, y + 6, x + 3, y + 7, c);
    }
    /** 아이콘: 통조림 (허기) */
    static void iconCan(GuiGraphics g, int x, int y, int c) {
        g.fill(x + 1, y, x + 6, y + 1, shade(c, 1.3F)); g.fill(x, y + 1, x + 7, y + 7, c);
        g.fill(x, y + 3, x + 7, y + 4, shade(c, 0.55F)); g.fill(x + 1, y + 6, x + 6, y + 7, shade(c, 0.7F));
    }

    // ---------------------------------------------------------------- 체력 (왼쪽): 십자 + 진홍 막대
    static void health(GuiGraphics g, net.minecraft.client.DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        if (!on() || !survival(mc)) return;
        LocalPlayer p = mc.player;
        int x = g.guiWidth() / 2 - 91, y = g.guiHeight() - mc.gui.leftHeight;
        mc.gui.leftHeight += 10;
        float hp = Math.max(0, p.getHealth()), max = Math.max(1, p.getMaxHealth()), abs = p.getAbsorptionAmount();
        long now = mc.level.getGameTime();
        float t = now + dt.getGameTimeDeltaPartialTick(false);
        if (lastHp < 0) { lastHp = hp; lagHp = hp; }
        if (hp < lastHp - 0.01F) hitAt = now;
        lastHp = hp;
        lagHp = now - hitAt > 10 ? Math.max(hp, lagHp - 0.25F) : Math.max(lagHp, hp);
        if (hp > lagHp) lagHp = hp;
        boolean low = hp < max * 0.3F;
        int c = 0xFFB3262B;
        if (p.hasEffect(MobEffects.WITHER)) c = 0xFF4A4646;
        else if (p.hasEffect(MobEffects.POISON)) c = 0xFF6E9A2E;
        else if (p.isFullyFrozen()) c = 0xFF7FB4D8;
        if (low) c = shade(c, 0.8F + 0.35F * (0.5F + 0.5F * Mth.sin(t * 0.5F)));
        iconCross(g, x, y + 1, low && (now / 6) % 2 == 0 ? 0xFFFF5040 : 0xFFD8D2C8);
        int x0 = x + 10, x1 = x + W, y0 = y + 2, y1 = y + 7;
        well(g, x0, y0, x1, y1);
        float ww = x1 - x0, fw = ww * Mth.clamp(hp / max, 0, 1), lw = ww * Mth.clamp(lagHp / max, 0, 1);
        if (lw > fw) g.fill(Math.round(x0 + fw), y0, Math.round(x0 + lw), y1, GHOST);       // 맞은 만큼 흰 잔상
        bar(g, x0, y0, x0 + fw, y1, c);
        if (p.hasEffect(MobEffects.REGENERATION) && fw > 4) {
            int sx = x0 + (int) ((t * 2) % (fw + 8)) - 4;
            g.fill(Math.max(x0, sx), y0, Math.min(x0 + (int) fw, sx + 2), y1, 0x55FFFFFF);
        }
        ticks(g, x0, y0, x1, y1, Math.max(1, Math.round(max / 2)));
        if (abs > 0) g.fill(x0, y0 - 1, x0 + (int) (ww * Mth.clamp(abs / max, 0, 1)), y0, 0xFFF0C040);   // 흡수 = 금색 윗선
        if (now - hitAt < 6 && (now / 2) % 2 == 0) { g.fill(x0 - 1, y0 - 1, x1 + 1, y0, 0xFFE03030); g.fill(x0 - 1, y1, x1 + 1, y1 + 1, 0xFFE03030); }
        String s = (hp == Math.floor(hp) ? String.valueOf((int) hp) : String.format("%.1f", hp)) + (abs > 0 ? "+" + (int) Math.ceil(abs) : "");
        num(g, mc.font, s, x1 - 1, y0 + 0.4F, low ? 0xFFFF8070 : NUM, true);
    }

    // ---------------------------------------------------------------- 허기 (오른쪽, 오른쪽부터 참): 통조림 + 황토 막대 + 포만감 아랫선
    static void food(GuiGraphics g, net.minecraft.client.DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        if (!on() || !survival(mc)) return;
        LocalPlayer p = mc.player;
        if (p.getVehicle() instanceof LivingEntity) return;
        int x = g.guiWidth() / 2 + 91 - W, y = g.guiHeight() - mc.gui.rightHeight;
        mc.gui.rightHeight += 10;
        var fd = p.getFoodData();
        int food = fd.getFoodLevel();
        float sat = fd.getSaturationLevel();
        long now = mc.level.getGameTime();
        boolean hungry = p.hasEffect(MobEffects.HUNGER), low = food <= 6;
        int c = hungry ? 0xFF6B7A2E : 0xFFC8902A;
        if (low && (now / 8) % 2 == 0) c = shade(c, 0.75F);
        iconBolt(g, x + W - 7, y + 1, low && (now / 6) % 2 == 0 ? 0xFFFFB050 : 0xFFD8D2C8);       // 에너지 (요구 #220: 허기 → 에너지 표기)
        int x0 = x, x1 = x + W - 10, y0 = y + 2, y1 = y + 7;
        well(g, x0, y0, x1, y1);
        float ww = x1 - x0, fw = ww * Mth.clamp(food / 20F, 0, 1);
        bar(g, x1 - fw, y0, x1, y1, c);
        int sw = (int) (ww * Mth.clamp(sat / 20F, 0, 1));
        if (sw > 0) g.fill(x1 - sw, y1, x1, y1 + 1, 0xFFF4E6A0);                            // 포만감 = 아랫선
        ticks(g, x0, y0, x1, y1, 10);
        num(g, mc.font, String.valueOf(food * 5), x0 + 1, y0 + 0.4F, low ? 0xFFFFB050 : NUM, false);   // 에너지 0~100
    }

    // ---------------------------------------------------------------- 정신력 = 심박 모니터 (SanityClient.bar 가 부름): 검은 창 + 심전도 한 줄 + 뛰는 심장
    static void heart(GuiGraphics g, int right, int y, float sanity, int tier, boolean blink) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        int x = right - W;
        int bpm = Vitals.bpm(p);
        boolean irregular = p.hasEffect(ModEffects.ARRHYTHMIA);
        int[] tc = {0xFF6BE39A, 0xFFC8D860, 0xFFF0A840, 0xFFF05A44, 0xFFC8283C};
        int col = tc[Mth.clamp(tier, 0, 4)];
        long nano = System.nanoTime();
        int x0 = x, x1 = x + W - 10, y0 = y + 1, y1 = y + 8;
        well(g, x0, y0, x1, y1);
        int mw = x1 - x0, base = y0 + 4, prev = base;
        double secPerPx = 0.035;
        for (int i = 0; i < mw; i++) {
            double back = (mw - 1 - i) * secPerPx * bpm / 60.0;
            double v = Vitals.wave(back);
            if (tier >= 3) v += Math.sin(i * 1.7 + nano / 6e7) * 0.07 * (tier - 2);
            int yy = Mth.clamp(base - (int) Math.round(v * 3.6), y0, y1 - 2);
            int cc = i >= mw - 2 ? 0xFFFFFFFF : (irregular ? 0xFFF0A840 : col);
            int a = i * 255 / mw;                                                           // 오래된 쪽은 흐리게
            g.fill(x0 + i, Math.min(prev, yy), x0 + i + 1, Math.max(prev, yy) + 1, (cc & 0x00FFFFFF) | Math.max(60, a) << 24);
            prev = yy;
        }
        int sw = (int) (mw * Mth.clamp(sanity / 100F, 0, 1));                                 // 아랫선 = 정신력
        g.fill(x1 - sw, y1 - 1, x1, y1, shade(col, 0.8F));
        if (tier >= 3 && ((nano / 50_000_000L) * 2654435761L & 0xFF) < 18 * (tier - 2))       // 공황부터 화면 끊김
            g.fill(x0, y0, x1, y1, 0xB0000000);
        if (blink) { g.fill(x0 - 1, y0 - 1, x1 + 1, y0, 0xFFFFFFFF); g.fill(x0 - 1, y1, x1 + 1, y1 + 1, 0xFFFFFFFF); }
        double ph = Vitals.phase();
        boolean beat = ph < 0.12;
        int hx = x + W - 7, hy = y + 1, hc = tier >= 3 ? col : 0xFFC81E28;
        if (beat) { g.fill(hx, hy, hx + 3, hy + 3, hc); g.fill(hx + 4, hy, hx + 7, hy + 3, hc); g.fill(hx, hy + 2, hx + 7, hy + 4, hc); g.fill(hx + 1, hy + 4, hx + 6, hy + 5, hc); g.fill(hx + 2, hy + 5, hx + 5, hy + 6, hc); g.fill(hx + 3, hy + 6, hx + 4, hy + 7, hc); }
        else { g.fill(hx + 1, hy + 1, hx + 3, hy + 3, hc); g.fill(hx + 4, hy + 1, hx + 6, hy + 3, hc); g.fill(hx + 1, hy + 3, hx + 6, hy + 4, hc); g.fill(hx + 2, hy + 4, hx + 5, hy + 5, hc); g.fill(hx + 3, hy + 5, hx + 4, hy + 6, hc); }
        num(g, mc.font, String.valueOf(bpm), x0 + 1, y0 + 0.6F, irregular ? 0xFFF0A840 : col, false);
    }
}
