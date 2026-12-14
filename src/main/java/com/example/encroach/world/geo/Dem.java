package com.example.encroach.world.geo;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.image.Raster;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

/**
 * 북미 고도 자료 (data/encroach/continent/na_elev.png, tools/geo/na_dem.py 가 만듦).
 * 칸마다 T = 지표/수면 고도(m), D = 물 깊이(m, 육지 0). 바다와 이어진 물 = 바다(수면 0m),
 * 나머지 물 = 호수(수면 = 호숫가 가장 낮은 육지 고도).
 */
public final class Dem {
    private Dem() {}
    public static double lon0 = -170, lat1 = 78, step = 0.05;
    public static int W, H;
    static short[] T, D;
    static volatile boolean ready;
    static int LAKE_PX;

    static synchronized void load() {
        if (ready) return;
        try (InputStream png = open("na_elev.png"); InputStream txt = open("na_elev.txt")) {
            String[] p = new BufferedReader(new InputStreamReader(txt)).readLine().trim().split("\\s+");
            lon0 = Double.parseDouble(p[0]); lat1 = Double.parseDouble(p[1]); step = Double.parseDouble(p[2]);
            BufferedImage im = ImageIO.read(png);
            W = im.getWidth(); H = im.getHeight();
            Raster r = im.getRaster();
            int[] v = r.getPixels(0, 0, W, H, (int[]) null);
            int bands = r.getNumBands();
            T = new short[W * H]; D = new short[W * H];
            boolean[] water = new boolean[W * H];
            for (int i = 0; i < W * H; i++) {
                int b = v[i * bands];
                if (b < 32) { water[i] = true; double k = (31 - b) / 31.0; D[i] = (short) Math.max(2, Math.round(4000 * k * k)); }
                else T[i] = (short) Math.round((b - 32) * 30.0);
            }
            // 해발 위 호수 수면 (na_lake.png: 0 = 아님, 1+고도/30) — 오대호처럼 강으로 바다와 이어져도 제 수면 높이를 씀
            try (InputStream lk = open("na_lake.png")) {
                BufferedImage li = ImageIO.read(lk);
                if (li != null && li.getWidth() == W && li.getHeight() == H) {
                    Raster lr = li.getRaster(); int lb = lr.getNumBands();
                    int[] lv = lr.getPixels(0, 0, W, H, (int[]) null);
                    for (int i = 0; i < W * H; i++) {
                        int c = lv[i * lb];
                        if (c > 0 && water[i]) { T[i] = (short) ((c - 1) * 30); water[i] = false; LAKE_PX++; }
                    }
                }
            } catch (Exception e) { System.err.println("[encroach] lake map missing: " + e); }
            lakes(water);
        } catch (Exception e) {
            // 자료가 없으면 바다 위 평지
            W = H = 2; T = new short[4]; D = new short[4];
            System.err.println("[encroach] continent elevation data missing: " + e);
        }
        ready = true;
    }

    static InputStream open(String name) throws java.io.IOException {
        InputStream in = Dem.class.getResourceAsStream("/data/encroach/continent/" + name);
        if (in == null) in = new java.io.FileInputStream(System.getProperty("encroach.dem", "src/main/resources/data/encroach/continent") + "/" + name);
        return in;
    }

    /** 가장자리에서 이어진 물 = 바다(T=0). 나머지 물 덩어리는 호수: 수면 = 둘레 육지 최저 고도 */
    static void lakes(boolean[] water) {
        int n = W * H;
        int[] comp = new int[n];
        int[] q = new int[n];
        int id = 0;
        for (int s = 0; s < n; s++) {
            if (!water[s] || comp[s] != 0) continue;
            id++;
            int head = 0, tail = 0; q[tail++] = s; comp[s] = id;
            boolean edge = false; int shore = Integer.MAX_VALUE;
            while (head < tail) {
                int i = q[head++]; int x = i % W, y = i / W;
                if (x == 0 || y == 0 || x == W - 1 || y == H - 1) edge = true;
                for (int k = 0; k < 4; k++) {
                    int nx = x + (k == 0 ? 1 : k == 1 ? -1 : 0), ny = y + (k == 2 ? 1 : k == 3 ? -1 : 0);
                    if (nx < 0 || ny < 0 || nx >= W || ny >= H) continue;
                    int j = ny * W + nx;
                    if (water[j]) { if (comp[j] == 0) { comp[j] = id; q[tail++] = j; } }
                    else shore = Math.min(shore, T[j]);
                }
            }
            short level = (short) (edge || tail > 400000 || shore == Integer.MAX_VALUE ? 0 : Math.max(0, shore - 10));
            for (int k = 0; k < tail; k++) T[q[k]] = level;
        }
    }

    static int idx(int x, int y) { return Math.max(0, Math.min(H - 1, y)) * W + Math.max(0, Math.min(W - 1, x)); }

    /** 위경도 → [T, D] 쌍선형 */
    public static void sample(double lon, double lat, double[] out) {
        if (!ready) load();
        double px = (lon - lon0) / step - 0.5, py = (lat1 - lat) / step - 0.5;
        if (px < -2 || py < -2 || px > W + 1 || py > H + 1) { out[0] = 0; out[1] = 3000; return; }   // 자료 밖 = 먼바다
        int x = (int) Math.floor(px), y = (int) Math.floor(py);
        double fx = px - x, fy = py - y;
        int a = idx(x, y), b = idx(x + 1, y), c = idx(x, y + 1), d = idx(x + 1, y + 1);
        double w0 = (1 - fx) * (1 - fy), w1 = fx * (1 - fy), w2 = (1 - fx) * fy, w3 = fx * fy;
        out[0] = T[a] * w0 + T[b] * w1 + T[c] * w2 + T[d] * w3;
        out[1] = D[a] * w0 + D[b] * w1 + D[c] * w2 + D[d] * w3;
    }

    /** 고도 기울기(m / 칸) — 산악 정도. 이웃 칸 기울기를 쌍선형으로 섞어 칸 경계가 드러나지 않게 */
    public static double relief(double lon, double lat) {
        if (!ready) load();
        double px = (lon - lon0) / step - 0.5, py = (lat1 - lat) / step - 0.5;
        int x = (int) Math.floor(px), y = (int) Math.floor(py);
        double fx = px - x, fy = py - y;
        return g(x, y) * (1 - fx) * (1 - fy) + g(x + 1, y) * fx * (1 - fy) + g(x, y + 1) * (1 - fx) * fy + g(x + 1, y + 1) * fx * fy;
    }
    static double g(int x, int y) {
        int c = T[idx(x, y)];
        return Math.max(Math.max(Math.abs(T[idx(x + 1, y)] - c), Math.abs(T[idx(x - 1, y)] - c)), Math.max(Math.abs(T[idx(x, y + 1)] - c), Math.abs(T[idx(x, y - 1)] - c)));
    }
}
