package com.example.encroach.econ;

import com.example.encroach.entity.npc.PmcEntity;
import com.example.encroach.network.EconPayloads;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * 상인 거래. 값은 모두 {@link Currency}(지금은 배급표)로 셈 — 바닐라 에메랄드 거래와 섞이지 않음.
 *  - 대피소 배급소(상인 0): 식량·약·생활 물자를 팔고, 잡동사니(썩은 살점·뼈·실·가죽 등)를 사 줌. 품목 고정, 재고만 매일 채움
 *  - 떠돌이 고물상(상인 1): 쓸 만한 장비를 무작위 5~7가지 팔고 귀금속을 비싸게 사 줌. 매일 품목이 바뀜
 */
public final class Trades {
    private Trades() {}

    public static final class Offer {
        public ItemStack item; public int price; public boolean sell; public int stock, max;
        Offer(ItemStack item, int price, boolean sell, int max) { this.item = item; this.price = price; this.sell = sell; this.max = max; this.stock = max; }
    }

    private static ItemStack st(String id, int n) {
        if ("encroach:frying_pan".equals(id)) {                                   // LR 있으면 근접무기 프라이팬 (요리 겸용, 요구 #305)
            Item m = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("lrtactical", "melee"));
            if (m != Items.AIR) {
                ItemStack p = new ItemStack(m, n);
                net.minecraft.nbt.CompoundTag t = new net.minecraft.nbt.CompoundTag(); t.putString("MeleeWeaponId", "encroach_gun:frying_pan");
                p.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(t));
                return p;
            }
        }
        Item it = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
        return it == Items.AIR ? ItemStack.EMPTY : new ItemStack(it, n);
    }
    /** 다른 곳(탄 등급 등)에서 만든 물건을 그대로 올림 */
    public static void addStack(List<Offer> l, ItemStack s, int price, boolean sell, int stock) {
        if (!s.isEmpty()) l.add(new Offer(s, price, sell, stock));
    }
    static void add(List<Offer> l, String id, int n, int price, boolean sell, int stock) {
        ItemStack s = st(id, n);
        if (!s.isEmpty()) l.add(new Offer(s, price, sell, stock));
    }

    /** 표에서 n 개를 무작위로 골라 넣음 (id, 개수, 값, 재고) — 값은 ±1 들쭉날쭉 */
    private static void pick(List<Offer> l, String[][] pool, int n, boolean sell, RandomSource r) {
        List<String[]> p = new ArrayList<>(List.of(pool));
        for (int i = 0; i < n && !p.isEmpty(); i++) {
            String[] o = p.remove(r.nextInt(p.size()));
            int price = Math.max(1, Integer.parseInt(o[2]) + (Integer.parseInt(o[2]) >= 4 ? r.nextInt(3) - 1 : 0));
            add(l, o[0], Integer.parseInt(o[1]), price, sell, Integer.parseInt(o[3]));
        }
    }

    /** 상인 종류(0 배급소, 1 고물상)에 맞는 물건 목록 */
    public static List<Offer> roll(int kind, RandomSource r) {
        List<Offer> l = new ArrayList<>();
        if (kind == 0) {                                                         // 배급소: 매일(마크 하루) 품목을 무작위로 새로 고름 (12/7)
            String[][] food = {{"minecraft:bread", "3", "2", "12"}, {"minecraft:baked_potato", "4", "2", "10"}, {"minecraft:cooked_beef", "2", "3", "8"},
                    {"minecraft:dried_kelp", "8", "1", "12"}, {"encroach:canned_beans", "2", "3", "10"}, {"encroach:canned_tuna", "2", "3", "8"},
                    {"encroach:canned_meat", "1", "3", "6"}, {"encroach:hardtack", "4", "2", "10"}, {"encroach:bottled_water", "3", "2", "12"},
                    {"encroach:cup_noodle", "2", "2", "8"}, {"encroach:mre", "1", "6", "4"}, {"encroach:instant_ramen", "2", "2", "10"},
                    {"encroach:canned_peaches", "2", "4", "4"}, {"encroach:energy_bar", "3", "4", "6"},
                    {"encroach:canned_tomato_soup", "2", "3", "8"}, {"encroach:canned_beef_stew", "1", "4", "6"}, {"encroach:canned_herring", "2", "3", "8"},
                    {"encroach:canned_duck_pate", "1", "4", "4"}, {"encroach:beef_jerky", "2", "3", "6"}, {"encroach:milk_carton", "1", "2", "6"},
                    {"encroach:canned_green_tea", "2", "2", "8"}, {"encroach:cola", "2", "2", "8"}};                       // 12/7 추가 음식
            String[][] cook = {{"encroach:camp_stove", "1", "15", "2"}, {"encroach:butane_canister", "1", "4", "6"}, {"encroach:rice_bag", "1", "3", "6"},
                    {"encroach:flour_bag", "1", "3", "4"}, {"encroach:cooking_oil", "1", "2", "6"}, {"encroach:onion", "3", "1", "8"}};
            String[][] world = {{"garlic", "3", "1"}, {"green_onion", "3", "1"}, {"tomato", "3", "1"}, {"tofu", "2", "1"}, {"kimchi", "2", "2"},   // 세계 요리 재료
                    {"cheese", "2", "2"}, {"soy_sauce", "1", "2"}, {"vinegar", "1", "2"}, {"mala_sauce", "1", "3"}, {"chunjang", "1", "3"},
                    {"glass_noodles", "1", "2"}, {"dry_pasta", "1", "2"}, {"lettuce", "2", "1"}, {"bok_choy", "2", "1"}, {"potato_starch", "1", "2"}};
            String[][] misc = {{"encroach:mycelium_suppressant", "1", "8", "4"}, {"encroach:antidote", "1", "20", "2"}, {"minecraft:torch", "16", "2", "8"},
                    {"minecraft:arrow", "16", "4", "6"}, {"minecraft:iron_ingot", "2", "5", "6"}, {"encroach:purified_water", "2", "3", "6"}};
            String[][] buy = {{"minecraft:rotten_flesh", "16", "1", "10"}, {"encroach:empty_can", "8", "1", "10"}, {"minecraft:bone", "8", "1", "10"},
                    {"minecraft:string", "8", "1", "8"}, {"minecraft:leather", "4", "2", "8"}, {"minecraft:wheat", "16", "1", "8"},
                    {"minecraft:iron_ingot", "4", "3", "6"}, {"encroach:screamer_vocal_sac", "1", "12", "2"}, {"encroach:amalgam_heart", "1", "15", "2"}};
            pick(l, food, 5 + r.nextInt(3), false, r);
            pick(l, cook, 2 + r.nextInt(2), false, r);
            List<String[]> wp = new ArrayList<>(List.of(world));
            for (int i = 0, n = 3 + r.nextInt(3); i < n && !wp.isEmpty(); i++) {
                String[] o = wp.remove(r.nextInt(wp.size()));
                add(l, "encroach:" + o[0], Integer.parseInt(o[1]), Integer.parseInt(o[2]), false, 5);
            }
            pick(l, misc, 2 + r.nextInt(2), false, r);
            String[][] seeds = new String[com.example.encroach.farming.Farming.VEG.length][];                // 채소 씨앗 2~3가지 (농사, 12/7)
            for (int i = 0; i < seeds.length; i++) seeds[i] = new String[]{"encroach:" + com.example.encroach.farming.Farming.VEG[i] + "_seeds", "4", "2", "6"};
            pick(l, seeds, 2 + r.nextInt(2), false, r);
            if (r.nextFloat() < 0.35F) add(l, "encroach:water_purifier", 1, 22, false, 1);
            if (r.nextFloat() < 0.3F) add(l, "minecraft:golden_apple", 1, 30, false, 1);
            pick(l, buy, 4 + r.nextInt(2), true, r);
            if (com.example.encroach.EncroachMod.TACZ) com.example.encroach.compat.AmmoGrade.offers(l, r, 0);     // 일반탄 (12/7)
        } else {
            String[][] pool = {
                    {"minecraft:compass", "1", "6"}, {"minecraft:iron_axe", "1", "8"}, {"minecraft:crossbow", "1", "12"}, {"minecraft:shield", "1", "10"},
                    {"minecraft:lantern", "2", "3"}, {"minecraft:gunpowder", "4", "4"}, {"minecraft:spyglass", "1", "10"}, {"minecraft:ender_pearl", "1", "15"},
                    {"minecraft:leather_chestplate", "1", "6"}, {"minecraft:iron_helmet", "1", "14"}, {"minecraft:cooked_porkchop", "3", "3"},
                    {"encroach:regen_stimulant", "1", "25"}, {"encroach:mycelium_suppressant", "1", "9"}, {"minecraft:map", "1", "4"},
                    {"encroach:energy_drink", "2", "4"}, {"encroach:chocolate_bar", "3", "3"}, {"encroach:canned_peaches", "2", "4"},
                    {"encroach:mre", "2", "10"}, {"encroach:energy_bar", "3", "4"}, {"encroach:camp_stove", "1", "12"},
                    {"encroach:cooking_pot", "1", "8"}, {"encroach:frying_pan", "1", "8"}, {"encroach:butane_canister", "2", "7"}, {"encroach:sausage", "3", "4"},
                    {"encroach:hot_rod", "2", "5"}, {"encroach:vodka", "1", "8"}, {"encroach:whiskey", "1", "10"}, {"encroach:canned_beer", "3", "4"},   // 12/7
                    {"encroach:beef_jerky", "3", "4"}, {"encroach:canned_duck_pate", "2", "5"}};
            List<String[]> p = new ArrayList<>(List.of(pool));
            int n = 5 + r.nextInt(3);
            for (int i = 0; i < n && !p.isEmpty(); i++) {
                String[] o = p.remove(r.nextInt(p.size()));
                int price = Integer.parseInt(o[2]);
                price = Math.max(1, price + r.nextInt(3) - 1);                     // 고물상은 값이 들쭉날쭉
                add(l, o[0], Integer.parseInt(o[1]), price, false, 1 + r.nextInt(3));
            }
            if (r.nextFloat() < 0.45F) {                                       // 고물상 뒷주머니: 전투용 인젝터 1~2종 (비쌈)
                String[][] inj = {{"rush", "18"}, {"ironhide", "22"}, {"nighteye", "14"}, {"sapper", "14"}, {"vessel", "24"},
                        {"heatsink", "18"}, {"abyss", "16"}, {"berserk", "32"}, {"wraith", "35"}, {"leap", "16"}};
                List<String[]> q = new ArrayList<>(List.of(inj));
                for (int i = 0, n2 = 1 + r.nextInt(2); i < n2; i++) {
                    String[] o = q.remove(r.nextInt(q.size()));
                    add(l, "encroach:injector_" + o[0], 1, Integer.parseInt(o[1]) + r.nextInt(5) - 2, false, 1);
                }
            }
            if (r.nextFloat() < 0.3F) {                                        // 고물상 뒷주머니: 아티팩트 1개 (12/7) — 현실 장비 70% · 변이 유물 30%
                boolean anom = r.nextFloat() < 0.3F;
                String id = anom ? com.example.encroach.artifact.Artifacts.randomAnomaly(r) : com.example.encroach.artifact.Artifacts.randomReal(r);
                add(l, "encroach:" + id, 1, anom ? 30 + r.nextInt(11) : 12 + r.nextInt(7), false, 1);
            }
            if (com.example.encroach.EncroachMod.TACZ) com.example.encroach.compat.AmmoGrade.offers(l, r, 1);     // 철갑탄 · 조잡한 탄 (12/7)
            add(l, "minecraft:gold_ingot", 2, 3, true, 6);
            add(l, "minecraft:diamond", 1, 15, true, 3);
            add(l, "minecraft:redstone", 16, 2, true, 6);
            add(l, "minecraft:coal", 16, 1, true, 8);
            add(l, "minecraft:emerald", 1, 2, true, 8);                          // 옛날 돈은 헐값에 받아 줌
        }
        return l;
    }

    public static ListTag save(List<Offer> l, HolderLookup.Provider reg) {
        ListTag t = new ListTag();
        for (Offer o : l) {
            CompoundTag c = new CompoundTag();
            c.put("Item", o.item.save(reg));
            c.putInt("Price", o.price); c.putBoolean("Sell", o.sell); c.putInt("Stock", o.stock); c.putInt("Max", o.max);
            t.add(c);
        }
        return t;
    }

    public static List<Offer> load(ListTag t, HolderLookup.Provider reg) {
        List<Offer> l = new ArrayList<>();
        for (int i = 0; i < t.size(); i++) {
            CompoundTag c = t.getCompound(i);
            ItemStack s = ItemStack.parseOptional(reg, c.getCompound("Item"));
            if (s.isEmpty()) continue;
            Offer o = new Offer(s, c.getInt("Price"), c.getBoolean("Sell"), c.getInt("Max"));
            o.stock = c.getInt("Stock");
            l.add(o);
        }
        return l;
    }

    /** 마크 하루(24000틱)가 지나면 두 상인 모두 품목을 무작위로 새로 고름 (12/7) */
    private static void refresh(PmcEntity t) {
        long day = t.level().getDayTime() / 24000L;
        int kind = kind(t);
        if (kind == 2 && !t.offers.isEmpty()) return;                           // 캐러밴: 장마다 한 번 고른 품목 그대로 (다 팔리면 끝)
        if (t.offersDay == day && !t.offers.isEmpty()) return;
        t.offers.clear(); t.offers.addAll(roll(kind, t.getRandom()));
        t.offersDay = day;
    }

    /** 상인 종류: 0 배급소 · 1 고물상 · 2 캐러밴 */
    static int kind(PmcEntity t) { return Math.floorMod(t.variant(), PmcEntity.Role.TRADER.variants); }
    /** 이 손님이 내는 값 — 캐러밴에서 습격을 막아 준 사람은 이번 장 할인 */
    static int price(ServerPlayer p, PmcEntity t, Offer o) {
        if (o.sell) return o.price;
        float mul = com.example.encroach.rep.Reputation.level(p).priceMul();          // 국가 세력 평판: 불신 +25% · 신뢰 −10% · 동료 −20%
        if (kind(t) == 2) mul *= (100 - com.example.encroach.caravan.CaravanEvents.discount(p)) / 100F;
        return mul == 1F ? o.price : Math.max(1, Math.round(o.price * mul));
    }

    public static void open(ServerPlayer p, PmcEntity t) {
        refresh(t);
        CompoundTag d = new CompoundTag();
        d.putString("Name", Component.Serializer.toJson(t.getDisplayName(), p.registryAccess()));
        d.putInt("Kind", kind(t));
        d.putInt("Wallet", Currency.count(p));
        List<Offer> shown = t.offers;
        if (kind(t) == 2 && com.example.encroach.caravan.CaravanEvents.discount(p) > 0 || com.example.encroach.rep.Reputation.level(p).priceMul() != 1F) {
            shown = new ArrayList<>();
            for (Offer o : t.offers) { Offer c = new Offer(o.item, price(p, t, o), o.sell, o.max); c.stock = o.stock; shown.add(c); }
        }
        d.put("Offers", save(shown, p.registryAccess()));
        PacketDistributor.sendToPlayer(p, new EconPayloads.TradeOpen(t.getId(), d));
    }

    /** 손님이 목록의 한 줄을 누름 */
    public static void act(ServerPlayer p, int entityId, int index) {
        if (!(p.level().getEntity(entityId) instanceof PmcEntity t) || t.role != PmcEntity.Role.TRADER || !t.isAlive() || t.distanceTo(p) > 7) return;
        if (index < 0 || index >= t.offers.size()) return;
        Offer o = t.offers.get(index);
        if (o.stock <= 0) { p.displayClientMessage(Component.translatable("trader.encroach.sold_out"), true); open(p, t); return; }
        if (!o.sell) {
            if (!Currency.take(p, price(p, t, o))) {
                p.displayClientMessage(Component.translatable("trader.encroach.no_money"), true);
                if (kind(t) == 2) com.example.encroach.caravan.CaravanEvents.line(t, "poor");
                open(p, t); return;
            }
            if (kind(t) == 2 && t.getRandom().nextInt(3) == 0) com.example.encroach.caravan.CaravanEvents.line(t, "thanks");
            ItemStack give = o.item.copy();
            if (!p.getInventory().add(give)) p.drop(give, false);
        } else {
            int have = 0;
            for (ItemStack s : p.getInventory().items) if (ItemStack.isSameItem(s, o.item)) have += s.getCount();
            if (have < o.item.getCount()) { p.displayClientMessage(Component.translatable("trader.encroach.no_item"), true); open(p, t); return; }
            int need = o.item.getCount();
            for (ItemStack s : p.getInventory().items) {
                if (!ItemStack.isSameItem(s, o.item)) continue;
                int k = Math.min(need, s.getCount()); s.shrink(k); need -= k;
                if (need == 0) break;
            }
            Currency.give(p, o.price);
        }
        o.stock--;
        t.tradeUntil = t.level().getGameTime() + 200;
        p.level().playSound(null, t.blockPosition(), SoundEvents.VILLAGER_TRADE, SoundSource.NEUTRAL, 0.5F, 0.8F);
        open(p, t);
    }
}
