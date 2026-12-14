package com.example.encroach.world.city;

import com.example.encroach.world.geo.Continent;
import com.example.encroach.world.geo.Highways;
import com.example.encroach.world.geo.Obj;
import com.example.encroach.world.geo.Places;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static com.example.encroach.world.city.Pal.*;

/**
 * v3 공항: 인구 300만 이상 도시마다 하나, 도시 바깥 평평한 땅(물·다른 도시·고속도로 없음)에 자동 배치.
 * 로컬 좌표 u = 활주로 방향 0..L, v = 가로 0..W.
 *   v 40..100   활주로 (콘크리트, 가장자리·가운데 줄, 양 끝 시단 줄무늬, 접지 구역 표시, 가장자리 매립등)
 *   v 150..172  유도로 (아스팔트, 노란 가운데 줄, 파란 매립등) + 활주로 연결로 3곳
 *   v 172..330  계류장 (콘크리트, 탑승구 유도선) + 여객기 (탑승구 앞, 일부는 비어 있음)
 *   v 330..372  여객 터미널 (커튼월 3층 건물, 실내까지 도시 건물 생성기 그대로)
 *   v 380..392  터미널 앞 도로 → 도시까지 진입로
 *   관제탑, 격납고 두 동(아치 지붕), 둘레 철책 (진입로 자리는 정문)
 * 지형은 공항 높이로 평평하게 (둘레 40칸은 자연 지형과 섞음).
 */
public final class Airport {
    private Airport() {}
    static final int MIN_Y = CityPlan.MIN_Y, G = CityPlan.GROUND;
    public static final int L = 1800, W = 420, BLEND = 40;

    public static final class Site {
        public final Places.City c; public int x0, z0; public boolean alongX, flipV; public int A; public boolean ok;
        Highways.Link road;
        Site(Places.City c) { this.c = c; }
        /** 세계 → 로컬 (u, v). flipV: 정문(v = W 쪽)이 도시를 보게 뒤집음 */
        int u(int x, int z) { return alongX ? x - x0 : z - z0; }
        int v(int x, int z) { int r = alongX ? z - z0 : x - x0; return flipV ? W - 1 - r : r; }
        int wx(int u, int v) { int r = flipV ? W - 1 - v : v; return alongX ? x0 + u : x0 + r; }
        int wz(int u, int v) { int r = flipV ? W - 1 - v : v; return alongX ? z0 + r : z0 + u; }
    }
    static final Map<Integer, Site> SITES = new ConcurrentHashMap<>();
    static List<Places.City> BIG;
    static synchronized List<Places.City> big() {
        if (BIG == null) { List<Places.City> l = new ArrayList<>(); for (Places.City c : Places.CITIES) if (c.pop >= 3) l.add(c); BIG = l; }
        return BIG;
    }

    static Site site(Places.City c) { return SITES.computeIfAbsent(c.id, k -> place(c)); }

    static Site place(Places.City c) {
        Site s = new Site(c);
        s.alongX = (Noise.hash(c.id, 7, 3, 2301) & 1) == 0;
        Continent.Info in = new Continent.Info();
        int[] hs = new int[2000];
        int[] dists = {c.radius + 1800, c.radius + 2600, c.radius + 3600, c.radius + 5000};
        for (int relief : new int[]{34, 80}) for (int d : dists) for (int k = 0; k < 12; k++) {
            double a = k * Math.PI / 6 + (Noise.hash(c.id, k, 1, 2302) & 7) * 0.05;
            int cx = c.x + (int) (Math.cos(a) * d), cz = c.z + (int) (Math.sin(a) * d);
            s.x0 = s.alongX ? cx - L / 2 : cx - W / 2; s.z0 = s.alongX ? cz - W / 2 : cz - L / 2;
            int n = 0, lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE; boolean ok = true;
            for (int u = -BLEND; u <= L + BLEND && ok; u += 30) for (int v = -BLEND; v <= W + BLEND && ok; v += 30) {
                int x = s.wx(u, v), z = s.wz(u, v);
                if (Places.settlement(x, z) != null || Highways.near(x, z) != null) { ok = false; break; }
                Continent.info(x, z, in);
                if (in.water != Integer.MIN_VALUE) { ok = false; break; }
                if (n < hs.length) hs[n++] = in.ground;
                lo = Math.min(lo, in.ground); hi = Math.max(hi, in.ground);
                if (hi - lo > relief) ok = false;
            }
            if (!ok) continue;
            // 정문이 도시 쪽을 보게
            s.flipV = alongXSign(s, c) < 0;
            java.util.Arrays.sort(hs, 0, n);
            s.A = Math.max(Continent.SEA + 3, hs[n / 2]);
            s.ok = true;
            // 진입로 (v4 4단계): 정문(u = L/2, v = W) → 도시 관문(대로 끝 교차로), 땅을 따라가는 왕복 4차로
            double px = s.wx(L / 2, W + 2) + 0.5, pz = s.wz(L / 2, W + 2) + 0.5;
            double ox = px - c.x, oz = pz - c.z, ol = Math.hypot(ox, oz);
            double[] gw = TownGen.gateway(c, ox / ol, oz / ol);
            if (gw != null) {
                double dvx = s.wx(L / 2, W + 3) - s.wx(L / 2, W + 2), dvz = s.wz(L / 2, W + 3) - s.wz(L / 2, W + 2);   // 공항 바깥 방향
                s.road = Highways.curve(gw, px, pz, dvx, dvz, s.A, 0.35);
            }
            return s;
        }
        return s;
    }

    /** 공항 가운데에서 도시 쪽이 v 증가 방향이면 +1 */
    static int alongXSign(Site s, Places.City c) {
        double cx = s.alongX ? s.x0 + L / 2.0 : s.x0 + W / 2.0, cz = s.alongX ? s.z0 + W / 2.0 : s.z0 + L / 2.0;
        return (s.alongX ? c.z - cz : c.x - cx) >= 0 ? 1 : -1;
    }
    /** 이 도시 공항 진입로 (도시 둘레 열에서 고속도로 쪽이 깎음) */
    public static Highways.Link roadLink(Places.City c) {
        if (c.town || c.pop < 3) return null;
        Site s = site(c);
        return s.ok ? s.road : null;
    }

    /** 이 도시에 공항이 있는지 (요구 #186 시작 지도) */
    public static boolean hasSite(Places.City c) { return !c.town && c.pop >= 3 && site(c).ok; }
    /** 공항(또는 둘레 섞임 구간·진입로)이 이 열에 걸치는지 */
    public static Site near(int x, int z) {
        for (Places.City c : big()) {
            if (Math.abs(x - c.x) > c.radius + 7500 || Math.abs(z - c.z) > c.radius + 7500) continue;
            Site s = site(c);
            if (!s.ok) continue;
            int u = s.u(x, z), v = s.v(x, z);
            if (u >= -BLEND && u < L + BLEND && v >= -BLEND && v < W + BLEND) return s;
        }
        return null;
    }
    // ------------------------------------------------------------------ 열 생성 (자연 지형 열 위에)
    static void set(short[] col, int y, short b) { CityBuild.set(col, y, b); }

    /** g = 자연 지표 높이. 반환: 새 지표 높이 */
    public static int column(int x, int z, short[] col, int g, Continent.Info nat) {
        Site s = near(x, z);
        if (s == null) return roads(x, z, col, g, nat);
        int u = s.u(x, z), v = s.v(x, z), A = s.A;
        int edge = Math.min(Math.min(u, L - 1 - u), Math.min(v, W - 1 - v));
        if (edge < 0) {
            int tgt = (int) Math.round(Noise.lerp(g, A, Noise.smooth(-BLEND, 0, edge)));
            if (tgt > g) { for (int y = g + 1; y < tgt; y++) set(col, y, y < tgt - 3 ? STONE : DIRT); }
            else if (tgt < g) for (int y = tgt + 1; y <= g + 2; y++) set(col, y, AIR);
            for (int y = tgt + 1; y <= tgt + 3; y++) if (col[y - MIN_Y] != AIR && col[y - MIN_Y] != WATER) set(col, y, AIR);
            set(col, tgt, GRASS);
            return roads(x, z, col, tgt, nat);
        }
        int tgt = A;
        // 높이 맞추기
        if (tgt > g) { for (int y = g + 1; y < tgt; y++) set(col, y, y < tgt - 3 ? STONE : DIRT); }
        else if (tgt < g) for (int y = tgt + 1; y <= g + 2; y++) set(col, y, AIR);
        for (int y = tgt + 1; y <= tgt + 3; y++) if (col[y - MIN_Y] != AIR && col[y - MIN_Y] != WATER) set(col, y, AIR);   // 풀·나무 자리 비움
        set(col, tgt, GRASS);
        set(col, A - 1, DIRT);
        // 둘레 철책 + 정문
        if (edge == 2) {
            boolean gate = v >= W - 3 && Math.abs(u - L / 2) <= 11;
            if (!gate) { for (int y = A + 1; y <= A + 3; y++) set(col, y, CHAIN_LINK); set(col, A + 4, BARBED); }   // v4 5단계: 철망 3칸 + 가시철선
            else set(col, A, ASPHALT);
            return A;
        }
        surface(s, u, v, x, z, col);
        structures(s, u, v, x, z, col);
        return A;
    }

    /** 공항 진입로 (도시 밖 열) */
    static int roads(int x, int z, short[] col, int g, Continent.Info nat) {
        for (Places.City c : big()) {
            if (Math.abs(x - c.x) > c.radius + 7500 || Math.abs(z - c.z) > c.radius + 7500) continue;
            Site s = site(c);
            if (s.ok && s.road != null) g = Highways.linkCarve(s.road, x, z, col, g, nat);
        }
        return g;
    }

    // ================================================================== v4 4단계: 공항 다시 (요구 — 현실 수준, 오리지날)
    /** 탑승구 8곳 (u), 터미널 u [TU0, TU1) × v [TV0, TV1] */
    static final int[] GATES = {500, 620, 740, 860, 980, 1100, 1220, 1340};
    static final int TU0 = 440, TU1 = 1400, TV0 = 304, TV1 = 352;
    static final int TWR_U = 1450, TWR_V = 330;
    static final int[] LINKS = {95, L / 2, L - 110};
    static final short[] LIVERY = {CONC_BLUE, CONC_RED, CONC_GREEN, CONC_ORANGE, CONC_CYAN};
    static final Obj.Kind[] GATE_SIGN = {Obj.GATE_SIGN_A1, Obj.GATE_SIGN_A2, Obj.GATE_SIGN_A3, Obj.GATE_SIGN_A4, Obj.GATE_SIGN_A5, Obj.GATE_SIGN_A6, Obj.GATE_SIGN_A7, Obj.GATE_SIGN_A8};

    static boolean docked(Site s, int gi) { return Noise.rnd(s.c.id, gi, 3, 2311) < 0.72; }
    static int livery(Site s, int k) { return (Noise.hash(s.c.id, k, 5, 2312) & 0x7fffffff) % LIVERY.length; }
    static boolean wreck(Site s) { return Noise.rnd(s.c.id, 0, 9, 2313) < 0.65; }

    // ------------------------------------------------------------------ 방향 (로컬 → 세계)
    /** 로컬 방향 ld (0 +u, 1 +v, 2 -u, 3 -v) → 세계 방향 번호 (0 북 -z, 1 동 +x, 2 남 +z, 3 서 -x) */
    static int wf(Site s, int ld) {
        int dx, dz;
        boolean pu = ld == 0 || ld == 2; int sg = ld < 2 ? 1 : -1;
        if (pu) { dx = s.alongX ? sg : 0; dz = s.alongX ? 0 : sg; }
        else { int g = s.flipV ? -sg : sg; dx = s.alongX ? 0 : g; dz = s.alongX ? g : 0; }
        return dz < 0 ? 0 : dx > 0 ? 1 : dz > 0 ? 2 : 3;
    }
    /** 로컬 사각형 [u0..u1]×[v0..v1] 에 꼭 맞게 오브젝트 (정면 = 로컬 방향 ld) */
    static void lput(Site s, Obj.Kind k, int ld, int u0, int v0, int u1, int v1, int y, short[] col, int x, int z) {
        int ax = s.wx(u0, v0), az = s.wz(u0, v0), bx = s.wx(u1, v1), bz = s.wz(u1, v1);
        Obj.putFit(col, MIN_Y, k, wf(s, ld), Math.min(ax, bx), Math.min(az, bz), Math.max(ax, bx), Math.max(az, bz), y, x, z);
    }
    static short ladder(int f) { return f == 0 ? LADDER_N : f == 1 ? LADDER_E : f == 2 ? LADDER_S : LADDER_W; }
    static short stair(int f) { return f == 0 ? QZ_STAIR_N : f == 1 ? QZ_STAIR_E : f == 2 ? QZ_STAIR_S : QZ_STAIR_W; }

    // ------------------------------------------------------------------ 바닥
    static void surface(Site s, int u, int v, int x, int z, short[] col) {
        int A = s.A;
        boolean inRun = u >= 60 && u < L - 60;
        // 활주로
        if (inRun && v >= 40 && v < 100) {
            short t = B_RUNWAY;
            int fromEnd = Math.min(u - 60, L - 61 - u);
            if (v == 41 || v == 98) t = LINE_W;                                               // 가장자리 줄
            else if ((v == 69 || v == 70) && Math.floorMod(u, 50) < 30 && fromEnd > 50) t = LINE_W;     // 가운데 줄
            else if (fromEnd >= 8 && fromEnd < 38 && v >= 46 && v < 94 && Math.abs(v - 69.5) > 3 && Math.floorMod(v - 46, 6) < 3) t = LINE_W;   // 시단 줄무늬
            else if (fromEnd >= 160 && fromEnd < 190 && ((v >= 52 && v < 58) || (v >= 82 && v < 88))) t = LINE_W;              // 접지 구역
            else if (fromEnd >= 300 && fromEnd < 315 && ((v >= 54 && v < 57) || (v >= 83 && v < 86))) t = LINE_W;
            else if (Noise.rnd(x, 5, z, 2310) < 0.012) t = GRAVEL;                                // 금 간 곳
            set(col, A, t);
            if (fromEnd == 0 && Math.floorMod(v, 3) == 0) set(col, A + 1, RUNWAY_LIGHT[0]);      // 시단 등
            return;
        }
        if (inRun && (v == 37 || v == 102) && Math.floorMod(u, 30) == 0) { set(col, A + 1, RUNWAY_LIGHT[0]); return; }
        // 진입등 (활주로 끝 바깥, 가운데 줄 + 가로대)
        int ap = u < 60 ? 60 - u : u >= L - 60 ? u - (L - 61) : -1;
        if (ap > 2 && ap < 58) {
            boolean center = (v == 69 || v == 70) && ap % 6 == 0;
            boolean bar = ap == 30 && v >= 60 && v <= 79 && (v & 1) == 0;
            if (center || bar) { set(col, A + 1, IRON_BARS); set(col, A + 2, RUNWAY_LIGHT[0]); return; }
        }
        // 연결로 (활주로 ↔ 유도로)
        for (int lu : LINKS) if (u >= lu - 12 && u < lu + 12 && v >= 100 && v < 150) { set(col, A, Math.abs(u - lu) < 1 ? LINE_Y : v == 108 && Math.abs(u - lu) < 11 && (u & 1) == 0 ? LINE_Y : ASPHALT); return; }
        // 유도로
        if (inRun && v >= 150 && v < 172) { set(col, A, (v == 160 || v == 161) ? LINE_Y : v == 150 || v == 171 ? LINE_W : ASPHALT); return; }
        if (inRun && (v == 148 || v == 174) && Math.floorMod(u, 30) == 15 && !(u >= 300 && u < L - 300)) { set(col, A + 1, RUNWAY_LIGHT[0]); return; }
        // 계류장
        if (u >= 300 && u < L - 300 && v >= 172 && v < TV0) {
            short t = B_RUNWAY;
            if (v == 174) t = LINE_Y;
            for (int gu : GATES) {
                if (u == gu && v >= 236 && v <= 287) t = LINE_Y;                                      // 탑승구 유도선
                if (v == 289 && Math.abs(u - gu) <= 3) t = LINE_Y;                                     // 정지선
            }
            if (u == 360 && v >= 190 && v <= 243) t = LINE_Y;                                           // 원격 주기장
            if ((v == 292 || v == 301) && Math.floorMod(u, 8) < 5) t = LINE_W;                          // 지상 장비 길
            if (v >= 293 && v <= 300 && Math.floorMod(u - v, 10) == 0 && u > TU1 - 4) t = LINE_Y;
            set(col, A, t);
            return;
        }
        // 격납고 앞 마당
        if (u >= 80 && u < 300 && v >= 172 && v < 300) { set(col, A, B_POLISHED_CONCRETE); return; }
        // 여객 쪽: 인도·연석 (TV1 .. 357), 도로 (358 .. 371), 화단 (372 .. 375), 주차장 (376 ..)
        if (u >= TU0 - 20 && u < TU1 + 20 && v > TV1 && v < W - 3) {
            if (v <= 357) { set(col, A, v == 357 ? CURB : SIDEWALK); return; }
            if (v <= 371) { set(col, A, v == 358 || v == 371 ? CONC_LG : v == 364 && Math.floorMod(u, 10) < 5 ? LINE_W : ASPHALT); return; }
            if (Math.abs(u - L / 2) <= 10) { int du = Math.abs(u - L / 2); set(col, A, du < 1 ? CONC_LG : du == 1 ? LINE_Y : du == 9 ? LINE_W : du == 10 ? CONC_LG : ASPHALT); return; }
            if (v <= 375) { set(col, A, GRASS); return; }
            int band = parkBand(v);
            set(col, A, band >= 0 && Math.floorMod(u, 3) == 0 ? LINE_W : ASPHALT);
            return;
        }
        if (Math.abs(u - L / 2) <= 10 && v > TV1) { int du = Math.abs(u - L / 2); set(col, A, du < 1 ? CONC_LG : du == 1 ? LINE_Y : du == 9 ? LINE_W : du == 10 ? CONC_LG : ASPHALT); return; }   // 정문까지 (왕복 4차로)
        // 불탄 자리 (추락기 둘레)
        if (wreck(s)) {
            double sc = Math.hypot(u - 1738, (v - 128) * 1.3);
            if (sc < 34 && Noise.value3(x / 5.0, 3, z / 5.0) + sc / 60 < 0.85) set(col, A, Noise.rnd(x, 6, z, 2314) < 0.5 ? ASPHALT : COARSE);
        }
    }
    /** 주차 칸 띠 시작 v (아니면 -1): 6칸 깊이 띠 [376,382) [390,396) [396,402) [410,416) */
    static int parkBand(int v) {
        int[] b = {376, 390, 396, 410};
        for (int b0 : b) if (v >= b0 && v < b0 + 6 && v < W - 4) return b0;
        return -1;
    }

    // ------------------------------------------------------------------ 시설
    static void structures(Site s, int u, int v, int x, int z, short[] col) {
        int A = s.A;
        // 1) 여객 터미널
        if (u >= TU0 && u < TU1 && v >= TV0 && v <= TV1) { terminal(s, u, v, x, z, col); return; }
        // 2) 탑승교 · 탑승구 비행기 · 지상 장비
        for (int gi = 0; gi < GATES.length; gi++) {
            int gu = GATES[gi];
            if (Math.abs(u - gu) > 24 || v < 240 || v > TV0) continue;
            boolean dk = docked(s, gi);
            if (dk && planeCol(s, col, x, z, v - 249, u - gu, A, livery(s, gi), true, false, 1, (long) gi)) return;
            if (bridge(s, gu, dk, u, v, col)) return;
            if (dk) {
                lput(s, Obj.BAGGAGE_TUG, 0, gu + 14, 294, gu + 16, 295, A + 1, col, x, z);
                lput(s, Obj.BAGGAGE_CART, 0, gu + 10, 294, gu + 12, 295, A + 1, col, x, z);
                lput(s, Obj.BAGGAGE_CART, 0, gu + 6, 294, gu + 8, 295, A + 1, col, x, z);
                if ((gi & 1) == 0) lput(s, Obj.FUEL_TRUCK, 3, gu + 20, 262, gu + 22, 269, A + 1, col, x, z);
            }
        }
        // 3) 원격 주기장 비행기 + 스텝카
        if (Math.abs(u - 360) <= 18 && v >= 205 && v <= 244) {
            if (planeCol(s, col, x, z, v - 205, u - 360, A, livery(s, 11), false, false, 1, 11L)) return;
            lput(s, Obj.AIRSTAIR_TRUCK, 0, 352, 236, 357, 237, A + 1, col, x, z);
            return;
        }
        // 4) 관제탑
        if (Math.abs(u - TWR_U) <= 15 && Math.abs(v - TWR_V) <= 14) { tower(s, u, v, col); return; }
        // 5) 격납고 두 동 (u 90..180, 200..290 / v 190..290), 문은 유도로 쪽(v 작은 쪽) — 두 번째 동은 문이 반쯤 열려 비행기가 보임
        for (int hk = 0; hk < 2; hk++) {
            int hu = 90 + hk * 110;
            if (u < hu || u >= hu + 90 || v < 190 || v >= 290) continue;
            double t = (u - hu + 0.5) / 90.0 * 2 - 1;
            int h = 4 + (int) Math.round(15 * Math.sqrt(Math.max(0, 1 - t * t)));
            boolean side = u == hu || u == hu + 89, back = v == 289, front = v == 190;
            boolean open = hk == 1 && front && u >= hu + 22 && u <= hu + 67;
            set(col, A, B_POLISHED_CONCRETE);
            for (int y = A + 1; y < A + h; y++) {
                short b = AIR;
                if (side || back) b = Math.floorMod(u + v, 2) == 0 || y > A + 3 ? B_CORRUGATED_STEEL : B_METAL_PANEL_SILVER;
                else if (front && !open) b = y > A + 13 ? B_CORRUGATED_STEEL : Math.floorMod(u - hu, 15) == 0 ? B_METAL_PANEL_DARK : B_METAL_PANEL_SILVER;
                else if (front && y > A + 13) b = B_CORRUGATED_STEEL;
                set(col, y, b);
            }
            if (front && !open && Math.floorMod(u - hu, 30) < 2) set(col, A + 1, CONC_ORANGE);
            set(col, A + h, Math.floorMod(v, 12) == 0 ? B_METAL_PANEL_DARK : B_CORRUGATED_STEEL);
            if (!side && !back && !front && Math.floorMod(u - hu, 15) == 7 && Math.floorMod(v, 12) == 6) set(col, A + h - 1, LANTERN_HANG);
            if (hk == 1 && !side && !back && !front) planeCol(s, col, x, z, 286 - v, hu + 45 - u, A, livery(s, 12), false, false, 3, 12L);
            return;
        }
        // 6) 소방대 (활주로 옆) + 소방차
        if (u >= 1440 && u < 1480 && v >= 104 && v < 145) { arff(s, u, v, x, z, col); return; }
        // 7) 연료 저장소
        if (u >= 1560 && u < 1680 && v >= 300 && v < 390) { fuelFarm(s, u, v, col, A); return; }
        // 8) 추락기 잔해
        if (wreck(s) && u >= 1700 && u <= 1775 && v >= 105 && v <= 152) {
            if (planeCol(s, col, x, z, u - 1716, v - 128, A, livery(s, 13), false, true, 0, 13L)) return;
            if (Noise.rnd(x, 7, z, 2315) < 0.02) set(col, A + 1, Noise.rnd(x, 8, z, 2316) < 0.5 ? B_METAL_PANEL_SILVER : ASPHALT);
            return;
        }
        // 9) 풍향계·유도로 표지·정지 표지
        if (v >= 110 && v <= 122) {
            lput(s, Obj.WINDSOCK, 0, 150, 118, 152, 118, A + 1, col, x, z);
            lput(s, Obj.WINDSOCK, 0, L - 152, 118, L - 150, 118, A + 1, col, x, z);
            for (int lu : LINKS) lput(s, Obj.HOLD_SIGN, 3, lu - 15, 112, lu - 14, 112, A + 1, col, x, z);
        }
        if (v == 146) for (int lu : LINKS) lput(s, Obj.TAXI_SIGN, 3, lu + 14, 146, lu + 15, 146, A + 1, col, x, z);
        // 10) 여객 쪽: 차양·차·가로등·표지석
        if (u >= TU0 && u < TU1 && v > TV1 && v <= 361) {
            if (v <= 361) set(col, A + 5, B_METAL_PANEL_SILVER);                                  // 차양
            if (v == 361 && Math.floorMod(u - TU0, 24) == 12) for (int y = A + 1; y <= A + 4; y++) set(col, y, CONC_W);
            else if (Math.floorMod(u, 8) == 4 && v == 356) set(col, A + 4, LANTERN_HANG);
            return;
        }
        if (u >= TU0 - 20 && u < TU1 + 20 && v >= 376 && v < W - 4 && Math.abs(u - L / 2) > 10) {
            int b0 = parkBand(v);
            if (b0 >= 0) {
                int u0 = Math.floorDiv(u, 3) * 3 + 1;
                if (u0 + 2 < TU1 + 20 && Math.abs(u0 + 1 - L / 2) > 12 && Noise.rnd(u0, b0, s.c.id, 2317) < 0.33)
                    lput(s, Obj.SEDAN, (b0 == 376 || b0 == 396) ? 3 : 1, u0, b0, u0 + 2, b0 + 5, A + 1, col, x, z);
            }
            if (v == 386 && Math.floorMod(u, 40) == 20) { for (int y = A + 1; y <= A + 7; y++) set(col, y, IRON_BARS); set(col, A + 8, SEA_LANTERN); }
            return;
        }
        if (v >= W - 12 && v <= W - 10) lput(s, Obj.AIRPORT_SIGN, 1, L / 2 + 14, W - 11, L / 2 + 19, W - 11, A + 1, col, x, z);
    }

    // ------------------------------------------------------------------ 터미널 (물결 지붕, 유리 커튼월, 1층 도착·체크인 / 2층 출발·탑승구)
    static int roofH(int v) { return 13 + (int) Math.round(3 * Math.sin(Math.PI * (v - TV0) / (double) (TV1 - TV0))); }
    static void terminal(Site s, int u, int v, int x, int z, short[] col) {
        int A = s.A, tv = v - TV0, ru = u - TU0, H = roofH(v);
        boolean airF = v == TV0, landF = v == TV1, endW = u == TU0 || u == TU1 - 1;
        boolean column = Math.floorMod(ru, 24) == 0 && (tv == 12 || tv == 36);
        int au = Math.floorMod(ru, 192);
        boolean voidC = tv >= 20 && tv <= 28 && au >= 72 && au <= 119;                    // 2층 바닥 뚫린 곳 (계단)
        boolean skylight = Math.floorMod(ru, 24) == 11 || Math.floorMod(ru, 24) == 12;
        for (int y = A + 1; y <= A + H + 2; y++) set(col, y, AIR);
        set(col, A, B_TERRAZZO);
        set(col, A + H, skylight && tv > 4 && tv < 44 ? GLASS : B_METAL_PANEL_SILVER);
        if (!voidC) set(col, A + 4, B_TERRAZZO);
        if (airF || landF) {
            for (int y = A + 1; y < A + H; y++) {
                short b;
                if (y == A + 4) b = B_METAL_PANEL_DARK;
                else if (airF && y <= A + 3) b = B_METAL_PANEL_SILVER;
                else b = Math.floorMod(u, 4) == 0 || y == A + 9 ? B_METAL_PANEL_DARK : GLASS;
                set(col, y, b);
            }
            if (airF) for (int gu : GATES) {
                if (u == gu - 6 && true) { set(col, A + 5, AIR); set(col, A + 6, AIR); }        // 탑승교 문
                if (u >= gu + 6 && u <= gu + 8) { set(col, A + 1, AIR); set(col, A + 2, AIR); }  // 지상 조업 문
            }
            if (landF && Math.floorMod(ru, 48) >= 22 && Math.floorMod(ru, 48) <= 24) {        // 자동문
                set(col, A + 1, AIR); set(col, A + 2, AIR); set(col, A + 3, AIR);
                int d0 = TU0 + Math.floorDiv(ru, 48) * 48 + 22;
                lput(s, Obj.AUTO_DOOR, 1, d0, TV1, d0 + 2, TV1, A + 1, col, x, z);
            }
            return;
        }
        if (endW) {
            for (int y = A + 1; y < A + H; y++) set(col, y, y >= A + 6 && y <= A + 11 && Math.floorMod(v, 3) != 0 ? GLASS : CONC_W);
            return;
        }
        if (column) { for (int y = A + 1; y < A + H; y++) set(col, y, CONC_W); return; }
        // 계단 (뚫린 곳 안, 2칸 폭, +u 쪽으로 오름)
        if (voidC && (tv == 23 || tv == 24) && au >= 116 && au <= 119) {
            int k = au - 116, f = wf(s, 0);
            for (int y = A + 1; y < A + 1 + k; y++) set(col, y, CONC_W);
            set(col, A + 1 + k, stair(f));
            return;
        }
        if (!voidC && (tv == 19 || tv == 29) && au >= 72 && au <= 119 || !voidC && (au == 71 || au == 120) && tv >= 20 && tv <= 28)
            if (!((tv == 23 || tv == 24) && au == 120)) set(col, A + 5, RAILING);         // 난간 (계단 머리는 트임)
        // 조명
        if (Math.floorMod(u, 8) == 4 && Math.floorMod(tv, 8) == 4 && !voidC) set(col, A + 3, LANTERN_HANG);
        if (Math.floorMod(u, 12) == 6 && Math.floorMod(tv, 12) == 6 && !skylight) set(col, A + H - 1, LANTERN_HANG);
        // ---- 1층
        boolean depart = u < 920;
        if (depart) {
            if (tv == 33) set(col, A + 1, B_METAL_PANEL_DARK);                                          // 수하물 벨트
            if (tv == 36 && ru >= 16 && ru < 460 && Math.floorMod(ru, 24) >= 2 && Math.floorMod(ru, 24) < 22) {
                int c0 = TU0 + Math.floorDiv(ru, 3) * 3;
                if (Math.floorMod(ru, 3) < 2) lput(s, Obj.CHECKIN_COUNTER, 1, c0, v, c0 + 1, v, A + 1, col, x, z);
            }
        } else {
            double best = 1e9; int bc = 0;
            for (int cu : new int[]{1000, 1120, 1240}) { double dd = Math.abs(u - cu); if (dd < best) { best = dd; bc = cu; } }
            double a = Math.abs(u - bc) - 10, b = Math.abs(tv - 18);
            double d = a <= 0 ? b : Math.hypot(a, b);
            if (d < 2) { set(col, A + 1, B_METAL_PANEL_SILVER); set(col, A + 2, B_METAL_PANEL_SILVER); }
            else if (d < 3) { set(col, A + 1, B_METAL_PANEL_DARK); if (Noise.rnd(x, 9, z, 2318) < 0.18) set(col, A + 2, CARDBOARD); }
            else if (d < 4) set(col, A + 1, B_METAL_PANEL_SILVER);
        }
        // 보안 검색 (뚫린 곳 앞, 1층)
        if (tv >= 29 && tv <= 31 && au >= 80 && au <= 108) {
            int base = TU0 + Math.floorDiv(ru, 192) * 192;
            for (int k = 0; k < 4; k++) {
                int su = base + 82 + k * 7;
                lput(s, Obj.XRAY_SCANNER, 3, su, TV0 + 29, su, TV0 + 31, A + 1, col, x, z);
                lput(s, Obj.METAL_DETECTOR, 3, su + 3, TV0 + 30, su + 3, TV0 + 30, A + 1, col, x, z);
            }
        }
        // ---- 2층 (출발·탑승구)
        for (int gi = 0; gi < GATES.length; gi++) {
            int gu = GATES[gi];
            if (Math.abs(u - gu) > 18) continue;
            if ((tv == 7 || tv == 10 || tv == 13) && Math.abs(u - gu) <= 15) {
                int s0 = gu - 15 + Math.floorDiv(u - (gu - 15), 4) * 4;
                if (u - s0 < 3) lput(s, Obj.AIRPORT_SEATS, 3, s0, v, s0 + 2, v, A + 5, col, x, z);
            }
            if (tv == 3) {
                lput(s, GATE_SIGN[gi], 3, gu - 2, v, gu - 1, v, A + 10, col, x, z);
                lput(s, Obj.DEPARTURE_BOARD, 3, gu + 3, v, gu + 4, v, A + 6, col, x, z);
            }
        }
        if (!depart && tv >= 32 && tv <= 44 && Math.floorMod(ru, 30) < 2 && (tv == 36 || tv == 37)) {
            int k0 = TU0 + Math.floorDiv(ru, 30) * 30;
            lput(s, Obj.MALL_KIOSK, 1, k0, TV0 + 36, k0 + 1, TV0 + 37, A + 5, col, x, z);
        }
        if (tv == 46 && Math.floorMod(ru, 16) == 8) set(col, A + 5, POT_AZALEA);
    }

    /** 탑승교: 터미널 2층 → 비행기 앞문 (dk = 비행기 있음: 끝까지 뻗고 문 열림) */
    static boolean bridge(Site s, int gu, boolean dk, int u, int v, short[] col) {
        int A = s.A, vEnd = dk ? 283 : 292;
        int du = u - (gu - 6);
        boolean corr = Math.abs(du) <= 1 && v >= vEnd && v < TV0;
        boolean cab = u >= gu - 7 && u <= gu - 3 && v >= vEnd - 4 && v < vEnd;
        if (!corr && !cab) {
            if (u == gu - 6 && v == vEnd + 2) { for (int y = A + 1; y <= A + 3; y++) set(col, y, B_METAL_PANEL_DARK); return true; }   // 받침 다리
            if ((u == gu - 7 || u == gu - 5) && v == vEnd + 2) { set(col, A + 1, ASPHALT); return true; }                        // 바퀴
            return false;
        }
        set(col, A + 4, B_METAL_PANEL_DARK); set(col, A + 7, B_METAL_PANEL_SILVER);
        if (corr) {
            if (du == 0) { set(col, A + 5, AIR); set(col, A + 6, AIR); }
            else { set(col, A + 5, B_METAL_PANEL_SILVER); set(col, A + 6, GLASS_GR); }
            if (du == 0 && Math.floorMod(v, 6) == 0) set(col, A + 6, LANTERN_HANG);
            return true;
        }
        boolean edge = v == vEnd - 4 || u == gu - 7 || (u == gu - 3 && !dk) || (v == vEnd - 1 && u != gu - 6);
        if (u == gu - 3 && dk) {                                                                     // 주름막 (비행기 문에 붙음)
            boolean hole = v >= vEnd - 3 && v <= vEnd - 2;
            set(col, A + 5, hole ? AIR : B_CORRUGATED_STEEL); set(col, A + 6, hole ? AIR : B_CORRUGATED_STEEL);
            return true;
        }
        set(col, A + 5, edge ? B_METAL_PANEL_SILVER : AIR); set(col, A + 6, edge ? GLASS_GR : AIR);
        return true;
    }

    // ------------------------------------------------------------------ 여객기 (오리지날 쌍발 협동체: 길이 38, 날개 34, 동체 지름 5.2, 객실 좌석·통로)
    /**
     * 열 하나에 비행기 단면을 씀. dl = 꼬리(0) → 기수(38), dw = 옆(음수 = 왼쪽 = 앞문 쪽). nose = 기수가 향하는 로컬 방향.
     * 반환: 이 열에 비행기가 걸쳤는지
     */
    static boolean planeCol(Site s, short[] col, int x, int z, int dl, int dw, int A, int liv, boolean docked, boolean wreck, int nose, long seed) {
        if (dl < -1 || dl > 39 || Math.abs(dw) > 17) return false;
        int f = wf(s, (nose + 2) & 3);                                                                // 좌석 등받이 쪽 = 꼬리
        boolean any = false;
        int AA = A;
        if (wreck) {
            if (dl >= 17 && dl <= 19) return false;                                                    // 동체가 두 동강
            if (dl < 17) { AA = A - 1; dw -= 1; }                                                      // 뒤 토막은 주저앉고 비틀림
        }
        for (int y = A + 1; y <= A + 17; y++) {
            short b = planeCell(dl, dw, y, AA, liv, docked, f);
            if (b < 0) continue;
            if (wreck) {
                double r = Noise.rnd(x, y, z, 2319);
                if (dw > 2 && Math.abs(dw) > 2 && y <= AA + 5) continue;                                // 오른쪽 날개 떨어져 나감
                if (r < 0.22) b = b == AIR ? AIR : ASPHALT;                                             // 그을림
                else if (r < 0.3 && b != AIR) b = AIR;                                                  // 구멍
            }
            set(col, y, b); any = true;
        }
        return any;
    }
    static short planeCell(int dl, int dw, int y, int A, int liv, boolean docked, int seatF) {
        double yc = y + 0.5 - A;                                                                     // 땅에서 높이
        int a = Math.abs(dw);
        // 동체
        double cy, r;
        if (dl > 38 || dl < 0) { cy = 0; r = -1; }
        else if (dl > 33) { double t = (dl - 33) / 5.6; r = 2.6 * Math.sqrt(Math.max(0, 1 - t * t)); cy = 5.5 - t * 0.9; }
        else if (dl < 9) { double t = (9 - dl) / 9.0; r = 2.6 - 1.75 * t; cy = 5.5 + 1.7 * t; }
        else { r = 2.6; cy = 5.5; }
        double d = Math.hypot(dw, yc - cy);
        if (r > 0 && d <= r) {
            boolean shell = d > r - 1.05 || dl >= 37 || dl <= 1;
            if (!shell) {
                if (y == A + 4 && dl >= 3 && dl <= 34) return B_CARPET_TILE_BLUE;                    // 객실 바닥
                if (y == A + 5 && a == 1 && dl >= 10 && dl <= 30 && dl != 20) return CHAIR[seatF];   // 좌석 (통로 가운데)
                if (dl == 35 && y == A + 5) return B_METAL_PANEL_DARK;                                 // 조종석 계기판
                if (dl == 32 && a == 1 && y >= A + 5) return B_DRYWALL_WHITE;                         // 조종실 칸막이
                return AIR;
            }
            if (dw == -2 && (dl == 31 || dl == 32) && (y == A + 5 || y == A + 6)) return docked ? AIR : B_METAL_PANEL_SILVER;   // 앞문
            if (dw == -2 && (dl == 6 || dl == 7) && (y == A + 5 || y == A + 6)) return B_METAL_PANEL_SILVER;                    // 뒷문
            if (dl >= 34 && yc >= cy - 0.2 && yc <= cy + 1.3 && dl <= 36) return GLASS_BK;                                       // 조종석 창
            if (a == 2 && y == A + 6 && dl >= 9 && dl <= 30 && (dl & 1) == 0) return GLASS_BK;                                 // 객실 창
            if (y == A + 5 && a >= 2 && dl >= 5 && dl <= 35) return LIVERY[liv];                                                 // 띠
            if (yc < cy - 1.3) return CONC_LG;                                                                                    // 배
            return CONC_W;
        }
        // 날개 (아래 날개, 뒤로 젖힘, 바깥은 한 칸 위로)
        if (a >= 2 && a <= 17) {
            double le = 23 - 0.6 * (a - 2.5), te = 15 - 0.35 * (a - 2.5);
            int wy = a < 9 ? A + 4 : A + 5;
            if (dl >= te && dl <= le && y == wy) return a >= 16 ? LIVERY[liv] : CONC_W;
            if (a == 17 && dl >= te && dl <= te + 2.5 && y > wy && y <= wy + 2) return LIVERY[liv];   // 윙렛
        }
        // 엔진 (날개 밑 양쪽): |dw| 5..8, 높이 A+2..A+3, dl 18..24
        if (a >= 5 && a <= 8 && dl >= 18 && dl <= 24 && (y == A + 2 || y == A + 3)) {
            boolean core = a == 6 || a == 7;
            if (dl == 24) return core ? B_METAL_PANEL_DARK : CONC_LG;
            if (dl == 18) return core ? B_METAL_PANEL_DARK : B_METAL_PANEL_SILVER;
            return a == 5 || a == 8 ? B_METAL_PANEL_SILVER : CONC_LG;
        }
        // 수평 꼬리날개
        if (a >= 2 && a <= 7) {
            double le = 6 - 0.45 * (a - 1), te = 0.5 + 0.35 * (a - 1);
            if (dl >= te && dl <= le && y == A + 7) return CONC_W;
        }
        // 수직 꼬리날개
        if (dw == 0 && y >= A + 8) {
            int h = y - (A + 8);
            double le = 9 - 0.8 * h, te = 0.5 + 0.35 * h;
            if (h <= 7 && dl >= te && dl <= le) return h == 7 || (h >= 2 && h <= 3 && dl > te + 1) ? CONC_W : LIVERY[liv];
        }
        // 바퀴
        if (dl == 33 && dw == 0) { if (y == A + 1) return ASPHALT; if (y == A + 2) return IRON_BARS; }
        if ((dl == 16 || dl == 17) && a == 2) { if (y == A + 1) return ASPHALT; if (y == A + 2 || y == A + 3) return IRON_BARS; }
        return -1;
    }

    // ------------------------------------------------------------------ 관제탑 (2층 바탕 건물 + 둥근 기둥 + 기울어진 유리 관제실 + 레이더 돔)
    static void tower(Site s, int u, int v, short[] col) {
        int A = s.A, du = u - TWR_U, dv = v - TWR_V;
        double rt = Math.hypot(du, dv);
        // 바탕 건물
        if (Math.abs(du) <= 14 && Math.abs(dv) <= 12) {
            boolean wall = Math.abs(du) == 14 || Math.abs(dv) == 12;
            set(col, A, B_TERRAZZO);
            for (int y = A + 1; y <= A + 8; y++) {
                short b = AIR;
                if (wall) b = ((y >= A + 2 && y <= A + 3) || (y >= A + 6 && y <= A + 7)) && Math.floorMod(u + v, 2) == 0 ? GLASS : CONC_W;
                if (y == A + 4 && !wall) b = B_TERRAZZO;
                set(col, y, b);
            }
            set(col, A + 9, rt <= 4.5 ? CONC_W : B_ROOF_MEMBRANE);
            if (dv == 12 && Math.abs(du) <= 1) { set(col, A + 1, AIR); set(col, A + 2, AIR); }           // 문
            if (!wall && Math.floorMod(du, 6) == 3 && Math.floorMod(dv, 6) == 3 && rt > 5) { set(col, A + 3, LANTERN_HANG); set(col, A + 8, LANTERN_HANG); }
        }
        // 기둥 (속은 비고 사다리)
        if (rt <= 4.5) {
            for (int y = A + 1; y <= A + 44; y++) {
                if (rt > 3.5) set(col, y, du == 0 && dv < 0 && y > A + 10 && Math.floorMod(y, 4) != 0 ? GLASS_GR : CONC_W);
                else set(col, y, (y == A + 4 || y == A + 9) && rt > 1.5 ? B_TERRAZZO : AIR);
            }
            if (du == 0 && dv == 3) for (int y = A + 1; y <= A + 45; y++) set(col, y, ladder(wf(s, 3)));
            if (rt <= 3.5 && Math.floorMod(du, 3) == 0 && Math.floorMod(dv, 3) == 0) for (int y = A + 12; y <= A + 44; y += 8) set(col, y, LANTERN_HANG);
        }
        // 관제실
        if (rt <= 8.5) {
            set(col, A + 45, rt <= 8 ? CONC_G : AIR);
            if (rt > 7 && rt <= 8) set(col, A + 46, IRON_BARS);                                            // 둘레 발판 난간
            double ang = Math.toDegrees(Math.atan2(dv, du));
            boolean mull = Math.floorMod((int) Math.round(ang), 45) < 6;
            for (int y = A + 46; y <= A + 50; y++) {
                double rin = 5.0 + (y - (A + 46)) * 0.4;
                if (rt > rin && rt <= rin + 1) set(col, y, mull ? B_METAL_PANEL_DARK : GLASS);
                else if (rt <= rin) set(col, y, y == A + 46 && rt > rin - 1.4 ? B_METAL_PANEL_DARK : AIR);
            }
            if (rt <= 7.6) set(col, A + 51, B_METAL_PANEL_DARK);
            if (rt <= 5) set(col, A + 52, B_METAL_PANEL_SILVER);
            if (du == 0 && dv == 3) set(col, A + 46, AIR);
            if (rt <= 3 && Math.floorMod(du + dv, 3) == 0) set(col, A + 50, LANTERN_HANG);
            // 레이더 돔 + 안테나 + 꼭대기 등
            for (int y = A + 53; y <= A + 58; y++) if (Math.hypot(rt, y + 0.5 - (A + 55.5)) <= 2.6) set(col, y, CONC_W);
            if (rt < 0.8) { for (int y = A + 59; y <= A + 66; y++) set(col, y, IRON_BARS); set(col, A + 67, SEA_LANTERN); }
        }
    }

    // ------------------------------------------------------------------ 공항 소방대 (빨간 문 세 칸, 하나는 열려 소방차)
    static void arff(Site s, int u, int v, int x, int z, short[] col) {
        int A = s.A;
        if (v < 116) { set(col, A, CONC_LG); if (u >= 1456 && u <= 1459) lput(s, Obj.FIRE_TRUCK, 3, 1456, 104, 1459, 115, A + 1, col, x, z); return; }
        boolean wall = u == 1440 || u == 1479 || v == 116 || v == 144;
        set(col, A, B_POLISHED_CONCRETE);
        for (int y = A + 1; y <= A + 9; y++) {
            short b = AIR;
            if (wall) b = CONC_W;
            if (v == 116 && y <= A + 6) {
                int dk = (u - 1444) / 12, ru = (u - 1444) % 12;
                if (u >= 1444 && u < 1480 && ru < 8 && dk < 3) b = dk == 1 ? AIR : (y == A + 6 ? B_METAL_PANEL_DARK : CONC_RED);
            }
            if (y == A + 8 && wall && v != 116 && Math.floorMod(u + v, 2) == 0) b = GLASS;
            set(col, y, b);
        }
        set(col, A + 10, B_ROOF_MEMBRANE);
        if (!wall && Math.floorMod(u, 8) == 4 && Math.floorMod(v, 8) == 4) set(col, A + 9, LANTERN_HANG);
        if (v == 115 && u >= 1456 && u <= 1459) set(col, A, CONC_LG);
    }

    // ------------------------------------------------------------------ 연료 저장소 (둥근 탱크 넷 + 방유벽)
    static void fuelFarm(Site s, int u, int v, short[] col, int A) {
        set(col, A, GRAVEL);
        if ((u == 1570 || u == 1669) && v >= 305 && v <= 384 || (v == 305 || v == 384) && u >= 1570 && u <= 1669) { set(col, A + 1, CONC_LG); return; }
        for (int tu : new int[]{1596, 1644}) for (int tvv : new int[]{326, 364}) {
            double rt = Math.hypot(u - tu, v - tvv);
            if (rt > 13) continue;
            if (rt <= 12) {
                for (int y = A + 1; y <= A + 12; y++) set(col, y, y == A + 10 ? CONC_RED : B_METAL_PANEL_SILVER);
                if (rt <= 9) set(col, A + 13, B_METAL_PANEL_SILVER);
                if (rt <= 5) set(col, A + 14, B_METAL_PANEL_SILVER);
                if (rt <= 1) set(col, A + 15, IRON_BARS);
            } else if (u == tu && v > tvv) for (int y = A + 1; y <= A + 12; y++) set(col, y, ladder(wf(s, 1)));
            return;
        }
    }
}
