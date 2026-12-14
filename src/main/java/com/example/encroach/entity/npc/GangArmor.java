package com.example.encroach.entity.npc;

/**
 * 갱단 방탄복 (12/12 · 2판) — 역할마다 정해진 갑옷 (스폰할 때부터 입음 · 벗지 않음 · 아무것도 안 떨굼). 모양은 client.npc.GangArmorLayer.
 * 표는 tools/mobdocs/gangs/gang_armor.py 가 만듦 — 손으로 고치지 말고 스크립트를 고칠 것. 막는 계산은 GangArmorHit.
 * 막음: 몸통(가슴 · 배 높이)에 맞은 총알 · 근접 피해를 이 비율만큼 줄임. 등판이 없으면 뒤에서 맞은 건 그대로. 폭발 · 불 · 낙하는 못 막음.
 */
public final class GangArmor {
    private GangArmor() {}
    /** 갑옷 번호 (없으면 −1) — 잿빛 이빨 미끼 · 까마귀 우편 · 그 밖의 사람은 입지 않음 */
    public static int of(PmcEntity.Role r) {
        return switch (r) {
            case GANG_LEADER -> 0;   // 우두머리 · 잿빛 이빨
            case GANG_GUNNER -> 1;   // 총잡이 · 잿빛 이빨
            case GANG_RUSHER -> 2;   // 돌격조 · 잿빛 이빨
            case GANG_MELEE -> 3;   // 근접 · 잿빛 이빨
            case WHEEL_LEADER -> 4;   // 대장 · 녹슨 바퀴
            case WHEEL_GUNNER -> 5;   // 총잡이 · 녹슨 바퀴
            case WHEEL_TOOL -> 6;   // 정비공 · 녹슨 바퀴
            case WHEEL_SNIPER -> 7;   // 저격수 · 녹슨 바퀴
            case FANG_LEADER -> 8;   // 우두머리 · 굶주린 송곳니
            case FANG_BEATER -> 9;   // 몰이꾼 · 굶주린 송곳니
            case FANG_TRAPPER -> 10;   // 덫꾼 · 굶주린 송곳니
            case FANG_SHOOTER -> 11;   // 사수 · 굶주린 송곳니
            case VIGIL_PRIEST -> 12;   // 보스 · 비질리아
            case VIGIL_GUIDE, VIGIL_KEEPER, VIGIL_FOLLOWER -> 13;   // 신도 · 비질리아
            default -> -1;
        };
    }
    public static final float[] PROTECT = {0.75F, 0.65F, 0.70F, 0.55F, 0.75F, 0.65F, 0.60F, 0.60F, 0.35F, 0.25F, 0.15F, 0.30F, 0.80F, 0.75F};
    public static final boolean[] BACK = {true, true, true, true, true, true, true, true, false, false, false, false, true, true};
    /** 재질: 맞았을 때 소리 · 입자 (steel 쨍 · rubber/leather/wood/paper 퍽) */
    public static final String[] MATERIAL = {"steel", "steel", "steel", "steel", "steel", "steel", "steel", "steel", "leather", "wood", "leather", "steel", "steel", "steel"};
}
