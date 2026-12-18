package com.example.encroach.item;

import com.example.encroach.EncroachMod;
import com.example.encroach.entity.ModEntities;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EncroachMod.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, EncroachMod.MOD_ID);

    /** 주사기 약 4종 (자기 몸에 꾹 눌러 놓거나, 다른 생물을 우클릭해 놓아 줌) */
    public static final DeferredItem<AntidoteItem> MYCELIUM_SUPPRESSANT = ITEMS.register("mycelium_suppressant",
            () -> new AntidoteItem(AntidoteItem.Kind.SUPPRESSANT, new Item.Properties().stacksTo(16)));
    public static final DeferredItem<AntidoteItem> ANTIDOTE = ITEMS.register("antidote",
            () -> new AntidoteItem(AntidoteItem.Kind.ANTIDOTE, new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<AntidoteItem> CONCENTRATED_ANTIDOTE = ITEMS.register("concentrated_antidote",
            () -> new AntidoteItem(AntidoteItem.Kind.CONCENTRATED, new Item.Properties().stacksTo(8).rarity(Rarity.RARE)));
    /** 식중독 의약품: 해독 주사(전용 — 모든 단계 + 잠시 면역), 상비약품(구급약 — 1~2단계) + 재료 */
    public static final DeferredItem<AntidoteItem> DETOX_INJECTION = ITEMS.register("detox_injection",
            () -> new AntidoteItem(AntidoteItem.Kind.DETOX, new Item.Properties().stacksTo(8).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<FirstAidKitItem> FIRST_AID_KIT = ITEMS.register("first_aid_kit",
            () -> new FirstAidKitItem(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<PurifiedWaterItem> PURIFIED_WATER = ITEMS.register("purified_water",
            () -> new PurifiedWaterItem(new Item.Properties().stacksTo(16).craftRemainder(net.minecraft.world.item.Items.GLASS_BOTTLE)));
    /** 오염 감염체가 떨구는 해독 주사 재료 (몹은 시안 승인 뒤 제작 — 그때까지는 창작 모드에서만) */
    public static final DeferredItem<Item> TAINT_GLAND = ITEMS.register("taint_gland", () -> new Item(new Item.Properties().stacksTo(64)));
    /** 담즙 짐꾼이 던지는 작은 방광 (투척체 그림용, 창작 탭에 없음) */
    public static final DeferredItem<Item> BILE_BLADDER = ITEMS.register("bile_bladder", () -> new Item(new Item.Properties().stacksTo(1)));
    // ---- 전투용 인젝터 10종 (+ 다 쓴 빈 인젝터: 던져진 연출용)
    public static final DeferredItem<InjectorItem> INJECTOR_RUSH = ITEMS.register("injector_rush", InjectorItem.make(InjectorItem.Kind.RUSH));
    public static final DeferredItem<InjectorItem> INJECTOR_IRONHIDE = ITEMS.register("injector_ironhide", InjectorItem.make(InjectorItem.Kind.IRONHIDE));
    public static final DeferredItem<InjectorItem> INJECTOR_NIGHTEYE = ITEMS.register("injector_nighteye", InjectorItem.make(InjectorItem.Kind.NIGHTEYE));
    public static final DeferredItem<InjectorItem> INJECTOR_SAPPER = ITEMS.register("injector_sapper", InjectorItem.make(InjectorItem.Kind.SAPPER));
    public static final DeferredItem<InjectorItem> INJECTOR_VESSEL = ITEMS.register("injector_vessel", InjectorItem.make(InjectorItem.Kind.VESSEL));
    public static final DeferredItem<InjectorItem> INJECTOR_HEATSINK = ITEMS.register("injector_heatsink", InjectorItem.make(InjectorItem.Kind.HEATSINK));
    public static final DeferredItem<InjectorItem> INJECTOR_ABYSS = ITEMS.register("injector_abyss", InjectorItem.make(InjectorItem.Kind.ABYSS));
    public static final DeferredItem<InjectorItem> INJECTOR_BERSERK = ITEMS.register("injector_berserk", InjectorItem.make(InjectorItem.Kind.BERSERK));
    public static final DeferredItem<InjectorItem> INJECTOR_WRAITH = ITEMS.register("injector_wraith", InjectorItem.make(InjectorItem.Kind.WRAITH));
    public static final DeferredItem<InjectorItem> INJECTOR_LEAP = ITEMS.register("injector_leap", InjectorItem.make(InjectorItem.Kind.LEAP));
    public static final DeferredItem<Item> INJECTOR_SPENT = ITEMS.register("injector_spent", () -> new Item(new Item.Properties().stacksTo(1)));

    public static java.util.List<DeferredItem<InjectorItem>> injectors() {
        return java.util.List.of(INJECTOR_RUSH, INJECTOR_IRONHIDE, INJECTOR_NIGHTEYE, INJECTOR_SAPPER, INJECTOR_VESSEL,
                INJECTOR_HEATSINK, INJECTOR_ABYSS, INJECTOR_BERSERK, INJECTOR_WRAITH, INJECTOR_LEAP);
    }

    public static final DeferredItem<AntidoteItem> REGEN_STIMULANT = ITEMS.register("regen_stimulant",
            () -> new AntidoteItem(AntidoteItem.Kind.REGEN, new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    /** 잠식 측정기: 우클릭하면 지금 잠식 단계와 점수를 보여준다. */
    public static final DeferredItem<GaugeItem> GAUGE = ITEMS.register("gauge",
            () -> new GaugeItem(new Item.Properties().stacksTo(1)));
    /** 의료 단말기: 내 상태 정밀 진단 + 의약품 안내 + 질병 정보 */
    public static final DeferredItem<MedTerminalItem> MED_TERMINAL = ITEMS.register("med_terminal",
            () -> new MedTerminalItem(new Item.Properties().stacksTo(1)));
    /** 데이터칩 = 기술서 (분야·권은 아이템 데이터로) */
    public static final DeferredItem<SkillChipItem> SKILL_CHIP = ITEMS.register("skill_chip", () -> new SkillChipItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    /** 지역 지도 칩 (요구 #187): 도시 하나의 지도 — 잠식 측정기에 업로드 */
    public static final DeferredItem<MapChipItem> MAP_CHIP = ITEMS.register("map_chip", () -> new MapChipItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

    public static final DeferredItem<DeferredSpawnEggItem> INFECTED_HUMAN_EGG = ITEMS.register("infected_human_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.INFECTED_HUMAN, 0x3B4A3A, 0x8A1A1E, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> INFECTED_CRAWLER_EGG = ITEMS.register("infected_crawler_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.INFECTED_CRAWLER, 0x3B4A3A, 0x5A0A10, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HEADLESS_EGG = ITEMS.register("headless_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.HEADLESS, 0x2E4A4A, 0xB02030, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HEAD_CRAWLER_EGG = ITEMS.register("head_crawler_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.HEAD_CRAWLER, 0x5A4030, 0xD03040, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> SPLITFACE_EGG = ITEMS.register("splitface_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.SPLITFACE, 0x3C8C7C, 0xC0202C, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> SPLIT_HEAD_EGG = ITEMS.register("split_head_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.SPLIT_HEAD, 0x3C8C7C, 0x7A0A18, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> INFECTED_GOLEM_EGG = ITEMS.register("infected_golem_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.INFECTED_GOLEM, 0xC8C6BA, 0x7A1A20, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> INFECTED_CREEPER_EGG = ITEMS.register("infected_creeper_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.INFECTED_CREEPER, 0x2E705E, 0xC8566A, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> BROOD_MAGGOT_EGG = ITEMS.register("brood_maggot_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.BROOD_MAGGOT, 0xE0D2A0, 0xB04050, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> INFECTED_BAT_EGG = ITEMS.register("infected_bat_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.INFECTED_BAT, 0x2E221C, 0xC03C40, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> INFECTED_COW_EGG = ITEMS.register("infected_cow_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.INFECTED_COW, 0x4A3A2A, 0x7A1A1E, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> INFECTED_SHEEP_EGG = ITEMS.register("infected_sheep_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.INFECTED_SHEEP, 0xDAD2C8, 0x7A1A1E, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> INFECTED_HOG_EGG = ITEMS.register("infected_hog_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.INFECTED_HOG, 0xC8907E, 0x7A1A1E, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> INFECTED_WOLF_EGG = ITEMS.register("infected_wolf_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.INFECTED_WOLF, 0x6B6258, 0x7A1A1E, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> INFECTED_HORSE_EGG = ITEMS.register("infected_horse_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.INFECTED_HORSE, 0x5A4636, 0x7A1A1E, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> INFECTED_VILLAGER_EGG = ITEMS.register("infected_villager_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.INFECTED_VILLAGER, 0x8A6A4A, 0x7A1A1E, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> SOLDIER_ZOMBIE_EGG = ITEMS.register("soldier_zombie_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.SOLDIER_ZOMBIE, 0x4A5240, 0x7A1A1E, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HAZMAT_ZOMBIE_EGG = ITEMS.register("hazmat_zombie_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.HAZMAT_ZOMBIE, 0xC8B840, 0x7A1A1E, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> COMMANDER_EGG = ITEMS.register("commander_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.COMMANDER, 0x5A2E2E, 0xC89030, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> MUTANT_PILLAR_1_EGG = ITEMS.register("mutant_pillar_1_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.MUTANT_PILLAR_1, 0xB84A5A, 0x6A1420, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> MUTANT_PILLAR_2_EGG = ITEMS.register("mutant_pillar_2_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.MUTANT_PILLAR_2, 0xB84A5A, 0x6A1420, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> MUTANT_PILLAR_3_EGG = ITEMS.register("mutant_pillar_3_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.MUTANT_PILLAR_3, 0xB84A5A, 0x6A1420, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> MUTANT_PILLAR_4_EGG = ITEMS.register("mutant_pillar_4_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.MUTANT_PILLAR_4, 0xB84A5A, 0x6A1420, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> MUTANT_TUMOR_COLONY_EGG = ITEMS.register("mutant_tumor_colony_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.MUTANT_TUMOR_COLONY, 0x8A5A3A, 0x4A1A1A, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> SPORE_PUFFER_EGG = ITEMS.register("spore_puffer_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.SPORE_PUFFER, 0x5C5834, 0xC8FF6E, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> GIANT_PARASITE_EGG = ITEMS.register("giant_parasite_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.GIANT_PARASITE, 0x30221A, 0x8A7A40, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> BILE_PORTER_EGG = ITEMS.register("bile_porter_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.BILE_PORTER, 0x8C9A2A, 0x5A3A2A, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> CORPSE_GLUTTON_EGG = ITEMS.register("corpse_glutton_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.CORPSE_GLUTTON, 0x7A7270, 0x8A1E2A, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> BRISTLE_LARVA_EGG = ITEMS.register("bristle_larva_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.BRISTLE_LARVA, 0x3A2A20, 0xD6C8A0, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> TENTACLE_BINDER_EGG = ITEMS.register("tentacle_binder_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.TENTACLE_BINDER, 0x56283A, 0xB48C8C, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> GUTTED_SALMON_EGG = ITEMS.register("gutted_salmon_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.GUTTED_SALMON, 0x5C3A38, 0xCCA896, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> TIDEMAW_EGG = ITEMS.register("tidemaw_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.TIDEMAW, 0x64343E, 0xD8C8A0, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> WAILING_DOLPHIN_EGG = ITEMS.register("wailing_dolphin_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.WAILING_DOLPHIN, 0x606870, 0xDCB8DC, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> ROTMINE_TURTLE_EGG = ITEMS.register("rotmine_turtle_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.ROTMINE_TURTLE, 0x5E5A3C, 0x9FAE4A, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> MIMIC_AXOLOTL_EGG = ITEMS.register("mimic_axolotl_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.MIMIC_AXOLOTL, 0xCE96A0, 0xAA1E3C, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> ABYSSAL_ELDER_EGG = ITEMS.register("abyssal_elder_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.ABYSSAL_ELDER, 0x807E6E, 0x8E2AA0, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> INFECTED_PHANTOM_EGG = ITEMS.register("infected_phantom_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.INFECTED_PHANTOM, 0x3A4C78, 0xC04A5A, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> BROOD_CARRIER_EGG = ITEMS.register("brood_carrier_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.BROOD_CARRIER, 0x5C3034, 0xE6D8A8, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> FLESH_CHUNK_EGG = ITEMS.register("flesh_chunk_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.FLESH_CHUNK, 0x8A1A24, 0x3C8C5E, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> FLESH_AMALGAM_EGG = ITEMS.register("flesh_amalgam_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.FLESH_AMALGAM, 0x701420, 0xE6D8BC, new Item.Properties()));

    /** 군체 핵 조각: 군체의 어머니가 페이즈가 바뀔 때·죽을 때 흘림 */
    /** 나흐체러 드롭: 기생체 다리 마디(제작 재료), 깨진 광부 헬멧(낮은 확률) */
    public static final DeferredItem<net.minecraft.world.item.Item> PARASITE_LEG_SEGMENT = ITEMS.registerSimpleItem("parasite_leg_segment", new Item.Properties());
    public static final DeferredItem<net.minecraft.world.item.Item> BROKEN_MINER_HELMET = ITEMS.registerSimpleItem("broken_miner_helmet", new Item.Properties().stacksTo(1));
    // ---- 신규 3종: 로펜 · 알프 · 반려견
    public static final DeferredItem<DeferredSpawnEggItem> ROPEN_EGG = ITEMS.register("ropen_spawn_egg",
            () -> new DeferredSpawnEggItem(com.example.encroach.entity.ModEntities.ROPEN, 0x5A6A78, 0xA0283A, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> INFECTED_SPIDER_EGG = ITEMS.register("infected_spider_spawn_egg",
            () -> new DeferredSpawnEggItem(com.example.encroach.entity.ModEntities.INFECTED_SPIDER, 0x2E2620, 0xA01C2A, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> SPORE_DRIFTER_EGG = ITEMS.register("spore_drifter_spawn_egg",
            () -> new DeferredSpawnEggItem(com.example.encroach.entity.ModEntities.SPORE_DRIFTER, 0x8A6468, 0x5A1A22, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> INFECTED_PIG_EGG = ITEMS.register("infected_pig_spawn_egg",
            () -> new DeferredSpawnEggItem(com.example.encroach.entity.ModEntities.INFECTED_PIG, 0x2E2420, 0x7E6648, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> INFECTED_CHICKEN_EGG = ITEMS.register("infected_chicken_spawn_egg",
            () -> new DeferredSpawnEggItem(com.example.encroach.entity.ModEntities.INFECTED_CHICKEN, 0xD8CCB0, 0xB02030, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> TSUCHIKOROBI_EGG = ITEMS.register("tsuchikorobi_spawn_egg",
            () -> new DeferredSpawnEggItem(com.example.encroach.entity.ModEntities.TSUCHIKOROBI, 0x6B4A3A, 0xB0202A, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> ALP_MITE_EGG = ITEMS.register("alp_mite_spawn_egg",
            () -> new DeferredSpawnEggItem(com.example.encroach.entity.ModEntities.ALP_MITE, 0x5A4A38, 0x9A1A1E, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> COMPANION_DOG_EGG = ITEMS.register("companion_dog_spawn_egg",
            () -> new DeferredSpawnEggItem(com.example.encroach.entity.ModEntities.COMPANION_DOG, 0xE8DCC0, 0x8A5A2A, new Item.Properties()));
    /** 로펜 포자낭 (연구 · 연금 재료, 로펜 포자 덩어리 그림) */
    public static final DeferredItem<Item> ROPEN_SPORE_SAC = ITEMS.register("ropen_spore_sac", () -> new Item(new Item.Properties().stacksTo(64).rarity(Rarity.UNCOMMON)));
    /** 핀셋: 알프 떼는 시간 절반 · 발악 확률 절반 (내구도 32) */
    public static final DeferredItem<Item> TWEEZERS = ITEMS.register("tweezers", () -> new Item(new Item.Properties().durability(32)) {
        @Override public void appendHoverText(net.minecraft.world.item.ItemStack s, TooltipContext c, java.util.List<Component> t, net.minecraft.world.item.TooltipFlag f) {
            t.add(Component.translatable("item.encroach.tweezers.desc").withStyle(net.minecraft.ChatFormatting.GRAY)); } });
    /** 알프 사체 (연구 재료) */
    public static final DeferredItem<Item> ALP_CARCASS = ITEMS.register("alp_carcass", () -> new Item(new Item.Properties().stacksTo(64)));
    /** 수제 개 사료 (캠핑 버너 냄비): 개 · 반려 그릇. 사람이 먹으면 개밥 체기 */
    public static final DeferredItem<DogFoodItem> DOG_FOOD = ITEMS.register("dog_food", () -> new DogFoodItem(new Item.Properties().stacksTo(16)
            .food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(3).saturationModifier(0.2F).build())));
    /** 건사료 봉지: 그릇에 8회분 (상자 전리품, 제작 불가) */
    public static final DeferredItem<Item> KIBBLE_BAG = ITEMS.register("kibble_bag", () -> new Item(new Item.Properties().durability(8)) {
        @Override public void appendHoverText(net.minecraft.world.item.ItemStack s, TooltipContext c, java.util.List<Component> t, net.minecraft.world.item.TooltipFlag f) {
            t.add(Component.translatable("item.encroach.kibble_bag.desc", s.getMaxDamage() - s.getDamageValue()).withStyle(net.minecraft.ChatFormatting.GRAY)); } });
    public static final DeferredItem<net.minecraft.world.item.BlockItem> PET_BOWL = ITEMS.registerSimpleBlockItem(com.example.encroach.block.ModBlocks.PET_BOWL);
    /** 개 호루라기: 우클릭 · Curios 목걸이 칸 + 키 → 내 개들이 달려옴 */
    public static final DeferredItem<WhistleItem> WHISTLE = ITEMS.register("whistle", () -> new WhistleItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<HordeFlareItem> HORDE_FLARE = ITEMS.register("horde_flare", () -> new HordeFlareItem(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<RagParachuteItem> RAG_PARACHUTE = ITEMS.register("rag_parachute", () -> new RagParachuteItem(new Item.Properties().stacksTo(8)));

    /** 담배 한 갑 (내구도 20 = 개비 수): 라이터나 성냥을 가진 채 우클릭하면 한 개비 피움 (com.example.encroach.smoke.Smoking) */
    public static final DeferredItem<CigarettePackItem> CIGARETTE_PACK = ITEMS.register("cigarette_pack", () -> new CigarettePackItem(new Item.Properties().durability(20)));
    /** 기름 라이터 (내구도 100) · 성냥갑 (20개비): 담배 불붙이기 */
    public static final DeferredItem<Item> LIGHTER = ITEMS.register("lighter", () -> new Item(new Item.Properties().durability(100)) {
        @Override public void appendHoverText(net.minecraft.world.item.ItemStack s, TooltipContext c, java.util.List<Component> t, net.minecraft.world.item.TooltipFlag f) {
            t.add(Component.translatable("item.encroach.lighter.desc", s.getMaxDamage() - s.getDamageValue()).withStyle(net.minecraft.ChatFormatting.GRAY)); } });
    public static final DeferredItem<Item> MATCHES = ITEMS.register("matches", () -> new Item(new Item.Properties().durability(20)) {
        @Override public void appendHoverText(net.minecraft.world.item.ItemStack s, TooltipContext c, java.util.List<Component> t, net.minecraft.world.item.TooltipFlag f) {
            t.add(Component.translatable("item.encroach.matches.desc", s.getMaxDamage() - s.getDamageValue()).withStyle(net.minecraft.ChatFormatting.GRAY)); } });

    public static final DeferredItem<DeferredSpawnEggItem> NACHZEHRER_EGG = ITEMS.register("nachzehrer_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.NACHZEHRER, 0x5A5048, 0x9A1A1E, new Item.Properties()));
    public static final DeferredItem<net.minecraft.world.item.Item> COLONY_CORE_SHARD = ITEMS.registerSimpleItem("colony_core_shard",
            new Item.Properties().rarity(net.minecraft.world.item.Rarity.EPIC).fireResistant());
    /** 비명자의 울음주머니: 비명자가 반드시 하나 떨어뜨림 */
    public static final DeferredItem<net.minecraft.world.item.Item> SCREAMER_VOCAL_SAC = ITEMS.registerSimpleItem("screamer_vocal_sac",
            new Item.Properties().rarity(net.minecraft.world.item.Rarity.RARE));
    /** 응집체의 심장: 응집체가 60% 확률로 떨어뜨림 */
    public static final DeferredItem<net.minecraft.world.item.Item> AMALGAM_HEART = ITEMS.registerSimpleItem("amalgam_heart",
            new Item.Properties().rarity(net.minecraft.world.item.Rarity.RARE));
    /** 정화 혈청: 정화탄의 재료 (작업대: 메아리 조각·울음주머니·해독제·불사의 토템·발광 먹물·응집체의 심장) */
    public static final DeferredItem<net.minecraft.world.item.Item> PURGE_SERUM = ITEMS.registerSimpleItem("purge_serum",
            new Item.Properties().rarity(net.minecraft.world.item.Rarity.EPIC).stacksTo(16));
    /** ACR 정화병의 화염방사기 (들고 있는 모습용. 플레이어가 쓰지는 못함) */
    public static final DeferredItem<Item> FLAMETHROWER = ITEMS.registerSimpleItem("flamethrower", new Item.Properties().stacksTo(1));
    public static final DeferredItem<DeferredSpawnEggItem> ACR_RIFLEMAN_EGG = ITEMS.register("acr_rifleman_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.ACR_RIFLEMAN, 0x2E3034, 0x28BEB4, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> ACR_SHOTGUNNER_EGG = ITEMS.register("acr_shotgunner_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.ACR_SHOTGUNNER, 0x2E3034, 0xE6781E, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> ACR_SNIPER_EGG = ITEMS.register("acr_sniper_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.ACR_SNIPER, 0x3A3E2C, 0x28BEB4, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> ACR_PURIFIER_EGG = ITEMS.register("acr_purifier_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.ACR_PURIFIER, 0xC4B23C, 0xE62828, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> STATE_POLICE_EGG = ITEMS.register("state_police_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.STATE_POLICE, 0x1E2A4A, 0xE8E8E8, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> STATE_POLICE_RIOT_EGG = ITEMS.register("state_police_riot_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.STATE_POLICE_RIOT, 0x14161C, 0x3060C8, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> STATE_SOLDIER_EGG = ITEMS.register("state_soldier_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.STATE_SOLDIER, 0x4A5232, 0xD8C890, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> STATE_SOLDIER_MG_EGG = ITEMS.register("state_soldier_mg_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.STATE_SOLDIER_MG, 0x4A5232, 0xC83C28, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> CITIZEN_EGG = ITEMS.register("citizen_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.CITIZEN, 0x8C6E54, 0x5A8CB4, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> TRADER_EGG = ITEMS.register("trader_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.TRADER, 0x3A6E46, 0xC8A050, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> COLONY_MOTHER_EGG = ITEMS.register("colony_mother_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.COLONY_MOTHER, 0xA89E9A, 0xC0242C, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> SCREAMER_EGG = ITEMS.register("screamer_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.SCREAMER, 0x32241C, 0xE04040, new Item.Properties()));

    // 감염 지역 블록
    public static final DeferredItem<net.minecraft.world.item.BlockItem> QUEST_TERMINAL = ITEMS.registerSimpleBlockItem(com.example.encroach.block.ModBlocks.QUEST_TERMINAL);
    /** 배급표: 잠식 경제의 임시 화폐 (econ.Currency) */
    public static final DeferredItem<net.minecraft.world.item.Item> RATION_TICKET = ITEMS.registerSimpleItem("ration_ticket");
    public static final DeferredItem<net.minecraft.world.item.BlockItem> INFESTED_DIRT = ITEMS.registerSimpleBlockItem(com.example.encroach.block.ModBlocks.INFESTED_DIRT);
    public static final DeferredItem<net.minecraft.world.item.BlockItem> INFESTED_GRASS = ITEMS.registerSimpleBlockItem(com.example.encroach.block.ModBlocks.INFESTED_GRASS);
    public static final DeferredItem<net.minecraft.world.item.BlockItem> FLESH_GRASS = ITEMS.registerSimpleBlockItem(com.example.encroach.block.ModBlocks.FLESH_GRASS);
    public static final DeferredItem<net.minecraft.world.item.BlockItem> TENDRIL_GRASS = ITEMS.registerSimpleBlockItem(com.example.encroach.block.ModBlocks.TENDRIL_GRASS);
    public static final DeferredItem<net.minecraft.world.item.BlockItem> BIOMASS_LUMP = ITEMS.registerSimpleBlockItem(com.example.encroach.block.ModBlocks.BIOMASS_LUMP);
    public static final DeferredItem<net.minecraft.world.item.BlockItem> INFESTED_EGG = ITEMS.registerSimpleBlockItem(com.example.encroach.block.ModBlocks.INFESTED_EGG);
    public static final DeferredItem<net.minecraft.world.item.BlockItem> SPORE_BLOOM = ITEMS.registerSimpleBlockItem(com.example.encroach.block.ModBlocks.SPORE_BLOOM);
    public static final DeferredItem<net.minecraft.world.item.BlockItem> PUS_PUDDLE = ITEMS.registerSimpleBlockItem(com.example.encroach.block.ModBlocks.PUS_PUDDLE);

    // ── 음식 (food.FoodDefs): 통조림·밀봉 식량, 생활 음식, 요리 + 빈 깡통·상한 음식 (버너·조리도구·재료는 cooking.Cooking)
    public static final DeferredItem<Item> EMPTY_CAN = ITEMS.register("empty_can", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final DeferredItem<SpoiledFoodItem> SPOILED_FOOD = ITEMS.register("spoiled_food", () -> new SpoiledFoodItem(new Item.Properties().stacksTo(64)
            .food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(2).saturationModifier(0.1F).build())));
    public static final java.util.Map<String, DeferredItem<FoodItem>> FOODS = new java.util.LinkedHashMap<>();
    static {
        for (com.example.encroach.food.FoodDefs.Def d : com.example.encroach.food.FoodDefs.ALL)
            FOODS.put(d.id(), ITEMS.register(d.id(), () -> new FoodItem(d, new Item.Properties().stacksTo(d.stack()).food(FoodItem.base(d, EMPTY_CAN.get())))));
    }

    /** 방독면 · 필터 (12/11) — 캐러밴 상인 방독면과 같은 모양, 포자 흡입 · 포자 구름을 막음 */
    public static final DeferredItem<GasMaskItem> GAS_MASK = ITEMS.register("gas_mask", () -> new GasMaskItem(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<GasMaskFilterItem> GAS_MASK_FILTER = ITEMS.register("gas_mask_filter", () -> new GasMaskFilterItem(new Item.Properties()));

    /** 탭 1: 주사기·인젝터·측정기·도구·재료 */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.encroach"))
            .icon(() -> new ItemStack(GAUGE.get()))
            .displayItems((params, out) -> {
                out.accept(com.example.encroach.casino.CasinoRegistry.TABLET.get());
                out.accept(com.example.encroach.casino.CasinoRegistry.MACHINE_ITEM.get());
                out.accept(MYCELIUM_SUPPRESSANT.get());
                out.accept(ANTIDOTE.get());
                out.accept(CONCENTRATED_ANTIDOTE.get());
                out.accept(REGEN_STIMULANT.get());
                out.accept(DETOX_INJECTION.get());
                out.accept(FIRST_AID_KIT.get());
                out.accept(GAS_MASK.get());
                out.accept(GAS_MASK_FILTER.get());
                out.accept(PURIFIED_WATER.get());
                out.accept(TWEEZERS.get());
                out.accept(DOG_FOOD.get());
                out.accept(KIBBLE_BAG.get());
                out.accept(PET_BOWL.get());
                out.accept(WHISTLE.get());
                for (ItemStack s : com.example.encroach.artifact.Artifacts.creative()) out.accept(s);   // 아티팩트 (12/7)
                out.accept(CIGARETTE_PACK.get());
                out.accept(LIGHTER.get());
                out.accept(MATCHES.get());
                out.accept(ROPEN_SPORE_SAC.get());
                out.accept(ALP_CARCASS.get());
                out.accept(TAINT_GLAND.get());
                for (DeferredItem<InjectorItem> it : injectors()) out.accept(it.get());
                out.accept(GAUGE.get());
                out.accept(MED_TERMINAL.get());
                for (com.example.encroach.skill.Skill sk : com.example.encroach.skill.Skill.values())
                    for (int v = 1; v <= com.example.encroach.skill.Skill.VOLS; v++) out.accept(SkillChipItem.of(sk, v));
                out.accept(QUEST_TERMINAL.get());
                out.accept(HORDE_FLARE.get());
                out.accept(RAG_PARACHUTE.get());
                out.accept(RATION_TICKET.get());
                out.accept(FLAMETHROWER.get());
                out.accept(COLONY_CORE_SHARD.get());
                out.accept(PARASITE_LEG_SEGMENT.get());
                out.accept(BROKEN_MINER_HELMET.get());
                out.accept(SCREAMER_VOCAL_SAC.get());
                out.accept(AMALGAM_HEART.get());
                out.accept(PURGE_SERUM.get());
                out.accept(com.example.encroach.gear.Gear.CHEST_RIG.get());           // 요구 #255 조끼 · 배낭
                out.accept(com.example.encroach.gear.Gear.TACTICAL_VEST.get());
                out.accept(com.example.encroach.gear.Gear.SMALL_BACKPACK.get());
                out.accept(com.example.encroach.gear.Gear.MILITARY_BACKPACK.get());
                out.accept(com.example.encroach.gear.Gear.LARGE_BACKPACK.get());
            })
            .build());
    /** 탭 1-2: 식량 (통조림·생활 음식·요리·버너) */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_FOOD = TABS.register("food", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.encroach.food")).withTabsBefore(TAB.getKey())
            .icon(() -> new ItemStack(FOODS.get("canned_beans").get()))
            .displayItems((params, out) -> {
                out.accept(com.example.encroach.cooking.Cooking.STOVE_ITEM.get());
                out.accept(com.example.encroach.cooking.Cooking.POT.get());
                out.accept(com.example.encroach.cooking.Cooking.PAN.get());
                out.accept(com.example.encroach.cooking.Cooking.BUTANE.get());
                out.accept(com.example.encroach.cooking.Cooking.RICE.get());
                out.accept(com.example.encroach.cooking.Cooking.FLOUR.get());
                out.accept(com.example.encroach.cooking.Cooking.OIL.get());
                for (DeferredItem<Item> f : com.example.encroach.cooking.Cooking.INGR.values()) out.accept(f.get());
                out.accept(com.example.encroach.farming.Farming.PURIFIER_ITEM.get());                       // 농사 (12/7)
                for (DeferredItem<Item> f : com.example.encroach.farming.Farming.SEEDS.values()) out.accept(f.get());
                for (DeferredItem<FoodItem> f : FOODS.values()) out.accept(f.get());
                out.accept(EMPTY_CAN.get());
            })
            .build());
    /** 탭 2: 생명체 소환 알 (감염체·세력 NPC) */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_MOBS = TABS.register("mobs", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.encroach.mobs")).withTabsBefore(TAB_FOOD.getKey())
            .icon(() -> new ItemStack(INFECTED_HUMAN_EGG.get()))
            .displayItems((params, out) -> {
                out.accept(INFECTED_HUMAN_EGG.get());
                out.accept(INFECTED_CRAWLER_EGG.get());
                out.accept(HEADLESS_EGG.get());
                out.accept(HEAD_CRAWLER_EGG.get());
                out.accept(SPLITFACE_EGG.get());
                out.accept(SPLIT_HEAD_EGG.get());
                out.accept(INFECTED_GOLEM_EGG.get());
                out.accept(INFECTED_CREEPER_EGG.get());
                out.accept(BROOD_MAGGOT_EGG.get());
                out.accept(INFECTED_BAT_EGG.get());
                out.accept(INFECTED_COW_EGG.get());
                out.accept(INFECTED_SHEEP_EGG.get());
                out.accept(INFECTED_HOG_EGG.get());
                out.accept(INFECTED_WOLF_EGG.get());
                out.accept(INFECTED_HORSE_EGG.get());
                out.accept(INFECTED_VILLAGER_EGG.get());
                out.accept(SOLDIER_ZOMBIE_EGG.get());
                out.accept(HAZMAT_ZOMBIE_EGG.get());
                out.accept(COMMANDER_EGG.get());
                out.accept(MUTANT_PILLAR_1_EGG.get());
                out.accept(MUTANT_PILLAR_2_EGG.get());
                out.accept(MUTANT_PILLAR_3_EGG.get());
                out.accept(MUTANT_PILLAR_4_EGG.get());
                out.accept(MUTANT_TUMOR_COLONY_EGG.get());
                out.accept(INFECTED_PHANTOM_EGG.get());
                out.accept(SPORE_PUFFER_EGG.get());
                out.accept(GIANT_PARASITE_EGG.get());
                out.accept(BRISTLE_LARVA_EGG.get());
                out.accept(BILE_PORTER_EGG.get());
                out.accept(CORPSE_GLUTTON_EGG.get());
                out.accept(NACHZEHRER_EGG.get());
                out.accept(ROPEN_EGG.get());
                out.accept(ALP_MITE_EGG.get());
                out.accept(TSUCHIKOROBI_EGG.get());
                out.accept(INFECTED_SPIDER_EGG.get());
                out.accept(INFECTED_CHICKEN_EGG.get());
                out.accept(INFECTED_PIG_EGG.get());
                out.accept(SPORE_DRIFTER_EGG.get());
                out.accept(COMPANION_DOG_EGG.get());
                out.accept(TENTACLE_BINDER_EGG.get());
                out.accept(GUTTED_SALMON_EGG.get());
                out.accept(TIDEMAW_EGG.get());
                out.accept(WAILING_DOLPHIN_EGG.get());
                out.accept(ROTMINE_TURTLE_EGG.get());
                out.accept(MIMIC_AXOLOTL_EGG.get());
                out.accept(ABYSSAL_ELDER_EGG.get());
                out.accept(BROOD_CARRIER_EGG.get());
                out.accept(FLESH_CHUNK_EGG.get());
                out.accept(FLESH_AMALGAM_EGG.get());
                out.accept(SCREAMER_EGG.get());
                out.accept(COLONY_MOTHER_EGG.get());
                out.accept(ACR_RIFLEMAN_EGG.get());
                out.accept(ACR_SHOTGUNNER_EGG.get());
                out.accept(ACR_SNIPER_EGG.get());
                out.accept(ACR_PURIFIER_EGG.get());
                out.accept(STATE_POLICE_EGG.get());
                out.accept(STATE_POLICE_RIOT_EGG.get());
                out.accept(STATE_SOLDIER_EGG.get());
                out.accept(STATE_SOLDIER_MG_EGG.get());
                out.accept(CITIZEN_EGG.get());
                out.accept(TRADER_EGG.get());
                out.accept(INFESTED_EGG.get());
            })
            .build());
    /** 탭 3: 감염 지형 블록 */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_INFEST = TABS.register("infestation", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.encroach.infestation")).withTabsBefore(TAB_MOBS.getKey())
            .icon(() -> new ItemStack(INFESTED_GRASS.get()))
            .displayItems((params, out) -> {
                out.accept(INFESTED_GRASS.get());
                out.accept(INFESTED_DIRT.get());
                out.accept(FLESH_GRASS.get());
                out.accept(TENDRIL_GRASS.get());
                out.accept(BIOMASS_LUMP.get());
                out.accept(INFESTED_EGG.get());
                out.accept(SPORE_BLOOM.get());
                out.accept(PUS_PUDDLE.get());
            })
            .build());
    /** 탭 4: 실내 오브젝트 (집·사무실·연구소·학교·병원·마트·공장) */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_INTERIOR = TABS.register("interior", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.encroach.interior")).withTabsBefore(TAB_INFEST.getKey())
            .icon(() -> new ItemStack(com.example.encroach.block.prop.Props.FRIDGE.get()))
            .displayItems((params, out) -> {
                for (var it : com.example.encroach.block.prop.Props.ALL_ITEMS) out.accept(it.get());
                for (var it : com.example.encroach.block.prop.Props2.BY_CAT.getOrDefault("facility", java.util.List.of())) out.accept(it.get());
            })
            .build());
    /** 탭 5: 거리 오브젝트·폐차 */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_STREET = TABS.register("street", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.encroach.street")).withTabsBefore(TAB_INTERIOR.getKey())
            .icon(() -> new ItemStack(com.example.encroach.block.prop.Props2.TRAFFIC_LIGHT.get()))
            .displayItems((params, out) -> {
                for (var it : com.example.encroach.block.prop.Props2.BY_CAT.getOrDefault("street", java.util.List.of())) out.accept(it.get());
                for (var it : com.example.encroach.block.prop.Props2.BY_CAT.getOrDefault("vehicle", java.util.List.of())) out.accept(it.get());
            })
            .build());
    /** 탭 6: 시설 간판·회사 로고 */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_SIGNS = TABS.register("signs", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.encroach.signs")).withTabsBefore(TAB_STREET.getKey())
            .icon(() -> new ItemStack(com.example.encroach.block.prop.Props2.POLICE_SIGN.get()))
            .displayItems((params, out) -> {
                for (var it : com.example.encroach.block.prop.Props2.BY_CAT.getOrDefault("sign", java.util.List.of())) out.accept(it.get());
                for (var it : com.example.encroach.block.prop.Props2.BY_CAT.getOrDefault("logo", java.util.List.of())) out.accept(it.get());
            })
            .build());

    /** 탭 7: 건물 블록 (외벽·커튼월 유리·실내 바닥·벽·지붕) */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_BUILDING = TABS.register("building", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.encroach.building")).withTabsBefore(TAB_SIGNS.getKey())
            .icon(() -> new ItemStack(com.example.encroach.block.build.BuildBlocks.BRICK_RED.get()))
            .displayItems((params, out) -> {
                for (var it : com.example.encroach.block.build.BuildBlocks.ITEMS) out.accept(it.get());
            })
            .build());

    /** 탭 8: 치장 (의류·착용 치장 아이템) */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_COSMETIC = TABS.register("cosmetic", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.encroach.cosmetic")).withTabsBefore(TAB_BUILDING.getKey())
            .icon(() -> new ItemStack(com.example.encroach.cosmetic.Cosmetics.BY_ID.values().iterator().next().get()))
            .displayItems((params, out) -> {
                for (ItemStack s : com.example.encroach.cosmetic.Cosmetics.creative()) out.accept(s);
            })
            .build());

    private ModItems() {}
}
