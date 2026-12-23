package com.example.encroach.world.city;

import com.example.encroach.world.city.CityPlan.Grid;
import com.example.encroach.world.city.TownGen.Meta;
import com.example.encroach.world.geo.Continent;
import com.example.encroach.world.geo.Places;
import com.example.encroach.world.geo.Obj;

import java.util.concurrent.ConcurrentHashMap;

import static com.example.encroach.world.city.Pal.*;

/**
 * 바닷가(·큰 호숫가) 도시의 항구.
 *  물 쪽: 땅에 붙은 물 블록마다 안벽(8칸) + 물로 뻗은 부두(폭 14, 간격 22). 부두마다 컨테이너 크레인(다리 4개·붐이 물 위로),
 *        컨테이너 더미, 계류 기둥, 부두 사이에 버려진 화물선(빨간 흘수선·녹, 선교, 갑판 컨테이너, 일부는 가라앉음).
 *  땅 쪽: 컨테이너 야적장(쌓인 컨테이너 + 레일 크레인 + 조명탑).
 * 부두는 세계 높이(도시 지면 = 안벽 높이), 야적장은 가상 지면 G 기준(다른 시설처럼 나중에 dy 만큼 올림).
 */
public final class Port {
    private Port() {}
    static final int MIN = CityPlan.MIN_Y, G = CityPlan.GROUND;
    static final int P = 36, PW = 14, QUAY = 8;
    static void set(short[] col, int y, short b) { CityBuild.set(col, y, b); }
    static short get(short[] col, int y) { return CityBuild.get(col, y); }

    static final short[] BOX = {CONC_RED, CONC_BLUE, CONC_ORANGE, CONC_GREEN, CONC_CYAN, LINE_Y, CONC_W, BROWN_TC};

    // ------------------------------------------------------------------ 물 블록이 어느 쪽 땅에 붙었나
    static final ConcurrentHashMap<Long, Integer> DIR = new ConcurrentHashMap<>();
    static int landDir(Places.City c, Meta m, Grid g, int bx, int bz) {
        long k = ((long) c.id << 42) ^ ((long) (bx & 0x1fffff) << 21) ^ (bz & 0x1fffff);
        return DIR.computeIfAbsent(k, q -> {
            Continent.Info in = new Continent.Info();
            int cx = g.ox() + bx * g.px() + g.px() / 2, cz = g.oz() + bz * g.pz() + g.pz() / 2;
            if (!wet(cx, cz, in)) return -1;
            int[][] nb = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
            for (int d = 0; d < 4; d++) {
                int nx = cx + nb[d][0] * g.px(), nz = cz + nb[d][1] * g.pz();
                int ex = cx + nb[d][0] * g.px() / 2, ez = cz + nb[d][1] * g.pz() / 2;      // 경계 바로 바깥도 땅이어야 함
                if (!wet(nx, nz, in) && !wet(ex + nb[d][0] * 3, ez + nb[d][1] * 3, in)) return d;
            }
            return -1;
        });
    }
    static boolean wet(int x, int z, Continent.Info in) {
        Continent.info(x, z, in);
        return in.water != Integer.MIN_VALUE && in.ground < in.water;
    }

    // ------------------------------------------------------------------ 물 위: 안벽·부두·크레인·배 (세계 높이)
    /** 물 열 하나 (자연 물 열을 먼저 만든 뒤 덧그림). 반환: 지표 높이 */
    public static int water(int x, int z, Places.City c, Meta m, Continent.Info nat, short[] col) {
        int g0 = Continent.column(x, z, col, nat);
        Grid g = new Grid(TownGen.CITY_GRID.px(), TownGen.CITY_GRID.pz(), TownGen.CITY_GRID.aw(), TownGen.CITY_GRID.sw(), m.ox, m.oz, 3);
        int bx = Math.floorDiv(x - g.ox(), g.px()), bz = Math.floorDiv(z - g.oz(), g.pz());
        int lx = Math.floorMod(x - g.ox(), g.px()), lz = Math.floorMod(z - g.oz(), g.pz());
        int dir = landDir(c, m, g, bx, bz);
        if (dir < 0) return g0;
        int u, a, Lu, La;
        switch (dir) {
            case 0 -> { u = lz; a = lx; Lu = g.pz(); La = g.px(); }
            case 2 -> { u = g.pz() - 1 - lz; a = lx; Lu = g.pz(); La = g.px(); }
            case 3 -> { u = lx; a = lz; Lu = g.px(); La = g.pz(); }
            default -> { u = g.px() - 1 - lx; a = lz; Lu = g.px(); La = g.pz(); }
        }
        int wl = nat.water, deck = Math.max(wl + 3, Fit.hi(c, g.ox() + bx * g.px() + g.px() / 2.0, g.oz() + bz * g.pz() + g.pz() / 2.0)), key = Noise.hash(bx, bz, c.id, 970);
        boolean alongX = dir == 0 || dir == 2;                               // 부두가 뻗는 방향이 z 축이면 가로(옆) 방향은 x
        // 부두 번호와 부두 안 가로 위치
        int ar = a - 4, pi = Math.floorDiv(ar, P), pa = Math.floorMod(ar, P);
        int nPier = (La - 8 - PW) / P + 1;
        boolean pierOk = ar >= 0 && pi < nPier;
        boolean onPier = pierOk && pa < PW && u < Lu - 6;
        boolean quay = u < QUAY;
        int ret = g0;
        if (quay || onPier) {
            boolean edge = (quay && u == QUAY - 1 && !onPier) || (onPier && (pa == 0 || pa == PW - 1 || u == Lu - 7));
            set(col, deck - 1, CONC_G);
            set(col, deck, Noise.value3(x / 5.0, 3, z / 5.0) > 0.8 ? (Noise.rnd(x, 0, z, 971) < 0.5 ? MOSS : GRAVEL) : CONC_LG);
            if (edge) { set(col, deck - 1, DS_TILES); set(col, deck - 2, DS_TILES); }
            boolean pile = Math.floorMod(u, 6) == 0 && (onPier ? Math.floorMod(pa, 6) == 0 || pa == PW - 1 : Math.floorMod(a, 6) == 0);
            if (pile || edge && Math.floorMod(u + a, 3) == 0) for (int y = nat.ground + 1; y <= deck - 2; y++) set(col, y, CONC_LG);
            for (int y = deck + 1; y <= deck + 40; y++) set(col, y, AIR);
            if (edge && Math.floorMod(u + a, 9) == 4) set(col, deck + 1, MOORING_BOLLARD[0]);
            else if (Noise.rnd(x, 5, z, 972) < 0.02) set(col, deck + 1, SHORT_GRASS);
            if (onPier) containersOnPier(col, deck, pa, u, Lu, key + pi, x, z, a, dir);
            ret = deck;
        }
        // 크레인: 이 부두(pi) + 옆 부두(pi+1)의 뒤쪽 팔
        if (pierOk) crane(col, deck, pa, u, Lu, key + pi * 31);
        if (ar >= 0 && pi + 1 < nPier) crane(col, deck, pa - P, u, Lu, key + (pi + 1) * 31);
        // 부두 사이 배
        if (pierOk && pa >= PW && 4 + pi * P + P <= La && Noise.rnd(key, pi, 3, 973) < 0.45) ship(col, wl, pa - PW - 4, u, Lu, key + pi * 7, alongX, x, z, a, dir);
        return ret;
    }

    /** (u, a) 좌표 → 세계 (x, z): 지금 칸 (x, z, u, a) 기준 */
    static int[] wUA(int x, int z, int u, int a, int dir, int uu, int aa) {
        int du = uu - u, da = aa - a;
        return switch (dir) {
            case 0 -> new int[]{x + da, z + du};
            case 2 -> new int[]{x + da, z - du};
            case 3 -> new int[]{x + du, z + da};
            default -> new int[]{x - du, z + da};
        };
    }
    /** (u0..u1, a0..a1) 사각형에 컨테이너 한 개 */
    static void boxUA(short[] col, int x, int z, int u, int a, int dir, int u0, int u1, int a0, int a1, int y, int seed) {
        int[] p = wUA(x, z, u, a, dir, u0, a0), q = wUA(x, z, u, a, dir, u1, a1);
        Obj.container(col, MIN, Math.min(p[0], q[0]), Math.min(p[1], q[1]), Math.max(p[0], q[0]), Math.max(p[1], q[1]), y, seed, x, z);
    }

    /** 부두 위 컨테이너 더미: 가로 4칸(3 + 통로) × 길이 8칸(6 + 통로), 0~2단 */
    static void containersOnPier(short[] col, int deck, int pa, int u, int Lu, int key, int x, int z, int a, int dir) {
        if (pa < 3 || pa > PW - 4 || u < 12 || u > Lu - 12) return;
        int u0 = craneU(Lu, key);
        if (u >= u0 - 3 && u <= u0 + 13) return;
        int row = (pa - 3) / 4, ra = (pa - 3) % 4;
        if (ra == 3) return;
        int su = (u - 12) / 8, ru = (u - 12) % 8;
        if (ru >= 6) return;
        int cu0 = 12 + su * 8, ca0 = a - pa + 3 + row * 4;
        if (cu0 + 5 > Lu - 12 || cu0 + 5 >= u0 - 3 && cu0 <= u0 + 13) return;                 // 컨테이너 전체가 들어갈 때만
        int stack = Noise.hash(row, su, key, 974) & 3;
        for (int k = 0; k < Math.min(stack, 3); k++)
            boxUA(col, x, z, u, a, dir, cu0, cu0 + 5, ca0, ca0 + 2, deck + 1 + k * 3, Noise.hash(row, su * 4 + k, key, 975));
    }

    static int craneU(int Lu, int key) { return 16 + (int) (Noise.rnd(key, 1, 2, 976) * Math.max(1, Lu - 46)); }

    /** 컨테이너 크레인: 다리 4개, 꼭대기 들보가 물 쪽으로 붐을 뻗음 (pa: 부두 기준 가로 위치) */
    static void crane(short[] col, int deck, int pa, int u, int Lu, int key) {
        int u0 = craneU(Lu, key);
        if (u < u0 || u > u0 + 10 || pa < -9 || pa > PW + 20) return;
        int du = u - u0;
        boolean legU = du <= 1 || du >= 9, legA = pa >= 0 && pa <= 1 || pa >= PW - 2 && pa <= PW - 1;
        short paint = Noise.rnd(key, 2, 3, 977) < 0.5 ? CONC_RED : CONC_BLUE;
        int top = deck + 28;
        if (legU && legA) {
            for (int y = deck + 1; y <= top; y++) set(col, y, Noise.value3(pa * 0.7, y / 3.0, u * 0.7 + key) > 0.78 ? BROWN_TC : paint);
            if (du == 0 || du == 10) set(col, deck + 1, CONC_G);
        }
        if ((du == 0 || du == 10) && legA && (pa == 0 || pa == PW - 1)) for (int y = deck + 10; y <= deck + 11; y++) set(col, y, paint);
        if (legU && !legA && pa > 1 && pa < PW - 2 && (Math.floorMod(pa, 4) == 0)) set(col, deck + 12, IRON_BARS);
        if (legU) for (int y = top - 1; y <= top + 1; y++) set(col, y, y == top + 1 && Noise.rnd(pa, y, u, 978) < 0.15 ? AIR : paint);   // 붐·뒤 팔 들보
        if (legA && pa >= 0 && pa < PW) set(col, top + 1, paint);
        if (pa >= 2 && pa <= PW - 3 && du >= 2 && du <= 8) {                // 기계실
            for (int y = top + 2; y <= top + 6; y++) set(col, y, (y == top + 4 && (du == 2 || du == 8 || pa == 2 || pa == PW - 3)) ? GLASS_GR : CONC_W);
        }
        if (pa >= PW + 10 && pa <= PW + 12 && du >= 4 && du <= 6) {           // 트롤리 + 매단 집게
            set(col, top - 2, IRON_BLOCK);
            if (pa == PW + 11 && du == 5) for (int y = top - 10; y <= top - 3; y++) set(col, y, CHAIN);
        }
        if (pa >= PW + 9 && pa <= PW + 13 && du >= 3 && du <= 7) set(col, top - 11, LINE_Y);
    }

    /** 버려진 화물선 (hp: 배 가로 0..13, u: 길이 방향) */
    static void ship(short[] col, int wl, int hp, int u, int Lu, int key, boolean alongX, int x, int z, int a, int dir) {
        int len = Lu - 26, lv = u - 10;
        if (lv < 0 || lv >= len || hp < -1 || hp > 14) return;
        double hw = 7;
        if (lv > len - 16) hw = 7 * Math.sqrt(Math.max(0, 1 - Math.pow((lv - (len - 16)) / 16.0, 2)));   // 뱃머리
        if (lv < 2) hw = 6.2 + lv * 0.4;
        double off = Math.abs(hp - 6.5);
        if (off >= hw) return;
        boolean wall = off >= hw - 1.2;
        int sink = Noise.rnd(key, 4, 4, 979) < 0.3 ? 4 : 0;
        int keel = wl - 6 - sink, deckY = wl + 4 - sink;
        for (int y = keel; y <= deckY; y++) {
            short b;
            if (wall || y == keel) {
                b = y < wl - sink + 1 ? RED_TC : (y >= deckY - 1 ? CONC_W : CONC_G);
                if (Noise.value3(u / 3.0, y / 2.0, hp / 3.0 + key) > 0.72) b = BROWN_TC;
            } else b = y <= wl ? WATER : AIR;
            set(col, y, b);
        }
        if (!wall) set(col, deckY, Noise.value3(u / 4.0, 1, hp / 4.0 + key) > 0.82 ? AIR : CONC_G);
        // 선교 (뒤쪽)
        if (lv >= 2 && lv <= 10 && hp >= 1 && hp <= 12) {
            boolean w2 = lv == 2 || lv == 10 || hp == 1 || hp == 12;
            for (int y = deckY + 1; y <= deckY + 12; y++) {
                short b = w2 ? CONC_W : AIR;
                if (w2 && (y == deckY + 10 || y == deckY + 6) && Noise.rnd(u, y, hp, 980) < 0.7) b = GLASS_GR;
                if (y == deckY + 12 || (y == deckY + 4 || y == deckY + 8) && !w2) b = CONC_W;
                set(col, y, b);
            }
            if (lv == 6 && hp == 6) for (int y = deckY + 13; y <= deckY + 18; y++) set(col, y, IRON_BARS);
            if (lv == 4 && hp == 9) for (int y = deckY + 13; y <= deckY + 16; y++) set(col, y, y < deckY + 16 ? CONC_RED : CONC_G);     // 굴뚝
        }
        // 갑판 컨테이너
        if (lv >= 14 && lv < len - 18 && hp >= 1 && hp <= 12 && !wall) {
            int row = (hp - 1) / 4, ra = (hp - 1) % 4, su = (lv - 14) / 7, ru = (lv - 14) % 7;
            int cl0 = 14 + su * 7;
            if (ra < 3 && ru < 6 && cl0 + 5 < len - 18) {
                int stack = Noise.hash(row, su, key, 981) % 3;
                int ch0 = 1 + row * 4;
                for (int k = 0; k < Math.max(0, stack); k++)
                    boxUA(col, x, z, u, a, dir, cl0 + 10, cl0 + 15, a - hp + ch0, a - hp + ch0 + 2, deckY + 1 + k * 3, Noise.hash(row, su * 3 + k, key, 982));
            }
        }
    }

    // ------------------------------------------------------------------ 땅 위: 컨테이너 야적장 (가상 지면 G)
    static void yard(int x, int z, int x0, int z0, int x1, int z1, int key, short[] col) {
        set(col, G, ASPHALT);
        if (x < x0 || x >= x1 || z < z0 || z >= z1) {
            set(col, G, SIDEWALK);
            // v4 5단계: 야적장 둘레 보안 담장 (철망 2칸 + 가시철선), 남북 담은 차로 자리에 출입문
            boolean ring = (x == x0 - 1 || x == x1) && z >= z0 - 1 && z <= z1 || (z == z0 - 1 || z == z1) && x >= x0 - 1 && x <= x1;
            boolean gate = (z == z0 - 1 || z == z1) && x >= x0 && x < x1 && ((x - x0) / 4) % 6 == 5;
            if (ring && !gate) { set(col, G + 1, CHAIN_LINK); set(col, G + 2, CHAIN_LINK); set(col, G + 3, BARBED); }
            return;
        }
        int lx = x - x0, lz = z - z0;
        if (Math.floorMod(lx, 4) == 0 && Math.floorMod(lz, 14) == 13) set(col, G, LINE_Y);
        if (Noise.value3(x / 6.0, 9, z / 6.0) > 0.82) set(col, G, Noise.rnd(x, 1, z, 983) < 0.5 ? GRAVEL : MOSS);
        // 줄 (가로 4칸 = 컨테이너 3 + 통로 1), 세로 14칸 = 컨테이너 6 × 2 + 통로 2 / 6줄마다 차로
        int row = lx / 4, ra = lx % 4, su = lz / 14, ru = lz % 14;
        boolean lane = (row % 6 == 5);
        if (!lane && ra < 3 && ru < 12) {
            int slot = su * 2 + ru / 6, stack = Noise.hash(row, slot, key, 984) % 5;
            int cx0 = x0 + row * 4, cz0 = z0 + su * 14 + (ru / 6) * 6;
            for (int k = 0; k < Math.max(0, stack); k++)
                Obj.container(col, MIN, cx0, cz0, cx0 + 2, cz0 + 5, G + 1 + k * 3, Noise.hash(row, slot * 5 + k, key, 985), x, z);
        }
        // 레일 크레인 (야적장 가로질러): 다리 줄 두 개
        // 다리는 차로 칸에만 (컨테이너를 뚫지 않게), 들보는 4단 위
        int gx = Math.floorMod(lx - 21, 24), gz = Math.floorMod(lz + 7, 56);
        if (gz <= 1 && (gx == 0 || gx == 23)) for (int y = G + 1; y <= G + 17; y++) set(col, y, CONC_ORANGE);
        if (gz <= 1) set(col, G + 17, CONC_ORANGE);
        if (gz == 0 && gx == 11) for (int y = G + 14; y <= G + 16; y++) set(col, y, CHAIN);
        // 조명탑: 차로 가운데 + 줄 사이 통로 (받침 + 기둥 19칸 + 3×3 투광등 머리)
        int mx = Math.floorMod(lx, 24) - 21, mz = Math.floorMod(lz, 42) - 12;
        if (mx == 0 && mz == 0) {
            set(col, G + 1, MAST_BASE[0]);
            for (int y = G + 2; y <= G + 20; y++) set(col, y, MAST_POLE[0]);
        }
        if (Math.abs(mx) <= 1 && Math.abs(mz) <= 1) Obj.putFit(col, MIN, Obj.MAST_HEAD, 0, x - mx - 1, z - mz - 1, x - mx + 1, z - mz + 1, G + 21, x, z);
    }
}
