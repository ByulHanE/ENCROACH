package com.example.encroach.quarantine;

import com.example.encroach.body.Bite;
import com.example.encroach.core.EncroachEvents;
import com.example.encroach.core.RedMoon;
import com.example.encroach.effect.ModEffects;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.entity.npc.PmcEntity;
import com.example.encroach.entity.npc.PmcSquad;
import com.example.encroach.entity.npc.StateLaw;
import com.example.encroach.entity.npc.StateSpawns;
import com.example.encroach.supply.SupplyEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 방역 봉쇄선 (12/11, 포자 폭풍을 대신함 — 감염은 감염체에게서 옮고, 막는 건 국가 방역군). 아르케 제약은 사태를 부인할 뿐 나서지 않음.
 * 라디오 예보 → 2분 뒤 반경 64칸 구역 둘레에 검문소 4곳(방호벽 · 꼬깔 · 모래주머니 + 방역군 3명), 검문소 사이 순찰 분대 → 8~12분 뒤 해제.
 * 검문: 통로에 들어서면 "정지" → 측정기 검사(5초) → 장비로 가린 곳이 있으면 벗으라고 요구(15초, 거부 = 적대) → 드러난 몸 확인
 *   감염 3단계 이상 · 생상처 = 사격 / 딱지 · 붕대 · (감염된 채) 흉터 = 정밀 검사(5초) → 감염이면 사격 · 아니면 통과 /
 *   감염 1~2단계인데 상처가 안 보임 = 통과 거부(돌려보냄) / 깨끗함 = 통과 (이번 봉쇄 동안 자유롭게 드나듦).
 * 검사 중 달아나면 · 검문 없이 선을 넘다 병사 눈에 띄면 적대(수배). 봉쇄 안쪽엔 정리되지 않은 감염체가 계속 몰려듦.
 * 열려 있던 캐러밴 장터는 길이 막혀 문을 닫음. 붉은 달 · 보급 투하 중엔 미뤄짐.
 */
public final class Blockade {
    private Blockade() {}
    public static final String TAG = "encroach_blockade";
    private static final Block[] OURS = {Blocks.SMOOTH_STONE, Blocks.SMOOTH_STONE_SLAB, Blocks.ORANGE_CONCRETE, Blocks.SMOOTH_SANDSTONE, Blocks.SANDSTONE_SLAB};

    enum St { STOP, STRIP, DEEP }
    static final class Insp { int cp; St st; long until; UUID guard; }
    private static final Map<UUID, Insp> INSP = new HashMap<>();
    private static final Map<UUID, Boolean> INSIDE = new HashMap<>();
    private static final Map<UUID, Long> TURNED = new HashMap<>();
    private static long lastSpawn = -1;

    public static void init() {
        NeoForge.EVENT_BUS.addListener(Blockade::serverTick);
        NeoForge.EVENT_BUS.addListener(Blockade::onJoin);
    }

    static void radio(ServerLevel l, Component m) {
        Component line = Component.literal("♪ ").append(Component.translatable("news.encroach.prefix").withStyle(ChatFormatting.DARK_AQUA)).append(" ").append(m);
        for (ServerPlayer p : SupplyEvents.listeners(l)) p.sendSystemMessage(line);
    }
    /** 까마귀 우편 (12/11): 다음 봉쇄 가운데를 이 사람 근처로 미리 정함 (예보가 아직이면) */
    public static void preRoll(ServerLevel l, BlockadeData d, ServerPlayer p) {
        if (d.active() || d.pre) return;
        int R = QuarantineConfig.RADIUS.get();
        double a = l.random.nextDouble() * Math.PI * 2, off = l.random.nextDouble() * R * 0.8;
        d.pre = true; d.preX = Mth.floor(p.getX() + Math.cos(a) * off); d.preZ = Mth.floor(p.getZ() + Math.sin(a) * off); d.setDirty();
    }
    static long interval(RandomSource r) {
        int a = QuarantineConfig.INTERVAL_MIN.get(), b = Math.max(a, QuarantineConfig.INTERVAL_MAX.get());
        return a + (long) (r.nextDouble() * (b - a));
    }

    // ================================================================== 흐름
    static void serverTick(ServerTickEvent.Post e) {
        ServerLevel l = e.getServer().overworld();
        long now = l.getGameTime();
        BlockadeData d = BlockadeData.get(l.getServer());
        if (now % 20 == 3 && !d.leftover.isEmpty()) sweep(l, d, d.leftover);
        switch (d.phase) {
            case BlockadeData.NONE -> {
                if (now % 20 != 0 || !QuarantineConfig.ON.get()) return;
                if (d.next < 0) { d.next = now + interval(l.random); d.setDirty(); }
                if (now >= d.next) {
                    if (RedMoon.active() || com.example.encroach.supply.SupplyData.get(l.getServer()).active() || l.players().isEmpty()) { d.next = now + 1200; d.setDirty(); }
                    else begin(l, d, null, false);
                }
            }
            case BlockadeData.WARNED -> { if (now >= d.startAt) activate(l, d); }
            case BlockadeData.ACTIVE -> {
                if (now >= d.endAt) { end(l, d); return; }
                if (now % 20 == 0) { build(l, d); patrol(l, d, now); crossing(l, d, now); spawns(l, d, now); }
                if (now % 10 == 5) inspect(l, d, now);
            }
            default -> {}
        }
    }

    /** 예보 (here = 내 자리 가운데로 바로 시작) */
    public static boolean begin(ServerLevel l, BlockadeData d, ServerPlayer at, boolean here) {
        List<ServerPlayer> ps = l.players();
        if (at == null && ps.isEmpty()) return false;
        ServerPlayer c = at != null ? at : ps.get(l.random.nextInt(ps.size()));
        int R = QuarantineConfig.RADIUS.get();
        double a = l.random.nextDouble() * Math.PI * 2, off = here ? 0 : l.random.nextDouble() * R * 0.8;
        d.clearRun();
        d.cx = Mth.floor(c.getX() + Math.cos(a) * off); d.cz = Mth.floor(c.getZ() + Math.sin(a) * off); d.radius = R;
        if (d.pre && at == null) { d.cx = d.preX; d.cz = d.preZ; }                     // 까마귀 우편이 미리 판 자리 (12/11)
        d.pre = false;
        int n = QuarantineConfig.CHECKPOINTS.get();
        double a0 = l.random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < n; i++) {
            double ang = a0 + i * Math.PI * 2 / n;
            d.cps.add(new BlockPos(Mth.floor(d.cx + Math.cos(ang) * R), 0, Mth.floor(d.cz + Math.sin(ang) * R)));
            d.built.add(false); d.guards.add(new ArrayList<>());
        }
        long now = l.getGameTime();
        d.startAt = now + (here ? 0 : QuarantineConfig.WARN.get());
        int lo = QuarantineConfig.LENGTH_MIN.get(), hi = Math.max(lo, QuarantineConfig.LENGTH_MAX.get());
        d.endAt = d.startAt + lo + l.random.nextInt(hi - lo + 1);
        d.phase = BlockadeData.WARNED;
        d.setDirty();
        INSP.clear(); INSIDE.clear(); TURNED.clear(); lastSpawn = now;
        if (!here) radio(l, Component.translatable("message.encroach.blockade.warn", d.cx, d.cz, R, QuarantineConfig.WARN.get() / 1200).withStyle(ChatFormatting.GOLD));
        com.example.encroach.caravan.CaravanEvents.blockadeClose(l, d.endAt);        // 캐러밴 장터: 길이 막혀 장을 닫음
        if (here) activate(l, d);
        return true;
    }

    static void activate(ServerLevel l, BlockadeData d) {
        d.phase = BlockadeData.ACTIVE; d.setDirty();
        radio(l, Component.translatable("message.encroach.blockade.start", d.cx, d.cz).withStyle(ChatFormatting.GOLD));
        build(l, d);
    }

    static void end(ServerLevel l, BlockadeData d) {
        for (List<UUID> g : d.guards) for (UUID u : g) discard(l, u);
        for (UUID u : d.patrol) discard(l, u);
        List<Long> all = new ArrayList<>(d.placed);
        sweep(l, d, all);
        d.leftover.addAll(all);                                                          // 못 치운 블록은 청크가 불러와지면 치움
        d.clearRun();
        INSP.clear(); INSIDE.clear(); TURNED.clear();
        d.phase = BlockadeData.NONE; d.next = l.getGameTime() + interval(l.random); d.setDirty();
        radio(l, Component.translatable("message.encroach.blockade.end").withStyle(ChatFormatting.GRAY));
    }
    public static void stop(ServerLevel l) { BlockadeData d = BlockadeData.get(l.getServer()); if (d.active()) end(l, d); }
    public static String status(ServerLevel l) {
        BlockadeData d = BlockadeData.get(l.getServer()); long now = l.getGameTime();
        return switch (d.phase) {
            case BlockadeData.WARNED -> "warned at " + d.cx + " " + d.cz + " r" + d.radius + ", starts in " + (d.startAt - now) / 20 + "s";
            case BlockadeData.ACTIVE -> {
                int b = 0; for (boolean x : d.built) if (x) b++;
                yield "active at " + d.cx + " " + d.cz + " r" + d.radius + ", checkpoints " + b + "/" + d.cps.size() + ", cleared " + d.cleared.size() + ", ends in " + (d.endAt - now) / 20 + "s";
            }
            default -> "none, next in " + Math.max(0, d.next - now) / 20 + "s";
        };
    }
    private static void discard(ServerLevel l, UUID u) { Entity e = l.getEntity(u); if (e != null) e.discard(); }

    /** 이번 봉쇄가 아닌(끝난 · 지난) 봉쇄 병사가 청크와 함께 불러와지면 없앰 */
    static void onJoin(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide() || !(e.getEntity() instanceof PmcEntity m) || !m.getTags().contains(TAG) || !(e.getLevel() instanceof ServerLevel sl)) return;
        BlockadeData d = BlockadeData.get(sl.getServer());
        if (!d.active() || !d.isGuard(m.getUUID())) e.setCanceled(true);
    }

    // ================================================================== 검문소 짓기
    static void build(ServerLevel l, BlockadeData d) {
        for (int i = 0; i < d.cps.size(); i++) {
            if (d.built.get(i)) continue;
            BlockPos c = d.cps.get(i);
            if (!l.hasChunkAt(c)) continue;
            double ux = c.getX() - d.cx, uz = c.getZ() - d.cz, len = Math.max(1, Math.sqrt(ux * ux + uz * uz));
            ux /= len; uz /= len;
            BlockPos s = null;
            for (int k = 0; k < 8 && s == null; k++) {                                   // 물 위면 안쪽으로 4칸씩 당김
                BlockPos t = BlockPos.containing(c.getX() - ux * 4 * k, 0, c.getZ() - uz * 4 * k);
                if (!l.hasChunkAt(t)) break;
                int y = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, t.getX(), t.getZ());
                if (l.getBlockState(new BlockPos(t.getX(), y - 1, t.getZ())).getFluidState().isEmpty()) s = new BlockPos(t.getX(), y, t.getZ());
            }
            if (s == null) { d.built.set(i, true); continue; }                          // 온통 물: 이 검문소는 없음
            d.cps.set(i, s);
            boolean radialX = Math.abs(ux) >= Math.abs(uz);
            int tx = radialX ? 0 : 1, tz = radialX ? 1 : 0;                               // 방호벽 줄 방향 (둘레를 따라)
            int ix = radialX ? -(int) Math.signum(ux) : 0, iz = radialX ? 0 : -(int) Math.signum(uz);   // 안쪽(구역 가운데 쪽)
            BlockState wall = Blocks.SMOOTH_STONE.defaultBlockState(), wallTop = Blocks.SMOOTH_STONE_SLAB.defaultBlockState();
            BlockState cone = Blocks.ORANGE_CONCRETE.defaultBlockState();
            BlockState sand = Blocks.SMOOTH_SANDSTONE.defaultBlockState(), sandTop = Blocks.SANDSTONE_SLAB.defaultBlockState();
            for (int t = -5; t <= 5; t++) {                                              // 방호벽 (가운데 1칸 통로, 양옆 꼬깔)
                if (t == 0) continue;
                int x = s.getX() + tx * t, z = s.getZ() + tz * t;
                if (Math.abs(t) == 1) column(l, d, x, z, cone, null); else column(l, d, x, z, wall, wallTop);
            }
            for (int t = 2; t <= 4; t++) column(l, d, s.getX() + tx * t + ix * 4, s.getZ() + tz * t + iz * 4, sand, sandTop);   // 모래주머니 (기관총 자리)
            column(l, d, s.getX() + ix * 3 + tx * -3, s.getZ() + iz * 3 + tz * -3, cone, null);
            // 병사
            BlockPos post = s.offset(ix * 2, 0, iz * 2);
            int n = QuarantineConfig.GUARDS.get();
            List<PmcEntity.Role> roles = new ArrayList<>();
            roles.add(PmcEntity.Role.POLICE);
            for (int k = 1; k < n; k++) roles.add(k == 2 ? PmcEntity.Role.SOLDIER_MG : PmcEntity.Role.SOLDIER);
            List<PmcEntity> sq = StateSpawns.spawn(l, post, l.random, roles, 1);
            for (PmcEntity m : sq) {
                m.setHome(post); m.addTag(TAG);
                if (m.role == PmcEntity.Role.SOLDIER_MG) {
                    BlockPos mg = s.offset(tx * 3 + ix * 5, 0, tz * 3 + iz * 5);
                    m.moveTo(mg.getX() + 0.5, l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, mg.getX(), mg.getZ()), mg.getZ() + 0.5, m.getYRot(), 0);
                }
                d.guards.get(i).add(m.getUUID());
            }
            PmcSquad.form(sq, post);
            for (PmcEntity m : sq) l.addFreshEntity(m);
            d.built.set(i, true);
            d.setDirty();
            if (QuarantineConfig.PATROL.get() && d.patrol.isEmpty()) {                 // 순찰 분대: 첫 검문소에서 출발
                List<PmcEntity> pt = StateSpawns.spawn(l, s.offset(ix * 6, 0, iz * 6), l.random, StateSpawns.roles(PmcEntity.Role.SOLDIER, 3), 2);
                for (PmcEntity m : pt) { m.addTag(TAG); d.patrol.add(m.getUUID()); }
                PmcSquad.form(pt, null);
                for (PmcEntity m : pt) l.addFreshEntity(m);
                d.patrolLeg = i;
            }
        }
    }
    /** 땅 위 한 칸(+ 위에 한 칸): 비어 있거나 풀 같은 자리에만, 아래가 단단할 때만 — 놓은 자리는 기록 */
    private static void column(ServerLevel l, BlockadeData d, int x, int z, BlockState low, BlockState top) {
        if (!l.hasChunk(x >> 4, z >> 4)) return;
        BlockPos a = new BlockPos(x, l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
        if (!l.getBlockState(a).canBeReplaced() || !l.getBlockState(a.below()).isFaceSturdy(l, a.below(), Direction.UP)) return;
        l.setBlock(a, low, 3); d.placed.add(a.asLong());
        if (top != null && l.getBlockState(a.above()).canBeReplaced()) { l.setBlock(a.above(), top, 3); d.placed.add(a.above().asLong()); }
    }
    /** 우리가 놓은 블록 치우기 (청크가 불러와진 것만, 그새 바뀐 블록은 그대로) — 치운 건 목록에서 뺌 */
    private static void sweep(ServerLevel l, BlockadeData d, List<Long> list) {
        boolean any = false;
        for (int k = list.size() - 1; k >= 0; k--) {
            BlockPos p = BlockPos.of(list.get(k));
            if (!l.hasChunkAt(p)) continue;
            Block b = l.getBlockState(p).getBlock();
            for (Block o : OURS) if (b == o) { l.setBlock(p, Blocks.AIR.defaultBlockState(), 3); break; }
            list.remove(k); any = true;
        }
        if (any) d.setDirty();
    }

    // ================================================================== 순찰 · 안쪽 감염체
    static void patrol(ServerLevel l, BlockadeData d, long now) {
        if (d.patrol.isEmpty() || d.cps.isEmpty() || now % 1200 != 0) return;
        PmcSquad sq = null;
        for (UUID u : d.patrol) if (l.getEntity(u) instanceof PmcEntity m && m.isAlive()) { sq = m.squad(); break; }
        if (sq == null) return;
        d.patrolLeg = (d.patrolLeg + 1) % d.cps.size();
        BlockPos c = d.cps.get(d.patrolLeg);
        double ux = d.cx - c.getX(), uz = d.cz - c.getZ(), len = Math.max(1, Math.sqrt(ux * ux + uz * uz));
        sq.sendTo(BlockPos.containing(c.getX() + ux / len * 6, c.getY(), c.getZ() + uz / len * 6), now);
        d.setDirty();
    }
    static void spawns(ServerLevel l, BlockadeData d, long now) {
        int every = QuarantineConfig.SPAWN_EVERY.get(), cnt = QuarantineConfig.SPAWN_COUNT.get();
        if (cnt <= 0 || now - lastSpawn < every) return;
        lastSpawn = now;
        for (ServerPlayer p : l.players()) {
            if (p.isSpectator() || p.isCreative() || !inside(d, p.getX(), p.getZ())) continue;
            int have = l.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(48), EncroachEvents::isInfected).size();
            for (int i = 0; i < cnt && have < QuarantineConfig.SPAWN_MAX.get(); i++) {
                double a = l.random.nextDouble() * Math.PI * 2, r = 20 + l.random.nextDouble() * 16;
                int x = Mth.floor(p.getX() + Math.cos(a) * r), z = Mth.floor(p.getZ() + Math.sin(a) * r);
                if (!inside(d, x, z) || !l.hasChunk(x >> 4, z >> 4)) continue;
                BlockPos at = new BlockPos(x, l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
                if (!l.getBlockState(at.below()).getFluidState().isEmpty()) continue;
                var m = ModEntities.INFECTED_HUMAN.get().create(l);
                if (m == null) continue;
                m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, l.random.nextFloat() * 360, 0);
                m.finalizeSpawn(l, l.getCurrentDifficultyAt(at), MobSpawnType.EVENT, null);
                l.addFreshEntity(m);
                have++;
            }
        }
    }
    static boolean inside(BlockadeData d, double x, double z) {
        double dx = x - d.cx, dz = z - d.cz;
        return dx * dx + dz * dz < (double) d.radius * d.radius;
    }

    // ================================================================== 검문
    static void inspect(ServerLevel l, BlockadeData d, long now) {
        int ir = QuarantineConfig.INSPECT_RADIUS.get();
        for (ServerPlayer p : l.players()) {
            UUID id = p.getUUID();
            if (p.isSpectator() || p.isCreative() || !p.isAlive()) { INSP.remove(id); continue; }
            if (StateLaw.wanted(p, now)) { INSP.remove(id); continue; }
            Insp in = INSP.get(id);
            if (in != null) {
                BlockPos c = d.cps.get(in.cp);
                PmcEntity g = l.getEntity(in.guard) instanceof PmcEntity m && m.isAlive() ? m : null;
                if (g == null) { INSP.remove(id); continue; }                          // 검사하던 병사가 쓰러짐
                if (hdist(p, c) > ir + 3) { hostile(l, d, p, "run", now); continue; }  // 검사 중 달아남
                g.getNavigation().stop(); g.getLookControl().setLookAt(p, 30, 30);
                int left = (int) Math.max(0, (in.until - now + 19) / 20);
                switch (in.st) {
                    case STOP -> { bar(p, "bar_scan", left); if (now >= in.until) afterStop(l, d, p, in, now); }
                    case STRIP -> {
                        if (covering(p).isEmpty()) evaluate(l, d, p, in, now);
                        else if (now >= in.until) hostile(l, d, p, "refuse", now);
                        else bar(p, "bar_strip", left);
                    }
                    case DEEP -> {
                        bar(p, "bar_deep", left);
                        if (now >= in.until) { if (infection(p) > 0) hostile(l, d, p, "latent", now); else pass(l, d, p, in); }
                    }
                }
                continue;
            }
            if (d.cleared.contains(id)) continue;
            Long tu = TURNED.get(id);
            if (tu != null && now < tu) continue;
            for (int i = 0; i < d.cps.size(); i++) {
                if (!d.built.get(i)) continue;
                BlockPos c = d.cps.get(i);
                if (hdist(p, c) > ir || Math.abs(p.getY() - c.getY()) > 4) continue;
                PmcEntity g = guardAt(l, d, i, c);
                if (g == null) continue;                                                  // 지키는 병사가 없는 검문소는 그냥 지나감
                Insp n = new Insp(); n.cp = i; n.st = St.STOP; n.until = now + QuarantineConfig.INSPECT_TICKS.get(); n.guard = g.getUUID();
                INSP.put(id, n);
                say(g, p, "stop", ChatFormatting.YELLOW);
                l.playSound(null, g.getX(), g.getY(), g.getZ(), SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.NEUTRAL, 0.8F, 1.6F);   // 측정기 켜는 소리
                break;
            }
        }
    }
    private static PmcEntity guardAt(ServerLevel l, BlockadeData d, int i, BlockPos c) {
        PmcEntity best = null; double bd = 12 * 12;
        for (UUID u : d.guards.get(i))
            if (l.getEntity(u) instanceof PmcEntity m && m.isAlive() && !m.downed()) { double dd = m.distanceToSqr(c.getX() + 0.5, c.getY(), c.getZ() + 0.5); if (dd < bd) { bd = dd; best = m; } }
        return best;
    }
    static double hdist(ServerPlayer p, BlockPos c) { double dx = p.getX() - (c.getX() + 0.5), dz = p.getZ() - (c.getZ() + 0.5); return Math.sqrt(dx * dx + dz * dz); }

    static void afterStop(ServerLevel l, BlockadeData d, ServerPlayer p, Insp in, long now) {
        List<EquipmentSlot> cov = covering(p);
        if (cov.isEmpty()) { evaluate(l, d, p, in, now); return; }
        in.st = St.STRIP; in.until = now + QuarantineConfig.STRIP_TICKS.get();
        MutableComponent what = Component.empty();
        for (int k = 0; k < cov.size(); k++) { if (k > 0) what.append(", "); what.append(Component.translatable("quarantine.encroach.slot." + cov.get(k).getName())); }
        say(g(l, in), p, "strip", ChatFormatting.YELLOW, what, QuarantineConfig.STRIP_TICKS.get() / 20);
    }
    static void evaluate(ServerLevel l, BlockadeData d, ServerPlayer p, Insp in, long now) {
        int inf = infection(p);
        if (inf >= QuarantineConfig.INFECT_SHOOT.get()) { hostile(l, d, p, "infected", now); return; }
        int w = Bite.visibleWorst(p);
        if (w == Bite.FRESH) { hostile(l, d, p, "bite", now); return; }
        if (w == Bite.SCAB || w == Bite.SCAR && inf > 0) {
            in.st = St.DEEP; in.until = now + QuarantineConfig.DEEP_TICKS.get();
            say(g(l, in), p, w == Bite.SCAB ? "deep" : "deep_scar", ChatFormatting.GOLD);
            return;
        }
        if (inf > 0) {                                                                   // 상처는 안 보이지만 측정기에 감염이 잡힘: 돌려보냄
            INSP.remove(p.getUUID()); TURNED.put(p.getUUID(), now + 600);
            say(g(l, in), p, "turned", ChatFormatting.GOLD);
            return;
        }
        pass(l, d, p, in);
    }
    static void pass(ServerLevel l, BlockadeData d, ServerPlayer p, Insp in) {
        INSP.remove(p.getUUID());
        d.cleared.add(p.getUUID()); d.setDirty();
        say(g(l, in), p, "pass", ChatFormatting.GREEN);
        p.displayClientMessage(Component.translatable("quarantine.encroach.bar_pass").withStyle(ChatFormatting.GREEN), true);
    }
    /** 적대: 수배 + 이번 봉쇄의 모든 분대가 이 사람을 노림 */
    static void hostile(ServerLevel l, BlockadeData d, ServerPlayer p, String key, long now) {
        Insp in = INSP.remove(p.getUUID());
        PmcEntity who = in != null ? g(l, in) : null;
        if (who == null) who = nearestGuard(l, d, p);
        if (who != null) say(who, p, key, ChatFormatting.RED);
        StateLaw.flag(p, now);
        d.cleared.remove(p.getUUID()); d.setDirty();
        List<PmcSquad> done = new ArrayList<>();
        List<UUID> all = new ArrayList<>(d.patrol);
        for (List<UUID> gl : d.guards) all.addAll(gl);
        for (UUID u : all) if (l.getEntity(u) instanceof PmcEntity m && m.isAlive() && m.squad() != null && !done.contains(m.squad())) {
            done.add(m.squad());
            m.squad().markHostile(p, now, null);
        }
    }
    private static PmcEntity g(ServerLevel l, Insp in) { return l.getEntity(in.guard) instanceof PmcEntity m ? m : null; }
    private static PmcEntity nearestGuard(ServerLevel l, BlockadeData d, ServerPlayer p) {
        PmcEntity best = null; double bd = Double.MAX_VALUE;
        List<UUID> all = new ArrayList<>(d.patrol);
        for (List<UUID> gl : d.guards) all.addAll(gl);
        for (UUID u : all) if (l.getEntity(u) instanceof PmcEntity m && m.isAlive()) { double dd = m.distanceToSqr(p); if (dd < bd) { bd = dd; best = m; } }
        return best;
    }

    /** 검문 없이 선을 넘음: 보는 병사가 있으면 적대 */
    static void crossing(ServerLevel l, BlockadeData d, long now) {
        int sight = QuarantineConfig.CROSS_SIGHT.get();
        int ir = QuarantineConfig.INSPECT_RADIUS.get();
        for (ServerPlayer p : l.players()) {
            boolean in = inside(d, p.getX(), p.getZ());
            Boolean was = INSIDE.put(p.getUUID(), in);
            if (was == null || was == in || sight <= 0) continue;
            if (p.isSpectator() || p.isCreative() || d.cleared.contains(p.getUUID()) || INSP.containsKey(p.getUUID()) || StateLaw.wanted(p, now)) continue;
            boolean atGate = false;
            for (BlockPos c : d.cps) if (hdist(p, c) <= ir + 3) { atGate = true; break; }
            if (atGate) continue;
            List<UUID> all = new ArrayList<>(d.patrol);
            for (List<UUID> gl : d.guards) all.addAll(gl);
            for (UUID u : all)
                if (l.getEntity(u) instanceof PmcEntity m && m.isAlive() && m.notices(p, sight)) { hostile(l, d, p, "cross", now); break; }
        }
    }

    // ================================================================== 도움
    /** 측정기에 잡히는 감염 단계 (1부터, 없으면 0) */
    static int infection(ServerPlayer p) { MobEffectInstance m = p.getEffect(ModEffects.MYCELIUM); return m == null ? 0 : m.getAmplifier() + 1; }
    /** 몸을 가린 장비 칸 (머리 · 가슴 · 다리) */
    static List<EquipmentSlot> covering(ServerPlayer p) {
        List<EquipmentSlot> out = new ArrayList<>();
        for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS}) if (!p.getItemBySlot(s).isEmpty()) out.add(s);
        return out;
    }
    static void say(PmcEntity g, ServerPlayer p, String key, ChatFormatting col, Object... args) {
        Component head = g != null && g.role == PmcEntity.Role.POLICE ? Component.translatable("faction.encroach.police").withStyle(ChatFormatting.BLUE)
                : Component.translatable("faction.encroach.army").withStyle(ChatFormatting.DARK_GREEN);
        p.sendSystemMessage(Component.empty().append(head).append(Component.translatable("quarantine.encroach.cp." + key, args).withStyle(col)));
    }
    static void bar(ServerPlayer p, String key, int sec) { p.displayClientMessage(Component.translatable("quarantine.encroach." + key, sec).withStyle(ChatFormatting.YELLOW), true); }
}
