package com.example.encroach.compat.create.electric;

import com.example.encroach.EncroachMod;
import com.example.encroach.compat.create.electric.DeviceBlock.Kind;
import com.example.encroach.core.Contamination;
import com.example.encroach.core.RedMoon;
import com.example.encroach.core.Sanity;
import com.example.encroach.food.Foods;
import com.example.encroach.item.ModItems;
import com.example.encroach.survival.Survival;
import com.example.encroach.survival.SurvivalConfig;
import com.example.encroach.survival.SurvivalState;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.Tags;

import java.util.Optional;

/**
 * 생활 · 생존 전기 기기 8종 (12/9 · 59) — 모두 '들고 클릭 = 넣기 · 빈손 클릭 = 꺼내기'.
 *  전기 정수기: 옆에 물(수원 · 물 가마솥)이 있으면 5초마다 정수 물 1칸(최대 8) · 유리병 = 정수 물 · 물 양동이 / 물병을 부어도 됨 (8 FE/t)
 *  에어컨(벽): 반경 6칸 상자 · 통 속 음식이 반만 상함 + 안에 있는 사람 지구력 회복 +30% (20 FE/t)
 *  세탁기: 오염된 물건(옷 · 장비 · 재료 · 음식 아님)을 넣으면 물 1칸 + 30초로 오염 제거 · 물은 옆 수원에서 저절로 / 물 양동이 (30 FE/t)
 *  전자레인지: 음식(화로 조리법이 있는 것)을 넣으면 빠르게 익힘 · 결과는 오염 없음 · 금속(주괴 · 조각 · 통조림)을 넣으면 불꽃 + 10초 멈춤 (60 FE/t)
 *  진공 포장기: 종이를 채워 두고 상하는 음식을 넣으면 보관 기간 2배 (4개마다 종이 1장 · 이미 포장한 것 · 다 상한 것은 안 됨) (20 FE/t)
 *  전기 주전자: 정수 물 / 물병을 넣으면 끓임(10초) → 컵라면을 들고 클릭 = 익힌 컵라면 · 빈손 클릭 = 따뜻한 차 (지구력 · 수분 · 정신력) (30 FE/t)
 *  단파 라디오: 8칸 안 사람 정신력 천천히 회복 · 붉은 달 경보 · 보급 방송을 들음 (supply.SupplyEvents — 월드 단위 보급 이벤트) · 레드스톤 = 끔 (6 FE/t)
 *  전기 그릴: 위 4칸에 모닥불 조리법 재료를 올리면 모닥불의 2배 빠르기로 구움 · 연기 적음 (40 FE/t)
 */
public final class LifeDevices {
    private LifeDevices() {}

    static final int PURIFIER_MAX = 8, WASHER_MAX = 4, KETTLE_MAX = 4, PAPER_MAX = 32;
    static final ResourceKey<net.minecraft.world.level.storage.loot.LootTable> SUPPLY = ResourceKey.create(Registries.LOOT_TABLE, EncroachMod.id("chests/acr_supply"));

    // ================================================================== 매 틱 (서버)
    static boolean tick(DeviceBE be, boolean lit) {
        Level l = be.getLevel();
        if (be.stall > 0) { be.stall--; if (be.stall == 0) be.changed(); return false; }
        return switch (be.kind) {
            case PURIFIER -> purifier(be, l, lit);
            case AIRCON -> aircon(be, l, lit);
            case WASHER -> washer(be, l, lit);
            case MICROWAVE -> microwave(be, l, lit);
            case SEALER -> sealer(be, l, lit);
            case KETTLE -> kettle(be, l, lit);
            case RADIO -> radio(be, l, lit);
            case GRILL -> grill(be, l, lit);
            default -> false;
        };
    }

    /** 옆(여섯 면)에 물 수원 · 아래 물 가마솥이 있나 */
    static boolean waterNear(Level l, BlockPos p) {
        for (Direction d : Direction.values()) if (com.example.encroach.water.FiniteWater.has(l, p.relative(d), 3)) return true;   // 유한한 물: 3칸 이상 (12/10 · 70)
        return l.getBlockState(p.below()).is(Blocks.WATER_CAULDRON);
    }
    /** 정수 한 번에 쓰는 물: 옆 물에서 2~3칸 덜어 냄, 없으면 아래 물 가마솥 한 단계 (12/10 · 70) */
    static void drawWater(Level l, BlockPos p) {
        for (Direction d : Direction.values())
            if (com.example.encroach.water.FiniteWater.has(l, p.relative(d), 3)) { com.example.encroach.water.FiniteWater.take(l, p.relative(d), l.random.nextInt(3) == 0 ? 2 : 3); return; }
        BlockState c = l.getBlockState(p.below());
        if (c.is(Blocks.WATER_CAULDRON)) net.minecraft.world.level.block.LayeredCauldronBlock.lowerFillLevel(c, l, p.below());
    }

    private static boolean purifier(DeviceBE be, Level l, boolean lit) {
        if (be.tank >= PURIFIER_MAX || !waterNear(l, be.getBlockPos())) { be.work = 0; return false; }
        if (!be.keep(8, lit)) return false;
        if (++be.work >= 100) { be.work = 0; be.tank++; drawWater(l, be.getBlockPos()); be.changed(); l.playSound(null, be.getBlockPos(), SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.3F, 1.6F); }
        return true;
    }

    private static boolean aircon(DeviceBE be, Level l, boolean lit) {
        if (l.hasNeighborSignal(be.getBlockPos())) return false;
        if (!be.keep(20, lit)) return false;
        long t = l.getGameTime();
        BlockPos c = be.getBlockPos();
        if (t % 20 == 0) {                                                                                   // 사람: 지구력 회복 +30%
            float add = (float) (SurvivalConfig.ST_REGEN_WALK.get() * 0.3);
            for (Player p : l.getEntitiesOfClass(Player.class, new AABB(c).inflate(6, 4, 6))) {
                if (!(p instanceof ServerPlayer sp)) continue;
                SurvivalState s = Survival.state(sp);
                if (s.stamina >= 0 && s.stamina < Survival.maxStamina()) { Survival.addStamina(s, add); Survival.sync(sp, s, false); }
            }
        }
        if (t % 200 == 0) {                                                                                  // 상자 속 음식: 10초 중 5초만 지난 셈
            for (BlockPos p : BlockPos.betweenClosed(c.offset(-6, -3, -6), c.offset(6, 3, 6))) {
                if (!(l.getBlockEntity(p) instanceof Container box) || l.getBlockEntity(p) instanceof DeviceBE) continue;
                boolean ch = false;
                for (int i = 0; i < box.getContainerSize(); i++) {
                    ItemStack it = box.getItem(i);
                    if (!Foods.perishable(it)) continue;
                    Foods.Fresh f = it.get(Contamination.FRESH.get());
                    if (f == null || f.made() < 0) continue;
                    it.set(Contamination.FRESH.get(), new Foods.Fresh(Math.min(t, f.made() + 100), f.bonus(), f.aged()));
                    ch = true;
                }
                if (ch) box.setChanged();
            }
        }
        return true;
    }

    private static boolean washer(DeviceBE be, Level l, boolean lit) {
        if (be.tank < WASHER_MAX && l.getGameTime() % 40 == 0 && waterNear(l, be.getBlockPos())) { be.tank++; be.changed(); }
        if (be.slot.isEmpty() || be.done) return false;
        if (be.tank <= 0 && be.work == 0) return false;
        if (!be.keep(30, lit)) return false;
        if (be.work == 0) { be.tank--; be.changed(); }
        if (++be.work >= 600) {
            be.slot.remove(Contamination.CONTAMINATED.get());
            be.work = 0; be.done = true; be.changed();
            l.playSound(null, be.getBlockPos(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 0.6F, 1.4F);
            return false;
        }
        if (be.work % 30 == 0) l.playSound(null, be.getBlockPos(), SoundEvents.BOAT_PADDLE_WATER, SoundSource.BLOCKS, 0.3F, 0.8F);
        return true;
    }

    static int microTime(ItemStack s) { return 100 + 40 * s.getCount(); }
    private static boolean microwave(DeviceBE be, Level l, boolean lit) {
        if (be.slot.isEmpty() || be.done) return false;
        if (!be.keep(60, lit)) return false;
        if (++be.work >= microTime(be.slot)) {
            Optional<ItemStack> out = cooked(l, be.slot, RecipeType.SMELTING);
            if (out.isPresent()) {
                ItemStack r = out.get().copy();
                r.setCount(Math.min(r.getMaxStackSize(), r.getCount() * be.slot.getCount()));
                r.remove(Contamination.CONTAMINATED.get());
                be.slot = r;
            }
            be.work = 0; be.done = true; be.changed();
            l.playSound(null, be.getBlockPos(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 0.8F, 2.0F);
            return false;
        }
        return true;
    }

    static int sealTime(ItemStack s) { return 20 + 10 * s.getCount(); }
    static int paperFor(ItemStack s) { return (s.getCount() + 3) / 4; }
    private static boolean sealer(DeviceBE be, Level l, boolean lit) {
        if (be.slot.isEmpty() || be.done || be.paper < paperFor(be.slot)) return false;
        if (!be.keep(20, lit)) return false;
        if (++be.work >= sealTime(be.slot)) {
            seal(be.slot, l.getGameTime());
            be.paper -= paperFor(be.slot);
            be.work = 0; be.done = true; be.changed();
            l.playSound(null, be.getBlockPos(), SoundEvents.PISTON_CONTRACT, SoundSource.BLOCKS, 0.4F, 1.8F);
            return false;
        }
        return true;
    }
    /** 보관 기간 2배: 보너스 +100 (지난 시간은 그대로) */
    static void seal(ItemStack s, long now) {
        Foods.Fresh f = s.get(Contamination.FRESH.get());
        int b = f == null ? 0 : f.bonus();
        int nb = b + 100;
        if (f == null) { s.set(Contamination.FRESH.get(), new Foods.Fresh(now, nb, 0F)); return; }
        if (f.made() >= 0) s.set(Contamination.FRESH.get(), new Foods.Fresh(f.made(), nb, 0F));
        else s.set(Contamination.FRESH.get(), new Foods.Fresh(-1, nb, f.aged() * (1F + b / 100F) / (1F + nb / 100F)));
    }
    static boolean sealed(ItemStack s) { Foods.Fresh f = s.get(Contamination.FRESH.get()); return f != null && f.bonus() >= 100; }

    private static boolean kettle(DeviceBE be, Level l, boolean lit) {
        if (be.tank <= 0 || be.hot >= KETTLE_MAX) { be.work = 0; return false; }
        if (!be.keep(30, lit)) return false;
        if (++be.work >= 200) {
            be.work = 0; be.tank--; be.hot++; be.changed();
            l.playSound(null, be.getBlockPos(), SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.6F, 1.5F);
        }
        return true;
    }

    private static boolean radio(DeviceBE be, Level l, boolean lit) {
        BlockPos c = be.getBlockPos();
        if (!be.switchOn || l.hasNeighborSignal(c)) { be.newsAt = 0; return false; }                    // 우클릭으로 끔 · 레드스톤 = 끔 (12/10 · 75)
        if (!be.keep(6, lit)) return false;
        long t = l.getGameTime();
        if (t % 200 == 0) for (Player p : l.getEntitiesOfClass(Player.class, new AABB(c).inflate(8))) Sanity.add(p, 0.5);
        if (RedMoon.active() && !be.moonSaid) { be.moonSaid = true; say(l, c, Component.translatable("message.encroach.life.radio_moon").withStyle(ChatFormatting.RED)); }
        if (!RedMoon.active()) be.moonSaid = false;
        com.example.encroach.supply.SupplyEvents.radio(l, c);                                         // 보급 이벤트 수신 (12/9 · 63, 월드에 한 번에 하나)
        if (l instanceof ServerLevel sl) com.example.encroach.radio.RadioNews.tick(be, sl, c);       // 여러 가지 소식 (12/10 · 75)
        if (t % 100 == 0 && l.random.nextInt(3) == 0) l.playSound(null, c, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 0.15F, 0.5F + l.random.nextFloat());
        return true;
    }
    private static void say(Level l, BlockPos c, Component m) {
        for (Player p : l.getEntitiesOfClass(Player.class, new AABB(c).inflate(48))) p.sendSystemMessage(Component.literal("♪ ").append(m));
    }

    private static boolean grill(DeviceBE be, Level l, boolean lit) {
        boolean any = false;
        for (int i = 0; i < 4; i++) if (!be.grill[i].isEmpty() && recipe(l, be.grill[i], RecipeType.CAMPFIRE_COOKING).isPresent()) any = true;
        if (!any || !be.keep(40, lit)) return false;
        for (int i = 0; i < 4; i++) {
            ItemStack g = be.grill[i];
            if (g.isEmpty()) continue;
            Optional<RecipeHolder<CampfireCookingRecipe>> r = recipe(l, g, RecipeType.CAMPFIRE_COOKING);
            if (r.isEmpty()) continue;
            if (++be.grillT[i] >= Math.max(20, r.get().value().getCookingTime() / 2)) {
                ItemStack out = r.get().value().assemble(new SingleRecipeInput(g), l.registryAccess()).copy();
                out.remove(Contamination.CONTAMINATED.get());
                be.grill[i] = out; be.grillT[i] = 0; be.changed();
                l.playSound(null, be.getBlockPos(), SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.6F, 1.2F);
            }
        }
        return true;
    }

    // ================================================================== 조리법
    @SuppressWarnings("unchecked")
    static <T extends net.minecraft.world.item.crafting.Recipe<SingleRecipeInput>> Optional<RecipeHolder<T>> recipe(Level l, ItemStack s, RecipeType<T> type) {
        return l.getRecipeManager().getRecipeFor(type, new SingleRecipeInput(s), l);
    }
    static Optional<ItemStack> cooked(Level l, ItemStack s, RecipeType<? extends net.minecraft.world.item.crafting.AbstractCookingRecipe> type) {
        var r = l.getRecipeManager().getRecipeFor((RecipeType<net.minecraft.world.item.crafting.AbstractCookingRecipe>) type, new SingleRecipeInput(s), l);
        return r.map(h -> h.value().assemble(new SingleRecipeInput(s), l.registryAccess())).filter(o -> !o.isEmpty() && o.has(DataComponents.FOOD));
    }
    static boolean metal(ItemStack s) {
        return s.is(Tags.Items.INGOTS) || s.is(Tags.Items.NUGGETS) || s.is(Tags.Items.RAW_MATERIALS) || s.is(Contamination.SEALED)
                || s.is(Items.IRON_SWORD) || s.is(Items.IRON_SHOVEL) || s.is(Items.SHEARS) || s.is(Items.BUCKET) || s.is(Items.CHAIN);
    }
    static boolean waterBottle(ItemStack s) { return s.is(Items.POTION) && s.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.WATER); }

    // ================================================================== 손으로 쓰기
    /** 클라이언트: 팔 휘두를지만 (대충) */
    static boolean couldUse(DeviceBE be, ItemStack st) {
        return switch (be.kind) {
            case PURIFIER -> st.is(Items.GLASS_BOTTLE) || st.is(Items.WATER_BUCKET) || waterBottle(st);
            case WASHER -> st.is(Items.WATER_BUCKET) || (be.slot.isEmpty() && Contamination.isContaminated(st));
            case MICROWAVE -> be.slot.isEmpty();
            case SEALER -> st.is(Items.PAPER) || be.slot.isEmpty();
            case KETTLE -> st.is(ModItems.PURIFIED_WATER.get()) || waterBottle(st) || st.getItem().builtInRegistryHolder().key().location().getPath().equals("cup_noodle");
            case GRILL -> true;
            default -> false;
        };
    }

    static boolean useItem(DeviceBE be, Player p, InteractionHand h, ItemStack st) {
        Level l = be.getLevel();
        BlockPos pos = be.getBlockPos();
        switch (be.kind) {
            case PURIFIER -> {
                if (st.is(Items.GLASS_BOTTLE)) {
                    if (be.tank < 1) return msg(p, "purifier_empty");
                    be.tank--; give(p, h, st, new ItemStack(ModItems.PURIFIED_WATER.get())); snd(l, pos, SoundEvents.BOTTLE_FILL); be.changed(); return true;
                }
                if (st.is(Items.WATER_BUCKET) && be.tank <= PURIFIER_MAX - 4) { be.tank += 4; give(p, h, st, new ItemStack(Items.BUCKET)); snd(l, pos, SoundEvents.BUCKET_EMPTY); be.changed(); return true; }
                if (waterBottle(st) && be.tank < PURIFIER_MAX) { be.tank++; give(p, h, st, new ItemStack(Items.GLASS_BOTTLE)); snd(l, pos, SoundEvents.BOTTLE_EMPTY); be.changed(); return true; }
                return false;
            }
            case WASHER -> {
                if (st.is(Items.WATER_BUCKET) && be.tank < WASHER_MAX) { be.tank = WASHER_MAX; give(p, h, st, new ItemStack(Items.BUCKET)); snd(l, pos, SoundEvents.BUCKET_EMPTY); be.changed(); return true; }
                if (!be.slot.isEmpty()) return msg(p, "busy");
                if (!Contamination.isContaminated(st) || st.has(DataComponents.FOOD)) return msg(p, "washer_no");
                be.slot = st.split(Math.min(st.getCount(), 16)); be.work = 0; be.done = false; be.changed(); snd(l, pos, SoundEvents.ARMOR_EQUIP_LEATHER.value()); return true;
            }
            case MICROWAVE -> {
                if (!be.slot.isEmpty()) return msg(p, "busy");
                if (metal(st)) {                                                                              // 금속 = 불꽃 + 10초 멈춤 (넣지 않음)
                    be.stall = 200; be.work = 0; be.changed();
                    if (l instanceof ServerLevel sl) sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + .5, pos.getY() + .35, pos.getZ() + .5, 30, .25, .15, .25, .2);
                    l.playSound(null, pos, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 0.8F, 1.6F);
                    return msg(p, "micro_metal");
                }
                if (cooked(l, st, RecipeType.SMELTING).isEmpty()) return msg(p, "micro_no");
                be.slot = st.split(Math.min(st.getCount(), 8)); be.work = 0; be.done = false; be.changed(); snd(l, pos, SoundEvents.WOODEN_TRAPDOOR_CLOSE); return true;
            }
            case SEALER -> {
                if (st.is(Items.PAPER)) {
                    int n = Math.min(st.getCount(), PAPER_MAX - be.paper);
                    if (n <= 0) return msg(p, "sealer_paper_full");
                    be.paper += n; if (!p.getAbilities().instabuild) st.shrink(n); be.changed(); snd(l, pos, SoundEvents.BOOK_PAGE_TURN); return true;
                }
                if (!be.slot.isEmpty()) return msg(p, "busy");
                if (!Foods.perishable(st)) return msg(p, "sealer_no");
                if (sealed(st)) return msg(p, "sealer_already");
                if (Foods.age(st, l.getGameTime()) >= 1F) return msg(p, "sealer_spoiled");
                be.slot = st.split(Math.min(st.getCount(), 16)); be.work = 0; be.done = false; be.changed(); snd(l, pos, SoundEvents.WOODEN_TRAPDOOR_CLOSE);
                if (be.paper < paperFor(be.slot)) msg(p, "sealer_need_paper");
                return true;
            }
            case KETTLE -> {
                if ((st.is(ModItems.PURIFIED_WATER.get()) || waterBottle(st)) && be.tank + be.hot < KETTLE_MAX) {
                    be.tank++; give(p, h, st, new ItemStack(Items.GLASS_BOTTLE)); snd(l, pos, SoundEvents.BOTTLE_EMPTY); be.changed(); return true;
                }
                if (st.getItem().builtInRegistryHolder().key().location().equals(EncroachMod.id("cup_noodle"))) {
                    if (be.hot < 1) return msg(p, "kettle_cold");
                    var cookedNoodle = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(EncroachMod.id("cooked_cup_noodle"));
                    be.hot--; give(p, h, st, new ItemStack(cookedNoodle)); snd(l, pos, SoundEvents.BUCKET_EMPTY); be.changed(); return true;
                }
                return false;
            }
            case GRILL -> {
                if (recipe(l, st, RecipeType.CAMPFIRE_COOKING).isEmpty()) return false;
                for (int i = 0; i < 4; i++) if (be.grill[i].isEmpty()) {
                    be.grill[i] = st.split(1); be.grillT[i] = 0; be.changed(); snd(l, pos, SoundEvents.WOOD_PLACE); return true;
                }
                return msg(p, "grill_full");
            }
            default -> { return false; }
        }
    }

    static boolean useEmpty(DeviceBE be, Player p) {
        Level l = be.getLevel();
        BlockPos pos = be.getBlockPos();
        switch (be.kind) {
            case RADIO -> {                                                                             // 우클릭 = 켜기 · 끄기 (12/10 · 75)
                be.switchOn = !be.switchOn; be.newsAt = 0; be.changed();
                l.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.5F, be.switchOn ? 1.3F : 0.9F);
                return msg(p, be.switchOn ? "radio_on" : "radio_off");
            }
            case WASHER, MICROWAVE, SEALER -> {
                if (be.slot.isEmpty()) return false;
                if (!be.done && be.work > 0 && !p.isShiftKeyDown()) return msg(p, "working");        // 도는 중엔 웅크려야 꺼냄
                hand(p, l, pos, be.slot); be.slot = ItemStack.EMPTY; be.work = 0; be.done = false; be.changed(); return true;
            }
            case KETTLE -> {
                if (be.hot < 1 || !p.getMainHandItem().isEmpty()) return false;
                be.hot--; be.changed();
                if (p instanceof ServerPlayer sp) {
                    SurvivalState s = Survival.state(sp);
                    Survival.addStamina(s, 25); Survival.addHydration(s, 15); Survival.sync(sp, s, true);
                    Sanity.add(sp, 4);
                }
                l.playSound(null, pos, SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.8F, 1.0F);
                return msg(p, "kettle_tea");
            }
            case GRILL -> {
                int pick = -1;
                for (int i = 0; i < 4; i++) if (!be.grill[i].isEmpty() && recipe(l, be.grill[i], RecipeType.CAMPFIRE_COOKING).isEmpty()) { pick = i; break; }   // 다 익은 것 먼저
                if (pick < 0 && p.isShiftKeyDown()) for (int i = 3; i >= 0; i--) if (!be.grill[i].isEmpty()) { pick = i; break; }
                if (pick < 0) return false;
                hand(p, l, pos, be.grill[pick]); be.grill[pick] = ItemStack.EMPTY; be.grillT[pick] = 0; be.changed(); return true;
            }
            default -> { return false; }
        }
    }

    private static void give(Player p, InteractionHand h, ItemStack held, ItemStack result) {
        if (p.getAbilities().instabuild) { if (!p.getInventory().contains(result)) p.getInventory().add(result); return; }
        held.shrink(1);
        if (held.isEmpty()) p.setItemInHand(h, result);
        else if (!p.getInventory().add(result)) p.drop(result, false);
    }
    private static void hand(Player p, Level l, BlockPos pos, ItemStack s) {
        if (!p.addItem(s)) Containers.dropItemStack(l, pos.getX() + .5, pos.getY() + .8, pos.getZ() + .5, s);
    }
    private static void snd(Level l, BlockPos p, net.minecraft.sounds.SoundEvent e) { l.playSound(null, p, e, SoundSource.BLOCKS, 0.6F, 1.0F); }
    private static boolean msg(Player p, String key) { p.displayClientMessage(Component.translatable("message.encroach.life." + key), true); return true; }

    // ================================================================== 상태 글 · 연기
    static Component status(DeviceBE be) {
        return switch (be.kind) {
            case PURIFIER -> Component.translatable("message.encroach.life.st_purifier", be.tank, PURIFIER_MAX);
            case AIRCON -> Component.translatable("message.encroach.life.st_aircon");
            case WASHER -> Component.translatable("message.encroach.life.st_washer", be.tank, WASHER_MAX, item(be.slot), pct(be.work, 600, be.done));
            case MICROWAVE -> be.stall > 0 ? Component.translatable("message.encroach.life.micro_metal")
                    : Component.translatable("message.encroach.life.st_slot", item(be.slot), pct(be.work, be.slot.isEmpty() ? 1 : microTime(be.slot), be.done));
            case SEALER -> Component.translatable("message.encroach.life.st_sealer", be.paper, item(be.slot), pct(be.work, be.slot.isEmpty() ? 1 : sealTime(be.slot), be.done));
            case KETTLE -> Component.translatable("message.encroach.life.st_kettle", be.tank, be.hot);
            case RADIO -> Component.translatable(be.switchOn ? "message.encroach.life.st_radio_on" : "message.encroach.life.st_radio_off");   // 12/10 · 75: 보급 정보는 안 보여 줌
            case GRILL -> {
                int n = 0; for (ItemStack g : be.grill) if (!g.isEmpty()) n++;
                yield Component.translatable("message.encroach.life.st_grill", n);
            }
            default -> Component.empty();
        };
    }
    private static String item(ItemStack s) { return s.isEmpty() ? "-" : s.getHoverName().getString() + " ×" + s.getCount(); }
    private static String pct(int w, int all, boolean done) { return done ? "✔" : (100 * w / Math.max(1, all)) + "%"; }

    static void particles(Kind k, BlockState s, Level l, BlockPos p, RandomSource r) {
        switch (k) {
            case KETTLE -> { if (r.nextInt(2) == 0) l.addParticle(ParticleTypes.CLOUD, p.getX() + .5 + (r.nextFloat() - .5) * .1, p.getY() + .7, p.getZ() + .35, 0, .04, 0); }
            case GRILL -> { if (r.nextInt(8) == 0) l.addParticle(ParticleTypes.SMOKE, p.getX() + .2 + r.nextFloat() * .6, p.getY() + .4, p.getZ() + .2 + r.nextFloat() * .6, 0, .02, 0); }
            case WASHER -> { if (r.nextInt(10) == 0) l.addParticle(ParticleTypes.BUBBLE_POP, p.getX() + .5, p.getY() + .5, p.getZ() + .05, 0, 0, 0); }
            case AIRCON -> { if (r.nextInt(6) == 0) { var d = Spec.rot(new net.minecraft.world.phys.Vec3(0, 0.05, -0.15), s.getValue(DeviceBlock.FACING));
                l.addParticle(ParticleTypes.SNOWFLAKE, p.getX() + .5 + d.x + (r.nextFloat() - .5) * .6, p.getY() + .5 + d.y, p.getZ() + .5 + d.z, d.x * .2, -.02, d.z * .2); } }
            case MICROWAVE -> { if (r.nextInt(12) == 0) l.addParticle(ParticleTypes.WHITE_ASH, p.getX() + .5, p.getY() + .55, p.getZ() + .5, 0, .02, 0); }
            default -> {}
        }
    }
}
