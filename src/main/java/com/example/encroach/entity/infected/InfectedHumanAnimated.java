// 잠식(Encroach) 감염 인간(infected_human) — 엔티티가 구현할 애니메이션 상태 묶음
// 엔티티 클래스(이름 미정)가 이 인터페이스를 구현하고, 아래 때에 각 상태를 start / stop 하면 모델이 알아서 재생함.
//  · idle   : 살아 있는 동안 항상 start (tickCount 기준)  — 걷기는 모델이 limbSwing 으로 직접 재생
//  · aggro  : 대상을 쫓는 동안(공격 태세) startIfStopped, 아니면 stop
//  · attack : 공격 시작 때 start(tickCount). 맞는 시점 = InfectedHumanAnimations.ATTACK_HIT_TICK(5틱). 공격 중(0.5초)엔 모델이 aggro 를 잠시 멈춤
//  · hurt   : 피해를 받았을 때 start(tickCount)
//  · death  : 죽었을 때 start(tickCount) — 마지막 자세 유지. 2.3초(46틱) 동작이라 엔티티가 바닐라 20틱보다 오래 남아 있어야 끝까지 보임(README)
package com.example.encroach.entity.infected;

import net.minecraft.world.entity.AnimationState;

public interface InfectedHumanAnimated {
    AnimationState idleAnimationState();
    AnimationState aggroAnimationState();
    AnimationState attackAnimationState();
    AnimationState hurtAnimationState();
    AnimationState deathAnimationState();
}
