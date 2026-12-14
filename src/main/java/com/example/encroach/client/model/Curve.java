package com.example.encroach.client.model;

/**
 * 모델 애니메이션용 시간 곡선. ease(t, 시각0, 값0, 시각1, 값1, ...):
 * 주어진 (틱, 값) 점들을 부드럽게(smoothstep) 잇는다. 첫 점 이전은 첫 값, 마지막 점 이후는 마지막 값.
 * 미리보기(파이썬 sea_lib.ease)와 똑같은 계산.
 */
public final class Curve {
    private Curve() {}

    public static float ease(float t, float... kv) {
        if (t <= kv[0]) return kv[1];
        for (int i = 2; i < kv.length; i += 2) {
            if (t <= kv[i]) {
                float a = kv[i - 2], b = kv[i];
                float s = (t - a) / Math.max(1.0E-4F, b - a);
                s = s * s * (3.0F - 2.0F * s);
                return kv[i - 1] + (kv[i + 1] - kv[i - 1]) * s;
            }
        }
        return kv[kv.length - 1];
    }
}
