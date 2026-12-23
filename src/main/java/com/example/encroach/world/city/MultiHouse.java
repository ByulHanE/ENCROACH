package com.example.encroach.world.city;

import com.example.encroach.world.city.CityBuild.Lot;
import com.example.encroach.world.geo.Obj;

import static com.example.encroach.world.city.Pal.*;

/**
 * 요구 #199-2 → #205 담양 담빛리 다가구주택 확장판 1.5배 (31×19 · 2층 · 4세대 U자 평면) — Estate 필지의 두 번째 양식 (정면 = 남쪽, 돌리지 않음).
 * 칸 · 오브젝트 = PlanData.DAMYANG (tools/plans). 좌우 윙(x0..9 · x21..30) 남북 박공 + 뒤 가운데 공동주방 매스(x9..21, z0..9) 동서 박공(낮게).
 * 가운데 앞 중정 데크(1층) · 일자 외부 돌계단(x10..13, 남쪽에서 북쪽으로 올라 2층 포치) · 오른쪽 윙 2층 앞 테라스. 동쪽 = 주차 4칸.
 * 높이: 바닥 y0, 1층 y1–6, 2층 바닥 y7 · y8–13, 천장 y14, 박공 지붕 y15~. 외벽: 크림 석재 패널, 창틀 · 난간 검정, 지붕 짙은 회색 징크.
 * 도면: tools/reference/expanded15/담양_다가구주택_확장판
 */
public final class MultiHouse {
    private MultiHouse() {}
    static final int G = CityPlan.GROUND, H = 22, BW = 31, BD = 19, M = 3;
    static void set(short[] col, int y, short b) { CityBuild.set(col, y, b); }

    static boolean fits(Lot L) { return L.x1 - L.x0 >= BW + 17 && L.z1 - L.z0 >= BD + 8; }

    record Site(int lx0, int lz0, int lx1, int lz1, int ox, int bx0, int bz0, int px0, boolean intact, int key) {}
    static Site site(Lot L) {
        int W = L.x1 - L.x0, D = L.z1 - L.z0;
        int ox = L.x0 + (W - (BW + 15)) / 2;
        int fy = Math.max(5, Math.min(10, D - BD - 2));                     // 앞마당 (외부계단 2칸 + 화단)
        int bz0 = L.z1 - fy - BD, bx0 = ox + 1;
        boolean intact = Noise.rnd(L.key, 5, 9, 1760) < CityBuild.INTACT;
        return new Site(L.x0, L.z0, L.x1, L.z1, ox, bx0, bz0, bx0 + BW + 2, intact, L.key);   // 주차 4칸 = 건물 동쪽 (칸 폭 3)
    }

    static void draw(Lot L, int x, int z, short[] col) {
        Site s = site(L);
        set(col, G, GRASS);
        for (int y = G + 1; y <= G + H; y++) set(col, y, AIR);
        int i = x - s.bx0, j = z - s.bz0;
        boolean in = i >= -M && i < BW + M && j >= -M && j < BD + M;
        boolean body = in && T.g(i, 0, j) >= 0;
        if (!body) yard(s, x, z, col);
        if (in) for (int y = 0; y < H; y++) {
            short v = T.g(i, y, j);
            if (v < 0) continue;
            if (!s.intact && (v == PANE_CLEAR[0] || v == PANE_CLEAR[1]) && Noise.rnd(x, y, z, 1767) < 0.3) v = AIR;
            set(col, G + y, v);
        }
        Estate.trees2(new int[][]{{s.lx1 - 3, s.lz0 + 3}, {s.lx0 + 3, s.lz0 + 3}}, new int[][]{{s.lx0 + 3, s.lz1 - 3}, {s.px0 + 6, s.lz0 + 6}}, x, z, col);
    }

    // ================================================================== 마당: 산울타리 · 판석 길 · 화단 · 주차 4칸
    static void yard(Site s, int x, int z, short[] col) {
        int cx = s.bx0 + 11;                                                   // 대문 = 외부계단 앞
        boolean park = x >= s.px0 && x < s.px0 + 12 && z >= s.lz1 - 8 && z < s.lz1 - 1;
        if (park) {
            set(col, G, ASPHALT);
            int k = x - s.px0;
            if (z == s.lz1 - 8 && k % 3 == 0) set(col, G, LINE_W);
            int bay = k / 3;
            if (z >= s.lz1 - 7 && z <= s.lz1 - 4 && k % 3 < 2 && Noise.rnd(s.key, bay, 0, 1761) < 0.5) {
                for (int fy = 1; fy <= 2; fy++) {
                    short o = Estate.obj(Obj.PARKED_SEDAN, 2, s.px0 + bay * 3, s.lz1 - 7, s.px0 + bay * 3 + 1, s.lz1 - 4, fy, x, z);
                    if (o >= 0) set(col, G + fy, o);
                }
            }
            return;
        }
        boolean edge = x == s.lx0 || x == s.lx1 - 1 || z == s.lz0 || z == s.lz1 - 1;
        boolean gate = z == s.lz1 - 1 && (Math.abs(x - cx) <= 1 || x >= s.px0 && x < s.px0 + 12);
        if (edge && !gate) {                                                   // 낮은 산울타리 (앞은 돌 화단 턱)
            if (z == s.lz1 - 1) set(col, G + 1, SB_SLAB);
            else { set(col, G + 1, LEAVES); if (Noise.rnd(x, 1, z, 1762) < 0.4) set(col, G + 2, LEAVES); }
            return;
        }
        if (Math.abs(x - cx) <= 1 && z >= s.bz0 + BD + 2) {                    // 판석 길 (대문 → 외부계단)
            double r = Noise.rnd(x, 2, z, 1763);
            set(col, G, r < 0.5 ? SIDEWALK : r < 0.8 ? CURB : STONEBRICK);
            return;
        }
        int i = x - s.bx0;
        if (z == s.bz0 + BD && (i >= 0 && i <= 8 || i >= 22 && i <= 30)) {        // 윙 앞 낮은 화단
            set(col, G, PODZOL);
            set(col, G + 1, i == 0 || i == 8 || i == 22 || i == 30 ? AZALEA_LEAVES : FLOWERS[Math.floorMod(Noise.hash(x, z, 2, 1764), FLOWERS.length)]);
            return;
        }
        if (Noise.rnd(x, 5, z, 1765) < (s.intact ? 0.03 : 0.12)) set(col, G + 1, SHORT_GRASS);
    }

    // ================================================================== 틀
    static final PlanHouse.T T = PlanHouse.build(spec(), 0, H - 1, M);
    static PlanHouse.Spec spec() {
        PlanHouse.Spec sp = new PlanHouse.Spec() {
            @Override void extra(PlanHouse.T t) { stair(t); roofs(t); }
        }.floors(PlanData.DAMYANG_F);
        sp.objs = PlanData.DAMYANG_O;
        sp.wallExt = SANDSTONE_S; sp.wallInt = CONC_W; sp.pillar = CONC_BLACK; sp.lintel = CONC_BLACK; sp.found = DS_BRICKS;
        sp.roof = SMOOTH_STONE_B; sp.roofParapet = false; sp.deck = SPRUCE_PLANKS; sp.terrace = SPRUCE_PLANKS; sp.rail = IRON_BARS;
        sp.floorMat.put('B', OAK_PLANKS); sp.floorMat.put('L', BIRCH_PLANKS); sp.floorMat.put('W', CALCITE); sp.floorMat.put('s', STONEBRICK);
        return sp;
    }
    /** 일자 외부 돌계단: x10..13, 남쪽(z20) y1 → 북쪽(z14) y7 = 2층 포치 높이. 동쪽에 검은 난간 */
    static void stair(PlanHouse.T t) {
        for (int x = 10; x <= 13; x++) {
            for (int k = 0; k <= 6; k++) {
                int z = BD + 1 - k, y = 1 + k;                                  // z20 → z14
                for (int yy = 1; yy < y; yy++) t.s(x, yy, z, STONEBRICK);
                t.s(x, y, z, t.dir(SB_STAIR, 0));
                for (int yy = y + 1; yy <= 13; yy++) t.s(x, yy, z, AIR);
            }
            t.s(x, 0, BD + 1, STONEBRICK); t.s(x, 0, BD, STONEBRICK);
        }
        for (int k = 0; k <= 6; k++) t.s(14, 2 + k, BD + 1 - k, IRON_BARS);
    }
    /** 박공 지붕 (짙은 회색 징크 = 심층암 타일): 좌우 윙은 남북 용마루, 가운데 매스는 동서 용마루 (낮게) */
    static void roofs(PlanHouse.T t) {
        gable(t, 0, 9, 0, wingEnd(t, 0, 9), true, 15);
        gable(t, 21, 30, 0, wingEnd(t, 21, 30), true, 15);
        gable(t, 10, 20, 0, 9, false, 14);
    }
    static int wingEnd(PlanHouse.T t, int x0, int x1) {
        int e = 0;
        for (int z = 0; z < BD; z++) for (int x = x0; x <= x1; x++) { short v = t.g(x, 13, z); if (v >= 0 && v != AIR) e = Math.max(e, z); }
        return e;
    }
    /** 박공: ridgeZ = 남북 용마루 (x 쪽으로 경사). 처마 1칸 내밈, 끝은 검은 띠 */
    static void gable(PlanHouse.T t, int x0, int x1, int z0, int z1, boolean ridgeZ, int y0) {
        int a0 = ridgeZ ? x0 - 1 : z0 - 1, a1 = ridgeZ ? x1 + 1 : z1 + 1;      // 경사 방향 범위 (처마 포함)
        int b0 = ridgeZ ? z0 - 1 : x0, b1 = ridgeZ ? z1 + 1 : x1;              // 용마루 방향 범위
        int half = (a1 - a0) / 2;
        for (int a = a0; a <= a1; a++) for (int b = b0; b <= b1; b++) {
            int x = ridgeZ ? a : b, z = ridgeZ ? b : a;
            int m = Math.min(a - a0, a1 - a); boolean ridge = m >= half;
            int y = y0 + m;
            int face = ridgeZ ? (a - a0 < a1 - a ? 1 : 3) : (a - a0 < a1 - a ? 2 : 0);
            boolean endB = b == b0 || b == b1;
            if (m == 0) t.s(x, y, z, CONC_BLACK);                              // 처마 끝 검은 띠
            else t.s(x, y, z, ridge ? DS_TILE_SLAB_B : t.dir(DS_TILE_STAIR, face));
            for (int yy = y0; yy < y; yy++) t.s(x, yy, z, endB ? (yy == y - 1 ? CONC_BLACK : SANDSTONE_S) : SMOOTH_STONE_B);   // 박공벽 · 다락 채움
        }
    }
}
