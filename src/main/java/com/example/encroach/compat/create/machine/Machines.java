package com.example.encroach.compat.create.machine;

import com.example.encroach.EncroachMod;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.kinetics.base.IRotate.SpeedLevel;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.*;

/**
 * 잠식 Create 기계 (12/8 · 35차 정리) — Create 회전력으로 움직이는 기능성 블록 8종. Create 가 있어야 켜짐 (EncroachMod 가 이름으로 찾아 부름, 없으면 빌드에서 빠짐).
 * 공통: 축은 아래(주 블록)에서 받음 · 부하(su/RPM) · 최소 속도 · 빠를수록 빨리 처리 · 깔때기/벨트/슈트로 아이템, 파이프로 유체 · 고글 정보 · 렌치로 회수.
 *  생존: 냉장고(가로 2 × 높이 2) · 통조림 기계
 *  방어: 자동 포탑 · 감시 탐조등 · 감염체 레이더
 *  가공: 고물 분해기 · 바이오 연료 정제기(3 × 3 × 높이 2)
 *  연구: 조직 분석기 (감염 조직 표본 → 감염체 분석 보고서: 약점 · 저항 · 대응법)
 */
public final class Machines {
    private Machines() {}

    /** 슬롯: in = 넣는 칸, out = 나오는 칸, store = 넣고 빼는 보관 칸. fluid = 탱크 mB. parts = 주 블록 말고 차지하는 칸 (북쪽을 볼 때, x+ = 동 · z+ = 남) */
    public enum Kind {
        REFRIGERATOR("refrigerator", 3, SpeedLevel.NONE, 0, 0, 36, 0, Cat.SURVIVAL, new int[][]{{1, 0, 0}, {0, 1, 0}, {1, 1, 0}}),
        CANNING_MACHINE("canning_machine", 4, SpeedLevel.MEDIUM, 2, 1, 0, 4000, Cat.SURVIVAL, new int[0][]),
        SENTRY_TURRET("sentry_turret", 8, SpeedLevel.MEDIUM, 0, 0, 9, 0, Cat.DEFENSE, new int[0][]),
        SEARCHLIGHT("searchlight", 3, SpeedLevel.NONE, 0, 0, 0, 0, Cat.DEFENSE, new int[0][]),
        INFECTED_RADAR("infected_radar", 2, SpeedLevel.NONE, 0, 0, 0, 0, Cat.DEFENSE, new int[0][]),
        SCRAP_RECYCLER("scrap_recycler", 6, SpeedLevel.MEDIUM, 1, 4, 0, 0, Cat.PROCESS, new int[0][]),
        BIOFUEL_REFINERY("biofuel_refinery", 14, SpeedLevel.MEDIUM, 2, 1, 0, 0, Cat.PROCESS, cube(-1, 1, 0, 1, -1, 1)),
        TISSUE_ANALYZER("tissue_analyzer", 4, SpeedLevel.MEDIUM, 2, 1, 0, 0, Cat.RESEARCH, new int[0][]),
        // ---- Create 10종 (12/8 · 36) — 회전으로 돌고, 뒤 빨간 단자로 전기로도 돎
        MEAT_GRINDER("meat_grinder", 6, SpeedLevel.MEDIUM, 1, 2, 0, 0, Cat.SURVIVAL, new int[0][]),
        DOUGH_MIXER("dough_mixer", 6, SpeedLevel.MEDIUM, 2, 1, 0, 4000, Cat.SURVIVAL, new int[0][]),
        NOODLE_MAKER("noodle_maker", 4, SpeedLevel.MEDIUM, 2, 1, 0, 0, Cat.SURVIVAL, new int[0][]),
        ICE_MAKER("ice_maker", 4, SpeedLevel.MEDIUM, 0, 1, 0, 4000, Cat.SURVIVAL, new int[0][]),
        COMPOST_PRESS("compost_press", 4, SpeedLevel.MEDIUM, 1, 2, 0, 0, Cat.PROCESS, new int[0][]),
        // ---- 전기 10종 (12/8 · 36) — 전기로만 돎 (축 없음), Create 와 맞물림
        ELECTRIC_PUMP("electric_pump", 8, 0, 0, 0, 4000),
        POWER_METER("power_meter", 0, 0, 0, 0, 0);

        public final String id; public final double stress; public final SpeedLevel speed;
        public final int ins, outs, store, fluid; public final Cat cat; public final int[][] parts;
        /** 전기 전용 (축 없음) · 전기로 돌 때 쓰는 FE/틱 */
        public final boolean elec; final int fe;
        Kind(String id, double stress, SpeedLevel speed, int ins, int outs, int store, int fluid, Cat cat, int[][] parts) {
            this.id = id; this.stress = stress; this.speed = speed; this.ins = ins; this.outs = outs; this.store = store; this.fluid = fluid; this.cat = cat; this.parts = parts;
            this.elec = false; this.fe = (int) Math.ceil(stress * 4);
        }
        Kind(String id, int fe, int ins, int outs, int store, int fluid) {
            this.id = id; this.stress = 0; this.speed = SpeedLevel.NONE; this.ins = ins; this.outs = outs; this.store = store; this.fluid = fluid; this.cat = Cat.ELECTRIC; this.parts = new int[0][];
            this.elec = true; this.fe = fe;
        }
        public int slots() { return ins + outs + store; }
        /** 넣는 칸 · 나오는 칸으로 일하는 기계 (제빙기처럼 넣는 칸 없이 나오기만 해도) */
        public boolean processes() { return ins > 0 || (outs > 0 && store == 0); }
        public boolean big() { return parts.length > 0; }
        /** 회전과 전기가 동시에 있어야 돎 (자동 포탑 · 감시 탐조등 · 감염체 레이더) */
        public boolean both() { return this == SENTRY_TURRET || this == SEARCHLIGHT || this == INFECTED_RADAR; }
        /** 전기 단자 (북쪽 기준 px) — Create 기계: 뒤 빨간 입력 하나 · 전기 기기: 종류마다 */
        public com.example.encroach.compat.create.electric.Spec spec() {
            var S = net.minecraft.core.Direction.SOUTH; var W = net.minecraft.core.Direction.WEST; var E = net.minecraft.core.Direction.EAST;
            switch (this) {
                case POWER_METER: return new com.example.encroach.compat.create.electric.Spec(id, 2000, 4096, 4096, false, false,
                        List.of(com.example.encroach.compat.create.electric.Spec.p(-0.5, 6, 8, W)), List.of(com.example.encroach.compat.create.electric.Spec.p(16.5, 6, 8, E)));
                default: break;
            }
            double[] p = switch (this) {
                case REFRIGERATOR -> new double[]{8, 3, 16.4};
                case CANNING_MACHINE -> new double[]{8, 4, 16.6};
                case SENTRY_TURRET -> new double[]{8, 2.5, 15.6};
                case SEARCHLIGHT -> new double[]{8, 1.5, 14.6};
                case INFECTED_RADAR -> new double[]{8, 3.5, 14.6};
                case SCRAP_RECYCLER -> new double[]{8, 3, 15.6};
                case BIOFUEL_REFINERY -> new double[]{8, 6, 31.4};           // 모델 한계(32) 안쪽
                case TISSUE_ANALYZER -> new double[]{8, 2, 15.6};
                case ELECTRIC_PUMP -> new double[]{8, 14.6, 8};
                default -> new double[]{8, 3, 16.6};
            };
            var face = this == ELECTRIC_PUMP ? net.minecraft.core.Direction.UP : S;
            return new com.example.encroach.compat.create.electric.Spec(id, 8000, 512, 0, true, false,
                    List.of(com.example.encroach.compat.create.electric.Spec.p(p[0], p[1], p[2], face)), List.of());
        }
        /** 전기로 돌 때 쓰는 양 (FE/틱) — Create 기계는 부하 × 64 RPM ÷ 16 (전기 모터와 같은 값) */
        public int elecCost() { return fe; }
    }
    public enum Cat { SURVIVAL, DEFENSE, PROCESS, RESEARCH, ELECTRIC }
    static int[][] cube(int x0, int x1, int y0, int y1, int z0, int z1) {
        List<int[]> l = new ArrayList<>();
        for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) if (x != 0 || y != 0 || z != 0) l.add(new int[]{x, y, z});
        return l.toArray(new int[0][]);
    }
    /** 북쪽 기준 칸 → 실제 방향으로 돌린 자리 (블록 상태의 y 회전과 같음) */
    public static BlockPos partPos(BlockPos master, Direction facing, int[] o) {
        int x = o[0], z = o[2];
        int rx = switch (facing) { case EAST -> -z; case SOUTH -> -x; case WEST -> z; default -> x; };
        int rz = switch (facing) { case EAST -> x; case SOUTH -> -z; case WEST -> -x; default -> z; };
        return master.offset(rx, o[1], rz);
    }

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EncroachMod.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EncroachMod.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EncroachMod.MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, EncroachMod.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, EncroachMod.MOD_ID);
    public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, EncroachMod.MOD_ID);

    /** 감염 조직 표본 · 분석 보고서가 가리키는 감염체 종류 */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> SPECIMEN = COMPONENTS.registerComponentType("specimen",
            b -> b.persistent(ResourceLocation.CODEC).networkSynchronized(ResourceLocation.STREAM_CODEC));

    public static final Map<Kind, DeferredBlock<MachineBlock>> BLOCK = new EnumMap<>(Kind.class);
    static {
        for (Kind k : Kind.values()) {
            BlockBehaviour.Properties p = BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.5F, 6.0F).sound(SoundType.METAL).noOcclusion();
            if (k.big()) p = p.pushReaction(PushReaction.BLOCK);
            if (k == Kind.REFRIGERATOR) p = p.sound(SoundType.NETHERITE_BLOCK);
            final BlockBehaviour.Properties fp = p;
            DeferredBlock<MachineBlock> b = BLOCKS.register(k.id, () -> new MachineBlock(k, fp));
            BLOCK.put(k, b);
            ITEMS.register(k.id, () -> new BlockItem(b.get(), new Item.Properties()));
        }
    }
    /** 큰 기계의 나머지 칸 (보이지 않음, 주 블록으로 이어짐) */
    public static final DeferredBlock<MachinePartBlock> PART = BLOCKS.register("machine_part", () -> new MachinePartBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).strength(2.5F, 6.0F).sound(SoundType.METAL).noOcclusion().noLootTable().pushReaction(PushReaction.BLOCK)));
    public static final DeferredItem<SpecimenItem> TISSUE = ITEMS.register("infected_tissue", () -> new SpecimenItem(false, new Item.Properties().stacksTo(16)));
    public static final DeferredItem<SpecimenItem> REPORT = ITEMS.register("infected_report", () -> new SpecimenItem(true, new Item.Properties().stacksTo(1)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MachineBE>> BE = BLOCK_ENTITIES.register("create_machine", () ->
            BlockEntityType.Builder.of((pos, st) -> new MachineBE(Machines.BE.get(), pos, st), BLOCK.entrySet().stream().filter(x -> !x.getKey().elec).map(x -> x.getValue().get()).toArray(MachineBlock[]::new)).build(null));
    /** 전기 전용 기기 (축 그림 없음) */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MachineBE>> EBE = BLOCK_ENTITIES.register("electric_machine", () ->
            BlockEntityType.Builder.of((pos, st) -> new MachineBE(Machines.EBE.get(), pos, st), BLOCK.entrySet().stream().filter(x -> x.getKey().elec).map(x -> x.getValue().get()).toArray(MachineBlock[]::new)).build(null));
    public static final DeferredHolder<MenuType<?>, MenuType<MachineMenu>> MENU = MENUS.register("create_machine", () -> IMenuTypeExtension.create(MachineMenu::client));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("machines", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.encroach.machines"))
            .icon(() -> new ItemStack(BLOCK.get(Kind.SENTRY_TURRET).get()))
            .displayItems((params, out) -> {
                for (var h : ITEMS.getEntries()) {
                    if (h.get() == REPORT.get()) continue;
                    if (h.get() instanceof BlockItem bi && bi.getBlock() instanceof MachineBlock mb && mb.kind.elec) continue;   // 전기 기기는 전기 탭에
                    out.accept(h.get());
                }
            })
            .build());

    // ---------------------------------------------------------------- 등록
    public static void init(IEventBus modBus) {
        BLOCKS.register(modBus); ITEMS.register(modBus); BLOCK_ENTITIES.register(modBus); MENUS.register(modBus); TABS.register(modBus); COMPONENTS.register(modBus);
        modBus.addListener(Machines::caps);
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent e) -> e.enqueueWork(() -> {
            for (Kind k : Kind.values()) if (!k.elec) BlockStressValues.IMPACTS.register(BLOCK.get(k).get(), () -> k.stress);
        }));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.ItemTooltipEvent e) -> {
            String id = e.getItemStack().getDescriptionId();
            if (id.startsWith("block.encroach.") && e.getItemStack().getItem() instanceof BlockItem bi && bi.getBlock() instanceof MachineBlock mb) {
                if (net.minecraft.locale.Language.getInstance().has(id + ".how")) e.getToolTip().add(Component.translatable(id + ".how").withStyle(ChatFormatting.DARK_AQUA));
                Kind k = mb.kind;
                e.getToolTip().add(Component.translatable("tooltip.encroach.machine.kinetic", (int) k.stress, Component.translatable("tooltip.encroach.machine.speed." + k.speed.name().toLowerCase(Locale.ROOT))).withStyle(ChatFormatting.GRAY));
                if (k.both()) e.getToolTip().add(Component.translatable("tooltip.encroach.machine.both", k.elecCost()).withStyle(ChatFormatting.GOLD));
                if (k.big()) e.getToolTip().add(Component.translatable("tooltip.encroach.machine.size." + k.id).withStyle(ChatFormatting.GOLD));
            }
        });
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(SpecimenItem::onDrops);
        modBus.addListener((net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent e) -> {          // 전기 기기 · 셔터 → 전기 탭
            if (!e.getTabKey().equals(com.example.encroach.compat.create.electric.Electric.TAB.getKey())) return;
            for (Kind k : Kind.values()) if (k.elec) e.accept(BLOCK.get(k).get());
        });
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) MachineClient.init(modBus);
    }

    private static void caps(RegisterCapabilitiesEvent e) {
        for (var t : List.of(BE.get(), EBE.get())) {
            e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, t, (be, side) -> be.kind.slots() > 0 ? be.automation : null);
            e.registerBlockEntity(Capabilities.FluidHandler.BLOCK, t, (be, side) -> be.kind.fluid > 0 ? be.tank : null);
            e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, t, (be, side) -> be.node.fe());                         // 다른 모드 FE 도 주고받음
        }
        e.registerBlock(Capabilities.ItemHandler.BLOCK, (l, p, st, be, side) -> l.getBlockEntity(MachinePartBlock.masterOf(p, st)) instanceof MachineBE m && m.kind.slots() > 0 ? m.automation : null, PART.get());
        e.registerBlock(Capabilities.FluidHandler.BLOCK, (l, p, st, be, side) -> l.getBlockEntity(MachinePartBlock.masterOf(p, st)) instanceof MachineBE m && m.kind.fluid > 0 ? m.tank : null, PART.get());
    }
}
