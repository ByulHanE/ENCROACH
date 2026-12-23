package com.example.encroach.ai;

/** 2-4 A 공통 상태 이름 */
public enum AiState {
    IDLE("대기"), WANDER("배회"), ALERT("의심"), INVESTIGATE("조사"), CHASE("추격"), ATTACK("공격"),
    SEARCH("찾기"), SPECIAL("특수"), STUNNED("기절·휘청"), RETURN("복귀");
    public final String ko;
    AiState(String ko) { this.ko = ko; }
}
