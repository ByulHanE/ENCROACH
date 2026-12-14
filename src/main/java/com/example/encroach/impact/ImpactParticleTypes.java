package com.example.encroach.impact;

import com.example.encroach.EncroachMod;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 피탄 효과 입자 종류 (요구 #245, Immersive Ballistic 1.4 의 입자 그림 · 규칙을 옮김).
 * 종류만 등록(그림 묶음 = assets/encroach/particles/ib_*.json) — 실제 입자는 클라(client.impact.ImpactParticles)가 직접 만듦.
 */
public final class ImpactParticleTypes {
    private ImpactParticleTypes() {}
    public static final DeferredRegister<ParticleType<?>> TYPES = DeferredRegister.create(Registries.PARTICLE_TYPE, EncroachMod.MOD_ID);
    public static final String[] NAMES = {"debris", "dirt_dust", "dust_cloud", "dust_snow", "explosion_smoke", "fabric", "flash_impact",
            "glass_shard", "leaf", "metal_spark", "sand_dust_cloud", "wood_log", "wood_planks"};
    public static final Map<String, DeferredHolder<ParticleType<?>, SimpleParticleType>> BY_NAME = new LinkedHashMap<>();
    static { for (String n : NAMES) BY_NAME.put(n, TYPES.register("ib_" + n, () -> new SimpleParticleType(false))); }
}
