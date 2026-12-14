package com.example.encroach.entity.infected;

import com.example.encroach.core.EncroachEvents;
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

/** 부패 가스 구름: 감염체가 아닌 생물에게만 메스꺼움 (감염체에겐 무해). 물속에선 기포, 물 밖에선 녹색 연기 */
public final class GasClouds {
    private record Cloud(ServerLevel level, Vec3 at, double radius, long end, int nausea) {}
    private static final List<Cloud> CLOUDS = new ArrayList<>();
    private static final DustParticleOptions GAS = new DustParticleOptions(new Vector3f(0.62F, 0.68F, 0.29F), 1.8F);

    public static void add(ServerLevel level, Vec3 at, double radius, int ticks, int nausea) {
        if (ticks <= 0 || radius <= 0) return;
        CLOUDS.add(new Cloud(level, at, radius, level.getGameTime() + ticks, nausea));
    }

    public static void onServerTick(ServerTickEvent.Post e) {
        if (CLOUDS.isEmpty()) return;
        CLOUDS.removeIf(c -> {
            long now = c.level.getGameTime();
            if (now >= c.end || c.level.getServer() == null || !c.level.getServer().isRunning()) return true;
            double R = c.radius;
            boolean water = c.level.getFluidState(net.minecraft.core.BlockPos.containing(c.at)).is(net.minecraft.tags.FluidTags.WATER);
            if (now % 3 == 0) {
                c.level.sendParticles(GAS, c.at.x, c.at.y + 0.5, c.at.z, 6, R * 0.45, 0.4, R * 0.45, 0);
                if (water) c.level.sendParticles(ParticleTypes.BUBBLE, c.at.x, c.at.y + 0.3, c.at.z, 4, R * 0.4, 0.3, R * 0.4, 0.05);
            }
            if (now % 10 == 0 && c.nausea > 0)
                for (LivingEntity le : c.level.getEntitiesOfClass(LivingEntity.class, new AABB(c.at, c.at).inflate(R, R * 0.8, R),
                        x -> x.isAlive() && !EncroachEvents.isInfected(x) && x.position().distanceTo(c.at) <= R + x.getBbWidth() * 0.5))
                    le.addEffect(new MobEffectInstance(MobEffects.CONFUSION, c.nausea, 0));
            return false;
        });
    }

    private GasClouds() {}
}
