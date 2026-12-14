package com.example.encroach.world.city;

import java.io.DataInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * 실제 도로 자료 (OpenStreetMap 큰 도로 → tools/roads/make_bin.py → data/encroach/roads/*.bin).
 * 자료가 있는 도시는 도로망 격자 줄을 실제 큰 도로 자리에 맞춤 (Net.frame): 고속 · 간선 · 주요 도로 = 대로(4차로),
 * 보조 · 3급 도로 = 2차로, 그 사이는 블록 크기 규칙으로 채움. 사선 길(격자와 30° 넘게 어긋난 길)은 격자로 옮기지 않음.
 */
public final class RealRoads {
    private RealRoads() {}
    /** 선분 (세계 좌표) + 등급: 0 고속 · 간선 1 주요 2 보조 3 3급 4 연결로 */
    public record Seg(int x1, int z1, int x2, int z2, int cls) {}
    record Set(String name, int x0, int z0, int x1, int z1) {}

    private static List<Set> index;
    private static final java.util.Map<String, List<Seg>> LOADED = new java.util.concurrent.ConcurrentHashMap<>();

    private static synchronized List<Set> index() {
        if (index != null) return index;
        List<Set> out = new ArrayList<>();
        try (InputStream in = RealRoads.class.getResourceAsStream("/data/encroach/roads/index.txt")) {
            if (in != null) for (String ln : new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).split("\n")) {
                String[] p = ln.trim().split(" ");
                if (p.length == 5) out.add(new Set(p[0], Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]), Integer.parseInt(p[4])));
            }
        } catch (Exception ignored) {}
        return index = out;
    }
    private static List<Seg> load(String name) {
        return LOADED.computeIfAbsent(name, n -> {
            List<Seg> out = new ArrayList<>();
            try (InputStream in = RealRoads.class.getResourceAsStream("/data/encroach/roads/" + n + ".bin")) {
                if (in == null) return out;
                DataInputStream d = new DataInputStream(new java.io.BufferedInputStream(in));
                int c = d.readInt();
                for (int i = 0; i < c; i++) out.add(new Seg(d.readInt(), d.readInt(), d.readInt(), d.readInt(), d.readByte()));
            } catch (Exception ignored) {}
            return out;
        });
    }

    /** 사각형 [x0..x1]×[z0..z1] 과 겹치는 자료 (자료 범위 · 선분). 없으면 null */
    public static Area area(int x0, int z0, int x1, int z1) {
        List<Seg> segs = new ArrayList<>();
        int ax = Integer.MAX_VALUE, az = Integer.MAX_VALUE, bx = Integer.MIN_VALUE, bz = Integer.MIN_VALUE;
        for (Set s : index()) {
            if (s.x1 < x0 || s.x0 > x1 || s.z1 < z0 || s.z0 > z1) continue;
            segs.addAll(load(s.name));
            ax = Math.min(ax, s.x0); az = Math.min(az, s.z0); bx = Math.max(bx, s.x1); bz = Math.max(bz, s.z1);
        }
        return segs.isEmpty() ? null : new Area(segs, ax, az, bx, bz);
    }
    /** 줄로 삼을 최소 가중 길이 · 대로로 삼을 주요 도로 이상 길이 (칸) */
    static final int MIN_LINE = 800, MIN_AVENUE = 1500;
    public record Area(List<Seg> segs, int x0, int z0, int x1, int z1) {}

    /**
     * 한 축의 실제 도로 줄: 축과 나란한(30° 안) 선분을 축 위치별로 쌓아(등급 가중) 봉우리를 찾음.
     * vertical = true 면 남북 길(위치 = x), false 면 동서 길(위치 = z). 반환: [위치, 등급(Net)] 목록 (정렬)
     */
    public static List<int[]> lines(Area a, boolean vertical, int from, int to, int minGap, int ref) {
        int n = to - from + 1;
        if (n <= 0) return List.of();
        double[] h = new double[n], strong = new double[n];
        double tan = Math.tan(Math.toRadians(30));
        for (Seg s : a.segs) {
            double dp = vertical ? s.x2 - s.x1 : s.z2 - s.z1, dl = vertical ? s.z2 - s.z1 : s.x2 - s.x1;
            if (Math.abs(dp) > Math.abs(dl) * tan) continue;                                   // 축과 어긋난 사선 길
            double L = Math.hypot(dp, dl);
            double w = switch (s.cls) { case 0 -> 3.0; case 1 -> 2.0; case 2 -> 1.2; case 3 -> 0.7; default -> 0.3; };
            int steps = Math.max(1, (int) (L / 4));
            // 남북 길: 세계 도법(사인 도법)에서 경선이 기울어 있어 실제 남북 길도 비스듬함 → 도시 가운데 높이(ref)까지 늘였을 때의 x 로 셈
            double slope = vertical && s.z2 != s.z1 ? (s.x2 - s.x1) / (double) (s.z2 - s.z1) : 0;
            for (int k = 0; k <= steps; k++) {
                double t = k / (double) steps;
                double zz = s.z1 + (s.z2 - s.z1) * t;
                int p = (int) Math.round((vertical ? s.x1 + (s.x2 - s.x1) * t + (ref - zz) * slope : s.z1 + (s.z2 - s.z1) * t)) - from;
                if (p < 0 || p >= n) continue;
                h[p] += w * L / (steps + 1);
                if (s.cls <= 1) strong[p] += L / (steps + 1);
            }
        }
        // 부드럽게 (±8칸)
        double[] sm = new double[n], ss = new double[n];
        double run = 0, runS = 0;
        for (int i = 0; i < n; i++) {
            run += h[i]; runS += strong[i];
            if (i >= 17) { run -= h[i - 17]; runS -= strong[i - 17]; }
            int c = i - 8; if (c >= 0) { sm[c] = run; ss[c] = runS; }
        }
        // 봉우리: 길이(가중) 800 이상, 큰 것부터, 서로 minGap 이상
        List<Integer> cand = new ArrayList<>();
        for (int i = 1; i < n - 1; i++) if (sm[i] >= MIN_LINE && sm[i] >= sm[i - 1] && sm[i] > sm[i + 1]) cand.add(i);
        cand.sort((p, q) -> Double.compare(sm[q], sm[p]));
        List<int[]> out = new ArrayList<>();
        for (int i : cand) {
            boolean ok = true;
            for (int[] o : out) if (Math.abs(o[0] - (i + from)) < minGap) { ok = false; break; }
            if (!ok) continue;
            int cls = ss[i] >= MIN_AVENUE ? Net.AVENUE : Net.STREET;                           // 고속 · 간선 · 주요 도로가 1.5km 넘게 이 줄을 따라가면 대로
            out.add(new int[]{i + from, cls});
        }
        out.sort((p, q) -> Integer.compare(p[0], q[0]));
        return out;
    }
}
