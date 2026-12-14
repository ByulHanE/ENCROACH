package com.example.encroach.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 유한한 물 (12/10 · 73): 바닐라는 옆이 바뀌어도 '원천'이 끼어 있을 때만 물 틱을 예약함 → 얕은 물(1~7)은 아래가 비어도 안 깨어나 공중에 멈춰 있었음.
 *  물 · 정수된 물이면 옆 모양이 바뀔 때마다 틱 예약 (water.FiniteWater 가 흘러내림을 처리).
 */
@Mixin(LiquidBlock.class)
public abstract class LiquidBlockMixin {
    @Inject(method = "updateShape", at = @At("HEAD"))
    private void encroach$wakeFinite(BlockState state, Direction dir, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos, CallbackInfoReturnable<BlockState> cir) {
        com.example.encroach.water.FiniteWater.onShape(state, level, pos);
    }
}
