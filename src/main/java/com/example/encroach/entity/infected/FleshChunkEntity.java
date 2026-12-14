package com.example.encroach.entity.infected;

import com.example.encroach.entity.ModEntities;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 살점: 감염 크리퍼가 터지면서 흩뿌려진 살덩이. 반쯤 파묻힌 심장이 아직 '쿵-쿵' 뛰고 있음. 공격하지 않음.
 *  - 소리를 듣지 못하고, 혼자서는 움직이지 못함 (밀거나 비명자가 불러도 제자리)
 *  - 자기 주변(3칸)에 살점이 5개 이상 모여 있으면: 서로를 향해 촉수를 뻗어 붙잡고(심장이 빨라짐)
 *    2초 동안 한가운데로 끌려 들어가며 꿈틀대다가 녹아 붙어 '응집체'가 됨
 *  - 10분 동안 아무 일도 없으면 말라 비틀어져 죽음
 */
public class FleshChunkEntity extends PathfinderMob {
    public static final int MERGE_COUNT = 5;
    private static final double MERGE_RADIUS = 3.0;
    private static final int PULL_TICKS = 40;
    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> GATHER =
            net.minecraft.network.syncher.SynchedEntityData.defineId(FleshChunkEntity.class, net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
    private Vec3 pullTo;
    private int pullTicks;
    private float gatherA, gatherAO;
    private static final int LIFETIME = 12000;
    private int life, scan, beatTimer;
    private boolean gathering;

    public FleshChunkEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.xpReward = 1;
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 5.0)
                .add(Attributes.MOVEMENT_SPEED, 0.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.FOLLOW_RANGE, 16.0);
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(GATHER, false); }

    /** 혼자서는 움직이지 못함: 합쳐지려고 끌려갈 때만 미끄러지듯 움직임 */
    @Override public void travel(Vec3 v) { super.travel(Vec3.ZERO); }
    @Override public boolean isPushable() { return false; }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            gatherAO = gatherA;
            gatherA += ((this.entityData.get(GATHER) ? 1.0F : 0.0F) - gatherA) * 0.15F;
            if (this.entityData.get(GATHER) && this.random.nextInt(3) == 0) {
                this.level().addParticle(ParticleTypes.DRIPPING_DRIPSTONE_LAVA, this.getRandomX(0.4), this.getY() + 0.3, this.getRandomZ(0.4), 0, 0, 0);
            }
            if (this.random.nextInt(20) == 0) {
                this.level().addParticle(ParticleTypes.CRIMSON_SPORE, this.getRandomX(0.3), this.getY() + 0.25, this.getRandomZ(0.3), 0, 0, 0);
            }
            return;
        }
        if (pullTo != null) pull();
        if (++beatTimer >= (pullTo != null ? 6 : 16)) {                          // 심장 소리 (작게, 끌려갈 땐 빨라짐)
            beatTimer = 0;
            this.playSound(SoundEvents.WARDEN_HEARTBEAT, 0.35F, 1.5F + this.random.nextFloat() * 0.2F);
        }
        if (++scan >= 10) { scan = 0; gather(); }                                   // 4단계: 10틱마다 3칸 안 살점 수 검사
        if (!gathering && ++life > LIFETIME) {                                    // 말라 죽음
            this.hurt(this.damageSources().starve(), 100.0F);
        }
    }

    /** 자기 주변(3칸)에 살점이 5개 이상 → 그 무리의 한가운데로 함께 끌려 들어가기 시작 (번호가 가장 작은 살점이 지휘) */
    private void gather() {
        if (pullTo != null) return;
        List<FleshChunkEntity> near = this.level().getEntitiesOfClass(FleshChunkEntity.class, this.getBoundingBox().inflate(MERGE_RADIUS, 2.0, MERGE_RADIUS),
                e -> e.isAlive() && e.pullTo == null);
        if (near.size() < MERGE_COUNT) { gathering = false; return; }
        near.sort((a, b) -> Double.compare(a.distanceToSqr(this), b.distanceToSqr(this)));
        List<FleshChunkEntity> group = near.subList(0, MERGE_COUNT);           // 나를 포함한 가장 가까운 5개
        int minId = Integer.MAX_VALUE;
        for (FleshChunkEntity e : group) minId = Math.min(minId, e.getId());
        if (minId != this.getId()) return;
        Vec3 c = Vec3.ZERO;
        for (FleshChunkEntity e : group) c = c.add(e.position());
        c = c.scale(1.0 / group.size());
        for (FleshChunkEntity e : group) { e.pullTo = c; e.pullTicks = 0; e.gathering = true; e.life = 0; e.entityData.set(GATHER, true); e.leader = this; }
        this.group = new java.util.ArrayList<>(group);
        this.playSound(SoundEvents.WARDEN_HEARTBEAT, 1.0F, 1.2F);
    }

    private FleshChunkEntity leader;
    private List<FleshChunkEntity> group;

    /** 끌려 들어가기: 한가운데로 미끄러지며 가끔 꿈틀 튀어 오름. 다 모이면(또는 2초 뒤) 지휘하는 살점이 합체시킴 */
    private void pull() {
        pullTicks++;
        Vec3 d = pullTo.subtract(this.position()).multiply(1, 0, 1);
        double len = d.length();
        if (len > 0.05) {
            Vec3 v = d.scale(Math.min(0.09, len * 0.12) / len);
            double hop = (pullTicks % 10 == 0 && this.onGround()) ? 0.18 : this.getDeltaMovement().y;
            this.setDeltaMovement(v.x, hop, v.z);
            this.setYRot((float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90.0F);
        }
        if (leader == this && group != null && this.level() instanceof ServerLevel sl) {
            group.removeIf(e -> !e.isAlive());
            if (group.size() < MERGE_COUNT) {                                    // 누가 죽었으면 흩어짐
                for (FleshChunkEntity e : group) { e.pullTo = null; e.entityData.set(GATHER, false); }
                group = null; return;
            }
            boolean together = true;
            for (FleshChunkEntity e : group) if (e.position().distanceToSqr(pullTo) > 0.7 * 0.7) together = false;
            if (together || pullTicks >= PULL_TICKS) merge(sl, group, pullTo);
        } else if (leader != null && !leader.isAlive() && leader.group == null) {
            pullTo = null; this.entityData.set(GATHER, false);
        }
    }

    private void merge(ServerLevel sl, List<FleshChunkEntity> group, Vec3 c) {
        FleshAmalgamEntity big = ModEntities.FLESH_AMALGAM.get().create(sl);
        if (big == null) return;
        big.moveTo(c.x, c.y, c.z, this.random.nextFloat() * 360F, 0);
        big.finalizeSpawn(sl, sl.getCurrentDifficultyAt(big.blockPosition()), MobSpawnType.CONVERSION, null);
        for (FleshChunkEntity e : group) e.discard();
        sl.addFreshEntity(big);
        big.formFromChunks();
        sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.NETHER_WART_BLOCK.defaultBlockState()), c.x, c.y + 0.6, c.z, 60, 0.6, 0.5, 0.6, 0.15);
        sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SLIME_BLOCK.defaultBlockState()), c.x, c.y + 0.6, c.z, 30, 0.5, 0.4, 0.5, 0.1);
        sl.playSound(null, big.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, this.getSoundSource(), 2.0F, 0.6F);
        sl.playSound(null, big.blockPosition(), SoundEvents.SLIME_SQUISH, this.getSoundSource(), 2.0F, 0.4F);
    }

    /** 터지는 크리퍼에서 살점을 흩뿌림 */
    public static void scatter(ServerLevel sl, Vec3 at, int n) {
        for (int i = 0; i < n; i++) {
            FleshChunkEntity e = ModEntities.FLESH_CHUNK.get().create(sl);
            if (e == null) continue;
            e.moveTo(at.x, at.y + 0.4, at.z, sl.random.nextFloat() * 360F, 0);
            float a = sl.random.nextFloat() * Mth.TWO_PI;
            double v = 0.25 + sl.random.nextDouble() * 0.25;
            e.setDeltaMovement(Math.cos(a) * v, 0.35 + sl.random.nextDouble() * 0.2, Math.sin(a) * v);
            sl.addFreshEntity(e);
        }
    }

    /** 합쳐지는 중(0~1): 촉수를 뻗어 붙잡고, 심장이 빨리 뜀 */
    public float getAggroAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0.0F, 1.0F), gatherAO, gatherA); }

    @Override public boolean isAlliedTo(net.minecraft.world.entity.Entity other) { return InfectedHumanEntity.isInfected(other) || super.isAlliedTo(other); }
    @Override public boolean removeWhenFarAway(double d) { return false; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putInt("Life", life); }
    @Override
    public void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag); life = tag.getInt("Life"); }

    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.SLIME_SQUISH_SMALL; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.SLIME_DEATH_SMALL; }
    @Override protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState s) { this.playSound(SoundEvents.SLIME_SQUISH_SMALL, 0.15F, 1.2F); }
}
