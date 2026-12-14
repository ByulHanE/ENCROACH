package com.example.encroach.mixin.create;

import com.simibubi.create.content.fluids.transfer.FluidDrainingBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Create 호스 도르래 ↔ 유한한 물 (12/10 · 73): 도르래는 물을 지울 때 이웃에 알리지 않음(setBlock 플래그 18) → 옆 · 위 물이 안 깨어나 공중에 고정돼 있었음.
 *  지운 뒤 그 칸 둘레 물을 깨움 (water.FiniteWater.wake).
 */
@Mixin(value = FluidDrainingBehaviour.class, remap = false)
public abstract class FluidDrainingBehaviourMixin {
    @Redirect(method = "pullNext", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private boolean encroach$wakeAfterDrain(Level level, BlockPos pos, BlockState state, int flags) {
        boolean r = level.setBlock(pos, state, flags);
        com.example.encroach.water.FiniteWater.wake(level, pos);
        return r;
    }
}
