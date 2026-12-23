package com.example.encroach.vigil;

/** 비질리아 소품 블록 판정 상자 (px, 북쪽 정면 기준) — tools/mobdocs/gangs/vigilia_blocks.py 가 만듦, 손으로 고치지 말 것. */
final class VigilShapes {
    private VigilShapes() {}
    public static final double[][][] CAGE = s3("0,1,1,1,16,16;0,0,0,16,1,16;0,1,0,16,16,1;10,2,0,16,16,0.2;6,1,8,16,1.4,16;15.2,10,0,16,15.8,0;14.6,7,0,16,10,0;12,15.8,0,16,16,0|15,1,1,16,16,16;0,0,0,16,1,16;0,1,0,16,16,1;0,2,0,6,16,0.2;0,1,8,6,1.4,16;0,10,0,0.8,15.8,0;0,7,0,1.4,10,0;0,15.8,0,4,16,0|0,0,1,1,15,16;0,15,0,16,16,16;0,0,0,16,15,1;10,0,0,16,14,0.2;14.8,0.6,0,16,2,0;12,0,0,16,1,0|15,0,1,16,15,16;0,15,0,16,16,16;0,0,0,16,15,1;0,0,0,6,14,0.2;0,0.6,0,1.2,2,0;0,0,0,4,1,0|0,1,0,1,16,15;0,0,0,16,1,16;0,1,15,16,16,16;6,1,0,16,1.4,10|15,1,0,16,16,15;0,0,0,16,1,16;0,1,15,16,16,16;0,1,0,6,1.4,10|0,0,0,1,15,15;0,15,0,16,16,16;0,0,15,16,15,16|15,0,0,16,15,15;0,15,0,16,16,16;0,0,15,16,15,16");
    public static final double[][][] ALTAR = s3("0.4,11,1.4,16,11.6,14.6;1,9.8,2,16,11.2,14;2,0,3,4,10,5;2,0,11,4,10,13;7.1,0,0,8.9,9,0;5,11.6,4.8,16,14.4,11.2;2.1,11.6,11.5,3.9,16,13.3;1.7,11.6,2.5,3.5,15.6,4.3;0.4,6,1.2,16,11,1.6;2.2,15.6,3,3,16,3.8;2.6,16,12,3.4,16,12.8;7.6,9,0,8.4,10.2,0|0,0,0,15.6,16,14.6");
    public static final double[][] SIGN = s2("7.2,0,7.2,8.8,16,8.8;0.5,13,6.6,15.5,16,7.4;10.1,0,4.1,11.9,3,5.9;0.5,9,6.8,3.5,13,7.1;10.6,3,4.6,11.4,4.2,5.4;1.5,16,6.4,2.2,16,6.6;13.8,16,6.4,14.5,16,6.6");
    public static final double[][] HANGING = s2("1,4,7.7,15,16,8.3;0,16,7.4,16,16,8.6;1,3,7.65,15,4,8.35");
    public static final int[] CAGE_PARTS = ia("0,1,2,3,4,5,6,7");
    public static final int[] ALTAR_PARTS = ia("0,1");
    static double[][] s2(String s) {
        if (s.isEmpty()) return new double[0][];
        String[] bs = s.split(";"); double[][] out = new double[bs.length][];
        for (int i = 0; i < bs.length; i++) { String[] v = bs[i].split(","); out[i] = new double[6]; for (int j = 0; j < 6; j++) out[i][j] = Double.parseDouble(v[j]); }
        return out;
    }
    static double[][][] s3(String s) { String[] ps = s.split("\\|", -1); double[][][] out = new double[ps.length][][]; for (int i = 0; i < ps.length; i++) out[i] = s2(ps[i]); return out; }
    static int[] ia(String s) { String[] v = s.split(","); int[] out = new int[v.length]; for (int i = 0; i < v.length; i++) out[i] = Integer.parseInt(v[i]); return out; }
}
