package com.example.encroach.entity.blackdivision;

import com.encroach.tacgear.entity.CsGasCloud;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 블랙 디비전 시야 — 원문 "연막 너머는 인식 못 함": 눈 → 대상 머리 · 몸 사이에 CS 연기(TacGear CsGasCloud)가 있으면 못 봄.
 * 피킹(린) 판정: 대상 쪽 앞 칸이 막혀 있고 좌우 중 한쪽만 열려 있으면 열린 쪽으로 기욺(사용자 규칙).
 */
public final class BdVision {
    private BdVision() {}

    public static boolean canSee(Mob mob, Entity target) {
        if (target == null || !target.isAlive()) return false;
        if (target instanceof BlackDivisionNpc n && n.isCorpse()) return false;
        Vec3 eye = mob.getEyePosition();
        return (clear(mob, eye, target.getEyePosition()) || clear(mob, eye, target.position().add(0, target.getBbHeight() * 0.5, 0)));
    }

    /** 블록 · 연기 없이 a → b 가 뚫려 있는가 */
    public static boolean clear(Mob mob, Vec3 a, Vec3 b) {
        if (a.distanceToSqr(b) > 128 * 128) return false;
        HitResult hit = mob.level().clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mob));
        if (hit.getType() != HitResult.Type.MISS) return false;
        return !smokeBetween(mob, a, b);
    }

    public static boolean smokeBetween(Mob mob, Vec3 a, Vec3 b) {
        AABB box = new AABB(a, b).inflate(CsGasCloud.R1 + 1);
        for (CsGasCloud c : mob.level().getEntitiesOfClass(CsGasCloud.class, box)) {
            if (segmentHitsSphere(a, b, c.position().add(0, 0.5, 0), c.radius())) return true;
        }
        return false;
    }

    static boolean segmentHitsSphere(Vec3 a, Vec3 b, Vec3 c, double r) {
        Vec3 d = b.subtract(a);
        double len2 = d.lengthSqr();
        double t = len2 < 1e-6 ? 0 : Mth.clamp(c.subtract(a).dot(d) / len2, 0, 1);
        return a.add(d.scale(t)).distanceToSqr(c) <= r * r;
    }

    /** 피킹 방향(BlackDivisionNpc.setLean 과 같은 부호): -1 = 왼쪽, 1 = 오른쪽, 0 = 엄폐 아님 · 둘 다 열림 · 둘 다 막힘(원문에 없음 → 기울지 않음) */
    public static int leanSide(Mob mob, Vec3 toward) {
        Vec3 f = new Vec3(toward.x - mob.getX(), 0, toward.z - mob.getZ());
        if (f.lengthSqr() < 1e-4) return 0;
        f = f.normalize();
        Vec3 left = new Vec3(f.z, 0, -f.x);
        Vec3 eye = mob.getEyePosition();
        if (!solid(mob, eye.add(f.scale(0.9)))) return 0;                       // 앞(대상 쪽)이 안 막힘 = 엄폐가 아님
        boolean leftBlocked = solid(mob, eye.add(f.scale(0.9)).add(left.scale(0.9)));
        boolean rightBlocked = solid(mob, eye.add(f.scale(0.9)).add(left.scale(-0.9)));
        if (rightBlocked && !leftBlocked) return -1;   // 오른쪽 막힘 · 왼쪽 열림 → 왼쪽으로 기욺
        if (leftBlocked && !rightBlocked) return 1;    // 왼쪽 막힘 · 오른쪽 열림 → 오른쪽으로
        return 0;
    }

    static boolean solid(Mob mob, Vec3 p) {
        BlockPos bp = BlockPos.containing(p);
        return !mob.level().getBlockState(bp).getCollisionShape(mob.level(), bp).isEmpty();
    }

    /** 눈 → 점 을 향한 (pitch, yaw) — 플레이어 시선과 같은 규칙(도) */
    public static float[] angles(Vec3 eye, Vec3 p) {
        double dx = p.x - eye.x, dy = p.y - eye.y, dz = p.z - eye.z;
        double h = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        float pitch = (float) -(Mth.atan2(dy, h) * Mth.RAD_TO_DEG);
        return new float[]{pitch, yaw};
    }

    public static boolean isAlly(Entity e) {
        return e instanceof BlackDivisionNpc;
    }

    /** 사격선 위에 아군(블랙 디비전)이 있는가 — 오인 사격 막기 */
    public static boolean allyInLine(Mob mob, Vec3 a, Vec3 b) {
        AABB box = new AABB(a, b).inflate(1.0);
        for (LivingEntity e : mob.level().getEntitiesOfClass(LivingEntity.class, box, x -> x != mob && isAlly(x))) {
            if (e.getBoundingBox().inflate(0.3).clip(a, b).isPresent()) return true;
        }
        return false;
    }
}
