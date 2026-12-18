package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.gui.StruggleHud;
import com.example.encroach.client.model.BroodCarrierModel;
import com.example.encroach.client.model.BroodMaggotModel;
import com.example.encroach.client.model.CorpseBonesModel;
import com.example.encroach.client.model.CorpseCocoonModel;
import com.example.encroach.client.model.FleshAmalgamModel;
import com.example.encroach.client.model.FleshChunkModel;
import com.example.encroach.client.model.HeadCrawlerModel;
import com.example.encroach.client.model.HeadlessModel;
import com.example.encroach.client.model.InfectedBatModel;
import com.example.encroach.client.model.InfectedCrawlerModel;
import com.example.encroach.client.model.InfectedCreeperModel;
import com.example.encroach.client.model.InfectedGolemModel;
import com.example.encroach.client.model.InfectedHumanModel;
import com.example.encroach.client.model.InfectedPhantomModel;
import com.example.encroach.client.model.ScreamerModel;
import com.example.encroach.client.model.SplitHeadModel;
import com.example.encroach.client.model.SplitfaceModel;
import com.example.encroach.client.npc.PmcRenderer;
import com.example.encroach.client.render.CorpseRenderer;
import com.example.encroach.client.render.GolemRockRenderer;
import com.example.encroach.client.render.HostRenderer;
import com.example.encroach.client.render.InfectedHumanRenderer;
import com.example.encroach.client.render.InfestedEggRenderer;
import com.example.encroach.entity.ModEntities;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

/** 클라이언트 전용 등록: 모델 레이어와 렌더러 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)   // 모드 버스 이벤트는 NeoForge 가 이벤트 종류로 알아서 나눔
public final class EncroachClient {
    public static final ModelLayerLocation INFECTED_HUMAN_LAYER = new ModelLayerLocation(EncroachMod.id("infected_human"), "main");
    public static final ModelLayerLocation INFECTED_CRAWLER_LAYER = new ModelLayerLocation(EncroachMod.id("infected_crawler"), "main");
    public static final ModelLayerLocation HEADLESS_LAYER = new ModelLayerLocation(EncroachMod.id("headless"), "main");
    public static final ModelLayerLocation SPLITFACE_LAYER = new ModelLayerLocation(EncroachMod.id("splitface"), "main");
    public static final ModelLayerLocation INFECTED_CREEPER_LAYER = new ModelLayerLocation(EncroachMod.id("infected_creeper"), "main");
    public static final ModelLayerLocation INFECTED_GOLEM_LAYER = new ModelLayerLocation(EncroachMod.id("infected_golem"), "main");
    public static final ModelLayerLocation SPLIT_HEAD_LAYER = new ModelLayerLocation(EncroachMod.id("split_head"), "main");
    public static final ModelLayerLocation BROOD_MAGGOT_LAYER = new ModelLayerLocation(EncroachMod.id("brood_maggot"), "main");
    public static final ModelLayerLocation INFECTED_BAT_LAYER = new ModelLayerLocation(EncroachMod.id("infected_bat"), "main");
    public static final ModelLayerLocation INFECTED_PHANTOM_LAYER = new ModelLayerLocation(EncroachMod.id("infected_phantom"), "main");
    public static final ModelLayerLocation BROOD_CARRIER_LAYER = new ModelLayerLocation(EncroachMod.id("brood_carrier"), "main");
    public static final ModelLayerLocation FLESH_CHUNK_LAYER = new ModelLayerLocation(EncroachMod.id("flesh_chunk"), "main");
    public static final ModelLayerLocation FLESH_AMALGAM_LAYER = new ModelLayerLocation(EncroachMod.id("flesh_amalgam"), "main");
    public static final ModelLayerLocation SCREAMER_LAYER = new ModelLayerLocation(EncroachMod.id("screamer"), "main");
    public static final ModelLayerLocation CORPSE_COCOON_LAYER = new ModelLayerLocation(EncroachMod.id("corpse_cocoon"), "main");
    public static final ModelLayerLocation CORPSE_BONES_LAYER = new ModelLayerLocation(EncroachMod.id("corpse_bones"), "main");
    // 바다 감염체 + 보스: 모델 레이어 (createBodyLayer 로 뼈대·UV 를 만들고, 렌더러가 bakeLayer 로 받아 씀)
    public static final ModelLayerLocation SPORE_PUFFER_LAYER = new ModelLayerLocation(EncroachMod.id("spore_puffer"), "main");
    public static final ModelLayerLocation GIANT_PARASITE_LAYER = new ModelLayerLocation(EncroachMod.id("giant_parasite"), "main");
    public static final ModelLayerLocation BILE_PORTER_LAYER = new ModelLayerLocation(EncroachMod.id("bile_porter"), "main");
    public static final ModelLayerLocation COLONY_MOTHER_LAYER = new ModelLayerLocation(EncroachMod.id("colony_mother"), "main");
    public static final ModelLayerLocation ENCROACH_TUMOR_LAYER = new ModelLayerLocation(EncroachMod.id("encroach_tumor"), "main");
    public static final ModelLayerLocation CORPSE_GLUTTON_LAYER = new ModelLayerLocation(EncroachMod.id("corpse_glutton"), "main");
    public static final ModelLayerLocation BRISTLE_LARVA_LAYER = new ModelLayerLocation(EncroachMod.id("bristle_larva"), "main");
    public static final ModelLayerLocation TENTACLE_BINDER_LAYER = new ModelLayerLocation(EncroachMod.id("tentacle_binder"), "main");
    public static final ModelLayerLocation GUTTED_SALMON_LAYER = new ModelLayerLocation(EncroachMod.id("gutted_salmon"), "main");
    public static final ModelLayerLocation TIDEMAW_LAYER = new ModelLayerLocation(EncroachMod.id("tidemaw"), "main");
    public static final ModelLayerLocation WAILING_DOLPHIN_LAYER = new ModelLayerLocation(EncroachMod.id("wailing_dolphin"), "main");
    public static final ModelLayerLocation ROTMINE_TURTLE_LAYER = new ModelLayerLocation(EncroachMod.id("rotmine_turtle"), "main");
    public static final ModelLayerLocation MIMIC_AXOLOTL_LAYER = new ModelLayerLocation(EncroachMod.id("mimic_axolotl"), "main");
    public static final ModelLayerLocation ABYSSAL_ELDER_LAYER = new ModelLayerLocation(EncroachMod.id("abyssal_elder"), "main");
    public static final ModelLayerLocation HEAD_CRAWLER_LAYER = new ModelLayerLocation(EncroachMod.id("head_crawler"), "main");

    /** 휴대용 가스버너 조리 화면 */
    @SubscribeEvent
    public static void screens(net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event) {
        event.register(com.example.encroach.cooking.Cooking.STOVE_MENU.get(), com.example.encroach.client.gui.StoveScreen::new);
        event.register(com.example.encroach.gear.Gear.MENU.get(), com.example.encroach.client.gui.GearScreen::new);   // 요구 #255 격자 인벤토리
    }

    /** 해상 컨테이너: 칠(tintindex 0)을 컨테이너마다 다른 색으로 */
    @SubscribeEvent
    public static void blockColors(net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tint) -> ContainerColors.of(state, pos, tint), com.example.encroach.block.prop.Props2.SHIPPING_CONTAINER.get());
    }
    @SubscribeEvent
    public static void itemColors(net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Item event) {
        event.register((stack, tint) -> tint == 0 ? 0xFF000000 | ContainerColors.C[0] : -1, com.example.encroach.block.prop.Props2.SHIPPING_CONTAINER.get());
        // 데이터칩: 라벨 층(1)을 분야 색으로
        event.register((stack, tint) -> tint == 1 ? ((com.example.encroach.item.SkillChipItem) stack.getItem()).color(stack) : -1, com.example.encroach.item.ModItems.SKILL_CHIP.get());
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(INFECTED_HUMAN_LAYER, MobLod.split(InfectedHumanModel::createBodyLayer));
        event.registerLayerDefinition(com.example.encroach.client.model.JavelinMissileModel.LAYER_LOCATION, com.example.encroach.client.model.JavelinMissileModel::createBodyLayer);
        event.registerLayerDefinition(SPORE_PUFFER_LAYER, MobLod.split(com.example.encroach.client.model.SporePufferModel::createBodyLayer));
        event.registerLayerDefinition(GIANT_PARASITE_LAYER, MobLod.split(com.example.encroach.client.model.GiantParasiteModel::createBodyLayer));
        event.registerLayerDefinition(BILE_PORTER_LAYER, MobLod.split(com.example.encroach.client.model.BilePorterModel::createBodyLayer));
        event.registerLayerDefinition(com.example.encroach.client.model.ColonyMotherModel.LAYER_LOCATION, MobLod.split(com.example.encroach.client.model.ColonyMotherModel::createBodyLayer));   // v4 (encroach:colony_mother)
        event.registerLayerDefinition(ENCROACH_TUMOR_LAYER, MobLod.split(com.example.encroach.client.model.EncroachTumorModel::createBodyLayer));
        event.registerLayerDefinition(CORPSE_GLUTTON_LAYER, MobLod.split(com.example.encroach.client.model.CorpseGluttonModel::createBodyLayer));
        event.registerLayerDefinition(com.example.encroach.client.model.RopenModel.LAYER_LOCATION, MobLod.split(com.example.encroach.client.model.RopenModel::createBodyLayer));
        event.registerLayerDefinition(com.example.encroach.client.model.AlpMiteModel.LAYER_LOCATION, MobLod.split(com.example.encroach.client.model.AlpMiteModel::createBodyLayer));
        event.registerLayerDefinition(com.example.encroach.client.model.InfectedSpiderModel.LAYER_LOCATION, MobLod.split(com.example.encroach.client.model.InfectedSpiderModel::createBodyLayer));
        event.registerLayerDefinition(com.example.encroach.client.model.SporeDrifterModel.LAYER_LOCATION, MobLod.split(com.example.encroach.client.model.SporeDrifterModel::createBodyLayer));
        event.registerLayerDefinition(com.example.encroach.client.model.InfectedPigModel.LAYER_LOCATION, MobLod.split(com.example.encroach.client.model.InfectedPigModel::createBodyLayer));
        event.registerLayerDefinition(com.example.encroach.client.model.InfectedCowModel.LAYER_LOCATION, MobLod.split(com.example.encroach.client.model.InfectedCowModel::createBodyLayer));
        event.registerLayerDefinition(com.example.encroach.client.model.InfectedSheepModel.LAYER_LOCATION, MobLod.split(com.example.encroach.client.model.InfectedSheepModel::createBodyLayer));
        event.registerLayerDefinition(com.example.encroach.client.model.InfectedHogModel.LAYER_LOCATION, MobLod.split(com.example.encroach.client.model.InfectedHogModel::createBodyLayer));
        event.registerLayerDefinition(com.example.encroach.client.model.InfectedWolfModel.LAYER_LOCATION, MobLod.split(com.example.encroach.client.model.InfectedWolfModel::createBodyLayer));
        event.registerLayerDefinition(com.example.encroach.client.model.InfectedHorseModel.LAYER_LOCATION, MobLod.split(com.example.encroach.client.model.InfectedHorseModel::createBodyLayer));
        event.registerLayerDefinition(com.example.encroach.client.model.InfectedVillagerModel.LAYER_LOCATION, MobLod.split(com.example.encroach.client.model.InfectedVillagerModel::createBodyLayer));
        event.registerLayerDefinition(com.example.encroach.client.model.SoldierZombieModel.LAYER_LOCATION, MobLod.split(com.example.encroach.client.model.SoldierZombieModel::createBodyLayer));
        event.registerLayerDefinition(com.example.encroach.client.model.HazmatZombieModel.LAYER_LOCATION, MobLod.split(com.example.encroach.client.model.HazmatZombieModel::createBodyLayer));
        event.registerLayerDefinition(com.example.encroach.client.model.CommanderModel.LAYER_LOCATION, com.example.encroach.client.model.CommanderModel::createBodyLayer);
        event.registerLayerDefinition(com.example.encroach.client.model.MutantPillar1Model.LAYER_LOCATION, com.example.encroach.client.model.MutantPillar1Model::createBodyLayer);
        event.registerLayerDefinition(com.example.encroach.client.model.MutantPillar2Model.LAYER_LOCATION, com.example.encroach.client.model.MutantPillar2Model::createBodyLayer);
        event.registerLayerDefinition(com.example.encroach.client.model.MutantPillar3Model.LAYER_LOCATION, com.example.encroach.client.model.MutantPillar3Model::createBodyLayer);
        event.registerLayerDefinition(com.example.encroach.client.model.MutantPillar4Model.LAYER_LOCATION, com.example.encroach.client.model.MutantPillar4Model::createBodyLayer);
        event.registerLayerDefinition(com.example.encroach.client.model.MutantTumorColonyModel.LAYER_LOCATION, com.example.encroach.client.model.MutantTumorColonyModel::createBodyLayer);
        event.registerLayerDefinition(com.example.encroach.client.model.InfectedChickenModel.LAYER_LOCATION, MobLod.split(com.example.encroach.client.model.InfectedChickenModel::createBodyLayer));
        event.registerLayerDefinition(com.example.encroach.client.model.CockatriceEggModel.LAYER_LOCATION, MobLod.split(com.example.encroach.client.model.CockatriceEggModel::createBodyLayer));
        event.registerLayerDefinition(com.example.encroach.client.model.TsuchikorobiModel.LAYER_LOCATION, MobLod.split(com.example.encroach.client.model.TsuchikorobiModel::createBodyLayer));
        event.registerLayerDefinition(com.example.encroach.client.model.CompanionDogModel.LAYER_LOCATION, MobLod.split(com.example.encroach.client.model.CompanionDogModel::createBodyLayer));
        event.registerLayerDefinition(com.example.encroach.client.model.NachzehrerModel.LAYER_LOCATION, MobLod.split(com.example.encroach.client.model.NachzehrerModel::createBodyLayer));
        event.registerLayerDefinition(BRISTLE_LARVA_LAYER, MobLod.split(com.example.encroach.client.model.BristleLarvaModel::createBodyLayer));
        event.registerLayerDefinition(TENTACLE_BINDER_LAYER, MobLod.split(com.example.encroach.client.model.TentacleBinderModel::createBodyLayer));
        event.registerLayerDefinition(GUTTED_SALMON_LAYER, MobLod.split(com.example.encroach.client.model.GuttedSalmonModel::createBodyLayer));
        event.registerLayerDefinition(TIDEMAW_LAYER, MobLod.split(com.example.encroach.client.model.TidemawModel::createBodyLayer));
        event.registerLayerDefinition(WAILING_DOLPHIN_LAYER, MobLod.split(com.example.encroach.client.model.WailingDolphinModel::createBodyLayer));
        event.registerLayerDefinition(ROTMINE_TURTLE_LAYER, MobLod.split(com.example.encroach.client.model.RotmineTurtleModel::createBodyLayer));
        event.registerLayerDefinition(MIMIC_AXOLOTL_LAYER, MobLod.split(com.example.encroach.client.model.MimicAxolotlModel::createBodyLayer));
        event.registerLayerDefinition(ABYSSAL_ELDER_LAYER, MobLod.split(com.example.encroach.client.model.AbyssalElderModel::createBodyLayer));
        event.registerLayerDefinition(PmcRenderer.LAYER, PmcRenderer::createLayer);
        event.registerLayerDefinition(com.example.encroach.client.npc.CaravanPackLayer.LAYER, com.example.encroach.client.npc.CaravanPackLayer::createLayer);   // 캐러밴 상인 배낭 · 필터 · 어깨받이
        event.registerLayerDefinition(com.example.encroach.client.npc.GangGearLayer.LAYER, com.example.encroach.client.npc.GangGearLayer::createLayer);
        event.registerLayerDefinition(com.example.encroach.client.npc.WheelGearLayer.LAYER, com.example.encroach.client.npc.WheelGearLayer::createLayer);   // 녹슨 바퀴 (12/12)
        event.registerLayerDefinition(com.example.encroach.client.npc.FangGearLayer.LAYER, com.example.encroach.client.npc.FangGearLayer::createLayer);
        event.registerLayerDefinition(com.example.encroach.client.npc.VigiliaGearLayer.LAYER, com.example.encroach.client.npc.VigiliaGearLayer::createLayer);   // 비질리아 (12/12)
        event.registerLayerDefinition(com.example.encroach.client.npc.BossHelmetLayer.LAYER, com.example.encroach.client.npc.BossHelmetLayer::createLayer);   // 보스 헬멧 A · B (12/13 · 비다 = B)
        event.registerLayerDefinition(com.example.encroach.client.npc.VigiliaRobeLayer.LAYER, com.example.encroach.client.npc.VigiliaRobeLayer::createLayer);   // 비질리아 실크 로브 치장 (12/12 · 3판: 둥근 통)
        event.registerLayerDefinition(com.example.encroach.client.npc.VigiliaRobeLayer.MASK_LAYER, com.example.encroach.client.npc.VigiliaRobeLayer::createMaskLayer);   // 비질리아 신도 3D 가면 (mask.png)
        event.registerLayerDefinition(com.example.encroach.client.npc.GangArmorLayer.LAYER, com.example.encroach.client.npc.GangArmorLayer::createLayer);   // 갱단 방탄복 (12/12)   // 굶주린 송곳니 (12/12)
        com.example.encroach.client.npc.GangGearLayer.GEAR = e -> e.wheel() || e.fang() || e.vigil() ? 0 : e.gangGear();   // 잿빛 이빨 상자는 녹슨 바퀴 · 굶주린 송곳니에게 안 그림
        event.registerLayerDefinition(com.example.encroach.client.npc.CrowTerminalLayer.LAYER, com.example.encroach.client.npc.CrowTerminalLayer::createLayer);   // 까마귀 단말기 (12/11)   // 갱단 잿빛 이빨 덧붙는 모델 (12/11, 엔티티 단계에서 렌더러에 붙임)
        event.registerLayerDefinition(INFECTED_CRAWLER_LAYER, MobLod.split(InfectedCrawlerModel::createBodyLayer));
        event.registerLayerDefinition(HEADLESS_LAYER, MobLod.split(HeadlessModel::createBodyLayer));
        event.registerLayerDefinition(HEAD_CRAWLER_LAYER, MobLod.split(HeadCrawlerModel::createBodyLayer));
        event.registerLayerDefinition(SPLITFACE_LAYER, MobLod.split(SplitfaceModel::createBodyLayer));
        event.registerLayerDefinition(SPLIT_HEAD_LAYER, MobLod.split(SplitHeadModel::createBodyLayer));
        event.registerLayerDefinition(INFECTED_GOLEM_LAYER, MobLod.split(InfectedGolemModel::createBodyLayer));
        event.registerLayerDefinition(INFECTED_CREEPER_LAYER, MobLod.split(InfectedCreeperModel::createBodyLayer));
        event.registerLayerDefinition(BROOD_MAGGOT_LAYER, MobLod.split(BroodMaggotModel::createBodyLayer));
        event.registerLayerDefinition(INFECTED_BAT_LAYER, MobLod.split(InfectedBatModel::createBodyLayer));
        event.registerLayerDefinition(INFECTED_PHANTOM_LAYER, MobLod.split(InfectedPhantomModel::createBodyLayer));
        event.registerLayerDefinition(BROOD_CARRIER_LAYER, MobLod.split(BroodCarrierModel::createBodyLayer));
        event.registerLayerDefinition(FLESH_CHUNK_LAYER, MobLod.split(FleshChunkModel::createBodyLayer));
        event.registerLayerDefinition(FLESH_AMALGAM_LAYER, MobLod.split(FleshAmalgamModel::createBodyLayer));
        event.registerLayerDefinition(SCREAMER_LAYER, MobLod.split(ScreamerModel::createBodyLayer));
        event.registerLayerDefinition(CORPSE_COCOON_LAYER, MobLod.split(CorpseCocoonModel::createBodyLayer));
        event.registerLayerDefinition(CORPSE_BONES_LAYER, MobLod.split(CorpseBonesModel::createBodyLayer));
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.INFECTED_HUMAN.get(), InfectedHumanRenderer::new);
        // 바다 감염체: 공용 HostRenderer(모델 + textures/entity/<이름>.png + <이름>_eyes.png 발광층, 그림자 크기)
        event.registerEntityRenderer(ModEntities.SPORE_PUFFER.get(),
                c -> new HostRenderer<>(c, new com.example.encroach.client.model.SporePufferModel(c.bakeLayer(SPORE_PUFFER_LAYER)), "spore_puffer", 0.4F));
        // 그라프비트니르 (보스): 쓰러지지 않고 모델이 사망 동작
        event.registerEntityRenderer(ModEntities.GIANT_PARASITE.get(),
                c -> new com.example.encroach.client.render.SeaRenderer<>(c, new com.example.encroach.client.model.GiantParasiteModel(c.bakeLayer(GIANT_PARASITE_LAYER)), "giant_parasite", 1.6F));
        event.registerEntityRenderer(ModEntities.BILE_PORTER.get(),
                c -> new com.example.encroach.client.render.SeaRenderer<>(c, new com.example.encroach.client.model.BilePorterModel(c.bakeLayer(BILE_PORTER_LAYER)), "bile_porter", 0.7F));
        event.registerEntityRenderer(ModEntities.CORPSE_GLUTTON.get(),
                c -> new com.example.encroach.client.render.SeaRenderer<>(c, new com.example.encroach.client.model.CorpseGluttonModel(c.bakeLayer(CORPSE_GLUTTON_LAYER)), "corpse_glutton", 0.6F));
        // [자리만] 감염 양 · 소 · 돼지 · 닭 — 임시 큐브 (모델 · 그림 미제작)
        event.registerEntityRenderer(ModEntities.INFECTED_SHEEP.get(), com.example.encroach.client.render.InfectedSheepRenderer::new);
        event.registerEntityRenderer(ModEntities.INFECTED_COW.get(), com.example.encroach.client.render.InfectedCowRenderer::new);
        event.registerEntityRenderer(ModEntities.INFECTED_HOG.get(), com.example.encroach.client.render.InfectedHogRenderer::new);
        event.registerEntityRenderer(ModEntities.INFECTED_WOLF.get(), com.example.encroach.client.render.InfectedWolfRenderer::new);
        event.registerEntityRenderer(ModEntities.INFECTED_HORSE.get(), com.example.encroach.client.render.InfectedHorseRenderer::new);
        event.registerEntityRenderer(ModEntities.INFECTED_VILLAGER.get(), com.example.encroach.client.render.InfectedVillagerRenderer::new);
        event.registerEntityRenderer(ModEntities.SOLDIER_ZOMBIE.get(), com.example.encroach.client.render.SoldierZombieRenderer::new);
        event.registerEntityRenderer(ModEntities.HAZMAT_ZOMBIE.get(), com.example.encroach.client.render.HazmatZombieRenderer::new);
        event.registerEntityRenderer(ModEntities.COMMANDER.get(), com.example.encroach.client.render.CommanderRenderer::new);
        event.registerEntityRenderer(ModEntities.MUTANT_PILLAR_1.get(), com.example.encroach.client.render.MutantPillar1Renderer::new);
        event.registerEntityRenderer(ModEntities.MUTANT_PILLAR_2.get(), com.example.encroach.client.render.MutantPillar2Renderer::new);
        event.registerEntityRenderer(ModEntities.MUTANT_PILLAR_3.get(), com.example.encroach.client.render.MutantPillar3Renderer::new);
        event.registerEntityRenderer(ModEntities.MUTANT_PILLAR_4.get(), com.example.encroach.client.render.MutantPillar4Renderer::new);
        event.registerEntityRenderer(ModEntities.MUTANT_TUMOR_COLONY.get(), com.example.encroach.client.render.MutantTumorColonyRenderer::new);
        event.registerEntityRenderer(ModEntities.INFECTED_PIG.get(), com.example.encroach.client.render.InfectedPigRenderer::new);
        event.registerEntityRenderer(ModEntities.SPORE_DRIFTER.get(), com.example.encroach.client.render.SporeDrifterRenderer::new);
        event.registerEntityRenderer(ModEntities.MUD_CLOD.get(), net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.VIDA_CORPSE.get(), com.example.encroach.client.npc.VidaCorpseRenderer::new);   // 비다 시체 (12/13)
        event.registerEntityRenderer(ModEntities.VIDA_GRENADE.get(), net.minecraft.client.renderer.entity.ThrownItemRenderer::new);   // 비다 수류탄 (M67 모양)
        event.registerEntityRenderer(ModEntities.FLARE_PROJECTILE.get(), net.minecraft.client.renderer.entity.ThrownItemRenderer::new);   // 신호 플레어 발사체
        event.registerEntityRenderer(ModEntities.THROWN_SPEAR.get(), ThrownSpearRenderer::new);            // 요구 #305
        event.registerEntityRenderer(ModEntities.INFECTED_CHICKEN.get(), com.example.encroach.client.render.InfectedChickenRenderer::new);
        event.registerEntityRenderer(ModEntities.COCKATRICE_EGG.get(), com.example.encroach.client.render.CockatriceEggRenderer::new);
        event.registerEntityRenderer(ModEntities.INFECTED_SPIDER.get(), com.example.encroach.client.render.InfectedSpiderRenderer::new);
        event.registerEntityRenderer(ModEntities.SPIDER_WEB.get(), net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.BRISTLE_LARVA.get(),
                c -> new com.example.encroach.client.render.SeaRenderer<>(c, new com.example.encroach.client.model.BristleLarvaModel(c.bakeLayer(BRISTLE_LARVA_LAYER)), "bristle_larva", 0.3F));
        event.registerEntityRenderer(ModEntities.WORM_PROJECTILE.get(), com.example.encroach.client.render.BeamRenderer::new);
        event.registerEntityRenderer(ModEntities.BILE_BLADDER.get(), net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.BILE_PACK.get(), com.example.encroach.client.render.BilePackRenderer::new);
        // 수중 감염체 2세대: SeaRenderer (옆으로 쓰러지지 않고 모델이 사망 동작)
        event.registerEntityRenderer(ModEntities.TENTACLE_BINDER.get(),
                c -> new com.example.encroach.client.render.SeaRenderer<>(c, new com.example.encroach.client.model.TentacleBinderModel(c.bakeLayer(TENTACLE_BINDER_LAYER)), "tentacle_binder", 0.8F));
        event.registerEntityRenderer(ModEntities.GUTTED_SALMON.get(),
                c -> new com.example.encroach.client.render.SeaRenderer<>(c, new com.example.encroach.client.model.GuttedSalmonModel(c.bakeLayer(GUTTED_SALMON_LAYER)), "gutted_salmon", 0.3F));
        event.registerEntityRenderer(ModEntities.TIDEMAW.get(),
                c -> new com.example.encroach.client.render.SeaRenderer<>(c, new com.example.encroach.client.model.TidemawModel(c.bakeLayer(TIDEMAW_LAYER)), "tidemaw", 1.4F));
        event.registerEntityRenderer(ModEntities.WAILING_DOLPHIN.get(),
                c -> new com.example.encroach.client.render.SeaRenderer<>(c, new com.example.encroach.client.model.WailingDolphinModel(c.bakeLayer(WAILING_DOLPHIN_LAYER)), "wailing_dolphin", 0.6F));
        event.registerEntityRenderer(ModEntities.ROTMINE_TURTLE.get(),
                c -> new com.example.encroach.client.render.SeaRenderer<>(c, new com.example.encroach.client.model.RotmineTurtleModel(c.bakeLayer(ROTMINE_TURTLE_LAYER)), "rotmine_turtle", 0.8F));
        event.registerEntityRenderer(ModEntities.MIMIC_AXOLOTL.get(),
                c -> new HostRenderer<>(c, new com.example.encroach.client.model.MimicAxolotlModel(c.bakeLayer(MIMIC_AXOLOTL_LAYER)), "mimic_axolotl", 0.4F));
        // 보스: 전용 렌더러 (1/2페이즈 텍스처 교체, 1.6배)
        event.registerEntityRenderer(ModEntities.ABYSSAL_ELDER.get(),
                c -> new com.example.encroach.client.render.AbyssalElderRenderer(c, new com.example.encroach.client.model.AbyssalElderModel(c.bakeLayer(ABYSSAL_ELDER_LAYER))));
        // 투사체: 모델 없이 직접 그리는 광선/가시
        event.registerEntityRenderer(ModEntities.ELDER_SHOCKWAVE.get(), com.example.encroach.client.render.BeamRenderer::new);
        event.registerEntityRenderer(ModEntities.SPENT_INJECTOR.get(), com.example.encroach.client.render.SpentInjectorRenderer::new);
        event.registerEntityRenderer(ModEntities.RESONANCE_CORE.get(), com.example.encroach.client.render.BeamRenderer::new);   // 광폭화 파훼용 공명체
        event.registerEntityRenderer(ModEntities.SPINE_DART.get(), com.example.encroach.client.render.BeamRenderer::new);
        event.registerEntityRenderer(ModEntities.JAVELIN_MISSILE.get(), com.example.encroach.client.render.JavelinMissileRenderer::new);   // 요구 #263
        event.registerEntityRenderer(ModEntities.INFECTED_CRAWLER.get(),
                c -> new HostRenderer<>(c, new InfectedCrawlerModel(c.bakeLayer(INFECTED_CRAWLER_LAYER)), "infected_crawler", 0.6F));
        event.registerEntityRenderer(ModEntities.HEADLESS.get(),
                c -> new HostRenderer<>(c, new HeadlessModel(c.bakeLayer(HEADLESS_LAYER)), "headless", 0.5F));
        event.registerEntityRenderer(ModEntities.HEAD_CRAWLER.get(),
                c -> new HostRenderer<>(c, new HeadCrawlerModel(c.bakeLayer(HEAD_CRAWLER_LAYER)), "head_crawler", 0.4F));
        event.registerEntityRenderer(ModEntities.SPLITFACE.get(),
                c -> new HostRenderer<>(c, new SplitfaceModel(c.bakeLayer(SPLITFACE_LAYER)), "splitface", 0.5F));
        event.registerEntityRenderer(ModEntities.SPLIT_HEAD.get(),
                c -> new HostRenderer<>(c, new SplitHeadModel(c.bakeLayer(SPLIT_HEAD_LAYER)), "split_head", 0.4F));
        event.registerEntityRenderer(ModEntities.GOLEM_ROCK.get(), GolemRockRenderer::new);
        event.registerBlockEntityRenderer(com.example.encroach.block.ModBlockEntities.INFESTED_EGG.get(), InfestedEggRenderer::new);
        event.registerBlockEntityRenderer(com.example.encroach.casino.CasinoRegistry.MACHINE_BE.get(), com.example.encroach.client.casino.RouletteMachineRenderer::new);
        event.registerEntityRenderer(ModEntities.INFECTED_GOLEM.get(),
                c -> new HostRenderer<>(c, new InfectedGolemModel(c.bakeLayer(INFECTED_GOLEM_LAYER)), "infected_golem", 1.0F));
        event.registerEntityRenderer(ModEntities.BROOD_MAGGOT.get(),
                c -> new HostRenderer<>(c, new BroodMaggotModel(c.bakeLayer(BROOD_MAGGOT_LAYER)), "brood_maggot", 0.25F) {
                    @Override protected void scale(com.example.encroach.entity.infected.BroodMaggotEntity e, com.mojang.blaze3d.vertex.PoseStack pose, float pt) {
                        pose.scale(0.55F, 0.55F, 0.55F);                     // 알에서 나오는 작은 구더기 크기
                    }
                });
        event.registerEntityRenderer(ModEntities.INFECTED_BAT.get(),
                c -> new HostRenderer<>(c, new InfectedBatModel(c.bakeLayer(INFECTED_BAT_LAYER)), "infected_bat", 0.25F));
        event.registerEntityRenderer(ModEntities.INFECTED_PHANTOM.get(),
                c -> new HostRenderer<>(c, new InfectedPhantomModel(c.bakeLayer(INFECTED_PHANTOM_LAYER)), "infected_phantom", 0.6F) {
                    @Override protected void scale(com.example.encroach.entity.infected.InfectedPhantomEntity e, com.mojang.blaze3d.vertex.PoseStack pose, float pt) {
                        pose.scale(1.3F, 1.3F, 1.3F);                       // 팬텀보다 살짝 큼
                    }
                });
        event.registerEntityRenderer(ModEntities.BROOD_CARRIER.get(),
                c -> new HostRenderer<>(c, new BroodCarrierModel(c.bakeLayer(BROOD_CARRIER_LAYER)), "brood_carrier", 0.6F));
        event.registerEntityRenderer(ModEntities.FLESH_CHUNK.get(),
                c -> new HostRenderer<>(c, new FleshChunkModel(c.bakeLayer(FLESH_CHUNK_LAYER)), "flesh_chunk", 0.25F));
        event.registerEntityRenderer(ModEntities.FLESH_AMALGAM.get(),
                c -> new HostRenderer<>(c, new FleshAmalgamModel(c.bakeLayer(FLESH_AMALGAM_LAYER)), "flesh_amalgam", 1.0F));
        event.registerEntityRenderer(ModEntities.SCREAMER.get(),
                c -> new HostRenderer<>(c, new ScreamerModel(c.bakeLayer(SCREAMER_LAYER)), "screamer", 1.0F));
        event.registerEntityRenderer(ModEntities.COLONY_MOTHER.get(),                                // v4 네 발 짐승 (받은 모델 그대로) · 4페이즈 붉은 발광 텍스처
                c -> new com.example.encroach.client.render.ColonyMotherRenderer(c, new com.example.encroach.client.model.ColonyMotherModel<>(c.bakeLayer(com.example.encroach.client.model.ColonyMotherModel.LAYER_LOCATION))));
        event.registerEntityRenderer(ModEntities.ROPEN.get(), com.example.encroach.client.render.RopenRenderer::new);
        event.registerEntityRenderer(ModEntities.ROPEN_SPORE.get(), net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.ALP_MITE.get(), com.example.encroach.client.render.AlpMiteRenderer::new);
        event.registerEntityRenderer(ModEntities.TSUCHIKOROBI.get(), com.example.encroach.client.render.TsuchikorobiRenderer::new);
        event.registerEntityRenderer(ModEntities.CIGARETTE_BUTT.get(), com.example.encroach.client.render.CigaretteButtRenderer::new);
        event.registerEntityRenderer(ModEntities.COMPANION_DOG.get(), com.example.encroach.client.render.CompanionDogRenderer::new);
        event.registerEntityRenderer(ModEntities.NACHZEHRER.get(),                                   // 나흐체러: 시체 + 기생체 다리 (등의 눈 하나만 빛남)
                c -> new com.example.encroach.client.render.SeaRenderer<>(c, new com.example.encroach.client.model.NachzehrerModel<>(c.bakeLayer(com.example.encroach.client.model.NachzehrerModel.LAYER_LOCATION)), "nachzehrer", 0.9F));
        event.registerEntityRenderer(ModEntities.ENCROACH_TUMOR.get(),
                c -> new com.example.encroach.client.render.SeaRenderer<>(c, new com.example.encroach.client.model.EncroachTumorModel(c.bakeLayer(ENCROACH_TUMOR_LAYER)), "encroach_tumor", 0.5F));
        event.registerEntityRenderer(ModEntities.CORPSE.get(), CorpseRenderer::new);
        event.registerEntityRenderer(ModEntities.ACR_RIFLEMAN.get(), PmcRenderer::new);
        event.registerEntityRenderer(ModEntities.ACR_SHOTGUNNER.get(), PmcRenderer::new);
        event.registerEntityRenderer(ModEntities.ACR_SNIPER.get(), PmcRenderer::new);
        event.registerEntityRenderer(ModEntities.ACR_PURIFIER.get(), PmcRenderer::new);
        event.registerEntityRenderer(ModEntities.STATE_POLICE.get(), PmcRenderer::new);
        event.registerEntityRenderer(ModEntities.STATE_POLICE_RIOT.get(), PmcRenderer::new);
        event.registerEntityRenderer(ModEntities.STATE_SOLDIER.get(), PmcRenderer::new);
        event.registerEntityRenderer(ModEntities.STATE_SOLDIER_MG.get(), PmcRenderer::new);
        event.registerEntityRenderer(ModEntities.CROW_POST.get(), PmcRenderer::new);   // 까마귀 우편 정보상 (12/11)
        event.registerEntityRenderer(ModEntities.TOW_TRUCK.get(), com.example.encroach.client.render.TowTruckRenderer::new);   // 녹슨 바퀴 견인차 소품 (12/12)
        for (var t : java.util.List.of(ModEntities.WHEEL_LEADER, ModEntities.WHEEL_GUNNER, ModEntities.WHEEL_TOOL, ModEntities.WHEEL_SNIPER)) event.registerEntityRenderer(t.get(), PmcRenderer::new);   // 녹슨 바퀴 (12/12)
        for (var t : java.util.List.of(ModEntities.FANG_LEADER, ModEntities.FANG_BEATER, ModEntities.FANG_TRAPPER, ModEntities.FANG_SHOOTER)) event.registerEntityRenderer(t.get(), PmcRenderer::new);   // 굶주린 송곳니 (12/12)
        for (var t : java.util.List.of(ModEntities.VIGIL_PRIEST, ModEntities.VIGIL_GUIDE, ModEntities.VIGIL_KEEPER, ModEntities.VIGIL_FOLLOWER)) event.registerEntityRenderer(t.get(), PmcRenderer::new);   // 비질리아 (12/12)
        event.registerEntityRenderer(ModEntities.BOSS_VIDA.get(), PmcRenderer::new);                                                   // 단독 보스 비다 (12/13)
        for (var t : java.util.List.of(ModEntities.GANG_LEADER, ModEntities.GANG_GUNNER, ModEntities.GANG_RUSHER, ModEntities.GANG_MELEE, ModEntities.GANG_DECOY))
            event.registerEntityRenderer(t.get(), PmcRenderer::new);   // 갱단 잿빛 이빨 (12/11)
        event.registerEntityRenderer(ModEntities.CITIZEN.get(), PmcRenderer::new);
        event.registerEntityRenderer(ModEntities.TRADER.get(), PmcRenderer::new);
        event.registerEntityRenderer(ModEntities.INFECTED_CREEPER.get(),
                c -> new HostRenderer<>(c, new InfectedCreeperModel(c.bakeLayer(INFECTED_CREEPER_LAYER)), "infected_creeper", 0.5F));
    }

    /** 감염 알 애니메이션용 둥근 OBJ 모델들 (블록에 직접 붙지 않으므로 따로 불러옴) */
    @SubscribeEvent
    public static void registerModels(net.neoforged.neoforge.client.event.ModelEvent.RegisterAdditional event) {
        for (var m : InfestedEggRenderer.PETALS) event.register(m);
        event.register(InfestedEggRenderer.CORE);
        event.register(InfestedEggRenderer.EMBRYO);
        event.register(InfestedEggRenderer.ROOTS);
        com.example.encroach.client.SmokeClient.registerModels(event::register);
        if (EncroachMod.TACZ) com.example.encroach.compat.AmmoIcons.register(event::register);      // 잠식 탄 그림 (12/7)
    }

    @SubscribeEvent
    public static void registerGui(RegisterGuiLayersEvent event) {
        event.registerAboveAll(EncroachMod.id("struggle"), StruggleHud::render);   // 힘겨루기 게이지
        DrugOverlay.register(event);                                                 // 약물: 시야 협착·부정맥 비네트
        event.registerBelow(net.neoforged.neoforge.client.gui.VanillaGuiLayers.HOTBAR, EncroachMod.id("javelin_clu"), JavelinHud::render);   // 재블린 조준 장치 화면 (요구 #265)
    }

    private EncroachClient() {}
}
