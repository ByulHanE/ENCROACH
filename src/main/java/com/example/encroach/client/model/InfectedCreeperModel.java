package com.example.encroach.client.model;

import com.example.encroach.entity.infected.InfectedCreeperEntity;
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
 * 감염 크리퍼 모델 (텍스처 64x128).
 * Blockbench 에서 "Java Entity (Mojang mappings)"로 내보낸 코드의 createBodyLayer() 로
 * 교체할 수 있습니다. 부위 이름을 똑같이 맞추면 아래 애니메이션(setupAnim)도 그대로 작동합니다.
 */
public class InfectedCreeperModel extends EntityModel<InfectedCreeperEntity> {
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart mouth;
    private final ModelPart anem01;
    private final ModelPart anem02;
    private final ModelPart anem03;
    private final ModelPart anem04;
    private final ModelPart anem11;
    private final ModelPart anem12;
    private final ModelPart anem13;
    private final ModelPart anem14;
    private final ModelPart anem15;
    private final ModelPart anem21;
    private final ModelPart anem22;
    private final ModelPart anem23;
    private final ModelPart anem24;
    private final ModelPart anem31;
    private final ModelPart anem32;
    private final ModelPart anem33;
    private final ModelPart anem34;
    private final ModelPart anem35;
    private final ModelPart anem41;
    private final ModelPart anem42;
    private final ModelPart anem43;
    private final ModelPart anem44;
    private final ModelPart anem51;
    private final ModelPart anem52;
    private final ModelPart anem53;
    private final ModelPart anem54;
    private final ModelPart anem55;
    private final ModelPart anem61;
    private final ModelPart anem62;
    private final ModelPart anem63;
    private final ModelPart anem64;
    private final ModelPart anem71;
    private final ModelPart anem72;
    private final ModelPart anem73;
    private final ModelPart anem74;
    private final ModelPart anem75;
    private final ModelPart anem81;
    private final ModelPart anem82;
    private final ModelPart anem83;
    private final ModelPart anem84;
    private final ModelPart anem151;
    private final ModelPart anem152;
    private final ModelPart anem153;
    private final ModelPart anem154;
    private final ModelPart anem155;
    private final ModelPart body;
    private final ModelPart sac;
    private final ModelPart sacSide;
    private final ModelPart spine0;
    private final ModelPart spine1;
    private final ModelPart spine2;
    private final ModelPart spine3;
    private final ModelPart spine4;
    private final ModelPart spine5;
    private final ModelPart spine6;
    private final ModelPart spine7;
    private final ModelPart spine8;
    private final ModelPart spine9;
    private final ModelPart spine10;
    private final ModelPart spine11;
    private final ModelPart back01;
    private final ModelPart back02;
    private final ModelPart back03;
    private final ModelPart back04;
    private final ModelPart back05;
    private final ModelPart back06;
    private final ModelPart back07;
    private final ModelPart back08;
    private final ModelPart back11;
    private final ModelPart back12;
    private final ModelPart back13;
    private final ModelPart back14;
    private final ModelPart back15;
    private final ModelPart back16;
    private final ModelPart back17;
    private final ModelPart back18;
    private final ModelPart back21;
    private final ModelPart back22;
    private final ModelPart back23;
    private final ModelPart back24;
    private final ModelPart back25;
    private final ModelPart back26;
    private final ModelPart back27;
    private final ModelPart back28;
    private final ModelPart back29;
    private final ModelPart back31;
    private final ModelPart back32;
    private final ModelPart back33;
    private final ModelPart back34;
    private final ModelPart back35;
    private final ModelPart back36;
    private final ModelPart back37;
    private final ModelPart back41;
    private final ModelPart back42;
    private final ModelPart back43;
    private final ModelPart back44;
    private final ModelPart back45;
    private final ModelPart back46;
    private final ModelPart back51;
    private final ModelPart back52;
    private final ModelPart back53;
    private final ModelPart back54;
    private final ModelPart back55;
    private final ModelPart back56;
    private final ModelPart back61;
    private final ModelPart back62;
    private final ModelPart back63;
    private final ModelPart back64;
    private final ModelPart back65;
    private final ModelPart back71;
    private final ModelPart back72;
    private final ModelPart back73;
    private final ModelPart back74;
    private final ModelPart back75;
    private final ModelPart rightHindLeg;
    private final ModelPart rightHindLegCoral01;
    private final ModelPart rightHindLegCoral02;
    private final ModelPart rightHindLegCoral03;
    private final ModelPart rightHindLegCoral11;
    private final ModelPart rightHindLegCoral12;
    private final ModelPart rightHindLegCoral13;
    private final ModelPart leftHindLeg;
    private final ModelPart leftHindLegCoral01;
    private final ModelPart leftHindLegCoral02;
    private final ModelPart leftHindLegCoral03;
    private final ModelPart leftHindLegCoral11;
    private final ModelPart leftHindLegCoral12;
    private final ModelPart leftHindLegCoral13;
    private final ModelPart rightFrontLeg;
    private final ModelPart rightFrontLegCoral01;
    private final ModelPart rightFrontLegCoral02;
    private final ModelPart rightFrontLegCoral03;
    private final ModelPart rightFrontLegCoral11;
    private final ModelPart rightFrontLegCoral12;
    private final ModelPart rightFrontLegCoral13;
    private final ModelPart leftFrontLeg;
    private final ModelPart leftFrontLegCoral01;
    private final ModelPart leftFrontLegCoral02;
    private final ModelPart leftFrontLegCoral03;
    private final ModelPart leftFrontLegCoral11;
    private final ModelPart leftFrontLegCoral12;
    private final ModelPart leftFrontLegCoral13;

    public InfectedCreeperModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.mouth = this.head.getChild("mouth");
        this.anem01 = this.head.getChild("anem_01");
        this.anem02 = this.anem01.getChild("anem_02");
        this.anem03 = this.anem02.getChild("anem_03");
        this.anem04 = this.anem03.getChild("anem_04");
        this.anem11 = this.head.getChild("anem_11");
        this.anem12 = this.anem11.getChild("anem_12");
        this.anem13 = this.anem12.getChild("anem_13");
        this.anem14 = this.anem13.getChild("anem_14");
        this.anem15 = this.anem14.getChild("anem_15");
        this.anem21 = this.head.getChild("anem_21");
        this.anem22 = this.anem21.getChild("anem_22");
        this.anem23 = this.anem22.getChild("anem_23");
        this.anem24 = this.anem23.getChild("anem_24");
        this.anem31 = this.head.getChild("anem_31");
        this.anem32 = this.anem31.getChild("anem_32");
        this.anem33 = this.anem32.getChild("anem_33");
        this.anem34 = this.anem33.getChild("anem_34");
        this.anem35 = this.anem34.getChild("anem_35");
        this.anem41 = this.head.getChild("anem_41");
        this.anem42 = this.anem41.getChild("anem_42");
        this.anem43 = this.anem42.getChild("anem_43");
        this.anem44 = this.anem43.getChild("anem_44");
        this.anem51 = this.head.getChild("anem_51");
        this.anem52 = this.anem51.getChild("anem_52");
        this.anem53 = this.anem52.getChild("anem_53");
        this.anem54 = this.anem53.getChild("anem_54");
        this.anem55 = this.anem54.getChild("anem_55");
        this.anem61 = this.head.getChild("anem_61");
        this.anem62 = this.anem61.getChild("anem_62");
        this.anem63 = this.anem62.getChild("anem_63");
        this.anem64 = this.anem63.getChild("anem_64");
        this.anem71 = this.head.getChild("anem_71");
        this.anem72 = this.anem71.getChild("anem_72");
        this.anem73 = this.anem72.getChild("anem_73");
        this.anem74 = this.anem73.getChild("anem_74");
        this.anem75 = this.anem74.getChild("anem_75");
        this.anem81 = this.head.getChild("anem_81");
        this.anem82 = this.anem81.getChild("anem_82");
        this.anem83 = this.anem82.getChild("anem_83");
        this.anem84 = this.anem83.getChild("anem_84");
        this.anem151 = this.head.getChild("anem_151");
        this.anem152 = this.anem151.getChild("anem_152");
        this.anem153 = this.anem152.getChild("anem_153");
        this.anem154 = this.anem153.getChild("anem_154");
        this.anem155 = this.anem154.getChild("anem_155");
        this.body = root.getChild("body");
        this.sac = this.body.getChild("sac");
        this.sacSide = this.body.getChild("sac_side");
        this.spine0 = this.body.getChild("spine_0");
        this.spine1 = this.body.getChild("spine_1");
        this.spine2 = this.body.getChild("spine_2");
        this.spine3 = this.body.getChild("spine_3");
        this.spine4 = this.body.getChild("spine_4");
        this.spine5 = this.body.getChild("spine_5");
        this.spine6 = this.body.getChild("spine_6");
        this.spine7 = this.body.getChild("spine_7");
        this.spine8 = this.body.getChild("spine_8");
        this.spine9 = this.body.getChild("spine_9");
        this.spine10 = this.body.getChild("spine_10");
        this.spine11 = this.body.getChild("spine_11");
        this.back01 = this.body.getChild("back_01");
        this.back02 = this.back01.getChild("back_02");
        this.back03 = this.back02.getChild("back_03");
        this.back04 = this.back03.getChild("back_04");
        this.back05 = this.back04.getChild("back_05");
        this.back06 = this.back05.getChild("back_06");
        this.back07 = this.back06.getChild("back_07");
        this.back08 = this.back07.getChild("back_08");
        this.back11 = this.body.getChild("back_11");
        this.back12 = this.back11.getChild("back_12");
        this.back13 = this.back12.getChild("back_13");
        this.back14 = this.back13.getChild("back_14");
        this.back15 = this.back14.getChild("back_15");
        this.back16 = this.back15.getChild("back_16");
        this.back17 = this.back16.getChild("back_17");
        this.back18 = this.back17.getChild("back_18");
        this.back21 = this.body.getChild("back_21");
        this.back22 = this.back21.getChild("back_22");
        this.back23 = this.back22.getChild("back_23");
        this.back24 = this.back23.getChild("back_24");
        this.back25 = this.back24.getChild("back_25");
        this.back26 = this.back25.getChild("back_26");
        this.back27 = this.back26.getChild("back_27");
        this.back28 = this.back27.getChild("back_28");
        this.back29 = this.back28.getChild("back_29");
        this.back31 = this.body.getChild("back_31");
        this.back32 = this.back31.getChild("back_32");
        this.back33 = this.back32.getChild("back_33");
        this.back34 = this.back33.getChild("back_34");
        this.back35 = this.back34.getChild("back_35");
        this.back36 = this.back35.getChild("back_36");
        this.back37 = this.back36.getChild("back_37");
        this.back41 = this.body.getChild("back_41");
        this.back42 = this.back41.getChild("back_42");
        this.back43 = this.back42.getChild("back_43");
        this.back44 = this.back43.getChild("back_44");
        this.back45 = this.back44.getChild("back_45");
        this.back46 = this.back45.getChild("back_46");
        this.back51 = this.body.getChild("back_51");
        this.back52 = this.back51.getChild("back_52");
        this.back53 = this.back52.getChild("back_53");
        this.back54 = this.back53.getChild("back_54");
        this.back55 = this.back54.getChild("back_55");
        this.back56 = this.back55.getChild("back_56");
        this.back61 = this.body.getChild("back_61");
        this.back62 = this.back61.getChild("back_62");
        this.back63 = this.back62.getChild("back_63");
        this.back64 = this.back63.getChild("back_64");
        this.back65 = this.back64.getChild("back_65");
        this.back71 = this.body.getChild("back_71");
        this.back72 = this.back71.getChild("back_72");
        this.back73 = this.back72.getChild("back_73");
        this.back74 = this.back73.getChild("back_74");
        this.back75 = this.back74.getChild("back_75");
        this.rightHindLeg = root.getChild("right_hind_leg");
        this.rightHindLegCoral01 = this.rightHindLeg.getChild("right_hind_leg_coral_01");
        this.rightHindLegCoral02 = this.rightHindLegCoral01.getChild("right_hind_leg_coral_02");
        this.rightHindLegCoral03 = this.rightHindLegCoral02.getChild("right_hind_leg_coral_03");
        this.rightHindLegCoral11 = this.rightHindLeg.getChild("right_hind_leg_coral_11");
        this.rightHindLegCoral12 = this.rightHindLegCoral11.getChild("right_hind_leg_coral_12");
        this.rightHindLegCoral13 = this.rightHindLegCoral12.getChild("right_hind_leg_coral_13");
        this.leftHindLeg = root.getChild("left_hind_leg");
        this.leftHindLegCoral01 = this.leftHindLeg.getChild("left_hind_leg_coral_01");
        this.leftHindLegCoral02 = this.leftHindLegCoral01.getChild("left_hind_leg_coral_02");
        this.leftHindLegCoral03 = this.leftHindLegCoral02.getChild("left_hind_leg_coral_03");
        this.leftHindLegCoral11 = this.leftHindLeg.getChild("left_hind_leg_coral_11");
        this.leftHindLegCoral12 = this.leftHindLegCoral11.getChild("left_hind_leg_coral_12");
        this.leftHindLegCoral13 = this.leftHindLegCoral12.getChild("left_hind_leg_coral_13");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.rightFrontLegCoral01 = this.rightFrontLeg.getChild("right_front_leg_coral_01");
        this.rightFrontLegCoral02 = this.rightFrontLegCoral01.getChild("right_front_leg_coral_02");
        this.rightFrontLegCoral03 = this.rightFrontLegCoral02.getChild("right_front_leg_coral_03");
        this.rightFrontLegCoral11 = this.rightFrontLeg.getChild("right_front_leg_coral_11");
        this.rightFrontLegCoral12 = this.rightFrontLegCoral11.getChild("right_front_leg_coral_12");
        this.rightFrontLegCoral13 = this.rightFrontLegCoral12.getChild("right_front_leg_coral_13");
        this.leftFrontLeg = root.getChild("left_front_leg");
        this.leftFrontLegCoral01 = this.leftFrontLeg.getChild("left_front_leg_coral_01");
        this.leftFrontLegCoral02 = this.leftFrontLegCoral01.getChild("left_front_leg_coral_02");
        this.leftFrontLegCoral03 = this.leftFrontLegCoral02.getChild("left_front_leg_coral_03");
        this.leftFrontLegCoral11 = this.leftFrontLeg.getChild("left_front_leg_coral_11");
        this.leftFrontLegCoral12 = this.leftFrontLegCoral11.getChild("left_front_leg_coral_12");
        this.leftFrontLegCoral13 = this.leftFrontLegCoral12.getChild("left_front_leg_coral_13");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition r = modelData.getRoot();
        PartDefinition headData = r.addOrReplaceChild("head", CubeListBuilder.create().texOffs(28, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition mouthData = headData.addOrReplaceChild("mouth", CubeListBuilder.create().texOffs(34, 71).addBox(-3.5F, -3.0F, -1.6F, 7.0F, 5.5F, 1.8F).texOffs(50, 71).addBox(-2.6F, -2.2F, -2.3F, 5.2F, 3.8F, 0.8F),
                PartPose.offsetAndRotation(0.0F, -0.6F, -4.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition anem01Data = headData.addOrReplaceChild("anem_01", CubeListBuilder.create().texOffs(32, 88).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(2.9F, -0.1F, -5.0F, -0.42F, 0.00F, -1.37F));
        PartDefinition anem02Data = anem01Data.addOrReplaceChild("anem_02", CubeListBuilder.create().texOffs(20, 106).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition anem03Data = anem02Data.addOrReplaceChild("anem_03", CubeListBuilder.create().texOffs(24, 106).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition anem04Data = anem03Data.addOrReplaceChild("anem_04", CubeListBuilder.create().texOffs(28, 106).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition anem11Data = headData.addOrReplaceChild("anem_11", CubeListBuilder.create().texOffs(40, 88).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(2.5F, 0.7F, -5.0F, -0.42F, 0.00F, -0.98F));
        PartDefinition anem12Data = anem11Data.addOrReplaceChild("anem_12", CubeListBuilder.create().texOffs(48, 88).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition anem13Data = anem12Data.addOrReplaceChild("anem_13", CubeListBuilder.create().texOffs(32, 106).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition anem14Data = anem13Data.addOrReplaceChild("anem_14", CubeListBuilder.create().texOffs(36, 106).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition anem15Data = anem14Data.addOrReplaceChild("anem_15", CubeListBuilder.create().texOffs(40, 106).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition anem21Data = headData.addOrReplaceChild("anem_21", CubeListBuilder.create().texOffs(56, 88).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(1.7F, 1.4F, -5.0F, -0.42F, 0.00F, -0.59F));
        PartDefinition anem22Data = anem21Data.addOrReplaceChild("anem_22", CubeListBuilder.create().texOffs(44, 106).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition anem23Data = anem22Data.addOrReplaceChild("anem_23", CubeListBuilder.create().texOffs(48, 106).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition anem24Data = anem23Data.addOrReplaceChild("anem_24", CubeListBuilder.create().texOffs(52, 106).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition anem31Data = headData.addOrReplaceChild("anem_31", CubeListBuilder.create().texOffs(0, 92).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.6F, 1.8F, -5.0F, -0.42F, 0.00F, -0.19F));
        PartDefinition anem32Data = anem31Data.addOrReplaceChild("anem_32", CubeListBuilder.create().texOffs(8, 92).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition anem33Data = anem32Data.addOrReplaceChild("anem_33", CubeListBuilder.create().texOffs(56, 106).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition anem34Data = anem33Data.addOrReplaceChild("anem_34", CubeListBuilder.create().texOffs(60, 106).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition anem35Data = anem34Data.addOrReplaceChild("anem_35", CubeListBuilder.create().texOffs(0, 109).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition anem41Data = headData.addOrReplaceChild("anem_41", CubeListBuilder.create().texOffs(16, 92).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(-0.6F, 1.8F, -5.0F, -0.42F, 0.00F, 0.20F));
        PartDefinition anem42Data = anem41Data.addOrReplaceChild("anem_42", CubeListBuilder.create().texOffs(4, 109).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition anem43Data = anem42Data.addOrReplaceChild("anem_43", CubeListBuilder.create().texOffs(8, 109).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition anem44Data = anem43Data.addOrReplaceChild("anem_44", CubeListBuilder.create().texOffs(12, 109).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition anem51Data = headData.addOrReplaceChild("anem_51", CubeListBuilder.create().texOffs(24, 92).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(-1.7F, 1.4F, -5.0F, -0.42F, 0.00F, 0.59F));
        PartDefinition anem52Data = anem51Data.addOrReplaceChild("anem_52", CubeListBuilder.create().texOffs(32, 92).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition anem53Data = anem52Data.addOrReplaceChild("anem_53", CubeListBuilder.create().texOffs(16, 109).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition anem54Data = anem53Data.addOrReplaceChild("anem_54", CubeListBuilder.create().texOffs(20, 109).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition anem55Data = anem54Data.addOrReplaceChild("anem_55", CubeListBuilder.create().texOffs(24, 109).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition anem61Data = headData.addOrReplaceChild("anem_61", CubeListBuilder.create().texOffs(40, 92).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(-2.5F, 0.7F, -5.0F, -0.42F, 0.00F, 0.99F));
        PartDefinition anem62Data = anem61Data.addOrReplaceChild("anem_62", CubeListBuilder.create().texOffs(28, 109).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition anem63Data = anem62Data.addOrReplaceChild("anem_63", CubeListBuilder.create().texOffs(32, 109).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition anem64Data = anem63Data.addOrReplaceChild("anem_64", CubeListBuilder.create().texOffs(36, 109).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition anem71Data = headData.addOrReplaceChild("anem_71", CubeListBuilder.create().texOffs(48, 92).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(-2.9F, -0.1F, -5.0F, -0.42F, 0.00F, 1.38F));
        PartDefinition anem72Data = anem71Data.addOrReplaceChild("anem_72", CubeListBuilder.create().texOffs(56, 92).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition anem73Data = anem72Data.addOrReplaceChild("anem_73", CubeListBuilder.create().texOffs(40, 109).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition anem74Data = anem73Data.addOrReplaceChild("anem_74", CubeListBuilder.create().texOffs(44, 109).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition anem75Data = anem74Data.addOrReplaceChild("anem_75", CubeListBuilder.create().texOffs(48, 109).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition anem81Data = headData.addOrReplaceChild("anem_81", CubeListBuilder.create().texOffs(0, 96).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(-2.9F, -1.1F, -5.0F, -0.42F, 0.00F, 1.77F));
        PartDefinition anem82Data = anem81Data.addOrReplaceChild("anem_82", CubeListBuilder.create().texOffs(52, 109).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition anem83Data = anem82Data.addOrReplaceChild("anem_83", CubeListBuilder.create().texOffs(56, 109).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition anem84Data = anem83Data.addOrReplaceChild("anem_84", CubeListBuilder.create().texOffs(60, 109).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, 0.18F, 0.00F, 0.00F));
        PartDefinition anem151Data = headData.addOrReplaceChild("anem_151", CubeListBuilder.create().texOffs(8, 96).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(2.9F, -1.1F, -5.0F, -0.42F, 0.00F, -1.76F));
        PartDefinition anem152Data = anem151Data.addOrReplaceChild("anem_152", CubeListBuilder.create().texOffs(16, 96).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition anem153Data = anem152Data.addOrReplaceChild("anem_153", CubeListBuilder.create().texOffs(0, 112).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition anem154Data = anem153Data.addOrReplaceChild("anem_154", CubeListBuilder.create().texOffs(4, 112).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition anem155Data = anem154Data.addOrReplaceChild("anem_155", CubeListBuilder.create().texOffs(8, 112).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, -0.18F, 0.00F, 0.00F));
        PartDefinition bodyData = r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 17).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F).texOffs(20, 71).addBox(-3.8F, 2.0F, 1.9F, 7.6F, 8.0F, 0.4F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition sacData = bodyData.addOrReplaceChild("sac", CubeListBuilder.create().texOffs(24, 17).addBox(-5.5F, -5.0F, -6.0F, 11.0F, 10.0F, 6.0F).texOffs(0, 0).addBox(-4.5F, -6.0F, -5.5F, 9.0F, 12.0F, 5.0F).texOffs(0, 71).addBox(-4.5F, -4.0F, -7.2F, 9.0F, 8.0F, 1.4F).texOffs(26, 47).addBox(-6.4F, -4.0F, -5.0F, 12.8F, 8.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 7.5F, -2.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition sacSideData = bodyData.addOrReplaceChild("sac_side", CubeListBuilder.create().texOffs(0, 33).addBox(-2.5F, -4.0F, -2.5F, 7.0F, 8.0F, 6.0F).texOffs(26, 33).addBox(-1.5F, -5.0F, -1.5F, 5.0F, 10.0F, 4.0F).texOffs(0, 47).addBox(-1.5F, -3.0F, -3.5F, 5.0F, 6.0F, 8.0F),
                PartPose.offsetAndRotation(3.0F, 8.0F, 3.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition spine0Data = bodyData.addOrReplaceChild("spine_0", CubeListBuilder.create().texOffs(12, 112).addBox(-0.3F, -0.3F, 0.0F, 0.7F, 0.7F, 2.6F),
                PartPose.offsetAndRotation(1.6F, 6.0F, 2.3F, -0.00F, 0.90F, 0.00F));
        PartDefinition spine1Data = bodyData.addOrReplaceChild("spine_1", CubeListBuilder.create().texOffs(48, 96).addBox(-0.3F, -0.3F, 0.0F, 0.7F, 0.7F, 3.2F),
                PartPose.offsetAndRotation(1.4F, 7.1F, 2.3F, -0.45F, 0.78F, 0.00F));
        PartDefinition spine2Data = bodyData.addOrReplaceChild("spine_2", CubeListBuilder.create().texOffs(24, 96).addBox(-0.3F, -0.3F, 0.0F, 0.7F, 0.7F, 3.8F),
                PartPose.offsetAndRotation(0.8F, 7.9F, 2.3F, -0.78F, 0.45F, 0.00F));
        PartDefinition spine3Data = bodyData.addOrReplaceChild("spine_3", CubeListBuilder.create().texOffs(16, 112).addBox(-0.3F, -0.3F, 0.0F, 0.7F, 0.7F, 2.6F),
                PartPose.offsetAndRotation(0.0F, 8.2F, 2.3F, -0.90F, 0.00F, 0.00F));
        PartDefinition spine4Data = bodyData.addOrReplaceChild("spine_4", CubeListBuilder.create().texOffs(54, 96).addBox(-0.3F, -0.3F, 0.0F, 0.7F, 0.7F, 3.2F),
                PartPose.offsetAndRotation(-0.8F, 7.9F, 2.3F, -0.78F, -0.45F, 0.00F));
        PartDefinition spine5Data = bodyData.addOrReplaceChild("spine_5", CubeListBuilder.create().texOffs(30, 96).addBox(-0.3F, -0.3F, 0.0F, 0.7F, 0.7F, 3.8F),
                PartPose.offsetAndRotation(-1.4F, 7.1F, 2.3F, -0.45F, -0.78F, 0.00F));
        PartDefinition spine6Data = bodyData.addOrReplaceChild("spine_6", CubeListBuilder.create().texOffs(20, 112).addBox(-0.3F, -0.3F, 0.0F, 0.7F, 0.7F, 2.6F),
                PartPose.offsetAndRotation(-1.6F, 6.0F, 2.3F, -0.00F, -0.90F, 0.00F));
        PartDefinition spine7Data = bodyData.addOrReplaceChild("spine_7", CubeListBuilder.create().texOffs(0, 100).addBox(-0.3F, -0.3F, 0.0F, 0.7F, 0.7F, 3.2F),
                PartPose.offsetAndRotation(-1.4F, 4.9F, 2.3F, 0.45F, -0.78F, 0.00F));
        PartDefinition spine8Data = bodyData.addOrReplaceChild("spine_8", CubeListBuilder.create().texOffs(36, 96).addBox(-0.3F, -0.3F, 0.0F, 0.7F, 0.7F, 3.8F),
                PartPose.offsetAndRotation(-0.8F, 4.1F, 2.3F, 0.78F, -0.45F, 0.00F));
        PartDefinition spine9Data = bodyData.addOrReplaceChild("spine_9", CubeListBuilder.create().texOffs(24, 112).addBox(-0.3F, -0.3F, 0.0F, 0.7F, 0.7F, 2.6F),
                PartPose.offsetAndRotation(-0.0F, 3.8F, 2.3F, 0.90F, -0.00F, 0.00F));
        PartDefinition spine10Data = bodyData.addOrReplaceChild("spine_10", CubeListBuilder.create().texOffs(6, 100).addBox(-0.3F, -0.3F, 0.0F, 0.7F, 0.7F, 3.2F),
                PartPose.offsetAndRotation(0.8F, 4.1F, 2.3F, 0.78F, 0.45F, 0.00F));
        PartDefinition spine11Data = bodyData.addOrReplaceChild("spine_11", CubeListBuilder.create().texOffs(42, 96).addBox(-0.3F, -0.3F, 0.0F, 0.7F, 0.7F, 3.8F),
                PartPose.offsetAndRotation(1.4F, 4.9F, 2.3F, 0.45F, 0.78F, 0.00F));
        PartDefinition back01Data = bodyData.addOrReplaceChild("back_01", CubeListBuilder.create().texOffs(0, 80).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(-3.0F, 1.0F, 2.2F, 2.60F, 0.00F, 0.90F));
        PartDefinition back02Data = back01Data.addOrReplaceChild("back_02", CubeListBuilder.create().texOffs(8, 80).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back03Data = back02Data.addOrReplaceChild("back_03", CubeListBuilder.create().texOffs(16, 80).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back04Data = back03Data.addOrReplaceChild("back_04", CubeListBuilder.create().texOffs(24, 80).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back05Data = back04Data.addOrReplaceChild("back_05", CubeListBuilder.create().texOffs(12, 100).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back06Data = back05Data.addOrReplaceChild("back_06", CubeListBuilder.create().texOffs(16, 100).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back07Data = back06Data.addOrReplaceChild("back_07", CubeListBuilder.create().texOffs(20, 100).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back08Data = back07Data.addOrReplaceChild("back_08", CubeListBuilder.create().texOffs(24, 100).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back11Data = bodyData.addOrReplaceChild("back_11", CubeListBuilder.create().texOffs(32, 80).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(3.0F, 1.0F, 2.2F, 2.60F, 0.00F, -0.90F));
        PartDefinition back12Data = back11Data.addOrReplaceChild("back_12", CubeListBuilder.create().texOffs(40, 80).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back13Data = back12Data.addOrReplaceChild("back_13", CubeListBuilder.create().texOffs(48, 80).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back14Data = back13Data.addOrReplaceChild("back_14", CubeListBuilder.create().texOffs(28, 100).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back15Data = back14Data.addOrReplaceChild("back_15", CubeListBuilder.create().texOffs(32, 100).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back16Data = back15Data.addOrReplaceChild("back_16", CubeListBuilder.create().texOffs(36, 100).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back17Data = back16Data.addOrReplaceChild("back_17", CubeListBuilder.create().texOffs(40, 100).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back18Data = back17Data.addOrReplaceChild("back_18", CubeListBuilder.create().texOffs(44, 100).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back21Data = bodyData.addOrReplaceChild("back_21", CubeListBuilder.create().texOffs(56, 80).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(-1.0F, 0.5F, 2.2F, 2.90F, 0.00F, 0.30F));
        PartDefinition back22Data = back21Data.addOrReplaceChild("back_22", CubeListBuilder.create().texOffs(0, 84).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back23Data = back22Data.addOrReplaceChild("back_23", CubeListBuilder.create().texOffs(8, 84).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back24Data = back23Data.addOrReplaceChild("back_24", CubeListBuilder.create().texOffs(16, 84).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back25Data = back24Data.addOrReplaceChild("back_25", CubeListBuilder.create().texOffs(48, 100).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back26Data = back25Data.addOrReplaceChild("back_26", CubeListBuilder.create().texOffs(52, 100).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back27Data = back26Data.addOrReplaceChild("back_27", CubeListBuilder.create().texOffs(56, 100).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back28Data = back27Data.addOrReplaceChild("back_28", CubeListBuilder.create().texOffs(60, 100).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back29Data = back28Data.addOrReplaceChild("back_29", CubeListBuilder.create().texOffs(0, 103).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back31Data = bodyData.addOrReplaceChild("back_31", CubeListBuilder.create().texOffs(24, 84).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(1.5F, 0.5F, 2.2F, 2.90F, 0.00F, -0.40F));
        PartDefinition back32Data = back31Data.addOrReplaceChild("back_32", CubeListBuilder.create().texOffs(32, 84).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back33Data = back32Data.addOrReplaceChild("back_33", CubeListBuilder.create().texOffs(40, 84).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back34Data = back33Data.addOrReplaceChild("back_34", CubeListBuilder.create().texOffs(4, 103).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back35Data = back34Data.addOrReplaceChild("back_35", CubeListBuilder.create().texOffs(8, 103).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back36Data = back35Data.addOrReplaceChild("back_36", CubeListBuilder.create().texOffs(12, 103).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back37Data = back36Data.addOrReplaceChild("back_37", CubeListBuilder.create().texOffs(16, 103).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back41Data = bodyData.addOrReplaceChild("back_41", CubeListBuilder.create().texOffs(48, 84).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(-3.5F, 4.0F, 2.2F, 2.20F, 0.00F, 1.30F));
        PartDefinition back42Data = back41Data.addOrReplaceChild("back_42", CubeListBuilder.create().texOffs(56, 84).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back43Data = back42Data.addOrReplaceChild("back_43", CubeListBuilder.create().texOffs(20, 103).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back44Data = back43Data.addOrReplaceChild("back_44", CubeListBuilder.create().texOffs(24, 103).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back45Data = back44Data.addOrReplaceChild("back_45", CubeListBuilder.create().texOffs(28, 103).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back46Data = back45Data.addOrReplaceChild("back_46", CubeListBuilder.create().texOffs(32, 103).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back51Data = bodyData.addOrReplaceChild("back_51", CubeListBuilder.create().texOffs(0, 88).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(3.5F, 4.0F, 2.2F, 2.20F, 0.00F, -1.30F));
        PartDefinition back52Data = back51Data.addOrReplaceChild("back_52", CubeListBuilder.create().texOffs(8, 88).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back53Data = back52Data.addOrReplaceChild("back_53", CubeListBuilder.create().texOffs(36, 103).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back54Data = back53Data.addOrReplaceChild("back_54", CubeListBuilder.create().texOffs(40, 103).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back55Data = back54Data.addOrReplaceChild("back_55", CubeListBuilder.create().texOffs(44, 103).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back56Data = back55Data.addOrReplaceChild("back_56", CubeListBuilder.create().texOffs(48, 103).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back61Data = bodyData.addOrReplaceChild("back_61", CubeListBuilder.create().texOffs(16, 88).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(-3.0F, 9.0F, 2.2F, 1.80F, 0.00F, 1.50F));
        PartDefinition back62Data = back61Data.addOrReplaceChild("back_62", CubeListBuilder.create().texOffs(52, 103).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back63Data = back62Data.addOrReplaceChild("back_63", CubeListBuilder.create().texOffs(56, 103).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back64Data = back63Data.addOrReplaceChild("back_64", CubeListBuilder.create().texOffs(60, 103).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back65Data = back64Data.addOrReplaceChild("back_65", CubeListBuilder.create().texOffs(0, 106).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back71Data = bodyData.addOrReplaceChild("back_71", CubeListBuilder.create().texOffs(24, 88).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(3.0F, 9.5F, 2.2F, 1.80F, 0.00F, -1.50F));
        PartDefinition back72Data = back71Data.addOrReplaceChild("back_72", CubeListBuilder.create().texOffs(4, 106).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back73Data = back72Data.addOrReplaceChild("back_73", CubeListBuilder.create().texOffs(8, 106).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back74Data = back73Data.addOrReplaceChild("back_74", CubeListBuilder.create().texOffs(12, 106).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition back75Data = back74Data.addOrReplaceChild("back_75", CubeListBuilder.create().texOffs(16, 106).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition rightHindLegData = r.addOrReplaceChild("right_hind_leg", CubeListBuilder.create().texOffs(0, 61).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offsetAndRotation(-2.0F, 18.0F, 4.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition rightHindLegCoral01Data = rightHindLegData.addOrReplaceChild("right_hind_leg_coral_01", CubeListBuilder.create().texOffs(28, 112).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-2.0F, 1.0F, 0.8F, 0.00F, 0.00F, 1.30F));
        PartDefinition rightHindLegCoral02Data = rightHindLegCoral01Data.addOrReplaceChild("right_hind_leg_coral_02", CubeListBuilder.create().texOffs(32, 112).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, -0.40F, 0.00F, 0.00F));
        PartDefinition rightHindLegCoral03Data = rightHindLegCoral02Data.addOrReplaceChild("right_hind_leg_coral_03", CubeListBuilder.create().texOffs(36, 112).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, -0.40F, 0.00F, 0.00F));
        PartDefinition rightHindLegCoral11Data = rightHindLegData.addOrReplaceChild("right_hind_leg_coral_11", CubeListBuilder.create().texOffs(40, 112).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-2.0F, 3.2F, -0.8F, 0.00F, 0.00F, 1.00F));
        PartDefinition rightHindLegCoral12Data = rightHindLegCoral11Data.addOrReplaceChild("right_hind_leg_coral_12", CubeListBuilder.create().texOffs(44, 112).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, -0.40F, 0.00F, 0.00F));
        PartDefinition rightHindLegCoral13Data = rightHindLegCoral12Data.addOrReplaceChild("right_hind_leg_coral_13", CubeListBuilder.create().texOffs(48, 112).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, -0.40F, 0.00F, 0.00F));
        PartDefinition leftHindLegData = r.addOrReplaceChild("left_hind_leg", CubeListBuilder.create().texOffs(16, 61).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offsetAndRotation(2.0F, 18.0F, 4.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition leftHindLegCoral01Data = leftHindLegData.addOrReplaceChild("left_hind_leg_coral_01", CubeListBuilder.create().texOffs(52, 112).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(2.0F, 1.0F, 0.8F, 0.00F, 0.00F, -1.30F));
        PartDefinition leftHindLegCoral02Data = leftHindLegCoral01Data.addOrReplaceChild("left_hind_leg_coral_02", CubeListBuilder.create().texOffs(56, 112).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, -0.40F, 0.00F, 0.00F));
        PartDefinition leftHindLegCoral03Data = leftHindLegCoral02Data.addOrReplaceChild("left_hind_leg_coral_03", CubeListBuilder.create().texOffs(60, 112).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, -0.40F, 0.00F, 0.00F));
        PartDefinition leftHindLegCoral11Data = leftHindLegData.addOrReplaceChild("left_hind_leg_coral_11", CubeListBuilder.create().texOffs(0, 115).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(2.0F, 3.2F, -0.8F, 0.00F, 0.00F, -1.00F));
        PartDefinition leftHindLegCoral12Data = leftHindLegCoral11Data.addOrReplaceChild("left_hind_leg_coral_12", CubeListBuilder.create().texOffs(4, 115).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, -0.40F, 0.00F, 0.00F));
        PartDefinition leftHindLegCoral13Data = leftHindLegCoral12Data.addOrReplaceChild("left_hind_leg_coral_13", CubeListBuilder.create().texOffs(8, 115).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, -0.40F, 0.00F, 0.00F));
        PartDefinition rightFrontLegData = r.addOrReplaceChild("right_front_leg", CubeListBuilder.create().texOffs(32, 61).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offsetAndRotation(-2.0F, 18.0F, -4.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition rightFrontLegCoral01Data = rightFrontLegData.addOrReplaceChild("right_front_leg_coral_01", CubeListBuilder.create().texOffs(12, 115).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-2.0F, 1.0F, 0.8F, 0.00F, 0.00F, 1.30F));
        PartDefinition rightFrontLegCoral02Data = rightFrontLegCoral01Data.addOrReplaceChild("right_front_leg_coral_02", CubeListBuilder.create().texOffs(16, 115).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, -0.40F, 0.00F, 0.00F));
        PartDefinition rightFrontLegCoral03Data = rightFrontLegCoral02Data.addOrReplaceChild("right_front_leg_coral_03", CubeListBuilder.create().texOffs(20, 115).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, -0.40F, 0.00F, 0.00F));
        PartDefinition rightFrontLegCoral11Data = rightFrontLegData.addOrReplaceChild("right_front_leg_coral_11", CubeListBuilder.create().texOffs(24, 115).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-2.0F, 3.2F, -0.8F, 0.00F, 0.00F, 1.00F));
        PartDefinition rightFrontLegCoral12Data = rightFrontLegCoral11Data.addOrReplaceChild("right_front_leg_coral_12", CubeListBuilder.create().texOffs(28, 115).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, -0.40F, 0.00F, 0.00F));
        PartDefinition rightFrontLegCoral13Data = rightFrontLegCoral12Data.addOrReplaceChild("right_front_leg_coral_13", CubeListBuilder.create().texOffs(32, 115).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, -0.40F, 0.00F, 0.00F));
        PartDefinition leftFrontLegData = r.addOrReplaceChild("left_front_leg", CubeListBuilder.create().texOffs(48, 61).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offsetAndRotation(2.0F, 18.0F, -4.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition leftFrontLegCoral01Data = leftFrontLegData.addOrReplaceChild("left_front_leg_coral_01", CubeListBuilder.create().texOffs(36, 115).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(2.0F, 1.0F, 0.8F, 0.00F, 0.00F, -1.30F));
        PartDefinition leftFrontLegCoral02Data = leftFrontLegCoral01Data.addOrReplaceChild("left_front_leg_coral_02", CubeListBuilder.create().texOffs(40, 115).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, -0.40F, 0.00F, 0.00F));
        PartDefinition leftFrontLegCoral03Data = leftFrontLegCoral02Data.addOrReplaceChild("left_front_leg_coral_03", CubeListBuilder.create().texOffs(44, 115).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, -0.40F, 0.00F, 0.00F));
        PartDefinition leftFrontLegCoral11Data = leftFrontLegData.addOrReplaceChild("left_front_leg_coral_11", CubeListBuilder.create().texOffs(48, 115).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(2.0F, 3.2F, -0.8F, 0.00F, 0.00F, -1.00F));
        PartDefinition leftFrontLegCoral12Data = leftFrontLegCoral11Data.addOrReplaceChild("left_front_leg_coral_12", CubeListBuilder.create().texOffs(52, 115).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, -0.40F, 0.00F, 0.00F));
        PartDefinition leftFrontLegCoral13Data = leftFrontLegCoral12Data.addOrReplaceChild("left_front_leg_coral_13", CubeListBuilder.create().texOffs(56, 115).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, -0.40F, 0.00F, 0.00F));
        return LayerDefinition.create(modelData, 64, 128);
    }

    @Override
    public void setupAnim(InfectedCreeperEntity entity, float limbAngle, float limbDistance,
                          float age, float headYaw, float headPitch) {
        float attack = entity.getAggroAnim(age - entity.tickCount); // 0~1, 부드럽게 올라가고 내려감
        float strike = attack;
        float hurt = entity.hurtTime > 0 ? entity.hurtTime / 10.0F : 0.0F;
        float death = Math.min(1.0F, entity.deathTime / 20.0F);
        float swing = this.attackTime;
        float swell = entity.getSwell(age - entity.tickCount);
        this.head.xRot = headPitch*0.0175F-0.05F+Mth.sin(age*0.05F)*0.03F+swell*Mth.sin(age*1.7F)*0.05F;
        this.head.yRot = headYaw*0.0175F;
        this.head.zRot = Mth.sin(limbAngle*0.6662F)*0.06F*limbDistance+(Mth.sin(age*0.021F)*Mth.sin(age*0.021F)*Mth.sin(age*0.021F))*0.15F;
        this.mouth.xScale = 1.0F+attack*0.12F+swell*0.25F+Mth.sin(age*0.2F)*0.04F;
        this.mouth.yScale = 1.0F+attack*0.12F+swell*0.25F+Mth.sin(age*0.2F)*0.04F;
        this.body.zRot = Mth.sin(limbAngle*0.6662F)*0.05F*limbDistance;
        this.body.xRot = Mth.sin(age*0.05F)*0.02F+swell*0.08F;
        this.sac.xScale = 1.0F+Mth.sin(age*0.08F)*0.04F+swell*(0.35F+(Math.abs(Mth.sin(age*(0.12F+swell*0.9F))))*0.2F);
        this.sac.yScale = 1.0F+Mth.sin(age*0.08F)*0.05F+swell*(0.3F+(Math.abs(Mth.sin(age*(0.12F+swell*0.9F))))*0.2F);
        this.sac.zScale = 1.0F+Mth.sin(age*0.08F+0.5F)*0.05F+swell*(0.5F+(Math.abs(Mth.sin(age*(0.12F+swell*0.9F))))*0.3F);
        this.sacSide.xScale = 1.0F+Mth.sin(age*0.09F+1.0F)*0.06F+swell*(0.4F+(Math.abs(Mth.sin(age*(0.12F+swell*0.9F))))*0.2F);
        this.sacSide.yScale = 1.0F+Mth.sin(age*0.09F+1.3F)*0.05F+swell*(0.3F+(Math.abs(Mth.sin(age*(0.12F+swell*0.9F))))*0.2F);
        this.sacSide.zScale = 1.0F+Mth.sin(age*0.09F+1.0F)*0.05F+swell*(0.3F+(Math.abs(Mth.sin(age*(0.12F+swell*0.9F))))*0.2F);
        this.rightHindLeg.xRot = Mth.cos(limbAngle*0.6662F)*1.2F*limbDistance;
        this.leftHindLeg.xRot = Mth.cos(limbAngle*0.6662F+Mth.PI)*1.2F*limbDistance;
        this.rightFrontLeg.xRot = Mth.cos(limbAngle*0.6662F+Mth.PI)*1.2F*limbDistance;
        this.leftFrontLeg.xRot = Mth.cos(limbAngle*0.6662F)*1.2F*limbDistance;
        float press = entity.getPress(age - entity.tickCount);                    // Q-028 WALL_PRESS: 앞발로 벽을 긁고 얼굴을 벽에 문댐
        if (press > 0.0F) {
            this.rightFrontLeg.xRot += press * (-1.0F + Mth.sin(age * 1.3F) * 0.55F);
            this.leftFrontLeg.xRot += press * (-1.0F + Mth.sin(age * 1.3F + Mth.PI) * 0.55F);
            this.body.xRot += press * 0.28F;
            this.head.xRot += press * 0.35F;
            this.head.yRot += press * Mth.sin(age * 0.9F) * 0.35F;
            this.head.zRot += press * Mth.sin(age * 0.7F) * 0.2F;
        }
        this.head.xScale = 1.0F+swell*0.12F+swell*swell*Mth.sin(age*2.3F)*0.03F;
        this.head.zScale = 1.0F+swell*0.12F+swell*swell*Mth.sin(age*2.3F)*0.03F;
        this.body.xScale = 1.0F+swell*0.12F+swell*swell*Mth.sin(age*2.3F)*0.03F;
        this.body.zScale = 1.0F+swell*0.12F+swell*swell*Mth.sin(age*2.3F)*0.03F;
        { // anem_0: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] anem0Segs = {this.anem02, this.anem03, this.anem04};
            float tw = twitch(age, 0.00F) * 0.50F;
            for (int i = 0; i < anem0Segs.length; i++) {
                float f = (i + 1) / (float) anem0Segs.length;
                float wave = Mth.sin(age * 0.117F - i * 0.55F + 0.00F);
                float live = (-0.18F + (0.35F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 1.000F;
                anem0Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                anem0Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.082F - i * 0.55F + 0.00F);
            }
            this.anem01.xRot = -0.42F + Mth.sin(age * 0.059F + 0.00F) * 0.1F + tw * 0.05F;
            this.anem01.zRot = -1.37F + Mth.cos(age * 0.047F + 0.00F) * 0.08F;
        }
        { // anem_1: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] anem1Segs = {this.anem12, this.anem13, this.anem14, this.anem15};
            float tw = twitch(age, 0.70F) * 0.50F;
            for (int i = 0; i < anem1Segs.length; i++) {
                float f = (i + 1) / (float) anem1Segs.length;
                float wave = Mth.sin(age * 0.117F - i * 0.55F + 0.70F);
                float live = (0.18F + (0.35F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 1.000F;
                anem1Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                anem1Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.082F - i * 0.55F + 0.70F);
            }
            this.anem11.xRot = -0.42F + Mth.sin(age * 0.059F + 0.70F) * 0.1F + tw * 0.05F;
            this.anem11.zRot = -0.98F + Mth.cos(age * 0.047F + 0.70F) * 0.08F;
        }
        { // anem_2: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] anem2Segs = {this.anem22, this.anem23, this.anem24};
            float tw = twitch(age, 1.40F) * 0.50F;
            for (int i = 0; i < anem2Segs.length; i++) {
                float f = (i + 1) / (float) anem2Segs.length;
                float wave = Mth.sin(age * 0.117F - i * 0.55F + 1.40F);
                float live = (0.18F + (0.35F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 1.000F;
                anem2Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                anem2Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.082F - i * 0.55F + 1.40F);
            }
            this.anem21.xRot = -0.42F + Mth.sin(age * 0.059F + 1.40F) * 0.1F + tw * 0.05F;
            this.anem21.zRot = -0.59F + Mth.cos(age * 0.047F + 1.40F) * 0.08F;
        }
        { // anem_3: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] anem3Segs = {this.anem32, this.anem33, this.anem34, this.anem35};
            float tw = twitch(age, 2.10F) * 0.50F;
            for (int i = 0; i < anem3Segs.length; i++) {
                float f = (i + 1) / (float) anem3Segs.length;
                float wave = Mth.sin(age * 0.117F - i * 0.55F + 2.10F);
                float live = (-0.18F + (0.35F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 1.000F;
                anem3Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                anem3Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.082F - i * 0.55F + 2.10F);
            }
            this.anem31.xRot = -0.42F + Mth.sin(age * 0.059F + 2.10F) * 0.1F + tw * 0.05F;
            this.anem31.zRot = -0.19F + Mth.cos(age * 0.047F + 2.10F) * 0.08F;
        }
        { // anem_4: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] anem4Segs = {this.anem42, this.anem43, this.anem44};
            float tw = twitch(age, 2.80F) * 0.50F;
            for (int i = 0; i < anem4Segs.length; i++) {
                float f = (i + 1) / (float) anem4Segs.length;
                float wave = Mth.sin(age * 0.117F - i * 0.55F + 2.80F);
                float live = (0.18F + (0.35F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 1.000F;
                anem4Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                anem4Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.082F - i * 0.55F + 2.80F);
            }
            this.anem41.xRot = -0.42F + Mth.sin(age * 0.059F + 2.80F) * 0.1F + tw * 0.05F;
            this.anem41.zRot = 0.20F + Mth.cos(age * 0.047F + 2.80F) * 0.08F;
        }
        { // anem_5: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] anem5Segs = {this.anem52, this.anem53, this.anem54, this.anem55};
            float tw = twitch(age, 3.50F) * 0.50F;
            for (int i = 0; i < anem5Segs.length; i++) {
                float f = (i + 1) / (float) anem5Segs.length;
                float wave = Mth.sin(age * 0.117F - i * 0.55F + 3.50F);
                float live = (0.18F + (0.35F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 1.000F;
                anem5Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                anem5Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.082F - i * 0.55F + 3.50F);
            }
            this.anem51.xRot = -0.42F + Mth.sin(age * 0.059F + 3.50F) * 0.1F + tw * 0.05F;
            this.anem51.zRot = 0.59F + Mth.cos(age * 0.047F + 3.50F) * 0.08F;
        }
        { // anem_6: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] anem6Segs = {this.anem62, this.anem63, this.anem64};
            float tw = twitch(age, 4.20F) * 0.50F;
            for (int i = 0; i < anem6Segs.length; i++) {
                float f = (i + 1) / (float) anem6Segs.length;
                float wave = Mth.sin(age * 0.117F - i * 0.55F + 4.20F);
                float live = (-0.18F + (0.35F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 1.000F;
                anem6Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                anem6Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.082F - i * 0.55F + 4.20F);
            }
            this.anem61.xRot = -0.42F + Mth.sin(age * 0.059F + 4.20F) * 0.1F + tw * 0.05F;
            this.anem61.zRot = 0.99F + Mth.cos(age * 0.047F + 4.20F) * 0.08F;
        }
        { // anem_7: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] anem7Segs = {this.anem72, this.anem73, this.anem74, this.anem75};
            float tw = twitch(age, 4.90F) * 0.50F;
            for (int i = 0; i < anem7Segs.length; i++) {
                float f = (i + 1) / (float) anem7Segs.length;
                float wave = Mth.sin(age * 0.117F - i * 0.55F + 4.90F);
                float live = (0.18F + (0.35F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 1.000F;
                anem7Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                anem7Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.082F - i * 0.55F + 4.90F);
            }
            this.anem71.xRot = -0.42F + Mth.sin(age * 0.059F + 4.90F) * 0.1F + tw * 0.05F;
            this.anem71.zRot = 1.38F + Mth.cos(age * 0.047F + 4.90F) * 0.08F;
        }
        { // anem_8: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] anem8Segs = {this.anem82, this.anem83, this.anem84};
            float tw = twitch(age, 5.60F) * 0.50F;
            for (int i = 0; i < anem8Segs.length; i++) {
                float f = (i + 1) / (float) anem8Segs.length;
                float wave = Mth.sin(age * 0.117F - i * 0.55F + 5.60F);
                float live = (0.18F + (0.35F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 1.000F;
                anem8Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                anem8Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.082F - i * 0.55F + 5.60F);
            }
            this.anem81.xRot = -0.42F + Mth.sin(age * 0.059F + 5.60F) * 0.1F + tw * 0.05F;
            this.anem81.zRot = 1.77F + Mth.cos(age * 0.047F + 5.60F) * 0.08F;
        }
        { // anem_15: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] anem15Segs = {this.anem152, this.anem153, this.anem154, this.anem155};
            float tw = twitch(age, 10.50F) * 0.50F;
            for (int i = 0; i < anem15Segs.length; i++) {
                float f = (i + 1) / (float) anem15Segs.length;
                float wave = Mth.sin(age * 0.117F - i * 0.55F + 10.50F);
                float live = (-0.18F + (0.35F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 1.000F;
                anem15Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                anem15Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.082F - i * 0.55F + 10.50F);
            }
            this.anem151.xRot = -0.42F + Mth.sin(age * 0.059F + 10.50F) * 0.1F + tw * 0.05F;
            this.anem151.zRot = -1.76F + Mth.cos(age * 0.047F + 10.50F) * 0.08F;
        }
        { // back_0: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] back0Segs = {this.back02, this.back03, this.back04, this.back05, this.back06, this.back07, this.back08};
            float tw = twitch(age, 0.00F) * 0.50F;
            for (int i = 0; i < back0Segs.length; i++) {
                float f = (i + 1) / (float) back0Segs.length;
                float wave = Mth.sin(age * 0.081F - i * 0.55F + 0.00F);
                float live = (-0.30F + (0.35F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 0.571F;
                back0Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                back0Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.057F - i * 0.55F + 0.00F);
            }
            this.back01.xRot = 2.60F + Mth.sin(age * 0.041F + 0.00F) * 0.1F + tw * 0.05F;
            this.back01.zRot = 0.90F + Mth.cos(age * 0.032F + 0.00F) * 0.08F;
        }
        { // back_1: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] back1Segs = {this.back12, this.back13, this.back14, this.back15, this.back16, this.back17, this.back18};
            float tw = twitch(age, 0.90F) * 0.50F;
            for (int i = 0; i < back1Segs.length; i++) {
                float f = (i + 1) / (float) back1Segs.length;
                float wave = Mth.sin(age * 0.081F - i * 0.55F + 0.90F);
                float live = (-0.30F + (0.35F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 0.571F;
                back1Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                back1Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.057F - i * 0.55F + 0.90F);
            }
            this.back11.xRot = 2.60F + Mth.sin(age * 0.041F + 0.90F) * 0.1F + tw * 0.05F;
            this.back11.zRot = -0.90F + Mth.cos(age * 0.032F + 0.90F) * 0.08F;
        }
        { // back_2: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] back2Segs = {this.back22, this.back23, this.back24, this.back25, this.back26, this.back27, this.back28, this.back29};
            float tw = twitch(age, 1.80F) * 0.50F;
            for (int i = 0; i < back2Segs.length; i++) {
                float f = (i + 1) / (float) back2Segs.length;
                float wave = Mth.sin(age * 0.081F - i * 0.55F + 1.80F);
                float live = (-0.30F + (0.35F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 0.500F;
                back2Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                back2Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.057F - i * 0.55F + 1.80F);
            }
            this.back21.xRot = 2.90F + Mth.sin(age * 0.041F + 1.80F) * 0.1F + tw * 0.05F;
            this.back21.zRot = 0.30F + Mth.cos(age * 0.032F + 1.80F) * 0.08F;
        }
        { // back_3: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] back3Segs = {this.back32, this.back33, this.back34, this.back35, this.back36, this.back37};
            float tw = twitch(age, 2.70F) * 0.50F;
            for (int i = 0; i < back3Segs.length; i++) {
                float f = (i + 1) / (float) back3Segs.length;
                float wave = Mth.sin(age * 0.081F - i * 0.55F + 2.70F);
                float live = (-0.30F + (0.35F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 0.667F;
                back3Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                back3Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.057F - i * 0.55F + 2.70F);
            }
            this.back31.xRot = 2.90F + Mth.sin(age * 0.041F + 2.70F) * 0.1F + tw * 0.05F;
            this.back31.zRot = -0.40F + Mth.cos(age * 0.032F + 2.70F) * 0.08F;
        }
        { // back_4: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] back4Segs = {this.back42, this.back43, this.back44, this.back45, this.back46};
            float tw = twitch(age, 3.60F) * 0.50F;
            for (int i = 0; i < back4Segs.length; i++) {
                float f = (i + 1) / (float) back4Segs.length;
                float wave = Mth.sin(age * 0.081F - i * 0.55F + 3.60F);
                float live = (-0.30F + (0.35F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 0.800F;
                back4Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                back4Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.057F - i * 0.55F + 3.60F);
            }
            this.back41.xRot = 2.20F + Mth.sin(age * 0.041F + 3.60F) * 0.1F + tw * 0.05F;
            this.back41.zRot = 1.30F + Mth.cos(age * 0.032F + 3.60F) * 0.08F;
        }
        { // back_5: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] back5Segs = {this.back52, this.back53, this.back54, this.back55, this.back56};
            float tw = twitch(age, 4.50F) * 0.50F;
            for (int i = 0; i < back5Segs.length; i++) {
                float f = (i + 1) / (float) back5Segs.length;
                float wave = Mth.sin(age * 0.081F - i * 0.55F + 4.50F);
                float live = (-0.30F + (0.35F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 0.800F;
                back5Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                back5Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.057F - i * 0.55F + 4.50F);
            }
            this.back51.xRot = 2.20F + Mth.sin(age * 0.041F + 4.50F) * 0.1F + tw * 0.05F;
            this.back51.zRot = -1.30F + Mth.cos(age * 0.032F + 4.50F) * 0.08F;
        }
        { // back_6: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] back6Segs = {this.back62, this.back63, this.back64, this.back65};
            float tw = twitch(age, 5.40F) * 0.50F;
            for (int i = 0; i < back6Segs.length; i++) {
                float f = (i + 1) / (float) back6Segs.length;
                float wave = Mth.sin(age * 0.081F - i * 0.55F + 5.40F);
                float live = (-0.30F + (0.35F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 1.000F;
                back6Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                back6Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.057F - i * 0.55F + 5.40F);
            }
            this.back61.xRot = 1.80F + Mth.sin(age * 0.041F + 5.40F) * 0.1F + tw * 0.05F;
            this.back61.zRot = 1.50F + Mth.cos(age * 0.032F + 5.40F) * 0.08F;
        }
        { // back_7: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] back7Segs = {this.back72, this.back73, this.back74, this.back75};
            float tw = twitch(age, 6.30F) * 0.50F;
            for (int i = 0; i < back7Segs.length; i++) {
                float f = (i + 1) / (float) back7Segs.length;
                float wave = Mth.sin(age * 0.081F - i * 0.55F + 6.30F);
                float live = (-0.30F + (0.35F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 1.000F;
                back7Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                back7Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.057F - i * 0.55F + 6.30F);
            }
            this.back71.xRot = 1.80F + Mth.sin(age * 0.041F + 6.30F) * 0.1F + tw * 0.05F;
            this.back71.zRot = -1.50F + Mth.cos(age * 0.032F + 6.30F) * 0.08F;
        }
        { // right_hind_leg_coral_0: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] rightHindLegCoral0Segs = {this.rightHindLegCoral02, this.rightHindLegCoral03};
            float tw = twitch(age, -2.00F) * 0.50F;
            for (int i = 0; i < rightHindLegCoral0Segs.length; i++) {
                float f = (i + 1) / (float) rightHindLegCoral0Segs.length;
                float wave = Mth.sin(age * 0.068F - i * 0.55F + -2.00F);
                float live = (-0.40F + (0.20F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 1.000F;
                rightHindLegCoral0Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                rightHindLegCoral0Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.047F - i * 0.55F + -2.00F);
            }
            this.rightHindLegCoral01.xRot = 0.00F + Mth.sin(age * 0.034F + -2.00F) * 0.1F + tw * 0.05F;
            this.rightHindLegCoral01.zRot = 1.30F + Mth.cos(age * 0.027F + -2.00F) * 0.08F;
        }
        { // right_hind_leg_coral_1: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] rightHindLegCoral1Segs = {this.rightHindLegCoral12, this.rightHindLegCoral13};
            float tw = twitch(age, -1.00F) * 0.50F;
            for (int i = 0; i < rightHindLegCoral1Segs.length; i++) {
                float f = (i + 1) / (float) rightHindLegCoral1Segs.length;
                float wave = Mth.sin(age * 0.068F - i * 0.55F + -1.00F);
                float live = (-0.40F + (0.20F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 1.000F;
                rightHindLegCoral1Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                rightHindLegCoral1Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.047F - i * 0.55F + -1.00F);
            }
            this.rightHindLegCoral11.xRot = 0.00F + Mth.sin(age * 0.034F + -1.00F) * 0.1F + tw * 0.05F;
            this.rightHindLegCoral11.zRot = 1.00F + Mth.cos(age * 0.027F + -1.00F) * 0.08F;
        }
        { // left_hind_leg_coral_0: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] leftHindLegCoral0Segs = {this.leftHindLegCoral02, this.leftHindLegCoral03};
            float tw = twitch(age, 2.00F) * 0.50F;
            for (int i = 0; i < leftHindLegCoral0Segs.length; i++) {
                float f = (i + 1) / (float) leftHindLegCoral0Segs.length;
                float wave = Mth.sin(age * 0.068F - i * 0.55F + 2.00F);
                float live = (-0.40F + (0.20F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 1.000F;
                leftHindLegCoral0Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                leftHindLegCoral0Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.047F - i * 0.55F + 2.00F);
            }
            this.leftHindLegCoral01.xRot = 0.00F + Mth.sin(age * 0.034F + 2.00F) * 0.1F + tw * 0.05F;
            this.leftHindLegCoral01.zRot = -1.30F + Mth.cos(age * 0.027F + 2.00F) * 0.08F;
        }
        { // left_hind_leg_coral_1: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] leftHindLegCoral1Segs = {this.leftHindLegCoral12, this.leftHindLegCoral13};
            float tw = twitch(age, 3.00F) * 0.50F;
            for (int i = 0; i < leftHindLegCoral1Segs.length; i++) {
                float f = (i + 1) / (float) leftHindLegCoral1Segs.length;
                float wave = Mth.sin(age * 0.068F - i * 0.55F + 3.00F);
                float live = (-0.40F + (0.20F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 1.000F;
                leftHindLegCoral1Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                leftHindLegCoral1Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.047F - i * 0.55F + 3.00F);
            }
            this.leftHindLegCoral11.xRot = 0.00F + Mth.sin(age * 0.034F + 3.00F) * 0.1F + tw * 0.05F;
            this.leftHindLegCoral11.zRot = -1.00F + Mth.cos(age * 0.027F + 3.00F) * 0.08F;
        }
        { // right_front_leg_coral_0: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] rightFrontLegCoral0Segs = {this.rightFrontLegCoral02, this.rightFrontLegCoral03};
            float tw = twitch(age, -2.00F) * 0.50F;
            for (int i = 0; i < rightFrontLegCoral0Segs.length; i++) {
                float f = (i + 1) / (float) rightFrontLegCoral0Segs.length;
                float wave = Mth.sin(age * 0.068F - i * 0.55F + -2.00F);
                float live = (-0.40F + (0.20F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 1.000F;
                rightFrontLegCoral0Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                rightFrontLegCoral0Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.047F - i * 0.55F + -2.00F);
            }
            this.rightFrontLegCoral01.xRot = 0.00F + Mth.sin(age * 0.034F + -2.00F) * 0.1F + tw * 0.05F;
            this.rightFrontLegCoral01.zRot = 1.30F + Mth.cos(age * 0.027F + -2.00F) * 0.08F;
        }
        { // right_front_leg_coral_1: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] rightFrontLegCoral1Segs = {this.rightFrontLegCoral12, this.rightFrontLegCoral13};
            float tw = twitch(age, -1.00F) * 0.50F;
            for (int i = 0; i < rightFrontLegCoral1Segs.length; i++) {
                float f = (i + 1) / (float) rightFrontLegCoral1Segs.length;
                float wave = Mth.sin(age * 0.068F - i * 0.55F + -1.00F);
                float live = (-0.40F + (0.20F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 1.000F;
                rightFrontLegCoral1Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                rightFrontLegCoral1Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.047F - i * 0.55F + -1.00F);
            }
            this.rightFrontLegCoral11.xRot = 0.00F + Mth.sin(age * 0.034F + -1.00F) * 0.1F + tw * 0.05F;
            this.rightFrontLegCoral11.zRot = 1.00F + Mth.cos(age * 0.027F + -1.00F) * 0.08F;
        }
        { // left_front_leg_coral_0: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] leftFrontLegCoral0Segs = {this.leftFrontLegCoral02, this.leftFrontLegCoral03};
            float tw = twitch(age, 2.00F) * 0.50F;
            for (int i = 0; i < leftFrontLegCoral0Segs.length; i++) {
                float f = (i + 1) / (float) leftFrontLegCoral0Segs.length;
                float wave = Mth.sin(age * 0.068F - i * 0.55F + 2.00F);
                float live = (-0.40F + (0.20F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 1.000F;
                leftFrontLegCoral0Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                leftFrontLegCoral0Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.047F - i * 0.55F + 2.00F);
            }
            this.leftFrontLegCoral01.xRot = 0.00F + Mth.sin(age * 0.034F + 2.00F) * 0.1F + tw * 0.05F;
            this.leftFrontLegCoral01.zRot = -1.30F + Mth.cos(age * 0.027F + 2.00F) * 0.08F;
        }
        { // left_front_leg_coral_1: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] leftFrontLegCoral1Segs = {this.leftFrontLegCoral12, this.leftFrontLegCoral13};
            float tw = twitch(age, 3.00F) * 0.50F;
            for (int i = 0; i < leftFrontLegCoral1Segs.length; i++) {
                float f = (i + 1) / (float) leftFrontLegCoral1Segs.length;
                float wave = Mth.sin(age * 0.068F - i * 0.55F + 3.00F);
                float live = (-0.40F + (0.20F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 1.000F;
                leftFrontLegCoral1Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                leftFrontLegCoral1Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.047F - i * 0.55F + 3.00F);
            }
            this.leftFrontLegCoral11.xRot = 0.00F + Mth.sin(age * 0.034F + 3.00F) * 0.1F + tw * 0.05F;
            this.leftFrontLegCoral11.zRot = -1.00F + Mth.cos(age * 0.027F + 3.00F) * 0.08F;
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
