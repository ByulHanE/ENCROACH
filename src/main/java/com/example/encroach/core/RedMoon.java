package com.example.encroach.core;

/**
 * 레드 문 (감염체 강화 이벤트) — 아직 이벤트 본체는 없음. 지금은 켜고 끄는 자리만 있음.
 *  /encroach redmoon on|off 로 시험할 수 있고, 켜져 있으면 조수 아가리(문어·연어 합체)가 자연 스폰됨.
 *  나중에 레드 문 이벤트를 만들면 active() 만 그 상태를 돌려주게 바꾸면 됨.
 */
public final class RedMoon {
    private RedMoon() {}
    private static volatile boolean forced;
    public static boolean active() { return forced; }
    public static void set(boolean on) { forced = on; }
}
