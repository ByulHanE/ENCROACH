package com.example.encroach.entity.npc;

/**
 * 갱단 '잿빛 이빨' 겉모습 표 (서버 · 클라 공통) — tools/mobdocs/gangs/ash_teeth_model.py 가 만듦, 손으로 고치지 말 것.
 * 스킨: textures/entity/gang/ash_teeth/<역할>_<번호>.png · 덧붙는 상자 비트(client.npc.GangGearLayer).
 */
public final class GangLook {
    private GangLook() {}
    public static final int KNOT_ASH = 1;
    public static final int KNOT_CHAR = 2;
    public static final int KNOT_MUS = 4;
    public static final int CANMASK = 8;
    public static final int LEADER = 16;
    public static final int ELBOW_R = 32;
    public static final int ELBOW_L = 64;
    public static final int KNEE_R = 128;
    public static final int KNEE_L = 256;
    public static final int SHOULDER_R = 512;
    /** 무작위로 고르는 보호대 비트 */
    public static final int[] GUARDS = {ELBOW_R, ELBOW_L, KNEE_R, KNEE_L, SHOULDER_R};
    /** 스킨 묶음 이름 → 장수 */
    public static final String[] ROLES = {"leader", "gunner", "rusher", "decoy"};
    public static final int[] ROLE_SKINS = {2, 6, 2, 2};
    /** 스킨 순서대로: 이름 · 얼굴/우두머리 비트 */
    public static final String[] SKINS = {"leader_0", "leader_1", "gunner_0", "gunner_1", "gunner_2", "gunner_3", "gunner_4", "gunner_5", "rusher_0", "rusher_1", "decoy_0", "decoy_1"};
    public static final int[] FACE = {16, 16, 1, 2, 4, 2, 8, 8, 8, 1, 0, 0};
    public static int count(String role) { for (int i = 0; i < ROLES.length; i++) if (ROLES[i].equals(role)) return ROLE_SKINS[i]; return 1; }
    public static int face(String role, int n) {
        String k = role + "_" + n;
        for (int i = 0; i < SKINS.length; i++) if (SKINS[i].equals(k)) return FACE[i];
        return 0;
    }
}
