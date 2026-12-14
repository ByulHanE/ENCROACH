package com.example.encroach.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 방독면 (12/11) — 캐러밴 상인이 쓰는 입체 반면 방독면(H 몸통 · 양 볼 필터)과 같은 모양. 머리 칸(투구 칸)에 씀.
 *  · 포자 흡입 감염(포자 꽃 · 감염 크리퍼 포자 · 마나낭갈 포자 비 · 포자 터짐)과 포자 구름 속 독 · 멀미를 막음
 *  · 막을 때마다 필터가 닳음(내구도 = 필터). 다 닳으면 아무것도 못 막고, 방독면 필터를 들고 우클릭하면 갈아 끼움
 *  · 바닐라 갑옷이 아니라서 맞아도 닳지 않고, 깨지지도 않음(필터만 0 이 됨)
 * 그리기: client.GasMaskLayer (CaravanPackLayer 의 머리 방독면 부위를 그대로 씀)
 */
public class GasMaskItem extends Item implements Equipable {
    public static final int FILTER = 1200;
    /** 막을 때 필터 소모량 */
    public static final int COST_STACK = 40, COST_CLOUD = 6;

    public GasMaskItem(Properties p) { super(p.stacksTo(1).durability(FILTER)); }

    @Override public EquipmentSlot getEquipmentSlot() { return EquipmentSlot.HEAD; }
    @Override public Holder<SoundEvent> getEquipSound() { return SoundEvents.ARMOR_EQUIP_LEATHER; }
    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) { return this.swapWithEquipmentSlot(this, l, p, h); }
    @Override public boolean isValidRepairItem(ItemStack a, ItemStack b) { return false; }

    /** 필터가 남았는가 */
    public static boolean filtered(ItemStack s) { return s.getItem() instanceof GasMaskItem && s.getDamageValue() < s.getMaxDamage() - 1; }
    /** 이 생물이 필터 남은 방독면을 쓰고 있는가 (사람 · NPC 모두) */
    public static boolean protects(LivingEntity e) { return e != null && filtered(e.getItemBySlot(EquipmentSlot.HEAD)); }
    /** 막았음 → 필터 소모. 다 닳으면 알림 */
    public static void spend(LivingEntity e, int n) {
        ItemStack s = e.getItemBySlot(EquipmentSlot.HEAD);
        if (!(s.getItem() instanceof GasMaskItem) || (e instanceof Player p && p.isCreative())) return;
        int max = s.getMaxDamage() - 1, was = s.getDamageValue();
        s.setDamageValue(Math.min(max, was + n));
        if (was < max && s.getDamageValue() >= max) {
            e.level().playSound(null, e.getX(), e.getY(), e.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.5F, 1.4F);
            if (e instanceof ServerPlayer sp) sp.displayClientMessage(Component.translatable("message.encroach.gas_mask.empty").withStyle(ChatFormatting.RED), true);
        } else if (e.getRandom().nextInt(3) == 0)
            e.level().playSound(null, e.getX(), e.getY(), e.getZ(), SoundEvents.BREEZE_IDLE_GROUND, SoundSource.PLAYERS, 0.25F, 1.8F);   // 필터 너머 쉭 하는 숨
    }

    /** 포자 · 고름 구름(AreaEffectCloud) 속 독 · 멀미: 방독면이 막음 (구름 주인이 감염체이거나 주인 없는 구름) */
    public static void onEffect(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable ev) {
        LivingEntity e = ev.getEntity();
        if (e.level().isClientSide || !protects(e)) return;
        var eff = ev.getEffectInstance().getEffect();
        if (eff != net.minecraft.world.effect.MobEffects.POISON && eff != net.minecraft.world.effect.MobEffects.CONFUSION) return;
        net.minecraft.world.entity.Entity src = ev.getEffectSource();
        if (src != null && !com.example.encroach.core.EncroachEvents.isInfected(src) && !(src instanceof net.minecraft.world.entity.AreaEffectCloud)) return;
        if (e.level().getEntitiesOfClass(net.minecraft.world.entity.AreaEffectCloud.class, e.getBoundingBox().inflate(0.5)).isEmpty()) return;   // 구름 속일 때만
        ev.setResult(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        spend(e, COST_CLOUD);
    }

    @Override
    public void appendHoverText(ItemStack st, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        int max = st.getMaxDamage() - 1, left = Math.max(0, max - st.getDamageValue());
        tip.add(Component.translatable("tooltip.encroach.gas_mask", left * 100 / max).withStyle(left > 0 ? ChatFormatting.DARK_AQUA : ChatFormatting.RED));
        tip.add(Component.translatable("tooltip.encroach.gas_mask.how").withStyle(ChatFormatting.GRAY));
    }
}
