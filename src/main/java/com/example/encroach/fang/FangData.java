package com.example.encroach.fang;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** 굶주린 송곳니 사냥터 상태 (오버월드에 하나, 12/12): 다음 사냥 · 열린 사냥터 · 못 치운 사람 */
public final class FangData extends SavedData {
    public static final String NAME = "encroach_fang";
    /** 사냥터 단계 */
    public static final int WAIT = 0, HUNT = 1, CAUGHT = 2, RUSH = 3, DONE = 4;

    public static final class Crew { public UUID id; public int kind; public long post; }
    public static final class Hunt {
        public long id, crate, drum, bait; public float dir;                     // dir = 덫이 있는 쪽 (라디안)
        public long born, end; public float hunger;
        public int state; public UUID prey; public long since; public boolean opened, horned;
        public final List<Long> blocks = new ArrayList<>();                      // 놓은 것 전부 (걷을 때)
        public final List<Long> traps = new ArrayList<>();                       // 덫 자리
        public final Set<Long> sprung = new HashSet<>();                         // 걸려서 닫힌(사라진) 덫 — 부순 것과 구분
        public final List<Crew> crew = new ArrayList<>();
        public final Set<UUID> spared = new HashSet<>();                         // 내놓고 풀려난 사람 (그날 밤 다시 안 노림)
        public BlockPos crate() { return BlockPos.of(crate); }
    }
    public final List<Hunt> hunts = new ArrayList<>();
    public long next = -1, nextId = 1;
    public final Set<UUID> retired = new HashSet<>();

    public static FangData get(MinecraftServer s) {
        return s.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(FangData::new, FangData::load, null), NAME);
    }
    public Hunt byId(long id) { for (Hunt h : hunts) if (h.id == id) return h; return null; }

    private static FangData load(CompoundTag t, HolderLookup.Provider r) {
        FangData d = new FangData();
        d.next = t.getLong("Next"); d.nextId = Math.max(1, t.getLong("NextId"));
        ListTag hl = t.getList("Hunts", Tag.TAG_COMPOUND);
        for (int i = 0; i < hl.size(); i++) {
            CompoundTag c = hl.getCompound(i); Hunt h = new Hunt();
            h.id = c.getLong("Id"); h.crate = c.getLong("Crate"); h.drum = c.getLong("Drum"); h.bait = c.getLong("Bait"); h.dir = c.getFloat("Dir");
            h.born = c.getLong("Born"); h.end = c.getLong("End"); h.hunger = c.getFloat("Hunger");
            h.state = c.getInt("State"); if (c.hasUUID("Prey")) h.prey = c.getUUID("Prey"); h.since = c.getLong("Since");
            h.opened = c.getBoolean("Opened"); h.horned = c.getBoolean("Horned");
            for (long b : c.getLongArray("Blocks")) h.blocks.add(b);
            for (long b : c.getLongArray("Traps")) h.traps.add(b);
            for (long b : c.getLongArray("Sprung")) h.sprung.add(b);
            ListTag cr = c.getList("Crew", Tag.TAG_COMPOUND);
            for (int j = 0; j < cr.size(); j++) { CompoundTag x = cr.getCompound(j); Crew w = new Crew(); w.id = x.getUUID("Id"); w.kind = x.getInt("Kind"); w.post = x.getLong("Post"); h.crew.add(w); }
            ListTag sp = c.getList("Spared", Tag.TAG_INT_ARRAY);
            for (int j = 0; j < sp.size(); j++) h.spared.add(net.minecraft.nbt.NbtUtils.loadUUID(sp.get(j)));
            d.hunts.add(h);
        }
        ListTag rl = t.getList("Retired", Tag.TAG_INT_ARRAY);
        for (int i = 0; i < rl.size(); i++) d.retired.add(net.minecraft.nbt.NbtUtils.loadUUID(rl.get(i)));
        return d;
    }
    @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) {
        t.putLong("Next", next); t.putLong("NextId", nextId);
        ListTag hl = new ListTag();
        for (Hunt h : hunts) {
            CompoundTag c = new CompoundTag();
            c.putLong("Id", h.id); c.putLong("Crate", h.crate); c.putLong("Drum", h.drum); c.putLong("Bait", h.bait); c.putFloat("Dir", h.dir);
            c.putLong("Born", h.born); c.putLong("End", h.end); c.putFloat("Hunger", h.hunger);
            c.putInt("State", h.state); if (h.prey != null) c.putUUID("Prey", h.prey); c.putLong("Since", h.since);
            c.putBoolean("Opened", h.opened); c.putBoolean("Horned", h.horned);
            c.put("Blocks", new LongArrayTag(h.blocks)); c.put("Traps", new LongArrayTag(h.traps)); c.put("Sprung", new LongArrayTag(new ArrayList<>(h.sprung)));
            ListTag cr = new ListTag();
            for (Crew w : h.crew) { CompoundTag x = new CompoundTag(); x.putUUID("Id", w.id); x.putInt("Kind", w.kind); x.putLong("Post", w.post); cr.add(x); }
            c.put("Crew", cr);
            ListTag sp = new ListTag(); for (UUID u : h.spared) sp.add(net.minecraft.nbt.NbtUtils.createUUID(u)); c.put("Spared", sp);
            hl.add(c);
        }
        t.put("Hunts", hl);
        ListTag rl = new ListTag(); for (UUID u : retired) rl.add(net.minecraft.nbt.NbtUtils.createUUID(u)); t.put("Retired", rl);
        return t;
    }
}
