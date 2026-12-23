package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.item.MapChipItem;
import com.example.encroach.world.city.RegionMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/**
 * 지역 지도 칩 업로드 창 (요구 #187) — 데이터칩 업로드 창과 같은 단말기풍, 왼쪽에 내려받는 지도 미리보기:
 *  연결 중 → 칩 인식(지역 · 범위) → 다운로드: 지도를 8×8 타일로 나눠 흩어진 순서로 한 칸씩 채움(받는 칸은 깜빡임) · 진행 막대 · 타일 수 · 속도 · 남은 시간
 *  → 완료: 도로 · 시설 수 요약 + '측정기 [F3] 에서 열람'. 끝나는 순간 오른쪽 위 알림(토스트).
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class MapUploadHud {
    private MapUploadHud() {}
    private static final int W = 236, H = 92, MAP = 80, TILES = 8;
    private static final int BG = 0xE0081418, EDGE = 0xFF2E8A9C, CYAN = 0xFF8AF0FF, DIM = 0xFF3A98AC, GREEN = 0xFF7CFFB0, BAR_BG = 0xFF0E2A30, AMBER = 0xFFFFC040;
    /** 타일 받는 순서 (흩어진 순서, 가운데 쪽이 먼저) */
    private static final int[] ORDER = new int[TILES * TILES];
    static {
        Integer[] idx = new Integer[TILES * TILES];
        for (int i = 0; i < idx.length; i++) idx[i] = i;
        java.util.Arrays.sort(idx, (a, b) -> Double.compare(key(a), key(b)));
        for (int i = 0; i < idx.length; i++) ORDER[i] = idx[i];
    }
    private static double key(int i) {
        int x = i % TILES, y = i / TILES;
        return Math.hypot(x - 3.5, y - 3.5) + ((x * 7 + y * 13) % 5) * 0.45;
    }

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.options.hideGui || !p.isUsingItem()) return;
        ItemStack st = p.getUseItem();
        if (!(st.getItem() instanceof MapChipItem)) return;
        MapChipItem.MapChip c = MapChipItem.data(st);
        if (c == null) return;
        int dur = st.getUseDuration(p);
        float pt = e.getPartialTick().getGameTimeDeltaPartialTick(false);
        float el = dur - p.getUseItemRemainingTicks() + Mth.clamp(pt, 0, 1);
        float time = p.tickCount + pt;
        float up = MapChipItem.upload(el, dur);
        boolean done = el >= dur - MapChipItem.POST;
        RegionMap.Result res = RegionMapTex.result(c.city());
        ResourceLocation tex = RegionMapTex.texture(c.city());

        GuiGraphics g = e.getGuiGraphics();
        Font f = mc.font;
        int x = (g.guiWidth() - W) / 2, y = 8;
        float in = Mth.clamp(el / 6F, 0, 1), out = Mth.clamp((dur - el) / 6F, 0, 1);
        y -= (int) ((1 - Math.min(in, out)) * (H + 10));
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        g.fill(x, y, x + W, y + H, BG);
        g.renderOutline(x, y, W, H, done ? GREEN : EDGE);
        g.fill(x + 1, y + 1, x + W - 1, y + 2, done ? 0x667CFFB0 : 0x662E8A9C);

        // ---- 왼쪽: 지도 미리보기
        int mx = x + 6, my = y + 6;
        g.fill(mx - 1, my - 1, mx + MAP + 1, my + MAP + 1, done ? GREEN : DIM);
        g.fill(mx, my, mx + MAP, my + MAP, 0xFF041008);
        int shown = el < MapChipItem.PRE ? 0 : done ? TILES * TILES : (int) (up * TILES * TILES);
        int ts = MAP / TILES;
        for (int k = 0; k < TILES * TILES; k++) {
            int ti = ORDER[k], tx = ti % TILES, ty = ti / TILES;
            int px = mx + tx * ts, py = my + ty * ts;
            if (k < shown && tex != null) {
                int tn = res.n / TILES;
                g.blit(tex, px, py, ts, ts, tx * tn, ty * tn, tn, tn, res.n, res.n);
            } else if (k < shown) {
                g.fill(px + 1, py + 1, px + ts - 1, py + ts - 1, 0xFF1A4A2E);
            } else if (k == shown && !done && el >= MapChipItem.PRE) {                           // 받는 중인 칸
                g.fill(px, py, px + ts, py + ts, ((int) (time / 2)) % 2 == 0 ? 0xFF2E8A9C : 0xFF123A44);
            } else {                                                                               // 아직: 희미한 잡음 격자
                if (((tx * 3 + ty * 5 + (int) (time / 3)) % 7) == 0) g.fill(px + 2, py + 2, px + ts - 2, py + ts - 2, 0xFF0B2414);
            }
        }
        for (int k = 1; k < TILES; k++) {                                                          // 타일 격자
            g.fill(mx + k * ts, my, mx + k * ts + 1, my + MAP, 0x335CFF8A);
            g.fill(mx, my + k * ts, mx + MAP, my + k * ts + 1, 0x335CFF8A);
        }
        if (el >= MapChipItem.PRE && !done) {                                                     // 훑는 선
            int sy = my + (int) ((time * 3) % MAP);
            g.fill(mx, sy, mx + MAP, sy + 1, 0x667CFFB0);
        }
        if (done && ((int) (time / 6)) % 2 == 0) g.drawString(f, "N", mx + MAP / 2 - 2, my + 2, 0xFFFFFFFF, true);

        // ---- 오른쪽: 상태
        int tx = mx + MAP + 8, tw = x + W - 6 - tx;
        Component name = Component.literal(c.ko()).withStyle(s -> s.withBold(true));
        if (el < 24) {
            boolean blink = ((int) (time / 5)) % 2 == 0;
            g.drawString(f, Component.translatable("hud.encroach.upload.connect"), tx, y + 6, blink ? CYAN : DIM, false);
            g.drawString(f, Component.translatable("hud.encroach.mapup.chip"), tx, y + 18, DIM, false);
            bar(g, tx, y + 34, tw, 0, false, time);
        } else if (el < MapChipItem.PRE) {
            g.drawString(f, Component.translatable("hud.encroach.mapup.recog"), tx, y + 6, CYAN, false);
            g.drawString(f, name, tx, y + 18, CYAN, false);
            g.drawString(f, c.en(), tx + f.width(name) + 4, y + 18, DIM, false);
            int span = (int) Math.round((c.r() * 1.15 + 300) * 2 / 100.0);
            g.drawString(f, Component.translatable("hud.encroach.mapup.span", span / 10.0), tx, y + 46, DIM, false);
            bar(g, tx, y + 34, tw, 0, false, time);
        } else if (!done) {
            g.drawString(f, Component.translatable("hud.encroach.mapup.title"), tx, y + 6, CYAN, false);
            String ps = (int) (up * 100) + "%";
            g.drawString(f, ps, x + W - 6 - f.width(ps), y + 6, CYAN, false);
            g.drawString(f, name, tx, y + 18, CYAN, false);
            bar(g, tx, y + 34, tw, up, false, time);
            g.drawString(f, Component.translatable("hud.encroach.mapup.tiles", Math.min(shown + 1, TILES * TILES), TILES * TILES), tx, y + 48, DIM, false);
            float total = 6F + c.pop() * 4F;                                                 // 그럴듯한 데이터 크기 (MB)
            float speed = total / (Math.max(1, dur - MapChipItem.PRE - MapChipItem.POST) / 20F) * (0.85F + 0.15F * Mth.sin(time * 0.6F) + 0.08F * Mth.sin(time * 2.1F));
            String sp = String.format("%.1fMB/s", speed);
            g.drawString(f, sp, x + W - 6 - f.width(sp), y + 48, DIM, false);
            String layer = Component.translatable("hud.encroach.mapup.layer." + Math.min(3, (int) (up * 4))).getString();
            g.drawString(f, layer, tx, y + 60, DIM, false);
            int left = (int) Math.ceil((dur - MapChipItem.POST - el) / 20F);
            g.drawString(f, Component.translatable("hud.encroach.upload.left", left), tx, y + 72, DIM, false);
            String size = String.format("%.1f / %.0f MB", total * up, total);
            g.drawString(f, size, x + W - 6 - f.width(size), y + 72, DIM, false);
            if (tex == null) g.drawString(f, Component.translatable("hud.encroach.mapup.render"), tx, y + 82, AMBER, false);
        } else {
            g.drawString(f, Component.translatable("hud.encroach.mapup.done"), tx, y + 6, GREEN, false);
            g.drawString(f, "100%", x + W - 6 - f.width("100%"), y + 6, GREEN, false);
            g.drawString(f, name, tx, y + 18, GREEN, false);
            bar(g, tx, y + 34, tw, 1, true, time);
            if (res != null) {
                int[] cnt = count(res);
                g.drawString(f, Component.translatable("hud.encroach.mapup.sum1", cnt[0], cnt[1], cnt[2]), tx, y + 48, CYAN, false);
                g.drawString(f, Component.translatable("hud.encroach.mapup.sum2", cnt[3], cnt[4]), tx, y + 60, CYAN, false);
            }
            g.drawString(f, Component.translatable("hud.encroach.mapup.open"), tx, y + 74, GREEN, false);
        }
        g.pose().popPose();
    }
    /** 병원 · 경찰 · 소방 / 주유소 · 편의점 */
    static int[] count(RegionMap.Result r) {
        int[] c = new int[5];
        for (int[] m : r.marks) switch (m[0]) {
            case RegionMap.HOSPITAL -> c[0]++; case RegionMap.POLICE, RegionMap.POLICE_BOX -> c[1]++; case RegionMap.FIRE -> c[2]++;
            case RegionMap.GAS -> c[3]++; case RegionMap.STORE -> c[4]++; default -> {}
        }
        return c;
    }
    private static void bar(GuiGraphics g, int bx, int by, int bw, float k, boolean done, float time) {
        int bh = 8;
        g.fill(bx, by, bx + bw, by + bh, BAR_BG);
        int fill = (int) (bw * k);
        int col = done ? GREEN : CYAN;
        for (int i = 0; i < fill; i += 4) g.fill(bx + i, by + 1, bx + Math.min(fill, i + 3), by + bh - 1, col);
        if (!done && k > 0 && k < 1 && ((int) (time / 2)) % 2 == 0) g.fill(bx + fill, by, bx + Math.min(bw, fill + 2), by + bh, 0xFFFFFFFF);
        g.renderOutline(bx - 1, by - 1, bw + 2, bh + 2, done ? GREEN : DIM);
    }

    public static void toast(ItemStack chip) { Minecraft.getInstance().getToasts().addToast(new Done(chip)); }
    private static final class Done implements Toast {
        private final ItemStack chip;
        private Done(ItemStack chip) { this.chip = chip; }
        @Override public int width() { return 190; }
        @Override public int height() { return 36; }
        @Override
        public Visibility render(GuiGraphics g, ToastComponent tc, long ms) {
            Font f = tc.getMinecraft().font;
            MapChipItem.MapChip c = MapChipItem.data(chip);
            g.fill(0, 0, width(), height(), 0xF0081418);
            g.renderOutline(0, 0, width(), height(), GREEN);
            float flash = Mth.clamp(1 - ms / 400F, 0, 1);
            if (flash > 0) g.fill(1, 1, width() - 1, height() - 1, ((int) (flash * 0x60) << 24) | 0x7CFFB0);
            g.renderFakeItem(chip, 6, 10);
            g.drawString(f, Component.translatable("toast.encroach.mapup.title"), 28, 4, GREEN, false);
            if (c != null) g.drawString(f, Component.literal(c.ko() + "  ").append(Component.literal(c.en()).withStyle(s -> s.withColor(0x3A98AC))), 28, 14, CYAN, false);
            g.drawString(f, Component.translatable("toast.encroach.mapup.body"), 28, 24, DIM, false);
            return ms >= 5000L ? Visibility.HIDE : Visibility.SHOW;
        }
    }
}
