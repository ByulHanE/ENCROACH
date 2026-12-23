package com.example.encroach.mixin;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 바닐라는 최대 체력 속성을 1024 에서 잘라 버림. 보스(심연의 장로 1500)를 위해 최대 체력만 상한을 4096 으로 올림.
 * 다른 속성은 건드리지 않음.
 */
@Mixin(RangedAttribute.class)
public abstract class MaxHealthCapMixin {
    @Inject(method = "sanitizeValue", at = @At("HEAD"), cancellable = true, require = 0)
    private void encroach$raiseMaxHealthCap(double value, CallbackInfoReturnable<Double> cir) {
        if ("attribute.name.generic.max_health".equals(((Attribute) (Object) this).getDescriptionId())) {
            cir.setReturnValue(Double.isNaN(value) ? 1.0 : Mth.clamp(value, 1.0, 4096.0));
        }
    }
}
