package com.example.encroach.world.city;

import com.example.encroach.world.geo.Continent;
import com.example.encroach.world.geo.Places;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * v3: 격리 도시(뉴욕 자리)에 있던 특수 지구를 실제 북미 도시로 옮겨 둠.
 *  - 캐피톨 지구(내셔널 몰·의사당·오벨리스크·기념관·박물관 16동·관저) → 워싱턴 D.C.
 *  (v4: 아르케 제약은 세계마다 무작위 자리 한 동 — Arche)
 *  - 맨해튼식 대공원(저수지·호수·대잔디밭·산책로 몰·분수 광장) → 시카고
 * 각 지구는 원래 설계 좌표(로컬 q)로 그대로 그리고, 도시 안 땅(물·도시 끝 아님)에 맞는 자리로 통째로 옮김(ox, oz).
 * 자리 찾기는 도시 중심 + 선호 방향에서 나선으로 200칸씩 — 좌표만으로 정해져 청크 순서와 무관.
 */
public final class Sites {
    private Sites() {}
    public static final int CAPITOL = 1, ARCHE = 2, GRAND_PARK = 3;

    public static final class Site {
        public final int kind; public final String city;
        final int[][] q;                 // 로컬 사각형들 [x0, z0, x1, z1)
        final int ax, az, px, pz;        // 로컬 기준점, 도시 중심에서 선호 위치
        volatile boolean done; boolean ok; public int ox, oz; Places.City c;
        Site(int kind, String city, int[][] q, int ax, int az, int px, int pz) { this.kind = kind; this.city = city; this.q = q; this.ax = ax; this.az = az; this.px = px; this.pz = pz; }
        boolean inside(int x, int z, int m) {
            int lx = x - ox, lz = z - oz;
            for (int[] r : q) if (lx >= r[0] - m && lx < r[2] + m && lz >= r[1] - m && lz < r[3] + m) return true;
            return false;
        }
        public int lx(int x) { return x - ox; }
        public int lz(int z) { return z - oz; }
        public boolean ok() { return ok; }
    }

    static final Site[] ALL = {
            new Site(CAPITOL, "Washington", new int[][]{CityPlan.MALL_R, {20, 440, 180, 600}}, -50, 700, 0, 600),
            new Site(GRAND_PARK, "Chicago", new int[][]{{-330, -3000, 330, -1900}}, 0, -2450, -600, -1500),
    };
    static final Map<Integer, Site[]> BY_CITY = new ConcurrentHashMap<>();
    static final Site[] NONE = {};

    static Site[] of(Places.City c) {
        if (c == null || c.town) return NONE;
        return BY_CITY.computeIfAbsent(c.id, k -> {
            java.util.List<Site> l = new java.util.ArrayList<>();
            for (Site s : ALL) if (s.city.equals(c.en)) { place(s, c); if (s.ok) l.add(s); }
            return l.toArray(NONE);
        });
    }

    /** 사각형 전체(+여유 24칸)가 시가지 안 땅인 첫 자리 */
    static synchronized void place(Site s, Places.City c) {
        if (s.done) return;
        s.c = c;
        Continent.Info in = new Continent.Info();
        int bx = c.x + s.px - s.ax, bz = c.z + s.pz - s.az;
        outer:
        for (int ring = 0; ring <= 14; ring++) {
            for (int k = 0; k < Math.max(1, ring * 8); k++) {
                double a = ring == 0 ? 0 : k * 2 * Math.PI / (ring * 8);
                int ox = bx + (int) Math.round(Math.cos(a) * ring * 200), oz = bz + (int) Math.round(Math.sin(a) * ring * 200);
                if (fits(s, c, ox, oz, in)) { s.ox = ox; s.oz = oz; s.ok = true; break outer; }
            }
        }
        s.done = true;
    }
    static boolean fits(Site s, Places.City c, int ox, int oz, Continent.Info in) {
        for (int[] r : s.q) {
            for (int x = r[0] - 24; x <= r[2] + 24; x += 20) for (int z = r[1] - 24; z <= r[3] + 24; z += 20) {
                int wx = ox + x, wz = oz + z;
                if (Places.settlement(wx, wz) != c || TownGen.urban(c, wx, wz) < 0.999 || !TownGen.inside(c, wx, wz)) return false;
                Continent.info(wx, wz, in);
                if (in.water != Integer.MIN_VALUE) return false;
            }
        }
        return true;
    }

    /** (x, z) 를 덮는 지구 (m = 둘레 여유) */
    public static Site at(Places.City c, int x, int z, int m) {
        for (Site s : of(c)) if (s.inside(x, z, m)) return s;
        return null;
    }
    public static Site find(int x, int z) {
        Places.City c = Places.settlement(x, z);
        return c == null ? null : at(c, x, z, 0);
    }
    /** 이름으로 (명령어·확인용) */
    public static Site named(String city, int kind) {
        for (Site s : ALL) if (s.kind == kind && s.city.equals(city)) {
            for (Places.City c : Places.CITIES) if (c.en.equals(city)) { of(c); break; }
            return s.ok ? s : null;
        }
        return null;
    }

    /** 지구 한 열 (가상 지면 G 기준 — TownGen 이 나중에 dy 만큼 올림) */
    static void column(Site s, int x, int z, short[] col) {
        int lx = s.lx(x), lz = s.lz(z);
        switch (s.kind) {
            case CAPITOL -> {
                if (CityPlan.in(lx, lz, CityPlan.MALL_R)) Landmarks.mall(lx, lz, col, true);
                else Landmarks.residence(lx, lz, col);
            }
            case GRAND_PARK -> Parks.grand(lx, lz + 2450, col);
            default -> {}
        }
    }

    public static CityPlan.District district(Site s) {
        return switch (s.kind) { case ARCHE -> CityPlan.District.ARCHE; case CAPITOL -> CityPlan.District.CAPITOL; default -> CityPlan.District.PARK; };
    }
    public static String loot(Site s, int x, int z) {
        return switch (s.kind) { case ARCHE -> Noise.rnd(x, 0, z, 113) < 0.35 ? "arche_lab" : "city_office"; case CAPITOL -> "city_government"; default -> "city_house"; };
    }
    /** 장식 단계: 이 자리에 나무를 심을지 (로컬 좌표) */
    static boolean treeAt(Site s, int lx, int lz) {
        return switch (s.kind) {
            case CAPITOL -> CityPlan.in(lx, lz, CityPlan.MALL_R) ? (lz == 708 || lz == 792 || lz == 719 || lz == 781) && Math.floorMod(lx, 14) == 0
                    : Math.floorMod(lx, 9) == 4 && Math.floorMod(lz, 9) == 4;
            case ARCHE -> Math.floorMod(lx, 40) == 20 && Math.floorMod(lz, 40) == 20 || Math.floorMod(lx, 40) == 10 && Math.floorMod(lz, 40) == 28;
            case GRAND_PARK -> Parks.grandTree(lx, lz + 2450);
            default -> false;
        };
    }
}
