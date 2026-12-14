package com.example.encroach.compat.create.electric;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** 전선 절단기 (12/8): 기기의 단자를 오른쪽 클릭 → 그 단자에 꽂힌 전선을 떼어 전선 아이템으로 돌려받음 */
public class WireCutterItem extends Item {
    public WireCutterItem(Properties p) { super(p); }

    @Override
    public InteractionResult useOn(UseOnContext c) {
        ElecNode n = Electric.nodeAt(c.getLevel(), c.getClickedPos());
        if (n == null) return InteractionResult.PASS;
        if (c.getLevel().isClientSide) return InteractionResult.SUCCESS;
        WireItem.Hit h = WireItem.nearestPort(n, c.getClickedFace(), c.getClickLocation(), null);
        if (h == null) return InteractionResult.FAIL;
        if (h.out()) { if (n.out[h.index()] == null) return fail(c); n.drop(c.getLevel(), h.index(), true); }
        else { if (n.inFrom[h.index()] == null) return fail(c); n.dropIn(c.getLevel(), h.index(), true); }
        c.getLevel().playSound(null, c.getClickedPos(), SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 0.8F, 1.3F);
        if (c.getPlayer() != null) c.getItemInHand().hurtAndBreak(1, c.getPlayer(), net.minecraft.world.entity.LivingEntity.getSlotForHand(c.getHand()));
        return InteractionResult.SUCCESS;
    }
    private static InteractionResult fail(UseOnContext c) {
        if (c.getPlayer() != null) c.getPlayer().displayClientMessage(Component.translatable("message.encroach.elec.cut_none"), true);
        return InteractionResult.FAIL;
    }
    @Override
    public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> tip, TooltipFlag f) {
        tip.add(Component.translatable("tooltip.encroach.wire_cutter").withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
