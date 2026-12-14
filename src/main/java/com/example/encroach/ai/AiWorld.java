package com.example.encroach.ai;

import com.example.encroach.AiConfig;
import com.example.encroach.core.NoiseEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.EventHooks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 2-4 D 막힘 · 닫힌 문 공략 · 유리 깨기 · 몸 쌓기(시작) / G 추적 포기 · 찾기(K 예측 · 숨는 자리) · 포위 대기 · 창문 공포 연출
 * / H 헤엄 · 보트 뒤집기 — 몹 틱(EncroachAi) 과 서버 틱에서 부름.
 */
public final class AiWorld {
    private AiWorld() {}

    static void init() {}

    // ================================================================== 추격 중
    static void tickChase(Mob m, AiMind d, LivingEntity t, long now) {
        if (now < d.stunUntil) return;
        // G 추적 포기: followRange × 1.5 밖으로 10초
        double far = MobAi.chaseRange(m) * EncroachAi.senseMul() * AiConfig.GIVEUP_RANGE.get();
        if (m.distanceTo(t) > far && !MobAi.ownGiveup(m)) {
            if (d.giveupSince == 0) d.giveupSince = now;
            else if (now - d.giveupSince > AiConfig.GIVEUP_SECONDS.get() * 20L) { d.pendingReason = "추적 포기 — 너무 멂"; m.setTarget(null); return; }
        } else d.giveupSince = 0;
        boatRam(m, d, t, now);
        if (!EncroachAi.ground(m) || d.pile != null) return;
        pileStart(m, d, t, now);
        if (d.pile != null) return;
        // 문 · 유리
        if ((m.tickCount + m.getId()) % 10 == 0) { findDoor(m, d, t, now); findGlass(m, d, t, now); }
        if (d.doorPos != null) knock(m, d, now);
        if (d.glassPos != null) bashGlass(m, d, t, now);
        // D 막힘 판정: 20틱 동안 0.5칸 미만 진전
        if (d.stuckRef == null || now - d.stuckRefT >= AiConfig.STUCK_TICKS.get()) {
            if (d.stuckRef != null && m.distanceTo(t) > 2.5 && !EncroachAi.attacking(m) && d.glassPos == null) {
                if (m.position().distanceTo(d.stuckRef) < 0.5) {
                    d.stuckFails++;
                    if (now - d.lastRepath >= AiConfig.REPATH_TICKS.get()) { d.lastRepath = now; m.getNavigation().recomputePath(); }
                    if (d.stuckFails >= AiConfig.STUCK_FAILS.get()) blocked(m, d, t, now);
                } else d.stuckFails = 0;
            }
            d.stuckRef = m.position(); d.stuckRefT = now;
        }
    }

    /** 테스트 1차 A-1: 몸 쌓기 시작 = 대상이 3칸 이상 위 + 가로 3칸 안 + 닿는 길 없음(부분 경로)이 2초 이어짐 (막힘 횟수와 상관없음) */
    static void pileStart(Mob m, AiMind d, LivingEntity t, long now) {
        if (!AiConfig.PILE.get() || !EncroachAi.pileMember(m)) { d.pileWaitSince = 0; return; }
        double up = t.getY() - m.getY(), hx = t.getX() - m.getX(), hz = t.getZ() - m.getZ();
        double xz = AiConfig.PILE_START_XZ.get();
        boolean high = up >= AiConfig.PILE_MIN_HEIGHT.get(), near = hx * hx + hz * hz <= xz * xz;
        if (!high || !near) { d.pileWaitSince = 0; if (d.debugExtra != null && d.debugExtra.startsWith("PILE")) d.debugExtra = null; return; }
        if (now >= d.pathCheckAt) {                                                           // 닿는 길: 10틱마다 경로를 다시 만들어 봄
            d.pathCheckAt = now + 10;
            net.minecraft.world.level.pathfinder.Path p = m.getNavigation().createPath(t, 0);
            d.pathReach = p != null && p.canReach();
        }
        if (d.pathReach) { d.pileWaitSince = 0; d.debugExtra = "PILE 대기 — 길 있음"; return; }
        if (d.pileWaitSince == 0) d.pileWaitSince = now;
        long need = Math.round(AiConfig.PILE_START_SECONDS.get() * 20);
        d.debugExtra = String.format("PILE 대기 %.1f/%.1f초 · 높이 %.1f", (now - d.pileWaitSince) / 20.0, need / 20.0, up);
        if (now - d.pileWaitSince >= need && t.onGround()) {
            BodyPile.join(m, d, t, now);
            if (d.pile != null) { d.stuckFails = 0; d.pileWaitSince = 0; }
        }
    }

    /** 막힘 3번: 문 → 다른 길(4단계~ 반경 ×1.5) → 몸 쌓기 → 포위 대기 → 찾기 */
    static void blocked(Mob m, AiMind d, LivingEntity t, long now) {
        if (d.doorPos != null) { d.stuckFails = 0; return; }                              // 문 앞에서 두드리는 중
        if (!d.detourTried && EncroachAi.st() >= AiConfig.K_DETOUR.get()) {
            d.detourTried = true; d.stuckFails = 1;
            double a = m.getRandom().nextDouble() * Math.PI * 2, r = 6 * 1.5;
            m.getNavigation().moveTo(t.getX() + Math.cos(a) * r, t.getY(), t.getZ() + Math.sin(a) * r, 1.1);
            d.pendingReason = "다른 길 찾기";
            return;
        }
        if (AiConfig.PILE.get() && EncroachAi.pileMember(m) && t.getY() - m.getY() >= AiConfig.PILE_MIN_HEIGHT.get() && t.onGround()) {
            BodyPile.join(m, d, t, now);
            if (d.pile != null) { d.stuckFails = 0; return; }
        }
        boolean indoors = !m.level().canSeeSky(t.blockPosition().above());
        if (indoors && AiConfig.SIEGE_SECONDS.get() > 0) {
            startSiege(m, d, t, now);
            d.pendingReason = "포위 대기 (들어갈 길 없음)";
            m.setTarget(null);
            return;
        }
        d.pendingReason = "막힘 — 찾기로";
        m.setTarget(null);
    }

    // ================================================================== G 놓침 → 찾기 (K 6단계~ 방향 예측, 8단계 숨는 자리)
    static final Map<UUID, List<long[]>> HIDE = new HashMap<>();                       // 플레이어 → [x, y, z, 횟수, 마지막 틱]

    static void lost(Mob m, AiMind d, LivingEntity t, long now) {
        if (d.siegeTarget != null) return;
        d.lostAt = now;
        AiMind.Mem mem = d.memory.get(t.getUUID());
        Vec3 last = mem != null ? mem.lastPos : t.position();
        Vec3 look = last;
        if (EncroachAi.st() >= AiConfig.K_PREDICT.get()) {
            Vec3 v = new Vec3(d.lastTargetVel.x, 0, d.lastTargetVel.z);
            if (v.lengthSqr() > 1e-4) look = last.add(v.normalize().scale(3 + m.getRandom().nextInt(4)));
        }
        if (t instanceof net.minecraft.world.entity.player.Player && EncroachAi.st() >= AiConfig.K_HIDE.get()) {
            List<long[]> spots = HIDE.computeIfAbsent(t.getUUID(), k -> new ArrayList<>());
            long keep = AiConfig.K_HIDE_MIN_SEC.get() * 20L;
            spots.removeIf(s -> now - s[4] > keep);
            long[] hit = null;
            for (long[] s : spots) if (new Vec3(s[0], s[1], s[2]).distanceTo(last) <= 6) { hit = s; break; }
            if (hit == null) spots.add(new long[]{(long) last.x, (long) last.y, (long) last.z, 1, now});
            else { hit[3]++; hit[4] = now; if (hit[3] >= AiConfig.K_HIDE_MIN.get()) look = new Vec3(hit[0], hit[1], hit[2]); }
        }
        CompoundTag pd = m.getPersistentData();
        pd.putLong(NoiseEvents.KEY_POS, BlockPos.containing(look).asLong());
        pd.putLong(NoiseEvents.KEY_UNTIL, now + (long) (MobAi.searchSeconds(m) * 20 * EncroachAi.memoryMul()));
        if (d.pendingReason == null) d.pendingReason = "놓침 (시야 밖)";
    }

    // ================================================================== D 닫힌 문 공략 (나무 문: 3마리 · 15초 / 철문: 파괴 불가)
    static final class DoorRec { int progress; long lastActive; final List<Integer> knockers = new ArrayList<>(); boolean golem; }
    static final Map<ServerLevel, Map<BlockPos, DoorRec>> DOORS = new HashMap<>();

    static boolean closedDoor(BlockState s) {
        if (s.getBlock() instanceof DoorBlock || s.getBlock() instanceof TrapDoorBlock || s.getBlock() instanceof FenceGateBlock)
            return s.hasProperty(BlockStateProperties.OPEN) && !s.getValue(BlockStateProperties.OPEN);
        return false;
    }
    static boolean iron(BlockState s) {
        if (s.getBlock() instanceof DoorBlock db) return !db.type().canOpenByHand();
        return s.is(Blocks.IRON_TRAPDOOR);
    }
    static BlockPos doorBase(ServerLevel l, BlockPos p) {
        BlockState s = l.getBlockState(p);
        if (s.getBlock() instanceof DoorBlock && s.getValue(DoorBlock.HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER) return p.below();
        return p;
    }

    static void findDoor(Mob m, AiMind d, LivingEntity t, long now) {
        ServerLevel l = (ServerLevel) m.level();
        if (d.doorPos != null) {
            if (!closedDoor(l.getBlockState(d.doorPos)) || m.distanceToSqr(Vec3.atCenterOf(d.doorPos)) > 9) d.doorPos = null;
            else return;
        }
        if (m.distanceTo(t) < 1.5) return;
        BlockPos found = null;
        Path path = m.getNavigation().getPath();
        if (path != null && !path.isDone()) {
            for (int i = path.getNextNodeIndex(); i < Math.min(path.getNodeCount(), path.getNextNodeIndex() + 2); i++) {
                Node n = path.getNode(i);
                for (int dy = 0; dy <= 1; dy++) {
                    BlockPos p = new BlockPos(n.x, n.y + dy, n.z);
                    if (closedDoor(l.getBlockState(p)) && m.distanceToSqr(Vec3.atCenterOf(p)) < 6.25) { found = p; break; }
                }
                if (found != null) break;
            }
        }
        if (found == null) {                                                                // 바로 앞 (길이 없어 비비는 경우)
            Vec3 f = Vec3.directionFromRotation(0, m.getYRot()).scale(0.9);
            for (int dy = 0; dy <= 1 && found == null; dy++) {
                BlockPos p = BlockPos.containing(m.getX() + f.x, m.getY() + 0.3 + dy, m.getZ() + f.z);
                if (closedDoor(l.getBlockState(p))) found = p;
            }
        }
        if (found != null) { d.doorPos = doorBase(l, found); d.pendingReason = "닫힌 문 두드림"; }
    }

    static void knock(Mob m, AiMind d, long now) {
        ServerLevel l = (ServerLevel) m.level();
        m.getLookControl().setLookAt(Vec3.atCenterOf(d.doorPos));
        if (m.distanceToSqr(Vec3.atCenterOf(d.doorPos)) > 2.6) m.getNavigation().moveTo(d.doorPos.getX() + 0.5, d.doorPos.getY(), d.doorPos.getZ() + 0.5, 1.0);
        if (now < d.nextKnock) return;
        d.nextKnock = now + AiConfig.DOOR_KNOCK.get();
        d.lastKnock = now;
        m.swing(InteractionHand.MAIN_HAND);
        BlockState s = l.getBlockState(d.doorPos);
        l.levelEvent(iron(s) ? 1020 : 1019, d.doorPos, 0);                                   // 쿵 (나무 · 철)
        NoiseEvents.emit(l, Vec3.atCenterOf(d.doorPos), AiConfig.N_DOOR.get(), NoiseEvents.Kind.DOOR, m);
        DoorRec r = DOORS.computeIfAbsent(l, k -> new HashMap<>()).computeIfAbsent(d.doorPos, k -> new DoorRec());
        if (!r.knockers.contains(m.getId())) r.knockers.add(m.getId());
        if (EncroachAi.id(m).equals("infected_golem")) r.golem = true;
    }

    /** 20틱마다: 문 1블록 안 두드리는 수 ≥ 3 이면 진행도, door_break_ticks(기본 300틱 = 15초)면 부서짐. 모자라면 멈춤, 10초 넘으면 0 */
    static void doorTick(ServerLevel l, long now) {
        Map<BlockPos, DoorRec> map = DOORS.get(l);
        if (map == null) return;
        for (Iterator<Map.Entry<BlockPos, DoorRec>> it = map.entrySet().iterator(); it.hasNext(); ) {
            var e = it.next(); BlockPos p = e.getKey(); DoorRec r = e.getValue();
            BlockState s = l.getBlockState(p);
            if (!closedDoor(s)) { l.destroyBlockProgress(p.hashCode(), p, -1); it.remove(); continue; }
            Vec3 c = Vec3.atBottomCenterOf(p);
            double rad = AiConfig.DOOR_RADIUS.get() + 0.75;
            int n = 0;
            for (Iterator<Integer> ki = r.knockers.iterator(); ki.hasNext(); ) {
                Entity k = l.getEntity(ki.next());
                AiMind kd = k instanceof Mob km ? EncroachAi.peek(km) : null;
                if (kd == null || !k.isAlive() || !p.equals(kd.doorPos) || now - kd.lastKnock > 40) { ki.remove(); continue; }
                double dx = k.getX() - c.x, dz = k.getZ() - c.z;
                if (dx * dx + dz * dz <= rad * rad) n++;
            }
            boolean breakable = !iron(s) || AiConfig.IRON_DOOR.get() || r.golem && AiConfig.GOLEM_IRON_DOOR.get();
            Entity any = r.knockers.isEmpty() ? null : l.getEntity(r.knockers.get(0));
            boolean grief = any != null && EventHooks.canEntityGrief(l, any);
            if (n >= AiConfig.DOOR_MOBS.get() && breakable && grief) {
                r.progress += 20; r.lastActive = now;
                l.destroyBlockProgress(p.hashCode(), p, Math.min(9, r.progress * 10 / AiConfig.DOOR_TICKS.get()));
                if (r.progress >= AiConfig.DOOR_TICKS.get()) {
                    l.destroyBlockProgress(p.hashCode(), p, -1);
                    l.levelEvent(1021, p, 0);
                    l.destroyBlock(p, false);
                    NoiseEvents.emit(l, c, AiConfig.N_BREAK.get(), NoiseEvents.Kind.BLOCK_BREAK, any);
                    it.remove();
                }
            } else if (r.progress > 0 && now - r.lastActive > AiConfig.DOOR_RESET.get()) {
                r.progress = 0; l.destroyBlockProgress(p.hashCode(), p, -1);
            }
            if (r.knockers.isEmpty() && r.progress == 0) it.remove();
        }
    }

    // ================================================================== D 유리 · 유리판 깨기 (감염 인간 계열, 2초)
    static boolean glass(ServerLevel l, BlockPos p) {
        BlockState s = l.getBlockState(p);
        return (s.is(Tags.Blocks.GLASS_BLOCKS) || s.is(Tags.Blocks.GLASS_PANES)) && s.getDestroySpeed(l, p) >= 0 && s.getDestroySpeed(l, p) < AiConfig.GLASS_HARD.get();
    }
    static void findGlass(Mob m, AiMind d, LivingEntity t, long now) {
        if (d.glassPos != null || !AiConfig.GLASS.get() || !EncroachAi.humanoid(m)) return;
        ServerLevel l = (ServerLevel) m.level();
        BlockHitResult hit = l.clip(new ClipContext(m.getEyePosition(), t.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, m));
        if (hit.getType() != HitResult.Type.BLOCK) return;
        BlockPos p = hit.getBlockPos();
        if (hit.getLocation().distanceTo(m.getEyePosition()) > 2.5 || !glass(l, p)) return;
        if (!EventHooks.canEntityGrief(l, m)) return;
        d.glassPos = p; d.glassT = 0; d.pendingReason = "창문 너머 대상 — 유리 깸";
    }
    static void bashGlass(Mob m, AiMind d, LivingEntity t, long now) {
        ServerLevel l = (ServerLevel) m.level();
        if (!glass(l, d.glassPos) || m.distanceToSqr(Vec3.atCenterOf(d.glassPos)) > 9) { d.glassPos = null; return; }
        m.getNavigation().stop();
        m.getLookControl().setLookAt(Vec3.atCenterOf(d.glassPos));
        if (d.glassT % 10 == 0) { m.swing(InteractionHand.MAIN_HAND); l.playSound(null, d.glassPos, SoundEvents.GLASS_HIT, SoundSource.BLOCKS, 0.8F, 0.8F); }
        if (++d.glassT >= AiConfig.GLASS_TICKS.get()) {
            l.destroyBlock(d.glassPos, false);
            NoiseEvents.emit(l, Vec3.atCenterOf(d.glassPos), AiConfig.N_BREAK.get(), NoiseEvents.Kind.BLOCK_BREAK, m);
            d.glassPos = null;
        }
    }

    // ================================================================== G 포위 대기 (3분) · 창문 공포 연출
    static final class Siege { ServerLevel level; Vec3 center; long until, lastScare = -100000; int scares; int scareMob = -1; }
    static final Map<UUID, Siege> SIEGES = new HashMap<>();

    static void startSiege(Mob m, AiMind d, LivingEntity t, long now) {
        Siege s = SIEGES.computeIfAbsent(t.getUUID(), k -> new Siege());
        s.level = (ServerLevel) m.level(); s.center = t.position();
        s.until = now + AiConfig.SIEGE_SECONDS.get() * 20L;
        d.siegeTarget = t.getUUID(); d.nextSiegeMove = now;
    }
    /** 대상의 소리가 들리면: 그 벽 쪽으로 모이고 대기 시간을 다시 3분으로 */
    static void siegeHeard(Mob m, AiMind d, LivingEntity src, Vec3 pos) {
        if (d.siegeTarget == null || !d.siegeTarget.equals(src.getUUID())) return;
        Siege s = SIEGES.get(d.siegeTarget);
        if (s == null) return;
        long now = m.level().getGameTime();
        s.until = now + AiConfig.SIEGE_SECONDS.get() * 20L;
        s.center = src.position();
        Vec3 dir = m.position().subtract(pos).multiply(1, 0, 1);
        if (dir.lengthSqr() < 1e-4) return;
        Vec3 wall = pos.add(dir.normalize().scale(AiConfig.SIEGE_MIN.get() - 2));
        m.getNavigation().moveTo(wall.x, wall.y, wall.z, 0.9);
        d.nextSiegeMove = now + 100;
    }

    // ================================================================== 대상 없을 때
    static void tickIdle(Mob m, AiMind d, long now) {
        if (now < d.stunUntil || d.pile != null) return;
        if (d.siegeTarget != null) { siegeMember(m, d, now); return; }
        AiGroup.follow(m, d, now);
    }

    static void siegeMember(Mob m, AiMind d, long now) {
        Siege s = SIEGES.get(d.siegeTarget);
        if (s == null || now > s.until || s.level != m.level()) { d.siegeTarget = null; d.scare = false; d.pendingReason = "포위 대기 끝 — 포기"; return; }
        if (d.scare) { scareTick(m, d, s, now); return; }
        if (now < d.pauseUntil) { m.getNavigation().stop(); m.getLookControl().setLookAt(s.center.x, s.center.y + 1, s.center.z); return; }   // 벽에 귀를 대듯 멈춤
        if (now >= d.nextSiegeMove) {
            d.nextSiegeMove = now + 100 + m.getRandom().nextInt(80);
            if (m.getRandom().nextFloat() < 0.3F) { d.pauseUntil = now + 60; return; }
            double a = m.getRandom().nextDouble() * Math.PI * 2;
            double r = AiConfig.SIEGE_MIN.get() + m.getRandom().nextDouble() * (AiConfig.SIEGE_MAX.get() - AiConfig.SIEGE_MIN.get());
            m.getNavigation().moveTo(s.center.x + Math.cos(a) * r, s.center.y, s.center.z + Math.sin(a) * r, 0.7);
        }
    }

    /** 서버 틱 (20틱마다): 대상이 창문 쪽을 보면 시야 밖 1마리가 창 바로 바깥으로 다가와 응시 */
    static void siegeTick(long now) {
        for (Iterator<Map.Entry<UUID, Siege>> it = SIEGES.entrySet().iterator(); it.hasNext(); ) {
            var e = it.next(); Siege s = e.getValue();
            if (now > s.until) { it.remove(); continue; }
            if (!AiConfig.WINDOW_SCARE.get() || s.scares >= AiConfig.WINDOW_MAX.get() || s.scareMob >= 0) continue;
            if (now - s.lastScare < AiConfig.WINDOW_INTERVAL.get() * 20L) continue;
            Entity te = s.level.getEntity(e.getKey());
            if (!(te instanceof LivingEntity t) || !t.isAlive()) continue;
            Vec3 eye = t.getEyePosition(), end = eye.add(t.getLookAngle().scale(10));
            BlockHitResult hit = s.level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, t));
            if (hit.getType() != HitResult.Type.BLOCK || !glass(s.level, hit.getBlockPos())) continue;
            BlockPos g = hit.getBlockPos();
            Direction face = hit.getDirection();
            BlockPos out = g.relative(face.getOpposite());
            BlockPos stand = out;
            while (stand.getY() > g.getY() - 3 && s.level.getBlockState(stand.below()).isAir()) stand = stand.below();
            if (!s.level.getBlockState(stand).isAir() || s.level.getBlockState(stand.below()).isAir()) continue;
            Mob best = null; double bd = 24 * 24;
            for (Mob m : s.level.getEntitiesOfClass(Mob.class, t.getBoundingBox().inflate(24), x -> { AiMind xd = EncroachAi.peek(x); return xd != null && e.getKey().equals(xd.siegeTarget) && !xd.scare; })) {
                if (EncroachAi.canSee(m, t) && t.hasLineOfSight(m)) continue;                 // 대상 시야 밖에 있던 개체만
                double dd = m.distanceToSqr(Vec3.atCenterOf(stand));
                if (dd < bd) { bd = dd; best = m; }
            }
            if (best == null) continue;
            AiMind bdm = EncroachAi.mind(best);
            bdm.scare = true; bdm.scarePhase = 0; bdm.scareGlass = g; bdm.scareSpot = Vec3.atBottomCenterOf(stand);
            bdm.scarePhaseUntil = now + 400; bdm.pendingReason = "창문 공포 연출";
            s.scareMob = best.getId(); s.scares++; s.lastScare = now;
        }
    }

    static void scareTick(Mob m, AiMind d, Siege s, long now) {
        Entity te = s.level.getEntity(d.siegeTarget);
        LivingEntity t = te instanceof LivingEntity le && le.isAlive() ? le : null;
        if (t == null || now > d.scarePhaseUntil && d.scarePhase != 1) { endScare(m, d, s, now); return; }
        switch (d.scarePhase) {
            case 0 -> {                                                                     // 조용히 다가감
                m.getNavigation().moveTo(d.scareSpot.x, d.scareSpot.y, d.scareSpot.z, 0.6);
                if (m.position().distanceTo(d.scareSpot) < 0.9) {
                    d.scarePhase = 1; d.scarePhaseUntil = now + 40 + m.getRandom().nextInt(41);
                    m.getNavigation().stop();
                    s.level.playSound(null, m.blockPosition(), SoundEvents.WARDEN_NEARBY_CLOSE, SoundSource.HOSTILE, 0.35F, 0.55F);   // 낮은 숨소리 (반경 6 안팎)
                }
            }
            case 1 -> {                                                                     // 미동 없이 응시 (고개만 살짝)
                m.getNavigation().stop();
                m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
                m.getLookControl().setLookAt(t.getX(), t.getEyeY() + Math.sin(now * 0.15) * 0.15, t.getZ(), 10, 10);
                boolean close = t.position().distanceTo(Vec3.atCenterOf(d.scareGlass)) < 3;
                if (close || m.getLastHurtByMob() == t) {                                     // 다가오거나 쏘면 비명 + 창 두드리기
                    s.level.playSound(null, m.blockPosition(), SoundEvents.ZOMBIE_VILLAGER_CONVERTED, SoundSource.HOSTILE, 1.2F, 0.6F);
                    d.glassPos = d.scareGlass; d.glassT = 0;
                    d.scare = false; s.scareMob = -1; d.siegeTarget = null;
                    d.pendingReason = "창문 연출 → 유리 깸";
                    EncroachAi.forceTarget(m, t);
                    return;
                }
                if (now > d.scarePhaseUntil) { d.scarePhase = 2; d.scarePhaseUntil = now + 80; }
            }
            default -> {                                                                    // 천천히 뒷걸음질쳐 사라짐
                Vec3 away = d.scareSpot.add(d.scareSpot.subtract(t.position()).multiply(1, 0, 1).normalize().scale(8));
                m.getNavigation().moveTo(away.x, away.y, away.z, 0.5);
                if (now > d.scarePhaseUntil) endScare(m, d, s, now);
            }
        }
    }
    static void endScare(Mob m, AiMind d, Siege s, long now) { d.scare = false; s.scareMob = -1; d.nextSiegeMove = now + 60; }

    // ================================================================== H 보트 뒤집기 (아코로카무이 · 조수 아가리 · 울음 돌고래 · 심연의 장로)
    static void boatRam(Mob m, AiMind d, LivingEntity t, long now) {
        if (!AiConfig.BOAT_RAM.get() || !EncroachAi.BOAT_RAMMERS.contains(EncroachAi.id(m)) || !(t.getVehicle() instanceof Boat boat) || !m.isInWater()) { d.boatWind = -1; return; }
        ServerLevel l = (ServerLevel) m.level();
        boolean elder = EncroachAi.id(m).equals("abyssal_elder");
        double dx = m.getX() - boat.getX(), dz = m.getZ() - boat.getZ();
        boolean under = dx * dx + dz * dz < 2.25 && m.getY() < boat.getY() - 0.8;
        if (d.boatWind < 0) {
            if ((m.tickCount & 7) == 0) m.getNavigation().moveTo(boat.getX(), boat.getY() - 3.0, boat.getZ(), 1.3);
            if (under && now >= d.boatCd) { d.boatWind = 10; d.pendingReason = "보트 밑 — 들이받기 준비"; }
            return;
        }
        m.getNavigation().stop();
        l.sendParticles(net.minecraft.core.particles.ParticleTypes.BUBBLE, boat.getX(), boat.getY() + 0.2, boat.getZ(), 6, 0.9, 0.1, 0.9, 0.05);
        if (--d.boatWind > 0) return;
        d.boatWind = -1;
        d.boatCd = now + (elder ? AiConfig.BOAT_CD_ELDER.get() : AiConfig.BOAT_CD.get());
        m.setDeltaMovement(m.getDeltaMovement().add(0, 0.8, 0));
        boat.setDeltaMovement(boat.getDeltaMovement().add(0, 0.5, 0));
        boat.hurtMarked = true;
        l.playSound(null, boat.blockPosition(), SoundEvents.WOOD_BREAK, SoundSource.HOSTILE, 1.2F, 0.6F);
        for (Entity p : boat.getPassengers()) if (p instanceof net.minecraft.server.level.ServerPlayer sp) sp.hurtMarked = true;
        CompoundTag bd = boat.getPersistentData();
        int hits = now - bd.getLong("encroach_ram_t") > AiConfig.BOAT_RESET.get() ? 0 : bd.getInt("encroach_ram");
        hits++;
        bd.putInt("encroach_ram", hits); bd.putLong("encroach_ram_t", now);
        if (hits >= (elder ? AiConfig.BOAT_HITS_ELDER.get() : AiConfig.BOAT_HITS.get())) {     // 뒤집힘: 모두 물에 빠지고 보트는 아이템으로
            boat.ejectPassengers();
            boat.spawnAtLocation(boat.getDropItem());
            boat.discard();
            l.playSound(null, boat.blockPosition(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.HOSTILE, 1.4F, 0.8F);
        }
    }

    // ================================================================== 서버 틱
    static void serverTick(MinecraftServer server) {
        long now = server.overworld().getGameTime();
        AiGroup.serverTick(now);
        if (now % 20 == 0) {
            for (ServerLevel l : server.getAllLevels()) doorTick(l, now);
            siegeTick(now);
        }
        BodyPile.serverTick(now);
        AiReact.serverTick(server, now);
        CorpseScent.serverTick(server, now);
    }
}
