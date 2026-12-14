package com.example.encroach.compat;

import com.example.encroach.EncroachConfig;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.event.common.GunShootEvent;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.resource.index.CommonGunIndex;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.LogicalSide;

/**
 * TaCZ 저격소총 규칙 (요구 #253) — 플레이어만, 설정 encroach-common.toml [tacz] sniperAimAndManualBolt.
 * ① 조준(마우스 오른쪽)해야만 쏠 수 있음: GunShootEvent 를 양쪽(클라 · 서버)에서 취소. 클라는 자기 조준 진행도, 서버는 동기화된 진행도(조금 늦어 0.5 기준).
 * ② 쏜 뒤 노리쇠 자동 당기기를 끔(mixin.tacz.LocalPlayerBoltMixin) → 약실이 빈 채로 왼쪽을 누르면 TaCZ 가 쏘는 대신 노리쇠를 당겨 장전(볼트 동작) →
 *    그다음 왼쪽부터 다시 쏨. 조준 안 해도 노리쇠는 당길 수 있음(TaCZ 가 약실 검사 → 볼트를 사격 이벤트보다 먼저 처리).
 */
public final class SniperRule {
    private SniperRule() {}

    public static boolean enabled() { return EncroachConfig.SNIPER_RULE.get(); }

    public static boolean sniper(ItemStack st) {
        IGun g = IGun.getIGunOrNull(st);
        if (g == null) return false;
        return "sniper".equals(TimelessAPI.getCommonGunIndex(g.getGunId(st)).map(CommonGunIndex::getType).orElse(""));
    }

    /** 노리쇠를 손으로 당겨야 하는지 (플레이어가 저격소총을 듦) */
    public static boolean manualBolt(Player p) { return p != null && enabled() && sniper(p.getMainHandItem()); }

    static void onShoot(GunShootEvent e) {
        if (!enabled() || !(e.getShooter() instanceof Player p) || !sniper(e.getGunItemStack())) return;
        boolean client = e.getLogicalSide() == LogicalSide.CLIENT;
        boolean aimed = client ? SniperRuleClient.aimed(p) : IGunOperator.fromLivingEntity(p).getSynAimingProgress() >= 0.5F;
        if (aimed) return;
        e.setCanceled(true);
        if (client) SniperRuleClient.hint();
    }
}
