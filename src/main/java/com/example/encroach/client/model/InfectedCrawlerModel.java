package com.example.encroach.client.model;

import com.example.encroach.entity.infected.InfectedCrawlerEntity;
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
 * 감염 인간 변종 crawler 모델 (텍스처 64x128).
 * Blockbench 에서 "Java Entity (Mojang mappings)"로 내보낸 코드의 createBodyLayer() 로
 * 교체할 수 있습니다. 부위 이름을 똑같이 맞추면 아래 애니메이션(setupAnim)도 그대로 작동합니다.
 */
public class InfectedCrawlerModel extends EntityModel<InfectedCrawlerEntity> {
    private final ModelPart root;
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
    private final ModelPart rightArm;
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
    private final ModelPart waistStump;
    private final ModelPart waistGutA1;
    private final ModelPart waistGutA2;
    private final ModelPart waistGutA3;
    private final ModelPart waistGutA4;
    private final ModelPart waistGutA5;
    private final ModelPart waistGutA6;
    private final ModelPart waistGutB1;
    private final ModelPart waistGutB2;
    private final ModelPart waistGutB3;
    private final ModelPart waistGutB4;
    private final ModelPart waistGutB5;
    private final ModelPart waistGutB6;

    public InfectedCrawlerModel(ModelPart root) {
        this.root = root;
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
        this.head = this.body.getChild("head");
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
        this.rightArm = this.body.getChild("right_arm");
        this.handTentacleA1 = this.rightArm.getChild("hand_tentacle_a1");
        this.handTentacleA2 = this.handTentacleA1.getChild("hand_tentacle_a2");
        this.handTentacleA3 = this.handTentacleA2.getChild("hand_tentacle_a3");
        this.handTentacleA4 = this.handTentacleA3.getChild("hand_tentacle_a4");
        this.handTentacleA5 = this.handTentacleA4.getChild("hand_tentacle_a5");
        this.handTentacleA6 = this.handTentacleA5.getChild("hand_tentacle_a6");
        this.handTentacleA7 = this.handTentacleA6.getChild("hand_tentacle_a7");
        this.handTentacleA8 = this.handTentacleA7.getChild("hand_tentacle_a8");
        this.handTentacleB1 = this.rightArm.getChild("hand_tentacle_b1");
        this.handTentacleB2 = this.handTentacleB1.getChild("hand_tentacle_b2");
        this.handTentacleB3 = this.handTentacleB2.getChild("hand_tentacle_b3");
        this.handTentacleB4 = this.handTentacleB3.getChild("hand_tentacle_b4");
        this.handTentacleB5 = this.handTentacleB4.getChild("hand_tentacle_b5");
        this.handTentacleB6 = this.handTentacleB5.getChild("hand_tentacle_b6");
        this.handTentacleB7 = this.handTentacleB6.getChild("hand_tentacle_b7");
        this.handTentacleB8 = this.handTentacleB7.getChild("hand_tentacle_b8");
        this.handTentacleC1 = this.rightArm.getChild("hand_tentacle_c1");
        this.handTentacleC2 = this.handTentacleC1.getChild("hand_tentacle_c2");
        this.handTentacleC3 = this.handTentacleC2.getChild("hand_tentacle_c3");
        this.handTentacleC4 = this.handTentacleC3.getChild("hand_tentacle_c4");
        this.handTentacleC5 = this.handTentacleC4.getChild("hand_tentacle_c5");
        this.handTentacleC6 = this.handTentacleC5.getChild("hand_tentacle_c6");
        this.handTentacleC7 = this.handTentacleC6.getChild("hand_tentacle_c7");
        this.handTentacleC8 = this.handTentacleC7.getChild("hand_tentacle_c8");
        this.leftArm = this.body.getChild("left_arm");
        this.waistStump = this.body.getChild("waist_stump");
        this.waistGutA1 = this.body.getChild("waist_gut_a1");
        this.waistGutA2 = this.waistGutA1.getChild("waist_gut_a2");
        this.waistGutA3 = this.waistGutA2.getChild("waist_gut_a3");
        this.waistGutA4 = this.waistGutA3.getChild("waist_gut_a4");
        this.waistGutA5 = this.waistGutA4.getChild("waist_gut_a5");
        this.waistGutA6 = this.waistGutA5.getChild("waist_gut_a6");
        this.waistGutB1 = this.body.getChild("waist_gut_b1");
        this.waistGutB2 = this.waistGutB1.getChild("waist_gut_b2");
        this.waistGutB3 = this.waistGutB2.getChild("waist_gut_b3");
        this.waistGutB4 = this.waistGutB3.getChild("waist_gut_b4");
        this.waistGutB5 = this.waistGutB4.getChild("waist_gut_b5");
        this.waistGutB6 = this.waistGutB5.getChild("waist_gut_b6");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition r = modelData.getRoot();
        PartDefinition bodyData = r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -12.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 21.8F, 6.0F, 1.52F, 0.00F, 0.00F));
        PartDefinition woundTendrilA1Data = bodyData.addOrReplaceChild("wound_tendril_a1", CubeListBuilder.create().texOffs(0, 44).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(-0.8F, -7.0F, -1.6F, -1.10F, 0.00F, 0.35F));
        PartDefinition woundTendrilA2Data = woundTendrilA1Data.addOrReplaceChild("wound_tendril_a2", CubeListBuilder.create().texOffs(20, 56).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition woundTendrilA3Data = woundTendrilA2Data.addOrReplaceChild("wound_tendril_a3", CubeListBuilder.create().texOffs(24, 56).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition woundTendrilA4Data = woundTendrilA3Data.addOrReplaceChild("wound_tendril_a4", CubeListBuilder.create().texOffs(28, 56).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition woundTendrilA5Data = woundTendrilA4Data.addOrReplaceChild("wound_tendril_a5", CubeListBuilder.create().texOffs(32, 56).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition woundTendrilA6Data = woundTendrilA5Data.addOrReplaceChild("wound_tendril_a6", CubeListBuilder.create().texOffs(36, 56).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition woundTendrilA7Data = woundTendrilA6Data.addOrReplaceChild("wound_tendril_a7", CubeListBuilder.create().texOffs(40, 56).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition woundTendrilB1Data = bodyData.addOrReplaceChild("wound_tendril_b1", CubeListBuilder.create().texOffs(44, 56).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(1.0F, -5.0F, -1.6F, -0.70F, 0.00F, -0.45F));
        PartDefinition woundTendrilB2Data = woundTendrilB1Data.addOrReplaceChild("wound_tendril_b2", CubeListBuilder.create().texOffs(48, 56).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition woundTendrilB3Data = woundTendrilB2Data.addOrReplaceChild("wound_tendril_b3", CubeListBuilder.create().texOffs(52, 56).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition woundTendrilB4Data = woundTendrilB3Data.addOrReplaceChild("wound_tendril_b4", CubeListBuilder.create().texOffs(56, 56).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition woundTendrilB5Data = woundTendrilB4Data.addOrReplaceChild("wound_tendril_b5", CubeListBuilder.create().texOffs(60, 56).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition woundTendrilB6Data = woundTendrilB5Data.addOrReplaceChild("wound_tendril_b6", CubeListBuilder.create().texOffs(0, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition backTentacleA1Data = bodyData.addOrReplaceChild("back_tentacle_a1", CubeListBuilder.create().texOffs(40, 28).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(-1.0F, -10.0F, 2.5F, 2.45F, 0.00F, 0.45F));
        PartDefinition backTentacleA2Data = backTentacleA1Data.addOrReplaceChild("back_tentacle_a2", CubeListBuilder.create().texOffs(48, 28).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.16F, 0.00F, 0.00F));
        PartDefinition backTentacleA3Data = backTentacleA2Data.addOrReplaceChild("back_tentacle_a3", CubeListBuilder.create().texOffs(56, 28).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.16F, 0.00F, 0.00F));
        PartDefinition backTentacleA4Data = backTentacleA3Data.addOrReplaceChild("back_tentacle_a4", CubeListBuilder.create().texOffs(0, 35).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.16F, 0.00F, 0.00F));
        PartDefinition backTentacleA5Data = backTentacleA4Data.addOrReplaceChild("back_tentacle_a5", CubeListBuilder.create().texOffs(40, 48).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.16F, 0.00F, 0.00F));
        PartDefinition backTentacleA6Data = backTentacleA5Data.addOrReplaceChild("back_tentacle_a6", CubeListBuilder.create().texOffs(44, 48).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.16F, 0.00F, 0.00F));
        PartDefinition backTentacleA7Data = backTentacleA6Data.addOrReplaceChild("back_tentacle_a7", CubeListBuilder.create().texOffs(48, 48).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.16F, 0.00F, 0.00F));
        PartDefinition backTentacleA8Data = backTentacleA7Data.addOrReplaceChild("back_tentacle_a8", CubeListBuilder.create().texOffs(52, 48).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.16F, 0.00F, 0.00F));
        PartDefinition backTentacleA9Data = backTentacleA8Data.addOrReplaceChild("back_tentacle_a9", CubeListBuilder.create().texOffs(56, 48).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.16F, 0.00F, 0.00F));
        PartDefinition backTentacleA10Data = backTentacleA9Data.addOrReplaceChild("back_tentacle_a10", CubeListBuilder.create().texOffs(60, 48).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.16F, 0.00F, 0.00F));
        PartDefinition backTentacleB1Data = bodyData.addOrReplaceChild("back_tentacle_b1", CubeListBuilder.create().texOffs(8, 35).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(1.0F, -7.0F, 2.5F, 2.35F, 0.00F, -0.50F));
        PartDefinition backTentacleB2Data = backTentacleB1Data.addOrReplaceChild("back_tentacle_b2", CubeListBuilder.create().texOffs(16, 35).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition backTentacleB3Data = backTentacleB2Data.addOrReplaceChild("back_tentacle_b3", CubeListBuilder.create().texOffs(24, 35).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition backTentacleB4Data = backTentacleB3Data.addOrReplaceChild("back_tentacle_b4", CubeListBuilder.create().texOffs(0, 52).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition backTentacleB5Data = backTentacleB4Data.addOrReplaceChild("back_tentacle_b5", CubeListBuilder.create().texOffs(4, 52).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition backTentacleB6Data = backTentacleB5Data.addOrReplaceChild("back_tentacle_b6", CubeListBuilder.create().texOffs(8, 52).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition backTentacleB7Data = backTentacleB6Data.addOrReplaceChild("back_tentacle_b7", CubeListBuilder.create().texOffs(12, 52).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition backTentacleB8Data = backTentacleB7Data.addOrReplaceChild("back_tentacle_b8", CubeListBuilder.create().texOffs(16, 52).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition ribsRData = bodyData.addOrReplaceChild("ribs_r", CubeListBuilder.create().texOffs(8, 68).addBox(0.0F, -3.0F, -1.0F, 3.0F, 1.0F, 1.0F).texOffs(16, 68).addBox(0.0F, -1.0F, -1.0F, 3.0F, 1.0F, 1.0F).texOffs(24, 68).addBox(0.0F, 1.0F, -1.0F, 3.0F, 1.0F, 1.0F).texOffs(32, 68).addBox(0.0F, 3.0F, -1.0F, 3.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-3.5F, -8.5F, -2.0F, 0.00F, -0.35F, 0.00F));
        PartDefinition ribsLData = bodyData.addOrReplaceChild("ribs_l", CubeListBuilder.create().texOffs(40, 68).addBox(-3.0F, -3.0F, -1.0F, 3.0F, 1.0F, 1.0F).texOffs(48, 68).addBox(-3.0F, -1.0F, -1.0F, 3.0F, 1.0F, 1.0F).texOffs(56, 68).addBox(-3.0F, 1.0F, -1.0F, 3.0F, 1.0F, 1.0F).texOffs(0, 71).addBox(-3.0F, 3.0F, -1.0F, 3.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(3.5F, -8.5F, -2.0F, 0.00F, 0.35F, 0.00F));
        PartDefinition cavityData = bodyData.addOrReplaceChild("cavity", CubeListBuilder.create().texOffs(0, 28).addBox(-2.5F, -9.0F, -1.9F, 5.0F, 6.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spineData = bodyData.addOrReplaceChild("spine", CubeListBuilder.create().texOffs(8, 71).addBox(-0.5F, -11.5F, 2.0F, 1.0F, 1.0F, 1.0F).texOffs(12, 71).addBox(-0.5F, -9.9F, 2.0F, 1.0F, 1.0F, 1.0F).texOffs(16, 71).addBox(-0.5F, -8.3F, 2.0F, 1.0F, 1.0F, 1.0F).texOffs(20, 71).addBox(-0.5F, -6.7F, 2.0F, 1.0F, 1.0F, 1.0F).texOffs(24, 71).addBox(-0.5F, -5.1F, 2.0F, 1.0F, 1.0F, 1.0F).texOffs(28, 71).addBox(-0.5F, -3.5F, 2.0F, 1.0F, 1.0F, 1.0F).texOffs(32, 71).addBox(-0.5F, -1.9F, 2.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition shroomWoundAData = bodyData.addOrReplaceChild("shroom_wound_a", CubeListBuilder.create().texOffs(36, 71).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F).texOffs(32, 35).addBox(-1.5F, -3.0F, -1.5F, 3.0F, 2.0F, 3.0F).texOffs(40, 71).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-1.3F, -3.4F, -2.1F, 0.75F, 0.00F, -0.25F));
        PartDefinition shroomWoundBData = bodyData.addOrReplaceChild("shroom_wound_b", CubeListBuilder.create().texOffs(44, 71).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F).texOffs(44, 35).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 1.0F, 4.0F).texOffs(20, 52).addBox(-1.5F, -3.0F, -1.5F, 3.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(0.8F, -3.1F, -2.1F, 0.60F, 0.00F, 0.15F));
        PartDefinition shroomWoundCData = bodyData.addOrReplaceChild("shroom_wound_c", CubeListBuilder.create().texOffs(48, 71).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F).texOffs(8, 65).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(2.0F, -3.7F, -2.0F, 0.80F, 0.00F, 0.40F));
        PartDefinition shroomWoundDData = bodyData.addOrReplaceChild("shroom_wound_d", CubeListBuilder.create().texOffs(52, 71).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F).texOffs(16, 65).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(2.9F, -7.0F, -2.0F, 0.45F, 0.00F, 0.70F));
        PartDefinition shroomRibsData = bodyData.addOrReplaceChild("shroom_ribs", CubeListBuilder.create().texOffs(56, 71).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F).texOffs(24, 65).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(-0.5F, -6.6F, -1.9F, 1.00F, 0.00F, 0.00F));
        PartDefinition shroomBackAData = bodyData.addOrReplaceChild("shroom_back_a", CubeListBuilder.create().texOffs(60, 71).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F).texOffs(32, 65).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.4F, -10.9F, 2.1F, -0.70F, 0.00F, 0.20F));
        PartDefinition shroomBackBData = bodyData.addOrReplaceChild("shroom_back_b", CubeListBuilder.create().texOffs(0, 73).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F).texOffs(40, 65).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(-2.1F, -9.2F, 2.1F, -0.80F, 0.00F, -0.30F));
        PartDefinition headData = bodyData.addOrReplaceChild("head", CubeListBuilder.create().texOffs(32, 16).addBox(-4.0F, -3.5F, -4.0F, 8.0F, 3.5F, 8.0F),
                PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, -1.25F, 0.00F, 0.00F));
        PartDefinition lowerTeethData = headData.addOrReplaceChild("lower_teeth", CubeListBuilder.create().texOffs(4, 73).addBox(-3.5F, -4.5F, -3.9F, 1.0F, 1.0F, 1.0F).texOffs(8, 73).addBox(-2.3F, -4.5F, -3.9F, 1.0F, 1.0F, 1.0F).texOffs(12, 73).addBox(-1.1F, -4.5F, -3.9F, 1.0F, 1.0F, 1.0F).texOffs(16, 73).addBox(0.1F, -4.5F, -3.9F, 1.0F, 1.0F, 1.0F).texOffs(20, 73).addBox(1.3F, -4.5F, -3.9F, 1.0F, 1.0F, 1.0F).texOffs(24, 73).addBox(2.5F, -4.5F, -3.9F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition throatData = headData.addOrReplaceChild("throat", CubeListBuilder.create().texOffs(12, 28).addBox(-3.5F, -8.0F, 2.5F, 7.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition mouthTentacleA1Data = headData.addOrReplaceChild("mouth_tentacle_a1", CubeListBuilder.create().texOffs(8, 44).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(-1.8F, -4.2F, 0.5F, -2.25F, 0.00F, 0.45F));
        PartDefinition mouthTentacleA2Data = mouthTentacleA1Data.addOrReplaceChild("mouth_tentacle_a2", CubeListBuilder.create().texOffs(16, 44).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleA3Data = mouthTentacleA2Data.addOrReplaceChild("mouth_tentacle_a3", CubeListBuilder.create().texOffs(4, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleA4Data = mouthTentacleA3Data.addOrReplaceChild("mouth_tentacle_a4", CubeListBuilder.create().texOffs(8, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleA5Data = mouthTentacleA4Data.addOrReplaceChild("mouth_tentacle_a5", CubeListBuilder.create().texOffs(12, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleA6Data = mouthTentacleA5Data.addOrReplaceChild("mouth_tentacle_a6", CubeListBuilder.create().texOffs(16, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleA7Data = mouthTentacleA6Data.addOrReplaceChild("mouth_tentacle_a7", CubeListBuilder.create().texOffs(20, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleB1Data = headData.addOrReplaceChild("mouth_tentacle_b1", CubeListBuilder.create().texOffs(24, 44).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(1.8F, -4.2F, 0.5F, -2.15F, 0.00F, -0.45F));
        PartDefinition mouthTentacleB2Data = mouthTentacleB1Data.addOrReplaceChild("mouth_tentacle_b2", CubeListBuilder.create().texOffs(32, 44).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleB3Data = mouthTentacleB2Data.addOrReplaceChild("mouth_tentacle_b3", CubeListBuilder.create().texOffs(24, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleB4Data = mouthTentacleB3Data.addOrReplaceChild("mouth_tentacle_b4", CubeListBuilder.create().texOffs(28, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleB5Data = mouthTentacleB4Data.addOrReplaceChild("mouth_tentacle_b5", CubeListBuilder.create().texOffs(32, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleB6Data = mouthTentacleB5Data.addOrReplaceChild("mouth_tentacle_b6", CubeListBuilder.create().texOffs(36, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleB7Data = mouthTentacleB6Data.addOrReplaceChild("mouth_tentacle_b7", CubeListBuilder.create().texOffs(40, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleC1Data = headData.addOrReplaceChild("mouth_tentacle_c1", CubeListBuilder.create().texOffs(40, 44).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -4.2F, 0.5F, -2.55F, 0.00F, 0.05F));
        PartDefinition mouthTentacleC2Data = mouthTentacleC1Data.addOrReplaceChild("mouth_tentacle_c2", CubeListBuilder.create().texOffs(48, 44).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleC3Data = mouthTentacleC2Data.addOrReplaceChild("mouth_tentacle_c3", CubeListBuilder.create().texOffs(44, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleC4Data = mouthTentacleC3Data.addOrReplaceChild("mouth_tentacle_c4", CubeListBuilder.create().texOffs(48, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleC5Data = mouthTentacleC4Data.addOrReplaceChild("mouth_tentacle_c5", CubeListBuilder.create().texOffs(52, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleC6Data = mouthTentacleC5Data.addOrReplaceChild("mouth_tentacle_c6", CubeListBuilder.create().texOffs(56, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleC7Data = mouthTentacleC6Data.addOrReplaceChild("mouth_tentacle_c7", CubeListBuilder.create().texOffs(60, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition fleshStringsData = headData.addOrReplaceChild("flesh_strings", CubeListBuilder.create().texOffs(56, 44).addBox(-2.6F, -4.0F, -2.5F, 0.5F, 4.0F, 0.5F).texOffs(56, 44).addBox(1.4F, -4.0F, -1.0F, 0.5F, 4.0F, 0.5F).texOffs(56, 44).addBox(2.7F, -4.0F, -3.0F, 0.5F, 4.0F, 0.5F).texOffs(56, 44).addBox(-0.6F, -4.0F, 0.5F, 0.5F, 4.0F, 0.5F),
                PartPose.offsetAndRotation(0.0F, -3.5F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition craniumData = headData.addOrReplaceChild("cranium", CubeListBuilder.create().texOffs(0, 16).addBox(-4.0F, -4.5F, -8.0F, 8.0F, 4.5F, 8.0F),
                PartPose.offsetAndRotation(0.0F, -3.5F, 4.0F, -0.35F, 0.00F, 0.00F));
        PartDefinition upperTeethData = craniumData.addOrReplaceChild("upper_teeth", CubeListBuilder.create().texOffs(28, 73).addBox(-3.5F, 0.0F, -7.9F, 1.0F, 1.0F, 1.0F).texOffs(32, 73).addBox(-2.3F, 0.0F, -7.9F, 1.0F, 1.0F, 1.0F).texOffs(36, 73).addBox(-1.1F, 0.0F, -7.9F, 1.0F, 1.0F, 1.0F).texOffs(40, 73).addBox(0.1F, 0.0F, -7.9F, 1.0F, 1.0F, 1.0F).texOffs(44, 73).addBox(1.3F, 0.0F, -7.9F, 1.0F, 1.0F, 1.0F).texOffs(48, 73).addBox(2.5F, 0.0F, -7.9F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition shroomEyeData = craniumData.addOrReplaceChild("shroom_eye", CubeListBuilder.create().texOffs(52, 73).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F).texOffs(48, 65).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(-2.4F, -1.3F, -8.3F, 1.50F, 0.00F, -0.25F));
        PartDefinition shroomMouthAData = craniumData.addOrReplaceChild("shroom_mouth_a", CubeListBuilder.create().texOffs(56, 73).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F).texOffs(56, 65).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(-4.1F, -0.6F, -5.8F, 0.20F, 0.00F, -0.90F));
        PartDefinition shroomMouthBData = craniumData.addOrReplaceChild("shroom_mouth_b", CubeListBuilder.create().texOffs(60, 73).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F).texOffs(0, 68).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(-4.1F, -0.4F, -4.3F, 0.00F, 0.00F, -1.10F));
        PartDefinition faceLumpData = craniumData.addOrReplaceChild("face_lump", CubeListBuilder.create().texOffs(32, 52).addBox(-4.5F, -3.8F, -4.3F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -4.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition rightArmData = bodyData.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 0).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 9.0F, 4.0F).texOffs(28, 28).addBox(-2.5F, 7.0F, -1.5F, 3.0F, 3.0F, 3.0F).texOffs(40, 52).addBox(-1.5F, 9.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-5.0F, -10.0F, 0.0F, -0.45F, 0.00F, 0.08F));
        PartDefinition handTentacleA1Data = rightArmData.addOrReplaceChild("hand_tentacle_a1", CubeListBuilder.create().texOffs(56, 44).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(-2.2F, 9.5F, -0.8F, 0.25F, 0.00F, 0.30F));
        PartDefinition handTentacleA2Data = handTentacleA1Data.addOrReplaceChild("hand_tentacle_a2", CubeListBuilder.create().texOffs(0, 48).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleA3Data = handTentacleA2Data.addOrReplaceChild("hand_tentacle_a3", CubeListBuilder.create().texOffs(0, 62).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleA4Data = handTentacleA3Data.addOrReplaceChild("hand_tentacle_a4", CubeListBuilder.create().texOffs(4, 62).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleA5Data = handTentacleA4Data.addOrReplaceChild("hand_tentacle_a5", CubeListBuilder.create().texOffs(8, 62).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleA6Data = handTentacleA5Data.addOrReplaceChild("hand_tentacle_a6", CubeListBuilder.create().texOffs(12, 62).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleA7Data = handTentacleA6Data.addOrReplaceChild("hand_tentacle_a7", CubeListBuilder.create().texOffs(16, 62).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleA8Data = handTentacleA7Data.addOrReplaceChild("hand_tentacle_a8", CubeListBuilder.create().texOffs(20, 62).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleB1Data = rightArmData.addOrReplaceChild("hand_tentacle_b1", CubeListBuilder.create().texOffs(8, 48).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(-0.4F, 9.5F, -0.6F, 0.10F, 0.00F, -0.30F));
        PartDefinition handTentacleB2Data = handTentacleB1Data.addOrReplaceChild("hand_tentacle_b2", CubeListBuilder.create().texOffs(16, 48).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleB3Data = handTentacleB2Data.addOrReplaceChild("hand_tentacle_b3", CubeListBuilder.create().texOffs(24, 62).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleB4Data = handTentacleB3Data.addOrReplaceChild("hand_tentacle_b4", CubeListBuilder.create().texOffs(28, 62).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleB5Data = handTentacleB4Data.addOrReplaceChild("hand_tentacle_b5", CubeListBuilder.create().texOffs(32, 62).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleB6Data = handTentacleB5Data.addOrReplaceChild("hand_tentacle_b6", CubeListBuilder.create().texOffs(36, 62).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleB7Data = handTentacleB6Data.addOrReplaceChild("hand_tentacle_b7", CubeListBuilder.create().texOffs(40, 62).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleB8Data = handTentacleB7Data.addOrReplaceChild("hand_tentacle_b8", CubeListBuilder.create().texOffs(44, 62).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleC1Data = rightArmData.addOrReplaceChild("hand_tentacle_c1", CubeListBuilder.create().texOffs(24, 48).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(-1.3F, 9.5F, 1.0F, -0.25F, 0.00F, 0.05F));
        PartDefinition handTentacleC2Data = handTentacleC1Data.addOrReplaceChild("hand_tentacle_c2", CubeListBuilder.create().texOffs(32, 48).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleC3Data = handTentacleC2Data.addOrReplaceChild("hand_tentacle_c3", CubeListBuilder.create().texOffs(48, 62).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleC4Data = handTentacleC3Data.addOrReplaceChild("hand_tentacle_c4", CubeListBuilder.create().texOffs(52, 62).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleC5Data = handTentacleC4Data.addOrReplaceChild("hand_tentacle_c5", CubeListBuilder.create().texOffs(56, 62).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleC6Data = handTentacleC5Data.addOrReplaceChild("hand_tentacle_c6", CubeListBuilder.create().texOffs(60, 62).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleC7Data = handTentacleC6Data.addOrReplaceChild("hand_tentacle_c7", CubeListBuilder.create().texOffs(0, 65).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition handTentacleC8Data = handTentacleC7Data.addOrReplaceChild("hand_tentacle_c8", CubeListBuilder.create().texOffs(4, 65).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition leftArmData = bodyData.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(24, 0).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(5.0F, -10.0F, 0.0F, -0.30F, 0.00F, -0.08F));
        PartDefinition waistStumpData = bodyData.addOrReplaceChild("waist_stump", CubeListBuilder.create().texOffs(44, 52).addBox(-3.5F, -0.5F, -1.5F, 7.0F, 1.0F, 3.0F).texOffs(0, 56).addBox(-0.8F, -1.0F, 0.3F, 1.5F, 2.5F, 1.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition waistGutA1Data = bodyData.addOrReplaceChild("waist_gut_a1", CubeListBuilder.create().texOffs(0, 40).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(-1.5F, -0.5F, 0.0F, 0.12F, 0.00F, 0.25F));
        PartDefinition waistGutA2Data = waistGutA1Data.addOrReplaceChild("waist_gut_a2", CubeListBuilder.create().texOffs(8, 40).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.05F, 0.00F, 0.00F));
        PartDefinition waistGutA3Data = waistGutA2Data.addOrReplaceChild("waist_gut_a3", CubeListBuilder.create().texOffs(16, 40).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.05F, 0.00F, 0.00F));
        PartDefinition waistGutA4Data = waistGutA3Data.addOrReplaceChild("waist_gut_a4", CubeListBuilder.create().texOffs(24, 40).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.05F, 0.00F, 0.00F));
        PartDefinition waistGutA5Data = waistGutA4Data.addOrReplaceChild("waist_gut_a5", CubeListBuilder.create().texOffs(4, 56).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.05F, 0.00F, 0.00F));
        PartDefinition waistGutA6Data = waistGutA5Data.addOrReplaceChild("waist_gut_a6", CubeListBuilder.create().texOffs(8, 56).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.05F, 0.00F, 0.00F));
        PartDefinition waistGutB1Data = bodyData.addOrReplaceChild("waist_gut_b1", CubeListBuilder.create().texOffs(32, 40).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(1.2F, -0.5F, 0.5F, 0.18F, 0.00F, -0.20F));
        PartDefinition waistGutB2Data = waistGutB1Data.addOrReplaceChild("waist_gut_b2", CubeListBuilder.create().texOffs(40, 40).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.05F, 0.00F, 0.00F));
        PartDefinition waistGutB3Data = waistGutB2Data.addOrReplaceChild("waist_gut_b3", CubeListBuilder.create().texOffs(48, 40).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.05F, 0.00F, 0.00F));
        PartDefinition waistGutB4Data = waistGutB3Data.addOrReplaceChild("waist_gut_b4", CubeListBuilder.create().texOffs(56, 40).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.05F, 0.00F, 0.00F));
        PartDefinition waistGutB5Data = waistGutB4Data.addOrReplaceChild("waist_gut_b5", CubeListBuilder.create().texOffs(12, 56).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.05F, 0.00F, 0.00F));
        PartDefinition waistGutB6Data = waistGutB5Data.addOrReplaceChild("waist_gut_b6", CubeListBuilder.create().texOffs(16, 56).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.05F, 0.00F, 0.00F));
        return LayerDefinition.create(modelData, 64, 128);
    }

    @Override
    public void setupAnim(InfectedCrawlerEntity entity, float limbAngle, float limbDistance,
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
        this.ribsR.yRot = (-(0.35F+Mth.sin(age*0.12F)*0.1F+Math.abs(Mth.sin(limbAngle*0.6662F))*0.15F*limbDistance+attack*0.45F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.7F))-grab*0.8F;
        this.ribsL.yRot = (0.35F+Mth.sin(age*0.12F)*0.1F+Math.abs(Mth.sin(limbAngle*0.6662F))*0.15F*limbDistance+attack*0.45F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.7F)+grab*0.8F;
        this.shroomWoundA.yScale = 1.0F+Mth.sin(age*0.09F)*0.06F+Math.abs(Mth.sin(limbAngle*0.6662F))*0.12F*limbDistance;
        this.shroomWoundB.yScale = 1.0F+Mth.sin(age*0.1F+1.0F)*0.06F+Math.abs(Mth.sin(limbAngle*0.6662F))*0.12F*limbDistance;
        this.body.xRot = 1.52F-Math.abs(Mth.sin(age*0.11F))*0.06F*Math.min(1.0F,limbDistance*6.0F)+Mth.sin(age*0.05F)*0.015F;
        this.body.zRot = (Mth.sin(age*0.11F)*0.13F)*Math.min(1.0F,limbDistance*6.0F)+Mth.sin(age*0.04F)*0.03F;
        this.body.yRot = (-Mth.sin(age*0.11F)*0.1F)*Math.min(1.0F,limbDistance*6.0F);
        this.body.yScale = 1.0F+Mth.sin(age*0.12F)*0.02F;
        this.head.xRot = -1.2F-Math.abs(Mth.sin(age*0.11F))*0.22F*Math.min(1.0F,limbDistance*6.0F)+headPitch*0.0175F*0.4F+Mth.sin(age*0.043F)*0.04F-Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.3F;
        this.head.yRot = headYaw*0.0175F*0.5F+Mth.sin(age*0.11F)*0.12F*Math.min(1.0F,limbDistance*6.0F);
        this.head.zRot = 0.2F+Mth.sin(age*0.04F)*0.06F-Mth.sin(age*0.11F)*0.1F*Math.min(1.0F,limbDistance*6.0F);
        this.rightArm.xRot = -2.75F+(Mth.cos(age*0.11F)*0.5F)*Math.min(1.0F,limbDistance*6.0F)-attack*0.3F-Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.6F;
        this.rightArm.zRot = 0.25F+Math.max(0.0F,-Mth.sin(age*0.11F))*0.15F*Math.min(1.0F,limbDistance*6.0F);
        this.rightArm.yRot = -Math.max(0.0F,Mth.cos(age*0.11F))*0.2F*Math.min(1.0F,limbDistance*6.0F);
        this.leftArm.xRot = -2.75F+(-Mth.cos(age*0.11F)*0.5F)*Math.min(1.0F,limbDistance*6.0F)-attack*0.3F-Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.4F;
        this.leftArm.zRot = -0.25F-Math.max(0.0F,Mth.sin(age*0.11F))*0.15F*Math.min(1.0F,limbDistance*6.0F);
        this.leftArm.yRot = Math.max(0.0F,-Mth.cos(age*0.11F))*0.2F*Math.min(1.0F,limbDistance*6.0F);
        this.mouthTentacleA1.xScale = Math.min(1.0F,Math.max(0.0F,((0.35F+Mth.sin(age*0.18F)*0.06F+Math.abs(Mth.sin(age*0.2F))*0.2F*limbDistance+attack*0.55F+Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.9F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.3F)-0.42F)/0.5F));
        this.mouthTentacleA1.yScale = Math.min(1.0F,Math.max(0.0F,((0.35F+Mth.sin(age*0.18F)*0.06F+Math.abs(Mth.sin(age*0.2F))*0.2F*limbDistance+attack*0.55F+Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.9F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.3F)-0.42F)/0.5F));
        this.mouthTentacleA1.zScale = Math.min(1.0F,Math.max(0.0F,((0.35F+Mth.sin(age*0.18F)*0.06F+Math.abs(Mth.sin(age*0.2F))*0.2F*limbDistance+attack*0.55F+Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.9F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.3F)-0.42F)/0.5F));
        this.mouthTentacleB1.xScale = Math.min(1.0F,Math.max(0.0F,((0.35F+Mth.sin(age*0.18F)*0.06F+Math.abs(Mth.sin(age*0.2F))*0.2F*limbDistance+attack*0.55F+Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.9F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.3F)-0.42F)/0.5F));
        this.mouthTentacleB1.yScale = Math.min(1.0F,Math.max(0.0F,((0.35F+Mth.sin(age*0.18F)*0.06F+Math.abs(Mth.sin(age*0.2F))*0.2F*limbDistance+attack*0.55F+Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.9F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.3F)-0.42F)/0.5F));
        this.mouthTentacleB1.zScale = Math.min(1.0F,Math.max(0.0F,((0.35F+Mth.sin(age*0.18F)*0.06F+Math.abs(Mth.sin(age*0.2F))*0.2F*limbDistance+attack*0.55F+Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.9F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.3F)-0.42F)/0.5F));
        this.mouthTentacleC1.xScale = Math.min(1.0F,Math.max(0.0F,((0.35F+Mth.sin(age*0.18F)*0.06F+Math.abs(Mth.sin(age*0.2F))*0.2F*limbDistance+attack*0.55F+Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.9F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.3F)-0.42F)/0.5F));
        this.mouthTentacleC1.yScale = Math.min(1.0F,Math.max(0.0F,((0.35F+Mth.sin(age*0.18F)*0.06F+Math.abs(Mth.sin(age*0.2F))*0.2F*limbDistance+attack*0.55F+Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.9F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.3F)-0.42F)/0.5F));
        this.mouthTentacleC1.zScale = Math.min(1.0F,Math.max(0.0F,((0.35F+Mth.sin(age*0.18F)*0.06F+Math.abs(Mth.sin(age*0.2F))*0.2F*limbDistance+attack*0.55F+Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.9F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.3F)-0.42F)/0.5F));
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
        { // waist_gut_a: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] waistGutASegs = {this.waistGutA2, this.waistGutA3, this.waistGutA4, this.waistGutA5, this.waistGutA6};
            float tw = twitch(age, 0.00F) * 0.50F;
            for (int i = 0; i < waistGutASegs.length; i++) {
                float f = (i + 1) / (float) waistGutASegs.length;
                float wave = Mth.sin(age * 0.081F - i * 0.55F + 0.00F);
                float live = (0.05F + (0.20F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 0.800F;
                waistGutASegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                waistGutASegs[i].zRot = 0.16F * f * Mth.cos(age * 0.057F - i * 0.55F + 0.00F);
            }
            this.waistGutA1.xRot = 0.12F + Mth.sin(age * 0.041F + 0.00F) * 0.1F + tw * 0.05F;
            this.waistGutA1.zRot = 0.25F + Mth.cos(age * 0.032F + 0.00F) * 0.08F;
        }
        { // waist_gut_b: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] waistGutBSegs = {this.waistGutB2, this.waistGutB3, this.waistGutB4, this.waistGutB5, this.waistGutB6};
            float tw = twitch(age, 1.90F) * 0.50F;
            for (int i = 0; i < waistGutBSegs.length; i++) {
                float f = (i + 1) / (float) waistGutBSegs.length;
                float wave = Mth.sin(age * 0.081F - i * 0.55F + 1.90F);
                float live = (0.05F + (0.20F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 0.800F;
                waistGutBSegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                waistGutBSegs[i].zRot = 0.16F * f * Mth.cos(age * 0.057F - i * 0.55F + 1.90F);
            }
            this.waistGutB1.xRot = 0.18F + Mth.sin(age * 0.041F + 1.90F) * 0.1F + tw * 0.05F;
            this.waistGutB1.zRot = -0.20F + Mth.cos(age * 0.032F + 1.90F) * 0.08F;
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
