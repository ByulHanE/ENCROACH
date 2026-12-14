package com.example.encroach.client.model;

import com.example.encroach.entity.infected.FleshAmalgamEntity;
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
 * 응집체 모델 (텍스처 128x128).
 * Blockbench 에서 "Java Entity (Mojang mappings)"로 내보낸 코드의 createBodyLayer() 로
 * 교체할 수 있습니다. 부위 이름을 똑같이 맞추면 아래 애니메이션(setupAnim)도 그대로 작동합니다.
 */
public class FleshAmalgamModel extends EntityModel<FleshAmalgamEntity> {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart heart0;
    private final ModelPart heart1;
    private final ModelPart heart2;
    private final ModelPart heart3;
    private final ModelPart heart4;
    private final ModelPart mawR;
    private final ModelPart mawL;
    private final ModelPart spike0;
    private final ModelPart spike1;
    private final ModelPart spike2;
    private final ModelPart spike3;
    private final ModelPart spike4;
    private final ModelPart spike5;
    private final ModelPart lashR1;
    private final ModelPart lashR2;
    private final ModelPart lashR3;
    private final ModelPart lashR4;
    private final ModelPart lashR5;
    private final ModelPart lashR6;
    private final ModelPart lashR7;
    private final ModelPart lashR8;
    private final ModelPart lashL1;
    private final ModelPart lashL2;
    private final ModelPart lashL3;
    private final ModelPart lashL4;
    private final ModelPart lashL5;
    private final ModelPart lashL6;
    private final ModelPart lashL7;
    private final ModelPart lashL8;
    private final ModelPart back01;
    private final ModelPart back02;
    private final ModelPart back03;
    private final ModelPart back04;
    private final ModelPart back05;
    private final ModelPart back06;
    private final ModelPart back11;
    private final ModelPart back12;
    private final ModelPart back13;
    private final ModelPart back14;
    private final ModelPart back15;
    private final ModelPart back16;
    private final ModelPart back21;
    private final ModelPart back22;
    private final ModelPart back23;
    private final ModelPart back24;
    private final ModelPart back25;
    private final ModelPart back26;
    private final ModelPart back31;
    private final ModelPart back32;
    private final ModelPart back33;
    private final ModelPart back34;
    private final ModelPart back35;
    private final ModelPart back36;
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
    private final ModelPart legRf;
    private final ModelPart legLf;
    private final ModelPart legRh;
    private final ModelPart legLh;

    public FleshAmalgamModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.heart0 = this.body.getChild("heart0");
        this.heart1 = this.body.getChild("heart1");
        this.heart2 = this.body.getChild("heart2");
        this.heart3 = this.body.getChild("heart3");
        this.heart4 = this.body.getChild("heart4");
        this.mawR = this.body.getChild("maw_r");
        this.mawL = this.body.getChild("maw_l");
        this.spike0 = this.body.getChild("spike0");
        this.spike1 = this.body.getChild("spike1");
        this.spike2 = this.body.getChild("spike2");
        this.spike3 = this.body.getChild("spike3");
        this.spike4 = this.body.getChild("spike4");
        this.spike5 = this.body.getChild("spike5");
        this.lashR1 = this.body.getChild("lash_r1");
        this.lashR2 = this.lashR1.getChild("lash_r2");
        this.lashR3 = this.lashR2.getChild("lash_r3");
        this.lashR4 = this.lashR3.getChild("lash_r4");
        this.lashR5 = this.lashR4.getChild("lash_r5");
        this.lashR6 = this.lashR5.getChild("lash_r6");
        this.lashR7 = this.lashR6.getChild("lash_r7");
        this.lashR8 = this.lashR7.getChild("lash_r8");
        this.lashL1 = this.body.getChild("lash_l1");
        this.lashL2 = this.lashL1.getChild("lash_l2");
        this.lashL3 = this.lashL2.getChild("lash_l3");
        this.lashL4 = this.lashL3.getChild("lash_l4");
        this.lashL5 = this.lashL4.getChild("lash_l5");
        this.lashL6 = this.lashL5.getChild("lash_l6");
        this.lashL7 = this.lashL6.getChild("lash_l7");
        this.lashL8 = this.lashL7.getChild("lash_l8");
        this.back01 = this.body.getChild("back01");
        this.back02 = this.back01.getChild("back02");
        this.back03 = this.back02.getChild("back03");
        this.back04 = this.back03.getChild("back04");
        this.back05 = this.back04.getChild("back05");
        this.back06 = this.back05.getChild("back06");
        this.back11 = this.body.getChild("back11");
        this.back12 = this.back11.getChild("back12");
        this.back13 = this.back12.getChild("back13");
        this.back14 = this.back13.getChild("back14");
        this.back15 = this.back14.getChild("back15");
        this.back16 = this.back15.getChild("back16");
        this.back21 = this.body.getChild("back21");
        this.back22 = this.back21.getChild("back22");
        this.back23 = this.back22.getChild("back23");
        this.back24 = this.back23.getChild("back24");
        this.back25 = this.back24.getChild("back25");
        this.back26 = this.back25.getChild("back26");
        this.back31 = this.body.getChild("back31");
        this.back32 = this.back31.getChild("back32");
        this.back33 = this.back32.getChild("back33");
        this.back34 = this.back33.getChild("back34");
        this.back35 = this.back34.getChild("back35");
        this.back36 = this.back35.getChild("back36");
        this.back41 = this.body.getChild("back41");
        this.back42 = this.back41.getChild("back42");
        this.back43 = this.back42.getChild("back43");
        this.back44 = this.back43.getChild("back44");
        this.back45 = this.back44.getChild("back45");
        this.back46 = this.back45.getChild("back46");
        this.back51 = this.body.getChild("back51");
        this.back52 = this.back51.getChild("back52");
        this.back53 = this.back52.getChild("back53");
        this.back54 = this.back53.getChild("back54");
        this.back55 = this.back54.getChild("back55");
        this.back56 = this.back55.getChild("back56");
        this.legRf = root.getChild("leg_rf");
        this.legLf = root.getChild("leg_lf");
        this.legRh = root.getChild("leg_rh");
        this.legLh = root.getChild("leg_lh");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition r = modelData.getRoot();
        PartDefinition bodyData = r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -6.0F, -6.0F, 12.0F, 11.0F, 12.0F).texOffs(48, 0).addBox(-7.5F, -3.0F, -4.0F, 3.0F, 6.0F, 8.0F).texOffs(70, 0).addBox(4.5F, -4.0F, -5.0F, 4.0F, 7.0F, 7.0F).texOffs(92, 0).addBox(-4.0F, -10.0F, -3.0F, 7.0F, 4.0F, 7.0F).texOffs(24, 23).addBox(-3.0F, -8.0F, 4.0F, 6.0F, 6.0F, 4.0F).texOffs(88, 43).addBox(-5.0F, 2.0F, -7.0F, 10.0F, 3.0F, 2.0F).texOffs(108, 23).addBox(-3.5F, -4.5F, -6.5F, 7.0F, 8.0F, 1.0F).texOffs(0, 34).addBox(-6.5F, -5.0F, -2.0F, 1.0F, 4.0F, 5.0F).texOffs(8, 55).addBox(2.0F, -10.5F, 0.0F, 4.0F, 1.0F, 3.0F).texOffs(22, 55).addBox(5.0F, 1.0F, 3.0F, 3.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 13.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition heart0Data = bodyData.addOrReplaceChild("heart0", CubeListBuilder.create().texOffs(12, 34).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F).texOffs(72, 59).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 1.0F, 2.0F).texOffs(80, 59).addBox(1.5F, -3.0F, -0.5F, 1.0F, 2.0F, 1.0F).texOffs(30, 55).addBox(-2.5F, -0.5F, -1.0F, 1.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-3.5F, -6.5F, -6.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition heart1Data = bodyData.addOrReplaceChild("heart1", CubeListBuilder.create().texOffs(28, 34).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F).texOffs(84, 59).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 1.0F, 2.0F).texOffs(92, 59).addBox(1.5F, -3.0F, -0.5F, 1.0F, 2.0F, 1.0F).texOffs(36, 55).addBox(-2.5F, -0.5F, -1.0F, 1.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(4.0F, -1.5F, -7.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition heart2Data = bodyData.addOrReplaceChild("heart2", CubeListBuilder.create().texOffs(44, 34).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F).texOffs(96, 59).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 1.0F, 2.0F).texOffs(104, 59).addBox(1.5F, -3.0F, -0.5F, 1.0F, 2.0F, 1.0F).texOffs(42, 55).addBox(-2.5F, -0.5F, -1.0F, 1.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(6.5F, -5.0F, 1.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition heart3Data = bodyData.addOrReplaceChild("heart3", CubeListBuilder.create().texOffs(60, 34).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F).texOffs(108, 59).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 1.0F, 2.0F).texOffs(116, 59).addBox(1.5F, -3.0F, -0.5F, 1.0F, 2.0F, 1.0F).texOffs(48, 55).addBox(-2.5F, -0.5F, -1.0F, 1.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -9.5F, 1.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition heart4Data = bodyData.addOrReplaceChild("heart4", CubeListBuilder.create().texOffs(76, 34).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F).texOffs(120, 59).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 1.0F, 2.0F).texOffs(0, 62).addBox(1.5F, -3.0F, -0.5F, 1.0F, 2.0F, 1.0F).texOffs(54, 55).addBox(-2.5F, -0.5F, -1.0F, 1.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-7.0F, -1.0F, 2.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition mawRData = bodyData.addOrReplaceChild("maw_r", CubeListBuilder.create().texOffs(0, 23).addBox(-4.0F, -4.5F, -1.0F, 4.0F, 9.0F, 2.0F),
                PartPose.offsetAndRotation(-0.5F, -0.5F, -6.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition mawLData = bodyData.addOrReplaceChild("maw_l", CubeListBuilder.create().texOffs(12, 23).addBox(0.0F, -4.5F, -1.0F, 4.0F, 9.0F, 2.0F),
                PartPose.offsetAndRotation(0.5F, -0.5F, -6.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition spike0Data = bodyData.addOrReplaceChild("spike0", CubeListBuilder.create().texOffs(112, 43).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-5.0F, -7.0F, -3.0F, -0.60F, 0.00F, 0.70F));
        PartDefinition spike1Data = bodyData.addOrReplaceChild("spike1", CubeListBuilder.create().texOffs(60, 43).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(4.0F, -8.0F, -1.0F, -0.30F, 0.00F, -0.60F));
        PartDefinition spike2Data = bodyData.addOrReplaceChild("spike2", CubeListBuilder.create().texOffs(60, 55).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(6.0F, -2.0F, 4.0F, 0.50F, 0.00F, -1.10F));
        PartDefinition spike3Data = bodyData.addOrReplaceChild("spike3", CubeListBuilder.create().texOffs(64, 55).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-6.0F, 0.0F, -4.0F, -0.90F, 0.00F, 1.20F));
        PartDefinition spike4Data = bodyData.addOrReplaceChild("spike4", CubeListBuilder.create().texOffs(116, 43).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(1.0F, -10.0F, 4.0F, 0.60F, 0.00F, -0.20F));
        PartDefinition spike5Data = bodyData.addOrReplaceChild("spike5", CubeListBuilder.create().texOffs(68, 55).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-3.0F, -9.0F, 3.0F, 0.40F, 0.00F, 0.50F));
        PartDefinition lashR1Data = bodyData.addOrReplaceChild("lash_r1", CubeListBuilder.create().texOffs(64, 43).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(-5.0F, 0.0F, -5.5F, -1.00F, 0.00F, 0.90F));
        PartDefinition lashR2Data = lashR1Data.addOrReplaceChild("lash_r2", CubeListBuilder.create().texOffs(120, 43).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition lashR3Data = lashR2Data.addOrReplaceChild("lash_r3", CubeListBuilder.create().texOffs(0, 50).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition lashR4Data = lashR3Data.addOrReplaceChild("lash_r4", CubeListBuilder.create().texOffs(8, 50).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition lashR5Data = lashR4Data.addOrReplaceChild("lash_r5", CubeListBuilder.create().texOffs(72, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition lashR6Data = lashR5Data.addOrReplaceChild("lash_r6", CubeListBuilder.create().texOffs(76, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition lashR7Data = lashR6Data.addOrReplaceChild("lash_r7", CubeListBuilder.create().texOffs(80, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition lashR8Data = lashR7Data.addOrReplaceChild("lash_r8", CubeListBuilder.create().texOffs(84, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition lashL1Data = bodyData.addOrReplaceChild("lash_l1", CubeListBuilder.create().texOffs(76, 43).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(5.0F, 0.0F, -5.5F, -1.00F, 0.00F, -0.90F));
        PartDefinition lashL2Data = lashL1Data.addOrReplaceChild("lash_l2", CubeListBuilder.create().texOffs(16, 50).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition lashL3Data = lashL2Data.addOrReplaceChild("lash_l3", CubeListBuilder.create().texOffs(24, 50).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition lashL4Data = lashL3Data.addOrReplaceChild("lash_l4", CubeListBuilder.create().texOffs(32, 50).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition lashL5Data = lashL4Data.addOrReplaceChild("lash_l5", CubeListBuilder.create().texOffs(88, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition lashL6Data = lashL5Data.addOrReplaceChild("lash_l6", CubeListBuilder.create().texOffs(92, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition lashL7Data = lashL6Data.addOrReplaceChild("lash_l7", CubeListBuilder.create().texOffs(96, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition lashL8Data = lashL7Data.addOrReplaceChild("lash_l8", CubeListBuilder.create().texOffs(100, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.10F, 0.00F, 0.00F));
        PartDefinition back01Data = bodyData.addOrReplaceChild("back01", CubeListBuilder.create().texOffs(40, 50).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.8F, 2.0F),
                PartPose.offsetAndRotation(-3.0F, -9.0F, 2.0F, 0.42F, 0.00F, 2.68F));
        PartDefinition back02Data = back01Data.addOrReplaceChild("back02", CubeListBuilder.create().texOffs(48, 50).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.8F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back03Data = back02Data.addOrReplaceChild("back03", CubeListBuilder.create().texOffs(104, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back04Data = back03Data.addOrReplaceChild("back04", CubeListBuilder.create().texOffs(108, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back05Data = back04Data.addOrReplaceChild("back05", CubeListBuilder.create().texOffs(112, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back06Data = back05Data.addOrReplaceChild("back06", CubeListBuilder.create().texOffs(116, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back11Data = bodyData.addOrReplaceChild("back11", CubeListBuilder.create().texOffs(56, 50).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.8F, 2.0F),
                PartPose.offsetAndRotation(3.0F, -9.0F, 2.0F, 0.34F, 0.00F, -2.68F));
        PartDefinition back12Data = back11Data.addOrReplaceChild("back12", CubeListBuilder.create().texOffs(64, 50).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.8F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back13Data = back12Data.addOrReplaceChild("back13", CubeListBuilder.create().texOffs(120, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back14Data = back13Data.addOrReplaceChild("back14", CubeListBuilder.create().texOffs(124, 55).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back15Data = back14Data.addOrReplaceChild("back15", CubeListBuilder.create().texOffs(0, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back16Data = back15Data.addOrReplaceChild("back16", CubeListBuilder.create().texOffs(4, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back21Data = bodyData.addOrReplaceChild("back21", CubeListBuilder.create().texOffs(72, 50).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.8F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -10.0F, -1.0F, -0.20F, 0.00F, -3.14F));
        PartDefinition back22Data = back21Data.addOrReplaceChild("back22", CubeListBuilder.create().texOffs(80, 50).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.8F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back23Data = back22Data.addOrReplaceChild("back23", CubeListBuilder.create().texOffs(8, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back24Data = back23Data.addOrReplaceChild("back24", CubeListBuilder.create().texOffs(12, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back25Data = back24Data.addOrReplaceChild("back25", CubeListBuilder.create().texOffs(16, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back26Data = back25Data.addOrReplaceChild("back26", CubeListBuilder.create().texOffs(20, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back31Data = bodyData.addOrReplaceChild("back31", CubeListBuilder.create().texOffs(88, 50).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.8F, 2.0F),
                PartPose.offsetAndRotation(-5.0F, -5.0F, 5.0F, 0.67F, 0.00F, 2.21F));
        PartDefinition back32Data = back31Data.addOrReplaceChild("back32", CubeListBuilder.create().texOffs(96, 50).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.8F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back33Data = back32Data.addOrReplaceChild("back33", CubeListBuilder.create().texOffs(24, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back34Data = back33Data.addOrReplaceChild("back34", CubeListBuilder.create().texOffs(28, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back35Data = back34Data.addOrReplaceChild("back35", CubeListBuilder.create().texOffs(32, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back36Data = back35Data.addOrReplaceChild("back36", CubeListBuilder.create().texOffs(36, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back41Data = bodyData.addOrReplaceChild("back41", CubeListBuilder.create().texOffs(104, 50).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.8F, 2.0F),
                PartPose.offsetAndRotation(5.0F, -5.0F, 5.0F, 0.67F, 0.00F, -2.21F));
        PartDefinition back42Data = back41Data.addOrReplaceChild("back42", CubeListBuilder.create().texOffs(112, 50).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.8F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back43Data = back42Data.addOrReplaceChild("back43", CubeListBuilder.create().texOffs(40, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back44Data = back43Data.addOrReplaceChild("back44", CubeListBuilder.create().texOffs(44, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back45Data = back44Data.addOrReplaceChild("back45", CubeListBuilder.create().texOffs(48, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back46Data = back45Data.addOrReplaceChild("back46", CubeListBuilder.create().texOffs(52, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back51Data = bodyData.addOrReplaceChild("back51", CubeListBuilder.create().texOffs(120, 50).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.8F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, 7.0F, 1.11F, 0.00F, -3.14F));
        PartDefinition back52Data = back51Data.addOrReplaceChild("back52", CubeListBuilder.create().texOffs(0, 55).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.8F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back53Data = back52Data.addOrReplaceChild("back53", CubeListBuilder.create().texOffs(56, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back54Data = back53Data.addOrReplaceChild("back54", CubeListBuilder.create().texOffs(60, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back55Data = back54Data.addOrReplaceChild("back55", CubeListBuilder.create().texOffs(64, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition back56Data = back55Data.addOrReplaceChild("back56", CubeListBuilder.create().texOffs(68, 59).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.8F, 0.0F, -0.25F, 0.00F, 0.00F));
        PartDefinition legRfData = r.addOrReplaceChild("leg_rf", CubeListBuilder.create().texOffs(44, 23).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F).texOffs(92, 34).addBox(-2.5F, 4.0F, -2.5F, 5.0F, 2.0F, 5.0F),
                PartPose.offsetAndRotation(-4.0F, 18.0F, -3.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition legLfData = r.addOrReplaceChild("leg_lf", CubeListBuilder.create().texOffs(60, 23).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F).texOffs(0, 43).addBox(-2.5F, 4.0F, -2.5F, 5.0F, 2.0F, 5.0F),
                PartPose.offsetAndRotation(4.0F, 18.0F, -3.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition legRhData = r.addOrReplaceChild("leg_rh", CubeListBuilder.create().texOffs(76, 23).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F).texOffs(20, 43).addBox(-2.5F, 4.0F, -2.5F, 5.0F, 2.0F, 5.0F),
                PartPose.offsetAndRotation(-4.0F, 18.0F, 4.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition legLhData = r.addOrReplaceChild("leg_lh", CubeListBuilder.create().texOffs(92, 23).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F).texOffs(40, 43).addBox(-2.5F, 4.0F, -2.5F, 5.0F, 2.0F, 5.0F),
                PartPose.offsetAndRotation(4.0F, 18.0F, 4.0F, 0.00F, 0.00F, 0.00F));
        return LayerDefinition.create(modelData, 128, 128);
    }

    @Override
    public void setupAnim(FleshAmalgamEntity entity, float limbAngle, float limbDistance,
                          float age, float headYaw, float headPitch) {
        float attack = entity.getAggroAnim(age - entity.tickCount); // 0~1, 부드럽게 올라가고 내려감
        float strike = attack;
        float hurt = entity.hurtTime > 0 ? entity.hurtTime / 10.0F : 0.0F;
        float death = Math.min(1.0F, entity.deathTime / 20.0F);
        float swing = this.attackTime;
        float lash = entity.getLashAnim(age - entity.tickCount);
        strike = Math.max(strike, lash);
        this.heart0.xScale = 1.0F+(Math.max(0.0F,Mth.sin(age*0.33F+0.0F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F))+0.6F*Math.max(0.0F,Mth.sin(age*0.33F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F-0.9F)))*0.3F;
        this.heart0.yScale = 1.0F+(Math.max(0.0F,Mth.sin(age*0.33F+0.0F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F))+0.6F*Math.max(0.0F,Mth.sin(age*0.33F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F-0.9F)))*0.35F;
        this.heart0.zScale = 1.0F+(Math.max(0.0F,Mth.sin(age*0.33F+0.0F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F))+0.6F*Math.max(0.0F,Mth.sin(age*0.33F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F-0.9F)))*0.3F;
        this.heart1.xScale = 1.0F+(Math.max(0.0F,Mth.sin(age*0.33F+1.7F))*Math.max(0.0F,Mth.sin(age*0.33F+1.7F))*Math.max(0.0F,Mth.sin(age*0.33F+1.7F))*Math.max(0.0F,Mth.sin(age*0.33F+1.7F))+0.6F*Math.max(0.0F,Mth.sin(age*0.33F+1.7F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+1.7F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+1.7F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+1.7F-0.9F)))*0.3F;
        this.heart1.yScale = 1.0F+(Math.max(0.0F,Mth.sin(age*0.33F+1.7F))*Math.max(0.0F,Mth.sin(age*0.33F+1.7F))*Math.max(0.0F,Mth.sin(age*0.33F+1.7F))*Math.max(0.0F,Mth.sin(age*0.33F+1.7F))+0.6F*Math.max(0.0F,Mth.sin(age*0.33F+1.7F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+1.7F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+1.7F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+1.7F-0.9F)))*0.35F;
        this.heart1.zScale = 1.0F+(Math.max(0.0F,Mth.sin(age*0.33F+1.7F))*Math.max(0.0F,Mth.sin(age*0.33F+1.7F))*Math.max(0.0F,Mth.sin(age*0.33F+1.7F))*Math.max(0.0F,Mth.sin(age*0.33F+1.7F))+0.6F*Math.max(0.0F,Mth.sin(age*0.33F+1.7F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+1.7F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+1.7F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+1.7F-0.9F)))*0.3F;
        this.heart2.xScale = 1.0F+(Math.max(0.0F,Mth.sin(age*0.33F+3.1F))*Math.max(0.0F,Mth.sin(age*0.33F+3.1F))*Math.max(0.0F,Mth.sin(age*0.33F+3.1F))*Math.max(0.0F,Mth.sin(age*0.33F+3.1F))+0.6F*Math.max(0.0F,Mth.sin(age*0.33F+3.1F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+3.1F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+3.1F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+3.1F-0.9F)))*0.3F;
        this.heart2.yScale = 1.0F+(Math.max(0.0F,Mth.sin(age*0.33F+3.1F))*Math.max(0.0F,Mth.sin(age*0.33F+3.1F))*Math.max(0.0F,Mth.sin(age*0.33F+3.1F))*Math.max(0.0F,Mth.sin(age*0.33F+3.1F))+0.6F*Math.max(0.0F,Mth.sin(age*0.33F+3.1F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+3.1F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+3.1F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+3.1F-0.9F)))*0.35F;
        this.heart2.zScale = 1.0F+(Math.max(0.0F,Mth.sin(age*0.33F+3.1F))*Math.max(0.0F,Mth.sin(age*0.33F+3.1F))*Math.max(0.0F,Mth.sin(age*0.33F+3.1F))*Math.max(0.0F,Mth.sin(age*0.33F+3.1F))+0.6F*Math.max(0.0F,Mth.sin(age*0.33F+3.1F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+3.1F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+3.1F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+3.1F-0.9F)))*0.3F;
        this.heart3.xScale = 1.0F+(Math.max(0.0F,Mth.sin(age*0.33F+4.4F))*Math.max(0.0F,Mth.sin(age*0.33F+4.4F))*Math.max(0.0F,Mth.sin(age*0.33F+4.4F))*Math.max(0.0F,Mth.sin(age*0.33F+4.4F))+0.6F*Math.max(0.0F,Mth.sin(age*0.33F+4.4F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+4.4F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+4.4F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+4.4F-0.9F)))*0.3F;
        this.heart3.yScale = 1.0F+(Math.max(0.0F,Mth.sin(age*0.33F+4.4F))*Math.max(0.0F,Mth.sin(age*0.33F+4.4F))*Math.max(0.0F,Mth.sin(age*0.33F+4.4F))*Math.max(0.0F,Mth.sin(age*0.33F+4.4F))+0.6F*Math.max(0.0F,Mth.sin(age*0.33F+4.4F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+4.4F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+4.4F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+4.4F-0.9F)))*0.35F;
        this.heart3.zScale = 1.0F+(Math.max(0.0F,Mth.sin(age*0.33F+4.4F))*Math.max(0.0F,Mth.sin(age*0.33F+4.4F))*Math.max(0.0F,Mth.sin(age*0.33F+4.4F))*Math.max(0.0F,Mth.sin(age*0.33F+4.4F))+0.6F*Math.max(0.0F,Mth.sin(age*0.33F+4.4F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+4.4F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+4.4F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+4.4F-0.9F)))*0.3F;
        this.heart4.xScale = 1.0F+(Math.max(0.0F,Mth.sin(age*0.33F+2.4F))*Math.max(0.0F,Mth.sin(age*0.33F+2.4F))*Math.max(0.0F,Mth.sin(age*0.33F+2.4F))*Math.max(0.0F,Mth.sin(age*0.33F+2.4F))+0.6F*Math.max(0.0F,Mth.sin(age*0.33F+2.4F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+2.4F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+2.4F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+2.4F-0.9F)))*0.3F;
        this.heart4.yScale = 1.0F+(Math.max(0.0F,Mth.sin(age*0.33F+2.4F))*Math.max(0.0F,Mth.sin(age*0.33F+2.4F))*Math.max(0.0F,Mth.sin(age*0.33F+2.4F))*Math.max(0.0F,Mth.sin(age*0.33F+2.4F))+0.6F*Math.max(0.0F,Mth.sin(age*0.33F+2.4F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+2.4F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+2.4F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+2.4F-0.9F)))*0.35F;
        this.heart4.zScale = 1.0F+(Math.max(0.0F,Mth.sin(age*0.33F+2.4F))*Math.max(0.0F,Mth.sin(age*0.33F+2.4F))*Math.max(0.0F,Mth.sin(age*0.33F+2.4F))*Math.max(0.0F,Mth.sin(age*0.33F+2.4F))+0.6F*Math.max(0.0F,Mth.sin(age*0.33F+2.4F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+2.4F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+2.4F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+2.4F-0.9F)))*0.3F;
        this.body.xScale = 1.0F+Mth.sin(age*0.08F)*0.02F+(Math.max(0.0F,Mth.sin(age*0.33F+0.0F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F))+0.6F*Math.max(0.0F,Mth.sin(age*0.33F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F-0.9F)))*0.02F;
        this.body.yScale = 1.0F+Mth.sin(age*0.08F+0.6F)*0.025F+(Math.max(0.0F,Mth.sin(age*0.33F+0.0F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F))+0.6F*Math.max(0.0F,Mth.sin(age*0.33F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.33F+0.0F-0.9F)))*0.02F-lash*0.05F;
        this.body.xRot = Mth.sin(limbAngle*0.6662F)*0.04F*limbDistance-attack*0.08F+lash*0.15F;
        this.body.zRot = Mth.sin(limbAngle*0.6662F)*0.07F*limbDistance;
        this.body.yRot = headYaw*0.0175F*0.4F;
        this.body.y = 13.0F+Math.abs(Mth.sin(limbAngle*0.6662F))*0.8F*limbDistance;
        this.mawR.yRot = -0.1F-attack*(0.55F+Mth.sin(age*0.6F)*0.1F)-lash*0.4F-Math.abs(Mth.sin(age*0.05F))*0.08F;
        this.mawL.yRot = 0.1F+attack*(0.55F+Mth.sin(age*0.6F)*0.1F)+lash*0.4F+Math.abs(Mth.sin(age*0.05F))*0.08F;
        this.legRf.xRot = Mth.cos(limbAngle*0.6662F+0F*Mth.PI)*0.7F*limbDistance;
        this.legLh.xRot = Mth.cos(limbAngle*0.6662F+0F*Mth.PI)*0.7F*limbDistance;
        this.legLf.xRot = Mth.cos(limbAngle*0.6662F+1F*Mth.PI)*0.7F*limbDistance;
        this.legRh.xRot = Mth.cos(limbAngle*0.6662F+1F*Mth.PI)*0.7F*limbDistance;
        { // lash_r: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] lashRSegs = {this.lashR2, this.lashR3, this.lashR4, this.lashR5, this.lashR6, this.lashR7, this.lashR8};
            float tw = twitch(age, -0.50F) * 0.50F;
            for (int i = 0; i < lashRSegs.length; i++) {
                float f = (i + 1) / (float) lashRSegs.length;
                float wave = Mth.sin(age * 0.113F - i * 0.55F + -0.50F);
                float live = (0.10F + (0.30F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.90F * f) * 0.571F;
                lashRSegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                lashRSegs[i].zRot = 0.16F * f * Mth.cos(age * 0.079F - i * 0.55F + -0.50F);
            }
            this.lashR1.xRot = -1.00F + Mth.sin(age * 0.056F + -0.50F) * 0.1F + tw * 0.05F;
            this.lashR1.zRot = 0.90F + Mth.cos(age * 0.045F + -0.50F) * 0.08F;
        }
        { // lash_l: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] lashLSegs = {this.lashL2, this.lashL3, this.lashL4, this.lashL5, this.lashL6, this.lashL7, this.lashL8};
            float tw = twitch(age, 1.50F) * 0.50F;
            for (int i = 0; i < lashLSegs.length; i++) {
                float f = (i + 1) / (float) lashLSegs.length;
                float wave = Mth.sin(age * 0.113F - i * 0.55F + 1.50F);
                float live = (0.10F + (0.30F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.90F * f) * 0.571F;
                lashLSegs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                lashLSegs[i].zRot = 0.16F * f * Mth.cos(age * 0.079F - i * 0.55F + 1.50F);
            }
            this.lashL1.xRot = -1.00F + Mth.sin(age * 0.056F + 1.50F) * 0.1F + tw * 0.05F;
            this.lashL1.zRot = -0.90F + Mth.cos(age * 0.045F + 1.50F) * 0.08F;
        }
        { // back0: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] back0Segs = {this.back02, this.back03, this.back04, this.back05, this.back06};
            float tw = twitch(age, 0.00F) * 0.50F;
            for (int i = 0; i < back0Segs.length; i++) {
                float f = (i + 1) / (float) back0Segs.length;
                float wave = Mth.sin(age * 0.099F - i * 0.55F + 0.00F);
                float live = (-0.25F + (0.40F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 0.800F;
                back0Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                back0Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.069F - i * 0.55F + 0.00F);
            }
            this.back01.xRot = 0.42F + Mth.sin(age * 0.050F + 0.00F) * 0.1F + tw * 0.05F;
            this.back01.zRot = 2.68F + Mth.cos(age * 0.040F + 0.00F) * 0.08F;
        }
        { // back1: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] back1Segs = {this.back12, this.back13, this.back14, this.back15, this.back16};
            float tw = twitch(age, 1.10F) * 0.50F;
            for (int i = 0; i < back1Segs.length; i++) {
                float f = (i + 1) / (float) back1Segs.length;
                float wave = Mth.sin(age * 0.099F - i * 0.55F + 1.10F);
                float live = (-0.25F + (0.40F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 0.800F;
                back1Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                back1Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.069F - i * 0.55F + 1.10F);
            }
            this.back11.xRot = 0.34F + Mth.sin(age * 0.050F + 1.10F) * 0.1F + tw * 0.05F;
            this.back11.zRot = -2.68F + Mth.cos(age * 0.040F + 1.10F) * 0.08F;
        }
        { // back2: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] back2Segs = {this.back22, this.back23, this.back24, this.back25, this.back26};
            float tw = twitch(age, 2.20F) * 0.50F;
            for (int i = 0; i < back2Segs.length; i++) {
                float f = (i + 1) / (float) back2Segs.length;
                float wave = Mth.sin(age * 0.099F - i * 0.55F + 2.20F);
                float live = (-0.25F + (0.40F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 0.800F;
                back2Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                back2Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.069F - i * 0.55F + 2.20F);
            }
            this.back21.xRot = -0.20F + Mth.sin(age * 0.050F + 2.20F) * 0.1F + tw * 0.05F;
            this.back21.zRot = -3.14F + Mth.cos(age * 0.040F + 2.20F) * 0.08F;
        }
        { // back3: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] back3Segs = {this.back32, this.back33, this.back34, this.back35, this.back36};
            float tw = twitch(age, 3.30F) * 0.50F;
            for (int i = 0; i < back3Segs.length; i++) {
                float f = (i + 1) / (float) back3Segs.length;
                float wave = Mth.sin(age * 0.099F - i * 0.55F + 3.30F);
                float live = (-0.25F + (0.40F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 0.800F;
                back3Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                back3Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.069F - i * 0.55F + 3.30F);
            }
            this.back31.xRot = 0.67F + Mth.sin(age * 0.050F + 3.30F) * 0.1F + tw * 0.05F;
            this.back31.zRot = 2.21F + Mth.cos(age * 0.040F + 3.30F) * 0.08F;
        }
        { // back4: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] back4Segs = {this.back42, this.back43, this.back44, this.back45, this.back46};
            float tw = twitch(age, 4.40F) * 0.50F;
            for (int i = 0; i < back4Segs.length; i++) {
                float f = (i + 1) / (float) back4Segs.length;
                float wave = Mth.sin(age * 0.099F - i * 0.55F + 4.40F);
                float live = (-0.25F + (0.40F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 0.800F;
                back4Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                back4Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.069F - i * 0.55F + 4.40F);
            }
            this.back41.xRot = 0.67F + Mth.sin(age * 0.050F + 4.40F) * 0.1F + tw * 0.05F;
            this.back41.zRot = -2.21F + Mth.cos(age * 0.040F + 4.40F) * 0.08F;
        }
        { // back5: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] back5Segs = {this.back52, this.back53, this.back54, this.back55, this.back56};
            float tw = twitch(age, 5.50F) * 0.50F;
            for (int i = 0; i < back5Segs.length; i++) {
                float f = (i + 1) / (float) back5Segs.length;
                float wave = Mth.sin(age * 0.099F - i * 0.55F + 5.50F);
                float live = (-0.25F + (0.40F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 0.800F;
                back5Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                back5Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.069F - i * 0.55F + 5.50F);
            }
            this.back51.xRot = 1.11F + Mth.sin(age * 0.050F + 5.50F) * 0.1F + tw * 0.05F;
            this.back51.zRot = -3.14F + Mth.cos(age * 0.040F + 5.50F) * 0.08F;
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
