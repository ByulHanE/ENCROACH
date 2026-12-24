package com.example.encroach.food;

import com.example.encroach.core.Contamination;
import com.example.encroach.item.ModItems;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 음식 부패 (좀보이드식).
 *  - 신선식품(설정 perishables 목록의 음식 — 바닐라·다른 모드 음식 포함)에는 '만든 시각'이 붙음 (encroach:fresh). 처음 가방에 들어올 때 찍힘
 *    상자에서 나온 음식은 이미 얼마간 묵은 상태(aged)로 찍힐 수 있음 (루트 함수 encroach:age_food)
 *  - 보관 기간의 60%가 지나면 '시들함'(영양 −25%), 다 지나면 '상한 ○○'(먹으면 식중독)으로 바뀜
 *  - 통조림·포장 식품처럼 목록에 없는 음식은 상하지 않음
 *  만든 시각은 일정 단위로 묶어서(stampBucket) 비슷한 때 얻은 같은 음식끼리는 겹쳐짐
 */
public final class Foods {
    private Foods() {}

    /** 만든 시각(made, -1 = 아직 안 찍힘), 보관 기간 보너스(bonus, +%), 찍힐 때 이미 지난 비율(aged) */
    public record Fresh(long made, int bonus, float aged) {
        public static final Codec<Fresh> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.LONG.optionalFieldOf("made", -1L).forGetter(Fresh::made),
                Codec.INT.optionalFieldOf("bonus", 0).forGetter(Fresh::bonus),
                Codec.FLOAT.optionalFieldOf("aged", 0F).forGetter(Fresh::aged)).apply(i, Fresh::new));
        public static final StreamCodec<ByteBuf, Fresh> STREAM = StreamCodec.composite(
                ByteBufCodecs.VAR_LONG, Fresh::made, ByteBufCodecs.VAR_INT, Fresh::bonus, ByteBufCodecs.FLOAT, Fresh::aged, Fresh::new);
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(ModConfigEvent.Loading.class, e -> reset());
        modBus.addListener(ModConfigEvent.Reloading.class, e -> reset());
        NeoForge.EVENT_BUS.addListener(Foods::onTick);
        NeoForge.EVENT_BUS.addListener(Foods::onEat);
        NeoForge.EVENT_BUS.addListener(Foods::onTooltip);
    }

    // ================================================================== 설정값
    private static Map<Item, Double> LIFE;

    private static synchronized void reset() { LIFE = null; }

    private static synchronized Map<Item, Double> life() {
        if (LIFE == null) {
            Map<Item, Double> m = new HashMap<>();
            try {
                for (String s : FoodConfig.PERISHABLES.get()) {
                    String[] kv = s.split("=", 2);
                    Item it = BuiltInRegistries.ITEM.get(ResourceLocation.parse(kv[0].trim()));
                    double days = Double.parseDouble(kv[1].trim());
                    if (it != Items.AIR && days > 0) m.put(it, days);
                }
            } catch (Exception ignored) {}
            LIFE = m;
        }
        return LIFE;
    }

    // ================================================================== 신선도
    public static boolean perishable(ItemStack s) { return !s.isEmpty() && FoodConfig.ENABLED.get() && life().containsKey(s.getItem()); }

    /** 이 묶음의 보관 기간(틱). 상하지 않으면 0 */
    public static long lifeTicks(ItemStack s) {
        if (!perishable(s)) return 0;
        Fresh f = s.get(Contamination.FRESH.get());
        double k = 1.0 + (f == null ? 0 : f.bonus()) / 100.0;
        return Math.max(1, (long) (life().get(s.getItem()) * FoodConfig.DAY_TICKS.get() * k));
    }

    /** 지난 비율 0~ (1 이상 = 상함) */
    public static float age(ItemStack s, long now) {
        long life = lifeTicks(s);
        if (life <= 0) return 0;
        Fresh f = s.get(Contamination.FRESH.get());
        if (f == null) return 0;
        if (f.made() < 0) return f.aged();
        return Math.max(0, (now - f.made()) / (float) life);
    }

    /** 처음 가방에 들어온 음식에 만든 시각을 찍음 */
    public static void stamp(ItemStack s, long now, int bonus) {
        if (!perishable(s)) return;
        Fresh f = s.get(Contamination.FRESH.get());
        if (f != null && f.made() >= 0) return;
        float aged = f == null ? 0 : f.aged();
        int b = f == null ? bonus : Math.max(bonus, f.bonus());
        long life = (long) (life().get(s.getItem()) * FoodConfig.DAY_TICKS.get() * (1.0 + b / 100.0));
        long bucket = FoodConfig.BUCKET.get();
        long made = now - (long) (aged * life);
        made = Math.floorDiv(made, bucket) * bucket;
        s.set(Contamination.FRESH.get(), new Fresh(made, b, 0F));
    }

    /** 상한 음식으로 바꿈 (개수 유지, 원래 이름 기억) */
    public static ItemStack spoil(ItemStack s) {
        ItemStack r = new ItemStack(ModItems.SPOILED_FOOD.get(), s.getCount());
        r.set(Contamination.SPOILED_FROM.get(), BuiltInRegistries.ITEM.getKey(s.getItem()));
        return r;
    }

    // ================================================================== 이벤트
    /** 가방 검사: 찍기 + 다 지난 것은 상한 음식으로 */
    private static void onTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % FoodConfig.CHECK_EVERY.get() != 0 || !FoodConfig.ENABLED.get()) return;
        long now = p.level().getGameTime();
        Inventory inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (!perishable(s)) continue;
            stamp(s, now, 0);
            if (age(s, now) >= 1.0F) inv.setItem(i, spoil(s));
        }
    }

    /** 시든 음식은 덜 차고, 상한 음식(또는 다 지난 음식)은 식중독 */
    private static void onEat(LivingEntityUseItemEvent.Finish e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        ItemStack s = e.getItem();
        FoodProperties fp = s.getFoodProperties(p);
        if (fp == null) return;
        boolean spoiled = s.is(ModItems.SPOILED_FOOD.get());
        float a = spoiled ? 1 : age(s, p.level().getGameTime());
        if (perishable(s) && a >= 1.0F) spoiled = true;
        if (spoiled) {
            if (p.getRandom().nextDouble() < FoodConfig.SPOILED_POISON.get()) Contamination.startPoisoning(p);
        } else if (perishable(s) && a >= FoodConfig.STALE_AT.get()) {
            double cut = 1.0 - FoodConfig.STALE_FOOD.get();
            FoodData fd = p.getFoodData();
            fd.setFoodLevel(Math.max(0, fd.getFoodLevel() - (int) Math.round(fp.nutrition() * cut)));
            fd.setSaturation((float) Math.max(0, fd.getSaturationLevel() - fp.saturation() * cut));
        }
    }

    // ================================================================== 설명
    private static void onTooltip(ItemTooltipEvent e) {
        ItemStack s = e.getItemStack();
        List<Component> tip = e.getToolTip();
        if (s.is(ModItems.SPOILED_FOOD.get())) {
            tip.add(Component.translatable("tooltip.encroach.food.spoiled").withStyle(ChatFormatting.DARK_RED));
            return;
        }
        if (!perishable(s)) return;
        Player pl = e.getEntity();
        Level lv = pl != null ? pl.level() : e.getContext().level();
        if (lv == null) return;
        long now = lv.getGameTime(), life = lifeTicks(s);
        Fresh f = s.get(Contamination.FRESH.get());
        float a = age(s, now);
        long left = (long) ((1 - a) * life);
        Component t = time(left);
        if (a >= 1) tip.add(Component.translatable("tooltip.encroach.food.rotten").withStyle(ChatFormatting.RED));
        else if (a >= FoodConfig.STALE_AT.get())
            tip.add(Component.translatable("tooltip.encroach.food.stale", Math.round((1 - FoodConfig.STALE_FOOD.get()) * 100), t).withStyle(ChatFormatting.GOLD));
        else if (f == null || f.made() < 0) tip.add(Component.translatable("tooltip.encroach.food.keeps", t).withStyle(ChatFormatting.GREEN));
        else tip.add(Component.translatable("tooltip.encroach.food.fresh", t).withStyle(ChatFormatting.GREEN));
        if (f != null && f.bonus() > 0) tip.add(Component.translatable("tooltip.encroach.food.cooked", f.bonus()).withStyle(ChatFormatting.AQUA));
    }

    /** 남은 시간: 하루 이상이면 '약 N일', 아니면 '약 N시간'(게임 시간) */
    private static Component time(long ticks) {
        double day = FoodConfig.DAY_TICKS.get();
        if (ticks >= day) return Component.translatable("tooltip.encroach.food.days", String.format("%.1f", ticks / day).replace(".0", ""));
        return Component.translatable("tooltip.encroach.food.hours", Math.max(1, Math.round(ticks / day * 24)));
    }
}
