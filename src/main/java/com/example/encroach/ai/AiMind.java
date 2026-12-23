package com.example.encroach.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 2-4절 공통 AI — 몹 한 마리의 머릿속 (서버 전용, 저장하지 않음).
 * 상태 · 전환 기록(J) · 대상 기억과 위협 점수(C) · 반응 지연(K) · 막힘(D) · 맞은 부위(L) · 포위 대기(G) · 우두머리(E).
 */
public final class AiMind {
    // ---- A. 상태
    public AiState state = AiState.IDLE;
    public long stateSince;
    public final ArrayDeque<String> history = new ArrayDeque<>();      // 최근 20번 전환과 이유
    public String pendingReason;                                       // 다음 전환에 붙일 이유

    // ---- C. 기억
    public static final class Mem {
        public Vec3 lastPos = Vec3.ZERO;
        public long lastSeen, gunUntil;
        public double damage;
    }
    public final Map<UUID, Mem> memory = new LinkedHashMap<>();
    public long lockUntil;                                             // 대상을 바꾼 뒤 고정
    public UUID pendingId; public long pendingAt;                      // 반응 지연 (처음 본 대상)
    public UUID lastTargetId; public Vec3 lastTargetPos, lastTargetVel = Vec3.ZERO;
    public long lostAt = -1;                                           // 놓친 시각 (SEARCH)
    public long giveupSince;                                           // 너무 멀어진 때부터
    public long alertedAt = -1;
    public long heardAt; public Vec3 heardPos;                          // 머리 없는 감염체: 마지막으로 '들린' 때 · 자리                                        // 경보 · 소리를 받은 때 (ALERT)
    public int alertHop;

    // ---- D. 막힘 · 문 · 유리
    public Vec3 stuckRef; public long stuckRefT; public int stuckFails; public boolean detourTried;
    public long lastRepath;
    public BlockPos doorPos; public long nextKnock, lastKnock;
    public BlockPos glassPos; public int glassT;

    // ---- E. 무리
    public long scatterUntil;
    public int leaderId = -1;
    public long tokenWaitSince;

    // ---- G. 포위 대기 · 창문 연출
    public UUID siegeTarget; public long nextSiegeMove, pauseUntil;
    public boolean scare; public int scarePhase; public long scarePhaseUntil; public BlockPos scareGlass; public Vec3 scareSpot;

    // ---- H. 보트
    public long boatCd; public int boatWind = -1;

    // ---- L. 맞은 부위
    public long stunUntil, headImmuneUntil, armUntil, legUntil, stunSeen;
    public double legLevel;
    public boolean swimMod;

    // ---- 몸 쌓기
    public BodyPile pile;
    public long pileWaitSince, pathCheckAt; public boolean pathReach = true;          // 몸 쌓기 시작 조건 (닿는 길 없음 2초)
    public String debugExtra;                                           // debug_ai 머리 위 글자 덧붙임 (몸 쌓기 · 빛 등)

    // ---- J
    public boolean debugNamed;

    void log(long now, AiState from, AiState to, String why) {
        history.addLast(now + "t  " + from.name() + " → " + to.name() + (why == null ? "" : "  (" + why + ")"));
        while (history.size() > 20) history.removeFirst();
    }
}
