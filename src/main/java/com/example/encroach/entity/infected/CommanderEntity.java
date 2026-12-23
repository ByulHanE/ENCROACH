package com.example.encroach.entity.infected;

import com.example.encroach.ai.EncroachAi;
import com.example.encroach.client.model.CommanderAnimated;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** 지휘체 — 보스급 감염체. 느리고 단단하며, 포효로 주변 감염체를 불러 자기 표적에 몰아붙인다. 내려찍기 근접 공격. */
public class CommanderEntity extends Monster implements CommanderAnimated {
    private static final EntityDataAccessor<Integer> ROAR = SynchedEntityData.defineId(CommanderEntity.class, EntityDataSerializers.INT);
    public static final int ROAR_LEN = 44, ROAR_CALL = 12;   // 전달 상수와 동일

    private final AnimationState idleState = new AnimationState(), aggroState = new AnimationState(),
            attackState = new AnimationState(), roarState = new AnimationState(),
            hurtState = new AnimationState(), deathState = new AnimationState();
    private boolean prevSwinging; private int prevHurtTime, prevRoar;
    private int roarCd;

    public CommanderEntity(EntityType<? extends Monster> type, Level level) { super(type, level); this.xpReward = 50; }

    @Override protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(ROAR, 0); }
    public int getRoar() { return this.entityData.get(ROAR); }
    private void setRoar(int v) { this.entityData.set(ROAR, v); }

    @Override public AnimationState idleAnimationState() { return idleState; }
    @Override public AnimationState aggroAnimationState() { return aggroState; }
    @Override public AnimationState attackAnimationState() { return attackState; }
    @Override public AnimationState roarAnimationState() { return roarState; }
    @Override public AnimationState hurtAnimationState() { return hurtState; }
    @Override public AnimationState deathAnimationState() { return deathState; }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 220.0).add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.ATTACK_DAMAGE, 12.0).add(Attributes.ATTACK_KNOCKBACK, 1.0)
                .add(Attributes.ARMOR, 8.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.9).add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.roarCd > 0) this.roarCd--;
        int r = getRoar();
        if (r > 0) {
            this.getNavigation().stop();                      // 포효 중엔 제자리
            if (r == ROAR_LEN - ROAR_CALL) doRoarCall();      // 시작 후 12틱 = 부름 시점
            setRoar(r - 1);
        } else if (this.roarCd <= 0 && this.getTarget() != null && this.getTarget().isAlive()
                && this.distanceTo(this.getTarget()) < 18.0 && this.random.nextInt(60) == 0) {
            setRoar(ROAR_LEN);
            this.roarCd = 300;                                // 15초
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 3.0F, 0.7F);
        }
    }

    /** 포효 부름: 주변 감염체에 신속·힘을 걸고 내 표적으로 몰아붙인다. */
    private void doRoarCall() {
        if (!(this.level() instanceof ServerLevel sl)) return;
        LivingEntity tgt = this.getTarget();
        for (Monster m : sl.getEntitiesOfClass(Monster.class, this.getBoundingBox().inflate(20.0), x -> x != this && EncroachAi.peek(x) != null)) {
            m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 1, false, false, true));
            m.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 0, false, false, true));
            if (tgt != null) EncroachAi.forceTarget(m, tgt);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.idleState.startIfStopped(this.tickCount);
            if (this.isAggressive()) this.aggroState.startIfStopped(this.tickCount); else this.aggroState.stop();
            if (this.swinging && !this.prevSwinging) this.attackState.start(this.tickCount);
            this.prevSwinging = this.swinging;
            int r = getRoar();
            if (r > 0 && this.prevRoar == 0) this.roarState.start(this.tickCount);
            this.prevRoar = r;
            if (this.hurtTime > 0 && this.prevHurtTime == 0) this.hurtState.start(this.tickCount);
            this.prevHurtTime = this.hurtTime;
            if (this.deathTime == 1) this.deathState.start(this.tickCount);
        }
    }

    @Override
    protected void tickDeath() {
        this.deathTime++;
        if (this.deathTime >= 60 && !this.level().isClientSide() && !this.isRemoved()) {
            this.remove(RemovalReason.KILLED);
            this.level().broadcastEntityEvent(this, (byte) 60);
        }
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.RAVAGER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource s) { return SoundEvents.RAVAGER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.RAVAGER_DEATH; }
    @Override protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState st) {
        this.playSound(SoundEvents.RAVAGER_STEP, 0.5F, 0.8F);
    }
}
