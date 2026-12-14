package com.example.encroach.block;

import com.example.encroach.EncroachConfig;
import com.example.encroach.core.EncroachEvents;
import com.example.encroach.effect.MyceliumEffect;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 포자 꽃: 감염되지 않은 생물이 가까이 오면 터져서 주변에 균사 침투를 퍼뜨린다. */
public class SporeBloomBlock extends BushBlock {
    public static final MapCodec<SporeBloomBlock> CODEC = simpleCodec(SporeBloomBlock::new);
    public static final BooleanProperty CHARGED = BooleanProperty.create("charged");
    private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 15, 13);
    private static final int POLL = 10;

    public SporeBloomBlock(Properties p) {
        super(p);
        registerDefaultState(stateDefinition.any().setValue(CHARGED, true));
    }

    @Override protected MapCodec<? extends BushBlock> codec() { return CODEC; }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(CHARGED); }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return Infestation.isInfestedGround(state) || state.is(BlockTags.DIRT);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE.move(state.getOffset(level, pos).x, 0, state.getOffset(level, pos).z);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        if (!level.isClientSide && !level.getBlockTicks().hasScheduledTick(pos, this))
            level.scheduleTick(pos, this, state.getValue(CHARGED) ? POLL : EncroachConfig.SPORE_RECHARGE.get());
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(CHARGED)) {                 // 다시 부풂
            level.setBlockAndUpdate(pos, state.setValue(CHARGED, true));
            level.playSound(null, pos, SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.BLOCKS, 0.6f, 0.6f);
            level.scheduleTick(pos, this, POLL);
            return;
        }
        if (!level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(2.0), SporeBloomBlock::victim).isEmpty()) burst(state, level, pos);
        else level.scheduleTick(pos, this, POLL);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level instanceof ServerLevel sl && state.getValue(CHARGED) && entity instanceof LivingEntity le && victim(le)) burst(state, sl, pos);
    }

    /** 터뜨리는 대상: 감염체가 아닌 살아 있는 생물 (크리에이티브 플레이어도 터뜨림 — 관전 모드만 제외) */
    private static boolean victim(LivingEntity e) {
        if (!e.isAlive() || EncroachEvents.isInfected(e)) return false;
        return !(e instanceof Player p) || !p.isSpectator();
    }

    /** 예약된 감지 틱이 사라진 꽃(옛 월드, 명령어로 놓은 꽃 등)도 다시 살아나게: 무작위 틱마다 예약을 확인 */
    @Override
    protected boolean isRandomlyTicking(BlockState state) { return true; }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.getBlockTicks().hasScheduledTick(pos, this))
            level.scheduleTick(pos, this, state.getValue(CHARGED) ? POLL : EncroachConfig.SPORE_RECHARGE.get());
    }

    private void burst(BlockState state, ServerLevel level, BlockPos pos) {
        double x = pos.getX() + 0.5, y = pos.getY() + 0.6, z = pos.getZ() + 0.5;
        level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, x, y, z, 60, 1.6, 0.8, 1.6, 0.02);
        level.sendParticles(ParticleTypes.WARPED_SPORE, x, y, z, 40, 1.2, 0.6, 1.2, 0.05);
        level.sendParticles(ParticleTypes.SNEEZE, x, y, z, 20, 0.3, 0.3, 0.3, 0.12);
        level.playSound(null, pos, SoundEvents.PUFFER_FISH_BLOW_UP, SoundSource.BLOCKS, 1.0f, 0.5f);
        level.playSound(null, pos, SoundEvents.SLIME_SQUISH, SoundSource.BLOCKS, 1.0f, 0.6f);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(3.0), SporeBloomBlock::victim)) {
            boolean creative = e instanceof Player p && p.isCreative();
            if (com.example.encroach.item.GasMaskItem.protects(e)) { if (!creative) com.example.encroach.item.GasMaskItem.spend(e, com.example.encroach.item.GasMaskItem.COST_STACK); continue; }   // 방독면: 포자를 다 막음 (12/11)
            e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120, 0));
            e.addEffect(new MobEffectInstance(MobEffects.POISON, 40, 0));
            if (!creative && level.random.nextDouble() < EncroachConfig.SPORE_INFECT_CHANCE.get()) MyceliumEffect.stack(e);
        }
        level.setBlockAndUpdate(pos, state.setValue(CHARGED, false));
        level.scheduleTick(pos, this, EncroachConfig.SPORE_RECHARGE.get());
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(CHARGED) && random.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.SPORE_BLOSSOM_AIR, pos.getX() + 0.3 + random.nextDouble() * 0.4, pos.getY() + 0.7, pos.getZ() + 0.3 + random.nextDouble() * 0.4, 0, 0.01, 0);
        }
    }
}
