package com.example.encroach.supply;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** 보급 이벤트 진행 상태 (오버월드에 하나, 12/9 · 63) */
public final class SupplyData extends SavedData {
    public static final String NAME = "encroach_supply";
    /** 0 없음 · 1 방송 뒤 카운트다운 · 2 낙하 중 · 3 착륙 */
    public static final int NONE = 0, COUNTDOWN = 1, FALLING = 2, LANDED = 3;

    public long next = -1;
    public int phase = NONE, tier, x, z, waves;
    public long dropAt, landedAt, expireAt;
    public boolean redMoon, said60, said30;
    public BlockPos crate;
    /** 까마귀 우편이 미리 정해 판 다음 투하 자리 (12/11) — 다음 방송이 이 자리로 */
    public boolean pre; public int preX, preZ;

    public static SupplyData get(MinecraftServer s) {
        return s.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(SupplyData::new, SupplyData::load, null), NAME);
    }
    private static SupplyData load(CompoundTag t, HolderLookup.Provider r) {
        SupplyData d = new SupplyData();
        d.next = t.getLong("next"); d.phase = t.getInt("phase"); d.tier = t.getInt("tier"); d.x = t.getInt("x"); d.z = t.getInt("z"); d.waves = t.getInt("waves");
        d.dropAt = t.getLong("dropAt"); d.landedAt = t.getLong("landedAt"); d.expireAt = t.getLong("expireAt");
        d.redMoon = t.getBoolean("redMoon"); d.said60 = t.getBoolean("said60"); d.said30 = t.getBoolean("said30");
        d.crate = t.contains("crate") ? BlockPos.of(t.getLong("crate")) : null;
        d.pre = t.getBoolean("pre"); d.preX = t.getInt("preX"); d.preZ = t.getInt("preZ");
        return d;
    }
    @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) {
        t.putLong("next", next); t.putInt("phase", phase); t.putInt("tier", tier); t.putInt("x", x); t.putInt("z", z); t.putInt("waves", waves);
        t.putLong("dropAt", dropAt); t.putLong("landedAt", landedAt); t.putLong("expireAt", expireAt);
        t.putBoolean("redMoon", redMoon); t.putBoolean("said60", said60); t.putBoolean("said30", said30);
        if (crate != null) t.putLong("crate", crate.asLong());
        t.putBoolean("pre", pre); t.putInt("preX", preX); t.putInt("preZ", preZ);
        return t;
    }
    public boolean active() { return phase != NONE; }
    public void clear(long next) { phase = NONE; crate = null; waves = 0; said60 = said30 = false; this.next = next; setDirty(); }
}
