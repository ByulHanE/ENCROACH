package com.example.encroach.world.city;

import com.example.encroach.world.geo.Obj;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.example.encroach.world.city.Pal.*;

/**
 * 요구 #205 확장판(개방감) 건물 공통 틀: 도면 칸 글자(PlanData) → 3차원 틀, 배치표 → 오브젝트.
 * 도면 좌표 x = 서→동, z = 북→남, y = 도면 높이(1층 바닥 y0). 틀은 도면 좌표로 저장하고, 방향 있는 블록·여러 칸 오브젝트만
 * q(도면 → 세계 시계방향 90° 횟수)에 맞춰 돌려 넣음 — 그래서 q 마다 틀이 하나씩.
 * 칸 글자: ' ' 바깥 · # 벽 · m 대리석 벽 · g 유리 · d 문 · P 기둥 · S 차고 셔터 · a 아치 · r 난간 · h 한옥 창호 · s 계단 · t 데크/테라스 · G 화단 · o 낮은 지붕 · 나머지(대문자) 방.
 */
final class PlanHouse {
    private PlanHouse() {}

    static final class Floor {
        final int base, h, W, D; final char[][] g;
        Floor(String s) {
            String[] ln = s.split("\n");
            String[] hd = ln[0].trim().split(" ");
            base = Integer.parseInt(hd[0]); h = Integer.parseInt(hd[1]); W = Integer.parseInt(hd[2]); D = Integer.parseInt(hd[3]);
            g = new char[D][W];
            for (int z = 0; z < D; z++) for (int x = 0; x < W; x++) g[z][x] = z + 1 < ln.length && x < ln[z + 1].length() ? ln[z + 1].charAt(x) : ' ';
        }
        char at(int x, int z) { return x < 0 || z < 0 || x >= W || z >= D ? ' ' : g[z][x]; }
        int top() { return base + h; }
    }

    /** 건물마다 다른 재질 · 덧붙일 것 */
    static class Spec {
        Floor[] floors; String objs;
        short wallExt = CONC_W, wallInt = CONC_W, marble = QUARTZ, pillar = CONC_G, slab = SMOOTH_STONE_B, roof = STONE_SLAB, parapet = CONC_W,
                found = CONC_G, deck = SPRUCE_PLANKS, terrace = SPRUCE_PLANKS, shutter = IRON_BLOCK, lintel = -1, hanji = CONC_W, lowRoof = STONE_SLAB;
        short[] stair = OAK_STAIR; short stairFill = OAK_PLANKS, rail = -1;
        boolean lights = true, roofParapet = true;
        final Map<Character, Short> floorMat = new HashMap<>();
        short floorOf(char c) { Short s = floorMat.get(c); return s != null ? s : OAK_PLANKS; }
        /** 다 그린 뒤 건물마다 덧붙일 것 (간판 · 지붕 모양 등) */
        void extra(T t) {}
        Spec floors(String[] f) { floors = new Floor[f.length]; for (int i = 0; i < f.length; i++) floors[i] = new Floor(f[i]); return this; }
    }

    // ================================================================== 틀
    static final class T {
        final int q, W, D, H, Y0, m, Wt, Dt; final short[] a;
        /** m = 도면 바깥 여유 칸 (간판 · 앞마당) — 도면 좌표 -m .. W-1+m 까지 씀 */
        T(int q, int W, int D, int Y0, int Y1, int m) {
            this.q = q & 3; this.W = W; this.D = D; this.Y0 = Y0; this.H = Y1 - Y0 + 1; this.m = m; Wt = W + 2 * m; Dt = D + 2 * m;
            a = new short[Wt * Dt * H]; java.util.Arrays.fill(a, (short) -1);
        }
        int f(int d) { return (d + q) & 3; }
        short dir(short[] arr, int d) { return arr[f(d)]; }
        /** 유리판: 도면에서 x 방향으로 이어지는 벽이면 true */
        short pane(boolean alongX) { return PANE_CLEAR[alongX ^ ((q & 1) == 1) ? 0 : 1]; }
        short pane(short[] p, boolean alongX) { return p[alongX ^ ((q & 1) == 1) ? 0 : 1]; }
        boolean in(int x, int y, int z) { return x >= -m && x < W + m && z >= -m && z < D + m && y >= Y0 && y < Y0 + H; }
        void s(int x, int y, int z, short b) { if (in(x, y, z)) a[((x + m) * Dt + z + m) * H + y - Y0] = b; }
        short g(int x, int y, int z) { return in(x, y, z) ? a[((x + m) * Dt + z + m) * H + y - Y0] : -1; }
        void fill(int x0, int y0, int z0, int x1, int y1, int z1, short b) {
            for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++)
                for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) s(x, y, z, b);
        }
        /** 도면 칸 → 세계 방향으로 맞춘 칸 (원점 기준, 여러 칸 오브젝트 부품 계산용) */
        int ux(int px, int pz) { px += m; pz += m; return switch (q) { case 1 -> Dt - 1 - pz; case 2 -> Wt - 1 - px; case 3 -> pz; default -> px; }; }
        int uz(int px, int pz) { px += m; pz += m; return switch (q) { case 1 -> px; case 2 -> Dt - 1 - pz; case 3 -> Wt - 1 - px; default -> pz; }; }
        /** 여러 칸 오브젝트: 도면 사각형 + 도면 방향 d (사각형 = 오브젝트 바닥 크기) */
        void obj(Obj.Kind k, int d, int x0, int z0, int x1, int z1, int y) {
            int fw = f(d);
            int ax = Integer.MAX_VALUE, bx = Integer.MIN_VALUE, az = Integer.MAX_VALUE, bz = Integer.MIN_VALUE;
            for (int px : new int[]{x0, x1}) for (int pz : new int[]{z0, z1}) {
                ax = Math.min(ax, ux(px, pz)); bx = Math.max(bx, ux(px, pz)); az = Math.min(az, uz(px, pz)); bz = Math.max(bz, uz(px, pz));
            }
            int[][] cs = {{ax, az}, {bx, az}, {ax, bz}, {bx, bz}};
            for (int[] c : cs) {
                boolean fits = true;
                for (int i = 0; i < k.w() && fits; i++) for (int kk = 0; kk < k.d() && fits; kk++) {
                    int[] o = Obj.off(fw, i, kk); int px = c[0] + o[0], pz = c[1] + o[1];
                    if (px < ax || px > bx || pz < az || pz > bz) fits = false;
                }
                if (!fits) continue;
                for (int px = Math.min(x0, x1); px <= Math.max(x0, x1); px++) for (int pz = Math.min(z0, z1); pz <= Math.max(z0, z1); pz++)
                    for (int fy = 1; fy <= k.h(); fy++) {
                        int p = Obj.partAt(k, fw, c[0], 1, c[1], ux(px, pz), fy, uz(px, pz));
                        if (p >= 0) s(px, y + fy - 1, pz, k.ids()[fw * k.n() + p]);
                    }
                return;
            }
        }
        void obj1(Obj.Kind k, int d, int px, int pz, int y) { obj(k, d, px, pz, px, pz, y); }
    }

    // ================================================================== 짓기
    static boolean wallish(char c) { return c == '#' || c == 'm' || c == 'g' || c == 'd' || c == 'P' || c == 'S' || c == 'a' || c == 'h'; }
    static boolean outside(char c) { return c == ' ' || c == 't' || c == 'G' || c == 'r' || c == 'o'; }
    static boolean room(char c) { return !wallish(c) && !outside(c); }

    static T build(Spec sp, int q, int yTop, int margin) {
        Floor[] F = sp.floors;
        int W = 0, D = 0;
        for (Floor f : F) { W = Math.max(W, f.W); D = Math.max(D, f.D); }
        T t = new T(q, W, D, 0, yTop, margin);
        for (int i = 0; i < F.length; i++) floor(t, sp, F, i);
        for (int i = 0; i < F.length; i++) stairs(t, sp, F, i);
        sp.extra(t);
        objects(t, sp);
        if (sp.lights) for (int i = 0; i < F.length; i++) lights(t, sp, F[i]);
        return t;
    }

    /** 위층 빈 칸이 사방(12칸 안)으로 위층 건물에 둘러싸였나 = 오픈 천장 */
    static boolean enclosed(Floor f, int x, int z) {
        for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            boolean hit = false;
            for (int k = 1; k <= 12 && !hit; k++) { char c = f.at(x + d[0] * k, z + d[1] * k); if (c != ' ') hit = c != 't' && c != 'o'; }
            if (!hit) return false;
        }
        return true;
    }
    static boolean exterior(Floor f, int x, int z) {
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) if (outside(f.at(x + dx, z + dz))) return true;
        return false;
    }

    static void floor(T t, Spec sp, Floor[] F, int i) {
        Floor f = F[i], up = i + 1 < F.length ? F[i + 1] : null;
        int b = f.base, top = f.top();
        for (int z = 0; z < f.D; z++) for (int x = 0; x < f.W; x++) {
            char c = f.g[z][x];
            if (c == ' ') continue;
            if (c == 't') { t.s(x, b, z, i == 0 ? sp.deck : sp.terrace); continue; }
            if (c == 'G') { t.s(x, b, z, GRASS); continue; }
            if (c == 'o') { t.s(x, b, z, sp.lowRoof); continue; }
            if (c == 'r') {                                                                   // 난간: 바닥 + 유리 난간 한 칸
                t.s(x, b, z, i == 0 ? sp.deck : sp.terrace);
                boolean ax = f.at(x - 1, z) == 'r' || f.at(x + 1, z) == 'r';
                t.s(x, b + 1, z, sp.rail >= 0 ? sp.rail : t.pane(ax));
                continue;
            }
            boolean ext = wallish(c) && exterior(f, x, z);
            if (room(c)) t.s(x, b, z, sp.floorOf(c));
            else t.s(x, b, z, i == 0 ? sp.found : sp.slab);
            if (room(c)) for (int y = b + 1; y <= top; y++) t.s(x, y, z, AIR);
            short wm = c == 'm' ? sp.marble : ext ? sp.wallExt : sp.wallInt;
            boolean ax = wallish(f.at(x - 1, z)) || wallish(f.at(x + 1, z));
            switch (c) {
                case '#', 'm' -> t.fill(x, b + 1, z, x, top, z, wm);
                case 'P' -> t.fill(x, b + 1, z, x, top, z, sp.pillar);
                case 'S' -> { t.fill(x, b + 1, z, x, top - 2, z, sp.shutter); t.fill(x, top - 1, z, x, top, z, sp.wallExt); }
                case 'g' -> {
                    for (int y = b + 1; y < top; y++) t.s(x, y, z, t.pane(ax));
                    t.s(x, top, z, sp.lintel >= 0 && ext ? sp.lintel : wm);
                }
                case 'h' -> { t.s(x, b + 1, z, wm); for (int y = b + 2; y < top; y++) t.s(x, y, z, sp.hanji); t.s(x, top, z, wm); }
                case 'a' -> { for (int y = b + 1; y <= b + 3; y++) t.s(x, y, z, AIR); t.fill(x, b + 4, z, x, top, z, wm); }
                case 'd' -> {
                    int fd = ax ? 2 : 1;
                    t.s(x, b + 1, z, t.dir(HDOOR_L, fd)); t.s(x, b + 2, z, t.dir(HDOOR_U, fd));
                    t.fill(x, b + 3, z, x, top, z, ext ? sp.wallExt : sp.wallInt);
                }
                default -> {}
            }
            // 천장 / 지붕: 위층이 없거나 위층 칸이 바깥이면 지붕판 + 바깥 테두리 난간벽
            char uc = up == null ? ' ' : up.at(x, z);
            if (up != null && uc == ' ' && enclosed(up, x, z)) {                              // 위층 오픈 천장(하이실링 · 보이드): 천장은 위층 지붕 높이에
                for (int y = top + 1; y <= up.top(); y++) if (!wallish(c)) t.s(x, y, z, AIR);
                t.s(x, up.top() + 1, z, sp.roof);
            } else if (up == null || uc == ' ') {
                t.s(x, top + 1, z, sp.roof);
                if (sp.roofParapet && wallish(c) && ext) t.s(x, top + 2, z, sp.parapet);
            }
        }
    }

    /** 계단: 이 층 s 칸과 위층 s 칸이 겹치면 긴 쪽으로 곧은 계단 (폭 최대 3) */
    static void stairs(T t, Spec sp, Floor[] F, int i) {
        if (i + 1 >= F.length) return;
        Floor f = F[i], up = F[i + 1];
        boolean[][] seen = new boolean[f.D][f.W];
        for (int z0 = 0; z0 < f.D; z0++) for (int x0 = 0; x0 < f.W; x0++) {
            if (f.g[z0][x0] != 's' || seen[z0][x0]) continue;
            int ax = x0, bx = x0, az = z0, bz = z0;
            java.util.ArrayDeque<int[]> qq = new java.util.ArrayDeque<>(); qq.add(new int[]{x0, z0}); seen[z0][x0] = true;
            while (!qq.isEmpty()) {
                int[] c = qq.poll(); ax = Math.min(ax, c[0]); bx = Math.max(bx, c[0]); az = Math.min(az, c[1]); bz = Math.max(bz, c[1]);
                for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                    int x = c[0] + d[0], z = c[1] + d[1];
                    if (x >= 0 && z >= 0 && x < f.W && z < f.D && !seen[z][x] && f.g[z][x] == 's') { seen[z][x] = true; qq.add(new int[]{x, z}); }
                }
            }
            run(t, sp, f, up, ax, az, bx, bz);
        }
    }

    static void run(T t, Spec sp, Floor f, Floor up, int ax, int az, int bx, int bz) {
        int n = up.base - f.base;                                                              // 계단 칸 수 (마지막 칸은 위층 바닥 높이)
        boolean alongZ = bz - az >= bx - ax;
        int len = alongZ ? bz - az + 1 : bx - ax + 1, wid = alongZ ? bx - ax + 1 : bz - az + 1;
        int w = Math.min(3, wid);
        if (len < n + 1) { alongZ = !alongZ; len = alongZ ? bz - az + 1 : bx - ax + 1; wid = alongZ ? bx - ax + 1 : bz - az + 1; w = Math.min(3, wid); }
        if (len < n + 1) return;
        // 고르기: 줄(옆 둘 중) × 오르는 쪽(둘) — 출발 칸이 이 층 바닥, 도착 다음 칸이 위층 바닥인 것
        int best = -1, bs = -1;
        for (int c = 0; c < 4; c++) {
            boolean lo = (c & 1) == 0, fwd = (c & 2) == 0;
            int sc = 0;
            for (int j = 0; j < w; j++) {
                int lane = lo ? j : wid - 1 - j;
                int[] s0 = cell(alongZ, ax, az, bx, bz, lane, fwd ? -1 : len, true), s1 = cell(alongZ, ax, az, bx, bz, lane, fwd ? n + 1 : len - 2 - n, true);
                if (room(f.at(s0[0], s0[1]))) sc += 2;
                char uc = up.at(s1[0], s1[1]);
                if (room(uc)) sc += 3;
            }
            if (sc > bs) { bs = sc; best = c; }
        }
        boolean lo = (best & 1) == 0, fwd = (best & 2) == 0;
        int ascend = alongZ ? (fwd ? 2 : 0) : (fwd ? 1 : 3);
        for (int k = 0; k <= n; k++) {
            int along = fwd ? k : len - 1 - k;
            for (int j = 0; j < w; j++) {
                int lane = lo ? j : wid - 1 - j;
                int[] c = cell(alongZ, ax, az, bx, bz, lane, along, true);
                int y = f.base + 1 + k;
                for (int yy = f.base + 1; yy < y; yy++) t.s(c[0], yy, c[1], sp.stairFill);
                t.s(c[0], y, c[1], t.dir(sp.stair, ascend));
                for (int yy = y + 1; yy <= up.base + 2; yy++) t.s(c[0], yy, c[1], AIR);      // 머리 위 (위층 바닥 구멍 포함)
            }
        }
        // 위층 구멍 가장자리 난간 (도착 쪽 제외)
        for (int k = 0; k < n; k++) {
            int along = fwd ? k : len - 1 - k;
            for (int side : new int[]{-1, w}) {
                int lane = lo ? side : wid - 1 - side;
                int[] c = cell(alongZ, ax, az, bx, bz, lane, along, false);
                if (room(up.at(c[0], c[1]))) t.s(c[0], up.base + 1, c[1], t.pane(alongZ));
            }
        }
        int along = fwd ? -1 : len;
        for (int j = 0; j < w; j++) {
            int lane = lo ? j : wid - 1 - j;
            int[] c = cell(alongZ, ax, az, bx, bz, lane, along, false);
            if (room(up.at(c[0], c[1]))) t.s(c[0], up.base + 1, c[1], t.pane(!alongZ));
        }
    }
    static int[] cell(boolean alongZ, int ax, int az, int bx, int bz, int lane, int along, boolean clamp) {
        return alongZ ? new int[]{ax + lane, az + along} : new int[]{ax + along, az + lane};
    }

    /** 천장 조명: 방 안 5칸 간격, 위가 비어 있으면 천장 판 조명 */
    static void lights(T t, Spec sp, Floor f) {
        Obj.Kind k = kind("CEILING_PANEL");
        if (k == null) return;
        for (int z = 1; z < f.D - 1; z++) for (int x = 1; x < f.W - 1; x++) {
            char c = f.g[z][x];
            if (!room(c) || c == 's' || (x + 2) % 5 != 0 || (z + 2) % 5 != 0) continue;
            if (t.g(x, f.top(), z) != AIR || t.g(x, f.top() - 1, z) != AIR) continue;
            t.obj1(k, 0, x, z, f.top());
        }
    }

    // ================================================================== 오브젝트
    private static final Map<String, Obj.Kind> KINDS = new HashMap<>();
    static Obj.Kind kind(String name) {
        synchronized (KINDS) {
            if (KINDS.containsKey(name)) return KINDS.get(name);
            Obj.Kind k = null;
            try { k = (Obj.Kind) Obj.class.getField(name).get(null); } catch (Exception ignored) {}
            KINDS.put(name, k);
            return k;
        }
    }
    static short block(String name, int d, T t) {
        try {
            Object v = Pal.class.getField(name).get(null);
            if (v instanceof short[] arr) return arr.length == 4 ? t.dir(arr, d) : arr[0];
            if (v instanceof Short s) return s;
        } catch (Exception ignored) {}
        return -1;
    }
    static final List<String> MISSING = new ArrayList<>();
    static void objects(T t, Spec sp) {
        if (sp.objs == null) return;
        for (String ln : sp.objs.split("\n")) {
            if (ln.isBlank()) continue;
            String[] p = ln.trim().split(" ");
            String kn = p[0];
            int x0 = Integer.parseInt(p[1]), z0 = Integer.parseInt(p[2]), x1 = Integer.parseInt(p[3]), z1 = Integer.parseInt(p[4]), y = Integer.parseInt(p[5]), d = Integer.parseInt(p[6]);
            if (kn.startsWith("B:")) {
                short b = block(kn.substring(2), Math.max(d, 0), t);
                if (b >= 0) for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) t.s(x, y, z, b);
                continue;
            }
            Obj.Kind k = kind(kn.toUpperCase());
            if (k == null) { synchronized (MISSING) { if (!MISSING.contains(kn)) MISSING.add(kn); } continue; }
            t.obj(k, Math.max(d, 0), x0, z0, x1, z1, y);
        }
    }
}
