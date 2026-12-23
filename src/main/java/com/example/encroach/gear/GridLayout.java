package com.example.encroach.gear;

import net.minecraft.world.item.Item;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * 격자 칸 묶음 (2026-12-20, 택기어 담당 — 사용자가 보낸 목표 화면의 "전술방탄복 수납"처럼 칸이 여러 묶음으로 나뉜 장비).
 * 장비의 격자(gw×gh) 안에서 묶음 {x, y, w, h, px, py} 만 칸이 있음: x, y, w, h = 격자 칸 기준 자리 · 크기,
 * px, py = 화면에서 그 묶음을 더 띄워 그리는 픽셀 (묶음 사이 틈). 아이템은 한 묶음 안에만 놓임 (묶음을 걸쳐 못 놓음).
 * 묶음을 정하지 않은 장비는 격자 전체가 한 묶음 (예전과 같음). 묶음은 장비를 만들 때 등록 (택기어 플레이트 캐리어).
 */
public final class GridLayout {
    private GridLayout() {}

    private static final Map<Item, int[][]> MAP = new IdentityHashMap<>();

    /** 장비의 칸 묶음 등록 (아이템을 만들 때 한 번) */
    public static synchronized void set(Item item, int[][] sections) { MAP.put(item, sections); }

    /** 칸 묶음 — 정하지 않았으면 격자 전체 한 묶음 */
    public static int[][] of(GearItem gi) {
        int[][] s = MAP.get(gi);
        return s != null ? s : new int[][]{{0, 0, gi.gw, gi.gh, 0, 0}};
    }

    /** 칸 묶음을 따로 정한 장비인가 (화면: 묶음마다 상자 하나로 그림 — 2026-12-20 LV-119) */
    public static boolean boxed(GearItem gi) { return MAP.containsKey(gi); }

    /** 칸 수 (묶음 칸을 다 더함) */
    public static int cells(GearItem gi) {
        int n = 0;
        for (int[] s : of(gi)) n += s[2] * s[3];
        return n;
    }

    /** 칸 (cx, cy) 가 든 묶음, 없으면 null (묶음 사이 빈 자리) */
    public static int[] sectionAt(GearItem gi, int cx, int cy) {
        for (int[] s : of(gi)) if (cx >= s[0] && cy >= s[1] && cx < s[0] + s[2] && cy < s[1] + s[3]) return s;
        return null;
    }

    /** w×h 를 (x, y) 에 놓으면 한 묶음 안에 다 들어가는지 */
    public static boolean inside(GearItem gi, int x, int y, int w, int h) {
        int[] s = sectionAt(gi, x, y);
        return s != null && x + w <= s[0] + s[2] && y + h <= s[1] + s[3];
    }
}
