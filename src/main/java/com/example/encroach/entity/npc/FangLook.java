package com.example.encroach.entity.npc;

/**
 * 갱단 '굶주린 송곳니' 겉모습 표 (서버 · 클라 공통) — tools/mobdocs/gangs/fang_model.py 가 만듦, 손으로 고치지 말 것.
 * 스킨: textures/entity/gang/hungry_fang/<역할>_<번호>.png · 덧붙는 상자 비트(client.npc.FangGearLayer) — 사람(스킨)마다 3면도 그대로.
 */
public final class FangLook {
    private FangLook() {}
    public static final String[] ROLES = {"leader", "beater", "trapper", "shooter"};
    public static final int[] ROLE_SKINS = {1, 2, 2, 1};
    public static final String[] SKINS = {"leader_0", "beater_0", "beater_1", "trapper_0", "trapper_1", "shooter_0"};
    public static final int[] GEAR = {31, 2016, 32258, 229378, 196608, 1835456};
    public static int count(String role) { for (int i = 0; i < ROLES.length; i++) if (ROLES[i].equals(role)) return ROLE_SKINS[i]; return 1; }
    public static int gear(String role, int n) {
        String k = role + "_" + n;
        for (int i = 0; i < SKINS.length; i++) if (SKINS[i].equals(k)) return GEAR[i];
        return 0;
    }
}
