package com.example.encroach.crow;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** 까마귀 우편 상태 (오버월드에 하나, 12/11): 표식 · 다음 표식 시각 · 사람별 거래 횟수(신뢰) · 거래 끊김 · 그날 안 파는 정보 */
public final class CrowData extends SavedData {
    public static final String NAME = "encroach_crow";

    public static final class Mark {
        public long pos; public int facing; public long born; public long night = -1;   // night = 정보상이 나온 밤 번호 (하룻밤 한 번)
        public long meetAt = -1; public UUID meetFor; public int stage; public boolean expired;
        public BlockPos pos() { return BlockPos.of(pos); }
    }
    public final List<Mark> marks = new ArrayList<>();
    public long next = -1;
    public final Map<UUID, Integer> trades = new HashMap<>();
    public final Map<UUID, Long> cut = new HashMap<>();
    /** "uuid|정보" → 그 정보를 안 파는 날 (값을 올렸는데 거절함) */
    public final Map<String, Long> refused = new HashMap<>();

    public static CrowData get(MinecraftServer s) {
        return s.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(CrowData::new, CrowData::load, null), NAME);
    }

    // ---------------------------------------------------------------- 신뢰도
    public enum Trust { STRANGER, KNOWN, REGULAR }
    public int trades(UUID p) { return trades.getOrDefault(p, 0); }
    public Trust trust(UUID p) { int n = trades(p); return n >= 8 ? Trust.REGULAR : n >= 3 ? Trust.KNOWN : Trust.STRANGER; }
    public void traded(UUID p) { trades.merge(p, 1, Integer::sum); setDirty(); }
    public boolean isCut(UUID p, long now) { Long u = cut.get(p); return u != null && now < u; }
    public void cutOff(UUID p, long now) { cut.put(p, now + CrowConfig.CUTOFF.get()); trades.put(p, 0); setDirty(); }
    public boolean refusedToday(UUID p, String info, long day) { Long d = refused.get(p + "|" + info); return d != null && d == day; }
    public void refuse(UUID p, String info, long day) { refused.put(p + "|" + info, day); setDirty(); }

    // ---------------------------------------------------------------- 저장
    private static CrowData load(CompoundTag t, HolderLookup.Provider r) {
        CrowData d = new CrowData();
        d.next = t.getLong("Next");
        ListTag ml = t.getList("Marks", Tag.TAG_COMPOUND);
        for (int i = 0; i < ml.size(); i++) {
            CompoundTag c = ml.getCompound(i); Mark m = new Mark();
            m.pos = c.getLong("Pos"); m.facing = c.getInt("Face"); m.born = c.getLong("Born"); m.night = c.getLong("Night"); m.stage = c.getInt("Stage"); m.expired = c.getBoolean("Exp");
            d.marks.add(m);
        }
        CompoundTag tr = t.getCompound("Trades"); for (String k : tr.getAllKeys()) d.trades.put(UUID.fromString(k), tr.getInt(k));
        CompoundTag cu = t.getCompound("Cut"); for (String k : cu.getAllKeys()) d.cut.put(UUID.fromString(k), cu.getLong(k));
        CompoundTag rf = t.getCompound("Refused"); for (String k : rf.getAllKeys()) d.refused.put(k, rf.getLong(k));
        return d;
    }
    @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) {
        t.putLong("Next", next);
        ListTag ml = new ListTag();
        for (Mark m : marks) {
            CompoundTag c = new CompoundTag();
            c.putLong("Pos", m.pos); c.putInt("Face", m.facing); c.putLong("Born", m.born); c.putLong("Night", m.night); c.putInt("Stage", m.stage); c.putBoolean("Exp", m.expired);
            ml.add(c);
        }
        t.put("Marks", ml);
        CompoundTag tr = new CompoundTag(); trades.forEach((k, v) -> tr.putInt(k.toString(), v)); t.put("Trades", tr);
        CompoundTag cu = new CompoundTag(); cut.forEach((k, v) -> cu.putLong(k.toString(), v)); t.put("Cut", cu);
        CompoundTag rf = new CompoundTag(); refused.forEach(rf::putLong); t.put("Refused", rf);
        return t;
    }
}
