package com.example.encroach.compat.create.electric;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 지중 전선 (12/8 · 45) — 땅에 묻는 굵은 피복 전선. 서로 · 지중 단자함과 6방향으로 이어짐.
 * 흙 · 돌 등을 들고 전선을 우클릭하면 그 재료로 '덮임' — 겉보기 · 소리 · 단단함이 그 블록과 같아지고 전선은 속에서 그대로 이어짐.
 * 덮인 칸을 캐면 덮개만 걷히고(덮개 블록이 나옴) 전선이 드러남. 웅크리고 땅(흙 등)에 전선을 쓰면 그 땅 속에 바로 묻힘.
 * 스스로는 전기를 담지 않음: 이어진 지중 단자함끼리 전기를 주고받는 길.
 */
public class BuriedCableBlock extends PipeBlock {
    public static final MapCodec<BuriedCableBlock> CODEC = simpleCodec(BuriedCableBlock::new);

    /** 덮개 재료 */
    public enum Cover implements StringRepresentable {
        NONE(null), DIRT(Blocks.DIRT), COARSE_DIRT(Blocks.COARSE_DIRT), ROOTED_DIRT(Blocks.ROOTED_DIRT), GRASS_BLOCK(Blocks.GRASS_BLOCK),
        PODZOL(Blocks.PODZOL), MUD(Blocks.MUD), PACKED_MUD(Blocks.PACKED_MUD), CLAY(Blocks.CLAY), GRAVEL(Blocks.GRAVEL), SAND(Blocks.SAND), RED_SAND(Blocks.RED_SAND),
        STONE(Blocks.STONE), COBBLESTONE(Blocks.COBBLESTONE), DEEPSLATE(Blocks.DEEPSLATE), COBBLED_DEEPSLATE(Blocks.COBBLED_DEEPSLATE), TUFF(Blocks.TUFF),
        ANDESITE(Blocks.ANDESITE), GRANITE(Blocks.GRANITE), DIORITE(Blocks.DIORITE), NETHERRACK(Blocks.NETHERRACK), SNOW_BLOCK(Blocks.SNOW_BLOCK);
        public final Block block;
        Cover(Block b) { block = b; }
        @Override public String getSerializedName() { return name().toLowerCase(java.util.Locale.ROOT); }
        public BlockState state() { return block == null ? Blocks.AIR.defaultBlockState() : block.defaultBlockState(); }
        public static Cover of(Block b) { for (Cover c : values()) if (c.block == b) return c; return NONE; }
    }
    public static final EnumProperty<Cover> COVER = EnumProperty.create("cover", Cover.class);

    public BuriedCableBlock(Properties p) {
        super(0.15625F, p);                                                      // 굵기 5px (둥근 피복)
        BlockState s = stateDefinition.any().setValue(COVER, Cover.NONE);
        for (var e : PROPERTY_BY_DIRECTION.values()) s = s.setValue(e, false);
        registerDefaultState(s);
    }
    @Override protected MapCodec<? extends PipeBlock> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(NORTH, EAST, SOUTH, WEST, UP, DOWN, COVER); }
    public static boolean covered(BlockState s) { return s.getValue(COVER) != Cover.NONE; }

    /** 이어지는 상대: 지중 전선 · 지중 단자함 */
    public static boolean joins(BlockState s) {
        return s.getBlock() instanceof BuriedCableBlock || (s.getBlock() instanceof DeviceBlock d && d.kind == DeviceBlock.Kind.JUNCTION);
    }
    public static BlockState connect(BlockGetter l, BlockPos p, BlockState s) {
        for (Direction d : Direction.values()) s = s.setValue(PROPERTY_BY_DIRECTION.get(d), joins(l.getBlockState(p.relative(d))));
        return s;
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return connect(c.getLevel(), c.getClickedPos(), defaultBlockState()); }
    @Override
    protected BlockState updateShape(BlockState s, Direction d, BlockState n, LevelAccessor l, BlockPos p, BlockPos np) {
        return s.setValue(PROPERTY_BY_DIRECTION.get(d), joins(n));
    }

    // ---------------------------------------------------------------- 덮였으면 그 블록처럼
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return covered(s) ? Shapes.block() : super.getShape(s, l, p, c); }
    @Override protected VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return covered(s) ? Shapes.block() : super.getCollisionShape(s, l, p, c); }
    @Override protected VoxelShape getOcclusionShape(BlockState s, BlockGetter l, BlockPos p) { return covered(s) ? Shapes.block() : Shapes.empty(); }
    @Override protected boolean propagatesSkylightDown(BlockState s, BlockGetter l, BlockPos p) { return !covered(s); }
    @Override protected int getLightBlock(BlockState s, BlockGetter l, BlockPos p) { return covered(s) ? 15 : 0; }
    @Override protected float getShadeBrightness(BlockState s, BlockGetter l, BlockPos p) { return covered(s) ? 0.2F : 1.0F; }
    @Override public SoundType getSoundType(BlockState s, LevelReader l, BlockPos p, Entity e) { return covered(s) ? s.getValue(COVER).state().getSoundType() : super.getSoundType(s, l, p, e); }
    @Override
    protected float getDestroyProgress(BlockState s, Player pl, BlockGetter l, BlockPos p) {
        return covered(s) ? s.getValue(COVER).state().getDestroyProgress(pl, l, p) : super.getDestroyProgress(s, pl, l, p);
    }

    /** 덮인 칸을 캐면: 덮개만 걷힘 (덮개 블록이 그 블록 규칙대로 나옴 — 잔디 → 흙, 돌 → 조약돌) · 전선은 남음 */
    @Override
    public boolean onDestroyedByPlayer(BlockState s, Level l, BlockPos p, Player pl, boolean willHarvest, FluidState fluid) {
        if (!covered(s)) return super.onDestroyedByPlayer(s, l, p, pl, willHarvest, fluid);
        BlockState cover = s.getValue(COVER).state();
        if (!l.isClientSide) {
            l.levelEvent(2001, p, Block.getId(cover));                                  // 깨지는 조각 · 소리
            if (!pl.isCreative() && pl.hasCorrectToolForDrops(cover, l, p)) Block.dropResources(cover, l, p, null, pl, pl.getMainHandItem());
            l.setBlock(p, s.setValue(COVER, Cover.NONE), 3);
        }
        return false;
    }

    /** 덮개 재료(흙 · 돌 …)를 들고 우클릭 → 덮기 */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, InteractionHand h, BlockHitResult hit) {
        if (covered(s) || !(st.getItem() instanceof BlockItem bi)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        Cover c = Cover.of(bi.getBlock());
        if (c == Cover.NONE) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!l.isClientSide) {
            l.setBlock(p, s.setValue(COVER, c), 3);
            SoundType snd = c.state().getSoundType();
            l.playSound(null, p, snd.getPlaceSound(), SoundSource.BLOCKS, (snd.getVolume() + 1F) / 2F, snd.getPitch() * 0.8F);
            if (!pl.getAbilities().instabuild) st.shrink(1);
        }
        return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }
}
