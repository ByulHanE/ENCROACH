package com.example.encroach.client.model;

import com.example.encroach.entity.infected.HeadCrawlerEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * 감염 인간 변종 headcrawler 모델 (텍스처 64x64).
 * Blockbench 에서 "Java Entity (Mojang mappings)"로 내보낸 코드의 createBodyLayer() 로
 * 교체할 수 있습니다. 부위 이름을 똑같이 맞추면 아래 애니메이션(setupAnim)도 그대로 작동합니다.
 */
public class HeadCrawlerModel extends EntityModel<HeadCrawlerEntity> {
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart lowerTeeth;
    private final ModelPart throat;
    private final ModelPart mouthTentacleA1;
    private final ModelPart mouthTentacleA2;
    private final ModelPart mouthTentacleA3;
    private final ModelPart mouthTentacleA4;
    private final ModelPart mouthTentacleA5;
    private final ModelPart mouthTentacleA6;
    private final ModelPart mouthTentacleA7;
    private final ModelPart mouthTentacleB1;
    private final ModelPart mouthTentacleB2;
    private final ModelPart mouthTentacleB3;
    private final ModelPart mouthTentacleB4;
    private final ModelPart mouthTentacleB5;
    private final ModelPart mouthTentacleB6;
    private final ModelPart mouthTentacleB7;
    private final ModelPart mouthTentacleC1;
    private final ModelPart mouthTentacleC2;
    private final ModelPart mouthTentacleC3;
    private final ModelPart mouthTentacleC4;
    private final ModelPart mouthTentacleC5;
    private final ModelPart mouthTentacleC6;
    private final ModelPart mouthTentacleC7;
    private final ModelPart fleshStrings;
    private final ModelPart cranium;
    private final ModelPart upperTeeth;
    private final ModelPart shroomEye;
    private final ModelPart shroomMouthA;
    private final ModelPart shroomMouthB;
    private final ModelPart faceLump;
    private final ModelPart legR1;
    private final ModelPart legR1Tip;
    private final ModelPart legR2;
    private final ModelPart legR2Tip;
    private final ModelPart legR3;
    private final ModelPart legR3Tip;
    private final ModelPart legL1;
    private final ModelPart legL1Tip;
    private final ModelPart legL2;
    private final ModelPart legL2Tip;
    private final ModelPart legL3;
    private final ModelPart legL3Tip;
    private final ModelPart neckTailA1;
    private final ModelPart neckTailA2;
    private final ModelPart neckTailA3;
    private final ModelPart neckTailA4;
    private final ModelPart neckTailA5;
    private final ModelPart neckTailB1;
    private final ModelPart neckTailB2;
    private final ModelPart neckTailB3;
    private final ModelPart neckTailB4;
    private final ModelPart neckTailB5;

    public HeadCrawlerModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.lowerTeeth = this.head.getChild("lower_teeth");
        this.throat = this.head.getChild("throat");
        this.mouthTentacleA1 = this.head.getChild("mouth_tentacle_a1");
        this.mouthTentacleA2 = this.mouthTentacleA1.getChild("mouth_tentacle_a2");
        this.mouthTentacleA3 = this.mouthTentacleA2.getChild("mouth_tentacle_a3");
        this.mouthTentacleA4 = this.mouthTentacleA3.getChild("mouth_tentacle_a4");
        this.mouthTentacleA5 = this.mouthTentacleA4.getChild("mouth_tentacle_a5");
        this.mouthTentacleA6 = this.mouthTentacleA5.getChild("mouth_tentacle_a6");
        this.mouthTentacleA7 = this.mouthTentacleA6.getChild("mouth_tentacle_a7");
        this.mouthTentacleB1 = this.head.getChild("mouth_tentacle_b1");
        this.mouthTentacleB2 = this.mouthTentacleB1.getChild("mouth_tentacle_b2");
        this.mouthTentacleB3 = this.mouthTentacleB2.getChild("mouth_tentacle_b3");
        this.mouthTentacleB4 = this.mouthTentacleB3.getChild("mouth_tentacle_b4");
        this.mouthTentacleB5 = this.mouthTentacleB4.getChild("mouth_tentacle_b5");
        this.mouthTentacleB6 = this.mouthTentacleB5.getChild("mouth_tentacle_b6");
        this.mouthTentacleB7 = this.mouthTentacleB6.getChild("mouth_tentacle_b7");
        this.mouthTentacleC1 = this.head.getChild("mouth_tentacle_c1");
        this.mouthTentacleC2 = this.mouthTentacleC1.getChild("mouth_tentacle_c2");
        this.mouthTentacleC3 = this.mouthTentacleC2.getChild("mouth_tentacle_c3");
        this.mouthTentacleC4 = this.mouthTentacleC3.getChild("mouth_tentacle_c4");
        this.mouthTentacleC5 = this.mouthTentacleC4.getChild("mouth_tentacle_c5");
        this.mouthTentacleC6 = this.mouthTentacleC5.getChild("mouth_tentacle_c6");
        this.mouthTentacleC7 = this.mouthTentacleC6.getChild("mouth_tentacle_c7");
        this.fleshStrings = this.head.getChild("flesh_strings");
        this.cranium = this.head.getChild("cranium");
        this.upperTeeth = this.cranium.getChild("upper_teeth");
        this.shroomEye = this.cranium.getChild("shroom_eye");
        this.shroomMouthA = this.cranium.getChild("shroom_mouth_a");
        this.shroomMouthB = this.cranium.getChild("shroom_mouth_b");
        this.faceLump = this.cranium.getChild("face_lump");
        this.legR1 = this.head.getChild("leg_r1");
        this.legR1Tip = this.legR1.getChild("leg_r1_tip");
        this.legR2 = this.head.getChild("leg_r2");
        this.legR2Tip = this.legR2.getChild("leg_r2_tip");
        this.legR3 = this.head.getChild("leg_r3");
        this.legR3Tip = this.legR3.getChild("leg_r3_tip");
        this.legL1 = this.head.getChild("leg_l1");
        this.legL1Tip = this.legL1.getChild("leg_l1_tip");
        this.legL2 = this.head.getChild("leg_l2");
        this.legL2Tip = this.legL2.getChild("leg_l2_tip");
        this.legL3 = this.head.getChild("leg_l3");
        this.legL3Tip = this.legL3.getChild("leg_l3_tip");
        this.neckTailA1 = this.head.getChild("neck_tail_a1");
        this.neckTailA2 = this.neckTailA1.getChild("neck_tail_a2");
        this.neckTailA3 = this.neckTailA2.getChild("neck_tail_a3");
        this.neckTailA4 = this.neckTailA3.getChild("neck_tail_a4");
        this.neckTailA5 = this.neckTailA4.getChild("neck_tail_a5");
        this.neckTailB1 = this.head.getChild("neck_tail_b1");
        this.neckTailB2 = this.neckTailB1.getChild("neck_tail_b2");
        this.neckTailB3 = this.neckTailB2.getChild("neck_tail_b3");
        this.neckTailB4 = this.neckTailB3.getChild("neck_tail_b4");
        this.neckTailB5 = this.neckTailB4.getChild("neck_tail_b5");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition r = modelData.getRoot();
        PartDefinition headData = r.addOrReplaceChild("head", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -3.5F, -4.0F, 8.0F, 3.5F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 18.0F, 0.0F, -0.10F, 0.00F, 0.00F));
        PartDefinition lowerTeethData = headData.addOrReplaceChild("lower_teeth", CubeListBuilder.create().texOffs(40, 30).addBox(-3.5F, -4.5F, -3.9F, 1.0F, 1.0F, 1.0F).texOffs(44, 30).addBox(-2.3F, -4.5F, -3.9F, 1.0F, 1.0F, 1.0F).texOffs(48, 30).addBox(-1.1F, -4.5F, -3.9F, 1.0F, 1.0F, 1.0F).texOffs(52, 30).addBox(0.1F, -4.5F, -3.9F, 1.0F, 1.0F, 1.0F).texOffs(56, 30).addBox(1.3F, -4.5F, -3.9F, 1.0F, 1.0F, 1.0F).texOffs(60, 30).addBox(2.5F, -4.5F, -3.9F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition throatData = headData.addOrReplaceChild("throat", CubeListBuilder.create().texOffs(24, 12).addBox(-3.5F, -8.0F, 2.5F, 7.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition mouthTentacleA1Data = headData.addOrReplaceChild("mouth_tentacle_a1", CubeListBuilder.create().texOffs(40, 12).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(-1.8F, -4.2F, 0.5F, -2.25F, 0.00F, 0.45F));
        PartDefinition mouthTentacleA2Data = mouthTentacleA1Data.addOrReplaceChild("mouth_tentacle_a2", CubeListBuilder.create().texOffs(48, 12).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleA3Data = mouthTentacleA2Data.addOrReplaceChild("mouth_tentacle_a3", CubeListBuilder.create().texOffs(48, 20).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleA4Data = mouthTentacleA3Data.addOrReplaceChild("mouth_tentacle_a4", CubeListBuilder.create().texOffs(52, 20).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleA5Data = mouthTentacleA4Data.addOrReplaceChild("mouth_tentacle_a5", CubeListBuilder.create().texOffs(56, 20).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleA6Data = mouthTentacleA5Data.addOrReplaceChild("mouth_tentacle_a6", CubeListBuilder.create().texOffs(60, 20).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleA7Data = mouthTentacleA6Data.addOrReplaceChild("mouth_tentacle_a7", CubeListBuilder.create().texOffs(0, 24).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleB1Data = headData.addOrReplaceChild("mouth_tentacle_b1", CubeListBuilder.create().texOffs(56, 12).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(1.8F, -4.2F, 0.5F, -2.15F, 0.00F, -0.45F));
        PartDefinition mouthTentacleB2Data = mouthTentacleB1Data.addOrReplaceChild("mouth_tentacle_b2", CubeListBuilder.create().texOffs(0, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleB3Data = mouthTentacleB2Data.addOrReplaceChild("mouth_tentacle_b3", CubeListBuilder.create().texOffs(4, 24).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleB4Data = mouthTentacleB3Data.addOrReplaceChild("mouth_tentacle_b4", CubeListBuilder.create().texOffs(8, 24).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleB5Data = mouthTentacleB4Data.addOrReplaceChild("mouth_tentacle_b5", CubeListBuilder.create().texOffs(12, 24).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleB6Data = mouthTentacleB5Data.addOrReplaceChild("mouth_tentacle_b6", CubeListBuilder.create().texOffs(16, 24).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleB7Data = mouthTentacleB6Data.addOrReplaceChild("mouth_tentacle_b7", CubeListBuilder.create().texOffs(20, 24).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleC1Data = headData.addOrReplaceChild("mouth_tentacle_c1", CubeListBuilder.create().texOffs(8, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -4.2F, 0.5F, -2.55F, 0.00F, 0.05F));
        PartDefinition mouthTentacleC2Data = mouthTentacleC1Data.addOrReplaceChild("mouth_tentacle_c2", CubeListBuilder.create().texOffs(16, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleC3Data = mouthTentacleC2Data.addOrReplaceChild("mouth_tentacle_c3", CubeListBuilder.create().texOffs(24, 24).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleC4Data = mouthTentacleC3Data.addOrReplaceChild("mouth_tentacle_c4", CubeListBuilder.create().texOffs(28, 24).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleC5Data = mouthTentacleC4Data.addOrReplaceChild("mouth_tentacle_c5", CubeListBuilder.create().texOffs(32, 24).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleC6Data = mouthTentacleC5Data.addOrReplaceChild("mouth_tentacle_c6", CubeListBuilder.create().texOffs(36, 24).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleC7Data = mouthTentacleC6Data.addOrReplaceChild("mouth_tentacle_c7", CubeListBuilder.create().texOffs(40, 24).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition fleshStringsData = headData.addOrReplaceChild("flesh_strings", CubeListBuilder.create().texOffs(24, 20).addBox(-2.6F, -4.0F, -2.5F, 0.5F, 4.0F, 0.5F).texOffs(24, 20).addBox(1.4F, -4.0F, -1.0F, 0.5F, 4.0F, 0.5F).texOffs(24, 20).addBox(2.7F, -4.0F, -3.0F, 0.5F, 4.0F, 0.5F).texOffs(24, 20).addBox(-0.6F, -4.0F, 0.5F, 0.5F, 4.0F, 0.5F),
                PartPose.offsetAndRotation(0.0F, -3.5F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition craniumData = headData.addOrReplaceChild("cranium", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.5F, -8.0F, 8.0F, 4.5F, 8.0F),
                PartPose.offsetAndRotation(0.0F, -3.5F, 4.0F, -0.35F, 0.00F, 0.00F));
        PartDefinition upperTeethData = craniumData.addOrReplaceChild("upper_teeth", CubeListBuilder.create().texOffs(0, 32).addBox(-3.5F, 0.0F, -7.9F, 1.0F, 1.0F, 1.0F).texOffs(4, 32).addBox(-2.3F, 0.0F, -7.9F, 1.0F, 1.0F, 1.0F).texOffs(8, 32).addBox(-1.1F, 0.0F, -7.9F, 1.0F, 1.0F, 1.0F).texOffs(12, 32).addBox(0.1F, 0.0F, -7.9F, 1.0F, 1.0F, 1.0F).texOffs(16, 32).addBox(1.3F, 0.0F, -7.9F, 1.0F, 1.0F, 1.0F).texOffs(20, 32).addBox(2.5F, 0.0F, -7.9F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition shroomEyeData = craniumData.addOrReplaceChild("shroom_eye", CubeListBuilder.create().texOffs(24, 32).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F).texOffs(12, 27).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(-2.4F, -1.3F, -8.3F, 1.50F, 0.00F, -0.25F));
        PartDefinition shroomMouthAData = craniumData.addOrReplaceChild("shroom_mouth_a", CubeListBuilder.create().texOffs(28, 32).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F).texOffs(20, 27).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(-4.1F, -0.6F, -5.8F, 0.20F, 0.00F, -0.90F));
        PartDefinition shroomMouthBData = craniumData.addOrReplaceChild("shroom_mouth_b", CubeListBuilder.create().texOffs(32, 32).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F).texOffs(28, 27).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(-4.1F, -0.4F, -4.3F, 0.00F, 0.00F, -1.10F));
        PartDefinition faceLumpData = craniumData.addOrReplaceChild("face_lump", CubeListBuilder.create().texOffs(40, 20).addBox(-4.5F, -3.8F, -4.3F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -4.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition legR1Data = headData.addOrReplaceChild("leg_r1", CubeListBuilder.create().texOffs(36, 27).addBox(-4.5F, -0.8F, -0.8F, 4.5F, 1.5F, 1.5F),
                PartPose.offsetAndRotation(-3.4F, -0.5F, -2.6F, 0.00F, 0.50F, 0.55F));
        PartDefinition legR1TipData = legR1Data.addOrReplaceChild("leg_r1_tip", CubeListBuilder.create().texOffs(0, 12).addBox(-0.6F, 0.0F, -0.6F, 1.2F, 7.0F, 1.2F),
                PartPose.offsetAndRotation(-4.5F, 0.0F, 0.0F, 0.00F, 0.00F, -0.55F));
        PartDefinition legR2Data = headData.addOrReplaceChild("leg_r2", CubeListBuilder.create().texOffs(46, 27).addBox(-4.5F, -0.8F, -0.8F, 4.5F, 1.5F, 1.5F),
                PartPose.offsetAndRotation(-3.6F, -0.5F, 0.0F, 0.00F, 0.00F, 0.55F));
        PartDefinition legR2TipData = legR2Data.addOrReplaceChild("leg_r2_tip", CubeListBuilder.create().texOffs(4, 12).addBox(-0.6F, 0.0F, -0.6F, 1.2F, 7.0F, 1.2F),
                PartPose.offsetAndRotation(-4.5F, 0.0F, 0.0F, 0.00F, 0.00F, -0.55F));
        PartDefinition legR3Data = headData.addOrReplaceChild("leg_r3", CubeListBuilder.create().texOffs(0, 30).addBox(-4.5F, -0.8F, -0.8F, 4.5F, 1.5F, 1.5F),
                PartPose.offsetAndRotation(-3.4F, -0.5F, 2.6F, 0.00F, -0.50F, 0.55F));
        PartDefinition legR3TipData = legR3Data.addOrReplaceChild("leg_r3_tip", CubeListBuilder.create().texOffs(8, 12).addBox(-0.6F, 0.0F, -0.6F, 1.2F, 7.0F, 1.2F),
                PartPose.offsetAndRotation(-4.5F, 0.0F, 0.0F, 0.00F, 0.00F, -0.55F));
        PartDefinition legL1Data = headData.addOrReplaceChild("leg_l1", CubeListBuilder.create().texOffs(10, 30).addBox(0.0F, -0.8F, -0.8F, 4.5F, 1.5F, 1.5F),
                PartPose.offsetAndRotation(3.4F, -0.5F, -2.6F, 0.00F, -0.50F, -0.55F));
        PartDefinition legL1TipData = legL1Data.addOrReplaceChild("leg_l1_tip", CubeListBuilder.create().texOffs(12, 12).addBox(-0.6F, 0.0F, -0.6F, 1.2F, 7.0F, 1.2F),
                PartPose.offsetAndRotation(4.5F, 0.0F, 0.0F, 0.00F, 0.00F, 0.55F));
        PartDefinition legL2Data = headData.addOrReplaceChild("leg_l2", CubeListBuilder.create().texOffs(20, 30).addBox(0.0F, -0.8F, -0.8F, 4.5F, 1.5F, 1.5F),
                PartPose.offsetAndRotation(3.6F, -0.5F, 0.0F, 0.00F, 0.00F, -0.55F));
        PartDefinition legL2TipData = legL2Data.addOrReplaceChild("leg_l2_tip", CubeListBuilder.create().texOffs(16, 12).addBox(-0.6F, 0.0F, -0.6F, 1.2F, 7.0F, 1.2F),
                PartPose.offsetAndRotation(4.5F, 0.0F, 0.0F, 0.00F, 0.00F, 0.55F));
        PartDefinition legL3Data = headData.addOrReplaceChild("leg_l3", CubeListBuilder.create().texOffs(30, 30).addBox(0.0F, -0.8F, -0.8F, 4.5F, 1.5F, 1.5F),
                PartPose.offsetAndRotation(3.4F, -0.5F, 2.6F, 0.00F, 0.50F, -0.55F));
        PartDefinition legL3TipData = legL3Data.addOrReplaceChild("leg_l3_tip", CubeListBuilder.create().texOffs(20, 12).addBox(-0.6F, 0.0F, -0.6F, 1.2F, 7.0F, 1.2F),
                PartPose.offsetAndRotation(4.5F, 0.0F, 0.0F, 0.00F, 0.00F, 0.55F));
        PartDefinition neckTailA1Data = headData.addOrReplaceChild("neck_tail_a1", CubeListBuilder.create().texOffs(24, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.4F, 2.0F),
                PartPose.offsetAndRotation(-1.2F, -1.0F, 3.6F, 1.90F, 0.00F, 0.30F));
        PartDefinition neckTailA2Data = neckTailA1Data.addOrReplaceChild("neck_tail_a2", CubeListBuilder.create().texOffs(44, 24).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckTailA3Data = neckTailA2Data.addOrReplaceChild("neck_tail_a3", CubeListBuilder.create().texOffs(48, 24).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckTailA4Data = neckTailA3Data.addOrReplaceChild("neck_tail_a4", CubeListBuilder.create().texOffs(52, 24).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckTailA5Data = neckTailA4Data.addOrReplaceChild("neck_tail_a5", CubeListBuilder.create().texOffs(56, 24).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckTailB1Data = headData.addOrReplaceChild("neck_tail_b1", CubeListBuilder.create().texOffs(32, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.4F, 2.0F),
                PartPose.offsetAndRotation(1.2F, -1.0F, 3.6F, 1.95F, 0.00F, -0.30F));
        PartDefinition neckTailB2Data = neckTailB1Data.addOrReplaceChild("neck_tail_b2", CubeListBuilder.create().texOffs(60, 24).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckTailB3Data = neckTailB2Data.addOrReplaceChild("neck_tail_b3", CubeListBuilder.create().texOffs(0, 27).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckTailB4Data = neckTailB3Data.addOrReplaceChild("neck_tail_b4", CubeListBuilder.create().texOffs(4, 27).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckTailB5Data = neckTailB4Data.addOrReplaceChild("neck_tail_b5", CubeListBuilder.create().texOffs(8, 27).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        return LayerDefinition.create(modelData, 64, 64);
    }

    @Override
    public void setupAnim(HeadCrawlerEntity entity, float limbAngle, float limbDistance,
                          float age, float headYaw, float headPitch) {
        float attack = entity.getAggroAnim(age - entity.tickCount); // 0~1, 부드럽게 올라가고 내려감
        float strike = attack;
        float hurt = entity.hurtTime > 0 ? entity.hurtTime / 10.0F : 0.0F;
        float death = Math.min(1.0F, entity.deathTime / 20.0F);
        float swing = this.attackTime;
        float grab = 0.0F;
        float clash = 0.0F;
        this.cranium.xRot = (-(0.35F+Mth.sin(age*0.18F)*0.06F+Math.abs(Mth.sin(age*0.2F))*0.2F*limbDistance+attack*0.55F+Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.9F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.3F+0.0F))-grab*(0.15F+clash*0.45F);
        this.fleshStrings.yScale = (0.4F+(0.35F+Math.abs(Mth.sin(age*0.2F))*0.2F*limbDistance+attack*0.55F+Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.9F)*1.2F)+grab*1.1F;
        this.head.xRot = -0.1F+Mth.sin(age*0.09F)*0.04F+Math.abs(Mth.sin(limbAngle*0.5F*3.0F))*0.05F*limbDistance;
        this.head.zRot = Mth.sin(limbAngle*0.5F*3.0F)*0.08F*limbDistance;
        this.head.yRot = headYaw*0.0175F*0.3F;
        this.legR1.yRot = 0.50F+Mth.sin(limbAngle*0.5F*3.0F+0.000F)*0.55F*limbDistance*-1F+Mth.sin(age*0.07F+-2.6F)*0.05F;
        this.legR1.zRot = 0.55F-Math.max(0.0F,Mth.cos(limbAngle*0.5F*3.0F+0.000F))*0.45F*limbDistance*-1F+Mth.sin(age*0.11F+-2.6F)*0.04F*-1F;
        this.legR1Tip.zRot = -0.55F+Math.max(0.0F,Mth.cos(limbAngle*0.5F*3.0F+0.000F))*0.3F*limbDistance*-1F;
        this.legR2.yRot = 0.00F+Mth.sin(limbAngle*0.5F*3.0F+3.142F)*0.55F*limbDistance*-1F+Mth.sin(age*0.07F+0.0F)*0.05F;
        this.legR2.zRot = 0.55F-Math.max(0.0F,Mth.cos(limbAngle*0.5F*3.0F+3.142F))*0.45F*limbDistance*-1F+Mth.sin(age*0.11F+0.0F)*0.04F*-1F;
        this.legR2Tip.zRot = -0.55F+Math.max(0.0F,Mth.cos(limbAngle*0.5F*3.0F+3.142F))*0.3F*limbDistance*-1F;
        this.legR3.yRot = -0.50F+Mth.sin(limbAngle*0.5F*3.0F+0.000F)*0.55F*limbDistance*-1F+Mth.sin(age*0.07F+2.6F)*0.05F;
        this.legR3.zRot = 0.55F-Math.max(0.0F,Mth.cos(limbAngle*0.5F*3.0F+0.000F))*0.45F*limbDistance*-1F+Mth.sin(age*0.11F+2.6F)*0.04F*-1F;
        this.legR3Tip.zRot = -0.55F+Math.max(0.0F,Mth.cos(limbAngle*0.5F*3.0F+0.000F))*0.3F*limbDistance*-1F;
        this.legL1.yRot = -0.50F+Mth.sin(limbAngle*0.5F*3.0F+3.142F)*0.55F*limbDistance*1F+Mth.sin(age*0.07F+-2.6F)*0.05F;
        this.legL1.zRot = -0.55F-Math.max(0.0F,Mth.cos(limbAngle*0.5F*3.0F+3.142F))*0.45F*limbDistance*1F+Mth.sin(age*0.11F+-2.6F)*0.04F*1F;
        this.legL1Tip.zRot = 0.55F+Math.max(0.0F,Mth.cos(limbAngle*0.5F*3.0F+3.142F))*0.3F*limbDistance*1F;
        this.legL2.yRot = 0.00F+Mth.sin(limbAngle*0.5F*3.0F+0.000F)*0.55F*limbDistance*1F+Mth.sin(age*0.07F+0.0F)*0.05F;
        this.legL2.zRot = -0.55F-Math.max(0.0F,Mth.cos(limbAngle*0.5F*3.0F+0.000F))*0.45F*limbDistance*1F+Mth.sin(age*0.11F+0.0F)*0.04F*1F;
        this.legL2Tip.zRot = 0.55F+Math.max(0.0F,Mth.cos(limbAngle*0.5F*3.0F+0.000F))*0.3F*limbDistance*1F;
        this.legL3.yRot = 0.50F+Mth.sin(limbAngle*0.5F*3.0F+3.142F)*0.55F*limbDistance*1F+Mth.sin(age*0.07F+2.6F)*0.05F;
        this.legL3.zRot = -0.55F-Math.max(0.0F,Mth.cos(limbAngle*0.5F*3.0F+3.142F))*0.45F*limbDistance*1F+Mth.sin(age*0.11F+2.6F)*0.04F*1F;
        this.legL3Tip.zRot = 0.55F+Math.max(0.0F,Mth.cos(limbAngle*0.5F*3.0F+3.142F))*0.3F*limbDistance*1F;
        this.mouthTentacleA1.xScale = Math.min(1.0F,Math.max(0.0F,((0.35F+Mth.sin(age*0.18F)*0.06F+Math.abs(Mth.sin(age*0.2F))*0.2F*limbDistance+attack*0.55F+Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.9F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.3F)-0.42F)/0.5F));
        this.mouthTentacleA1.yScale = Math.min(1.0F,Math.max(0.0F,((0.35F+Mth.sin(age*0.18F)*0.06F+Math.abs(Mth.sin(age*0.2F))*0.2F*limbDistance+attack*0.55F+Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.9F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.3F)-0.42F)/0.5F));
        this.mouthTentacleA1.zScale = Math.min(1.0F,Math.max(0.0F,((0.35F+Mth.sin(age*0.18F)*0.06F+Math.abs(Mth.sin(age*0.2F))*0.2F*limbDistance+attack*0.55F+Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.9F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.3F)-0.42F)/0.5F));
        this.mouthTentacleB1.xScale = Math.min(1.0F,Math.max(0.0F,((0.35F+Mth.sin(age*0.18F)*0.06F+Math.abs(Mth.sin(age*0.2F))*0.2F*limbDistance+attack*0.55F+Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.9F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.3F)-0.42F)/0.5F));
        this.mouthTentacleB1.yScale = Math.min(1.0F,Math.max(0.0F,((0.35F+Mth.sin(age*0.18F)*0.06F+Math.abs(Mth.sin(age*0.2F))*0.2F*limbDistance+attack*0.55F+Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.9F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.3F)-0.42F)/0.5F));
        this.mouthTentacleB1.zScale = Math.min(1.0F,Math.max(0.0F,((0.35F+Mth.sin(age*0.18F)*0.06F+Math.abs(Mth.sin(age*0.2F))*0.2F*limbDistance+attack*0.55F+Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.9F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.3F)-0.42F)/0.5F));
        this.mouthTentacleC1.xScale = Math.min(1.0F,Math.max(0.0F,((0.35F+Mth.sin(age*0.18F)*0.06F+Math.abs(Mth.sin(age*0.2F))*0.2F*limbDistance+attack*0.55F+Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.9F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.3F)-0.42F)/0.5F));
        this.mouthTentacleC1.yScale = Math.min(1.0F,Math.max(0.0F,((0.35F+Mth.sin(age*0.18F)*0.06F+Math.abs(Mth.sin(age*0.2F))*0.2F*limbDistance+attack*0.55F+Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.9F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.3F)-0.42F)/0.5F));
        this.mouthTentacleC1.zScale = Math.min(1.0F,Math.max(0.0F,((0.35F+Mth.sin(age*0.18F)*0.06F+Math.abs(Mth.sin(age*0.2F))*0.2F*limbDistance+attack*0.55F+Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.9F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.3F)-0.42F)/0.5F));
        { // mouth_tentacle_a: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] mouthTentacleASegs = {this.mouthTentacleA2, this.mouthTentacleA3, this.mouthTentacleA4, this.mouthTentacleA5, this.mouthTentacleA6, this.mouthTentacleA7};
            float tw = twitch(age, 0.00F) * 0.50F;
            for (int i = 0; i < mouthTentacleASegs.length; i++) {
                float f = (i + 1) / (float) mouthTentacleASegs.length;
                float wave = Mth.sin(age * 0.171F - i * 0.55F + 0.00F);
                float live = (0.12F + (0.60F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * -1.10F * f) * 0.667F;
                mouthTentacleASegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                mouthTentacleASegs[i].zRot = 0.16F * f * Mth.cos(age * 0.120F - i * 0.55F + 0.00F);
            }
            this.mouthTentacleA1.xRot = -2.25F + Mth.sin(age * 0.086F + 0.00F) * 0.1F + tw * 0.05F;
            this.mouthTentacleA1.zRot = 0.45F + Mth.cos(age * 0.068F + 0.00F) * 0.08F;
        }
        { // mouth_tentacle_b: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] mouthTentacleBSegs = {this.mouthTentacleB2, this.mouthTentacleB3, this.mouthTentacleB4, this.mouthTentacleB5, this.mouthTentacleB6, this.mouthTentacleB7};
            float tw = twitch(age, 1.40F) * 0.50F;
            for (int i = 0; i < mouthTentacleBSegs.length; i++) {
                float f = (i + 1) / (float) mouthTentacleBSegs.length;
                float wave = Mth.sin(age * 0.171F - i * 0.55F + 1.40F);
                float live = (0.12F + (0.60F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * -1.10F * f) * 0.667F;
                mouthTentacleBSegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                mouthTentacleBSegs[i].zRot = 0.16F * f * Mth.cos(age * 0.120F - i * 0.55F + 1.40F);
            }
            this.mouthTentacleB1.xRot = -2.15F + Mth.sin(age * 0.086F + 1.40F) * 0.1F + tw * 0.05F;
            this.mouthTentacleB1.zRot = -0.45F + Mth.cos(age * 0.068F + 1.40F) * 0.08F;
        }
        { // mouth_tentacle_c: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] mouthTentacleCSegs = {this.mouthTentacleC2, this.mouthTentacleC3, this.mouthTentacleC4, this.mouthTentacleC5, this.mouthTentacleC6, this.mouthTentacleC7};
            float tw = twitch(age, 2.80F) * 0.50F;
            for (int i = 0; i < mouthTentacleCSegs.length; i++) {
                float f = (i + 1) / (float) mouthTentacleCSegs.length;
                float wave = Mth.sin(age * 0.171F - i * 0.55F + 2.80F);
                float live = (0.12F + (0.60F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * -1.10F * f) * 0.667F;
                mouthTentacleCSegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                mouthTentacleCSegs[i].zRot = 0.16F * f * Mth.cos(age * 0.120F - i * 0.55F + 2.80F);
            }
            this.mouthTentacleC1.xRot = -2.55F + Mth.sin(age * 0.086F + 2.80F) * 0.1F + tw * 0.05F;
            this.mouthTentacleC1.zRot = 0.05F + Mth.cos(age * 0.068F + 2.80F) * 0.08F;
        }
        { // neck_tail_a: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] neckTailASegs = {this.neckTailA2, this.neckTailA3, this.neckTailA4, this.neckTailA5};
            float tw = twitch(age, 0.00F) * 0.50F;
            for (int i = 0; i < neckTailASegs.length; i++) {
                float f = (i + 1) / (float) neckTailASegs.length;
                float wave = Mth.sin(age * 0.135F - i * 0.55F + 0.00F);
                float live = (0.10F + (0.40F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 1.000F;
                neckTailASegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                neckTailASegs[i].zRot = 0.16F * f * Mth.cos(age * 0.095F - i * 0.55F + 0.00F);
            }
            this.neckTailA1.xRot = 1.90F + Mth.sin(age * 0.068F + 0.00F) * 0.1F + tw * 0.05F;
            this.neckTailA1.zRot = 0.30F + Mth.cos(age * 0.054F + 0.00F) * 0.08F;
        }
        { // neck_tail_b: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] neckTailBSegs = {this.neckTailB2, this.neckTailB3, this.neckTailB4, this.neckTailB5};
            float tw = twitch(age, 1.70F) * 0.50F;
            for (int i = 0; i < neckTailBSegs.length; i++) {
                float f = (i + 1) / (float) neckTailBSegs.length;
                float wave = Mth.sin(age * 0.135F - i * 0.55F + 1.70F);
                float live = (0.10F + (0.40F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 1.000F;
                neckTailBSegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                neckTailBSegs[i].zRot = 0.16F * f * Mth.cos(age * 0.095F - i * 0.55F + 1.70F);
            }
            this.neckTailB1.xRot = 1.95F + Mth.sin(age * 0.068F + 1.70F) * 0.1F + tw * 0.05F;
            this.neckTailB1.zRot = -0.30F + Mth.cos(age * 0.054F + 1.70F) * 0.08F;
        }
        // 편의 설정 · 거미 공포증 완화: 다리 6개를 그리지 않음
        boolean legs = !com.example.encroach.client.Comfort.arachno();
        for (ModelPart l : new ModelPart[]{legR1, legR2, legR3, legL1, legL2, legL3}) l.visible = legs;
    }


    /** 가끔 한 번씩 0→1로 튀는 값: 촉수가 움찔하는 경련에 사용 */
    private static float twitch(float age, float phase) {
        float s = Mth.sin(age * 0.045F + phase);
        return s > 0.9F ? (s - 0.9F) * 10.0F : 0.0F;
    }

    @Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        this.root.render(matrices, vertices, light, overlay, color);
    }
}
