package com.example.encroach.cooking;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 설치한 휴대용 가스버너.
 *  - 냄비·프라이팬을 들고 오른쪽 클릭 = 올려놓기 / 부탄가스 캔을 들고 = 끼우기
 *  - 빈손(또는 다른 것)으로 오른쪽 클릭 = 조리 화면 / 웅크리고 빈손 = 조리도구 내리기
 *  모양: FACING(앞 = 손잡이 쪽), LIT(불), TOOL(올린 조리도구)
 */
public class CampStoveBlock extends BaseEntityBlock {
    public static final MapCodec<CampStoveBlock> CODEC = simpleCodec(CampStoveBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty LIT = BooleanProperty.create("lit");
    public static final EnumProperty<Tool> TOOL = EnumProperty.create("tool", Tool.class);

    public enum Tool implements StringRepresentable {
        NONE("none"), POT("pot"), PAN("pan");
        private final String n;
        Tool(String n) { this.n = n; }
        @Override public String getSerializedName() { return n; }
        public static Tool of(String kind) { return "pot".equals(kind) ? POT : "pan".equals(kind) ? PAN : NONE; }
    }

    private static final VoxelShape BASE_NS = Block.box(2, 0, 3.5, 14, 5.2, 12.5), BASE_EW = Block.box(3.5, 0, 2, 12.5, 5.2, 14);
    private static final VoxelShape POT_S = Block.box(4, 5, 4, 12, 10.5, 12), PAN_S = Block.box(3.5, 5, 3.5, 12.5, 7, 12.5);

    public CampStoveBlock(Properties p) {
        super(p);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, false).setValue(TOOL, Tool.NONE));
    }

    @Override protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, LIT, TOOL); }
    @Override protected RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState s, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        VoxelShape base = s.getValue(FACING).getAxis() == Direction.Axis.Z ? BASE_NS : BASE_EW;
        return switch (s.getValue(TOOL)) {
            case POT -> Shapes.or(base, POT_S);
            case PAN -> Shapes.or(base, PAN_S);
            default -> base;
        };
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new CampStoveBlockEntity(pos, state); }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, Cooking.STOVE_BE.get(), CampStoveBlockEntity::serverTick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof CampStoveBlockEntity be)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        int slot = Cooking.isCookware(stack) ? CampStoveBlockEntity.TOOL : stack.getItem() instanceof ButaneItem ? CampStoveBlockEntity.GAS : -1;
        if (slot < 0 || !be.getItem(slot).isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            be.setItem(slot, stack.copyWithCount(1));
            if (!player.getAbilities().instabuild) stack.shrink(1);
            level.playSound(null, pos, slot == CampStoveBlockEntity.TOOL ? SoundEvents.LANTERN_PLACE : SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.8F, 1.3F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof CampStoveBlockEntity be)) return InteractionResult.PASS;
        if (player.isShiftKeyDown() && player.getMainHandItem().isEmpty() && !be.getItem(CampStoveBlockEntity.TOOL).isEmpty() && !state.getValue(LIT)) {
            if (!level.isClientSide) {                                                     // 조리도구 내리기
                ItemStack t = be.removeItemNoUpdate(CampStoveBlockEntity.TOOL);
                be.setChanged();
                if (!player.getInventory().add(t)) player.drop(t, false);
                level.playSound(null, pos, SoundEvents.LANTERN_BREAK, SoundSource.BLOCKS, 0.6F, 1.4F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide && player instanceof ServerPlayer sp) sp.openMenu(be, pos);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof CampStoveBlockEntity be) Containers.dropContents(level, pos, be);
        super.onRemove(state, level, pos, newState, moved);
    }

    /** 불꽃·김·지글지글 */
    @Override
    public void animateTick(BlockState s, Level level, BlockPos pos, RandomSource r) {
        if (!s.getValue(LIT)) return;
        double x = pos.getX() + 0.5, y = pos.getY() + 0.32, z = pos.getZ() + 0.5;
        for (int i = 0; i < 2; i++) {
            double a = r.nextDouble() * Math.PI * 2;
            level.addParticle(ParticleTypes.SMALL_FLAME, x + Math.cos(a) * 0.13, y, z + Math.sin(a) * 0.13, 0, 0.004, 0);
        }
        Tool t = s.getValue(TOOL);
        if (t == Tool.POT) {
            if (r.nextInt(3) == 0) level.addParticle(ParticleTypes.CLOUD, x + (r.nextDouble() - 0.5) * 0.3, pos.getY() + 0.68, z + (r.nextDouble() - 0.5) * 0.3, 0, 0.035, 0);
            if (r.nextInt(10) == 0) level.playLocalSound(x, y, z, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.BLOCKS, 0.5F, 0.8F + r.nextFloat() * 0.3F, false);
        } else if (t == Tool.PAN) {
            if (r.nextInt(2) == 0) level.addParticle(ParticleTypes.SMOKE, x + (r.nextDouble() - 0.5) * 0.4, pos.getY() + 0.46, z + (r.nextDouble() - 0.5) * 0.4, 0, 0.02, 0);
            if (r.nextInt(6) == 0) level.playLocalSound(x, y, z, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.7F, 1.4F + r.nextFloat() * 0.3F, false);
        }
        if (r.nextInt(16) == 0) level.playLocalSound(x, y, z, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 0.4F, 1.6F, false);
    }
}
