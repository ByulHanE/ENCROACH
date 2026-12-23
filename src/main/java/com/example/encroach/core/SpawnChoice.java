package com.example.encroach.core;

import com.example.encroach.SpawnMapConfig;
import com.example.encroach.network.SpawnMapPayloads;
import com.example.encroach.world.city.TownGen;
import com.example.encroach.world.geo.Places;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 시작 위치 선택 지도 (요구 #186). 처음 들어온 플레이어에게 북미 종이 지도(textures/gui/spawn_map.png)를 띄우고,
 * 고른 도시의 도심 큰길 인도로 보냄 + 그 도시를 부활 지점으로. 고르기 전까지는 무적.
 * 지도 그림: tools/spawnmap/render_map.py (범위 X0 · Z0 · X1 · Z1 은 아래 값과 같아야 함).
 */
public final class SpawnChoice {
    private SpawnChoice() {}
    /** 지도 그림이 덮는 세계 범위 (블록) · 그림 크기 */
    public static final int X0 = -5050000, Z0 = -2950000, X1 = 1700000, Z1 = 3800000, SIZE = 2560;
    static final String TAG = "encroach_spawn_chosen", WAIT = "encroach_spawn_wait";

    public static void init() {
        NeoForge.EVENT_BUS.addListener(SpawnChoice::login);
        NeoForge.EVENT_BUS.addListener(SpawnChoice::started);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent e) -> { if (e.getEntity() instanceof ServerPlayer p && waiting(p)) p.setInvulnerable(true); });
    }

    // ------------------------------------------------------------------ 도시 목록 (공항 · 산업단지 자리 찾기가 무거워 서버 시작 때 따로 만듦)
    static volatile CompoundTag FULL;
    static void started(ServerStartedEvent e) {
        if (!SpawnMapConfig.ENABLED.get() || FULL != null) return;
        Thread t = new Thread(() -> { try { FULL = build(true); } catch (Throwable ex) { org.slf4j.LoggerFactory.getLogger("encroach").warn("spawn map list failed", ex); } }, "encroach-spawnmap");
        t.setDaemon(true); t.setPriority(Thread.MIN_PRIORITY); t.start();
    }
    static final Map<String, String> COUNTRY = Map.ofEntries(
            Map.entry("Mexico City", "멕시코"), Map.entry("Guadalajara", "멕시코"), Map.entry("Monterrey", "멕시코"), Map.entry("Puebla", "멕시코"), Map.entry("Tijuana", "멕시코"),
            Map.entry("Leon", "멕시코"), Map.entry("Ciudad Juarez", "멕시코"), Map.entry("Merida", "멕시코"), Map.entry("Cancun", "멕시코"), Map.entry("Chihuahua", "멕시코"),
            Map.entry("Hermosillo", "멕시코"), Map.entry("Culiacan", "멕시코"), Map.entry("Veracruz", "멕시코"), Map.entry("Acapulco", "멕시코"), Map.entry("Oaxaca", "멕시코"),
            Map.entry("San Luis Potosi", "멕시코"), Map.entry("Queretaro", "멕시코"), Map.entry("Mazatlan", "멕시코"), Map.entry("La Paz", "멕시코"), Map.entry("Tampico", "멕시코"),
            Map.entry("Villahermosa", "멕시코"), Map.entry("Guatemala City", "과테말라"), Map.entry("San Salvador", "엘살바도르"), Map.entry("Tegucigalpa", "온두라스"),
            Map.entry("Managua", "니카라과"), Map.entry("San Jose CR", "코스타리카"), Map.entry("Panama City", "파나마"), Map.entry("Belize City", "벨리즈"), Map.entry("Havana", "쿠바"),
            Map.entry("Santo Domingo", "도미니카 공화국"), Map.entry("Port-au-Prince", "아이티"), Map.entry("Kingston", "자메이카"), Map.entry("San Juan", "푸에르토리코"),
            Map.entry("New York", "미국 · 뉴욕주"));
    static CompoundTag build(boolean full) {
        CompoundTag t = new CompoundTag();
        ListTag l = new ListTag();
        double min = SpawnMapConfig.MIN_POPULATION.get();
        for (Places.City c : Places.CITIES) {
            if (c.pop < min) continue;
            CompoundTag e = new CompoundTag();
            e.putInt("id", c.id); e.putString("ko", c.name); e.putString("en", c.en); e.putDouble("pop", c.pop); e.putInt("x", c.x); e.putInt("z", c.z);
            String reg = COUNTRY.get(c.en);
            if (reg == null) for (Places.Region r : Places.STATES) if (r.contains(c.lon, c.lat)) { reg = r.country + " · " + r.name; break; }
            e.putString("reg", reg == null ? "" : reg);
            int f = 0;
            if (full) {
                if (com.example.encroach.world.city.Airport.hasSite(c)) f |= 1;
                if (com.example.encroach.world.city.IndustrialPark.hasSite(c)) f |= 2;
                if (TownGen.meta(c).coastal) f |= 4;
            } else {
                if (c.pop >= 3) f |= 1;
                if (c.pop >= 2) f |= 2;
            }
            e.putInt("f", f);
            l.add(e);
        }
        t.put("C", l);
        t.putBoolean("R", SpawnMapConfig.ALLOW_RANDOM.get());
        return t;
    }

    // ------------------------------------------------------------------ 들어올 때
    static boolean waiting(ServerPlayer p) { return persisted(p).getBoolean(WAIT) && !persisted(p).getBoolean(TAG); }
    static CompoundTag persisted(ServerPlayer p) {
        CompoundTag pd = p.getPersistentData();
        if (!pd.contains(Player.PERSISTED_NBT_TAG)) pd.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        return pd.getCompound(Player.PERSISTED_NBT_TAG);
    }
    static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !SpawnMapConfig.ENABLED.get()) return;
        ServerLevel ow = p.server.overworld();
        if (!DistrictEvents.cityWorld(ow)) return;
        CompoundTag pt = persisted(p);
        if (pt.getBoolean(TAG)) { if (p.isInvulnerable() && pt.getBoolean(WAIT)) { p.setInvulnerable(false); pt.remove(WAIT); } return; }
        int played = p.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME));
        if (!pt.getBoolean(WAIT) && played > SpawnMapConfig.SKIP_IF_PLAYED_MINUTES.get() * 1200) { pt.putBoolean(TAG, true); return; }   // 이미 플레이하던 사람
        open(p);
    }
    public static void open(ServerPlayer p) {
        CompoundTag pt = persisted(p);
        pt.remove(TAG); pt.putBoolean(WAIT, true);
        p.setInvulnerable(true);
        CompoundTag d = FULL != null ? FULL : build(false);
        PacketDistributor.sendToPlayer(p, new SpawnMapPayloads.Open(d));
    }

    // ------------------------------------------------------------------ 골랐을 때
    static final Map<Integer, int[]> POINT = new ConcurrentHashMap<>();
    public static void choose(ServerPlayer p, int id) {
        CompoundTag pt = persisted(p);
        if (!pt.getBoolean(WAIT) || pt.getBoolean(TAG)) return;                // 고를 차례가 아님 (패킷 위조 방지)
        double min = SpawnMapConfig.MIN_POPULATION.get();
        List<Places.City> ok = new ArrayList<>();
        for (Places.City c : Places.CITIES) if (c.pop >= min) ok.add(c);
        if (ok.isEmpty()) return;
        Places.City city = null;
        if (id < 0 && SpawnMapConfig.ALLOW_RANDOM.get()) city = ok.get(p.getRandom().nextInt(ok.size()));
        else for (Places.City c : ok) if (c.id == id) city = c;
        if (city == null) return;
        final Places.City c = city;
        int[] sp = POINT.computeIfAbsent(c.id, k -> TownGen.spawnPoint(c));
        ServerLevel ow = p.server.overworld();
        BlockPos pos = new BlockPos(sp[0], sp[1], sp[2]);
        ow.getChunk(pos);                                                        // 도착 청크 미리 만들기
        int y = ow.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, sp[0], sp[2]);
        if (y > ow.getMinBuildHeight() + 1 && Math.abs(y - sp[1]) < 40) pos = new BlockPos(sp[0], y, sp[2]);
        p.teleportTo(ow, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, p.getRandom().nextFloat() * 360, 0);
        if (SpawnMapConfig.SET_RESPAWN.get()) p.setRespawnPosition(Level.OVERWORLD, pos, 0, true, false);
        pt.putBoolean(TAG, true); pt.remove(WAIT);
        p.setInvulnerable(false);
        int sec = SpawnMapConfig.PROTECT_SECONDS.get();
        if (sec > 0) {
            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, sec * 20, 4, false, false, true));
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, sec * 20, 0, false, false, true));
        }
        p.displayClientMessage(Component.translatable("message.encroach.spawnmap.arrive", c.name), false);
    }

    /** 지도 그림 위 위치 (0..SIZE) — 클라 화면과 같은 식 */
    public static float mapX(int x) { return (float) ((x - (double) X0) / (X1 - (double) X0) * SIZE); }
    public static float mapZ(int z) { return (float) ((z - (double) Z0) / (Z1 - (double) Z0) * SIZE); }
}
