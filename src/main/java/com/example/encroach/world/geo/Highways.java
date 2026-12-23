package com.example.encroach.world.geo;

import com.example.encroach.world.city.CityPlan;
import com.example.encroach.world.city.Noise;
import com.example.encroach.world.city.TownGen;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static com.example.encroach.world.city.Pal.*;

/**
 * 도시 사이 고속도로 (왕복 4차선 + 중앙 분리대 + 가드레일).
 * 실제 도시마다 가까운 도시 3곳과 잇고, 바다·큰 호수를 크게 건너는 길은 뺌. 길은 살짝 구불거리게 꺾은선으로 만듦.
 * 노면 높이는 중심선 지형을 앞뒤 ±320블록 평균 → 산은 깎고(절토), 골짜기·강은 다리(교각), 낮은 곳은 성토.
 * 버려진 차, 대피로 표지판, 도로 번호 표지, 갈라진 아스팔트 틈의 풀·이끼.
 */
public final class Highways {
    private Highways() {}
    static final int MIN_Y = CityPlan.MIN_Y, HEIGHT = CityPlan.HEIGHT;
    public static final double ROAD = 10.5;          // 가드레일 바깥 끝까지 반폭
    static final int SLOPE = 30, CELL = 2048, STEP = 64;

    /** 고속도로 한 조각: 시작·끝, 이 조각 시작의 누적 거리, 길 번호 */
    record Piece(double ax, double az, double bx, double bz, double t0, double len, int edge) {}
    record Edge(int id, int a, int b, double[] px, double[] pz, double[] cum, int route) {}
    static final List<Edge> EDGES = new ArrayList<>();
    static final List<Places.City> CS = new ArrayList<>();
    /** 도시 id → 그 도시에서 끝나는 고속도로 끝 (edge*2 + end) */
    static final Map<Integer, List<Integer>> CITY_ENDS = new HashMap<>();
    static final Map<Long, List<Piece>> GRID = new HashMap<>();

    /** 길 번호 → 고가도로가 되는 교차점의 누적 거리들 (번호 큰 길이 위로 넘어감) */
    static final Map<Integer, List<Double>> BUMPS = new HashMap<>();
    static final double LIFT = 10, RAMP = 320, FLAT = 45;

    /** 교차점 [아래 길, ta, 위 길, tb] */
    static final List<double[]> CROSS = new ArrayList<>();
    /** 램프 [ax, az, bx, bz, RA, RB, 길이] */
    static final List<double[]> RAMPS = new ArrayList<>();
    static final Map<Long, List<double[]>> RGRID = new HashMap<>();
    static final double RAMP_D = 430, RAMP_W = 3.5;
    static final ConcurrentHashMap<Integer, double[]> TUNNELS = new ConcurrentHashMap<>();
    static final ConcurrentHashMap<Long, int[]> RAW = new ConcurrentHashMap<>();
    static final ConcurrentHashMap<Long, Integer> SMOOTH = new ConcurrentHashMap<>();
    static {
        try { build(); crossings(); ramps(); } catch (Throwable e) { System.err.println("[encroach] highway build failed: " + e); }
    }

    /** 고속도로끼리 겹치는 곳: 한쪽을 고가도로로 (도시 근처 끝부분은 도시 도로가 맡으므로 뺌) */
    static void crossings() {
        for (int i = 0; i < EDGES.size(); i++) for (int j = i + 1; j < EDGES.size(); j++) {
            Edge a = EDGES.get(i), b = EDGES.get(j);
            double La = a.cum[a.cum.length - 1], Lb = b.cum[b.cum.length - 1];
            for (int p = 0; p + 1 < a.px.length; p++) for (int q = 0; q + 1 < b.px.length; q++) {
                double x1 = a.px[p], z1 = a.pz[p], x2 = a.px[p + 1], z2 = a.pz[p + 1], x3 = b.px[q], z3 = b.pz[q], x4 = b.px[q + 1], z4 = b.pz[q + 1];
                double den = (x2 - x1) * (z4 - z3) - (z2 - z1) * (x4 - x3);
                if (Math.abs(den) < 1e-9) continue;
                double ua = ((x3 - x1) * (z4 - z3) - (z3 - z1) * (x4 - x3)) / den, ub = ((x3 - x1) * (z2 - z1) - (z3 - z1) * (x2 - x1)) / den;
                if (ua < 0 || ua > 1 || ub < 0 || ub > 1) continue;
                double ta = a.cum[p] + ua * (a.cum[p + 1] - a.cum[p]), tb = b.cum[q] + ub * (b.cum[q + 1] - b.cum[q]);
                if (ta < 9000 || ta > La - 9000 || tb < 9000 || tb > Lb - 9000) continue;
                BUMPS.computeIfAbsent(b.id, k -> new ArrayList<>()).add(tb);
                CROSS.add(new double[]{a.id, ta, b.id, tb});
            }
        }
    }

    // ------------------------------------------------------------------ 나들목 (v3): 고가 교차점 네 귀퉁이를 잇는 연결 램프
    static void ramps() {
        for (double[] c : CROSS) {
            Edge a = EDGES.get((int) c[0]), b = EDGES.get((int) c[2]);
            for (int sa = -1; sa <= 1; sa += 2) for (int sb = -1; sb <= 1; sb += 2) {
                double ta = c[1] + sa * RAMP_D, tb = c[3] + sb * RAMP_D;
                double[] pa = point(a, ta), pb = point(b, tb);
                double[] da = point(a, c[1]), db = point(b, c[3]);
                double cos = sa * sb * (da[2] * db[2] + da[3] * db[3]);
                if (cos > Math.cos(Math.toRadians(35)) || cos < Math.cos(Math.toRadians(150))) continue;     // 너무 좁거나 넓은 귀퉁이는 램프 없음
                // 각 끝을 상대 길이 있는 쪽 갓길로 (가장 바깥 차로에 닿게)
                double[] na = {-pa[3], pa[2]}, nb = {-pb[3], pb[2]};
                double qa = Math.signum(na[0] * (pb[0] - pa[0]) + na[1] * (pb[1] - pa[1])), qb = Math.signum(nb[0] * (pa[0] - pb[0]) + nb[1] * (pa[1] - pb[1]));
                double ax = pa[0] + na[0] * qa * (ROAD - 2.5), az = pa[1] + na[1] * qa * (ROAD - 2.5);
                double bx = pb[0] + nb[0] * qb * (ROAD - 2.5), bz = pb[1] + nb[1] * qb * (ROAD - 2.5);
                double L = Math.hypot(bx - ax, bz - az);
                if (L < 80 || L > 900) continue;
                boolean ok = true;
                Continent.Info in = new Continent.Info();
                for (int k = 0; k <= 16 && ok; k++) {
                    double f = k / 16.0; int x = (int) (ax + (bx - ax) * f), z = (int) (az + (bz - az) * f);
                    if (Places.settlement(x, z) != null) ok = false;
                    Continent.info(x, z, in);
                    if (in.water != Integer.MIN_VALUE && in.ground < in.water) ok = false;
                }
                if (!ok) continue;
                // v4 4단계: 곧은 줄 대신 두 본선에 접선으로 붙는 곡선 램프 (교차점 쪽으로 휘어 들어감)
                double ka = 430 * 0.55;
                double t1x = -sa * da[2], t1z = -sa * da[3], t2x = -sb * db[2], t2z = -sb * db[3];   // 교차점을 향하는 방향
                int N = 24;
                double[] px = new double[N + 1], pz = new double[N + 1], cs = new double[N + 1];
                for (int k = 0; k <= N; k++) {
                    double t = k / (double) N, u = 1 - t;
                    px[k] = u * u * u * ax + 3 * u * u * t * (ax + t1x * ka) + 3 * u * t * t * (bx + t2x * ka) + t * t * t * bx;
                    pz[k] = u * u * u * az + 3 * u * u * t * (az + t1z * ka) + 3 * u * t * t * (bz + t2z * ka) + t * t * t * bz;
                    if (k > 0) cs[k] = cs[k - 1] + Math.hypot(px[k] - px[k - 1], pz[k] - pz[k - 1]);
                }
                double Lt = cs[N], ya = elev(a.id, ta), yb = elev(b.id, tb);
                for (int k = 0; k < N; k++) {
                    double f0 = cs[k] / Lt, f1 = cs[k + 1] / Lt;
                    double y0 = ya + (yb - ya) * f0 * f0 * (3 - 2 * f0), y1 = ya + (yb - ya) * f1 * f1 * (3 - 2 * f1);
                    double[] r = {px[k], pz[k], px[k + 1], pz[k + 1], y0, y1, cs[k + 1] - cs[k], cs[k], Lt, k == 0 ? 1 : 0, k == N - 1 ? 1 : 0};
                    RAMPS.add(r);
                    int pad = (int) RAMP_W + 20;
                    int x0 = (int) Math.floor((Math.min(r[0], r[2]) - pad) / CELL), x1 = (int) Math.floor((Math.max(r[0], r[2]) + pad) / CELL);
                    int z0 = (int) Math.floor((Math.min(r[1], r[3]) - pad) / CELL), z1 = (int) Math.floor((Math.max(r[1], r[3]) + pad) / CELL);
                    for (int cx = x0; cx <= x1; cx++) for (int cz = z0; cz <= z1; cz++) RGRID.computeIfAbsent(key(cx, cz), q -> new ArrayList<>()).add(r);
                }
                RAMP_N++;
            }
        }
    }
    static int RAMP_N;                                   // (초기값 없음: static 블록에서 먼저 셈)
    public static int rampCount() { return RAMP_N; }
    /** 램프 끝이 이 칸 가까이 있으면 (본선 가드레일을 터 줌) */
    static boolean rampGap(int x, int z) {
        List<double[]> l = RGRID.get(key(Math.floorDiv(x, CELL), Math.floorDiv(z, CELL)));
        if (l == null) return false;
        for (double[] r : l) if (r[9] > 0 && Math.hypot(x + 0.5 - r[0], z + 0.5 - r[1]) < 9 || r[10] > 0 && Math.hypot(x + 0.5 - r[2], z + 0.5 - r[3]) < 9) return true;
        return false;
    }
    /** 램프 한 열: 폭 7 아스팔트 + 흰 가장자리선 + 가드레일, 높으면 교각 다리, 낮으면 성토, 땅이 높으면 절토 */
    static int rampColumn(int x, int z, short[] col, int g, Continent.Info in) {
        List<double[]> l = RGRID.get(key(Math.floorDiv(x, CELL), Math.floorDiv(z, CELL)));
        if (l == null) return g;
        int ret = g;
        for (double[] r : l) {
            double dx = r[2] - r[0], dz = r[3] - r[1], L2 = dx * dx + dz * dz;
            double f = ((x + 0.5 - r[0]) * dx + (z + 0.5 - r[1]) * dz) / L2;
            if (f < 0 && r[9] > 0 || f > 1 && r[10] > 0) continue;
            f = Math.max(0, Math.min(1, f));
            double ex = x + 0.5 - (r[0] + f * dx), ez = z + 0.5 - (r[1] + f * dz), d = Math.hypot(ex, ez);
            if (d > RAMP_W + 14) continue;
            int R = (int) Math.round(r[4] + (r[5] - r[4]) * f);
            double sAt = r[7] + f * r[6];
            boolean end = sAt < 14 || r[8] - sAt < 14;
            boolean deck = R - ret > 5;
            if (d <= RAMP_W + 1) {
                if (deck) {
                    set(col, R - 1, CONC_G);
                    if (Math.floorMod((int) (f * r[6]), 30) < 2 && d < 2.5) for (int y = ret + 1; y <= R - 2; y++) set(col, y, CONC_LG);
                } else for (int y = ret + 1; y < R; y++) set(col, y, y < R - 1 ? STONE : GRAVEL);
                for (int y = R + 1; y <= Math.max(ret, R) + 10; y++) set(col, y, AIR);
                if (d <= RAMP_W) set(col, R, Math.abs(d - 3.0) < 0.5 ? LINE_W : (Noise.value3(x / 6.0, 3.3, z / 6.0) > 0.82 ? GRAVEL : ASPHALT));
                else if (get(col, R) != ASPHALT && get(col, R) != LINE_W) {
                    set(col, R, CONC_LG);
                    double ll = Math.sqrt(L2);
                    if (!end) { if (deck) set(col, R + 1, CONC_LG); else if (railLine(d, RAMP_W + 0.5, dx / ll, dz / ll)) set(col, R + 1, GUARD_BEAM); }
                }
                ret = R;
            } else if (!deck) {                                                // 비탈
                double s2 = d - RAMP_W - 1;
                if (R > ret) { int t2 = (int) Math.round(R - s2); if (t2 > ret) { for (int y = ret; y < t2; y++) set(col, y, DIRT); set(col, t2, GRASS); ret = t2; } }
                else if (R < ret) { int t2 = (int) Math.round(R + s2 * 1.3); if (t2 < ret) { for (int y = t2 + 1; y <= ret + 1; y++) set(col, y, AIR); set(col, t2, GRASS); ret = t2; } }
            }
        }
        return ret;
    }
    /** 고가도로 높임 (교차점 가운데 평평, 양쪽으로 완만한 오르막) */
    static double lift(int edge, double t) {
        List<Double> l = BUMPS.get(edge);
        if (l == null) return 0;
        double h = 0;
        for (double c : l) { double d = Math.abs(t - c); if (d < RAMP) h = Math.max(h, LIFT * com.example.encroach.world.city.Noise.smooth(RAMP, FLAT, d)); }
        return h;
    }
    public static int crossingCount() { int n = 0; for (List<Double> l : BUMPS.values()) n += l.size(); return n; }

    static long key(int a, int b) { return ((long) a << 32) ^ (b & 0xffffffffL); }
    /** v4 5단계: 가드레일을 한 칸 두께의 줄로 (길 방향의 긴 축 칸마다 꼭 한 칸) — 대각선 이음 블록과 함께 끊김·사다리 모양 없음 */
    static boolean railLine(double a, double at, double dx, double dz) { return Math.abs(a - at) < 0.5 * Math.max(Math.abs(dx), Math.abs(dz)); }

    static void build() {
        List<Places.City> cs = CS;
        for (Places.City c : Places.CITIES) if (!c.town) cs.add(c);
        Set<Long> seen = new HashSet<>();
        Continent.Info tmp = new Continent.Info();
        for (int i = 0; i < cs.size(); i++) {
            Places.City a = cs.get(i);
            // 가까운 3곳
            int[] best = {-1, -1, -1}; double[] bd = {1e18, 1e18, 1e18};
            for (int j = 0; j < cs.size(); j++) {
                if (j == i) continue;
                Places.City b = cs.get(j);
                double d = Math.hypot(a.x - b.x, a.z - b.z);
                for (int k = 0; k < 3; k++) if (d < bd[k]) {
                    for (int m = 2; m > k; m--) { bd[m] = bd[m - 1]; best[m] = best[m - 1]; }
                    bd[k] = d; best[k] = j; break;
                }
            }
            for (int k = 0; k < 3; k++) {
                int j = best[k];
                if (j < 0 || bd[k] > 1_300_000) continue;
                long kk = key(Math.min(i, j), Math.max(i, j));
                if (!seen.add(kk)) continue;
                Places.City b = cs.get(j);
                // 물 위를 많이 지나면 뺌 (바다·오대호 횡단)
                int wet = 0, N = 40;
                for (int s = 1; s < N; s++) {
                    double f = s / (double) N;
                    Continent.info((int) (a.x + (b.x - a.x) * f), (int) (a.z + (b.z - a.z) * f), tmp);
                    if (tmp.water != Integer.MIN_VALUE && tmp.ground < tmp.water && (tmp.ocean || tmp.lake)) wet++;
                }
                if (wet > 3) continue;
                addEdge(a, b, i, j);
            }
        }
        // 끊긴 무리를 이음 (짧은 길부터, 물 건너는 길은 뺌) — 대륙 전체가 하나로 이어지게
        int[] comp = new int[cs.size()];
        for (int i = 0; i < comp.length; i++) comp[i] = i;
        for (Edge e : EDGES) union(comp, e.a, e.b);
        List<long[]> pairs = new ArrayList<>();
        for (int i = 0; i < cs.size(); i++) for (int j = i + 1; j < cs.size(); j++) {
            double d = Math.hypot(cs.get(i).x - cs.get(j).x, cs.get(i).z - cs.get(j).z);
            if (d < 2_200_000) pairs.add(new long[]{(long) d, i, j});
        }
        pairs.sort((p, q) -> Long.compare(p[0], q[0]));
        for (long[] pr : pairs) {
            int i = (int) pr[1], j = (int) pr[2];
            if (find(comp, i) == find(comp, j)) continue;
            Places.City a = cs.get(i), b = cs.get(j);
            int wet = 0, N = 60;
            for (int s = 1; s < N; s++) {
                double f = s / (double) N;
                Continent.info((int) (a.x + (b.x - a.x) * f), (int) (a.z + (b.z - a.z) * f), tmp);
                if (tmp.water != Integer.MIN_VALUE && tmp.ground < tmp.water && (tmp.ocean || tmp.lake)) wet++;
            }
            if (wet > 2) continue;
            addEdge(a, b, i, j);
            union(comp, i, j);
        }
    }
    static int find(int[] c, int i) { while (c[i] != i) { c[i] = c[c[i]]; i = c[i]; } return i; }
    static void union(int[] c, int a, int b) { c[find(c, a)] = find(c, b); }

    static void addEdge(Places.City a, Places.City b, int ia, int ib) {
        int id = EDGES.size();
        double dx = b.x - a.x, dz = b.z - a.z, L = Math.hypot(dx, dz);
        int n = Math.max(2, (int) (L / 2600));
        double nx = -dz / L, nz = dx / L, amp = Math.min(1400, L * 0.035);
        double[] px = new double[n + 1], pz = new double[n + 1], cum = new double[n + 1];
        for (int k = 0; k <= n; k++) {
            double f = k / (double) n, off = (k == 0 || k == n) ? 0 : amp * Noise.simplex(id * 3.7 + k * 0.31, 11.3) * Math.sin(Math.PI * f);
            px[k] = a.x + dx * f + nx * off; pz[k] = a.z + dz * f + nz * off;
            if (k > 0) cum[k] = cum[k - 1] + Math.hypot(px[k] - px[k - 1], pz[k] - pz[k - 1]);
        }
        Edge e = new Edge(id, ia, ib, px, pz, cum, 1 + (Noise.hash(ia, ib, 3, 960) & 0x7fffffff) % 99);
        EDGES.add(e);
        CITY_ENDS.computeIfAbsent(a.id, q -> new ArrayList<>()).add(id * 2);
        CITY_ENDS.computeIfAbsent(b.id, q -> new ArrayList<>()).add(id * 2 + 1);
        int pad = (int) ROAD + SLOPE + 8;
        for (int k = 0; k < n; k++) {
            Piece p = new Piece(px[k], pz[k], px[k + 1], pz[k + 1], cum[k], cum[k + 1] - cum[k], id);
            int x0 = (int) Math.floor((Math.min(p.ax, p.bx) - pad) / CELL), x1 = (int) Math.floor((Math.max(p.ax, p.bx) + pad) / CELL);
            int z0 = (int) Math.floor((Math.min(p.az, p.bz) - pad) / CELL), z1 = (int) Math.floor((Math.max(p.az, p.bz) + pad) / CELL);
            for (int cx = x0; cx <= x1; cx++) for (int cz = z0; cz <= z1; cz++) GRID.computeIfAbsent(key(cx, cz), q -> new ArrayList<>()).add(p);
        }
    }

    // ------------------------------------------------------------------ 위치 찾기
    /** 가장 가까운 고속도로: 옆 거리(부호), 누적 거리, 진행 방향, 길 번호 */
    public static final class Hit { public double s, t, dx, dz; public int edge; }
    static final ThreadLocal<Hit> HIT = ThreadLocal.withInitial(Hit::new);

    /** 이 열에 걸친 고속도로 전부 (길마다 가장 가까운 조각, 최대 3개) */
    static final ThreadLocal<Hit[]> HITS = ThreadLocal.withInitial(() -> new Hit[]{new Hit(), new Hit(), new Hit()});
    static int nearAll(int x, int z, Hit[] out) {
        List<Piece> l = GRID.get(key(Math.floorDiv(x, CELL), Math.floorDiv(z, CELL)));
        if (l == null) return 0;
        int n = 0;
        for (Piece p : l) {
            double dx = p.bx - p.ax, dz = p.bz - p.az, L2 = dx * dx + dz * dz;
            double f = Math.max(0, Math.min(1, ((x + 0.5 - p.ax) * dx + (z + 0.5 - p.az) * dz) / L2));
            double ex = x + 0.5 - (p.ax + f * dx), ez = z + 0.5 - (p.az + f * dz), d = Math.hypot(ex, ez);
            if (d > ROAD + SLOPE) continue;
            int slot = -1;
            for (int k = 0; k < n; k++) if (out[k].edge == p.edge) { slot = k; break; }
            if (slot >= 0 && Math.abs(out[slot].s) <= d) continue;
            if (slot < 0) { if (n == out.length) continue; slot = n++; }
            Hit h = out[slot];
            h.s = Math.signum(dx * ez - dz * ex) * d; h.t = p.t0 + f * p.len; h.edge = p.edge; h.dx = dx / p.len; h.dz = dz / p.len;
        }
        return n;
    }

    public static Hit near(int x, int z) {
        List<Piece> l = GRID.get(key(Math.floorDiv(x, CELL), Math.floorDiv(z, CELL)));
        if (l == null) return null;
        double best = 1e18; Piece bp = null; double bt = 0, bs = 0;
        for (Piece p : l) {
            double dx = p.bx - p.ax, dz = p.bz - p.az, L2 = dx * dx + dz * dz;
            double f = Math.max(0, Math.min(1, ((x + 0.5 - p.ax) * dx + (z + 0.5 - p.az) * dz) / L2));
            double ex = x + 0.5 - (p.ax + f * dx), ez = z + 0.5 - (p.az + f * dz), d = Math.hypot(ex, ez);
            if (d < best) { best = d; bp = p; bt = p.t0 + f * p.len; bs = Math.signum(dx * ez - dz * ex) * d; }
        }
        if (bp == null || best > ROAD + SLOPE) return null;
        Hit h = HIT.get();
        h.s = bs; h.t = bt; h.edge = bp.edge; h.dx = (bp.bx - bp.ax) / bp.len; h.dz = (bp.bz - bp.az) / bp.len;
        return h;
    }

    /** 길 위 누적 거리 t 의 점 [x, z, 방향x, 방향z] */
    static double[] point(Edge e, double t) {
        int lo = 0, hi = e.cum.length - 1;
        t = Math.max(0, Math.min(e.cum[hi], t));
        while (hi - lo > 1) { int m = (lo + hi) >>> 1; if (e.cum[m] <= t) lo = m; else hi = m; }
        double seg = e.cum[hi] - e.cum[lo], f = seg > 0 ? (t - e.cum[lo]) / seg : 0;
        double dx = e.px[hi] - e.px[lo], dz = e.pz[hi] - e.pz[lo], L = Math.max(1e-6, Math.hypot(dx, dz));
        return new double[]{e.px[lo] + dx * f, e.pz[lo] + dz * f, dx / L, dz / L};
    }

    // ------------------------------------------------------------------ 노면 높이
    /** [지면 또는 도시 높이, 꼭 넘어야 할 높이(물 위 다리)] */
    static int[] raw(int edge, int i) {
        return RAW.computeIfAbsent(key(edge, i), k -> {
            Edge e = EDGES.get(edge);
            double[] p = point(e, i * (double) STEP);
            int x = (int) p[0], z = (int) p[1];
            Places.City c = Places.settlement(x, z);
            if (c != null && TownGen.urban(c, x, z) > 0.3) return new int[]{com.example.encroach.world.city.Fit.hi(c, x, z), Integer.MIN_VALUE};   // v4: 도시 높이 장
            Continent.Info in = Continent.info(x, z, new Continent.Info());
            if (in.water != Integer.MIN_VALUE && in.ground < in.water) return new int[]{in.water + 3, in.water + 6};
            return new int[]{in.ground, Integer.MIN_VALUE};
        });
    }
    static int smooth(int edge, int i) {
        return SMOOTH.computeIfAbsent(key(edge, i), k -> {
            double sum = 0, w = 0; int need = Integer.MIN_VALUE;
            for (int d = -5; d <= 5; d++) {
                int[] r = raw(edge, i + d);
                double wt = 6 - Math.abs(d);
                sum += r[0] * wt; w += wt;
                if (Math.abs(d) <= 1) need = Math.max(need, r[1]);
            }
            int v = (int) Math.round(sum / w);
            v = Math.max(v, need);
            return Math.max(Continent.SEA + 3, Math.min(300, v));
        });
    }
    /** 노면 높이 (블록 y) */
    public static int elev(int edge, double t) {
        int i = (int) Math.floor(t / STEP);
        double f = t / STEP - i;
        return (int) Math.round(smooth(edge, i) * (1 - f) + smooth(edge, i + 1) * f + lift(edge, t));
    }

    // ------------------------------------------------------------------ 터널 (v3)
    /** 산을 깊이 깎아야 하는 구간(노면 위 지형이 16칸 넘음)은 깎지 않고 터널로. [시작 t, 끝 t, 종류(0 콘크리트 갱문, 1 바위 갱문)] … */
    static final double TUN_DEPTH = 16;
    static double depth(int edge, int i) { return raw(edge, i)[0] - (smooth(edge, i) + lift(edge, i * (double) STEP)); }
    static double[] tunnels(int edge) {
        return TUNNELS.computeIfAbsent(edge, k -> {
            Edge e = EDGES.get(edge);
            int n = (int) (e.cum[e.cum.length - 1] / STEP);
            java.util.List<Double> out = new ArrayList<>();
            int i = 1;
            while (i < n) {
                if (depth(edge, i) <= TUN_DEPTH) { i++; continue; }
                int i0 = i;
                while (i < n && depth(edge, i) > TUN_DEPTH) i++;
                double d0 = depth(edge, i0 - 1), d1 = depth(edge, i0);
                double tA = (i0 - 1 + (TUN_DEPTH - d0) / Math.max(1e-6, d1 - d0)) * STEP;
                double e0 = depth(edge, i - 1), e1 = depth(edge, Math.min(n, i));
                double tB = (i - 1 + (e0 - TUN_DEPTH) / Math.max(1e-6, e0 - e1)) * STEP;
                if (tB - tA >= 48 && tA > 400 && tB < e.cum[e.cum.length - 1] - 400) {
                    out.add(Math.floor(tA)); out.add(Math.floor(tB)); out.add((double) ((Noise.hash(edge, i0, 5, 971) & 7) < 3 ? 1 : 0));
                }
            }
            double[] r = new double[out.size()];
            for (int q = 0; q < r.length; q++) r[q] = out.get(q);
            return r;
        });
    }
    static int tunnelNear(int edge, double t) {
        double[] tu = tunnels(edge);
        for (int q = 0; q < tu.length; q += 3) if (t >= tu[q] + 1 && t <= tu[q + 1] - 1) return q;
        return -1;
    }
    /** t 가 터널 안이면 그 터널 번호(배열 시작 index), 아니면 -1 */
    static int tunnelAt(int edge, double t) {
        double[] tu = tunnels(edge);
        for (int q = 0; q < tu.length; q += 3) if (t >= tu[q] - 0.5 && t <= tu[q + 1] + 0.5) return q;
        return -1;
    }
    public static int tunnelCount() { int n = 0; for (Edge e : EDGES) n += tunnels(e.id).length / 3; return n; }

    /** 터널 한 열: 아치형 굴(폭 21, 높이 7~8) + 라이닝 + 조명, 땅이 얕으면 위가 드러난 박스(지상 터널), 입구엔 갱문 */
    static int tunnelColumn(int x, int z, short[] col, int g, Hit h, Edge e, int R, int q) {
        double[] tu = tunnels(e.id);
        boolean rock = tu[q + 2] > 0.5;
        double a = Math.abs(h.s);
        int top = R + 7 - (a > 6 ? (int) Math.round((a - 6) * 0.75) : 0);              // 안쪽 천장 높이 (아치 느낌)
        short lin = rock ? STONE : B_LINING;
        boolean atA0 = h.t - tu[q] < 2, atB0 = tu[q + 1] - h.t < 2;
        if (!rock && (atA0 || atB0) && a > ROAD + 1.5 && a <= ROAD + 6) {                   // v4: 갱문 머릿벽 날개 (굴 양옆으로 넓게)
            for (int y = R - 1; y <= R + 13; y++) set(col, y, y == R + 13 ? B_GRANITE_DARK : B_PRECAST_LIGHT);
            return Math.max(g, R + 13);
        }
        if (a <= ROAD - 0.5) {
            set(col, R - 1, CONC_G);
            set(col, R, surface(x, z, h, a));
            for (int y = R + 1; y <= top; y++) set(col, y, AIR);
            if (a > 9.0) set(col, R + 1, rock ? STONE_SLAB : CONC_LG);                     // 보도 턱
            set(col, top + 1, lin);
            if (!rock && a < 0.75 && Math.floorMod((int) h.t, 12) == 0) set(col, top + 1, Noise.rnd(x, top, z, 972) < 0.8 ? SEA_LANTERN : lin);
            if (rock && a < 0.75 && Math.floorMod((int) h.t, 40) == 0) set(col, top, LANTERN_HANG);
            if (g < top + 2) {                                                              // 얕은 땅: 콘크리트 박스 지붕이 드러남
                set(col, top + 1, rock ? STONE : B_CONCRETE_BOARD);
                for (int y = top + 2; y <= Math.max(g, top + 1); y++) set(col, y, rock ? STONE : B_CONCRETE_BOARD);
            }
        } else if (a <= ROAD + 1.5) {                                                       // 옆벽
            for (int y = R - 1; y <= Math.max(top + 1, Math.min(g, R + 9)); y++) set(col, y, lin);
            if (!rock && Math.floorMod((int) h.t, 24) == 12 && a <= ROAD + 0.5) set(col, R + 4, SEA_LANTERN);
        } else return g;
        // 갱문 (콘크리트): 입구 쪽 두 칸에 머릿벽 + 'TUNNEL' 글자판
        boolean atA = h.t - tu[q] < 2, atB = tu[q + 1] - h.t < 2;
        if (!rock && (atA || atB) && a <= ROAD + 4) {
            for (int y = top + 1; y <= R + 13; y++) set(col, y, y == R + 13 ? B_GRANITE_DARK : y == top + 1 && a <= ROAD - 0.5 ? B_GRANITE_DARK : B_PRECAST_LIGHT);
            if (a > ROAD - 0.5) for (int y = R - 1; y <= R + 13; y++) set(col, y, y == R + 13 ? B_GRANITE_DARK : B_PRECAST_LIGHT);
        }
        if (!rock) portalSign(x, z, e, tu[q], tu[q + 1], R, col);
        return Math.max(g, R);
    }
    /** 터널 입구 앞 30칸: 깎인 비탈 대신 옹벽(입구로 갈수록 높아짐) + 그 위로 비탈. 해당 없으면 MIN_VALUE */
    static final double APPROACH = 30;
    static int approachWall(int x, int z, short[] col, int g, Hit h, Edge e, int R, double a) {
        if (R >= g || a > ROAD + SLOPE) return Integer.MIN_VALUE;
        double[] tu = tunnels(e.id);
        double dd = -1; int q = -1;
        for (int k = 0; k < tu.length; k += 3) {
            if (h.t < tu[k] && h.t > tu[k] - APPROACH) { dd = tu[k] - h.t; q = k; break; }
            if (h.t > tu[k + 1] && h.t < tu[k + 1] + APPROACH) { dd = h.t - tu[k + 1]; q = k; break; }
        }
        if (q < 0) return Integer.MIN_VALUE;
        boolean rock = tu[q + 2] > 0.5;
        int wallTop = R + (int) Math.round(1 + 12 * (1 - dd / APPROACH));
        if (a <= ROAD + 2) {
            int topW = Math.min(g, wallTop);
            for (int y = R - 1; y <= topW; y++) set(col, y, rock ? STONE : B_PRECAST_LIGHT);
            if (!rock && topW == wallTop) set(col, topW, B_GRANITE_DARK);
            for (int y = topW + 1; y <= wallTop; y++) set(col, y, AIR);
            return Math.max(topW, Math.min(g, topW));
        }
        int t2 = (int) Math.round(wallTop + (a - ROAD - 2) * 1.3);                         // 옹벽 위 비탈
        if (t2 < g) {
            for (int y = t2 + 1; y <= g + 1; y++) set(col, y, AIR);
            set(col, t2, GRASS);
            return t2;
        }
        return g;
    }
    /** 갱문 글자판: 입구 바로 바깥 칸, 굴 위 (R+9), 바깥을 봄 */
    static void portalSign(int x, int z, Edge e, double tA, double tB, int R, short[] col) {
        for (int end = 0; end < 2; end++) {
            double tt = end == 0 ? tA - 1 : tB + 1;
            double[] p = point(e, tt);
            double ox = end == 0 ? -p[2] : p[2], oz = end == 0 ? -p[3] : p[3];        // 바깥 방향
            int f = Math.abs(ox) > Math.abs(oz) ? (ox > 0 ? 1 : 3) : (oz > 0 ? 2 : 0);
            int[] off = Obj.off(f, 1, 0);
            int cx = (int) Math.floor(p[0]), cz = (int) Math.floor(p[1]);
            int gx = cx - off[0], gz = cz - off[1];
            if (Obj.covers(Obj.TUNNEL_SIGN, f, gx, gz, x, z)) Obj.put(col, MIN_Y, Obj.TUNNEL_SIGN, f, gx, elev(e.id, end == 0 ? tA : tB) + 9, gz, x, z);
        }
    }

    // ------------------------------------------------------------------ v4 4단계: 도시 연결로
    /**
     * 고속도로 끝 하나 → 도시 관문(대로 끝 교차로). 관문에서 바깥으로 곧게 STUB 칸, 그다음 고속도로 선에 접선으로 붙는 곡선.
     * 높이는 관문 노면 → 고속도로 노면으로 부드럽게 (경사 ≤ 약 5%). 연결로가 붙는 지점(tCut)보다 도시 쪽 고속도로는 깔지 않음.
     */
    public static final class Link {
        int edge, end; double tCut, half;
        public double[] px, pz, cum, y;
        public int x0, z0, x1, z1, gy;
    }
    static final Link NO_LINK = new Link();
    static final ConcurrentHashMap<Integer, Link> LINKS = new ConcurrentHashMap<>();
    static final double STUB = 18, LINK_PAD = ROAD + SLOPE + 2;

    static Link link(int edge, int end) {
        Link L = LINKS.computeIfAbsent(edge * 2 + end, k -> { try { Link r = makeLink(edge, end); return r == null ? NO_LINK : r; } catch (Throwable ex) { return NO_LINK; } });
        return L == NO_LINK ? null : L;
    }
    /** 이 고속도로 지점이 도시 쪽 끝 가까이면 그 끝의 연결로 */
    static Link linkFor(int edge, double t) {
        Edge e = EDGES.get(edge);
        double len = e.cum[e.cum.length - 1];
        if (t < 9000) return link(edge, 0);
        if (t > len - 9000) return link(edge, 1);
        return null;
    }
    static Link makeLink(int edge, int end) {
        Edge e = EDGES.get(edge);
        Places.City c = CS.get(end == 0 ? e.a : e.b);
        double len = e.cum[e.cum.length - 1];
        int n = e.px.length - 1;
        double ox = end == 0 ? e.px[1] - e.px[0] : e.px[n - 1] - e.px[n], oz = end == 0 ? e.pz[1] - e.pz[0] : e.pz[n - 1] - e.pz[n];
        double ol = Math.hypot(ox, oz); ox /= ol; oz /= ol;
        double[] gw = TownGen.gateway(c, ox, oz);
        if (gw == null) return null;
        int gy = (int) Math.floor(gw[5] / 2.0);
        double sx = gw[0] + gw[2] * STUB, sz = gw[1] + gw[3] * STUB;
        double gr = Math.hypot(sx - c.x, sz - c.z);
        // 고속도로에 붙는 점: 관문보다 충분히 바깥 + 높이 차에 맞는 길이, 도시 범위(반지름 + 560) 안
        double T = 0, px = 0, pz = 0, tAbs = 0; int py = 0;
        for (T = 0; T < 9000; T += 8) {
            tAbs = end == 0 ? T : len - T;
            double[] p = point(e, tAbs);
            px = p[0]; pz = p[1];
            double dc = Math.hypot(px - c.x, pz - c.z);
            if (dc > c.radius + 560) break;
            py = elev(edge, tAbs);
            double need = Math.max(220, 20 * Math.abs(py - gy));
            if (dc > gr + 120 && Math.hypot(px - sx, pz - sz) >= need && TownGen.urban(c, (int) px, (int) pz) < 0.5) break;
        }
        py = elev(edge, tAbs);
        double[] dir = point(e, tAbs);                                       // 진행 방향 (t 증가 쪽)
        double dx = end == 0 ? -dir[2] : dir[2], dz = end == 0 ? -dir[3] : dir[3];   // 도시 쪽으로 들어오는 방향
        Link r = curve(gw, px, pz, dx, dz, py, 0.42);
        r.edge = edge; r.end = end; r.tCut = tAbs;
        return r;
    }

    /**
     * 관문 gw(TownGen.gateway) → 점 (px, pz) 곡선 길. (dx, dz) = 그 점에서 도시 쪽으로 향하는 방향(접선), py = 그 점 노면 높이.
     * 높이는 땅을 따라가되 양 끝에 맞추고 경사 ≤ 5.5%.
     */
    public static Link curve(double[] gw, double px, double pz, double dx, double dz, int py, double kf) {
        Link L = new Link(); L.edge = -1; L.end = -1; L.half = ROAD;
        L.gy = (int) Math.floor(gw[5] / 2.0);
        double gx = gw[0], gz = gw[1], ux = gw[2], uz = gw[3];
        double sx = gx + ux * STUB, sz = gz + uz * STUB;
        double D = Math.hypot(px - sx, pz - sz), k = D * kf;
        // 꺾은선: 관문 → 곧은 토막 → 3차 곡선 (관문 쪽 접선 = 바깥 방향, 고속도로 쪽 접선 = 고속도로)
        int N = 2 + Math.max(8, (int) (D / 12));
        L.px = new double[N]; L.pz = new double[N]; L.cum = new double[N]; L.y = new double[N];
        L.px[0] = gx; L.pz[0] = gz;
        for (int i = 1; i < N; i++) {
            double t = (i - 1) / (double) (N - 2), a = 1 - t;
            double b0 = a * a * a, b1 = 3 * a * a * t, b2 = 3 * a * t * t, b3 = t * t * t;
            L.px[i] = b0 * sx + b1 * (sx + ux * k) + b2 * (px + dx * k) + b3 * px;
            L.pz[i] = b0 * sz + b1 * (sz + uz * k) + b2 * (pz + dz * k) + b3 * pz;
            L.cum[i] = L.cum[i - 1] + Math.hypot(L.px[i] - L.px[i - 1], L.pz[i] - L.pz[i - 1]);
        }
        L.y = profile(L.px, L.pz, L.cum, L.gy, py, 0.055, STUB + 24);
        double mnx = 1e18, mnz = 1e18, mxx = -1e18, mxz = -1e18;
        for (int i = 0; i < N; i++) { mnx = Math.min(mnx, L.px[i]); mxx = Math.max(mxx, L.px[i]); mnz = Math.min(mnz, L.pz[i]); mxz = Math.max(mxz, L.pz[i]); }
        L.x0 = (int) Math.floor(mnx - LINK_PAD); L.x1 = (int) Math.ceil(mxx + LINK_PAD); L.z0 = (int) Math.floor(mnz - LINK_PAD); L.z1 = (int) Math.ceil(mxz + LINK_PAD);
        return L;
    }
    /**
     * 땅을 따라가는 노면 높이 (꼭짓점마다): 지면(물 위는 수면 + 4) → 흐림(시그마 ≈ 48칸) → 양 끝 pin 칸 안은 끝 높이로 → 경사 ≤ s.
     * 양 끝 높이는 그대로 (끝에서 경사 원뿔 안으로 자름 → 위·아래 봉투 가운데)
     */
    public static double[] profile(double[] px, double[] pz, double[] cum, double y0, double y1, double s, double pin) {
        int n = px.length;
        double[] raw = new double[n], y = new double[n];
        Continent.Info in = new Continent.Info();
        for (int i = 0; i < n; i++) {
            Continent.info((int) Math.floor(px[i]), (int) Math.floor(pz[i]), in);
            raw[i] = in.water != Integer.MIN_VALUE && in.ground < in.water ? in.water + 4 : in.ground;
        }
        double tot = cum[n - 1], sig = 48;
        for (int i = 0; i < n; i++) {
            double sum = 0, w = 0;
            for (int j = 0; j < n; j++) { double d = cum[j] - cum[i]; if (Math.abs(d) > sig * 2.5) continue; double wt = Math.exp(-d * d / (2 * sig * sig)); sum += raw[j] * wt; w += wt; }
            double v = sum / w;
            double a = Math.min(1, cum[i] / Math.max(1, pin)), b = Math.min(1, (tot - cum[i]) / Math.max(1, pin));
            a = a * a * (3 - 2 * a); b = b * b * (3 - 2 * b);
            v = v * a + y0 * (1 - a);
            v = v * b + y1 * (1 - b);
            double d0 = cum[i], d1 = tot - cum[i];
            double lo = Math.max(y0 - s * d0, y1 - s * d1), hi = Math.min(y0 + s * d0, y1 + s * d1);
            if (lo > hi) { double f = cum[i] / Math.max(1, tot); lo = hi = y0 + (y1 - y0) * f; }
            y[i] = Math.max(lo, Math.min(hi, v));
        }
        double[] U = y.clone(), Lw = y.clone();
        for (int it = 0; it < 2; it++) {
            for (int i = 1; i < n; i++) { double d = s * (cum[i] - cum[i - 1]); U[i] = Math.min(U[i], U[i - 1] + d); Lw[i] = Math.max(Lw[i], Lw[i - 1] - d); }
            for (int i = n - 2; i >= 0; i--) { double d = s * (cum[i + 1] - cum[i]); U[i] = Math.min(U[i], U[i + 1] + d); Lw[i] = Math.max(Lw[i], Lw[i + 1] - d); }
        }
        for (int i = 0; i < n; i++) y[i] = (U[i] + Lw[i]) * 0.5;
        y[0] = y0; y[n - 1] = y1;
        return y;
    }

    static void swap(Hit[] a, int i, int j) { Hit t = a[i]; a[i] = a[j]; a[j] = t; }
    static final ThreadLocal<Hit> LHIT = ThreadLocal.withInitial(Hit::new);

    /** 도시 둘레 열: 이 도시 연결로들을 깜 (고속도로보다 먼저 — 고속도로와 만나는 끝은 같은 높이) */
    static int linkColumn(Places.City c, int x, int z, short[] col, int g, Continent.Info in, Hit[] hs, int n) {
        List<Integer> ends = CITY_ENDS.get(c.id);
        int ret = g;
        if (ends != null) for (int ee : ends) ret = linkCarve(link(ee >> 1, ee & 1), x, z, col, ret, in);
        ret = linkCarve(com.example.encroach.world.city.Airport.roadLink(c), x, z, col, ret, in);     // 공항 진입로
        ret = linkCarve(com.example.encroach.world.city.IndustrialPark.roadLink(c), x, z, col, ret, in);   // 산업단지 진입로 (요구 #185)
        return ret;
    }
    /** 연결로 하나를 이 열에 (걸치지 않으면 그대로) */
    public static int linkCarve(Link L, int x, int z, short[] col, int g, Continent.Info in) {
        int ret = g;
        {
            if (L == null || x < L.x0 || x > L.x1 || z < L.z0 || z > L.z1) return g;
            // 가장 가까운 토막
            double best = 1e18, bs = 0, bt = 0, bdx = 0, bdz = 0, by = 0;
            for (int i = 0; i + 1 < L.px.length; i++) {
                double ax = L.px[i], az = L.pz[i], dx = L.px[i + 1] - ax, dz = L.pz[i + 1] - az, L2 = dx * dx + dz * dz;
                if (L2 < 1e-9) continue;
                double f = Math.max(0, Math.min(1, ((x + 0.5 - ax) * dx + (z + 0.5 - az) * dz) / L2));
                double ex = x + 0.5 - (ax + f * dx), ez = z + 0.5 - (az + f * dz), d = Math.hypot(ex, ez);
                if (d < best) {
                    double ll = Math.sqrt(L2);
                    best = d; bs = Math.signum(dx * ez - dz * ex) * d; bt = L.cum[i] + f * (L.cum[i + 1] - L.cum[i]);
                    bdx = dx / ll; bdz = dz / ll; by = L.y[i] + f * (L.y[i + 1] - L.y[i]);
                }
            }
            if (best > ROAD + SLOPE) return g;
            // 관문 안쪽(도시 교차로 쪽) 반 평면은 건드리지 않음
            double back = (x + 0.5 - L.px[0]) * (L.px[1] - L.px[0]) + (z + 0.5 - L.pz[0]) * (L.pz[1] - L.pz[0]);
            if (back < 0) return g;
            Hit h = LHIT.get();
            h.s = bs; h.t = bt; h.dx = bdx; h.dz = bdz; h.edge = L.edge;
            ret = linkOne(x, z, col, ret, in, h, L, (int) Math.round(by));
        }
        return ret;
    }
    /** 연결로 한 열 (고속도로 단면 그대로, 관문 앞은 가드레일 트임, 높은 곳은 교각 다리) */
    static int linkOne(int x, int z, short[] col, int g, Continent.Info in, Hit h, Link L, int R) {
        double a = Math.abs(h.s);
        boolean water = in.water != Integer.MIN_VALUE && in.ground < in.water;
        int top = water ? in.water : g;
        boolean deck = water || R - g > 5;
        boolean gateArea = h.t < STUB + 6;
        int ret = g;
        if (a <= ROAD) {
            if (deck) {
                set(col, R - 1, CONC_G);
                boolean pierRow = Math.floorMod((int) h.t, 36) < 2;
                if (pierRow && a > 3.5 && a < 7.5) for (int y = Math.min(g, in.ground) + 1; y <= R - 2; y++) set(col, y, CONC_LG);
                if (a > 9.5) set(col, R - 1, CONC_LG);
            } else if (R >= g) {
                for (int y = g + 1; y < R; y++) set(col, y, y < R - 2 ? STONE : GRAVEL);
            }
            for (int y = R + 1; y <= Math.max(top, R) + 12; y++) set(col, y, AIR);
            short sf = surface(x, z, h, a);
            if (gateArea && a > 9.5) sf = ASPHALT;                                         // 대로 폭에 맞춰 넓힘
            set(col, R, sf);
            if (!deck) set(col, R - 1, GRAVEL);
            if (a > 9.5 && !gateArea) { if (deck) set(col, R + 1, CONC_LG); else if (railLine(a, 10.0, h.dx, h.dz)) set(col, R + 1, GUARD_BEAM); }
            else if (a < 0.75 && !gateArea) set(col, R + 1, deck ? CONC_LG : STONE_SLAB);
            ret = Math.max(ret, R);
        } else if (!deck) {
            double d = a - ROAD;
            if (R > g) {
                int t2 = (int) Math.round(R - d);
                if (t2 > g) { for (int y = g; y < t2; y++) set(col, y, DIRT); set(col, t2, GRASS); ret = t2; }
            } else if (R < g) {
                int t2 = (int) Math.round(R + d * 1.3);
                if (t2 < g) {
                    for (int y = t2 + 1; y <= g + 1; y++) set(col, y, AIR);
                    set(col, t2, g - R > 14 && d > 4 ? STONE : GRASS);
                    ret = t2;
                }
            }
        }
        return ret;
    }

    // ------------------------------------------------------------------ 열 깎기·쌓기
    static void set(short[] col, int y, short b) { if (y >= MIN_Y && y < MIN_Y + HEIGHT) col[y - MIN_Y] = b; }
    static short get(short[] col, int y) { return y >= MIN_Y && y < MIN_Y + HEIGHT ? col[y - MIN_Y] : AIR; }

    /** 자연 지형 열 위에 고속도로를 놓음. 반환: 새 지표 높이 */
    public static int carve(int x, int z, short[] col, int g, Continent.Info in) {
        return TownRoads.carve(x, z, col, carve0(x, z, col, g, in), in);              // v4 4단계: 읍 지방도는 고속도로 뒤에 (육교가 지워지지 않게)
    }
    static int carve0(int x, int z, short[] col, int g, Continent.Info in) {
        if (!RGRID.isEmpty() && !(in.water != Integer.MIN_VALUE && in.ground < in.water)) g = rampColumn(x, z, col, g, in);
        Hit[] hs = HITS.get();
        int n = nearAll(x, z, hs);
        Places.City c = Places.settlement(x, z);
        if (c != null && !c.town) {
            if (TownGen.urban(c, x, z) > 0.999 && TownGen.inside(c, x, z)) return g;       // 도시 안은 도시 도로가 맡음
            // v4 4단계: 연결로(고속도로 → 도시 대로 끝)에 가려지는 고속도로 끝부분은 뺌
            int m = 0;
            for (int k = 0; k < n; k++) {
                Hit h = hs[k];
                Link L = linkFor(h.edge, h.t);
                boolean cut = L != null ? (L.end == 0 ? h.t < L.tCut : h.t > L.tCut) : TownGen.urban(c, x, z) > 0.6;
                if (!cut) { if (m != k) swap(hs, m, k); m++; }
            }
            n = m;
            g = linkColumn(c, x, z, col, g, in, hs, n);
        }
        if (n == 0) return g;
        int[] R = new int[n];
        for (int k = 0; k < n; k++) R[k] = elev(hs[k].edge, hs[k].t);
        // 낮은 길부터 (겹치면 위 길은 고가도로)
        Integer[] ord = new Integer[n];
        for (int k = 0; k < n; k++) ord[k] = k;
        java.util.Arrays.sort(ord, (p, q) -> Integer.compare(R[p], R[q]));
        int ret = g, lowerRoad = Integer.MIN_VALUE;
        for (int oi = 0; oi < n; oi++) {
            int k = ord[oi];
            Hit h = hs[k];
            Edge e = EDGES.get(h.edge);
            if (h.t < 0 || h.t > e.cum[e.cum.length - 1]) continue;
            boolean over = lowerRoad != Integer.MIN_VALUE && R[k] > lowerRoad + 3;
            ret = carveOne(x, z, col, oi == 0 ? g : ret, in, h, e, R[k], over, lowerRoad);
            if (Math.abs(h.s) <= ROAD) lowerRoad = Math.max(lowerRoad, R[k]);
        }
        return ret;
    }

    /** 고속도로 하나 (over = 아래에 다른 길이 지나는 고가도로 구간: 아래를 메우지 않고 교각만) */
    static int carveOne(int x, int z, short[] col, int g, Continent.Info in, Hit h, Edge e, int R, boolean over, int lowerRoad) {
        double a = Math.abs(h.s);
        boolean water = in.water != Integer.MIN_VALUE && in.ground < in.water;
        int tq = water || over ? -1 : tunnelAt(e.id, h.t);
        if (tq >= 0) return tunnelColumn(x, z, col, g, h, e, R, tq);
        int top = water ? in.water : g;
        boolean deck = water || over || R - g > 5;
        int ret = g;
        if (a <= ROAD) {
            if (deck) {
                set(col, R - 1, CONC_G);
                // 교각 (참고: 바다 위 긴 다리): 40칸마다 두 기둥 + 머리 보, 물속은 넓은 기초
                boolean pierRow = Math.floorMod((int) h.t, 40) < 2 && !(over && lowerRoad != Integer.MIN_VALUE);
                if (pierRow && a <= 10) set(col, R - 2, CONC_LG);
                if (pierRow && a > 3.5 && a < 7.5) {
                    int bottom = Math.min(g, in.ground) + 1;
                    for (int y = bottom; y <= R - 3; y++) set(col, y, water && y <= in.water - 1 && (a < 4.5 || a > 6.5) ? STONE : CONC_LG);
                }
                if (water && Math.floorMod((int) h.t, 40) == 2 && a > 3.5 && a < 7.5) for (int y = in.ground + 1; y <= in.water - 1; y++) set(col, y, STONE);
                if (a > 9.5) set(col, R - 1, CONC_LG);
            } else if (R >= g) {
                for (int y = g + 1; y < R; y++) set(col, y, y < R - 2 ? STONE : GRAVEL);
            }
            for (int y = R + 1; y <= Math.max(top, R) + 12; y++) set(col, y, AIR);     // 절토: 위를 비움
            set(col, R, surface(x, z, h, a));
            if (!deck) set(col, R - 1, GRAVEL);
            if (a > 9.5 && !rampGap(x, z) && !TownRoads.gap(x, z)) { if (deck) set(col, R + 1, CONC_LG); else if (railLine(a, 10.0, h.dx, h.dz)) set(col, R + 1, GUARD_BEAM); }   // 다리 위는 콘크리트 난간, 땅 위는 W빔 가드레일 한 줄 (램프·지방도 합류부는 트임)
            else if (a < 0.75) set(col, R + 1, deck ? CONC_LG : STONE_SLAB);
            else if (get(col, R) == GRASS || get(col, R) == MOSS) { if (Noise.rnd(x, R, z, 961) < 0.5) set(col, R + 1, SHORT_GRASS); }
            ret = Math.max(R, over ? g : R);
            vehicles(x, z, h, e, col);
        } else if (!deck && tunnelNear(e.id, h.t) < 0 && approachWall(x, z, col, g, h, e, R, a) != Integer.MIN_VALUE) {
            ret = approachWall(x, z, col, g, h, e, R, a);
        } else if (!deck && tunnelNear(e.id, h.t) < 0) {
            double d = a - ROAD;
            if (R > g) {                                                     // 성토 비탈
                int t2 = (int) Math.round(R - d);
                if (t2 > g) { for (int y = g; y < t2; y++) set(col, y, DIRT); set(col, t2, GRASS); ret = t2; }
            } else if (R < g) {                                              // 절토 비탈
                int t2 = (int) Math.round(R + d * 1.3);
                if (t2 < g) {
                    for (int y = t2 + 1; y <= g + 1; y++) set(col, y, AIR);
                    set(col, t2, g - R > 14 && d > 4 ? STONE : GRASS);
                    ret = t2;
                }
            }
        }
        signs(x, z, h, e, R, col);
        return ret;
    }

    /**
     * 노면의 갈라진 틈: 가늘게 이어진 금(짙은 회색)과 드문 작은 패임(자갈).
     * 예전엔 틈을 풀·이끼·흙 덩어리로 채웠더니 노면에 구멍이 난 것처럼 보이고, 그 위에 바닐라 나무·풀이 자라 길 위에 나무가 섰음 → 심을 수 있는 블록은 쓰지 않음
     */
    public static short crack(int x, int z, double seed) {
        double n = Noise.value3(x / 9.0, seed, z / 9.0) + 0.08 * Noise.simplex(x / 3.0, z / 3.0);
        if (Math.abs(n - 0.5) < 0.012 && Noise.rnd(x, 3, z, 969) < 0.7) return DEEPSLATE;
        if (Noise.rnd(x, 4, z, 970) < 0.0015) return GRAVEL;
        return AIR;
    }
    /** 노면: 아스팔트 + 차선 + 가는 금 */
    static short surface(int x, int z, Hit h, double a) {
        short k = crack(x, z, h.edge * 0.37);
        if (k != AIR) return k;
        if (a > 9.5) return CONC_LG;                                         // 갓길 끝
        if (a < 0.75) return CONC_LG;                                        // 분리대 바닥
        if (Math.abs(a - 1.6) < 0.5) return LINE_Y;
        if (Math.abs(a - 9.0) < 0.5) return LINE_W;
        if (Math.abs(a - 5.3) < 0.5 && Math.floorMod((int) h.t, 14) < 6) return LINE_W;
        return ASPHALT;
    }

    // ------------------------------------------------------------------ 버려진 차
    static final int CAR_STEP = 60;
    static void vehicles(int x, int z, Hit h, Edge e, short[] col) {
        int k0 = (int) Math.floor((h.t - 14) / CAR_STEP), k1 = (int) Math.floor((h.t + 14) / CAR_STEP);
        for (int k = k0; k <= k1; k++) {
            if (Noise.rnd(e.id, k, 5, 964) > 0.24) continue;
            double tk = k * CAR_STEP + 20 * Noise.rnd(e.id, k, 6, 965);
            double[] p = point(e, tk);
            boolean right = Noise.rnd(e.id, k, 7, 966) < 0.5;
            double lat = (right ? 1 : -1) * (Noise.rnd(e.id, k, 8, 967) < 0.5 ? 3.4 : 7.2);
            double cx = p[0] - p[3] * lat, cz = p[1] + p[2] * lat;               // 옆으로 (법선 = (-dz, dx) 의 반대 부호와 near() 의 부호 맞춤)
            double fx = right ? p[2] : -p[2], fz = right ? p[3] : -p[3];
            int f = Math.abs(fx) > Math.abs(fz) ? (fx > 0 ? 1 : 3) : (fz > 0 ? 2 : 0);
            double r = Noise.rnd(e.id, k, 9, 968);
            Obj.Kind o = r < 0.08 ? Obj.BUS : r < 0.14 ? Obj.AMBULANCE : r < 0.19 ? Obj.POLICE_CAR : Obj.SEDAN;
            int[] off = Obj.off(f, o.w() / 2, o.d() / 2);
            int ox = (int) Math.floor(cx) - off[0], oz = (int) Math.floor(cz) - off[1];
            if (!Obj.covers(o, f, ox, oz, x, z)) continue;
            // 차 칸이 모두 길 안(가드레일 안쪽)이어야 함 — 비스듬한 길에서 잘린 차가 생기지 않게
            boolean inside = true;
            for (int i = 0; i < o.w() && inside; i++) for (int kk = 0; kk < o.d() && inside; kk++) {
                int[] q = Obj.off(f, i, kk);
                double dx = ox + q[0] + 0.5 - p[0], dz = oz + q[1] + 0.5 - p[1];
                double side = -dx * p[3] + dz * p[2];                                // 길 가운데에서 옆으로 떨어진 거리(부호)
                if (Math.abs(side) > 9.0 || Math.abs(side) < 1.2) inside = false;    // 가드레일·분리대에 걸치면 안 놓음
            }
            if (!inside) continue;
            Obj.put(col, MIN_Y, o, f, ox, elev(e.id, tk) + 1, oz, x, z);
        }
    }

    // ------------------------------------------------------------------ 표지판
    static void signs(int x, int z, Hit h, Edge e, int R, short[] col) {
        int[] steps = {4000, 1600};
        for (int kind = 0; kind < 2; kind++) {
            int st = steps[kind], ph = kind == 0 ? 900 : 300;
            int k = (int) Math.round((h.t - ph) / st);
            double tk = k * st + ph;
            if (Math.abs(tk - h.t) > 6 || tk < 200 || tk > e.cum[e.cum.length - 1] - 200) continue;
            double[] p = point(e, tk);
            int Rk = elev(e.id, tk);
            if (kind == 0) {                                                 // 대피로 표지판: 오른쪽 가드레일 바깥, 다가오는 차를 봄
                double lat = 11.5;
                double sx = p[0] + p[3] * lat * -1, sz = p[1] + p[2] * lat;
                int f = Math.abs(p[2]) > Math.abs(p[3]) ? (p[2] > 0 ? 3 : 1) : (p[3] > 0 ? 0 : 2);
                int[] off = Obj.off(f, 1, 0);
                int ox = (int) Math.floor(sx) - off[0], oz = (int) Math.floor(sz) - off[1];
                if (Obj.covers(Obj.HIGHWAY_SIGN, f, ox, oz, x, z)) {
                    for (int y = Rk; y >= MIN_Y + 1 && get(col, y) == AIR; y--) set(col, y, CONC_LG);
                    Obj.put(col, MIN_Y, Obj.HIGHWAY_SIGN, f, ox, Rk + 1, oz, x, z);
                }
            } else {                                                         // 도로 번호 표지: 왼쪽
                double lat = -11.5;
                int sx = (int) Math.floor(p[0] - p[3] * lat), sz = (int) Math.floor(p[1] + p[2] * lat);
                if (sx == x && sz == z) {
                    int f = Math.abs(p[2]) > Math.abs(p[3]) ? (p[2] > 0 ? 3 : 1) : (p[3] > 0 ? 0 : 2);
                    for (int y = Rk; y >= MIN_Y + 1 && get(col, y) == AIR; y--) set(col, y, CONC_LG);
                    set(col, Rk + 1, part(ROUTE_MARKER, f, 0)); set(col, Rk + 2, part(ROUTE_MARKER, f, 1));
                }
            }
        }
    }

    /** 고속도로 개수 (테스트용) */
    public static int count() { return EDGES.size(); }
    /** v4 (아르케 제약 자리 찾기): 길 길이, 점 [x, z, 방향x, 방향z], 그 점이 터널·다리인지 */
    public static double edgeLength(int i) { Edge e = EDGES.get(i); return e.cum[e.cum.length - 1]; }
    public static double[] pointAt(int i, double t) { return point(EDGES.get(i), t); }
    public static boolean plainAt(int i, double t) {
        if (tunnelAt(i, t) >= 0) return false;
        int k = (int) Math.floor(t / STEP);
        for (int d = -2; d <= 2; d++) if (raw(i, k + d)[1] != Integer.MIN_VALUE) return false;     // 물 위 다리
        return Math.abs(lift(i, t)) < 0.5;                                                         // 고가 교차 아님
    }
    /** 이 자리에서 margin 안에 고속도로가 있는지 */
    public static boolean nearRoad(int x, int z, double margin) {
        List<Piece> l = GRID.get(key(Math.floorDiv(x, CELL), Math.floorDiv(z, CELL)));
        if (l == null) return false;
        for (Piece p : l) {
            double dx = p.bx - p.ax, dz = p.bz - p.az, L2 = dx * dx + dz * dz;
            double f = Math.max(0, Math.min(1, ((x + 0.5 - p.ax) * dx + (z + 0.5 - p.az) * dz) / L2));
            if (Math.hypot(x + 0.5 - (p.ax + f * dx), z + 0.5 - (p.az + f * dz)) < margin) return true;
        }
        return false;
    }
    public static double length() { double s = 0; for (Edge e : EDGES) s += e.cum[e.cum.length - 1]; return s; }
}
