package com.example.encroach.entity.npc;

import net.minecraft.util.RandomSource;

/** 시민 이름: 흔한 성 + 두 글자 이름을 무작위로 */
public final class CitizenNames {
    private static final String[] FAMILY = {"김", "이", "박", "최", "정", "강", "조", "윤", "장", "임", "한", "오", "서", "신", "권", "황", "안", "송", "류", "홍"};
    private static final String[] A = {"민", "서", "지", "현", "수", "영", "준", "하", "도", "예", "승", "유", "재", "은", "태", "다", "성", "혜", "동", "소"};
    private static final String[] B = {"준", "연", "우", "희", "진", "아", "호", "윤", "빈", "린", "철", "숙", "훈", "정", "원", "경", "율", "석", "미", "혁"};
    public static String random(RandomSource r) { return FAMILY[r.nextInt(FAMILY.length)] + A[r.nextInt(A.length)] + B[r.nextInt(B.length)]; }
    private CitizenNames() {}
}
