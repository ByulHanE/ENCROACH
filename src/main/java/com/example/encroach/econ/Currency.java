package com.example.encroach.econ;

import com.example.encroach.item.ModItems;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 잠식 경제의 화폐 — 바닐라 경제(에메랄드)와 완전히 분리.
 * 지금은 임시로 '배급표' 아이템 한 종류를 씀. 나중에 화폐를 새로 만들면 이 클래스만 바꾸면 됨
 * (상인·퀘스트 단말기는 모두 여기 네 함수로만 돈을 셈).
 */
public final class Currency {
    private Currency() {}

    public static int count(Player p) {
        int n = 0;
        for (ItemStack s : p.getInventory().items) if (s.is(ModItems.RATION_TICKET.get())) n += s.getCount();
        return n;
    }

    public static boolean take(Player p, int n) {
        if (n <= 0) return true;
        if (count(p) < n) return false;
        for (ItemStack s : p.getInventory().items) {
            if (!s.is(ModItems.RATION_TICKET.get())) continue;
            int k = Math.min(n, s.getCount()); s.shrink(k); n -= k;
            if (n == 0) break;
        }
        p.getInventory().setChanged();
        return true;
    }

    public static void give(Player p, int n) {
        while (n > 0) {
            int k = Math.min(n, 64);
            ItemStack s = new ItemStack(ModItems.RATION_TICKET.get(), k);
            if (!p.getInventory().add(s)) p.drop(s, false);
            n -= k;
        }
    }
}
