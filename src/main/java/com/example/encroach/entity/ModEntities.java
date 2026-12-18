package com.example.encroach.entity;

import com.example.encroach.EncroachMod;
import com.example.encroach.core.PhaseGate;
import com.example.encroach.core.Reanimation;
import com.example.encroach.entity.infected.BroodCarrierEntity;
import com.example.encroach.entity.infected.BroodMaggotEntity;
import com.example.encroach.entity.infected.ColonyMotherEntity;
import com.example.encroach.entity.infected.EncroachTumorEntity;
import com.example.encroach.entity.infected.CorpseEntity;
import com.example.encroach.entity.infected.FleshAmalgamEntity;
import com.example.encroach.entity.infected.FleshChunkEntity;
import com.example.encroach.entity.infected.GolemRockEntity;
import com.example.encroach.entity.infected.HeadCrawlerEntity;
import com.example.encroach.entity.infected.HeadlessEntity;
import com.example.encroach.entity.infected.InfectedBatEntity;
import com.example.encroach.entity.infected.InfectedCrawlerEntity;
import com.example.encroach.entity.infected.InfectedCreeperEntity;
import com.example.encroach.entity.infected.InfectedGolemEntity;
import com.example.encroach.entity.infected.InfectedHumanEntity;
import com.example.encroach.entity.infected.InfectedPhantomEntity;
import com.example.encroach.entity.infected.ScreamerEntity;
import com.example.encroach.entity.infected.SplitHeadEntity;
import com.example.encroach.entity.infected.SplitfaceEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, EncroachMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<InfectedHumanEntity>> INFECTED_HUMAN = ENTITIES.register("infected_human",
            () -> EntityType.Builder.of(InfectedHumanEntity::new, MobCategory.MONSTER).sized(0.6f, 2.1f).eyeHeight(1.785f)
                    .clientTrackingRange(8).build("infected_human"));

    public static final DeferredHolder<EntityType<?>, EntityType<InfectedCrawlerEntity>> INFECTED_CRAWLER = ENTITIES.register("infected_crawler",
            () -> EntityType.Builder.of(InfectedCrawlerEntity::new, MobCategory.MONSTER).sized(0.9f, 0.5f).eyeHeight(0.35f)
                    .clientTrackingRange(8).build("infected_crawler"));
    public static final DeferredHolder<EntityType<?>, EntityType<HeadlessEntity>> HEADLESS = ENTITIES.register("headless",
            () -> EntityType.Builder.of(HeadlessEntity::new, MobCategory.MONSTER).sized(0.6f, 1.75f).eyeHeight(1.5f)
                    .clientTrackingRange(8).build("headless"));
    public static final DeferredHolder<EntityType<?>, EntityType<HeadCrawlerEntity>> HEAD_CRAWLER = ENTITIES.register("head_crawler",
            () -> EntityType.Builder.of(HeadCrawlerEntity::new, MobCategory.MONSTER).sized(0.6f, 0.55f).eyeHeight(0.35f)
                    .clientTrackingRange(8).build("head_crawler"));

    public static final DeferredHolder<EntityType<?>, EntityType<SplitfaceEntity>> SPLITFACE = ENTITIES.register("splitface",
            () -> EntityType.Builder.of(SplitfaceEntity::new, MobCategory.MONSTER).sized(0.6f, 1.95f).eyeHeight(1.6f)
                    .clientTrackingRange(8).build("splitface"));

    public static final DeferredHolder<EntityType<?>, EntityType<SplitHeadEntity>> SPLIT_HEAD = ENTITIES.register("split_head",
            () -> EntityType.Builder.of(SplitHeadEntity::new, MobCategory.MONSTER).sized(0.7f, 0.6f).eyeHeight(0.4f)
                    .clientTrackingRange(8).build("split_head"));

    public static final DeferredHolder<EntityType<?>, EntityType<InfectedGolemEntity>> INFECTED_GOLEM = ENTITIES.register("infected_golem",
            () -> EntityType.Builder.of(InfectedGolemEntity::new, MobCategory.MONSTER).sized(1.4f, 2.7f).eyeHeight(2.3f)
                    .clientTrackingRange(10).build("infected_golem"));

    public static final DeferredHolder<EntityType<?>, EntityType<InfectedCreeperEntity>> INFECTED_CREEPER = ENTITIES.register("infected_creeper",
            () -> EntityType.Builder.of(InfectedCreeperEntity::new, MobCategory.MONSTER).sized(0.7f, 1.7f).eyeHeight(1.45f)
                    .clientTrackingRange(8).build("infected_creeper"));

    /** 알구더기: 감염 알에서 부화하는 작은 구더기 */
    public static final DeferredHolder<EntityType<?>, EntityType<BroodMaggotEntity>> BROOD_MAGGOT = ENTITIES.register("brood_maggot",
            () -> EntityType.Builder.of(BroodMaggotEntity::new, MobCategory.MONSTER).sized(0.55f, 0.35f).eyeHeight(0.22f)
                    .clientTrackingRange(8).build("brood_maggot"));

    /** 날아다니는 감염체: 감염 박쥐(정찰·떼), 감염 팬텀(급강하), 운반충(구더기 폭격) */
    public static final DeferredHolder<EntityType<?>, EntityType<InfectedBatEntity>> INFECTED_BAT = ENTITIES.register("infected_bat",
            () -> EntityType.Builder.of(InfectedBatEntity::new, MobCategory.MONSTER).sized(0.6f, 0.7f).eyeHeight(0.45f)
                    .clientTrackingRange(8).build("infected_bat"));
    /** 바다 감염체: 포자 복어, 부패 거북(물·뭍), 칠성 연어(떼), 의태 아홀로틀(물·뭍) + 바다 보스 심연의 장로, 그 투사체들 */
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.SporePufferEntity>> SPORE_PUFFER = ENTITIES.register("spore_puffer",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.SporePufferEntity::new, MobCategory.MONSTER).sized(0.7f, 0.7f).eyeHeight(0.4f).clientTrackingRange(8).build("spore_puffer"));
    /** 그라프비트니르: 땅속을 기어다니는 연가시형 지상 보스 (타격 부위 ParasitePart 8개를 따로 가짐) */
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.boss.GiantParasiteEntity>> GIANT_PARASITE = ENTITIES.register("giant_parasite",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.boss.GiantParasiteEntity::new, MobCategory.MONSTER).sized(2.0f, 2.4f).eyeHeight(2.0f).clientTrackingRange(16).build("giant_parasite"));
    /** 보스의 털(가시털 유충이 됨)·산성 덩어리 */
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.boss.WormProjectile>> WORM_PROJECTILE = ENTITIES.register("worm_projectile",
            () -> EntityType.Builder.<com.example.encroach.entity.infected.boss.WormProjectile>of(com.example.encroach.entity.infected.boss.WormProjectile::new, MobCategory.MISC).sized(0.25f, 0.25f).clientTrackingRange(8).updateInterval(1).build("worm_projectile"));
    /** 가시털 유충: 보스의 털이 땅에서 깨어난 작은 기생충 */
    /** [예정 — 프롬프트 · 모델 미제작] 2-4 H 가축 감염 재탄생 — 감염 양 · 소 · 돼지 · 닭 (자리만: 임시 큐브 모델) */
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.land.InfectedLivestockEntity>> INFECTED_SHEEP = livestock("infected_sheep", 0.9f, 1.47f);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.land.InfectedLivestockEntity>> INFECTED_COW = livestock("infected_cow", 0.9f, 1.6f);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.land.InfectedLivestockEntity>> INFECTED_HOG = livestock("infected_hog", 0.9f, 1.15f);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.land.InfectedWolfEntity>> INFECTED_WOLF = ENTITIES.register("infected_wolf",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.land.InfectedWolfEntity::new, MobCategory.MONSTER).sized(0.7f, 1.06f).eyeHeight(0.9f).clientTrackingRange(8).build("infected_wolf"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.land.InfectedHorseEntity>> INFECTED_HORSE = ENTITIES.register("infected_horse",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.land.InfectedHorseEntity::new, MobCategory.MONSTER).sized(1.3f, 2.2f).eyeHeight(1.9f).clientTrackingRange(10).build("infected_horse"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.InfectedVillagerEntity>> INFECTED_VILLAGER = ENTITIES.register("infected_villager",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.InfectedVillagerEntity::new, MobCategory.MONSTER).sized(0.6f, 2.09f).eyeHeight(1.78f).clientTrackingRange(8).build("infected_villager"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.SoldierZombieEntity>> SOLDIER_ZOMBIE = ENTITIES.register("soldier_zombie",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.SoldierZombieEntity::new, MobCategory.MONSTER).sized(0.6f, 2.21f).eyeHeight(1.9f).clientTrackingRange(8).build("soldier_zombie"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.HazmatZombieEntity>> HAZMAT_ZOMBIE = ENTITIES.register("hazmat_zombie",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.HazmatZombieEntity::new, MobCategory.MONSTER).sized(0.6f, 1.89f).eyeHeight(1.6f).clientTrackingRange(8).build("hazmat_zombie"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.CommanderEntity>> COMMANDER = ENTITIES.register("commander",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.CommanderEntity::new, MobCategory.MONSTER).sized(2.0f, 2.85f).eyeHeight(2.4f).clientTrackingRange(12).fireImmune().build("commander"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.MutantPillar1Entity>> MUTANT_PILLAR_1 = ENTITIES.register("mutant_pillar_1",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.MutantPillar1Entity::new, MobCategory.MONSTER).sized(1.0f, 1.8f).clientTrackingRange(10).build("mutant_pillar_1"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.MutantPillar2Entity>> MUTANT_PILLAR_2 = ENTITIES.register("mutant_pillar_2",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.MutantPillar2Entity::new, MobCategory.MONSTER).sized(1.4f, 3.3f).clientTrackingRange(10).build("mutant_pillar_2"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.MutantPillar3Entity>> MUTANT_PILLAR_3 = ENTITIES.register("mutant_pillar_3",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.MutantPillar3Entity::new, MobCategory.MONSTER).sized(2.0f, 5.2f).clientTrackingRange(12).build("mutant_pillar_3"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.MutantPillar4Entity>> MUTANT_PILLAR_4 = ENTITIES.register("mutant_pillar_4",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.MutantPillar4Entity::new, MobCategory.MONSTER).sized(2.6f, 7.3f).clientTrackingRange(12).build("mutant_pillar_4"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.MutantTumorColonyEntity>> MUTANT_TUMOR_COLONY = ENTITIES.register("mutant_tumor_colony",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.MutantTumorColonyEntity::new, MobCategory.MONSTER).sized(2.2f, 5.4f).clientTrackingRange(12).build("mutant_tumor_colony"));
    /** 토르크 트리아스: 진흙 갑옷을 두른 거대한 감염 멧돼지 (중급 엘리트 돌격병) — 가축 재탄생으로도 생김 */
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.land.InfectedPigEntity>> INFECTED_PIG = ENTITIES.register("infected_pig",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.land.InfectedPigEntity::new, MobCategory.MONSTER).sized(1.8f, 1.7f).eyeHeight(1.0f).clientTrackingRange(10).build("infected_pig"));
    /** 마나낭갈: 감염된 살로 부풀린 거대한 가스 주머니 — 공중 확산자 (히트박스는 주머니만, 촉수는 아래로 늘어짐) */
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.SporeDrifterEntity>> SPORE_DRIFTER = ENTITIES.register("spore_drifter",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.SporeDrifterEntity::new, MobCategory.MONSTER).sized(2.0f, 2.2f).eyeHeight(1.0f).clientTrackingRange(12).build("spore_drifter"));
    public static final DeferredHolder<EntityType<?>, EntityType<ThrownSpearEntity>> THROWN_SPEAR = ENTITIES.register("thrown_spear",   // 요구 #305 던진 나무 창
            () -> EntityType.Builder.<ThrownSpearEntity>of(ThrownSpearEntity::new, MobCategory.MISC).sized(0.5f, 0.5f).eyeHeight(0.13f).clientTrackingRange(4).updateInterval(20).build("thrown_spear"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.land.MudClodEntity>> MUD_CLOD = ENTITIES.register("mud_clod",
            () -> EntityType.Builder.<com.example.encroach.entity.infected.land.MudClodEntity>of(com.example.encroach.entity.infected.land.MudClodEntity::new, MobCategory.MISC).sized(0.3f, 0.3f).clientTrackingRange(8).updateInterval(1).build("mud_clod"));
    /** 코카트리스: 알을 품느라 배가 터진 닭 (하급 떼 · 알 퍼뜨리기) — 가축 재탄생 · 감염 알 품기로도 생김 */
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.land.InfectedChickenEntity>> INFECTED_CHICKEN = ENTITIES.register("infected_chicken",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.land.InfectedChickenEntity::new, MobCategory.MONSTER).sized(0.45f, 0.75f).eyeHeight(0.6f).clientTrackingRange(8).build("infected_chicken"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.land.CockatriceEggEntity>> COCKATRICE_EGG = ENTITIES.register("cockatrice_egg",
            () -> EntityType.Builder.<com.example.encroach.entity.infected.land.CockatriceEggEntity>of(com.example.encroach.entity.infected.land.CockatriceEggEntity::new, MobCategory.MISC).sized(0.3f, 0.35f).clientTrackingRange(8).updateInterval(10).build("cockatrice_egg"));
    /** 조로구모: 안에서부터 터진 거미 — 덫술사 (거미줄 덫 · 고치 · 천장 끌어올리기) */
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.land.InfectedSpiderEntity>> INFECTED_SPIDER = ENTITIES.register("infected_spider",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.land.InfectedSpiderEntity::new, MobCategory.MONSTER).sized(1.4f, 0.9f).eyeHeight(0.65f).clientTrackingRange(10).build("infected_spider"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.land.SpiderWebEntity>> SPIDER_WEB = ENTITIES.register("spider_web",
            () -> EntityType.Builder.<com.example.encroach.entity.infected.land.SpiderWebEntity>of(com.example.encroach.entity.infected.land.SpiderWebEntity::new, MobCategory.MISC).sized(0.3f, 0.3f).clientTrackingRange(8).updateInterval(1).build("spider_web"));
    private static DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.land.InfectedLivestockEntity>> livestock(String id, float w, float h) {
        return ENTITIES.register(id, () -> EntityType.Builder.of(com.example.encroach.entity.infected.land.InfectedLivestockEntity::new, MobCategory.MONSTER).sized(w, h).clientTrackingRange(8).build(id));
    }
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.land.BristleLarvaEntity>> BRISTLE_LARVA = ENTITIES.register("bristle_larva",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.land.BristleLarvaEntity::new, MobCategory.MONSTER).sized(0.5f, 0.4f).eyeHeight(0.25f).clientTrackingRange(8).build("bristle_larva"));
    /** 담즙 짐꾼: 오염 감염체 (맞으면 음식 오염) */
    /** 담즙 짐꾼이 던진 작은 방광 · 짐 내리기 때 내리꽂은 뼈 지게(장식) */
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.land.BileBladderProjectile>> BILE_BLADDER = ENTITIES.register("bile_bladder",
            () -> EntityType.Builder.<com.example.encroach.entity.infected.land.BileBladderProjectile>of(com.example.encroach.entity.infected.land.BileBladderProjectile::new, MobCategory.MISC).sized(0.4f, 0.4f).clientTrackingRange(8).updateInterval(2).build("bile_bladder"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.land.BilePackEntity>> BILE_PACK = ENTITIES.register("bile_pack",
            () -> EntityType.Builder.<com.example.encroach.entity.infected.land.BilePackEntity>of(com.example.encroach.entity.infected.land.BilePackEntity::new, MobCategory.MISC).sized(0.9f, 0.4f).clientTrackingRange(8).noSummon().build("bile_pack"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.land.BilePorterEntity>> BILE_PORTER = ENTITIES.register("bile_porter",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.land.BilePorterEntity::new, MobCategory.MONSTER).sized(0.9f, 2.2f).eyeHeight(1.6f).clientTrackingRange(10).build("bile_porter"));
    /** 탐식자: 시체를 먹고 자라는 꼽추 인간형 (스택마다 크기 +8% → SCALE 속성) */
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.land.CorpseGluttonEntity>> CORPSE_GLUTTON = ENTITIES.register("corpse_glutton",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.land.CorpseGluttonEntity::new, MobCategory.MONSTER).sized(0.8f, 2.1f).eyeHeight(1.75f).clientTrackingRange(10).build("corpse_glutton"));
    /** 나흐체러: 죽은 광부 시체 속 기생체. 시체 흉내 중엔 1.4×0.5 (getDefaultDimensions) */
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.land.NachzehrerEntity>> NACHZEHRER = ENTITIES.register("nachzehrer",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.land.NachzehrerEntity::new, MobCategory.MONSTER).sized(1.6f, 1.5f).eyeHeight(1.1f).clientTrackingRange(10).build("nachzehrer"));
    /** 수중 감염체 2세대: 촉수 포박충, 찢긴 연어(무리), 조수 아가리(문어·연어 합체), 울음 돌고래, 물집 거북 */
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.sea.TentacleBinderEntity>> TENTACLE_BINDER = ENTITIES.register("tentacle_binder",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.sea.TentacleBinderEntity::new, MobCategory.MONSTER).sized(1.0f, 1.6f).eyeHeight(1.0f).clientTrackingRange(10).build("tentacle_binder"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.sea.GuttedSalmonEntity>> GUTTED_SALMON = ENTITIES.register("gutted_salmon",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.sea.GuttedSalmonEntity::new, MobCategory.MONSTER).sized(0.7f, 0.5f).eyeHeight(0.3f).clientTrackingRange(8).build("gutted_salmon"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.sea.TidemawEntity>> TIDEMAW = ENTITIES.register("tidemaw",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.sea.TidemawEntity::new, MobCategory.MONSTER).sized(2.2f, 2.4f).eyeHeight(1.6f).clientTrackingRange(12).build("tidemaw"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.sea.WailingDolphinEntity>> WAILING_DOLPHIN = ENTITIES.register("wailing_dolphin",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.sea.WailingDolphinEntity::new, MobCategory.MONSTER).sized(0.9f, 0.7f).eyeHeight(0.4f).clientTrackingRange(10).build("wailing_dolphin"));
    /** 아스피도켈론 (구 물집 거북): 가스 주머니 4개를 단 썩은 거북 기뢰. 등록 id rotmine_turtle (옛 blister_turtle 은 자동으로 옮겨짐) */
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.sea.RotmineTurtleEntity>> ROTMINE_TURTLE = ENTITIES.register("rotmine_turtle",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.sea.RotmineTurtleEntity::new, MobCategory.MONSTER).sized(1.4f, 0.8f).eyeHeight(0.4f).clientTrackingRange(10).build("rotmine_turtle"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.MimicAxolotlEntity>> MIMIC_AXOLOTL = ENTITIES.register("mimic_axolotl",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.MimicAxolotlEntity::new, MobCategory.MONSTER).sized(0.8f, 0.5f).eyeHeight(0.3f).clientTrackingRange(8).build("mimic_axolotl"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.AbyssalElderEntity>> ABYSSAL_ELDER = ENTITIES.register("abyssal_elder",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.AbyssalElderEntity::new, MobCategory.MONSTER).sized(4.5f, 4.8f).eyeHeight(2.85f).clientTrackingRange(20).build("abyssal_elder"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.ResonanceCoreEntity>> RESONANCE_CORE = ENTITIES.register("resonance_core",
            () -> EntityType.Builder.<com.example.encroach.entity.infected.ResonanceCoreEntity>of(com.example.encroach.entity.infected.ResonanceCoreEntity::new, MobCategory.MISC).sized(1.0f, 1.0f).clientTrackingRange(10).build("resonance_core"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.ElderShockwaveEntity>> ELDER_SHOCKWAVE = ENTITIES.register("elder_shockwave",
            () -> EntityType.Builder.<com.example.encroach.entity.infected.ElderShockwaveEntity>of(com.example.encroach.entity.infected.ElderShockwaveEntity::new, MobCategory.MISC).sized(0.5f, 0.5f).clientTrackingRange(12).updateInterval(1).build("elder_shockwave"));
    /** 다 쓰고 던진 빈 인젝터 (장식: 날아가 튕기며 떨어지고 20초 뒤 사라짐) */
    public static final DeferredHolder<EntityType<?>, EntityType<SpentInjectorEntity>> SPENT_INJECTOR = ENTITIES.register("spent_injector",
            () -> EntityType.Builder.<SpentInjectorEntity>of(SpentInjectorEntity::new, MobCategory.MISC).sized(0.25f, 0.2f)
                    .clientTrackingRange(8).updateInterval(1).setShouldReceiveVelocityUpdates(true).noSummon().build("spent_injector"));
    /** FGM-148 재블린 미사일 (요구 #263): 높이 솟았다 내리꽂히므로 멀리서도 보이게 추적 거리 넉넉히 */
    public static final DeferredHolder<EntityType<?>, EntityType<JavelinMissileEntity>> JAVELIN_MISSILE = ENTITIES.register("javelin_missile",
            () -> EntityType.Builder.<JavelinMissileEntity>of(JavelinMissileEntity::new, MobCategory.MISC).sized(0.3f, 0.3f)
                    .clientTrackingRange(16).updateInterval(1).setShouldReceiveVelocityUpdates(true).noSummon().build("javelin_missile"));
    /** 보스 비다의 시체 (12/13 사용자: 쓰러진 모습 · 위치 그대로 · 10분) */
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.VidaCorpseEntity>> VIDA_CORPSE = ENTITIES.register("vida_corpse",
            () -> EntityType.Builder.<com.example.encroach.entity.npc.VidaCorpseEntity>of(com.example.encroach.entity.npc.VidaCorpseEntity::new, MobCategory.MISC).sized(0.9f, 0.4f)
                    .clientTrackingRange(10).updateInterval(20).noSummon().build("vida_corpse"));
    /** 보스 비다의 수류탄 (12/13 사용자: 각폭 — 머리 앞 공중 / 땅에서 터짐) */
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.VidaGrenadeEntity>> VIDA_GRENADE = ENTITIES.register("vida_grenade",
            () -> EntityType.Builder.<com.example.encroach.entity.npc.VidaGrenadeEntity>of(com.example.encroach.entity.npc.VidaGrenadeEntity::new, MobCategory.MISC).sized(0.25f, 0.25f)
                    .clientTrackingRange(8).updateInterval(1).noSummon().build("vida_grenade"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.SpineDartEntity>> SPINE_DART = ENTITIES.register("spine_dart",
            () -> EntityType.Builder.<com.example.encroach.entity.infected.SpineDartEntity>of(com.example.encroach.entity.infected.SpineDartEntity::new, MobCategory.MISC).sized(0.2f, 0.2f).clientTrackingRange(8).updateInterval(1).build("spine_dart"));

    /** 신규 3종: 로펜(감염 팬텀 진화형) · 알프(올라타는 진드기) · 반려견 */
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.RopenEntity>> ROPEN = ENTITIES.register("ropen",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.RopenEntity::new, MobCategory.MONSTER).sized(2.2f, 0.9f).eyeHeight(0.5f)
                    .clientTrackingRange(10).build("ropen"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.RopenSporeProjectile>> ROPEN_SPORE = ENTITIES.register("ropen_spore",
            () -> EntityType.Builder.<com.example.encroach.entity.infected.RopenSporeProjectile>of(com.example.encroach.entity.infected.RopenSporeProjectile::new, MobCategory.MISC).sized(0.4f, 0.4f).clientTrackingRange(8).updateInterval(2).build("ropen_spore"));
    /** 츠치코로비 v3: 감염 인간 7명 이상이 뭉친 공 · 다리로 디디며 굴러감 (히트박스 2.8 × 2.8, 합체로만 생김) */
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.land.TsuchikorobiEntity>> TSUCHIKOROBI = ENTITIES.register("tsuchikorobi",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.land.TsuchikorobiEntity::new, MobCategory.MONSTER).sized(2.8f, 2.8f).eyeHeight(1.75f)
                    .clientTrackingRange(10).build("tsuchikorobi"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.infected.AlpMiteEntity>> ALP_MITE = ENTITIES.register("alp_mite",
            () -> EntityType.Builder.of(com.example.encroach.entity.infected.AlpMiteEntity::new, MobCategory.MONSTER).sized(0.2f, 0.15f).eyeHeight(0.08f)
                    .clientTrackingRange(6).build("alp_mite"));
    /** 튕겨 버린 담배꽁초 (떨어져 굴러가다 잠시 연기 · 얼마 뒤 사라짐) */
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.smoke.CigaretteButtEntity>> CIGARETTE_BUTT = ENTITIES.register("cigarette_butt",
            () -> EntityType.Builder.<com.example.encroach.smoke.CigaretteButtEntity>of(com.example.encroach.smoke.CigaretteButtEntity::new, MobCategory.MISC).sized(0.12f, 0.06f).clientTrackingRange(6).updateInterval(2).build("cigarette_butt"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.pet.CompanionDogEntity>> COMPANION_DOG = ENTITIES.register("companion_dog",
            () -> EntityType.Builder.of(com.example.encroach.entity.pet.CompanionDogEntity::new, MobCategory.CREATURE).sized(0.65f, 0.85f).eyeHeight(0.75f)
                    .clientTrackingRange(10).build("companion_dog"));

    public static final DeferredHolder<EntityType<?>, EntityType<InfectedPhantomEntity>> INFECTED_PHANTOM = ENTITIES.register("infected_phantom",
            () -> EntityType.Builder.of(InfectedPhantomEntity::new, MobCategory.MONSTER).sized(0.9f, 0.5f).eyeHeight(0.175f)
                    .clientTrackingRange(8).build("infected_phantom"));
    public static final DeferredHolder<EntityType<?>, EntityType<BroodCarrierEntity>> BROOD_CARRIER = ENTITIES.register("brood_carrier",
            () -> EntityType.Builder.of(BroodCarrierEntity::new, MobCategory.MONSTER).sized(1.0f, 0.9f).eyeHeight(0.6f)
                    .clientTrackingRange(10).build("brood_carrier"));

    /** 살점(감염 크리퍼가 터지고 남음) / 응집체(살점 5개가 모여 녹아 붙은 오리지널 감염체) */
    public static final DeferredHolder<EntityType<?>, EntityType<FleshChunkEntity>> FLESH_CHUNK = ENTITIES.register("flesh_chunk",
            () -> EntityType.Builder.of(FleshChunkEntity::new, MobCategory.MONSTER).sized(0.45f, 0.35f).eyeHeight(0.2f)
                    .clientTrackingRange(8).build("flesh_chunk"));
    public static final DeferredHolder<EntityType<?>, EntityType<FleshAmalgamEntity>> FLESH_AMALGAM = ENTITIES.register("flesh_amalgam",
            () -> EntityType.Builder.of(FleshAmalgamEntity::new, MobCategory.MONSTER).sized(1.4f, 1.6f).eyeHeight(1.1f)
                    .clientTrackingRange(10).build("flesh_amalgam"));

    /** 비명자: 감염 박쥐 넷 이상이 합쳐져 생기는 변이체 (날아다님) */
    public static final DeferredHolder<EntityType<?>, EntityType<ScreamerEntity>> SCREAMER = ENTITIES.register("screamer",
            () -> EntityType.Builder.of(ScreamerEntity::new, MobCategory.MONSTER).sized(1.6f, 1.6f).eyeHeight(1.1f)
                    .clientTrackingRange(10).build("screamer"));

    /** 군체의 어머니 (리워크): 둥지 감염 지대를 걸어 다니는 보육형 보스 — 키 4.5칸, 길이 7칸 (머리·꼬리·침·탯줄 관은 따로 맞는 부위) */
    public static final DeferredHolder<EntityType<?>, EntityType<ColonyMotherEntity>> COLONY_MOTHER = ENTITIES.register("colony_mother",
            () -> EntityType.Builder.of(ColonyMotherEntity::new, MobCategory.MONSTER).sized(3.0f, 3.2f).eyeHeight(2.0f)   // v4 네 발 짐승: 히트박스 3.0×3.2
                   
                    .fireImmune().clientTrackingRange(12).build("colony_mother"));
    /** 잠식 종양: 어머니가 산란관으로 심는 살 혹 (감염 지대 유지, 체력 20) */
    public static final DeferredHolder<EntityType<?>, EntityType<EncroachTumorEntity>> ENCROACH_TUMOR = ENTITIES.register("encroach_tumor",
            () -> EntityType.Builder.of(EncroachTumorEntity::new, MobCategory.MONSTER).sized(0.9f, 0.85f).eyeHeight(0.6f).clientTrackingRange(10).build("encroach_tumor"));
    /** 죽은 몹이 남기는 시체 오브젝트 (5분 뒤 뼈, 다시 2분 뒤 사라짐) */
    public static final DeferredHolder<EntityType<?>, EntityType<CorpseEntity>> CORPSE = ENTITIES.register("corpse",
            () -> EntityType.Builder.<CorpseEntity>of(CorpseEntity::new, MobCategory.MISC).sized(0.8f, 0.4f)
                    .clientTrackingRange(8).updateInterval(5).build("corpse"));

    /** 아르케 격리대응단(ACR) 대원 4병과: 소총수·산탄병·저격수·정화병 */
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> ACR_RIFLEMAN = pmc("acr_rifleman", com.example.encroach.entity.npc.PmcEntity.Role.RIFLEMAN);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> ACR_SHOTGUNNER = pmc("acr_shotgunner", com.example.encroach.entity.npc.PmcEntity.Role.SHOTGUNNER);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> ACR_SNIPER = pmc("acr_sniper", com.example.encroach.entity.npc.PmcEntity.Role.SNIPER);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> ACR_PURIFIER = pmc("acr_purifier", com.example.encroach.entity.npc.PmcEntity.Role.PURIFIER);
    // 국가 세력 (경찰·방역군·시민) — 플레이어와 중립
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> STATE_POLICE = pmc("state_police", com.example.encroach.entity.npc.PmcEntity.Role.POLICE);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> STATE_POLICE_RIOT = pmc("state_police_riot", com.example.encroach.entity.npc.PmcEntity.Role.POLICE_RIOT);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> STATE_SOLDIER = pmc("state_soldier", com.example.encroach.entity.npc.PmcEntity.Role.SOLDIER);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> STATE_SOLDIER_MG = pmc("state_soldier_mg", com.example.encroach.entity.npc.PmcEntity.Role.SOLDIER_MG);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> CITIZEN = pmc("citizen", com.example.encroach.entity.npc.PmcEntity.Role.CITIZEN);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> TRADER = pmc("trader", com.example.encroach.entity.npc.PmcEntity.Role.TRADER);
    // 갱단 '잿빛 이빨' (12/11) — Role 순서와 같게 맨 뒤에
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> GANG_LEADER = pmc("ash_teeth_leader", com.example.encroach.entity.npc.PmcEntity.Role.GANG_LEADER);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> GANG_GUNNER = pmc("ash_teeth_gunner", com.example.encroach.entity.npc.PmcEntity.Role.GANG_GUNNER);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> GANG_RUSHER = pmc("ash_teeth_rusher", com.example.encroach.entity.npc.PmcEntity.Role.GANG_RUSHER);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> GANG_MELEE = pmc("ash_teeth_melee", com.example.encroach.entity.npc.PmcEntity.Role.GANG_MELEE);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> GANG_DECOY = pmc("ash_teeth_decoy", com.example.encroach.entity.npc.PmcEntity.Role.GANG_DECOY);
    // 까마귀 우편 정보상 (12/11) — Role.CROW, 맨 뒤
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> CROW_POST = pmc("crow_post", com.example.encroach.entity.npc.PmcEntity.Role.CROW);
    // 갱단 '녹슨 바퀴' 도로 갈취단 (12/12) — Role 순서와 같게 맨 뒤에
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> WHEEL_LEADER = pmc("rusty_wheel_leader", com.example.encroach.entity.npc.PmcEntity.Role.WHEEL_LEADER);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> WHEEL_GUNNER = pmc("rusty_wheel_gunner", com.example.encroach.entity.npc.PmcEntity.Role.WHEEL_GUNNER);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> WHEEL_TOOL = pmc("rusty_wheel_tool", com.example.encroach.entity.npc.PmcEntity.Role.WHEEL_TOOL);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> WHEEL_SNIPER = pmc("rusty_wheel_sniper", com.example.encroach.entity.npc.PmcEntity.Role.WHEEL_SNIPER);
    // 갱단 '굶주린 송곳니' 교외 사냥꾼 (12/12) — Role 순서와 같게 맨 뒤에
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> FANG_LEADER = pmc("hungry_fang_leader", com.example.encroach.entity.npc.PmcEntity.Role.FANG_LEADER);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> FANG_BEATER = pmc("hungry_fang_beater", com.example.encroach.entity.npc.PmcEntity.Role.FANG_BEATER);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> FANG_TRAPPER = pmc("hungry_fang_trapper", com.example.encroach.entity.npc.PmcEntity.Role.FANG_TRAPPER);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> FANG_SHOOTER = pmc("hungry_fang_shooter", com.example.encroach.entity.npc.PmcEntity.Role.FANG_SHOOTER);
    // 갱단 '비질리아' 종말 이교도 (12/12) — Role 순서와 같게 맨 뒤에
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> VIGIL_PRIEST = pmc("vigilia_priest", com.example.encroach.entity.npc.PmcEntity.Role.VIGIL_PRIEST);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> VIGIL_GUIDE = pmc("vigilia_guide", com.example.encroach.entity.npc.PmcEntity.Role.VIGIL_GUIDE);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> VIGIL_KEEPER = pmc("vigilia_keeper", com.example.encroach.entity.npc.PmcEntity.Role.VIGIL_KEEPER);
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> VIGIL_FOLLOWER = pmc("vigilia_follower", com.example.encroach.entity.npc.PmcEntity.Role.VIGIL_FOLLOWER);
    // 단독 보스 '비다' (12/13) — Role 순서와 같게 맨 뒤에
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> BOSS_VIDA = pmc("boss_vida", com.example.encroach.entity.npc.PmcEntity.Role.BOSS_VIDA);
    public static java.util.List<DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>>> pmcTypes() {
        return java.util.List.of(ACR_RIFLEMAN, ACR_SHOTGUNNER, ACR_SNIPER, ACR_PURIFIER, STATE_POLICE, STATE_POLICE_RIOT, STATE_SOLDIER, STATE_SOLDIER_MG, CITIZEN, TRADER,
                GANG_LEADER, GANG_GUNNER, GANG_RUSHER, GANG_MELEE, GANG_DECOY, CROW_POST, WHEEL_LEADER, WHEEL_GUNNER, WHEEL_TOOL, WHEEL_SNIPER, FANG_LEADER, FANG_BEATER, FANG_TRAPPER, FANG_SHOOTER,
                VIGIL_PRIEST, VIGIL_GUIDE, VIGIL_KEEPER, VIGIL_FOLLOWER, BOSS_VIDA);
    }

    private static DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.npc.PmcEntity>> pmc(String name, com.example.encroach.entity.npc.PmcEntity.Role role) {
        return ENTITIES.register(name, () -> EntityType.Builder.<com.example.encroach.entity.npc.PmcEntity>of((t, l) -> new com.example.encroach.entity.npc.PmcEntity(t, l, role), role.faction == com.example.encroach.entity.npc.PmcEntity.Faction.ACR ? MobCategory.MONSTER : MobCategory.MISC)
                .sized(0.6f, 1.95f).eyeHeight(1.62f).clientTrackingRange(10).build(name));
    }

    // 녹슨 바퀴 검문소 소품 — 견인차 (12/12). 충돌 상자는 정사각이라 차 가운데 2.4칸만 (차 길이 5칸)
    public static final DeferredHolder<EntityType<?>, EntityType<com.example.encroach.entity.prop.TowTruckEntity>> TOW_TRUCK = ENTITIES.register("rusty_wheel_tow_truck",
            () -> EntityType.Builder.<com.example.encroach.entity.prop.TowTruckEntity>of(com.example.encroach.entity.prop.TowTruckEntity::new, MobCategory.MISC).sized(2.4f, 2.5f)
                    .clientTrackingRange(10).updateInterval(20).build("rusty_wheel_tow_truck"));

    public static final DeferredHolder<EntityType<?>, EntityType<GolemRockEntity>> GOLEM_ROCK = ENTITIES.register("golem_rock",
            () -> EntityType.Builder.<GolemRockEntity>of(GolemRockEntity::new, MobCategory.MISC).sized(1.3f, 1.3f)
                    .clientTrackingRange(8).updateInterval(2).build("golem_rock"));

    /** 신호 플레어 발사체 (바라보는 방향+위로 쏘아 올라가 붉게 타며 천천히 낙하 · 착지하면 빛나는 플레어) */
    public static final DeferredHolder<EntityType<?>, EntityType<FlareProjectile>> FLARE_PROJECTILE = ENTITIES.register("flare_projectile",
            () -> EntityType.Builder.<FlareProjectile>of(FlareProjectile::new, MobCategory.MISC).sized(0.25f, 0.25f)
                    .clientTrackingRange(10).updateInterval(1).setShouldReceiveVelocityUpdates(true).build("flare_projectile"));

    public static void init(IEventBus modBus) {
        ENTITIES.register(modBus);
        modBus.addListener(ModEntities::attributes);
        modBus.addListener(ModEntities::placements);
        modBus.addListener(ModEntities::setup);
    }

    private static void attributes(EntityAttributeCreationEvent e) {
        e.put(INFECTED_HUMAN.get(), InfectedHumanEntity.createAttributes().build());
        e.put(INFECTED_CRAWLER.get(), InfectedCrawlerEntity.createAttributes().build());
        e.put(HEADLESS.get(), HeadlessEntity.createAttributes().build());
        e.put(HEAD_CRAWLER.get(), HeadCrawlerEntity.createAttributes().build());
        e.put(SPLITFACE.get(), SplitfaceEntity.createAttributes().build());
        e.put(SPLIT_HEAD.get(), SplitHeadEntity.createAttributes().build());
        e.put(INFECTED_GOLEM.get(), InfectedGolemEntity.createAttributes().build());
        e.put(INFECTED_CREEPER.get(), InfectedCreeperEntity.createAttributes().build());
        e.put(BROOD_MAGGOT.get(), BroodMaggotEntity.createAttributes().build());
        e.put(INFECTED_BAT.get(), InfectedBatEntity.createAttributes().build());
        e.put(INFECTED_PHANTOM.get(), InfectedPhantomEntity.createAttributes().build());
        e.put(SPORE_PUFFER.get(), com.example.encroach.entity.infected.SporePufferEntity.createAttributes().build());
        e.put(GIANT_PARASITE.get(), com.example.encroach.entity.infected.boss.GiantParasiteEntity.createAttributes().build());
        e.put(BRISTLE_LARVA.get(), com.example.encroach.entity.infected.land.BristleLarvaEntity.createAttributes().build());
        e.put(INFECTED_CHICKEN.get(), com.example.encroach.entity.infected.land.InfectedChickenEntity.createAttributes().build());
        e.put(INFECTED_SPIDER.get(), com.example.encroach.entity.infected.land.InfectedSpiderEntity.createAttributes().build());
        e.put(INFECTED_PIG.get(), com.example.encroach.entity.infected.land.InfectedPigEntity.createAttributes().build());
        e.put(SPORE_DRIFTER.get(), com.example.encroach.entity.infected.SporeDrifterEntity.createAttributes().build());
        for (var lv : java.util.List.of(INFECTED_SHEEP, INFECTED_COW, INFECTED_HOG))
            e.put(lv.get(), com.example.encroach.entity.infected.land.InfectedLivestockEntity.createAttributes().build());
        e.put(INFECTED_WOLF.get(), com.example.encroach.entity.infected.land.InfectedWolfEntity.createAttributes().build());
        e.put(INFECTED_HORSE.get(), com.example.encroach.entity.infected.land.InfectedHorseEntity.createAttributes().build());
        e.put(INFECTED_VILLAGER.get(), com.example.encroach.entity.infected.InfectedVillagerEntity.createAttributes().build());
        e.put(SOLDIER_ZOMBIE.get(), com.example.encroach.entity.infected.SoldierZombieEntity.createAttributes().build());
        e.put(HAZMAT_ZOMBIE.get(), com.example.encroach.entity.infected.HazmatZombieEntity.createAttributes().build());
        e.put(COMMANDER.get(), com.example.encroach.entity.infected.CommanderEntity.createAttributes().build());
        e.put(MUTANT_PILLAR_1.get(), com.example.encroach.entity.infected.MutantPillar1Entity.createAttributes().build());
        e.put(MUTANT_PILLAR_2.get(), com.example.encroach.entity.infected.MutantPillar2Entity.createAttributes().build());
        e.put(MUTANT_PILLAR_3.get(), com.example.encroach.entity.infected.MutantPillar3Entity.createAttributes().build());
        e.put(MUTANT_PILLAR_4.get(), com.example.encroach.entity.infected.MutantPillar4Entity.createAttributes().build());
        e.put(MUTANT_TUMOR_COLONY.get(), com.example.encroach.entity.infected.MutantTumorColonyEntity.createAttributes().build());
        e.put(BILE_PORTER.get(), com.example.encroach.entity.infected.land.BilePorterEntity.createAttributes().build());
        e.put(CORPSE_GLUTTON.get(), com.example.encroach.entity.infected.land.CorpseGluttonEntity.createAttributes().build());
        e.put(NACHZEHRER.get(), com.example.encroach.entity.infected.land.NachzehrerEntity.createAttributes().build());
        e.put(TENTACLE_BINDER.get(), com.example.encroach.entity.infected.sea.TentacleBinderEntity.createAttributes().build());
        e.put(GUTTED_SALMON.get(), com.example.encroach.entity.infected.sea.GuttedSalmonEntity.createAttributes().build());
        e.put(TIDEMAW.get(), com.example.encroach.entity.infected.sea.TidemawEntity.createAttributes().build());
        e.put(WAILING_DOLPHIN.get(), com.example.encroach.entity.infected.sea.WailingDolphinEntity.createAttributes().build());
        e.put(ROTMINE_TURTLE.get(), com.example.encroach.entity.infected.sea.RotmineTurtleEntity.createAttributes().build());
        e.put(MIMIC_AXOLOTL.get(), com.example.encroach.entity.infected.MimicAxolotlEntity.createAttributes().build());
        e.put(ABYSSAL_ELDER.get(), com.example.encroach.entity.infected.AbyssalElderEntity.createAttributes().build());
        e.put(BROOD_CARRIER.get(), BroodCarrierEntity.createAttributes().build());
        e.put(FLESH_CHUNK.get(), FleshChunkEntity.createAttributes().build());
        e.put(FLESH_AMALGAM.get(), FleshAmalgamEntity.createAttributes().build());
        e.put(SCREAMER.get(), ScreamerEntity.createAttributes().build());
        e.put(COLONY_MOTHER.get(), ColonyMotherEntity.createAttributes().build());
        e.put(ENCROACH_TUMOR.get(), EncroachTumorEntity.createAttributes().build());
        e.put(ROPEN.get(), com.example.encroach.entity.infected.RopenEntity.createAttributes().build());
        e.put(ALP_MITE.get(), com.example.encroach.entity.infected.AlpMiteEntity.createAttributes().build());
        e.put(TSUCHIKOROBI.get(), com.example.encroach.entity.infected.land.TsuchikorobiEntity.createAttributes().build());
        e.put(COMPANION_DOG.get(), com.example.encroach.entity.pet.CompanionDogEntity.createAttributes().build());
        var roles = com.example.encroach.entity.npc.PmcEntity.Role.values();                  // pmcTypes() 와 Role 순서가 같음
        var types = pmcTypes();
        for (int i = 0; i < types.size(); i++) e.put(types.get(i).get(), com.example.encroach.entity.npc.PmcEntity.createAttributes(roles[i]).build());
    }

    private static void placements(RegisterSpawnPlacementsEvent e) {
        e.register(INFECTED_HUMAN.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(INFECTED_CRAWLER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(HEADLESS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(HEAD_CRAWLER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(BILE_PORTER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.example.encroach.entity.infected.land.BilePorterEntity::spawnRule, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(CORPSE_GLUTTON.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.example.encroach.entity.infected.land.CorpseGluttonEntity::spawnRule, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(NACHZEHRER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.example.encroach.entity.infected.land.NachzehrerEntity::spawnRule, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(SPLITFACE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(INFECTED_GOLEM.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(INFECTED_CREEPER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        // 날아다니는 녀석들: 어두운 곳(동굴·밤)에서 스폰, 팬텀은 하늘이 보이는 곳에서만
        e.register(INFECTED_BAT.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(BROOD_CARRIER.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        // 바다 감염체: 복어·연어는 물속(얕아도 됨), 거북은 바닷가 물이나 모래 위, 아홀로틀은 해수면 10칸 아래 지하 물웅덩이. 보스는 자연 스폰 없음
        e.register(SPORE_PUFFER.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR, com.example.encroach.entity.infected.AquaticInfected::shallow, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        // 2세대: 문어는 수심 8칸 이상(밤에 많이), 연어는 얕아도 됨, 돌고래·거북은 물속, 조수 아가리는 레드 문일 때만
        e.register(GIANT_PARASITE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, com.example.encroach.entity.infected.boss.GiantParasiteEntity::spawnRule, RegisterSpawnPlacementsEvent.Operation.REPLACE);   // 레드 문 밤에만
        e.register(TENTACLE_BINDER.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR, com.example.encroach.entity.infected.sea.TentacleBinderEntity::spawnRule, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(GUTTED_SALMON.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR, com.example.encroach.entity.infected.sea.GuttedSalmonEntity::spawnRule, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(WAILING_DOLPHIN.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR, com.example.encroach.entity.infected.AquaticInfected::shallow, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(ROTMINE_TURTLE.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR, com.example.encroach.entity.infected.sea.RotmineTurtleEntity::spawnRule, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(TIDEMAW.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR, com.example.encroach.entity.infected.sea.TidemawEntity::spawnRule, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(MIMIC_AXOLOTL.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                (type, level, reason, pos, rand) -> level.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL
                        && level.getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER) && pos.getY() < level.getSeaLevel() - 10,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(ROPEN.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.example.encroach.entity.infected.RopenEntity::spawnRule, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(ALP_MITE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.example.encroach.entity.infected.AlpMiteEntity::spawnRule, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(INFECTED_SPIDER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.example.encroach.entity.infected.land.InfectedSpiderEntity::spawnRule, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(SPORE_DRIFTER.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING,
                com.example.encroach.entity.infected.SporeDrifterEntity::spawnRule, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(INFECTED_PIG.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.example.encroach.entity.infected.land.InfectedPigEntity::spawnRule, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(INFECTED_CHICKEN.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.example.encroach.entity.infected.land.InfectedChickenEntity::spawnRule, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(TSUCHIKOROBI.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.example.encroach.entity.infected.land.TsuchikorobiEntity::spawnRule, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(COMPANION_DOG.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.example.encroach.entity.pet.CompanionDogEntity::spawnRule, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(INFECTED_PHANTOM.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, rand) -> level.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL
                        && level.canSeeSky(pos) && Monster.isDarkEnoughToSpawn(level, pos, rand),
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    /** 감염된 채 죽으면 무엇으로 되살아나는지: 플레이어와 주민 → 감염 인간 */
    private static void setup(FMLCommonSetupEvent e) {
        e.enqueueWork(() -> {
            Reanimation.register(EntityType.PLAYER, INFECTED_HUMAN);
            Reanimation.register(EntityType.VILLAGER, INFECTED_HUMAN);
            Reanimation.register(EntityType.WANDERING_TRADER, INFECTED_HUMAN);
            Reanimation.register(EntityType.IRON_GOLEM, INFECTED_GOLEM);
            Reanimation.register(EntityType.CREEPER, INFECTED_CREEPER);
            Reanimation.register(EntityType.BAT, INFECTED_BAT);
            Reanimation.register(EntityType.PHANTOM, INFECTED_PHANTOM);
            Reanimation.register(EntityType.PUFFERFISH, SPORE_PUFFER);
            Reanimation.register(EntityType.TURTLE, ROTMINE_TURTLE);
            Reanimation.register(EntityType.DOLPHIN, WAILING_DOLPHIN);
            Reanimation.register(EntityType.SQUID, TENTACLE_BINDER);
            Reanimation.register(EntityType.GLOW_SQUID, TENTACLE_BINDER);
            Reanimation.register(EntityType.SALMON, GUTTED_SALMON);
            Reanimation.register(EntityType.COD, GUTTED_SALMON);
            Reanimation.register(EntityType.AXOLOTL, MIMIC_AXOLOTL);
            Reanimation.register(EntityType.ELDER_GUARDIAN, ABYSSAL_ELDER);
            Reanimation.register(EntityType.SPIDER, INFECTED_SPIDER);              // 조로구모: 감염된 채 죽은 거미 · 동굴 거미
            Reanimation.register(EntityType.CAVE_SPIDER, INFECTED_SPIDER);
            PhaseGate.set(GUTTED_SALMON.get(), 2);                  // 바다: 연어·복어·문어 2단계 → 돌고래·거북·아홀로틀 3단계 → 조수 아가리 4단계(레드 문)
            PhaseGate.set(TENTACLE_BINDER.get(), 2);
            PhaseGate.set(WAILING_DOLPHIN.get(), 3);
            PhaseGate.set(TIDEMAW.get(), 4);
            PhaseGate.set(SPORE_PUFFER.get(), 2);
            PhaseGate.set(ROTMINE_TURTLE.get(), 3);
            PhaseGate.set(ROTMINE_TURTLE.get(), () -> com.example.encroach.SeaConfig.TUR_PHASE.get());
            PhaseGate.set(MIMIC_AXOLOTL.get(), 3);
            PhaseGate.set(ABYSSAL_ELDER.get(), 99);
            PhaseGate.set(INFECTED_HUMAN.get(), 1);   // 잠식 1단계부터 자연 스폰
            PhaseGate.set(INFECTED_CRAWLER.get(), 1);
            PhaseGate.set(HEADLESS.get(), 2);
            PhaseGate.set(HEAD_CRAWLER.get(), 2);
            PhaseGate.set(SPLITFACE.get(), 2);
            PhaseGate.set(BILE_PORTER.get(), 2);                  // 담즙 짐꾼: 잠식 2단계부터
            PhaseGate.set(CORPSE_GLUTTON.get(), 3);               // 탐식자: 잠식 3단계부터 (설정 spawn.phase)
            PhaseGate.set(CORPSE_GLUTTON.get(), () -> com.example.encroach.GluttonConfig.PHASE.get());
            PhaseGate.set(NACHZEHRER.get(), 3);                   // 나흐체러: 잠식 3단계부터 (설정 spawn.phase)
            PhaseGate.set(NACHZEHRER.get(), () -> com.example.encroach.NachzehrerConfig.SPAWN_PHASE.get());
            PhaseGate.set(INFECTED_GOLEM.get(), 3);
            PhaseGate.set(INFECTED_CREEPER.get(), 2);
            PhaseGate.set(INFECTED_BAT.get(), 2);
            PhaseGate.set(INFECTED_PHANTOM.get(), 3);
            PhaseGate.set(BROOD_CARRIER.get(), 3);
            PhaseGate.set(ROPEN.get(), 4);                         // 로펜: 잠식 4단계부터 밤하늘 (설정 spawn.phase)
            PhaseGate.set(ROPEN.get(), () -> com.example.encroach.RopenConfig.SPAWN_PHASE.get());
            PhaseGate.set(ALP_MITE.get(), 2);                      // 알프: 잠식 2단계부터
            PhaseGate.set(ALP_MITE.get(), () -> com.example.encroach.AlpConfig.SPAWN_PHASE.get());
            PhaseGate.set(INFECTED_SPIDER.get(), 2);                // 조로구모: 잠식 2단계부터 (설정 spawn.phase)
            PhaseGate.set(INFECTED_SPIDER.get(), () -> com.example.encroach.SpiderConfig.SPAWN_PHASE.get());
            PhaseGate.set(SPORE_DRIFTER.get(), 3);                  // 마나낭갈: 잠식 3단계부터 밤 · 비
            PhaseGate.set(SPORE_DRIFTER.get(), () -> com.example.encroach.SporeDrifterConfig.SPAWN_PHASE.get());
            PhaseGate.set(INFECTED_PIG.get(), 2);                   // 토르크 트리아스: 잠식 2단계부터
            PhaseGate.set(INFECTED_PIG.get(), () -> com.example.encroach.PigConfig.SPAWN_PHASE.get());
            PhaseGate.set(INFECTED_CHICKEN.get(), 1);               // 코카트리스: 잠식 1단계부터
            PhaseGate.set(INFECTED_CHICKEN.get(), () -> com.example.encroach.CockatriceConfig.SPAWN_PHASE.get());
            PhaseGate.set(TSUCHIKOROBI.get(), 3);                  // 츠치코로비: 잠식 3단계부터 (설정 spawn.phase)
            PhaseGate.set(TSUCHIKOROBI.get(), () -> com.example.encroach.TsuchikorobiConfig.SPAWN_PHASE.get());
        });
    }

    private ModEntities() {}
}
