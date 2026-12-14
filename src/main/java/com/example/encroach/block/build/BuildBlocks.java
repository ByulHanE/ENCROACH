package com.example.encroach.block.build;

import com.example.encroach.block.prop.Props;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** 자동 생성 (tools/tex/gen_java.py): 건물용 오리지날 블록 59종 (외벽·커튼월·실내 바닥·벽·지붕). 텍스처 32×32 + LabPBR */
public final class BuildBlocks {
    private BuildBlocks() {}
    public static final List<DeferredItem<BlockItem>> ITEMS = new ArrayList<>();
    static <T extends Block> DeferredBlock<T> reg(String name, Supplier<T> sup) {
        DeferredBlock<T> b = Props.BLOCKS.register(name, sup);
        ITEMS.add(Props.ITEMS.registerSimpleBlockItem(name, b));
        return b;
    }
    /** Props 가 레지스터에 올리기 전에 이 클래스를 불러 등록을 끝내게 함 */
    public static void init() {}

    public static final DeferredBlock<Block> BRICK_RED = reg("brick_red", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> BRICK_BROWN = reg("brick_brown", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> BRICK_TAN = reg("brick_tan", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> BRICK_PAINTED = reg("brick_painted", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> BROWNSTONE = reg("brownstone", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> LIMESTONE = reg("limestone", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> LIMESTONE_TRIM = reg("limestone_trim", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> GRANITE_DARK = reg("granite_dark", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> GRANITE_ROSE = reg("granite_rose", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> MARBLE_WHITE = reg("marble_white", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> DECO_TERRACOTTA = reg("deco_terracotta", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> PRECAST_LIGHT = reg("precast_light", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> PRECAST_WARM = reg("precast_warm", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> CONCRETE_BOARD = reg("concrete_board", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> CMU_BLOCK = reg("cmu_block", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> METAL_PANEL_DARK = reg("metal_panel_dark", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 6.0F).sound(SoundType.METAL)));
    public static final DeferredBlock<Block> METAL_PANEL_SILVER = reg("metal_panel_silver", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 6.0F).sound(SoundType.METAL)));
    public static final DeferredBlock<Block> CORRUGATED_STEEL = reg("corrugated_steel", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 6.0F).sound(SoundType.METAL)));
    public static final DeferredBlock<Block> CORRUGATED_RED = reg("corrugated_red", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(3.0F, 6.0F).sound(SoundType.METAL)));
    public static final DeferredBlock<Block> SIDING_WHITE = reg("siding_white", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(2.0F, 3.0F).sound(SoundType.WOOD).ignitedByLava()));
    public static final DeferredBlock<Block> SIDING_BLUE = reg("siding_blue", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(2.0F, 3.0F).sound(SoundType.WOOD).ignitedByLava()));
    public static final DeferredBlock<Block> SIDING_SAGE = reg("siding_sage", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(2.0F, 3.0F).sound(SoundType.WOOD).ignitedByLava()));
    public static final DeferredBlock<Block> SIDING_YELLOW = reg("siding_yellow", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(2.0F, 3.0F).sound(SoundType.WOOD).ignitedByLava()));
    public static final DeferredBlock<Block> STUCCO_CREAM = reg("stucco_cream", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<TransparentBlock> CURTAIN_BLUE = reg("curtain_blue", () -> new TransparentBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(0.6F).sound(SoundType.GLASS).noOcclusion().isValidSpawn((s, l, p, e) -> false).isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false)));
    public static final DeferredBlock<TransparentBlock> CURTAIN_DARK = reg("curtain_dark", () -> new TransparentBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.6F).sound(SoundType.GLASS).noOcclusion().isValidSpawn((s, l, p, e) -> false).isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false)));
    public static final DeferredBlock<TransparentBlock> CURTAIN_GREEN = reg("curtain_green", () -> new TransparentBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(0.6F).sound(SoundType.GLASS).noOcclusion().isValidSpawn((s, l, p, e) -> false).isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false)));
    public static final DeferredBlock<TransparentBlock> CURTAIN_SILVER = reg("curtain_silver", () -> new TransparentBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(0.6F).sound(SoundType.GLASS).noOcclusion().isValidSpawn((s, l, p, e) -> false).isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false)));
    public static final DeferredBlock<Block> CARPET_TILE_GRAY = reg("carpet_tile_gray", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(0.8F).sound(SoundType.WOOL).ignitedByLava()));
    public static final DeferredBlock<Block> CARPET_TILE_BLUE = reg("carpet_tile_blue", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).strength(0.8F).sound(SoundType.WOOL).ignitedByLava()));
    public static final DeferredBlock<Block> CARPET_BEIGE = reg("carpet_beige", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.8F).sound(SoundType.WOOL).ignitedByLava()));
    public static final DeferredBlock<Block> VINYL_TILE = reg("vinyl_tile", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> VINYL_TILE_GREEN = reg("vinyl_tile_green", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> CERAMIC_TILE = reg("ceramic_tile", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> CERAMIC_TILE_BLUE = reg("ceramic_tile_blue", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> HARDWOOD_OAK = reg("hardwood_oak", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0F, 3.0F).sound(SoundType.WOOD).ignitedByLava()));
    public static final DeferredBlock<Block> HARDWOOD_WALNUT = reg("hardwood_walnut", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(2.0F, 3.0F).sound(SoundType.WOOD).ignitedByLava()));
    public static final DeferredBlock<Block> TERRAZZO = reg("terrazzo", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> POLISHED_CONCRETE = reg("polished_concrete", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> DRYWALL_WHITE = reg("drywall_white", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> DRYWALL_BEIGE = reg("drywall_beige", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> DRYWALL_SAGE = reg("drywall_sage", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GREEN).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> CEILING_TILE = reg("ceiling_tile", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> ROOF_MEMBRANE = reg("roof_membrane", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> ROOF_GRAVEL = reg("roof_gravel", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> SUBWAY_TILE_WHITE = reg("subway_tile_white", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> SUBWAY_TILE_RED = reg("subway_tile_red", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> SUBWAY_TILE_GREEN = reg("subway_tile_green", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> SUBWAY_TILE_BLUE = reg("subway_tile_blue", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> SUBWAY_TILE_AMBER = reg("subway_tile_amber", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> TACTILE_PAVING = reg("tactile_paving", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> TUNNEL_LINING = reg("tunnel_lining", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> RAIL_BALLAST = reg("rail_ballast", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> RUNWAY_CONCRETE = reg("runway_concrete", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> WHITE_STONE_SMOOTH = reg("white_stone_smooth", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> WHITE_STONE_COLUMN = reg("white_stone_column", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.8F, 6.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> STEEL_PLATE = reg("steel_plate", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 6.0F).sound(SoundType.METAL)));
    public static final DeferredBlock<Block> PATINA_SHEET = reg("patina_sheet", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(3.0F, 6.0F).sound(SoundType.METAL)));
    public static final DeferredBlock<Block> BRONZE_SHEET = reg("bronze_sheet", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(3.0F, 6.0F).sound(SoundType.METAL)));
}
