package com.example.encroach.compat;

import java.util.HashMap;
import java.util.Map;

/** 실제 탄 이름 (12/7 · 10차, tools/ammo/gen_java_names.py 가 ammo_real.py 로 만든 파일 — 손으로 고치지 말 것).
 *  구경 → [등급(조잡 · 일반 · FMJ · AP)][표기, 한글 설명] */
public final class AmmoNames {
    private AmmoNames() {}
    static final Map<String, String[][]> T = new HashMap<>();
    static {
        T.put("9mm", new String[][]{{"RL", "재생탄"}, {"JHP", "할로포인트"}, {"PST", "강철심 볼탄"}, {"7N21", "철갑탄"}});
        T.put("45acp", new String[][]{{"RL", "재생탄"}, {"JHP", "할로포인트"}, {"M1911", "군용 볼탄"}, {"AP", "철갑탄"}});
        T.put("762x25", new String[][]{{"RL", "재생탄"}, {"JHP", "할로포인트"}, {"P", "군용 볼탄"}, {"PST", "강철심탄"}});
        T.put("57x28", new String[][]{{"RL", "재생탄"}, {"SB193", "아음속탄"}, {"SS197", "볼탄"}, {"SS190", "철갑탄"}});
        T.put("46x30", new String[][]{{"RL", "재생탄"}, {"JHP", "할로포인트"}, {"FMJ", "볼탄"}, {"AP", "철갑탄"}});
        T.put("22wmr", new String[][]{{"RL", "재생탄"}, {"JHP", "할로포인트"}, {"FMJ", "볼탄"}, {"AP", "강철심탄"}});
        T.put("357mag", new String[][]{{"RL", "재생탄"}, {"JHP", "할로포인트"}, {"FMJ", "볼탄"}, {"AP", "철갑탄"}});
        T.put("50ae", new String[][]{{"RL", "재생탄"}, {"JHP", "할로포인트"}, {"FMJ", "볼탄"}, {"AP", "철갑탄"}});
        T.put("500mag", new String[][]{{"RL", "재생탄"}, {"JSP", "반피갑탄"}, {"FMJ", "볼탄"}, {"AP", "철갑탄"}});
        T.put("45_70", new String[][]{{"RL", "재생탄"}, {"JSP", "반피갑탄"}, {"FMJ", "볼탄"}, {"AP", "철갑탄"}});
        T.put("556x45", new String[][]{{"RL", "재생탄"}, {"M193", "볼탄"}, {"M855", "강철심 볼탄"}, {"M995", "철갑탄"}});
        T.put("545x39", new String[][]{{"RL", "재생탄"}, {"PS", "볼탄"}, {"PP", "강화 관통탄"}, {"BS", "철갑탄"}});
        T.put("762x39", new String[][]{{"RL", "재생탄"}, {"HP", "할로포인트"}, {"PS", "볼탄"}, {"BP", "철갑탄"}});
        T.put("58x42", new String[][]{{"RL", "재생탄"}, {"DBP87", "볼탄"}, {"DBP10", "강화 볼탄"}, {"DVC12", "철갑 저격탄"}});
        T.put("300blk", new String[][]{{"RL", "재생탄"}, {"SUB", "아음속탄"}, {"FMJ", "볼탄"}, {"AP", "철갑탄"}});
        T.put("68x51fury", new String[][]{{"RL", "재생탄"}, {"SP", "반피갑탄"}, {"FMJ", "볼탄"}, {"AP", "철갑탄"}});
        T.put("308", new String[][]{{"RL", "재생탄"}, {"SP", "반피갑탄"}, {"M80", "볼탄"}, {"M993", "철갑탄"}});
        T.put("30_06", new String[][]{{"RL", "재생탄"}, {"SP", "반피갑탄"}, {"M2", "볼탄"}, {"M2AP", "철갑탄"}});
        T.put("762x54", new String[][]{{"RL", "재생탄"}, {"LPS", "경량 볼탄"}, {"7N1", "저격 볼탄"}, {"BS", "철갑탄"}});
        T.put("792x57", new String[][]{{"RL", "재생탄"}, {"JSP", "반피갑탄"}, {"FMJ", "볼탄"}, {"SMK", "강철심 철갑탄"}});
        T.put("338", new String[][]{{"RL", "재생탄"}, {"JSP", "반피갑탄"}, {"FMJ", "볼탄"}, {"AP", "철갑탄"}});
        T.put("50bmg", new String[][]{{"RL", "재생탄"}, {"M33", "볼탄"}, {"M8", "철갑소이탄"}, {"M903", "분리 철갑탄"}});
        T.put("12g", new String[][]{{"RL", "재생탄"}, {"00BK", "벅샷"}, {"SLUG", "슬러그"}, {"AP", "철갑 슬러그"}});
    }
    /** 예: code("556x45", FMJ) = "M855" · null = 표에 없는 탄종 */
    public static String code(String cal, AmmoGrade.Grade g) { String[][] r = T.get(cal); return r == null ? null : r[g.ordinal()][0]; }
    public static String desc(String cal, AmmoGrade.Grade g) { String[][] r = T.get(cal); return r == null ? null : r[g.ordinal()][1]; }
}
