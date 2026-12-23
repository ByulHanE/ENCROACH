package com.example.encroach.world.city;

import com.example.encroach.world.WorldSeed;
import com.example.encroach.world.geo.Continent;
import com.example.encroach.world.geo.Highways;
import com.example.encroach.world.geo.Obj;
import com.example.encroach.world.geo.Places;

import static com.example.encroach.world.city.Pal.*;

/**
 * v4 아르케 제약 연구소 — 세계에 단 한 동, 자리는 세계 시드로 무작위 (이 사태의 원흉).
 *
 *  자리: 도시 밖, 고속도로 옆 170~260칸 평지(물·도시·다른 고속도로 없음). 정문이 고속도로 쪽을 보게 돌리고, 정문 → 고속도로 진입로.
 *        땅이 평평하면 큰 동(포디엄 68×56 + 탑 10층), 조금 기울면 작은 동(52×44 + 탑 7층). 둘레 40칸은 지형을 부지 높이로 서서히.
 *  건물 한 동: 지하 2층 배양 홀(탱크 격자) · 지하 1층 물류 · 1층 로비(안내 데스크·보안 게이트)·식당·보안실·하역
 *              · 2층 미생물 실험실 · 3층 세포 배양실 · 4층 격리 실험실(유리 칸막이) · 탑 = 개방형 사무 층 + 맨 위 임원 층
 *  층마다 같은 뼈대: 바깥 실(창가 실험실, 깊이 9) → 칸막이 벽(문) → 둘레 복도(폭 3) → 안쪽 벽(문) → 안쪽 실 → 계단 코어.
 *  오브젝트는 방마다 정해진 자리(벽 쪽 실험대 줄·창가 줄·가운데 섬·문 옆 폐기물 통)에만.
 *  로고: 기존 아르케 로고 그대로 (흰 바탕 · 청록 육각 · Λ · ARCHE) — 탑 정면 꼭대기 대형 간판, 정문 기념비 간판 (오브젝트), 로비 입구 위 'ARCHE' 글자.
 */
public final class Arche {
    private Arche() {}
    static final int MIN_Y = CityPlan.MIN_Y, TOP = CityPlan.MIN_Y + CityPlan.HEIGHT - 1;
    static void set(short[] col, int y, short b) { CityBuild.set(col, y, b); }

    // ================================================================== 자리
    public static final class Place {
        public boolean ok, big; public int cx, cz, y0, rot, gen;
        public double gx = Double.NaN, gz; public int hwY;
        int PU, PW, BU, BW0, BW1, TU, TW0, TW1, TF, CW0;
        int[] lv;
    }
    static volatile Place P;

    public static Place place() {
        Place p = P; int g = WorldSeed.generation();
        if (p != null && p.gen == g) return p;
        synchronized (Arche.class) {
            p = P;
            if (p == null || p.gen != g) { p = find(WorldSeed.get()); p.gen = g; P = p; }
            return p;
        }
    }

    /** 처음 들어오는 곳(뉴욕, 원점)에서 떨어진 거리 범위 */
    static final double MIN_D = 8000, MAX_D = 80000;

    static Place find(long seed) {
        java.util.Random r = new java.util.Random(seed * 0x9E3779B97F4A7C15L + 0xA2C4E);
        Continent.Info in = new Continent.Info();
        int n = Highways.count();
        for (int at = 0; at < 20000 && n > 0; at++) {
            int e = r.nextInt(n);
            double L = Highways.edgeLength(e);
            if (L < 5000) continue;
            double t = L * (0.2 + 0.6 * r.nextDouble());
            double[] q = Highways.pointAt(e, t);
            double dn = Math.hypot(q[0], q[1]);                                     // 뉴욕(처음 들어오는 곳)에서 8~80km 안 무작위 — 찾아갈 수 있게
            if (dn < MIN_D || dn > MAX_D) continue;
            if (!Highways.plainAt(e, t)) continue;
            int side = r.nextBoolean() ? 1 : -1;
            double off = 170 + r.nextInt(90), nx = -q[3] * side, nz = q[2] * side;
            Place p = new Place();
            p.cx = (int) Math.round(q[0] + nx * off); p.cz = (int) Math.round(q[1] + nz * off);
            int[] hs = survey(p.cx, p.cz, in, true);
            if (hs == null) continue;
            int rel = hs[hs.length - 4] - hs[3];
            if (rel > 22) continue;
            p.y0 = hs[hs.length / 2];
            p.hwY = Highways.elev(e, t);
            if (Math.abs(p.y0 - p.hwY) > 0.09 * (off - 70)) continue;              // 진입로 경사 9% 이하
            p.gx = q[0]; p.gz = q[1];
            p.rot = facing(-nx, -nz);
            p.big = rel <= 10;
            dims(p);
            p.ok = true;
            return p;
        }
        for (int at = 0; at < 4000; at++) {                                       // 고속도로가 없으면 아무 평지
            double ang = r.nextDouble() * 2 * Math.PI, dist = MIN_D + r.nextDouble() * (MAX_D - MIN_D);
            Place p = new Place();
            p.cx = (int) (Math.cos(ang) * dist); p.cz = (int) (Math.sin(ang) * dist);
            int[] hs = survey(p.cx, p.cz, in, false);
            if (hs == null || hs[hs.length - 4] - hs[3] > 18) continue;
            p.y0 = hs[hs.length / 2]; p.rot = r.nextInt(4); p.big = hs[hs.length - 4] - hs[3] <= 10;
            dims(p); p.ok = true;
            return p;
        }
        return new Place();
    }
    /** 부지(반지름 110) 땅 높이 표본 — 물·도시·고속도로가 있으면 null */
    static int[] survey(int cx, int cz, Continent.Info in, boolean roadNear) {
        for (int[] q : new int[][]{{0, 0}, {-110, -110}, {110, 110}, {-110, 110}, {110, -110}}) {        // 빠른 거르기
            int x = cx + q[0], z = cz + q[1];
            if (Places.settlement(x, z) != null) return null;
            Continent.info(x, z, in);
            if (in.water != Integer.MIN_VALUE || in.relief > 400) return null;
        }
        int[] hs = new int[121]; int k = 0;
        for (int i = -5; i <= 5; i++) for (int j = -5; j <= 5; j++) {
            int x = cx + i * 22, z = cz + j * 22;
            if (Places.settlement(x, z) != null) return null;
            if (Highways.nearRoad(x, z, 36)) return null;
            if (Airport.near(x, z) != null || IndustrialPark.near(x, z) != null) return null;
            Continent.info(x, z, in);
            if (in.water != Integer.MIN_VALUE || in.lat > 54 || in.lat < 24 || in.ground > 200) return null;
            hs[k++] = in.ground;
        }
        java.util.Arrays.sort(hs);
        return hs;
    }
    /** 정문(앞) 방향: 0 북 1 동 2 남 3 서 — (vx, vz) 쪽에 가장 가까운 것 */
    static int facing(double vx, double vz) {
        double[] d = {-vz, vx, vz, -vx};
        int b = 0;
        for (int i = 1; i < 4; i++) if (d[i] > d[b]) b = i;
        return b;
    }
    static void dims(Place p) {
        if (p.big) { p.PU = 60; p.PW = 124; p.BU = 34; p.BW0 = 44; p.BW1 = 100; p.TU = 16; p.TW0 = 50; p.TW1 = 82; p.TF = 10; }
        else { p.PU = 48; p.PW = 104; p.BU = 26; p.BW0 = 40; p.BW1 = 84; p.TU = 13; p.TW0 = 46; p.TW1 = 78; p.TF = 7; }
        p.CW0 = p.BW0 + 14;                                                        // 계단 코어 앞벽 = 안쪽 벽 줄
        int Y = p.y0;
        p.lv = new int[7 + p.TF];
        p.lv[0] = Y - 17; p.lv[1] = Y - 7; p.lv[2] = Y; p.lv[3] = Y + 6; p.lv[4] = Y + 11; p.lv[5] = Y + 16; p.lv[6] = Y + 21;
        for (int i = 1; i <= p.TF; i++) p.lv[6 + i] = Y + 21 + 4 * i;
    }

    // ---- 좌표: 로컬 (u 가로, w 깊이; w=0 이 정문 쪽 앞) ↔ 세계
    static int wx(Place p, double u, double w) {
        return (int) Math.floor(switch (p.rot) { case 0 -> p.cx + u; case 1 -> p.cx + p.PW / 2.0 - w; case 2 -> p.cx - u; default -> p.cx - p.PW / 2.0 + w; });
    }
    static int wz(Place p, double u, double w) {
        return (int) Math.floor(switch (p.rot) { case 0 -> p.cz - p.PW / 2.0 + w; case 1 -> p.cz + u; case 2 -> p.cz + p.PW / 2.0 - w; default -> p.cz - u; });
    }
    static int lu(Place p, int x, int z) { return switch (p.rot) { case 0 -> x - p.cx; case 1 -> z - p.cz; case 2 -> p.cx - x; default -> p.cz - z; }; }
    static int lw(Place p, int x, int z) { return switch (p.rot) { case 0 -> z - p.cz + p.PW / 2; case 1 -> p.cx + p.PW / 2 - x; case 2 -> p.cz + p.PW / 2 - z; default -> x - p.cx + p.PW / 2; }; }
    /** 로컬 방향(0 앞 −w, 1 +u, 2 뒤 +w, 3 −u) → 세계 방향(0북1동2남3서) */
    static int dir(Place p, int local) { return Math.floorMod(local + p.rot, 4); }

    // ---- 조회
    /** 부지 + 둘레 여유 m 안 */
    public static boolean inside(int x, int z, int m) {
        Place p = place();
        if (!p.ok) return false;
        int u = lu(p, x, z), w = lw(p, x, z);
        return u >= -p.PU - m && u < p.PU + m && w >= -m && w < p.PW + m;
    }
    /** 이 열을 아르케가 맡는지 (부지 + 지형 맞춤 둘레 40 + 진입로) */
    public static boolean near(int x, int z) {
        Place p = place();
        if (!p.ok) return false;
        if (inside(x, z, 42)) return true;
        return !Double.isNaN(p.gx) && roadDist(p, x, z, null) < 12;
    }
    /** 정문 앞 → 고속도로 가운데 진입로까지 거리 (s[0] = 진행 0..1) */
    static double roadDist(Place p, int x, int z, double[] s) {
        double ax = wx(p, 0, -1) + 0.5, az = wz(p, 0, -1) + 0.5, bx = p.gx, bz = p.gz;
        double dx = bx - ax, dz = bz - az, L2 = dx * dx + dz * dz;
        double f = Math.max(0, Math.min(1, ((x + 0.5 - ax) * dx + (z + 0.5 - az) * dz) / L2));
        if (s != null) s[0] = f;
        return Math.hypot(x + 0.5 - (ax + f * dx), z + 0.5 - (az + f * dz));
    }
    public static CityPlan.District district(int x, int z) { return inside(x, z, 8) ? CityPlan.District.ARCHE : null; }

    // ================================================================== 열
    static final ThreadLocal<double[]> S = ThreadLocal.withInitial(() -> new double[1]);

    public static int column(int x, int z, short[] col, Continent.Info in, boolean ores) {
        Place p = place();
        int u = lu(p, x, z), w = lw(p, x, z);
        boolean plot = u >= -p.PU && u < p.PU && w >= 0 && w < p.PW;
        double out = Math.max(Math.max(-p.PU - u, u - (p.PU - 1)), Math.max(-w, w - (p.PW - 1)));
        double g = in.ground;
        boolean water = in.water != Integer.MIN_VALUE && in.ground < in.water;
        if (!plot) {
            double t = Noise.smooth(40, 0, out);
            g = Noise.lerp(g, p.y0, t);
            double[] s = S.get();
            double rd = Double.isNaN(p.gx) ? 1e9 : roadDist(p, x, z, s);
            if (rd < 11 && !water) {
                double hr = Noise.lerp(p.y0, p.hwY, Noise.smooth(0, 1, s[0]));
                double blend = Noise.smooth(11, 5, rd);
                g = Noise.lerp(g, hr, blend);
                if (rd < 5) {
                    in.ground = (int) Math.round(hr);
                    int gg = Continent.column(x, z, col, in);
                    for (int y = gg + 1; y <= gg + 6; y++) set(col, y, AIR);
                    boolean edge = rd >= 4;
                    set(col, gg, edge ? GRAVEL : (rd < 0.5 && Math.floorMod((int) (s[0] * 400), 6) < 3) ? LINE_Y : ASPHALT);
                    set(col, gg - 1, GRAVEL);
                    return gg;
                }
            }
            if (!water) in.ground = (int) Math.round(g);
            return Continent.column(x, z, col, in);
        }
        in.ground = p.y0; in.water = Integer.MIN_VALUE;
        int gg = Continent.column(x, z, col, in);
        for (int y = gg + 1; y <= TOP; y++) set(col, y, AIR);
        site(p, u, w, col);
        return p.y0;
    }

    // ================================================================== 부지 (건물 밖)
    static void site(Place p, int u, int w, short[] col) {
        int Y = p.y0;
        int e = Math.min(Math.min(u + p.PU, p.PU - 1 - u), Math.min(w, p.PW - 1 - w));
        int au = Math.abs(u);
        set(col, Y, GRASS);
        boolean inPod = u >= -p.BU && u < p.BU && w >= p.BW0 && w < p.BW1;
        // 진입 도로 + 앞 회차로
        if (au <= 4 && w < p.BW0 - 8) set(col, Y, u == 0 && Math.floorMod(w, 6) < 3 ? LINE_Y : ASPHALT);
        if (au <= 16 && w >= p.BW0 - 12 && w < p.BW0 - 4) set(col, Y, ASPHALT);
        if (au <= p.BU && w >= p.BW0 - 4 && w < p.BW0) set(col, Y, Math.floorMod(u, 4) == 0 || w == p.BW0 - 4 ? B_GRANITE_DARK : SMOOTH_QUARTZ);   // 입구 광장
        // 주차장 (회차로 양옆, 줄 두 개씩)
        int rowp = w - 8;
        if (au >= 8 && au <= p.PU - 6 && rowp >= 0 && w < p.BW0 - 12) {
            int r18 = Math.floorMod(rowp, 18);
            boolean stall = r18 < 6 || r18 >= 12;
            set(col, Y, stall && Math.floorMod(au - 8, 4) == 0 ? LINE_W : ASPHALT);
            if (au == p.PU - 6 || au == 8 && !(r18 >= 6 && r18 < 12)) set(col, Y, CURB);
            if (r18 == 9 && Math.floorMod(au - 8, 16) == 10) {                            // 주차장 등 (기둥 + 랜턴)
                for (int y = Y + 1; y <= Y + 5; y++) set(col, y, B_METAL_PANEL_SILVER);
                set(col, Y + 6, SEA_LANTERN);
            }
        }
        // 뒤 작업 마당: 하역장 + 약품 탱크 + 폐기물
        if (w >= p.BW1 && e > 1) {
            set(col, Y, CONC_G);
            if (au <= 10 && w < p.BW1 + 12) set(col, Y, Math.floorMod(u, 5) == 0 ? LINE_Y : ASPHALT);
            for (int k = 0; k < 3; k++) {
                double tx = -p.BU + 8 + k * 9, tz = p.BW1 + 14;
                double rt = Math.hypot(u + 0.5 - tx, w + 0.5 - tz);
                if (rt < 3.6) {
                    for (int y = Y + 1; y <= Y + 11; y++) set(col, y, rt > 2.6 ? (y % 4 == 0 ? B_METAL_PANEL_SILVER : CONC_W) : AIR);
                    set(col, Y + 12, rt < 3.0 ? B_METAL_PANEL_SILVER : AIR);
                }
            }
            if (u >= 14 && u < 26 && w == p.BW1 + 4 && Math.floorMod(u, 2) == 0) set(col, Y + 1, BIN[dir(p, 0)]);
        }
        // 둘레 담장 + 정문
        boolean gate = w <= 1 && au <= 6;
        if (e == 0 && !gate) {
            boolean post = Math.floorMod(u + w, 8) == 0;
            for (int y = Y + 1; y <= Y + 4; y++) set(col, y, post ? CONC_G : CONC_W);
            set(col, Y + 5, post ? CONC_G : SMOOTH_QUARTZ);
            set(col, Y + 6, post ? CONC_G : RAZOR);                                       // v4 5단계: 담장 위 윤형 철조망
            if (post) set(col, Y + 7, CONC_G);
            if (post) set(col, Y + 8, SMOOTH_QUARTZ);
        }
        if (gate) set(col, Y, Math.floorMod(u, 3) == 0 && w == 0 ? LINE_Y : ASPHALT);
        if (w <= 1 && au == 7) { for (int y = Y + 1; y <= Y + 7; y++) set(col, y, B_GRANITE_DARK); set(col, Y + 8, SEA_LANTERN); }
        if (w == 1 && au <= 6 && (au == 0 || au == 6)) set(col, Y + 1, TRAFFIC_CONE[dir(p, 0)]);
        // 정문 경비실 (담장에 붙은 작은 초소)
        if (u >= 9 && u <= 14 && w >= 2 && w <= 7) {
            boolean wall = u == 9 || u == 14 || w == 2 || w == 7;
            set(col, Y, B_POLISHED_CONCRETE);
            for (int y = Y + 1; y <= Y + 4; y++) set(col, y, wall ? (y == Y + 2 || y == Y + 3) && !(u == 9 || u == 14) && w == 2 ? GLASS_CY : CONC_W : AIR);
            if (u == 9 && w == 5) { set(col, Y + 1, AIR); set(col, Y + 2, AIR); }
            set(col, Y + 5, SMOOTH_QUARTZ);
            if (u == 12 && w == 4) set(col, Y + 1, COMPUTER[dir(p, 0)]);
        }
        // 정문 석재 기념비 (오브젝트: 로고 + '아르케 제약' + 영문, 요구 #134·#135)
        if (w == 3 && u >= -17 && u <= -12) objFit(col, Obj.MONUMENT[6], dir(p, 0), cellsU(p, -17, -12, 3), Y + 1, wx(p, u, w), wz(p, u, w));
        // 잔디 화단 줄 (앞 광장 양옆)
        if (!inPod && au > p.BU + 2 && au < p.PU - 3 && w >= p.BW0 && w < p.BW1 && Math.floorMod(w, 10) == 5 && Math.floorMod(u, 3) != 0) set(col, Y + 1, AZALEA_LEAVES);
        // 로비 입구 캐노피 + ARCHE 글자
        if (au <= 8 && w >= p.BW0 - 5 && w < p.BW0) { set(col, Y + 6, B_METAL_PANEL_SILVER); if (w == p.BW0 - 5) set(col, Y + 5, SEA_LANTERN); }
        if (w == p.BW0 - 1 && (u == -4 || u == 4)) objFit(col, Obj.DOOR_DECAL[6], dir(p, 0), cellsU(p, u, u, w), Y + 2, wx(p, u, w), wz(p, u, w));   // 유리문 스티커
        if (w == p.BW0 - 1) {
            short b = letters("ARCHE", u, Y + 13, Y);
            if (b != AIR) for (int y = Y + 7; y <= Y + 15; y++) { short t = letters("ARCHE", u, y, Y + 8); if (t != AIR) set(col, y, t); }
        }
        if (inPod) building(p, u, w, col);
        // 탑 정면 꼭대기 대형 문양 간판 (탑 앞면 한 칸 바깥, 오브젝트)
        if (w == p.TW0 - 1 && au <= 3) {
            int top = p.lv[p.lv.length - 1];
            objFit(col, Obj.EMBLEM_L[6], dir(p, 0), cellsU(p, -3, 3, w), top - 9, wx(p, u, w), wz(p, u, w));
        }
    }
    /** 로컬 u0..u1 (깊이 w) 칸들의 세계 좌표 */
    static int[][] cellsU(Place p, int u0, int u1, int w) {
        int[][] c = new int[u1 - u0 + 1][];
        for (int u = u0; u <= u1; u++) c[u - u0] = new int[]{wx(p, u, w), wz(p, u, w)};
        return c;
    }

    // ================================================================== 문양·글자
    /** 아르케 문양 15×15: 육각 테두리(백색) + 짙은 바탕 + 'A' 모양 두 가닥(녹색) + 가닥 사이 나선 고리(빛) + 가로대 */
    static short emblem15(int i, int j) {
        if (i < 0 || i > 14 || j < 0 || j > 14) return AIR;
        double dx = Math.abs(i - 7), dy = Math.abs(j - 7);
        double hex = Math.max(dx * 0.866 + dy * 0.5, dy);
        if (hex > 7.4) return AIR;
        if (hex > 6.2) return SMOOTH_QUARTZ;
        // 다리: 꼭대기 (7, 1.5) → 아래 (3, 12.5), (11, 12.5)
        double lx = 7 - (j - 1.5) * 4 / 11.0, rx = 7 + (j - 1.5) * 4 / 11.0;
        if (j >= 1 && j <= 12 && (Math.abs(i - lx) < 0.75 || Math.abs(i - rx) < 0.75)) return B_CURTAIN_GREEN;
        if (j == 9 && i > lx && i < rx) return SEA_LANTERN;                         // 가로대
        if (j >= 3 && j <= 12 && i > lx + 0.5 && i < rx - 0.5) {                   // 나선 고리
            double ph = Math.sin(j * 1.15), cx = 7 + ph * (rx - lx) * 0.32;
            if (Math.abs(i - cx) < 0.6 && j != 9) return SEA_LANTERN;
        }
        return B_CURTAIN_DARK;
    }
    /** 작은 문양 7×7 (기념비) */
    static short emblem7(int i, int j) {
        if (i < 0 || i > 6 || j < 0 || j > 6) return AIR;
        short b = emblem15(i * 2 + 1, j * 2 + 1);
        return b == B_CURTAIN_DARK ? B_GRANITE_DARK : b;
    }
    /** 5×7 글꼴 (A R C H E P M) */
    static final java.util.Map<Character, String[]> FONT = java.util.Map.of(
            'A', new String[]{".###.", "#...#", "#...#", "#####", "#...#", "#...#", "#...#"},
            'R', new String[]{"####.", "#...#", "#...#", "####.", "#.#..", "#..#.", "#...#"},
            'C', new String[]{".####", "#....", "#....", "#....", "#....", "#....", ".####"},
            'H', new String[]{"#...#", "#...#", "#...#", "#####", "#...#", "#...#", "#...#"},
            'E', new String[]{"#####", "#....", "#....", "####.", "#....", "#....", "#####"});
    /** 가로 u, 세로 y 에서 글자 블록 (가운데 정렬, 글자 간격 1, 맨 아래 줄 y0) */
    static short letters(String s, int u, int y, int y0) {
        int W = s.length() * 6 - 1, i = u + W / 2, row = 6 - (y - y0);
        if (i < 0 || i >= W || row < 0 || row > 6) return AIR;
        int ci = i / 6, cx = i % 6;
        if (cx == 5) return AIR;
        String[] g = FONT.get(s.charAt(ci));
        return g != null && g[row].charAt(cx) == '#' ? SEA_LANTERN : AIR;
    }

    // ================================================================== 건물
    static final int EXT = 0, ROOM = 1, PART = 2, DOOR = 3, CORR = 4, INWALL = 5, CORE = 7;
    /** 평면 칸 정보 (층 공통 뼈대) */
    static final class Cell {
        int kind, band, a, d, a0, a1, doorA, room, dirA, dirD, dmax; boolean glassPart;
    }
    static final int FRONT = 0, BACK = 1, LEFT = 2, RIGHT = 3, INL = 4, INR = 5, CLOSET_L = 6, CLOSET_R = 7, NONE = -1;
    static final ThreadLocal<Cell> CELL = ThreadLocal.withInitial(Cell::new);

    /** 방 나누기: [lo, hi] 를 폭 ~t 짜리로, 칸막이 칸이면 -1, 아니면 방 번호 (a0/a1 채움) */
    static int segment(int a, int lo, int hi, int t, Cell c) {
        int L = hi - lo + 1, n = Math.max(1, Math.round(L / (float) (t + 1)));
        int prev = lo - 1;
        for (int k = 1; k <= n; k++) {
            int b = k == n ? hi + 1 : lo - 1 + Math.round(k * (L + 1) / (float) n);
            if (a == b) return -1;
            if (a > prev && a < b) { c.a0 = prev + 1; c.a1 = b - 1; return k - 1; }
            prev = b;
        }
        return -1;
    }

    /** 포디엄 평면 (지상 1~4층) */
    static Cell plan(Place p, int u, int w) {
        Cell c = CELL.get();
        c.band = NONE; c.glassPart = false;
        int dw0 = w - p.BW0, dw1 = p.BW1 - 1 - w, du0 = u + p.BU, du1 = p.BU - 1 - u;
        int e = Math.min(Math.min(dw0, dw1), Math.min(du0, du1));
        if (e == 0) { c.kind = EXT; return c; }
        if (u >= -5 && u <= 5 && w >= p.CW0 && w < p.CW0 + 16) { c.kind = CORE; return c; }
        int band;
        if (dw0 <= 10) { band = FRONT; c.d = dw0; c.a = u; c.dirA = 1; c.dirD = 2; }
        else if (dw1 <= 10) { band = BACK; c.d = dw1; c.a = -u; c.dirA = 3; c.dirD = 0; }
        else if (du0 <= 10) { band = LEFT; c.d = du0; c.a = w; c.dirA = 2; c.dirD = 1; }
        else if (du1 <= 10) { band = RIGHT; c.d = du1; c.a = -w; c.dirA = 0; c.dirD = 3; }
        else band = NONE;
        if (band != NONE) {
            c.band = band; c.dmax = 9;
            int lo, hi, clo, chi;
            if (band <= BACK) { lo = -p.BU + 1; hi = p.BU - 2; clo = -p.BU + 12; chi = p.BU - 13; }
            else { lo = p.BW0 + 11; hi = p.BW1 - 12; clo = lo; chi = hi; }
            if (band == BACK || band == RIGHT) { int t = lo; lo = -hi; hi = -t; t = clo; clo = -chi; chi = -t; }
            int rm = segment(c.a, lo, hi, 11, c);
            if (rm < 0) { c.kind = PART; return c; }
            c.room = band * 16 + rm;
            int mid = (c.a0 + c.a1) / 2;
            c.doorA = Math.max(clo, Math.min(chi - 1, mid));
            if (c.d == 10) { c.kind = c.a == c.doorA || c.a == c.doorA + 1 ? DOOR : PART; return c; }
            c.kind = ROOM; return c;
        }
        // 둘레 복도 (e 11..13) · 안쪽 벽 (14) · 안쪽 실
        if (e <= 13) { c.kind = CORR; return c; }
        boolean spine = p.big && w >= p.CW0 + 16 && Math.abs(u) <= 1;
        if (spine) { c.kind = CORR; return c; }
        if (u >= -5 && u <= 5 && w >= p.CW0 + 16) {                              // 코어 뒤 창고 (등뼈 복도 양옆)
            c.band = u < 0 ? CLOSET_L : CLOSET_R;
            c.d = Math.abs(u) - 1; c.a = w; c.dirA = 2; c.dirD = u < 0 ? 3 : 1; c.dmax = 3;
            if (c.d == 1 && false) {}
            int lo = p.CW0 + 16, hi = p.BW1 - 16;
            if (w > hi) { c.kind = INWALL; return c; }
            int rm = segment(w, lo, hi, 6, c);
            if (rm < 0) { c.kind = PART; return c; }
            c.room = c.band * 16 + rm;
            c.doorA = (c.a0 + c.a1) / 2;
            if (c.d == 1) { c.kind = c.a == c.doorA ? DOOR : PART; return c; }
            if (Math.abs(u) == 5 + 1) { c.kind = PART; return c; }
            c.d = 5 - Math.abs(u) + 1;                                              // 1(바깥 벽 쪽)..3
            c.kind = ROOM; return c;
        }
        // 안쪽 실 (좌·우): d = 안쪽 벽에서 코어 쪽으로
        boolean left = u < 0;
        c.band = left ? INL : INR;
        int dd = left ? u - (-p.BU + 14) : (p.BU - 15) - u;
        int inner = p.BU - 14 - 6;                                                  // 안쪽 벽(14) ~ 코어 옆 벽(|u|=6)
        if (dd == 0 || dd >= inner) { c.kind = INWALL; if (dd == 0) c.d = 0; }
        c.d = dd; c.dmax = inner - 1;
        c.a = left ? w : -w; c.dirA = left ? 2 : 0; c.dirD = left ? 1 : 3;
        int lo = left ? p.BW0 + 15 : -(p.BW1 - 16), hi = left ? p.BW1 - 16 : -(p.BW0 + 15);
        int rm = segment(c.a, lo, hi, 9, c);
        if (rm < 0) { c.kind = PART; return c; }
        c.room = c.band * 16 + rm;
        c.doorA = (c.a0 + c.a1) / 2;
        if (dd == 0) { c.kind = c.a == c.doorA || c.a == c.doorA + 1 ? DOOR : INWALL; return c; }
        if (dd >= inner) { c.kind = INWALL; return c; }
        c.kind = ROOM; return c;
    }

    static void building(Place p, int u, int w, short[] col) {
        boolean inTow = u >= -p.TU && u < p.TU && w >= p.TW0 && w < p.TW1;
        boolean core = u >= -5 && u <= 5 && w >= p.CW0 && w < p.CW0 + 16;
        int top = inTow ? p.lv.length - 1 : 6;
        int Y = p.y0;
        boolean perimP = u == -p.BU || u == p.BU - 1 || w == p.BW0 || w == p.BW1 - 1;
        boolean perimT = inTow && (u == -p.TU || u == p.TU - 1 || w == p.TW0 || w == p.TW1 - 1);
        // 땅 파기 (지하 2층 바닥까지)
        for (int y = p.lv[0]; y < Y; y++) set(col, y, AIR);
        set(col, p.lv[0] - 1, POL_DEEPSLATE);
        for (int i = 0; i < top; i++) {
            int yF = p.lv[i], fh = p.lv[i + 1] - yF;
            set(col, yF, floorMat(i));
            for (int y = yF + 1; y < yF + fh; y++) set(col, y, AIR);
            boolean ext = i <= 5 ? perimP : perimT;
            if (ext) { facade(p, u, w, i, yF, fh, col); continue; }
            if (core) continue;
            if (i == 0) cultureHall(p, u, w, yF, fh, col);
            else if (i == 1) logistics(p, u, w, yF, fh, col);
            else if (i <= 5) podiumFloor(p, u, w, i, yF, fh, col);
            else towerFloor(p, u, w, i, yF, fh, col);
        }
        // 지붕
        int roof = p.lv[top];
        set(col, roof, B_ROOF_MEMBRANE);
        if (inTow ? perimT : perimP) { set(col, roof + 1, B_PRECAST_LIGHT); set(col, roof + 2, B_METAL_PANEL_SILVER); }
        else if (!inTow && w >= p.TW0 - 6 && w < p.TW1 + 6 && Math.abs(u) > p.TU + 3 && Math.abs(u) < p.TU + 9 && Math.floorMod(w, 6) < 4) {
            set(col, roof + 1, B_METAL_PANEL_DARK); set(col, roof + 2, B_METAL_PANEL_SILVER);    // 포디엄 지붕 공조기 줄
        }
        if (inTow && !perimT && !core && Math.abs(u) <= 6 && w >= p.TW1 - 10 && w < p.TW1 - 2) {    // 탑 지붕 헬기장 표시
            set(col, roof, (Math.abs(u) == 6 || w == p.TW1 - 10 || w == p.TW1 - 3) ? LINE_Y : (Math.abs(u) <= 1 || w == p.TW1 - 6) && Math.abs(u) <= 3 ? LINE_W : B_ROOF_MEMBRANE);
        }
        if (core) stairCore(p, u, w, top, col);
    }

    static short floorMat(int i) {
        return switch (i) { case 0 -> POL_DEEPSLATE; case 1 -> B_POLISHED_CONCRETE; case 2 -> B_MARBLE_WHITE; case 3, 4 -> B_VINYL_TILE; case 5 -> B_VINYL_TILE_GREEN; default -> B_CARPET_TILE_GRAY; };
    }

    /** 외벽: 기둥(8칸마다) + 띠창. 지하는 콘크리트 옹벽, 로비 정면은 통유리 + 입구 */
    static void facade(Place p, int u, int w, int i, int yF, int fh, short[] col) {
        if (i <= 1) { for (int y = yF + 1; y < yF + fh; y++) set(col, y, CONC_G); return; }
        boolean front = w == p.BW0 || i >= 6 && w == p.TW0;
        int a = (w == p.BW0 || w == p.BW1 - 1 || i >= 6 && (w == p.TW0 || w == p.TW1 - 1)) ? u : w;
        boolean corner = i <= 5 ? (u == -p.BU || u == p.BU - 1) && (w == p.BW0 || w == p.BW1 - 1)
                : (u == -p.TU || u == p.TU - 1) && (w == p.TW0 || w == p.TW1 - 1);
        if (i == 2 && w == p.BW0 && Math.abs(u) <= 14) {                            // 로비 통유리 + 입구
            boolean mull = Math.floorMod(u, 4) == 0;
            for (int y = yF + 1; y < yF + fh; y++) set(col, y, mull ? B_METAL_PANEL_SILVER : GLASS_CY);
            if (Math.abs(u) <= 2) for (int y = yF + 1; y <= yF + 3; y++) set(col, y, AIR);
            return;
        }
        if (i >= 6) {                                                                 // 탑: 커튼월
            boolean mull = Math.floorMod(a, 4) == 0 || corner;
            for (int y = yF + 1; y < yF + fh; y++) set(col, y, mull ? B_METAL_PANEL_SILVER : y == yF + fh - 1 ? B_PRECAST_LIGHT : GLASS_CY);
            return;
        }
        boolean pil = Math.floorMod(a, 8) == 0 || corner;
        for (int y = yF + 1; y < yF + fh; y++) {
            short b = pil ? B_PRECAST_LIGHT : y == yF + 1 ? B_PRECAST_LIGHT : y == yF + fh - 1 ? B_METAL_PANEL_SILVER : GLASS_CY;
            set(col, y, b);
        }
        if (front && !pil && i == 2) set(col, yF + 1, GLASS_CY);
    }

    // ---- 계단 코어: 가운데 벽(승강로) 양옆 두 줄 계단이 층마다 번갈아 오름, 앞(짝수 층)·뒤(홀수 층) 계단참
    static void stairCore(Place p, int u, int w, int top, short[] col) {
        int c0 = p.CW0, rw = w - c0, au = Math.abs(u);
        int bottom = p.lv[0], roofTop = p.lv[top] + 4;
        boolean wall = au == 5 || rw == 0 || rw == 15;
        if (wall) {
            for (int y = bottom + 1; y <= roofTop; y++) set(col, y, CONC_G);
            for (int j = 0; j <= top; j++) {                                          // 문: 짝수 층 = 앞벽, 홀수 층 = 뒷벽
                boolean frontDoor = j % 2 == 0;
                if (au <= 1 && (frontDoor ? rw == 0 : rw == 15)) for (int y = p.lv[j] + 1; y <= p.lv[j] + 3; y++) set(col, y, AIR);
            }
            set(col, roofTop + 1, B_ROOF_MEMBRANE);
            return;
        }
        for (int y = bottom + 1; y <= roofTop; y++) set(col, y, AIR);
        set(col, roofTop, B_PRECAST_LIGHT);
        if (au <= 1 && rw >= 3 && rw <= 12) { for (int y = bottom + 1; y < roofTop; y++) set(col, y, CONC_W); return; }   // 승강로 벽
        for (int j = 0; j <= top; j++) {
            int yj = p.lv[j];
            if (j % 2 == 0 ? rw <= 2 : rw >= 13) { set(col, yj, B_POLISHED_CONCRETE); if (rw == (j % 2 == 0 ? 1 : 14) && au == 4) set(col, yj + 3, CEIL_LIT[0]); }
            if (j == top) continue;
            int R = p.lv[j + 1] - yj;
            boolean laneA = u <= -2, laneB = u >= 2;
            if (j % 2 == 0 && laneA && rw >= 3 && rw <= 12) {                       // A 줄: 앞 → 뒤로 오름
                int t = rw - 3;
                if (t < R) { set(col, yj + 1 + t, stair(p, 2)); set(col, yj + t, B_POLISHED_CONCRETE); }
                else set(col, yj + R, B_POLISHED_CONCRETE);
            }
            if (j % 2 == 1 && laneB && rw >= 3 && rw <= 12) {                       // B 줄: 뒤 → 앞으로 오름
                int t = 12 - rw;
                if (t < R) { set(col, yj + 1 + t, stair(p, 0)); set(col, yj + t, B_POLISHED_CONCRETE); }
                else set(col, yj + R, B_POLISHED_CONCRETE);
            }
        }
    }
    static short stair(Place p, int local) {
        return switch (dir(p, local)) { case 0 -> SB_STAIR_N; case 1 -> SB_STAIR_E; case 2 -> SB_STAIR_S; default -> SB_STAIR_W; };
    }

    // ---- 층별 내부 (배정된 자리에만 오브젝트)
    static short face(short[] ids, Place p, int local) { return ids[dir(p, local)]; }

    static void podiumFloor(Place p, int u, int w, int i, int yF, int fh, short[] col) {
        Cell c = plan(p, u, w);
        int yC = yF + fh - 1;
        switch (c.kind) {
            case PART, INWALL -> {
                boolean glass = i == 5 && c.kind == PART && c.d >= 1 && c.d <= 10;          // 격리 실험실: 유리 칸막이
                for (int y = yF + 1; y < yF + fh; y++) set(col, y, glass && y < yC ? GLASS_LG : B_PRECAST_LIGHT);
                if (i == 2 && c.band == FRONT && Math.abs(u) <= 17) for (int y = yF + 1; y < yF + fh; y++) set(col, y, AIR);   // 로비: 칸막이 없음
                if (i == 2 && c.band == FRONT && c.d == 10 && Math.abs(u) <= 17 && Math.abs(u) >= 3 && Math.floorMod(u, 3) != 0)
                    set(col, yF + 1, FARE_GATE[dir(p, 0)]);                                  // 보안 게이트 줄
            }
            case DOOR -> { set(col, yC, B_PRECAST_LIGHT); if (fh > 5) set(col, yC - 1, B_PRECAST_LIGHT); }
            case CORR -> {
                if (Math.floorMod(u + w, 6) == 0) set(col, yC, CEIL_LIT[0]);
                if (i == 2 && Math.floorMod(u * 7 + w, 23) == 0) set(col, yF + 1, POTS[0]);
            }
            case ROOM -> {
                if (Math.floorMod(c.a - c.a0, 4) == 1 && Math.floorMod(c.d, 4) == 2) set(col, yC, CEIL_LIT[0]);
                furnish(p, c, i, u, w, yF, col);
            }
            default -> { }
        }
    }

    /** 방 안 오브젝트 — 방 크기·벽·문 위치로 정해진 자리에만 */
    static void furnish(Place p, Cell c, int i, int u, int w, int yF, short[] col) {
        int y = yF + 1;
        int a = c.a, d = c.d, n = c.a1 - c.a0 + 1;
        boolean wallRowL = a == c.a0, wallRowR = a == c.a1;
        boolean doorZone = d >= c.dmax - 1 && Math.abs(a - c.doorA - 0.5) <= 2;
        if (doorZone) return;                                                         // 문 앞 비움
        int inA = c.dirA, outA = (c.dirA + 2) % 4, inD = c.dirD;                    // 로컬 방향
        if (c.band == INL || c.band == INR || c.band == CLOSET_L || c.band == CLOSET_R) {   // 안쪽 실·창고: 선반 줄 + 서류장
            if ((wallRowL || wallRowR) && d >= 1 && d < c.dmax) set(col, y, face(MSHELF, p, wallRowL ? inA : outA));
            else if (d == c.dmax && i >= 3 && Math.floorMod(a, 2) == 0) set(col, y, face(i == 4 ? FRIDGE_L : FILING, p, (inD + 2) % 4));
            if (d == c.dmax && i == 4 && Math.floorMod(a, 2) == 0) set(col, y + 1, face(FRIDGE_U, p, (inD + 2) % 4));
            return;
        }
        switch (i) {
            case 2 -> lobbyFloor(p, c, u, w, y, col);
            case 3 -> {                                                                // 미생물 실험실
                if ((wallRowL || wallRowR) && d >= 2 && d <= 7) set(col, y, face(d % 3 == 0 ? MICRO : TECH_TABLE, p, wallRowL ? inA : outA));
                else if (d == 1 && a >= c.a0 + 2 && a <= c.a1 - 2) set(col, y, face(Math.floorMod(a, 3) == 0 ? MICRO : TECH_TABLE, p, inD));
                else if (n >= 9 && (d == 4 || d == 5) && a >= c.a0 + 3 && a <= c.a1 - 3) set(col, y, face(TECH_TABLE, p, d == 4 ? (inD + 2) % 4 : inD));
                else if (d == c.dmax - 1 && a == c.a0 + 1) set(col, y, face(BIN, p, inA));
            }
            case 4 -> {                                                                // 세포 배양실
                if ((wallRowL || wallRowR) && d >= 2 && d <= 7) set(col, y, face(d % 3 == 0 ? CENTRI : TECH_TABLE, p, wallRowL ? inA : outA));
                else if (d == 1 && a >= c.a0 + 1 && a <= c.a1 - 1 && Math.floorMod(a - c.a0, 2) == 1) { set(col, y, face(VAT_L, p, inD)); set(col, y + 1, face(VAT_U, p, inD)); }
                else if (d == c.dmax - 1 && a == c.a1 - 1) set(col, y, face(MED, p, (inD + 2) % 4));
            }
            case 5 -> {                                                                // 격리 실험실 (BSL)
                if ((wallRowL || wallRowR) && d >= 2 && d <= 7 && d % 2 == 0) { set(col, y, face(VAT_L, p, wallRowL ? inA : outA)); set(col, y + 1, face(VAT_U, p, wallRowL ? inA : outA)); }
                else if (d == 1 && a >= c.a0 + 2 && a <= c.a1 - 2) set(col, y, face(Math.floorMod(a, 3) == 0 ? BIN : TECH_TABLE, p, inD));
                else if (n >= 9 && d == 5 && a >= c.a0 + 3 && a <= c.a1 - 3) set(col, y, face(Math.floorMod(a, 2) == 0 ? CENTRI : TECH_TABLE, p, inD));
            }
            default -> { }
        }
    }

    /** 1층: 앞 = 로비(안내 데스크·대기 의자·화분), 왼쪽 = 직원 식당, 오른쪽 = 보안실, 뒤 = 하역·창고 */
    static void lobbyFloor(Place p, Cell c, int u, int w, int y, short[] col) {
        int d = c.d, a = c.a;
        switch (c.band) {
            case FRONT -> {
                if (Math.abs(u) <= 17) {
                    if (d == 6 && Math.abs(u) <= 1) {                                           // 안내 데스크 (2칸 오브젝트 둘)
                        int x = wx(p, u, w), z = wz(p, u, w);
                        int[][] cells = u <= 0 ? new int[][]{{wx(p, -1, w), wz(p, -1, w)}, {wx(p, 0, w), wz(p, 0, w)}} : new int[][]{{wx(p, 1, w), wz(p, 1, w)}, {wx(p, 2, w), wz(p, 2, w)}};
                        objFit(col, Obj.RECEPTION_DESK, dir(p, 0), cells, y, x, z);
                    } else if (d == 7 && Math.abs(u) <= 1) set(col, y, face(OCHAIR, p, 0));
                    else if (d == 2 && Math.abs(u) >= 6 && Math.abs(u) <= 13 && Math.floorMod(u, 2) == 0) set(col, y, face(OCHAIR, p, 2));   // 대기 의자
                    else if ((d == 1 || d == 8) && Math.abs(u) == 16) set(col, y, POTS[0]);
                    return;
                }
                if ((a == c.a0 || a == c.a1) && d >= 2 && d <= 7) set(col, y, face(FILING, p, a == c.a0 ? c.dirA : (c.dirA + 2) % 4));
                else if (d == 4 && a > c.a0 + 1 && a < c.a1 - 1) set(col, y, face(COMPUTER, p, c.dirD));
                else if (d == 5 && a > c.a0 + 1 && a < c.a1 - 1) set(col, y, face(OCHAIR, p, (c.dirD + 2) % 4));
            }
            case LEFT -> {                                                                       // 직원 식당
                if (d >= 2 && d <= 7 && Math.floorMod(a - c.a0, 3) == 1 && Math.floorMod(d, 3) == 1 && a < c.a1) set(col, y, FOOD_COURT_TABLE[0]);
                else if (d == 1 && a == c.a0 + 1) { set(col, y, face(VEND_L, p, c.dirD)); set(col, y + 1, face(VEND_U, p, c.dirD)); }
                else if (d == 1 && a == c.a0 + 2) { set(col, y, face(COOLER_L, p, c.dirD)); set(col, y + 1, face(COOLER_U, p, c.dirD)); }
            }
            case RIGHT -> {                                                                      // 보안실: 감시 책상 줄
                if (d == 2 && a > c.a0 && a < c.a1) set(col, y, face(COMPUTER, p, (c.dirD + 2) % 4));
                else if (d == 3 && a > c.a0 && a < c.a1 && Math.floorMod(a, 2) == 0) set(col, y, face(OCHAIR, p, (c.dirD + 2) % 4));
                else if ((a == c.a0 || a == c.a1) && d >= 5 && d <= 8) set(col, y, face(FILING, p, a == c.a0 ? c.dirA : (c.dirA + 2) % 4));
            }
            case BACK -> {                                                                       // 하역 창고: 선반 줄
                if (d >= 2 && d <= 8 && Math.floorMod(a - c.a0, 3) == 1 && a < c.a1) set(col, y, face(MSHELF, p, c.dirA));
            }
            default -> { }
        }
    }

    /** 지하 1층 물류: 선반 줄 (계단 코어·둘레 통로 비움) */
    static void logistics(Place p, int u, int w, int yF, int fh, short[] col) {
        int yC = yF + fh - 1;
        int du = u + p.BU, dw = w - p.BW0;
        if (Math.floorMod(u, 6) == 3 && Math.floorMod(w, 6) == 3) set(col, yC, CEIL_LIT[0]);
        if (Math.abs(u) <= 8 && w >= p.CW0 - 4 && w < p.CW0 + 20) return;
        if (dw < 4 || w > p.BW1 - 5 || du < 4 || u > p.BU - 5) return;
        int r = Math.floorMod(du - 4, 6);
        if ((r == 1 || r == 2) && Math.floorMod(dw - 4, 14) < 11) {
            set(col, yF + 1, face(MSHELF, p, r == 1 ? 3 : 1));
            set(col, yF + 2, face(MSHELF, p, r == 1 ? 3 : 1));
            if (fh > 5) set(col, yF + 3, CARDBOARD_BOXES[0]);
        }
    }

    /** 지하 2층 배양 홀: 기둥 격자 + 배양 탱크 + 바닥 배관 */
    static void cultureHall(Place p, int u, int w, int yF, int fh, short[] col) {
        int du = u + p.BU, dw = w - p.BW0;
        int yC = yF + fh - 1;
        if (Math.abs(u) <= 8 && w >= p.CW0 - 4 && w < p.CW0 + 20) { if (Math.floorMod(u + w, 5) == 0) set(col, yC, SEA_LANTERN); return; }
        int px = Math.floorMod(du - 2, 14), pz = Math.floorMod(dw - 2, 14);
        if (px < 2 && pz < 2) { for (int y = yF + 1; y < yF + fh; y++) set(col, y, CONC_G); return; }      // 기둥
        double tx = p.BU * 0 + Math.floorDiv(du - 2, 14) * 14 + 9 - p.BU, tz = Math.floorDiv(dw - 2, 14) * 14 + 9 + p.BW0;
        double rt = Math.hypot(u + 0.5 - tx, w + 0.5 - tz);
        if (rt <= 3.2 && du > 4 && dw > 4 && p.BU - 1 - u > 4 && p.BW1 - 1 - w > 4) {
            set(col, yF + 1, IRON_BLOCK);
            for (int y = yF + 2; y <= yC - 1; y++) set(col, y, rt > 2.3 ? GLASS_GN : (y == yF + 2 ? SEA_LANTERN : WATER));
            set(col, yC, IRON_BLOCK);
            return;
        }
        if (Math.floorMod(du, 7) == 0 && Math.floorMod(dw, 7) == 0) set(col, yC, SEA_LANTERN);
        if (Math.floorMod(dw - 9, 14) == 0 && rt > 3.6) set(col, yF + 1, IRON_BARS);       // 탱크 사이 배관 (바닥)
    }

    /** 탑 층: 개방형 사무실 — 코어 둘레 통로(폭 3) 밖에 책상 묶음, 네 모서리 회의실(유리), 맨 위층은 임원 층(넓은 책상) */
    static void towerFloor(Place p, int u, int w, int i, int yF, int fh, short[] col) {
        int yC = yF + fh - 1, y = yF + 1;
        boolean exec = i == p.lv.length - 2;
        int cu = Math.abs(u) - 6, cw = w < p.CW0 ? p.CW0 - 1 - w : w - (p.CW0 + 16);
        int ring = Math.max(Math.abs(u) <= 5 ? -1 : Math.abs(u) - 6, w >= p.CW0 && w < p.CW0 + 16 ? -1 : Math.max(p.CW0 - 1 - w, w - p.CW0 - 16));
        if (Math.floorMod(u, 5) == 2 && Math.floorMod(w, 5) == 2) set(col, yC, CEIL_LIT[0]);
        if (ring < 3) return;                                                         // 코어 둘레 통로
        int du = u + p.TU, du1 = p.TU - 1 - u, dw = w - p.TW0, dw1 = p.TW1 - 1 - w;
        boolean cornerRoom = Math.min(du, du1) <= 7 && Math.min(dw, dw1) <= 7;
        if (cornerRoom) {                                                             // 모서리 회의실: 유리 벽 + 긴 탁자
            boolean wall = Math.min(du, du1) == 7 || Math.min(dw, dw1) == 7;
            if (wall) { boolean door = Math.min(du, du1) == 7 && Math.min(dw, dw1) == 3; for (int yy = y; yy < yC; yy++) set(col, yy, door && yy <= y + 2 ? AIR : GLASS_LG); return; }
            int au = Math.min(du, du1), aw = Math.min(dw, dw1);
            if (aw >= 3 && aw <= 4 && au >= 2 && au <= 5) set(col, y, TECH_TABLE[dir(p, 0)]);
            else if ((aw == 2 || aw == 5) && au >= 2 && au <= 5) set(col, y, face(OCHAIR, p, aw == 2 ? (dw < dw1 ? 2 : 0) : (dw < dw1 ? 0 : 2)));
            return;
        }
        if (Math.min(du, du1) < 2 || Math.min(dw, dw1) < 2) return;                    // 창가 통로
        if (exec) {
            if (Math.floorMod(u, 9) == 4 && Math.floorMod(w, 7) == 3) set(col, y, face(COMPUTER, p, 0));
            else if (Math.floorMod(u, 9) == 4 && Math.floorMod(w, 7) == 4) set(col, y, face(OCHAIR, p, 0));
            return;
        }
        // 책상 묶음: (의자·책상·책상·의자) 4줄 + 통로 1줄, 가로 3칸 + 통로 1칸
        int ph = Math.floorMod(w - p.TW0, 5), xr = Math.floorMod(u + p.TU, 4);
        if (xr == 3) return;
        switch (ph) {
            case 1 -> set(col, y, face(OCHAIR, p, 2));
            case 2 -> set(col, y, face(COMPUTER, p, 0));
            case 3 -> set(col, y, face(COMPUTER, p, 2));
            case 4 -> set(col, y, face(OCHAIR, p, 0));
            default -> { }
        }
    }

    /** 여러 칸 오브젝트: 칸 목록을 정확히 덮는 원점을 골라, 이 열(x, z)에 걸치는 부품을 놓음 */
    static void objFit(short[] col, Obj.Kind k, int f, int[][] cells, int y, int x, int z) {
        for (int[] o : cells) {
            boolean all = true;
            for (int[] q : cells) if (!Obj.covers(k, f, o[0], o[1], q[0], q[1])) { all = false; break; }
            if (all) { Obj.put(col, MIN_Y, k, f, o[0], y, o[1], x, z); return; }
        }
    }

    // ================================================================== 장식 단계 (전리품 상자 자리)
    /** 이 열의 전리품 상자 [y, 표(0 연구 1 사무)] 목록 — 실험실·창고마다 한 자리, 배양 홀 몇 자리 */
    public static int[][] loot(int x, int z) {
        Place p = place();
        if (!p.ok) return new int[0][];
        int u = lu(p, x, z), w = lw(p, x, z);
        if (u < -p.BU || u >= p.BU || w < p.BW0 || w >= p.BW1) return new int[0][];
        java.util.List<int[]> out = new java.util.ArrayList<>();
        Cell c = plan(p, u, w);
        if (c.kind == ROOM && c.a == c.a0 + 1 && c.d == 2) for (int i = 2; i <= 5; i++) out.add(new int[]{p.lv[i] + 1, i == 2 ? 1 : 0});
        int du = u + p.BU, dw = w - p.BW0;
        if (Math.floorMod(du - 2, 28) == 6 && Math.floorMod(dw - 2, 28) == 2) out.add(new int[]{p.lv[0] + 1, 0});
        boolean inTow = u >= -p.TU && u < p.TU && w >= p.TW0 && w < p.TW1;
        if (inTow && u == -p.TU + 3 && w == p.TW0 + 3) for (int i = 6; i < p.lv.length - 1; i += 2) out.add(new int[]{p.lv[i] + 1, 1});
        return out.toArray(new int[0][]);
    }
    /** 나무 자리 (부지 잔디) */
    public static boolean treeAt(int x, int z) {
        Place p = place();
        int u = lu(p, x, z), w = lw(p, x, z);
        if (u < -p.PU + 3 || u >= p.PU - 3 || w < 3 || w >= p.PW - 3) return false;
        if (Math.abs(u) <= p.BU + 2 && w >= p.BW0 - 14) return false;
        return Math.floorMod(u, 11) == 5 && Math.floorMod(w, 13) == 6;
    }
}
