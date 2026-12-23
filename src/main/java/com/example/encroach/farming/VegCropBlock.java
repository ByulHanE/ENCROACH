package com.example.encroach.farming;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

/** 잠식 채소 작물 (12/7): 4단계 (0 싹 · 1 잎 · 2 자람 · 3 다 자람). 성장 속도 · 오염 수확은 Farming 이 정함 (정수 필터) */
public class VegCropBlock extends CropBlock {
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
    private static final VoxelShape[] SHAPE = {Block.box(0, 0, 0, 16, 3, 16), Block.box(0, 0, 0, 16, 6, 16), Block.box(0, 0, 0, 16, 10, 16), Block.box(0, 0, 0, 16, 13, 16)};
    private final Supplier<? extends Item> seed;

    public VegCropBlock(Properties p, Supplier<? extends Item> seed) { super(p); this.seed = seed; }

    @Override protected IntegerProperty getAgeProperty() { return AGE; }
    @Override public int getMaxAge() { return 3; }
    @Override protected ItemLike getBaseSeedId() { return seed.get(); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(AGE); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE[s.getValue(AGE)]; }
}
