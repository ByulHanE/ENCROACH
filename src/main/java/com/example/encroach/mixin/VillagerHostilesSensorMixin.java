package com.example.encroach.mixin;

import com.example.encroach.core.ModTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.sensing.VillagerHostilesSensor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 주민의 '위험한 몹' 감지에 우리 감염체(encroach:infected 태그)를 추가.
 * 바닐라는 좀비 등 정해진 목록만 보고 도망가므로, 감염체가 10칸 안에 보이면 똑같이 비명 지르며 도망가게 함.
 */
@Mixin(VillagerHostilesSensor.class)
public abstract class VillagerHostilesSensorMixin {
    private static final double ENCROACH_FLEE_DISTANCE = 10.0;

    @Inject(method = "isMatchingEntity", at = @At("HEAD"), cancellable = true, require = 0)
    private void encroach$fleeInfected(LivingEntity villager, LivingEntity target, CallbackInfoReturnable<Boolean> cir) {
        if (target.getType().is(ModTags.INFECTED)) {
            cir.setReturnValue(target.distanceToSqr(villager) <= ENCROACH_FLEE_DISTANCE * ENCROACH_FLEE_DISTANCE);
        }
    }
}
