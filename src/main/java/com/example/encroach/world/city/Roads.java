package com.example.encroach.world.city;

import com.example.encroach.world.geo.Obj;

import static com.example.encroach.world.city.Pal.*;

/**
 * 도로 v2 (Net 등급별 단면):
 *  인도(바깥 줄 가로등·가로수 구덩이, 연석) | 차로 | 가운데 노란 겹선(대로·도로) | 차로 | 인도.
 *  대로는 흰 점선 차선. 교차로 네 방향 앞에 얼룩말 횡단보도. 노면 보수 자국은 드물게.
 *  거리 소품은 '토막'(교차로 사이 한 구간) 단위로 위치를 정함: 가로등 30칸 간격(양쪽 엇갈림),
 *  소화전은 토막마다 한쪽 모퉁이 근처, 쓰레기통·우체통은 일부 토막에만, 버스 정류장은 대로 일부 토막에만.
 *  주차된 차: 바깥 차로에, 차 칸 전부가 같은 토막 같은 차로 안일 때만 → 잘린 차 없음.
 */
public final class Roads {
    private Roads() {}
    static final int G = CityPlan.GROUND;
    static void set(short[] col, int y, short b) { CityBuild.set(col, y, b); }

    /** 토막 정보: 이 도로 칸이 속한 교차로 사이 구간 */
    static final class Seg { int t, len, a, W, s, cls, alongLo; boolean ns; int lineIdx, segIdx; }

    static Seg seg(Net.Frame f, Net.Pos p, int x, int z) {
        Seg g = new Seg();
        boolean ns = p.rx >= 0;                       // 남북으로 뻗은 길 (x 띠)
        g.ns = ns; g.a = ns ? p.ax : p.az; g.W = ns ? p.wx : p.wz; g.cls = ns ? p.kx : p.kz; g.s = Net.walk(g.cls);
        Net.Axis other = ns ? f.Z : f.X;
        int along = ns ? z : x;
        int i = other.idx(along);
        int lo = other.hi(i), hi = i + 1 < other.c.length ? other.lo(i + 1) : lo + 100;
        if (along < lo) { lo = i > 0 ? other.hi(i - 1) : lo - 100; hi = other.lo(i); }
        g.alongLo = lo; g.t = along - lo; g.len = hi - lo;
        g.lineIdx = ns ? p.rx : p.rz; g.segIdx = i;
        return g;
    }

    public static void column(Urban.Ctx c, Net.Pos p, Urban.Z zone, int x, int z, short[] col) {
        column0(c, p, zone, x, z, col);
        flyover(c, p, x, z, col);
    }

    // ================================================================== 고가차도 (v3)
    /**
     * 도심·내부 구역의 대로×대로 교차로 일부: 남북 대로 가운데 네 차로(r 3..10)가 높이 6으로 교차로를 넘어감.
     * 양옆 r 0..2, 11..13 은 평면 차로(주차 차·신호등 그대로). 경사는 반 칸 계단(슬래브)으로 18칸, 평평한 구간 ±16.
     * 앞뒤 토막이 64칸 이상일 때만 (다음 교차로와 경사가 겹치지 않게).
     */
    static final java.util.Map<Long, Boolean> FLY = new java.util.concurrent.ConcurrentHashMap<>();
    static boolean flyAt(Urban.Ctx c, Net.Frame f, int ix, int iz) {
        if (f.town || ix < 0 || iz < 1 || iz + 1 >= f.Z.c.length || f.X.k[ix] != Net.AVENUE || f.Z.k[iz] != Net.AVENUE) return false;
        long key = ((long) c.key() << 40) ^ ((long) ix << 20) ^ iz;
        return FLY.computeIfAbsent(key, k -> {
            if (Noise.rnd(ix, iz, c.key(), 1811) > 0.45) return false;
            if (f.Z.lo(iz) - f.Z.hi(iz - 1) < 64 || f.Z.lo(iz + 1) - f.Z.hi(iz) < 64) return false;
            int x = f.X.c[ix], z = f.Z.c[iz];
            Urban.Z zn = c.zone(x, z);
            if (zn != Urban.Z.CORE && zn != Urban.Z.INNER) return false;
            for (int d = -40; d <= 40; d += 8) if (!c.buildable(x, z + d) || !c.roadFree(x, z + d)) return false;
            return true;
        });
    }
    /** 회전 교차로: 주거·교외의 도로×도로 교차로 22% (대로 끼면 안 함) */
    static boolean roundabout(Urban.Ctx c, Net.Frame f, Net.Pos p) {
        if (p.kx == Net.AVENUE || p.kz == Net.AVENUE || p.kx == Net.LANE || p.kz == Net.LANE) return false;
        if (Noise.rnd(p.rx, p.rz, c.key(), 1817) > 0.22) return false;
        Urban.Z z = c.zone(f.X.c[p.rx], f.Z.c[p.rz]);
        return z == Urban.Z.RES || z == Urban.Z.SUBURB || z == Urban.Z.TOWN;
    }
    /** 반 칸 단위 높이 (0 = 없음) */
    static int flyHalf(int d, int hw) {
        int ad = Math.abs(d), flat = hw + 5;
        if (ad <= flat) return 12;
        if (ad >= flat + 18) return 0;
        return 12 - (int) Math.ceil((ad - flat) * 12 / 18.0);
    }
    static void flyover(Urban.Ctx c, Net.Pos p, int x, int z, short[] col) {
        if (p.rx < 0 || p.kx != Net.AVENUE) return;
        int r = p.ax - Net.walk(Net.AVENUE);
        if (r < 3 || r > 10) return;
        Net.Frame f = c.frame();
        int j = f.Z.idx(z);
        for (int jj = j; jj <= j + 1; jj++) {
            if (jj >= f.Z.c.length || !flyAt(c, f, p.rx, jj)) continue;
            int d = z - f.Z.c[jj];
            int hh = flyHalf(d, f.Z.w[jj] / 2);
            if (hh <= 0) continue;
            int k = hh / 2; boolean half = (hh & 1) == 1;
            boolean edge = r == 3 || r == 10;
            boolean deckOver = k >= 3;
            // 아래: 낮은 경사는 흙막이 채움, 높은 곳은 슬래브 + 교각
            if (!deckOver) for (int y = G + 1; y < G + k; y++) set(col, y, edge ? B_CONCRETE_BOARD : CONC_LG);      // 흙막이 옹벽
            else {
                set(col, G + k - 1, edge ? B_CONCRETE_BOARD : CONC_G);
                int hw2 = f.Z.w[jj] / 2;
                boolean pierRow = Math.abs(d) == hw2 + 2 || Math.abs(d) > hw2 + 5 && Math.floorMod(d, 9) == 0;
                if (pierRow && r >= 5 && r <= 8) for (int y = G + 1; y < G + k - 1; y++) set(col, y, B_CONCRETE_BOARD);   // 교각 (4칸 폭)
                if (pierRow && k >= 4) set(col, G + k - 2, B_CONCRETE_BOARD);                                               // 머리 보
            }
            short top = (r == 6 || r == 7) ? LINE_Y : (r == 4 || r == 9) && Math.floorMod(d, 10) < 3 ? LINE_W : ASPHALT;
            if (k >= 1) set(col, G + k, edge ? B_CONCRETE_BOARD : top);
            if (half) set(col, G + k + 1, edge ? STONE_SLAB : STONE_SLAB);
            if (edge) set(col, G + k + 1, half ? STONE_SLAB : RAILING);                                  // 얇은 철 난간 (계단처럼 보이지 않게)
            return;
        }
    }

    static void column0(Urban.Ctx c, Net.Pos p, Urban.Z zone, int x, int z, short[] col) {
        Net.Frame f = c.frame();
        set(col, G - 1, STONE);
        if (p.rx >= 0 && p.rz >= 0) { intersection(c, f, p, x, z, col); return; }
        Seg g = seg(f, p, x, z);
        int a = g.a, W = g.W, s = g.s;
        boolean lowSide = a < W / 2;
        // ---- 인도
        if (a < s || a >= W - s) {
            boolean curb = a == s - 1 || a == W - s;
            set(col, G, curb ? CURB : SIDEWALK);
            sidewalkProps(c, g, p, zone, x, z, col, lowSide);
            return;
        }
        // ---- 차도
        int r = a - s, R = W - 2 * s;                  // 차도 안 가로 위치
        short top = ASPHALT;
        boolean nearX = g.t < 5 || g.t >= g.len - 5;   // 교차로 바로 앞: 횡단보도
        if (nearX && g.t != 4 && g.t != g.len - 5) top = (r % 2 == 0) ? LINE_W : ASPHALT;
        else if (nearX) top = ASPHALT;
        else if (g.cls == Net.AVENUE && (r == R / 2 - 1 || r == R / 2) && median(c, g, x, z)) {
            // 중앙 화단 (v3): 교차로 앞 12칸은 좌회전 차로로 비움, 화단 끝은 연석
            boolean tip = g.t < 17 || g.t >= g.len - 17;
            set(col, G, tip ? CURB : GRASS);
            if (!tip && Math.floorMod(g.t, 9) == 4 && r == R / 2 - 1) set(col, G + 1, AZALEA_LEAVES);
            else if (!tip && Math.floorMod(g.t, 9) == 0 && Noise.rnd(x, 3, z, 1812) < 0.5) set(col, G + 1, FLOWERS[Math.floorMod(Noise.hash(x, z, 0, 1813), FLOWERS.length)]);
            parkedCars(c, g, x, z, col);
            return;
        }
        else if (g.cls != Net.LANE && (r == R / 2 - 1 || r == R / 2)) top = g.cls == Net.AVENUE || Math.floorMod(g.t, 8) < 5 ? LINE_Y : ASPHALT;
        else if (g.cls == Net.AVENUE && (r == 2 || r == R - 3) && Math.floorMod(g.t, 10) < 3) top = LINE_W;
        if (top == ASPHALT && !nearX) top = CityBuild.patch(x, z, top);
        // 맨홀: 토막마다 0~1개, 차로 가운데, 위치는 토막마다 다름
        int mh = Noise.hash(g.lineIdx, g.segIdx, c.key(), 1801);
        if ((mh & 3) != 0 && !nearX && g.len > 20) {
            int mt = 8 + Math.floorMod(mh >> 4, g.len - 16), ma = (mh >> 12 & 1) == 0 ? R / 4 : R - 1 - R / 4;
            if (g.t == mt && r == ma && top == ASPHALT) top = MANHOLE_ROAD;
        }
        set(col, G, top);
        parkedCars(c, g, x, z, col);
    }

    /** 교차로: 아스팔트만 (가로·세로 길 모두 인도 칸이면 모퉁이 인도) */
    static void intersection(Net.Frame f, Net.Pos p, int x, int z, short[] col) { intersection(null, f, p, x, z, col); }
    static void intersection(Urban.Ctx c, Net.Frame f, Net.Pos p, int x, int z, short[] col) {
        int sx = Net.walk(p.kx), sz = Net.walk(p.kz);
        boolean wx = p.ax < sx || p.ax >= p.wx - sx, wz = p.az < sz || p.az >= p.wz - sz;
        if (wx && wz) { set(col, G, SIDEWALK); return; }
        set(col, G, CityBuild.patch(x, z, ASPHALT));
        if (c != null && roundabout(c, f, p)) {                              // 회전 교차로 (v3)
            double cx = f.X.lo(p.rx) + p.wx / 2.0 - 0.5, cz = f.Z.lo(p.rz) + p.wz / 2.0 - 0.5;
            double r = Math.hypot(x - cx, z - cz), ri = Math.min(p.wx, p.wz) / 2.0 - Math.max(sx, sz) - 2.6;
            if (r < ri - 0.9) { set(col, G, GRASS); if (r < 1.2) set(col, G + 1, AZALEA_LEAVES); else if (Noise.rnd(x, 1, z, 1815) < 0.3) set(col, G + 1, FLOWERS[Math.floorMod(Noise.hash(x, z, 1, 1816), FLOWERS.length)]); }
            else if (r < ri) set(col, G, CURB);
            else if (Math.abs(r - ri - 2.2) < 0.45 && Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(z - cz, x - cx))), 30) < 15) set(col, G, LINE_W);
            return;
        }
        // 신호등: 차도 모퉁이 4곳 중 대로가 낀 교차로에만
        if ((p.kx == Net.AVENUE || p.kz == Net.AVENUE) && (p.ax == sx - 1 || p.ax == p.wx - sx) && (p.az == sz - 1 || p.az == p.wz - sz)) {
            boolean w = p.ax == sx - 1, n = p.az == sz - 1;
            int fct = n ? (w ? 2 : 1) : (w ? 3 : 0);
            Obj.put(col, CityPlan.MIN_Y, Obj.TRAFFIC_LIGHT, fct, x, G + 1, z, x, z);
        }
    }

    /** 인도 소품 */
    static void sidewalkProps(Urban.Ctx c, Seg g, Net.Pos p, Urban.Z zone, int x, int z, short[] col, boolean low) {
        int a = g.a, W = g.W, t = g.t, len = g.len;
        if (t < 2 || t >= len - 2) return;                                 // 모퉁이는 비움
        if (Subway.reserved(c, x, z)) return;                              // 지하철 출입구 자리
        boolean outer = a == 0 || a == W - 1;
        // 도로 가운데를 바라보는 방향 (오브젝트 정면)
        int fRoad = g.ns ? (low ? 1 : 3) : (low ? 2 : 0);
        int h = Noise.hash(g.lineIdx * 2 + (low ? 0 : 1), g.segIdx, c.key(), 1802);
        // 가로등: 기둥 = 바깥 줄, 갓 = 한 칸 안쪽. 한쪽은 t%30==12, 다른 쪽은 27 (엇갈림)
        int lampT = low ? 12 : 27;
        if ((a <= 1 || a >= W - 2) && Math.floorMod(t, 30) == lampT && t < len - 4) {
            int headA = low ? 1 : W - 2;
            int hx = g.ns ? x - a + headA : x, hz = g.ns ? z : z - a + headA;
            int px = g.ns ? x - a + (low ? 0 : W - 1) : x, pz = g.ns ? z : z - a + (low ? 0 : W - 1);
            if (free(c, hx, hz) && free(c, px, pz)) Obj.put(col, CityPlan.MIN_Y, Obj.STREET_LAMP, fRoad, hx, G + 1, hz, x, z);
            return;
        }
        int inner = low ? g.s - 2 : W - g.s + 1;                           // 연석 바로 안쪽 줄
        if (a != inner && !outer) return;
        boolean lampNear = Math.abs(Math.floorMod(t, 30) - lampT) <= 2;
        // 소화전: 토막 한쪽 끝 근처 (토막의 60%)
        if (a == inner && (h & 7) < 5 && t == ((h >> 3 & 1) == 0 ? 4 : len - 5) && !lampNear) { set(col, G + 1, FIRE_HYDRANT[fRoad]); return; }
        // 쓰레기통: 토막의 40%, 반대쪽 끝 근처
        if (a == inner && (h >> 5 & 7) < 3 && t == ((h >> 3 & 1) == 0 ? len - 6 : 5) && !lampNear) { set(col, G + 1, STREET_TRASHCAN[fRoad]); return; }
        // 우체통: 도심 토막의 12%
        if (a == inner && (zone == Urban.Z.CORE || zone == Urban.Z.INNER || zone == Urban.Z.TOWN) && (h >> 8 & 15) < 2 && t == len / 2 - 3 && !lampNear) { set(col, G + 1, MAILBOX[fRoad]); return; }
        // 버스 정류장: 대로 토막의 30%, 가운데쯤 바깥 줄 (3칸 폭, 길을 봄)
        if (g.cls == Net.AVENUE && outer && (h >> 12 & 7) < 2 && len > 40) {
            int bt = len / 2 - 1;
            for (int tries = 0; tries < 3 && Math.abs(Math.floorMod(bt + 1, 30) - lampT) <= 2; tries++) bt += 4;   // 가로등 자리와 겹치지 않게
            if (t >= bt && t <= bt + 2 && bt + 2 < len - 4) {
                int[][] cells = new int[3][];
                for (int q = 0; q < 3; q++) cells[q] = g.ns ? new int[]{x, z - (t - bt) + q} : new int[]{x - (t - bt) + q, z};
                boolean free = true;
                for (int[] q : cells) if (!free(c, q[0], q[1])) free = false;
                if (free && flat(c, cells)) putCovering(col, Obj.BUS_STOP, fRoad, cells, x, z);
                return;
            }
        }
        // 가로수 구덩이: 주거·도심 도로 바깥 줄, 대략 11칸 간격(토막마다 어긋남), 가로등 근처 피함
        if (outer && zone != Urban.Z.INDUSTRIAL && zone != Urban.Z.PORT && !lampNear) {
            int off = h >> 16 & 7;
            if (Math.floorMod(t - off, 11) == 0 && t > 3 && t < len - 4) set(col, G, GRASS);
        }
    }

    /** 중앙 화단 대로: 도심(CORE) 빼고 대로 토막의 70% (긴 토막만) */
    static boolean median(Urban.Ctx c, Seg g, int x, int z) {
        if (g.len < 44) return false;
        if (Noise.rnd(g.lineIdx, g.segIdx, c.key(), 1814) > 0.7) return false;
        return c.zone(x, z) != Urban.Z.CORE;
    }

    static boolean free(Urban.Ctx c, int x, int z) { return c.roadFree(x, z) && !Subway.reserved(c, x, z); }

    /** 주차된 차: 바깥 차로(대로·도로), 7칸마다 후보, 일부만. 차 칸이 전부 같은 토막 안일 때만 */
    static void parkedCars(Urban.Ctx c, Seg g, int x, int z, short[] col) {
        if (g.cls == Net.LANE && Noise.rnd(g.lineIdx, g.segIdx, c.key(), 1803) < 0.5) return;
        int s = g.s, W = g.W, cw = Obj.SEDAN.w();
        for (int side = 0; side < 2; side++) {
            int a0 = side == 0 ? s : W - s - cw;                              // 차 폭(3칸)의 시작
            if (g.a < a0 || g.a > a0 + cw - 1) continue;
            for (int slot = 0; slot * 10 + 8 < g.len - 8; slot++) {
                int st = 8 + slot * 10;                                         // 차 앞 끝 위치(토막 안)
                int h = Noise.hash(g.lineIdx * 2 + side, g.segIdx * 64 + slot, c.key(), 1804);
                if ((h & 255) > 52) continue;
                int r = (h >>> 8) % 100;
                Obj.Kind k = r < 72 ? Obj.SEDAN : r < 86 ? Obj.POLICE_CAR : Obj.AMBULANCE;
                int L = k.d() - 1;
                if (st + L >= g.len - 6) continue;
                if (g.t < st || g.t > st + L) continue;
                boolean fwd = side == 1;                                        // 오른쪽 통행 느낌
                int f = g.ns ? (fwd ? 0 : 2) : (fwd ? 3 : 1);
                int lineLo = g.ns ? x - g.a : z - g.a;                          // 도로 띠 시작 (가로 좌표)
                int xl = lineLo + a0, anchor = g.alongLo + st;
                int[][] cells = new int[k.w() * (L + 1)][];
                for (int q = 0; q <= L; q++) for (int w = 0; w < k.w(); w++)
                    cells[q * k.w() + w] = g.ns ? new int[]{xl + w, anchor + q} : new int[]{anchor + q, xl + w};
                boolean free = true;
                for (int[] q : cells) if (!c.roadFree(q[0], q[1])) { free = false; break; }
                if (free && flat(c, cells)) putCovering(col, k, f, cells, x, z);
                return;
            }
        }
    }

    /** v4: 칸들이 모두 같은 높이인지 (오르막에 걸친 차·정류장은 안 놓음) */
    static boolean flat(Urban.Ctx c, int[][] cells) {
        int h = c.h2(cells[0][0], cells[0][1]);
        for (int[] q : cells) if (c.h2(q[0], q[1]) != h) return false;
        return true;
    }
    /** 칸 목록을 정확히 덮는 원점을 찾아 놓음 (방향마다 원점 모서리가 달라도 됨) */
    static boolean putCovering(short[] col, Obj.Kind k, int f, int[][] cells, int x, int z) {
        for (int[] o : cells) {
            boolean all = true;
            for (int[] q : cells) if (!Obj.covers(k, f, o[0], o[1], q[0], q[1])) { all = false; break; }
            if (all) { Obj.put(col, CityPlan.MIN_Y, k, f, o[0], G + 1, o[1], x, z); return true; }
        }
        return false;
    }

    /** 도로 칸인지와 방향 (장식 단계용): 0 아님, 1 남북 길, 2 동서 길 */
    public static int roadAt(Net.Frame f, int x, int z, int[] lane) {
        Net.Pos p = Net.at(f, x, z, new Net.Pos());
        if (p.rx >= 0 && p.rz >= 0) return 0;
        if (p.rx >= 0) { int s = Net.walk(p.kx); lane[0] = p.ax - s; lane[1] = 99; lane[2] = p.wx - 2 * s; return 1; }
        if (p.rz >= 0) { int s = Net.walk(p.kz); lane[0] = p.az - s; lane[1] = 99; lane[2] = p.wz - 2 * s; return 2; }
        return 0;
    }
}
