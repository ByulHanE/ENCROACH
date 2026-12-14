package com.example.encroach.block;

import com.example.encroach.core.EncroachEvents;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 살점 풀 / 촉수 풀. 감염된 땅(그리고 일반 흙)에 자란다. */
public class InfestedPlantBlock extends BushBlock {
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 13, 14);
    private final boolean grabs;

    public InfestedPlantBlock(Properties p, boolean grabs) { super(p); this.grabs = grabs; }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return simpleCodec(p -> new InfestedPlantBlock(p, grabs));
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return Infestation.isInfestedGround(state) || state.is(BlockTags.DIRT);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE.move(state.getOffset(level, pos).x, 0, state.getOffset(level, pos).z);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!grabs || !(entity instanceof LivingEntity) || EncroachEvents.isInfected(entity)) return;
        entity.makeStuckInBlock(state, new Vec3(0.7, 0.9, 0.7));   // 촉수가 다리를 휘감음
    }
}
