package com.example.encroach.world.city;

import com.example.encroach.world.geo.Obj;

import static com.example.encroach.world.city.Pal.*;

/**
 * 공원 v2 (소공원·블록 공원 공통): 산울타리 테두리(입구는 트임), 십자 산책로(큰 공원은 둘레 순환로도),
 * 큰 공원은 한 구석에 연못(수련·자갈 둑), 꽃밭·관목 무리(잡음으로 불규칙), 가로등 기둥 몇 개.
 * 벤치는 공원 크기에 맞춰 적게: 작은 공원 2개, 큰 공원 4~6개 (모두 길을 보고, 두 칸 같은 원점).
 * 나무는 장식 단계에서 잔디 위에 불규칙하게 심음.
 */
public final class Parks {
    private Parks() {}
    static final int G = CityPlan.GROUND;
    static void set(short[] col, int y, short b) { CityBuild.set(col, y, b); }

    public static void green(int x, int z, int x0, int z0, int x1, int z1, int key, short[] col) {
        int W = x1 - x0, D = z1 - z0, lx = x - x0, lz = z - z0;
        int cx = x0 + W / 2, cz = z0 + D / 2;
        int md = Math.min(W, D);
        boolean big = md >= 26;
        int pw = big ? 1 : 0;
        set(col, G, GRASS);
        boolean pathX = Math.abs(z - cz) <= pw, pathZ = Math.abs(x - cx) <= pw;               // 동서 길 / 남북 길
        double rx = W / 2.0 - 5, rz = D / 2.0 - 5;
        double ring = big ? Math.hypot((x - (x0 + W / 2.0)) / rx, (z - (z0 + D / 2.0)) / rz) : 9;
        boolean pathR = big && Math.abs(ring - 1) * Math.min(rx, rz) < 0.9;
        // 연못: 큰 공원의 북동쪽 사분면
        double px = x0 + W * 0.72, pz = z0 + D * 0.28, pr = md * 0.14;
        double pd = big ? Math.hypot(x - px, (z - pz) * 1.2) : 99;
        boolean edge = lx == 0 || lz == 0 || lx == W - 1 || lz == D - 1;
        boolean path = pathX || pathZ || pathR;
        if (pd < pr) {                                                                          // 연못
            set(col, G, WATER); set(col, G - 1, DIRT);
            if (pd < pr - 2) set(col, G - 1, WATER);
            if (Noise.rnd(x, 7, z, 2101) < 0.1 && pd < pr - 1) set(col, G + 1, LILY_PAD);
            return;
        }
        if (pd < pr + 1.2) { set(col, G, Noise.rnd(x, 8, z, 2102) < 0.5 ? GRAVEL : SAND); return; }   // 둑
        if (path) { set(col, G, big && pathR ? GRAVEL : B_TERRAZZO); }
        if (edge) { if (!path) set(col, G + 1, LEAVES); return; }                              // 산울타리 (길 입구는 트임)
        if (path) {
            // 가로등 기둥: 길 교차 근처와 순환로 몇 곳
            boolean post = (Math.abs(x - cx) == pw + 1 && Math.abs(z - cz) == pw + 1 && (x > cx) == (z > cz));
            if (post) { set(col, G + 1, IRON_BARS); set(col, G + 2, IRON_BARS); set(col, G + 3, LANTERN); }
            return;
        }
        // 벤치: 동서 길 남쪽 가장자리, 길이의 1/4·3/4 지점 (북쪽=길을 봄). 큰 공원은 남북 길 동쪽에도
        int bz = cz + pw + 1;
        int[] bxs = {x0 + W / 4, x0 + 3 * W / 4};
        for (int bx : bxs) {
            if (z == bz && (x == bx || x == bx + 1) && !(Math.abs(bx - cx) <= pw + 1)) {
                Roads.putCovering(col, Obj.BENCH, 0, new int[][]{{bx, bz}, {bx + 1, bz}}, x, z);
                return;
            }
        }
        if (big) {
            int bx2 = cx + pw + 1;
            int[] bzs = {z0 + D / 4, z0 + 3 * D / 4};
            for (int b2 : bzs) if (x == bx2 && (z == b2 || z == b2 + 1) && Math.abs(b2 - cz) > pw + 1) {
                Roads.putCovering(col, Obj.BENCH, 3, new int[][]{{bx2, b2}, {bx2, b2 + 1}}, x, z);
                return;
            }
        }
        if (z == bz && x == bxs[0] + 3) { set(col, G + 1, STREET_TRASHCAN[0]); return; }      // 벤치 옆 쓰레기통 하나
        // 꽃밭·관목 무리 (불규칙), 길에서 한 칸 띄움
        boolean nearPath = Math.abs(z - cz) <= pw + 1 || Math.abs(x - cx) <= pw + 1 || big && Math.abs(ring - 1) * Math.min(rx, rz) < 2;
        double f = Noise.value3(x / 5.0, key * 0.13, z / 5.0), sh = Noise.value3(x / 7.0 + 31, key * 0.17, z / 7.0);
        if (!nearPath && f > 0.66) { set(col, G + 1, FLOWERS[Math.floorMod(Noise.hash(x / 4, z / 4, key, 2103), FLOWERS.length)]); return; }
        if (!nearPath && sh > 0.74) { set(col, G + 1, sh > 0.82 ? AZALEA_LEAVES : LEAVES); return; }
        if (Noise.rnd(x, 9, z, 2104) < 0.05) set(col, G + 1, Noise.rnd(x, 10, z, 2105) < 0.5 ? SHORT_GRASS : FERN_PLANT);
    }

    // ================================================================== 대공원 (v3: 시카고로 옮긴 맨해튼식 공원)
    /** 로컬 좌표 px -330..329, pz -550..549 (가운데 0,0). 660 × 1100 */
    static final int GW = 330, GD = 550;
    static double resE(int px, int pz) { double ex = px / 170.0, ez = (pz + 30) / 100.0; return ex * ex + ez * ez + 0.06 * Noise.simplex(px / 60.0, pz / 60.0); }
    static double lakeR(int px, int pz) { return Math.hypot(px + 130, pz - 300) / (72 * (1 + 0.22 * Noise.simplex(px / 45.0 + 4, pz / 45.0))); }
    static double pondR(int px, int pz) { return Math.hypot(px - 190, pz + 380) / (44 * (1 + 0.18 * Noise.simplex(px / 30.0, pz / 30.0 + 7))); }
    static double lawnE(int px, int pz) { double ex = px / 115.0, ez = (pz + 330) / 62.0; return ex * ex + ez * ez; }
    static double driveD(int px, int pz) { double ex = px / 292.0, ez = pz / 505.0; return (Math.sqrt(ex * ex + ez * ez) - 1) * 300; }
    static boolean grandPath(int px, int pz) { return Math.abs(Noise.simplex(px / 75.0, pz / 75.0)) < 0.035 || Math.abs(Noise.simplex(px / 52.0 + 11, pz / 52.0)) < 0.025; }
    static boolean mallAxis(int px, int pz) { return pz >= 90 && pz <= 232 && Math.abs(px) <= 6; }

    public static void grand(int px, int pz, short[] col) {
        int edge = Math.min(Math.min(px + GW, GW - 1 - px), Math.min(pz + GD, GD - 1 - pz));
        set(col, G, GRASS);
        // 담장 (낮은 돌담 + 문)
        if (edge <= 1) {
            boolean gate = (pz < -GD + 2 || pz > GD - 3) ? Math.floorMod(px + 60, 120) < 8 : Math.floorMod(pz + 55, 110) < 8;
            set(col, G, SIDEWALK);
            if (edge == 0 && !gate) { set(col, G + 1, STONEBRICK); set(col, G + 2, STONE_BR_SLAB); }
            return;
        }
        if (edge <= 5) { set(col, G, (px + pz) % 9 == 0 ? STONEBRICK : SIDEWALK); return; }       // 둘레 산책 보도
        // 공원 순환 차도
        double dd = driveD(px, pz);
        if (Math.abs(dd) < 3) { set(col, G, Math.abs(dd) > 2.4 ? LINE_W : CityBuild.patch(px, pz, ASPHALT)); return; }
        // 저수지 + 둘레 달리기 길 + 철책
        double e = resE(px, pz);
        if (e < 1) { water(col, (int) (2 + 5 * Math.min(1, (1 - e) * 4)), SAND); return; }
        if (e < 1.012) { set(col, G, GRAVEL); set(col, G + 1, IRON_FENCE); set(col, G + 2, IRON_FENCE); return; }
        if (e < 1.07) { set(col, G, GRAVEL); return; }
        // 호수 (남서) + 아치 돌다리
        double lr = lakeR(px, pz);
        boolean bridge = Math.abs(pz - 300) <= 2 && px > -215 && px < -45;
        if (bridge) {
            double t = (px + 130) / 85.0; int deck = G + (int) Math.round(4 * (1 - t * t));
            boolean rail = Math.abs(pz - 300) == 2;
            if (lr < 1) water(col, 3, DIRT);
            for (int y = G + 1; y < deck - 1; y++) set(col, y, AIR);
            set(col, deck - 1, STONEBRICK); set(col, deck, rail ? STONEBRICK : STONE_BR_SLAB);
            if (rail) set(col, deck + 1, STONE_BR_SLAB);
            if (Math.abs(px + 130) % 28 == 0 && lr < 1) for (int y = G - 3; y < deck - 1; y++) set(col, y, STONEBRICK);   // 교각
            return;
        }
        if (lr < 1) { water(col, (int) (1 + 4 * Math.min(1, (1 - lr) * 3)), DIRT); if (lr < 0.97 && Noise.rnd(px, 3, pz, 2101) < 0.035) set(col, G + 1, LILY_PAD); return; }
        if (lr < 1.06) { set(col, G, Noise.rnd(px, 1, pz, 2102) < 0.5 ? STONE : GRAVEL); if (Noise.rnd(px, 2, pz, 2103) < 0.25) set(col, G + 1, STONE); return; }
        double pr = pondR(px, pz);
        if (pr < 1) { water(col, (int) (1 + 3 * Math.min(1, (1 - pr) * 3)), DIRT); if (Noise.rnd(px, 3, pz, 2104) < 0.05) set(col, G + 1, LILY_PAD); return; }
        if (pr < 1.07) { set(col, G, GRAVEL); return; }
        // 대잔디밭 (나무 없음) + 둘레 길
        double le = lawnE(px, pz);
        if (le < 1) return;
        if (le < 1.05) { set(col, G, GRAVEL); return; }
        // 산책로 몰 (가로수 두 줄 사이 넓은 석회석 길) + 분수 광장
        double rf = Math.hypot(px, pz - 252);
        if (rf < 20) {
            set(col, G, ((int) rf) % 5 == 0 ? B_GRANITE_ROSE : B_LIMESTONE);
            if (rf < 7.5) {
                if (rf >= 6.5) { set(col, G + 1, STONE_SLAB); }
                else { set(col, G, STONEBRICK); set(col, G + 1, WATER); }
                if (rf < 1.6) { set(col, G + 1, STONEBRICK); set(col, G + 2, STONEBRICK); set(col, G + 3, rf < 0.8 ? WATER : STONE_SLAB); }
            }
            // 분수 둘레 벤치 넷 (분수를 봄)
            int[][] bs = {{-1, 238, 2}, {-1, 265, 0}, {-14, 251, 1}, {13, 251, 3}};
            for (int[] b : bs) {
                int[][] cells = b[2] == 0 || b[2] == 2 ? new int[][]{{b[0], b[1]}, {b[0] + 1, b[1]}} : new int[][]{{b[0], b[1]}, {b[0], b[1] + 1}};
                int f = b[2];
                int[][] o = f == 2 ? cells : f == 0 ? new int[][]{cells[1], cells[0]} : f == 1 ? cells : new int[][]{cells[1], cells[0]};
                Roads.putCovering(col, Obj.BENCH, f, o, px, pz);
            }
            return;
        }
        if (mallAxis(px, pz)) { set(col, G, Math.abs(px) == 6 ? STONEBRICK : B_LIMESTONE); return; }
        // 구불구불한 산책로
        if (grandPath(px, pz)) { set(col, G, PATH); return; }
        // 바위 노두
        double rk = Noise.fbm(px / 55.0 + 9, pz / 55.0, 3);
        if (rk > 0.56) {
            int hgt = (int) ((rk - 0.56) * 16);
            for (int y = G; y <= G + hgt; y++) set(col, y, Noise.rnd(px, y, pz, 2105) < 0.3 ? MOSSY_COBBLE : STONE);
            if (hgt == 0) set(col, G, STONE);
            return;
        }
        // 길가 등불 (24칸 격자에 하나, 길 바로 옆)
        if (spot(px, pz, 24) && Math.abs(Noise.simplex(px / 75.0, pz / 75.0)) < 0.06) {
            for (int y = G + 1; y <= G + 3; y++) set(col, y, IRON_BARS);
            set(col, G + 4, LANTERN);
            return;
        }
        // 꽃밭·관목 (잡음 무리)
        double fl = Noise.simplex(px / 18.0 + 3, pz / 18.0);
        if (fl > 0.78 && Noise.rnd(px, 4, pz, 2106) < 0.4) set(col, G + 1, FLOWERS[Math.floorMod(Noise.hash(px / 7, pz / 7, 0, 2107), FLOWERS.length)]);
        else if (fl < -0.8 && Noise.rnd(px, 5, pz, 2108) < 0.5) set(col, G + 1, AZALEA_LEAVES);
    }
    /** 격자 칸마다 한 자리 (CityDecor.treeSpot 과 같은 규칙 — 마크 없이 쓰려고 복사) */
    static boolean spot(int x, int z, int cell) {
        int cx = Math.floorDiv(x, cell), cz = Math.floorDiv(z, cell);
        int h = Noise.hash(cx, cz, cell, 1950);
        int ox = Math.floorMod(h, cell - 2) + 1, oz = Math.floorMod(h >> 8, cell - 2) + 1;
        return x - cx * cell == ox && z - cz * cell == oz && (h >> 16 & 7) < 6;
    }
    static void water(short[] col, int depth, short bed) {
        for (int y = G - depth + 1; y <= G; y++) set(col, y, WATER);
        set(col, G - depth, bed);
    }
    /** 장식 단계: 대공원 나무 자리 (숲은 빽빽하게, 잔디밭·몰 중앙은 비움, 몰 양옆 가로수 줄) */
    static boolean grandTree(int px, int pz) {
        if (pz >= 90 && pz <= 232 && Math.abs(px) == 9) return Math.floorMod(pz, 8) == 0;
        if (lawnE(px, pz) < 1.15 || Math.hypot(px, pz - 252) < 24 || Math.abs(px) < 12 && pz >= 80 && pz <= 240) return false;
        return spot(px, pz, 6);
    }
}
