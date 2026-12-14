package com.example.encroach.entity.npc;

/**
 * 갱단 '녹슨 바퀴' 겉모습 표 (서버 · 클라 공통) — tools/mobdocs/gangs/rusty_wheel_model.py 가 만듦, 손으로 고치지 말 것.
 * 스킨: textures/entity/gang/rusty_wheel/<역할>_<번호>.png · 덧붙는 상자 비트(client.npc.WheelGearLayer) — 사람(스킨)마다 3면도 그대로.
 */
public final class WheelLook {
    private WheelLook() {}
    public static final String[] ROLES = {"leader", "gunner", "tool", "sniper"};
    public static final int[] ROLE_SKINS = {1, 2, 2, 1};
    public static final String[] SKINS = {"leader_0", "gunner_0", "gunner_1", "tool_0", "tool_1", "sniper_0"};
    public static final int[] GEAR = {15, 496, 706, 7222, 8449, 49280};
    public static int count(String role) { for (int i = 0; i < ROLES.length; i++) if (ROLES[i].equals(role)) return ROLE_SKINS[i]; return 1; }
    public static int gear(String role, int n) {
        String k = role + "_" + n;
        for (int i = 0; i < SKINS.length; i++) if (SKINS[i].equals(k)) return GEAR[i];
        return 0;
    }
}
