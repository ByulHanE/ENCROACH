package com.example.encroach.compat.create.electric;

import com.example.encroach.compat.create.electric.DeviceBlock.Kind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 키 큰 전기 기기의 윗칸 (12/9 · 56) — 전신주 · 가로등. part 1 = 바로 위 (기둥, 아래 블록 모델이 그림), part 2 = 맨 위 (가로대 · 등 머리 모델).
 * 누르기 · 전선 · 부수기는 모두 맨 아래 기기(본체)로 넘김. 아이템 없음 (본체를 부수면 같이 없어짐).
 */
public class DevicePartBlock extends HorizontalDirectionalBlock {
    public static final IntegerProperty PART = IntegerProperty.create("part", 1, 2);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public final Kind kind;

    public DevicePartBlock(Kind kind, Properties p) {
        super(p);
        this.kind = kind;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(PART, 1).setValue(LIT, false));
    }
    @Override protected com.mojang.serialization.MapCodec<? extends HorizontalDirectionalBlock> codec() { return simpleCodec(p -> new DevicePartBlock(kind, p)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, PART, LIT); }

    public static BlockPos base(BlockState s, BlockPos p) { return p.below(s.getValue(PART)); }

    @Override
    public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        if (s.getValue(PART) == 1) return Block.box(6, 0, 6, 10, 16, 10);
        Direction f = s.getValue(FACING);
        if (kind == Kind.UTILITY_POLE) return Shapes.or(Block.box(6, 0, 6, 10, 12, 10), DeviceBlock.boxOf(f, 0, 9, 6.5, 16, 15, 9.5));
        return Shapes.or(Block.box(6.5, 0, 6.5, 9.5, 8, 9.5), DeviceBlock.boxOf(f, 4, 6, 0, 12, 14, 10));       // 가로등: 기둥 + 앞으로 뻗은 등 머리
    }
    @Override
    public int getLightEmission(BlockState s, BlockGetter l, BlockPos p) { return kind == Kind.STREET_LAMP && s.getValue(PART) == 2 && s.getValue(LIT) ? 15 : 0; }

    @Override
    protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) {
        BlockPos b = base(s, p);
        BlockState bs = l.getBlockState(b);
        return bs.getBlock() instanceof DeviceBlock ? bs.useWithoutItem(l, pl, hit.withPosition(b)) : InteractionResult.PASS;
    }
    @Override
    protected ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, InteractionHand h, BlockHitResult hit) {
        if (st.getItem() instanceof WireItem || st.getItem() instanceof WireCutterItem) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        BlockPos b = base(s, p);
        BlockState bs = l.getBlockState(b);
        return bs.getBlock() instanceof DeviceBlock ? bs.useItemOn(st, l, pl, h, hit.withPosition(b)) : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
    /** 윗칸이 부서지면 본체도 부서짐 (본체가 아이템을 떨어뜨림) */
    @Override
    public void onRemove(BlockState s, Level l, BlockPos p, BlockState n, boolean moving) {
        if (!s.is(n.getBlock()) && !l.isClientSide) {
            BlockPos b = base(s, p);
            if (l.getBlockState(b).getBlock() instanceof DeviceBlock d && d.kind == kind) l.destroyBlock(b, true);
        }
        super.onRemove(s, l, p, n, moving);
    }
    @Override
    protected boolean canSurvive(BlockState s, LevelReader l, BlockPos p) {
        return l.getBlockState(base(s, p)).getBlock() instanceof DeviceBlock d && d.kind == kind;
    }
    @Override
    protected BlockState updateShape(BlockState s, Direction d, BlockState n, net.minecraft.world.level.LevelAccessor l, BlockPos p, BlockPos np) {
        return canSurvive(s, l, p) ? s : Blocks.AIR.defaultBlockState();
    }
    @Override
    public ItemStack getCloneItemStack(BlockState s, HitResult t, LevelReader l, BlockPos p, Player pl) {
        return new ItemStack(Electric.DEVICES.get(kind).get());
    }
}
