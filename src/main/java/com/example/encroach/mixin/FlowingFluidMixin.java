package com.example.encroach.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 유한한 물 (12/10 · 70): 물 · 정수된 물의 바닐라 퍼짐(무한 원천 포함)을 water.FiniteWater 규칙으로 바꿈. 용암 등 다른 액체는 그대로 */
@Mixin(FlowingFluid.class)
public abstract class FlowingFluidMixin {
    @Inject(method = "tick(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/material/FluidState;)V", at = @At("HEAD"), cancellable = true)
    private void encroach$finiteWater(Level level, BlockPos pos, FluidState state, CallbackInfo ci) {
        if (com.example.encroach.water.FiniteWater.tick((FlowingFluid) (Object) this, level, pos, state)) ci.cancel();
    }
}
