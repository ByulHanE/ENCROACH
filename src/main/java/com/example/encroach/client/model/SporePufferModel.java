package com.example.encroach.client.model;

import com.example.encroach.entity.infected.SporePufferEntity;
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
 * 포자 복어 모델 (텍스처 64x64).
 * Blockbench 에서 "Java Entity (Mojang mappings)"로 내보낸 코드의 createBodyLayer() 로
 * 교체할 수 있습니다. 부위 이름을 똑같이 맞추면 아래 애니메이션(setupAnim)도 그대로 작동합니다.
 */
public class SporePufferModel extends EntityModel<SporePufferEntity> {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart puff;
    private final ModelPart spkh0;
    private final ModelPart spk00;
    private final ModelPart spk01;
    private final ModelPart spk0T;
    private final ModelPart spkh1;
    private final ModelPart spk10;
    private final ModelPart spk11;
    private final ModelPart spk1T;
    private final ModelPart spkh2;
    private final ModelPart spk20;
    private final ModelPart spk21;
    private final ModelPart spk2T;
    private final ModelPart spkh3;
    private final ModelPart spk30;
    private final ModelPart spk31;
    private final ModelPart spk3T;
    private final ModelPart spkh4;
    private final ModelPart spk40;
    private final ModelPart spk41;
    private final ModelPart spk4T;
    private final ModelPart spkh5;
    private final ModelPart spk50;
    private final ModelPart spk51;
    private final ModelPart spk5T;
    private final ModelPart spkh6;
    private final ModelPart spk60;
    private final ModelPart spk61;
    private final ModelPart spk6T;
    private final ModelPart spkh7;
    private final ModelPart spk70;
    private final ModelPart spk71;
    private final ModelPart spk7T;
    private final ModelPart spkh8;
    private final ModelPart spk80;
    private final ModelPart spk81;
    private final ModelPart spk8T;
    private final ModelPart spkh9;
    private final ModelPart spk90;
    private final ModelPart spk91;
    private final ModelPart spk9T;
    private final ModelPart spkh10;
    private final ModelPart spk100;
    private final ModelPart spk101;
    private final ModelPart spk10T;
    private final ModelPart spkh11;
    private final ModelPart spk110;
    private final ModelPart spk111;
    private final ModelPart spk11T;
    private final ModelPart spkh12;
    private final ModelPart spk120;
    private final ModelPart spk121;
    private final ModelPart spk12T;
    private final ModelPart spkh13;
    private final ModelPart spk130;
    private final ModelPart spk131;
    private final ModelPart spk13T;
    private final ModelPart beakU;
    private final ModelPart beakD;
    private final ModelPart tail;
    private final ModelPart caudal;
    private final ModelPart finl0;
    private final ModelPart finl1;
    private final ModelPart finr0;
    private final ModelPart finr1;
    private final ModelPart dorsal;

    public SporePufferModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.puff = this.body.getChild("puff");
        this.spkh0 = this.puff.getChild("spkh0");
        this.spk00 = this.spkh0.getChild("spk0_0");
        this.spk01 = this.spk00.getChild("spk0_1");
        this.spk0T = this.spk01.getChild("spk0_t");
        this.spkh1 = this.puff.getChild("spkh1");
        this.spk10 = this.spkh1.getChild("spk1_0");
        this.spk11 = this.spk10.getChild("spk1_1");
        this.spk1T = this.spk11.getChild("spk1_t");
        this.spkh2 = this.puff.getChild("spkh2");
        this.spk20 = this.spkh2.getChild("spk2_0");
        this.spk21 = this.spk20.getChild("spk2_1");
        this.spk2T = this.spk21.getChild("spk2_t");
        this.spkh3 = this.puff.getChild("spkh3");
        this.spk30 = this.spkh3.getChild("spk3_0");
        this.spk31 = this.spk30.getChild("spk3_1");
        this.spk3T = this.spk31.getChild("spk3_t");
        this.spkh4 = this.puff.getChild("spkh4");
        this.spk40 = this.spkh4.getChild("spk4_0");
        this.spk41 = this.spk40.getChild("spk4_1");
        this.spk4T = this.spk41.getChild("spk4_t");
        this.spkh5 = this.puff.getChild("spkh5");
        this.spk50 = this.spkh5.getChild("spk5_0");
        this.spk51 = this.spk50.getChild("spk5_1");
        this.spk5T = this.spk51.getChild("spk5_t");
        this.spkh6 = this.puff.getChild("spkh6");
        this.spk60 = this.spkh6.getChild("spk6_0");
        this.spk61 = this.spk60.getChild("spk6_1");
        this.spk6T = this.spk61.getChild("spk6_t");
        this.spkh7 = this.puff.getChild("spkh7");
        this.spk70 = this.spkh7.getChild("spk7_0");
        this.spk71 = this.spk70.getChild("spk7_1");
        this.spk7T = this.spk71.getChild("spk7_t");
        this.spkh8 = this.puff.getChild("spkh8");
        this.spk80 = this.spkh8.getChild("spk8_0");
        this.spk81 = this.spk80.getChild("spk8_1");
        this.spk8T = this.spk81.getChild("spk8_t");
        this.spkh9 = this.puff.getChild("spkh9");
        this.spk90 = this.spkh9.getChild("spk9_0");
        this.spk91 = this.spk90.getChild("spk9_1");
        this.spk9T = this.spk91.getChild("spk9_t");
        this.spkh10 = this.puff.getChild("spkh10");
        this.spk100 = this.spkh10.getChild("spk10_0");
        this.spk101 = this.spk100.getChild("spk10_1");
        this.spk10T = this.spk101.getChild("spk10_t");
        this.spkh11 = this.puff.getChild("spkh11");
        this.spk110 = this.spkh11.getChild("spk11_0");
        this.spk111 = this.spk110.getChild("spk11_1");
        this.spk11T = this.spk111.getChild("spk11_t");
        this.spkh12 = this.puff.getChild("spkh12");
        this.spk120 = this.spkh12.getChild("spk12_0");
        this.spk121 = this.spk120.getChild("spk12_1");
        this.spk12T = this.spk121.getChild("spk12_t");
        this.spkh13 = this.puff.getChild("spkh13");
        this.spk130 = this.spkh13.getChild("spk13_0");
        this.spk131 = this.spk130.getChild("spk13_1");
        this.spk13T = this.spk131.getChild("spk13_t");
        this.beakU = this.puff.getChild("beak_u");
        this.beakD = this.puff.getChild("beak_d");
        this.tail = this.body.getChild("tail");
        this.caudal = this.tail.getChild("caudal");
        this.finl0 = this.body.getChild("finl_0");
        this.finl1 = this.finl0.getChild("finl_1");
        this.finr0 = this.body.getChild("finr_0");
        this.finr1 = this.finr0.getChild("finr_1");
        this.dorsal = this.body.getChild("dorsal");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition r = modelData.getRoot();
        PartDefinition bodyData = r.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 19.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition puffData = bodyData.addOrReplaceChild("puff", CubeListBuilder.create().texOffs(28, 0).addBox(-4.0F, -4.0F, -3.0F, 8.0F, 8.0F, 6.0F).texOffs(0, 0).addBox(-2.5F, -4.0F, -4.5F, 5.0F, 8.0F, 9.0F).texOffs(30, 17).addBox(2.5F, -3.5F, -1.0F, 2.0F, 2.0F, 2.0F).texOffs(38, 17).addBox(-4.0F, 1.0F, 1.0F, 2.0F, 2.0F, 2.0F).texOffs(40, 28).addBox(-1.0F, -4.5F, 2.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spkh0Data = puffData.addOrReplaceChild("spkh0", CubeListBuilder.create(),
                PartPose.offsetAndRotation(3.3F, -3.3F, 0.0F, 0.00F, 0.00F, -2.36F));
        PartDefinition spk00Data = spkh0Data.addOrReplaceChild("spk0_0", CubeListBuilder.create().texOffs(46, 17).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk01Data = spk00Data.addOrReplaceChild("spk0_1", CubeListBuilder.create().texOffs(50, 17).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk0TData = spk01Data.addOrReplaceChild("spk0_t", CubeListBuilder.create().texOffs(32, 32).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spkh1Data = puffData.addOrReplaceChild("spkh1", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-3.3F, -3.3F, 0.0F, 0.00F, 0.00F, 2.36F));
        PartDefinition spk10Data = spkh1Data.addOrReplaceChild("spk1_0", CubeListBuilder.create().texOffs(54, 17).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk11Data = spk10Data.addOrReplaceChild("spk1_1", CubeListBuilder.create().texOffs(58, 17).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk1TData = spk11Data.addOrReplaceChild("spk1_t", CubeListBuilder.create().texOffs(36, 32).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spkh2Data = puffData.addOrReplaceChild("spkh2", CubeListBuilder.create(),
                PartPose.offsetAndRotation(3.3F, 3.3F, 0.0F, 0.00F, 0.00F, -0.79F));
        PartDefinition spk20Data = spkh2Data.addOrReplaceChild("spk2_0", CubeListBuilder.create().texOffs(0, 24).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk21Data = spk20Data.addOrReplaceChild("spk2_1", CubeListBuilder.create().texOffs(4, 24).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk2TData = spk21Data.addOrReplaceChild("spk2_t", CubeListBuilder.create().texOffs(40, 32).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spkh3Data = puffData.addOrReplaceChild("spkh3", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-3.3F, 3.3F, 0.0F, 0.00F, 0.00F, 0.79F));
        PartDefinition spk30Data = spkh3Data.addOrReplaceChild("spk3_0", CubeListBuilder.create().texOffs(8, 24).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk31Data = spk30Data.addOrReplaceChild("spk3_1", CubeListBuilder.create().texOffs(12, 24).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk3TData = spk31Data.addOrReplaceChild("spk3_t", CubeListBuilder.create().texOffs(44, 32).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spkh4Data = puffData.addOrReplaceChild("spkh4", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -3.3F, 3.8F, 0.79F, 0.00F, -3.14F));
        PartDefinition spk40Data = spkh4Data.addOrReplaceChild("spk4_0", CubeListBuilder.create().texOffs(16, 24).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk41Data = spk40Data.addOrReplaceChild("spk4_1", CubeListBuilder.create().texOffs(20, 24).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk4TData = spk41Data.addOrReplaceChild("spk4_t", CubeListBuilder.create().texOffs(48, 32).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spkh5Data = puffData.addOrReplaceChild("spkh5", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -3.3F, -2.3F, -0.54F, 0.00F, -3.14F));
        PartDefinition spk50Data = spkh5Data.addOrReplaceChild("spk5_0", CubeListBuilder.create().texOffs(24, 24).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk51Data = spk50Data.addOrReplaceChild("spk5_1", CubeListBuilder.create().texOffs(28, 24).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk5TData = spk51Data.addOrReplaceChild("spk5_t", CubeListBuilder.create().texOffs(52, 32).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spkh6Data = puffData.addOrReplaceChild("spkh6", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 3.3F, 3.8F, 0.79F, 0.00F, -0.00F));
        PartDefinition spk60Data = spkh6Data.addOrReplaceChild("spk6_0", CubeListBuilder.create().texOffs(32, 24).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk61Data = spk60Data.addOrReplaceChild("spk6_1", CubeListBuilder.create().texOffs(36, 24).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk6TData = spk61Data.addOrReplaceChild("spk6_t", CubeListBuilder.create().texOffs(56, 32).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spkh7Data = puffData.addOrReplaceChild("spkh7", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 3.3F, -2.3F, -0.54F, 0.00F, -0.00F));
        PartDefinition spk70Data = spkh7Data.addOrReplaceChild("spk7_0", CubeListBuilder.create().texOffs(40, 24).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk71Data = spk70Data.addOrReplaceChild("spk7_1", CubeListBuilder.create().texOffs(44, 24).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk7TData = spk71Data.addOrReplaceChild("spk7_t", CubeListBuilder.create().texOffs(60, 32).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spkh8Data = puffData.addOrReplaceChild("spkh8", CubeListBuilder.create(),
                PartPose.offsetAndRotation(3.3F, 0.0F, 3.8F, 0.79F, 0.00F, -1.57F));
        PartDefinition spk80Data = spkh8Data.addOrReplaceChild("spk8_0", CubeListBuilder.create().texOffs(48, 24).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk81Data = spk80Data.addOrReplaceChild("spk8_1", CubeListBuilder.create().texOffs(52, 24).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk8TData = spk81Data.addOrReplaceChild("spk8_t", CubeListBuilder.create().texOffs(0, 35).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spkh9Data = puffData.addOrReplaceChild("spkh9", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-3.3F, 0.0F, 3.8F, 0.79F, 0.00F, 1.57F));
        PartDefinition spk90Data = spkh9Data.addOrReplaceChild("spk9_0", CubeListBuilder.create().texOffs(56, 24).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk91Data = spk90Data.addOrReplaceChild("spk9_1", CubeListBuilder.create().texOffs(60, 24).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk9TData = spk91Data.addOrReplaceChild("spk9_t", CubeListBuilder.create().texOffs(4, 35).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spkh10Data = puffData.addOrReplaceChild("spkh10", CubeListBuilder.create(),
                PartPose.offsetAndRotation(3.3F, 0.0F, -2.3F, -0.54F, 0.00F, -1.57F));
        PartDefinition spk100Data = spkh10Data.addOrReplaceChild("spk10_0", CubeListBuilder.create().texOffs(0, 28).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk101Data = spk100Data.addOrReplaceChild("spk10_1", CubeListBuilder.create().texOffs(4, 28).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk10TData = spk101Data.addOrReplaceChild("spk10_t", CubeListBuilder.create().texOffs(8, 35).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spkh11Data = puffData.addOrReplaceChild("spkh11", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-3.3F, 0.0F, -2.3F, -0.54F, 0.00F, 1.57F));
        PartDefinition spk110Data = spkh11Data.addOrReplaceChild("spk11_0", CubeListBuilder.create().texOffs(8, 28).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk111Data = spk110Data.addOrReplaceChild("spk11_1", CubeListBuilder.create().texOffs(12, 28).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk11TData = spk111Data.addOrReplaceChild("spk11_t", CubeListBuilder.create().texOffs(12, 35).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spkh12Data = puffData.addOrReplaceChild("spkh12", CubeListBuilder.create(),
                PartPose.offsetAndRotation(3.3F, -1.3F, 0.8F, 0.18F, 0.00F, -1.95F));
        PartDefinition spk120Data = spkh12Data.addOrReplaceChild("spk12_0", CubeListBuilder.create().texOffs(16, 28).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk121Data = spk120Data.addOrReplaceChild("spk12_1", CubeListBuilder.create().texOffs(20, 28).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk12TData = spk121Data.addOrReplaceChild("spk12_t", CubeListBuilder.create().texOffs(16, 35).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spkh13Data = puffData.addOrReplaceChild("spkh13", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-3.3F, 1.3F, 0.8F, 0.18F, 0.00F, 1.19F));
        PartDefinition spk130Data = spkh13Data.addOrReplaceChild("spk13_0", CubeListBuilder.create().texOffs(24, 28).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk131Data = spk130Data.addOrReplaceChild("spk13_1", CubeListBuilder.create().texOffs(28, 28).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spk13TData = spk131Data.addOrReplaceChild("spk13_t", CubeListBuilder.create().texOffs(20, 35).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition beakUData = puffData.addOrReplaceChild("beak_u", CubeListBuilder.create().texOffs(48, 28).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 1.0F, 2.0F).texOffs(0, 32).addBox(-1.5F, -2.0F, -1.5F, 3.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -0.5F, -4.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition beakDData = puffData.addOrReplaceChild("beak_d", CubeListBuilder.create().texOffs(10, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 1.0F, 2.0F).texOffs(22, 32).addBox(-1.5F, 1.0F, -1.5F, 3.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.5F, -4.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition tailData = bodyData.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(32, 28).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 4.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition caudalData = tailData.addOrReplaceChild("caudal", CubeListBuilder.create().texOffs(56, 0).addBox(0.0F, -3.0F, 0.0F, 0.0F, 6.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition finl0Data = bodyData.addOrReplaceChild("finl_0", CubeListBuilder.create().texOffs(0, 17).addBox(0.0F, -0.5F, -1.5F, 0.0F, 4.0F, 3.0F),
                PartPose.offsetAndRotation(4.0F, 1.0F, -1.0F, 0.00F, 0.00F, -0.90F));
        PartDefinition finl1Data = finl0Data.addOrReplaceChild("finl_1", CubeListBuilder.create().texOffs(12, 17).addBox(0.0F, -0.5F, -1.5F, 0.0F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition finr0Data = bodyData.addOrReplaceChild("finr_0", CubeListBuilder.create().texOffs(6, 17).addBox(0.0F, -0.5F, -1.5F, 0.0F, 4.0F, 3.0F),
                PartPose.offsetAndRotation(-4.0F, 1.0F, -1.0F, 0.00F, 0.00F, 0.90F));
        PartDefinition finr1Data = finr0Data.addOrReplaceChild("finr_1", CubeListBuilder.create().texOffs(18, 17).addBox(0.0F, -0.5F, -1.5F, 0.0F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition dorsalData = bodyData.addOrReplaceChild("dorsal", CubeListBuilder.create().texOffs(24, 17).addBox(0.0F, -2.0F, -1.0F, 0.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -4.0F, 2.0F, 0.00F, 0.00F, 0.00F));
        return LayerDefinition.create(modelData, 64, 64);
    }

    @Override
    public void setupAnim(SporePufferEntity entity, float limbAngle, float limbDistance,
                          float age, float headYaw, float headPitch) {
        float attack = entity.getAggroAnim(age - entity.tickCount); // 0~1, 부드럽게 올라가고 내려감
        float strike = attack;
        float hurt = entity.hurtTime > 0 ? entity.hurtTime / 10.0F : 0.0F;
        float death = Math.min(1.0F, entity.deathTime / 20.0F);
        float swing = this.attackTime;
        float swim = entity.getSwimAnim(age - entity.tickCount);
        float land = entity.getLandAnim(age - entity.tickCount);
        float inf = entity.getInflateAnim(age - entity.tickCount);
        float vt = entity.getFxT(0, age - entity.tickCount);
        float bt = entity.getFxT(1, age - entity.tickCount);
        float VW = Curve.ease(vt, 0F,0F, 5F,1F, 7F,0F);
        float VS = Curve.ease(vt, 5F,0F, 7F,1F, 14F,0F);
        float BU = Curve.ease(bt, 0F,0F, 10F,1F, 14F,1.15F, 18F,0F);
        float SZ = 1.0F+inf*0.7F-VW*0.25F+VS*0.35F+BU*0.9F+Mth.sin(age*0.15F)*0.03F;
        float ER = Math.min(1.0F, inf+VS+BU);
        this.puff.xScale = SZ;
        this.puff.yScale = SZ;
        this.puff.zScale = SZ;
        this.body.xRot = Mth.sin(age*0.1F)*0.05F+land*0.3F;
        this.body.zRot = land*1.3F+Mth.sin(age*1.6F)*land*0.3F+death*1.4F;
        this.body.y = 19.0F+Mth.sin(age*0.12F)*0.6F+land*1.0F;
        this.body.yRot = Mth.sin(age*0.9F)*hurt*0.4F;
        this.spk00.yScale = Math.max(0.15F, 0.25F+ER*0.95F);
        this.spk00.xRot = Mth.sin(age*2.9F+0.0F)*(VW*0.15F+BU*0.12F);
        this.spk01.xRot = 0.5F-ER*0.5F+Mth.sin(age*0.2F+0F)*0.06F;
        this.spk10.yScale = Math.max(0.15F, 0.25F+ER*0.95F);
        this.spk10.xRot = Mth.sin(age*2.9F+1.7F)*(VW*0.15F+BU*0.12F);
        this.spk11.xRot = 0.5F-ER*0.5F+Mth.sin(age*0.2F+1F)*0.06F;
        this.spk20.yScale = Math.max(0.15F, 0.25F+ER*0.95F);
        this.spk20.xRot = Mth.sin(age*2.9F+3.4F)*(VW*0.15F+BU*0.12F);
        this.spk21.xRot = 0.5F-ER*0.5F+Mth.sin(age*0.2F+2F)*0.06F;
        this.spk30.yScale = Math.max(0.15F, 0.25F+ER*0.95F);
        this.spk30.xRot = Mth.sin(age*2.9F+5.1F)*(VW*0.15F+BU*0.12F);
        this.spk31.xRot = 0.5F-ER*0.5F+Mth.sin(age*0.2F+3F)*0.06F;
        this.spk40.yScale = Math.max(0.15F, 0.25F+ER*0.95F);
        this.spk40.xRot = Mth.sin(age*2.9F+6.8F)*(VW*0.15F+BU*0.12F);
        this.spk41.xRot = 0.5F-ER*0.5F+Mth.sin(age*0.2F+4F)*0.06F;
        this.spk50.yScale = Math.max(0.15F, 0.25F+ER*0.95F);
        this.spk50.xRot = Mth.sin(age*2.9F+8.5F)*(VW*0.15F+BU*0.12F);
        this.spk51.xRot = 0.5F-ER*0.5F+Mth.sin(age*0.2F+5F)*0.06F;
        this.spk60.yScale = Math.max(0.15F, 0.25F+ER*0.95F);
        this.spk60.xRot = Mth.sin(age*2.9F+10.2F)*(VW*0.15F+BU*0.12F);
        this.spk61.xRot = 0.5F-ER*0.5F+Mth.sin(age*0.2F+6F)*0.06F;
        this.spk70.yScale = Math.max(0.15F, 0.25F+ER*0.95F);
        this.spk70.xRot = Mth.sin(age*2.9F+11.9F)*(VW*0.15F+BU*0.12F);
        this.spk71.xRot = 0.5F-ER*0.5F+Mth.sin(age*0.2F+7F)*0.06F;
        this.spk80.yScale = Math.max(0.15F, 0.25F+ER*0.95F);
        this.spk80.xRot = Mth.sin(age*2.9F+13.6F)*(VW*0.15F+BU*0.12F);
        this.spk81.xRot = 0.5F-ER*0.5F+Mth.sin(age*0.2F+8F)*0.06F;
        this.spk90.yScale = Math.max(0.15F, 0.25F+ER*0.95F);
        this.spk90.xRot = Mth.sin(age*2.9F+15.3F)*(VW*0.15F+BU*0.12F);
        this.spk91.xRot = 0.5F-ER*0.5F+Mth.sin(age*0.2F+9F)*0.06F;
        this.spk100.yScale = Math.max(0.15F, 0.25F+ER*0.95F);
        this.spk100.xRot = Mth.sin(age*2.9F+17.0F)*(VW*0.15F+BU*0.12F);
        this.spk101.xRot = 0.5F-ER*0.5F+Mth.sin(age*0.2F+10F)*0.06F;
        this.spk110.yScale = Math.max(0.15F, 0.25F+ER*0.95F);
        this.spk110.xRot = Mth.sin(age*2.9F+18.7F)*(VW*0.15F+BU*0.12F);
        this.spk111.xRot = 0.5F-ER*0.5F+Mth.sin(age*0.2F+11F)*0.06F;
        this.spk120.yScale = Math.max(0.15F, 0.25F+ER*0.95F);
        this.spk120.xRot = Mth.sin(age*2.9F+20.4F)*(VW*0.15F+BU*0.12F);
        this.spk121.xRot = 0.5F-ER*0.5F+Mth.sin(age*0.2F+12F)*0.06F;
        this.spk130.yScale = Math.max(0.15F, 0.25F+ER*0.95F);
        this.spk130.xRot = Mth.sin(age*2.9F+22.1F)*(VW*0.15F+BU*0.12F);
        this.spk131.xRot = 0.5F-ER*0.5F+Mth.sin(age*0.2F+13F)*0.06F;
        this.beakU.xRot = -(0.05F+attack*0.2F+VS*0.4F+Math.abs(Mth.sin(age*0.3F))*0.1F*(1.0F-inf));
        this.beakD.xRot = 0.05F+attack*0.25F+VS*0.5F+Math.abs(Mth.sin(age*0.3F))*0.12F*(1.0F-inf)+death*0.6F;
        this.finl0.zRot = 1F*(-0.9F-Mth.sin(age*0.9F)*0.35F*(0.4F+swim));
        this.finl1.zRot = 1F*(-0.2F-Mth.sin(age*0.9F-0.7F)*0.3F*(0.4F+swim));
        this.finr0.zRot = -1F*(-0.9F-Mth.sin(age*0.9F)*0.35F*(0.4F+swim));
        this.finr1.zRot = -1F*(-0.2F-Mth.sin(age*0.9F-0.7F)*0.3F*(0.4F+swim));
        this.tail.yRot = Mth.sin(age*0.5F)*0.25F*(0.3F+swim)*(1.0F-inf*0.7F);
        this.caudal.yRot = Mth.sin(age*0.5F-0.8F)*0.4F*(0.3F+swim);
    }

    @Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        this.root.render(matrices, vertices, light, overlay, color);
    }
}
