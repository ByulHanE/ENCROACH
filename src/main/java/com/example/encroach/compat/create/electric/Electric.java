package com.example.encroach.compat.create.electric;

import com.example.encroach.EncroachMod;
import com.example.encroach.compat.create.electric.DeviceBlock.Kind;
import com.simibubi.create.api.stress.BlockStressValues;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.*;

/**
 * 잠식 전기 (12/8) — Create 연동 전기 시스템. Create 가 있어야 켜짐(EncroachMod 가 이름으로 찾아 init 을 부름, Create 가 없으면 빌드에서도 빠짐).
 *  · 단위 FE (다른 모드 전기와 같음) — 배터리 · 축전기 · 발전기 · FE 단자는 다른 모드 기계와 FE 를 주고받음
 *  · 배선: MISERY 식 전선(WireItem) — 출력 단자 → 고정점들 → 입력 단자
 *  · Create: 회전 발전기(회전→전기) · 전기 모터(전기→회전) · 고글로 보면 전기 정보 · 렌치로 돌리기/회수
 *  · 잠식 기계: 전기 레인지 위 가스버너는 부탄 없이 조리, 전기 모터로 정수 필터 등 Create 기계를 돌림
 */
public final class Electric {
    private Electric() {}

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EncroachMod.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EncroachMod.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EncroachMod.MOD_ID);
    public static final DeferredRegister<net.minecraft.world.entity.EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, EncroachMod.MOD_ID);
    /** 페달 자전거 안장 (12/10 · 69) */
    public static final DeferredHolder<net.minecraft.world.entity.EntityType<?>, net.minecraft.world.entity.EntityType<PedalSeat>> PEDAL_SEAT = ENTITIES.register("pedal_seat",
            () -> net.minecraft.world.entity.EntityType.Builder.<PedalSeat>of(PedalSeat::new, net.minecraft.world.entity.MobCategory.MISC).sized(0.2F, 0.2F).noSummon().clientTrackingRange(8).updateInterval(4).build("pedal_seat"));
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, EncroachMod.MOD_ID);

    static BlockBehaviour.Properties metal() { return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.0F, 6.0F).sound(SoundType.METAL).noOcclusion(); }

    public static final Map<Kind, DeferredBlock<DeviceBlock>> DEVICES = new EnumMap<>(Kind.class);
    static {
        for (Kind k : Kind.values()) {
            if (k == Kind.FENCE_ENERGIZER) continue;                                    // 울타리 일체형 블록은 따로 (FenceEnergizerBlock)
            BlockBehaviour.Properties p = metal();
            if (k == Kind.LAMP || k == Kind.FLOODLIGHT || k == Kind.SIREN) p = p.sound(SoundType.LANTERN);
            if (k == Kind.WIND || k == Kind.SOLAR) p = p.strength(1.5F, 4.0F);
            if (k == Kind.UTILITY_POLE) p = p.sound(SoundType.WOOD).mapColor(MapColor.WOOD);
            if (k == Kind.STREET_LAMP) p = p.sound(SoundType.LANTERN);
            final BlockBehaviour.Properties fp = p;
            DeferredBlock<DeviceBlock> b = BLOCKS.register(k.spec.id(), () -> new DeviceBlock(k, fp));
            DEVICES.put(k, b);
            ITEMS.register(k.spec.id(), () -> new BlockItem(b.get(), new Item.Properties()));
        }
    }
    /** 키 큰 기기 윗칸 (12/9 · 56): 아이템 없음 */
    public static final DeferredBlock<DevicePartBlock> POLE_PART = BLOCKS.register("utility_pole_part", () -> new DevicePartBlock(Kind.UTILITY_POLE, metal().sound(SoundType.WOOD).mapColor(MapColor.WOOD)));
    public static final DeferredBlock<DevicePartBlock> LAMP_PART = BLOCKS.register("electric_street_lamp_part", () -> new DevicePartBlock(Kind.STREET_LAMP, metal().sound(SoundType.LANTERN)));
    public static final DeferredBlock<KineticGenBlock> KINETIC_GEN = BLOCKS.register("kinetic_generator", () -> new KineticGenBlock(false, metal()));
    public static final DeferredBlock<ElectricFenceBlock> FENCE = BLOCKS.register("electric_fence", () -> new ElectricFenceBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).strength(3.0F, 6.0F).sound(SoundType.CHAIN).noOcclusion().requiresCorrectToolForDrops()));
    /** 울타리 발전기 (12/8 · 44): 전기 울타리 칸에 바로 설치되는 일체형 */
    public static final DeferredBlock<FenceEnergizerBlock> ENERGIZER = BLOCKS.register(Spec.FENCE_ENERGIZER.id(), () -> new FenceEnergizerBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).strength(3.0F, 6.0F).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops()));
    static {
        ITEMS.register(Spec.FENCE_ENERGIZER.id(), () -> new FenceEnergizerItem(ENERGIZER.get(), new Item.Properties()));
        ITEMS.register("kinetic_generator", () -> new BlockItem(KINETIC_GEN.get(), new Item.Properties()));
        ITEMS.register("electric_fence", () -> new BlockItem(FENCE.get(), new Item.Properties()));
    }
    /** 지중 전선 (12/8) */
    public static final DeferredBlock<BuriedCableBlock> BURIED_CABLE = BLOCKS.register("buried_cable", () -> new BuriedCableBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_BLACK).strength(0.8F, 3.0F).sound(SoundType.WOOL)));
    static { ITEMS.register("buried_cable", () -> new BuriedCableItem(BURIED_CABLE.get(), new Item.Properties())); }
    public static final DeferredItem<WireItem> WIRE = ITEMS.register("electric_wire", () -> new WireItem(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<WireCutterItem> CUTTER = ITEMS.register("wire_cutter", () -> new WireCutterItem(new Item.Properties().durability(250)));
    public static final DeferredItem<Item> GASOLINE = ITEMS.register("gasoline_can", () -> new Item(new Item.Properties().stacksTo(4)));
    /** 전구 (내구도 = 켜져 있을 수 있는 초) · 탄 전구 (12/8) */
    public static final DeferredItem<BulbItem> BULB = ITEMS.register("light_bulb", () -> new BulbItem(false, new Item.Properties().durability(BulbItem.LIFE)));
    public static final DeferredItem<BulbItem> BURNT_BULB = ITEMS.register("burnt_bulb", () -> new BulbItem(true, new Item.Properties().stacksTo(16)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DeviceBE>> DEVICE_BE = BLOCK_ENTITIES.register("electric_device", () -> {
        net.minecraft.world.level.block.Block[] bs = java.util.stream.Stream.concat(DEVICES.values().stream().map(DeferredBlock::get), java.util.stream.Stream.of(ENERGIZER.get())).toArray(net.minecraft.world.level.block.Block[]::new);
        return BlockEntityType.Builder.of((pos, st) -> new DeviceBE(Electric.DEVICE_BE.get(), pos, st), bs).build(null);
    });
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticElecBE>> KINETIC_BE = BLOCK_ENTITIES.register("electric_kinetic",
            () -> BlockEntityType.Builder.of((pos, st) -> new KineticElecBE(Electric.KINETIC_BE.get(), pos, st), KINETIC_GEN.get()).build(null));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("electric", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.encroach.electric"))
            .icon(() -> new ItemStack(KINETIC_GEN.get()))
            .displayItems((params, out) -> { for (var h : ITEMS.getEntries()) out.accept(h.get()); })
            .build());

    // ---------------------------------------------------------------- 등록
    public static void init(IEventBus modBus) {
        BLOCKS.register(modBus); ITEMS.register(modBus); BLOCK_ENTITIES.register(modBus); TABS.register(modBus); ENTITIES.register(modBus);
        modBus.addListener(Electric::caps);
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent e) -> e.enqueueWork(() -> {
            BlockStressValues.IMPACTS.register(KINETIC_GEN.get(), () -> 8.0);                       // 회전 발전기: 8 su/RPM
            com.example.encroach.cooking.CampStoveBlockEntity.ELECTRIC = Electric::stoveHeat;        // 전기 레인지 위 가스버너
        }));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(Electric::loot);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.ItemTooltipEvent e) -> {   // 블록 아이템 설명 (.how)
            String id = e.getItemStack().getDescriptionId();
            if (id.startsWith("block.encroach.") && net.minecraft.locale.Language.getInstance().has(id + ".how")
                    && ITEMS.getEntries().stream().anyMatch(h -> h.get() == e.getItemStack().getItem()))
                e.getToolTip().add(Component.translatable(id + ".how").withStyle(ChatFormatting.DARK_AQUA));
        });
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) ElecClient.init(modBus);
    }

    private static void caps(RegisterCapabilitiesEvent e) {
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, DEVICE_BE.get(), (be, side) -> be.node.spec.feIn() || be.node.spec.feOut() ? be.node.fe() : null);
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, KINETIC_BE.get(), (be, side) -> be.node.fe());
    }

    // ---------------------------------------------------------------- 상자 전리품 (Create 가 있을 때만 — JSON 에 넣으면 Create 가 없을 때 표가 깨짐)
    private record Drop(String id, int weight, int min, int max) {}
    private static final Map<String, Object[]> LOOT = Map.of(
            "city_warehouse", new Object[]{0.18F, List.of(new Drop("gasoline_can", 4, 1, 2), new Drop("electric_wire", 4, 2, 6), new Drop("car_battery", 2, 1, 1), new Drop("electric_lamp", 2, 1, 2), new Drop("wire_cutter", 1, 1, 1), new Drop("light_bulb", 4, 1, 1))},
            "city_house", new Object[]{0.12F, List.of(new Drop("gasoline_can", 3, 1, 1), new Drop("electric_wire", 3, 1, 3), new Drop("car_battery", 1, 1, 1), new Drop("electric_lamp", 2, 1, 1), new Drop("light_bulb", 3, 1, 1),
                    new Drop("electric_kettle", 1, 1, 1), new Drop("shortwave_radio", 1, 1, 1), new Drop("microwave", 1, 1, 1))},
            "city_apartment", new Object[]{0.12F, List.of(new Drop("gasoline_can", 3, 1, 1), new Drop("electric_wire", 3, 1, 3), new Drop("electric_lamp", 2, 1, 1), new Drop("light_bulb", 3, 1, 1),
                    new Drop("electric_kettle", 1, 1, 1), new Drop("vacuum_sealer", 1, 1, 1), new Drop("microwave", 1, 1, 1))},
            "state_shelter", new Object[]{0.15F, List.of(new Drop("gasoline_can", 3, 1, 2), new Drop("car_battery", 2, 1, 1), new Drop("electric_wire", 3, 2, 4), new Drop("floodlight", 1, 1, 1), new Drop("light_bulb", 2, 1, 1))},
            "acr_supply", new Object[]{0.12F, List.of(new Drop("gasoline_can", 3, 1, 2), new Drop("electric_wire", 2, 2, 4), new Drop("alarm_siren", 1, 1, 1), new Drop("circuit_breaker", 1, 1, 1), new Drop("battery_rack", 1, 1, 1), new Drop("shortwave_radio", 1, 1, 1), new Drop("electric_purifier", 1, 1, 1))},
            "city_office", new Object[]{0.08F, List.of(new Drop("circuit_breaker", 1, 1, 1))});
    @SuppressWarnings("unchecked")
    private static void loot(net.neoforged.neoforge.event.LootTableLoadEvent e) {
        var n = e.getName();
        if (!EncroachMod.MOD_ID.equals(n.getNamespace()) || !n.getPath().startsWith("chests/")) return;
        Object[] v = LOOT.get(n.getPath().substring(7));
        if (v == null) return;
        var pool = net.minecraft.world.level.storage.loot.LootPool.lootPool()
                .setRolls(net.minecraft.world.level.storage.loot.providers.number.ConstantValue.exactly(1))
                .when(net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition.randomChance((Float) v[0]));
        for (Drop d : (List<Drop>) v[1]) {
            Item it = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(EncroachMod.id(d.id()));
            var en = net.minecraft.world.level.storage.loot.entries.LootItem.lootTableItem(it).setWeight(d.weight());
            if (d.max() > 1) en.apply(net.minecraft.world.level.storage.loot.functions.SetItemCountFunction.setCount(
                    net.minecraft.world.level.storage.loot.providers.number.UniformGenerator.between(d.min(), d.max())));
            pool.add(en);
        }
        e.getTable().addPool(pool.build());
    }

    // ---------------------------------------------------------------- 도우미
    public static ElecNode nodeAt(BlockGetter l, BlockPos p) {
        if (l == null || p == null) return null;
        var st = l.getBlockState(p);
        if (st.getBlock() instanceof DevicePartBlock) p = DevicePartBlock.base(st, p);           // 윗칸 → 본체
        BlockEntity be = l.getBlockEntity(p);
        return be instanceof ElecHolder h ? h.node() : null;
    }
    static boolean stoveHeat(Level l, BlockPos stove) {
        return l.getBlockEntity(stove.below()) instanceof DeviceBE be && be.kind == Kind.RANGE && be.heat();
    }
    /** 울타리 발전기에 이어진 전기 울타리 (옆 · 위 · 아래로 이어짐) */
    static Set<BlockPos> fenceFrom(Level l, BlockPos start, int max) {
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> q = new ArrayDeque<>();
        if (l.getBlockState(start).getBlock() instanceof ElectricFenceBlock) { seen.add(start.immutable()); q.add(start.immutable()); }      // 일체형: 자기 칸부터
        for (Direction d : Direction.values()) { BlockPos n = start.relative(d); if (l.getBlockState(n).getBlock() instanceof ElectricFenceBlock) { seen.add(n); q.add(n); } }
        while (!q.isEmpty() && seen.size() < max) {
            BlockPos p = q.poll();
            for (Direction d : Direction.values()) {
                BlockPos n = p.relative(d);
                if (!seen.contains(n) && l.getBlockState(n).getBlock() instanceof ElectricFenceBlock) { seen.add(n); q.add(n); }
            }
        }
        return seen;
    }
    public static String fmt(int fe) {
        if (fe >= 1_000_000) return String.format("%.2fM", fe / 1e6);
        if (fe >= 10_000) return String.format("%.1fk", fe / 1e3);
        return String.valueOf(fe);
    }
    /** Create 고글 줄 */
    public static void goggle(List<Component> tip, Component name, ElecNode n) {
        tip.add(Component.literal("    ").append(Component.translatable("goggles.encroach.elec.title")).withStyle(ChatFormatting.GOLD));
        if (n.spec == Spec.FENCE_ENERGIZER) tip.add(Component.literal("    ").append(Component.translatable("goggles.encroach.elec.no_store")).withStyle(ChatFormatting.WHITE));   // 저장 없이 바로 씀
        else tip.add(Component.literal("    ").append(Component.translatable("goggles.encroach.elec.stored", fmt(n.energy), fmt(n.spec.capacity()))).withStyle(ChatFormatting.WHITE));
        tip.add(Component.literal("    ").append(Component.translatable("goggles.encroach.elec.flow", n.lastIn, n.lastOut, n.lastUse)).withStyle(ChatFormatting.GRAY));
        int c = 0; for (Cable x : n.out) if (x != null) c++;
        int i = 0; for (BlockPos x : n.inFrom) if (x != null) i++;
        tip.add(Component.literal("    ").append(Component.translatable("goggles.encroach.elec.ports", i, n.spec.ins(), c, n.spec.outs())).withStyle(ChatFormatting.DARK_GRAY));
    }
}
