package com.example.encroach.entity.npc;

/**
 * 갱단 '비질리아' 겉모습 표 (서버 · 클라 공통) — tools/mobdocs/gangs/vigilia_model.py 가 만듦, 손으로 고치지 말 것.
 * 스킨: textures/entity/gang/vigilia/<역할>_<번호>.png · 덧붙는 상자 비트(client.npc.VigiliaGearLayer) — 사람(스킨)마다 3면도 그대로.
 */
public final class VigiliaLook {
    private VigiliaLook() {}
    public static final String[] ROLES = {"priest", "follower"};
    public static final int[] ROLE_SKINS = {1, 6};
    public static final String[] SKINS = {"priest_0", "follower_0", "follower_1", "follower_2", "follower_3", "follower_4", "follower_5"};
    public static final int[] GEAR = {7, 25, 16, 16, 57, 17, 25};
    public static int count(String role) { for (int i = 0; i < ROLES.length; i++) if (ROLES[i].equals(role)) return ROLE_SKINS[i]; return 1; }
    public static int gear(String role, int n) {
        String k = role + "_" + n;
        for (int i = 0; i < SKINS.length; i++) if (SKINS[i].equals(k)) return GEAR[i];
        return 0;
    }
}
