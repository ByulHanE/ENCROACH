package com.example.encroach.client.model;

import com.example.encroach.entity.infected.CorpseEntity;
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
 * 시체 고치 모델 (텍스처 64x64).
 * Blockbench 에서 "Java Entity (Mojang mappings)"로 내보낸 코드의 createBodyLayer() 로
 * 교체할 수 있습니다. 부위 이름을 똑같이 맞추면 아래 애니메이션(setupAnim)도 그대로 작동합니다.
 */
public class CorpseCocoonModel extends EntityModel<CorpseEntity> {
    private final ModelPart root;
    private final ModelPart base;
    private final ModelPart hinge0;
    private final ModelPart shell0;
    private final ModelPart hinge1;
    private final ModelPart shell1;
    private final ModelPart hinge2;
    private final ModelPart shell2;
    private final ModelPart hinge3;
    private final ModelPart shell3;
    private final ModelPart hinge4;
    private final ModelPart shell4;
    private final ModelPart hinge5;
    private final ModelPart shell5;
    private final ModelPart vine01;
    private final ModelPart vine02;
    private final ModelPart vine03;
    private final ModelPart vine04;
    private final ModelPart vine05;
    private final ModelPart vine06;
    private final ModelPart vine11;
    private final ModelPart vine12;
    private final ModelPart vine13;
    private final ModelPart vine14;
    private final ModelPart vine15;
    private final ModelPart vine16;
    private final ModelPart vine21;
    private final ModelPart vine22;
    private final ModelPart vine23;
    private final ModelPart vine24;
    private final ModelPart vine25;
    private final ModelPart vine26;
    private final ModelPart vine31;
    private final ModelPart vine32;
    private final ModelPart vine33;
    private final ModelPart vine34;
    private final ModelPart vine35;
    private final ModelPart vine36;
    private final ModelPart vine41;
    private final ModelPart vine42;
    private final ModelPart vine43;
    private final ModelPart vine44;
    private final ModelPart vine45;
    private final ModelPart vine46;
    private final ModelPart vine51;
    private final ModelPart vine52;
    private final ModelPart vine53;
    private final ModelPart vine54;
    private final ModelPart vine55;
    private final ModelPart vine56;
    private final ModelPart vine61;
    private final ModelPart vine62;
    private final ModelPart vine63;
    private final ModelPart vine64;
    private final ModelPart vine65;
    private final ModelPart vine66;
    private final ModelPart vine71;
    private final ModelPart vine72;
    private final ModelPart vine73;
    private final ModelPart vine74;
    private final ModelPart vine75;
    private final ModelPart vine76;

    public CorpseCocoonModel(ModelPart root) {
        this.root = root;
        this.base = root.getChild("base");
        this.hinge0 = this.base.getChild("hinge0");
        this.shell0 = this.hinge0.getChild("shell0");
        this.hinge1 = this.base.getChild("hinge1");
        this.shell1 = this.hinge1.getChild("shell1");
        this.hinge2 = this.base.getChild("hinge2");
        this.shell2 = this.hinge2.getChild("shell2");
        this.hinge3 = this.base.getChild("hinge3");
        this.shell3 = this.hinge3.getChild("shell3");
        this.hinge4 = this.base.getChild("hinge4");
        this.shell4 = this.hinge4.getChild("shell4");
        this.hinge5 = this.base.getChild("hinge5");
        this.shell5 = this.hinge5.getChild("shell5");
        this.vine01 = this.base.getChild("vine01");
        this.vine02 = this.vine01.getChild("vine02");
        this.vine03 = this.vine02.getChild("vine03");
        this.vine04 = this.vine03.getChild("vine04");
        this.vine05 = this.vine04.getChild("vine05");
        this.vine06 = this.vine05.getChild("vine06");
        this.vine11 = this.base.getChild("vine11");
        this.vine12 = this.vine11.getChild("vine12");
        this.vine13 = this.vine12.getChild("vine13");
        this.vine14 = this.vine13.getChild("vine14");
        this.vine15 = this.vine14.getChild("vine15");
        this.vine16 = this.vine15.getChild("vine16");
        this.vine21 = this.base.getChild("vine21");
        this.vine22 = this.vine21.getChild("vine22");
        this.vine23 = this.vine22.getChild("vine23");
        this.vine24 = this.vine23.getChild("vine24");
        this.vine25 = this.vine24.getChild("vine25");
        this.vine26 = this.vine25.getChild("vine26");
        this.vine31 = this.base.getChild("vine31");
        this.vine32 = this.vine31.getChild("vine32");
        this.vine33 = this.vine32.getChild("vine33");
        this.vine34 = this.vine33.getChild("vine34");
        this.vine35 = this.vine34.getChild("vine35");
        this.vine36 = this.vine35.getChild("vine36");
        this.vine41 = this.base.getChild("vine41");
        this.vine42 = this.vine41.getChild("vine42");
        this.vine43 = this.vine42.getChild("vine43");
        this.vine44 = this.vine43.getChild("vine44");
        this.vine45 = this.vine44.getChild("vine45");
        this.vine46 = this.vine45.getChild("vine46");
        this.vine51 = this.base.getChild("vine51");
        this.vine52 = this.vine51.getChild("vine52");
        this.vine53 = this.vine52.getChild("vine53");
        this.vine54 = this.vine53.getChild("vine54");
        this.vine55 = this.vine54.getChild("vine55");
        this.vine56 = this.vine55.getChild("vine56");
        this.vine61 = this.base.getChild("vine61");
        this.vine62 = this.vine61.getChild("vine62");
        this.vine63 = this.vine62.getChild("vine63");
        this.vine64 = this.vine63.getChild("vine64");
        this.vine65 = this.vine64.getChild("vine65");
        this.vine66 = this.vine65.getChild("vine66");
        this.vine71 = this.base.getChild("vine71");
        this.vine72 = this.vine71.getChild("vine72");
        this.vine73 = this.vine72.getChild("vine73");
        this.vine74 = this.vine73.getChild("vine74");
        this.vine75 = this.vine74.getChild("vine75");
        this.vine76 = this.vine75.getChild("vine76");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition r = modelData.getRoot();
        PartDefinition baseData = r.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -0.5F, -7.0F, 14.0F, 0.5F, 14.0F),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition hinge0Data = baseData.addOrReplaceChild("hinge0", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 6.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition shell0Data = hinge0Data.addOrReplaceChild("shell0", CubeListBuilder.create().texOffs(0, 14).addBox(-3.0F, -10.0F, -0.8F, 6.0F, 10.0F, 1.5F).texOffs(40, 42).addBox(-2.0F, -11.0F, -0.5F, 4.0F, 1.0F, 1.0F).texOffs(28, 25).addBox(-0.5F, -9.0F, -1.0F, 1.0F, 8.0F, 0.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition hinge1Data = baseData.addOrReplaceChild("hinge1", CubeListBuilder.create(),
                PartPose.offsetAndRotation(5.2F, 0.0F, 3.0F, 0.00F, 1.05F, 0.00F));
        PartDefinition shell1Data = hinge1Data.addOrReplaceChild("shell1", CubeListBuilder.create().texOffs(14, 14).addBox(-3.0F, -10.0F, -0.8F, 6.0F, 10.0F, 1.5F).texOffs(50, 42).addBox(-2.0F, -11.0F, -0.5F, 4.0F, 1.0F, 1.0F).texOffs(30, 25).addBox(-0.5F, -9.0F, -1.0F, 1.0F, 8.0F, 0.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition hinge2Data = baseData.addOrReplaceChild("hinge2", CubeListBuilder.create(),
                PartPose.offsetAndRotation(5.2F, 0.0F, -3.0F, 0.00F, 2.09F, 0.00F));
        PartDefinition shell2Data = hinge2Data.addOrReplaceChild("shell2", CubeListBuilder.create().texOffs(28, 14).addBox(-3.0F, -10.0F, -0.8F, 6.0F, 10.0F, 1.5F).texOffs(0, 45).addBox(-2.0F, -11.0F, -0.5F, 4.0F, 1.0F, 1.0F).texOffs(32, 25).addBox(-0.5F, -9.0F, -1.0F, 1.0F, 8.0F, 0.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition hinge3Data = baseData.addOrReplaceChild("hinge3", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, -6.0F, 0.00F, 3.14F, 0.00F));
        PartDefinition shell3Data = hinge3Data.addOrReplaceChild("shell3", CubeListBuilder.create().texOffs(42, 14).addBox(-3.0F, -10.0F, -0.8F, 6.0F, 10.0F, 1.5F).texOffs(10, 45).addBox(-2.0F, -11.0F, -0.5F, 4.0F, 1.0F, 1.0F).texOffs(34, 25).addBox(-0.5F, -9.0F, -1.0F, 1.0F, 8.0F, 0.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition hinge4Data = baseData.addOrReplaceChild("hinge4", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-5.2F, 0.0F, -3.0F, 0.00F, 4.19F, 0.00F));
        PartDefinition shell4Data = hinge4Data.addOrReplaceChild("shell4", CubeListBuilder.create().texOffs(0, 25).addBox(-3.0F, -10.0F, -0.8F, 6.0F, 10.0F, 1.5F).texOffs(20, 45).addBox(-2.0F, -11.0F, -0.5F, 4.0F, 1.0F, 1.0F).texOffs(36, 25).addBox(-0.5F, -9.0F, -1.0F, 1.0F, 8.0F, 0.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition hinge5Data = baseData.addOrReplaceChild("hinge5", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-5.2F, 0.0F, 3.0F, 0.00F, 5.24F, 0.00F));
        PartDefinition shell5Data = hinge5Data.addOrReplaceChild("shell5", CubeListBuilder.create().texOffs(14, 25).addBox(-3.0F, -10.0F, -0.8F, 6.0F, 10.0F, 1.5F).texOffs(30, 45).addBox(-2.0F, -11.0F, -0.5F, 4.0F, 1.0F, 1.0F).texOffs(38, 25).addBox(-0.5F, -9.0F, -1.0F, 1.0F, 8.0F, 0.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine01Data = baseData.addOrReplaceChild("vine01", CubeListBuilder.create().texOffs(40, 25).addBox(-0.8F, 0.0F, -0.8F, 1.5F, 2.6F, 1.5F),
                PartPose.offsetAndRotation(1.7F, 0.0F, 4.2F, -0.23F, 0.00F, 3.05F));
        PartDefinition vine02Data = vine01Data.addOrReplaceChild("vine02", CubeListBuilder.create().texOffs(44, 25).addBox(-0.8F, 0.0F, -0.8F, 1.5F, 2.6F, 1.5F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine03Data = vine02Data.addOrReplaceChild("vine03", CubeListBuilder.create().texOffs(40, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine04Data = vine03Data.addOrReplaceChild("vine04", CubeListBuilder.create().texOffs(44, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine05Data = vine04Data.addOrReplaceChild("vine05", CubeListBuilder.create().texOffs(48, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine06Data = vine05Data.addOrReplaceChild("vine06", CubeListBuilder.create().texOffs(52, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine11Data = baseData.addOrReplaceChild("vine11", CubeListBuilder.create().texOffs(48, 25).addBox(-0.8F, 0.0F, -0.8F, 1.5F, 2.6F, 1.5F),
                PartPose.offsetAndRotation(4.2F, 0.0F, 1.7F, -0.09F, 0.00F, 2.91F));
        PartDefinition vine12Data = vine11Data.addOrReplaceChild("vine12", CubeListBuilder.create().texOffs(52, 25).addBox(-0.8F, 0.0F, -0.8F, 1.5F, 2.6F, 1.5F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine13Data = vine12Data.addOrReplaceChild("vine13", CubeListBuilder.create().texOffs(56, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine14Data = vine13Data.addOrReplaceChild("vine14", CubeListBuilder.create().texOffs(60, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine15Data = vine14Data.addOrReplaceChild("vine15", CubeListBuilder.create().texOffs(0, 39).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine16Data = vine15Data.addOrReplaceChild("vine16", CubeListBuilder.create().texOffs(4, 39).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine21Data = baseData.addOrReplaceChild("vine21", CubeListBuilder.create().texOffs(56, 25).addBox(-0.8F, 0.0F, -0.8F, 1.5F, 2.6F, 1.5F),
                PartPose.offsetAndRotation(4.2F, 0.0F, -1.7F, 0.09F, 0.00F, 2.91F));
        PartDefinition vine22Data = vine21Data.addOrReplaceChild("vine22", CubeListBuilder.create().texOffs(60, 25).addBox(-0.8F, 0.0F, -0.8F, 1.5F, 2.6F, 1.5F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine23Data = vine22Data.addOrReplaceChild("vine23", CubeListBuilder.create().texOffs(8, 39).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine24Data = vine23Data.addOrReplaceChild("vine24", CubeListBuilder.create().texOffs(12, 39).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine25Data = vine24Data.addOrReplaceChild("vine25", CubeListBuilder.create().texOffs(16, 39).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine26Data = vine25Data.addOrReplaceChild("vine26", CubeListBuilder.create().texOffs(20, 39).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine31Data = baseData.addOrReplaceChild("vine31", CubeListBuilder.create().texOffs(0, 36).addBox(-0.8F, 0.0F, -0.8F, 1.5F, 2.6F, 1.5F),
                PartPose.offsetAndRotation(1.7F, 0.0F, -4.2F, 0.23F, 0.00F, 3.05F));
        PartDefinition vine32Data = vine31Data.addOrReplaceChild("vine32", CubeListBuilder.create().texOffs(4, 36).addBox(-0.8F, 0.0F, -0.8F, 1.5F, 2.6F, 1.5F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine33Data = vine32Data.addOrReplaceChild("vine33", CubeListBuilder.create().texOffs(24, 39).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine34Data = vine33Data.addOrReplaceChild("vine34", CubeListBuilder.create().texOffs(28, 39).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine35Data = vine34Data.addOrReplaceChild("vine35", CubeListBuilder.create().texOffs(32, 39).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine36Data = vine35Data.addOrReplaceChild("vine36", CubeListBuilder.create().texOffs(36, 39).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine41Data = baseData.addOrReplaceChild("vine41", CubeListBuilder.create().texOffs(8, 36).addBox(-0.8F, 0.0F, -0.8F, 1.5F, 2.6F, 1.5F),
                PartPose.offsetAndRotation(-1.7F, 0.0F, -4.2F, 0.23F, 0.00F, -3.05F));
        PartDefinition vine42Data = vine41Data.addOrReplaceChild("vine42", CubeListBuilder.create().texOffs(12, 36).addBox(-0.8F, 0.0F, -0.8F, 1.5F, 2.6F, 1.5F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine43Data = vine42Data.addOrReplaceChild("vine43", CubeListBuilder.create().texOffs(40, 39).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine44Data = vine43Data.addOrReplaceChild("vine44", CubeListBuilder.create().texOffs(44, 39).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine45Data = vine44Data.addOrReplaceChild("vine45", CubeListBuilder.create().texOffs(48, 39).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine46Data = vine45Data.addOrReplaceChild("vine46", CubeListBuilder.create().texOffs(52, 39).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine51Data = baseData.addOrReplaceChild("vine51", CubeListBuilder.create().texOffs(16, 36).addBox(-0.8F, 0.0F, -0.8F, 1.5F, 2.6F, 1.5F),
                PartPose.offsetAndRotation(-4.2F, 0.0F, -1.7F, 0.09F, 0.00F, -2.91F));
        PartDefinition vine52Data = vine51Data.addOrReplaceChild("vine52", CubeListBuilder.create().texOffs(20, 36).addBox(-0.8F, 0.0F, -0.8F, 1.5F, 2.6F, 1.5F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine53Data = vine52Data.addOrReplaceChild("vine53", CubeListBuilder.create().texOffs(56, 39).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine54Data = vine53Data.addOrReplaceChild("vine54", CubeListBuilder.create().texOffs(60, 39).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine55Data = vine54Data.addOrReplaceChild("vine55", CubeListBuilder.create().texOffs(0, 42).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine56Data = vine55Data.addOrReplaceChild("vine56", CubeListBuilder.create().texOffs(4, 42).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine61Data = baseData.addOrReplaceChild("vine61", CubeListBuilder.create().texOffs(24, 36).addBox(-0.8F, 0.0F, -0.8F, 1.5F, 2.6F, 1.5F),
                PartPose.offsetAndRotation(-4.2F, 0.0F, 1.7F, -0.09F, 0.00F, -2.91F));
        PartDefinition vine62Data = vine61Data.addOrReplaceChild("vine62", CubeListBuilder.create().texOffs(28, 36).addBox(-0.8F, 0.0F, -0.8F, 1.5F, 2.6F, 1.5F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine63Data = vine62Data.addOrReplaceChild("vine63", CubeListBuilder.create().texOffs(8, 42).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine64Data = vine63Data.addOrReplaceChild("vine64", CubeListBuilder.create().texOffs(12, 42).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine65Data = vine64Data.addOrReplaceChild("vine65", CubeListBuilder.create().texOffs(16, 42).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine66Data = vine65Data.addOrReplaceChild("vine66", CubeListBuilder.create().texOffs(20, 42).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine71Data = baseData.addOrReplaceChild("vine71", CubeListBuilder.create().texOffs(32, 36).addBox(-0.8F, 0.0F, -0.8F, 1.5F, 2.6F, 1.5F),
                PartPose.offsetAndRotation(-1.7F, 0.0F, 4.2F, -0.23F, 0.00F, -3.05F));
        PartDefinition vine72Data = vine71Data.addOrReplaceChild("vine72", CubeListBuilder.create().texOffs(36, 36).addBox(-0.8F, 0.0F, -0.8F, 1.5F, 2.6F, 1.5F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine73Data = vine72Data.addOrReplaceChild("vine73", CubeListBuilder.create().texOffs(24, 42).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine74Data = vine73Data.addOrReplaceChild("vine74", CubeListBuilder.create().texOffs(28, 42).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine75Data = vine74Data.addOrReplaceChild("vine75", CubeListBuilder.create().texOffs(32, 42).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition vine76Data = vine75Data.addOrReplaceChild("vine76", CubeListBuilder.create().texOffs(36, 42).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        return LayerDefinition.create(modelData, 64, 64);
    }

    @Override
    public void setupAnim(CorpseEntity entity, float limbAngle, float limbDistance,
                          float age, float headYaw, float headPitch) {
        float attack = entity.getAggroAnim(age - entity.tickCount); // 0~1, 부드럽게 올라가고 내려감
        float strike = attack;
        float hurt = 0.0F;
        float death = 0.0F;
        float swing = this.attackTime;
        float grow = entity.getGrow(age - entity.tickCount);
        float shake = entity.getShake(age - entity.tickCount);
        float burst = entity.getBurst(age - entity.tickCount);
        strike = Math.max(strike, shake);
        this.base.xScale = 0.2F+grow*0.8F;
        this.base.zScale = 0.2F+grow*0.8F;
        this.shell0.xRot = -1.55F+Math.min(1.0F,Math.max(0.0F,(grow-0.3F)/0.7F))*2.1F+Mth.sin(age*1.9F+0F)*0.06F*shake+(Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F)))*0.05F*Math.min(1.0F,Math.max(0.0F,(grow-0.3F)/0.7F))-burst*2.6F;
        this.shell0.yScale = Math.min(1.0F,grow*1.6F)*(1.0F+(Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F)))*0.06F*Math.min(1.0F,Math.max(0.0F,(grow-0.3F)/0.7F)));
        this.shell0.xScale = Math.min(1.0F,grow*1.6F)*(1.0F+(Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F)))*0.1F*Math.min(1.0F,Math.max(0.0F,(grow-0.3F)/0.7F)));
        this.shell1.xRot = -1.55F+Math.min(1.0F,Math.max(0.0F,(grow-0.3F)/0.7F))*2.1F+Mth.sin(age*1.9F+1F)*0.06F*shake+(Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F)))*0.05F*Math.min(1.0F,Math.max(0.0F,(grow-0.3F)/0.7F))-burst*2.6F;
        this.shell1.yScale = Math.min(1.0F,grow*1.6F)*(1.0F+(Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F)))*0.06F*Math.min(1.0F,Math.max(0.0F,(grow-0.3F)/0.7F)));
        this.shell1.xScale = Math.min(1.0F,grow*1.6F)*(1.0F+(Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F)))*0.1F*Math.min(1.0F,Math.max(0.0F,(grow-0.3F)/0.7F)));
        this.shell2.xRot = -1.55F+Math.min(1.0F,Math.max(0.0F,(grow-0.3F)/0.7F))*2.1F+Mth.sin(age*1.9F+2F)*0.06F*shake+(Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F)))*0.05F*Math.min(1.0F,Math.max(0.0F,(grow-0.3F)/0.7F))-burst*2.6F;
        this.shell2.yScale = Math.min(1.0F,grow*1.6F)*(1.0F+(Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F)))*0.06F*Math.min(1.0F,Math.max(0.0F,(grow-0.3F)/0.7F)));
        this.shell2.xScale = Math.min(1.0F,grow*1.6F)*(1.0F+(Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F)))*0.1F*Math.min(1.0F,Math.max(0.0F,(grow-0.3F)/0.7F)));
        this.shell3.xRot = -1.55F+Math.min(1.0F,Math.max(0.0F,(grow-0.3F)/0.7F))*2.1F+Mth.sin(age*1.9F+3F)*0.06F*shake+(Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F)))*0.05F*Math.min(1.0F,Math.max(0.0F,(grow-0.3F)/0.7F))-burst*2.6F;
        this.shell3.yScale = Math.min(1.0F,grow*1.6F)*(1.0F+(Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F)))*0.06F*Math.min(1.0F,Math.max(0.0F,(grow-0.3F)/0.7F)));
        this.shell3.xScale = Math.min(1.0F,grow*1.6F)*(1.0F+(Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F)))*0.1F*Math.min(1.0F,Math.max(0.0F,(grow-0.3F)/0.7F)));
        this.shell4.xRot = -1.55F+Math.min(1.0F,Math.max(0.0F,(grow-0.3F)/0.7F))*2.1F+Mth.sin(age*1.9F+4F)*0.06F*shake+(Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F)))*0.05F*Math.min(1.0F,Math.max(0.0F,(grow-0.3F)/0.7F))-burst*2.6F;
        this.shell4.yScale = Math.min(1.0F,grow*1.6F)*(1.0F+(Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F)))*0.06F*Math.min(1.0F,Math.max(0.0F,(grow-0.3F)/0.7F)));
        this.shell4.xScale = Math.min(1.0F,grow*1.6F)*(1.0F+(Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F)))*0.1F*Math.min(1.0F,Math.max(0.0F,(grow-0.3F)/0.7F)));
        this.shell5.xRot = -1.55F+Math.min(1.0F,Math.max(0.0F,(grow-0.3F)/0.7F))*2.1F+Mth.sin(age*1.9F+5F)*0.06F*shake+(Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F)))*0.05F*Math.min(1.0F,Math.max(0.0F,(grow-0.3F)/0.7F))-burst*2.6F;
        this.shell5.yScale = Math.min(1.0F,grow*1.6F)*(1.0F+(Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F)))*0.06F*Math.min(1.0F,Math.max(0.0F,(grow-0.3F)/0.7F)));
        this.shell5.xScale = Math.min(1.0F,grow*1.6F)*(1.0F+(Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F))*Math.max(0.0F,Mth.sin(age*0.35F)))*0.1F*Math.min(1.0F,Math.max(0.0F,(grow-0.3F)/0.7F)));
        this.vine01.xScale = Math.min(1.0F,Math.max(0.02F,grow*2.0F-0F*0.15F));
        this.vine01.yScale = Math.min(1.0F,Math.max(0.02F,grow*2.0F-0F*0.15F));
        this.vine01.zScale = Math.min(1.0F,Math.max(0.02F,grow*2.0F-0F*0.15F));
        this.vine11.xScale = Math.min(1.0F,Math.max(0.02F,grow*2.0F-1F*0.15F));
        this.vine11.yScale = Math.min(1.0F,Math.max(0.02F,grow*2.0F-1F*0.15F));
        this.vine11.zScale = Math.min(1.0F,Math.max(0.02F,grow*2.0F-1F*0.15F));
        this.vine21.xScale = Math.min(1.0F,Math.max(0.02F,grow*2.0F-2F*0.15F));
        this.vine21.yScale = Math.min(1.0F,Math.max(0.02F,grow*2.0F-2F*0.15F));
        this.vine21.zScale = Math.min(1.0F,Math.max(0.02F,grow*2.0F-2F*0.15F));
        this.vine31.xScale = Math.min(1.0F,Math.max(0.02F,grow*2.0F-0F*0.15F));
        this.vine31.yScale = Math.min(1.0F,Math.max(0.02F,grow*2.0F-0F*0.15F));
        this.vine31.zScale = Math.min(1.0F,Math.max(0.02F,grow*2.0F-0F*0.15F));
        this.vine41.xScale = Math.min(1.0F,Math.max(0.02F,grow*2.0F-1F*0.15F));
        this.vine41.yScale = Math.min(1.0F,Math.max(0.02F,grow*2.0F-1F*0.15F));
        this.vine41.zScale = Math.min(1.0F,Math.max(0.02F,grow*2.0F-1F*0.15F));
        this.vine51.xScale = Math.min(1.0F,Math.max(0.02F,grow*2.0F-2F*0.15F));
        this.vine51.yScale = Math.min(1.0F,Math.max(0.02F,grow*2.0F-2F*0.15F));
        this.vine51.zScale = Math.min(1.0F,Math.max(0.02F,grow*2.0F-2F*0.15F));
        this.vine61.xScale = Math.min(1.0F,Math.max(0.02F,grow*2.0F-0F*0.15F));
        this.vine61.yScale = Math.min(1.0F,Math.max(0.02F,grow*2.0F-0F*0.15F));
        this.vine61.zScale = Math.min(1.0F,Math.max(0.02F,grow*2.0F-0F*0.15F));
        this.vine71.xScale = Math.min(1.0F,Math.max(0.02F,grow*2.0F-1F*0.15F));
        this.vine71.yScale = Math.min(1.0F,Math.max(0.02F,grow*2.0F-1F*0.15F));
        this.vine71.zScale = Math.min(1.0F,Math.max(0.02F,grow*2.0F-1F*0.15F));
        { // vine0: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] vine0Segs = {this.vine02, this.vine03, this.vine04, this.vine05, this.vine06};
            float tw = twitch(age, 0.00F) * 0.50F;
            for (int i = 0; i < vine0Segs.length; i++) {
                float f = (i + 1) / (float) vine0Segs.length;
                float wave = Mth.sin(age * 0.158F - i * 0.55F + 0.00F);
                float live = (0.00F + (0.10F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 0.800F;
                vine0Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                vine0Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.110F - i * 0.55F + 0.00F);
            }
            this.vine01.xRot = -0.23F + Mth.sin(age * 0.079F + 0.00F) * 0.1F + tw * 0.05F;
            this.vine01.zRot = 3.05F + Mth.cos(age * 0.063F + 0.00F) * 0.08F;
        }
        { // vine1: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] vine1Segs = {this.vine12, this.vine13, this.vine14, this.vine15, this.vine16};
            float tw = twitch(age, 0.80F) * 0.50F;
            for (int i = 0; i < vine1Segs.length; i++) {
                float f = (i + 1) / (float) vine1Segs.length;
                float wave = Mth.sin(age * 0.158F - i * 0.55F + 0.80F);
                float live = (0.00F + (0.10F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 0.800F;
                vine1Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                vine1Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.110F - i * 0.55F + 0.80F);
            }
            this.vine11.xRot = -0.09F + Mth.sin(age * 0.079F + 0.80F) * 0.1F + tw * 0.05F;
            this.vine11.zRot = 2.91F + Mth.cos(age * 0.063F + 0.80F) * 0.08F;
        }
        { // vine2: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] vine2Segs = {this.vine22, this.vine23, this.vine24, this.vine25, this.vine26};
            float tw = twitch(age, 1.60F) * 0.50F;
            for (int i = 0; i < vine2Segs.length; i++) {
                float f = (i + 1) / (float) vine2Segs.length;
                float wave = Mth.sin(age * 0.158F - i * 0.55F + 1.60F);
                float live = (0.00F + (0.10F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 0.800F;
                vine2Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                vine2Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.110F - i * 0.55F + 1.60F);
            }
            this.vine21.xRot = 0.09F + Mth.sin(age * 0.079F + 1.60F) * 0.1F + tw * 0.05F;
            this.vine21.zRot = 2.91F + Mth.cos(age * 0.063F + 1.60F) * 0.08F;
        }
        { // vine3: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] vine3Segs = {this.vine32, this.vine33, this.vine34, this.vine35, this.vine36};
            float tw = twitch(age, 2.40F) * 0.50F;
            for (int i = 0; i < vine3Segs.length; i++) {
                float f = (i + 1) / (float) vine3Segs.length;
                float wave = Mth.sin(age * 0.158F - i * 0.55F + 2.40F);
                float live = (0.00F + (0.10F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 0.800F;
                vine3Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                vine3Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.110F - i * 0.55F + 2.40F);
            }
            this.vine31.xRot = 0.23F + Mth.sin(age * 0.079F + 2.40F) * 0.1F + tw * 0.05F;
            this.vine31.zRot = 3.05F + Mth.cos(age * 0.063F + 2.40F) * 0.08F;
        }
        { // vine4: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] vine4Segs = {this.vine42, this.vine43, this.vine44, this.vine45, this.vine46};
            float tw = twitch(age, 3.20F) * 0.50F;
            for (int i = 0; i < vine4Segs.length; i++) {
                float f = (i + 1) / (float) vine4Segs.length;
                float wave = Mth.sin(age * 0.158F - i * 0.55F + 3.20F);
                float live = (0.00F + (0.10F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 0.800F;
                vine4Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                vine4Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.110F - i * 0.55F + 3.20F);
            }
            this.vine41.xRot = 0.23F + Mth.sin(age * 0.079F + 3.20F) * 0.1F + tw * 0.05F;
            this.vine41.zRot = -3.05F + Mth.cos(age * 0.063F + 3.20F) * 0.08F;
        }
        { // vine5: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] vine5Segs = {this.vine52, this.vine53, this.vine54, this.vine55, this.vine56};
            float tw = twitch(age, 4.00F) * 0.50F;
            for (int i = 0; i < vine5Segs.length; i++) {
                float f = (i + 1) / (float) vine5Segs.length;
                float wave = Mth.sin(age * 0.158F - i * 0.55F + 4.00F);
                float live = (0.00F + (0.10F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 0.800F;
                vine5Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                vine5Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.110F - i * 0.55F + 4.00F);
            }
            this.vine51.xRot = 0.09F + Mth.sin(age * 0.079F + 4.00F) * 0.1F + tw * 0.05F;
            this.vine51.zRot = -2.91F + Mth.cos(age * 0.063F + 4.00F) * 0.08F;
        }
        { // vine6: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] vine6Segs = {this.vine62, this.vine63, this.vine64, this.vine65, this.vine66};
            float tw = twitch(age, 4.80F) * 0.50F;
            for (int i = 0; i < vine6Segs.length; i++) {
                float f = (i + 1) / (float) vine6Segs.length;
                float wave = Mth.sin(age * 0.158F - i * 0.55F + 4.80F);
                float live = (0.00F + (0.10F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 0.800F;
                vine6Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                vine6Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.110F - i * 0.55F + 4.80F);
            }
            this.vine61.xRot = -0.09F + Mth.sin(age * 0.079F + 4.80F) * 0.1F + tw * 0.05F;
            this.vine61.zRot = -2.91F + Mth.cos(age * 0.063F + 4.80F) * 0.08F;
        }
        { // vine7: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] vine7Segs = {this.vine72, this.vine73, this.vine74, this.vine75, this.vine76};
            float tw = twitch(age, 5.60F) * 0.50F;
            for (int i = 0; i < vine7Segs.length; i++) {
                float f = (i + 1) / (float) vine7Segs.length;
                float wave = Mth.sin(age * 0.158F - i * 0.55F + 5.60F);
                float live = (0.00F + (0.10F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.00F * f) * 0.800F;
                vine7Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                vine7Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.110F - i * 0.55F + 5.60F);
            }
            this.vine71.xRot = -0.23F + Mth.sin(age * 0.079F + 5.60F) * 0.1F + tw * 0.05F;
            this.vine71.zRot = -3.05F + Mth.cos(age * 0.063F + 5.60F) * 0.08F;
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
