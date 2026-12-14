package com.example.encroach.client.model;

import com.example.encroach.entity.infected.AbyssalElderEntity;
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
 * 심연의 장로 모델 (텍스처 128x128).
 * Blockbench 에서 "Java Entity (Mojang mappings)"로 내보낸 코드의 createBodyLayer() 로
 * 교체할 수 있습니다. 부위 이름을 똑같이 맞추면 아래 애니메이션(setupAnim)도 그대로 작동합니다.
 */
public class AbyssalElderModel extends EntityModel<AbyssalElderEntity> {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart ridge0;
    private final ModelPart ridge1;
    private final ModelPart ridge2;
    private final ModelPart shroom0;
    private final ModelPart shroom1;
    private final ModelPart shroom2;
    private final ModelPart throat;
    private final ModelPart mawh0;
    private final ModelPart maw00;
    private final ModelPart maw01;
    private final ModelPart maw0T;
    private final ModelPart mawh1;
    private final ModelPart maw10;
    private final ModelPart maw11;
    private final ModelPart maw1T;
    private final ModelPart mawh2;
    private final ModelPart maw20;
    private final ModelPart maw21;
    private final ModelPart maw2T;
    private final ModelPart mawh3;
    private final ModelPart maw30;
    private final ModelPart maw31;
    private final ModelPart maw3T;
    private final ModelPart spineh0;
    private final ModelPart spine00;
    private final ModelPart spine01;
    private final ModelPart spine02;
    private final ModelPart spine0Tip;
    private final ModelPart spineh1;
    private final ModelPart spine10;
    private final ModelPart spine11;
    private final ModelPart spine12;
    private final ModelPart spine1Tip;
    private final ModelPart spineh2;
    private final ModelPart spine20;
    private final ModelPart spine21;
    private final ModelPart spine22;
    private final ModelPart spine2Tip;
    private final ModelPart spineh3;
    private final ModelPart spine30;
    private final ModelPart spine31;
    private final ModelPart spine32;
    private final ModelPart spine3Tip;
    private final ModelPart spineh4;
    private final ModelPart spine40;
    private final ModelPart spine41;
    private final ModelPart spine42;
    private final ModelPart spine4Tip;
    private final ModelPart spineh5;
    private final ModelPart spine50;
    private final ModelPart spine51;
    private final ModelPart spine52;
    private final ModelPart spine5Tip;
    private final ModelPart spineh6;
    private final ModelPart spine60;
    private final ModelPart spine61;
    private final ModelPart spine62;
    private final ModelPart spine6Tip;
    private final ModelPart spineh7;
    private final ModelPart spine70;
    private final ModelPart spine71;
    private final ModelPart spine72;
    private final ModelPart spine7Tip;
    private final ModelPart spineh8;
    private final ModelPart spine80;
    private final ModelPart spine81;
    private final ModelPart spine82;
    private final ModelPart spine8Tip;
    private final ModelPart spineh9;
    private final ModelPart spine90;
    private final ModelPart spine91;
    private final ModelPart spine92;
    private final ModelPart spine9Tip;
    private final ModelPart spineh10;
    private final ModelPart spine100;
    private final ModelPart spine101;
    private final ModelPart spine102;
    private final ModelPart spine10Tip;
    private final ModelPart spineh11;
    private final ModelPart spine110;
    private final ModelPart spine111;
    private final ModelPart spine112;
    private final ModelPart spine11Tip;
    private final ModelPart tail0;
    private final ModelPart tail1;
    private final ModelPart tail2;
    private final ModelPart tail3;
    private final ModelPart tail4;
    private final ModelPart fluke;
    private final ModelPart flukeL;
    private final ModelPart flukeR;
    private final ModelPart finl0;
    private final ModelPart finl1;
    private final ModelPart finr0;
    private final ModelPart finr1;
    private final ModelPart tend00;
    private final ModelPart tend01;
    private final ModelPart tend02;
    private final ModelPart tend03;
    private final ModelPart tend04;
    private final ModelPart tend05;
    private final ModelPart tend06;
    private final ModelPart tend10;
    private final ModelPart tend11;
    private final ModelPart tend12;
    private final ModelPart tend13;
    private final ModelPart tend14;
    private final ModelPart tend15;
    private final ModelPart tend16;
    private final ModelPart tend20;
    private final ModelPart tend21;
    private final ModelPart tend22;
    private final ModelPart tend23;
    private final ModelPart tend24;
    private final ModelPart tend25;
    private final ModelPart tend26;
    private final ModelPart tend30;
    private final ModelPart tend31;
    private final ModelPart tend32;
    private final ModelPart tend33;
    private final ModelPart tend34;
    private final ModelPart tend35;
    private final ModelPart tend36;

    public AbyssalElderModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.ridge0 = this.body.getChild("ridge0");
        this.ridge1 = this.body.getChild("ridge1");
        this.ridge2 = this.body.getChild("ridge2");
        this.shroom0 = this.body.getChild("shroom0");
        this.shroom1 = this.body.getChild("shroom1");
        this.shroom2 = this.body.getChild("shroom2");
        this.throat = this.body.getChild("throat");
        this.mawh0 = this.body.getChild("mawh0");
        this.maw00 = this.mawh0.getChild("maw0_0");
        this.maw01 = this.maw00.getChild("maw0_1");
        this.maw0T = this.maw01.getChild("maw0_t");
        this.mawh1 = this.body.getChild("mawh1");
        this.maw10 = this.mawh1.getChild("maw1_0");
        this.maw11 = this.maw10.getChild("maw1_1");
        this.maw1T = this.maw11.getChild("maw1_t");
        this.mawh2 = this.body.getChild("mawh2");
        this.maw20 = this.mawh2.getChild("maw2_0");
        this.maw21 = this.maw20.getChild("maw2_1");
        this.maw2T = this.maw21.getChild("maw2_t");
        this.mawh3 = this.body.getChild("mawh3");
        this.maw30 = this.mawh3.getChild("maw3_0");
        this.maw31 = this.maw30.getChild("maw3_1");
        this.maw3T = this.maw31.getChild("maw3_t");
        this.spineh0 = this.body.getChild("spineh0");
        this.spine00 = this.spineh0.getChild("spine0_0");
        this.spine01 = this.spine00.getChild("spine0_1");
        this.spine02 = this.spine01.getChild("spine0_2");
        this.spine0Tip = this.spine02.getChild("spine0_tip");
        this.spineh1 = this.body.getChild("spineh1");
        this.spine10 = this.spineh1.getChild("spine1_0");
        this.spine11 = this.spine10.getChild("spine1_1");
        this.spine12 = this.spine11.getChild("spine1_2");
        this.spine1Tip = this.spine12.getChild("spine1_tip");
        this.spineh2 = this.body.getChild("spineh2");
        this.spine20 = this.spineh2.getChild("spine2_0");
        this.spine21 = this.spine20.getChild("spine2_1");
        this.spine22 = this.spine21.getChild("spine2_2");
        this.spine2Tip = this.spine22.getChild("spine2_tip");
        this.spineh3 = this.body.getChild("spineh3");
        this.spine30 = this.spineh3.getChild("spine3_0");
        this.spine31 = this.spine30.getChild("spine3_1");
        this.spine32 = this.spine31.getChild("spine3_2");
        this.spine3Tip = this.spine32.getChild("spine3_tip");
        this.spineh4 = this.body.getChild("spineh4");
        this.spine40 = this.spineh4.getChild("spine4_0");
        this.spine41 = this.spine40.getChild("spine4_1");
        this.spine42 = this.spine41.getChild("spine4_2");
        this.spine4Tip = this.spine42.getChild("spine4_tip");
        this.spineh5 = this.body.getChild("spineh5");
        this.spine50 = this.spineh5.getChild("spine5_0");
        this.spine51 = this.spine50.getChild("spine5_1");
        this.spine52 = this.spine51.getChild("spine5_2");
        this.spine5Tip = this.spine52.getChild("spine5_tip");
        this.spineh6 = this.body.getChild("spineh6");
        this.spine60 = this.spineh6.getChild("spine6_0");
        this.spine61 = this.spine60.getChild("spine6_1");
        this.spine62 = this.spine61.getChild("spine6_2");
        this.spine6Tip = this.spine62.getChild("spine6_tip");
        this.spineh7 = this.body.getChild("spineh7");
        this.spine70 = this.spineh7.getChild("spine7_0");
        this.spine71 = this.spine70.getChild("spine7_1");
        this.spine72 = this.spine71.getChild("spine7_2");
        this.spine7Tip = this.spine72.getChild("spine7_tip");
        this.spineh8 = this.body.getChild("spineh8");
        this.spine80 = this.spineh8.getChild("spine8_0");
        this.spine81 = this.spine80.getChild("spine8_1");
        this.spine82 = this.spine81.getChild("spine8_2");
        this.spine8Tip = this.spine82.getChild("spine8_tip");
        this.spineh9 = this.body.getChild("spineh9");
        this.spine90 = this.spineh9.getChild("spine9_0");
        this.spine91 = this.spine90.getChild("spine9_1");
        this.spine92 = this.spine91.getChild("spine9_2");
        this.spine9Tip = this.spine92.getChild("spine9_tip");
        this.spineh10 = this.body.getChild("spineh10");
        this.spine100 = this.spineh10.getChild("spine10_0");
        this.spine101 = this.spine100.getChild("spine10_1");
        this.spine102 = this.spine101.getChild("spine10_2");
        this.spine10Tip = this.spine102.getChild("spine10_tip");
        this.spineh11 = this.body.getChild("spineh11");
        this.spine110 = this.spineh11.getChild("spine11_0");
        this.spine111 = this.spine110.getChild("spine11_1");
        this.spine112 = this.spine111.getChild("spine11_2");
        this.spine11Tip = this.spine112.getChild("spine11_tip");
        this.tail0 = this.body.getChild("tail0");
        this.tail1 = this.tail0.getChild("tail1");
        this.tail2 = this.tail1.getChild("tail2");
        this.tail3 = this.tail2.getChild("tail3");
        this.tail4 = this.tail3.getChild("tail4");
        this.fluke = this.tail4.getChild("fluke");
        this.flukeL = this.fluke.getChild("fluke_l");
        this.flukeR = this.fluke.getChild("fluke_r");
        this.finl0 = this.body.getChild("finl_0");
        this.finl1 = this.finl0.getChild("finl_1");
        this.finr0 = this.body.getChild("finr_0");
        this.finr1 = this.finr0.getChild("finr_1");
        this.tend00 = this.body.getChild("tend0_0");
        this.tend01 = this.tend00.getChild("tend0_1");
        this.tend02 = this.tend01.getChild("tend0_2");
        this.tend03 = this.tend02.getChild("tend0_3");
        this.tend04 = this.tend03.getChild("tend0_4");
        this.tend05 = this.tend04.getChild("tend0_5");
        this.tend06 = this.tend05.getChild("tend0_6");
        this.tend10 = this.body.getChild("tend1_0");
        this.tend11 = this.tend10.getChild("tend1_1");
        this.tend12 = this.tend11.getChild("tend1_2");
        this.tend13 = this.tend12.getChild("tend1_3");
        this.tend14 = this.tend13.getChild("tend1_4");
        this.tend15 = this.tend14.getChild("tend1_5");
        this.tend16 = this.tend15.getChild("tend1_6");
        this.tend20 = this.body.getChild("tend2_0");
        this.tend21 = this.tend20.getChild("tend2_1");
        this.tend22 = this.tend21.getChild("tend2_2");
        this.tend23 = this.tend22.getChild("tend2_3");
        this.tend24 = this.tend23.getChild("tend2_4");
        this.tend25 = this.tend24.getChild("tend2_5");
        this.tend26 = this.tend25.getChild("tend2_6");
        this.tend30 = this.body.getChild("tend3_0");
        this.tend31 = this.tend30.getChild("tend3_1");
        this.tend32 = this.tend31.getChild("tend3_2");
        this.tend33 = this.tend32.getChild("tend3_3");
        this.tend34 = this.tend33.getChild("tend3_4");
        this.tend35 = this.tend34.getChild("tend3_5");
        this.tend36 = this.tend35.getChild("tend3_6");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition r = modelData.getRoot();
        PartDefinition bodyData = r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(60, 0).addBox(-8.0F, -7.0F, -7.0F, 16.0F, 14.0F, 14.0F).texOffs(0, 0).addBox(-6.0F, -7.0F, -9.0F, 12.0F, 14.0F, 18.0F).texOffs(24, 48).addBox(-7.0F, -8.0F, -6.0F, 14.0F, 1.0F, 12.0F).texOffs(28, 32).addBox(-6.0F, -8.0F, -7.0F, 12.0F, 1.0F, 14.0F).texOffs(80, 32).addBox(8.0F, -4.0F, -4.0F, 1.0F, 7.0F, 8.0F).texOffs(0, 74).addBox(8.5F, -3.0F, -3.0F, 1.0F, 1.0F, 6.0F).texOffs(14, 74).addBox(8.5F, -1.0F, -3.0F, 1.0F, 1.0F, 6.0F).texOffs(28, 74).addBox(8.5F, 1.0F, -3.0F, 1.0F, 1.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition ridge0Data = bodyData.addOrReplaceChild("ridge0", CubeListBuilder.create().texOffs(42, 74).addBox(-1.0F, -3.0F, -2.0F, 2.0F, 3.0F, 4.0F).texOffs(30, 107).addBox(-0.5F, -4.0F, -1.0F, 1.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, -5.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition ridge1Data = bodyData.addOrReplaceChild("ridge1", CubeListBuilder.create().texOffs(108, 62).addBox(-1.0F, -4.0F, -2.0F, 2.0F, 4.0F, 4.0F).texOffs(36, 107).addBox(-0.5F, -5.0F, -1.0F, 1.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition ridge2Data = bodyData.addOrReplaceChild("ridge2", CubeListBuilder.create().texOffs(54, 74).addBox(-1.0F, -3.0F, -2.0F, 2.0F, 3.0F, 4.0F).texOffs(42, 107).addBox(-0.5F, -4.0F, -1.0F, 1.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, 5.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition shroom0Data = bodyData.addOrReplaceChild("shroom0", CubeListBuilder.create().texOffs(48, 107).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F).texOffs(96, 98).addBox(-1.5F, -3.0F, -1.5F, 3.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(4.0F, -8.0F, 2.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition shroom1Data = bodyData.addOrReplaceChild("shroom1", CubeListBuilder.create().texOffs(48, 114).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F).texOffs(52, 107).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(-4.5F, -8.0F, -3.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition shroom2Data = bodyData.addOrReplaceChild("shroom2", CubeListBuilder.create().texOffs(108, 98).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F).texOffs(0, 88).addBox(-2.0F, -4.0F, -2.0F, 4.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(-3.0F, -8.0F, 5.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition throatData = bodyData.addOrReplaceChild("throat", CubeListBuilder.create().texOffs(44, 62).addBox(-4.0F, -4.0F, -1.0F, 8.0F, 8.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -8.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition mawh0Data = bodyData.addOrReplaceChild("mawh0", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, -9.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition maw00Data = mawh0Data.addOrReplaceChild("maw0_0", CubeListBuilder.create().texOffs(16, 88).addBox(-5.0F, -0.5F, -0.5F, 10.0F, 4.0F, 1.0F).texOffs(60, 107).addBox(-3.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F).texOffs(64, 107).addBox(-1.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F).texOffs(68, 107).addBox(1.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F).texOffs(72, 107).addBox(3.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition maw01Data = maw00Data.addOrReplaceChild("maw0_1", CubeListBuilder.create().texOffs(38, 88).addBox(-3.5F, -0.5F, -0.5F, 7.0F, 4.0F, 1.0F).texOffs(76, 107).addBox(-3.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F).texOffs(80, 107).addBox(-1.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F).texOffs(84, 107).addBox(1.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition maw0TData = maw01Data.addOrReplaceChild("maw0_t", CubeListBuilder.create().texOffs(88, 107).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition mawh1Data = bodyData.addOrReplaceChild("mawh1", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, -9.5F, 0.00F, 0.00F, 1.57F));
        PartDefinition maw10Data = mawh1Data.addOrReplaceChild("maw1_0", CubeListBuilder.create().texOffs(54, 88).addBox(-5.0F, -0.5F, -0.5F, 10.0F, 4.0F, 1.0F).texOffs(94, 107).addBox(-3.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F).texOffs(98, 107).addBox(-1.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F).texOffs(102, 107).addBox(1.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F).texOffs(106, 107).addBox(3.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition maw11Data = maw10Data.addOrReplaceChild("maw1_1", CubeListBuilder.create().texOffs(76, 88).addBox(-3.5F, -0.5F, -0.5F, 7.0F, 4.0F, 1.0F).texOffs(110, 107).addBox(-3.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F).texOffs(114, 107).addBox(-1.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F).texOffs(118, 107).addBox(1.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition maw1TData = maw11Data.addOrReplaceChild("maw1_t", CubeListBuilder.create().texOffs(122, 107).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition mawh2Data = bodyData.addOrReplaceChild("mawh2", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, -9.5F, 0.00F, 0.00F, 3.14F));
        PartDefinition maw20Data = mawh2Data.addOrReplaceChild("maw2_0", CubeListBuilder.create().texOffs(92, 88).addBox(-5.0F, -0.5F, -0.5F, 10.0F, 4.0F, 1.0F).texOffs(0, 111).addBox(-3.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F).texOffs(4, 111).addBox(-1.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F).texOffs(8, 111).addBox(1.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F).texOffs(12, 111).addBox(3.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition maw21Data = maw20Data.addOrReplaceChild("maw2_1", CubeListBuilder.create().texOffs(0, 93).addBox(-3.5F, -0.5F, -0.5F, 7.0F, 4.0F, 1.0F).texOffs(16, 111).addBox(-3.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F).texOffs(20, 111).addBox(-1.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F).texOffs(24, 111).addBox(1.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition maw2TData = maw21Data.addOrReplaceChild("maw2_t", CubeListBuilder.create().texOffs(28, 111).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition mawh3Data = bodyData.addOrReplaceChild("mawh3", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, -9.5F, 0.00F, 0.00F, 4.71F));
        PartDefinition maw30Data = mawh3Data.addOrReplaceChild("maw3_0", CubeListBuilder.create().texOffs(16, 93).addBox(-5.0F, -0.5F, -0.5F, 10.0F, 4.0F, 1.0F).texOffs(34, 111).addBox(-3.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F).texOffs(38, 111).addBox(-1.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F).texOffs(42, 111).addBox(1.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F).texOffs(46, 111).addBox(3.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition maw31Data = maw30Data.addOrReplaceChild("maw3_1", CubeListBuilder.create().texOffs(38, 93).addBox(-3.5F, -0.5F, -0.5F, 7.0F, 4.0F, 1.0F).texOffs(50, 111).addBox(-3.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F).texOffs(54, 111).addBox(-1.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F).texOffs(58, 111).addBox(1.0F, 2.5F, -1.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition maw3TData = maw31Data.addOrReplaceChild("maw3_t", CubeListBuilder.create().texOffs(62, 111).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spineh0Data = bodyData.addOrReplaceChild("spineh0", CubeListBuilder.create(),
                PartPose.offsetAndRotation(7.0F, -6.0F, 7.5F, 0.62F, 0.00F, -2.36F));
        PartDefinition spine00Data = spineh0Data.addOrReplaceChild("spine0_0", CubeListBuilder.create().texOffs(66, 74).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine01Data = spine00Data.addOrReplaceChild("spine0_1", CubeListBuilder.create().texOffs(54, 93).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine02Data = spine01Data.addOrReplaceChild("spine0_2", CubeListBuilder.create().texOffs(112, 98).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine0TipData = spine02Data.addOrReplaceChild("spine0_tip", CubeListBuilder.create().texOffs(116, 98).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spineh1Data = bodyData.addOrReplaceChild("spineh1", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-7.0F, -6.0F, 7.5F, 0.62F, 0.00F, 2.36F));
        PartDefinition spine10Data = spineh1Data.addOrReplaceChild("spine1_0", CubeListBuilder.create().texOffs(74, 74).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine11Data = spine10Data.addOrReplaceChild("spine1_1", CubeListBuilder.create().texOffs(58, 93).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine12Data = spine11Data.addOrReplaceChild("spine1_2", CubeListBuilder.create().texOffs(124, 98).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine1TipData = spine12Data.addOrReplaceChild("spine1_tip", CubeListBuilder.create().texOffs(0, 103).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spineh2Data = bodyData.addOrReplaceChild("spineh2", CubeListBuilder.create(),
                PartPose.offsetAndRotation(7.0F, -6.0F, -7.5F, -0.62F, 0.00F, -2.36F));
        PartDefinition spine20Data = spineh2Data.addOrReplaceChild("spine2_0", CubeListBuilder.create().texOffs(82, 74).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine21Data = spine20Data.addOrReplaceChild("spine2_1", CubeListBuilder.create().texOffs(62, 93).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine22Data = spine21Data.addOrReplaceChild("spine2_2", CubeListBuilder.create().texOffs(8, 103).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine2TipData = spine22Data.addOrReplaceChild("spine2_tip", CubeListBuilder.create().texOffs(12, 103).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spineh3Data = bodyData.addOrReplaceChild("spineh3", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-7.0F, -6.0F, -7.5F, -0.62F, 0.00F, 2.36F));
        PartDefinition spine30Data = spineh3Data.addOrReplaceChild("spine3_0", CubeListBuilder.create().texOffs(90, 74).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine31Data = spine30Data.addOrReplaceChild("spine3_1", CubeListBuilder.create().texOffs(66, 93).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine32Data = spine31Data.addOrReplaceChild("spine3_2", CubeListBuilder.create().texOffs(20, 103).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine3TipData = spine32Data.addOrReplaceChild("spine3_tip", CubeListBuilder.create().texOffs(24, 103).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spineh4Data = bodyData.addOrReplaceChild("spineh4", CubeListBuilder.create(),
                PartPose.offsetAndRotation(7.0F, 6.0F, 7.5F, 0.62F, 0.00F, -0.79F));
        PartDefinition spine40Data = spineh4Data.addOrReplaceChild("spine4_0", CubeListBuilder.create().texOffs(98, 74).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine41Data = spine40Data.addOrReplaceChild("spine4_1", CubeListBuilder.create().texOffs(70, 93).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine42Data = spine41Data.addOrReplaceChild("spine4_2", CubeListBuilder.create().texOffs(32, 103).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine4TipData = spine42Data.addOrReplaceChild("spine4_tip", CubeListBuilder.create().texOffs(36, 103).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spineh5Data = bodyData.addOrReplaceChild("spineh5", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-7.0F, 6.0F, 7.5F, 0.62F, 0.00F, 0.79F));
        PartDefinition spine50Data = spineh5Data.addOrReplaceChild("spine5_0", CubeListBuilder.create().texOffs(106, 74).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine51Data = spine50Data.addOrReplaceChild("spine5_1", CubeListBuilder.create().texOffs(74, 93).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine52Data = spine51Data.addOrReplaceChild("spine5_2", CubeListBuilder.create().texOffs(44, 103).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine5TipData = spine52Data.addOrReplaceChild("spine5_tip", CubeListBuilder.create().texOffs(48, 103).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spineh6Data = bodyData.addOrReplaceChild("spineh6", CubeListBuilder.create(),
                PartPose.offsetAndRotation(7.0F, 6.0F, -7.5F, -0.62F, 0.00F, -0.79F));
        PartDefinition spine60Data = spineh6Data.addOrReplaceChild("spine6_0", CubeListBuilder.create().texOffs(114, 74).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine61Data = spine60Data.addOrReplaceChild("spine6_1", CubeListBuilder.create().texOffs(78, 93).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine62Data = spine61Data.addOrReplaceChild("spine6_2", CubeListBuilder.create().texOffs(56, 103).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine6TipData = spine62Data.addOrReplaceChild("spine6_tip", CubeListBuilder.create().texOffs(60, 103).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spineh7Data = bodyData.addOrReplaceChild("spineh7", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-7.0F, 6.0F, -7.5F, -0.62F, 0.00F, 0.79F));
        PartDefinition spine70Data = spineh7Data.addOrReplaceChild("spine7_0", CubeListBuilder.create().texOffs(0, 81).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine71Data = spine70Data.addOrReplaceChild("spine7_1", CubeListBuilder.create().texOffs(82, 93).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine72Data = spine71Data.addOrReplaceChild("spine7_2", CubeListBuilder.create().texOffs(68, 103).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine7TipData = spine72Data.addOrReplaceChild("spine7_tip", CubeListBuilder.create().texOffs(72, 103).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spineh8Data = bodyData.addOrReplaceChild("spineh8", CubeListBuilder.create(),
                PartPose.offsetAndRotation(7.0F, 0.0F, 2.2F, 0.29F, 0.00F, -1.57F));
        PartDefinition spine80Data = spineh8Data.addOrReplaceChild("spine8_0", CubeListBuilder.create().texOffs(8, 81).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine81Data = spine80Data.addOrReplaceChild("spine8_1", CubeListBuilder.create().texOffs(86, 93).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine82Data = spine81Data.addOrReplaceChild("spine8_2", CubeListBuilder.create().texOffs(80, 103).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine8TipData = spine82Data.addOrReplaceChild("spine8_tip", CubeListBuilder.create().texOffs(84, 103).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spineh9Data = bodyData.addOrReplaceChild("spineh9", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-7.0F, 0.0F, 2.2F, 0.29F, 0.00F, 1.57F));
        PartDefinition spine90Data = spineh9Data.addOrReplaceChild("spine9_0", CubeListBuilder.create().texOffs(16, 81).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine91Data = spine90Data.addOrReplaceChild("spine9_1", CubeListBuilder.create().texOffs(90, 93).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine92Data = spine91Data.addOrReplaceChild("spine9_2", CubeListBuilder.create().texOffs(92, 103).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine9TipData = spine92Data.addOrReplaceChild("spine9_tip", CubeListBuilder.create().texOffs(96, 103).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spineh10Data = bodyData.addOrReplaceChild("spineh10", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -6.0F, 4.5F, 0.54F, 0.00F, -3.14F));
        PartDefinition spine100Data = spineh10Data.addOrReplaceChild("spine10_0", CubeListBuilder.create().texOffs(24, 81).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine101Data = spine100Data.addOrReplaceChild("spine10_1", CubeListBuilder.create().texOffs(94, 93).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine102Data = spine101Data.addOrReplaceChild("spine10_2", CubeListBuilder.create().texOffs(104, 103).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine10TipData = spine102Data.addOrReplaceChild("spine10_tip", CubeListBuilder.create().texOffs(108, 103).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spineh11Data = bodyData.addOrReplaceChild("spineh11", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 6.0F, -1.5F, -0.20F, 0.00F, -0.00F));
        PartDefinition spine110Data = spineh11Data.addOrReplaceChild("spine11_0", CubeListBuilder.create().texOffs(32, 81).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine111Data = spine110Data.addOrReplaceChild("spine11_1", CubeListBuilder.create().texOffs(98, 93).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine112Data = spine111Data.addOrReplaceChild("spine11_2", CubeListBuilder.create().texOffs(116, 103).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine11TipData = spine112Data.addOrReplaceChild("spine11_tip", CubeListBuilder.create().texOffs(120, 103).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail0Data = bodyData.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(98, 32).addBox(-5.0F, -5.0F, 1.0F, 10.0F, 10.0F, 4.0F).texOffs(0, 32).addBox(-4.0F, -5.0F, 0.0F, 8.0F, 10.0F, 6.0F).texOffs(0, 107).addBox(-0.5F, -7.0F, 1.0F, 1.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 8.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail1Data = tail0Data.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(104, 48).addBox(-4.0F, -4.0F, 1.0F, 8.0F, 8.0F, 4.0F).texOffs(0, 48).addBox(-3.0F, -4.0F, 0.0F, 6.0F, 8.0F, 6.0F).texOffs(6, 107).addBox(-0.5F, -6.0F, 1.0F, 1.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 6.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail2Data = tail1Data.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(64, 62).addBox(-3.0F, -3.0F, 1.0F, 6.0F, 6.0F, 4.0F).texOffs(0, 62).addBox(-2.0F, -3.0F, 0.0F, 4.0F, 6.0F, 6.0F).texOffs(12, 107).addBox(-0.5F, -5.0F, 1.0F, 1.0F, 2.0F, 2.0F).texOffs(84, 62).addBox(0.0F, -7.0F, 0.0F, 0.0F, 4.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 6.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail3Data = tail2Data.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(40, 81).addBox(-2.0F, -2.0F, 1.0F, 4.0F, 4.0F, 3.0F).texOffs(94, 62).addBox(-1.0F, -2.0F, 0.0F, 2.0F, 4.0F, 5.0F).texOffs(18, 107).addBox(-0.5F, -4.0F, 1.0F, 1.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 6.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail4Data = tail3Data.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(102, 93).addBox(-1.0F, -1.0F, 0.5F, 2.0F, 2.0F, 3.0F).texOffs(110, 81).addBox(-0.5F, -1.0F, 0.0F, 1.0F, 2.0F, 4.0F).texOffs(24, 107).addBox(-0.5F, -3.0F, 1.0F, 1.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition flukeData = tail4Data.addOrReplaceChild("fluke", CubeListBuilder.create().texOffs(68, 111).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 4.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition flukeLData = flukeData.addOrReplaceChild("fluke_l", CubeListBuilder.create().texOffs(54, 81).addBox(0.0F, -0.5F, 0.0F, 8.0F, 1.0F, 6.0F),
                PartPose.offsetAndRotation(0.5F, 0.0F, 0.0F, 0.00F, 0.30F, 0.00F));
        PartDefinition flukeRData = flukeData.addOrReplaceChild("fluke_r", CubeListBuilder.create().texOffs(82, 81).addBox(-8.0F, -0.5F, 0.0F, 8.0F, 1.0F, 6.0F),
                PartPose.offsetAndRotation(-0.5F, 0.0F, 0.0F, 0.00F, -0.30F, 0.00F));
        PartDefinition finl0Data = bodyData.addOrReplaceChild("finl_0", CubeListBuilder.create().texOffs(76, 48).addBox(0.0F, -0.5F, -3.5F, 0.0F, 6.0F, 7.0F),
                PartPose.offsetAndRotation(8.0F, 2.0F, -2.0F, 0.30F, 0.00F, -1.10F));
        PartDefinition finl1Data = finl0Data.addOrReplaceChild("finl_1", CubeListBuilder.create().texOffs(20, 62).addBox(0.0F, -0.5F, -3.0F, 0.0F, 6.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition finr0Data = bodyData.addOrReplaceChild("finr_0", CubeListBuilder.create().texOffs(90, 48).addBox(0.0F, -0.5F, -3.5F, 0.0F, 6.0F, 7.0F),
                PartPose.offsetAndRotation(-8.0F, 2.0F, -2.0F, 0.30F, 0.00F, 1.10F));
        PartDefinition finr1Data = finr0Data.addOrReplaceChild("finr_1", CubeListBuilder.create().texOffs(32, 62).addBox(0.0F, -0.5F, -3.0F, 0.0F, 6.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tend00Data = bodyData.addOrReplaceChild("tend0_0", CubeListBuilder.create().texOffs(112, 93).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-4.0F, 7.0F, -3.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition tend01Data = tend00Data.addOrReplaceChild("tend0_1", CubeListBuilder.create().texOffs(116, 93).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F).texOffs(74, 111).addBox(-1.0F, 1.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tend02Data = tend01Data.addOrReplaceChild("tend0_2", CubeListBuilder.create().texOffs(120, 93).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tend03Data = tend02Data.addOrReplaceChild("tend0_3", CubeListBuilder.create().texOffs(124, 93).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F).texOffs(82, 111).addBox(-1.0F, 1.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tend04Data = tend03Data.addOrReplaceChild("tend0_4", CubeListBuilder.create().texOffs(0, 98).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tend05Data = tend04Data.addOrReplaceChild("tend0_5", CubeListBuilder.create().texOffs(4, 98).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F).texOffs(90, 111).addBox(-1.0F, 1.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tend06Data = tend05Data.addOrReplaceChild("tend0_6", CubeListBuilder.create().texOffs(8, 98).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tend10Data = bodyData.addOrReplaceChild("tend1_0", CubeListBuilder.create().texOffs(12, 98).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(4.0F, 7.0F, -3.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition tend11Data = tend10Data.addOrReplaceChild("tend1_1", CubeListBuilder.create().texOffs(16, 98).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F).texOffs(98, 111).addBox(-1.0F, 1.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tend12Data = tend11Data.addOrReplaceChild("tend1_2", CubeListBuilder.create().texOffs(20, 98).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tend13Data = tend12Data.addOrReplaceChild("tend1_3", CubeListBuilder.create().texOffs(24, 98).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F).texOffs(106, 111).addBox(-1.0F, 1.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tend14Data = tend13Data.addOrReplaceChild("tend1_4", CubeListBuilder.create().texOffs(28, 98).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tend15Data = tend14Data.addOrReplaceChild("tend1_5", CubeListBuilder.create().texOffs(32, 98).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F).texOffs(114, 111).addBox(-1.0F, 1.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tend16Data = tend15Data.addOrReplaceChild("tend1_6", CubeListBuilder.create().texOffs(36, 98).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tend20Data = bodyData.addOrReplaceChild("tend2_0", CubeListBuilder.create().texOffs(40, 98).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-3.0F, 7.0F, 4.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition tend21Data = tend20Data.addOrReplaceChild("tend2_1", CubeListBuilder.create().texOffs(44, 98).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F).texOffs(0, 114).addBox(-1.0F, 1.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tend22Data = tend21Data.addOrReplaceChild("tend2_2", CubeListBuilder.create().texOffs(48, 98).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tend23Data = tend22Data.addOrReplaceChild("tend2_3", CubeListBuilder.create().texOffs(52, 98).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F).texOffs(8, 114).addBox(-1.0F, 1.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tend24Data = tend23Data.addOrReplaceChild("tend2_4", CubeListBuilder.create().texOffs(56, 98).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tend25Data = tend24Data.addOrReplaceChild("tend2_5", CubeListBuilder.create().texOffs(60, 98).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F).texOffs(16, 114).addBox(-1.0F, 1.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tend26Data = tend25Data.addOrReplaceChild("tend2_6", CubeListBuilder.create().texOffs(64, 98).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tend30Data = bodyData.addOrReplaceChild("tend3_0", CubeListBuilder.create().texOffs(68, 98).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(3.0F, 7.0F, 4.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition tend31Data = tend30Data.addOrReplaceChild("tend3_1", CubeListBuilder.create().texOffs(72, 98).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F).texOffs(24, 114).addBox(-1.0F, 1.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tend32Data = tend31Data.addOrReplaceChild("tend3_2", CubeListBuilder.create().texOffs(76, 98).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tend33Data = tend32Data.addOrReplaceChild("tend3_3", CubeListBuilder.create().texOffs(80, 98).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F).texOffs(32, 114).addBox(-1.0F, 1.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tend34Data = tend33Data.addOrReplaceChild("tend3_4", CubeListBuilder.create().texOffs(84, 98).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tend35Data = tend34Data.addOrReplaceChild("tend3_5", CubeListBuilder.create().texOffs(88, 98).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F).texOffs(40, 114).addBox(-1.0F, 1.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tend36Data = tend35Data.addOrReplaceChild("tend3_6", CubeListBuilder.create().texOffs(92, 98).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        return LayerDefinition.create(modelData, 128, 128);
    }

    @Override
    public void setupAnim(AbyssalElderEntity entity, float limbAngle, float limbDistance,
                          float age, float headYaw, float headPitch) {
        float attack = entity.getAggroAnim(age - entity.tickCount); // 0~1, 부드럽게 올라가고 내려감
        float strike = attack;
        float hurt = entity.hurtTime > 0 ? entity.hurtTime / 10.0F : 0.0F;
        float death = Math.min(1.0F, entity.deathTime / 20.0F);
        float swing = this.attackTime;
        float swim = entity.getSwimAnim(age - entity.tickCount);
        float land = entity.getLandAnim(age - entity.tickCount);
        float p2 = entity.getPhaseAnim(age - entity.tickCount);
        float laser = entity.getSparkAnim(age - entity.tickCount);
        float fz = entity.getFrenzyAnim(age - entity.tickCount);
        float stg = entity.getStaggerAnim(age - entity.tickCount);
        float bt = entity.getFxT(3, age - entity.tickCount);
        float dt = entity.getFxT(0, age - entity.tickCount);
        float st = entity.getFxT(1, age - entity.tickCount);
        float rt = entity.getFxT(2, age - entity.tickCount);
        float DW = Curve.ease(dt, 0F,0F, 13F,1F, 16F,0.2F, 30F,0F);
        float DS = Curve.ease(dt, 14F,0F, 17F,1F, 29F,1F, 36F,0F);
        float RO = Curve.ease(rt, 0F,0F, 6F,1F, 42F,1F, 52F,0F);
        float SW = Curve.ease(st, 0F,0F, 10F,1F, 12F,0.4F, 22F,0F);
        float SH = Curve.ease(st, 10F,0F, 12F,1F, 22F,0F);
        float BI = Curve.ease(bt, 0F,0F, 3F,1F, 7F,0F);
        float FS = fz*Math.abs(Mth.sin(age*0.6F));
        float MAW = Math.min(1.25F, 0.06F+laser*0.75F+SW*0.5F+SH*1.1F+DS*0.9F+RO*1.25F+FS*0.7F+BI*1.2F+stg*0.5F+attack*0.1F+death*0.6F+p2*0.1F+Mth.sin(age*0.09F)*0.04F);
        float SPX = Math.max(0.3F, 1.0F+laser*0.3F+SW*0.35F+RO*0.45F+p2*0.15F+fz*0.3F-DS*0.55F-DW*0.3F-swim*0.25F-stg*0.5F-death*0.5F);
        float AMP = 0.3F+swim*0.7F;
        float tw = Math.max(0.0F, Mth.sin(age*0.04F)-0.9F)*10.0F;
        this.body.xRot = headPitch*0.0175F+DW*0.18F-DS*0.12F+SH*-0.15F+Mth.sin(age*0.05F)*0.03F+land*Mth.sin(age*0.9F)*0.15F+stg*0.25F;
        this.body.zRot = death*0.9F+land*0.5F+Mth.sin(age*3.1F)*RO*0.06F+Mth.sin(age*2.3F)*laser*0.02F+tw*0.04F+Mth.sin(age*1.9F)*fz*0.08F+stg*0.45F;
        this.body.yRot = Mth.sin(age*2.7F)*hurt*0.12F+Mth.sin(age*1.9F)*DS*0.06F;
        this.body.y = 12.0F+Mth.sin(age*0.07F)*0.6F+death*5.0F+land*2.0F;
        this.body.z = DW*2.5F-DS*3.0F;
        this.body.xScale = 1.0F+RO*Mth.sin(age*1.7F)*0.04F+Mth.sin(age*0.1F)*0.015F;
        this.body.yScale = 1.0F+RO*Mth.sin(age*1.7F+1.5F)*0.04F+Mth.sin(age*0.1F)*0.015F;
        this.body.zScale = 1.0F+RO*Mth.sin(age*1.7F)*0.04F+Mth.sin(age*0.1F)*0.015F;
        this.ridge0.xRot = Mth.sin(age*0.1F-0F)*0.05F+RO*0.25F;
        this.ridge1.xRot = Mth.sin(age*0.1F-1F)*0.05F+RO*0.25F;
        this.ridge2.xRot = Mth.sin(age*0.1F-2F)*0.05F+RO*0.25F;
        this.shroom0.zRot = Mth.sin(age*0.12F+0F)*0.08F+RO*Mth.sin(age*2.0F+0F)*0.15F;
        this.shroom1.zRot = Mth.sin(age*0.12F+1F)*0.08F+RO*Mth.sin(age*2.0F+1F)*0.15F;
        this.shroom2.zRot = Mth.sin(age*0.12F+2F)*0.08F+RO*Mth.sin(age*2.0F+2F)*0.15F;
        this.maw00.xRot = -(MAW*0.95F)+Mth.sin(age*0.09F+0F)*0.02F;
        this.maw01.xRot = -(MAW*0.55F)+0.15F;
        this.maw0T.xRot = -MAW*0.3F;
        this.maw10.xRot = -(MAW*0.95F)+Mth.sin(age*0.09F+1F)*0.02F;
        this.maw11.xRot = -(MAW*0.55F)+0.15F;
        this.maw1T.xRot = -MAW*0.3F;
        this.maw20.xRot = -(MAW*0.95F)+Mth.sin(age*0.09F+2F)*0.02F;
        this.maw21.xRot = -(MAW*0.55F)+0.15F;
        this.maw2T.xRot = -MAW*0.3F;
        this.maw30.xRot = -(MAW*0.95F)+Mth.sin(age*0.09F+3F)*0.02F;
        this.maw31.xRot = -(MAW*0.55F)+0.15F;
        this.maw3T.xRot = -MAW*0.3F;
        this.throat.xScale = 1.0F+laser*0.15F*Math.abs(Mth.sin(age*0.9F))+SW*0.45F+SH*0.3F+RO*0.2F;
        this.throat.yScale = 1.0F+laser*0.15F*Math.abs(Mth.sin(age*0.9F))+SW*0.45F+SH*0.3F+RO*0.2F;
        this.throat.z = -8.5F+laser*0.6F-SH*1.0F;
        this.spine00.yScale = SPX;
        this.spine00.xRot = Mth.sin(age*3.3F+0.0F)*(laser*0.05F+RO*0.12F)+DW*0.35F+DS*0.6F+swim*0.25F;
        this.spine01.xRot = 0.1F+Mth.sin(age*0.13F+0F)*0.1F+DS*0.3F-RO*0.1F;
        this.spine02.xRot = 0.15F+Mth.sin(age*0.13F+-0.8F)*0.12F+DS*0.2F;
        this.spine10.yScale = SPX;
        this.spine10.xRot = Mth.sin(age*3.3F+1.3F)*(laser*0.05F+RO*0.12F)+DW*0.35F+DS*0.6F+swim*0.25F;
        this.spine11.xRot = 0.1F+Mth.sin(age*0.13F+1F)*0.1F+DS*0.3F-RO*0.1F;
        this.spine12.xRot = 0.15F+Mth.sin(age*0.13F+0.2F)*0.12F+DS*0.2F;
        this.spine20.yScale = SPX;
        this.spine20.xRot = Mth.sin(age*3.3F+2.6F)*(laser*0.05F+RO*0.12F)+DW*0.35F+DS*0.6F+swim*0.25F;
        this.spine21.xRot = 0.1F+Mth.sin(age*0.13F+2F)*0.1F+DS*0.3F-RO*0.1F;
        this.spine22.xRot = 0.15F+Mth.sin(age*0.13F+1.2F)*0.12F+DS*0.2F;
        this.spine30.yScale = SPX;
        this.spine30.xRot = Mth.sin(age*3.3F+3.9F)*(laser*0.05F+RO*0.12F)+DW*0.35F+DS*0.6F+swim*0.25F;
        this.spine31.xRot = 0.1F+Mth.sin(age*0.13F+3F)*0.1F+DS*0.3F-RO*0.1F;
        this.spine32.xRot = 0.15F+Mth.sin(age*0.13F+2.2F)*0.12F+DS*0.2F;
        this.spine40.yScale = SPX;
        this.spine40.xRot = Mth.sin(age*3.3F+5.2F)*(laser*0.05F+RO*0.12F)+DW*0.35F+DS*0.6F+swim*0.25F;
        this.spine41.xRot = 0.1F+Mth.sin(age*0.13F+4F)*0.1F+DS*0.3F-RO*0.1F;
        this.spine42.xRot = 0.15F+Mth.sin(age*0.13F+3.2F)*0.12F+DS*0.2F;
        this.spine50.yScale = SPX;
        this.spine50.xRot = Mth.sin(age*3.3F+6.5F)*(laser*0.05F+RO*0.12F)+DW*0.35F+DS*0.6F+swim*0.25F;
        this.spine51.xRot = 0.1F+Mth.sin(age*0.13F+5F)*0.1F+DS*0.3F-RO*0.1F;
        this.spine52.xRot = 0.15F+Mth.sin(age*0.13F+4.2F)*0.12F+DS*0.2F;
        this.spine60.yScale = SPX;
        this.spine60.xRot = Mth.sin(age*3.3F+7.8F)*(laser*0.05F+RO*0.12F)+DW*0.35F+DS*0.6F+swim*0.25F;
        this.spine61.xRot = 0.1F+Mth.sin(age*0.13F+6F)*0.1F+DS*0.3F-RO*0.1F;
        this.spine62.xRot = 0.15F+Mth.sin(age*0.13F+5.2F)*0.12F+DS*0.2F;
        this.spine70.yScale = SPX;
        this.spine70.xRot = Mth.sin(age*3.3F+9.1F)*(laser*0.05F+RO*0.12F)+DW*0.35F+DS*0.6F+swim*0.25F;
        this.spine71.xRot = 0.1F+Mth.sin(age*0.13F+7F)*0.1F+DS*0.3F-RO*0.1F;
        this.spine72.xRot = 0.15F+Mth.sin(age*0.13F+6.2F)*0.12F+DS*0.2F;
        this.spine80.yScale = SPX;
        this.spine80.xRot = Mth.sin(age*3.3F+10.4F)*(laser*0.05F+RO*0.12F)+DW*0.35F+DS*0.6F+swim*0.25F;
        this.spine81.xRot = 0.1F+Mth.sin(age*0.13F+8F)*0.1F+DS*0.3F-RO*0.1F;
        this.spine82.xRot = 0.15F+Mth.sin(age*0.13F+7.2F)*0.12F+DS*0.2F;
        this.spine90.yScale = SPX;
        this.spine90.xRot = Mth.sin(age*3.3F+11.7F)*(laser*0.05F+RO*0.12F)+DW*0.35F+DS*0.6F+swim*0.25F;
        this.spine91.xRot = 0.1F+Mth.sin(age*0.13F+9F)*0.1F+DS*0.3F-RO*0.1F;
        this.spine92.xRot = 0.15F+Mth.sin(age*0.13F+8.2F)*0.12F+DS*0.2F;
        this.spine100.yScale = SPX;
        this.spine100.xRot = Mth.sin(age*3.3F+13.0F)*(laser*0.05F+RO*0.12F)+DW*0.35F+DS*0.6F+swim*0.25F;
        this.spine101.xRot = 0.1F+Mth.sin(age*0.13F+10F)*0.1F+DS*0.3F-RO*0.1F;
        this.spine102.xRot = 0.15F+Mth.sin(age*0.13F+9.2F)*0.12F+DS*0.2F;
        this.spine110.yScale = SPX;
        this.spine110.xRot = Mth.sin(age*3.3F+14.3F)*(laser*0.05F+RO*0.12F)+DW*0.35F+DS*0.6F+swim*0.25F;
        this.spine111.xRot = 0.1F+Mth.sin(age*0.13F+11F)*0.1F+DS*0.3F-RO*0.1F;
        this.spine112.xRot = 0.15F+Mth.sin(age*0.13F+10.2F)*0.12F+DS*0.2F;
        this.tail0.yRot = Mth.sin(age*0.33F-0.00F)*0.07F*AMP+Mth.sin(age*1.7F-0.0F)*(DS+fz*0.8F)*0.12F+Mth.sin(age*2.7F-0.0F)*hurt*0.15F;
        this.tail0.xRot = DW*0.22F+land*Mth.sin(age*1.1F-0.0F)*0.35F+Mth.sin(age*0.21F-0.0F)*0.03F;
        this.tail1.yRot = Mth.sin(age*0.33F-0.75F)*0.12F*AMP+Mth.sin(age*1.7F-0.6F)*(DS+fz*0.8F)*0.17F+Mth.sin(age*2.7F-0.5F)*hurt*0.15F;
        this.tail1.xRot = DW*0.25F+land*Mth.sin(age*1.1F-0.6F)*0.35F+Mth.sin(age*0.21F-0.5F)*0.03F;
        this.tail2.yRot = Mth.sin(age*0.33F-1.50F)*0.17F*AMP+Mth.sin(age*1.7F-1.2F)*(DS+fz*0.8F)*0.22F+Mth.sin(age*2.7F-1.0F)*hurt*0.15F;
        this.tail2.xRot = DW*0.28F+land*Mth.sin(age*1.1F-1.2F)*0.35F+Mth.sin(age*0.21F-1.0F)*0.03F;
        this.tail3.yRot = Mth.sin(age*0.33F-2.25F)*0.22F*AMP+Mth.sin(age*1.7F-1.8F)*(DS+fz*0.8F)*0.27F+Mth.sin(age*2.7F-1.5F)*hurt*0.15F;
        this.tail3.xRot = DW*0.31F+land*Mth.sin(age*1.1F-1.8F)*0.35F+Mth.sin(age*0.21F-1.5F)*0.03F;
        this.tail4.yRot = Mth.sin(age*0.33F-3.00F)*0.27F*AMP+Mth.sin(age*1.7F-2.4F)*(DS+fz*0.8F)*0.32F+Mth.sin(age*2.7F-2.0F)*hurt*0.15F;
        this.tail4.xRot = DW*0.34F+land*Mth.sin(age*1.1F-2.4F)*0.35F+Mth.sin(age*0.21F-2.0F)*0.03F;
        this.fluke.yRot = Mth.sin(age*0.33F-4.0F)*0.35F*AMP+Mth.sin(age*1.7F-3.0F)*DS*0.4F;
        this.flukeL.yRot = 0.3F+Mth.sin(age*0.33F-4.2F)*0.08F;
        this.flukeR.yRot = -0.3F-Mth.sin(age*0.33F-4.2F)*0.08F;
        this.finl0.zRot = 1F*(-1.1F-Mth.sin(age*0.33F+0.5F)*0.25F*AMP+DS*0.8F+DW*0.3F-RO*0.3F);
        this.finl1.zRot = 1F*(-0.2F-Mth.sin(age*0.33F-0.2F)*0.25F*AMP+DS*0.3F);
        this.finl0.xRot = 0.3F+DS*0.6F+swim*0.2F;
        this.finr0.zRot = -1F*(-1.1F-Mth.sin(age*0.33F+0.5F)*0.25F*AMP+DS*0.8F+DW*0.3F-RO*0.3F);
        this.finr1.zRot = -1F*(-0.2F-Mth.sin(age*0.33F-0.2F)*0.25F*AMP+DS*0.3F);
        this.finr0.xRot = 0.3F+DS*0.6F+swim*0.2F;
        this.tend00.xRot = 0.15F+swim*0.7F+DS*0.9F+Mth.sin(age*0.08F+0.0F)*0.15F;
        this.tend01.xRot = Mth.sin(age*0.1F-0.6F+0.0F)*0.2F+DS*0.08F;
        this.tend01.zRot = Mth.sin(age*0.08F-0.5F+0.0F)*0.12F+RO*Mth.sin(age*2.0F-1F)*0.15F;
        this.tend02.xRot = Mth.sin(age*0.1F-1.2F+0.0F)*0.2F+DS*0.08F;
        this.tend02.zRot = Mth.sin(age*0.08F-1.0F+0.0F)*0.12F+RO*Mth.sin(age*2.0F-2F)*0.15F;
        this.tend03.xRot = Mth.sin(age*0.1F-1.8F+0.0F)*0.2F+DS*0.08F;
        this.tend03.zRot = Mth.sin(age*0.08F-1.5F+0.0F)*0.12F+RO*Mth.sin(age*2.0F-3F)*0.15F;
        this.tend04.xRot = Mth.sin(age*0.1F-2.4F+0.0F)*0.2F+DS*0.08F;
        this.tend04.zRot = Mth.sin(age*0.08F-2.0F+0.0F)*0.12F+RO*Mth.sin(age*2.0F-4F)*0.15F;
        this.tend05.xRot = Mth.sin(age*0.1F-3.0F+0.0F)*0.2F+DS*0.08F;
        this.tend05.zRot = Mth.sin(age*0.08F-2.5F+0.0F)*0.12F+RO*Mth.sin(age*2.0F-5F)*0.15F;
        this.tend06.xRot = Mth.sin(age*0.1F-3.6F+0.0F)*0.2F+DS*0.08F;
        this.tend06.zRot = Mth.sin(age*0.08F-3.0F+0.0F)*0.12F+RO*Mth.sin(age*2.0F-6F)*0.15F;
        this.tend10.xRot = 0.15F+swim*0.7F+DS*0.9F+Mth.sin(age*0.08F+1.7F)*0.15F;
        this.tend11.xRot = Mth.sin(age*0.1F-0.6F+1.7F)*0.2F+DS*0.08F;
        this.tend11.zRot = Mth.sin(age*0.08F-0.5F+1.7F)*0.12F+RO*Mth.sin(age*2.0F-1F)*0.15F;
        this.tend12.xRot = Mth.sin(age*0.1F-1.2F+1.7F)*0.2F+DS*0.08F;
        this.tend12.zRot = Mth.sin(age*0.08F-1.0F+1.7F)*0.12F+RO*Mth.sin(age*2.0F-2F)*0.15F;
        this.tend13.xRot = Mth.sin(age*0.1F-1.8F+1.7F)*0.2F+DS*0.08F;
        this.tend13.zRot = Mth.sin(age*0.08F-1.5F+1.7F)*0.12F+RO*Mth.sin(age*2.0F-3F)*0.15F;
        this.tend14.xRot = Mth.sin(age*0.1F-2.4F+1.7F)*0.2F+DS*0.08F;
        this.tend14.zRot = Mth.sin(age*0.08F-2.0F+1.7F)*0.12F+RO*Mth.sin(age*2.0F-4F)*0.15F;
        this.tend15.xRot = Mth.sin(age*0.1F-3.0F+1.7F)*0.2F+DS*0.08F;
        this.tend15.zRot = Mth.sin(age*0.08F-2.5F+1.7F)*0.12F+RO*Mth.sin(age*2.0F-5F)*0.15F;
        this.tend16.xRot = Mth.sin(age*0.1F-3.6F+1.7F)*0.2F+DS*0.08F;
        this.tend16.zRot = Mth.sin(age*0.08F-3.0F+1.7F)*0.12F+RO*Mth.sin(age*2.0F-6F)*0.15F;
        this.tend20.xRot = 0.15F+swim*0.7F+DS*0.9F+Mth.sin(age*0.08F+3.4F)*0.15F;
        this.tend21.xRot = Mth.sin(age*0.1F-0.6F+3.4F)*0.2F+DS*0.08F;
        this.tend21.zRot = Mth.sin(age*0.08F-0.5F+3.4F)*0.12F+RO*Mth.sin(age*2.0F-1F)*0.15F;
        this.tend22.xRot = Mth.sin(age*0.1F-1.2F+3.4F)*0.2F+DS*0.08F;
        this.tend22.zRot = Mth.sin(age*0.08F-1.0F+3.4F)*0.12F+RO*Mth.sin(age*2.0F-2F)*0.15F;
        this.tend23.xRot = Mth.sin(age*0.1F-1.8F+3.4F)*0.2F+DS*0.08F;
        this.tend23.zRot = Mth.sin(age*0.08F-1.5F+3.4F)*0.12F+RO*Mth.sin(age*2.0F-3F)*0.15F;
        this.tend24.xRot = Mth.sin(age*0.1F-2.4F+3.4F)*0.2F+DS*0.08F;
        this.tend24.zRot = Mth.sin(age*0.08F-2.0F+3.4F)*0.12F+RO*Mth.sin(age*2.0F-4F)*0.15F;
        this.tend25.xRot = Mth.sin(age*0.1F-3.0F+3.4F)*0.2F+DS*0.08F;
        this.tend25.zRot = Mth.sin(age*0.08F-2.5F+3.4F)*0.12F+RO*Mth.sin(age*2.0F-5F)*0.15F;
        this.tend26.xRot = Mth.sin(age*0.1F-3.6F+3.4F)*0.2F+DS*0.08F;
        this.tend26.zRot = Mth.sin(age*0.08F-3.0F+3.4F)*0.12F+RO*Mth.sin(age*2.0F-6F)*0.15F;
        this.tend30.xRot = 0.15F+swim*0.7F+DS*0.9F+Mth.sin(age*0.08F+5.1F)*0.15F;
        this.tend31.xRot = Mth.sin(age*0.1F-0.6F+5.1F)*0.2F+DS*0.08F;
        this.tend31.zRot = Mth.sin(age*0.08F-0.5F+5.1F)*0.12F+RO*Mth.sin(age*2.0F-1F)*0.15F;
        this.tend32.xRot = Mth.sin(age*0.1F-1.2F+5.1F)*0.2F+DS*0.08F;
        this.tend32.zRot = Mth.sin(age*0.08F-1.0F+5.1F)*0.12F+RO*Mth.sin(age*2.0F-2F)*0.15F;
        this.tend33.xRot = Mth.sin(age*0.1F-1.8F+5.1F)*0.2F+DS*0.08F;
        this.tend33.zRot = Mth.sin(age*0.08F-1.5F+5.1F)*0.12F+RO*Mth.sin(age*2.0F-3F)*0.15F;
        this.tend34.xRot = Mth.sin(age*0.1F-2.4F+5.1F)*0.2F+DS*0.08F;
        this.tend34.zRot = Mth.sin(age*0.08F-2.0F+5.1F)*0.12F+RO*Mth.sin(age*2.0F-4F)*0.15F;
        this.tend35.xRot = Mth.sin(age*0.1F-3.0F+5.1F)*0.2F+DS*0.08F;
        this.tend35.zRot = Mth.sin(age*0.08F-2.5F+5.1F)*0.12F+RO*Mth.sin(age*2.0F-5F)*0.15F;
        this.tend36.xRot = Mth.sin(age*0.1F-3.6F+5.1F)*0.2F+DS*0.08F;
        this.tend36.zRot = Mth.sin(age*0.08F-3.0F+5.1F)*0.12F+RO*Mth.sin(age*2.0F-6F)*0.15F;
    }

    @Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        this.root.render(matrices, vertices, light, overlay, color);
    }
}
