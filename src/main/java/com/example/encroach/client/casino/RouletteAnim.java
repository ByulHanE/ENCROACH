package com.example.encroach.client.casino;

/**
 * 룰렛 휠·공 연출 (단말기 화면과 룰렛 머신이 똑같이 씀). u = 0~1 진행.
 * 각도는 '위에서 본/화면에서 본' 시계 방향, 0 = 오른쪽(+x). 휠 그림의 칸 i 가운데 = -90° + i × 360/37.
 */
public final class RouletteAnim {
    private RouletteAnim() {}
    public static final int[] ORDER = {0, 32, 15, 19, 4, 21, 2, 25, 17, 34, 6, 27, 13, 36, 11, 30, 8, 23, 10, 5, 24, 16, 33, 1, 20, 14, 31, 9, 22, 18, 29, 7, 28, 12, 35, 3, 26};
    public static final int SPIN_MS = 6000;
    private static final double TAU = Math.PI * 2;

    public static int pocket(int n) { for (int i = 0; i < ORDER.length; i++) if (ORDER[i] == n) return i; return 0; }
    public static double pocketAngle(int n) { return Math.toRadians(-90 + pocket(n) * 360.0 / ORDER.length); }
    private static double ease(double u, double p) { return 1 - Math.pow(1 - Math.min(1, Math.max(0, u)), p); }

    /** 휠 회전 (시계 방향 두 바퀴 반, 서서히 멈춤) */
    public static double wheel(double u) { return 5 * Math.PI * ease(u, 3); }
    /** 공 각도: 반대 방향으로 세 바퀴 돌다 결과 칸에 멈춤 */
    public static double ball(double u, int result) {
        double end = wheel(1) + pocketAngle(result);
        return end + 3 * TAU * (1 - ease(u, 2.2));
    }
    /** 공 반지름 (휠 반지름에 대한 비율): 바깥 금 레일(0.91) → 칸(0.70)으로 떨어짐, 떨어지며 통통 */
    public static double ballRadius(double u) {
        if (u < 0.62) return 0.91;
        double t = Math.min(1, (u - 0.62) / 0.28);
        return 0.91 - 0.21 * t + Math.abs(Math.sin(t * Math.PI * 3)) * 0.04 * (1 - t);
    }
    public static boolean red(int n) {
        return switch (n) { case 1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36 -> true; default -> false; };
    }
}
