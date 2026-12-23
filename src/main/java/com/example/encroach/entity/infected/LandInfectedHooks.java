package com.example.encroach.entity.infected;

import com.example.encroach.entity.infected.land.LandInfected;
import net.minecraft.world.entity.Mob;

/** 2-4 공통 AI 가 몹의 공격 동작을 읽고 멈추는 다리 (공격 동작을 가진 바탕 클래스마다) */
public final class LandInfectedHooks {
    private LandInfectedHooks() {}
    /** 지금 공격 동작(예비 → 타격 → 복귀) 중인지 */
    public static boolean striking(Mob m) { return m instanceof LandInfected li && li.striking(); }
    /** 진행 중인 공격 취소 (헤드샷 경직 — 재사용 대기는 그대로 소모) */
    public static void cancel(Mob m) { if (m instanceof LandInfected li) li.cancelStrike(); }
}
