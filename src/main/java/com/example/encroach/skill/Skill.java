package com.example.encroach.skill;

/**
 * 분야별 지식·기술 (프로젝트 좀보이드식: 레벨 0~10, 행동으로 경험치 + 데이터칩 = 기술서로 배율).
 *  의료 4: 진단 / 감염학 / 독성학 / 약리학 — 의료 단말기 정보가 레벨(지식)에 따라 단계적으로 풀리고 실제 효과도 있음
 *  생존 6: 근접 전투 / 사격 / 은신 / 체력 단련 / 제작 / 요리
 */
public enum Skill {
    DIAGNOSIS("diagnosis", true, 0x7CEBFF), INFECTION("infection", true, 0x8CD050), TOXICOLOGY("toxicology", true, 0xC8D040), PHARMA("pharma", true, 0xE070C0),
    MELEE("melee", false, 0xE06040), FIREARMS("firearms", false, 0xB8C0C8), STEALTH("stealth", false, 0x8090D0), FITNESS("fitness", false, 0x60C080),
    CRAFTING("crafting", false, 0xC09060), COOKING("cooking", false, 0xF0A040);

    public static final int MAX = 10, VOLS = 5;
    public final String id; public final boolean medical; public final int color;
    Skill(String id, boolean medical, int color) { this.id = id; this.medical = medical; this.color = color; }

    public static Skill byId(String id) { for (Skill s : values()) if (s.id.equals(id)) return s; return null; }
    /** 데이터칩 Vol.v 가 배율을 주는 레벨 구간: [2v-2, 2v-1] (Vol.1 = Lv0~1 … Vol.5 = Lv8~9) */
    public static int volFor(int level) { return Math.min(VOLS, level / 2 + 1); }
}
