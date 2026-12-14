package com.example.encroach.client.model;

import com.example.encroach.entity.infected.sea.TidemawEntity;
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
 * 조수 아가리 모델 (텍스처 128x128).
 * Blockbench 에서 "Java Entity (Mojang mappings)"로 내보낸 코드의 createBodyLayer() 로
 * 교체할 수 있습니다. 부위 이름을 똑같이 맞추면 아래 애니메이션(setupAnim)도 그대로 작동합니다.
 */
public class TidemawModel extends EntityModel<TidemawEntity> {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart mantle;
    private final ModelPart jawL;
    private final ModelPart jawR;
    private final ModelPart fish0;
    private final ModelPart fish0t0;
    private final ModelPart fish0t1;
    private final ModelPart fish0c;
    private final ModelPart fish1;
    private final ModelPart fish1t0;
    private final ModelPart fish1t1;
    private final ModelPart fish1c;
    private final ModelPart fish2;
    private final ModelPart fish2t0;
    private final ModelPart fish2t1;
    private final ModelPart fish2c;
    private final ModelPart th0;
    private final ModelPart t00;
    private final ModelPart t01;
    private final ModelPart t02;
    private final ModelPart t03;
    private final ModelPart t04;
    private final ModelPart t05;
    private final ModelPart th1;
    private final ModelPart t10;
    private final ModelPart t11;
    private final ModelPart t12;
    private final ModelPart t13;
    private final ModelPart t14;
    private final ModelPart t15;
    private final ModelPart th2;
    private final ModelPart t20;
    private final ModelPart t21;
    private final ModelPart t22;
    private final ModelPart t23;
    private final ModelPart t24;
    private final ModelPart t25;
    private final ModelPart th3;
    private final ModelPart t30;
    private final ModelPart t31;
    private final ModelPart t32;
    private final ModelPart t33;
    private final ModelPart t34;
    private final ModelPart t35;
    private final ModelPart th4;
    private final ModelPart t40;
    private final ModelPart t41;
    private final ModelPart t42;
    private final ModelPart t43;
    private final ModelPart t44;
    private final ModelPart t45;
    private final ModelPart th5;
    private final ModelPart t50;
    private final ModelPart t51;
    private final ModelPart t52;
    private final ModelPart t53;
    private final ModelPart t54;
    private final ModelPart t55;
    private final ModelPart th6;
    private final ModelPart t60;
    private final ModelPart t61;
    private final ModelPart t62;
    private final ModelPart t63;
    private final ModelPart t64;
    private final ModelPart t65;
    private final ModelPart th7;
    private final ModelPart t70;
    private final ModelPart t71;
    private final ModelPart t72;
    private final ModelPart t73;
    private final ModelPart t74;
    private final ModelPart t75;

    public TidemawModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.mantle = this.body.getChild("mantle");
        this.jawL = this.body.getChild("jaw_l");
        this.jawR = this.body.getChild("jaw_r");
        this.fish0 = this.body.getChild("fish0");
        this.fish0t0 = this.fish0.getChild("fish0t0");
        this.fish0t1 = this.fish0t0.getChild("fish0t1");
        this.fish0c = this.fish0t1.getChild("fish0c");
        this.fish1 = this.body.getChild("fish1");
        this.fish1t0 = this.fish1.getChild("fish1t0");
        this.fish1t1 = this.fish1t0.getChild("fish1t1");
        this.fish1c = this.fish1t1.getChild("fish1c");
        this.fish2 = this.body.getChild("fish2");
        this.fish2t0 = this.fish2.getChild("fish2t0");
        this.fish2t1 = this.fish2t0.getChild("fish2t1");
        this.fish2c = this.fish2t1.getChild("fish2c");
        this.th0 = this.body.getChild("th0");
        this.t00 = this.th0.getChild("t0_0");
        this.t01 = this.t00.getChild("t0_1");
        this.t02 = this.t01.getChild("t0_2");
        this.t03 = this.t02.getChild("t0_3");
        this.t04 = this.t03.getChild("t0_4");
        this.t05 = this.t04.getChild("t0_5");
        this.th1 = this.body.getChild("th1");
        this.t10 = this.th1.getChild("t1_0");
        this.t11 = this.t10.getChild("t1_1");
        this.t12 = this.t11.getChild("t1_2");
        this.t13 = this.t12.getChild("t1_3");
        this.t14 = this.t13.getChild("t1_4");
        this.t15 = this.t14.getChild("t1_5");
        this.th2 = this.body.getChild("th2");
        this.t20 = this.th2.getChild("t2_0");
        this.t21 = this.t20.getChild("t2_1");
        this.t22 = this.t21.getChild("t2_2");
        this.t23 = this.t22.getChild("t2_3");
        this.t24 = this.t23.getChild("t2_4");
        this.t25 = this.t24.getChild("t2_5");
        this.th3 = this.body.getChild("th3");
        this.t30 = this.th3.getChild("t3_0");
        this.t31 = this.t30.getChild("t3_1");
        this.t32 = this.t31.getChild("t3_2");
        this.t33 = this.t32.getChild("t3_3");
        this.t34 = this.t33.getChild("t3_4");
        this.t35 = this.t34.getChild("t3_5");
        this.th4 = this.body.getChild("th4");
        this.t40 = this.th4.getChild("t4_0");
        this.t41 = this.t40.getChild("t4_1");
        this.t42 = this.t41.getChild("t4_2");
        this.t43 = this.t42.getChild("t4_3");
        this.t44 = this.t43.getChild("t4_4");
        this.t45 = this.t44.getChild("t4_5");
        this.th5 = this.body.getChild("th5");
        this.t50 = this.th5.getChild("t5_0");
        this.t51 = this.t50.getChild("t5_1");
        this.t52 = this.t51.getChild("t5_2");
        this.t53 = this.t52.getChild("t5_3");
        this.t54 = this.t53.getChild("t5_4");
        this.t55 = this.t54.getChild("t5_5");
        this.th6 = this.body.getChild("th6");
        this.t60 = this.th6.getChild("t6_0");
        this.t61 = this.t60.getChild("t6_1");
        this.t62 = this.t61.getChild("t6_2");
        this.t63 = this.t62.getChild("t6_3");
        this.t64 = this.t63.getChild("t6_4");
        this.t65 = this.t64.getChild("t6_5");
        this.th7 = this.body.getChild("th7");
        this.t70 = this.th7.getChild("t7_0");
        this.t71 = this.t70.getChild("t7_1");
        this.t72 = this.t71.getChild("t7_2");
        this.t73 = this.t72.getChild("t7_3");
        this.t74 = this.t73.getChild("t7_4");
        this.t75 = this.t74.getChild("t7_5");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition r = modelData.getRoot();
        PartDefinition bodyData = r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(52, 0).addBox(-8.0F, -10.0F, -5.0F, 16.0F, 14.0F, 10.0F).texOffs(0, 0).addBox(-5.0F, -10.0F, -8.0F, 10.0F, 14.0F, 16.0F).texOffs(78, 30).addBox(-4.0F, -10.0F, -9.0F, 8.0F, 12.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition mantleData = bodyData.addOrReplaceChild("mantle", CubeListBuilder.create().texOffs(0, 30).addBox(-6.0F, -9.0F, -5.0F, 12.0F, 9.0F, 11.0F),
                PartPose.offsetAndRotation(0.0F, -10.0F, 2.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition jawLData = bodyData.addOrReplaceChild("jaw_l", CubeListBuilder.create().texOffs(46, 30).addBox(-5.0F, -7.0F, -3.0F, 5.0F, 14.0F, 3.0F).texOffs(96, 105).addBox(-6.0F, -6.0F, -3.0F, 1.0F, 1.0F, 2.0F).texOffs(102, 105).addBox(-6.0F, -4.0F, -3.0F, 1.0F, 1.0F, 2.0F).texOffs(108, 105).addBox(-6.0F, -2.0F, -3.0F, 1.0F, 1.0F, 2.0F).texOffs(114, 105).addBox(-6.0F, 0.0F, -3.0F, 1.0F, 1.0F, 2.0F).texOffs(120, 105).addBox(-6.0F, 2.0F, -3.0F, 1.0F, 1.0F, 2.0F).texOffs(0, 109).addBox(-6.0F, 4.0F, -3.0F, 1.0F, 1.0F, 2.0F).texOffs(6, 109).addBox(-6.0F, 6.0F, -3.0F, 1.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(5.0F, -4.0F, -8.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition jawRData = bodyData.addOrReplaceChild("jaw_r", CubeListBuilder.create().texOffs(62, 30).addBox(0.0F, -7.0F, -3.0F, 5.0F, 14.0F, 3.0F).texOffs(12, 109).addBox(5.0F, -5.0F, -3.0F, 1.0F, 1.0F, 2.0F).texOffs(18, 109).addBox(5.0F, -3.0F, -3.0F, 1.0F, 1.0F, 2.0F).texOffs(24, 109).addBox(5.0F, -1.0F, -3.0F, 1.0F, 1.0F, 2.0F).texOffs(30, 109).addBox(5.0F, 1.0F, -3.0F, 1.0F, 1.0F, 2.0F).texOffs(36, 109).addBox(5.0F, 3.0F, -3.0F, 1.0F, 1.0F, 2.0F).texOffs(42, 109).addBox(5.0F, 5.0F, -3.0F, 1.0F, 1.0F, 2.0F).texOffs(48, 109).addBox(5.0F, 7.0F, -3.0F, 1.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(-5.0F, -4.0F, -8.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition fish0Data = bodyData.addOrReplaceChild("fish0", CubeListBuilder.create().texOffs(98, 30).addBox(-2.5F, -3.0F, -1.0F, 5.0F, 6.0F, 8.0F).texOffs(54, 109).addBox(2.0F, -2.0F, 1.0F, 1.0F, 1.0F, 1.0F).texOffs(58, 109).addBox(2.0F, 0.0F, 3.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(7.0F, -6.0F, 3.0F, 0.20F, 1.10F, 0.30F));
        PartDefinition fish0t0Data = fish0Data.addOrReplaceChild("fish0t0", CubeListBuilder.create().texOffs(96, 73).addBox(-2.0F, -0.5F, -1.5F, 4.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 7.0F, 1.57F, 0.00F, 0.00F));
        PartDefinition fish0t1Data = fish0t0Data.addOrReplaceChild("fish0t1", CubeListBuilder.create().texOffs(88, 98).addBox(-1.5F, -0.5F, -1.0F, 3.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition fish0cData = fish0t1Data.addOrReplaceChild("fish0c", CubeListBuilder.create().texOffs(52, 50).addBox(0.0F, 0.0F, -3.0F, 0.0F, 5.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition fish1Data = bodyData.addOrReplaceChild("fish1", CubeListBuilder.create().texOffs(0, 50).addBox(-2.5F, -3.0F, -1.0F, 5.0F, 6.0F, 8.0F).texOffs(62, 109).addBox(2.0F, -2.0F, 1.0F, 1.0F, 1.0F, 1.0F).texOffs(66, 109).addBox(2.0F, 0.0F, 3.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-7.0F, -3.0F, 2.0F, -0.10F, -1.30F, -0.20F));
        PartDefinition fish1t0Data = fish1Data.addOrReplaceChild("fish1t0", CubeListBuilder.create().texOffs(110, 73).addBox(-2.0F, -0.5F, -1.5F, 4.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 7.0F, 1.57F, 0.00F, 0.00F));
        PartDefinition fish1t1Data = fish1t0Data.addOrReplaceChild("fish1t1", CubeListBuilder.create().texOffs(98, 98).addBox(-1.5F, -0.5F, -1.0F, 3.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition fish1cData = fish1t1Data.addOrReplaceChild("fish1c", CubeListBuilder.create().texOffs(64, 50).addBox(0.0F, 0.0F, -3.0F, 0.0F, 5.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition fish2Data = bodyData.addOrReplaceChild("fish2", CubeListBuilder.create().texOffs(26, 50).addBox(-2.5F, -3.0F, -1.0F, 5.0F, 6.0F, 8.0F).texOffs(70, 109).addBox(2.0F, -2.0F, 1.0F, 1.0F, 1.0F, 1.0F).texOffs(74, 109).addBox(2.0F, 0.0F, 3.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(1.0F, -16.0F, 5.0F, -0.70F, 0.30F, 0.00F));
        PartDefinition fish2t0Data = fish2Data.addOrReplaceChild("fish2t0", CubeListBuilder.create().texOffs(0, 82).addBox(-2.0F, -0.5F, -1.5F, 4.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 7.0F, 1.57F, 0.00F, 0.00F));
        PartDefinition fish2t1Data = fish2t0Data.addOrReplaceChild("fish2t1", CubeListBuilder.create().texOffs(108, 98).addBox(-1.5F, -0.5F, -1.0F, 3.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition fish2cData = fish2t1Data.addOrReplaceChild("fish2c", CubeListBuilder.create().texOffs(76, 50).addBox(0.0F, 0.0F, -3.0F, 0.0F, 5.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition th0Data = bodyData.addOrReplaceChild("th0", CubeListBuilder.create(),
                PartPose.offsetAndRotation(2.3F, 3.0F, 5.5F, 0.95F, 0.39F, 0.00F));
        PartDefinition t00Data = th0Data.addOrReplaceChild("t0_0", CubeListBuilder.create().texOffs(88, 50).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 5.0F, 4.0F).texOffs(0, 105).addBox(-1.5F, 3.4F, -1.5F, 3.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t01Data = t00Data.addOrReplaceChild("t0_1", CubeListBuilder.create().texOffs(104, 50).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t02Data = t01Data.addOrReplaceChild("t0_2", CubeListBuilder.create().texOffs(14, 82).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t03Data = t02Data.addOrReplaceChild("t0_3", CubeListBuilder.create().texOffs(26, 82).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t04Data = t03Data.addOrReplaceChild("t0_4", CubeListBuilder.create().texOffs(84, 90).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t05Data = t04Data.addOrReplaceChild("t0_5", CubeListBuilder.create().texOffs(92, 90).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition th1Data = bodyData.addOrReplaceChild("th1", CubeListBuilder.create(),
                PartPose.offsetAndRotation(5.5F, 3.0F, 2.3F, 0.95F, 1.18F, 0.00F));
        PartDefinition t10Data = th1Data.addOrReplaceChild("t1_0", CubeListBuilder.create().texOffs(0, 64).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 5.0F, 4.0F).texOffs(12, 105).addBox(-1.5F, 3.4F, -1.5F, 3.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t11Data = t10Data.addOrReplaceChild("t1_1", CubeListBuilder.create().texOffs(16, 64).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t12Data = t11Data.addOrReplaceChild("t1_2", CubeListBuilder.create().texOffs(38, 82).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t13Data = t12Data.addOrReplaceChild("t1_3", CubeListBuilder.create().texOffs(50, 82).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t14Data = t13Data.addOrReplaceChild("t1_4", CubeListBuilder.create().texOffs(100, 90).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t15Data = t14Data.addOrReplaceChild("t1_5", CubeListBuilder.create().texOffs(108, 90).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition th2Data = bodyData.addOrReplaceChild("th2", CubeListBuilder.create(),
                PartPose.offsetAndRotation(5.5F, 3.0F, -2.3F, 0.95F, 1.96F, 0.00F));
        PartDefinition t20Data = th2Data.addOrReplaceChild("t2_0", CubeListBuilder.create().texOffs(32, 64).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 5.0F, 4.0F).texOffs(24, 105).addBox(-1.5F, 3.4F, -1.5F, 3.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t21Data = t20Data.addOrReplaceChild("t2_1", CubeListBuilder.create().texOffs(48, 64).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t22Data = t21Data.addOrReplaceChild("t2_2", CubeListBuilder.create().texOffs(62, 82).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t23Data = t22Data.addOrReplaceChild("t2_3", CubeListBuilder.create().texOffs(74, 82).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t24Data = t23Data.addOrReplaceChild("t2_4", CubeListBuilder.create().texOffs(116, 90).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t25Data = t24Data.addOrReplaceChild("t2_5", CubeListBuilder.create().texOffs(0, 98).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition th3Data = bodyData.addOrReplaceChild("th3", CubeListBuilder.create(),
                PartPose.offsetAndRotation(2.3F, 3.0F, -5.5F, 0.95F, 2.75F, 0.00F));
        PartDefinition t30Data = th3Data.addOrReplaceChild("t3_0", CubeListBuilder.create().texOffs(64, 64).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 5.0F, 4.0F).texOffs(36, 105).addBox(-1.5F, 3.4F, -1.5F, 3.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t31Data = t30Data.addOrReplaceChild("t3_1", CubeListBuilder.create().texOffs(80, 64).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t32Data = t31Data.addOrReplaceChild("t3_2", CubeListBuilder.create().texOffs(86, 82).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t33Data = t32Data.addOrReplaceChild("t3_3", CubeListBuilder.create().texOffs(98, 82).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t34Data = t33Data.addOrReplaceChild("t3_4", CubeListBuilder.create().texOffs(8, 98).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t35Data = t34Data.addOrReplaceChild("t3_5", CubeListBuilder.create().texOffs(16, 98).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition th4Data = bodyData.addOrReplaceChild("th4", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-2.3F, 3.0F, -5.5F, 0.95F, 3.53F, 0.00F));
        PartDefinition t40Data = th4Data.addOrReplaceChild("t4_0", CubeListBuilder.create().texOffs(96, 64).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 5.0F, 4.0F).texOffs(48, 105).addBox(-1.5F, 3.4F, -1.5F, 3.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t41Data = t40Data.addOrReplaceChild("t4_1", CubeListBuilder.create().texOffs(112, 64).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t42Data = t41Data.addOrReplaceChild("t4_2", CubeListBuilder.create().texOffs(110, 82).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t43Data = t42Data.addOrReplaceChild("t4_3", CubeListBuilder.create().texOffs(0, 90).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t44Data = t43Data.addOrReplaceChild("t4_4", CubeListBuilder.create().texOffs(24, 98).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t45Data = t44Data.addOrReplaceChild("t4_5", CubeListBuilder.create().texOffs(32, 98).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition th5Data = bodyData.addOrReplaceChild("th5", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-5.5F, 3.0F, -2.3F, 0.95F, 4.32F, 0.00F));
        PartDefinition t50Data = th5Data.addOrReplaceChild("t5_0", CubeListBuilder.create().texOffs(0, 73).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 5.0F, 4.0F).texOffs(60, 105).addBox(-1.5F, 3.4F, -1.5F, 3.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t51Data = t50Data.addOrReplaceChild("t5_1", CubeListBuilder.create().texOffs(16, 73).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t52Data = t51Data.addOrReplaceChild("t5_2", CubeListBuilder.create().texOffs(12, 90).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t53Data = t52Data.addOrReplaceChild("t5_3", CubeListBuilder.create().texOffs(24, 90).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t54Data = t53Data.addOrReplaceChild("t5_4", CubeListBuilder.create().texOffs(40, 98).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t55Data = t54Data.addOrReplaceChild("t5_5", CubeListBuilder.create().texOffs(48, 98).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition th6Data = bodyData.addOrReplaceChild("th6", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-5.5F, 3.0F, 2.3F, 0.95F, 5.11F, 0.00F));
        PartDefinition t60Data = th6Data.addOrReplaceChild("t6_0", CubeListBuilder.create().texOffs(32, 73).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 5.0F, 4.0F).texOffs(72, 105).addBox(-1.5F, 3.4F, -1.5F, 3.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t61Data = t60Data.addOrReplaceChild("t6_1", CubeListBuilder.create().texOffs(48, 73).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t62Data = t61Data.addOrReplaceChild("t6_2", CubeListBuilder.create().texOffs(36, 90).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t63Data = t62Data.addOrReplaceChild("t6_3", CubeListBuilder.create().texOffs(48, 90).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t64Data = t63Data.addOrReplaceChild("t6_4", CubeListBuilder.create().texOffs(56, 98).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t65Data = t64Data.addOrReplaceChild("t6_5", CubeListBuilder.create().texOffs(64, 98).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition th7Data = bodyData.addOrReplaceChild("th7", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-2.3F, 3.0F, 5.5F, 0.95F, 5.89F, 0.00F));
        PartDefinition t70Data = th7Data.addOrReplaceChild("t7_0", CubeListBuilder.create().texOffs(64, 73).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 5.0F, 4.0F).texOffs(84, 105).addBox(-1.5F, 3.4F, -1.5F, 3.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t71Data = t70Data.addOrReplaceChild("t7_1", CubeListBuilder.create().texOffs(80, 73).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t72Data = t71Data.addOrReplaceChild("t7_2", CubeListBuilder.create().texOffs(60, 90).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t73Data = t72Data.addOrReplaceChild("t7_3", CubeListBuilder.create().texOffs(72, 90).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t74Data = t73Data.addOrReplaceChild("t7_4", CubeListBuilder.create().texOffs(72, 98).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition t75Data = t74Data.addOrReplaceChild("t7_5", CubeListBuilder.create().texOffs(80, 98).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        return LayerDefinition.create(modelData, 128, 128);
    }

    @Override
    public void setupAnim(TidemawEntity entity, float limbAngle, float limbDistance,
                          float age, float headYaw, float headPitch) {
        float attack = entity.getAggroAnim(age - entity.tickCount); // 0~1, 부드럽게 올라가고 내려감
        float strike = attack;
        float hurt = entity.hurtTime > 0 ? entity.hurtTime / 10.0F : 0.0F;
        float death = Math.min(1.0F, entity.deathTime / 20.0F);
        float swing = this.attackTime;
        float swim = entity.getSwimAnim(age - entity.tickCount);
        float land = entity.getLandAnim(age - entity.tickCount);
        float lurk = entity.getLurkAnim(age - entity.tickCount);
        float grab = entity.getGrabAnim(age - entity.tickCount);
        float dth = entity.getDeathAnim(age - entity.tickCount);
        float gt = entity.getFxT(0, age - entity.tickCount);
        float bt = entity.getFxT(1, age - entity.tickCount);
        float lt = entity.getFxT(2, age - entity.tickCount);
        float s0 = entity.severedAnim(0);
        float s1 = entity.severedAnim(1);
        float s2 = entity.severedAnim(2);
        float s3 = entity.severedAnim(3);
        float s4 = entity.severedAnim(4);
        float s5 = entity.severedAnim(5);
        float s6 = entity.severedAnim(6);
        float s7 = entity.severedAnim(7);
        float GW = Curve.ease(gt, 0F,0F, 10F,1F, 12F,0F);
        float GS = Curve.ease(gt, 10F,0F, 13F,1F, 20F,0.5F, 26F,0F);
        float JAW = Curve.ease(bt, 0F,0F, 8F,1F, 10F,0.08F, 14F,0.08F, 18F,0F);
        float LP = Curve.ease(lt, 0F,0F, 6F,1F, 16F,1F, 24F,0F);
        float LPP = Curve.ease(lt, 0F,0F, 6F,-0.7F, 12F,0.2F, 18F,0.7F, 24F,0F);
        float CVA = Mth.sin(age*1.9F)*Math.max(0.0F, 1.0F-Math.abs(dth-0.25F)*4.0F);
        float SEP = Math.min(1.0F, Math.max(0.0F, dth*1.6F-0.3F));
        this.body.xRot = swim*0.35F+LPP+SEP*0.3F;
        this.body.zRot = CVA*0.2F+SEP*0.35F+Mth.sin(age*2.1F)*hurt*0.08F;
        this.body.y = 1.0F+lurk*4.0F+SEP*4.0F+Mth.sin(age*0.08F)*0.6F;
        this.mantle.yScale = 1.0F+Mth.sin(age*0.1F)*0.05F-JAW*0.1F;
        this.mantle.y = -10.0F-SEP*3.0F;
        this.mantle.zRot = SEP*0.5F;
        this.jawL.yRot = -(0.04F+JAW*1.05F+attack*0.06F+Math.abs(Mth.sin(age*0.15F))*0.04F+dth*0.4F);
        this.jawR.yRot = 0.04F+JAW*1.05F+attack*0.06F+Math.abs(Mth.sin(age*0.15F))*0.04F+dth*0.4F;
        this.fish0.yRot = 1.1F+Mth.sin(age*0.4F+0F)*0.12F+Mth.sin(age*2.3F+0F)*hurt*0.7F+CVA*0.4F;
        this.fish0.x = 7F*(1.0F+SEP*0.6F);
        this.fish0.y = -6F-SEP*2F;
        this.fish0t0.yRot = Mth.sin(age*0.7F+0F)*0.35F+Mth.sin(age*3.1F+0F)*hurt*0.6F;
        this.fish0t1.yRot = Mth.sin(age*0.7F-0.8F+0F)*0.45F+Mth.sin(age*3.1F-1.0F+0F)*hurt*0.6F;
        this.fish1.yRot = -1.3F+Mth.sin(age*0.4F+2F)*0.12F+Mth.sin(age*2.3F+1F)*hurt*0.7F+CVA*0.4F;
        this.fish1.x = -7F*(1.0F+SEP*0.6F);
        this.fish1.y = -3F-SEP*3F;
        this.fish1t0.yRot = Mth.sin(age*0.7F+1F)*0.35F+Mth.sin(age*3.1F+1F)*hurt*0.6F;
        this.fish1t1.yRot = Mth.sin(age*0.7F-0.8F+1F)*0.45F+Mth.sin(age*3.1F-1.0F+1F)*hurt*0.6F;
        this.fish2.yRot = 0.3F+Mth.sin(age*0.4F+4F)*0.12F+Mth.sin(age*2.3F+2F)*hurt*0.7F+CVA*0.4F;
        this.fish2.x = 1F*(1.0F+SEP*0.6F);
        this.fish2.y = -16F-SEP*4F;
        this.fish2t0.yRot = Mth.sin(age*0.7F+2F)*0.35F+Mth.sin(age*3.1F+2F)*hurt*0.6F;
        this.fish2t1.yRot = Mth.sin(age*0.7F-0.8F+2F)*0.45F+Mth.sin(age*3.1F-1.0F+2F)*hurt*0.6F;
        this.th0.xRot = (0.95F*(1.0F-lurk)+lurk*2.75F+swim*(0.35F+0.25F*Mth.sin(age*0.22F+0.000F))-hurt*0.4F+SEP*0.4F+LP*0.5F+Mth.sin(age*0.09F+0F)*0.08F+lurk*Mth.sin(age*0.13F+0F)*0.12F);
        this.t01.yScale = Math.max(0.02F, 1.0F-s0);
        this.t00.xRot = Mth.sin(age*0.12F-0.00F+0.0F)*0.1F+swim*Mth.sin(age*0.22F+0.000F)*0.08F*0F+CVA*Mth.sin(age*1.5F+0F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-0.0F+0F)*0.12F;
        this.t01.xRot = Mth.sin(age*0.12F-0.50F+0.0F)*0.1F+swim*Mth.sin(age*0.22F+0.000F)*0.08F*1F+CVA*Mth.sin(age*1.5F+1F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-0.6F+0F)*0.12F;
        this.t02.xRot = Mth.sin(age*0.12F-1.00F+0.0F)*0.1F+swim*Mth.sin(age*0.22F+0.000F)*0.08F*2F+CVA*Mth.sin(age*1.5F+2F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-1.2F+0F)*0.12F;
        this.t03.xRot = Mth.sin(age*0.12F-1.50F+0.0F)*0.1F+swim*Mth.sin(age*0.22F+0.000F)*0.08F*3F+CVA*Mth.sin(age*1.5F+3F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-1.8F+0F)*0.12F;
        this.t04.xRot = Mth.sin(age*0.12F-2.00F+0.0F)*0.1F+swim*Mth.sin(age*0.22F+0.000F)*0.08F*4F+CVA*Mth.sin(age*1.5F+4F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-2.4F+0F)*0.12F;
        this.t05.xRot = Mth.sin(age*0.12F-2.50F+0.0F)*0.1F+swim*Mth.sin(age*0.22F+0.000F)*0.08F*5F+CVA*Mth.sin(age*1.5F+5F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-3.0F+0F)*0.12F;
        this.th1.xRot = (0.95F*(1.0F-lurk)+lurk*2.75F+swim*(0.35F+0.25F*Mth.sin(age*0.22F+0.785F))-hurt*0.4F+SEP*0.4F+LP*0.5F+Mth.sin(age*0.09F+1F)*0.08F+lurk*Mth.sin(age*0.13F+1F)*0.12F);
        this.t11.yScale = Math.max(0.02F, 1.0F-s1);
        this.t10.xRot = Mth.sin(age*0.12F-0.00F+0.8F)*0.1F+swim*Mth.sin(age*0.22F+0.785F)*0.08F*0F+CVA*Mth.sin(age*1.5F+1F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-0.0F+1F)*0.12F;
        this.t11.xRot = Mth.sin(age*0.12F-0.50F+0.8F)*0.1F+swim*Mth.sin(age*0.22F+0.785F)*0.08F*1F+CVA*Mth.sin(age*1.5F+2F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-0.6F+1F)*0.12F;
        this.t12.xRot = Mth.sin(age*0.12F-1.00F+0.8F)*0.1F+swim*Mth.sin(age*0.22F+0.785F)*0.08F*2F+CVA*Mth.sin(age*1.5F+3F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-1.2F+1F)*0.12F;
        this.t13.xRot = Mth.sin(age*0.12F-1.50F+0.8F)*0.1F+swim*Mth.sin(age*0.22F+0.785F)*0.08F*3F+CVA*Mth.sin(age*1.5F+4F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-1.8F+1F)*0.12F;
        this.t14.xRot = Mth.sin(age*0.12F-2.00F+0.8F)*0.1F+swim*Mth.sin(age*0.22F+0.785F)*0.08F*4F+CVA*Mth.sin(age*1.5F+5F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-2.4F+1F)*0.12F;
        this.t15.xRot = Mth.sin(age*0.12F-2.50F+0.8F)*0.1F+swim*Mth.sin(age*0.22F+0.785F)*0.08F*5F+CVA*Mth.sin(age*1.5F+6F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-3.0F+1F)*0.12F;
        this.th2.xRot = (0.95F*(1.0F-lurk)+lurk*2.75F+swim*(0.35F+0.25F*Mth.sin(age*0.22F+1.570F))-hurt*0.4F+SEP*0.4F+LP*0.5F+Mth.sin(age*0.09F+2F)*0.08F+lurk*Mth.sin(age*0.13F+2F)*0.12F);
        this.t21.yScale = Math.max(0.02F, 1.0F-s2);
        this.t20.xRot = Mth.sin(age*0.12F-0.00F+1.6F)*0.1F+swim*Mth.sin(age*0.22F+1.570F)*0.08F*0F+CVA*Mth.sin(age*1.5F+2F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-0.0F+2F)*0.12F;
        this.t21.xRot = Mth.sin(age*0.12F-0.50F+1.6F)*0.1F+swim*Mth.sin(age*0.22F+1.570F)*0.08F*1F+CVA*Mth.sin(age*1.5F+3F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-0.6F+2F)*0.12F;
        this.t22.xRot = Mth.sin(age*0.12F-1.00F+1.6F)*0.1F+swim*Mth.sin(age*0.22F+1.570F)*0.08F*2F+CVA*Mth.sin(age*1.5F+4F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-1.2F+2F)*0.12F;
        this.t23.xRot = Mth.sin(age*0.12F-1.50F+1.6F)*0.1F+swim*Mth.sin(age*0.22F+1.570F)*0.08F*3F+CVA*Mth.sin(age*1.5F+5F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-1.8F+2F)*0.12F;
        this.t24.xRot = Mth.sin(age*0.12F-2.00F+1.6F)*0.1F+swim*Mth.sin(age*0.22F+1.570F)*0.08F*4F+CVA*Mth.sin(age*1.5F+6F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-2.4F+2F)*0.12F;
        this.t25.xRot = Mth.sin(age*0.12F-2.50F+1.6F)*0.1F+swim*Mth.sin(age*0.22F+1.570F)*0.08F*5F+CVA*Mth.sin(age*1.5F+7F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-3.0F+2F)*0.12F;
        this.th3.xRot = (0.95F*(1.0F-lurk)+lurk*2.75F+swim*(0.35F+0.25F*Mth.sin(age*0.22F+2.355F))-hurt*0.4F+SEP*0.4F+LP*0.5F+Mth.sin(age*0.09F+3F)*0.08F+lurk*Mth.sin(age*0.13F+3F)*0.12F)*(1.0F-Math.min(1.0F, GW+GS+grab))+GW*2.5F+GS*1.5F+grab*1.35F;
        this.th3.yScale = 1.0F+GS*1.9F+grab*1.2F;
        this.t31.yScale = Math.max(0.02F, 1.0F-s3);
        this.t30.xRot = Mth.sin(age*0.12F-0.00F+2.4F)*0.1F+swim*Mth.sin(age*0.22F+2.355F)*0.08F*0F+CVA*Mth.sin(age*1.5F+3F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-0.0F+3F)*0.12F+GW*0.3F-GS*0.06F-grab*(0.38F+0.1F*Mth.sin(age*0.45F+0F));
        this.t31.xRot = Mth.sin(age*0.12F-0.50F+2.4F)*0.1F+swim*Mth.sin(age*0.22F+2.355F)*0.08F*1F+CVA*Mth.sin(age*1.5F+4F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-0.6F+3F)*0.12F+GW*0.3F-GS*0.06F-grab*(0.38F+0.1F*Mth.sin(age*0.45F+1F));
        this.t32.xRot = Mth.sin(age*0.12F-1.00F+2.4F)*0.1F+swim*Mth.sin(age*0.22F+2.355F)*0.08F*2F+CVA*Mth.sin(age*1.5F+5F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-1.2F+3F)*0.12F+GW*0.3F-GS*0.06F-grab*(0.38F+0.1F*Mth.sin(age*0.45F+2F));
        this.t33.xRot = Mth.sin(age*0.12F-1.50F+2.4F)*0.1F+swim*Mth.sin(age*0.22F+2.355F)*0.08F*3F+CVA*Mth.sin(age*1.5F+6F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-1.8F+3F)*0.12F+GW*0.3F-GS*0.06F-grab*(0.38F+0.1F*Mth.sin(age*0.45F+3F));
        this.t34.xRot = Mth.sin(age*0.12F-2.00F+2.4F)*0.1F+swim*Mth.sin(age*0.22F+2.355F)*0.08F*4F+CVA*Mth.sin(age*1.5F+7F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-2.4F+3F)*0.12F+GW*0.3F-GS*0.06F-grab*(0.38F+0.1F*Mth.sin(age*0.45F+4F));
        this.t35.xRot = Mth.sin(age*0.12F-2.50F+2.4F)*0.1F+swim*Mth.sin(age*0.22F+2.355F)*0.08F*5F+CVA*Mth.sin(age*1.5F+8F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-3.0F+3F)*0.12F+GW*0.3F-GS*0.06F-grab*(0.38F+0.1F*Mth.sin(age*0.45F+5F));
        this.th4.xRot = (0.95F*(1.0F-lurk)+lurk*2.75F+swim*(0.35F+0.25F*Mth.sin(age*0.22F+3.140F))-hurt*0.4F+SEP*0.4F+LP*0.5F+Mth.sin(age*0.09F+4F)*0.08F+lurk*Mth.sin(age*0.13F+4F)*0.12F)*(1.0F-Math.min(1.0F, GW+GS+grab))+GW*2.5F+GS*1.5F+grab*1.35F;
        this.th4.yScale = 1.0F+GS*1.9F+grab*1.2F;
        this.t41.yScale = Math.max(0.02F, 1.0F-s4);
        this.t40.xRot = Mth.sin(age*0.12F-0.00F+3.2F)*0.1F+swim*Mth.sin(age*0.22F+3.140F)*0.08F*0F+CVA*Mth.sin(age*1.5F+4F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-0.0F+4F)*0.12F+GW*0.3F-GS*0.06F-grab*(0.38F+0.1F*Mth.sin(age*0.45F+0F));
        this.t41.xRot = Mth.sin(age*0.12F-0.50F+3.2F)*0.1F+swim*Mth.sin(age*0.22F+3.140F)*0.08F*1F+CVA*Mth.sin(age*1.5F+5F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-0.6F+4F)*0.12F+GW*0.3F-GS*0.06F-grab*(0.38F+0.1F*Mth.sin(age*0.45F+1F));
        this.t42.xRot = Mth.sin(age*0.12F-1.00F+3.2F)*0.1F+swim*Mth.sin(age*0.22F+3.140F)*0.08F*2F+CVA*Mth.sin(age*1.5F+6F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-1.2F+4F)*0.12F+GW*0.3F-GS*0.06F-grab*(0.38F+0.1F*Mth.sin(age*0.45F+2F));
        this.t43.xRot = Mth.sin(age*0.12F-1.50F+3.2F)*0.1F+swim*Mth.sin(age*0.22F+3.140F)*0.08F*3F+CVA*Mth.sin(age*1.5F+7F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-1.8F+4F)*0.12F+GW*0.3F-GS*0.06F-grab*(0.38F+0.1F*Mth.sin(age*0.45F+3F));
        this.t44.xRot = Mth.sin(age*0.12F-2.00F+3.2F)*0.1F+swim*Mth.sin(age*0.22F+3.140F)*0.08F*4F+CVA*Mth.sin(age*1.5F+8F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-2.4F+4F)*0.12F+GW*0.3F-GS*0.06F-grab*(0.38F+0.1F*Mth.sin(age*0.45F+4F));
        this.t45.xRot = Mth.sin(age*0.12F-2.50F+3.2F)*0.1F+swim*Mth.sin(age*0.22F+3.140F)*0.08F*5F+CVA*Mth.sin(age*1.5F+9F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-3.0F+4F)*0.12F+GW*0.3F-GS*0.06F-grab*(0.38F+0.1F*Mth.sin(age*0.45F+5F));
        this.th5.xRot = (0.95F*(1.0F-lurk)+lurk*2.75F+swim*(0.35F+0.25F*Mth.sin(age*0.22F+3.925F))-hurt*0.4F+SEP*0.4F+LP*0.5F+Mth.sin(age*0.09F+5F)*0.08F+lurk*Mth.sin(age*0.13F+5F)*0.12F);
        this.t51.yScale = Math.max(0.02F, 1.0F-s5);
        this.t50.xRot = Mth.sin(age*0.12F-0.00F+4.0F)*0.1F+swim*Mth.sin(age*0.22F+3.925F)*0.08F*0F+CVA*Mth.sin(age*1.5F+5F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-0.0F+5F)*0.12F;
        this.t51.xRot = Mth.sin(age*0.12F-0.50F+4.0F)*0.1F+swim*Mth.sin(age*0.22F+3.925F)*0.08F*1F+CVA*Mth.sin(age*1.5F+6F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-0.6F+5F)*0.12F;
        this.t52.xRot = Mth.sin(age*0.12F-1.00F+4.0F)*0.1F+swim*Mth.sin(age*0.22F+3.925F)*0.08F*2F+CVA*Mth.sin(age*1.5F+7F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-1.2F+5F)*0.12F;
        this.t53.xRot = Mth.sin(age*0.12F-1.50F+4.0F)*0.1F+swim*Mth.sin(age*0.22F+3.925F)*0.08F*3F+CVA*Mth.sin(age*1.5F+8F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-1.8F+5F)*0.12F;
        this.t54.xRot = Mth.sin(age*0.12F-2.00F+4.0F)*0.1F+swim*Mth.sin(age*0.22F+3.925F)*0.08F*4F+CVA*Mth.sin(age*1.5F+9F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-2.4F+5F)*0.12F;
        this.t55.xRot = Mth.sin(age*0.12F-2.50F+4.0F)*0.1F+swim*Mth.sin(age*0.22F+3.925F)*0.08F*5F+CVA*Mth.sin(age*1.5F+10F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-3.0F+5F)*0.12F;
        this.th6.xRot = (0.95F*(1.0F-lurk)+lurk*2.75F+swim*(0.35F+0.25F*Mth.sin(age*0.22F+4.710F))-hurt*0.4F+SEP*0.4F+LP*0.5F+Mth.sin(age*0.09F+6F)*0.08F+lurk*Mth.sin(age*0.13F+6F)*0.12F);
        this.t61.yScale = Math.max(0.02F, 1.0F-s6);
        this.t60.xRot = Mth.sin(age*0.12F-0.00F+4.8F)*0.1F+swim*Mth.sin(age*0.22F+4.710F)*0.08F*0F+CVA*Mth.sin(age*1.5F+6F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-0.0F+6F)*0.12F;
        this.t61.xRot = Mth.sin(age*0.12F-0.50F+4.8F)*0.1F+swim*Mth.sin(age*0.22F+4.710F)*0.08F*1F+CVA*Mth.sin(age*1.5F+7F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-0.6F+6F)*0.12F;
        this.t62.xRot = Mth.sin(age*0.12F-1.00F+4.8F)*0.1F+swim*Mth.sin(age*0.22F+4.710F)*0.08F*2F+CVA*Mth.sin(age*1.5F+8F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-1.2F+6F)*0.12F;
        this.t63.xRot = Mth.sin(age*0.12F-1.50F+4.8F)*0.1F+swim*Mth.sin(age*0.22F+4.710F)*0.08F*3F+CVA*Mth.sin(age*1.5F+9F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-1.8F+6F)*0.12F;
        this.t64.xRot = Mth.sin(age*0.12F-2.00F+4.8F)*0.1F+swim*Mth.sin(age*0.22F+4.710F)*0.08F*4F+CVA*Mth.sin(age*1.5F+10F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-2.4F+6F)*0.12F;
        this.t65.xRot = Mth.sin(age*0.12F-2.50F+4.8F)*0.1F+swim*Mth.sin(age*0.22F+4.710F)*0.08F*5F+CVA*Mth.sin(age*1.5F+11F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-3.0F+6F)*0.12F;
        this.th7.xRot = (0.95F*(1.0F-lurk)+lurk*2.75F+swim*(0.35F+0.25F*Mth.sin(age*0.22F+5.495F))-hurt*0.4F+SEP*0.4F+LP*0.5F+Mth.sin(age*0.09F+7F)*0.08F+lurk*Mth.sin(age*0.13F+7F)*0.12F);
        this.t71.yScale = Math.max(0.02F, 1.0F-s7);
        this.t70.xRot = Mth.sin(age*0.12F-0.00F+5.6F)*0.1F+swim*Mth.sin(age*0.22F+5.495F)*0.08F*0F+CVA*Mth.sin(age*1.5F+7F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-0.0F+7F)*0.12F;
        this.t71.xRot = Mth.sin(age*0.12F-0.50F+5.6F)*0.1F+swim*Mth.sin(age*0.22F+5.495F)*0.08F*1F+CVA*Mth.sin(age*1.5F+8F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-0.6F+7F)*0.12F;
        this.t72.xRot = Mth.sin(age*0.12F-1.00F+5.6F)*0.1F+swim*Mth.sin(age*0.22F+5.495F)*0.08F*2F+CVA*Mth.sin(age*1.5F+9F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-1.2F+7F)*0.12F;
        this.t73.xRot = Mth.sin(age*0.12F-1.50F+5.6F)*0.1F+swim*Mth.sin(age*0.22F+5.495F)*0.08F*3F+CVA*Mth.sin(age*1.5F+10F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-1.8F+7F)*0.12F;
        this.t74.xRot = Mth.sin(age*0.12F-2.00F+5.6F)*0.1F+swim*Mth.sin(age*0.22F+5.495F)*0.08F*4F+CVA*Mth.sin(age*1.5F+11F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-2.4F+7F)*0.12F;
        this.t75.xRot = Mth.sin(age*0.12F-2.50F+5.6F)*0.1F+swim*Mth.sin(age*0.22F+5.495F)*0.08F*5F+CVA*Mth.sin(age*1.5F+12F)*0.5F-hurt*0.2F+lurk*Mth.sin(age*0.2F-3.0F+7F)*0.12F;
    }

    @Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        this.root.render(matrices, vertices, light, overlay, color);
    }
}
