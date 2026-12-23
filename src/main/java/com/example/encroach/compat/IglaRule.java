package com.example.encroach.compat;

import com.example.encroach.entity.JavelinMissileEntity;
import com.tacz.guns.api.event.common.GunFireEvent;
import com.tacz.guns.api.item.IGun;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.LogicalSide;

/**
 * 9K38 이글라 규칙 (요구 #273): 날아다니는 대상만 잠금(클라 IglaClient — 조준 유지 1.5초) → 잠겼을 때만 사격 키로 발사.
 * 발사: TaCZ 탄 대신 잠식 미사일 엔티티(JavelinMissileEntity, 이글라 표시)를 띄움 — GunFireEvent 서버 취소 → TaCZ 가 탄을 안 줄이므로 JavelinRule.spend 로 직접 한 발 씀.
 * 서버도 잠금 대상이 날아다니는지 · 사거리 · 방향을 다시 확인 (안 맞으면 미사일 없이 탄만 씀 — 클라가 막으므로 보통 안 생김).
 */
public final class IglaRule {
    private IglaRule() {}
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("encroach_gun", "igla");

    public static boolean is(ItemStack st) {
        IGun g = IGun.getIGunOrNull(st);
        return g != null && ID.equals(g.getGunId(st));
    }
    static void onFire(GunFireEvent e) {
        if (e.getLogicalSide() != LogicalSide.SERVER || !is(e.getGunItemStack())) return;
        e.setCanceled(true);
        JavelinRule.spend(e.getGunItemStack());              // 취소하면 TaCZ 가 탄을 안 줄이므로 직접 (요구 #276)
        if (e.getShooter().level() instanceof ServerLevel sl) JavelinMissileEntity.launchIgla(sl, e.getShooter());
    }
}
