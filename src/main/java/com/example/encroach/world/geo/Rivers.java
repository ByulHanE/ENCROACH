package com.example.encroach.world.geo;

import com.example.encroach.world.city.Noise;

import java.util.ArrayList;
import java.util.List;

/** 북미의 큰 강 (경도, 위도 꺾은선 + 폭). 투영 좌표로 미리 바꿔 격자 색인에 넣어 둠 */
public final class Rivers {
    private Rivers() {}
    /** 이름, 폭(블록), 점들 */
    static final Object[][] DATA = {
        {"미시시피강", 150, new double[]{-95.2, 47.2, -94.4, 46.0, -93.3, 44.9, -92.0, 44.4, -91.2, 43.3, -90.6, 41.5, -91.4, 40.4, -90.2, 38.8, -89.5, 37.0, -89.9, 35.5, -90.9, 33.5, -91.4, 31.5, -91.2, 30.5, -90.1, 29.95, -89.4, 29.2}},
        {"미주리강", 80, new double[]{-111.5, 45.9, -110.0, 47.8, -106.0, 48.0, -101.3, 47.4, -100.4, 44.4, -97.4, 42.8, -95.9, 41.3, -94.6, 39.1, -92.2, 38.6, -90.2, 38.8}},
        {"오하이오강", 110, new double[]{-80.0, 40.4, -81.4, 39.4, -82.6, 38.6, -84.5, 39.1, -85.8, 38.3, -87.6, 37.9, -89.2, 37.0}},
        {"테네시강", 70, new double[]{-83.9, 36.0, -85.3, 35.0, -86.5, 34.6, -88.2, 35.1, -88.1, 37.0}},
        {"아칸소강", 55, new double[]{-106.2, 39.2, -104.6, 38.3, -100.0, 37.8, -97.3, 37.7, -95.4, 35.8, -92.3, 34.7, -91.2, 33.8}},
        {"레드강", 50, new double[]{-101.0, 34.6, -97.5, 33.9, -94.0, 33.5, -93.0, 31.5, -91.7, 31.0}},
        {"리오그란데강", 40, new double[]{-106.9, 37.7, -106.7, 35.1, -106.8, 32.3, -106.5, 31.8, -104.4, 29.6, -103.2, 29.0, -101.0, 29.6, -99.5, 27.5, -97.2, 25.95}},
        {"콜로라도강", 45, new double[]{-105.8, 40.4, -107.3, 39.5, -109.6, 38.6, -110.8, 37.2, -111.6, 36.8, -112.5, 36.2, -114.0, 36.0, -114.6, 35.0, -114.6, 32.7, -114.8, 31.8}},
        {"컬럼비아강", 130, new double[]{-117.0, 50.5, -118.0, 49.0, -119.2, 47.5, -119.0, 46.2, -121.0, 45.6, -122.8, 45.9, -124.0, 46.25}},
        {"스네이크강", 60, new double[]{-110.7, 44.0, -112.5, 43.0, -114.8, 42.6, -116.9, 43.8, -116.9, 46.4, -119.0, 46.2}},
        {"새크라멘토강", 55, new double[]{-122.4, 41.0, -122.1, 39.5, -121.5, 38.6, -122.0, 38.05}},
        {"허드슨강", 110, new double[]{-74.0, 43.9, -73.7, 42.7, -73.9, 41.5, -73.98, 40.95}},
        {"세인트로렌스강", 260, new double[]{-76.4, 44.2, -75.0, 45.0, -73.6, 45.5, -72.0, 46.4, -71.2, 46.8, -69.5, 48.0, -66.5, 49.2}},
        {"포토맥강", 70, new double[]{-78.5, 39.6, -77.2, 39.0, -77.0, 38.9, -76.3, 38.0}},
        {"서스쿼해나강", 70, new double[]{-76.1, 42.0, -76.9, 40.3, -76.1, 39.55}},
        {"매켄지강", 140, new double[]{-117.0, 61.3, -121.0, 61.7, -123.6, 64.9, -130.0, 67.5, -134.8, 68.8}},
        {"유콘강", 110, new double[]{-135.0, 60.7, -137.5, 62.8, -141.0, 64.6, -145.0, 66.5, -150.0, 65.0, -158.0, 64.0, -162.5, 62.5, -164.5, 62.8}},
        {"서스캐처원·넬슨강", 80, new double[]{-113.5, 53.5, -106.6, 52.1, -104.0, 53.2, -99.0, 53.3, -97.5, 54.5, -93.0, 56.5, -92.5, 57.0}},
        {"프레이저강", 70, new double[]{-120.0, 53.5, -122.5, 52.0, -121.4, 49.4, -123.1, 49.1}},
        {"플랫강", 40, new double[]{-104.9, 40.4, -100.8, 41.1, -98.3, 40.9, -95.9, 41.0}},
    };
    static final int CELL = 40000;
    static final java.util.Map<Long, List<double[]>> GRID = new java.util.HashMap<>();
    static {
        for (Object[] r : DATA) {
            double w = (Integer) r[1]; double[] p = (double[]) r[2];
            for (int i = 0; i + 3 < p.length; i += 2) {
                double ax = Geo.x(p[i], p[i + 1]), az = Geo.z(p[i + 1]), bx = Geo.x(p[i + 2], p[i + 3]), bz = Geo.z(p[i + 3]);
                double[] seg = {ax, az, bx, bz, w};
                double pad = w * 3 + 600;
                int x0 = (int) Math.floor((Math.min(ax, bx) - pad) / CELL), x1 = (int) Math.floor((Math.max(ax, bx) + pad) / CELL);
                int z0 = (int) Math.floor((Math.min(az, bz) - pad) / CELL), z1 = (int) Math.floor((Math.max(az, bz) + pad) / CELL);
                for (int cx = x0; cx <= x1; cx++) for (int cz = z0; cz <= z1; cz++)
                    GRID.computeIfAbsent(key(cx, cz), k -> new ArrayList<>()).add(seg);
            }
        }
    }
    static long key(int a, int b) { return ((long) a << 32) ^ (b & 0xffffffffL); }

    private static final ThreadLocal<double[]> OUT = ThreadLocal.withInitial(() -> new double[3]);

    /** 가까운 강: [거리(구불거림 포함), 반폭, 폭] 또는 null */
    public static double[] near(int x, int z) {
        List<double[]> l = GRID.get(key(Math.floorDiv(x, CELL), Math.floorDiv(z, CELL)));
        if (l == null) return null;
        double best = 1e18, bw = 0;
        double mx = x + 260 * Noise.simplex(x / 2200.0, z / 2200.0), mz = z + 260 * Noise.simplex(x / 2200.0 + 50, z / 2200.0);   // 굽이
        for (double[] s : l) {
            double dx = s[2] - s[0], dz = s[3] - s[1], L2 = dx * dx + dz * dz;
            double t = L2 > 0 ? Math.max(0, Math.min(1, ((mx - s[0]) * dx + (mz - s[1]) * dz) / L2)) : 0;
            double ex = mx - (s[0] + t * dx), ez = mz - (s[1] + t * dz), d = Math.sqrt(ex * ex + ez * ez);
            if (d < best) { best = d; bw = s[4]; }
        }
        if (best > bw * 3 + 400) return null;
        double[] o = OUT.get(); o[0] = best; o[1] = bw / 2; o[2] = bw;
        return o;
    }
}
