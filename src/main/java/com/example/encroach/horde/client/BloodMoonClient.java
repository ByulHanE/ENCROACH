package com.example.encroach.horde.client;

/** 클라이언트가 보유하는 블러드 문 상태 + 페이드(연출용). */
public final class BloodMoonClient {
    private BloodMoonClient() {}
    private static volatile boolean active;
    public static float fade;   // 0~1, 틱마다 목표로 접근 (BloodMoonFx 에서 갱신)

    public static void set(boolean on) { active = on; }
    public static boolean active() { return active; }
}
