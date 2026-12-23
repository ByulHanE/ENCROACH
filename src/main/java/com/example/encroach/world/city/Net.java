package com.example.encroach.world.city;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 도시 도로망 v2: 길 간격이 일정하지 않은 격자. 축마다 도로 중심선 위치·폭·등급을 미리 만들어 둠.
 * 등급: AVENUE(4차로, 폭 22) / STREET(2차로, 폭 16) / LANE(주택가 2차로, 폭 12).
 * 블록 길이는 도시 종류마다 범위 안에서 해시로 달라짐 → 블록 크기·모양이 주기적으로 반복되지 않음.
 */
public final class Net {
    public static final int LANE = 0, STREET = 1, AVENUE = 2;
    public static int width(int cls) { return cls == AVENUE ? 22 : cls == STREET ? 16 : 12; }
    public static int walk(int cls) { return cls == AVENUE ? 4 : cls == STREET ? 3 : 2; }      // 인도 폭(연석 포함)

    /** 한 축(x 또는 z)의 도로 줄 */
    public static final class Axis {
        final int[] c, w, k;            // 중심, 폭, 등급 (정렬됨)
        final int i0;                   // 원점 줄 번호 (index 0 줄 = 중심 대로)
        Axis(int[] c, int[] w, int[] k, int i0) { this.c = c; this.w = w; this.k = k; this.i0 = i0; }
        /** p 가 도로 안이면 줄 번호(배열 index), 아니면 -1 */
        int road(int p) {
            int i = idx(p);
            for (int j = Math.max(0, i - 1); j <= Math.min(c.length - 1, i + 1); j++)
                if (p >= c[j] - w[j] / 2 && p < c[j] - w[j] / 2 + w[j]) return j;
            return -1;
        }
        /** p 이하에서 가장 가까운 중심선 index */
        int idx(int p) {
            int lo = 0, hi = c.length - 1;
            if (p < c[0]) return 0;
            while (lo < hi) { int m = (lo + hi + 1) >>> 1; if (c[m] <= p) lo = m; else hi = m - 1; }
            return lo;
        }
        int lo(int j) { return c[j] - w[j] / 2; }              // 도로 띠 시작
        int hi(int j) { return c[j] - w[j] / 2 + w[j]; }       // 도로 띠 끝(미포함)
    }

    /** 한 도시의 도로망 */
    public static final class Frame {
        public final Axis X, Z;          // X = 남북으로 뻗은 길들의 x 위치, Z = 동서로 뻗은 길들의 z 위치
        public final int ox, oz, R, key;
        public final boolean town;
        Frame(Axis X, Axis Z, int ox, int oz, int R, int key, boolean town) { this.X = X; this.Z = Z; this.ox = ox; this.oz = oz; this.R = R; this.key = key; this.town = town; }
    }

    /** 도시 종류별 블록 길이 범위 */
    /** xAvP/xEvery: 남북 길(X 축) 대로 확률·최소 간격, zAvP/zEvery: 동서 길(Z 축) — 맨해튼처럼 축마다 다르게 할 수 있음 */
    public record Spec(int xMin, int xMax, int zMin, int zMax, double avenueP, int laneFrom, double xAvP, int xEvery, double zAvP, int zEvery) {
        public Spec(int xMin, int xMax, int zMin, int zMax, double avenueP, int laneFrom) { this(xMin, xMax, zMin, zMax, avenueP, laneFrom, avenueP, 4, avenueP, 4); }
    }
    public static final Spec METRO = new Spec(78, 128, 56, 92, 0.3, 99), CITY = new Spec(70, 110, 56, 88, 0.25, 6), TOWN = new Spec(58, 86, 50, 76, 0.0, 2),
            // 격리 도시 (맨해튼식): 남북 대로는 모두 넓고 사이가 김(긴 블록), 동서 길은 촘촘하고 9~10줄마다 넓은 횡단 대로
            QUARANTINE = new Spec(150, 182, 54, 62, 0.3, 99, 1.0, 0, 0.03, 9);

    static final Map<Long, Frame> CACHE = new ConcurrentHashMap<>();

    public static Frame frame(int ox, int oz, int R, int key, Spec s, boolean town) {
        long k = ((long) ox << 32) ^ (oz & 0xffffffffL) ^ ((long) key * 0x9E3779B97F4A7C15L);
        return CACHE.computeIfAbsent(k, q -> {
            RealRoads.Area a = town || s == QUARANTINE ? null : RealRoads.area(ox - R, oz - R, ox + R, oz + R);   // 실제 도로 자료가 있는 도시
            Axis X = a != null ? realAxis(a, true, ox, oz, R, key * 31 + 1, s.xMin(), s.xMax(), s, s.xAvP(), s.xEvery()) : null;
            Axis Z = a != null ? realAxis(a, false, oz, ox, R, key * 31 + 2, s.zMin(), s.zMax(), s, s.zAvP(), s.zEvery()) : null;
            return new Frame(X != null ? X : axis(ox, R, key * 31 + 1, s.xMin(), s.xMax(), s, town, s.xAvP(), s.xEvery()),
                    Z != null ? Z : axis(oz, R, key * 31 + 2, s.zMin(), s.zMax(), s, town, s.zAvP(), s.zEvery()), ox, oz, R, key, town);
        });
    }

    /**
     * 실제 도로 자료로 한 축을 만듦: 자료 범위 안은 실제 큰 도로 자리에 줄(주요 도로 이상 = 대로, 그 밖 = 2차로)을 두고
     * 그 사이를 블록 크기 규칙으로 2차로 길로 채움. 자료 범위 밖은 원래 규칙(axis)으로 이어 붙임. 실제 줄이 없으면 null.
     */
    static Axis realAxis(RealRoads.Area a, boolean vertical, int o, int ref, int R, int key, int bMin, int bMax, Spec s, double avP, int every) {
        int dlo = vertical ? a.x0() : a.z0(), dhi = vertical ? a.x1() : a.z1();
        int from = Math.max(o - R - 200, dlo), to = Math.min(o + R + 200, dhi);
        java.util.List<int[]> real = RealRoads.lines(a, vertical, from, to, (int) (bMin * 0.7), vertical ? ref : 0);
        if (real.size() < 2) return null;
        java.util.List<int[]> L = new java.util.ArrayList<>();
        int mid = (bMin + bMax) / 2;
        for (int r = 0; r < real.size(); r++) {
            int[] cur = real.get(r);
            L.add(cur);
            if (r + 1 == real.size()) break;
            int[] nx = real.get(r + 1);
            int gap = nx[0] - cur[0] - (width(cur[1]) + width(nx[1])) / 2;
            int nb = Math.max(1, (int) Math.round(gap / (double) mid));
            while (nb > 1 && gap / nb < bMin * 0.75) nb--;
            for (int b = 1; b < nb; b++) {                                                          // 사이 길 (2차로), 조금씩 어긋나게
                int p = cur[0] + (nx[0] - cur[0]) * b / nb + (int) ((Noise.rnd(key, cur[0] + b, 9, 1703) - 0.5) * mid * 0.15);
                L.add(new int[]{p, Net.STREET});
            }
        }
        // 자료 범위 밖: 블록 길이 규칙으로 2차로 길만 이어 붙임
        for (int dir = -1; dir <= 1; dir += 2) {
            int[] edge = dir < 0 ? L.get(0) : L.get(L.size() - 1);
            int p = edge[0], prevW = width(edge[1]), i = 0;
            java.util.List<int[]> add = new java.util.ArrayList<>();
            while (Math.abs(p - o) < R + 200 && i < 400) {
                i++;
                int h = Noise.hash(key, i * dir, 17, 1704);
                int block = bMin + Math.floorMod(h, bMax - bMin + 1);
                int kc = STREET;                                                                    // 자료 밖: 대로를 지어내지 않음 (실제 자료가 있는 도시라서)
                int wd = width(kc);
                p += dir * (prevW / 2 + block + wd / 2);
                add.add(new int[]{p, kc}); prevW = wd;
            }
            if (dir < 0) java.util.Collections.reverse(add);
            if (dir < 0) L.addAll(0, add); else L.addAll(add);
        }
        int n = L.size();
        int[] c = new int[n], w = new int[n], k = new int[n];
        int i0 = 0;
        for (int q = 0; q < n; q++) {
            c[q] = L.get(q)[0]; k[q] = L.get(q)[1]; w[q] = width(k[q]);
            if (Math.abs(c[q] - o) < Math.abs(c[i0] - o)) i0 = q;
        }
        return new Axis(c, w, k, i0);
    }

    static Axis axis(int o, int R, int key, int bMin, int bMax, Spec s, boolean town, double avP, int every) {
        int n = 0, cap = 2 * (R / bMin + 4);
        int[] c = new int[cap], w = new int[cap], k = new int[cap];
        // 양쪽으로 펼친 뒤 정렬
        int[] pos = new int[cap], cls = new int[cap];
        int p = o, i = 0, sinceAv = 0;
        pos[n] = p; cls[n++] = town ? STREET : AVENUE;
        for (int dir = -1; dir <= 1; dir += 2) {
            p = o; i = 0; sinceAv = 0;
            int prevW = width(town ? STREET : AVENUE);
            while (Math.abs(p - o) < R + 200 && n < cap - 1) {
                i++;
                int h = Noise.hash(key, i * dir, 7, 1701);
                int block = bMin + Math.floorMod(h, bMax - bMin + 1);
                int ring = i;                                                        // 중심에서 몇 번째 줄
                int kc;
                if (town) kc = ring <= s.laneFrom() ? STREET : LANE;
                else {
                    boolean av = sinceAv >= every || Noise.rnd(key, i * dir, 8, 1702) < avP;
                    kc = av ? AVENUE : (ring >= s.laneFrom() ? LANE : STREET);
                }
                sinceAv = kc == AVENUE ? 0 : sinceAv + 1;
                int wd = width(kc);
                p += dir * (prevW / 2 + block + wd / 2);
                pos[n] = p; cls[n++] = kc; prevW = wd;
            }
        }
        // 정렬
        Integer[] ord = new Integer[n];
        for (int q = 0; q < n; q++) ord[q] = q;
        java.util.Arrays.sort(ord, (a, b) -> Integer.compare(pos[a], pos[b]));
        int i0 = 0;
        for (int q = 0; q < n; q++) { c[q] = pos[ord[q]]; k[q] = cls[ord[q]]; w[q] = width(k[q]); if (c[q] == o) i0 = q; }
        return new Axis(java.util.Arrays.copyOf(c, n), java.util.Arrays.copyOf(w, n), java.util.Arrays.copyOf(k, n), i0);
    }

    // ------------------------------------------------------------------ 위치 조회
    /** (x, z) 의 위치 정보 */
    public static final class Pos {
        public int rx = -1, rz = -1;            // 도로 줄 index (없으면 -1)
        public int bx, bz;                       // 블록 번호 (원점 줄 기준: 원점 줄 동쪽/남쪽 첫 블록 = 0)
        public int x0, z0, x1, z1;               // 블록(도로 제외) 경계 [x0, x1)
        public int ax, az;                       // 도로 안 가로 위치 (도로 띠 시작에서 0..w-1)
        public int wx, wz, kx, kz;               // 도로 폭·등급
    }

    public static Pos at(Frame f, int x, int z, Pos p) {
        p.rx = f.X.road(x); p.rz = f.Z.road(z);
        int ix = f.X.idx(x), iz = f.Z.idx(z);
        if (p.rx >= 0) { p.ax = x - f.X.lo(p.rx); p.wx = f.X.w[p.rx]; p.kx = f.X.k[p.rx]; }
        if (p.rz >= 0) { p.az = z - f.Z.lo(p.rz); p.wz = f.Z.w[p.rz]; p.kz = f.Z.k[p.rz]; }
        int jx = p.rx >= 0 ? p.rx : ix, jz = p.rz >= 0 ? p.rz : iz;
        // 블록: 왼쪽 줄 jx 와 오른쪽 줄 jx+1 사이
        if (p.rx < 0) { p.x0 = f.X.hi(ix); p.x1 = ix + 1 < f.X.c.length ? f.X.lo(ix + 1) : p.x0 + 100; }
        if (p.rz < 0) { p.z0 = f.Z.hi(iz); p.z1 = iz + 1 < f.Z.c.length ? f.Z.lo(iz + 1) : p.z0 + 80; }
        p.bx = jx - f.X.i0; p.bz = jz - f.Z.i0;
        return p;
    }
}
