package com.example.encroach.world.city;

import com.example.encroach.world.city.CityBuild.Bldg;
import com.example.encroach.world.city.CityBuild.Unit;

import static com.example.encroach.world.city.Pal.*;

/**
 * 요구 #205 확장판(1.5배) 호실 3종 — 기존 고층 주거 건물(복도식)의 세대를 도면 세대로 바꿈.
 * 도면: tools/reference/expanded15/원룸_아파트_오피스텔_확장판 (PlanData ONEROOM · APT25 · OFFICETEL).
 * <ul>
 * <li>건물 하나에 한 종류: 복도 양쪽 세대 깊이(창 벽 ~ 복도 벽)에 들어가는 것 중에서 고름 — 오피스텔(안 9×21) · 원룸(18×20) · 아파트 25평(26×26).</li>
 * <li>세대 벽(z) 간격 = 도면 폭에 맞춤(계단실 양옆부터 바깥으로). 끝에 남는 칸이 좁으면 마지막 세대가 넓어지고(빈 바닥), 넓으면 예전 세대 그대로.</li>
 * <li>도면 바깥 줄 = 건물 벽(창 · 세대 벽 · 복도 벽)이 대신함. 세대가 도면보다 깊으면 복도 쪽에 현관 앞 공간이 생기고 도면의 현관 벽 · 문이 그대로 섬.</li>
 * <li>층고 6칸 건물만 (도면 층고 5 + 바닥 1), 셋백 없는 건물만, 1층 가게 건물은 2층부터.</li>
 * </ul>
 */
final class PlanUnits {
    private PlanUnits() {}
    /** 주거 고층 건물 중 도면 세대로 바꾸는 비율 (조건 맞는 건물 기준) */
    static double CHANCE = 0.7;
    /** 종류별 뽑는 무게: 오피스텔 · 원룸 · 아파트 25평 */
    static double[] WEIGHT = {0.4, 0.4, 0.2};
    /** 현관 앞 빈 깊이(세대 깊이 - 도면 깊이)가 이 이하인 종류를 먼저 고름 */
    static int MAX_LOBBY = 4;

    static final int OFFICETEL = 0, ONEROOM = 1, APT25 = 2;
    static final String[][] F = {PlanData.OFFICETEL_F, PlanData.ONEROOM_F, PlanData.APT25_F};
    static final String[] O = {PlanData.OFFICETEL_O, PlanData.ONEROOM_O, PlanData.APT25_O};
    static final int[] PW = {11, 20, 28}, PD = {23, 22, 28};
    /** 현관(복도 쪽)이 도면 남쪽 끝(z 최대)인지 — 오피스텔만 남쪽, 나머지는 북쪽(z0) */
    static final boolean[] CORR_SOUTH = {true, false, false};
    /** 복도 문이 서는 도면 x (현관 문 줄) */
    static final int[] DOOR_PX = {3, 9, 8};
    static int iw(int k) { return PW[k] - 2; }
    static int id(int k) { return PD[k] - 2; }

    static boolean residential(Bldg b) {
        return b.rooms && !b.office && !b.lab && !b.museum && b.fh == 6 && b.inset.length == 1
                && (b.style == CityBuild.PREWAR || b.style == CityBuild.DECO || b.style == CityBuild.MODERN || b.style == CityBuild.BROWNSTONE);
    }
    /** 이 건물에 쓸 도면 종류 (-1 = 안 씀). dw · de = 서쪽 · 동쪽 세대 안 깊이 (서쪽 세대 없으면 dw = -1) */
    static int choose(Bldg b, int dw, int de) {
        if (!residential(b) || Noise.rnd(b.key, 3, 5, 2051) >= CHANCE) return -1;
        int need = dw < 0 ? de : Math.min(dw, de);
        boolean[] ok = new boolean[3];
        boolean tight = false;
        for (int k = 0; k < 3; k++) if (id(k) <= need && need - id(k) <= MAX_LOBBY) { ok[k] = true; tight = true; }
        if (!tight) {                                                              // 남는 깊이가 다 크면 가장 깊은 것 하나
            int best = -1;
            for (int k = 0; k < 3; k++) if (id(k) <= need && (best < 0 || id(k) > id(best))) best = k;
            return best;
        }
        double tot = 0;
        for (int k = 0; k < 3; k++) if (ok[k]) tot += WEIGHT[k];
        double r = Noise.rnd(b.key, 7, 1, 2052) * tot;
        for (int k = 0; k < 3; k++) if (ok[k]) { r -= WEIGHT[k]; if (r <= 0) return k; }
        return -1;
    }

    /** 세대에 도면 놓기: 돌림 q · 도면 (0,0) 의 세계 좌표 · 복도 문 z */
    static void assign(Bldg b, Unit u, int k) {
        boolean west = u.side == 0;
        int depth = u.xb - u.xa + 1;
        if (k < 0 || depth < id(k) || u.zb - u.za + 1 < iw(k)) return;
        int q = west == !CORR_SOUTH[k] ? 1 : 3;                                   // 도면 '복도 → 창' 방향이 세계 바깥벽 쪽이 되게 (뒤집지 않고 돌림만)
        int sgn = west ? -1 : 1, xExt = west ? u.xa - 1 : u.xb + 1;
        int xc = u.doorX + sgn * (depth - id(k));                                  // 도면 현관 줄 (세대가 깊으면 복도 벽보다 안쪽)
        boolean north = u.zb < b.zm;
        int zLo = north ? u.zb + 1 - (PW[k] - 1) : u.za - 1;                       // 계단실 쪽 세대 벽에 붙임 (남는 폭은 바깥 끝)
        int minX = Math.min(xc, xExt);
        int[] lo = corner(q, PW[k], PD[k]);
        u.pk = k; u.pq = q; u.pox = minX - lo[0]; u.poz = zLo - lo[1];
        int pzC = CORR_SOUTH[k] ? PD[k] - 1 : 0;
        u.door = u.poz + wz(q, DOOR_PX[k], pzC);
        u.signZ = u.door < b.zm ? Math.min(u.door + 1, u.zb) : Math.max(u.door - 1, u.za);
        if (u.signZ == u.door) u.signZ = u.door < b.zm ? u.door - 1 : u.door + 1;
    }
    static int wx(int q, int px, int pz) { return switch (q) { case 1 -> -pz; case 2 -> -px; case 3 -> pz; default -> px; }; }
    static int wz(int q, int px, int pz) { return switch (q) { case 1 -> px; case 2 -> -pz; case 3 -> -px; default -> pz; }; }
    static int[] corner(int q, int W, int D) {
        int ax = Integer.MAX_VALUE, az = Integer.MAX_VALUE;
        for (int px : new int[]{0, W - 1}) for (int pz : new int[]{0, D - 1}) { ax = Math.min(ax, wx(q, px, pz)); az = Math.min(az, wz(q, px, pz)); }
        return new int[]{ax, az};
    }
    static boolean on(Bldg b, Unit u, int fl) { return u != null && u.pk >= 0 && (fl >= 1 || !b.retail); }

    /** 세대 안 한 칸. fy = 층 안 높이 (0 = 바닥) */
    static short cell(Bldg b, Unit u, int x, int fy, int z, short iwall) {
        int k = u.pk, q = u.pq, dx = x - u.pox, dz = z - u.poz;
        int px, pz;
        switch (q) {
            case 1 -> { px = dz; pz = -dx; }
            case 2 -> { px = -dx; pz = -dz; }
            case 3 -> { px = -dz; pz = dx; }
            default -> { px = dx; pz = dz; }
        }
        if (px < 0 || pz < 0 || px >= PW[k] || pz >= PD[k]) return fy == 0 ? b.floor : (fy == b.fh - 1 && x % 4 == 0 && z % 4 == 0 ? CEIL[0] : AIR);  // 도면 밖 (현관 앞 · 남는 폭)
        PlanHouse.T t = tpl(k, q);
        short v = t.g(px, fy, pz);
        boolean edge = px == 0 || pz == 0 || px == PW[k] - 1 || pz == PD[k] - 1;
        if (fy == 0) return v >= 0 ? v : b.floor;
        if (edge) {
            if (isDoor(v)) return v;
            return v < 0 || v == AIR ? AIR : iwall;                                 // 도면 바깥 줄이 세대 안에 있으면(현관 벽 · 남는 폭 경계) 안쪽 벽으로
        }
        return v < 0 ? AIR : v;
    }
    static boolean isDoor(short v) {
        for (int i = 0; i < 4; i++) if (v == HDOOR_L[i] || v == HDOOR_U[i]) return true;
        return false;
    }

    private static final PlanHouse.T[][] TPL = new PlanHouse.T[3][4];
    static PlanHouse.T tpl(int k, int q) {
        PlanHouse.T t = TPL[k][q];
        if (t == null) synchronized (PlanUnits.class) { if (TPL[k][q] == null) TPL[k][q] = PlanHouse.build(spec(k), q, 5, 0); t = TPL[k][q]; }
        return t;
    }
    static PlanHouse.Spec spec(int k) {
        PlanHouse.Spec sp = new PlanHouse.Spec().floors(F[k]);
        if (k == OFFICETEL) {                                                      // 도면 현관 문(3칸)이 욕실까지 걸쳐 읽힘 → 현관 문 1칸 + 현관 · 욕실 사이 문
            char[][] g = sp.floors[0].g;
            g[22][4] = '#'; g[22][5] = '#'; g[19][4] = 'd';
        }
        sp.objs = O[k];
        sp.wallExt = B_DRYWALL_WHITE; sp.wallInt = B_DRYWALL_WHITE; sp.lintel = B_DRYWALL_WHITE; sp.roof = -1; sp.roofParapet = false;
        sp.deck = SPRUCE_PLANKS; sp.terrace = SPRUCE_PLANKS; sp.rail = IRON_BARS;
        sp.floorMat.put('L', B_HARDWOOD_OAK); sp.floorMat.put('B', B_HARDWOOD_WALNUT); sp.floorMat.put('W', CALCITE);
        sp.floorMat.put('C', B_TERRAZZO);
        return sp;
    }
}
