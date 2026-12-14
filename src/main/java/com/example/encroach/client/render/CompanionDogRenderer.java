package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.model.CompanionDogModel;
import com.example.encroach.entity.pet.CompanionDogEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** 반려견: 견종별 텍스처 (같은 UV) · 크기 (×1.0 · ×1.0 · ×1.05 · ×1.1 · ×0.85). 귀 모양 · 꼬리 · 목줄은 모델이 처리 */
public class CompanionDogRenderer extends MobRenderer<CompanionDogEntity, CompanionDogModel<CompanionDogEntity>> {
    private static final ResourceLocation[] TEX = new ResourceLocation[CompanionDogEntity.BREEDS.length];
    static { for (int i = 0; i < TEX.length; i++) TEX[i] = EncroachMod.id("textures/entity/companion_dog_" + CompanionDogEntity.BREEDS[i] + ".png"); }

    public CompanionDogRenderer(EntityRendererProvider.Context c) { super(c, new CompanionDogModel<>(c.bakeLayer(CompanionDogModel.LAYER_LOCATION)), 0.45F); }
    @Override public ResourceLocation getTextureLocation(CompanionDogEntity e) { return TEX[e.breedIndex()]; }
    @Override protected void scale(CompanionDogEntity e, PoseStack ps, float pt) { float s = CompanionDogEntity.SIZE[e.breedIndex()]; ps.scale(s, s, s); }
}
