package com.example.encroach.block.prop;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 자판기: 남은 재고(0~3)만큼 버튼을 누르면 간식이 굴러 나옴. 재고가 있으면 불이 들어와 있음.
 * 전기가 끊긴 도시라 덜컹거리며 나오고, 다 떨어지면 헛 버튼 소리만 남.
 */
public class VendingMachineBlock extends TallPropBlock {
    public static final IntegerProperty STOCK = IntegerProperty.create("stock", 0, 3);

    public VendingMachineBlock(Properties p, double[][] lower, double[][] upper) {
        super(p, lower, upper);
        this.registerDefaultState(this.defaultBlockState().setValue(STOCK, 3));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, HALF, STOCK); }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        BlockPos lo = base(state, pos);
        BlockState low = level.getBlockState(lo);
        if (!low.is(this)) return InteractionResult.PASS;
        int stock = low.getValue(STOCK);
        if (stock <= 0) {
            level.playSound(null, lo, SoundEvents.STONE_BUTTON_CLICK_OFF, SoundSource.BLOCKS, 0.6F, 0.6F);
            return InteractionResult.CONSUME;
        }
        level.playSound(null, lo, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.6F, 1.2F);
        level.playSound(null, lo, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.7F, 0.7F);
        ItemStack snack = switch (level.random.nextInt(7)) {
            case 0 -> new ItemStack(Items.COOKIE, 2 + level.random.nextInt(3));
            case 1 -> new ItemStack(Items.BREAD);
            case 2 -> new ItemStack(Items.APPLE);
            case 3 -> new ItemStack(Items.DRIED_KELP, 3 + level.random.nextInt(4));
            case 4 -> new ItemStack(Items.HONEY_BOTTLE);
            case 5 -> new ItemStack(Items.PUMPKIN_PIE);
            default -> new ItemStack(Items.MELON_SLICE, 2 + level.random.nextInt(3));
        };
        Direction f = low.getValue(FACING);
        ItemEntity it = new ItemEntity(level, lo.getX() + 0.5 + f.getStepX() * 0.7, lo.getY() + 0.35, lo.getZ() + 0.5 + f.getStepZ() * 0.7, snack);
        it.setDeltaMovement(f.getStepX() * 0.08, 0.05, f.getStepZ() * 0.08);
        level.addFreshEntity(it);
        level.setBlock(lo, low.setValue(STOCK, stock - 1), 3);
        BlockState up = level.getBlockState(lo.above());
        if (up.is(this)) level.setBlock(lo.above(), up.setValue(STOCK, stock - 1), 3);
        return InteractionResult.CONSUME;
    }
}
