package com.example.encroach.client.gui;

import com.example.encroach.gear.GearItem;
import com.example.encroach.gear.GearMenu;
import com.example.encroach.gear.GearPayloads;
import com.example.encroach.gear.Gear;
import com.example.encroach.gear.GridContents;
import com.example.encroach.gear.GridOps;
import com.example.encroach.gear.ItemSize;
import com.mojang.math.Axis;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * 장비 화면 (요구 #255 · #256) — 타르코프식, 잠식 측정기 · 부위 상태 창과 같은 모양(올리브 강화 케이스 + 녹색 CRT · 켜진 탭 제목 · 주사선).
 * 왼쪽: 갑옷 · 왼손 · 조끼 · 배낭 칸 + 바닐라 인벤토리 / 오른쪽: 조끼 격자 · 배낭 격자.
 * 격자: 아이템이 크기만큼 칸을 차지(크게 그림), R = 들고 있는 아이템 눕히기, 왼쪽 클릭 = 집기 · 놓기 · 맞바꾸기, 오른쪽 = 절반 집기 · 1개 놓기,
 * Shift+클릭 = 격자 ↔ 인벤토리 빠른 이동. 놓을 자리는 초록(가능) · 빨강(불가)으로 미리 보임.
 */
public class GearScreen extends AbstractContainerScreen<GearMenu> {
    // 잠식 측정기 · 부위 상태 창과 같은 녹색 CRT 팔레트 (GaugeScreen)
    private static final int GREEN = GaugeScreen.GREEN, DIM = GaugeScreen.DIM, DARK = GaugeScreen.DARK, CRT = GaugeScreen.BG, AMBER = GaugeScreen.AMBER, RED = GaugeScreen.RED,
            CELL_BG = 0xFF07180C, ITEM_BG = 0x2E5CFF8A, ITEM_EDGE = 0xFF2F9A52, OK = 0x555CFF8A, BAD = 0x66FF5040, HOVER = 0x285CFF8A;
    private static final int C = GearMenu.CELL;
    private boolean rot;
    /** 바닐라 인벤토리를 한 번 열게 함 (E 가로채기 건너뜀) */
    public static boolean skipOnce;

    public GearScreen(GearMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = GearMenu.W; imageHeight = GearMenu.H;
        titleLabelX = 8; titleLabelY = -10;
        inventoryLabelX = 8; inventoryLabelY = GearMenu.INV_Y - 10;
    }

    @Override
    protected void init() {
        super.init();
        topPos = Math.max(40, (height - (imageHeight + 66)) / 2 + 40);                   // 위 상태줄 · 아래 각인까지 넣어 가운데
    }

    /** [기본 인벤토리] 버튼 자리 (화면 좌표) */
    private int[] vanBtn() { return new int[]{leftPos + 8, topPos + 176, leftPos + 96, topPos + 190}; }
    private void openVanilla() {
        if (minecraft == null || minecraft.player == null) return;
        skipOnce = true;
        minecraft.player.closeContainer();
        minecraft.setScreen(new InventoryScreen(minecraft.player));
    }

    // ---------------------------------------------------------------- 격자 좌표
    private int gridY(int which) { return topPos + (which == 0 ? GearMenu.VEST_Y : GearMenu.PACK_Y); }
    private int gridX() { return leftPos + GearMenu.GRID_X; }
    private GearItem gearItem(int which) { return menu.gear(which).getItem() instanceof GearItem g ? g : null; }
    /** 마우스가 있는 격자 {which, cx, cy}, 없으면 null */
    private int[] cellAt(double mx, double my) {
        for (int w = 0; w < 2; w++) {
            GearItem g = gearItem(w);
            if (g == null) continue;
            int x0 = gridX(), y0 = gridY(w);
            if (mx >= x0 && my >= y0 && mx < x0 + g.gw * C && my < y0 + g.gh * C) return new int[]{w, (int) ((mx - x0) / C), (int) ((my - y0) / C)};
        }
        return null;
    }
    /** 들고 있는 아이템을 놓을 왼쪽 위 (커서 칸이 가운데쯤) */
    private int[] placeAt(int cx, int cy, ItemStack carried) {
        int[] sz = ItemSize.of(carried);
        int w = rot ? sz[1] : sz[0], h = rot ? sz[0] : sz[1];
        return new int[]{cx - (w - 1) / 2, cy - (h - 1) / 2, w, h};
    }

    // ---------------------------------------------------------------- 그리기
    @Override
    protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos, W = imageWidth, H = imageHeight;
        long t = System.currentTimeMillis();
        kit(g, x - 6, y - 32, W + 12, H + 36);
        // ---- 상태줄 (측정기 탭 줄 모양): 배낭 표시 · 제목 · 기록 등 · 전체 칸
        g.fill(x - 6, y - 32, x + W + 6, y - 16, DARK);
        g.fill(x, y - 16, x + W, y - 15, DIM);
        g.fill(x, y - 28, x + 9, y - 19, GREEN);                                          // 배낭 모양 표시
        g.fill(x + 2, y - 30, x + 7, y - 28, GREEN); g.fill(x + 2, y - 25, x + 7, y - 22, CRT);
        g.drawString(font, title, x + 13, y - 27, GREEN, false);
        int used = 0, cap = 0;
        for (int w = 0; w < 2; w++) { GearItem gi = gearItem(w); if (gi != null) { cap += gi.gw * gi.gh; used += Gear.grid(menu.gear(w)).used(); } }
        String sum = used + " / " + cap;
        String cl = Component.translatable("gui.encroach.gear.cells").getString();
        g.drawString(font, sum, x + W - 4 - font.width(sum), y - 27, cap == 0 ? DIM : used >= cap ? AMBER : GREEN, false);
        BodyScreen.small(g, font, cl, x + W - 8 - font.width(sum) - font.width(cl) * 0.75F, y - 26, DIM);
        if ((t / 600) % 2 == 0) g.fill(x + W - 16 - font.width(sum) - Math.round(font.width(cl) * 0.75F), y - 25, x + W - 13 - font.width(sum) - Math.round(font.width(cl) * 0.75F), y - 22, RED);
        // ---- 왼쪽: 장착 패널 · 소지품 패널
        card(g, x, y, 176, 80, "gui.encroach.gear.card_equip");
        card(g, x, y + GearMenu.INV_Y - 2, 176, 78, "gui.encroach.gear.card_inv");
        for (Slot s : menu.slots) {
            EconScreens.frame(g, x + s.x - 1, y + s.y - 1, 18, 18, s.index >= GearMenu.SLOT_VEST ? GREEN : DIM);
            g.fill(x + s.x, y + s.y, x + s.x + 16, y + s.y + 16, CELL_BG);
        }
        // 스캐너 인형 (녹색 격자 바탕 · 모서리 괄호)
        int dx0 = x + 26, dy0 = y + 8, dx1 = x + 75, dy1 = y + 78;
        g.fill(dx0, dy0, dx1, dy1, 0xFF041008);
        for (int k = dx0 + 6; k < dx1; k += 8) g.fill(k, dy0, k + 1, dy1, 0x1C5CFF8A);
        for (int k = dy0 + 6; k < dy1; k += 8) g.fill(dx0, k, dx1, k + 1, 0x1C5CFF8A);
        bracket(g, dx0, dy0, dx1, dy1, DIM);
        if (minecraft != null && minecraft.player != null)
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, dx0, dy0, dx1, dy1, 30, 0.0625F, mx, my, minecraft.player);
        // 조끼 · 배낭 칸 이름표
        tag(g, x + 118, y + 22, "gui.encroach.gear.vest", menu.gear(0).isEmpty() ? DIM : GREEN);
        tag(g, x + 118, y + 56, "gui.encroach.gear.backpack", menu.gear(1).isEmpty() ? DIM : GREEN);
        // ---- 오른쪽: 조끼 · 배낭 격자
        card(g, x + GearMenu.GRID_X - 6, y, W - GearMenu.GRID_X + 6, H, "gui.encroach.gear.card_grid");
        for (int w = 0; w < 2; w++) drawGrid(g, w, mx, my, 0);
        GaugeScreen.crt(g, x - 6, y - 32, W + 12, H + 36, (int) (t / 50));              // 주사선 · 굴러가는 띠 (아이템은 그 위에)
        for (int w = 0; w < 2; w++) drawGrid(g, w, mx, my, 1);
        // ---- 아래: 기본 인벤토리 버튼 · 조작 안내 · 돌림 상태
        int[] b = vanBtn();
        boolean hb = mx >= b[0] && my >= b[1] && mx < b[2] && my < b[3];
        g.fill(b[0], b[1], b[2], b[3], hb ? 0xFF1C3A26 : 0xFF14281C);
        EconScreens.frame(g, b[0], b[1], b[2] - b[0], b[3] - b[1], hb ? GREEN : DIM);
        Component vb = Component.translatable("gui.encroach.gear.vanilla");
        g.drawString(font, vb, (b[0] + b[2] - font.width(vb)) / 2, b[1] + 3, hb ? GREEN : DIM, false);
        BodyScreen.small(g, font, Component.translatable("gui.encroach.gear.hint").getString(), x + 8, y + 196, DIM);
        BodyScreen.small(g, font, Component.translatable("gui.encroach.gear.hint2").getString(), x + 8, y + 205, DIM);
        BodyScreen.small(g, font, Component.translatable(rot ? "gui.encroach.gear.rot_on" : "gui.encroach.gear.rot_off").getString(), x + 8, y + 214, rot ? AMBER : DIM);
    }

    /** 야전 장비판 틀: 올리브 강화 케이스 · 고무 모서리 · 경고 줄무늬 · 각인 (잠식 측정기와 같은 재질) — 안쪽은 녹색 CRT 바탕 */
    private void kit(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x - 10, y - 8, x + w + 10, y + h + 22, 0xFF2E3424);
        g.fill(x - 8, y - 6, x + w + 8, y + h + 20, 0xFF4E5A3A);
        g.fill(x - 6, y - 4, x + w + 6, y - 2, 0xFF66744C);
        g.fill(x - 3, y - 2, x + w + 3, y + h + 3, 0xFF1A1E14);
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF0A0C08);
        int[][] cs = {{x - 10, y - 8}, {x + w - 6, y - 8}, {x - 10, y + h + 6}, {x + w - 6, y + h + 6}};
        for (int[] c : cs) { g.fill(c[0], c[1], c[0] + 16, c[1] + 16, 0xFF16161A); g.fill(c[0] + 2, c[1] + 2, c[0] + 14, c[1] + 4, 0xFF2C2C32); }
        for (int k = x + 120; k < x + w - 10; k++)
            g.fill(k, y + h + 8, k + 1, y + h + 15, ((k - x + ((k - x) / 6)) / 6) % 2 == 0 ? 0xFFD6A828 : 0xFF1A1814);
        g.drawString(font, Component.translatable("gui.encroach.gear.model"), x + 10, y + h + 7, 0xFF2A3020, false);
        g.fill(x, y, x + w, y + h, CRT);
    }
    /** 측정기 패널: 테두리 + 켜진 탭 모양 제목 */
    private void card(GuiGraphics g, int x, int y, int w, int h, String key) {
        EconScreens.frame(g, x - 1, y - 1, w + 2, h + 2, DARK);
        String s = Component.translatable(key).getString();
        int tw = Math.round(font.width(s) * 0.75F) + 8;
        g.fill(x, y - 10, x + tw, y - 1, GREEN);
        BodyScreen.small(g, font, s, x + 4, y - 8, CRT);
        g.fill(x + tw, y - 2, x + w, y - 1, DIM);
    }
    private void tag(GuiGraphics g, int x, int y, String key, int col) { BodyScreen.small(g, font, "[" + Component.translatable(key).getString() + "]", x, y, col); }
    private static void bracket(GuiGraphics g, int x0, int y0, int x1, int y1, int c) {
        g.fill(x0, y0, x0 + 6, y0 + 1, c); g.fill(x0, y0, x0 + 1, y0 + 6, c);
        g.fill(x1 - 6, y0, x1, y0 + 1, c); g.fill(x1 - 1, y0, x1, y0 + 6, c);
        g.fill(x0, y1 - 1, x0 + 6, y1, c); g.fill(x0, y1 - 6, x0 + 1, y1, c);
        g.fill(x1 - 6, y1 - 1, x1, y1, c); g.fill(x1 - 1, y1 - 6, x1, y1, c);
    }

    /** pass 0 = 칸 · 바탕 · 이름, pass 1 = 아이템 그림 · 미리보기 (주사선 위) */
    private void drawGrid(GuiGraphics g, int which, int mx, int my, int pass) {
        int x0 = gridX(), y0 = gridY(which);
        ItemStack gear = menu.gear(which);
        GearItem gi = gearItem(which);
        if (gi == null) {                                                         // 장비 없음: 점선 자리 + 안내
            if (pass == 1) return;
            int ph = which == 0 ? 2 : 4, pw = 6;
            for (int k = 0; k < pw * C; k += 4) { g.fill(x0 + k, y0, x0 + k + 2, y0 + 1, DARK); g.fill(x0 + k, y0 + ph * C - 1, x0 + k + 2, y0 + ph * C, DARK); }
            for (int k = 0; k < ph * C; k += 4) { g.fill(x0, y0 + k, x0 + 1, y0 + k + 2, DARK); g.fill(x0 + pw * C - 1, y0 + k, x0 + pw * C, y0 + k + 2, DARK); }
            Component a = Component.translatable(which == 0 ? "gui.encroach.gear.no_vest" : "gui.encroach.gear.no_pack");
            g.drawString(font, a, x0 + (pw * C - font.width(a)) / 2, y0 + ph * C / 2 - 8, DIM, false);
            String b = Component.translatable(which == 0 ? "gui.encroach.gear.no_vest2" : "gui.encroach.gear.no_pack2").getString();
            BodyScreen.small(g, font, b, x0 + (pw * C - font.width(b) * 0.75F) / 2, y0 + ph * C / 2 + 3, 0xFF1F6A3A);
            return;
        }
        GridContents gc = Gear.grid(gear);
        int[] hov = cellAt(mx, my);
        if (pass == 1) { items(g, which, gi, gc, x0, y0, hov); return; }
        BodyScreen.small(g, font, gear.getHoverName().getString(), x0, y0 - 9, GREEN);
        String cnt = gc.used() + "/" + gi.gw * gi.gh;
        BodyScreen.small(g, font, cnt, x0 + gi.gw * C - font.width(cnt) * 0.75F, y0 - 9, gc.used() >= gi.gw * gi.gh ? AMBER : DIM);
        g.fill(x0 - 1, y0 - 1, x0 + gi.gw * C + 1, y0 + gi.gh * C + 1, DARK);
        for (int cy = 0; cy < gi.gh; cy++) for (int cx = 0; cx < gi.gw; cx++) {
            g.fill(x0 + cx * C + 1, y0 + cy * C + 1, x0 + cx * C + C - 1, y0 + cy * C + C - 1, CELL_BG);
            g.fill(x0 + cx * C + 8, y0 + cy * C + 8, x0 + cx * C + 10, y0 + cy * C + 10, 0xFF0C2614);     // 칸 가운데 점
        }
        for (GridContents.Entry e : gc.entries()) {
            int ex = x0 + e.x() * C, ey = y0 + e.y() * C, ew = e.w() * C, eh = e.h() * C;
            g.fill(ex + 1, ey + 1, ex + ew - 1, ey + eh - 1, 0xFF0A2412);
            g.fill(ex + 1, ey + 1, ex + ew - 1, ey + eh - 1, ITEM_BG);
            EconScreens.frame(g, ex + 1, ey + 1, ew - 2, eh - 2, ITEM_EDGE);
            if (hov != null && hov[0] == which && e.covers(hov[1], hov[2]) && menu.getCarried().isEmpty()) {
                g.fill(ex + 1, ey + 1, ex + ew - 1, ey + eh - 1, HOVER);
                EconScreens.frame(g, ex + 1, ey + 1, ew - 2, eh - 2, GREEN);
            }
        }
    }

    private void items(GuiGraphics g, int which, GearItem gi, GridContents gc, int x0, int y0, int[] hov) {
        for (GridContents.Entry e : gc.entries()) {
            int ex = x0 + e.x() * C, ey = y0 + e.y() * C, ew = e.w() * C, eh = e.h() * C;
            drawBig(g, e.stack(), ex, ey, ew, eh, e.rot());
            if (e.rot()) BodyScreen.small(g, font, "R", ex + 3, ey + 3, DIM);
            g.renderItemDecorations(font, e.stack(), ex + ew - 17, ey + eh - 17);
        }
        ItemStack carried = menu.getCarried();
        if (hov != null && hov[0] == which && !carried.isEmpty()) {
            int[] p = placeAt(hov[1], hov[2], carried);
            boolean ok = GridOps.allowed(carried) && (GridOps.fits(gc.entries(), gi.gw, gi.gh, p[0], p[1], p[2], p[3], -1) || mergeOrSwap(gc.entries(), gi, p, hov, carried));
            int px = Math.max(x0, x0 + p[0] * C), py = Math.max(y0, y0 + p[1] * C);
            int qx = Math.min(x0 + gi.gw * C, x0 + (p[0] + p[2]) * C), qy = Math.min(y0 + gi.gh * C, y0 + (p[1] + p[3]) * C);
            g.fill(px, py, qx, qy, ok ? OK : BAD);
            EconScreens.frame(g, px, py, qx - px, qy - py, ok ? GREEN : RED);
        }
    }

    private static boolean mergeOrSwap(List<GridContents.Entry> l, GearItem gi, int[] p, int[] hov, ItemStack carried) {
        int hit = -1;
        for (int i = 0; i < l.size(); i++) if (l.get(i).covers(hov[1], hov[2])) { hit = i; break; }
        if (hit >= 0 && ItemStack.isSameItemSameComponents(l.get(hit).stack(), carried)) return true;
        int over = -1, cnt = 0;
        for (int i = 0; i < l.size(); i++) {
            GridContents.Entry e = l.get(i);
            if (p[0] < e.x() + e.w() && e.x() < p[0] + p[2] && p[1] < e.y() + e.h() && e.y() < p[1] + p[3]) { over = i; cnt++; }
        }
        return cnt == 1 && GridOps.fits(l, gi.gw, gi.gh, p[0], p[1], p[2], p[3], over);
    }

    /** 아이템 그림을 칸 크기에 맞춰 크게 (눕힌 건 90° 돌려서) */
    private void drawBig(GuiGraphics g, ItemStack s, int x, int y, int w, int h, boolean r) {
        int lw = r ? h : w, lh = r ? w : h;
        float sc = Math.max(1, Math.min(lw, lh) / 16.0F * 0.85F);
        if (Math.max(lw, lh) >= 3 * C) sc = Math.max(sc, Math.min(Math.max(lw, lh) / 16.0F * 0.55F, Math.min(lw, lh) / 16.0F * 1.4F));
        var pose = g.pose();
        pose.pushPose();
        pose.translate(x + w / 2.0F, y + h / 2.0F, 0);
        if (r) pose.mulPose(Axis.ZP.rotationDegrees(90));
        pose.scale(sc, sc, 1);
        g.renderItem(s, -8, -8);
        pose.popPose();
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        int[] hov = cellAt(mx, my);
        if (hov != null && menu.getCarried().isEmpty()) {
            GridContents gc = Gear.grid(menu.gear(hov[0]));
            int i = gc.at(hov[1], hov[2]);
            if (i >= 0) g.renderTooltip(font, gc.entries().get(i).stack(), mx, my);
        }
        renderTooltip(g, mx, my);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mx, int my) { }

    // ---------------------------------------------------------------- 입력
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int[] vb = vanBtn();
        if (button == 0 && mx >= vb[0] && my >= vb[1] && mx < vb[2] && my < vb[3]) { openVanilla(); return true; }
        int[] hov = cellAt(mx, my);
        if (hov != null && (button == 0 || button == 1)) {
            ItemStack carried = menu.getCarried();
            int[] p = carried.isEmpty() ? new int[]{hov[1], hov[2], 1, 1} : placeAt(hov[1], hov[2], carried);
            PacketDistributor.sendToServer(new GearPayloads.Grid(hov[0], p[0], p[1], hov[1], hov[2], rot, button, hasShiftDown()));
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_R) { rot = !rot; return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    protected boolean hasClickedOutside(double mx, double my, int left, int top, int button) {
        return mx < left - 16 || my < top - 40 || mx >= left + imageWidth + 16 || my >= top + imageHeight + 26;
    }
}
