package com.example.encroach.compat;

import java.util.HashMap;
import java.util.Map;

/** 탄도 표 (12/7 · 11차, tools/ammo/gen_java_ballistics.py 가 ammo_ballistics.py 로 만든 파일 — 손으로 고치지 말 것).
 *  구경 → {기준 총구 속도(블록/초), friction, gravity, 수명(초), 조잡 vf, dm, 일반 vf, dm, FMJ vf, dm, AP vf, dm}
 *  vf = 총구 속도 배율 · dm = 공기 저항(friction) 배율 — 실제 탄끼리의 상대 차이 */
public final class AmmoBallistics {
    private AmmoBallistics() {}
    static final Map<String, float[]> T = new HashMap<>();
    static {
        T.put("9mm", new float[]{180F, 0.025F, 0.15F, 0.7F, 0.88F, 1.2F, 1.0F, 1.1F, 1.0F, 1.0F, 1.06F, 0.95F});
        T.put("45acp", new float[]{180F, 0.025F, 0.15F, 1.0F, 0.88F, 1.2F, 1.0F, 1.1F, 1.0F, 1.0F, 1.05F, 0.95F});
        T.put("762x25", new float[]{200F, 0.025F, 0.15F, 0.8F, 0.88F, 1.2F, 1.0F, 1.1F, 1.0F, 1.0F, 1.0F, 0.95F});
        T.put("57x28", new float[]{350F, 0.02F, 0.15F, 0.8F, 0.88F, 1.2F, 0.45F, 1.0F, 1.0F, 1.0F, 1.0F, 0.95F});
        T.put("46x30", new float[]{360F, 0.02F, 0.15F, 0.75F, 0.88F, 1.2F, 1.0F, 1.1F, 1.0F, 1.0F, 1.0F, 0.95F});
        T.put("22wmr", new float[]{150F, 0.015F, 0.125F, 1.0F, 0.88F, 1.2F, 1.0F, 1.1F, 1.0F, 1.0F, 1.0F, 0.95F});
        T.put("357mag", new float[]{195F, 0.03F, 0.15F, 0.8F, 0.88F, 1.2F, 1.0F, 1.1F, 1.0F, 1.0F, 1.03F, 0.95F});
        T.put("50ae", new float[]{165F, 0.032F, 0.15F, 0.85F, 0.88F, 1.2F, 1.0F, 1.1F, 1.0F, 1.0F, 1.03F, 0.95F});
        T.put("500mag", new float[]{250F, 0.03F, 0.15F, 0.85F, 0.88F, 1.2F, 1.0F, 1.1F, 1.0F, 1.0F, 1.03F, 0.95F});
        T.put("45_70", new float[]{233F, 0.02F, 0.15F, 0.8F, 0.88F, 1.2F, 1.0F, 1.1F, 1.0F, 1.0F, 1.0F, 0.95F});
        T.put("556x45", new float[]{340F, 0.015F, 0.15F, 0.8F, 0.88F, 1.2F, 1.06F, 1.15F, 1.0F, 1.0F, 1.0F, 0.93F});
        T.put("545x39", new float[]{325F, 0.015F, 0.15F, 0.8F, 0.88F, 1.2F, 1.0F, 1.0F, 1.0F, 0.97F, 0.97F, 0.92F});
        T.put("762x39", new float[]{330F, 0.022F, 0.15F, 0.9F, 0.88F, 1.2F, 1.0F, 1.1F, 1.0F, 1.0F, 0.98F, 0.95F});
        T.put("58x42", new float[]{335F, 0.02F, 0.15F, 0.75F, 0.88F, 1.2F, 1.0F, 1.0F, 1.02F, 0.95F, 1.0F, 0.88F});
        T.put("300blk", new float[]{240F, 0.035F, 0.15F, 1.1F, 0.88F, 1.2F, 0.5F, 1.0F, 1.0F, 1.0F, 1.0F, 0.95F});
        T.put("68x51fury", new float[]{380F, 0.015F, 0.15F, 1.0F, 0.88F, 1.2F, 1.0F, 1.1F, 1.0F, 1.0F, 1.0F, 0.92F});
        T.put("308", new float[]{340F, 0.015F, 0.15F, 0.8F, 0.88F, 1.2F, 1.0F, 1.1F, 1.0F, 1.0F, 1.02F, 0.9F});
        T.put("30_06", new float[]{360F, 0.02F, 0.15F, 0.9F, 0.88F, 1.2F, 1.0F, 1.1F, 1.0F, 1.0F, 0.97F, 0.93F});
        T.put("762x54", new float[]{360F, 0.02F, 0.15F, 0.9F, 0.88F, 1.2F, 1.0F, 1.0F, 0.98F, 0.88F, 0.98F, 0.9F});
        T.put("792x57", new float[]{400F, 0.015F, 0.098F, 0.9F, 0.88F, 1.2F, 1.0F, 1.1F, 1.0F, 1.0F, 0.98F, 0.95F});
        T.put("338", new float[]{575F, 0.015F, 0.15F, 1.0F, 0.88F, 1.2F, 1.0F, 1.05F, 1.0F, 1.0F, 1.0F, 0.92F});
        T.put("50bmg", new float[]{400F, 0.03F, 0.15F, 1.1F, 0.88F, 1.2F, 1.0F, 1.0F, 1.0F, 1.0F, 1.35F, 1.1F});
        T.put("12g", new float[]{150F, 0.05F, 0.15F, 0.6F, 0.88F, 1.2F, 1.0F, 2.0F, 1.0F, 1.4F, 1.05F, 1.2F});
    }
    public static float[] base(String cal) { return T.get(cal); }
    /** {vf, dm} · null = 표에 없는 탄종 */
    public static float[] mul(String cal, AmmoGrade.Grade g) { float[] r = T.get(cal); return r == null ? null : new float[]{r[4 + g.ordinal() * 2], r[5 + g.ordinal() * 2]}; }
}
