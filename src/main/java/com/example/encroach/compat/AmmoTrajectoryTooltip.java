package com.example.encroach.compat;

import com.mojang.datafixers.util.Either;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IGun;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;

/**
 * 탄 설명창 탄도 그래프 (12/7 · 11차) — ZeroContact 가 없을 때 잠식이 그림 (있으면 ZeroContact 그래프가 나옴).
 * 0~200 m · 0~−10 m, TaCZ 탄도 그대로 계산: 손에 든 총이 이 탄을 쓰면 그 총의 속도 · 저항 · 중력, 아니면 구경 기준값.
 * 그 탄 등급(실제 탄)의 속도 · 저항 배율을 곱함. 잠식 HUD 결: 얇은 흰 선 · 옅은 격자 · 작은 글씨.
 */
public final class AmmoTrajectoryTooltip {
    private AmmoTrajectoryTooltip() {}

    public record Data(ItemStack stack) implements TooltipComponent {}

    public static void factories(RegisterClientTooltipComponentFactoriesEvent e) { e.register(Data.class, Client::new); }

    public static void gather(RenderTooltipEvent.GatherComponents e) {
        if (AmmoGrade.ZC) return;
        ItemStack s = e.getItemStack();
        IAmmo a = IAmmo.getIAmmoOrNull(s);
        if (a == null || !"tacz".equals(a.getAmmoId(s).getNamespace()) || AmmoBallistics.base(a.getAmmoId(s).getPath()) == null) return;
        e.getTooltipElements().add(Either.right(new Data(s)));
    }

    static final int W = 150, H = 74, GX = 26, GY = 12, GW = 118, GH = 46;
    static final double MAX_X = 200, MIN_Y = -10;

    static final class Client implements ClientTooltipComponent {
        final double[][] pts; final boolean gunBased; final String title;
        Client(Data d) {
            ItemStack s = d.stack();
            IAmmo a = IAmmo.getIAmmoOrNull(s);
            String cal = a.getAmmoId(s).getPath();
            float[] base = AmmoBallistics.base(cal);
            float speed = base[0], fr = base[1], gr = base[2], life = base[3];
            boolean gb = false;
            var p = Minecraft.getInstance().player;
            if (p != null) {
                ItemStack gun = p.getMainHandItem(); IGun ig = IGun.getIGunOrNull(gun);
                if (ig != null && a.isAmmoOfGun(gun, s)) {
                    var bd = TimelessAPI.getCommonGunIndex(ig.getGunId(gun)).map(i -> i.getGunData().getBulletData()).orElse(null);
                    if (bd != null) { speed = bd.getSpeed(); fr = bd.getFriction(); gr = bd.getGravity(); life = bd.getLifeSecond(); gb = true; }
                }
            }
            float[] m = AmmoBallistics.mul(cal, AmmoGrade.grade(s));
            this.pts = simulate(speed * m[0], fr * m[1], gr, Math.max(20, (int) (life * 20) + 40));
            this.gunBased = gb;
            this.title = Component.translatable(gb ? "tooltip.encroach.ammo.trajectory.gun" : "tooltip.encroach.ammo.trajectory").getString();
        }

        static double[][] simulate(double speed, double f, double g, int ticks) {
            java.util.List<double[]> l = new java.util.ArrayList<>(); l.add(new double[]{0, 0});
            double vx = speed / 20.0, vy = 0, x = 0, y = 0;
            for (int i = 0; i < Math.min(1200, ticks) && vx > 1e-4; i++) {
                double nx = x + vx, ny = y + vy;
                if (nx >= MAX_X || ny <= MIN_Y) {
                    double t = 1;
                    if (nx >= MAX_X) t = Math.min(t, (MAX_X - x) / (nx - x));
                    if (ny <= MIN_Y && ny < y) t = Math.min(t, (MIN_Y - y) / (ny - y));
                    l.add(new double[]{x + (nx - x) * t, y + (ny - y) * t}); break;
                }
                x = nx; y = ny; l.add(new double[]{x, y});
                vx *= 1 - f; vy = vy * (1 - f) - g;
            }
            return l.toArray(new double[0][]);
        }

        @Override public int getHeight() { return H; }
        @Override public int getWidth(Font font) { return W; }

        static void small(GuiGraphics g, Font f, String s, float x, float y, int c) {
            var ps = g.pose(); ps.pushPose(); ps.translate(x, y, 0); ps.scale(0.5F, 0.5F, 1); g.drawString(f, s, 0, 0, c, false); ps.popPose();
        }

        @Override public void renderImage(Font font, int x, int y, GuiGraphics g) {
            y += 2;
            small(g, font, title, x, y, 0xFFBFC4C8);
            int ox = x + GX, oy = y + GY;
            for (int k = 0; k <= 4; k++) {                                                                  // 격자: 50 m · 2.5 m 간격
                int gx = ox + GW * k / 4, gy = oy + GH * k / 4;
                g.fill(gx, oy, gx + 1, oy + GH, 0x22FFFFFF); g.fill(ox, gy, ox + GW, gy + 1, 0x22FFFFFF);
            }
            g.fill(ox, oy, ox + 1, oy + GH + 1, 0x99E8ECEF); g.fill(ox, oy, ox + GW, oy + 1, 0x99E8ECEF);     // 0 m 선 (조준선)
            small(g, font, "0m", x + 2, oy - 1, 0xFF8A9096);
            small(g, font, "-10m", x + 2, oy + GH - 2, 0xFF8A9096);
            String[] xs = {"0", "50", "100", "150", "200m"};
            for (int k = 0; k <= 4; k++) small(g, font, xs[k], ox + GW * k / 4 - (k == 4 ? 8 : 2), oy + GH + 3, 0xFF8A9096);
            int px = -1, py = -1;
            for (double[] p : pts) {
                int sx = ox + (int) Math.round(p[0] / MAX_X * GW), sy = oy + (int) Math.round(-p[1] / -MIN_Y * GH);
                if (px >= 0) line(g, px, py, sx, sy, 0xFFF2F4F6);
                px = sx; py = sy;
            }
            double[] last = pts[pts.length - 1];                                                           // 끝점: 200 m 에서 낙차 또는 −10 m 에 닿는 거리
            String end = last[0] >= MAX_X - 0.01 ? String.format("%.1fm", last[1]) : String.format("%.0fm", last[0]);
            small(g, font, end, Math.min(px + 2, ox + GW - 14), Math.max(oy + 2, py - 6), 0xFFFFD27A);
        }

        static void line(GuiGraphics g, int x0, int y0, int x1, int y1, int c) {
            int dx = Math.abs(x1 - x0), dy = Math.abs(y1 - y0), n = Math.max(dx, dy);
            for (int i = 0; i <= n; i++) {
                int x = x0 + (n == 0 ? 0 : (x1 - x0) * i / n), y = y0 + (n == 0 ? 0 : (y1 - y0) * i / n);
                g.fill(x, y, x + 1, y + 1, c);
            }
        }
    }
}
