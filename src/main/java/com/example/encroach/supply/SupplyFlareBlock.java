package com.example.encroach.supply;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3f;

/** 신호 연막통 (12/9 · 63): 보급 상자 옆에 꽂혀 3분 동안 빨간 연막 (위로 30칸쯤 보임) — 끝나면 사라짐 */
public class SupplyFlareBlock extends Block {
    static final VoxelShape SHAPE = box(6, 0, 6, 10, 12, 10);
    static final Vector3f RED = new Vector3f(1F, 0.18F, 0.12F);
    public SupplyFlareBlock(Properties p) { super(p); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
    @Override protected void onPlace(BlockState s, Level l, BlockPos p, BlockState old, boolean moving) {
        super.onPlace(s, l, p, old, moving);
        if (!l.isClientSide && !old.is(this)) { l.scheduleTick(p, this, SupplyConfig.FLARE.get()); l.playSound(null, p, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1F, 0.8F); }
    }
    @Override protected void tick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
        l.playSound(null, p, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6F, 1.2F);
        l.removeBlock(p, false);
    }
    @Override public void animateTick(BlockState s, Level l, BlockPos p, RandomSource r) {
        double x = p.getX() + .5, y = p.getY() + .75, z = p.getZ() + .5;
        for (int i = 0; i < 3; i++) l.addAlwaysVisibleParticle(new DustParticleOptions(RED, 3.5F), true, x + (r.nextDouble() - .5) * .3, y + r.nextDouble() * 2, z + (r.nextDouble() - .5) * .3, 0, 0.1, 0);
        l.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, true, x, y, z, (r.nextDouble() - .5) * .01, 0.09, (r.nextDouble() - .5) * .01);
        if (r.nextInt(3) == 0) l.addParticle(ParticleTypes.LAVA, x, y + .1, z, 0, 0, 0);
        if (r.nextInt(8) == 0) l.playLocalSound(x, y, z, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 0.6F, 1.4F, false);
    }
}
