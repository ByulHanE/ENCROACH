package com.example.encroach.gear;

import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** 격자 계산 (요구 #255) — 서버 · 화면 같이 씀 */
public final class GridOps {
    private GridOps() {}

    /** 넣을 수 있는 아이템인지 (조끼 · 배낭은 안 됨) */
    public static boolean allowed(ItemStack s) { return !s.isEmpty() && !(s.getItem() instanceof GearItem); }

    /** 크기 w×h 를 (x, y) 에 놓을 수 있는지 — skip 번 아이템은 없는 셈 (−1 = 없음) */
    public static boolean fits(List<GridContents.Entry> l, int gw, int gh, int x, int y, int w, int h, int skip) {
        if (x < 0 || y < 0 || x + w > gw || y + h > gh) return false;
        for (int i = 0; i < l.size(); i++) {
            if (i == skip) continue;
            GridContents.Entry e = l.get(i);
            if (x < e.x() + e.w() && e.x() < x + w && y < e.y() + e.h() && e.y() < y + h) return false;
        }
        return true;
    }

    /** 칸 묶음(GridLayout)까지 보는 판: 한 묶음 안에 다 들어가고 겹치지 않을 때만 (2026-12-20) */
    public static boolean fits(GearItem gi, List<GridContents.Entry> l, int x, int y, int w, int h, int skip) {
        return GridLayout.inside(gi, x, y, w, h) && fits(l, gi.gw, gi.gh, x, y, w, h, skip);
    }

    /** 칸 묶음까지 보는 판 — 묶음 순서대로, 묶음 안에서 위에서 아래 · 왼쪽에서 오른쪽 */
    public static int[] findSpot(GearItem gi, List<GridContents.Entry> l, ItemStack s) {
        int[] sz = ItemSize.of(s);
        for (int r = 0; r < 2; r++) {
            int w = r == 0 ? sz[0] : sz[1], h = r == 0 ? sz[1] : sz[0];
            if (r == 1 && w == h) break;
            for (int[] sec : GridLayout.of(gi))
                for (int y = sec[1]; y + h <= sec[1] + sec[3]; y++) for (int x = sec[0]; x + w <= sec[0] + sec[2]; x++)
                    if (fits(l, gi.gw, gi.gh, x, y, w, h, -1)) return new int[]{x, y, r};
        }
        return null;
    }

    /** 칸 묶음까지 보는 판 (insert 와 같음) */
    public static ItemStack insert(List<GridContents.Entry> l, GearItem gi, ItemStack s, boolean simulate) {
        return insert(l, gi.gw, gi.gh, gi, s, simulate);
    }

    public static ItemStack insert(List<GridContents.Entry> l, int gw, int gh, ItemStack s, boolean simulate) {
        return insert(l, gw, gh, null, s, simulate);
    }

    /** 놓을 수 있는 첫 자리 {x, y, rot(0/1)} — 위에서 아래, 왼쪽에서 오른쪽, 그대로 먼저 · 안 되면 눕혀서. 없으면 null */
    public static int[] findSpot(List<GridContents.Entry> l, int gw, int gh, ItemStack s) {
        int[] sz = ItemSize.of(s);
        for (int r = 0; r < 2; r++) {
            int w = r == 0 ? sz[0] : sz[1], h = r == 0 ? sz[1] : sz[0];
            if (r == 1 && w == h) break;
            for (int y = 0; y + h <= gh; y++) for (int x = 0; x + w <= gw; x++) if (fits(l, gw, gh, x, y, w, h, -1)) return new int[]{x, y, r};
        }
        return null;
    }

    /**
     * s 를 격자에 자동으로 넣음: 먼저 같은 아이템 묶음에 합치고, 남으면 빈 자리에. l 을 고침. 돌려줌: 못 넣고 남은 것.
     */
    private static ItemStack insert(List<GridContents.Entry> l, int gw, int gh, GearItem gi, ItemStack s, boolean simulate) {
        if (!allowed(s)) return s;
        ItemStack rest = s.copy();
        for (int i = 0; i < l.size() && !rest.isEmpty(); i++) {
            GridContents.Entry e = l.get(i);
            ItemStack in = e.stack();
            if (!ItemStack.isSameItemSameComponents(in, rest)) continue;
            int room = in.getMaxStackSize() - in.getCount();
            if (room <= 0) continue;
            int n = Math.min(room, rest.getCount());
            if (!simulate) { ItemStack m = in.copy(); m.grow(n); l.set(i, e.with(m)); }
            rest.shrink(n);
        }
        while (!rest.isEmpty()) {
            int[] spot = gi != null ? findSpot(gi, l, rest) : findSpot(l, gw, gh, rest);
            if (spot == null) break;
            int n = Math.min(rest.getMaxStackSize(), rest.getCount());
            ItemStack put = rest.copyWithCount(n);
            if (simulate) { List<GridContents.Entry> c = new ArrayList<>(l); c.add(new GridContents.Entry(spot[0], spot[1], spot[2] == 1, put)); l = c; }
            else l.add(new GridContents.Entry(spot[0], spot[1], spot[2] == 1, put));
            rest.shrink(n);
        }
        return rest;
    }
}
