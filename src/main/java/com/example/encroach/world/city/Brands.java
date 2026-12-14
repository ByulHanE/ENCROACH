package com.example.encroach.world.city;

/** 자동 생성 (tools/props/specs4.py): 가상 회사·체인 목록. 분야마다 여러 회사, 본사는 회사마다 세계에 한 곳 */
public final class Brands {
    private Brands() {}
    public static final String[] KEY = {"halcyon", "northriver", "corvane", "pellmark", "orison", "meridian", "arche", "kestrel", "tallis", "ironvale", "redforge", "borealis", "solenne", "goldfield", "bramble", "lumentra", "quillon", "tidewell", "crosswind", "velamed", "corinth"};
    public static final String[] NAME_KO = {"핼시온 모터스", "노스리버 철강", "코베인 에너지", "펠마크 식품", "오리존 전자", "메리디안 물류", "아르케 제약", "케스트럴 모터웍스", "탈리스 오토", "아이언베일 제강", "레드포지", "보레알리스 석유", "솔렌 에너지", "골드필드 푸드", "브램블 앤 코", "루멘트라", "퀼론 시스템즈", "타이드웰 해운", "크로스윈드 물류", "벨라메드", "코린스 바이오랩"};
    /** 0 자동차 1 철강 2 에너지 3 식품 4 전자 5 물류 6 제약 */
    public static final int[] SECTOR = {0, 1, 2, 3, 4, 5, 6, 0, 0, 1, 1, 2, 2, 3, 3, 4, 4, 5, 5, 6, 6};
    /** 본사 도시 (영문, 빈 칸 = 격리 도시) */
    public static final String[] HQ_CITY = {"Detroit", "Pittsburgh", "Houston", "Chicago", "San Jose", "Los Angeles", "", "Nashville", "Monterrey", "Cleveland", "Birmingham", "Calgary", "Dallas", "Minneapolis", "Omaha", "Seattle", "Austin", "Memphis", "Atlanta", "Boston", "Philadelphia"};
    /** 공장을 가질 수 있는 회사 (물류 빼고) */
    public static final int[] MAKERS = {0, 1, 2, 3, 4, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 19, 20};
    /** 항만·창고 회사 */
    public static final int[] LOGISTICS = {5, 17, 18};
    /** 주유소 브랜드 = 에너지 회사 (Obj.GAS_PYLON 순서) */
    public static final int[] ENERGY = {2, 11, 12};
    /** 편의점 체인 (Obj.STORE_SIGN 순서) */
    public static final String[] STORE = {"ziplo", "minutebox", "lumo", "cubiq"};
    public static int count() { return KEY.length; }
}
