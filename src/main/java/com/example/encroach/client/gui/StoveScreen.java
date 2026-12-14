package com.example.encroach.client.gui;

import com.example.encroach.cooking.CampStoveBlockEntity;
import com.example.encroach.cooking.Cooking;
import com.example.encroach.cooking.StoveMenu;
import com.example.encroach.cooking.StoveRecipe;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 휴대용 가스버너 화면 (단말기풍 어두운 판).
 *  왼쪽: 조리도구 · 불꽃 · 부탄가스(남은 시간) / 가운데: 재료 6칸 · 그릇 / 오른쪽: 진행 화살표 · 완성 칸 · [점화]
 *  아래: 예상 결과(또는 무엇이 모자란지) / 맨 오른쪽 판: 올린 조리도구로 만들 수 있는 레시피 목록 (휠로 넘김, 아이콘에 대면 이름)
 */
public class StoveScreen extends AbstractContainerScreen<StoveMenu> {
    private static final int MAIN = StoveMenu.W, SIDE = 156;
    private static final int BG = 0xF0101417, PANEL = 0xFF162024, EDGE = 0xFF2E5A62, SLOT = 0xFF0A0E10, SLOT_EDGE = 0xFF3A4A50,
            TEXT = 0xFFCFEDEA, DIM = 0xFF6F8C8E, CYAN = 0xFF8AF0FF, GREEN = 0xFF7CFFB0, ORANGE = 0xFFFFB15A, RED = 0xFFFF7A7A;
    private Button fire;
    private int scroll;

    public StoveScreen(StoveMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = MAIN + 4 + SIDE;
        imageHeight = StoveMenu.H;
        inventoryLabelX = 18; inventoryLabelY = StoveMenu.INV_Y - 11;
        titleLabelX = 12; titleLabelY = 7;
    }

    @Override
    protected void init() {
        super.init();
        fire = addRenderableWidget(Button.builder(Component.translatable("gui.encroach.stove.light"), b -> {
            if (minecraft != null && minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
        }).bounds(leftPos + 128, topPos + 76, 60, 20).build());
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        fire.setMessage(Component.translatable(menu.lit() ? "gui.encroach.stove.off" : "gui.encroach.stove.light"));
    }

    private Cooking.Plan plan() {
        if (minecraft == null || minecraft.level == null) return null;
        return Cooking.plan(minecraft.level, menu.stove.getItem(CampStoveBlockEntity.TOOL), menu.ingredients());
    }

    @Override
    protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos;
        // 본판
        g.fill(x, y, x + MAIN, y + imageHeight, BG);
        g.renderOutline(x, y, MAIN, imageHeight, EDGE);
        g.fill(x + 1, y + 1, x + MAIN - 1, y + 2, 0x663DFFD2);
        g.fill(x + 8, y + 18, x + MAIN - 8, y + 108, PANEL);
        // 칸 테두리
        for (int i = 0; i < CampStoveBlockEntity.SIZE; i++) {
            int sx = x + StoveMenu.POS[i][0], sy = y + StoveMenu.POS[i][1];
            boolean out = i == CampStoveBlockEntity.OUT;
            int pad = out ? 4 : 1;
            g.fill(sx - pad, sy - pad, sx + 16 + pad, sy + 16 + pad, SLOT);
            g.renderOutline(sx - pad, sy - pad, 16 + 2 * pad, 16 + 2 * pad, out ? (menu.lit() ? ORANGE : EDGE) : SLOT_EDGE);
        }
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) slotFrame(g, x + 18 + c * 18, y + StoveMenu.INV_Y + r * 18);
        for (int c = 0; c < 9; c++) slotFrame(g, x + 18 + c * 18, y + StoveMenu.INV_Y + 58);
        // 빈 칸 안내 그림 (흐리게)
        ghost(g, CampStoveBlockEntity.TOOL, new ItemStack(Cooking.POT.get()));
        ghost(g, CampStoveBlockEntity.GAS, new ItemStack(Cooking.BUTANE.get()));
        ghost(g, CampStoveBlockEntity.BOWL, new ItemStack(Items.BOWL));
        // 불꽃
        float t = (minecraft != null && minecraft.player != null ? minecraft.player.tickCount : 0) + pt;
        flame(g, x + 20, y + 50, menu.lit(), t);
        // 가스 막대
        float gk = menu.gas() / (float) menu.gasMax();
        g.fill(x + 14, y + 92, x + 44, y + 96, 0xFF0E2A30);
        g.fill(x + 14, y + 92, x + 14 + Math.round(30 * gk), y + 96, gk < 0.2F ? RED : 0xFF4FA8FF);
        // 진행 화살표
        int ax = x + 122, ay = y + 49, aw = 30;
        g.fill(ax, ay, ax + aw, ay + 6, 0xFF0E2A30);
        float k = menu.total() > 0 ? Mth.clamp(menu.progress() / (float) menu.total(), 0, 1) : 0;
        if (menu.lit()) g.fill(ax, ay, ax + Math.round(aw * k), ay + 6, ORANGE);
        for (int i = 0; i < 4; i++) g.fill(ax + aw + i, ay - 3 + i, ax + aw + i + 1, ay + 9 - i, menu.lit() ? ORANGE : 0xFF0E2A30);
        // 예상 결과: 완성 칸이 비어 있으면 흐리게
        Cooking.Plan p = plan();
        if (p != null && p.ok() && menu.stove.getItem(CampStoveBlockEntity.OUT).isEmpty()) {
            int ox = x + StoveMenu.POS[CampStoveBlockEntity.OUT][0], oy = y + StoveMenu.POS[CampStoveBlockEntity.OUT][1];
            g.renderFakeItem(p.result(), ox, oy);
            g.pose().pushPose(); g.pose().translate(0, 0, 200);
            g.fill(ox, oy, ox + 16, oy + 16, 0x99101417);
            g.pose().popPose();
        }
        // 레시피 판
        side(g, x + MAIN + 4, y, mx, my, t);
    }

    private void slotFrame(GuiGraphics g, int sx, int sy) {
        g.fill(sx - 1, sy - 1, sx + 17, sy + 17, SLOT);
        g.renderOutline(sx - 1, sy - 1, 18, 18, SLOT_EDGE);
    }

    private void ghost(GuiGraphics g, int slot, ItemStack icon) {
        if (!menu.stove.getItem(slot).isEmpty()) return;
        int sx = leftPos + StoveMenu.POS[slot][0], sy = topPos + StoveMenu.POS[slot][1];
        g.renderFakeItem(icon, sx, sy);
        g.pose().pushPose(); g.pose().translate(0, 0, 200);
        g.fill(sx, sy, sx + 16, sy + 16, 0xC00A0E10);
        g.pose().popPose();
    }

    /** 불꽃 그림 (16×12): 켜지면 파랗게 일렁임 */
    private static void flame(GuiGraphics g, int fx, int fy, boolean on, float t) {
        g.fill(fx - 2, fy + 10, fx + 18, fy + 12, 0xFF3A4248);
        for (int i = 0; i < 5; i++) {
            int cx = fx + 1 + i * 3;
            int h = on ? 5 + Math.round(3 * Mth.sin(t * 0.6F + i * 1.7F)) : 2;
            int col = on ? (i % 2 == 0 ? 0xFF4FA8FF : 0xFF8FD0FF) : 0xFF2A3236;
            g.fill(cx, fy + 10 - h, cx + 2, fy + 10, col);
            if (on) g.fill(cx, fy + 10 - h, cx + 2, fy + 11 - h, 0xFFE8F6FF);
        }
    }

    /** 레시피 목록 */
    private List<StoveRecipe> recipes() {
        List<StoveRecipe> l = new ArrayList<>();
        if (minecraft == null || minecraft.level == null) return l;
        String tool = Cooking.tool(menu.stove.getItem(CampStoveBlockEntity.TOOL));
        for (RecipeHolder<StoveRecipe> h : minecraft.level.getRecipeManager().getAllRecipesFor(Cooking.STOVE_TYPE.get()))
            if (tool == null || h.value().tool().equals(tool)) l.add(h.value());
        l.sort(Comparator.comparing((StoveRecipe r) -> r.tool()).thenComparing(r -> r.result().getHoverName().getString()));
        return l;
    }

    private static final int ROW = 20, LIST_Y = 22;
    private int rows() { return (imageHeight - LIST_Y - 8) / ROW; }

    private void side(GuiGraphics g, int sx, int sy, int mx, int my, float t) {
        g.fill(sx, sy, sx + SIDE, sy + imageHeight, BG);
        g.renderOutline(sx, sy, SIDE, imageHeight, EDGE);
        String tool = Cooking.tool(menu.stove.getItem(CampStoveBlockEntity.TOOL));
        g.drawString(font, Component.translatable(tool == null ? "gui.encroach.stove.recipes_all" : "gui.encroach.stove.recipes_" + tool), sx + 8, sy + 8, CYAN, false);
        List<StoveRecipe> l = recipes();
        scroll = Mth.clamp(scroll, 0, Math.max(0, l.size() - rows()));
        for (int i = 0; i < rows() && i + scroll < l.size(); i++) {
            StoveRecipe r = l.get(i + scroll);
            int ry = sy + LIST_Y + i * ROW;
            g.fill(sx + 4, ry, sx + SIDE - 4, ry + ROW - 2, (i % 2 == 0) ? 0xFF131B1F : 0xFF10171A);
            g.renderFakeItem(r.result(), sx + 6, ry + 1);
            int ix = sx + 26;
            g.drawString(font, "=", ix, ry + 5, DIM, false);
            ix += 8;
            int n = 0;
            for (Ingredient ing : r.ingredients()) {
                ItemStack[] opts = ing.getItems();
                if (opts.length == 0) continue;
                g.pose().pushPose();
                g.pose().translate(ix, ry + 3, 0);
                g.pose().scale(0.75F, 0.75F, 1);
                g.renderFakeItem(opts[(int) (t / 20) % opts.length], 0, 0);
                g.pose().popPose();
                if (r.ordered()) {                                                          // 순서 레시피: 넣는 차례 번호
                    g.pose().pushPose();
                    g.pose().translate(ix - 1, ry, 300);
                    g.pose().scale(0.5F, 0.5F, 1);
                    g.drawString(font, String.valueOf(++n), 0, 0, ORANGE, true);
                    g.pose().popPose();
                }
                ix += 13;
            }
            if (r.bowl()) { g.drawString(font, "+", ix, ry + 5, DIM, false); g.pose().pushPose(); g.pose().translate(ix + 7, ry + 3, 0); g.pose().scale(0.75F, 0.75F, 1); g.renderFakeItem(new ItemStack(Items.BOWL), 0, 0); g.pose().popPose(); }
        }
        if (l.size() > rows()) {                                                          // 스크롤 막대
            int bh = imageHeight - LIST_Y - 8, kh = Math.max(10, bh * rows() / l.size());
            int ky = sy + LIST_Y + (bh - kh) * scroll / Math.max(1, l.size() - rows());
            g.fill(sx + SIDE - 3, sy + LIST_Y, sx + SIDE - 2, sy + LIST_Y + bh, 0xFF1A2629);
            g.fill(sx + SIDE - 3, ky, sx + SIDE - 2, ky + kh, EDGE);
        }
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        if (mx >= leftPos + MAIN + 4) { scroll -= (int) Math.signum(dy); return true; }
        return super.mouseScrolled(mx, my, dx, dy);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mx, int my) {
        g.drawString(font, title, titleLabelX, titleLabelY, TEXT, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, DIM, false);
        g.drawString(font, Component.translatable("gui.encroach.stove.tool"), 12, 20, DIM, false);
        g.drawString(font, Component.translatable("gui.encroach.stove.gas"), 12, 62, DIM, false);
        int left = menu.gas();
        g.drawString(font, String.format("%d:%02d", left / 60, left % 60), 47, 90, left > 0 ? 0xFF8FD0FF : RED, false);
        g.drawString(font, Component.translatable("gui.encroach.stove.ingredients"), 62, 15, DIM, false);
        g.drawString(font, Component.translatable("gui.encroach.stove.bowl"), 100, 83, DIM, false);
        g.drawString(font, Component.translatable("gui.encroach.stove.result"), 150, 27, DIM, false);
        Cooking.Plan p = plan();
        Component msg; int col;
        if (menu.lit()) {
            int pct = menu.total() > 0 ? Math.min(100, menu.progress() * 100 / menu.total()) : 0;
            msg = Component.translatable("gui.encroach.stove.cooking", p != null && p.ok() ? p.result().getHoverName() : Component.literal("?"), pct); col = ORANGE;
        } else if (p == null || !p.ok()) {
            msg = Component.translatable("gui.encroach.stove.need." + (p == null ? "empty" : p.problem())); col = DIM;
        } else {
            msg = Component.translatable(p.free() ? "gui.encroach.stove.plan_free" : "gui.encroach.stove.plan", p.result().getHoverName(), Math.round(p.time() / 20F));
            col = p.free() ? ORANGE : GREEN;
            if (p.bowl() && menu.stove.getItem(CampStoveBlockEntity.BOWL).isEmpty()) { msg = Component.translatable("gui.encroach.stove.need.bowl", p.result().getHoverName()); col = RED; }
        }
        g.drawString(font, msg, 12, 99, col, false);
    }

    /** 재료 후보 이름: 하나면 그대로, 여럿이면 "A / B / C" */
    private static Component orNames(ItemStack[] o) {
        if (o.length == 1) return o[0].getHoverName();
        net.minecraft.network.chat.MutableComponent c = Component.empty();
        for (int i = 0; i < Math.min(o.length, 5); i++) { if (i > 0) c.append(" / "); c.append(o[i].getHoverName()); }
        return c;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        renderTooltip(g, mx, my);
        // 레시피 판 아이콘에 대면 이름
        int sx = leftPos + MAIN + 4, sy = topPos;
        if (mx < sx || mx > sx + SIDE) return;
        List<StoveRecipe> l = recipes();
        int i = (my - sy - LIST_Y) / ROW;
        if (my < sy + LIST_Y || i < 0 || i >= rows() || i + scroll >= l.size()) return;
        StoveRecipe r = l.get(i + scroll);
        List<Component> tip = new ArrayList<>();
        tip.add(r.result().getHoverName().copy().withStyle(net.minecraft.ChatFormatting.AQUA));
        if (r.ordered()) tip.add(Component.translatable("gui.encroach.stove.ordered").withStyle(net.minecraft.ChatFormatting.GOLD));
        int k = 0;
        for (Ingredient ing : r.ingredients()) {
            ItemStack[] o = ing.getItems();
            if (o.length > 0) tip.add(Component.literal(r.ordered() ? " " + (++k) + ". " : " · ").append(orNames(o)).withStyle(net.minecraft.ChatFormatting.GRAY));
        }
        if (r.bowl()) tip.add(Component.literal(" · ").append(new ItemStack(Items.BOWL).getHoverName()).withStyle(net.minecraft.ChatFormatting.GRAY));
        tip.add(Component.translatable("gui.encroach.stove.time", Math.round(r.time() / 20F)).withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
        g.renderComponentTooltip(font, tip, mx, my);
    }
}
