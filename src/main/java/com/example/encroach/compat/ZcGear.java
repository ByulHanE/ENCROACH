package com.example.encroach.compat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.fml.ModList;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Optional;

/**
 * ZeroContact 장비를 ACR 대원에게 입힘 — ZeroContact 의 무장 레이더(ArmedRaider)와 같은 방식:
 *  헬멧 → 머리 칸, 방탄복 → 가슴 칸, 마스크·리그·배낭·판·전투복·완장 → Curios 칸(zc_mask, zc_rigs …).
 * ZeroContact·Curios 클래스는 리플렉션으로만 부르므로 두 모드가 없으면 그냥 아무것도 안 입음(오류 없음).
 */
public final class ZcGear {
    public static final String[] CURIO_SLOTS = {"zc_uniform_top", "zc_uniform_pants", "zc_front_plate", "zc_back_plate", "zc_rigs", "zc_backpack", "zc_mask", "zc_armband"};
    private static Boolean loaded;
    private static Method getInv, setCurio, getFirst;

    public static boolean loaded() {
        if (loaded == null) loaded = ModList.get().isLoaded("zerocontact") && ModList.get().isLoaded("curios");
        return loaded;
    }

    public static ItemStack stack(String id) {
        if (id == null) return ItemStack.EMPTY;
        Item it = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id.contains(":") ? id : "zerocontact:" + id));
        return it == Items.AIR ? ItemStack.EMPTY : new ItemStack(it);
    }

    /** 장비 한 벌을 입힘. gear: 칸 이름 → ZeroContact 아이템 id (head, chest 는 일반 갑옷 칸) */
    public static void equip(Mob mob, Map<String, String> gear) {
        if (!loaded()) return;
        for (Map.Entry<String, String> e : gear.entrySet()) {
            ItemStack s = stack(e.getValue());
            if (s.isEmpty()) continue;
            switch (e.getKey()) {
                case "head" -> { mob.setItemSlot(EquipmentSlot.HEAD, s); mob.setDropChance(EquipmentSlot.HEAD, 0.0F); }
                case "chest" -> { mob.setItemSlot(EquipmentSlot.CHEST, s); mob.setDropChance(EquipmentSlot.CHEST, 0.0F); }
                default -> setCurio(mob, e.getKey(), s);
            }
        }
    }

    /** Curios 칸에 넣기: CuriosApi.getCuriosInventory(entity).ifPresent(h -> h.setEquippedCurio(slot, 0, stack)) */
    public static void setCurio(LivingEntity e, String slot, ItemStack s) {
        try {
            Object h = handler(e);
            if (h == null) return;
            if (setCurio == null) setCurio = h.getClass().getMethod("setEquippedCurio", String.class, int.class, ItemStack.class);
            setCurio.invoke(h, slot, 0, s);
        } catch (Throwable ignored) {}
    }

    /** 죽을 때 장비를 떨구지 않게: Curios 칸을 모두 비움 (일반 갑옷 칸은 떨굼 확률 0) */
    public static void strip(LivingEntity e) {
        if (!loaded()) return;
        for (String s : CURIO_SLOTS) setCurio(e, s, ItemStack.EMPTY);
    }

    /** 그리기용: 그 칸에 든 아이템 (ZeroContact 의 EventUtil.getCuriosStackFirst) */
    public static ItemStack get(LivingEntity e, String slot) {
        if (!loaded()) return ItemStack.EMPTY;
        try {
            if (getFirst == null) getFirst = Class.forName("net.zerocontact.events.EventUtil").getMethod("getCuriosStackFirst", LivingEntity.class, String.class);
            Object r = getFirst.invoke(null, e, slot);
            return r instanceof ItemStack s ? s : ItemStack.EMPTY;
        } catch (Throwable t) { return ItemStack.EMPTY; }
    }

    /** 방독면(연막 속에서 기침 안 함) */
    public static boolean gasMask(LivingEntity e) {
        ItemStack m = get(e, "zc_mask");
        if (m.isEmpty()) return false;
        String p = BuiltInRegistries.ITEM.getKey(m.getItem()).getPath();
        return p.equals("mask_m50") || p.equals("mask_pmk2") || p.equals("mask_zk") || p.equals("mask_mp5");
    }

    private static Object handler(LivingEntity e) throws Exception {
        if (getInv == null) getInv = Class.forName("top.theillusivec4.curios.api.CuriosApi").getMethod("getCuriosInventory", LivingEntity.class);
        Object o = getInv.invoke(null, e);
        return o instanceof Optional<?> op ? op.orElse(null) : null;
    }

    private ZcGear() {}
}
