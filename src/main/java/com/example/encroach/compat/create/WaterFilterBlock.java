package com.example.encroach.compat.create;

import com.example.encroach.farming.Farming;
import com.example.encroach.farming.PurifierBlock;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 정수 필터 (12/7, 예전 정화조) — Create 가 있을 때. Create 맷돌처럼 가운데 톱니가 옆 톱니바퀴와 맞물리거나, 위 · 아래 축으로 돌림.
 * 정해진 자리 (12/9 · 62): 톱니바퀴 = 주 블록 바로 앞 칸 · 원수 = 왼쪽 탱크 위 파이프 · 펌프 · 맑은 물 = 오른쪽 앞 꼭지. 돌고 있고 원수가 있으면 켜짐(active).
 */
public class WaterFilterBlock extends KineticBlock implements IBE<WaterFilterBlockEntity>, ICogWheel {
    public static final BooleanProperty ACTIVE = PurifierBlock.ACTIVE;                                 // 같은 속성 (Farming.purified 가 함께 읽음)
    static final VoxelShape SHAPE = Shapes.block();

    public static final net.minecraft.world.level.block.state.properties.DirectionProperty FACING = PurifierBlock.FACING;

    public WaterFilterBlock(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(ACTIVE, false).setValue(FACING, Direction.NORTH)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(ACTIVE, FACING); }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }

    // 큰 구조물 (12/7 · 3차): 가로 3 · 깊이 2 · 높이 2 — 이 블록은 앞줄 가운데 맨 아래 (톱니가 앞쪽으로 드러남)
    @Override public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext c) {
        Direction f = c.getHorizontalDirection().getOpposite();
        if (!com.example.encroach.farming.FilterStructure.canPlace(c.getLevel(), c.getClickedPos(), f)) return null;
        return defaultBlockState().setValue(FACING, f);
    }
    @Override public void setPlacedBy(net.minecraft.world.level.Level l, BlockPos p, BlockState s, net.minecraft.world.entity.LivingEntity by, net.minecraft.world.item.ItemStack st) {
        super.setPlacedBy(l, p, s, by, st);
        if (!l.isClientSide) com.example.encroach.farming.FilterStructure.placeParts(l, p, s.getValue(FACING));
    }
    @Override public void onRemove(BlockState s, net.minecraft.world.level.Level l, BlockPos p, BlockState n, boolean moving) {
        if (!s.is(n.getBlock()) && !l.isClientSide) com.example.encroach.farming.FilterStructure.removeParts(l, p, s.getValue(FACING));
        super.onRemove(s, l, p, n, moving);
    }
    @Override public Direction.Axis getRotationAxis(BlockState s) { return Direction.Axis.Y; }
    @Override public boolean hasShaftTowards(LevelReader l, BlockPos p, BlockState s, Direction face) { return false; }   // 축 없음 — 정해진 자리(바로 앞 칸)의 톱니바퀴로만 돌림 (12/9 · 62)
    @Override public Class<WaterFilterBlockEntity> getBlockEntityClass() { return WaterFilterBlockEntity.class; }
    @SuppressWarnings("unchecked")
    @Override public BlockEntityType<? extends WaterFilterBlockEntity> getBlockEntityType() { return (BlockEntityType<? extends WaterFilterBlockEntity>) Farming.PURIFIER_BE.get(); }
}
