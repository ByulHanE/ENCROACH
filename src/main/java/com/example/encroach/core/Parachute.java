package com.example.encroach.core;

import com.example.encroach.EncroachMod;
import com.example.encroach.effect.ModEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 넝마 낙하산 물리 — 전개 중(PARACHUTING 효과)이면 느긋하게 떨어지고(아래 속도를 FALL 로 제한),
 * 바라보는 수평 방향으로 서서히(과하지 않게) 조향한다. 낙하 피해는 없다. 땅·물·비행 상태가 되면 효과를 뗀다.
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID)
public final class Parachute {
    private Parachute() {}
    static final double FALL = -0.4, STEER = 0.28, BLEND = 0.08;

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post e) {
        Player p = e.getEntity();
        if (!p.hasEffect(ModEffects.PARACHUTING)) return;
        if (p.onGround() || p.isInWater() || p.isInLava() || p.getAbilities().flying || p.isFallFlying()) {
            if (!p.level().isClientSide) p.removeEffect(ModEffects.PARACHUTING);
            return;
        }
        Vec3 v = p.getDeltaMovement();
        double vy = Math.max(v.y, FALL);                                              // 느긋하게 — 이보다 빨리 안 떨어짐
        double tx = v.x, tz = v.z;
        Vec3 look = p.getLookAngle();
        double lh = Math.sqrt(look.x * look.x + look.z * look.z);
        if (lh > 1.0E-3) {                                                            // 바라보는 쪽으로 서서히 당김
            double dx = look.x / lh * STEER, dz = look.z / lh * STEER;
            tx = v.x + (dx - v.x) * BLEND;
            tz = v.z + (dz - v.z) * BLEND;
        }
        p.setDeltaMovement(tx, vy, tz);
        p.hasImpulse = true;
        p.resetFallDistance();
    }
}
