package com.example.encroach.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.neoforge.common.EffectCure;

import java.util.Set;

/**
 * 식중독 표시 효과 (세기 0~3 = 1~4단계). 실제 증상은 core.Contamination 이 1초마다 줌.
 * 우유·꿀병 등 어떤 것으로도 지워지지 않음 — 구급약·해독 주사로만.
 */
public class FoodPoisoningEffect extends MobEffect {
    public FoodPoisoningEffect() { super(MobEffectCategory.HARMFUL, 0x5E6B23); }

    @Override
    public void fillEffectCures(Set<EffectCure> cures, MobEffectInstance inst) { /* 치료 수단 없음 */ }
}
