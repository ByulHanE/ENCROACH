package com.example.encroach.entity.infected.land;

import com.example.encroach.ContaminationConfig;
import com.example.encroach.core.Contamination;
import com.example.encroach.core.EncroachEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * 담즙 웅덩이 (담즙 짐꾼 공통 부속): 바닥에 고인 탁한 황록색 담즙. 반지름 1.5~3칸, 4~8초.
 *  - 위에 선 생물(감염체 제외): 구속 I + 메스꺼움
 *  - 2초마다 그 안의 플레이어 음식 오염 확률 (설정 puddleContaminateChance)
 *  - 땅에 떨어진 음식 아이템은 닿으면 바로 오염
 *  - 담즙 짐꾼 · 감염체에겐 무해. 보급원으로는 못 씀 (고름 웅덩이 블록만 보급원)
 */
public final class BilePuddles {
    private record Puddle(ServerLevel level, Vec3 at, double radius, long start, long end) {}
    private static final List<Puddle> PUDDLES = new ArrayList<>();
    private static final DustParticleOptions[] LIQ = {
            new DustParticleOptions(new Vector3f(0.243F, 0.278F, 0.086F), 1.6F),   // #3E4716
            new DustParticleOptions(new Vector3f(0.369F, 0.420F, 0.133F), 1.6F),   // #5E6B22
            new DustParticleOptions(new Vector3f(0.498F, 0.561F, 0.180F), 1.4F),   // #7F8F2E
            new DustParticleOptions(new Vector3f(0.624F, 0.682F, 0.290F), 1.1F)};  // #9FAE4A

    public static void add(ServerLevel level, Vec3 at, double radius, int ticks) {
        if (ticks <= 0 || radius <= 0) return;
        Vec3 g = ground(level, at);
        long now = level.getGameTime();
        PUDDLES.add(new Puddle(level, g, radius, now, now + ticks));
        level.sendParticles(ParticleTypes.ITEM_SLIME, g.x, g.y + 0.2, g.z, (int) (6 * radius), radius * 0.4, 0.05, radius * 0.4, 0.1);
    }

    /** 공기 중 지점 → 아래로 내려 바닥 높이 (최대 4칸) */
    private static Vec3 ground(ServerLevel level, Vec3 at) {
        BlockPos p = BlockPos.containing(at);
        for (int i = 0; i < 5; i++) {
            if (!level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty()) return new Vec3(at.x, p.getY() + 0.02, at.z);
            p = p.below();
        }
        return at;
    }

    public static void onServerTick(ServerTickEvent.Post e) {
        if (PUDDLES.isEmpty()) return;
        PUDDLES.removeIf(c -> {
            long now = c.level.getGameTime();
            if (now >= c.end || c.level.getServer() == null || !c.level.getServer().isRunning()) return true;
            double R = c.radius;
            var rnd = c.level.getRandom();
            if (now % 2 == 0) {                                                  // 바닥에 퍼진 담즙: 원 안에 납작하게 + 가끔 기포
                int n = (int) Math.max(3, R * R * 2.5);
                for (int i = 0; i < n; i++) {
                    double a = rnd.nextDouble() * Math.PI * 2, r = Math.sqrt(rnd.nextDouble()) * R;
                    c.level.sendParticles(LIQ[rnd.nextInt(3)], c.at.x + Math.cos(a) * r, c.at.y + 0.05, c.at.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
                }
                if (rnd.nextInt(4) == 0) {
                    double a = rnd.nextDouble() * Math.PI * 2, r = Math.sqrt(rnd.nextDouble()) * R * 0.8;
                    c.level.sendParticles(LIQ[3], c.at.x + Math.cos(a) * r, c.at.y + 0.15, c.at.z + Math.sin(a) * r, 2, 0.05, 0.05, 0.05, 0);
                }
            }
            AABB box = new AABB(c.at, c.at).inflate(R, 0.0, R).expandTowards(0, 1.2, 0).move(0, -0.3, 0);
            long age = now - c.start;
            if (age % 10 == 0)
                for (LivingEntity le : c.level.getEntitiesOfClass(LivingEntity.class, box, x -> x.isAlive() && !EncroachEvents.isInfected(x) && x.onGround() && flat(x.position(), c.at) <= R)) {
                    le.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 0));
                    le.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80, 0));
                    if (le instanceof ServerPlayer p && age % 40 == 20) Contamination.onContaminatingHit(p, rnd, ContaminationConfig.PUDDLE_CHANCE.get());
                }
            if (age % 5 == 0)
                for (ItemEntity it : c.level.getEntitiesOfClass(ItemEntity.class, box, x -> flat(x.position(), c.at) <= R))
                    Contamination.contaminateItem(it);
            return false;
        });
    }
    private static double flat(Vec3 a, Vec3 b) { double dx = a.x - b.x, dz = a.z - b.z; return Math.sqrt(dx * dx + dz * dz); }

    private BilePuddles() {}
}
