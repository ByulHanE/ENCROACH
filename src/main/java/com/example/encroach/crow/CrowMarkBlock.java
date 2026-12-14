package com.example.encroach.crow;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 까마귀 표식 (12/11): 벽에 흰 페인트로 그린 까마귀 옆모습 + 밑줄 세 개. 얇은 그림만 (부딪힘 없음), 부수면 아무것도 안 나옴.
 * FACING = 그림이 바라보는 쪽 (벽은 반대쪽), STAGE 0~3 = 바랜 정도 (CrowMod 가 사흘 동안 올리고 지움).
 */
public class CrowMarkBlock extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 3);
    private static final VoxelShape N = Block.box(0, 0, 15, 16, 16, 16), S = Block.box(0, 0, 0, 16, 16, 1),
            E = Block.box(0, 0, 0, 1, 16, 16), W = Block.box(15, 0, 0, 16, 16, 16);

    public CrowMarkBlock(Properties p) {
        super(p);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(STAGE, 0));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, STAGE); }

    @Override
    protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        return switch (s.getValue(FACING)) { case SOUTH -> S; case EAST -> E; case WEST -> W; default -> N; };
    }
    @Override protected VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return Shapes.empty(); }

    /** 벽 = 바라보는 쪽의 반대 칸 */
    static BlockPos wall(BlockState s, BlockPos p) { return p.relative(s.getValue(FACING).getOpposite()); }
    @Override
    protected boolean canSurvive(BlockState s, LevelReader l, BlockPos p) {
        BlockPos w = wall(s, p);
        return l.getBlockState(w).isFaceSturdy(l, w, s.getValue(FACING));
    }
    @Override
    protected BlockState updateShape(BlockState s, Direction d, BlockState nb, LevelAccessor l, BlockPos p, BlockPos np) {
        return d == s.getValue(FACING).getOpposite() && !canSurvive(s, l, p) ? Blocks.AIR.defaultBlockState() : super.updateShape(s, d, nb, l, p, np);
    }
}
