package com.example.encroach.block.prop;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

/**
 * 도시 건물 소품(오리지날 오브젝트) 한 칸짜리: 정면이 놓는 사람 쪽을 봄.
 * 충돌 상자는 모델에서 뽑은 PropShapes 표(정면 북쪽)를 네 방향으로 돌려 씀.
 */
public class PropBlock extends HorizontalDirectionalBlock {
    protected final Map<Direction, VoxelShape> shapes;

    public PropBlock(Properties p, double[][] boxes) {
        super(p);
        this.shapes = rotations(boxes);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return simpleCodec(p -> new PropBlock(p, new double[][]{{0, 0, 0, 16, 16, 16}})); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) { return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite()); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return shapes.get(s.getValue(FACING)); }

    /** 북쪽 기준 상자들 → 네 방향. 블록스테이트 y 회전(시계 방향)과 같게: (x,z) → (16-z, x) */
    public static Map<Direction, VoxelShape> rotations(double[][] boxes) {
        Map<Direction, VoxelShape> m = new EnumMap<>(Direction.class);
        Direction[] order = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
        double[][] cur = boxes;
        for (Direction d : order) {
            VoxelShape s = Shapes.empty();
            for (double[] b : cur) {
                if (b[3] - b[0] < 0.01 || b[4] - b[1] < 0.01 || b[5] - b[2] < 0.01) continue;
                s = Shapes.or(s, Block.box(b[0], b[1], b[2], b[3], b[4], b[5]));
            }
            m.put(d, s.isEmpty() ? Block.box(4, 0, 4, 12, 4, 12) : s.optimize());
            double[][] next = new double[cur.length][];
            for (int i = 0; i < cur.length; i++) {
                double[] b = cur[i];
                next[i] = new double[]{16 - b[5], b[1], b[0], 16 - b[2], b[4], b[3]};
            }
            cur = next;
        }
        return m;
    }
}
