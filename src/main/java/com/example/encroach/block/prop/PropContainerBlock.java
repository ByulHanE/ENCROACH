package com.example.encroach.block.prop;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;

/** 한 칸 보관함 소품 (서류 캐비닛·공구함·의약품 보관함·생물 폐기물 통) */
public class PropContainerBlock extends PropBlock implements EntityBlock, PropContainerBlockEntity.Storage {
    private final int slots;
    private final SoundEvent open;

    public PropContainerBlock(Properties p, double[][] boxes, int slots, SoundEvent open) {
        super(p, boxes);
        this.slots = slots; this.open = open;
    }

    @Override public int slots() { return slots; }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new PropContainerBlockEntity(pos, state); }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return openAt(level, pos, player, open);
    }

    static InteractionResult openAt(Level level, BlockPos pos, Player player, SoundEvent sound) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (level.getBlockEntity(pos) instanceof PropContainerBlockEntity be) {
            player.openMenu(be);
            level.playSound(null, pos, sound, SoundSource.BLOCKS, 0.6F, 0.9F + level.random.nextFloat() * 0.2F);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        Containers.dropContentsOnDestroy(state, next, level, pos);
        super.onRemove(state, level, pos, next, moved);
    }

    /** 두 칸 보관함 (냉장고): 블록엔티티는 아래쪽에만 */
    public static class Tall extends TallPropBlock implements EntityBlock, PropContainerBlockEntity.Storage {
        private final int slots;
        private final SoundEvent open;

        public Tall(Properties p, double[][] lower, double[][] upper, int slots, SoundEvent open) {
            super(p, lower, upper);
            this.slots = slots; this.open = open;
        }

        @Override public int slots() { return slots; }
        @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return state.getValue(HALF) == DoubleBlockHalf.LOWER ? new PropContainerBlockEntity(pos, state) : null;
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            return openAt(level, base(state, pos), player, open);
        }

        @Override
        protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
            if (state.getValue(HALF) == DoubleBlockHalf.LOWER) Containers.dropContentsOnDestroy(state, next, level, pos);
            super.onRemove(state, level, pos, next, moved);
        }
    }

    static boolean server(Level l) { return l instanceof ServerLevel; }
}
