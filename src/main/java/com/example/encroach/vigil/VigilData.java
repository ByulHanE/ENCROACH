package com.example.encroach.vigil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** 비질리아 '쉼터 방송' 상태 (오버월드에 하나, 12/12): 다음 방송 · 열린 쉼터 */
public final class VigilData extends SavedData {
    public static final String NAME = "encroach_vigil";
    /** 쉼터 단계: 문 열고 기다림 · 안내 중 · 문 닫힘(설교) · 거부(종 · 사슬 · 피 병) · 싸움 · 끝남(내려놓음) · 그날 문 닫음(그냥 돌아감) */
    public static final int OPEN = 0, GUIDE = 1, TRIAL = 2, RIOT = 3, FIGHT = 4, DONE = 5, SHUT = 6;
    /** 맡은 일 */
    public static final int PRIEST = 0, GUIDER = 1, KEEPER = 2, FOLLOWER = 3;

    public static final class Crew { public UUID id; public int kind; public long post; }
    public static final class Placed { public long pos; public CompoundTag old; }
    public static final class Shelter {
        public long id, door, out, altar, cage, stand; public int altarFace;     // door = 안쪽 문 칸 · out = 바깥 칸 · stand = 사제가 서는 자리(제단 앞)
        public long born, end; public float faith;
        public int state; public UUID prey; public long since;
        public boolean released, closedDoor;
        public final List<Placed> placed = new ArrayList<>();                    // 놓은 장식 (원래 블록과 함께 — 걷을 때 되돌림)
        public final List<Crew> crew = new ArrayList<>();
        public final List<UUID> caged = new ArrayList<>();                       // 우리 속 감염체
        public final Set<UUID> spared = new HashSet<>();                         // 내려놓고 풀려난 사람 (그날 다시 안 노림)
        public final List<Long> room = new ArrayList<>();                        // 안쪽 바닥 칸 (신도 자리 · 물러설 곳)
        public BlockPos door() { return BlockPos.of(door); }
        public BlockPos out() { return BlockPos.of(out); }
        public BlockPos altar() { return BlockPos.of(altar); }
        public BlockPos cage() { return BlockPos.of(cage); }
        public BlockPos stand() { return BlockPos.of(stand); }
    }
    public final List<Shelter> shelters = new ArrayList<>();
    public long next = -1, nextId = 1;

    public static VigilData get(MinecraftServer s) {
        return s.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(VigilData::new, VigilData::load, null), NAME);
    }
    public Shelter byId(long id) { for (Shelter h : shelters) if (h.id == id) return h; return null; }

    private static VigilData load(CompoundTag t, HolderLookup.Provider r) {
        VigilData d = new VigilData();
        d.next = t.getLong("Next"); d.nextId = Math.max(1, t.getLong("NextId"));
        ListTag hl = t.getList("Shelters", Tag.TAG_COMPOUND);
        for (int i = 0; i < hl.size(); i++) {
            CompoundTag c = hl.getCompound(i); Shelter h = new Shelter();
            h.id = c.getLong("Id"); h.door = c.getLong("Door"); h.out = c.getLong("Out"); h.altar = c.getLong("Altar"); h.cage = c.getLong("Cage"); h.stand = c.getLong("Stand");
            h.altarFace = c.getInt("AltarFace"); h.born = c.getLong("Born"); h.end = c.getLong("End"); h.faith = c.getFloat("Faith");
            h.state = c.getInt("State"); if (c.hasUUID("Prey")) h.prey = c.getUUID("Prey"); h.since = c.getLong("Since");
            h.released = c.getBoolean("Released"); h.closedDoor = c.getBoolean("ClosedDoor");
            ListTag pl = c.getList("Placed", Tag.TAG_COMPOUND);
            for (int j = 0; j < pl.size(); j++) { CompoundTag x = pl.getCompound(j); Placed p = new Placed(); p.pos = x.getLong("Pos"); p.old = x.getCompound("Old"); h.placed.add(p); }
            ListTag cr = c.getList("Crew", Tag.TAG_COMPOUND);
            for (int j = 0; j < cr.size(); j++) { CompoundTag x = cr.getCompound(j); Crew w = new Crew(); w.id = x.getUUID("Id"); w.kind = x.getInt("Kind"); w.post = x.getLong("Post"); h.crew.add(w); }
            ListTag cg = c.getList("Caged", Tag.TAG_INT_ARRAY); for (int j = 0; j < cg.size(); j++) h.caged.add(NbtUtils.loadUUID(cg.get(j)));
            ListTag sp = c.getList("Spared", Tag.TAG_INT_ARRAY); for (int j = 0; j < sp.size(); j++) h.spared.add(NbtUtils.loadUUID(sp.get(j)));
            for (long b : c.getLongArray("Room")) h.room.add(b);
            d.shelters.add(h);
        }
        return d;
    }
    @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) {
        t.putLong("Next", next); t.putLong("NextId", nextId);
        ListTag hl = new ListTag();
        for (Shelter h : shelters) {
            CompoundTag c = new CompoundTag();
            c.putLong("Id", h.id); c.putLong("Door", h.door); c.putLong("Out", h.out); c.putLong("Altar", h.altar); c.putLong("Cage", h.cage); c.putLong("Stand", h.stand);
            c.putInt("AltarFace", h.altarFace); c.putLong("Born", h.born); c.putLong("End", h.end); c.putFloat("Faith", h.faith);
            c.putInt("State", h.state); if (h.prey != null) c.putUUID("Prey", h.prey); c.putLong("Since", h.since);
            c.putBoolean("Released", h.released); c.putBoolean("ClosedDoor", h.closedDoor);
            ListTag pl = new ListTag();
            for (Placed p : h.placed) { CompoundTag x = new CompoundTag(); x.putLong("Pos", p.pos); x.put("Old", p.old); pl.add(x); }
            c.put("Placed", pl);
            ListTag cr = new ListTag();
            for (Crew w : h.crew) { CompoundTag x = new CompoundTag(); x.putUUID("Id", w.id); x.putInt("Kind", w.kind); x.putLong("Post", w.post); cr.add(x); }
            c.put("Crew", cr);
            ListTag cg = new ListTag(); for (UUID u : h.caged) cg.add(NbtUtils.createUUID(u)); c.put("Caged", cg);
            ListTag sp = new ListTag(); for (UUID u : h.spared) sp.add(NbtUtils.createUUID(u)); c.put("Spared", sp);
            c.put("Room", new LongArrayTag(h.room));
            hl.add(c);
        }
        t.put("Shelters", hl);
        return t;
    }
}
