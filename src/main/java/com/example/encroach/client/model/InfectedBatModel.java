package com.example.encroach.client.model;

import com.example.encroach.entity.infected.InfectedBatEntity;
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
 * 감염 박쥐 모델 (텍스처 64x64).
 * Blockbench 에서 "Java Entity (Mojang mappings)"로 내보낸 코드의 createBodyLayer() 로
 * 교체할 수 있습니다. 부위 이름을 똑같이 맞추면 아래 애니메이션(setupAnim)도 그대로 작동합니다.
 */
public class InfectedBatModel extends EntityModel<InfectedBatEntity> {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart mandR;
    private final ModelPart mandL;
    private final ModelPart tongue1;
    private final ModelPart tongue2;
    private final ModelPart tongue3;
    private final ModelPart tongue4;
    private final ModelPart tongue5;
    private final ModelPart earR;
    private final ModelPart earL;
    private final ModelPart hump;
    private final ModelPart tail0;
    private final ModelPart tail1;
    private final ModelPart tail2;
    private final ModelPart tail3;
    private final ModelPart tail4;
    private final ModelPart rWing;
    private final ModelPart rWingTip;
    private final ModelPart rFinger0;
    private final ModelPart rFinger1;
    private final ModelPart rFinger2;
    private final ModelPart lWing;
    private final ModelPart lWingTip;
    private final ModelPart lFinger0;
    private final ModelPart lFinger1;
    private final ModelPart lFinger2;
    private final ModelPart rLeg;
    private final ModelPart rClaw;
    private final ModelPart lLeg;
    private final ModelPart lClaw;
    private final ModelPart backT01;
    private final ModelPart backT02;
    private final ModelPart backT03;
    private final ModelPart backT11;
    private final ModelPart backT12;
    private final ModelPart backT13;

    public InfectedBatModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.mandR = this.head.getChild("mand_r");
        this.mandL = this.head.getChild("mand_l");
        this.tongue1 = this.head.getChild("tongue1");
        this.tongue2 = this.tongue1.getChild("tongue2");
        this.tongue3 = this.tongue2.getChild("tongue3");
        this.tongue4 = this.tongue3.getChild("tongue4");
        this.tongue5 = this.tongue4.getChild("tongue5");
        this.earR = this.head.getChild("ear_r");
        this.earL = this.head.getChild("ear_l");
        this.hump = this.body.getChild("hump");
        this.tail0 = this.body.getChild("tail0");
        this.tail1 = this.tail0.getChild("tail1");
        this.tail2 = this.tail1.getChild("tail2");
        this.tail3 = this.tail2.getChild("tail3");
        this.tail4 = this.tail3.getChild("tail4");
        this.rWing = this.body.getChild("r_wing");
        this.rWingTip = this.rWing.getChild("r_wing_tip");
        this.rFinger0 = this.rWingTip.getChild("r_finger0");
        this.rFinger1 = this.rWingTip.getChild("r_finger1");
        this.rFinger2 = this.rWingTip.getChild("r_finger2");
        this.lWing = this.body.getChild("l_wing");
        this.lWingTip = this.lWing.getChild("l_wing_tip");
        this.lFinger0 = this.lWingTip.getChild("l_finger0");
        this.lFinger1 = this.lWingTip.getChild("l_finger1");
        this.lFinger2 = this.lWingTip.getChild("l_finger2");
        this.rLeg = this.body.getChild("r_leg");
        this.rClaw = this.rLeg.getChild("r_claw");
        this.lLeg = this.body.getChild("l_leg");
        this.lClaw = this.lLeg.getChild("l_claw");
        this.backT01 = this.body.getChild("back_t01");
        this.backT02 = this.backT01.getChild("back_t02");
        this.backT03 = this.backT02.getChild("back_t03");
        this.backT11 = this.body.getChild("back_t11");
        this.backT12 = this.backT11.getChild("back_t12");
        this.backT13 = this.backT12.getChild("back_t13");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition r = modelData.getRoot();
        PartDefinition bodyData = r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -1.5F, -3.0F, 3.0F, 3.0F, 6.0F).texOffs(34, 44).addBox(-1.5F, 1.5F, -2.5F, 3.0F, 1.0F, 1.0F).texOffs(42, 44).addBox(-1.5F, 1.5F, -1.0F, 3.0F, 1.0F, 1.0F).texOffs(50, 44).addBox(-1.5F, 1.5F, 0.5F, 3.0F, 1.0F, 1.0F).texOffs(0, 47).addBox(-1.5F, 1.5F, 2.0F, 3.0F, 1.0F, 1.0F).texOffs(8, 47).addBox(-0.5F, -2.5F, 2.0F, 1.0F, 1.0F, 1.0F).texOffs(12, 47).addBox(-0.5F, -2.5F, -2.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 17.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition headData = bodyData.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 9).addBox(-2.0F, -2.5F, -4.0F, 4.0F, 3.0F, 4.0F).texOffs(0, 41).addBox(-1.5F, -0.5F, -4.5F, 3.0F, 2.0F, 1.0F).texOffs(8, 41).addBox(-1.0F, -3.0F, -2.5F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -0.5F, -3.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition jawData = headData.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 36).addBox(-1.5F, 0.0F, -4.0F, 3.0F, 1.0F, 4.0F).texOffs(16, 47).addBox(-1.5F, -1.0F, -4.0F, 1.0F, 1.0F, 1.0F).texOffs(20, 47).addBox(0.5F, -1.0F, -4.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, -1.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition mandRData = headData.addOrReplaceChild("mand_r", CubeListBuilder.create().texOffs(16, 9).addBox(-0.5F, -1.5F, -4.0F, 1.0F, 3.0F, 4.0F).texOffs(24, 47).addBox(0.1F, -1.0F, -4.5F, 1.0F, 1.0F, 1.0F).texOffs(28, 47).addBox(0.1F, 0.5F, -3.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-2.0F, 0.0F, -1.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition mandLData = headData.addOrReplaceChild("mand_l", CubeListBuilder.create().texOffs(26, 9).addBox(-0.5F, -1.5F, -4.0F, 1.0F, 3.0F, 4.0F).texOffs(32, 47).addBox(-1.1F, -1.0F, -4.5F, 1.0F, 1.0F, 1.0F).texOffs(36, 47).addBox(-1.1F, 0.5F, -3.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(2.0F, 0.0F, -1.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tongue1Data = headData.addOrReplaceChild("tongue1", CubeListBuilder.create().texOffs(16, 41).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.5F, -3.5F, -1.28F, 0.00F, 0.00F));
        PartDefinition tongue2Data = tongue1Data.addOrReplaceChild("tongue2", CubeListBuilder.create().texOffs(20, 41).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition tongue3Data = tongue2Data.addOrReplaceChild("tongue3", CubeListBuilder.create().texOffs(24, 41).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition tongue4Data = tongue3Data.addOrReplaceChild("tongue4", CubeListBuilder.create().texOffs(28, 41).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition tongue5Data = tongue4Data.addOrReplaceChild("tongue5", CubeListBuilder.create().texOffs(32, 41).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition earRData = headData.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(0, 30).addBox(-1.0F, -5.0F, -0.5F, 2.0F, 5.0F, 1.0F).texOffs(36, 41).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 2.0F, 1.0F).texOffs(40, 47).addBox(-1.3F, -3.0F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-1.2F, -2.5F, -1.0F, 0.25F, 0.00F, -0.45F));
        PartDefinition earLData = headData.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(6, 30).addBox(-1.0F, -5.0F, -0.5F, 2.0F, 5.0F, 1.0F).texOffs(40, 41).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 2.0F, 1.0F).texOffs(44, 47).addBox(0.3F, -3.0F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(1.2F, -2.5F, -1.0F, 0.25F, 0.00F, 0.45F));
        PartDefinition humpData = bodyData.addOrReplaceChild("hump", CubeListBuilder.create().texOffs(14, 36).addBox(-1.5F, -2.0F, -1.5F, 3.0F, 2.0F, 3.0F).texOffs(44, 41).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -1.5F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail0Data = bodyData.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(52, 41).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 1.40F, 0.00F, 0.00F));
        PartDefinition tail1Data = tail0Data.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(56, 41).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition tail2Data = tail1Data.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(60, 41).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition tail3Data = tail2Data.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(0, 44).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition tail4Data = tail3Data.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(4, 44).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F).texOffs(8, 44).addBox(-0.5F, 1.5F, -1.5F, 1.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition rWingData = bodyData.addOrReplaceChild("r_wing", CubeListBuilder.create().texOffs(48, 47).addBox(-7.0F, -0.5F, -0.5F, 7.0F, 1.0F, 1.0F).texOffs(12, 30).addBox(-7.0F, 0.0F, 0.0F, 7.0F, 0.0F, 6.0F),
                PartPose.offsetAndRotation(-1.5F, -1.0F, -2.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition rWingTipData = rWingData.addOrReplaceChild("r_wing_tip", CubeListBuilder.create().texOffs(0, 49).addBox(-9.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F).texOffs(0, 16).addBox(-9.0F, 0.0F, 0.0F, 9.0F, 0.0F, 7.0F).texOffs(14, 44).addBox(-0.5F, -0.5F, -2.5F, 1.0F, 1.0F, 2.0F).texOffs(20, 49).addBox(-0.5F, -1.5F, -3.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-7.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition rFinger0Data = rWingTipData.addOrReplaceChild("r_finger0", CubeListBuilder.create().texOffs(32, 16).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 6.0F).texOffs(24, 49).addBox(-0.5F, -0.5F, 6.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.00F, -0.25F, 0.00F));
        PartDefinition rFinger1Data = rWingTipData.addOrReplaceChild("r_finger1", CubeListBuilder.create().texOffs(18, 0).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 7.0F).texOffs(28, 49).addBox(-0.5F, -0.5F, 7.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-5.5F, 0.0F, 0.0F, 0.00F, -0.50F, 0.00F));
        PartDefinition rFinger2Data = rWingTipData.addOrReplaceChild("r_finger2", CubeListBuilder.create().texOffs(46, 16).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 6.0F).texOffs(32, 49).addBox(-0.5F, -0.5F, 6.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-8.5F, 0.0F, 0.0F, 0.00F, -0.85F, 0.00F));
        PartDefinition lWingData = bodyData.addOrReplaceChild("l_wing", CubeListBuilder.create().texOffs(36, 49).addBox(0.0F, -0.5F, -0.5F, 7.0F, 1.0F, 1.0F).texOffs(38, 30).addBox(0.0F, 0.0F, 0.0F, 7.0F, 0.0F, 6.0F),
                PartPose.offsetAndRotation(1.5F, -1.0F, -2.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition lWingTipData = lWingData.addOrReplaceChild("l_wing_tip", CubeListBuilder.create().texOffs(0, 51).addBox(0.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F).texOffs(0, 23).addBox(0.0F, 0.0F, 0.0F, 9.0F, 0.0F, 7.0F).texOffs(20, 44).addBox(-0.5F, -0.5F, -2.5F, 1.0F, 1.0F, 2.0F).texOffs(20, 51).addBox(-0.5F, -1.5F, -3.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(7.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition lFinger0Data = lWingTipData.addOrReplaceChild("l_finger0", CubeListBuilder.create().texOffs(32, 23).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 6.0F).texOffs(24, 51).addBox(-0.5F, -0.5F, 6.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.00F, 0.25F, 0.00F));
        PartDefinition lFinger1Data = lWingTipData.addOrReplaceChild("l_finger1", CubeListBuilder.create().texOffs(34, 0).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 7.0F).texOffs(28, 51).addBox(-0.5F, -0.5F, 7.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(5.5F, 0.0F, 0.0F, 0.00F, 0.50F, 0.00F));
        PartDefinition lFinger2Data = lWingTipData.addOrReplaceChild("l_finger2", CubeListBuilder.create().texOffs(46, 23).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 6.0F).texOffs(32, 51).addBox(-0.5F, -0.5F, 6.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(8.5F, 0.0F, 0.0F, 0.00F, 0.85F, 0.00F));
        PartDefinition rLegData = bodyData.addOrReplaceChild("r_leg", CubeListBuilder.create().texOffs(26, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-1.0F, 1.5F, 2.5F, 0.90F, 0.00F, 0.00F));
        PartDefinition rClawData = rLegData.addOrReplaceChild("r_claw", CubeListBuilder.create().texOffs(26, 44).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F).texOffs(36, 51).addBox(-0.5F, 1.0F, -1.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -0.40F, 0.00F, 0.00F));
        PartDefinition lLegData = bodyData.addOrReplaceChild("l_leg", CubeListBuilder.create().texOffs(30, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(1.0F, 1.5F, 2.5F, 0.90F, 0.00F, 0.00F));
        PartDefinition lClawData = lLegData.addOrReplaceChild("l_claw", CubeListBuilder.create().texOffs(30, 44).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F).texOffs(40, 51).addBox(-0.5F, 1.0F, -1.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -0.40F, 0.00F, 0.00F));
        PartDefinition backT01Data = bodyData.addOrReplaceChild("back_t01", CubeListBuilder.create().texOffs(34, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.1F, 1.0F),
                PartPose.offsetAndRotation(-1.0F, -3.0F, -0.5F, 0.48F, 0.00F, 2.60F));
        PartDefinition backT02Data = backT01Data.addOrReplaceChild("back_t02", CubeListBuilder.create().texOffs(38, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.1F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.1F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition backT03Data = backT02Data.addOrReplaceChild("back_t03", CubeListBuilder.create().texOffs(42, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.1F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.1F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition backT11Data = bodyData.addOrReplaceChild("back_t11", CubeListBuilder.create().texOffs(46, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.1F, 1.0F),
                PartPose.offsetAndRotation(1.0F, -3.0F, 0.5F, 0.60F, 0.00F, -2.60F));
        PartDefinition backT12Data = backT11Data.addOrReplaceChild("back_t12", CubeListBuilder.create().texOffs(50, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.1F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.1F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition backT13Data = backT12Data.addOrReplaceChild("back_t13", CubeListBuilder.create().texOffs(54, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.1F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.1F, 0.0F, -0.30F, 0.00F, 0.00F));
        return LayerDefinition.create(modelData, 64, 64);
    }

    @Override
    public void setupAnim(InfectedBatEntity entity, float limbAngle, float limbDistance,
                          float age, float headYaw, float headPitch) {
        float attack = entity.getAggroAnim(age - entity.tickCount); // 0~1, 부드럽게 올라가고 내려감
        float strike = attack;
        float hurt = entity.hurtTime > 0 ? entity.hurtTime / 10.0F : 0.0F;
        float death = Math.min(1.0F, entity.deathTime / 20.0F);
        float swing = this.attackTime;
        float bank = entity.getBank(age - entity.tickCount);
        float bite = entity.getBiteAnim(age - entity.tickCount);
        float scream = entity.getScream(age - entity.tickCount);
        this.body.xRot = 0.12F+attack*0.12F+limbDistance*0.25F+bite*0.45F*(1.0F-scream)-Mth.cos(age*1.8F)*0.05F-scream*0.55F+scream*Mth.sin(age*3.1F)*0.06F;
        this.body.zRot = bank*0.6F;
        this.body.y = 17.0F-Mth.cos(age*1.8F)*0.8F;
        this.rWing.zRot = Mth.sin(age*1.8F)*(0.85F-bite*0.45F)*(1.0F-scream*0.7F)+scream*0.45F;
        this.lWing.zRot = -Mth.sin(age*1.8F)*(0.85F-bite*0.45F)*(1.0F-scream*0.7F)-scream*0.45F;
        this.rWingTip.zRot = Mth.sin(age*1.8F-0.9F)*0.55F*(0.85F-bite*0.45F)*(1.0F-scream*0.7F);
        this.lWingTip.zRot = -Mth.sin(age*1.8F-0.9F)*0.55F*(0.85F-bite*0.45F)*(1.0F-scream*0.7F);
        this.rWing.yRot = bite*0.75F*(1.0F-scream)+Math.max(0.0F,Mth.cos(age*1.8F))*0.12F-scream*0.3F;
        this.lWing.yRot = -bite*0.75F*(1.0F-scream)-Math.max(0.0F,Mth.cos(age*1.8F))*0.12F+scream*0.3F;
        this.rWingTip.yRot = bite*0.5F+Math.max(0.0F,Mth.cos(age*1.8F))*0.3F;
        this.lWingTip.yRot = -bite*0.5F-Math.max(0.0F,Mth.cos(age*1.8F))*0.3F;
        this.head.xRot = -0.1F-limbDistance*0.2F+headPitch*0.0175F*0.5F-bite*0.3F+(Mth.sin(age*0.73F)*Mth.sin(age*0.73F)*Mth.sin(age*0.73F)*Mth.sin(age*0.31F))*0.25F*(1.0F-scream)-scream*0.5F+scream*Mth.sin(age*4.3F)*0.08F;
        this.head.yRot = headYaw*0.0175F*0.6F+(Mth.sin(age*0.73F)*Mth.sin(age*0.73F)*Mth.sin(age*0.73F)*Mth.sin(age*0.31F))*0.7F;
        this.head.zRot = -bank*0.4F+(Mth.sin(age*0.73F)*Mth.sin(age*0.73F)*Mth.sin(age*0.73F)*Mth.sin(age*0.31F))*0.3F;
        this.jaw.xRot = 0.15F+attack*0.3F+bite*(0.9F+Mth.sin(age*1.3F)*0.2F)*(1.0F-scream)+hurt*0.6F+Math.abs(Mth.sin(age*0.23F))*0.12F+scream*(1.3F+Mth.sin(age*5.0F)*0.1F);
        this.mandR.yRot = 0.1F+bite*(0.8F+Mth.sin(age*1.3F)*0.15F)*(1.0F-scream)+Math.abs(Mth.sin(age*0.23F))*0.12F+scream*(1.1F+Mth.sin(age*5.0F)*0.1F);
        this.mandL.yRot = -0.1F-bite*(0.8F+Mth.sin(age*1.3F)*0.15F)*(1.0F-scream)-Math.abs(Mth.sin(age*0.23F))*0.12F-scream*(1.1F+Mth.sin(age*5.0F)*0.1F);
        this.earR.zRot = -0.45F-Math.abs(Mth.sin(age*0.4F))*0.12F*(1.0F-bite)+bite*0.35F;
        this.earL.zRot = 0.45F+Math.abs(Mth.sin(age*0.4F+1.0F))*0.12F*(1.0F-bite)-bite*0.35F;
        this.earR.xRot = 0.25F+bite*0.6F+scream*0.7F;
        this.earL.xRot = 0.25F+bite*0.6F+scream*0.7F;
        this.hump.xScale = 1.0F+Math.abs(Mth.sin(age*0.35F))*0.15F;
        this.hump.zScale = 1.0F+Math.abs(Mth.sin(age*0.35F+0.3F))*0.12F;
        this.tail0.xRot = 1.4F+Mth.sin(age*0.9F-0F*0.7F)*0.22F;
        this.tail0.yRot = Mth.sin(age*0.6F-0F*0.6F)*0.2F-bank*0.25F;
        this.tail1.xRot = 0.1F+Mth.sin(age*0.9F-1F*0.7F)*0.22F;
        this.tail1.yRot = Mth.sin(age*0.6F-1F*0.6F)*0.2F-bank*0.25F;
        this.tail2.xRot = 0.1F+Mth.sin(age*0.9F-2F*0.7F)*0.22F;
        this.tail2.yRot = Mth.sin(age*0.6F-2F*0.6F)*0.2F-bank*0.25F;
        this.tail3.xRot = 0.1F+Mth.sin(age*0.9F-3F*0.7F)*0.22F;
        this.tail3.yRot = Mth.sin(age*0.6F-3F*0.6F)*0.2F-bank*0.25F;
        this.tail4.xRot = 0.1F+Mth.sin(age*0.9F-4F*0.7F)*0.22F;
        this.tail4.yRot = Mth.sin(age*0.6F-4F*0.6F)*0.2F-bank*0.25F;
        this.rLeg.xRot = 0.9F+limbDistance*0.3F+Mth.sin(age*0.5F+0.0F)*0.12F-bite*0.9F;
        this.rClaw.xRot = -0.4F-bite*0.5F+Mth.sin(age*0.5F+0.0F-0.6F)*0.15F;
        this.lLeg.xRot = 0.9F+limbDistance*0.3F+Mth.sin(age*0.5F+1.4F)*0.12F-bite*0.9F;
        this.lClaw.xRot = -0.4F-bite*0.5F+Mth.sin(age*0.5F+1.4F-0.6F)*0.15F;
        { // back_t0: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] backT0Segs = {this.backT02, this.backT03};
            float tw = twitch(age, 0.00F) * 0.50F;
            for (int i = 0; i < backT0Segs.length; i++) {
                float f = (i + 1) / (float) backT0Segs.length;
                float wave = Mth.sin(age * 0.315F - i * 0.55F + 0.00F);
                float live = (-0.30F + (0.45F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.25F * f) * 1.000F;
                backT0Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                backT0Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.220F - i * 0.55F + 0.00F);
            }
            this.backT01.xRot = 0.48F + Mth.sin(age * 0.158F + 0.00F) * 0.1F + tw * 0.05F;
            this.backT01.zRot = 2.60F + Mth.cos(age * 0.126F + 0.00F) * 0.08F;
        }
        { // back_t1: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] backT1Segs = {this.backT12, this.backT13};
            float tw = twitch(age, 1.30F) * 0.50F;
            for (int i = 0; i < backT1Segs.length; i++) {
                float f = (i + 1) / (float) backT1Segs.length;
                float wave = Mth.sin(age * 0.315F - i * 0.55F + 1.30F);
                float live = (-0.30F + (0.45F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.25F * f) * 1.000F;
                backT1Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                backT1Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.220F - i * 0.55F + 1.30F);
            }
            this.backT11.xRot = 0.60F + Mth.sin(age * 0.158F + 1.30F) * 0.1F + tw * 0.05F;
            this.backT11.zRot = -2.60F + Mth.cos(age * 0.126F + 1.30F) * 0.08F;
        }
        { // tongue: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] tongueSegs = {this.tongue2, this.tongue3, this.tongue4, this.tongue5};
            float tw = twitch(age, 0.40F) * 0.50F;
            for (int i = 0; i < tongueSegs.length; i++) {
                float f = (i + 1) / (float) tongueSegs.length;
                float wave = Mth.sin(age * 0.405F - i * 0.55F + 0.40F);
                float live = (0.15F + (0.45F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.25F * f) * 1.000F;
                tongueSegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                tongueSegs[i].zRot = 0.16F * f * Mth.cos(age * 0.283F - i * 0.55F + 0.40F);
            }
            this.tongue1.xRot = -1.28F + Mth.sin(age * 0.203F + 0.40F) * 0.1F + tw * 0.05F;
            this.tongue1.zRot = 0.00F + Mth.cos(age * 0.162F + 0.40F) * 0.08F;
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
