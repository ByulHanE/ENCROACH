package com.example.encroach.compat;

import com.example.encroach.EncroachMod;
import com.mojang.blaze3d.systems.RenderSystem;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * 철관 저격총 PR-7 조준경 화면 (12/11): 조준하면(조준 진행 92%↑) 1인칭 총을 숨기고 4배 사제 조준경 그림을 덮음 —
 * 가운데 둥근 구멍 · 손으로 그은 십자선 · 거리 눈금 점 3개 · 놋쇠 테 · 먼지 (textures/gui/pr7/scope.png). 배율은 표시 iron_zoom 4.
 */
public final class Pr7Client {
    private Pr7Client() {}
    private static final ResourceLocation SCOPE = EncroachMod.id("textures/gui/pr7/scope.png");

    static boolean holding(LocalPlayer p) { return p != null && PipeShotgunRule.pr7(p.getMainHandItem()); }
    public static float aimProgress(LocalPlayer p, float pt) {
        return holding(p) ? IClientPlayerGunOperator.fromLocalPlayer(p).getClientAimingProgress(pt) : 0;
    }
    public static boolean scoped(float pt) { return aimProgress(Minecraft.getInstance().player, pt) >= 0.92F; }

    public static void render(GuiGraphics g, DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null || mc.options.hideGui || !mc.options.getCameraType().isFirstPerson()) return;
        float pt = dt.getGameTimeDeltaPartialTick(true);
        float a = Mth.clamp((aimProgress(p, pt) - 0.83F) / 0.09F, 0, 1);
        if (a <= 0) return;
        int W = g.guiWidth(), H = g.guiHeight();
        int S = (int) (Math.min(W, H) * 1.25F), x0 = (W - S) / 2, y0 = (H - S) / 2;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1, 1, 1, a);
        g.blit(SCOPE, x0, y0, S, S, 0, 0, 1024, 1024, 1024, 1024);
        int k = ((int) (a * 255) << 24);                                   // 그림 밖은 검정으로 채움
        if (x0 > 0) { g.fill(0, 0, x0, H, k); g.fill(x0 + S, 0, W, H, k); }
        if (y0 > 0) { g.fill(0, 0, W, y0, k); g.fill(0, y0 + S, W, H, k); }
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.disableBlend();
    }
}
