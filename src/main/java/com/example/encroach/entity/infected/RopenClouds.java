package com.example.encroach.entity.infected;

import com.example.encroach.RopenConfig;
import com.example.encroach.effect.MyceliumEffect;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/** 로펜 포자 구름: 반경 2.5칸 6초 — 1초마다 균사 침투 확률 25% · 실명 2초 (감염체에겐 무해) */
public final class RopenClouds {
    private record Cloud(ServerLevel level, Vec3 at, double radius, long end) {}
    private static final List<Cloud> CLOUDS = new ArrayList<>();
    private static final DustParticleOptions SPORE = new DustParticleOptions(new Vector3f(0.72F, 0.16F, 0.26F), 1.8F);

    public static void add(ServerLevel level, Vec3 at, double radius, int ticks) {
        if (ticks > 0 && radius > 0) CLOUDS.add(new Cloud(level, at, radius, level.getGameTime() + ticks));
    }

    public static void onServerTick(ServerTickEvent.Post e) {
        if (CLOUDS.isEmpty()) return;
        CLOUDS.removeIf(c -> {
            long now = c.level.getGameTime();
            if (now >= c.end || c.level.getServer() == null || !c.level.getServer().isRunning()) return true;
            double R = c.radius;
            if (now % 3 == 0) {
                c.level.sendParticles(SPORE, c.at.x, c.at.y + 0.6, c.at.z, 7, R * 0.45, 0.5, R * 0.45, 0);
                c.level.sendParticles(ParticleTypes.CRIMSON_SPORE, c.at.x, c.at.y + 0.8, c.at.z, 4, R * 0.4, 0.6, R * 0.4, 0.01);
            }
            if (now % 20 == 0)
                for (LivingEntity le : c.level.getEntitiesOfClass(LivingEntity.class, new AABB(c.at, c.at).inflate(R, R * 0.8, R),
                        x -> x.isAlive() && InfectedHumanEntity.isPrey(x) && x.position().distanceTo(c.at) <= R + x.getBbWidth() * 0.5)) {
                    if (c.level.random.nextDouble() < RopenConfig.CLOUD_INFECT.get()) MyceliumEffect.stack(le);
                    int b = RopenConfig.CLOUD_BLIND.get();
                    if (b > 0) le.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, b, 0));
                }
            return false;
        });
    }

    private RopenClouds() {}
}
