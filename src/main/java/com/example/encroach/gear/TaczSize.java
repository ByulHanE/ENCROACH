package com.example.encroach.gear;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.resource.index.CommonGunIndex;
import net.minecraft.world.item.ItemStack;

/** TaCZ 총 크기 (요구 #255) — TaCZ 가 있을 때만 불림 */
final class TaczSize {
    private TaczSize() {}
    private static final net.minecraft.resources.ResourceLocation JAV_AMMO = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("encroach_gun", "javelin_missile");
    private static final net.minecraft.resources.ResourceLocation IGLA = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("encroach_gun", "igla");
    private static final net.minecraft.resources.ResourceLocation IGLA_AMMO = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("encroach_gun", "igla_missile");
    private static final net.minecraft.resources.ResourceLocation M79 = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("encroach_gun", "m79");
    private static final net.minecraft.resources.ResourceLocation PIPE_SHOTGUN = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("encroach_gun", "pipe_shotgun");
    /** TaCZ 총 종류 (pistol · smg · rifle …), 총이 아니면 null — 무기 칸 나누기 (WeaponKind) */
    static String gunType(ItemStack s) {
        IGun g = IGun.getIGunOrNull(s);
        if (g == null) return null;
        return TimelessAPI.getCommonGunIndex(g.getGunId(s)).map(CommonGunIndex::getType).orElse("rifle");
    }

    static int[] of(ItemStack s) {
        IGun g = IGun.getIGunOrNull(s);
        if (g == null) {                                                     // 재블린 미사일 발사관 (탄약이지만 긺) 5×1
            com.tacz.guns.api.item.IAmmo a = com.tacz.guns.api.item.IAmmo.getIAmmoOrNull(s);
            if (a != null && JAV_AMMO.equals(a.getAmmoId(s))) return new int[]{5, 1};
            if (a != null && IGLA_AMMO.equals(a.getAmmoId(s))) return new int[]{6, 1};          // 이글라 미사일 발사관 6×1 (요구 #273)
            return null;
        }
        if (com.example.encroach.compat.JavelinRule.ID.equals(g.getGunId(s))) return new int[]{6, 2};   // 재블린 6×2 (요구 #263)
        if (M79.equals(g.getGunId(s))) return new int[]{4, 2};                                          // M79 4×2 (요구 #271)
        if (IGLA.equals(g.getGunId(s))) return new int[]{7, 2};                                         // 이글라 7×2 (요구 #273)
        if (PIPE_SHOTGUN.equals(g.getGunId(s))) return new int[]{2, 2};                                 // 사제 파이프 샷건 2×2 (요구 #278, 권총 손잡이 포함)
        String t = TimelessAPI.getCommonGunIndex(g.getGunId(s)).map(CommonGunIndex::getType).orElse("rifle");
        return switch (t) {
            case "pistol" -> new int[]{2, 1};
            case "smg" -> new int[]{3, 2};
            case "shotgun", "rifle" -> new int[]{4, 2};
            case "dmr", "sniper", "mg", "rpg" -> new int[]{5, 2};
            default -> new int[]{4, 2};
        };
    }
}
