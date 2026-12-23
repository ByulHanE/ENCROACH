package com.example.encroach.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class InfestedDirtBlock extends Block {
    public InfestedDirtBlock(Properties p) { super(p); }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!Infestation.enabled(level)) return;
        // 위가 트였고 근처에 감염된 잔디가 있으면 잔디로 덮인다
        if (Infestation.openAbove(level, pos)) {
            for (Direction d : Direction.Plane.HORIZONTAL) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (level.getBlockState(pos.relative(d).above(dy)).is(ModBlocks.INFESTED_GRASS.get())) {
                        level.setBlockAndUpdate(pos, ModBlocks.INFESTED_GRASS.get().defaultBlockState());
                        return;
                    }
                }
            }
        }
        // 땅속으로도 아주 천천히 스며든다
        if (random.nextFloat() < Infestation.chance(level) * 0.25f) Infestation.tryConvert(level, pos.offset(random.nextInt(3) - 1, -1, random.nextInt(3) - 1), random);
    }
}
