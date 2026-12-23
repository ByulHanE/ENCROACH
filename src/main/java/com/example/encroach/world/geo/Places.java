package com.example.encroach.world.geo;

import com.example.encroach.world.city.Noise;

import java.util.ArrayList;
import java.util.List;

/**
 * 지역 체계 (한국식으로: 나라 → 주·도 → 카운티(군) → 시·읍 → 구역).
 * 주 경계 = 실제 경계를 대략 따른 다각형, 멕시코·중미·카리브는 주도(州都)/수도 기준 영역.
 * 카운티 = 주 안을 약 40km 격자로 나눈 칸(흔한 실제 카운티 이름에서 고름).
 * 도시 = 실제 위치·인구, 읍 = 약 26km 간격의 작은 마을(자연 지형 위, 산꼭대기·물 제외).
 */
public final class Places {
    private Places() {}

    // ------------------------------------------------------------------ 도시
    public static final class City {
        public final String name, en; public final double lat, lon, pop; public final int x, z, radius, id; public final boolean town;
        City(int id, String name, String en, double lat, double lon, double pop, boolean town) {
            this.id = id; this.name = name; this.en = en; this.lat = lat; this.lon = lon; this.pop = pop; this.town = town;
            int x0 = (int) Math.round(Geo.x(lon, lat)), z0 = (int) Math.round(Geo.z(lat));
            this.radius = town ? (int) (260 + 240 * pop) : (int) Math.min(7000, 900 + 1500 * Math.sqrt(pop));
            int[] sh = town ? new int[2] : coastShift(x0, z0, radius);
            this.x = x0 + sh[0]; this.z = z0 + sh[1];
        }
    }

    /**
     * 바닷가·큰 호숫가 도시: 지형 자료(약 3.7km 칸)의 해안선이 실제와 몇 km 어긋나므로,
     * 30km 안에 바다·큰 호수가 있으면 도시 중심을 그쪽으로 옮겨 해안선이 도시 반지름 절반쯤에 오게 함 (항구가 생기도록).
     */
    static int[] coastShift(int x, int z, int radius) {
        Continent.Info in = new Continent.Info();
        double target = radius * 0.45;
        for (int d = 500; d <= 30000; d += 500) {
            double bx = 0, bz = 0; int hits = 0;
            for (int k = 0; k < 48; k++) {
                double a = k * Math.PI / 24;
                Continent.info((int) (x + Math.cos(a) * d), (int) (z + Math.sin(a) * d), in);
                if (in.water != Integer.MIN_VALUE && in.ground < in.water && (in.ocean || in.lake)) { bx += Math.cos(a); bz += Math.sin(a); hits++; }
            }
            if (hits == 0) continue;
            if (d <= target) return new int[2];
            double L = Math.hypot(bx, bz);
            if (L < 1e-6) return new int[2];
            double ux = bx / L, uz = bz / L;
            for (double m = d - target; m > 0; m -= 500) {                    // 새 중심이 땅 위여야 함
                Continent.info((int) (x + ux * m), (int) (z + uz * m), in);
                if (in.water == Integer.MIN_VALUE) return new int[]{(int) Math.round(ux * m), (int) Math.round(uz * m)};
            }
            return new int[2];
        }
        return new int[2];
    }
    /** 이름(한), 영문, 위도, 경도, 인구(백만) — v4: 뉴욕(원점 = 격리 도시)도 실제 지형 도시로 */
    static final Object[][] CITY = {
        {"뉴욕", "New York", 40.71, -74.01, 8.8},
        {"로스앤젤레스", "Los Angeles", 34.05, -118.24, 12.0}, {"시카고", "Chicago", 41.88, -87.63, 8.5}, {"휴스턴", "Houston", 29.76, -95.37, 6.0},
        {"피닉스", "Phoenix", 33.45, -112.07, 4.5}, {"필라델피아", "Philadelphia", 39.95, -75.17, 5.7}, {"샌안토니오", "San Antonio", 29.42, -98.49, 2.4},
        {"샌디에이고", "San Diego", 32.72, -117.16, 3.2}, {"댈러스", "Dallas", 32.78, -96.80, 6.5}, {"새너제이", "San Jose", 37.34, -121.89, 1.9},
        {"오스틴", "Austin", 30.27, -97.74, 2.0}, {"잭슨빌", "Jacksonville", 30.33, -81.66, 1.5}, {"콜럼버스", "Columbus", 39.96, -83.0, 2.0},
        {"샬럿", "Charlotte", 35.23, -80.84, 2.5}, {"샌프란시스코", "San Francisco", 37.77, -122.42, 4.5}, {"인디애나폴리스", "Indianapolis", 39.77, -86.16, 2.0},
        {"시애틀", "Seattle", 47.61, -122.33, 4.0}, {"덴버", "Denver", 39.74, -104.99, 2.9}, {"워싱턴 D.C.", "Washington", 38.90, -77.04, 6.0},
        {"보스턴", "Boston", 42.36, -71.06, 4.8}, {"엘패소", "El Paso", 31.76, -106.49, 0.9}, {"내슈빌", "Nashville", 36.16, -86.78, 1.9},
        {"디트로이트", "Detroit", 42.33, -83.05, 4.3}, {"오클라호마시티", "Oklahoma City", 35.47, -97.52, 1.4}, {"포틀랜드", "Portland", 45.52, -122.68, 2.5},
        {"라스베이거스", "Las Vegas", 36.17, -115.14, 2.2}, {"멤피스", "Memphis", 35.15, -90.05, 1.3}, {"루이빌", "Louisville", 38.25, -85.76, 1.3},
        {"볼티모어", "Baltimore", 39.29, -76.61, 2.8}, {"밀워키", "Milwaukee", 43.04, -87.91, 1.6}, {"앨버커키", "Albuquerque", 35.08, -106.65, 0.9},
        {"투손", "Tucson", 32.22, -110.97, 1.0}, {"프레즈노", "Fresno", 36.74, -119.79, 1.0}, {"새크라멘토", "Sacramento", 38.58, -121.49, 2.4},
        {"캔자스시티", "Kansas City", 39.10, -94.58, 2.2}, {"애틀랜타", "Atlanta", 33.75, -84.39, 6.0}, {"마이애미", "Miami", 25.76, -80.19, 6.1},
        {"롤리", "Raleigh", 35.78, -78.64, 1.4}, {"오마하", "Omaha", 41.26, -95.93, 1.0}, {"미니애폴리스", "Minneapolis", 44.98, -93.27, 3.7},
        {"털사", "Tulsa", 36.15, -95.99, 1.0}, {"클리블랜드", "Cleveland", 41.50, -81.69, 2.0}, {"탬파", "Tampa", 27.95, -82.46, 3.2},
        {"뉴올리언스", "New Orleans", 29.95, -90.07, 1.3}, {"피츠버그", "Pittsburgh", 40.44, -79.99, 2.4}, {"신시내티", "Cincinnati", 39.10, -84.51, 2.2},
        {"세인트루이스", "St. Louis", 38.63, -90.20, 2.8}, {"올랜도", "Orlando", 28.54, -81.38, 2.6}, {"솔트레이크시티", "Salt Lake City", 40.76, -111.89, 1.2},
        {"버펄로", "Buffalo", 42.89, -78.88, 1.1}, {"앵커리지", "Anchorage", 61.22, -149.90, 0.4}, {"보이시", "Boise", 43.62, -116.20, 0.7},
        {"스포캔", "Spokane", 47.66, -117.43, 0.5}, {"빌링스", "Billings", 45.78, -108.50, 0.2}, {"파고", "Fargo", 46.88, -96.79, 0.25},
        {"디모인", "Des Moines", 41.59, -93.62, 0.7}, {"리틀록", "Little Rock", 34.75, -92.29, 0.7}, {"버밍햄", "Birmingham", 33.52, -86.80, 1.1},
        {"찰스턴", "Charleston", 32.78, -79.93, 0.8}, {"리치먼드", "Richmond", 37.54, -77.44, 1.3}, {"노퍽", "Norfolk", 36.85, -76.29, 1.8},
        {"하트퍼드", "Hartford", 41.76, -72.67, 1.2}, {"프로비던스", "Providence", 41.82, -71.41, 1.6}, {"포틀랜드(메인)", "Portland ME", 43.66, -70.26, 0.5},
        {"올버니", "Albany", 42.65, -73.75, 0.9}, {"샤이엔", "Cheyenne", 41.14, -104.82, 0.1}, {"샌타페이", "Santa Fe", 35.69, -105.94, 0.15},
        {"리노", "Reno", 39.53, -119.81, 0.5}, {"주노", "Juneau", 58.30, -134.42, 0.03}, {"페어뱅크스", "Fairbanks", 64.84, -147.72, 0.1},
        {"코퍼스크리스티", "Corpus Christi", 27.80, -97.40, 0.4}, {"모빌", "Mobile", 30.69, -88.04, 0.4}, {"서배너", "Savannah", 32.08, -81.09, 0.4},
        {"녹스빌", "Knoxville", 35.96, -83.92, 0.9}, {"매디슨", "Madison", 43.07, -89.40, 0.7}, {"래피드시티", "Rapid City", 44.08, -103.23, 0.15},
        {"수폴스", "Sioux Falls", 43.55, -96.73, 0.3}, {"위치토", "Wichita", 37.69, -97.34, 0.65}, {"플래그스태프", "Flagstaff", 35.20, -111.65, 0.1},
        {"토론토", "Toronto", 43.65, -79.38, 6.2}, {"몬트리올", "Montreal", 45.50, -73.57, 4.3}, {"밴쿠버", "Vancouver", 49.28, -123.12, 2.6},
        {"캘거리", "Calgary", 51.05, -114.07, 1.5}, {"에드먼턴", "Edmonton", 53.55, -113.49, 1.4}, {"오타와", "Ottawa", 45.42, -75.70, 1.4},
        {"위니펙", "Winnipeg", 49.90, -97.14, 0.8}, {"퀘벡시티", "Quebec City", 46.81, -71.21, 0.8}, {"해밀턴", "Hamilton", 43.26, -79.87, 0.8},
        {"핼리팩스", "Halifax", 44.65, -63.57, 0.45}, {"빅토리아", "Victoria", 48.43, -123.37, 0.4}, {"새스커툰", "Saskatoon", 52.13, -106.67, 0.3},
        {"리자이나", "Regina", 50.45, -104.61, 0.25}, {"세인트존스", "St. John's", 47.56, -52.71, 0.2}, {"화이트호스", "Whitehorse", 60.72, -135.06, 0.03},
        {"옐로나이프", "Yellowknife", 62.45, -114.37, 0.02}, {"선더베이", "Thunder Bay", 48.38, -89.25, 0.12},
        {"멕시코시티", "Mexico City", 19.43, -99.13, 22.0}, {"과달라하라", "Guadalajara", 20.66, -103.35, 5.3}, {"몬테레이", "Monterrey", 25.69, -100.32, 5.3},
        {"푸에블라", "Puebla", 19.04, -98.21, 3.2}, {"티후아나", "Tijuana", 32.51, -117.04, 2.2}, {"레온", "Leon", 21.12, -101.68, 1.9},
        {"시우다드후아레스", "Ciudad Juarez", 31.69, -106.42, 1.5}, {"메리다", "Merida", 20.97, -89.59, 1.3}, {"칸쿤", "Cancun", 21.16, -86.85, 0.9},
        {"치와와", "Chihuahua", 28.63, -106.07, 0.95}, {"에르모시요", "Hermosillo", 29.07, -110.96, 0.9}, {"쿨리아칸", "Culiacan", 24.81, -107.39, 1.0},
        {"베라크루스", "Veracruz", 19.17, -96.13, 0.8}, {"아카풀코", "Acapulco", 16.85, -99.88, 0.85}, {"오악사카", "Oaxaca", 17.07, -96.72, 0.7},
        {"산루이스포토시", "San Luis Potosi", 22.15, -100.98, 1.2}, {"케레타로", "Queretaro", 20.59, -100.39, 1.4}, {"마사틀란", "Mazatlan", 23.25, -106.41, 0.5},
        {"라파스", "La Paz", 24.14, -110.31, 0.3}, {"탐피코", "Tampico", 22.23, -97.86, 0.9}, {"비야에르모사", "Villahermosa", 17.99, -92.93, 0.8},
        {"과테말라시티", "Guatemala City", 14.63, -90.51, 3.0}, {"산살바도르", "San Salvador", 13.69, -89.22, 1.8}, {"테구시갈파", "Tegucigalpa", 14.07, -87.19, 1.4},
        {"마나과", "Managua", 12.11, -86.24, 1.1}, {"산호세", "San Jose CR", 9.93, -84.08, 1.4}, {"파나마시티", "Panama City", 8.98, -79.52, 1.9},
        {"벨리즈시티", "Belize City", 17.50, -88.20, 0.07}, {"아바나", "Havana", 23.11, -82.37, 2.1}, {"산토도밍고", "Santo Domingo", 18.49, -69.93, 3.3},
        {"포르토프랭스", "Port-au-Prince", 18.59, -72.31, 2.8}, {"킹스턴", "Kingston", 17.97, -76.79, 1.2}, {"산후안", "San Juan", 18.47, -66.11, 2.4},
    };
    public static final List<City> CITIES = new ArrayList<>();
    static final int CCELL = 20000;
    static final java.util.Map<Long, List<City>> CGRID = new java.util.HashMap<>();
    static {
        for (int i = 0; i < CITY.length; i++) {
            Object[] c = CITY[i];
            City ci = new City(i + 1, (String) c[0], (String) c[1], (Double) c[2], (Double) c[3], (Double) c[4], false);
            CITIES.add(ci);
            int r = ci.radius + 2500;
            for (int cx = Math.floorDiv(ci.x - r, CCELL); cx <= Math.floorDiv(ci.x + r, CCELL); cx++)
                for (int cz = Math.floorDiv(ci.z - r, CCELL); cz <= Math.floorDiv(ci.z + r, CCELL); cz++)
                    CGRID.computeIfAbsent(Rivers.key(cx, cz), k -> new ArrayList<>()).add(ci);
        }
    }

    // ------------------------------------------------------------------ 읍 (작은 마을)
    static final int TCELL = 26000;
    static final String[] PRE = {"Spring", "Oak", "Maple", "Cedar", "Pine", "Elm", "Ash", "Willow", "Clear", "Fair", "Green", "Red", "White", "Black",
            "Stone", "Iron", "Silver", "Gold", "Rock", "Sand", "Lake", "River", "Mill", "Bridge", "North", "South", "East", "West", "Bear", "Eagle",
            "Fox", "Deer", "Elk", "Pleasant", "Mount", "Glen", "Brook", "Summer", "Winter", "Harmony", "Liberty", "Union", "Center", "Hill", "Valley"};
    static final String[] SUF = {"field", "ville", "ton", "burg", "wood", "dale", "ford", "port", "view", "land", " Falls", " Springs", " Creek",
            " Ridge", " Hollow", " Junction", " Crossing", " Grove", " Harbor", " Point", "brook", "haven", "mont"};
    static final java.util.Map<Long, City> TOWNS = new java.util.concurrent.ConcurrentHashMap<>();
    static final City NO_TOWN = new City(0, "", "", 0, 0, 0, true);

    static City town(int cx, int cz) {
        return TOWNS.computeIfAbsent(Rivers.key(cx, cz), k -> {
            int h = Noise.hash(cx, cz, 0, 901);
            if ((h & 255) < 110) return NO_TOWN;                                   // 약 57% 칸에만 마을
            int x = cx * TCELL + 3000 + (int) (Noise.rnd(cx, cz, 1, 902) * (TCELL - 6000));
            int z = cz * TCELL + 3000 + (int) (Noise.rnd(cx, cz, 2, 903) * (TCELL - 6000));
            Continent.Info in = Continent.info(x, z, new Continent.Info());
            if (in.water != Integer.MIN_VALUE || in.ground > 170 || in.relief > 500 || in.lat > 66) return NO_TOWN;
            for (City c : near(x, z)) if (Math.hypot(c.x - x, c.z - z) < c.radius + 9000) return NO_TOWN;
            String en = PRE[(h >>> 8) % PRE.length] + SUF[(h >>> 16) % SUF.length];
            double lat = Geo.lat(z), lon = Geo.lon(x, lat);
            return new City(-1, en, en, lat, lon, Noise.rnd(cx, cz, 3, 904), true);
        });
    }

    static List<City> near(int x, int z) {
        List<City> l = CGRID.get(Rivers.key(Math.floorDiv(x, CCELL), Math.floorDiv(z, CCELL)));
        return l == null ? List.of() : l;
    }

    /** (x,z) 가 속한 도시·읍 (반지름 + 여유 안) 또는 null */
    public static City settlement(int x, int z) {
        for (City c : near(x, z)) { double d = Math.hypot(x - c.x, z - c.z); if (d < c.radius + 600) return c; }
        int cx = Math.floorDiv(x, TCELL), cz = Math.floorDiv(z, TCELL);
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
            City t = town(cx + dx, cz + dz);
            if (t != NO_TOWN && Math.hypot(x - t.x, z - t.z) < t.radius + 200) return t;
        }
        return null;
    }

    // ------------------------------------------------------------------ 주·도 경계
    public static final class Region {
        public final String name, country; final double[] poly;
        Region(String country, String name, double... poly) { this.country = country; this.name = name; this.poly = poly; }
        public boolean contains(double lon, double lat) {
            boolean in = false; int n = poly.length / 2;
            for (int i = 0, j = n - 1; i < n; j = i++) {
                double xi = poly[2 * i], yi = poly[2 * i + 1], xj = poly[2 * j], yj = poly[2 * j + 1];
                if ((yi > lat) != (yj > lat) && lon < (xj - xi) * (lat - yi) / (yj - yi) + xi) in = !in;
            }
            return in;
        }
    }
    static final String US = "미국", CA = "캐나다";
    public static final Region[] STATES = {
        new Region(US, "워싱턴주", -124.7, 48.4, -123.2, 49.0, -117.0, 49.0, -117.0, 46.0, -119, 46, -121, 45.6, -124, 46.3),
        new Region(US, "오리건주", -124, 46.3, -121, 45.6, -117, 46, -116.9, 44.2, -117, 42, -124.2, 42),
        new Region(US, "캘리포니아주", -124.2, 42, -120, 42, -120, 39, -114.6, 35, -114.7, 32.7, -117.1, 32.5, -118.4, 33.7, -120.6, 34.6, -122.5, 37.7, -124.4, 40.4),
        new Region(US, "네바다주", -120, 42, -114, 42, -114, 36.2, -114.6, 35, -120, 39),
        new Region(US, "아이다호주", -117, 49, -116, 49, -116, 47.9, -115.6, 47.4, -114.3, 46.6, -113.4, 44.8, -111, 44.5, -111, 42, -117, 42, -116.9, 44.2, -117, 46),
        new Region(US, "몬태나주", -116, 49, -104, 49, -104, 45, -111, 45, -111, 44.5, -113.4, 44.8, -114.3, 46.6, -115.6, 47.4, -116, 47.9),
        new Region(US, "와이오밍주", -111, 45, -104, 45, -104, 41, -111, 41),
        new Region(US, "유타주", -114, 42, -111, 42, -111, 41, -109, 41, -109, 37, -114, 37),
        new Region(US, "애리조나주", -114.6, 35, -114, 36.2, -114, 37, -109, 37, -109, 31.3, -111, 31.3, -114.8, 32.5),
        new Region(US, "콜로라도주", -109, 41, -102, 41, -102, 37, -109, 37),
        new Region(US, "뉴멕시코주", -109, 37, -103, 37, -103, 32, -106.6, 32, -106.5, 31.8, -108.2, 31.8, -108.2, 31.3, -109, 31.3),
        new Region(US, "노스다코타주", -104, 49, -97.2, 49, -96.6, 46, -104, 46),
        new Region(US, "사우스다코타주", -104, 46, -96.6, 46, -96.5, 42.5, -98.5, 43, -104, 43),
        new Region(US, "네브래스카주", -104, 43, -98.5, 43, -96.5, 42.5, -95.3, 40, -102, 40, -102, 41, -104, 41),
        new Region(US, "캔자스주", -102, 40, -95.3, 40, -94.6, 39, -94.6, 37, -102, 37),
        new Region(US, "오클라호마주", -103, 37, -94.6, 37, -94.4, 33.6, -97, 33.8, -100, 34.6, -100, 36.5, -103, 36.5),
        new Region(US, "텍사스주", -106.6, 32, -103, 32, -103, 36.5, -100, 36.5, -100, 34.6, -97, 33.8, -94.4, 33.6, -94, 33, -94, 31, -93.8, 29.7, -94.8, 29.3, -96.5, 28.3, -97.4, 27.4, -97.2, 25.9, -99.5, 27.5, -101, 29.8, -103, 29, -104.5, 29.6, -106.5, 31.8),
        new Region(US, "미네소타주", -97.2, 49, -95.2, 49, -95.2, 49.4, -89.5, 48, -92.1, 46.7, -92.3, 46.1, -92.8, 45.6, -91.2, 43.5, -96.5, 43.5, -96.6, 46),
        new Region(US, "아이오와주", -96.5, 43.5, -91.2, 43.5, -90.6, 42.5, -91.4, 40.4, -95.8, 40.6, -96.5, 42.5),
        new Region(US, "미주리주", -95.8, 40.6, -91.4, 40.4, -90.2, 38.8, -89.5, 37, -90.1, 36, -94.6, 36.5, -94.6, 39, -95.3, 40),
        new Region(US, "아칸소주", -94.6, 36.5, -90.1, 36, -91.2, 33, -94, 33, -94.4, 33.6),
        new Region(US, "루이지애나주", -94, 33, -91.2, 33, -91.6, 31, -89.7, 31, -89.6, 30.2, -89.2, 29.2, -90.5, 29.1, -91.8, 29.5, -93.8, 29.7, -94, 31),
        new Region(US, "위스콘신주", -92.1, 46.7, -90.4, 46.6, -88, 46, -87.5, 45.1, -87.8, 42.5, -90.6, 42.5, -91.2, 43.5, -92.8, 45.6, -92.3, 46.1),
        new Region(US, "일리노이주", -90.6, 42.5, -87.8, 42.5, -87.5, 41.7, -87.5, 39.5, -88.1, 37.5, -89.1, 37, -89.5, 37, -90.2, 38.8, -91.4, 40.4),
        new Region(US, "미시간주", -86.8, 41.8, -84.8, 41.7, -83.4, 41.7, -82.4, 43, -82.4, 43.9, -83.9, 43.7, -83.4, 44.9, -84.6, 45.8, -85.4, 45.2, -86.4, 44, -86.3, 42.4),
        new Region(US, "미시간주", -90.4, 46.6, -88, 46.9, -84.6, 46.5, -84.8, 46, -87, 45.5, -88, 46),
        new Region(US, "인디애나주", -87.5, 41.7, -84.8, 41.7, -84.8, 39.1, -86, 38, -88.1, 37.5, -87.5, 39.5),
        new Region(US, "오하이오주", -84.8, 41.7, -83.4, 41.7, -80.5, 42, -80.5, 40.6, -80.7, 39.7, -82.6, 38.4, -84.8, 39.1),
        new Region(US, "켄터키주", -89.5, 36.5, -89.1, 37, -88.1, 37.5, -86, 38, -84.8, 39.1, -82.6, 38.4, -82, 37.5, -83.7, 36.6),
        new Region(US, "테네시주", -90.3, 35, -90.1, 36, -89.5, 36.5, -83.7, 36.6, -81.7, 36.6, -84.3, 35, -88.2, 35),
        new Region(US, "미시시피주", -91.6, 31, -91.2, 33, -90.3, 35, -88.2, 35, -88.4, 30.4, -89.6, 30.2, -89.7, 31),
        new Region(US, "앨라배마주", -88.2, 35, -85.6, 35, -85, 32, -85, 31, -87.6, 31, -87.5, 30.3, -88.4, 30.4),
        new Region(US, "조지아주", -85.6, 35, -83.1, 35, -81, 32.1, -81.4, 30.7, -84.9, 30.7, -85, 32),
        new Region(US, "플로리다주", -87.6, 31, -85, 31, -84.9, 30.7, -81.4, 30.7, -81.3, 29.9, -80.6, 28.4, -80, 26.7, -80.05, 25.3, -81.1, 25.1, -81.8, 26.1, -82.7, 27.7, -82.9, 29.1, -84, 30, -85.4, 29.7, -86.5, 30.4, -87.5, 30.3),
        new Region(US, "사우스캐롤라이나주", -83.1, 35, -80.8, 35.1, -78.5, 33.8, -79.2, 33.2, -80.4, 32.4, -81, 32.1),
        new Region(US, "노스캐롤라이나주", -84.3, 35, -83.1, 35, -80.8, 35.1, -78.5, 33.8, -77, 34.6, -75.5, 35.3, -75.9, 36.5, -81.7, 36.6),
        new Region(US, "버지니아주", -83.7, 36.6, -75.9, 36.5, -76, 37.6, -77, 38.4, -77.5, 39, -78.3, 39.4, -80.3, 38.5, -82, 37.5),
        new Region(US, "웨스트버지니아주", -82.6, 38.4, -80.7, 39.7, -80.5, 40.6, -79.5, 39.7, -77.7, 39.3, -78.3, 39.4, -80.3, 38.5, -82, 37.5),
        new Region(US, "메릴랜드주", -79.5, 39.7, -75.8, 39.7, -75.7, 38.5, -75.1, 38, -76, 38, -77, 38.4, -77.5, 39, -77.7, 39.3),
        new Region(US, "델라웨어주", -75.8, 39.7, -75.4, 39.8, -75.1, 38.5, -75.7, 38.5),
        new Region(US, "뉴저지주", -75.6, 39.6, -74.7, 41.3, -74, 41, -74, 40.4, -74.1, 39.7, -74.9, 38.9),
        new Region(US, "펜실베이니아주", -80.5, 42, -75.3, 42, -74.7, 41.3, -75.1, 40.1, -75.8, 39.7, -80.5, 39.7),
        new Region(US, "뉴욕주", -79.8, 42.0, -79.0, 42.6, -79.0, 43.3, -76.3, 43.5, -76.2, 44.2, -75.3, 44.9, -74.7, 45, -73.3, 45, -73.3, 42.7, -73.5, 41.2, -71.9, 41.1, -73.9, 40.5, -74, 41, -74.7, 41.3, -75.3, 42),
        new Region(US, "코네티컷주", -73.5, 41.2, -73.5, 42.05, -71.8, 42, -71.8, 41.3),
        new Region(US, "로드아일랜드주", -71.8, 42, -71.4, 42, -71.1, 41.5, -71.8, 41.3),
        new Region(US, "매사추세츠주", -73.5, 42.05, -73.3, 42.7, -71.3, 42.7, -70.7, 42.9, -70.6, 42.4, -70, 41.8, -70.7, 41.5, -71.1, 41.5, -71.4, 42, -71.8, 42),
        new Region(US, "버몬트주", -73.3, 45, -71.5, 45, -72.5, 42.7, -73.3, 42.7),
        new Region(US, "뉴햄프셔주", -71.5, 45.3, -71, 45.3, -70.7, 43.1, -71.3, 42.7, -72.5, 42.7, -71.5, 45),
        new Region(US, "메인주", -71, 45.3, -70.3, 46, -69.2, 47.5, -67.8, 47.1, -67.8, 45.7, -67, 44.8, -70.7, 43.1),
        new Region(US, "알래스카주", -141, 69.7, -157, 71.2, -166, 68.8, -168, 65.5, -161, 64.5, -165.5, 62.3, -161.8, 58.6, -158, 56.3, -164.8, 54.4, -151.5, 59.2, -147, 60.8, -141, 60, -139, 59.6, -135.5, 58.5, -132, 55.5, -130, 55.5, -130, 56.1, -133.5, 58.5, -137.5, 59.2, -139, 60.3, -141, 60.3),
        new Region(CA, "브리티시컬럼비아주", -139, 60, -120, 60, -120, 53.8, -114.1, 49, -123.3, 49, -128, 51, -131, 55, -136, 59),
        new Region(CA, "앨버타주", -120, 60, -110, 60, -110, 49, -114.1, 49, -120, 53.8),
        new Region(CA, "서스캐처원주", -110, 60, -102, 60, -102, 49, -110, 49),
        new Region(CA, "매니토바주", -102, 60, -94.8, 60, -89, 56.8, -95.2, 52.8, -95.2, 49, -102, 49),
        new Region(CA, "온타리오주", -95.2, 52.8, -89, 56.8, -82.3, 55.1, -79.5, 51.5, -79.5, 47.3, -74.5, 45.3, -74.7, 45, -76.3, 44.1, -79.8, 43.3, -82.5, 42, -83.1, 42.3, -82.4, 43, -84.8, 46, -84.6, 46.5, -89.4, 48, -95.2, 49),
        new Region(CA, "퀘벡주", -79.5, 51.5, -79.5, 62.5, -73, 62.5, -65, 60.3, -67, 58.5, -64, 55, -67, 54.5, -67, 52.8, -64, 52, -57.1, 51.5, -64, 50.2, -66.5, 49.2, -64.2, 48.8, -66.5, 48, -69.2, 47.5, -70.3, 46, -71, 45.3, -74.7, 45, -74.5, 45.3, -79.5, 47.3),
        new Region(CA, "뉴펀들랜드래브라도주", -64, 60.3, -60, 55.5, -56, 52.5, -57.1, 51.5, -64, 52, -67, 52.8, -67, 54.5, -64, 55, -67, 58.5),
        new Region(CA, "뉴펀들랜드래브라도주", -59.6, 47.5, -55.5, 51.8, -52.5, 47.5, -53.6, 46.5, -56, 47.4),
        new Region(CA, "뉴브런즈윅주", -69.2, 47.5, -66.5, 48, -64.5, 47.8, -64.6, 46.2, -66.1, 45, -67.8, 45.7, -67.8, 47.1),
        new Region(CA, "노바스코샤주", -66.1, 45, -64.6, 46.2, -61.3, 45.6, -60, 46.2, -59.7, 45.9, -61, 45.1, -63.5, 44.6, -65.8, 43.4),
        new Region(CA, "유콘 준주", -141, 69.7, -136, 69, -133.5, 68, -129, 62, -124, 60, -141, 60),
        new Region(CA, "노스웨스트 준주", -136, 69, -120, 71, -102, 68, -102, 60, -124, 60, -129, 62, -133.5, 68),
        new Region(CA, "누나부트 준주", -102, 68, -102, 60, -94.8, 60, -90, 64, -80, 68, -85, 69.5, -96, 68.5),
        new Region(CA, "누나부트 준주", -90, 72, -80, 73.8, -71, 71, -64, 67, -62, 66.5, -65, 64.6, -68, 63, -74, 64.5, -78, 65, -79, 69, -86, 70),
    };
    /** 멕시코 주·중미·카리브: (나라, 이름, 위도, 경도) — 가장 가까운 곳 */
    static final Object[][] SOUTH = {
        {"멕시코", "바하칼리포르니아주", 31.0, -115.5}, {"멕시코", "바하칼리포르니아수르주", 25.5, -111.5}, {"멕시코", "소노라주", 29.5, -110.5},
        {"멕시코", "치와와주", 28.5, -106.0}, {"멕시코", "코아우일라주", 27.5, -102.0}, {"멕시코", "누에보레온주", 25.6, -99.9}, {"멕시코", "타마울리파스주", 24.0, -98.5},
        {"멕시코", "시날로아주", 25.0, -107.5}, {"멕시코", "두랑고주", 24.5, -104.7}, {"멕시코", "사카테카스주", 23.0, -102.6}, {"멕시코", "산루이스포토시주", 22.5, -100.5},
        {"멕시코", "나야리트주", 21.8, -104.8}, {"멕시코", "할리스코주", 20.5, -103.5}, {"멕시코", "과나후아토주", 21.0, -101.2}, {"멕시코", "케레타로주", 20.8, -99.9},
        {"멕시코", "이달고주", 20.5, -98.8}, {"멕시코", "베라크루스주", 19.5, -96.5}, {"멕시코", "멕시코주", 19.4, -99.6}, {"멕시코", "멕시코시티", 19.4, -99.13},
        {"멕시코", "푸에블라주", 18.8, -97.9}, {"멕시코", "미초아칸주", 19.2, -101.8}, {"멕시코", "게레로주", 17.5, -100.0}, {"멕시코", "오악사카주", 16.9, -96.4},
        {"멕시코", "치아파스주", 16.4, -92.6}, {"멕시코", "타바스코주", 18.0, -92.6}, {"멕시코", "캄페체주", 19.0, -90.4}, {"멕시코", "유카탄주", 20.8, -89.0},
        {"멕시코", "킨타나로오주", 19.5, -88.0}, {"과테말라", "과테말라", 15.5, -90.3}, {"벨리즈", "벨리즈", 17.2, -88.7}, {"엘살바도르", "엘살바도르", 13.7, -88.9},
        {"온두라스", "온두라스", 14.8, -86.6}, {"니카라과", "니카라과", 12.8, -85.2}, {"코스타리카", "코스타리카", 10.0, -84.2}, {"파나마", "파나마", 8.6, -80.5},
        {"쿠바", "쿠바", 21.8, -79.5}, {"아이티", "아이티", 19.0, -72.6}, {"도미니카 공화국", "도미니카 공화국", 18.8, -70.3}, {"자메이카", "자메이카", 18.1, -77.3},
        {"미국", "푸에르토리코", 18.2, -66.5}, {"바하마", "바하마", 25.0, -77.5}, {"그린란드", "그린란드", 70.0, -45.0},
    };

    // ------------------------------------------------------------------ 카운티
    static final String[] COUNTY = {"Washington", "Jefferson", "Franklin", "Jackson", "Lincoln", "Madison", "Clay", "Monroe", "Marion", "Union",
            "Montgomery", "Wayne", "Grant", "Greene", "Warren", "Clark", "Lake", "Polk", "Fayette", "Marshall", "Hamilton", "Carroll", "Douglas", "Johnson",
            "Adams", "Lawrence", "Morgan", "Perry", "Scott", "Shelby", "Benton", "Butler", "Calhoun", "Columbia", "Crawford", "Dallas", "Decatur", "Hancock",
            "Harrison", "Henry", "Knox", "Lee", "Logan", "Mercer", "Orange", "Pike", "Putnam", "Randolph", "Sullivan", "Taylor", "Wilson", "Boone", "Brown",
            "Cass", "Clinton", "Hardin", "Houston", "Jasper", "Lafayette", "Lewis", "Mason", "Newton", "Ozark", "Sierra", "Mesa", "Coconino", "Pima", "Kern",
            "Yuma", "Cherokee", "Delaware", "Essex", "Kent", "Middlesex", "Norfolk", "Plymouth", "Suffolk", "Bristol", "Cumberland", "York", "Somerset"};
    static final int KCELL = 40000;

    /** 지역 이름 묶음: [나라, 주·도, 카운티(군), 시·읍(없으면 "")] */
    public static String[] where(int x, int z) {
        double lat = Geo.lat(z), lon = Geo.lon(x, lat);
        String country = "", state = "";
        for (Region r : STATES) if (r.contains(lon, lat)) { country = r.country; state = r.name; break; }
        if (state.isEmpty()) {                                                // 해안선 근처라 다각형 밖이면 가장 가까운 주
            double bd = 1e9; Region br = null;
            for (Region r : STATES) for (int i = 0; i < r.poly.length; i += 2) {
                double d = Math.hypot((lon - r.poly[i]) * Math.cos(Math.toRadians(lat)), lat - r.poly[i + 1]);
                if (d < bd) { bd = d; br = r; }
            }
            if (br != null && bd < 1.2) { country = br.country; state = br.name; }
        }
        if (state.isEmpty()) {
            double best = 1e9;
            for (Object[] s : SOUTH) {
                double d = Math.hypot((lon - (Double) s[3]) * Math.cos(Math.toRadians(lat)), lat - (Double) s[2]);
                if (d < best) { best = d; country = (String) s[0]; state = (String) s[1]; }
            }
            if (best > 9 || lat > 33 && !state.equals("그린란드")) { country = lat > 49 ? CA : US; state = "변경 지대"; }
        }
        // 카운티: 40km 칸 (주 이름까지 섞어서 이웃 주와 겹치지 않게)
        int kx = Math.floorDiv(x + (int) (6000 * Noise.simplex(x / 30000.0, z / 30000.0)), KCELL), kz = Math.floorDiv(z + (int) (6000 * Noise.simplex(x / 30000.0 + 9, z / 30000.0)), KCELL);
        int kh = Noise.hash(kx, kz, state.hashCode(), 905) & 0x7fffffff;
        String county = COUNTY[kh % COUNTY.length] + (country.equals(CA) ? " 디비전" : country.equals("멕시코") ? " 무니시피오" : " 카운티");
        City c = settlement(x, z);
        if (Math.abs(x) < 6500 && Math.abs(z) < 6500) { country = US; state = "뉴욕주"; county = "뉴컬럼비아 격리 구역"; return new String[]{country, state, county, "격리 도시"}; }
        return new String[]{country, state, county, c == null ? "" : (c.town ? c.en : c.name)};
    }
}
