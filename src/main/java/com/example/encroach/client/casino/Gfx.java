package com.example.encroach.client.casino;

/**
 * 단말기 · 룰렛 머신 화면이 쓰는 그리기 도구 (설계 좌표 = 화면 픽셀 한 칸).
 * 게임에서는 GuiGraphics 로, 미리보기 도구에서는 Java2D 로 그림 → 같은 배치 코드를 그대로 확인할 수 있음.
 */
public interface Gfx {
    void fill(int x0, int y0, int x1, int y1, int argb);
    void gradV(int x0, int y0, int x1, int y1, int top, int bottom);
    /** 마인크래프트 기본 글꼴 너비 (배율 1) */
    int width(String s);
    void text(String s, float x, float y, int argb, float scale, boolean shadow);
    /** textures/gui/casino/<name>.png 의 (u0,v0)~(u1,v1) (0~1) 부분을 그림. tint = ARGB 곱 */
    void tex(String name, float x, float y, float w, float h, float u0, float v0, float u1, float v1, int tint);
    /** 무늬 그림(tw×th)을 반복해서 깔기 */
    void tile(String name, int x, int y, int w, int h, int tw, int th, int tint);
    void push();
    void pop();
    void translate(float x, float y);
    void rotate(float rad);
    void scale(float s);
    /** 잘라 그리기 (설계 좌표, 겹쳐 쌓을 수 있음) */
    void clip(int x0, int y0, int x1, int y1);
    void unclip();
    /** 엔티티 그리기. key = "horse:<번호>:<털빛>" 또는 엔티티 id. 못 그리면 false (대신 실루엣) */
    boolean entity(String key, float x, float y, float scale, int facing, float walk, boolean hurt);
    String tr(String key, Object... args);
    /** click · coin · win · lose · spin · lever · tick */
    void sound(String id, float pitch);

    default void tex(String name, float x, float y, float w, float h) { tex(name, x, y, w, h, 0, 0, 1, 1, 0xFFFFFFFF); }
    default void outline(int x, int y, int w, int h, int c) { fill(x, y, x + w, y + 1, c); fill(x, y + h - 1, x + w, y + h, c); fill(x, y + 1, x + 1, y + h - 1, c); fill(x + w - 1, y + 1, x + w, y + h - 1, c); }
}
