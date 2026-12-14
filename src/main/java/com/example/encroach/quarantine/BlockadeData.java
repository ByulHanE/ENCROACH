package com.example.encroach.quarantine;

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

/** 방역 봉쇄선 상태 (월드에 하나, 12/11) */
public final class BlockadeData extends SavedData {
    public static final String NAME = "encroach_blockade";
    public static final int NONE = 0, WARNED = 1, ACTIVE = 2;
    public int phase = NONE, cx, cz, radius;
    public long next = -1, startAt, endAt;
    /** 검문소: 통로 가운데 (아직 안 지었으면 built = false — 청크가 불러와지면 지음) */
    public final List<BlockPos> cps = new ArrayList<>();
    public final List<Boolean> built = new ArrayList<>();
    /** 이번 봉쇄로 놓은 블록 (끝나면 치움) · 끝났는데 청크가 안 불러와져 못 치운 블록 */
    public final List<Long> placed = new ArrayList<>(), leftover = new ArrayList<>();
    /** 이번 봉쇄의 병사 (검문소별) · 순찰 분대 */
    public final List<List<UUID>> guards = new ArrayList<>();
    public final List<UUID> patrol = new ArrayList<>();
    /** 검문을 통과한 사람 */
    public final Set<UUID> cleared = new HashSet<>();
    public int patrolLeg;
    /** 까마귀 우편이 미리 정해 판 다음 봉쇄 가운데 (12/11) */
    public boolean pre; public int preX, preZ;

    public static BlockadeData get(MinecraftServer s) {
        return s.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(BlockadeData::new, BlockadeData::load, null), NAME);
    }
    public boolean active() { return phase != NONE; }
    public boolean isGuard(UUID id) {
        if (patrol.contains(id)) return true;
        for (List<UUID> g : guards) if (g.contains(id)) return true;
        return false;
    }

    private static BlockadeData load(CompoundTag t, HolderLookup.Provider r) {
        BlockadeData d = new BlockadeData();
        d.phase = t.getInt("Phase"); d.cx = t.getInt("X"); d.cz = t.getInt("Z"); d.radius = t.getInt("R");
        d.next = t.getLong("Next"); d.startAt = t.getLong("Start"); d.endAt = t.getLong("End"); d.patrolLeg = t.getInt("Leg");
        d.pre = t.getBoolean("Pre"); d.preX = t.getInt("PreX"); d.preZ = t.getInt("PreZ");
        ListTag cl = t.getList("Cps", Tag.TAG_COMPOUND);
        for (int i = 0; i < cl.size(); i++) {
            CompoundTag c = cl.getCompound(i);
            d.cps.add(BlockPos.of(c.getLong("Pos"))); d.built.add(c.getBoolean("Built"));
            List<UUID> g = new ArrayList<>();
            ListTag gl = c.getList("Guards", Tag.TAG_INT_ARRAY);
            for (int k = 0; k < gl.size(); k++) g.add(NbtUtils.loadUUID(gl.get(k)));
            d.guards.add(g);
        }
        for (long v : t.getLongArray("Placed")) d.placed.add(v);
        for (long v : t.getLongArray("Leftover")) d.leftover.add(v);
        ListTag pl = t.getList("Patrol", Tag.TAG_INT_ARRAY);
        for (int k = 0; k < pl.size(); k++) d.patrol.add(NbtUtils.loadUUID(pl.get(k)));
        ListTag cr = t.getList("Cleared", Tag.TAG_INT_ARRAY);
        for (int k = 0; k < cr.size(); k++) d.cleared.add(NbtUtils.loadUUID(cr.get(k)));
        return d;
    }
    @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) {
        t.putInt("Phase", phase); t.putInt("X", cx); t.putInt("Z", cz); t.putInt("R", radius);
        t.putLong("Next", next); t.putLong("Start", startAt); t.putLong("End", endAt); t.putInt("Leg", patrolLeg);
        t.putBoolean("Pre", pre); t.putInt("PreX", preX); t.putInt("PreZ", preZ);
        ListTag cl = new ListTag();
        for (int i = 0; i < cps.size(); i++) {
            CompoundTag c = new CompoundTag();
            c.putLong("Pos", cps.get(i).asLong()); c.putBoolean("Built", built.get(i));
            ListTag gl = new ListTag();
            if (i < guards.size()) for (UUID u : guards.get(i)) gl.add(NbtUtils.createUUID(u));
            c.put("Guards", gl);
            cl.add(c);
        }
        t.put("Cps", cl);
        t.put("Placed", new LongArrayTag(placed));
        t.put("Leftover", new LongArrayTag(leftover));
        ListTag pl = new ListTag(); for (UUID u : patrol) pl.add(NbtUtils.createUUID(u)); t.put("Patrol", pl);
        ListTag cr = new ListTag(); for (UUID u : cleared) cr.add(NbtUtils.createUUID(u)); t.put("Cleared", cr);
        return t;
    }
    void clearRun() { cps.clear(); built.clear(); guards.clear(); patrol.clear(); cleared.clear(); placed.clear(); patrolLeg = 0; }
}
