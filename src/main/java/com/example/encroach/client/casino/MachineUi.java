package com.example.encroach.client.casino;

import java.util.Map;
import java.util.function.Consumer;

/**
 * ㈜임도혁 룰렛 머신 화면 내용 (단말기와 따로). 설계 크기 456×300.
 * 감염 사태 전 카지노에서 뜯어 온 머신: 칠이 벗겨진 붉은 래커 · 녹슨 놋쇠 테 · 몇 개는 나간 전구 · 닳은 초록 펠트.
 * 배급표를 직접 걸고 배급표로 받음 (포인트 · 관리자 조작 없음).
 */
public class MachineUi extends Kit {
    public static final int MW = 456, MH = 300;
    // 화면이 매 프레임 넣는 머신 상태
    public Consumer<Map<String, Object>> sender = m -> {};
    public double tick; public long spinStart; public int result; public int[] hist = new int[0]; public boolean busy; public int spinTicks = 120;
    public N info = N.EMPTY;
    String opt = "red"; int bet = 1;
    N mySpin; double mySpinTick;
    String err = ""; long errUntil;
    boolean resultSounded = true;

    public void accept(N t, Gfx gfx) {
        this.g = gfx; info = t;
        if (t.has("err")) { err = gfx.tr("gui.encroach.casino.err." + t.s("err")); errUntil = ms + 3000; }
        if (t.has("spin")) { mySpin = t.c("spin"); mySpinTick = tick; resultSounded = false; }
    }

    public void render(Gfx gfx, int mouseX, int mouseY, long now) {
        begin(gfx, mouseX, mouseY, now);
        cabinet();
        marquee();
        double u = Math.min(1, (tick - spinStart) / spinTicks);
        boolean spinning = u < 1 && spinStart > 0;
        // ── 왼쪽: 휠 우물
        int wl = 12, wt = 42, ww = 180, wh = 182;
        g.fill(wl, wt, wl + ww, wt + wh, 0xFF0A0605);
        g.gradV(wl + 2, wt + 2, wl + ww - 2, wt + wh - 2, 0xFF3A2414, 0xFF1C100A);
        brass(wl, wt, ww, wh);
        int R = 82, wx = wl + ww / 2, wy = wt + wh / 2 + 2;
        double wa = RouletteAnim.wheel(spinStart > 0 ? u : 1);
        for (int k = 4; k >= 1; k--) g.fill(wx - R - k, wy - R + 6 - k, wx + R + k, wy + R - 6 + k, 0x20000000);
        g.push(); g.translate(wx, wy); g.rotate((float) wa); g.tex("wheel", -R, -R, R * 2, R * 2); g.pop();
        if (spinStart > 0) {
            double ba = RouletteAnim.ball(u, result), br = RouletteAnim.ballRadius(u) * R;
            g.tex("ball", (float) (wx + Math.cos(ba) * br) - 3.5F, (float) (wy + Math.sin(ba) * br) - 3.5F, 7, 7);
        }
        g.fill(wx - 2, wt + 2, wx + 3, wt + 4, AMB); g.fill(wx - 1, wt + 4, wx + 2, wt + 6, AMB);
        // 결과 띠 (내가 돌린 판이 끝나면)
        if (mySpin != null && !spinning && tick - mySpinTick < 200 && tick >= spinStart + spinTicks) {
            long pay = mySpin.l("pay"); int n = mySpin.i("n");
            String msg = pay > 0 ? tr("m.win", n, pay) : tr("r.lose", n);
            int bw = Math.min(ww - 12, w(msg) + 16);
            g.fill(wx - bw / 2, wy - 10, wx + bw / 2, wy + 10, EDGE); g.fill(wx - bw / 2 + 1, wy - 9, wx + bw / 2 - 1, wy + 9, 0xF0141008);
            g.outline(wx - bw / 2, wy - 10, bw, 20, pay > 0 ? AMB : RUST);
            ts(fit(msg, bw - 8), wx - Math.min(w(msg), bw - 8) / 2, wy - 3, pay > 0 ? AMB : PAPER);
            if (!resultSounded) { resultSounded = true; g.sound(pay > 0 ? "win" : "lose", pay > 0 ? 1.2F : 0.6F); }
        }
        // 최근 결과 (휠 아래 2줄)
        int hy = wt + wh + 6;
        t(tr("recent"), wl + 2, hy, 0xFFD8C8A0);
        int[][] hc = cols(wl, ww, 6, 3);
        for (int i = 0; i < Math.min(12, hist.length); i++) {
            int n = hist[i], cx = hc[0][i % 6], cy = hy + 11 + (i / 6) * 16, cw = hc[1][i % 6];
            g.fill(cx, cy, cx + cw, cy + 13, EDGE); g.fill(cx + 1, cy + 1, cx + cw - 1, cy + 12, rcol(n));
            if (i == 0) g.outline(cx, cy, cw, 13, AMB);
            String l = String.valueOf(n); t(l, cx + (cw - w(l)) / 2, cy + 3, PAPER);
        }
        // ── 오른쪽: 펠트 베팅판
        int bx = wl + ww + 10, bw = MW - 12 - bx, ft = wt;
        int zw = 16, cw = (bw - 8 - zw - 2) / 12, gw = zw + 2 + cw * 12, gx = bx + (bw - gw) / 2, gy = ft + 6, ch = 20;
        int fh = 6 + ch * 3 + 2 + 16 + 2 + 16 + 6;
        g.fill(bx, ft, bx + bw, ft + fh, 0xFF0A0605);
        g.gradV(bx + 2, ft + 2, bx + bw - 2, ft + fh - 2, 0xFF1F4A2A, 0xFF12301A);
        for (int k = 0; k < 40; k++) { int px = bx + 4 + (k * 53) % (bw - 8), py = ft + 4 + (k * 31) % (fh - 8); g.fill(px, py, px + 3, py + 2, 0x18000000); }   // 닳은 자국
        brass(bx, ft, bw, fh);
        cell(gx, gy, zw - 1, ch * 3 - 1, "0", R_GRN, "n0");
        for (int col = 0; col < 12; col++) for (int row = 0; row < 3; row++) {
            int n = col * 3 + (3 - row);
            cell(gx + zw + 2 + col * cw, gy + row * ch, cw - 1, ch - 1, String.valueOf(n), rcol(n), "n" + n);
        }
        int oy = gy + ch * 3 + 2, ox = gx + zw + 2, ow = cw * 12;
        String[] o1 = {"d1", "d2", "d3"};
        for (int i = 0; i < 3; i++) cell(ox + i * ow / 3, oy, ow / 3 - 1, 16, tr("opt." + o1[i]), 0, o1[i]);
        String[] o2 = {"low", "even", "red", "black", "odd", "high"};
        for (int i = 0; i < 6; i++) cell(ox + i * ow / 6, oy + 18, ow / 6 - 1, 16, tr("opt." + o2[i]), o2[i].equals("red") ? R_RED : o2[i].equals("black") ? R_BLK : 0, o2[i]);
        // ── 배급표 칩
        int cy0 = ft + fh + 8;
        int tickets = info.i("tickets"), min = Math.max(1, info.i("min")), max = Math.max(min, info.i("max"));
        bet = (int) clamp(bet, min, max);
        g.fill(bx, cy0, bx + bw, cy0 + 62, 0xFF0A0605); g.gradV(bx + 1, cy0 + 1, bx + bw - 1, cy0 + 61, 0xFF2A1A10, 0xFF180E08);
        ts(tr("m.bet", bet), bx + 8, cy0 + 6, PAPER);
        tr_(tr("m.have", tickets), bx + bw - 8, cy0 + 6, 0xFFD8C8A0);
        int[] vals = {1, 5, 10, 32, 64};
        int[] chipC = {0xFFD8D0B8, 0xFFA8301E, 0xFF3A5A8A, 0xFF3E7A40, 0xFF26241E};
        int[][] cc = cols(bx + 4, bw - 8, 7, 2);
        for (int i = 0; i < 7; i++) {
            int ccx = cc[0][i] + cc[1][i] / 2, ccy = cy0 + 36;
            if (i < 5) { final int v = vals[i]; chip(ccx, ccy, 11, String.valueOf(v), chipC[i], bet == v, () -> bet = v); }
            else { final int d = i == 5 ? 1 : -1; chip(ccx, ccy, 11, i == 5 ? "+1" : "-1", 0xFF6A4A1A, false, () -> bet = (int) clamp(bet + d, min, max)); }
        }
        // ── 선택 · 예상 당첨
        int sy = MH - 36, sh = 24;
        int iy = (cy0 + 62 + sy) / 2 - 9;
        g.fill(bx, iy, bx + bw, iy + 18, 0xFF0A0605); g.fill(bx + 1, iy + 1, bx + bw - 1, iy + 17, 0xFF1A100A);
        double mult = opt.startsWith("n") ? 36 : opt.startsWith("d") ? 3 : 2;
        int win = (int) Math.floor(bet * mult * info.i("odds") / 100.0);
        String nm = opt.startsWith("n") ? opt.substring(1) : tr("opt." + opt);
        t(tr("m.pick", nm, win), bx + 8, iy + 6, AMB);
        // ── 돌리기 손잡이
        boolean disabled = spinning || busy;
        boolean ov = !disabled && over(bx, sy, bw, sh);
        g.fill(bx, sy, bx + bw, sy + sh, EDGE);
        g.gradV(bx + 1, sy + 1, bx + bw - 1, sy + sh - 1, disabled ? 0xFF3A3428 : ov ? 0xFFF0C060 : 0xFFD49A3A, disabled ? 0xFF22201A : 0xFF8A5A1A);
        g.fill(bx + 1, sy + 1, bx + bw - 1, sy + 2, disabled ? 0xFF4A4436 : 0xFFF8DC98);
        for (int k = 0; k < 3; k++) { rivet(bx + 4, sy + 4 + k * 7); rivet(bx + bw - 6, sy + 4 + k * 7); }
        String sp = disabled ? tr("r.spinning") : tr("m.spin");
        g.text(sp, bx + bw / 2F - w(sp), sy + 5, disabled ? 0xFF8A7A5A : 0xFF2A1404, 2, false);
        if (!disabled) hit(bx, sy, bw, sh, () -> { g.sound("lever", 1.3F); sender.accept(new java.util.HashMap<>(Map.of("a", "machine", "o", opt, "amt", bet))); });
        if (ms < errUntil) {
            int ew = w(err) + 16, ex = bx + (bw - ew) / 2, ey = sy - 20;
            g.fill(ex, ey, ex + ew, ey + 16, EDGE); g.fill(ex + 1, ey + 1, ex + ew - 1, ey + 15, 0xF02A0C08); g.outline(ex, ey, ew, 16, RUST);
            ts(err, ex + 8, ey + 5, PAPER);
        }
    }

    /** 칠이 벗겨진 붉은 래커 캐비닛 + 녹슨 놋쇠 두 줄 테 */
    void cabinet() {
        g.tex("cabinet", 0, 0, MW, MH);
        for (int[] p : new int[][]{{6, 6}, {MW - 8, 6}, {6, MH - 8}, {MW - 8, MH - 8}}) rivet(p[0], p[1]);
    }
    /** 위 전광판: 전구 줄 (몇 개는 나가고 하나는 깜빡) · 로고 · ROULETTE */
    void marquee() {
        int x0 = 8, y0 = 6, w = MW - 16, h = 30;
        g.fill(x0, y0, x0 + w, y0 + h, 0xFF0A0605); g.fill(x0 + 1, y0 + 1, x0 + w - 1, y0 + h - 1, 0xFF14100A);
        long blink = ms / 260;
        int n = 0;
        for (int x = x0 + 6; x < x0 + w - 6; x += 8, n++) {
            for (int row = 0; row < 2; row++) {
                int k = n + row * 3;
                boolean dead = k % 11 == 4 || k % 17 == 9, flick = k % 13 == 6 && ((ms / 90) % 7 == 0);
                int c = dead ? 0xFF3A3020 : flick ? 0xFF5A4A30 : (k + blink) % 2 == 0 ? 0xFFF0D080 : 0xFFD06A40;
                int by = row == 0 ? y0 + 3 : y0 + h - 6;
                g.fill(x, by, x + 3, by + 3, c);
                if (!dead && !flick) g.fill(x + 1, by, x + 2, by + 1, 0x80FFFFFF);
            }
        }
        String ro = "ROULETTE";
        int gw = 18 + 4 + 52 + 10 + w(ro) * 2, gx = x0 + (w - gw) / 2;
        g.tex("logo_emblem", gx, y0 + 6, 18, 18);
        g.tex("logo_word", gx + 22, y0 + 8, 52, 15);
        g.text(ro, gx + 22 + 52 + 10, y0 + 8, AMB, 2, true);
    }
    void brass(int x, int y, int w, int h) { g.outline(x, y, w, h, 0xFF8A6A30); g.outline(x + 1, y + 1, w - 2, h - 2, 0xFF4A3618); }
    void cell(int x, int y, int w, int h, String label, int c, String o) {
        boolean sel = opt.equals(o), ov = over(x, y, w, h);
        if ((c >>> 24) != 0) g.fill(x, y, x + w, y + h, c);
        g.outline(x, y, w, h, sel ? AMB : 0xA0D8CCA8);
        if (ov) g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0x28FFFFFF);
        if (sel) { g.outline(x + 1, y + 1, w - 2, h - 2, AMB); g.fill(x + w - 5, y + 2, x + w - 2, y + 5, AMB); }
        String s = fit(label, w - 2);
        t(s, x + (w - w(s) + 1) / 2, mid(y, h), sel ? AMB : PAPER);
        hit(x, y, w, h, () -> { beep(); opt = o; });
    }
    /** 채운 원 (픽셀) */
    void disc(int x, int y, int r, int c) { for (int dy = -r; dy < r; dy++) { int h = half(r, dy); g.fill(x - h, y + dy, x + h, y + dy + 1, c); } }
    /** 고리 (바깥 반지름 r, 두께 t) — 줄마다 바깥·안쪽 경계 사이를 채워 끊김 없음 */
    void ring(int x, int y, int r, int t, int c) {
        for (int dy = -r; dy < r; dy++) {
            int ho = half(r, dy), hi = Math.abs(dy + 0.5) < r - t ? half(r - t, dy) : 0;
            g.fill(x - ho, y + dy, x - hi, y + dy + 1, c); g.fill(x + hi, y + dy, x + ho, y + dy + 1, c);
        }
    }
    static int half(int r, int dy) { double v = r * r - (dy + 0.5) * (dy + 0.5); return v <= 0 ? 0 : (int) Math.round(Math.sqrt(v)); }
    /** 칩: 바탕 원 + 테두리 눈금 6개 + 안쪽 원 + 숫자. 고르면 호박색 고리, 올리면 흰 고리 */
    void chip(int x, int y, int r, String label, int c, boolean sel, Runnable run) {
        boolean ov = over(x - r, y - r, r * 2, r * 2);
        disc(x, y + 1, r, 0x80000000);                                                    // 그림자
        disc(x, y, r, c);
        ring(x, y, r, 1, 0xFF0A0605);
        for (int k = 0; k < 6; k++) { double a = k * Math.PI / 3 + Math.PI / 6; int px = x + (int) Math.round(Math.cos(a) * (r - 3)), py = y + (int) Math.round(Math.sin(a) * (r - 3)); g.fill(px - 1, py - 1, px + 1, py + 1, 0xE0F0E8D0); }
        boolean light = (c & 0xFFFFFF) == 0xD8D0B8;
        disc(x, y, r - 5, light ? 0xFFC0B898 : (c & 0xFF000000) | ((c & 0xFEFEFE) >> 1) + 0x101010);
        if (sel || ov) ring(x, y, r + 2, 2, sel ? AMB : PAPER);
        g.text(label, x - w(label) / 2, y - 3, light ? 0xFF1A1712 : PAPER, 1, !light);
        hit(x - r, y - r, r * 2, r * 2, () -> { beep(); run.run(); });
    }
}
