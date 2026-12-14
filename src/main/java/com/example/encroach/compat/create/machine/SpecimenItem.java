package com.example.encroach.compat.create.machine;

import com.example.encroach.core.EncroachEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * 감염 조직 표본 · 감염체 분석 보고서 (12/8).
 *  표본: 플레이어가 감염체를 잡으면 15 % (보스 100 %) 로 떨어짐 — 어떤 감염체인지 기억함.
 *  보고서: 조직 분석기(Create)로 표본 + 종이를 분석해 만듦 — 체력 · 공격력(실제 수치) 과 약점 · 저항 · 대응법을 보여 줌.
 */
public class SpecimenItem extends Item {
    public final boolean report;
    public SpecimenItem(boolean report, Properties p) { super(p); this.report = report; }

    public static ResourceLocation of(ItemStack s) { return s.get(Machines.SPECIMEN.get()); }
    static String key(ResourceLocation id) { return "report.encroach." + id.getPath(); }

    @Override
    public Component getName(ItemStack s) {
        ResourceLocation id = of(s);
        if (id == null) return super.getName(s);
        EntityType<?> t = BuiltInRegistries.ENTITY_TYPE.get(id);
        return Component.translatable(getDescriptionId() + ".of", t.getDescription());
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> tip, TooltipFlag f) {
        ResourceLocation id = of(s);
        if (id == null) return;
        if (!report) { tip.add(Component.translatable("tooltip.encroach.infected_tissue").withStyle(ChatFormatting.DARK_AQUA)); return; }
        EntityType<?> t = BuiltInRegistries.ENTITY_TYPE.get(id);
        @SuppressWarnings("unchecked")
        var sup = DefaultAttributes.hasSupplier(t) ? DefaultAttributes.getSupplier((EntityType<? extends LivingEntity>) t) : null;
        if (sup != null) {
            double hp = sup.hasAttribute(Attributes.MAX_HEALTH) ? sup.getBaseValue(Attributes.MAX_HEALTH) : 0;
            double atk = sup.hasAttribute(Attributes.ATTACK_DAMAGE) ? sup.getBaseValue(Attributes.ATTACK_DAMAGE) : 0;
            double arm = sup.hasAttribute(Attributes.ARMOR) ? sup.getBaseValue(Attributes.ARMOR) : 0;
            double spd = sup.hasAttribute(Attributes.MOVEMENT_SPEED) ? sup.getBaseValue(Attributes.MOVEMENT_SPEED) : 0;
            tip.add(Component.translatable("report.encroach.stats", fmt(hp), fmt(atk), fmt(arm), String.format("%.2f", spd)).withStyle(ChatFormatting.GRAY));
        }
        String k = key(id);
        Language lang = Language.getInstance();
        if (!lang.has(k + ".weak")) { tip.add(Component.translatable("report.encroach.unknown").withStyle(ChatFormatting.DARK_GRAY)); return; }
        tip.add(Component.translatable("report.encroach.h.weak").withStyle(ChatFormatting.RED).append(Component.translatable(k + ".weak").withStyle(ChatFormatting.WHITE)));
        if (lang.has(k + ".resist")) tip.add(Component.translatable("report.encroach.h.resist").withStyle(ChatFormatting.BLUE).append(Component.translatable(k + ".resist").withStyle(ChatFormatting.WHITE)));
        if (lang.has(k + ".tip")) tip.add(Component.translatable("report.encroach.h.tip").withStyle(ChatFormatting.GOLD).append(Component.translatable(k + ".tip").withStyle(ChatFormatting.GRAY)));
    }
    static String fmt(double v) { return v == Math.floor(v) ? String.valueOf((int) v) : String.format("%.1f", v); }

    @Override public boolean isFoil(ItemStack s) { return report && of(s) != null; }

    /** 감염체가 플레이어에게 죽으면 가끔 표본 */
    static void onDrops(net.neoforged.neoforge.event.entity.living.LivingDropsEvent e) {
        LivingEntity d = e.getEntity();
        if (d.level().isClientSide || !EncroachEvents.isInfected(d) || !(e.getSource().getEntity() instanceof Player)) return;
        boolean boss = d.getMaxHealth() >= 300;
        if (!boss && d.getRandom().nextFloat() >= 0.15F) return;
        ItemStack st = new ItemStack(Machines.TISSUE.get());
        st.set(Machines.SPECIMEN.get(), BuiltInRegistries.ENTITY_TYPE.getKey(d.getType()));
        e.getDrops().add(new ItemEntity(d.level(), d.getX(), d.getY() + 0.5, d.getZ(), st));
    }
}
