package com.example.encroach.client.model;

import com.example.encroach.entity.infected.sea.TentacleBinderEntity;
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
 * 촉수 포박충 모델 (텍스처 128x128).
 * Blockbench 에서 "Java Entity (Mojang mappings)"로 내보낸 코드의 createBodyLayer() 로
 * 교체할 수 있습니다. 부위 이름을 똑같이 맞추면 아래 애니메이션(setupAnim)도 그대로 작동합니다.
 */
public class TentacleBinderModel extends EntityModel<TentacleBinderEntity> {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart mantle;
    private final ModelPart headL;
    private final ModelPart drape0;
    private final ModelPart drape2;
    private final ModelPart headR;
    private final ModelPart drape1;
    private final ModelPart drape3;
    private final ModelPart pw00;
    private final ModelPart pw01;
    private final ModelPart pw02;
    private final ModelPart pw03;
    private final ModelPart pw0M;
    private final ModelPart pw10;
    private final ModelPart pw11;
    private final ModelPart pw12;
    private final ModelPart pw13;
    private final ModelPart pw1M;
    private final ModelPart pw20;
    private final ModelPart pw21;
    private final ModelPart pw22;
    private final ModelPart pw23;
    private final ModelPart pw2M;
    private final ModelPart pw30;
    private final ModelPart pw31;
    private final ModelPart pw32;
    private final ModelPart pw33;
    private final ModelPart pw3M;
    private final ModelPart beak;
    private final ModelPart th0;
    private final ModelPart t00;
    private final ModelPart t01;
    private final ModelPart t02;
    private final ModelPart t03;
    private final ModelPart t04;
    private final ModelPart t05;
    private final ModelPart t0H;
    private final ModelPart th1;
    private final ModelPart t10;
    private final ModelPart t11;
    private final ModelPart t12;
    private final ModelPart t13;
    private final ModelPart t14;
    private final ModelPart t15;
    private final ModelPart t1H;
    private final ModelPart th2;
    private final ModelPart t20;
    private final ModelPart t21;
    private final ModelPart t22;
    private final ModelPart t23;
    private final ModelPart t24;
    private final ModelPart t25;
    private final ModelPart t2H;
    private final ModelPart th3;
    private final ModelPart t30;
    private final ModelPart t31;
    private final ModelPart t32;
    private final ModelPart t33;
    private final ModelPart t34;
    private final ModelPart t35;
    private final ModelPart t3H;
    private final ModelPart t3F0;
    private final ModelPart t3F1;
    private final ModelPart t3F2;
    private final ModelPart th4;
    private final ModelPart t40;
    private final ModelPart t41;
    private final ModelPart t42;
    private final ModelPart t43;
    private final ModelPart t44;
    private final ModelPart t45;
    private final ModelPart t4H;
    private final ModelPart t4F0;
    private final ModelPart t4F1;
    private final ModelPart t4F2;
    private final ModelPart th5;
    private final ModelPart t50;
    private final ModelPart t51;
    private final ModelPart t52;
    private final ModelPart t53;
    private final ModelPart t54;
    private final ModelPart t55;
    private final ModelPart t5H;
    private final ModelPart th6;
    private final ModelPart t60;
    private final ModelPart t61;
    private final ModelPart t62;
    private final ModelPart t63;
    private final ModelPart t64;
    private final ModelPart t65;
    private final ModelPart t6H;
    private final ModelPart th7;
    private final ModelPart t70;
    private final ModelPart t71;
    private final ModelPart t72;
    private final ModelPart t73;
    private final ModelPart t74;
    private final ModelPart t75;
    private final ModelPart t7H;

    /** 위장 색 (ARGB, 렌더할 때 곱함) */
    public int tint = -1;

    public TentacleBinderModel(ModelPart root) {
        super(net.minecraft.client.renderer.RenderType::entityTranslucent);
        this.root = root;
        this.body = root.getChild("body");
        this.mantle = this.body.getChild("mantle");
        this.headL = this.mantle.getChild("head_l");
        this.drape0 = this.headL.getChild("drape0");
        this.drape2 = this.headL.getChild("drape2");
        this.headR = this.mantle.getChild("head_r");
        this.drape1 = this.headR.getChild("drape1");
        this.drape3 = this.headR.getChild("drape3");
        this.pw00 = this.mantle.getChild("pw0_0");
        this.pw01 = this.pw00.getChild("pw0_1");
        this.pw02 = this.pw01.getChild("pw0_2");
        this.pw03 = this.pw02.getChild("pw0_3");
        this.pw0M = this.pw03.getChild("pw0_m");
        this.pw10 = this.mantle.getChild("pw1_0");
        this.pw11 = this.pw10.getChild("pw1_1");
        this.pw12 = this.pw11.getChild("pw1_2");
        this.pw13 = this.pw12.getChild("pw1_3");
        this.pw1M = this.pw13.getChild("pw1_m");
        this.pw20 = this.mantle.getChild("pw2_0");
        this.pw21 = this.pw20.getChild("pw2_1");
        this.pw22 = this.pw21.getChild("pw2_2");
        this.pw23 = this.pw22.getChild("pw2_3");
        this.pw2M = this.pw23.getChild("pw2_m");
        this.pw30 = this.mantle.getChild("pw3_0");
        this.pw31 = this.pw30.getChild("pw3_1");
        this.pw32 = this.pw31.getChild("pw3_2");
        this.pw33 = this.pw32.getChild("pw3_3");
        this.pw3M = this.pw33.getChild("pw3_m");
        this.beak = this.body.getChild("beak");
        this.th0 = this.body.getChild("th0");
        this.t00 = this.th0.getChild("t0_0");
        this.t01 = this.t00.getChild("t0_1");
        this.t02 = this.t01.getChild("t0_2");
        this.t03 = this.t02.getChild("t0_3");
        this.t04 = this.t03.getChild("t0_4");
        this.t05 = this.t04.getChild("t0_5");
        this.t0H = this.t05.getChild("t0_h");
        this.th1 = this.body.getChild("th1");
        this.t10 = this.th1.getChild("t1_0");
        this.t11 = this.t10.getChild("t1_1");
        this.t12 = this.t11.getChild("t1_2");
        this.t13 = this.t12.getChild("t1_3");
        this.t14 = this.t13.getChild("t1_4");
        this.t15 = this.t14.getChild("t1_5");
        this.t1H = this.t15.getChild("t1_h");
        this.th2 = this.body.getChild("th2");
        this.t20 = this.th2.getChild("t2_0");
        this.t21 = this.t20.getChild("t2_1");
        this.t22 = this.t21.getChild("t2_2");
        this.t23 = this.t22.getChild("t2_3");
        this.t24 = this.t23.getChild("t2_4");
        this.t25 = this.t24.getChild("t2_5");
        this.t2H = this.t25.getChild("t2_h");
        this.th3 = this.body.getChild("th3");
        this.t30 = this.th3.getChild("t3_0");
        this.t31 = this.t30.getChild("t3_1");
        this.t32 = this.t31.getChild("t3_2");
        this.t33 = this.t32.getChild("t3_3");
        this.t34 = this.t33.getChild("t3_4");
        this.t35 = this.t34.getChild("t3_5");
        this.t3H = this.t35.getChild("t3_h");
        this.t3F0 = this.t3H.getChild("t3_f0");
        this.t3F1 = this.t3H.getChild("t3_f1");
        this.t3F2 = this.t3H.getChild("t3_f2");
        this.th4 = this.body.getChild("th4");
        this.t40 = this.th4.getChild("t4_0");
        this.t41 = this.t40.getChild("t4_1");
        this.t42 = this.t41.getChild("t4_2");
        this.t43 = this.t42.getChild("t4_3");
        this.t44 = this.t43.getChild("t4_4");
        this.t45 = this.t44.getChild("t4_5");
        this.t4H = this.t45.getChild("t4_h");
        this.t4F0 = this.t4H.getChild("t4_f0");
        this.t4F1 = this.t4H.getChild("t4_f1");
        this.t4F2 = this.t4H.getChild("t4_f2");
        this.th5 = this.body.getChild("th5");
        this.t50 = this.th5.getChild("t5_0");
        this.t51 = this.t50.getChild("t5_1");
        this.t52 = this.t51.getChild("t5_2");
        this.t53 = this.t52.getChild("t5_3");
        this.t54 = this.t53.getChild("t5_4");
        this.t55 = this.t54.getChild("t5_5");
        this.t5H = this.t55.getChild("t5_h");
        this.th6 = this.body.getChild("th6");
        this.t60 = this.th6.getChild("t6_0");
        this.t61 = this.t60.getChild("t6_1");
        this.t62 = this.t61.getChild("t6_2");
        this.t63 = this.t62.getChild("t6_3");
        this.t64 = this.t63.getChild("t6_4");
        this.t65 = this.t64.getChild("t6_5");
        this.t6H = this.t65.getChild("t6_h");
        this.th7 = this.body.getChild("th7");
        this.t70 = this.th7.getChild("t7_0");
        this.t71 = this.t70.getChild("t7_1");
        this.t72 = this.t71.getChild("t7_2");
        this.t73 = this.t72.getChild("t7_3");
        this.t74 = this.t73.getChild("t7_4");
        this.t75 = this.t74.getChild("t7_5");
        this.t7H = this.t75.getChild("t7_h");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition r = modelData.getRoot();
        PartDefinition bodyData = r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(72, 0).addBox(-4.0F, -3.0F, -4.0F, 8.0F, 4.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition mantleData = bodyData.addOrReplaceChild("mantle", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -12.0F, -2.5F, 3.0F, 12.0F, 5.0F).texOffs(44, 51).addBox(-2.0F, -4.0F, -3.5F, 4.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 1.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition headLData = mantleData.addOrReplaceChild("head_l", CubeListBuilder.create().texOffs(16, 0).addBox(0.0F, -8.0F, -4.0F, 5.0F, 8.0F, 9.0F).texOffs(104, 0).addBox(0.0F, -12.0F, -3.0F, 4.0F, 4.0F, 7.0F).texOffs(112, 36).addBox(0.0F, -14.0F, -2.0F, 3.0F, 2.0F, 5.0F).texOffs(98, 56).addBox(-1.8F, -11.0F, -3.5F, 2.2F, 1.1F, 1.1F).texOffs(104, 56).addBox(-2.6F, -9.0F, -3.5F, 3.0F, 1.1F, 1.1F).texOffs(112, 56).addBox(-1.8F, -7.0F, -3.5F, 2.2F, 1.1F, 1.1F).texOffs(118, 56).addBox(-2.6F, -3.0F, -3.5F, 3.0F, 1.1F, 1.1F).texOffs(0, 59).addBox(-1.8F, -13.0F, -1.0F, 2.2F, 1.1F, 1.1F).texOffs(6, 59).addBox(-1.8F, -11.0F, -1.0F, 2.2F, 1.1F, 1.1F).texOffs(12, 59).addBox(-2.6F, -9.0F, -1.0F, 3.0F, 1.1F, 1.1F).texOffs(20, 59).addBox(-1.8F, -7.0F, -1.0F, 2.2F, 1.1F, 1.1F).texOffs(26, 59).addBox(-2.6F, -3.0F, -1.0F, 3.0F, 1.1F, 1.1F).texOffs(34, 59).addBox(-1.8F, -13.0F, 1.5F, 2.2F, 1.1F, 1.1F).texOffs(40, 59).addBox(-2.6F, -11.0F, 1.5F, 3.0F, 1.1F, 1.1F).texOffs(48, 59).addBox(-1.8F, -9.0F, 1.5F, 2.2F, 1.1F, 1.1F).texOffs(54, 59).addBox(-1.8F, -7.0F, 1.5F, 2.2F, 1.1F, 1.1F).texOffs(60, 59).addBox(-1.8F, -3.0F, 1.5F, 2.2F, 1.1F, 1.1F).texOffs(66, 59).addBox(-1.8F, -11.0F, 3.5F, 2.2F, 1.1F, 1.1F).texOffs(72, 59).addBox(-1.8F, -9.0F, 3.5F, 2.2F, 1.1F, 1.1F).texOffs(78, 59).addBox(-2.6F, -7.0F, 3.5F, 3.0F, 1.1F, 1.1F).texOffs(86, 59).addBox(-1.8F, -5.0F, 3.5F, 2.2F, 1.1F, 1.1F).texOffs(66, 56).addBox(-0.6F, -13.1F, -3.5F, 1.2F, 1.6F, 1.0F).texOffs(70, 56).addBox(-0.6F, -14.1F, -1.5F, 1.2F, 1.6F, 1.0F).texOffs(74, 56).addBox(-0.6F, -14.1F, 0.5F, 1.2F, 1.6F, 1.0F).texOffs(78, 56).addBox(-0.6F, -13.1F, 2.5F, 1.2F, 1.6F, 1.0F).texOffs(118, 51).addBox(1.5F, -6.0F, 4.5F, 2.0F, 2.0F, 1.0F).texOffs(0, 56).addBox(0.8F, -10.0F, 4.5F, 2.0F, 2.0F, 1.0F).texOffs(6, 56).addBox(3.0F, -3.0F, 4.5F, 2.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition drape0Data = headLData.addOrReplaceChild("drape0", CubeListBuilder.create().texOffs(80, 44).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(4.5F, -1.0F, 2.0F, 0.15F, 0.50F, 0.00F));
        PartDefinition drape2Data = headLData.addOrReplaceChild("drape2", CubeListBuilder.create().texOffs(86, 44).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(4.5F, -1.0F, 4.5F, 0.15F, 0.50F, 0.00F));
        PartDefinition headRData = mantleData.addOrReplaceChild("head_r", CubeListBuilder.create().texOffs(44, 0).addBox(-5.0F, -8.0F, -4.0F, 5.0F, 8.0F, 9.0F).texOffs(0, 17).addBox(-4.0F, -12.0F, -3.0F, 4.0F, 4.0F, 7.0F).texOffs(0, 44).addBox(-3.0F, -14.0F, -2.0F, 3.0F, 2.0F, 5.0F).texOffs(92, 59).addBox(-0.4F, -11.0F, -3.5F, 2.2F, 1.1F, 1.1F).texOffs(98, 59).addBox(-0.4F, -9.0F, -3.5F, 3.0F, 1.1F, 1.1F).texOffs(106, 59).addBox(-0.4F, -7.0F, -3.5F, 2.2F, 1.1F, 1.1F).texOffs(112, 59).addBox(-0.4F, -3.0F, -3.5F, 3.0F, 1.1F, 1.1F).texOffs(120, 59).addBox(-0.4F, -13.0F, -1.0F, 2.2F, 1.1F, 1.1F).texOffs(0, 61).addBox(-0.4F, -11.0F, -1.0F, 2.2F, 1.1F, 1.1F).texOffs(6, 61).addBox(-0.4F, -9.0F, -1.0F, 3.0F, 1.1F, 1.1F).texOffs(14, 61).addBox(-0.4F, -7.0F, -1.0F, 2.2F, 1.1F, 1.1F).texOffs(20, 61).addBox(-0.4F, -3.0F, -1.0F, 3.0F, 1.1F, 1.1F).texOffs(28, 61).addBox(-0.4F, -13.0F, 1.5F, 2.2F, 1.1F, 1.1F).texOffs(34, 61).addBox(-0.4F, -11.0F, 1.5F, 3.0F, 1.1F, 1.1F).texOffs(42, 61).addBox(-0.4F, -9.0F, 1.5F, 2.2F, 1.1F, 1.1F).texOffs(48, 61).addBox(-0.4F, -7.0F, 1.5F, 2.2F, 1.1F, 1.1F).texOffs(54, 61).addBox(-0.4F, -3.0F, 1.5F, 2.2F, 1.1F, 1.1F).texOffs(60, 61).addBox(-0.4F, -11.0F, 3.5F, 2.2F, 1.1F, 1.1F).texOffs(66, 61).addBox(-0.4F, -9.0F, 3.5F, 2.2F, 1.1F, 1.1F).texOffs(72, 61).addBox(-0.4F, -7.0F, 3.5F, 3.0F, 1.1F, 1.1F).texOffs(80, 61).addBox(-0.4F, -5.0F, 3.5F, 2.2F, 1.1F, 1.1F).texOffs(82, 56).addBox(-0.6F, -13.1F, -3.5F, 1.2F, 1.6F, 1.0F).texOffs(86, 56).addBox(-0.6F, -14.1F, -1.5F, 1.2F, 1.6F, 1.0F).texOffs(90, 56).addBox(-0.6F, -14.1F, 0.5F, 1.2F, 1.6F, 1.0F).texOffs(94, 56).addBox(-0.6F, -13.1F, 2.5F, 1.2F, 1.6F, 1.0F).texOffs(12, 56).addBox(-3.5F, -6.0F, 4.5F, 2.0F, 2.0F, 1.0F).texOffs(18, 56).addBox(-2.8F, -10.0F, 4.5F, 2.0F, 2.0F, 1.0F).texOffs(24, 56).addBox(-5.0F, -3.0F, 4.5F, 2.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition drape1Data = headRData.addOrReplaceChild("drape1", CubeListBuilder.create().texOffs(118, 17).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 7.0F, 1.0F),
                PartPose.offsetAndRotation(-4.5F, -1.0F, 2.0F, 0.15F, -0.50F, 0.00F));
        PartDefinition drape3Data = headRData.addOrReplaceChild("drape3", CubeListBuilder.create().texOffs(0, 28).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 7.0F, 1.0F),
                PartPose.offsetAndRotation(-4.5F, -1.0F, 4.5F, 0.15F, -0.50F, 0.00F));
        PartDefinition pw00Data = mantleData.addOrReplaceChild("pw0_0", CubeListBuilder.create().texOffs(124, 44).addBox(-0.8F, -3.5F, -0.8F, 1.6F, 4.0F, 1.6F),
                PartPose.offsetAndRotation(0.4F, -6.0F, -1.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition pw01Data = pw00Data.addOrReplaceChild("pw0_1", CubeListBuilder.create().texOffs(12, 51).addBox(-0.7F, -3.5F, -0.7F, 1.4F, 4.0F, 1.4F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition pw02Data = pw01Data.addOrReplaceChild("pw0_2", CubeListBuilder.create().texOffs(28, 51).addBox(-0.6F, -3.5F, -0.6F, 1.2F, 4.0F, 1.2F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition pw03Data = pw02Data.addOrReplaceChild("pw0_3", CubeListBuilder.create().texOffs(54, 51).addBox(-0.5F, -3.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition pw0MData = pw03Data.addOrReplaceChild("pw0_m", CubeListBuilder.create().texOffs(86, 51).addBox(-1.0F, -1.5F, -1.0F, 2.0F, 1.5F, 2.0F).texOffs(8, 63).addBox(-0.9F, -2.3F, -0.9F, 0.6F, 1.0F, 0.6F).texOffs(8, 63).addBox(0.3F, -2.3F, -0.9F, 0.6F, 1.0F, 0.6F).texOffs(8, 63).addBox(-0.9F, -2.3F, 0.3F, 0.6F, 1.0F, 0.6F).texOffs(8, 63).addBox(0.3F, -2.3F, 0.3F, 0.6F, 1.0F, 0.6F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition pw10Data = mantleData.addOrReplaceChild("pw1_0", CubeListBuilder.create().texOffs(0, 51).addBox(-0.8F, -3.5F, -0.8F, 1.6F, 4.0F, 1.6F),
                PartPose.offsetAndRotation(-0.4F, -6.0F, 1.2F, 0.00F, 1.60F, 0.00F));
        PartDefinition pw11Data = pw10Data.addOrReplaceChild("pw1_1", CubeListBuilder.create().texOffs(16, 51).addBox(-0.7F, -3.5F, -0.7F, 1.4F, 4.0F, 1.4F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition pw12Data = pw11Data.addOrReplaceChild("pw1_2", CubeListBuilder.create().texOffs(32, 51).addBox(-0.6F, -3.5F, -0.6F, 1.2F, 4.0F, 1.2F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition pw13Data = pw12Data.addOrReplaceChild("pw1_3", CubeListBuilder.create().texOffs(58, 51).addBox(-0.5F, -3.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition pw1MData = pw13Data.addOrReplaceChild("pw1_m", CubeListBuilder.create().texOffs(94, 51).addBox(-1.0F, -1.5F, -1.0F, 2.0F, 1.5F, 2.0F).texOffs(8, 63).addBox(-0.9F, -2.3F, -0.9F, 0.6F, 1.0F, 0.6F).texOffs(8, 63).addBox(0.3F, -2.3F, -0.9F, 0.6F, 1.0F, 0.6F).texOffs(8, 63).addBox(-0.9F, -2.3F, 0.3F, 0.6F, 1.0F, 0.6F).texOffs(8, 63).addBox(0.3F, -2.3F, 0.3F, 0.6F, 1.0F, 0.6F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition pw20Data = mantleData.addOrReplaceChild("pw2_0", CubeListBuilder.create().texOffs(4, 51).addBox(-0.8F, -3.5F, -0.8F, 1.6F, 4.0F, 1.6F),
                PartPose.offsetAndRotation(0.3F, -6.0F, 0.3F, 0.00F, 3.10F, 0.00F));
        PartDefinition pw21Data = pw20Data.addOrReplaceChild("pw2_1", CubeListBuilder.create().texOffs(20, 51).addBox(-0.7F, -3.5F, -0.7F, 1.4F, 4.0F, 1.4F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition pw22Data = pw21Data.addOrReplaceChild("pw2_2", CubeListBuilder.create().texOffs(36, 51).addBox(-0.6F, -3.5F, -0.6F, 1.2F, 4.0F, 1.2F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition pw23Data = pw22Data.addOrReplaceChild("pw2_3", CubeListBuilder.create().texOffs(62, 51).addBox(-0.5F, -3.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition pw2MData = pw23Data.addOrReplaceChild("pw2_m", CubeListBuilder.create().texOffs(102, 51).addBox(-1.0F, -1.5F, -1.0F, 2.0F, 1.5F, 2.0F).texOffs(8, 63).addBox(-0.9F, -2.3F, -0.9F, 0.6F, 1.0F, 0.6F).texOffs(8, 63).addBox(0.3F, -2.3F, -0.9F, 0.6F, 1.0F, 0.6F).texOffs(8, 63).addBox(-0.9F, -2.3F, 0.3F, 0.6F, 1.0F, 0.6F).texOffs(8, 63).addBox(0.3F, -2.3F, 0.3F, 0.6F, 1.0F, 0.6F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition pw30Data = mantleData.addOrReplaceChild("pw3_0", CubeListBuilder.create().texOffs(8, 51).addBox(-0.8F, -3.5F, -0.8F, 1.6F, 4.0F, 1.6F),
                PartPose.offsetAndRotation(-0.3F, -6.0F, -0.4F, 0.00F, 4.70F, 0.00F));
        PartDefinition pw31Data = pw30Data.addOrReplaceChild("pw3_1", CubeListBuilder.create().texOffs(24, 51).addBox(-0.7F, -3.5F, -0.7F, 1.4F, 4.0F, 1.4F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition pw32Data = pw31Data.addOrReplaceChild("pw3_2", CubeListBuilder.create().texOffs(40, 51).addBox(-0.6F, -3.5F, -0.6F, 1.2F, 4.0F, 1.2F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition pw33Data = pw32Data.addOrReplaceChild("pw3_3", CubeListBuilder.create().texOffs(66, 51).addBox(-0.5F, -3.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition pw3MData = pw33Data.addOrReplaceChild("pw3_m", CubeListBuilder.create().texOffs(110, 51).addBox(-1.0F, -1.5F, -1.0F, 2.0F, 1.5F, 2.0F).texOffs(8, 63).addBox(-0.9F, -2.3F, -0.9F, 0.6F, 1.0F, 0.6F).texOffs(8, 63).addBox(0.3F, -2.3F, -0.9F, 0.6F, 1.0F, 0.6F).texOffs(8, 63).addBox(-0.9F, -2.3F, 0.3F, 0.6F, 1.0F, 0.6F).texOffs(8, 63).addBox(0.3F, -2.3F, 0.3F, 0.6F, 1.0F, 0.6F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition beakData = bodyData.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(70, 51).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 1.0F, 4.0F).texOffs(86, 61).addBox(-2.0F, 0.0F, -2.0F, 1.0F, 1.0F, 1.0F).texOffs(90, 61).addBox(1.0F, -0.5F, -2.0F, 1.0F, 1.0F, 1.0F).texOffs(94, 61).addBox(-2.0F, -0.5F, 1.0F, 1.0F, 1.0F, 1.0F).texOffs(98, 61).addBox(1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F).texOffs(102, 61).addBox(-0.5F, -0.5F, -2.5F, 1.0F, 1.0F, 1.0F).texOffs(106, 61).addBox(-0.5F, -0.5F, 1.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition th0Data = bodyData.addOrReplaceChild("th0", CubeListBuilder.create(),
                PartPose.offsetAndRotation(1.2F, 1.0F, 3.0F, 0.90F, 0.39F, 0.00F));
        PartDefinition t00Data = th0Data.addOrReplaceChild("t0_0", CubeListBuilder.create().texOffs(22, 17).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t01Data = t00Data.addOrReplaceChild("t0_1", CubeListBuilder.create().texOffs(6, 28).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t02Data = t01Data.addOrReplaceChild("t0_2", CubeListBuilder.create().texOffs(18, 28).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t03Data = t02Data.addOrReplaceChild("t0_3", CubeListBuilder.create().texOffs(16, 44).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t04Data = t03Data.addOrReplaceChild("t0_4", CubeListBuilder.create().texOffs(26, 28).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t05Data = t04Data.addOrReplaceChild("t0_5", CubeListBuilder.create().texOffs(92, 44).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t0HData = t05Data.addOrReplaceChild("t0_h", CubeListBuilder.create().texOffs(30, 56).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F).texOffs(110, 61).addBox(-0.5F, 1.0F, -1.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition th1Data = bodyData.addOrReplaceChild("th1", CubeListBuilder.create(),
                PartPose.offsetAndRotation(3.0F, 1.0F, 1.2F, 0.90F, 1.18F, 0.00F));
        PartDefinition t10Data = th1Data.addOrReplaceChild("t1_0", CubeListBuilder.create().texOffs(34, 17).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t11Data = t10Data.addOrReplaceChild("t1_1", CubeListBuilder.create().texOffs(34, 28).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t12Data = t11Data.addOrReplaceChild("t1_2", CubeListBuilder.create().texOffs(46, 28).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t13Data = t12Data.addOrReplaceChild("t1_3", CubeListBuilder.create().texOffs(24, 44).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t14Data = t13Data.addOrReplaceChild("t1_4", CubeListBuilder.create().texOffs(54, 28).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t15Data = t14Data.addOrReplaceChild("t1_5", CubeListBuilder.create().texOffs(96, 44).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t1HData = t15Data.addOrReplaceChild("t1_h", CubeListBuilder.create().texOffs(34, 56).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F).texOffs(114, 61).addBox(-0.5F, 1.0F, -1.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition th2Data = bodyData.addOrReplaceChild("th2", CubeListBuilder.create(),
                PartPose.offsetAndRotation(3.0F, 1.0F, -1.2F, 0.90F, 1.96F, 0.00F));
        PartDefinition t20Data = th2Data.addOrReplaceChild("t2_0", CubeListBuilder.create().texOffs(46, 17).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t21Data = t20Data.addOrReplaceChild("t2_1", CubeListBuilder.create().texOffs(62, 28).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t22Data = t21Data.addOrReplaceChild("t2_2", CubeListBuilder.create().texOffs(74, 28).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t23Data = t22Data.addOrReplaceChild("t2_3", CubeListBuilder.create().texOffs(32, 44).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t24Data = t23Data.addOrReplaceChild("t2_4", CubeListBuilder.create().texOffs(82, 28).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t25Data = t24Data.addOrReplaceChild("t2_5", CubeListBuilder.create().texOffs(100, 44).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t2HData = t25Data.addOrReplaceChild("t2_h", CubeListBuilder.create().texOffs(38, 56).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F).texOffs(118, 61).addBox(-0.5F, 1.0F, -1.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition th3Data = bodyData.addOrReplaceChild("th3", CubeListBuilder.create(),
                PartPose.offsetAndRotation(1.2F, 1.0F, -3.0F, 0.90F, 2.75F, 0.00F));
        PartDefinition t30Data = th3Data.addOrReplaceChild("t3_0", CubeListBuilder.create().texOffs(58, 17).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t31Data = t30Data.addOrReplaceChild("t3_1", CubeListBuilder.create().texOffs(90, 28).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t32Data = t31Data.addOrReplaceChild("t3_2", CubeListBuilder.create().texOffs(102, 28).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t33Data = t32Data.addOrReplaceChild("t3_3", CubeListBuilder.create().texOffs(40, 44).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t34Data = t33Data.addOrReplaceChild("t3_4", CubeListBuilder.create().texOffs(110, 28).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t35Data = t34Data.addOrReplaceChild("t3_5", CubeListBuilder.create().texOffs(104, 44).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t3HData = t35Data.addOrReplaceChild("t3_h", CubeListBuilder.create().texOffs(42, 56).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t3F0Data = t3HData.addOrReplaceChild("t3_f0", CubeListBuilder.create().texOffs(66, 56).addBox(-0.4F, 0.0F, -0.4F, 0.8F, 2.0F, 0.8F),
                PartPose.offsetAndRotation(-0.8F, 2.0F, -0.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition t3F1Data = t3HData.addOrReplaceChild("t3_f1", CubeListBuilder.create().texOffs(66, 56).addBox(-0.4F, 0.0F, -0.4F, 0.8F, 2.0F, 0.8F),
                PartPose.offsetAndRotation(0.0F, 2.0F, -0.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition t3F2Data = t3HData.addOrReplaceChild("t3_f2", CubeListBuilder.create().texOffs(66, 56).addBox(-0.4F, 0.0F, -0.4F, 0.8F, 2.0F, 0.8F),
                PartPose.offsetAndRotation(0.8F, 2.0F, -0.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition th4Data = bodyData.addOrReplaceChild("th4", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-1.2F, 1.0F, -3.0F, 0.90F, 3.53F, 0.00F));
        PartDefinition t40Data = th4Data.addOrReplaceChild("t4_0", CubeListBuilder.create().texOffs(70, 17).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t41Data = t40Data.addOrReplaceChild("t4_1", CubeListBuilder.create().texOffs(0, 36).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t42Data = t41Data.addOrReplaceChild("t4_2", CubeListBuilder.create().texOffs(12, 36).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t43Data = t42Data.addOrReplaceChild("t4_3", CubeListBuilder.create().texOffs(48, 44).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t44Data = t43Data.addOrReplaceChild("t4_4", CubeListBuilder.create().texOffs(20, 36).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t45Data = t44Data.addOrReplaceChild("t4_5", CubeListBuilder.create().texOffs(108, 44).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t4HData = t45Data.addOrReplaceChild("t4_h", CubeListBuilder.create().texOffs(48, 56).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t4F0Data = t4HData.addOrReplaceChild("t4_f0", CubeListBuilder.create().texOffs(66, 56).addBox(-0.4F, 0.0F, -0.4F, 0.8F, 2.0F, 0.8F),
                PartPose.offsetAndRotation(-0.8F, 2.0F, -0.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition t4F1Data = t4HData.addOrReplaceChild("t4_f1", CubeListBuilder.create().texOffs(66, 56).addBox(-0.4F, 0.0F, -0.4F, 0.8F, 2.0F, 0.8F),
                PartPose.offsetAndRotation(0.0F, 2.0F, -0.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition t4F2Data = t4HData.addOrReplaceChild("t4_f2", CubeListBuilder.create().texOffs(66, 56).addBox(-0.4F, 0.0F, -0.4F, 0.8F, 2.0F, 0.8F),
                PartPose.offsetAndRotation(0.8F, 2.0F, -0.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition th5Data = bodyData.addOrReplaceChild("th5", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-3.0F, 1.0F, -1.2F, 0.90F, 4.32F, 0.00F));
        PartDefinition t50Data = th5Data.addOrReplaceChild("t5_0", CubeListBuilder.create().texOffs(82, 17).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t51Data = t50Data.addOrReplaceChild("t5_1", CubeListBuilder.create().texOffs(28, 36).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t52Data = t51Data.addOrReplaceChild("t5_2", CubeListBuilder.create().texOffs(40, 36).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t53Data = t52Data.addOrReplaceChild("t5_3", CubeListBuilder.create().texOffs(56, 44).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t54Data = t53Data.addOrReplaceChild("t5_4", CubeListBuilder.create().texOffs(48, 36).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t55Data = t54Data.addOrReplaceChild("t5_5", CubeListBuilder.create().texOffs(112, 44).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t5HData = t55Data.addOrReplaceChild("t5_h", CubeListBuilder.create().texOffs(54, 56).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F).texOffs(122, 61).addBox(-0.5F, 1.0F, -1.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition th6Data = bodyData.addOrReplaceChild("th6", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-3.0F, 1.0F, 1.2F, 0.90F, 5.11F, 0.00F));
        PartDefinition t60Data = th6Data.addOrReplaceChild("t6_0", CubeListBuilder.create().texOffs(94, 17).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t61Data = t60Data.addOrReplaceChild("t6_1", CubeListBuilder.create().texOffs(56, 36).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t62Data = t61Data.addOrReplaceChild("t6_2", CubeListBuilder.create().texOffs(68, 36).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t63Data = t62Data.addOrReplaceChild("t6_3", CubeListBuilder.create().texOffs(64, 44).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t64Data = t63Data.addOrReplaceChild("t6_4", CubeListBuilder.create().texOffs(76, 36).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t65Data = t64Data.addOrReplaceChild("t6_5", CubeListBuilder.create().texOffs(116, 44).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t6HData = t65Data.addOrReplaceChild("t6_h", CubeListBuilder.create().texOffs(58, 56).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F).texOffs(0, 63).addBox(-0.5F, 1.0F, -1.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition th7Data = bodyData.addOrReplaceChild("th7", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-1.2F, 1.0F, 3.0F, 0.90F, 5.89F, 0.00F));
        PartDefinition t70Data = th7Data.addOrReplaceChild("t7_0", CubeListBuilder.create().texOffs(106, 17).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t71Data = t70Data.addOrReplaceChild("t7_1", CubeListBuilder.create().texOffs(84, 36).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t72Data = t71Data.addOrReplaceChild("t7_2", CubeListBuilder.create().texOffs(96, 36).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t73Data = t72Data.addOrReplaceChild("t7_3", CubeListBuilder.create().texOffs(72, 44).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t74Data = t73Data.addOrReplaceChild("t7_4", CubeListBuilder.create().texOffs(104, 36).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t75Data = t74Data.addOrReplaceChild("t7_5", CubeListBuilder.create().texOffs(120, 44).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t7HData = t75Data.addOrReplaceChild("t7_h", CubeListBuilder.create().texOffs(62, 56).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F).texOffs(4, 63).addBox(-0.5F, 1.0F, -1.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        return LayerDefinition.create(modelData, 128, 128);
    }

    @Override
    public void setupAnim(TentacleBinderEntity entity, float limbAngle, float limbDistance,
                          float age, float headYaw, float headPitch) {
        this.tint = entity.getCamoTint(age - entity.tickCount);
        float attack = entity.getAggroAnim(age - entity.tickCount); // 0~1, 부드럽게 올라가고 내려감
        float strike = attack;
        float hurt = entity.hurtTime > 0 ? entity.hurtTime / 10.0F : 0.0F;
        float death = Math.min(1.0F, entity.deathTime / 20.0F);
        float swing = this.attackTime;
        float swim = entity.getSwimAnim(age - entity.tickCount);
        float land = entity.getLandAnim(age - entity.tickCount);
        float camo = entity.getCamoAnim(age - entity.tickCount);
        float grab = entity.getGrabAnim(age - entity.tickCount);
        float dth = entity.getDeathAnim(age - entity.tickCount);
        float gt = entity.getFxT(0, age - entity.tickCount);
        float it = entity.getFxT(1, age - entity.tickCount);
        float at = entity.getFxT(2, age - entity.tickCount);
        float GW = Curve.ease(gt, 0F,0F, 9F,1F, 10F,0.6F, 12F,0F);
        float GS = Curve.ease(gt, 9F,0F, 12F,1F, 16F,0.7F, 22F,0F);
        float IK = Curve.ease(it, 0F,0F, 5F,1F, 7F,1.2F, 14F,0F);
        float AM = Curve.ease(at, 0F,0F, 2F,1F, 6F,0.8F, 12F,0F);
        float JET = 0.5F+0.5F*Mth.sin(age*0.35F);
        float FLAT = camo*(1.0F-AM);
        float CVA = Mth.sin(age*2.4F)*Math.max(0.0F, 1.0F-Math.abs(dth-0.22F)*4.5F);
        float LIMP = Math.min(1.0F, Math.max(0.0F, dth*1.8F-0.5F));
        float SQ = grab*(0.5F+0.5F*Mth.sin(age*0.45F));
        float MAW = Math.min(1.0F, GW*0.9F+GS*0.7F+grab*0.55F+SQ*0.25F+IK*1.1F+AM*1.0F+hurt*0.25F+CVA*0.3F+LIMP*0.4F);
        float MS = 1.0F+Mth.sin(age*0.1F)*0.05F+swim*(0.16F*JET-0.08F)-IK*0.22F+AM*0.12F-SQ*0.05F;
        float OPN = MAW*0.95F+Mth.sin(age*0.6F)*SQ*0.08F+Mth.sin(age*0.21F)*0.03F;
        this.body.xRot = swim*1.2F*(1.0F-grab)+LIMP*0.4F+CVA*0.15F;
        this.body.zRot = CVA*0.25F+LIMP*0.5F+Mth.sin(age*2.0F)*hurt*0.12F;
        this.body.y = 6.0F+FLAT*14.0F+LIMP*4.0F-AM*3.0F;
        this.mantle.xScale = MS+FLAT*0.15F;
        this.mantle.zScale = MS+FLAT*0.15F;
        this.mantle.yScale = MS-FLAT*0.45F+AM*0.1F;
        this.mantle.xRot = -0.3F+Mth.sin(age*0.07F)*0.06F-swim*0.15F+LIMP*0.3F+FLAT*0.3F-GW*0.15F+GS*0.2F;
        this.headL.zRot = -OPN;
        this.headR.zRot = OPN;
        this.pw00.yScale = Math.max(0.05F, Math.min(1.0F, MAW*1.4F-0.25F));
        this.pw00.xRot = 0.25F+Mth.sin(age*0.33F+0.0F)*0.35F*MAW+IK*0.3F+GS*0.4F;
        this.pw01.xRot = Mth.sin(age*0.42F-0.8F+0.0F)*0.45F*MAW-CVA*0.3F;
        this.pw02.xRot = Mth.sin(age*0.42F-1.6F+0.0F)*0.45F*MAW-CVA*0.3F;
        this.pw03.xRot = Mth.sin(age*0.42F-2.4F+0.0F)*0.45F*MAW-CVA*0.3F;
        this.pw0M.xScale = 1.0F+Math.max(0.0F, Mth.sin(age*0.7F+0F))*0.35F*MAW;
        this.pw10.yScale = Math.max(0.05F, Math.min(1.0F, MAW*1.4F-0.25F));
        this.pw10.xRot = 0.25F+Mth.sin(age*0.33F+1.7F)*0.35F*MAW+IK*0.3F+GS*0.4F;
        this.pw11.xRot = Mth.sin(age*0.42F-0.8F+1.3F)*0.45F*MAW-CVA*0.3F;
        this.pw12.xRot = Mth.sin(age*0.42F-1.6F+1.3F)*0.45F*MAW-CVA*0.3F;
        this.pw13.xRot = Mth.sin(age*0.42F-2.4F+1.3F)*0.45F*MAW-CVA*0.3F;
        this.pw1M.xScale = 1.0F+Math.max(0.0F, Mth.sin(age*0.7F+1F))*0.35F*MAW;
        this.pw20.yScale = Math.max(0.05F, Math.min(1.0F, MAW*1.4F-0.25F));
        this.pw20.xRot = 0.25F+Mth.sin(age*0.33F+3.4F)*0.35F*MAW+IK*0.3F+GS*0.4F;
        this.pw21.xRot = Mth.sin(age*0.42F-0.8F+2.6F)*0.45F*MAW-CVA*0.3F;
        this.pw22.xRot = Mth.sin(age*0.42F-1.6F+2.6F)*0.45F*MAW-CVA*0.3F;
        this.pw23.xRot = Mth.sin(age*0.42F-2.4F+2.6F)*0.45F*MAW-CVA*0.3F;
        this.pw2M.xScale = 1.0F+Math.max(0.0F, Mth.sin(age*0.7F+2F))*0.35F*MAW;
        this.pw30.yScale = Math.max(0.05F, Math.min(1.0F, MAW*1.4F-0.25F));
        this.pw30.xRot = 0.25F+Mth.sin(age*0.33F+5.1F)*0.35F*MAW+IK*0.3F+GS*0.4F;
        this.pw31.xRot = Mth.sin(age*0.42F-0.8F+3.9F)*0.45F*MAW-CVA*0.3F;
        this.pw32.xRot = Mth.sin(age*0.42F-1.6F+3.9F)*0.45F*MAW-CVA*0.3F;
        this.pw33.xRot = Mth.sin(age*0.42F-2.4F+3.9F)*0.45F*MAW-CVA*0.3F;
        this.pw3M.xScale = 1.0F+Math.max(0.0F, Mth.sin(age*0.7F+3F))*0.35F*MAW;
        this.beak.xRot = Math.abs(Mth.sin(age*0.2F))*0.15F+grab*0.3F+IK*0.4F;
        this.th0.xRot = (1.3F-swim*(0.7F+0.3F*JET)+FLAT*0.28F-hurt*0.6F+AM*0.75F+LIMP*0.55F+Mth.sin(age*0.09F+0F)*0.08F+IK*0.35F);
        this.t00.xRot = (Mth.sin(age*0.12F-0.00F+0.0F)*0.2F+Mth.sin(age*0.31F-0.00F+0.0F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-0.0F)*0.2F+CVA*Mth.sin(age*1.7F+0F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+0.0F)*0.25F;
        this.t01.xRot = (Mth.sin(age*0.12F-0.55F+0.0F)*0.2F+Mth.sin(age*0.31F-0.90F+0.0F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-0.6F)*0.2F+CVA*Mth.sin(age*1.7F+1F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+0.7F)*0.25F;
        this.t02.xRot = (Mth.sin(age*0.12F-1.10F+0.0F)*0.2F+Mth.sin(age*0.31F-1.80F+0.0F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-1.2F)*0.2F+CVA*Mth.sin(age*1.7F+2F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+1.4F)*0.25F;
        this.t03.xRot = (Mth.sin(age*0.12F-1.65F+0.0F)*0.2F+Mth.sin(age*0.31F-2.70F+0.0F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-1.8F)*0.2F+CVA*Mth.sin(age*1.7F+3F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+2.1F)*0.25F;
        this.t04.xRot = (Mth.sin(age*0.12F-2.20F+0.0F)*0.2F+Mth.sin(age*0.31F-3.60F+0.0F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-2.4F)*0.2F+CVA*Mth.sin(age*1.7F+4F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+2.8F)*0.25F;
        this.t05.xRot = (Mth.sin(age*0.12F-2.75F+0.0F)*0.2F+Mth.sin(age*0.31F-4.50F+0.0F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-3.0F)*0.2F+CVA*Mth.sin(age*1.7F+5F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+3.5F)*0.25F;
        this.th1.xRot = (1.3F-swim*(0.7F+0.3F*JET)+FLAT*0.28F-hurt*0.6F+AM*0.75F+LIMP*0.55F+Mth.sin(age*0.09F+1F)*0.08F+IK*0.35F);
        this.t10.xRot = (Mth.sin(age*0.12F-0.00F+0.8F)*0.2F+Mth.sin(age*0.31F-0.00F+2.3F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-0.0F)*0.2F+CVA*Mth.sin(age*1.7F+1F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+1.0F)*0.25F;
        this.t11.xRot = (Mth.sin(age*0.12F-0.55F+0.8F)*0.2F+Mth.sin(age*0.31F-0.90F+2.3F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-0.6F)*0.2F+CVA*Mth.sin(age*1.7F+2F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+1.7F)*0.25F;
        this.t12.xRot = (Mth.sin(age*0.12F-1.10F+0.8F)*0.2F+Mth.sin(age*0.31F-1.80F+2.3F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-1.2F)*0.2F+CVA*Mth.sin(age*1.7F+3F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+2.4F)*0.25F;
        this.t13.xRot = (Mth.sin(age*0.12F-1.65F+0.8F)*0.2F+Mth.sin(age*0.31F-2.70F+2.3F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-1.8F)*0.2F+CVA*Mth.sin(age*1.7F+4F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+3.1F)*0.25F;
        this.t14.xRot = (Mth.sin(age*0.12F-2.20F+0.8F)*0.2F+Mth.sin(age*0.31F-3.60F+2.3F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-2.4F)*0.2F+CVA*Mth.sin(age*1.7F+5F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+3.8F)*0.25F;
        this.t15.xRot = (Mth.sin(age*0.12F-2.75F+0.8F)*0.2F+Mth.sin(age*0.31F-4.50F+2.3F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-3.0F)*0.2F+CVA*Mth.sin(age*1.7F+6F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+4.5F)*0.25F;
        this.th2.xRot = (1.3F-swim*(0.7F+0.3F*JET)+FLAT*0.28F-hurt*0.6F+AM*0.75F+LIMP*0.55F+Mth.sin(age*0.09F+2F)*0.08F+IK*0.35F);
        this.t20.xRot = (Mth.sin(age*0.12F-0.00F+1.6F)*0.2F+Mth.sin(age*0.31F-0.00F+4.6F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-0.0F)*0.2F+CVA*Mth.sin(age*1.7F+2F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+2.0F)*0.25F;
        this.t21.xRot = (Mth.sin(age*0.12F-0.55F+1.6F)*0.2F+Mth.sin(age*0.31F-0.90F+4.6F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-0.6F)*0.2F+CVA*Mth.sin(age*1.7F+3F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+2.7F)*0.25F;
        this.t22.xRot = (Mth.sin(age*0.12F-1.10F+1.6F)*0.2F+Mth.sin(age*0.31F-1.80F+4.6F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-1.2F)*0.2F+CVA*Mth.sin(age*1.7F+4F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+3.4F)*0.25F;
        this.t23.xRot = (Mth.sin(age*0.12F-1.65F+1.6F)*0.2F+Mth.sin(age*0.31F-2.70F+4.6F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-1.8F)*0.2F+CVA*Mth.sin(age*1.7F+5F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+4.1F)*0.25F;
        this.t24.xRot = (Mth.sin(age*0.12F-2.20F+1.6F)*0.2F+Mth.sin(age*0.31F-3.60F+4.6F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-2.4F)*0.2F+CVA*Mth.sin(age*1.7F+6F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+4.8F)*0.25F;
        this.t25.xRot = (Mth.sin(age*0.12F-2.75F+1.6F)*0.2F+Mth.sin(age*0.31F-4.50F+4.6F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-3.0F)*0.2F+CVA*Mth.sin(age*1.7F+7F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+5.5F)*0.25F;
        this.th3.xRot = (1.3F-swim*(0.7F+0.3F*JET)+FLAT*0.28F-hurt*0.6F+AM*0.75F+LIMP*0.55F+Mth.sin(age*0.09F+3F)*0.08F+IK*0.35F)*(1.0F-Math.min(1.0F, GW+GS+grab))+GW*2.45F+GS*1.5F+grab*1.3F;
        this.th3.yScale = 1.0F+GS*1.4F+grab*0.3F-GW*0.15F;
        this.th3.yRot = 2.7489F+(1.0F)*(GS*0.3F+grab*0.3F+GW*0.15F);
        this.t30.xRot = (Mth.sin(age*0.12F-0.00F+2.4F)*0.2F+Mth.sin(age*0.31F-0.00F+6.9F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-0.0F)*0.2F+CVA*Mth.sin(age*1.7F+3F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+GW*0.25F-GS*0.05F-grab*(0.45F+0.15F*SQ);
        this.t31.xRot = (Mth.sin(age*0.12F-0.55F+2.4F)*0.2F+Mth.sin(age*0.31F-0.90F+6.9F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-0.6F)*0.2F+CVA*Mth.sin(age*1.7F+4F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+GW*0.30F-GS*0.05F-grab*(0.45F+0.15F*SQ);
        this.t32.xRot = (Mth.sin(age*0.12F-1.10F+2.4F)*0.2F+Mth.sin(age*0.31F-1.80F+6.9F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-1.2F)*0.2F+CVA*Mth.sin(age*1.7F+5F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+GW*0.35F-GS*0.05F-grab*(0.45F+0.15F*SQ);
        this.t33.xRot = (Mth.sin(age*0.12F-1.65F+2.4F)*0.2F+Mth.sin(age*0.31F-2.70F+6.9F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-1.8F)*0.2F+CVA*Mth.sin(age*1.7F+6F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+GW*0.40F-GS*0.05F-grab*(0.45F+0.15F*SQ);
        this.t34.xRot = (Mth.sin(age*0.12F-2.20F+2.4F)*0.2F+Mth.sin(age*0.31F-3.60F+6.9F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-2.4F)*0.2F+CVA*Mth.sin(age*1.7F+7F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+GW*0.45F-GS*0.05F-grab*(0.45F+0.15F*SQ);
        this.t35.xRot = (Mth.sin(age*0.12F-2.75F+2.4F)*0.2F+Mth.sin(age*0.31F-4.50F+6.9F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-3.0F)*0.2F+CVA*Mth.sin(age*1.7F+8F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+GW*0.50F-GS*0.05F-grab*(0.45F+0.15F*SQ);
        this.th4.xRot = (1.3F-swim*(0.7F+0.3F*JET)+FLAT*0.28F-hurt*0.6F+AM*0.75F+LIMP*0.55F+Mth.sin(age*0.09F+4F)*0.08F+IK*0.35F)*(1.0F-Math.min(1.0F, GW+GS+grab))+GW*2.45F+GS*1.5F+grab*1.3F;
        this.th4.yScale = 1.0F+GS*1.4F+grab*0.3F-GW*0.15F;
        this.th4.yRot = 3.5343F+(-1.0F)*(GS*0.3F+grab*0.3F+GW*0.15F);
        this.t40.xRot = (Mth.sin(age*0.12F-0.00F+3.2F)*0.2F+Mth.sin(age*0.31F-0.00F+9.2F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-0.0F)*0.2F+CVA*Mth.sin(age*1.7F+4F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+GW*0.25F-GS*0.05F-grab*(0.45F+0.15F*SQ);
        this.t41.xRot = (Mth.sin(age*0.12F-0.55F+3.2F)*0.2F+Mth.sin(age*0.31F-0.90F+9.2F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-0.6F)*0.2F+CVA*Mth.sin(age*1.7F+5F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+GW*0.30F-GS*0.05F-grab*(0.45F+0.15F*SQ);
        this.t42.xRot = (Mth.sin(age*0.12F-1.10F+3.2F)*0.2F+Mth.sin(age*0.31F-1.80F+9.2F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-1.2F)*0.2F+CVA*Mth.sin(age*1.7F+6F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+GW*0.35F-GS*0.05F-grab*(0.45F+0.15F*SQ);
        this.t43.xRot = (Mth.sin(age*0.12F-1.65F+3.2F)*0.2F+Mth.sin(age*0.31F-2.70F+9.2F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-1.8F)*0.2F+CVA*Mth.sin(age*1.7F+7F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+GW*0.40F-GS*0.05F-grab*(0.45F+0.15F*SQ);
        this.t44.xRot = (Mth.sin(age*0.12F-2.20F+3.2F)*0.2F+Mth.sin(age*0.31F-3.60F+9.2F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-2.4F)*0.2F+CVA*Mth.sin(age*1.7F+8F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+GW*0.45F-GS*0.05F-grab*(0.45F+0.15F*SQ);
        this.t45.xRot = (Mth.sin(age*0.12F-2.75F+3.2F)*0.2F+Mth.sin(age*0.31F-4.50F+9.2F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-3.0F)*0.2F+CVA*Mth.sin(age*1.7F+9F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+GW*0.50F-GS*0.05F-grab*(0.45F+0.15F*SQ);
        this.th5.xRot = (1.3F-swim*(0.7F+0.3F*JET)+FLAT*0.28F-hurt*0.6F+AM*0.75F+LIMP*0.55F+Mth.sin(age*0.09F+5F)*0.08F+IK*0.35F);
        this.t50.xRot = (Mth.sin(age*0.12F-0.00F+4.0F)*0.2F+Mth.sin(age*0.31F-0.00F+11.5F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-0.0F)*0.2F+CVA*Mth.sin(age*1.7F+5F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+5.0F)*0.25F;
        this.t51.xRot = (Mth.sin(age*0.12F-0.55F+4.0F)*0.2F+Mth.sin(age*0.31F-0.90F+11.5F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-0.6F)*0.2F+CVA*Mth.sin(age*1.7F+6F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+5.7F)*0.25F;
        this.t52.xRot = (Mth.sin(age*0.12F-1.10F+4.0F)*0.2F+Mth.sin(age*0.31F-1.80F+11.5F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-1.2F)*0.2F+CVA*Mth.sin(age*1.7F+7F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+6.4F)*0.25F;
        this.t53.xRot = (Mth.sin(age*0.12F-1.65F+4.0F)*0.2F+Mth.sin(age*0.31F-2.70F+11.5F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-1.8F)*0.2F+CVA*Mth.sin(age*1.7F+8F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+7.1F)*0.25F;
        this.t54.xRot = (Mth.sin(age*0.12F-2.20F+4.0F)*0.2F+Mth.sin(age*0.31F-3.60F+11.5F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-2.4F)*0.2F+CVA*Mth.sin(age*1.7F+9F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+7.8F)*0.25F;
        this.t55.xRot = (Mth.sin(age*0.12F-2.75F+4.0F)*0.2F+Mth.sin(age*0.31F-4.50F+11.5F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-3.0F)*0.2F+CVA*Mth.sin(age*1.7F+10F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+8.5F)*0.25F;
        this.th6.xRot = (1.3F-swim*(0.7F+0.3F*JET)+FLAT*0.28F-hurt*0.6F+AM*0.75F+LIMP*0.55F+Mth.sin(age*0.09F+6F)*0.08F+IK*0.35F);
        this.t60.xRot = (Mth.sin(age*0.12F-0.00F+4.8F)*0.2F+Mth.sin(age*0.31F-0.00F+13.8F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-0.0F)*0.2F+CVA*Mth.sin(age*1.7F+6F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+6.0F)*0.25F;
        this.t61.xRot = (Mth.sin(age*0.12F-0.55F+4.8F)*0.2F+Mth.sin(age*0.31F-0.90F+13.8F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-0.6F)*0.2F+CVA*Mth.sin(age*1.7F+7F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+6.7F)*0.25F;
        this.t62.xRot = (Mth.sin(age*0.12F-1.10F+4.8F)*0.2F+Mth.sin(age*0.31F-1.80F+13.8F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-1.2F)*0.2F+CVA*Mth.sin(age*1.7F+8F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+7.4F)*0.25F;
        this.t63.xRot = (Mth.sin(age*0.12F-1.65F+4.8F)*0.2F+Mth.sin(age*0.31F-2.70F+13.8F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-1.8F)*0.2F+CVA*Mth.sin(age*1.7F+9F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+8.1F)*0.25F;
        this.t64.xRot = (Mth.sin(age*0.12F-2.20F+4.8F)*0.2F+Mth.sin(age*0.31F-3.60F+13.8F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-2.4F)*0.2F+CVA*Mth.sin(age*1.7F+10F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+8.8F)*0.25F;
        this.t65.xRot = (Mth.sin(age*0.12F-2.75F+4.8F)*0.2F+Mth.sin(age*0.31F-4.50F+13.8F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-3.0F)*0.2F+CVA*Mth.sin(age*1.7F+11F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+9.5F)*0.25F;
        this.th7.xRot = (1.3F-swim*(0.7F+0.3F*JET)+FLAT*0.28F-hurt*0.6F+AM*0.75F+LIMP*0.55F+Mth.sin(age*0.09F+7F)*0.08F+IK*0.35F);
        this.t70.xRot = (Mth.sin(age*0.12F-0.00F+5.6F)*0.2F+Mth.sin(age*0.31F-0.00F+16.1F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-0.0F)*0.2F+CVA*Mth.sin(age*1.7F+7F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+7.0F)*0.25F;
        this.t71.xRot = (Mth.sin(age*0.12F-0.55F+5.6F)*0.2F+Mth.sin(age*0.31F-0.90F+16.1F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-0.6F)*0.2F+CVA*Mth.sin(age*1.7F+8F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+7.7F)*0.25F;
        this.t72.xRot = (Mth.sin(age*0.12F-1.10F+5.6F)*0.2F+Mth.sin(age*0.31F-1.80F+16.1F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-1.2F)*0.2F+CVA*Mth.sin(age*1.7F+9F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+8.4F)*0.25F;
        this.t73.xRot = (Mth.sin(age*0.12F-1.65F+5.6F)*0.2F+Mth.sin(age*0.31F-2.70F+16.1F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-1.8F)*0.2F+CVA*Mth.sin(age*1.7F+10F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+9.1F)*0.25F;
        this.t74.xRot = (Mth.sin(age*0.12F-2.20F+5.6F)*0.2F+Mth.sin(age*0.31F-3.60F+16.1F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-2.4F)*0.2F+CVA*Mth.sin(age*1.7F+11F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+9.8F)*0.25F;
        this.t75.xRot = (Mth.sin(age*0.12F-2.75F+5.6F)*0.2F+Mth.sin(age*0.31F-4.50F+16.1F)*0.07F)*(1.0F-FLAT)+swim*Mth.sin(age*0.35F-3.0F)*0.2F+CVA*Mth.sin(age*1.7F+12F)*0.6F+LIMP*0.12F-hurt*0.35F+FLAT*0.06F-AM*0.1F+grab*Mth.sin(age*0.55F+10.5F)*0.25F;
        this.t3F0.xRot = 0.35F-GW*0.8F-GS*0.3F+grab*1.2F+Mth.sin(age*0.5F+3.0F)*0.12F+LIMP*0.5F;
        this.t3F0.zRot = -0.25F*(1.0F+GW);
        this.t3F1.xRot = 0.35F-GW*0.8F-GS*0.3F+grab*1.2F+Mth.sin(age*0.5F+4.7F)*0.12F+LIMP*0.5F;
        this.t3F1.zRot = 0.00F*(1.0F+GW);
        this.t3F2.xRot = 0.35F-GW*0.8F-GS*0.3F+grab*1.2F+Mth.sin(age*0.5F+6.4F)*0.12F+LIMP*0.5F;
        this.t3F2.zRot = 0.25F*(1.0F+GW);
        this.t4F0.xRot = 0.35F-GW*0.8F-GS*0.3F+grab*1.2F+Mth.sin(age*0.5F+4.0F)*0.12F+LIMP*0.5F;
        this.t4F0.zRot = -0.25F*(1.0F+GW);
        this.t4F1.xRot = 0.35F-GW*0.8F-GS*0.3F+grab*1.2F+Mth.sin(age*0.5F+5.7F)*0.12F+LIMP*0.5F;
        this.t4F1.zRot = 0.00F*(1.0F+GW);
        this.t4F2.xRot = 0.35F-GW*0.8F-GS*0.3F+grab*1.2F+Mth.sin(age*0.5F+7.4F)*0.12F+LIMP*0.5F;
        this.t4F2.zRot = 0.25F*(1.0F+GW);
        this.drape0.xRot = 0.15F+Mth.sin(age*0.15F+0.0F)*0.15F+swim*JET*0.5F+LIMP*0.3F+IK*0.4F;
        this.drape0.zRot = Mth.sin(age*0.11F+0.0F)*0.12F+CVA*0.4F;
        this.drape1.xRot = 0.15F+Mth.sin(age*0.15F+1.3F)*0.15F+swim*JET*0.5F+LIMP*0.3F+IK*0.4F;
        this.drape1.zRot = Mth.sin(age*0.11F+1.0F)*0.12F+CVA*0.4F;
        this.drape2.xRot = 0.15F+Mth.sin(age*0.15F+2.6F)*0.15F+swim*JET*0.5F+LIMP*0.3F+IK*0.4F;
        this.drape2.zRot = Mth.sin(age*0.11F+2.0F)*0.12F+CVA*0.4F;
        this.drape3.xRot = 0.15F+Mth.sin(age*0.15F+3.9F)*0.15F+swim*JET*0.5F+LIMP*0.3F+IK*0.4F;
        this.drape3.zRot = Mth.sin(age*0.11F+3.0F)*0.12F+CVA*0.4F;
    }

    @Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        this.root.render(matrices, vertices, light, overlay, net.minecraft.util.FastColor.ARGB32.multiply(color, this.tint));
    }
}
