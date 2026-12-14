package com.example.encroach.client.model;

import com.example.encroach.entity.infected.InfectedPhantomEntity;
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
 * 감염 팬텀 모델 (텍스처 64x128).
 * Blockbench 에서 "Java Entity (Mojang mappings)"로 내보낸 코드의 createBodyLayer() 로
 * 교체할 수 있습니다. 부위 이름을 똑같이 맞추면 아래 애니메이션(setupAnim)도 그대로 작동합니다.
 */
public class InfectedPhantomModel extends EntityModel<InfectedPhantomEntity> {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart tongue1;
    private final ModelPart tongue2;
    private final ModelPart tongue3;
    private final ModelPart tongue4;
    private final ModelPart tongue5;
    private final ModelPart tail;
    private final ModelPart tailTip;
    private final ModelPart sting;
    private final ModelPart rWing;
    private final ModelPart rWingTip;
    private final ModelPart lWing;
    private final ModelPart lWingTip;
    private final ModelPart talonR;
    private final ModelPart talonL;
    private final ModelPart bellyT01;
    private final ModelPart bellyT02;
    private final ModelPart bellyT03;
    private final ModelPart bellyT04;
    private final ModelPart bellyT05;
    private final ModelPart bellyT11;
    private final ModelPart bellyT12;
    private final ModelPart bellyT13;
    private final ModelPart bellyT14;
    private final ModelPart bellyT15;
    private final ModelPart bellyT21;
    private final ModelPart bellyT22;
    private final ModelPart bellyT23;
    private final ModelPart bellyT24;
    private final ModelPart bellyT25;

    public InfectedPhantomModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.tongue1 = this.jaw.getChild("tongue1");
        this.tongue2 = this.tongue1.getChild("tongue2");
        this.tongue3 = this.tongue2.getChild("tongue3");
        this.tongue4 = this.tongue3.getChild("tongue4");
        this.tongue5 = this.tongue4.getChild("tongue5");
        this.tail = this.body.getChild("tail");
        this.tailTip = this.tail.getChild("tail_tip");
        this.sting = this.tailTip.getChild("sting");
        this.rWing = this.body.getChild("r_wing");
        this.rWingTip = this.rWing.getChild("r_wing_tip");
        this.lWing = this.body.getChild("l_wing");
        this.lWingTip = this.lWing.getChild("l_wing_tip");
        this.talonR = this.body.getChild("talon_r");
        this.talonL = this.body.getChild("talon_l");
        this.bellyT01 = this.body.getChild("belly_t01");
        this.bellyT02 = this.bellyT01.getChild("belly_t02");
        this.bellyT03 = this.bellyT02.getChild("belly_t03");
        this.bellyT04 = this.bellyT03.getChild("belly_t04");
        this.bellyT05 = this.bellyT04.getChild("belly_t05");
        this.bellyT11 = this.body.getChild("belly_t11");
        this.bellyT12 = this.bellyT11.getChild("belly_t12");
        this.bellyT13 = this.bellyT12.getChild("belly_t13");
        this.bellyT14 = this.bellyT13.getChild("belly_t14");
        this.bellyT15 = this.bellyT14.getChild("belly_t15");
        this.bellyT21 = this.body.getChild("belly_t21");
        this.bellyT22 = this.bellyT21.getChild("belly_t22");
        this.bellyT23 = this.bellyT22.getChild("belly_t23");
        this.bellyT24 = this.bellyT23.getChild("belly_t24");
        this.bellyT25 = this.bellyT24.getChild("belly_t25");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition r = modelData.getRoot();
        PartDefinition bodyData = r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -1.5F, -4.5F, 5.0F, 3.0F, 9.0F).texOffs(22, 60).addBox(-2.5F, 1.5F, -3.0F, 5.0F, 1.0F, 1.0F).texOffs(34, 60).addBox(-2.5F, 1.5F, -1.0F, 5.0F, 1.0F, 1.0F).texOffs(46, 60).addBox(-2.5F, 1.5F, 1.0F, 5.0F, 1.0F, 1.0F).texOffs(58, 60).addBox(-0.5F, -2.5F, -3.5F, 1.0F, 1.0F, 1.0F).texOffs(0, 63).addBox(-0.5F, -2.5F, -1.0F, 1.0F, 1.0F, 1.0F).texOffs(4, 63).addBox(-0.5F, -2.5F, 1.5F, 1.0F, 1.0F, 1.0F).texOffs(8, 63).addBox(-0.5F, -2.5F, 3.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 21.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition headData = bodyData.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 43).addBox(-3.5F, -1.5F, -5.0F, 7.0F, 3.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -4.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition jawData = headData.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 51).addBox(-3.0F, 0.0F, -5.0F, 6.0F, 1.0F, 5.0F).texOffs(12, 63).addBox(-3.0F, -1.0F, -5.0F, 1.0F, 1.0F, 1.0F).texOffs(16, 63).addBox(-1.5F, -1.0F, -5.0F, 1.0F, 1.0F, 1.0F).texOffs(20, 63).addBox(0.5F, -1.0F, -5.0F, 1.0F, 1.0F, 1.0F).texOffs(24, 63).addBox(2.0F, -1.0F, -5.0F, 1.0F, 1.0F, 1.0F).texOffs(28, 63).addBox(-3.0F, -1.0F, -3.0F, 1.0F, 1.0F, 1.0F).texOffs(32, 63).addBox(2.0F, -1.0F, -3.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tongue1Data = jawData.addOrReplaceChild("tongue1", CubeListBuilder.create().texOffs(36, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.1F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.5F, -2.0F, -1.11F, 0.00F, 0.00F));
        PartDefinition tongue2Data = tongue1Data.addOrReplaceChild("tongue2", CubeListBuilder.create().texOffs(40, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.1F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.1F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition tongue3Data = tongue2Data.addOrReplaceChild("tongue3", CubeListBuilder.create().texOffs(44, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.1F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.1F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition tongue4Data = tongue3Data.addOrReplaceChild("tongue4", CubeListBuilder.create().texOffs(48, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.1F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.1F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition tongue5Data = tongue4Data.addOrReplaceChild("tongue5", CubeListBuilder.create().texOffs(52, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.1F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.1F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition tailData = bodyData.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(24, 43).addBox(-1.5F, -1.0F, 0.0F, 3.0F, 2.0F, 6.0F).texOffs(36, 63).addBox(-0.5F, -2.0F, 2.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -0.5F, 4.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition tailTipData = tailData.addOrReplaceChild("tail_tip", CubeListBuilder.create().texOffs(42, 43).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 6.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition stingData = tailTipData.addOrReplaceChild("sting", CubeListBuilder.create().texOffs(22, 51).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 3.0F).texOffs(56, 57).addBox(-1.5F, -0.5F, 2.0F, 1.0F, 1.0F, 2.0F).texOffs(0, 60).addBox(0.5F, -0.5F, 2.0F, 1.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 6.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition rWingData = bodyData.addOrReplaceChild("r_wing", CubeListBuilder.create().texOffs(28, 0).addBox(-6.0F, 0.0F, 0.0F, 6.0F, 2.0F, 9.0F).texOffs(40, 63).addBox(-3.0F, -1.0F, 1.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-2.5F, -1.5F, -4.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition rWingTipData = rWingData.addOrReplaceChild("r_wing_tip", CubeListBuilder.create().texOffs(0, 23).addBox(-13.0F, 0.0F, 0.0F, 13.0F, 1.0F, 9.0F).texOffs(6, 60).addBox(-4.0F, -1.5F, 0.0F, 1.0F, 2.0F, 1.0F).texOffs(44, 63).addBox(-8.0F, -1.0F, 0.0F, 1.0F, 1.0F, 1.0F).texOffs(10, 60).addBox(-12.0F, -1.5F, 0.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition lWingData = bodyData.addOrReplaceChild("l_wing", CubeListBuilder.create().texOffs(0, 12).addBox(0.0F, 0.0F, 0.0F, 6.0F, 2.0F, 9.0F).texOffs(48, 63).addBox(2.0F, -1.0F, 1.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(2.5F, -1.5F, -4.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition lWingTipData = lWingData.addOrReplaceChild("l_wing_tip", CubeListBuilder.create().texOffs(0, 33).addBox(0.0F, 0.0F, 0.0F, 13.0F, 1.0F, 9.0F).texOffs(14, 60).addBox(3.0F, -1.5F, 0.0F, 1.0F, 2.0F, 1.0F).texOffs(52, 63).addBox(7.0F, -1.0F, 0.0F, 1.0F, 1.0F, 1.0F).texOffs(18, 60).addBox(11.0F, -1.5F, 0.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(6.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition talonRData = bodyData.addOrReplaceChild("talon_r", CubeListBuilder.create().texOffs(30, 51).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F).texOffs(56, 63).addBox(-0.5F, 2.5F, -1.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-1.5F, 1.5F, -1.0F, 0.90F, 0.00F, 0.00F));
        PartDefinition talonLData = bodyData.addOrReplaceChild("talon_l", CubeListBuilder.create().texOffs(34, 51).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F).texOffs(60, 63).addBox(-0.5F, 2.5F, -1.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(1.5F, 1.5F, -1.0F, 0.90F, 0.00F, 0.00F));
        PartDefinition bellyT01Data = bodyData.addOrReplaceChild("belly_t01", CubeListBuilder.create().texOffs(38, 51).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(-1.5F, 1.5F, 2.0F, 0.90F, 0.00F, -0.20F));
        PartDefinition bellyT02Data = bellyT01Data.addOrReplaceChild("belly_t02", CubeListBuilder.create().texOffs(42, 51).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition bellyT03Data = bellyT02Data.addOrReplaceChild("belly_t03", CubeListBuilder.create().texOffs(46, 51).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition bellyT04Data = bellyT03Data.addOrReplaceChild("belly_t04", CubeListBuilder.create().texOffs(50, 51).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition bellyT05Data = bellyT04Data.addOrReplaceChild("belly_t05", CubeListBuilder.create().texOffs(54, 51).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition bellyT11Data = bodyData.addOrReplaceChild("belly_t11", CubeListBuilder.create().texOffs(58, 51).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(1.5F, 1.5F, 2.5F, 0.90F, 0.00F, 0.20F));
        PartDefinition bellyT12Data = bellyT11Data.addOrReplaceChild("belly_t12", CubeListBuilder.create().texOffs(0, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition bellyT13Data = bellyT12Data.addOrReplaceChild("belly_t13", CubeListBuilder.create().texOffs(4, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition bellyT14Data = bellyT13Data.addOrReplaceChild("belly_t14", CubeListBuilder.create().texOffs(8, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition bellyT15Data = bellyT14Data.addOrReplaceChild("belly_t15", CubeListBuilder.create().texOffs(12, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition bellyT21Data = bodyData.addOrReplaceChild("belly_t21", CubeListBuilder.create().texOffs(16, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.90F, 0.00F, 0.05F));
        PartDefinition bellyT22Data = bellyT21Data.addOrReplaceChild("belly_t22", CubeListBuilder.create().texOffs(20, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition bellyT23Data = bellyT22Data.addOrReplaceChild("belly_t23", CubeListBuilder.create().texOffs(24, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition bellyT24Data = bellyT23Data.addOrReplaceChild("belly_t24", CubeListBuilder.create().texOffs(28, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition bellyT25Data = bellyT24Data.addOrReplaceChild("belly_t25", CubeListBuilder.create().texOffs(32, 57).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 0.18F, 0.00F, 0.00F));
        return LayerDefinition.create(modelData, 64, 128);
    }

    @Override
    public void setupAnim(InfectedPhantomEntity entity, float limbAngle, float limbDistance,
                          float age, float headYaw, float headPitch) {
        float attack = entity.getAggroAnim(age - entity.tickCount); // 0~1, 부드럽게 올라가고 내려감
        float strike = attack;
        float hurt = entity.hurtTime > 0 ? entity.hurtTime / 10.0F : 0.0F;
        float death = Math.min(1.0F, entity.deathTime / 20.0F);
        float swing = this.attackTime;
        float bank = entity.getBank(age - entity.tickCount);
        float grab = entity.getGrabAnim(age - entity.tickCount);
        this.body.xRot = headPitch*0.0175F+Mth.sin(age*0.38F-1.0F)*0.04F;
        this.body.zRot = bank*0.8F;
        this.body.y = 21.0F-Mth.sin(age*0.38F)*0.6F;
        this.rWing.zRot = Mth.sin(age*0.38F)*0.5F*(1.0F-Math.max(attack,grab*0.6F)*0.7F)+Math.max(attack,grab*0.6F)*0.2F-bank*0.2F;
        this.lWing.zRot = -Mth.sin(age*0.38F)*0.5F*(1.0F-Math.max(attack,grab*0.6F)*0.7F)-Math.max(attack,grab*0.6F)*0.2F-bank*0.2F;
        this.rWingTip.zRot = Mth.sin(age*0.38F-0.8F)*0.6F*(1.0F-Math.max(attack,grab*0.6F)*0.7F)+Math.max(attack,grab*0.6F)*0.45F;
        this.lWingTip.zRot = -Mth.sin(age*0.38F-0.8F)*0.6F*(1.0F-Math.max(attack,grab*0.6F)*0.7F)-Math.max(attack,grab*0.6F)*0.45F;
        this.rWing.yRot = -Math.max(attack,grab*0.6F)*0.55F;
        this.lWing.yRot = Math.max(attack,grab*0.6F)*0.55F;
        this.rWingTip.yRot = -Math.max(attack,grab*0.6F)*0.35F;
        this.lWingTip.yRot = Math.max(attack,grab*0.6F)*0.35F;
        this.tail.xRot = Mth.sin(age*0.38F-1.6F)*0.2F+grab*0.3F;
        this.tail.yRot = -bank*0.4F+Mth.sin(age*0.13F)*0.08F;
        this.tailTip.xRot = Mth.sin(age*0.38F-2.4F)*0.3F;
        this.tailTip.yRot = -bank*0.3F+Mth.sin(age*0.13F-0.8F)*0.12F;
        this.head.xRot = Mth.sin(age*0.38F-0.4F)*0.05F-attack*0.25F;
        this.head.yRot = (Mth.sin(age*0.61F)*Mth.sin(age*0.61F)*Mth.sin(age*0.61F)*Mth.sin(age*0.27F))*0.35F;
        this.jaw.xRot = 0.15F+attack*(0.9F+Mth.sin(age*0.9F)*0.15F)+grab*0.5F+hurt*0.4F;
        this.talonR.xRot = 0.9F-attack*0.9F+grab*0.3F+Mth.sin(age*0.3F+-1F)*0.08F;
        this.talonR.zRot = -1F*grab*0.25F;
        this.talonL.xRot = 0.9F-attack*0.9F+grab*0.3F+Mth.sin(age*0.3F+1F)*0.08F;
        this.talonL.zRot = 1F*grab*0.25F;
        { // belly_t0: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] bellyT0Segs = {this.bellyT02, this.bellyT03, this.bellyT04, this.bellyT05};
            float tw = twitch(age, 0.00F) * 0.50F;
            for (int i = 0; i < bellyT0Segs.length; i++) {
                float f = (i + 1) / (float) bellyT0Segs.length;
                float wave = Mth.sin(age * 0.158F - i * 0.55F + 0.00F);
                float live = (0.18F + (0.30F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.25F * f) * 1.000F;
                bellyT0Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                bellyT0Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.110F - i * 0.55F + 0.00F);
            }
            this.bellyT01.xRot = 0.90F + Mth.sin(age * 0.079F + 0.00F) * 0.1F + tw * 0.05F;
            this.bellyT01.zRot = -0.20F + Mth.cos(age * 0.063F + 0.00F) * 0.08F;
        }
        { // belly_t1: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] bellyT1Segs = {this.bellyT12, this.bellyT13, this.bellyT14, this.bellyT15};
            float tw = twitch(age, 1.70F) * 0.50F;
            for (int i = 0; i < bellyT1Segs.length; i++) {
                float f = (i + 1) / (float) bellyT1Segs.length;
                float wave = Mth.sin(age * 0.158F - i * 0.55F + 1.70F);
                float live = (0.18F + (0.30F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.25F * f) * 1.000F;
                bellyT1Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                bellyT1Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.110F - i * 0.55F + 1.70F);
            }
            this.bellyT11.xRot = 0.90F + Mth.sin(age * 0.079F + 1.70F) * 0.1F + tw * 0.05F;
            this.bellyT11.zRot = 0.20F + Mth.cos(age * 0.063F + 1.70F) * 0.08F;
        }
        { // belly_t2: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] bellyT2Segs = {this.bellyT22, this.bellyT23, this.bellyT24, this.bellyT25};
            float tw = twitch(age, 3.40F) * 0.50F;
            for (int i = 0; i < bellyT2Segs.length; i++) {
                float f = (i + 1) / (float) bellyT2Segs.length;
                float wave = Mth.sin(age * 0.158F - i * 0.55F + 3.40F);
                float live = (0.18F + (0.30F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.25F * f) * 1.000F;
                bellyT2Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                bellyT2Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.110F - i * 0.55F + 3.40F);
            }
            this.bellyT21.xRot = 0.90F + Mth.sin(age * 0.079F + 3.40F) * 0.1F + tw * 0.05F;
            this.bellyT21.zRot = 0.05F + Mth.cos(age * 0.063F + 3.40F) * 0.08F;
        }
        { // tongue: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] tongueSegs = {this.tongue2, this.tongue3, this.tongue4, this.tongue5};
            float tw = twitch(age, 0.70F) * 0.50F;
            for (int i = 0; i < tongueSegs.length; i++) {
                float f = (i + 1) / (float) tongueSegs.length;
                float wave = Mth.sin(age * 0.315F - i * 0.55F + 0.70F);
                float live = (0.20F + (0.40F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.25F * f) * 1.000F;
                tongueSegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                tongueSegs[i].zRot = 0.16F * f * Mth.cos(age * 0.220F - i * 0.55F + 0.70F);
            }
            this.tongue1.xRot = -1.11F + Mth.sin(age * 0.158F + 0.70F) * 0.1F + tw * 0.05F;
            this.tongue1.zRot = 0.00F + Mth.cos(age * 0.126F + 0.70F) * 0.08F;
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
