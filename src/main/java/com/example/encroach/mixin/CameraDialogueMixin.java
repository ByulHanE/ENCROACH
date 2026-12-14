package com.example.encroach.mixin;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 캐러밴 상인 대화 (12/10 · 77): 카메라 위치 · 방향을 대화 카메라(DialogueCamera)로 덮어씀 — 바닐라 계산(3인칭) 뒤에 */
@Mixin(Camera.class)
public abstract class CameraDialogueMixin {
    @Shadow protected abstract void setPosition(double x, double y, double z);
    @Shadow protected abstract void setRotation(float yRot, float xRot);

    @Inject(method = "setup", at = @At("TAIL"), require = 0)
    private void encroach$dialogue(BlockGetter level, Entity e, boolean detached, boolean mirrored, float pt, CallbackInfo ci) {
        double[] p = com.example.encroach.caravan.dialogue.client.DialogueCamera.apply(pt);
        if (p == null) return;
        this.setRotation((float) p[3], (float) p[4]);
        this.setPosition(p[0], p[1], p[2]);
    }
}
