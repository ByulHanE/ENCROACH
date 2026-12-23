package com.example.encroach.world.city;

import com.example.encroach.world.geo.Continent;
import com.example.encroach.world.geo.Highways;
import com.example.encroach.world.geo.Places;
import com.example.encroach.world.geo.Rivers;

import java.util.Set;

/**
 * 측정기 지도 타일 (요구 #188). 단계 0 = 세계 전체 그림(textures/gui/world_terminal*.png, tools/regionmap/world_terminal.py 로 미리 그림),
 * 단계 1~MAX = 세계 생성기로 그때그때 그리는 128×128 타일 (한 단계마다 2배 선명). 확대할수록:
 *   지형 · 물 · 강 · 고속도로(실제 폭) → 해석한 도시(지역 지도 칩을 올린 도시)만 시가지 덩어리 → 길(대로 · 골목) + 구역 블록 → 필지 경계 · 시설 필지 색.
 * 해석하지 않은 도시 · 읍은 그리지 않음 (자연 지형 그대로).
 * 좌표: 세계 x = X0 + 픽셀 × MPP(단계), 단계 0 의 한 픽셀 = (X1 − X0) / 2560 m.
 */
public final class MapTiles {
    private MapTiles() {}
    public static final int X0 = -5050000, Z0 = -2950000, X1 = 1700000, Z1 = 3800000, BASE = 2560, T = 128, MAX = 10;
    public static double mpp(int level) { return (X1 - (double) X0) / BASE / (1 << level); }
    public static int rgb(int r, int g, int b) { return RegionMap.rgb(r, g, b); }

    // 색 (world_terminal.py 와 같음)
    static final int WATER = rgb(7, 32, 42), WATER2 = rgb(14, 52, 62), COAST = rgb(40, 120, 120), RIVER = rgb(22, 74, 88), HWY = rgb(240, 190, 64), HWY_IN = rgb(120, 96, 40);
    static final int STREET = rgb(52, 128, 80), AVE = rgb(140, 240, 170), SITE = rgb(40, 54, 32), SITE2 = rgb(58, 74, 44), RUNWAY = rgb(96, 110, 80);

    /** 단계 level (≥ 1) 의 타일 (tx, tz) — ARGB 128×128. known = 해석한 도시 id */
    public static int[] tile(int level, int tx, int tz, Set<Integer> known) {
        double m = mpp(level);
        int N = T + 2;                                                      // 둘레 1칸 (음영 · 경계용)
        int[] out = new int[T * T], cls = new int[N * N], gnd = new int[N * N];
        long[] lot = new long[N * N];
        int[] base = new int[N * N];
        Continent.Info in = new Continent.Info();
        Net.Pos p = new Net.Pos();
        double ox = X0 + tx * T * m, oz = Z0 + tz * T * m;
        for (int j = 0; j < N; j++) for (int i = 0; i < N; i++) {
            int k = j * N + i;
            int x = (int) Math.floor(ox + (i - 0.5) * m), z = (int) Math.floor(oz + (j - 0.5) * m);
            Continent.info(x, z, in);
            gnd[k] = in.ground;
            boolean water = in.water != Integer.MIN_VALUE && in.ground < in.water;
            // 해석한 도시
            Places.City c = Places.settlement(x, z);
            if (c != null && !c.town && known.contains(c.id) && TownGen.urban(c, x, z) > 0.98 && TownGen.inside(c, x, z)) {
                Urban.Ctx u = TownGen.ctx(c);
                TownGen.Meta meta = TownGen.meta(c);
                if (m > 48) {                                                   // 멀리: 시가지 덩어리 (구역 명암)
                    if (water) { cls[k] = 1; continue; }
                    cls[k] = 4; base[k] = RegionMap.blockColor(TownGen.zone(c, meta, x, z), -1, i, j);
                    continue;
                }
                int road = 0, hits = 0;
                int ss = m > 8 ? 3 : 1;
                for (int sj = 0; sj < ss; sj++) for (int si = 0; si < ss; si++) {
                    int sx = (int) Math.floor(ox + (i - 1 + (si + 0.5) / ss) * m), sz = (int) Math.floor(oz + (j - 1 + (sj + 0.5) / ss) * m);
                    Net.at(u.frame(), sx, sz, p);
                    if (p.rx >= 0 || p.rz >= 0) { int w = Math.max(p.rx >= 0 ? p.wx : 0, p.rz >= 0 ? p.wz : 0); hits++; if (w >= 18) road = 2; }
                }
                if (road == 0 && hits >= (ss == 3 ? 3 : 1)) road = 1;
                Net.at(u.frame(), x, z, p);
                if (road > 0) { cls[k] = road == 2 ? 6 : 5; continue; }
                if (water) { cls[k] = 1; continue; }
                cls[k] = 4;
                TownGen.Zone zone = TownGen.tz(Urban.blockZone(u, p));
                TownGen.Fac f = TownGen.blockFacOk(c, meta, p, zone);
                long key = ((long) p.bx << 32) ^ (p.bz & 0xffffffffL);
                if (m <= 8) {                                                   // 가까이: 필지
                    CityBuild.Lot L = Urban.lot(u, p, TownGen.uz(zone), x, z);
                    if (L != null) {
                        if (f == TownGen.Fac.NONE) f = TownGen.lotFacOk(c, L, p, zone);
                        key = ((long) L.x0 << 32) ^ (L.z0 & 0xffffffffL) ^ ((long) L.x1 << 13);
                    }
                }
                lot[k] = key;
                base[k] = facTint(RegionMap.blockColor(zone, -1, i, j), RegionMap.kind(f));
                continue;
            }
            if (water) { cls[k] = 1; continue; }
            double[] rv = Rivers.near(x, z);
            if (rv != null && rv[0] < Math.max(rv[1], m * 0.55)) { cls[k] = 2; continue; }
            if (Highways.nearRoad(x, z, Math.max(10.5, m * 0.6))) { cls[k] = 3; continue; }
            // 해석한 도시의 공항 · 산업단지 부지
            Airport.Site as = Airport.near(x, z);
            if (as != null && known.contains(as.c.id)) { cls[k] = 7; continue; }
            IndustrialPark.Site ps = IndustrialPark.near(x, z);
            if (ps != null && known.contains(ps.c.id)) { cls[k] = 8; continue; }
            cls[k] = 0; base[k] = RegionMap.natural(in, i, j);
        }
        for (int j = 1; j <= T; j++) for (int i = 1; i <= T; i++) {
            int k = j * N + i, o = (j - 1) * T + (i - 1), col;
            switch (cls[k]) {
                case 1 -> {
                    boolean shore = cls[k - 1] != 1 && cls[k - 1] != 2 || cls[k + 1] != 1 && cls[k + 1] != 2 || cls[k - N] != 1 && cls[k - N] != 2 || cls[k + N] != 1 && cls[k + N] != 2;
                    col = shore ? COAST : ((tx * T + i + tz * T + j) % 5 == 0 ? WATER2 : WATER);
                }
                case 2 -> col = RIVER;
                case 3 -> col = m < 6 && (cls[k - 1] != 3 || cls[k + 1] != 3 || cls[k - N] != 3 || cls[k + N] != 3) ? HWY_IN : HWY;   // 가까이선 가장자리가 어둡게 (폭이 보임)
                case 5 -> col = STREET;
                case 6 -> col = AVE;
                case 7 -> col = (i + j) % 6 == 0 ? RUNWAY : SITE;
                case 8 -> col = (i % 8 == 0 || j % 8 == 0) ? SITE2 : SITE;
                case 4 -> {
                    col = base[k];
                    if (m <= 8 && (lot[k] != lot[k - 1] && cls[k - 1] == 4 || lot[k] != lot[k - N] && cls[k - N] == 4)) col = shade(col, -0.35);   // 필지 경계
                    if (m <= 8 && m > 3 && ((i * 3 + j * 7) & 15) == 0) col = shade(col, 0.12);
                }
                default -> {
                    int gx = gnd[k + 1] - gnd[k - 1], gz = gnd[k + N] - gnd[k - N];
                    double sh = Math.max(-0.45, Math.min(0.45, -(gx + gz) * 0.06 * Math.max(1, 60 / m)));
                    col = shade(base[k], sh);
                }
            }
            out[o] = col;
        }
        return out;
    }
    static int shade(int c, double s) {
        return rgb((int) ((c >> 16 & 255) * (1 + s)), (int) ((c >> 8 & 255) * (1 + s)), (int) ((c & 255) * (1 + s)));
    }
    /** 시설 필지는 그 표시 색을 살짝 섞음 */
    static int facTint(int base, int kind) {
        int t = switch (kind) {
            case RegionMap.HOSPITAL -> 0xC03030; case RegionMap.POLICE, RegionMap.POLICE_BOX -> 0x3060C0; case RegionMap.FIRE -> 0xC07020;
            case RegionMap.MALL -> 0xA040C0; case RegionMap.GAS -> 0xC09020; case RegionMap.STORE -> 0x30A090; case RegionMap.SCHOOL, RegionMap.STADIUM -> 0x60A040;
            default -> -1;
        };
        if (t < 0) return base;
        return rgb(((base >> 16 & 255) + (t >> 16 & 255)) / 2, ((base >> 8 & 255) + (t >> 8 & 255)) / 2, ((base & 255) + (t & 255)) / 2);
    }
}
