package com.example.encroach.client.gun;

import com.example.encroach.client.HumanRig;
import com.example.encroach.client.PlayerJoints;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import org.joml.Quaternionf;

/** Projects exactly the same authored HumanRig pose and bat transform used by the third-person player. */
@EventBusSubscriber(modid = "encroach", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class BatFirstPerson {
    private BatFirstPerson() {}

    /** 1인칭 보기: 몸을 카메라 기준으로 들어 올리는 각도(도) · 뒤로 빼는 거리(블록) — 손이 화면 안에 들게 */
    static final float VIEW_PITCH = 20.0F, VIEW_BACK = 6.0F / 16.0F;

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void renderHand(RenderHandEvent event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.getCameraEntity() != player || !mc.options.getCameraType().isFirstPerson()) return;
        String id = MeleeAnim.weaponId(player.getMainHandItem());
        if (!JointMelee.isFullBodyBat(id) || !MeleeBoxes.has(id)) return;
        if (!(mc.getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer renderer)) return;
        PlayerModel<AbstractClientPlayer> model = renderer.getModel();
        if (PlayerJoints.lower(model.rightArm) == null || PlayerJoints.lower(model.leftArm) == null) return;
        // Same player clock as the third-person dispatcher. Outside a shared clip, let the original
        // TaCZ renderer keep its draw, holster, movement and idle behavior.
        float now = player.tickCount + event.getPartialTick();
        HumanRig.Skeleton rig = new HumanRig.Skeleton(player.getSkin().model().id().equals("slim"));
        JointMelee.Frame frame = JointMelee.firstPerson(player, id, rig, now);
        if (frame == null) return;
        event.setCanceled(true);
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        drawShared(event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(), player, model, rig, frame, id);
    }

    private static void drawShared(PoseStack ps, MultiBufferSource buf, int light, LocalPlayer player,
                                   PlayerModel<AbstractClientPlayer> model, HumanRig.Skeleton rig,
                                   JointMelee.Frame frame, String id) {
        ps.pushPose();
        try {
            // HumanRig player-space has X left, Y down and -Z forward. The hand renderer is X right,
            // Y up and -Z forward. Use one view transform for arms AND weapon; no independent IK.
            // 1인칭 손 보이기 (2026-12-21 택기어): 목 바로 뒤 카메라로는 휘두를 때 · 살펴볼 때 손이 화면 아래로 빠져
            // 안 보였음 (방망이 3종 모든 틀 중 손이 화면 안 = 23%). 몸 전체를 카메라 기준 20° 들어 올리고 6px 멀리 → 100%.
            ps.mulPose(Axis.XP.rotationDegrees(VIEW_PITCH));
            ps.translate(0.0F, -0.13F, -0.22F - VIEW_BACK);
            ps.mulPose(Axis.ZP.rotationDegrees(180.0F));
            ps.translate(0.0F, 1.4F / 16.0F, 0.0F);
            ResourceLocation skin = player.getSkin().texture();
            VertexConsumer solid = buf.getBuffer(RenderType.entitySolid(skin));
            VertexConsumer overlay = buf.getBuffer(RenderType.entityTranslucent(skin));
            boolean slim = player.getSkin().model().id().equals("slim");
            arm(ps, rig, model.rightArm, model.rightSleeve, HumanRig.ARM_R, HumanRig.HAND_R,
                    slim ? 0.5F : 1.0F, player.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE), solid, overlay, light);
            arm(ps, rig, model.leftArm, model.leftSleeve, HumanRig.ARM_L, HumanRig.HAND_L,
                    slim ? -0.5F : -1.0F, player.isModelPartShown(PlayerModelPart.LEFT_SLEEVE), solid, overlay, light);
            ps.pushPose();
            try {
                ps.translate(frame.pos.x / 16.0F, frame.pos.y / 16.0F, frame.pos.z / 16.0F);
                ps.mulPose(frame.rot);
                float s = frame.scale / 16.0F;
                ps.scale(s, s, s);
                MeleeBoxes.draw(ps, buf, light, id, "weapon", 0F);
            } finally { ps.popPose(); }
        } finally { ps.popPose(); }
    }

    private static void arm(PoseStack ps, HumanRig.Skeleton rig, ModelPart upper, ModelPart sleeve,
                            int arm, int hand, float dx, boolean showSleeve, VertexConsumer solid,
                            VertexConsumer overlay, int light) {
        ModelPart lower = PlayerJoints.lower(upper), lowerSleeve = PlayerJoints.lower(sleeve);
        pushJoint(ps, rig, arm, dx);
        try {
            drawPart(ps, upper, lower, solid, light);
            if (showSleeve) drawPart(ps, sleeve, lowerSleeve, overlay, light);
        } finally { ps.popPose(); }
        pushJoint(ps, rig, hand, dx);
        try {
            drawPart(ps, lower, null, solid, light);
            if (showSleeve && lowerSleeve != null) drawPart(ps, lowerSleeve, null, overlay, light);
        } finally { ps.popPose(); }
    }

    private static void pushJoint(PoseStack ps, HumanRig.Skeleton rig, int joint, float dx) {
        ps.pushPose();
        float[] xyz = rig.pos(joint), q = HumanRig.toQuat(rig.rotm(joint));
        ps.translate(xyz[0] / 16F, xyz[1] / 16F, xyz[2] / 16F);
        ps.mulPose(new Quaternionf(q[0], q[1], q[2], q[3]));
        // Match HumanRig.frame's vanilla origin correction for classic and slim arms.
        ps.translate(dx / 16F, 0F, 0F);
    }

    private static void drawPart(PoseStack ps, ModelPart part, ModelPart child, VertexConsumer vc, int light) {
        PartPose old = part.storePose();
        float sx = part.xScale, sy = part.yScale, sz = part.zScale;
        boolean hidden = part.skipDraw, visible = part.visible, childVisible = child != null && child.visible;
        try {
            part.setPos(0, 0, 0); part.setRotation(0, 0, 0);
            part.xScale = part.yScale = part.zScale = 1F;
            part.skipDraw = false; part.visible = true;
            if (child != null) child.visible = false;
            part.render(ps, vc, light, OverlayTexture.NO_OVERLAY);
        } finally {
            part.loadPose(old); part.xScale = sx; part.yScale = sy; part.zScale = sz;
            part.skipDraw = hidden; part.visible = visible;
            if (child != null) child.visible = childVisible;
        }
    }
}
