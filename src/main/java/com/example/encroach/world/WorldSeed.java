package com.example.encroach.world;

import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

/**
 * v4: 세계 시드 (아르케 제약 자리처럼 세계마다 달라야 하는 것). 서버가 세계를 만들기 전에(ServerAboutToStart) 정해짐.
 * 시드가 바뀌면(다른 세계를 열면) 그 시드로 정한 자리들을 다시 계산.
 */
public final class WorldSeed {
    private WorldSeed() {}
    private static volatile long seed = 0;
    private static volatile int gen = 0;
    public static long get() { return seed; }
    /** 시드가 바뀔 때마다 1씩 오름 (캐시 무효화용) */
    public static int generation() { return gen; }
    public static void set(long s) { if (s != seed || gen == 0) { seed = s; gen++; } }

    public static void onAboutToStart(ServerAboutToStartEvent e) {
        set(e.getServer().getWorldData().worldGenOptions().seed());
    }
}
