package com.example.encroach.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class InfestedGrassBlock extends Block {
    public InfestedGrassBlock(Properties p) { super(p); }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!Infestation.openAbove(level, pos)) {           // 덮이면 감염된 흙으로
            level.setBlockAndUpdate(pos, ModBlocks.INFESTED_DIRT.get().defaultBlockState());
            return;
        }
        if (!Infestation.enabled(level)) return;
        float chance = Infestation.chance(level);
        for (int i = 0; i < 3; i++) {
            if (random.nextFloat() >= chance) continue;
            BlockPos t = pos.offset(random.nextInt(3) - 1, random.nextInt(4) - 2, random.nextInt(3) - 1);
            Infestation.tryConvert(level, t, random);
        }
        Infestation.decorate(level, pos.above(), random);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(14) == 0 && level.getBlockState(pos.above()).isAir()) {
            level.addParticle(ParticleTypes.WARPED_SPORE, pos.getX() + random.nextDouble(), pos.getY() + 1.1, pos.getZ() + random.nextDouble(), 0, 0, 0);
        }
    }
}
