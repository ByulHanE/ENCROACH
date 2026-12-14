package com.example.encroach.core;

import com.example.encroach.entity.infected.InfectedHumanEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * 감염체 탐지 판정 한곳. 측정기 레이더·개수 등 모든 탐지 경로는 이 함수만 쓴다.
 *  - 태그 encroach:detector_immune 에 든 몹(나흐체러 등)은 절대 잡히지 않음 (살아 있든 죽었든)
 *  - 바닐라 기능(눈으로 보기, 분광 화살, 소리)은 건드리지 않음
 */
public final class DetectorUtil {
    private DetectorUtil() {}

    public static boolean isDetectable(Entity e) {
        if (e == null || !e.isAlive() || e.isRemoved()) return false;
        if (e.getType().is(ModTags.DETECTOR_IMMUNE)) return false;
        if (e instanceof com.example.encroach.entity.infected.AlpMiteEntity am) return am.faintSignal();   // 알프: 아주 약한 신호 (가끔만 잡힘)
        return InfectedHumanEntity.isInfected(e);
    }

    /** 탐지를 방해하는 몹(나흐체러)이 p 근처 r 칸 안에 있는가 — 측정기 화면 지직거림 단서 */
    public static boolean jammed(LivingEntity p, double r) {
        if (!com.example.encroach.NachzehrerConfig.DETECTOR_STATIC.get()) return false;
        return !p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(r),
                x -> x.isAlive() && x.getType().is(ModTags.DETECTOR_IMMUNE) && x.distanceToSqr(p) < r * r).isEmpty();
    }
}
