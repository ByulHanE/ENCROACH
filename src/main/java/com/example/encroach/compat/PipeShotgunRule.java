package com.example.encroach.compat;

import com.example.encroach.EncroachConfig;
import com.tacz.guns.api.event.common.GunFireEvent;
import com.tacz.guns.api.item.IGun;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 사제 파이프 샷건 내구도 (요구 #278, SBW 수제 산탄총처럼): 쏠 때마다(서버 GunFireEvent, 취소 안 된 발) 아이템 데이터 encroach_wear +1,
 * 설정(pipeShotgunDurability, 기본 24)에 닿으면 다음 틱에 총이 부서짐 (아이템 깨지는 소리 · 조각 · 알림).
 * 사격 처리 도중 아이템을 지우지 않으려고 부수는 건 플레이어 틱에서. 툴팁에 '내구도 남은/전체'.
 */
public final class PipeShotgunRule {
    private PipeShotgunRule() {}
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("encroach_gun", "pipe_shotgun");
    /** 철관 저격총 PR-7 도 같은 규칙 (12/11, 설정 pr7Durability 기본 120) */
    public static final ResourceLocation PR7 = ResourceLocation.fromNamespaceAndPath("encroach_gun", "pr7");
    private static final String KEY = "encroach_wear";

    public static boolean is(ItemStack st) {
        IGun g = IGun.getIGunOrNull(st);
        return g != null && (ID.equals(g.getGunId(st)) || PR7.equals(g.getGunId(st)));
    }
    static int wear(ItemStack st) { return st.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt(KEY); }
    static boolean pr7(ItemStack st) { IGun g = IGun.getIGunOrNull(st); return g != null && PR7.equals(g.getGunId(st)); }
    static int max(ItemStack st) { return pr7(st) ? EncroachConfig.PR7_DURABILITY.get() : EncroachConfig.PIPE_SHOTGUN_DURABILITY.get(); }

    static void onFire(GunFireEvent e) {
        if (e.getLogicalSide() != LogicalSide.SERVER) return;
        ItemStack st = e.getGunItemStack();
        if (!is(st)) return;
        int w = wear(st) + 1;
        CustomData.update(DataComponents.CUSTOM_DATA, st, tag -> tag.putInt(KEY, w));
    }

    static void onTick(PlayerTickEvent.Post e) {
        Player p = e.getEntity();
        if (p.level().isClientSide || p.tickCount % 2 != 0) return;
        for (InteractionHand h : InteractionHand.values()) {
            ItemStack st = p.getItemInHand(h);
            if (!is(st) || wear(st) < max(st)) continue;
            if (p.level() instanceof ServerLevel sl) {
                sl.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 1.0F, 0.8F);
                sl.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.CHAIN_BREAK, SoundSource.PLAYERS, 0.8F, 0.7F);
                sl.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, st.copy()), p.getX(), p.getEyeY() - 0.3, p.getZ(), 14, 0.2, 0.15, 0.2, 0.08);
                sl.sendParticles(ParticleTypes.SMOKE, p.getX(), p.getEyeY() - 0.3, p.getZ(), 6, 0.15, 0.1, 0.15, 0.02);
            }
            p.displayClientMessage(Component.translatable(pr7(st) ? "encroach.pr7.broke" : "encroach.pipe_shotgun.broke").withStyle(ChatFormatting.RED), true);
            st.shrink(1);
        }
    }

    static void onTooltip(ItemTooltipEvent e) {
        ItemStack st = e.getItemStack();
        if (!is(st)) return;
        int mx = max(st), left = Math.max(0, mx - wear(st));
        ChatFormatting c = left * 4 <= mx ? ChatFormatting.RED : left * 2 <= mx ? ChatFormatting.YELLOW : ChatFormatting.GRAY;
        e.getToolTip().add(Component.translatable("encroach.pipe_shotgun.durability", left, mx).withStyle(c));
    }
}
