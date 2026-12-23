package com.example.encroach.survival;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.common.util.INBTSerializable;

/** 요구 #220 플레이어 지구력 · 수분 (NeoForge 데이터 붙임 — Survival.STATE). 죽으면 새로 시작(복사 안 함). */
public final class SurvivalState implements INBTSerializable<CompoundTag> {
    public float stamina = -1, hydration = -1;
    /** 지구력 0 → 다시 일정량 찰 때까지 빠른 달리기 불가 (일반 달리기는 됨) */
    public boolean exhausted;
    public transient int regenWait, drinkCooldown, dehydrationTimer, syncTimer;
    public transient float sentStamina = -999, sentHydration = -999;
    public transient boolean sentExhausted;
    /** 빠른 달리기: 클라가 '두 번 누름'을 알리면 want, 서버가 조건을 보고 boosting (요구 #234) */
    public transient boolean boostWant, boosting, sentBoosting;
    public transient int wantTimer;
    /** 파쿠르 (요구 #237): 매달림 · 슬라이딩 중인가, 매달린 틱, 낙법 준비 끝 시각(게임 틱), 공중 벽 차기 횟수, 보낸 파쿠르 판정 값 */
    public transient boolean hanging, sliding;
    public transient int hangTicks, slideTicks, wallJumps;
    public transient long rollArmedUntil;
    public transient boolean sentLegsOk = true, sentArmsOk = true;
    public transient float sentPkMul = -1;

    /** 처음 값 (설정이 읽힌 뒤) */
    public void init() {
        if (stamina < 0) stamina = (float) (double) SurvivalConfig.ST_MAX.get();
        if (hydration < 0) hydration = (float) (double) SurvivalConfig.HY_START.get();
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider prov) {
        CompoundTag t = new CompoundTag();
        t.putFloat("Stamina", stamina);
        t.putFloat("Hydration", hydration);
        t.putBoolean("Exhausted", exhausted);
        return t;
    }
    @Override
    public void deserializeNBT(HolderLookup.Provider prov, CompoundTag t) {
        stamina = t.contains("Stamina") ? t.getFloat("Stamina") : -1;
        hydration = t.contains("Hydration") ? t.getFloat("Hydration") : -1;
        exhausted = t.getBoolean("Exhausted");
    }
}
