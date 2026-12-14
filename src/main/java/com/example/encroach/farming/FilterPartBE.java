package com.example.encroach.farming;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 정수 필터 연결 자리 칸(물 넣는 곳 · 맑은 물 빼는 곳)에만 있는 빈 블록 엔티티 (12/9 · 64).
 * Create 유체 파이프는 '블록 엔티티가 있는 칸'에만 꺾여 붙고 물을 주고받음 (FluidPropagator.hasFluidCapability) — 그래서 두 자리에 둠. 내용은 없고 능력은 CreateFilter 가 줌.
 */
public class FilterPartBE extends BlockEntity {
    public FilterPartBE(BlockPos p, BlockState s) { super(Farming.FILTER_PART_BE.get(), p, s); }
}
