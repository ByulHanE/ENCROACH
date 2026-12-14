package com.example.encroach.world.city;

import com.example.encroach.world.geo.Obj;
import com.example.encroach.world.city.CityPlan.District;
import com.example.encroach.world.city.CityPlan.Grid;

import static com.example.encroach.world.city.CityPlan.*;
import static com.example.encroach.world.city.Pal.*;

/** 도시 한 줄(열) 만들기: 도로·인도·지하철, 필지 나누기, 건물(양식별), 공원, 다리, 항만, 랜드마크 */
public final class CityBuild {
    /** 멀쩡한 건물 비율 (나머지는 폐허·깨진 유리) */
    public static final double INTACT = 0.83;
    private CityBuild() {}
    static final int G = GROUND;

    static void set(short[] col, int y, short b) { if (y >= MIN_Y && y < MIN_Y + HEIGHT) col[y - MIN_Y] = b; }
    static short get(short[] col, int y) { return (y >= MIN_Y && y < MIN_Y + HEIGHT) ? col[y - MIN_Y] : AIR; }

    // ================================================================== 도시 열 (v2: Urban 생성기)
    /** 격리 도시 문맥 */
    static final Urban.Ctx Q = new Urban.Ctx() {
        public Net.Frame frame() { return CityPlan.frame(); }
        public Urban.Z zone(int x, int z) { return CityPlan.zone(x, z); }
        public boolean buildable(int x, int z) {
            District d = CityPlan.district(x, z);
            if (!d.urban || d == District.ARCHE || urban(x, z) <= 0.98) return false;
            if (nearestDiag(x, z, d) < 11) return false;
            return CityPlan.water(x, z) < -14;                                     // 물가는 산책로
        }
        public double tall(int x, int z) { return CityPlan.tall(x, z); }
        public double innerTall(int x, int z) { return CityPlan.tall(x, z); }
        public int key() { return 7777; }
        public int danger() { return 2; }
        public boolean roadFree(int x, int z) {
            District d = CityPlan.district(x, z);
            if (!d.urban || d == District.ARCHE || urban(x, z) <= 0.98) return false;
            if (CityPlan.water(x, z) > -10) return false;
            return nearestDiag(x, z, d) >= 10;
        }
    };

    static void urbanColumn(int x, int z, District d, short[] col) {
        if (d == District.ARCHE) return;                                    // (v4: 격리 도시 설계도 안 씀)
        if (d == District.CAPITOL) {
            if (in(x, z, MALL_R)) { Landmarks.mall(x, z, col); return; }
            if (in(x, z, 20, 440, 180, 600)) { Landmarks.residence(x, z, col); return; }
        }
        double dd = nearestDiag(x, z, d);
        if (dd < 10) { diagonalRoad(x, z, dd, col); return; }
        double w = CityPlan.water(x, z);
        if (w > -9) {                                                              // 물가 산책로 (길은 물가 난간까지 그대로)
            Net.Pos p = Net.at(Q.frame(), x, z, new Net.Pos());
            if (p.rx < 0 && p.rz < 0) {
                if (CityPlan.zone(x, z) == Urban.Z.PORT) apron(x, z, w, col); else esplanade(x, z, w, col);
                return;
            }
        }
        Urban.column(Q, x, z, col, 1.0, QFAC);
        if (dd < 46) diagPlaza(x, z, col);                                          // 대각선 대로 옆 자투리 = 포장 광장
        Subway.column(Q, x, z, col);                                         // v3 지하철 (Create 선로)
    }
    public static Urban.Ctx quarantineCtx() { return Q; }
    static {
        // 격리 도시 지하철: 미드타운·업타운·강 남쪽 시가지에서 남북·동서 노선
        // 섬의 남북 대로 아래 긴 노선 + 동서 횡단선, 강 건너 동쪽·서쪽 시가지에도 한 노선씩
        Subway.define(Q, new int[][]{{-420, -600}, {380, 300}, {-60, 1950}, {1900, 1300}, {-2250, 300}}, 3200, "New Columbia");
    }

    /** 대각선 대로가 격자를 비스듬히 자르며 남긴 삼각 자투리: 잔디 대신 돌 포장 + 화분 (타임스 스퀘어 같은 광장) */
    static void diagPlaza(int x, int z, short[] col) {
        if (get(col, G) != GRASS) return;
        short up = get(col, G + 1);
        if (up != AIR && up != LEAVES && up != AZALEA_LEAVES && up != SHORT_GRASS && !isFlower(up)) return;
        set(col, G + 1, AIR);
        set(col, G, Math.floorMod(x + 2 * z, 7) == 0 ? B_GRANITE_DARK : B_LIMESTONE);
        int cx = Math.floorDiv(x, 9), cz = Math.floorDiv(z, 9);
        if (Math.floorMod(x, 9) == 4 && Math.floorMod(z, 9) == 4 && Noise.rnd(cx, 5, cz, 2207) < 0.45) { set(col, G, GRASS); set(col, G + 1, AZALEA_LEAVES); }
    }
    static boolean isFlower(short b) { for (short f : FLOWERS) if (f == b) return true; return false; }

    /** 격리 도시 시설: 항만 구역 블록은 통째로 컨테이너 야적장 */
    static final Urban.Facilities QFAC = new Urban.Facilities() {
        public boolean block(int x, int z, Net.Pos p, Urban.Z zone, short[] col) {
            if (zone != Urban.Z.PORT) return false;
            int x0 = p.x0 + 3, z0 = p.z0 + 3, x1 = Math.min(p.x1, JQ - 9) - 3, z1 = p.z1 - 3;
            x1 = x0 + Math.max(0, (x1 - x0 + 1) / 4 * 4 - 1);                    // 컨테이너 줄이 잘리지 않게
            z1 = z0 + Math.max(0, (z1 - z0) / 14 * 14);
            Port.yard(x, z, x0, z0, x1, z1, Noise.hash(p.bx, p.bz, 7777, 987), col);
            return true;
        }
        public boolean lot(int x, int z, Net.Pos p, Lot L, Urban.Z zone, short[] col) { return false; }
    };
    /** 항만 안벽 앞 작업장: 콘크리트 + 노란 안전선 + 계선주 */
    static void apron(int x, int z, double w, short[] col) {
        set(col, G - 1, STONE);
        set(col, G, w > -5.5 && w <= -4.5 ? LINE_Y : SIDEWALK);
        if (w > -1.5 && Math.floorMod(z, 12) == 0) set(col, G + 1, POL_ANDESITE);
    }

    /** 물가 산책로: 돌 포장 + 안쪽 산울타리 + 가로등 기둥 (난간은 안벽 위) */
    static void esplanade(int x, int z, double w, short[] col) {
        set(col, G - 1, STONE);
        boolean ns = Math.abs(CityPlan.water(x + 4, z) - CityPlan.water(x - 4, z)) > Math.abs(CityPlan.water(x, z + 4) - CityPlan.water(x, z - 4));
        int along = ns ? z : x;
        if (w <= -7.5) {                                                          // 안쪽 띠: 잔디 + 산울타리 (드나드는 틈)
            set(col, G, GRASS);
            if (Math.floorMod(along, 24) >= 4) set(col, G + 1, LEAVES);
            else set(col, G, SIDEWALK);
            return;
        }
        set(col, G, (Math.floorMod(along, 6) == 0 || w > -1.5) ? B_GRANITE_DARK : B_LIMESTONE);
        if (w > -2.5 && w <= -1.5 && Math.floorMod(along, 24) == 12) {             // 가로등 기둥
            set(col, G + 1, POL_ANDESITE); set(col, G + 2, IRON_BARS); set(col, G + 3, IRON_BARS); set(col, G + 4, LANTERN);
        }
    }

    static void subwayTunnel(int x, int z, int dx, short[] col) {
        int floor = 50;
        if (Math.abs(dx) > 5) return;
        set(col, floor, STONEBRICK); set(col, floor + 6, STONEBRICK);
        for (int y = floor + 1; y <= floor + 5; y++) set(col, y, Math.abs(dx) == 5 ? (y == floor + 3 ? CHISELED_BRICK : STONEBRICK) : AIR);
        if (dx == -2 || dx == 2) set(col, floor + 1, RAIL_NS);
        if (dx == 0 && Math.floorMod(z, 16) == 0 && Noise.rnd(x, 0, z, 13) < 0.45) set(col, floor + 6, SEA_LANTERN);
    }

    /** (x,z) 가 속한 필지의 건물 명세 (장식 단계용) — 도로·빈터·랜드마크면 null */
    public static Bldg buildingAt(int x, int z) {
        District d = CityPlan.district(x, z);
        if (!d.urban || d == District.ARCHE || urban(x, z) <= 0.98) return null;
        if (d == District.CAPITOL && in(x, z, MALL_R)) return Landmarks.museumAt(x, z);
        if (d == District.CAPITOL && in(x, z, 20, 440, 180, 600)) return null;
        if (nearestDiag(x, z, d) < 10) return null;
        if (CityPlan.water(x, z) > -9) return null;                                // 물가 산책로
        Net.Pos p = Net.at(Q.frame(), x, z, new Net.Pos());
        if (p.rx < 0 && p.rz < 0 && Urban.blockZone(Q, p) == Urban.Z.PORT) return null;   // 항만 블록 = 컨테이너 야적장
        return Urban.buildingAt(Q, x, z, 1.0);
    }

    /** 길 위인지와 방향: 0 아님, 1 남북 길, 2 동서 길 */
    public static int roadAt(int x, int z, int[] lane) {
        District d = CityPlan.district(x, z);
        if (!d.urban || d == District.ARCHE || urban(x, z) <= 0.98) return 0;
        if (d == District.CAPITOL && (in(x, z, MALL_R) || in(x, z, 20, 440, 180, 600))) return 0;
        if (nearestDiag(x, z, d) < 10) return 0;
        return Roads.roadAt(Q.frame(), x, z, lane);
    }

    // ================================================================== 도로
    static void road(int x, int z, Grid g, int lx, int lz, boolean av, boolean st, District d, short[] col) {
        int side = g.side();
        short top;
        boolean swA = lx < side || lx >= g.aw() - side, swS = lz < side || lz >= g.sw() - side;
        if (av && st) top = (swA && swS) ? SIDEWALK : ASPHALT;
        else if (av) top = swA ? SIDEWALK : laneMark(lx, g.aw(), side, z, lz, g.sw(), g.pz());
        else top = swS ? SIDEWALK : laneMark(lz, g.sw(), side, x, lx, g.aw(), g.px());
        if (top == SIDEWALK && ((av && !st && (lx == side - 1 || lx == g.aw() - side)) || (st && !av && (lz == side - 1 || lz == g.sw() - side)))) top = CURB;
        // 파손: 금 간 곳·움푹 팬 곳
        top = patch(x, z, top);
        set(col, G, top);
        set(col, G - 1, STONE);
        // 가로등 (오리지날 가로등 오브젝트): 기둥 = 인도 바깥 줄, 갓 = 한 칸 도로 쪽, 30칸마다
        if (av != st) {
            int across = av ? lx : lz, W = av ? g.aw() : g.sw(), along = av ? z : x;
            boolean low = across < W / 2;
            int f = av ? (low ? 1 : 3) : (low ? 2 : 0);
            if ((across <= 1 || across >= W - 2) && Math.floorMod(along, 30) == 0) {
                int headAcross = low ? 1 : W - 2;
                int hx = av ? x - lx + headAcross : x, hz = av ? z : z - lz + headAcross;
                com.example.encroach.world.geo.Obj.put(col, MIN_Y, com.example.encroach.world.geo.Obj.STREET_LAMP, f, hx, G + 1, hz, x, z);
            }
        }
    }

    /** 차선: 가운데 노란 겹선, 교차로 앞 흰 횡단보도 */
    static short laneMark(int across, int width, int side, int along, int alongLocal, int crossW, int period) {
        int c = width / 2;
        if (across == c - 1 || across == c) return (Math.floorMod(along, 6) < 4) ? LINE_Y : ASPHALT;
        boolean nearCross = alongLocal >= crossW && alongLocal < crossW + 4 || alongLocal >= period - 4;
        if (nearCross) return (across % 2 == 0) ? LINE_W : ASPHALT;
        int lane = side + (width - 2 * side) / 4;
        if ((across == lane || across == width - 1 - lane) && Math.floorMod(along, 10) < 3) return LINE_W;
        return ASPHALT;
    }

    static void diagonalRoad(int x, int z, double dd, short[] col) {
        short top = dd < 6.5 ? ASPHALT : (dd < 7.5 ? CURB : SIDEWALK);
        // 격자 길과 만나는 곳: 대각선 인도·연석을 끊고 차도로 이어 줌 (길이 인도에 막히지 않게)
        Net.Pos gp = Net.at(Q.frame(), x, z, new Net.Pos());
        boolean gridRoad = gp.rx >= 0 && gp.ax >= Net.walk(gp.kx) && gp.ax < gp.wx - Net.walk(gp.kx) || gp.rz >= 0 && gp.az >= Net.walk(gp.kz) && gp.az < gp.wz - Net.walk(gp.kz);
        if (gridRoad && top != ASPHALT) top = ASPHALT;
        if (top == ASPHALT && dd < 6.5 && !gridRoad) {
            double[] q = diagLocal(x, z);                                           // [가로 위치(부호), 길이 방향 위치]
            if (q != null) {
                double t = q[1];
                if (thin(x, z, 0.0)) top = LINE_Y;                                  // 가운데 노란 실선 (한 칸 굵기로 이어짐)
                else if ((thin(x, z, 3.3) || thin(x, z, -3.3)) && Math.floorMod((int) Math.floor(t), 12) < 6) top = LINE_W;   // 차선 (긴 점선)
            }
            top = patch(x, z, top);
        }
        set(col, G, top);
    }
    /** 가장 가까운 대각선 대로 기준 (부호 있는 가로 거리, 길이 방향 거리) */
    static double[] diagLocal(int x, int z) {
        double best = 1e9; double[] out = null;
        for (double[] l : CityPlan.DIAGONALS) {
            double dx = l[2] - l[0], dz = l[3] - l[1], len = Math.sqrt(dx * dx + dz * dz);
            double t = ((x - l[0]) * dx + (z - l[1]) * dz) / len;
            if (t < 0 || t > len) continue;
            double sd = ((x - l[0]) * dz - (z - l[1]) * dx) / len;
            if (Math.abs(sd) < best) { best = Math.abs(sd); out = new double[]{sd, t, dx / len, dz / len}; }
        }
        return out;
    }
    /** 대각선에서 off 만큼 떨어진 평행선이 이 칸을 지나는지 — 축 방향으로 한 칸씩만 (계단 모양이 1칸 굵기) */
    static boolean thin(int x, int z, double off) {
        double[] q = diagLocal(x, z);
        if (q == null) return false;
        double ux = q[2], uz = q[3];
        // 선이 x 축에 가까우면 열(x)마다 선이 지나는 z 하나, 아니면 행(z)마다 x 하나
        double sd = q[0] - off;
        double step = Math.abs(ux) >= Math.abs(uz) ? Math.abs(ux) : Math.abs(uz);       // 옆 칸으로 가면 sd 가 이만큼 바뀜
        return sd > -step / 2 && sd <= step / 2;
    }
    /** 노면 보수 자국·드문 포트홀 (예전보다 훨씬 적게) */
    static short patch(int x, int z, short top) {
        if (top != ASPHALT) return top;
        double crack = Noise.simplex(x / 9.0, z / 9.0);
        if (crack > 0.9) return Noise.rnd(x, 1, z, 11) < 0.25 ? GRAVEL : CONC_G;   // 깊은 곳만 자갈, 나머지는 덧씌운 아스팔트
        if (crack > 0.82) return CONC_G;
        return top;
    }

    /** 맨해튼 지하철: 대로 밑 터널(선로 둘) + 3블록마다 인도에서 내려가는 계단 */
    static void subway(int x, int z, Grid g, int lx, int lz, short[] col) {
        int dx = lx - g.aw() / 2;
        int floor = 50;
        if (Math.abs(dx) <= 5) {
            set(col, floor, STONEBRICK); set(col, floor + 6, STONEBRICK);
            for (int y = floor + 1; y <= floor + 5; y++) set(col, y, Math.abs(dx) == 5 ? (y == floor + 3 ? CHISELED_BRICK : STONEBRICK) : AIR);
            if (dx == -2 || dx == 2) set(col, floor + 1, RAIL_NS);
            if (dx == 0 && Math.floorMod(z, 16) == 0 && Noise.rnd(x, 0, z, 13) < 0.45) set(col, floor + 6, SEA_LANTERN);
            if (Math.abs(dx) < 5 && Noise.rnd(x, floor + 5, z, 14) < 0.01) set(col, floor + 5, COBWEB);
        }
        int bz = Math.floorDiv(z - g.oz(), g.pz());
        int k = lz - g.sw();
        if (Math.floorMod(bz, 3) == 0 && k >= 0 && k < 14) {                      // 역 계단
            if (dx == 6 || dx == 7) {
                int step = 63 - k;
                if (k <= 12) { for (int y = step + 1; y <= G; y++) set(col, y, AIR); set(col, step, SB_STAIR_N); }
                else for (int y = floor + 1; y <= G; y++) set(col, y, y <= floor + 3 ? AIR : get(col, y));
            }
            if (k >= 11 && dx >= 5 && dx <= 7) for (int y = floor + 1; y <= floor + 3; y++) set(col, y, AIR);
            if (k <= 12 && (dx == 5 || dx == 8)) set(col, G + 1, IRON_BARS);
        }
    }

    // ================================================================== 필지
    static final class Lot {
        int x0, z0, x1, z1, key, idx, count, row, rows;
        int bx, bz;           // v4: 블록 번호 (같은 가게가 이웃 블록에 겹치지 않게)
        boolean n, s, w, e;   // 길에 닿은 면
        boolean estate;       // 요구 #199: 정읍 양·한옥 저택 필지 (Estate)
    }

    static Lot lot(Grid g, District d, int bx, int bz, int ix, int iz) {
        int W = g.px() - g.aw(), D = g.pz() - g.sw();
        int seed = Noise.hash(bx, bz, d.ordinal(), 21);
        int rows = switch (d) { case UPTOWN, SUBURB, CAPITOL -> 2; case MIDTOWN, DOWNTOWN -> (seed & 3) == 0 ? 2 : 1; default -> 1; };
        int row = Math.min(rows - 1, iz * rows / D);
        int rz0 = row * D / rows, rz1 = (row + 1) * D / rows;
        int min, max;
        switch (d) {
            case MIDTOWN -> { min = 22; max = 46; }
            case DOWNTOWN -> { min = 16; max = 34; }
            case UPTOWN -> { min = 10; max = 18; }
            case CAPITOL -> { min = 34; max = 64; }
            case SUBURB -> { min = 19; max = 26; }
            default -> { min = 40; max = 80; }
        }
        boolean whole = d == District.MIDTOWN && Noise.rnd(bx, bz, row, 22) < 0.12;
        int x = 0, i = 0, cnt = 0;
        int[] cuts = new int[32];
        while (x < W && cnt < 31) {
            int w = whole ? W : min + (int) (Noise.rnd(bx, bz * 7 + row, i, 23) * (max - min + 1));
            if (W - (x + w) < min) w = W - x;
            cuts[cnt++] = x; x += w; i++;
        }
        cuts[cnt] = W;
        for (int k = 0; k < cnt; k++) {
            if (ix >= cuts[k] && ix < cuts[k + 1]) {
                Lot L = new Lot();
                int ox = g.ox() + bx * g.px() + g.aw(), oz = g.oz() + bz * g.pz() + g.sw();
                L.x0 = ox + cuts[k]; L.x1 = ox + cuts[k + 1]; L.z0 = oz + rz0; L.z1 = oz + rz1;
                L.key = Noise.hash(L.x0, L.z0, d.ordinal(), 31);
                L.idx = k; L.count = cnt; L.row = row; L.rows = rows;
                L.n = row == 0; L.s = row == rows - 1; L.w = k == 0; L.e = k == cnt - 1;
                return L;
            }
        }
        return null;
    }

    // ================================================================== 건물 명세
    static final int PREWAR = 0, DECO = 1, MODERN = 2, BROWNSTONE = 3, CLASSIC = 4, INDUSTRIAL = 5, HOUSE = 6, HARBOR_YARD = 7,
            POLICE = 8, FIRE = 9, SCHOOL = 10, HOSPITAL = 11;                    // 북미 도시 시설
    static final int CR_NONE = 0, CR_WATERTOWER = 1, CR_SPIRE = 2, CR_HVAC = 3, CR_HELIPAD = 4;

    public static final class Bldg {
        public int x0, z0, x1, z1, fh, style, crown, key;
        public short wall, trim, glass, floor, roof, acc;
        public int fv;                                                         // 외벽 변형 (창 리듬·띠·기둥) 0..3
        public int[] inset = {0}, top = {G + 10};
        public double dmg; public int ruin; public boolean core;
        /** 멀쩡한 건물 (유리·벽·바닥 온전, 무너진 층 없음) */
        public boolean intact;
        // 내부 설계 (layout): 남북 복도 c..c+1, 계단실 c+2..far+1 × zm-2..zm+3, 호실 벽 z 목록
        public boolean office, rooms = true, merge, lab, retail, museum;
        public boolean sn, ss, sw, se;                                         // 길에 닿은 면 (1층 가게 길가 문·간판)
        public int dy;                                                       // 도시 지면 높이 - 64 (북미 도시)
        public int c = NONE, far, zm, h1;
        public int[] bounds = {};
        public Unit[] units = {};
        public Unit[] gunits = null;                                           // 1층 가게: 이웃 호실을 합친 넓은 가게 (없으면 units 그대로)
        public boolean[] gopen0, gopen1;                                       // 1층에서 허문 호실 사이 벽 (z - z0)
        int roofTop() { return top[top.length - 1]; }
        public boolean plan() { return c != NONE; }
    }

    /** 호실 하나 (같은 칸이 층마다 반복됨). 번호 = (층+1)*100 + idx+1 */
    public static final class Unit {
        public int side, idx, za, zb, xa, xb, doorX, door, signX, signZ, bedX, bedZ, chestX, chestZ, farZ, nearZ, midZ;
        /** 요구 #205 도면 세대 (PlanUnits): 종류(-1 = 없음) · 돌림 · 도면 (0,0) 세계 좌표 */
        public int pk = -1, pq, pox, poz;
    }
    static final int NONE = Integer.MIN_VALUE;

    static double r(Lot L, int salt) { return Noise.rnd(L.key, salt, 0, 41); }

    static Bldg spec(Lot L, District d) {
        double vac = d == District.SUBURB ? 0.12 : d == District.HARBOR ? 0.12 : 0.05;
        if (r(L, 1) < vac) return null;
        Bldg b = new Bldg();
        b.key = L.key;
        int m = 0, front = 0;
        double h;
        switch (d) {
            case MIDTOWN -> {
                double cd = Math.hypot((L.x0 + L.x1) / 2.0, (L.z0 + L.z1) / 2.0 + 1000) / 1300.0;
                double t = Math.max(0.15, 1 - cd);
                h = 34 + (40 + 175 * t) * Math.pow(r(L, 2), 1.5);
                b.style = r(L, 3) < 0.35 ? MODERN : r(L, 3) < 0.7 ? DECO : PREWAR;
            }
            case DOWNTOWN -> {
                double cd = Math.hypot((L.x0 + L.x1) / 2.0, (L.z0 + L.z1) / 2.0 + 240) / 900.0;
                h = 28 + (30 + 150 * Math.max(0.15, 1 - cd)) * Math.pow(r(L, 2), 1.6);
                b.style = r(L, 3) < 0.45 ? MODERN : r(L, 3) < 0.7 ? DECO : PREWAR;
            }
            case UPTOWN -> {
                boolean avenue = L.w || L.e;
                double q = r(L, 3);
                b.style = avenue ? (q < 0.55 ? PREWAR : q < 0.8 ? DECO : MODERN) : (q < 0.62 ? BROWNSTONE : q < 0.86 ? PREWAR : DECO);
                h = b.style == BROWNSTONE ? 12 + 10 * r(L, 2) : avenue ? 22 + 30 * Math.pow(r(L, 2), 1.3) : 16 + 16 * r(L, 2);
            }
            case CAPITOL -> {
                double q = r(L, 3);
                b.style = q < 0.42 ? CLASSIC : q < 0.62 ? DECO : q < 0.82 ? MODERN : PREWAR;
                m = b.style == CLASSIC ? 4 : 2;
                h = b.style == CLASSIC ? 14 + 22 * r(L, 2) : 18 + 34 * Math.pow(r(L, 2), 1.2);
            }
            case SUBURB -> { b.style = HOUSE; h = 8; }
            default -> {   // HARBOR
                if (r(L, 2) < 0.5) { b.style = HARBOR_YARD; h = 0; m = 2; }
                else { b.style = INDUSTRIAL; h = 10 + 8 * r(L, 4); m = 3; }
            }
        }
        if (b.style == HOUSE) {
            // 길 쪽 앞마당 5칸, 옆 3칸, 뒤 6칸
            int fx0 = 3, fx1 = 3, fz0 = L.n ? 5 : 6, fz1 = L.s ? 5 : 6;
            b.x0 = L.x0 + fx0; b.x1 = L.x1 - fx1; b.z0 = L.z0 + fz0; b.z1 = L.z1 - fz1;
        } else { b.x0 = L.x0 + m; b.x1 = L.x1 - m; b.z0 = L.z0 + m; b.z1 = L.z1 - m; }
        if (b.x1 - b.x0 < 5 || b.z1 - b.z0 < 5) return null;
        int H = (int) Math.min(236, Math.max(6, h));
        b.fh = floorH(b.style, Noise.rnd(L.x0, L.z0, 77, 1193));               // 층 높이는 짝수(왕복 계단)
        H = Math.max(b.fh + 1, H - H % b.fh);
        palette(b, L);
        int minDim = Math.min(b.x1 - b.x0, b.z1 - b.z0);
        // 층계(셋백)
        if (H > 70 && b.style == DECO && minDim >= 20) {
            b.inset = new int[]{0, 3, 6, 9}; b.top = new int[]{G + (int) (H * 0.62), G + (int) (H * 0.82), G + (int) (H * 0.93), G + H};
        } else if (H > 60 && minDim >= 16) {
            b.inset = new int[]{0, 2}; b.top = new int[]{G + (int) (H * 0.7), G + H};
        } else { b.inset = new int[]{0}; b.top = new int[]{G + H}; }
        for (int i = 0; i < b.top.length; i++) b.top[i] -= (b.top[i] - G) % b.fh;
        b.dmg = 0.06 + 0.07 * d.danger + 0.2 * r(L, 6);
        b.ruin = r(L, 7) < 0.1 + 0.05 * d.danger && H > 16 ? (int) (H * (0.15 + 0.3 * r(L, 8))) : 0;
        if (r(L, 9) < INTACT) { b.intact = true; b.dmg = 0.012; b.ruin = 0; }       // 대부분(83%) 건물은 거의 멀쩡함
        b.core = H >= 12 && minDim >= 12 && b.style != HOUSE;
        double cr = r(L, 9);
        b.crown = switch (b.style) {
            case PREWAR, BROWNSTONE -> cr < 0.45 && H < 120 ? CR_WATERTOWER : cr < 0.6 ? CR_HVAC : CR_NONE;
            case DECO -> H > 120 ? CR_SPIRE : cr < 0.4 ? CR_WATERTOWER : CR_HVAC;
            case MODERN -> H > 150 && cr < 0.5 ? CR_SPIRE : cr < 0.3 ? CR_HELIPAD : CR_HVAC;
            case INDUSTRIAL -> CR_HVAC;
            default -> CR_NONE;
        };
        b.office = b.style == CLASSIC || (d == District.MIDTOWN || d == District.DOWNTOWN) && (b.style == DECO || b.style == MODERN);
        layout(b);
        return b;
    }

    // ================================================================== 내부 설계
    /**
     * 층 f 의 바닥 = G + f*fh. 남북으로 긴 2칸 복도(c, c+1), 복도 동쪽에 왕복 계단실:
     * 근처 층계참 x=c+2, A줄(z zm-1..zm)이 동쪽으로 h1칸 오르고, 먼 층계참 x=far, B줄(z zm+1..zm+2)이 서쪽으로 h1칸 올라 다음 층.
     * 복도 양쪽은 z 방향 6~9칸 간격 호실(문은 복도 벽). 옥상엔 계단탑(서쪽 문).
     */
    public static void layout(Bldg b) {
        if (b.style == HOUSE || b.style == HARBOR_YARD) return;
        int W = b.x1 - b.x0, D = b.z1 - b.z0, h1 = b.fh / 2;
        if (W < 6 + h1 || D < 14) { b.inset = new int[]{0}; b.top = new int[]{b.roofTop()}; return; }
        int c = Math.min((b.x0 + b.x1) / 2 - 1, b.x1 - 5 - h1);
        if (c - b.x0 - 2 < 3) c = b.x0 + 1;                                        // 서쪽 호실이 너무 얕으면 복도를 서쪽 벽에 붙임
        b.c = c; b.h1 = h1; b.far = c + 3 + h1; b.zm = (b.z0 + b.z1) / 2 - 1;
        int zm = b.zm;
        int maxS = Math.min(Math.min(c - b.x0 - 1, b.x1 - 1 - (b.far + 1)), Math.min(zm - 2 - b.z0, b.z1 - 1 - (zm + 3)));
        for (int i = 0; i < b.inset.length; i++) b.inset[i] = Math.min(b.inset[i], Math.max(0, maxS));   // 층계(셋백)가 계단실을 자르지 않게
        if (b.crown == CR_HELIPAD) b.crown = CR_HVAC;
        b.rooms = b.style != INDUSTRIAL;
        // 호실 벽(z)
        int[] w = new int[40]; int n = 0;
        w[n++] = zm - 2; w[n++] = zm + 3;
        int z = zm - 2, i = 0;
        int pk = b.rooms ? PlanUnits.choose(b, c <= b.x0 + 1 ? -1 : c - 2 - b.x0, b.x1 - c - 4) : -1;   // 요구 #205 도면 세대
        if (pk >= 0) {                                                             // 세대 벽 간격 = 도면 폭 (남는 칸 4 이하면 마지막 세대가 넓어짐)
            int S = PlanUnits.iw(pk) + 1;
            while (n < 38) { int r = z - b.z0; if (r - S <= 4) break; z -= S; w[n++] = z; }
            z = zm + 3;
            while (n < 38) { int r = b.z1 - 1 - z; if (r - S <= 4) break; z += S; w[n++] = z; }
        } else {
            while (n < 38) { int nz = z - (6 + (Noise.hash(b.key, i++, 1, 81) & 3)); if (nz - b.z0 < 4) break; w[n++] = nz; z = nz; }
            z = zm + 3;
            while (n < 38) { int nz = z + (6 + (Noise.hash(b.key, i++, 2, 81) & 3)); if (b.z1 - 1 - nz < 4) break; w[n++] = nz; z = nz; }
        }
        int[] bd = new int[n + 2];
        bd[0] = b.z0; System.arraycopy(w, 0, bd, 1, n); bd[n + 1] = b.z1 - 1;
        java.util.Arrays.sort(bd);
        b.bounds = bd;
        b.merge = b.far + 2 <= b.x1 - 2;
        if (!b.rooms) return;
        java.util.ArrayList<Unit> us = new java.util.ArrayList<>();
        for (int side = 0; side < 2; side++) {
            if (side == 0 && c <= b.x0 + 1) continue;
            for (int j = 0; j + 1 < bd.length; j++) {
                int za = bd[j] + 1, zb = bd[j + 1] - 1;
                boolean mid = za == zm - 1;
                if (side == 1 && mid) continue;                                    // 동쪽 가운데는 계단실(뒤쪽은 북쪽 호실에 붙음)
                if (zb < za) continue;
                Unit u = new Unit();
                u.side = side; u.idx = us.size(); u.za = za; u.zb = zb;
                u.xa = side == 0 ? b.x0 + 1 : c + 3; u.xb = side == 0 ? c - 2 : b.x1 - 2;
                u.doorX = side == 0 ? c - 1 : c + 2;
                u.door = mid ? zm : zb < zm ? Math.max(za, zb - 1) : Math.min(zb, za + 1);
                u.signX = side == 0 ? c : c + 1;
                u.signZ = u.door < zm ? u.door + 1 : u.door - 1;                   // 문 옆 벽 (가운데 쪽)
                int farEnd = u.door < zm ? za : zb;                                // 문에서 먼 쪽 끝
                int nearEnd = u.door < zm ? zb : za;
                if (mid) { farEnd = zb; nearEnd = za; }
                u.farZ = farEnd; u.nearZ = nearEnd; u.midZ = (za + zb) / 2;
                u.bedX = side == 0 ? u.xa : u.xb; u.bedZ = farEnd;
                u.chestX = side == 0 ? u.xa : u.xb; u.chestZ = nearEnd == farEnd ? farEnd : nearEnd;
                if (u.chestZ == u.bedZ) u.chestX = side == 0 ? u.xa + 2 : u.xb - 2;
                if (!mid) PlanUnits.assign(b, u, pk);
                us.add(u);
            }
        }
        b.units = us.toArray(new Unit[0]);
        groundShops(b);
    }

    /**
     * 1층 가게 합치기 (v3): 같은 쪽 이웃 호실 둘을 합쳐 넓은 가게로 (3개 중 2번쯤, 합친 폭 19칸까지). 로비 호실은 그대로.
     * 가게 수가 줄고 한 가게가 넓어짐 — 실제 거리처럼 좁은 가게만 줄줄이 붙지 않게.
     */
    static void groundShops(Bldg b) {
        if (!b.retail || b.units.length == 0) return;
        b.gopen0 = new boolean[b.z1 - b.z0 + 2]; b.gopen1 = new boolean[b.z1 - b.z0 + 2];
        java.util.ArrayList<Unit> out = new java.util.ArrayList<>();
        for (int side = 0; side < 2; side++) {
            java.util.ArrayList<Unit> row = new java.util.ArrayList<>();
            for (Unit u : b.units) if (u.side == side) row.add(u);
            row.sort((p, q) -> Integer.compare(p.za, q.za));
            for (int i = 0; i < row.size(); i++) {
                Unit u = row.get(i);
                Unit v = i + 1 < row.size() ? row.get(i + 1) : null;
                boolean can = v != null && v.za == u.zb + 2 && !Interior.lobbyUnit(b, u) && !Interior.lobbyUnit(b, v)
                        && v.zb - u.za + 1 <= 19 && pick(b, u.idx, side, 1192, 3) != 0;
                if (!can) { out.add(u); continue; }
                Unit m = new Unit();
                m.side = side; m.idx = 100 + u.idx; m.za = u.za; m.zb = v.zb; m.xa = u.xa; m.xb = u.xb; m.doorX = u.doorX;
                m.door = Math.abs(u.door - b.zm) < Math.abs(v.door - b.zm) ? u.door : v.door;      // 복도 문은 하나 (가운데 쪽)
                m.signX = u.signX; m.signZ = m.door < b.zm ? m.door + 1 : m.door - 1;
                boolean north = m.door < b.zm;
                m.farZ = north ? m.za : m.zb; m.nearZ = north ? m.zb : m.za; m.midZ = (m.za + m.zb) / 2;
                m.bedX = u.bedX; m.bedZ = m.farZ; m.chestX = u.chestX; m.chestZ = m.nearZ;
                (side == 0 ? b.gopen0 : b.gopen1)[u.zb + 1 - b.z0] = true;
                out.add(m); i++;
            }
        }
        b.gunits = out.toArray(new Unit[0]);
    }
    /**
     * 층 높이 (블록 = 1 m, 짝수: 왕복 계단 두 단): 실제 층고 — 주거 3.0~3.6 m, 사무 3.6~4.2 m, 상업 3.7~4.9 m, 창고 6 m 이상.
     * 마인크래프트에선 같은 높이도 낮아 보여 한 단계 높게. 건물마다 다르게.
     */
    static int floorH(int style, double r) {
        return switch (style) {
            case BROWNSTONE -> r < 0.5 ? 4 : 6;
            case PREWAR -> r < 0.35 ? 4 : 6;
            case MODERN -> r < 0.2 ? 4 : 6;
            case CLASSIC, INDUSTRIAL -> r < 0.5 ? 6 : 8;
            case HOUSE -> 4;
            default -> 6;
        };
    }
    /** 1층 가게 층이면 합친 가게 목록, 아니면 원래 호실 */
    static Unit[] unitsOn(Bldg b, int fl) { return fl == 0 && b.gunits != null ? b.gunits : b.units; }
    static boolean gOpen(Bldg b, int side, int z, int fl) {
        if (fl != 0 || b.gunits == null) return false;
        boolean[] a = side == 0 ? b.gopen0 : b.gopen1; int i = z - b.z0;
        return i >= 0 && i < a.length && a[i];
    }

    /** (x,y,z) 가 건물 안쪽(외벽 안, 지붕 아래, 무너지지 않은 높이 판단은 제외)인지 — 장식 단계용 */
    public static boolean interior(Bldg b, int x, int y, int z) {
        int ex = Math.min(x - b.x0, b.x1 - 1 - x), ez = Math.min(z - b.z0, b.z1 - 1 - z), edge = Math.min(ex, ez);
        if (edge < 1) return false;
        int k = 0;
        while (k < b.top.length - 1 && y > b.top[k]) k++;
        return edge > b.inset[k] && y < b.top[k];
    }

    static short innerWall(Bldg b) {
        if (b.style == INDUSTRIAL) return B_CMU_BLOCK;
        if (b.style == CLASSIC) return B_DRYWALL_BEIGE;
        if (b.office || b.style == HOSPITAL || b.lab) return B_DRYWALL_WHITE;
        if (b.style == SCHOOL) return B_DRYWALL_SAGE;
        int k = Math.floorMod(b.key, 3);                                           // 주거: 세대 벽 색은 건물마다
        return k == 0 ? B_DRYWALL_WHITE : k == 1 ? B_DRYWALL_BEIGE : B_DRYWALL_SAGE;
    }
    static boolean hole(Bldg b, int x, int ySlab, int z, int fl) {
        return !b.intact && fl >= 1 && (x < b.c - 2 || x > b.c + 3) && Noise.value3(x / 7.0, ySlab / 3.0, z / 7.0) > 0.84 - b.dmg * 0.3;
    }
    static Unit unitAt(Bldg b, int x, int z) { return unitAt(b, x, z, -1); }
    static Unit unitAt(Bldg b, int x, int z, int fl) {
        int side = x < b.c ? 0 : 1;
        for (Unit u : unitsOn(b, fl)) if (u.side == side && z >= u.za && z <= u.zb && x >= u.xa && x <= u.xb) return u;
        return null;
    }
    static int opp(int d) { return (d + 2) & 3; }
    static int pick(Bldg b, int a, int c, int salt, int n) { return (Noise.hash(b.key, a, c, salt) & 0x7fffffff) % n; }

    // ================================================================== 가구
    /**
     * 호실 가구. uu = 창가(바깥벽)에서 안쪽으로 몇 칸, n = 호실 깊이(복도 벽 앞까지).
     * 줄(z): far = 문에서 먼 끝(침대·책장), near = 문 쪽 끝(부엌·사무용품), 문 줄·가운데 줄은 통로로 비움.
     * 남은 줄: 첫 줄 식탁/책상, 둘째 줄 소파, 나머지 깔개.
     */
    static short furnish(Bldg b, Unit u, int x, int y, int z, int fl, int fy) {
        int F = u.side == 0 ? 3 : 1, C = opp(F);                                   // F = 창가 쪽, C = 복도 쪽
        int n = u.xb - u.xa + 1, uu = u.side == 0 ? x - u.xa : u.xb - x;
        if (z < u.za || z > u.zb || uu < 0 || uu >= n) return AIR;
        int toward = u.farZ < u.nearZ ? 0 : 2;                                     // 문 쪽 → 먼 쪽 방향(북/남)
        boolean special = b.style == POLICE && fl >= 1 || b.style == FIRE && fl >= 1;   // v4 3단계: 경찰서 위층·소방서 위층은 시설 전용 방
        if (!b.lab && b.style != SCHOOL && b.style != HOSPITAL && !special) {      // 세부 구획 (아파트 세대·사무실 층·1층 가게)
            if (fl == 0 && b.retail) return Interior.retail(b, u, x, y, z, fl, fy);
            if (b.office) return Interior.office(b, u, x, y, z, fl, fy);
            if (Interior.fitsApartment(b, u)) return Interior.apartment(b, u, x, y, z, fl, fy);
        }
        boolean aisle = z == u.door || z == u.midZ;
        int slab = y - fy;
        if (b.style == POLICE && fl >= 1) return Police.room(b, u, x, y, z, fl, fy, uu, n, toward, slab);     // v5 경찰서 방 (Police.java)
        if (fy == b.fh - 1) {                                                      // 천장 형광등 (비상 전원 남은 곳만 켜짐)
            boolean lamp = z == u.midZ && (b.office || b.lab ? uu % 5 == 2 : uu == n / 2);
            if (!lamp || hole(b, x, slab + b.fh, z, fl + 1)) return AIR;
            return (Noise.rnd(x, y, z, 130) < 0.3 ? CEIL_LIT : CEIL)[toward == 0 ? 1 : 1];
        }
        if (b.style == SCHOOL && fl == 0 && u.idx == 0) return cafeteria(b, u, x, y, z, fl, fy, uu, n, toward, slab);
        if (b.style == SCHOOL) return classroom(b, u, x, y, z, fl, fy, uu, n, toward, slab);
        if (b.style == FIRE && fl >= 1) return fireRoom(b, u, x, y, z, fl, fy, uu, n, toward, slab);
        if (b.style == HOSPITAL) return ward(b, u, x, y, z, fl, fy, uu, n, toward, slab);
        if (fy == 2) {                                                             // 둘째 칸: 책상 위 물건·벽장·키 큰 가구 위쪽
            short lo = furnish(b, u, x, y - 1, z, fl, 1);
            if (lo == FRIDGE_L[toward]) return FRIDGE_U[toward];
            if (lo >= COOLER_L[0] && lo <= COOLER_L[3]) return COOLER_U[toward];
            if (lo >= VAT_L[0] && lo <= VAT_L[3]) return VAT_U[toward];
            if (lo == SINK) return MED[toward];                                    // 개수대 위 의약품 보관함
            if (b.lab && lo == IRON_TOP) return (Math.floorMod(uu - 1, 4) == 0 ? MICRO : CENTRI)[C];
            if (b.office && (lo == SPRUCE_TOP || lo == DARK_TOP) && z != u.nearZ && Noise.rnd(x, y, z, 131) < 0.75) return COMPUTER[C];
            if (!b.office && !b.lab && lo == BARREL && z == u.farZ) return TV[opp(toward)];
            return AIR;
        }
        if (fy != 1 || hole(b, x, slab, z, fl)) return AIR;
        int rowA = NONE, rowB = NONE, step = toward == 0 ? -1 : 1;
        for (int zz = u.farZ - step; zz != u.nearZ && zz >= u.za && zz <= u.zb; zz -= step) {
            if (zz == u.door || zz == u.midZ) continue;
            if (rowA == NONE) rowA = zz; else if (rowB == NONE) { rowB = zz; break; }
        }
        int dirX = u.side == 0 ? 1 : -1;                                           // 창가 → 복도 방향의 x 부호
        if (b.lab) {                                                               // 연구소(아르케 별관)
            if (z == u.farZ) return uu <= Math.min(n - 2, 6) ? (uu % 2 == 0 ? BOOKSHELF : BARREL) : AIR;
            if (z == u.nearZ) return switch (uu) { case 0 -> BIN[toward]; case 1 -> SINK; case 2 -> n >= 4 ? VAT_L[toward] : AIR; case 3 -> n >= 6 ? VAT_L[toward] : AIR; default -> AIR; };
            if (aisle || uu == 0 || uu > n - 2) return AIR;
            return switch ((uu - 1) % 4) { case 0, 1 -> IRON_TOP; default -> AIR; };        // 양조기 자리 = 빈 칸 (12/13 바닐라 양조기 제거)
        }
        if (b.office) {                                                            // 사무실·관공서
            boolean gov = b.style == CLASSIC;
            if (z == u.farZ) return uu == 0 ? POTS[pick(b, fl, u.idx, 120, 4)] : uu <= Math.min(n - 2, 5) ? (gov || uu % 2 == 1 ? BOOKSHELF : FILING[opp(toward)]) : AIR;
            if (z == u.nearZ) return switch (uu) { case 0 -> FILING[toward]; case 1 -> gov ? LECTERN[toward] : COOLER_L[toward]; case 2 -> n >= 4 ? COMPOSTER : AIR; default -> AIR; };
            if (z == u.midZ) return uu >= 1 && uu <= n - 2 ? (gov ? CARPET_RED : CARPET_GRAY) : AIR;
            if (aisle || uu == 0 || uu > n - 3) return AIR;
            return switch ((uu - 1) % 3) { case 0 -> gov ? DARK_TOP : SPRUCE_TOP; case 1 -> gov ? CHAIR[C] : OCHAIR[F]; default -> AIR; };
        }
        // 아파트 호실
        if (z == u.farZ) {
            if (uu <= 1) {
                int hx = u.side == 0 ? u.xa : u.xb, fx = hx + dirX;
                if (!interior(b, hx, y, z) || !interior(b, fx, y, z) || hole(b, hx, slab, z, fl) || hole(b, fx, slab, z, fl)) return AIR;
                return bed(pick(b, fl, u.idx, 121, 6), F, uu == 0);
            }
            if (uu == 2 && n >= 5) return BARREL;                                  // 협탁
            return uu >= 3 && uu <= Math.min(5, n - 2) ? BOOKSHELF : AIR;
        }
        if (z == u.nearZ) return switch (uu) {                                     // 부엌: 냉장고·가스레인지·개수대(위에 약장)·작업대·조리대
            case 0 -> FRIDGE_L[toward];
            case 1 -> STOVE[toward];
            case 2 -> n >= 4 ? SINK : AIR;
            case 3 -> n >= 5 ? CRAFTING : AIR;
            case 4 -> n >= 6 ? SPRUCE_TOP : AIR;
            default -> uu == n - 1 && Noise.rnd(b.key, fl, u.idx, 132) < 0.12 ? TRASH[toward] : AIR;
        };
        if (z == rowA && n >= 4) {                                                 // 식탁 + 의자 둘
            int tU = Math.max(1, Math.min(n / 2, n - 2));
            if (uu == tU) return SPRUCE_TOP;
            if (uu == tU - 1) return CHAIR[F];
            if (uu == tU + 1 && uu <= n - 2) return CHAIR[C];
            return AIR;
        }
        if (z == rowB) return uu <= Math.min(2, n - 2) ? SOFA[opp(toward)] : AIR; // 소파 (식탁 쪽을 봄)
        if (z == u.door && z != u.midZ) return uu == 0 ? POTS[pick(b, fl, u.idx, 122, 4)] : AIR;
        if (uu >= 1 && uu <= n - 2) return CARPETS[pick(b, fl, u.idx, 123, CARPETS.length)];
        return AIR;
    }

    /** 사무 건물 1층 로비: 안내 데스크, 벽 쪽 벤치, 입구·모서리 화분, 천장 등 */
    /** 박물관 전시실: 받침대 위 유리 진열장 격자 + 자유롭게 선 전시 벽 + 긴 의자 + 천장등 */
    static short gallery(Bldg b, int x, int y, int z, int fy) {
        int lx = x - b.x0, lz = z - b.z0;
        if (fy == b.fh - 1) return Math.floorMod(lx, 6) == 3 && Math.floorMod(lz, 6) == 3 ? CEIL_LIT[0] : AIR;
        if (Math.abs(x - b.c) <= 2 || Math.abs(x - (b.c + 1)) <= 2) return AIR;                  // 복도 따라 통로
        if (Math.floorMod(lx, 14) == 7 && Math.floorMod(lz, 12) >= 3 && Math.floorMod(lz, 12) <= 8 && fy <= b.fh - 3) return B_DRYWALL_WHITE;   // 전시 벽
        if (Math.floorMod(lx, 7) == 3 && Math.floorMod(lz, 6) == 2) {
            if (fy == 1) return B_MARBLE_WHITE;                                                   // 받침대
            if (fy == 2) return GLASS;                                                            // 유리 진열장
        }
        if (fy == 1 && Math.floorMod(lx, 14) == 10 && Math.floorMod(lz, 12) == 6) return SOFA[Math.floorMod(lz / 12, 2) == 0 ? 0 : 2];
        return AIR;
    }

    static short lobby(Bldg b, int x, int y, int z, int fy) {
        int c = b.c, zm = b.zm;
        if (b.style == POLICE && c > b.x0 + 3 && x < c - 1) return Police.holding(b, x, y, z, fy);   // 1층 서쪽: 유치장 · 면회실 (Police.java)
        if (b.style == POLICE) { short k = Police.lobby(b, x, y, z, fy); if (k >= 0) return k; }       // 깃발 · 감시 데스크 · 표지판
        if (fy == b.fh - 1) return Math.floorMod(x - b.x0, 6) == 3 && Math.floorMod(z - b.z0, 6) == 3 ? (Noise.rnd(x, y, z, 133) < 0.4 ? CEIL_LIT : CEIL)[0] : AIR;
        boolean wallW = x == b.x0 + 1, wallE = x == b.x1 - 2;
        if ((wallW || wallE) && (z == b.z0 + 2 || z == b.z0 + 3) && b.z1 - b.z0 > 12) {                 // 자판기 둘 (재고 랜덤)
            boolean empty = Noise.rnd(x, b.key, z, 134) < 0.4;
            int f = wallW ? 1 : 3;
            if (fy == 1) return (empty ? VEND_EL : VEND_L)[f];
            if (fy == 2) return (empty ? VEND_EU : VEND_U)[f];
            return AIR;
        }
        if (wallW && z == b.z1 - 3) { if (fy == 1) return COOLER_L[1]; if (fy == 2) return COOLER_U[1]; return AIR; }
        if (fy >= 2) {                                                             // 2칸 높이 가구의 윗부분 (안내 데스크·라운지 의자), 벽 그림
            int rz0 = zm - 5;
            if (rz0 > b.z0 + 2 && z == rz0 && x >= c + 3 && x <= c + 6 && x <= b.x1 - 3) { int ox = x <= c + 4 ? c + 3 : c + 5; short k = Obj.cell(Obj.RECEPTION_DESK, 0, ox, y - fy + 1, rz0, x, y, z); return k < 0 ? AIR : k; }
            return lobbyLounge(b, x, y, z, fy);
        }
        if (b.style == POLICE && fy == 1 && z == b.z0 + 3 && x >= c + 3 && x <= c + 6) return QUARTZ_TOP;   // 민원 데스크
        if (b.style == POLICE && fy == 2 && z == b.z0 + 3 && x == c + 4) return COMPUTER[2];
        boolean corner = (x == b.x0 + 1 || x == b.x1 - 2) && (z == b.z0 + 1 || z == b.z1 - 2);
        if (corner || (x == c - 1 || x == c + 2) && (z == b.z0 + 1 || z == b.z1 - 2)) return POTS[pick(b, x, z, 124, 4) == 2 ? 0 : pick(b, x, z, 124, 4)];
        if ((x == b.x0 + 1 || x == b.x1 - 2) && Math.floorMod(z - b.z0, 5) == 2 && z > b.z0 + 2 && z < b.z1 - 3) return SOFA[x == b.x0 + 1 ? 3 : 1];
        int rz = zm - 5;
        if (rz > b.z0 + 2 && x >= c + 3 && x <= c + 6 && x <= b.x1 - 3) {
            if (z == rz) { int ox = x <= c + 4 ? c + 3 : c + 5; short k = Obj.cell(Obj.RECEPTION_DESK, 0, ox, y - fy + 1, rz, x, y, z); return k < 0 ? AIR : k; }   // 안내 데스크 (입구 쪽을 봄)
            if (z == rz + 1 && (x == c + 4 || x == c + 5)) return OCHAIR[2];
        }
        return lobbyLounge(b, x, y, z, fy);
    }
    /** 로비 서쪽 넓은 바닥: 라운지 묶음(의자-탁자-의자) 6칸마다, 벽 그림, 화분 */
    static short lobbyLounge(Bldg b, int x, int y, int z, int fy) {
        boolean wallW = x == b.x0 + 1, wallE = x == b.x1 - 2;
        if (fy == 2 && (wallW || wallE) && Math.floorMod(z - b.z0, 5) == 0 && z > b.z0 + 3 && z < b.z1 - 3) return WALL_ART[wallW ? 1 : 3];
        int lx = x - (b.x0 + 3), lz = z - (b.z0 + 4);
        if (lx < 0 || x > b.c - 3 || lz < 0 || z > b.z1 - 5) return AIR;
        int gx = Math.floorMod(lx, 5), gz = Math.floorMod(lz, 6);
        if (gx != 1 || gz > 2) return gx == 3 && gz == 1 && fy == 1 ? PLANTER_BOX[0] : AIR;
        if (gz == 0) { short k = Obj.cell(Obj.LOUNGE_CHAIR, 2, x, y - fy + 1, z, x, y, z); return k < 0 ? AIR : k; }
        if (gz == 1) return fy == 1 ? COFFEE_TABLE[0] : AIR;
        short k = Obj.cell(Obj.LOUNGE_CHAIR, 0, x, y - fy + 1, z, x, y, z); return k < 0 ? AIR : k;
    }

    /**
     * 물류창고 (v3): x 6칸 주기 [통로 2 · 랙 2(등 맞댄 팔레트 랙, 통로를 봄) · 통로 2], z 14칸 주기 [교차 통로 2 · 랙 6개(2칸씩)].
     * 1층: 문 쪽 하역장(포장 팔레트·빈 팔레트·핸드카·지게차·Create 포장기 + 개구리 포트), 4구역마다 하나는 Create 포장 줄(포장기·포장 상자·금고·슈트·체인 컨베이어).
     * 통로에 지게차, 벽 쪽 선반·종이 상자·드럼, 천장 사슬등.
     */
    static short industrial(Bldg b, int x, int y, int z, int fl, int fy) {
        int ex = Math.min(x - b.x0, b.x1 - 1 - x), ez = Math.min(z - b.z0, b.z1 - 1 - z);
        boolean nearCore = b.plan() && x >= b.c - 2 && x <= b.far + 3 && z >= b.zm - 4 && z <= b.zm + 5 || b.plan() && x >= b.c - 1 && x <= b.c + 2;
        if (nearCore || hole(b, x, y - fy, z, fl)) return AIR;
        int px = Math.floorMod(x - b.x0, 6), pz = Math.floorMod(z - b.z0, 14), seg = Math.floorDiv(z - b.z0, 14), col6 = Math.floorDiv(x - b.x0, 6);
        int base = y - fy + 1;
        // 천장 사슬등 (통로 위)
        boolean hang = (px == 0 || px == 5) && Math.floorMod(z - b.z0, 7) == 4;
        if (hang && fy >= b.fh - 2) return CHAIN;
        if (hang && fy == b.fh - 3) return LANTERN_HANG;
        // 1층 하역장 (남북 벽 쪽 4줄)
        if (fl == 0 && ez >= 1 && ez <= 4 && ex >= 2) {
            int mid = (b.x0 + b.x1) / 2;
            boolean north = z - b.z0 < b.z1 - 1 - z;
            int zf = north ? b.z0 + 2 : b.z1 - 5;                                         // 지게차 (문 옆, 안쪽을 봄)
            if (x >= mid + 5 && x <= mid + 6 && z >= zf && z <= zf + 2 && whFree(b, mid + 5, mid + 6, zf, zf + 2, y - fy, fl)) { short k = Obj.cell(Obj.FORKLIFT, north ? 2 : 0, north ? mid + 6 : mid + 5, base, north ? zf + 2 : zf, x, y, z); return k < 0 ? AIR : k; }
            if (Math.abs(x - mid) <= 3) return AIR;                                       // 문 앞 비움
            if (fy == 1) {
                if (ez == 1 && Math.floorMod(x, 5) == 0) return CRF_PACKAGER[north ? 2 : 0];   // 벽 쪽 포장기 (안쪽을 봄)
                int r = Noise.hash(x, z, b.key, 128) & 7;
                if (ez >= 2 && ez <= 3) return r < 3 ? PALLET_BOXES[0] : r == 3 ? PALLET_STACK[0] : AIR;
            }
            if (fy == 2 && ez == 1 && Math.floorMod(x, 5) == 0) return CRF_FROGPORT;
            if (fy <= 2 && ez == 4 && Math.floorMod(x, 9) == 2) { short k = Obj.cell(Obj.HAND_TRUCK, north ? 2 : 0, x, base, z, x, y, z); return k < 0 ? AIR : k; }
            return AIR;
        }
        boolean rackZone = ex >= 3 && ez >= 5 && pz >= 2;
        if (rackZone && (px == 2 || px == 3)) {
            if (fl == 0 && Math.floorMod(seg + col6, 4) == 1) {                          // Create 포장 줄
                int t = (pz - 2) % 4, f = px == 2 ? 3 : 1;
                if (fy == 4 && t == 0 && px == 2) return CRF_CHAIN_CONV;
                return switch (t) {
                    case 0 -> fy == 1 ? CRF_PACKAGER[f] : fy == 2 ? CRF_FROGPORT : AIR;
                    case 1 -> fy <= 2 ? CRF_CARDBOARD_B : AIR;
                    case 2 -> fy <= 2 ? CRF_VAULT_X : AIR;
                    default -> fy == 1 ? CRF_DEPOT : fy <= 3 ? CRF_CHUTE : AIR;
                };
            }
            if (fy > 4) return AIR;
            int q = (pz - 2) / 2, za = b.z0 + seg * 14 + 2 + q * 2;
            if (!whFree(b, x, x, za, za + 1, y - fy, fl) || Math.min(za - b.z0, b.z1 - 1 - (za + 1)) < 5) return AIR;   // 랙 두 칸이 다 놓일 때만
            int f = px == 2 ? 3 : 1;
            short k = Obj.cell(Obj.PALLET_RACK, f, x, base, f == 3 ? za + 1 : za, x, y, z);
            return k < 0 ? AIR : k;
        }
        // 통로의 지게차 (구역마다 가끔)
        if (rackZone && (px == 4 || px == 5) && pz >= 5 && pz <= 7 && fy <= 3 && Noise.rnd(seg, col6, b.key * 7 + fl, 129) < 0.3
                && whFree(b, x - px + 4, x - px + 5, z - pz + 5, z - pz + 7, y - fy, fl) && Math.min(x - px + 4 - b.x0, b.x1 - 1 - (x - px + 5)) >= 3) {
            short k = Obj.cell(Obj.FORKLIFT, 2, x - px + 5, base, z - pz + 7, x, y, z);
            return k < 0 ? AIR : k;
        }
        // 벽 쪽: 선반 / 종이 상자 / 드럼
        if (ex == 1 && ez >= 3 && fy <= 2) {
            int r = Math.floorMod(z - b.z0, 7);
            if (r <= 2) return MSHELF[x < (b.x0 + b.x1) / 2 ? 1 : 3];
            if (r <= 4) return CRF_CARDBOARD;
            if (r == 5) return fy == 1 ? DRUM[0] : Noise.rnd(x, y, z, 135) < 0.35 ? DRUM[1] : AIR;
        }
        return AIR;
    }

    /** 창고 사각형 [xa..xb]×[za..zb] 가 계단·무너진 바닥에 안 걸리는지 (여러 칸 오브젝트가 반쪽만 생기지 않게) */
    static boolean whFree(Bldg b, int xa, int xb, int za, int zb, int y0, int fl) {
        for (int xx = xa; xx <= xb; xx++) for (int zz = za; zz <= zb; zz++) {
            if (b.plan() && xx >= b.c - 2 && xx <= b.far + 3 && zz >= b.zm - 4 && zz <= b.zm + 5 || b.plan() && xx >= b.c - 1 && xx <= b.c + 2) return false;
            if (hole(b, xx, y0, zz, fl)) return false;
        }
        return true;
    }

    /** 소방서 차고 문 번호 (북쪽 벽 기준 8칸마다 3칸 폭, 계단실·복도 피함) 또는 -1 */
    static int fireBay(Bldg b, int x) {
        int k = Math.floorDiv(x - b.x0 - 2, 8), off = Math.floorMod(x - b.x0 - 2, 8);
        if (k < 0 || off > 3) return -1;
        int bx = b.x0 + 2 + 8 * k;
        if (bx + 4 > b.x1 - 1) return -1;
        if (b.plan() && bx + 3 >= b.c - 1 && bx <= b.far + 2) return -1;
        return k;
    }
    /** 소방서 1층 차고: 차고 문마다 소방차 (북쪽을 봄) */
    static short garage(Bldg b, int x, int y, int z, int fy) {
        if (fy == b.fh - 1) return Math.floorMod(x - b.x0, 5) == 2 && Math.floorMod(z - b.z0, 6) == 3 ? CEIL_LIT[0] : AIR;
        int k = fireBay(b, x);
        if (k >= 0 && b.z1 - b.z0 >= 15) {
            int bx = b.x0 + 2 + 8 * k;
            int p = com.example.encroach.world.geo.Obj.partAt(com.example.encroach.world.geo.Obj.FIRE_TRUCK, 0, bx, y - fy + 1, b.z0 + 1, x, y, z);
            if (p >= 0) return part(FIRE_TRUCK_IDS(), 0, p);
        }
        if (x == b.x1 - 2 && fy == 1 && Math.floorMod(z, 3) == 0) return TOOL[3];
        return AIR;
    }
    static short[] FIRE_TRUCK_IDS() { return WRECKED_FIRE_TRUCK; }

    /** 교실: 먼 벽에 칠판, 칠판을 보는 책상 줄 */
    static short classroom(Bldg b, Unit u, int x, int y, int z, int fl, int fy, int uu, int n, int toward, int slab) {
        if (hole(b, x, slab, z, fl)) return AIR;
        int fb = opp(toward), mid = n / 2;
        if (z == u.farZ && fy >= 1 && fy <= 2 && n >= 5) {
            int xa = u.side == 0 ? u.xa + mid - 1 : u.xb - (mid + 1), xb2 = u.side == 0 ? u.xa + mid + 1 : u.xb - (mid - 1);
            int ox = fb == 0 ? Math.min(xa, xb2) : Math.max(xa, xb2);
            int p = com.example.encroach.world.geo.Obj.partAt(com.example.encroach.world.geo.Obj.CHALKBOARD, fb, ox, slab + 1, z, x, y, z);
            if (p >= 0) return part(CHALKBOARD, fb, p);
        }
        if (fy != 1) return AIR;
        if (z == u.farZ) return uu == 0 || uu == n - 1 ? POTS[pick(b, fl, u.idx, 961, 4)] : (n >= 5 && Math.abs(uu - mid) == 2 ? DARK_TOP : AIR);
        if (z == u.nearZ) return uu == 0 ? BOOKSHELF : uu == 1 ? FILING[toward] : AIR;
        if (z == u.door || z == u.midZ && (u.zb - u.za) < 4) return AIR;
        return uu >= 1 && uu <= n - 2 && uu % 2 == 1 ? SCHOOL_DESK[toward] : AIR;
    }

    /**
     * v4 3단계 소방서 위층 방: 0 침실(먼 벽에 머리 둔 침대 줄 + 침대 사이 사물함) · 1 휴게실(소파·탁자·TV) · 2 주방(가스레인지·냉장고·싱크 줄 + 식탁)
     */
    static short fireRoom(Bldg b, Unit u, int x, int y, int z, int fl, int fy, int uu, int n, int toward, int slab) {
        if (hole(b, x, slab, z, fl)) return AIR;
        int role = Math.floorMod(u.idx + fl, 3), step = toward == 0 ? -1 : 1;
        boolean aisle = z == u.door || z == u.midZ;
        switch (role) {
            case 0 -> {
                int foot = u.farZ - step;
                if (fy != 1 || foot == u.door || foot == u.nearZ) return AIR;
                if (uu % 2 == 1 && uu <= n - 2) {
                    if (z == u.farZ) return bed(1 + u.idx % 3, toward, true);
                    if (z == foot) return bed(1 + u.idx % 3, toward, false);
                }
                if (z == u.farZ && uu % 2 == 0 && uu >= 2 && uu <= n - 2) return TOOL[opp(toward)];
                return AIR;
            }
            case 1 -> {
                if (fy != 1 || aisle) return AIR;
                if (z == u.farZ && uu >= 1 && uu <= Math.min(n - 2, 3)) return SOFA[opp(toward)];
                if (z == u.nearZ && uu == 1) return TV[toward];
                int rowA = u.farZ - 2 * step;
                if (z == rowA && uu == 2 && rowA != u.door && rowA != u.midZ) return COFFEE_TABLE[0];
                return AIR;
            }
            default -> {
                if (z == u.farZ) return switch (uu) { case 0 -> fy == 1 ? FRIDGE_L[opp(toward)] : fy == 2 ? FRIDGE_U[opp(toward)] : AIR; case 1 -> fy == 1 ? STOVE[opp(toward)] : AIR; case 2 -> fy == 1 ? SINK : AIR; default -> AIR; };
                if (aisle || fy != 1) return AIR;
                int rowA = u.farZ - 2 * step;
                if (z == rowA && uu >= 1 && uu <= n - 2) return uu % 3 == 0 ? OAK_FENCE : DARK_TOP;     // 긴 식탁 (다리 = 울타리)
                return AIR;
            }
        }
    }

    /** v4 3단계 학교 1층 첫 호실 = 급식실: 긴 식탁 줄(통로 비움) + 먼 벽 배식대 */
    static short cafeteria(Bldg b, Unit u, int x, int y, int z, int fl, int fy, int uu, int n, int toward, int slab) {
        if (hole(b, x, slab, z, fl) || fy != 1) return AIR;
        if (z == u.farZ) return uu >= 1 && uu <= n - 2 ? (uu % 4 == 0 ? STOVE[opp(toward)] : IRON_TOP) : AIR;
        if (z == u.door || z == u.midZ || z == u.nearZ) return AIR;
        return uu >= 1 && uu <= n - 2 && uu % 3 != 0 ? FOOD_COURT_TABLE[0] : AIR;
    }

    /** 병실: 먼 벽에 머리를 둔 침대 + 사이사이 링거 걸이, 문 쪽에 약장·개수대 */
    static short ward(Bldg b, Unit u, int x, int y, int z, int fl, int fy, int uu, int n, int toward, int slab) {
        if (fl == 0 || hole(b, x, slab, z, fl)) return AIR;
        if (Math.floorMod(u.idx + fl, 4) == 3 && n >= 5) {                         // v4 3단계: 수술실 — 가운데 수술대 하나 + 천장 수술등 + 벽 쪽 장비 줄
            int mid = n / 2, mz = u.midZ == u.door ? u.farZ - (toward == 0 ? -2 : 2) : u.midZ;
            if (fy == b.fh - 1) return uu == mid && z == mz ? SEA_LANTERN : AIR;
            if (fy != 1) return z == u.farZ && fy == 2 && uu >= 1 && uu <= 3 ? COMPUTER[toward] : AIR;
            if (z == mz && uu == mid) return IRON_TOP;
            if (z == u.farZ) return switch (uu) { case 0 -> MED[toward]; case 1, 2, 3 -> DARK_TOP; case 4 -> BIN[toward]; default -> AIR; };
            if (z == u.nearZ && uu == 0) return SINK;
            return AIR;
        }
        int fb = opp(toward), footZ = u.farZ + (toward == 0 ? 1 : -1);
        int ux = u.side == 0 ? u.xa + uu : u.xb - uu;
        if ((z == u.farZ || z == footZ) && uu % 2 == 1 && uu <= n - 2 && fy == 1 && footZ != u.door && footZ != u.nearZ) {
            int p = com.example.encroach.world.geo.Obj.partAt(com.example.encroach.world.geo.Obj.HOSPITAL_BED, fb, ux, slab + 1, footZ, x, y, z);
            if (p >= 0) return part(HOSPITAL_BED, fb, p);
        }
        if (z == u.farZ && uu % 2 == 0 && uu >= 2 && uu <= n - 2 && fy <= 2) {
            int p = com.example.encroach.world.geo.Obj.partAt(com.example.encroach.world.geo.Obj.IV_STAND, toward, ux, slab + 1, z, x, y, z);
            if (p >= 0) return part(IV_STAND, toward, p);
        }
        if (z == u.nearZ) {
            if (uu == 0) return fy == 1 ? SINK : fy == 2 ? MED[toward] : AIR;
            if (uu == 1 && fy == 1) return BIN[toward];
            if (uu == 2 && fy == 1) return FILING[toward];
        }
        return AIR;
    }

    static short shaftWall(Bldg b) { return b.style == CLASSIC ? B_LIMESTONE : B_CMU_BLOCK; }

    static boolean isWall(Bldg b, int z) { for (int v : b.bounds) if (v == z) return true; return false; }
    static int seg(Bldg b, int z) { int j = 0; while (j + 2 < b.bounds.length && b.bounds[j + 1] < z) j++; return j; }
    static Unit doorUnit(Bldg b, int side, int z) { return doorUnit(b, side, z, -1); }
    static Unit doorUnit(Bldg b, int side, int z, int fl) {
        for (Unit u : unitsOn(b, fl)) if (u.side == side && u.door == z) {
            if (fl == 0 && b.gunits != null && Interior.streetUnit(b, side, u.midZ) == u) return null;      // 길가 문이 있는 가게는 뒷문(복도 문) 없음
            return u;
        }
        return null;
    }

    /** 실내 한 칸 (외벽·지붕이 아닌 곳). fl = 층, fy = 층 안 높이(0 = 바닥판) */
    static short inside(Bldg b, int x, int y, int z, int fl, int fy) {
        if (!b.plan()) {                                                           // 작은 건물: 구석 사다리
            if (x == b.x0 + 1 && z == b.z0 + 1) return fy == 0 && fl == 0 ? b.floor : LADDER_S;
            return fy == 0 ? b.floor : AIR;
        }
        int c = b.c, far = b.far, zm = b.zm, h1 = b.h1;
        short sw = shaftWall(b), iw = innerWall(b);
        boolean sz = z >= zm - 1 && z <= zm + 2;
        // ---- 계단실
        if (x >= c + 3 && x <= far + 1 && (z == zm - 2 || z == zm + 3) || x == far + 1 && sz) return sw;
        if (sz && x >= c + 3 && x <= far) {
            if (fl == 0 && fy == 0) return b.floor;
            if (x == far) return fy == h1 ? sw : AIR;                               // 먼 층계참
            if (z <= zm) return fy == x - (c + 2) ? SB_STAIR_E : AIR;              // A줄: 동쪽으로 오름
            int kk = c + 3 + h1 - x;                                               // B줄: 서쪽으로 오름
            if (fy == h1 + kk) return SB_STAIR_W;
            if (kk == h1 && fy == 0) return SB_STAIR_W;                            // 아래층 계단의 맨 윗단
            return AIR;
        }
        if (sz && x == c + 2) return fy == 0 ? b.floor : AIR;                      // 근처 층계참
        // ---- 복도
        if (x == c || x == c + 1) {
            if (fy == b.fh - 1 && x == c && (z == zm - 3 || z == zm + 4)) return EXIT[0];                // 계단 쪽 비상구 표시등
            if (fy == b.fh - 1 && x == c + 1 && Math.floorMod(z - zm, 6) == 0) return (Noise.rnd(x, y, z, 136) < 0.35 ? CEIL_LIT : CEIL)[0];
            if (fy == 1 && x == c && z == zm + 2 && b.rooms) return EXT[1];                             // 소화기 (서쪽 벽)
            if (fy == 0) return fl >= 1 && x == c && Math.floorMod(z - zm, 6) == 3 && Noise.rnd(x, y, z, 82) < 0.55 ? SEA_LANTERN : b.floor;
            return fy == b.fh - 1 && Noise.rnd(x, y, z, 51) < 0.01 ? COBWEB : AIR;
        }
        boolean open = !b.rooms || b.style == FIRE && fl == 0 || b.office && fl == 0 && !b.retail;     // 공장·사무 로비·소방서 차고: 트인 층
        if (fy == 0) {
            if (hole(b, x, y, z, fl)) return AIR;                                 // 무너진 바닥 (방 안만)
            Unit fu = open ? null : unitAt(b, x, z, fl);
            if (PlanUnits.on(b, fu, fl) && !isWall(b, z) && x != c - 1 && x != c + 2) return PlanUnits.cell(b, fu, x, 0, z, innerWall(b));
            return fu != null ? Interior.floor(b, fu, x, y, z, fl) : b.floor;     // 방 용도별 바닥재
        }
        if (open) {
            short f = b.museum ? gallery(b, x, y, z, fy) : b.style == FIRE ? garage(b, x, y, z, fy) : b.rooms ? lobby(b, x, y, z, fy) : industrial(b, x, y, z, fl, fy);
            if (f != AIR) return f;
            return fy == b.fh - 1 && Noise.rnd(x, y, z, 51) < 0.006 ? COBWEB : AIR;
        }
        // ---- 복도 벽 + 호실 문
        if (x == c - 1 || x == c + 2) {
            int side = x == c - 1 ? 0 : 1;
            if (fl == 0 && b.retail) {                                              // 1층 로비 호실은 복도와 트여 있음
                Unit lu = unitAt(b, side == 0 ? x - 1 : x + 1, z, fl);
                if (lu != null && Interior.lobbyUnit(b, lu) && fy < b.fh - 1) return AIR;
            }
            Unit u = doorUnit(b, side, z, fl);
            if (u != null && fy <= 2) {
                if (!b.intact && Noise.rnd(b.key, fl, u.idx, 83) < 0.15) return AIR;   // 떨어져 나간 문 (손상된 건물만)
                return side == 0 ? (fy == 1 ? DOOR_E_L : DOOR_E_U) : (fy == 1 ? DOOR_W_L : DOOR_W_U);
            }
            return iw;
        }
        // ---- 호실 사이 벽
        boolean east = x > c + 2;
        if (isWall(b, z) && !(east && x > far + 1 && z == zm - 2 && b.merge) && !gOpen(b, east ? 1 : 0, z, fl)) return iw;
        // 깊은 호실은 10칸마다 칸막이(가운데 출입구)
        int dd = east ? x - (c + 2) : (c - 1) - x;
        int depth = east ? (b.x1 - 2) - (c + 2) : (c - 1) - (b.x0 + 1);
        Unit u0 = unitAt(b, x, z, fl);
        if (PlanUnits.on(b, u0, fl)) {                                             // 요구 #205 도면 세대
            if (hole(b, x, slab0(y, fy), z, fl) && fy == 1) return AIR;
            return PlanUnits.cell(b, u0, x, fy, z, iw);
        }
        boolean planned = u0 != null && !b.lab && b.style != SCHOOL && b.style != HOSPITAL && (b.office || fl == 0 && b.retail || Interior.fitsApartment(b, u0));
        if (!planned && dd > 0 && dd % 10 == 0 && depth - dd >= 3) {
            int j = seg(b, z), mz = (b.bounds[j] + b.bounds[j + 1]) / 2;
            if (!(z == mz && fy <= 2)) return iw;
        }
        Unit un = unitAt(b, x, z, fl);
        if (un != null) { short f = furnish(b, un, x, y, z, fl, fy); if (f != AIR) return f; }
        return fy == b.fh - 1 && Noise.rnd(x, y, z, 51) < 0.006 ? COBWEB : AIR;
    }

    static int slab0(int y, int fy) { return y - fy; }

    /** 옥상 계단탑: 계단실 위를 덮고 서쪽에 출입구 */
    static void bulkhead(int x, int z, Bldg b, int top, short[] col) {
        int c = b.c, far = b.far, zm = b.zm;
        if (x < c + 1 || x > far + 1 || z < zm - 2 || z > zm + 3) return;
        boolean wall = x == c + 1 || x == far + 1 || z == zm - 2 || z == zm + 3;
        for (int y = top + 1; y <= top + 3; y++) {
            short blk = wall ? b.trim : AIR;
            if (x == c + 1 && (z == zm || z == zm + 1) && y <= top + 2) blk = AIR;
            set(col, y, blk);
        }
        set(col, top + 4, wall ? b.trim : (b.style == MODERN ? CONC_G : STONE_SLAB));
    }

    static final short[] ACCENTS = {B_GRANITE_DARK, B_LIMESTONE_TRIM, B_METAL_PANEL_DARK, B_BRICK_PAINTED, B_GRANITE_ROSE, B_PRECAST_WARM, B_DECO_TERRACOTTA, B_BROWNSTONE};
    static void palette(Bldg b, Lot L) {
        double p = r(L, 5);
        b.fv = (int) (r(L, 31) * 4);
        double ra = r(L, 32);
        switch (b.style) {
            case PREWAR -> { short[][] o = {{B_BRICK_RED, B_LIMESTONE_TRIM}, {B_BRICK_TAN, B_LIMESTONE}, {B_BRICK_BROWN, B_LIMESTONE_TRIM}, {B_BRICK_RED, B_GRANITE_DARK}, {B_BRICK_PAINTED, B_GRANITE_DARK}};
                short[] s = o[(int) (p * o.length)]; b.wall = s[0]; b.trim = s[1]; b.glass = GLASS; b.floor = B_HARDWOOD_OAK; b.roof = B_ROOF_GRAVEL; }
            case DECO -> { short[][] o = {{B_LIMESTONE, B_LIMESTONE_TRIM}, {B_DECO_TERRACOTTA, B_GRANITE_DARK}, {B_PRECAST_WARM, B_METAL_PANEL_DARK}, {B_BRICK_TAN, B_DECO_TERRACOTTA}};
                short[] s = o[(int) (p * o.length)]; b.wall = s[0]; b.trim = s[1]; b.glass = GLASS_GR; b.floor = B_TERRAZZO; b.roof = B_ROOF_MEMBRANE; }
            case MODERN -> { short[][] o = {{B_CURTAIN_BLUE, B_METAL_PANEL_DARK}, {B_CURTAIN_DARK, B_METAL_PANEL_SILVER}, {B_CURTAIN_GREEN, B_PRECAST_LIGHT}, {B_CURTAIN_SILVER, B_METAL_PANEL_DARK}, {B_CURTAIN_BLUE, B_PRECAST_LIGHT}};
                short[] s = o[(int) (p * o.length)]; b.glass = s[0]; b.trim = s[1]; b.wall = s[1]; b.floor = B_POLISHED_CONCRETE; b.roof = B_ROOF_MEMBRANE; }
            case BROWNSTONE -> { short[][] o = {{B_BROWNSTONE, B_LIMESTONE_TRIM}, {B_BRICK_BROWN, B_BROWNSTONE}, {B_BRICK_RED, B_LIMESTONE}, {B_BROWNSTONE, B_GRANITE_DARK}};
                short[] s = o[(int) (p * o.length)]; b.wall = s[0]; b.trim = s[1]; b.glass = GLASS; b.floor = B_HARDWOOD_WALNUT; b.roof = B_ROOF_GRAVEL; }
            case CLASSIC -> { short[][] o = {{B_MARBLE_WHITE, B_LIMESTONE_TRIM}, {B_LIMESTONE, B_MARBLE_WHITE}, {B_LIMESTONE, B_GRANITE_ROSE}, {B_MARBLE_WHITE, B_GRANITE_DARK}};
                short[] s = o[(int) (p * o.length)]; b.wall = s[0]; b.trim = s[1]; b.glass = GLASS_GR; b.floor = B_TERRAZZO; b.roof = B_ROOF_MEMBRANE; }
            case INDUSTRIAL -> { short[][] o = {{B_CMU_BLOCK, B_CORRUGATED_STEEL}, {B_CORRUGATED_STEEL, B_CONCRETE_BOARD}, {B_BRICK_RED, B_CMU_BLOCK}, {B_CORRUGATED_RED, B_CONCRETE_BOARD}};
                short[] s = o[(int) (p * o.length)]; b.wall = s[0]; b.trim = s[1]; b.glass = GLASS_GR; b.floor = B_POLISHED_CONCRETE; b.roof = B_ROOF_MEMBRANE; }
            case HOUSE -> { short[][] o = {{B_SIDING_WHITE, DARK_PLANKS}, {B_SIDING_BLUE, B_SIDING_WHITE}, {B_SIDING_SAGE, B_SIDING_WHITE}, {B_BRICK_RED, B_SIDING_WHITE}, {B_STUCCO_CREAM, B_BRICK_TAN}, {B_SIDING_YELLOW, B_SIDING_WHITE}};
                short[] s = o[(int) (p * o.length)]; b.wall = s[0]; b.trim = s[1]; b.glass = GLASS; b.floor = B_HARDWOOD_OAK; }
            default -> { b.wall = B_PRECAST_LIGHT; b.trim = B_CONCRETE_BOARD; b.glass = GLASS; b.floor = B_POLISHED_CONCRETE; b.roof = B_ROOF_MEMBRANE; }
        }
        short[] ac = accentsFor(b.wall);
        b.acc = ac[(int) (ra * ac.length)];
    }

    /** 외벽 재질에 어울리는 띠·장식 재질만 (빨간 벽돌에 흰 칠 벽돌 띠 같은 조합 없게) */
    static short[] accentsFor(short wall) {
        if (wall == B_BRICK_RED || wall == B_BRICK_BROWN || wall == B_BROWNSTONE) return new short[]{B_LIMESTONE_TRIM, B_GRANITE_DARK, B_BROWNSTONE, B_PRECAST_WARM};
        if (wall == B_BRICK_TAN || wall == B_DECO_TERRACOTTA || wall == B_PRECAST_WARM) return new short[]{B_LIMESTONE_TRIM, B_GRANITE_DARK, B_BRICK_BROWN};
        if (wall == B_BRICK_PAINTED) return new short[]{B_GRANITE_DARK, B_METAL_PANEL_DARK};
        if (wall == B_LIMESTONE || wall == B_MARBLE_WHITE) return new short[]{B_GRANITE_DARK, B_GRANITE_ROSE, B_LIMESTONE_TRIM};
        return new short[]{B_GRANITE_DARK, B_METAL_PANEL_DARK, B_PRECAST_WARM};
    }
    /** 1층 받침돌: 벽돌·돌 건물은 짙은 화강암(밝은 벽돌은 석회석), 띠용 몰딩을 넓게 쓰지 않음 */
    static short baseOf(Bldg b) {
        if (b.wall == B_BRICK_TAN || b.wall == B_DECO_TERRACOTTA) return B_LIMESTONE;
        if (b.wall == B_LIMESTONE || b.wall == B_MARBLE_WHITE) return B_GRANITE_ROSE;
        return B_GRANITE_DARK;
    }

    // ================================================================== 건물 한 줄
    static void building(int x, int z, Bldg b, short[] col) {
        int ex = Math.min(x - b.x0, b.x1 - 1 - x), ez = Math.min(z - b.z0, b.z1 - 1 - z), edge = Math.min(ex, ez);
        int topCol = G;
        for (int i = 0; i < b.inset.length; i++) if (edge >= b.inset[i]) topCol = b.top[i];
        int ruinCut = 0;
        if (b.ruin > 0) {
            double n = 0.5 + 0.5 * Noise.simplex(x / 7.0 + b.key % 97, z / 7.0);
            ruinCut = (int) (b.ruin * (0.35 + 0.65 * n));
        }
        int maxY = topCol - ruinCut;
        int last = b.top.length - 1;
        boolean shaft = b.plan() && x >= b.c + 3 && x <= b.far && z >= b.zm - 1 && z <= b.zm + 2;
        short carpet = AIR;
        for (int y = G; y <= topCol + 1; y++) {
            int k = 0;
            while (k < last && y > b.top[k]) k++;
            int s = b.inset[k];
            int fy = (y - G) % b.fh, fl = (y - G) / b.fh;
            short blk = AIR;
            if (y == b.top[k] + 1) {                                               // 지붕 위 난간(파라펫)
                if (edge == s) blk = b.trim;
            } else if (edge < s) {
                if (k > 0 && y == b.top[k - 1] + 1 && edge == b.inset[k - 1]) blk = b.trim;   // 아래 층계의 지붕 난간
            } else if (edge == s) {
                blk = y == G ? b.trim : facade(b, x, y, z, ex, ez, s, fy, fl);
            } else if (y == b.top[k] && (k == last || edge < b.inset[k + 1])) {   // 지붕
                blk = b.roof != AIR ? b.roof : b.floor;
                if (shaft) blk = x == b.c + 3 && z > b.zm ? SB_STAIR_W : AIR;      // 계단실 위는 뚫림(계단탑)
                if (!b.plan() && x == b.x0 + 1 && z == b.z0 + 1) blk = LADDER_S;
            } else {
                blk = inside(b, x, y, z, fl, fy);
                // 카펫 바닥: 바닥판은 아래층 천장(흡음 타일)으로, 카펫은 그 위에 얇게 (천장에 카펫 무늬가 보이지 않게)
                if (fy == 0 && (blk == B_CARPET_TILE_GRAY || blk == B_CARPET_TILE_BLUE || blk == B_CARPET_BEIGE)) { carpet = blk; blk = B_CEILING_TILE; }
                else if (fy == 1 && carpet != AIR) { if (blk == AIR) blk = carpet == B_CARPET_TILE_BLUE ? CARPET_BLUE : carpet == B_CARPET_BEIGE ? CARPET_BROWN : CARPET_GRAY; carpet = AIR; }
                else if (fy != 0) carpet = AIR;
            }
            if (y > maxY && blk != AIR) {                                          // 무너진 윗부분
                blk = (y == maxY + 1 && edge == s && Noise.rnd(x, y, z, 52) < 0.5) ? CRACKED_BRICK : AIR;
            }
            if (blk != AIR && fl >= 1 && edge == s && y != b.top[k] + 1
                    && Noise.value3(x / 5.0 + 11, y / 4.0, z / 5.0) > 1.0 - b.dmg * 0.85) blk = AIR;  // 벽에 뚫린 구멍
            set(col, y, blk);
        }
        crown(x, z, b, maxY == topCol ? topCol : -1, edge, col);
        if (b.plan() && maxY == topCol && topCol == b.roofTop()) bulkhead(x, z, b, topCol, col);
    }

    /** 1층 출입구: 복도 양 끝(남·북 벽) 2칸, 설계 없는 작은 건물은 각 면 가운데 */
    static boolean entrance(Bldg b, int x, int z, int ex, int ez, int s, int fy, int fl) {
        if (fl != 0 || fy < 1) return false;
        if (b.plan()) return fy <= Math.min(3, b.fh - 1) && ez == s && ex > s && (x == b.c || x == b.c + 1);
        int p = ex == s ? z - b.z0 : x - b.x0, along = ex == s ? b.z1 - b.z0 : b.x1 - b.x0;
        return fy <= 2 && Math.abs(p - along / 2) <= 1;
    }

    /** 외벽 한 칸: 양식별 창 배치 */
    static short facade(Bldg b, int x, int y, int z, int ex, int ez, int s, int fy, int fl) {
        short shop = Interior.streetFront(b, x, y, z, ex, ez, s, fy, fl);
        if (shop != -1) return shop;
        int p = ex == s ? z - b.z0 : x - b.x0;
        boolean corner = ex == s && ez == s;
        if (corner) return b.trim;
        boolean ground = fl == 0;
        boolean broken = Noise.rnd(x, y, z, 53) < b.dmg * 0.6;
        boolean punched = b.style == PREWAR || b.style == BROWNSTONE || b.style == CLASSIC || b.style == POLICE || b.style == FIRE || b.style == SCHOOL;
        short glass = broken ? AIR : punched ? paneOf(b.glass, ez == s) : b.glass;     // 벽에 뚫린 창은 판유리(창틀 안쪽으로 들어간 느낌)
        int along = ex == s ? b.z1 - b.z0 : b.x1 - b.x0;
        if (entrance(b, x, z, ex, ez, s, fy, fl)) {                              // 현관: 문 (위 칸은 유리 채광창)
            if (!b.intact && Noise.rnd(x, b.key, z, 87) < 0.25) return AIR;
            if (fy >= 3) return GLASS;
            boolean zFace = ez == s;
            int pp = zFace ? x - b.x0 : z - b.z0, alongF = zFace ? b.x1 - b.x0 : b.z1 - b.z0;
            if (!b.plan() && Math.abs(pp - alongF / 2) == 1) return paneOf(GLASS, zFace);  // 작은 건물: 문 양옆 유리
            if (zFace) {                                                           // 쌍문: 양짝이 서로 반대쪽 경첩 (가운데서 맞닿고 바깥쪽으로 열림)
                boolean west = b.plan() ? x == b.c : Math.floorMod(pp - alongF / 2, 2) == 0;
                if (z == b.z0) return west ? (fy == 1 ? HDOOR_N_L : HDOOR_N_U) : (fy == 1 ? HDOOR_N_RL : HDOOR_N_RU);
                return west ? (fy == 1 ? HDOOR_S_RL : HDOOR_S_RU) : (fy == 1 ? HDOOR_S_L : HDOOR_S_U);
            }
            return x == b.x0 + s ? (fy == 1 ? DOOR_W_L : DOOR_W_U) : (fy == 1 ? DOOR_E_L : DOOR_E_U);
        }
        short acc = b.acc != AIR && b.acc != b.wall ? b.acc : b.trim;
        int fv = b.fv;
        switch (b.style) {
            case PREWAR -> {
                if (ground && !b.retail) {                                        // 주거 1층: 받침돌 위 창 (반지하처럼 보이지 않게)
                    if (fy <= 1) return baseOf(b);
                    if (fy == b.fh - 1) return b.trim;
                    return (p % 4 == 1 || p % 4 == 2) ? glass : b.wall;
                }
                if (ground) {                                                     // 1층 가게 앞: 큰 유리 + 기둥
                    if (fv == 3) return p % 6 == 0 ? acc : fy == b.fh - 1 ? acc : (fy == 0 ? b.trim : glass);
                    return (p % 4 == 0) ? b.trim : (fy == b.fh - 1 ? b.trim : glass);
                }
                switch (fv) {
                    case 1 -> { if (fy == 0) return fl % 3 == 0 ? acc : b.wall;                                   // 홑창 3칸 간격 + 3층마다 띠
                                return p % 3 == 1 && fy >= 1 && fy <= b.fh - 2 ? glass : b.wall; }
                    case 2 -> { if (p % 5 == 0) return b.trim;                                                      // 기둥 사이 세 칸 창
                                if (fy == 0) return b.wall;
                                return p % 5 >= 1 && p % 5 <= 3 && fy >= 1 && fy <= b.fh - 2 ? glass : b.wall; }
                    case 3 -> { if (fy == 0) return acc;                                                            // 층마다 색 띠 + 촘촘한 창
                                return p % 2 == 1 && fy >= 1 && fy <= b.fh - 2 ? glass : b.wall; }
                    default -> { if (fy == 0) return b.trim;
                                 return (p % 4 == 1 || p % 4 == 2) && fy >= 1 && fy <= b.fh - 2 ? glass : b.wall; }
                }
            }
            case DECO -> {
                if (ground && fy == 1 && !b.retail && !b.office) return baseOf(b);
                switch (fv) {
                    case 1 -> { if (p % 4 == 0) return b.trim;                                                      // 넓은 기둥 간격, 같은 재질 스팬드럴
                                if (fy == 0) return ground ? b.trim : b.wall;
                                return p % 4 == 2 && !ground ? b.wall : glass; }
                    case 2 -> { if (fy == 0) return fl % 3 == 0 ? acc : b.trim;                                     // 짝창 + 3층마다 장식 띠
                                return (p % 4 == 1 || p % 4 == 2) && fy <= b.fh - 2 || ground ? glass : b.wall; }
                    case 3 -> { if (p % 8 == 0) return b.trim;                                                      // 띠창
                                return fy >= 1 && fy <= 2 ? glass : (fy == 0 ? acc : b.wall); }
                    default -> { if (p % 3 == 0) return b.trim;
                                 if (fy == 0) return ground ? b.trim : B_METAL_PANEL_DARK;
                                 return glass; }
                }
            }
            case MODERN -> {
                if (ground && fy == 1 && !b.retail && !b.office) return baseOf(b);         // 주거 1층 받침
                switch (fv) {
                    case 1 -> { if (fy == 0) return b.trim; return ground && !broken ? GLASS : glass; }                // 가로 줄만 (매끈한 유리 상자)
                    case 2 -> { if (p % 2 == 0 && !ground) return b.trim; return ground && !broken ? GLASS : glass; }  // 세로 핀
                    case 3 -> { if (p % 6 == 0 || fy == 0) return b.trim;                                            // 층마다 번갈아 다른 유리
                                if (ground) return broken ? AIR : GLASS;
                                return broken ? AIR : (fl % 2 == 0 ? glass : (acc == b.trim ? glass : B_CURTAIN_DARK)); }
                    default -> { if (p % 5 == 0 || fy == 0) return b.trim; return ground && !broken ? GLASS : glass; }
                }
            }
            case BROWNSTONE -> {
                switch (fv) {
                    case 1 -> { if (fy == 0) return fl == 0 ? b.trim : b.wall;
                                return (p % 4 == 1 || p % 4 == 2) && fy >= 1 && fy <= b.fh - 2 ? glass : b.wall; }
                    case 2 -> { if (fy == 0) return acc; return p % 3 == 1 && fy >= 1 && fy <= 2 ? glass : b.wall; }
                    case 3 -> { if (p % 7 == 0) return b.trim; if (fy == 0) return fl == 0 ? b.trim : b.wall;
                                return p % 7 != 0 && p % 7 != 3 && fy >= 1 && fy <= 2 ? glass : b.wall; }
                    default -> { if (fy == 0) return fl == 0 ? b.trim : b.wall;
                                 return (p % 3 == 1) && fy >= 1 && fy <= 2 ? glass : b.wall; }
                }
            }
            case CLASSIC -> {
                if (ground) return (p % 3 == 0) ? b.trim : (fy >= 1 && fy <= 3 ? glass : b.wall);
                switch (fv) {
                    case 1 -> { if (p % 4 == 0) return b.trim; if (fy == 0) return b.wall;                             // 기둥(필라스터) + 짝창
                                return p % 4 != 0 && p % 4 != 3 && fy >= 1 && fy <= b.fh - 2 ? glass : b.wall; }
                    case 2 -> { if (fy == 0) return fl % 2 == 0 ? acc : b.trim;                                       // 키 큰 창
                                return p % 3 == 1 && fy >= 1 && fy <= b.fh - 1 ? glass : b.wall; }
                    default -> { if (fy == 0) return b.trim;
                                 return (p % 3 == 1) && fy >= 1 && fy <= b.fh - 2 ? glass : b.wall; }
                }
            }
            case POLICE -> {                                                                  // 밝은 패널 + 짙은 화강암 기단 + 파란 띠 두 줄
                if (ground) {
                    if (fy == 0) return b.trim;
                    if (fy == b.fh - 1) return CONC_BLUE;
                    return p % 4 == 0 ? b.trim : glass;
                }
                if (fy == 0) return fl == 1 ? b.wall : (fl % 2 == 0 ? B_METAL_PANEL_DARK : b.wall);
                if (p % 5 == 0) return B_METAL_PANEL_SILVER;
                return fy >= 1 && fy <= 2 ? glass : (fy == b.fh - 1 && fl == (b.roofTop() - G) / b.fh - 1 ? CONC_BLUE : b.wall);
            }
            case FIRE -> {
                if (ground && ez == s && z == b.z0 && fy >= 1 && fy <= 4 && fireBay(b, x) >= 0) return AIR;          // 차고 문 (열린 채)
                if (fy == 0) return b.trim;
                return p % 3 == 1 && fy <= 2 ? glass : b.wall;
            }
            case SCHOOL -> {
                if (fy == 0) return b.trim;
                return p % 5 >= 1 && p % 5 <= 3 && fy <= 2 ? glass : b.wall;
            }
            case HOSPITAL -> {
                if (p % 6 == 0 || fy == 0) return b.trim;
                return fy <= 2 ? glass : b.wall;
            }
            case INDUSTRIAL -> {
                if (ground && fy >= 1 && fy <= 4 && Math.abs(p - along / 2) <= 3) return AIR;       // 큰 하역문
                if (fv % 2 == 1) {                                                               // 큰 격자 유리창 (옛 공장)
                    if (p % 5 == 0) return b.trim;
                    return fy >= 2 && fy <= b.fh - 2 ? glass : b.wall;
                }
                if (p % 6 == 0) return b.trim;
                return fy == b.fh - 2 ? glass : b.wall;
            }
            default -> { return b.wall; }
        }
    }

    /** 옥상 장식: 물탱크(뉴욕 느낌), 첨탑, 공조기, 헬기장 */
    static void crown(int x, int z, Bldg b, int top, int edge, short[] col) {
        if (top < 0 || b.crown == CR_NONE) return;
        int last = b.inset.length - 1;
        if (edge < b.inset[last] + 1) return;
        int cx = (b.x0 + b.x1) / 2, cz = (b.z0 + b.z1) / 2;
        if (b.plan()) {
            boolean near = x >= b.c - 1 && x <= b.far + 2 && z >= b.zm - 3 && z <= b.zm + 4;
            if (b.crown == CR_SPIRE) { cx = (b.c + b.far + 2) / 2; cz = b.zm; top += 4; if (!(Math.abs(x - cx) <= 1 && Math.abs(z - cz) <= 1)) return; }
            else if (near) return;                                                 // 계단탑 출입구를 막지 않게
        }
        switch (b.crown) {
            case CR_WATERTOWER -> {
                int tx = b.x0 + b.inset[last] + 4 + (b.key & 3), tz = b.z0 + b.inset[last] + 4 + ((b.key >>> 2) & 3);
                double dx = x - tx, dz = z - tz, r = Math.sqrt(dx * dx + dz * dz);
                if ((Math.abs(dx) == 2 && Math.abs(dz) == 2)) for (int y = top + 1; y <= top + 4; y++) set(col, y, SPRUCE_LOG);
                if (r <= 3.2) {
                    set(col, top + 5, SPRUCE_PLANKS);
                    if (r > 2.2) for (int y = top + 6; y <= top + 11; y++) set(col, y, (y == top + 7 || y == top + 10) ? DARK_PLANKS : SPRUCE_PLANKS);
                    if (r <= 2.6) set(col, top + 12, SPRUCE_SLAB);
                    if (r < 1.2) set(col, top + 12, SPRUCE_PLANKS);
                    if (r < 0.6) set(col, top + 13, SPRUCE_SLAB);
                }
            }
            case CR_SPIRE -> {
                if (Math.abs(x - cx) <= 1 && Math.abs(z - cz) <= 1) for (int y = top + 1; y <= top + 8; y++) set(col, y, IRON_BLOCK);
                if (x == cx && z == cz) for (int y = top + 9; y <= Math.min(318, top + 30); y++) set(col, y, IRON_BARS);
            }
            case CR_HVAC -> {
                int h = Noise.hash(Math.floorDiv(x, 5), Math.floorDiv(z, 5), b.key, 61);
                if ((h & 7) == 0 && Math.floorMod(x, 5) < 3 && Math.floorMod(z, 5) < 2) { set(col, top + 1, CONC_LG); set(col, top + 2, (h & 8) != 0 ? IRON_TRAPDOOR : CONC_LG); }
                if (x == cx + 2 && z == cz - 2 && (b.key & 16) != 0) for (int y = top + 1; y <= top + 7; y++) set(col, y, IRON_BARS);
            }
            case CR_HELIPAD -> {
                double r = Math.hypot(x - cx, z - cz);
                if (r < 7.5) set(col, top, (r > 6.2 || (Math.abs(x - cx) == 2 && Math.abs(z - cz) <= 2) || (z == cz && Math.abs(x - cx) <= 2)) ? LINE_Y : CONC_G);
            }
            default -> {}
        }
    }

    // ================================================================== 교외 주택
    static void house(int x, int z, Bldg b, short[] col) {
        int W = b.x1 - b.x0, D = b.z1 - b.z0;
        boolean ridgeX = W >= D;                                                   // 용마루 방향
        int ex = Math.min(x - b.x0, b.x1 - 1 - x), ez = Math.min(z - b.z0, b.z1 - 1 - z), edge = Math.min(ex, ez);
        int wallTop = G + 8;
        int half = ridgeX ? D / 2 : W / 2;
        int dist = ridgeX ? Math.min(z - b.z0, b.z1 - 1 - z) : Math.min(x - b.x0, b.x1 - 1 - x);    // 처마에서 거리
        int roofY = wallTop + 1 + dist;
        boolean gableEnd = ridgeX ? ex == 0 : ez == 0;
        int midX = (b.x0 + b.x1) / 2, midZ = (b.z0 + b.z1) / 2;
        for (int y = G; y <= wallTop; y++) {
            int fy = (y - G) % 4, fl = (y - G) / 4;                               // 1층 바닥 G, 2층 바닥 G+4, 다락 바닥 G+8
            short blk = AIR;
            if (edge == 0) {
                int p = ex == 0 ? z - b.z0 : x - b.x0;
                boolean corner = ex == 0 && ez == 0;
                if (corner || y == G || fy == 0) blk = b.trim;
                else if (p % 4 == 2 && (fy == 1 || fy == 2)) blk = Noise.rnd(x, y, z, 71) < (b.intact ? 0.02 : 0.3) ? AIR : b.glass;
                else blk = b.wall;
                if (fl == 0 && ez == 0 && ex > 0 && x == midX && (fy == 1 || fy == 2)) {                 // 앞·뒷문
                    boolean north = z == b.z0;
                    blk = !b.intact && Noise.rnd(b.key, north ? 1 : 2, 0, 72) < 0.15 ? AIR
                            : north ? (fy == 1 ? HDOOR_N_L : HDOOR_N_U) : (fy == 1 ? HDOOR_S_L : HDOOR_S_U);
                }
            } else {
                if (fy == 0) blk = b.floor;
                if (x == b.x0 + 1) {                                               // 안쪽 계단: 서쪽 벽을 따라 남쪽으로 오름
                    int k = z - (b.z0 + 1);
                    if (k >= 1 && k <= 4 && y == G + k) blk = OAK_STAIR_S;
                    if (y == G + 4 && k >= 1 && k <= 3) blk = AIR;
                }
                if (fl == 1 && fy > 0 && x == midX && midX > b.x0 + 2 && !(z == midZ && fy <= 2)) blk = B_DRYWALL_WHITE;   // 2층 방 칸막이
                if (blk == AIR) blk = houseFurniture(b, x, z, fl, fy, midX, midZ);
                if (blk == AIR && fy == 3 && Noise.rnd(x, y, z, 51) < 0.01) blk = COBWEB;
            }
            set(col, y, blk);
        }
        // 지붕
        if (dist <= half) {
            int ry = roofY;
            boolean ridge = (ridgeX ? (D % 2 == 1 && dist == half) : (W % 2 == 1 && dist == half));
            short stair = ridgeX ? (z - b.z0 < b.z1 - 1 - z ? ROOF_S : ROOF_N) : (x - b.x0 < b.x1 - 1 - x ? ROOF_E : ROOF_W);
            set(col, ry, ridge ? DARK_PLANKS : stair);
            if (gableEnd) for (int y = wallTop + 1; y < ry; y++) set(col, y, b.wall);
            if (!b.intact && Noise.value3(x / 4.0, ry / 4.0, z / 4.0) > 0.62) set(col, ry, AIR);                   // 지붕 구멍
        }
    }

    /** 교외 주택 가구: 1층 부엌·식탁·소파·책장, 2층 침실(침대·협탁·옷장)·서재(책상) */
    static short houseFurniture(Bldg b, int x, int z, int fl, int fy, int midX, int midZ) {
        int x0 = b.x0, x1 = b.x1, z0 = b.z0, z1 = b.z1;
        if (fy == 3) return (x == midX + 2 && z == midZ || x == x0 + 3 && z == z1 - 4) && fl <= 1 ? (pick(b, x, z, 137, 3) == 0 ? CEIL_LIT : CEIL)[0] : AIR;
        if (fl == 0) {
            if (x == x1 - 2 && fy <= 2 && z == z0 + 1) return fy == 1 ? FRIDGE_L[3] : FRIDGE_U[3];   // 냉장고
            if (x == x1 - 2 && fy == 2 && z == z0 + 3) return MED[3];             // 개수대 위 약장
            if (x == x0 + 3 && z == z1 - 5 && fy == 1) return TV[2];             // 소파 앞 TV
            if (x == x1 - 2 && z == z0 + 6 && fy == 1) return TRASH[3];
            if (x == x1 - 2 && fy == 1) {
                if (z == z0 + 2) return STOVE[3];
                if (z == z0 + 3) return SINK;
                if (z == z0 + 4) return CRAFTING;
                if (z == z0 + 5) return SPRUCE_TOP;
            }
            if (fy == 1 && (z == midZ || z == midZ + 1)) {
                if (x == midX + 2) return SPRUCE_TOP;
                if (x == midX + 1) return CHAIR[3];
                if (x == midX + 3 && x < x1 - 2) return CHAIR[1];
            }
            if (fy == 1 && z == z1 - 2 && x >= x0 + 2 && x <= x0 + 4) return SOFA[2];
            if (fy == 1 && x >= x0 + 2 && x <= x0 + 4 && (z == z1 - 4 || z == z1 - 3)) return CARPET_RED;
            if (fy <= 2 && x == x0 + 1 && z == z1 - 2) return BOOKSHELF;
            if (fy == 1 && z == z0 + 1 && (x == midX - 1 || x == midX + 1)) return POTS[pick(b, x, 0, 128, 4)];
            return AIR;
        }
        if (fl == 1 && fy == 1) {
            if (z == z1 - 3 && (x == x1 - 2 || x == x1 - 3)) return bed(pick(b, 1, 0, 121, 6), 1, x == x1 - 2);
            if (x == x1 - 2 && z == z1 - 4) return BARREL;
            if (x == x1 - 2 && z == z1 - 2) return CHEST[3];
            if (z == z1 - 2 && (x == x0 + 3 || x == x0 + 4)) return SPRUCE_TOP;
            if (z == z1 - 3 && x == x0 + 3) return CHAIR[0];
        }
        if (fl == 1 && fy == 2 && z == z1 - 2 && x == x0 + 3) return COMPUTER[0];
        if (fl == 1 && fy <= 2 && x == x0 + 2 && z == z1 - 2) return BOOKSHELF;
        return AIR;
    }

    // ================================================================== 마당·광장
    static void yard(int x, int z, District d, Bldg b, Lot L, short[] col) {
        short top;
        switch (d) {
            case SUBURB, CAPITOL -> top = GRASS;
            case HARBOR -> top = (Noise.simplex(x / 12.0, z / 12.0) > 0.5) ? GRAVEL : ASPHALT;
            default -> top = SIDEWALK;
        }
        set(col, G, top);
        if (d == District.SUBURB) {
            boolean border = x == L.x0 || x == L.x1 - 1 || z == L.z0 || z == L.z1 - 1;
            int midX = (b.x0 + b.x1) / 2;
            boolean path = Math.abs(x - midX) <= 0 && (z < b.z0 || z >= b.z1);
            if (path) set(col, G, GRAVEL);
            if (border && !path && Noise.rnd(x, 0, z, 73) < 0.9) set(col, G + 1, LEAVES);
        }
    }

    static void plaza(int x, int z, District d, Lot L, short[] col) {
        short top = (d == District.SUBURB || d == District.CAPITOL || d == District.UPTOWN) ? GRASS : ((x + z) % 7 == 0 ? STONEBRICK : SIDEWALK);
        set(col, G, top);
        double rub = Noise.fbm(x / 14.0, z / 14.0, 2);
        if (rub > 0.62 && top != GRASS) {                                          // 잔해 더미: 포장 빈터에만, 드물게
            int h = Math.min(2, (int) ((rub - 0.62) * 10));
            for (int y = G + 1; y <= G + h; y++) set(col, y, Noise.rnd(x, y, z, 74) < 0.5 ? COBBLE : GRAVEL);
        }
    }

    // ================================================================== 항만 컨테이너
    static void containers(int x, int z, Bldg b, short[] col) {
        if (x < b.x0 || x >= b.x1 || z < b.z0 || z >= b.z1) return;
        int lx = x - b.x0, lz = z - b.z0;
        int sx = lx / 4, sz = lz / 10;
        if (lx % 4 == 3 || lz % 10 >= 6) return;
        int cx0 = b.x0 + sx * 4, cz0 = b.z0 + sz * 10;
        if (cx0 + 2 >= b.x1 || cz0 + 5 >= b.z1) return;                                  // 컨테이너가 다 들어갈 때만
        int stack = Noise.hash(sx, sz, b.key, 81) & 3;
        for (int k = 0; k < stack; k++) com.example.encroach.world.geo.Obj.container(col, CityPlan.MIN_Y, cx0, cz0, cx0 + 2, cz0 + 5, G + 1 + k * 3, Noise.hash(sx, sz * 4 + k, b.key, 82), x, z);
    }

    // ================================================================== 공원 (자연 지표 위)
    static void park(int x, int z, int g, short[] col) {
        int pi = in(x, z, PARKS[0]) ? 0 : 1;
        int[] r = PARKS[pi];
        double W = r[2] - r[0], D = r[3] - r[1];
        double cx = (r[0] + r[2]) / 2.0 + (pi == 1 ? 40 : 0), cz = r[1] + D * (pi == 0 ? 0.30 : 0.62);
        double rx = pi == 0 ? W * 0.36 : 110, rz = pi == 0 ? D * 0.11 : 85;
        double ex = (x - cx) / rx, ez = (z - cz) / rz, e = ex * ex + ez * ez + (pi == 0 ? 0.08 : 0.3) * Noise.simplex(x / 50.0, z / 50.0);
        if (e < 1) {                                                               // 저수지(섬 공원) / 호수(브룩헤이븐)
            int bed = 63 - (int) (2 + 5 * (1 - e));
            for (int y = bed + 1; y <= g + 6; y++) set(col, y, y <= 63 ? WATER : AIR);
            set(col, bed, pi == 0 ? GRAVEL : SAND);
            return;
        }
        if (e < 1.1) {                                                             // 물가 산책로 + 철책
            for (int y = 64; y <= g + 6; y++) set(col, y, AIR);
            set(col, 63, STONE); set(col, 64, GRAVEL);
            if (pi == 0 && e < 1.03) set(col, 65, RAILING);
            return;
        }
        double edge = Math.min(Math.min(x - r[0], r[2] - 1 - x), Math.min(z - r[1], r[3] - 1 - z));
        double p = Math.abs(Noise.simplex(x / 75.0, z / 75.0));
        if (p < 0.035) set(col, g, PATH);                                          // 구불구불한 오솔길
        if (edge >= 28 && edge < 34) set(col, g, edge < 29 || edge >= 33 ? PATH : ASPHALT);   // 공원 안 순환 도로
        if (pi == 0 && edge >= 34 && Math.floorMod(z - r[1] - 150, 330) < 8 && Math.abs(z - cz) > rz + 20) set(col, g, Math.floorMod(z - r[1] - 150, 330) % 7 == 0 ? PATH : ASPHALT);   // 동서 횡단로
        if (g > G + 3 && rocksAt(x, z)) set(col, g, STONE);                        // 바위 노두
        if (edge < 2 && Math.floorMod(edge < 1 && (x == r[0] || x == r[2] - 1) ? z : x, 60) >= 7) set(col, g + 1, STONEBRICK);   // 낮은 돌담 (입구 틈)
    }
    static boolean rocksAt(int x, int z) { return Noise.fbm(x / 35.0, z / 35.0, 3) > 0.5; }

    // ================================================================== 다리 (동서 방향: 강을 건너는 동서 길 위)
    /** zc = 길 가운데, w = 길 폭, [x0, x1) = 물 위 구간, style = 0 돌 아치 탑 · 1 회색 강철 · 2 짙은 강철 · 3 대형 강철 현수교
     *  ns = true 면 남북 방향 다리 (zc 가 x, [x0,x1) 이 z 구간) */
    public record Br(int zc, int w, int x0, int x1, int style, boolean ns) {}
    static volatile Br[] bridgesCache;
    public static Br[] bridges() {
        Br[] b = bridgesCache;
        if (b != null) return b;
        Net.Frame f = Q.frame();
        java.util.List<Br> l = new java.util.ArrayList<>();
        int[][] want = {{2050, 900, 0, 0}, {1480, 1100, 1, 0}, {-1150, 1050, 2, 0}, {-2950, -1100, 3, 0}, {-280, -3440, 2, 1}, {420, -3440, 1, 1}};
        for (int[] q : want) {
            boolean ns = q[3] == 1;
            Net.Axis ax = ns ? f.X : f.Z;
            int best = -1, bd = Integer.MAX_VALUE;
            for (int j = 0; j < ax.c.length; j++) if (ax.k[j] == Net.AVENUE && Math.abs(ax.c[j] - q[0]) < bd) { bd = Math.abs(ax.c[j] - q[0]); best = j; }
            if (bd > 140) { bd = Integer.MAX_VALUE; for (int j = 0; j < ax.c.length; j++) if (Math.abs(ax.c[j] - q[0]) < bd) { bd = Math.abs(ax.c[j] - q[0]); best = j; } }
            if (best < 0) continue;
            int zc = ax.c[best], w = ax.w[best];
            int a = q[1];
            if (wat(ns, zc, a) <= 0) continue;
            int a0 = a, a1 = a;
            while (a - a0 < 3000 && wat(ns, zc, a0 - 1) > 0) a0--;
            while (a1 - a < 3000 && wat(ns, zc, a1 + 1) > 0) a1++;
            l.add(new Br(zc, w, a0, a1 + 1, q[2], ns));
        }
        b = l.toArray(new Br[0]);
        bridgesCache = b;
        return b;
    }
    private static double wat(boolean ns, int c, int a) { return ns ? CityPlan.water(c, a) : CityPlan.water(a, c); }
    /** (x, z) 가 다리 띠(길 + 탑) 안이면 그 다리 */
    static Br bridgeAt(int x, int z) {
        for (Br B : bridges()) {
            int lo = B.zc() - B.w() / 2, across = B.ns() ? x : z, along = B.ns() ? z : x;
            if (across >= lo - 6 && across < lo + B.w() + 6 && along >= B.x0() - 2 && along < B.x1() + 2) return B;
        }
        return null;
    }
    /**
     * 현수교: 길 가운데에서 바깥으로 m = 0..hw-1 (hw = 길 폭/2)
     *  차도 m 0..hw-4 / 인도 hw-3..hw-2 / 난간 hw-1 / 주탑 hw..hw+4 / 케이블 hw-1..hw
     */
    static void bridge(int x, int z, int bed, short[] col) {
        Br B = bridgeAt(x, z);
        if (B == null) return;
        if (B.ns()) { int tmp = x; x = z; z = tmp; }                               // 남북 다리: 좌표를 바꿔서 같은 식으로
        int hw = B.w() / 2, lo = B.zc() - hw, local = z - lo;
        int m = local >= hw ? local - hw : hw - 1 - local;
        double half = (B.x1() - B.x0()) / 2.0, mid = (B.x0() + B.x1()) / 2.0;
        double t = Math.max(-1, Math.min(1, (x - mid) / half));
        double rise = 7 + half / 120.0;
        double deckF = G + rise * (1 - t * t);
        int deck = (int) Math.floor(deckF);
        short main = switch (B.style()) { case 0 -> STONEBRICK; case 1 -> CONC_LG; case 2 -> POL_DEEPSLATE; default -> CONC_LG; };
        short acc = switch (B.style()) { case 0 -> CHISELED_BRICK; case 1 -> IRON_BLOCK; case 2 -> IRON_BLOCK; default -> POL_ANDESITE; };
        if (m <= hw - 1) {
            for (int y = deck + 1; y <= deck + 3; y++) set(col, y, AIR);
            for (int y = deck - 2; y <= deck; y++) set(col, y, B.style() == 0 ? STONEBRICK : POL_ANDESITE);
            short surf = m <= hw - 4 ? (m == 0 ? LINE_Y : (m == Math.max(2, (hw - 4) / 2 + 1) && Math.floorMod(x, 10) < 3 ? LINE_W : ASPHALT)) : SIDEWALK;
            set(col, deck, surf);
            if (deckF - deck >= 0.5 && m <= hw - 2) set(col, deck + 1, STONE_SLAB);
            if (m == hw - 1) { set(col, deck + 1, main); set(col, deck + 2, RAILING); }
            if (m <= hw - 3 && Math.floorMod(x, 40) < 4 && Math.abs(t) > 0.25) for (int y = bed; y < deck - 2; y++) set(col, y, main);   // 교각 (가운데 뱃길은 비움)
        }
        double dx = Math.abs(x - mid);
        int top = G + 46 + (int) (half * 0.07);
        boolean towerX = dx > half - 16 && dx <= half - 9;
        if (towerX && m >= hw && m <= hw + 4) {                                        // 주탑 (양쪽)
            for (int y = bed; y <= top; y++) {
                boolean frame = B.style() == 3 ? (m == hw || m == hw + 4 || dx == (int) (half - 15) || dx == (int) (half - 9) || y % 7 == 0) : true;
                set(col, y, frame ? (y % 12 == 0 ? acc : main) : AIR);
            }
        }
        if (towerX && m <= hw + 4) for (int y = top - 3; y <= top; y++) set(col, y, main);     // 주탑 위 가로보 (문 모양)
        if (B.style() == 0 && towerX && m <= hw - 1) for (int y = top - 18; y <= top - 4; y++) {   // 돌 탑: 고딕 아치 위 벽
            int k = top - 4 - y;
            if (k > 9 || m > hw - 1 - (9 - k) / 2) set(col, y, main);
        }
        if (m == hw - 1 || m == hw) {                                                  // 주 케이블 + 행어
            double u = (x - mid) / (half - 12.5);
            if (Math.abs(u) <= 1) {
                int cy = (int) Math.round(deck + 5 + (top - 2 - deck - 5) * u * u);
                set(col, cy, IRON_BARS); set(col, cy + 1, IRON_BARS);
                if (m == hw - 1 && Math.floorMod(x, 4) == 0) for (int y = deck + 3; y < cy; y++) set(col, y, IRON_BARS);
            }
        }
    }

    // ================================================================== 부두 (물 열)
    static void piers(int x, int z, int bed, short[] col) {
        if (bridgeAt(x, z) != null) return;
        // 서쪽 항만 (포트 핼시): 컨테이너 부두 + 갠트리 크레인
        if (z >= PORT_Z0 && z < PORT_Z1 && x > JQ && x - JQ < 200) { harborWater(x, z, bed, col); return; }
        // 섬 서쪽: 긴 여객·화물 잔교 (나무 상판)
        if (z > -2300 && z < 1400) {
            double sh = mw(z);
            int dx = (int) Math.floor(sh - x), pz = Math.floorMod(z + 40, 190);
            if (dx >= 0 && dx < 110 && pz < 24) {
                set(col, G - 1, STONEBRICK); set(col, G, (pz == 0 || pz == 23) ? STONEBRICK : SPRUCE_PLANKS);
                if ((pz == 0 || pz == 23 || dx == 109) && dx > 2) set(col, G + 1, RAILING);
                if ((pz == 1 || pz == 22) && dx % 10 == 5) set(col, G + 1, POL_ANDESITE);
                if ((pz == 2 || pz == 21 || pz == 12) && dx % 8 == 0) for (int y = bed; y < G - 1; y++) set(col, y, STONEBRICK);
                if (pz >= 4 && pz <= 19 && dx >= 20 && dx < 90 && Math.floorMod(z + 40, 570) < 190) {     // 세 번째 잔교마다 창고 지붕
                    boolean wall = pz == 4 || pz == 19 || dx == 20 || dx == 89;
                    for (int y = G + 1; y <= G + 7; y++) set(col, y, wall ? (y >= G + 5 && dx % 4 != 0 ? GLASS_GR : CONC_G) : AIR);
                    if (wall && y0door(pz, dx)) { set(col, G + 1, AIR); set(col, G + 2, AIR); set(col, G + 3, AIR); }
                    set(col, G + 8, CONC_LG);
                }
            }
        }
        // 동쪽 강변 공장지대: 짧은 화물 잔교
        if (z > -1900 && z < 900) {
            double sh = bw(z);
            int dx = (int) Math.floor(sh - x), pz = Math.floorMod(z, 210);
            if (dx >= 0 && dx < 70 && pz < 20) {
                set(col, G - 1, STONEBRICK); set(col, G, SIDEWALK);
                if ((pz == 0 || pz == 19) && dx % 8 == 4) set(col, G + 1, POL_ANDESITE);
                if ((pz == 1 || pz == 18 || pz == 10) && dx % 7 == 0) for (int y = bed; y < G - 1; y++) set(col, y, STONEBRICK);
            }
        }
    }
    private static boolean y0door(int pz, int dx) { return (dx == 20 || dx == 89) && pz >= 10 && pz <= 13; }

    static void harborWater(int x, int z, int bed, short[] col) {
        int dx = x - JQ;
        int pz = Math.floorMod(z - PORT_Z0, 150);
        boolean pier = dx < 170 && pz < 24;
        if (pier) {
            set(col, G - 1, STONEBRICK); set(col, G, SIDEWALK);
            if ((pz == 0 || pz == 23) && dx % 8 == 0) set(col, G + 1, POL_ANDESITE);          // 계선주
            if ((pz == 0 || pz == 23 || pz == 12) && dx % 6 == 0) for (int y = bed; y < G - 1; y++) set(col, y, STONEBRICK);
        }
        // 갠트리 크레인 (부두 끝)
        if (pz < 24 || (pz >= 140)) {
            int lz = pz < 24 ? pz : pz - 150;
            boolean legX = (dx >= 118 && dx <= 120) || (dx >= 132 && dx <= 134);
            boolean legZ = (lz >= 1 && lz <= 3) || (lz >= 20 && lz <= 22);
            if (legX && legZ && dx < 170) for (int y = G + 1; y <= 92; y++) set(col, y, (y % 8 == 0) ? CONC_G : CONC_ORANGE);
            if (dx >= 116 && dx <= 136 && (legZ) && pier) for (int y = 92; y <= 94; y++) set(col, y, LINE_Y);
            if (dx >= 96 && dx <= 190 && lz >= 10 && lz <= 13) for (int y = 95; y <= 96; y++) set(col, y, (dx % 6 == 0) ? CONC_G : LINE_Y);
            if (dx >= 121 && dx <= 125 && lz >= 9 && lz <= 14) for (int y = 86; y <= 90; y++) set(col, y, (y == 88 && lz == 9) ? GLASS_GR : CONC_W);
        }
    }
}
