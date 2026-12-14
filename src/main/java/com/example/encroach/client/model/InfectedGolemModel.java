package com.example.encroach.client.model;

import com.example.encroach.entity.infected.InfectedGolemEntity;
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
 * 감염된 철골렘 모델 (텍스처 128x128).
 * Blockbench 에서 "Java Entity (Mojang mappings)"로 내보낸 코드의 createBodyLayer() 로
 * 교체할 수 있습니다. 부위 이름을 똑같이 맞추면 아래 애니메이션(setupAnim)도 그대로 작동합니다.
 */
public class InfectedGolemModel extends EntityModel<InfectedGolemEntity> {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart backMass;
    private final ModelPart tail0;
    private final ModelPart tail1;
    private final ModelPart tail2;
    private final ModelPart tail3;
    private final ModelPart tail4;
    private final ModelPart tail5;
    private final ModelPart tail6;
    private final ModelPart tail7;
    private final ModelPart tail8;
    private final ModelPart tail9;
    private final ModelPart tail10;
    private final ModelPart tail11;
    private final ModelPart hookT01;
    private final ModelPart hookT02;
    private final ModelPart hookT03;
    private final ModelPart hookT04;
    private final ModelPart hookT05;
    private final ModelPart hookT11;
    private final ModelPart hookT12;
    private final ModelPart hookT13;
    private final ModelPart hookT14;
    private final ModelPart hookT15;
    private final ModelPart hookT21;
    private final ModelPart hookT22;
    private final ModelPart hookT23;
    private final ModelPart hookT24;
    private final ModelPart hookT25;
    private final ModelPart hookT31;
    private final ModelPart hookT32;
    private final ModelPart hookT33;
    private final ModelPart hookT34;
    private final ModelPart hookT35;
    private final ModelPart hookT41;
    private final ModelPart hookT42;
    private final ModelPart hookT43;
    private final ModelPart hookT44;
    private final ModelPart hookT45;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart rightArm;
    private final ModelPart rightForearm;
    private final ModelPart rightHand;
    private final ModelPart rock;
    private final ModelPart leftArm;
    private final ModelPart leftForearm;
    private final ModelPart leftHand;
    private final ModelPart rightLeg;
    private final ModelPart rightShin;
    private final ModelPart leftLeg;
    private final ModelPart leftShin;

    public InfectedGolemModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.backMass = this.body.getChild("back_mass");
        this.tail0 = this.backMass.getChild("tail0");
        this.tail1 = this.tail0.getChild("tail1");
        this.tail2 = this.tail1.getChild("tail2");
        this.tail3 = this.tail2.getChild("tail3");
        this.tail4 = this.tail3.getChild("tail4");
        this.tail5 = this.tail4.getChild("tail5");
        this.tail6 = this.tail5.getChild("tail6");
        this.tail7 = this.tail6.getChild("tail7");
        this.tail8 = this.tail7.getChild("tail8");
        this.tail9 = this.tail8.getChild("tail9");
        this.tail10 = this.tail9.getChild("tail10");
        this.tail11 = this.tail10.getChild("tail11");
        this.hookT01 = this.backMass.getChild("hook_t01");
        this.hookT02 = this.hookT01.getChild("hook_t02");
        this.hookT03 = this.hookT02.getChild("hook_t03");
        this.hookT04 = this.hookT03.getChild("hook_t04");
        this.hookT05 = this.hookT04.getChild("hook_t05");
        this.hookT11 = this.backMass.getChild("hook_t11");
        this.hookT12 = this.hookT11.getChild("hook_t12");
        this.hookT13 = this.hookT12.getChild("hook_t13");
        this.hookT14 = this.hookT13.getChild("hook_t14");
        this.hookT15 = this.hookT14.getChild("hook_t15");
        this.hookT21 = this.backMass.getChild("hook_t21");
        this.hookT22 = this.hookT21.getChild("hook_t22");
        this.hookT23 = this.hookT22.getChild("hook_t23");
        this.hookT24 = this.hookT23.getChild("hook_t24");
        this.hookT25 = this.hookT24.getChild("hook_t25");
        this.hookT31 = this.backMass.getChild("hook_t31");
        this.hookT32 = this.hookT31.getChild("hook_t32");
        this.hookT33 = this.hookT32.getChild("hook_t33");
        this.hookT34 = this.hookT33.getChild("hook_t34");
        this.hookT35 = this.hookT34.getChild("hook_t35");
        this.hookT41 = this.backMass.getChild("hook_t41");
        this.hookT42 = this.hookT41.getChild("hook_t42");
        this.hookT43 = this.hookT42.getChild("hook_t43");
        this.hookT44 = this.hookT43.getChild("hook_t44");
        this.hookT45 = this.hookT44.getChild("hook_t45");
        this.head = this.body.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.rightArm = this.body.getChild("right_arm");
        this.rightForearm = this.rightArm.getChild("right_forearm");
        this.rightHand = this.rightForearm.getChild("right_hand");
        this.rock = this.rightForearm.getChild("rock");
        this.leftArm = this.body.getChild("left_arm");
        this.leftForearm = this.leftArm.getChild("left_forearm");
        this.leftHand = this.leftForearm.getChild("left_hand");
        this.rightLeg = root.getChild("right_leg");
        this.rightShin = this.rightLeg.getChild("right_shin");
        this.leftLeg = root.getChild("left_leg");
        this.leftShin = this.leftLeg.getChild("left_shin");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition r = modelData.getRoot();
        PartDefinition bodyData = r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-9.0F, -17.0F, -6.0F, 18.0F, 12.0F, 11.0F).texOffs(0, 57).addBox(-4.5F, -5.0F, -3.0F, 9.0F, 5.0F, 6.0F).texOffs(20, 77).addBox(-3.0F, -19.0F, -3.6F, 6.0F, 3.0F, 5.2F).texOffs(90, 57).addBox(-7.0F, -2.0F, -2.8F, 14.0F, 4.5F, 5.6F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition backMassData = bodyData.addOrReplaceChild("back_mass", CubeListBuilder.create().texOffs(88, 23).addBox(-6.0F, -9.0F, -1.5F, 12.0F, 10.0F, 6.0F).texOffs(86, 77).addBox(-5.0F, -11.0F, -0.5F, 10.0F, 2.5F, 5.0F).texOffs(32, 68).addBox(-4.5F, -7.5F, 4.0F, 9.0F, 7.0F, 2.5F).texOffs(66, 57).addBox(-7.5F, -7.5F, -0.5F, 2.0F, 6.0F, 4.5F).texOffs(78, 57).addBox(5.5F, -8.0F, 0.0F, 2.0F, 6.5F, 4.0F).texOffs(64, 85).addBox(-3.0F, -3.0F, 4.5F, 6.0F, 4.0F, 2.0F).texOffs(0, 77).addBox(-2.5F, -10.5F, 2.0F, 6.0F, 4.0F, 4.5F).texOffs(80, 85).addBox(-1.5F, -8.0F, 5.5F, 4.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -7.0F, 4.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail0Data = backMassData.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(54, 68).addBox(-1.9F, -2.7F, -1.9F, 3.8F, 5.2F, 3.8F),
                PartPose.offsetAndRotation(0.5F, -9.0F, 3.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail1Data = tail0Data.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(32, 85).addBox(-1.8F, -2.7F, -1.8F, 3.5F, 3.0F, 3.5F),
                PartPose.offsetAndRotation(0.0F, -2.7F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail2Data = tail1Data.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(52, 85).addBox(-1.6F, -2.7F, -1.6F, 3.3F, 3.0F, 3.3F),
                PartPose.offsetAndRotation(0.0F, -2.7F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail3Data = tail2Data.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(92, 85).addBox(-1.5F, -2.7F, -1.5F, 3.0F, 3.0F, 3.0F).texOffs(40, 95).addBox(-0.4F, -1.4F, -2.7F, 0.8F, 0.8F, 1.4F),
                PartPose.offsetAndRotation(0.0F, -2.7F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail4Data = tail3Data.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(100, 85).addBox(-1.4F, -2.7F, -1.4F, 2.7F, 3.0F, 2.7F),
                PartPose.offsetAndRotation(0.0F, -2.7F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail5Data = tail4Data.addOrReplaceChild("tail5", CubeListBuilder.create().texOffs(108, 85).addBox(-1.2F, -2.7F, -1.2F, 2.4F, 3.0F, 2.4F),
                PartPose.offsetAndRotation(0.0F, -2.7F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail6Data = tail5Data.addOrReplaceChild("tail6", CubeListBuilder.create().texOffs(116, 85).addBox(-1.1F, -2.7F, -1.1F, 2.2F, 3.0F, 2.2F).texOffs(42, 95).addBox(-0.4F, -1.4F, -2.3F, 0.8F, 0.8F, 1.4F),
                PartPose.offsetAndRotation(0.0F, -2.7F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail7Data = tail6Data.addOrReplaceChild("tail7", CubeListBuilder.create().texOffs(124, 85).addBox(-1.0F, -2.7F, -1.0F, 1.9F, 3.0F, 1.9F),
                PartPose.offsetAndRotation(0.0F, -2.7F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail8Data = tail7Data.addOrReplaceChild("tail8", CubeListBuilder.create().texOffs(0, 91).addBox(-0.8F, -2.7F, -0.8F, 1.6F, 3.0F, 1.6F),
                PartPose.offsetAndRotation(0.0F, -2.7F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail9Data = tail8Data.addOrReplaceChild("tail9", CubeListBuilder.create().texOffs(104, 91).addBox(-0.7F, -2.7F, -0.7F, 1.4F, 3.0F, 1.4F),
                PartPose.offsetAndRotation(0.0F, -2.7F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail10Data = tail9Data.addOrReplaceChild("tail10", CubeListBuilder.create().texOffs(4, 91).addBox(-0.5F, -3.2F, -0.5F, 1.1F, 3.5F, 1.1F),
                PartPose.offsetAndRotation(0.0F, -2.7F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail11Data = tail10Data.addOrReplaceChild("tail11", CubeListBuilder.create().texOffs(108, 91).addBox(-0.4F, -3.2F, -0.4F, 0.8F, 3.5F, 0.8F),
                PartPose.offsetAndRotation(0.0F, -3.2F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition hookT01Data = backMassData.addOrReplaceChild("hook_t01", CubeListBuilder.create().texOffs(8, 91).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(-6.0F, -7.0F, 1.0F, 2.60F, 0.00F, 0.90F));
        PartDefinition hookT02Data = hookT01Data.addOrReplaceChild("hook_t02", CubeListBuilder.create().texOffs(16, 91).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.35F, 0.00F, 0.00F));
        PartDefinition hookT03Data = hookT02Data.addOrReplaceChild("hook_t03", CubeListBuilder.create().texOffs(108, 91).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.35F, 0.00F, 0.00F));
        PartDefinition hookT04Data = hookT03Data.addOrReplaceChild("hook_t04", CubeListBuilder.create().texOffs(112, 91).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.35F, 0.00F, 0.00F));
        PartDefinition hookT05Data = hookT04Data.addOrReplaceChild("hook_t05", CubeListBuilder.create().texOffs(116, 91).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.35F, 0.00F, 0.00F));
        PartDefinition hookT11Data = backMassData.addOrReplaceChild("hook_t11", CubeListBuilder.create().texOffs(24, 91).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(6.5F, -6.0F, 1.5F, 2.50F, 0.00F, -1.00F));
        PartDefinition hookT12Data = hookT11Data.addOrReplaceChild("hook_t12", CubeListBuilder.create().texOffs(32, 91).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.35F, 0.00F, 0.00F));
        PartDefinition hookT13Data = hookT12Data.addOrReplaceChild("hook_t13", CubeListBuilder.create().texOffs(120, 91).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.35F, 0.00F, 0.00F));
        PartDefinition hookT14Data = hookT13Data.addOrReplaceChild("hook_t14", CubeListBuilder.create().texOffs(124, 91).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.35F, 0.00F, 0.00F));
        PartDefinition hookT15Data = hookT14Data.addOrReplaceChild("hook_t15", CubeListBuilder.create().texOffs(0, 95).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.35F, 0.00F, 0.00F));
        PartDefinition hookT21Data = backMassData.addOrReplaceChild("hook_t21", CubeListBuilder.create().texOffs(40, 91).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(-4.0F, -10.0F, 3.5F, 1.60F, 0.00F, 0.90F));
        PartDefinition hookT22Data = hookT21Data.addOrReplaceChild("hook_t22", CubeListBuilder.create().texOffs(48, 91).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.35F, 0.00F, 0.00F));
        PartDefinition hookT23Data = hookT22Data.addOrReplaceChild("hook_t23", CubeListBuilder.create().texOffs(4, 95).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.35F, 0.00F, 0.00F));
        PartDefinition hookT24Data = hookT23Data.addOrReplaceChild("hook_t24", CubeListBuilder.create().texOffs(8, 95).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.35F, 0.00F, 0.00F));
        PartDefinition hookT25Data = hookT24Data.addOrReplaceChild("hook_t25", CubeListBuilder.create().texOffs(12, 95).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.35F, 0.00F, 0.00F));
        PartDefinition hookT31Data = backMassData.addOrReplaceChild("hook_t31", CubeListBuilder.create().texOffs(56, 91).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(3.5F, -1.0F, 5.5F, 1.70F, 0.00F, -0.50F));
        PartDefinition hookT32Data = hookT31Data.addOrReplaceChild("hook_t32", CubeListBuilder.create().texOffs(64, 91).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.35F, 0.00F, 0.00F));
        PartDefinition hookT33Data = hookT32Data.addOrReplaceChild("hook_t33", CubeListBuilder.create().texOffs(16, 95).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.35F, 0.00F, 0.00F));
        PartDefinition hookT34Data = hookT33Data.addOrReplaceChild("hook_t34", CubeListBuilder.create().texOffs(20, 95).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.35F, 0.00F, 0.00F));
        PartDefinition hookT35Data = hookT34Data.addOrReplaceChild("hook_t35", CubeListBuilder.create().texOffs(24, 95).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.35F, 0.00F, 0.00F));
        PartDefinition hookT41Data = backMassData.addOrReplaceChild("hook_t41", CubeListBuilder.create().texOffs(72, 91).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(-5.0F, -2.0F, 4.0F, 1.80F, 0.00F, 1.10F));
        PartDefinition hookT42Data = hookT41Data.addOrReplaceChild("hook_t42", CubeListBuilder.create().texOffs(80, 91).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.35F, 0.00F, 0.00F));
        PartDefinition hookT43Data = hookT42Data.addOrReplaceChild("hook_t43", CubeListBuilder.create().texOffs(28, 95).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.35F, 0.00F, 0.00F));
        PartDefinition hookT44Data = hookT43Data.addOrReplaceChild("hook_t44", CubeListBuilder.create().texOffs(32, 95).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.35F, 0.00F, 0.00F));
        PartDefinition hookT45Data = hookT44Data.addOrReplaceChild("hook_t45", CubeListBuilder.create().texOffs(36, 95).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.35F, 0.00F, 0.00F));
        PartDefinition headData = bodyData.addOrReplaceChild("head", CubeListBuilder.create().texOffs(58, 0).addBox(-4.0F, -12.0F, -5.5F, 8.0F, 10.0F, 8.0F).texOffs(44, 85).addBox(-1.0F, -8.0F, -7.5F, 2.0F, 4.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -15.0F, -2.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition jawData = headData.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(88, 91).addBox(-3.5F, 0.0F, -1.0F, 7.0F, 3.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -2.4F, -5.4F, 0.00F, 0.00F, 0.00F));
        PartDefinition rightArmData = bodyData.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 41).addBox(-2.0F, -2.5F, -3.0F, 4.0F, 10.0F, 6.0F).texOffs(54, 77).addBox(-1.8F, -4.2F, -2.8F, 3.6F, 2.2F, 5.6F).texOffs(64, 85).addBox(-2.5F, 1.5F, -0.8F, 0.7F, 5.5F, 0.7F).texOffs(128, 77).addBox(1.8F, 0.5F, 1.2F, 0.7F, 6.0F, 0.7F),
                PartPose.offsetAndRotation(-11.0F, -15.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition rightForearmData = rightArmData.addOrReplaceChild("right_forearm", CubeListBuilder.create().texOffs(90, 0).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 12.0F, 6.0F).texOffs(0, 68).addBox(-1.9F, -2.2F, -2.9F, 3.7F, 4.2F, 5.7F).texOffs(0, 85).addBox(-1.9F, 11.2F, -2.6F, 3.7F, 1.4F, 5.2F).texOffs(116, 77).addBox(1.8F, 2.5F, -1.6F, 0.7F, 6.5F, 0.7F).texOffs(108, 85).addBox(-2.5F, 4.0F, 0.8F, 0.7F, 5.0F, 0.7F),
                PartPose.offsetAndRotation(0.0F, 7.5F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition rightHandData = rightForearmData.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(30, 57).addBox(-4.4F, 0.0F, -0.5F, 8.8F, 9.8F, 1.0F).texOffs(20, 23).addBox(-0.5F, -0.5F, -3.5F, 1.0F, 10.3F, 7.0F),
                PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition rockData = rightForearmData.addOrReplaceChild("rock", CubeListBuilder.create().texOffs(52, 23).addBox(-4.5F, -4.5F, -4.5F, 9.0F, 8.0F, 9.0F).texOffs(66, 68).addBox(-3.5F, -5.5F, -3.5F, 6.0F, 2.0F, 7.0F).texOffs(116, 77).addBox(2.5F, -2.0F, -5.5F, 3.0F, 4.0F, 3.0F).texOffs(42, 77).addBox(-5.5F, -1.0F, -2.0F, 2.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(5.5F, 16.5F, -0.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition leftArmData = bodyData.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(20, 41).addBox(-2.0F, -2.5F, -3.0F, 4.0F, 10.0F, 6.0F).texOffs(70, 77).addBox(-1.8F, -4.2F, -2.8F, 3.6F, 2.2F, 5.6F).texOffs(64, 85).addBox(-2.5F, 1.5F, -0.8F, 0.7F, 5.5F, 0.7F).texOffs(128, 77).addBox(1.8F, 0.5F, 1.2F, 0.7F, 6.0F, 0.7F),
                PartPose.offsetAndRotation(11.0F, -15.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition leftForearmData = leftArmData.addOrReplaceChild("left_forearm", CubeListBuilder.create().texOffs(0, 23).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 12.0F, 6.0F).texOffs(16, 68).addBox(-1.9F, -2.2F, -2.9F, 3.7F, 4.2F, 5.7F).texOffs(16, 85).addBox(-1.9F, 11.2F, -2.6F, 3.7F, 1.4F, 5.2F).texOffs(116, 77).addBox(1.8F, 2.5F, -1.6F, 0.7F, 6.5F, 0.7F).texOffs(108, 85).addBox(-2.5F, 4.0F, 0.8F, 0.7F, 5.0F, 0.7F),
                PartPose.offsetAndRotation(0.0F, 7.5F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition leftHandData = leftForearmData.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(48, 57).addBox(-4.4F, 0.0F, -0.5F, 8.8F, 9.8F, 1.0F).texOffs(36, 23).addBox(-0.5F, -0.5F, -3.5F, 1.0F, 10.3F, 7.0F),
                PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition rightLegData = r.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(40, 41).addBox(-3.5F, -3.0F, -3.0F, 6.0F, 8.0F, 5.0F).texOffs(116, 77).addBox(-3.6F, -3.6F, 0.8F, 0.7F, 6.5F, 0.7F),
                PartPose.offsetAndRotation(-4.0F, 11.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition rightShinData = rightLegData.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(62, 41).addBox(-3.5F, 0.0F, -3.0F, 6.0F, 8.0F, 5.0F).texOffs(92, 68).addBox(-3.4F, -2.0F, -2.9F, 5.7F, 4.0F, 4.7F).texOffs(128, 77).addBox(2.5F, 1.0F, -1.0F, 0.7F, 6.0F, 0.7F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition leftLegData = r.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(84, 41).addBox(-3.5F, -3.0F, -3.0F, 6.0F, 8.0F, 5.0F).texOffs(116, 77).addBox(-3.6F, -3.6F, 0.8F, 0.7F, 6.5F, 0.7F),
                PartPose.offsetAndRotation(5.0F, 11.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition leftShinData = leftLegData.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(106, 41).addBox(-3.5F, 0.0F, -3.0F, 6.0F, 8.0F, 5.0F).texOffs(110, 68).addBox(-3.4F, -2.0F, -2.9F, 5.7F, 4.0F, 4.7F).texOffs(128, 77).addBox(2.5F, 1.0F, -1.0F, 0.7F, 6.0F, 0.7F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        return LayerDefinition.create(modelData, 128, 128);
    }

    @Override
    public void setupAnim(InfectedGolemEntity entity, float limbAngle, float limbDistance,
                          float age, float headYaw, float headPitch) {
        float attack = entity.getAggroAnim(age - entity.tickCount); // 0~1, 부드럽게 올라가고 내려감
        float strike = attack;
        float hurt = entity.hurtTime > 0 ? entity.hurtTime / 10.0F : 0.0F;
        float death = Math.min(1.0F, entity.deathTime / 20.0F);
        float swing = this.attackTime;
        float c = entity.getComboTime(age - entity.tickCount);
        int mv = entity.getMove();
        float bP = GolemAnim.get(mv, c, GolemAnim.BP);
        float bY = GolemAnim.get(mv, c, GolemAnim.BY);
        float bR = GolemAnim.get(mv, c, GolemAnim.BR);
        float drop = GolemAnim.get(mv, c, GolemAnim.DROP);
        float hP = GolemAnim.get(mv, c, GolemAnim.HP);
        float hY = GolemAnim.get(mv, c, GolemAnim.HY);
        float jaw_ = GolemAnim.get(mv, c, GolemAnim.JAW);
        float rAP = GolemAnim.get(mv, c, GolemAnim.RAP);
        float rAY = GolemAnim.get(mv, c, GolemAnim.RAY);
        float rAR = GolemAnim.get(mv, c, GolemAnim.RAR);
        float lAP = GolemAnim.get(mv, c, GolemAnim.LAP);
        float lAY = GolemAnim.get(mv, c, GolemAnim.LAY);
        float lAR = GolemAnim.get(mv, c, GolemAnim.LAR);
        float rF = GolemAnim.get(mv, c, GolemAnim.RF);
        float lF = GolemAnim.get(mv, c, GolemAnim.LF);
        float rT = GolemAnim.get(mv, c, GolemAnim.RT);
        float lT = GolemAnim.get(mv, c, GolemAnim.LT);
        float rK = GolemAnim.get(mv, c, GolemAnim.RK);
        float lK = GolemAnim.get(mv, c, GolemAnim.LK);
        float tR = GolemAnim.get(mv, c, GolemAnim.TR);
        float tY = GolemAnim.get(mv, c, GolemAnim.TY);
        float tL = GolemAnim.get(mv, c, GolemAnim.TL);
        float tW = GolemAnim.get(mv, c, GolemAnim.TW);
        float mass = GolemAnim.get(mv, c, GolemAnim.MASS);
        float rockV = GolemAnim.get(mv, c, GolemAnim.ROCKV);
        float rockY = GolemAnim.get(mv, c, GolemAnim.ROCKY);
        float rockZ = GolemAnim.get(mv, c, GolemAnim.ROCKZ);
        float shk = GolemAnim.get(mv, c, GolemAnim.SHK);
        float gL = GolemAnim.get(mv, c, GolemAnim.GL);
        float tc1 = GolemAnim.get(mv, c - 0.6F, GolemAnim.TC);
        float tc2 = GolemAnim.get(mv, c - 1.2F, GolemAnim.TC);
        float tc3 = GolemAnim.get(mv, c - 1.8F, GolemAnim.TC);
        float tc4 = GolemAnim.get(mv, c - 2.4F, GolemAnim.TC);
        float tc5 = GolemAnim.get(mv, c - 3.0F, GolemAnim.TC);
        float tc6 = GolemAnim.get(mv, c - 3.6F, GolemAnim.TC);
        float tc7 = GolemAnim.get(mv, c - 4.2F, GolemAnim.TC);
        float tc8 = GolemAnim.get(mv, c - 4.8F, GolemAnim.TC);
        float tc9 = GolemAnim.get(mv, c - 5.4F, GolemAnim.TC);
        float tc10 = GolemAnim.get(mv, c - 6.0F, GolemAnim.TC);
        float tc11 = GolemAnim.get(mv, c - 6.6F, GolemAnim.TC);
        float bPlag = GolemAnim.get(mv, c - 2.0F, GolemAnim.BP) - bP;
        float bYlag = GolemAnim.get(mv, c - 2.0F, GolemAnim.BY) - bY;
        float rage = entity.getHealth() < entity.getMaxHealth() * 0.35F ? 1.0F : 0.0F;
        float gd = entity.getGuardAnim(age - entity.tickCount);
        float tE = Math.min(1.0F, Math.abs(tR) * 0.8F + tL * 1.5F + Math.abs(GolemAnim.get(mv, c, GolemAnim.TC)) * 2.0F + tW * 0.6F + Math.abs(tY) * 0.4F);
        this.body.xRot = 0.08F+attack*0.1F+Math.abs(Mth.sin((limbAngle*0.6662F*0.6F)))*0.05F*limbDistance+Mth.sin(age*0.09F)*0.02F+Math.min(1.0F,attack*limbDistance*1.3F)*0.38F+rage*0.06F-hurt*0.2F+bP+gd*0.35F;
        this.body.zRot = Mth.sin((limbAngle*0.6662F*0.6F))*0.07F*limbDistance+Mth.sin(age*0.03F)*0.02F+bR+shk*Mth.sin(age*2.1F)*0.07F;
        this.body.yRot = Mth.sin((limbAngle*0.6662F*0.6F))*0.08F*limbDistance+bY+shk*Mth.sin(age*1.6F)*0.06F+gd*0.12F;
        this.body.yScale = 1.0F+Mth.sin(age*0.09F)*0.018F+rage*Mth.sin(age*0.3F)*0.012F;
        this.head.xRot = ((headPitch*0.0175F*0.6F+0.06F+attack*0.1F-Math.min(1.0F,attack*limbDistance*1.3F)*0.15F-hurt*0.5F+hP-bPlag*0.35F)-(0.08F+attack*0.1F+Math.abs(Mth.sin((limbAngle*0.6662F*0.6F)))*0.05F*limbDistance+Mth.sin(age*0.09F)*0.02F+Math.min(1.0F,attack*limbDistance*1.3F)*0.38F+rage*0.06F-hurt*0.2F+bP)*0.85F)*(1.0F-gd)+gd*0.45F;
        this.head.yRot = ((headYaw*0.0175F*0.7F+Mth.sin(age*0.021F)*0.05F+hY-bYlag*0.3F+shk*Mth.sin(age*2.7F)*0.14F)-(Mth.sin((limbAngle*0.6662F*0.6F))*0.08F*limbDistance+bY+shk*Mth.sin(age*1.6F)*0.06F))*(1.0F-gd);
        this.head.zRot = (Mth.sin((limbAngle*0.6662F*0.6F)-0.6F)*0.07F*limbDistance+(Mth.sin(age*0.019F)*Mth.sin(age*0.019F)*Mth.sin(age*0.019F))*0.15F+hurt*0.25F+shk*Mth.sin(age*3.1F)*0.12F)-(Mth.sin((limbAngle*0.6662F*0.6F))*0.07F*limbDistance+Mth.sin(age*0.03F)*0.02F+bR+shk*Mth.sin(age*2.1F)*0.07F);
        this.jaw.xRot = 0.1F+Math.abs(Mth.sin(age*0.05F))*0.15F+attack*(0.3F+Mth.sin(age*0.3F)*0.1F)+hurt*0.3F+rage*0.15F+jaw_+shk*Mth.sin(age*3.7F)*0.12F;
        this.rightLeg.xRot = (Mth.sin((limbAngle*0.6662F*0.6F))*0.7F*limbDistance*(1.0F+Math.min(1.0F,attack*limbDistance*1.3F)*0.3F)+rT);
        this.leftLeg.xRot = (-Mth.sin((limbAngle*0.6662F*0.6F))*0.7F*limbDistance*(1.0F+Math.min(1.0F,attack*limbDistance*1.3F)*0.3F)+lT);
        this.rightShin.xRot = ((0.06F+Math.max(0.0F,-Mth.cos((limbAngle*0.6662F*0.6F)))*0.8F)*limbDistance+rK);
        this.leftShin.xRot = ((0.06F+Math.max(0.0F,Mth.cos((limbAngle*0.6662F*0.6F)))*0.8F)*limbDistance+lK);
        this.rightLeg.y = 11.0F+(13.0F-Math.max(5.0F*Mth.cos((Mth.sin((limbAngle*0.6662F*0.6F))*0.7F*limbDistance*(1.0F+Math.min(1.0F,attack*limbDistance*1.3F)*0.3F)+rT))+8.0F*Mth.cos((Mth.sin((limbAngle*0.6662F*0.6F))*0.7F*limbDistance*(1.0F+Math.min(1.0F,attack*limbDistance*1.3F)*0.3F)+rT)+((0.06F+Math.max(0.0F,-Mth.cos((limbAngle*0.6662F*0.6F)))*0.8F)*limbDistance+rK)),5.0F*Mth.cos((-Mth.sin((limbAngle*0.6662F*0.6F))*0.7F*limbDistance*(1.0F+Math.min(1.0F,attack*limbDistance*1.3F)*0.3F)+lT))+8.0F*Mth.cos((-Mth.sin((limbAngle*0.6662F*0.6F))*0.7F*limbDistance*(1.0F+Math.min(1.0F,attack*limbDistance*1.3F)*0.3F)+lT)+((0.06F+Math.max(0.0F,Mth.cos((limbAngle*0.6662F*0.6F)))*0.8F)*limbDistance+lK))));
        this.leftLeg.y = 11.0F+(13.0F-Math.max(5.0F*Mth.cos((Mth.sin((limbAngle*0.6662F*0.6F))*0.7F*limbDistance*(1.0F+Math.min(1.0F,attack*limbDistance*1.3F)*0.3F)+rT))+8.0F*Mth.cos((Mth.sin((limbAngle*0.6662F*0.6F))*0.7F*limbDistance*(1.0F+Math.min(1.0F,attack*limbDistance*1.3F)*0.3F)+rT)+((0.06F+Math.max(0.0F,-Mth.cos((limbAngle*0.6662F*0.6F)))*0.8F)*limbDistance+rK)),5.0F*Mth.cos((-Mth.sin((limbAngle*0.6662F*0.6F))*0.7F*limbDistance*(1.0F+Math.min(1.0F,attack*limbDistance*1.3F)*0.3F)+lT))+8.0F*Mth.cos((-Mth.sin((limbAngle*0.6662F*0.6F))*0.7F*limbDistance*(1.0F+Math.min(1.0F,attack*limbDistance*1.3F)*0.3F)+lT)+((0.06F+Math.max(0.0F,Mth.cos((limbAngle*0.6662F*0.6F)))*0.8F)*limbDistance+lK))));
        this.body.y = 8.0F+(13.0F-Math.max(5.0F*Mth.cos((Mth.sin((limbAngle*0.6662F*0.6F))*0.7F*limbDistance*(1.0F+Math.min(1.0F,attack*limbDistance*1.3F)*0.3F)+rT))+8.0F*Mth.cos((Mth.sin((limbAngle*0.6662F*0.6F))*0.7F*limbDistance*(1.0F+Math.min(1.0F,attack*limbDistance*1.3F)*0.3F)+rT)+((0.06F+Math.max(0.0F,-Mth.cos((limbAngle*0.6662F*0.6F)))*0.8F)*limbDistance+rK)),5.0F*Mth.cos((-Mth.sin((limbAngle*0.6662F*0.6F))*0.7F*limbDistance*(1.0F+Math.min(1.0F,attack*limbDistance*1.3F)*0.3F)+lT))+8.0F*Mth.cos((-Mth.sin((limbAngle*0.6662F*0.6F))*0.7F*limbDistance*(1.0F+Math.min(1.0F,attack*limbDistance*1.3F)*0.3F)+lT)+((0.06F+Math.max(0.0F,Mth.cos((limbAngle*0.6662F*0.6F)))*0.8F)*limbDistance+lK))))+drop;
        this.rightArm.xRot = ((-0.1F+(-Mth.sin((limbAngle*0.6662F*0.6F))*0.4F*limbDistance-Mth.sin((limbAngle*0.6662F*0.6F))*0.55F*Math.min(1.0F,attack*limbDistance*1.3F)+Mth.sin(age*0.04F)*0.03F)*(1.0F-gL)-Math.min(1.0F,attack*limbDistance*1.3F)*0.2F-attack*0.45F+rAP)-(0.08F+attack*0.1F+Math.abs(Mth.sin((limbAngle*0.6662F*0.6F)))*0.05F*limbDistance+Mth.sin(age*0.09F)*0.02F+Math.min(1.0F,attack*limbDistance*1.3F)*0.38F+rage*0.06F-hurt*0.2F+bP)*1.0F+gL*(Math.abs(Mth.sin((limbAngle*0.6662F*0.6F)))*0.05F*limbDistance+Mth.sin(age*0.09F)*0.02F))*(1.0F-gd)+-1.84F*gd;
        this.leftArm.xRot = ((-0.1F+(Mth.sin((limbAngle*0.6662F*0.6F))*0.4F*limbDistance+Mth.sin((limbAngle*0.6662F*0.6F))*0.55F*Math.min(1.0F,attack*limbDistance*1.3F)+Mth.sin(age*0.04F+1.0F)*0.03F)*(1.0F-gL)-Math.min(1.0F,attack*limbDistance*1.3F)*0.2F-attack*0.4F+lAP)-(0.08F+attack*0.1F+Math.abs(Mth.sin((limbAngle*0.6662F*0.6F)))*0.05F*limbDistance+Mth.sin(age*0.09F)*0.02F+Math.min(1.0F,attack*limbDistance*1.3F)*0.38F+rage*0.06F-hurt*0.2F+bP)*1.0F+gL*(Math.abs(Mth.sin((limbAngle*0.6662F*0.6F)))*0.05F*limbDistance+Mth.sin(age*0.09F)*0.02F))*(1.0F-gd)+-1.84F*gd;
        this.rightArm.zRot = ((0.04F+attack*0.12F+Mth.sin(age*0.09F)*0.025F*(1.0F-gL)+Math.min(1.0F,attack*limbDistance*1.3F)*0.15F+rAR)-(Mth.sin((limbAngle*0.6662F*0.6F))*0.07F*limbDistance+Mth.sin(age*0.03F)*0.02F+bR+shk*Mth.sin(age*2.1F)*0.07F)+gL*(Mth.sin((limbAngle*0.6662F*0.6F))*0.07F*limbDistance+Mth.sin(age*0.03F)*0.02F+shk*Mth.sin(age*2.1F)*0.07F))*(1.0F-gd)+0.23F*gd;
        this.leftArm.zRot = ((-0.04F-attack*0.12F-Mth.sin(age*0.09F)*0.025F*(1.0F-gL)-Math.min(1.0F,attack*limbDistance*1.3F)*0.15F+lAR)-(Mth.sin((limbAngle*0.6662F*0.6F))*0.07F*limbDistance+Mth.sin(age*0.03F)*0.02F+bR+shk*Mth.sin(age*2.1F)*0.07F)+gL*(Mth.sin((limbAngle*0.6662F*0.6F))*0.07F*limbDistance+Mth.sin(age*0.03F)*0.02F+shk*Mth.sin(age*2.1F)*0.07F))*(1.0F-gd)+-0.23F*gd;
        this.rightArm.yRot = ((rAY)-(Mth.sin((limbAngle*0.6662F*0.6F))*0.08F*limbDistance+bY+shk*Mth.sin(age*1.6F)*0.06F)+gL*(Mth.sin((limbAngle*0.6662F*0.6F))*0.08F*limbDistance+shk*Mth.sin(age*1.6F)*0.06F))*(1.0F-gd)+-0.63F*gd;
        this.leftArm.yRot = ((lAY)-(Mth.sin((limbAngle*0.6662F*0.6F))*0.08F*limbDistance+bY+shk*Mth.sin(age*1.6F)*0.06F)+gL*(Mth.sin((limbAngle*0.6662F*0.6F))*0.08F*limbDistance+shk*Mth.sin(age*1.6F)*0.06F))*(1.0F-gd)+0.63F*gd;
        this.rightForearm.xRot = (-0.15F-Math.max(0.0F,-Mth.sin((limbAngle*0.6662F*0.6F)))*0.3F*limbDistance*(1.0F-gL)-attack*0.45F+rF)*(1.0F-gd)+-0.93F*gd;
        this.leftForearm.xRot = (-0.15F-Math.max(0.0F,Mth.sin((limbAngle*0.6662F*0.6F)))*0.3F*limbDistance*(1.0F-gL)-attack*0.45F+lF)*(1.0F-gd)+-0.93F*gd;
        this.backMass.yScale = 1.0F+Mth.sin(age*0.06F)*0.03F+mass;
        this.backMass.xScale = 1.0F+Mth.sin(age*0.06F+1.0F)*0.02F-mass*0.5F;
        this.rock.xScale = rockV;
        this.rock.yScale = rockV;
        this.rock.zScale = rockV;
        this.rightHand.xRot = (-0.12F-attack*0.15F+rF*0.15F+Mth.sin(age*0.07F)*0.03F*(1.0F-gL))*(1.0F-gd)+-0.6F*gd;
        this.leftHand.xRot = (-0.12F-attack*0.15F+lF*0.15F+Mth.sin(age*0.07F)*0.03F*(1.0F-gL))*(1.0F-gd)+-0.6F*gd;
        this.tail0.xRot = (-3.08F+Mth.sin(age*0.09F)*0.02F-Math.min(1.0F,attack*limbDistance*1.3F)*0.15F)*(1.0F-tE)+(-0.85F+Mth.sin(age*0.05F)*0.06F+Math.abs(Mth.sin((limbAngle*0.6662F*0.6F)))*0.03F*limbDistance-Math.min(1.0F,attack*limbDistance*1.3F)*0.35F+tR)*tE;
        this.tail0.yRot = (Mth.sin(age*0.045F-0F*0.5F)*0.1F+Mth.sin((limbAngle*0.6662F*0.6F)-0F*0.3F)*0.05F*limbDistance+tW*Mth.sin(age*0.35F-0F*0.4F)*0.1F)*tE+tY;
        this.tail0.zRot = (-0.25F+Mth.sin(age*0.037F)*0.05F)*tE;
        this.tail1.xRot = (-0.04F+Mth.sin(age*0.05F-1F*0.4F)*0.02F+rage*Mth.sin(age*0.9F-1F*0.7F)*0.03F)*(1.0F-tE)+(0.22F+Mth.sin(age*0.06F-1F*0.55F)*0.07F+Mth.sin((limbAngle*0.6662F*0.6F)*2.0F-1F*0.5F)*0.03F*limbDistance+tc1+(tW+rage*0.5F)*Mth.sin(age*2.3F-1F*0.9F)*0.07F+Math.min(1.0F,attack*limbDistance*1.3F)*Mth.sin((limbAngle*0.6662F*0.6F)*2.0F-1F*0.6F)*0.08F)*tE;
        this.tail1.yRot = (Mth.sin(age*0.045F-1F*0.5F)*0.1F+Mth.sin((limbAngle*0.6662F*0.6F)-1F*0.3F)*0.05F*limbDistance+tW*Mth.sin(age*0.35F-1F*0.4F)*0.1F)*tE;
        this.tail1.zRot = (Mth.sin(age*0.037F-1F*0.6F)*0.05F)*tE;
        this.tail2.xRot = (-0.04F+Mth.sin(age*0.05F-2F*0.4F)*0.02F+rage*Mth.sin(age*0.9F-2F*0.7F)*0.03F)*(1.0F-tE)+(0.22F+Mth.sin(age*0.06F-2F*0.55F)*0.07F+Mth.sin((limbAngle*0.6662F*0.6F)*2.0F-2F*0.5F)*0.03F*limbDistance+tc2+(tW+rage*0.5F)*Mth.sin(age*2.3F-2F*0.9F)*0.07F+Math.min(1.0F,attack*limbDistance*1.3F)*Mth.sin((limbAngle*0.6662F*0.6F)*2.0F-2F*0.6F)*0.08F)*tE;
        this.tail2.yRot = (Mth.sin(age*0.045F-2F*0.5F)*0.1F+Mth.sin((limbAngle*0.6662F*0.6F)-2F*0.3F)*0.05F*limbDistance+tW*Mth.sin(age*0.35F-2F*0.4F)*0.1F)*tE;
        this.tail2.zRot = (Mth.sin(age*0.037F-2F*0.6F)*0.05F)*tE;
        this.tail3.xRot = (-0.03F+Mth.sin(age*0.05F-3F*0.4F)*0.02F+rage*Mth.sin(age*0.9F-3F*0.7F)*0.03F)*(1.0F-tE)+(0.22F+Mth.sin(age*0.06F-3F*0.55F)*0.07F+Mth.sin((limbAngle*0.6662F*0.6F)*2.0F-3F*0.5F)*0.03F*limbDistance+tc3+(tW+rage*0.5F)*Mth.sin(age*2.3F-3F*0.9F)*0.07F+Math.min(1.0F,attack*limbDistance*1.3F)*Mth.sin((limbAngle*0.6662F*0.6F)*2.0F-3F*0.6F)*0.08F)*tE;
        this.tail3.yRot = (Mth.sin(age*0.045F-3F*0.5F)*0.1F+Mth.sin((limbAngle*0.6662F*0.6F)-3F*0.3F)*0.05F*limbDistance+tW*Mth.sin(age*0.35F-3F*0.4F)*0.1F)*tE;
        this.tail3.zRot = (Mth.sin(age*0.037F-3F*0.6F)*0.05F)*tE;
        this.tail4.xRot = (-0.03F+Mth.sin(age*0.05F-4F*0.4F)*0.02F+rage*Mth.sin(age*0.9F-4F*0.7F)*0.03F)*(1.0F-tE)+(0.22F+Mth.sin(age*0.06F-4F*0.55F)*0.07F+Mth.sin((limbAngle*0.6662F*0.6F)*2.0F-4F*0.5F)*0.03F*limbDistance+tc4+(tW+rage*0.5F)*Mth.sin(age*2.3F-4F*0.9F)*0.07F+Math.min(1.0F,attack*limbDistance*1.3F)*Mth.sin((limbAngle*0.6662F*0.6F)*2.0F-4F*0.6F)*0.08F)*tE;
        this.tail4.yRot = (Mth.sin(age*0.045F-4F*0.5F)*0.1F+Mth.sin((limbAngle*0.6662F*0.6F)-4F*0.3F)*0.05F*limbDistance+tW*Mth.sin(age*0.35F-4F*0.4F)*0.1F)*tE;
        this.tail4.zRot = (Mth.sin(age*0.037F-4F*0.6F)*0.05F)*tE;
        this.tail5.xRot = (-0.02F+Mth.sin(age*0.05F-5F*0.4F)*0.02F+rage*Mth.sin(age*0.9F-5F*0.7F)*0.03F)*(1.0F-tE)+(0.22F+Mth.sin(age*0.06F-5F*0.55F)*0.07F+Mth.sin((limbAngle*0.6662F*0.6F)*2.0F-5F*0.5F)*0.03F*limbDistance+tc5+(tW+rage*0.5F)*Mth.sin(age*2.3F-5F*0.9F)*0.07F+Math.min(1.0F,attack*limbDistance*1.3F)*Mth.sin((limbAngle*0.6662F*0.6F)*2.0F-5F*0.6F)*0.08F)*tE;
        this.tail5.yRot = (Mth.sin(age*0.045F-5F*0.5F)*0.1F+Mth.sin((limbAngle*0.6662F*0.6F)-5F*0.3F)*0.05F*limbDistance+tW*Mth.sin(age*0.35F-5F*0.4F)*0.1F)*tE;
        this.tail5.zRot = (Mth.sin(age*0.037F-5F*0.6F)*0.05F)*tE;
        this.tail6.xRot = (-0.02F+Mth.sin(age*0.05F-6F*0.4F)*0.02F+rage*Mth.sin(age*0.9F-6F*0.7F)*0.03F)*(1.0F-tE)+(0.22F+Mth.sin(age*0.06F-6F*0.55F)*0.07F+Mth.sin((limbAngle*0.6662F*0.6F)*2.0F-6F*0.5F)*0.03F*limbDistance+tc6+(tW+rage*0.5F)*Mth.sin(age*2.3F-6F*0.9F)*0.07F+Math.min(1.0F,attack*limbDistance*1.3F)*Mth.sin((limbAngle*0.6662F*0.6F)*2.0F-6F*0.6F)*0.08F)*tE;
        this.tail6.yRot = (Mth.sin(age*0.045F-6F*0.5F)*0.1F+Mth.sin((limbAngle*0.6662F*0.6F)-6F*0.3F)*0.05F*limbDistance+tW*Mth.sin(age*0.35F-6F*0.4F)*0.1F)*tE;
        this.tail6.zRot = (Mth.sin(age*0.037F-6F*0.6F)*0.05F)*tE;
        this.tail7.xRot = (0.0F+Mth.sin(age*0.05F-7F*0.4F)*0.02F+rage*Mth.sin(age*0.9F-7F*0.7F)*0.03F)*(1.0F-tE)+(0.22F+Mth.sin(age*0.06F-7F*0.55F)*0.07F+Mth.sin((limbAngle*0.6662F*0.6F)*2.0F-7F*0.5F)*0.03F*limbDistance+tc7+(tW+rage*0.5F)*Mth.sin(age*2.3F-7F*0.9F)*0.07F+Math.min(1.0F,attack*limbDistance*1.3F)*Mth.sin((limbAngle*0.6662F*0.6F)*2.0F-7F*0.6F)*0.08F)*tE;
        this.tail7.yRot = (Mth.sin(age*0.045F-7F*0.5F)*0.1F+Mth.sin((limbAngle*0.6662F*0.6F)-7F*0.3F)*0.05F*limbDistance+tW*Mth.sin(age*0.35F-7F*0.4F)*0.1F)*tE;
        this.tail7.zRot = (Mth.sin(age*0.037F-7F*0.6F)*0.05F)*tE;
        this.tail8.xRot = (0.05F+Mth.sin(age*0.05F-8F*0.4F)*0.02F+rage*Mth.sin(age*0.9F-8F*0.7F)*0.03F)*(1.0F-tE)+(0.22F+Mth.sin(age*0.06F-8F*0.55F)*0.07F+Mth.sin((limbAngle*0.6662F*0.6F)*2.0F-8F*0.5F)*0.03F*limbDistance+tc8+(tW+rage*0.5F)*Mth.sin(age*2.3F-8F*0.9F)*0.07F+Math.min(1.0F,attack*limbDistance*1.3F)*Mth.sin((limbAngle*0.6662F*0.6F)*2.0F-8F*0.6F)*0.08F)*tE;
        this.tail8.yRot = (Mth.sin(age*0.045F-8F*0.5F)*0.1F+Mth.sin((limbAngle*0.6662F*0.6F)-8F*0.3F)*0.05F*limbDistance+tW*Mth.sin(age*0.35F-8F*0.4F)*0.1F)*tE;
        this.tail8.zRot = (Mth.sin(age*0.037F-8F*0.6F)*0.05F)*tE;
        this.tail9.xRot = (0.1F+Mth.sin(age*0.05F-9F*0.4F)*0.02F+rage*Mth.sin(age*0.9F-9F*0.7F)*0.03F)*(1.0F-tE)+(0.22F+Mth.sin(age*0.06F-9F*0.55F)*0.07F+Mth.sin((limbAngle*0.6662F*0.6F)*2.0F-9F*0.5F)*0.03F*limbDistance+tc9+(tW+rage*0.5F)*Mth.sin(age*2.3F-9F*0.9F)*0.07F+Math.min(1.0F,attack*limbDistance*1.3F)*Mth.sin((limbAngle*0.6662F*0.6F)*2.0F-9F*0.6F)*0.08F)*tE;
        this.tail9.yRot = (Mth.sin(age*0.045F-9F*0.5F)*0.1F+Mth.sin((limbAngle*0.6662F*0.6F)-9F*0.3F)*0.05F*limbDistance+tW*Mth.sin(age*0.35F-9F*0.4F)*0.1F)*tE;
        this.tail9.zRot = (Mth.sin(age*0.037F-9F*0.6F)*0.05F)*tE;
        this.tail10.xRot = (0.18F+Mth.sin(age*0.05F-10F*0.4F)*0.02F+rage*Mth.sin(age*0.9F-10F*0.7F)*0.03F)*(1.0F-tE)+(0.22F+Mth.sin(age*0.06F-10F*0.55F)*0.07F+Mth.sin((limbAngle*0.6662F*0.6F)*2.0F-10F*0.5F)*0.03F*limbDistance+tc10+(tW+rage*0.5F)*Mth.sin(age*2.3F-10F*0.9F)*0.07F+Math.min(1.0F,attack*limbDistance*1.3F)*Mth.sin((limbAngle*0.6662F*0.6F)*2.0F-10F*0.6F)*0.08F)*tE;
        this.tail10.yRot = (Mth.sin(age*0.045F-10F*0.5F)*0.1F+Mth.sin((limbAngle*0.6662F*0.6F)-10F*0.3F)*0.05F*limbDistance+tW*Mth.sin(age*0.35F-10F*0.4F)*0.1F)*tE;
        this.tail10.zRot = (Mth.sin(age*0.037F-10F*0.6F)*0.05F)*tE;
        this.tail11.xRot = (0.25F+Mth.sin(age*0.05F-11F*0.4F)*0.02F+rage*Mth.sin(age*0.9F-11F*0.7F)*0.03F)*(1.0F-tE)+(0.22F+Mth.sin(age*0.06F-11F*0.55F)*0.07F+Mth.sin((limbAngle*0.6662F*0.6F)*2.0F-11F*0.5F)*0.03F*limbDistance+tc11+(tW+rage*0.5F)*Mth.sin(age*2.3F-11F*0.9F)*0.07F+Math.min(1.0F,attack*limbDistance*1.3F)*Mth.sin((limbAngle*0.6662F*0.6F)*2.0F-11F*0.6F)*0.08F)*tE;
        this.tail11.yRot = (Mth.sin(age*0.045F-11F*0.5F)*0.1F+Mth.sin((limbAngle*0.6662F*0.6F)-11F*0.3F)*0.05F*limbDistance+tW*Mth.sin(age*0.35F-11F*0.4F)*0.1F)*tE;
        this.tail11.zRot = (Mth.sin(age*0.037F-11F*0.6F)*0.05F)*tE;
        this.tail0.yScale = 0.5F+0.5F*tE+tL;
        this.tail0.x = 0.5F;
        this.tail0.y = -9.0F+1.5F*(1.0F-tE);
        this.tail0.z = 3.5F+2.8F*(1.0F-tE);
        { // hook_t0: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] hookT0Segs = {this.hookT02, this.hookT03, this.hookT04, this.hookT05};
            float tw = twitch(age, 0.00F) * 0.50F;
            for (int i = 0; i < hookT0Segs.length; i++) {
                float f = (i + 1) / (float) hookT0Segs.length;
                float wave = Mth.sin(age * 0.090F - i * 0.55F + 0.00F);
                float live = (0.35F + (0.40F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * -0.40F * f) * 1.000F;
                hookT0Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                hookT0Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.063F - i * 0.55F + 0.00F);
            }
            this.hookT01.xRot = 2.60F + Mth.sin(age * 0.045F + 0.00F) * 0.1F + tw * 0.05F;
            this.hookT01.zRot = 0.90F + Mth.cos(age * 0.036F + 0.00F) * 0.08F;
        }
        { // hook_t1: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] hookT1Segs = {this.hookT12, this.hookT13, this.hookT14, this.hookT15};
            float tw = twitch(age, 1.50F) * 0.50F;
            for (int i = 0; i < hookT1Segs.length; i++) {
                float f = (i + 1) / (float) hookT1Segs.length;
                float wave = Mth.sin(age * 0.090F - i * 0.55F + 1.50F);
                float live = (0.35F + (0.40F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * -0.40F * f) * 1.000F;
                hookT1Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                hookT1Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.063F - i * 0.55F + 1.50F);
            }
            this.hookT11.xRot = 2.50F + Mth.sin(age * 0.045F + 1.50F) * 0.1F + tw * 0.05F;
            this.hookT11.zRot = -1.00F + Mth.cos(age * 0.036F + 1.50F) * 0.08F;
        }
        { // hook_t2: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] hookT2Segs = {this.hookT22, this.hookT23, this.hookT24, this.hookT25};
            float tw = twitch(age, 3.00F) * 0.50F;
            for (int i = 0; i < hookT2Segs.length; i++) {
                float f = (i + 1) / (float) hookT2Segs.length;
                float wave = Mth.sin(age * 0.090F - i * 0.55F + 3.00F);
                float live = (0.35F + (0.40F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * -0.40F * f) * 1.000F;
                hookT2Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                hookT2Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.063F - i * 0.55F + 3.00F);
            }
            this.hookT21.xRot = 1.60F + Mth.sin(age * 0.045F + 3.00F) * 0.1F + tw * 0.05F;
            this.hookT21.zRot = 0.90F + Mth.cos(age * 0.036F + 3.00F) * 0.08F;
        }
        { // hook_t3: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] hookT3Segs = {this.hookT32, this.hookT33, this.hookT34, this.hookT35};
            float tw = twitch(age, 4.20F) * 0.50F;
            for (int i = 0; i < hookT3Segs.length; i++) {
                float f = (i + 1) / (float) hookT3Segs.length;
                float wave = Mth.sin(age * 0.090F - i * 0.55F + 4.20F);
                float live = (0.35F + (0.40F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * -0.40F * f) * 1.000F;
                hookT3Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                hookT3Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.063F - i * 0.55F + 4.20F);
            }
            this.hookT31.xRot = 1.70F + Mth.sin(age * 0.045F + 4.20F) * 0.1F + tw * 0.05F;
            this.hookT31.zRot = -0.50F + Mth.cos(age * 0.036F + 4.20F) * 0.08F;
        }
        { // hook_t4: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] hookT4Segs = {this.hookT42, this.hookT43, this.hookT44, this.hookT45};
            float tw = twitch(age, 5.10F) * 0.50F;
            for (int i = 0; i < hookT4Segs.length; i++) {
                float f = (i + 1) / (float) hookT4Segs.length;
                float wave = Mth.sin(age * 0.090F - i * 0.55F + 5.10F);
                float live = (0.35F + (0.40F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * -0.40F * f) * 1.000F;
                hookT4Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                hookT4Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.063F - i * 0.55F + 5.10F);
            }
            this.hookT41.xRot = 1.80F + Mth.sin(age * 0.045F + 5.10F) * 0.1F + tw * 0.05F;
            this.hookT41.zRot = 1.10F + Mth.cos(age * 0.036F + 5.10F) * 0.08F;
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
