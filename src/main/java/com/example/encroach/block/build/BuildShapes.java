package com.example.encroach.block.build;

import com.example.encroach.block.prop.Props;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.function.Supplier;

/** 자동 생성 (tools/tex/gen_shapes.py): v4 광물 블록 대신 쓰는 오리지날 블록 중 반 블록·계단·배터리 뱅크 (요구 #133) */
public final class BuildShapes {
    private BuildShapes() {}
    static <T extends Block> DeferredBlock<T> reg(String name, Supplier<T> sup) {
        DeferredBlock<T> b = Props.BLOCKS.register(name, sup);
        BuildBlocks.ITEMS.add(Props.ITEMS.registerSimpleBlockItem(name, b));
        return b;
    }
    public static void init() {}

    public static final DeferredBlock<SlabBlock> WHITE_STONE_SMOOTH_SLAB = reg("white_stone_smooth_slab", () -> new SlabBlock(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<SlabBlock> PATINA_SHEET_SLAB = reg("patina_sheet_slab", () -> new SlabBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(3.0F, 6.0F).sound(SoundType.METAL)));
    public static final DeferredBlock<SlabBlock> ASPHALT_SLAB = reg("asphalt_slab", () -> new SlabBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<SlabBlock> ROAD_LINE_YELLOW_SLAB = reg("road_line_yellow_slab", () -> new SlabBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<SlabBlock> ROAD_LINE_WHITE_SLAB = reg("road_line_white_slab", () -> new SlabBlock(BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<StairBlock> WHITE_STONE_SMOOTH_STAIRS = reg("white_stone_smooth_stairs", () -> new StairBlock(BuildBlocks.WHITE_STONE_SMOOTH.get().defaultBlockState(), BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<BatteryBlock> BATTERY_BANK = reg("battery_bank", () -> new BatteryBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 6.0F).sound(SoundType.METAL)));

    /** 배터리 뱅크: 옛 레드스톤 블록 자리 — 둘레에 신호 15 (대피소 비상등 등) */
    public static final class BatteryBlock extends Block {
        public BatteryBlock(BlockBehaviour.Properties p) { super(p); }
        @Override public boolean isSignalSource(net.minecraft.world.level.block.state.BlockState s) { return true; }
        @Override public int getSignal(net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.BlockGetter l, net.minecraft.core.BlockPos p, net.minecraft.core.Direction d) { return 15; }
    }
}
