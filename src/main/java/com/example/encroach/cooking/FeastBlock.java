package com.example.encroach.cooking;

import com.example.encroach.food.Foods;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

/**
 * 놓는 요리 (Farmer's Delight 의 잔치 요리처럼): 완성 요리를 웅크리고 바닥에 오른쪽 클릭하면 놓임 →
 * 빈손(아무 손)으로 오른쪽 클릭할 때마다 한 조각(serving)씩 덜어 감, 마지막 조각을 가져가면 사라짐.
 * 하나도 덜지 않은 상태(4조각)에서 부수면 요리가 그대로 나옴 (loot_table/blocks/placed_*.json).
 */
public class FeastBlock extends Block {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final int MAX = 4;
    public static final IntegerProperty SERVINGS = IntegerProperty.create("servings", 1, MAX);

    private final Supplier<? extends Item> serving;
    private final VoxelShape shape;

    public FeastBlock(Properties p, Supplier<? extends Item> serving, double height) {
        super(p);
        this.serving = serving;
        this.shape = Block.box(1, 0, 1, 15, height, 15);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(SERVINGS, MAX));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, SERVINGS); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
    @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(FACING, r.rotate(s.getValue(FACING))); }
    @Override protected BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(FACING))); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return shape; }

    @Override
    protected boolean canSurvive(BlockState s, LevelReader l, BlockPos p) { return l.getBlockState(p.below()).isFaceSturdy(l, p.below(), Direction.UP); }

    @Override
    protected BlockState updateShape(BlockState s, Direction d, BlockState n, LevelAccessor l, BlockPos p, BlockPos np) {
        return d == Direction.DOWN && !s.canSurvive(l, p) ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : super.updateShape(s, d, n, l, p, np);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        ItemStack one = new ItemStack(serving.get());
        Foods.stamp(one, level.getGameTime(), 0);                                         // 덜어 낸 순간부터 신선도
        if (!player.getInventory().add(one)) player.drop(one, false);
        int left = s.getValue(SERVINGS) - 1;
        level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_GENERIC.value(), SoundSource.BLOCKS, 0.7F, 1.4F);
        if (left <= 0) {
            level.removeBlock(pos, false);
            level.playSound(null, pos, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 0.5F, 1.4F);
        } else level.setBlock(pos, s.setValue(SERVINGS, left), 3);
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        player.displayClientMessage(Component.translatable("message.encroach.feast.take", one.getHoverName(), left), true);
        return InteractionResult.CONSUME;
    }
}
