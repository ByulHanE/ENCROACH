package com.example.encroach.world.city;

import static com.example.encroach.world.city.Pal.*;

/**
 * '뉴 컬럼비아 격리 구역' 설계도 — 뉴욕 느낌 (이름·모양은 모두 가상).
 *
 *        브래큰(북부 주거)                 ← 북쪽 수로(할로 수로 → 동쪽 해협)
 *   팰리세이드 절벽 │ ┌─ 할로(연립주택) ─┐ │ 리지무어(주거·교외)
 *   허드슨식 큰 강  │ │ 웨스트·이스트게이트 │ 이스트 강
 *   포트 핼시(항만)  │ │  + 센트럴 대공원    │ 강변 공장지대
 *   공장지대        │ │ 미드타운(초고층)   │ 브룩헤이븐(연립주택·공원)
 *   홀리스 시티     │ │ 아이언웍스(로프트) │ 다운타운 브룩헤이븐
 *                  │ └ 익스체인지(금융가) ┘
 *                  ═══════ 남쪽 만 ═══════
 *                      스탠턴 섬(교외)
 *
 * 컬럼비아 섬(맨해튼 자리): 남북 대로가 길게, 동서 길이 촘촘한 격자 + 대각선 대로(브로드웨이 자리)
 * 다리: 이스트 강 3개 + 북쪽 큰 강 1개. 지하철은 남북 대로 아래.
 * 모든 계산은 좌표만으로 결정(시드 무관) — 어느 청크를 먼저 만들어도 이어 붙음.
 */
public final class CityPlan {
    private CityPlan() {}
    public static final int MIN_Y = -64, HEIGHT = 384, GROUND = 64, WATER_Y = 62;

    public enum District {
        MIDTOWN("midtown", 4, 1.8f, true), DOWNTOWN("downtown", 4, 1.6f, true), UPTOWN("uptown", 3, 1.3f, true),
        PARK("park", 3, 1.2f, false), CAPITOL("capitol", 2, 0.6f, true), HARBOR("harbor", 4, 1.5f, true),
        SUBURB("suburb", 2, 1.0f, true), ARCHE("arche", 5, 2.5f, true), HILLS("hills", 1, 0.6f, false),
        MOUNTAIN("mountain", 1, 0.5f, false), WILD("wild", 1, 0.7f, false), RIVER("river", 2, 1.0f, false), SEA("sea", 2, 1.0f, false);
        public final String id; public final int danger; public final float spawn; public final boolean urban;
        District(String id, int danger, float spawn, boolean urban) { this.id = id; this.danger = danger; this.spawn = spawn; this.urban = urban; }
    }

    // ------------------------------------------------------------------ 큰 배치
    public static final int CX0 = -3600, CX1 = 3000, CZ0 = -4300, CZ1 = 3900;          // 시가지 경계 (그 밖은 언덕·산)
    public static final int[] MALL_R = {-1100, 650, 1000, 850};                         // (Sites — 실제 도시의 내셔널 몰)
    public static final int NM = -3400, TIP = 2650;                                     // 섬 북쪽 끝 / 남쪽 끝 z
    public static final int PORT_Z0 = -800, PORT_Z1 = 1700, JQ = -1600;                // 서쪽 항만 부두 (반듯한 안벽)
    /** 격리 도시 도로 격자 (CityBuild.Q 와 같은 것) */
    static Net.Frame frame() { return Net.frame(0, 0, 5400, 7777, Net.QUARANTINE, false); }
    /** 공원: 격자 도로 가장자리에 맞춤 — [0] 섬 대공원, [1] 브룩헤이븐 공원 */
    static final int[][] PARKS = { snap(-200, -2350, 200, -1050), snap(1960, 2250, 2380, 2760) };
    static final int[] PARK_R = PARKS[0];
    /** 처음 들어오는 곳: 섬 대공원 남쪽 끝 잔디밭 (남쪽으로 미드타운 마천루가 보임) */
    public static int[] spawnPoint() { return TownGen.spawnPoint(); }
    private static int[] snap(int x0, int z0, int x1, int z1) {
        Net.Frame f = frame();
        return new int[]{edge(f.X, x0, true), edge(f.Z, z0, true), edge(f.X, x1, false), edge(f.Z, z1, false)};
    }
    /** 가장 가까운 길의 안쪽 가장자리 (lo=true: 길 동/남쪽 끝, false: 길 서/북쪽 끝) */
    private static int edge(Net.Axis a, int v, boolean lo) {
        int best = 0, bd = Integer.MAX_VALUE;
        for (int j = 0; j < a.c.length; j++) if (Math.abs(a.c[j] - v) < bd) { bd = Math.abs(a.c[j] - v); best = j; }
        return lo ? a.c[best] - a.w[best] / 2 + a.w[best] : a.c[best] - a.w[best] / 2;
    }

    // ------------------------------------------------------------------ 북미 대륙과 잇기
    /** 격리 도시 영역(뉴욕 자리) 안쪽 정도: 1 = 도시 설계도, 0.5 미만 = 북미 대륙(지형·다른 도시) */
    public static final int QX0 = -6500, QX1 = 4200, QZ0 = -6200, QZ1 = 5400;
    /** v4: 손으로 만든 평평한 격리 도시 설계도는 쓰지 않음 — 뉴욕 자리도 실제 지형 + 지형 맞춤 도시(TownGen). 항상 0 */
    public static double qw(int x, int z) { return 0; }
    static double qwLegacy(int x, int z) {
        double d = Math.min(Math.min(x - QX0, QX1 - x), Math.min(z - QZ0, QZ1 - z));
        return Noise.smooth(0, 1500, d + 120 * Noise.simplex(x / 700.0, z / 700.0));
    }
    /** 격리 도시 밖 한 열: 다른 도시·읍이면 도시 생성, 아니면 자연 지형 */
    public static int worldColumn(int x, int z, short[] col, boolean ores) {
        com.example.encroach.world.geo.Continent.Info in = com.example.encroach.world.geo.Continent.info(x, z);
        if (Arche.near(x, z)) return com.example.encroach.world.geo.Highways.carve(x, z, col, Arche.column(x, z, col, in, ores), in);   // v4: 아르케 제약 (세계마다 무작위 한 곳)
        com.example.encroach.world.geo.Places.City c = com.example.encroach.world.geo.Places.settlement(x, z);
        int g = c != null ? TownGen.column(x, z, c, in, col, ores) : com.example.encroach.world.geo.Continent.column(x, z, col, in);
        if (c == null) g = Airport.column(x, z, col, g, in);                 // v3 공항·진입로
        if (c == null) g = IndustrialPark.column(x, z, col, g, in);          // 요구 #185 도시 밖 산업단지·진입로
        g = com.example.encroach.world.geo.Highways.carve(x, z, col, g, in);
        return com.example.encroach.ic.IcGen.overlay(x, z, col, g);            // v10: 인터체인지 (고정 자리 · 월드 생성 때 미리)
    }
    /** 이 위치가 (어느 도시든) 시가지인지 — 청크 장식 방식 결정 */
    public static boolean urbanAt(int x, int z) {
        if (Arche.inside(x, z, 0)) return true;
        if (qw(x, z) >= 0.5) return district(x, z).urban && urban(x, z) > 0.98;
        return TownGen.urbanAt(x, z);
    }

    static boolean in(int x, int z, int[] r) { return x >= r[0] && x < r[2] && z >= r[1] && z < r[3]; }
    static boolean in(int x, int z, int x0, int z0, int x1, int z1) { return x >= x0 && x < x1 && z >= z0 && z < z1; }

    // ------------------------------------------------------------------ 물 (뉴욕식 강·만)
    static double bump(double v, double c, double r) { double t = (v - c) / r; return t * t < 1 ? (1 - t * t) * (1 - t * t) : 0; }
    /** 섬 북쪽 끝 (북쪽 수로의 남쪽 기슭) */
    public static double nm(double x) { return NM + 25 * Noise.simplex(x / 500.0, 4.4); }
    /** 섬 남쪽 끝: 0(z=1900)..1(TIP) — 둥근 끝, 가운데가 조금 서쪽으로 */
    static double tipS(double z) { return (z - 1900) / (double) (TIP - 1900); }
    static double tipC(double z) { return -180 * Math.max(0, Math.min(1, tipS(z))); }
    static double tipW(double z) { double s = Math.max(0, tipS(z)); return s >= 1 ? -60 : Math.sqrt(1 - s * s); }
    /** 섬 서쪽 기슭 (큰 강 쪽) — 북쪽은 조금 좁아지고 남쪽 끝은 둥글게 */
    public static double mw(double z) {
        double b = -850 + 9 * Noise.simplex(z / 600.0, 1.7);
        b = Noise.lerp(b, -640, Noise.smooth(-2800, -3420, z));
        double c = tipC(z), w = tipW(z);
        return w < 0 ? c + 60 : c + (b - c) * w;
    }
    /** 섬 동쪽 기슭 (이스트 강 쪽) — 남쪽에 불룩한 곳 하나, 북쪽 끝은 비스듬히 */
    public static double me(double z) {
        double b = 850 + 9 * Noise.simplex(z / 600.0, 2.9) + 110 * bump(z, 1250, 430);
        b = Noise.lerp(b, 420, Noise.smooth(-2600, -3420, z));
        double c = tipC(z), w = tipW(z);
        return w < 0 ? c - 60 : c + (b - c) * w;
    }
    /** 서쪽 땅(항만·절벽 쪽) 기슭: 항만 구간은 반듯한 안벽, 남쪽은 만으로 벌어짐 */
    public static double jw(double z) {
        double w = Noise.smooth(0, 200, Math.max(PORT_Z0 - z, z - PORT_Z1));
        double b = JQ + w * (28 * Noise.simplex(z / 700.0, 5.1) + 12 * Noise.simplex(z / 150.0, 0.4));
        return b - 0.45 * Math.max(0, z - 2350);
    }
    /** 북쪽 땅(브래큰) 서쪽 기슭 — 섬 위쪽 큰 강의 동쪽 기슭 */
    public static double bxw(double z) { return -1150 + 20 * Noise.simplex(z / 500.0, 8.8); }
    /** 동쪽 땅(리지무어·브룩헤이븐) 서쪽 기슭 — 남쪽은 만으로 벌어짐 */
    public static double bw(double z) { return 1290 + 14 * Noise.simplex(z / 550.0, 6.6) + 0.55 * Math.max(0, z - 2300); }
    /** 북쪽 수로의 남쪽 기슭: 섬 쪽은 좁은 수로, 동쪽은 넓은 해협 */
    static double nq(double x) { return nm(x) + 110 * Noise.smooth(1150, 1500, x); }
    /** 남쪽 만의 남쪽 기슭 (스탠턴 섬) */
    public static double sb(double x) { return 3500 + 70 * Noise.simplex(x / 700.0, 9.9); }

    /** 물 안쪽 정도: 양수 = 물(기슭에서 떨어진 거리쯤), 0 이하 = 땅 */
    public static double water(int x, int z) {
        double n = nm(x);
        double heast = z > n - 60 ? mw(z) : bxw(z);
        double h = Math.min(x - jw(z), heast - x);                                   // 서쪽 큰 강
        double e = Math.min(Math.min(x - me(z), bw(z) - x), z - (n - 120));           // 이스트 강
        double c = Math.min(Math.min(z - (n - 120), nq(x) - z), x - jw(z));           // 북쪽 수로·해협
        double w = Math.max(h, Math.max(e, c));
        w = Math.min(w, sb(x) - z);                                                   // 만은 남쪽 섬에서 끝남
        double q = qw(x, z);
        if (q < 1) w -= (1 - Noise.smooth(0.6, 0.92, q)) * 700;                       // 격리 구역 가장자리: 물이 대륙 쪽으로 잦아듦
        return w;
    }
    /** 바다(만·해협)인지 — 아니면 강 */
    static boolean seaType(int x, int z) { return z > 2350 || x > 1400 && z < nm(x) + 200; }
    public static boolean ocean(int x, int z) { return water(x, z) > 0 && seaType(x, z); }
    public static boolean river(int x, int z) { return water(x, z) > 0 && !seaType(x, z); }

    /** 땅덩이: 0 섬, 1 서쪽(항만), 2 북쪽, 3 동쪽, 4 남쪽 섬 */
    public static final int ISLAND = 0, WEST = 1, NORTH = 2, EAST = 3, SOUTH = 4;
    public static int land(int x, int z) {
        if (z > sb(x)) return SOUTH;
        double n = nm(x), j = jw(z);
        if (z < n - 60) return x < (j + bxw(z)) / 2 ? WEST : NORTH;                  // 물 위 칸은 가까운 기슭 쪽으로
        if (x < (j + mw(z)) / 2) return WEST;
        if (x > (me(z) + bw(z)) / 2 || x > 1150 && z < n + 200) return EAST;
        return ISLAND;
    }
    /** 동네 이름 (가상) — 들어서면 화면에 표시 */
    public static String neighborhood(int x, int z) {
        if (water(x, z) > 0) return seaType(x, z) ? (z > 2350 ? "Columbia Bay" : "Bracken Sound") : (x < mw(z) && z > nm(x) - 60 || x < bxw(z) ? "North River" : z < nm(x) ? "Harlow Channel" : "East River");
        int L = land(x, z);
        switch (L) {
            case ISLAND -> {
                if (in(x, z, PARK_R)) return "Commons Park";
                if (z < -2350) return "Harlow";
                if (z < -1050) return x < 0 ? "Upper Westgate" : "Upper Eastgate";
                if (z < 400) return "Midtown";
                if (z < 1550) return "Ironworks";
                return "Exchange District";
            }
            case WEST -> {
                if (hill(x, z) > 0.08) return "Palisade Ridge";
                if (z >= PORT_Z0 && z < PORT_Z1 && x > JQ - 1000) return "Port Halsey";
                if (z >= PORT_Z1) return "Hollis City";
                return x > -2700 ? "Weehaw Heights" : "Westfield";
            }
            case NORTH -> { return z > nm(x) - 700 ? "South Bracken" : "Bracken"; }
            case EAST -> {
                if (in(x, z, PARKS[1])) return "Brookhaven Park";
                if (z < -300) return x < bw(z) + 300 && z > -1900 ? "Ridgemoor Docks" : "Ridgemoor";
                if (Math.hypot(x - 1650, z - 1650) < 380) return "Downtown Brookhaven";
                if (z < 900 && x < bw(z) + 300) return "Drydock Yards";
                return x < bw(z) + 350 ? "Kingsferry Heights" : "Brookhaven";
            }
            default -> { return "Stanton Isle"; }
        }
    }

    // ------------------------------------------------------------------ 구역
    public static District district(int x, int z) {
        if (qw(x, z) < 0.5) return District.WILD;
        if (water(x, z) > 0) return seaType(x, z) ? District.SEA : District.RIVER;
        if (hill(x, z) > 0.08) return District.HILLS;
        for (int[] r : PARKS) if (in(x, z, r)) return District.PARK;
        if (urban(x, z) <= 0.5) return mountainMask(x, z) > 0.3 ? District.MOUNTAIN : District.WILD;
        switch (land(x, z)) {
            case ISLAND -> { return z < -1050 ? District.UPTOWN : z < 400 ? District.MIDTOWN : District.DOWNTOWN; }
            case WEST -> {
                if (z >= PORT_Z0 && z < PORT_Z1 && x > JQ - 1000) return District.HARBOR;
                if (z >= PORT_Z1 && x > jw(z) - 600) return District.DOWNTOWN;
                return x > -2600 ? District.UPTOWN : District.SUBURB;
            }
            case NORTH -> { return z > nm(x) - 1100 ? District.UPTOWN : District.SUBURB; }
            case EAST -> {
                if (x < bw(z) + 260 && z > -1900 && z < 900) return District.HARBOR;
                if (Math.hypot(x - 1650, z - 1650) < 380) return District.DOWNTOWN;
                return x > 2350 && z < 600 ? District.SUBURB : District.UPTOWN;
            }
            default -> { return District.SUBURB; }
        }
    }

    /** 격리 도시 시가지 구역 규칙 (Urban.Z) — 동네마다 건물 종류가 다르게 */
    static Urban.Z zone(int x, int z) {
        switch (land(x, z)) {
            case ISLAND -> {
                if (z < -2350) return Urban.Z.RES;                                     // 할로: 브라운스톤 연립 + 아파트 줄
                if (z < -1050) return Urban.Z.INNER;                                   // 공원 옆 전쟁 전 아파트
                if (z < 400) return Urban.Z.CORE;                                      // 미드타운
                if (z < 1550) return Urban.Z.INNER;                                    // 로프트 지구
                return Urban.Z.CORE;                                                   // 금융가
            }
            case WEST -> {
                if (z >= PORT_Z0 && z < PORT_Z1) return x > JQ - 330 ? Urban.Z.PORT : x > JQ - 1000 ? Urban.Z.INDUSTRIAL : x > -2600 ? Urban.Z.RES : Urban.Z.SUBURB;
                if (z >= PORT_Z1) return x > jw(z) - 600 ? Urban.Z.CORE : x > -2600 ? Urban.Z.INNER : Urban.Z.SUBURB;
                return x > -2600 ? Urban.Z.RES : Urban.Z.SUBURB;
            }
            case NORTH -> { return z > nm(x) - 600 ? Urban.Z.INNER : z > nm(x) - 1100 ? Urban.Z.RES : Urban.Z.SUBURB; }
            case EAST -> {
                if (x < bw(z) + 260 && z > -1900 && z < 900) return Urban.Z.INDUSTRIAL;
                if (Math.hypot(x - 1650, z - 1650) < 380) return Urban.Z.CORE;
                if (x > 2350 && z < 600) return Urban.Z.SUBURB;
                return Urban.Z.RES;
            }
            default -> { return Urban.Z.SUBURB; }
        }
    }
    /** 높이 분포 (0..1): 미드타운·금융가 두 봉우리, 강 건너 다운타운은 중간 */
    static double tall(int x, int z) {
        switch (land(x, z)) {
            case ISLAND -> {
                if (z >= -1050 && z < 400) return Math.max(0.15, 1 - Math.hypot(x * 0.8, z + 450) / 1100.0);
                if (z >= 1550) return 0.95 * Math.max(0.2, 1 - Math.hypot(x + 150, z - 2150) / 700.0);
                if (z >= -2350 && z < -1050) return 0.42;                             // 공원 옆 아파트
                return z >= 400 ? 0.2 : 0.3;                                          // 로프트 지구 / 할로
            }
            case WEST -> { return z >= PORT_Z1 ? 0.55 * Math.max(0.2, 1 - Math.hypot(x - jw(z) + 200, z - 2100) / 600.0) : 0.22; }
            case NORTH -> { return 0.2; }
            case EAST -> { return 0.45 * Math.max(0.2, 1 - Math.hypot(x - 1650, z - 1650) / 400.0); }
            default -> { return 0.3; }
        }
    }

    /** 도시 경계 안쪽 깊이에 따라 0(자연)~1(도시) */
    public static double urban(int x, int z) {
        double d = Math.min(Math.min(x - CX0, CX1 - x), Math.min(z - CZ0, CZ1 - z));
        return Noise.smooth(20, 160, d + 25 * Noise.simplex(x / 300.0, z / 300.0));
    }

    /** 팰리세이드 절벽 (서쪽 땅, 큰 강을 따라): 0..1 */
    public static double hill(int x, int z) {
        if (z < -2750 || z > -850) return 0;
        double d = jw(z) - x;                                                          // 기슭에서 안쪽으로
        if (d < 0 || d > 300) return 0;
        double along = Noise.smooth(-2750, -2550, z) * Noise.smooth(-850, -1050, z);
        return along * Noise.smooth(300, 200, d + 30 * Noise.simplex(z / 200.0, 3.1));
    }
    static double innerHill(int x, int z) { return hill(x, z); }

    /** 도시 밖 산의 정도 (0..1): 서쪽·북쪽은 높고 험하게, 남쪽은 구릉 */
    public static double mountainMask(int x, int z) {
        double out = Math.max(Math.max(CX0 - x, x - CX1), Math.max(CZ0 - z, z - CZ1));
        double m = Noise.smooth(-60, 380, out) * (0.7 + 0.3 * Noise.fbm(x / 1700.0, z / 1700.0, 2));
        m *= 1 - 0.6 * Noise.smooth(CZ1 - 200, CZ1 + 300, z);                         // 남쪽은 구릉
        m *= 1 - 0.7 * Noise.smooth(CX1 - 200, CX1 + 300, x);                         // 동쪽은 낮은 들판
        return Math.max(0, Math.min(1, m));
    }

    /** 자연 지형 높이(물 제외) */
    static double natural(int x, int z) {
        double wild = 67 + 11 * Noise.fbm(x / 420.0, z / 420.0, 4);
        double m = mountainMask(x, z);
        double h = wild;
        if (m > 0.001) {
            double ridge = Noise.ridged(x / 950.0, z / 950.0, 5);
            double mtn = 78 + 215 * Math.pow(ridge, 1.3) + 24 * Noise.fbm(x / 170.0, z / 170.0, 3);
            h = Math.min(296, Noise.lerp(wild, mtn, m));
        }
        double q = qw(x, z);
        if (q < 1) {                                                           // 가장자리: 북미 지형 높이로 이어짐
            com.example.encroach.world.geo.Continent.Info in = com.example.encroach.world.geo.Continent.info(x, z, new com.example.encroach.world.geo.Continent.Info());
            h = Noise.lerp(Math.max(in.ground, WATER_Y + 1), h, Noise.smooth(0.5, 1, q));
        }
        return h;
    }

    /** 땅 꼭대기 높이 (물이면 물 바닥) */
    public static int ground(int x, int z) {
        double w = water(x, z);
        if (w > 0) {
            boolean sea = seaType(x, z);
            double depth = Math.min(sea ? 34 : 16, (sea ? 4 : 5) + w * (sea ? 0.06 : 0.05));
            return (int) Math.round(WATER_Y - depth + 1.5 * Noise.simplex(x / 40.0, z / 40.0));
        }
        double u = urban(x, z);
        double h = Noise.lerp(natural(x, z), GROUND, u);
        if (w > -80 && u < 0.5) h = Noise.lerp(63, h, Noise.smooth(0, 80, -w));      // 물가로 갈수록 낮아짐
        double hl = hill(x, z);
        if (hl > 0) {                                                                  // 절벽: 기슭에서 가파르게, 위는 평평한 숲
            double d = jw(z) - x;
            double cliff = Noise.smooth(2, 26, d);
            h = Math.max(h, Noise.lerp(h, GROUND + 4 + 34 * cliff * (0.85 + 0.15 * Noise.ridged(x / 90.0, z / 90.0, 2)), hl));
        }
        for (int[] r : PARKS) if (in(x, z, r)) {                                       // 공원: 완만한 언덕 + 바위 노두
            double e = Math.min(Math.min(x - r[0], r[2] - x), Math.min(z - r[1], r[3] - z));
            h = GROUND + Noise.smooth(4, 24, e) * Math.max(0, 4.5 * Noise.fbm(x / 90.0, z / 90.0, 3) + 1.5 * rocks(x, z) / 6);
        }
        return (int) Math.round(h);
    }
    private static double rocks(int x, int z) {
        double r = Noise.fbm(x / 35.0, z / 35.0, 3);
        return r > 0.45 ? (r - 0.45) * 30 : 0;
    }

    // ------------------------------------------------------------------ 도로망
    /** 격자: 주기 x(px)·z(pz), 남북 대로 폭 aw, 동서 도로 폭 sw, 원점, 인도 폭 */
    public record Grid(int px, int pz, int aw, int sw, int ox, int oz, int side) {}
    public static final Grid NY = new Grid(120, 56, 18, 14, -9, -7, 3);
    public static final Grid DC = new Grid(150, 110, 22, 16, -11, -8, 4);
    public static final Grid SUB = new Grid(100, 70, 12, 12, -6, -6, 2);
    public static final Grid HAR = new Grid(170, 130, 16, 16, -8, -8, 3);

    public static Grid grid(District d) {
        return switch (d) {
            case MIDTOWN, DOWNTOWN, UPTOWN -> NY;
            case CAPITOL -> DC;
            case HARBOR -> HAR;
            case SUBURB -> SUB;
            default -> null;
        };
    }

    // 섬을 비스듬히 가로지르는 대각선 대로 (브로드웨이 자리): 북서 → 남동, 격자와 만나는 곳마다 삼각 광장
    static final double[][] DIAGONALS = {{-800, -2700, 300, 900}};
    public static double diagDist(int x, int z, int i) {
        double[] l = DIAGONALS[i];
        double dx = l[2] - l[0], dz = l[3] - l[1], len = Math.sqrt(dx * dx + dz * dz);
        double t = ((x - l[0]) * dx + (z - l[1]) * dz) / (len * len);
        if (t < 0 || t > 1) return 1e9;
        return Math.abs((x - l[0]) * dz - (z - l[1]) * dx) / len;
    }
    static int diagonalFor(District d) { return d == District.UPTOWN || d == District.MIDTOWN || d == District.DOWNTOWN ? 0 : -1; }
    public static double nearestDiag(int x, int z, District d) {
        if (diagonalFor(d) < 0 || x < -900 || x > 400 || z < -2750 || z > 950) return 1e9;
        return diagDist(x, z, 0);
    }

    // ------------------------------------------------------------------ 열 하나 생성
    /**
     * (x,z) 한 줄을 col[y - MIN_Y] 에 채움. ores=true 면 지하에 광석도 직접 뿌림(도시 청크 — 바닐라 장식을 안 쓰므로).
     * 반환: 땅(지표) 높이.
     */
    public static int column(int x, int z, short[] col, boolean ores) {
        if (qw(x, z) < 0.5) return worldColumn(x, z, col, ores);
        java.util.Arrays.fill(col, AIR);
        District d = district(x, z);
        int g = ground(x, z);
        boolean water = d == District.SEA || d == District.RIVER;
        boolean city = urban(x, z) > 0.98 && d.urban;
        // 지하
        int top = water ? g : (city ? GROUND : g);
        for (int y = MIN_Y; y <= top; y++) {
            short b;
            if (y <= MIN_Y + 4 && Noise.rnd(x, y, z, 1) < (MIN_Y + 5 - y) / 5.0) b = BEDROCK;
            else if (y < 0 + (int) (4 * Noise.simplex(x / 20.0, z / 20.0))) b = DEEPSLATE;
            else b = STONE;
            if (ores && b != BEDROCK) b = ore(x, y, z, b);
            col[y - MIN_Y] = b;
        }
        if (water) { waterColumn(x, z, d, g, col); return g; }
        if (city) {
            CityBuild.urbanColumn(x, z, d, col);
            return GROUND;
        }
        // 자연 지표
        naturalSurface(x, z, d, g, col);
        if (d == District.PARK) CityBuild.park(x, z, g, col);
        return g;
    }

    static void naturalSurface(int x, int z, District d, int g, short[] col) {
        double slope = Math.abs(ground(x + 2, z) - ground(x - 2, z)) + Math.abs(ground(x, z + 2) - ground(x, z - 2));
        boolean steep = slope > 7;
        boolean beach = g <= 65 && water(x, z) > -40 && d != District.PARK;
        for (int k = 0; k < 4; k++) {
            int y = g - k;
            short b;
            if (beach) b = k < 3 ? SAND : STONE;
            else if (g > 205 + 8 * Noise.simplex(x / 50.0, z / 50.0)) b = k == 0 ? (steep ? STONE : SNOW) : STONE;
            else if (steep) b = (Noise.rnd(x, y, z, 5) < 0.3) ? ANDESITE : STONE;
            else if (g > 150) b = k == 0 ? (Noise.simplex(x / 30.0, z / 30.0) > 0.2 ? COARSE : GRASS) : DIRT;
            else b = k == 0 ? GRASS : DIRT;
            col[y - MIN_Y] = b;
        }
    }

    static void waterColumn(int x, int z, District d, int bed, short[] col) {
        for (int y = bed - 2; y <= bed; y++) col[y - MIN_Y] = (y == bed) ? (Noise.rnd(x, 0, z, 9) < 0.5 ? GRAVEL : SAND) : DIRT;
        for (int y = bed + 1; y <= WATER_Y; y++) col[y - MIN_Y] = WATER;
        double w = water(x, z);
        if (w < 2.5 && urban(x, z) > 0.6 && hill(x, z) <= 0) {                     // 시가지 기슭: 돌 안벽 + 난간
            for (int y = bed; y <= GROUND; y++) col[y - MIN_Y] = (y % 5 == 0) ? CHISELED_BRICK : STONEBRICK;
            col[GROUND + 1 - MIN_Y] = RAILING;
        }
        CityBuild.piers(x, z, bed, col);
        CityBuild.bridge(x, z, bed, col);
    }

    /** 광석: 4×4×4 칸마다 확률적으로 맥 하나 (깊이별 종류) */
    static short ore(int x, int y, int z, short host) {
        int cx = Math.floorDiv(x, 4), cy = Math.floorDiv(y, 4), cz = Math.floorDiv(z, 4);
        int h = Noise.hash(cx, cy, cz, 404);
        double r = (h & 0xFFFF) / 65536.0;
        short ore;
        if (y > 40 && r < 0.10) ore = COAL;
        else if (y > -16 && y < 80 && r < 0.075) ore = y < 0 ? D_IRON : IRON;
        else if (y > 0 && y < 90 && r < 0.05) ore = COPPER;
        else if (y < 30 && r < 0.022) ore = y < 0 ? D_GOLD : GOLD;
        else if (y < 15 && r < 0.035) ore = y < 0 ? D_REDSTONE : REDSTONE;
        else if (y < 60 && r < 0.012) ore = y < 0 ? D_LAPIS : LAPIS;
        else if (y < 14 && r < 0.009) ore = y < 0 ? D_DIAMOND : DIAMOND;
        else return host;
        if (host == DEEPSLATE && ore == COAL) return host;
        double ox = cx * 4 + 1 + ((h >>> 16) & 1), oy = cy * 4 + 1 + ((h >>> 17) & 1), oz = cz * 4 + 1 + ((h >>> 18) & 1);
        double dd = (x - ox) * (x - ox) + (y - oy) * (y - oy) * 1.3 + (z - oz) * (z - oz);
        return dd < 1.9 + ((h >>> 20) & 3) * 0.4 ? ore : host;
    }
}
