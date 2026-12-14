package com.example.encroach.crow;

import com.example.encroach.EncroachMod;
import com.example.encroach.core.EncroachData;
import com.example.encroach.entity.npc.Crow;
import com.example.encroach.entity.npc.PmcEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;

/**
 * 갱단 2 '까마귀 우편' (12/11) — 표식 · 만남 (서버 틱). 정보상 AI 는 entity.npc.Crow, 거래 대화는 CrowDialogue.
 *  표식: 마크 2~3일마다 밤에 한 플레이어 근처(80~160칸) 시가지 벽에 생김 (거래가 끊긴 사람 근처엔 안 생김). 사흘 동안 4단계로 바래 사라짐.
 *  만남: 밤에 표식 6칸 안에 들면 10~20초 뒤 정보상이 나옴 — 같은 표식은 하룻밤 한 번.
 *  라디오: 표식이 생긴 날엔 켜 둔 라디오에서 "까마귀가 ○○ 쪽에 앉았다" (RadioNews).
 */
public final class CrowMod {
    private CrowMod() {}
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EncroachMod.MOD_ID);
    public static final DeferredBlock<CrowMarkBlock> MARK = BLOCKS.register("crow_mark", () -> new CrowMarkBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.NONE).noCollission().strength(0.4F).sound(SoundType.WOOL).noOcclusion().noLootTable().pushReaction(PushReaction.DESTROY)));

    public static void init(IEventBus modBus) {
        BLOCKS.register(modBus);
        NeoForge.EVENT_BUS.addListener(CrowMod::serverTick);
        NeoForge.EVENT_BUS.addListener(CrowDialogue::serverTick);
    }

    static long nightIndex(ServerLevel l) { return Math.floorDiv(l.getDayTime() - 12000L, 24000L); }

    static void serverTick(ServerTickEvent.Post e) {
        MinecraftServer s = e.getServer();
        if (s.getTickCount() % 20 != 7 || !CrowConfig.ON.get()) return;
        ServerLevel l = s.overworld();
        long now = l.getGameTime();
        CrowData d = CrowData.get(s);
        // ---- 표식이 바램 · 사라짐
        int life = CrowConfig.LIFE.get();
        d.marks.removeIf(m -> {
            BlockPos p = m.pos();
            long age = now - m.born;
            if (age >= life) m.expired = true;
            if (!l.isLoaded(p)) return false;
            BlockState st = l.getBlockState(p);
            if (!st.is(MARK.get())) return true;                                       // 누가 지웠거나 벽이 무너짐
            if (m.expired) { l.removeBlock(p, false); return true; }
            int stage = Mth.clamp((int) (age * 4 / Math.max(1, life)), 0, 3);
            if (stage != st.getValue(CrowMarkBlock.STAGE)) l.setBlock(p, st.setValue(CrowMarkBlock.STAGE, stage), 2);
            m.stage = stage;
            return false;
        });
        if (EncroachData.get(s).phase() < CrowConfig.MIN_PHASE.get()) { d.setDirty(); return; }
        // ---- 새 표식 (밤에)
        if (d.next < 0) { d.next = now + interval(l); d.setDirty(); }
        if (now >= d.next && l.isNight()) {
            List<ServerPlayer> ps = new ArrayList<>();
            for (ServerPlayer p : l.players()) if (!p.isSpectator() && !d.isCut(p.getUUID(), now)) ps.add(p);
            boolean ok = !ps.isEmpty() && placeNear(l, d, ps.get(l.random.nextInt(ps.size())), now) != null;
            d.next = ok ? now + interval(l) : now + 1200; d.setDirty();
        }
        // ---- 만남 (밤에, 표식 6칸 안 — 붉은 달 밤엔 안 나옴)
        if (!l.isNight() || com.example.encroach.core.RedMoon.active()) return;
        long night = nightIndex(l);
        int r = CrowConfig.MEET_RADIUS.get();
        for (CrowData.Mark m : d.marks) {
            if (m.expired || m.night == night || !l.isLoaded(m.pos())) continue;
            BlockPos mp = m.pos();
            if (m.meetAt < 0) {
                for (ServerPlayer p : l.players()) {
                    if (p.isSpectator() || d.isCut(p.getUUID(), now) || p.blockPosition().distSqr(mp) > (double) r * r) continue;
                    int a = CrowConfig.MEET_DELAY_MIN.get(), b = Math.max(a, CrowConfig.MEET_DELAY_MAX.get());
                    m.meetAt = now + a + l.random.nextInt(b - a + 1); m.meetFor = p.getUUID();
                    break;
                }
            } else if (now >= m.meetAt) {
                ServerPlayer p = m.meetFor == null ? null : s.getPlayerList().getPlayer(m.meetFor);
                m.meetAt = -1; m.meetFor = null;
                if (p == null || p.level() != l || p.blockPosition().distSqr(mp) > 24 * 24) continue;
                if (!l.getEntitiesOfClass(PmcEntity.class, new AABB(mp).inflate(32), PmcEntity::crow).isEmpty()) continue;
                if (Crow.spawnFor(l, p, mp) != null) { m.night = night; d.setDirty(); }
            }
        }
    }
    static int interval(ServerLevel l) { int a = CrowConfig.EVERY_MIN.get(), b = Math.max(a, CrowConfig.EVERY_MAX.get()); return a + l.random.nextInt(b - a + 1); }

    /** 이 사람 근처(80~160칸) 시가지 벽에 표식 하나. 찾은 자리 (못 찾으면 null) */
    public static BlockPos placeNear(ServerLevel l, CrowData d, ServerPlayer p, long now) { return placeNear(l, d, p, now, CrowConfig.DIST_MIN.get(), CrowConfig.DIST_MAX.get()); }
    public static BlockPos placeNear(ServerLevel l, CrowData d, ServerPlayer p, long now, int dmin, int dmax) {
        dmax = Math.max(dmin, dmax);
        for (int k = 0; k < 60; k++) {
            double a = l.random.nextDouble() * Math.PI * 2, dist = dmin + l.random.nextDouble() * (dmax - dmin);
            int x = Mth.floor(p.getX() + Math.cos(a) * dist), z = Mth.floor(p.getZ() + Math.sin(a) * dist);
            BlockPos col = new BlockPos(x, 0, z);
            if (!l.hasChunkAt(col)) continue;
            var dz = com.example.encroach.core.DistrictEvents.at(l, col);
            if (dz != null && !dz.urban) continue;                                      // 격리 도시: 시가지에서만
            int y = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);       // 길바닥 위 첫 빈칸
            BlockPos ground = new BlockPos(x, y, z);
            if (!l.getFluidState(ground.below()).isEmpty()) continue;
            for (Direction f : Direction.Plane.HORIZONTAL) {                            // 옆 칸이 벽(길바닥에서 2칸 높이까지 단단)
                BlockPos at = ground.above();                                           // 눈높이 (바닥 + 1)
                BlockPos wall = at.relative(f);
                if (!l.getBlockState(at).isAir() || !l.getBlockState(ground).isAir()) continue;
                if (!l.getBlockState(wall).isFaceSturdy(l, wall, f.getOpposite()) || !l.getBlockState(wall.below()).isFaceSturdy(l, wall.below(), f.getOpposite())) continue;
                if (!l.getBlockState(wall.above()).isSolidRender(l, wall.above())) continue;   // 담장 말고 건물 벽 (3칸 이상)
                BlockState st = MARK.get().defaultBlockState().setValue(CrowMarkBlock.FACING, f.getOpposite());
                l.setBlock(at, st, 3);
                CrowData.Mark m = new CrowData.Mark();
                m.pos = at.asLong(); m.facing = f.getOpposite().get2DDataValue(); m.born = now;
                d.marks.add(m); d.setDirty();
                return at;
            }
        }
        return null;
    }

    /** 라디오 (RadioNews): 하루 안에 생긴 표식 중 이 자리에서 가장 가까운 것 (없으면 null) */
    public static BlockPos freshMark(MinecraftServer s, BlockPos from) {
        CrowData d = CrowData.get(s);
        long now = s.overworld().getGameTime();
        BlockPos best = null; double bd = Double.MAX_VALUE;
        for (CrowData.Mark m : d.marks) {
            if (m.expired || now - m.born > 24000) continue;
            double dd = m.pos().distSqr(from);
            if (dd < bd) { bd = dd; best = m.pos(); }
        }
        return best;
    }
    /** 8방향 이름 키 (dlg.encroach.dir.*) */
    public static String dir(double dx, double dz) {
        String[] D = {"south", "southwest", "west", "northwest", "north", "northeast", "east", "southeast"};
        double ang = Math.toDegrees(Math.atan2(-dx, dz));                               // 마크 각도: 0 = 남(+z), 90 = 서(−x)
        int i = Math.floorMod((int) Math.round(ang / 45.0), 8);
        return D[i];
    }
}
