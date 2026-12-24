package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.gui.StruggleHud;
import com.example.encroach.client.model.CorpseBonesModel;
import com.example.encroach.client.model.CorpseCocoonModel;
import com.example.encroach.client.model.HeadlessModel;
import com.example.encroach.client.model.InfectedCrawlerModel;
import com.example.encroach.client.model.InfectedHumanModel;
import com.example.encroach.client.npc.PmcRenderer;
import com.example.encroach.client.render.CorpseRenderer;
import com.example.encroach.client.render.HostRenderer;
import com.example.encroach.client.render.InfectedHumanRenderer;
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
    public static final ModelLayerLocation CORPSE_COCOON_LAYER = new ModelLayerLocation(EncroachMod.id("corpse_cocoon"), "main");
    public static final ModelLayerLocation CORPSE_BONES_LAYER = new ModelLayerLocation(EncroachMod.id("corpse_bones"), "main");
    // 바다 감염체 + 보스: 모델 레이어 (createBodyLayer 로 뼈대·UV 를 만들고, 렌더러가 bakeLayer 로 받아 씀)

    /** 메뉴 화면 등록 */
    @SubscribeEvent
    public static void screens(net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event) {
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
        event.registerLayerDefinition(CORPSE_COCOON_LAYER, MobLod.split(CorpseCocoonModel::createBodyLayer));
        event.registerLayerDefinition(CORPSE_BONES_LAYER, MobLod.split(CorpseBonesModel::createBodyLayer));
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.INFECTED_HUMAN.get(), InfectedHumanRenderer::new);
        // 바다 감염체: 공용 HostRenderer(모델 + textures/entity/<이름>.png + <이름>_eyes.png 발광층, 그림자 크기)
        // 그라프비트니르 (보스): 쓰러지지 않고 모델이 사망 동작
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
        // 보스: 전용 렌더러 (1/2페이즈 텍스처 교체, 1.6배)
        // 투사체: 모델 없이 직접 그리는 광선/가시
        event.registerEntityRenderer(ModEntities.SPENT_INJECTOR.get(), com.example.encroach.client.render.SpentInjectorRenderer::new);
        event.registerEntityRenderer(ModEntities.JAVELIN_MISSILE.get(), com.example.encroach.client.render.JavelinMissileRenderer::new);   // 요구 #263
        event.registerEntityRenderer(ModEntities.INFECTED_CRAWLER.get(),
                c -> new HostRenderer<>(c, new InfectedCrawlerModel(c.bakeLayer(INFECTED_CRAWLER_LAYER)), "infected_crawler", 0.6F));
        event.registerEntityRenderer(ModEntities.HEADLESS.get(),
                c -> new HostRenderer<>(c, new HeadlessModel(c.bakeLayer(HEADLESS_LAYER)), "headless", 0.5F));
        event.registerBlockEntityRenderer(com.example.encroach.casino.CasinoRegistry.MACHINE_BE.get(), com.example.encroach.client.casino.RouletteMachineRenderer::new);
        event.registerEntityRenderer(ModEntities.CIGARETTE_BUTT.get(), com.example.encroach.client.render.CigaretteButtRenderer::new);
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
        event.registerEntityRenderer(ModEntities.THROWN_SPEAR.get(), com.example.encroach.client.ThrownSpearRenderer::new);   // 던진 나무 창
        event.registerEntityRenderer(ModEntities.VIDA_CORPSE.get(), com.example.encroach.client.npc.VidaCorpseRenderer::new);   // 비다 시체
        event.registerEntityRenderer(ModEntities.VIDA_GRENADE.get(), net.minecraft.client.renderer.entity.ThrownItemRenderer::new);   // 비다 수류탄 (ThrowableItemProjectile)
        event.registerEntityRenderer(ModEntities.FLARE_PROJECTILE.get(), net.minecraft.client.renderer.entity.ThrownItemRenderer::new);   // 조명탄 (ThrowableItemProjectile)
    }

    /** 추가 OBJ 모델 · 잠식 탄 그림 불러오기 */
    @SubscribeEvent
    public static void registerModels(net.neoforged.neoforge.client.event.ModelEvent.RegisterAdditional event) {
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
