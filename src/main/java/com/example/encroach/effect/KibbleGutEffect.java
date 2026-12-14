package com.example.encroach.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/** 개밥 체기: 이동 −15%, 달리기 불가, 3초마다 헛구역질(0.4초 멈춤 · 화면 흔들림 · 소리 — client.MobClient) */
public class KibbleGutEffect extends MobEffect {
    public KibbleGutEffect() { super(MobEffectCategory.HARMFUL, 0x8A6A3A); }
    @Override public boolean shouldApplyEffectTickThisTick(int dur, int amp) { return true; }
    @Override public boolean applyEffectTick(LivingEntity e, int amp) { if (e.isSprinting()) e.setSprinting(false); return true; }
}
