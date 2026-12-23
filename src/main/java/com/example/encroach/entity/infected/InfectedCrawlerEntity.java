package com.example.encroach.entity.infected;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/** 기는 감염체: 하반신이 뜯겨 나가 바닥을 기어 옴. 감염 인간 걷기 속도의 약 45%. 낮아서 반 블록 틈으로도 지나감. */
public class InfectedCrawlerEntity extends InfectedHumanEntity {
    public InfectedCrawlerEntity(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return InfectedHumanEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 16.0)
                .add(Attributes.MOVEMENT_SPEED, 0.11)    // 감염 인간(0.25)의 약 45%
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.ARMOR, 0.0);
    }

    /**
     * 실제 이동도 팔로 끌어당길 때만 앞으로 밀려감: 모델의 기어가는 주기(age*0.11)에 맞춰 속도가 오르내림.
     */
    // ---------------------------------------------------------------- 2단계 AI 상세
    /** 발목 물기: 시작 1.2칸, 판정 높이 내 발 아래 0.5 ~ 위 0.8 (대상이 웅크려도 그대로) */
    @Override protected double meleeStart() { return com.example.encroach.AiConfig.C_START.get(); }
    @Override
    public boolean isWithinMeleeAttackRange(net.minecraft.world.entity.LivingEntity t) {
        if (!com.example.encroach.AiConfig.ENABLED.get()) return super.isWithinMeleeAttackRange(t);
        double dx = t.getX() - this.getX(), dz = t.getZ() - this.getZ();
        double reach = meleeStart() + t.getBbWidth() * 0.5;
        double lo = this.getY() - com.example.encroach.AiConfig.C_BELOW.get(), hi = this.getY() + com.example.encroach.AiConfig.C_ABOVE.get();
        return dx * dx + dz * dz <= reach * reach && t.getY() <= hi && t.getY() + t.getBbHeight() >= lo;
    }

    /** 매복: 대상이 없으면 30% 확률로 시체처럼 엎드려 꼼짝 않음 — 6칸 안 발소리 · 맞음 · 대상이 생기면 깸 */
    private boolean ambush;
    private int restTicks;
    public boolean ambushing() { return ambush; }
    public void wake() { if (ambush) { ambush = false; restTicks = 0; } }

    @Override
    public void aiStep() {
        if (!this.level().isClientSide && com.example.encroach.AiConfig.ENABLED.get()) {
            if (this.getTarget() != null || this.hurtTime > 0) wake();
            else if (!ambush && !this.getNavigation().isInProgress() && ++restTicks >= 100) {
                restTicks = 0;
                if (this.random.nextDouble() < com.example.encroach.AiConfig.C_AMBUSH.get()) ambush = true;
            }
            if (ambush) { this.getNavigation().stop(); this.setDeltaMovement(0, this.getDeltaMovement().y, 0); this.xxa = 0; this.zza = 0; }
        }
        super.aiStep();
    }

    @Override
    public float getSpeed() {
        float s = net.minecraft.util.Mth.sin(this.tickCount * 0.11F);
        return super.getSpeed() * (0.25F + 1.5F * s * s);
    }

}
