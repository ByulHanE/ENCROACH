package com.example.encroach.entity.infected;

import com.example.encroach.entity.ModEntities;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * 운반충: 배 밑에 알주머니를 매단 비행 기생체 (오리지널). 직접 싸우지 않고 구더기를 실어 나름.
 *  - 사냥감을 찾으면 머리 위 5~6칸 높이로 날아가 맴돌며, 알주머니에서 알구더기를 하나씩 떨어뜨림 (최대 3마리)
 *  - 다 떨어뜨리면 멀찍이 물러나 높이 떠서, 30초마다 알주머니 속에 구더기를 하나씩 다시 키움
 *  - 알주머니 크기 = 품고 있는 구더기 수. 죽으면 주머니가 터지며 남은 구더기가 쏟아짐
 */
public class BroodCarrierEntity extends FlyingInfected {
    private static final EntityDataAccessor<Integer> CARRY = SynchedEntityData.defineId(BroodCarrierEntity.class, EntityDataSerializers.INT);
    public static final int MAX_CARRY = 3;
    private static final int REGROW_TICKS = 600;
    private int regrow, dropCooldown;
    private float carryAnim = MAX_CARRY, carryAnimO = MAX_CARRY, dropAnim, dropAnimO;

    public BroodCarrierEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 18.0)
                .add(Attributes.ARMOR, 2.0)
                .add(Attributes.FLYING_SPEED, 0.55)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(CARRY, MAX_CARRY);
    }

    public int getCarry() { return this.entityData.get(CARRY); }
    public void setCarry(int n) { this.entityData.set(CARRY, Mth.clamp(n, 0, MAX_CARRY)); }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new BombGoal(this));
        this.goalSelector.addGoal(5, new WanderGoal(this, 0.8, 10, 3, 10, 30));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false, InfectedHumanEntity::isPrey));
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance diff, MobSpawnType reason, SpawnGroupData data) {
        setCarry(2 + this.random.nextInt(2));
        return super.finalizeSpawn(level, diff, reason, data);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            carryAnimO = carryAnim; dropAnimO = dropAnim;
            carryAnim += (getCarry() - carryAnim) * 0.1F;
            dropAnim *= 0.85F;
            if (this.random.nextInt(8) == 0) {                                   // 알주머니에서 떨어지는 체액
                this.level().addParticle(ParticleTypes.DRIPPING_HONEY, this.getRandomX(0.3), this.getY() + 0.15, this.getRandomZ(0.3), 0, 0, 0);
            }
            return;
        }
        if (dropCooldown > 0) dropCooldown--;
        if (getCarry() < MAX_CARRY && ++regrow >= REGROW_TICKS) {               // 알주머니 속에서 구더기가 다시 자람
            regrow = 0;
            setCarry(getCarry() + 1);
            this.playSound(SoundEvents.TURTLE_EGG_CRACK, 0.6F, 0.5F);
        }
    }

    public float getCarryAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0.0F, 1.0F), carryAnimO, carryAnim); }
    public float getDropAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0.0F, 1.0F), dropAnimO, dropAnim); }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 70) dropAnim = 1.0F;                                           // 구더기를 짜내는 순간 주머니가 쪼그라듦
        else super.handleEntityEvent(id);
    }

    /** 알주머니에서 구더기 한 마리를 떨어뜨림 */
    void dropMaggot(LivingEntity target) {
        if (!(this.level() instanceof ServerLevel sl) || getCarry() <= 0) return;
        BroodMaggotEntity m = spawnMaggot(sl, target);
        if (m == null) return;
        setCarry(getCarry() - 1);
        regrow = 0;
        dropCooldown = 50 + this.random.nextInt(30);
        sl.broadcastEntityEvent(this, (byte) 70);
        this.playSound(SoundEvents.SLIME_SQUISH, 1.0F, 0.6F);
        this.playSound(SoundEvents.TURTLE_EGG_HATCH, 0.7F, 0.7F);
        sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SLIME_BLOCK.defaultBlockState()), this.getX(), this.getY(), this.getZ(), 12, 0.2, 0.1, 0.2, 0.1);
    }

    private BroodMaggotEntity spawnMaggot(ServerLevel sl, LivingEntity target) {
        BroodMaggotEntity m = ModEntities.BROOD_MAGGOT.get().create(sl);
        if (m == null) return null;
        m.moveTo(this.getX(), this.getY() - 0.3, this.getZ(), this.random.nextFloat() * 360F, 0);
        m.finalizeSpawn(sl, sl.getCurrentDifficultyAt(m.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
        m.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, false, false));   // 떨어져 죽지 않게
        if (target != null) m.setTarget(target);
        sl.addFreshEntity(m);
        return m;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel sl) {                            // 주머니가 터지며 남은 구더기가 쏟아짐
            LivingEntity t = this.getTarget();
            for (int i = 0; i < getCarry(); i++) spawnMaggot(sl, t);
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SLIME_BLOCK.defaultBlockState()), this.getX(), this.getY() + 0.3, this.getZ(), 40, 0.4, 0.3, 0.4, 0.15);
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.NETHER_WART_BLOCK.defaultBlockState()), this.getX(), this.getY() + 0.3, this.getZ(), 25, 0.4, 0.3, 0.4, 0.12);
            this.playSound(SoundEvents.SLIME_DEATH, 1.2F, 0.6F);
            setCarry(0);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Carry", getCarry());
        tag.putInt("Regrow", regrow);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Carry")) setCarry(tag.getInt("Carry"));
        regrow = tag.getInt("Regrow");
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.BEE_LOOP_AGGRESSIVE; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.SLIME_SQUISH; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.SLIME_DEATH; }
    @Override public float getVoicePitch() { return 0.45F + this.random.nextFloat() * 0.1F; }
    @Override public int getAmbientSoundInterval() { return 60; }

    /** 머리 위를 맴돌며 폭격 / 다 떨어뜨리면 멀리 높이 물러나 있음 */
    static class BombGoal extends Goal {
        private final BroodCarrierEntity mob;
        private float orbit;
        private int repath;

        BombGoal(BroodCarrierEntity mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override public boolean canUse() { LivingEntity t = mob.getTarget(); return t != null && t.isAlive(); }
        @Override public boolean canContinueToUse() { return canUse(); }
        @Override public void start() { mob.setAggressive(true); orbit = mob.getRandom().nextFloat() * Mth.TWO_PI; repath = 0; }
        @Override public void stop() { mob.setAggressive(false); mob.getNavigation().stop(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }

        @Override
        public void tick() {
            LivingEntity t = mob.getTarget();
            if (t == null) return;
            mob.getLookControl().setLookAt(t, 20.0F, 40.0F);
            Vec3 goal;
            if (mob.getCarry() > 0) {
                orbit += 0.04F;
                goal = new Vec3(t.getX() + Mth.sin(orbit) * 2.0, t.getY() + 5.5, t.getZ() + Mth.cos(orbit) * 2.0);
            } else {                                                              // 빈 주머니: 멀찍이 높이 떠 있음
                Vec3 dir = mob.position().subtract(t.position()).multiply(1, 0, 1);
                dir = dir.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : dir.normalize();
                goal = t.position().add(dir.scale(12.0)).add(0, 7.0, 0);
            }
            // 천장이 낮으면(동굴) 닿는 높이까지만
            while (goal.y > t.getY() + 2.0 && !mob.level().isEmptyBlock(net.minecraft.core.BlockPos.containing(goal))) goal = goal.add(0, -1, 0);
            if (--repath <= 0) {
                repath = 8;
                if (!mob.getNavigation().moveTo(goal.x, goal.y, goal.z, 1.0)) {
                    mob.getNavigation().stop();
                    mob.getMoveControl().setWantedPosition(goal.x, goal.y, goal.z, 1.0);
                }
            }
            double hx = mob.getX() - t.getX(), hz = mob.getZ() - t.getZ(), dy = mob.getY() - t.getY();
            if (mob.getCarry() > 0 && mob.dropCooldown <= 0 && hx * hx + hz * hz < 9.0 && dy > 2.0 && dy < 11.0 && mob.hasLineOfSight(t)) {
                int nearby = mob.level().getEntitiesOfClass(BroodMaggotEntity.class, mob.getBoundingBox().inflate(16.0)).size();
                if (nearby < 10) mob.dropMaggot(t);
                else mob.dropCooldown = 40;
            }
        }
    }
}
