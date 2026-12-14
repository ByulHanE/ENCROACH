package com.example.encroach.farming;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.HitResult;

/**
 * 정수 필터 구조물의 보이지 않는 자리 칸 (12/7) — 그림은 주 블록이 통째로 그림. 부수면 주 블록(→ 구조물 전체)이 부서지고 정수 필터 하나가 나옴.
 * Create 유체 파이프는 이 칸들에도 붙음 (주 블록 탱크로 이어짐 — CreateFilter).
 */
public class FilterPartBlock extends HorizontalDirectionalBlock implements net.minecraft.world.level.block.EntityBlock {
    public static final MapCodec<FilterPartBlock> CODEC = simpleCodec(FilterPartBlock::new);
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, 10);
    public FilterPartBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART, 0)); }
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, PART); }
    @Override protected RenderShape getRenderShape(BlockState s) { return RenderShape.INVISIBLE; }
    @Override protected boolean propagatesSkylightDown(BlockState s, BlockGetter l, BlockPos p) { return true; }
    @Override protected float getShadeBrightness(BlockState s, BlockGetter l, BlockPos p) { return 1F; }

    /** 물 넣는 곳 · 빼는 곳 칸에만 빈 블록 엔티티 (12/9 · 64: Create 파이프가 블록 엔티티 있는 칸에만 꺾여 붙음) */
    @Override public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(BlockPos p, BlockState s) {
        int part = s.getValue(PART);
        return part == FilterStructure.INLET_PART || part == FilterStructure.OUTLET_PART ? new FilterPartBE(p, s) : null;
    }

    public static BlockPos masterOf(BlockPos p, BlockState s) { return FilterStructure.master(p, s.getValue(FACING), s.getValue(PART)); }

    @Override public BlockState playerWillDestroy(Level l, BlockPos p, BlockState s, Player pl) {
        BlockPos m = masterOf(p, s);
        if (!l.isClientSide && l.getBlockState(m).is(Farming.PURIFIER.get())) l.destroyBlock(m, !pl.isCreative(), pl);
        return super.playerWillDestroy(l, p, s, pl);
    }
    /** 주 블록이 없어지면 (폭발 등) 남은 칸도 정리 */
    @Override protected void onPlace(BlockState s, Level l, BlockPos p, BlockState old, boolean moving) {
        super.onPlace(s, l, p, old, moving);
        if (!l.isClientSide) l.scheduleTick(p, this, 2);
    }
    @Override protected void tick(BlockState s, net.minecraft.server.level.ServerLevel l, BlockPos p, net.minecraft.util.RandomSource r) {
        if (!l.getBlockState(masterOf(p, s)).is(Farming.PURIFIER.get())) l.removeBlock(p, false);
    }
    @Override protected void neighborChanged(BlockState s, Level l, BlockPos p, Block b, BlockPos from, boolean moving) {
        if (!l.isClientSide) l.scheduleTick(p, this, 1);
    }
    @Override public ItemStack getCloneItemStack(BlockState s, HitResult t, LevelReader l, BlockPos p, Player pl) { return new ItemStack(Farming.PURIFIER_ITEM.get()); }
}
