package com.example.encroach.casino;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * ㈜임도혁 룰렛 머신 (2칸 높이): 아래칸 = 캐비닛(베팅 버튼·칩 받침·로고), 위칸 = 유리 돔 안 룰렛 휠 + 전광판.
 * 오른쪽 클릭 → 머신 전용 베팅 화면 (단말기와 따로, 배급표를 직접 검) → 돌리면 머신의 휠이 돌아감 (주변 사람 모두 보임, RouletteMachineRenderer).
 * 블록 엔티티는 아래칸에만.
 */
public class RouletteMachineBlock extends BaseEntityBlock {
    public static final MapCodec<RouletteMachineBlock> CODEC = simpleCodec(RouletteMachineBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    private static final VoxelShape LOWER = Block.box(1, 0, 1, 15, 16, 15);
    private static final VoxelShape UPPER = Shapes.or(Block.box(1, 0, 1, 15, 4, 15), Block.box(2.5, 4, 2.5, 13.5, 12, 13.5), Block.box(1, 12, 1, 15, 15, 15));

    public RouletteMachineBlock(Properties p) {
        super(p);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(HALF, DoubleBlockHalf.LOWER));
    }

    @Override protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, HALF); }
    @Override protected RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return s.getValue(HALF) == DoubleBlockHalf.LOWER ? LOWER : UPPER; }
    @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(FACING, r.rotate(s.getValue(FACING))); }
    @Override protected BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(FACING))); }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        BlockPos p = c.getClickedPos();
        if (p.getY() >= c.getLevel().getMaxBuildHeight() - 1 || !c.getLevel().getBlockState(p.above()).canBeReplaced(c)) return null;
        return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite());
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState s, LivingEntity by, ItemStack st) {
        level.setBlock(pos.above(), s.setValue(HALF, DoubleBlockHalf.UPPER), 3);
    }

    @Override
    protected boolean canSurvive(BlockState s, LevelReader l, BlockPos p) {
        if (s.getValue(HALF) == DoubleBlockHalf.LOWER) return true;
        BlockState b = l.getBlockState(p.below());
        return b.is(this) && b.getValue(HALF) == DoubleBlockHalf.LOWER;
    }

    @Override
    protected BlockState updateShape(BlockState s, Direction d, BlockState n, LevelAccessor l, BlockPos p, BlockPos np) {
        DoubleBlockHalf h = s.getValue(HALF);
        if (d.getAxis() == Direction.Axis.Y && (h == DoubleBlockHalf.LOWER) == (d == Direction.UP))      // 짝이 사라지면 같이 사라짐
            return n.is(this) && n.getValue(HALF) != h ? s : Blocks.AIR.defaultBlockState();
        return super.updateShape(s, d, n, l, p, np);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState s, Player player) {
        if (!level.isClientSide && player.isCreative() && s.getValue(HALF) == DoubleBlockHalf.UPPER) {     // 창작 모드로 위칸을 부수면 아래칸도 (아이템 없이)
            BlockPos b = pos.below();
            if (level.getBlockState(b).is(this)) level.setBlock(b, Blocks.AIR.defaultBlockState(), 35);
        }
        return super.playerWillDestroy(level, pos, s, player);
    }

    public static BlockPos base(BlockState s, BlockPos p) { return s.getValue(HALF) == DoubleBlockHalf.UPPER ? p.below() : p; }

    @Override
    protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        BlockPos b = base(s, pos);
        if (level.isClientSide) com.example.encroach.client.ClientHooks.openMachine(b.asLong());
        else if (player instanceof ServerPlayer sp) {
            Casino.machineInfo(sp);
            level.playSound(null, b, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.BLOCKS, 0.6F, 1.6F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level level, BlockState s, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, CasinoRegistry.MACHINE_BE.get(), (l, p, st, be) -> be.serverTick());
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return state.getValue(HALF) == DoubleBlockHalf.LOWER ? new RouletteMachineBlockEntity(pos, state) : null; }

    /** 전광판 반짝임 */
    @Override
    public void animateTick(BlockState s, Level level, BlockPos pos, RandomSource r) {
        if (s.getValue(HALF) != DoubleBlockHalf.UPPER || r.nextInt(6) != 0) return;
        level.addParticle(net.minecraft.core.particles.ParticleTypes.WAX_ON, pos.getX() + 0.2 + r.nextDouble() * 0.6, pos.getY() + 0.95, pos.getZ() + 0.2 + r.nextDouble() * 0.6, 0, 0.02, 0);
    }
}
