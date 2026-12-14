package com.example.encroach.world.geo;

import com.example.encroach.world.city.Noise;

import static com.example.encroach.world.city.Pal.*;

/**
 * 북미 자연 지형 (도시 밖). 고도 자료(Dem) + 세부 잡음(산 능선·구릉) + 큰 강 + 지역별 지표·바이옴 종류.
 * 높이 압축: 마인크래프트 높이(384)에 맞춰 0m→y63, 1000m→y~102, 3000m→y~146, 6000m→y~200 근처.
 */
public final class Continent {
    private Continent() {}
    public static final int MIN_Y = -64, HEIGHT = 384, SEA = 62;

    /** 바이옴 종류 (CityBiomeSource 가 바닐라 바이옴으로 바꿈) */
    public enum Kind {
        DEEP_OCEAN, OCEAN, COLD_OCEAN, FROZEN_OCEAN, WARM_OCEAN, LUKEWARM_OCEAN, RIVER, FROZEN_RIVER, LAKE,
        BEACH, SNOWY_BEACH, STONY_SHORE, PLAINS, SUNFLOWER, FOREST, BIRCH, DARK_FOREST, FLOWER_FOREST, SWAMP, MANGROVE,
        TAIGA, SNOWY_TAIGA, OLD_SPRUCE, OLD_PINE, SNOWY_PLAINS, ICE_SPIKES, DESERT, BADLANDS, ERODED, WOODED_BADLANDS,
        SAVANNA, SAVANNA_PLATEAU, JUNGLE, SPARSE_JUNGLE, MEADOW, GROVE, SNOWY_SLOPES, JAGGED, FROZEN_PEAKS, STONY_PEAKS, WINDSWEPT, WINDSWEPT_FOREST
    }

    /** 한 열의 지형 정보 (스레드마다 하나) */
    public static final class Info {
        public double lat, lon, T, D, relief;
        public int ground, water;    // 지표 높이, 수면 높이(물 없으면 Integer.MIN_VALUE)
        public boolean river, lake, ocean;
        public Kind kind;
    }
    private static final ThreadLocal<Info> INFO = ThreadLocal.withInitial(Info::new);
    private static final ThreadLocal<double[]> TMP = ThreadLocal.withInitial(() -> new double[2]);

    static double H(double e) { return 205.0 * (1 - Math.exp(-Math.max(0, e) / 2600.0)); }
    static double Dep(double d) { return 3 + 48 * (1 - Math.exp(-d / 700.0)); }

    public static Info info(int x, int z) { return info(x, z, INFO.get()); }

    /** 결과를 넘겨받은 그릇에 채움 (다른 계산 중간에 따로 쓸 때) */
    public static Info info(int x, int z, Info in) {
        double lat = Geo.lat(z), lon = Geo.lon(x, lat);
        // 해안선을 울퉁불퉁하게: 좌표를 살짝 비틂 (약 2km)
        double wx = 0.018 * Noise.fbm(x / 9000.0, z / 9000.0, 3) + 0.006 * Noise.simplex(x / 1700.0, z / 1700.0);
        double wz = 0.014 * Noise.fbm(x / 9000.0 + 31, z / 9000.0, 3) + 0.005 * Noise.simplex(x / 1700.0 + 9, z / 1700.0);
        double[] s = TMP.get();
        Dem.sample(lon + wx, lat + wz, s);
        in.lat = lat; in.lon = lon; in.T = s[0]; in.D = s[1];
        in.relief = Dem.relief(lon, lat);
        double base = 63 + H(in.T);
        in.river = in.lake = in.ocean = false;
        in.water = Integer.MIN_VALUE;
        if (in.D > 1.5) {                                                      // 바다·호수
            in.water = (int) Math.round(base - 1);
            in.ocean = in.T < 1; in.lake = !in.ocean;
            in.ground = (int) Math.round(in.water - Dep(in.D) + 1.5 * Noise.simplex(x / 45.0, z / 45.0));
        } else {
            double coast = Noise.smooth(1.5, 0, in.D);                         // 물가 0 → 내륙 1
            double M = Math.max(Noise.smooth(250, 900, in.relief), Noise.smooth(1100, 2600, in.T));
            double ridged = Noise.ridged(x / 1100.0, z / 1100.0, 4), fine = Noise.fbm(x / 260.0, z / 260.0, 3);
            double mtn = 70 * Math.pow(ridged, 1.6) - 18 + 16 * fine;
            double hillAmp = 4 + 11 * Math.max(0, Noise.fbm(x / 7000.0, z / 7000.0, 2));
            double hills = hillAmp * Noise.fbm(x / 800.0, z / 800.0, 3) + 2.2 * Noise.fbm(x / 95.0, z / 95.0, 2);
            double detail = M * mtn + (1 - M) * hills;
            double g = base + coast * detail;
            // 큰 강
            double[] r = Rivers.near(x, z);
            if (r != null) {
                double d = r[0], w = r[1];
                double lvl = Math.min(base - 2, g - 1);
                if (d < w) {
                    in.river = true;
                    in.water = (int) Math.round(Math.max(SEA, lvl));
                    double t = d / w;
                    g = in.water - 2 - (r[2] * 0.12) * (1 - t * t) - 1.5;
                } else {
                    double bank = Noise.smooth(w, w * 2.2 + 30, d);
                    g = Noise.lerp(Math.max(SEA + 1, lvl + 1), g, bank);
                }
            }
            if (g < SEA + 1 && in.water == Integer.MIN_VALUE) g = SEA + 1;
            in.ground = (int) Math.round(Math.min(316, g));
        }
        in.kind = kind(in, x, z);
        return in;
    }

    // ------------------------------------------------------------------ 바이옴 종류
    static Kind kind(Info in, int x, int z) {
        // 경계가 자로 그은 듯하지 않게 위경도를 흔들어서 판정 (큰 굴곡 ±2° + 작은 굴곡)
        double lat = in.lat + 1.6 * Noise.fbm(x / 260000.0, z / 260000.0, 3) + 0.35 * Noise.simplex(x / 30000.0, z / 30000.0);
        double lon = in.lon + 2.2 * Noise.fbm(x / 260000.0 + 77, z / 260000.0, 3) + 0.45 * Noise.simplex(x / 30000.0 + 5, z / 30000.0);
        double n = Noise.fbm(x / 2600.0, z / 2600.0, 2), n2 = Noise.simplex(x / 900.0 + 17, z / 900.0);
        if (in.ocean) {
            if (in.D > 1200) return lat > 55 ? Kind.FROZEN_OCEAN : lat < 26 ? Kind.LUKEWARM_OCEAN : Kind.DEEP_OCEAN;
            return lat > 58 ? Kind.FROZEN_OCEAN : lat > 46 ? Kind.COLD_OCEAN : lat < 24 ? Kind.WARM_OCEAN : lat < 32 ? Kind.LUKEWARM_OCEAN : Kind.OCEAN;
        }
        if (in.lake) return lat > 58 ? Kind.FROZEN_RIVER : Kind.LAKE;
        if (in.river) return lat > 60 ? Kind.FROZEN_RIVER : Kind.RIVER;
        int g = in.ground;
        // 해변
        if (in.D > 0.05 && g <= SEA + 3) return lat > 56 ? Kind.SNOWY_BEACH : in.relief > 400 ? Kind.STONY_SHORE : Kind.BEACH;
        // 높은 산
        double snow = 200 - Math.max(0, lat - 35) * 2.2;                     // 북쪽일수록 낮은 곳부터 눈
        if (g > snow + 25) return in.relief > 500 ? (lat > 50 ? Kind.FROZEN_PEAKS : Kind.JAGGED) : Kind.SNOWY_SLOPES;
        if (g > snow) return in.relief > 450 ? Kind.SNOWY_SLOPES : Kind.GROVE;
        if (g > snow - 22 && in.relief > 300) return lat > 45 ? Kind.GROVE : Kind.MEADOW;
        // 북극·아북극
        if (lat > 63 || (lat > 58 && lon > -100 && lon < -60)) return n > 0.6 ? Kind.ICE_SPIKES : Kind.SNOWY_PLAINS;
        if (lat > 56) return n > 0.1 ? Kind.SNOWY_TAIGA : Kind.TAIGA;
        if (lat > 50) return lon < -125 ? Kind.OLD_SPRUCE : n > 0.35 ? Kind.OLD_PINE : Kind.TAIGA;
        // 서부
        if (lon < -121.5 && lat > 40) return n > -0.2 ? Kind.OLD_SPRUCE : Kind.TAIGA;                       // 태평양 북서부 숲
        if (lon < -114 && lat > 32 && lat <= 40 && lon > -124.5) {                                          // 캘리포니아
            if (lon > -118 && lat < 37.5) return Kind.DESERT;                                               // 모하비
            return n > 0.3 ? Kind.SAVANNA : n > -0.2 ? Kind.PLAINS : Kind.FOREST;
        }
        if (lon > -114.5 && lon < -106.5 && lat > 35 && lat < 39.5 && in.T > 1300) return n2 > 0.3 ? Kind.ERODED : n2 > -0.4 ? Kind.BADLANDS : Kind.WOODED_BADLANDS;   // 콜로라도 고원
        if (lon > -120 && lon < -110 && lat > 36 && lat < 45) return in.T > 1900 ? Kind.WINDSWEPT : n > 0.4 ? Kind.SAVANNA_PLATEAU : Kind.DESERT;   // 그레이트베이슨
        if (lon > -117 && lon < -103 && lat > 25 && lat <= 36) return n > 0.55 ? Kind.SAVANNA : Kind.DESERT;           // 남서부 사막
        if (lon < -104 && lat > 39 && in.relief > 200) return n > 0 ? Kind.WINDSWEPT_FOREST : Kind.TAIGA;               // 로키 산록
        // 대평원
        if (lon > -105 && lon < -97 && lat > 29 && lat <= 50) return n > 0.5 ? Kind.SUNFLOWER : n < -0.55 ? Kind.SAVANNA : Kind.PLAINS;
        // 멕시코·중미·카리브
        if (lat < 21) return in.T > 1500 ? (n > 0 ? Kind.FOREST : Kind.MEADOW) : (n > -0.3 ? Kind.JUNGLE : Kind.SPARSE_JUNGLE);
        if (lat <= 29 && lon < -97) return in.T > 1400 ? (n > 0.2 ? Kind.SAVANNA_PLATEAU : Kind.DESERT) : (n > 0.2 ? Kind.SAVANNA : Kind.DESERT);
        // 남동부
        if (lat < 27.5 && lon > -83) return in.T < 15 ? Kind.MANGROVE : Kind.SWAMP;
        if (lat < 31.5 && lon > -95.5 && in.T < 40) return n2 > -0.1 ? Kind.SWAMP : Kind.FOREST;
        if (lat < 37 && lon > -97) return n > 0.35 ? Kind.DARK_FOREST : n > -0.25 ? Kind.FOREST : Kind.FLOWER_FOREST;
        // 중서부·동북부·캐나다 남부
        if (lon > -97 && lon < -84 && lat < 46) return n > 0.3 ? Kind.FOREST : n > -0.1 ? Kind.PLAINS : Kind.SUNFLOWER;
        if (lat > 45) return n > 0.2 ? Kind.TAIGA : Kind.BIRCH;
        return n > 0.4 ? Kind.DARK_FOREST : n > 0.0 ? Kind.FOREST : n > -0.4 ? Kind.BIRCH : Kind.PLAINS;
    }

    // ------------------------------------------------------------------ 열 채우기
    /** 자연 지형 한 열. 반환: 지표 높이 */
    public static int column(int x, int z, short[] col, Info in) {
        java.util.Arrays.fill(col, AIR);
        int g = in.ground;
        for (int y = MIN_Y; y <= g; y++) {
            short b;
            if (y <= MIN_Y + 4 && Noise.rnd(x, y, z, 1) < (MIN_Y + 5 - y) / 5.0) b = BEDROCK;
            else if (y < (int) (4 * Noise.simplex(x / 20.0, z / 20.0))) b = DEEPSLATE;
            else b = STONE;
            col[y - MIN_Y] = b;
        }
        surface(x, z, in, col);
        if (in.water != Integer.MIN_VALUE) for (int y = g + 1; y <= in.water; y++) col[y - MIN_Y] = WATER;
        return g;
    }

    static void set(short[] col, int y, short b) { if (y >= MIN_Y && y < MIN_Y + HEIGHT) col[y - MIN_Y] = b; }

    static void surface(int x, int z, Info in, short[] col) {
        int g = in.ground;
        if (in.water != Integer.MIN_VALUE) {                                  // 물 바닥
            short bed = in.ocean && in.D > 300 ? GRAVEL : (Noise.rnd(x, 0, z, 9) < 0.55 ? SAND : (in.river ? GRAVEL : DIRT));
            for (int k = 0; k < 3; k++) set(col, g - k, bed);
            return;
        }
        boolean steep = in.relief > 700 && Noise.simplex(x / 60.0, z / 60.0) > 0.1;
        short top, under; int depth = 4;
        switch (in.kind) {
            case BEACH -> { top = SAND; under = SAND; }
            case SNOWY_BEACH -> { top = SAND; under = GRAVEL; }
            case STONY_SHORE -> { top = STONE; under = STONE; }
            case DESERT -> { top = SAND; under = SAND; depth = 6; }
            case BADLANDS, ERODED, WOODED_BADLANDS -> { badlands(x, z, g, col); return; }
            case SNOWY_SLOPES, JAGGED, FROZEN_PEAKS -> { top = steep ? STONE : SNOW; under = STONE; }
            case STONY_PEAKS, WINDSWEPT -> { top = steep ? STONE : (Noise.rnd(x, 1, z, 3) < 0.4 ? GRAVEL : GRASS); under = STONE; }
            case SWAMP, MANGROVE -> { top = GRASS; under = DIRT; }
            case SAVANNA_PLATEAU, SAVANNA -> { top = Noise.simplex(x / 25.0, z / 25.0) > 0.5 ? COARSE : GRASS; under = DIRT; }
            case OLD_SPRUCE, OLD_PINE -> { top = Noise.simplex(x / 18.0, z / 18.0) > 0.3 ? PODZOL : GRASS; under = DIRT; }
            default -> { top = steep ? STONE : GRASS; under = DIRT; }
        }
        set(col, g, top);
        for (int k = 1; k < depth; k++) set(col, g - k, under);
        if (in.kind == Kind.DESERT) for (int k = depth; k < depth + 4; k++) set(col, g - k, SANDSTONE_S);
    }

    /** 메사: 층층이 색 다른 테라코타 */
    static final short[] BANDS = {TERRACOTTA, RED_TC, TERRACOTTA, WHITE_TC, LG_TC, TERRACOTTA, BROWN_TC, RED_TC, TERRACOTTA, TERRACOTTA};
    static void badlands(int x, int z, int g, short[] col) {
        set(col, g, Noise.simplex(x / 30.0, z / 30.0) > 0.2 ? RED_SANDSTONE_S : TERRACOTTA);
        for (int k = 1; k < 18; k++) {
            int y = g - k;
            set(col, y, BANDS[Math.floorMod(y + (int) (3 * Noise.simplex(x / 200.0, z / 200.0)), BANDS.length)]);
        }
    }
}
