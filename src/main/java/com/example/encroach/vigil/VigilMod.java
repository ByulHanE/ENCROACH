package com.example.encroach.vigil;

import com.example.encroach.core.EncroachData;
import com.example.encroach.effect.ModEffects;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.entity.npc.PmcEntity;
import com.example.encroach.entity.npc.Vigil;
import com.example.encroach.gangmark.GangMarks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.joml.Vector3f;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 갱단 5 '비질리아' 쉼터 방송 (12/12 AI 단계 ②). 기획표: tools/mobdocs/gangs/비질리아_기획표.md 4장. 몸 쓰는 쪽은 entity.npc.Vigil, 설교 대화는 VigilDialogue.
 *  방송: 마크 3~4일마다 (잠식 2단계부터) 한 플레이어에게서 150~250칸 떨어진 시가지 큰 건물(지붕 덮인 1층 방 · 밖으로 트인 입구)을 쉼터로 꾸밈.
 *   켜 둔 라디오가 소식 사이사이 '안전한 쉼터' 방송을 냄 — 방향 · 거리만, 하루 동안 한 글자도 안 바뀜 (진짜 방송과 다른 단서).
 *  쉼터: 입구 팻말 · 흰 천 · 상징 마크 / 안쪽 벽을 따라 촛불 (밤에도 창마다 불빛) / 가장 깊은 곳 제단 + 촛불 / 감염체 우리(감염 인간 2~4, 멈춰 있음) /
 *   사제 · 인도자 · 사슬지기 · 신도 2~4. 다가가면 웅얼거리는 기도 · 쇠사슬 소리.
 *  맞이: 입구 6칸 안에 오면 인도자가 손짓하며 "어서 와요" → 제단 쪽으로 이끔. 그냥 돌아가면 그날은 문을 닫음 (아무 일 없음).
 *  문이 닫힘: 제단 4칸 안에 들어오면 뒤에서 문을 닫고(문이 있으면) 사슬지기가 막아섬 → 사제 설교 (VigilDialogue).
 *   내려놓음 → 해독 물건 · 방독면을 제단 앞에서 부숨 → 문이 열림 (그날 다시 안 노림). 거부 · 닫음 · 달아남 → 종 · 사슬 · 피 병 → 8초 뒤 경계 태세(총).
 *  우리: 사슬지기만 엶. 플레이어가 우클릭 3번 · 총으로 3번 맞히면 그 자리에서 열림 (풀린 감염체는 가까운 사람부터 — 신도도).
 *  끝: 방송은 하루 뒤 끊김. 근처 64칸에 아무도 없을 때 장식을 걷고 원래 블록으로 되돌림 (원래 건물은 그대로).
 */
public final class VigilMod {
    private VigilMod() {}

    public static void init(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(VigilMod::serverTick);
        NeoForge.EVENT_BUS.addListener(VigilDialogue::serverTick);
        NeoForge.EVENT_BUS.addListener(VigilMod::onUseBlock);
        NeoForge.EVENT_BUS.addListener(VigilMod::onProjectile);
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> { bound = null; POSTS.clear(); CHAIN.clear(); });
    }

    private static MinecraftServer bound;
    public record Post(long shelter, int kind, BlockPos post) {}
    /** 쉼터 신도 → 맡은 쉼터 · 일 · 자리 (싸움이 나면 지움 → 보통 비질리아 판단) */
    public static final Map<UUID, Post> POSTS = new HashMap<>();
    static final Map<Long, Integer> CHAIN = new HashMap<>();                     // 쉼터 → 우리 사슬을 친 횟수 (플레이어)

    public static Post post(PmcEntity m) { return POSTS.get(m.getUUID()); }
    public static VigilData.Shelter shelter(long id) { return bound == null ? null : VigilData.get(bound).byId(id); }

    // ================================================================ 서버 틱
    static void serverTick(ServerTickEvent.Post e) {
        MinecraftServer s = e.getServer();
        if (s.getTickCount() % 5 != 0) return;
        ServerLevel l = s.overworld();
        VigilData d = VigilData.get(s);
        if (bound != s) { bound = s; POSTS.clear(); for (VigilData.Shelter h : d.shelters) if (h.state != VigilData.FIGHT) for (VigilData.Crew w : h.crew) POSTS.put(w.id, new Post(h.id, w.kind, BlockPos.of(w.post))); }
        long now = l.getGameTime();
        if (s.getTickCount() % 200 == 0) schedule(l, d, now);
        for (VigilData.Shelter h : new ArrayList<>(d.shelters)) step(l, d, h, now);
    }

    /** 3~4일마다 한 번: 잠식 2단계부터, 열린 쉼터가 없을 때 */
    static void schedule(ServerLevel l, VigilData d, long now) {
        if (d.next < 0) { d.next = now + 72000 + l.random.nextInt(24000); d.setDirty(); return; }
        if (now < d.next) return;
        if (EncroachData.get(l.getServer()).phase() < 2 || !d.shelters.isEmpty()) { d.next = now + 2400; d.setDirty(); return; }
        List<ServerPlayer> ps = new ArrayList<>();
        for (ServerPlayer p : l.players()) if (!p.isSpectator() && !p.isCreative()) ps.add(p);
        if (ps.isEmpty()) { d.next = now + 2400; d.setDirty(); return; }
        ServerPlayer p = ps.get(l.random.nextInt(ps.size()));
        VigilData.Shelter h = start(l, d, p.blockPosition(), 150, 250, now);
        d.next = h != null ? now + 72000 + l.random.nextInt(24000) : now + 6000;          // 못 찾으면 5분 뒤 다시
        d.setDirty();
    }

    // ================================================================ 쉼터 만들기
    /** 중심에서 rmin~rmax 칸 떨어진 곳들을 돌며 건물을 찾아 쉼터로 꾸밈 (못 찾으면 null) */
    public static VigilData.Shelter start(ServerLevel l, VigilData d, BlockPos from, double rmin, double rmax, long now) {
        RandomSource r = l.random;
        for (int k = 0; k < 4; k++) {                                                    // 한 번에 4곳까지 (멀면 청크를 불러와서 무거움 — 못 찾으면 5분 뒤 다시)
            double a = r.nextDouble() * Math.PI * 2, rr = rmin + r.nextDouble() * (rmax - rmin);
            BlockPos c = BlockPos.containing(from.getX() + Math.cos(a) * rr, from.getY(), from.getZ() + Math.sin(a) * rr);
            Room room = find(l, c, 24);
            if (room == null) continue;
            VigilData.Shelter h = build(l, d, room, now);
            if (h != null) return h;
        }
        return null;
    }

    /** 지붕 덮인 1층 방 하나 (같은 높이 바닥 칸들) + 입구 (안쪽 칸 · 바깥 칸) */
    static final class Room { int y; final Set<Long> cells = new HashSet<>(); BlockPos door, out; final Map<Long, Integer> dist = new HashMap<>(); }

    static boolean passable(ServerLevel l, BlockPos p) {
        BlockState s = l.getBlockState(p);
        return s.getCollisionShape(l, p).isEmpty() && s.getFluidState().isEmpty();
    }
    static boolean floorOk(ServerLevel l, BlockPos p) {
        return passable(l, p) && passable(l, p.above()) && l.getBlockState(p.below()).isFaceSturdy(l, p.below(), Direction.UP);
    }
    static boolean inside(ServerLevel l, BlockPos p) { return floorOk(l, p) && !l.canSeeSky(p); }
    static boolean outside(ServerLevel l, BlockPos p) { return floorOk(l, p) && l.canSeeSky(p); }

    static Room find(ServerLevel l, BlockPos c, int R) {
        for (int cx = (c.getX() - R) >> 4; cx <= (c.getX() + R) >> 4; cx++)
            for (int cz = (c.getZ() - R) >> 4; cz <= (c.getZ() + R) >> 4; cz++) l.getChunk(cx, cz);             // 멀리 있는 곳: 청크를 불러옴
        int tries = 0;
        for (int dz = -R; dz <= R && tries < 40; dz += 3) for (int dx = -R; dx <= R && tries < 40; dx += 3) {
            int x = c.getX() + dx, z = c.getZ() + dz;
            int top = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos seed = null;
            for (int y = top - 3; y > Math.max(l.getMinBuildHeight() + 2, top - 40); y--) {
                BlockPos p = new BlockPos(x, y, z);
                if (inside(l, p)) seed = p;
                else if (seed != null && !passable(l, p)) break;                                             // 바닥 아래로 내려가면 멈춤 (가장 낮은 층)
            }
            if (seed == null) continue;
            tries++;
            Room room = flood(l, seed);
            if (room != null) return room;
        }
        return null;
    }
    static Room flood(ServerLevel l, BlockPos seed) {
        Room room = new Room(); room.y = seed.getY();
        ArrayDeque<BlockPos> q = new ArrayDeque<>(); q.add(seed); room.cells.add(seed.asLong());
        List<BlockPos[]> doors = new ArrayList<>();
        while (!q.isEmpty() && room.cells.size() < 500) {
            BlockPos p = q.poll();
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                BlockPos n = p.relative(dir);
                if (room.cells.contains(n.asLong())) continue;
                if (inside(l, n)) { room.cells.add(n.asLong()); q.add(n); }
                else if (outside(l, n) && outside(l, n.relative(dir))) doors.add(new BlockPos[]{p, n});
            }
        }
        if (room.cells.size() < 36 || doors.isEmpty()) return null;
        BlockPos[] dr = doors.get(0);
        room.door = dr[0]; room.out = dr[1];
        // 문에서 걸어서 몇 칸인지 (제단 · 우리는 가장 깊은 곳)
        ArrayDeque<BlockPos> bq = new ArrayDeque<>(); bq.add(room.door); room.dist.put(room.door.asLong(), 0);
        while (!bq.isEmpty()) {
            BlockPos p = bq.poll(); int dd = room.dist.get(p.asLong());
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                BlockPos n = p.relative(dir);
                if (room.cells.contains(n.asLong()) && !room.dist.containsKey(n.asLong())) { room.dist.put(n.asLong(), dd + 1); bq.add(n); }
            }
        }
        return room.dist.size() >= 36 ? room : null;
    }

    static void put(ServerLevel l, VigilData.Shelter h, BlockPos p, BlockState st) {
        VigilData.Placed pl = new VigilData.Placed(); pl.pos = p.asLong(); pl.old = NbtUtils.writeBlockState(l.getBlockState(p));
        h.placed.add(pl);
        l.setBlock(p, st, 3);
    }
    static boolean putMulti(ServerLevel l, VigilData.Shelter h, Room room, BlockPos origin, Direction face, com.example.encroach.block.prop.MultiPropBlock b, boolean twoHigh) {
        List<BlockPos> ps = new ArrayList<>();
        for (int idx : b.valid) {
            BlockPos p = b.posOf(origin, face, idx);
            BlockPos floor = new BlockPos(p.getX(), room.y, p.getZ());
            if (!room.cells.contains(floor.asLong()) || floor.distManhattan(room.door) < 3) return false;
            if (!l.getBlockState(p).canBeReplaced()) return false;
            ps.add(p);
        }
        for (BlockPos p : ps) { VigilData.Placed pl = new VigilData.Placed(); pl.pos = p.asLong(); pl.old = NbtUtils.writeBlockState(l.getBlockState(p)); h.placed.add(pl); }
        return VigilBlocks.place(l, origin, face, b);
    }
    static Direction toward(BlockPos from, BlockPos to) {
        int dx = to.getX() - from.getX(), dz = to.getZ() - from.getZ();
        return Math.abs(dx) > Math.abs(dz) ? (dx > 0 ? Direction.EAST : Direction.WEST) : (dz > 0 ? Direction.SOUTH : Direction.NORTH);
    }

    static VigilData.Shelter build(ServerLevel l, VigilData d, Room room, long now) {
        RandomSource r = l.random;
        VigilData.Shelter h = new VigilData.Shelter();
        h.id = d.nextId++; h.door = room.door.asLong(); h.out = room.out.asLong();
        h.born = now; h.end = now + 24000; h.faith = 0.2F + r.nextFloat() * 0.7F; h.state = VigilData.OPEN;
        List<Long> byDepth = new ArrayList<>(room.dist.keySet());
        byDepth.sort((a, b) -> room.dist.get(b) - room.dist.get(a));
        // 제단: 가장 깊은 곳, 정면이 문 쪽
        BlockPos altar = null; Direction af = Direction.NORTH;
        for (int i = 0; i < Math.min(60, byDepth.size()) && altar == null; i++) {
            BlockPos p = BlockPos.of(byDepth.get(i));
            Direction f = toward(p, room.door);
            if (putMulti(l, h, room, p, f, VigilBlocks.ALTAR.get(), false)) { altar = p; af = f; }
        }
        if (altar == null) { restore(l, h); return null; }
        h.altar = altar.asLong(); h.altarFace = af.get2DDataValue();
        BlockPos stand = altar.relative(af, 2);
        if (!room.cells.contains(stand.asLong())) stand = altar.relative(af, 1);
        h.stand = stand.asLong();
        // 우리: 깊은 곳 가운데 제단에서 4칸 넘게 떨어진 2×2
        BlockPos cage = null;
        for (int i = 0; i < Math.min(120, byDepth.size()) && cage == null; i++) {
            BlockPos p = BlockPos.of(byDepth.get(i));
            if (p.distManhattan(altar) < 4 || p.distManhattan(stand) < 3) continue;
            Direction f = toward(p, room.door);
            if (putMulti(l, h, room, p, f, VigilBlocks.CAGE.get(), true)) cage = p;
            else continue;
            h.cage = p.asLong();
        }
        // 촛불: 제단 둘레 · 벽을 따라 (밤에도 창마다 불빛)
        List<BlockPos> wall = new ArrayList<>();
        for (long c : room.cells) {
            BlockPos p = BlockPos.of(c);
            if (p.distManhattan(room.door) < 3 || !l.getBlockState(p).isAir()) continue;
            int walls = 0;
            for (Direction dir : Direction.Plane.HORIZONTAL) if (!room.cells.contains(p.relative(dir).asLong()) && !passable(l, p.relative(dir))) walls++;
            if (walls > 0) wall.add(p);
        }
        java.util.Collections.shuffle(wall, new java.util.Random(r.nextLong()));
        int candles = 0;
        for (BlockPos p : wall) {
            if (candles >= 10) break;
            if (p.distManhattan(stand) < 2) continue;
            put(l, h, p, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 1 + r.nextInt(3)).setValue(CandleBlock.LIT, true));
            candles++;
        }
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos p = stand.relative(dir.getClockWise(), 1).relative(af.getOpposite(), 0);
            if (room.cells.contains(p.asLong()) && l.getBlockState(p).isAir() && r.nextBoolean())
                put(l, h, p, Blocks.WHITE_CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 2 + r.nextInt(2)).setValue(CandleBlock.LIT, true));
        }
        // 입구: 팻말 · 흰 천 걸개 (바깥 칸 양옆) · 상징 마크
        Direction outDir = toward(room.door, room.out);
        BlockPos sign = room.out.relative(outDir.getClockWise()), cloth = room.out.relative(outDir.getCounterClockWise());
        if (outside(l, sign)) put(l, h, sign, VigilBlocks.SIGN.get().defaultBlockState().setValue(com.example.encroach.block.prop.PropBlock.FACING, outDir));
        if (outside(l, cloth)) put(l, h, cloth, VigilBlocks.HANGING.get().defaultBlockState().setValue(com.example.encroach.block.prop.PropBlock.FACING, outDir));
        GangMarks.paint(l, GangMarks.VIGILIA.get(), room.out, 1, 5, 1, true);
        // 안쪽 칸 (신도 자리 · 물러설 곳)
        for (long c : byDepth) if (room.dist.get(c) >= 3) h.room.add(c);
        // 사람들
        List<Integer> kinds = new ArrayList<>(List.of(VigilData.PRIEST, VigilData.GUIDER, VigilData.KEEPER));
        for (int i = 2 + r.nextInt(3); i > 0; i--) kinds.add(VigilData.FOLLOWER);
        List<BlockPos> posts = new ArrayList<>();
        for (int kd : kinds) {
            BlockPos p = switch (kd) {
                case VigilData.PRIEST -> stand;
                case VigilData.GUIDER -> room.door;
                case VigilData.KEEPER -> cage != null ? nearFree(room, cage, posts, 2) : nearFree(room, stand, posts, 3);
                default -> nearFree(room, stand, posts, 3 + r.nextInt(4));
            };
            posts.add(p);
        }
        List<PmcEntity> crew = Vigil.spawnShelterCrew(l, kinds, posts, stand);
        for (int i = 0; i < crew.size(); i++) {
            VigilData.Crew w = new VigilData.Crew(); w.id = crew.get(i).getUUID(); w.kind = kinds.get(i); w.post = posts.get(i).asLong();
            h.crew.add(w); POSTS.put(w.id, new Post(h.id, w.kind, posts.get(i)));
        }
        // 우리 속 감염 인간 2~4 (멈춰 있음)
        if (cage != null) {
            Direction cf = toward(cage, room.door);
            BlockPos far = VigilBlocks.CAGE.get().posOf(cage, cf, 3);
            Vec3 mid = Vec3.atBottomCenterOf(cage).add(Vec3.atBottomCenterOf(far)).scale(0.5);
            for (int i = 2 + r.nextInt(3); i > 0; i--) {
                var z = ModEntities.INFECTED_HUMAN.get().create(l);
                if (z == null) continue;
                z.moveTo(mid.x + (r.nextDouble() - 0.5) * 0.8, cage.getY() + 0.1, mid.z + (r.nextDouble() - 0.5) * 0.8, r.nextFloat() * 360, 0);
                z.finalizeSpawn(l, l.getCurrentDifficultyAt(cage), MobSpawnType.EVENT, null);
                z.setNoAi(true); z.setPersistenceRequired();
                l.addFreshEntity(z);
                h.caged.add(z.getUUID());
            }
        }
        d.shelters.add(h); d.setDirty();
        return h;
    }
    static BlockPos nearFree(Room room, BlockPos c, List<BlockPos> taken, int r) {
        BlockPos best = c; double bd = 1e9;
        for (long x : room.cells) {
            BlockPos p = BlockPos.of(x);
            if (taken.contains(p) || room.dist.getOrDefault(x, 0) < 3) continue;
            double dd = Math.abs(p.distSqr(c) - r * r);
            if (dd < bd) { bd = dd; best = p; }
        }
        return best;
    }

    /** 걷기: 놓은 것을 원래 블록으로 · 남은 신도 · 우리 속 감염체 치움 */
    static void restore(ServerLevel l, VigilData.Shelter h) {
        for (int i = h.placed.size() - 1; i >= 0; i--) {
            VigilData.Placed p = h.placed.get(i);
            l.setBlock(BlockPos.of(p.pos), NbtUtils.readBlockState(l.holderLookup(Registries.BLOCK), p.old), 3);
        }
        h.placed.clear();
    }
    static void finish(ServerLevel l, VigilData d, VigilData.Shelter h) {
        restore(l, h);
        for (VigilData.Crew w : h.crew) { Entity e = l.getEntity(w.id); if (e != null) e.discard(); POSTS.remove(w.id); }
        if (!h.released) for (UUID u : h.caged) { Entity e = l.getEntity(u); if (e != null) e.discard(); }
        VigilDialogue.abortFor(h.id, l);
        d.shelters.remove(h); d.setDirty();
        CHAIN.remove(h.id);
    }

    // ================================================================ 진행 (5틱마다)
    static void step(ServerLevel l, VigilData d, VigilData.Shelter h, long now) {
        BlockPos door = h.door(), altar = h.altar();
        boolean near = !l.getEntitiesOfClass(Player.class, new AABB(door).inflate(64), p -> !p.isSpectator()).isEmpty();
        List<PmcEntity> crew = new ArrayList<>(); PmcEntity priest = null;
        for (VigilData.Crew w : h.crew) if (l.getEntity(w.id) instanceof PmcEntity m && m.isAlive()) { crew.add(m); if (w.kind == VigilData.PRIEST) priest = m; }
        if ((now > h.end || crew.isEmpty() && h.state == VigilData.FIGHT) && !near) { finish(l, d, h); return; }
        if (!l.isLoaded(door)) return;
        Player prey = h.prey == null ? null : l.getPlayerByUUID(h.prey);
        // 기도 소리 · 쇠사슬 소리 (다가가면 들림)
        if (h.state != VigilData.FIGHT && now % 80 == 0 && !l.getEntitiesOfClass(Player.class, new AABB(altar).inflate(24)).isEmpty()) {
            l.playSound(null, altar, SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), SoundSource.HOSTILE, 0.35F, 0.5F + l.random.nextFloat() * 0.08F);
            if (h.cage != 0 && !h.released && l.random.nextBoolean()) l.playSound(null, h.cage(), SoundEvents.CHAIN_STEP, SoundSource.HOSTILE, 0.6F, 0.7F);
        }
        // 신도를 때리면 → 싸움
        if (h.state != VigilData.FIGHT && h.state != VigilData.RIOT) for (PmcEntity m : crew) {
            LivingEntity hb = m.getLastHurtByMob();
            if (hb instanceof Player hp && m.tickCount - m.getLastHurtByMobTimestamp() < 10) { riot(l, d, h, hp, now, true); return; }
        }
        switch (h.state) {
            case VigilData.OPEN, VigilData.SHUT, VigilData.DONE -> {
                for (Player p : l.getEntitiesOfClass(Player.class, new AABB(door).inflate(24), p -> !p.isCreative() && !p.isSpectator())) {
                    if (h.spared.contains(p.getUUID())) continue;
                    boolean deep = p.distanceToSqr(Vec3.atCenterOf(altar)) < 5 * 5;                 // 몰래 깊이 들어옴 → 문을 닫음
                    if (deep) { trial(l, d, h, p, now); return; }
                    if (h.state == VigilData.OPEN && p.distanceToSqr(Vec3.atCenterOf(h.out())) < 6 * 6) {
                        h.state = VigilData.GUIDE; h.prey = p.getUUID(); h.since = now; d.setDirty();
                        PmcEntity g = byKind(l, h, VigilData.GUIDER);
                        if (g != null) { Vigil.act(g, com.example.encroach.entity.npc.PmcAction.GANG_VIGIL_WELCOME); say(g, "vg_welcome"); }
                        return;
                    }
                }
            }
            case VigilData.GUIDE -> {
                if (prey == null || !prey.isAlive()) { h.state = VigilData.OPEN; h.prey = null; d.setDirty(); return; }
                if (prey.distanceToSqr(Vec3.atCenterOf(h.stand())) < 4 * 4) { trial(l, d, h, prey, now); return; }
                if (prey.distanceToSqr(Vec3.atCenterOf(door)) > 24 * 24 && now - h.since > 200) {   // 그냥 돌아감 → 그날은 문을 닫음
                    h.state = VigilData.SHUT; h.prey = null; d.setDirty();
                    closeDoor(l, h, true);
                    PmcEntity g = byKind(l, h, VigilData.GUIDER);
                    if (g != null) say(g, "vg_shut");
                }
            }
            case VigilData.TRIAL -> {
                if (prey == null || !prey.isAlive()) { h.state = VigilData.OPEN; h.prey = null; closeDoor(l, h, false); d.setDirty(); return; }
                if (prey.distanceToSqr(Vec3.atCenterOf(altar)) > 16 * 16) { riot(l, d, h, prey, now, false); return; }   // 달아남
                if (now - h.since == 30 && priest != null && prey instanceof ServerPlayer sp && !VigilDialogue.talking(sp)) VigilDialogue.start(sp, priest, h);
                if (now - h.since > 30 && priest == null) { riot(l, d, h, prey, now, false); return; }
            }
            case VigilData.RIOT -> {
                if (now - h.since >= 160 || prey == null || !prey.isAlive()) fight(l, d, h, prey, now);
            }
            default -> {}
        }
    }
    static PmcEntity byKind(ServerLevel l, VigilData.Shelter h, int kind) {
        for (VigilData.Crew w : h.crew) if (w.kind == kind && l.getEntity(w.id) instanceof PmcEntity m && m.isAlive()) return m;
        return null;
    }

    static void trial(ServerLevel l, VigilData d, VigilData.Shelter h, Player p, long now) {
        h.state = VigilData.TRIAL; h.prey = p.getUUID(); h.since = now; d.setDirty();
        closeDoor(l, h, true);
        l.playSound(null, h.door(), SoundEvents.WOODEN_DOOR_CLOSE, SoundSource.BLOCKS, 1.0F, 0.8F);
        PmcEntity pr = byKind(l, h, VigilData.PRIEST);
        if (pr != null) Vigil.act(pr, com.example.encroach.entity.npc.PmcAction.GANG_VIGIL_PREACH);
    }
    /** 문이 있으면 닫음 · 엶 (없으면 사슬지기가 문 칸을 막아섬 — Vigil) */
    static void closeDoor(ServerLevel l, VigilData.Shelter h, boolean close) {
        for (BlockPos p : new BlockPos[]{h.door(), h.out()}) {
            BlockState s = l.getBlockState(p);
            if (s.getBlock() instanceof DoorBlock && s.hasProperty(DoorBlock.OPEN)) { ((DoorBlock) s.getBlock()).setOpen(null, l, s, p, !close); h.closedDoor = close; }
        }
    }
    /** 거부 · 달아남 · 때림 → 종 · 사슬 · 피 병 (8초) → 싸움 */
    public static void riot(ServerLevel l, VigilData d, VigilData.Shelter h, Player p, long now, boolean struck) {
        if (h.state == VigilData.RIOT || h.state == VigilData.FIGHT) return;
        h.state = VigilData.RIOT; h.prey = p == null ? null : p.getUUID(); h.since = now; d.setDirty();
        VigilDialogue.abortFor(h.id, l);
        PmcEntity pr = byKind(l, h, VigilData.PRIEST);
        if (pr != null) { Vigil.act(pr, com.example.encroach.entity.npc.PmcAction.GANG_VIGIL_BELL); pr.voice("vg_judge"); }
        if (struck) h.since = now - 100;                                                         // 맞았으면 짧게 (3초) 뒤 바로 총
    }
    static void fight(ServerLevel l, VigilData d, VigilData.Shelter h, Player p, long now) {
        h.state = VigilData.FIGHT; d.setDirty();
        closeDoor(l, h, false);
        List<PmcEntity> crew = new ArrayList<>();
        for (VigilData.Crew w : h.crew) { POSTS.remove(w.id); if (l.getEntity(w.id) instanceof PmcEntity m && m.isAlive()) crew.add(m); }
        if (p != null) Vigil.shelterFight(crew, p, now);
    }
    /** 내려놓음 → 문이 열리고 그날 다시 안 노림 */
    public static void spare(ServerLevel l, VigilData.Shelter h, Player p) {
        VigilData d = VigilData.get(l.getServer());
        h.spared.add(p.getUUID()); h.state = VigilData.DONE; h.prey = null; d.setDirty();
        closeDoor(l, h, false);
        PmcEntity pr = byKind(l, h, VigilData.PRIEST);
        if (pr != null) Vigil.act(pr, com.example.encroach.entity.npc.PmcAction.GANG_VIGIL_BLESS);
    }
    public static void refuse(ServerLevel l, VigilData.Shelter h, Player p) { riot(l, VigilData.get(l.getServer()), h, p, l.getGameTime(), false); }

    // ================================================================ 우리
    public static void release(ServerLevel l, VigilData.Shelter h) {
        if (h.released || h.cage == 0) return;
        h.released = true; VigilData.get(l.getServer()).setDirty();
        BlockPos o = h.cage();
        for (VigilData.Placed p : h.placed) {
            BlockPos q = BlockPos.of(p.pos);
            if (l.getBlockState(q).is(VigilBlocks.CAGE.get())) l.destroyBlock(q, false);
        }
        l.playSound(null, o, SoundEvents.CHAIN_BREAK, SoundSource.BLOCKS, 1.2F, 0.8F);
        l.playSound(null, o, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1.0F, 0.6F);
        for (UUID u : h.caged) if (l.getEntity(u) instanceof Mob z) z.setNoAi(false);
    }
    public static VigilData.Shelter shelterAtCage(ServerLevel l, BlockPos pos) {
        if (bound == null) return null;
        for (VigilData.Shelter h : VigilData.get(bound).shelters)
            if (h.cage != 0 && !h.released && h.cage().distSqr(pos) <= 8) return h;
        return null;
    }
    /** 플레이어가 사슬을 침 (우클릭 · 총) — 3번이면 우리가 열리고 싸움 */
    public static void hitChain(ServerLevel l, BlockPos pos, Player p) {
        VigilData.Shelter h = shelterAtCage(l, pos);
        if (h == null) return;
        int n = CHAIN.merge(h.id, 1, Integer::sum);
        l.playSound(null, pos, SoundEvents.CHAIN_HIT, SoundSource.BLOCKS, 1.0F, 0.9F);
        if (n >= 3) { release(l, h); riot(l, VigilData.get(l.getServer()), h, p, l.getGameTime(), true); }
    }
    static void onUseBlock(PlayerInteractEvent.RightClickBlock e) {
        if (!(e.getLevel() instanceof ServerLevel l) || e.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND) return;
        if (!l.getBlockState(e.getPos()).is(VigilBlocks.CAGE.get())) return;
        hitChain(l, e.getPos(), e.getEntity());
    }

    // ================================================================ 감염된 피 병
    public static final String BLOOD = "encroach_vigil_blood";
    static void onProjectile(ProjectileImpactEvent e) {
        if (!(e.getProjectile() instanceof ThrownPotion tp) || !tp.getPersistentData().getBoolean(BLOOD) || !(tp.level() instanceof ServerLevel l)) return;
        Vec3 at = e.getRayTraceResult().getLocation();
        l.sendParticles(new DustParticleOptions(new Vector3f(0.55F, 0.02F, 0.04F), 1.6F), at.x, at.y + 0.2, at.z, 30, 0.8, 0.3, 0.8, 0.05);
        l.playSound(null, at.x, at.y, at.z, SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.0F, 1.2F);
        for (LivingEntity t : l.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(2.0), x -> !(x instanceof PmcEntity m && m.vigil()))) {
            t.addEffect(new MobEffectInstance(ModEffects.BLOOD_SPLASH, 100, 0, false, false, true));   // 시야가 붉게 번짐 (5초)
            if (com.example.encroach.item.GasMaskItem.protects(t)) com.example.encroach.item.GasMaskItem.spend(t, com.example.encroach.item.GasMaskItem.COST_CLOUD * 4);
            else if (l.random.nextBoolean()) com.example.encroach.effect.MyceliumEffect.stack(t);           // 방독면이 없으면 감염이 조금 (물림 한 번보다 약하게)
        }
    }

    // ================================================================ 라디오 · 말
    /** 켜 둔 라디오가 이 쉼터 방송을 받음 — 하루 동안 한 글자도 안 바뀌는 같은 말 (방향 · 거리만) */
    public static MutableComponent radioLine(ServerLevel l, BlockPos radio) {
        if (bound == null) return null;
        long now = l.getGameTime();
        for (VigilData.Shelter h : VigilData.get(bound).shelters) {
            if (now > h.end || h.state == VigilData.FIGHT) continue;
            BlockPos o = h.out();
            double dx = o.getX() - radio.getX(), dz = o.getZ() - radio.getZ();
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist > 600) continue;
            int oct = Math.floorMod((int) Math.round(Math.atan2(dx, -dz) / (Math.PI / 4)), 8);   // 0 = 북 (−z), 시계 방향
            int m = (int) Math.max(50, Math.round(dist / 50.0) * 50);
            return Component.translatable("vigil.encroach.radio", Component.translatable("vigil.encroach.dir." + oct), m);
        }
        return null;
    }
    /** 쉼터에서만: 인도자가 낮게 말함 (평소 신도는 말이 없음) — 근처 16칸 자막 */
    static void say(PmcEntity m, String key) {
        if (!(m.level() instanceof ServerLevel sl)) return;
        Component msg = Component.empty().append(Component.translatable("faction.encroach.vigilia").withStyle(ChatFormatting.WHITE))
                .append(Component.translatable("radio.encroach." + key).withStyle(ChatFormatting.GRAY));
        for (ServerPlayer p : sl.players()) if (p.distanceToSqr(m) < 16 * 16) p.displayClientMessage(msg, true);
    }

    // ================================================================ 시험 명령
    public static String test(ServerPlayer p) {
        ServerLevel l = p.serverLevel(); VigilData d = VigilData.get(l.getServer());
        if (!d.shelters.isEmpty()) return "already open";
        VigilData.Shelter h = start(l, d, p.blockPosition(), 0, 40, l.getGameTime());
        return h == null ? "no building found within 40 blocks" : "shelter at " + h.out().toShortString();
    }
    public static int clear(ServerLevel l) {
        VigilData d = VigilData.get(l.getServer()); int n = d.shelters.size();
        for (VigilData.Shelter h : new ArrayList<>(d.shelters)) finish(l, d, h);
        return n;
    }
}
