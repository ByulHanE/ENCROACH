package com.example.encroach.mixin;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 플레이어 모델: 팔 · 소매 · 다리 · 바지를 위 · 아래 마디로 나눔 (팔꿈치 · 무릎 관절, client.PlayerJoints) */
@Mixin(PlayerModel.class)
public abstract class PlayerModelMeshMixin {
    @Inject(method = "createMesh", at = @At("RETURN"), require = 0)
    private static void encroach$jointedLimbs(CubeDeformation g, boolean slim, CallbackInfoReturnable<MeshDefinition> cir) {
        com.example.encroach.client.PlayerJoints.split(cir.getReturnValue(), g, slim);
    }

    /** 손에 든 아이템을 아래팔 끝으로 */
    @Inject(method = "translateToHand", at = @At("TAIL"), require = 0)
    private void encroach$toLowerArm(net.minecraft.world.entity.HumanoidArm side, com.mojang.blaze3d.vertex.PoseStack pose, org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        com.example.encroach.client.PlayerJoints.toHand((PlayerModel<?>) (Object) this, side, pose);
    }
}
