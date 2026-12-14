package com.example.encroach.effect;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import org.joml.Vector3f;

/**
 * 그라프비트니르이 거는 오리지널 디버프 둘.
 *  가시털 박힘 (BRISTLED): 살에 박힌 털 — 이동 속도 −15%, 회복량 절반, 달리면 털이 파고들어 1초마다 피해 1
 *  산성 화상 (ACID_BURN): 산성 웅덩이 — 방어력 −4/단계, 1.5초마다 피해 1 (살이 녹는 연기)
 */
public class WormEffect extends MobEffect {
    public enum Kind { BRISTLED, ACID_BURN }
    private final Kind kind;

    public WormEffect(Kind kind, int color) { super(MobEffectCategory.HARMFUL, color); this.kind = kind; }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amp) { return kind == Kind.BRISTLED ? duration % 20 == 0 : duration % 30 == 0; }

    @Override
    public boolean applyEffectTick(LivingEntity e, int amp) {
        if (!(e.level() instanceof ServerLevel sl) || !e.isAlive()) return true;
        if (kind == Kind.BRISTLED) {
            if (e.isSprinting()) {
                e.hurt(e.damageSources().magic(), 1.0F);
                sl.sendParticles(new DustParticleOptions(new Vector3f(0.45F, 0.02F, 0.05F), 1.0F), e.getX(), e.getY() + e.getBbHeight() * 0.6, e.getZ(), 6, 0.25, 0.3, 0.25, 0);
            }
        } else {
            e.hurt(e.damageSources().magic(), 1.0F);
            sl.sendParticles(new DustParticleOptions(new Vector3f(0.55F, 0.7F, 0.1F), 1.1F), e.getX(), e.getY() + 0.3, e.getZ(), 8, 0.3, 0.2, 0.3, 0);
        }
        return true;
    }

    /** 가시털 박힘: 회복량 절반 */
    public static void init() {
        NeoForge.EVENT_BUS.addListener((LivingHealEvent ev) -> {
            if (ev.getEntity().hasEffect(ModEffects.BRISTLED)) ev.setAmount(ev.getAmount() * 0.5F);
        });
    }
}
