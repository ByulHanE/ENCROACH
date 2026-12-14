package com.example.encroach.client.model;

import com.example.encroach.entity.infected.ScreamerEntity;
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
 * 비명자 모델 (텍스처 128x256).
 * Blockbench 에서 "Java Entity (Mojang mappings)"로 내보낸 코드의 createBodyLayer() 로
 * 교체할 수 있습니다. 부위 이름을 똑같이 맞추면 아래 애니메이션(setupAnim)도 그대로 작동합니다.
 */
public class ScreamerModel extends EntityModel<ScreamerEntity> {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart petalU;
    private final ModelPart petalD;
    private final ModelPart petalR;
    private final ModelPart petalL;
    private final ModelPart ear0;
    private final ModelPart ear1;
    private final ModelPart ear2;
    private final ModelPart ear3;
    private final ModelPart ear4;
    private final ModelPart ear5;
    private final ModelPart tongue01;
    private final ModelPart tongue02;
    private final ModelPart tongue03;
    private final ModelPart tongue04;
    private final ModelPart tongue05;
    private final ModelPart tongue06;
    private final ModelPart tongue11;
    private final ModelPart tongue12;
    private final ModelPart tongue13;
    private final ModelPart tongue14;
    private final ModelPart tongue15;
    private final ModelPart tongue16;
    private final ModelPart sac;
    private final ModelPart rWing;
    private final ModelPart rWingTip;
    private final ModelPart rFinger0;
    private final ModelPart rFinger1;
    private final ModelPart rFinger2;
    private final ModelPart rFinger3;
    private final ModelPart lWing;
    private final ModelPart lWingTip;
    private final ModelPart lFinger0;
    private final ModelPart lFinger1;
    private final ModelPart lFinger2;
    private final ModelPart lFinger3;
    private final ModelPart corpse;
    private final ModelPart corpseBody;
    private final ModelPart rem0;
    private final ModelPart rem1;
    private final ModelPart rem2;
    private final ModelPart rem3;
    private final ModelPart spike0;
    private final ModelPart spike1;
    private final ModelPart spike2;
    private final ModelPart spike3;
    private final ModelPart rLeg;
    private final ModelPart rTalon;
    private final ModelPart lLeg;
    private final ModelPart lTalon;
    private final ModelPart gut01;
    private final ModelPart gut02;
    private final ModelPart gut03;
    private final ModelPart gut04;
    private final ModelPart gut05;
    private final ModelPart gut06;
    private final ModelPart gut07;
    private final ModelPart gut11;
    private final ModelPart gut12;
    private final ModelPart gut13;
    private final ModelPart gut14;
    private final ModelPart gut15;
    private final ModelPart gut16;
    private final ModelPart gut17;
    private final ModelPart gut21;
    private final ModelPart gut22;
    private final ModelPart gut23;
    private final ModelPart gut24;
    private final ModelPart gut25;
    private final ModelPart gut26;
    private final ModelPart gut27;
    private final ModelPart gut31;
    private final ModelPart gut32;
    private final ModelPart gut33;
    private final ModelPart gut34;
    private final ModelPart gut35;
    private final ModelPart gut36;
    private final ModelPart gut37;
    private final ModelPart gut41;
    private final ModelPart gut42;
    private final ModelPart gut43;
    private final ModelPart gut44;
    private final ModelPart gut45;
    private final ModelPart gut46;
    private final ModelPart gut47;
    private final ModelPart backT01;
    private final ModelPart backT02;
    private final ModelPart backT03;
    private final ModelPart backT04;
    private final ModelPart backT05;
    private final ModelPart backT11;
    private final ModelPart backT12;
    private final ModelPart backT13;
    private final ModelPart backT14;
    private final ModelPart backT15;
    private final ModelPart backT21;
    private final ModelPart backT22;
    private final ModelPart backT23;
    private final ModelPart backT24;
    private final ModelPart backT25;
    private final ModelPart tail0;
    private final ModelPart tail1;
    private final ModelPart tail2;
    private final ModelPart tail3;
    private final ModelPart tail4;
    private final ModelPart tail5;
    private final ModelPart tail6;
    private final ModelPart tail7;
    private final ModelPart tail8;
    private final ModelPart tailFin;

    public ScreamerModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.neck = this.body.getChild("neck");
        this.head = this.neck.getChild("head");
        this.petalU = this.head.getChild("petal_u");
        this.petalD = this.head.getChild("petal_d");
        this.petalR = this.head.getChild("petal_r");
        this.petalL = this.head.getChild("petal_l");
        this.ear0 = this.head.getChild("ear0");
        this.ear1 = this.head.getChild("ear1");
        this.ear2 = this.head.getChild("ear2");
        this.ear3 = this.head.getChild("ear3");
        this.ear4 = this.head.getChild("ear4");
        this.ear5 = this.head.getChild("ear5");
        this.tongue01 = this.head.getChild("tongue01");
        this.tongue02 = this.tongue01.getChild("tongue02");
        this.tongue03 = this.tongue02.getChild("tongue03");
        this.tongue04 = this.tongue03.getChild("tongue04");
        this.tongue05 = this.tongue04.getChild("tongue05");
        this.tongue06 = this.tongue05.getChild("tongue06");
        this.tongue11 = this.head.getChild("tongue11");
        this.tongue12 = this.tongue11.getChild("tongue12");
        this.tongue13 = this.tongue12.getChild("tongue13");
        this.tongue14 = this.tongue13.getChild("tongue14");
        this.tongue15 = this.tongue14.getChild("tongue15");
        this.tongue16 = this.tongue15.getChild("tongue16");
        this.sac = this.neck.getChild("sac");
        this.rWing = this.body.getChild("r_wing");
        this.rWingTip = this.rWing.getChild("r_wing_tip");
        this.rFinger0 = this.rWingTip.getChild("r_finger0");
        this.rFinger1 = this.rWingTip.getChild("r_finger1");
        this.rFinger2 = this.rWingTip.getChild("r_finger2");
        this.rFinger3 = this.rWingTip.getChild("r_finger3");
        this.lWing = this.body.getChild("l_wing");
        this.lWingTip = this.lWing.getChild("l_wing_tip");
        this.lFinger0 = this.lWingTip.getChild("l_finger0");
        this.lFinger1 = this.lWingTip.getChild("l_finger1");
        this.lFinger2 = this.lWingTip.getChild("l_finger2");
        this.lFinger3 = this.lWingTip.getChild("l_finger3");
        this.corpse = this.body.getChild("corpse");
        this.corpseBody = this.corpse.getChild("corpse_body");
        this.rem0 = this.body.getChild("rem0");
        this.rem1 = this.body.getChild("rem1");
        this.rem2 = this.body.getChild("rem2");
        this.rem3 = this.body.getChild("rem3");
        this.spike0 = this.body.getChild("spike0");
        this.spike1 = this.body.getChild("spike1");
        this.spike2 = this.body.getChild("spike2");
        this.spike3 = this.body.getChild("spike3");
        this.rLeg = this.body.getChild("r_leg");
        this.rTalon = this.rLeg.getChild("r_talon");
        this.lLeg = this.body.getChild("l_leg");
        this.lTalon = this.lLeg.getChild("l_talon");
        this.gut01 = this.body.getChild("gut01");
        this.gut02 = this.gut01.getChild("gut02");
        this.gut03 = this.gut02.getChild("gut03");
        this.gut04 = this.gut03.getChild("gut04");
        this.gut05 = this.gut04.getChild("gut05");
        this.gut06 = this.gut05.getChild("gut06");
        this.gut07 = this.gut06.getChild("gut07");
        this.gut11 = this.body.getChild("gut11");
        this.gut12 = this.gut11.getChild("gut12");
        this.gut13 = this.gut12.getChild("gut13");
        this.gut14 = this.gut13.getChild("gut14");
        this.gut15 = this.gut14.getChild("gut15");
        this.gut16 = this.gut15.getChild("gut16");
        this.gut17 = this.gut16.getChild("gut17");
        this.gut21 = this.body.getChild("gut21");
        this.gut22 = this.gut21.getChild("gut22");
        this.gut23 = this.gut22.getChild("gut23");
        this.gut24 = this.gut23.getChild("gut24");
        this.gut25 = this.gut24.getChild("gut25");
        this.gut26 = this.gut25.getChild("gut26");
        this.gut27 = this.gut26.getChild("gut27");
        this.gut31 = this.body.getChild("gut31");
        this.gut32 = this.gut31.getChild("gut32");
        this.gut33 = this.gut32.getChild("gut33");
        this.gut34 = this.gut33.getChild("gut34");
        this.gut35 = this.gut34.getChild("gut35");
        this.gut36 = this.gut35.getChild("gut36");
        this.gut37 = this.gut36.getChild("gut37");
        this.gut41 = this.body.getChild("gut41");
        this.gut42 = this.gut41.getChild("gut42");
        this.gut43 = this.gut42.getChild("gut43");
        this.gut44 = this.gut43.getChild("gut44");
        this.gut45 = this.gut44.getChild("gut45");
        this.gut46 = this.gut45.getChild("gut46");
        this.gut47 = this.gut46.getChild("gut47");
        this.backT01 = this.body.getChild("back_t01");
        this.backT02 = this.backT01.getChild("back_t02");
        this.backT03 = this.backT02.getChild("back_t03");
        this.backT04 = this.backT03.getChild("back_t04");
        this.backT05 = this.backT04.getChild("back_t05");
        this.backT11 = this.body.getChild("back_t11");
        this.backT12 = this.backT11.getChild("back_t12");
        this.backT13 = this.backT12.getChild("back_t13");
        this.backT14 = this.backT13.getChild("back_t14");
        this.backT15 = this.backT14.getChild("back_t15");
        this.backT21 = this.body.getChild("back_t21");
        this.backT22 = this.backT21.getChild("back_t22");
        this.backT23 = this.backT22.getChild("back_t23");
        this.backT24 = this.backT23.getChild("back_t24");
        this.backT25 = this.backT24.getChild("back_t25");
        this.tail0 = this.body.getChild("tail0");
        this.tail1 = this.tail0.getChild("tail1");
        this.tail2 = this.tail1.getChild("tail2");
        this.tail3 = this.tail2.getChild("tail3");
        this.tail4 = this.tail3.getChild("tail4");
        this.tail5 = this.tail4.getChild("tail5");
        this.tail6 = this.tail5.getChild("tail6");
        this.tail7 = this.tail6.getChild("tail7");
        this.tail8 = this.tail7.getChild("tail8");
        this.tailFin = this.tail8.getChild("tail_fin");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition r = modelData.getRoot();
        PartDefinition bodyData = r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(72, 0).addBox(-4.5F, -5.0F, -4.0F, 9.0F, 8.0F, 9.0F).texOffs(88, 90).addBox(-4.0F, 3.0F, -3.5F, 8.0F, 1.0F, 8.0F).texOffs(54, 100).addBox(-3.5F, -6.5F, -2.0F, 7.0F, 2.0F, 6.0F).texOffs(80, 100).addBox(-5.5F, -3.0F, 0.0F, 1.0F, 4.0F, 4.0F).texOffs(50, 109).addBox(4.5F, -2.0F, -2.0F, 1.0F, 3.0F, 3.0F).texOffs(0, 144).addBox(-4.5F, 3.5F, -2.5F, 9.0F, 1.0F, 1.0F).texOffs(20, 144).addBox(-4.5F, 3.5F, -0.5F, 9.0F, 1.0F, 1.0F).texOffs(40, 144).addBox(-4.5F, 3.5F, 1.5F, 9.0F, 1.0F, 1.0F).texOffs(60, 144).addBox(-4.5F, 3.5F, 3.5F, 9.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition neckData = bodyData.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(0, 100).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 5.0F).texOffs(80, 144).addBox(-0.5F, -3.0F, -4.0F, 1.0F, 1.0F, 1.0F).texOffs(84, 144).addBox(-0.5F, -3.0F, -1.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -1.5F, -5.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition headData = neckData.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 79).addBox(-3.0F, -3.0F, -5.0F, 6.0F, 6.0F, 5.0F).texOffs(58, 109).addBox(-2.5F, -2.5F, -5.5F, 5.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -0.5F, -5.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition petalUData = headData.addOrReplaceChild("petal_u", CubeListBuilder.create().texOffs(70, 109).addBox(-3.0F, -1.0F, -5.0F, 6.0F, 1.0F, 5.0F).texOffs(88, 144).addBox(-2.5F, 0.0F, -5.0F, 1.0F, 1.0F, 1.0F).texOffs(92, 144).addBox(1.5F, 0.0F, -5.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -2.5F, -5.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition petalDData = headData.addOrReplaceChild("petal_d", CubeListBuilder.create().texOffs(92, 109).addBox(-3.0F, 0.0F, -5.0F, 6.0F, 1.0F, 5.0F).texOffs(96, 144).addBox(-2.5F, -1.0F, -5.0F, 1.0F, 1.0F, 1.0F).texOffs(100, 144).addBox(1.5F, -1.0F, -5.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.5F, -5.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition petalRData = headData.addOrReplaceChild("petal_r", CubeListBuilder.create().texOffs(90, 79).addBox(-1.0F, -2.5F, -5.0F, 1.0F, 5.0F, 5.0F).texOffs(104, 144).addBox(0.0F, -0.5F, -5.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-3.0F, 0.0F, -5.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition petalLData = headData.addOrReplaceChild("petal_l", CubeListBuilder.create().texOffs(102, 79).addBox(0.0F, -2.5F, -5.0F, 1.0F, 5.0F, 5.0F).texOffs(108, 144).addBox(-1.0F, -0.5F, -5.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(3.0F, 0.0F, -5.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition ear0Data = headData.addOrReplaceChild("ear0", CubeListBuilder.create().texOffs(18, 100).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F).texOffs(112, 144).addBox(-0.5F, -8.0F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-3.0F, -3.0F, -2.0F, 0.25F, 0.00F, -0.50F));
        PartDefinition ear1Data = headData.addOrReplaceChild("ear1", CubeListBuilder.create().texOffs(26, 100).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F).texOffs(116, 144).addBox(-0.5F, -8.0F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(3.0F, -3.0F, -2.0F, 0.25F, 0.00F, 0.50F));
        PartDefinition ear2Data = headData.addOrReplaceChild("ear2", CubeListBuilder.create().texOffs(104, 100).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F).texOffs(120, 144).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-2.5F, -3.0F, 0.5F, 0.50F, 0.00F, -0.90F));
        PartDefinition ear3Data = headData.addOrReplaceChild("ear3", CubeListBuilder.create().texOffs(112, 100).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F).texOffs(124, 144).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(2.5F, -3.0F, 0.5F, 0.50F, 0.00F, 0.90F));
        PartDefinition ear4Data = headData.addOrReplaceChild("ear4", CubeListBuilder.create().texOffs(114, 109).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F).texOffs(0, 146).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-1.0F, -3.0F, 1.5F, 0.70F, 0.00F, -0.25F));
        PartDefinition ear5Data = headData.addOrReplaceChild("ear5", CubeListBuilder.create().texOffs(0, 116).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F).texOffs(4, 146).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(1.0F, -3.0F, 1.5F, 0.70F, 0.00F, 0.25F));
        PartDefinition tongue01Data = headData.addOrReplaceChild("tongue01", CubeListBuilder.create().texOffs(64, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.1F, 1.0F),
                PartPose.offsetAndRotation(-1.0F, 0.5F, -5.0F, -1.26F, 0.00F, 0.67F));
        PartDefinition tongue02Data = tongue01Data.addOrReplaceChild("tongue02", CubeListBuilder.create().texOffs(68, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.1F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.1F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition tongue03Data = tongue02Data.addOrReplaceChild("tongue03", CubeListBuilder.create().texOffs(72, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.1F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.1F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition tongue04Data = tongue03Data.addOrReplaceChild("tongue04", CubeListBuilder.create().texOffs(76, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.1F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.1F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition tongue05Data = tongue04Data.addOrReplaceChild("tongue05", CubeListBuilder.create().texOffs(80, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.1F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.1F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition tongue06Data = tongue05Data.addOrReplaceChild("tongue06", CubeListBuilder.create().texOffs(84, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.1F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.1F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition tongue11Data = headData.addOrReplaceChild("tongue11", CubeListBuilder.create().texOffs(88, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.1F, 1.0F),
                PartPose.offsetAndRotation(1.0F, 0.5F, -5.0F, -1.26F, 0.00F, -0.67F));
        PartDefinition tongue12Data = tongue11Data.addOrReplaceChild("tongue12", CubeListBuilder.create().texOffs(92, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.1F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.1F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition tongue13Data = tongue12Data.addOrReplaceChild("tongue13", CubeListBuilder.create().texOffs(96, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.1F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.1F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition tongue14Data = tongue13Data.addOrReplaceChild("tongue14", CubeListBuilder.create().texOffs(100, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.1F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.1F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition tongue15Data = tongue14Data.addOrReplaceChild("tongue15", CubeListBuilder.create().texOffs(104, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.1F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.1F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition tongue16Data = tongue15Data.addOrReplaceChild("tongue16", CubeListBuilder.create().texOffs(108, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.1F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.1F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition sacData = neckData.addOrReplaceChild("sac", CubeListBuilder.create().texOffs(34, 100).addBox(-2.5F, 0.0F, -3.0F, 5.0F, 4.0F, 5.0F).texOffs(24, 127).addBox(-1.5F, 3.5F, -2.0F, 3.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, -2.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition rWingData = bodyData.addOrReplaceChild("r_wing", CubeListBuilder.create().texOffs(36, 127).addBox(-12.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F).texOffs(112, 135).addBox(-7.0F, -1.5F, -1.5F, 2.0F, 1.0F, 2.0F).texOffs(0, 90).addBox(-12.0F, 0.0F, 0.0F, 12.0F, 0.0F, 10.0F),
                PartPose.offsetAndRotation(-4.5F, -3.0F, -1.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition rWingTipData = rWingData.addOrReplaceChild("r_wing_tip", CubeListBuilder.create().texOffs(64, 127).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F).texOffs(72, 127).addBox(-0.5F, -1.0F, -3.5F, 1.0F, 1.0F, 3.0F).texOffs(8, 146).addBox(-0.5F, -2.0F, -4.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-12.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition rFinger0Data = rWingTipData.addOrReplaceChild("r_finger0", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 17.0F).texOffs(120, 135).addBox(-0.5F, -0.5F, 16.0F, 1.0F, 1.0F, 2.0F).texOffs(68, 18).addBox(0.0F, 0.0F, 0.5F, 7.0F, 0.0F, 16.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, -1.45F, 0.00F));
        PartDefinition rFinger1Data = rWingTipData.addOrReplaceChild("r_finger1", CubeListBuilder.create().texOffs(0, 18).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 16.0F).texOffs(0, 138).addBox(-0.5F, -0.5F, 15.0F, 1.0F, 1.0F, 2.0F).texOffs(46, 35).addBox(0.0F, 0.0F, 0.5F, 7.0F, 0.0F, 15.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, -1.05F, 0.00F));
        PartDefinition rFinger2Data = rWingTipData.addOrReplaceChild("r_finger2", CubeListBuilder.create().texOffs(44, 51).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 14.0F).texOffs(6, 138).addBox(-0.5F, -0.5F, 13.0F, 1.0F, 1.0F, 2.0F).texOffs(0, 66).addBox(0.0F, 0.0F, 0.5F, 7.0F, 0.0F, 13.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, -0.65F, 0.00F));
        PartDefinition rFinger3Data = rWingTipData.addOrReplaceChild("r_finger3", CubeListBuilder.create().texOffs(80, 66).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 11.0F).texOffs(12, 138).addBox(-0.5F, -0.5F, 10.0F, 1.0F, 1.0F, 2.0F).texOffs(22, 79).addBox(0.0F, 0.0F, 0.5F, 7.0F, 0.0F, 10.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, -0.25F, 0.00F));
        PartDefinition lWingData = bodyData.addOrReplaceChild("l_wing", CubeListBuilder.create().texOffs(80, 127).addBox(0.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F).texOffs(18, 138).addBox(5.0F, -1.5F, -1.5F, 2.0F, 1.0F, 2.0F).texOffs(44, 90).addBox(0.0F, 0.0F, 0.0F, 12.0F, 0.0F, 10.0F),
                PartPose.offsetAndRotation(4.5F, -3.0F, -1.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition lWingTipData = lWingData.addOrReplaceChild("l_wing_tip", CubeListBuilder.create().texOffs(108, 127).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F).texOffs(116, 127).addBox(-0.5F, -1.0F, -3.5F, 1.0F, 1.0F, 3.0F).texOffs(12, 146).addBox(-0.5F, -2.0F, -4.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(12.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition lFinger0Data = lWingTipData.addOrReplaceChild("l_finger0", CubeListBuilder.create().texOffs(36, 0).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 17.0F).texOffs(26, 138).addBox(-0.5F, -0.5F, 16.0F, 1.0F, 1.0F, 2.0F).texOffs(0, 35).addBox(-7.0F, 0.0F, 0.5F, 7.0F, 0.0F, 16.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 1.45F, 0.00F));
        PartDefinition lFinger1Data = lWingTipData.addOrReplaceChild("l_finger1", CubeListBuilder.create().texOffs(34, 18).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 16.0F).texOffs(32, 138).addBox(-0.5F, -0.5F, 15.0F, 1.0F, 1.0F, 2.0F).texOffs(0, 51).addBox(-7.0F, 0.0F, 0.5F, 7.0F, 0.0F, 15.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 1.05F, 0.00F));
        PartDefinition lFinger2Data = lWingTipData.addOrReplaceChild("l_finger2", CubeListBuilder.create().texOffs(74, 51).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 14.0F).texOffs(38, 138).addBox(-0.5F, -0.5F, 13.0F, 1.0F, 1.0F, 2.0F).texOffs(40, 66).addBox(-7.0F, 0.0F, 0.5F, 7.0F, 0.0F, 13.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.65F, 0.00F));
        PartDefinition lFinger3Data = lWingTipData.addOrReplaceChild("l_finger3", CubeListBuilder.create().texOffs(104, 66).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 11.0F).texOffs(44, 138).addBox(-0.5F, -0.5F, 10.0F, 1.0F, 1.0F, 2.0F).texOffs(56, 79).addBox(-7.0F, 0.0F, 0.5F, 7.0F, 0.0F, 10.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.25F, 0.00F));
        PartDefinition corpseData = bodyData.addOrReplaceChild("corpse", CubeListBuilder.create().texOffs(20, 122).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(2.5F, 4.0F, 2.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition corpseBodyData = corpseData.addOrReplaceChild("corpse_body", CubeListBuilder.create().texOffs(8, 116).addBox(-1.5F, 0.0F, -1.0F, 3.0F, 4.0F, 2.0F).texOffs(18, 116).addBox(-1.5F, 4.0F, -1.5F, 3.0F, 3.0F, 3.0F).texOffs(0, 131).addBox(-4.5F, 1.0F, 0.0F, 3.0F, 0.0F, 4.0F).texOffs(14, 131).addBox(1.5F, 1.0F, 0.0F, 3.0F, 0.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 3.14F));
        PartDefinition rem0Data = bodyData.addOrReplaceChild("rem0", CubeListBuilder.create().texOffs(30, 116).addBox(-1.5F, -3.0F, -1.5F, 3.0F, 3.0F, 3.0F).texOffs(50, 138).addBox(-1.5F, -5.0F, 0.0F, 1.0F, 2.0F, 1.0F).texOffs(54, 138).addBox(0.5F, -5.0F, 0.0F, 1.0F, 2.0F, 1.0F).texOffs(58, 138).addBox(-4.0F, -2.0F, 0.0F, 3.0F, 0.0F, 3.0F).texOffs(70, 138).addBox(1.5F, -2.0F, 0.0F, 3.0F, 0.0F, 3.0F),
                PartPose.offsetAndRotation(-3.0F, -5.0F, -1.0F, 0.30F, 0.60F, -0.50F));
        PartDefinition rem1Data = bodyData.addOrReplaceChild("rem1", CubeListBuilder.create().texOffs(42, 116).addBox(-1.5F, -3.0F, -1.5F, 3.0F, 3.0F, 3.0F).texOffs(82, 138).addBox(-1.5F, -5.0F, 0.0F, 1.0F, 2.0F, 1.0F).texOffs(86, 138).addBox(0.5F, -5.0F, 0.0F, 1.0F, 2.0F, 1.0F).texOffs(90, 138).addBox(-4.0F, -2.0F, 0.0F, 3.0F, 0.0F, 3.0F).texOffs(102, 138).addBox(1.5F, -2.0F, 0.0F, 3.0F, 0.0F, 3.0F),
                PartPose.offsetAndRotation(2.5F, -5.5F, 2.0F, 0.30F, -0.80F, 0.60F));
        PartDefinition rem2Data = bodyData.addOrReplaceChild("rem2", CubeListBuilder.create().texOffs(54, 116).addBox(-1.5F, -3.0F, -1.5F, 3.0F, 3.0F, 3.0F).texOffs(114, 138).addBox(-1.5F, -5.0F, 0.0F, 1.0F, 2.0F, 1.0F).texOffs(118, 138).addBox(0.5F, -5.0F, 0.0F, 1.0F, 2.0F, 1.0F).texOffs(0, 141).addBox(-4.0F, -2.0F, 0.0F, 3.0F, 0.0F, 3.0F).texOffs(12, 141).addBox(1.5F, -2.0F, 0.0F, 3.0F, 0.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -5.0F, 4.5F, 0.30F, 3.10F, 0.20F));
        PartDefinition rem3Data = bodyData.addOrReplaceChild("rem3", CubeListBuilder.create().texOffs(66, 116).addBox(-1.5F, -3.0F, -1.5F, 3.0F, 3.0F, 3.0F).texOffs(24, 141).addBox(-1.5F, -5.0F, 0.0F, 1.0F, 2.0F, 1.0F).texOffs(28, 141).addBox(0.5F, -5.0F, 0.0F, 1.0F, 2.0F, 1.0F).texOffs(32, 141).addBox(-4.0F, -2.0F, 0.0F, 3.0F, 0.0F, 3.0F).texOffs(44, 141).addBox(1.5F, -2.0F, 0.0F, 3.0F, 0.0F, 3.0F),
                PartPose.offsetAndRotation(-2.0F, -4.5F, 5.5F, 0.30F, 2.40F, -0.90F));
        PartDefinition spike0Data = bodyData.addOrReplaceChild("spike0", CubeListBuilder.create().texOffs(28, 131).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -5.0F, -3.0F, -0.38F, 0.00F, 0.00F));
        PartDefinition spike1Data = bodyData.addOrReplaceChild("spike1", CubeListBuilder.create().texOffs(24, 122).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -5.0F, -0.5F, -0.12F, 0.00F, 0.00F));
        PartDefinition spike2Data = bodyData.addOrReplaceChild("spike2", CubeListBuilder.create().texOffs(32, 131).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -5.0F, 2.0F, 0.12F, 0.00F, 0.00F));
        PartDefinition spike3Data = bodyData.addOrReplaceChild("spike3", CubeListBuilder.create().texOffs(56, 141).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -5.0F, 4.5F, 0.38F, 0.00F, 0.00F));
        PartDefinition rLegData = bodyData.addOrReplaceChild("r_leg", CubeListBuilder.create().texOffs(120, 100).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F),
                PartPose.offsetAndRotation(-2.5F, 3.5F, 3.5F, 0.50F, 0.00F, 0.00F));
        PartDefinition rTalonData = rLegData.addOrReplaceChild("r_talon", CubeListBuilder.create().texOffs(28, 122).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F).texOffs(60, 141).addBox(-0.5F, 3.5F, -2.0F, 1.0F, 1.0F, 2.0F).texOffs(16, 146).addBox(-0.5F, 2.5F, -2.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -0.60F, 0.00F, 0.00F));
        PartDefinition lLegData = bodyData.addOrReplaceChild("l_leg", CubeListBuilder.create().texOffs(124, 100).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F),
                PartPose.offsetAndRotation(2.5F, 3.5F, 3.5F, 0.50F, 0.00F, 0.00F));
        PartDefinition lTalonData = lLegData.addOrReplaceChild("l_talon", CubeListBuilder.create().texOffs(32, 122).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F).texOffs(66, 141).addBox(-0.5F, 3.5F, -2.0F, 1.0F, 1.0F, 2.0F).texOffs(20, 146).addBox(-0.5F, 2.5F, -2.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -0.60F, 0.00F, 0.00F));
        PartDefinition gut01Data = bodyData.addOrReplaceChild("gut01", CubeListBuilder.create().texOffs(44, 122).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(-2.5F, 3.5F, -1.0F, -0.07F, 0.00F, 0.36F));
        PartDefinition gut02Data = gut01Data.addOrReplaceChild("gut02", CubeListBuilder.create().texOffs(52, 122).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut03Data = gut02Data.addOrReplaceChild("gut03", CubeListBuilder.create().texOffs(44, 131).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut04Data = gut03Data.addOrReplaceChild("gut04", CubeListBuilder.create().texOffs(48, 131).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut05Data = gut04Data.addOrReplaceChild("gut05", CubeListBuilder.create().texOffs(52, 131).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut06Data = gut05Data.addOrReplaceChild("gut06", CubeListBuilder.create().texOffs(56, 131).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut07Data = gut06Data.addOrReplaceChild("gut07", CubeListBuilder.create().texOffs(60, 131).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut11Data = bodyData.addOrReplaceChild("gut11", CubeListBuilder.create().texOffs(60, 122).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(2.5F, 3.5F, -1.0F, -0.07F, 0.00F, -0.36F));
        PartDefinition gut12Data = gut11Data.addOrReplaceChild("gut12", CubeListBuilder.create().texOffs(68, 122).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut13Data = gut12Data.addOrReplaceChild("gut13", CubeListBuilder.create().texOffs(64, 131).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut14Data = gut13Data.addOrReplaceChild("gut14", CubeListBuilder.create().texOffs(68, 131).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut15Data = gut14Data.addOrReplaceChild("gut15", CubeListBuilder.create().texOffs(72, 131).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut16Data = gut15Data.addOrReplaceChild("gut16", CubeListBuilder.create().texOffs(76, 131).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut17Data = gut16Data.addOrReplaceChild("gut17", CubeListBuilder.create().texOffs(80, 131).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut21Data = bodyData.addOrReplaceChild("gut21", CubeListBuilder.create().texOffs(76, 122).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(-1.0F, 3.5F, 2.0F, 0.16F, 0.00F, 0.15F));
        PartDefinition gut22Data = gut21Data.addOrReplaceChild("gut22", CubeListBuilder.create().texOffs(84, 122).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut23Data = gut22Data.addOrReplaceChild("gut23", CubeListBuilder.create().texOffs(84, 131).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut24Data = gut23Data.addOrReplaceChild("gut24", CubeListBuilder.create().texOffs(88, 131).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut25Data = gut24Data.addOrReplaceChild("gut25", CubeListBuilder.create().texOffs(92, 131).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut26Data = gut25Data.addOrReplaceChild("gut26", CubeListBuilder.create().texOffs(96, 131).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut27Data = gut26Data.addOrReplaceChild("gut27", CubeListBuilder.create().texOffs(100, 131).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut31Data = bodyData.addOrReplaceChild("gut31", CubeListBuilder.create().texOffs(92, 122).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(1.5F, 3.5F, 3.0F, 0.23F, 0.00F, -0.22F));
        PartDefinition gut32Data = gut31Data.addOrReplaceChild("gut32", CubeListBuilder.create().texOffs(100, 122).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut33Data = gut32Data.addOrReplaceChild("gut33", CubeListBuilder.create().texOffs(104, 131).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut34Data = gut33Data.addOrReplaceChild("gut34", CubeListBuilder.create().texOffs(108, 131).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut35Data = gut34Data.addOrReplaceChild("gut35", CubeListBuilder.create().texOffs(112, 131).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut36Data = gut35Data.addOrReplaceChild("gut36", CubeListBuilder.create().texOffs(116, 131).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut37Data = gut36Data.addOrReplaceChild("gut37", CubeListBuilder.create().texOffs(120, 131).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut41Data = bodyData.addOrReplaceChild("gut41", CubeListBuilder.create().texOffs(108, 122).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 3.5F, 0.5F, 0.04F, 0.00F, -0.00F));
        PartDefinition gut42Data = gut41Data.addOrReplaceChild("gut42", CubeListBuilder.create().texOffs(116, 122).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut43Data = gut42Data.addOrReplaceChild("gut43", CubeListBuilder.create().texOffs(124, 131).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut44Data = gut43Data.addOrReplaceChild("gut44", CubeListBuilder.create().texOffs(0, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut45Data = gut44Data.addOrReplaceChild("gut45", CubeListBuilder.create().texOffs(4, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut46Data = gut45Data.addOrReplaceChild("gut46", CubeListBuilder.create().texOffs(8, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition gut47Data = gut46Data.addOrReplaceChild("gut47", CubeListBuilder.create().texOffs(12, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.15F, 0.00F, 0.00F));
        PartDefinition backT01Data = bodyData.addOrReplaceChild("back_t01", CubeListBuilder.create().texOffs(0, 127).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.3F, 2.0F),
                PartPose.offsetAndRotation(-2.5F, -6.0F, -1.0F, 0.24F, 0.00F, 2.53F));
        PartDefinition backT02Data = backT01Data.addOrReplaceChild("back_t02", CubeListBuilder.create().texOffs(16, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.3F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.3F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition backT03Data = backT02Data.addOrReplaceChild("back_t03", CubeListBuilder.create().texOffs(20, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.3F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.3F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition backT04Data = backT03Data.addOrReplaceChild("back_t04", CubeListBuilder.create().texOffs(24, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.3F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.3F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition backT05Data = backT04Data.addOrReplaceChild("back_t05", CubeListBuilder.create().texOffs(28, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.3F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.3F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition backT11Data = bodyData.addOrReplaceChild("back_t11", CubeListBuilder.create().texOffs(8, 127).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.3F, 2.0F),
                PartPose.offsetAndRotation(2.5F, -6.0F, 0.0F, 0.32F, 0.00F, -2.53F));
        PartDefinition backT12Data = backT11Data.addOrReplaceChild("back_t12", CubeListBuilder.create().texOffs(32, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.3F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.3F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition backT13Data = backT12Data.addOrReplaceChild("back_t13", CubeListBuilder.create().texOffs(36, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.3F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.3F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition backT14Data = backT13Data.addOrReplaceChild("back_t14", CubeListBuilder.create().texOffs(40, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.3F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.3F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition backT15Data = backT14Data.addOrReplaceChild("back_t15", CubeListBuilder.create().texOffs(44, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.3F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.3F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition backT21Data = bodyData.addOrReplaceChild("back_t21", CubeListBuilder.create().texOffs(16, 127).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.3F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, 3.0F, 0.73F, 0.00F, -3.14F));
        PartDefinition backT22Data = backT21Data.addOrReplaceChild("back_t22", CubeListBuilder.create().texOffs(48, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.3F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.3F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition backT23Data = backT22Data.addOrReplaceChild("back_t23", CubeListBuilder.create().texOffs(52, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.3F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.3F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition backT24Data = backT23Data.addOrReplaceChild("back_t24", CubeListBuilder.create().texOffs(56, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.3F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.3F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition backT25Data = backT24Data.addOrReplaceChild("back_t25", CubeListBuilder.create().texOffs(60, 135).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.3F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.3F, 0.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition tail0Data = bodyData.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(90, 100).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 3.5F).texOffs(72, 141).addBox(-0.5F, -4.0F, 1.2F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 4.5F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail1Data = tail0Data.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(0, 109).addBox(-1.8F, -1.8F, 0.0F, 3.5F, 3.5F, 3.5F).texOffs(76, 141).addBox(-0.5F, -3.8F, 1.2F, 1.0F, 2.0F, 1.0F).texOffs(88, 141).addBox(-2.2F, -0.5F, 0.9F, 4.5F, 1.0F, 1.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail2Data = tail1Data.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(26, 109).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 3.5F).texOffs(80, 141).addBox(-0.5F, -3.5F, 1.2F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail3Data = tail2Data.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(38, 109).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 3.5F).texOffs(84, 141).addBox(-0.5F, -3.5F, 1.2F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail4Data = tail3Data.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(78, 116).addBox(-1.2F, -1.2F, 0.0F, 2.5F, 2.5F, 3.5F).texOffs(24, 146).addBox(-0.5F, -2.2F, 1.2F, 1.0F, 1.0F, 1.0F).texOffs(98, 141).addBox(-1.8F, -0.5F, 0.9F, 3.5F, 1.0F, 1.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail5Data = tail4Data.addOrReplaceChild("tail5", CubeListBuilder.create().texOffs(0, 122).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 3.5F).texOffs(28, 146).addBox(-0.5F, -2.0F, 1.2F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail6Data = tail5Data.addOrReplaceChild("tail6", CubeListBuilder.create().texOffs(10, 122).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 3.5F).texOffs(32, 146).addBox(-0.5F, -2.0F, 1.2F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail7Data = tail6Data.addOrReplaceChild("tail7", CubeListBuilder.create().texOffs(36, 122).addBox(-0.8F, -0.8F, 0.0F, 1.5F, 1.5F, 3.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail8Data = tail7Data.addOrReplaceChild("tail8", CubeListBuilder.create().texOffs(36, 131).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tailFinData = tail8Data.addOrReplaceChild("tail_fin", CubeListBuilder.create().texOffs(12, 109).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 6.0F).texOffs(106, 141).addBox(-0.5F, -0.5F, 5.5F, 1.0F, 1.0F, 1.5F).texOffs(36, 146).addBox(-1.5F, -0.5F, 4.0F, 1.0F, 1.0F, 1.0F).texOffs(40, 146).addBox(0.5F, -0.5F, 4.0F, 1.0F, 1.0F, 1.0F).texOffs(88, 116).addBox(-5.0F, 0.0F, -0.5F, 4.5F, 0.0F, 6.0F).texOffs(108, 116).addBox(0.5F, 0.0F, -0.5F, 4.5F, 0.0F, 6.0F).texOffs(44, 146).addBox(-5.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F).texOffs(48, 146).addBox(4.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 2.5F, 0.00F, 0.00F, 0.00F));
        return LayerDefinition.create(modelData, 128, 256);
    }

    @Override
    public void setupAnim(ScreamerEntity entity, float limbAngle, float limbDistance,
                          float age, float headYaw, float headPitch) {
        float attack = entity.getAggroAnim(age - entity.tickCount); // 0~1, 부드럽게 올라가고 내려감
        float strike = attack;
        float hurt = entity.hurtTime > 0 ? entity.hurtTime / 10.0F : 0.0F;
        float death = Math.min(1.0F, entity.deathTime / 20.0F);
        float swing = this.attackTime;
        float scream = entity.getScreamAnim(age - entity.tickCount);
        float swell = entity.getSwellAnim(age - entity.tickCount);
        float focus = entity.getFocusAnim(age - entity.tickCount);
        float w1 = entity.getWind(1, age - entity.tickCount), s1 = entity.getStrike(1, age - entity.tickCount);
        float w2 = entity.getWind(2, age - entity.tickCount), s2 = entity.getStrike(2, age - entity.tickCount);
        float w3 = entity.getWind(3, age - entity.tickCount), s3 = entity.getStrike(3, age - entity.tickCount);
        strike = Math.max(strike, s3);
        this.body.xRot = 0.1F+limbDistance*0.3F-Mth.cos(age*0.55F)*0.05F-w1*0.3F+s1*0.55F-w2*0.1F+s2*0.35F-scream*0.65F+focus*0.35F+swell*0.15F+Mth.sin(age*3.1F)*(scream+focus)*0.05F;
        this.body.yRot = w3*-0.9F+s3*1.6F;
        this.body.zRot = Mth.sin(age*0.21F)*0.05F+w3*0.25F-s3*0.3F+Mth.sin(age*3.1F)*(scream+focus)*0.05F;
        this.body.y = 8.0F-Mth.cos(age*0.55F)*1.2F-scream*1.0F;
        this.rWing.zRot = (-1F)*(-Mth.sin(age*0.55F)*(0.75F*(1.0F-scream*0.6F)*(1.0F-focus*0.8F)*(1.0F-w1*0.7F)*(1.0F-s1*0.8F))-0.15F-w1*1.0F+s1*1.2F-scream*0.65F+swell*0.3F+w3*0.2F);
        this.rWing.yRot = (-1F)*(-Math.max(0.0F,Mth.cos(age*0.55F))*0.1F+w1*0.35F-s1*0.45F+focus*0.9F+s2*0.3F-scream*0.2F);
        this.rWing.xRot = -0.1F+s1*0.5F-w1*0.2F;
        this.rWingTip.zRot = (-1F)*(-Mth.sin(age*0.55F-0.9F)*0.6F*(0.75F*(1.0F-scream*0.6F)*(1.0F-focus*0.8F)*(1.0F-w1*0.7F)*(1.0F-s1*0.8F))-0.1F-w1*0.5F+s1*0.6F-scream*0.5F+focus*0.6F);
        this.rWingTip.yRot = (-1F)*(-s1*0.7F+w1*0.3F);
        this.rFinger0.yRot = (-1F)*(1.45F-(Math.max(0.0F,Mth.cos(age*0.55F))*0.35F*(1.0F-scream)+focus*0.6F+w1*0.2F-scream*0.15F)*1.00F);
        this.rFinger1.yRot = (-1F)*(1.05F-(Math.max(0.0F,Mth.cos(age*0.55F))*0.35F*(1.0F-scream)+focus*0.6F+w1*0.2F-scream*0.15F)*0.67F);
        this.rFinger2.yRot = (-1F)*(0.65F-(Math.max(0.0F,Mth.cos(age*0.55F))*0.35F*(1.0F-scream)+focus*0.6F+w1*0.2F-scream*0.15F)*0.33F);
        this.rFinger3.yRot = (-1F)*(0.25F-(Math.max(0.0F,Mth.cos(age*0.55F))*0.35F*(1.0F-scream)+focus*0.6F+w1*0.2F-scream*0.15F)*0.00F);
        this.rLeg.xRot = 0.5F+limbDistance*0.4F+Mth.sin(age*0.3F+-1F)*0.12F+w1*0.4F-s1*1.0F-s2*0.6F;
        this.rTalon.xRot = -0.6F-s1*0.6F+Mth.sin(age*0.3F+-1F-0.5F)*0.15F;
        this.lWing.zRot = (1F)*(-Mth.sin(age*0.55F)*(0.75F*(1.0F-scream*0.6F)*(1.0F-focus*0.8F)*(1.0F-w1*0.7F)*(1.0F-s1*0.8F))-0.15F-w1*1.0F+s1*1.2F-scream*0.65F+swell*0.3F+w3*0.2F);
        this.lWing.yRot = (1F)*(-Math.max(0.0F,Mth.cos(age*0.55F))*0.1F+w1*0.35F-s1*0.45F+focus*0.9F+s2*0.3F-scream*0.2F);
        this.lWing.xRot = -0.1F+s1*0.5F-w1*0.2F;
        this.lWingTip.zRot = (1F)*(-Mth.sin(age*0.55F-0.9F)*0.6F*(0.75F*(1.0F-scream*0.6F)*(1.0F-focus*0.8F)*(1.0F-w1*0.7F)*(1.0F-s1*0.8F))-0.1F-w1*0.5F+s1*0.6F-scream*0.5F+focus*0.6F);
        this.lWingTip.yRot = (1F)*(-s1*0.7F+w1*0.3F);
        this.lFinger0.yRot = (1F)*(1.45F-(Math.max(0.0F,Mth.cos(age*0.55F))*0.35F*(1.0F-scream)+focus*0.6F+w1*0.2F-scream*0.15F)*1.00F);
        this.lFinger1.yRot = (1F)*(1.05F-(Math.max(0.0F,Mth.cos(age*0.55F))*0.35F*(1.0F-scream)+focus*0.6F+w1*0.2F-scream*0.15F)*0.67F);
        this.lFinger2.yRot = (1F)*(0.65F-(Math.max(0.0F,Mth.cos(age*0.55F))*0.35F*(1.0F-scream)+focus*0.6F+w1*0.2F-scream*0.15F)*0.33F);
        this.lFinger3.yRot = (1F)*(0.25F-(Math.max(0.0F,Mth.cos(age*0.55F))*0.35F*(1.0F-scream)+focus*0.6F+w1*0.2F-scream*0.15F)*0.00F);
        this.lLeg.xRot = 0.5F+limbDistance*0.4F+Mth.sin(age*0.3F+1F)*0.12F+w1*0.4F-s1*1.0F-s2*0.6F;
        this.lTalon.xRot = -0.6F-s1*0.6F+Mth.sin(age*0.3F+1F-0.5F)*0.15F;
        this.petalU.xRot = -(0.12F+attack*0.25F+w2*1.1F-s2*0.3F+scream*1.0F+swell*0.2F+focus*0.9F+Math.abs(Mth.sin(age*0.2F))*0.06F);
        this.petalD.xRot = (0.12F+attack*0.25F+w2*1.1F-s2*0.3F+scream*1.0F+swell*0.2F+focus*0.9F+Math.abs(Mth.sin(age*0.2F))*0.06F);
        this.petalR.yRot = -(0.12F+attack*0.25F+w2*1.1F-s2*0.3F+scream*1.0F+swell*0.2F+focus*0.9F+Math.abs(Mth.sin(age*0.2F))*0.06F);
        this.petalL.yRot = (0.12F+attack*0.25F+w2*1.1F-s2*0.3F+scream*1.0F+swell*0.2F+focus*0.9F+Math.abs(Mth.sin(age*0.2F))*0.06F);
        this.neck.xRot = 0.15F-w2*0.7F+s2*0.6F-scream*0.9F-focus*0.15F+swell*0.25F+headPitch*0.0175F*0.5F;
        this.neck.yRot = headYaw*0.0175F*0.5F;
        this.neck.zScale = 1.0F+s2*0.9F;
        this.head.zScale = 1.0F/(1.0F+s2*0.9F);
        this.head.xRot = -0.1F-scream*0.4F+Mth.sin(age*0.37F)*0.03F+focus*0.15F;
        this.head.yRot = headYaw*0.0175F*0.3F+(Mth.sin(age*0.61F)*Mth.sin(age*0.61F)*Mth.sin(age*0.61F)*Mth.sin(age*0.27F))*0.3F*(1.0F-scream)*(1.0F-focus);
        this.sac.xScale = (1.0F+swell*0.6F+scream*0.35F+focus*0.45F+Math.abs(Mth.sin(age*0.15F))*0.06F);
        this.sac.zScale = (1.0F+swell*0.6F+scream*0.35F+focus*0.45F+Math.abs(Mth.sin(age*0.15F))*0.06F);
        this.sac.yScale = (1.0F+swell*0.4F+scream*0.2F+focus*0.3F);
        this.ear0.zRot = -0.5F+(-1F)*(scream*0.5F-swell*0.3F-focus*0.4F+Math.abs(Mth.sin(age*0.4F+0F))*0.08F);
        this.ear1.zRot = 0.5F+(1F)*(scream*0.5F-swell*0.3F-focus*0.4F+Math.abs(Mth.sin(age*0.4F+1F))*0.08F);
        this.ear2.zRot = -0.9F+(-1F)*(scream*0.5F-swell*0.3F-focus*0.4F+Math.abs(Mth.sin(age*0.4F+2F))*0.08F);
        this.ear3.zRot = 0.9F+(1F)*(scream*0.5F-swell*0.3F-focus*0.4F+Math.abs(Mth.sin(age*0.4F+3F))*0.08F);
        this.ear4.zRot = -0.25F+(-1F)*(scream*0.5F-swell*0.3F-focus*0.4F+Math.abs(Mth.sin(age*0.4F+4F))*0.08F);
        this.ear5.zRot = 0.25F+(1F)*(scream*0.5F-swell*0.3F-focus*0.4F+Math.abs(Mth.sin(age*0.4F+5F))*0.08F);
        this.corpse.xRot = Mth.sin(age*0.3F)*0.25F+limbDistance*0.5F-s3*0.6F;
        this.corpse.zRot = Mth.sin(age*0.23F+1.0F)*0.3F+s3*0.8F;
        this.corpseBody.xRot = Mth.sin(age*0.3F-0.8F)*0.3F;
        this.rem0.yRot = 0.6F+Mth.sin(age*0.4F+0F)*0.08F;
        this.rem1.yRot = -0.8F+Mth.sin(age*0.4F+1F)*0.08F;
        this.rem2.yRot = 3.1F+Mth.sin(age*0.4F+2F)*0.08F;
        this.rem3.yRot = 2.4F+Mth.sin(age*0.4F+3F)*0.08F;
        this.tail0.yRot = Mth.sin(age*0.22F-0.00F)*0.058F*(1.0F-limbDistance*0.6F)+w3*0.322F-s3*0.189F+s1*Mth.sin(age*0.9F-0.00F)*0.08F;
        this.tail0.xRot = -0.25F+Mth.sin(age*0.17F-0.00F)*0.06F*(1.0F-limbDistance*0.5F)+Mth.cos(age*0.55F-0.60F)*0.06F-limbDistance*0.3F-scream*0.1F+focus*0.04F-s2*0.03F;
        this.tail1.yRot = Mth.sin(age*0.22F-0.55F)*0.066F*(1.0F-limbDistance*0.6F)+w3*0.294F-s3*0.228F+s1*Mth.sin(age*0.9F-0.50F)*0.08F;
        this.tail1.xRot = -0.04F+Mth.sin(age*0.17F-0.60F)*0.06F*(1.0F-limbDistance*0.5F)+Mth.cos(age*0.55F-1.05F)*0.06F-limbDistance*0.0F-scream*0.1F+focus*0.04F-s2*0.03F;
        this.tail2.yRot = Mth.sin(age*0.22F-1.10F)*0.073F*(1.0F-limbDistance*0.6F)+w3*0.267F-s3*0.267F+s1*Mth.sin(age*0.9F-1.00F)*0.08F;
        this.tail2.xRot = -0.04F+Mth.sin(age*0.17F-1.20F)*0.06F*(1.0F-limbDistance*0.5F)+Mth.cos(age*0.55F-1.50F)*0.06F-limbDistance*0.0F-scream*0.1F+focus*0.04F-s2*0.03F;
        this.tail3.yRot = Mth.sin(age*0.22F-1.65F)*0.081F*(1.0F-limbDistance*0.6F)+w3*0.239F-s3*0.306F+s1*Mth.sin(age*0.9F-1.50F)*0.08F;
        this.tail3.xRot = -0.04F+Mth.sin(age*0.17F-1.80F)*0.06F*(1.0F-limbDistance*0.5F)+Mth.cos(age*0.55F-1.95F)*0.06F-limbDistance*0.0F-scream*0.1F+focus*0.04F-s2*0.03F;
        this.tail4.yRot = Mth.sin(age*0.22F-2.20F)*0.089F*(1.0F-limbDistance*0.6F)+w3*0.211F-s3*0.344F+s1*Mth.sin(age*0.9F-2.00F)*0.08F;
        this.tail4.xRot = -0.04F+Mth.sin(age*0.17F-2.40F)*0.06F*(1.0F-limbDistance*0.5F)+Mth.cos(age*0.55F-2.40F)*0.06F-limbDistance*0.0F-scream*0.1F+focus*0.04F-s2*0.03F;
        this.tail5.yRot = Mth.sin(age*0.22F-2.75F)*0.097F*(1.0F-limbDistance*0.6F)+w3*0.183F-s3*0.383F+s1*Mth.sin(age*0.9F-2.50F)*0.08F;
        this.tail5.xRot = -0.04F+Mth.sin(age*0.17F-3.00F)*0.06F*(1.0F-limbDistance*0.5F)+Mth.cos(age*0.55F-2.85F)*0.06F-limbDistance*0.0F-scream*0.1F+focus*0.04F-s2*0.03F;
        this.tail6.yRot = Mth.sin(age*0.22F-3.30F)*0.104F*(1.0F-limbDistance*0.6F)+w3*0.156F-s3*0.422F+s1*Mth.sin(age*0.9F-3.00F)*0.08F;
        this.tail6.xRot = -0.04F+Mth.sin(age*0.17F-3.60F)*0.06F*(1.0F-limbDistance*0.5F)+Mth.cos(age*0.55F-3.30F)*0.06F-limbDistance*0.0F-scream*0.1F+focus*0.04F-s2*0.03F;
        this.tail7.yRot = Mth.sin(age*0.22F-3.85F)*0.112F*(1.0F-limbDistance*0.6F)+w3*0.128F-s3*0.461F+s1*Mth.sin(age*0.9F-3.50F)*0.08F;
        this.tail7.xRot = -0.04F+Mth.sin(age*0.17F-4.20F)*0.06F*(1.0F-limbDistance*0.5F)+Mth.cos(age*0.55F-3.75F)*0.06F-limbDistance*0.0F-scream*0.1F+focus*0.04F-s2*0.03F;
        this.tail8.yRot = Mth.sin(age*0.22F-4.40F)*0.120F*(1.0F-limbDistance*0.6F)+w3*0.100F-s3*0.500F+s1*Mth.sin(age*0.9F-4.00F)*0.08F;
        this.tail8.xRot = -0.04F+Mth.sin(age*0.17F-4.80F)*0.06F*(1.0F-limbDistance*0.5F)+Mth.cos(age*0.55F-4.20F)*0.06F-limbDistance*0.0F-scream*0.1F+focus*0.04F-s2*0.03F;
        this.tailFin.zRot = Mth.sin(age*0.22F-5.0F)*0.25F;
        { // gut0: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] gut0Segs = {this.gut02, this.gut03, this.gut04, this.gut05, this.gut06, this.gut07};
            float tw = twitch(age, 0.00F) * 0.50F;
            for (int i = 0; i < gut0Segs.length; i++) {
                float f = (i + 1) / (float) gut0Segs.length;
                float wave = Mth.sin(age * 0.158F - i * 0.55F + 0.00F);
                float live = (0.15F + (0.25F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 1.20F * f) * 0.667F;
                gut0Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                gut0Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.110F - i * 0.55F + 0.00F);
            }
            this.gut01.xRot = -0.07F + Mth.sin(age * 0.079F + 0.00F) * 0.1F + tw * 0.05F;
            this.gut01.zRot = 0.36F + Mth.cos(age * 0.063F + 0.00F) * 0.08F;
        }
        { // gut1: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] gut1Segs = {this.gut12, this.gut13, this.gut14, this.gut15, this.gut16, this.gut17};
            float tw = twitch(age, 1.30F) * 0.50F;
            for (int i = 0; i < gut1Segs.length; i++) {
                float f = (i + 1) / (float) gut1Segs.length;
                float wave = Mth.sin(age * 0.158F - i * 0.55F + 1.30F);
                float live = (0.15F + (0.25F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 1.20F * f) * 0.667F;
                gut1Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                gut1Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.110F - i * 0.55F + 1.30F);
            }
            this.gut11.xRot = -0.07F + Mth.sin(age * 0.079F + 1.30F) * 0.1F + tw * 0.05F;
            this.gut11.zRot = -0.36F + Mth.cos(age * 0.063F + 1.30F) * 0.08F;
        }
        { // gut2: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] gut2Segs = {this.gut22, this.gut23, this.gut24, this.gut25, this.gut26, this.gut27};
            float tw = twitch(age, 2.60F) * 0.50F;
            for (int i = 0; i < gut2Segs.length; i++) {
                float f = (i + 1) / (float) gut2Segs.length;
                float wave = Mth.sin(age * 0.158F - i * 0.55F + 2.60F);
                float live = (0.15F + (0.25F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 1.20F * f) * 0.667F;
                gut2Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                gut2Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.110F - i * 0.55F + 2.60F);
            }
            this.gut21.xRot = 0.16F + Mth.sin(age * 0.079F + 2.60F) * 0.1F + tw * 0.05F;
            this.gut21.zRot = 0.15F + Mth.cos(age * 0.063F + 2.60F) * 0.08F;
        }
        { // gut3: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] gut3Segs = {this.gut32, this.gut33, this.gut34, this.gut35, this.gut36, this.gut37};
            float tw = twitch(age, 3.90F) * 0.50F;
            for (int i = 0; i < gut3Segs.length; i++) {
                float f = (i + 1) / (float) gut3Segs.length;
                float wave = Mth.sin(age * 0.158F - i * 0.55F + 3.90F);
                float live = (0.15F + (0.25F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 1.20F * f) * 0.667F;
                gut3Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                gut3Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.110F - i * 0.55F + 3.90F);
            }
            this.gut31.xRot = 0.23F + Mth.sin(age * 0.079F + 3.90F) * 0.1F + tw * 0.05F;
            this.gut31.zRot = -0.22F + Mth.cos(age * 0.063F + 3.90F) * 0.08F;
        }
        { // gut4: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] gut4Segs = {this.gut42, this.gut43, this.gut44, this.gut45, this.gut46, this.gut47};
            float tw = twitch(age, 5.20F) * 0.50F;
            for (int i = 0; i < gut4Segs.length; i++) {
                float f = (i + 1) / (float) gut4Segs.length;
                float wave = Mth.sin(age * 0.158F - i * 0.55F + 5.20F);
                float live = (0.15F + (0.25F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 1.20F * f) * 0.667F;
                gut4Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                gut4Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.110F - i * 0.55F + 5.20F);
            }
            this.gut41.xRot = 0.04F + Mth.sin(age * 0.079F + 5.20F) * 0.1F + tw * 0.05F;
            this.gut41.zRot = -0.00F + Mth.cos(age * 0.063F + 5.20F) * 0.08F;
        }
        { // back_t0: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] backT0Segs = {this.backT02, this.backT03, this.backT04, this.backT05};
            float tw = twitch(age, 0.00F) * 0.50F;
            for (int i = 0; i < backT0Segs.length; i++) {
                float f = (i + 1) / (float) backT0Segs.length;
                float wave = Mth.sin(age * 0.135F - i * 0.55F + 0.00F);
                float live = (-0.30F + (0.40F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.25F * f) * 1.000F;
                backT0Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                backT0Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.095F - i * 0.55F + 0.00F);
            }
            this.backT01.xRot = 0.24F + Mth.sin(age * 0.068F + 0.00F) * 0.1F + tw * 0.05F;
            this.backT01.zRot = 2.53F + Mth.cos(age * 0.054F + 0.00F) * 0.08F;
        }
        { // back_t1: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] backT1Segs = {this.backT12, this.backT13, this.backT14, this.backT15};
            float tw = twitch(age, 1.20F) * 0.50F;
            for (int i = 0; i < backT1Segs.length; i++) {
                float f = (i + 1) / (float) backT1Segs.length;
                float wave = Mth.sin(age * 0.135F - i * 0.55F + 1.20F);
                float live = (-0.30F + (0.40F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.25F * f) * 1.000F;
                backT1Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                backT1Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.095F - i * 0.55F + 1.20F);
            }
            this.backT11.xRot = 0.32F + Mth.sin(age * 0.068F + 1.20F) * 0.1F + tw * 0.05F;
            this.backT11.zRot = -2.53F + Mth.cos(age * 0.054F + 1.20F) * 0.08F;
        }
        { // back_t2: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] backT2Segs = {this.backT22, this.backT23, this.backT24, this.backT25};
            float tw = twitch(age, 2.40F) * 0.50F;
            for (int i = 0; i < backT2Segs.length; i++) {
                float f = (i + 1) / (float) backT2Segs.length;
                float wave = Mth.sin(age * 0.135F - i * 0.55F + 2.40F);
                float live = (-0.30F + (0.40F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.25F * f) * 1.000F;
                backT2Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                backT2Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.095F - i * 0.55F + 2.40F);
            }
            this.backT21.xRot = 0.73F + Mth.sin(age * 0.068F + 2.40F) * 0.1F + tw * 0.05F;
            this.backT21.zRot = -3.14F + Mth.cos(age * 0.054F + 2.40F) * 0.08F;
        }
        { // tongue0: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] tongue0Segs = {this.tongue02, this.tongue03, this.tongue04, this.tongue05, this.tongue06};
            float tw = twitch(age, 0.00F) * 0.50F;
            for (int i = 0; i < tongue0Segs.length; i++) {
                float f = (i + 1) / (float) tongue0Segs.length;
                float wave = Mth.sin(age * 0.135F - i * 0.55F + 0.00F);
                float live = (0.20F + (0.45F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.25F * f) * 0.800F;
                tongue0Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                tongue0Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.095F - i * 0.55F + 0.00F);
            }
            this.tongue01.xRot = -1.26F + Mth.sin(age * 0.068F + 0.00F) * 0.1F + tw * 0.05F;
            this.tongue01.zRot = 0.67F + Mth.cos(age * 0.054F + 0.00F) * 0.08F;
        }
        { // tongue1: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] tongue1Segs = {this.tongue12, this.tongue13, this.tongue14, this.tongue15, this.tongue16};
            float tw = twitch(age, 1.90F) * 0.50F;
            for (int i = 0; i < tongue1Segs.length; i++) {
                float f = (i + 1) / (float) tongue1Segs.length;
                float wave = Mth.sin(age * 0.135F - i * 0.55F + 1.90F);
                float live = (0.20F + (0.45F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.25F * f) * 0.800F;
                tongue1Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                tongue1Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.095F - i * 0.55F + 1.90F);
            }
            this.tongue11.xRot = -1.26F + Mth.sin(age * 0.068F + 1.90F) * 0.1F + tw * 0.05F;
            this.tongue11.zRot = -0.67F + Mth.cos(age * 0.054F + 1.90F) * 0.08F;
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
