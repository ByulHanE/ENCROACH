package com.example.encroach.client.gui;

import com.example.encroach.item.ModItems;
import com.example.encroach.network.EconPayloads;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * 아포칼립스 분위기의 거래·의뢰 화면 (텍스처 없이 직접 그림).
 *  - 상인: 녹슨 골함석 판 + 노랑·검정 경고 띠, 골판지 상자 칸, 배급표 값표
 *  - 방역 단말기: 녹색 CRT 화면 (주사선, 깜빡이는 커서, 글자가 타자 치듯 나타남)
 */
public final class EconScreens {
    private EconScreens() {}

    public static void trade(EconPayloads.TradeOpen p) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof TradeScreen t && t.entity == p.entity()) t.load(p.data());
        else mc.setScreen(new TradeScreen(p.entity(), p.data()));
    }

    public static void terminal(EconPayloads.QuestOpen p) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof TerminalScreen t && t.board.equals(p.board())) t.load(p.data());
        else mc.setScreen(new TerminalScreen(p.board(), p.data()));
    }

    static void frame(GuiGraphics g, int x, int y, int w, int h, int col) {
        g.fill(x, y, x + w, y + 1, col); g.fill(x, y + h - 1, x + w, y + h, col);
        g.fill(x, y, x + 1, y + h, col); g.fill(x + w - 1, y, x + w, y + h, col);
    }

    /**
     * 고정 패널: 언제나 화면 한가운데, 화면 크기에 대한 비율이 1920×1080 기준과 같게 보이도록 배율을 자동으로 정함
     * (GUI 배율·창 크기가 달라도 화면에서 차지하는 비율이 같음). 사용자가 옮기거나 크기를 바꿀 수 없음.
     * 그림은 패널 자기 좌표(왼쪽 위 0,0)로 그리고, 마우스 좌표는 lx/ly 로 바꿔서 씀.
     */
    abstract static class Panel extends Screen {
        protected int left = 0, top = 0;
        private float s = 1.0F;
        Panel(Component t) { super(t); }
        /** 패널(테두리 포함)의 자기 좌표 범위 {x0, y0, x1, y1} */
        abstract int[] box();
        /** 1920×1080 화면에서 패널이 차지할 최대 비율 {가로, 세로} */
        abstract float[] frac();

        void layout() {
            int[] b = box(); float[] f = frac();
            s = Math.min(f[0] * width / (b[2] - b[0]), f[1] * height / (b[3] - b[1]));
        }
        double lx(double mx) { int[] b = box(); return (mx - width / 2.0) / s + (b[0] + b[2]) / 2.0; }
        double ly(double my) { int[] b = box(); return (my - height / 2.0) / s + (b[1] + b[3]) / 2.0; }
        void begin(GuiGraphics g) {
            int[] b = box();
            g.pose().pushPose();
            g.pose().translate(width / 2.0F, height / 2.0F, 0);
            g.pose().scale(s, s, 1);
            g.pose().translate(-(b[0] + b[2]) / 2.0F, -(b[1] + b[3]) / 2.0F, 0);
        }
        void end(GuiGraphics g) { g.pose().popPose(); }
        float panelScale() { return s; }
        @Override public boolean isPauseScreen() { return false; }
    }

    // ================================================================ 상인
    static final class TradeScreen extends Panel {
        final int entity;
        private Component name = Component.empty();
        private int kind, wallet;
        private final List<ItemStack> items = new ArrayList<>();
        private final List<int[]> rows = new ArrayList<>();          // {price, sell, stock}
        private static final int W = 330, ROW = 22;
        private int h;
        private static final int ROWS = 10;                           // 줄 수와 상관없이 창 크기는 늘 같게
        @Override int[] box() { return new int[]{-3, -3, W + 3, h + 3}; }
        @Override float[] frac() { return new float[]{0.60F, 0.80F}; }

        TradeScreen(int entity, CompoundTag d) { super(Component.translatable("trader.encroach.shop.0")); this.entity = entity; load(d); }

        void load(CompoundTag d) {
            name = Component.Serializer.fromJson(d.getString("Name"), Minecraft.getInstance().level.registryAccess());
            if (name == null) name = Component.empty();
            kind = d.getInt("Kind"); wallet = d.getInt("Wallet");
            items.clear(); rows.clear();
            ListTag l = d.getList("Offers", 10);
            for (int i = 0; i < l.size(); i++) {
                CompoundTag c = l.getCompound(i);
                items.add(ItemStack.parseOptional(Minecraft.getInstance().level.registryAccess(), c.getCompound("Item")));
                rows.add(new int[]{c.getInt("Price"), c.getBoolean("Sell") ? 1 : 0, c.getInt("Stock")});
            }
        }

        @Override
        protected void init() {
            h = 58 + ROWS * ROW + 24;
            layout();
        }

        /** 화면 좌표의 줄 → 목록 index */
        private int hit(double mx, double my) {
            int colW = (W - 18) / 2;
            for (int side = 0; side < 2; side++) {
                int cx = left + 6 + side * (colW + 6), n = 0;
                for (int i = 0; i < rows.size(); i++) {
                    if (rows.get(i)[1] != side) continue;
                    if (n >= ROWS) break;
                    int ry = top + 56 + n * ROW;
                    if (mx >= cx && mx < cx + colW && my >= ry && my < ry + ROW - 1) return i;
                    n++;
                }
            }
            return -1;
        }

        @Override
        public boolean mouseClicked(double mx, double my, int b) {
            int i = hit(lx(mx), ly(my));
            if (i >= 0 && b == 0) {
                PacketDistributor.sendToServer(new EconPayloads.TradeAct(entity, i));
                return true;
            }
            return super.mouseClicked(mx, my, b);
        }

        @Override
        public void render(GuiGraphics g, int mx, int my, float pt) {
            this.renderTransparentBackground(g);
            init();
            int rmx = mx, rmy = my;
            mx = (int) Math.floor(lx(rmx)); my = (int) Math.floor(ly(rmy));
            begin(g);
            Font f = this.font;
            // 골함석 판
            g.fill(left - 3, top - 3, left + W + 3, top + h + 3, 0xFF1A1612);
            g.fill(left, top, left + W, top + h, 0xFF2E2822);
            for (int y = top; y < top + h; y += 4) g.fill(left, y, left + W, y + 2, 0xFF352E27);
            long seed = 91L;
            for (int k = 0; k < 70; k++) {                                  // 녹 얼룩
                seed = seed * 6364136223846793005L + 1442695040888963407L;
                int rx = left + (int) ((seed >>> 33) % W), ry = top + (int) ((seed >>> 13) % h);
                g.fill(rx, ry, rx + 2 + (int) (seed & 3), ry + 1 + (int) ((seed >> 4) & 1), 0xFF6B3F22);
            }
            frame(g, left - 1, top - 1, W + 2, h + 2, 0xFF6A4A2C);
            for (int[] c : new int[][]{{left + 3, top + 3}, {left + W - 6, top + 3}, {left + 3, top + h - 6}, {left + W - 6, top + h - 6}}) g.fill(c[0], c[1], c[0] + 3, c[1] + 3, 0xFF8A8478);   // 리벳
            // 경고 띠
            g.fill(left, top + 8, left + W, top + 16, 0xFFE0B020);
            for (int x = left - 16; x < left + W; x += 12)                   // 사선 무늬 (띠 밖으로 나가는 부분은 잘라 냄)
                for (int j = 0; j < 8; j++) {
                    int x0 = Math.max(left, x + j), x1 = Math.min(left + W, x + j + 6);
                    if (x1 > x0) g.fill(x0, top + 8 + j, x1, top + 9 + j, 0xFF141414);
                }
            // 제목·이름·지갑
            g.drawString(f, Component.translatable("trader.encroach.shop." + kind), left + 8, top + 21, 0xFFF0E6C8, true);
            g.drawString(f, name, left + 8, top + 33, 0xFFB0A68C, false);
            ItemStack ticket = new ItemStack(ModItems.RATION_TICKET.get());
            String wl = "× " + wallet;
            g.renderItem(ticket, left + W - 26 - f.width(wl), top + 21);
            g.drawString(f, wl, left + W - 8 - f.width(wl), top + 26, 0xFFFFE08A, true);
            // 두 칸: 구매 / 판매
            int colW = (W - 18) / 2;
            int hov = hit(mx, my);
            for (int side = 0; side < 2; side++) {
                int cx = left + 6 + side * (colW + 6);
                g.fill(cx + colW / 2 - 24, top + 45, cx + colW / 2 + 24, top + 55, 0xFFC9B98C);        // 마스킹 테이프 이름표
                { Component bt = Component.translatable(side == 0 ? "trader.encroach.buy" : "trader.encroach.sell"); g.drawString(f, bt, cx + (colW - f.width(bt)) / 2, top + 46, 0xFF2A2018, false); }
                int n = 0;
                for (int i = 0; i < rows.size(); i++) {
                    int[] r = rows.get(i);
                    if (r[1] != side) continue;
                    if (n >= ROWS) break;
                    int ry = top + 56 + n * ROW;
                    boolean out = r[2] <= 0;
                    g.fill(cx, ry, cx + colW, ry + ROW - 1, out ? 0xFF4A3A30 : (n % 2 == 0 ? 0xFF8B6B45 : 0xFF84643F));   // 골판지
                    g.fill(cx, ry + ROW - 2, cx + colW, ry + ROW - 1, 0xFF5E4628);
                    if (i == hov && !out) g.fill(cx, ry, cx + colW, ry + ROW - 1, 0x40FFFFFF);
                    ItemStack it = items.get(i);
                    g.renderItem(it, cx + 2, ry + 3);
                    g.renderItemDecorations(f, it, cx + 2, ry + 3);
                    String nm = f.plainSubstrByWidth(it.getHoverName().getString(), colW - 70);
                    g.drawString(f, nm, cx + 21, ry + 3, out ? 0xFF8A7A6A : 0xFF1E1610, false);
                    g.drawString(f, out ? Component.translatable("trader.encroach.sold_out") : Component.translatable("trader.encroach.stock", r[2]), cx + 21, ry + 12, out ? 0xFFD05040 : 0xFF4A3828, false);
                    String pr = (side == 1 ? "+" : "") + r[0];
                    int px = cx + colW - 4 - f.width(pr);
                    g.drawString(f, pr, px, ry + 7, side == 1 ? 0xFF2E6E2A : 0xFF7A1E14, false);
                    g.pose().pushPose(); g.pose().translate(px - 13, ry + 6, 0); g.pose().scale(0.6F, 0.6F, 1);
                    g.renderItem(ticket, 0, 0); g.pose().popPose();
                    n++;
                }
            }
            g.drawCenteredString(f, Component.translatable("trader.encroach.hint"), left + W / 2, top + h - 14, 0xFF9A9078);
            end(g);
            if (hov >= 0) g.renderTooltip(f, items.get(hov), rmx, rmy);
        }
    }

    // ================================================================ 방역 단말기
    static final class TerminalScreen extends Panel {
        final BlockPos board;
        private int wallet; private long day;
        private final List<CompoundTag> pool = new ArrayList<>(), active = new ArrayList<>();
        private int tab;                                                  // 0 게시판, 1 진행 중
        private int opened;
        private static final int W = 350, H = 236, ROW = 26;
        private static final int GREEN = 0xFF5CFF8A, DIM = 0xFF2F9A52, DARK = 0xFF0F3A1E, BG = 0xFF051209;
        @Override int[] box() { return new int[]{-10, -10, W + 10, H + 18}; }
        @Override float[] frac() { return new float[]{0.58F, 0.82F}; }

        TerminalScreen(BlockPos board, CompoundTag d) { super(Component.translatable("block.encroach.quest_terminal")); this.board = board; load(d); }

        void load(CompoundTag d) {
            wallet = d.getInt("Wallet"); day = d.getLong("Day");
            pool.clear(); active.clear();
            ListTag p = d.getList("Pool", 10); for (int i = 0; i < p.size(); i++) pool.add(p.getCompound(i));
            ListTag a = d.getList("Active", 10); for (int i = 0; i < a.size(); i++) active.add(a.getCompound(i));
        }

        @Override protected void init() { layout(); }
        @Override public void tick() { opened++; }

        private List<CompoundTag> list() { return tab == 0 ? pool : active; }

        private int[] button(int row) { int ry = top + 56 + row * ROW; return new int[]{left + W - 66, ry + 2, 52, 11}; }
        private int[] button2(int row) { int ry = top + 56 + row * ROW; return new int[]{left + W - 66, ry + 14, 52, 10}; }
        private static boolean in(int[] b, double mx, double my) { return mx >= b[0] && mx < b[0] + b[2] && my >= b[1] && my < b[1] + b[3]; }

        @Override
        public boolean mouseClicked(double rmx, double rmy, int btn) {
            double mx = lx(rmx), my = ly(rmy);
            if (my >= top + 38 && my < top + 50) {
                if (mx >= left + 12 && mx < left + 120) { tab = 0; return true; }
                if (mx >= left + 126 && mx < left + 250) { tab = 1; return true; }
            }
            List<CompoundTag> l = list();
            for (int i = 0; i < Math.min(l.size(), 6); i++) {
                CompoundTag q = l.get(i);
                if (in(button(i), mx, my)) {
                    int action = tab == 0 ? 0 : (q.getBoolean("Done") || q.getString("Type").equals("DELIVER") ? 2 : -1);
                    if (action >= 0) { PacketDistributor.sendToServer(new EconPayloads.QuestAct(board, action, q.getInt("Id"))); return true; }
                }
                if (tab == 1 && !q.getBoolean("Done") && in(button2(i), mx, my)) {
                    PacketDistributor.sendToServer(new EconPayloads.QuestAct(board, 1, q.getInt("Id"))); return true;
                }
            }
            return super.mouseClicked(rmx, rmy, btn);
        }

        @Override
        public boolean keyPressed(int key, int sc, int mod) {
            if (key == 290) { tab = 0; return true; }            // F1
            if (key == 291) { tab = 1; return true; }            // F2
            return super.keyPressed(key, sc, mod);
        }

        /** 타자 치듯: 화면을 연 뒤 시간만큼만 글자를 보여 줌 */
        private String type(String s, int delay) {
            int n = Mth.clamp((opened - delay) * 6, 0, s.length());
            return s.substring(0, n);
        }

        @Override
        public void render(GuiGraphics g, int rmx, int rmy, float pt) {
            this.renderTransparentBackground(g);
            layout();
            int mx = (int) Math.floor(lx(rmx)), my = (int) Math.floor(ly(rmy));
            begin(g);
            Font f = this.font;
            // 베젤 (누렇게 바랜 플라스틱)
            g.fill(left - 10, top - 10, left + W + 10, top + H + 18, 0xFF8C8670);
            g.fill(left - 8, top - 8, left + W + 8, top + H + 8, 0xFF5E5A4A);
            g.fill(left - 2, top - 2, left + W + 2, top + H + 2, 0xFF151512);
            g.fill(left + W - 30, top + H + 10, left + W - 22, top + H + 14, (opened / 10) % 2 == 0 ? 0xFF40FF70 : 0xFF208040);   // 전원 램프
            g.drawString(f, "KDCA-7", left - 4, top + H + 9, 0xFF3A382E, false);
            // 화면
            g.fill(left, top, left + W, top + H, BG);
            for (int y = top; y < top + H; y += 3) g.fill(left, y, left + W, y + 1, 0x33000000);           // 주사선
            int roll = (opened * 2) % (H + 40) - 20;                                                         // 굴러가는 밝은 띠
            g.fill(left, top + Math.max(0, roll), left + W, top + Mth.clamp(roll + 14, 0, H), 0x0C5CFF8A);
            for (int k = 0; k < 6; k++) { g.fill(left, top + k, left + W, top + k + 1, 0x22000000); g.fill(left, top + H - k - 1, left + W, top + H - k, 0x22000000); }
            // 머리말
            g.drawString(f, type(Component.translatable("terminal.encroach.header").getString(), 0), left + 10, top + 8, GREEN, false);
            g.drawString(f, type(Component.translatable("terminal.encroach.status", day, wallet, active.size(), 3).getString(), 4), left + 10, top + 20, DIM, false);
            g.fill(left + 8, top + 32, left + W - 8, top + 33, DIM);
            // 탭
            for (int t = 0; t < 2; t++) {
                Component lab = Component.translatable(t == 0 ? "terminal.encroach.tab.board" : "terminal.encroach.tab.active", active.size());
                int tx = left + 12 + t * 114, tw = f.width(lab) + 8;
                if (tab == t) { g.fill(tx - 2, top + 37, tx + tw, top + 49, GREEN); g.drawString(f, lab, tx + 2, top + 39, BG, false); }
                else g.drawString(f, lab, tx + 2, top + 39, DIM, false);
            }
            // 목록
            List<CompoundTag> l = list();
            if (l.isEmpty()) g.drawString(f, type(Component.translatable(tab == 0 ? "terminal.encroach.empty_board" : "terminal.encroach.empty_active").getString(), 8), left + 12, top + 64, DIM, false);
            for (int i = 0; i < Math.min(l.size(), 6); i++) {
                CompoundTag q = l.get(i);
                int ry = top + 56 + i * ROW;
                boolean done = q.getBoolean("Done");
                g.drawString(f, type(title(q).getString(), 8 + i * 3), left + 12, ry + 3, done ? 0xFFFFE070 : GREEN, false);
                g.drawString(f, type(line2(q).getString(), 10 + i * 3), left + 12, ry + 14, DIM, false);
                // 버튼
                Component b1 = tab == 0 ? Component.translatable("terminal.encroach.btn.accept")
                        : done ? Component.translatable("terminal.encroach.btn.report")
                        : q.getString("Type").equals("DELIVER") ? Component.translatable("terminal.encroach.btn.deliver") : null;
                if (b1 != null) btn(g, button(i), b1, mx, my, done);
                if (tab == 1 && !done) btn(g, button2(i), Component.translatable("terminal.encroach.btn.abandon"), mx, my, false);
                g.fill(left + 10, ry + ROW - 2, left + W - 10, ry + ROW - 1, DARK);
            }
            // 프롬프트 + 커서
            String cur = (opened / 8) % 2 == 0 ? "_" : " ";
            g.drawString(f, "> " + Component.translatable("terminal.encroach.hint").getString() + cur, left + 10, top + H - 14, DIM, false);
            end(g);
        }

        private void btn(GuiGraphics g, int[] b, Component t, int mx, int my, boolean hot) {
            boolean h = in(b, mx, my);
            if (h || hot) g.fill(b[0], b[1], b[0] + b[2], b[1] + b[3], hot && !h ? 0xFF3A7A20 : GREEN);
            else frame(g, b[0], b[1], b[2], b[3], DIM);
            g.drawCenteredString(this.font, t, b[0] + b[2] / 2, b[1] + (b[3] - 8) / 2, h ? BG : hot ? 0xFFFFF0A0 : GREEN);
        }

        private Component title(CompoundTag q) {
            String type = q.getString("Type").toLowerCase();
            int need = q.getInt("Need");
            Object arg = need;
            if (type.equals("deliver")) arg = itemName(q.getString("Item"));
            return Component.translatable("terminal.encroach.q." + type, arg, need);
        }

        private Component line2(CompoundTag q) {
            String type = q.getString("Type").toLowerCase();
            Component reward = q.getString("Bonus").isEmpty() ? Component.translatable("terminal.encroach.reward", q.getInt("Reward"))
                    : Component.translatable("terminal.encroach.reward_bonus", q.getInt("Reward"), itemName(q.getString("Bonus")), q.getInt("BonusN"));
            if (tab == 0) return reward;
            if (q.getBoolean("Done")) return Component.translatable("terminal.encroach.p.done").append(" ").append(reward);
            Component p = switch (type) {
                case "hunt_infected", "hunt_acr" -> Component.translatable("terminal.encroach.p.hunt", bar(q.getInt("Have"), q.getInt("Need")), q.getInt("Have"), q.getInt("Need"));
                case "deliver" -> Component.translatable("terminal.encroach.p.deliver", Math.min(q.getInt("Inv"), q.getInt("Need")), q.getInt("Need"));
                case "scout" -> Component.translatable("terminal.encroach.p.scout", q.getInt("Tx"), q.getInt("Tz"), q.getInt("Dist"));
                default -> Component.translatable(q.getBoolean("Spawned") ? "terminal.encroach.p.rescue_escort" : "terminal.encroach.p.rescue", q.getInt("Tx"), q.getInt("Tz"), q.getInt("Dist"));
            };
            return p;
        }

        private static String bar(int have, int need) {
            int n = need <= 0 ? 0 : Math.min(10, have * 10 / need);
            return "■".repeat(n) + "□".repeat(10 - n);
        }

        private static Component itemName(String id) {
            var it = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
            return new ItemStack(it).getHoverName();
        }
    }
}
