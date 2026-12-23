package com.example.encroach.client.gui;

import com.example.encroach.effect.ModEffects;
import com.example.encroach.network.GaugePayloads;
import com.example.encroach.world.city.MapTiles;
import com.example.encroach.client.MapView;
import com.example.encroach.client.RegionMapTex;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * 잠식 측정기 전용 단말기 화면 (텍스처 없이 직접 그림). 단말기 본체(올리브 케이스·고무 모서리·경고 줄무늬·안테나 LED) 안의 녹색 CRT.
 * 화면은 고정 크기·고정 위치 (1920×1080 기준 비율, EconScreens.Panel).
 *  [F1] 잠식 현황 : 단계(8칸 막대), 점수·다음 단계 진행, 점수 고정, 경과 일수 + 반경 48칸 감염 반응 레이더(쓸고 지나가면 깜빡이는 점)
 *  [F2] 생체 정보 : 체력·허기·방어·산소, 균사 침투 단계(위험 경고), 접종, 좌표·바이옴·차원·시각·날씨, 걸린 효과
 *  [F3] 지역 지도 : 확보한 지역 지도만 열람. 하나도 없으면 잠금 화면
 *  [F4] 진영 정보 : 국가 방역 당국 / 민간인 / 아르케 격리대응단 / 균사 감염체 — 문양(64px 텍스처), 나와의 관계, 주변 인원, 간단한 설명
 * 열려 있는 동안 2초마다 서버에 새 정보 요청 (지도는 처음 열 때 한 번만 받음). 키: F1~F4 / 1~4 / ←→, 목록은 ↑↓ 또는 클릭
 */
public final class GaugeScreen extends EconScreens.Panel {
    private static final int W = 380, H = 250;
    static final int GREEN = 0xFF5CFF8A, DIM = 0xFF2F9A52, DARK = 0xFF0F3A1E, BG = 0xFF051209, AMBER = 0xFFFFC040, RED = 0xFFFF5040;
    private CompoundTag data = new CompoundTag(), maps = new CompoundTag();
    private final List<String> mapIds = new ArrayList<>();
    private int tab, opened, selMap, selFaction;
    private double hoverX = -1, hoverY = -1;
    /** [F3] 지도 보기: 가운데 세계 좌표 · 패널 한 칸 = vmpp 미터 · 내 위치 따라가기 · 넓게 보기 · 끌기 */
    private double vcx, vcz, vmpp = 40;
    private boolean viewInit, follow = true, wide, dragging;
    private double dragDist;
    private static final int TABS = 4, TAB_W = 86, TAB_STEP = 91;

    public static void receive(GaugePayloads.Data p) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof GaugeScreen g) g.load(p.data());
        else if (p.open()) mc.setScreen(new GaugeScreen(p.data()));
    }

    GaugeScreen(CompoundTag d) { super(Component.translatable("item.encroach.gauge")); load(d); }

    void load(CompoundTag d) {
        data = d;
        if (d.contains("Maps")) {
            maps = d.getCompound("Maps");
            mapIds.clear(); mapIds.addAll(maps.getAllKeys()); mapIds.sort(String::compareTo);
            selMap = Mth.clamp(selMap, 0, Math.max(0, mapIds.size() - 1));
        }
        if (d.contains("OpenTab")) {                                                       // 지역 지도 칩 업로드 직후: [F3] 그 지도로
            tab = d.getInt("OpenTab");
            int i = mapIds.indexOf(d.getString("OpenMap"));
            if (i >= 0) { selMap = i; focusMap(i); }
        }
    }

    @Override int[] box() { return new int[]{-16, -26, W + 16, H + 32}; }
    @Override float[] frac() { return new float[]{0.62F, 0.86F}; }
    @Override protected void init() { layout(); }

    @Override
    public void tick() {
        opened++;
        if (opened % 40 == 0) PacketDistributor.sendToServer(new GaugePayloads.Refresh(0));
    }

    private void setTab(int t) {
        if (t == tab) return;
        tab = (t + TABS) % TABS;
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.6F, 0.25F));
    }

    @Override
    public boolean keyPressed(int key, int sc, int mod) {
        if (key == 290 || key == 49) { setTab(0); return true; }                      // F1 / 1
        if (key == 291 || key == 50) { setTab(1); return true; }                      // F2 / 2
        if (key == 292 || key == 51) { setTab(2); return true; }                      // F3 / 3
        if (key == 293 || key == 52) { setTab(3); return true; }                      // F4 / 4
        if (key == 263) { setTab(tab - 1); return true; }                             // ←
        if (key == 262) { setTab(tab + 1); return true; }                             // →
        if (tab == 2 && !mapIds.isEmpty() && (key == 265 || key == 264)) {             // ↑ ↓
            selMap = Mth.clamp(selMap + (key == 264 ? 1 : -1), 0, mapIds.size() - 1); focusMap(selMap); return true;
        }
        if (tab == 2 && (key == 61 || key == 334)) { zoomAt(1 / 1.5, mapCX(), mapCY()); return true; }   // + : 확대
        if (tab == 2 && (key == 45 || key == 333)) { zoomAt(1.5, mapCX(), mapCY()); return true; }       // - : 축소
        if (tab == 2 && key == 67) { follow = true; return true; }                                     // C : 내 위치로
        if (tab == 2 && key == 77) { wide = !wide; return true; }                                      // M : 넓게 보기
        if (tab == 2 && key == 87) { vmpp = maxMpp(); vcx = (MapTiles.X0 + MapTiles.X1) / 2.0; vcz = (MapTiles.Z0 + MapTiles.Z1) / 2.0; follow = false; return true; }   // W : 세계 전체
        if (tab == 3 && (key == 265 || key == 264)) {
            selFaction = Mth.clamp(selFaction + (key == 264 ? 1 : -1), 0, FACTIONS.length - 1); return true;
        }
        return super.keyPressed(key, sc, mod);
    }

    @Override
    public boolean mouseClicked(double rmx, double rmy, int btn) {
        double mx = lx(rmx), my = ly(rmy);
        if (my >= 6 && my < 20) for (int t = 0; t < TABS; t++) if (mx >= 8 + t * TAB_STEP && mx < 8 + t * TAB_STEP + TAB_W) { setTab(t); return true; }
        if (tab == 3) for (int i = 0; i < FACTIONS.length; i++) {
            int y = 44 + i * 44;
            if (mx >= 10 && mx < 140 && my >= y && my < y + 40) { selFaction = i; return true; }
        }
        if (bodyTab()) { if (body.click(mx, my)) return true; }
        else if (tab == 1 && mx >= MED_X && mx < MED_X + MED_W && my >= MED_Y && my < MED_Y + 13) {           // 생체 정보 → 의료 단말기 화면
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.4F, 0.3F));
            PacketDistributor.sendToServer(new com.example.encroach.network.MedPayloads.Refresh(1));
            return true;
        }
        if (tab == 2) {
            int[] r = mapRect();
            if (mx >= r[0] + r[2] - 12 && mx < r[0] + r[2] && my >= r[1] + r[3] + 2 && my < r[1] + r[3] + 12) { wide = !wide; return true; }   // <> 버튼
            if (mx >= r[0] && mx < r[0] + r[2] && my >= r[1] && my < r[1] + r[3]) { dragging = true; dragDist = 0; return true; }
            if (!wide) for (int i = 0; i < Math.min(mapIds.size(), 12); i++) {
                int y = 46 + i * 15;
                if (mx >= 10 && mx < 150 && my >= y && my < y + 13) { selMap = i; focusMap(i); return true; }
            }
        }
        return super.mouseClicked(rmx, rmy, btn);
    }
    @Override
    public boolean mouseDragged(double rmx, double rmy, int btn, double dx, double dy) {
        if (dragging && tab == 2) {
            double k = vmpp / Math.max(0.01, panelScale());
            vcx -= dx * k; vcz -= dy * k; dragDist += Math.abs(dx) + Math.abs(dy);
            if (dragDist > 2) follow = false;
            clampView();
            return true;
        }
        return super.mouseDragged(rmx, rmy, btn, dx, dy);
    }
    @Override
    public boolean mouseReleased(double rmx, double rmy, int btn) {
        if (dragging) { dragging = false; return true; }
        return super.mouseReleased(rmx, rmy, btn);
    }

    @Override
    public boolean mouseScrolled(double rmx, double rmy, double sx, double sy) {
        double mx = lx(rmx), my = ly(rmy);
        int[] r = mapRect();
        if (tab == 2 && mx >= r[0] && mx < r[0] + r[2] && my >= r[1] && my < r[1] + r[3]) { zoomAt(sy > 0 ? 1 / 1.4 : 1.4, mx, my); return true; }
        return super.mouseScrolled(rmx, rmy, sx, sy);
    }

    // ================================================================ 그리기
    @Override
    public void render(GuiGraphics g, int rmx, int rmy, float pt) {
        this.renderTransparentBackground(g);
        layout();
        hoverX = lx(rmx); hoverY = ly(rmy);
        begin(g);
        Font f = this.font;
        drawBody(g, f);                                                                  // 본체 + 화면 바탕
        // 탭
        String[] tabs = {"gauge.encroach.tab.status", "gauge.encroach.tab.vitals", "gauge.encroach.tab.map", "gauge.encroach.tab.faction"};
        for (int t = 0; t < TABS; t++) {
            int tx = 8 + t * TAB_STEP;
            Component lab = Component.translatable(tabs[t]);
            if (tab == t) { g.fill(tx, 6, tx + TAB_W, 19, GREEN); g.drawString(f, lab, tx + (TAB_W - f.width(lab)) / 2, 9, BG, false); }   // 밝은 칸 위 어두운 글씨는 그림자 없이 (그림자가 번져 글자가 깨져 보였음)
            else { EconScreens.frame(g, tx, 6, TAB_W, 13, DARK); g.drawCenteredString(f, lab, tx + TAB_W / 2, 9, DIM); }
        }
        g.fill(6, 23, W - 6, 24, DIM);
        switch (tab) {
            case 0 -> drawStatus(g, f, pt);
            case 1 -> drawVitals(g, f);
            case 2 -> drawMap(g, f);
            default -> drawFactions(g, f);
        }
        crt(g, 0, 0, W, H, opened);                                                     // CRT 효과
        end(g);
        if (bodyTab() && body.hover >= 0) g.renderComponentTooltip(f, BodyScreen.tip(body.hover), rmx, rmy);   // 부위 설명 ([H] 창과 같음)
    }

    /** 단말기 본체: 올리브 강화 플라스틱 케이스, 고무 모서리, 안테나 + 깜빡이는 LED, 아래 경고 줄무늬와 버튼, 각인 */
    private void drawBody(GuiGraphics g, Font f) { device(g, f, 0, 0, W, H, opened); }

    /** 잠식 측정기 본체를 화면 (x, y, w, h) 둘레에 그림 — 부위 상태 창[H] 도 같이 씀. 화면 밖으로 좌우 16 · 위 28(안테나) · 아래 32 */
    static void device(GuiGraphics g, Font f, int x, int y, int W, int H, int tick) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.fill(-16, -14, W + 16, H + 32, 0xFF2E3424);
        g.fill(-14, -12, W + 14, H + 30, 0xFF4E5A3A);
        g.fill(-12, -10, W + 12, -8, 0xFF66744C);                                       // 윗면 하이라이트
        g.fill(-4, -4, W + 4, H + 4, 0xFF1A1E14);                                       // 화면 테두리
        g.fill(-2, -2, W + 2, H + 2, 0xFF0A0C08);
        int[][] corners = {{-16, -14}, {W - 4, -14}, {-16, H + 12}, {W - 4, H + 12}};
        for (int[] c : corners) { g.fill(c[0], c[1], c[0] + 20, c[1] + 20, 0xFF16161A); g.fill(c[0] + 2, c[1] + 2, c[0] + 18, c[1] + 4, 0xFF2C2C32); }
        g.fill(W - 40, -26, W - 34, -14, 0xFF16161A);                                    // 안테나
        g.fill(W - 41, -28, W - 33, -24, (tick / 10) % 2 == 0 ? 0xFFFF3020 : 0xFF6A1410);
        for (int k = 24; k < W - 90; k += 1)                                             // 경고 줄무늬
            g.fill(k, H + 14, k + 1, H + 22, ((k + (k / 6)) / 6) % 2 == 0 ? 0xFFD6A828 : 0xFF1A1814);
        g.fill(W - 84, H + 12, W - 70, H + 24, 0xFFB02824);                               // 전원 버튼
        for (int i = 0; i < 3; i++) g.fill(W - 64 + i * 14, H + 14, W - 54 + i * 14, H + 22, 0xFF26262C);
        g.drawString(f, Component.translatable("gauge.encroach.model"), 6, H + 6, 0xFF2A3020, false);
        g.fill(0, 0, W, H, BG);                                                           // 녹색 CRT 바탕
        g.pose().popPose();
    }
    /** CRT 효과 (내용을 다 그린 뒤): 주사선, 굴러가는 밝은 띠, 가장자리 어둡게 */
    static void crt(GuiGraphics g, int x, int y, int W, int H, int tick) {
        for (int k = y; k < y + H; k += 3) g.fill(x, k, x + W, k + 1, 0x2A000000);
        int roll = (tick * 2) % (H + 40) - 20;
        g.fill(x, y + Math.max(0, roll), x + W, y + Mth.clamp(roll + 14, 0, H), 0x0C5CFF8A);
        for (int k = 0; k < 6; k++) {
            g.fill(x, y + k, x + W, y + k + 1, 0x22000000); g.fill(x, y + H - k - 1, x + W, y + H - k, 0x22000000);
            g.fill(x + k, y, x + k + 1, y + H, 0x22000000); g.fill(x + W - k - 1, y, x + W - k, y + H, 0x22000000);
        }
    }

    // ---------------------------------------------------------------- [F1] 잠식 현황 + 레이더
    private void drawStatus(GuiGraphics g, Font f, float pt) {
        int phase = data.getInt("Phase"), max = Math.max(1, data.getInt("MaxPhase"));
        long pts = data.getLong("Points"), next = data.getLong("Next");
        int sev = phase >= 6 ? RED : phase >= 3 ? AMBER : GREEN;
        g.drawString(f, Component.translatable("gauge.encroach.phase_label"), 12, 32, DIM, false);
        g.pose().pushPose();                                                             // 큰 단계 숫자
        g.pose().translate(14, 46, 0); g.pose().scale(4, 4, 1);
        g.drawString(f, String.valueOf(phase), 0, 0, sev, false);
        g.pose().popPose();
        g.drawString(f, "/ " + max, 48, 70, DIM, false);
        for (int i = 0; i < max; i++) {                                                  // 단계 막대
            int x = 12 + i * 20;
            if (i < phase) g.fill(x, 86, x + 17, 96, i >= 5 ? RED : i >= 2 ? AMBER : GREEN);
            else EconScreens.frame(g, x, 86, 17, 10, DARK);
        }
        g.drawString(f, Component.translatable("gauge.encroach.points", pts), 12, 104, GREEN, false);
        if (next < 0) g.drawString(f, Component.translatable("gauge.encroach.max_phase"), 12, 116, RED, false);
        else {
            g.drawString(f, Component.translatable("gauge.encroach.next", next), 12, 116, DIM, false);
            float p = Mth.clamp(next <= 0 ? 1 : pts / (float) next, 0, 1);
            EconScreens.frame(g, 12, 128, 156, 7, DIM);
            g.fill(13, 129, 13 + (int) (154 * p), 134, sev);
        }
        int lock = data.getInt("Lock");
        if (lock > 0 && (opened / 8) % 2 == 0) g.drawString(f, Component.translatable("gauge.encroach.locked", lock / 20), 12, 139, AMBER, false);
        g.drawString(f, Component.translatable("gauge.encroach.day", data.getLong("Day")), 12, 150, DIM, false);
        if (data.contains("District")) {
            int dg = data.getInt("Danger");
            int dc = dg >= 4 ? RED : dg >= 3 ? AMBER : GREEN;
            g.drawString(f, Component.translatable("gauge.encroach.district", Component.translatable("district.encroach." + data.getString("District")),
                    "★".repeat(dg) + "☆".repeat(5 - dg)), 12, 161, dc, false);
        }
        g.fill(10, 173, 172, 174, DARK);
        // 감염 반응 요약
        ListTag blips = data.getList("Blips", 10);
        double near = -1; String dir = "";
        LocalPlayer pl = Minecraft.getInstance().player;
        for (int i = 0; i < blips.size(); i++) {
            CompoundTag b = blips.getCompound(i);
            double d = Math.sqrt(b.getFloat("X") * b.getFloat("X") + b.getFloat("Z") * b.getFloat("Z"));
            if (near < 0 || d < near) { near = d; dir = compass(b.getFloat("X"), b.getFloat("Z")); }
        }
        int cnt = data.getInt("Count");
        g.drawString(f, Component.translatable("gauge.encroach.scan", 48), 12, 180, DIM, false);
        g.drawString(f, Component.translatable("gauge.encroach.count", cnt), 12, 194, cnt == 0 ? GREEN : cnt < 6 ? AMBER : RED, false);
        if (near >= 0) g.drawString(f, Component.translatable("gauge.encroach.nearest", (int) near, Component.translatable("gauge.encroach.dir." + dir)), 12, 208, near < 12 ? RED : AMBER, false);
        else g.drawString(f, Component.translatable("gauge.encroach.clear"), 12, 208, GREEN, false);
        String cur = (opened / 8) % 2 == 0 ? "_" : " ";
        g.drawString(f, "> " + Component.translatable("gauge.encroach.hint").getString() + cur, 12, H - 14, DIM, false);
        // 레이더
        int cx = 278, cy = 134, R = 92;
        g.fill(cx - R - 4, 28, cx + R + 4, H - 4, 0xFF030A05);
        ring(g, cx, cy, R, DIM); ring(g, cx, cy, R * 2 / 3, DARK); ring(g, cx, cy, R / 3, DARK);
        g.fill(cx - R, cy, cx + R, cy + 1, DARK); g.fill(cx, cy - R, cx + 1, cy + R, DARK);
        double sweep = ((opened + pt) * 0.07) % (Math.PI * 2);
        for (int k = 0; k < 18; k++) {                                                   // 쓸고 지나가는 빛줄기 (꼬리가 흐려짐)
            double a = sweep - k * 0.03;
            int col = (Math.max(0, 0x70 - k * 6) << 24) | 0x5CFF8A;
            line(g, cx, cy, cx + (int) (Math.cos(a) * R), cy + (int) (Math.sin(a) * R), col);
        }
        if (pl != null) {
            float yaw = pl.getYRot() * Mth.DEG_TO_RAD;
            double fx = -Mth.sin(yaw), fz = Mth.cos(yaw), rx = -Mth.cos(yaw), rz = -Mth.sin(yaw);
            for (int i = 0; i < blips.size(); i++) {
                CompoundTag b = blips.getCompound(i);
                double dx = b.getFloat("X"), dz = b.getFloat("Z");
                double sx = (dx * rx + dz * rz) / 48.0 * R, sy = -(dx * fx + dz * fz) / 48.0 * R;
                if (sx * sx + sy * sy > R * R) continue;
                double ang = Math.atan2(sy, sx); if (ang < 0) ang += Math.PI * 2;
                double since = (sweep - ang + Math.PI * 2) % (Math.PI * 2);                // 빛줄기가 지나간 뒤 흐려짐
                int alpha = (int) (255 * Math.max(0.15, 1 - since / (Math.PI * 1.6)));
                if (data.getBoolean("Static")) {                                             // 나흐체러 근처: 표시가 1~2초씩 끊기고 튐
                    long seg = (opened + i * 13) / 30;
                    if ((seg * 2654435761L >>> 7) % 3 == 0) continue;
                    sx += ((opened * 31 + i * 17) % 7 - 3) * 1.5; sy += ((opened * 17 + i * 31) % 7 - 3) * 1.5;
                }
                boolean big = b.getBoolean("Big");
                int sz = big ? 3 : 2, col = (alpha << 24) | (big ? 0xFF5040 : 0xFFC040);
                int px = cx + (int) sx, py = cy + (int) sy;
                g.fill(px - sz, py - sz, px + sz, py + sz, col);
            }
        }
        if (data.getBoolean("Static") && (opened / 3) % 4 != 0)                              // 지직거리는 잡음 줄
            for (int k = 0; k < 6; k++) { int yy = cy - R + (int) (((opened * 37L + k * 53L) * 7919L) % (2L * R)); g.fill(cx - R, yy, cx + R, yy + 1, 0x405CFF8A); }
        g.fill(cx - 2, cy - 3, cx + 2, cy + 3, GREEN);                                    // 나 (위쪽이 바라보는 방향)
        g.fill(cx - 1, cy - 5, cx + 1, cy - 3, GREEN);
        g.drawString(f, "48m", cx + R - 18, cy + 3, DARK, false);
        g.drawString(f, Component.translatable("gauge.encroach.radar"), cx - R, 30, DIM, false);
    }

    private static String compass(double dx, double dz) {
        double a = Math.toDegrees(Math.atan2(dx, -dz));                                  // 0 = 북(-z), 시계 방향
        String[] d = {"n", "ne", "e", "se", "s", "sw", "w", "nw"};
        return d[(int) Math.floor(((a + 360 + 22.5) % 360) / 45)];
    }

    private static void ring(GuiGraphics g, int cx, int cy, int r, int col) {
        int n = Math.max(24, r * 3);
        for (int i = 0; i < n; i++) {
            double a = i * Math.PI * 2 / n;
            int x = cx + (int) Math.round(Math.cos(a) * r), y = cy + (int) Math.round(Math.sin(a) * r);
            g.fill(x, y, x + 1, y + 1, col);
        }
    }

    private static void line(GuiGraphics g, int x0, int y0, int x1, int y1, int col) {
        int n = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
        for (int i = 0; i <= n; i++) {
            int x = x0 + (x1 - x0) * i / Math.max(1, n), y = y0 + (y1 - y0) * i / Math.max(1, n);
            g.fill(x, y, x + 1, y + 1, col);
        }
    }

    // ---------------------------------------------------------------- [F2] 생체 정보
    private static final int MED_X = 188, MED_W = W - 10 - MED_X, MED_Y = H - 24;          // 오른쪽 칸 맨 아래 (효과 목록 밑)
    /** [F2] = [H] 부위 상태 창과 같은 화면 (스캐너 인체 · 부상 기록 · 생체 정보 · 의료 정밀 진단) — 본문을 측정기 화면 안에 그대로 그림 */
    private final BodyScreen body = new BodyScreen();
    { body.left = (W - BodyScreen.W) / 2; body.top = -3; }                              // 본문 y 26 ~ 240, x 18 ~ 362
    private boolean bodyTab() { return tab == 1 && com.example.encroach.client.BodyClient.has; }
    private void drawVitals(GuiGraphics g, Font f) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null) return;
        if (com.example.encroach.client.BodyClient.has) {
            body.hover = body.partAt(hoverX, hoverY);
            body.content(g, f, (int) Math.floor(hoverX), (int) Math.floor(hoverY));
            return;
        }
        boolean blink = (opened / 10) % 2 == 0;                                       // 의료 단말기 화면으로 가는 버튼
        g.fill(MED_X, MED_Y, MED_X + MED_W, MED_Y + 13, blink ? 0xFF1C3A26 : 0xFF14281C);
        EconScreens.frame(g, MED_X, MED_Y, MED_W, 13, GREEN);
        g.drawCenteredString(f, Component.translatable("gauge.encroach.open_med"), MED_X + MED_W / 2, MED_Y + 3, GREEN);
        g.drawString(f, Component.translatable("gauge.encroach.subject", p.getName().getString()), 12, 32, GREEN, false);
        int y = 48;
        boolean watch = com.example.encroach.item.MedTerminalItem.worn(p);              // 요구 #195: 생체 신호(체력 · 허기 · 정신력 · 방어력 · 균사 침투 · 상태 이상)는 의료용 스마트 워치를 찼을 때만
        if (!watch) noWatch(g, f, 10, 46, 172, H - 34);
        if (watch) oldVitals(g, f, p, y);                                              // 부위 피격을 끈 서버: 예전 체력 막대
        // 오른쪽: 위치·환경·효과
        int rx = 190;
        g.fill(182, 30, 183, H - 8, DARK);
        g.drawString(f, Component.translatable("gauge.encroach.pos", p.getBlockX(), p.getBlockY(), p.getBlockZ()), rx, 32, GREEN, false);
        var biome = p.level().getBiome(p.blockPosition()).unwrapKey();
        Component bn = biome.map(k -> (Component) Component.translatable("biome." + k.location().getNamespace() + "." + k.location().getPath())).orElse(Component.literal("?"));
        g.drawString(f, Component.translatable("gauge.encroach.biome", bn), rx, 46, DIM, false);
        g.drawString(f, Component.translatable("gauge.encroach.dim", p.level().dimension().location().getPath()), rx, 60, DIM, false);
        long t = (p.level().getDayTime() + 6000) % 24000;
        g.drawString(f, Component.translatable("gauge.encroach.clock", String.format("%02d:%02d", t / 1000, (t % 1000) * 60 / 1000),
                Component.translatable(p.level().isThundering() ? "gauge.encroach.weather.storm" : p.level().isRaining() ? "gauge.encroach.weather.rain" : "gauge.encroach.weather.clear")), rx, 74, DIM, false);
        g.fill(rx - 2, 88, W - 10, 89, DARK);
        if (!watch) { noWatch(g, f, rx - 2, 92, W - 10, H - 34); return; }
        g.drawString(f, Component.translatable("gauge.encroach.effects"), rx, 94, DIM, false);
        int ey = 108, n = 0;
        for (MobEffectInstance e : p.getActiveEffects()) {
            if (n++ >= 8) break;                                                    // 아래 의료 버튼과 겹치지 않게 8줄까지
            boolean bad = !e.getEffect().value().isBeneficial();
            Component name = e.getEffect().value().getDisplayName();
            String lv = e.getAmplifier() > 0 ? " " + (e.getAmplifier() + 1) : "";
            g.drawString(f, Component.empty().append(name).append(lv), rx, ey, bad ? AMBER : GREEN, false);
            g.drawString(f, e.isInfiniteDuration() ? "∞" : time(e.getDuration()), W - 46, ey, DIM, false);
            ey += 13;
        }
        if (n == 0) g.drawString(f, Component.translatable("gauge.encroach.effects_none"), rx, ey, DARK, false);
    }

    /** 부위 피격을 끈 서버: 예전 [F2] 막대 */
    private void oldVitals(GuiGraphics g, Font f, LocalPlayer p, int y) {
        y = bar(g, f, y, Component.translatable("gauge.encroach.health", String.format("%.1f", p.getHealth()), String.format("%.0f", p.getMaxHealth())),
                p.getHealth() / p.getMaxHealth(), p.getHealth() < p.getMaxHealth() * 0.3F ? RED : GREEN);
        y = bar(g, f, y, Component.translatable("gauge.encroach.food", p.getFoodData().getFoodLevel() * 5), p.getFoodData().getFoodLevel() / 20.0F,
                p.getFoodData().getFoodLevel() < 6 ? AMBER : GREEN);
        int st = com.example.encroach.client.SanityClient.tier();
        float sv = com.example.encroach.client.SanityClient.value();
        y = bar(g, f, y, Component.translatable("gauge.encroach.sanity", Math.round(sv), Component.translatable("sanity.encroach.tier." + st))
                        .append(Component.literal("  ♥ " + com.example.encroach.client.Vitals.bpm(p))), sv / 100F, st >= 3 ? RED : st >= 1 ? AMBER : GREEN);
        y = bar(g, f, y, Component.translatable("gauge.encroach.armor", (int) p.getAttributeValue(Attributes.ARMOR)), (float) p.getAttributeValue(Attributes.ARMOR) / 20.0F, DIM);
        g.fill(10, y + 2, 172, y + 3, DARK); y += 8;
        MobEffectInstance inf = p.getEffect(ModEffects.MYCELIUM);
        int infMax = data.getInt("InfMax"), lvl = inf == null ? -1 : inf.getAmplifier();
        g.drawString(f, Component.translatable("gauge.encroach.infection"), 12, y, DIM, false);
        for (int i = 0; i <= infMax; i++) {
            int x = 12 + i * 16;
            if (i <= lvl) g.fill(x, y + 12, x + 13, y + 20, i >= infMax ? RED : i >= infMax / 2 ? AMBER : GREEN);
            else EconScreens.frame(g, x, y + 12, 13, 8, DARK);
        }
        y += 26;
        if (lvl < 0) g.drawString(f, Component.translatable("gauge.encroach.infection_none"), 12, y, GREEN, false);
        else if (lvl >= infMax) { if ((opened / 6) % 2 == 0) g.drawString(f, Component.translatable("gauge.encroach.infection_terminal"), 12, y, RED, false); }
        else g.drawString(f, Component.translatable("gauge.encroach.infection_level", lvl + 1, time(inf.getDuration())), 12, y, AMBER, false);
    }

    /** 워치 없음: 잡음 낀 빈 칸 + 안내 (요구 #195) */
    private void noWatch(GuiGraphics g, Font f, int x0, int y0, int x1, int y1) {
        g.fill(x0, y0, x1, y1, 0xFF061109);
        for (int k = 0; k < 18; k++) {                                                    // 신호 없음 잡음
            int yy = y0 + 2 + (int) ((k * 37 + opened * 3) % Math.max(1, y1 - y0 - 4)), xx = x0 + 2 + (int) ((k * 53 + opened * 7) % Math.max(1, x1 - x0 - 30));
            g.fill(xx, yy, xx + 6 + (k * 13) % 22, yy + 1, 0xFF0F2A18);
        }
        EconScreens.frame(g, x0, y0, x1 - x0, y1 - y0, DARK);
        int cx = (x0 + x1) / 2, cy = (y0 + y1) / 2;
        int col = (opened / 10) % 2 == 0 ? AMBER : 0xFF8A6A20;
        g.fill(cx - 9, cy - 24, cx + 9, cy - 22, col); g.fill(cx - 9, cy - 8, cx + 9, cy - 6, col);       // 손목시계 모양
        g.fill(cx - 11, cy - 22, cx + 11, cy - 8, col); g.fill(cx - 8, cy - 19, cx + 8, cy - 11, 0xFF061109);
        g.fill(cx - 6, cy - 16, cx - 2, cy - 15, col); g.fill(cx - 2, cy - 18, cx - 1, cy - 12, col); g.fill(cx - 1, cy - 15, cx + 6, cy - 14, col);   // 심전도 선
        int ty = cy;
        for (String key : new String[]{"gauge.encroach.no_watch", "gauge.encroach.no_watch2"})
            for (var line : f.split(Component.translatable(key), x1 - x0 - 10)) { g.drawCenteredString(f, line, cx, ty, key.endsWith("2") ? DIM : AMBER); ty += 11; }
    }

    private int bar(GuiGraphics g, Font f, int y, Component label, float v, int col) {
        g.drawString(f, label, 12, y, DIM, false);
        EconScreens.frame(g, 12, y + 11, 160, 7, DARK);
        g.fill(13, y + 12, 13 + (int) (158 * Mth.clamp(v, 0, 1)), y + 17, col);
        return y + 24;
    }

    private static String time(int ticks) { int s = ticks / 20; return String.format("%d:%02d", s / 60, s % 60); }

    // ---------------------------------------------------------------- [F3] 지역 지도 (요구 #187 · #188)
    // 세계 전체(단계 0 그림)부터 필지가 보이는 거리까지 확대 · 끌어서 이동. 해석한 도시(지역 지도 칩을 올린 도시)만 시가지 · 이름 · 시설이 보임.
    /** 지도 사각형 {x, y, w, h} (패널 좌표) */
    private int[] mapRect() { return wide ? new int[]{8, 28, W - 14, H - 54} : new int[]{162, 28, W - 168, H - 54}; }
    private double mapCX() { int[] r = mapRect(); return r[0] + r[2] / 2.0; }
    private double mapCY() { int[] r = mapRect(); return r[1] + r[3] / 2.0; }
    private double maxMpp() { int[] r = mapRect(); return (MapTiles.X1 - (double) MapTiles.X0) / Math.min(r[2], r[3]) * 1.05; }
    private static final double MIN_MPP = 1.2;
    private void clampView() {
        vmpp = Mth.clamp(vmpp, MIN_MPP, maxMpp());
        vcx = Mth.clamp(vcx, MapTiles.X0, MapTiles.X1); vcz = Mth.clamp(vcz, MapTiles.Z0, MapTiles.Z1);
    }
    /** 패널 점 (px, py) 아래 세계 점을 고정한 채 배율 바꿈 */
    private void zoomAt(double k, double px, double py) {
        double wx = vcx + (px - mapCX()) * vmpp, wz = vcz + (py - mapCY()) * vmpp;
        vmpp = Mth.clamp(vmpp * k, MIN_MPP, maxMpp());
        if (!follow) { vcx = wx - (px - mapCX()) * vmpp; vcz = wz - (py - mapCY()) * vmpp; }      // 따라가는 중이면 내 위치 중심으로 확대
        clampView();
    }
    /** 목록에서 고른 지도로 보기 옮김 */
    private void focusMap(int i) {
        if (i < 0 || i >= mapIds.size()) return;
        CompoundTag m = maps.getCompound(mapIds.get(i));
        int[] r = mapRect();
        vcx = m.getInt("CX"); vcz = m.getInt("CZ");
        vmpp = Math.max(MIN_MPP, 2.0 * Math.max(1, m.getInt("R")) / Math.min(r[2], r[3]));
        follow = false; viewInit = true;
        clampView();
    }

    /** 표시 색 · 이름 키 (RegionMap 종류 순서) */
    private static final int[] MK_COL = {0xFFFF4A4A, 0xFF4A8CFF, 0xFFFF9A30, 0xFFFFE070, 0xFFB8FF70, 0xFFE070FF, 0xFFFFC040, 0xFF70FFE6, 0xFFE8E8E8, 0xFFFFFFFF, 0xFFC8C860, 0xFFFFD84A, 0xFF70C8FF, 0xFFFFFFFF, 0xFFFFC040, 0xFF8AB4FF};
    private static final String[] MK_KEY = {"hospital", "police", "fire", "school", "market", "mall", "gas", "store", "church", "stadium", "factory", "hq", "port", "airport", "park", "police_box"};
    /** 표시가 보이기 시작하는 배율 (패널 한 칸 = 몇 m 이하): 주요 시설 → 생활 시설 → 나머지 */
    private static double tierMpp(int k) { return switch (k) { case 0, 1, 5, 9, 11, 13, 14 -> 90; case 2, 6, 7, 15, 3, 4 -> 30; default -> 12; }; }
    private static void glyph(GuiGraphics g, int k, int x, int y) {
        int c = MK_COL[k], w = 0xFFFFFFFF, d = 0xFF051209;
        g.fill(x - 3, y - 3, x + 4, y + 4, d);
        g.fill(x - 2, y - 2, x + 3, y + 3, c);
        switch (k) {
            case 0 -> { g.fill(x, y - 2, x + 1, y + 3, w); g.fill(x - 2, y, x + 3, y + 1, w); }
            case 1 -> g.fill(x, y, x + 1, y + 1, w);
            case 15 -> { g.fill(x - 3, y - 3, x + 4, y + 4, d); g.fill(x - 1, y - 1, x + 2, y + 2, c); }
            case 2 -> g.fill(x, y - 2, x + 1, y + 2, w);
            case 8 -> { g.fill(x, y - 2, x + 1, y + 3, d); g.fill(x - 1, y - 1, x + 2, y, d); }
            case 9 -> g.fill(x - 1, y - 1, x + 2, y + 2, d);
            case 6 -> g.fill(x - 2, y - 2, x + 3, y - 1, d);
            case 13 -> { g.fill(x - 2, y, x + 3, y + 1, d); g.fill(x, y - 2, x + 1, y + 3, d); }
            case 14 -> { g.fill(x - 2, y + 1, x + 3, y + 2, d); g.fill(x + 1, y - 2, x + 2, y + 1, d); }
            default -> {}
        }
    }

    private void drawMap(GuiGraphics g, Font f) {
        int[] r = mapRect();
        int rx = r[0], ry = r[1], rw = r[2], rh = r[3];
        LocalPlayer p = Minecraft.getInstance().player;
        boolean ow = p != null && p.level().dimension() == net.minecraft.world.level.Level.OVERWORLD;
        // 해석한 도시
        java.util.Set<Integer> known = new java.util.HashSet<>();
        for (String id : mapIds) { CompoundTag m = maps.getCompound(id); if (m.contains("City")) known.add(m.getInt("City")); }
        MapView.setKnown(known);
        if (!viewInit) {                                                                    // 처음: 내 위치 · 도시 크기 배율
            viewInit = true; follow = ow; vmpp = 45;
            if (p != null && ow) { vcx = p.getX(); vcz = p.getZ(); } else { vcx = (MapTiles.X0 + MapTiles.X1) / 2.0; vcz = (MapTiles.Z0 + MapTiles.Z1) / 2.0; vmpp = maxMpp(); }
        }
        if (follow && p != null && ow) { vcx = p.getX(); vcz = p.getZ(); }
        clampView();
        if (!wide) {                                                                        // 왼쪽: 확보한 지도 목록
            g.drawString(f, Component.translatable("gauge.encroach.map_list", mapIds.size()), 12, 30, DIM, false);
            for (int i = 0; i < Math.min(mapIds.size(), 12); i++) {
                CompoundTag m = maps.getCompound(mapIds.get(i));
                int y = 46 + i * 15;
                String nm = m.getString("Name");
                if (i == selMap) { g.fill(10, y, 150, y + 13, GREEN); g.drawString(f, nm, 14, y + 3, BG, false); }
                else g.drawString(f, nm, 14, y + 3, DIM, false);
            }
            if (mapIds.isEmpty()) {
                int y = 50;
                for (String key : new String[]{"gauge.encroach.map_locked", "gauge.encroach.map_locked2", "gauge.encroach.map_locked3"})
                    for (var line : f.split(Component.translatable(key), 136)) { g.drawString(f, line, 12, y, key.endsWith("locked") ? AMBER : DIM, false); y += 11; }
            }
            g.fill(156, 30, 157, H - 8, DARK);
        }
        // 지도 그림
        double px = Minecraft.getInstance().getWindow().getGuiScale() * panelScale();
        int pend = MapView.draw(g, rx, ry, rw, rh, vcx, vcz, vmpp, px);
        double wx0 = vcx - rw / 2.0 * vmpp, wz0 = vcz - rh / 2.0 * vmpp;
        java.util.function.DoubleUnaryOperator SX = wx -> rx + (wx - wx0) / vmpp, SY = wz -> ry + (wz - wz0) / vmpp;
        // 옛 방식 지도(/encroach map scan): 64×64 색을 그 자리에
        for (String id : mapIds) {
            CompoundTag m = maps.getCompound(id);
            if (m.contains("City") || !m.contains("Px")) continue;
            int cx = m.getInt("CX"), cz = m.getInt("CZ"), rr = Math.max(1, m.getInt("R"));
            int[] pxs = m.getIntArray("Px");
            double cell = 2.0 * rr / 64 / vmpp;
            if (cell < 0.6) { int x0 = (int) SX.applyAsDouble(cx - rr), y0 = (int) SY.applyAsDouble(cz - rr), s2 = (int) (2 * rr / vmpp); if (x0 + s2 > rx && y0 + s2 > ry && x0 < rx + rw && y0 < ry + rh) EconScreens.frame(g, Math.max(rx, x0), Math.max(ry, y0), Math.max(1, Math.min(rx + rw, x0 + s2) - Math.max(rx, x0)), Math.max(1, Math.min(ry + rh, y0 + s2) - Math.max(ry, y0)), DIM); continue; }
            for (int j = 0; j < 64; j++) for (int i = 0; i < 64; i++) {
                int c = j * 64 + i < pxs.length ? pxs[j * 64 + i] : 0;
                if (c == 0) continue;
                double x = SX.applyAsDouble(cx - rr + i * 2.0 * rr / 64), y = SY.applyAsDouble(cz - rr + j * 2.0 * rr / 64);
                int x0 = (int) Math.max(rx, x), y0 = (int) Math.max(ry, y), x1 = (int) Math.min(rx + rw, x + cell + 0.5), y1 = (int) Math.min(ry + rh, y + cell + 0.5);
                if (x1 > x0 && y1 > y0) g.fill(x0, y0, x1, y1, c);
            }
        }
        // 해석한 도시: 시설 표시 + 이름
        int hk = -1; double hdist = 0;
        for (String id : mapIds) {
            CompoundTag m = maps.getCompound(id);
            if (!m.contains("City")) continue;
            int cid = m.getInt("City"), cx = m.getInt("CX"), cz = m.getInt("CZ"), rr = Math.max(1, m.getInt("R"));
            double sx = SX.applyAsDouble(cx), sy = SY.applyAsDouble(cz);
            boolean onScreen = sx + rr / vmpp > rx && sx - rr / vmpp < rx + rw && sy + rr / vmpp > ry && sy - rr / vmpp < ry + rh;
            if (onScreen && vmpp <= 90) {
                var res = RegionMapTex.result(cid);
                if (res != null) for (int[] mk : res.marks) {
                    double wx, wz;
                    if (mk.length > 3 && mk[3] == 1) continue;
                    wx = res.cx - res.r + (mk[1] + 0.5) * 2.0 * res.r / res.n; wz = res.cz - res.r + (mk[2] + 0.5) * 2.0 * res.r / res.n;
                    if (vmpp > tierMpp(mk[0])) continue;
                    double x = SX.applyAsDouble(wx), y = SY.applyAsDouble(wz);
                    if (x < rx + 3 || y < ry + 3 || x > rx + rw - 4 || y > ry + rh - 4) continue;
                    glyph(g, mk[0], (int) x, (int) y);
                    if (Math.abs(hoverX - x) <= 3.5 && Math.abs(hoverY - y) <= 3.5) hk = mk[0];
                }
            }
            if (sx > rx - 40 && sx < rx + rw + 40 && sy > ry - 10 && sy < ry + rh + 10) {     // 도시 이름 (도시를 고를 때 · 멀리 볼 때)
                String nm = m.getString("Name");
                int tw = f.width(nm), lx = (int) Mth.clamp(sx - tw / 2.0, rx + 2, rx + rw - 2 - tw), ly = (int) Mth.clamp(sy - (vmpp > 90 ? 12 : rr / vmpp + 12), ry + 2, ry + rh - 11);
                if (vmpp > 90) { g.fill((int) sx - 2, (int) sy - 2, (int) sx + 3, (int) sy + 3, 0xFF051209); g.fill((int) sx - 1, (int) sy - 1, (int) sx + 2, (int) sy + 2, GREEN); }
                if (sx > rx && sx < rx + rw && sy > ry && sy < ry + rh) { g.fill(lx - 2, ly - 1, lx + tw + 2, ly + 9, 0xB0051209); g.drawString(f, nm, lx, ly, GREEN, false); }
            }
        }
        // 내 위치 · 바라보는 방향 (화살표만), 지도 밖이면 가장자리 화살표
        if (p != null && ow) {
            double sx = SX.applyAsDouble(p.getX()), sy = SY.applyAsDouble(p.getZ());
            float yaw = p.getYRot() * Mth.DEG_TO_RAD;
            float dx = -Mth.sin(yaw), dz = Mth.cos(yaw);
            boolean in = sx >= rx && sy >= ry && sx < rx + rw && sy < ry + rh;
            if (in) {
                arrow(g, (float) sx, (float) sy, dx, dz, 6.5F, 0xFF051209);
                arrow(g, (float) sx, (float) sy, dx, dz, 5.0F, (opened / 6) % 2 == 0 ? 0xFFFFFFFF : 0xFFFFE070);
            } else {
                double ex = sx - mapCX(), ez = sy - mapCY(), L = Math.max(Math.abs(ex) / (rw / 2.0 - 7), Math.abs(ez) / (rh / 2.0 - 7));
                float ax = (float) (mapCX() + ex / L), az = (float) (mapCY() + ez / L), ll = (float) Math.hypot(ex, ez);
                arrow(g, ax, az, (float) (ex / ll), (float) (ez / ll), 5.0F, (opened / 6) % 2 == 0 ? 0xFFFFFFFF : 0x80FFFFFF);
            }
        }
        // 테두리 · 북 · 상태 줄
        EconScreens.frame(g, rx - 1, ry - 1, rw + 2, rh + 2, DIM);
        g.drawString(f, "N", rx + rw / 2 - 2, ry + 2, GREEN, true);
        if (pend > 0 && (opened / 4) % 2 == 0) g.drawString(f, Component.translatable("gauge.encroach.map_render"), rx + 4, ry + rh - 11, AMBER, true);
        // 축척 막대 (1 · 2 · 5 × 10ⁿ m)
        double want = 50 * vmpp, unit = Math.pow(10, Math.floor(Math.log10(want)));
        double len = want / unit >= 5 ? 5 * unit : want / unit >= 2 ? 2 * unit : unit;
        int bl = (int) (len / vmpp), bx = rx + rw - 6 - bl, by = ry + rh - 6;
        g.fill(bx, by, bx + bl, by + 2, GREEN); g.fill(bx, by - 3, bx + 1, by + 2, GREEN); g.fill(bx + bl - 1, by - 3, bx + bl, by + 2, GREEN);
        String ls = len >= 1000 ? (int) (len / 1000) + " km" : (int) len + " m";
        g.drawString(f, ls, bx + bl - f.width(ls), by - 11, GREEN, true);
        // 아래 두 줄: 마우스 아래 좌표 · 조작
        boolean hov = hoverX >= rx && hoverX < rx + rw && hoverY >= ry && hoverY < ry + rh;
        if (hov) {
            long wx = Math.round(wx0 + (hoverX - rx) * vmpp), wz = Math.round(wz0 + (hoverY - ry) * vmpp);
            g.drawString(f, Component.translatable("gauge.encroach.map_cursor", wx, wz), rx, ry + rh + 4, DIM, false);
        } else if (p != null) g.drawString(f, Component.translatable("gauge.encroach.map_cursor", p.getBlockX(), p.getBlockZ()), rx, ry + rh + 4, DIM, false);
        g.drawString(f, Component.translatable("gauge.encroach.map_keys"), rx, ry + rh + 14, DARK, false);
        g.drawString(f, wide ? "><" : "<>", rx + rw - 11, ry + rh + 4, GREEN, false);   // 넓게 보기 버튼
        if (hk >= 0) {
            Component tip = Component.translatable("gauge.encroach.mk." + MK_KEY[hk]);
            int tx = (int) hoverX + 6, ty = (int) hoverY - 12, tw = f.width(tip) + 6;
            g.pose().pushPose(); g.pose().translate(0, 0, 50);
            g.fill(tx, ty, tx + tw, ty + 11, 0xF0051209); EconScreens.frame(g, tx, ty, tw, 11, MK_COL[hk]);
            g.drawString(f, tip, tx + 3, ty + 2, MK_COL[hk], false);
            g.pose().popPose();
        }
    }
    /** 화살표 (끝 = 바라보는 쪽, 뒤쪽이 파인 모양) */
    private static void arrow(GuiGraphics g, float x, float y, float dx, float dz, float s, int col) {
        float nx = -dz, nz = dx;
        float tx = x + dx * s, ty = y + dz * s, lx = x - dx * s * 0.8F + nx * s * 0.75F, ly = y - dz * s * 0.8F + nz * s * 0.75F;
        float rx2 = x - dx * s * 0.8F - nx * s * 0.75F, ry2 = y - dz * s * 0.8F - nz * s * 0.75F, bx = x - dx * s * 0.25F, by = y - dz * s * 0.25F;
        MapView.tris(g, col, tx, ty, lx, ly, bx, by, tx, ty, bx, by, rx2, ry2);
    }

    // ---------------------------------------------------------------- [F4] 진영 정보
    /** 진영 키 — 문양은 textures/gui/faction/<키>.png (64×64, tools/gauge/emblems.py 로 그린 새 도안) */
    private static final String[] FACTIONS = {"state", "civil", "acr", "infected"};

    private static void emblem(GuiGraphics g, int i, int x, int y, int size) {
        net.minecraft.resources.ResourceLocation tex = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("encroach", "textures/gui/faction/" + FACTIONS[i] + ".png");
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        g.blit(tex, x, y, size, size, 0, 0, 64, 64, 64, 64);
        com.mojang.blaze3d.systems.RenderSystem.disableBlend();
    }

    /** 나와의 관계: 0 우호·중립(녹) / 1 경계(주황) / 2 적대(빨강) */
    private int relation(int i) {
        return switch (i) {
            case 0 -> data.getBoolean("Wanted") ? 2 : 0;
            case 1 -> data.getBoolean("Wanted") ? 1 : 0;
            default -> 2;
        };
    }

    private int nearby(int i) {
        return switch (i) {
            case 0 -> data.getInt("FState");
            case 1 -> data.getInt("FCiv");
            case 2 -> data.getInt("FAcr");
            default -> data.getInt("Count");
        };
    }

    private void drawFactions(GuiGraphics g, Font f) {
        g.drawString(f, Component.translatable("gauge.encroach.faction.list", FACTIONS.length), 12, 30, DIM, false);
        int[] relCol = {GREEN, AMBER, RED};
        for (int i = 0; i < FACTIONS.length; i++) {                                     // 왼쪽 목록
            int y = 44 + i * 44;
            boolean sel = i == selFaction;
            if (sel) { g.fill(10, y, 140, y + 40, 0xFF0E3A1E); EconScreens.frame(g, 10, y, 130, 40, GREEN); }
            else EconScreens.frame(g, 10, y, 130, 40, DARK);
            emblem(g, i, 13, y + 4, 32);
            String k = "gauge.encroach.faction." + FACTIONS[i];
            g.drawString(f, Component.translatable(k + ".short"), 50, y + 8, sel ? GREEN : DIM, false);
            int rel = relation(i);
            boolean blink = rel == 2 && i == 0 && (opened / 8) % 2 == 1;
            if (!blink) g.drawString(f, Component.translatable("gauge.encroach.faction.rel." + relKey(i, rel)), 50, y + 22, relCol[rel], false);
        }
        g.fill(148, 30, 149, H - 8, DARK);

        int i = selFaction, x = 156, y = 30;                                             // 오른쪽 상세
        String k = "gauge.encroach.faction." + FACTIONS[i];
        EconScreens.frame(g, x, y, 38, 38, DIM);
        emblem(g, i, x + 2, y + 2, 34);
        g.drawString(f, Component.translatable(k + ".name"), x + 46, y + 2, GREEN, false);
        g.drawString(f, Component.translatable(k + ".org"), x + 46, y + 14, DIM, false);
        int rel = relation(i);
        g.drawString(f, Component.translatable("gauge.encroach.faction.relation",
                Component.translatable("gauge.encroach.faction.rel." + relKey(i, rel))), x + 46, y + 26, relCol[rel], false);
        y += 44;
        int n = nearby(i);
        g.drawString(f, Component.translatable("gauge.encroach.faction.near", 48, n), x, y, n > 0 && rel == 2 ? AMBER : DIM, false);
        y += 12;
        g.fill(x, y, W - 10, y + 1, DARK);
        y += 5;
        int wrap = W - 12 - x;
        y = para(g, f, Component.translatable(k + ".desc"), x, y, wrap, GREEN) + 4;
        para(g, f, Component.translatable("gauge.encroach.faction.hostile", Component.translatable(k + ".hostile")), x, y, wrap, rel == 2 ? 0xFFC05040 : DIM);
        g.drawString(f, "> " + Component.translatable("gauge.encroach.hint").getString(), 12, H - 14, DIM, false);
    }

    private static String relKey(int i, int rel) {
        if (i == 0 && rel == 2) return "wanted";
        return rel == 0 ? (i == 1 ? "friendly" : "neutral") : rel == 1 ? "wary" : "hostile";
    }

    /** 폭에 맞춰 줄바꿈해 그리고 다음 줄 y 를 돌려줌 */
    private static int para(GuiGraphics g, Font f, Component c, int x, int y, int w, int col) {
        for (FormattedCharSequence line : f.split(c, w)) { g.drawString(f, line, x, y, col, false); y += 10; }
        return y;
    }
}
