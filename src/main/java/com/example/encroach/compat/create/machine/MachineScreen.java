package com.example.encroach.compat.create.machine;

import com.example.encroach.compat.create.machine.Machines.Kind;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import java.util.ArrayList;
import java.util.List;

/**
 * 기계 창 그림 (12/8) — 그림 파일 없이 사각형으로 그림 (Create 금속 판 느낌). 위 띠 색 = 분류 (생존 초록 · 방어 빨강 · 가공 주황 · 연구 청록).
 * 왼쪽 유체 눈금 · 가운데 진행 화살표 · 오른쪽 위 RPM/상태 · 칸 없는 기계는 정보판.
 */
public class MachineScreen extends AbstractContainerScreen<MachineMenu> {
    static final int EDGE = 0xFF141518, PANEL = 0xFF3A3E44, PANEL_HI = 0xFF52575E, PANEL_LO = 0xFF2A2D31, SLOT = 0xFF202226, SLOT_LO = 0xFF101113, SLOT_HI = 0xFF5A5F66;

    public MachineScreen(MachineMenu m, Inventory pi, Component title) {
        super(m, pi, title);
        imageWidth = 176; imageHeight = MachineMenu.invY(m.kind) + 82;
        inventoryLabelY = MachineMenu.invY(m.kind) - 12;
    }
    static int cat(Kind k) {
        return switch (k.cat) { case SURVIVAL -> 0xFF4E8A3A; case DEFENSE -> 0xFFA8382E; case PROCESS -> 0xFFC0862A; case RESEARCH -> 0xFF2E8E8A; case ELECTRIC -> 0xFF2A5AB8; };
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        renderTooltip(g, mx, my);
        Kind k = menu.kind;
        if (k.fluid > 0 && in(mx, my, 13, 17, 18, 54)) {
            int amt = menu.data.get(1);
            String f = menu.data.get(6) == 2 ? "gui.encroach.machine.purified" : menu.data.get(6) == 1 ? "gui.encroach.machine.water" : "gui.encroach.machine.empty";
            g.renderComponentTooltip(font, List.of(Component.translatable(f), Component.literal(amt + " / " + menu.data.get(2) + " mB").withStyle(net.minecraft.ChatFormatting.GRAY)), mx, my);
        }
    }
    boolean in(int mx, int my, int x, int y, int w, int h) { return mx >= leftPos + x && mx < leftPos + x + w && my >= topPos + y && my < topPos + y + h; }

    @Override
    protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos;
        Kind k = menu.kind;
        // 판
        g.fill(x, y, x + imageWidth, y + imageHeight, EDGE);
        g.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, PANEL);
        g.fill(x + 1, y + 1, x + imageWidth - 1, y + 2, PANEL_HI);
        g.fill(x + 1, y + 1, x + 2, y + imageHeight - 1, PANEL_HI);
        g.fill(x + imageWidth - 2, y + 2, x + imageWidth - 1, y + imageHeight - 1, PANEL_LO);
        g.fill(x + 2, y + imageHeight - 2, x + imageWidth - 1, y + imageHeight - 1, PANEL_LO);
        g.fill(x + 2, y + 2, x + imageWidth - 2, y + 15, cat(k));                     // 분류 띠
        g.fill(x + 2, y + 15, x + imageWidth - 2, y + 16, 0xFF1E1F22);
        for (int bx : new int[]{4, imageWidth - 7}) for (int by : new int[]{imageHeight - 7}) { g.fill(x + bx, y + by, x + bx + 3, y + by + 3, 0xFF6A6F76); g.fill(x + bx + 1, y + by + 1, x + bx + 2, y + by + 2, 0xFF2A2D31); }   // 볼트
        g.fill(x + 7, y + inventoryLabelY + 9, x + imageWidth - 7, y + inventoryLabelY + 10, PANEL_LO);
        if (k == Kind.REFRIGERATOR) {                                                 // 냉동실 = 푸른 바탕, 냉장실 = 회색 바탕
            boolean fz = menu.room == 1;
            g.fill(x + 5, y + 17, x + 171, y + 69, fz ? 0xFF1C2A36 : 0xFF2A3032); g.fill(x + 6, y + 18, x + 170, y + 68, fz ? 0xFF24384A : 0xFF343C40);
        }
        // 칸
        for (Slot s : menu.slots) slot(g, x + s.x - 1, y + s.y - 1, s.index < menu.machineSlots && menu.be.isOut(s.index));
        // 유체
        if (k.fluid > 0) {
            int gx = x + 13, gy = y + 17, gh = 54;
            g.fill(gx, gy, gx + 18, gy + gh, SLOT_LO);
            g.fill(gx + 1, gy + 1, gx + 17, gy + gh - 1, 0xFF15171A);
            int cap = Math.max(1, menu.data.get(2)), amt = menu.data.get(1);
            int fh = Math.round((gh - 2) * Math.min(1F, amt / (float) cap));
            int col = menu.data.get(6) == 2 ? 0xFF7ED8F0 : 0xFF3F76E4;
            if (fh > 0) {
                g.fill(gx + 1, gy + gh - 1 - fh, gx + 17, gy + gh - 1, col);
                g.fill(gx + 1, gy + gh - 1 - fh, gx + 17, gy + gh - fh, 0xFFFFFFFF & (col | 0xFF404040));
                g.fill(gx + 3, gy + gh - 1 - fh + 2, gx + 4, gy + gh - 3, 0x60FFFFFF);
            }
            for (int t = 1; t < 5; t++) g.fill(gx + 12, gy + t * gh / 5, gx + 17, gy + t * gh / 5 + 1, 0xA0C8CCD0);   // 눈금
        }
        // 진행 화살표
        if (k.processes()) {
            int ax = x + 78, ay = y + 36;
            arrow(g, ax, ay, 1F, 0xFF1A1B1E);
            arrow(g, ax, ay, menu.data.get(0) / 1000F, 0xFFF0A040);
        }
        if (k == Kind.BIOFUEL_REFINERY) {                                             // 바이오 점수 막대
            int bx = x + 70, by = y + 66, v = menu.data.get(5);
            g.fill(bx, by, bx + 40, by + 5, SLOT_LO);
            int cap = Recipes.FUEL_POINTS * 2;
            g.fill(bx + 1, by + 1, bx + 1 + Math.round(38 * Math.min(1F, v / (float) cap)), by + 4, 0xFF7CB842);
            g.fill(bx + 20, by, bx + 21, by + 5, 0xFFE8E0C0);
        }
        if (k.slots() == 0 || k == Kind.SENTRY_TURRET) info(g, x, y, k);
    }
    static void slot(GuiGraphics g, int x, int y, boolean out) {
        if (out) { g.fill(x - 2, y - 2, x + 20, y + 20, 0xFF6A5A2A); g.fill(x - 1, y - 1, x + 19, y + 19, 0xFF2A2516); }
        g.fill(x, y, x + 18, y + 18, SLOT_LO);
        g.fill(x + 1, y + 1, x + 18, y + 18, SLOT_HI);
        g.fill(x + 1, y + 1, x + 17, y + 17, SLOT);
    }
    static void arrow(GuiGraphics g, int x, int y, float f, int col) {
        int w = Math.round(24 * Math.max(0, Math.min(1, f)));
        for (int i = 0; i < w; i++) {
            int h = i < 16 ? 3 : 7 - (i - 16);
            if (h <= 0) continue;
            g.fill(x + i, y + 8 - h, x + i + 1, y + 8 + h, col);
        }
    }

    /** 칸 없는 기계 (방벽 · 탐조등 · 레이더 · 정화) · 포탑 — 오른쪽 정보판 */
    void info(GuiGraphics g, int x, int y, Kind k) {
        int px = k == Kind.SENTRY_TURRET ? x + 122 : x + (k.fluid > 0 ? 38 : 8), py = y + 20, pw = k == Kind.SENTRY_TURRET ? 48 : x + imageWidth - 8 - px, ph = 52;
        g.fill(px, py, px + pw, py + ph, SLOT_LO);
        g.fill(px + 1, py + 1, px + pw - 1, py + ph - 1, 0xFF0E1A14);
        for (int yy = py + 2; yy < py + ph - 1; yy += 3) g.fill(px + 1, yy, px + pw - 1, yy + 1, 0xFF112018);   // 화면 줄
    }

    static Component bulbLine(int pc) {
        return Component.translatable(pc < 0 ? "goggles.encroach.bulb.none" : pc == 0 ? "goggles.encroach.bulb.burnt" : "goggles.encroach.bulb.life", pc);
    }
    @Override
    protected void renderLabels(GuiGraphics g, int mx, int my) {
        Kind k = menu.kind;
        g.drawString(font, title, 6, 4, 0xFFFFFFFF, true);
        int st = menu.data.get(4), rpm = menu.data.get(3);
        String rs = k.elec ? com.example.encroach.compat.create.electric.Electric.fmt(menu.data.get(7)) + " FE" : k.both() ? rpm + " RPM · " + com.example.encroach.compat.create.electric.Electric.fmt(menu.data.get(7)) + " FE" : rpm + " RPM";
        int c = (st & 1) != 0 ? 0xFF9CF07A : (st & 2) != 0 ? 0xFFFF6A5A : (st & 4) != 0 ? 0xFFFFC85A : 0xFFB8BCC2;
        g.drawString(font, rs, imageWidth - 6 - font.width(rs), 4, c, true);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xFFD8DCE0, false);
        Component state = Component.translatable((st & 16) != 0 ? "gui.encroach.machine.need_elec" : (st & 32) != 0 ? "gui.encroach.machine.need_turn"
                : (st & 8) != 0 ? "gui.encroach.machine.electric" : (st & 2) != 0 ? "gui.encroach.machine.overstressed" : (st & 4) != 0 ? "gui.encroach.machine.slow"
                : (st & 1) != 0 ? "gui.encroach.machine.running" : k.elec ? (menu.data.get(7) <= 0 ? "gui.encroach.machine.no_elec" : "gui.encroach.machine.idle")
                : rpm == 0 ? "gui.encroach.machine.no_power" : "gui.encroach.machine.idle");
        List<Component> lines = new ArrayList<>();
        int v = menu.data.get(5);
        switch (k) {
            case SENTRY_TURRET -> { lines.add(Component.translatable("gui.encroach.machine.ammo")); lines.add(Component.literal(String.valueOf(v))); }
            case INFECTED_RADAR -> { lines.add(Component.translatable("gui.encroach.machine.radar", v / 100)); lines.add(Component.translatable("gui.encroach.machine.range", v % 100)); lines.add(Component.translatable("gui.encroach.machine.signal", Math.min(15, v / 100))); }
            case SEARCHLIGHT -> { lines.add(Component.translatable("gui.encroach.machine.light", v)); lines.add(Component.translatable("gui.encroach.machine.range", (int) MachineBE.LIGHT_RANGE)); lines.add(bulbLine(menu.data.get(8))); }
            case ELECTRIC_PUMP -> lines.add(Component.translatable(k == Kind.ELECTRIC_PUMP ? "gui.encroach.machine.pump_hint" : "gui.encroach.machine.well_hint"));
            case POWER_METER -> { lines.add(Component.translatable("gui.encroach.machine.meter", v)); lines.add(Component.translatable("gui.encroach.machine.signal", Math.min(15, (v + 31) / 32))); }
            default -> {}
        }
        if (k.slots() == 0 || k == Kind.SENTRY_TURRET) {
            int px = k == Kind.SENTRY_TURRET ? 122 : (k.fluid > 0 ? 38 : 8), py = 20;
            int pw = k == Kind.SENTRY_TURRET ? 48 : imageWidth - 8 - px;
            int ly = py + 5;
            for (Component l : lines) {
                int w = font.width(l);
                g.drawString(font, l, px + (pw - w) / 2, ly, 0xFF7CF0A0, false);
                ly += k == Kind.SENTRY_TURRET && ly == py + 5 ? 14 : 11;
            }
            g.drawString(font, state, px + (pw - font.width(state)) / 2, py + 52 - 11, c, false);
        } else {
            int sw = font.width(state);
            g.drawString(font, state, imageWidth - 8 - sw, inventoryLabelY, c, false);
            if (k == Kind.REFRIGERATOR) {
                boolean on = (st & 1) != 0, fz = menu.room == 1;
                String key = fz ? (on ? "gui.encroach.machine.freezer" : "gui.encroach.machine.freezer_off") : (on ? "gui.encroach.machine.chiller" : "gui.encroach.machine.chiller_off");
                g.drawString(font, Component.translatable(key), 9, 21, on ? (fz ? 0xFF9AD8FF : 0xFFD8F0E0) : 0xFF7A8088, false);
            }
            if (k == Kind.BIOFUEL_REFINERY) g.drawString(font, Component.translatable("gui.encroach.machine.biomass", v, Recipes.FUEL_POINTS), 70, 57, 0xFFB8E09A, false);
        }
    }
}
