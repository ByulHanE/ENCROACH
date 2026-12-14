package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.world.city.MapTiles;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingDeque;

/**
 * 측정기 지도 보기 (요구 #188): 단계 0 세계 그림 위에 확대할수록 더 선명한 타일(MapTiles)을 겹쳐 그림.
 * 타일은 따로 스레드 둘이 만들고(가장 최근에 요청한 것부터), 그리는 스레드가 한 프레임에 몇 장씩 텍스처로 올림.
 * 아직 안 된 칸은 아래 단계(더 흐린 그림)가 그대로 보여서 '점점 선명해짐'.
 */
public final class MapView {
    private MapView() {}
    static final ResourceLocation[] WORLD = {EncroachMod.id("textures/gui/world_terminal.png"), EncroachMod.id("textures/gui/world_terminal_1280.png"), EncroachMod.id("textures/gui/world_terminal_640.png")};
    record Key(int l, int x, int z) {}
    static final class Tile { volatile int[] px; ResourceLocation rl; DynamicTexture tex; long used; }
    static final Map<Key, Tile> TILES = new ConcurrentHashMap<>();
    static final LinkedBlockingDeque<Key> QUEUE = new LinkedBlockingDeque<>();
    static volatile Set<Key> WANTED = Set.of();
    static volatile Set<Integer> KNOWN = Set.of();
    static volatile int epoch;
    static int uploads, pending;
    static long frame;
    static {
        for (int i = 0; i < 2; i++) {
            Thread t = new Thread(MapView::work, "encroach-maptile-" + i);
            t.setDaemon(true); t.setPriority(Thread.MIN_PRIORITY + 1); t.start();
        }
    }
    static void work() {
        while (true) {
            try {
                Key k = QUEUE.takeFirst();
                Tile t = TILES.get(k);
                if (t == null || t.px != null) continue;
                if (!WANTED.contains(k)) { TILES.remove(k, t); continue; }      // 이미 화면 밖
                int ep = epoch;
                int[] px = MapTiles.tile(k.l(), k.x(), k.z(), KNOWN);
                if (ep != epoch) { TILES.remove(k, t); continue; }               // 그사이 해석한 도시가 바뀜
                t.px = px;
            } catch (InterruptedException e) { return; }
            catch (Throwable e) { org.slf4j.LoggerFactory.getLogger("encroach").warn("map tile failed", e); }
        }
    }
    /** 해석한 도시 목록이 바뀌면 타일을 다시 그림 */
    public static void setKnown(Set<Integer> s) {
        if (s.equals(KNOWN)) return;
        KNOWN = Set.copyOf(s); epoch++;
        for (Tile t : TILES.values()) release(t);
        TILES.clear(); QUEUE.clear();
    }
    static void release(Tile t) {
        if (t.rl != null) { Minecraft.getInstance().getTextureManager().release(t.rl); t.rl = null; t.tex = null; }
    }
    /** 준비된 타일의 텍스처 (그리는 스레드) */
    static ResourceLocation tex(Key k, boolean request, Set<Key> want) {
        Tile t = TILES.get(k);
        if (t == null) {
            if (!request) return null;
            t = new Tile(); TILES.put(k, t); QUEUE.addFirst(k);
        }
        t.used = frame;
        if (request) want.add(k);
        if (t.px == null) { if (request) pending++; return null; }
        if (t.rl == null) {
            if (uploads >= 8) { pending++; return null; }
            uploads++;
            NativeImage img = new NativeImage(MapTiles.T, MapTiles.T, false);
            int[] px = t.px;
            for (int j = 0; j < MapTiles.T; j++) for (int i = 0; i < MapTiles.T; i++) {
                int c = px[j * MapTiles.T + i];
                img.setPixelRGBA(i, j, 0xFF000000 | (c & 0xFF) << 16 | (c & 0xFF00) | (c >> 16 & 0xFF));
            }
            t.tex = new DynamicTexture(img);
            t.rl = EncroachMod.id("maptile/" + k.l() + "_" + k.x() + "_" + k.z() + "_" + epoch);
            Minecraft.getInstance().getTextureManager().register(t.rl, t.tex);
        }
        return t.rl;
    }
    static void evict() {
        if (TILES.size() < 700) return;
        TILES.entrySet().stream().filter(e -> e.getValue().px != null || e.getValue().used < frame - 2)
                .sorted((a, b) -> Long.compare(a.getValue().used, b.getValue().used)).limit(TILES.size() - 500)
                .forEach(e -> { release(e.getValue()); TILES.remove(e.getKey()); });
    }

    /**
     * 그리기: 화면(패널) 사각형 (rx, ry, rw, rh) 에 세계 (cx, cz) 가 가운데, 패널 한 칸 = mpp 미터. pxPerUnit = 실제 화면 픽셀 / 패널 칸.
     * 반환: 아직 그리는 중인 타일 수
     */
    public static int draw(GuiGraphics g, float rx, float ry, float rw, float rh, double cx, double cz, double mpp, double pxPerUnit) {
        frame++; uploads = 0; pending = 0;
        double wx0 = cx - rw / 2 * mpp, wz0 = cz - rh / 2 * mpp;
        double screenMpp = mpp / Math.max(0.5, pxPerUnit);
        // 단계 0: 세계 그림 (멀리 볼수록 작은 그림)
        double m0 = MapTiles.mpp(0);
        int wi = screenMpp > m0 * 3.5 ? 2 : screenMpp > m0 * 1.6 ? 1 : 0;
        Minecraft.getInstance().getTextureManager().getTexture(WORLD[wi]).setFilter(true, false);
        g.fill((int) rx, (int) ry, (int) (rx + rw), (int) (ry + rh), 0xFF061A22);
        quad(g, WORLD[wi], rx, ry, rw, rh, wx0, wz0, mpp, MapTiles.X0, MapTiles.Z0, MapTiles.X1 - (double) MapTiles.X0, MapTiles.Z1 - (double) MapTiles.Z0);
        // 목표 단계: 타일 한 픽셀 ≤ 화면 한 픽셀
        int L = (int) Math.ceil(Math.log(m0 / (screenMpp * 1.4)) / Math.log(2));          // 1.4배까지는 살짝 키워 씀 (타일 수 절반)
        L = Math.max(0, Math.min(MapTiles.MAX, L));
        Set<Key> want = new HashSet<>();
        for (int l = 1; l <= L; l++) {
            double tw = MapTiles.T * MapTiles.mpp(l);
            int tx0 = (int) Math.floor((wx0 - MapTiles.X0) / tw), tx1 = (int) Math.floor((wx0 + rw * mpp - MapTiles.X0) / tw);
            int tz0 = (int) Math.floor((wz0 - MapTiles.Z0) / tw), tz1 = (int) Math.floor((wz0 + rh * mpp - MapTiles.Z0) / tw);
            int maxT = MapTiles.BASE * (1 << l) / MapTiles.T;
            for (int tz = Math.max(0, tz0); tz <= Math.min(maxT - 1, tz1); tz++)
                for (int tx = Math.max(0, tx0); tx <= Math.min(maxT - 1, tx1); tx++) {
                    ResourceLocation rl = tex(new Key(l, tx, tz), l == L, want);
                    if (rl == null) continue;
                    quad(g, rl, rx, ry, rw, rh, wx0, wz0, mpp, MapTiles.X0 + tx * tw, MapTiles.Z0 + tz * tw, tw, tw);
                }
        }
        WANTED = want;
        evict();
        return pending;
    }

    /** 세계 사각형 (ax, az, aw, ah) 에 붙은 텍스처를 화면 사각형 안으로 잘라 그림 */
    static void quad(GuiGraphics g, ResourceLocation rl, float rx, float ry, float rw, float rh, double wx0, double wz0, double mpp,
                     double ax, double az, double aw, double ah) {
        double x0 = rx + (ax - wx0) / mpp, y0 = ry + (az - wz0) / mpp, x1 = x0 + aw / mpp, y1 = y0 + ah / mpp;
        double cx0 = Math.max(x0, rx), cy0 = Math.max(y0, ry), cx1 = Math.min(x1, rx + rw), cy1 = Math.min(y1, ry + rh);
        if (cx1 <= cx0 || cy1 <= cy0) return;
        float u0 = (float) ((cx0 - x0) / (x1 - x0)), u1 = (float) ((cx1 - x0) / (x1 - x0)), v0 = (float) ((cy0 - y0) / (y1 - y0)), v1 = (float) ((cy1 - y0) / (y1 - y0));
        RenderSystem.disableCull();
        RenderSystem.setShaderTexture(0, rl);
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        Matrix4f m = g.pose().last().pose();
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        b.addVertex(m, (float) cx0, (float) cy0, 0).setUv(u0, v0);
        b.addVertex(m, (float) cx0, (float) cy1, 0).setUv(u0, v1);
        b.addVertex(m, (float) cx1, (float) cy1, 0).setUv(u1, v1);
        b.addVertex(m, (float) cx1, (float) cy0, 0).setUv(u1, v0);
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.enableCull();
    }
    /** 색 삼각형들 (x, y 쌍 3개씩) */
    public static void tris(GuiGraphics g, int argb, float... xy) {
        RenderSystem.enableBlend(); RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        Matrix4f m = g.pose().last().pose();
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
        int a = argb >>> 24, r = argb >> 16 & 255, gg = argb >> 8 & 255, bl = argb & 255;
        for (int i = 0; i + 5 < xy.length; i += 6) {
            // 반시계로 맞춤 (뒷면 버림 방지)
            float ax = xy[i], ay = xy[i + 1], bx = xy[i + 2], by = xy[i + 3], cx = xy[i + 4], cy = xy[i + 5];
            if ((bx - ax) * (cy - ay) - (by - ay) * (cx - ax) > 0) { float tx = bx, ty = by; bx = cx; by = cy; cx = tx; cy = ty; }
            b.addVertex(m, ax, ay, 0).setColor(r, gg, bl, a); b.addVertex(m, bx, by, 0).setColor(r, gg, bl, a); b.addVertex(m, cx, cy, 0).setColor(r, gg, bl, a);
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.enableCull(); RenderSystem.disableBlend();
    }
}
