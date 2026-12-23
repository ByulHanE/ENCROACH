package com.example.encroach.mixin.tacz;

import com.tacz.guns.entity.EntityKineticBullet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** TaCZ 탄 속도 · 공기 저항 바꾸기 (탄종 탄도, 12/7 · 11차) */
@Mixin(value = EntityKineticBullet.class, remap = false)
public interface KineticBulletAccess {
    @Accessor("friction") float encroach$getFriction();
    @Accessor("friction") void encroach$setFriction(float v);
    @Accessor("speed") float encroach$getSpeed();
    @Accessor("speed") void encroach$setSpeed(float v);
}
