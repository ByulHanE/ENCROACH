package com.example.encroach.farming;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 정수 필터 연결 자리 칸(물 넣는 곳 · 맑은 물 빼는 곳)에만 있는 빈 블록 엔티티 (12/9 · 64).
 * 큰 정수 필터 구조물의 보조 칸 블록 엔티티 — 내용은 없음.
 */
public class FilterPartBE extends BlockEntity {
    public FilterPartBE(BlockPos p, BlockState s) { super(Farming.FILTER_PART_BE.get(), p, s); }
}
