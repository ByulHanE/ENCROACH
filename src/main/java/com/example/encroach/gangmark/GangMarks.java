package com.example.encroach.gangmark;

import com.example.encroach.EncroachMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 갱단 상징 마크 (12/12) — 그림은 tools/mobdocs/gangs/gang_marks.py.
 *  잿빛 이빨: 약탈조가 나타난 곳 근처 건물 벽 · 녹슨 바퀴: 검문소 근처 건물 벽 · 굶주린 송곳니: 무리가 나타난 곳 근처 나무 · 바위 · 벽
 *  비질리아: 블록만 (갱단을 만들 때 연결).  까마귀 우편은 원래 있던 까마귀 표식(CrowMod) 그대로.
 */
public final class GangMarks {
    private GangMarks() {}
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EncroachMod.MOD_ID);

    static BlockBehaviour.Properties props() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.NONE).noCollission().strength(0.4F).sound(SoundType.WOOL)
                .noOcclusion().noLootTable().pushReaction(PushReaction.DESTROY).randomTicks();
    }
    public static final DeferredBlock<GangMarkBlock> ASH_TEETH = BLOCKS.register("ash_teeth_mark", () -> new GangMarkBlock(props()));
    public static final DeferredBlock<GangMarkBlock> RUSTY_WHEEL = BLOCKS.register("rusty_wheel_mark", () -> new GangMarkBlock(props()));
    public static final DeferredBlock<GangMarkBlock> HUNGRY_FANG = BLOCKS.register("hungry_fang_mark", () -> new GangMarkBlock(props()));
    public static final DeferredBlock<GangMarkBlock> VIGILIA = BLOCKS.register("vigilia_mark", () -> new GangMarkBlock(props()));

    public static void init(IEventBus modBus) { BLOCKS.register(modBus); }

    /**
     * center 에서 rmin~rmax 칸 떨어진 벽에 count 개까지 칠함 (눈높이, 바닥 + 1).
     * building: 3칸 이상 높이의 벽만 (건물 · 담장 구분) — false 면 나무 줄기 · 바위도 됨.
     * 이미 같은 마크가 6칸 안에 있으면 그 자리는 건너뜀. 칠한 수를 돌려줌.
     */
    public static int paint(ServerLevel l, Block mark, BlockPos center, int rmin, int rmax, int count, boolean building) {
        RandomSource r = l.random;
        int done = 0, cy = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, center.getX(), center.getZ());
        for (int k = 0; k < 48 && done < count; k++) {
            double a = r.nextDouble() * Math.PI * 2, dist = rmin + r.nextDouble() * Math.max(1, rmax - rmin);
            int x = Mth.floor(center.getX() + 0.5 + Math.cos(a) * dist), z = Mth.floor(center.getZ() + 0.5 + Math.sin(a) * dist);
            if (!l.hasChunkAt(new BlockPos(x, 0, z))) continue;
            int y = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (Math.abs(y - cy) > 6) continue;                                   // 지붕 위 · 낭떠러지 아래 말고 근처 바닥
            BlockPos ground = new BlockPos(x, y, z), at = ground.above();
            if (!l.getFluidState(ground.below()).isEmpty()) continue;
            if (!l.getBlockState(ground).isAir() || !l.getBlockState(at).isAir()) continue;
            if (near(l, mark, at)) continue;
            int off = r.nextInt(4);
            for (int i = 0; i < 4; i++) {
                Direction f = Direction.from2DDataValue((i + off) & 3);
                BlockPos wall = at.relative(f);
                if (!l.getBlockState(wall).isFaceSturdy(l, wall, f.getOpposite())) continue;
                if (!l.getBlockState(wall.below()).isFaceSturdy(l, wall.below(), f.getOpposite())) continue;
                if (building && !l.getBlockState(wall.above()).isSolidRender(l, wall.above())) continue;
                BlockState st = mark.defaultBlockState().setValue(GangMarkBlock.FACING, f.getOpposite());
                if (!st.canSurvive(l, at)) continue;
                l.setBlock(at, st, 3);
                done++;
                break;
            }
        }
        return done;
    }

    static boolean near(ServerLevel l, Block mark, BlockPos at) {
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-6, -2, -6), at.offset(6, 2, 6))) if (l.getBlockState(q).is(mark)) return true;
        return false;
    }
}
