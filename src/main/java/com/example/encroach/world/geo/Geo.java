package com.example.encroach.world.geo;

/**
 * 북미 1:1 좌표계 (1블록 = 1m). 사인 곡선(등적) 도법, 중앙 경선 서경 96°.
 * 뉴욕(격리 도시) = 블록 (0, 0), 동쪽 +x, 남쪽 +z.
 * 예) 시카고 ≈ (-1,103,000, -133,000), 로스앤젤레스 ≈ (-3,800,000, 740,000).
 */
public final class Geo {
    private Geo() {}
    public static final double R = 6371000.0, LAT0 = 40.7128, LON0 = -74.006, LONC = -96.0;
    static final double XOFF = R * Math.toRadians(LON0 - LONC) * Math.cos(Math.toRadians(LAT0));

    public static double lat(double z) { return LAT0 - Math.toDegrees(z / R); }
    public static double lon(double x, double lat) {
        double c = Math.max(0.02, Math.cos(Math.toRadians(lat)));
        return LONC + Math.toDegrees((x + XOFF) / (R * c));
    }
    public static double x(double lon, double lat) { return R * Math.toRadians(lon - LONC) * Math.cos(Math.toRadians(lat)) - XOFF; }
    public static double z(double lat) { return -R * Math.toRadians(lat - LAT0); }
}
