package com.example.encroach.core;

import net.minecraft.world.entity.EntityType;

import java.util.HashMap;
import java.util.Map;

/** 몹마다 자연 스폰이 시작되는 잠식 단계. 기획서의 '등장 단계' 표와 같다. */
public final class PhaseGate {
    private static final Map<EntityType<?>, Integer> REQUIRED = new HashMap<>();
    /** 설정 파일에서 단계를 읽는 몹 (설정이 아직 안 읽혔으면 기본값) */
    private static final Map<EntityType<?>, java.util.function.IntSupplier> DYNAMIC = new HashMap<>();

    public static void set(EntityType<?> type, int phase) { REQUIRED.put(type, phase); }

    public static void set(EntityType<?> type, java.util.function.IntSupplier phase) { DYNAMIC.put(type, phase); }

    public static int requiredPhase(EntityType<?> type) {
        var d = DYNAMIC.get(type);
        if (d != null) { try { return d.getAsInt(); } catch (IllegalStateException e) { /* 설정 로드 전 */ } }
        return REQUIRED.getOrDefault(type, 0);
    }

    private PhaseGate() {}
}
