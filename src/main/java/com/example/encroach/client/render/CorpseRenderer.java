package com.example.encroach.client.render;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.EncroachClient;
import com.example.encroach.client.model.CorpseBonesModel;
import com.example.encroach.client.model.CorpseCocoonModel;
import com.example.encroach.entity.infected.CorpseEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

/**
 * 시체 오브젝트 렌더러
 *  - 썩기 전: 원래 몹 모습 그대로 옆으로 쓰러져 누워 있음 (게임의 그 몹 모델을 그대로 빌려 그림)
 *  - 재탄생 중: 시체가 경련하며 살짝 오그라들고, 위로 살 고치가 자라나 덮음 → 터질 땐 껍질이 활짝 젖혀짐
 *  - 뼈: 원래 몹 크기에 맞춘 뼈 무더기
 */
public class CorpseRenderer extends EntityRenderer<CorpseEntity> {
    private static final ResourceLocation COCOON_TEX = EncroachMod.id("textures/entity/corpse_cocoon.png");
    private static final ResourceLocation BONES_TEX = EncroachMod.id("textures/entity/corpse_bones.png");
    private final CorpseCocoonModel cocoon;
    private final CorpseBonesModel bones;

    public CorpseRenderer(EntityRendererProvider.Context c) {
        super(c);
        this.cocoon = new CorpseCocoonModel(c.bakeLayer(EncroachClient.CORPSE_COCOON_LAYER));
        this.bones = new CorpseBonesModel(c.bakeLayer(EncroachClient.CORPSE_BONES_LAYER));
        this.shadowRadius = 0.4F;
    }

    @Override
    public void render(CorpseEntity e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
        if (e.isHeld()) return;                                                    // 탐식자 손에 들려 있음 (탐식자 모델이 대신 그림)
        float age = e.tickCount + pt;
        float w = e.srcWidth(), h = e.srcHeight();
        float len = Math.max(w, h);
        float grow = e.getGrow(pt), shake = e.getShake(pt), burst = e.getBurst(pt);

        if (e.isBones()) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(-e.getYRot()));
            float s = Mth.clamp(len / 1.3F, 0.35F, 2.5F);
            pose.scale(-s, -s, s);
            pose.translate(0.0F, -1.501F, 0.0F);
            bones.setupAnim(e, 0, 0, age, 0, 0);
            bones.renderToBuffer(pose, buf.getBuffer(RenderType.entityCutoutNoCull(BONES_TEX)), light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        } else if (burst < 0.5F) {
            renderBody(e, pt, pose, buf, light, age, shake, grow);
        }

        if (grow > 0.01F || burst > 0.01F) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(-e.getYRot()));
            float s = Mth.clamp(Math.max(len, 0.8F) / 0.85F, 0.6F, 3.2F);
            float sy = Mth.clamp(Math.min(w, h) * 1.3F, 0.6F, 2.2F);          // 고치 높이: 누운 몸을 덮을 만큼
            pose.scale(-s, -sy, s);
            pose.translate(0.0F, -1.501F, 0.0F);
            cocoon.setupAnim(e, 0, 0, age, 0, 0);
            cocoon.renderToBuffer(pose, buf.getBuffer(RenderType.entityCutoutNoCull(COCOON_TEX)), light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        super.render(e, yaw, pt, pose, buf, light);
    }

    /** 원래 몹을 옆으로 눕혀 그림. 재탄생 중엔 경련(덜덜 떨림 + 가끔 움찔)하고 고치 속으로 오그라듦 */
    private void renderBody(CorpseEntity e, float pt, PoseStack pose, MultiBufferSource buf, int light, float age, float shake, float grow) {
        Entity dummy = dummy(e);
        if (!(dummy instanceof LivingEntity le)) return;
        le.setYRot(0); le.yRotO = 0; le.yBodyRot = 0; le.yBodyRotO = 0; le.yHeadRot = 0; le.yHeadRotO = 0;
        le.setXRot(0); le.xRotO = 0;
        le.hurtTime = 0; le.deathTime = 0;
        le.setPos(e.getX(), e.getY(), e.getZ());
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-e.getYRot()));
        // 경련: 빠른 떨림 + 몇 초마다 크게 움찔
        float jolt = Mth.sin(age * 0.37F) > 0.93F ? 1.0F : 0.0F;
        float tw = shake * (Mth.sin(age * 2.7F) * 4.0F + jolt * 12.0F * Mth.sin(age * 1.3F));
        pose.translate(0.0F, shake * jolt * 0.06F, 0.0F);
        pose.mulPose(Axis.ZP.rotationDegrees(90.0F + tw));                  // 옆으로 쓰러짐
        pose.mulPose(Axis.XP.rotationDegrees(shake * Mth.sin(age * 1.9F) * 5.0F));
        float shrink = 1.0F - grow * 0.2F;
        pose.scale(shrink, shrink, shrink);
        try {
            var r = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(le);
            r.render(le, 0.0F, pt, pose, buf, light);
        } catch (Throwable ignored) {}                                      // 다른 모드 몹 모델이 안 맞으면 그냥 안 그림
        pose.popPose();
    }

    private static Entity dummy(CorpseEntity e) {
        EntityType<?> type = e.sourceType();
        String key = EntityType.getKey(type).toString();
        if (e.clientDummy == null || !key.equals(e.clientDummyType)) {
            e.clientDummyType = key;
            try { e.clientDummy = type == EntityType.PLAYER ? null : type.create(e.level()); } catch (Throwable t) { e.clientDummy = null; }
        }
        return e.clientDummy;
    }

    @Override
    public ResourceLocation getTextureLocation(CorpseEntity e) { return COCOON_TEX; }
}
