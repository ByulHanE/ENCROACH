package com.example.encroach.compat;

import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.entity.ShootResult;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.builder.GunItemBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

/**
 * ACR 대원이 TaCZ 총을 실제로 쏘게 하는 부분 (TaCZ 가 있을 때만 불러옴).
 * 몹은 플레이어처럼 접속 때 사수 데이터가 초기화되지 않으므로 총을 쥘 때 initialData() 를 직접 불러야 함
 * (ZeroContact 무장 레이더와 같은 방식). 총알은 무한(더미 탄약): 탄창이 비면 TaCZ 재장전 → 그래도 안 차면 직접 채움.
 */
public final class TaczPmc {
    public static ItemStack makeGun(String id, int ammo) { return makeGun(id, ammo, java.util.Map.of(), null); }

    /** 부착물까지 단 총: att 키 = scope / muzzle / grip / laser / stock (TaCZ 기본 총기팩 id) */
    public static ItemStack makeGun(String id, int ammo, java.util.Map<String, String> att, net.minecraft.core.HolderLookup.Provider reg) {
        GunItemBuilder b = GunItemBuilder.create().setId(ResourceLocation.parse(id)).setAmmoCount(ammo).setAmmoInBarrel(true);
        for (java.util.Map.Entry<String, String> e : att.entrySet()) {
            com.tacz.guns.api.item.attachment.AttachmentType t = switch (e.getKey()) {
                case "scope" -> com.tacz.guns.api.item.attachment.AttachmentType.SCOPE;
                case "muzzle" -> com.tacz.guns.api.item.attachment.AttachmentType.MUZZLE;
                case "grip" -> com.tacz.guns.api.item.attachment.AttachmentType.GRIP;
                case "laser" -> com.tacz.guns.api.item.attachment.AttachmentType.LASER;
                case "stock" -> com.tacz.guns.api.item.attachment.AttachmentType.STOCK;
                default -> null;
            };
            if (t != null && e.getValue() != null) b.putAttachment(t, ResourceLocation.parse(e.getValue()));
        }
        ItemStack s;
        try {
            s = reg != null ? b.build(reg) : GunItemBuilder.create().setId(ResourceLocation.parse(id)).setAmmoCount(ammo).setAmmoInBarrel(true).build();
        } catch (Throwable t) {                                    // 부착물 때문에 실패하면 맨 총이라도
            s = GunItemBuilder.create().setId(ResourceLocation.parse(id)).setAmmoCount(ammo).setAmmoInBarrel(true).build();
        }
        IGun g = IGun.getIGunOrNull(s);
        if (g != null) { g.setMaxDummyAmmoAmount(s, 9999); g.setDummyAmmoAmount(s, 9999); }
        return s;
    }

    public static boolean isGun(ItemStack s) { return IGun.getIGunOrNull(s) != null; }

    /** 사수 데이터 초기화 + 손에 든 총 꺼내기 (스폰·월드 불러오기·총 다시 들 때) */
    public static void draw(Mob mob) {
        IGunOperator op = IGunOperator.fromLivingEntity(mob);
        op.initialData();
        op.draw(mob::getMainHandItem);
    }

    /**
     * 지금 바라보는 방향으로 한 발. 결과:
     *  0 = 쐈음, 1 = 기다림(쿨다운·꺼내는 중·노리쇠), 2 = 탄창 빔(재장전 시작), 3 = 실패(원인은 lastFail)
     */
    public static int shoot(Mob mob, float pitch, float yaw) {
        IGunOperator op = IGunOperator.fromLivingEntity(mob);
        ShootResult r = op.shoot(() -> pitch, () -> yaw);
        lastFail = r.name();
        switch (r) {
            case SUCCESS -> { return 0; }
            case COOL_DOWN, IS_DRAWING, IS_BOLTING, IS_RELOADING -> { return 1; }
            case NEED_BOLT -> { op.bolt(); return 1; }
            case NOT_DRAW -> { draw(mob); return 1; }
            case NO_AMMO -> {
                op.reload();
                return 2;
            }
            case UNKNOWN_FAIL, NETWORK_FAIL -> { draw(mob); return 3; }      // 사수 데이터가 꼬임 → 다시 초기화
            default -> { return 3; }                                         // 질주 중, 과열, 이벤트 취소, 없는 총 …
        }
    }
    public static String lastFail = "";

    /** 재장전이 끝나지 않으면 강제로 탄창을 채우고 약실에도 한 발 */
    public static void refill(Mob mob, int ammo) {
        ItemStack s = mob.getMainHandItem();
        IGun g = IGun.getIGunOrNull(s);
        if (g == null) return;
        if (g.getCurrentAmmoCount(s) <= 0) g.setCurrentAmmoCount(s, Math.max(1, ammo));
        g.setBulletInBarrel(s, true);
        g.setDummyAmmoAmount(s, 9999);
    }

    public static int ammo(Mob mob) {
        ItemStack s = mob.getMainHandItem();
        IGun g = IGun.getIGunOrNull(s);
        return g == null ? 0 : g.getCurrentAmmoCount(s);
    }

    public static void aim(Mob mob, boolean on) { IGunOperator.fromLivingEntity(mob).aim(on); }
    /** 플레이어가 TaCZ 총으로 조준 중인가 (빠른 달리기 막기 — 요구 #234) */
    public static boolean aiming(net.minecraft.world.entity.LivingEntity e) { var op = IGunOperator.fromLivingEntity(e); return op.getSynIsAiming() || op.getSynAimingProgress() > 0.1F; }

    private TaczPmc() {}
}
