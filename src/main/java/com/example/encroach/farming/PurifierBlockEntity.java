package com.example.encroach.farming;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** 정수 필터 위치를 Farming 의 목록에 올렸다 내림 (월드를 다시 열어도 작물이 근처 정수 필터를 찾게) */
public class PurifierBlockEntity extends BlockEntity {
    public PurifierBlockEntity(BlockPos p, BlockState s) { super(Farming.PURIFIER_BE.get(), p, s); }
    @Override public void onLoad() { super.onLoad(); if (level != null && !level.isClientSide) { Farming.add(level, worldPosition); level.scheduleTick(worldPosition, getBlockState().getBlock(), 5); } }   // 5틱 뒤 구조물 확인 (PurifierBlock.tick)
    @Override public void setRemoved() { super.setRemoved(); if (level != null && !level.isClientSide) Farming.remove(level, worldPosition); }
    @Override public void onChunkUnloaded() { super.onChunkUnloaded(); if (level != null && !level.isClientSide) Farming.remove(level, worldPosition); }
}
