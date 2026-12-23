package com.example.encroach.ic;

import com.example.encroach.world.city.CityPlan;
import com.example.encroach.world.city.Pal;
import com.example.encroach.world.city.TownGen;
import com.example.encroach.world.geo.Continent;
import com.example.encroach.world.geo.Places;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;

import java.io.DataInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 인터체인지 v10 (12/13 · 도면 v10 필독 규칙): **월드가 만들어질 때 이미 있음** — 플레이어가 와서 짓는 방식이 아님.
 * - 지형 열: CityPlan.worldColumn 끝에서 overlay() 가 site.bin(몰 · 발전소 · 지형 · 나무 · 담 · 길)을 그 열에 덮어씀
 * - 오브젝트(여러 칸 모델): CityChunkGenerator.fillFromNoise 끝에서 fillObjects() 가 그 청크 칸만 놓음
 * - 도로 4개(T · C · P · E): 사이트 부피 끝에서 필라델피아 시가지 도로까지 끊김 없이 (높이는 사이트 땅 → 시가지 도로 높이로 고르게 · 폭 · 차선 그대로)
 * 자리: 사이트 북서 모서리 (IcWorld.SITE_X, SITE_Z) 고정 · 높이 = 그 자리 자연 땅 높이(9곳 가운데 값) — 시드와 상관없이 같은 지형 자료로 계산.
 */
public final class IcGen {
    private IcGen() {}
    public static final int OXW = IcWorld.SITE_X + IcWorld.LOCAL_X, OZW = IcWorld.SITE_Z + IcWorld.LOCAL_Z;   // 몰 로컬 (0,0) 의 세계 x · z
    private static int W, H, X0, Z0, Y0, NY;
    private static short[] PID;
    private static int[][] COLS;
    private static String[] NAMES;
    private static volatile boolean loaded;
    private static volatile int originY = Integer.MIN_VALUE;

    // ---------------------------------------------------------------- 읽기
    private static synchronized void load() {
        if (loaded) return;
        try (InputStream raw = IcGen.class.getResourceAsStream(com.example.encroach.EncroachConfig.useV15() ? "/data/encroach/interchange/site_v15.bin" : "/data/encroach/interchange/site.bin")) {
            DataInputStream in = new DataInputStream(new java.io.BufferedInputStream(new java.util.zip.GZIPInputStream(raw)));
            byte[] mg = new byte[4]; in.readFully(mg);
            W = in.readUnsignedShort(); H = in.readUnsignedShort(); X0 = in.readShort(); Z0 = in.readShort(); Y0 = in.readShort(); NY = in.readUnsignedShort();
            int np = in.readUnsignedShort(); PID = new short[np]; NAMES = new String[np];
            for (int i = 0; i < np; i++) { byte[] b = new byte[in.readUnsignedByte()]; in.readFully(b); NAMES[i] = new String(b, java.nio.charset.StandardCharsets.UTF_8); PID[i] = Pal.ic(NAMES[i]); }
            COLS = new int[W * H][];
            for (int i = 0; i < W * H; i++) {
                int n = in.readUnsignedByte(); if (n == 0) continue;
                int[] r = new int[n * 3];
                for (int k = 0; k < n; k++) { r[k * 3] = in.readUnsignedByte(); r[k * 3 + 1] = in.readUnsignedByte(); r[k * 3 + 2] = in.readUnsignedShort(); }
                COLS[i] = r;
            }
        } catch (Exception ex) { System.err.println("[ic] site.bin 읽기 실패: " + ex); W = H = 0; }
        loaded = true;
    }

    /** 몰 로컬 y 0 = 이 세계 높이 (사이트 땅 위 첫 칸) */
    public static int originY() {
        int y = originY;
        if (y != Integer.MIN_VALUE) return y;
        synchronized (IcGen.class) {
            if (originY != Integer.MIN_VALUE) return originY;
            int cx = IcWorld.SITE_X + IcWorld.SITE_W / 2, cz = IcWorld.SITE_Z + IcWorld.SITE_H / 2;
            int[] g = new int[9]; int k = 0; Continent.Info in = new Continent.Info();
            for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) { Continent.info(cx + i * 200, cz + j * 200, in); g[k++] = in.ground; }
            java.util.Arrays.sort(g);
            originY = g[4] + 1;
            return originY;
        }
    }
    public static BlockPos origin() { return new BlockPos(OXW, originY(), OZW); }

    // ---------------------------------------------------------------- 지형 열
    /** 부피 상자 (세계) */
    static boolean inVolume(int x, int z) {
        if (!loaded) load();
        int vx = x - OXW - X0, vz = z - OZW - Z0;
        return vx >= 0 && vz >= 0 && vx < W && vz < H;
    }
    /** 빠른 거르기: 사이트 · 도로가 닿을 수 있는 큰 상자 */
    static boolean near(int x, int z) {
        return x > IcWorld.SITE_X - 2600 && x < IcWorld.SITE_X + 900 && z > IcWorld.SITE_Z - 300 && z < IcWorld.SITE_Z + 900;
    }

    /** CityPlan.worldColumn 끝에서 부름 — col 은 그 열의 자연 · 도시 열 (g = 지표). 덮어쓴 뒤 지표 높이를 돌려줌 */
    public static int overlay(int x, int z, short[] col, int g) {
        if (!near(x, z)) return g;
        if (!loaded) load();
        int vx = x - OXW - X0, vz = z - OZW - Z0;
        if (vx >= 0 && vz >= 0 && vx < W && vz < H) {
            int[] r = COLS[vz * W + vx];
            if (r == null) return road(x, z, col, g);
            int oy = originY(), min = CityPlan.MIN_Y;
            for (int k = 0; k < r.length; k += 3) {
                short id = PID[r[k + 2]];
                for (int y = r[k]; y < r[k] + r[k + 1]; y++) { int i = oy + Y0 + y - min; if (i >= 0 && i < col.length) col[i] = id; }
            }
            for (int wy = oy + Y0 + NY; wy <= g; wy++) { int i = wy - min; if (i >= 0 && i < col.length) col[i] = Pal.AIR; }   // 부피 위로 솟은 자연 땅은 깎음
            for (int i = col.length - 1; i >= 0; i--) if (col[i] != Pal.AIR) return i + min;
            return g;
        }
        return road(x, z, col, g);
    }

    // ---------------------------------------------------------------- 도로 (부피 밖 → 시가지)
    /** 칸 → (높이 << 8 | 종류) · 종류 0 아스팔트 1 흰 점선 2 노랑 3 갓길 */
    private static volatile Map<Long, Integer> ROAD;
    public static final List<String> ROAD_LOG = new ArrayList<>();
    static long key(int x, int z) { return ((long) x << 32) ^ (z & 0xffffffffL); }

    private static int road(int x, int z, short[] col, int g) {
        Map<Long, Integer> m = ROAD;
        if (m == null) m = roads();
        Integer v = m.get(key(x, z));
        if (v == null) return g;
        int h2 = v >> 8, kind = v & 0xff, h = Math.floorDiv(h2, 2), min = CityPlan.MIN_Y;
        boolean half = (h2 & 1) != 0;
        short top = switch (kind) { case 1 -> Pal.LINE_W; case 2 -> Pal.LINE_Y; case 3 -> Pal.ic("minecraft:polished_andesite"); default -> Pal.ASPHALT; };
        short slab = switch (kind) { case 1 -> Pal.LINE_W_SLAB; case 2 -> Pal.LINE_Y_SLAB; case 3 -> Pal.ANDESITE_SLAB; default -> Pal.ASPHALT_SLAB; };
        for (int y = g + 1; y < h; y++) { int i = y - min; if (i >= 0 && i < col.length) col[i] = Pal.ic("minecraft:dirt"); }   // 낮은 곳은 흙으로 돋움
        int ti = h - min; if (ti >= 0 && ti < col.length) col[ti] = top;
        for (int y = h + 1; y <= Math.max(g, h) + 12; y++) { int i = y - min; if (i >= 0 && i < col.length) col[i] = Pal.AIR; }   // 위는 비움 (높은 땅 깎음)
        if (half && ti + 1 < col.length) col[ti + 1] = slab;                   // 반 칸 오르막 (턱 없이 걸어 오름)
        return half ? h + 1 : h;
    }

    private static synchronized Map<Long, Integer> roads() {
        if (ROAD != null) return ROAD;
        Map<Long, Integer> m = new HashMap<>();
        int sx = IcWorld.SITE_X, sz = IcWorld.SITE_Z, hs = originY() - 1;
        // T: 고속도로 북쪽 끝(부피 끝 z −41) → 북으로 z −70 → 서쪽 시가지 도로까지 (폭 26 · 4차로)
        int[] tEnd = cityRoad(sx + 166, sz - 70, -1);
        lay(m, new int[][]{{sx + 179, sz - 41}, {sx + 179, sz - 70}, {tEnd[0], sz - 70}}, 26, 2 * hs, 2 * tEnd[2], "T");
        // C: 고속도로 남쪽 끝(z 628) → 남으로 z 660 → 서쪽 시가지 도로까지 (폭 26)
        int[] cEnd = cityRoad(sx + 166, sz + 660, -1);
        lay(m, new int[][]{{sx + 179, sz + 628}, {sx + 179, sz + 660}, {cEnd[0], sz + 660}}, 26, 2 * hs, 2 * cEnd[2], "C");
        // P: 발전소 V-ex 도로 동쪽 끝(x 646) → 동 x 670 → 북 z −70 → 서쪽으로 T 도로 모퉁이와 만남 (폭 6)
        Integer tj = m.get(key(sx + 190, sz - 70));
        lay(m, new int[][]{{sx + 646, sz + 50}, {sx + 670, sz + 50}, {sx + 670, sz - 70}, {sx + 192, sz - 70}}, 6, 2 * hs, tj == null ? 2 * hs : tj >> 8, "P");
        // E: EMERCOM 도로 동쪽 끝(x 646) → 동 x 670 → 남 z 660 → 서쪽으로 C 도로 모퉁이와 만남 (폭 8)
        Integer cj = m.get(key(sx + 190, sz + 660));
        lay(m, new int[][]{{sx + 646, sz + 492}, {sx + 670, sz + 492}, {sx + 670, sz + 660}, {sx + 192, sz + 660}}, 8, 2 * hs, cj == null ? 2 * hs : cj >> 8, "E");
        ROAD = m;
        return m;
    }

    /** (x, z) 에서 dx 방향으로 가며 처음 만나는 시가지 도로 칸 → {x, z, 도로 윗면 높이} (없으면 4000칸 끝, 높이 = 그 자리 땅) */
    static int[] cityRoad(int x, int z, int dx) {
        Continent.Info in = new Continent.Info();
        for (int i = 0; i < 4000; i++, x += dx) {
            Places.City c = Places.settlement(x, z);
            if (c == null) continue;
            if (TownGen.urban(c, x, z) < 0.999 || !TownGen.inside(c, x, z)) continue;
            TownGen.Spot s = TownGen.spot(c, x, z);
            if (s.road) { ROAD_LOG.add("시가지 도로 " + c.en + " " + x + " " + z + " 높이 " + (CityPlan.GROUND + s.dy)); return new int[]{x + dx * 4, z, CityPlan.GROUND + s.dy}; }
        }
        Continent.info(x, z, in);
        ROAD_LOG.add("시가지 도로 못 찾음 — 4000칸 끝 " + x + " " + z);
        return new int[]{x, z, in.ground};
    }

    /** 꺾은선 도로를 칸 지도에 적음 — 높이(반 칸 단위 h2)는 자연 땅을 부드럽게 따라가되 처음(h2s) · 끝(h2e)에 정확히 맞춤, 반 칸은 3칸에 한 번까지 */
    static void lay(Map<Long, Integer> m, int[][] pts, int width, int h2s, int h2e, String name) {
        double total = 0; double[] cum = new double[pts.length];
        for (int i = 1; i < pts.length; i++) { total += Math.hypot(pts[i][0] - pts[i - 1][0], pts[i][1] - pts[i - 1][1]); cum[i] = total; }
        int N = (int) Math.ceil(total);
        double[] f = new double[N + 1];
        Continent.Info in = new Continent.Info();
        for (int i = 0; i <= N; i++) {                                         // 가운데선 땅 높이
            double s = Math.min(total, i); int sg = 1;
            while (sg < pts.length - 1 && cum[sg] < s) sg++;
            double L = Math.max(1e-9, cum[sg] - cum[sg - 1]), t = (s - cum[sg - 1]) / L;
            double px = pts[sg - 1][0] + t * (pts[sg][0] - pts[sg - 1][0]), pz = pts[sg - 1][1] + t * (pts[sg][1] - pts[sg - 1][1]);
            Continent.info((int) Math.floor(px), (int) Math.floor(pz), in);
            f[i] = 2.0 * in.ground;
        }
        double[] sm = new double[N + 1];
        for (int i = 0; i <= N; i++) { double a = 0; int c = 0; for (int k = Math.max(0, i - 15); k <= Math.min(N, i + 15); k++) { a += f[k]; c++; } sm[i] = a / c; }
        double rate = 1.0 / 3;
        double[] fw = new double[N + 1], bw = new double[N + 1];
        fw[0] = h2s; for (int i = 1; i <= N; i++) fw[i] = Math.max(fw[i - 1] - rate, Math.min(fw[i - 1] + rate, sm[i]));
        bw[N] = h2e; for (int i = N - 1; i >= 0; i--) bw[i] = Math.max(bw[i + 1] - rate, Math.min(bw[i + 1] + rate, sm[i]));
        int[] h2 = new int[N + 1];
        for (int i = 0; i <= N; i++) { double w = N == 0 ? 0 : (double) i / N; h2[i] = (int) Math.round(fw[i] * (1 - w) + bw[i] * w); }
        h2[0] = h2s; h2[N] = h2e;
        double r = width / 2.0; int n = 0;
        for (int sgi = 1; sgi < pts.length; sgi++) {
            int ax = pts[sgi - 1][0], az = pts[sgi - 1][1], bx = pts[sgi][0], bz = pts[sgi][1];
            double dx = bx - ax, dz = bz - az, L2 = Math.max(1e-9, dx * dx + dz * dz), L = Math.sqrt(L2);
            int x0 = (int) Math.floor(Math.min(ax, bx) - r - 1), x1 = (int) Math.ceil(Math.max(ax, bx) + r + 1);
            int z0 = (int) Math.floor(Math.min(az, bz) - r - 1), z1 = (int) Math.ceil(Math.max(az, bz) + r + 1);
            for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) {
                double cx = x + 0.5, cz = z + 0.5;
                double t = Math.max(0, Math.min(1, ((cx - ax) * dx + (cz - az) * dz) / L2));
                double px = ax + t * dx, pz = az + t * dz;
                double d = Math.hypot(cx - px, cz - pz);
                if (d > r) continue;
                double side = ((cx - ax) * dz - (cz - az) * dx) / L;                 // 가운데선에서 옆으로 (부호 있음)
                double s = cum[sgi - 1] + t * L;
                int hh = h2[Math.max(0, Math.min(N, (int) Math.round(s)))];
                int kind;
                if (width >= 20) {
                    double a = Math.abs(side);
                    kind = a < 1.0 ? 2 : (a >= 5.5 && a < 6.5 && ((int) s % 8) < 4) ? 1 : a > r - 0.8 ? 3 : 0;
                } else kind = Math.abs(side) < 0.75 && ((int) s % 8) < 4 ? 1 : 0;
                long k = key(x, z);
                Integer old = m.get(k);
                if (old == null || (old & 0xff) == 0 && kind != 0) m.put(k, (hh << 8) | kind);
                n++;
            }
        }
        int mx = 0; for (int i = 1; i <= N; i++) mx = Math.max(mx, Math.abs(h2[i] - h2[i - 1]));
        ROAD_LOG.add("도로 " + name + " 폭 " + width + " 길이 " + Math.round(total) + " 칸 " + n + " 높이(반 칸) " + h2s + "→" + h2e + " · 이웃 칸 최대 차 " + mx + "반 칸");
    }

    // ---------------------------------------------------------------- 오브젝트 (여러 칸 모델) — 청크마다
    private static volatile Map<Long, List<Object[]>> OBJ;
    private static synchronized Map<Long, List<Object[]>> objects() {
        if (OBJ != null) return OBJ;
        Map<Long, List<Object[]>> m = new HashMap<>();
        BlockPos o = origin();
        try (InputStream raw = IcGen.class.getResourceAsStream(com.example.encroach.EncroachConfig.useV15() ? "/data/encroach/interchange/objects_v15.txt" : "/data/encroach/interchange/objects.txt")) {
            for (String ln : new String(raw.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).split("\n")) {
                ln = ln.trim(); if (ln.isEmpty() || ln.startsWith("#")) continue;
                String[] f = ln.split(" ");
                IcBlocks.Entry e = IcBlocks.BY_KEY.get(f[0]);
                if (e == null) continue;
                Direction d = Direction.byName(f[4]); if (d == null) d = Direction.NORTH;
                BlockPos at = o.offset(Integer.parseInt(f[1]), Integer.parseInt(f[2]), Integer.parseInt(f[3]));
                IcBlocks.cells(at, d, e, Integer.parseInt(f[5]), (p, st) -> m.computeIfAbsent(ChunkPos.asLong(p.getX() >> 4, p.getZ() >> 4), k -> new ArrayList<>()).add(new Object[]{p.immutable(), st}));
            }
        } catch (Exception ex) { System.err.println("[ic] objects.txt 읽기 실패: " + ex); }
        OBJ = m;
        return m;
    }

    /** CityChunkGenerator.fillFromNoise 끝에서 부름 */
    public static void fillObjects(ChunkAccess chunk) {
        ChunkPos cp = chunk.getPos();
        if (!near(cp.getMiddleBlockX(), cp.getMiddleBlockZ())) return;
        if (!inVolume(cp.getMinBlockX(), cp.getMinBlockZ()) && !inVolume(cp.getMaxBlockX(), cp.getMaxBlockZ()) && !inVolume(cp.getMinBlockX(), cp.getMaxBlockZ()) && !inVolume(cp.getMaxBlockX(), cp.getMinBlockZ())) return;
        Map<Long, List<Object[]>> m = OBJ != null ? OBJ : objects();
        List<Object[]> list = m.get(cp.toLong());
        if (list == null) return;
        Heightmap oceanFloor = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        Heightmap surface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        for (Object[] a : list) {
            BlockPos p = (BlockPos) a[0]; BlockState st = (BlockState) a[1];
            if (p.getY() < chunk.getMinBuildHeight() || p.getY() >= chunk.getMaxBuildHeight()) continue;
            LevelChunkSection sec = chunk.getSection(chunk.getSectionIndex(p.getY()));
            sec.setBlockState(p.getX() & 15, p.getY() & 15, p.getZ() & 15, st, false);
            oceanFloor.update(p.getX() & 15, p.getY(), p.getZ() & 15, st);
            surface.update(p.getX() & 15, p.getY(), p.getZ() & 15, st);
        }
    }

    /** 사이트 부피에 걸친 청크: 바닐라 나무 · 풀 장식 · 마을 같은 구조물을 안 놓음 (사이트는 표대로만) */
    public static boolean blocksDecor(ChunkPos cp) {
        return inVolume(cp.getMinBlockX(), cp.getMinBlockZ()) || inVolume(cp.getMaxBlockX(), cp.getMaxBlockZ()) || inVolume(cp.getMinBlockX(), cp.getMaxBlockZ()) || inVolume(cp.getMaxBlockX(), cp.getMinBlockZ());
    }

    /** 천장 조명 자리 (전력 레버가 켜고 끔) */
    public static List<BlockPos> lamps() {
        if (!loaded) load();
        List<BlockPos> out = new ArrayList<>();
        int lid = -1;
        for (int i = 0; i < NAMES.length; i++) if (NAMES[i].startsWith("encroach:ic_ceiling_light")) lid = i;
        if (lid < 0) return out;
        int oy = originY();
        for (int vz = 0; vz < H; vz++) for (int vx = 0; vx < W; vx++) {
            int[] r = COLS[vz * W + vx]; if (r == null) continue;
            for (int k = 0; k < r.length; k += 3) if (r[k + 2] == lid)
                for (int y = r[k]; y < r[k] + r[k + 1]; y++) out.add(new BlockPos(OXW + X0 + vx, oy + Y0 + y, OZW + Z0 + vz));
        }
        return out;
    }
}
