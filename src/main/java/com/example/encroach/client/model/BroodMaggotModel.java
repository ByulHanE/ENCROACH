package com.example.encroach.client.model;

import com.example.encroach.entity.infected.BroodMaggotEntity;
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
 * 알구더기 모델 (텍스처 64x32).
 * Blockbench 에서 "Java Entity (Mojang mappings)"로 내보낸 코드의 createBodyLayer() 로
 * 교체할 수 있습니다. 부위 이름을 똑같이 맞추면 아래 애니메이션(setupAnim)도 그대로 작동합니다.
 */
public class BroodMaggotModel extends EntityModel<BroodMaggotEntity> {
    private final ModelPart root;
    private final ModelPart seg0;
    private final ModelPart seg1;
    private final ModelPart seg2;
    private final ModelPart seg3;
    private final ModelPart seg4;
    private final ModelPart seg5;
    private final ModelPart seg6;
    private final ModelPart seg7;
    private final ModelPart hookR;
    private final ModelPart hookL;
    private final ModelPart mouthT01;
    private final ModelPart mouthT02;
    private final ModelPart mouthT03;
    private final ModelPart mouthT04;
    private final ModelPart mouthT11;
    private final ModelPart mouthT12;
    private final ModelPart mouthT13;
    private final ModelPart mouthT14;
    private final ModelPart mouthT21;
    private final ModelPart mouthT22;
    private final ModelPart mouthT23;
    private final ModelPart mouthT24;
    private final ModelPart mouthT31;
    private final ModelPart mouthT32;
    private final ModelPart mouthT33;
    private final ModelPart mouthT34;

    public BroodMaggotModel(ModelPart root) {
        this.root = root;
        this.seg0 = root.getChild("seg0");
        this.seg1 = this.seg0.getChild("seg1");
        this.seg2 = this.seg1.getChild("seg2");
        this.seg3 = this.seg2.getChild("seg3");
        this.seg4 = this.seg3.getChild("seg4");
        this.seg5 = this.seg4.getChild("seg5");
        this.seg6 = this.seg5.getChild("seg6");
        this.seg7 = this.seg6.getChild("seg7");
        this.hookR = this.seg0.getChild("hook_r");
        this.hookL = this.seg0.getChild("hook_l");
        this.mouthT01 = this.seg0.getChild("mouth_t01");
        this.mouthT02 = this.mouthT01.getChild("mouth_t02");
        this.mouthT03 = this.mouthT02.getChild("mouth_t03");
        this.mouthT04 = this.mouthT03.getChild("mouth_t04");
        this.mouthT11 = this.seg0.getChild("mouth_t11");
        this.mouthT12 = this.mouthT11.getChild("mouth_t12");
        this.mouthT13 = this.mouthT12.getChild("mouth_t13");
        this.mouthT14 = this.mouthT13.getChild("mouth_t14");
        this.mouthT21 = this.seg0.getChild("mouth_t21");
        this.mouthT22 = this.mouthT21.getChild("mouth_t22");
        this.mouthT23 = this.mouthT22.getChild("mouth_t23");
        this.mouthT24 = this.mouthT23.getChild("mouth_t24");
        this.mouthT31 = this.seg0.getChild("mouth_t31");
        this.mouthT32 = this.mouthT31.getChild("mouth_t32");
        this.mouthT33 = this.mouthT32.getChild("mouth_t33");
        this.mouthT34 = this.mouthT33.getChild("mouth_t34");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition r = modelData.getRoot();
        PartDefinition seg0Data = r.addOrReplaceChild("seg0", CubeListBuilder.create().texOffs(18, 9).addBox(-2.0F, -4.0F, 0.0F, 4.0F, 4.0F, 3.3F),
                PartPose.offsetAndRotation(0.0F, 24.0F, -10.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition seg1Data = seg0Data.addOrReplaceChild("seg1", CubeListBuilder.create().texOffs(32, 9).addBox(-2.5F, -4.0F, 0.0F, 5.0F, 4.0F, 3.3F).texOffs(24, 22).addBox(-1.5F, -5.0F, 1.0F, 1.0F, 1.0F, 1.0F).texOffs(28, 22).addBox(0.5F, -5.0F, 1.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition seg2Data = seg1Data.addOrReplaceChild("seg2", CubeListBuilder.create().texOffs(40, 0).addBox(-3.0F, -5.0F, 0.0F, 6.0F, 5.0F, 3.3F).texOffs(32, 22).addBox(-3.6F, -3.5F, 0.8F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition seg3Data = seg2Data.addOrReplaceChild("seg3", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -6.0F, 0.0F, 7.0F, 6.0F, 3.3F).texOffs(36, 22).addBox(-2.5F, -7.0F, 1.0F, 1.0F, 1.0F, 1.0F).texOffs(40, 22).addBox(1.5F, -7.0F, 1.0F, 1.0F, 1.0F, 1.0F).texOffs(44, 22).addBox(3.1F, -3.5F, 1.2F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition seg4Data = seg3Data.addOrReplaceChild("seg4", CubeListBuilder.create().texOffs(20, 0).addBox(-3.5F, -6.0F, 0.0F, 7.0F, 6.0F, 3.3F).texOffs(48, 22).addBox(-4.1F, -4.5F, 0.8F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition seg5Data = seg4Data.addOrReplaceChild("seg5", CubeListBuilder.create().texOffs(0, 9).addBox(-3.0F, -5.0F, 0.0F, 6.0F, 5.0F, 3.3F).texOffs(52, 22).addBox(-2.0F, -6.0F, 1.0F, 1.0F, 1.0F, 1.0F).texOffs(56, 22).addBox(1.0F, -6.0F, 1.0F, 1.0F, 1.0F, 1.0F).texOffs(60, 22).addBox(2.6F, -3.5F, 0.8F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition seg6Data = seg5Data.addOrReplaceChild("seg6", CubeListBuilder.create().texOffs(48, 9).addBox(-2.5F, -4.0F, 0.0F, 5.0F, 4.0F, 3.3F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition seg7Data = seg6Data.addOrReplaceChild("seg7", CubeListBuilder.create().texOffs(0, 17).addBox(-1.5F, -3.0F, 0.0F, 3.0F, 3.0F, 2.3F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition hookRData = seg0Data.addOrReplaceChild("hook_r", CubeListBuilder.create().texOffs(12, 22).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(-1.0F, -1.5F, 0.0F, 0.40F, 0.30F, 0.00F));
        PartDefinition hookLData = seg0Data.addOrReplaceChild("hook_l", CubeListBuilder.create().texOffs(18, 22).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(1.0F, -1.5F, 0.0F, 0.40F, -0.30F, 0.00F));
        PartDefinition mouthT01Data = seg0Data.addOrReplaceChild("mouth_t01", CubeListBuilder.create().texOffs(10, 17).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.2F, 1.0F),
                PartPose.offsetAndRotation(1.3F, -1.2F, 0.0F, -1.70F, 0.00F, -0.97F));
        PartDefinition mouthT02Data = mouthT01Data.addOrReplaceChild("mouth_t02", CubeListBuilder.create().texOffs(14, 17).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.2F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.2F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition mouthT03Data = mouthT02Data.addOrReplaceChild("mouth_t03", CubeListBuilder.create().texOffs(18, 17).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.2F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.2F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition mouthT04Data = mouthT03Data.addOrReplaceChild("mouth_t04", CubeListBuilder.create().texOffs(22, 17).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.2F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.2F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition mouthT11Data = seg0Data.addOrReplaceChild("mouth_t11", CubeListBuilder.create().texOffs(26, 17).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.2F, 1.0F),
                PartPose.offsetAndRotation(-1.3F, -1.2F, 0.0F, -1.70F, 0.00F, 0.93F));
        PartDefinition mouthT12Data = mouthT11Data.addOrReplaceChild("mouth_t12", CubeListBuilder.create().texOffs(30, 17).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.2F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.2F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition mouthT13Data = mouthT12Data.addOrReplaceChild("mouth_t13", CubeListBuilder.create().texOffs(34, 17).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.2F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.2F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition mouthT14Data = mouthT13Data.addOrReplaceChild("mouth_t14", CubeListBuilder.create().texOffs(38, 17).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.2F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.2F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition mouthT21Data = seg0Data.addOrReplaceChild("mouth_t21", CubeListBuilder.create().texOffs(42, 17).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.2F, 1.0F),
                PartPose.offsetAndRotation(-1.2F, -3.0F, 0.0F, -1.70F, 0.00F, 2.33F));
        PartDefinition mouthT22Data = mouthT21Data.addOrReplaceChild("mouth_t22", CubeListBuilder.create().texOffs(46, 17).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.2F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.2F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition mouthT23Data = mouthT22Data.addOrReplaceChild("mouth_t23", CubeListBuilder.create().texOffs(50, 17).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.2F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.2F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition mouthT24Data = mouthT23Data.addOrReplaceChild("mouth_t24", CubeListBuilder.create().texOffs(54, 17).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.2F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.2F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition mouthT31Data = seg0Data.addOrReplaceChild("mouth_t31", CubeListBuilder.create().texOffs(58, 17).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.2F, 1.0F),
                PartPose.offsetAndRotation(1.1F, -3.0F, 0.0F, -1.70F, 0.00F, 3.93F));
        PartDefinition mouthT32Data = mouthT31Data.addOrReplaceChild("mouth_t32", CubeListBuilder.create().texOffs(0, 22).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.2F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.2F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition mouthT33Data = mouthT32Data.addOrReplaceChild("mouth_t33", CubeListBuilder.create().texOffs(4, 22).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.2F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.2F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition mouthT34Data = mouthT33Data.addOrReplaceChild("mouth_t34", CubeListBuilder.create().texOffs(8, 22).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.2F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.2F, 0.0F, -0.25F, 0.00F, 0.00F));
        return LayerDefinition.create(modelData, 64, 32);
    }

    @Override
    public void setupAnim(BroodMaggotEntity entity, float limbAngle, float limbDistance,
                          float age, float headYaw, float headPitch) {
        float attack = entity.getAggroAnim(age - entity.tickCount); // 0~1, 부드럽게 올라가고 내려감
        float strike = attack;
        float hurt = entity.hurtTime > 0 ? entity.hurtTime / 10.0F : 0.0F;
        float death = Math.min(1.0F, entity.deathTime / 20.0F);
        float swing = this.attackTime;
        this.seg0.yRot = (Mth.sin(age*0.22F+limbAngle*0.6662F*1.4F-0F*0.8F)*(0.10F+0.18F*limbDistance)+attack*Mth.sin(age*0.9F-0F)*0.06F)*0.6F+headYaw*0.0175F*0.6F;
        this.seg0.xRot = -attack*0.3F-Mth.sin(age*0.5F)*0.04F*attack+headPitch*0.0175F*0.4F+hurt*0.25F;
        this.seg0.xScale = (1.0F+Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-0F*0.9F)*0.07F*(0.4F+limbDistance));
        this.seg0.yScale = (1.0F-Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-0F*0.9F)*0.05F*(0.4F+limbDistance));
        this.seg1.yRot = (Mth.sin(age*0.22F+limbAngle*0.6662F*1.4F-1F*0.8F)*(0.10F+0.18F*limbDistance)+attack*Mth.sin(age*0.9F-1F)*0.06F)-(Mth.sin(age*0.22F+limbAngle*0.6662F*1.4F-0F*0.8F)*(0.10F+0.18F*limbDistance)+attack*Mth.sin(age*0.9F-0F)*0.06F)-((Mth.sin(age*0.22F+limbAngle*0.6662F*1.4F-0F*0.8F)*(0.10F+0.18F*limbDistance)+attack*Mth.sin(age*0.9F-0F)*0.06F)*0.6F-(Mth.sin(age*0.22F+limbAngle*0.6662F*1.4F-0F*0.8F)*(0.10F+0.18F*limbDistance)+attack*Mth.sin(age*0.9F-0F)*0.06F));
        this.seg1.xRot = (Mth.sin(limbAngle*0.6662F*2.0F-1F*1.1F)*0.08F*limbDistance)-(Mth.sin(limbAngle*0.6662F*2.0F-0F*1.1F)*0.08F*limbDistance)+attack*0.15F;
        this.seg1.xScale = (1.0F+Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-1F*0.9F)*0.07F*(0.4F+limbDistance))/(1.0F+Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-0F*0.9F)*0.07F*(0.4F+limbDistance));
        this.seg1.yScale = (1.0F-Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-1F*0.9F)*0.05F*(0.4F+limbDistance))/(1.0F-Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-0F*0.9F)*0.05F*(0.4F+limbDistance));
        this.seg2.yRot = (Mth.sin(age*0.22F+limbAngle*0.6662F*1.4F-2F*0.8F)*(0.10F+0.18F*limbDistance)+attack*Mth.sin(age*0.9F-2F)*0.06F)-(Mth.sin(age*0.22F+limbAngle*0.6662F*1.4F-1F*0.8F)*(0.10F+0.18F*limbDistance)+attack*Mth.sin(age*0.9F-1F)*0.06F);
        this.seg2.xRot = (Mth.sin(limbAngle*0.6662F*2.0F-2F*1.1F)*0.08F*limbDistance)-(Mth.sin(limbAngle*0.6662F*2.0F-1F*1.1F)*0.08F*limbDistance);
        this.seg2.xScale = (1.0F+Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-2F*0.9F)*0.07F*(0.4F+limbDistance))/(1.0F+Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-1F*0.9F)*0.07F*(0.4F+limbDistance));
        this.seg2.yScale = (1.0F-Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-2F*0.9F)*0.05F*(0.4F+limbDistance))/(1.0F-Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-1F*0.9F)*0.05F*(0.4F+limbDistance));
        this.seg3.yRot = (Mth.sin(age*0.22F+limbAngle*0.6662F*1.4F-3F*0.8F)*(0.10F+0.18F*limbDistance)+attack*Mth.sin(age*0.9F-3F)*0.06F)-(Mth.sin(age*0.22F+limbAngle*0.6662F*1.4F-2F*0.8F)*(0.10F+0.18F*limbDistance)+attack*Mth.sin(age*0.9F-2F)*0.06F);
        this.seg3.xRot = (Mth.sin(limbAngle*0.6662F*2.0F-3F*1.1F)*0.08F*limbDistance)-(Mth.sin(limbAngle*0.6662F*2.0F-2F*1.1F)*0.08F*limbDistance);
        this.seg3.xScale = (1.0F+Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-3F*0.9F)*0.07F*(0.4F+limbDistance))/(1.0F+Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-2F*0.9F)*0.07F*(0.4F+limbDistance));
        this.seg3.yScale = (1.0F-Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-3F*0.9F)*0.05F*(0.4F+limbDistance))/(1.0F-Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-2F*0.9F)*0.05F*(0.4F+limbDistance));
        this.seg4.yRot = (Mth.sin(age*0.22F+limbAngle*0.6662F*1.4F-4F*0.8F)*(0.10F+0.18F*limbDistance)+attack*Mth.sin(age*0.9F-4F)*0.06F)-(Mth.sin(age*0.22F+limbAngle*0.6662F*1.4F-3F*0.8F)*(0.10F+0.18F*limbDistance)+attack*Mth.sin(age*0.9F-3F)*0.06F);
        this.seg4.xRot = (Mth.sin(limbAngle*0.6662F*2.0F-4F*1.1F)*0.08F*limbDistance)-(Mth.sin(limbAngle*0.6662F*2.0F-3F*1.1F)*0.08F*limbDistance);
        this.seg4.xScale = (1.0F+Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-4F*0.9F)*0.07F*(0.4F+limbDistance))/(1.0F+Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-3F*0.9F)*0.07F*(0.4F+limbDistance));
        this.seg4.yScale = (1.0F-Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-4F*0.9F)*0.05F*(0.4F+limbDistance))/(1.0F-Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-3F*0.9F)*0.05F*(0.4F+limbDistance));
        this.seg5.yRot = (Mth.sin(age*0.22F+limbAngle*0.6662F*1.4F-5F*0.8F)*(0.10F+0.18F*limbDistance)+attack*Mth.sin(age*0.9F-5F)*0.06F)-(Mth.sin(age*0.22F+limbAngle*0.6662F*1.4F-4F*0.8F)*(0.10F+0.18F*limbDistance)+attack*Mth.sin(age*0.9F-4F)*0.06F);
        this.seg5.xRot = (Mth.sin(limbAngle*0.6662F*2.0F-5F*1.1F)*0.08F*limbDistance)-(Mth.sin(limbAngle*0.6662F*2.0F-4F*1.1F)*0.08F*limbDistance);
        this.seg5.xScale = (1.0F+Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-5F*0.9F)*0.07F*(0.4F+limbDistance))/(1.0F+Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-4F*0.9F)*0.07F*(0.4F+limbDistance));
        this.seg5.yScale = (1.0F-Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-5F*0.9F)*0.05F*(0.4F+limbDistance))/(1.0F-Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-4F*0.9F)*0.05F*(0.4F+limbDistance));
        this.seg6.yRot = (Mth.sin(age*0.22F+limbAngle*0.6662F*1.4F-6F*0.8F)*(0.10F+0.18F*limbDistance)+attack*Mth.sin(age*0.9F-6F)*0.06F)-(Mth.sin(age*0.22F+limbAngle*0.6662F*1.4F-5F*0.8F)*(0.10F+0.18F*limbDistance)+attack*Mth.sin(age*0.9F-5F)*0.06F);
        this.seg6.xRot = (Mth.sin(limbAngle*0.6662F*2.0F-6F*1.1F)*0.08F*limbDistance)-(Mth.sin(limbAngle*0.6662F*2.0F-5F*1.1F)*0.08F*limbDistance);
        this.seg6.xScale = (1.0F+Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-6F*0.9F)*0.07F*(0.4F+limbDistance))/(1.0F+Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-5F*0.9F)*0.07F*(0.4F+limbDistance));
        this.seg6.yScale = (1.0F-Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-6F*0.9F)*0.05F*(0.4F+limbDistance))/(1.0F-Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-5F*0.9F)*0.05F*(0.4F+limbDistance));
        this.seg7.yRot = (Mth.sin(age*0.22F+limbAngle*0.6662F*1.4F-7F*0.8F)*(0.10F+0.18F*limbDistance)+attack*Mth.sin(age*0.9F-7F)*0.06F)-(Mth.sin(age*0.22F+limbAngle*0.6662F*1.4F-6F*0.8F)*(0.10F+0.18F*limbDistance)+attack*Mth.sin(age*0.9F-6F)*0.06F);
        this.seg7.xRot = (Mth.sin(limbAngle*0.6662F*2.0F-7F*1.1F)*0.08F*limbDistance)-(Mth.sin(limbAngle*0.6662F*2.0F-6F*1.1F)*0.08F*limbDistance);
        this.seg7.xScale = (1.0F+Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-7F*0.9F)*0.07F*(0.4F+limbDistance))/(1.0F+Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-6F*0.9F)*0.07F*(0.4F+limbDistance));
        this.seg7.yScale = (1.0F-Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-7F*0.9F)*0.05F*(0.4F+limbDistance))/(1.0F-Mth.sin(age*0.35F+limbAngle*0.6662F*2.0F-6F*0.9F)*0.05F*(0.4F+limbDistance));
        this.hookR.yRot = 0.3F+0.35F*Math.abs(Mth.sin(age*0.6F))*(0.3F+attack)+swing*0.6F;
        this.hookL.yRot = -0.3F-0.35F*Math.abs(Mth.sin(age*0.6F))*(0.3F+attack)-swing*0.6F;
        { // mouth_t0: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] mouthT0Segs = {this.mouthT02, this.mouthT03, this.mouthT04};
            float tw = twitch(age, 0.00F) * 0.50F;
            for (int i = 0; i < mouthT0Segs.length; i++) {
                float f = (i + 1) / (float) mouthT0Segs.length;
                float wave = Mth.sin(age * 0.270F - i * 0.55F + 0.00F);
                float live = (-0.25F + (0.45F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.25F * f) * 1.000F;
                mouthT0Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                mouthT0Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.189F - i * 0.55F + 0.00F);
            }
            this.mouthT01.xRot = -1.70F + Mth.sin(age * 0.135F + 0.00F) * 0.1F + tw * 0.05F;
            this.mouthT01.zRot = -0.97F + Mth.cos(age * 0.108F + 0.00F) * 0.08F;
        }
        { // mouth_t1: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] mouthT1Segs = {this.mouthT12, this.mouthT13, this.mouthT14};
            float tw = twitch(age, 1.30F) * 0.50F;
            for (int i = 0; i < mouthT1Segs.length; i++) {
                float f = (i + 1) / (float) mouthT1Segs.length;
                float wave = Mth.sin(age * 0.270F - i * 0.55F + 1.30F);
                float live = (-0.25F + (0.45F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.25F * f) * 1.000F;
                mouthT1Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                mouthT1Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.189F - i * 0.55F + 1.30F);
            }
            this.mouthT11.xRot = -1.70F + Mth.sin(age * 0.135F + 1.30F) * 0.1F + tw * 0.05F;
            this.mouthT11.zRot = 0.93F + Mth.cos(age * 0.108F + 1.30F) * 0.08F;
        }
        { // mouth_t2: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] mouthT2Segs = {this.mouthT22, this.mouthT23, this.mouthT24};
            float tw = twitch(age, 2.60F) * 0.50F;
            for (int i = 0; i < mouthT2Segs.length; i++) {
                float f = (i + 1) / (float) mouthT2Segs.length;
                float wave = Mth.sin(age * 0.270F - i * 0.55F + 2.60F);
                float live = (-0.25F + (0.45F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.25F * f) * 1.000F;
                mouthT2Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                mouthT2Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.189F - i * 0.55F + 2.60F);
            }
            this.mouthT21.xRot = -1.70F + Mth.sin(age * 0.135F + 2.60F) * 0.1F + tw * 0.05F;
            this.mouthT21.zRot = 2.33F + Mth.cos(age * 0.108F + 2.60F) * 0.08F;
        }
        { // mouth_t3: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] mouthT3Segs = {this.mouthT32, this.mouthT33, this.mouthT34};
            float tw = twitch(age, 3.90F) * 0.50F;
            for (int i = 0; i < mouthT3Segs.length; i++) {
                float f = (i + 1) / (float) mouthT3Segs.length;
                float wave = Mth.sin(age * 0.270F - i * 0.55F + 3.90F);
                float live = (-0.25F + (0.45F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.25F * f) * 1.000F;
                mouthT3Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                mouthT3Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.189F - i * 0.55F + 3.90F);
            }
            this.mouthT31.xRot = -1.70F + Mth.sin(age * 0.135F + 3.90F) * 0.1F + tw * 0.05F;
            this.mouthT31.zRot = 3.93F + Mth.cos(age * 0.108F + 3.90F) * 0.08F;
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
