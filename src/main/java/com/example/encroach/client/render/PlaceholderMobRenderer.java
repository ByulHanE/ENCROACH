package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/**
 * [자리만] 모델 · 그림이 아직 없는 몹의 임시 렌더러 — 히트박스 크기 그대로인 큐브 하나 + 빈(단색) 텍스처.
 * 대상: 감염 양 · 소 · 돼지 · 닭 (2-4 H). 정식 모델이 오면 이 렌더러를 그 몹 렌더러로 바꾼다.
 */
public class PlaceholderMobRenderer<T extends Mob> extends MobRenderer<T, PlaceholderMobRenderer.Cube<T>> {
    static final ResourceLocation TEX = EncroachMod.id("textures/entity/placeholder_mob.png");

    public PlaceholderMobRenderer(EntityRendererProvider.Context ctx) { super(ctx, new Cube<>(), 0.4F); }

    @Override public ResourceLocation getTextureLocation(T e) { return TEX; }

    @Override
    protected void scale(T e, PoseStack ps, float pt) { ps.scale(e.getBbWidth(), e.getBbHeight(), e.getBbWidth()); }

    public static class Cube<T extends Mob> extends EntityModel<T> {
        private final ModelPart body;
        public Cube() {
            MeshDefinition mesh = new MeshDefinition();
            mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-8, 8, -8, 16, 16, 16), PartPose.ZERO);
            this.body = LayerDefinition.create(mesh, 64, 32).bakeRoot().getChild("body");
        }
        @Override public void setupAnim(T e, float limb, float limbAmt, float age, float yaw, float pitch) {}
        @Override public void renderToBuffer(PoseStack ps, com.mojang.blaze3d.vertex.VertexConsumer vc, int light, int overlay, int color) { body.render(ps, vc, light, overlay, color); }
    }
}
