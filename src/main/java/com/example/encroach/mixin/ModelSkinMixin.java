package com.example.encroach.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.AgeableListModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 사람 모델 몸 그리기: Epic Fight 식 살 메시(관절에서 휘어짐)로 바꿔 그림 (요구 #248, client.SkinnedBody) — 상자 부위 대신 */
@Mixin(AgeableListModel.class)
public abstract class ModelSkinMixin {
    @Inject(method = "renderToBuffer", at = @At("HEAD"), cancellable = true, require = 0)
    private void encroach$skinned(PoseStack pose, VertexConsumer vc, int light, int overlay, int color, CallbackInfo ci) {
        if (com.example.encroach.client.SkinnedBody.draw(this, pose, vc, light, overlay, color)) ci.cancel();
    }
}
