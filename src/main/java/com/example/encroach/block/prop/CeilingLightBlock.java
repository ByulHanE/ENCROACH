package com.example.encroach.block.prop;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/** 천장 형광등: 우클릭으로 켜고 끔. 비상 전원이 남은 곳만 켜져 있음 */
public class CeilingLightBlock extends PropBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public CeilingLightBlock(Properties p, double[][] boxes) {
        super(p, boxes);
        this.registerDefaultState(this.defaultBlockState().setValue(LIT, true));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, LIT); }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            level.setBlock(pos, state.cycle(LIT), 3);
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.4F, state.getValue(LIT) ? 0.5F : 0.7F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** 켜진 등은 가끔 지직거림 */
    @Override
    public void animateTick(BlockState s, Level l, BlockPos p, RandomSource r) {
        if (s.getValue(LIT) && r.nextInt(40) == 0)
            l.playLocalSound(p.getX() + 0.5, p.getY() + 0.9, p.getZ() + 0.5, SoundEvents.BEEHIVE_WORK, SoundSource.BLOCKS, 0.05F, 2.0F, false);
    }
}
