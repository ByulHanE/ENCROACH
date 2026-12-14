package com.example.encroach.compat.create.electric;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 전구 (12/8) — 내구도 = 켜져 있을 수 있는 초. 전등 · 투광등 · 감시 탐조등 · 작물 생장등에 끼워 씀.
 * 켜진 동안 1초마다 닳고(전등 · 생장등 1, 투광등 · 탐조등 2), 다 닳으면 '탄 전구' 가 되어 꺼짐 → 새 전구로 갈아 끼움.
 * 전구를 들고 우클릭 = 끼우기 (있던 전구는 돌려받음) · 웅크리고 빈손 우클릭 = 빼기.
 */
public class BulbItem extends Item {
    public static final int LIFE = 6000;                                     // 초 (전등 기준 100분)
    public final boolean burnt;
    public BulbItem(boolean burnt, Properties p) { super(p); this.burnt = burnt; }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> tip, TooltipFlag f) {
        if (burnt) { tip.add(Component.translatable("item.encroach.burnt_bulb.how").withStyle(ChatFormatting.GRAY)); return; }
        int left = s.getMaxDamage() - s.getDamageValue();
        tip.add(Component.translatable("item.encroach.light_bulb.life", left / 60, left % 60).withStyle(ChatFormatting.GRAY));
        tip.add(Component.translatable("item.encroach.light_bulb.how").withStyle(ChatFormatting.DARK_AQUA));
    }

    // ---------------------------------------------------------------- 기기 쪽에서 쓰는 도움말
    public static boolean isBulb(ItemStack s) { return s.getItem() instanceof BulbItem b && !b.burnt; }
    /** 불이 들어올 수 있는 전구인가 */
    public static boolean works(ItemStack s) { return isBulb(s) && s.getDamageValue() < s.getMaxDamage(); }
    /** 새 전구 (기기를 처음 놓을 때 하나 끼워져 있음) */
    public static ItemStack fresh() { return new ItemStack(Electric.BULB.get()); }
    /** 1초마다: wear 만큼 닳음 → 다 닳으면 탄 전구 (펑 소리 · 연기) */
    public static ItemStack wear(Level l, BlockPos p, ItemStack b, int wear) {
        if (!works(b)) return b;
        ItemStack n = b.copy();
        n.setDamageValue(Math.min(n.getMaxDamage(), n.getDamageValue() + wear));
        if (n.getDamageValue() < n.getMaxDamage()) return n;
        l.playSound(null, p, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 0.35F, 2.0F);
        if (l instanceof ServerLevel sl) sl.sendParticles(ParticleTypes.SMOKE, p.getX() + .5, p.getY() + .5, p.getZ() + .5, 6, 0.15, 0.15, 0.15, 0.01);
        return new ItemStack(Electric.BURNT_BULB.get());
    }
    /** 손으로 갈아 끼우기: 들고 있는 전구 하나를 끼우고, 있던 것(탄 전구 · 쓰던 전구)은 플레이어에게. 새로 끼워진 것을 돌려줌 */
    public static ItemStack swap(Player p, InteractionHand h, ItemStack held, ItemStack current, Level l, BlockPos pos) {
        ItemStack in = held.copyWithCount(1);
        if (!p.getAbilities().instabuild) held.shrink(1);
        if (!current.isEmpty() && !p.getInventory().add(current)) p.drop(current, false);
        l.playSound(null, pos, SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 0.5F, 1.6F);
        return in;
    }
    /** 빼기 (웅크리고 빈손) */
    public static boolean takeOut(Player p, ItemStack current, Level l, BlockPos pos) {
        if (current.isEmpty()) return false;
        if (!p.getInventory().add(current.copy())) p.drop(current.copy(), false);
        l.playSound(null, pos, SoundEvents.GLASS_HIT, SoundSource.BLOCKS, 0.5F, 1.4F);
        return true;
    }
    /** 고글 · 창에 쓸 남은 수명 % (-1 = 없음, 0 = 탐) */
    public static int percent(ItemStack s) {
        if (s.isEmpty()) return -1;
        if (!isBulb(s)) return 0;
        return Math.round(100F * (s.getMaxDamage() - s.getDamageValue()) / s.getMaxDamage());
    }
    public static Component goggleLine(ItemStack s) {
        int pc = percent(s);
        return Component.literal("    ").append(pc < 0 ? Component.translatable("goggles.encroach.bulb.none").withStyle(ChatFormatting.RED)
                : pc == 0 ? Component.translatable("goggles.encroach.bulb.burnt").withStyle(ChatFormatting.RED)
                : Component.translatable("goggles.encroach.bulb.life", pc).withStyle(pc < 15 ? ChatFormatting.GOLD : ChatFormatting.GRAY));
    }
}
