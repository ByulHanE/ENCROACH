package com.example.encroach.client.model;

import com.example.encroach.entity.infected.SplitHeadEntity;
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
 * 척추 뱀 모델 (텍스처 64x64).
 * Blockbench 에서 "Java Entity (Mojang mappings)"로 내보낸 코드의 createBodyLayer() 로
 * 교체할 수 있습니다. 부위 이름을 똑같이 맞추면 아래 애니메이션(setupAnim)도 그대로 작동합니다.
 */
public class SplitHeadModel extends EntityModel<SplitHeadEntity> {
    private final ModelPart root;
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
    private final ModelPart neckStump;
    private final ModelPart spine1;
    private final ModelPart spine2;
    private final ModelPart spine3;
    private final ModelPart spine4;
    private final ModelPart spine5;
    private final ModelPart spine6;
    private final ModelPart spine7;
    private final ModelPart spine8;
    private final ModelPart spine9;
    private final ModelPart tracheaA1;
    private final ModelPart tracheaA2;
    private final ModelPart tracheaA3;
    private final ModelPart tracheaA4;
    private final ModelPart tracheaA5;
    private final ModelPart tracheaA6;
    private final ModelPart tracheaA7;
    private final ModelPart tracheaB1;
    private final ModelPart tracheaB2;
    private final ModelPart tracheaB3;
    private final ModelPart tracheaB4;
    private final ModelPart tracheaB5;
    private final ModelPart tracheaB6;

    public SplitHeadModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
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
        this.neckStump = this.head.getChild("neck_stump");
        this.spine1 = this.head.getChild("spine1");
        this.spine2 = this.spine1.getChild("spine2");
        this.spine3 = this.spine2.getChild("spine3");
        this.spine4 = this.spine3.getChild("spine4");
        this.spine5 = this.spine4.getChild("spine5");
        this.spine6 = this.spine5.getChild("spine6");
        this.spine7 = this.spine6.getChild("spine7");
        this.spine8 = this.spine7.getChild("spine8");
        this.spine9 = this.spine8.getChild("spine9");
        this.tracheaA1 = this.head.getChild("trachea_a1");
        this.tracheaA2 = this.tracheaA1.getChild("trachea_a2");
        this.tracheaA3 = this.tracheaA2.getChild("trachea_a3");
        this.tracheaA4 = this.tracheaA3.getChild("trachea_a4");
        this.tracheaA5 = this.tracheaA4.getChild("trachea_a5");
        this.tracheaA6 = this.tracheaA5.getChild("trachea_a6");
        this.tracheaA7 = this.tracheaA6.getChild("trachea_a7");
        this.tracheaB1 = this.head.getChild("trachea_b1");
        this.tracheaB2 = this.tracheaB1.getChild("trachea_b2");
        this.tracheaB3 = this.tracheaB2.getChild("trachea_b3");
        this.tracheaB4 = this.tracheaB3.getChild("trachea_b4");
        this.tracheaB5 = this.tracheaB4.getChild("trachea_b5");
        this.tracheaB6 = this.tracheaB5.getChild("trachea_b6");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition r = modelData.getRoot();
        PartDefinition headData = r.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 2.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 22.0F, 0.0F, 0.05F, 0.00F, 0.00F));
        PartDefinition mouthTentacleA1Data = headData.addOrReplaceChild("mouth_tentacle_a1", CubeListBuilder.create().texOffs(0, 22).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(-0.8F, -5.0F, -2.0F, 2.40F, 0.00F, 0.50F));
        PartDefinition mouthTentacleA2Data = mouthTentacleA1Data.addOrReplaceChild("mouth_tentacle_a2", CubeListBuilder.create().texOffs(8, 22).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleA3Data = mouthTentacleA2Data.addOrReplaceChild("mouth_tentacle_a3", CubeListBuilder.create().texOffs(0, 26).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleA4Data = mouthTentacleA3Data.addOrReplaceChild("mouth_tentacle_a4", CubeListBuilder.create().texOffs(4, 26).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleA5Data = mouthTentacleA4Data.addOrReplaceChild("mouth_tentacle_a5", CubeListBuilder.create().texOffs(8, 26).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleA6Data = mouthTentacleA5Data.addOrReplaceChild("mouth_tentacle_a6", CubeListBuilder.create().texOffs(12, 26).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleA7Data = mouthTentacleA6Data.addOrReplaceChild("mouth_tentacle_a7", CubeListBuilder.create().texOffs(16, 26).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleB1Data = headData.addOrReplaceChild("mouth_tentacle_b1", CubeListBuilder.create().texOffs(16, 22).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.8F, -5.0F, -2.0F, 2.50F, 0.00F, -0.50F));
        PartDefinition mouthTentacleB2Data = mouthTentacleB1Data.addOrReplaceChild("mouth_tentacle_b2", CubeListBuilder.create().texOffs(24, 22).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleB3Data = mouthTentacleB2Data.addOrReplaceChild("mouth_tentacle_b3", CubeListBuilder.create().texOffs(20, 26).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleB4Data = mouthTentacleB3Data.addOrReplaceChild("mouth_tentacle_b4", CubeListBuilder.create().texOffs(24, 26).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleB5Data = mouthTentacleB4Data.addOrReplaceChild("mouth_tentacle_b5", CubeListBuilder.create().texOffs(28, 26).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleB6Data = mouthTentacleB5Data.addOrReplaceChild("mouth_tentacle_b6", CubeListBuilder.create().texOffs(32, 26).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleB7Data = mouthTentacleB6Data.addOrReplaceChild("mouth_tentacle_b7", CubeListBuilder.create().texOffs(36, 26).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleC1Data = headData.addOrReplaceChild("mouth_tentacle_c1", CubeListBuilder.create().texOffs(32, 22).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, -1.0F, 2.90F, 0.00F, 0.00F));
        PartDefinition mouthTentacleC2Data = mouthTentacleC1Data.addOrReplaceChild("mouth_tentacle_c2", CubeListBuilder.create().texOffs(40, 26).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleC3Data = mouthTentacleC2Data.addOrReplaceChild("mouth_tentacle_c3", CubeListBuilder.create().texOffs(44, 26).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleC4Data = mouthTentacleC3Data.addOrReplaceChild("mouth_tentacle_c4", CubeListBuilder.create().texOffs(48, 26).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleC5Data = mouthTentacleC4Data.addOrReplaceChild("mouth_tentacle_c5", CubeListBuilder.create().texOffs(52, 26).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition mouthTentacleC6Data = mouthTentacleC5Data.addOrReplaceChild("mouth_tentacle_c6", CubeListBuilder.create().texOffs(56, 26).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition throatData = headData.addOrReplaceChild("throat", CubeListBuilder.create().texOffs(48, 0).addBox(-1.5F, -7.0F, -3.0F, 3.0F, 6.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tongue1Data = headData.addOrReplaceChild("tongue1", CubeListBuilder.create().texOffs(16, 16).addBox(-1.0F, -1.0F, -4.0F, 2.0F, 2.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -4.0F, -2.0F, 0.30F, 0.00F, 0.00F));
        PartDefinition tongue2Data = tongue1Data.addOrReplaceChild("tongue2", CubeListBuilder.create().texOffs(48, 16).addBox(-1.0F, -1.0F, -3.0F, 2.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -4.0F, 0.40F, 0.00F, 0.00F));
        PartDefinition tongue3Data = tongue2Data.addOrReplaceChild("tongue3", CubeListBuilder.create().texOffs(56, 22).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -3.0F, 0.50F, 0.00F, 0.00F));
        PartDefinition skullRightData = headData.addOrReplaceChild("skull_right", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -8.0F, 4.0F, 8.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, -2.0F, 3.0F, 0.00F, 0.45F, 0.00F));
        PartDefinition teethRightData = skullRightData.addOrReplaceChild("teeth_right", CubeListBuilder.create().texOffs(34, 32).addBox(0.0F, -7.5F, -7.6F, 1.0F, 1.0F, 1.0F).texOffs(34, 32).addBox(0.0F, -5.7F, -7.6F, 1.0F, 1.0F, 1.0F).texOffs(34, 32).addBox(0.0F, -3.9F, -7.6F, 1.0F, 1.0F, 1.0F).texOffs(34, 32).addBox(0.0F, -2.1F, -7.6F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spikeRightData = skullRightData.addOrReplaceChild("spike_right", CubeListBuilder.create().texOffs(58, 16).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-2.5F, -8.0F, -3.0F, -0.40F, 0.00F, -0.35F));
        PartDefinition skullLeftData = headData.addOrReplaceChild("skull_left", CubeListBuilder.create().texOffs(24, 0).addBox(0.0F, -8.0F, -8.0F, 4.0F, 8.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, -2.0F, 3.0F, 0.00F, -0.45F, 0.00F));
        PartDefinition teethLeftData = skullLeftData.addOrReplaceChild("teeth_left", CubeListBuilder.create().texOffs(34, 32).addBox(-1.0F, -7.5F, -7.6F, 1.0F, 1.0F, 1.0F).texOffs(34, 32).addBox(-1.0F, -5.7F, -7.6F, 1.0F, 1.0F, 1.0F).texOffs(34, 32).addBox(-1.0F, -3.9F, -7.6F, 1.0F, 1.0F, 1.0F).texOffs(34, 32).addBox(-1.0F, -2.1F, -7.6F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spikeLeftData = skullLeftData.addOrReplaceChild("spike_left", CubeListBuilder.create().texOffs(28, 16).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(2.5F, -8.0F, -1.0F, -0.60F, 0.00F, 0.35F));
        PartDefinition fleshStringAData = headData.addOrReplaceChild("flesh_string_a", CubeListBuilder.create().texOffs(8, 34).addBox(-0.5F, -0.2F, -0.2F, 1.0F, 0.5F, 0.5F),
                PartPose.offsetAndRotation(0.0F, -8.6F, -4.6F, 0.00F, 0.00F, 0.00F));
        PartDefinition fleshStringBData = headData.addOrReplaceChild("flesh_string_b", CubeListBuilder.create().texOffs(38, 32).addBox(-0.5F, -0.3F, -0.3F, 1.0F, 0.6F, 0.6F),
                PartPose.offsetAndRotation(0.0F, -6.8F, -4.6F, 0.00F, 0.00F, 0.00F));
        PartDefinition fleshStringCData = headData.addOrReplaceChild("flesh_string_c", CubeListBuilder.create().texOffs(10, 34).addBox(-0.5F, -0.2F, -0.2F, 1.0F, 0.5F, 0.5F),
                PartPose.offsetAndRotation(0.0F, -4.9F, -4.6F, 0.00F, 0.00F, 0.00F));
        PartDefinition fleshStringDData = headData.addOrReplaceChild("flesh_string_d", CubeListBuilder.create().texOffs(40, 32).addBox(-0.5F, -0.3F, -0.3F, 1.0F, 0.6F, 0.6F),
                PartPose.offsetAndRotation(0.0F, -3.3F, -4.6F, 0.00F, 0.00F, 0.00F));
        PartDefinition droolAData = headData.addOrReplaceChild("drool_a", CubeListBuilder.create().texOffs(60, 26).addBox(-0.2F, 0.0F, -0.2F, 0.5F, 3.0F, 0.5F),
                PartPose.offsetAndRotation(-0.7F, -1.6F, -4.2F, 0.00F, 0.00F, 0.00F));
        PartDefinition droolBData = headData.addOrReplaceChild("drool_b", CubeListBuilder.create().texOffs(60, 26).addBox(-0.2F, 0.0F, -0.2F, 0.5F, 3.0F, 0.5F),
                PartPose.offsetAndRotation(0.8F, -1.6F, -3.6F, 0.00F, 0.00F, 0.00F));
        PartDefinition neckStumpData = headData.addOrReplaceChild("neck_stump", CubeListBuilder.create().texOffs(32, 16).addBox(-2.2F, -0.5F, -2.2F, 4.4F, 1.5F, 4.4F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine1Data = headData.addOrReplaceChild("spine1", CubeListBuilder.create().texOffs(60, 26).addBox(-0.9F, -0.9F, 0.0F, 1.8F, 1.8F, 1.6F).texOffs(56, 29).addBox(-1.2F, -1.2F, 1.4F, 2.4F, 2.4F, 0.6F).texOffs(38, 32).addBox(-0.3F, -2.1F, 0.4F, 0.6F, 1.2F, 0.6F),
                PartPose.offsetAndRotation(0.0F, -0.5F, 2.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine2Data = spine1Data.addOrReplaceChild("spine2", CubeListBuilder.create().texOffs(44, 29).addBox(-0.8F, -0.8F, 0.0F, 1.7F, 1.7F, 1.6F).texOffs(0, 32).addBox(-1.1F, -1.1F, 1.4F, 2.3F, 2.3F, 0.6F).texOffs(42, 32).addBox(-4.0F, -0.3F, 0.6F, 3.2F, 0.6F, 0.6F).texOffs(48, 32).addBox(0.8F, -0.3F, 0.6F, 3.2F, 0.6F, 0.6F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine3Data = spine2Data.addOrReplaceChild("spine3", CubeListBuilder.create().texOffs(48, 29).addBox(-0.8F, -0.8F, 0.0F, 1.6F, 1.6F, 1.6F).texOffs(8, 32).addBox(-1.1F, -1.1F, 1.4F, 2.2F, 2.2F, 0.6F).texOffs(38, 32).addBox(-0.3F, -2.0F, 0.4F, 0.6F, 1.2F, 0.6F).texOffs(54, 32).addBox(-3.4F, -0.3F, 0.6F, 2.6F, 0.6F, 0.6F).texOffs(58, 32).addBox(0.8F, -0.3F, 0.6F, 2.6F, 0.6F, 0.6F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine4Data = spine3Data.addOrReplaceChild("spine4", CubeListBuilder.create().texOffs(52, 29).addBox(-0.7F, -0.7F, 0.0F, 1.4F, 1.4F, 1.6F).texOffs(16, 32).addBox(-1.0F, -1.0F, 1.4F, 2.0F, 2.0F, 0.6F).texOffs(0, 34).addBox(-2.7F, -0.3F, 0.6F, 2.0F, 0.6F, 0.6F).texOffs(4, 34).addBox(0.7F, -0.3F, 0.6F, 2.0F, 0.6F, 0.6F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine5Data = spine4Data.addOrReplaceChild("spine5", CubeListBuilder.create().texOffs(60, 29).addBox(-0.7F, -0.7F, 0.0F, 1.3F, 1.3F, 1.6F).texOffs(22, 32).addBox(-1.0F, -1.0F, 1.4F, 1.9F, 1.9F, 0.6F).texOffs(38, 32).addBox(-0.3F, -1.9F, 0.4F, 0.6F, 1.2F, 0.6F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine6Data = spine5Data.addOrReplaceChild("spine6", CubeListBuilder.create().texOffs(4, 32).addBox(-0.6F, -0.6F, 0.0F, 1.2F, 1.2F, 1.6F).texOffs(26, 32).addBox(-0.9F, -0.9F, 1.4F, 1.8F, 1.8F, 0.6F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine7Data = spine6Data.addOrReplaceChild("spine7", CubeListBuilder.create().texOffs(12, 32).addBox(-0.5F, -0.5F, 0.0F, 1.1F, 1.1F, 1.6F).texOffs(28, 32).addBox(-0.8F, -0.8F, 1.4F, 1.7F, 1.7F, 0.6F).texOffs(38, 32).addBox(-0.3F, -1.7F, 0.4F, 0.6F, 1.2F, 0.6F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine8Data = spine7Data.addOrReplaceChild("spine8", CubeListBuilder.create().texOffs(20, 32).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 1.6F).texOffs(30, 32).addBox(-0.8F, -0.8F, 1.4F, 1.6F, 1.6F, 0.6F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine9Data = spine8Data.addOrReplaceChild("spine9", CubeListBuilder.create().texOffs(24, 32).addBox(-0.4F, -0.4F, 0.0F, 0.8F, 0.8F, 1.6F).texOffs(32, 32).addBox(-0.7F, -0.7F, 1.4F, 1.4F, 1.4F, 0.6F).texOffs(38, 32).addBox(-0.3F, -1.6F, 0.4F, 0.6F, 1.2F, 0.6F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tracheaA1Data = headData.addOrReplaceChild("trachea_a1", CubeListBuilder.create().texOffs(40, 22).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.4F, 2.0F),
                PartPose.offsetAndRotation(-1.2F, 0.6F, 1.0F, 1.75F, 0.00F, 0.50F));
        PartDefinition tracheaA2Data = tracheaA1Data.addOrReplaceChild("trachea_a2", CubeListBuilder.create().texOffs(0, 29).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition tracheaA3Data = tracheaA2Data.addOrReplaceChild("trachea_a3", CubeListBuilder.create().texOffs(4, 29).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition tracheaA4Data = tracheaA3Data.addOrReplaceChild("trachea_a4", CubeListBuilder.create().texOffs(8, 29).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition tracheaA5Data = tracheaA4Data.addOrReplaceChild("trachea_a5", CubeListBuilder.create().texOffs(12, 29).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition tracheaA6Data = tracheaA5Data.addOrReplaceChild("trachea_a6", CubeListBuilder.create().texOffs(16, 29).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition tracheaA7Data = tracheaA6Data.addOrReplaceChild("trachea_a7", CubeListBuilder.create().texOffs(20, 29).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition tracheaB1Data = headData.addOrReplaceChild("trachea_b1", CubeListBuilder.create().texOffs(48, 22).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.4F, 2.0F),
                PartPose.offsetAndRotation(1.2F, 0.6F, 1.0F, 1.75F, 0.00F, -0.50F));
        PartDefinition tracheaB2Data = tracheaB1Data.addOrReplaceChild("trachea_b2", CubeListBuilder.create().texOffs(24, 29).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition tracheaB3Data = tracheaB2Data.addOrReplaceChild("trachea_b3", CubeListBuilder.create().texOffs(28, 29).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition tracheaB4Data = tracheaB3Data.addOrReplaceChild("trachea_b4", CubeListBuilder.create().texOffs(32, 29).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition tracheaB5Data = tracheaB4Data.addOrReplaceChild("trachea_b5", CubeListBuilder.create().texOffs(36, 29).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition tracheaB6Data = tracheaB5Data.addOrReplaceChild("trachea_b6", CubeListBuilder.create().texOffs(40, 29).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.10F, 0.00F, 0.00F));
        return LayerDefinition.create(modelData, 64, 64);
    }

    @Override
    public void setupAnim(SplitHeadEntity entity, float limbAngle, float limbDistance,
                          float age, float headYaw, float headPitch) {
        float attack = entity.getAggroAnim(age - entity.tickCount); // 0~1, 부드럽게 올라가고 내려감
        float strike = attack;
        float hurt = entity.hurtTime > 0 ? entity.hurtTime / 10.0F : 0.0F;
        float death = Math.min(1.0F, entity.deathTime / 20.0F);
        float swing = this.attackTime;
        float kSlam = 0.0F;
        float kSweep = 0.0F;
        float kBite = 0.0F;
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
        this.spine1.yRot = Mth.sin(age*0.12F+(limbAngle*0.6662F)*1.5F-0F*0.7F)*(0.15F+0.25F*limbDistance)*0.40F;
        this.spine1.xRot = Mth.sin(age*0.05F-0F*0.5F)*0.04F;
        this.spine2.yRot = Mth.sin(age*0.12F+(limbAngle*0.6662F)*1.5F-1F*0.7F)*(0.15F+0.25F*limbDistance)*0.52F;
        this.spine2.xRot = Mth.sin(age*0.05F-1F*0.5F)*0.04F;
        this.spine3.yRot = Mth.sin(age*0.12F+(limbAngle*0.6662F)*1.5F-2F*0.7F)*(0.15F+0.25F*limbDistance)*0.64F;
        this.spine3.xRot = Mth.sin(age*0.05F-2F*0.5F)*0.04F;
        this.spine4.yRot = Mth.sin(age*0.12F+(limbAngle*0.6662F)*1.5F-3F*0.7F)*(0.15F+0.25F*limbDistance)*0.76F;
        this.spine4.xRot = Mth.sin(age*0.05F-3F*0.5F)*0.04F;
        this.spine5.yRot = Mth.sin(age*0.12F+(limbAngle*0.6662F)*1.5F-4F*0.7F)*(0.15F+0.25F*limbDistance)*0.88F;
        this.spine5.xRot = Mth.sin(age*0.05F-4F*0.5F)*0.04F;
        this.spine6.yRot = Mth.sin(age*0.12F+(limbAngle*0.6662F)*1.5F-5F*0.7F)*(0.15F+0.25F*limbDistance)*1.00F;
        this.spine6.xRot = Mth.sin(age*0.05F-5F*0.5F)*0.04F;
        this.spine7.yRot = Mth.sin(age*0.12F+(limbAngle*0.6662F)*1.5F-6F*0.7F)*(0.15F+0.25F*limbDistance)*1.00F;
        this.spine7.xRot = Mth.sin(age*0.05F-6F*0.5F)*0.04F;
        this.spine8.yRot = Mth.sin(age*0.12F+(limbAngle*0.6662F)*1.5F-7F*0.7F)*(0.15F+0.25F*limbDistance)*1.00F;
        this.spine8.xRot = Mth.sin(age*0.05F-7F*0.5F)*0.04F;
        this.spine9.yRot = Mth.sin(age*0.12F+(limbAngle*0.6662F)*1.5F-8F*0.7F)*(0.15F+0.25F*limbDistance)*1.00F;
        this.spine9.xRot = Mth.sin(age*0.05F-8F*0.5F)*0.04F;
        this.tongue1.xRot = -0.25F+Math.max(0.0F,Mth.sin((limbAngle*0.6662F)*1.5F))*0.6F*limbDistance+Mth.sin(age*0.1F)*0.1F;
        this.tongue1.zScale = 1.3F+Mth.cos((limbAngle*0.6662F)*1.5F)*0.3F*limbDistance;
        this.tongue2.xRot = 0.2F+Math.max(0.0F,Mth.sin((limbAngle*0.6662F)*1.5F-0.5F))*0.5F*limbDistance;
        this.tongue2.yRot = Mth.sin(age*0.09F)*0.3F;
        this.tongue3.xRot = 0.3F+Mth.sin(age*0.15F)*0.3F;
        this.head.xRot = 0.05F-Math.max(0.0F,Mth.sin((limbAngle*0.6662F)*1.5F))*0.12F*limbDistance;
        this.head.yRot = -Mth.sin(age*0.12F+(limbAngle*0.6662F)*1.5F+0.7F)*0.15F*limbDistance+headYaw*0.0175F*0.3F;
        this.head.y = 22.0F-Math.max(0.0F,Mth.sin((limbAngle*0.6662F)*1.5F))*0.8F*limbDistance;
        this.skullRight.yRot = (0.35F+Math.max(0.0F,Mth.sin((limbAngle*0.6662F)*1.5F))*0.3F*limbDistance+(Mth.sin(age*0.08F)+1.0F)*0.06F+hurt*0.5F);
        this.skullLeft.yRot = -(0.35F+Math.max(0.0F,Mth.sin((limbAngle*0.6662F)*1.5F))*0.3F*limbDistance+(Mth.sin(age*0.08F)+1.0F)*0.06F+hurt*0.5F);
        this.mouthTentacleA1.xScale = Math.min(1.0F,Math.max(0.0F,((0.24F+(Mth.sin(age*0.08F)+1.0F)*0.08F+hurt*0.5F)-0.28F)/0.4F));
        this.mouthTentacleA1.yScale = Math.min(1.0F,Math.max(0.0F,((0.24F+(Mth.sin(age*0.08F)+1.0F)*0.08F+hurt*0.5F)-0.28F)/0.4F));
        this.mouthTentacleA1.zScale = Math.min(1.0F,Math.max(0.0F,((0.24F+(Mth.sin(age*0.08F)+1.0F)*0.08F+hurt*0.5F)-0.28F)/0.4F));
        this.mouthTentacleB1.xScale = Math.min(1.0F,Math.max(0.0F,((0.24F+(Mth.sin(age*0.08F)+1.0F)*0.08F+hurt*0.5F)-0.28F)/0.4F));
        this.mouthTentacleB1.yScale = Math.min(1.0F,Math.max(0.0F,((0.24F+(Mth.sin(age*0.08F)+1.0F)*0.08F+hurt*0.5F)-0.28F)/0.4F));
        this.mouthTentacleB1.zScale = Math.min(1.0F,Math.max(0.0F,((0.24F+(Mth.sin(age*0.08F)+1.0F)*0.08F+hurt*0.5F)-0.28F)/0.4F));
        this.mouthTentacleC1.xScale = Math.min(1.0F,Math.max(0.0F,((0.24F+(Mth.sin(age*0.08F)+1.0F)*0.08F+hurt*0.5F)-0.28F)/0.4F));
        this.mouthTentacleC1.yScale = Math.min(1.0F,Math.max(0.0F,((0.24F+(Mth.sin(age*0.08F)+1.0F)*0.08F+hurt*0.5F)-0.28F)/0.4F));
        this.mouthTentacleC1.zScale = Math.min(1.0F,Math.max(0.0F,((0.24F+(Mth.sin(age*0.08F)+1.0F)*0.08F+hurt*0.5F)-0.28F)/0.4F));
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
        { // trachea_a: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] tracheaASegs = {this.tracheaA2, this.tracheaA3, this.tracheaA4, this.tracheaA5, this.tracheaA6, this.tracheaA7};
            float tw = twitch(age, 0.00F) * 0.50F;
            for (int i = 0; i < tracheaASegs.length; i++) {
                float f = (i + 1) / (float) tracheaASegs.length;
                float wave = Mth.sin(age * 0.135F - i * 0.55F + 0.00F);
                float live = (0.10F + (0.30F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 0.667F;
                tracheaASegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                tracheaASegs[i].zRot = 0.16F * f * Mth.cos(age * 0.095F - i * 0.55F + 0.00F);
            }
            this.tracheaA1.xRot = 1.75F + Mth.sin(age * 0.068F + 0.00F) * 0.1F + tw * 0.05F;
            this.tracheaA1.zRot = 0.50F + Mth.cos(age * 0.054F + 0.00F) * 0.08F;
        }
        { // trachea_b: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] tracheaBSegs = {this.tracheaB2, this.tracheaB3, this.tracheaB4, this.tracheaB5, this.tracheaB6};
            float tw = twitch(age, 1.90F) * 0.50F;
            for (int i = 0; i < tracheaBSegs.length; i++) {
                float f = (i + 1) / (float) tracheaBSegs.length;
                float wave = Mth.sin(age * 0.135F - i * 0.55F + 1.90F);
                float live = (0.10F + (0.30F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 0.800F;
                tracheaBSegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                tracheaBSegs[i].zRot = 0.16F * f * Mth.cos(age * 0.095F - i * 0.55F + 1.90F);
            }
            this.tracheaB1.xRot = 1.75F + Mth.sin(age * 0.068F + 1.90F) * 0.1F + tw * 0.05F;
            this.tracheaB1.zRot = -0.50F + Mth.cos(age * 0.054F + 1.90F) * 0.08F;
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
