// 잠식(Encroach) 지휘체 — 엔티티가 구현할 애니메이션 상태 묶음
// 엔티티 클래스가 이 인터페이스를 구현하고, 아래 때에 각 상태를 start / stop 하면 모델이 알아서 재생함.
//  · idle   : 살아 있는 동안 항상 startIfStopped(tickCount)  — 걷기는 모델이 limbSwing 으로 직접 재생(aggro 중엔 흥분 걷기)
//  · aggro  : 대상을 쫓는 동안 startIfStopped, 아니면 stop
//  · attack : 공격 시작 때 start(tickCount). 맞는 시점 = 시작 후 10틱. 공격 중(16틱)엔 모델이 aggro 를 잠시 멈춤
//  · roar   : 포효(주변 감염체 부르기) 시작 때 start(tickCount). 부르는 시점(효과 · 소리) = 시작 후 12틱, 길이 44틱. 포효 중엔 aggro · 걷기를 멈춤
//  · hurt   : 피해를 받았을 때 start(tickCount)
//  · death  : 죽었을 때 start(tickCount) — 마지막 자세 유지. 60틱 동작이라 엔티티가 바닐라 20틱보다 오래 남아 있어야 끝까지 보임
package com.example.encroach.client.model;

import net.minecraft.world.entity.AnimationState;

public interface CommanderAnimated {
    AnimationState idleAnimationState();
    AnimationState aggroAnimationState();
    AnimationState attackAnimationState();
    AnimationState roarAnimationState();
    AnimationState hurtAnimationState();
    AnimationState deathAnimationState();
}
