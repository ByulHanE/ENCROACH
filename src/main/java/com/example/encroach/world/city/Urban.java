package com.example.encroach.world.city;

import com.example.encroach.world.city.CityBuild.Bldg;
import com.example.encroach.world.city.CityBuild.Lot;
import com.example.encroach.world.city.CityPlan.District;
import com.example.encroach.world.geo.Obj;

import static com.example.encroach.world.city.Pal.*;

/**
 * 도시 생성기 v2 — 격리 도시와 북미 모든 도시·마을이 같이 씀.
 *  도로: Net (간격이 제각각인 격자, 대로·도로·골목 등급) + 차선·횡단보도·가로등 오브젝트·소화전·가로수 구덩이·버스 정류장(대로만)·드문 맨홀·주차된 차(칸이 모두 같은 도로 토막 안일 때만)
 *  필지: 블록을 줄(앞/뒤)로 나누고 구역마다 다른 폭 범위로 자름. 일부는 소공원·광장·주차장 (빈 잔디밭 없음)
 *  건물: 구역별 양식 섞기 + 부드러운 높이 장(場) + 필지별 무작위 → 같은 건물이 주기적으로 반복되지 않음. 건물 둘레 전체가 그려지는 필지에서만 세움(잘린 건물 없음)
 */
public final class Urban {
    private Urban() {}
    static final int G = CityPlan.GROUND;
    static void set(short[] col, int y, short b) { CityBuild.set(col, y, b); }

    /** 구역 */
    public enum Z { CORE, INNER, RES, SUBURB, INDUSTRIAL, PORT, TOWN, CAPITOL }

    /** 도시 한 곳의 문맥 */
    public interface Ctx {
        Net.Frame frame();
        Z zone(int x, int z);
        /** 이 칸에 건물을 세워도 되는지 (도시 끝·구역 경계·대각선·랜드마크 밖) */
        boolean buildable(int x, int z);
        /** 높이 배율 0..1 (도심일수록 큼) */
        double tall(int x, int z);
        int key();
        /** 이 칸이 이 도로망의 도로로 그려지는지 (격리 도시: 대각선 대로·랜드마크가 덮는 곳 제외) — 여러 칸 오브젝트 확인용 */
        default boolean roadFree(int x, int z) { return true; }
        /** 중층 구역(INNER) 높이 비율 0..1 — 음수면 기본 식 (북미 도시) */
        default double innerTall(int x, int z) { return -1; }
        /** 지구 위험도 (손상 정도) */
        default int danger() { return 1; }
        /** v4: 도로 칸의 반 칸 높이(×2) — 지형 맞춤 도시. 여러 칸 오브젝트가 높이가 다른 칸에 걸치지 않게 */
        default int h2(int x, int z) { return 0; }
    }

    public static District dist(Z z) {
        return switch (z) { case CORE -> District.MIDTOWN; case INNER -> District.DOWNTOWN; case RES, TOWN -> District.UPTOWN;
            case SUBURB -> District.SUBURB; case INDUSTRIAL, PORT -> District.HARBOR; case CAPITOL -> District.CAPITOL; };
    }

    // ================================================================== 필지
    static int[] lotRange(Z z, int seed) {
        return switch (z) {
            case CORE -> new int[]{22, 48};
            case INNER -> new int[]{16, 36};
            case RES -> (seed & 3) == 0 ? new int[]{20, 30} : new int[]{8, 13};          // 줄마다: 아파트 줄 / 연립주택 줄
            case SUBURB -> new int[]{18, 26};
            case TOWN -> new int[]{14, 24};
            case CAPITOL -> new int[]{34, 60};
            default -> new int[]{36, 70};
        };
    }
    static int minDepth(Z z) { return switch (z) { case CORE -> 26; case INNER -> 22; case RES -> 16; case SUBURB, TOWN -> 24; case CAPITOL -> 30; default -> 34; }; }

    /** 블록 안 (x, z) 가 속한 필지 */
    public static Lot lot(Ctx c, Net.Pos p, Z zone, int x, int z) {
        int W = p.x1 - p.x0, D = p.z1 - p.z0;
        if (W < 8 || D < 8) return null;
        int seed = Noise.hash(p.bx, p.bz, c.key(), 1721);
        boolean whole = (zone == Z.CORE || zone == Z.CAPITOL) && Noise.rnd(p.bx, p.bz, c.key(), 1722) < 0.12 && W <= 130;
        int rows = !whole && D >= 2 * minDepth(zone) ? 2 : 1;
        int cutZ = D / 2 + (int) ((Noise.rnd(p.bx, p.bz, c.key(), 1723) - 0.5) * Math.max(0, D - 2 * minDepth(zone)) * 0.6);
        int row = rows == 1 ? 0 : (z - p.z0 < cutZ ? 0 : 1);
        int rz0 = rows == 1 ? 0 : (row == 0 ? 0 : cutZ), rz1 = rows == 1 ? D : (row == 0 ? cutZ : D);
        int[] rg = lotRange(zone, Noise.hash(p.bx, p.bz * 3 + row, c.key(), 1724));
        int lx = x - p.x0;
        int xx = 0, i = 0, k = 0, cnt = 0;
        int[] cuts = new int[64];
        boolean[] est = new boolean[64];
        // 요구 #199: 남쪽이 길인 교외·마을 필지 줄에서 드물게 넓은 저택 필지 (정읍 양·한옥 저택)
        boolean estRow = !whole && (zone == Z.SUBURB || zone == Z.TOWN) && row == rows - 1 && rz1 - rz0 >= Estate.MIN_D;
        while (xx < W && cnt < 63) {
            int w = whole ? W : rg[0] + (int) (Noise.rnd(p.bx * 13 + row, p.bz, i, 1725 + c.key()) * (rg[1] - rg[0] + 1));
            boolean e = estRow && W - xx >= Estate.MIN_W + 4 && Estate.roll(p.bx, p.bz, row, i, c.key());
            if (e) w = Estate.width(p.bx, p.bz, row, i, c.key());
            if (W - (xx + w) < rg[0]) w = W - xx;
            est[cnt] = e;
            cuts[cnt++] = xx; xx += w; i++;
        }
        cuts[cnt] = W;
        for (k = 0; k < cnt; k++) if (lx >= cuts[k] && lx < cuts[k + 1]) break;
        if (k >= cnt) return null;
        Lot L = new Lot();
        L.x0 = p.x0 + cuts[k]; L.x1 = p.x0 + cuts[k + 1]; L.z0 = p.z0 + rz0; L.z1 = p.z0 + rz1;
        L.key = Noise.hash(L.x0, L.z0, c.key(), 1726);
        L.idx = k; L.count = cnt; L.row = row; L.rows = rows; L.bx = p.bx; L.bz = p.bz;
        L.n = row == 0; L.s = row == rows - 1; L.w = k == 0; L.e = k == cnt - 1;
        L.estate = est[k];
        return L;
    }

    /** 필지 쓰임: 0 건물, 1 소공원, 2 광장, 3 주차장. 빈 필지는 드물게, 이웃 필지와 연달아 비지 않게 */
    static int use(Ctx c, Lot L, Z zone) {
        int u = use0(L, zone);
        if (u == 0) return 0;
        // 같은 줄 왼쪽 필지가 이미 비어 있으면 이 필지는 건물 (빈터가 이어져 휑해지지 않게)
        if (L.idx > 0) {
            Net.Pos p = Net.at(c.frame(), L.x0 - 1, L.z0, new Net.Pos());
            if (p.rx < 0 && p.rz < 0) { Lot P = lot(c, p, zone, L.x0 - 1, L.z0); if (P != null && use0(P, zone) != 0) return 0; }
        }
        return u;
    }
    static int use0(Lot L, Z zone) {
        double r = Noise.rnd(L.key, 61, 3, 1727);
        boolean small = L.x1 - L.x0 < 12;
        return switch (zone) {
            case CORE -> r < 0.02 ? 2 : r < 0.04 && !small ? 3 : 0;
            case INNER -> r < 0.02 ? 1 : r < 0.05 && !small ? 3 : 0;
            case RES -> r < 0.025 && !small ? 1 : 0;
            case SUBURB, TOWN -> r < 0.02 ? 1 : 0;
            case CAPITOL -> r < 0.03 ? 1 : r < 0.045 ? 2 : 0;
            case INDUSTRIAL, PORT -> r < 0.08 ? 3 : 0;
        };
    }

    // ================================================================== 건물 명세
    static final java.util.concurrent.ConcurrentHashMap<Long, java.util.Optional<Bldg>> CACHE = new java.util.concurrent.ConcurrentHashMap<>();

    public static Bldg building(Ctx c, Lot L, Z zone, double scale) {
        long k = ((long) L.x0 << 32) ^ (L.z0 & 0xffffffffL) ^ ((long) L.x1 * 0x9E3779B1L) ^ ((long) L.z1 << 21) ^ c.key();
        java.util.Optional<Bldg> o = CACHE.get(k);
        if (o != null) return o.orElse(null);
        if (CACHE.size() > 300_000) CACHE.clear();
        Bldg b = null;
        if (lotOk(c, L)) b = spec(c, L, zone, scale);
        else {                                                                     // 필지 일부가 못 쓰는 곳(도시 끝·대각선·랜드마크)이면 쓸 수 있는 쪽으로 줄여서 세움
            int W = L.x1 - L.x0, D = L.z1 - L.z0;
            search:
            for (int s2 = 2; s2 <= Math.max(W, D) - 10; s2 += 2) {
                for (int dir = 0; dir < 4; dir++) {
                    Lot S = copy(L);
                    switch (dir) { case 0 -> { S.z0 += s2; S.n = false; } case 1 -> { S.z1 -= s2; S.s = false; } case 2 -> { S.x0 += s2; S.w = false; } default -> { S.x1 -= s2; S.e = false; } }
                    if (S.x1 - S.x0 < 10 || S.z1 - S.z0 < 10 || !lotOk(c, S)) continue;
                    Bldg t = spec(c, S, zone, scale);
                    if (t != null) { b = t; break search; }
                }
            }
        }
        CACHE.put(k, java.util.Optional.ofNullable(b));
        return b;
    }

    /** 필지 둘레 전체가 세울 수 있는 곳인지 */
    static final java.util.concurrent.ConcurrentHashMap<Long, java.util.Optional<Lot>> OPEN = new java.util.concurrent.ConcurrentHashMap<>();
    /** 빈 필지(공원·광장·주차장)용: 전체가 쓸 수 있으면 그대로, 아니면 쓸 수 있는 쪽으로 줄인 필지, 안 되면 null */
    static Lot openLot(Ctx c, Lot L) {
        long k = ((long) L.x0 << 32) ^ (L.z0 & 0xffffffffL) ^ ((long) L.x1 * 0x9E3779B1L) ^ ((long) L.z1 << 21) ^ c.key();
        java.util.Optional<Lot> o = OPEN.get(k);
        if (o != null) return o.orElse(null);
        if (OPEN.size() > 200_000) OPEN.clear();
        Lot r = null;
        if (lotOk(c, L)) r = L;
        else {
            int W = L.x1 - L.x0, D = L.z1 - L.z0;
            search:
            for (int s2 = 2; s2 <= Math.max(W, D) - 10; s2 += 2) for (int dir = 0; dir < 4; dir++) {
                Lot S = copy(L);
                switch (dir) { case 0 -> S.z0 += s2; case 1 -> S.z1 -= s2; case 2 -> S.x0 += s2; default -> S.x1 -= s2; }
                if (S.x1 - S.x0 < 10 || S.z1 - S.z0 < 10) continue;
                if (lotOk(c, S)) { r = S; break search; }
            }
        }
        OPEN.put(k, java.util.Optional.ofNullable(r));
        return r;
    }

    static Lot copy(Lot L) {
        Lot S = new Lot();
        S.x0 = L.x0; S.z0 = L.z0; S.x1 = L.x1; S.z1 = L.z1; S.key = L.key; S.idx = L.idx; S.count = L.count; S.row = L.row; S.rows = L.rows; S.bx = L.bx; S.bz = L.bz;
        S.n = L.n; S.s = L.s; S.w = L.w; S.e = L.e;
        return S;
    }
    public static boolean lotOk(Ctx c, Lot L) {
        for (int x = L.x0; x < L.x1; x += 3) if (!c.buildable(x, L.z0) || !c.buildable(x, L.z1 - 1)) return false;
        for (int z = L.z0; z < L.z1; z += 3) if (!c.buildable(L.x0, z) || !c.buildable(L.x1 - 1, z)) return false;
        return c.buildable(L.x1 - 1, L.z1 - 1);
    }

    static double r(Lot L, int s) { return Noise.rnd(L.key, s, 0, 1730); }

    static Bldg spec(Ctx c, Lot L, Z zone, double scale) {
        Bldg b = new Bldg();
        b.key = L.key;
        int W = L.x1 - L.x0, D = L.z1 - L.z0;
        double q = r(L, 1), hr = r(L, 2);
        double field = 0.5 + 0.5 * Noise.simplex(L.x0 / 420.0 + c.key() * 0.01, L.z0 / 420.0);   // 이웃끼리 비슷하되 동네마다 다른 높이
        double t = c.tall(L.x0, L.z0);
        double h;
        switch (zone) {
            case CORE -> { b.style = q < 0.42 ? CityBuild.MODERN : q < 0.72 ? CityBuild.DECO : q < 0.9 ? CityBuild.PREWAR : CityBuild.CLASSIC;
                h = 30 + (30 + 190 * t * scale) * Math.pow(hr, 1.5) * (0.55 + 0.9 * field); }
            case INNER -> { b.style = q < 0.32 ? CityBuild.PREWAR : q < 0.55 ? CityBuild.DECO : q < 0.8 ? CityBuild.MODERN : q < 0.9 ? CityBuild.BROWNSTONE : CityBuild.CLASSIC;
                double it = c.innerTall(L.x0, L.z0);
                h = it < 0 ? 18 + (20 + 70 * scale) * hr * (0.6 + 0.8 * field) : 16 + (16 + 130 * it) * hr * (0.6 + 0.8 * field); }
            case RES -> {
                boolean narrow = W < 15;
                b.style = narrow ? (q < 0.75 ? CityBuild.BROWNSTONE : CityBuild.PREWAR) : (q < 0.5 ? CityBuild.PREWAR : q < 0.75 ? CityBuild.DECO : q < 0.9 ? CityBuild.MODERN : CityBuild.BROWNSTONE);
                h = b.style == CityBuild.BROWNSTONE ? 10 + 10 * hr : 16 + (14 + 24 * scale) * hr * (0.7 + 0.6 * field); }
            case CAPITOL -> { b.style = q < 0.4 ? CityBuild.CLASSIC : q < 0.6 ? CityBuild.DECO : q < 0.82 ? CityBuild.MODERN : CityBuild.PREWAR;
                h = b.style == CityBuild.CLASSIC ? 14 + 22 * hr : 18 + 36 * Math.pow(hr, 1.2); }
            case TOWN -> { boolean main = L.n && Math.abs(L.z0) >= 0 && q < 0.35;
                b.style = main ? (r(L, 3) < 0.7 ? CityBuild.PREWAR : CityBuild.BROWNSTONE) : CityBuild.HOUSE;
                h = main ? 8 + 8 * hr : 8; }
            case SUBURB -> { b.style = CityBuild.HOUSE; h = 8; }
            default -> {
                if (q < 0.35 && zone == Z.PORT) { b.style = CityBuild.HARBOR_YARD; h = 0; }
                else { b.style = CityBuild.INDUSTRIAL; h = 10 + 10 * hr; }
            }
        }
        // 바닥 (필지 안 여백): 양식마다 다르고 필지마다 조금씩
        int front = 0, back = 0, side = 0;
        switch (b.style) {
            case CityBuild.HOUSE -> { front = 5; back = 6; side = 3; }
            case CityBuild.BROWNSTONE -> { front = 1 + (int) (r(L, 4) * 2); back = 3; side = 0; }
            case CityBuild.PREWAR -> { front = (int) (r(L, 4) * 2); back = 2 + (int) (r(L, 5) * 3); side = W >= 22 ? 1 + (int) (r(L, 6) * 2) : 0; }
            case CityBuild.DECO -> { front = 1 + (int) (r(L, 4) * 2); back = 2 + (int) (r(L, 5) * 2); side = 1 + (int) (r(L, 6) * 2); }
            case CityBuild.MODERN -> { front = 2 + (int) (r(L, 4) * 4); back = 2 + (int) (r(L, 5) * 3); side = 2 + (int) (r(L, 6) * 3); }
            case CityBuild.CLASSIC -> { front = 3 + (int) (r(L, 4) * 3); back = 3; side = 3; }
            case CityBuild.HARBOR_YARD -> { front = 2; back = 2; side = 2; }
            default -> { front = 3; back = 3; side = 2 + (int) (r(L, 6) * 2); }
        }
        // 앞 = 길 쪽 (위 줄은 북쪽, 아래 줄은 남쪽). 한 줄 블록이면 양쪽이 다 길
        int fn = L.n ? front : back, fs = L.s ? front : back;
        if (L.rows == 1) { fn = front; fs = front; }
        int sw = L.w ? Math.max(side, front > 0 ? 1 : 0) : side, se = L.e ? Math.max(side, front > 0 ? 1 : 0) : side;
        b.x0 = L.x0 + sw; b.x1 = L.x1 - se; b.z0 = L.z0 + fn; b.z1 = L.z1 - fs;
        if (b.style == CityBuild.HOUSE) {
            int fx = 3, fz0 = L.n ? 5 : 6, fz1 = L.s ? 5 : 6;
            b.x0 = L.x0 + fx; b.x1 = L.x1 - fx; b.z0 = L.z0 + fz0; b.z1 = L.z1 - fz1;
            if (b.x1 - b.x0 > 16) { int cut = (b.x1 - b.x0 - 12) / 2; b.x0 += cut; b.x1 -= cut; }     // 집은 너무 길지 않게
            if (b.z1 - b.z0 > 14) { int cut = (b.z1 - b.z0 - 12) / 2; b.z0 += cut; b.z1 -= cut; }
        }
        if (b.x1 - b.x0 < 6 || b.z1 - b.z0 < 6) return null;
        b.fh = CityBuild.floorH(b.style, r(L, 15));
        int H = (int) Math.min(236, Math.max(6, h));
        H = Math.max(b.fh + 1, H - H % b.fh);
        CityBuild.Lot pl = L;
        CityBuild.palette(b, pl);
        int minDim = Math.min(b.x1 - b.x0, b.z1 - b.z0);
        double sr = r(L, 11);
        if (H > 70 && (b.style == CityBuild.DECO || sr < 0.3) && minDim >= 20) {
            b.inset = new int[]{0, 3, 6, 9}; b.top = new int[]{G + (int) (H * (0.55 + 0.1 * sr)), G + (int) (H * 0.8), G + (int) (H * 0.92), G + H};
        } else if (H > 50 && minDim >= 16 && sr < 0.7) {
            b.inset = new int[]{0, 2 + (int) (sr * 3)}; b.top = new int[]{G + (int) (H * (0.6 + 0.25 * sr)), G + H};
        } else { b.inset = new int[]{0}; b.top = new int[]{G + H}; }
        for (int i = 0; i < b.top.length; i++) b.top[i] -= (b.top[i] - G) % b.fh;
        b.dmg = 0.06 + 0.07 * c.danger() + 0.2 * r(L, 7);
        b.ruin = r(L, 8) < 0.1 && H > 16 ? (int) (H * (0.12 + 0.2 * r(L, 9))) : 0;
        if (r(L, 10) < CityBuild.INTACT) { b.intact = true; b.dmg = 0.012; b.ruin = 0; }
        b.core = H >= 12 && minDim >= 12 && b.style != CityBuild.HOUSE;
        double cr = r(L, 12);
        b.crown = switch (b.style) {
            case CityBuild.PREWAR, CityBuild.BROWNSTONE -> cr < 0.4 && H < 120 ? CityBuild.CR_WATERTOWER : cr < 0.65 ? CityBuild.CR_HVAC : CityBuild.CR_NONE;
            case CityBuild.DECO -> H > 120 ? CityBuild.CR_SPIRE : cr < 0.35 ? CityBuild.CR_WATERTOWER : CityBuild.CR_HVAC;
            case CityBuild.MODERN -> H > 150 && cr < 0.5 ? CityBuild.CR_SPIRE : cr < 0.3 ? CityBuild.CR_HELIPAD : CityBuild.CR_HVAC;
            case CityBuild.INDUSTRIAL -> CityBuild.CR_HVAC;
            default -> CityBuild.CR_NONE;
        };
        // 사무 건물: 도심의 현대식·아르데코 대부분, 관청(고전식), 그 밖 일부
        b.office = b.style == CityBuild.CLASSIC || (zone == Z.CORE || zone == Z.INNER || zone == Z.CAPITOL) && (b.style == CityBuild.DECO || b.style == CityBuild.MODERN) && r(L, 13) < 0.8;
        b.retail = (zone == Z.CORE || zone == Z.INNER || zone == Z.TOWN || zone == Z.RES && (L.w || L.e)) && b.style != CityBuild.HOUSE && b.style != CityBuild.CLASSIC
                && b.style != CityBuild.INDUSTRIAL && b.style != CityBuild.HARBOR_YARD
                && r(L, 14) < (b.office ? 0.5 : zone == Z.RES ? 0.35 : 0.65);   // 1층 가게 (사무 건물은 절반만 — 로비 건물도 섞임)
        b.sn = L.n; b.ss = L.s; b.sw = L.w; b.se = L.e;
        CityBuild.layout(b);
        return b;
    }

    // ================================================================== 열 하나
    /** 도시 시가지 한 칸 (지면 G 기준). 반환 false = 이 칸은 처리하지 않음 (호출한 쪽이 시설 등으로 처리) */
    public static void column(Ctx c, int x, int z, short[] col, double scale, Facilities fac) {
        Net.Pos p = Net.at(c.frame(), x, z, new Net.Pos());
        if (p.rx >= 0 || p.rz >= 0) { Roads.column(c, p, c.zone(x, z), x, z, col); return; }
        Z zone = c.zone((p.x0 + p.x1) / 2, (p.z0 + p.z1) / 2);                 // 블록 하나는 한 구역 규칙으로 (필지가 칸마다 달라지지 않게)
        if (fac != null && fac.block(x, z, p, zone, col)) return;
        Lot L = lot(c, p, zone, x, z);
        if (L == null) { set(col, G, GRASS); return; }
        if (fac != null && fac.lot(x, z, p, L, zone, col)) return;
        if (L.estate && Estate.column(c, L, x, z, col)) return;              // 요구 #199 정읍 양·한옥 저택
        int u = use(c, L, zone);
        Bldg b = u == 0 ? building(c, L, zone, scale) : null;
        District d = dist(zone);
        if (b == null) {
            // 공원·광장·주차장도 필지 전체가 쓸 수 있는 곳일 때만 그림. 대각선 대로·도시 끝에 걸치면 쓸 수 있는 쪽으로 줄이고,
            // 남는 띠는 잔디만 (연못·울타리·벤치가 차도에 잘리지 않게)
            Lot S = openLot(c, L);
            if (S != null && x >= S.x0 && x < S.x1 && z >= S.z0 && z < S.z1) open(x, z, S, zone, u == 0 ? 1 : u, col);
            else {                                                                 // 길가 녹지 띠: 잔디 + 관목·꽃 무리 (나무는 장식 단계)
                set(col, G, GRASS);
                double f = Noise.value3(x / 6.0, 77, z / 6.0);
                if (f > 0.72) set(col, G + 1, f > 0.8 ? AZALEA_LEAVES : LEAVES);
                else if (f < 0.22 && Noise.rnd(x, 12, z, 2107) < 0.5) set(col, G + 1, FLOWERS[Math.floorMod(Noise.hash(x / 5, z / 5, 3, 2108), FLOWERS.length)]);
                else if (Noise.rnd(x, 11, z, 2106) < 0.05) set(col, G + 1, SHORT_GRASS);
            }
            return;
        }
        CityBuild.yard(x, z, d, b, L, col);
        if (b.style == CityBuild.HARBOR_YARD) { CityBuild.containers(x, z, b, col); return; }
        if (x >= b.x0 && x < b.x1 && z >= b.z0 && z < b.z1) {
            if (b.style == CityBuild.HOUSE) CityBuild.house(x, z, b, col); else CityBuild.building(x, z, b, col);
        } else if (b.retail && b.style != CityBuild.HOUSE && (z == b.z0 - 1 || z == b.z1) && x > b.x0 && x < b.x1 - 1 && Noise.rnd(b.key, x / 6, 0, 1731) < 0.5) {
            set(col, G + 4, AWNINGS[Math.floorMod(b.key + x / 6, AWNINGS.length)]);    // 가게 앞 차양
        }
    }

    /** 장식 단계용: (x, z) 필지의 일반 건물 (시설·빈터·도로면 null) */
    public static Bldg buildingAt(Ctx c, int x, int z, double scale) {
        Net.Pos p = Net.at(c.frame(), x, z, new Net.Pos());
        if (p.rx >= 0 || p.rz >= 0) return null;
        Z zone = c.zone((p.x0 + p.x1) / 2, (p.z0 + p.z1) / 2);
        Lot L = lot(c, p, zone, x, z);
        if (L == null || use(c, L, zone) != 0) return null;
        return building(c, L, zone, scale);
    }
    public static Z blockZone(Ctx c, Net.Pos p) { return c.zone((p.x0 + p.x1) / 2, (p.z0 + p.z1) / 2); }

    /** 시설 처리기 (북미 도시: TownGen, 격리 도시: 없음) */
    public interface Facilities {
        boolean block(int x, int z, Net.Pos p, Z zone, short[] col);
        boolean lot(int x, int z, Net.Pos p, Lot L, Z zone, short[] col);
    }

    // ================================================================== 빈 필지: 소공원·광장·주차장 (빈 잔디밭 대신)
    static void open(int x, int z, Lot L, Z zone, int u, short[] col) {
        int lx = x - L.x0, lz = z - L.z0, W = L.x1 - L.x0, D = L.z1 - L.z0;
        boolean edge = lx == 0 || lz == 0 || lx == W - 1 || lz == D - 1;
        switch (u) {
            case 2 -> {                                                                     // 광장: 포장 + 화단 + 벤치 + 가운데 분수
                set(col, G, (lx + lz) % 5 == 0 ? B_GRANITE_DARK : B_LIMESTONE);
                int cx = W / 2, cz = D / 2;
                double r = Math.hypot(lx - cx, lz - cz);
                if (r < 3.5) { set(col, G, r < 2.5 ? WATER : B_GRANITE_DARK); if (r >= 2.5) set(col, G + 1, STONE_SLAB); if (r < 0.8) { set(col, G, B_GRANITE_DARK); set(col, G + 1, B_LIMESTONE); } }
                else if (Math.floorMod(lx, 8) == 3 && Math.floorMod(lz, 8) == 3 && !edge && r > 7) { set(col, G, GRASS); set(col, G + 1, Math.floorMod(lx + lz, 16) == 6 ? AZALEA_LEAVES : LEAVES); }
                else if (lz == cz + 6 && (lx == cx - 1 || lx == cx) && cz + 6 < D - 1) {        // 분수를 보는 벤치 둘 (남·북)
                    Roads.putCovering(col, Obj.BENCH, 0, new int[][]{{L.x0 + cx - 1, z}, {L.x0 + cx, z}}, x, z);
                } else if (lz == cz - 6 && (lx == cx - 1 || lx == cx) && cz - 6 > 0) {
                    Roads.putCovering(col, Obj.BENCH, 2, new int[][]{{L.x0 + cx - 1, z}, {L.x0 + cx, z}}, x, z);
                }
            }
            case 3 -> {                                                                     // 주차장: 칸 선 + 차 (칸 안에 다 들어갈 때만)
                set(col, G, Math.floorMod(lx - 1, 4) == 0 && Math.floorMod(lz - 2, 12) < 7 && lz >= 2 ? LINE_W : ASPHALT);
                if (edge) set(col, G, SIDEWALK);
                int px = Math.floorDiv(lx - 2, 4), pz = Math.floorDiv(lz - 2, 12);
                int ox = L.x0 + 2 + px * 4, oz = L.z0 + 2 + pz * 12;
                if (lx >= 2 && lz >= 2 && ox + 3 <= L.x1 - 1 && oz + 6 <= L.z1 - 1 && Noise.rnd(px, pz, L.key, 1732) < 0.45)
                    Obj.put(col, MIN_Y(), Noise.rnd(px, pz, L.key, 1733) < 0.8 ? Obj.SEDAN : Obj.POLICE_CAR, 0, ox, G + 1, oz, x, z);
            }
            default -> Parks.green(x, z, L.x0, L.z0, L.x1, L.z1, L.key, col);            // 소공원
        }
    }
    static int MIN_Y() { return CityPlan.MIN_Y; }
    static final short[] AWNINGS = {AWN_RED, AWN_GREEN, AWN_BLUE, AWN_STRIPE, AWN_BLACK};
}
