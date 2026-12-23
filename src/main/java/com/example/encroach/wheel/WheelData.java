package com.example.encroach.wheel;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** 녹슨 바퀴 검문 상태 (오버월드에 하나, 12/12): 다음 검문 · 서 있는 검문소 · 못 치운 사람(다시 불러오면 사라짐) */
public final class WheelData extends SavedData {
    public static final String NAME = "encroach_wheel";

    public static final class Crew { public UUID id; public int kind; public long post; public float yaw; }
    public static final class Cp {
        public long id; public long center; public int axis; public int approach; public int width;
        public long born, end; public float mood;
        public final List<Long> blocks = new ArrayList<>();
        public final List<Long> raised = new ArrayList<>();                    // 팻말 밑에 한 칸으로 올린 반 블록 (걷을 때 되돌림)
        public final List<Crew> crew = new ArrayList<>();
        public UUID truck;
        public final Map<UUID, Long> paidDay = new HashMap<>();
        public final Map<UUID, Long> hostile = new HashMap<>();
        public final Set<UUID> dead = new HashSet<>();                           // 죽었거나(감염돼) 사라진 사람 — 다시 세우지 않음 (12/12)
        public BlockPos center() { return BlockPos.of(center); }
    }
    public final List<Cp> cps = new ArrayList<>();
    public long next = -1, nextId = 1;
    public final Set<UUID> retired = new HashSet<>();

    public static WheelData get(MinecraftServer s) {
        return s.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(WheelData::new, WheelData::load, null), NAME);
    }
    public Cp byId(long id) { for (Cp c : cps) if (c.id == id) return c; return null; }

    private static WheelData load(CompoundTag t, HolderLookup.Provider r) {
        WheelData d = new WheelData();
        d.next = t.getLong("Next"); d.nextId = Math.max(1, t.getLong("NextId"));
        ListTag cl = t.getList("Cps", Tag.TAG_COMPOUND);
        for (int i = 0; i < cl.size(); i++) {
            CompoundTag c = cl.getCompound(i); Cp p = new Cp();
            p.id = c.getLong("Id"); p.center = c.getLong("Center"); p.axis = c.getInt("Axis"); p.approach = c.getInt("App"); p.width = c.getInt("Width");
            p.born = c.getLong("Born"); p.end = c.getLong("End"); p.mood = c.getFloat("Mood");
            for (long b : c.getLongArray("Blocks")) p.blocks.add(b);
            for (long b : c.getLongArray("Raised")) p.raised.add(b);
            ListTag cr = c.getList("Crew", Tag.TAG_COMPOUND);
            for (int j = 0; j < cr.size(); j++) { CompoundTag x = cr.getCompound(j); Crew w = new Crew(); w.id = x.getUUID("Id"); w.kind = x.getInt("Kind"); w.post = x.getLong("Post"); w.yaw = x.getFloat("Yaw"); p.crew.add(w); }
            if (c.hasUUID("Truck")) p.truck = c.getUUID("Truck");
            CompoundTag pd = c.getCompound("Paid"); for (String k : pd.getAllKeys()) p.paidDay.put(UUID.fromString(k), pd.getLong(k));
            CompoundTag ho = c.getCompound("Hostile"); for (String k : ho.getAllKeys()) p.hostile.put(UUID.fromString(k), ho.getLong(k));
            ListTag dl = c.getList("Dead", Tag.TAG_INT_ARRAY); for (int j = 0; j < dl.size(); j++) p.dead.add(net.minecraft.nbt.NbtUtils.loadUUID(dl.get(j)));
            d.cps.add(p);
        }
        ListTag rl = t.getList("Retired", Tag.TAG_INT_ARRAY);
        for (int i = 0; i < rl.size(); i++) d.retired.add(net.minecraft.nbt.NbtUtils.loadUUID(rl.get(i)));
        return d;
    }
    @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) {
        t.putLong("Next", next); t.putLong("NextId", nextId);
        ListTag cl = new ListTag();
        for (Cp p : cps) {
            CompoundTag c = new CompoundTag();
            c.putLong("Id", p.id); c.putLong("Center", p.center); c.putInt("Axis", p.axis); c.putInt("App", p.approach); c.putInt("Width", p.width);
            c.putLong("Born", p.born); c.putLong("End", p.end); c.putFloat("Mood", p.mood);
            c.put("Blocks", new LongArrayTag(p.blocks));
            c.put("Raised", new LongArrayTag(p.raised));
            ListTag cr = new ListTag();
            for (Crew w : p.crew) { CompoundTag x = new CompoundTag(); x.putUUID("Id", w.id); x.putInt("Kind", w.kind); x.putLong("Post", w.post); x.putFloat("Yaw", w.yaw); cr.add(x); }
            c.put("Crew", cr);
            if (p.truck != null) c.putUUID("Truck", p.truck);
            CompoundTag pd = new CompoundTag(); p.paidDay.forEach((k, v) -> pd.putLong(k.toString(), v)); c.put("Paid", pd);
            CompoundTag ho = new CompoundTag(); p.hostile.forEach((k, v) -> ho.putLong(k.toString(), v)); c.put("Hostile", ho);
            ListTag dl = new ListTag(); for (UUID u : p.dead) dl.add(net.minecraft.nbt.NbtUtils.createUUID(u)); c.put("Dead", dl);
            cl.add(c);
        }
        t.put("Cps", cl);
        ListTag rl = new ListTag(); for (UUID u : retired) rl.add(net.minecraft.nbt.NbtUtils.createUUID(u)); t.put("Retired", rl);
        return t;
    }
}
