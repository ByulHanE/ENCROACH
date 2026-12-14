package com.example.encroach.ai;

import com.example.encroach.AiConfig;
import com.example.encroach.EncroachMod;
import com.example.encroach.entity.infected.InfectedHumanEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Q-023 손빛 — 사람(플레이어 · NPC)이 손에 든 빛도 '빛'으로 침 (나흐체러 등 빛을 피하는 몹용).
 *  ① 횃불 · 랜턴 등 빛나는 아이템: 든 사람 둘레 3칸을 빛 10
 *  ② 손전등 (TaCZ 총의 레이저 · 전술등 칸 부착물, 또는 설정 flashlight_items): 바라보는 정면 6칸 · ±20° 원뿔을 빛 10
 * 모든 수치: encroach-ai.toml [nachzehrer]
 */
public final class HandLight {
    private HandLight() {}

    public static boolean glowing(ItemStack s) { return EncroachAi.glows(s); }
    public static boolean flashlight(ItemStack s) {
        if (s.isEmpty()) return false;
        String id = BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
        for (String x : AiConfig.NZ_TORCH_ITEMS.get()) if (x.equals(id)) return true;
        return EncroachMod.TACZ && com.example.encroach.compat.TaczCompat.hasTacticalLight(s);
    }
    /** 이 사람이 지금 손빛을 내는가 (빛나는 아이템 또는 손전등을 듦) */
    public static boolean emits(LivingEntity e) {
        return glowing(e.getMainHandItem()) || glowing(e.getOffhandItem()) || flashlight(e.getMainHandItem()) || flashlight(e.getOffhandItem());
    }
    private static boolean source(LivingEntity e) {
        if (!e.isAlive() || !InfectedHumanEntity.isPrey(e)) return false;
        if (e instanceof Player p && p.isSpectator()) return false;
        return emits(e);
    }

    /** p 자리의 손빛 밝기 (없으면 0) */
    public static int at(Level l, Vec3 p) {
        if (!AiConfig.NZ_HAND.get()) return 0;
        double R = Math.max(AiConfig.NZ_HAND_RADIUS.get(), AiConfig.NZ_TORCH_RANGE.get()) + 1;
        int lv = AiConfig.NZ_HAND_LEVEL.get();
        for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(R), HandLight::source)) {
            if (lit(e, p)) return lv;
        }
        return 0;
    }
    /** e 가 든 빛이 p 를 비추는가 */
    public static boolean lit(LivingEntity e, Vec3 p) {
        double hr = AiConfig.NZ_HAND_RADIUS.get();
        if ((glowing(e.getMainHandItem()) || glowing(e.getOffhandItem())) && e.position().add(0, e.getBbHeight() * 0.5, 0).distanceToSqr(p) <= hr * hr) return true;
        if (flashlight(e.getMainHandItem()) || flashlight(e.getOffhandItem())) {
            Vec3 eye = e.getEyePosition(), to = p.subtract(eye);
            double d = to.length(), range = AiConfig.NZ_TORCH_RANGE.get();
            if (d <= range && d > 1e-3) {
                double cos = to.scale(1 / d).dot(e.getViewVector(1.0F));
                if (cos >= Math.cos(Math.toRadians(AiConfig.NZ_TORCH_CONE.get()))) return true;
            }
            if (d <= 1.0) return true;
        }
        return false;
    }
    /** 이 몹 몸(발 · 가운데 · 머리)이 손빛에 비춰지는지 — 비추는 사람 */
    public static LivingEntity litBy(LivingEntity m) {
        if (!AiConfig.NZ_HAND.get()) return null;
        double R = Math.max(AiConfig.NZ_HAND_RADIUS.get(), AiConfig.NZ_TORCH_RANGE.get()) + 2;
        Vec3[] pts = { m.position(), m.position().add(0, m.getBbHeight() * 0.5, 0), m.position().add(0, m.getBbHeight(), 0) };
        for (LivingEntity e : m.level().getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(R), HandLight::source))
            for (Vec3 p : pts) if (lit(e, p)) return e;
        return null;
    }
}
