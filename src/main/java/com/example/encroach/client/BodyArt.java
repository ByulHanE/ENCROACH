package com.example.encroach.client;

import com.example.encroach.body.BodyPart;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/**
 * 요구 #206 부위 체력 인체 그림 (시안 B 전술 의무 카드 + C 감염 진단 스캐너 혼합) — 마크 캐릭터 실루엣 32 × 64 칸(모델 1픽셀 = 2칸, 뒤에서 본 모양, 왼쪽 = 왼팔 · 왼다리).
 * 칸을 가로로 이어 그림(부위 · 음영별), 바깥 테두리 · 부위 경계 어둡게 · 위/왼쪽 밝게 · 아래/오른쪽 어둡게,
 * 맞은 부위 하얗게 번쩍, 심한 출혈 부위 붉게 맥박, 고른 부위 흰 테두리 · 가리킨 부위 하늘색 테두리,
 * 출혈(핏방울 — 심하면 둘 · 깜빡임) · 골절(뼈) 아이콘. 마비된 부위는 검은색만 (음영 없음).
 */
public final class BodyArt {
    private BodyArt() {}
    /** 마크 캐릭터(플레이어 모델) 비율 그대로 — 모델 1픽셀 = 2칸. 머리 8×8 · 몸통 8×12(흉부 6 + 복부 6) · 팔 4×12 · 다리 4×12 */
    public static final int W = 32, H = 64;
    /** {부위, x0, y0, x1, y1} (칸, 끝 포함) — 뒤에서 본 모양이라 왼쪽 = 왼팔 · 왼다리 */
    static final int[][] RECT = {
            {0, 8, 0, 23, 15},      // 머리
            {1, 8, 16, 23, 27},     // 흉부
            {2, 8, 28, 23, 39},     // 복부
            {3, 0, 16, 7, 39},      // 왼팔
            {4, 24, 16, 31, 39},    // 오른팔
            {5, 8, 40, 15, 63},     // 왼다리
            {6, 16, 40, 23, 63}     // 오른다리
    };
    /** 부위별 아이콘 자리 (칸 좌표, 핏방울 왼쪽 위) — 부위 안쪽 가운데 위 */
    static final int[][] ICON = {{15, 3}, {15, 18}, {15, 30}, {3, 18}, {27, 18}, {11, 42}, {19, 42}};
    static final int[][] PART = new int[H][W];
    /** {y, x0, x1, 부위, 음영(0 보통 · 1 밝음 · 2 어두움)} */
    static final List<int[]> RUNS = new ArrayList<>();
    /** 부위 가장자리 칸 {y, x0, x1, 부위} (테두리 강조용) */
    static final List<int[]> EDGE = new ArrayList<>();
    /** 바깥 테두리 칸 {y, x0, x1} */
    static final List<int[]> OUT = new ArrayList<>();
    public static final int[][] BOX = new int[BodyPart.N][];

    static int at(int x, int y) { return x < 0 || y < 0 || x >= W || y >= H ? -1 : PART[y][x]; }
    static {
        for (int[] row : PART) java.util.Arrays.fill(row, -1);
        for (int[] r : RECT) for (int y = r[2]; y <= r[4]; y++) for (int x = r[1]; x <= r[3]; x++) PART[y][x] = r[0];
        for (int i = 0; i < BodyPart.N; i++) BOX[i] = new int[]{W, H, -1, -1};
        for (int y = 0; y < H; y++) {
            int[] cur = null;
            int[] ecur = null;
            int[] ocur = null;
            for (int x = 0; x <= W; x++) {
                int p = x < W ? PART[y][x] : -1;
                int shade = -1, edge = -1, out = -1;
                if (p >= 0) {
                    int[] b = BOX[p]; b[0] = Math.min(b[0], x); b[1] = Math.min(b[1], y); b[2] = Math.max(b[2], x); b[3] = Math.max(b[3], y);
                    boolean up = at(x, y - 1) != p, left = at(x - 1, y) != p, down = at(x, y + 1) != p, right = at(x + 1, y) != p;
                    shade = down || right ? 2 : up || left ? 1 : 0;
                    if (up || left || down || right) edge = p;
                } else if (x < W && (at(x - 1, y) >= 0 || at(x + 1, y) >= 0 || at(x, y - 1) >= 0 || at(x, y + 1) >= 0)) out = 1;
                // 이어 붙이기
                if (cur != null && (p != cur[3] || shade != cur[4])) { RUNS.add(cur); cur = null; }
                if (p >= 0 && cur == null) cur = new int[]{y, x, x, p, shade}; else if (cur != null) cur[2] = x;
                if (ecur != null && edge != ecur[3]) { EDGE.add(ecur); ecur = null; }
                if (edge >= 0 && ecur == null) ecur = new int[]{y, x, x, edge}; else if (ecur != null) ecur[2] = x;
                if (ocur != null && out < 0) { OUT.add(ocur); ocur = null; }
                if (out > 0 && ocur == null) ocur = new int[]{y, x, x}; else if (ocur != null) ocur[2] = x;
            }
        }
    }

    static int mul(int c, float f) {
        int r = Math.min(255, Math.round(((c >> 16) & 255) * f)), g = Math.min(255, Math.round(((c >> 8) & 255) * f)), b = Math.min(255, Math.round((c & 255) * f));
        return (c & 0xFF000000) | (r << 16) | (g << 8) | b;
    }

    /** 부위 하나를 가리키는 칸인지 (화면 좌표 → 칸) — 없으면 -1 */
    public static int pick(double mx, double my, int x0, int y0, float s) {
        int cx = (int) Math.floor((mx - x0) / s), cy = (int) Math.floor((my - y0) / s);
        int p = at(cx, cy);
        if (p >= 0) return p;
        for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { p = at(cx + d[0], cy + d[1]); if (p >= 0) return p; }
        return -1;
    }

    // ---- 스캐너 색 (시안 B + C: 진단 스캐너 화면 위 인체)
    public static final int SCR_BG = 0xFF040C0A, SCR_DIM = 0xFF1F5A44, SCR = 0xFF49B98A, BONE = 0xFF9EC8B0, RED = 0xFFFF2218, HATCH = 0xFFB0201C;
    /** 뼈 {부위, x0, y0, x1, y1} — 머리뼈 고리 · 척추 · 갈비 3줄 · 골반 · 팔뼈 · 다리뼈 */
    static final int[][] BONES = {
            {0, 11, 3, 20, 3}, {0, 11, 12, 20, 12}, {0, 11, 4, 11, 11}, {0, 20, 4, 20, 11},
            {1, 15, 16, 16, 27}, {1, 10, 18, 21, 18}, {1, 10, 21, 21, 21}, {1, 10, 24, 21, 24},
            {2, 15, 28, 16, 35}, {2, 10, 36, 21, 37},
            {3, 3, 18, 4, 37}, {4, 27, 18, 28, 37},
            {5, 11, 42, 12, 61}, {6, 19, 42, 20, 61}
    };
    static int mix(int a, int b, float t) {
        int r = Math.round(((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t), g = Math.round(((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t), bl = Math.round((a & 255) * (1 - t) + (b & 255) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    /** 미니 HUD 선 칸 {y, x0, x1, 부위}: 바깥 테두리 + 부위 사이 경계 1칸 (경계는 오른쪽 · 아래 부위 쪽에 한 번만) */
    static final List<int[]> GLINE = new ArrayList<>();
    static {
        for (int y = 0; y < H; y++) {
            int[] cur = null;
            for (int x = 0; x <= W; x++) {
                int p = x < W ? PART[y][x] : -1;
                boolean line = p >= 0 && (at(x, y - 1) != p || at(x - 1, y) != p || at(x + 1, y) < 0 || at(x, y + 1) < 0);
                if (cur != null && (!line || p != cur[3])) { GLINE.add(cur); cur = null; }
                if (line && cur == null) cur = new int[]{y, x, x, p}; else if (cur != null) cur[2] = x;
            }
        }
    }
    /** 미니 HUD 색 (타르코프식): 멀쩡 = 흰빛 회색, 다치면 노랑 → 주황 → 빨강, 마비 = 검정 */
    public static int ghostColor(int p) {
        if (BodyClient.blacked(p)) return 0x000000;
        float r = BodyClient.ratio(p);
        return r >= 0.95F ? 0xDCE4EA : r >= 0.6F ? 0xE8D25A : r >= 0.3F ? 0xF0962E : 0xE8382C;
    }
    /** 미니 HUD (타르코프 참고): 반투명 유령 같은 인체 — 부위 안은 옅게, 테두리 · 부위 경계선은 진하게, 바깥은 은은한 빛. 색 = 부위 체력. 그 밖의 표시 없음 */
    public static void drawGhost(GuiGraphics g, int x0, int y0, float s, float alpha) {
        int fa = al(alpha * 0.5F), la = al(alpha * 1.45F), ga = al(alpha * 0.3F);
        var ps = g.pose();
        ps.pushPose();
        ps.translate(x0, y0, 0);
        ps.scale(s, s, 1);
        for (int[] o : OUT) g.fill(o[1], o[0], o[2] + 1, o[0] + 1, ga | 0xFFFFFF);                  // 바깥 빛
        for (int[] r : RECT) {
            int p = r[0];
            int c = ghostColor(p);
            g.fill(r[1], r[2], r[3] + 1, r[4] + 1, (BodyClient.blacked(p) ? al(alpha * 1.1F) : fa) | c);
        }
        for (int[] l : GLINE) {
            int p = l[3];
            int c = BodyClient.blacked(p) ? 0x5A5A5A : ghostColor(p);
            g.fill(l[1], l[0], l[2] + 1, l[0] + 1, la | c);
        }
        ps.popPose();
    }
    static int al(float a) { return Math.max(0, Math.min(255, Math.round(a * 255))) << 24; }

    /** 그리기: 한 칸 = s 픽셀. sel = 고른 부위, hover = 가리킨 부위.
     *  스캐너 화면 위 마크 캐릭터 실루엣: 부위 테두리 = 상태 색(초록 → 노랑 → 주황 → 빨강), 안쪽 = 어두운 주사선,
     *  잃은 체력만큼 아래에서부터 붉은 빗금(시안 B), 뼈 투시(시안 C) — 골절이면 그 부위 뼈가 빨갛게 깜빡이며 끊김,
     *  출혈 = 핏방울, 맞음 = 하얗게 번쩍, 위에서 아래로 지나가는 스캔 줄. 마비된 부위는 검은색만. */
    public static void draw(GuiGraphics g, int x0, int y0, float s, int sel, int hover) {
        long now = System.currentTimeMillis();
        var ps = g.pose();
        ps.pushPose();
        ps.translate(x0, y0, 0);
        ps.scale(s, s, 1);
        for (int[] o : OUT) g.fill(o[1], o[0], o[2] + 1, o[0] + 1, 0xFF000000);
        float pulse = (float) (0.5 + 0.5 * Math.sin(now / 160.0));
        // 안쪽: 짝수 줄 조금 밝게 (주사선)
        for (int[] r : RUNS) {
            int p = r[3];
            int c = BodyClient.blacked(p) ? 0xFF000000 : mix(SCR_BG, BodyClient.color(p), r[0] % 2 == 0 ? 0.26F : 0.16F);
            g.fill(r[1], r[0], r[2] + 1, r[0] + 1, c);
        }
        // 잃은 체력: 아래에서부터 붉은 빗금
        for (int p = 0; p < BodyPart.N; p++) {
            if (BodyClient.blacked(p)) continue;
            int[] b = BOX[p];
            int n = Math.round((1 - Math.max(0, Math.min(1, BodyClient.ratio(p)))) * (b[3] - b[1] + 1));
            int hc = BodyClient.bit(BodyClient.heavyBleed, p) ? mix(HATCH, RED, pulse) : HATCH;
            for (int y = b[3] - n + 1; y <= b[3]; y++)
                for (int x = b[0] + 1; x < b[2]; x++) if (((x + y) % 3) == 0) g.fill(x, y, x + 1, y + 1, hc);
        }
        // 뼈 투시
        boolean blink = (now / 250) % 2 == 0;
        for (int[] bn : BONES) {
            int p = bn[0];
            if (BodyClient.blacked(p)) continue;
            boolean fr = BodyClient.bit(BodyClient.fracture, p);
            int c = fr ? (blink ? RED : 0xFF8A1010) : BONE;
            g.fill(bn[1], bn[2], bn[3] + 1, bn[4] + 1, c);
            if (fr && bn[4] - bn[2] >= 5) {                               // 긴 뼈 가운데 끊김
                int m = (bn[2] + bn[4]) / 2;
                g.fill(bn[1], m, bn[3] + 1, m + 2, SCR_BG);
            } else if (fr && bn[3] - bn[1] >= 5) {
                int m = (bn[1] + bn[3]) / 2;
                g.fill(m, bn[2], m + 2, bn[4] + 1, SCR_BG);
            }
        }
        // 부위 테두리 = 상태 색 (위 · 왼쪽 조금 밝게)
        for (int[] e : EDGE) {
            int p = e[3];
            int c = BodyClient.blacked(p) ? 0xFF3A3A36 : BodyClient.color(p);   // 마비 = 검은 부위 (어두운 화면에 묻히지 않게 회색 테두리만)
            g.fill(e[1], e[0], e[2] + 1, e[0] + 1, c);
        }
        // 맞음: 하얀 번쩍 · 심한 출혈: 붉은 맥박
        for (int[] r : RUNS) {
            int p = r[3];
            int a = 0, rgb = 0;
            float hit = BodyClient.flash(p, now);
            if (hit > 0) { a = (int) (hit * 200); rgb = 0xFFFFFF; }
            else if (BodyClient.bit(BodyClient.heavyBleed, p) && !BodyClient.blacked(p)) { a = (int) (pulse * 70); rgb = 0xFF1010; }
            if (a > 0) g.fill(r[1], r[0], r[2] + 1, r[0] + 1, (a << 24) | rgb);
        }
        for (int[] e : EDGE) {
            int p = e[3];
            if (p == sel) g.fill(e[1], e[0], e[2] + 1, e[0] + 1, 0xFFFFFFFF);
            else if (p == hover) g.fill(e[1], e[0], e[2] + 1, e[0] + 1, 0xFFFFE08A);
        }
        // 스캔 줄 (2.4초에 한 번 위 → 아래)
        int sy = (int) ((now / 30) % (H + 24)) - 12;
        if (sy >= 0 && sy < H) { g.fill(0, sy, W, sy + 1, 0x5849FFA0); if (sy > 0) g.fill(0, sy - 1, W, sy, 0x2049FFA0); }
        for (int p = 0; p < BodyPart.N; p++) {
            int ix = ICON[p][0], iy = ICON[p][1];
            boolean hb = BodyClient.bit(BodyClient.heavyBleed, p), lb = BodyClient.bit(BodyClient.lightBleed, p);
            if (hb || lb) {
                boolean on = !hb || (now / 280) % 3 != 0;
                if (on) { if (hb) { drop(g, ix - 1, iy, 0xFFFF2A2A, true); drop(g, ix + 1, iy + 3, 0xFFFF2A2A, true); } else drop(g, ix, iy, 0xFFA01818, false); }
            }
            int bs = com.example.encroach.body.Bite.stageOf(BodyClient.bites, p);                  // 물린 상처 (12/11): 잇자국 · 붕대
            if (bs != 0) bite(g, ix, iy + 6, bs, com.example.encroach.body.Bite.bandOf(BodyClient.bites, p), now);
        }
        ps.popPose();
    }
    /** 잇자국 3 × 3 칸 (생상처 = 밝은 빨강 깜빡임 · 딱지 = 검붉음 · 흉터 = 옅은 분홍) · 붕대 = 흰 띠 */
    static void bite(GuiGraphics g, int x, int y, int st, boolean band, long now) {
        g.fill(x - 1, y - 1, x + 4, y + 4, 0xC0000000);
        if (band) { g.fill(x - 1, y, x + 4, y + 3, 0xFFE8E2D0); g.fill(x - 1, y + 1, x + 4, y + 2, 0xFFC8C0AC); return; }
        int c = st == 1 ? ((now / 400) % 2 == 0 ? 0xFFFF4A3A : 0xFFC0201A) : st == 2 ? 0xFF7A2A1E : 0xFFC89A90;
        g.fill(x, y, x + 1, y + 1, c); g.fill(x + 2, y, x + 3, y + 1, c);
        g.fill(x, y + 2, x + 3, y + 3, c);
    }
    /** 핏방울 3 × 4 칸 */
    static void drop(GuiGraphics g, int x, int y, int c, boolean shine) {
        g.fill(x + 1, y, x + 2, y + 1, c);
        g.fill(x, y + 1, x + 3, y + 3, c);
        g.fill(x + 1, y + 3, x + 2, y + 4, mul(c, 0.7F));
        g.fill(x - 1, y + 1, x, y + 3, 0xC0000000); g.fill(x + 3, y + 1, x + 4, y + 3, 0xC0000000);
        if (shine) g.fill(x, y + 1, x + 1, y + 2, 0xFFFFB0B0);
    }

    /** 스캐너 화면 틀 (시안 C): 바탕 · 주사선 · 모서리 표식 */
    public static void screen(GuiGraphics g, int x0, int y0, int x1, int y1) {
        g.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, 0xFF000000);
        g.fill(x0, y0, x1, y1, SCR_BG);
        for (int y = y0 + 1; y < y1; y += 3) g.fill(x0, y, x1, y + 1, 0x14FFFFFF);
        int k = Math.max(3, Math.min(8, (x1 - x0) / 10));
        for (int[] c : new int[][]{{x0 + 1, y0 + 1, 1, 1}, {x1 - 2, y0 + 1, -1, 1}, {x0 + 1, y1 - 2, 1, -1}, {x1 - 2, y1 - 2, -1, -1}}) {
            int x = c[0], y = c[1];
            g.fill(Math.min(x, x + c[2] * k), y, Math.max(x, x + c[2] * k) + 1, y + 1, SCR_DIM);
            g.fill(x, Math.min(y, y + c[3] * k), x + 1, Math.max(y, y + c[3] * k) + 1, SCR_DIM);
        }
    }
    // ---- 의료 단말기 틀: 밝은 회색 기기 테두리(둥근 모서리 · 위 밝게 · 아래 어둡게) + 남색 화면(옅은 격자) + 아래 버튼 · 전원 표시등
    public static final int PAPER = 0xFFC9BC93, PAPER_D = 0xFFA89C74, INK = 0xFF2B2A22, INK_RED = 0xFFA81C18;
    public static final int BEZEL = 0xFFB9BEC2, BEZEL_L = 0xFFE2E6E9, BEZEL_D = 0xFF858B90, LCD = 0xFF071820, LCD_GRID = 0x142FB8D8, LCD_LINE = 0xFF2FB8D8, LCD_TXT = 0xFFD8F4FF, LCD_DIM = 0xFF6FA6B8;
    /** 기기 틀을 그리고 화면 영역 {x0, y0, x1, y1} 을 돌려줌. side = 옆 · 위 테두리, bottom = 아래 테두리(버튼 자리) */
    public static int[] terminal(GuiGraphics g, int x0, int y0, int x1, int y1, int side, int bottom) {
        long now = System.currentTimeMillis();
        int r = side >= 5 ? 3 : 1;                                                      // 둥근 모서리
        g.fill(x0 + r, y0 - 1, x1 - r, y1 + 1, 0xFF000000);
        g.fill(x0 - 1, y0 + r, x1 + 1, y1 - r, 0xFF000000);
        for (int k = 1; k < r; k++) { g.fill(x0 + r - k, y0 + k - 1, x1 - r + k, y1 - k + 1, 0xFF000000); }
        for (int k = 0; k <= r; k++) g.fill(x0 + r - k, y0 + k, x1 - r + k, y1 - k, BEZEL);
        g.fill(x0 + r, y0, x1 - r, y0 + 1, BEZEL_L);                                    // 윗면 빛
        g.fill(x0, y0 + r, x0 + 1, y1 - r, BEZEL_L);
        g.fill(x0 + r, y1 - 1, x1 - r, y1, BEZEL_D);                                    // 아랫면 그늘
        g.fill(x1 - 1, y0 + r, x1, y1 - r, BEZEL_D);
        int sx0 = x0 + side, sy0 = y0 + side, sx1 = x1 - side, sy1 = y1 - bottom;
        g.fill(sx0 - 1, sy0 - 1, sx1 + 1, sy0, BEZEL_D);                                // 화면 홈
        g.fill(sx0 - 1, sy0, sx0, sy1 + 1, BEZEL_D);
        g.fill(sx0, sy1, sx1 + 1, sy1 + 1, BEZEL_L);
        g.fill(sx1, sy0, sx1 + 1, sy1, BEZEL_L);
        g.fill(sx0, sy0, sx1, sy1, LCD);
        int step = side >= 5 ? 8 : 4;
        for (int x = sx0 + step; x < sx1; x += step) g.fill(x, sy0, x + 1, sy1, LCD_GRID);
        for (int y = sy0 + step; y < sy1; y += step) g.fill(sx0, y, sx1, y + 1, LCD_GRID);
        g.fill(sx0, sy0, sx1, sy0 + 1, 0x30FFFFFF);                                     // 유리 반사
        // 아래 테두리: 버튼 3개 · 전원 표시등
        if (bottom >= 9) {
            int cx = (x0 + x1) / 2, by = sy1 + (bottom - 4) / 2 + 1;
            for (int k = -1; k <= 1; k++) {
                int bx = cx + k * 18 - 6;
                g.fill(bx, by, bx + 12, by + 4, BEZEL_D);
                g.fill(bx + 1, by, bx + 11, by + 3, 0xFFCDD2D6);
            }
            boolean on = (now / 900) % 2 == 0;
            g.fill(x0 + side + 2, by + 1, x0 + side + 5, by + 3, on ? 0xFF4CF08A : 0xFF2A7A4A);
        } else if (bottom >= 4) {
            boolean on = (now / 900) % 2 == 0;
            g.fill(x0 + 3, y1 - bottom + 1, x0 + 5, y1 - bottom + 3, on ? 0xFF4CF08A : 0xFF2A7A4A);
        }
        return new int[]{sx0, sy0, sx1, sy1};
    }
}
