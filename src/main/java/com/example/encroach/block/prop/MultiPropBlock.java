package com.example.encroach.block.prop;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;
import java.util.function.ToIntFunction;

/**
 * 여러 칸 오브젝트 (차량·신호등·가로등·버스 정류장·칠판·간판·로고 …).
 * 칸 (i, j, k) = 북쪽 정면 기준 (x, y, z), 부품 번호 = i + w*(j + h*k). 한 칸을 부수면 나머지도 같이 사라짐(아이템은 하나만).
 */
public class MultiPropBlock extends HorizontalDirectionalBlock {
    private static int pending = 2;
    private static final ThreadLocal<Boolean> REMOVING = ThreadLocal.withInitial(() -> false);
    public final int w, h, d;
    public final int[] valid;
    /** false = 칸마다 따로 부서짐 (인터체인지 조립 블록: 랙 · 진열대를 이어 붙인 것) */
    public boolean group = true;
    private final Map<Direction, VoxelShape>[] shapes;

    private static Properties pre(Properties p, int n) { pending = n; return p; }

    @SuppressWarnings("unchecked")
    public MultiPropBlock(Properties p, int w, int h, int d, double[][][] partShapes, int[] valid) {
        super(pre(p, w * h * d));
        this.w = w; this.h = h; this.d = d; this.valid = valid;
        this.shapes = new Map[Math.max(2, w * h * d)];                                 // 1칸짜리도 part 값은 0~1 이 있으므로 (빈 칸 = 판정 없음)
        for (int i = 0; i < shapes.length; i++) {
            double[][] b = i < partShapes.length ? partShapes[i] : new double[0][];
            shapes[i] = b.length == 0 ? null : PropBlock.rotations(b);
        }
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(part(), valid[0]));
    }

    @SuppressWarnings("unchecked")
    public IntegerProperty part() { return (IntegerProperty) this.stateDefinition.getProperty("part"); }

    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return simpleCodec(p -> new MultiPropBlock(p, 1, 1, 2, new double[0][][], new int[]{0})); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, IntegerProperty.create("part", 0, Math.max(1, pending - 1))); }

    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        int i = s.getValue(part());
        Map<Direction, VoxelShape> m = i < shapes.length ? shapes[i] : null;
        return m == null ? Shapes.empty() : m.get(s.getValue(FACING));
    }

    /** 부품 칸의 세계 위치: 원점(부품 0 자리) + 방향대로 돌린 (i, j, k) */
    public BlockPos posOf(BlockPos origin, Direction f, int idx) {
        int i = idx % w, j = (idx / w) % h, k = idx / (w * h);
        int dx, dz;
        switch (f) {
            case EAST -> { dx = -k; dz = i; }
            case SOUTH -> { dx = -i; dz = -k; }
            case WEST -> { dx = k; dz = -i; }
            default -> { dx = i; dz = k; }
        }
        return origin.offset(dx, j, dz);
    }
    public BlockPos originOf(BlockPos pos, BlockState s) {
        BlockPos rel = posOf(BlockPos.ZERO, s.getValue(FACING), s.getValue(part()));
        return pos.subtract(rel);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction f = ctx.getHorizontalDirection().getOpposite();
        Level level = ctx.getLevel();
        BlockPos origin = ctx.getClickedPos().subtract(posOf(BlockPos.ZERO, f, valid[0]));
        for (int idx : valid) {
            BlockPos p = posOf(origin, f, idx);
            if (p.getY() >= level.getMaxBuildHeight() || !level.getBlockState(p).canBeReplaced(ctx)) return null;
        }
        return this.defaultBlockState().setValue(FACING, f).setValue(part(), valid[0]);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity by, ItemStack stack) {
        Direction f = state.getValue(FACING);
        BlockPos origin = originOf(pos, state);
        for (int idx : valid) {
            BlockPos p = posOf(origin, f, idx);
            if (!p.equals(pos)) level.setBlock(p, state.setValue(part(), idx), 3);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        if (group && !level.isClientSide && !next.is(this) && !REMOVING.get()) {
            REMOVING.set(true);
            try {
                Direction f = state.getValue(FACING);
                BlockPos origin = originOf(pos, state);
                for (int idx : valid) {
                    BlockPos p = posOf(origin, f, idx);
                    if (p.equals(pos)) continue;
                    BlockState o = level.getBlockState(p);
                    if (o.is(this) && o.getValue(FACING) == f && o.getValue(part()) == idx) level.setBlock(p, Blocks.AIR.defaultBlockState(), 35);
                }
            } finally { REMOVING.set(false); }
        }
        super.onRemove(state, level, pos, next, moved);
    }

    /** 특정 부품만 빛나게 (신호등 머리, 가로등 갓) */
    public static ToIntFunction<BlockState> lightAt(int idx, int level) {
        return s -> {
            for (Property<?> p : s.getProperties()) if (p.getName().equals("part")) return ((Integer) s.getValue(p)) == idx ? level : 0;
            return 0;
        };
    }
}
