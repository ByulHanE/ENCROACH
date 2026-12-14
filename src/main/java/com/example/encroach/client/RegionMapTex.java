package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.world.city.RegionMap;
import com.example.encroach.world.geo.Places;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 지역 지도 그림 (요구 #187) — 클라에서 세계 생성기(RegionMap)로 도시 지도를 그려 텍스처로 둠. 처음 한 번만 따로 스레드에서 (큰 도시 2~4초).
 * 서버와 같은 북미 고정 지형이라 통신할 필요 없음. 측정기 [F3] · 업로드 동작의 화면 · 업로드 창이 같이 씀.
 */
public final class RegionMapTex {
    private RegionMapTex() {}
    public static final class Entry {
        public volatile RegionMap.Result res; volatile boolean failed; ResourceLocation rl;
        public float progress() { return res != null ? 1 : 0; }
    }
    static final Map<Integer, Entry> CACHE = new ConcurrentHashMap<>();
    static final ExecutorService EX = Executors.newSingleThreadExecutor(r -> { Thread t = new Thread(r, "encroach-regionmap"); t.setDaemon(true); t.setPriority(Thread.MIN_PRIORITY + 1); return t; });

    /** 지도 자료 (없으면 만들기 시작하고 null) */
    public static Entry entry(int city) {
        if (city < 0) return null;
        return CACHE.computeIfAbsent(city, id -> {
            Entry e = new Entry();
            EX.submit(() -> {
                try { Places.City c = RegionMap.city(id); if (c == null) { e.failed = true; return; } e.res = RegionMap.render(c); }
                catch (Throwable ex) { e.failed = true; org.slf4j.LoggerFactory.getLogger("encroach").warn("region map {} failed", id, ex); }
            });
            return e;
        });
    }
    public static RegionMap.Result result(int city) { Entry e = entry(city); return e == null ? null : e.res; }
    /** 텍스처 (그리는 스레드에서만): 아직이면 null */
    public static ResourceLocation texture(int city) {
        Entry e = entry(city);
        if (e == null || e.res == null) return null;
        if (e.rl == null) {
            RegionMap.Result r = e.res;
            NativeImage img = new NativeImage(r.n, r.n, false);
            for (int j = 0; j < r.n; j++) for (int i = 0; i < r.n; i++) {
                int c = r.argb[j * r.n + i];
                img.setPixelRGBA(i, j, 0xFF000000 | (c & 0xFF) << 16 | (c & 0xFF00) | (c >> 16 & 0xFF));   // ARGB → ABGR
            }
            DynamicTexture dt = new DynamicTexture(img);
            ResourceLocation rl = EncroachMod.id("regionmap/" + city);
            Minecraft.getInstance().getTextureManager().register(rl, dt);
            dt.setFilter(true, false);
            e.rl = rl;
        }
        return e.rl;
    }
}
