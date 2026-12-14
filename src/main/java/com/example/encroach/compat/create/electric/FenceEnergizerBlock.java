package com.example.encroach.compat.create.electric;

import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 울타리 발전기 (12/8 · 44): 전기 울타리 칸 자체에 설치되는 일체형 — 이 블록이 곧 울타리(이웃과 이어지고 감전 구간에 포함)이면서
 * 기둥 한쪽(FACING)에 발전기 함이 붙어 있음. 전기 울타리에 대고 우클릭해서 설치 (FenceEnergizerItem). 부수면 발전기 + 전기 울타리가 나옴.
 */
public class FenceEnergizerBlock extends ElectricFenceBlock implements IBE<DeviceBE> {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty LIT = DeviceBlock.LIT;

    public FenceEnergizerBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }
    /** 동서남북 이어짐 속성 (CrossCollisionBlock 의 protected 값을 밖에서 쓰도록) */
    public static BooleanProperty side(Direction d) { return PROPERTY_BY_DIRECTION.get(d); }
    @Override public com.mojang.serialization.MapCodec<? extends IronBarsBlock> codec() { return simpleCodec(FenceEnergizerBlock::new); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(FACING, LIT); }

    /** 발전기 함 (북쪽 기준: 기둥 앞쪽에 매달림) */
    static VoxelShape box(Direction f) {
        var a = Spec.rot(new net.minecraft.world.phys.Vec3(3 / 16.0 - .5, 1.4 / 16 - .5, 0.8 / 16 - .5), f);
        var b = Spec.rot(new net.minecraft.world.phys.Vec3(13 / 16.0 - .5, 14.2 / 16 - .5, 7.0 / 16 - .5), f);
        return Shapes.box(Math.min(a.x, b.x) + .5, Math.min(a.y, b.y) + .5, Math.min(a.z, b.z) + .5, Math.max(a.x, b.x) + .5, Math.max(a.y, b.y) + .5, Math.max(a.z, b.z) + .5);
    }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return Shapes.or(super.getShape(s, l, p, c), box(s.getValue(FACING))); }
    @Override public VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return Shapes.or(super.getCollisionShape(s, l, p, c), box(s.getValue(FACING))); }

    @Override protected BlockState rotate(BlockState s, Rotation r) { return super.rotate(s, r).setValue(FACING, r.rotate(s.getValue(FACING))); }
    @Override protected BlockState mirror(BlockState s, Mirror m) { return super.mirror(s, m).setValue(FACING, m.mirror(s.getValue(FACING))); }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, InteractionHand h, BlockHitResult hit) {
        if (st.getItem() instanceof WireItem || st.getItem() instanceof WireCutterItem) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;   // 전선 · 절단기 → 아이템 쪽에서
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
    @Override
    protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) {
        if (!(l.getBlockEntity(p) instanceof DeviceBE be)) return InteractionResult.PASS;
        if (!l.isClientSide) pl.displayClientMessage(be.status(), true);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override
    public void onRemove(BlockState s, Level l, BlockPos p, BlockState n, boolean moving) {
        if (!s.is(n.getBlock()) && !l.isClientSide && l.getBlockEntity(p) instanceof DeviceBE be) be.onBroken();
        IBE.onRemove(s, l, p, n);
    }
    @Override
    public void animateTick(BlockState s, Level l, BlockPos p, RandomSource r) {
        if (!s.getValue(LIT) || r.nextInt(14) != 0) return;
        l.addParticle(ParticleTypes.ELECTRIC_SPARK, p.getX() + .5, p.getY() + .2 + r.nextFloat() * .7, p.getZ() + .5, 0, 0, 0);   // 기둥에 가끔 불꽃
    }

    @Override public Class<DeviceBE> getBlockEntityClass() { return DeviceBE.class; }
    @Override public BlockEntityType<? extends DeviceBE> getBlockEntityType() { return Electric.DEVICE_BE.get(); }
}
