package com.example.encroach.client.casino;

import java.text.NumberFormat;
import java.util.*;

/**
 * 단말기 · 머신 화면 공용 부품: 색, 글자, 판, 버튼, 칸 나누기, 클릭 영역.
 * 모든 좌표는 '설계 픽셀'(정수). 화면 쪽이 정수 배율로 키워서 글자·선이 번지지 않음.
 * 시대 배경: 감염 사태 뒤 배급 사회 — 낡은 야전 단말기 (그을린 올리브 바탕 · 바랜 호박색 글자 · 녹 · 리벳).
 */
public abstract class Kit {
    // ── 색 (화면)
    public static final int SCR = 0xFF101209, PANEL = 0xFF1A1D14, PANEL_IN = 0xFF13150E, EDGE = 0xFF07080A,
            LINE = 0xFF363B29, HI = 0xFF2E3324, LO = 0xFF0B0C07,
            AMB = 0xFFE0A23C, AMB_D = 0xFF7A5218, PAPER = 0xFFE2DAC0, DIM = 0xFF928D74, FAINT = 0xFF5E5C4B,
            RUST = 0xFFC4553C, RUST_D = 0xFF5E2216, MOSS = 0xFFA3BC58, MOSS_D = 0xFF3B4720, TEAL = 0xFF8CC0AE,
            R_RED = 0xFF9C2C22, R_BLK = 0xFF1E1E19, R_GRN = 0xFF2F6A34;
    /** 버튼 모양 */
    public static final int NORMAL = 0, PRIMARY = 1, SELECTED = 2, DISABLED = 3, DANGER = 4;
    public static final int BH = 16, GAP = 4;

    protected Gfx g;
    protected int mx = -999, my = -999;
    /** 지금 시각 (ms) — 화면이 매 프레임 넣음 */
    protected long ms;
    private final List<int[]> hitBox = new ArrayList<>();
    private final List<Runnable> hitRun = new ArrayList<>();

    protected void begin(Gfx g, int mx, int my, long ms) { this.g = g; this.mx = mx; this.my = my; this.ms = ms; hitBox.clear(); hitRun.clear(); }

    /** 설계 좌표 클릭 → 처리했으면 true (나중에 그린 것이 위) */
    public boolean click(double x, double y) {
        for (int i = hitBox.size() - 1; i >= 0; i--) {
            int[] h = hitBox.get(i);
            if (x >= h[0] && y >= h[1] && x < h[0] + h[2] && y < h[1] + h[3]) { hitRun.get(i).run(); return true; }
        }
        return false;
    }
    protected void hit(int x, int y, int w, int h, Runnable r) { hitBox.add(new int[]{x, y, w, h}); hitRun.add(r); }
    protected boolean over(int x, int y, int w, int h) { return mx >= x && my >= y && mx < x + w && my < y + h; }
    protected void beep() { g.sound("click", 1.0F); }

    // ── 글자
    protected String tr(String k, Object... a) { return g.tr("gui.encroach.casino." + k, a); }
    protected int w(String s) { return g.width(s); }
    protected void t(String s, int x, int y, int c) { g.text(s, x, y, c, 1, false); }
    protected void ts(String s, int x, int y, int c) { g.text(s, x, y, c, 1, true); }
    protected void tc(String s, int cx, int y, int c) { g.text(s, cx - w(s) / 2, y, c, 1, false); }
    protected void tr_(String s, int rx, int y, int c) { g.text(s, rx - w(s), y, c, 1, false); }
    protected void big(String s, int x, int y, int c) { g.text(s, x, y, c, 2, true); }
    protected void bigC(String s, int cx, int y, int c) { g.text(s, cx - w(s), y, c, 2, true); }
    /** 한 줄 안에 들어가게 자름 (…) */
    protected String fit(String s, int maxW) {
        if (w(s) <= maxW) return s;
        String e = "…";
        while (!s.isEmpty() && w(s + e) > maxW) s = s.substring(0, s.length() - 1);
        return s + e;
    }
    /** 줄 바꿈 (낱말 → 안 되면 글자 단위) */
    protected List<String> wrap(String s, int maxW) {
        List<String> out = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : s.split(" ")) {
            String cand = line.isEmpty() ? word : line + " " + word;
            if (w(cand) <= maxW) { line = new StringBuilder(cand); continue; }
            if (!line.isEmpty()) out.add(line.toString());
            line = new StringBuilder();
            for (char ch : word.toCharArray()) {
                if (w(line.toString() + ch) > maxW) { out.add(line.toString()); line = new StringBuilder(); }
                line.append(ch);
            }
        }
        if (!line.isEmpty()) out.add(line.toString());
        return out;
    }
    /** 글자를 높이 h 칸 가운데에 놓을 y */
    protected static int mid(int y, int h) { return y + (h - 7) / 2; }
    protected static String fmt(long v) { return NumberFormat.getIntegerInstance(Locale.KOREA).format(v); }
    protected static long clamp(long v, long lo, long hi) { return Math.max(lo, Math.min(hi, v)); }
    protected static float clampF(float v, float lo, float hi) { return Math.max(lo, Math.min(hi, v)); }

    // ── 칸 나누기: 너비 w 를 n 칸 (사이 gap) 으로, 나머지 픽셀은 앞 칸부터 1씩 → 끝이 정확히 맞음
    protected static int[][] cols(int x, int w, int n, int gap) {
        int[] xs = new int[n], ws = new int[n];
        int base = (w - gap * (n - 1)) / n, extra = (w - gap * (n - 1)) - base * n, cx = x;
        for (int i = 0; i < n; i++) { ws[i] = base + (i < extra ? 1 : 0); xs[i] = cx; cx += ws[i] + gap; }
        return new int[][]{xs, ws};
    }

    // ── 판 (철판 + 리벳)
    protected void panel(int x, int y, int w, int h) { panel(x, y, w, h, PANEL); }
    protected void panel(int x, int y, int w, int h, int bg) {
        g.fill(x, y, x + w, y + h, EDGE);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, bg);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, HI);
        g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, LO);
        if (w >= 40 && h >= 30) for (int[] p : new int[][]{{x + 3, y + 3}, {x + w - 5, y + 3}, {x + 3, y + h - 5}, {x + w - 5, y + h - 5}}) rivet(p[0], p[1]);
    }
    protected void rivet(int x, int y) { g.fill(x, y, x + 2, y + 2, 0xFF4C503C); g.fill(x, y, x + 1, y + 1, 0xFF7A7E66); }
    /** 판 머리줄 (12칸): 왼쪽 색 띠 + 제목, 오른쪽 덧글 */
    protected void head(int x, int y, int w, String title, int accent, String right) {
        g.fill(x + 1, y + 1, x + w - 1, y + 13, 0xFF22261A);
        g.fill(x + 1, y + 13, x + w - 1, y + 14, LINE);
        g.fill(x + 1, y + 1, x + 4, y + 13, accent);
        ts(title, x + 8, y + 3, PAPER);
        if (right != null && !right.isEmpty()) tr_(right, x + w - 7, y + 3, DIM);
    }
    /** 안쪽 오목한 칸 (값 표시) */
    protected void well(int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, LO);
        g.fill(x + 1, y + 1, x + w, y + h, 0xFF0E100A);
        g.fill(x + 1, y + h - 1, x + w, y + h, 0xFF2A2E20);
    }
    /** 사선 위험 띠 (노랑·검정) */
    protected void hazard(int x, int y, int w, int h, int a, int b) {
        g.tile("hazard", x, y, w, h, 8, 8, 0xFFFFFFFF);
    }

    // ── 버튼
    protected boolean button(int x, int y, int w, int h, String label, int style, Runnable r) {
        boolean ov = style != DISABLED && r != null && over(x, y, w, h);
        int bg, hi, lo, fg;
        switch (style) {
            case PRIMARY -> { bg = ov ? 0xFFE6AC48 : 0xFFC98B2C; hi = 0xFFF4CD7A; lo = 0xFF6A4410; fg = 0xFF1E1406; }
            case SELECTED -> { bg = ov ? 0xFF4A5828 : 0xFF3B4720; hi = 0xFF5E6E34; lo = 0xFF1C2410; fg = 0xFFF0F5DA; }
            case DISABLED -> { bg = 0xFF181A12; hi = 0xFF1E2117; lo = 0xFF0E0F0A; fg = FAINT; }
            case DANGER -> { bg = ov ? 0xFF8A3424 : 0xFF6A2618; hi = 0xFFA4483A; lo = 0xFF2E0E08; fg = PAPER; }
            default -> { bg = ov ? 0xFF3A3F2B : 0xFF2B2F21; hi = 0xFF474C37; lo = 0xFF121409; fg = PAPER; }
        }
        g.fill(x, y, x + w, y + h, EDGE);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, bg);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, hi);
        g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, lo);
        if (style == DISABLED) g.tile("hatch", x + 1, y + 2, w - 2, h - 4, 6, 6, 0xFFFFFFFF);
        if (style == SELECTED) g.outline(x, y, w, h, MOSS);
        String s = fit(label, w - 6);
        int tx = x + (w - w(s)) / 2;
        g.text(s, tx, mid(y, h), fg, 1, style == PRIMARY ? false : style != DISABLED);
        if (style != DISABLED && r != null) hit(x, y, w, h, () -> { beep(); r.run(); });
        return ov;
    }
    /** 픽셀로 그린 X (닫기) */
    protected void xMark(int cx, int cy, int r, int c) {
        for (int k = -r; k <= r; k++) { g.fill(cx + k, cy + k, cx + k + 1, cy + k + 2, c); g.fill(cx + k, cy - k - 1, cx + k + 1, cy - k + 1, c); }
    }
    /** 오른쪽 · 왼쪽을 가리키는 픽셀 삼각형 */
    protected void arrow(int x, int cy, int h, int dir, int c) {
        for (int k = 0; k < h; k++) { int len = h - k; g.fill(dir > 0 ? x + k : x - k - 1, cy - len + 1, dir > 0 ? x + k + 1 : x - k, cy + len, c); }
    }

    // ── 룰렛 공용
    protected static int rcol(int n) { return n == 0 ? R_GRN : RouletteAnim.red(n) ? R_RED : R_BLK; }
    protected static final int[] BALL_C = {0xFFC4923A, 0xFF4A6878, 0xFFA0301E, 0xFF6E6A60, 0xFF607C40};
    protected void lball(float x, float y, float s, int n, boolean dim) {
        int c = BALL_C[Math.min(4, Math.max(0, (n - 1) / 10))];
        if (dim) c = (c & 0x00FFFFFF) | 0x48000000;
        g.tex("lotto_ball", x, y, s, s, 0, 0, 1, 1, c);
        String l = String.valueOf(n);
        g.text(l, Math.round(x + (s - w(l)) / 2F + 0.5F), Math.round(y + (s - 7) / 2F), dim ? 0xFF6A6656 : 0xFF1A1712, 1, false);
    }
}
