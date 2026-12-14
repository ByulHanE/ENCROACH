package com.example.encroach.client.npc;

import com.example.encroach.entity.ModEntities;
import com.example.encroach.entity.npc.PmcAction;
import com.example.encroach.entity.npc.PmcEntity;
import com.example.encroach.entity.npc.VidaCorpseEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/**
 * 비다 시체 (12/13 사용자): 클라이언트에만 있는 비다 모형을 쓰러짐 동작(GANG_VIDA_FALL) 22틱째 — 앞으로 완전히 엎어진 마지막 자세 — 로 멈춰 그림.
 * 살아 있을 때와 같은 PmcRenderer 를 그대로 쓰므로 스킨 · 헬멧 B · 손에 쥔 RPK-16 이 쓰러질 때 모습과 똑같음.
 */
public class VidaCorpseRenderer extends EntityRenderer<VidaCorpseEntity> {
    static final int POSE_T = 22;                                                  // 쓰러짐 26틱 중 끝 섞기(마지막 4틱) 바로 전 = 다 엎어진 자세

    public VidaCorpseRenderer(EntityRendererProvider.Context c) { super(c); this.shadowRadius = 0.0F; }

    @Override
    public void render(VidaCorpseEntity e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
        PmcEntity d = dummy(e);
        if (d == null) return;
        ItemStack g = e.gun();
        if (!ItemStack.isSameItemSameComponents(d.getMainHandItem(), g)) d.setItemSlot(EquipmentSlot.MAINHAND, g.copy());
        if (d.action() != PmcAction.GANG_VIDA_FALL) d.testAction(PmcAction.GANG_VIDA_FALL);   // 클라 모형: 동작이 바뀐 틱 = 지금
        d.tickCount = d.actionStartTick() + POSE_T;                                // 동작 시간을 22틱에 고정
        d.setYRot(0); d.yRotO = 0; d.yBodyRot = 0; d.yBodyRotO = 0; d.yHeadRot = 0; d.yHeadRotO = 0;
        d.setXRot(0); d.xRotO = 0; d.hurtTime = 0; d.deathTime = 0;
        d.setPos(e.getX(), e.getY(), e.getZ()); d.xo = e.getX(); d.yo = e.getY(); d.zo = e.getZ();
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-e.getYRot()));                      // 쓰러진 방향 그대로
        try {
            var r = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(d);
            r.render(d, 0.0F, 0.0F, pose, buf, light);
        } catch (Throwable ignored) {}
        pose.popPose();
        super.render(e, yaw, pt, pose, buf, light);
    }

    private static PmcEntity dummy(VidaCorpseEntity e) {
        if (e.clientDummy == null || e.clientDummy.level() != e.level()) {
            try { e.clientDummy = ModEntities.BOSS_VIDA.get().create(e.level()); } catch (Throwable t) { e.clientDummy = null; }
        }
        return e.clientDummy;
    }

    @Override protected boolean shouldShowName(VidaCorpseEntity e) { return false; }
    @Override public ResourceLocation getTextureLocation(VidaCorpseEntity e) { return com.example.encroach.EncroachMod.id("textures/entity/boss/boss_vida_0.png"); }
}
