package com.example.encroach.entity.npc;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.Tags;

/**
 * NPC 시야.
 * 바닐라 hasLineOfSight 는 유리도 벽으로 보지만, 여기서는
 *  - 불투명한 블록(돌·나무·흙·문 …)은 시야를 막고
 *  - 유리·판유리·철창·얼음·울타리처럼 너머가 보이는 블록은 통과하며
 *  - 나뭇잎은 3겹 이상 겹치면 막는다.
 * 표적의 눈·몸통·발 세 곳 중 한 곳이라도 보이면 보인다고 판단.
 */
public final class NpcSight {
    private NpcSight() {}

    public static final double MAX = 96.0;

    public static boolean sees(Entity from, Entity t) {
        if (from == null || t == null || from.level() != t.level()) return false;
        return sees(from.level(), from.getEyePosition(), t);
    }

    public static boolean sees(Level lv, Vec3 eye, Entity t) {
        if (eye.distanceToSqr(t.position()) > MAX * MAX) return false;
        double h = t.getBbHeight();
        if (clear(lv, eye, t.getEyePosition())) return true;
        if (clear(lv, eye, t.position().add(0, h * 0.5, 0))) return true;
        return clear(lv, eye, t.position().add(0, Math.min(0.3, h * 0.2), 0));
    }

    /** a → b 사이를 막는 불투명 블록이 없는지 */
    public static boolean clear(Level lv, Vec3 a, Vec3 b) {
        if (a.distanceToSqr(b) < 1.0E-4) return true;
        int[] leaves = {0};
        Boolean hit = BlockGetter.traverseBlocks(a, b, lv, (level, pos) -> {
            if (!level.isLoaded(pos)) return Boolean.TRUE;
            BlockState s = level.getBlockState(pos);
            if (s.isAir() || seeThrough(s)) return null;
            VoxelShape sh = s.getCollisionShape(level, pos, CollisionContext.empty());
            if (sh.isEmpty()) return null;                                   // 풀·꽃·횃불 등
            BlockHitResult r = sh.clip(a, b, pos);
            if (r == null) return null;
            if (s.is(BlockTags.LEAVES)) return ++leaves[0] >= 3 ? Boolean.TRUE : null;
            return Boolean.TRUE;
        }, level -> Boolean.FALSE);
        return !Boolean.TRUE.equals(hit);
    }

    /** 너머가 보이는 블록 */
    public static boolean seeThrough(BlockState s) {
        if (s.is(Blocks.TINTED_GLASS) || s.is(Tags.Blocks.GLASS_BLOCKS_TINTED)) return false;
        Block b = s.getBlock();
        return b instanceof HalfTransparentBlock || b instanceof IronBarsBlock || b instanceof ChainBlock
                || s.is(Tags.Blocks.GLASS_BLOCKS) || s.is(Tags.Blocks.GLASS_PANES)
                || s.is(BlockTags.FENCES) || s.is(BlockTags.FENCE_GATES);
    }

    /** 사람이 설 수 있는 칸인지 (발밑이 단단하고 머리 위 두 칸이 비어 있음) */
    public static boolean standable(Level lv, BlockPos p) {
        BlockState below = lv.getBlockState(p.below());
        if (!below.isFaceSturdy(lv, p.below(), Direction.UP) && !below.is(BlockTags.SLABS) && !below.is(BlockTags.STAIRS)) return false;
        if (!lv.getFluidState(p.below()).isEmpty() && below.getCollisionShape(lv, p.below()).isEmpty()) return false;
        for (int i = 0; i < 2; i++) {
            BlockPos q = p.above(i);
            BlockState s = lv.getBlockState(q);
            if (!s.getCollisionShape(lv, q).isEmpty()) return false;
            if (s.is(Blocks.LAVA) || s.is(Blocks.FIRE) || !lv.getFluidState(q).isEmpty() && i == 1) return false;
        }
        return true;
    }
}
