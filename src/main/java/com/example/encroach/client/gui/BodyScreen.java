package com.example.encroach.client.gui;

import com.example.encroach.BodyConfig;
import com.example.encroach.body.BodyPart;
import com.example.encroach.client.BodyArt;
import com.example.encroach.client.BodyClient;
import com.example.encroach.effect.ModEffects;
import com.example.encroach.network.BodyPayloads;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 요구 #206 부위 상태 창 [H] (잠식 측정기 본체 · 녹색 CRT 화면 · 스캐너 · 부상 기록 패널): 큰 인체 실루엣(BodyArt) + 부위별 체력 막대(25% 눈금) · 상태 배지(심한 출혈 · 출혈 · 골절 · 마비 · 수술 흔적)
 * + 전체 체력 막대. 부위를 가리키면 효과 설명, 누르면 '치료할 부위'로 고름 (다시 누르면 자동).
 */
public final class BodyScreen extends Screen {
    static final int W = 364, H = 280;
    static final int GREEN = GaugeScreen.GREEN, DIM = GaugeScreen.DIM, DARK = GaugeScreen.DARK, BG = GaugeScreen.BG, AMBER = GaugeScreen.AMBER, RED = GaugeScreen.RED;
    /** 인체 한 칸 크기 — 3 에서 줄여 아래에 전체 체력 자리를 만듦 (창 크기 그대로) */
    static final float S = 2.75F;
    int left, top, hover = -1;
    double lastMx, lastMy;

    public BodyScreen() { super(Component.translatable("body.encroach.title")); }
    @Override public boolean isPauseScreen() { return false; }

    int bx() { return left + 16; }
    int by() { return top + 35; }
    int figX() { return bx() + 4; }
    /** 오른쪽 패널 */
    int cx0() { return left + 128; }
    int cx1() { return left + W - 10; }
    int cy0() { return by() - 6; }
    int cy1() { return by() + 208; }
    int rowY(int i) { return cy0() + 15 + i * 15; }
    /** 의료 정밀 진단 버튼 {x0, y0, x1, y1} */
    int[] medBtn() { return new int[]{cx0() + 6, cy1() - 17, cx1() - 6, cy1() - 4}; }

    int partAt(double mx, double my) {
        int p = BodyArt.pick(mx, my, figX(), by(), S);
        if (p >= 0) return p;
        for (int i = 0; i < BodyPart.N; i++) if (mx >= cx0() && mx < cx1() && my >= rowY(i) - 2 && my < rowY(i) + 13) return i;
        return -1;
    }

    @Override
    public boolean mouseClicked(double rmx, double rmy, int b) {
        fit();
        if (click(ux(rmx), uy(rmy))) return true;
        return super.mouseClicked(rmx, rmy, b);
    }
    @Override
    public boolean keyPressed(int key, int sc, int mod) {
        if (BodyClient.KEY.matches(key, sc) || key == GLFW.GLFW_KEY_ESCAPE) { onClose(); return true; }
        return super.keyPressed(key, sc, mod);
    }

    static boolean bit(int m, int i) { return ((m >> i) & 1) != 0; }

    /** 화면이 작으면 측정기 본체까지 들어가게 줄임 — 마우스 좌표도 같이 바꿈 */
    float scale = 1;
    double ux(double mx) { return (mx - width / 2.0) / scale + width / 2.0; }
    double uy(double my) { return (my - height / 2.0) / scale + height / 2.0; }
    void fit() {
        scale = Math.min(1F, Math.min((height - 6F) / (H + 42F), (width - 6F) / (W + 20F)));
        left = (width - W) / 2; top = (height - H) / 2 + 1;
    }

    @Override
    public void render(GuiGraphics g, int rmx, int rmy, float pt) {
        lastMx = rmx; lastMy = rmy;
        this.renderTransparentBackground(g);
        fit();
        int mx = (int) Math.floor(ux(rmx)), my = (int) Math.floor(uy(rmy));
        hover = partAt(mx, my);
        g.pose().pushPose();
        g.pose().translate(width / 2F, height / 2F, 0);
        g.pose().scale(scale, scale, 1);
        g.pose().translate(-width / 2F, -height / 2F, 0);
        draw(g);
        g.pose().popPose();
        if (hover >= 0 && BodyClient.has) g.renderComponentTooltip(this.font, tip(hover), rmx, rmy);
    }

    void draw(GuiGraphics g) {
        Font f = this.font;
        // ---- 틀: 잠식 측정기 본체 (올리브 케이스 · 고무 모서리 · 안테나 LED · 경고 줄무늬 · 버튼 · 각인) + 녹색 CRT 화면
        int sx0 = left + 6, sy0 = top + 6, sw = W - 12, sh = H - 18;
        int tick = (int) (System.currentTimeMillis() / 50);
        GaugeScreen.device(g, f, sx0, sy0, sw, sh, tick);
        long t = System.currentTimeMillis();
        int hy0 = top + 6, hy1 = top + 24;                                                       // 상태줄 (측정기 탭 줄 모양)
        g.fill(left + 6, hy0, left + W - 6, hy1, GaugeScreen.DARK);
        g.fill(left + 12, hy1, left + W - 12, hy1 + 1, GaugeScreen.DIM);
        g.fill(left + 12, hy0 + 4, left + 21, hy0 + 13, GaugeScreen.GREEN);                       // 의료 표시(녹색 바탕 십자)
        g.fill(left + 15, hy0 + 5, left + 18, hy0 + 12, GaugeScreen.BG);
        g.fill(left + 13, hy0 + 7, left + 20, hy0 + 10, GaugeScreen.BG);
        g.drawString(f, this.title, left + 25, hy0 + 5, GaugeScreen.GREEN, false);
        if (!BodyClient.has) { g.drawString(f, Component.translatable("body.encroach.no_data"), left + 10, top + 34, GaugeScreen.DIM, false); GaugeScreen.crt(g, sx0, sy0, sw, sh, tick); return; }
        // ---- 심전도 줄 (상태줄 제목 오른쪽 끝까지, 장식)
        int ex0 = left + 30 + f.width(this.title), ex1 = left + W - 14, ey = hy0 + 9;
        int prev = ey;
        for (int x = ex0; x < ex1; x++) {
            int ph = (int) (((x - ex0) + t / 12) % 50);
            int v = ph == 20 ? -2 : ph == 22 ? -7 : ph == 23 ? 5 : ph == 24 ? -1 : ph >= 30 && ph <= 34 ? -2 : 0;
            int yy = ey + v;
            int fade = Math.min(255, 60 + (int) (195 * (x - ex0) / (float) (ex1 - ex0)));
            g.fill(x, Math.min(prev, yy), x + 1, Math.max(prev, yy) + 1, (fade << 24) | 0x4CF08A);
            prev = yy;
        }
        content(g, f, (int) ux(lastMx), (int) uy(lastMy));
        // ---- 진통 · 안내
        var pl = Minecraft.getInstance().player;
        int hy = cy1() + 5;
        if (pl != null && pl.hasEffect(ModEffects.PAINLESS)) {
            var e = pl.getEffect(ModEffects.PAINLESS);
            Component pc = Component.translatable("body.encroach.painless_t", e == null ? 0 : e.getDuration() / 20);
            g.drawString(f, pc, left + W - 10 - f.width(pc), hy, 0xFF8AC8FF, false);
        }
        g.drawString(f, Component.translatable(BodyClient.selected >= 0 ? "body.encroach.hint_sel" : "body.encroach.hint_auto"), left + 10, hy, DIM, false);
        GaugeScreen.crt(g, sx0, sy0, sw, sh, tick);                                              // 측정기와 같은 CRT 효과
    }

    /** 부위 상태 본문 (스캐너 인체 + 전체 체력 + 부상 기록 · 생체 정보 · 의료 정밀 진단 버튼) — [H] 창과 측정기 [F2] 탭이 같이 씀. 차지하는 곳: x left+10 ~ left+354, y top+29 ~ top+243 */
    void content(GuiGraphics g, Font f, int mx, int my) {
        long t = System.currentTimeMillis();
        // ---- 스캐너 화면 + 인체(줄임) + 아래 전체 체력
        int sx1 = bx() + 102, sy1 = cy1();
        BodyArt.screen(g, bx() - 6, by() - 6, sx1, sy1);
        BodyArt.draw(g, figX(), by(), S, BodyClient.selected, hover);
        float sum = 0, max = 0;
        for (int i = 0; i < BodyPart.N; i++) { sum += Math.max(0, BodyClient.HP[i]); max += BodyClient.MAX[i]; }
        float tr = max <= 0 ? 0 : sum / max;
        int tc = tr >= 0.75F ? 0xFF49D08E : tr >= 0.5F ? 0xFFC8D84A : tr >= 0.25F ? 0xFFF0A030 : 0xFFFF3A2A;
        int ty = by() + Math.round(BodyArt.H * S) + 5;
        small(g, f, Component.translatable("body.encroach.total_label").getString(), bx(), ty + 1, DIM);
        String tot = String.valueOf(Math.round(sum));
        g.drawString(f, tot, bx() + 96 - f.width(tot), ty - 1, tc, false);
        for (int k = 0; k < 24; k++) {
            float seg = Math.max(0, Math.min(1, tr * 24 - k));
            g.fill(bx() + k * 4, ty + 8, bx() + k * 4 + 3, ty + 12, 0xFF0E2A22);
            if (seg > 0) g.fill(bx() + k * 4, ty + 8, bx() + k * 4 + Math.max(1, Math.round(3 * seg)), ty + 12, tc);
        }
        if ((t / 500) % 2 == 0) g.fill(bx() - 2, sy1 - 9, bx() + 2, sy1 - 5, 0xFFFF2218);              // 녹화 표시등
        small(g, f, Component.translatable("body.encroach.scan").getString(), bx() + 5, sy1 - 9.5F, BodyArt.SCR);
        // ---- 부상 기록 패널 (측정기 화면 스타일: 녹색 · 켜진 탭 모양 제목)
        int cx0 = cx0(), cy0 = cy0(), cx1 = cx1(), cy1 = cy1();
        EconScreens.frame(g, cx0 - 1, cy0 - 1, cx1 - cx0 + 2, cy1 - cy0 + 2, DARK);
        String card = Component.translatable("body.encroach.card").getString();
        int tw = Math.round(f.width(card) * 0.85F) + 10;
        g.fill(cx0, cy0, cx0 + tw, cy0 + 11, GREEN);
        var ps = g.pose(); ps.pushPose(); ps.translate(cx0 + 5, cy0 + 2, 0); ps.scale(0.85F, 0.85F, 1); g.drawString(f, card, 0, 0, BG, false); ps.popPose();
        g.fill(cx0 + tw, cy0 + 10, cx1, cy0 + 11, DIM);
        String live = "LIVE";
        if ((t / 600) % 2 == 0) g.fill(cx1 - 28, cy0 + 3, cx1 - 25, cy0 + 6, GREEN);
        small(g, f, live, cx1 - 22, cy0 + 2, DIM);
        for (int i = 0; i < BodyPart.N; i++) {
            int y = rowY(i);
            boolean sel = BodyClient.selected == i, hov = hover == i;
            if (sel) { g.fill(cx0 + 1, y - 2, cx1 - 1, y + 12, DARK); g.fill(cx0 + 1, y - 2, cx0 + 3, y + 12, GREEN); }
            else if (hov) g.fill(cx0 + 1, y - 2, cx1 - 1, y + 12, 0x205CFF8A);
            BodyPart p = BodyPart.ALL[i];
            boolean bl = BodyClient.blacked(i);
            float r = BodyClient.ratio(i);
            int col = bl ? RED : hcol(r);
            g.drawString(f, Component.translatable("body.encroach.part." + p.key()), cx0 + 6, y + 1, bl ? 0xFF3E6A4C : GREEN, false);
            seg10(g, cx0 + 44, y + 2, r, col, BodyClient.MAX[i] > 0 ? BodyClient.LOSS[i] / BodyClient.MAX[i] : 0);
            String hp = String.valueOf(bl ? 0 : Math.round(BodyClient.HP[i]));
            g.drawString(f, hp, cx0 + 150 - f.width(hp), y + 1, col, false);
            float tx = cx0 + 156;
            if (bl) tx = tag(g, f, tx, y + 2, "body.encroach.st.blacked", 0xFF4A6A55);
            if (bit(BodyClient.heavyBleed, i)) tx = tag(g, f, tx, y + 2, "body.encroach.st.heavy", (t / 300) % 2 == 0 ? RED : 0xFF8A2A20);
            else if (bit(BodyClient.lightBleed, i)) tx = tag(g, f, tx, y + 2, "body.encroach.st.light", RED);
            if (bit(BodyClient.fracture, i)) tx = tag(g, f, tx, y + 2, "body.encroach.st.fracture", AMBER);
            int bs = com.example.encroach.body.Bite.stageOf(BodyClient.bites, i);              // 물린 상처 (12/11)
            if (bs != 0) tx = tag(g, f, tx, y + 2, com.example.encroach.body.Bite.bandOf(BodyClient.bites, i) ? "body.encroach.st.bite_band" : "body.encroach.st.bite_" + bs,
                    bs == 1 ? RED : bs == 2 ? 0xFFB0503A : 0xFFC8A098);
            if (BodyClient.LOSS[i] > 0) tag(g, f, tx, y + 2, "body.encroach.st.surgery", 0xFF4A6A55);
        }
        // ---- 생체 정보 (측정기 [F2] 내용 — 의료용 스마트 워치를 찼을 때만)
        int y = rowY(BodyPart.N) + 1;
        g.fill(cx0 + 4, y, cx1 - 4, y + 1, DARK);
        y += 4;
        var pl = Minecraft.getInstance().player;
        boolean watch = pl != null && com.example.encroach.item.MedTerminalItem.worn(pl);
        int vy1 = medBtn()[1] - 3;
        if (pl == null || !watch) {
            int cy = (y + vy1) / 2 - 10;
            for (String key : new String[]{"gauge.encroach.no_watch", "gauge.encroach.no_watch2"})
                for (var line : f.split(Component.translatable(key), cx1 - cx0 - 12)) { g.drawCenteredString(f, line, (cx0 + cx1) / 2, cy, key.endsWith("2") ? DIM : ((t / 500) % 2 == 0 ? AMBER : 0xFF8A6A20)); cy += 10; }
        } else {
            small(g, f, Component.translatable("body.encroach.vitals").getString(), cx0 + 6, y, DIM);
            String bpm = "♥ " + com.example.encroach.client.Vitals.bpm(pl) + " bpm";
            small(g, f, bpm, cx1 - 6 - f.width(bpm) * 0.75F, y, GREEN);
            y += 9;
            int cw = (cx1 - cx0 - 18) / 2, c1 = cx0 + 6, c2 = c1 + cw + 6;
            float en = pl.getFoodData().getFoodLevel() * 5F;
            boolean hyOn = com.example.encroach.survival.Survival.clientHas && com.example.encroach.client.SurvivalClient.hydrationOn;
            float hy = hyOn ? com.example.encroach.survival.Survival.clientHydration / com.example.encroach.survival.Survival.clientHydrationMax * 100F : 100F;
            mini(g, f, c1, y, cw, "body.encroach.v.energy", Math.round(en) + " / 100", en / 100F, en < 30 ? AMBER : GREEN);
            if (hyOn) mini(g, f, c2, y, cw, "body.encroach.v.hydration", Math.round(hy) + " / 100", hy / 100F, hy < 30 ? AMBER : 0xFF60C0FF);
            y += 15;
            boolean stOn = com.example.encroach.survival.Survival.clientHas && com.example.encroach.client.SurvivalClient.staminaOn;
            float st = stOn ? com.example.encroach.survival.Survival.clientStamina / com.example.encroach.survival.Survival.clientStaminaMax : 1;
            if (stOn) mini(g, f, c1, y, cw, "body.encroach.v.stamina", Math.round(st * 100) + "%", st,
                    com.example.encroach.survival.Survival.clientExhausted ? RED : 0xFF2FC8C0);
            int stier = com.example.encroach.client.SanityClient.tier();
            float sv = com.example.encroach.client.SanityClient.value();
            String sanLabel = Component.translatable("body.encroach.v.sanity").getString() + " · " + Component.translatable("sanity.encroach.tier." + stier).getString();
            miniRaw(g, f, c2, y, cw, sanLabel, Math.round(sv) + " / 100", sv / 100F, stier >= 3 ? RED : stier >= 1 ? AMBER : GREEN);
            y += 15;
            int armor = (int) pl.getAttributeValue(Attributes.ARMOR);
            mini(g, f, c1, y, cw, "body.encroach.v.armor", String.valueOf(armor), armor / 20F, DIM);
            // 균사 침투 단계 칸
            MobEffectInstance inf = pl.getEffect(ModEffects.MYCELIUM);
            int infMax = Math.max(1, com.example.encroach.EncroachConfig.INFECTION_MAX_LEVEL.get() + 1), lvl = inf == null ? 0 : inf.getAmplifier() + 1;
            small(g, f, Component.translatable("gauge.encroach.infection").getString(), c2, y, DIM);
            String il = lvl + " / " + infMax;
            small(g, f, il, c2 + cw - f.width(il) * 0.75F, y, lvl == 0 ? GREEN : lvl >= infMax ? RED : AMBER);
            int segW = cw / infMax;
            for (int k = 0; k < infMax; k++) {
                int x0 = c2 + k * segW;
                if (k < lvl) g.fill(x0, y + 7, x0 + segW - 2, y + 11, k >= infMax - 1 ? RED : k >= infMax / 2 ? AMBER : GREEN);
                else EconScreens.frame(g, x0, y + 7, segW - 2, 4, DARK);
            }
            y += 15;
            // 걸린 효과 · 접종
            StringBuilder eff = new StringBuilder();
            int n = 0;
            for (MobEffectInstance e : pl.getActiveEffects()) {
                if (e.getEffect().value() == ModEffects.INOCULATED.get() || e.getEffect().value() == ModEffects.MYCELIUM.get()) continue;
                if (n++ >= 3) { eff.append(" …"); break; }
                if (eff.length() > 0) eff.append(" · ");
                eff.append(e.getEffect().value().getDisplayName().getString()).append(' ').append(time(e.getDuration()));
            }
            String es = Component.translatable("body.encroach.v.effects").getString() + "  " + (eff.length() == 0 ? "-" : eff);
            MobEffectInstance ino = pl.getEffect(ModEffects.INOCULATED);
            String is = ino == null ? "" : Component.translatable("body.encroach.v.inoculated", time(ino.getDuration())).getString();
            float maxEw = (cx1 - cx0 - 16 - f.width(is) * 0.75F) / 0.75F;
            small(g, f, f.plainSubstrByWidth(es, (int) maxEw), c1, y, DIM);
            if (!is.isEmpty()) small(g, f, is, c2 + cw - f.width(is) * 0.75F, y, 0xFF60C0FF);
        }
        // ---- 의료 정밀 진단 버튼 (측정기 [F2] 와 같은 모양)
        int[] mb = medBtn();
        boolean hb = mx >= mb[0] && mx < mb[2] && my >= mb[1] && my < mb[3];
        g.fill(mb[0], mb[1], mb[2], mb[3], hb ? 0xFF1C3A26 : 0xFF14281C);
        EconScreens.frame(g, mb[0], mb[1], mb[2] - mb[0], mb[3] - mb[1], GREEN);
        g.drawCenteredString(f, Component.translatable("gauge.encroach.open_med"), (mb[0] + mb[2]) / 2, mb[1] + 3, GREEN);
    }

    /** 클릭: 의료 정밀 진단 버튼 · 부위 고르기 (다시 누르면 자동) — 처리했으면 true */
    boolean click(double mx, double my) {
        int[] mb = medBtn();
        if (mx >= mb[0] && mx < mb[2] && my >= mb[1] && my < mb[3]) {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.4F, 0.3F));
            PacketDistributor.sendToServer(new com.example.encroach.network.MedPayloads.Refresh(1));
            return true;
        }
        int p = partAt(mx, my);
        if (p >= 0) {
            int v = BodyClient.selected == p ? -1 : p;
            BodyClient.selected = v;
            PacketDistributor.sendToServer(new BodyPayloads.Select(v));
            return true;
        }
        return false;
    }

    static int hcol(float r) { return r >= 0.75F ? GREEN : r >= 0.5F ? 0xFFC8F060 : r >= 0.25F ? AMBER : RED; }
    static String time(int ticks) { int s = ticks / 20; return String.format(Locale.ROOT, "%d:%02d", s / 60, s % 60); }
    /** 측정기 단계 칸 모양 10칸 막대 (빈 칸 = 어두운 테두리, 수술로 줄어든 칸 = 빗금) */
    static void seg10(GuiGraphics g, int x, int y, float r, int c, float loss) {
        r = Math.max(0, Math.min(1, r));
        int lossFrom = Math.round(10 - 10 * Math.max(0, Math.min(1, loss)));
        for (int k = 0; k < 10; k++) {
            int x0 = x + k * 8;
            if (k >= lossFrom) { for (int q = x0; q < x0 + 6; q += 2) g.fill(q, y, q + 1, y + 6, 0xFF2A4A34); continue; }
            float seg = Math.max(0, Math.min(1, r * 10 - k));
            if (seg > 0) g.fill(x0, y, x0 + Math.max(1, Math.round(6 * seg)), y + 6, c);
            else EconScreens.frame(g, x0, y, 6, 6, DARK);
        }
    }
    /** [상태] 글자 표시 — 다음 x */
    static float tag(GuiGraphics g, Font f, float x, int y, String key, int col) {
        String s = "[" + Component.translatable(key).getString() + "]";
        small(g, f, s, x, y, col);
        return x + f.width(s) * 0.75F + 3;
    }
    static void mini(GuiGraphics g, Font f, int x, int y, int w, String key, String val, float r, int col) {
        miniRaw(g, f, x, y, w, Component.translatable(key).getString(), val, r, col);
    }
    /** 이름 · 값 + 아래 가는 막대 */
    static void miniRaw(GuiGraphics g, Font f, int x, int y, int w, String label, String val, float r, int col) {
        small(g, f, label, x, y, DIM);
        small(g, f, val, x + w - f.width(val) * 0.75F, y, col);
        EconScreens.frame(g, x, y + 7, w, 4, DARK);
        g.fill(x + 1, y + 8, x + 1 + Math.round((w - 2) * Math.max(0, Math.min(1, r))), y + 10, col);
    }

    static void small(GuiGraphics g, Font f, String s, float x, float y, int c) {
        var ps = g.pose(); ps.pushPose(); ps.translate(x, y, 0); ps.scale(0.75F, 0.75F, 1);
        g.drawString(f, s, 0, 0, c, false);
        ps.popPose();
    }

    /** 부위 설명 (체력 · 0 이 되면 · 지금 상태의 효과 수치) */
    static List<Component> tip(int i) {
        List<Component> out = new ArrayList<>();
        BodyPart p = BodyPart.ALL[i];
        boolean bl = BodyClient.blacked(i);
        out.add(Component.translatable("body.encroach.part." + p.key()).withStyle(ChatFormatting.WHITE, ChatFormatting.BOLD)
                .append(Component.literal("  " + (bl ? 0 : Math.round(BodyClient.HP[i]))).withStyle(ChatFormatting.GRAY)));
        if (p.vital()) out.add(Component.translatable("body.encroach.tip.vital").withStyle(ChatFormatting.RED));
        else out.add(Component.translatable("body.encroach.tip.black", pct(p == BodyPart.STOMACH ? BodyConfig.SPREAD_STOMACH.get() : BodyConfig.SPREAD_LIMB.get())).withStyle(ChatFormatting.DARK_GRAY));
        if (bit(BodyClient.heavyBleed, i)) out.add(Component.translatable("body.encroach.tip.heavy", fmt(BodyConfig.HB_DRAIN.get())).withStyle(ChatFormatting.RED));
        else if (bit(BodyClient.lightBleed, i)) out.add(Component.translatable("body.encroach.tip.light", fmt(BodyConfig.LB_DRAIN.get())).withStyle(ChatFormatting.DARK_RED));
        boolean fr = bit(BodyClient.fracture, i);
        if (p.leg() && (bl || fr)) out.add(Component.translatable(bl ? "body.encroach.tip.leg_black" : "body.encroach.tip.leg_frac",
                pct(bl ? BodyConfig.LEG_BLACKED_SLOW.get() : BodyConfig.LEG_FRACTURE_SLOW.get()), pct(BodyConfig.LEG_JUMP.get())).withStyle(ChatFormatting.GOLD));
        if (p.arm() && (bl || fr)) out.add(Component.translatable("body.encroach.tip.arm", Component.translatable(bl ? "body.encroach.st.blacked" : "body.encroach.st.fracture"),
                pct(BodyConfig.ARM_ATTACK_SPEED.get()), pct(BodyConfig.ARM_MINING.get())).withStyle(ChatFormatting.GOLD));
        if (p == BodyPart.STOMACH && bl) out.add(Component.translatable("body.encroach.tip.stomach").withStyle(ChatFormatting.GOLD));
        int bs = com.example.encroach.body.Bite.stageOf(BodyClient.bites, i);
        if (bs != 0) {
            out.add(Component.translatable("body.encroach.tip.bite_" + bs, Math.max(1, Math.round(BodyClient.BITE_NEXT[i] / 1200F))).withStyle(bs == 3 ? ChatFormatting.GRAY : ChatFormatting.RED));
            out.add(Component.translatable(com.example.encroach.body.Bite.bandOf(BodyClient.bites, i) ? "body.encroach.tip.bite_banded" : bs < 3 ? "body.encroach.tip.bite_cover" : "body.encroach.tip.bite_seen").withStyle(ChatFormatting.DARK_GRAY));
        }
        if (BodyClient.LOSS[i] > 0) out.add(Component.translatable("body.encroach.tip.surgery", Math.round(BodyClient.LOSS[i]), fmt(BodyConfig.SURGERY_RECOVER.get())).withStyle(ChatFormatting.GRAY));
        out.add(Component.translatable(BodyClient.selected == i ? "body.encroach.tip.unselect" : "body.encroach.tip.select").withStyle(ChatFormatting.AQUA));
        return out;
    }
    static String pct(double v) { return Math.round(v * 100) + "%"; }
    static String fmt(double v) { return String.format(Locale.ROOT, "%.1f", v); }
}
