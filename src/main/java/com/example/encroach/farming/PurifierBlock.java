package com.example.encroach.farming;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 정수 필터 — Create 가 없을 때 (12/7 농사, 예전 이름 정화조). 큰 구조물(가로 3 · 깊이 2 · 높이 2, FilterStructure)의 주 블록.
 * 구조물 어느 칸이든 옆이나 아래에 물 블록이 닿아 있으면 켜짐(active) — 켜진 정수 필터 둘레 작물은 깨끗한 물을 먹고 자람.
 * 정수 필터가 없으면 오염된 물: 성장 절반 · 수확물이 확률적으로 오염 (Farming).
 */
public class PurifierBlock extends BaseEntityBlock {
    public static final MapCodec<PurifierBlock> CODEC = simpleCodec(PurifierBlock::new);
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    public PurifierBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(ACTIVE, false).setValue(FACING, Direction.NORTH)); }
    @Override protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(ACTIVE, FACING); }
    @Override protected RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return Shapes.block(); }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState s) { return new PurifierBlockEntity(pos, s); }

    public static boolean watered(LevelAccessor l, BlockPos p) {
        for (Direction d : Direction.values()) if (d != Direction.UP && l.getFluidState(p.relative(d)).is(FluidTags.WATER)) return true;
        return false;
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) {
        Direction f = c.getHorizontalDirection().getOpposite();
        if (!FilterStructure.canPlace(c.getLevel(), c.getClickedPos(), f)) return null;                  // 가로 3 · 깊이 2 · 높이 2 자리가 비어야 놓임
        return defaultBlockState().setValue(FACING, f).setValue(ACTIVE, FilterStructure.touchesWater(c.getLevel(), c.getClickedPos(), f));
    }
    @Override public void setPlacedBy(Level l, BlockPos p, BlockState s, LivingEntity by, ItemStack st) {
        super.setPlacedBy(l, p, s, by, st);
        if (!l.isClientSide) FilterStructure.placeParts(l, p, s.getValue(FACING));
    }
    @Override protected void onRemove(BlockState s, Level l, BlockPos p, BlockState n, boolean moving) {
        if (!s.is(n.getBlock()) && !l.isClientSide) FilterStructure.removeParts(l, p, s.getValue(FACING));
        super.onRemove(s, l, p, n, moving);
    }
    @Override protected void neighborChanged(BlockState s, Level l, BlockPos p, Block b, BlockPos from, boolean moving) {
        boolean w = FilterStructure.touchesWater(l, p, s.getValue(FACING));
        if (w != s.getValue(ACTIVE)) l.setBlock(p, s.setValue(ACTIVE, w), 3);
    }
    @Override protected void onPlace(BlockState s, Level l, BlockPos p, BlockState old, boolean moving) {
        super.onPlace(s, l, p, old, moving);
        if (!l.isClientSide) l.scheduleTick(p, this, 20);
    }
    /** 자리 칸 옆의 물은 주 블록 이웃 알림으로 안 오므로 1초마다 다시 봄 */
    @Override protected void tick(BlockState s, net.minecraft.server.level.ServerLevel l, BlockPos p, net.minecraft.util.RandomSource r) {
        FilterStructure.ensure(l, p, s.getValue(FACING));
        if (!l.getBlockState(p).is(this)) return;
        boolean w = FilterStructure.touchesWater(l, p, s.getValue(FACING));
        if (w != s.getValue(ACTIVE)) l.setBlock(p, s.setValue(ACTIVE, w), 3);
        l.scheduleTick(p, this, 20);
    }
}
