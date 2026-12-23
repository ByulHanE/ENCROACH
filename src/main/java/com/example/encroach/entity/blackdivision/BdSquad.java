package com.example.encroach.entity.blackdivision;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

import java.util.List;

/** 분대: 웨지(지휘) + 경호원. 반경 안 블랙 디비전끼리 표적 · 돌격을 나눠 가짐. */
public final class BdSquad {
    public static final double RANGE = 32.0;

    private BdSquad() {}

    public static List<BlackDivisionNpc> members(BlackDivisionNpc self) {
        AABB box = self.getBoundingBox().inflate(RANGE);
        return self.level().getEntitiesOfClass(BlackDivisionNpc.class, box, n -> n != self && !n.isCorpse());
    }

    public static BlackDivisionNpc leader(BlackDivisionNpc self) {
        if (self instanceof BlackDivisionWedge) return null;
        for (BlackDivisionNpc n : members(self)) if (n instanceof BlackDivisionWedge) return n;
        return null;
    }

    /** 표적 공유 — 표적이 없는 대원에게만 */
    public static void alert(BlackDivisionNpc self, LivingEntity target) {
        for (BlackDivisionNpc n : members(self)) if (n.getTarget() == null && !BdVision.isAlly(target)) n.setTarget(target);
    }

    /** 섬광 · 최루탄 뒤 분대 돌격(원문) */
    public static void rush(BlackDivisionNpc self, LivingEntity target, int ticks) {
        long until = self.level().getGameTime() + ticks;
        self.rushUntil = until;
        for (BlackDivisionNpc n : members(self)) {
            if (n.getTarget() == null) n.setTarget(target);
            n.rushUntil = until;
        }
    }

    /** 분대 차원의 투척 간격(서로 겹쳐 던지지 않게) */
    public static boolean grenadeReady(BlackDivisionNpc self) {
        long now = self.level().getGameTime();
        for (BlackDivisionNpc n : members(self)) if (now - n.lastGrenade < 200) return false;
        return now - self.lastGrenade >= 300;
    }
}
