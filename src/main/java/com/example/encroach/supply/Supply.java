package com.example.encroach.supply;

import com.example.encroach.EncroachMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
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
 * 보급 이벤트 (12/9 · 63, 잠식 보급 이벤트 기획서): 켜진 단파 라디오가 방송을 받으면 5분 뒤 낙하산 보급 상자가 좌표에 떨어짐.
 * 상자는 블록이 되고 빨간 신호 연막을 피움 → 감염체가 몰려옴 · 빈손 5초 눌러 잠금 풀기 · 20분 안 열면 다른 생존자 · NPC 가 가져감(사라짐).
 * 아이템이 없는 블록 2개(보급 상자 · 신호 연막통) + 엔티티 1개(낙하 중인 상자) — 만들 수 없고 이벤트로만 생김.
 */
/** 이름 주의 (12/9 · 65): 'supply_crate' 는 이미 오브젝트(Props.SUPPLY_CRATE) 이름이라 보급 이벤트 블록은 airdrop_* 를 씀 */
public final class Supply {
    private Supply() {}
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EncroachMod.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EncroachMod.MOD_ID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, EncroachMod.MOD_ID);

    public static final DeferredBlock<SupplyCrateBlock> CRATE = BLOCKS.register("airdrop_crate", () -> new SupplyCrateBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.WOOD).strength(-1F, 3600000F).sound(SoundType.WOOD).noOcclusion().noLootTable().pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<SupplyFlareBlock> FLARE = BLOCKS.register("airdrop_flare", () -> new SupplyFlareBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_RED).instabreak().sound(SoundType.METAL).noCollission().noOcclusion().noLootTable().lightLevel(s -> 13).pushReaction(PushReaction.DESTROY)));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SupplyCrateBE>> CRATE_BE = BLOCK_ENTITIES.register("airdrop_crate",
            () -> BlockEntityType.Builder.of(SupplyCrateBE::new, CRATE.get()).build(null));
    public static final DeferredHolder<EntityType<?>, EntityType<SupplyDropEntity>> DROP = ENTITIES.register("supply_drop",
            () -> EntityType.Builder.<SupplyDropEntity>of(SupplyDropEntity::new, MobCategory.MISC).sized(1.0F, 1.0F).clientTrackingRange(16).updateInterval(2).build("supply_drop"));

    public static void init(IEventBus modBus) {
        BLOCKS.register(modBus); BLOCK_ENTITIES.register(modBus); ENTITIES.register(modBus);
        NeoForge.EVENT_BUS.addListener(SupplyEvents::serverTick);
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) com.example.encroach.supply.client.SupplyClient.init(modBus);
    }
}
