package com.example.encroach.entity.infected.land;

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
public class InfectedLivestockEntity extends LandInfected {
    public InfectedLivestockEntity(EntityType<? extends Monster> type, Level level) { super(type, level); this.xpReward = 3; }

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
