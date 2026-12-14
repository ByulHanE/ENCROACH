package com.example.encroach.client.model;

import com.example.encroach.entity.infected.MimicAxolotlEntity;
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
 * 의태 아홀로틀 모델 (텍스처 64x64).
 * Blockbench 에서 "Java Entity (Mojang mappings)"로 내보낸 코드의 createBodyLayer() 로
 * 교체할 수 있습니다. 부위 이름을 똑같이 맞추면 아래 애니메이션(setupAnim)도 그대로 작동합니다.
 */
public class MimicAxolotlModel extends EntityModel<MimicAxolotlEntity> {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart tongueh;
    private final ModelPart tongue0;
    private final ModelPart tongue1;
    private final ModelPart tongue2;
    private final ModelPart tongue3;
    private final ModelPart tongue4;
    private final ModelPart tongue5;
    private final ModelPart tongueT;
    private final ModelPart gillhl0;
    private final ModelPart gilll00;
    private final ModelPart gilll01;
    private final ModelPart gilll02;
    private final ModelPart gillhl1;
    private final ModelPart gilll10;
    private final ModelPart gilll11;
    private final ModelPart gilll12;
    private final ModelPart gillhl2;
    private final ModelPart gilll20;
    private final ModelPart gilll21;
    private final ModelPart gilll22;
    private final ModelPart gillhr0;
    private final ModelPart gillr00;
    private final ModelPart gillr01;
    private final ModelPart gillr02;
    private final ModelPart gillhr1;
    private final ModelPart gillr10;
    private final ModelPart gillr11;
    private final ModelPart gillr12;
    private final ModelPart gillhr2;
    private final ModelPart gillr20;
    private final ModelPart gillr21;
    private final ModelPart gillr22;
    private final ModelPart tail0;
    private final ModelPart tail1;
    private final ModelPart tail2;
    private final ModelPart tail3;
    private final ModelPart legfl0;
    private final ModelPart legfl1;
    private final ModelPart legfr0;
    private final ModelPart legfr1;
    private final ModelPart legbl0;
    private final ModelPart legbl1;
    private final ModelPart legbr0;
    private final ModelPart legbr1;

    public MimicAxolotlModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.tongueh = this.head.getChild("tongueh");
        this.tongue0 = this.tongueh.getChild("tongue0");
        this.tongue1 = this.tongue0.getChild("tongue1");
        this.tongue2 = this.tongue1.getChild("tongue2");
        this.tongue3 = this.tongue2.getChild("tongue3");
        this.tongue4 = this.tongue3.getChild("tongue4");
        this.tongue5 = this.tongue4.getChild("tongue5");
        this.tongueT = this.tongue5.getChild("tongue_t");
        this.gillhl0 = this.head.getChild("gillhl0");
        this.gilll00 = this.gillhl0.getChild("gilll0_0");
        this.gilll01 = this.gilll00.getChild("gilll0_1");
        this.gilll02 = this.gilll01.getChild("gilll0_2");
        this.gillhl1 = this.head.getChild("gillhl1");
        this.gilll10 = this.gillhl1.getChild("gilll1_0");
        this.gilll11 = this.gilll10.getChild("gilll1_1");
        this.gilll12 = this.gilll11.getChild("gilll1_2");
        this.gillhl2 = this.head.getChild("gillhl2");
        this.gilll20 = this.gillhl2.getChild("gilll2_0");
        this.gilll21 = this.gilll20.getChild("gilll2_1");
        this.gilll22 = this.gilll21.getChild("gilll2_2");
        this.gillhr0 = this.head.getChild("gillhr0");
        this.gillr00 = this.gillhr0.getChild("gillr0_0");
        this.gillr01 = this.gillr00.getChild("gillr0_1");
        this.gillr02 = this.gillr01.getChild("gillr0_2");
        this.gillhr1 = this.head.getChild("gillhr1");
        this.gillr10 = this.gillhr1.getChild("gillr1_0");
        this.gillr11 = this.gillr10.getChild("gillr1_1");
        this.gillr12 = this.gillr11.getChild("gillr1_2");
        this.gillhr2 = this.head.getChild("gillhr2");
        this.gillr20 = this.gillhr2.getChild("gillr2_0");
        this.gillr21 = this.gillr20.getChild("gillr2_1");
        this.gillr22 = this.gillr21.getChild("gillr2_2");
        this.tail0 = this.body.getChild("tail0");
        this.tail1 = this.tail0.getChild("tail1");
        this.tail2 = this.tail1.getChild("tail2");
        this.tail3 = this.tail2.getChild("tail3");
        this.legfl0 = this.body.getChild("legfl_0");
        this.legfl1 = this.legfl0.getChild("legfl_1");
        this.legfr0 = this.body.getChild("legfr_0");
        this.legfr1 = this.legfr0.getChild("legfr_1");
        this.legbl0 = this.body.getChild("legbl_0");
        this.legbl1 = this.legbl0.getChild("legbl_1");
        this.legbr0 = this.body.getChild("legbr_0");
        this.legbr1 = this.legbr0.getChild("legbr_1");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition r = modelData.getRoot();
        PartDefinition bodyData = r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(28, 0).addBox(-3.0F, -2.5F, -4.0F, 6.0F, 4.0F, 8.0F).texOffs(0, 0).addBox(-2.0F, -2.5F, -5.0F, 4.0F, 4.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, 21.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition headData = bodyData.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 14).addBox(-4.0F, -2.0F, -6.0F, 8.0F, 3.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, -0.5F, -5.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition jawData = headData.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 23).addBox(-3.5F, 0.0F, -6.0F, 7.0F, 1.0F, 6.0F).texOffs(42, 23).addBox(-3.0F, -0.5F, -5.0F, 6.0F, 1.0F, 4.0F).texOffs(24, 39).addBox(-3.0F, -1.0F, -5.5F, 1.0F, 1.0F, 1.0F).texOffs(28, 39).addBox(-1.5F, -1.0F, -5.5F, 1.0F, 1.0F, 1.0F).texOffs(32, 39).addBox(0.0F, -1.0F, -5.5F, 1.0F, 1.0F, 1.0F).texOffs(36, 39).addBox(1.5F, -1.0F, -5.5F, 1.0F, 1.0F, 1.0F).texOffs(40, 39).addBox(3.0F, -1.0F, -5.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tonguehData = headData.addOrReplaceChild("tongueh", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.5F, -1.0F, -1.57F, 0.00F, 0.00F));
        PartDefinition tongue0Data = tonguehData.addOrReplaceChild("tongue0", CubeListBuilder.create().texOffs(32, 30).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tongue1Data = tongue0Data.addOrReplaceChild("tongue1", CubeListBuilder.create().texOffs(36, 30).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tongue2Data = tongue1Data.addOrReplaceChild("tongue2", CubeListBuilder.create().texOffs(40, 30).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tongue3Data = tongue2Data.addOrReplaceChild("tongue3", CubeListBuilder.create().texOffs(44, 30).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tongue4Data = tongue3Data.addOrReplaceChild("tongue4", CubeListBuilder.create().texOffs(48, 30).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tongue5Data = tongue4Data.addOrReplaceChild("tongue5", CubeListBuilder.create().texOffs(52, 30).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tongueTData = tongue5Data.addOrReplaceChild("tongue_t", CubeListBuilder.create().texOffs(56, 30).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F).texOffs(44, 39).addBox(-0.5F, 1.0F, -1.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition gillhl0Data = headData.addOrReplaceChild("gillhl0", CubeListBuilder.create(),
                PartPose.offsetAndRotation(4.0F, -1.5F, -1.0F, 2.40F, 0.00F, 0.25F));
        PartDefinition gilll00Data = gillhl0Data.addOrReplaceChild("gilll0_0", CubeListBuilder.create().texOffs(0, 35).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition gilll01Data = gilll00Data.addOrReplaceChild("gilll0_1", CubeListBuilder.create().texOffs(4, 35).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition gilll02Data = gilll01Data.addOrReplaceChild("gilll0_2", CubeListBuilder.create().texOffs(8, 35).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition gillhl1Data = headData.addOrReplaceChild("gillhl1", CubeListBuilder.create(),
                PartPose.offsetAndRotation(4.0F, -0.3F, -1.0F, 2.40F, 0.00F, 0.70F));
        PartDefinition gilll10Data = gillhl1Data.addOrReplaceChild("gilll1_0", CubeListBuilder.create().texOffs(12, 35).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition gilll11Data = gilll10Data.addOrReplaceChild("gilll1_1", CubeListBuilder.create().texOffs(16, 35).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition gilll12Data = gilll11Data.addOrReplaceChild("gilll1_2", CubeListBuilder.create().texOffs(20, 35).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition gillhl2Data = headData.addOrReplaceChild("gillhl2", CubeListBuilder.create(),
                PartPose.offsetAndRotation(4.0F, 0.9F, -1.0F, 2.40F, 0.00F, 1.15F));
        PartDefinition gilll20Data = gillhl2Data.addOrReplaceChild("gilll2_0", CubeListBuilder.create().texOffs(24, 35).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition gilll21Data = gilll20Data.addOrReplaceChild("gilll2_1", CubeListBuilder.create().texOffs(28, 35).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition gilll22Data = gilll21Data.addOrReplaceChild("gilll2_2", CubeListBuilder.create().texOffs(32, 35).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition gillhr0Data = headData.addOrReplaceChild("gillhr0", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-4.0F, -1.5F, -1.0F, 2.40F, 0.00F, -0.25F));
        PartDefinition gillr00Data = gillhr0Data.addOrReplaceChild("gillr0_0", CubeListBuilder.create().texOffs(36, 35).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition gillr01Data = gillr00Data.addOrReplaceChild("gillr0_1", CubeListBuilder.create().texOffs(40, 35).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition gillr02Data = gillr01Data.addOrReplaceChild("gillr0_2", CubeListBuilder.create().texOffs(44, 35).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition gillhr1Data = headData.addOrReplaceChild("gillhr1", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-4.0F, -0.3F, -1.0F, 2.40F, 0.00F, -0.70F));
        PartDefinition gillr10Data = gillhr1Data.addOrReplaceChild("gillr1_0", CubeListBuilder.create().texOffs(48, 35).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition gillr11Data = gillr10Data.addOrReplaceChild("gillr1_1", CubeListBuilder.create().texOffs(52, 35).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition gillr12Data = gillr11Data.addOrReplaceChild("gillr1_2", CubeListBuilder.create().texOffs(56, 35).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition gillhr2Data = headData.addOrReplaceChild("gillhr2", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-4.0F, 0.9F, -1.0F, 2.40F, 0.00F, -1.15F));
        PartDefinition gillr20Data = gillhr2Data.addOrReplaceChild("gillr2_0", CubeListBuilder.create().texOffs(60, 35).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition gillr21Data = gillr20Data.addOrReplaceChild("gillr2_1", CubeListBuilder.create().texOffs(0, 39).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition gillr22Data = gillr21Data.addOrReplaceChild("gillr2_2", CubeListBuilder.create().texOffs(4, 39).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail0Data = bodyData.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(26, 23).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 4.0F, 2.0F).texOffs(28, 14).addBox(0.0F, -0.5F, -2.5F, 0.0F, 4.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, -0.5F, 5.0F, -1.57F, 0.00F, 0.00F));
        PartDefinition tail1Data = tail0Data.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(34, 23).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 4.0F, 2.0F).texOffs(38, 14).addBox(0.0F, -0.5F, -2.5F, 0.0F, 4.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail2Data = tail1Data.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(0, 30).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F).texOffs(48, 14).addBox(0.0F, -0.5F, -2.0F, 0.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail3Data = tail2Data.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(4, 30).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F).texOffs(56, 14).addBox(0.0F, -0.5F, -2.0F, 0.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition legfl0Data = bodyData.addOrReplaceChild("legfl_0", CubeListBuilder.create().texOffs(8, 39).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(3.0F, 1.5F, -3.0F, 0.00F, 0.00F, -0.90F));
        PartDefinition legfl1Data = legfl0Data.addOrReplaceChild("legfl_1", CubeListBuilder.create().texOffs(8, 30).addBox(-0.5F, -0.5F, -1.0F, 1.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition legfr0Data = bodyData.addOrReplaceChild("legfr_0", CubeListBuilder.create().texOffs(12, 39).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-3.0F, 1.5F, -3.0F, 0.00F, 0.00F, 0.90F));
        PartDefinition legfr1Data = legfr0Data.addOrReplaceChild("legfr_1", CubeListBuilder.create().texOffs(14, 30).addBox(-0.5F, -0.5F, -1.0F, 1.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition legbl0Data = bodyData.addOrReplaceChild("legbl_0", CubeListBuilder.create().texOffs(16, 39).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(3.0F, 1.5F, 3.5F, 0.00F, 0.00F, -0.90F));
        PartDefinition legbl1Data = legbl0Data.addOrReplaceChild("legbl_1", CubeListBuilder.create().texOffs(20, 30).addBox(-0.5F, -0.5F, -1.0F, 1.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition legbr0Data = bodyData.addOrReplaceChild("legbr_0", CubeListBuilder.create().texOffs(20, 39).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-3.0F, 1.5F, 3.5F, 0.00F, 0.00F, 0.90F));
        PartDefinition legbr1Data = legbr0Data.addOrReplaceChild("legbr_1", CubeListBuilder.create().texOffs(26, 30).addBox(-0.5F, -0.5F, -1.0F, 1.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        return LayerDefinition.create(modelData, 64, 64);
    }

    @Override
    public void setupAnim(MimicAxolotlEntity entity, float limbAngle, float limbDistance,
                          float age, float headYaw, float headPitch) {
        float attack = entity.getAggroAnim(age - entity.tickCount); // 0~1, 부드럽게 올라가고 내려감
        float strike = attack;
        float hurt = entity.hurtTime > 0 ? entity.hurtTime / 10.0F : 0.0F;
        float death = Math.min(1.0F, entity.deathTime / 20.0F);
        float swing = this.attackTime;
        float swim = entity.getSwimAnim(age - entity.tickCount);
        float land = entity.getLandAnim(age - entity.tickCount);
        float dead = entity.getDeadAnim(age - entity.tickCount);
        float gt = entity.getFxT(0, age - entity.tickCount);
        float tt = entity.getFxT(1, age - entity.tickCount);
        float bt = entity.getFxT(2, age - entity.tickCount);
        float GW = Curve.ease(gt, 0F,0F, 4F,1F, 6F,0F);
        float GS = Curve.ease(gt, 4F,0F, 6F,1F, 10F,0F);
        float TO = Curve.ease(tt, 0F,0F, 4F,1F, 6F,1F, 9F,0F);
        float TL = Curve.ease(tt, 3F,0F, 6F,1F, 8F,1F, 16F,0F);
        float BI = Curve.ease(bt, 0F,0F, 3F,1F, 5F,0F);
        float MO = Math.min(1.3F, TO*1.3F+BI*1.0F+GS*0.4F+attack*0.15F+death*0.6F);
        float WK = Mth.sin(limbAngle*0.9F)*Math.min(1.0F, limbDistance)*(1.0F-swim);
        this.body.zRot = dead*3.0F+death*3.0F+land*0.0F;
        this.body.y = 21.0F-dead*3.0F;
        this.body.yRot = Mth.sin(age*0.45F)*0.05F*swim+Mth.sin(age*2.6F)*hurt*0.15F;
        this.body.xRot = headPitch*0.0175F*0.3F*swim-GW*0.1F+GS*0.15F;
        this.head.xRot = -MO*0.35F+Mth.sin(age*0.07F)*0.03F-GW*0.15F+GS*0.2F;
        this.head.yRot = Mth.sin(age*0.45F+1.0F)*0.08F*swim;
        this.jaw.xRot = MO*0.9F+Math.abs(Mth.sin(age*0.2F))*0.04F;
        this.tongue0.xRot = Mth.sin(tt*0.9F-0.0F)*0.12F*TL;
        this.tongue1.xRot = Mth.sin(tt*0.9F-0.6F)*0.12F*TL;
        this.tongue2.xRot = Mth.sin(tt*0.9F-1.2F)*0.12F*TL;
        this.tongue3.xRot = Mth.sin(tt*0.9F-1.8F)*0.12F*TL;
        this.tongue4.xRot = Mth.sin(tt*0.9F-2.4F)*0.12F*TL;
        this.tongue5.xRot = Mth.sin(tt*0.9F-3.0F)*0.12F*TL;
        this.tongueh.yScale = Math.max(0.02F, TL*5.0F);
        this.tongueh.xRot = -1.5708F+MO*0.35F;
        this.gillhl0.xRot = 2.4F-GW*0.5F+GS*1.4F-dead*0.9F+Mth.sin(age*0.1F)*0.05F;
        this.gillhl0.zRot = 1F*(0.25F+dead*0.4F-GS*0.2F);
        this.gillhl0.yScale = 1.0F+GS*0.8F+GW*0.2F;
        this.gilll00.xRot = Mth.sin(age*0.2F-0.0F+0F)*0.2F*(1.0F-dead)+GS*0.25F-GW*0.2F;
        this.gilll01.xRot = Mth.sin(age*0.2F-0.7F+0F)*0.2F*(1.0F-dead)+GS*0.25F-GW*0.2F;
        this.gilll02.xRot = Mth.sin(age*0.2F-1.4F+0F)*0.2F*(1.0F-dead)+GS*0.25F-GW*0.2F;
        this.gillhl1.xRot = 2.4F-GW*0.5F+GS*1.4F-dead*0.9F+Mth.sin(age*0.1F)*0.05F;
        this.gillhl1.zRot = 1F*(0.70F+dead*0.4F-GS*0.2F);
        this.gillhl1.yScale = 1.0F+GS*0.8F+GW*0.2F;
        this.gilll10.xRot = Mth.sin(age*0.2F-0.0F+1F)*0.2F*(1.0F-dead)+GS*0.25F-GW*0.2F;
        this.gilll11.xRot = Mth.sin(age*0.2F-0.7F+1F)*0.2F*(1.0F-dead)+GS*0.25F-GW*0.2F;
        this.gilll12.xRot = Mth.sin(age*0.2F-1.4F+1F)*0.2F*(1.0F-dead)+GS*0.25F-GW*0.2F;
        this.gillhl2.xRot = 2.4F-GW*0.5F+GS*1.4F-dead*0.9F+Mth.sin(age*0.1F)*0.05F;
        this.gillhl2.zRot = 1F*(1.15F+dead*0.4F-GS*0.2F);
        this.gillhl2.yScale = 1.0F+GS*0.8F+GW*0.2F;
        this.gilll20.xRot = Mth.sin(age*0.2F-0.0F+2F)*0.2F*(1.0F-dead)+GS*0.25F-GW*0.2F;
        this.gilll21.xRot = Mth.sin(age*0.2F-0.7F+2F)*0.2F*(1.0F-dead)+GS*0.25F-GW*0.2F;
        this.gilll22.xRot = Mth.sin(age*0.2F-1.4F+2F)*0.2F*(1.0F-dead)+GS*0.25F-GW*0.2F;
        this.gillhr0.xRot = 2.4F-GW*0.5F+GS*1.4F-dead*0.9F+Mth.sin(age*0.1F)*0.05F;
        this.gillhr0.zRot = -1F*(0.25F+dead*0.4F-GS*0.2F);
        this.gillhr0.yScale = 1.0F+GS*0.8F+GW*0.2F;
        this.gillr00.xRot = Mth.sin(age*0.2F-0.0F+0F)*0.2F*(1.0F-dead)+GS*0.25F-GW*0.2F;
        this.gillr01.xRot = Mth.sin(age*0.2F-0.7F+0F)*0.2F*(1.0F-dead)+GS*0.25F-GW*0.2F;
        this.gillr02.xRot = Mth.sin(age*0.2F-1.4F+0F)*0.2F*(1.0F-dead)+GS*0.25F-GW*0.2F;
        this.gillhr1.xRot = 2.4F-GW*0.5F+GS*1.4F-dead*0.9F+Mth.sin(age*0.1F)*0.05F;
        this.gillhr1.zRot = -1F*(0.70F+dead*0.4F-GS*0.2F);
        this.gillhr1.yScale = 1.0F+GS*0.8F+GW*0.2F;
        this.gillr10.xRot = Mth.sin(age*0.2F-0.0F+1F)*0.2F*(1.0F-dead)+GS*0.25F-GW*0.2F;
        this.gillr11.xRot = Mth.sin(age*0.2F-0.7F+1F)*0.2F*(1.0F-dead)+GS*0.25F-GW*0.2F;
        this.gillr12.xRot = Mth.sin(age*0.2F-1.4F+1F)*0.2F*(1.0F-dead)+GS*0.25F-GW*0.2F;
        this.gillhr2.xRot = 2.4F-GW*0.5F+GS*1.4F-dead*0.9F+Mth.sin(age*0.1F)*0.05F;
        this.gillhr2.zRot = -1F*(1.15F+dead*0.4F-GS*0.2F);
        this.gillhr2.yScale = 1.0F+GS*0.8F+GW*0.2F;
        this.gillr20.xRot = Mth.sin(age*0.2F-0.0F+2F)*0.2F*(1.0F-dead)+GS*0.25F-GW*0.2F;
        this.gillr21.xRot = Mth.sin(age*0.2F-0.7F+2F)*0.2F*(1.0F-dead)+GS*0.25F-GW*0.2F;
        this.gillr22.xRot = Mth.sin(age*0.2F-1.4F+2F)*0.2F*(1.0F-dead)+GS*0.25F-GW*0.2F;
        this.legfl0.yRot = Mth.sin(limbAngle*0.9F+0F)*0.6F*Math.min(1.0F, limbDistance)*(1.0F-swim)+1F*swim*0.9F;
        this.legfl0.zRot = 1F*(-0.9F+dead*0.5F);
        this.legfl1.zRot = 1F*(0.5F+Mth.sin(age*0.3F)*0.1F*dead);
        this.legfr0.yRot = Mth.sin(limbAngle*0.9F+3.14F)*0.6F*Math.min(1.0F, limbDistance)*(1.0F-swim)+-1F*swim*0.9F;
        this.legfr0.zRot = -1F*(-0.9F+dead*0.5F);
        this.legfr1.zRot = -1F*(0.5F+Mth.sin(age*0.3F)*0.1F*dead);
        this.legbl0.yRot = Mth.sin(limbAngle*0.9F+3.14F)*0.6F*Math.min(1.0F, limbDistance)*(1.0F-swim)+1F*swim*0.9F;
        this.legbl0.zRot = 1F*(-0.9F+dead*0.5F);
        this.legbl1.zRot = 1F*(0.5F+Mth.sin(age*0.3F)*0.1F*dead);
        this.legbr0.yRot = Mth.sin(limbAngle*0.9F+0F)*0.6F*Math.min(1.0F, limbDistance)*(1.0F-swim)+-1F*swim*0.9F;
        this.legbr0.zRot = -1F*(-0.9F+dead*0.5F);
        this.legbr1.zRot = -1F*(0.5F+Mth.sin(age*0.3F)*0.1F*dead);
        this.tail0.zRot = Mth.sin(age*0.45F-0.0F)*0.10F*(0.3F+swim)+Mth.sin(limbAngle*0.9F-0F)*0.1F*Math.min(1.0F, limbDistance);
        this.tail1.zRot = Mth.sin(age*0.45F-0.8F)*0.18F*(0.3F+swim)+Mth.sin(limbAngle*0.9F-1F)*0.1F*Math.min(1.0F, limbDistance);
        this.tail2.zRot = Mth.sin(age*0.45F-1.6F)*0.26F*(0.3F+swim)+Mth.sin(limbAngle*0.9F-2F)*0.1F*Math.min(1.0F, limbDistance);
        this.tail3.zRot = Mth.sin(age*0.45F-2.4F)*0.34F*(0.3F+swim)+Mth.sin(limbAngle*0.9F-3F)*0.1F*Math.min(1.0F, limbDistance);
    }

    @Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        this.root.render(matrices, vertices, light, overlay, color);
    }
}
