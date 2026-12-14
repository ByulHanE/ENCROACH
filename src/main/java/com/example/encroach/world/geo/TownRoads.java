package com.example.encroach.world.geo;

import com.example.encroach.world.city.Noise;
import com.example.encroach.world.city.TownGen;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import static com.example.encroach.world.city.Pal.*;

/**
 * v4 4단계: 읍(작은 마을) 지방도 — 왕복 2차로.
 * 읍마다 가까운 고속도로(30 km 안)에 T자로 붙고, 없으면 가장 가까운 다른 읍(42 km 안)과 이음.
 * 길은 읍 관문(가장자리 길 끝)에서 나가 곡선으로 고속도로 갓길에 접함. 높이는 땅을 따라가되 경사 ≤ 6%,
 * 고속도로를 가로지르면 그 위로 넘어감(육교, 고속도로 위엔 교각 없음), 물 위는 다리.
 * 좌표만으로 정해짐: 26 km 읍 칸마다 둘레 ±2 칸 읍의 길을 한 번에 만들어 둠.
 */
public final class TownRoads {
    private TownRoads() {}
    static final int MIN_Y = Highways.MIN_Y, HEIGHT = Highways.HEIGHT;
    static final double HALF = 4.5, GRADE = 0.06, MAX_HWY = 30000, MAX_TOWN = 42000, STUB = 12, SIDE = 22;
    static final int GC = 256;

    static final class Road {
        Places.City t, t2; double[] gw, gw2;
        double[] px, pz, cum, y;
        boolean toHwy;
    }
    static final List<Road> ROADS = new CopyOnWriteArrayList<>();
    /** 256칸 → [길 번호, 토막 번호] */
    static final ConcurrentHashMap<Long, List<int[]>> GRID = new ConcurrentHashMap<>();
    static final Set<Long> DONE = ConcurrentHashMap.newKeySet();
    static final Set<Long> BUILT = new HashSet<>(), PAIRS = new HashSet<>();

    static long key(int a, int b) { return ((long) a << 32) ^ (b & 0xffffffffL); }

    // ------------------------------------------------------------------ 만들기
    static void ensure(int x, int z) {
        int cx = Math.floorDiv(x, Places.TCELL), cz = Math.floorDiv(z, Places.TCELL);
        long k = key(cx, cz);
        if (DONE.contains(k)) return;
        synchronized (TownRoads.class) {
            if (DONE.contains(k)) return;
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
                try { build(cx + dx, cz + dz); } catch (Throwable ex) { /* 길 하나 실패는 무시 */ }
            }
            DONE.add(k);
        }
    }

    static void build(int cx, int cz) {
        if (!BUILT.add(key(cx, cz))) return;
        Places.City t = Places.town(cx, cz);
        if (t == Places.NO_TOWN) return;
        // 1) 가까운 고속도로
        double best = 1e18; Highways.Piece bp = null; double bf = 0;
        int gx = Math.floorDiv(t.x, Highways.CELL), gz = Math.floorDiv(t.z, Highways.CELL), RR = (int) (MAX_HWY / Highways.CELL) + 1;
        for (int r = 0; r <= RR; r++) {
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                List<Highways.Piece> l = Highways.GRID.get(Highways.key(gx + dx, gz + dz));
                if (l == null) continue;
                for (Highways.Piece p : l) {
                    double ddx = p.bx() - p.ax(), ddz = p.bz() - p.az(), L2 = ddx * ddx + ddz * ddz;
                    double f = Math.max(0, Math.min(1, ((t.x - p.ax()) * ddx + (t.z - p.az()) * ddz) / L2));
                    double d = Math.hypot(t.x - (p.ax() + f * ddx), t.z - (p.az() + f * ddz));
                    if (d < best) { best = d; bp = p; bf = f; }
                }
            }
            if (bp != null && best < (r - 1) * Highways.CELL) break;
        }
        if (bp != null && best <= MAX_HWY) {
            Highways.Edge e = Highways.EDGES.get(bp.edge());
            double tq = bp.t0() + bf * bp.len(), len = e.cum()[e.cum().length - 1];
            if (tq > 2000 && tq < len - 2000 && Highways.tunnelAt(e.id(), tq) < 0 && Highways.plainAt(e.id(), tq)) {
                double[] q = Highways.point(e, tq);
                double nx = -q[3], nz = q[2];
                if (nx * (t.x - q[0]) + nz * (t.z - q[1]) < 0) { nx = -nx; nz = -nz; }
                double px = q[0] + nx * (Highways.ROAD + 0.5), pz = q[1] + nz * (Highways.ROAD + 0.5);
                double ox = px - t.x, oz = pz - t.z, ol = Math.hypot(ox, oz);
                double[] gw = TownGen.gatewayLight(t, ox / ol, oz / ol);
                if (gw != null) {
                    Road r = path(t, gw, px, pz, nx, nz, Highways.elev(e.id(), tq), null, null);
                    if (r != null) { r.toHwy = true; add(r); return; }
                }
            }
        }
        // 2) 가장 가까운 다른 읍
        Places.City nb = null; double nd = 1e18;
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            if (dx == 0 && dz == 0) continue;
            Places.City o = Places.town(cx + dx, cz + dz);
            if (o == Places.NO_TOWN) continue;
            double d = Math.hypot(o.x - t.x, o.z - t.z);
            if (d < nd) { nd = d; nb = o; }
        }
        if (nb == null || nd > MAX_TOWN) return;
        long pk = t.x < nb.x || (t.x == nb.x && t.z < nb.z) ? key(t.x, t.z) * 31 + key(nb.x, nb.z) : key(nb.x, nb.z) * 31 + key(t.x, t.z);
        if (!PAIRS.add(pk)) return;
        double ox = nb.x - t.x, oz = nb.z - t.z, ol = Math.hypot(ox, oz);
        double[] ga = TownGen.gatewayLight(t, ox / ol, oz / ol), gb = TownGen.gatewayLight(nb, -ox / ol, -oz / ol);
        if (ga == null || gb == null) return;
        double px = gb[0] + gb[2] * STUB, pz = gb[1] + gb[3] * STUB;
        Road r = path(t, ga, px, pz, gb[2], gb[3], Double.NaN, nb, gb);
        if (r != null) add(r);
    }

    /** 관문 gw → (px, pz) 곡선 + (읍↔읍이면) 끝 관문까지 곧은 토막. 높이 profile. 물이 많으면 null */
    static Road path(Places.City t, double[] gw, double px, double pz, double dx, double dz, double endY, Places.City t2, double[] gw2) {
        double sx = gw[0] + gw[2] * STUB, sz = gw[1] + gw[3] * STUB;
        double D = Math.hypot(px - sx, pz - sz), k = D * 0.35;
        int N = Math.max(8, (int) (D / 16));
        List<double[]> pts = new ArrayList<>();
        pts.add(new double[]{gw[0], gw[1]});
        for (int i = 0; i <= N; i++) {
            double tt = i / (double) N, a = 1 - tt;
            pts.add(new double[]{a * a * a * sx + 3 * a * a * tt * (sx + gw[2] * k) + 3 * a * tt * tt * (px + dx * k) + tt * tt * tt * px,
                    a * a * a * sz + 3 * a * a * tt * (sz + gw[3] * k) + 3 * a * tt * tt * (pz + dz * k) + tt * tt * tt * pz});
        }
        if (gw2 != null) pts.add(new double[]{gw2[0], gw2[1]});
        Road r = new Road(); r.t = t; r.t2 = t2; r.gw = gw; r.gw2 = gw2;
        int n = pts.size();
        r.px = new double[n]; r.pz = new double[n]; r.cum = new double[n];
        for (int i = 0; i < n; i++) { r.px[i] = pts.get(i)[0]; r.pz[i] = pts.get(i)[1]; if (i > 0) r.cum[i] = r.cum[i - 1] + Math.hypot(r.px[i] - r.px[i - 1], r.pz[i] - r.pz[i - 1]); }
        // 땅·물
        double[] raw = new double[n];
        Continent.Info in = new Continent.Info();
        int wet = 0;
        for (int i = 0; i < n; i++) {
            Continent.info((int) Math.floor(r.px[i]), (int) Math.floor(r.pz[i]), in);
            boolean w = in.water != Integer.MIN_VALUE && in.ground < in.water;
            if (w && (in.ocean || in.lake)) wet++;
            raw[i] = w ? in.water + 4 : in.ground;
        }
        if (wet > n / 5) return null;
        // 고속도로를 가로지르는 곳 → 그 위 8칸 이상 (육교)
        double[] need = new double[n];
        java.util.Arrays.fill(need, -1e9);
        for (int i = 0; i + 1 < n; i++) {
            double ax = r.px[i], az = r.pz[i], bx = r.px[i + 1], bz = r.pz[i + 1];
            List<Highways.Piece> l = Highways.GRID.get(Highways.key(Math.floorDiv((int) ax, Highways.CELL), Math.floorDiv((int) az, Highways.CELL)));
            if (l == null) continue;
            for (Highways.Piece p : l) {
                double den = (bx - ax) * (p.bz() - p.az()) - (bz - az) * (p.bx() - p.ax());
                if (Math.abs(den) < 1e-9) continue;
                double ua = ((p.ax() - ax) * (p.bz() - p.az()) - (p.az() - az) * (p.bx() - p.ax())) / den;
                double ub = ((p.ax() - ax) * (bz - az) - (p.az() - az) * (bx - ax)) / den;
                if (ua < 0 || ua > 1 || ub < 0 || ub > 1) continue;
                double c = r.cum[i] + ua * (r.cum[i + 1] - r.cum[i]);
                if (!Double.isNaN(endY) && c > r.cum[n - 1] - 60) continue;            // 붙는 끝은 그대로
                int H = Highways.elev(p.edge(), p.t0() + ub * p.len());
                for (int j = 0; j < n; j++) need[j] = Math.max(need[j], H + 8 - GRADE * Math.max(0, Math.abs(r.cum[j] - c) - 26));
            }
        }
        double y0 = raw[0], y1 = Double.isNaN(endY) ? raw[n - 1] : endY;
        r.y = profile(raw, r.cum, y0, y1, need);
        return r;
    }

    static double[] profile(double[] raw, double[] cum, double y0, double y1, double[] need) {
        int n = raw.length;
        double[] y = new double[n];
        double tot = cum[n - 1], sig = 48, pin = 40, s = GRADE;
        for (int i = 0; i < n; i++) {
            double sum = 0, w = 0;
            for (int j = Math.max(0, i - 12); j < Math.min(n, i + 13); j++) { double d = cum[j] - cum[i]; double wt = Math.exp(-d * d / (2 * sig * sig)); sum += raw[j] * wt; w += wt; }
            double v = sum / w;
            double a = Math.min(1, cum[i] / pin), b = Math.min(1, (tot - cum[i]) / pin);
            a = a * a * (3 - 2 * a); b = b * b * (3 - 2 * b);
            v = v * a + y0 * (1 - a); v = v * b + y1 * (1 - b);
            v = Math.max(v, need[i]);
            double lo = Math.max(y0 - s * cum[i], y1 - s * (tot - cum[i])), hi = Math.min(y0 + s * cum[i], y1 + s * (tot - cum[i]));
            if (lo > hi) { double f = cum[i] / Math.max(1, tot); lo = hi = y0 + (y1 - y0) * f; }
            y[i] = Math.max(lo, Math.min(hi, v));
        }
        double[] U = y.clone(), L = y.clone();
        for (int it = 0; it < 2; it++) {
            for (int i = 1; i < n; i++) { double d = s * (cum[i] - cum[i - 1]); U[i] = Math.min(U[i], U[i - 1] + d); L[i] = Math.max(L[i], L[i - 1] - d); }
            for (int i = n - 2; i >= 0; i--) { double d = s * (cum[i + 1] - cum[i]); U[i] = Math.min(U[i], U[i + 1] + d); L[i] = Math.max(L[i], L[i + 1] - d); }
        }
        for (int i = 0; i < n; i++) y[i] = Math.max((U[i] + L[i]) * 0.5, need[i]);
        y[0] = y0; y[n - 1] = y1;
        return y;
    }

    static void add(Road r) {
        int id = ROADS.size();
        ROADS.add(r);
        double pad = HALF + SIDE + 2;
        for (int i = 0; i + 1 < r.px.length; i++) {
            int x0 = (int) Math.floor((Math.min(r.px[i], r.px[i + 1]) - pad) / GC), x1 = (int) Math.floor((Math.max(r.px[i], r.px[i + 1]) + pad) / GC);
            int z0 = (int) Math.floor((Math.min(r.pz[i], r.pz[i + 1]) - pad) / GC), z1 = (int) Math.floor((Math.max(r.pz[i], r.pz[i + 1]) + pad) / GC);
            for (int cx = x0; cx <= x1; cx++) for (int cz = z0; cz <= z1; cz++)
                GRID.computeIfAbsent(key(cx, cz), q -> new CopyOnWriteArrayList<>()).add(new int[]{id, i});
        }
    }

    // ------------------------------------------------------------------ 열
    static final ThreadLocal<double[]> BEST = ThreadLocal.withInitial(() -> new double[8]);
    static final ThreadLocal<Continent.Info> TMP = ThreadLocal.withInitial(Continent.Info::new);

    /** 고속도로가 깎인 뒤 이 열에 지방도를 놓음 */
    public static int carve(int x, int z, short[] col, int g, Continent.Info in) {
        ensure(x, z);
        List<int[]> l = GRID.get(key(Math.floorDiv(x, GC), Math.floorDiv(z, GC)));
        if (l == null) return g;
        Places.City c = Places.settlement(x, z);
        if (c != null && TownGen.urban(c, x, z) > 0.999 && TownGen.inside(c, x, z)) return g;
        if (com.example.encroach.world.city.Airport.near(x, z) != null || com.example.encroach.world.city.IndustrialPark.near(x, z) != null) return g;
        int ret = g;
        int lastRoad = -1;
        double[] b = BEST.get();
        b[0] = 1e18;
        for (int q = 0; q <= l.size(); q++) {
            int[] e = q < l.size() ? l.get(q) : null;
            if (e == null || e[0] != lastRoad) {
                if (lastRoad >= 0 && b[0] <= HALF + SIDE) ret = one(x, z, col, ret, in, ROADS.get(lastRoad), b);
                if (e == null) break;
                lastRoad = e[0]; b[0] = 1e18;
            }
            Road r = ROADS.get(e[0]);
            int i = e[1];
            double ax = r.px[i], az = r.pz[i], dx = r.px[i + 1] - ax, dz = r.pz[i + 1] - az, L2 = dx * dx + dz * dz;
            if (L2 < 1e-9) continue;
            double f = Math.max(0, Math.min(1, ((x + 0.5 - ax) * dx + (z + 0.5 - az) * dz) / L2));
            double ex = x + 0.5 - (ax + f * dx), ez = z + 0.5 - (az + f * dz), d = Math.hypot(ex, ez);
            if (d < b[0]) {
                double ll = Math.sqrt(L2);
                b[0] = d; b[1] = Math.signum(dx * ez - dz * ex) * d; b[2] = r.cum[i] + f * (r.cum[i + 1] - r.cum[i]);
                b[3] = dx / ll; b[4] = dz / ll; b[5] = r.y[i] + f * (r.y[i + 1] - r.y[i]);
            }
        }
        return ret;
    }

    /** 읍 관문 가까이(60칸)는 읍 도로 높이에 맞춰 높이를 서서히 옮김 */
    static double gateFix(Places.City t, double[] gw, double dist, double yEnd) {
        if (dist > 60 || gw == null) return 0;
        double gy = Math.floor(com.example.encroach.world.city.Fit.h2(t, gw[6], gw[7]) / 2.0);
        double w = 1 - dist / 60; w = w * w * (3 - 2 * w);
        return (gy - yEnd) * w;
    }

    static int one(int x, int z, short[] col, int g, Continent.Info in, Road r, double[] b) {
        double a = Math.abs(b[1]), t = b[2], tot = r.cum[r.cum.length - 1];
        // 관문 안쪽 반 평면은 건드리지 않음 (읍 길이 맡음)
        if ((x + 0.5 - r.px[0]) * (r.px[1] - r.px[0]) + (z + 0.5 - r.pz[0]) * (r.pz[1] - r.pz[0]) < 0) return g;
        int n = r.px.length;
        if (r.gw2 != null && (x + 0.5 - r.px[n - 1]) * (r.px[n - 2] - r.px[n - 1]) + (z + 0.5 - r.pz[n - 1]) * (r.pz[n - 2] - r.pz[n - 1]) < 0) return g;
        double yy = b[5] + gateFix(r.t, r.gw, t, r.y[0]) + (r.gw2 != null ? gateFix(r.t2, r.gw2, tot - t, r.y[n - 1]) : 0);
        int R = (int) Math.round(yy);
        boolean water = in.water != Integer.MIN_VALUE && in.ground < in.water;
        int top = water ? in.water : g;
        boolean deck = water || R - g > 4;
        boolean endJoin = r.toHwy && tot - t < 8;
        int ret = g;
        if (a <= HALF) {
            if (deck) {
                set(col, R - 1, CONC_G);
                boolean pier = Math.floorMod((int) t, 30) < 2 && a > 1 && a < 3.6;
                if (pier) {
                    Highways.Hit h = Highways.near(x, z);
                    if (h == null || Math.abs(h.s) > Highways.ROAD + 1) for (int y = Math.min(g, in.ground) + 1; y <= R - 2; y++) set(col, y, CONC_LG);
                }
            } else if (R >= g) for (int y = g + 1; y < R; y++) set(col, y, y < R - 2 ? STONE : GRAVEL);
            for (int y = R + 1; y <= Math.max(top, R) + 8; y++) set(col, y, AIR);
            set(col, R, surface(x, z, a, t, deck));
            if (!deck) set(col, R - 1, GRAVEL);
            if (deck && a > HALF - 0.6) set(col, R + 1, CONC_LG);                                   // 다리 난간
            else if (!deck && R - g >= 3 && !endJoin && Highways.railLine(a, HALF - 0.3, b[3], b[4])) set(col, R + 1, GUARD_BEAM);   // 높은 둑길엔 W빔 가드레일
            else if (!deck && a > HALF - 0.6 && !endJoin && Math.floorMod((int) t, 50) == 25) set(col, R + 1, IRON_BARS);   // 길가 표지 기둥
            ret = R;
        } else if (!deck) {
            double d = a - HALF;
            if (R > g) {
                int t2 = (int) Math.round(R - d);
                if (t2 > g) { for (int y = g; y < t2; y++) set(col, y, DIRT); set(col, t2, GRASS); ret = t2; }
            } else if (R < g) {
                int t2 = (int) Math.round(R + d * 1.3);
                if (t2 < g) { for (int y = t2 + 1; y <= g + 1; y++) set(col, y, AIR); set(col, t2, GRASS); ret = t2; }
            }
        }
        return ret;
    }
    static short surface(int x, int z, double a, double t, boolean deck) {
        short k = Highways.crack(x, z, 7.7);                                                       // 가는 금 (풀·흙 덩어리는 나무가 자라 안 씀)
        if (k != AIR) return k;
        if (a >= 3.9) return deck ? CONC_LG : GRAVEL;                                              // 갓길
        if (a < 0.5) return Math.floorMod((int) t, 10) < 5 ? LINE_Y : ASPHALT;                     // 가운데 점선
        if (Math.abs(a - 3.5) < 0.4) return LINE_W;
        return ASPHALT;
    }

    /** 고속도로 가드레일을 터 줄 곳 (지방도가 붙는 갓길) */
    public static boolean gap(int x, int z) {
        List<int[]> l = GRID.get(key(Math.floorDiv(x, GC), Math.floorDiv(z, GC)));
        if (l == null) return false;
        for (int[] e : l) {
            Road r = ROADS.get(e[0]);
            if (!r.toHwy || e[1] != r.px.length - 2) continue;
            int n = r.px.length;
            if (Math.hypot(x + 0.5 - r.px[n - 1], z + 0.5 - r.pz[n - 1]) < HALF + 3) return true;
        }
        return false;
    }

    static void set(short[] col, int y, short b) { if (y >= MIN_Y && y < MIN_Y + HEIGHT) col[y - MIN_Y] = b; }

    public static int count() { return ROADS.size(); }
}
