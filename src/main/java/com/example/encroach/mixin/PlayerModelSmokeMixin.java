package com.example.encroach.mixin;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 자세 계산이 끝난 뒤: 팔꿈치 · 무릎 관절(PlayerJoints) → 파쿠르 자세(ParkourClient) → 담배 3인칭 팔(SmokeClient.poseThird — 피우는 중일 때만) → EF 관절 회전 중심(PlayerJoints.finish) */
@Mixin(value = PlayerModel.class, priority = 1500)   // TaCZ PlayerModelMixin(같은 setupAnim TAIL, 기본 우선순위 1000)보다 뒤에 돌아야 우리 자세가 덮어쓰이지 않음 (요구 #246)
public abstract class PlayerModelSmokeMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"), require = 0)
    private void encroach$smokeArms(LivingEntity e, float limb, float limbAmt, float age, float yaw, float pitch, CallbackInfo ci) {
        com.example.encroach.client.PlayerJoints.apply((PlayerModel<?>) (Object) this, e, limb, limbAmt, age);   // 팔꿈치 · 무릎 (3인칭)
        if (com.example.encroach.client.PlayerJoints.active())
            com.example.encroach.client.ParkourClient.pose((PlayerModel<?>) (Object) this, e, age);            // 파쿠르 자세 (요구 #237, 3인칭만)
        com.example.encroach.client.SmokeClient.poseThird((PlayerModel<?>) (Object) this, e, age);
        com.encroach.tacgear.client.VisorHands.poseThird((PlayerModel<?>) (Object) this, e);   // 바이저 올림·내림 3인칭 팔 (TacGear)
        com.example.encroach.client.PlayerJoints.finish((PlayerModel<?>) (Object) this, e, age, yaw, pitch);   // EF 관절 계층 + 3인칭 총기 동작 (요구 #243 · #244)
    }
}
