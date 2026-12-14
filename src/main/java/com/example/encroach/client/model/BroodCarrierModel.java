package com.example.encroach.client.model;

import com.example.encroach.entity.infected.BroodCarrierEntity;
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
 * 운반충 모델 (텍스처 64x64).
 * Blockbench 에서 "Java Entity (Mojang mappings)"로 내보낸 코드의 createBodyLayer() 로
 * 교체할 수 있습니다. 부위 이름을 똑같이 맞추면 아래 애니메이션(setupAnim)도 그대로 작동합니다.
 */
public class BroodCarrierModel extends EntityModel<BroodCarrierEntity> {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart hookR;
    private final ModelPart hookL;
    private final ModelPart sac;
    private final ModelPart sting;
    private final ModelPart stingTip;
    private final ModelPart rWing1;
    private final ModelPart lWing1;
    private final ModelPart rWing2;
    private final ModelPart lWing2;
    private final ModelPart armT01;
    private final ModelPart armT02;
    private final ModelPart armT03;
    private final ModelPart armT04;
    private final ModelPart armT05;
    private final ModelPart armT11;
    private final ModelPart armT12;
    private final ModelPart armT13;
    private final ModelPart armT14;
    private final ModelPart armT15;
    private final ModelPart armT21;
    private final ModelPart armT22;
    private final ModelPart armT23;
    private final ModelPart armT24;
    private final ModelPart armT25;
    private final ModelPart armT31;
    private final ModelPart armT32;
    private final ModelPart armT33;
    private final ModelPart armT34;
    private final ModelPart armT35;

    public BroodCarrierModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.hookR = this.head.getChild("hook_r");
        this.hookL = this.head.getChild("hook_l");
        this.sac = this.body.getChild("sac");
        this.sting = this.body.getChild("sting");
        this.stingTip = this.sting.getChild("sting_tip");
        this.rWing1 = this.body.getChild("r_wing1");
        this.lWing1 = this.body.getChild("l_wing1");
        this.rWing2 = this.body.getChild("r_wing2");
        this.lWing2 = this.body.getChild("l_wing2");
        this.armT01 = this.body.getChild("arm_t01");
        this.armT02 = this.armT01.getChild("arm_t02");
        this.armT03 = this.armT02.getChild("arm_t03");
        this.armT04 = this.armT03.getChild("arm_t04");
        this.armT05 = this.armT04.getChild("arm_t05");
        this.armT11 = this.body.getChild("arm_t11");
        this.armT12 = this.armT11.getChild("arm_t12");
        this.armT13 = this.armT12.getChild("arm_t13");
        this.armT14 = this.armT13.getChild("arm_t14");
        this.armT15 = this.armT14.getChild("arm_t15");
        this.armT21 = this.body.getChild("arm_t21");
        this.armT22 = this.armT21.getChild("arm_t22");
        this.armT23 = this.armT22.getChild("arm_t23");
        this.armT24 = this.armT23.getChild("arm_t24");
        this.armT25 = this.armT24.getChild("arm_t25");
        this.armT31 = this.body.getChild("arm_t31");
        this.armT32 = this.armT31.getChild("arm_t32");
        this.armT33 = this.armT32.getChild("arm_t33");
        this.armT34 = this.armT33.getChild("arm_t34");
        this.armT35 = this.armT34.getChild("arm_t35");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition r = modelData.getRoot();
        PartDefinition bodyData = r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(28, 0).addBox(-3.0F, -2.5F, -4.0F, 6.0F, 5.0F, 8.0F).texOffs(8, 32).addBox(-3.5F, -3.5F, -3.0F, 7.0F, 1.0F, 3.0F).texOffs(28, 32).addBox(-3.5F, -3.5F, 0.5F, 7.0F, 1.0F, 3.0F).texOffs(38, 14).addBox(-1.0F, -4.5F, -2.0F, 2.0F, 1.0F, 5.0F).texOffs(18, 14).addBox(-4.0F, -2.0F, -2.0F, 1.0F, 3.0F, 4.0F).texOffs(28, 14).addBox(3.0F, -2.0F, -2.0F, 1.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition headData = bodyData.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 14).addBox(-2.5F, -2.0F, -4.0F, 5.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -0.5F, -4.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition hookRData = headData.addOrReplaceChild("hook_r", CubeListBuilder.create().texOffs(48, 32).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(-1.5F, 1.5F, -4.0F, 0.20F, 0.35F, 0.00F));
        PartDefinition hookLData = headData.addOrReplaceChild("hook_l", CubeListBuilder.create().texOffs(56, 32).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(1.5F, 1.5F, -4.0F, 0.20F, -0.35F, 0.00F));
        PartDefinition sacData = bodyData.addOrReplaceChild("sac", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 7.0F, 7.0F).texOffs(0, 36).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition stingData = bodyData.addOrReplaceChild("sting", CubeListBuilder.create().texOffs(52, 14).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 4.0F, -0.20F, 0.00F, 0.00F));
        PartDefinition stingTipData = stingData.addOrReplaceChild("sting_tip", CubeListBuilder.create().texOffs(8, 36).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 4.0F, 0.35F, 0.00F, 0.00F));
        PartDefinition rWing1Data = bodyData.addOrReplaceChild("r_wing1", CubeListBuilder.create().texOffs(32, 44).addBox(-14.0F, -0.5F, 0.0F, 14.0F, 1.0F, 1.0F).texOffs(0, 22).addBox(-14.0F, 0.0F, 0.0F, 14.0F, 0.0F, 5.0F),
                PartPose.offsetAndRotation(-2.5F, -3.0F, -2.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition lWing1Data = bodyData.addOrReplaceChild("l_wing1", CubeListBuilder.create().texOffs(0, 47).addBox(0.0F, -0.5F, 0.0F, 14.0F, 1.0F, 1.0F).texOffs(0, 27).addBox(0.0F, 0.0F, 0.0F, 14.0F, 0.0F, 5.0F),
                PartPose.offsetAndRotation(2.5F, -3.0F, -2.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition rWing2Data = bodyData.addOrReplaceChild("r_wing2", CubeListBuilder.create().texOffs(30, 47).addBox(-11.0F, -0.5F, 0.0F, 11.0F, 1.0F, 1.0F).texOffs(16, 36).addBox(-11.0F, 0.0F, 0.0F, 11.0F, 0.0F, 4.0F),
                PartPose.offsetAndRotation(-2.5F, -3.0F, 1.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition lWing2Data = bodyData.addOrReplaceChild("l_wing2", CubeListBuilder.create().texOffs(0, 49).addBox(0.0F, -0.5F, 0.0F, 11.0F, 1.0F, 1.0F).texOffs(0, 40).addBox(0.0F, 0.0F, 0.0F, 11.0F, 0.0F, 4.0F),
                PartPose.offsetAndRotation(2.5F, -3.0F, 1.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition armT01Data = bodyData.addOrReplaceChild("arm_t01", CubeListBuilder.create().texOffs(38, 27).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(-2.5F, 1.5F, -2.5F, -0.30F, 0.00F, -0.45F));
        PartDefinition armT02Data = armT01Data.addOrReplaceChild("arm_t02", CubeListBuilder.create().texOffs(30, 40).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.22F, 0.00F, 0.00F));
        PartDefinition armT03Data = armT02Data.addOrReplaceChild("arm_t03", CubeListBuilder.create().texOffs(34, 40).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.22F, 0.00F, 0.00F));
        PartDefinition armT04Data = armT03Data.addOrReplaceChild("arm_t04", CubeListBuilder.create().texOffs(38, 40).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.22F, 0.00F, 0.00F));
        PartDefinition armT05Data = armT04Data.addOrReplaceChild("arm_t05", CubeListBuilder.create().texOffs(42, 40).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.22F, 0.00F, 0.00F));
        PartDefinition armT11Data = bodyData.addOrReplaceChild("arm_t11", CubeListBuilder.create().texOffs(46, 27).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(2.5F, 1.5F, -2.5F, -0.30F, 0.00F, 0.45F));
        PartDefinition armT12Data = armT11Data.addOrReplaceChild("arm_t12", CubeListBuilder.create().texOffs(46, 40).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.22F, 0.00F, 0.00F));
        PartDefinition armT13Data = armT12Data.addOrReplaceChild("arm_t13", CubeListBuilder.create().texOffs(50, 40).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.22F, 0.00F, 0.00F));
        PartDefinition armT14Data = armT13Data.addOrReplaceChild("arm_t14", CubeListBuilder.create().texOffs(54, 40).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.22F, 0.00F, 0.00F));
        PartDefinition armT15Data = armT14Data.addOrReplaceChild("arm_t15", CubeListBuilder.create().texOffs(58, 40).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.22F, 0.00F, 0.00F));
        PartDefinition armT21Data = bodyData.addOrReplaceChild("arm_t21", CubeListBuilder.create().texOffs(54, 27).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(-2.5F, 1.5F, 3.0F, 0.35F, 0.00F, -0.45F));
        PartDefinition armT22Data = armT21Data.addOrReplaceChild("arm_t22", CubeListBuilder.create().texOffs(0, 44).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.22F, 0.00F, 0.00F));
        PartDefinition armT23Data = armT22Data.addOrReplaceChild("arm_t23", CubeListBuilder.create().texOffs(4, 44).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.22F, 0.00F, 0.00F));
        PartDefinition armT24Data = armT23Data.addOrReplaceChild("arm_t24", CubeListBuilder.create().texOffs(8, 44).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.22F, 0.00F, 0.00F));
        PartDefinition armT25Data = armT24Data.addOrReplaceChild("arm_t25", CubeListBuilder.create().texOffs(12, 44).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.22F, 0.00F, 0.00F));
        PartDefinition armT31Data = bodyData.addOrReplaceChild("arm_t31", CubeListBuilder.create().texOffs(0, 32).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(2.5F, 1.5F, 3.0F, 0.35F, 0.00F, 0.45F));
        PartDefinition armT32Data = armT31Data.addOrReplaceChild("arm_t32", CubeListBuilder.create().texOffs(16, 44).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.22F, 0.00F, 0.00F));
        PartDefinition armT33Data = armT32Data.addOrReplaceChild("arm_t33", CubeListBuilder.create().texOffs(20, 44).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.22F, 0.00F, 0.00F));
        PartDefinition armT34Data = armT33Data.addOrReplaceChild("arm_t34", CubeListBuilder.create().texOffs(24, 44).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.22F, 0.00F, 0.00F));
        PartDefinition armT35Data = armT34Data.addOrReplaceChild("arm_t35", CubeListBuilder.create().texOffs(28, 44).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.22F, 0.00F, 0.00F));
        return LayerDefinition.create(modelData, 64, 64);
    }

    @Override
    public void setupAnim(BroodCarrierEntity entity, float limbAngle, float limbDistance,
                          float age, float headYaw, float headPitch) {
        float attack = entity.getAggroAnim(age - entity.tickCount); // 0~1, 부드럽게 올라가고 내려감
        float strike = attack;
        float hurt = entity.hurtTime > 0 ? entity.hurtTime / 10.0F : 0.0F;
        float death = Math.min(1.0F, entity.deathTime / 20.0F);
        float swing = this.attackTime;
        float carry = entity.getCarryAnim(age - entity.tickCount);
        float drop = entity.getDropAnim(age - entity.tickCount);
        this.body.y = 12.0F+Mth.sin(age*0.16F)*0.9F;
        this.body.xRot = 0.05F+Mth.sin(age*0.16F-1.0F)*0.05F+attack*0.12F;
        this.rWing1.zRot = Mth.sin(age*2.1F)*0.55F+0.1F;
        this.lWing1.zRot = -Mth.sin(age*2.1F)*0.55F-0.1F;
        this.rWing2.zRot = Mth.sin(age*2.1F-1.4F)*0.5F+0.05F;
        this.lWing2.zRot = -Mth.sin(age*2.1F-1.4F)*0.5F-0.05F;
        this.rWing1.yRot = 0.12F;
        this.lWing1.yRot = -0.12F;
        this.rWing2.yRot = -0.2F;
        this.lWing2.yRot = 0.2F;
        this.sac.xScale = (0.55F+carry*0.15F)*(1.0F+Mth.sin(age*0.4F)*0.04F)+drop*0.12F;
        this.sac.zScale = (0.55F+carry*0.15F)*(1.0F+Mth.sin(age*0.4F)*0.04F)+drop*0.12F;
        this.sac.yScale = (0.55F+carry*0.15F)*(1.0F-Mth.sin(age*0.4F)*0.03F)-drop*0.25F;
        this.sac.xRot = Mth.sin(age*0.12F)*0.08F;
        this.head.xRot = headPitch*0.0175F*0.5F+attack*0.2F;
        this.head.yRot = headYaw*0.0175F*0.6F;
        this.hookR.yRot = 0.35F+Math.abs(Mth.sin(age*0.5F))*0.3F*(0.3F+attack);
        this.hookL.yRot = -0.35F-Math.abs(Mth.sin(age*0.5F))*0.3F*(0.3F+attack);
        this.sting.xRot = -0.2F+Mth.sin(age*0.16F-2.0F)*0.12F+drop*0.5F;
        { // arm_t0: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] armT0Segs = {this.armT02, this.armT03, this.armT04, this.armT05};
            float tw = twitch(age, 0.00F) * 0.50F;
            for (int i = 0; i < armT0Segs.length; i++) {
                float f = (i + 1) / (float) armT0Segs.length;
                float wave = Mth.sin(age * 0.158F - i * 0.55F + 0.00F);
                float live = (-0.22F + (0.12F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.25F * f) * 1.000F;
                armT0Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                armT0Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.110F - i * 0.55F + 0.00F);
            }
            this.armT01.xRot = -0.30F + Mth.sin(age * 0.079F + 0.00F) * 0.1F + tw * 0.05F;
            this.armT01.zRot = -0.45F + Mth.cos(age * 0.063F + 0.00F) * 0.08F;
        }
        { // arm_t1: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] armT1Segs = {this.armT12, this.armT13, this.armT14, this.armT15};
            float tw = twitch(age, 1.40F) * 0.50F;
            for (int i = 0; i < armT1Segs.length; i++) {
                float f = (i + 1) / (float) armT1Segs.length;
                float wave = Mth.sin(age * 0.158F - i * 0.55F + 1.40F);
                float live = (-0.22F + (0.12F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.25F * f) * 1.000F;
                armT1Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                armT1Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.110F - i * 0.55F + 1.40F);
            }
            this.armT11.xRot = -0.30F + Mth.sin(age * 0.079F + 1.40F) * 0.1F + tw * 0.05F;
            this.armT11.zRot = 0.45F + Mth.cos(age * 0.063F + 1.40F) * 0.08F;
        }
        { // arm_t2: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] armT2Segs = {this.armT22, this.armT23, this.armT24, this.armT25};
            float tw = twitch(age, 2.80F) * 0.50F;
            for (int i = 0; i < armT2Segs.length; i++) {
                float f = (i + 1) / (float) armT2Segs.length;
                float wave = Mth.sin(age * 0.158F - i * 0.55F + 2.80F);
                float live = (-0.22F + (0.12F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.25F * f) * 1.000F;
                armT2Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                armT2Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.110F - i * 0.55F + 2.80F);
            }
            this.armT21.xRot = 0.35F + Mth.sin(age * 0.079F + 2.80F) * 0.1F + tw * 0.05F;
            this.armT21.zRot = -0.45F + Mth.cos(age * 0.063F + 2.80F) * 0.08F;
        }
        { // arm_t3: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] armT3Segs = {this.armT32, this.armT33, this.armT34, this.armT35};
            float tw = twitch(age, 4.20F) * 0.50F;
            for (int i = 0; i < armT3Segs.length; i++) {
                float f = (i + 1) / (float) armT3Segs.length;
                float wave = Mth.sin(age * 0.158F - i * 0.55F + 4.20F);
                float live = (-0.22F + (0.12F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.25F * f) * 1.000F;
                armT3Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                armT3Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.110F - i * 0.55F + 4.20F);
            }
            this.armT31.xRot = 0.35F + Mth.sin(age * 0.079F + 4.20F) * 0.1F + tw * 0.05F;
            this.armT31.zRot = 0.45F + Mth.cos(age * 0.063F + 4.20F) * 0.08F;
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
