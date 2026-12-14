package com.example.encroach.block;

import com.example.encroach.core.EncroachData;
import com.example.encroach.core.EncroachEvents;
import com.example.encroach.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 감염 알: 감염 지역에 무리 지어 자라는 살덩이 알.
 * 단계 0(작음) → 1 → 2(다 자람: 맥박이 뛰고 빛남) → 3(터진 껍질).
 * 다 자란 알은 가까이 온 생물을 느끼면(또는 시간이 지나면) 살점을 튀기며 터지고 감염체가 기어 나온다.
 */
public class InfestedEggBlock extends Block implements net.minecraft.world.level.block.EntityBlock {
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 3);
    private static final VoxelShape[] SHAPES = {
            Block.box(6, 0, 6, 10, 6, 10), Block.box(5, 0, 5, 11, 8, 11), Block.box(4, 0, 4, 12, 11, 12), Block.box(3, 0, 3, 13, 4, 13)};
    private static final int POLL = 20;
    private static final int AGITATE_TICKS = 30;        // 터지기 전 몸부림 시간
    private static final int SPAWN_DELAY = 5;           // 터진 뒤 새끼가 기어 나오기까지
    private static final int NEARBY_CAP = 10;          // 주변(16칸)에 감염체가 이만큼 넘게 있으면 터져도 아무것도 안 나옴

    public InfestedEggBlock(Properties p) {
        super(p);
        registerDefaultState(stateDefinition.any().setValue(STAGE, 0));
    }

    @Override
    public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new InfestedEggBlockEntity(pos, state);
    }

    private static InfestedEggBlockEntity be(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof InfestedEggBlockEntity e ? e : null;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(STAGE); }

    @Override
    protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPES[s.getValue(STAGE)]; }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction dir, BlockState nb, LevelAccessor level, BlockPos pos, BlockPos nbPos) {
        return dir == Direction.DOWN && !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, dir, nb, level, pos, nbPos);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        if (!level.isClientSide && state.getValue(STAGE) == 2 && !level.getBlockTicks().hasScheduledTick(pos, this)) level.scheduleTick(pos, this, POLL);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int st = state.getValue(STAGE);
        if (st < 2) {
            if (Infestation.enabled(level) && random.nextFloat() < 0.35f) {
                level.setBlockAndUpdate(pos, state.setValue(STAGE, st + 1));
                level.playSound(null, pos, SoundEvents.SLIME_SQUISH_SMALL, SoundSource.BLOCKS, 0.6f, 0.6f);
            }
        } else if (st == 2) {
            if (random.nextInt(8) == 0) agitate(level, pos);                // 아무도 안 와도 언젠가는 터짐
        } else if (random.nextInt(3) == 0 && (be(level, pos) == null || be(level, pos).spawned)) {   // 터진 껍질은 녹아 고름 웅덩이가 됨
            BlockState pus = ModBlocks.PUS_PUDDLE.get().defaultBlockState();
            level.setBlockAndUpdate(pos, pus.canSurvive(level, pos) ? pus : Blocks.AIR.defaultBlockState());
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        InfestedEggBlockEntity e = be(level, pos);
        int st = state.getValue(STAGE);
        if (st == 3) {                                                    // 터진 직후: 새끼가 기어 나옴
            if (e != null && !e.spawned) { e.spawned = true; e.sync(); spawnHatchling(level, pos); }
            return;
        }
        if (st != 2) return;
        if (e != null && e.agitateStart >= 0) {                           // 몸부림이 끝나면 터짐
            if (level.getGameTime() - e.agitateStart >= AGITATE_TICKS) burst(level, pos, state);
            else level.scheduleTick(pos, this, (int) Math.max(1, AGITATE_TICKS - (level.getGameTime() - e.agitateStart)));
            return;
        }
        boolean sensed = !level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(5.0), InfestedEggBlock::prey).isEmpty();
        if (sensed && random.nextInt(2) == 0) agitate(level, pos);
        else level.scheduleTick(pos, this, POLL);
    }

    /** 터지기 직전: 알이 격하게 꿈틀거리고 안에서 긁는 소리 */
    public void agitate(ServerLevel level, BlockPos pos) {
        InfestedEggBlockEntity e = be(level, pos);
        if (e == null || e.agitateStart >= 0) return;
        e.agitateStart = level.getGameTime(); e.sync();
        level.playSound(null, pos, SoundEvents.SNIFFER_EGG_CRACK, SoundSource.BLOCKS, 1.0f, 0.6f);
        level.playSound(null, pos, SoundEvents.WARDEN_HEARTBEAT, SoundSource.BLOCKS, 1.0f, 1.6f);
        level.scheduleTick(pos, this, AGITATE_TICKS);
    }

    private static boolean prey(LivingEntity e) {
        if (!e.isAlive() || EncroachEvents.isInfected(e)) return false;
        return !(e instanceof Player p) || !p.isSpectator();                // 크리에이티브로 다가가도 터짐(시험용), 관전 모드만 제외
    }

    /** 알이 터진다: 껍질이 꽃잎처럼 찢겨 벌어지고 살점·체액이 튄다. 새끼는 SPAWN_DELAY 뒤에 기어 나옴 */
    public void burst(ServerLevel level, BlockPos pos, BlockState state) {
        double x = pos.getX() + 0.5, y = pos.getY() + 0.45, z = pos.getZ() + 0.5;
        BlockParticleOption gore = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.NETHER_WART_BLOCK.defaultBlockState());
        BlockParticleOption slime = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SLIME_BLOCK.defaultBlockState());
        level.sendParticles(gore, x, y, z, 70, 0.35, 0.35, 0.35, 0.35);
        level.sendParticles(slime, x, y, z, 30, 0.3, 0.3, 0.3, 0.25);
        level.sendParticles(ParticleTypes.ITEM_SLIME, x, y + 0.2, z, 25, 0.4, 0.3, 0.4, 0.15);
        level.sendParticles(ParticleTypes.CRIMSON_SPORE, x, y + 0.3, z, 40, 0.8, 0.5, 0.8, 0.02);
        level.sendParticles(ParticleTypes.EXPLOSION, x, y, z, 1, 0, 0, 0, 0);
        level.playSound(null, pos, SoundEvents.TURTLE_EGG_HATCH, SoundSource.BLOCKS, 1.2f, 0.5f);
        level.playSound(null, pos, SoundEvents.SLIME_BLOCK_BREAK, SoundSource.BLOCKS, 1.2f, 0.6f);
        level.playSound(null, pos, SoundEvents.HONEY_BLOCK_BREAK, SoundSource.BLOCKS, 1.0f, 0.5f);
        level.setBlockAndUpdate(pos, state.setValue(STAGE, 3));
        InfestedEggBlockEntity e = be(level, pos);
        if (e != null) { e.burstTime = level.getGameTime(); e.spawned = false; e.sync(); }
        level.scheduleTick(pos, this, SPAWN_DELAY);
    }

    private void spawnHatchling(ServerLevel level, BlockPos pos) {
        double x = pos.getX() + 0.5, y = pos.getY() + 0.45, z = pos.getZ() + 0.5;
        level.sendParticles(ParticleTypes.ITEM_SLIME, x, y + 0.3, z, 12, 0.2, 0.2, 0.2, 0.1);
        level.playSound(null, pos, SoundEvents.SLIME_SQUISH, SoundSource.BLOCKS, 1.0f, 0.5f);
        int near = level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(16.0), EncroachEvents::isInfected).size();
        if (near >= NEARBY_CAP) return;
        // 알구더기 떼가 꿈틀거리며 쏟아져 나옴 (잠식 단계가 높을수록 더 많이)
        int phase = EncroachData.get(level.getServer()).phase();
        int count = 2 + level.random.nextInt(2) + (phase >= 3 ? 1 : 0);
        Player p = level.getNearestPlayer(x, y, z, 12, true);
        for (int i = 0; i < count && near + i < NEARBY_CAP; i++) {
            Mob mob = ModEntities.BROOD_MAGGOT.get().create(level);
            if (mob == null) return;
            mob.moveTo(x, pos.getY() + 0.2, z, level.random.nextFloat() * 360f, 0f);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.MOB_SUMMONED, null);
            mob.setDeltaMovement(new Vec3((level.random.nextDouble() - 0.5) * 0.4, 0.3 + level.random.nextDouble() * 0.15, (level.random.nextDouble() - 0.5) * 0.4));
            level.addFreshEntity(mob);
            if (p != null && !p.isCreative() && !p.isSpectator()) mob.setTarget(p);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(STAGE) != 2) return;
        if (random.nextInt(5) == 0) {                   // 겉면에 맺혀 흐르는 체액
            level.addParticle(ParticleTypes.DRIPPING_HONEY, pos.getX() + 0.3 + random.nextDouble() * 0.4, pos.getY() + 0.5, pos.getZ() + 0.3 + random.nextDouble() * 0.4, 0, 0, 0);
        }
        if (random.nextInt(30) == 0) {                  // 안에서 뛰는 심장 소리
            level.playLocalSound(pos, SoundEvents.WARDEN_HEARTBEAT, SoundSource.BLOCKS, 0.35f, 1.3f, false);
        }
    }
}
