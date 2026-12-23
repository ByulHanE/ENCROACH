package com.example.encroach.compat;

import com.example.encroach.EncroachConfig;
import com.tacz.guns.api.event.common.GunReloadEvent;
import com.tacz.guns.api.event.common.GunShootEvent;
import com.tacz.guns.api.item.IGun;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.fml.LogicalSide;

/**
 * 사제총 탄 걸림 (요구 #257 · #262, 철관 카빈 PK-9).
 * 쏠 때 낮은 확률(서버)로 그 발을 취소 → 걸린 1발만 버리고(탄 −1) 총에 '걸림' 표시(아이템 데이터 encroach_jam = 걸린 시각).
 * 걸려 있는 동안은 양쪽(클라 · 서버) 모두 사격 취소 — 탄창의 나머지 탄은 그대로.
 * 푸는 법: 재장전(R) 시작 → 표시 지움 (탄창 교체 동작). 예비 탄이 없어 재장전을 못 하면 2초 뒤 방아쇠를 다시 당기면 풀리며 그 발부터 나감.
 */
public final class JamRule {
    private JamRule() {}
    public static final ResourceLocation PK9 = ResourceLocation.fromNamespaceAndPath("encroach_gun", "pk9");
    private static final String KEY = "encroach_jam";
    private static final int CLEAR_TICKS = 40;

    static boolean pk9(ItemStack st) {
        IGun g = IGun.getIGunOrNull(st);
        return g != null && PK9.equals(g.getGunId(st));
    }
    static long jamTime(ItemStack st) {
        var tag = st.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.contains(KEY) ? tag.getLong(KEY) : -1L;
    }
    static void setJam(ItemStack st, long t) {
        CustomData.update(DataComponents.CUSTOM_DATA, st, tag -> { if (t < 0) tag.remove(KEY); else tag.putLong(KEY, t); });
    }

    static void onShoot(GunShootEvent e) {
        if (!(e.getShooter() instanceof Player p)) return;
        ItemStack st = e.getGunItemStack();
        if (!pk9(st)) return;
        boolean server = e.getLogicalSide() == LogicalSide.SERVER;
        long jam = jamTime(st);
        if (jam >= 0) {
            IGun g = IGun.getIGunOrNull(st);
            boolean canReload = g != null && g.hasInventoryAmmo(p, st, true);
            long now = p.level().getGameTime();
            if (!canReload && now - jam >= CLEAR_TICKS) {          // 예비 탄 없음: 손으로 털어냄 → 이 발부터 나감
                if (server) {
                    setJam(st, -1);
                    p.level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.PLAYERS, 0.6F, 1.7F);
                }
                return;
            }
            e.setCanceled(true);
            if (!server) JamRuleClient.hint(canReload);
            return;
        }
        if (!server || !(p instanceof ServerPlayer sp)) return;
        double chance = EncroachConfig.JAM_CHANCE.get();
        if (chance <= 0 || sp.getRandom().nextDouble() >= chance) return;
        IGun g = IGun.getIGunOrNull(st);
        if (g == null) return;
        e.setCanceled(true);
        if (g.getCurrentAmmoCount(st) > 0) g.reduceCurrentAmmoCount(st);   // 걸린 1발만 버림 (나머지는 탄창에 그대로)
        setJam(st, sp.level().getGameTime());
        sp.level().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.8F, 1.6F);
        sp.displayClientMessage(Component.translatable("encroach.gun.jam"), true);
    }

    /** 재장전을 시작하면 걸림이 풀림 */
    static void onReload(GunReloadEvent e) {
        if (e.getLogicalSide() != LogicalSide.SERVER) return;
        ItemStack st = e.getGunItemStack();
        if (pk9(st) && jamTime(st) >= 0) setJam(st, -1);
    }
}
