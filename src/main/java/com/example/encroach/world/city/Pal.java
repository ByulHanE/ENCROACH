package com.example.encroach.world.city;

/**
 * 도시 설계도의 블록 팔레트. 설계도는 이 번호(short)만 내놓고, 마인크래프트 쪽(CityBlocks)이 실제 블록으로 바꿈.
 * 미리보기 도구는 같은 번호를 색으로 바꿔 그림. (번호를 바꾸면 두 쪽이 같이 바뀜)
 */
public final class Pal {
    private Pal() {}
    public static final String[] NAME = new String[32767];
    public static final int[] COLOR = new int[32767];
    private static short n = 0;
    private static short d(String name, int rgb) { NAME[n] = name; COLOR[n] = rgb; return n++; }
    /** 다른 모드 블록 (Create): 그 모드가 없으면 fallback 블록 */
    public static final String[] FALLBACK = new String[32767];
    private static short d2(String name, String fallback, int rgb) { FALLBACK[n] = fallback; return d(name, rgb); }

    public static final short AIR = d("minecraft:air", 0);
    // 땅
    public static final short STONE = d("minecraft:stone", 0x7d7d7d), DEEPSLATE = d("minecraft:deepslate", 0x4d4d50), BEDROCK = d("minecraft:bedrock", 0x2a2a2a),
            DIRT = d("minecraft:dirt", 0x866043), GRASS = d("minecraft:grass_block", 0x6a9a3e), SAND = d("minecraft:sand", 0xdbd3a0),
            GRAVEL = d("minecraft:gravel", 0x837e7d), WATER = d("minecraft:water", 0x3a5fd0), SNOW = d("minecraft:snow_block", 0xf5fbfb),
            COARSE = d("minecraft:coarse_dirt", 0x77553b), ANDESITE = d("minecraft:andesite", 0x888888), TUFF = d("minecraft:tuff", 0x6c6d66),
            PODZOL = d("minecraft:podzol", 0x5c4120), MOSS = d("minecraft:moss_block", 0x59732e), PATH = d("minecraft:dirt_path", 0x947a45),
            CALCITE = d("minecraft:calcite", 0xdfe0dc), GRANITE = d("minecraft:granite", 0x95675a);
    // 광석
    public static final short COAL = d("minecraft:coal_ore", 0x6e6e6e), IRON = d("minecraft:iron_ore", 0x8f8274), COPPER = d("minecraft:copper_ore", 0x7d7462),
            GOLD = d("minecraft:gold_ore", 0x8f8a5e), REDSTONE = d("minecraft:redstone_ore", 0x8a5f5f), LAPIS = d("minecraft:lapis_ore", 0x637290),
            DIAMOND = d("minecraft:diamond_ore", 0x79908f), D_IRON = d("minecraft:deepslate_iron_ore", 0x5f5a55), D_GOLD = d("minecraft:deepslate_gold_ore", 0x625d45),
            D_REDSTONE = d("minecraft:deepslate_redstone_ore", 0x634646), D_DIAMOND = d("minecraft:deepslate_diamond_ore", 0x536565), D_LAPIS = d("minecraft:deepslate_lapis_ore", 0x4a5264);
    // 길
    public static final short ASPHALT = d("minecraft:black_concrete", 0x16181c), LINE_Y = d("minecraft:yellow_concrete", 0xf0af15), LINE_W = d("minecraft:white_concrete", 0xcfd5d6),
            SIDEWALK = d("minecraft:smooth_stone", 0x9e9e9e), CURB = d("minecraft:polished_andesite", 0x848685), STONEBRICK = d("minecraft:stone_bricks", 0x7a7a7a),
            MOSSY_BRICK = d("minecraft:mossy_stone_bricks", 0x737a62), CRACKED_BRICK = d("minecraft:cracked_stone_bricks", 0x777574), COBBLE = d("minecraft:cobblestone", 0x7b7b7b),
            MOSSY_COBBLE = d("minecraft:mossy_cobblestone", 0x6e7a5e), COBWEB = d("minecraft:cobweb", 0xe0e0e0);
    // 건물 벽
    public static final short BRICKS = d("minecraft:bricks", 0x965f50), SANDSTONE_S = d("minecraft:smooth_sandstone", 0xe0d6aa), CONC_LG = d("minecraft:light_gray_concrete", 0x7d7d73),
            CONC_G = d("minecraft:gray_concrete", 0x373a3e), QUARTZ = d("encroach:marble_white", 0xece6df), QUARTZ_PILLAR = d("encroach:white_stone_column", 0xe9e3da),
            SMOOTH_QUARTZ = d("encroach:white_stone_smooth", 0xeee8e0), BROWN_TC = d("minecraft:brown_terracotta", 0x4d3324), TERRACOTTA = d("minecraft:terracotta", 0x985e43),
            DS_TILES = d("minecraft:deepslate_tiles", 0x363637), BLACKSTONE_BR = d("minecraft:polished_blackstone_bricks", 0x302b32), POL_DEEPSLATE = d("minecraft:polished_deepslate", 0x484849),
            CHISELED_BRICK = d("minecraft:chiseled_stone_bricks", 0x777777), CUT_SANDSTONE = d("minecraft:cut_sandstone", 0xd9cf9c), RED_SANDSTONE_S = d("minecraft:smooth_red_sandstone", 0xb5622a),
            WHITE_TC = d("minecraft:white_terracotta", 0xd1b2a1), LG_TC = d("minecraft:light_gray_terracotta", 0x876a61), CYAN_TC = d("minecraft:cyan_terracotta", 0x565b5b),
            POL_GRANITE = d("minecraft:polished_granite", 0x9a6a59), CONC_W = d("minecraft:white_concrete", 0xcfd5d6);
    // 유리
    public static final short GLASS = d("minecraft:glass", 0xb9dbe2), GLASS_TINT = d("minecraft:tinted_glass", 0x2b2630), GLASS_LB = d("minecraft:light_blue_stained_glass", 0x6698c8),
            GLASS_GR = d("minecraft:gray_stained_glass", 0x4b4b4b), GLASS_BK = d("minecraft:black_stained_glass", 0x191919), GLASS_CY = d("minecraft:cyan_stained_glass", 0x4c7f99),
            GLASS_GN = d("minecraft:green_stained_glass", 0x667f33), GLASS_LG = d("minecraft:light_gray_stained_glass", 0x999999);
    // 건물용 오리지날 블록 (tools/tex)
    public static final short B_BRICK_RED = d("encroach:brick_red", 0xa16b5b), B_BRICK_BROWN = d("encroach:brick_brown", 0x74584a), B_BRICK_TAN = d("encroach:brick_tan", 0xc5af8b),
            B_BRICK_PAINTED = d("encroach:brick_painted", 0xd7d4cc), B_BROWNSTONE = d("encroach:brownstone", 0x71503f), B_LIMESTONE = d("encroach:limestone", 0xc5bda9),
            B_LIMESTONE_TRIM = d("encroach:limestone_trim", 0xc8c1ad), B_GRANITE_DARK = d("encroach:granite_dark", 0x3e3c3d), B_GRANITE_ROSE = d("encroach:granite_rose", 0xa47e74),
            B_MARBLE_WHITE = d("encroach:marble_white", 0xe0dedb), B_DECO_TERRACOTTA = d("encroach:deco_terracotta", 0xd4c2a0), B_PRECAST_LIGHT = d("encroach:precast_light", 0xb2b0a9),
            B_PRECAST_WARM = d("encroach:precast_warm", 0xaa9e8b), B_CONCRETE_BOARD = d("encroach:concrete_board", 0x918f8a), B_CMU_BLOCK = d("encroach:cmu_block", 0x98968e),
            B_METAL_PANEL_DARK = d("encroach:metal_panel_dark", 0x34383d), B_METAL_PANEL_SILVER = d("encroach:metal_panel_silver", 0xaeb2b7), B_CORRUGATED_STEEL = d("encroach:corrugated_steel", 0x888e91),
            B_CORRUGATED_RED = d("encroach:corrugated_red", 0x943b2d), B_SIDING_WHITE = d("encroach:siding_white", 0xd2d0c9), B_SIDING_BLUE = d("encroach:siding_blue", 0x6f889e),
            B_SIDING_SAGE = d("encroach:siding_sage", 0x7e8d73), B_SIDING_YELLOW = d("encroach:siding_yellow", 0xc7b67e), B_STUCCO_CREAM = d("encroach:stucco_cream", 0xddcfb3),
            B_CURTAIN_BLUE = d("encroach:curtain_blue", 0x496988), B_CURTAIN_DARK = d("encroach:curtain_dark", 0x272d35), B_CURTAIN_GREEN = d("encroach:curtain_green", 0x5b837d),
            B_CURTAIN_SILVER = d("encroach:curtain_silver", 0x9098a0), B_CARPET_TILE_GRAY = d("encroach:carpet_tile_gray", 0x616367), B_CARPET_TILE_BLUE = d("encroach:carpet_tile_blue", 0x394767),
            B_CARPET_BEIGE = d("encroach:carpet_beige", 0xb0a086), B_VINYL_TILE = d("encroach:vinyl_tile", 0xbbb9b3), B_VINYL_TILE_GREEN = d("encroach:vinyl_tile_green", 0x99aa99),
            B_CERAMIC_TILE = d("encroach:ceramic_tile", 0xdfe1df), B_CERAMIC_TILE_BLUE = d("encroach:ceramic_tile_blue", 0xa4bfd0), B_HARDWOOD_OAK = d("encroach:hardwood_oak", 0x946c41),
            B_HARDWOOD_WALNUT = d("encroach:hardwood_walnut", 0x573925), B_TERRAZZO = d("encroach:terrazzo", 0xc8c3b9), B_POLISHED_CONCRETE = d("encroach:polished_concrete", 0x949490),
            B_DRYWALL_WHITE = d("encroach:drywall_white", 0xe7e5df), B_DRYWALL_BEIGE = d("encroach:drywall_beige", 0xd5c9b3), B_DRYWALL_SAGE = d("encroach:drywall_sage", 0xafbba7),
            B_CEILING_TILE = d("encroach:ceiling_tile", 0xd9d7d2), B_ROOF_MEMBRANE = d("encroach:roof_membrane", 0xacaca8), B_ROOF_GRAVEL = d("encroach:roof_gravel", 0x75716c);
    // v3 지하철·교통
    public static final short B_SUBWAY_WHITE = d("encroach:subway_tile_white", 0xe4e4de), B_SUBWAY_RED = d("encroach:subway_tile_red", 0xb03430),
            B_SUBWAY_GREEN = d("encroach:subway_tile_green", 0x2e8a54), B_SUBWAY_BLUE = d("encroach:subway_tile_blue", 0x2c58a8), B_SUBWAY_AMBER = d("encroach:subway_tile_amber", 0xe09628),
            B_TACTILE = d("encroach:tactile_paving", 0xe2be28), B_LINING = d("encroach:tunnel_lining", 0x80807c), B_BALLAST = d("encroach:rail_ballast", 0x5c5854),
            B_RUNWAY = d("encroach:runway_concrete", 0xb2b2ac);
    public static final short[] LINE_TILES = {B_SUBWAY_RED, B_SUBWAY_GREEN, B_SUBWAY_BLUE, B_SUBWAY_AMBER};
    // 소품
    public static final short IRON_BARS = d("minecraft:iron_bars", 0x8b8b8b), LANTERN = d("minecraft:lantern", 0xe8b05a), SEA_LANTERN = d("minecraft:sea_lantern", 0xd6e8e0),
            IRON_BLOCK = d("encroach:steel_plate", 0xdcdcdc), OX_COPPER = d("encroach:patina_sheet", 0x4fab8f), SPRUCE_PLANKS = d("minecraft:spruce_planks", 0x725431),
            SPRUCE_LOG = d("minecraft:spruce_log", 0x3a2717), SPRUCE_SLAB = d("minecraft:spruce_slab[type=bottom]", 0x725431), LEAVES = d("minecraft:oak_leaves[persistent=true]", 0x4a7a2a),
            RAIL_NS = d("minecraft:rail[shape=north_south]", 0x8a7a60), RAIL_EW = d("minecraft:rail[shape=east_west]", 0x8a7a60),
            LADDER_N = d("minecraft:ladder[facing=north]", 0x9c7d4b), LADDER_E = d("minecraft:ladder[facing=east]", 0x9c7d4b),
            LADDER_S = d("minecraft:ladder[facing=south]", 0x9c7d4b), LADDER_W = d("minecraft:ladder[facing=west]", 0x9c7d4b),
            SB_STAIR_N = d("minecraft:stone_brick_stairs[facing=north]", 0x7a7a7a), SB_STAIR_E = d("minecraft:stone_brick_stairs[facing=east]", 0x7a7a7a),
            SB_STAIR_S = d("minecraft:stone_brick_stairs[facing=south]", 0x7a7a7a), SB_STAIR_W = d("minecraft:stone_brick_stairs[facing=west]", 0x7a7a7a),
            ROOF_N = d("minecraft:dark_oak_stairs[facing=north]", 0x42301a), ROOF_E = d("minecraft:dark_oak_stairs[facing=east]", 0x42301a),
            ROOF_S = d("minecraft:dark_oak_stairs[facing=south]", 0x42301a), ROOF_W = d("minecraft:dark_oak_stairs[facing=west]", 0x42301a),
            DARK_PLANKS = d("minecraft:dark_oak_planks", 0x42301a), OAK_PLANKS = d("minecraft:oak_planks", 0xa2834f),
            CONC_RED = d("minecraft:red_concrete", 0x8e2121), CONC_BLUE = d("minecraft:blue_concrete", 0x2c2e8f), CONC_ORANGE = d("minecraft:orange_concrete", 0xe06100),
            CONC_GREEN = d("minecraft:green_concrete", 0x495b24), CONC_CYAN = d("minecraft:cyan_concrete", 0x157788), CONC_YELLOW = LINE_Y,
            STONE_SLAB = d("minecraft:smooth_stone_slab[type=bottom]", 0x9e9e9e),
            ASPHALT_SLAB = d("encroach:asphalt_slab[type=bottom]", 0x16181c), LINE_Y_SLAB = d("encroach:road_line_yellow_slab[type=bottom]", 0xf0af15), LINE_W_SLAB = d("encroach:road_line_white_slab[type=bottom]", 0xcfd5d6), ANDESITE_SLAB = d("minecraft:polished_andesite_slab[type=bottom]", 0x848685),
            QUARTZ_SLAB = d("encroach:white_stone_smooth_slab[type=bottom]", 0xece6df), OAK_FENCE = d("minecraft:oak_fence", 0xa2834f),
            STRIPPED_OAK = d("minecraft:stripped_oak_log", 0xb08f5a), END_ROD = d("minecraft:end_rod", 0xf0e8d8), POL_ANDESITE = CURB,
            BLACK_CONC = ASPHALT, HAY = d("minecraft:hay_block", 0xa88a1a), WHITE_WOOL = d("minecraft:white_wool", 0xe9ecec),
            RED_TC = d("minecraft:red_terracotta", 0x8f3d2e), STONE_BR_SLAB = d("minecraft:stone_brick_slab[type=bottom]", 0x7a7a7a),
            WATER_SRC = WATER, CAULDRON = d("minecraft:cauldron", 0x4a4a4a), IRON_TRAPDOOR = d("minecraft:iron_trapdoor[half=bottom,open=false]", 0xc8c8c8),
            BLUE_ICE = d("minecraft:packed_ice", 0x8db4f0);
    // 공장 개편 (요구 #185)
    public static final short MAGMA_B = d("minecraft:magma_block", 0x8e3f1b), EPOXY_GREEN = d("minecraft:lime_concrete", 0x5ea918),
            CONC_PURPLE = d("minecraft:purple_concrete", 0x64209c), CONC_BLACK = d("minecraft:black_concrete", 0x080a0f),
            SOLAR = d("minecraft:daylight_detector", 0x816b4a), SMOOTH_STONE_B = d("minecraft:smooth_stone", 0x9e9e9e),
            FLARE = d("minecraft:campfire[lit=true]", 0xe0a030), COAL_PILE = d("minecraft:coal_block", 0x101010),
            RUST_PILE = d("minecraft:coarse_dirt", 0x77553b), SAND_PILE = d("minecraft:gravel", 0x837f7e);
    // 문·계단 (건물 안)
    public static final short DOOR_E_L = d("minecraft:spruce_door[facing=east,half=lower,hinge=left,open=false]", 0x6a4d2c),
            DOOR_E_U = d("minecraft:spruce_door[facing=east,half=upper,hinge=left,open=false]", 0x6a4d2c),
            DOOR_W_L = d("minecraft:spruce_door[facing=west,half=lower,hinge=left,open=false]", 0x6a4d2c),
            DOOR_W_U = d("minecraft:spruce_door[facing=west,half=upper,hinge=left,open=false]", 0x6a4d2c),
            HDOOR_N_L = d("minecraft:oak_door[facing=north,half=lower,hinge=left,open=false]", 0x9c7d4b),
            HDOOR_N_U = d("minecraft:oak_door[facing=north,half=upper,hinge=left,open=false]", 0x9c7d4b),
            HDOOR_N_RL = d("minecraft:oak_door[facing=north,half=lower,hinge=right,open=false]", 0x9c7d4b),     // 쌍문 오른짝
            HDOOR_N_RU = d("minecraft:oak_door[facing=north,half=upper,hinge=right,open=false]", 0x9c7d4b),
            HDOOR_S_RL = d("minecraft:oak_door[facing=south,half=lower,hinge=right,open=false]", 0x9c7d4b),
            HDOOR_S_RU = d("minecraft:oak_door[facing=south,half=upper,hinge=right,open=false]", 0x9c7d4b),
            HDOOR_S_L = d("minecraft:oak_door[facing=south,half=lower,hinge=left,open=false]", 0x9c7d4b),
            HDOOR_S_U = d("minecraft:oak_door[facing=south,half=upper,hinge=left,open=false]", 0x9c7d4b),
            OAK_STAIR_S = d("minecraft:oak_stairs[facing=south]", 0xa2834f), OAK_STAIR_N = d("minecraft:oak_stairs[facing=north]", 0xa2834f),
            OAK_STAIR_E = d("minecraft:oak_stairs[facing=east]", 0xa2834f), OAK_STAIR_W = d("minecraft:oak_stairs[facing=west]", 0xa2834f),
            QZ_STAIR_N = d("encroach:white_stone_smooth_stairs[facing=north]", 0xece6df), QZ_STAIR_S = d("encroach:white_stone_smooth_stairs[facing=south]", 0xece6df),
            QZ_STAIR_E = d("encroach:white_stone_smooth_stairs[facing=east]", 0xece6df), QZ_STAIR_W = d("encroach:white_stone_smooth_stairs[facing=west]", 0xece6df),
            IRON_DOOR_L = d("minecraft:iron_door[facing=north,half=lower,hinge=left,open=true]", 0xc8c8c8),
            IRON_DOOR_U = d("minecraft:iron_door[facing=north,half=upper,hinge=left,open=true]", 0xc8c8c8);

    // ---------------------------------------------------------------- 가구 (건물 안)
    /** 방향 순서: 0 북, 1 동, 2 남, 3 서 */
    public static final String[] DIR = {"north", "east", "south", "west"};
    private static short[] four(String fmt, int rgb) { short[] a = new short[4]; for (int i = 0; i < 4; i++) a[i] = d(String.format(fmt, DIR[i]), rgb); return a; }
    static final String[] BED_COLORS = {"white", "light_gray", "red", "blue", "brown", "green"};
    static final int[] BED_RGB = {0xe9ecec, 0x9d9d97, 0xa12722, 0x35399d, 0x724728, 0x546d1b};
    /** BED[(색*4 + 방향)*2 + 부분] — 부분 0 = 발, 1 = 머리. 방향 = 발에서 머리 쪽 */
    public static final short[] BED = new short[BED_COLORS.length * 8];
    static { for (int c = 0; c < BED_COLORS.length; c++) for (int dd = 0; dd < 4; dd++) for (int pt = 0; pt < 2; pt++)
        BED[(c * 4 + dd) * 2 + pt] = d("minecraft:" + BED_COLORS[c] + "_bed[facing=" + DIR[dd] + ",part=" + (pt == 0 ? "foot" : "head") + ",occupied=false]", BED_RGB[c]); }
    public static short bed(int color, int dir, boolean head) { return BED[((color % BED_COLORS.length) * 4 + dir) * 2 + (head ? 1 : 0)]; }
    public static final short[] CHEST = four("encroach:storage_trunk[facing=%s]", 0x7a5636), FURNACE = four("minecraft:furnace[facing=%s,lit=false]", 0x6e6e6e),
            SMOKER = four("minecraft:smoker[facing=%s,lit=false]", 0x5a5148), LECTERN = four("minecraft:lectern[facing=%s,has_book=false]", 0xb48d58),
            CHAIR = four("minecraft:spruce_stairs[facing=%s]", 0x725431), SOFA = four("minecraft:dark_oak_stairs[facing=%s]", 0x42301a),
            LOOM_ = four("minecraft:loom[facing=%s]", 0x9b8063), ANVIL = four("minecraft:chipped_anvil[facing=%s]", 0x4a4a4a),
            CAB_DOOR = four("minecraft:spruce_trapdoor[facing=%s,half=top,open=true]", 0x725431);
    public static final short BARREL = d("encroach:supply_crate[facing=north]", 0x545c3a), BREWING = d("minecraft:brewing_stand", 0x7a6a50),
            SPRUCE_TOP = d("minecraft:spruce_slab[type=top]", 0x725431), STONE_TOP = d("minecraft:smooth_stone_slab[type=top]", 0x9e9e9e),
            QUARTZ_TOP = d("encroach:white_stone_smooth_slab[type=top]", 0xece6df), IRON_TOP = d("minecraft:iron_trapdoor[half=top,open=false]", 0xc8c8c8),
            DARK_TOP = d("minecraft:dark_oak_slab[type=top]", 0x42301a),
            BOOKSHELF = d("minecraft:bookshelf", 0x6b5030), CRAFTING = d("minecraft:crafting_table", 0x8a6236), SINK = d("minecraft:water_cauldron[level=3]", 0x3a5fd0),
            COMPOSTER = d("minecraft:composter[level=0]", 0x6e5030), SMITHING = d("minecraft:smithing_table", 0x3a3a48),
            GRINDSTONE = d("minecraft:grindstone[face=floor,facing=north]", 0x8c8c8c), STONECUTTER = d("minecraft:stonecutter[facing=north]", 0x7d7d7d),
            CARTOGRAPHY = d("minecraft:cartography_table", 0x5c4a36), NOTE_BLOCK = d("minecraft:note_block", 0x6a4a3a),
            POT_FERN = d("minecraft:potted_fern", 0x5a8a3a), POT_DEAD = d("minecraft:potted_dead_bush", 0x8a6a3a), POT_EMPTY = d("minecraft:flower_pot", 0x7a4a38),
            POT_AZALEA = d("minecraft:potted_azalea_bush", 0x5d7a2e),
            CARPET_GRAY = d("minecraft:gray_carpet", 0x3e4447), CARPET_RED = d("minecraft:red_carpet", 0xa12722), CARPET_BROWN = d("minecraft:brown_carpet", 0x724728),
            CARPET_LG = d("minecraft:light_gray_carpet", 0x9d9d97), CARPET_BLUE = d("minecraft:blue_carpet", 0x35399d),
            LANTERN_HANG = d("minecraft:lantern[hanging=true]", 0xe8b05a), CHAIN = d("minecraft:chain[axis=y]", 0x3a3f4a),
            CRATE = d("minecraft:stripped_spruce_wood[axis=y]", 0x735b3b), CRATE2 = d("minecraft:spruce_planks", 0x725431),
            GLASS_PANE = d("minecraft:glass_pane", 0xb9dbe2), WHITE_BANNERLESS = d("minecraft:white_wool", 0xe9ecec);
    public static final short[] CARPETS = {CARPET_GRAY, CARPET_RED, CARPET_BROWN, CARPET_LG, CARPET_BLUE};
    public static final short[] POTS = {POT_FERN, POT_DEAD, POT_EMPTY, POT_AZALEA};
    // ---------------------------------------------------------------- 잠식 오리지날 오브젝트 (encroach:*)
    private static short[] prop(String id, String extra, int rgb) { return four("encroach:" + id + "[facing=%s" + (extra.isEmpty() ? "" : "," + extra) + "]", rgb); }
    public static final short[] FRIDGE_L = prop("fridge", "half=lower", 0xe0ded4), FRIDGE_U = prop("fridge", "half=upper", 0xe0ded4),
            STOVE = prop("stove", "", 0xd8d6cc), TV = prop("crt_tv", "", 0xc6baa0), COMPUTER = prop("computer", "", 0x202226),
            FILING = prop("filing_cabinet", "", 0x787c82), OCHAIR = prop("office_chair", "", 0x343842),
            COOLER_L = prop("water_cooler", "half=lower,level=3", 0xe6e5de), COOLER_U = prop("water_cooler", "half=upper,level=3", 0x6ea0d7),
            COOLER_EL = prop("water_cooler", "half=lower,level=0", 0xe6e5de), COOLER_EU = prop("water_cooler", "half=upper,level=0", 0xaabec4),
            VEND_L = prop("vending_machine", "half=lower,stock=3", 0xa8221e), VEND_U = prop("vending_machine", "half=upper,stock=3", 0xa8221e),
            VEND_EL = prop("vending_machine", "half=lower,stock=0", 0x7a1a18), VEND_EU = prop("vending_machine", "half=upper,stock=0", 0x7a1a18),
            EXT = prop("fire_extinguisher", "", 0xa8221e), EXIT = prop("exit_sign", "", 0x28c864),
            CEIL = prop("ceiling_light", "lit=false", 0xb0b2b4), CEIL_LIT = prop("ceiling_light", "lit=true", 0xfffcec),
            TRASH = prop("trash_bags", "", 0x1c1c1f), CENTRI = prop("centrifuge", "", 0xe6e5de), MICRO = prop("microscope", "", 0xe6e5de),
            VAT_L = prop("culture_vat", "half=lower", 0x70b046), VAT_U = prop("culture_vat", "half=upper", 0x70b046),
            BIN = prop("biohazard_bin", "", 0xd6ac1e), MED = prop("medicine_cabinet", "", 0xf0f0ee),
            DRUM = prop("oil_drum", "", 0x2c528a), TOOL = prop("tool_chest", "", 0xa8221e), MSHELF = prop("metal_shelf", "", 0x565a60);
    // ---------------------------------------------------------------- 거리·차량·시설·간판·로고 (여러 칸 = [방향*N + 부품])
    // v3-8: 주유소·가게 앞·쇼핑몰
    public static final short[] PUMP_CURB = prop("pump_curb", "", 0xd8d8d0);
    public static final short[] PUMP_BOLLARD = prop("pump_bollard", "", 0xd8d8d0);
    public static final short[] ISLAND_BIN = prop("island_bin", "", 0xd8d8d0);
    public static final short[] AIR_STATION = multi("air_station", 2, 0xd8d8d0);
    public static final short[] PROPANE_CAGE = multi("propane_cage", 4, 0xd8d8d0);
    public static final short[] ICE_CHEST = multi("ice_chest", 4, 0xd8d8d0);
    public static final short[] AUTO_DOOR = multi("auto_door", 9, 0xd8d8d0);
    public static final short[] STORE_AWNING = multi("store_awning", 6, 0xd8d8d0);
    public static final short[] PATIO_SET = multi("patio_set", 9, 0xd8d8d0);
    public static final short[] A_FRAME_SIGN = prop("a_frame_sign", "", 0xd8d8d0);
    public static final short[] RECYCLE_BINS = prop("recycle_bins", "", 0xd8d8d0);
    public static final short[] PLANTER_BOX = prop("planter_box", "", 0xd8d8d0);
    public static final short[] MALL_RAILING = prop("mall_railing", "", 0xd8d8d0);
    public static final short[] MALL_CANOPY = multi("mall_canopy", 15, 0xd8d8d0);
    public static final short[] SHOP_COUNTER = multi("shop_counter", 2, 0xd8d8d0);
    public static final short[] CLOTHES_WALL = multi("clothes_wall", 3, 0xd8d8d0);
    public static final short[] FITTING_ROOM = multi("fitting_room", 3, 0xd8d8d0);
    public static final short[] FOLD_TABLE = prop("fold_table", "", 0xd8d8d0);
    public static final short[] SHOE_WALL = multi("shoe_wall", 3, 0xd8d8d0);
    public static final short[] SHOE_BENCH = multi("shoe_bench", 2, 0xd8d8d0);
    public static final short[] TECH_TABLE = prop("tech_table", "", 0xd8d8d0);
    public static final short[] TV_WALL = multi("tv_wall", 3, 0xd8d8d0);
    public static final short[] BOOK_SHELF = multi("book_shelf", 3, 0xd8d8d0);
    public static final short[] BOOK_TABLE = prop("book_table", "", 0xd8d8d0);
    public static final short[] CAFE_COUNTER = multi("cafe_counter", 2, 0xd8d8d0);
    public static final short[] PASTRY_CASE = multi("pastry_case", 2, 0xd8d8d0);
    public static final short[] CAFE_TABLE = prop("cafe_table", "", 0xd8d8d0);
    public static final short[] MENU_BOARD = prop("menu_board", "", 0xd8d8d0);
    public static final short[] KITCHEN_PASS = multi("kitchen_pass", 2, 0xd8d8d0);
    public static final short[] TOY_SHELF = multi("toy_shelf", 3, 0xd8d8d0);
    public static final short[] BEAUTY_SHELF = multi("beauty_shelf", 3, 0xd8d8d0);
    public static final short[] BEAUTY_TABLE = multi("beauty_table", 2, 0xd8d8d0);
    public static final short[] SPORT_RACK = multi("sport_rack", 3, 0xd8d8d0);
    public static final short[] MALL_SIGN_VESTORA = multi("mall_sign_vestora", 5, 0xd8d8d0);
    public static final short[] MALL_SIGN_KICKLANE = multi("mall_sign_kicklane", 5, 0xd8d8d0);
    public static final short[] MALL_SIGN_VOLTIQ = multi("mall_sign_voltiq", 5, 0xd8d8d0);
    public static final short[] MALL_SIGN_INKBERRY = multi("mall_sign_inkberry", 5, 0xd8d8d0);
    public static final short[] MALL_SIGN_MOKKALOOP = multi("mall_sign_mokkaloop", 5, 0xd8d8d0);
    public static final short[] MALL_SIGN_NOODLARK = multi("mall_sign_noodlark", 5, 0xd8d8d0);
    public static final short[] MALL_SIGN_TOYBLOOM = multi("mall_sign_toybloom", 5, 0xd8d8d0);
    public static final short[] MALL_SIGN_LUMIESSE = multi("mall_sign_lumiesse", 5, 0xd8d8d0);
    public static final short[] MALL_SIGN_TRAILKNOT = multi("mall_sign_trailknot", 5, 0xd8d8d0);
    public static final short[] MALL_SIGN_NESTORIA = multi("mall_sign_nestoria", 5, 0xd8d8d0);
    public static final short[] MALL_SIGN_FOR_LEASE = multi("mall_sign_for_lease", 5, 0xd8d8d0);
    // v3-9: 항구
    public static final short[] SHIPPING_CONTAINER = multi("shipping_container", 54, 0xd8d8d0);
    public static final short[] MAST_BASE = prop("mast_base", "", 0xd8d8d0);
    public static final short[] MAST_POLE = prop("mast_pole", "", 0xd8d8d0);
    public static final short[] MAST_HEAD = multi("mast_head", 18, 0xd8d8d0);
    // v3-10: 공장·물류창고
    public static final short[] PALLET_BOXES = prop("pallet_boxes", "", 0xd8d8d0);
    public static final short[] PALLET_STACK = prop("pallet_stack", "", 0xd8d8d0);
    public static final short[] PALLET_RACK = multi("pallet_rack", 8, 0xd8d8d0);
    public static final short[] FORKLIFT = multi("forklift", 18, 0xd8d8d0);
    public static final short[] WORKBENCH = multi("workbench", 4, 0xd8d8d0);
    public static final short[] CONTROL_CABINET = multi("control_cabinet", 2, 0xd8d8d0);
    public static final short[] HAND_TRUCK = multi("hand_truck", 2, 0xd8d8d0);
    // v3-8: 주유소·가게 앞·쇼핑몰
    public static final short[] MALL_SIGN_CORNERLY = multi("mall_sign_cornerly", 5, 0xd8d8d0);
    public static final short[] MALL_SIGN_DOUGHMERE = multi("mall_sign_doughmere", 5, 0xd8d8d0);
    public static final short[] MALL_SIGN_REMEDA = multi("mall_sign_remeda", 5, 0xd8d8d0);
    public static final short[] MALL_SIGN_QUILLBANK = multi("mall_sign_quillbank", 5, 0xd8d8d0);
    public static final short[] MALL_SIGN_FERNLEAF = multi("mall_sign_fernleaf", 5, 0xd8d8d0);
    // v3-11: 화분·키오스크·옷가게·로비
    public static final short[] ORDER_KIOSK = multi("order_kiosk", 2, 0xd8d8d0);
    public static final short[] FULL_MIRROR = multi("full_mirror", 2, 0xd8d8d0);
    public static final short[] ACCESSORY_STAND = multi("accessory_stand", 2, 0xd8d8d0);
    public static final short[] CUBE_SHELF = multi("cube_shelf", 2, 0xd8d8d0);
    public static final short[] ROUND_RACK = prop("round_rack", "", 0xd8d8d0);
    public static final short[] ACCESSORY_TABLE = prop("accessory_table", "", 0xd8d8d0);
    public static final short[] RECEPTION_DESK = multi("reception_desk", 4, 0xd8d8d0);
    public static final short[] LOUNGE_CHAIR = multi("lounge_chair", 2, 0xd8d8d0);
    public static final short[] WALL_ART = prop("wall_art", "", 0xd8d8d0);
    // v4-12: 브랜드 문양 간판 (오브젝트)
    public static final short[] EMBLEM_HALCYON_M = multi("emblem_halcyon_m", 9, 0xd8d8d0);
    public static final short[] EMBLEM_HALCYON_L = multi("emblem_halcyon_l", 49, 0xd8d8d0);
    public static final short[] EMBLEM_NORTHRIVER_M = multi("emblem_northriver_m", 9, 0xd8d8d0);
    public static final short[] EMBLEM_NORTHRIVER_L = multi("emblem_northriver_l", 49, 0xd8d8d0);
    public static final short[] EMBLEM_CORVANE_M = multi("emblem_corvane_m", 9, 0xd8d8d0);
    public static final short[] EMBLEM_CORVANE_L = multi("emblem_corvane_l", 49, 0xd8d8d0);
    public static final short[] EMBLEM_PELLMARK_M = multi("emblem_pellmark_m", 9, 0xd8d8d0);
    public static final short[] EMBLEM_PELLMARK_L = multi("emblem_pellmark_l", 49, 0xd8d8d0);
    public static final short[] EMBLEM_ORISON_M = multi("emblem_orison_m", 9, 0xd8d8d0);
    public static final short[] EMBLEM_ORISON_L = multi("emblem_orison_l", 49, 0xd8d8d0);
    public static final short[] EMBLEM_MERIDIAN_M = multi("emblem_meridian_m", 9, 0xd8d8d0);
    public static final short[] EMBLEM_MERIDIAN_L = multi("emblem_meridian_l", 49, 0xd8d8d0);
    public static final short[] EMBLEM_ARCHE_M = multi("emblem_arche_m", 9, 0xd8d8d0);
    public static final short[] EMBLEM_ARCHE_L = multi("emblem_arche_l", 49, 0xd8d8d0);
    public static final short[] EMBLEM_KESTREL_M = multi("emblem_kestrel_m", 9, 0xd8d8d0);
    public static final short[] EMBLEM_KESTREL_L = multi("emblem_kestrel_l", 49, 0xd8d8d0);
    public static final short[] EMBLEM_TALLIS_M = multi("emblem_tallis_m", 9, 0xd8d8d0);
    public static final short[] EMBLEM_TALLIS_L = multi("emblem_tallis_l", 49, 0xd8d8d0);
    public static final short[] EMBLEM_IRONVALE_M = multi("emblem_ironvale_m", 9, 0xd8d8d0);
    public static final short[] EMBLEM_IRONVALE_L = multi("emblem_ironvale_l", 49, 0xd8d8d0);
    public static final short[] EMBLEM_REDFORGE_M = multi("emblem_redforge_m", 9, 0xd8d8d0);
    public static final short[] EMBLEM_REDFORGE_L = multi("emblem_redforge_l", 49, 0xd8d8d0);
    public static final short[] EMBLEM_BOREALIS_M = multi("emblem_borealis_m", 9, 0xd8d8d0);
    public static final short[] EMBLEM_BOREALIS_L = multi("emblem_borealis_l", 49, 0xd8d8d0);
    public static final short[] EMBLEM_SOLENNE_M = multi("emblem_solenne_m", 9, 0xd8d8d0);
    public static final short[] EMBLEM_SOLENNE_L = multi("emblem_solenne_l", 49, 0xd8d8d0);
    public static final short[] EMBLEM_GOLDFIELD_M = multi("emblem_goldfield_m", 9, 0xd8d8d0);
    public static final short[] EMBLEM_GOLDFIELD_L = multi("emblem_goldfield_l", 49, 0xd8d8d0);
    public static final short[] EMBLEM_BRAMBLE_M = multi("emblem_bramble_m", 9, 0xd8d8d0);
    public static final short[] EMBLEM_BRAMBLE_L = multi("emblem_bramble_l", 49, 0xd8d8d0);
    public static final short[] EMBLEM_LUMENTRA_M = multi("emblem_lumentra_m", 9, 0xd8d8d0);
    public static final short[] EMBLEM_LUMENTRA_L = multi("emblem_lumentra_l", 49, 0xd8d8d0);
    public static final short[] EMBLEM_QUILLON_M = multi("emblem_quillon_m", 9, 0xd8d8d0);
    public static final short[] EMBLEM_QUILLON_L = multi("emblem_quillon_l", 49, 0xd8d8d0);
    public static final short[] EMBLEM_TIDEWELL_M = multi("emblem_tidewell_m", 9, 0xd8d8d0);
    public static final short[] EMBLEM_TIDEWELL_L = multi("emblem_tidewell_l", 49, 0xd8d8d0);
    public static final short[] EMBLEM_CROSSWIND_M = multi("emblem_crosswind_m", 9, 0xd8d8d0);
    public static final short[] EMBLEM_CROSSWIND_L = multi("emblem_crosswind_l", 49, 0xd8d8d0);
    public static final short[] EMBLEM_VELAMED_M = multi("emblem_velamed_m", 9, 0xd8d8d0);
    public static final short[] EMBLEM_VELAMED_L = multi("emblem_velamed_l", 49, 0xd8d8d0);
    public static final short[] EMBLEM_CORINTH_M = multi("emblem_corinth_m", 9, 0xd8d8d0);
    public static final short[] EMBLEM_CORINTH_L = multi("emblem_corinth_l", 49, 0xd8d8d0);
    // v4-13: 채널 글자·기념비·유리문 문양
    public static final short[] MONUMENT_HALCYON = multi("monument_halcyon", 18, 0xd8d8d0);
    public static final short[] DOOR_DECAL_HALCYON = multi("door_decal_halcyon", 1, 0xd8d8d0);
    public static final short[] WORDMARK_NORTHRIVER_L = multi("wordmark_northriver_l", 54, 0xd8d8d0);
    public static final short[] WORDMARK_NORTHRIVER_S = multi("wordmark_northriver_s", 24, 0xd8d8d0);
    public static final short[] MONUMENT_NORTHRIVER = multi("monument_northriver", 18, 0xd8d8d0);
    public static final short[] DOOR_DECAL_NORTHRIVER = multi("door_decal_northriver", 1, 0xd8d8d0);
    public static final short[] MONUMENT_CORVANE = multi("monument_corvane", 18, 0xd8d8d0);
    public static final short[] DOOR_DECAL_CORVANE = multi("door_decal_corvane", 1, 0xd8d8d0);
    public static final short[] MONUMENT_PELLMARK = multi("monument_pellmark", 18, 0xd8d8d0);
    public static final short[] DOOR_DECAL_PELLMARK = multi("door_decal_pellmark", 1, 0xd8d8d0);
    public static final short[] MONUMENT_ORISON = multi("monument_orison", 18, 0xd8d8d0);
    public static final short[] DOOR_DECAL_ORISON = multi("door_decal_orison", 1, 0xd8d8d0);
    public static final short[] WORDMARK_MERIDIAN_L = multi("wordmark_meridian_l", 57, 0xd8d8d0);
    public static final short[] WORDMARK_MERIDIAN_S = multi("wordmark_meridian_s", 26, 0xd8d8d0);
    public static final short[] MONUMENT_MERIDIAN = multi("monument_meridian", 18, 0xd8d8d0);
    public static final short[] DOOR_DECAL_MERIDIAN = multi("door_decal_meridian", 1, 0xd8d8d0);
    public static final short[] MONUMENT_ARCHE = multi("monument_arche", 18, 0xd8d8d0);
    public static final short[] DOOR_DECAL_ARCHE = multi("door_decal_arche", 1, 0xd8d8d0);
    public static final short[] MONUMENT_KESTREL = multi("monument_kestrel", 18, 0xd8d8d0);
    public static final short[] DOOR_DECAL_KESTREL = multi("door_decal_kestrel", 1, 0xd8d8d0);
    public static final short[] MONUMENT_TALLIS = multi("monument_tallis", 18, 0xd8d8d0);
    public static final short[] DOOR_DECAL_TALLIS = multi("door_decal_tallis", 1, 0xd8d8d0);
    public static final short[] MONUMENT_IRONVALE = multi("monument_ironvale", 18, 0xd8d8d0);
    public static final short[] DOOR_DECAL_IRONVALE = multi("door_decal_ironvale", 1, 0xd8d8d0);
    public static final short[] WORDMARK_REDFORGE_L = multi("wordmark_redforge_l", 54, 0xd8d8d0);
    public static final short[] WORDMARK_REDFORGE_S = multi("wordmark_redforge_s", 24, 0xd8d8d0);
    public static final short[] MONUMENT_REDFORGE = multi("monument_redforge", 18, 0xd8d8d0);
    public static final short[] DOOR_DECAL_REDFORGE = multi("door_decal_redforge", 1, 0xd8d8d0);
    public static final short[] WORDMARK_BOREALIS_L = multi("wordmark_borealis_l", 42, 0xd8d8d0);
    public static final short[] WORDMARK_BOREALIS_S = multi("wordmark_borealis_s", 20, 0xd8d8d0);
    public static final short[] MONUMENT_BOREALIS = multi("monument_borealis", 18, 0xd8d8d0);
    public static final short[] DOOR_DECAL_BOREALIS = multi("door_decal_borealis", 1, 0xd8d8d0);
    public static final short[] MONUMENT_SOLENNE = multi("monument_solenne", 18, 0xd8d8d0);
    public static final short[] DOOR_DECAL_SOLENNE = multi("door_decal_solenne", 1, 0xd8d8d0);
    public static final short[] MONUMENT_GOLDFIELD = multi("monument_goldfield", 18, 0xd8d8d0);
    public static final short[] DOOR_DECAL_GOLDFIELD = multi("door_decal_goldfield", 1, 0xd8d8d0);
    public static final short[] MONUMENT_BRAMBLE = multi("monument_bramble", 18, 0xd8d8d0);
    public static final short[] DOOR_DECAL_BRAMBLE = multi("door_decal_bramble", 1, 0xd8d8d0);
    public static final short[] WORDMARK_LUMENTRA_L = multi("wordmark_lumentra_l", 66, 0xd8d8d0);
    public static final short[] WORDMARK_LUMENTRA_S = multi("wordmark_lumentra_s", 30, 0xd8d8d0);
    public static final short[] MONUMENT_LUMENTRA = multi("monument_lumentra", 18, 0xd8d8d0);
    public static final short[] DOOR_DECAL_LUMENTRA = multi("door_decal_lumentra", 1, 0xd8d8d0);
    public static final short[] WORDMARK_QUILLON_L = multi("wordmark_quillon_l", 39, 0xd8d8d0);
    public static final short[] WORDMARK_QUILLON_S = multi("wordmark_quillon_s", 18, 0xd8d8d0);
    public static final short[] MONUMENT_QUILLON = multi("monument_quillon", 18, 0xd8d8d0);
    public static final short[] DOOR_DECAL_QUILLON = multi("door_decal_quillon", 1, 0xd8d8d0);
    public static final short[] MONUMENT_TIDEWELL = multi("monument_tidewell", 18, 0xd8d8d0);
    public static final short[] DOOR_DECAL_TIDEWELL = multi("door_decal_tidewell", 1, 0xd8d8d0);
    public static final short[] WORDMARK_CROSSWIND_L = multi("wordmark_crosswind_l", 69, 0xd8d8d0);
    public static final short[] WORDMARK_CROSSWIND_S = multi("wordmark_crosswind_s", 30, 0xd8d8d0);
    public static final short[] MONUMENT_CROSSWIND = multi("monument_crosswind", 18, 0xd8d8d0);
    public static final short[] DOOR_DECAL_CROSSWIND = multi("door_decal_crosswind", 1, 0xd8d8d0);
    public static final short[] WORDMARK_VELAMED_L = multi("wordmark_velamed_l", 42, 0xd8d8d0);
    public static final short[] WORDMARK_VELAMED_S = multi("wordmark_velamed_s", 20, 0xd8d8d0);
    public static final short[] MONUMENT_VELAMED = multi("monument_velamed", 18, 0xd8d8d0);
    public static final short[] DOOR_DECAL_VELAMED = multi("door_decal_velamed", 1, 0xd8d8d0);
    public static final short[] MONUMENT_CORINTH = multi("monument_corinth", 18, 0xd8d8d0);
    public static final short[] DOOR_DECAL_CORINTH = multi("door_decal_corinth", 1, 0xd8d8d0);
    // v4-12: 브랜드 문양 간판 (오브젝트)
    public static final short[] EMBLEM_HALCYON_X = multi("emblem_halcyon_x", 121, 0xd8d8d0);
    public static final short[] EMBLEM_NORTHRIVER_X = multi("emblem_northriver_x", 121, 0xd8d8d0);
    public static final short[] EMBLEM_CORVANE_X = multi("emblem_corvane_x", 121, 0xd8d8d0);
    public static final short[] EMBLEM_PELLMARK_X = multi("emblem_pellmark_x", 121, 0xd8d8d0);
    public static final short[] EMBLEM_ORISON_X = multi("emblem_orison_x", 121, 0xd8d8d0);
    public static final short[] EMBLEM_MERIDIAN_X = multi("emblem_meridian_x", 121, 0xd8d8d0);
    public static final short[] EMBLEM_ARCHE_X = multi("emblem_arche_x", 121, 0xd8d8d0);
    public static final short[] EMBLEM_KESTREL_X = multi("emblem_kestrel_x", 121, 0xd8d8d0);
    public static final short[] EMBLEM_TALLIS_X = multi("emblem_tallis_x", 121, 0xd8d8d0);
    public static final short[] EMBLEM_IRONVALE_X = multi("emblem_ironvale_x", 121, 0xd8d8d0);
    public static final short[] EMBLEM_REDFORGE_X = multi("emblem_redforge_x", 121, 0xd8d8d0);
    public static final short[] EMBLEM_BOREALIS_X = multi("emblem_borealis_x", 121, 0xd8d8d0);
    public static final short[] EMBLEM_SOLENNE_X = multi("emblem_solenne_x", 121, 0xd8d8d0);
    public static final short[] EMBLEM_GOLDFIELD_X = multi("emblem_goldfield_x", 121, 0xd8d8d0);
    public static final short[] EMBLEM_BRAMBLE_X = multi("emblem_bramble_x", 121, 0xd8d8d0);
    public static final short[] EMBLEM_LUMENTRA_X = multi("emblem_lumentra_x", 121, 0xd8d8d0);
    public static final short[] EMBLEM_QUILLON_X = multi("emblem_quillon_x", 121, 0xd8d8d0);
    public static final short[] EMBLEM_TIDEWELL_X = multi("emblem_tidewell_x", 121, 0xd8d8d0);
    public static final short[] EMBLEM_CROSSWIND_X = multi("emblem_crosswind_x", 121, 0xd8d8d0);
    public static final short[] EMBLEM_VELAMED_X = multi("emblem_velamed_x", 121, 0xd8d8d0);
    public static final short[] EMBLEM_CORINTH_X = multi("emblem_corinth_x", 121, 0xd8d8d0);
    // v4-12: 브랜드 문양 간판 (오브젝트)
    public static final short[] EMBLEM_POLICE_M = multi("emblem_police_m", 9, 0xd8d8d0);
    public static final short[] EMBLEM_FIRE_M = multi("emblem_fire_m", 9, 0xd8d8d0);
    public static final short[] EMBLEM_HOSPITAL_M = multi("emblem_hospital_m", 9, 0xd8d8d0);
    public static final short[] EMBLEM_SCHOOL_M = multi("emblem_school_m", 9, 0xd8d8d0);
    // v4-14: 공항
    public static final short[] AIRPORT_SEATS = multi("airport_seats", 3, 0xd8d8d0);
    public static final short[] CHECKIN_COUNTER = multi("checkin_counter", 4, 0xd8d8d0);
    public static final short[] XRAY_SCANNER = multi("xray_scanner", 6, 0xd8d8d0);
    public static final short[] METAL_DETECTOR = multi("metal_detector", 3, 0xd8d8d0);
    public static final short[] BAGGAGE_TUG = multi("baggage_tug", 18, 0xd8d8d0);
    public static final short[] BAGGAGE_CART = multi("baggage_cart", 12, 0xd8d8d0);
    public static final short[] AIRSTAIR_TRUCK = multi("airstair_truck", 60, 0xd8d8d0);
    public static final short[] FUEL_TRUCK = multi("fuel_truck", 96, 0xd8d8d0);
    public static final short[] WINDSOCK = multi("windsock", 18, 0xd8d8d0);
    public static final short[] AIRPORT_SIGN = multi("airport_sign", 12, 0xd8d8d0);
    public static final short[] TAXI_SIGN = multi("taxi_sign", 2, 0xd8d8d0);
    public static final short[] HOLD_SIGN = multi("hold_sign", 2, 0xd8d8d0);
    public static final short[] GATE_SIGN_A1 = multi("gate_sign_a1", 2, 0xd8d8d0);
    public static final short[] GATE_SIGN_A2 = multi("gate_sign_a2", 2, 0xd8d8d0);
    public static final short[] GATE_SIGN_A3 = multi("gate_sign_a3", 2, 0xd8d8d0);
    public static final short[] GATE_SIGN_A4 = multi("gate_sign_a4", 2, 0xd8d8d0);
    public static final short[] GATE_SIGN_A5 = multi("gate_sign_a5", 2, 0xd8d8d0);
    public static final short[] GATE_SIGN_A6 = multi("gate_sign_a6", 2, 0xd8d8d0);
    public static final short[] GATE_SIGN_A7 = multi("gate_sign_a7", 2, 0xd8d8d0);
    public static final short[] GATE_SIGN_A8 = multi("gate_sign_a8", 2, 0xd8d8d0);
    // v4-15: 빈 카운터 (요구 #146)
    public static final short[] STORE_COUNTER_PLAIN = multi("store_counter_plain", 1, 0xd8d8d0);
    // v4-16: 경찰서 (요구 #168)
    public static final short[] POLICE_FLAG = multi("police_flag", 3, 0xd8d8d0);
    public static final short[] CITY_FLAG = multi("city_flag", 3, 0xd8d8d0);
    public static final short[] CUSTODY_DESK = multi("custody_desk", 4, 0xd8d8d0);
    public static final short[] CELL_BUNK = multi("cell_bunk", 2, 0xd8d8d0);
    public static final short[] CELL_TOILET = multi("cell_toilet", 2, 0xd8d8d0);
    public static final short[] VISIT_BOOTH = multi("visit_booth", 3, 0xd8d8d0);
    public static final short[] EVIDENCE_LOCKER = multi("evidence_locker", 3, 0xd8d8d0);
    public static final short[] MORGUE_DRAWERS = multi("morgue_drawers", 3, 0xd8d8d0);
    public static final short[] AUTOPSY_TABLE = multi("autopsy_table", 4, 0xd8d8d0);
    public static final short[] PRESS_PODIUM = multi("press_podium", 2, 0xd8d8d0);
    public static final short[] CAMERA_TRIPOD = multi("camera_tripod", 2, 0xd8d8d0);
    public static final short[] CHIEF_DESK = multi("chief_desk", 4, 0xd8d8d0);
    public static final short[] CALLIGRAPHY_FRAME = multi("calligraphy_frame", 2, 0xd8d8d0);
    public static final short[] CONFERENCE_DESK = multi("conference_desk", 2, 0xd8d8d0);
    public static final short[] PRESS_DESK = multi("press_desk", 2, 0xd8d8d0);
    public static final short[] OBSERVATION_DESK = multi("observation_desk", 4, 0xd8d8d0);
    public static final short[] STUN_RACK = multi("stun_rack", 2, 0xd8d8d0);
    public static final short[] GEAR_TABLE = multi("gear_table", 1, 0xd8d8d0);
    public static final short[] CASE_BOARD = multi("case_board", 4, 0xd8d8d0);
    public static final short[] DEPT_SIGN_DETECTIVES = multi("dept_sign_detectives", 2, 0xd8d8d0);
    public static final short[] DEPT_SIGN_MAJOR = multi("dept_sign_major", 2, 0xd8d8d0);
    public static final short[] DEPT_SIGN_TASKFORCE = multi("dept_sign_taskforce", 2, 0xd8d8d0);
    public static final short[] DEPT_SIGN_EVIDENCE = multi("dept_sign_evidence", 2, 0xd8d8d0);
    public static final short[] DEPT_SIGN_HOLDING = multi("dept_sign_holding", 2, 0xd8d8d0);
    public static final short[] DEPT_SIGN_PRESS = multi("dept_sign_press", 2, 0xd8d8d0);
    public static final short[] GUARD_BOOTH = multi("guard_booth", 12, 0xd8d8d0);
    public static final short[] ACCORDION_GATE = multi("accordion_gate", 6, 0xd8d8d0);
    // v4-17: 지하철 분식집 (요구 #172)
    public static final short[] BUNSIK_SIGN_4 = multi("bunsik_sign_4", 4, 0xd8d8d0);
    public static final short[] BUNSIK_SIGN_3 = multi("bunsik_sign_3", 3, 0xd8d8d0);
    public static final short[] BUNSIK_SIGN_2 = multi("bunsik_sign_2", 2, 0xd8d8d0);
    public static final short[] BUNSIK_MENU = multi("bunsik_menu", 2, 0xd8d8d0);
    public static final short[] BUNSIK_ABOARD = multi("bunsik_aboard", 1, 0xd8d8d0);
    public static final short[] BUNSIK_GRIDDLE = multi("bunsik_griddle", 4, 0xd8d8d0);
    public static final short[] KIMBAP_STATION = multi("kimbap_station", 2, 0xd8d8d0);
    public static final short[] FRY_CASE = multi("fry_case", 2, 0xd8d8d0);
    // v4-18: 지하철 휴대폰 매장 (요구 #183)
    public static final short[] PHONE_SIGN_4 = multi("phone_sign_4", 4, 0xd8d8d0);
    public static final short[] PHONE_SIGN_3 = multi("phone_sign_3", 3, 0xd8d8d0);
    public static final short[] PHONE_SIGN_2 = multi("phone_sign_2", 2, 0xd8d8d0);
    public static final short[] PHONE_SHOWCASE = multi("phone_showcase", 1, 0xd8d8d0);
    public static final short[] PHONE_KIOSK = multi("phone_kiosk", 2, 0xd8d8d0);
    public static final short[] PHONE_STANDEE = multi("phone_standee", 2, 0xd8d8d0);
    public static final short[] PHONE_WALL_NURI = multi("phone_wall_nuri", 2, 0xd8d8d0);
    public static final short[] PHONE_WALL_ONSAE = multi("phone_wall_onsae", 2, 0xd8d8d0);
    public static final short[] PHONE_WALL_DASOM = multi("phone_wall_dasom", 2, 0xd8d8d0);
    public static final short[] PHONE_BUYBACK = multi("phone_buyback", 1, 0xd8d8d0);
    public static final short[] PHONE_DESK = multi("phone_desk", 2, 0xd8d8d0);
    public static final short[] PHONE_HANGING = multi("phone_hanging", 2, 0xd8d8d0);
    // v4-19: 공장 설비 · 산업단지 (요구 #185)
    public static final short[] ROBOT_ARM_ORANGE = multi("robot_arm_orange", 2, 0xd8d8d0);
    public static final short[] ROBOT_ARM_YELLOW = multi("robot_arm_yellow", 2, 0xd8d8d0);
    public static final short[] ROBOT_ARM_WHITE = multi("robot_arm_white", 2, 0xd8d8d0);
    public static final short[] CAR_BODY_JIG = multi("car_body_jig", 16, 0xd8d8d0);
    public static final short[] CAR_HANGER_WHITE = multi("car_hanger_white", 24, 0xd8d8d0);
    public static final short[] CAR_HANGER_SILVER = multi("car_hanger_silver", 24, 0xd8d8d0);
    public static final short[] CAR_HANGER_NAVY = multi("car_hanger_navy", 24, 0xd8d8d0);
    public static final short[] CAR_HANGER_RED = multi("car_hanger_red", 24, 0xd8d8d0);
    public static final short[] SAFETY_FENCE = multi("safety_fence", 2, 0xd8d8d0);
    public static final short[] ALU_WORKBENCH = multi("alu_workbench", 4, 0xd8d8d0);
    public static final short[] HMI_PANEL = multi("hmi_panel", 2, 0xd8d8d0);
    public static final short[] AGV_CART = multi("agv_cart", 1, 0xd8d8d0);
    public static final short[] PIPE_RACK = multi("pipe_rack", 2, 0xd8d8d0);
    public static final short[] BOTTLE_CONVEYOR = multi("bottle_conveyor", 1, 0xd8d8d0);
    public static final short[] BOTTLE_CONVEYOR_HIGH = multi("bottle_conveyor_high", 2, 0xd8d8d0);
    public static final short[] MIXING_TANK = multi("mixing_tank", 2, 0xd8d8d0);
    public static final short[] ROLLER_CONVEYOR = multi("roller_conveyor", 1, 0xd8d8d0);
    public static final short[] ROLLER_CONVEYOR_BEAM = multi("roller_conveyor_beam", 1, 0xd8d8d0);
    public static final short[] STEEL_COIL = multi("steel_coil", 1, 0xd8d8d0);
    public static final short[] EXTRUDER = multi("extruder", 4, 0xd8d8d0);
    public static final short[] COOLING_BATH = multi("cooling_bath", 1, 0xd8d8d0);
    public static final short[] HAUL_OFF = multi("haul_off", 2, 0xd8d8d0);
    public static final short[] SMT_MACHINE = multi("smt_machine", 4, 0xd8d8d0);
    public static final short[] TABLET_PRESS = multi("tablet_press", 2, 0xd8d8d0);
    public static final short[] BLISTER_PACKER = multi("blister_packer", 4, 0xd8d8d0);
    public static final short[] BOX_TRUCK = multi("box_truck", 20, 0xd8d8d0);
    public static final short[] PARK_SIGN = multi("park_sign", 15, 0xd8d8d0);
    // v4-20: 한옥 살림 (요구 #199)
    public static final short[] SOBAN_TABLE = multi("soban_table", 1, 0xd8d8d0);
    public static final short[] BANGSEOK_RED = multi("bangseok_red", 1, 0xd8d8d0);
    public static final short[] BANGSEOK_NAVY = multi("bangseok_navy", 1, 0xd8d8d0);
    public static final short[] BYEONGPUNG = multi("byeongpung", 6, 0xd8d8d0);
    public static final short[] JANGDOK = multi("jangdok", 1, 0xd8d8d0);
    public static final short[] JANGDOK_SMALL = multi("jangdok_small", 1, 0xd8d8d0);
    public static final short[] STONE_LANTERN = multi("stone_lantern", 2, 0xd8d8d0);
    public static final short[] BANDAJI_CHEST = multi("bandaji_chest", 1, 0xd8d8d0);
    // v4-20: 한옥 살림 (요구 #199)
    public static final short[] SOFA_THREE = multi("sofa_three", 3, 0xd8d8d0);
    public static final short[] TV_CONSOLE = multi("tv_console", 6, 0xd8d8d0);
    public static final short[] TV_CONSOLE_SMALL = multi("tv_console_small", 4, 0xd8d8d0);
    public static final short[] BAR_STOOL = multi("bar_stool", 1, 0xd8d8d0);
    public static final short[] SHOWER_BOOTH = multi("shower_booth", 2, 0xd8d8d0);
    public static final short[] SHOE_CABINET = multi("shoe_cabinet", 1, 0xd8d8d0);
    public static final short[] CONSOLE_TABLE = multi("console_table", 1, 0xd8d8d0);
    public static final short[] PENDANT_LAMP = multi("pendant_lamp", 1, 0xd8d8d0);
    public static final short[] SUN_LOUNGER = multi("sun_lounger", 2, 0xd8d8d0);
    public static final short[] DINING_TABLE_LONG = multi("dining_table_long", 3, 0xd8d8d0);
    public static final short[] DRESSING_TABLE = multi("dressing_table", 2, 0xd8d8d0);
    public static final short[] YO_BEDDING = multi("yo_bedding", 2, 0xd8d8d0);
    public static final short[] SEOAN_DESK = multi("seoan_desk", 1, 0xd8d8d0);
    public static final short[] LOW_TABLE_LONG = multi("low_table_long", 2, 0xd8d8d0);
    // v4-21: 학교 · 약국 (요구 #203)
    public static final short[] SAESOLBIT_EMBLEM = multi("saesolbit_emblem", 9, 0xd8d8d0);
    public static final short[] SAESOLBIT_PLAQUE = multi("saesolbit_plaque", 16, 0xd8d8d0);
    public static final short[] CLASS_BOARD = multi("class_board", 8, 0xd8d8d0);
    public static final short[] SCHOOL_LOCKER = multi("school_locker", 2, 0xd8d8d0);
    public static final short[] GRAND_PIANO = multi("grand_piano", 4, 0xd8d8d0);
    public static final short[] STAGE_SPEAKER = multi("stage_speaker", 2, 0xd8d8d0);
    public static final short[] MINTFOREST_SIGN = multi("mintforest_sign", 6, 0xd8d8d0);
    public static final short[] MINTFOREST_EMBLEM = multi("mintforest_emblem", 4, 0xd8d8d0);
    public static final short[] YAK_SIGN = multi("yak_sign", 1, 0xd8d8d0);
    public static final short[] MED_SHELF = multi("med_shelf", 3, 0xd8d8d0);
    public static final short[] PROMO_CYLINDER_YELLOW = multi("promo_cylinder_yellow", 2, 0xd8d8d0);
    public static final short[] PROMO_CYLINDER_PINK = multi("promo_cylinder_pink", 2, 0xd8d8d0);
    public static final short[] PILL_PACKAGER = multi("pill_packager", 2, 0xd8d8d0);
    public static final short[] LICENSE_FRAMES = multi("license_frames", 2, 0xd8d8d0);
    // v4-21: 학교 · 약국 (요구 #203)
    public static final short[] OTC_SHOWCASE = multi("otc_showcase", 1, 0xd8d8d0);
    // v4-21: 학교 · 약국 (요구 #203)
    public static final short[] TEACHER_LECTERN = multi("teacher_lectern", 2, 0xd8d8d0);
    public static final short[] BEANBAG_RED = multi("beanbag_red", 1, 0xd8d8d0);
    public static final short[] ROUND_CUSHION_RED = multi("round_cushion_red", 1, 0xd8d8d0);
    // v4-22: 확장판 가구 · 약국 집기 (요구 #205)
    public static final short[] PHARM_WATER_PURIFIER = multi("pharm_water_purifier", 2, 0xd8d8d0);
    public static final short[] PHARM_BROCHURE_RACK = multi("pharm_brochure_rack", 2, 0xd8d8d0);
    public static final short[] PHARM_WAIT_CHAIR = multi("pharm_wait_chair", 1, 0xd8d8d0);
    public static final short[] PHARM_COUNTER = multi("pharm_counter", 1, 0xd8d8d0);
    public static final short[] PHARM_COUNTER_POS = multi("pharm_counter_pos", 1, 0xd8d8d0);
    public static final short[] PHARM_POSTER_STAND = multi("pharm_poster_stand", 4, 0xd8d8d0);
    public static final short[] PHARM_GONDOLA_LOW = multi("pharm_gondola_low", 1, 0xd8d8d0);
    public static final short[] PHARM_DISPENSING_TABLE = multi("pharm_dispensing_table", 2, 0xd8d8d0);
    public static final short[] PHARM_DRAWER_CABINET = multi("pharm_drawer_cabinet", 3, 0xd8d8d0);
    public static final short[] PHARM_RECYCLE_BINS = multi("pharm_recycle_bins", 3, 0xd8d8d0);
    public static final short[] SOFA_GRAY_2 = multi("sofa_gray_2", 2, 0xd8d8d0);
    public static final short[] SOFA_GRAY_3 = multi("sofa_gray_3", 3, 0xd8d8d0);
    public static final short[] SOFA_GRAY_4 = multi("sofa_gray_4", 4, 0xd8d8d0);
    public static final short[] SOFA_CORNER_GRAY = multi("sofa_corner_gray", 1, 0xd8d8d0);
    public static final short[] SOFA_BEIGE_3 = multi("sofa_beige_3", 3, 0xd8d8d0);
    public static final short[] SOFA_NAVY_2 = multi("sofa_navy_2", 2, 0xd8d8d0);
    public static final short[] ARMCHAIR_LOUNGE = multi("armchair_lounge", 1, 0xd8d8d0);
    public static final short[] COFFEE_TABLE_2 = multi("coffee_table_2", 2, 0xd8d8d0);
    public static final short[] COFFEE_TABLE_3 = multi("coffee_table_3", 3, 0xd8d8d0);
    public static final short[] SOFA_TABLE_2 = multi("sofa_table_2", 2, 0xd8d8d0);
    public static final short[] LOW_TABLE_SQUARE = multi("low_table_square", 4, 0xd8d8d0);
    public static final short[] LOW_TABLE_SMALL = multi("low_table_small", 1, 0xd8d8d0);
    public static final short[] SIDE_TABLE_ROUND = multi("side_table_round", 1, 0xd8d8d0);
    public static final short[] CONSOLE_SLIM = multi("console_slim", 1, 0xd8d8d0);
    public static final short[] TV_UNIT_2 = multi("tv_unit_2", 4, 0xd8d8d0);
    public static final short[] TV_UNIT_3 = multi("tv_unit_3", 6, 0xd8d8d0);
    public static final short[] TV_WALL_1 = multi("tv_wall_1", 2, 0xd8d8d0);
    public static final short[] BOOKCASE_TALL = multi("bookcase_tall", 3, 0xd8d8d0);
    public static final short[] PLANT_TALL = multi("plant_tall", 2, 0xd8d8d0);
    public static final short[] PENDANT_GLOBE = multi("pendant_globe", 1, 0xd8d8d0);
    public static final short[] CHANDELIER_RING = multi("chandelier_ring", 1, 0xd8d8d0);
    public static final short[] CEILING_PANEL = multi("ceiling_panel", 1, 0xd8d8d0);
    public static final short[] KITCHEN_BASE = multi("kitchen_base", 1, 0xd8d8d0);
    public static final short[] KITCHEN_SINK_UNIT = multi("kitchen_sink_unit", 1, 0xd8d8d0);
    public static final short[] KITCHEN_COOKTOP = multi("kitchen_cooktop", 1, 0xd8d8d0);
    public static final short[] KITCHEN_UPPER = multi("kitchen_upper", 2, 0xd8d8d0);
    public static final short[] KITCHEN_HOOD = multi("kitchen_hood", 2, 0xd8d8d0);
    public static final short[] FRIDGE_SINGLE = multi("fridge_single", 3, 0xd8d8d0);
    public static final short[] FRIDGE_DOUBLE = multi("fridge_double", 6, 0xd8d8d0);
    public static final short[] TALL_PANTRY = multi("tall_pantry", 3, 0xd8d8d0);
    public static final short[] STORAGE_CABINET_TALL = multi("storage_cabinet_tall", 3, 0xd8d8d0);
    public static final short[] ISLAND_MARBLE_4 = multi("island_marble_4", 4, 0xd8d8d0);
    public static final short[] BAR_STOOL_WOOD = multi("bar_stool_wood", 1, 0xd8d8d0);
    public static final short[] HOME_BAR = multi("home_bar", 1, 0xd8d8d0);
    public static final short[] DINING_TABLE_6 = multi("dining_table_6", 6, 0xd8d8d0);
    public static final short[] DINING_TABLE_LONG3 = multi("dining_table_long3", 3, 0xd8d8d0);
    public static final short[] DINING_TABLE_2 = multi("dining_table_2", 2, 0xd8d8d0);
    public static final short[] DINING_TABLE_SMALL = multi("dining_table_small", 1, 0xd8d8d0);
    public static final short[] DINING_CHAIR_WOOD = multi("dining_chair_wood", 1, 0xd8d8d0);
    public static final short[] DINING_CHAIR_FABRIC = multi("dining_chair_fabric", 1, 0xd8d8d0);
    public static final short[] BED_DOUBLE = multi("bed_double", 4, 0xd8d8d0);
    public static final short[] BED_QUEEN = multi("bed_queen", 4, 0xd8d8d0);
    public static final short[] BED_KING = multi("bed_king", 6, 0xd8d8d0);
    public static final short[] BED_LONG_DOUBLE = multi("bed_long_double", 6, 0xd8d8d0);
    public static final short[] BED_SINGLE = multi("bed_single", 2, 0xd8d8d0);
    public static final short[] NIGHTSTAND_LAMP = multi("nightstand_lamp", 1, 0xd8d8d0);
    public static final short[] WARDROBE_TALL = multi("wardrobe_tall", 3, 0xd8d8d0);
    public static final short[] VANITY_TABLE = multi("vanity_table", 1, 0xd8d8d0);
    public static final short[] DESK_2 = multi("desk_2", 2, 0xd8d8d0);
    public static final short[] DESK_3 = multi("desk_3", 3, 0xd8d8d0);
    public static final short[] DESK_CHAIR = multi("desk_chair", 1, 0xd8d8d0);
    public static final short[] YO_BEDDING_2 = multi("yo_bedding_2", 4, 0xd8d8d0);
    public static final short[] BANDAJI_TALL = multi("bandaji_tall", 2, 0xd8d8d0);
    public static final short[] TOILET_MODERN = multi("toilet_modern", 1, 0xd8d8d0);
    public static final short[] WASHBASIN_VANITY = multi("washbasin_vanity", 1, 0xd8d8d0);
    public static final short[] BATH_MIRROR = multi("bath_mirror", 1, 0xd8d8d0);
    public static final short[] SHOWER_GLASS = multi("shower_glass", 3, 0xd8d8d0);
    public static final short[] BATHTUB_LARGE = multi("bathtub_large", 6, 0xd8d8d0);
    public static final short[] BATHTUB_COMPACT = multi("bathtub_compact", 2, 0xd8d8d0);
    public static final short[] WASHER_DRYER = multi("washer_dryer", 2, 0xd8d8d0);
    public static final short[] WASHER = multi("washer", 1, 0xd8d8d0);
    public static final short[] BOILER = multi("boiler", 2, 0xd8d8d0);
    public static final short[] SHOE_CABINET_TALL = multi("shoe_cabinet_tall", 2, 0xd8d8d0);
    public static final short[] STORAGE_RACK = multi("storage_rack", 3, 0xd8d8d0);
    public static final short[] OUTDOOR_CHAIR = multi("outdoor_chair", 1, 0xd8d8d0);
    public static final short[] OUTDOOR_TABLE_2 = multi("outdoor_table_2", 2, 0xd8d8d0);
    public static final short[] OUTDOOR_TABLE_SQUARE = multi("outdoor_table_square", 4, 0xd8d8d0);
    public static final short[] SUNBED = multi("sunbed", 2, 0xd8d8d0);
    public static final short[] SUNBED_DOUBLE = multi("sunbed_double", 4, 0xd8d8d0);
    public static final short[] CAFE_CHAIR = multi("cafe_chair", 1, 0xd8d8d0);
    public static final short[] CAFE_TABLE_ROUND = multi("cafe_table_round", 1, 0xd8d8d0);
    public static final short[] BENCH_WOOD = multi("bench_wood", 1, 0xd8d8d0);
    // v4-22: 확장판 가구 · 약국 집기 (요구 #205)
    public static final short[] PARKED_SEDAN = multi("parked_sedan", 16, 0xd8d8d0);
    // v4-23: 새솔빛여고 확장판 학교 집기 (요구 #205)
    public static final short[] SCHOOL_TOILET_STALL = multi("school_toilet_stall", 2, 0xd8d8d0);
    public static final short[] SCHOOL_WASHBASIN = multi("school_washbasin", 2, 0xd8d8d0);
    public static final short[] SNACK_DRINK_FRIDGE = multi("snack_drink_fridge", 3, 0xd8d8d0);
    public static final short[] SNACK_WALL_RACK = multi("snack_wall_rack", 2, 0xd8d8d0);
    public static final short[] SNACK_COUNTER = multi("snack_counter", 1, 0xd8d8d0);
    public static final short[] SNACK_COUNTER_POS = multi("snack_counter_pos", 1, 0xd8d8d0);
    public static final short[] INFIRMARY_BED = multi("infirmary_bed", 2, 0xd8d8d0);
    public static final short[] MEDICINE_CABINET_GLASS = multi("medicine_cabinet_glass", 3, 0xd8d8d0);
    public static final short[] REAGENT_CABINET = multi("reagent_cabinet", 3, 0xd8d8d0);
    public static final short[] STAFF_DESK = multi("staff_desk", 2, 0xd8d8d0);
    public static final short[] PRINCIPAL_DESK = multi("principal_desk", 3, 0xd8d8d0);
    public static final short[] OFFICE_CHAIR_MESH = multi("office_chair_mesh", 1, 0xd8d8d0);
    public static final short[] PRINCIPAL_CHAIR = multi("principal_chair", 1, 0xd8d8d0);
    public static final short[] MEETING_TABLE_SEG = multi("meeting_table_seg", 1, 0xd8d8d0);
    public static final short[] MEETING_CHAIR = multi("meeting_chair", 1, 0xd8d8d0);
    public static final short[] SCHOOL_SHOE_LOCKER = multi("school_shoe_locker", 2, 0xd8d8d0);
    public static final short[] LOBBY_INFO_DESK = multi("lobby_info_desk", 1, 0xd8d8d0);
    public static final short[] STEEL_FILE_CABINET = multi("steel_file_cabinet", 2, 0xd8d8d0);
    public static final short[] SAFE_CABINET = multi("safe_cabinet", 3, 0xd8d8d0);
    public static final short[] ADMIN_COUNTER = multi("admin_counter", 1, 0xd8d8d0);
    public static final short[] SERVING_COUNTER = multi("serving_counter", 1, 0xd8d8d0);
    public static final short[] CAFETERIA_TABLE = multi("cafeteria_table", 1, 0xd8d8d0);
    public static final short[] CAFETERIA_STOOL = multi("cafeteria_stool", 1, 0xd8d8d0);
    public static final short[] BROADCAST_CONSOLE = multi("broadcast_console", 1, 0xd8d8d0);
    public static final short[] MIC_DESK = multi("mic_desk", 2, 0xd8d8d0);
    public static final short[] EQUIPMENT_RACK = multi("equipment_rack", 3, 0xd8d8d0);
    public static final short[] RECEPTION_SOFA_3 = multi("reception_sofa_3", 3, 0xd8d8d0);
    public static final short[] RECEPTION_TABLE_3 = multi("reception_table_3", 3, 0xd8d8d0);
    public static final short[] LIBRARY_SHELF = multi("library_shelf", 3, 0xd8d8d0);
    public static final short[] LIBRARY_SHELF_DOUBLE = multi("library_shelf_double", 3, 0xd8d8d0);
    public static final short[] READING_TABLE_SEG = multi("reading_table_seg", 1, 0xd8d8d0);
    public static final short[] LIBRARY_CHAIR = multi("library_chair", 1, 0xd8d8d0);
    public static final short[] STUDENT_DESK = multi("student_desk", 1, 0xd8d8d0);
    public static final short[] STUDENT_CHAIR = multi("student_chair", 1, 0xd8d8d0);
    public static final short[] STAFF_BOARD = multi("staff_board", 2, 0xd8d8d0);
    public static final short[] BULLETIN_BOARD = multi("bulletin_board", 2, 0xd8d8d0);
    public static final short[] INSTRUMENT_CABINET = multi("instrument_cabinet", 3, 0xd8d8d0);
    public static final short[] TEACHING_AID_SHELF = multi("teaching_aid_shelf", 3, 0xd8d8d0);
    public static final short[] WALL_SCREEN = multi("wall_screen", 2, 0xd8d8d0);
    public static final short[] STAGE_SCREEN = multi("stage_screen", 3, 0xd8d8d0);
    public static final short[] AUDITORIUM_SEAT = multi("auditorium_seat", 1, 0xd8d8d0);
    public static final short[] COMMONS_TABLE = multi("commons_table", 1, 0xd8d8d0);
    public static final short[] COMMONS_CHAIR = multi("commons_chair", 1, 0xd8d8d0);
    public static final short[] PC_DESK = multi("pc_desk", 1, 0xd8d8d0);
    public static final short[] PC_CHAIR = multi("pc_chair", 1, 0xd8d8d0);
    public static final short[] STUDY_CARREL = multi("study_carrel", 1, 0xd8d8d0);
    public static final short[] BOOK_LOCKER = multi("book_locker", 2, 0xd8d8d0);
    public static final short[] LAB_COUNTER = multi("lab_counter", 1, 0xd8d8d0);
    public static final short[] LAB_SINK_COUNTER = multi("lab_sink_counter", 1, 0xd8d8d0);
    public static final short[] LAB_BENCH = multi("lab_bench", 4, 0xd8d8d0);
    public static final short[] LAB_STOOL = multi("lab_stool", 1, 0xd8d8d0);
    private static short[] multi(String id, int n, int rgb) {
        short[] a = new short[4 * n];
        for (int f = 0; f < 4; f++) for (int p = 0; p < n; p++) a[f * n + p] = d("encroach:" + id + "[facing=" + DIR[f] + ",part=" + p + "]", rgb);
        return a;
    }
    public static final short[]
            TRAFFIC_LIGHT = multi("traffic_light", 3, 0x6a6e74),
            STREET_LAMP = multi("street_lamp", 16, 0x6a6e74),
            FIRE_HYDRANT = prop("fire_hydrant", "", 0xa8221e),
            BUS_STOP = multi("bus_stop", 6, 0x6a6e74),
            PARK_BENCH = multi("park_bench", 2, 0x6a6e74),
            STREET_TRASHCAN = prop("street_trashcan", "", 0x6a6e74),
            JERSEY_BARRIER = multi("jersey_barrier", 2, 0x6a6e74),
            POWER_POLE = multi("power_pole", 5, 0x6a6e74),
            RAILROAD_TRACK = prop("railroad_track", "", 0x6a6e74),
            TRAFFIC_CONE = prop("traffic_cone", "", 0x6a6e74),
            MAILBOX = prop("mailbox", "", 0x6a6e74),
            PARKING_METER = multi("parking_meter", 2, 0x6a6e74),
            WRECKED_SEDAN = multi("wrecked_sedan", 36, 0x34548c),
            WRECKED_POLICE_CAR = multi("wrecked_police_car", 36, 0x202226),
            WRECKED_AMBULANCE = multi("wrecked_ambulance", 63, 0xdedcd6),
            WRECKED_FIRE_TRUCK = multi("wrecked_fire_truck", 144, 0xa01e1c),
            WRECKED_BUS = multi("wrecked_bus", 208, 0xdedcd6),
            SCHOOL_DESK = prop("school_desk", "", 0xd8d8d0),
            CHALKBOARD = multi("chalkboard", 6, 0xd8d8d0),
            HOSPITAL_BED = multi("hospital_bed", 2, 0xd8d8d0),
            IV_STAND = multi("iv_stand", 2, 0xd8d8d0),
            STORE_SHELF = multi("store_shelf", 2, 0xd8d8d0),
            CHECKOUT_COUNTER = multi("checkout_counter", 4, 0xd8d8d0),
            GAS_PUMP = multi("gas_pump", 2, 0xd8d8d0),
            CONVEYOR = prop("conveyor", "", 0xd8d8d0),
            POLICE_SIGN = multi("police_sign", 3, 0xe0e0e0),
            FIRE_SIGN = multi("fire_sign", 3, 0xe0e0e0),
            HOSPITAL_SIGN = multi("hospital_sign", 3, 0xe0e0e0),
            MARKET_SIGN = multi("market_sign", 3, 0xe0e0e0),
            HIGHWAY_SIGN = multi("highway_sign", 9, 0x6a6e74),
            ROUTE_MARKER = multi("route_marker", 2, 0x6a6e74),
            MOORING_BOLLARD = prop("mooring_bollard", "", 0x6a6e74),
            ESCALATOR = multi("escalator", 126, 0xd8d8d0),
            MANNEQUIN = multi("mannequin", 2, 0xd8d8d0),
            CLOTHES_RACK = multi("clothes_rack", 2, 0xd8d8d0),
            FOOD_COURT_TABLE = prop("food_court_table", "", 0xd8d8d0),
            MALL_KIOSK = multi("mall_kiosk", 8, 0xd8d8d0),
            MALL_DIRECTORY = multi("mall_directory", 2, 0xd8d8d0),
            SHOPPING_CART = prop("shopping_cart", "", 0xd8d8d0),
            MALL_SIGN = multi("mall_sign", 3, 0xe0e0e0),
            LOGO_HALCYON = multi("logo_halcyon", 10, 0xe0e0e0),
            LOGO_NORTHRIVER = multi("logo_northriver", 9, 0xe0e0e0),
            LOGO_CORVANE = multi("logo_corvane", 9, 0xe0e0e0),
            LOGO_PELLMARK = multi("logo_pellmark", 9, 0xe0e0e0),
            LOGO_ORISON = multi("logo_orison", 5, 0xe0e0e0),
            LOGO_MERIDIAN = multi("logo_meridian", 9, 0xe0e0e0),
            LOGO_ARCHE = multi("logo_arche", 9, 0xe0e0e0),
            LOGO_KESTREL = multi("logo_kestrel", 9, 0xe0e0e0),
            LOGO_TALLIS = multi("logo_tallis", 5, 0xe0e0e0),
            LOGO_IRONVALE = multi("logo_ironvale", 9, 0xe0e0e0),
            LOGO_REDFORGE = multi("logo_redforge", 9, 0xe0e0e0),
            LOGO_BOREALIS = multi("logo_borealis", 12, 0xe0e0e0),
            LOGO_SOLENNE = multi("logo_solenne", 10, 0xe0e0e0),
            LOGO_GOLDFIELD = multi("logo_goldfield", 12, 0xe0e0e0),
            LOGO_BRAMBLE = multi("logo_bramble", 4, 0xe0e0e0),
            LOGO_LUMENTRA = multi("logo_lumentra", 12, 0xe0e0e0),
            LOGO_QUILLON = multi("logo_quillon", 9, 0xe0e0e0),
            LOGO_TIDEWELL = multi("logo_tidewell", 10, 0xe0e0e0),
            LOGO_CROSSWIND = multi("logo_crosswind", 5, 0xe0e0e0),
            LOGO_VELAMED = multi("logo_velamed", 9, 0xe0e0e0),
            LOGO_CORINTH = multi("logo_corinth", 9, 0xe0e0e0),
            STORE_SIGN_ZIPLO = multi("store_sign_ziplo", 6, 0xe0e0e0),
            STORE_SIGN_MINUTEBOX = multi("store_sign_minutebox", 6, 0xe0e0e0),
            STORE_SIGN_LUMO = multi("store_sign_lumo", 6, 0xe0e0e0),
            STORE_SIGN_CUBIQ = multi("store_sign_cubiq", 6, 0xe0e0e0),
            STORE_PYLON_ZIPLO = multi("store_pylon_ziplo", 8, 0xe0e0e0),
            STORE_PYLON_MINUTEBOX = multi("store_pylon_minutebox", 8, 0xe0e0e0),
            STORE_PYLON_LUMO = multi("store_pylon_lumo", 8, 0xe0e0e0),
            STORE_PYLON_CUBIQ = multi("store_pylon_cubiq", 8, 0xe0e0e0),
            GAS_PYLON_CORVANE = multi("gas_pylon_corvane", 8, 0xe0e0e0),
            GAS_PYLON_BOREALIS = multi("gas_pylon_borealis", 8, 0xe0e0e0),
            GAS_PYLON_SOLENNE = multi("gas_pylon_solenne", 8, 0xe0e0e0),
            SCHOOL_SIGN_ELEMENTARY = multi("school_sign_elementary", 24, 0xe0e0e0),
            SCHOOL_SIGN_MIDDLE = multi("school_sign_middle", 24, 0xe0e0e0),
            SCHOOL_SIGN_HIGH = multi("school_sign_high", 24, 0xe0e0e0),
            SCHOOL_MONUMENT = multi("school_monument", 8, 0xe0e0e0);
    /** 실내 오브젝트 (욕실·주방·거실·침실·사무실) */
    public static final short[]
            TOILET = multi("toilet", 2, 0xe8e6e0),
            BATHTUB = multi("bathtub", 2, 0xe8e6e0),
            VANITY_SINK = multi("vanity_sink", 2, 0xe8e6e0),
            RESTROOM_STALL = multi("restroom_stall", 2, 0xe8e6e0),
            URINAL = multi("urinal", 2, 0xe8e6e0),
            KITCHEN_CABINET = prop("kitchen_cabinet", "", 0xe8e6e0),
            KITCHEN_SINK = multi("kitchen_sink", 2, 0xe8e6e0),
            UPPER_CABINET = prop("upper_cabinet", "", 0xe8e6e0),
            COFFEE_MACHINE = prop("coffee_machine", "", 0xe8e6e0),
            COUCH = multi("sofa", 2, 0xe8e6e0),
            COFFEE_TABLE = prop("coffee_table", "", 0xe8e6e0),
            FLAT_TV = multi("flat_tv", 2, 0xe8e6e0),
            FLOOR_LAMP = multi("floor_lamp", 2, 0xe8e6e0),
            NIGHTSTAND = multi("nightstand", 2, 0xe8e6e0),
            WARDROBE = multi("wardrobe", 2, 0xe8e6e0),
            COAT_RACK = multi("coat_rack", 2, 0xe8e6e0),
            DINING_TABLE = multi("dining_table", 4, 0xe8e6e0),
            DINING_CHAIR = multi("dining_chair", 2, 0xe8e6e0),
            CUBICLE_DESK = multi("cubicle_desk", 2, 0xe8e6e0),
            OFFICE_DESK = multi("office_desk", 4, 0xe8e6e0),
            MEETING_TABLE = multi("meeting_table", 4, 0xe8e6e0),
            WHITEBOARD = multi("whiteboard", 4, 0xe8e6e0),
            COPIER = prop("copier", "", 0xe8e6e0);
    public static final short[] DRINK_COOLER = multi("drink_cooler", 3, 0xd8d8d0),
            SNACK_WALL_SHELF = multi("snack_wall_shelf", 3, 0xd8d8d0),
            GONDOLA_SHELF = multi("gondola_shelf", 2, 0xd8d8d0),
            GONDOLA_END = multi("gondola_end", 2, 0xd8d8d0),
            OPEN_CASE = multi("open_case", 2, 0xd8d8d0),
            ICE_FREEZER = multi("ice_freezer", 2, 0xd8d8d0),
            POS_COUNTER = multi("pos_counter", 2, 0xd8d8d0),
            STORE_COUNTER = multi("store_counter", 2, 0xd8d8d0),
            CIGARETTE_CABINET = multi("cigarette_cabinet", 2, 0xd8d8d0),
            MICROWAVE_STATION = multi("microwave_station", 2, 0xd8d8d0),
            HOT_WATER_STATION = multi("hot_water_station", 2, 0xd8d8d0),
            BASKET_STACK = prop("basket_stack", "", 0x2846aa), CARDBOARD_BOXES = prop("cardboard_boxes", "", 0xae8a5a);
    public static final short CARDBOARD = CARDBOARD_BOXES[0];
    public static final short[] TUNNEL_SIGN = multi("tunnel_sign", 3, 0xcecbc4);
    public static final short[] SUBWAY_SIGN = multi("subway_sign", 3, 0x1e4a3c), TICKET_MACHINE = multi("ticket_machine", 2, 0x28564a),
            ROUTE_MAP = multi("route_map", 4, 0xeeeee8), DEPARTURE_BOARD = multi("departure_board", 2, 0x101012),
            FARE_GATE = prop("fare_gate", "", 0xbcc0c4), BUFFER_STOP = prop("buffer_stop", "", 0xb0241e),
            RUNWAY_LIGHT = prop("runway_light", "", 0x4678dc), STADIUM_SEAT = prop("stadium_seat", "", 0x285696),
            SUBWAY_PANEL = prop("subway_panel", "", 0x5a6066);
    /** 여러 칸 오브젝트 한 부품: ids[방향*N + 부품] */
    public static short part(short[] ids, int facing, int part) { int n = ids.length / 4; return ids[facing * n + part]; }

    public static final short VINE_N = d("minecraft:vine[north=true]", 0x4a7a2a), VINE_E = d("minecraft:vine[east=true]", 0x4a7a2a),
            VINE_S = d("minecraft:vine[south=true]", 0x4a7a2a), VINE_W = d("minecraft:vine[west=true]", 0x4a7a2a),
            MOSS_CARPET = d("minecraft:moss_carpet", 0x5a7a2e), SHORT_GRASS = d("minecraft:short_grass", 0x6a9a3e);
    /** 철망 담장 상태 [n e s w top post] 64개 — 생성기가 이음을 직접 정함 */
    public static final short[] CHAIN_FENCE = chainFence();
    private static short[] chainFence() {
        short[] a = new short[64];
        for (int i = 0; i < 64; i++)
            a[i] = d("encroach:chain_link_fence[north=" + ((i & 1) != 0) + ",east=" + ((i & 2) != 0) + ",south=" + ((i & 4) != 0) + ",west=" + ((i & 8) != 0)
                    + ",top=" + ((i & 16) != 0) + ",post=" + ((i & 32) != 0) + ",waterlogged=false]", 0x9a9ea2);
        return a;
    }
    /** 철망 담장 한 칸: 이음(북·동·남·서), 맨 윗단, 기둥 */
    public static short chain(boolean n, boolean e, boolean s, boolean w, boolean top, boolean post) {
        return CHAIN_FENCE[(n ? 1 : 0) | (e ? 2 : 0) | (s ? 4 : 0) | (w ? 8 : 0) | (top ? 16 : 0) | (post ? 32 : 0)];
    }
    /** v4 5단계: 연결 담장 (생성기가 옆·대각선 칸을 보고 이음을 풂 — CityBlocks.link) */
    public static final short RAILING = d("encroach:steel_railing", 0xb4b8bc), IRON_FENCE = d("encroach:iron_fence", 0x26262a),
            GUARD_BEAM = d("encroach:guardrail_beam", 0xa8acae), BARBED = d("encroach:barbed_wire", 0x8a8e90), RAZOR = d("encroach:razor_wire", 0xb8bcc0),
            CHAIN_LINK = d("encroach:chain_link_fence", 0x9a9ea2);
    public static final short MANHOLE_ROAD = d("encroach:manhole_road", 0x2a2a2a);
    public static final short FL_POPPY = d("minecraft:poppy", 0xc12a1e), FL_DANDELION = d("minecraft:dandelion", 0xe8d33a), FL_TULIP = d("minecraft:red_tulip", 0xc93a2a),
            FL_DAISY = d("minecraft:oxeye_daisy", 0xe8e8d8), FL_CORN = d("minecraft:cornflower", 0x4a6ad0), FL_ALLIUM = d("minecraft:allium", 0xb070d0),
            FL_BLUET = d("minecraft:azure_bluet", 0xdce6e8), FL_PINK = d("minecraft:pink_tulip", 0xe8a0b8), AZALEA_LEAVES = d("minecraft:flowering_azalea_leaves[persistent=true]", 0x5f7a32),
            LILY_PAD = d("minecraft:lily_pad", 0x2a6a1a), FERN_PLANT = d("minecraft:fern", 0x5a8a3a);
    public static final short[] FLOWERS = {FL_POPPY, FL_DANDELION, FL_TULIP, FL_DAISY, FL_CORN, FL_ALLIUM, FL_BLUET, FL_PINK};
    public static final short AWN_RED = d("minecraft:red_wool", 0xa02722), AWN_GREEN = d("minecraft:green_wool", 0x546d1b), AWN_BLUE = d("minecraft:blue_wool", 0x35399d),
            AWN_STRIPE = d("minecraft:white_wool", 0xe9ecec), AWN_BLACK = d("minecraft:black_wool", 0x141519);
    /** 학교 이름 팻말 (북쪽을 봄, 글씨는 장식 단계가 넣음) */
    public static final short NAME_SIGN_N = d("minecraft:oak_sign[rotation=8]", 0x9c7f4e);

    /** 판유리 창 (외벽 방향에 맞춰 이음): [0] 동서로 이어짐(남·북 외벽), [1] 남북으로 이어짐(동·서 외벽) */
    private static short[] pane(String id, int rgb) {
        return new short[]{d("minecraft:" + id + "[east=true,west=true,north=false,south=false,waterlogged=false]", rgb),
                d("minecraft:" + id + "[east=false,west=false,north=true,south=true,waterlogged=false]", rgb)};
    }
    public static final short[] PANE_CLEAR = pane("glass_pane", 0xb9dbe2), PANE_GRAY = pane("gray_stained_glass_pane", 0x4c4c4c),
            PANE_LBLUE = pane("light_blue_stained_glass_pane", 0x6699d8), PANE_CYAN = pane("cyan_stained_glass_pane", 0x4c7f99);
    /** 유리 블록 → 같은 색 판유리 (없으면 투명) */
    public static short paneOf(short glass, boolean alongX) {
        short[] p = glass == GLASS_GR ? PANE_GRAY : glass == GLASS_LB ? PANE_LBLUE : glass == GLASS_CY ? PANE_CYAN : PANE_CLEAR;
        return p[alongX ? 0 : 1];
    }
    /** 걸어 지나갈 수 있는(발 칸을 막지 않는) 가구 */
    public static boolean walkable(short b) { return b >= CARPET_GRAY && b <= CARPET_BLUE || b == LANTERN_HANG || b >= CEIL[0] && b <= CEIL_LIT[3] || b >= EXIT[0] && b <= EXIT[3] || b >= VINE_N && b <= SHORT_GRASS; }

    // Create 모드 철도 (없으면 바닐라 레일·공기)
    public static final short CR_TRACK_Z = d2("create:track[shape=zo]", "minecraft:rail[shape=north_south]", 0x6a5a4a),
            CR_TRACK_X = d2("create:track[shape=xo]", "minecraft:rail[shape=east_west]", 0x6a5a4a),
            CR_TRACK_PZ = d2("create:track[shape=zo]", "minecraft:powered_rail[shape=north_south,powered=true]", 0x6a5a4a),
            CR_TRACK_PX = d2("create:track[shape=xo]", "minecraft:powered_rail[shape=east_west,powered=true]", 0x6a5a4a),
            CR_BED_P = d2("encroach:rail_ballast", "encroach:battery_bank", 0x5c5854),
            CR_BOGEY_Z = d2("create:small_bogey[axis=z]", "minecraft:air", 0x444444), CR_BOGEY_X = d2("create:small_bogey[axis=x]", "minecraft:air", 0x444444),
            CR_CASING = d2("create:railway_casing", "minecraft:air", 0x3c4a5a), CR_GLASS = d2("create:framed_glass", "minecraft:air", 0xb0c8d0),
            CR_STATION = d2("create:track_station", "minecraft:air", 0x8a6a3a),
            CR_CROSS = d2("create:track[shape=cr_o]", "minecraft:rail[shape=north_south]", 0x6a5a4a);
    public static final short[] CR_DOOR_L = new short[4], CR_DOOR_U = new short[4], CR_CONTROLS = new short[4];
    public static final short CR_SEAT = d2("create:blue_seat", "minecraft:blue_carpet", 0x2c4a9a);
    // v3: Create 공장·물류 설비 (Create 가 없으면 바닐라로 대체)
    public static final short CRF_PRESS_X = d2("create:mechanical_press[facing=east]", "minecraft:piston[facing=down]", 0x8a7a64),
            CRF_PRESS_Z = d2("create:mechanical_press[facing=north]", "minecraft:piston[facing=down]", 0x8a7a64),
            CRF_MIXER = d2("create:mechanical_mixer", "minecraft:hopper", 0x8a7a64),
            CRF_BASIN = d2("create:basin", "minecraft:cauldron", 0x7a7a74), CRF_DEPOT = d2("create:depot", "minecraft:smooth_stone_slab", 0x8a8a84),
            CRF_SHAFT_X = d2("create:shaft[axis=x]", "minecraft:chain[axis=x]", 0x9a9a94), CRF_SHAFT_Z = d2("create:shaft[axis=z]", "minecraft:chain[axis=z]", 0x9a9a94),
            CRF_SHAFT_Y = d2("create:shaft[axis=y]", "minecraft:chain[axis=y]", 0x9a9a94),
            CRF_COG_Y = d2("create:cogwheel[axis=y]", "minecraft:spruce_trapdoor[half=top]", 0x8a6a44), CRF_COG_X = d2("create:cogwheel[axis=x]", "minecraft:stripped_spruce_log[axis=x]", 0x8a6a44),
            CRF_LCOG_X = d2("create:large_cogwheel[axis=x]", "minecraft:stripped_spruce_log[axis=x]", 0x8a6a44),
            CRF_GEARBOX = d2("create:gearbox[axis=y]", "minecraft:barrel", 0x8a8070),
            CRF_GIRDER_V = d2("create:metal_girder", "minecraft:iron_bars", 0x505458),
            CRF_GIRDER_X = d2("create:metal_girder[x=true,top=true,bottom=true]", "encroach:steel_plate", 0x505458),
            CRF_GIRDER_Z = d2("create:metal_girder[z=true,top=true,bottom=true]", "encroach:steel_plate", 0x505458),
            CRF_TANK_B = d2("create:fluid_tank[bottom=true,top=false,shape=window]", "encroach:bronze_sheet", 0xb07a4a),
            CRF_TANK_M = d2("create:fluid_tank[bottom=false,top=false,shape=window]", "encroach:bronze_sheet", 0xb07a4a),
            CRF_TANK_T = d2("create:fluid_tank[bottom=false,top=true,shape=window]", "encroach:bronze_sheet", 0xb07a4a),
            CRF_PIPE_X = d2("create:fluid_pipe[east=true,west=true,north=false,south=false,up=false,down=false]", "minecraft:lightning_rod[facing=east]", 0xb07a4a),
            CRF_PIPE_Y = d2("create:fluid_pipe[east=false,west=false,north=false,south=false,up=true,down=true]", "minecraft:lightning_rod[facing=up]", 0xb07a4a),
            CRF_PUMP_X = d2("create:mechanical_pump[facing=east]", "encroach:bronze_sheet", 0xb07a4a),
            CRF_BURNER = d2("create:blaze_burner", "minecraft:blast_furnace", 0x6a5a4a),
            CRF_SAW_UP = d2("create:mechanical_saw[facing=up,axis_along_first=true]", "minecraft:stonecutter", 0x8a7a64),
            CRF_FAN_UP = d2("create:encased_fan[facing=up]", "minecraft:smoker", 0x6a6a64),
            CRF_DEPLOYER_DN = d2("create:deployer[facing=down]", "minecraft:dispenser[facing=down]", 0x8a7a64),
            CRF_ARM = d2("create:mechanical_arm", "minecraft:grindstone", 0xb08a40),
            CRF_CHUTE = d2("create:chute[facing=down,shape=window]", "minecraft:hopper", 0x7a7a74),
            CRF_VAULT_X = d2("create:item_vault[axis=x]", "minecraft:barrel[facing=up]", 0x5a6a7a),
            CRF_FUNNEL_UP = d2("create:andesite_funnel[facing=up]", "minecraft:hopper", 0x8a8a84),
            CRF_MILL = d2("create:millstone", "minecraft:grindstone", 0x8a8a84), CRF_CRUSH_X = d2("create:crushing_wheel[axis=x]", "minecraft:cobblestone", 0x6a6a64),
            CRF_SPOUT = d2("create:spout", "minecraft:hopper", 0xb07a4a), CRF_DRAIN = d2("create:item_drain", "minecraft:cauldron", 0x8a8a84),
            CRF_CASING_A = d2("create:andesite_casing", "minecraft:stripped_spruce_wood", 0x9a8a6a), CRF_CASING_B = d2("create:brass_casing", "minecraft:stripped_jungle_wood", 0xa08040),
            CRF_CASING_C = d2("create:copper_casing", "encroach:bronze_sheet", 0xb07a4a), CRF_IND_IRON = d2("create:industrial_iron_block", "encroach:steel_plate", 0x6a6e70),
            CRF_CARDBOARD = d2("create:cardboard_block[axis=x]", "minecraft:barrel[facing=up]", 0xb08c60), CRF_CARDBOARD_B = d2("create:bound_cardboard_block[axis=z]", "minecraft:barrel[facing=up]", 0xb08c60),
            CRF_FROGPORT = d2("create:package_frogport", "minecraft:air", 0x6a9a4a), CRF_CHAIN_CONV = d2("create:chain_conveyor", "encroach:steel_plate", 0x6a6e70),
            CRF_SCAFFOLD = d2("create:andesite_scaffolding", "minecraft:scaffolding", 0x9a8a6a),
            CRF_FLYWHEEL_X = d2("create:flywheel[axis=x]", "encroach:steel_plate", 0x6a6e70);
    public static final short[] CRF_CRAFTER = new short[4], CRF_PACKAGER = new short[4], CRF_STRESS = new short[4], CRF_ENGINE = new short[4], CRF_NIXIE = new short[4], CRF_DISPLAY = new short[4];
    static {
        for (int i = 0; i < 4; i++) {
            CRF_CRAFTER[i] = d2("create:mechanical_crafter[facing=" + DIR[i] + ",pointing=up]", "minecraft:crafter[orientation=" + DIR[i] + "_up]", 0xa08040);
            CRF_PACKAGER[i] = d2("create:packager[facing=" + DIR[i] + "]", "minecraft:barrel[facing=" + DIR[i] + "]", 0x9a8a6a);
            CRF_STRESS[i] = d2("create:stressometer[facing=" + DIR[i] + "]", "minecraft:observer[facing=" + DIR[i] + "]", 0x8a8a84);
            CRF_ENGINE[i] = d2("create:steam_engine[face=wall,facing=" + DIR[i] + "]", "encroach:steel_plate", 0x6a6e70);
            CRF_NIXIE[i] = d2("create:nixie_tube[facing=" + DIR[i] + "]", "minecraft:air", 0x8a5a3a);
            CRF_DISPLAY[i] = d2("create:display_board[facing=" + DIR[i] + "]", "minecraft:black_concrete", 0x202020);
        }
    }

    /** 열차 차체 (바닐라 블록 — Create 가 없어도 멈춰 선 열차로 보임) */
    public static final short TR_BODY = d("minecraft:white_concrete", 0xcfd5d6), TR_STRIPE = d("minecraft:blue_concrete", 0x2c2e8f),
            TR_WIN = d("minecraft:black_stained_glass", 0x191919), TR_ROOF = d("encroach:white_stone_smooth", 0xece6df),
            TR_ROOF_EDGE = d("encroach:white_stone_smooth_slab[type=bottom]", 0xece6df), TR_LIGHT = d("minecraft:sea_lantern", 0xd6e8e0);
    public static final short[] TR_NOSE = new short[4];
    static { for (int i = 0; i < 4; i++) TR_NOSE[i] = d("encroach:white_stone_smooth_stairs[facing=" + DIR[i] + "]", 0xece6df); }
    static {
        for (int i = 0; i < 4; i++) {
            CR_DOOR_L[i] = d2("create:train_door[facing=" + DIR[i] + ",half=lower]", "minecraft:iron_door[facing=" + DIR[i] + ",half=lower]", 0x5a6a7a);
            CR_DOOR_U[i] = d2("create:train_door[facing=" + DIR[i] + ",half=upper]", "minecraft:iron_door[facing=" + DIR[i] + ",half=upper]", 0x5a6a7a);
            CR_CONTROLS[i] = d2("create:controls[facing=" + DIR[i] + "]", "minecraft:air", 0x7a6a5a);
        }
    }
    /** 지하철역 편의점 간판 띠 (연두 · 흰 칸) */
    public static final short CVS_LIME = d("minecraft:lime_concrete", 0x5ea918), CVS_WHITE = d("minecraft:white_concrete", 0xcfd5d6);
    // 요구 #199 정읍 양옥 본채 + 한옥 별채 저택 (Estate)
    public static final short DS_BRICKS = d("minecraft:deepslate_bricks", 0x46464a), DS_BRICKS_CR = d("minecraft:cracked_deepslate_bricks", 0x404044),
            DOAK_LOG = d("minecraft:stripped_dark_oak_log[axis=y]", 0x4a3320), DOAK_LOG_X = d("minecraft:stripped_dark_oak_log[axis=x]", 0x4a3320),
            DOAK_LOG_Z = d("minecraft:stripped_dark_oak_log[axis=z]", 0x4a3320), DARK_OAK_TRUNK = d("minecraft:dark_oak_log[axis=y]", 0x3c2c1a),
            BIRCH_PLANKS = d("minecraft:birch_planks", 0xc8b77a), SPRUCE_LEAVES = d("minecraft:spruce_leaves[persistent=true]", 0x3d5e3d),
            MAPLE_LEAVES = d("minecraft:nether_wart_block", 0x8c1d1a), MAPLE_LEAVES2 = d("minecraft:red_terracotta", 0x8f3d2e),
            DS_TILE_SLAB_T = d("minecraft:deepslate_tile_slab[type=top]", 0x363637), DS_TILE_SLAB_B = d("minecraft:deepslate_tile_slab[type=bottom]", 0x363637),
            SB_SLAB = d("minecraft:stone_brick_slab[type=bottom]", 0x7a7a7a), SB_WALL = d("minecraft:stone_brick_wall[up=true]", 0x7a7a7a),
            DPOT = d("minecraft:decorated_pot[facing=south]", 0x8e5a3c), BIRCH_TD_TOP = d("minecraft:birch_trapdoor[half=top,open=false]", 0xd6c892),
            PANE_CORNER_SW = d("minecraft:glass_pane[east=false,west=true,north=false,south=true,waterlogged=false]", 0xb9dbe2),
            PANE_CORNER_NW = d("minecraft:glass_pane[east=false,west=true,north=true,south=false,waterlogged=false]", 0xb9dbe2);
    // 요구 #203 새솔빛여고 · 민트숲약국
    public static final short MUD_BRICKS = d("minecraft:mud_bricks", 0x8c6b50), WG_TC = d("minecraft:white_glazed_terracotta[facing=north]", 0xf0f2ee),
            OAK_SLAB_B = d("minecraft:oak_slab[type=bottom]", 0xa2834f), OAK_SLAB_T = d("minecraft:oak_slab[type=top]", 0xa2834f),
            CARPET_LBLUE = d("minecraft:light_blue_carpet", 0x3aafd9), CARPET_YELLOW = d("minecraft:yellow_carpet", 0xf8c527),
            CARPET_GREEN = d("minecraft:green_carpet", 0x546d1b), CARPET_WHITE = d("minecraft:white_carpet", 0xe9ecec),
            CONC_PINK = d("minecraft:pink_concrete", 0xd5658e),
            CONC_LBLUE = d("minecraft:light_blue_concrete", 0x2389c6), OAK_LOG = d("minecraft:oak_log[axis=y]", 0x6d5532),
            PRISMARINE_BR = d("minecraft:prismarine_bricks", 0x63ab9e), GRAY_CONC_POWDER = d("minecraft:light_gray_concrete_powder", 0x9a9a94);
    /** 열린 자작나무 다락문 (화장실 칸 문) — 방향 = 판이 붙는 쪽의 반대 (facing=north 면 칸의 남쪽 면) */
    public static final short[] BIRCH_STALL = four("minecraft:birch_trapdoor[facing=%s,half=bottom,open=true]", 0xd6c892),
            PRIS_STAIR = four("minecraft:prismarine_brick_stairs[facing=%s,half=bottom]", 0x63ab9e),
            PRIS_STAIR_TOP = four("minecraft:prismarine_brick_stairs[facing=%s,half=top]", 0x63ab9e),
            OAK_STAIR = four("minecraft:oak_stairs[facing=%s,half=bottom]", 0xa2834f),
            LG_CONC_STAIR = four("minecraft:stone_brick_stairs[facing=%s,half=bottom]", 0x7a7a7a), LG_CONC_STAIR_TOP = four("minecraft:stone_brick_stairs[facing=%s,half=top]", 0x7a7a7a),
            HDOOR_L = four("minecraft:oak_door[facing=%s,half=lower,hinge=left,open=false]", 0xa2834f),
            HDOOR_U = four("minecraft:oak_door[facing=%s,half=upper,hinge=left,open=false]", 0xa2834f),
            GDOOR_L = four("minecraft:iron_door[facing=%s,half=lower,hinge=left,open=false]", 0xc8c8c8),
            GDOOR_U = four("minecraft:iron_door[facing=%s,half=upper,hinge=left,open=false]", 0xc8c8c8),
            BANNER_W = four("minecraft:white_wall_banner[facing=%s]", 0xe9ecec);
    /** 기와 계단(아래 반) · 짙은 참나무 문 · 자작나무 문 · 자작나무 창호(세운 다락문) — 방향 0 북 1 동 2 남 3 서 */
    public static final short[] DS_TILE_STAIR = four("minecraft:deepslate_tile_stairs[facing=%s,half=bottom]", 0x363637),
            DOAK_DOOR_L = four("minecraft:dark_oak_door[facing=%s,half=lower,hinge=left,open=false]", 0x4a3320),
            DOAK_DOOR_U = four("minecraft:dark_oak_door[facing=%s,half=upper,hinge=left,open=false]", 0x4a3320),
            BIRCH_DOOR_L = four("minecraft:birch_door[facing=%s,half=lower,hinge=left,open=false]", 0xd6c892),
            BIRCH_DOOR_U = four("minecraft:birch_door[facing=%s,half=upper,hinge=left,open=false]", 0xd6c892),
            BIRCH_TD = four("minecraft:birch_trapdoor[facing=%s,half=bottom,open=true]", 0xd6c892);
    // 요구 #199-2 담양 다가구주택 (MultiHouse)
    public static final short PEARL_FROG = d("minecraft:pearlescent_froglight[axis=y]", 0xe6d8e4),
            BARS_X = d("minecraft:iron_bars[east=true,west=true,north=false,south=false,waterlogged=false]", 0x2c2c2e),
            BARS_Z = d("minecraft:iron_bars[east=false,west=false,north=true,south=true,waterlogged=false]", 0x2c2c2e);
    public static final short[] SB_STAIR = four("minecraft:stone_brick_stairs[facing=%s,half=bottom]", 0x7a7a7a);
    /** 인터체인지 (v10 · 월드 생성 때 미리 놓음): site.bin 팔레트 + 도로 블록 이름 → 번호. ic.IcGen 이 씀 */
    public static final java.util.Map<String, Short> IC_IDS = icPalette();
    private static java.util.Map<String, Short> icPalette() {
        java.util.Map<String, Short> m = new java.util.HashMap<>();
        java.util.List<String> names = new java.util.ArrayList<>(java.util.List.of("minecraft:air", "minecraft:black_concrete", "minecraft:gray_concrete_powder",
                "minecraft:white_concrete", "minecraft:yellow_concrete", "minecraft:polished_andesite", "minecraft:dirt", "minecraft:grass_block"));
        try (java.io.InputStream raw = Pal.class.getResourceAsStream("/data/encroach/interchange/site.bin")) {
            if (raw != null) {
                java.io.DataInputStream in = new java.io.DataInputStream(new java.io.BufferedInputStream(new java.util.zip.GZIPInputStream(raw)));
                byte[] magic = new byte[4]; in.readFully(magic);
                in.readUnsignedShort(); in.readUnsignedShort(); in.readShort(); in.readShort(); in.readShort(); in.readUnsignedShort();
                int np = in.readUnsignedShort();
                for (int i = 0; i < np; i++) { byte[] b = new byte[in.readUnsignedByte()]; in.readFully(b); names.add(new String(b, java.nio.charset.StandardCharsets.UTF_8)); }
            }
        } catch (Exception e) { System.err.println("[ic] site.bin 팔레트 읽기 실패: " + e); }
        for (String nm : names) if (!m.containsKey(nm)) m.put(nm, nm.equals("minecraft:air") ? AIR : d(nm, 0x808080));
        return m;
    }
    public static short ic(String name) { Short v = IC_IDS.get(name); return v == null ? STONE : v; }

    public static int count() { return n; }
    public static boolean solid(short b) { return b != AIR && b != WATER && b != COBWEB && b != IRON_BARS && b != LANTERN && b != RAIL_NS && b != RAIL_EW && b != END_ROD && !(b >= LADDER_N && b <= LADDER_W) && !(b >= DOOR_E_L && b <= HDOOR_S_U) && b != IRON_DOOR_L && b != IRON_DOOR_U; }
}
