package com.example.encroach.caravan;

import com.example.encroach.EncroachMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 캐러밴 장터 (12/10 · 76, 「잠식 떠돌이 상인 기획서」): 라디오가 "○○ 근처에 장이 선다"고 방송하면 5분 뒤 좌표에 캐러밴 상인(상인 2번)의 캠프가
 * 10분 동안 열림. 캠프 오브젝트 6종은 이벤트로만 생기고(아이템 없음) 장이 끝나면 사라짐 — 상인이 죽으면 짐수레만 남고 재고 30% 가 들어 있음.
 * 모델: tools/caravan/camp_models.py · 상인 차림 · 동작: tools/mobdocs/caravan_merchant/
 */
public final class Caravan {
    private Caravan() {}
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EncroachMod.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EncroachMod.MOD_ID);

    private static BlockBehaviour.Properties fixed(MapColor c, SoundType s) {      // 장 동안은 부술 수 없음 (사라질 때는 이벤트가 치움)
        return BlockBehaviour.Properties.of().mapColor(c).strength(-1F, 3600000F).sound(s).noOcclusion().noLootTable().pushReaction(PushReaction.BLOCK);
    }
    public static final DeferredBlock<CampBlocks.Cart> CART = BLOCKS.register("caravan_cart", () -> new CampBlocks.Cart(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).strength(2.5F, 6F).sound(SoundType.METAL).noOcclusion().noLootTable().pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<CampBlocks.Awning> AWNING = BLOCKS.register("caravan_awning", () -> new CampBlocks.Awning(fixed(MapColor.METAL, SoundType.METAL).noCollission()));
    public static final DeferredBlock<CampBlocks.Display> DISPLAY = BLOCKS.register("caravan_display_crate", () -> new CampBlocks.Display(fixed(MapColor.COLOR_GREEN, SoundType.METAL)));
    public static final DeferredBlock<CampBlocks.Lantern> LANTERN = BLOCKS.register("caravan_lantern_pole", () -> new CampBlocks.Lantern(fixed(MapColor.METAL, SoundType.LANTERN)
            .lightLevel(s -> s.getValue(CampBlocks.Lantern.LIT) ? 12 : 0)));
    public static final DeferredBlock<CampBlocks.Drum> DRUM = BLOCKS.register("caravan_campfire", () -> new CampBlocks.Drum(fixed(MapColor.COLOR_BROWN, SoundType.METAL).lightLevel(s -> 10)));
    public static final DeferredBlock<CampBlocks.Banner> BANNER = BLOCKS.register("caravan_banner", () -> new CampBlocks.Banner(fixed(MapColor.METAL, SoundType.METAL).noCollission()));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CartBE>> CART_BE = BLOCK_ENTITIES.register("caravan_cart",
            () -> BlockEntityType.Builder.of(CartBE::new, CART.get()).build(null));

    public static void init(IEventBus modBus) {
        BLOCKS.register(modBus); BLOCK_ENTITIES.register(modBus);
        NeoForge.EVENT_BUS.addListener(CaravanEvents::serverTick);
        NeoForge.EVENT_BUS.addListener(CaravanEvents::onDeath);
        NeoForge.EVENT_BUS.addListener(com.example.encroach.rep.Reputation::serverTick);            // 국가 세력 평판 (12/10 · 77)
        NeoForge.EVENT_BUS.addListener(com.example.encroach.caravan.dialogue.CaravanDialogue::serverTick);   // 캐러밴 상인 대화
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) com.example.encroach.caravan.dialogue.client.DialogueCamera.init();
    }
}
