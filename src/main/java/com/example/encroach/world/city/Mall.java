package com.example.encroach.world.city;

import com.example.encroach.world.geo.Obj;

import static com.example.encroach.world.city.Pal.*;

/**
 * 3층 쇼핑몰 (블록 하나 전체, 가상 지면 G 기준).
 *  가운데 3층 높이로 뚫린 아트리움 + 박공 유리 천장(깨진 곳) / 아트리움 둘레 복도 + 유리 난간 / 바깥쪽 매장(유리 정면·셔터 색 띠)
 *  에스컬레이터: 1층→2층 두 대(남쪽 복도로), 2층→3층 두 대(북쪽 복도에서 아트리움 위로) + 3층 다리
 *  아트리움 바닥: 분수, 화단에서 자란 나무, 푸드코트 테이블, 이끼 / 난간에서 늘어진 덩굴
 *  매장 종류: 옷가게(마네킹·옷걸이), 잡화(진열대), 전자(TV·컴퓨터), 식당(테이블·자판기), 빈 가게(상자·거미줄)
 *  정면(북)·뒤(남) 입구 위 간판, 동서 입구.
 */
public final class Mall {
    private Mall() {}
    static final int G = CityPlan.GROUND, MIN = CityPlan.MIN_Y, FH = 6, NF = 3, TOP = G + NF * FH;
    static void set(short[] col, int y, short b) { CityBuild.set(col, y, b); }
    static short get(short[] col, int y) { return CityBuild.get(col, y); }

    /** 쇼핑몰 배치 (블록 경계로부터 계산) */
    static final class L {
        int bx0, bz0, bx1, bz1, ax0, az0, ax1, az1, sx0, sz0, sx1, sz1, cx, cz, eA, eB, key;
        L(int x0, int z0, int x1, int z1, int key) {
            this.key = key;
            bx0 = x0 + 3; bz0 = z0 + 3; bx1 = x1 - 3; bz1 = z1 - 3;
            int W = bx1 - bx0, D = bz1 - bz0;
            ax0 = bx0 + Math.max(16, W / 5); ax1 = bx1 - Math.max(16, W / 5);
            az0 = bz0 + Math.max(17, D * 3 / 10); az1 = bz1 - Math.max(17, D * 3 / 10);
            if (az1 - az0 < 18) { int c = (bz0 + bz1) / 2; az0 = c - 9; az1 = c + 9; }
            sx0 = ax0 - 6; sx1 = ax1 + 6; sz0 = az0 - 6; sz1 = az1 + 6;
            cx = (bx0 + bx1) / 2; cz = (bz0 + bz1) / 2;
            eA = ax0 + 5;          // 1→2층 에스컬레이터 두 대: eA, eA+3
            eB = ax1 - 11;         // 2→3층: eB, eB+3 / 3층 다리 eB-1 .. eB+6
            wallsX = walls(sx0, sx1, cx, 12); wallsZ = walls(sz0, sz1, cz, 10);
        }
        int[] wallsX, wallsZ;
        /** 매장 칸막이 좌표: 가운데 통로 칸(c±3 벽) 양쪽을 정면 길이로 고르게 나눔 */
        static int[] walls(int a0, int a1, int c, int unit) {
            java.util.List<Integer> w = new java.util.ArrayList<>();
            int L1 = c - 3 - a0, n1 = Math.max(1, Math.round(L1 / (float) unit));
            for (int i = 1; i < n1; i++) w.add(a0 + L1 * i / n1);
            w.add(c - 3); w.add(c + 3);
            int L2 = a1 - (c + 3), n2 = Math.max(1, Math.round(L2 / (float) unit));
            for (int i = 1; i < n2; i++) w.add(c + 3 + L2 * i / n2);
            return w.stream().mapToInt(Integer::intValue).toArray();
        }
        boolean in(int x, int z) { return x >= bx0 && x < bx1 && z >= bz0 && z < bz1; }
        boolean atrium(int x, int z) { return x >= ax0 && x < ax1 && z >= az0 && z < az1; }
        boolean bridge(int x, int z) { return x >= eB - 1 && x <= eB + 6 && z >= az0 + 8 && z < az1; }
        /** k 층 바닥이 뚫렸나 */
        boolean hole(int x, int z, int k) { return k >= 1 && atrium(x, z) && !(k == 2 && bridge(x, z)); }
        boolean escA(int x) { return x >= eA && x <= eA + 4; }
        boolean escB(int x) { return x >= eB && x <= eB + 4; }
        boolean entrance(int x, int z) { return Math.abs(x - cx) <= 2 && (z < sz0 || z >= sz1) || Math.abs(z - cz) <= 2 && (x < sx0 || x >= sx1); }
    }

    public static void column(int x, int z, int x0, int z0, int x1, int z1, int key, short[] col) {
        L l = new L(x0, z0, x1, z1, key);
        set(col, G, SIDEWALK);
        if (!l.in(x, z)) { outside(x, z, l, col); return; }
        boolean perim = x == l.bx0 || x == l.bx1 - 1 || z == l.bz0 || z == l.bz1 - 1;
        for (int k = 0; k < NF; k++) {
            int base = G + k * FH;
            // 바닥
            if (l.hole(x, z, k)) set(col, base, AIR);
            else set(col, base, floorBlock(x, z, l, k));
            for (int y = base + 1; y < base + FH; y++) set(col, y, AIR);
            if (perim) { wall(x, z, l, k, base, col); continue; }
            if (l.atrium(x, z)) { if (k > 0 && !l.hole(x, z, k)) railing(x, z, l, k, base, col); continue; }
            if (x >= l.sx0 && x < l.sx1 && z >= l.sz0 && z < l.sz1) { corridor(x, z, l, k, base, col); continue; }
            if (k == 0 && l.entrance(x, z)) { corridorDecor(x, z, l, k, base, col, true); continue; }
            shop(x, z, l, k, base, col);
        }
        if (!perim && l.atrium(x, z)) { atriumFloor(x, z, l, col); vines(x, z, l, col); }
        roof(x, z, l, perim, col);
        escalators(x, z, l, col);
    }

    static short floorBlock(int x, int z, L l, int k) {
        if (l.atrium(x, z)) return (Math.floorMod(x + z, 2) == 0) ? POL_GRANITE : SMOOTH_QUARTZ;
        if (x >= l.sx0 && x < l.sx1 && z >= l.sz0 && z < l.sz1 || k == 0 && l.entrance(x, z))
            return Math.floorMod(x, 6) == 0 || Math.floorMod(z, 6) == 0 ? POL_GRANITE : SMOOTH_QUARTZ;
        return CONC_LG;
    }

    // ------------------------------------------------------------------ 바깥 벽
    static void wall(int x, int z, L l, int k, int base, short[] col) {
        boolean ns = z == l.bz0 || z == l.bz1 - 1;
        int along = ns ? x : z, mid = ns ? l.cx : l.cz;
        for (int y = base + 1; y < base + FH; y++) {
            short b = (y - base) == FH - 1 ? WHITE_TC : CONC_LG;
            if (k == 0 && Math.abs(along - mid) <= 2 && y <= base + 4) b = Math.abs(along - mid) <= 1 && y <= base + 3 ? AIR : (Noise.rnd(x, y, z, 991) < Facility.brk(0.4, Facility.ok(l.bx0, l.bz0)) ? AIR : GLASS);   // 입구
            else if (k >= 1 && (y - base == 2 || y - base == 3) && Math.floorMod(along, 4) != 0) b = Noise.rnd(x, y, z, 992) < Facility.brk(0.3, Facility.ok(l.bx0, l.bz0)) ? AIR : GLASS_LB;   // 띠 창
            else if (k == 0 && Math.abs(along - mid) > 8 && Math.floorMod(along, 12) < 8 && y - base >= 1 && y - base <= 3) b = GLASS;               // 진열 창
            set(col, y, b);
        }
        if (k == 0 && Math.abs(along - mid) <= 1) {                                                  // 입구 자동문 (밖을 봄)
            int f = z == l.bz0 ? 0 : z == l.bz1 - 1 ? 2 : x == l.bx0 ? 3 : 1;
            if (ns) putFit(col, Obj.AUTO_DOOR, f, mid - 1, z, mid + 1, z, base + 1, x, z);
            else putFit(col, Obj.AUTO_DOOR, f, x, mid - 1, x, mid + 1, base + 1, x, z);
        }
    }

    static void putFit(short[] col, Obj.Kind k, int f, int x0, int z0, int x1, int z1, int y, int x, int z) { Obj.putFit(col, MIN, k, f, x0, z0, x1, z1, y, x, z); }

    static void outside(int x, int z, L l, short[] col) {
        if (z == l.bz0 - 1 && Math.abs(x - l.cx) <= 1) Obj.put(col, MIN, Obj.MALL_SIGN, 0, l.cx - 1, G + FH + 2, l.bz0 - 1, x, z);
        if (z == l.bz1 && Math.abs(x - l.cx) <= 1) Obj.put(col, MIN, Obj.MALL_SIGN, 2, l.cx + 1, G + FH + 2, l.bz1, x, z);
        // 입구 캐노피 (5칸 × 3칸, 2층 바닥 띠 아래) + 양옆 화분대·쓰레기통
        if (z >= l.bz0 - 3 && z < l.bz0) putFit(col, Obj.MALL_CANOPY, 0, l.cx - 2, l.bz0 - 3, l.cx + 2, l.bz0 - 1, G + 5, x, z);
        if (z >= l.bz1 && z < l.bz1 + 3) putFit(col, Obj.MALL_CANOPY, 2, l.cx - 2, l.bz1, l.cx + 2, l.bz1 + 2, G + 5, x, z);
        if (x >= l.bx0 - 3 && x < l.bx0) putFit(col, Obj.MALL_CANOPY, 3, l.bx0 - 3, l.cz - 2, l.bx0 - 1, l.cz + 2, G + 5, x, z);
        if (x >= l.bx1 && x < l.bx1 + 3) putFit(col, Obj.MALL_CANOPY, 1, l.bx1, l.cz - 2, l.bx1 + 2, l.cz + 2, G + 5, x, z);
        boolean nsDoor = (z == l.bz0 - 1 || z == l.bz1) && x >= l.bx0 && x < l.bx1, weDoor = (x == l.bx0 - 1 || x == l.bx1) && z >= l.bz0 && z < l.bz1;
        int da = nsDoor ? x - l.cx : weDoor ? z - l.cz : 99;
        if (Math.abs(da) == 4 || Math.abs(da) == 6) { set(col, G + 1, PLANTER_BOX[0]); return; }
        if (Math.abs(da) == 5) { set(col, G + 1, STREET_TRASHCAN[0]); return; }
        if (Math.abs(da) == 8 || Math.abs(da) == 9) { set(col, G + 1, SHOPPING_CART[nsDoor ? (z == l.bz0 - 1 ? 0 : 2) : (x == l.bx0 - 1 ? 3 : 1)]); return; }   // v4: 카트 보관대 (입구 옆 정해진 자리)
        if (Noise.value3(x / 5.0, 4, z / 5.0) > 0.8) set(col, G, Noise.rnd(x, 0, z, 995) < 0.5 ? MOSS : GRASS);
        Facility.vinesRect(x, z, l.bx0, l.bz0, l.bx1, l.bz1, TOP, l.key, col);
    }

    // ------------------------------------------------------------------ 복도·아트리움
    static void corridor(int x, int z, L l, int k, int base, short[] col) { corridorDecor(x, z, l, k, base, col, false); }

    static void corridorDecor(int x, int z, L l, int k, int base, short[] col, boolean entrance) {
        if (Math.floorMod(x, 6) == 3 && Math.floorMod(z, 6) == 3) set(col, base + FH - 1, Noise.rnd(x, k, z, 996) < 0.2 ? CEIL_LIT[0] : CEIL[0]);
        if (entrance) return;
        shopSigns(x, z, l, k, base, col);
        int dN = l.az0 - 1 - z, dS = z - l.az1, dW = l.ax0 - 1 - x, dE = x - l.ax1;
        boolean nsSide = (dN >= 0 || dS >= 0) && x >= l.ax0 && x < l.ax1;
        boolean weSide = (dW >= 0 || dE >= 0) && z >= l.az0 && z < l.az1;
        if (nsSide || weSide) {
            // 매대(2×2)·벤치(2칸, 매장 쪽을 봄)+화분: 매장 칸막이 앞에만(문 앞·에스컬레이터·입구 통로 피함), 칸막이마다 번갈아
            int[] ws = nsSide ? l.wallsX : l.wallsZ;
            int c = nsSide ? l.cx : l.cz;
            boolean north = dN >= 0, south = dS >= 0, west = dW >= 0;
            int depthWorld0 = nsSide ? (north ? l.az0 - 1 : l.az1) : (west ? l.ax0 - 1 : l.ax1);   // 난간 옆 줄
            int sg = nsSide ? (north ? -1 : 1) : (west ? -1 : 1);
            int fShop = nsSide ? (north ? 0 : 2) : (west ? 3 : 1);
            for (int i = 0; i < ws.length; i++) {
                int w = ws[i];
                if (Math.abs(w - c) == 3) continue;                                                  // 가운데 통로 칸막이
                if (nsSide && south && w >= l.eA - 3 && w <= l.eA + 7) continue;                     // 1→2층 에스컬레이터 내리는 곳
                if (nsSide && north && w >= l.eB - 3 && w <= l.eB + 7) continue;                     // 2→3층 타는 곳
                if (k == 0 && Math.abs(w - c) <= 5) continue;
                if (i % 2 == 0 && k <= 1) {
                    int d0 = depthWorld0 + sg * 2, d1 = depthWorld0 + sg * 3;
                    if (nsSide) putFit(col, Obj.MALL_KIOSK, 0, w - 1, Math.min(d0, d1), w, Math.max(d0, d1), base + 1, x, z);
                    else putFit(col, Obj.MALL_KIOSK, 0, Math.min(d0, d1), w - 1, Math.max(d0, d1), w, base + 1, x, z);
                } else {
                    int d1 = depthWorld0 + sg;
                    if (nsSide) { putFit(col, Obj.BENCH, fShop, w - 1, d1, w, d1, base + 1, x, z); if (z == d1 && (x == w - 2 || x == w + 1)) set(col, base + 1, PLANTER_BOX[0]); }
                    else { putFit(col, Obj.BENCH, fShop, d1, w - 1, d1, w, base + 1, x, z); if (x == d1 && (z == w - 2 || z == w + 1)) set(col, base + 1, PLANTER_BOX[0]); }
                }
            }
        }
        if (get(col, base + 1) == AIR) {
            if (Noise.rnd(x, k, z, 997) < 0.004) set(col, base + 1, SHOPPING_CART[Noise.hash(x, z, k, 998) & 3]);
            else if (Noise.value3(x / 4.0, k * 7, z / 4.0) > 0.82) set(col, base + 1, MOSS_CARPET);
            else if (Noise.rnd(x, k, z, 999) < 0.006) set(col, base + 1, TRASH[0]);
        }
        // 안내판: 1층 에스컬레이터 옆
        if (k == 0 && x == l.eA - 2 && z == l.az1 - 2) { set(col, base + 1, part(MALL_DIRECTORY, 0, 0)); set(col, base + 2, part(MALL_DIRECTORY, 0, 1)); }
    }

    /** 매장 정면 위 간판 (복도 쪽 첫 줄, 문 위 가운데 5칸) */
    static void shopSigns(int x, int z, L l, int k, int base, short[] col) {
        int[][] probe = {{x, z - 1}, {x, z + 1}, {x - 1, z}, {x + 1, z}};
        for (int[] p : probe) {
            if (l.atrium(p[0], p[1]) || p[0] >= l.sx0 && p[0] < l.sx1 && p[1] >= l.sz0 && p[1] < l.sz1) continue;
            if (!l.in(p[0], p[1]) || k == 0 && l.entrance(p[0], p[1])) continue;
            S s = shopAt(p[0], p[1], l, k);
            if (!s.front || s.f1 - s.f0 < 4) continue;
            Obj.Kind sk = SIGNS[s.type];
            int[] w0 = s.world(s.dc - 2 - s.lo, -1), w1 = s.world(s.dc + 2 - s.lo, -1);
            putFit(col, sk, s.fF, Math.min(w0[0], w1[0]), Math.min(w0[1], w1[1]), Math.max(w0[0], w1[0]), Math.max(w0[1], w1[1]), base + 4, x, z);
        }
    }
    static final Obj.Kind[] SIGNS = {Obj.MALL_SIGN_VESTORA, Obj.MALL_SIGN_KICKLANE, Obj.MALL_SIGN_VOLTIQ, Obj.MALL_SIGN_INKBERRY, Obj.MALL_SIGN_MOKKALOOP,
            Obj.MALL_SIGN_NOODLARK, Obj.MALL_SIGN_TOYBLOOM, Obj.MALL_SIGN_LUMIESSE, Obj.MALL_SIGN_TRAILKNOT, Obj.MALL_SIGN_NESTORIA, Obj.MALL_SIGN_FOR_LEASE};

    /** 아트리움 1층: 분수, 나무 화단, 테이블, 이끼 */
    static void atriumFloor(int x, int z, L l, short[] col) {
        int base = G;
        double fx = (l.ax0 + l.ax1) / 2.0, fz = (l.az0 + l.az1) / 2.0;
        double r = Math.hypot(x + 0.5 - fx, z + 0.5 - fz);
        if (r < 5.5) {
            set(col, base + 1, r > 4.5 ? STONEBRICK : WATER);
            if (r < 1.2) for (int y = base + 1; y <= base + 3; y++) set(col, y, y == base + 3 ? MOSSY_BRICK : STONEBRICK);
            return;
        }
        // 나무 화단 (아트리움 서쪽·동쪽 끝)
        for (int s = -1; s <= 1; s += 2) {
            double tx = s < 0 ? l.ax0 + 4.5 : l.ax1 - 4.5, tz = s < 0 ? l.az0 + 4.5 : l.az1 - 4.5;
            double tr = Math.hypot(x + 0.5 - tx, z + 0.5 - tz);
            if (tr < 3.2) {
                set(col, base + 1, tr > 2.4 ? STONEBRICK : GRASS);
                if (tr < 0.8) for (int y = base + 2; y <= base + 8; y++) set(col, y, STRIPPED_OAK);
            }
            for (int y = base + 5; y <= base + 10; y++) {
                double dr = Math.hypot(tr, (y - (base + 8)) * 1.3);
                if (dr < 4.2 && Noise.rnd(x, y, z, 1000) < 0.85 && get(col, y) == AIR) set(col, y, LEAVES);
            }
            if (tr < 3.2) return;
        }
        if (l.escA(x) && z >= l.az1 - 10) return;
        if (r > 7.5 && r < 12 && Math.floorMod(x, 4) == 0 && Math.floorMod(z, 4) == 0) set(col, base + 1, CAFE_TABLE[Math.floorMod(x + z, 8) == 0 ? 0 : 1]);
        else if (Noise.value3(x / 4.0, 3, z / 4.0) > 0.75) set(col, base + 1, MOSS_CARPET);
        else if (Noise.rnd(x, 6, z, 1001) < 0.03) set(col, base + 1, SHORT_GRASS);
    }

    /** 뚫린 곳 가장자리 유리 난간 (k층) — 에스컬레이터 내리는 곳은 비움 */
    static void railing(int x, int z, L l, int k, int base, short[] col) {
        boolean edge = l.hole(x + 1, z, k) || l.hole(x - 1, z, k) || l.hole(x, z + 1, k) || l.hole(x, z - 1, k);
        if (!edge) return;
        if (k == 2 && z == l.az0 + 8 && l.escB(x)) return;
        set(col, base + 1, rail(x, z, l, k));
    }
    /** 뚫린 쪽 가장자리에 붙는 유리 난간 (방향 = 뚫린 쪽) */
    static short rail(int x, int z, L l, int k) {
        int f = l.hole(x, z - 1, k) ? 0 : l.hole(x + 1, z, k) ? 1 : l.hole(x, z + 1, k) ? 2 : 3;
        return MALL_RAILING[f];
    }
    static void corridorRailing(int x, int z, L l, int k, int base, short[] col) {
        if (k == 0) return;
        boolean edge = l.hole(x + 1, z, k) || l.hole(x - 1, z, k) || l.hole(x, z + 1, k) || l.hole(x, z - 1, k);
        if (!edge) return;
        if (k == 1 && z == l.az1 && l.escA(x)) return;          // 1→2층 에스컬레이터 내리는 곳
        if (k == 1 && z == l.az0 - 1 && l.escB(x)) return;      // 2→3층 타는 곳
        set(col, base + 1, rail(x, z, l, k));
    }

    /** 뚫린 곳 위층 바닥 가장자리에서 늘어진 덩굴 */
    static void vines(int x, int z, L l, short[] col) {
        for (int kk = 1; kk < NF; kk++) {
            if (!l.hole(x, z, kk)) continue;
            int sb = G + kk * FH;
            short v = AIR;
            if (!l.hole(x, z - 1, kk)) v = VINE_N; else if (!l.hole(x, z + 1, kk)) v = VINE_S;
            else if (!l.hole(x - 1, z, kk)) v = VINE_W; else if (!l.hole(x + 1, z, kk)) v = VINE_E;
            if (v == AIR) continue;
            double n = Noise.simplex(x / 5.0 + l.key % 17, z / 5.0 + kk);
            if (n < 0.1) continue;
            int len = 1 + (int) (n * 9);
            for (int y = sb; y > sb - len && y > G + 1; y--) { if (get(col, y) != AIR) break; set(col, y, v); }
        }
    }

    // ------------------------------------------------------------------ 매장
    /**
     * 매장 한 칸의 로컬 틀. a = 정면을 따라가는 세계 좌표(북·남 줄은 x, 서·동 줄은 z), lo/hi = 양쪽 벽,
     * f0..f1 = 복도와 닿은 정면 구간, dc = 문 가운데, u = a - lo (0 = 왼쪽 벽), v = 정면 벽에서 안쪽으로 (0 = 정면 벽), Dm = 마지막 안쪽 줄.
     * 모서리 구역은 양끝 매장에 붙음(큰 매장) — 문 없는 방이 생기지 않게.
     */
    static final class S {
        int side, lo, hi, f0, f1, dc, u, U, v, Dm, a, type, fF, fU, idx;
        boolean wall, frontLine, front, door;
        L l;
        /** 로컬 (u, v) → 세계 (x, z) */
        int[] world(int uu, int vv) {
            int aa = lo + uu;
            return switch (side) {
                case 0 -> new int[]{aa, l.sz0 - 1 - vv};
                case 1 -> new int[]{aa, l.sz1 + vv};
                case 2 -> new int[]{l.sx0 - 1 - vv, aa};
                default -> new int[]{l.sx1 + vv, aa};
            };
        }
        int FR() { return fF; }
        int BK() { return (fF + 2) & 3; }
        int PU() { return fU; }
        int MU() { return (fU + 2) & 3; }
    }

    static S shopAt(int x, int z, L l, int k) {
        S s = new S(); s.l = l;
        s.side = z < l.sz0 ? 0 : z >= l.sz1 ? 1 : x < l.sx0 ? 2 : 3;
        boolean ns = s.side <= 1;
        int[] ws = ns ? l.wallsX : l.wallsZ;
        s.a = ns ? x : z;
        int i = 0; while (i < ws.length && ws[i] < s.a) i++;
        boolean onWall = i < ws.length && ws[i] == s.a;
        s.idx = i;
        s.lo = i == 0 ? (ns ? l.bx0 : l.sz0 - 1) : ws[i - 1];
        s.hi = onWall ? s.a : i == ws.length ? (ns ? l.bx1 - 1 : l.sz1) : ws[i];
        if (onWall) s.lo = i == 0 ? (ns ? l.bx0 : l.sz0 - 1) : ws[i - 1];
        s.f0 = ns ? Math.max(s.lo + 1, l.sx0) : s.lo + 1;
        s.f1 = ns ? Math.min(s.hi - 1, l.sx1 - 1) : s.hi - 1;
        s.dc = (s.f0 + s.f1) / 2;
        s.u = s.a - s.lo; s.U = s.hi - s.lo - 1;
        switch (s.side) {
            case 0 -> { s.v = l.sz0 - 1 - z; s.Dm = l.sz0 - 2 - l.bz0; s.fF = 2; s.fU = 1; }
            case 1 -> { s.v = z - l.sz1; s.Dm = l.bz1 - 2 - l.sz1; s.fF = 0; s.fU = 1; }
            case 2 -> { s.v = l.sx0 - 1 - x; s.Dm = l.sx0 - 2 - l.bx0; s.fF = 1; s.fU = 2; }
            default -> { s.v = x - l.sx1; s.Dm = l.bx1 - 2 - l.sx1; s.fF = 3; s.fU = 2; }
        }
        s.frontLine = s.v == 0;
        s.front = s.frontLine && s.a >= s.f0 && s.a <= s.f1 && !onWall;
        s.wall = onWall || s.frontLine && !s.front;
        s.door = s.front && Math.abs(s.a - s.dc) <= 1;
        // 매장 종류: 층마다 섞은 순서로 돌려 이웃끼리 겹치지 않게, 15% 빈 가게(임대). 가운데 좁은 칸은 카페·화장품
        int ord = s.side * 13 + i;
        // v4 (요구 #130): 한 층에 같은 매장(브랜드)은 하나만 — 층의 모든 매장을 차례로 세어(rank) 섞은 순서에서 하나씩, 10곳 넘으면 임대
        int rank = i;
        for (int sd = 0; sd < s.side; sd++) rank += (sd <= 1 ? l.wallsX.length : l.wallsZ.length) + 1;
        int[] perm = {0, 4, 2, 7, 1, 9, 5, 3, 8, 6};
        int sh = (Noise.hash(k, 0, l.key, 1020) & 0x7fffffff) % 10;
        s.type = rank < 10 ? perm[(rank + sh) % 10] : 10;
        if (s.U <= 6 && s.type != 4 && s.type != 7) s.type = 10;                    // 좁은 칸은 카페·화장품만, 아니면 임대
        if (Noise.rnd(ord, k, l.key, 1021) < 0.15) s.type = 10;
        return s;
    }

    static short shopFloor(int type) {
        return switch (type) {
            case 0, 3, 4, 9 -> OAK_PLANKS;
            case 1, 8 -> DARK_PLANKS;
            case 2, 6, 7 -> SMOOTH_QUARTZ;
            case 5 -> B_VINYL_TILE;
            default -> CONC_LG;
        };
    }

    static void shop(int x, int z, L l, int k, int base, short[] col) {
        S s = shopAt(x, z, l, k);
        short band = new short[]{CONC_RED, CONC_BLUE, CONC_ORANGE, CONC_GREEN, CONC_CYAN, LINE_Y, BROWN_TC}[(Noise.hash(s.side * 13 + s.idx, k, l.key, 1002) & 0x7fffffff) % 7];
        if (s.wall) { for (int y = base + 1; y < base + FH; y++) set(col, y, CONC_W); return; }
        boolean intact = Facility.ok(l.bx0, l.bz0);
        if (s.front) {                                                               // 통유리 정면 + 가운데 3칸 문 (빈 가게는 셔터 반쯤)
            for (int y = base + 1; y < base + FH; y++) {
                short b = y == base + FH - 1 ? band : s.door && y <= base + 3 ? AIR : (Noise.rnd(x, y, z, 1003) < Facility.brk(0.3, intact) ? AIR : GLASS);
                if (s.door && y == base + 3 && s.type == 10) b = IRON_TRAPDOOR;
                set(col, y, b);
            }
            return;
        }
        set(col, base, shopFloor(s.type));
        // 천장 등: 매장 안 3칸마다
        if (Math.floorMod(s.u, 3) == 2 && Math.floorMod(s.v, 3) == 2) set(col, base + FH - 1, Noise.rnd(x, k, z, 1005) < (intact ? 0.5 : 0.15) ? CEIL_LIT[0] : CEIL[0]);
        furnish(s, x, z, k, base, col);
        if (get(col, base + 1) == AIR && !intact && Noise.value3(x / 3.0, k * 5 + 1, z / 3.0) > 0.85) set(col, base + 1, MOSS_CARPET);
    }

    /** 한 칸짜리 여러 높이 오브젝트 (이 칸이 원점) */
    static void one(short[] col, Obj.Kind k, int f, int base, int x, int z) { Obj.put(col, MIN, k, f, x, base + 1, z, x, z); }
    /** 로컬 (u0..u1, v0..v1) 사각형에 맞춰 */
    static void fitL(S s, short[] col, Obj.Kind k, int f, int u0, int v0, int u1, int v1, int y, int x, int z) {
        int[] p = s.world(u0, v0), q = s.world(u1, v1);
        putFit(col, k, f, Math.min(p[0], q[0]), Math.min(p[1], q[1]), Math.max(p[0], q[0]), Math.max(p[1], q[1]), y, x, z);
    }

    /**
     * 매장 집기 (로컬 좌표). 공통: 문에서 안쪽으로 3칸 폭 통로 비움, 계산대 = 오른쪽 안쪽 (U-1, Dm-1) 정면을 봄, 그 뒤·옆은 직원 자리.
     * 벽 진열대는 벽에 등을 대고 매장 안을 봄.
     */
    static void furnish(S s, int x, int z, int k, int base, short[] col) {
        int u = s.u, v = s.v, U = s.U, Dm = s.Dm, dc = s.dc - s.lo;
        if (v < 1 || v > Dm || u < 1 || u > U) return;
        boolean aisle = Math.abs(u - dc) <= 1;
        boolean big = U >= 7 && Dm >= 7;
        boolean staff = big && u >= U - 1 && v >= Dm - 1 || big && u == U && v >= Dm - 2;
        boolean counter = big && u == U - 1 && v == Dm - 1 && s.type != 4 && s.type != 5 && s.type != 10;
        if (counter) { one(col, Obj.SHOP_COUNTER, s.FR(), base, x, z); return; }
        if (staff && s.type != 4 && s.type != 5) return;
        boolean leftW = u == 1, rightW = u == U, backW = v == Dm;
        // 가운데 블록: 통로 양쪽, 벽 진열대에서 한 칸 띄움
        boolean inner = u >= 3 && u <= U - 2 && v >= 2 && v <= Dm - 2 && !aisle;
        switch (s.type) {
            case 0 -> {                                                              // 옷가게
                if (v == 1 && (u == dc - 3 || u == dc + 3)) { one(col, Obj.MANNEQUIN, s.FR(), base, x, z); return; }
                if (backW && u >= 2 && u <= 3) { one(col, Obj.FITTING_ROOM, s.FR(), base, x, z); return; }
                if ((leftW || rightW) && v >= 2 && v <= Dm - 1) { one(col, Obj.CLOTHES_WALL, leftW ? s.PU() : s.MU(), base, x, z); return; }
                if (backW && u >= 5 && u <= U - 2) { one(col, Obj.CLOTHES_WALL, s.FR(), base, x, z); return; }
                if (inner && Math.floorMod(v, 3) == 0) { rack(s, col, u, v, dc, U, base, x, z); return; }
                if (inner && Math.floorMod(v, 3) == 2 && v <= 3) set(col, base + 1, FOLD_TABLE[s.FR()]);
            }
            case 1 -> {                                                              // 신발
                if ((leftW || rightW) && v >= 2) { one(col, Obj.SHOE_WALL, leftW ? s.PU() : s.MU(), base, x, z); return; }
                if (backW && u >= 2 && u <= U - 2) { one(col, Obj.SHOE_WALL, s.FR(), base, x, z); return; }
                if (inner && Math.floorMod(v, 3) == 0 && Math.floorMod(u, 3) == 0) { one(col, Obj.SHOE_BENCH, u < dc ? s.PU() : s.MU(), base, x, z); return; }
                if (v == 1 && (u == dc - 3 || u == dc + 3)) set(col, base + 1, FOLD_TABLE[s.FR()]);
            }
            case 2 -> {                                                              // 전자
                if (backW && u >= 1 && u <= U - 2) { one(col, Obj.TV_WALL, s.FR(), base, x, z); return; }
                if ((leftW || rightW) && v >= 3 && v <= Dm - 1 && (v & 1) == 1) { one(col, Obj.TV_WALL, leftW ? s.PU() : s.MU(), base, x, z); return; }
                if (inner && Math.floorMod(v, 3) == 2 && Math.floorMod(u, 3) != 1) set(col, base + 1, TECH_TABLE[s.FR()]);
            }
            case 3 -> {                                                              // 서점
                if ((leftW || rightW) && v >= 2) { one(col, Obj.BOOK_SHELF, leftW ? s.PU() : s.MU(), base, x, z); return; }
                if (backW && u <= U - 2) { one(col, Obj.BOOK_SHELF, s.FR(), base, x, z); return; }
                if (inner && v >= 3) { int r = Math.floorMod(v - 3, 4); if (r == 0) { one(col, Obj.BOOK_SHELF, s.FR(), base, x, z); return; } if (r == 1) { one(col, Obj.BOOK_SHELF, s.BK(), base, x, z); return; } }
                if (v == 1 && (u == dc - 3 || u == dc + 3)) set(col, base + 1, BOOK_TABLE[s.FR()]);
            }
            case 4, 5 -> {                                                           // 카페 / 국수집
                if (v == Dm - 1 && u >= 2 && u <= U - 1) {
                    if (s.type == 4 && u == U - 1) one(col, Obj.PASTRY_CASE, s.FR(), base, x, z);
                    else one(col, s.type == 4 ? Obj.CAFE_COUNTER : Obj.KITCHEN_PASS, s.FR(), base, x, z);
                    return;
                }
                if (backW && Math.floorMod(u, 3) == 1 && u >= 2 && u <= U - 1) { set(col, base + 3, MENU_BOARD[s.FR()]); return; }
                if (backW) return;
                if (v == 1 && (u == 1 || u == U)) { set(col, base + 1, PLANTER_BOX[0]); return; }
                // 테이블: 3칸 × 3칸마다 하나 (의자 포함), 문 앞 통로·계산대 앞 한 줄 비움
                if (!aisle && v >= 2 && v <= Dm - 3 && Math.floorMod(v - 2, 3) == 0 && Math.floorMod(u - 1, 3) == 0) set(col, base + 1, CAFE_TABLE[s.fU]);
            }
            case 6 -> {                                                              // 장난감
                if ((leftW || rightW) && v >= 2) { one(col, Obj.TOY_SHELF, leftW ? s.PU() : s.MU(), base, x, z); return; }
                if (backW && u <= U - 2) { one(col, Obj.TOY_SHELF, s.FR(), base, x, z); return; }
                if (inner && Math.floorMod(v, 3) == 0) {
                    int b0 = u < dc ? 3 : dc + 2, b1 = u < dc ? dc - 2 : U - 2;
                    if (b1 - b0 < 1) return;
                    if (u == b0) one(col, Obj.GONDOLA_END, s.MU(), base, x, z);
                    else if (u == b1) one(col, Obj.GONDOLA_END, s.PU(), base, x, z);
                    else one(col, Obj.GONDOLA_SHELF, s.FR(), base, x, z);
                }
            }
            case 7 -> {                                                              // 화장품
                if ((leftW || rightW) && v >= 2) { one(col, Obj.BEAUTY_SHELF, leftW ? s.PU() : s.MU(), base, x, z); return; }
                if (backW && u <= U - 2) { one(col, Obj.BEAUTY_SHELF, s.FR(), base, x, z); return; }
                if (inner && Math.floorMod(v, 3) == 2 && Math.floorMod(u, 3) == 0) one(col, Obj.BEAUTY_TABLE, s.FR(), base, x, z);
            }
            case 8 -> {                                                              // 아웃도어·스포츠
                if ((leftW || rightW) && v >= 2) { one(col, Obj.SPORT_RACK, leftW ? s.PU() : s.MU(), base, x, z); return; }
                if (backW && u <= U - 2) { one(col, Obj.SHOE_WALL, s.FR(), base, x, z); return; }
                if (v == 1 && (u == dc - 3 || u == dc + 3)) { one(col, Obj.MANNEQUIN, s.FR(), base, x, z); return; }
                if (inner && Math.floorMod(v, 3) == 0) rack(s, col, u, v, dc, U, base, x, z);
            }
            case 9 -> {                                                              // 가구·생활용품: 거실·식탁 진열 묶음
                if ((leftW || rightW) && v >= 2 && (v & 1) == 0) { one(col, Obj.WARDROBE, leftW ? s.PU() : s.MU(), base, x, z); return; }
                if (backW && u <= U - 2) { if ((u & 1) == 0) one(col, Obj.FLOOR_LAMP, s.FR(), base, x, z); else one(col, Obj.NIGHTSTAND, s.FR(), base, x, z); return; }
                if (!inner) return;
                int r = Math.floorMod(v - 2, 5), b0 = u < dc ? 3 : dc + 2;
                int uu = u - b0;
                if (uu > 1) return;
                if (r == 0) fitL(s, col, Obj.COUCH, s.FR(), b0, v, b0 + 1, v, base + 1, x, z);
                else if (r == 2) one(col, Obj.DINING_CHAIR, s.FR(), base, x, z);
                else if (r == 3) fitL(s, col, Obj.DINING_TABLE, s.FR(), b0, v, b0 + 1, v, base + 1, x, z);
                else if (r == 4) one(col, Obj.DINING_CHAIR, s.BK(), base, x, z);
            }
            default -> {                                                             // 빈 가게 (임대): 상자·거미줄
                if (Noise.rnd(x, k, z, 1010) < 0.06) set(col, base + 1, CARDBOARD);
                else if (Noise.rnd(x, k, z, 1011) < 0.01) set(col, base + 1, TRASH[0]);
                if (Noise.rnd(x, k, z, 1012) < 0.05) set(col, base + FH - 1, COBWEB);
            }
        }
    }

    /** 옷걸이(2칸) 줄: 통로 양쪽 블록 안에서 2칸 놓고 1칸 띄움, 남는 한 칸은 옷 테이블 */
    static void rack(S s, short[] col, int u, int v, int dc, int U, int base, int x, int z) {
        int b0 = u < dc ? 3 : dc + 2, b1 = u < dc ? dc - 2 : U - 2;
        int r = Math.floorMod(u - b0, 3);
        if (r == 2) return;
        int u0 = u - r;
        if (u0 + 1 <= b1) fitL(s, col, Obj.CLOTHES_RACK, s.FR(), u0, v, u0 + 1, v, base + 1, x, z);
        else set(col, base + 1, FOLD_TABLE[s.FR()]);
    }

    // ------------------------------------------------------------------ 지붕
    static void roof(int x, int z, L l, boolean perim, short[] col) {
        if (l.atrium(x, z)) {
            int dz = Math.min(z - l.az0, l.az1 - 1 - z), ry = TOP + Math.min(dz, 4);
            set(col, TOP, AIR);
            boolean end = x == l.ax0 || x == l.ax1 - 1;
            if (end) for (int y = TOP; y < ry; y++) set(col, y, GLASS);
            boolean rib = Math.floorMod(x - l.ax0, 6) == 0;
            set(col, ry, rib ? IRON_BLOCK : (!Facility.ok(l.bx0, l.bz0) && (Noise.value3(x / 4.0, 11, z / 4.0) > 0.55 || Noise.rnd(x, 1, z, 1013) < 0.15) ? AIR : GLASS));
            return;
        }
        set(col, TOP, !Facility.ok(l.bx0, l.bz0) && Noise.value3(x / 6.0, 12, z / 6.0) > 0.8 ? AIR : CONC_G);
        if (perim) set(col, TOP + 1, CONC_LG);
        else if (Noise.rnd(x / 6, 7, z / 6, 1014) < 0.08 && Math.floorMod(x, 6) < 3 && Math.floorMod(z, 6) < 3) { set(col, TOP + 1, IRON_BLOCK); set(col, TOP + 2, IRON_TOP); }
        // 지붕이 무너진 곳 아래 3층 바닥에 이끼
        if (get(col, TOP) == AIR && get(col, TOP - FH + 1) == AIR && Noise.rnd(x, 2, z, 1015) < 0.6) set(col, TOP - FH + 1, MOSS_CARPET);
    }

    // ------------------------------------------------------------------ 에스컬레이터
    static void escalators(int x, int z, L l, short[] col) {
        for (int e = 0; e < 2; e++) {
            // 1→2층: 아트리움 남쪽에서 올라가 남쪽 복도(2층)로 / 정면(아래)은 북쪽
            Obj.put(col, MIN, Obj.ESCALATOR, 0, l.eA + e * 3, G + 1, l.az1 - 9, x, z);
            // 2→3층: 북쪽 복도(2층)에서 아트리움 위로 올라가 3층 다리로
            Obj.put(col, MIN, Obj.ESCALATOR, 0, l.eB + e * 3, G + FH + 1, l.az0 - 1, x, z);
        }
        // 2층 북쪽 복도의 난간 처리는 corridorDecor 뒤에 (복도 열)
        if (x >= l.sx0 && x < l.sx1 && z >= l.sz0 && z < l.sz1 && !l.atrium(x, z))
            for (int k = 1; k < NF; k++) if (get(col, G + k * FH + 1) == AIR) corridorRailing(x, z, l, k, G + k * FH, col);
    }
}
