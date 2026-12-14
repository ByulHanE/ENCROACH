package com.example.encroach.rep;

import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 국가 세력 평판 (12/10 · 77, 「잠식 캐러밴 상인 대화 · 임무 · 약탈 기획서」) — 플레이어마다 −100~+100, 처음 0.
 * 경찰 · 방역군 · 시민 · 모든 상인이 같은 값을 봄.
 *  적대(−60 이하): 모든 상인 거래 거절 · 국가 순찰대가 보자마자 적대(수배와 같음, 시간이 지나도 안 풀림)
 *  불신(−59~−30): 상인 값 +25% · 캐러밴 임무 안 줌 / 중립 / 신뢰(+30~+59): 값 −10% / 동료(+60 이상): 값 −20%
 *  음수 평판은 마크 하루마다 +1 씩 0 쪽으로 돌아옴.
 */
public final class Reputation extends SavedData {
    public static final String NAME = "encroach_reputation";
    public enum Level {
        HOSTILE(-100, "hostile", ChatFormatting.DARK_RED), DISTRUST(-59, "distrust", ChatFormatting.GOLD), NEUTRAL(-29, "neutral", ChatFormatting.GRAY),
        TRUST(30, "trust", ChatFormatting.GREEN), ALLY(60, "ally", ChatFormatting.AQUA);
        public final int from; public final String id; public final ChatFormatting color;
        Level(int from, String id, ChatFormatting c) { this.from = from; this.id = id; this.color = c; }
        public Component label() { return Component.translatable("rep.encroach.level." + id).withStyle(color); }
        public static Level of(int v) { Level l = HOSTILE; for (Level x : values()) if (v >= x.from) l = x; return l; }
        /** 사는 값 배율 */
        public float priceMul() { return switch (this) { case DISTRUST -> 1.25F; case TRUST -> 0.9F; case ALLY -> 0.8F; default -> 1F; }; }
    }

    private final Map<UUID, Integer> rep = new HashMap<>();
    private long lastDay = -1;
    private static final Map<String, Long> COOLDOWN = new HashMap<>();

    public static Reputation get(MinecraftServer s) {
        return s.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Reputation::new, Reputation::load, null), NAME);
    }
    private static Reputation load(CompoundTag t, HolderLookup.Provider r) {
        Reputation d = new Reputation();
        CompoundTag m = t.getCompound("rep"); for (String k : m.getAllKeys()) d.rep.put(UUID.fromString(k), m.getInt(k));
        d.lastDay = t.getLong("lastDay");
        return d;
    }
    @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) {
        CompoundTag m = new CompoundTag(); rep.forEach((k, v) -> m.putInt(k.toString(), v)); t.put("rep", m); t.putLong("lastDay", lastDay);
        return t;
    }

    // ---------------------------------------------------------------- 읽기
    public static int value(Player p) {
        if (!(p.level() instanceof ServerLevel sl)) return 0;
        return get(sl.getServer()).rep.getOrDefault(p.getUUID(), 0);
    }
    public static Level level(Player p) { return Level.of(value(p)); }
    public static boolean hostile(Player p) { return p.level() instanceof ServerLevel && !p.isCreative() && !p.isSpectator() && level(p) == Level.HOSTILE; }

    // ---------------------------------------------------------------- 바꾸기 (채팅에 알림: '국가 세력 평판 18 → 24 (중립 · 신뢰까지 6)')
    public static void set(ServerPlayer p, int v) {
        Reputation d = get(p.server);
        int before = d.rep.getOrDefault(p.getUUID(), 0), after = Math.max(-100, Math.min(100, v));
        if (after == before) return;
        d.rep.put(p.getUUID(), after); d.setDirty();
        Level l = Level.of(after);
        Component tail = l.label();
        Level next = null; for (Level x : Level.values()) if (x.from > after) { next = x; break; }
        if (next != null && after >= 0) tail = Component.empty().append(l.label()).append(Component.translatable("rep.encroach.next", next.label(), next.from - after));
        p.sendSystemMessage(Component.translatable("rep.encroach.changed", before, after, tail).withStyle(after > before ? ChatFormatting.GREEN : ChatFormatting.RED));
    }
    public static void add(ServerPlayer p, int delta) { if (!p.isCreative() && !p.isSpectator() && delta != 0) set(p, value(p) + delta); }
    /** 같은 일(key)로 cd 틱 안에 여러 번 바뀌지 않게 (한 대상을 여러 번 때림 등) */
    public static void add(ServerPlayer p, int delta, String key, int cd) {
        long now = p.serverLevel().getGameTime(); String k = p.getUUID() + "|" + key;
        Long t = COOLDOWN.get(k);
        if (t != null && now - t < cd) return;
        COOLDOWN.put(k, now);
        add(p, delta);
    }

    /** 마크 하루마다 음수 평판 +1 (0 쪽으로) */
    public static void serverTick(ServerTickEvent.Post e) {
        ServerLevel l = e.getServer().overworld();
        if (l.getGameTime() % 200 != 0) return;
        Reputation d = get(e.getServer());
        long day = l.getDayTime() / 24000L;
        if (d.lastDay < 0) { d.lastDay = day; d.setDirty(); return; }
        if (day <= d.lastDay) return;
        long n = day - d.lastDay; d.lastDay = day;
        d.rep.replaceAll((k, v) -> v < 0 ? (int) Math.min(0, v + n) : v);
        d.setDirty();
        if (COOLDOWN.size() > 4096) COOLDOWN.clear();
    }
}
