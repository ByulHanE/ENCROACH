package com.example.encroach.effect;

import com.example.encroach.EncroachConfig;
import com.example.encroach.EncroachMod;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.common.EffectCure;

import java.util.Set;

/**
 * 균사 침투. 단계(0부터)가 오를수록 느려진다.
 * 우유로는 낫지 않는다(치료 목록을 비워 둠). 해독제만 단계를 낮춘다.
 */
public class MyceliumEffect extends MobEffect {
    public MyceliumEffect() {
        super(MobEffectCategory.HARMFUL, 0x6B7A4A);
        // 실제 감속량은 단계마다 config 값으로 다시 계산하므로 여기선 비율 1 단위만 등록
        addAttributeModifier(Attributes.MOVEMENT_SPEED, EncroachMod.id("mycelium_slow"),
                -0.05, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    @Override
    public void fillEffectCures(Set<EffectCure> cures, MobEffectInstance instance) {
        // 비워 둠: 우유, 토템 등으로 지워지지 않음
    }

    /** 감염체에게 맞았을 때 호출: 효과가 없으면 0단계로 붙이고, 있으면 한 단계 올린다. */
    public static void stack(LivingEntity target) {
        if (target.hasEffect(ModEffects.INOCULATED)) return;                 // 접종 중엔 감염되지 않음
        if (com.example.encroach.skill.Skills.blocksInfection(target)) return;     // 감염학: 레벨이 높을수록 막아냄 (못 막으면 경험치)
        Holder<MobEffect> eff = ModEffects.MYCELIUM;
        MobEffectInstance cur = target.getEffect(eff);
        int max = EncroachConfig.INFECTION_MAX_LEVEL.get();
        int level = cur == null ? 0 : Math.min(max, cur.getAmplifier() + 1);
        int ticks = EncroachConfig.INFECTION_HIT_TICKS.get();
        if (cur != null) ticks = Math.max(ticks, cur.getDuration());
        target.addEffect(new MobEffectInstance(eff, ticks, level, false, true, true));
    }

    /** 숨으로 들이마시는 포자 (포자 꽃 · 포자 비 · 포자 터짐 · 감염 크리퍼 포자) — 필터 남은 방독면을 쓰면 막고 필터가 닳음 (12/11) */
    public static void inhale(LivingEntity target, int stacks) {
        if (stacks <= 0) return;
        if (com.example.encroach.item.GasMaskItem.protects(target)) { com.example.encroach.item.GasMaskItem.spend(target, com.example.encroach.item.GasMaskItem.COST_STACK * stacks); return; }
        for (int i = 0; i < stacks; i++) stack(target);
    }

    /** 이 생물이 지금 죽으면 되살아날 만큼 감염됐는가. */
    public static boolean isTerminal(LivingEntity e) {
        MobEffectInstance cur = e.getEffect(ModEffects.MYCELIUM);
        return cur != null && cur.getAmplifier() >= EncroachConfig.INFECTION_MAX_LEVEL.get();
    }
}
