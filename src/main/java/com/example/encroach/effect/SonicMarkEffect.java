package com.example.encroach.effect;

import com.example.encroach.entity.infected.InfectedHumanEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * 음파 표식: 비명자의 집중 음파에 맞으면 붙음 (15초).
 *  - 표식이 붙은 대상: 조금 느려짐(구속 I). 발광은 걸리지 않음 (붉은 효과 입자만 남)
 *  - 48칸 안의 감염체·변이체: 표식 대상을 끝까지 추적 (멀리 있어도 그쪽으로 달려옴) + 신속 I · 힘 I · 점프 강화 I
 */
public class SonicMarkEffect extends MobEffect {
    public static final double TRACK_RANGE = 48.0;

    public SonicMarkEffect() {
        super(MobEffectCategory.HARMFUL, 0xC0141E);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) { return duration % 10 == 0; }

    @Override
    public boolean applyEffectTick(LivingEntity marked, int amplifier) {
        if (!(marked.level() instanceof ServerLevel sl) || !marked.isAlive()) return true;
        for (Mob m : sl.getEntitiesOfClass(Mob.class, marked.getBoundingBox().inflate(TRACK_RANGE),
                e -> e.isAlive() && InfectedHumanEntity.isInfected(e))) {
            m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 30, 0, false, true));
            m.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 30, 0, false, true));
            m.addEffect(new MobEffectInstance(MobEffects.JUMP, 30, 0, false, true));
            if (m.getTarget() != marked) {
                double follow = m.getAttributeValue(Attributes.FOLLOW_RANGE);
                if (m.distanceToSqr(marked) < follow * follow) m.setTarget(marked);
            }
            if (m.getTarget() != marked || m.distanceToSqr(marked) > 24 * 24) {         // 멀리 있는 녀석은 표식 쪽으로 계속 달려옴
                m.getNavigation().moveTo(marked.getX(), marked.getY(), marked.getZ(), 1.3);
            }
        }
        return true;
    }

    /** 집중 음파에 맞은 대상에게 표식 + 디버프 */
    public static void mark(LivingEntity target, int ticks) {
        target.addEffect(new MobEffectInstance(ModEffects.SONIC_MARK, ticks, 0, false, true, true));
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 0, false, true));
    }
}
