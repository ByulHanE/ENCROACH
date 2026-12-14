package com.example.encroach.client.npc;

import com.example.encroach.EncroachMod;
import com.example.encroach.entity.npc.PmcEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

/**
 * 갱단 '잿빛 이빨' 덧붙는 모델 (12/11 모델 단계) — 두건 매듭(색 3가지) · 사제 깡통 방독면 · 우두머리 목 방독면 + 왼어깨 타이어 · 타이어 팔꿈치 · 무릎 · 어깨 보호대.
 * 상자 목록 · UV · 스킨 표는 tools/mobdocs/gangs/ash_teeth_model.py 가 만듦(3면도를 그대로 옮김) — 손으로 고치지 말고 스크립트를 고칠 것.
 * 어떤 상자를 그릴지는 GEAR(엔티티 → 비트)가 정함: 갱단 엔티티 단계에서 연결 (그전엔 0 = 아무것도 안 그림).
 * 비트 = 스킨 표(FACE: 얼굴 · 우두머리) | 사람마다 무작위(팔꿈치 · 무릎 · 어깨).
 */
public class GangGearLayer extends RenderLayer<PmcEntity, PmcRenderer.PmcModel> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(EncroachMod.id("gang_gear"), "main");
    public static final ResourceLocation TEX = EncroachMod.id("textures/entity/gang/ash_teeth/gear.png");
    /** 스킨 · 비트 표는 공통 클래스 entity.npc.GangLook (서버도 씀) */
    public static ResourceLocation skin(String role, int n) { return EncroachMod.id("textures/entity/gang/ash_teeth/" + role + "_" + n + ".png"); }
    /** 엔티티 → 그릴 상자 비트 */
    public static java.util.function.ToIntFunction<PmcEntity> GEAR = PmcEntity::gangGear;

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartDefinition head = r.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild("knot_ash_tail1", CubeListBuilder.create().texOffs(10, 17).addBox(-1.2F, -1.9F, 3.95F, 1, 3, 1), PartPose.ZERO);   // knot_ash
        head.addOrReplaceChild("knot_ash_tail2", CubeListBuilder.create().texOffs(22, 17).addBox(0.3F, -1.7F, 3.95F, 1, 2, 1), PartPose.ZERO);   // knot_ash
        head.addOrReplaceChild("knot_ash_knot", CubeListBuilder.create().texOffs(44, 17).addBox(-1F, -3F, 3.9F, 2, 1, 1), PartPose.ZERO);   // knot_ash
        head.addOrReplaceChild("knot_char_tail1", CubeListBuilder.create().texOffs(14, 17).addBox(-1.2F, -1.9F, 3.95F, 1, 3, 1), PartPose.ZERO);   // knot_char
        head.addOrReplaceChild("knot_char_tail2", CubeListBuilder.create().texOffs(26, 17).addBox(0.3F, -1.7F, 3.95F, 1, 2, 1), PartPose.ZERO);   // knot_char
        head.addOrReplaceChild("knot_char_knot", CubeListBuilder.create().texOffs(50, 17).addBox(-1F, -3F, 3.9F, 2, 1, 1), PartPose.ZERO);   // knot_char
        head.addOrReplaceChild("knot_mus_tail1", CubeListBuilder.create().texOffs(18, 17).addBox(-1.2F, -1.9F, 3.95F, 1, 3, 1), PartPose.ZERO);   // knot_mus
        head.addOrReplaceChild("knot_mus_tail2", CubeListBuilder.create().texOffs(30, 17).addBox(0.3F, -1.7F, 3.95F, 1, 2, 1), PartPose.ZERO);   // knot_mus
        head.addOrReplaceChild("knot_mus_knot", CubeListBuilder.create().texOffs(56, 17).addBox(-1F, -3F, 3.9F, 2, 1, 1), PartPose.ZERO);   // knot_mus
        head.addOrReplaceChild("can", CubeListBuilder.create().texOffs(16, 9).addBox(-1.5F, -2.9F, -6.5F, 3, 3, 2), PartPose.ZERO);   // canmask
        head.addOrReplaceChild("can_rim", CubeListBuilder.create().texOffs(0, 17).addBox(-2F, -2.9F, -4.9F, 4, 3, 1), PartPose.ZERO);   // canmask
        head.addOrReplaceChild("can_tape", CubeListBuilder.create().texOffs(34, 17).addBox(-1.5F, -1.9F, -6.15F, 3, 1, 2), PartPose.ZERO);   // canmask
        PartDefinition body = r.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        body.addOrReplaceChild("neck_rubber", CubeListBuilder.create().texOffs(0, 21).addBox(-2.5F, 0.1F, -3.05F, 5, 1, 1), PartPose.ZERO);   // leader
        body.addOrReplaceChild("neck_can", CubeListBuilder.create().texOffs(26, 9).addBox(-1.5F, 0.4F, -4.45F, 3, 3, 2), PartPose.ZERO);   // leader
        PartDefinition rarm = r.addOrReplaceChild("rarm", CubeListBuilder.create(), PartPose.ZERO);
        rarm.addOrReplaceChild("elbow_r", CubeListBuilder.create().texOffs(44, 0).addBox(-3.55F, 2.2F, -2.5F, 3, 3, 5), PartPose.ZERO);   // elbow_r
        rarm.addOrReplaceChild("shoulder_r", CubeListBuilder.create().texOffs(22, 0).addBox(-3.7F, -2.8F, -3F, 5, 3, 6), PartPose.ZERO);   // shoulder_r
        PartDefinition larm = r.addOrReplaceChild("larm", CubeListBuilder.create(), PartPose.ZERO);
        larm.addOrReplaceChild("pauldron_l", CubeListBuilder.create().texOffs(0, 0).addBox(-1.3F, -2.8F, -3F, 5, 3, 6), PartPose.ZERO);   // leader
        larm.addOrReplaceChild("elbow_l", CubeListBuilder.create().texOffs(0, 9).addBox(0.55F, 2.2F, -2.5F, 3, 3, 5), PartPose.ZERO);   // elbow_l
        PartDefinition rleg = r.addOrReplaceChild("rleg", CubeListBuilder.create(), PartPose.ZERO);
        rleg.addOrReplaceChild("knee_r", CubeListBuilder.create().texOffs(36, 9).addBox(-2.7F, -1.2F, -2.75F, 5, 3, 1), PartPose.ZERO);   // knee_r
        PartDefinition lleg = r.addOrReplaceChild("lleg", CubeListBuilder.create(), PartPose.ZERO);
        lleg.addOrReplaceChild("knee_l", CubeListBuilder.create().texOffs(48, 9).addBox(-2.3F, -1.2F, -2.75F, 5, 3, 1), PartPose.ZERO);   // knee_l
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static final String[][] GROUP = {
            {"head", "knot_ash_tail1", "1"},
            {"head", "knot_ash_tail2", "1"},
            {"head", "knot_ash_knot", "1"},
            {"head", "knot_char_tail1", "2"},
            {"head", "knot_char_tail2", "2"},
            {"head", "knot_char_knot", "2"},
            {"head", "knot_mus_tail1", "4"},
            {"head", "knot_mus_tail2", "4"},
            {"head", "knot_mus_knot", "4"},
            {"head", "can", "8"},
            {"head", "can_rim", "8"},
            {"head", "can_tape", "8"},
            {"body", "neck_rubber", "16"},
            {"body", "neck_can", "16"},
            {"rarm", "elbow_r", "32"},
            {"rarm", "shoulder_r", "512"},
            {"larm", "pauldron_l", "16"},
            {"larm", "elbow_l", "64"},
            {"rleg", "knee_r", "128"},
            {"lleg", "knee_l", "256"}};
    private final ModelPart head, body, rarm, larm, rleg, lleg;
    private final ModelPart[] parts = new ModelPart[GROUP.length];
    private final int[] bits = new int[GROUP.length];
    public GangGearLayer(RenderLayerParent<PmcEntity, PmcRenderer.PmcModel> p, EntityModelSet set) {
        super(p);
        ModelPart root = set.bakeLayer(LAYER);
        head = root.getChild("head"); body = root.getChild("body"); rarm = root.getChild("rarm"); larm = root.getChild("larm"); rleg = root.getChild("rleg"); lleg = root.getChild("lleg");
        for (int i = 0; i < GROUP.length; i++) { parts[i] = root.getChild(GROUP[i][0]).getChild(GROUP[i][1]); bits[i] = Integer.parseInt(GROUP[i][2]); }
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buf, int light, PmcEntity e, float ls, float la, float pt, float age, float hy, float hp) {
        if (e.isInvisible()) return;
        int g = GEAR.applyAsInt(e);
        if (g == 0) return;
        for (int i = 0; i < parts.length; i++) parts[i].visible = (g & bits[i]) != 0;
        PmcRenderer.PmcModel m = this.getParentModel();
        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(TEX));
        int ov = LivingEntityRenderer.getOverlayCoords(e, 0.0F);
        draw(pose, vc, light, ov, head, m.head, null);
        draw(pose, vc, light, ov, body, m.body, null);
        draw(pose, vc, light, ov, rarm, m.rightArm, null);
        draw(pose, vc, light, ov, larm, m.leftArm, null);
        draw(pose, vc, light, ov, rleg, m.rightLeg, m.rLegLo);
        draw(pose, vc, light, ov, lleg, m.leftLeg, m.lLegLo);
    }
    private static void draw(PoseStack pose, VertexConsumer vc, int light, int ov, ModelPart mine, ModelPart bone, ModelPart lower) {
        if (!bone.visible) return;
        pose.pushPose();
        bone.translateAndRotate(pose);
        if (lower != null) lower.translateAndRotate(pose);
        mine.render(pose, vc, light, ov);
        pose.popPose();
    }
}
