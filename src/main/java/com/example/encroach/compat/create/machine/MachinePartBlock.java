package com.example.encroach.compat.create.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * 큰 기계(냉장고 · 바이오 연료 정제기)의 나머지 칸 (12/8) — 보이지 않고, 주 블록까지의 거리를 기억함.
 * 클릭 · 깔때기 · 파이프는 주 블록으로 이어지고, 부수면 주 블록(→ 기계 전체)이 부서짐.
 */
public class MachinePartBlock extends Block {
    /** 주 블록까지: x = OX−2, y = −OY, z = OZ−2 */
    public static final IntegerProperty OX = IntegerProperty.create("ox", 0, 4), OY = IntegerProperty.create("oy", 0, 2), OZ = IntegerProperty.create("oz", 0, 4);
    public MachinePartBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(OX, 2).setValue(OY, 0).setValue(OZ, 2)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(OX, OY, OZ); }
    @Override protected RenderShape getRenderShape(BlockState s) { return RenderShape.INVISIBLE; }
    @Override protected boolean propagatesSkylightDown(BlockState s, BlockGetter l, BlockPos p) { return true; }
    @Override protected float getShadeBrightness(BlockState s, BlockGetter l, BlockPos p) { return 1F; }

    public static BlockState toward(BlockPos part, BlockPos master) {
        return Machines.PART.get().defaultBlockState().setValue(OX, master.getX() - part.getX() + 2).setValue(OY, part.getY() - master.getY()).setValue(OZ, master.getZ() - part.getZ() + 2);
    }
    public static BlockPos masterOf(BlockPos p, BlockState s) {
        if (!s.hasProperty(OX)) return p;
        return p.offset(s.getValue(OX) - 2, -s.getValue(OY), s.getValue(OZ) - 2);
    }
    static MachineBE master(Level l, BlockPos p, BlockState s) { return l.getBlockEntity(masterOf(p, s)) instanceof MachineBE be ? be : null; }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, InteractionHand h, BlockHitResult hit) {
        BlockPos m = masterOf(p, s);
        BlockState ms = l.getBlockState(m);
        if (!(ms.getBlock() instanceof MachineBlock)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        return ms.useItemOn(st, l, pl, h, hit.withPosition(m));
    }
    @Override
    protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) {
        BlockPos m = masterOf(p, s);
        BlockState ms = l.getBlockState(m);
        if (!(ms.getBlock() instanceof MachineBlock)) return InteractionResult.PASS;
        return ms.useWithoutItem(l, pl, hit.withPosition(m));
    }
    @Override
    public BlockState playerWillDestroy(Level l, BlockPos p, BlockState s, Player pl) {
        BlockPos m = masterOf(p, s);
        if (!l.isClientSide && l.getBlockState(m).getBlock() instanceof MachineBlock) l.destroyBlock(m, !pl.isCreative(), pl);
        return super.playerWillDestroy(l, p, s, pl);
    }
    /** 주 블록이 없어지면 (폭발 등) 남은 칸도 정리 */
    @Override
    protected void onPlace(BlockState s, Level l, BlockPos p, BlockState old, boolean moving) {
        super.onPlace(s, l, p, old, moving);
        if (!l.isClientSide) l.scheduleTick(p, this, 2);
    }
    @Override
    protected void tick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
        if (!(l.getBlockState(masterOf(p, s)).getBlock() instanceof MachineBlock)) l.removeBlock(p, false);
    }
    @Override
    protected void neighborChanged(BlockState s, Level l, BlockPos p, Block b, BlockPos from, boolean moving) {
        if (!l.isClientSide) l.scheduleTick(p, this, 1);
    }
    @Override
    public ItemStack getCloneItemStack(BlockState s, HitResult t, LevelReader l, BlockPos p, Player pl) {
        return l.getBlockState(masterOf(p, s)).getBlock() instanceof MachineBlock mb ? new ItemStack(mb) : ItemStack.EMPTY;
    }
}
