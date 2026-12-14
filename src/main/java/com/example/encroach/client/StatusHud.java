package com.example.encroach.client;

import com.example.encroach.BodyConfig;
import com.example.encroach.EncroachMod;
import com.example.encroach.body.BodyPart;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.Locale;

/**
 * 왼쪽 아래 상태 HUD (타르코프 참고, 요구 #219 — 우선 추가만).
 *  왼쪽: 자세 높이 눈금(점) + 지금 자세 표시, 반투명 자세 인형(서기 · 웅크리기 · 엎드리기, 총 든 옆모습).
 *  오른쪽: 체력(부위 합계 / 최대) · 에너지(허기 × 5) · 수분 · 정신력(0~100) — 큰 숫자 + 작은 최대값 + 1분당 변화량(줄면 빨강 ▼ · 늘면 초록 ▲).
 *  아래: 소리(스피커 + 점선 = 지금 내는 소음: 달리기 > 걷기 > 웅크려 걷기 > 가만히) · 지구력(청록 줄, 지치면 붉게 깜빡) — 요구 #220.
 * 설정(클라): encroach-body-client.toml statusHud · statusX · statusY
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class StatusHud {
    private StatusHud() {}
    /** 아래 소음 점선 · 지구력 줄 길이 */
    static final int BAR_LEN = 60;
    static final int LINE = 0xA8E8ECEF, FILL = 0x24FFFFFF, DIM = 0xFF8A9096;
    static final float[] last = {-1, -1, -1, -1}, rate = new float[4];
    static long sampleAt = -1;
    static float noise;

    @SubscribeEvent
    public static void layers(RegisterGuiLayersEvent e) {
        e.registerAbove(VanillaGuiLayers.HOTBAR, EncroachMod.id("status_hud"), StatusHud::render);
    }

    static void render(GuiGraphics g, net.minecraft.client.DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.options.hideGui || mc.gameMode == null || !mc.gameMode.canHurtPlayer() || !BodyConfig.STATUS_HUD.get()) return;
        Font f = mc.font;
        int x = BodyConfig.STATUS_X.get(), yb = g.guiHeight() - BodyConfig.STATUS_Y.get();
        float k = (float) (double) BodyConfig.STATUS_SCALE.get();                                   // 왼쪽 아래 모서리 기준으로 줄임
        g.pose().pushPose();
        g.pose().translate(x, yb, 0); g.pose().scale(k, k, 1); g.pose().translate(-x, -yb, 0);
        draw(g, mc, p, f, x, yb);
        g.pose().popPose();
    }

    static void draw(GuiGraphics g, Minecraft mc, LocalPlayer p, Font f, int x, int yb) {
        // ---- 값
        float hp, hpMax;
        if (BodyClient.has) { hp = 0; hpMax = 0; for (int i = 0; i < BodyPart.N; i++) { hp += Math.max(0, BodyClient.HP[i]); hpMax += BodyClient.MAX[i]; } }
        else { hp = p.getHealth(); hpMax = p.getMaxHealth(); }
        float energy = p.getFoodData().getFoodLevel() * 5F, san = Mth.clamp(SanityClient.value(), 0, 100);
        boolean hyOn = com.example.encroach.survival.Survival.clientHas && SurvivalClient.hydrationOn;
        float hyd = hyOn ? com.example.encroach.survival.Survival.clientHydration / com.example.encroach.survival.Survival.clientHydrationMax * 100F : 100;
        float[] val = {hp, hyd, energy, san};
        long gt = mc.level == null ? 0 : mc.level.getGameTime();
        if (sampleAt < 0 || gt < sampleAt) { sampleAt = gt; System.arraycopy(val, 0, last, 0, 4); }
        else if (gt - sampleAt >= 20) {                                                          // 1초마다: 1분당 변화량 (부드럽게)
            float sec = (gt - sampleAt) / 20F;
            for (int i = 0; i < 4; i++) { float r = (val[i] - last[i]) / sec * 60F; rate[i] = rate[i] * 0.75F + r * 0.25F; last[i] = val[i]; }
            sampleAt = gt;
        }
        // ---- 자세
        int pose = p.isVisuallyCrawling() || p.isSwimming() ? 2 : p.isCrouching() ? 1 : 0;
        boolean moving = p.getDeltaMovement().horizontalDistanceSqr() > 0.0004;
        boolean fast = com.example.encroach.survival.Survival.clientBoosting && p.isSprinting();
        float nz = fast ? 1F : p.isSprinting() ? 0.8F : !moving ? 0.06F : pose > 0 ? 0.22F : 0.55F;
        if (!p.onGround() && !p.isInWater()) nz = Math.max(nz, 0.45F);
        noise += (nz - noise) * 0.08F;
        // 높이 눈금 (점 줄) + 자세 표시
        int top = yb - 78, bot = yb - 18;
        for (int y = top; y <= bot; y += 3) g.fill(x + 1, y, x + 2, y + 1, (y - top) % 15 == 0 ? 0xC0FFFFFF : 0x60FFFFFF);
        int my = pose == 0 ? top : pose == 1 ? (top + bot) / 2 : bot - 3;
        g.fill(x + 3, my, x + 4, my + 3, 0xE0FFFFFF); g.fill(x + 4, my + 1, x + 5, my + 2, 0xE0FFFFFF);
        figure(g, x + 7, yb - 80, pose);
        // ---- 수치 4줄: 체력 · 에너지(허기) · 수분 · 정신력
        int sx = x + 72;                                                                         // 총구 끝 오른쪽
        int hc = hp >= hpMax * 0.5F ? 0xFFB4E04A : hp >= hpMax * 0.25F ? 0xFFF0C040 : 0xFFFF5A48;
        row(g, f, sx, yb - 62, 0, hc, Math.round(hp), Math.round(hpMax));
        row(g, f, sx, yb - 50, 2, energy <= 20 ? 0xFFFF9A48 : 0xFFE8D060, Math.round(energy), 100);
        if (hyOn) row(g, f, sx, yb - 38, 1, hyd <= 20 ? 0xFFFF7A5A : 0xFF6AB8FF, Math.round(hyd), 100);
        row(g, f, sx, yb - 26, 3, san <= 30 ? 0xFFFF7AA0 : 0xFFC8C8F0, Math.round(san), 100);
        // ---- 소리 (스피커 + 점선, 빠른 달리기면 물결 · 파동) · 지구력 (청록 줄, 빠른 달리기면 밝게 흐름 + >>)
        int ly = yb - 10;
        g.fill(x, ly + 1, x + 2, ly + 4, 0xE0FFFFFF); g.fill(x + 2, ly, x + 3, ly + 5, 0xE0FFFFFF); g.fill(x + 3, ly - 1, x + 4, ly + 6, 0xE0FFFFFF);
        if (noise > 0.3F) g.fill(x + 6, ly + 1, x + 7, ly + 4, 0xA0FFFFFF);
        if (noise > 0.7F) g.fill(x + 8, ly, x + 9, ly + 5, 0x80FFFFFF);
        if (fast) g.fill(x + 10, ly - 1, x + 11, ly + 6, (System.currentTimeMillis() / 150) % 2 == 0 ? 0xC0FFFFFF : 0x50FFFFFF);   // 빠른 달리기: 소리 물결 한 겹 더
        int lx0 = x + 12, lx1 = x + 12 + BAR_LEN, nfill = lx0 + Math.round((lx1 - lx0) * noise);
        int wave = fast ? lx0 + (int) ((System.currentTimeMillis() / 25) % (BAR_LEN + 12)) : -99;              // 빠른 달리기: 점선 위를 지나가는 파동
        for (int k = lx0; k < lx1; k += 3) {
            boolean lit = k < nfill;
            int c = !lit ? 0x50FFFFFF : Math.abs(k - wave) <= 3 ? 0xFFFFFFFF : 0xF0FFFFFF;
            g.fill(k, Math.abs(k - wave) <= 3 ? ly + 1 : ly + 2, k + 2, ly + 3, c);
        }
        // 지구력 (청록 줄, 지치면 붉게 깜빡임) — 지구력이 꺼져 있으면 숨
        boolean stOn = com.example.encroach.survival.Survival.clientHas && SurvivalClient.staminaOn;
        float st = stOn ? Mth.clamp(com.example.encroach.survival.Survival.clientStamina / com.example.encroach.survival.Survival.clientStaminaMax, 0, 1)
                : Mth.clamp(p.getAirSupply() / (float) Math.max(1, p.getMaxAirSupply()), 0, 1);
        boolean ex = stOn && com.example.encroach.survival.Survival.clientExhausted;
        int sc = ex ? ((System.currentTimeMillis() / 250) % 2 == 0 ? 0xE0FF4A3A : 0xA0A02A20) : fast ? 0xF07CF8FF : st < 0.25F ? 0xE0E0A040 : 0xE02FC8C0;
        int sw = Math.round(BAR_LEN * st);
        if (stOn && ParkourClient.denyFlash() && (System.currentTimeMillis() / 110) % 2 == 0)        // 파쿠르가 지구력 · 부상으로 막힘 (요구 #237): 줄 테두리가 붉게 깜빡
            g.fill(x + 11, yb - 5, x + 13 + BAR_LEN, yb - 1, 0xC0FF3A2A);
        g.fill(x + 12, yb - 4, x + 12 + BAR_LEN, yb - 2, 0x40FFFFFF);
        g.fill(x + 12, yb - 4, x + 12 + sw, yb - 2, sc);
        if (fast && sw > 4) {                                                                      // 빠른 달리기: 밝은 띠가 흐름 + 끝에 >> 표시
            int hx = x + 12 + (int) ((System.currentTimeMillis() / 18) % Math.max(1, sw));
            g.fill(Math.max(x + 12, hx - 3), yb - 4, Math.min(x + 12 + sw, hx + 3), yb - 2, 0xFFFFFFFF);
            int cx = x + 12 + BAR_LEN + 3;
            for (int k = 0; k < 2; k++) { g.fill(cx + k * 4, yb - 5, cx + k * 4 + 1, yb - 4, 0xE07CF8FF); g.fill(cx + k * 4 + 1, yb - 4, cx + k * 4 + 2, yb - 2, 0xE07CF8FF); g.fill(cx + k * 4, yb - 2, cx + k * 4 + 1, yb - 1, 0xE07CF8FF); }
        }
    }

    /** 한 줄: 아이콘 · 큰 숫자 · 작은 /최대 · 1분당 변화량 (kind 0 체력 · 1 수분 · 2 에너지 · 3 정신력) */
    static void row(GuiGraphics g, Font f, int x, int y, int kind, int col, int v, int max) {
        icon(g, x, y, kind, col);
        String s = String.valueOf(v);
        g.drawString(f, s, x + 10, y, col, true);
        int w = f.width(s);
        small(g, f, "/" + max, x + 11 + w, y + 2, DIM);
        float r = rate[kind];
        if (Math.abs(r) >= 0.05F) {
            String t = (r < 0 ? "▼" : "▲") + String.format(Locale.ROOT, "%.2f", r);
            small(g, f, t, x + 46, y - 1, r < 0 ? 0xFFFF4A3A : 0xFF6AE05A);
        }
    }
    static void small(GuiGraphics g, Font f, String s, float x, float y, int c) {
        var ps = g.pose(); ps.pushPose(); ps.translate(x, y, 0); ps.scale(0.75F, 0.75F, 1);
        g.drawString(f, s, 0, 0, c, true);
        ps.popPose();
    }
    /** 7 × 7 아이콘: 0 = 의료 십자 · 1 = 물방울 · 2 = 번개(에너지) · 3 = 뇌 */
    static void icon(GuiGraphics g, int x, int y, int k, int c) {
        if (k == 0) { g.fill(x + 2, y, x + 5, y + 7, c); g.fill(x, y + 2, x + 7, y + 5, c); }
        else if (k == 1) {
            g.fill(x + 3, y, x + 4, y + 1, c); g.fill(x + 2, y + 1, x + 5, y + 3, c); g.fill(x + 1, y + 3, x + 6, y + 6, c); g.fill(x + 2, y + 6, x + 5, y + 7, c);
            g.fill(x + 2, y + 3, x + 3, y + 5, 0xC0FFFFFF);
        } else if (k == 2) {
            g.fill(x + 3, y, x + 6, y + 1, c); g.fill(x + 2, y + 1, x + 5, y + 2, c); g.fill(x + 1, y + 2, x + 4, y + 3, c); g.fill(x + 1, y + 3, x + 6, y + 4, c);
            g.fill(x + 3, y + 4, x + 5, y + 5, c); g.fill(x + 2, y + 5, x + 4, y + 6, c); g.fill(x + 1, y + 6, x + 3, y + 7, c);
        }
        else {
            g.fill(x + 1, y, x + 6, y + 1, c); g.fill(x, y + 1, x + 7, y + 5, c); g.fill(x + 1, y + 5, x + 4, y + 6, c); g.fill(x + 4, y + 5, x + 5, y + 7, c);
            g.fill(x + 3, y + 1, x + 4, y + 5, 0xFF000000 | (c & 0xFEFEFE) >> 1);
        }
    }

    /** 자세 인형 (옆모습, 총을 어깨에 견착하고 조준) — 부위 {축 x, 축 y, 각도(도), x0, y0, x1, y1, 층(0 뒤 · 1 몸 · 2 앞)}
     *  tools/hud/gun_pose.py 로 만듦: 두 마디 다리 · 두 마디 팔(팔꿈치 아래로 굽어 손잡이 · 총열 덮개를 잡음) · 볼을 개머리판에 댄 머리 · 소총(개머리판 · 몸통 · 조준경 · 손잡이 · 탄창 · 덮개 · 총열) */
    static final float[][][] POSE = {
            {
                    {17.00F, 37.00F, 16.0F, -3, 0, 3, 12, 0},
                    {13.97F, 47.57F, 8.0F, -3, 0, 3, 12, 0},
                    {18.99F, 21.10F, -38.5F, -2, 0, 2, 10, 0},
                    {24.59F, 28.14F, -130.3F, -2, 0, 2, 11, 0},
                    {17.00F, 37.00F, 6.0F, -4, -21, 4, 0, 1},
                    {17.00F, 37.00F, -16.0F, -3, 0, 3, 12, 1},
                    {20.03F, 47.57F, -6.0F, -3, 0, 3, 12, 1},
                    {19.20F, 16.12F, 8.0F, -2, -14, 12, 0, 1},
                    {19.99F, 21.10F, -94.5F, -2, 0, 2, 11, 2},
                    {29.96F, 20.33F, -97.5F, -2, 0, 2, 17, 2},
                    {19.99F, 15.10F, -2.0F, -4, -1, 6, 4, 2},
                    {19.99F, 15.10F, -2.0F, -4, 4, 1, 6, 2},
                    {19.99F, 15.10F, -2.0F, 6, -2, 20, 3, 2},
                    {19.99F, 15.10F, -2.0F, 9, -5, 16, -2, 2},
                    {19.99F, 15.10F, -2.0F, 10, 3, 13, 8, 2},
                    {19.99F, 15.10F, -2.0F, 15, 3, 19, 10, 2},
                    {19.99F, 15.10F, -2.0F, 20, -1, 32, 3, 2},
                    {19.99F, 15.10F, -2.0F, 32, 0, 40, 2, 2}},
            {
                    {17.00F, 47.50F, 28.0F, -3, 0, 3, 12, 0},
                    {11.84F, 57.21F, 95.0F, -3, 0, 3, 12, 0},
                    {20.95F, 31.92F, -38.5F, -2, 0, 2, 10, 0},
                    {26.56F, 38.96F, -130.3F, -2, 0, 2, 11, 0},
                    {17.00F, 47.50F, 12.0F, -4, -21, 4, 0, 1},
                    {17.00F, 47.50F, -78.0F, -3, 0, 3, 12, 1},
                    {27.76F, 49.79F, -2.0F, -3, 0, 3, 12, 1},
                    {21.37F, 26.96F, 8.0F, -2, -14, 12, 0, 1},
                    {21.95F, 31.92F, -94.5F, -2, 0, 2, 11, 2},
                    {31.92F, 31.14F, -97.5F, -2, 0, 2, 17, 2},
                    {21.95F, 25.92F, -2.0F, -4, -1, 6, 4, 2},
                    {21.95F, 25.92F, -2.0F, -4, 4, 1, 6, 2},
                    {21.95F, 25.92F, -2.0F, 6, -2, 20, 3, 2},
                    {21.95F, 25.92F, -2.0F, 9, -5, 16, -2, 2},
                    {21.95F, 25.92F, -2.0F, 10, 3, 13, 8, 2},
                    {21.95F, 25.92F, -2.0F, 15, 3, 19, 10, 2},
                    {21.95F, 25.92F, -2.0F, 20, -1, 32, 3, 2},
                    {21.95F, 25.92F, -2.0F, 32, 0, 40, 2, 2}},
            {
                    {14.00F, 54.00F, 88.0F, -3, 0, 3, 12, 0},
                    {3.01F, 54.38F, 90.0F, -3, 0, 3, 12, 0},
                    {32.71F, 53.70F, -25.6F, -2, 0, 2, 10, 0},
                    {36.60F, 61.82F, -110.7F, -2, 0, 2, 11, 0},
                    {14.00F, 54.00F, 80.0F, -4, -21, 4, 0, 1},
                    {14.00F, 54.00F, 92.0F, -3, 0, 3, 12, 1},
                    {3.01F, 53.62F, 91.0F, -3, 0, 3, 12, 1},
                    {34.68F, 50.35F, 30.0F, -3, -13, 11, 0, 1},
                    {33.71F, 53.70F, -85.7F, -2, 0, 2, 11, 2},
                    {43.68F, 54.45F, -88.8F, -2, 0, 2, 17, 2},
                    {33.71F, 51.70F, -2.0F, -4, -1, 6, 4, 2},
                    {33.71F, 51.70F, -2.0F, -4, 4, 1, 6, 2},
                    {33.71F, 51.70F, -2.0F, 6, -2, 20, 3, 2},
                    {33.71F, 51.70F, -2.0F, 9, -5, 16, -2, 2},
                    {33.71F, 51.70F, -2.0F, 10, 3, 13, 8, 2},
                    {33.71F, 51.70F, -2.0F, 15, 3, 19, 10, 2},
                    {33.71F, 51.70F, -2.0F, 20, -1, 32, 3, 2},
                    {33.71F, 51.70F, -2.0F, 32, 0, 40, 2, 2}}
    };
    /** 자세별 {배율, 옮김 x, 옮김 y} — 엎드리기는 줄여서 숫자와 안 겹치게 */
    static final float[][] POSE_T = {{1.00F, 0.0F, 0.0F}, {1.00F, 0.0F, 0.0F}, {0.74F, 7.0F, 13.0F}};
    static void figure(GuiGraphics g, int x, int y, int pose) {
        var ps = g.pose();
        float[] t = POSE_T[pose];
        ps.pushPose();
        ps.translate(x + t[1], y + t[2], 0);
        ps.scale(t[0], t[0], 1);
        for (int pass = 0; pass < 2; pass++)
            for (float[] r : POSE[pose]) {
                ps.pushPose();
                ps.translate(r[0], r[1], 0);
                ps.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(r[2]));
                int x0 = (int) r[3], y0 = (int) r[4], x1 = (int) r[5], y1 = (int) r[6];
                if (pass == 0) g.fill(x0, y0, x1, y1, FILL);
                else {
                    g.fill(x0, y0, x1, y0 + 1, LINE); g.fill(x0, y1 - 1, x1, y1, LINE);
                    g.fill(x0, y0 + 1, x0 + 1, y1 - 1, LINE); g.fill(x1 - 1, y0 + 1, x1, y1 - 1, LINE);
                }
                ps.popPose();
            }
        ps.popPose();
    }
}
