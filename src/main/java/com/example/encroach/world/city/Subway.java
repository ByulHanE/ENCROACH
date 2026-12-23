package com.example.encroach.world.city;

import com.example.encroach.world.geo.Obj;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static com.example.encroach.world.city.Pal.*;

/**
 * v5 지하철 (격리 도시 + 인구 300만 이상 북미 대도시) — 3층 깊은 역 (지하 1층 연결 통로 · 지하 2층 대합실 · 지하 3층 섬식 승강장).
 * 대로 밑으로 남북·동서 노선, 노선이 만나는 곳은 십자 교차 선로(Create 'cr_o').
 *
 *  단면 (가상 지면 G=64 기준, 북미 도시는 나중에 dy 만큼 통째로 올라감)
 *   64 도로 / 63 노반 / 61 라이닝 / 60 B1 천장 / 56~59 B1 연결 통로 · 상가 / 55 B1 바닥
 *   50~54 B2 대합실 (걸음 50) / 49 B2 바닥 = 승강장 천장 (대합실 밑)
 *   44~48 B3 승강장 (걸음 44, 대합실 바깥 양 끝은 B1 바닥 밑 54 까지 높은 홀) / 41~43 승강장 몸체 / 41 선로 / 40 바닥 / 39 기초
 *  가로 위치 m = 도로 가운데에서 바깥으로 0..11 (양쪽 대칭: across ≥ 0 → m = across, 음수 → -across-1)
 *   섬식 승강장 m 0..4 (m 4 스크린도어), 선로 m 7 (열차 폭 5: m 5..9), 보수 통로 m 10, 역 옆벽 m 11
 *   일반 터널 = 쌍굴: 선로 굴 m 4..9 (m 4 비상 통로 턱), 가운데 벽 m 0..3 (48칸마다 연락 통로), 바깥 벽 m 10
 *  역 (길이 63, 가운데 u=0):
 *   - B3 승강장: 가운데 기둥, 양 끝 에스컬레이터 |u| 15..23 (m 0..1, 승강장 → B2), 의자 · 전광판 · 기둥 역 이름판
 *   - B2 대합실 |u| ≤ 14: 무료 구역 |u| ≤ 8 (B1 에서 내려오는 에스컬레이터 m 4..5 · 발매기 · 안내 데스크), 개찰구 |u| = 9, 유료 구역 → 승강장 에스컬레이터,
 *     |u| = 14 유리 난간 너머로 높은 승강장 홀이 보임
 *   - B1 연결 통로 |u| ≤ 30: 가운데 아트리움 (B2 에스컬레이터 위 트임), 거리 출입구 4곳 (인도 m 8..9 계단), 양 끝 상가, 끝은 닫힌 연결 통로 셔터
 *  종착역: + 쪽 선로에 Create 열차 세 량 (대차·철도 외장·창·문·좌석·운전대) — Create 가 없으면 바닐라 레일만.
 */
public final class Subway {
    private Subway() {}
    static final int G = CityPlan.GROUND, MIN_Y = CityPlan.MIN_Y;
    static final int BASE = 39, FLOOR = 40, T = 41, PW = 44, TOP = 48;           // B3: 기초 · 바닥 · 선로 · 승강장 걸음 · 터널 천장
    static final int B2F = 49, B2W = 50, B1F = 55, MZ = 56, MZC = 60, SCEIL = B1F;  // B2 바닥 · B2 걸음 · B1 바닥 · B1 걸음 · B1 천장
    static final int ST_HALF = 31, B2H = 14, GATE = 9, ESC0 = 15, ESC1 = 23;
    static final int ISL = 4, TRK = 7, TW = 10, SW = 11;                         // 승강장 끝(스크린도어) · 선로 · 터널 벽/보수 통로 · 역 옆벽
    public static final String[] COLOR_NAME = {"RED", "GREEN", "BLUE", "AMBER"};
    public static final String[] COLOR_KO = {"빨강", "초록", "파랑", "주황"};

    public static final class Line {
        public final boolean ns; public final int c; public int a0, a1; public int[] st = {}; public String[] names = {}; public final int color;
        Line(boolean ns, int c, int a0, int a1, int color) { this.ns = ns; this.c = c; this.a0 = a0; this.a1 = a1; this.color = color; }
        public int across(int x, int z) { return ns ? x - c : z - c; }
        public int along(int x, int z) { return ns ? z : x; }
        /** 역 번호 (역 구간 밖이면 -1) */
        public int station(int along) { for (int i = 0; i < st.length; i++) if (Math.abs(along - st[i]) <= ST_HALF) return i; return -1; }
        public boolean terminal(int i) { return i == 0 || i == st.length - 1; }
    }
    public static final class Sys {
        public final List<Line> lines = new ArrayList<>(); public int key; public String city;
        /** v4 지형 맞춤: 지하철 전체를 올리는 높이(세계 = 가상 + sub) — 노선 위 도로 높이 중 가장 낮은 곳 기준 (터널이 땅 위로 드러나지 않게) */
        public int sub;
        java.util.function.IntBinaryOperator dyFn;
        final Map<Long, Integer> K = new ConcurrentHashMap<>();
        /** 출입구 계단을 인도 쪽으로 더 늘릴 칸 수 = 출입구 꼭대기 도로 높이 − sub */
        int k(Line L, int si, boolean plus, int sg) {
            if (dyFn == null) return 0;
            long key = ((long) lines.indexOf(L) << 40) ^ ((long) si << 8) ^ (plus ? 2 : 0) ^ (sg > 0 ? 1 : 0);
            return K.computeIfAbsent(key, q -> {
                int a = plus ? 8 : -9, k = 0;
                for (int it = 0; it < 3; it++) {
                    int al = L.st[si] + sg * (13 + k);
                    int x = L.ns ? L.c + a : al, z = L.ns ? al : L.c + a;
                    k = Math.max(0, Math.min(17, dyFn.applyAsInt(x, z) - sub));      // 역 구간(|u|<31) 안에 들어가게 17 까지
                }
                return k;
            });
        }
    }

    // ------------------------------------------------------------------ 등록·생성 (좌표만으로 정해짐)
    record Def(Urban.Ctx ctx, int[][] starts, int half, String city, java.util.function.IntBinaryOperator dyFn) {}
    static final Map<Integer, Def> DEFS = new ConcurrentHashMap<>();
    static final Map<Integer, Sys> SYS = new ConcurrentHashMap<>();
    static final Sys EMPTY = new Sys();

    /** 도시마다 한 번: 지하철 노선 출발점들 (각 점 = 가장 가까운 남북 대로 + 동서 대로) */
    public static void define(Urban.Ctx c, int[][] starts, int half, String city) { define(c, starts, half, city, null); }
    /** dyFn: (x, z) → 그 자리 도로를 올리는 높이 (지형 맞춤 도시) */
    public static void define(Urban.Ctx c, int[][] starts, int half, String city, java.util.function.IntBinaryOperator dyFn) { DEFS.putIfAbsent(c.key(), new Def(c, starts, half, city, dyFn)); }

    public static Sys sys(Urban.Ctx c) {
        Sys s = SYS.get(c.key());
        if (s != null) return s;
        Def d = DEFS.get(c.key());
        if (d == null) return EMPTY;
        return SYS.computeIfAbsent(c.key(), k -> build(d));
    }

    static Sys build(Def d) {
        Sys s = new Sys(); s.key = d.ctx.key(); s.city = d.city;
        Net.Frame f = d.ctx.frame();
        int color = 0;
        for (int[] p : d.starts) {
            for (int dir = 0; dir < 2; dir++) {
                boolean ns = dir == 0;
                Net.Axis ax = ns ? f.X : f.Z;
                int target = ns ? p[0] : p[1];
                int j = nearestAvenue(ax, target);
                if (j < 0) continue;
                int cc = ax.c[j];
                boolean dup = false;
                for (Line o : s.lines) if (o.ns == ns && Math.abs(o.c - cc) < 60) dup = true;
                if (dup) continue;
                int start = ns ? p[1] : p[0];
                if (!ok(d.ctx, ns, cc, start)) continue;
                int lo = start, hi = start;
                while (start - lo < d.half && ok(d.ctx, ns, cc, lo - 8)) lo -= 8;
                while (hi - start < d.half && ok(d.ctx, ns, cc, hi + 8)) hi += 8;
                lo += 40; hi -= 40;
                if (hi - lo < 360) continue;
                s.lines.add(new Line(ns, cc, lo, hi, color++ % 4));
            }
        }
        // 역 자리: 블록 가운데(교차로 피함), 320칸 이상 간격, 노선 교차점에서 90칸 이상
        for (Line L : s.lines) {
            Net.Axis other = L.ns ? f.Z : f.X;
            List<Integer> mids = new ArrayList<>();
            for (int j = 0; j + 1 < other.c.length; j++) {
                int lo = other.hi(j), hi = other.lo(j + 1);
                if (hi - lo < 34) continue;
                int mid = (lo + hi) / 2;
                if (mid - ST_HALF - 8 < L.a0 || mid + ST_HALF + 8 > L.a1) continue;
                boolean nearX = false;
                for (Line o : s.lines) if (o != L && o.ns != L.ns && o.c > L.a0 && o.c < L.a1 && Math.abs(mid - o.c) < 90) nearX = true;
                if (!nearX) mids.add(mid);
            }
            if (mids.size() < 2) { L.a1 = L.a0 - 1; continue; }
            List<Integer> pick = new ArrayList<>();
            pick.add(mids.get(0));
            int last = mids.get(mids.size() - 1);
            for (int m : mids) if (m - pick.get(pick.size() - 1) >= 320 && last - m >= 200) pick.add(m);
            if (last - pick.get(pick.size() - 1) >= 200) pick.add(last);
            if (pick.size() < 2) { L.a1 = L.a0 - 1; continue; }
            L.st = pick.stream().mapToInt(Integer::intValue).toArray();
            L.a0 = L.st[0] - ST_HALF - 14; L.a1 = L.st[L.st.length - 1] + ST_HALF + 14;
            L.names = new String[L.st.length];
            java.util.Set<String> used = new java.util.HashSet<>();
            for (Line o : s.lines) if (o != L && o.names.length > 0) used.addAll(java.util.Arrays.asList(o.names));
            for (int i = 0; i < L.st.length; i++) {
                String n = stationName(s.key, L, i);
                for (int t = 1; used.contains(n) && t < 20; t++) n = stationName(s.key + t * 977, L, i);
                used.add(n); L.names[i] = n;
            }
        }
        s.lines.removeIf(L -> L.st.length < 2);
        if (d.dyFn != null && !s.lines.isEmpty()) {
            int mn = Integer.MAX_VALUE;
            for (Line L : s.lines) for (int al = L.a0 - 2; al <= L.a1 + 2; al += 6) for (int a : new int[]{-12, -5, 2, 9, 11}) {
                int x = L.ns ? L.c + a : al, z = L.ns ? al : L.c + a;
                mn = Math.min(mn, d.dyFn.applyAsInt(x, z));
            }
            s.sub = mn;
            s.dyFn = d.dyFn;
        }
        return s;
    }
    static int nearestAvenue(Net.Axis ax, int p) {
        int best = -1, bd = Integer.MAX_VALUE;
        for (int j = 0; j < ax.c.length; j++) if (ax.k[j] == Net.AVENUE && Math.abs(ax.c[j] - p) < bd) { bd = Math.abs(ax.c[j] - p); best = j; }
        return bd > 400 ? -1 : best;
    }
    /** 노선 이 자리(도로 양 끝)가 시가지 안 땅인지 */
    static boolean ok(Urban.Ctx c, boolean ns, int cc, int along) {
        for (int a = -13; a <= 13; a += 13) {
            int x = ns ? cc + a : along, z = ns ? along : cc + a;
            if (!c.buildable(x, z) || !c.roadFree(x, z)) return false;
        }
        return true;
    }

    static final String[] NA = {"Central", "Union", "Market", "Cedar", "Lincoln", "Harbor", "Maple", "Grand", "Park", "Liberty", "Mill", "Elm", "Bridge",
            "Garden", "Oak", "Pine", "Station", "Court", "Bay", "Hill", "Spring", "Washington", "Franklin", "Willow", "Summit", "Ridge", "Lake", "River", "Center", "College"};
    static final String[] SUF = {" St", " Ave", " Sq", " Plaza", " Blvd", " Rd", "", " Park"};
    static String stationName(int key, Line L, int i) {
        int h = Noise.hash(key, L.c, i, 2201) & 0x7fffffff;
        String n = NA[h % NA.length];
        if (n.equals("Station")) n = "Grand";
        if (n.equals("Central") || n.equals("Union") || n.equals("Grand")) return n + (i % 2 == 0 ? " Station" : " Sq");
        return n + SUF[(h >>> 8) % SUF.length];
    }

    // ------------------------------------------------------------------ 열 생성
    public static void column(Urban.Ctx c, int x, int z, short[] col) {
        Sys s = sys(c);
        if (s.lines.isEmpty()) return;
        boolean any = false;
        for (Line L : s.lines) if (covers(L, x, z)) { any = true; shell(s, L, x, z, col); }
        if (!any) return;
        for (Line L : s.lines) if (covers(L, x, z)) details(s, L, x, z, col);
    }
    static boolean covers(Line L, int x, int z) {
        int a = L.across(x, z), al = L.along(x, z);
        return a >= -12 && a <= 11 && al >= L.a0 - 2 && al <= L.a1 + 2;
    }
    /** 다른 노선의 안쪽(공기 부분)인지 — 교차 지점에서 벽·가운데 벽을 빼려고 (터널 = 선로 칸 m 4..9, 역 = m ≤ 10) */
    static boolean insideOther(Sys s, Line me, int x, int z) {
        for (Line o : s.lines) {
            if (o == me || !covers(o, x, z)) continue;
            int a = o.across(x, z), m = a >= 0 ? a : -a - 1, al = o.along(x, z);
            if (al < o.a0 - 1 || al > o.a1 + 1) continue;
            if (o.station(al) >= 0 ? m <= TW : m >= 4 && m <= 9) return true;
        }
        return false;
    }
    static void set(short[] col, int y, short b) { CityBuild.set(col, y, b); }
    static short get(short[] col, int y) { return col[y - MIN_Y]; }

    /** 1단계: 껍데기와 빈 공간 */
    static void shell(Sys s, Line L, int x, int z, short[] col) {
        int a = L.across(x, z), al = L.along(x, z), m = a >= 0 ? a : -a - 1;
        boolean other = insideOther(s, L, x, z);
        int si = L.station(al);
        if (al <= L.a0 - 2 || al >= L.a1 + 2) {                                   // 터널 끝 벽
            if (m <= TW && !other) for (int y = BASE; y <= TOP; y++) set(col, y, B_LINING);
            return;
        }
        if (si < 0) { tunnel(L, al, m, other, col); return; }
        int u = al - L.st[si], au = Math.abs(u);
        if (au == ST_HALF) {                                                      // 역 끝 벽: 세 층을 모두 막고 선로 굴만 뚫림
            if (other) return;
            for (int y = BASE; y <= MZC + 1; y++) set(col, y, y == BASE || y > MZC ? B_LINING : B_SUBWAY_WHITE);
            if (m <= 2) for (int y = MZ; y <= MZ + 2; y++) set(col, y, B_CORRUGATED_STEEL);        // B1 연결 통로 셔터 (닫힘)
            if (m >= 4 && m <= 9) { set(col, FLOOR, CONC_G); for (int y = T; y < TOP; y++) set(col, y, AIR); set(col, TOP, B_LINING); }
            return;
        }
        set(col, BASE, B_LINING);
        if (m == SW) {                                                            // 승강장 옆벽 (선로 뒤, B3 ~ B1 바닥)
            for (int y = FLOOR; y <= B1F; y++) set(col, y, y == 46 || y == 52 ? LINE_TILES[L.color] : y == FLOOR ? B_GRANITE_DARK : B_SUBWAY_WHITE);
            return;
        }
        boolean b2 = au <= B2H;
        // B3 승강장 홀: 대합실 밑은 천장 49, 양 끝(대합실 바깥)은 B1 바닥 밑까지 높은 홀
        set(col, FLOOR, CONC_G);
        int ceil = b2 ? B2F : B1F;
        for (int y = T; y < ceil; y++) set(col, y, AIR);
        if (b2) {
            if (m == TW) for (int y = B2F; y <= B1F; y++) set(col, y, B_SUBWAY_WHITE);              // B2 옆벽
            else {
                set(col, B2F, B_TERRAZZO);
                for (int y = B2W; y < B1F; y++) set(col, y, AIR);
                set(col, B1F, m >= 4 && m <= 5 && au <= 4 ? AIR : B_TERRAZZO);                        // B1↔B2 에스컬레이터 위 트임 (아트리움)
            }
        } else {
            set(col, B1F, B_TERRAZZO);
            if (m == TW) { set(col, B1F - 1, B_SUBWAY_WHITE); set(col, B1F - 2, B_SUBWAY_WHITE); }   // 높은 홀 천장 가장자리
        }
        // B1 연결 통로 (역 전체 길이)
        if (m == TW) { for (int y = MZ; y <= MZC; y++) set(col, y, B_SUBWAY_WHITE); set(col, MZC + 1, B_LINING); return; }
        for (int y = MZ; y < MZC; y++) set(col, y, AIR);
        set(col, MZC, B_CEILING_TILE); set(col, MZC + 1, B_LINING); set(col, MZC + 2, STONE);
    }
    /** 일반 터널: 쌍굴 — 선로 굴 m 4..9 (선로 m 7), 가운데 벽 m 0..3 (48칸마다 비상 연락 통로), 바깥 벽 m 10 */
    static void tunnel(Line L, int al, int m, boolean other, short[] col) {
        if (m > TW) return;
        set(col, BASE, B_LINING);
        if (m == TW) { if (!other) for (int y = FLOOR; y <= TOP; y++) set(col, y, B_LINING); return; }
        if (m < 4) {
            if (other) return;
            for (int y = FLOOR; y <= TOP; y++) set(col, y, B_LINING);
            if (Math.floorMod(al, 48) == 24 || Math.floorMod(al, 48) == 25) { set(col, FLOOR, CONC_G); for (int y = T; y <= T + 2; y++) set(col, y, AIR); }
            return;
        }
        set(col, FLOOR, CONC_G);
        for (int y = T; y < TOP; y++) set(col, y, AIR);
        set(col, TOP, B_LINING);
    }

    /** 2단계: 바닥·선로·승강장·대합실·소품 */
    static void details(Sys s, Line L, int x, int z, short[] col) {
        int a = L.across(x, z), al = L.along(x, z), m = a >= 0 ? a : -a - 1;
        boolean plus = a >= 0, other = insideOther(s, L, x, z);
        if (al <= L.a0 - 2 || al >= L.a1 + 2) return;
        int si = L.station(al);
        int fIn = inward(L, plus);
        // ---- 선로 (m=7), 끝은 차막이
        if (m == TRK) {
            if (al == L.a0 - 1 || al == L.a1 + 1) { set(col, FLOOR, B_BALLAST); set(col, T, BUFFER_STOP[L.ns ? (al < L.a0 ? 2 : 0) : (al < L.a0 ? 1 : 3)]); return; }
            boolean pw = Math.floorMod(al, 12) == 0;
            set(col, FLOOR, pw ? CR_BED_P : B_BALLAST);
            short tr = L.ns ? (pw ? CR_TRACK_PZ : CR_TRACK_Z) : (pw ? CR_TRACK_PX : CR_TRACK_X);
            short cur = get(col, T);
            if (cur == CR_TRACK_X || cur == CR_TRACK_Z || cur == CR_TRACK_PX || cur == CR_TRACK_PZ) tr = CR_CROSS;   // 노선 교차
            set(col, T, tr);
        }
        if (si < 0) {                                                             // ---- 일반 터널
            if (other || m > TW) return;
            boolean xp = Math.floorMod(al, 48) == 24 || Math.floorMod(al, 48) == 25;
            if (m == TW) {
                set(col, 44, LINE_TILES[L.color]);
                // 벽 등: 8칸마다 (어두운 곳이 없게 — 빛 0 인 칸엔 몹이 생김), 고장 난 등은 조금만
                if (Math.floorMod(al, 8) == 0) set(col, 46, Noise.rnd(x, 46, z, 2202) < 0.9 ? SEA_LANTERN : B_LINING);
                return;
            }
            if (m == 3 && !xp && Math.floorMod(al, 8) == 4) set(col, 45, Noise.rnd(x, 45, z, 2206) < 0.9 ? SEA_LANTERN : B_LINING);   // 가운데 벽 등
            if (m < 4) return;
            if (m == 4) set(col, T, STONE_SLAB);                                    // 비상 통로 턱
            if ((m == 5 || m == 9) && Math.floorMod(al, 10) == 5) set(col, FLOOR, SEA_LANTERN);   // 바닥 매립등
            if (m == TRK && Math.floorMod(al, 8) == 4) set(col, TOP, SEA_LANTERN);              // 선로 위 천장 등
            return;
        }
        int u = al - L.st[si], au = Math.abs(u), sg = u >= 0 ? 1 : -1;
        if (au >= ST_HALF) return;
        boolean b2 = au <= B2H, escZ = au >= ESC0 - 1 && au <= ESC1 + 1;
        if (m == SW) {                                                            // 선로 뒤 벽 등
            if (Math.floorMod(u, 6) == 3) set(col, b2 ? 47 : 50, SEA_LANTERN);
            return;
        }
        // ================= B3 승강장 (섬식: 가운데 승강장 m 0..4, 양쪽 선로)
        if ((m == 5 || m == 9) && Math.floorMod(u, 5) == 0) set(col, FLOOR, SEA_LANTERN);              // 선로 바닥 매립등 (열차 밑도 밝게)
        if (m <= ISL) {
            set(col, T, CONC_G); set(col, T + 1, CONC_G);
            set(col, T + 2, m == ISL ? B_POLISHED_CONCRETE : m == ISL - 1 ? B_TACTILE : B_TERRAZZO);
        }
        if (m == TW) set(col, T, STONE_SLAB);                                     // 선로 뒤 보수 통로 턱
        if (m == ISL) {                                                           // 스크린도어: 열차 문 자리(4칸마다)는 열림
            boolean door = Math.floorMod(u, 4) == 2 && au != 6;
            if (!door) for (int y = PW; y <= PW + 2; y++) set(col, y, GLASS_PANE);
            set(col, PW + 3, B_METAL_PANEL_DARK);
        }
        if (m == 0 && Math.floorMod(u, 8) == 4 && !escZ)                          // 승강장 가운데 기둥 (높은 홀에선 천장까지 긴 기둥)
            for (int y = PW; y < (b2 ? B2F : B1F); y++) set(col, y, y == 46 ? LINE_TILES[L.color] : B_SUBWAY_WHITE);
        if ((m == 2 || m == TRK) && Math.floorMod(u, 4) == 0 && !(m == 2 && escZ))
            set(col, (b2 ? B2F : B1F) - 1, Noise.rnd(x, 48, z, 2203) < 0.85 ? LANTERN_HANG : AIR);       // 천장 매달린 등 (몇 개는 떨어져 나감)
        if (m == 2 && (u == -11 || u == -10 || u == 9 || u == 10)) boardAlong(L, x, z, a, u, u < 0 ? -11 : 9, B2F - 1, col);
        if (m == 1 && (au == 26 || au == 27)) bench(L, x, z, a, u, u > 0 ? 26 : -27, PW, col, (fIn + 2) % 4);
        // 에스컬레이터 B3 → B2: 승강장 가운데 m 0..1, 양 끝에서 대합실 쪽으로 오름
        if (m <= 1 && au >= ESC0 && au <= ESC1) esc(L, x, z, u, plus ? 0 : -2, sg * ESC1, -sg, PW, col);
        // ================= B2 대합실 (|u| ≤ 14)
        if (b2 && m <= 9) b2(L, x, z, a, m, u, col, fIn, plus);
        // ================= B1 연결 통로 · 상가 (역 전체 길이)
        if (m <= 9) b1(s, L, si, x, z, a, m, u, col, fIn, plus);
        // ---- 거리 출입구 계단 (B1 ↔ 인도)
        if (m >= 7 && au >= 4 && au <= 13 + s.k(L, si, plus, sg)) stairs(s, L, si, x, z, a, m, u, col);
        // ---- 열차 (종착역, + 쪽 선로)
        if (L.terminal(si) && plus && m >= 5 && m <= 9 && au <= 19) train(L, m - 4, u, col);
    }

    /** 승강장·대합실 소품이 바라볼 방향: 도로 가운데 쪽 */
    static int inward(Line L, boolean plus) { return L.ns ? (plus ? 3 : 1) : (plus ? 0 : 2); }

    /**
     * 에스컬레이터(2×7×9) 한 대: 가로 aLo..aLo+1 (across 값), 아랫단 u = uBot, sgn 방향(+1 = u 증가)으로 9칸 오름, 아랫단 걸음 높이 y.
     * Obj.off: f=0 (i,k), 1 (-k,i), 2 (-i,-k), 3 (k,-i) — 오르는 쪽 = k 증가
     */
    static void esc(Line L, int x, int z, int u, int aLo, int uBot, int sgn, int y, short[] col) {
        int sc = L.along(x, z) - u, f, ox, oz;
        if (L.ns) { f = sgn < 0 ? 2 : 0; ox = L.c + aLo + (sgn < 0 ? 1 : 0); oz = sc + uBot; }
        else { f = sgn < 0 ? 1 : 3; oz = L.c + aLo + (sgn < 0 ? 0 : 1); ox = sc + uBot; }
        Obj.put(col, MIN_Y, Obj.ESCALATOR, f, ox, y, oz, x, z);
    }

    static void bench(Line L, int x, int z, int a, int u, int u0, int y, short[] col, int f) {
        int al0 = L.along(x, z) - u + u0;
        int ac = a;
        int[][] cells = L.ns ? new int[][]{{L.c + ac, al0}, {L.c + ac, al0 + 1}} : new int[][]{{al0, L.c + ac}, {al0 + 1, L.c + ac}};
        putAt(col, Obj.BENCH, f, cells, x, z, y);
    }
    static void put2(Line L, Obj.Kind k, int x, int z, int a, int u, int u0, int y, short[] col, int f) {
        int al0 = L.along(x, z) - u + u0;
        int[][] cells = L.ns ? new int[][]{{L.c + a, al0}, {L.c + a, al0 + 1}} : new int[][]{{al0, L.c + a}, {al0 + 1, L.c + a}};
        putAt(col, k, f, cells, x, z, y);
    }
    static void boardAlong(Line L, int x, int z, int a, int u, int u0, int y, short[] col) {
        int al0 = L.along(x, z) - u + u0;
        int[][] cells = L.ns ? new int[][]{{L.c + a, al0}, {L.c + a, al0 + 1}} : new int[][]{{al0, L.c + a}, {al0 + 1, L.c + a}};
        putAt(col, Obj.DEPARTURE_BOARD, L.ns ? 1 : 0, cells, x, z, y);
    }
    /** 칸 목록을 정확히 덮는 원점 (높이 y) */
    static void putAt(short[] col, Obj.Kind k, int f, int[][] cells, int x, int z, int y) {
        for (int[] o : cells) {
            boolean all = true;
            for (int[] q : cells) if (!Obj.covers(k, f, o[0], o[1], q[0], q[1])) { all = false; break; }
            if (all) { Obj.put(col, MIN_Y, k, f, o[0], y, o[1], x, z); return; }
        }
    }

    /**
     * B2 대합실 (|u| ≤ 14, 걸음 높이 50): 가운데 |u| ≤ 8 무료 구역 (B1 에서 내려오는 에스컬레이터 · 발매기 · 안내 데스크 · 노선도),
     * 개찰구 줄 |u| = 9, 유료 구역 10..14 (승강장으로 내려가는 에스컬레이터 꼭대기, 높은 홀을 내려다보는 유리 난간 |u| = 14)
     */
    static void b2(Line L, int x, int z, int a, int m, int u, short[] col, int fIn, boolean plus) {
        int au = Math.abs(u);
        // 에스컬레이터 B2 → B1: + 쪽 m 4..5 는 u -4 → +4 로, − 쪽은 반대로 오름 (가운데 아트리움에서 엇갈림)
        if ((m == 4 || m == 5) && au <= 4) { esc(L, x, z, u, plus ? 4 : -6, plus ? -4 : 4, plus ? 1 : -1, B2W, col); return; }
        if ((m == 2 || m == 7) && Math.floorMod(u, 4) == 2) set(col, B1F - 1, LANTERN_HANG);
        if (au == GATE) {                                                          // 개찰구 줄: 홀수 m 개찰구, 짝수 m 유리 칸막이
            if (m % 2 == 1) set(col, B2W, FARE_GATE[L.ns ? (u > 0 ? 0 : 2) : (u > 0 ? 3 : 1)]);
            else { set(col, B2W, GLASS_PANE); set(col, B2W + 1, GLASS_PANE); }
            return;
        }
        if (au == B2H && m >= 2) { set(col, B2W, GLASS_PANE); set(col, B2W + 1, GLASS_PANE); return; }   // 높은 승강장 홀 쪽 난간
        if (au == 12 && (m == 2 || m == 3)) boardAcross(L, x, z, a, u, B1F - 1, col);
        if (m != 9) return;
        if (plus) {
            if (u >= -7 && u <= -5) Obj.put(col, MIN_Y, Obj.TICKET_MACHINE, fIn, x, B2W, z, x, z);             // 발매기 3대
            if (u == 5 || u == 6) put2(L, Obj.ROUTE_MAP, x, z, a, u, 5, B2W + 1, col, fIn);
            if (au == 11 || au == 12) put2(L, Obj.ROUTE_MAP, x, z, a, u, u > 0 ? 11 : -12, B2W + 1, col, fIn);
        } else {
            if (au == 2 || au == 3) bench(L, x, z, a, u, u < 0 ? -3 : 2, B2W, col, fIn);
            if (u == 6 || u == 7) { int al0 = L.along(x, z) - u + 6;                                          // 역무 안내 데스크
                int[][] cells = L.ns ? new int[][]{{L.c + a, al0}, {L.c + a, al0 + 1}} : new int[][]{{al0, L.c + a}, {al0 + 1, L.c + a}};
                putAt(col, Obj.RECEPTION_DESK, fIn, cells, x, z, B2W); }
            if (au == 12) set(col, B2W + 1, SUBWAY_PANEL[fIn]);                                                 // 전력 제어반 (유료 구역)
        }
    }
    static void boardAcross(Line L, int x, int z, int a, int u, int y, short[] col) {
        int al = L.along(x, z);
        int a0 = a >= 0 ? 2 : -4;
        int[][] cells = L.ns ? new int[][]{{L.c + a0, al}, {L.c + a0 + 1, al}} : new int[][]{{al, L.c + a0}, {al, L.c + a0 + 1}};
        putAt(col, Obj.DEPARTURE_BOARD, L.ns ? 0 : 1, cells, x, z, y);
    }

    /** B1 (걸음 높이 56): 역 전체 길이의 연결 통로 — 가운데 아트리움(B2 로 내려가는 에스컬레이터), 거리 출입구 계단, 양 끝 상가, 끝은 닫힌 연결 통로 셔터 */
    static final String[] SHOP_KO = {"편의점", "카페", "서점", "약국", "옷가게", "분식", "휴대폰", "빵집"};
    static void b1(Sys s, Line L, int si, int x, int z, int a, int m, int u, short[] col, int fIn, boolean plus) {
        int au = Math.abs(u), sg = u >= 0 ? 1 : -1, K = s.k(L, si, plus, sg);
        if ((m == 2 || m == 6) && Math.floorMod(u, 5) == 0) set(col, MZC, Noise.rnd(x, 60, z, 2205) < 0.9 ? SEA_LANTERN : B_CEILING_TILE);
        if ((m == 3 || m == 6) && au <= 4) { set(col, MZ, GLASS_PANE); return; }                 // 아트리움 난간
        if ((m == 4 || m == 5) && u == (plus ? -5 : 5)) { set(col, MZ, GLASS_PANE); return; }
        if (m >= 7 && au >= 4 && au <= 13 + K) return;                                             // 출입구 계단 자리
        if (cvsAt(s, L, si, plus, sg) && m >= 3 && au >= cvsFrom(s, L, si)) { if (m >= 4 || cvsRack(au, cvsFrom(s, L, si))) { cvs(L, si, x, z, a, m, u, col, fIn, cvsFrom(s, L, si)); return; } }
        if (m >= 7 && au <= 29 && au >= shopFrom(K)) { shop(L, x, z, a, m, u, col, fIn, si, shopFrom(K)); return; }
        if (m == 6 && au <= 28 && au > shopFrom(K)) { bunsikBoard(L, si, x, z, m, u, col, fIn, plus, shopFrom(K)); phoneFront(L, si, x, z, m, u, col, fIn, plus, shopFrom(K)); }
        if (m == 9 && plus && (u == -1 || u == 0)) put2(L, Obj.ROUTE_MAP, x, z, a, u, -1, MZ + 1, col, fIn);
        if (m == 9 && !plus && (au == 1 || au == 2)) bench(L, x, z, a, u, u < 0 ? -2 : 1, MZ, col, fIn);
        if (m == 0 && Math.floorMod(u, 10) == 5 && au > 6 && au < 29) { set(col, MZ, B_SUBWAY_WHITE); set(col, MZ + 1, LINE_TILES[L.color]); }  // 가운데 낮은 안내 기둥
    }
    static int shopFrom(int K) { return Math.max(15, 15 + K); }

    /**
     * 역 편의점 (참고: 지하철역 편의점 외관 사진 · 편의점 평면/단면도) — 역마다 한 곳, B1 한쪽 끝 m 4..9 (상가 띠 대신).
     *  m 4 = 가게 앞: 유리창 · 열린 입구 2칸(가운데 쪽) · 간판 띠(연두 · 흰 칸 + 체인 간판 6칸), m 3 = 통로에 내놓은 과자 진열대
     *  매장 (au 시작 +1 .. 24): 입구 옆 카운터(POS · 담배장 · 직원 통로) · 창가 간이 테이블(m 5) · 가운데 곤돌라 섬 두 개(m 7) ·
     *  뒷벽 노출 냉장 · 음료 냉장(m 9) · 안쪽 벽 음료 냉장(au 25) / 칸막이(au 26, 문 m 7) 너머 창고(au 27..30: 팔레트 선반 · 상자 · 손수레)
     */
    /** 매장 ↔ 창고 칸막이 자리 (|u|), 창고 = 그 너머 ~ 30 */
    static final int CVS_WALL = 26;
    static int cvsHash(Line L, int si) { return Noise.hash(L.c, si, 77, 2209); }
    /** 이 쪽(+/−) · 이 끝(u 부호)에 편의점이 있나 — 출입구 계단이 길어 자리가 모자라면 없음 */
    static boolean cvsAt(Sys s, Line L, int si, boolean plus, int sg) {
        int h = cvsHash(L, si);
        boolean p = (h & 1) == 0; int e = (h & 2) == 0 ? 1 : -1;
        return p == plus && e == sg && cvsFrom(s, L, si) <= 18;
    }
    static int cvsFrom(Sys s, Line L, int si) {
        int h = cvsHash(L, si);
        return shopFrom(s.k(L, si, (h & 1) == 0, (h & 2) == 0 ? 1 : -1));
    }
    static boolean cvsRack(int au, int au0) { int lx = au - au0; return lx >= 3 && lx <= 8 && lx != 5 && lx != 6; }
    static int cvsChain(Line L, int si) { return (cvsHash(L, si) >>> 4) & 3; }
    /** u 방향으로 n 칸 줄지은 오브젝트 (u0 = u 가 가장 작은 칸) */
    static void putRow(Line L, Obj.Kind k, int x, int z, int a, int u, int u0, int n, int y, short[] col, int f) {
        int al0 = L.along(x, z) - u + u0;
        int[][] cells = new int[n][];
        for (int i = 0; i < n; i++) cells[i] = L.ns ? new int[]{L.c + a, al0 + i} : new int[]{al0 + i, L.c + a};
        putAt(col, k, f, cells, x, z, y);
    }
    static void cvs(Line L, int si, int x, int z, int a, int m, int u, short[] col, int fIn, int au0) {
        int au = Math.abs(u), sg = u >= 0 ? 1 : -1, lx = au - au0, end = CVS_WALL - 1 - au0;
        int fFar = L.ns ? (sg > 0 ? 2 : 0) : (sg > 0 ? 1 : 3), fNear = (fFar + 2) % 4, fOut = (fIn + 2) % 4;
        int chain = cvsChain(L, si);
        if (m == 3) { Obj.put(col, MIN_Y, Obj.STORE_SHELF, fIn, x, MZ, z, x, z); return; }        // 통로에 내놓은 과자 진열대
        if (lx == 0 || au == 31) { for (int y = MZ; y < MZC; y++) set(col, y, B_SUBWAY_WHITE); return; }   // 가운데 쪽 옆벽
        if (m == 4) {                                                                            // 가게 앞
            if (au >= CVS_WALL) { for (int y = MZ; y < MZC; y++) set(col, y, B_SUBWAY_WHITE); set(col, MZC - 1, CVS_LIME); return; }
            boolean door = lx == 1 || lx == 2;
            for (int y = MZ; y <= MZ + 2; y++) set(col, y, door ? AIR : GLASS_PANE);
            if (lx >= 3 && lx <= 8) {                                                            // 체인 간판 (6칸)
                int u0 = sg > 0 ? au0 + 3 : -(au0 + 8);
                putRow(L, Obj.STORE_SIGN[chain], x, z, a, u, u0, 6, MZC - 1, col, fIn);
            } else set(col, MZC - 1, lx % 3 == 0 ? CVS_WHITE : CVS_LIME);
            return;
        }
        // 매장 · 창고 바닥
        set(col, B1F, chain == 1 ? B_VINYL_TILE_GREEN : chain == 2 ? B_HARDWOOD_OAK : chain == 3 ? B_CERAMIC_TILE : B_VINYL_TILE);
        set(col, MZC, B_CEILING_TILE);
        if (au == CVS_WALL) {                                                                          // 창고 칸막이 (문 m 7)
            for (int y = MZ; y < MZC; y++) set(col, y, m == 7 && y <= MZ + 1 ? AIR : B_SUBWAY_WHITE);
            return;
        }
        if (au > CVS_WALL) {                                                                          // 창고
            set(col, B1F, CONC_G);
            if (m == 7 && au == 29) set(col, MZC, SEA_LANTERN);
            if (m == 9 && (au == 28 || au == 29)) { putRow(L, Obj.PALLET_RACK, x, z, a, u, sg > 0 ? 28 : -29, 2, MZ, col, fIn); return; }
            if (au == 30 && m >= 5 && m <= 8) { set(col, MZ, CARDBOARD_BOXES[0]); if (m != 7 && Noise.rnd(x, MZ, z, 2211) < 0.6) set(col, MZ + 1, CARDBOARD_BOXES[0]); return; }
            if (m == 5 && au == 29) Obj.put(col, MIN_Y, Obj.HAND_TRUCK, fIn, x, MZ, z, x, z);
            return;
        }
        if ((m == 6 || m == 8) && lx % 2 == 0) set(col, MZC, Noise.rnd(x, 60, z, 2212) < 0.85 ? SEA_LANTERN : B_CEILING_TILE);   // 매장 조명
        if (lx <= 3) {                                                                           // 입구 옆 카운터
            if (m == 9) Obj.put(col, MIN_Y, Obj.CIGARETTE_CABINET, fIn, x, MZ, z, x, z);
            else if (m == 7) Obj.put(col, MIN_Y, lx == 2 ? Obj.POS_COUNTER : lx == 3 ? Obj.STORE_COUNTER : Obj.STORE_COUNTER_PLAIN, fIn, x, MZ, z, x, z);
            else if (m == 5 && lx == 3) set(col, MZ, BASKET_STACK[fIn]);
            return;
        }
        if (lx == end) { Obj.put(col, MIN_Y, Obj.DRINK_COOLER, fNear, x, MZ, z, x, z); return; }     // 안쪽 벽 음료 냉장
        if (m == 9) { Obj.put(col, MIN_Y, lx <= 6 ? Obj.OPEN_CASE : Obj.DRINK_COOLER, fIn, x, MZ, z, x, z); return; }   // 뒷벽 노출 냉장 · 음료 냉장
        if (m == 5 && lx >= 5 && lx <= end - 2) { Obj.put(col, MIN_Y, Obj.STORE_COUNTER_PLAIN, fOut, x, MZ, z, x, z); return; }   // 창가 간이 테이블
        if (m == 7 && lx >= 5 && lx <= end - 2) {                                                // 가운데 곤돌라 섬 (길면 두 개)
            int last = end - 2, mid = last - 5 >= 6 ? (5 + last) / 2 : -1;
            if (lx == mid) return;
            boolean e0 = lx == 5 || lx == mid + 1, e1 = lx == last || lx == mid - 1;
            if (e0) Obj.put(col, MIN_Y, Obj.GONDOLA_END, fNear, x, MZ, z, x, z);
            else if (e1) Obj.put(col, MIN_Y, Obj.GONDOLA_END, fFar, x, MZ, z, x, z);
            else Obj.put(col, MIN_Y, Obj.GONDOLA_SHELF, lx % 2 == 0 ? fIn : fOut, x, MZ, z, x, z);
        }
    }
    /** 상가 한 칸 = 5칸 (u 29 에서 가운데 쪽으로): 칸막이 · 유리 가게 앞 · 문 · 간판 띠 · 안쪽 진열대 */
    static int shopKind(Line L, int si, int u, boolean plus) { return Noise.hash(L.c, si * 64 + (29 - Math.abs(u)) / 5, (u > 0 ? 2 : 0) + (plus ? 1 : 0), 2207) & 7; }
    static void shop(Line L, int x, int z, int a, int m, int u, short[] col, int fIn, int si, int from) {
        int au = Math.abs(u), pos = (29 - au) % 5;
        if (pos == 4 || au == 29 || au == from) {                                  // 칸막이 벽 (가게 사이 · 양 끝)
            for (int y = MZ; y < MZC; y++) set(col, y, B_SUBWAY_WHITE);
            return;
        }
        if (shopKind(L, si, u, a >= 0) == BUNSIK && bunsik(L, x, z, a, m, u, col, fIn, from)) return;
        if (shopKind(L, si, u, a >= 0) == PHONE && phone(L, x, z, a, m, u, col, fIn, from)) return;
        if (m == 7) {                                                              // 가게 앞: 유리 · 문 · 간판 띠
            if (pos != 1) for (int y = MZ; y <= MZ + 2; y++) set(col, y, GLASS_PANE);
            set(col, MZC - 1, B_METAL_PANEL_DARK);
            return;
        }
        if (m == 9) {
            Obj.Kind[][] K = {{Obj.SHOP_COUNTER, Obj.CUBE_SHELF, Obj.CUBE_SHELF, Obj.ORDER_KIOSK}, {Obj.CAFE_COUNTER, Obj.PASTRY_CASE, Obj.KITCHEN_PASS, Obj.LOUNGE_CHAIR},
                    {Obj.BOOK_SHELF, Obj.BOOK_SHELF, Obj.SHOP_COUNTER, Obj.BOOK_SHELF}, {Obj.BEAUTY_SHELF, Obj.SHOP_COUNTER, Obj.BEAUTY_SHELF, Obj.CUBE_SHELF},
                    {Obj.CLOTHES_WALL, Obj.FULL_MIRROR, Obj.CLOTHES_WALL, Obj.FITTING_ROOM}, {Obj.KITCHEN_PASS, Obj.CAFE_COUNTER, Obj.ORDER_KIOSK, Obj.LOUNGE_CHAIR},
                    {Obj.TV_WALL, Obj.SHOP_COUNTER, Obj.ACCESSORY_STAND, Obj.CUBE_SHELF}, {Obj.PASTRY_CASE, Obj.PASTRY_CASE, Obj.SHOP_COUNTER, Obj.CAFE_COUNTER}};
            Obj.put(col, MIN_Y, K[shopKind(L, si, u, a >= 0)][pos], fIn, x, MZ, z, x, z);
        }
    }

    /**
     * 분식집 '빨간솥 분식' (요구 #172, 가상 체인): 가게 칸 폭(2~4)에 맞춘 간판 띠(로고 · 상호 · 메뉴 띠) ·
     *  뒷줄 = 김밥 말이대 · 떡볶이/어묵 조리대(2칸) · 튀김 진열대, 그 위 벽 메뉴판(2칸), 가운데 천장 등, 가게 앞 통로 입간판(m 6, 문 반대쪽)
     */
    static final int BUNSIK = 5;
    /** 이 가게 칸의 안쪽 칸 범위 |u| [lo, hi] (칸막이 제외) */
    static int[] shopCells(int au, int from) { int b = (29 - au) / 5; return new int[]{Math.max(from + 1, 26 - 5 * b), Math.min(28, 29 - 5 * b)}; }
    static boolean bunsik(Line L, int x, int z, int a, int m, int u, short[] col, int fIn, int from) {
        int au = Math.abs(u), sg = u >= 0 ? 1 : -1, pos = (29 - au) % 5;
        int[] c = shopCells(au, from); int lo = c[0], hi = c[1], n = hi - lo + 1;
        if (m == 7) {                                                              // 가게 앞: 유리 · 문 · 간판 띠
            if (pos != 1) for (int y = MZ; y <= MZ + 2; y++) set(col, y, GLASS_PANE);
            if (n >= 2) putRow(L, n >= 4 ? Obj.BUNSIK_SIGN_4 : n == 3 ? Obj.BUNSIK_SIGN_3 : Obj.BUNSIK_SIGN_2, x, z, a, u, sg > 0 ? lo : -hi, Math.min(4, n), MZC - 1, col, fIn);
            else set(col, MZC - 1, B_METAL_PANEL_DARK);
            return true;
        }
        if (m == 8) { if (au == (lo + hi) / 2) set(col, MZC, SEA_LANTERN); return true; }   // 가게 천장 등
        if (m != 9) return false;
        int g0 = n >= 4 ? lo + 1 : lo;                                             // 떡볶이 조리대 두 칸 [g0, g0+1]
        if (n >= 2 && au >= g0 && au <= g0 + 1) {
            int u0 = sg > 0 ? g0 : -(g0 + 1);
            putRow(L, Obj.BUNSIK_GRIDDLE, x, z, a, u, u0, 2, MZ, col, fIn);
            putRow(L, Obj.BUNSIK_MENU, x, z, a, u, u0, 2, MZ + 2, col, fIn);
            return true;
        }
        if (n == 1 || (n >= 3 && au == hi) || (n >= 4 && au == lo)) {
            boolean fry = n >= 4 && au == hi;
            Obj.put(col, MIN_Y, fry ? Obj.FRY_CASE : Obj.KIMBAP_STATION, fIn, x, MZ, z, x, z);
        }
        return true;
    }
    /** 분식집 앞 통로 입간판 (m 6, 문 반대쪽 끝 칸) */
    static void bunsikBoard(Line L, int si, int x, int z, int m, int u, short[] col, int fIn, boolean plus, int from) {
        int au = Math.abs(u);
        if (m != 6 || au <= from || au >= 29 || (29 - au) % 5 == 4) return;
        if (shopKind(L, si, u, plus) != BUNSIK) return;
        int[] c = shopCells(au, from);
        if (c[1] - c[0] >= 1 && au == c[0]) Obj.put(col, MIN_Y, Obj.BUNSIK_ABOARD, fIn, x, MZ, z, x, z);
    }

    /**
     * 휴대폰 매장 '폰마루' (요구 #183, 가상 통신 3사 누리텔 · 온새모바일 · 다솜5G 의 통합 매장 — 참고 tools/reference/subway_phone_shop):
     *  m 7 가게 앞 = 유리 · 문 · 칸 폭(2~4)에 맞춘 간판 띠(폰마루 로고 · 3사 칩 · 서비스 띠)
     *  m 9 뒷줄 = 유리 진열장(폰 줄) 모든 칸 + 그 위 벽 진열대(케이스 · 시연폰 · 회사 머리띠, 칸마다 3사 돌아가며)
     *  m 8 = 끝 칸(문에서 먼 쪽) 가입 상담 테이블 · 그 옆 중고폰 매입대(3칸 이상) · 문 쪽 끝 칸 위 '공짜폰!' 걸이 · 가운데 천장 등
     *  m 6 가게 앞 통로 = 섬 매대(폰 계단 진열 + 광고등 기둥, 끝 칸) · 알뜰유심 세움 배너(다른 끝 칸, 3칸 이상)
     */
    static final int PHONE = 6;
    static boolean phone(Line L, int x, int z, int a, int m, int u, short[] col, int fIn, int from) {
        int au = Math.abs(u), sg = u >= 0 ? 1 : -1, pos = (29 - au) % 5;
        int[] c = shopCells(au, from); int lo = c[0], hi = c[1], n = hi - lo + 1;
        if (m == 7) {                                                              // 가게 앞: 유리 · 문 · 간판 띠
            if (pos != 1) for (int y = MZ; y <= MZ + 2; y++) set(col, y, GLASS_PANE);
            if (n >= 2) putRow(L, n >= 4 ? Obj.PHONE_SIGN_4 : n == 3 ? Obj.PHONE_SIGN_3 : Obj.PHONE_SIGN_2, x, z, a, u, sg > 0 ? lo : -hi, Math.min(4, n), MZC - 1, col, fIn);
            else set(col, MZC - 1, B_METAL_PANEL_DARK);
            return true;
        }
        if (m == 8) {
            if (au == (lo + hi) / 2) set(col, MZC, SEA_LANTERN);                  // 가게 천장 등
            if (n >= 2 && au == hi) Obj.put(col, MIN_Y, Obj.PHONE_HANGING, fIn, x, MZ + 2, z, x, z);          // '공짜폰!' 걸이 (유리창 위로 보임)
            if (n >= 3 && au == lo) Obj.put(col, MIN_Y, Obj.PHONE_DESK, fIn, x, MZ, z, x, z);                 // 가입 상담 테이블
            if (n >= 3 && au == lo + 1 && pos != 1) Obj.put(col, MIN_Y, Obj.PHONE_BUYBACK, fIn, x, MZ, z, x, z);   // 중고폰 매입대
            return true;
        }
        if (m != 9) return false;
        Obj.put(col, MIN_Y, Obj.PHONE_SHOWCASE, fIn, x, MZ, z, x, z);                 // 유리 진열장
        Obj.Kind[] W = {Obj.PHONE_WALL_NURI, Obj.PHONE_WALL_ONSAE, Obj.PHONE_WALL_DASOM};
        Obj.put(col, MIN_Y, W[Math.floorMod(au - lo, 3)], fIn, x, MZ + 1, z, x, z);   // 벽 진열대 (3사 돌아가며)
        return true;
    }
    /** 휴대폰 매장 앞 통로 (m 6): 섬 매대 (문 반대쪽 끝 칸) · 세움 배너 (다른 끝 칸) */
    static void phoneFront(Line L, int si, int x, int z, int m, int u, short[] col, int fIn, boolean plus, int from) {
        int au = Math.abs(u);
        if (m != 6 || au <= from || au >= 29 || (29 - au) % 5 == 4) return;
        if (shopKind(L, si, u, plus) != PHONE) return;
        int[] c = shopCells(au, from);
        if (au == c[0]) Obj.put(col, MIN_Y, Obj.PHONE_KIOSK, fIn, x, MZ, z, x, z);
        else if (c[1] - c[0] >= 2 && au == c[1]) Obj.put(col, MIN_Y, Obj.PHONE_STANDEE, fIn, x, MZ, z, x, z);
    }

    /** 거리 출입구: + 쪽 반은 u 5..12 (u=12 가 인도 높이 바로 아래 첫 단), 대합실 쪽(u=4)으로 내려감 */
    static void stairs(Sys s, Line L, int si, int x, int z, int a, int m, int u, short[] col) {
        int au = Math.abs(u), sg = Integer.signum(u);
        int K = s.k(L, si, a >= 0, sg), top = 12 + K;                         // v4: 인도가 높으면 계단을 바깥으로 K 칸 더 (빈 틈은 gap() 이 채움)
        boolean step = m == 8 || m == 9;
        if (au >= 5 && au <= top) {
            if (step) {
                int k = 13 - au, y = G - k;                                       // k=1..8, 디딤 블록 y 63..56 (늘린 칸은 G 이상 = 틈 안)
                for (int yy = SCEIL; yy < Math.min(y, G); yy++) set(col, yy, B_SUBWAY_WHITE);
                if (y < G) set(col, y, L.ns ? (sg > 0 ? SB_STAIR_S : SB_STAIR_N) : (sg > 0 ? SB_STAIR_E : SB_STAIR_W));
                for (int yy = Math.max(y + 1, SCEIL); yy <= G + 3; yy++) if (yy > y) set(col, yy, AIR);
            } else {                                                              // 옆벽 (m 7, 10) + 지상 난간
                for (int yy = MZ; yy <= G - 1; yy++) set(col, yy, B_SUBWAY_WHITE);
                if (au == 9) set(col, G - 3, SEA_LANTERN);                                // 계단 벽 등
                set(col, G, SIDEWALK); set(col, G + 1, RAILING);
                for (int yy = G + 2; yy <= G + 3; yy++) if (get(col, yy) != AIR) set(col, yy, AIR);
            }
            return;
        }
        if (au == 4 && step) { set(col, G + 1, RAILING); }                          // 계단 아래 끝 위쪽 난간
        if (au == 4 && (m == 7 || m == 10)) set(col, G + 1, RAILING);
        if (au == top + 1 && m == 10) Obj.put(col, MIN_Y, Obj.SUBWAY_SIGN, inwardRoad(L, a), x, G + 1, z, x, z);   // 입구 기둥
        if (au == top + 1 && step) for (int yy = G + 1; yy <= G + 3; yy++) if (get(col, yy) != AIR) set(col, yy, AIR);
    }
    /**
     * v4: 지하철 열의 '틈' — 지하 부분(가상 G−1 이하, sub 만큼 올림)과 지상 부분(가상 G 이상, 그 칸 도로 높이만큼 올림) 사이 k 칸.
     * out[i] = 세계 y (G + sub + i) 의 블록. 보통은 흙·돌, 출입구 계단 자리는 이어지는 계단·벽.
     */
    public static void gap(Urban.Ctx c, int x, int z, int k, short[] out) {
        java.util.Arrays.fill(out, 0, k, STONE);
        Sys s = sys(c);
        for (Line L : s.lines) {
            if (!covers(L, x, z)) continue;
            int a = L.across(x, z), al = L.along(x, z), m = a >= 0 ? a : -a - 1;
            int si = L.station(al);
            if (si < 0 || m < 7 || m > 10) continue;
            int u = al - L.st[si], au = Math.abs(u), sg = Integer.signum(u);
            int K = s.k(L, si, a >= 0, sg), top = 12 + K;
            if (au < 5 || au > top) continue;
            if (m == 8 || m == 9) {
                int sy = au - 13;                                               // 계단 디딤 (틈 안 위치), 음수면 지하 부분
                for (int i = 0; i < k; i++) out[i] = i < sy ? B_SUBWAY_WHITE : i == sy ? (L.ns ? (sg > 0 ? SB_STAIR_S : SB_STAIR_N) : (sg > 0 ? SB_STAIR_E : SB_STAIR_W)) : AIR;
            } else for (int i = 0; i < k; i++) out[i] = B_SUBWAY_WHITE;
        }
    }
    static int inwardRoad(Line L, int a) { return inward(L, a >= 0); }

    /**
     * 종착역 열차 (참고: 흰 차체 + 파란 띠 + 유선형 앞머리, 오리지날) — m 은 열차 안 가로 1..5 (세계 m 5..9, 1 = 승강장 쪽): 세 량 (u -17..-7, -5..5, 7..17, 길이 11),
     * 양 끝 앞머리 두 칸 (u -19..-18, 18..19). 대차 = 각 차 2·8번째 칸. 차체는 바닐라 블록이라 Create 없이도 멈춘 열차로 보이고,
     * Create 가 있으면 대차·운전대·문·좌석 + 슈퍼 글루(장식 단계)로 조립 가능.
     */
    static final int[] CAR0 = {-17, -5, 7};
    static void train(Line L, int m, int u, short[] col) {
        int au = Math.abs(u);
        if (au > 19) return;
        int car = -1, o = 0;
        for (int i = 0; i < 3; i++) if (u >= CAR0[i] && u <= CAR0[i] + 10) { car = i; o = u - CAR0[i]; }
        int out = L.ns ? (u < 0 ? 0 : 2) : (u < 0 ? 3 : 1);                       // 바깥(앞머리) 쪽
        if (au >= 18) { nose(L, m, au, out, col); return; }
        if (au == 6) {                                                                // 차 사이 연결 통로 (주름 통로, 앞 차에 붙음)
            if (m < 2 || m > 4) return;
            set(col, T + 2, CR_CASING);
            set(col, T + 5, B_METAL_PANEL_DARK);
            if (m != 3) { set(col, T + 3, B_METAL_PANEL_DARK); set(col, T + 4, B_METAL_PANEL_DARK); }
            return;
        }
        if (car < 0) return;
        if (m == 3 && (o == 2 || o == 8)) set(col, T + 1, L.ns ? CR_BOGEY_Z : CR_BOGEY_X);
        boolean side = m == 1 || m == 5;
        set(col, T + 2, side ? TR_STRIPE : CR_CASING);
        set(col, T + 5, side ? TR_ROOF_EDGE : (m == 3 && (o == 2 || o == 5 || o == 8) ? TR_LIGHT : TR_ROOF));      // 객실 천장 등
        boolean end = o == 0 || o == 10;
        int doorF = inward(L, true);                                                  // 승강장 쪽 (섬식: 가운데 쪽)
        if (side) {
            if (m == 1 && (o == 3 || o == 7)) { set(col, T + 3, CR_DOOR_L[doorF]); set(col, T + 4, CR_DOOR_U[doorF]); return; }
            set(col, T + 3, TR_BODY);
            set(col, T + 4, end || o == 5 ? TR_BODY : TR_WIN);
            return;
        }
        boolean cab = (car == 0 && o == 0) || (car == 2 && o == 10);
        if (end && !cab) {                                                            // 안쪽 끝: 가운데는 통로 문 (트임)
            if (m == 3) return;
            set(col, T + 3, TR_BODY); set(col, T + 4, TR_BODY); return;
        }
        if (cab && m == 3) { set(col, T + 3, CR_CONTROLS[out]); return; }
        if (cab) return;
        if ((m == 2 || m == 4) && o != 3 && o != 7 && o != 2 && o != 8) set(col, T + 3, CR_SEAT);
    }
    /** 앞머리: 18 = 운전실 앞 유리, 19 = 코 (가운데 세 칸, 전조등) */
    static void nose(Line L, int m, int au, int out, short[] col) {
        if (au == 18) {
            set(col, T + 2, m == 1 || m == 5 ? TR_STRIPE : TR_BODY);
            set(col, T + 3, TR_BODY);
            set(col, T + 4, m == 1 || m == 5 ? TR_BODY : TR_WIN);
            set(col, T + 5, m == 1 || m == 5 ? AIR : TR_NOSE[(out + 2) % 4]);
            return;
        }
        if (m < 2 || m > 4) return;
        set(col, T + 2, m == 3 ? TR_STRIPE : TR_LIGHT);
        set(col, T + 3, TR_NOSE[(out + 2) % 4]);
    }

    // ------------------------------------------------------------------ 조회 (장식·소품 피하기·제어반)
    /** 인도 소품을 두면 안 되는 곳 (출입구 계단 둘레) */
    public static boolean reserved(Urban.Ctx c, int x, int z) {
        Sys s = sys(c);
        for (Line L : s.lines) {
            int a = L.across(x, z), al = L.along(x, z);
            if (a < -12 || a > 11 || al < L.a0 || al > L.a1) continue;
            int si = L.station(al);
            if (si < 0) continue;
            int u = al - L.st[si], au = Math.abs(u);
            if (au >= 2 && au <= 16 + s.k(L, si, a >= 0, Integer.signum(u)) && (a >= 6 || a <= -7)) return true;
        }
        return false;
    }
    /** 이 열에 지하철 구조물이 있는지 (북미 도시를 올릴 때 땅속 빈 공간을 메우지 않게) */
    public static boolean covers(Urban.Ctx c, int x, int z) {
        Sys s = sys(c);
        for (Line L : s.lines) if (covers(L, x, z)) return true;
        return false;
    }
    /** (x, z) 를 지나는 노선 */
    public static Line lineAt(Sys s, int x, int z) {
        for (Line L : s.lines) if (covers(L, x, z)) return L;
        return null;
    }
    /** 장식: 이 열이 표지판 자리면 [글줄..], 아니면 null. out[0]=y(가상), out[1]=방향(0북1동2남3서) */
    public static String[] signAt(Sys s, int x, int z, int[] out) {
        for (Line L : s.lines) {
            if (!covers(L, x, z)) continue;
            int a = L.across(x, z), al = L.along(x, z), m = a >= 0 ? a : -a - 1;
            int si = L.station(al);
            if (si < 0) continue;
            int u = al - L.st[si], au = Math.abs(u);
            if (au >= ST_HALF) continue;
            boolean plus = a >= 0;
            int out_ = (inward(L, plus) + 2) % 4;
            String next = si + 1 < L.st.length ? L.names[si + 1] : L.names[Math.max(0, si - 1)];
            if (m == 1 && plus && u == 12 && L.terminal(si)) {                       // 열차 조립 안내 (기둥)
                out[0] = 46; out[1] = out_;
                return new String[]{"[Create] 열차", "역 블록을 선로에", "설치 후 조립", "(Assemble)"};
            }
            if (m == 1 && (au == 4 || au == 28 || u == -12)) {                     // B3 승강장 기둥 역 이름판 (선로 쪽)
                out[0] = 46; out[1] = out_;
                return new String[]{L.names[si], COLOR_NAME[L.color] + " LINE", "B3 승강장", "> " + next};
            }
            if (m == 9 && plus && u == 0) {                                         // B2 대합실 안내
                out[0] = B2W + 1; out[1] = inward(L, true);
                return new String[]{L.names[si], "B2 대합실", "<- 승강장 B3 ->", "출구 B1 ^"};
            }
            if (m == 9 && plus && u == 2) {                                         // B1 연결 통로 안내
                out[0] = MZ + 1; out[1] = inward(L, true);
                return new String[]{L.names[si], COLOR_NAME[L.color] + " LINE", "B2 대합실 v", "출구 1-4 ^"};
            }
            if (m == 6 && au <= 29) {                                               // 상가 간판 (가게 앞 간판 띠에 붙음)
                int K = s.k(L, si, plus, u >= 0 ? 1 : -1), from = shopFrom(K), pos = (29 - au) % 5;
                if (au >= from && au < 29 && pos == 2 && au != from && !cvsAt(s, L, si, plus, u >= 0 ? 1 : -1) && shopKind(L, si, u, plus) != BUNSIK && shopKind(L, si, u, plus) != PHONE) {   // 분식집 · 휴대폰 매장은 간판 띠에 상호가 있음
                    out[0] = MZC - 1; out[1] = inward(L, plus);
                    return new String[]{"", SHOP_KO[shopKind(L, si, u, plus)], "", ""};
                }
            }
        }
        return null;
    }
    /** 열차 한 량의 상자 [x0, y0, z0, x1, y1, z1] (가상 y) — 이 열이 그 차의 최소 모서리일 때만 */
    public static int[] carAt(Sys s, int x, int z) {
        for (Line L : s.lines) {
            if (!covers(L, x, z)) continue;
            int a = L.across(x, z), al = L.along(x, z);
            int si = L.station(al);
            if (si < 0 || !L.terminal(si) || a != 5) continue;
            int u = al - L.st[si];
            int len;
            if (u == -19) len = 14; else if (u == -5) len = 12; else if (u == 7) len = 13; else continue;     // 앞머리·뒤 연결 통로 포함
            int x0 = L.ns ? L.c + 5 : al, z0 = L.ns ? al : L.c + 5;
            int x1 = L.ns ? L.c + 9 : al + len - 1, z1 = L.ns ? al + len - 1 : L.c + 9;
            return new int[]{x0, T + 1, z0, x1, T + 5, z1};
        }
        return null;
    }
    /** 제어반: 이 노선 두 선로의 한 점씩 (가상 y) */
    public static int[][] trackSeeds(Line L) {
        int mid = (L.a0 + L.a1) / 2;
        return L.ns ? new int[][]{{L.c + TRK, T, mid}, {L.c - TRK - 1, T, mid}} : new int[][]{{mid, T, L.c + TRK}, {mid, T, L.c - TRK - 1}};
    }
}
