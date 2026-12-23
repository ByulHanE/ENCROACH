package com.example.encroach.vigil;

import com.example.encroach.EncroachMod;
import com.example.encroach.block.prop.MultiPropBlock;
import com.example.encroach.block.prop.PropBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 갱단 5 '비질리아' 소품 블록 (12/12 모델 단계). 모델 · 텍스처 · 블록 상태 · 판정 상자(VigilShapes)는 tools/mobdocs/gangs/vigilia_blocks.py 가 만듦 (3면도 소품 그대로).
 * 감염체 우리(2×2×2칸, 쇠창살 · 쇠사슬 · 자물쇠) · 제단(2×1칸, 흰 천 · 촛불) · 쉼터 팻말 · 흰 천 걸개(지나갈 수 있음).
 * 부수면 아무것도 안 나옴 · 아이템 없음 (기지 전용) — 시험: /encroach vigil props (내 앞에 네 가지를 놓음)
 */
public final class VigilBlocks {
    private VigilBlocks() {}
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EncroachMod.MOD_ID);

    private static BlockBehaviour.Properties solid(SoundType s, MapColor c, float hard) {
        return BlockBehaviour.Properties.of().mapColor(c).strength(hard).sound(s).noOcclusion().noLootTable().pushReaction(PushReaction.BLOCK);
    }

    public static final DeferredBlock<MultiPropBlock> CAGE = BLOCKS.register("vigilia_cage",
            () -> new MultiPropBlock(solid(SoundType.CHAIN, MapColor.METAL, 6.0F).requiresCorrectToolForDrops(), 2, 2, 2, VigilShapes.CAGE, VigilShapes.CAGE_PARTS));
    public static final DeferredBlock<MultiPropBlock> ALTAR = BLOCKS.register("vigilia_altar",
            () -> new MultiPropBlock(solid(SoundType.WOOL, MapColor.SNOW, 1.5F).lightLevel(s -> 6), 2, 1, 1, VigilShapes.ALTAR, VigilShapes.ALTAR_PARTS));
    public static final DeferredBlock<PropBlock> SIGN = BLOCKS.register("vigilia_sign",
            () -> new PropBlock(solid(SoundType.WOOD, MapColor.WOOD, 1.0F).lightLevel(s -> 5), VigilShapes.SIGN));
    public static final DeferredBlock<PropBlock> HANGING = BLOCKS.register("vigilia_hanging",
            () -> new PropBlock(solid(SoundType.WOOL, MapColor.SNOW, 0.4F).noCollission(), VigilShapes.HANGING));

    public static void init(IEventBus modBus) { BLOCKS.register(modBus); }

    /** 여러 칸 소품을 원점(부품 0 자리)부터 통째로 놓음 — 자리가 막혔으면 false (아무것도 안 놓음) */
    public static boolean place(Level l, BlockPos origin, Direction face, MultiPropBlock b) {
        for (int idx : b.valid) {
            BlockState o = l.getBlockState(b.posOf(origin, face, idx));
            if (!o.canBeReplaced()) return false;
        }
        BlockState base = b.defaultBlockState().setValue(MultiPropBlock.FACING, face);
        for (int idx : b.valid) l.setBlock(b.posOf(origin, face, idx), base.setValue(b.part(), idx), 3);
        return true;
    }
    /** 한 칸 소품 */
    public static boolean place(Level l, BlockPos at, Direction face, PropBlock b) {
        if (!l.getBlockState(at).canBeReplaced()) return false;
        return l.setBlock(at, b.defaultBlockState().setValue(PropBlock.FACING, face), 3);
    }
}
