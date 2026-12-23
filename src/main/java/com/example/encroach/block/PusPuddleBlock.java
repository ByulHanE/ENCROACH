package com.example.encroach.block;

import com.example.encroach.core.EncroachEvents;
import com.example.encroach.effect.MyceliumEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 고름 웅덩이: 땅 위에 깔린 얇은 층. 밟으면 끈적하게 느려지고 균사가 스며든다. */
public class PusPuddleBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 1, 16);

    public PusPuddleBlock(Properties p) { super(p); }

    @Override
    protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction dir, BlockState nb, LevelAccessor level, BlockPos pos, BlockPos nbPos) {
        return dir == Direction.DOWN && !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, dir, nb, level, pos, nbPos);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!(entity instanceof LivingEntity le)) return;
        if (EncroachEvents.isInfected(le)) {                         // 감염체는 고름을 빨아들여 회복
            if (!level.isClientSide && le.tickCount % 40 == 0 && le.getHealth() < le.getMaxHealth()) le.heal(1.0f);
            return;
        }
        if (le instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        le.makeStuckInBlock(state, new Vec3(0.45, 1.0, 0.45));
        if (!level.isClientSide && le.tickCount % 40 == 0) {
            level.playSound(null, pos, SoundEvents.HONEY_BLOCK_STEP, SoundSource.BLOCKS, 0.8f, 0.6f);
            if (level.random.nextFloat() < 0.12f) MyceliumEffect.stack(le);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(10) == 0) {
            level.addParticle(ParticleTypes.BUBBLE_POP, pos.getX() + random.nextDouble(), pos.getY() + 0.08, pos.getZ() + random.nextDouble(), 0, 0.01, 0);
        }
    }
}
