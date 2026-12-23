package com.example.encroach.block;

import com.example.encroach.quest.QuestData;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3f;

/** 방역 단말기: 낡은 CRT 컴퓨터. 우클릭하면 의뢰(퀘스트) 화면이 열림 */
public class QuestTerminalBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<QuestTerminalBlock> CODEC = simpleCodec(QuestTerminalBlock::new);
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 14, 15);

    public QuestTerminalBlock(Properties p) {
        super(p);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) { return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite()); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.4F, 1.8F);
            QuestData.open(sp, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState s, Level l, BlockPos p, RandomSource r) {   // 화면 앞 녹색 빛 알갱이
        if (r.nextInt(6) != 0) return;
        Direction f = s.getValue(FACING);
        l.addParticle(new DustParticleOptions(new Vector3f(0.3F, 1.0F, 0.5F), 0.5F),
                p.getX() + 0.5 + f.getStepX() * 0.5 + (r.nextFloat() - 0.5) * 0.5, p.getY() + 0.5 + r.nextFloat() * 0.35, p.getZ() + 0.5 + f.getStepZ() * 0.5 + (r.nextFloat() - 0.5) * 0.5, 0, 0.01, 0);
    }
}
