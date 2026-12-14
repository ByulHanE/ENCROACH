package com.example.encroach.casino;

import com.example.encroach.EncroachMod;
import com.example.encroach.item.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** ㈜임도혁: 전용 단말기 · 룰렛 머신 등록 */
public final class CasinoRegistry {
    private CasinoRegistry() {}
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EncroachMod.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EncroachMod.MOD_ID);

    public static final DeferredBlock<RouletteMachineBlock> MACHINE = BLOCKS.register("idh_roulette_machine", () -> new RouletteMachineBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_RED).strength(3.0F, 6.0F).sound(SoundType.METAL).noOcclusion().pushReaction(PushReaction.BLOCK)
            .lightLevel(s -> s.getValue(RouletteMachineBlock.HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER ? 10 : 4)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RouletteMachineBlockEntity>> MACHINE_BE = BLOCK_ENTITIES.register("idh_roulette_machine",
            () -> BlockEntityType.Builder.of(RouletteMachineBlockEntity::new, MACHINE.get()).build(null));
    public static final DeferredItem<BlockItem> MACHINE_ITEM = ModItems.ITEMS.register("idh_roulette_machine", () -> new BlockItem(MACHINE.get(), new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredItem<TabletItem> TABLET = ModItems.ITEMS.register("idh_tablet", () -> new TabletItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static void init(IEventBus bus) { BLOCKS.register(bus); BLOCK_ENTITIES.register(bus); }
}
