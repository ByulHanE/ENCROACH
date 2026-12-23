package com.example.encroach.wheel;

import com.example.encroach.block.prop.MultiPropBlock;
import com.example.encroach.block.prop.Props;
import com.example.encroach.block.prop.Props2;
import com.example.encroach.core.EncroachData;
import com.example.encroach.core.RedMoon;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.entity.npc.PmcEntity;
import com.example.encroach.entity.npc.Wheel;
import com.example.encroach.entity.prop.TowTruckEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 갱단 3 '녹슨 바퀴' 도로 검문 (12/12 AI 단계). 몸 쓰는 쪽은 entity.npc.Wheel, 통행료 대화는 WheelDialogue.
 *  마크 2~3일마다 (붉은 달 제외) 한 플레이어에게서 120~200칸 떨어진 포장도로(곧은 길, 폭 5~20칸)에 검문소가 섬.
 *  바리케이드: 폐차 2~3대를 길을 가로질러 세우고 (좁은 길은 꽁무니가 인도로 삐져나옴), 두 칸짜리 통로 하나만 남김. 남는 칸은 기름통 · 콘크리트 방벽, 통로 앞엔 라바콘 · 손글씨 '정지 · 통행료' 팻말. 뒤에 견인차.
 *  사람: 우두머리 1 (통로 앞) · 총잡이 1~2 (차 뒤) · 정비공 1~2 (견인차 옆) · 저격수 1 (40~60칸 높은 곳).
 *  건너기: 바리케이드 선을 넘어가면 — 낸 사람은 그냥 · 안 낸 사람은 '누구 눈에 띄었을 때만' 신호 → 검문소 전체 적대 (돌아가도 안 보이면 그만).
 *  하루(설정)가 지나면 문을 닫고, 근처 48칸에 아무도 없을 때 차 · 사람을 걷어 감. 다 쓰러져도 마찬가지.
 */
public final class WheelMod {
    private WheelMod() {}

    public static void init(IEventBus modBus) {
        LowProps.init(modBus);
        NeoForge.EVENT_BUS.addListener(WheelMod::serverTick);
        NeoForge.EVENT_BUS.addListener(WheelDialogue::serverTick);
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> { bound = null; Wheel.POSTS.clear(); SIDES.clear(); MISSING.clear(); GONE_WHY.clear(); });
        NeoForge.EVENT_BUS.addListener(WheelMod::onLeave);
    }

    private static MinecraftServer bound;
    /** 대원이 안 보인 횟수 (1초마다) · 사라진 까닭 (진단) — 12/12: 차 · 팻말만 서고 사람이 없던 경우 */
    static final Map<UUID, Integer> MISSING = new HashMap<>();
    static final Map<UUID, String> GONE_WHY = new HashMap<>();
    static boolean tearingDown;

    /** 대원이 세계에서 빠짐: 죽음 · 감염(숙주 바뀜) · 평화 난이도 등으로 지워졌으면 '죽음'으로 적어 다시 세우지 않음 (청크와 함께 내려간 건 그대로) */
    static void onLeave(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent e) {
        if (e.getLevel().isClientSide() || tearingDown || !(e.getEntity() instanceof PmcEntity m) || !m.wheel() || bound == null) return;
        Entity.RemovalReason why = m.getRemovalReason();
        if (why == null || why == Entity.RemovalReason.UNLOADED_TO_CHUNK || why == Entity.RemovalReason.UNLOADED_WITH_PLAYER) return;
        GONE_WHY.put(m.getUUID(), why.name() + (m.isDeadOrDying() ? " (dead)" : ""));
        WheelData d = WheelData.get(bound);
        for (WheelData.Cp c : d.cps) for (WheelData.Crew w : c.crew) if (w.id.equals(m.getUUID())) { c.dead.add(w.id); d.setDirty(); }
    }

    /** 1초마다: 검문소 둘레가 돌아가는데(엔티티가 틱 도는 거리) 대원이 3초 넘게 세계에 없고 죽은 것도 아니면 → 제자리에 다시 세움 */
    static void heal(ServerLevel l, WheelData d, WheelData.Cp c, long now) {
        if (now >= c.end) return;
        boolean any = false;
        for (Player p : l.players()) if (p.distanceToSqr(Vec3.atCenterOf(c.center())) < 96 * 96) { any = true; break; }
        if (!any) return;
        for (WheelData.Crew w : c.crew) {
            if (l.getEntity(w.id) != null || c.dead.contains(w.id)) { MISSING.remove(w.id); continue; }
            BlockPos post = BlockPos.of(w.post);
            if (!l.isPositionEntityTicking(post)) continue;
            int n = MISSING.merge(w.id, 1, Integer::sum);
            if (n < 3) continue;
            BlockPos at = stand(l, post);
            if (at == null) continue;
            PmcEntity e = Wheel.spawn(l, w.kind, at, w.yaw);
            if (e == null || !l.addFreshEntity(e)) { com.mojang.logging.LogUtils.getLogger().warn("[encroach] Rusty Wheel #{}: crew kind {} could not be re-added at {}", c.id, w.kind, at.toShortString()); continue; }
            com.mojang.logging.LogUtils.getLogger().warn("[encroach] Rusty Wheel #{}: crew kind {} was missing (never in world) — respawned at post {}", c.id, w.kind, at.toShortString());
            MISSING.remove(w.id); Wheel.POSTS.remove(w.id);
            w.id = e.getUUID(); w.post = at.asLong();
            Wheel.POSTS.put(w.id, new Wheel.Post(c.id, w.kind, at, w.yaw));
            d.setDirty();
        }
    }
    /** 검문소 → (플레이어 → 들어온 쪽 · 지금 쪽 · 건너편에서 눈에 띈 시간) */
    static final class Track { int entry, side, seenT; }
    private static final Map<Long, Map<UUID, Track>> SIDES = new HashMap<>();

    public static int sniperRange() { return WheelConfig.RANGE.get(); }
    public static int aimTicks() { return WheelConfig.AIM.get(); }
    static long day(ServerLevel l) { return Math.floorDiv(l.getDayTime(), 24000L); }

    // ================================================================ 조회
    public static boolean hostile(long cp, Player p, long now) {
        if (bound == null) return false;
        WheelData.Cp c = WheelData.get(bound).byId(cp);
        return c != null && c.hostile.containsKey(p.getUUID());
    }
    public static void markHostile(long cp, Player p, long now) {
        if (bound == null) return;
        WheelData d = WheelData.get(bound);
        WheelData.Cp c = d.byId(cp);
        if (c == null) return;
        if (c.hostile.put(p.getUUID(), now) == null) p.displayClientMessage(Component.translatable("wheel.encroach.hostile").withStyle(ChatFormatting.GOLD), true);
        d.setDirty();
    }
    public static boolean paid(long cp, Player p, ServerLevel l) {
        WheelData.Cp c = WheelData.get(l.getServer()).byId(cp);
        if (c == null) return false;
        Long dd = c.paidDay.get(p.getUUID());
        return dd != null && dd == day(l);
    }
    static void pay(long cp, Player p, ServerLevel l) {
        WheelData d = WheelData.get(l.getServer());
        WheelData.Cp c = d.byId(cp);
        if (c == null) return;
        c.paidDay.put(p.getUUID(), day(l)); c.hostile.remove(p.getUUID()); d.setDirty();
    }
    static WheelData.Cp cpOf(PmcEntity m) {
        Wheel.Post po = Wheel.post(m);
        return po == null || bound == null ? null : WheelData.get(bound).byId(po.cp());
    }
    /** 끝난 검문소에서 못 치운 사람 · 견인차: 다시 불러올 때 사라짐 (한 번 쓰고 지움) */
    public static boolean consumeRetired(Entity e) {
        if (!(e.level() instanceof ServerLevel sl)) return false;
        WheelData d = WheelData.get(sl.getServer());
        if (!d.retired.remove(e.getUUID())) return false;
        d.setDirty();
        return true;
    }

    // ================================================================ 틱
    static void serverTick(ServerTickEvent.Post e) {
        MinecraftServer s = e.getServer();
        ServerLevel l = s.overworld();
        WheelData d = WheelData.get(s);
        if (bound != s) { bound = s; Wheel.POSTS.clear(); SIDES.clear(); for (WheelData.Cp c : d.cps) bindPosts(c); }
        long now = l.getGameTime();
        if (s.getTickCount() % 5 == 3) for (WheelData.Cp c : d.cps) watchCrossing(l, c, now);
        if (s.getTickCount() % 20 != 9) return;
        for (WheelData.Cp c : d.cps) heal(l, d, c, now);                       // 사라진 대원 다시 세우기 (12/12)
        // ---- 끝 · 걷기
        d.cps.removeIf(c -> {
            BlockPos ctr = c.center();
            if (!l.hasChunkAt(ctr)) return false;
            boolean anyAlive = false;
            for (WheelData.Crew w : c.crew) { Entity x = l.getEntity(w.id); if (x != null && x.isAlive()) { anyAlive = true; break; } }
            if (!anyAlive && now < c.end) { c.end = now; d.setDirty(); }
            if (now < c.end) return false;
            for (Player p : l.players()) if (p.distanceToSqr(Vec3.atCenterOf(ctr)) < 48 * 48) return false;
            teardown(l, d, c);
            return true;
        });
        // ---- 다음 검문
        if (d.next < 0) { d.next = now + span(l.random); d.setDirty(); }
        if (now < d.next || !d.cps.isEmpty()) return;
        if (!WheelConfig.ON.get() || RedMoon.active() || EncroachData.get(s).phase() < WheelConfig.MIN_PHASE.get()) { d.next = now + 1200; d.setDirty(); return; }
        List<ServerPlayer> ps = new ArrayList<>();
        for (ServerPlayer p : l.players()) if (!p.isCreative() && !p.isSpectator() && p.isAlive()) ps.add(p);
        if (ps.isEmpty()) { d.next = now + 1200; d.setDirty(); return; }
        ServerPlayer p = ps.get(l.random.nextInt(ps.size()));
        WheelData.Cp c = start(l, d, p, WheelConfig.DIST_MIN.get(), WheelConfig.DIST_MAX.get(), false);
        d.next = now + (c == null ? 1200 : span(l.random));
        d.setDirty();
    }
    static long span(RandomSource r) {
        int a = WheelConfig.EVERY_MIN.get(), b = Math.max(a, WheelConfig.EVERY_MAX.get());
        return a + (b > a ? r.nextInt(b - a + 1) : 0);
    }
    static void bindPosts(WheelData.Cp c) {
        for (WheelData.Crew w : c.crew) Wheel.POSTS.put(w.id, new Wheel.Post(c.id, w.kind, BlockPos.of(w.post), w.yaw));
    }

    // ================================================================ 건너기 (보였을 때만 적대)
    /** 구역(길 따라 ±40칸 · 옆으로 ±48칸)에 들어온 쪽을 기억 → 바리케이드 선 건너편으로 넘어가서
     *  · 건너편에서 누구 눈에 5초 넘게 띄면 (우두머리에게 말 걸러 가는 사람은 대화를 열면 멈춤) 또는
     *  · 눈에 띈 채로 건너편으로 빠져나가면 → 신호 · 적대.  한 번도 안 보이고 빠져나가면 '눈을 피해 지나갔다'. */
    static void watchCrossing(ServerLevel l, WheelData.Cp c, long now) {
        BlockPos ctr = c.center();
        if (!l.hasChunkAt(ctr) || now >= c.end) return;
        int ax = c.axis == 0 ? 1 : 0, az = c.axis == 0 ? 0 : 1, nx = az, nz = ax;
        Map<UUID, Track> tracks = SIDES.computeIfAbsent(c.id, k -> new HashMap<>());
        for (ServerPlayer p : l.players()) {
            double dx = p.getX() - (ctr.getX() + 0.5), dz = p.getZ() - (ctr.getZ() + 0.5);
            double along = (dx * ax + dz * az) * c.approach, lat = dx * nx + dz * nz;
            boolean in = Math.abs(lat) <= 48 && Math.abs(along) <= 40 && !p.isCreative() && !p.isSpectator() && p.isAlive();
            Track t = tracks.get(p.getUUID());
            int side = along > 2.5 ? 1 : along < -2.5 ? -1 : 0;
            if (!in) {
                if (t != null) {
                    tracks.remove(p.getUUID());
                    if (t.side != t.entry && owes(l, c, p)) {
                        if (t.seenT > 0) signalOn(l, c, p, now);
                        else p.displayClientMessage(Component.translatable("wheel.encroach.slipped").withStyle(ChatFormatting.DARK_GRAY), true);   // 돌아감 성공
                    }
                }
                continue;
            }
            if (t == null) { if (side == 0) continue; t = new Track(); t.entry = t.side = side; tracks.put(p.getUUID(), t); continue; }
            if (side != 0) t.side = side;
            if (t.side == t.entry || !owes(l, c, p)) { t.seenT = 0; continue; }
            if (Math.abs(along) > 4 && seer(l, c, p) != null) t.seenT += 5; else continue;
            if (t.seenT >= 100) { t.seenT = 0; t.entry = t.side; signalOn(l, c, p, now); }
        }
    }
    static boolean owes(ServerLevel l, WheelData.Cp c, ServerPlayer p) {
        return !c.hostile.containsKey(p.getUUID()) && !paid(c.id, p, l) && !WheelDialogue.talking(p);
    }
    static PmcEntity seer(ServerLevel l, WheelData.Cp c, ServerPlayer p) {
        for (WheelData.Crew w : c.crew)
            if (l.getEntity(w.id) instanceof PmcEntity m && m.isAlive() && !m.downed() && m.distanceTo(p) < (w.kind == Wheel.SNIPER ? sniperRange() : 48) && m.sees(p)) return m;   // 저격수는 멀리서도 봄
        return null;
    }
    static void signalOn(ServerLevel l, WheelData.Cp c, ServerPlayer p, long now) {
        PmcEntity leader = null, any = seer(l, c, p);
        for (WheelData.Crew w : c.crew)
            if (w.kind == Wheel.LEADER && l.getEntity(w.id) instanceof PmcEntity m && m.isAlive() && !m.downed()) leader = m;
        PmcEntity who = leader != null && leader.distanceTo(p) < 40 && !leader.action().gang() ? leader : any;
        if (who == null) { if (leader != null) Wheel.markHostile(leader, p, now); else markHostile(c.id, p, now); return; }
        if (who.action().gang()) { Wheel.markHostile(who, p, now); return; }
        Wheel.signal(who, p);
    }

    // ================================================================ 세우기
    record Site(BlockPos c, int axis, int width) {}

    static boolean roadBlock(BlockState s) {
        if (s.is(Blocks.BLACK_CONCRETE) || s.is(Blocks.GRAY_CONCRETE) || s.is(Blocks.YELLOW_CONCRETE) || s.is(Blocks.WHITE_CONCRETE) || s.is(Blocks.GRAVEL)) return true;
        String id = BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath();
        return id.contains("asphalt") || id.contains("road_line");
    }
    static int surf(ServerLevel l, int x, int z) { return l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1; }
    static boolean roadAt(ServerLevel l, int x, int z) {
        if (!l.hasChunkAt(new BlockPos(x, 0, z))) return false;
        int y = surf(l, x, z);
        return roadBlock(l.getBlockState(new BlockPos(x, y, z)));
    }
    static int run(ServerLevel l, int x, int z, int dx, int dz, int max) {
        int n = 0;
        while (n < max && roadAt(l, x + dx * (n + 1), z + dz * (n + 1))) n++;
        return n;
    }
    /** 곧은 포장도로 한가운데 (교차로 · 광장 아님) */
    static Site site(ServerLevel l, int x, int z) {
        if (!roadAt(l, x, z)) return null;
        int rx = run(l, x, z, 1, 0, 16) + run(l, x, z, -1, 0, 16), rz = run(l, x, z, 0, 1, 16) + run(l, x, z, 0, -1, 16);
        int axis = rx >= rz ? 0 : 1;
        int ax = axis == 0 ? 1 : 0, az = 1 - ax, nx = az, nz = ax;
        if (Math.max(rx, rz) < 24) return null;
        int lo = run(l, x, z, -nx, -nz, 12), hi = run(l, x, z, nx, nz, 12);
        int w = lo + hi + 1;
        if (w < 5 || w > 20) return null;
        int cx = x + nx * ((hi - lo) / 2), cz = z + nz * ((hi - lo) / 2);
        for (int s : new int[]{-9, 9}) {                                         // 앞뒤로도 폭이 비슷해야 (교차로 아님)
            int px = cx + ax * s, pz = cz + az * s;
            if (!roadAt(l, px, pz)) return null;
            int w2 = run(l, px, pz, -nx, -nz, 12) + run(l, px, pz, nx, nz, 12) + 1;
            if (w2 > 20) return null;
        }
        int y0 = surf(l, cx, cz), half = w / 2;
        for (int n = -half; n <= half; n++) if (Math.abs(surf(l, cx + nx * n, cz + nz * n) - y0) > 1) return null;   // 평평해야
        return new Site(new BlockPos(cx, y0, cz), axis, w);
    }

    /** 플레이어에게서 rmin~rmax 칸 떨어진 길에 검문소를 세움 (force: 플레이어 가까이도 허용 — 시험 명령) */
    public static WheelData.Cp start(ServerLevel l, WheelData d, Player p, int rmin, int rmax, boolean force) {
        RandomSource r = l.random;
        for (int i = 0; i < 64; i++) {
            double a = r.nextDouble() * Math.PI * 2, dist = rmin + r.nextDouble() * Math.max(1, rmax - rmin);
            int x = Mth.floor(p.getX() + Math.cos(a) * dist), z = Mth.floor(p.getZ() + Math.sin(a) * dist);
            Site st = site(l, x, z);
            if (st == null) continue;
            if (!force) {
                boolean near = false;
                for (Player o : l.players()) if (o.distanceToSqr(Vec3.atCenterOf(st.c())) < 64 * 64) { near = true; break; }
                if (near) continue;
            }
            WheelData.Cp c = build(l, d, st, p);
            if (c != null) return c;
        }
        return null;
    }

    static float yawOf(double vx, double vz) { return (float) (Math.atan2(-vx, vz) * Mth.RAD_TO_DEG); }

    static WheelData.Cp build(ServerLevel l, WheelData d, Site st, Player p) {
        RandomSource r = l.random;
        BlockPos c = st.c();
        int ax = st.axis() == 0 ? 1 : 0, az = 1 - ax, nx = az, nz = ax;
        double along = (p.getX() - c.getX()) * ax + (p.getZ() - c.getZ()) * az;
        int app = along >= 0 ? 1 : -1;
        WheelData.Cp cp = new WheelData.Cp();
        cp.id = d.nextId++; cp.center = c.asLong(); cp.axis = st.axis(); cp.approach = app; cp.width = st.width();
        cp.born = l.getGameTime(); cp.end = cp.born + WheelConfig.LIFE.get(); cp.mood = r.nextFloat();
        int w = st.width(), nMin = -((w - 1) / 2), nMax = nMin + w - 1;
        int gap = Mth.clamp(nMin + (w - 2) / 2 + r.nextInt(5) - 2, nMin, nMax - 1);
        // ---- 바리케이드: 통로 왼쪽 · 오른쪽 칸을 폐차 → 콘크리트 방벽 → 기름통 순으로 채움
        int[] cars = {0};
        fill(l, cp, c, ax, az, nx, nz, nMin, gap - 1, true, cars, r);
        fill(l, cp, c, ax, az, nx, nz, gap + 2, nMax, false, cars, r);
        // ---- 통로 앞 라바콘 · 팻말, 흩어진 콘
        Direction toward = dirOf(ax * app, az * app);
        prop(l, cp, cell(l, c, ax, az, nx, nz, 3 * app, gap - 1), Props2.TRAFFIC_CONE.get(), toward);
        prop(l, cp, cell(l, c, ax, az, nx, nz, 3 * app, gap + 2), Props2.TRAFFIC_CONE.get(), toward);
        for (int i = 0; i < 3; i++) prop(l, cp, cell(l, c, ax, az, nx, nz, (5 + r.nextInt(3)) * app, nMin + r.nextInt(w)), Props2.TRAFFIC_CONE.get(), toward);
        int signN = gap - 2 >= nMin ? gap - 2 : gap + 3;
        sign(l, cp, cell(l, c, ax, az, nx, nz, 4 * app, signN), ax * app, az * app);
        // ---- 견인차: 바리케이드 뒤 9칸, 통로에서 먼 차선 · 바리케이드 반대쪽을 봄
        int lane = Math.abs(nMin + 1 - gap) > Math.abs(nMax - 1 - gap) ? nMin + 1 : nMax - 1;
        BlockPos tp = cell(l, c, ax, az, nx, nz, -9 * app, lane);
        TowTruckEntity truck = ModEntities.TOW_TRUCK.get().create(l);
        if (truck != null) {
            truck.moveTo(tp.getX() + 0.5, tp.getY(), tp.getZ() + 0.5, yawOf(-ax * app, -az * app), 0);
            if (l.noCollision(truck)) { l.addFreshEntity(truck); cp.truck = truck.getUUID(); }
        }
        // ---- 사람
        List<PmcEntity> crew = new ArrayList<>();
        float face = yawOf(ax * app, az * app);
        addCrew(l, cp, crew, Wheel.LEADER, cell(l, c, ax, az, nx, nz, 3 * app, gap), face);
        int guns = 1 + r.nextInt(2), tools = 1 + r.nextInt(2);
        int[] gn = {Mth.clamp(gap - 4, nMin, nMax), Mth.clamp(gap + 5, nMin, nMax)};
        for (int i = 0; i < guns; i++) addCrew(l, cp, crew, Wheel.GUNNER, cell(l, c, ax, az, nx, nz, -3 * app, gn[i]), face);
        for (int i = 0; i < tools; i++) {
            BlockPos at = cell(l, c, ax, az, nx, nz, (-9 - 2 + i * 4) * app, Mth.clamp(lane + (lane < gap ? 2 : -2), nMin, nMax));
            addCrew(l, cp, crew, Wheel.TOOL, at, yawOf(tp.getX() - at.getX(), tp.getZ() - at.getZ()));
        }
        BlockPos sn = sniperSpot(l, c);
        if (sn != null) addCrew(l, cp, crew, Wheel.SNIPER, sn, yawOf(c.getX() - sn.getX(), c.getZ() - sn.getZ()));
        if (crew.isEmpty()) { teardown(l, d, cp); return null; }
        com.example.encroach.gangmark.GangMarks.paint(l, com.example.encroach.gangmark.GangMarks.RUSTY_WHEEL.get(), c, 5, 18, 2 + r.nextInt(2), true);   // 상징 마크 (12/12): 근처 건물 벽 2~3곳
        bindPosts(cp);
        Wheel.form(l, crew, c);
        d.cps.add(cp); d.setDirty();
        return cp;
    }

    static BlockPos cell(ServerLevel l, BlockPos c, int ax, int az, int nx, int nz, int s, int n) {
        int x = c.getX() + ax * s + nx * n, z = c.getZ() + az * s + nz * n;
        return new BlockPos(x, surf(l, x, z) + 1, z);
    }
    static Direction dirOf(int dx, int dz) { return dx > 0 ? Direction.EAST : dx < 0 ? Direction.WEST : dz > 0 ? Direction.SOUTH : Direction.NORTH; }
    /** 딛고 설 수 있는 바닥: 윗면이 꽉 찬 블록 + 반 블록 · 계단 (12/12: 아스팔트 · 차선 반 블록 도로에서 총잡이 · 정비공이 설 곳을 못 찾아 안 생기던 것) */
    static boolean floor(ServerLevel l, BlockPos b) {
        BlockState s = l.getBlockState(b);
        if (!s.getFluidState().isEmpty()) return false;
        if (s.isFaceSturdy(l, b, Direction.UP) || s.is(net.minecraft.tags.BlockTags.SLABS) || s.is(net.minecraft.tags.BlockTags.STAIRS)) return true;
        var shape = s.getCollisionShape(l, b);
        return !shape.isEmpty() && shape.max(Direction.Axis.Y) >= 0.4;
    }
    /** 윗면이 반 칸 높이인 바닥 (아래쪽 반 블록 등) — 그 위에 놓는 소품은 8px 내린 것을 씀 */
    static boolean half(ServerLevel l, BlockPos b) {
        BlockState s = l.getBlockState(b);
        if (s.getBlock() instanceof net.minecraft.world.level.block.SlabBlock) return s.getValue(net.minecraft.world.level.block.SlabBlock.TYPE) == net.minecraft.world.level.block.state.properties.SlabType.BOTTOM;
        var shape = s.getCollisionShape(l, b);
        if (shape.isEmpty()) return false;
        double top = shape.max(Direction.Axis.Y);
        return top > 0.4 && top < 0.6;
    }
    static boolean free(ServerLevel l, BlockPos p) { BlockState s = l.getBlockState(p); return s.isAir() || s.canBeReplaced(); }

    /** outerLow: 길 가장자리가 n 이 작은 쪽 — 칸이 3~5 칸뿐이면 차 꽁무니를 인도 쪽으로 내밀어 한 대 세움 (막히면 방벽 · 기름통) */
    static void fill(ServerLevel l, WheelData.Cp cp, BlockPos c, int ax, int az, int nx, int nz, int a, int b, boolean outerLow, int[] cars, RandomSource r) {
        int len = b - a + 1;
        if (len >= 3 && len < 6 && cars[0] < 3 && car(l, cp, c, ax, az, nx, nz, outerLow ? b - 5 : a, r.nextInt(3) - 1, r)) { cars[0]++; return; }
        int n = a;
        while (b - n + 1 >= 6 && cars[0] < 3) {
            if (!car(l, cp, c, ax, az, nx, nz, n, r.nextInt(3) - 1, r)) break;
            cars[0]++; n += 6;
        }
        while (n <= b) {
            if (b - n + 1 >= 2 && r.nextFloat() < 0.6F && barrier(l, cp, c, ax, az, nx, nz, n)) { n += 2; continue; }
            prop(l, cp, cell(l, c, ax, az, nx, nz, r.nextInt(2) - 1, n), Props.OIL_DRUM.get(), dirOf(ax, az));
            n++;
        }
    }
    /** 폐차 한 대: 길을 가로질러 (길이 6칸이 길 폭 방향), 앞뒤로 sOff 만큼 들쭉날쭉 */
    static boolean car(ServerLevel l, WheelData.Cp cp, BlockPos c, int ax, int az, int nx, int nz, int n0, int sOff, RandomSource r) {
        BlockPos mid = cell(l, c, ax, az, nx, nz, sOff, n0 + 3);
        MultiPropBlock b = half(l, mid.below()) ? LowProps.WRECKED_SEDAN.get() : Props2.WRECKED_SEDAN.get();   // 반 블록 도로: 8px 내린 차 (12/12)
        int y = mid.getY();
        int cx = c.getX() + ax * sOff, cz = c.getZ() + az * sOff;
        boolean flip = r.nextBoolean();
        Direction f; BlockPos o;
        if (ax == 1) { f = flip ? Direction.SOUTH : Direction.NORTH; o = flip ? new BlockPos(cx + 1, y, cz + n0 + 5) : new BlockPos(cx - 1, y, cz + n0); }
        else { f = flip ? Direction.EAST : Direction.WEST; o = flip ? new BlockPos(cx + n0 + 5, y, cz - 1) : new BlockPos(cx + n0, y, cz + 1); }
        for (int idx : b.valid) if (!free(l, b.posOf(o, f, idx))) return false;
        for (int idx : b.valid) {
            BlockPos q = b.posOf(o, f, idx);
            l.setBlock(q, b.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f).setValue(b.part(), idx), 2 | 16);
            if (idx == b.valid[0]) cp.blocks.add(q.asLong());
        }
        return true;
    }
    static boolean barrier(ServerLevel l, WheelData.Cp cp, BlockPos c, int ax, int az, int nx, int nz, int n) {
        BlockPos o = cell(l, c, ax, az, nx, nz, 0, n);
        MultiPropBlock b = half(l, o.below()) ? LowProps.JERSEY_BARRIER.get() : Props2.JERSEY_BARRIER.get();
        Direction f = nx == 1 ? Direction.NORTH : Direction.EAST;               // 방벽 2칸이 길 폭 방향으로
        for (int idx : b.valid) if (!free(l, b.posOf(o, f, idx))) return false;
        for (int idx : b.valid) l.setBlock(b.posOf(o, f, idx), b.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f).setValue(b.part(), idx), 2 | 16);
        cp.blocks.add(b.posOf(o, f, b.valid[0]).asLong());
        return true;
    }
    static void prop(ServerLevel l, WheelData.Cp cp, BlockPos p, Block b, Direction f) {
        if (!free(l, p) || !floor(l, p.below())) return;
        if (half(l, p.below())) {                                                // 반 블록 도로: 낮은 기름통 · 라바콘 (12/12)
            if (b == Props.OIL_DRUM.get()) b = LowProps.OIL_DRUM.get();
            else if (b == Props2.TRAFFIC_CONE.get()) b = LowProps.TRAFFIC_CONE.get();
        }
        BlockState s = b.defaultBlockState();
        if (s.hasProperty(HorizontalDirectionalBlock.FACING)) s = s.setValue(HorizontalDirectionalBlock.FACING, f);
        l.setBlock(p, s, 3);
        cp.blocks.add(p.asLong());
    }
    /** 손글씨 팻말 '정지 · 통행료' — 다가오는 쪽을 봄, 밀랍칠(못 고침) */
    static void sign(ServerLevel l, WheelData.Cp cp, BlockPos p, int vx, int vz) {
        if (!free(l, p)) return;
        BlockState under = l.getBlockState(p.below());
        if (half(l, p.below()) && under.getBlock() instanceof net.minecraft.world.level.block.SlabBlock) {   // 반 블록 도로: 팻말 밑 반 블록을 한 칸으로 (뜨지 않게) — 걷을 때 되돌림
            l.setBlock(p.below(), under.setValue(net.minecraft.world.level.block.SlabBlock.TYPE, net.minecraft.world.level.block.state.properties.SlabType.DOUBLE), 3);
            cp.raised.add(p.below().asLong());
        }
        int rot = vz > 0 ? 0 : vx < 0 ? 4 : vz < 0 ? 8 : 12;
        l.setBlock(p, Blocks.SPRUCE_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION, rot), 3);
        if (l.getBlockEntity(p) instanceof SignBlockEntity be) {
            SignText t = new SignText().setColor(DyeColor.RED).setHasGlowingText(false);
            for (int i = 0; i < 4; i++) t = t.setMessage(i, Component.translatable("wheel.encroach.sign." + i));
            be.setText(t, true); be.setText(t, false); be.setWaxed(true);
            be.setChanged(); l.sendBlockUpdated(p, l.getBlockState(p), l.getBlockState(p), 3);
        }
        cp.blocks.add(p.asLong());
    }
    static void addCrew(ServerLevel l, WheelData.Cp cp, List<PmcEntity> out, int kind, BlockPos at, float yaw) {
        BlockPos p = stand(l, at);
        if (p == null) return;
        PmcEntity e = Wheel.spawn(l, kind, p, yaw);
        if (e == null) return;
        out.add(e);
        WheelData.Crew w = new WheelData.Crew(); w.id = e.getUUID(); w.kind = kind; w.post = p.asLong(); w.yaw = yaw;
        cp.crew.add(w);
    }
    /** 설 수 있는 칸 (발 · 머리 비고 발밑 단단): 그 자리 → 둘레 2칸 */
    static BlockPos stand(ServerLevel l, BlockPos at) {
        for (int r = 0; r <= 2; r++)
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                int x = at.getX() + dx, z = at.getZ() + dz;
                BlockPos p = new BlockPos(x, surf(l, x, z) + 1, z);
                if (free(l, p) && free(l, p.above()) && floor(l, p.below())) return p;
            }
        return null;
    }
    /** 저격 자리: 40~60칸 둘레에서 높고 검문소가 내려다보이는 곳 (지붕 · 언덕) */
    static BlockPos sniperSpot(ServerLevel l, BlockPos c) {
        BlockPos best = null; double bs = -1e9;
        int a = WheelConfig.SPOT_MIN.get(), b = Math.max(a, WheelConfig.SPOT_MAX.get());
        for (int rr = a; rr <= b; rr += 4)
            for (int deg = 0; deg < 360; deg += 12) {
                int x = c.getX() + Mth.floor(Math.cos(deg * Mth.DEG_TO_RAD) * rr), z = c.getZ() + Mth.floor(Math.sin(deg * Mth.DEG_TO_RAD) * rr);
                if (!l.hasChunkAt(new BlockPos(x, 0, z))) continue;
                int y = surf(l, x, z);
                BlockPos top = new BlockPos(x, y, z), feet = top.above();
                BlockState s = l.getBlockState(top);
                if (!floor(l, top) || !s.getFluidState().isEmpty() || !free(l, feet) || !free(l, feet.above())) continue;
                double h = y - c.getY();
                if (h < 3) continue;
                Vec3 eye = new Vec3(x + 0.5, y + 2.6, z + 0.5), to = Vec3.atCenterOf(c).add(0, 1.5, 0);
                boolean los = l.clip(new ClipContext(eye, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty())).getType() == HitResult.Type.MISS;
                double sc = Math.min(h, 24) + (los ? 30 : 0) + l.random.nextDouble() * 2;
                if (sc > bs) { bs = sc; best = feet; }
            }
        return best == null ? null : toEdge(l, best, c);
    }
    /** 저격 자리를 지붕 · 언덕 끝(검문소 쪽)으로 옮김: 같은 높이로 설 수 있는 칸을 따라 최대 10칸 — 아래가 잘 보이게 (12/12) */
    static BlockPos toEdge(ServerLevel l, BlockPos p, BlockPos c) {
        double dx = c.getX() - p.getX(), dz = c.getZ() - p.getZ(), len = Math.sqrt(dx * dx + dz * dz);
        if (len < 1) return p;
        dx /= len; dz /= len;
        BlockPos cur = p;
        for (int i = 1; i <= 10; i++) {
            BlockPos n = new BlockPos(Mth.floor(p.getX() + 0.5 + dx * i), p.getY(), Mth.floor(p.getZ() + 0.5 + dz * i));
            if (n.equals(cur)) continue;
            if (!com.example.encroach.entity.npc.NpcSight.standable(l, n)) break;
            cur = n;
        }
        return cur;
    }

    // ================================================================ 걷기
    static void teardown(ServerLevel l, WheelData d, WheelData.Cp c) {
        tearingDown = true;
        try { teardown0(l, d, c); } finally { tearingDown = false; }
    }
    static void teardown0(ServerLevel l, WheelData d, WheelData.Cp c) {
        for (long q : c.blocks) {
            BlockPos p = BlockPos.of(q);
            if (!l.hasChunkAt(p)) continue;
            BlockState s = l.getBlockState(p);
            if (s.is(Props2.WRECKED_SEDAN.get()) || s.is(Props2.JERSEY_BARRIER.get()) || s.is(Props2.TRAFFIC_CONE.get()) || s.is(Props.OIL_DRUM.get()) || s.is(Blocks.SPRUCE_SIGN)
                    || s.is(LowProps.WRECKED_SEDAN.get()) || s.is(LowProps.JERSEY_BARRIER.get()) || s.is(LowProps.TRAFFIC_CONE.get()) || s.is(LowProps.OIL_DRUM.get()))
                l.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
        }
        for (long q : c.raised) {                                                  // 팻말 밑에 올린 반 블록 되돌림
            BlockPos p = BlockPos.of(q);
            if (!l.hasChunkAt(p)) continue;
            BlockState s = l.getBlockState(p);
            if (s.getBlock() instanceof net.minecraft.world.level.block.SlabBlock && s.getValue(net.minecraft.world.level.block.SlabBlock.TYPE) == net.minecraft.world.level.block.state.properties.SlabType.DOUBLE)
                l.setBlock(p, s.setValue(net.minecraft.world.level.block.SlabBlock.TYPE, net.minecraft.world.level.block.state.properties.SlabType.BOTTOM), 3);
        }
        for (WheelData.Crew w : c.crew) {
            Wheel.POSTS.remove(w.id);
            Entity x = l.getEntity(w.id);
            if (x != null) x.discard(); else d.retired.add(w.id);
        }
        if (c.truck != null) { Entity x = l.getEntity(c.truck); if (x != null) x.discard(); else d.retired.add(c.truck); }
        SIDES.remove(c.id);
        WheelDialogue.abortFor(c.id, l);
        d.setDirty();
    }
    public static int clearAll(ServerLevel l) {
        WheelData d = WheelData.get(l.getServer());
        int n = d.cps.size();
        for (WheelData.Cp c : d.cps) teardown(l, d, c);
        d.cps.clear(); d.setDirty();
        return n;
    }
    public static List<String> status(ServerLevel l) { return status(l, null); }
    /** 사람마다 한 줄 (12/12 진단): 맡은 일 · 상태(살아 있음 · 쓰러짐 · 죽음 · 안 불러와짐) · 자리와 거리 · 표적 · 보이는지 · 하는 동작 */
    public static List<String> status(ServerLevel l, Player viewer) {
        WheelData d = WheelData.get(l.getServer());
        List<String> out = new ArrayList<>();
        long now = l.getGameTime();
        out.add("Rusty Wheel: next in " + Math.max(0, d.next - now) / 20 + "s, checkpoints " + d.cps.size());
        for (WheelData.Cp c : d.cps) {
            int alive = 0;
            for (WheelData.Crew w : c.crew) { Entity x = l.getEntity(w.id); if (x != null && x.isAlive()) alive++; }
            out.add(" #" + c.id + " at " + c.center().toShortString() + " axis " + (c.axis == 0 ? "X" : "Z") + " width " + c.width + " crew " + alive + "/" + c.crew.size()
                    + " mood " + String.format("%.2f", c.mood) + " paid " + c.paidDay.size() + " hostile " + c.hostile.size() + " ends in " + Math.max(0, c.end - now) / 20 + "s");
            String[] kinds = {"LEADER", "GUNNER", "TOOL", "SNIPER"};
            for (WheelData.Crew w : c.crew) {
                BlockPos post = BlockPos.of(w.post);
                String k = kinds[Mth.clamp(w.kind, 0, 3)];
                Entity x = l.getEntity(w.id);
                String dist = viewer == null ? "" : " you " + (int) Math.sqrt(viewer.distanceToSqr(Vec3.atCenterOf(post))) + "m";
                if (x == null) {
                    boolean loaded = l.isLoaded(post);
                    String why = GONE_WHY.get(w.id);
                    out.add("   " + k + " post " + post.toShortString() + dist + (d.retired.contains(w.id) ? " RETIRED" : c.dead.contains(w.id) ? " DEAD" + (why != null ? " (" + why + ")" : "")
                            : loaded ? " MISSING " + MISSING.getOrDefault(w.id, 0) + "s (will respawn)" : " NOT LOADED (chunk far)"));
                    continue;
                }
                if (!(x instanceof PmcEntity m)) { out.add("   " + k + " ?"); continue; }
                String st = !m.isAlive() ? "DEAD" : m.downed() ? "DOWN" : "ok";
                double off = Math.sqrt(m.position().distanceToSqr(Vec3.atBottomCenterOf(post)));
                LivingEntity t = m.getTarget();
                String tg = t == null ? "no target" : "target " + (t instanceof Player tp ? tp.getName().getString() : t.getType().toShortString())
                        + " " + (int) m.distanceTo(t) + "m sees=" + m.sees(t);
                String extra = viewer != null && w.kind == Wheel.SNIPER ? " | you " + (int) m.distanceTo(viewer) + "m, sees you=" + m.sees(viewer) + ", hostile=" + c.hostile.containsKey(viewer.getUUID()) + ", range " + sniperRange() : "";
                out.add("   " + k + " " + st + " at " + m.blockPosition().toShortString() + " (" + String.format("%.1f", off) + " from post)" + dist + ", " + tg + ", act " + m.action().name() + extra);
            }
        }
        return out;
    }
}
