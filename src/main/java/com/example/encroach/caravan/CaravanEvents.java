package com.example.encroach.caravan;

import com.example.encroach.core.EncroachEvents;
import com.example.encroach.core.NoiseEvents;
import com.example.encroach.core.RedMoon;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.entity.npc.PmcAction;
import com.example.encroach.entity.npc.PmcEntity;
import com.example.encroach.supply.SupplyEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 캐러밴 장터 진행 (서버, 오버월드, 12/10 · 76). 월드에 한 번에 하나.
 *  예고: 2~3일마다, 개장 시각이 낮(기본 06:00~12:00)이 되게 5분 앞서 — 켜진 라디오 근처 사람에게 좌표 방송. 천둥 · 붉은 달 · 보급 진행 중이면 미룸.
 *  개장: 좌표 근처에서 가장 평평한 7×7칸을 골라 캠프를 차림(입구는 방송 들은 사람 쪽) → 상인(상인 2번)이 짐을 풂 · 호위 2명 · 10분 영업.
 *  영업 중: 2분 뒤부터 감염체 습격 1~2번 (막아 준 사람은 10% 할인) · 15% 무장 세력 습격 (막으면 특별품) · 마감 1분 전 외침 + 방송.
 *  마감: 상인이 짐을 싸고 캠프가 사라짐 → 상인 · 호위는 떠남. 상인을 때리면 바로 철수 + 다음 2번의 장에서 거래 거절.
 *  상인이 죽으면 짐수레만 남고(재고 30%) 다음 장이 하루 늦음.
 */
public final class CaravanEvents {
    private CaravanEvents() {}
    public static final String TAG = "encroach_caravan", RAID_TAG = "encroach_caravan_raid";
    private static final Map<UUID, Long> LINE_CD = new HashMap<>();

    // ================================================================== 캠프 배치 (지역: 앞 = -z = 입구)
    /** {x, z, 종류} 종류: 0 차양 · 1 진열대 A · 2 진열대 B · 3 짐수레 · 4 드럼통 불 · 5 작업등 · 6 경보 간판 */
    static final int[][] LAYOUT = {{0, 0, 0}, {-1, -1, 1}, {1, -1, 2}, {2, 2, 3}, {-2, 2, 4}, {-2, -2, 5}, {3, -3, 6}};
    static final int[][] GUARD_SPOTS = {{-1, -3}, {1, -3}, {-3, 0}, {3, 0}, {-2, 3}, {2, 3}};
    static int[] rot(int facing, int lx, int lz) {
        return switch (Direction.from2DDataValue(facing)) {
            case SOUTH -> new int[]{-lx, -lz};
            case EAST -> new int[]{-lz, lx};
            case WEST -> new int[]{lz, -lx};
            default -> new int[]{lx, lz};
        };
    }
    static BlockPos cell(ServerLevel l, CaravanData d, int lx, int lz) {
        int[] w = rot(d.facing, lx, lz);
        int x = d.cx + w[0], z = d.cz + w[1];
        return new BlockPos(x, l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
    }

    // ================================================================== 말 · 방송
    /** 라디오 방송 (라디오 소식과 같은 머리표 '♪ [라디오]' — 마크 기본 글꼴엔 그림 문자가 없음) */
    static void radio(ServerLevel l, Component m) {
        Component line = Component.literal("♪ ").append(Component.translatable("news.encroach.prefix").withStyle(ChatFormatting.DARK_AQUA)).append(" ").append(m);
        for (ServerPlayer p : SupplyEvents.listeners(l)) p.sendSystemMessage(line);
    }
    /** 상인 말 (머리 위 이름 + 채팅, 24칸 안) — 같은 말은 4초에 한 번 */
    public static void line(PmcEntity m, String key, Object... args) {
        if (!(m.level() instanceof ServerLevel l)) return;
        long now = l.getGameTime();
        Long cd = LINE_CD.get(m.getUUID());
        if (cd != null && now - cd < 80 && !key.equals("closing") && !key.equals("bye")) return;
        LINE_CD.put(m.getUUID(), now);
        Component msg = Component.empty().append(m.getDisplayName().copy().withStyle(ChatFormatting.GOLD)).append(": ")
                .append(Component.translatable("caravan.encroach.line." + key, args).withStyle(ChatFormatting.WHITE));
        for (ServerPlayer p : l.players()) if (p.distanceToSqr(m) < 24 * 24) p.sendSystemMessage(msg);
        net.minecraft.sounds.SoundEvent v = com.example.encroach.sound.ModSounds.caravan(com.example.encroach.caravan.dialogue.CaravanVoiceIds.idFor("caravan.encroach.line." + key), m.masked());
        if (v != null) m.playSound(v, 1.4F, 1.0F);                                                    // 녹음된 외침이면 목소리도 (12/11)
    }

    // ================================================================== 조회
    static PmcEntity merchant(ServerLevel l, CaravanData d) { return d.merchant != null && l.getEntity(d.merchant) instanceof PmcEntity m && m.isAlive() ? m : null; }
    public static boolean merchantAlive(ServerLevel l) {
        CaravanData d = CaravanData.get(l.getServer());
        return (d.phase == CaravanData.OPEN || d.phase == CaravanData.CLOSING && !d.keepCart) && merchant(l, d) != null;
    }
    /** 이번 장에서 거래를 거절당하는 사람 (상인을 때린 뒤 2번의 장) */
    public static boolean refused(ServerPlayer p) {
        Integer b = CaravanData.get(p.server).bans.get(p.getUUID());
        return b != null && b > 0;
    }
    /** 습격을 막아 줘서 이번 장 할인 받는 사람 → 깎는 % (0 = 없음) */
    public static int discount(ServerPlayer p) { return CaravanData.get(p.server).discount.contains(p.getUUID()) ? CaravanConfig.DISCOUNT.get() : 0; }

    // ================================================================== 매 틱
    public static void serverTick(ServerTickEvent.Post e) {
        ServerLevel l = e.getServer().overworld();
        long now = l.getGameTime();
        if (now % 20 != 0) return;
        CaravanData d = CaravanData.get(e.getServer());
        if (!d.pending.isEmpty()) clearPending(l, d);
        if (!CaravanConfig.ENABLED.get() && d.phase == CaravanData.NONE) return;
        if (RedMoon.active() && !d.redMoonSeen) { d.redMoonSeen = true; d.setDirty(); }
        switch (d.phase) {
            case CaravanData.NONE -> {
                if (d.next < 0) { d.next = now + interval(l.random); d.setDirty(); }
                if (now >= d.next) {
                    if (!mayAnnounce(l)) { d.next = now + 1200; d.setDirty(); }
                    else if (!announce(l, d, null, false)) { d.next = now + 1200; d.setDirty(); }
                }
            }
            case CaravanData.ANNOUNCED -> {
                if (now > d.closeAt) { finish(l, d, false); break; }
                if (now >= d.openAt && l.isLoaded(new BlockPos(d.x, 64, d.z)) && nearAny(l, d.x, d.z, 160)) build(l, d);
            }
            case CaravanData.OPEN -> tickOpen(l, d, now);
            case CaravanData.CLOSING -> tickClosing(l, d, now);
            default -> {}
        }
    }
    /** 까마귀 우편 (12/11): 다음 장터 자리를 이 사람 근처로 미리 정함 (예고가 아직이면) */
    public static void preRoll(ServerLevel l, CaravanData d, ServerPlayer p) {
        if (d.active() || d.pre) return;
        int dmin = CaravanConfig.DIST_MIN.get(), dmax = Math.max(dmin, CaravanConfig.DIST_MAX.get());
        int x = p.getBlockX(), z = p.getBlockZ();
        for (int i = 0; i < 12; i++) {
            double a = l.random.nextDouble() * Math.PI * 2, dist = dmin + l.random.nextInt(dmax - dmin + 1);
            x = Mth.floor(p.getX() + Math.cos(a) * dist); z = Mth.floor(p.getZ() + Math.sin(a) * dist);
            if (goodGround(l, x, z)) break;
        }
        d.pre = true; d.preX = x; d.preZ = z; d.setDirty();
    }
    static int interval(RandomSource r) { int a = CaravanConfig.INTERVAL_MIN.get(), b = Math.max(a, CaravanConfig.INTERVAL_MAX.get()); return a + r.nextInt(b - a + 1); }
    static boolean nearAny(ServerLevel l, int x, int z, int r) {
        for (ServerPlayer p : l.players()) { double dx = p.getX() - x, dz = p.getZ() - z; if (dx * dx + dz * dz <= (double) r * r) return true; }
        return false;
    }
    /** 개장 시각이 낮 창 안 · 천둥 아님 · 붉은 달 아님 · 보급 진행 중 아님 */
    static boolean mayAnnounce(ServerLevel l) {
        long open = (l.getDayTime() + CaravanConfig.LEAD.get()) % 24000L;
        int a = CaravanConfig.OPEN_FROM.get(), b = CaravanConfig.OPEN_TO.get();
        boolean inWindow = a <= b ? open >= a && open <= b : open >= a || open <= b;
        if (!inWindow || l.isThundering() || RedMoon.active()) return false;
        if (com.example.encroach.quarantine.BlockadeData.get(l.getServer()).active()) return false;  // 방역 봉쇄 중엔 장이 안 섬 (12/11)
        return !com.example.encroach.supply.SupplyData.get(l.getServer()).active();
    }

    // ================================================================== 예고 방송
    /** by = 명령어로 부른 사람. here = 그 사람 앞 14칸에 바로 차림 (시험용) */
    public static boolean announce(ServerLevel l, CaravanData d, ServerPlayer by, boolean here) {
        List<ServerPlayer> ls = SupplyEvents.listeners(l);
        if (by != null && !ls.contains(by)) ls.add(by);
        if (ls.isEmpty()) return false;
        RandomSource r = l.random;
        ServerPlayer p = by != null ? by : ls.get(r.nextInt(ls.size()));
        int x, z;
        if (here) {
            Vec3 f = p.getLookAngle().multiply(1, 0, 1); f = f.lengthSqr() < 1e-4 ? new Vec3(0, 0, 1) : f.normalize();
            x = Mth.floor(p.getX() + f.x * 14); z = Mth.floor(p.getZ() + f.z * 14);
        } else if (d.pre && by == null) {                                               // 까마귀 우편이 미리 판 자리 (12/11)
            x = d.preX; z = d.preZ;
        } else {
            int dmin = CaravanConfig.DIST_MIN.get(), dmax = Math.max(dmin, CaravanConfig.DIST_MAX.get());
            x = p.getBlockX(); z = p.getBlockZ();
            for (int i = 0; i < 12; i++) {
                double a = r.nextDouble() * Math.PI * 2, dist = dmin + r.nextInt(dmax - dmin + 1);
                x = Mth.floor(p.getX() + Math.cos(a) * dist); z = Mth.floor(p.getZ() + Math.sin(a) * dist);
                if (goodGround(l, x, z)) break;
            }
        }
        long now = l.getGameTime();
        d.pre = false;
        d.phase = CaravanData.ANNOUNCED; d.x = x; d.z = z; d.faceX = p.getBlockX(); d.faceZ = p.getBlockZ();
        d.openAt = here ? now : now + CaravanConfig.LEAD.get(); d.closeAt = d.openAt + CaravanConfig.OPEN.get();
        d.warned = d.keepCart = d.armedDone = d.aborted = false; d.armedAt = -1; d.raids.clear(); d.armed.clear(); d.guards.clear(); d.blocks.clear();
        d.markup = d.redMoonSeen; d.redMoonSeen = false; d.merchant = null;
        d.discount.clear(); d.tamper.clear(); d.greeted.clear();
        d.setDirty();
        if (!here) {
            radio(l, Component.translatable("message.encroach.caravan.broadcast", x, z, CaravanConfig.LEAD.get() / 1200, CaravanConfig.OPEN.get() / 1200).withStyle(ChatFormatting.GOLD));
            for (ServerPlayer q : SupplyEvents.listeners(l)) q.playNotifySound(SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.PLAYERS, 0.8F, 0.8F);
        } else if (l.isLoaded(new BlockPos(x, 64, z))) build(l, d);
        return true;
    }
    /** 물 · 나뭇잎 위가 아님 (안 불러온 곳은 괜찮다고 봄 — 차릴 때 다시 고름) */
    static boolean goodGround(ServerLevel l, int x, int z) {
        if (!l.hasChunk(x >> 4, z >> 4)) return true;
        int y = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        BlockPos b = new BlockPos(x, y - 1, z);
        return l.getFluidState(b).isEmpty() && !l.getBlockState(b).is(BlockTags.LEAVES) && l.canSeeSky(b.above());
    }

    // ================================================================== 캠프 차리기
    static void build(ServerLevel l, CaravanData d) {
        RandomSource r = l.random;
        int bx = d.x, bz = d.z, best = Integer.MAX_VALUE;
        for (int dx = -6; dx <= 6; dx += 2) for (int dz = -6; dz <= 6; dz += 2) {             // 가장 평평한 7×7 (물 · 나뭇잎 · 지붕 밑 제외)
            int x = d.x + dx, z = d.z + dz, lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE; boolean bad = false;
            for (int i = -3; i <= 3 && !bad; i++) for (int k = -3; k <= 3; k++) {
                int h = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x + i, z + k);
                lo = Math.min(lo, h); hi = Math.max(hi, h);
                BlockPos g = new BlockPos(x + i, h - 1, z + k);
                if (!l.getFluidState(g).isEmpty() || l.getBlockState(g).is(BlockTags.LEAVES) || !l.canSeeSky(g.above())) { bad = true; break; }
            }
            int score = (hi - lo) * 10 + Math.abs(dx) + Math.abs(dz) + (bad ? 1000 : 0);
            if (score < best) { best = score; bx = x; bz = z; }
        }
        d.cx = bx; d.cz = bz; d.cy = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
        Direction face = Direction.getNearest(d.faceX - bx, 0, d.faceZ - bz);
        if (face.getAxis() == Direction.Axis.Y) face = Direction.NORTH;
        d.facing = face.get2DDataValue();
        for (int i = -3; i <= 3; i++) for (int k = -3; k <= 3; k++) {                            // 풀 · 꽃 · 눈 치우기
            BlockPos c = cell(l, d, i, k);
            for (int up = 0; up < 3; up++) { BlockPos q = c.above(up); BlockState s = l.getBlockState(q); if (!s.isAir() && s.canBeReplaced() && s.getFluidState().isEmpty()) l.removeBlock(q, false); }
            c = c.below(); BlockState s = l.getBlockState(c);
            if (!s.isAir() && s.canBeReplaced() && s.getFluidState().isEmpty()) l.removeBlock(c, false);
        }
        d.blocks.clear();
        for (int[] e : LAYOUT) {
            BlockPos p = cell(l, d, e[0], e[1]);
            BlockState st = switch (e[2]) {
                case 0 -> Caravan.AWNING.get().defaultBlockState();
                case 1 -> Caravan.DISPLAY.get().defaultBlockState().setValue(CampBlocks.Display.STOCK, 0);
                case 2 -> Caravan.DISPLAY.get().defaultBlockState().setValue(CampBlocks.Display.STOCK, 1);
                case 3 -> Caravan.CART.get().defaultBlockState();
                case 4 -> Caravan.DRUM.get().defaultBlockState();
                case 5 -> Caravan.LANTERN.get().defaultBlockState();
                default -> Caravan.BANNER.get().defaultBlockState();
            };
            if (e[2] == 6 || e[2] == 0) p = p.above();                                            // 경보 간판 · 차양: 땅 위 한 칸 (모델이 땅까지 · 상인이 지붕 아래 섬)
            if (!l.getBlockState(p).canBeReplaced()) continue;
            l.setBlock(p, st.setValue(CampBlocks.FACING, face), 3);
            d.blocks.add(p.immutable());
        }
        long now = l.getGameTime();
        // 상인
        BlockPos home = cell(l, d, 0, 0);
        PmcEntity m = ModEntities.TRADER.get().create(l);
        if (m != null) {
            m.moveTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, face.toYRot(), 0);
            m.finalizeSpawn(l, l.getCurrentDifficultyAt(home), MobSpawnType.EVENT, null);
            if (d.merchantName.isEmpty()) d.merchantName = com.example.encroach.entity.npc.CitizenNames.random(r);   // 같은 상인이 매번 돌아옴
            m.setBaseName(d.merchantName);
            m.makeTrader(2);
            m.setHome(home);
            m.setYRot(face.toYRot()); m.yBodyRot = face.toYRot(); m.yHeadRot = face.toYRot();
            m.getPersistentData().putBoolean(TAG, true);
            m.offers.clear();
            m.offers.addAll(com.example.encroach.econ.CaravanTrades.roll(r, d.markup ? CaravanConfig.RED_MOON.get() : 0, CaravanConfig.JITTER.get(), bx, bz));
            m.offersDay = l.getDayTime() / 24000L;
            l.addFreshEntity(m);
            m.caravanAction(PmcAction.CARAVAN_UNPACK);
            d.merchant = m.getUUID();
        }
        // 호위
        d.guards.clear();
        for (int i = 0; i < CaravanConfig.GUARDS.get() && i < GUARD_SPOTS.length; i++) {
            BlockPos gp = cell(l, d, GUARD_SPOTS[i][0], GUARD_SPOTS[i][1]);
            PmcEntity g = ModEntities.STATE_SOLDIER.get().create(l);
            if (g == null) continue;
            g.moveTo(gp.getX() + 0.5, gp.getY(), gp.getZ() + 0.5, face.toYRot(), 0);
            g.finalizeSpawn(l, l.getCurrentDifficultyAt(gp), MobSpawnType.EVENT, null);
            g.setHome(gp);
            g.getPersistentData().putBoolean(TAG, true);
            l.addFreshEntity(g);
            d.guards.add(g.getUUID());
        }
        // 습격 일정
        d.raids.clear();
        int lo = CaravanConfig.RAIDS_MIN.get(), hi = Math.max(lo, CaravanConfig.RAIDS_MAX.get());
        long from = d.openAt + CaravanConfig.RAID_START.get(), to = Math.max(from + 1, d.closeAt - 2400);
        for (int i = 0, n = lo + r.nextInt(hi - lo + 1); i < n; i++) d.raids.add(from + (long) (r.nextDouble() * (to - from)));
        d.armedAt = r.nextDouble() < CaravanConfig.ARMED.get() ? from + (long) (r.nextDouble() * (to - from)) : -1;
        d.phase = CaravanData.OPEN; d.openAt = Math.min(d.openAt, now);
        d.setDirty();
        radio(l, Component.translatable("message.encroach.caravan.open", d.cx, d.cz, Math.max(1, (d.closeAt - now) / 1200)).withStyle(ChatFormatting.GOLD));
        l.playSound(null, home, SoundEvents.BUNDLE_DROP_CONTENTS, SoundSource.NEUTRAL, 1F, 0.8F);
    }

    // ================================================================== 영업 중
    static void tickOpen(ServerLevel l, CaravanData d, long now) {
        BlockPos c = new BlockPos(d.cx, d.cy, d.cz);
        if (!l.isLoaded(c)) { if (now >= d.closeAt) close(l, d, false); return; }
        PmcEntity m = merchant(l, d);
        if (m == null) { close(l, d, false); return; }                                            // 사라짐 (죽음은 onDeath 가 먼저 처리)
        long day = l.getDayTime() % 24000L;
        boolean lit = day >= 11500 && day < 23500 || now >= d.closeAt - 600;                       // 해 질 녘 · 밤 · 짐 싸기 직전
        boolean infected = false;
        for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(c).inflate(16), x -> x.isAlive() && EncroachEvents.isInfected(x))) { infected = true; break; }
        for (BlockPos b : d.blocks) {
            BlockState s = l.getBlockState(b);
            if (s.is(Caravan.LANTERN.get()) && s.getValue(CampBlocks.Lantern.LIT) != lit) l.setBlock(b, s.setValue(CampBlocks.Lantern.LIT, lit), 3);
            if (s.is(Caravan.BANNER.get()) && now % 40 == 0) {                                     // 깡통 덜그럭: 5칸 안에 사람 · 감염체
                AABB box = new AABB(b).inflate(5);
                boolean near = !l.getEntitiesOfClass(LivingEntity.class, box, x -> x.isAlive() && (x instanceof Player p && !p.isSpectator() || EncroachEvents.isInfected(x))).isEmpty();
                if (near) { l.playSound(null, b, SoundEvents.CHAIN_HIT, SoundSource.BLOCKS, 0.8F, 1.5F + l.random.nextFloat() * 0.3F); l.playSound(null, b, SoundEvents.LANTERN_HIT, SoundSource.BLOCKS, 0.5F, 1.8F); }
            }
        }
        // 상인 동작: 짐을 푼 뒤 — 손님이 없으면 경계 대기, 감염체가 오면 경계 (PmcEntity 가 가까운 위협은 도망)
        PmcAction a = m.action();
        Player near = l.getNearestPlayer(m, 5);
        if (near != null && near.isSpectator()) near = null;
        if (m.packedDown()) {
            if (a == PmcAction.NONE && !infected && near == null && l.random.nextInt(3) == 0) m.caravanAction(PmcAction.CARAVAN_WATCH);
            else if (a == PmcAction.CARAVAN_WATCH && (near != null || infected)) m.caravanAction(PmcAction.NONE);
            else if (a == PmcAction.CARAVAN_ALERT && !infected) m.caravanAction(PmcAction.NONE);
        }
        if (near instanceof ServerPlayer sp && d.greeted.add(sp.getUUID())) { line(m, refused(sp) ? "refuse" : "greet"); m.voice(refused(sp) ? "cv_angry" : "cv_greet"); d.setDirty(); }
        // 습격
        for (int i = 0; i < d.raids.size(); i++) if (d.raids.get(i) > 0 && now >= d.raids.get(i)) { raid(l, c); d.raids.set(i, -1L); d.setDirty(); }
        if (d.armedAt > 0 && now >= d.armedAt) { armed(l, d, c); d.armedAt = -1; d.setDirty(); }
        if (!d.armed.isEmpty() && !d.armedDone) {
            boolean any = false;
            for (UUID u : d.armed) if (l.getEntity(u) instanceof LivingEntity e && e.isAlive()) { any = true; break; }
            if (!any) {                                                                             // 무장 세력을 막아 냄 → 특별품 1개
                d.armedDone = true; d.setDirty();
                for (ServerPlayer sp : l.players()) if (sp.distanceToSqr(m) < 48 * 48) com.example.encroach.rep.Reputation.add(sp, 6);   // 평판 +6
                ItemStack gift = reward(l.random);
                line(m, "armed_thanks");
                if (!gift.isEmpty()) m.spawnAtLocation(gift, 1.0F);
            }
        }
        // 마감
        if (!d.warned && now >= d.closeAt - CaravanConfig.WARN.get()) {
            d.warned = true; d.setDirty();
            line(m, "closing");
            radio(l, Component.translatable("message.encroach.caravan.closing", d.cx, d.cz).withStyle(ChatFormatting.GOLD));
        }
        if (now >= d.closeAt) close(l, d, false);
    }
    static ItemStack reward(RandomSource r) {
        if (r.nextBoolean()) { var sk = com.example.encroach.skill.Skill.values(); return com.example.encroach.item.SkillChipItem.of(sk[r.nextInt(sk.length)], 1 + r.nextInt(2)); }
        var cities = com.example.encroach.world.geo.Places.CITIES;
        return cities.isEmpty() ? ItemStack.EMPTY : com.example.encroach.item.MapChipItem.of(cities.get(r.nextInt(cities.size())));
    }

    /** 감염체 무리 4~6: 24~32칸 밖에서 캠프로 */
    static void raid(ServerLevel l, BlockPos c) {
        RandomSource r = l.random;
        int lo = CaravanConfig.RAID_HOSTS_MIN.get(), hi = Math.max(lo, CaravanConfig.RAID_HOSTS_MAX.get());
        double base = r.nextDouble() * Math.PI * 2;                                                 // 한 방향에서 몰려옴
        for (int i = 0, n = lo + r.nextInt(hi - lo + 1); i < n; i++) {
            EntityType<? extends Mob> type = r.nextFloat() < 0.75F ? ModEntities.INFECTED_HUMAN.get() : ModEntities.INFECTED_CRAWLER.get();
            spawnToward(l, c, type, base + (r.nextDouble() - 0.5) * 0.9, 24 + r.nextInt(9), RAID_TAG);
        }
        NoiseEvents.emit(l, Vec3.atCenterOf(c), 32);
    }
    static Mob spawnToward(ServerLevel l, BlockPos c, EntityType<? extends Mob> type, double a, int dist, String tag) {
        for (int k = 0; k < 6; k++) {
            int x = c.getX() + (int) (Math.cos(a) * dist), z = c.getZ() + (int) (Math.sin(a) * dist);
            BlockPos s = new BlockPos(x, 0, z);
            if (!l.isLoaded(s)) { dist -= 4; continue; }
            int y = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos at = new BlockPos(x, y, z);
            if (!l.getFluidState(at.below()).isEmpty()) { a += 0.4; continue; }
            Mob m = type.create(l);
            if (m == null) return null;
            m.moveTo(x + 0.5, y, z + 0.5, l.random.nextFloat() * 360F, 0);
            m.finalizeSpawn(l, l.getCurrentDifficultyAt(at), MobSpawnType.EVENT, null);
            m.getPersistentData().putBoolean(tag, true);
            l.addFreshEntity(m);
            m.getNavigation().moveTo(c.getX() + 0.5, c.getY(), c.getZ() + 0.5, 1.1);
            return m;
        }
        return null;
    }
    /** 무장 세력 3~4명: 캠프를 털러 옴 */
    static void armed(ServerLevel l, CaravanData d, BlockPos c) {
        double a = l.random.nextDouble() * Math.PI * 2;
        BlockPos at = c.offset((int) (Math.cos(a) * 36), 0, (int) (Math.sin(a) * 36));
        if (!l.isLoaded(at)) return;
        at = new BlockPos(at.getX(), l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ()), at.getZ());
        var sq = com.example.encroach.entity.npc.PmcSpawns.spawnSquad(l, at, 3 + l.random.nextInt(2), false, false, l.random);
        d.armed.clear();
        for (var m : sq) { m.getPersistentData().putBoolean(RAID_TAG, true); l.addFreshEntity(m); m.getNavigation().moveTo(c.getX() + 0.5, c.getY(), c.getZ() + 0.5, 1.0); d.armed.add(m.getUUID()); }
        com.example.encroach.entity.npc.PmcSquad.form(sq, null);
        radio(l, Component.translatable("message.encroach.caravan.armed", d.cx, d.cz).withStyle(ChatFormatting.RED));
    }

    // ================================================================== 철수
    /** abort = 상인이 위협받음 (짐 안 싸고 바로 도망 · 캠프는 10초 뒤 사라짐) */
    static void close(ServerLevel l, CaravanData d, boolean abort) {
        long now = l.getGameTime();
        PmcEntity m = merchant(l, d);
        d.phase = CaravanData.CLOSING; d.aborted = abort;
        if (m != null && !abort) {
            line(m, "bye");
            if (m.packedDown()) m.caravanAction(PmcAction.CARAVAN_PACK);
            d.removeAt = now + PmcAction.CARAVAN_PACK.len + 10;
        } else d.removeAt = now + (abort ? 200 : 20);
        d.goneAt = d.removeAt + 600;
        d.setDirty();
        if (!d.keepCart) radio(l, Component.translatable(abort ? "message.encroach.caravan.aborted" : "message.encroach.caravan.closed").withStyle(ChatFormatting.GRAY));
    }
    static void tickClosing(ServerLevel l, CaravanData d, long now) {
        if (d.removeAt > 0 && now >= d.removeAt) {
            removeCamp(l, d, d.keepCart);
            d.removeAt = -1;
            BlockPos c = new BlockPos(d.cx, d.cy, d.cz);                                            // 떠남: 가장 가까운 사람 반대쪽으로
            Player p = l.getNearestPlayer(d.cx, d.cy, d.cz, 64, false);
            Vec3 away = p == null ? new Vec3(1, 0, 0) : Vec3.atCenterOf(c).subtract(p.position()).multiply(1, 0, 1);
            away = away.lengthSqr() < 1e-3 ? new Vec3(1, 0, 0) : away.normalize();
            Vec3 to = Vec3.atCenterOf(c).add(away.scale(40));
            for (UUID u : everyone(d)) if (l.getEntity(u) instanceof PmcEntity e && e.isAlive() && !d.aborted) { e.setHome(BlockPos.containing(to)); e.getNavigation().moveTo(to.x, to.y, to.z, 0.9); }
            d.setDirty();
        }
        if (d.removeAt < 0 && (now >= d.goneAt || !nearAny(l, d.cx, d.cz, 48))) {
            for (UUID u : everyone(d)) { Entity e = l.getEntity(u); if (e != null) e.discard(); }
            finish(l, d, true);
        }
    }
    static List<UUID> everyone(CaravanData d) { List<UUID> l = new ArrayList<>(d.guards); if (d.merchant != null) l.add(d.merchant); return l; }
    /** 캠프 블록 치우기 (안 불러온 곳은 나중에 — pending) */
    static void removeCamp(ServerLevel l, CaravanData d, boolean keepCart) {
        for (BlockPos b : d.blocks) {
            if (!l.isLoaded(b)) { d.pending.add(b); continue; }
            BlockState s = l.getBlockState(b);
            if (keepCart && s.is(Caravan.CART.get())) continue;
            if (isCamp(s)) {
                if (l.getBlockEntity(b) instanceof CartBE be) { be.vanishing = true; be.clearContent(); }
                l.removeBlock(b, false);
                l.sendParticles(ParticleTypes.POOF, b.getX() + .5, b.getY() + .5, b.getZ() + .5, 8, .4, .3, .4, .02);
            }
        }
        d.blocks.clear(); d.setDirty();
    }
    static boolean isCamp(BlockState s) {
        Block b = s.getBlock();
        return b == Caravan.AWNING.get() || b == Caravan.DISPLAY.get() || b == Caravan.CART.get() || b == Caravan.DRUM.get() || b == Caravan.LANTERN.get() || b == Caravan.BANNER.get();
    }
    static void clearPending(ServerLevel l, CaravanData d) {
        d.pending.removeIf(b -> {
            if (!l.isLoaded(b)) return false;
            BlockState s = l.getBlockState(b);
            if (isCamp(s) && !s.is(Caravan.CART.get())) l.removeBlock(b, false);
            return true;
        });
        d.setDirty();
    }
    /** 끝: 다음 장 예약 · 거래 거절 하나 줄임 */
    static void finish(ServerLevel l, CaravanData d, boolean ran) {
        d.phase = CaravanData.NONE;
        if (ran) d.bans.replaceAll((k, v) -> v - 1);
        d.bans.values().removeIf(v -> v <= 0);
        d.merchant = null; d.guards.clear(); d.armed.clear(); d.discount.clear(); d.tamper.clear(); d.greeted.clear(); d.talked.clear(); d.raids.clear();
        if (d.next <= l.getGameTime()) d.next = l.getGameTime() + interval(l.random);
        d.keepCart = false;
        d.setDirty();
    }

    // ================================================================== 상인을 건드림
    /** 상인이 플레이어에게 맞음 (PmcEntity.hurt) */
    public static void hit(PmcEntity m, ServerPlayer p) {
        ServerLevel l = p.serverLevel();
        CaravanData d = CaravanData.get(l.getServer());
        if (d.phase != CaravanData.OPEN || !m.getUUID().equals(d.merchant)) return;
        threaten(l, d, m, p);
    }
    /** 대화에서 약탈을 고름 (1단계: 바로 전투 — 상인은 도망, 호위가 적대. 2단계에서 90초 · 성공 처리) */
    public static void robStart(ServerPlayer p, PmcEntity m) {
        ServerLevel l = p.serverLevel(); CaravanData d = CaravanData.get(l.getServer());
        if (d.phase == CaravanData.OPEN && m.getUUID().equals(d.merchant)) threaten(l, d, m, p);
        else m.caravanThreat(p);
    }
    static void threaten(ServerLevel l, CaravanData d, PmcEntity m, ServerPlayer p) {
        line(m, "threat");
        d.bans.put(p.getUUID(), CaravanConfig.BAN.get() + 1);                                         // 이번 장 + 다음 2번의 장
        m.caravanThreat(p);
        for (UUID u : d.guards) if (l.getEntity(u) instanceof Mob g && g.isAlive()) g.setTarget(p);
        close(l, d, true);
    }
    /** 진열대 · 짐수레를 함부로 엶: 1번째 경고, 2번째는 상인을 때린 것과 같음 */
    public static void tamper(ServerPlayer p, BlockPos at) {
        ServerLevel l = p.serverLevel();
        CaravanData d = CaravanData.get(l.getServer());
        PmcEntity m = merchant(l, d);
        if (d.phase != CaravanData.OPEN || m == null || p.isCreative() || p.isSpectator()) {
            p.displayClientMessage(Component.translatable("message.encroach.caravan.look"), true); return;
        }
        int n = d.tamper.merge(p.getUUID(), 1, Integer::sum); d.setDirty();
        if (n <= 1) { line(m, "warn"); m.voice("cv_angry"); m.getLookControl().setLookAt(p, 30, 30); }
        else threaten(l, d, m, p);
    }

    // ================================================================== 죽음
    public static void onDeath(LivingDeathEvent e) {
        if (!(e.getEntity().level() instanceof ServerLevel l) || l.dimension() != Level.OVERWORLD) return;
        LivingEntity dead = e.getEntity();
        CaravanData d = CaravanData.get(l.getServer());
        if (d.phase == CaravanData.OPEN && dead.getPersistentData().getBoolean(RAID_TAG) && e.getSource().getEntity() instanceof ServerPlayer p) {
            if (d.discount.add(p.getUUID())) {                                                       // 습격을 막아 줌 → 이번 장 할인 · 평판 +3
                d.setDirty();
                com.example.encroach.rep.Reputation.add(p, 3);
                PmcEntity m = merchant(l, d);
                if (m != null) line(m, "help", CaravanConfig.DISCOUNT.get());
            }
        }
        if (dead instanceof PmcEntity m && m.getUUID().equals(d.merchant) && (d.phase == CaravanData.OPEN || d.phase == CaravanData.CLOSING)) {
            int pct = CaravanConfig.DEATH_STOCK.get();                                               // 짐수레에 재고 일부
            for (BlockPos b : d.blocks) if (l.getBlockEntity(b) instanceof CartBE cart) {
                for (var o : m.offers) {
                    if (o.sell || o.stock <= 0) continue;
                    float k = o.stock * pct / 100F;
                    int n = (int) k + (l.random.nextFloat() < k - (int) k ? 1 : 0);
                    for (int i = 0; i < n; i++) cart.put(o.item.copy());
                }
                break;
            }
            d.keepCart = true;
            d.next = l.getGameTime() + interval(l.random) + CaravanConfig.DEATH_DELAY.get();
            d.merchant = null;
            d.phase = CaravanData.CLOSING; d.aborted = true; d.removeAt = l.getGameTime() + 20; d.goneAt = d.removeAt + 1200;
            d.setDirty();
            radio(l, Component.translatable("message.encroach.caravan.dead", d.cx, d.cz).withStyle(ChatFormatting.DARK_RED));
        }
    }

    // ================================================================== 명령어
    /** 방역 봉쇄 예보 (12/11): 열린 장은 상인이 '길 막힌다, 짐 싼다' 하고 닫고 떠남 · 예고만 된 장은 취소. 다음 장은 봉쇄가 풀린 뒤로 */
    public static void blockadeClose(ServerLevel l, long blockadeEnd) {
        CaravanData d = CaravanData.get(l.getServer());
        if (d.phase == CaravanData.OPEN) {
            PmcEntity m = merchant(l, d);
            if (m != null) { LINE_CD.remove(m.getUUID()); line(m, "blockade"); }
            close(l, d, false);
            radio(l, Component.translatable("message.encroach.caravan.blockade_closed").withStyle(ChatFormatting.GRAY));
        } else if (d.phase == CaravanData.ANNOUNCED) {
            cancel(l);
            radio(l, Component.translatable("message.encroach.caravan.blockade_cancel").withStyle(ChatFormatting.GRAY));
        }
        if (d.next < blockadeEnd + 2400) { d.next = blockadeEnd + 2400; d.setDirty(); }
    }
    public static void cancel(ServerLevel l) {
        CaravanData d = CaravanData.get(l.getServer());
        removeCamp(l, d, false);
        for (UUID u : everyone(d)) { Entity e = l.getEntity(u); if (e != null) e.discard(); }
        d.next = l.getGameTime() + interval(l.random);
        finish(l, d, false);
    }
    public static String status(ServerLevel l) {
        CaravanData d = CaravanData.get(l.getServer());
        long now = l.getGameTime();
        return switch (d.phase) {
            case CaravanData.ANNOUNCED -> "announced @ " + d.x + " " + d.z + ", opens in " + Math.max(0, d.openAt - now) / 20 + "s";
            case CaravanData.OPEN -> "open @ " + d.cx + " " + d.cy + " " + d.cz + ", closes in " + Math.max(0, d.closeAt - now) / 20 + "s";
            case CaravanData.CLOSING -> "closing @ " + d.cx + " " + d.cz;
            default -> "none, next in " + Math.max(0, d.next - now) / 20 + "s";
        };
    }
}
