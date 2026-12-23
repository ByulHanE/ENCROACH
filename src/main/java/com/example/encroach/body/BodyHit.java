package com.example.encroach.body;

import com.example.encroach.BodyConfig;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 맞은 자리 → 부위. 총알 · 화살 = 맞은 순간 투사체 위치, 근접 = 공격자 시선이 히트박스에 닿는 점(못 닿으면 공격자 눈높이 + 흔들림),
 * 낙하 = 두 다리, 폭발 · 불 · 독 등 위치 없는 피해 = 나눔(null). 높이 비율로 머리 · 흉부 · 복부 · 다리, 몸통 높이에서 옆으로 벗어나면 팔.
 */
public final class BodyHit {
    private BodyHit() {}

    public static Body.Kind kind(DamageSource src) {
        if (src.is(DamageTypeTags.IS_FALL)) return Body.Kind.FALL;
        if (src.is(DamageTypeTags.IS_EXPLOSION)) return Body.Kind.BLAST;
        Entity direct = src.getDirectEntity();
        if (src.is(DamageTypeTags.IS_PROJECTILE) || direct != null && !(direct instanceof LivingEntity)) return Body.Kind.BULLET;
        if (direct instanceof LivingEntity) return Body.Kind.MELEE;
        return Body.Kind.ENV;
    }

    /** 맞은 부위 (null = 나눔) */
    public static BodyPart part(LivingEntity e, DamageSource src, Body.Kind k) {
        Entity direct = src.getDirectEntity();
        if (k == Body.Kind.BULLET && direct != null) return zone(e, direct.position().add(direct.getDeltaMovement().scale(0.5)));
        if (k == Body.Kind.MELEE && direct instanceof LivingEntity att) {
            AABB bb = e.getBoundingBox();
            Vec3 eye = att.getEyePosition();
            Vec3 p = bb.inflate(0.15).clip(eye, eye.add(att.getLookAngle().scale(8))).orElse(null);
            double h = bb.getYsize();
            if (p == null) p = new Vec3(e.getX(), Mth.clamp(eye.y - 0.25, bb.minY + 0.05, bb.maxY - 0.05), e.getZ());
            double j = (e.getRandom().nextDouble() * 2 - 1) * BodyConfig.MELEE_JITTER.get() * h;
            return zone(e, new Vec3(p.x, Mth.clamp(p.y + j, bb.minY + 0.01, bb.maxY - 0.01), p.z));
        }
        return null;
    }

    /** 히트박스 안 한 점 → 부위 */
    public static BodyPart zone(LivingEntity e, Vec3 p) {
        AABB bb = e.getBoundingBox();
        double h = Mth.clamp((p.y - bb.minY) / Math.max(0.1, bb.getYsize()), 0, 1);
        if (h >= BodyConfig.Z_HEAD.get()) return BodyPart.HEAD;
        float yr = e.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 right = new Vec3(-Mth.cos(yr), 0, -Mth.sin(yr));
        double lat = (p.x - e.getX()) * right.x + (p.z - e.getZ()) * right.z;
        lat /= Math.max(0.05, e.getBbWidth() * 0.5);
        if (h >= BodyConfig.Z_STOMACH.get()) {
            if (Math.abs(lat) >= BodyConfig.Z_ARM.get()) return lat > 0 ? BodyPart.RIGHT_ARM : BodyPart.LEFT_ARM;
            return h >= BodyConfig.Z_THORAX.get() ? BodyPart.THORAX : BodyPart.STOMACH;
        }
        return lat > 0 ? BodyPart.RIGHT_LEG : BodyPart.LEFT_LEG;
    }
}
