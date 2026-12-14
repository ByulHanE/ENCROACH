package com.example.encroach.mixin.create;

import com.simibubi.create.content.fluids.OpenEndedPipe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Create 열린 파이프 끝 ↔ 유한한 물 (12/10 · 71).
 *  빨아들이기: Create 는 '원천(가득 찬 칸)'만 빨고, 빤 자리에 '떨어지는 물(양 8)'을 남겨서 유한한 물에선 물이 줄지 않고(무한), 얕은 물은 못 빨았음
 *              → 그 칸에 있는 양만큼(1칸 = 125 mB) 빨고 칸을 비움 (water.FiniteWater.pipeDrain).
 *  내보내기: 같은 물이 얕게 고여 있는 칸에 원천을 덮어써서 그 물이 사라지던 것 → 그 칸이 빌 때까지 기다림.
 */
@Mixin(value = OpenEndedPipe.class, remap = false)
public abstract class OpenEndedPipeMixin {
    @Shadow private Level world;
    @Shadow private BlockPos outputPos;

    @Inject(method = "removeFluidFromSpace", at = @At("HEAD"), cancellable = true)
    private void encroach$finiteDrain(boolean simulate, CallbackInfoReturnable<FluidStack> cir) {
        FluidStack r = com.example.encroach.water.FiniteWater.pipeDrain(world, outputPos, simulate);
        if (r != null) cir.setReturnValue(r);
    }

    @Inject(method = "provideFluidToSpace", at = @At("HEAD"), cancellable = true)
    private void encroach$finiteFill(FluidStack stack, boolean simulate, CallbackInfoReturnable<Boolean> cir) {
        if (com.example.encroach.water.FiniteWater.pipeBlocked(world, outputPos, stack)) cir.setReturnValue(false);
    }
}
