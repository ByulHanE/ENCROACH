package com.example.encroach.client.model;

import com.example.encroach.entity.infected.HeadlessEntity;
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
 * 감염 인간 변종 headless 모델 (텍스처 64x128).
 * Blockbench 에서 "Java Entity (Mojang mappings)"로 내보낸 코드의 createBodyLayer() 로
 * 교체할 수 있습니다. 부위 이름을 똑같이 맞추면 아래 애니메이션(setupAnim)도 그대로 작동합니다.
 */
public class HeadlessModel extends EntityModel<HeadlessEntity> {
    private final ModelPart root;
    private final ModelPart rightLeg;
    private final ModelPart rightShin;
    private final ModelPart leftLeg;
    private final ModelPart leftShin;
    private final ModelPart body;
    private final ModelPart woundTendrilA1;
    private final ModelPart woundTendrilA2;
    private final ModelPart woundTendrilA3;
    private final ModelPart woundTendrilA4;
    private final ModelPart woundTendrilA5;
    private final ModelPart woundTendrilA6;
    private final ModelPart woundTendrilA7;
    private final ModelPart woundTendrilB1;
    private final ModelPart woundTendrilB2;
    private final ModelPart woundTendrilB3;
    private final ModelPart woundTendrilB4;
    private final ModelPart woundTendrilB5;
    private final ModelPart woundTendrilB6;
    private final ModelPart backTentacleA1;
    private final ModelPart backTentacleA2;
    private final ModelPart backTentacleA3;
    private final ModelPart backTentacleA4;
    private final ModelPart backTentacleA5;
    private final ModelPart backTentacleA6;
    private final ModelPart backTentacleA7;
    private final ModelPart backTentacleA8;
    private final ModelPart backTentacleA9;
    private final ModelPart backTentacleA10;
    private final ModelPart backTentacleB1;
    private final ModelPart backTentacleB2;
    private final ModelPart backTentacleB3;
    private final ModelPart backTentacleB4;
    private final ModelPart backTentacleB5;
    private final ModelPart backTentacleB6;
    private final ModelPart backTentacleB7;
    private final ModelPart backTentacleB8;
    private final ModelPart ribsR;
    private final ModelPart ribsL;
    private final ModelPart cavity;
    private final ModelPart spine;
    private final ModelPart shroomWoundA;
    private final ModelPart shroomWoundB;
    private final ModelPart shroomWoundC;
    private final ModelPart shroomWoundD;
    private final ModelPart shroomRibs;
    private final ModelPart shroomBackA;
    private final ModelPart shroomBackB;
    private final ModelPart rightArm;
    private final ModelPart rightForearm;
    private final ModelPart handTentacleA1;
    private final ModelPart handTentacleA2;
    private final ModelPart handTentacleA3;
    private final ModelPart handTentacleA4;
    private final ModelPart handTentacleA5;
    private final ModelPart handTentacleA6;
    private final ModelPart handTentacleA7;
    private final ModelPart handTentacleA8;
    private final ModelPart handTentacleB1;
    private final ModelPart handTentacleB2;
    private final ModelPart handTentacleB3;
    private final ModelPart handTentacleB4;
    private final ModelPart handTentacleB5;
    private final ModelPart handTentacleB6;
    private final ModelPart handTentacleB7;
    private final ModelPart handTentacleB8;
    private final ModelPart handTentacleC1;
    private final ModelPart handTentacleC2;
    private final ModelPart handTentacleC3;
    private final ModelPart handTentacleC4;
    private final ModelPart handTentacleC5;
    private final ModelPart handTentacleC6;
    private final ModelPart handTentacleC7;
    private final ModelPart handTentacleC8;
    private final ModelPart leftArm;
    private final ModelPart leftForearm;
    private final ModelPart neckStump;
    private final ModelPart neckFeelerA1;
    private final ModelPart neckFeelerA2;
    private final ModelPart neckFeelerA3;
    private final ModelPart neckFeelerA4;
    private final ModelPart neckFeelerA5;
    private final ModelPart neckFeelerA6;
    private final ModelPart neckFeelerA7;
    private final ModelPart neckFeelerA8;
    private final ModelPart neckFeelerB1;
    private final ModelPart neckFeelerB2;
    private final ModelPart neckFeelerB3;
    private final ModelPart neckFeelerB4;
    private final ModelPart neckFeelerB5;
    private final ModelPart neckFeelerB6;
    private final ModelPart neckFeelerB7;
    private final ModelPart neckFeelerB8;
    private final ModelPart neckFeelerC1;
    private final ModelPart neckFeelerC2;
    private final ModelPart neckFeelerC3;
    private final ModelPart neckFeelerC4;
    private final ModelPart neckFeelerC5;
    private final ModelPart neckFeelerC6;
    private final ModelPart neckFeelerC7;
    private final ModelPart neckFeelerC8;
    private final ModelPart neckFeelerD1;
    private final ModelPart neckFeelerD2;
    private final ModelPart neckFeelerD3;
    private final ModelPart neckFeelerD4;
    private final ModelPart neckFeelerD5;
    private final ModelPart neckFeelerD6;
    private final ModelPart neckFeelerD7;
    private final ModelPart neckFeelerD8;
    private final ModelPart neckFeelerE1;
    private final ModelPart neckFeelerE2;
    private final ModelPart neckFeelerE3;
    private final ModelPart neckFeelerE4;
    private final ModelPart neckFeelerE5;
    private final ModelPart neckFeelerE6;
    private final ModelPart neckFeelerE7;
    private final ModelPart neckFeelerE8;

    public HeadlessModel(ModelPart root) {
        this.root = root;
        this.rightLeg = root.getChild("right_leg");
        this.rightShin = this.rightLeg.getChild("right_shin");
        this.leftLeg = root.getChild("left_leg");
        this.leftShin = this.leftLeg.getChild("left_shin");
        this.body = root.getChild("body");
        this.woundTendrilA1 = this.body.getChild("wound_tendril_a1");
        this.woundTendrilA2 = this.woundTendrilA1.getChild("wound_tendril_a2");
        this.woundTendrilA3 = this.woundTendrilA2.getChild("wound_tendril_a3");
        this.woundTendrilA4 = this.woundTendrilA3.getChild("wound_tendril_a4");
        this.woundTendrilA5 = this.woundTendrilA4.getChild("wound_tendril_a5");
        this.woundTendrilA6 = this.woundTendrilA5.getChild("wound_tendril_a6");
        this.woundTendrilA7 = this.woundTendrilA6.getChild("wound_tendril_a7");
        this.woundTendrilB1 = this.body.getChild("wound_tendril_b1");
        this.woundTendrilB2 = this.woundTendrilB1.getChild("wound_tendril_b2");
        this.woundTendrilB3 = this.woundTendrilB2.getChild("wound_tendril_b3");
        this.woundTendrilB4 = this.woundTendrilB3.getChild("wound_tendril_b4");
        this.woundTendrilB5 = this.woundTendrilB4.getChild("wound_tendril_b5");
        this.woundTendrilB6 = this.woundTendrilB5.getChild("wound_tendril_b6");
        this.backTentacleA1 = this.body.getChild("back_tentacle_a1");
        this.backTentacleA2 = this.backTentacleA1.getChild("back_tentacle_a2");
        this.backTentacleA3 = this.backTentacleA2.getChild("back_tentacle_a3");
        this.backTentacleA4 = this.backTentacleA3.getChild("back_tentacle_a4");
        this.backTentacleA5 = this.backTentacleA4.getChild("back_tentacle_a5");
        this.backTentacleA6 = this.backTentacleA5.getChild("back_tentacle_a6");
        this.backTentacleA7 = this.backTentacleA6.getChild("back_tentacle_a7");
        this.backTentacleA8 = this.backTentacleA7.getChild("back_tentacle_a8");
        this.backTentacleA9 = this.backTentacleA8.getChild("back_tentacle_a9");
        this.backTentacleA10 = this.backTentacleA9.getChild("back_tentacle_a10");
        this.backTentacleB1 = this.body.getChild("back_tentacle_b1");
        this.backTentacleB2 = this.backTentacleB1.getChild("back_tentacle_b2");
        this.backTentacleB3 = this.backTentacleB2.getChild("back_tentacle_b3");
        this.backTentacleB4 = this.backTentacleB3.getChild("back_tentacle_b4");
        this.backTentacleB5 = this.backTentacleB4.getChild("back_tentacle_b5");
        this.backTentacleB6 = this.backTentacleB5.getChild("back_tentacle_b6");
        this.backTentacleB7 = this.backTentacleB6.getChild("back_tentacle_b7");
        this.backTentacleB8 = this.backTentacleB7.getChild("back_tentacle_b8");
        this.ribsR = this.body.getChild("ribs_r");
        this.ribsL = this.body.getChild("ribs_l");
        this.cavity = this.body.getChild("cavity");
        this.spine = this.body.getChild("spine");
        this.shroomWoundA = this.body.getChild("shroom_wound_a");
        this.shroomWoundB = this.body.getChild("shroom_wound_b");
        this.shroomWoundC = this.body.getChild("shroom_wound_c");
        this.shroomWoundD = this.body.getChild("shroom_wound_d");
        this.shroomRibs = this.body.getChild("shroom_ribs");
        this.shroomBackA = this.body.getChild("shroom_back_a");
        this.shroomBackB = this.body.getChild("shroom_back_b");
        this.rightArm = this.body.getChild("right_arm");
        this.rightForearm = this.rightArm.getChild("right_forearm");
        this.handTentacleA1 = this.rightForearm.getChild("hand_tentacle_a1");
        this.handTentacleA2 = this.handTentacleA1.getChild("hand_tentacle_a2");
        this.handTentacleA3 = this.handTentacleA2.getChild("hand_tentacle_a3");
        this.handTentacleA4 = this.handTentacleA3.getChild("hand_tentacle_a4");
        this.handTentacleA5 = this.handTentacleA4.getChild("hand_tentacle_a5");
        this.handTentacleA6 = this.handTentacleA5.getChild("hand_tentacle_a6");
        this.handTentacleA7 = this.handTentacleA6.getChild("hand_tentacle_a7");
        this.handTentacleA8 = this.handTentacleA7.getChild("hand_tentacle_a8");
        this.handTentacleB1 = this.rightForearm.getChild("hand_tentacle_b1");
        this.handTentacleB2 = this.handTentacleB1.getChild("hand_tentacle_b2");
        this.handTentacleB3 = this.handTentacleB2.getChild("hand_tentacle_b3");
        this.handTentacleB4 = this.handTentacleB3.getChild("hand_tentacle_b4");
        this.handTentacleB5 = this.handTentacleB4.getChild("hand_tentacle_b5");
        this.handTentacleB6 = this.handTentacleB5.getChild("hand_tentacle_b6");
        this.handTentacleB7 = this.handTentacleB6.getChild("hand_tentacle_b7");
        this.handTentacleB8 = this.handTentacleB7.getChild("hand_tentacle_b8");
        this.handTentacleC1 = this.rightForearm.getChild("hand_tentacle_c1");
        this.handTentacleC2 = this.handTentacleC1.getChild("hand_tentacle_c2");
        this.handTentacleC3 = this.handTentacleC2.getChild("hand_tentacle_c3");
        this.handTentacleC4 = this.handTentacleC3.getChild("hand_tentacle_c4");
        this.handTentacleC5 = this.handTentacleC4.getChild("hand_tentacle_c5");
        this.handTentacleC6 = this.handTentacleC5.getChild("hand_tentacle_c6");
        this.handTentacleC7 = this.handTentacleC6.getChild("hand_tentacle_c7");
        this.handTentacleC8 = this.handTentacleC7.getChild("hand_tentacle_c8");
        this.leftArm = this.body.getChild("left_arm");
        this.leftForearm = this.leftArm.getChild("left_forearm");
        this.neckStump = this.body.getChild("neck_stump");
        this.neckFeelerA1 = this.body.getChild("neck_feeler_a1");
        this.neckFeelerA2 = this.neckFeelerA1.getChild("neck_feeler_a2");
        this.neckFeelerA3 = this.neckFeelerA2.getChild("neck_feeler_a3");
        this.neckFeelerA4 = this.neckFeelerA3.getChild("neck_feeler_a4");
        this.neckFeelerA5 = this.neckFeelerA4.getChild("neck_feeler_a5");
        this.neckFeelerA6 = this.neckFeelerA5.getChild("neck_feeler_a6");
        this.neckFeelerA7 = this.neckFeelerA6.getChild("neck_feeler_a7");
        this.neckFeelerA8 = this.neckFeelerA7.getChild("neck_feeler_a8");
        this.neckFeelerB1 = this.body.getChild("neck_feeler_b1");
        this.neckFeelerB2 = this.neckFeelerB1.getChild("neck_feeler_b2");
        this.neckFeelerB3 = this.neckFeelerB2.getChild("neck_feeler_b3");
        this.neckFeelerB4 = this.neckFeelerB3.getChild("neck_feeler_b4");
        this.neckFeelerB5 = this.neckFeelerB4.getChild("neck_feeler_b5");
        this.neckFeelerB6 = this.neckFeelerB5.getChild("neck_feeler_b6");
        this.neckFeelerB7 = this.neckFeelerB6.getChild("neck_feeler_b7");
        this.neckFeelerB8 = this.neckFeelerB7.getChild("neck_feeler_b8");
        this.neckFeelerC1 = this.body.getChild("neck_feeler_c1");
        this.neckFeelerC2 = this.neckFeelerC1.getChild("neck_feeler_c2");
        this.neckFeelerC3 = this.neckFeelerC2.getChild("neck_feeler_c3");
        this.neckFeelerC4 = this.neckFeelerC3.getChild("neck_feeler_c4");
        this.neckFeelerC5 = this.neckFeelerC4.getChild("neck_feeler_c5");
        this.neckFeelerC6 = this.neckFeelerC5.getChild("neck_feeler_c6");
        this.neckFeelerC7 = this.neckFeelerC6.getChild("neck_feeler_c7");
        this.neckFeelerC8 = this.neckFeelerC7.getChild("neck_feeler_c8");
        this.neckFeelerD1 = this.body.getChild("neck_feeler_d1");
        this.neckFeelerD2 = this.neckFeelerD1.getChild("neck_feeler_d2");
        this.neckFeelerD3 = this.neckFeelerD2.getChild("neck_feeler_d3");
        this.neckFeelerD4 = this.neckFeelerD3.getChild("neck_feeler_d4");
        this.neckFeelerD5 = this.neckFeelerD4.getChild("neck_feeler_d5");
        this.neckFeelerD6 = this.neckFeelerD5.getChild("neck_feeler_d6");
        this.neckFeelerD7 = this.neckFeelerD6.getChild("neck_feeler_d7");
        this.neckFeelerD8 = this.neckFeelerD7.getChild("neck_feeler_d8");
        this.neckFeelerE1 = this.body.getChild("neck_feeler_e1");
        this.neckFeelerE2 = this.neckFeelerE1.getChild("neck_feeler_e2");
        this.neckFeelerE3 = this.neckFeelerE2.getChild("neck_feeler_e3");
        this.neckFeelerE4 = this.neckFeelerE3.getChild("neck_feeler_e4");
        this.neckFeelerE5 = this.neckFeelerE4.getChild("neck_feeler_e5");
        this.neckFeelerE6 = this.neckFeelerE5.getChild("neck_feeler_e6");
        this.neckFeelerE7 = this.neckFeelerE6.getChild("neck_feeler_e7");
        this.neckFeelerE8 = this.neckFeelerE7.getChild("neck_feeler_e8");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition r = modelData.getRoot();
        PartDefinition rightLegData = r.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(24, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offsetAndRotation(-1.9F, 12.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition rightShinData = rightLegData.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(40, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition leftLegData = r.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offsetAndRotation(1.9F, 12.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition leftShinData = leftLegData.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(16, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition bodyData = r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -12.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.32F, 0.00F, 0.00F));
        PartDefinition woundTendrilA1Data = bodyData.addOrReplaceChild("wound_tendril_a1", CubeListBuilder.create().texOffs(44, 40).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(-0.8F, -7.0F, -1.6F, -1.10F, 0.00F, 0.35F));
        PartDefinition woundTendrilA2Data = woundTendrilA1Data.addOrReplaceChild("wound_tendril_a2", CubeListBuilder.create().texOffs(16, 53).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition woundTendrilA3Data = woundTendrilA2Data.addOrReplaceChild("wound_tendril_a3", CubeListBuilder.create().texOffs(20, 53).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition woundTendrilA4Data = woundTendrilA3Data.addOrReplaceChild("wound_tendril_a4", CubeListBuilder.create().texOffs(24, 53).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition woundTendrilA5Data = woundTendrilA4Data.addOrReplaceChild("wound_tendril_a5", CubeListBuilder.create().texOffs(28, 53).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition woundTendrilA6Data = woundTendrilA5Data.addOrReplaceChild("wound_tendril_a6", CubeListBuilder.create().texOffs(32, 53).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition woundTendrilA7Data = woundTendrilA6Data.addOrReplaceChild("wound_tendril_a7", CubeListBuilder.create().texOffs(36, 53).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition woundTendrilB1Data = bodyData.addOrReplaceChild("wound_tendril_b1", CubeListBuilder.create().texOffs(40, 53).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(1.0F, -5.0F, -1.6F, -0.70F, 0.00F, -0.45F));
        PartDefinition woundTendrilB2Data = woundTendrilB1Data.addOrReplaceChild("wound_tendril_b2", CubeListBuilder.create().texOffs(44, 53).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition woundTendrilB3Data = woundTendrilB2Data.addOrReplaceChild("wound_tendril_b3", CubeListBuilder.create().texOffs(48, 53).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition woundTendrilB4Data = woundTendrilB3Data.addOrReplaceChild("wound_tendril_b4", CubeListBuilder.create().texOffs(52, 53).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition woundTendrilB5Data = woundTendrilB4Data.addOrReplaceChild("wound_tendril_b5", CubeListBuilder.create().texOffs(56, 53).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition woundTendrilB6Data = woundTendrilB5Data.addOrReplaceChild("wound_tendril_b6", CubeListBuilder.create().texOffs(60, 53).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition backTentacleA1Data = bodyData.addOrReplaceChild("back_tentacle_a1", CubeListBuilder.create().texOffs(18, 35).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(-1.0F, -10.0F, 2.5F, 2.45F, 0.00F, 0.45F));
        PartDefinition backTentacleA2Data = backTentacleA1Data.addOrReplaceChild("back_tentacle_a2", CubeListBuilder.create().texOffs(26, 35).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.16F, 0.00F, 0.00F));
        PartDefinition backTentacleA3Data = backTentacleA2Data.addOrReplaceChild("back_tentacle_a3", CubeListBuilder.create().texOffs(34, 35).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.16F, 0.00F, 0.00F));
        PartDefinition backTentacleA4Data = backTentacleA3Data.addOrReplaceChild("back_tentacle_a4", CubeListBuilder.create().texOffs(42, 35).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.16F, 0.00F, 0.00F));
        PartDefinition backTentacleA5Data = backTentacleA4Data.addOrReplaceChild("back_tentacle_a5", CubeListBuilder.create().texOffs(16, 49).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.16F, 0.00F, 0.00F));
        PartDefinition backTentacleA6Data = backTentacleA5Data.addOrReplaceChild("back_tentacle_a6", CubeListBuilder.create().texOffs(20, 49).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.16F, 0.00F, 0.00F));
        PartDefinition backTentacleA7Data = backTentacleA6Data.addOrReplaceChild("back_tentacle_a7", CubeListBuilder.create().texOffs(24, 49).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.16F, 0.00F, 0.00F));
        PartDefinition backTentacleA8Data = backTentacleA7Data.addOrReplaceChild("back_tentacle_a8", CubeListBuilder.create().texOffs(28, 49).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.16F, 0.00F, 0.00F));
        PartDefinition backTentacleA9Data = backTentacleA8Data.addOrReplaceChild("back_tentacle_a9", CubeListBuilder.create().texOffs(32, 49).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.16F, 0.00F, 0.00F));
        PartDefinition backTentacleA10Data = backTentacleA9Data.addOrReplaceChild("back_tentacle_a10", CubeListBuilder.create().texOffs(36, 49).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.16F, 0.00F, 0.00F));
        PartDefinition backTentacleB1Data = bodyData.addOrReplaceChild("back_tentacle_b1", CubeListBuilder.create().texOffs(50, 35).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(1.0F, -7.0F, 2.5F, 2.35F, 0.00F, -0.50F));
        PartDefinition backTentacleB2Data = backTentacleB1Data.addOrReplaceChild("back_tentacle_b2", CubeListBuilder.create().texOffs(0, 40).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition backTentacleB3Data = backTentacleB2Data.addOrReplaceChild("back_tentacle_b3", CubeListBuilder.create().texOffs(8, 40).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition backTentacleB4Data = backTentacleB3Data.addOrReplaceChild("back_tentacle_b4", CubeListBuilder.create().texOffs(40, 49).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition backTentacleB5Data = backTentacleB4Data.addOrReplaceChild("back_tentacle_b5", CubeListBuilder.create().texOffs(44, 49).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition backTentacleB6Data = backTentacleB5Data.addOrReplaceChild("back_tentacle_b6", CubeListBuilder.create().texOffs(48, 49).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition backTentacleB7Data = backTentacleB6Data.addOrReplaceChild("back_tentacle_b7", CubeListBuilder.create().texOffs(52, 49).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition backTentacleB8Data = backTentacleB7Data.addOrReplaceChild("back_tentacle_b8", CubeListBuilder.create().texOffs(56, 49).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition ribsRData = bodyData.addOrReplaceChild("ribs_r", CubeListBuilder.create().texOffs(0, 69).addBox(0.0F, -3.0F, -1.0F, 3.0F, 1.0F, 1.0F).texOffs(8, 69).addBox(0.0F, -1.0F, -1.0F, 3.0F, 1.0F, 1.0F).texOffs(16, 69).addBox(0.0F, 1.0F, -1.0F, 3.0F, 1.0F, 1.0F).texOffs(24, 69).addBox(0.0F, 3.0F, -1.0F, 3.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-3.5F, -8.5F, -2.0F, 0.00F, -0.35F, 0.00F));
        PartDefinition ribsLData = bodyData.addOrReplaceChild("ribs_l", CubeListBuilder.create().texOffs(32, 69).addBox(-3.0F, -3.0F, -1.0F, 3.0F, 1.0F, 1.0F).texOffs(40, 69).addBox(-3.0F, -1.0F, -1.0F, 3.0F, 1.0F, 1.0F).texOffs(48, 69).addBox(-3.0F, 1.0F, -1.0F, 3.0F, 1.0F, 1.0F).texOffs(56, 69).addBox(-3.0F, 3.0F, -1.0F, 3.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(3.5F, -8.5F, -2.0F, 0.00F, 0.35F, 0.00F));
        PartDefinition cavityData = bodyData.addOrReplaceChild("cavity", CubeListBuilder.create().texOffs(32, 26).addBox(-2.5F, -9.0F, -1.9F, 5.0F, 6.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spineData = bodyData.addOrReplaceChild("spine", CubeListBuilder.create().texOffs(0, 71).addBox(-0.5F, -11.5F, 2.0F, 1.0F, 1.0F, 1.0F).texOffs(4, 71).addBox(-0.5F, -9.9F, 2.0F, 1.0F, 1.0F, 1.0F).texOffs(8, 71).addBox(-0.5F, -8.3F, 2.0F, 1.0F, 1.0F, 1.0F).texOffs(12, 71).addBox(-0.5F, -6.7F, 2.0F, 1.0F, 1.0F, 1.0F).texOffs(16, 71).addBox(-0.5F, -5.1F, 2.0F, 1.0F, 1.0F, 1.0F).texOffs(20, 71).addBox(-0.5F, -3.5F, 2.0F, 1.0F, 1.0F, 1.0F).texOffs(24, 71).addBox(-0.5F, -1.9F, 2.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition shroomWoundAData = bodyData.addOrReplaceChild("shroom_wound_a", CubeListBuilder.create().texOffs(28, 71).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F).texOffs(16, 40).addBox(-1.5F, -3.0F, -1.5F, 3.0F, 2.0F, 3.0F).texOffs(32, 71).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-1.3F, -3.4F, -2.1F, 0.75F, 0.00F, -0.25F));
        PartDefinition shroomWoundBData = bodyData.addOrReplaceChild("shroom_wound_b", CubeListBuilder.create().texOffs(36, 71).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F).texOffs(28, 40).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 1.0F, 4.0F).texOffs(0, 53).addBox(-1.5F, -3.0F, -1.5F, 3.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(0.8F, -3.1F, -2.1F, 0.60F, 0.00F, 0.15F));
        PartDefinition shroomWoundCData = bodyData.addOrReplaceChild("shroom_wound_c", CubeListBuilder.create().texOffs(40, 71).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F).texOffs(20, 66).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(2.0F, -3.7F, -2.0F, 0.80F, 0.00F, 0.40F));
        PartDefinition shroomWoundDData = bodyData.addOrReplaceChild("shroom_wound_d", CubeListBuilder.create().texOffs(44, 71).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F).texOffs(28, 66).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(2.9F, -7.0F, -2.0F, 0.45F, 0.00F, 0.70F));
        PartDefinition shroomRibsData = bodyData.addOrReplaceChild("shroom_ribs", CubeListBuilder.create().texOffs(48, 71).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F).texOffs(36, 66).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(-0.5F, -6.6F, -1.9F, 1.00F, 0.00F, 0.00F));
        PartDefinition shroomBackAData = bodyData.addOrReplaceChild("shroom_back_a", CubeListBuilder.create().texOffs(52, 71).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F).texOffs(44, 66).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.4F, -10.9F, 2.1F, -0.70F, 0.00F, 0.20F));
        PartDefinition shroomBackBData = bodyData.addOrReplaceChild("shroom_back_b", CubeListBuilder.create().texOffs(56, 71).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F).texOffs(52, 66).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(-2.1F, -9.2F, 2.1F, -0.80F, 0.00F, -0.30F));
        PartDefinition rightArmData = bodyData.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 26).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(-5.0F, -10.0F, 0.0F, -0.45F, 0.00F, 0.08F));
        PartDefinition rightForearmData = rightArmData.addOrReplaceChild("right_forearm", CubeListBuilder.create().texOffs(16, 26).addBox(-3.0F, 0.0F, -2.0F, 4.0F, 4.0F, 4.0F).texOffs(44, 26).addBox(-2.5F, 4.0F, -1.5F, 3.0F, 3.0F, 3.0F).texOffs(12, 53).addBox(-1.5F, 6.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition handTentacleA1Data = rightForearmData.addOrReplaceChild("hand_tentacle_a1", CubeListBuilder.create().texOffs(52, 40).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(-2.2F, 6.5F, -0.8F, 0.25F, 0.00F, 0.30F));
        PartDefinition handTentacleA2Data = handTentacleA1Data.addOrReplaceChild("hand_tentacle_a2", CubeListBuilder.create().texOffs(0, 45).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleA3Data = handTentacleA2Data.addOrReplaceChild("hand_tentacle_a3", CubeListBuilder.create().texOffs(0, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleA4Data = handTentacleA3Data.addOrReplaceChild("hand_tentacle_a4", CubeListBuilder.create().texOffs(4, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleA5Data = handTentacleA4Data.addOrReplaceChild("hand_tentacle_a5", CubeListBuilder.create().texOffs(8, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleA6Data = handTentacleA5Data.addOrReplaceChild("hand_tentacle_a6", CubeListBuilder.create().texOffs(12, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleA7Data = handTentacleA6Data.addOrReplaceChild("hand_tentacle_a7", CubeListBuilder.create().texOffs(16, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleA8Data = handTentacleA7Data.addOrReplaceChild("hand_tentacle_a8", CubeListBuilder.create().texOffs(20, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleB1Data = rightForearmData.addOrReplaceChild("hand_tentacle_b1", CubeListBuilder.create().texOffs(8, 45).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(-0.4F, 6.5F, -0.6F, 0.10F, 0.00F, -0.30F));
        PartDefinition handTentacleB2Data = handTentacleB1Data.addOrReplaceChild("hand_tentacle_b2", CubeListBuilder.create().texOffs(16, 45).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleB3Data = handTentacleB2Data.addOrReplaceChild("hand_tentacle_b3", CubeListBuilder.create().texOffs(24, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleB4Data = handTentacleB3Data.addOrReplaceChild("hand_tentacle_b4", CubeListBuilder.create().texOffs(28, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleB5Data = handTentacleB4Data.addOrReplaceChild("hand_tentacle_b5", CubeListBuilder.create().texOffs(32, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleB6Data = handTentacleB5Data.addOrReplaceChild("hand_tentacle_b6", CubeListBuilder.create().texOffs(36, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleB7Data = handTentacleB6Data.addOrReplaceChild("hand_tentacle_b7", CubeListBuilder.create().texOffs(40, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleB8Data = handTentacleB7Data.addOrReplaceChild("hand_tentacle_b8", CubeListBuilder.create().texOffs(44, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleC1Data = rightForearmData.addOrReplaceChild("hand_tentacle_c1", CubeListBuilder.create().texOffs(24, 45).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(-1.3F, 6.5F, 1.0F, -0.25F, 0.00F, 0.05F));
        PartDefinition handTentacleC2Data = handTentacleC1Data.addOrReplaceChild("hand_tentacle_c2", CubeListBuilder.create().texOffs(32, 45).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleC3Data = handTentacleC2Data.addOrReplaceChild("hand_tentacle_c3", CubeListBuilder.create().texOffs(48, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleC4Data = handTentacleC3Data.addOrReplaceChild("hand_tentacle_c4", CubeListBuilder.create().texOffs(52, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleC5Data = handTentacleC4Data.addOrReplaceChild("hand_tentacle_c5", CubeListBuilder.create().texOffs(56, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleC6Data = handTentacleC5Data.addOrReplaceChild("hand_tentacle_c6", CubeListBuilder.create().texOffs(60, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleC7Data = handTentacleC6Data.addOrReplaceChild("hand_tentacle_c7", CubeListBuilder.create().texOffs(0, 60).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleC8Data = handTentacleC7Data.addOrReplaceChild("hand_tentacle_c8", CubeListBuilder.create().texOffs(4, 60).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition leftArmData = bodyData.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 16).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offsetAndRotation(5.0F, -10.0F, 0.0F, -0.30F, 0.00F, -0.08F));
        PartDefinition leftForearmData = leftArmData.addOrReplaceChild("left_forearm", CubeListBuilder.create().texOffs(48, 16).addBox(-1.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition neckStumpData = bodyData.addOrReplaceChild("neck_stump", CubeListBuilder.create().texOffs(0, 35).addBox(-2.5F, -1.5F, -2.0F, 5.0F, 1.5F, 4.0F).texOffs(60, 66).addBox(-0.8F, -2.5F, -0.8F, 1.5F, 1.5F, 1.5F),
                PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition neckFeelerA1Data = bodyData.addOrReplaceChild("neck_feeler_a1", CubeListBuilder.create().texOffs(40, 45).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.4F, 2.0F),
                PartPose.offsetAndRotation(-1.5F, -12.2F, -0.8F, -0.15F, 0.00F, 0.35F));
        PartDefinition neckFeelerA2Data = neckFeelerA1Data.addOrReplaceChild("neck_feeler_a2", CubeListBuilder.create().texOffs(8, 60).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerA3Data = neckFeelerA2Data.addOrReplaceChild("neck_feeler_a3", CubeListBuilder.create().texOffs(12, 60).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerA4Data = neckFeelerA3Data.addOrReplaceChild("neck_feeler_a4", CubeListBuilder.create().texOffs(16, 60).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerA5Data = neckFeelerA4Data.addOrReplaceChild("neck_feeler_a5", CubeListBuilder.create().texOffs(20, 60).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerA6Data = neckFeelerA5Data.addOrReplaceChild("neck_feeler_a6", CubeListBuilder.create().texOffs(24, 60).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerA7Data = neckFeelerA6Data.addOrReplaceChild("neck_feeler_a7", CubeListBuilder.create().texOffs(28, 60).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerA8Data = neckFeelerA7Data.addOrReplaceChild("neck_feeler_a8", CubeListBuilder.create().texOffs(32, 60).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerB1Data = bodyData.addOrReplaceChild("neck_feeler_b1", CubeListBuilder.create().texOffs(48, 45).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.4F, 2.0F),
                PartPose.offsetAndRotation(1.4F, -12.2F, -0.6F, -0.10F, 0.00F, -0.40F));
        PartDefinition neckFeelerB2Data = neckFeelerB1Data.addOrReplaceChild("neck_feeler_b2", CubeListBuilder.create().texOffs(36, 60).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerB3Data = neckFeelerB2Data.addOrReplaceChild("neck_feeler_b3", CubeListBuilder.create().texOffs(40, 60).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerB4Data = neckFeelerB3Data.addOrReplaceChild("neck_feeler_b4", CubeListBuilder.create().texOffs(44, 60).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerB5Data = neckFeelerB4Data.addOrReplaceChild("neck_feeler_b5", CubeListBuilder.create().texOffs(48, 60).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerB6Data = neckFeelerB5Data.addOrReplaceChild("neck_feeler_b6", CubeListBuilder.create().texOffs(52, 60).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerB7Data = neckFeelerB6Data.addOrReplaceChild("neck_feeler_b7", CubeListBuilder.create().texOffs(56, 60).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerB8Data = neckFeelerB7Data.addOrReplaceChild("neck_feeler_b8", CubeListBuilder.create().texOffs(60, 60).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerC1Data = bodyData.addOrReplaceChild("neck_feeler_c1", CubeListBuilder.create().texOffs(56, 45).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.4F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -12.2F, 0.8F, 0.25F, 0.00F, 0.05F));
        PartDefinition neckFeelerC2Data = neckFeelerC1Data.addOrReplaceChild("neck_feeler_c2", CubeListBuilder.create().texOffs(0, 63).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerC3Data = neckFeelerC2Data.addOrReplaceChild("neck_feeler_c3", CubeListBuilder.create().texOffs(4, 63).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerC4Data = neckFeelerC3Data.addOrReplaceChild("neck_feeler_c4", CubeListBuilder.create().texOffs(8, 63).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerC5Data = neckFeelerC4Data.addOrReplaceChild("neck_feeler_c5", CubeListBuilder.create().texOffs(12, 63).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerC6Data = neckFeelerC5Data.addOrReplaceChild("neck_feeler_c6", CubeListBuilder.create().texOffs(16, 63).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerC7Data = neckFeelerC6Data.addOrReplaceChild("neck_feeler_c7", CubeListBuilder.create().texOffs(20, 63).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerC8Data = neckFeelerC7Data.addOrReplaceChild("neck_feeler_c8", CubeListBuilder.create().texOffs(24, 63).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerD1Data = bodyData.addOrReplaceChild("neck_feeler_d1", CubeListBuilder.create().texOffs(0, 49).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.4F, 2.0F),
                PartPose.offsetAndRotation(-0.6F, -12.2F, -1.4F, -0.45F, 0.00F, 0.10F));
        PartDefinition neckFeelerD2Data = neckFeelerD1Data.addOrReplaceChild("neck_feeler_d2", CubeListBuilder.create().texOffs(28, 63).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerD3Data = neckFeelerD2Data.addOrReplaceChild("neck_feeler_d3", CubeListBuilder.create().texOffs(32, 63).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerD4Data = neckFeelerD3Data.addOrReplaceChild("neck_feeler_d4", CubeListBuilder.create().texOffs(36, 63).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerD5Data = neckFeelerD4Data.addOrReplaceChild("neck_feeler_d5", CubeListBuilder.create().texOffs(40, 63).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerD6Data = neckFeelerD5Data.addOrReplaceChild("neck_feeler_d6", CubeListBuilder.create().texOffs(44, 63).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerD7Data = neckFeelerD6Data.addOrReplaceChild("neck_feeler_d7", CubeListBuilder.create().texOffs(48, 63).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerD8Data = neckFeelerD7Data.addOrReplaceChild("neck_feeler_d8", CubeListBuilder.create().texOffs(52, 63).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerE1Data = bodyData.addOrReplaceChild("neck_feeler_e1", CubeListBuilder.create().texOffs(8, 49).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.4F, 2.0F),
                PartPose.offsetAndRotation(0.9F, -12.2F, 1.0F, 0.35F, 0.00F, -0.20F));
        PartDefinition neckFeelerE2Data = neckFeelerE1Data.addOrReplaceChild("neck_feeler_e2", CubeListBuilder.create().texOffs(56, 63).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerE3Data = neckFeelerE2Data.addOrReplaceChild("neck_feeler_e3", CubeListBuilder.create().texOffs(60, 63).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerE4Data = neckFeelerE3Data.addOrReplaceChild("neck_feeler_e4", CubeListBuilder.create().texOffs(0, 66).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerE5Data = neckFeelerE4Data.addOrReplaceChild("neck_feeler_e5", CubeListBuilder.create().texOffs(4, 66).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerE6Data = neckFeelerE5Data.addOrReplaceChild("neck_feeler_e6", CubeListBuilder.create().texOffs(8, 66).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerE7Data = neckFeelerE6Data.addOrReplaceChild("neck_feeler_e7", CubeListBuilder.create().texOffs(12, 66).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition neckFeelerE8Data = neckFeelerE7Data.addOrReplaceChild("neck_feeler_e8", CubeListBuilder.create().texOffs(16, 66).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        return LayerDefinition.create(modelData, 64, 128);
    }

    @Override
    public void setupAnim(HeadlessEntity entity, float limbAngle, float limbDistance,
                          float age, float headYaw, float headPitch) {
        float attack = entity.getAggroAnim(age - entity.tickCount); // 0~1, 부드럽게 올라가고 내려감
        float strike = attack;
        float hurt = entity.hurtTime > 0 ? entity.hurtTime / 10.0F : 0.0F;
        float death = Math.min(1.0F, entity.deathTime / 20.0F);
        float swing = this.attackTime;
        float grab = 0.0F;
        float clash = 0.0F;
        float crouch = entity.getCrouch(age - entity.tickCount);
        float air = entity.getAir(age - entity.tickCount);
        float hold = entity.getHold(age - entity.tickCount);
        float fall = entity.getFall(age - entity.tickCount);
        strike = Math.max(strike, Math.max(air, hold) * 1.2F);   // 목 촉수가 앞으로 뻗음
        this.ribsR.yRot = (-(0.35F+Mth.sin(age*0.12F)*0.1F+Math.abs(Mth.sin(limbAngle*0.6662F))*0.15F*limbDistance+attack*0.45F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.7F))-grab*0.8F;
        this.ribsL.yRot = (0.35F+Mth.sin(age*0.12F)*0.1F+Math.abs(Mth.sin(limbAngle*0.6662F))*0.15F*limbDistance+attack*0.45F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.7F)+grab*0.8F;
        this.shroomWoundA.yScale = 1.0F+Mth.sin(age*0.09F)*0.06F+Math.abs(Mth.sin(limbAngle*0.6662F))*0.12F*limbDistance;
        this.shroomWoundB.yScale = 1.0F+Mth.sin(age*0.1F+1.0F)*0.06F+Math.abs(Mth.sin(limbAngle*0.6662F))*0.12F*limbDistance;
        this.body.xRot = ((0.22F+Mth.sin(age*0.05F)*0.03F+Math.abs(Mth.sin(limbAngle*0.5F))*0.06F*limbDistance-Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.3F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.6F)*((1.0F-crouch)*(1.0F-air)*(1.0F-hold)*(1.0F-fall))+crouch*0.6F+air*0.8F+hold*0.4F)*(1.0F-Math.min(1.0F,fall*8.0F))+(1.450F+(-0.300F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.000F)/0.300F))+(0.800F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.300F)/0.250F))+(-1.050F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.550F)/0.250F))+(-0.650F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.800F)/0.200F)))*Math.min(1.0F,fall*8.0F);
        this.body.yRot = (Mth.sin(limbAngle*0.5F-0.4F)*0.18F*limbDistance+Mth.sin(age*0.027F)*0.12F)*((1.0F-crouch)*(1.0F-air)*(1.0F-hold)*(1.0F-fall));
        this.body.zRot = (Mth.sin(limbAngle*0.5F)*0.2F*limbDistance+Mth.sin(age*0.045F)*0.05F)*((1.0F-crouch)*(1.0F-air)*(1.0F-hold)*(1.0F-fall))+hold*Mth.sin(age*1.7F)*0.06F+crouch*Mth.sin(age*2.3F)*0.03F+fall*(1.0F-fall)*Mth.sin(age*0.9F)*0.12F;
        this.body.y = (12.0F+crouch*3.0F)*(1.0F-Math.min(1.0F,fall*8.0F))+(21.000F+(-2.000F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.000F)/0.300F))+(-5.500F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.300F)/0.250F))+(-1.000F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.550F)/0.250F))+(-0.500F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.800F)/0.200F)))*Math.min(1.0F,fall*8.0F);
        this.rightArm.xRot = ((attack*(-1.3F)+(1.0F-attack)*(-0.55F+Mth.sin(age*0.05F)*0.15F+Mth.sin(limbAngle*0.5F+Mth.PI-0.7F)*0.4F*limbDistance)-Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*1.4F)*((1.0F-crouch)*(1.0F-air)*(1.0F-hold)*(1.0F-fall))+crouch*0.95F+air*(-2.75F)+hold*(-1.45F))*(1.0F-Math.min(1.0F,fall*8.0F))+(-2.050F+(0.900F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.000F)/0.300F))+(-1.000F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.300F)/0.250F))+(1.350F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.550F)/0.250F))+(0.550F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.800F)/0.200F)))*Math.min(1.0F,fall*8.0F);
        this.rightArm.zRot = (0.15F+Mth.sin(age*0.06F)*0.1F)*((1.0F-crouch)*(1.0F-air)*(1.0F-hold)*(1.0F-fall))+crouch*0.25F+air*0.75F-hold*0.5F;
        this.leftArm.xRot = ((attack*(-1.3F)+(1.0F-attack)*(-0.4F+Mth.sin(age*0.05F+1.6F)*0.15F+Mth.sin(limbAngle*0.5F-0.7F)*0.4F*limbDistance)-Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.8F)*((1.0F-crouch)*(1.0F-air)*(1.0F-hold)*(1.0F-fall))+crouch*0.95F+air*(-2.6F)+hold*(-1.5F))*(1.0F-Math.min(1.0F,fall*8.0F))+(-2.050F+(0.900F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.000F)/0.300F))+(-1.000F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.300F)/0.250F))+(1.350F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.550F)/0.250F))+(0.550F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.800F)/0.200F)))*Math.min(1.0F,fall*8.0F);
        this.leftArm.zRot = (-0.15F-Mth.sin(age*0.06F+1.0F)*0.1F)*((1.0F-crouch)*(1.0F-air)*(1.0F-hold)*(1.0F-fall))-crouch*0.25F-air*0.75F+hold*0.5F;
        this.rightLeg.xRot = (Mth.sin(limbAngle*0.5F)*0.8F*limbDistance*((1.0F-crouch)*(1.0F-air)*(1.0F-hold)*(1.0F-fall))-crouch*0.8F+air*0.95F+hold*(-0.25F))*(1.0F-Math.min(1.0F,fall*8.0F))+(1.450F+(-0.300F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.000F)/0.300F))+(-0.800F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.300F)/0.250F))+(-0.800F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.550F)/0.250F))+(0.450F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.800F)/0.200F)))*Math.min(1.0F,fall*8.0F);
        this.rightLeg.zRot = crouch*0.22F+air*0.15F;
        this.rightLeg.y = (12.0F+crouch*3.0F)*(1.0F-Math.min(1.0F,fall*8.0F))+(21.000F+(-2.000F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.000F)/0.300F))+(-5.500F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.300F)/0.250F))+(-1.000F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.550F)/0.250F))+(-0.500F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.800F)/0.200F)))*Math.min(1.0F,fall*8.0F);
        this.leftLeg.xRot = (Mth.sin(limbAngle*0.5F+Mth.PI)*0.8F*limbDistance*((1.0F-crouch)*(1.0F-air)*(1.0F-hold)*(1.0F-fall))-crouch*0.8F+air*0.55F+hold*0.2F)*(1.0F-Math.min(1.0F,fall*8.0F))+(1.450F+(-0.300F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.000F)/0.300F))+(-0.900F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.300F)/0.250F))+(-0.450F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.550F)/0.250F))+(0.200F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.800F)/0.200F)))*Math.min(1.0F,fall*8.0F);
        this.leftLeg.zRot = -crouch*0.22F-air*0.15F;
        this.leftLeg.y = (12.0F+crouch*3.0F)*(1.0F-Math.min(1.0F,fall*8.0F))+(21.000F+(-2.000F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.000F)/0.300F))+(-5.500F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.300F)/0.250F))+(-1.000F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.550F)/0.250F))+(-0.500F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.800F)/0.200F)))*Math.min(1.0F,fall*8.0F);
        this.rightForearm.xRot = (-0.25F-Math.max(0.0F,Mth.sin(limbAngle*0.5F))*0.3F*limbDistance-crouch*0.6F-hold*0.7F)*(1.0F-Math.min(1.0F,fall*8.0F))+(-1.000F+(1.000F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.000F)/0.300F))+(-0.200F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.550F)/0.250F))+(0.050F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.800F)/0.200F)))*Math.min(1.0F,fall*8.0F);
        this.leftForearm.xRot = (-0.25F-Math.max(0.0F,-Mth.sin(limbAngle*0.5F))*0.3F*limbDistance-crouch*0.6F-hold*0.7F)*(1.0F-Math.min(1.0F,fall*8.0F))+(-1.000F+(1.000F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.000F)/0.300F))+(-0.200F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.550F)/0.250F))+(0.050F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.800F)/0.200F)))*Math.min(1.0F,fall*8.0F);
        this.rightShin.xRot = (Math.max(0.0F,-Mth.sin(limbAngle*0.5F))*0.7F*limbDistance+crouch*1.4F+air*0.9F)*(1.0F-Math.min(1.0F,fall*8.0F))+(0.000F+(0.050F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.000F)/0.300F))+(0.200F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.300F)/0.250F))+(0.500F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.550F)/0.250F))+(-0.750F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.800F)/0.200F)))*Math.min(1.0F,fall*8.0F);
        this.leftShin.xRot = (Math.max(0.0F,Mth.sin(limbAngle*0.5F))*0.7F*limbDistance+crouch*1.4F+air*0.5F)*(1.0F-Math.min(1.0F,fall*8.0F))+(0.000F+(0.050F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.000F)/0.300F))+(0.150F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.300F)/0.250F))+(0.250F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.550F)/0.250F))+(-0.450F)*Math.min(1.0F,Math.max(0.0F,((1.0F-fall)-0.800F)/0.200F)))*Math.min(1.0F,fall*8.0F);
        { // wound_tendril_a: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] woundTendrilASegs = {this.woundTendrilA2, this.woundTendrilA3, this.woundTendrilA4, this.woundTendrilA5, this.woundTendrilA6, this.woundTendrilA7};
            float tw = twitch(age, 0.00F) * 0.50F;
            for (int i = 0; i < woundTendrilASegs.length; i++) {
                float f = (i + 1) / (float) woundTendrilASegs.length;
                float wave = Mth.sin(age * 0.144F - i * 0.55F + 0.00F);
                float live = (0.20F + (0.60F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * -1.00F * f) * 0.667F;
                woundTendrilASegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                woundTendrilASegs[i].zRot = 0.16F * f * Mth.cos(age * 0.101F - i * 0.55F + 0.00F);
            }
            this.woundTendrilA1.xRot = -1.10F + Mth.sin(age * 0.072F + 0.00F) * 0.1F + tw * 0.05F;
            this.woundTendrilA1.zRot = 0.35F + Mth.cos(age * 0.058F + 0.00F) * 0.08F;
        }
        { // wound_tendril_b: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] woundTendrilBSegs = {this.woundTendrilB2, this.woundTendrilB3, this.woundTendrilB4, this.woundTendrilB5, this.woundTendrilB6};
            float tw = twitch(age, 2.20F) * 0.50F;
            for (int i = 0; i < woundTendrilBSegs.length; i++) {
                float f = (i + 1) / (float) woundTendrilBSegs.length;
                float wave = Mth.sin(age * 0.153F - i * 0.55F + 2.20F);
                float live = (0.20F + (0.55F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * -1.00F * f) * 0.800F;
                woundTendrilBSegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                woundTendrilBSegs[i].zRot = 0.16F * f * Mth.cos(age * 0.107F - i * 0.55F + 2.20F);
            }
            this.woundTendrilB1.xRot = -0.70F + Mth.sin(age * 0.077F + 2.20F) * 0.1F + tw * 0.05F;
            this.woundTendrilB1.zRot = -0.45F + Mth.cos(age * 0.061F + 2.20F) * 0.08F;
        }
        { // back_tentacle_a: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] backTentacleASegs = {this.backTentacleA2, this.backTentacleA3, this.backTentacleA4, this.backTentacleA5, this.backTentacleA6, this.backTentacleA7, this.backTentacleA8, this.backTentacleA9, this.backTentacleA10};
            float tw = twitch(age, 1.10F) * 0.50F;
            for (int i = 0; i < backTentacleASegs.length; i++) {
                float f = (i + 1) / (float) backTentacleASegs.length;
                float wave = Mth.sin(age * 0.090F - i * 0.55F + 1.10F);
                float live = (-0.16F + (0.40F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.90F * f) * 0.444F;
                backTentacleASegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                backTentacleASegs[i].zRot = 0.16F * f * Mth.cos(age * 0.063F - i * 0.55F + 1.10F);
            }
            this.backTentacleA1.xRot = 2.45F + Mth.sin(age * 0.045F + 1.10F) * 0.1F + tw * 0.05F;
            this.backTentacleA1.zRot = 0.45F + Mth.cos(age * 0.036F + 1.10F) * 0.08F;
        }
        { // back_tentacle_b: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] backTentacleBSegs = {this.backTentacleB2, this.backTentacleB3, this.backTentacleB4, this.backTentacleB5, this.backTentacleB6, this.backTentacleB7, this.backTentacleB8};
            float tw = twitch(age, 3.30F) * 0.50F;
            for (int i = 0; i < backTentacleBSegs.length; i++) {
                float f = (i + 1) / (float) backTentacleBSegs.length;
                float wave = Mth.sin(age * 0.099F - i * 0.55F + 3.30F);
                float live = (-0.18F + (0.42F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.90F * f) * 0.571F;
                backTentacleBSegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                backTentacleBSegs[i].zRot = 0.16F * f * Mth.cos(age * 0.069F - i * 0.55F + 3.30F);
            }
            this.backTentacleB1.xRot = 2.35F + Mth.sin(age * 0.050F + 3.30F) * 0.1F + tw * 0.05F;
            this.backTentacleB1.zRot = -0.50F + Mth.cos(age * 0.040F + 3.30F) * 0.08F;
        }
        { // hand_tentacle_a: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] handTentacleASegs = {this.handTentacleA2, this.handTentacleA3, this.handTentacleA4, this.handTentacleA5, this.handTentacleA6, this.handTentacleA7, this.handTentacleA8};
            float tw = twitch(age, 0.00F) * 0.50F;
            for (int i = 0; i < handTentacleASegs.length; i++) {
                float f = (i + 1) / (float) handTentacleASegs.length;
                float wave = Mth.sin(age * 0.153F - i * 0.55F + 0.00F);
                float live = (0.15F + (0.65F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.60F * f) * 0.571F;
                handTentacleASegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                handTentacleASegs[i].zRot = 0.16F * f * Mth.cos(age * 0.107F - i * 0.55F + 0.00F);
            }
            this.handTentacleA1.xRot = 0.25F + Mth.sin(age * 0.077F + 0.00F) * 0.1F + tw * 0.05F;
            this.handTentacleA1.zRot = 0.30F + Mth.cos(age * 0.061F + 0.00F) * 0.08F;
        }
        { // hand_tentacle_b: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] handTentacleBSegs = {this.handTentacleB2, this.handTentacleB3, this.handTentacleB4, this.handTentacleB5, this.handTentacleB6, this.handTentacleB7, this.handTentacleB8};
            float tw = twitch(age, 1.30F) * 0.50F;
            for (int i = 0; i < handTentacleBSegs.length; i++) {
                float f = (i + 1) / (float) handTentacleBSegs.length;
                float wave = Mth.sin(age * 0.153F - i * 0.55F + 1.30F);
                float live = (0.15F + (0.65F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.60F * f) * 0.571F;
                handTentacleBSegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                handTentacleBSegs[i].zRot = 0.16F * f * Mth.cos(age * 0.107F - i * 0.55F + 1.30F);
            }
            this.handTentacleB1.xRot = 0.10F + Mth.sin(age * 0.077F + 1.30F) * 0.1F + tw * 0.05F;
            this.handTentacleB1.zRot = -0.30F + Mth.cos(age * 0.061F + 1.30F) * 0.08F;
        }
        { // hand_tentacle_c: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] handTentacleCSegs = {this.handTentacleC2, this.handTentacleC3, this.handTentacleC4, this.handTentacleC5, this.handTentacleC6, this.handTentacleC7, this.handTentacleC8};
            float tw = twitch(age, 2.60F) * 0.50F;
            for (int i = 0; i < handTentacleCSegs.length; i++) {
                float f = (i + 1) / (float) handTentacleCSegs.length;
                float wave = Mth.sin(age * 0.153F - i * 0.55F + 2.60F);
                float live = (0.15F + (0.65F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.60F * f) * 0.571F;
                handTentacleCSegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                handTentacleCSegs[i].zRot = 0.16F * f * Mth.cos(age * 0.107F - i * 0.55F + 2.60F);
            }
            this.handTentacleC1.xRot = -0.25F + Mth.sin(age * 0.077F + 2.60F) * 0.1F + tw * 0.05F;
            this.handTentacleC1.zRot = 0.05F + Mth.cos(age * 0.061F + 2.60F) * 0.08F;
        }
        { // neck_feeler_a: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] neckFeelerASegs = {this.neckFeelerA2, this.neckFeelerA3, this.neckFeelerA4, this.neckFeelerA5, this.neckFeelerA6, this.neckFeelerA7, this.neckFeelerA8};
            float tw = twitch(age, 0.00F) * 0.50F;
            for (int i = 0; i < neckFeelerASegs.length; i++) {
                float f = (i + 1) / (float) neckFeelerASegs.length;
                float wave = Mth.sin(age * 0.108F - i * 0.55F + 0.00F);
                float live = (0.10F + (0.50F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * -0.90F * f) * 0.571F;
                neckFeelerASegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                neckFeelerASegs[i].zRot = 0.16F * f * Mth.cos(age * 0.076F - i * 0.55F + 0.00F);
            }
            this.neckFeelerA1.xRot = -0.15F + Mth.sin(age * 0.054F + 0.00F) * 0.1F + tw * 0.05F;
            this.neckFeelerA1.zRot = 0.35F + Mth.cos(age * 0.043F + 0.00F) * 0.08F;
        }
        { // neck_feeler_b: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] neckFeelerBSegs = {this.neckFeelerB2, this.neckFeelerB3, this.neckFeelerB4, this.neckFeelerB5, this.neckFeelerB6, this.neckFeelerB7, this.neckFeelerB8};
            float tw = twitch(age, 1.20F) * 0.50F;
            for (int i = 0; i < neckFeelerBSegs.length; i++) {
                float f = (i + 1) / (float) neckFeelerBSegs.length;
                float wave = Mth.sin(age * 0.108F - i * 0.55F + 1.20F);
                float live = (0.10F + (0.50F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * -0.90F * f) * 0.571F;
                neckFeelerBSegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                neckFeelerBSegs[i].zRot = 0.16F * f * Mth.cos(age * 0.076F - i * 0.55F + 1.20F);
            }
            this.neckFeelerB1.xRot = -0.10F + Mth.sin(age * 0.054F + 1.20F) * 0.1F + tw * 0.05F;
            this.neckFeelerB1.zRot = -0.40F + Mth.cos(age * 0.043F + 1.20F) * 0.08F;
        }
        { // neck_feeler_c: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] neckFeelerCSegs = {this.neckFeelerC2, this.neckFeelerC3, this.neckFeelerC4, this.neckFeelerC5, this.neckFeelerC6, this.neckFeelerC7, this.neckFeelerC8};
            float tw = twitch(age, 2.40F) * 0.50F;
            for (int i = 0; i < neckFeelerCSegs.length; i++) {
                float f = (i + 1) / (float) neckFeelerCSegs.length;
                float wave = Mth.sin(age * 0.108F - i * 0.55F + 2.40F);
                float live = (0.10F + (0.50F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * -0.90F * f) * 0.571F;
                neckFeelerCSegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                neckFeelerCSegs[i].zRot = 0.16F * f * Mth.cos(age * 0.076F - i * 0.55F + 2.40F);
            }
            this.neckFeelerC1.xRot = 0.25F + Mth.sin(age * 0.054F + 2.40F) * 0.1F + tw * 0.05F;
            this.neckFeelerC1.zRot = 0.05F + Mth.cos(age * 0.043F + 2.40F) * 0.08F;
        }
        { // neck_feeler_d: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] neckFeelerDSegs = {this.neckFeelerD2, this.neckFeelerD3, this.neckFeelerD4, this.neckFeelerD5, this.neckFeelerD6, this.neckFeelerD7, this.neckFeelerD8};
            float tw = twitch(age, 3.60F) * 0.50F;
            for (int i = 0; i < neckFeelerDSegs.length; i++) {
                float f = (i + 1) / (float) neckFeelerDSegs.length;
                float wave = Mth.sin(age * 0.108F - i * 0.55F + 3.60F);
                float live = (0.10F + (0.50F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * -0.90F * f) * 0.571F;
                neckFeelerDSegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                neckFeelerDSegs[i].zRot = 0.16F * f * Mth.cos(age * 0.076F - i * 0.55F + 3.60F);
            }
            this.neckFeelerD1.xRot = -0.45F + Mth.sin(age * 0.054F + 3.60F) * 0.1F + tw * 0.05F;
            this.neckFeelerD1.zRot = 0.10F + Mth.cos(age * 0.043F + 3.60F) * 0.08F;
        }
        { // neck_feeler_e: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] neckFeelerESegs = {this.neckFeelerE2, this.neckFeelerE3, this.neckFeelerE4, this.neckFeelerE5, this.neckFeelerE6, this.neckFeelerE7, this.neckFeelerE8};
            float tw = twitch(age, 4.80F) * 0.50F;
            for (int i = 0; i < neckFeelerESegs.length; i++) {
                float f = (i + 1) / (float) neckFeelerESegs.length;
                float wave = Mth.sin(age * 0.108F - i * 0.55F + 4.80F);
                float live = (0.10F + (0.50F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * -0.90F * f) * 0.571F;
                neckFeelerESegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                neckFeelerESegs[i].zRot = 0.16F * f * Mth.cos(age * 0.076F - i * 0.55F + 4.80F);
            }
            this.neckFeelerE1.xRot = 0.35F + Mth.sin(age * 0.054F + 4.80F) * 0.1F + tw * 0.05F;
            this.neckFeelerE1.zRot = -0.20F + Mth.cos(age * 0.043F + 4.80F) * 0.08F;
        }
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
