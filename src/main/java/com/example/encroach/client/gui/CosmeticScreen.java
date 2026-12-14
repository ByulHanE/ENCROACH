package com.example.encroach.client.gui;

import com.example.encroach.cosmetic.CosmeticMenu;
import com.example.encroach.cosmetic.Cosmetics;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * 치장 창 (12/7, U 키) — 장비 화면과 같은 야전 장비판(올리브 케이스 + 녹색 CRT).
 * 왼쪽 치장 칸 4개(머리 · 얼굴 · 몸 · 의상) · 가운데 거울(입은 모습, 마우스로 돌려 봄 · 끌면 빙글) · 오른쪽 입은 것 목록 · 아래 인벤토리.
 */
public class CosmeticScreen extends AbstractContainerScreen<CosmeticMenu> {
    private static final int GREEN = GaugeScreen.GREEN, DIM = GaugeScreen.DIM, DARK = GaugeScreen.DARK, CRT = GaugeScreen.BG, AMBER = GaugeScreen.AMBER,
            CELL_BG = 0xFF07180C, MIRROR = 0xFF0B0F12;
    private float spin;                       // 거울 속 돌림 (끌기)
    private boolean dragging;

    public CosmeticScreen(CosmeticMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = CosmeticMenu.W; imageHeight = CosmeticMenu.H;
        inventoryLabelY = 10000; titleLabelY = 10000;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        renderTooltip(g, mx, my);
    }

    @Override
    protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos, W = imageWidth, H = imageHeight;
        // 케이스
        g.fill(x - 10, y - 30, x + W + 10, y + H + 10, 0xFF2E3424);
        g.fill(x - 8, y - 28, x + W + 8, y + H + 8, 0xFF4E5A3A);
        g.fill(x - 6, y - 26, x + W + 6, y - 24, 0xFF66744C);
        g.fill(x - 3, y - 22, x + W + 3, y + H + 3, 0xFF1A1E14);
        g.fill(x, y - 20, x + W, y + H, CRT);
        // 제목줄
        g.fill(x, y - 20, x + W, y - 6, DARK);
        g.fill(x + 4, y - 17, x + 12, y - 9, GREEN); g.fill(x + 6, y - 15, x + 10, y - 11, DARK);          // 옷걸이 표시
        g.drawString(font, title, x + 16, y - 17, GREEN, false);
        String hint = Component.translatable("gui.encroach.cosmetic.hint").getString();
        BodyScreen.small(g, font, hint, x + W - 4 - font.width(hint) * 0.75F, y - 15, DIM);
        // 칸
        for (Slot s : menu.slots) {
            EconScreens.frame(g, x + s.x - 1, y + s.y - 1, 18, 18, s.index >= CosmeticMenu.FIRST ? GREEN : DIM);
            g.fill(x + s.x, y + s.y, x + s.x + 16, y + s.y + 16, CELL_BG);
            if (s instanceof CosmeticMenu.CSlot c && !s.hasItem()) slotIcon(g, x + s.x, y + s.y, c.kind);
        }
        // 거울 (입은 모습)
        int dx0 = x + 30, dy0 = y + 4, dx1 = x + 96, dy1 = y + 98;
        g.fill(dx0 - 2, dy0 - 2, dx1 + 2, dy1 + 2, 0xFF6A5A3A);                                        // 나무 거울틀
        g.fill(dx0 - 1, dy0 - 1, dx1 + 1, dy1 + 1, 0xFF3A2E1C);
        g.fill(dx0, dy0, dx1, dy1, MIRROR);
        for (int k = 0; k < 6; k++) g.fill(dx0 + 4 + k * 3, dy0 + 2, dx0 + 5 + k * 3, dy0 + 10 - k, 0x18FFFFFF);   // 유리 반사
        if (minecraft != null && minecraft.player != null) {
            float show = com.example.encroach.client.CosmeticAnim.showOff(minecraft.player, pt);
            if (show >= 0 && !dragging) { float keep = spin; spin = keep + (float) Math.toRadians(show); spinRender(g, dx0, dy0, dx1, dy1, 38, minecraft.player); spin = keep; }   // 방금 입었으면 한 바퀴 돌며 보여 줌
            else if (dragging || spin != 0) spinRender(g, dx0, dy0, dx1, dy1, 38, minecraft.player);         // 끌면 한 바퀴 돌려 볼 수 있음
            else InventoryScreen.renderEntityInInventoryFollowsMouse(g, dx0, dy0, dx1, dy1, 38, 0.0625F, mx, my, minecraft.player);
        }
        // 오른쪽: 입은 것 목록
        int lx = x + 102, ly = y + 6;
        for (Cosmetics.Slot s : Cosmetics.Slot.values()) {
            ItemStack st = Cosmetics.slots(menu.player).getStackInSlot(s.ordinal());
            BodyScreen.small(g, font, Component.translatable("gui.encroach.cosmetic.slot." + s.name().toLowerCase()).getString(), lx, ly, DIM);
            String nm = st.isEmpty() ? "—" : st.getHoverName().getString();
            if (font.width(nm) > 70) nm = font.plainSubstrByWidth(nm, 66) + "…";
            g.drawString(font, nm, lx, ly + 8, st.isEmpty() ? DARK : GREEN, false);
            ly += 22;
        }
        BodyScreen.small(g, font, Component.translatable("gui.encroach.cosmetic.armor").getString(), lx, y + 94, AMBER);
        // 인벤토리 구분선
        g.fill(x + 6, y + CosmeticMenu.INV_Y - 6, x + W - 6, y + CosmeticMenu.INV_Y - 5, DIM);
        GaugeScreen.crt(g, x, y - 20, W, H + 20, (int) (System.currentTimeMillis() / 50));
    }

    /** 거울 속 인형을 spin 각도로 (바닐라 renderEntityInInventoryFollowsMouse 와 같은 방식, 각도만 직접) */
    private void spinRender(GuiGraphics g, int x0, int y0, int x1, int y1, int scale, net.minecraft.world.entity.LivingEntity e) {
        float cx = (x0 + x1) / 2F, cy = (y0 + y1) / 2F;
        g.enableScissor(x0, y0, x1, y1);
        org.joml.Quaternionf q = new org.joml.Quaternionf().rotateZ((float) Math.PI);
        org.joml.Quaternionf cam = new org.joml.Quaternionf();
        float yb = e.yBodyRot, yr = e.getYRot(), xr = e.getXRot(), yh0 = e.yHeadRotO, yh = e.yHeadRot;
        float deg = 180F + (float) Math.toDegrees(spin);
        e.yBodyRot = deg; e.setYRot(deg); e.setXRot(0); e.yHeadRot = deg; e.yHeadRotO = deg;
        float s = e.getScale();
        org.joml.Vector3f off = new org.joml.Vector3f(0, e.getBbHeight() / 2F + 0.0625F * s, 0);
        InventoryScreen.renderEntityInInventory(g, cx, cy, scale / s, off, q, cam, e);
        e.yBodyRot = yb; e.setYRot(yr); e.setXRot(xr); e.yHeadRotO = yh0; e.yHeadRot = yh;
        g.disableScissor();
    }

    /** 빈 칸 그림 (모자 · 안경 · 조끼 · 옷) */
    private static void slotIcon(GuiGraphics g, int x, int y, Cosmetics.Slot k) {
        int c = 0xFF1E5A34;
        switch (k) {
            case HEAD -> { g.fill(x + 4, y + 5, x + 12, y + 10, c); g.fill(x + 2, y + 10, x + 14, y + 12, c); }
            case FACE -> { g.fill(x + 2, y + 6, x + 7, y + 10, c); g.fill(x + 9, y + 6, x + 14, y + 10, c); g.fill(x + 7, y + 7, x + 9, y + 8, c);
                           g.fill(x + 3, y + 7, x + 6, y + 9, CELL_BG); g.fill(x + 10, y + 7, x + 13, y + 9, CELL_BG); }
            case BODY -> { g.fill(x + 4, y + 3, x + 12, y + 13, c); g.fill(x + 6, y + 3, x + 10, y + 6, CELL_BG); }
            case OUTFIT -> { g.fill(x + 7, y + 2, x + 9, y + 4, c); g.fill(x + 3, y + 4, x + 13, y + 6, c); g.fill(x + 4, y + 6, x + 12, y + 14, c);
                             g.fill(x + 1, y + 5, x + 3, y + 9, c); g.fill(x + 13, y + 5, x + 15, y + 9, c); }
        }
    }

    // 거울 끌어 돌리기
    @Override
    public boolean mouseClicked(double mx, double my, int b) {
        if (b == 0 && mx >= leftPos + 30 && mx < leftPos + 96 && my >= topPos + 4 && my < topPos + 98) { dragging = true; return true; }
        return super.mouseClicked(mx, my, b);
    }
    @Override
    public boolean mouseDragged(double mx, double my, int b, double dx, double dy) {
        if (dragging) { spin += (float) dx * 0.02F; return true; }
        return super.mouseDragged(mx, my, b, dx, dy);
    }
    @Override
    public boolean mouseReleased(double mx, double my, int b) {
        if (dragging) { dragging = false; return true; }
        return super.mouseReleased(mx, my, b);
    }
    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (com.example.encroach.client.CosmeticClient.KEY.matches(key, scan)) { onClose(); return true; }
        return super.keyPressed(key, scan, mods);
    }
}
