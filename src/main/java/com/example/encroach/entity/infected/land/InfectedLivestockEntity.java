package com.example.encroach.entity.infected.land;

import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * [예정 — 프롬프트 · 모델 미제작] 감염 양 · 소 · 돼지 · 닭 (infected_sheep / infected_cow / infected_pig / infected_chicken).
 * 2-4 H '가축 감염 재탄생' 이 이 몹으로 되살림. 몹별 수치 · 공격 · 모델은 그 몹 작업 때 정함 —
 * 지금은 자리만: 임시 큐브 모델 · 빈 텍스처, 기본 물기(LandInfected 공통 공격 동작) 하나.
 */
public class InfectedLivestockEntity extends LandInfected implements InfectedCowAnimated, InfectedSheepAnimated, InfectedHogAnimated {
    // 감염 소 · 양 · 돼지 공용 애니메이션 상태 (세 인터페이스 메서드명이 같아 한 벌로 모두 충족)
    private final AnimationState idleState = new AnimationState();
    private final AnimationState aggroState = new AnimationState();
    private final AnimationState attackState = new AnimationState();
    private final AnimationState hurtState = new AnimationState();
    private final AnimationState deathState = new AnimationState();
    private boolean prevSwinging;   // 공격 휘두름 시작 감지용
    private int prevHurtTime;       // 피격 시작 감지용

    public InfectedLivestockEntity(EntityType<? extends Monster> type, Level level) { super(type, level); this.xpReward = 3; }

    @Override public AnimationState idleAnimationState() { return idleState; }
    @Override public AnimationState aggroAnimationState() { return aggroState; }
    @Override public AnimationState attackAnimationState() { return attackState; }
    @Override public AnimationState hurtAnimationState() { return hurtState; }
    @Override public AnimationState deathAnimationState() { return deathState; }

    // 사망 애니메이션(2.2초) 재생 동안 몸이 남도록 — 모델이 직접 쓰러짐
    @Override protected int deathTicks() { return 52; }   // 사망 애니 최장(소 52틱)에 맞춤 — 양·돼지는 마지막 자세 유지

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            // 살아 있는 동안 기본(idle) · 쫓을 때 공격 태세(aggro)
            this.idleState.startIfStopped(this.tickCount);
            if (this.isAggressive()) this.aggroState.startIfStopped(this.tickCount);
            else this.aggroState.stop();
            // 휘두르기 시작 틱에 공격 애니메이션
            if (this.swinging && !this.prevSwinging) this.attackState.start(this.tickCount);
            this.prevSwinging = this.swinging;
            // 피격 시작 틱에 피격 애니메이션
            if (this.hurtTime > 0 && this.prevHurtTime == 0) this.hurtState.start(this.tickCount);
            this.prevHurtTime = this.hurtTime;
            // 죽는 순간 사망 애니메이션
            if (this.deathTime == 1) this.deathState.start(this.tickCount);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 12.0).add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 3.0).add(Attributes.FOLLOW_RANGE, 20.0);
    }

    @Override protected double strikeStart() { return 1.6; }
    @Override protected int strikeWindup() { return 8; }
    @Override protected int strikeRecover() { return 8; }
    @Override protected int strikeCooldown() { return 24; }
    @Override protected void strikeImpact(LivingEntity t) { if (t != null && t.isAlive() && this.distanceTo(t) < strikeStart() + 0.6) this.doHurtTarget(t); }
}
