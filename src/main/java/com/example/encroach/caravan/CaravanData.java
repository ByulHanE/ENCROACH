package com.example.encroach.caravan;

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

/** 캐러밴 장터 진행 상태 (오버월드에 하나, 12/10 · 76) */
public final class CaravanData extends SavedData {
    public static final String NAME = "encroach_caravan";
    /** 0 없음 · 1 예고 방송 뒤 (개장 기다림) · 2 영업 중 · 3 철수 중 */
    public static final int NONE = 0, ANNOUNCED = 1, OPEN = 2, CLOSING = 3;

    public long next = -1;
    public int phase = NONE, x, z, faceX, faceZ, cx, cy, cz, facing;
    public long openAt, closeAt, removeAt, goneAt, armedAt = -1;
    public boolean warned, keepCart, redMoonSeen, markup, armedDone, aborted;
    public UUID merchant;
    public final List<UUID> guards = new ArrayList<>(), armed = new ArrayList<>();
    public final List<BlockPos> blocks = new ArrayList<>(), pending = new ArrayList<>();
    public final List<Long> raids = new ArrayList<>();
    public final Map<UUID, Integer> bans = new HashMap<>(), tamper = new HashMap<>();
    public final Set<UUID> discount = new HashSet<>(), greeted = new HashSet<>(), talked = new HashSet<>();
    /** 상인 이름 (월드에 한 번 정해짐 — 같은 상인이 매번 돌아옴) · 사람별 만난 횟수(대화한 장 수) */
    public String merchantName = "";
    public final Map<UUID, Integer> visits = new HashMap<>();
    /** 까마귀 우편이 미리 정해 판 다음 장터 자리 (12/11) */
    public boolean pre; public int preX, preZ;

    public static CaravanData get(MinecraftServer s) {
        return s.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(CaravanData::new, CaravanData::load, null), NAME);
    }
    private static List<UUID> uuids(ListTag t) { List<UUID> l = new ArrayList<>(); for (Tag e : t) l.add(net.minecraft.nbt.NbtUtils.loadUUID(e)); return l; }
    private static ListTag uuids(java.util.Collection<UUID> l) { ListTag t = new ListTag(); for (UUID u : l) t.add(net.minecraft.nbt.NbtUtils.createUUID(u)); return t; }
    private static long[] pos(List<BlockPos> l) { return l.stream().mapToLong(BlockPos::asLong).toArray(); }
    private static void pos(long[] a, List<BlockPos> l) { for (long v : a) l.add(BlockPos.of(v)); }

    private static CaravanData load(CompoundTag t, HolderLookup.Provider r) {
        CaravanData d = new CaravanData();
        d.next = t.getLong("next"); d.phase = t.getInt("phase"); d.x = t.getInt("x"); d.z = t.getInt("z"); d.faceX = t.getInt("faceX"); d.faceZ = t.getInt("faceZ");
        d.cx = t.getInt("cx"); d.cy = t.getInt("cy"); d.cz = t.getInt("cz"); d.facing = t.getInt("facing");
        d.openAt = t.getLong("openAt"); d.closeAt = t.getLong("closeAt"); d.removeAt = t.getLong("removeAt"); d.goneAt = t.getLong("goneAt"); d.armedAt = t.getLong("armedAt");
        d.warned = t.getBoolean("warned"); d.keepCart = t.getBoolean("keepCart"); d.redMoonSeen = t.getBoolean("redMoonSeen"); d.markup = t.getBoolean("markup");
        d.armedDone = t.getBoolean("armedDone"); d.aborted = t.getBoolean("aborted");
        if (t.hasUUID("merchant")) d.merchant = t.getUUID("merchant");
        d.guards.addAll(uuids(t.getList("guards", Tag.TAG_INT_ARRAY))); d.armed.addAll(uuids(t.getList("armed", Tag.TAG_INT_ARRAY)));
        pos(t.getLongArray("blocks"), d.blocks); pos(t.getLongArray("pending"), d.pending);
        for (long v : t.getLongArray("raids")) d.raids.add(v);
        CompoundTag b = t.getCompound("bans"); for (String k : b.getAllKeys()) d.bans.put(UUID.fromString(k), b.getInt(k));
        CompoundTag m = t.getCompound("tamper"); for (String k : m.getAllKeys()) d.tamper.put(UUID.fromString(k), m.getInt(k));
        d.discount.addAll(uuids(t.getList("discount", Tag.TAG_INT_ARRAY))); d.greeted.addAll(uuids(t.getList("greeted", Tag.TAG_INT_ARRAY)));
        d.talked.addAll(uuids(t.getList("talked", Tag.TAG_INT_ARRAY)));
        d.merchantName = t.getString("merchantName");
        CompoundTag v = t.getCompound("visits"); for (String k : v.getAllKeys()) d.visits.put(UUID.fromString(k), v.getInt(k));
        d.pre = t.getBoolean("pre"); d.preX = t.getInt("preX"); d.preZ = t.getInt("preZ");
        return d;
    }
    @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) {
        t.putLong("next", next); t.putInt("phase", phase); t.putInt("x", x); t.putInt("z", z); t.putInt("faceX", faceX); t.putInt("faceZ", faceZ);
        t.putInt("cx", cx); t.putInt("cy", cy); t.putInt("cz", cz); t.putInt("facing", facing);
        t.putLong("openAt", openAt); t.putLong("closeAt", closeAt); t.putLong("removeAt", removeAt); t.putLong("goneAt", goneAt); t.putLong("armedAt", armedAt);
        t.putBoolean("warned", warned); t.putBoolean("keepCart", keepCart); t.putBoolean("redMoonSeen", redMoonSeen); t.putBoolean("markup", markup);
        t.putBoolean("armedDone", armedDone); t.putBoolean("aborted", aborted);
        if (merchant != null) t.putUUID("merchant", merchant);
        t.put("guards", uuids(guards)); t.put("armed", uuids(armed));
        t.put("blocks", new LongArrayTag(pos(blocks))); t.put("pending", new LongArrayTag(pos(pending)));
        t.put("raids", new LongArrayTag(raids.stream().mapToLong(Long::longValue).toArray()));
        CompoundTag b = new CompoundTag(); bans.forEach((k, v) -> b.putInt(k.toString(), v)); t.put("bans", b);
        CompoundTag m = new CompoundTag(); tamper.forEach((k, v) -> m.putInt(k.toString(), v)); t.put("tamper", m);
        t.put("discount", uuids(discount)); t.put("greeted", uuids(greeted)); t.put("talked", uuids(talked));
        t.putString("merchantName", merchantName);
        CompoundTag v = new CompoundTag(); visits.forEach((k, n) -> v.putInt(k.toString(), n)); t.put("visits", v);
        t.putBoolean("pre", pre); t.putInt("preX", preX); t.putInt("preZ", preZ);
        return t;
    }
    public boolean active() { return phase != NONE; }
}
