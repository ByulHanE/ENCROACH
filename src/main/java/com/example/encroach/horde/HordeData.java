package com.example.encroach.horde;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** 호드 진행 상태 (오버월드에 하나, data/encroach_horde.dat). */
public final class HordeData extends SavedData {
    public static final String NAME = "encroach_horde";
    public static final int KIND_PERIODIC = 0, KIND_BLOODMOON = 1, KIND_PLAYER = 2;

    public boolean active;
    public int kind;
    public long endTime;        // 이 게임시각이 되면 호드 종료
    public long nextWave;       // 다음 웨이브 게임시각
    public int wavesLeft;
    public int stageSnapshot;   // 이번 호드가 쓰는 잠식 단계 (시작 시 고정)
    public long lastPeriodicDay = -1;   // 마지막으로 정기 호드가 터진 '일수'(중복 방지)

    public static HordeData get(MinecraftServer s) {
        return s.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(HordeData::new, HordeData::load, null), NAME);
    }

    private static HordeData load(CompoundTag t, HolderLookup.Provider r) {
        HordeData d = new HordeData();
        d.active = t.getBoolean("Active");
        d.kind = t.getInt("Kind");
        d.endTime = t.getLong("End");
        d.nextWave = t.getLong("NextWave");
        d.wavesLeft = t.getInt("Waves");
        d.stageSnapshot = t.getInt("Stage");
        d.lastPeriodicDay = t.contains("LastDay") ? t.getLong("LastDay") : -1;
        return d;
    }

    @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) {
        t.putBoolean("Active", active);
        t.putInt("Kind", kind);
        t.putLong("End", endTime);
        t.putLong("NextWave", nextWave);
        t.putInt("Waves", wavesLeft);
        t.putInt("Stage", stageSnapshot);
        t.putLong("LastDay", lastPeriodicDay);
        return t;
    }
}
