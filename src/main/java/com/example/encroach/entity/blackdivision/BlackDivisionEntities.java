package com.example.encroach.entity.blackdivision;

import com.example.encroach.client.model.BlackDivisionGuardModel;
import com.example.encroach.client.model.BlackDivisionWedgeModel;
import com.example.encroach.client.renderer.BlackDivisionGuardRenderer;
import com.example.encroach.client.renderer.BlackDivisionWedgeRenderer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 블랙 디비전 엔티티 · 스폰 알 등록 — 모드 본체 생성자에서 한 줄: {@code BlackDivisionEntities.init(modEventBus);}
 * ID: encroach:black_division_wedge · encroach:black_division_guard (+ _spawn_egg). 규칙: 몹마다 스폰 알(사용자 2026-12-16).
 */
public final class BlackDivisionEntities {
    public static final String MODID = "encroach";
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, MODID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<BlackDivisionWedge>> WEDGE = ENTITIES.register("black_division_wedge",
            () -> EntityType.Builder.<BlackDivisionWedge>of(BlackDivisionWedge::new, MobCategory.MONSTER).sized(0.6F, 1.8F).eyeHeight(1.62F)
                    .clientTrackingRange(10).build("black_division_wedge"));
    public static final DeferredHolder<EntityType<?>, EntityType<BlackDivisionGuard>> GUARD = ENTITIES.register("black_division_guard",
            () -> EntityType.Builder.<BlackDivisionGuard>of(BlackDivisionGuard::new, MobCategory.MONSTER).sized(0.6F, 1.8F).eyeHeight(1.62F)
                    .clientTrackingRange(10).build("black_division_guard"));

    public static final DeferredItem<DeferredSpawnEggItem> WEDGE_EGG = ITEMS.register("black_division_wedge_spawn_egg",
            () -> new DeferredSpawnEggItem(WEDGE, 0x13161A, 0xB3201C, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> GUARD_EGG = ITEMS.register("black_division_guard_spawn_egg",
            () -> new DeferredSpawnEggItem(GUARD, 0x2E3238, 0x636C76, new Item.Properties()));

    private BlackDivisionEntities() {}

    public static void init(IEventBus modBus) {
        ENTITIES.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(BlackDivisionEntities::attributes);
        modBus.addListener(BlackDivisionEntities::tabs);
        if (FMLEnvironment.dist.isClient()) Client.init(modBus);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(WEDGE.get(), BlackDivisionWedge.createAttributes().build());
        event.put(GUARD.get(), BlackDivisionGuard.createAttributes().build());
    }

    private static void tabs(BuildCreativeModeTabContentsEvent event) {
        // 잠식 몹 탭("mobs")에 넣음 — 바닐라 생성 알 탭이 아니라 기존 감염 몹 스폰알과 같은 곳
        if (event.getTabKey() == com.example.encroach.item.ModItems.TAB_MOBS.getKey()) {
            event.accept(WEDGE_EGG.get());
            event.accept(GUARD_EGG.get());
        }
    }

    /** 클라이언트 전용 — 렌더러 · 모델 층 등록 */
    static final class Client {
        static void init(IEventBus modBus) {
            modBus.addListener(Client::renderers);
            modBus.addListener(Client::layers);
        }

        private static void renderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(WEDGE.get(), BlackDivisionWedgeRenderer::new);
            event.registerEntityRenderer(GUARD.get(), BlackDivisionGuardRenderer::new);
        }

        private static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(BlackDivisionWedgeModel.LAYER_LOCATION, BlackDivisionWedgeModel::createBodyLayer);
            event.registerLayerDefinition(BlackDivisionGuardModel.LAYER_LOCATION, BlackDivisionGuardModel::createBodyLayer);
        }
    }
}
