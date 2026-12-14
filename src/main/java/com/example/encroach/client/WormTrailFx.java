package com.example.encroach.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ParticleOptions;

/**
 * 클라이언트 전용: 속도를 정확히 정한 입자 (바닐라 addParticle 은 속도를 무작위로 바꿔 버림).
 * 그라프비트니르가 기어갈 때 흙이 몸이 실제로 움직이는 속도 그대로 함께 흘러가게 할 때 씀.
 */
public final class WormTrailFx {
    private WormTrailFx() {}

    public static void spawn(ParticleOptions o, double x, double y, double z, double vx, double vy, double vz, int life) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.particleEngine == null) return;
        Particle p = mc.particleEngine.createParticle(o, x, y, z, vx, vy, vz);
        if (p == null) return;
        p.setParticleSpeed(vx, vy, vz);
        if (life > 0) p.setLifetime(life);
    }
}
