package com.example.encroach.mixin;

import com.example.encroach.cosmetic.Cosmetics;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 치장 (12/7): 머리 치장을 쓰면 투구, 의상을 입으면 가슴 · 다리 · 발 갑옷을 그리지 않음 (겉모습만, 방어력 그대로) */
@Mixin(HumanoidArmorLayer.class)
public abstract class ArmorHideMixin {
    @Inject(method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;FFFFFF)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void encroach$hideUnderCosmetic(PoseStack ps, MultiBufferSource buf, LivingEntity e, EquipmentSlot slot, int light, HumanoidModel<?> model,
                                           float a, float b, float c, float d, float f, float g, CallbackInfo ci) {
        if (encroach$hidden(e, slot)) ci.cancel();
    }
    @Inject(method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void encroach$hideUnderCosmetic2(PoseStack ps, MultiBufferSource buf, LivingEntity e, EquipmentSlot slot, int light, HumanoidModel<?> model, CallbackInfo ci) {
        if (encroach$hidden(e, slot)) ci.cancel();
    }
    private static boolean encroach$hidden(LivingEntity e, EquipmentSlot slot) {
        if (!(e instanceof Player p)) return false;
        if (slot == EquipmentSlot.HEAD)
            return Cosmetics.wears(p, Cosmetics.Slot.HEAD) || com.example.encroach.client.CosmeticClient.covered(p, Cosmetics.Slot.HEAD);
        return Cosmetics.wears(p, Cosmetics.Slot.OUTFIT);
    }
}
