package com.example.encroach.world.city;

import com.example.encroach.world.city.CityBuild.Bldg;
import com.example.encroach.world.city.CityBuild.Lot;
import com.example.encroach.world.city.CityPlan.District;
import com.example.encroach.world.city.CityPlan.Grid;
import com.example.encroach.world.geo.Continent;
import com.example.encroach.world.geo.Obj;
import com.example.encroach.world.geo.Places;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static com.example.encroach.world.city.Pal.*;

/**
 * 북미 실제 도시·읍 생성 (격리 도시 밖). 도시 중심에서 거리로 구역을 나눔:
 * 도심(고층·회사 본사) → 내부(중층 사무·상가) → 주거(아파트·빌라) → 교외(주택) + 한쪽 부채꼴 공업 지대(공장·창고) + 바닷가면 항만.
 * 블록마다 시설을 정해 배치: 경찰서·파출소·소방서·학교·병원·마트·주유소·교회·공장·회사 본사(로고, 세계에 하나).
 * 건물은 가상 지면 y=64 에서 지은 뒤 도시 지면 높이만큼 통째로 올림(dy).
 */
public final class TownGen {
    private TownGen() {}
    static final int G = CityPlan.GROUND, MIN_Y = CityPlan.MIN_Y;
    public static final Grid CITY_GRID = new Grid(110, 80, 16, 12, 0, 0, 3), TOWN_GRID = new Grid(90, 70, 12, 10, 0, 0, 2);

    public enum Zone { CORE, INNER, RES, SUBURB, INDUSTRIAL, PORT, TOWN }
    public enum Fac { NONE, POLICE_HQ, POLICE_BOX, FIRE, SCHOOL, HOSPITAL, MARKET, GAS, CHURCH, FACTORY, HQ, PARK, PARKING, PORT_YARD, MALL, CONVENIENCE, STADIUM }

    // ------------------------------------------------------------------ 도시 정보 (캐시)
    public static final class Meta { public int ground, dy, ox, oz, industrialAngle, portAngle; public boolean coastal; public int hq = -1; }
    static final Map<Integer, Meta> META = new ConcurrentHashMap<>();
    static final String[] HQ_CITY = Brands.HQ_CITY;

    public static Meta meta(Places.City c) {
        int key = c.town ? (c.x * 31 + c.z) : c.id;
        return META.computeIfAbsent(key, k -> {
            Meta m = new Meta();
            Continent.Info tmp = new Continent.Info();
            int[] hs = new int[40]; int n = 0, water = 0; double wx = 0, wz = 0;
            double[] rings = {0.2, 0.4, 0.6, 0.8};
            for (double rr : rings) for (int a = 0; a < 16; a++) {
                double ang = a * Math.PI / 8 + rr;
                Continent.info((int) (c.x + Math.cos(ang) * c.radius * rr), (int) (c.z + Math.sin(ang) * c.radius * rr), tmp);
                if (tmp.water != Integer.MIN_VALUE && tmp.ground < tmp.water && (tmp.ocean || tmp.lake)) { water++; wx += Math.cos(ang); wz += Math.sin(ang); continue; }
                if (tmp.water != Integer.MIN_VALUE || rr > 0.45) continue;
                hs[n++] = tmp.ground;
            }
            m.portAngle = (int) Math.round(Math.toDegrees(Math.atan2(wz, wx)));
            Continent.info(c.x, c.z, tmp);
            if (tmp.water == Integer.MIN_VALUE) hs[n++] = tmp.ground;
            java.util.Arrays.sort(hs, 0, Math.max(1, n));
            m.ground = n == 0 ? 66 : Math.max(Continent.SEA + 3, Math.min(250, hs[n / 2]));
            m.dy = m.ground - G;
            Grid g = c.town ? TOWN_GRID : CITY_GRID;
            m.ox = c.x - g.aw() / 2; m.oz = c.z - g.sw() / 2;
            m.coastal = water >= 3 && !c.town;
            m.industrialAngle = Noise.hash(c.x, c.z, 0, 920) & 359;
            if (m.coastal) {                                                    // 요구 #185: 산업단지는 부두 반대쪽 (항만과 최소 100° 떨어짐)
                int d = Math.floorMod(m.industrialAngle - m.portAngle + 180, 360) - 180;
                if (Math.abs(d) < 100) m.industrialAngle = Math.floorMod(m.portAngle + (d >= 0 ? 1 : -1) * (100 + Math.floorMod(Noise.hash(c.x, c.z, 1, 921), 160)), 360);
            }
            if (!c.town) for (int i = 0; i < HQ_CITY.length; i++) if (HQ_CITY[i].equals(c.en)) m.hq = i;
            return m;
        });
    }

    // ------------------------------------------------------------------ 구역
    static Zone zone(Places.City c, Meta m, int x, int z) {
        if (c.town) return Zone.TOWN;
        double dx = x - c.x, dz = z - c.z, d = Math.hypot(dx, dz);
        double t = d / c.radius + 0.07 * Noise.simplex(x / 900.0, z / 900.0);
        double ang = Math.toDegrees(Math.atan2(dz, dx)), da = Math.abs(((ang - m.industrialAngle) % 360 + 540) % 360 - 180);
        double coreR = 0.1 + 0.06 * Math.min(1, c.pop / 6);
        if (t < coreR) return Zone.CORE;
        if (m.coastal) {
            double dp = Math.abs(((ang - m.portAngle) % 360 + 540) % 360 - 180);
            if (dp < 38 && t > 0.14 && t < 0.9) return Zone.PORT;
        }
        if (da < 28 && t > 0.32 && t < 0.92) return Zone.INDUSTRIAL;
        if (t < 0.3) return Zone.INNER;
        if (t < 0.6) return Zone.RES;
        return Zone.SUBURB;
    }
    static District dmap(Zone z) {
        return switch (z) { case CORE -> District.DOWNTOWN; case INNER -> District.MIDTOWN; case RES, TOWN -> District.UPTOWN;
            case SUBURB -> District.SUBURB; case INDUSTRIAL, PORT -> District.HARBOR; };
    }

    /** 도시 안쪽 정도 0(자연)~1(시가지) */
    public static double urban(Places.City c, int x, int z) {
        double ang = Math.atan2(z - c.z, x - c.x);
        double R = c.radius * (1 + 0.1 * Noise.simplex(Math.cos(ang) * 2 + c.x * 1e-4, Math.sin(ang) * 2));
        double u = Noise.smooth(R, R * 0.86, Math.hypot(x - c.x, z - c.z));
        return u <= 0 ? 0 : u * Fit.mask(c, x, z);                         // v4: 도시 안 절벽·산은 자연 지형으로 남김
    }

    // ------------------------------------------------------------------ v4 4단계: 도시 가장자리를 블록 단위로
    /** 도로망 (ctx 없이도 — 지구 배치 검사 등에서) */
    public static Net.Frame frameOf(Places.City c) {
        int key = c.town ? (c.x * 31 + c.z) : c.id;
        Net.Spec sp = c.town ? Net.TOWN : c.pop >= 3 ? Net.METRO : Net.CITY;
        return Net.frame(c.x, c.z, (int) c.radius + 200, (key * 7 + 13) & 0x7fffffff, sp, c.town);
    }
    static final Map<Long, Boolean> BLK = new ConcurrentHashMap<>();
    /** 블록 (ix, iz) = X 줄 ix 와 ix+1, Z 줄 iz 와 iz+1 사이: 둘레 도로 가운데까지 9 점이 모두 시가지여야 도시 */
    static boolean blockIn(Places.City c, Net.Frame f, int ix, int iz) {
        if (ix < 0 || iz < 0 || ix + 1 >= f.X.c.length || iz + 1 >= f.Z.c.length) return false;
        long k = ((long) (c.town ? (c.x * 31 + c.z) : c.id) << 36) ^ ((long) ix << 18) ^ iz;
        Boolean b = BLK.get(k);
        if (b != null) return b;
        int x0 = f.X.c[ix], x1 = f.X.c[ix + 1], z0 = f.Z.c[iz], z1 = f.Z.c[iz + 1];
        boolean in = true;
        for (int a = 0; a <= 2 && in; a++) for (int q = 0; q <= 2 && in; q++)
            if (urban(c, x0 + (x1 - x0) * a / 2, z0 + (z1 - z0) * q / 2) < 0.999) in = false;
        BLK.put(k, in);
        return in;
    }
    /** 이 열이 시가지인지: 블록은 통째로, 도로는 옆 블록 하나라도 도시면 (잘린 필지·끊긴 길 없음) */
    public static boolean inside(Places.City c, int x, int z) { return inside(c, frameOf(c), x, z); }
    static boolean inside(Places.City c, Net.Frame f, int x, int z) {
        int rx = f.X.road(x), rz = f.Z.road(z), ix = f.X.idx(x), iz = f.Z.idx(z);
        if (rx < 0 && rz < 0) return blockIn(c, f, ix, iz);
        if (rz < 0) return blockIn(c, f, rx - 1, iz) || blockIn(c, f, rx, iz);
        if (rx < 0) return blockIn(c, f, ix, rz - 1) || blockIn(c, f, ix, rz);
        return blockIn(c, f, rx - 1, rz - 1) || blockIn(c, f, rx, rz - 1) || blockIn(c, f, rx - 1, rz) || blockIn(c, f, rx, rz);
    }

    /**
     * 고속도로가 들어오는 도시 관문: 바깥 방향 (ox, oz) 쪽으로 뻗은 대로(없으면 일반 길) 가운데, 도시 끝 교차로가 고속도로 선에 가장 가까운 것.
     * 반환 [관문 x, z (교차로 바깥 끝, 길 가운데), 바깥 방향 ux, uz, 길 반폭, 노면 높이 ×2] 또는 null
     */
    public static double[] gateway(Places.City c, double ox, double oz) {
        double[] g = gateway(c, ox, oz, false, false);
        return g != null ? g : gateway(c, ox, oz, true, false);
    }
    /** 지형 높이 장을 만들지 않는 가벼운 관문 (읍 지방도용: 반지름 둘레만 보고 고름, 높이 [5] = NaN) */
    public static double[] gatewayLight(Places.City c, double ox, double oz) {
        double[] g = gateway(c, ox, oz, false, true);
        return g != null ? g : gateway(c, ox, oz, true, true);
    }
    static boolean insideR(Places.City c, Net.Frame f, int x, int z) {
        int rx = f.X.road(x), rz = f.Z.road(z), ix = f.X.idx(x), iz = f.Z.idx(z);
        java.util.function.BiPredicate<Integer, Integer> in = (i, k) -> {
            if (i < 0 || k < 0 || i + 1 >= f.X.c.length || k + 1 >= f.Z.c.length) return false;
            int x0 = f.X.c[i], x1 = f.X.c[i + 1], z0 = f.Z.c[k], z1 = f.Z.c[k + 1];
            for (int a = 0; a <= 2; a++) for (int q = 0; q <= 2; q++) if (urbanR(c, x0 + (x1 - x0) * a / 2, z0 + (z1 - z0) * q / 2) < 0.999) return false;
            return true;
        };
        if (rx < 0 && rz < 0) return in.test(ix, iz);
        if (rz < 0) return in.test(rx - 1, iz) || in.test(rx, iz);
        if (rx < 0) return in.test(ix, rz - 1) || in.test(ix, rz);
        return in.test(rx - 1, rz - 1) || in.test(rx, rz - 1) || in.test(rx - 1, rz) || in.test(rx, rz);
    }
    static double urbanR(Places.City c, int x, int z) {
        double ang = Math.atan2(z - c.z, x - c.x);
        double R = c.radius * (1 + 0.1 * Noise.simplex(Math.cos(ang) * 2 + c.x * 1e-4, Math.sin(ang) * 2));
        return Noise.smooth(R, R * 0.86, Math.hypot(x - c.x, z - c.z));
    }
    static double[] gateway(Places.City c, double ox, double oz, boolean lanes, boolean light) {
        Net.Frame f = frameOf(c);
        boolean alongX = Math.abs(ox) >= Math.abs(oz);
        Net.Axis run = alongX ? f.X : f.Z, cross = alongX ? f.Z : f.X;       // run: 따라 나가며 지나는 줄, cross: 관문 길이 되는 줄
        int sgn = (alongX ? ox : oz) >= 0 ? 1 : -1;
        int c0 = alongX ? c.x : c.z;
        double best = 1e18; double[] out = null;
        Continent.Info in = new Continent.Info();
        for (int j = 0; j < cross.c.length; j++) {
            int k = cross.k[j];
            if (k == Net.LANE && !lanes) continue;
            double pen = k == Net.AVENUE ? 0 : 70;
            double lane = cross.lo(j) + cross.w[j] * 0.5;                    // 관문 길 가운데 (가로 좌표)
            // 바깥에서 안으로: 처음 도시인 교차로
            int i = sgn > 0 ? run.c.length - 1 : 0, gate = -1;
            for (; i >= 0 && i < run.c.length; i -= sgn) {
                double along = run.lo(i) + run.w[i] * 0.5;
                if ((along - c0) * sgn < 0) break;                           // 도심을 지남
                int x = (int) Math.floor(alongX ? along : lane), z = (int) Math.floor(alongX ? lane : along);
                if (light ? insideR(c, f, x, z) : inside(c, f, x, z)) { gate = i; break; }
            }
            if (gate < 0) continue;
            // 안쪽으로 두 토막 더 이어져야 (막힌 길 끝 관문 금지)
            boolean ok = true;
            for (int q = 1; q <= 2 && ok; q++) {
                int i2 = gate - sgn * q;
                if (i2 < 0 || i2 >= run.c.length) { ok = false; break; }
                double mid = (run.c[i2] + run.c[i2 + sgn]) * 0.5;
                int x = (int) Math.floor(alongX ? mid : lane), z = (int) Math.floor(alongX ? lane : mid);
                if (!(light ? insideR(c, f, x, z) : inside(c, f, x, z))) ok = false;
            }
            if (!ok) continue;
            double ga = sgn > 0 ? run.hi(gate) : run.lo(gate);               // 교차로 바깥 끝
            double gx = alongX ? ga : lane, gz = alongX ? lane : ga;
            if (!c.town && Sites.at(c, (int) Math.floor(gx - (alongX ? sgn : 0)), (int) Math.floor(gz - (alongX ? 0 : sgn)), 0) != null) continue;
            Continent.info((int) Math.floor(gx + (alongX ? sgn * 20 : 0)), (int) Math.floor(gz + (alongX ? 0 : sgn * 20)), in);
            if (in.water != Integer.MIN_VALUE && in.ground < in.water) continue;
            double rx = gx - c.x, rz = gz - c.z;
            double perp = Math.abs(rx * oz - rz * ox), fwd = rx * ox + rz * oz;
            if (fwd < c.radius * (lanes ? 0.1 : 0.3)) continue;
            double score = perp + pen;
            if (score < best) {
                best = score;
                double cx = alongX ? run.lo(gate) + run.w[gate] * 0.5 : lane, cz = alongX ? lane : run.lo(gate) + run.w[gate] * 0.5;
                out = new double[]{gx, gz, alongX ? sgn : 0, alongX ? 0 : sgn, cross.w[j] * 0.5, light ? Double.NaN : Fit.h2(c, cx, cz), cx, cz};
            }
        }
        return out;
    }

    // ------------------------------------------------------------------ 시설 정하기
    static Fac blockFac(Places.City c, Meta m, int bx, int bz, Zone zone) {
        if (zone == Zone.TOWN) {
            if (bx == 0 && bz == 1) return Fac.SCHOOL;
            if (bx == -1 && bz == 0) return Fac.MARKET;
            return Fac.NONE;
        }
        if (m.hq >= 0 && bx == 0 && bz == -1) return Fac.HQ;
        if (c.pop >= 0.4 && bx == -2 && bz == -1 && zone != Zone.PORT) return Fac.MALL;
        if (c.pop >= 2.5 && bx == 3 && bz == 2 && zone != Zone.PORT && zone != Zone.INDUSTRIAL) return Fac.STADIUM;     // v3 경기장
        if (bx == 1 && bz == 0) return Fac.POLICE_HQ;
        if (bx == 0 && bz == 2) return Fac.HOSPITAL;
        if (bx == 2 && bz == -1) return Fac.SCHOOL;
        if (bx == -2 && bz == 1) return Fac.MARKET;
        if (bx == -1 && bz == -2) return Fac.PARK;
        Fac f = rndFac(c, bx, bz, zone);
        if (f == Fac.SCHOOL || f == Fac.MARKET || f == Fac.HOSPITAL || f == Fac.PARK || f == Fac.PARKING || f == Fac.MALL) {
            // v4 (요구 #130): 같은 시설이 이웃 블록에 겹치지 않게 — 왼쪽·위·위 대각 블록이 같으면 비움
            if (rndFac(c, bx - 1, bz, zone) == f || rndFac(c, bx, bz - 1, zone) == f || rndFac(c, bx - 1, bz - 1, zone) == f || rndFac(c, bx + 1, bz - 1, zone) == f) return Fac.NONE;
        }
        return f;
    }
    static Fac rndFac(Places.City c, int bx, int bz, Zone zone) {
        double r = Noise.rnd(bx, bz, c.id, 930);
        switch (zone) {
            case INDUSTRIAL -> { return r < 0.74 ? Fac.FACTORY : r < 0.84 ? Fac.PORT_YARD : r < 0.9 ? Fac.PARKING : Fac.NONE; }   // 요구 #185 산업단지: 공장 + 물류 야적장 + 화물차 주차
            case PORT -> { return r < 0.55 ? Fac.PORT_YARD : Fac.NONE; }                                                        // 요구 #185 부두 앞 공장 제거
            case RES -> { return r < 0.045 ? Fac.SCHOOL : r < 0.07 ? Fac.MARKET : r < 0.08 && c.pop > 1 ? Fac.HOSPITAL : r < 0.11 ? Fac.PARK : r < 0.13 ? Fac.PARKING : Fac.NONE; }
            case SUBURB -> { return r < 0.035 ? Fac.SCHOOL : r < 0.05 ? Fac.MARKET : r < 0.09 ? Fac.PARK : Fac.NONE; }
            case INNER -> { return r < 0.015 && c.pop >= 1 ? Fac.MALL : r < 0.03 ? Fac.MARKET : r < 0.05 ? Fac.PARKING : r < 0.07 ? Fac.PARK : Fac.NONE; }
            default -> { return r < 0.05 ? Fac.PARKING : Fac.NONE; }
        }
    }
    static Fac lotFac(Places.City c, Lot L, int bx, int bz, Zone zone) {
        if (zone == Zone.TOWN && bx == 0 && bz == 0) {
            Fac[] f = {Fac.POLICE_BOX, Fac.FIRE, Fac.GAS, Fac.CHURCH, Fac.CONVENIENCE};
            Fac t = L.idx < f.length && L.row == 0 ? f[L.idx] : Fac.NONE;
            return (t == Fac.POLICE_BOX || t == Fac.FIRE) && L.x1 - L.x0 < 18 ? Fac.CONVENIENCE : t;
        }
        if (!c.town && bx == -1 && bz == 0 && L.idx == 0 && L.row == 0) return Fac.FIRE;
        double r = Noise.rnd(L.key, 1, 2, 931);
        boolean corner = L.w || L.e;
        Fac res = switch (zone) {
            case RES -> r < 0.005 ? Fac.POLICE_BOX : r < 0.011 ? Fac.FIRE : r < 0.04 && corner ? Fac.GAS : r < 0.055 ? Fac.CHURCH : r < 0.1 ? Fac.CONVENIENCE : Fac.NONE;
            case SUBURB, TOWN -> r < 0.003 ? Fac.POLICE_BOX : r < 0.008 ? Fac.FIRE : r < 0.04 && corner ? Fac.GAS : r < 0.06 ? Fac.CHURCH : r < 0.09 ? Fac.CONVENIENCE : Fac.NONE;
            case INNER -> r < 0.008 ? Fac.POLICE_BOX : r < 0.03 && corner ? Fac.GAS : r < 0.08 ? Fac.CONVENIENCE : Fac.NONE;
            default -> Fac.NONE;
        };
        if ((res == Fac.POLICE_BOX || res == Fac.FIRE) && L.x1 - L.x0 < 18) res = Fac.NONE;     // 좁은 필지엔 경찰서·소방서를 두지 않음 (초라한 쪽방 건물 방지)
        return res;
    }
    /** 공장 주인 회사 (로고): -1 없음. 제조 회사(물류 빼고) 중 하나 — 같은 분야라도 회사가 여럿 */
    static int owner(Places.City c, int bx, int bz) {
        // v4: 이웃 블록(5×5 안)끼리 같은 회사 공장이 겹치지 않게 격자 색칠 (7·3 은 18 과 서로소 조합). 요구 #185: 모든 공장이 회사 전용
        return Brands.MAKERS[Math.floorMod(bx * 7 + bz * 3 + c.id * 5, Brands.MAKERS.length)];
    }
    /** 편의점 체인: 캐나다는 루모, 멕시코·중미는 큐빅이 많고, 미국은 지플로·미닛박스가 많음 */
    /** v4: 같은 블록·이웃 블록에 같은 체인이 겹치지 않게 블록 번호로 색칠 (지역 선호 체인이 기준) */
    static int storeChain(Lot L) {
        int pref = storeChain(L.x0, L.z0, 0);
        return Math.floorMod(pref + L.bx + 2 * L.bz, 4);
    }
    static int gasBrand(Lot L) {
        int pref = gasBrand(L.x0, L.z0, 0);
        return Math.floorMod(pref + L.bx + 2 * L.bz, 3);
    }
    static int storeChain(int x, int z, int key) {
        double lat = com.example.encroach.world.geo.Geo.lat(z), r = Noise.rnd(key, 3, 5, 936);
        if (lat > 49 && r < 0.55) return 2;
        if (lat < 25 && r < 0.55) return 3;
        double q = Noise.rnd(key, 4, 6, 937);
        return q < 0.36 ? 0 : q < 0.72 ? 1 : q < 0.86 ? 2 : 3;
    }
    /** 주유소 브랜드 (에너지 회사): 캐나다는 보레알리스, 텍사스·멕시코만은 솔렌·코베인 */
    static int gasBrand(int x, int z, int key) {
        double lat = com.example.encroach.world.geo.Geo.lat(z), r = Noise.rnd(key, 7, 8, 938);
        if (lat > 49 && r < 0.6) return 1;
        return (Noise.hash(key, 9, 9, 939) & 0x7fffffff) % 3;
    }

    // ------------------------------------------------------------------ 학교 이름
    static final String[] SCH_A = {"Lincoln", "Cedar", "Oak", "Maple", "Riverside", "Hillcrest", "Westwood", "Eastview", "Northgate", "Southfield", "Lakeside",
            "Pine", "Willow", "Jefferson", "Franklin", "Madison", "Roosevelt", "Valley", "Fairview", "Kennedy", "Grant", "Summit", "Meadow", "Brookside", "Harbor"};
    static final String[] SCH_B = {"", "", " Park", " Ridge", " Creek", " Grove", " Heights", " Hills"};
    static final String[] SCH_T = {"ELEMENTARY", "MIDDLE", "HIGH"};
    static int schoolType(Places.City c, int bx, int bz) { return (Noise.hash(bx, bz, c.id + c.x, 950) & 0x7fffffff) % 3; }
    static String schoolName(Places.City c, int bx, int bz) {
        int h = Noise.hash(bx, bz, c.id + c.z, 951) & 0x7fffffff;
        String n = SCH_A[h % SCH_A.length] + SCH_B[(h >>> 8) % SCH_B.length];
        return n.length() > 15 ? SCH_A[h % SCH_A.length] : n;
    }
    /** 학교 이름 팻말 글씨 4줄 (이 자리가 학교 블록이 아니면 null) */
    public static String[] schoolSignLines(int x, int z) {
        Places.City c = Places.settlement(x, z);
        if (c == null) return null;
        Meta m = meta(c);
        Urban.Ctx u = ctx(c);
        Net.Pos p = Net.at(u.frame(), x, z, new Net.Pos());
        int bx = p.bx, bz = p.bz;
        if (p.rx >= 0 || p.rz >= 0 || blockFacOk(c, m, p, tz(Urban.blockZone(u, p))) != Fac.SCHOOL) return null;
        int t = schoolType(c, bx, bz);
        return new String[]{c.en.length() <= 15 ? c.en : "", schoolName(c, bx, bz), SCH_T[t] + " SCHOOL", "EST. 19" + (40 + (Noise.hash(bx, bz, c.id, 952) & 31))};
    }

    // ------------------------------------------------------------------ 열 생성 (v4: 지형 맞춤)
    /** 가상 열에서 옮기는 아래 끝 (그 밑은 자연 암반) — 지하철 바닥(39, v5 3층 역)·지하 주차장보다 아래 */
    static final int SPLIT = G - 30;
    static final ThreadLocal<short[]> VCOL = ThreadLocal.withInitial(() -> new short[CityPlan.HEIGHT]);
    static final ThreadLocal<short[]> GAP = ThreadLocal.withInitial(() -> new short[64]);
    static final ThreadLocal<Net.Pos> POS = ThreadLocal.withInitial(Net.Pos::new);

    /** 열 하나를 어디에 앉힐지: dy = 가상 지면 G 에서 올리는 칸, half = 도로 위 반 블록, sub = 지하철 열(지하 부분은 sys.sub 로 따로) */
    public static final class Spot { public int dy, k; public boolean half, road, sub; }
    static final ThreadLocal<Spot> SPOT = ThreadLocal.withInitial(Spot::new);

    public static Spot spot(Places.City c, int x, int z) { return spot(c, meta(c), ctx(c), x, z, new Spot()); }
    static Spot spot(Places.City c, Meta m, Urban.Ctx u, int x, int z, Spot s) {
        s.half = false; s.road = false; s.sub = false; s.k = 0;
        Sites.Site st = Sites.at(c, x, z, 0);
        if (st != null) { s.dy = siteY(st) - G; return s; }
        Net.Pos p = Net.at(u.frame(), x, z, POS.get());
        if (p.rx >= 0 || p.rz >= 0) {
            int h2 = Fit.roadH2(c, u.frame(), p, x, z);
            s.dy = Math.floorDiv(h2, 2) - G; s.half = (h2 & 1) != 0; s.road = true;
        } else s.dy = blockSpotY(c, m, u, p, x, z) - G;
        if (!c.town && c.pop >= 3 && Subway.covers(u, x, z)) {
            int sub = Subway.sys(u).sub;
            s.sub = true;
            if (s.dy < sub) s.dy = sub;
            s.k = s.dy - sub;
        }
        return s;
    }
    /** 블록 안 칸의 높이: 블록 시설이면 블록 가운데, 아니면 필지 앞 길 가운데 */
    static int blockSpotY(Places.City c, Meta m, Urban.Ctx u, Net.Pos p, int x, int z) {
        Urban.Z zone = Urban.blockZone(u, p);
        if (blockFacOk(c, m, p, tz(zone)) != Fac.NONE) return Fit.blockY(c, p.x0, p.z0, p.x1, p.z1);
        Lot L = Urban.lot(u, p, zone, x, z);
        return L == null ? Fit.blockY(c, p.x0, p.z0, p.x1, p.z1) : Fit.lotY(c, L);
    }
    static int siteY(Sites.Site st) {
        int[] r = st.q[0];
        return Fit.hi(st.c, st.ox + (r[0] + r[2]) / 2.0, st.oz + (r[1] + r[3]) / 2.0);
    }
    /** 도로를 올리는 높이 (지하철 깊이 계산용) */
    static int roadDy(Places.City c, Urban.Ctx u, int x, int z) {
        Net.Pos p = Net.at(u.frame(), x, z, new Net.Pos());
        return Math.floorDiv(Fit.roadH2(c, u.frame(), p, x, z), 2) - G;
    }
    /** 이 자리 건물·시설 바닥을 올리는 높이 (장식 단계·건물 명세용) */
    public static int dyAt(Places.City c, int x, int z) { return spot(c, meta(c), ctx(c), x, z, new Spot()).dy; }

    /** 도시·읍 한 열. 반환: 지표 높이(세계) */
    public static int column(int x, int z, Places.City c, Continent.Info nat, short[] col, boolean ores) {
        Meta m = meta(c);
        double u = urban(c, x, z);
        boolean water = nat.water != Integer.MIN_VALUE && nat.ground < nat.water;
        if (water && !c.town && m.coastal && u > 0.9 && zone(c, m, x, z) == Zone.PORT) return Port.water(x, z, c, m, nat, col);
        if (water || u <= 0.001) return Continent.column(x, z, col, nat);
        if (u < 0.999 || !inside(c, x, z)) {                                 // 가장자리(블록 단위로 잘림): 실제 지형 → 도시 높이 장으로 서서히
            nat.ground = (int) Math.round(Noise.lerp(nat.ground, Fit.h(c, x, z), u));
            int g = Continent.column(x, z, col, nat);
            if (u > 0.6 && Noise.rnd(x, 0, z, 934) < 0.02) col[g + 1 - MIN_Y] = LEAVES;
            return g;
        }
        Urban.Ctx uc = ctx(c);
        Spot s = spot(c, m, uc, x, z, SPOT.get());
        // 1) 가상 열 (지면 G 기준)
        short[] v = VCOL.get();
        java.util.Arrays.fill(v, AIR);
        for (int y = SPLIT; y <= G; y++) v[y - MIN_Y] = STONE;
        urbanColumn(x, z, c, m, v);
        // 2) 자연 암반 + 가상 열을 지형 높이로 옮겨 붙이기
        int lo = s.sub ? s.dy - s.k : s.dy, hi = s.dy, top = MIN_Y + CityPlan.HEIGHT - 1;
        java.util.Arrays.fill(col, AIR);
        for (int y = MIN_Y; y < SPLIT + lo && y <= top; y++) {
            short b = y <= MIN_Y + 4 && Noise.rnd(x, y, z, 1) < (MIN_Y + 5 - y) / 5.0 ? BEDROCK : y < 0 ? DEEPSLATE : STONE;
            if (ores && b != BEDROCK) b = CityPlan.ore(x, y, z, b);
            col[y - MIN_Y] = b;
        }
        for (int vy = SPLIT; vy <= top; vy++) {
            int wy = vy + (s.sub && vy < G ? lo : hi);
            if (wy < MIN_Y || wy > top) continue;
            short b = v[vy - MIN_Y];
            if (b == STONE) b = vy >= G - 12 ? STONEBRICK : ores ? CityPlan.ore(x, wy, z, STONE) : STONE;   // 높이 차이에 드러나는 면 = 옹벽(석재 벽돌)
            col[wy - MIN_Y] = b;
        }
        if (s.sub && s.k > 0) {                                               // 지하철 틈 (이어지는 출입구 계단 포함)
            short[] gp = GAP.get();
            int k = Math.min(s.k, gp.length);
            Subway.gap(uc, x, z, k, gp);
            for (int i = 0; i < k; i++) { int wy = G + lo + i; if (wy >= MIN_Y && wy <= top) col[wy - MIN_Y] = gp[i]; }
        }
        int g = G + s.dy;
        if (s.half && g + 1 <= top && col[g + 1 - MIN_Y] == AIR) {               // 반 칸 오르막: 같은 재료 슬래브
            short sl = halfOf(col[g - MIN_Y]);
            if (sl != AIR) col[g + 1 - MIN_Y] = sl;
        }
        return g;
    }
    static short halfOf(short b) {
        if (b == ASPHALT) return ASPHALT_SLAB;
        if (b == SIDEWALK) return STONE_SLAB;
        if (b == CURB) return ANDESITE_SLAB;
        if (b == LINE_W) return LINE_W_SLAB;
        if (b == LINE_Y) return LINE_Y_SLAB;
        if (b == STONEBRICK) return STONE_BR_SLAB;
        return AIR;
    }

    // ------------------------------------------------------------------ v2 생성기 연결
    static Urban.Z uz(Zone z) {
        return switch (z) { case CORE -> Urban.Z.CORE; case INNER -> Urban.Z.INNER; case RES -> Urban.Z.RES; case SUBURB -> Urban.Z.SUBURB;
            case INDUSTRIAL -> Urban.Z.INDUSTRIAL; case PORT -> Urban.Z.PORT; case TOWN -> Urban.Z.TOWN; };
    }
    static Zone tz(Urban.Z z) {
        return switch (z) { case CORE -> Zone.CORE; case INNER -> Zone.INNER; case RES -> Zone.RES; case SUBURB -> Zone.SUBURB;
            case INDUSTRIAL -> Zone.INDUSTRIAL; case PORT -> Zone.PORT; case TOWN, CAPITOL -> Zone.TOWN; };
    }
    static final Map<Integer, Urban.Ctx> CTX = new ConcurrentHashMap<>();
    public static Urban.Ctx ctxOf(Places.City c) { return ctx(c); }
    static Urban.Ctx ctx(Places.City c) {
        int key = c.town ? (c.x * 31 + c.z) : c.id;
        Urban.Ctx have = CTX.get(key);
        if (have != null) return have;
        Urban.Ctx made = CTX.computeIfAbsent(key, k -> {
            Meta m = meta(c);
            Net.Spec sp = c.town ? Net.TOWN : c.pop >= 3 ? Net.METRO : Net.CITY;
            Net.Frame f = Net.frame(c.x, c.z, (int) c.radius + 200, (key * 7 + 13) & 0x7fffffff, sp, c.town);
            return new Urban.Ctx() {
                public Net.Frame frame() { return f; }
                public Urban.Z zone(int x, int z) { return uz(TownGen.zone(c, m, x, z)); }
                public boolean buildable(int x, int z) {
                    if (urban(c, x, z) < 0.999 || !inside(c, f, x, z)) return false;
                    if (Sites.at(c, x, z, 3) != null) return false;                  // 옮겨 온 특수 지구 자리
                    com.example.encroach.world.geo.Continent.Info in = com.example.encroach.world.geo.Continent.info(x, z, new com.example.encroach.world.geo.Continent.Info());
                    return !(in.water != Integer.MIN_VALUE && in.ground < in.water);
                }
                public double tall(int x, int z) { return Math.max(0.15, 1 - Math.hypot(x - c.x, z - c.z) / (c.radius * 0.35)); }
                public int key() { return (key * 7 + 13) & 0x7fffffff; }
                public boolean roadFree(int x, int z) { return Sites.at(c, x, z, 0) == null; }
                public int h2(int x, int z) { Net.Pos p = Net.at(f, x, z, new Net.Pos()); return Fit.roadH2(c, f, p, x, z); }
            };
        });
        // 대도시(인구 300만 이상) 지하철: 도심에서 남북·동서 두 노선, 600만 이상은 한 쌍 더
        if (!c.town && c.pop >= 3) {
            int r = (int) (c.radius * 0.28);
            int[][] st = c.pop >= 6 ? new int[][]{{c.x, c.z}, {c.x + r, c.z - r}} : new int[][]{{c.x, c.z}};
            Subway.define(made, st, (int) Math.min(1100, c.radius * 0.55), c.en, (x, z) -> roadDy(c, made, x, z));
        }
        return made;
    }
    static double scale(Places.City c) { return c.town ? 0.3 : Math.min(1, Math.sqrt(c.pop) / 3.5); }

    /** 블록 시설은 블록 둘레 전체가 시가지일 때만 (도시 끝에서 잘린 학교·병원 없게) */
    static final Map<Long, Fac> FAC_CACHE = new ConcurrentHashMap<>();
    static Fac blockFacOk(Places.City c, Meta m, Net.Pos p, Zone zone) {
        Fac f0 = blockFac(c, m, p.bx, p.bz, zone);
        if (f0 == Fac.NONE) return f0;
        long key = ((long) (c.town ? c.x * 31 + c.z : c.id) << 40) ^ ((long) (p.bx & 0xfffff) << 20) ^ (p.bz & 0xfffff);
        if (FAC_CACHE.size() > 100_000) FAC_CACHE.clear();
        return FAC_CACHE.computeIfAbsent(key, k -> blockFacCheck(c, p, f0));
    }
    static Fac blockFacCheck(Places.City c, Net.Pos p, Fac f) {
        Urban.Ctx u = ctx(c);
        for (int x = p.x0; x < p.x1; x += 4) if (!u.buildable(x, p.z0) || !u.buildable(x, p.z1 - 1)) return Fac.NONE;
        for (int z = p.z0; z < p.z1; z += 4) if (!u.buildable(p.x0, z) || !u.buildable(p.x1 - 1, z)) return Fac.NONE;
        return f;
    }
    static final Map<Long, Boolean> LOTOK = new ConcurrentHashMap<>();
    static Fac lotFacOk(Places.City c, Lot L, Net.Pos p, Zone zone) {
        Fac f = lotFac(c, L, p.bx, p.bz, zone);
        if (f == Fac.NONE) return f;
        long key = ((long) L.x0 << 32) ^ (L.z0 & 0xffffffffL) ^ ((long) L.x1 << 13);
        if (LOTOK.size() > 100_000) { LOTOK.clear(); FIRST.clear(); }
        if (!LOTOK.computeIfAbsent(key, k -> Urban.lotOk(ctx(c), L))) return Fac.NONE;
        return FIRST.computeIfAbsent(key ^ 0x5bd1e995L, k -> firstOfKind(c, L, p, zone, f)) ? f : Fac.NONE;
    }
    /** v4 (요구 #130): 한 블록에 같은 시설(편의점·주유소·교회·파출소·소방서)은 하나만 — 앞 줄·왼쪽 필지가 먼저 */
    static final Map<Long, Boolean> FIRST = new ConcurrentHashMap<>();
    static boolean firstOfKind(Places.City c, Lot L, Net.Pos p, Zone zone, Fac f) {
        Urban.Ctx u = ctx(c);
        for (int row = 0; row < L.rows; row++) {
            int zz = row == 0 ? p.z0 : p.z1 - 1, x = p.x0;
            while (x < p.x1) {
                Lot o = Urban.lot(u, p, uz(zone), x, zz);
                if (o == null) break;
                if (o.row == L.row && o.idx == L.idx) return true;
                if (lotFac(c, o, p.bx, p.bz, zone) == f && Urban.lotOk(u, o)) return false;
                x = o.x1;
            }
        }
        return true;
    }

    static Urban.Facilities facilities(Places.City c, Meta m) {
        return new Urban.Facilities() {
            public boolean block(int x, int z, Net.Pos p, Urban.Z zone, short[] col) {
                Fac f = blockFacOk(c, m, p, tz(zone));
                if (f == Fac.NONE) return false;
                Facility.block(x, z, f, c, m, p.bx, p.bz, p.x0, p.z0, p.x1, p.z1, tz(zone), col);
                return true;
            }
            public boolean lot(int x, int z, Net.Pos p, Lot L, Urban.Z zone, short[] col) {
                Fac f = lotFacOk(c, L, p, tz(zone));
                if (f == Fac.NONE) return false;
                Facility.lot(x, z, f, c, m, L, tz(zone), col);
                return true;
            }
        };
    }

    static void urbanColumn(int x, int z, Places.City c, Meta m, short[] col) {
        Sites.Site st = Sites.at(c, x, z, 0);
        if (st != null) { Sites.column(st, x, z, col); return; }
        Urban.Ctx u = ctx(c);
        Urban.column(u, x, z, col, scale(c), facilities(c, m));
        Subway.column(u, x, z, col);
        // 건물 dy (북미 도시 지면 높이) — 일반 건물은 Urban 이 만든 명세에 dy 를 넣음
    }

    /** 장식 단계용: (x, z) 의 건물(호실 표지판·전리품) — 도시가 아니면 null */
    public static Bldg buildingAt(int x, int z) {
        Places.City c = Places.settlement(x, z);
        if (c == null) return null;
        Meta m = meta(c);
        if (urban(c, x, z) < 0.999 || !inside(c, x, z)) return null;
        if (Sites.at(c, x, z, 0) != null) return null;
        Urban.Ctx u = ctx(c);
        Net.Pos p = Net.at(u.frame(), x, z, new Net.Pos());
        if (p.rx >= 0 || p.rz >= 0) return null;
        Urban.Z zone = Urban.blockZone(u, p);
        Fac f = blockFacOk(c, m, p, tz(zone));
        if (f != Fac.NONE) return Facility.blockBldg(f, c, m, p.bx, p.bz, p.x0, p.z0, p.x1, p.z1);
        Lot L = Urban.lot(u, p, zone, x, z);
        if (L == null) return null;
        Fac lf = lotFacOk(c, L, p, tz(zone));
        if (lf != Fac.NONE) return Facility.lotBldg(lf, c, m, L);
        Bldg b = Urban.buildingAt(u, x, z, scale(c));
        if (b != null) b.dy = Fit.lotY(c, L) - G;
        return b;
    }

    /** v4 처음 들어오는 곳: 뉴욕(격리 도시) 도심 가까운 큰길 인도 — 물·지하철 출입구·고속도로가 아닌 첫 자리 */
    public static int[] spawnPoint() {
        Places.City ny = null;
        for (Places.City c : Places.CITIES) if (c.en.equals("New York")) ny = c;
        if (ny == null) return new int[]{0, 80, 0};
        return spawnPoint(ny);
    }
    /** 요구 #186: 시작 위치 선택 지도 — 고른 도시의 도심 큰길 인도 (뉴욕 시작 지점과 같은 규칙) */
    public static int[] spawnPoint(Places.City ny) {
        Urban.Ctx u = ctx(ny);
        short[] col = new short[CityPlan.HEIGHT];
        Net.Pos p = new Net.Pos();
        for (int r = 0; r < 3000; r += 24) for (int k = 0; k < Math.max(1, r / 12); k++) {
            double a = k * 2 * Math.PI / Math.max(1, r / 12);
            int x = ny.x + (int) (Math.cos(a) * r), z = ny.z + (int) (Math.sin(a) * r);
            if (Places.settlement(x, z) != ny || urban(ny, x, z) < 0.999 || !inside(ny, x, z)) continue;
            Net.at(u.frame(), x, z, p);
            if (!((p.rx >= 0) ^ (p.rz >= 0))) continue;                         // 교차로가 아닌 길
            int a2 = p.rx >= 0 ? p.ax : p.az, W = p.rx >= 0 ? p.wx : p.wz;
            if (a2 != 1 && a2 != W - 2) continue;                                // 인도
            if (Subway.reserved(u, x, z) || com.example.encroach.world.geo.Highways.nearRoad(x, z, 30)) continue;
            CityPlan.column(x, z, col, false);
            for (int i = col.length - 1; i > 0; i--) {
                if (col[i] == AIR) continue;
                if (col[i] == WATER) break;
                return new int[]{x, i + MIN_Y + 1, z};
            }
        }
        return new int[]{ny.x, 90, ny.z};
    }

    /** 블록 시설 종류 (없으면 NONE) */
    public static Fac facAt(int x, int z) {
        Places.City c = Places.settlement(x, z);
        if (c == null || c.town) return Fac.NONE;
        Meta m = meta(c);
        Urban.Ctx u = ctx(c);
        Net.Pos p = Net.at(u.frame(), x, z, new Net.Pos());
        if (p.rx >= 0 || p.rz >= 0) return Fac.NONE;
        return blockFacOk(c, m, p, tz(Urban.blockZone(u, p)));
    }

    /** 장식 단계용: 학교 운동장·정문 길처럼 나무를 심지 않을 자리 */
    public static boolean noTreeAt(int x, int z) {
        Places.City c = Places.settlement(x, z);
        if (c == null || c.town) return false;
        Meta m = meta(c);
        Urban.Ctx u = ctx(c);
        Net.Pos p = Net.at(u.frame(), x, z, new Net.Pos());
        if (p.rx >= 0 || p.rz >= 0) return false;
        Fac f = blockFacOk(c, m, p, tz(Urban.blockZone(u, p)));
        if (f != Fac.SCHOOL) return false;
        if (Facility.girlsHigh(c, p.bx, p.bz, p.x0, p.z0, p.x1, p.z1)) return true;              // 새솔빛여고: 블록 전체 (앞마당 나무는 틀에 있음)
        return Facility.schoolNoTree(Facility.blockBldg(f, c, m, p.bx, p.bz, p.x0, p.z0, p.x1, p.z1), x, z);
    }

    /** 장식 단계용: 이 열이 시가지(도시 장식 대상)인지 */
    public static boolean urbanAt(int x, int z) {
        Places.City c = Places.settlement(x, z);
        return c != null && urban(c, x, z) > 0.999 && inside(c, x, z);
    }

    /** 위험도·출현 배율용 구역: 도시 구역을 격리 도시 구역에 대응 */
    public static District district(int x, int z) {
        District ar = Arche.district(x, z);
        if (ar != null) return ar;
        Places.City c = Places.settlement(x, z);
        if (c == null || urban(c, x, z) < 0.5) {
            com.example.encroach.world.geo.Continent.Info in = com.example.encroach.world.geo.Continent.info(x, z, new com.example.encroach.world.geo.Continent.Info());
            if (in.water != Integer.MIN_VALUE && in.ground < in.water) return in.ocean ? District.SEA : District.RIVER;
            return in.relief > 500 ? District.MOUNTAIN : District.WILD;
        }
        Sites.Site st = Sites.at(c, x, z, 0);
        if (st != null) return Sites.district(st);
        return switch (zone(c, meta(c), x, z)) {
            case CORE -> District.DOWNTOWN; case INNER -> District.MIDTOWN; case RES -> District.UPTOWN;
            case INDUSTRIAL, PORT -> District.HARBOR; default -> District.SUBURB;
        };
    }

    /** 상자 전리품 표 (시설별) */
    public static String loot(int x, int z) {
        Places.City c = Places.settlement(x, z);
        if (c == null) return "city_house";
        Sites.Site st = Sites.at(c, x, z, 0);
        if (st != null) return Sites.loot(st, x, z);
        Bldg b = buildingAt(x, z);
        if (b == null) {
            Fac f = facAt(x, z);
            return f == Fac.MALL ? "city_apartment" : f == Fac.PORT_YARD ? "city_warehouse" : "city_house";
        }
        return switch (b.style) {
            case CityBuild.POLICE -> "state_shelter";
            case CityBuild.HOSPITAL -> "city_medicine";
            case CityBuild.SCHOOL -> "city_office";
            case CityBuild.FIRE -> "city_warehouse";
            case CityBuild.HOUSE -> "city_house";
            case CityBuild.INDUSTRIAL, CityBuild.HARBOR_YARD -> "city_warehouse";
            default -> b.office ? "city_office" : "city_apartment";
        };
    }
}
