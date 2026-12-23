package com.example.encroach.world.city;

/** 도시 설계도용 2D/3D 심플렉스 잡음과 해시 (마인크래프트 클래스 없이 돌아감 — 미리보기에서도 그대로 씀) */
public final class Noise {
    private Noise() {}
    private static final int[] P = new int[512];
    private static final int[][] G3 = {{1,1,0},{-1,1,0},{1,-1,0},{-1,-1,0},{1,0,1},{-1,0,1},{1,0,-1},{-1,0,-1},{0,1,1},{0,-1,1},{0,1,-1},{0,-1,-1}};
    static {
        int[] p = new int[256];
        for (int i = 0; i < 256; i++) p[i] = i;
        long s = 0x5DEECE66DL ^ 20261126L;
        for (int i = 255; i > 0; i--) {
            s = s * 6364136223846793005L + 1442695040888963407L;
            int j = (int) ((s >>> 33) % (i + 1));
            int t = p[i]; p[i] = p[j]; p[j] = t;
        }
        for (int i = 0; i < 512; i++) P[i] = p[i & 255];
    }
    private static final double F2 = 0.5 * (Math.sqrt(3) - 1), G2 = (3 - Math.sqrt(3)) / 6;

    /** -1..1 */
    public static double simplex(double x, double y) {
        double s = (x + y) * F2;
        int i = fastFloor(x + s), j = fastFloor(y + s);
        double t = (i + j) * G2;
        double x0 = x - (i - t), y0 = y - (j - t);
        int i1 = x0 > y0 ? 1 : 0, j1 = 1 - i1;
        double x1 = x0 - i1 + G2, y1 = y0 - j1 + G2, x2 = x0 - 1 + 2 * G2, y2 = y0 - 1 + 2 * G2;
        int ii = i & 255, jj = j & 255;
        double n = 0;
        double t0 = 0.5 - x0 * x0 - y0 * y0;
        if (t0 > 0) { int[] g = G3[P[ii + P[jj]] % 12]; t0 *= t0; n += t0 * t0 * (g[0] * x0 + g[1] * y0); }
        double t1 = 0.5 - x1 * x1 - y1 * y1;
        if (t1 > 0) { int[] g = G3[P[ii + i1 + P[jj + j1]] % 12]; t1 *= t1; n += t1 * t1 * (g[0] * x1 + g[1] * y1); }
        double t2 = 0.5 - x2 * x2 - y2 * y2;
        if (t2 > 0) { int[] g = G3[P[ii + 1 + P[jj + 1]] % 12]; t2 *= t2; n += t2 * t2 * (g[0] * x2 + g[1] * y2); }
        return 70.0 * n;
    }

    /** 3D 값 잡음(격자 해시 + 삼선형) -1..1 : 건물 파손 구멍 같은 덩어리 모양에 씀 */
    public static double value3(double x, double y, double z) {
        int xi = fastFloor(x), yi = fastFloor(y), zi = fastFloor(z);
        double fx = x - xi, fy = y - yi, fz = z - zi;
        fx = fx * fx * (3 - 2 * fx); fy = fy * fy * (3 - 2 * fy); fz = fz * fz * (3 - 2 * fz);
        double c000 = h3(xi, yi, zi), c100 = h3(xi + 1, yi, zi), c010 = h3(xi, yi + 1, zi), c110 = h3(xi + 1, yi + 1, zi);
        double c001 = h3(xi, yi, zi + 1), c101 = h3(xi + 1, yi, zi + 1), c011 = h3(xi, yi + 1, zi + 1), c111 = h3(xi + 1, yi + 1, zi + 1);
        double x00 = c000 + (c100 - c000) * fx, x10 = c010 + (c110 - c010) * fx, x01 = c001 + (c101 - c001) * fx, x11 = c011 + (c111 - c011) * fx;
        double y0 = x00 + (x10 - x00) * fy, y1 = x01 + (x11 - x01) * fy;
        return (y0 + (y1 - y0) * fz) * 2 - 1;
    }
    private static double h3(int x, int y, int z) { return (hash(x, y, z, 77) & 0xFFFF) / 65535.0; }

    public static double fbm(double x, double y, int oct) {
        double a = 1, f = 1, s = 0, n = 0;
        for (int i = 0; i < oct; i++) { s += a * simplex(x * f + i * 31.7, y * f - i * 17.3); n += a; a *= 0.5; f *= 2.03; }
        return s / n;
    }

    /** 능선 잡음 0..1 (산맥) */
    public static double ridged(double x, double y, int oct) {
        double a = 1, f = 1, s = 0, n = 0, w = 1;
        for (int i = 0; i < oct; i++) {
            double v = 1 - Math.abs(simplex(x * f + i * 13.1, y * f + i * 7.7));
            v = v * v * w; w = Math.min(1, v * 2);
            s += a * v; n += a; a *= 0.5; f *= 2.1;
        }
        return s / n;
    }

    public static int hash(int a, int b, int c, int salt) {
        int h = a * 0x27d4eb2d ^ b * 0x165667b1 ^ c * 0x61c88647 ^ salt * 0x7feb352d;
        h ^= h >>> 15; h *= 0x2c1b3c6d; h ^= h >>> 12; h *= 0x297a2d39; h ^= h >>> 15;
        return h;
    }
    /** 0..1 */
    public static double rnd(int a, int b, int c, int salt) { return (hash(a, b, c, salt) & 0xFFFFFF) / (double) 0x1000000; }

    public static int fastFloor(double v) { int i = (int) v; return v < i ? i - 1 : i; }
    public static double smooth(double e0, double e1, double x) { double t = Math.max(0, Math.min(1, (x - e0) / (e1 - e0))); return t * t * (3 - 2 * t); }
    public static double lerp(double a, double b, double t) { return a + (b - a) * t; }
}
