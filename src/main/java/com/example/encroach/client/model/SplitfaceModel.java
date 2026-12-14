package com.example.encroach.client.model;

import com.example.encroach.entity.infected.SplitfaceEntity;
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
 * 감염체 모델 (텍스처 64x128).
 * Blockbench 에서 "Java Entity (Mojang mappings)"로 내보낸 코드의 createBodyLayer() 로
 * 교체할 수 있습니다. 부위 이름을 똑같이 맞추면 아래 애니메이션(setupAnim)도 그대로 작동합니다.
 */
public class SplitfaceModel extends EntityModel<SplitfaceEntity> {
    private final ModelPart root;
    private final ModelPart rightLeg;
    private final ModelPart rightShin;
    private final ModelPart leftLeg;
    private final ModelPart leftShin;
    private final ModelPart kneeBone;
    private final ModelPart body;
    private final ModelPart ribs;
    private final ModelPart shoulderTumor;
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
    private final ModelPart backTentacleC1;
    private final ModelPart backTentacleC2;
    private final ModelPart backTentacleC3;
    private final ModelPart backTentacleC4;
    private final ModelPart backTentacleC5;
    private final ModelPart backTentacleC6;
    private final ModelPart backTentacleC7;
    private final ModelPart head;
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
    private final ModelPart throat;
    private final ModelPart tongue1;
    private final ModelPart tongue2;
    private final ModelPart tongue3;
    private final ModelPart skullRight;
    private final ModelPart teethRight;
    private final ModelPart spikeRight;
    private final ModelPart skullLeft;
    private final ModelPart teethLeft;
    private final ModelPart spikeLeft;
    private final ModelPart fleshStringA;
    private final ModelPart fleshStringB;
    private final ModelPart fleshStringC;
    private final ModelPart fleshStringD;
    private final ModelPart droolA;
    private final ModelPart droolB;
    private final ModelPart rightArm;
    private final ModelPart rightForearm;
    private final ModelPart scythe;
    private final ModelPart scytheTip;
    private final ModelPart elbowSpike;
    private final ModelPart armShard;
    private final ModelPart leftArm;
    private final ModelPart leftForearm;
    private final ModelPart armTentacleA1;
    private final ModelPart armTentacleA2;
    private final ModelPart armTentacleA3;
    private final ModelPart armTentacleA4;
    private final ModelPart armTentacleA5;
    private final ModelPart armTentacleA6;
    private final ModelPart armTentacleA7;
    private final ModelPart armTentacleA8;
    private final ModelPart armTentacleB1;
    private final ModelPart armTentacleB2;
    private final ModelPart armTentacleB3;
    private final ModelPart armTentacleB4;
    private final ModelPart armTentacleB5;
    private final ModelPart armTentacleB6;
    private final ModelPart armTentacleB7;
    private final ModelPart fingers;
    private final ModelPart mutArmAUpper;
    private final ModelPart mutArmAFore;
    private final ModelPart mutArmAHand;
    private final ModelPart mutArmBUpper;
    private final ModelPart mutArmBFore;
    private final ModelPart mutArmBHand;
    private final ModelPart waist;
    private final ModelPart bellyWound;
    private final ModelPart mutGutA1;
    private final ModelPart mutGutA2;
    private final ModelPart mutGutA3;
    private final ModelPart mutGutB1;
    private final ModelPart mutGutB2;
    private final ModelPart mutGutB3;
    private final ModelPart chestCavity;
    private final ModelPart brokenRibs;
    private final ModelPart heart;
    private final ModelPart spine;

    public SplitfaceModel(ModelPart root) {
        this.root = root;
        this.rightLeg = root.getChild("right_leg");
        this.rightShin = this.rightLeg.getChild("right_shin");
        this.leftLeg = root.getChild("left_leg");
        this.leftShin = this.leftLeg.getChild("left_shin");
        this.kneeBone = this.leftShin.getChild("knee_bone");
        this.body = root.getChild("body");
        this.ribs = this.body.getChild("ribs");
        this.shoulderTumor = this.body.getChild("shoulder_tumor");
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
        this.backTentacleC1 = this.body.getChild("back_tentacle_c1");
        this.backTentacleC2 = this.backTentacleC1.getChild("back_tentacle_c2");
        this.backTentacleC3 = this.backTentacleC2.getChild("back_tentacle_c3");
        this.backTentacleC4 = this.backTentacleC3.getChild("back_tentacle_c4");
        this.backTentacleC5 = this.backTentacleC4.getChild("back_tentacle_c5");
        this.backTentacleC6 = this.backTentacleC5.getChild("back_tentacle_c6");
        this.backTentacleC7 = this.backTentacleC6.getChild("back_tentacle_c7");
        this.head = this.body.getChild("head");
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
        this.throat = this.head.getChild("throat");
        this.tongue1 = this.head.getChild("tongue1");
        this.tongue2 = this.tongue1.getChild("tongue2");
        this.tongue3 = this.tongue2.getChild("tongue3");
        this.skullRight = this.head.getChild("skull_right");
        this.teethRight = this.skullRight.getChild("teeth_right");
        this.spikeRight = this.skullRight.getChild("spike_right");
        this.skullLeft = this.head.getChild("skull_left");
        this.teethLeft = this.skullLeft.getChild("teeth_left");
        this.spikeLeft = this.skullLeft.getChild("spike_left");
        this.fleshStringA = this.head.getChild("flesh_string_a");
        this.fleshStringB = this.head.getChild("flesh_string_b");
        this.fleshStringC = this.head.getChild("flesh_string_c");
        this.fleshStringD = this.head.getChild("flesh_string_d");
        this.droolA = this.head.getChild("drool_a");
        this.droolB = this.head.getChild("drool_b");
        this.rightArm = this.body.getChild("right_arm");
        this.rightForearm = this.rightArm.getChild("right_forearm");
        this.scythe = this.rightForearm.getChild("scythe");
        this.scytheTip = this.scythe.getChild("scythe_tip");
        this.elbowSpike = this.rightForearm.getChild("elbow_spike");
        this.armShard = this.rightArm.getChild("arm_shard");
        this.leftArm = this.body.getChild("left_arm");
        this.leftForearm = this.leftArm.getChild("left_forearm");
        this.armTentacleA1 = this.leftForearm.getChild("arm_tentacle_a1");
        this.armTentacleA2 = this.armTentacleA1.getChild("arm_tentacle_a2");
        this.armTentacleA3 = this.armTentacleA2.getChild("arm_tentacle_a3");
        this.armTentacleA4 = this.armTentacleA3.getChild("arm_tentacle_a4");
        this.armTentacleA5 = this.armTentacleA4.getChild("arm_tentacle_a5");
        this.armTentacleA6 = this.armTentacleA5.getChild("arm_tentacle_a6");
        this.armTentacleA7 = this.armTentacleA6.getChild("arm_tentacle_a7");
        this.armTentacleA8 = this.armTentacleA7.getChild("arm_tentacle_a8");
        this.armTentacleB1 = this.leftForearm.getChild("arm_tentacle_b1");
        this.armTentacleB2 = this.armTentacleB1.getChild("arm_tentacle_b2");
        this.armTentacleB3 = this.armTentacleB2.getChild("arm_tentacle_b3");
        this.armTentacleB4 = this.armTentacleB3.getChild("arm_tentacle_b4");
        this.armTentacleB5 = this.armTentacleB4.getChild("arm_tentacle_b5");
        this.armTentacleB6 = this.armTentacleB5.getChild("arm_tentacle_b6");
        this.armTentacleB7 = this.armTentacleB6.getChild("arm_tentacle_b7");
        this.fingers = this.leftForearm.getChild("fingers");
        this.mutArmAUpper = this.body.getChild("mut_arm_a_upper");
        this.mutArmAFore = this.mutArmAUpper.getChild("mut_arm_a_fore");
        this.mutArmAHand = this.mutArmAFore.getChild("mut_arm_a_hand");
        this.mutArmBUpper = this.body.getChild("mut_arm_b_upper");
        this.mutArmBFore = this.mutArmBUpper.getChild("mut_arm_b_fore");
        this.mutArmBHand = this.mutArmBFore.getChild("mut_arm_b_hand");
        this.waist = this.body.getChild("waist");
        this.bellyWound = this.body.getChild("belly_wound");
        this.mutGutA1 = this.body.getChild("mut_gut_a1");
        this.mutGutA2 = this.mutGutA1.getChild("mut_gut_a2");
        this.mutGutA3 = this.mutGutA2.getChild("mut_gut_a3");
        this.mutGutB1 = this.body.getChild("mut_gut_b1");
        this.mutGutB2 = this.mutGutB1.getChild("mut_gut_b2");
        this.mutGutB3 = this.mutGutB2.getChild("mut_gut_b3");
        this.chestCavity = this.body.getChild("chest_cavity");
        this.brokenRibs = this.body.getChild("broken_ribs");
        this.heart = this.body.getChild("heart");
        this.spine = this.body.getChild("spine");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition r = modelData.getRoot();
        PartDefinition rightLegData = r.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offsetAndRotation(-2.0F, 12.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition rightShinData = rightLegData.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(16, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition leftLegData = r.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 42).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(2.0F, 12.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition leftShinData = leftLegData.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(12, 42).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition kneeBoneData = leftShinData.addOrReplaceChild("knee_bone", CubeListBuilder.create().texOffs(8, 80).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -1.5F, -1.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition bodyData = r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -12.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.35F, 0.00F, 0.00F));
        PartDefinition ribsData = bodyData.addOrReplaceChild("ribs", CubeListBuilder.create().texOffs(14, 80).addBox(-0.5F, -3.0F, -1.5F, 1.0F, 1.0F, 3.0F).texOffs(14, 80).addBox(-0.5F, -1.0F, -1.5F, 1.0F, 1.0F, 3.0F).texOffs(14, 80).addBox(-0.5F, 1.0F, -1.5F, 1.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(4.0F, -6.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition shoulderTumorData = bodyData.addOrReplaceChild("shoulder_tumor", CubeListBuilder.create().texOffs(16, 51).addBox(-2.0F, -3.0F, -2.0F, 4.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(-4.0F, -12.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition backTentacleA1Data = bodyData.addOrReplaceChild("back_tentacle_a1", CubeListBuilder.create().texOffs(48, 60).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(-1.5F, -10.0F, 2.2F, 2.45F, 0.00F, 0.45F));
        PartDefinition backTentacleA2Data = backTentacleA1Data.addOrReplaceChild("back_tentacle_a2", CubeListBuilder.create().texOffs(56, 60).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.16F, 0.00F, 0.00F));
        PartDefinition backTentacleA3Data = backTentacleA2Data.addOrReplaceChild("back_tentacle_a3", CubeListBuilder.create().texOffs(0, 66).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.16F, 0.00F, 0.00F));
        PartDefinition backTentacleA4Data = backTentacleA3Data.addOrReplaceChild("back_tentacle_a4", CubeListBuilder.create().texOffs(8, 66).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.16F, 0.00F, 0.00F));
        PartDefinition backTentacleA5Data = backTentacleA4Data.addOrReplaceChild("back_tentacle_a5", CubeListBuilder.create().texOffs(22, 80).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.16F, 0.00F, 0.00F));
        PartDefinition backTentacleA6Data = backTentacleA5Data.addOrReplaceChild("back_tentacle_a6", CubeListBuilder.create().texOffs(26, 80).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.16F, 0.00F, 0.00F));
        PartDefinition backTentacleA7Data = backTentacleA6Data.addOrReplaceChild("back_tentacle_a7", CubeListBuilder.create().texOffs(30, 80).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.16F, 0.00F, 0.00F));
        PartDefinition backTentacleA8Data = backTentacleA7Data.addOrReplaceChild("back_tentacle_a8", CubeListBuilder.create().texOffs(34, 80).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.16F, 0.00F, 0.00F));
        PartDefinition backTentacleA9Data = backTentacleA8Data.addOrReplaceChild("back_tentacle_a9", CubeListBuilder.create().texOffs(38, 80).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.16F, 0.00F, 0.00F));
        PartDefinition backTentacleA10Data = backTentacleA9Data.addOrReplaceChild("back_tentacle_a10", CubeListBuilder.create().texOffs(42, 80).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.16F, 0.00F, 0.00F));
        PartDefinition backTentacleB1Data = bodyData.addOrReplaceChild("back_tentacle_b1", CubeListBuilder.create().texOffs(16, 66).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(1.5F, -7.0F, 2.2F, 2.35F, 0.00F, -0.50F));
        PartDefinition backTentacleB2Data = backTentacleB1Data.addOrReplaceChild("back_tentacle_b2", CubeListBuilder.create().texOffs(24, 66).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition backTentacleB3Data = backTentacleB2Data.addOrReplaceChild("back_tentacle_b3", CubeListBuilder.create().texOffs(32, 66).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition backTentacleB4Data = backTentacleB3Data.addOrReplaceChild("back_tentacle_b4", CubeListBuilder.create().texOffs(46, 80).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition backTentacleB5Data = backTentacleB4Data.addOrReplaceChild("back_tentacle_b5", CubeListBuilder.create().texOffs(50, 80).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition backTentacleB6Data = backTentacleB5Data.addOrReplaceChild("back_tentacle_b6", CubeListBuilder.create().texOffs(54, 80).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition backTentacleB7Data = backTentacleB6Data.addOrReplaceChild("back_tentacle_b7", CubeListBuilder.create().texOffs(58, 80).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition backTentacleB8Data = backTentacleB7Data.addOrReplaceChild("back_tentacle_b8", CubeListBuilder.create().texOffs(0, 84).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition backTentacleC1Data = bodyData.addOrReplaceChild("back_tentacle_c1", CubeListBuilder.create().texOffs(40, 66).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -3.5F, 2.2F, 2.00F, 0.00F, 0.10F));
        PartDefinition backTentacleC2Data = backTentacleC1Data.addOrReplaceChild("back_tentacle_c2", CubeListBuilder.create().texOffs(48, 66).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.15F, 0.00F, 0.00F));
        PartDefinition backTentacleC3Data = backTentacleC2Data.addOrReplaceChild("back_tentacle_c3", CubeListBuilder.create().texOffs(4, 84).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.15F, 0.00F, 0.00F));
        PartDefinition backTentacleC4Data = backTentacleC3Data.addOrReplaceChild("back_tentacle_c4", CubeListBuilder.create().texOffs(8, 84).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.15F, 0.00F, 0.00F));
        PartDefinition backTentacleC5Data = backTentacleC4Data.addOrReplaceChild("back_tentacle_c5", CubeListBuilder.create().texOffs(12, 84).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.15F, 0.00F, 0.00F));
        PartDefinition backTentacleC6Data = backTentacleC5Data.addOrReplaceChild("back_tentacle_c6", CubeListBuilder.create().texOffs(16, 84).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.15F, 0.00F, 0.00F));
        PartDefinition backTentacleC7Data = backTentacleC6Data.addOrReplaceChild("back_tentacle_c7", CubeListBuilder.create().texOffs(20, 84).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.15F, 0.00F, 0.00F));
        PartDefinition headData = bodyData.addOrReplaceChild("head", CubeListBuilder.create().texOffs(12, 60).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 2.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -12.0F, -0.5F, -0.35F, 0.00F, 0.00F));
        PartDefinition mouthTentacleA1Data = headData.addOrReplaceChild("mouth_tentacle_a1", CubeListBuilder.create().texOffs(0, 76).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(-0.8F, -5.0F, -2.0F, 2.40F, 0.00F, 0.50F));
        PartDefinition mouthTentacleA2Data = mouthTentacleA1Data.addOrReplaceChild("mouth_tentacle_a2", CubeListBuilder.create().texOffs(8, 76).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleA3Data = mouthTentacleA2Data.addOrReplaceChild("mouth_tentacle_a3", CubeListBuilder.create().texOffs(0, 88).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleA4Data = mouthTentacleA3Data.addOrReplaceChild("mouth_tentacle_a4", CubeListBuilder.create().texOffs(4, 88).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleA5Data = mouthTentacleA4Data.addOrReplaceChild("mouth_tentacle_a5", CubeListBuilder.create().texOffs(8, 88).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleA6Data = mouthTentacleA5Data.addOrReplaceChild("mouth_tentacle_a6", CubeListBuilder.create().texOffs(12, 88).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleA7Data = mouthTentacleA6Data.addOrReplaceChild("mouth_tentacle_a7", CubeListBuilder.create().texOffs(16, 88).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleB1Data = headData.addOrReplaceChild("mouth_tentacle_b1", CubeListBuilder.create().texOffs(16, 76).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.8F, -5.0F, -2.0F, 2.50F, 0.00F, -0.50F));
        PartDefinition mouthTentacleB2Data = mouthTentacleB1Data.addOrReplaceChild("mouth_tentacle_b2", CubeListBuilder.create().texOffs(24, 76).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleB3Data = mouthTentacleB2Data.addOrReplaceChild("mouth_tentacle_b3", CubeListBuilder.create().texOffs(20, 88).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleB4Data = mouthTentacleB3Data.addOrReplaceChild("mouth_tentacle_b4", CubeListBuilder.create().texOffs(24, 88).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleB5Data = mouthTentacleB4Data.addOrReplaceChild("mouth_tentacle_b5", CubeListBuilder.create().texOffs(28, 88).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleB6Data = mouthTentacleB5Data.addOrReplaceChild("mouth_tentacle_b6", CubeListBuilder.create().texOffs(32, 88).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleB7Data = mouthTentacleB6Data.addOrReplaceChild("mouth_tentacle_b7", CubeListBuilder.create().texOffs(36, 88).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleC1Data = headData.addOrReplaceChild("mouth_tentacle_c1", CubeListBuilder.create().texOffs(32, 76).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, -1.0F, 2.90F, 0.00F, 0.00F));
        PartDefinition mouthTentacleC2Data = mouthTentacleC1Data.addOrReplaceChild("mouth_tentacle_c2", CubeListBuilder.create().texOffs(40, 88).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleC3Data = mouthTentacleC2Data.addOrReplaceChild("mouth_tentacle_c3", CubeListBuilder.create().texOffs(44, 88).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleC4Data = mouthTentacleC3Data.addOrReplaceChild("mouth_tentacle_c4", CubeListBuilder.create().texOffs(48, 88).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleC5Data = mouthTentacleC4Data.addOrReplaceChild("mouth_tentacle_c5", CubeListBuilder.create().texOffs(52, 88).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleC6Data = mouthTentacleC5Data.addOrReplaceChild("mouth_tentacle_c6", CubeListBuilder.create().texOffs(56, 88).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition throatData = headData.addOrReplaceChild("throat", CubeListBuilder.create().texOffs(32, 16).addBox(-1.5F, -7.0F, -3.0F, 3.0F, 6.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tongue1Data = headData.addOrReplaceChild("tongue1", CubeListBuilder.create().texOffs(28, 60).addBox(-1.0F, -1.0F, -4.0F, 2.0F, 2.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -4.0F, -2.0F, 0.30F, 0.00F, 0.00F));
        PartDefinition tongue2Data = tongue1Data.addOrReplaceChild("tongue2", CubeListBuilder.create().texOffs(0, 71).addBox(-1.0F, -1.0F, -3.0F, 2.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -4.0F, 0.40F, 0.00F, 0.00F));
        PartDefinition tongue3Data = tongue2Data.addOrReplaceChild("tongue3", CubeListBuilder.create().texOffs(24, 84).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -3.0F, 0.50F, 0.00F, 0.00F));
        PartDefinition skullRightData = headData.addOrReplaceChild("skull_right", CubeListBuilder.create().texOffs(24, 0).addBox(-4.0F, -8.0F, -8.0F, 4.0F, 8.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, -2.0F, 3.0F, 0.00F, 0.45F, 0.00F));
        PartDefinition teethRightData = skullRightData.addOrReplaceChild("teeth_right", CubeListBuilder.create().texOffs(44, 91).addBox(0.0F, -7.5F, -7.6F, 1.0F, 1.0F, 1.0F).texOffs(44, 91).addBox(0.0F, -5.7F, -7.6F, 1.0F, 1.0F, 1.0F).texOffs(44, 91).addBox(0.0F, -3.9F, -7.6F, 1.0F, 1.0F, 1.0F).texOffs(44, 91).addBox(0.0F, -2.1F, -7.6F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spikeRightData = skullRightData.addOrReplaceChild("spike_right", CubeListBuilder.create().texOffs(10, 71).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-2.5F, -8.0F, -3.0F, -0.40F, 0.00F, -0.35F));
        PartDefinition skullLeftData = headData.addOrReplaceChild("skull_left", CubeListBuilder.create().texOffs(0, 16).addBox(0.0F, -8.0F, -8.0F, 4.0F, 8.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, -2.0F, 3.0F, 0.00F, -0.45F, 0.00F));
        PartDefinition teethLeftData = skullLeftData.addOrReplaceChild("teeth_left", CubeListBuilder.create().texOffs(44, 91).addBox(-1.0F, -7.5F, -7.6F, 1.0F, 1.0F, 1.0F).texOffs(44, 91).addBox(-1.0F, -5.7F, -7.6F, 1.0F, 1.0F, 1.0F).texOffs(44, 91).addBox(-1.0F, -3.9F, -7.6F, 1.0F, 1.0F, 1.0F).texOffs(44, 91).addBox(-1.0F, -2.1F, -7.6F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spikeLeftData = skullLeftData.addOrReplaceChild("spike_left", CubeListBuilder.create().texOffs(40, 60).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(2.5F, -8.0F, -1.0F, -0.60F, 0.00F, 0.35F));
        PartDefinition fleshStringAData = headData.addOrReplaceChild("flesh_string_a", CubeListBuilder.create().texOffs(22, 94).addBox(-0.5F, -0.2F, -0.2F, 1.0F, 0.5F, 0.5F),
                PartPose.offsetAndRotation(0.0F, -8.6F, -4.6F, 0.00F, 0.00F, 0.00F));
        PartDefinition fleshStringBData = headData.addOrReplaceChild("flesh_string_b", CubeListBuilder.create().texOffs(18, 94).addBox(-0.5F, -0.3F, -0.3F, 1.0F, 0.6F, 0.6F),
                PartPose.offsetAndRotation(0.0F, -6.8F, -4.6F, 0.00F, 0.00F, 0.00F));
        PartDefinition fleshStringCData = headData.addOrReplaceChild("flesh_string_c", CubeListBuilder.create().texOffs(24, 94).addBox(-0.5F, -0.2F, -0.2F, 1.0F, 0.5F, 0.5F),
                PartPose.offsetAndRotation(0.0F, -4.9F, -4.6F, 0.00F, 0.00F, 0.00F));
        PartDefinition fleshStringDData = headData.addOrReplaceChild("flesh_string_d", CubeListBuilder.create().texOffs(20, 94).addBox(-0.5F, -0.3F, -0.3F, 1.0F, 0.6F, 0.6F),
                PartPose.offsetAndRotation(0.0F, -3.3F, -4.6F, 0.00F, 0.00F, 0.00F));
        PartDefinition droolAData = headData.addOrReplaceChild("drool_a", CubeListBuilder.create().texOffs(60, 88).addBox(-0.2F, 0.0F, -0.2F, 0.5F, 3.0F, 0.5F),
                PartPose.offsetAndRotation(-0.7F, -1.6F, -4.2F, 0.00F, 0.00F, 0.00F));
        PartDefinition droolBData = headData.addOrReplaceChild("drool_b", CubeListBuilder.create().texOffs(60, 88).addBox(-0.2F, 0.0F, -0.2F, 0.5F, 3.0F, 0.5F),
                PartPose.offsetAndRotation(0.8F, -1.6F, -3.6F, 0.00F, 0.00F, 0.00F));
        PartDefinition rightArmData = bodyData.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(48, 16).addBox(-2.5F, -1.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offsetAndRotation(-5.0F, -11.0F, 0.0F, -1.25F, 0.00F, 0.15F));
        PartDefinition rightForearmData = rightArmData.addOrReplaceChild("right_forearm", CubeListBuilder.create().texOffs(24, 42).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(-1.0F, 7.0F, 0.0F, -0.50F, 0.00F, 0.00F));
        PartDefinition scytheData = rightForearmData.addOrReplaceChild("scythe", CubeListBuilder.create().texOffs(24, 16).addBox(-0.5F, -1.0F, -1.5F, 1.0F, 12.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 5.5F, 0.0F, 0.60F, 0.00F, 0.00F));
        PartDefinition scytheTipData = scytheData.addOrReplaceChild("scythe_tip", CubeListBuilder.create().texOffs(36, 42).addBox(-0.5F, 0.0F, -1.0F, 1.0F, 7.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 11.0F, -0.5F, 1.00F, 0.00F, 0.00F));
        PartDefinition elbowSpikeData = rightForearmData.addOrReplaceChild("elbow_spike", CubeListBuilder.create().texOffs(40, 76).addBox(-0.5F, -3.5F, -0.5F, 1.0F, 3.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.5F, 1.4F, -0.70F, 0.00F, 0.00F));
        PartDefinition armShardData = rightArmData.addOrReplaceChild("arm_shard", CubeListBuilder.create().texOffs(44, 91).addBox(-0.4F, -2.5F, -0.4F, 0.8F, 2.5F, 0.8F),
                PartPose.offsetAndRotation(-2.4F, 3.0F, 0.0F, 0.00F, 0.00F, 0.80F));
        PartDefinition leftArmData = bodyData.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 32).addBox(-0.5F, -1.0F, -1.5F, 3.0F, 6.5F, 3.0F),
                PartPose.offsetAndRotation(5.0F, -11.0F, 0.0F, -1.30F, 0.10F, -0.10F));
        PartDefinition leftForearmData = leftArmData.addOrReplaceChild("left_forearm", CubeListBuilder.create().texOffs(44, 32).addBox(-0.5F, 0.0F, -1.5F, 3.0F, 6.5F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 5.5F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition armTentacleA1Data = leftForearmData.addOrReplaceChild("arm_tentacle_a1", CubeListBuilder.create().texOffs(44, 76).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(2.2F, 4.0F, -0.5F, 0.30F, 0.00F, -0.30F));
        PartDefinition armTentacleA2Data = armTentacleA1Data.addOrReplaceChild("arm_tentacle_a2", CubeListBuilder.create().texOffs(52, 76).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition armTentacleA3Data = armTentacleA2Data.addOrReplaceChild("arm_tentacle_a3", CubeListBuilder.create().texOffs(60, 88).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition armTentacleA4Data = armTentacleA3Data.addOrReplaceChild("arm_tentacle_a4", CubeListBuilder.create().texOffs(0, 91).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition armTentacleA5Data = armTentacleA4Data.addOrReplaceChild("arm_tentacle_a5", CubeListBuilder.create().texOffs(4, 91).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition armTentacleA6Data = armTentacleA5Data.addOrReplaceChild("arm_tentacle_a6", CubeListBuilder.create().texOffs(8, 91).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition armTentacleA7Data = armTentacleA6Data.addOrReplaceChild("arm_tentacle_a7", CubeListBuilder.create().texOffs(12, 91).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition armTentacleA8Data = armTentacleA7Data.addOrReplaceChild("arm_tentacle_a8", CubeListBuilder.create().texOffs(16, 91).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition armTentacleB1Data = leftForearmData.addOrReplaceChild("arm_tentacle_b1", CubeListBuilder.create().texOffs(0, 80).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.8F, 0.10F, 0.00F, 0.30F));
        PartDefinition armTentacleB2Data = armTentacleB1Data.addOrReplaceChild("arm_tentacle_b2", CubeListBuilder.create().texOffs(20, 91).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition armTentacleB3Data = armTentacleB2Data.addOrReplaceChild("arm_tentacle_b3", CubeListBuilder.create().texOffs(24, 91).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition armTentacleB4Data = armTentacleB3Data.addOrReplaceChild("arm_tentacle_b4", CubeListBuilder.create().texOffs(28, 91).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition armTentacleB5Data = armTentacleB4Data.addOrReplaceChild("arm_tentacle_b5", CubeListBuilder.create().texOffs(32, 91).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition armTentacleB6Data = armTentacleB5Data.addOrReplaceChild("arm_tentacle_b6", CubeListBuilder.create().texOffs(36, 91).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition armTentacleB7Data = armTentacleB6Data.addOrReplaceChild("arm_tentacle_b7", CubeListBuilder.create().texOffs(40, 91).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition fingersData = leftForearmData.addOrReplaceChild("fingers", CubeListBuilder.create().texOffs(32, 51).addBox(-1.5F, 0.0F, -1.5F, 1.0F, 6.0F, 1.0F).texOffs(32, 51).addBox(0.2F, 0.0F, -1.5F, 1.0F, 6.0F, 1.0F).texOffs(44, 60).addBox(-0.7F, 0.0F, 0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(1.0F, 6.5F, 0.0F, 0.35F, 0.00F, 0.00F));
        PartDefinition mutArmAUpperData = bodyData.addOrReplaceChild("mut_arm_a_upper", CubeListBuilder.create().texOffs(42, 42).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F),
                PartPose.offsetAndRotation(-2.8F, -10.0F, 2.0F, 2.50F, 0.00F, 0.55F));
        PartDefinition mutArmAForeData = mutArmAUpperData.addOrReplaceChild("mut_arm_a_fore", CubeListBuilder.create().texOffs(50, 42).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 6.5F, 0.0F, -0.90F, 0.00F, 0.00F));
        PartDefinition mutArmAHandData = mutArmAForeData.addOrReplaceChild("mut_arm_a_hand", CubeListBuilder.create().texOffs(14, 71).addBox(-1.2F, 0.0F, -1.0F, 1.0F, 4.0F, 1.0F).texOffs(18, 71).addBox(0.2F, 0.0F, -1.0F, 1.0F, 4.0F, 1.0F).texOffs(32, 84).addBox(-0.5F, 0.0F, 0.3F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 6.5F, 0.0F, 0.30F, 0.00F, 0.00F));
        PartDefinition mutArmBUpperData = bodyData.addOrReplaceChild("mut_arm_b_upper", CubeListBuilder.create().texOffs(0, 51).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F),
                PartPose.offsetAndRotation(2.8F, -9.0F, 2.0F, 2.45F, 0.00F, -0.60F));
        PartDefinition mutArmBForeData = mutArmBUpperData.addOrReplaceChild("mut_arm_b_fore", CubeListBuilder.create().texOffs(8, 51).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 6.5F, 0.0F, -0.90F, 0.00F, 0.00F));
        PartDefinition mutArmBHandData = mutArmBForeData.addOrReplaceChild("mut_arm_b_hand", CubeListBuilder.create().texOffs(22, 71).addBox(-1.2F, 0.0F, -1.0F, 1.0F, 4.0F, 1.0F).texOffs(26, 71).addBox(0.2F, 0.0F, -1.0F, 1.0F, 4.0F, 1.0F).texOffs(36, 84).addBox(-0.5F, 0.0F, 0.3F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 6.5F, 0.0F, 0.30F, 0.00F, 0.00F));
        PartDefinition waistData = bodyData.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(36, 51).addBox(-4.2F, -1.5F, -2.2F, 8.4F, 2.5F, 4.4F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition bellyWoundData = bodyData.addOrReplaceChild("belly_wound", CubeListBuilder.create().texOffs(48, 84).addBox(-2.5F, -4.5F, -2.4F, 5.0F, 3.5F, 0.4F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition mutGutA1Data = bodyData.addOrReplaceChild("mut_gut_a1", CubeListBuilder.create().texOffs(30, 71).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(-1.3F, -2.2F, -2.4F, -0.42F, 0.00F, 0.12F));
        PartDefinition mutGutA2Data = mutGutA1Data.addOrReplaceChild("mut_gut_a2", CubeListBuilder.create().texOffs(38, 71).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.05F, 0.00F, 0.00F));
        PartDefinition mutGutA3Data = mutGutA2Data.addOrReplaceChild("mut_gut_a3", CubeListBuilder.create().texOffs(40, 84).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.05F, 0.00F, 0.00F));
        PartDefinition mutGutB1Data = bodyData.addOrReplaceChild("mut_gut_b1", CubeListBuilder.create().texOffs(46, 71).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(1.1F, -2.2F, -2.4F, -0.42F, 0.00F, -0.15F));
        PartDefinition mutGutB2Data = mutGutB1Data.addOrReplaceChild("mut_gut_b2", CubeListBuilder.create().texOffs(54, 71).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.05F, 0.00F, 0.00F));
        PartDefinition mutGutB3Data = mutGutB2Data.addOrReplaceChild("mut_gut_b3", CubeListBuilder.create().texOffs(44, 84).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.05F, 0.00F, 0.00F));
        PartDefinition chestCavityData = bodyData.addOrReplaceChild("chest_cavity", CubeListBuilder.create().texOffs(0, 60).addBox(-3.0F, -10.5F, -2.1F, 6.0F, 6.5F, 0.3F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition brokenRibsData = bodyData.addOrReplaceChild("broken_ribs", CubeListBuilder.create().texOffs(60, 91).addBox(-3.2F, -10.0F, -2.7F, 2.4F, 0.8F, 0.9F).texOffs(0, 94).addBox(-3.2F, -8.4F, -2.7F, 2.1F, 0.8F, 0.9F).texOffs(4, 94).addBox(-3.2F, -6.8F, -2.7F, 1.8F, 0.8F, 0.9F).texOffs(6, 94).addBox(-3.2F, -5.2F, -2.7F, 1.5F, 0.8F, 0.9F).texOffs(8, 94).addBox(0.9F, -10.0F, -2.7F, 2.3F, 0.8F, 0.9F).texOffs(12, 94).addBox(1.2F, -8.4F, -2.7F, 2.0F, 0.8F, 0.9F).texOffs(14, 94).addBox(1.5F, -6.8F, -2.7F, 1.7F, 0.8F, 0.9F).texOffs(16, 94).addBox(1.8F, -5.2F, -2.7F, 1.4F, 0.8F, 0.9F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition heartData = bodyData.addOrReplaceChild("heart", CubeListBuilder.create().texOffs(58, 84).addBox(-1.1F, -1.1F, -0.8F, 2.2F, 2.2F, 1.4F),
                PartPose.offsetAndRotation(0.4F, -7.2F, -2.3F, 0.00F, 0.00F, 0.00F));
        PartDefinition spineData = bodyData.addOrReplaceChild("spine", CubeListBuilder.create().texOffs(48, 91).addBox(-0.6F, -11.3F, 1.9F, 1.2F, 1.0F, 0.9F).texOffs(50, 91).addBox(-0.6F, -9.6F, 1.9F, 1.2F, 1.0F, 0.9F).texOffs(52, 91).addBox(-0.6F, -7.8F, 1.9F, 1.2F, 1.0F, 0.9F).texOffs(54, 91).addBox(-0.6F, -6.1F, 1.9F, 1.2F, 1.0F, 0.9F).texOffs(56, 91).addBox(-0.6F, -4.3F, 1.9F, 1.2F, 1.0F, 0.9F).texOffs(58, 91).addBox(-0.6F, -2.6F, 1.9F, 1.2F, 1.0F, 0.9F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        return LayerDefinition.create(modelData, 64, 128);
    }

    @Override
    public void setupAnim(SplitfaceEntity entity, float limbAngle, float limbDistance,
                          float age, float headYaw, float headPitch) {
        float attack = entity.getAggroAnim(age - entity.tickCount); // 0~1, 부드럽게 올라가고 내려감
        float strike = attack;
        float hurt = entity.hurtTime > 0 ? entity.hurtTime / 10.0F : 0.0F;
        float death = Math.min(1.0F, entity.deathTime / 20.0F);
        float swing = this.attackTime;
        int kind = entity.getAttackKind();
        float kSlam = kind == 0 ? 1.0F : 0.0F;
        float kSweep = kind == 1 ? 1.0F : 0.0F;
        float kBite = kind == 2 ? 1.0F : 0.0F;
        this.body.xRot = 0.35F+attack*0.2F+Math.abs(Mth.sin((limbAngle*0.6662F)))*0.12F*limbDistance+Mth.sin(age*0.06F)*0.04F+kSlam*(-Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.35F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.65F)+kSweep*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.2F+kBite*(-Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.3F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.55F)-hurt*0.35F;
        this.body.yRot = Mth.sin((limbAngle*0.6662F))*0.25F*limbDistance+Mth.sin(age*0.031F)*0.06F+kSlam*(Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.35F-Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.45F)+kSweep*(Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.75F-Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*1.05F)+kBite*Mth.sin(swing*Mth.PI*4.0F)*0.1F;
        this.body.zRot = Mth.sin((limbAngle*0.6662F))*0.18F*limbDistance+Mth.sin(age*0.04F)*0.05F+kSweep*Mth.sin(swing*Mth.PI)*0.15F+hurt*Mth.sin(age*3.0F)*0.15F;
        this.body.yScale = 1.0F+Mth.sin(age*0.06F)*0.03F+Math.abs(Mth.sin((limbAngle*0.6662F)))*0.05F*limbDistance;
        this.body.xScale = 1.0F-Mth.sin(age*0.06F)*0.015F;
        this.head.xRot = headPitch*0.0175F*0.7F-0.25F-attack*0.15F+Mth.sin((limbAngle*0.6662F)*2.0F-1.0F)*0.1F*limbDistance-kSlam*Mth.sin(swing*Mth.PI)*0.3F+kBite*(-Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.5F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.45F)-hurt*0.7F;
        this.head.yRot = headYaw*0.0175F*0.8F+(Mth.sin(age*0.017F+1.3F)*Mth.sin(age*0.017F+1.3F)*Mth.sin(age*0.017F+1.3F))*0.3F+Mth.sin((limbAngle*0.6662F)-0.8F)*0.12F*limbDistance+kSweep*Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.3F+hurt*0.4F;
        this.head.zRot = (Mth.sin(age*0.023F)*Mth.sin(age*0.023F)*Mth.sin(age*0.023F))*0.45F-Mth.sin((limbAngle*0.6662F)-0.9F)*0.3F*limbDistance+attack*Mth.sin(age*1.1F)*0.05F+kBite*Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.35F+hurt*0.35F;
        this.head.z = -0.5F-kBite*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*3.5F;
        this.head.y = -12.0F+kBite*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*1.0F;
        this.skullRight.yRot = (0.22F+(Mth.sin(age*0.08F)+1.0F)*0.12F*(1.0F-attack)+attack*(0.75F+Mth.sin(age*0.5F)*0.1F)+kSlam*Mth.sin(swing*Mth.PI)*0.8F+kSweep*Mth.sin(swing*Mth.PI)*0.4F+kBite*(Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*1.0F-Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.95F)+hurt*0.4F);
        this.skullLeft.yRot = -(0.22F+(Mth.sin(age*0.08F)+1.0F)*0.12F*(1.0F-attack)+attack*(0.75F+Mth.sin(age*0.5F)*0.1F)+kSlam*Mth.sin(swing*Mth.PI)*0.8F+kSweep*Mth.sin(swing*Mth.PI)*0.4F+kBite*(Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*1.0F-Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.95F)+hurt*0.4F);
        this.tongue1.xRot = 0.3F+Mth.sin(age*0.12F)*0.15F+Math.abs(Mth.sin((limbAngle*0.6662F)))*0.25F*limbDistance+attack*0.3F-kBite*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*1.3F;
        this.tongue2.xRot = 0.4F+Mth.sin(age*0.12F+0.8F)*0.25F+Math.abs(Mth.sin((limbAngle*0.6662F)))*0.2F*limbDistance-kBite*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.6F;
        this.tongue2.yRot = Mth.sin(age*0.09F)*0.3F+Mth.sin((limbAngle*0.6662F))*0.3F*limbDistance+kBite*Mth.sin(swing*Mth.PI*6.0F)*0.6F;
        this.tongue3.xRot = 0.5F+Mth.sin(age*0.12F+1.6F)*0.35F-kBite*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.5F;
        this.rightArm.xRot = (1.0F-attack)*(-0.45F+Mth.sin((limbAngle*0.6662F)+Mth.PI-0.6F)*0.3F*limbDistance+Mth.sin(age*0.05F)*0.04F)+attack*(-1.3F+Mth.sin(age*0.09F)*0.08F)+kSlam*(-Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*1.4F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*1.7F)+kSweep*(-Mth.sin(swing*Mth.PI)*0.25F)+kBite*(-Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.4F);
        this.rightArm.zRot = 0.15F+Math.abs(Mth.sin((limbAngle*0.6662F)))*0.08F*limbDistance+attack*0.1F+kSweep*(Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*1.15F-Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.2F)+kBite*Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.5F;
        this.rightArm.yRot = kSweep*(Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.6F-Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*1.35F);
        this.rightForearm.xRot = -1.8F+attack*0.5F+Mth.sin(age*0.07F)*0.06F+Mth.sin((limbAngle*0.6662F)+Mth.PI)*0.12F*limbDistance+kSlam*(-Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.4F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*1.0F)+kSweep*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.6F;
        this.scythe.xRot = -0.6F+Mth.sin(age*0.04F)*0.05F+kSlam*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.6F+kSweep*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.4F;
        this.leftArm.xRot = (1.0F-attack)*(-0.75F+Mth.sin((limbAngle*0.6662F)-0.7F)*0.55F*limbDistance+Mth.sin(age*0.055F+1.0F)*0.05F)+attack*(-1.55F+Mth.sin(age*0.13F)*0.12F)+kSlam*(-Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.4F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*1.2F)+kSweep*Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.5F+kBite*(-Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.5F+Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.4F);
        this.leftArm.zRot = -0.12F-Math.abs(Mth.sin((limbAngle*0.6662F)))*0.12F*limbDistance-attack*0.2F-kBite*Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.7F-kSweep*Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.3F;
        this.fingers.xRot = 0.35F+Mth.sin(age*0.25F)*0.15F+attack*(0.3F+Mth.sin(age*0.6F)*0.25F)+kBite*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.6F;
        this.rightLeg.xRot = Mth.cos(limbAngle*0.6662F)*(0.9F+0.35F*Math.min(1.0F,attack*limbDistance*1.2F))*limbDistance-0.1F*Math.min(1.0F,attack*limbDistance*1.2F)+kSlam*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.3F-kBite*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.5F;
        this.rightShin.xRot = (0.12F+Math.max(0.0F,Mth.sin(limbAngle*0.6662F+0.3F))*(1.0F+0.9F*Math.min(1.0F,attack*limbDistance*1.2F)))*limbDistance+kBite*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.6F+kSlam*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.35F;
        this.leftLeg.xRot = Mth.cos(limbAngle*0.6662F+Mth.PI-0.35F)*(0.5F+0.2F*Math.min(1.0F,attack*limbDistance*1.2F))*limbDistance-0.05F*Math.min(1.0F,attack*limbDistance*1.2F)-kSlam*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.25F+kBite*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.4F;
        this.leftShin.xRot = (0.06F+Math.max(0.0F,Mth.sin(limbAngle*0.6662F+Mth.PI-0.05F))*(0.45F+0.4F*Math.min(1.0F,attack*limbDistance*1.2F)))*limbDistance+kSlam*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.2F;
        this.rightLeg.y = 12.0F+(12.0F-Math.max(6.0F*Mth.cos(Mth.cos(limbAngle*0.6662F)*(0.9F+0.35F*Math.min(1.0F,attack*limbDistance*1.2F))*limbDistance-0.1F*Math.min(1.0F,attack*limbDistance*1.2F)+kSlam*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.3F-kBite*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.5F)+6.0F*Mth.cos(Mth.cos(limbAngle*0.6662F)*(0.9F+0.35F*Math.min(1.0F,attack*limbDistance*1.2F))*limbDistance-0.1F*Math.min(1.0F,attack*limbDistance*1.2F)+kSlam*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.3F-kBite*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.5F+(0.12F+Math.max(0.0F,Mth.sin(limbAngle*0.6662F+0.3F))*(1.0F+0.9F*Math.min(1.0F,attack*limbDistance*1.2F)))*limbDistance+kBite*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.6F+kSlam*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.35F),6.0F*Mth.cos(Mth.cos(limbAngle*0.6662F+Mth.PI-0.35F)*(0.5F+0.2F*Math.min(1.0F,attack*limbDistance*1.2F))*limbDistance-0.05F*Math.min(1.0F,attack*limbDistance*1.2F)-kSlam*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.25F+kBite*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.4F)+6.0F*Mth.cos(Mth.cos(limbAngle*0.6662F+Mth.PI-0.35F)*(0.5F+0.2F*Math.min(1.0F,attack*limbDistance*1.2F))*limbDistance-0.05F*Math.min(1.0F,attack*limbDistance*1.2F)-kSlam*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.25F+kBite*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.4F+(0.06F+Math.max(0.0F,Mth.sin(limbAngle*0.6662F+Mth.PI-0.05F))*(0.45F+0.4F*Math.min(1.0F,attack*limbDistance*1.2F)))*limbDistance+kSlam*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.2F)));
        this.leftLeg.y = 12.0F+(12.0F-Math.max(6.0F*Mth.cos(Mth.cos(limbAngle*0.6662F)*(0.9F+0.35F*Math.min(1.0F,attack*limbDistance*1.2F))*limbDistance-0.1F*Math.min(1.0F,attack*limbDistance*1.2F)+kSlam*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.3F-kBite*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.5F)+6.0F*Mth.cos(Mth.cos(limbAngle*0.6662F)*(0.9F+0.35F*Math.min(1.0F,attack*limbDistance*1.2F))*limbDistance-0.1F*Math.min(1.0F,attack*limbDistance*1.2F)+kSlam*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.3F-kBite*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.5F+(0.12F+Math.max(0.0F,Mth.sin(limbAngle*0.6662F+0.3F))*(1.0F+0.9F*Math.min(1.0F,attack*limbDistance*1.2F)))*limbDistance+kBite*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.6F+kSlam*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.35F),6.0F*Mth.cos(Mth.cos(limbAngle*0.6662F+Mth.PI-0.35F)*(0.5F+0.2F*Math.min(1.0F,attack*limbDistance*1.2F))*limbDistance-0.05F*Math.min(1.0F,attack*limbDistance*1.2F)-kSlam*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.25F+kBite*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.4F)+6.0F*Mth.cos(Mth.cos(limbAngle*0.6662F+Mth.PI-0.35F)*(0.5F+0.2F*Math.min(1.0F,attack*limbDistance*1.2F))*limbDistance-0.05F*Math.min(1.0F,attack*limbDistance*1.2F)-kSlam*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.25F+kBite*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.4F+(0.06F+Math.max(0.0F,Mth.sin(limbAngle*0.6662F+Mth.PI-0.05F))*(0.45F+0.4F*Math.min(1.0F,attack*limbDistance*1.2F)))*limbDistance+kSlam*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.2F)));
        this.body.y = 12.0F+(12.0F-Math.max(6.0F*Mth.cos(Mth.cos(limbAngle*0.6662F)*(0.9F+0.35F*Math.min(1.0F,attack*limbDistance*1.2F))*limbDistance-0.1F*Math.min(1.0F,attack*limbDistance*1.2F)+kSlam*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.3F-kBite*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.5F)+6.0F*Mth.cos(Mth.cos(limbAngle*0.6662F)*(0.9F+0.35F*Math.min(1.0F,attack*limbDistance*1.2F))*limbDistance-0.1F*Math.min(1.0F,attack*limbDistance*1.2F)+kSlam*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.3F-kBite*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.5F+(0.12F+Math.max(0.0F,Mth.sin(limbAngle*0.6662F+0.3F))*(1.0F+0.9F*Math.min(1.0F,attack*limbDistance*1.2F)))*limbDistance+kBite*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.6F+kSlam*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.35F),6.0F*Mth.cos(Mth.cos(limbAngle*0.6662F+Mth.PI-0.35F)*(0.5F+0.2F*Math.min(1.0F,attack*limbDistance*1.2F))*limbDistance-0.05F*Math.min(1.0F,attack*limbDistance*1.2F)-kSlam*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.25F+kBite*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.4F)+6.0F*Mth.cos(Mth.cos(limbAngle*0.6662F+Mth.PI-0.35F)*(0.5F+0.2F*Math.min(1.0F,attack*limbDistance*1.2F))*limbDistance-0.05F*Math.min(1.0F,attack*limbDistance*1.2F)-kSlam*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.25F+kBite*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.4F+(0.06F+Math.max(0.0F,Mth.sin(limbAngle*0.6662F+Mth.PI-0.05F))*(0.45F+0.4F*Math.min(1.0F,attack*limbDistance*1.2F)))*limbDistance+kSlam*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.2F)));
        this.leftForearm.xRot = -0.15F-Math.max(0.0F,Mth.sin((limbAngle*0.6662F)-1.4F))*0.35F*limbDistance-attack*(0.35F+Mth.sin(age*0.13F+1.0F)*0.15F)+kSlam*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.4F-kBite*Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.4F;
        this.leftLeg.zRot = -0.08F-Math.abs(Mth.sin(limbAngle*0.6662F))*0.12F*limbDistance;
        this.mouthTentacleA1.xScale = Math.min(1.0F,Math.max(0.0F,((0.22F+(Mth.sin(age*0.08F)+1.0F)*0.12F*(1.0F-attack)+attack*(0.75F+Mth.sin(age*0.5F)*0.1F)+kSlam*Mth.sin(swing*Mth.PI)*0.8F+kSweep*Mth.sin(swing*Mth.PI)*0.4F+kBite*(Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*1.0F-Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.95F)+hurt*0.4F)-0.3F)/0.45F));
        this.mouthTentacleA1.yScale = Math.min(1.0F,Math.max(0.0F,((0.22F+(Mth.sin(age*0.08F)+1.0F)*0.12F*(1.0F-attack)+attack*(0.75F+Mth.sin(age*0.5F)*0.1F)+kSlam*Mth.sin(swing*Mth.PI)*0.8F+kSweep*Mth.sin(swing*Mth.PI)*0.4F+kBite*(Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*1.0F-Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.95F)+hurt*0.4F)-0.3F)/0.45F));
        this.mouthTentacleA1.zScale = Math.min(1.0F,Math.max(0.0F,((0.22F+(Mth.sin(age*0.08F)+1.0F)*0.12F*(1.0F-attack)+attack*(0.75F+Mth.sin(age*0.5F)*0.1F)+kSlam*Mth.sin(swing*Mth.PI)*0.8F+kSweep*Mth.sin(swing*Mth.PI)*0.4F+kBite*(Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*1.0F-Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.95F)+hurt*0.4F)-0.3F)/0.45F));
        this.mouthTentacleB1.xScale = Math.min(1.0F,Math.max(0.0F,((0.22F+(Mth.sin(age*0.08F)+1.0F)*0.12F*(1.0F-attack)+attack*(0.75F+Mth.sin(age*0.5F)*0.1F)+kSlam*Mth.sin(swing*Mth.PI)*0.8F+kSweep*Mth.sin(swing*Mth.PI)*0.4F+kBite*(Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*1.0F-Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.95F)+hurt*0.4F)-0.3F)/0.45F));
        this.mouthTentacleB1.yScale = Math.min(1.0F,Math.max(0.0F,((0.22F+(Mth.sin(age*0.08F)+1.0F)*0.12F*(1.0F-attack)+attack*(0.75F+Mth.sin(age*0.5F)*0.1F)+kSlam*Mth.sin(swing*Mth.PI)*0.8F+kSweep*Mth.sin(swing*Mth.PI)*0.4F+kBite*(Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*1.0F-Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.95F)+hurt*0.4F)-0.3F)/0.45F));
        this.mouthTentacleB1.zScale = Math.min(1.0F,Math.max(0.0F,((0.22F+(Mth.sin(age*0.08F)+1.0F)*0.12F*(1.0F-attack)+attack*(0.75F+Mth.sin(age*0.5F)*0.1F)+kSlam*Mth.sin(swing*Mth.PI)*0.8F+kSweep*Mth.sin(swing*Mth.PI)*0.4F+kBite*(Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*1.0F-Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.95F)+hurt*0.4F)-0.3F)/0.45F));
        this.mouthTentacleC1.xScale = Math.min(1.0F,Math.max(0.0F,((0.22F+(Mth.sin(age*0.08F)+1.0F)*0.12F*(1.0F-attack)+attack*(0.75F+Mth.sin(age*0.5F)*0.1F)+kSlam*Mth.sin(swing*Mth.PI)*0.8F+kSweep*Mth.sin(swing*Mth.PI)*0.4F+kBite*(Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*1.0F-Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.95F)+hurt*0.4F)-0.3F)/0.45F));
        this.mouthTentacleC1.yScale = Math.min(1.0F,Math.max(0.0F,((0.22F+(Mth.sin(age*0.08F)+1.0F)*0.12F*(1.0F-attack)+attack*(0.75F+Mth.sin(age*0.5F)*0.1F)+kSlam*Mth.sin(swing*Mth.PI)*0.8F+kSweep*Mth.sin(swing*Mth.PI)*0.4F+kBite*(Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*1.0F-Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.95F)+hurt*0.4F)-0.3F)/0.45F));
        this.mouthTentacleC1.zScale = Math.min(1.0F,Math.max(0.0F,((0.22F+(Mth.sin(age*0.08F)+1.0F)*0.12F*(1.0F-attack)+attack*(0.75F+Mth.sin(age*0.5F)*0.1F)+kSlam*Mth.sin(swing*Mth.PI)*0.8F+kSweep*Mth.sin(swing*Mth.PI)*0.4F+kBite*(Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*1.0F-Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.95F)+hurt*0.4F)-0.3F)/0.45F));
        this.heart.xScale = 1.0F+Math.abs(Mth.sin(age*(0.18F+attack*0.17F)))*0.18F;
        this.heart.yScale = 1.0F+Math.abs(Mth.sin(age*(0.18F+attack*0.17F)))*0.22F;
        this.fleshStringA.xScale = Math.max(0.3F,((0.22F+(Mth.sin(age*0.08F)+1.0F)*0.12F*(1.0F-attack)+attack*(0.75F+Mth.sin(age*0.5F)*0.1F)+kSlam*Mth.sin(swing*Mth.PI)*0.8F+kSweep*Mth.sin(swing*Mth.PI)*0.4F+kBite*(Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*1.0F-Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.95F)+hurt*0.4F))*14.0F-1.5F);
        this.fleshStringA.y = -8.6F+Math.max(0.0F,((0.22F+(Mth.sin(age*0.08F)+1.0F)*0.12F*(1.0F-attack)+attack*(0.75F+Mth.sin(age*0.5F)*0.1F)+kSlam*Mth.sin(swing*Mth.PI)*0.8F+kSweep*Mth.sin(swing*Mth.PI)*0.4F+kBite*(Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*1.0F-Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.95F)+hurt*0.4F))-0.3F)*1.5F+Mth.sin(age*0.1F+0.0F)*0.2F;
        this.fleshStringB.xScale = Math.max(0.3F,((0.22F+(Mth.sin(age*0.08F)+1.0F)*0.12F*(1.0F-attack)+attack*(0.75F+Mth.sin(age*0.5F)*0.1F)+kSlam*Mth.sin(swing*Mth.PI)*0.8F+kSweep*Mth.sin(swing*Mth.PI)*0.4F+kBite*(Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*1.0F-Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.95F)+hurt*0.4F))*14.0F-1.5F);
        this.fleshStringB.y = -6.8F+Math.max(0.0F,((0.22F+(Mth.sin(age*0.08F)+1.0F)*0.12F*(1.0F-attack)+attack*(0.75F+Mth.sin(age*0.5F)*0.1F)+kSlam*Mth.sin(swing*Mth.PI)*0.8F+kSweep*Mth.sin(swing*Mth.PI)*0.4F+kBite*(Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*1.0F-Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.95F)+hurt*0.4F))-0.3F)*1.5F+Mth.sin(age*0.1F+0.7F)*0.2F;
        this.fleshStringC.xScale = Math.max(0.3F,((0.22F+(Mth.sin(age*0.08F)+1.0F)*0.12F*(1.0F-attack)+attack*(0.75F+Mth.sin(age*0.5F)*0.1F)+kSlam*Mth.sin(swing*Mth.PI)*0.8F+kSweep*Mth.sin(swing*Mth.PI)*0.4F+kBite*(Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*1.0F-Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.95F)+hurt*0.4F))*14.0F-1.5F);
        this.fleshStringC.y = -4.9F+Math.max(0.0F,((0.22F+(Mth.sin(age*0.08F)+1.0F)*0.12F*(1.0F-attack)+attack*(0.75F+Mth.sin(age*0.5F)*0.1F)+kSlam*Mth.sin(swing*Mth.PI)*0.8F+kSweep*Mth.sin(swing*Mth.PI)*0.4F+kBite*(Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*1.0F-Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.95F)+hurt*0.4F))-0.3F)*1.5F+Mth.sin(age*0.1F+1.4F)*0.2F;
        this.fleshStringD.xScale = Math.max(0.3F,((0.22F+(Mth.sin(age*0.08F)+1.0F)*0.12F*(1.0F-attack)+attack*(0.75F+Mth.sin(age*0.5F)*0.1F)+kSlam*Mth.sin(swing*Mth.PI)*0.8F+kSweep*Mth.sin(swing*Mth.PI)*0.4F+kBite*(Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*1.0F-Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.95F)+hurt*0.4F))*14.0F-1.5F);
        this.fleshStringD.y = -3.3F+Math.max(0.0F,((0.22F+(Mth.sin(age*0.08F)+1.0F)*0.12F*(1.0F-attack)+attack*(0.75F+Mth.sin(age*0.5F)*0.1F)+kSlam*Mth.sin(swing*Mth.PI)*0.8F+kSweep*Mth.sin(swing*Mth.PI)*0.4F+kBite*(Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*1.0F-Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.95F)+hurt*0.4F))-0.3F)*1.5F+Mth.sin(age*0.1F+2.1F)*0.2F;
        this.droolA.yScale = 0.8F+Mth.sin(age*0.05F+0.0F)*0.35F+attack*0.4F+Math.abs(Mth.sin((limbAngle*0.6662F)))*0.3F*limbDistance;
        this.droolA.xRot = -(0.0F-0.25F-attack*0.15F)+Mth.sin((limbAngle*0.6662F)*2.0F+0.0F)*0.25F*limbDistance+Mth.sin(age*0.07F+0.0F)*0.1F;
        this.droolB.yScale = 0.8F+Mth.sin(age*0.05F+2.0F)*0.35F+attack*0.4F+Math.abs(Mth.sin((limbAngle*0.6662F)))*0.3F*limbDistance;
        this.droolB.xRot = -(0.0F-0.25F-attack*0.15F)+Mth.sin((limbAngle*0.6662F)*2.0F+2.0F)*0.25F*limbDistance+Mth.sin(age*0.07F+2.0F)*0.1F;
        this.brokenRibs.zScale = 1.0F+Mth.sin(age*0.06F)*0.15F;
        this.mutArmAUpper.xRot = 2.5F+Mth.sin(age*0.05F+8.0F)*0.2F-attack*0.85F-kSlam*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.4F-kBite*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.7F;
        this.mutArmAUpper.zRot = 0.55F+Mth.cos(age*0.04F+8.0F)*0.15F*1F+kBite*Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.3F*1F;
        this.mutArmAFore.xRot = -0.9F+Mth.sin(age*0.09F+8.0F)*0.4F-attack*0.6F-Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.6F;
        this.mutArmAHand.xRot = 0.3F+Math.abs(Mth.sin(age*0.3F+8.0F))*0.6F+attack*0.3F;
        this.mutArmBUpper.xRot = 2.45F+Mth.sin(age*0.05F+9.7F)*0.2F-attack*0.85F-kSlam*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.4F-kBite*Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.7F;
        this.mutArmBUpper.zRot = -0.55F+Mth.cos(age*0.04F+9.7F)*0.15F*-1F+kBite*Math.max(0.0F,Mth.sin(swing*Mth.PI*2.0F))*0.3F*-1F;
        this.mutArmBFore.xRot = -0.9F+Mth.sin(age*0.09F+9.7F)*0.4F-attack*0.6F-Math.max(0.0F,-Mth.sin(swing*Mth.PI*2.0F))*0.6F;
        this.mutArmBHand.xRot = 0.3F+Math.abs(Mth.sin(age*0.3F+9.7F))*0.6F+attack*0.3F;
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
        { // back_tentacle_c: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] backTentacleCSegs = {this.backTentacleC2, this.backTentacleC3, this.backTentacleC4, this.backTentacleC5, this.backTentacleC6, this.backTentacleC7};
            float tw = twitch(age, 5.00F) * 0.50F;
            for (int i = 0; i < backTentacleCSegs.length; i++) {
                float f = (i + 1) / (float) backTentacleCSegs.length;
                float wave = Mth.sin(age * 0.108F - i * 0.55F + 5.00F);
                float live = (-0.15F + (0.45F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.70F * f) * 0.667F;
                backTentacleCSegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                backTentacleCSegs[i].zRot = 0.16F * f * Mth.cos(age * 0.076F - i * 0.55F + 5.00F);
            }
            this.backTentacleC1.xRot = 2.00F + Mth.sin(age * 0.054F + 5.00F) * 0.1F + tw * 0.05F;
            this.backTentacleC1.zRot = 0.10F + Mth.cos(age * 0.043F + 5.00F) * 0.08F;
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
            this.mouthTentacleA1.xRot = 2.40F + Mth.sin(age * 0.086F + 0.00F) * 0.1F + tw * 0.05F;
            this.mouthTentacleA1.zRot = 0.50F + Mth.cos(age * 0.068F + 0.00F) * 0.08F;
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
            this.mouthTentacleB1.xRot = 2.50F + Mth.sin(age * 0.086F + 1.40F) * 0.1F + tw * 0.05F;
            this.mouthTentacleB1.zRot = -0.50F + Mth.cos(age * 0.068F + 1.40F) * 0.08F;
        }
        { // mouth_tentacle_c: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] mouthTentacleCSegs = {this.mouthTentacleC2, this.mouthTentacleC3, this.mouthTentacleC4, this.mouthTentacleC5, this.mouthTentacleC6};
            float tw = twitch(age, 2.80F) * 0.50F;
            for (int i = 0; i < mouthTentacleCSegs.length; i++) {
                float f = (i + 1) / (float) mouthTentacleCSegs.length;
                float wave = Mth.sin(age * 0.171F - i * 0.55F + 2.80F);
                float live = (0.12F + (0.60F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * -1.10F * f) * 0.800F;
                mouthTentacleCSegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                mouthTentacleCSegs[i].zRot = 0.16F * f * Mth.cos(age * 0.120F - i * 0.55F + 2.80F);
            }
            this.mouthTentacleC1.xRot = 2.90F + Mth.sin(age * 0.086F + 2.80F) * 0.1F + tw * 0.05F;
            this.mouthTentacleC1.zRot = 0.00F + Mth.cos(age * 0.068F + 2.80F) * 0.08F;
        }
        { // arm_tentacle_a: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] armTentacleASegs = {this.armTentacleA2, this.armTentacleA3, this.armTentacleA4, this.armTentacleA5, this.armTentacleA6, this.armTentacleA7, this.armTentacleA8};
            float tw = twitch(age, 0.00F) * 0.50F;
            for (int i = 0; i < armTentacleASegs.length; i++) {
                float f = (i + 1) / (float) armTentacleASegs.length;
                float wave = Mth.sin(age * 0.153F - i * 0.55F + 0.00F);
                float live = (0.15F + (0.65F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.60F * f) * 0.571F;
                armTentacleASegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                armTentacleASegs[i].zRot = 0.16F * f * Mth.cos(age * 0.107F - i * 0.55F + 0.00F);
            }
            this.armTentacleA1.xRot = 0.30F + Mth.sin(age * 0.077F + 0.00F) * 0.1F + tw * 0.05F;
            this.armTentacleA1.zRot = -0.30F + Mth.cos(age * 0.061F + 0.00F) * 0.08F;
        }
        { // arm_tentacle_b: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] armTentacleBSegs = {this.armTentacleB2, this.armTentacleB3, this.armTentacleB4, this.armTentacleB5, this.armTentacleB6, this.armTentacleB7};
            float tw = twitch(age, 1.30F) * 0.50F;
            for (int i = 0; i < armTentacleBSegs.length; i++) {
                float f = (i + 1) / (float) armTentacleBSegs.length;
                float wave = Mth.sin(age * 0.153F - i * 0.55F + 1.30F);
                float live = (0.15F + (0.65F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.60F * f) * 0.667F;
                armTentacleBSegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                armTentacleBSegs[i].zRot = 0.16F * f * Mth.cos(age * 0.107F - i * 0.55F + 1.30F);
            }
            this.armTentacleB1.xRot = 0.10F + Mth.sin(age * 0.077F + 1.30F) * 0.1F + tw * 0.05F;
            this.armTentacleB1.zRot = 0.30F + Mth.cos(age * 0.061F + 1.30F) * 0.08F;
        }
        { // mut_gut_a: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] mutGutASegs = {this.mutGutA2, this.mutGutA3};
            float tw = twitch(age, 1.30F) * 0.15F;
            for (int i = 0; i < mutGutASegs.length; i++) {
                float f = (i + 1) / (float) mutGutASegs.length;
                float wave = Mth.sin(age * 0.027F - i * 0.40F + 1.30F);
                float live = (0.05F + (0.08F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 1.000F;
                mutGutASegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                mutGutASegs[i].zRot = 0.10F * f * Mth.cos(age * 0.019F - i * 0.40F + 1.30F);
            }
            this.mutGutA1.xRot = -0.42F + Mth.sin(age * 0.013F + 1.30F) * 0.1F + tw * 0.05F;
            this.mutGutA1.zRot = 0.12F + Mth.cos(age * 0.011F + 1.30F) * 0.08F;
        }
        { // mut_gut_b: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] mutGutBSegs = {this.mutGutB2, this.mutGutB3};
            float tw = twitch(age, 3.10F) * 0.15F;
            for (int i = 0; i < mutGutBSegs.length; i++) {
                float f = (i + 1) / (float) mutGutBSegs.length;
                float wave = Mth.sin(age * 0.027F - i * 0.40F + 3.10F);
                float live = (0.05F + (0.08F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 1.000F;
                mutGutBSegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                mutGutBSegs[i].zRot = 0.10F * f * Mth.cos(age * 0.019F - i * 0.40F + 3.10F);
            }
            this.mutGutB1.xRot = -0.42F + Mth.sin(age * 0.013F + 3.10F) * 0.1F + tw * 0.05F;
            this.mutGutB1.zRot = -0.15F + Mth.cos(age * 0.011F + 3.10F) * 0.08F;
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
