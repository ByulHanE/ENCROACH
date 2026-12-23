package com.example.encroach.ic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 인터체인지를 세계에 딱 한 곳 — v10 (12/13): 고정 자리 · **월드가 만들어질 때 이미 있음** (IcGen 이 지형 열 · 청크 생성 때 놓음).
 * 필라델피아 동쪽 외곽(뉴저지 쪽) · 사이트 북서 모서리 X −72992, Z 85002 · 높이 = 그 자리 자연 땅 높이. 랜덤 · 확률 · 후보 여러 곳 없음.
 * 여기서는 예전 버전(v8 · v9)이 다른 자리에 지어 둔 기록이 있으면 그 자리를 되돌리기만 함 (세계에 한 곳).
 * 사이트 606 × 588 · 몰 로컬 (0,0) = 사이트 (256, 91) (허용목록 좌표기준 · ic_site.py 와 같음)
 */
public final class IcWorld extends SavedData {
    private static final String NAME = "encroach_interchange_world";
    public static final int SITE_W = 606, SITE_H = 588, LOCAL_X = 256, LOCAL_Z = 91, TRIGGER = 800;
    /** 고정 자리: 사이트 북서 모서리 (월드 좌표) */
    public static final int SITE_X = -72992, SITE_Z = 85002;

    private boolean started, done, road;
    private long origin;

    public static IcWorld get(ServerLevel l) {
        return l.getServer().overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(IcWorld::new, IcWorld::load, null), NAME);
    }
    private static IcWorld load(CompoundTag t, HolderLookup.Provider r) {
        IcWorld d = new IcWorld(); d.started = t.getBoolean("started"); d.done = t.getBoolean("done"); d.road = t.getBoolean("road"); d.origin = t.getLong("origin"); return d;
    }
    @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) {
        t.putBoolean("started", started); t.putBoolean("done", done); t.putBoolean("road", road); t.putLong("origin", origin); return t;
    }
    public void markDone(BlockPos o) { done = true; started = true; origin = o.asLong(); setDirty(); }
    public boolean done() { return done; }
    /** 잘못 지은 자리를 되돌린 뒤: 기록을 지워 다시 지어지게 */
    public void resetAfterClear() { started = false; done = false; road = false; origin = 0; setDirty(); }
    public void markRoad() { road = true; setDirty(); }
    public boolean started() { return started; }
    public BlockPos origin() { return BlockPos.of(origin); }

    // ---------------------------------------------------------------- 자리 (사이트 가운데) — 고정
    public static int[] place() { return new int[]{SITE_X + SITE_W / 2, SITE_Z + SITE_H / 2, 1, 0}; }
    /** 고정 자리에 맞게 지어진 기록인지 (몰 모서리 x · z) */
    static boolean atFixed(BlockPos o) { return o.getX() == SITE_X + LOCAL_X && o.getZ() == SITE_Z + LOCAL_Z; }

    // ---------------------------------------------------------------- v10: 월드 생성 때 미리 있음 (IcGen) — 여기서는 예전 버전이 지어 둔 것만 정리
    public static void onServerTick(ServerTickEvent.Post e) {
        ServerLevel l = e.getServer().overworld();
        if (l.getGameTime() % 100 != 37) return;
        IcWorld d = get(l);
        if (IcShell.busy()) return;
        if ((d.done || d.started) && !atFixed(d.origin())) { IcShell.startClear(l, d.origin()); return; }   // 예전 랜덤 자리 · 세계 바닥에 지은 것 → 되돌림 (세계에 한 곳)
    }

    public static String where(ServerLevel l) {
        int[] p = place(); IcWorld d = get(l);
        return "인터체인지 자리 (월드 생성 때 미리 있음): 가운데 " + p[0] + " " + p[1] + " · 몰 모서리 " + IcGen.origin().toShortString();
    }
}
