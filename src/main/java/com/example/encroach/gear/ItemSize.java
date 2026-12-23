package com.example.encroach.gear;

import com.example.encroach.EncroachMod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.*;

/**
 * 아이템 크기 (격자 칸 수: 너비 × 높이, 눕히면 바뀜) — 요구 #255. 타르코프식: 무기 · 방어구는 크고 탄약 · 소모품은 1칸.
 * TaCZ 총: 권총 2×1 · 기관단총 3×2 · 돌격소총 4×2 · 산탄총 4×2 · 지정사수 5×2 · 저격 5×2 · 기관총 5×2 · 발사기 5×2. 탄약 · 부착물 1×1.
 * 바닐라: 검 1×3 · 도구 1×2 · 활 1×3 · 쇠뇌 3×2 · 삼지창 1×4 · 방패 2×3 · 투구 2×2 · 갑옷 3×3 · 바지 2×3 · 신발 2×2 · 겉날개 2×3. 나머지 1×1.
 */
public final class ItemSize {
    private ItemSize() {}
    private static final int[] ONE = {1, 1};

    public static int[] of(ItemStack s) {
        if (s.isEmpty()) return ONE;
        Item it = s.getItem();
        if (EncroachMod.TACZ) { int[] t = TaczSize.of(s); if (t != null) return t; }
        int[] melee = meleeSize(s); if (melee != null) return melee;
        int[] med = medSize(s); if (med != null) return med;
        if (it instanceof GearItem g) return g.foldedSize();
        if (it instanceof SwordItem) return new int[]{1, 3};
        if (it instanceof DiggerItem) return new int[]{1, 2};
        if (it instanceof BowItem) return new int[]{1, 3};
        if (it instanceof CrossbowItem) return new int[]{3, 2};
        if (it instanceof TridentItem) return new int[]{1, 4};
        if (it instanceof ShieldItem) return new int[]{2, 3};
        if (it instanceof ElytraItem) return new int[]{2, 3};
        if (it instanceof ArmorItem a) return switch (a.getType()) {
            case HELMET -> new int[]{2, 2};
            case CHESTPLATE, BODY -> new int[]{3, 3};
            case LEGGINGS -> new int[]{2, 3};
            case BOOTS -> new int[]{2, 2};
        };
        if (it instanceof MaceItem) return new int[]{1, 2};
        String ns = BuiltInRegistries.ITEM.getKey(it).getNamespace();
        if ("encroach".equals(ns) && it == com.example.encroach.item.ModItems.FLAMETHROWER.get()) return new int[]{4, 2};
        return ONE;
    }

    /** 잠식 의료품 (lrtactical:consumable + ConsumableId encroach_gun:*) — 요구 #304 */
    private static int[] medSize(ItemStack s) {
        if (!"lrtactical:consumable".equals(BuiltInRegistries.ITEM.getKey(s.getItem()).toString())) return null;
        net.minecraft.world.item.component.CustomData cd = s.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        String id = cd == null ? "" : cd.copyTag().getString("ConsumableId");
        return switch (id) {
            case "encroach_gun:tourniquet", "encroach_gun:hemostatic" -> new int[]{1, 2};     // 접은 지혈대 19cm · 주입기 21cm
            case "encroach_gun:splint" -> new int[]{1, 3};                                    // 고정 부목 30cm
            default -> null;                                                                   // 붕대 2종 · 알루미늄 부목 = 1칸
        };
    }

    /** LR Tactical 근접무기 (lrtactical:melee + custom_data MeleeWeaponId) — 요구 #286. 모드 클래스를 부르지 않고 아이템 이름 · 데이터만 봄. */
    private static int[] meleeSize(ItemStack s) {
        if (!"lrtactical:melee".equals(BuiltInRegistries.ITEM.getKey(s.getItem()).toString())) return null;
        net.minecraft.world.item.component.CustomData cd = s.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        String id = cd == null ? "" : cd.copyTag().getString("MeleeWeaponId");
        return switch (id) {
            case "encroach_gun:wood_plank", "lrtactical:baseball_bat" -> new int[]{1, 4};   // 각목 · 방망이 (약 80cm)
            case "encroach_gun:fire_axe" -> new int[]{2, 4};                                // 소방도끼 (머리 폭 34cm, 요구 #294)
            case "encroach_gun:katana" -> new int[]{1, 4};                                  // 카타나 (약 100cm, 가늘고 긺)
            case "encroach_gun:shovel" -> new int[]{2, 5};                                  // 삽 (약 123cm, 날 폭 23cm)
            case "encroach_gun:road_sign" -> new int[]{3, 5};                               // 도로 표지판 (약 143cm, 판 지름 60cm)
            case "encroach_gun:wood_club", "encroach_gun:pipe_club", "encroach_gun:riot_baton" -> new int[]{1, 3};   // 곤봉 3종 (약 56~60cm)
            case "encroach_gun:expandable_baton" -> new int[]{1, 2};                        // 삼단봉 (접으면 23cm)
            case "encroach_gun:box_cutter" -> new int[]{1, 1};                              // 근접무기 12종 (요구 #305)
            case "encroach_gun:sashimi", "encroach_gun:cleaver", "encroach_gun:claw_hammer", "encroach_gun:pipe_wrench", "encroach_gun:sickle" -> new int[]{1, 2};
            case "encroach_gun:machete" -> new int[]{1, 3};
            case "encroach_gun:frying_pan" -> new int[]{2, 3};
            case "encroach_gun:boxing_gloves" -> new int[]{2, 2};
            case "encroach_gun:sledgehammer" -> new int[]{2, 5};
            case "encroach_gun:pitchfork" -> new int[]{2, 6};
            case "encroach_gun:wood_spear" -> new int[]{1, 6};
            case "lrtactical:dagger" -> new int[]{1, 2};
            case "lrtactical:karambit" -> new int[]{1, 1};
            default -> new int[]{1, 3};
        };
    }
}
