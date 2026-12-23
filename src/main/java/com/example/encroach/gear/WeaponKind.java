package com.example.encroach.gear;

import com.example.encroach.EncroachMod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;

/**
 * 무기 칸 종류 (2026-12-20 장비 화면 개편, 택기어 담당) — 단축바 1 · 2 = 주무기, 3 = 보조무기, 4 = 근접무기, 5 ~ 9 = 단축키(아무거나).
 *  - 주무기: TaCZ 총(권총 빼고 전부) · 활 · 쇠뇌
 *  - 보조무기: TaCZ 권총
 *  - 근접무기: 검 · 도끼 · 삼지창 · 철퇴 · LR 택티컬 근접무기(lrtactical:melee)
 *  - 데이터 태그로 더 넣을 수 있음: encroach:gear_primary · gear_secondary · gear_melee (태그가 먼저)
 */
public enum WeaponKind {
    PRIMARY, SECONDARY, MELEE;

    public static final TagKey<Item> PRIMARY_TAG = TagKey.create(net.minecraft.core.registries.Registries.ITEM, EncroachMod.id("gear_primary"));
    public static final TagKey<Item> SECONDARY_TAG = TagKey.create(net.minecraft.core.registries.Registries.ITEM, EncroachMod.id("gear_secondary"));
    public static final TagKey<Item> MELEE_TAG = TagKey.create(net.minecraft.core.registries.Registries.ITEM, EncroachMod.id("gear_melee"));

    /** 무기 칸 수 (단축바 0 ~ 3) */
    public static final int SLOTS = 4;

    /** 아이템이 어느 무기 칸 것인지 — 무기가 아니면 null */
    public static WeaponKind of(ItemStack s) {
        if (s.isEmpty()) return null;
        if (s.is(PRIMARY_TAG)) return PRIMARY;
        if (s.is(SECONDARY_TAG)) return SECONDARY;
        if (s.is(MELEE_TAG)) return MELEE;
        if (EncroachMod.TACZ) {
            String type = TaczSize.gunType(s);
            if (type != null) return "pistol".equals(type) ? SECONDARY : PRIMARY;
        }
        Item it = s.getItem();
        if ("lrtactical:melee".equals(BuiltInRegistries.ITEM.getKey(it).toString())) return MELEE;
        if (it instanceof SwordItem || it instanceof AxeItem || it instanceof TridentItem || it instanceof MaceItem) return MELEE;
        if (it instanceof BowItem || it instanceof CrossbowItem) return PRIMARY;
        return null;
    }

    /** 단축바 칸 번호(0 ~ 8) → 무기 칸 종류, 단축키 칸(4 ~ 8)이면 null */
    public static WeaponKind ofHotbar(int hotbar) {
        return switch (hotbar) {
            case 0, 1 -> PRIMARY;
            case 2 -> SECONDARY;
            case 3 -> MELEE;
            default -> null;
        };
    }

    /** 단축바 칸에 이 아이템을 둘 수 있는가 (단축키 칸은 아무거나) */
    public static boolean fitsHotbar(int hotbar, ItemStack s) {
        WeaponKind k = ofHotbar(hotbar);
        return k == null || s.isEmpty() || of(s) == k;
    }
}
