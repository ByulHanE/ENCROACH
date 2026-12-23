package com.example.encroach.world.city;

import com.example.encroach.world.geo.Continent;
import com.example.encroach.world.geo.Highways;
import com.example.encroach.world.geo.Places;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 지역 지도 (요구 #187): 도시 하나와 그 둘레를 세계 생성기 값으로 바로 그림 — 청크를 불러오지 않아도 됨.
 * 서버 · 클라 어디서나 같은 결과 (세계 생성은 시드와 무관한 북미 고정 지형). 클라는 단말기 [F3] 화면에서 이걸로 텍스처를 만들어 씀.
 * 색은 잠식 측정기 화면처럼 녹색 인광 계열: 길(밝은 녹색) · 대로(더 밝게) · 고속도로(호박색) · 블록(구역마다 명암) · 물(어두운 청록) · 자연(지형 음영).
 * 표시: 병원 · 경찰서 · 파출소 · 소방 · 학교 · 시장 · 쇼핑몰 · 주유소 · 편의점 · 교회 · 경기장 · 공장 · 본사 · 부두 야적장 · 공항 · 산업단지.
 */
public final class RegionMap {
    private RegionMap() {}
    public static final int N = 384;
    /** 표시 종류 */
    public static final int HOSPITAL = 0, POLICE = 1, FIRE = 2, SCHOOL = 3, MARKET = 4, MALL = 5, GAS = 6, STORE = 7, CHURCH = 8, STADIUM = 9,
            FACTORY = 10, HQ = 11, PORT = 12, AIRPORT = 13, PARK_IND = 14, POLICE_BOX = 15, KINDS = 16;
    public static final class Result {
        public final int cx, cz, r, n; public final int[] argb; public final List<int[]> marks = new ArrayList<>();   // {종류, 지도 x, 지도 z}
        Result(int cx, int cz, int r, int n) { this.cx = cx; this.cz = cz; this.r = r; this.n = n; this.argb = new int[n * n]; }
    }

    /** 지도 반경: 도시 + 둘레 (도시 밖 산업단지가 가까우면 넣음, 최대 도시 반경 + 3200) */
    public static int radius(Places.City c) {
        int r = (int) (c.radius * 1.15) + 300;
        if (!c.town && c.pop >= 2) {
            IndustrialPark.Site s = IndustrialPark.site(c);
            if (s.ok) {
                double d = Math.hypot(s.x0 + IndustrialPark.W / 2.0 - c.x, s.z0 + IndustrialPark.D / 2.0 - c.z) + 420;
                if (d < c.radius + 3200) r = Math.max(r, (int) d);
            }
        }
        return Math.min(r, c.radius + 3200);
    }

    static int rgb(int r, int g, int b) { return 0xFF000000 | Math.max(0, Math.min(255, r)) << 16 | Math.max(0, Math.min(255, g)) << 8 | Math.max(0, Math.min(255, b)); }

    public static Result render(Places.City c) { return render(c, N); }
    public static Result render(Places.City c, int n) {
        int R = radius(c);
        Result out = new Result(c.x, c.z, R, n);
        double step = 2.0 * R / n;
        Urban.Ctx u = c.town ? null : TownGen.ctx(c);
        TownGen.Meta m = TownGen.meta(c);
        Continent.Info in = new Continent.Info();
        Net.Pos p = new Net.Pos();
        int[] gnd = new int[n * n];
        byte[] cls = new byte[n * n];                                   // 0 자연 1 물 2 블록 3 길 4 대로 5 고속도로 6 단지
        Map<Long, double[]> acc = new HashMap<>();                       // 시설 → (종류, 합 x, 합 z, 수)
        for (int j = 0; j < n; j++) for (int i = 0; i < n; i++) {
            int x = (int) Math.floor(c.x - R + (i + 0.5) * step), z = (int) Math.floor(c.z - R + (j + 0.5) * step);
            int k = j * n + i;
            Continent.info(x, z, in);
            gnd[k] = in.ground;
            boolean water = in.water != Integer.MIN_VALUE && in.ground < in.water;
            int col;
            Places.City here = Places.settlement(x, z);
            boolean urban = u != null && here == c && TownGen.urban(c, x, z) > 0.98 && TownGen.inside(c, x, z);
            if (urban) {
                // 길: 한 칸 안 3×3 점 중 하나라도 길이면 길 (가는 길도 보이게)
                int road = 0, hits = 0;
                for (int sj = 0; sj < 3; sj++) for (int si = 0; si < 3; si++) {
                    int sx = (int) Math.floor(c.x - R + (i + (si + 0.5) / 3) * step), sz = (int) Math.floor(c.z - R + (j + (sj + 0.5) / 3) * step);
                    Net.at(u.frame(), sx, sz, p);
                    if (p.rx >= 0 || p.rz >= 0) { int w = Math.max(p.rx >= 0 ? p.wx : 0, p.rz >= 0 ? p.wz : 0); hits++; if (w >= 18) road = 2; }
                }
                if (road == 0 && hits >= 3) road = 1;                          // 골목은 칸의 1/3 이상이 길일 때만 (블록이 묻히지 않게)
                Net.at(u.frame(), x, z, p);
                if (road > 0) { cls[k] = (byte) (2 + road); continue; }
                if (water) { cls[k] = 1; continue; }
                cls[k] = 2;
                TownGen.Zone zone = TownGen.tz(Urban.blockZone(u, p));
                TownGen.Fac f = TownGen.blockFacOk(c, m, p, zone);
                long key = ((long) p.bx << 32) ^ (p.bz & 0xffffffffL);
                if (f == TownGen.Fac.NONE) {
                    CityBuild.Lot L = Urban.lot(u, p, TownGen.uz(zone), x, z);
                    if (L != null) { f = TownGen.lotFacOk(c, L, p, zone); key = ((long) L.x0 << 32) ^ (L.z0 & 0xffffffffL) ^ 0x5555L; }
                }
                int kind = kind(f);
                if (kind >= 0) { double[] a = acc.computeIfAbsent(key, kk -> new double[]{kind, 0, 0, 0}); a[1] += i; a[2] += j; a[3]++; }
                out.argb[k] = blockColor(zone, kind, i, j);
                continue;
            }
            if (Highways.nearRoad(x, z, Math.max(9, step * 0.7))) { cls[k] = 5; continue; }
            if (water) { cls[k] = 1; continue; }
            if (IndustrialPark.near(x, z) != null || Airport.near(x, z) != null) { cls[k] = 6; continue; }
            cls[k] = 0;
            col = natural(in, i, j);
            out.argb[k] = col;
        }
        // 물 · 길 · 자연 음영
        for (int j = 0; j < n; j++) for (int i = 0; i < n; i++) {
            int k = j * n + i;
            switch (cls[k]) {
                case 1 -> out.argb[k] = (i + j) % 5 == 0 ? rgb(14, 52, 62) : rgb(7, 32, 42);
                case 3 -> out.argb[k] = rgb(52, 128, 80);
                case 4 -> out.argb[k] = rgb(140, 240, 170);
                case 5 -> out.argb[k] = rgb(240, 190, 64);
                case 6 -> out.argb[k] = (i + j) % 4 == 0 ? rgb(58, 74, 44) : rgb(40, 54, 32);
                case 0 -> {
                    int gx = gnd[j * n + Math.min(n - 1, i + 1)] - gnd[j * n + Math.max(0, i - 1)], gz = gnd[Math.min(n - 1, j + 1) * n + i] - gnd[Math.max(0, j - 1) * n + i];
                    double sh = Math.max(-0.45, Math.min(0.45, -(gx + gz) * 0.06 * Math.max(1, 60 / step)));
                    int a = out.argb[k];
                    out.argb[k] = rgb((int) ((a >> 16 & 255) * (1 + sh)), (int) ((a >> 8 & 255) * (1 + sh)), (int) ((a & 255) * (1 + sh)));
                }
                default -> {}
            }
            // 해안선 (물 옆 땅)
            if (cls[k] == 1) for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int ii = i + d[0], jj = j + d[1];
                if (ii >= 0 && jj >= 0 && ii < n && jj < n && cls[jj * n + ii] != 1) { out.argb[k] = rgb(40, 120, 120); break; }
            }
        }
        for (double[] a : acc.values()) if ((a[3] >= 2 || step > 30) && a[0] != PORT) out.marks.add(new int[]{(int) a[0], (int) Math.round(a[1] / a[3]), (int) Math.round(a[2] / a[3])});
        // 공항 · 산업단지 (지도 밖이면 가장자리에 붙여 방향만)
        if (!c.town) {
            if (c.pop >= 3) { Airport.Site s = Airport.site(c); if (s.ok) out.marks.add(edge(AIRPORT, s.x0 + (s.alongX ? Airport.L / 2 : Airport.W / 2), s.z0 + (s.alongX ? Airport.W / 2 : Airport.L / 2), out)); }
            if (c.pop >= 2) { IndustrialPark.Site s = IndustrialPark.site(c); if (s.ok) out.marks.add(edge(PARK_IND, s.x0 + IndustrialPark.W / 2, s.z0 + IndustrialPark.D / 2, out)); }
        }
        return out;
    }
    /** 지도 밖이면 가장자리 칸에 (네 번째 값 1 = 바깥 방향 표시) */
    static int[] edge(int kind, int x, int z, Result r) {
        double i = (x - (r.cx - r.r)) / (2.0 * r.r) * r.n, j = (z - (r.cz - r.r)) / (2.0 * r.r) * r.n;
        boolean outside = i < 4 || j < 4 || i > r.n - 5 || j > r.n - 5;
        if (outside) {
            double ci = r.n / 2.0, cj = r.n / 2.0, dx = i - ci, dz = j - cj, s = (r.n / 2.0 - 8) / Math.max(Math.abs(dx), Math.abs(dz));
            i = ci + dx * s; j = cj + dz * s;
        }
        return new int[]{kind, (int) i, (int) j, outside ? 1 : 0, (int) Math.round(Math.hypot(x - r.cx, z - r.cz))};
    }
    static int kind(TownGen.Fac f) {
        return switch (f) {
            case HOSPITAL -> HOSPITAL; case POLICE_HQ -> POLICE; case POLICE_BOX -> POLICE_BOX; case FIRE -> FIRE; case SCHOOL -> SCHOOL; case MARKET -> MARKET;
            case MALL -> MALL; case GAS -> GAS; case CONVENIENCE -> STORE; case CHURCH -> CHURCH; case STADIUM -> STADIUM;
            case FACTORY -> FACTORY; case HQ -> HQ; case PORT_YARD -> PORT;
            default -> -1;
        };
    }
    static int blockColor(TownGen.Zone z, int kind, int i, int j) {
        int base = switch (z) { case CORE -> rgb(58, 130, 84); case INNER -> rgb(46, 108, 68); case RES -> rgb(36, 88, 56); case SUBURB -> rgb(30, 74, 46);
            case INDUSTRIAL -> rgb(84, 96, 42); case PORT -> rgb(36, 84, 98); default -> rgb(32, 78, 48); };
        if (kind == PORT) return (i + j) % 3 == 0 ? rgb(60, 120, 140) : rgb(36, 84, 98);
        if (kind == HOSPITAL) return (i + j) % 2 == 0 ? rgb(110, 40, 40) : base;
        if (kind == SCHOOL || kind == STADIUM) return rgb(34, 84, 44);
        if ((i * 7 + j * 3) % 5 == 0) return rgb((base >> 16 & 255) - 10, (base >> 8 & 255) - 18, (base & 255) - 10);   // 건물 결
        return base;
    }
    static int natural(Continent.Info in, int i, int j) {
        String k = in.kind == null ? "PLAINS" : in.kind.name();
        if (k.contains("FOREST") || k.contains("TAIGA") || k.contains("JUNGLE") || k.contains("SPRUCE") || k.contains("PINE") || k.equals("SWAMP") || k.equals("GROVE"))
            return (i * 3 + j) % 4 == 0 ? rgb(20, 58, 30) : rgb(14, 44, 24);
        if (k.contains("DESERT") || k.contains("BADLANDS") || k.contains("ERODED") || k.contains("SAVANNA")) return rgb(44, 50, 24);
        if (k.contains("SNOW") || k.contains("FROZEN") || k.contains("ICE")) return rgb(58, 80, 66);
        if (k.contains("PEAK") || k.equals("JAGGED") || k.equals("WINDSWEPT") || k.contains("STONY")) return rgb(40, 52, 42);
        return rgb(16, 40, 24);
    }

    /** 도시 id → 도시 */
    public static Places.City city(int id) { for (Places.City c : Places.CITIES) if (c.id == id) return c; return null; }
    /** 가장 가까운 도시 (상자에서 나온 지도 칩: 그 도시) */
    public static Places.City nearest(int x, int z) {
        Places.City best = null; double bd = 1e18;
        for (Places.City c : Places.CITIES) { double d = Math.hypot(c.x - x, c.z - z) - c.radius; if (d < bd) { bd = d; best = c; } }
        return best;
    }
}
