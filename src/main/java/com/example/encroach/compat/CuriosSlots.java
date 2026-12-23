package com.example.encroach.compat;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

import java.lang.reflect.Method;
import java.util.Optional;

/**
 * Curios 칸 읽기 (리플렉션 — Curios 가 없으면 항상 '없음'). 칸 정의는 데이터:
 *   data/encroach/curios/slots/wrist.json (손목 = 의료 단말기 시계), data/encroach/curios/entities/player_slots.json,
 *   data/curios/tags/item/{wrist,necklace}.json (의료 단말기 → 손목, 개 호루라기 → 목걸이)
 */
public final class CuriosSlots {
    private static Boolean loaded;
    private static Method getInv, findFirst, stackOf;

    public static boolean loaded() {
        if (loaded == null) loaded = ModList.get().isLoaded("curios");
        return loaded;
    }

    /** 몸에 건 칸들 중 그 아이템 (없으면 EMPTY) */
    public static ItemStack find(LivingEntity e, Item item) {
        if (!loaded()) return ItemStack.EMPTY;
        try {
            if (getInv == null) getInv = Class.forName("top.theillusivec4.curios.api.CuriosApi").getMethod("getCuriosInventory", LivingEntity.class);
            Object o = getInv.invoke(null, e);
            Object h = o instanceof Optional<?> op ? op.orElse(null) : null;
            if (h == null) return ItemStack.EMPTY;
            if (findFirst == null) findFirst = h.getClass().getMethod("findFirstCurio", Item.class);
            Object r = findFirst.invoke(h, item);
            Object sr = r instanceof Optional<?> op2 ? op2.orElse(null) : null;
            if (sr == null) return ItemStack.EMPTY;
            if (stackOf == null) stackOf = sr.getClass().getMethod("stack");
            return (ItemStack) stackOf.invoke(sr);
        } catch (Throwable t) {
            return ItemStack.EMPTY;
        }
    }
    public static boolean has(LivingEntity e, Item item) { return !find(e, item).isEmpty(); }

    private CuriosSlots() {}
}
