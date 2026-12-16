package com.example.encroach.entity.infected.land;

import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** 감염 말 — 큰 네발 감염체(LandInfected). 모션 v3(공격20/타격12/사망56). */
public class InfectedHorseEntity extends LandInfected implements InfectedHorseAnimated {
    private final AnimationState idleState = new AnimationState(), aggroState = new AnimationState(),
            attackState = new AnimationState(), hurtState = new AnimationState(), deathState = new AnimationState();
    private boolean prevSwinging; private int prevHurtTime;

    public InfectedHorseEntity(EntityType<? extends Monster> type, Level level) { super(type, level); this.xpReward = 5; }

    @Override public AnimationState idleAnimationState() { return idleState; }
    @Override public AnimationState aggroAnimationState() { return aggroState; }
    @Override public AnimationState attackAnimationState() { return attackState; }
    @Override public AnimationState hurtAnimationState() { return hurtState; }
    @Override public AnimationState deathAnimationState() { return deathState; }

    @Override protected int deathTicks() { return 56; }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.idleState.startIfStopped(this.tickCount);
            if (this.isAggressive()) this.aggroState.startIfStopped(this.tickCount); else this.aggroState.stop();
            if (this.swinging && !this.prevSwinging) this.attackState.start(this.tickCount);
            this.prevSwinging = this.swinging;
            if (this.hurtTime > 0 && this.prevHurtTime == 0) this.hurtState.start(this.tickCount);
            this.prevHurtTime = this.hurtTime;
            if (this.deathTime == 1) this.deathState.start(this.tickCount);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 34.0).add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 6.0).add(Attributes.FOLLOW_RANGE, 24.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.3);
    }

    @Override protected double strikeStart() { return 1.9; }
    @Override protected int strikeWindup() { return 12; }
    @Override protected int strikeRecover() { return 8; }
    @Override protected int strikeCooldown() { return 26; }
    @Override protected void strikeImpact(LivingEntity t) { if (t != null && t.isAlive() && this.distanceTo(t) < strikeStart() + 0.7) this.doHurtTarget(t); }
}
