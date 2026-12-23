package com.example.encroach.block.prop;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * 오리지날 철망 담장 (체인링크): 철창처럼 옆 담장·벽에 이어지고, 꺾이는 곳·끝·몇 칸마다 기둥이 섬.
 * TOP = 위에 같은 담장이 없음 → 맨 위 가로 파이프(레일) + 기둥 마개. POST = 기둥 있음.
 */
public class ChainLinkFenceBlock extends IronBarsBlock {
    public static final BooleanProperty TOP = BooleanProperty.create("top");
    public static final BooleanProperty POST = BooleanProperty.create("post");
    public static final MapCodec<ChainLinkFenceBlock> CODEC = simpleCodec(ChainLinkFenceBlock::new);

    public ChainLinkFenceBlock(Properties p) {
        super(p);
        this.registerDefaultState(this.defaultBlockState().setValue(TOP, true).setValue(POST, true));
    }

    @Override public MapCodec<? extends IronBarsBlock> codec() { return CODEC; }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        super.createBlockStateDefinition(b);
        b.add(TOP, POST);
    }

    /** 기둥: 곧은 줄(남북 또는 동서만)이 아니면 기둥, 곧은 줄도 4칸마다 기둥 */
    public static boolean needsPost(BlockState s, BlockPos p) {
        boolean n = s.getValue(NORTH), e = s.getValue(EAST), so = s.getValue(SOUTH), w = s.getValue(WEST);
        boolean straightNS = n && so && !e && !w, straightEW = e && w && !n && !so;
        if (straightNS) return Math.floorMod(p.getZ(), 4) == 0;
        if (straightEW) return Math.floorMod(p.getX(), 4) == 0;
        return true;
    }

    BlockState refresh(BlockState s, BlockGetter l, BlockPos p) {
        s = s.setValue(TOP, !(l.getBlockState(p.above()).getBlock() instanceof ChainLinkFenceBlock));
        return s.setValue(POST, needsPost(s, p));
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState s = super.getStateForPlacement(ctx);
        return s == null ? null : refresh(s, ctx.getLevel(), ctx.getClickedPos());
    }

    @Override protected BlockState updateShape(BlockState s, Direction d, BlockState n, LevelAccessor l, BlockPos p, BlockPos np) {
        return refresh(super.updateShape(s, d, n, l, p, np), l, p);
    }
}
