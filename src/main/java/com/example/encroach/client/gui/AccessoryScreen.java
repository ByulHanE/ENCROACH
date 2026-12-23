package com.example.encroach.client.gui;

import com.example.encroach.gear.Accessories;
import com.example.encroach.gear.GearPayloads;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * [장신구] 창 (2026-12-20 택기어 담당, 시안 2판 승인) — 장비 화면 [조합대] 오른쪽 [장신구] 버튼으로 엶.
 *  - 제목 "장신구" · 오른쪽 위 [장비 화면] (누르면 장비 화면으로 돌아감)
 *  - 칸 종류별 한 줄: 왼쪽 이름 · 오른쪽 칸 (종류 · 개수 = 설치된 모드가 정한 Curios 칸)
 *  - 칸 누르기 = 그 장신구를 가방 · 주머니로 뺌 (자리가 없으면 빼지 않고 알림). 넣기는 창 밖에서 우클릭.
 *  - 주머니 · 단축키 줄 없음 (사용자 "필요 없음"). 줄이 화면보다 길면 마우스 휠로 내림.
 *  - 줄이 5개 이상이면 2열 (2026-12-20 사용자 "오른쪽 공란으로 몇개 옮겨서 창의 크기를 줄여"): 앞 절반 왼쪽 열 · 나머지 오른쪽 열, 열 너비는 그 열의 가장 긴 줄에 맞춤
 * 색 · 글자 크기는 장비 화면과 같음.
 */
public class AccessoryScreen extends Screen {
    private static final int PANEL = 0xE61A1A1A, PANEL_EDGE = 0xFF303030, CELL_BG = 0xF0262626, CELL_FULL = 0xF0363937, ITEM_EDGE = 0xFF3A3A3A,
            HOVER_EDGE = 0xFF6A6A6A, HOVER = 0x14FFFFFF, BTN = 0xF0262626, BTN_HV = 0xF0363A37, TITLE = 0xFFE8E8E8, LABEL = 0xFFAAAAAA, DIM = 0xFF959595, SCROLL = 0xFF999999;
    private static final int MIN_W = 120, HEAD = 22, ROW = 19, CELL = 18, GAP = 1, LABEL_W = 41, PAD = 5, COL_GAP = 6;

    private List<Accessories.Row> rows = List.of();
    private int left, top, w, h, scroll, perCol = 1;
    private int[] colX = new int[0];                                                  // 열마다 이름 자리 (창 왼쪽 기준)

    public AccessoryScreen() { super(Component.translatable("gui.encroach.gear.accessory")); }

    @Override public boolean isPauseScreen() { return false; }

    private void layout() {
        rows = minecraft == null || minecraft.player == null ? List.of() : Accessories.rows(minecraft.player);
        int cols = rows.size() >= 5 ? 2 : 1;
        perCol = Math.max(1, (rows.size() + cols - 1) / cols);
        colX = new int[cols];
        int x = PAD;
        for (int c = 0; c < cols; c++) {
            int most = 1;
            for (int r = c * perCol; r < Math.min(rows.size(), (c + 1) * perCol); r++) most = Math.max(most, rows.get(r).stacks().getSlots());
            colX[c] = x;
            x += LABEL_W + most * (CELL + GAP) - GAP + COL_GAP;
        }
        w = Math.max(MIN_W, x - COL_GAP + PAD);
        h = Math.min(contentH(), height - 16);
        left = (width - w) / 2;
        top = (height - h) / 2;
        scroll = Math.max(0, Math.min(scroll, maxScroll()));
    }
    private int contentH() { return HEAD + perCol * ROW + PAD; }
    private int maxScroll() { return Math.max(0, contentH() - h); }

    @Override protected void init() { layout(); }

    private int[] backBtn() { return new int[]{left + w - 48, top + 5, left + w - 5, top + 14}; }
    private static boolean in(double mx, double my, int[] r) { return mx >= r[0] && my >= r[1] && mx < r[2] && my < r[3]; }

    /** 줄 r 의 이름 자리 · 칸 자리 · 높이 (화면 좌표) */
    private int labelX(int r) { return left + colX[Math.min(colX.length - 1, r / perCol)]; }
    private int cellX(int r, int i) { return labelX(r) + LABEL_W + i * (CELL + GAP); }
    private int rowY(int r) { return top + HEAD + (r % perCol) * ROW - scroll; }

    /** 마우스 아래 칸: {줄, 칸} */
    private int[] cellAt(double mx, double my) {
        if (my < top + HEAD || my >= top + h) return null;
        for (int r = 0; r < rows.size(); r++) {
            int y = rowY(r);
            if (my < y || my >= y + CELL) continue;
            for (int i = 0; i < rows.get(r).stacks().getSlots(); i++)
                if (mx >= cellX(r, i) && mx < cellX(r, i) + CELL) return new int[]{r, i};
        }
        return null;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        layout();                                                                    // 칸 내용 · 종류가 바뀌면 바로 따라감
        g.fill(left, top, left + w, top + h, PANEL);
        frame(g, left, top, w, h, PANEL_EDGE);
        txt(g, title.getString(), left + PAD, top + 7, TITLE, 0.75F);
        int[] b = backBtn();
        boolean hb = in(mx, my, b);
        g.fill(b[0], b[1], b[2], b[3], hb ? BTN_HV : BTN);
        frame(g, b[0], b[1], b[2] - b[0], b[3] - b[1], hb ? HOVER_EDGE : ITEM_EDGE);
        txt(g, Component.translatable("gui.encroach.gear.acc_back").getString(), b[0] + 3, b[1] + 2.5F, hb ? TITLE : LABEL, 0.6F);

        if (rows.isEmpty()) {
            txt(g, Component.translatable("gui.encroach.gear.acc_none").getString(), left + PAD, top + HEAD + 4, DIM, 0.65F);
            return;
        }
        int[] hov = cellAt(mx, my);
        ItemStack tip = ItemStack.EMPTY;
        g.enableScissor(left + 1, top + HEAD - 2, left + w - 1, top + h - 1);
        for (int r = 0; r < rows.size(); r++) {
            Accessories.Row row = rows.get(r);
            int y = rowY(r);
            if (y + CELL < top + HEAD - 2 || y > top + h) continue;
            fitTxt(g, Component.translatable("curios.identifier." + row.id()).getString(), labelX(r), y + 6, LABEL_W - 3, LABEL, 0.65F);
            for (int i = 0; i < row.stacks().getSlots(); i++) {
                ItemStack s = row.stacks().getStackInSlot(i);
                int x = cellX(r, i);
                boolean on = hov != null && hov[0] == r && hov[1] == i;
                g.fill(x, y, x + CELL, y + CELL, s.isEmpty() ? CELL_BG : CELL_FULL);
                frame(g, x, y, CELL, CELL, on ? HOVER_EDGE : ITEM_EDGE);
                if (!s.isEmpty()) {
                    g.renderItem(s, x + 1, y + 1);
                    g.renderItemDecorations(font, s, x + 1, y + 1);
                }
                if (on) { g.fill(x + 1, y + 1, x + CELL - 1, y + CELL - 1, HOVER); tip = s; }
            }
        }
        g.disableScissor();
        if (maxScroll() > 0) {                                                      // 스크롤 막대
            int bx = left + w - 3, y0 = top + HEAD, bh = h - HEAD - 3;
            g.fill(bx, y0, bx + 2, y0 + bh, PANEL_EDGE);
            int th = Math.max(10, bh * h / contentH()), ty = y0 + (bh - th) * scroll / maxScroll();
            g.fill(bx, ty, bx + 2, ty + th, SCROLL);
        }
        if (!tip.isEmpty()) g.renderTooltip(font, tip, mx, my);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0 && in(mx, my, backBtn())) {                                  // [장비 화면]
            PacketDistributor.sendToServer(new GearPayloads.Open());
            return true;
        }
        int[] c = cellAt(mx, my);
        if (button == 0 && c != null && !rows.get(c[0]).stacks().getStackInSlot(c[1]).isEmpty()) {
            PacketDistributor.sendToServer(new Accessories.Take(rows.get(c[0]).id(), c[1]));
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        if (maxScroll() > 0) { scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) Math.signum(dy) * ROW)); return true; }
        return super.mouseScrolled(mx, my, dx, dy);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (minecraft != null && minecraft.options.keyInventory.matches(key, scan)) { onClose(); return true; }   // E 로 닫기 (장비 화면처럼)
        return super.keyPressed(key, scan, mods);
    }

    // ---------------------------------------------------------------- 그리기 도구
    private static void frame(GuiGraphics g, int x, int y, int w, int h, int c) {
        g.fill(x, y, x + w, y + 1, c); g.fill(x, y + h - 1, x + w, y + h, c);
        g.fill(x, y, x + 1, y + h, c); g.fill(x + w - 1, y, x + w, y + h, c);
    }
    private void txt(GuiGraphics g, String s, float x, float y, int col, float sc) {
        var pose = g.pose();
        pose.pushPose();
        pose.translate(x, y, 0);
        pose.scale(sc, sc, 1);
        g.drawString(font, s, 0, 0, col, false);
        pose.popPose();
    }
    /** 칸 너비에 맞춤: 넘치면 0.75배까지 줄이고, 그래도 넘치면 … (장비 화면과 같은 방식) */
    private void fitTxt(GuiGraphics g, String s, float x, float y, int maxW, int col, float base) {
        float sc = base;
        if (font.width(s) * sc > maxW) sc = Math.max(base * 0.75F, maxW / (float) font.width(s));
        String out = s;
        if (font.width(out) * sc > maxW) {
            while (!out.isEmpty() && (font.width(out) + font.width("…")) * sc > maxW) out = out.substring(0, out.length() - 1);
            out = out + "…";
        }
        txt(g, out, x, y, col, sc);
    }
}
