package com.example.encroach.client.gui;

import com.example.encroach.EncroachMod;
import com.example.encroach.core.SpawnChoice;
import com.example.encroach.network.SpawnMapPayloads;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * 시작 위치 선택 지도 (요구 #186). 종이 지도 그림(2560²) 위에서 끌어 이동 · 휠 확대 · 도시 클릭 → 오른쪽 정보 판 → '이 도시에서 시작'.
 * 멀리 본 상태에선 절반 크기 그림(1280²)을 써서 글씨가 덜 깨짐. ESC 로 닫히지 않음 (반드시 고름).
 */
public final class SpawnMapScreen extends Screen {
    static final ResourceLocation MAP = EncroachMod.id("textures/gui/spawn_map.png"), HALF = EncroachMod.id("textures/gui/spawn_map_half.png");
    static final int S = SpawnChoice.SIZE, PANEL = 190;
    record City(int id, String ko, String en, double pop, float mx, float mz, String reg, int f) {}
    final List<City> cities = new ArrayList<>();
    final boolean random;
    /** 보이는 지도 범위: 가운데 (cu, cv) · 한 변 vs (지도 칸) */
    double cu = S / 2.0, cv = S / 2.0, vs = S;
    int mx0, my0, msz;
    City sel, hover;
    boolean dragging; double dragX, dragY, dragDist;
    Button go, rnd;
    int age;

    public static void open(CompoundTag d) { Minecraft.getInstance().setScreen(new SpawnMapScreen(d)); }

    SpawnMapScreen(CompoundTag d) {
        super(Component.translatable("gui.encroach.spawnmap.title"));
        for (Tag t : d.getList("C", Tag.TAG_COMPOUND)) {
            CompoundTag e = (CompoundTag) t;
            cities.add(new City(e.getInt("id"), e.getString("ko"), e.getString("en"), e.getDouble("pop"),
                    SpawnChoice.mapX(e.getInt("x")), SpawnChoice.mapZ(e.getInt("z")), e.getString("reg"), e.getInt("f")));
        }
        random = d.getBoolean("R");
    }

    @Override protected void init() {
        msz = Math.max(120, Math.min(height - 44, width - PANEL - 24));
        mx0 = Math.max(8, (width - PANEL - 12 - msz) / 2); my0 = 26;
        int px = mx0 + msz + 12, bw = Math.min(PANEL, width - px - 8);
        go = addRenderableWidget(Button.builder(Component.translatable("gui.encroach.spawnmap.go"), b -> confirm(sel == null ? Integer.MIN_VALUE : sel.id()))
                .bounds(px, my0 + msz - 46, bw, 20).build());
        rnd = addRenderableWidget(Button.builder(Component.translatable("gui.encroach.spawnmap.random"), b -> confirm(-1))
                .bounds(px, my0 + msz - 22, bw, 20).build());
        rnd.visible = random;
        go.active = sel != null;
        clamp();
    }
    void confirm(int id) {
        if (id == Integer.MIN_VALUE) return;
        PacketDistributor.sendToServer(new SpawnMapPayloads.Choose(id));
        onClose0();
    }
    void onClose0() { Minecraft.getInstance().setScreen(null); }
    @Override public boolean shouldCloseOnEsc() { return false; }
    @Override public boolean isPauseScreen() { return false; }
    @Override public void tick() { age++; }

    // ------------------------------------------------------------------ 좌표
    double scale() { return msz / vs; }                                   // 화면 칸 / 지도 칸
    double sx(double u) { return mx0 + (u - (cu - vs / 2)) * scale(); }
    double sy(double v) { return my0 + (v - (cv - vs / 2)) * scale(); }
    double mu(double x) { return cu - vs / 2 + (x - mx0) / scale(); }
    double mv(double y) { return cv - vs / 2 + (y - my0) / scale(); }
    void clamp() {
        vs = Mth.clamp(vs, S / 8.0, S);
        cu = Mth.clamp(cu, vs / 2, S - vs / 2); cv = Mth.clamp(cv, vs / 2, S - vs / 2);
    }
    boolean inMap(double x, double y) { return x >= mx0 && x < mx0 + msz && y >= my0 && y < my0 + msz; }
    City pick(double x, double y) {
        City best = null; double bd = 1e9;
        for (City c : cities) {
            double d = Math.hypot(sx(c.mx()) - x, sy(c.mz()) - y);
            double r = Math.max(6, (c.pop() >= 3 ? 12 : c.pop() >= 1 ? 9 : 6) * scale());
            if (d < r && d < bd) { bd = d; best = c; }
        }
        return best;
    }

    // ------------------------------------------------------------------ 입력
    @Override public boolean mouseClicked(double x, double y, int b) {
        if (b == 0 && inMap(x, y)) { dragging = true; dragX = x; dragY = y; dragDist = 0; return true; }
        return super.mouseClicked(x, y, b);
    }
    @Override public boolean mouseDragged(double x, double y, int b, double dx, double dy) {
        if (dragging) { cu -= dx / scale(); cv -= dy / scale(); dragDist += Math.abs(dx) + Math.abs(dy); clamp(); return true; }
        return super.mouseDragged(x, y, b, dx, dy);
    }
    @Override public boolean mouseReleased(double x, double y, int b) {
        if (dragging && b == 0) {
            dragging = false;
            if (dragDist < 4) { City c = pick(x, y); if (c != null) { sel = c; go.active = true; } }
            return true;
        }
        return super.mouseReleased(x, y, b);
    }
    @Override public boolean mouseScrolled(double x, double y, double sxAmt, double syAmt) {
        if (!inMap(x, y)) return false;
        double u = mu(x), v = mv(y);
        vs *= syAmt > 0 ? 0.8 : 1.25; clamp();
        cu = u - (x - mx0) / scale() + vs / 2; cv = v - (y - my0) / scale() + vs / 2;   // 커서 아래 지점 고정
        clamp();
        return true;
    }
    @Override public boolean keyPressed(int key, int sc, int mods) {
        if (key == 257 || key == 335) { if (sel != null) confirm(sel.id()); return true; }   // Enter
        return super.keyPressed(key, sc, mods);
    }

    // ------------------------------------------------------------------ 그리기
    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float pt) {
        renderBackground(g, mouseX, mouseY, pt);
        g.fill(0, 0, width, height, 0xFF17130E);
        g.drawCenteredString(font, title, mx0 + msz / 2, 8, 0xFFF1E6C8);
        // 지도 (멀리 볼 땐 절반 그림)
        boolean half = scale() < 0.55;
        ResourceLocation tex = half ? HALF : MAP;
        int T = half ? S / 2 : S; double k = half ? 0.5 : 1;
        var mc = Minecraft.getInstance();
        mc.getTextureManager().getTexture(tex).setFilter(true, false);
        g.fill(mx0 - 3, my0 - 3, mx0 + msz + 3, my0 + msz + 3, 0xFF5A3B22);
        int u0 = (int) Math.round((cu - vs / 2) * k), v0 = (int) Math.round((cv - vs / 2) * k), us = Math.max(1, (int) Math.round(vs * k));
        g.blit(tex, mx0, my0, msz, msz, u0, v0, us, us, T, T);
        // 도시 고리 (고른 곳 · 마우스 아래)
        g.enableScissor(mx0, my0, mx0 + msz, my0 + msz);
        hover = inMap(mouseX, mouseY) && !dragging ? pick(mouseX, mouseY) : null;
        if (hover != null && hover != sel) ring(g, hover, 0xFFFFF2C0, 1);
        if (sel != null) ring(g, sel, 0xFFFF3B1E, 2);
        g.disableScissor();
        // 오른쪽 판
        int px = mx0 + msz + 12, pw = Math.min(PANEL, width - px - 8), py = my0;
        g.fill(px, py, px + pw, my0 + msz - 52, 0xFFE9DEC4);
        g.renderOutline(px, py, pw, my0 + msz - 52 - py, 0xFF6E2A1C);
        int y = py + 8;
        if (sel == null) {
            for (String line : wrap(Component.translatable("gui.encroach.spawnmap.help").getString(), pw - 12)) { g.drawString(font, line, px + 6, y, 0xFF3E2C20, false); y += 11; }
        } else {
            g.pose().pushPose(); g.pose().translate(px + 6, y, 0); g.pose().scale(1.5f, 1.5f, 1);
            g.drawString(font, sel.ko(), 0, 0, 0xFF96261A, false); g.pose().popPose();
            y += 16; g.drawString(font, sel.en(), px + 6, y, 0xFF6E4632, false); y += 13;
            if (!sel.reg().isEmpty()) { for (String l : wrap(sel.reg(), pw - 12)) { g.drawString(font, l, px + 6, y, 0xFF3E2C20, false); y += 11; } }
            y += 4;
            g.drawString(font, Component.translatable("gui.encroach.spawnmap.pop", popText(sel.pop())), px + 6, y, 0xFF3E2C20, false); y += 12;
            int dl = danger(sel.pop());
            int[] dc = {0xFF2E7D32, 0xFF9A7B00, 0xFFC25A00, 0xFFB01E14};
            g.drawString(font, Component.translatable("gui.encroach.spawnmap.danger").append(" ").append(Component.translatable("gui.encroach.spawnmap.danger." + dl)), px + 6, y, dc[dl], false); y += 12;
            g.drawString(font, Component.translatable("gui.encroach.spawnmap.loot." + dl), px + 6, y, 0xFF3E2C20, false); y += 16;
            String[] fk = {"airport", "park", "port"};
            for (int i = 0; i < 3; i++) if ((sel.f() & (1 << i)) != 0) { g.drawString(font, Component.literal("· ").append(Component.translatable("gui.encroach.spawnmap.f." + fk[i])), px + 6, y, 0xFF3E2C20, false); y += 11; }
        }
        // 아래 도움말
        g.drawCenteredString(font, Component.translatable("gui.encroach.spawnmap.controls"), mx0 + msz / 2, my0 + msz + 5, 0xFFB8A888);
        super.render(g, mouseX, mouseY, pt);
        if (hover != null) g.renderTooltip(font, List.of(Component.literal(hover.ko() + "  " + hover.en()).getVisualOrderText(),
                Component.translatable("gui.encroach.spawnmap.danger").append(" ").append(Component.translatable("gui.encroach.spawnmap.danger." + danger(hover.pop()))).getVisualOrderText()), mouseX, mouseY);
    }
    @Override public void renderBackground(GuiGraphics g, int mx, int my, float pt) {}
    void ring(GuiGraphics g, City c, int col, int w) {
        double x = sx(c.mx()), y = sy(c.mz());
        double r = Math.max(7, (c.pop() >= 3 ? 14 : c.pop() >= 1 ? 11 : 8) * scale()) + (c == sel ? 1.5 * Math.sin(age * 0.3) : 0);
        int n = (int) Math.max(24, r * 3);
        for (int i = 0; i < n; i++) {
            double a = i * Math.PI * 2 / n;
            int qx = (int) Math.round(x + Math.cos(a) * r), qy = (int) Math.round(y + Math.sin(a) * r);
            g.fill(qx - w / 2, qy - w / 2, qx - w / 2 + Math.max(1, w), qy - w / 2 + Math.max(1, w), col);
        }
    }
    static int danger(double pop) { return pop >= 6 ? 3 : pop >= 3 ? 2 : pop >= 1 ? 1 : 0; }
    static String popText(double pop) {
        if (!Minecraft.getInstance().getLanguageManager().getSelected().startsWith("ko")) return pop >= 1 ? String.format("%.1fM", pop) : Math.max(10, (int) Math.round(pop * 1000)) + "K";
        return Math.max(1, (int) Math.round(pop * 100)) + "만";
    }
    List<String> wrap(String s, int w) {
        List<String> out = new ArrayList<>(); StringBuilder cur = new StringBuilder();
        for (char ch : s.toCharArray()) {
            if (ch == '\n') { out.add(cur.toString()); cur.setLength(0); continue; }
            if (font.width(cur.toString() + ch) > w && cur.length() > 0) { out.add(cur.toString()); cur.setLength(0); if (ch == ' ') continue; }
            cur.append(ch);
        }
        if (cur.length() > 0) out.add(cur.toString());
        return out;
    }
}
