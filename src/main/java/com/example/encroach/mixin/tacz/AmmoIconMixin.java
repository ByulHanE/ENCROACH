package com.example.encroach.mixin.tacz;

import com.example.encroach.compat.AmmoIcons;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.client.renderer.item.AmmoItemRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** TaCZ 탄 GUI 그림 → 잠식 탄 그림 (12/7 · 7차). 6 구경만, 인벤토리 · 원형 창 같은 GUI 칸에서만. */
@Mixin(value = AmmoItemRenderer.class, remap = false)
public abstract class AmmoIconMixin {
    @Inject(method = "renderByItem", at = @At("HEAD"), cancellable = true, require = 0)
    private void encroach$gradeIcon(ItemStack stack, ItemDisplayContext ctx, PoseStack pose, MultiBufferSource buf, int light, int overlay, CallbackInfo ci) {
        if (ctx != ItemDisplayContext.GUI) return;
        var m = AmmoIcons.model(stack);
        if (m == null) return;
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);                                   // ItemRenderer 가 이미 −0.5 옮겨 둔 것을 되돌림 (render 가 다시 옮김)
        Minecraft.getInstance().getItemRenderer().render(stack, ItemDisplayContext.GUI, false, pose, buf, light, overlay, m);
        pose.popPose();
        ci.cancel();
    }
}
