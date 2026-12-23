package com.example.encroach.horde;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** 블러드 문 상태 (오버월드에 하나, data/encroach_bloodmoon.dat). */
public final class BloodMoonData extends SavedData {
    public static final String NAME = "encroach_bloodmoon";

    public boolean active;
    public long endTime;
    public long lastRollDay = -1;
    public long nextBuff;     // 다음 감염체 강화 적용 시각
    public long nextTrickle;  // 다음 상시 스폰 시각

    public static BloodMoonData get(MinecraftServer s) {
        return s.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(BloodMoonData::new, BloodMoonData::load, null), NAME);
    }

    private static BloodMoonData load(CompoundTag t, HolderLookup.Provider r) {
        BloodMoonData d = new BloodMoonData();
        d.active = t.getBoolean("Active");
        d.endTime = t.getLong("End");
        d.lastRollDay = t.contains("LastRoll") ? t.getLong("LastRoll") : -1;
        return d;
    }

    @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) {
        t.putBoolean("Active", active);
        t.putLong("End", endTime);
        t.putLong("LastRoll", lastRollDay);
        return t;
    }
}
