package com.example.encroach.entity.infected;

import com.example.encroach.block.Infestation;
import com.example.encroach.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;

/** 군체의 어머니가 죽은 뒤 둥지 감염 지대가 정해진 시간에 걸쳐 바깥부터 줄어듦 (감염된 땅 → 흙·잔디, 감염 장식 제거) */
public final class NestShrink {
    private record Job(ServerLevel level, BlockPos center, int radius, long start, int ticks) {}
    private static final List<Job> JOBS = new ArrayList<>();

    public static void add(ServerLevel level, BlockPos center, int radius, int ticks) {
        JOBS.add(new Job(level, center.immutable(), radius, level.getGameTime(), Math.max(1, ticks)));
    }

    /** EncroachMod 에서 NeoForge.EVENT_BUS 에 등록 */
    public static void onServerTick(ServerTickEvent.Post e) {
        if (JOBS.isEmpty()) return;
        JOBS.removeIf(j -> {
            if (j.level.getServer() == null || !j.level.getServer().isRunning()) return true;
            float f = Math.min(1.0F, (j.level.getGameTime() - j.start) / (float) j.ticks);
            double rNow = j.radius * (1.0 - f);                                     // 바깥부터 안쪽으로 줄어드는 경계
            var rnd = j.level.random;
            for (int k = 0; k < 24; k++) {
                int dx = rnd.nextInt(j.radius * 2 + 1) - j.radius, dz = rnd.nextInt(j.radius * 2 + 1) - j.radius;
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > j.radius || d < rNow) continue;
                BlockPos top = j.level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, j.center.offset(dx, 0, dz));
                for (int dy = -3; dy <= 1; dy++) {
                    BlockPos p = top.offset(0, dy, 0);
                    BlockState s = j.level.getBlockState(p);
                    if (s.is(ModBlocks.INFESTED_GRASS.get())) j.level.setBlockAndUpdate(p, Blocks.GRASS_BLOCK.defaultBlockState());
                    else if (s.is(ModBlocks.INFESTED_DIRT.get())) j.level.setBlockAndUpdate(p, Blocks.DIRT.defaultBlockState());
                    else if (Infestation.isDecor(s)) j.level.removeBlock(p, false);
                }
            }
            return f >= 1.0F;
        });
    }

    private NestShrink() {}
}
