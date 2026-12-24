package com.example.encroach.impact;

import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * 총알이 물 표면을 칠 때 쓰는 입자 종류 (택기어, 2026-12-23).
 * - water_splash_spray : 수면에서 솟았다 내려오는 가는 물줄기
 * - water_splash_drop  : 포물선으로 날아가 수면에 다시 떨어지는 물방울
 * - water_splash_ring  : 수면에 퍼지는 물결 고리
 * - water_splash_foam  : 맞은 자리 하얀 거품
 * 기존 등록부(ImpactParticleTypes)를 고치지 않으려고 RegisterEvent 로 따로 등록합니다.
 */
@EventBusSubscriber(modid = "encroach", bus = EventBusSubscriber.Bus.MOD)
public final class WaterSplashTypes {
    public static final SimpleParticleType SPRAY = new SimpleParticleType(true);
    public static final SimpleParticleType DROP = new SimpleParticleType(false);
    public static final SimpleParticleType RING = new SimpleParticleType(true);
    public static final SimpleParticleType FOAM = new SimpleParticleType(true);

    private WaterSplashTypes() {}

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(Registries.PARTICLE_TYPE, helper -> {
            helper.register(id("water_splash_spray"), SPRAY);
            helper.register(id("water_splash_drop"), DROP);
            helper.register(id("water_splash_ring"), RING);
            helper.register(id("water_splash_foam"), FOAM);
        });
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("encroach", path);
    }
}
