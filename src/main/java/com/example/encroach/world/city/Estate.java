package com.example.encroach.world.city;

import com.example.encroach.world.city.CityBuild.Lot;
import com.example.encroach.world.geo.Obj;

import static com.example.encroach.world.city.Pal.*;

/**
 * 요구 #199 → #205 정읍 비봉리 단독주택 확장판 1.5배 (양옥 본채 25×16 · 2층 + 한옥 별채 19×17 도면) — 교외 · 마을의 드문 넓은 필지
 * (남쪽이 길인 줄만, 정면 = 남쪽 — 도면 남쪽과 같아서 돌리지 않음). 칸 · 오브젝트 = PlanData.JEONGEUP / JEONGEUP_ANNEX (tools/plans).
 *
 * 배치 (필지 가운데 48칸 폭 기준):
 *  ┌ 낮은 돌담 (필지 둘레, 남쪽 대문 3칸 + 문기둥 등) ─────────────────────────────────┐
 *  │  본채 25×16 (u 1..25)          2칸 띄움     한옥 별채 몸채 13×8 + 툇마루 (u 31..43, 처마 +2) │
 *  │  판석 길: 대문 → 본채 현관, 갈래 → 별채 툇마루 / 소나무 · 단풍나무 · 석등 · 장독대                  │
 *  └───────────────────────────────────────────────────────────────────────────┘
 * 본채 높이: 바닥 y0, 1층 y1–6, 2층 바닥 y7 · y8–13, 지붕 y14 + 파라펫 y15. 별채: 기단 y0, 마루 y1, 벽 y2–7, 기와 y8~.
 * 도면: tools/reference/expanded15/정읍_단독주택_확장판
 */
public final class Estate {
    private Estate() {}
    static final int G = CityPlan.GROUND, H = 17;
    static void set(short[] col, int y, short b) { CityBuild.set(col, y, b); }
    static short get(short[] col, int y) { int i = y - CityPlan.MIN_Y; return i >= 0 && i < col.length ? col[i] : AIR; }

    /** 저택 필지가 나오는 비율 (남쪽 길 줄의 교외·마을 필지마다) */
    static final double CHANCE = 0.035;
    /** 저택 필지 폭 · 깊이 (확장판 1.5배: 본채 · 별채 · 처마 · 마당이 다 들어감) */
    static final int MIN_W = 52, MIN_D = 28;

    /** Urban.lot 에서 필지 폭을 뽑을 때: 이 자리를 저택 필지로 할지 */
    static boolean roll(int bx, int bz, int row, int i, int key) { return Noise.rnd(bx * 13 + row, bz, i, 1741 + key) < CHANCE; }
    /** 셋에 하나는 넓은 필지 (74칸 — 깊이가 되면 김제 110평) */
    static int width(int bx, int bz, int row, int i, int key) {
        return Noise.rnd(bx * 13 + row, bz, i, 1743 + key) < 0.34 ? GimjeHouse.BW + 4 + (int) (Noise.rnd(bx * 13 + row, bz, i, 1744 + key) * 3)
                : MIN_W + (int) (Noise.rnd(bx * 13 + row, bz, i, 1742 + key) * 5);
    }

    static final java.util.concurrent.ConcurrentHashMap<Long, Boolean> OK = new java.util.concurrent.ConcurrentHashMap<>();

    /** 도시 열 하나: 저택 필지면 그리고 true. 필지가 도시 끝·대각선에 걸쳐 온전히 못 쓰면 false (보통 집으로) */
    public static boolean column(Urban.Ctx c, Lot L, int x, int z, short[] col) {
        if (L.x1 - L.x0 < MIN_W || L.z1 - L.z0 < MIN_D) return false;
        if (variant(L) == 1 && !MultiHouse.fits(L)) return false;
        long k = ((long) L.x0 << 32) ^ (L.z0 & 0xffffffffL) ^ ((long) L.x1 * 0x9E3779B1L) ^ c.key();
        Boolean ok = OK.get(k);
        if (ok == null) { if (OK.size() > 100_000) OK.clear(); ok = Urban.lotOk(c, L); OK.put(k, ok); }
        if (!ok) return false;
        switch (variant(L)) { case 1 -> MultiHouse.draw(L, x, z, col); case 2 -> GimjeHouse.draw(L, x, z, col); default -> draw(L, x, z, col); }
        return true;
    }

    /** 저택 필지 양식: 0 정읍 양옥 본채 + 한옥 별채 · 1 담양 다가구주택 (반반) · 2 김제 110평 (넓은 필지면 그것만) */
    public static int variant(Lot L) { return GimjeHouse.fits(L) ? 2 : Noise.rnd(L.key, 7, 1, 1740) < 0.5 ? 0 : 1; }

    // ================================================================== 배치
    static final int MW = 25, MD = 16, AW = 19, AD = 17;
    record Site(int lx0, int lz0, int lx1, int lz1, int ox, int mx0, int mz, int ax, int az, int door, boolean intact, int key) {}
    static Site site(Lot L) {
        int W = L.x1 - L.x0, D = L.z1 - L.z0;
        int fy = Math.max(7, Math.min(12, D - MD - 3));                       // 본채 앞마당 깊이
        int ox = L.x0 + (W - 48) / 2;
        int mz = L.z1 - fy - MD, mx0 = ox + 1;
        int ax = ox + 28, az = mz + MD - 14;                                   // 별채 도면 원점 (툇마루가 본채 앞면과 나란히)
        boolean intact = Noise.rnd(L.key, 3, 9, 1743) < CityBuild.INTACT;
        return new Site(L.x0, L.z0, L.x1, L.z1, ox, mx0, mz, ax, az, mx0 + 9, intact, L.key);
    }

    static void draw(Lot L, int x, int z, short[] col) {
        Site s = site(L);
        set(col, G, GRASS);
        for (int y = G + 1; y <= G + H; y++) set(col, y, AIR);
        int pi = x - s.mx0, pj = z - s.mz, ai = x - s.ax, aj = z - s.az;
        boolean inMain = pi >= 0 && pi < MW && pj >= 0 && pj < MD && MAIN.g(pi, 0, pj) >= 0;
        boolean inAnnex = ai >= -1 && ai <= AW && aj >= 0 && aj < AD && ANNEX.g(ai, 0, aj) >= 0;
        if (!inMain && !inAnnex) yard(s, x, z, col);
        if (pi >= 0 && pi < MW && pj >= 0 && pj < MD) paste(MAIN, s, pi, pj, x, z, col);
        if (ai >= -2 && ai <= AW + 1 && aj >= -2 && aj <= AD + 1) paste(ANNEX, s, ai, aj, x, z, col);
        trees(s, x, z, col);
    }
    static void paste(PlanHouse.T t, Site s, int i, int j, int x, int z, short[] col) {
        for (int y = 0; y < H; y++) {
            short v = t.g(i, y, j);
            if (v < 0) continue;
            if (!s.intact && (v == PANE_CLEAR[0] || v == PANE_CLEAR[1]) && Noise.rnd(x, y, z, 1751) < 0.3) v = AIR;
            set(col, G + y, v);
        }
    }

    // ================================================================== 틀 (본채 · 별채, 도면 = 세계 방향 그대로 q = 0)
    static final PlanHouse.T MAIN = PlanHouse.build(mainSpec(), 0, H - 1, 0);
    static final PlanHouse.T ANNEX = PlanHouse.build(annexSpec(), 0, H - 1, 3);
    static PlanHouse.Spec mainSpec() {
        PlanHouse.Spec sp = new PlanHouse.Spec().floors(PlanData.JEONGEUP_F);
        sp.objs = PlanData.JEONGEUP_O;
        sp.wallExt = DS_BRICKS; sp.wallInt = CONC_W; sp.marble = QUARTZ; sp.pillar = DS_BRICKS; sp.found = STONEBRICK;
        sp.lintel = QUARTZ; sp.roof = STONE_SLAB; sp.parapet = QUARTZ; sp.terrace = SPRUCE_PLANKS;
        sp.floorMat.put('B', OAK_PLANKS); sp.floorMat.put('L', BIRCH_PLANKS); sp.floorMat.put('W', CALCITE);
        sp.floorMat.put('C', POL_ANDESITE); sp.floorMat.put('s', OAK_PLANKS);
        return sp;
    }
    static PlanHouse.Spec annexSpec() {
        PlanHouse.Spec sp = new PlanHouse.Spec() {
            @Override void extra(PlanHouse.T t) { hanokRoof(t); }
        }.floors(PlanData.JEONGEUP_ANNEX_F);
        sp.objs = PlanData.JEONGEUP_ANNEX_O;
        sp.wallExt = CONC_W; sp.wallInt = CONC_W; sp.pillar = SPRUCE_LOG; sp.hanji = WHITE_WOOL; sp.found = STONEBRICK;
        sp.deck = SPRUCE_PLANKS; sp.terrace = SPRUCE_PLANKS; sp.roof = -1; sp.roofParapet = false; sp.lights = false;
        sp.floorMat.put('B', BIRCH_PLANKS); sp.floorMat.put('L', SPRUCE_PLANKS);
        return sp;
    }
    /** 별채: 석재 기단 + 기와 지붕 (용마루 동서, 처마 사방 2칸, 끝이 들리고 네 귀 추녀 더 들림) */
    static void hanokRoof(PlanHouse.T t) {
        int x0 = 99, x1 = -1, z0 = 99, z1 = -1;
        PlanHouse.Floor f = null;
        for (int z = 0; z < AD; z++) for (int x = 0; x < AW; x++) if (t.g(x, 1, z) >= 0) {           // 몸채 + 툇마루
            x0 = Math.min(x0, x); x1 = Math.max(x1, x); z0 = Math.min(z0, z); z1 = Math.max(z1, z);
            t.s(x, 0, z, STONEBRICK);
        }
        if (x1 < 0) return;
        for (int x = x0 - 1; x <= x1 + 1; x++) { t.s(x, 0, z1 + 1, SB_SLAB); }                       // 섬돌
        int wx0 = x0, wx1 = x1, wz0 = z0, wz1 = z0;                                                   // 벽 줄 (툇마루 제외)
        for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) { short v = t.g(x, 2, z); if (v >= 0 && v != AIR) wz1 = Math.max(wz1, z); }
        int ex0 = wx0 - 2, ex1 = wx1 + 2, ez0 = wz0 - 2, ez1 = Math.max(wz1 + 2, z1 + 1), y0 = 8;
        int W = ex1 - ex0, D = ez1 - ez0;
        for (int x = ex0; x <= ex1; x++) for (int z = ez0; z <= ez1; z++) {
            int e = x - ex0, d = z - ez0;
            int md = Math.min(d, D - d), mx = Math.min(e, W - e), m = Math.min(md, mx + 1);
            boolean alongZ = md <= mx + 1;
            int face = alongZ ? (d < D / 2 ? 2 : 0) : (e < W / 2 ? 1 : 3);
            switch (m) {
                case 0 -> {
                    t.s(x, y0, z, DS_TILE_SLAB_T);
                    if (md + mx <= 1) { t.s(x, y0 + 1, z, DS_TILES); t.s(x, y0 + 2, z, DS_TILE_SLAB_B); }
                    else t.s(x, y0 + 1, z, DS_TILE_SLAB_B);
                }
                case 1, 2 -> t.s(x, y0, z, t.dir(DS_TILE_STAIR, face));
                case 3, 4 -> { t.s(x, y0, z, DS_TILES); t.s(x, y0 + 1, z, t.dir(DS_TILE_STAIR, face)); }
                default -> {
                    t.s(x, y0, z, DS_TILES); t.s(x, y0 + 1, z, DS_TILES); t.s(x, y0 + 2, z, DS_BRICKS);
                    if (m == 5 && (e == 5 || e == W - 5)) t.s(x, y0 + 3, z, t.dir(DS_TILE_STAIR, e < W / 2 ? 1 : 3));
                }
            }
        }
        // 툇마루 앞 기둥 (처마 받침)
        for (int x : new int[]{wx0, (wx0 + wx1) / 2, wx1}) for (int y = 1; y <= 7; y++) t.s(x, y, ez1 - 1, SPRUCE_LOG);
    }

    // ================================================================== 마당: 돌담·대문·판석 길·화단·석등·장독대
    static void yard(Site s, int x, int z, short[] col) {
        int dx = s.door;
        boolean wall = x == s.lx0 || x == s.lx1 - 1 || z == s.lz0 || z == s.lz1 - 1;
        boolean gate = z == s.lz1 - 1 && Math.abs(x - dx) <= 1;
        if (wall && !gate) {
            set(col, G, STONEBRICK);
            boolean post = z == s.lz1 - 1 && Math.abs(x - dx) == 2;
            set(col, G + 1, Noise.rnd(x, 1, z, 1744) < 0.2 ? MOSSY_BRICK : STONEBRICK);
            set(col, G + 2, post ? STONEBRICK : SB_SLAB);
            if (post) set(col, G + 3, LANTERN);
            return;
        }
        // 판석 길: 대문 → 현관 (3칸), 갈래 → 별채 섬돌
        int front = s.mz + MD, bz = s.az + AD - 2;
        boolean path = Math.abs(x - dx) <= 1 && z >= front && z < s.lz1;
        boolean branch = (z == bz + 1 || z == bz + 2) && x > dx + 1 && x <= s.ax + 10;
        if (path || branch) {
            double r = Noise.rnd(x, 2, z, 1745);
            set(col, G, r < 0.45 ? SIDEWALK : r < 0.8 ? CURB : STONEBRICK);
            if (!s.intact && Noise.rnd(x, 3, z, 1746) < 0.12) set(col, G + 1, SHORT_GRASS);
            return;
        }
        // 본채 앞 화단 (거실 통창 앞 = 진달래 생울타리, 대리석 모서리 앞 = 꽃)
        if (z == front) {
            int i = x - s.mx0;
            if (i >= 14 && i <= 23) { set(col, G + 1, AZALEA_LEAVES); return; }
            if (i >= 0 && i <= 6) { set(col, G + 1, FLOWERS[Math.floorMod(Noise.hash(x, z, 5, 1747), FLOWERS.length)]); return; }
        }
        // 석등 두 개 (별채 섬돌 양옆)
        if (z == bz + 3 && (x == s.ax + 2 || x == s.ax + 16)) { set(col, G + 1, STONE_LANTERN[2 * 2]); set(col, G + 2, STONE_LANTERN[2 * 2 + 1]); return; }
        // 장독대: 별채 뒤 (처마 밖 한 줄)
        if (z == s.az && x >= s.ax + 5 && x <= s.ax + 13) {
            set(col, G, CURB);
            if (s.intact || Noise.rnd(x, 4, z, 1748) < 0.6) set(col, G + 1, (x - s.ax) % 2 == 0 ? JANGDOK[2] : JANGDOK_SMALL[2]);
            return;
        }
        if (Noise.rnd(x, 5, z, 1749) < (s.intact ? 0.04 : 0.14)) set(col, G + 1, SHORT_GRASS);
    }

    /** 의자 (가문비 계단) — 앞면(앉는 쪽)이 d 를 봄 (계단 등받이는 반대쪽) */
    static short seat(int d) { return CHAIR[(d + 2) & 3]; }

    /** 여러 칸 오브젝트: 본채 칸 사각형 [i0..i1]×[j0..j1] 에 방향 f 로 꼭 맞춰 둠 → 이 칸(i, j, 높이 fy)의 블록, 아니면 -1 */
    static short obj(Obj.Kind k, int f, int i0, int j0, int i1, int j1, int fy, int i, int j) {
        if (i < i0 || i > i1 || j < j0 || j > j1) return -1;
        int[][] cs = {{i0, j0}, {i1, j0}, {i0, j1}, {i1, j1}};
        for (int[] c : cs) {
            boolean fits = true;
            for (int ii = 0; ii < k.w() && fits; ii++) for (int kk = 0; kk < k.d() && fits; kk++) {
                int pi, pk;
                switch (f) { case 1 -> { pi = -kk; pk = ii; } case 2 -> { pi = -ii; pk = -kk; } case 3 -> { pi = kk; pk = -ii; } default -> { pi = ii; pk = kk; } }
                int px = c[0] + pi, pz = c[1] + pk;
                if (px < i0 || px > i1 || pz < j0 || pz > j1) fits = false;
            }
            if (fits) return Obj.cell(k, f, c[0], 1, c[1], i, fy, j);
        }
        return -1;
    }

    // ================================================================== 나무: 소나무 3 · 단풍나무 2 (빈 칸에만 그림)
    static void trees(Site s, int x, int z, short[] col) {
        int[][] pines = {{s.ox + 3, s.lz1 - 3}, {s.ox + 27, s.mz - 2}, {s.lx1 - 3, s.lz0 + 3}};
        int[][] maples = {{s.ox + 13, s.lz1 - 3}, {s.lx1 - 4, s.lz1 - 3}};
        for (int[] p : pines) pine(p[0], p[1], x, z, col);
        for (int[] p : maples) maple(p[0], p[1], x, z, col);
    }
    /** 다른 양식에서도 쓰는 나무 (빈 칸에만) */
    static void trees2(int[][] pines, int[][] maples, int x, int z, short[] col) {
        for (int[] p : pines) pine(p[0], p[1], x, z, col);
        for (int[] p : maples) maple(p[0], p[1], x, z, col);
    }
    static void put(short[] col, int y, short b) { if (get(col, y) == AIR) set(col, y, b); }
    static void pine(int cx, int cz, int x, int z, short[] col) {
        int dx = Math.abs(x - cx), dz = Math.abs(z - cz), md = dx + dz, mc = Math.max(dx, dz);
        if (mc > 2) return;
        if (md == 0) { for (int y = G + 1; y <= G + 7; y++) set(col, y, SPRUCE_LOG); set(col, G + 8, SPRUCE_LEAVES); set(col, G + 9, SPRUCE_LEAVES); return; }
        if (md <= 3 && mc <= 2) put(col, G + 3, SPRUCE_LEAVES);
        if (md <= 1) put(col, G + 4, SPRUCE_LEAVES);
        if (md <= 2) put(col, G + 5, SPRUCE_LEAVES);
        if (md <= 1) { put(col, G + 6, SPRUCE_LEAVES); put(col, G + 7, SPRUCE_LEAVES); }
    }
    static void maple(int cx, int cz, int x, int z, short[] col) {
        int dx = x - cx, dz = z - cz;
        if (Math.abs(dx) > 3 || Math.abs(dz) > 3) return;
        if (dx == 0 && dz == 0) for (int y = G + 1; y <= G + 4; y++) set(col, y, DARK_OAK_TRUNK);
        for (int y = G + 3; y <= G + 7; y++) {
            double r = dx * dx + dz * dz + (y - G - 5.3) * (y - G - 5.3) * 1.5;
            if (r <= 6.2 && Noise.rnd(x, y, z, 1754) > 0.08)
                put(col, y, Noise.rnd(x, y, z, 1755) < 0.25 ? MAPLE_LEAVES2 : MAPLE_LEAVES);
        }
    }
}
