package com.example.encroach.client;

import com.example.encroach.EncroachConfig;

/**
 * 블록 엔티티 렌더 거리 줄이기 (프레임 저하 대응).
 * 잠식 블록 엔티티(기계 · 전기 장치 · 감염 알 · 룰렛)는 매 프레임 전용 렌더러로 그려지며,
 * 기본 뷰 거리가 64칸이라 멀리 여러 개가 보이면 프레임이 떨어진다.
 * 각 렌더러의 getViewDistance() 가 이 값을 돌려주면, 그보다 먼 블록 엔티티는 아예 그리지 않는다.
 * (서치라이트 빔처럼 멀리 보여야 하는 기계는 적용 대상에서 제외.)
 */
public final class BeLod {
    private BeLod() {}

    /** 잠식 블록 엔티티 렌더러의 뷰 거리(칸). 컬링을 끄면 바닐라 기본값 64. */
    public static int viewDistance() {
        return EncroachConfig.BE_CULL.get() ? EncroachConfig.BE_RENDER_DISTANCE.get() : 64;
    }
}
