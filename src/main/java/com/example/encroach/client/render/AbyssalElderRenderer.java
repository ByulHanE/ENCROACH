package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.model.AbyssalElderModel;
import com.example.encroach.entity.infected.AbyssalElderEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * 심연의 장로 렌더러: 모델(AbyssalElderModel) + 1/2페이즈 텍스처 교체 + 빛나는 부분(_eyes) 레이어, 크기 1.6배.
 *  textures/entity/abyssal_elder.png      (1페이즈: 병든 연두 포자빛)
 *  textures/entity/abyssal_elder_p2.png   (2페이즈: 핏빛)
 */
public class AbyssalElderRenderer extends MobRenderer<AbyssalElderEntity, AbyssalElderModel> {
    private static final ResourceLocation P1 = EncroachMod.id("textures/entity/abyssal_elder.png");
    private static final ResourceLocation P2 = EncroachMod.id("textures/entity/abyssal_elder_p2.png");
    private static final ResourceLocation P1_GLOW = EncroachMod.id("textures/entity/abyssal_elder_eyes.png");
    private static final ResourceLocation P2_GLOW = EncroachMod.id("textures/entity/abyssal_elder_p2_eyes.png");

    public AbyssalElderRenderer(EntityRendererProvider.Context ctx, AbyssalElderModel model) {
        super(ctx, model, 1.6F);
        this.addLayer(new Glow(this));
    }

    @Override public ResourceLocation getTextureLocation(AbyssalElderEntity e) { return e.phase() == 2 ? P2 : P1; }

    @Override
    protected void scale(AbyssalElderEntity e, PoseStack ps, float pt) {
        ps.scale(AbyssalElderEntity.SCALE, AbyssalElderEntity.SCALE, AbyssalElderEntity.SCALE);
    }

    /** 빛나는 부분: 페이즈에 맞는 _eyes 텍스처를 어둠 속에서도 밝게 */
    private static class Glow extends RenderLayer<AbyssalElderEntity, AbyssalElderModel> {
        Glow(RenderLayerParent<AbyssalElderEntity, AbyssalElderModel> p) { super(p); }
        @Override
        public void render(PoseStack ps, MultiBufferSource buf, int light, AbyssalElderEntity e, float limb, float limbAmt, float pt, float age, float yaw, float pitch) {
            VertexConsumer vc = buf.getBuffer(RenderType.eyes(e.phase() == 2 ? P2_GLOW : P1_GLOW));
            this.getParentModel().renderToBuffer(ps, vc, 0xF00000, OverlayTexture.NO_OVERLAY);
        }
    }
}
