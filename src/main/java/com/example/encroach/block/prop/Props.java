package com.example.encroach.block.prop;

import com.example.encroach.EncroachMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * 격리 도시 건물의 오리지날 오브젝트 20종 (모델·텍스처는 tools/props/gen.py 가 만듦).
 * 집: 냉장고·가스레인지·브라운관 TV / 사무실: 컴퓨터·서류 캐비닛·사무용 의자·정수기·자판기
 * 공용: 소화기·비상구 표시등·천장 형광등·쓰레기봉투 / 연구소: 원심분리기·현미경·배양 용기·생물 폐기물 통·의약품 보관함
 * 공장: 드럼통·공구함·철제 선반
 */
public final class Props {
    private Props() {}
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EncroachMod.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EncroachMod.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EncroachMod.MOD_ID);
    public static final List<DeferredItem<BlockItem>> ALL_ITEMS = new ArrayList<>();

    static BlockBehaviour.Properties props(MapColor c, SoundType s, float hard) {
        return BlockBehaviour.Properties.of().mapColor(c).sound(s).strength(hard, hard * 2).noOcclusion().pushReaction(PushReaction.BLOCK);
    }
    static <B extends Block> DeferredBlock<B> reg(String name, Supplier<B> sup) {
        DeferredBlock<B> b = BLOCKS.register(name, sup);
        ALL_ITEMS.add(ITEMS.registerSimpleBlockItem(name, b));
        return b;
    }
    static final SoundEvent METAL_OPEN = SoundEvents.IRON_DOOR_OPEN, DRAWER = SoundEvents.BARREL_OPEN;

    // 집
    public static final DeferredBlock<PropContainerBlock.Tall> FRIDGE = reg("fridge", () -> new PropContainerBlock.Tall(
            props(MapColor.QUARTZ, SoundType.METAL, 2.5F), PropShapes.FRIDGE_LOWER, PropShapes.FRIDGE_UPPER, 27, SoundEvents.CHEST_OPEN));
    public static final DeferredBlock<PropBlock> STOVE = reg("stove", () -> new PropBlock(props(MapColor.QUARTZ, SoundType.METAL, 2.5F), PropShapes.STOVE));
    public static final DeferredBlock<PropBlock> CRT_TV = reg("crt_tv", () -> new PropBlock(props(MapColor.SAND, SoundType.STONE, 1.0F), PropShapes.CRT_TV));
    // 사무실
    public static final DeferredBlock<PropBlock> COMPUTER = reg("computer", () -> new PropBlock(props(MapColor.COLOR_BLACK, SoundType.STONE, 1.0F), PropShapes.COMPUTER));
    public static final DeferredBlock<PropContainerBlock> FILING_CABINET = reg("filing_cabinet", () -> new PropContainerBlock(
            props(MapColor.COLOR_GRAY, SoundType.METAL, 2.5F), PropShapes.FILING_CABINET, 18, DRAWER));
    public static final DeferredBlock<PropBlock> OFFICE_CHAIR = reg("office_chair", () -> new PropBlock(props(MapColor.COLOR_BLACK, SoundType.WOOL, 0.8F), PropShapes.OFFICE_CHAIR));
    public static final DeferredBlock<WaterCoolerBlock> WATER_COOLER = reg("water_cooler", () -> new WaterCoolerBlock(
            props(MapColor.QUARTZ, SoundType.METAL, 1.5F), PropShapes.WATER_COOLER_LOWER, PropShapes.WATER_COOLER_UPPER));
    public static final DeferredBlock<VendingMachineBlock> VENDING_MACHINE = reg("vending_machine", () -> new VendingMachineBlock(
            props(MapColor.COLOR_RED, SoundType.METAL, 4.0F).lightLevel(s -> s.getValue(VendingMachineBlock.STOCK) > 0 ? 6 : 0),
            PropShapes.VENDING_MACHINE_LOWER, PropShapes.VENDING_MACHINE_UPPER));
    // 공용
    public static final DeferredBlock<PropBlock> FIRE_EXTINGUISHER = reg("fire_extinguisher", () -> new PropBlock(props(MapColor.COLOR_RED, SoundType.METAL, 1.0F), PropShapes.FIRE_EXTINGUISHER));
    public static final DeferredBlock<PropBlock> EXIT_SIGN = reg("exit_sign", () -> new PropBlock(props(MapColor.COLOR_GREEN, SoundType.GLASS, 0.6F).lightLevel(s -> 8).noCollission(), PropShapes.EXIT_SIGN));
    public static final DeferredBlock<CeilingLightBlock> CEILING_LIGHT = reg("ceiling_light", () -> new CeilingLightBlock(
            props(MapColor.SNOW, SoundType.GLASS, 0.6F).lightLevel(s -> s.getValue(BlockStateProperties.LIT) ? 14 : 0).noCollission(), PropShapes.CEILING_LIGHT));
    public static final DeferredBlock<PropBlock> TRASH_BAGS = reg("trash_bags", () -> new PropBlock(props(MapColor.COLOR_BLACK, SoundType.WOOL, 0.3F), PropShapes.TRASH_BAGS));
    // 연구소
    public static final DeferredBlock<PropBlock> CENTRIFUGE = reg("centrifuge", () -> new PropBlock(props(MapColor.QUARTZ, SoundType.METAL, 2.0F), PropShapes.CENTRIFUGE));
    public static final DeferredBlock<PropBlock> MICROSCOPE = reg("microscope", () -> new PropBlock(props(MapColor.QUARTZ, SoundType.METAL, 1.0F), PropShapes.MICROSCOPE));
    public static final DeferredBlock<TallPropBlock> CULTURE_VAT = reg("culture_vat", () -> new TallPropBlock(
            props(MapColor.COLOR_LIGHT_GREEN, SoundType.GLASS, 3.0F).lightLevel(s -> 7), PropShapes.CULTURE_VAT_LOWER, PropShapes.CULTURE_VAT_UPPER));
    public static final DeferredBlock<PropContainerBlock> BIOHAZARD_BIN = reg("biohazard_bin", () -> new PropContainerBlock(
            props(MapColor.COLOR_YELLOW, SoundType.METAL, 1.5F), PropShapes.BIOHAZARD_BIN, 9, METAL_OPEN));
    public static final DeferredBlock<PropContainerBlock> MEDICINE_CABINET = reg("medicine_cabinet", () -> new PropContainerBlock(
            props(MapColor.SNOW, SoundType.METAL, 1.5F), PropShapes.MEDICINE_CABINET, 9, SoundEvents.WOODEN_TRAPDOOR_OPEN));
    // 공장
    public static final DeferredBlock<PropBlock> OIL_DRUM = reg("oil_drum", () -> new PropBlock(props(MapColor.COLOR_BLUE, SoundType.METAL, 2.5F), PropShapes.OIL_DRUM));
    public static final DeferredBlock<PropContainerBlock> TOOL_CHEST = reg("tool_chest", () -> new PropContainerBlock(
            props(MapColor.COLOR_RED, SoundType.METAL, 3.0F), PropShapes.TOOL_CHEST, 18, DRAWER));
    public static final DeferredBlock<PropBlock> METAL_SHELF = reg("metal_shelf", () -> new PropBlock(props(MapColor.METAL, SoundType.METAL, 2.0F), PropShapes.METAL_SHELF));

    // v3: 바닐라 상자·통 대신 쓰는 오리지날 수납 (집·가게 = 나무 트렁크, 창고·보급 = 군용 보급 상자)
    public static final DeferredBlock<PropContainerBlock> STORAGE_TRUNK = reg("storage_trunk", () -> new PropContainerBlock(
            props(MapColor.WOOD, SoundType.WOOD, 2.0F), PropShapes2.STORAGE_TRUNK, 27, SoundEvents.CHEST_OPEN));
    public static final DeferredBlock<PropContainerBlock> SUPPLY_CRATE = reg("supply_crate", () -> new PropContainerBlock(
            props(MapColor.COLOR_GREEN, SoundType.METAL, 2.5F), PropShapes2.SUPPLY_CRATE, 27, SoundEvents.BARREL_OPEN));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PropContainerBlockEntity>> CONTAINER_BE = BLOCK_ENTITIES.register("prop_container",
            () -> BlockEntityType.Builder.of(PropContainerBlockEntity::new, FRIDGE.get(), FILING_CABINET.get(), BIOHAZARD_BIN.get(), MEDICINE_CABINET.get(), TOOL_CHEST.get(), STORAGE_TRUNK.get(), SUPPLY_CRATE.get()).build(null));

    public static void register(IEventBus bus) {
        Props2.init();                                                     // 2차 오브젝트(거리·차량·시설·간판·로고) 등록
        com.example.encroach.block.build.BuildBlocks.init();            // 건물용 블록 (외벽·커튼월·바닥·벽·지붕)
        com.example.encroach.block.build.BuildShapes.init();            // v4: 반 블록·계단·배터리 뱅크 (광물 블록 대신)
        BLOCKS.register(bus); ITEMS.register(bus); BLOCK_ENTITIES.register(bus);
    }
}
