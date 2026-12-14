package com.example.encroach.compat;

import com.example.encroach.entity.JavelinMissileEntity;
import com.tacz.guns.api.event.common.GunFinishReloadEvent;
import com.tacz.guns.api.event.common.GunFireEvent;
import com.tacz.guns.api.event.common.GunFireSelectEvent;
import com.tacz.guns.api.item.IGun;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.fml.LogicalSide;

/**
 * FGM-148 재블린 규칙 (요구 #263 · #264).
 * ① 앞 덮개: 재장전이 끝나면 '탄 1 · 관에 장전 안 됨' 으로 맞춤 → 사격 키를 누르면 TaCZ 가 쏘는 대신 장전 단계(= 'bolt' 동작: 앞 덮개 벗기기)를 함
 *    → 그다음 사격 키부터 발사. 자동 장전은 끔(mixin.tacz.LocalPlayerBoltMixin) — 덮개는 손으로 벗김.
 * ② 발사: TaCZ 탄 대신 잠식 미사일 엔티티(JavelinMissileEntity)를 띄움 (GunFireEvent 취소 — 취소하면 TaCZ 가 탄을 안 줄이므로 spend 로 직접 한 발 씀, #276).
 * ③ 사격 방식 전환 키: 톱 어택 ↔ 다이렉트 (총 아이템 데이터 encroach_jav_direct).
 */
public final class JavelinRule {
    private JavelinRule() {}
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("encroach_gun", "javelin");
    private static final String MODE = "encroach_jav_direct";

    public static boolean is(ItemStack st) {
        IGun g = IGun.getIGunOrNull(st);
        return g != null && ID.equals(g.getGunId(st));
    }
    public static boolean direct(ItemStack st) {
        return st.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getBoolean(MODE);
    }
    /** 새 관인데 앞 덮개를 아직 안 벗김 (탄은 있는데 관에 장전 안 됨) */
    public static boolean capOn(ItemStack st) {
        IGun g = IGun.getIGunOrNull(st);
        return g != null && !g.hasBulletInBarrel(st) && g.getCurrentAmmoCount(st) > 0;
    }
    /** 관에 미사일이 있음 (덮개를 벗겼든 안 벗겼든) */
    public static boolean loaded(ItemStack st) {
        IGun g = IGun.getIGunOrNull(st);
        return g != null && (g.hasBulletInBarrel(st) || g.getCurrentAmmoCount(st) > 0);
    }

    static void onFinishReload(GunFinishReloadEvent e) {
        if (e.getLogicalSide() != LogicalSide.SERVER) return;
        ItemStack st = e.getGunItemStack();
        if (!is(st)) return;
        IGun g = IGun.getIGunOrNull(st);
        if (g == null) return;
        if (g.hasBulletInBarrel(st) || g.getCurrentAmmoCount(st) > 0) {    // 새 관 = 앞 덮개 씌움
            g.setBulletInBarrel(st, false);
            g.setCurrentAmmoCount(st, 1);
        }
    }

    static void onFire(GunFireEvent e) {
        if (e.getLogicalSide() != LogicalSide.SERVER || !is(e.getGunItemStack())) return;
        e.setCanceled(true);
        spend(e.getGunItemStack());
        LivingEntity shooter = e.getShooter();
        if (shooter.level() instanceof ServerLevel sl) JavelinMissileEntity.launch(sl, shooter, direct(e.getGunItemStack()));
    }

    /**
     * 탄 한 발 쓰기 (요구 #276 — 재블린 탄 무한). TaCZ 는 GunFireEvent 가 취소되면 reduceAmmoOnce 를 건너뜀
     * (ModernKineticGunScriptAPI.shootOnce: 취소 → 탄 안 줄임) → 미사일로 바꿔 쏘는 총은 직접 줄여야 함.
     * TaCZ reduceAmmoOnce 와 같게: 약실에 탄이 있으면(수동 · 폐쇄 노리쇠) 약실을 비우고, 아니면 탄창에서 한 발.
     */
    static void spend(ItemStack st) {
        IGun g = IGun.getIGunOrNull(st);
        if (g == null) return;
        if (g.hasBulletInBarrel(st)) g.setBulletInBarrel(st, false);
        else if (g.getCurrentAmmoCount(st) > 0) g.setCurrentAmmoCount(st, g.getCurrentAmmoCount(st) - 1);
    }

    static void onFireSelect(GunFireSelectEvent e) {
        ItemStack st = e.getGunItemStack();
        if (!is(st) || e.getLogicalSide() != LogicalSide.SERVER) return;
        e.setCanceled(true);
        boolean d = !direct(st);
        CustomData.update(DataComponents.CUSTOM_DATA, st, tag -> tag.putBoolean(MODE, d));
        if (e.getShooter() instanceof ServerPlayer sp) {
            sp.displayClientMessage(Component.translatable(d ? "encroach.javelin.mode_dir" : "encroach.javelin.mode_top"), true);
            sp.level().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.PLAYERS, 0.6F, 1.6F);
        }
    }
}
