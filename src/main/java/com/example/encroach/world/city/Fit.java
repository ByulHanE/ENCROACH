package com.example.encroach.world.city;

import com.example.encroach.world.geo.Continent;
import com.example.encroach.world.geo.Places;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 지형 맞춤 도시 높이 (v4): 도시를 한 높이로 깎아 올리지 않고 실제 지형을 따라 앉힘.
 *
 *  - 높이 장(場): 도시 영역을 24칸 격자로 실제 지면을 재고 → 부드럽게(가우스) → 경사 제한(립시츠, 도로 최대 경사 GRADE)
 *  - 도로: 길 가운데 선의 높이 (가로 단면은 수평 — 차선이 기울지 않음), 반 칸 단위(반 블록 = 반 블록 슬래브)
 *  - 필지: 앞 길 가운데 높이 하나로 평평 (건물 바닥이 수평) → 이웃 필지와 높이가 다르면 옹벽(석재 벽돌)
 *  - 블록 시설(학교·병원·몰 등)·옮겨 온 지구: 블록 가운데 높이 하나
 *  - 실제 지형과 장의 차이(dev)가 너무 크면(절벽·산) 그 자리는 시가지가 아니라 자연 지형으로 남김 (도시 안 산·공원 자리)
 * 모두 좌표만으로 정해짐 → 청크 순서와 무관.
 */
public final class Fit {
    private Fit() {}
    public static final int S = 24;                 // 격자 간격
    public static final double GRADE = 0.10;        // 도로 최대 경사 (10%)
    static final int G = CityPlan.GROUND;

    public static final class Field {
        int x0, z0, nx, nz;
        float[] h, dev;
        float at(float[] a, double x, double z) {
            double fx = (x - x0) / S, fz = (z - z0) / S;
            int ix = (int) Math.floor(fx), iz = (int) Math.floor(fz);
            ix = Math.max(0, Math.min(nx - 2, ix)); iz = Math.max(0, Math.min(nz - 2, iz));
            double tx = Math.max(0, Math.min(1, fx - ix)), tz = Math.max(0, Math.min(1, fz - iz));
            int i = iz * nx + ix;
            double a0 = a[i] + (a[i + 1] - a[i]) * tx, a1 = a[i + nx] + (a[i + nx + 1] - a[i + nx]) * tx;
            return (float) (a0 + (a1 - a0) * tz);
        }
    }
    static final Map<Integer, Field> FIELDS = new ConcurrentHashMap<>();
    static int key(Places.City c) { return c.town ? (c.x * 31 + c.z) : c.id; }

    public static Field field(Places.City c) {
        Field f = FIELDS.get(key(c));
        if (f != null) return f;
        return FIELDS.computeIfAbsent(key(c), k -> build(c));
    }

    static Field build(Places.City c) {
        Field f = new Field();
        int R = c.radius + 900;
        f.x0 = c.x - R; f.z0 = c.z - R;
        f.nx = f.nz = 2 * R / S + 2;
        int n = f.nx * f.nz;
        float[] raw = new float[n];
        Continent.Info in = new Continent.Info();
        for (int j = 0; j < f.nz; j++) for (int i = 0; i < f.nx; i++) {
            Continent.info(f.x0 + i * S, f.z0 + j * S, in);
            double g = in.ground;
            if (in.water != Integer.MIN_VALUE && in.ground < in.water) g = in.water + 2;      // 물 위: 기슭 높이쯤
            raw[j * f.nx + i] = (float) Math.max(Continent.SEA + 2, Math.min(250, g));
        }
        // 가우스 흐림 (시그마 ~1.7칸 ≈ 40블록)
        float[] b = blur(raw, f.nx, f.nz, 1.7);
        // 경사 제한: 위·아래 봉투의 가운데 → 이웃 칸 차이 ≤ GRADE·S
        double g = GRADE * S;
        float[] U = b.clone(), L = b.clone();
        for (int it = 0; it < 2; it++) { chamfer(U, f.nx, f.nz, g, true); chamfer(L, f.nx, f.nz, g, false); }
        f.h = new float[n]; f.dev = new float[n];
        for (int i = 0; i < n; i++) { f.h[i] = (U[i] + L[i]) * 0.5f; f.dev[i] = Math.abs(raw[i] - f.h[i]); }
        return f;
    }

    static float[] blur(float[] a, int nx, int nz, double sigma) {
        int r = (int) Math.ceil(sigma * 2.5);
        double[] w = new double[2 * r + 1]; double sum = 0;
        for (int k = -r; k <= r; k++) { w[k + r] = Math.exp(-k * k / (2 * sigma * sigma)); sum += w[k + r]; }
        for (int k = 0; k < w.length; k++) w[k] /= sum;
        float[] t = new float[a.length], o = new float[a.length];
        for (int j = 0; j < nz; j++) for (int i = 0; i < nx; i++) {
            double s = 0;
            for (int k = -r; k <= r; k++) s += w[k + r] * a[j * nx + Math.max(0, Math.min(nx - 1, i + k))];
            t[j * nx + i] = (float) s;
        }
        for (int j = 0; j < nz; j++) for (int i = 0; i < nx; i++) {
            double s = 0;
            for (int k = -r; k <= r; k++) s += w[k + r] * t[Math.max(0, Math.min(nz - 1, j + k)) * nx + i];
            o[j * nx + i] = (float) s;
        }
        return o;
    }

    /** 거리 변환식 두 번 훑기: up=true → a[i] = min(a[i], a[n] + g·d), false → max(a[i], a[n] − g·d) */
    static void chamfer(float[] a, int nx, int nz, double g, boolean up) {
        float d1 = (float) g, d2 = (float) (g * Math.sqrt(2));
        for (int j = 0; j < nz; j++) for (int i = 0; i < nx; i++) {
            int p = j * nx + i;
            if (i > 0) a[p] = pick(a[p], a[p - 1], d1, up);
            if (j > 0) {
                a[p] = pick(a[p], a[p - nx], d1, up);
                if (i > 0) a[p] = pick(a[p], a[p - nx - 1], d2, up);
                if (i < nx - 1) a[p] = pick(a[p], a[p - nx + 1], d2, up);
            }
        }
        for (int j = nz - 1; j >= 0; j--) for (int i = nx - 1; i >= 0; i--) {
            int p = j * nx + i;
            if (i < nx - 1) a[p] = pick(a[p], a[p + 1], d1, up);
            if (j < nz - 1) {
                a[p] = pick(a[p], a[p + nx], d1, up);
                if (i < nx - 1) a[p] = pick(a[p], a[p + nx + 1], d2, up);
                if (i > 0) a[p] = pick(a[p], a[p + nx - 1], d2, up);
            }
        }
    }
    static float pick(float v, float nb, float d, boolean up) { return up ? Math.min(v, nb + d) : Math.max(v, nb - d); }

    // ------------------------------------------------------------------ 조회
    /** 도시 높이 장 (지면 블록 y, 소수) */
    public static double h(Places.City c, double x, double z) { Field f = field(c); return f.at(f.h, x, z); }
    /** 실제 지형과 장의 차이 (블록) */
    public static double dev(Places.City c, double x, double z) { Field f = field(c); return f.at(f.dev, x, z); }
    /** 반 칸 단위 높이 ×2 (도로·인도) */
    public static int h2(Places.City c, double x, double z) { return (int) Math.round(2 * h(c, x, z)); }
    /** 정수 높이 (필지·블록·지구) */
    public static int hi(Places.City c, double x, double z) { return (int) Math.round(h(c, x, z)); }

    /** 도로 칸의 반 칸 높이: 남북 길은 z 만, 동서 길은 x 만, 교차로는 한 점 → 가로 단면 수평 */
    public static int roadH2(Places.City c, Net.Frame f, Net.Pos p, int x, int z) {
        double cx = x, cz = z;
        if (p.rx >= 0) cx = f.X.lo(p.rx) + p.wx * 0.5;
        if (p.rz >= 0) cz = f.Z.lo(p.rz) + p.wz * 0.5;
        return h2(c, cx, cz);
    }
    /** 필지 높이: 앞 길(위 줄=북, 아래 줄=남) 가운데 */
    public static int lotY(Places.City c, CityBuild.Lot L) {
        double fx = (L.x0 + L.x1) * 0.5, fz = L.rows == 1 || L.row == 0 ? L.z0 - 0.5 : L.z1 + 0.5;
        return hi(c, fx, fz);
    }
    public static int blockY(Places.City c, int x0, int z0, int x1, int z1) { return hi(c, (x0 + x1) * 0.5, (z0 + z1) * 0.5); }

    /** 시가지 마스크: 실제 지형과 장의 차이가 크면(절벽·도시 안 산) 0 */
    public static double mask(Places.City c, int x, int z) { return Noise.smooth(30, 16, dev(c, x, z)); }

    public static void clear() { FIELDS.clear(); }
}
