package com.example.encroach.compat;

import com.example.encroach.mixin.tacz.KineticBulletAccess;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.entity.EntityKineticBullet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * 탄종 탄도 (12/7 · 11차) — 쏜 탄에 실제 탄의 속도 · 공기 저항 배율을 걸어 줌 (AmmoBallistics).
 * ZeroContact 가 있으면 그쪽 탄 정의(friction · gravity)가 탄도를 맡으므로 여기서는 손대지 않음.
 * 재생탄(조잡)은 쏠 때마다 속도가 ±8% 흔들림 (화약이 고르지 않음).
 * 탄이 월드에 들어가기 전(EntityJoinLevelEvent)에 바꾸므로 클라이언트에도 바뀐 값이 그대로 감.
 */
public final class AmmoFlight {
    private AmmoFlight() {}

    public static void init() {
        if (!AmmoGrade.ZC) NeoForge.EVENT_BUS.addListener(AmmoFlight::onJoin);
    }

    private static void onJoin(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide() || e.loadedFromDisk() || !(e.getEntity() instanceof EntityKineticBullet b)) return;
        if (!(b.getOwner() instanceof LivingEntity shooter)) return;
        if (b.getAmmoId() == null || !"tacz".equals(b.getAmmoId().getNamespace())) return;
        ItemStack gun = shooter.getMainHandItem();
        if (IGun.getIGunOrNull(gun) == null) return;
        float[] m = AmmoBallistics.mul(b.getAmmoId().getPath(), AmmoGrade.grade(gun));
        if (m == null) return;
        float vf = m[0], dm = m[1];
        if (AmmoGrade.grade(gun) == AmmoGrade.Grade.CRUDE) vf *= 1F + (shooter.getRandom().nextFloat() - 0.5F) * 0.16F;
        if (Math.abs(vf - 1F) > 1e-3F) {
            b.setDeltaMovement(b.getDeltaMovement().scale(vf));
            KineticBulletAccess a = (KineticBulletAccess) b;
            a.encroach$setSpeed(a.encroach$getSpeed() * vf);
        }
        if (Math.abs(dm - 1F) > 1e-3F) ((KineticBulletAccess) b).encroach$setFriction(Math.min(0.5F, ((KineticBulletAccess) b).encroach$getFriction() * dm));
    }
}
