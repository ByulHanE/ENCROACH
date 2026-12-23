package com.example.encroach.body;

/** 부위 7곳 (순서 = 저장 · 통신 번호). 팔 · 다리는 맞는 쪽(왼 · 오른)이 있음 */
public enum BodyPart {
    HEAD, THORAX, STOMACH, LEFT_ARM, RIGHT_ARM, LEFT_LEG, RIGHT_LEG;
    public static final BodyPart[] ALL = values();
    public static final int N = ALL.length;
    /** 0 이면 죽는 부위 */
    public boolean vital() { return this == HEAD || this == THORAX; }
    public boolean limb() { return ordinal() >= 3; }
    public boolean arm() { return this == LEFT_ARM || this == RIGHT_ARM; }
    public boolean leg() { return this == LEFT_LEG || this == RIGHT_LEG; }
    public int bit() { return 1 << ordinal(); }
    public String key() { return name().toLowerCase(java.util.Locale.ROOT); }
    public static BodyPart of(int i) { return i >= 0 && i < N ? ALL[i] : null; }
}
