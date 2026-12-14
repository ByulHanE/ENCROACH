package com.example.encroach.block.prop;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** 정수기: 물통에 남은 물(0~3)만큼 빈 병에 깨끗한 물을 받을 수 있음. 물이 빠지면 통이 비어 보임 */
public class WaterCoolerBlock extends TallPropBlock {
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 3);

    public WaterCoolerBlock(Properties p, double[][] lower, double[][] upper) {
        super(p, lower, upper);
        this.registerDefaultState(this.defaultBlockState().setValue(LEVEL, 3));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, HALF, LEVEL); }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Items.GLASS_BOTTLE)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        BlockPos lo = base(state, pos);
        BlockState low = level.getBlockState(lo);
        if (!low.is(this) || low.getValue(LEVEL) <= 0) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            int lv = low.getValue(LEVEL) - 1;
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, PotionContents.createItemStack(Items.POTION, Potions.WATER)));
            level.playSound(null, lo, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.setBlock(lo, low.setValue(LEVEL, lv), 3);
            BlockState up = level.getBlockState(lo.above());
            if (up.is(this)) level.setBlock(lo.above(), up.setValue(LEVEL, lv), 3);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }
}
