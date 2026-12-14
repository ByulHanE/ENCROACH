package com.example.encroach.supply;

import com.example.encroach.EncroachMod;
import com.example.encroach.core.NoiseEvents;
import com.example.encroach.core.RedMoon;
import com.example.encroach.entity.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 보급 이벤트 진행 (서버, 오버월드). 월드에 한 번에 하나 · 라디오가 몇 대든 이벤트는 한 번 (기획서).
 *  방송: 1~2일마다 — 켜진 라디오 48칸 안 사람이 있어야 함 (없으면 1분 뒤 다시 봄). 듣는 사람 근처 80~200칸에 지점을 고름
 *  카운트다운 5분 (1분 · 30초 남으면 한 번 더) → 높이 +80 에서 낙하산 상자 (지점 근처 160칸 안에 사람이 있을 때만 떨어뜨림, 아니면 기다림)
 *  착륙 → 보급 상자 블록 + 신호 연막 · 소음 48칸 · 감염체 무리 (바로 · 2분 · 4분, 붉은 달이면 2배 · 6분 무리 더) · 군용 · 특수 30% 무장 세력
 *  착륙 20분 뒤 (또는 투하 시간 20분이 지나도 못 떨어뜨림) = 다른 생존자 · NPC 가 가져감 → 상자 · 내용물 사라짐
 */
public final class SupplyEvents {
    private SupplyEvents() {}
    public static final String[] TIERS = {"basic", "medical", "military", "special"};
    public static final int[] TIER_COLOR = {0x55C060, 0xE8E6DC, 0x8A9A5A, 0xE04040};
    /** 켜진 라디오 (오버월드) → 마지막으로 켜져 있던 시각 */
    static final Map<BlockPos, Long> RADIOS = new ConcurrentHashMap<>();

    /** 단파 라디오가 켜져 있는 동안 매 틱 부름 (LifeDevices) */
    public static void radio(Level l, BlockPos p) { if (l.dimension() == Level.OVERWORLD) RADIOS.put(p.immutable(), l.getGameTime()); }

    /** 켜진 라디오 근처 사람 (캐러밴 장터 방송도 씀) */
    public static List<ServerPlayer> listeners(ServerLevel l) {
        long now = l.getGameTime(); int r = SupplyConfig.LISTEN.get();
        RADIOS.entrySet().removeIf(e -> now - e.getValue() > 100 || now < e.getValue());
        List<ServerPlayer> out = new ArrayList<>();
        for (ServerPlayer p : l.players()) {
            if (p.isSpectator()) continue;
            for (BlockPos b : RADIOS.keySet()) if (p.blockPosition().distSqr(b) <= (double) r * r) { out.add(p); break; }
        }
        return out;
    }
    static boolean holdsRadio(ServerPlayer p) {
        var id = EncroachMod.id("shortwave_radio");
        return BuiltInRegistries.ITEM.getKey(p.getMainHandItem().getItem()).equals(id) || BuiltInRegistries.ITEM.getKey(p.getOffhandItem().getItem()).equals(id);
    }
    static Component tierName(int t) { return Component.translatable("supply.encroach.tier." + TIERS[t]).withColor(TIER_COLOR[t]); }
    static void say(List<ServerPlayer> ps, Component m) { for (ServerPlayer p : ps) p.sendSystemMessage(Component.literal("📻 ").append(m)); }

    // ================================================================== 매 틱
    public static void serverTick(ServerTickEvent.Post e) {
        if (!SupplyConfig.ENABLED.get()) return;
        ServerLevel l = e.getServer().overworld();
        long now = l.getGameTime();
        if (now % 20 != 0) return;
        SupplyData d = SupplyData.get(e.getServer());
        RandomSource r = l.random;
        if (!d.active()) {
            if (d.next < 0) { d.next = now + interval(r); d.setDirty(); }
            if (now >= d.next) { if (!start(l, d, null)) { d.next = now + 1200; d.setDirty(); } }
            return;
        }
        int expire = SupplyConfig.EXPIRE.get();
        switch (d.phase) {
            case SupplyData.COUNTDOWN -> {
                long left = d.dropAt - now;
                if (left <= 1200 && !d.said60) { d.said60 = true; d.setDirty(); say(listeners(l), Component.translatable("message.encroach.supply.left60", tierName(d.tier), d.x, d.z).withStyle(ChatFormatting.GOLD)); }
                if (left <= 600 && !d.said30) { d.said30 = true; d.setDirty(); say(listeners(l), Component.translatable("message.encroach.supply.left30", d.x, d.z).withStyle(ChatFormatting.GOLD)); }
                if (left <= 0) {
                    if (now - d.dropAt > expire) { gone(l, d); break; }
                    BlockPos col = new BlockPos(d.x, 0, d.z);
                    if (l.isLoaded(col) && nearAny(l, d.x, d.z, 160)) drop(l, d);
                }
            }
            case SupplyData.FALLING -> { if (now - d.dropAt > expire + 2400) gone(l, d); }        // 떨어지다 멈춘 채 (청크가 닫힘) 너무 오래
            case SupplyData.LANDED -> {
                long t = now - d.landedAt;
                int waves = d.redMoon ? 4 : 3;
                if (d.waves < waves && t >= d.waves * 2400L) { wave(l, d, d.waves); d.waves++; d.setDirty(); }
                if (now >= d.expireAt) { removeCrate(l, d); gone(l, d); }
            }
            default -> {}
        }
        if (d.active()) hud(l, d, now);
    }
    /** 까마귀 우편 (12/11): 다음 투하 자리를 이 사람 근처로 미리 정함 (방송이 아직이면) */
    public static void preRoll(ServerLevel l, SupplyData d, ServerPlayer p) {
        if (d.active() || d.pre) return;
        RandomSource r = l.random;
        int dmin = SupplyConfig.DIST_MIN.get(), dmax = Math.max(dmin, SupplyConfig.DIST_MAX.get());
        int x = p.getBlockX(), z = p.getBlockZ();
        for (int i = 0; i < 10; i++) {
            double a = r.nextDouble() * Math.PI * 2, dist = dmin + r.nextInt(dmax - dmin + 1);
            x = (int) Math.floor(p.getX() + Math.cos(a) * dist); z = (int) Math.floor(p.getZ() + Math.sin(a) * dist);
            if (goodSpot(l, x, z)) break;
        }
        d.pre = true; d.preX = x; d.preZ = z; d.setDirty();
    }
    static int interval(RandomSource r) { int a = SupplyConfig.INTERVAL_MIN.get(), b = Math.max(a, SupplyConfig.INTERVAL_MAX.get()); return a + r.nextInt(b - a + 1); }
    static boolean nearAny(ServerLevel l, int x, int z, int r) {
        for (ServerPlayer p : l.players()) { double dx = p.getX() - x, dz = p.getZ() - z; if (dx * dx + dz * dz <= (double) r * r) return true; }
        return false;
    }

    /** 방송 시작. by = 명령어로 부른 사람 (라디오 없이도) */
    public static boolean start(ServerLevel l, SupplyData d, ServerPlayer by) {
        List<ServerPlayer> ls = listeners(l);
        if (by != null && !ls.contains(by)) ls.add(by);
        if (ls.isEmpty()) return false;
        RandomSource r = l.random;
        ServerPlayer p = by != null ? by : ls.get(r.nextInt(ls.size()));
        int dmin = SupplyConfig.DIST_MIN.get(), dmax = Math.max(dmin, SupplyConfig.DIST_MAX.get());
        int x = 0, z = 0; boolean ok = false;
        if (d.pre && by == null) { x = d.preX; z = d.preZ; ok = true; }                              // 까마귀 우편이 미리 판 자리 (12/11)
        d.pre = false;
        for (int i = 0; i < 10 && !ok; i++) {                                                           // 물 · 용암 · 나무 위 · 둥지 근처 피함 (10번 다시 고름)
            double a = r.nextDouble() * Math.PI * 2, dist = dmin + r.nextInt(dmax - dmin + 1);
            x = (int) Math.floor(p.getX() + Math.cos(a) * dist); z = (int) Math.floor(p.getZ() + Math.sin(a) * dist);
            ok = goodSpot(l, x, z);
        }
        d.phase = SupplyData.COUNTDOWN; d.x = x; d.z = z; d.waves = 0; d.said60 = d.said30 = false; d.crate = null;
        d.redMoon = RedMoon.active();
        d.tier = d.redMoon ? 3 : pickTier(l, r);
        d.dropAt = l.getGameTime() + SupplyConfig.COUNTDOWN.get();
        d.setDirty();
        say(ls, Component.translatable("message.encroach.supply.broadcast", tierName(d.tier), x, z, SupplyConfig.COUNTDOWN.get() / 1200).withStyle(ChatFormatting.GOLD));
        for (ServerPlayer q : ls) q.playNotifySound(SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.PLAYERS, 0.8F, 0.6F);
        return true;
    }
    /** 아직 안 불러온 곳은 괜찮다고 봄 (떨어질 때 다시 맞춤) */
    static boolean goodSpot(ServerLevel l, int x, int z) {
        if (!l.hasChunk(x >> 4, z >> 4)) return true;
        int y = l.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
        BlockState top = l.getBlockState(new BlockPos(x, y - 1, z));
        if (!l.getFluidState(new BlockPos(x, y - 1, z)).isEmpty() || top.is(BlockTags.LEAVES) || top.is(BlockTags.LOGS)) return false;
        return l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) >= y - 1;
    }
    /** 날이 지날수록 좋은 상자 (기획서 표): 1~10일 60 / 25 / 15 / 0 · 11~30일 45 / 30 / 23 / 2 · 31일~ 30 / 30 / 32 / 8 */
    static int pickTier(ServerLevel l, RandomSource r) {
        long day = l.getDayTime() / 24000L + 1;
        int[] w = day <= 10 ? new int[]{60, 25, 15, 0} : day <= 30 ? new int[]{45, 30, 23, 2} : new int[]{30, 30, 32, 8};
        int n = r.nextInt(100);
        for (int i = 0; i < 4; i++) { n -= w[i]; if (n < 0) return i; }
        return 0;
    }

    static void drop(ServerLevel l, SupplyData d) {
        int ground = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, d.x, d.z);
        double y = Math.min(l.getMaxBuildHeight() - 4, ground + 80);
        SupplyDropEntity e = new SupplyDropEntity(Supply.DROP.get(), l);
        e.setTier(d.tier);
        e.moveTo(d.x + 0.5, y, d.z + 0.5, l.random.nextFloat() * 360F, 0);
        l.addFreshEntity(e);
        d.phase = SupplyData.FALLING; d.setDirty();
        for (ServerPlayer p : l.players()) {                                                            // 수송기가 멀리 지나가는 소리
            double dx = p.getX() - d.x, dz = p.getZ() - d.z;
            if (dx * dx + dz * dz < 256 * 256) { p.playNotifySound(SoundEvents.ELYTRA_FLYING, SoundSource.AMBIENT, 0.5F, 0.55F); p.playNotifySound(SoundEvents.ENDER_DRAGON_FLAP, SoundSource.AMBIENT, 0.6F, 0.5F); }
        }
    }

    /** 낙하 상자가 땅에 닿음 (SupplyDropEntity) */
    static void landed(ServerLevel l, BlockPos at, int tier, boolean torn) {
        SupplyData d = SupplyData.get(l.getServer());
        BlockPos p = at;
        for (int i = 0; i < 6 && !(l.getBlockState(p).canBeReplaced() || l.getBlockState(p).isAir()); i++) p = p.above();
        Direction f = Direction.Plane.HORIZONTAL.getRandomDirection(l.random);
        l.setBlock(p, Supply.CRATE.get().defaultBlockState().setValue(SupplyCrateBlock.TIER, tier).setValue(SupplyCrateBlock.FACING, f), 3);
        long now = l.getGameTime();
        if (l.getBlockEntity(p) instanceof SupplyCrateBE be) be.setup(tier, torn, now + SupplyConfig.EXPIRE.get(), l.random);
        BlockPos fl = p.relative(f.getClockWise());                                                     // 옆에 신호 연막통
        if (l.getBlockState(fl).canBeReplaced() && l.getBlockState(fl.below()).isFaceSturdy(l, fl.below(), Direction.UP)) l.setBlock(fl, Supply.FLARE.get().defaultBlockState(), 3);
        l.playSound(null, p, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.6F, 0.5F);
        l.playSound(null, p, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 0.4F, 1.6F);
        NoiseEvents.emit(l, Vec3.atCenterOf(p), 48);
        if (d.active()) {
            d.phase = SupplyData.LANDED; d.crate = p; d.x = p.getX(); d.z = p.getZ(); d.landedAt = now; d.expireAt = now + SupplyConfig.EXPIRE.get(); d.waves = 0; d.setDirty();
            if (d.tier >= 2 && l.random.nextDouble() < SupplyConfig.PMC.get()) armed(l, p);
        }
    }

    /** 감염체 무리: 0 = 착륙 직후 (4~8 + 날짜) · 1, 2 (· 3 붉은 달) = 2분마다 2~4 (2번째부터 상위 감염체 1) */
    static void wave(ServerLevel l, SupplyData d, int n) {
        if (d.crate == null) return;
        RandomSource r = l.random;
        int lo = SupplyConfig.HOSTS_MIN.get(), hi = Math.max(lo, SupplyConfig.HOSTS_MAX.get());
        long day = l.getDayTime() / 24000L + 1;
        int count = n == 0 ? lo + r.nextInt(hi - lo + 1) + (int) Math.min(4, day / 10) : 2 + r.nextInt(3);
        if (d.redMoon) count *= 2;
        for (int i = 0; i < count; i++) {
            EntityType<? extends Mob> type = n >= 1 && i == 0 ? (r.nextBoolean() ? ModEntities.SPLITFACE.get() : ModEntities.HEADLESS.get())
                    : r.nextFloat() < 0.75F ? ModEntities.INFECTED_HUMAN.get() : ModEntities.INFECTED_CRAWLER.get();
            spawnNear(l, d.crate, type, 24, 40, r);
        }
        NoiseEvents.emit(l, Vec3.atCenterOf(d.crate), 48);
    }
    static <T extends Mob> void spawnNear(ServerLevel l, BlockPos c, EntityType<T> type, int rmin, int rmax, RandomSource r) {
        for (int k = 0; k < 6; k++) {
            double a = r.nextDouble() * Math.PI * 2, dist = rmin + r.nextInt(rmax - rmin + 1);
            int x = c.getX() + (int) (Math.cos(a) * dist), z = c.getZ() + (int) (Math.sin(a) * dist);
            BlockPos s = new BlockPos(x, 0, z);
            if (!l.isLoaded(s)) continue;
            int y = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos at = new BlockPos(x, y, z);
            if (!l.getFluidState(at.below()).isEmpty() || !l.getFluidState(at).isEmpty()) continue;
            T m = type.create(l);
            if (m == null) return;
            m.moveTo(x + 0.5, y, z + 0.5, r.nextFloat() * 360F, 0);
            m.finalizeSpawn(l, l.getCurrentDifficultyAt(at), MobSpawnType.EVENT, null);
            l.addFreshEntity(m);
            m.getNavigation().moveTo(c.getX() + 0.5, c.getY(), c.getZ() + 0.5, 1.1);
            return;
        }
    }
    /** 무장 세력 3~4명: 가장 가까운 사람의 반대쪽 40칸에서 옴 */
    static void armed(ServerLevel l, BlockPos c) {
        ServerPlayer near = null; double best = Double.MAX_VALUE;
        for (ServerPlayer p : l.players()) { double dd = p.distanceToSqr(Vec3.atCenterOf(c)); if (dd < best) { best = dd; near = p; } }
        double a = near == null ? l.random.nextDouble() * Math.PI * 2 : Math.atan2(c.getZ() - near.getZ(), c.getX() - near.getX());
        BlockPos at = c.offset((int) (Math.cos(a) * 40), 0, (int) (Math.sin(a) * 40));
        if (!l.isLoaded(at)) return;
        var sq = com.example.encroach.entity.npc.PmcSpawns.spawnSquad(l, at, 3 + l.random.nextInt(2), false, false, l.random);
        for (var m : sq) { l.addFreshEntity(m); m.getNavigation().moveTo(c.getX() + 0.5, c.getY(), c.getZ() + 0.5, 1.0); }
        com.example.encroach.entity.npc.PmcSquad.form(sq, null);
    }

    static void removeCrate(ServerLevel l, SupplyData d) {
        if (d.crate == null || !l.isLoaded(d.crate)) return;                                            // 안 불러온 곳: 상자가 불러올 때 스스로 사라짐 (SupplyCrateBE)
        if (l.getBlockEntity(d.crate) instanceof SupplyCrateBE be) be.vanish();
    }
    /** 끝 (가져감 · 사라짐 · 취소): 다음 방송 예약 */
    static void gone(ServerLevel l, SupplyData d) {
        int was = d.phase;
        if (was == SupplyData.LANDED || was == SupplyData.COUNTDOWN || was == SupplyData.FALLING)
            say(listeners(l), Component.translatable("message.encroach.supply.gone").withStyle(ChatFormatting.GRAY));
        for (ServerPlayer p : l.players()) PacketDistributor.sendToPlayer(p, new SupplyPayloads.Hud(0, 0, 0, 0, 0, 0));
        d.clear(l.getGameTime() + interval(l.random));
    }
    /** 명령어: 취소 */
    public static void cancel(ServerLevel l) {
        SupplyData d = SupplyData.get(l.getServer());
        removeCrate(l, d);
        for (SupplyDropEntity e : l.getEntities(Supply.DROP.get(), x -> true)) e.discard();
        for (ServerPlayer p : l.players()) PacketDistributor.sendToPlayer(p, new SupplyPayloads.Hud(0, 0, 0, 0, 0, 0));
        d.clear(l.getGameTime() + interval(l.random));
    }

    /** 화면 화살표: 듣는 사람 + 라디오를 든 사람에게 1초마다 */
    static void hud(ServerLevel l, SupplyData d, long now) {
        if (true) return;                                                                         // 12/10 · 74: 화면 화살표 뺌 → 안 보냄
        List<ServerPlayer> to = listeners(l);
        for (ServerPlayer p : l.players()) if (!to.contains(p) && holdsRadio(p)) to.add(p);
        int y = d.crate != null ? d.crate.getY() : l.hasChunk(d.x >> 4, d.z >> 4) ? l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, d.x, d.z) : 64;
        int left = (int) Math.max(0, d.phase == SupplyData.LANDED ? d.expireAt - now : d.dropAt - now);
        var m = new SupplyPayloads.Hud(d.phase, d.tier, d.x, y, d.z, left);
        for (ServerPlayer p : to) PacketDistributor.sendToPlayer(p, m);
    }

    // 12/10 · 75: 라디오 우클릭 상태 글(보급 시간 등)은 뺌 — 라디오는 radio.RadioNews 로 소식만 방송
    static ItemStack none() { return ItemStack.EMPTY; }
}
