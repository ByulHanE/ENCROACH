package com.example.encroach.client.model;

import com.example.encroach.entity.infected.boss.GiantParasiteEntity;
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
 * 그라프비트니르 모델 (텍스처 256x128).
 * Blockbench 에서 "Java Entity (Mojang mappings)"로 내보낸 코드의 createBodyLayer() 로
 * 교체할 수 있습니다. 부위 이름을 똑같이 맞추면 아래 애니메이션(setupAnim)도 그대로 작동합니다.
 */
public class GiantParasiteModel extends EntityModel<GiantParasiteEntity> {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart f0;
    private final ModelPart hf0l;
    private final ModelPart hf0r;
    private final ModelPart f1;
    private final ModelPart hf1l;
    private final ModelPart hf1r;
    private final ModelPart f2;
    private final ModelPart hf2l;
    private final ModelPart hf2r;
    private final ModelPart f3;
    private final ModelPart hf3l;
    private final ModelPart hf3r;
    private final ModelPart head;
    private final ModelPart jawU;
    private final ModelPart jawL;
    private final ModelPart tongue;
    private final ModelPart tg0;
    private final ModelPart tg1;
    private final ModelPart tg2;
    private final ModelPart tg3;
    private final ModelPart tg4;
    private final ModelPart tgTip;
    private final ModelPart eyeA;
    private final ModelPart eyeB;
    private final ModelPart hhdl;
    private final ModelPart hhdr;
    private final ModelPart r0;
    private final ModelPart hr0l;
    private final ModelPart hr0r;
    private final ModelPart r1;
    private final ModelPart hr1l;
    private final ModelPart hr1r;
    private final ModelPart r2;
    private final ModelPart hr2l;
    private final ModelPart hr2r;
    private final ModelPart r3;
    private final ModelPart hr3l;
    private final ModelPart hr3r;
    private final ModelPart r4;
    private final ModelPart hr4l;
    private final ModelPart hr4r;
    private final ModelPart r5;
    private final ModelPart hr5l;
    private final ModelPart hr5r;
    private final ModelPart r6;
    private final ModelPart hr6l;
    private final ModelPart hr6r;
    private final ModelPart r7;
    private final ModelPart hr7l;
    private final ModelPart hr7r;
    private final ModelPart r8;
    private final ModelPart hr8l;
    private final ModelPart hr8r;
    private final ModelPart r9;
    private final ModelPart hr9l;
    private final ModelPart hr9r;
    private final ModelPart r10;
    private final ModelPart hr10l;
    private final ModelPart hr10r;
    private final ModelPart r11;
    private final ModelPart hr11l;
    private final ModelPart hr11r;
    private final ModelPart tail;

    public GiantParasiteModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.f0 = this.body.getChild("f0");
        this.hf0l = this.f0.getChild("hf0l");
        this.hf0r = this.f0.getChild("hf0r");
        this.f1 = this.f0.getChild("f1");
        this.hf1l = this.f1.getChild("hf1l");
        this.hf1r = this.f1.getChild("hf1r");
        this.f2 = this.f1.getChild("f2");
        this.hf2l = this.f2.getChild("hf2l");
        this.hf2r = this.f2.getChild("hf2r");
        this.f3 = this.f2.getChild("f3");
        this.hf3l = this.f3.getChild("hf3l");
        this.hf3r = this.f3.getChild("hf3r");
        this.head = this.f3.getChild("head");
        this.jawU = this.head.getChild("jaw_u");
        this.jawL = this.head.getChild("jaw_l");
        this.tongue = this.head.getChild("tongue");
        this.tg0 = this.tongue.getChild("tg0");
        this.tg1 = this.tg0.getChild("tg1");
        this.tg2 = this.tg1.getChild("tg2");
        this.tg3 = this.tg2.getChild("tg3");
        this.tg4 = this.tg3.getChild("tg4");
        this.tgTip = this.tg4.getChild("tg_tip");
        this.eyeA = this.head.getChild("eye_a");
        this.eyeB = this.head.getChild("eye_b");
        this.hhdl = this.head.getChild("hhdl");
        this.hhdr = this.head.getChild("hhdr");
        this.r0 = this.body.getChild("r0");
        this.hr0l = this.r0.getChild("hr0l");
        this.hr0r = this.r0.getChild("hr0r");
        this.r1 = this.r0.getChild("r1");
        this.hr1l = this.r1.getChild("hr1l");
        this.hr1r = this.r1.getChild("hr1r");
        this.r2 = this.r1.getChild("r2");
        this.hr2l = this.r2.getChild("hr2l");
        this.hr2r = this.r2.getChild("hr2r");
        this.r3 = this.r2.getChild("r3");
        this.hr3l = this.r3.getChild("hr3l");
        this.hr3r = this.r3.getChild("hr3r");
        this.r4 = this.r3.getChild("r4");
        this.hr4l = this.r4.getChild("hr4l");
        this.hr4r = this.r4.getChild("hr4r");
        this.r5 = this.r4.getChild("r5");
        this.hr5l = this.r5.getChild("hr5l");
        this.hr5r = this.r5.getChild("hr5r");
        this.r6 = this.r5.getChild("r6");
        this.hr6l = this.r6.getChild("hr6l");
        this.hr6r = this.r6.getChild("hr6r");
        this.r7 = this.r6.getChild("r7");
        this.hr7l = this.r7.getChild("hr7l");
        this.hr7r = this.r7.getChild("hr7r");
        this.r8 = this.r7.getChild("r8");
        this.hr8l = this.r8.getChild("hr8l");
        this.hr8r = this.r8.getChild("hr8r");
        this.r9 = this.r8.getChild("r9");
        this.hr9l = this.r9.getChild("hr9l");
        this.hr9r = this.r9.getChild("hr9r");
        this.r10 = this.r9.getChild("r10");
        this.hr10l = this.r10.getChild("hr10l");
        this.hr10r = this.r10.getChild("hr10r");
        this.r11 = this.r10.getChild("r11");
        this.hr11l = this.r11.getChild("hr11l");
        this.hr11r = this.r11.getChild("hr11r");
        this.tail = this.r11.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition r = modelData.getRoot();
        PartDefinition bodyData = r.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 18.5F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition f0Data = bodyData.addOrReplaceChild("f0", CubeListBuilder.create().texOffs(0, 23).addBox(-5.5F, -5.5F, -10.5F, 11.0F, 11.0F, 10.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition hf0lData = f0Data.addOrReplaceChild("hf0l", CubeListBuilder.create().texOffs(230, 65).addBox(0.6F, -5.0F, -0.8F, 1.0F, 5.0F, 1.0F).texOffs(136, 82).addBox(-0.1F, -4.0F, -3.2F, 1.0F, 4.0F, 1.0F).texOffs(140, 82).addBox(0.1F, -4.0F, -5.8F, 1.0F, 4.0F, 1.0F).texOffs(144, 82).addBox(-1.7F, -4.0F, -8.2F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(3.3F, -5.0F, 0.0F, 0.00F, 0.00F, -0.60F));
        PartDefinition hf0rData = f0Data.addOrReplaceChild("hf0r", CubeListBuilder.create().texOffs(148, 82).addBox(0.3F, -4.0F, -0.8F, 1.0F, 4.0F, 1.0F).texOffs(152, 88).addBox(-1.8F, -3.0F, -3.2F, 1.0F, 3.0F, 1.0F).texOffs(152, 82).addBox(-1.5F, -4.0F, -5.8F, 1.0F, 4.0F, 1.0F).texOffs(156, 82).addBox(0.0F, -4.0F, -8.2F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-3.3F, -5.0F, 0.0F, 0.00F, 0.00F, 0.60F));
        PartDefinition f1Data = f0Data.addOrReplaceChild("f1", CubeListBuilder.create().texOffs(42, 23).addBox(-5.5F, -5.5F, -10.5F, 11.0F, 11.0F, 10.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition hf1lData = f1Data.addOrReplaceChild("hf1l", CubeListBuilder.create().texOffs(160, 82).addBox(0.5F, -4.0F, -0.8F, 1.0F, 4.0F, 1.0F).texOffs(164, 82).addBox(-1.3F, -4.0F, -3.2F, 1.0F, 4.0F, 1.0F).texOffs(168, 82).addBox(0.5F, -4.0F, -5.8F, 1.0F, 4.0F, 1.0F).texOffs(172, 82).addBox(0.8F, -4.0F, -8.2F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(3.3F, -5.0F, 0.0F, 0.00F, 0.00F, -0.60F));
        PartDefinition hf1rData = f1Data.addOrReplaceChild("hf1r", CubeListBuilder.create().texOffs(234, 65).addBox(-0.6F, -5.0F, -0.8F, 1.0F, 5.0F, 1.0F).texOffs(238, 65).addBox(-1.2F, -5.0F, -3.2F, 1.0F, 5.0F, 1.0F).texOffs(176, 82).addBox(-0.8F, -4.0F, -5.8F, 1.0F, 4.0F, 1.0F).texOffs(180, 82).addBox(-0.2F, -4.0F, -8.2F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-3.3F, -5.0F, 0.0F, 0.00F, 0.00F, 0.60F));
        PartDefinition f2Data = f1Data.addOrReplaceChild("f2", CubeListBuilder.create().texOffs(84, 23).addBox(-6.0F, -5.5F, -10.5F, 12.0F, 11.0F, 10.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition hf2lData = f2Data.addOrReplaceChild("hf2l", CubeListBuilder.create().texOffs(184, 82).addBox(-1.8F, -4.0F, -0.8F, 1.0F, 4.0F, 1.0F).texOffs(242, 65).addBox(0.6F, -5.0F, -3.2F, 1.0F, 5.0F, 1.0F).texOffs(188, 82).addBox(-0.8F, -4.0F, -5.8F, 1.0F, 4.0F, 1.0F).texOffs(192, 82).addBox(-1.5F, -4.0F, -8.2F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(3.6F, -5.0F, 0.0F, 0.00F, 0.00F, -0.60F));
        PartDefinition hf2rData = f2Data.addOrReplaceChild("hf2r", CubeListBuilder.create().texOffs(246, 65).addBox(-1.5F, -5.0F, -0.8F, 1.0F, 5.0F, 1.0F).texOffs(196, 82).addBox(-0.3F, -4.0F, -3.2F, 1.0F, 4.0F, 1.0F).texOffs(156, 88).addBox(0.9F, -3.0F, -5.8F, 1.0F, 3.0F, 1.0F).texOffs(250, 65).addBox(-0.3F, -5.0F, -8.2F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(-3.6F, -5.0F, 0.0F, 0.00F, 0.00F, 0.60F));
        PartDefinition f3Data = f2Data.addOrReplaceChild("f3", CubeListBuilder.create().texOffs(128, 23).addBox(-6.0F, -5.5F, -10.5F, 12.0F, 11.0F, 10.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition hf3lData = f3Data.addOrReplaceChild("hf3l", CubeListBuilder.create().texOffs(200, 82).addBox(-0.6F, -4.0F, -0.8F, 1.0F, 4.0F, 1.0F).texOffs(0, 82).addBox(0.8F, -5.0F, -3.2F, 1.0F, 5.0F, 1.0F).texOffs(204, 82).addBox(0.2F, -4.0F, -5.8F, 1.0F, 4.0F, 1.0F).texOffs(160, 88).addBox(0.6F, -3.0F, -8.2F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(3.6F, -5.0F, 0.0F, 0.00F, 0.00F, -0.60F));
        PartDefinition hf3rData = f3Data.addOrReplaceChild("hf3r", CubeListBuilder.create().texOffs(164, 88).addBox(-1.7F, -3.0F, -0.8F, 1.0F, 3.0F, 1.0F).texOffs(208, 82).addBox(-1.2F, -4.0F, -3.2F, 1.0F, 4.0F, 1.0F).texOffs(212, 82).addBox(-1.6F, -4.0F, -5.8F, 1.0F, 4.0F, 1.0F).texOffs(168, 88).addBox(0.5F, -3.0F, -8.2F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-3.6F, -5.0F, 0.0F, 0.00F, 0.00F, 0.60F));
        PartDefinition headData = f3Data.addOrReplaceChild("head", CubeListBuilder.create().texOffs(46, 0).addBox(-6.0F, -6.0F, -12.0F, 12.0F, 11.0F, 12.0F).texOffs(192, 65).addBox(-5.0F, -5.5F, -14.0F, 10.0F, 4.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition jawUData = headData.addOrReplaceChild("jaw_u", CubeListBuilder.create().texOffs(184, 0).addBox(-4.0F, -4.0F, -18.0F, 8.0F, 4.0F, 18.0F).texOffs(96, 65).addBox(-2.5F, -3.0F, -24.0F, 5.0F, 3.0F, 6.5F).texOffs(4, 82).addBox(-1.0F, -2.0F, -27.5F, 2.0F, 2.0F, 4.0F).texOffs(24, 93).addBox(-3.6F, 0.0F, -3.0F, 1.0F, 2.0F, 1.0F).texOffs(28, 93).addBox(-3.6F, 0.0F, -5.6F, 1.0F, 2.0F, 1.0F).texOffs(32, 93).addBox(-3.6F, 0.0F, -8.2F, 1.0F, 2.0F, 1.0F).texOffs(36, 93).addBox(-3.6F, 0.0F, -10.8F, 1.0F, 2.0F, 1.0F).texOffs(40, 93).addBox(-3.6F, 0.0F, -13.4F, 1.0F, 2.0F, 1.0F).texOffs(44, 93).addBox(-3.6F, 0.0F, -16.0F, 1.0F, 2.0F, 1.0F).texOffs(48, 93).addBox(-3.6F, 0.0F, -18.6F, 1.0F, 2.0F, 1.0F).texOffs(52, 93).addBox(-3.6F, 0.0F, -21.2F, 1.0F, 2.0F, 1.0F).texOffs(56, 93).addBox(-3.6F, 0.0F, -23.8F, 1.0F, 2.0F, 1.0F).texOffs(60, 93).addBox(2.6F, 0.0F, -3.0F, 1.0F, 2.0F, 1.0F).texOffs(64, 93).addBox(2.6F, 0.0F, -5.6F, 1.0F, 2.0F, 1.0F).texOffs(68, 93).addBox(2.6F, 0.0F, -8.2F, 1.0F, 2.0F, 1.0F).texOffs(72, 93).addBox(2.6F, 0.0F, -10.8F, 1.0F, 2.0F, 1.0F).texOffs(76, 93).addBox(2.6F, 0.0F, -13.4F, 1.0F, 2.0F, 1.0F).texOffs(80, 93).addBox(2.6F, 0.0F, -16.0F, 1.0F, 2.0F, 1.0F).texOffs(84, 93).addBox(2.6F, 0.0F, -18.6F, 1.0F, 2.0F, 1.0F).texOffs(88, 93).addBox(2.6F, 0.0F, -21.2F, 1.0F, 2.0F, 1.0F).texOffs(92, 93).addBox(2.6F, 0.0F, -23.8F, 1.0F, 2.0F, 1.0F).texOffs(96, 93).addBox(-1.6F, 0.0F, -26.5F, 1.0F, 2.0F, 1.0F).texOffs(100, 93).addBox(0.6F, 0.0F, -26.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, -12.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition jawLData = headData.addOrReplaceChild("jaw_l", CubeListBuilder.create().texOffs(42, 44).addBox(-4.0F, 0.0F, -18.0F, 8.0F, 3.0F, 18.0F).texOffs(170, 65).addBox(-2.5F, 0.0F, -24.0F, 5.0F, 2.0F, 6.5F).texOffs(216, 82).addBox(-1.0F, 0.0F, -27.0F, 2.0F, 1.5F, 3.5F).texOffs(104, 93).addBox(-3.4F, -2.0F, -4.2F, 1.0F, 2.0F, 1.0F).texOffs(108, 93).addBox(-3.4F, -2.0F, -6.8F, 1.0F, 2.0F, 1.0F).texOffs(112, 93).addBox(-3.4F, -2.0F, -9.4F, 1.0F, 2.0F, 1.0F).texOffs(116, 93).addBox(-3.4F, -2.0F, -12.0F, 1.0F, 2.0F, 1.0F).texOffs(120, 93).addBox(-3.4F, -2.0F, -14.6F, 1.0F, 2.0F, 1.0F).texOffs(124, 93).addBox(-3.4F, -2.0F, -17.2F, 1.0F, 2.0F, 1.0F).texOffs(128, 93).addBox(-3.4F, -2.0F, -19.8F, 1.0F, 2.0F, 1.0F).texOffs(132, 93).addBox(-3.4F, -2.0F, -22.4F, 1.0F, 2.0F, 1.0F).texOffs(136, 93).addBox(2.4F, -2.0F, -4.2F, 1.0F, 2.0F, 1.0F).texOffs(140, 93).addBox(2.4F, -2.0F, -6.8F, 1.0F, 2.0F, 1.0F).texOffs(144, 93).addBox(2.4F, -2.0F, -9.4F, 1.0F, 2.0F, 1.0F).texOffs(148, 93).addBox(2.4F, -2.0F, -12.0F, 1.0F, 2.0F, 1.0F).texOffs(152, 93).addBox(2.4F, -2.0F, -14.6F, 1.0F, 2.0F, 1.0F).texOffs(156, 93).addBox(2.4F, -2.0F, -17.2F, 1.0F, 2.0F, 1.0F).texOffs(160, 93).addBox(2.4F, -2.0F, -19.8F, 1.0F, 2.0F, 1.0F).texOffs(164, 93).addBox(2.4F, -2.0F, -22.4F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -12.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tongueData = headData.addOrReplaceChild("tongue", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.5F, -8.0F, -1.57F, 0.00F, 0.00F));
        PartDefinition tg0Data = tongueData.addOrReplaceChild("tg0", CubeListBuilder.create().texOffs(118, 65).addBox(-2.0F, -0.5F, -1.0F, 4.0F, 7.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tg1Data = tg0Data.addOrReplaceChild("tg1", CubeListBuilder.create().texOffs(130, 65).addBox(-2.0F, -0.5F, -1.0F, 4.0F, 7.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tg2Data = tg1Data.addOrReplaceChild("tg2", CubeListBuilder.create().texOffs(142, 65).addBox(-1.5F, -0.5F, -1.0F, 3.0F, 7.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tg3Data = tg2Data.addOrReplaceChild("tg3", CubeListBuilder.create().texOffs(152, 65).addBox(-1.5F, -0.5F, -1.0F, 3.0F, 7.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tg4Data = tg3Data.addOrReplaceChild("tg4", CubeListBuilder.create().texOffs(162, 65).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 7.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tgTipData = tg4Data.addOrReplaceChild("tg_tip", CubeListBuilder.create().texOffs(226, 82).addBox(-1.5F, 0.0F, -1.0F, 3.0F, 3.0F, 2.0F).texOffs(168, 93).addBox(-0.5F, 2.5F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition eyeAData = headData.addOrReplaceChild("eye_a", CubeListBuilder.create().texOffs(16, 82).addBox(-1.5F, -3.0F, -1.5F, 3.0F, 3.0F, 3.0F).texOffs(8, 93).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 1.5F, 2.0F),
                PartPose.offsetAndRotation(3.5F, -6.0F, -8.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition eyeBData = headData.addOrReplaceChild("eye_b", CubeListBuilder.create().texOffs(218, 65).addBox(-1.5F, -3.5F, -1.5F, 3.5F, 3.5F, 3.5F).texOffs(16, 93).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 1.5F, 2.0F),
                PartPose.offsetAndRotation(1.0F, -6.5F, -3.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition hhdlData = headData.addOrReplaceChild("hhdl", CubeListBuilder.create().texOffs(28, 82).addBox(-0.9F, -5.0F, -1.5F, 1.0F, 5.0F, 1.0F).texOffs(236, 82).addBox(-1.3F, -4.0F, -5.5F, 1.0F, 4.0F, 1.0F).texOffs(240, 82).addBox(0.3F, -4.0F, -9.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(3.6F, -5.0F, 0.0F, 0.00F, 0.00F, -0.60F));
        PartDefinition hhdrData = headData.addOrReplaceChild("hhdr", CubeListBuilder.create().texOffs(244, 82).addBox(-1.2F, -4.0F, -1.5F, 1.0F, 4.0F, 1.0F).texOffs(172, 88).addBox(-1.8F, -3.0F, -5.5F, 1.0F, 3.0F, 1.0F).texOffs(32, 82).addBox(0.4F, -5.0F, -9.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(-3.6F, -5.0F, 0.0F, 0.00F, 0.00F, 0.60F));
        PartDefinition r0Data = bodyData.addOrReplaceChild("r0", CubeListBuilder.create().texOffs(0, 0).addBox(-5.5F, -5.5F, 0.0F, 11.0F, 11.0F, 12.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition hr0lData = r0Data.addOrReplaceChild("hr0l", CubeListBuilder.create().texOffs(36, 82).addBox(0.3F, -5.0F, 1.0F, 1.0F, 5.0F, 1.0F).texOffs(40, 82).addBox(-1.9F, -5.0F, 4.0F, 1.0F, 5.0F, 1.0F).texOffs(44, 82).addBox(-0.8F, -5.0F, 7.0F, 1.0F, 5.0F, 1.0F).texOffs(248, 82).addBox(0.9F, -4.0F, 10.0F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(3.3F, -5.0F, 0.0F, 0.00F, 0.00F, -0.60F));
        PartDefinition hr0rData = r0Data.addOrReplaceChild("hr0r", CubeListBuilder.create().texOffs(252, 82).addBox(-0.8F, -4.0F, 1.0F, 1.0F, 4.0F, 1.0F).texOffs(0, 88).addBox(-0.5F, -4.0F, 4.0F, 1.0F, 4.0F, 1.0F).texOffs(4, 88).addBox(0.6F, -4.0F, 7.0F, 1.0F, 4.0F, 1.0F).texOffs(176, 88).addBox(-0.9F, -3.0F, 10.0F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-3.3F, -5.0F, 0.0F, 0.00F, 0.00F, 0.60F));
        PartDefinition r1Data = r0Data.addOrReplaceChild("r1", CubeListBuilder.create().texOffs(94, 0).addBox(-5.5F, -5.0F, 0.0F, 11.0F, 10.0F, 12.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 12.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition hr1lData = r1Data.addOrReplaceChild("hr1l", CubeListBuilder.create().texOffs(8, 88).addBox(-1.1F, -4.0F, 1.0F, 1.0F, 4.0F, 1.0F).texOffs(12, 88).addBox(-0.0F, -4.0F, 4.0F, 1.0F, 4.0F, 1.0F).texOffs(16, 88).addBox(0.6F, -4.0F, 7.0F, 1.0F, 4.0F, 1.0F).texOffs(20, 88).addBox(-1.6F, -4.0F, 10.0F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(3.3F, -4.5F, 0.0F, 0.00F, 0.00F, -0.60F));
        PartDefinition hr1rData = r1Data.addOrReplaceChild("hr1r", CubeListBuilder.create().texOffs(24, 88).addBox(-1.2F, -4.0F, 1.0F, 1.0F, 4.0F, 1.0F).texOffs(180, 88).addBox(-0.3F, -3.0F, 4.0F, 1.0F, 3.0F, 1.0F).texOffs(184, 88).addBox(-2.0F, -3.0F, 7.0F, 1.0F, 3.0F, 1.0F).texOffs(28, 88).addBox(0.7F, -4.0F, 10.0F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-3.3F, -4.5F, 0.0F, 0.00F, 0.00F, 0.60F));
        PartDefinition r2Data = r1Data.addOrReplaceChild("r2", CubeListBuilder.create().texOffs(140, 0).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 12.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 12.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition hr2lData = r2Data.addOrReplaceChild("hr2l", CubeListBuilder.create().texOffs(32, 88).addBox(-0.0F, -4.0F, 1.0F, 1.0F, 4.0F, 1.0F).texOffs(48, 82).addBox(-0.2F, -5.0F, 4.0F, 1.0F, 5.0F, 1.0F).texOffs(188, 88).addBox(-1.6F, -3.0F, 7.0F, 1.0F, 3.0F, 1.0F).texOffs(52, 82).addBox(-1.9F, -5.0F, 10.0F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(3.0F, -4.5F, 0.0F, 0.00F, 0.00F, -0.60F));
        PartDefinition hr2rData = r2Data.addOrReplaceChild("hr2r", CubeListBuilder.create().texOffs(36, 88).addBox(-0.9F, -4.0F, 1.0F, 1.0F, 4.0F, 1.0F).texOffs(40, 88).addBox(-2.0F, -4.0F, 4.0F, 1.0F, 4.0F, 1.0F).texOffs(56, 82).addBox(-1.2F, -5.0F, 7.0F, 1.0F, 5.0F, 1.0F).texOffs(44, 88).addBox(-1.4F, -4.0F, 10.0F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-3.0F, -4.5F, 0.0F, 0.00F, 0.00F, 0.60F));
        PartDefinition r3Data = r2Data.addOrReplaceChild("r3", CubeListBuilder.create().texOffs(172, 23).addBox(-5.0F, -4.5F, 0.0F, 10.0F, 9.0F, 12.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 12.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition hr3lData = r3Data.addOrReplaceChild("hr3l", CubeListBuilder.create().texOffs(48, 88).addBox(-1.2F, -4.0F, 1.0F, 1.0F, 4.0F, 1.0F).texOffs(192, 88).addBox(-1.4F, -3.0F, 4.0F, 1.0F, 3.0F, 1.0F).texOffs(60, 82).addBox(0.2F, -5.0F, 7.0F, 1.0F, 5.0F, 1.0F).texOffs(196, 88).addBox(-0.1F, -3.0F, 10.0F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(3.0F, -4.0F, 0.0F, 0.00F, 0.00F, -0.60F));
        PartDefinition hr3rData = r3Data.addOrReplaceChild("hr3r", CubeListBuilder.create().texOffs(52, 88).addBox(-1.0F, -4.0F, 1.0F, 1.0F, 4.0F, 1.0F).texOffs(56, 88).addBox(-1.9F, -4.0F, 4.0F, 1.0F, 4.0F, 1.0F).texOffs(200, 88).addBox(0.1F, -3.0F, 7.0F, 1.0F, 3.0F, 1.0F).texOffs(204, 88).addBox(-0.1F, -3.0F, 10.0F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-3.0F, -4.0F, 0.0F, 0.00F, 0.00F, 0.60F));
        PartDefinition r4Data = r3Data.addOrReplaceChild("r4", CubeListBuilder.create().texOffs(0, 44).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 12.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 12.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition hr4lData = r4Data.addOrReplaceChild("hr4l", CubeListBuilder.create().texOffs(60, 88).addBox(-1.8F, -4.0F, 1.0F, 1.0F, 4.0F, 1.0F).texOffs(64, 82).addBox(0.6F, -5.0F, 4.0F, 1.0F, 5.0F, 1.0F).texOffs(64, 88).addBox(-0.8F, -4.0F, 7.0F, 1.0F, 4.0F, 1.0F).texOffs(68, 88).addBox(-1.5F, -4.0F, 10.0F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(2.7F, -4.0F, 0.0F, 0.00F, 0.00F, -0.60F));
        PartDefinition hr4rData = r4Data.addOrReplaceChild("hr4r", CubeListBuilder.create().texOffs(68, 82).addBox(-1.5F, -5.0F, 1.0F, 1.0F, 5.0F, 1.0F).texOffs(72, 88).addBox(-0.3F, -4.0F, 4.0F, 1.0F, 4.0F, 1.0F).texOffs(208, 88).addBox(0.9F, -3.0F, 7.0F, 1.0F, 3.0F, 1.0F).texOffs(72, 82).addBox(-0.3F, -5.0F, 10.0F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(-2.7F, -4.0F, 0.0F, 0.00F, 0.00F, 0.60F));
        PartDefinition r5Data = r4Data.addOrReplaceChild("r5", CubeListBuilder.create().texOffs(94, 44).addBox(-4.5F, -4.0F, 0.0F, 9.0F, 8.0F, 12.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 12.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition hr5lData = r5Data.addOrReplaceChild("hr5l", CubeListBuilder.create().texOffs(76, 82).addBox(-1.1F, -5.0F, 1.0F, 1.0F, 5.0F, 1.0F).texOffs(76, 88).addBox(-0.7F, -4.0F, 4.0F, 1.0F, 4.0F, 1.0F).texOffs(80, 82).addBox(-0.3F, -5.0F, 7.0F, 1.0F, 5.0F, 1.0F).texOffs(80, 88).addBox(0.5F, -4.0F, 10.0F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(2.7F, -3.5F, 0.0F, 0.00F, 0.00F, -0.60F));
        PartDefinition hr5rData = r5Data.addOrReplaceChild("hr5r", CubeListBuilder.create().texOffs(84, 82).addBox(-1.7F, -5.0F, 1.0F, 1.0F, 5.0F, 1.0F).texOffs(212, 88).addBox(-1.7F, -3.0F, 4.0F, 1.0F, 3.0F, 1.0F).texOffs(88, 82).addBox(0.2F, -5.0F, 7.0F, 1.0F, 5.0F, 1.0F).texOffs(92, 82).addBox(-0.9F, -5.0F, 10.0F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(-2.7F, -3.5F, 0.0F, 0.00F, 0.00F, 0.60F));
        PartDefinition r6Data = r5Data.addOrReplaceChild("r6", CubeListBuilder.create().texOffs(136, 44).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 12.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 12.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition hr6lData = r6Data.addOrReplaceChild("hr6l", CubeListBuilder.create().texOffs(84, 88).addBox(-1.7F, -4.0F, 1.0F, 1.0F, 4.0F, 1.0F).texOffs(88, 88).addBox(0.2F, -4.0F, 4.0F, 1.0F, 4.0F, 1.0F).texOffs(216, 88).addBox(-0.0F, -3.0F, 7.0F, 1.0F, 3.0F, 1.0F).texOffs(96, 82).addBox(0.3F, -5.0F, 10.0F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(2.4F, -3.5F, 0.0F, 0.00F, 0.00F, -0.60F));
        PartDefinition hr6rData = r6Data.addOrReplaceChild("hr6r", CubeListBuilder.create().texOffs(92, 88).addBox(-1.8F, -4.0F, 1.0F, 1.0F, 4.0F, 1.0F).texOffs(100, 82).addBox(-0.1F, -5.0F, 4.0F, 1.0F, 5.0F, 1.0F).texOffs(220, 88).addBox(-1.5F, -3.0F, 7.0F, 1.0F, 3.0F, 1.0F).texOffs(96, 88).addBox(-1.2F, -4.0F, 10.0F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-2.4F, -3.5F, 0.0F, 0.00F, 0.00F, 0.60F));
        PartDefinition r7Data = r6Data.addOrReplaceChild("r7", CubeListBuilder.create().texOffs(176, 44).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 12.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 12.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition hr7lData = r7Data.addOrReplaceChild("hr7l", CubeListBuilder.create().texOffs(224, 88).addBox(-0.2F, -3.0F, 1.0F, 1.0F, 3.0F, 1.0F).texOffs(100, 88).addBox(-0.8F, -4.0F, 4.0F, 1.0F, 4.0F, 1.0F).texOffs(104, 82).addBox(0.5F, -5.0F, 7.0F, 1.0F, 5.0F, 1.0F).texOffs(108, 82).addBox(-0.6F, -5.0F, 10.0F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(2.1F, -3.0F, 0.0F, 0.00F, 0.00F, -0.60F));
        PartDefinition hr7rData = r7Data.addOrReplaceChild("hr7r", CubeListBuilder.create().texOffs(104, 88).addBox(0.3F, -4.0F, 1.0F, 1.0F, 4.0F, 1.0F).texOffs(108, 88).addBox(-1.4F, -4.0F, 4.0F, 1.0F, 4.0F, 1.0F).texOffs(112, 88).addBox(-1.9F, -4.0F, 7.0F, 1.0F, 4.0F, 1.0F).texOffs(116, 88).addBox(-0.2F, -4.0F, 10.0F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-2.1F, -3.0F, 0.0F, 0.00F, 0.00F, 0.60F));
        PartDefinition r8Data = r7Data.addOrReplaceChild("r8", CubeListBuilder.create().texOffs(214, 44).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 12.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 12.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition hr8lData = r8Data.addOrReplaceChild("hr8l", CubeListBuilder.create().texOffs(228, 88).addBox(0.6F, -3.0F, 1.0F, 1.0F, 3.0F, 1.0F).texOffs(120, 88).addBox(-0.8F, -4.0F, 4.0F, 1.0F, 4.0F, 1.0F).texOffs(232, 88).addBox(0.1F, -3.0F, 7.0F, 1.0F, 3.0F, 1.0F).texOffs(236, 88).addBox(0.7F, -3.0F, 10.0F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(1.8F, -2.5F, 0.0F, 0.00F, 0.00F, -0.60F));
        PartDefinition hr8rData = r8Data.addOrReplaceChild("hr8r", CubeListBuilder.create().texOffs(240, 88).addBox(-1.7F, -3.0F, 1.0F, 1.0F, 3.0F, 1.0F).texOffs(244, 88).addBox(0.8F, -3.0F, 4.0F, 1.0F, 3.0F, 1.0F).texOffs(124, 88).addBox(-0.1F, -4.0F, 7.0F, 1.0F, 4.0F, 1.0F).texOffs(248, 88).addBox(-1.6F, -3.0F, 10.0F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-1.8F, -2.5F, 0.0F, 0.00F, 0.00F, 0.60F));
        PartDefinition r9Data = r8Data.addOrReplaceChild("r9", CubeListBuilder.create().texOffs(0, 65).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 12.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 12.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition hr9lData = r9Data.addOrReplaceChild("hr9l", CubeListBuilder.create().texOffs(128, 88).addBox(-1.5F, -4.0F, 2.5F, 1.0F, 4.0F, 1.0F).texOffs(132, 88).addBox(-0.8F, -4.0F, 8.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(1.5F, -2.0F, 0.0F, 0.00F, 0.00F, -0.60F));
        PartDefinition hr9rData = r9Data.addOrReplaceChild("hr9r", CubeListBuilder.create().texOffs(136, 88).addBox(-0.7F, -4.0F, 2.5F, 1.0F, 4.0F, 1.0F).texOffs(252, 88).addBox(-1.1F, -3.0F, 8.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-1.5F, -2.0F, 0.0F, 0.00F, 0.00F, 0.60F));
        PartDefinition r10Data = r9Data.addOrReplaceChild("r10", CubeListBuilder.create().texOffs(34, 65).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 12.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 12.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition hr10lData = r10Data.addOrReplaceChild("hr10l", CubeListBuilder.create().texOffs(112, 82).addBox(-1.2F, -5.0F, 2.5F, 1.0F, 5.0F, 1.0F).texOffs(116, 82).addBox(-0.1F, -5.0F, 8.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(1.2F, -1.5F, 0.0F, 0.00F, 0.00F, -0.60F));
        PartDefinition hr10rData = r10Data.addOrReplaceChild("hr10r", CubeListBuilder.create().texOffs(0, 93).addBox(-0.1F, -3.0F, 2.5F, 1.0F, 3.0F, 1.0F).texOffs(140, 88).addBox(0.3F, -4.0F, 8.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-1.2F, -1.5F, 0.0F, 0.00F, 0.00F, 0.60F));
        PartDefinition r11Data = r10Data.addOrReplaceChild("r11", CubeListBuilder.create().texOffs(66, 65).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 12.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 12.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition hr11lData = r11Data.addOrReplaceChild("hr11l", CubeListBuilder.create().texOffs(144, 88).addBox(0.6F, -4.0F, 2.5F, 1.0F, 4.0F, 1.0F).texOffs(4, 93).addBox(-2.0F, -3.0F, 8.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.9F, -1.0F, 0.0F, 0.00F, 0.00F, -0.60F));
        PartDefinition hr11rData = r11Data.addOrReplaceChild("hr11r", CubeListBuilder.create().texOffs(148, 88).addBox(0.3F, -4.0F, 2.5F, 1.0F, 4.0F, 1.0F).texOffs(120, 82).addBox(-0.5F, -5.0F, 8.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(-0.9F, -1.0F, 0.0F, 0.00F, 0.00F, 0.60F));
        PartDefinition tailData = r11Data.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(124, 82).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F).texOffs(172, 93).addBox(-0.5F, -2.5F, 3.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 12.0F, 0.00F, 0.00F, 0.00F));
        return LayerDefinition.create(modelData, 256, 128);
    }

    @Override
    public void setupAnim(GiantParasiteEntity entity, float limbAngle, float limbDistance,
                          float age, float headYaw, float headPitch) {
        float attack = entity.isAggressive() ? 1.0F : 0.0F;
        float strike = attack;
        float hurt = entity.hurtTime > 0 ? entity.hurtTime / 10.0F : 0.0F;
        float death = Math.min(1.0F, entity.deathTime / 20.0F);
        float swing = this.attackTime;
        float walk = entity.getMoveAnim(age - entity.tickCount);
        float trv = entity.getTravel(age - entity.tickCount);
        float dth = entity.getDeathAnim(age - entity.tickCount);
        float fz = entity.getFrenzyAnim(age - entity.tickCount);
        float hold = entity.getHoldAnim(age - entity.tickCount);
        float U = entity.getUnderAnim(age - entity.tickCount);
        float TR = entity.getTrapAnim(age - entity.tickCount);
        float sdy = entity.getSlamYaw();
        float tt = entity.getFxT(0, age - entity.tickCount);
        float bt = entity.getFxT(1, age - entity.tickCount);
        float ht = entity.getFxT(2, age - entity.tickCount);
        float dt = entity.getFxT(3, age - entity.tickCount);
        float et = entity.getFxT(4, age - entity.tickCount);
        float gt = entity.getFxT(5, age - entity.tickCount);
        float rt = entity.getFxT(6, age - entity.tickCount);
        float qt = entity.getFxT(7, age - entity.tickCount);
        float jt = entity.getFxT(8, age - entity.tickCount);
        float at = entity.getFxT(9, age - entity.tickCount);
        float cv = entity.getFxT(10, age - entity.tickCount);
        float CR = limbAngle*0.45F;
        float TW = Curve.ease(tt, 0F,0F, 12F,1F, 14F,1F, 15F,0F);
        float TS = Curve.ease(tt, 14F,0F, 16F,1F, 20F,1F, 28F,0F);
        float TK = Curve.ease(tt, 14F,0F, 15F,1F, 19F,0F);
        float BW = Curve.ease(bt, 0F,0F, 10F,1F, 12F,1F, 13F,0F);
        float BL = Curve.ease(bt, 11F,0F, 14F,1.15F, 16F,0.9F, 20F,0.7F, 26F,0F);
        float BO = Curve.ease(bt, 0F,0F, 10F,1F, 14F,1.1F, 15F,-0.08F, 17F,0F, 26F,0F);
        float BT = Curve.ease(bt, 15F,1F, 24F,0F);
        float HW = Curve.ease(ht, 0F,0F, 14F,1F, 58F,1F, 66F,0F);
        float HPRE = Curve.ease(ht, 8F,0F, 16F,1F, 18F,0F);
        float HS = Curve.ease(ht, 18F,0F, 21F,1F, 56F,1F, 64F,0F);
        float HFL = Curve.ease(ht, 60F,0F, 62F,1F, 67F,0F);
        float DR = Curve.ease(dt, 0F,0F, 6F,1F, 8F,0F);
        float DN = Curve.ease(dt, 5F,0F, 10F,1.1F, 12F,1F, 30F,1F, 34F,0F);
        float EUP = Curve.ease(et, 0F,1F, 5F,0F);
        float EV = Curve.ease(et, 0F,1F, 6F,1F, 9F,0F);
        float EC = Curve.ease(et, 6F,0F, 9F,1.2F, 11F,1F, 14F,1F, 26F,0F);
        float ESQ = Curve.ease(et, 9F,0F, 10F,1F, 13F,0F);
        float GS = Curve.ease(gt, 0F,0F, 3F,1F, 30F,1F, 33F,0F);
        float GT = Curve.ease(gt, 29F,0F, 31F,1F, 36F,0.3F, 40F,0F);
        float RR = Curve.ease(rt, 0F,0F, 8F,1F, 40F,1F, 48F,0F);
        float HF = Math.max(Math.max(HW, HS), RR*0.8F);
        float SE_H = Math.max(Curve.ease(ht, 15.0F,0F, 21.0F,1F, 52.0F,1F, 62.0F,0F), Curve.ease(jt, 9.0F,0F, 13.0F,1F, 26.0F,1F, 31.0F,0F));
        float SW_H = SE_H*Mth.sin(age*0.75F-0.00F)*0.70F-HPRE*0.32F;
        float SE_F3 = Math.max(Curve.ease(ht, 15.7F,0F, 21.7F,1F, 52.7F,1F, 62.7F,0F), Curve.ease(jt, 9.4F,0F, 13.4F,1F, 26.4F,1F, 31.4F,0F));
        float SW_F3 = SE_F3*Mth.sin(age*0.75F-0.30F)*0.40F-HPRE*0.18F;
        float SE_F2 = Math.max(Curve.ease(ht, 16.4F,0F, 22.4F,1F, 53.4F,1F, 63.4F,0F), Curve.ease(jt, 9.9F,0F, 13.9F,1F, 26.9F,1F, 31.9F,0F));
        float SW_F2 = SE_F2*Mth.sin(age*0.75F-0.60F)*0.40F-HPRE*0.18F;
        float SE_F1 = Math.max(Curve.ease(ht, 17.1F,0F, 23.1F,1F, 54.1F,1F, 64.1F,0F), Curve.ease(jt, 10.3F,0F, 14.3F,1F, 27.4F,1F, 32.4F,0F));
        float SW_F1 = SE_F1*Mth.sin(age*0.75F-0.90F)*0.40F-HPRE*0.18F;
        float SE_F0 = Math.max(Curve.ease(ht, 17.8F,0F, 23.8F,1F, 54.8F,1F, 64.8F,0F), Curve.ease(jt, 10.8F,0F, 14.8F,1F, 27.8F,1F, 32.8F,0F));
        float SW_F0 = SE_F0*Mth.sin(age*0.75F-1.20F)*0.40F-HPRE*0.18F;
        float SE_R0 = Math.max(Curve.ease(ht, 18.5F,0F, 24.5F,1F, 55.5F,1F, 65.5F,0F), Curve.ease(jt, 11.2F,0F, 15.2F,1F, 28.2F,1F, 33.2F,0F));
        float SW_R0 = SE_R0*Mth.sin(age*0.75F-1.50F)*0.70F-HPRE*0.32F;
        float SE_R1 = Math.max(Curve.ease(ht, 19.2F,0F, 25.2F,1F, 56.2F,1F, 66.2F,0F), Curve.ease(jt, 11.7F,0F, 15.7F,1F, 28.7F,1F, 33.7F,0F));
        float SW_R1 = SE_R1*Mth.sin(age*0.75F-1.80F)*0.67F-HPRE*0.30F;
        float SE_R2 = Math.max(Curve.ease(ht, 19.9F,0F, 25.9F,1F, 56.9F,1F, 66.9F,0F), Curve.ease(jt, 12.2F,0F, 16.1F,1F, 29.1F,1F, 34.1F,0F));
        float SW_R2 = SE_R2*Mth.sin(age*0.75F-2.10F)*0.64F-HPRE*0.29F;
        float SE_R3 = Math.max(Curve.ease(ht, 20.6F,0F, 26.6F,1F, 57.6F,1F, 67.6F,0F), Curve.ease(jt, 12.6F,0F, 16.6F,1F, 29.6F,1F, 34.6F,0F));
        float SW_R3 = SE_R3*Mth.sin(age*0.75F-2.40F)*0.61F-HPRE*0.27F;
        float SE_R4 = Math.max(Curve.ease(ht, 21.3F,0F, 27.3F,1F, 58.3F,1F, 68.3F,0F), Curve.ease(jt, 13.1F,0F, 17.1F,1F, 30.1F,1F, 35.0F,0F));
        float SW_R4 = SE_R4*Mth.sin(age*0.75F-2.70F)*0.58F-HPRE*0.26F;
        float SE_R5 = Math.max(Curve.ease(ht, 22.0F,0F, 28.0F,1F, 59.0F,1F, 69.0F,0F), Curve.ease(jt, 13.5F,0F, 17.5F,1F, 30.5F,1F, 35.5F,0F));
        float SW_R5 = SE_R5*Mth.sin(age*0.75F-3.00F)*0.55F-HPRE*0.25F;
        float SE_R6 = Math.max(Curve.ease(ht, 22.7F,0F, 28.7F,1F, 59.7F,1F, 69.7F,0F), Curve.ease(jt, 13.9F,0F, 17.9F,1F, 30.9F,1F, 36.0F,0F));
        float SW_R6 = SE_R6*Mth.sin(age*0.75F-3.30F)*0.52F-HPRE*0.23F;
        float SE_R7 = Math.max(Curve.ease(ht, 23.4F,0F, 29.4F,1F, 60.4F,1F, 70.4F,0F), Curve.ease(jt, 14.4F,0F, 18.4F,1F, 31.4F,1F, 36.4F,0F));
        float SW_R7 = SE_R7*Mth.sin(age*0.75F-3.60F)*0.49F-HPRE*0.22F;
        float SE_R8 = Math.max(Curve.ease(ht, 24.1F,0F, 30.1F,1F, 61.1F,1F, 71.1F,0F), Curve.ease(jt, 14.9F,0F, 18.9F,1F, 31.9F,1F, 36.9F,0F));
        float SW_R8 = SE_R8*Mth.sin(age*0.75F-3.90F)*0.46F-HPRE*0.21F;
        float SE_R9 = Math.max(Curve.ease(ht, 24.8F,0F, 30.8F,1F, 61.8F,1F, 71.8F,0F), Curve.ease(jt, 15.3F,0F, 19.3F,1F, 32.3F,1F, 37.3F,0F));
        float SW_R9 = SE_R9*Mth.sin(age*0.75F-4.20F)*0.43F-HPRE*0.19F;
        float SE_R10 = Math.max(Curve.ease(ht, 25.5F,0F, 31.5F,1F, 62.5F,1F, 72.5F,0F), Curve.ease(jt, 15.8F,0F, 19.8F,1F, 32.8F,1F, 37.8F,0F));
        float SW_R10 = SE_R10*Mth.sin(age*0.75F-4.50F)*0.40F-HPRE*0.18F;
        float SE_R11 = Math.max(Curve.ease(ht, 26.2F,0F, 32.2F,1F, 63.2F,1F, 73.2F,0F), Curve.ease(jt, 16.2F,0F, 20.2F,1F, 33.2F,1F, 38.2F,0F));
        float SW_R11 = SE_R11*Mth.sin(age*0.75F-4.80F)*0.37F-HPRE*0.17F;
        float QR = Curve.ease(qt, 0F,0F, 5F,1F, 6F,1F, 7F,0F);
        float QD = Curve.ease(qt, 6F,0F, 8F,1.15F, 9F,1F, 12F,1F, 18F,0F);
        float QSQ = Curve.ease(qt, 8F,0F, 9F,1F, 12F,0F);
        float QA = Math.max(QR, QD);
        float JV = Curve.ease(jt, 0F,0F, 4F,1F, 34F,1F, 40F,0F);
        float JS = Curve.ease(jt, 10F,0F, 12F,1F, 28F,1F, 30F,0F);
        float AW = Curve.ease(at, 0F,0F, 14F,1F, 16F,1F, 17F,0F);
        float AS = Curve.ease(at, 16F,0F, 18F,1F, 30F,1F, 38F,0F);
        float AP = Math.max(0.0F, Mth.sin((at-16.0F)*2.1F))*AS;
        float CVA = Mth.sin(age*2.6F)*Curve.ease(cv, 0F,0F, 2F,1F, 10F,0F);
        float HK = Mth.sin(age*3.1F)*hurt;
        float SHK = Mth.sin(age*1.7F)*GS+CVA*0.4F+HK*0.5F;
        float THR = Curve.ease(dth, 0F,0F, 0.04F,1F, 0.4F,1F, 0.55F,0F);
        float LIMP = Math.min(1.0F, Math.max(0.0F, dth*1.6F-0.4F));
        float SNIFF = Mth.sin(age*0.9F)*Math.max(0.0F, Mth.sin(age*0.07F));
        float OPEN = Math.min(1.35F, TS*0.85F+BO*1.25F+RR*1.1F+AS*0.9F+hold*0.35F+dth*0.5F+THR*Math.abs(Mth.sin(age*2.6F))*0.6F+TR*0.12F+EC*0.75F+QR*0.5F+GT*0.7F+EV*0.6F+Math.abs(CVA)*0.4F+hurt*0.55F+AW*0.15F+Math.abs(SW_H)*0.35F);
        float RAISE = (1.0F-TR)*(1.0F-LIMP);
        float WIG = (0.05F+0.17F*walk)*(1.0F-TR)*(1.0F-U);
        float SWAY = Mth.sin(age*0.75F+1.57F)*SE_H;
        this.body.y = 18.5F+U*78.0F+TR*46.0F+EUP*60.0F-EV*6.0F-JV*4.0F+LIMP*1.0F;
        this.body.yRot = Mth.sin(age*0.04F)*0.05F+SWAY*0.35F;
        this.body.xRot = -JV*1.25F;
        this.body.zRot = SHK*0.25F+Mth.sin(age*2.9F)*RR*0.04F;
        this.f0.xRot = (-1.05F+Mth.sin(age*0.06F)*0.04F-TW*0.15F-BW*0.3F+BL*0.2F-RR*0.55F-QR*0.6F+QD*0.8F-AW*0.25F+AS*0.1F+DR*-0.3F+DN*1.85F-EV*0.5F+EC*0.52F+GT*-0.3F-hurt*0.35F+HW*0.35F-HS*0.15F+THR*Mth.sin(age*1.9F)*0.35F+Mth.sin(trv*1.47F)*0.04F*walk)*RAISE-TR*1.57F+LIMP*0.75F+fz*-0.08F;
        this.f0.yRot = sdy*QA+Mth.sin(age*0.05F)*0.08F*(1.0F-TR)+SHK*0.15F+Mth.sin(age*1.7F-0.6F)*GS*0.3F+GT*0.6F+Mth.sin(age*1.3F)*EV*0.3F+Mth.sin(age*0.75F-1.2F+1.57F)*SE_F0*0.25F;
        this.f1.xRot = (-0.05F-TW*0.25F-BW*0.45F+BL*0.25F-RR*0.35F+QD*0.25F-AW*0.1F+DN*0.2F-EV*0.3F+HK*0.15F)*RAISE+LIMP*0.1F;
        this.f1.yRot = Mth.sin(age*0.07F+0.8F)*0.1F*(1.0F-TR)+SHK*0.3F+Mth.sin(age*1.3F+1.0F)*EV*0.4F+Mth.sin(age*0.75F-0.9F+1.57F)*SE_F1*0.2F;
        this.f2.xRot = (0.3F+TW*0.35F+BW*0.55F+BL*0.05F-RR*0.25F+QD*0.2F+DN*0.3F+EC*0.15F-HK*0.1F)*RAISE;
        this.f2.yRot = Mth.sin(age*0.09F+1.6F)*0.08F*(1.0F-TR)+SHK*0.3F+Mth.sin(age*1.3F+2.0F)*EV*0.35F+Mth.sin(age*0.75F-0.6F+1.57F)*SE_F2*0.18F;
        this.f0.zRot = SW_F0;
        this.f1.zRot = SW_F1-SW_F0;
        this.f2.zRot = SW_F2-SW_F1;
        this.f3.zRot = SW_F3-SW_F2;
        this.f3.yRot = Mth.sin(age*0.75F-0.3F+1.57F)*SE_F3*0.15F;
        this.f3.xRot = (0.4F-TW*0.25F-BW*0.2F+BL*0.12F-RR*0.25F+QD*0.15F+DN*0.2F+EC*0.1F+AS*0.15F)*RAISE;
        this.head.xRot = (0.45F+Mth.sin(age*0.1F)*0.04F+SNIFF*0.06F-TW*0.4F+TS*0.2F-TK*0.45F-BW*0.45F+BL*0.25F-RR*0.6F+QD*0.3F-AW*0.4F+AS*0.2F+AP*0.3F+GT*-0.9F-hurt*0.4F)*RAISE;
        this.head.yRot = SHK*0.55F+Mth.sin(age*0.13F)*0.12F+Mth.sin(age*0.47F)*0.05F+Mth.sin(age*2.2F)*BT*0.4F+Mth.sin(age*2.7F)*RR*0.06F;
        this.head.zRot = Mth.sin(age*1.7F)*GS*0.9F+Mth.sin(age*2.2F+0.7F)*BT*0.25F+HK*0.3F+SW_H-SW_F3+Mth.sin(age*1.2F)*HFL*0.45F;
        this.head.xScale = 1.0F+TW*0.1F+AW*0.2F+Mth.sin(age*0.15F)*0.02F;
        this.head.yScale = 1.0F+AW*0.25F+Mth.sin(age*0.6F)*AS*0.05F-ESQ*0.18F-QSQ*0.2F+Mth.sin(age*0.15F)*0.025F;
        this.jawU.xRot = -OPEN*0.42F+TW*0.04F+Mth.sin(age*3.0F)*(RR+BW)*0.04F;
        this.jawL.xRot = OPEN*0.85F-TW*0.06F+Mth.sin(age*2.8F)*(RR+BW)*0.08F;
        this.jawU.zScale = 1.0F-TW*0.18F+TS*0.05F;
        this.jawL.zScale = 1.0F-TW*0.18F+TS*0.05F;
        this.tongue.zScale = 1.0F;
        this.tongue.yScale = 0.06F+TS*3.0F+RR*0.3F+THR*0.4F;
        this.tg0.xRot = Mth.sin(age*0.9F-0.0F)*0.25F*(TS+RR+THR)+TS*0.03F;
        this.tg1.xRot = Mth.sin(age*0.9F-0.9F)*0.25F*(TS+RR+THR)+TS*0.03F;
        this.tg2.xRot = Mth.sin(age*0.9F-1.8F)*0.25F*(TS+RR+THR)+TS*0.03F;
        this.tg3.xRot = Mth.sin(age*0.9F-2.7F)*0.25F*(TS+RR+THR)+TS*0.03F;
        this.tg4.xRot = Mth.sin(age*0.9F-3.6F)*0.25F*(TS+RR+THR)+TS*0.03F;
        this.eyeA.yRot = Mth.sin(age*0.07F)*0.5F+HK*0.3F;
        this.eyeA.xRot = Mth.sin(age*0.05F+1.0F)*0.2F-OPEN*0.15F;
        this.eyeB.yRot = Mth.sin(age*0.09F+2.0F)*0.5F-HK*0.3F;
        this.eyeB.xRot = Mth.sin(age*0.04F)*0.25F-OPEN*0.15F;
        this.r0.yRot = Mth.sin(age*0.03F+trv*0.733F-0.00F)*WIG+Mth.sin(age*2.3F-0.0F)*hurt*0.3F+Mth.sin(age*1.4F-0.0F)*(BL*0.22F+EC*0.25F+QD*0.12F)+Mth.sin(age*0.75F-1.50F+1.57F)*SE_R0*0.12F+Mth.sin(age*1.2F-0.0F)*(GS*0.18F+RR*0.08F)+Mth.sin(age*1.5F-0.0F)*THR*0.4F+LIMP*0.42F+Math.abs(CVA)*Mth.sin(age*1.9F+0F)*0.2F;
        this.r0.xRot = JV*0.2F;
        this.r0.zRot = SW_R0;
        this.r1.yRot = Mth.sin(age*0.03F+trv*0.733F-0.55F)*WIG+Mth.sin(age*2.3F-0.8F)*hurt*0.3F+Mth.sin(age*1.4F-0.6F)*(BL*0.22F+EC*0.25F+QD*0.12F)+Mth.sin(age*0.75F-1.80F+1.57F)*SE_R1*0.12F+Mth.sin(age*1.2F-0.7F)*(GS*0.18F+RR*0.08F)+Mth.sin(age*1.5F-0.7F)*THR*0.4F+LIMP*0.42F+Math.abs(CVA)*Mth.sin(age*1.9F+1F)*0.2F;
        this.r1.xRot = JV*0.2F;
        this.r1.zRot = SW_R1-SW_R0;
        this.r2.yRot = Mth.sin(age*0.03F+trv*0.733F-1.10F)*WIG+Mth.sin(age*2.3F-1.6F)*hurt*0.3F+Mth.sin(age*1.4F-1.2F)*(BL*0.22F+EC*0.25F+QD*0.12F)+Mth.sin(age*0.75F-2.10F+1.57F)*SE_R2*0.12F+Mth.sin(age*1.2F-1.4F)*(GS*0.18F+RR*0.08F)+Mth.sin(age*1.5F-1.4F)*THR*0.4F+LIMP*0.42F+Math.abs(CVA)*Mth.sin(age*1.9F+2F)*0.2F;
        this.r2.xRot = JV*0.2F;
        this.r2.zRot = SW_R2-SW_R1;
        this.r3.yRot = Mth.sin(age*0.03F+trv*0.733F-1.65F)*WIG+Mth.sin(age*2.3F-2.4F)*hurt*0.3F+Mth.sin(age*1.4F-1.8F)*(BL*0.22F+EC*0.25F+QD*0.12F)+Mth.sin(age*0.75F-2.40F+1.57F)*SE_R3*0.12F+Mth.sin(age*1.2F-2.1F)*(GS*0.18F+RR*0.08F)+Mth.sin(age*1.5F-2.1F)*THR*0.4F+LIMP*0.42F+Math.abs(CVA)*Mth.sin(age*1.9F+3F)*0.2F;
        this.r3.xRot = JV*0.2F;
        this.r3.zRot = SW_R3-SW_R2;
        this.r4.yRot = Mth.sin(age*0.03F+trv*0.733F-2.20F)*WIG+Mth.sin(age*2.3F-3.2F)*hurt*0.3F+Mth.sin(age*1.4F-2.4F)*(BL*0.22F+EC*0.25F+QD*0.12F)+Mth.sin(age*0.75F-2.70F+1.57F)*SE_R4*0.12F+Mth.sin(age*1.2F-2.8F)*(GS*0.18F+RR*0.08F)+Mth.sin(age*1.5F-2.8F)*THR*0.4F+LIMP*0.42F+Math.abs(CVA)*Mth.sin(age*1.9F+4F)*0.2F;
        this.r4.xRot = JV*0.2F;
        this.r4.zRot = SW_R4-SW_R3;
        this.r5.yRot = Mth.sin(age*0.03F+trv*0.733F-2.75F)*WIG+Mth.sin(age*2.3F-4.0F)*hurt*0.3F+Mth.sin(age*1.4F-3.0F)*(BL*0.22F+EC*0.25F+QD*0.12F)+Mth.sin(age*0.75F-3.00F+1.57F)*SE_R5*0.12F+Mth.sin(age*1.2F-3.5F)*(GS*0.18F+RR*0.08F)+Mth.sin(age*1.5F-3.5F)*THR*0.4F+LIMP*0.42F+Math.abs(CVA)*Mth.sin(age*1.9F+5F)*0.2F;
        this.r5.xRot = JV*0.2F;
        this.r5.zRot = SW_R5-SW_R4;
        this.r6.yRot = Mth.sin(age*0.03F+trv*0.733F-3.30F)*WIG+Mth.sin(age*2.3F-4.8F)*hurt*0.3F+Mth.sin(age*1.4F-3.6F)*(BL*0.22F+EC*0.25F+QD*0.12F)+Mth.sin(age*0.75F-3.30F+1.57F)*SE_R6*0.12F+Mth.sin(age*1.2F-4.2F)*(GS*0.18F+RR*0.08F)+Mth.sin(age*1.5F-4.2F)*THR*0.4F+LIMP*0.42F+Math.abs(CVA)*Mth.sin(age*1.9F+6F)*0.2F;
        this.r6.xRot = JV*-0.12F;
        this.r6.zRot = SW_R6-SW_R5;
        this.r7.yRot = Mth.sin(age*0.03F+trv*0.733F-3.85F)*WIG+Mth.sin(age*2.3F-5.6F)*hurt*0.3F+Mth.sin(age*1.4F-4.2F)*(BL*0.22F+EC*0.25F+QD*0.12F)+Mth.sin(age*0.75F-3.60F+1.57F)*SE_R7*0.12F+Mth.sin(age*1.2F-4.9F)*(GS*0.18F+RR*0.08F)+Mth.sin(age*1.5F-4.9F)*THR*0.4F+LIMP*0.42F+Math.abs(CVA)*Mth.sin(age*1.9F+7F)*0.2F;
        this.r7.xRot = JV*-0.12F;
        this.r7.zRot = SW_R7-SW_R6;
        this.r8.yRot = Mth.sin(age*0.03F+trv*0.733F-4.40F)*WIG+Mth.sin(age*2.3F-6.4F)*hurt*0.3F+Mth.sin(age*1.4F-4.8F)*(BL*0.22F+EC*0.25F+QD*0.12F)+Mth.sin(age*0.75F-3.90F+1.57F)*SE_R8*0.12F+Mth.sin(age*1.2F-5.6F)*(GS*0.18F+RR*0.08F)+Mth.sin(age*1.5F-5.6F)*THR*0.4F+LIMP*0.42F+Math.abs(CVA)*Mth.sin(age*1.9F+8F)*0.2F;
        this.r8.xRot = JV*-0.12F;
        this.r8.zRot = SW_R8-SW_R7;
        this.r9.yRot = Mth.sin(age*0.03F+trv*0.733F-4.95F)*WIG+Mth.sin(age*2.3F-7.2F)*hurt*0.3F+Mth.sin(age*1.4F-5.4F)*(BL*0.22F+EC*0.25F+QD*0.12F)+Mth.sin(age*0.75F-4.20F+1.57F)*SE_R9*0.12F+Mth.sin(age*1.2F-6.3F)*(GS*0.18F+RR*0.08F)+Mth.sin(age*1.5F-6.3F)*THR*0.4F+LIMP*0.42F+Math.abs(CVA)*Mth.sin(age*1.9F+9F)*0.2F;
        this.r9.xRot = JV*-0.12F;
        this.r9.zRot = SW_R9-SW_R8;
        this.r10.yRot = Mth.sin(age*0.03F+trv*0.733F-5.50F)*WIG+Mth.sin(age*2.3F-8.0F)*hurt*0.3F+Mth.sin(age*1.4F-6.0F)*(BL*0.22F+EC*0.25F+QD*0.12F)+Mth.sin(age*0.75F-4.50F+1.57F)*SE_R10*0.12F+Mth.sin(age*1.2F-7.0F)*(GS*0.18F+RR*0.08F)+Mth.sin(age*1.5F-7.0F)*THR*0.4F+LIMP*0.42F+Math.abs(CVA)*Mth.sin(age*1.9F+10F)*0.2F;
        this.r10.xRot = JV*-0.12F;
        this.r10.zRot = SW_R10-SW_R9;
        this.r11.yRot = Mth.sin(age*0.03F+trv*0.733F-6.05F)*WIG+Mth.sin(age*2.3F-8.8F)*hurt*0.3F+Mth.sin(age*1.4F-6.6F)*(BL*0.22F+EC*0.25F+QD*0.12F)+Mth.sin(age*0.75F-4.80F+1.57F)*SE_R11*0.12F+Mth.sin(age*1.2F-7.7F)*(GS*0.18F+RR*0.08F)+Mth.sin(age*1.5F-7.7F)*THR*0.4F+LIMP*0.42F+Math.abs(CVA)*Mth.sin(age*1.9F+11F)*0.2F;
        this.r11.xRot = JV*-0.12F;
        this.r11.zRot = SW_R11-SW_R10;
        this.hr0l.zRot = -0.6F-HF*0.7F-Math.abs(SW_R0)*0.7F+Mth.sin(age*0.2F+0.0F)*0.08F+Mth.sin(age*2.5F+0F)*HF*0.12F+U*0.5F;
        this.hr0r.zRot = 0.6F+HF*0.7F+Math.abs(SW_R0)*0.7F-Mth.sin(age*0.2F+0.0F)*0.08F-Mth.sin(age*2.5F+2F)*HF*0.12F-U*0.5F;
        this.hr0l.yScale = 1.0F+HF*0.6F+Math.abs(SW_R0)*0.5F-LIMP*0.3F;
        this.hr0r.yScale = 1.0F+HF*0.6F+Math.abs(SW_R0)*0.5F-LIMP*0.3F;
        this.hr1l.zRot = -0.6F-HF*0.7F-Math.abs(SW_R1)*0.7F+Mth.sin(age*0.2F+1.3F)*0.08F+Mth.sin(age*2.5F+1F)*HF*0.12F+U*0.5F;
        this.hr1r.zRot = 0.6F+HF*0.7F+Math.abs(SW_R1)*0.7F-Mth.sin(age*0.2F+0.9F)*0.08F-Mth.sin(age*2.5F+3F)*HF*0.12F-U*0.5F;
        this.hr1l.yScale = 1.0F+HF*0.6F+Math.abs(SW_R1)*0.5F-LIMP*0.3F;
        this.hr1r.yScale = 1.0F+HF*0.6F+Math.abs(SW_R1)*0.5F-LIMP*0.3F;
        this.hr2l.zRot = -0.6F-HF*0.7F-Math.abs(SW_R2)*0.7F+Mth.sin(age*0.2F+2.6F)*0.08F+Mth.sin(age*2.5F+2F)*HF*0.12F+U*0.5F;
        this.hr2r.zRot = 0.6F+HF*0.7F+Math.abs(SW_R2)*0.7F-Mth.sin(age*0.2F+1.8F)*0.08F-Mth.sin(age*2.5F+4F)*HF*0.12F-U*0.5F;
        this.hr2l.yScale = 1.0F+HF*0.6F+Math.abs(SW_R2)*0.5F-LIMP*0.3F;
        this.hr2r.yScale = 1.0F+HF*0.6F+Math.abs(SW_R2)*0.5F-LIMP*0.3F;
        this.hr3l.zRot = -0.6F-HF*0.7F-Math.abs(SW_R3)*0.7F+Mth.sin(age*0.2F+3.9F)*0.08F+Mth.sin(age*2.5F+3F)*HF*0.12F+U*0.5F;
        this.hr3r.zRot = 0.6F+HF*0.7F+Math.abs(SW_R3)*0.7F-Mth.sin(age*0.2F+2.7F)*0.08F-Mth.sin(age*2.5F+5F)*HF*0.12F-U*0.5F;
        this.hr3l.yScale = 1.0F+HF*0.6F+Math.abs(SW_R3)*0.5F-LIMP*0.3F;
        this.hr3r.yScale = 1.0F+HF*0.6F+Math.abs(SW_R3)*0.5F-LIMP*0.3F;
        this.hr4l.zRot = -0.6F-HF*0.7F-Math.abs(SW_R4)*0.7F+Mth.sin(age*0.2F+5.2F)*0.08F+Mth.sin(age*2.5F+4F)*HF*0.12F+U*0.5F;
        this.hr4r.zRot = 0.6F+HF*0.7F+Math.abs(SW_R4)*0.7F-Mth.sin(age*0.2F+3.6F)*0.08F-Mth.sin(age*2.5F+6F)*HF*0.12F-U*0.5F;
        this.hr4l.yScale = 1.0F+HF*0.6F+Math.abs(SW_R4)*0.5F-LIMP*0.3F;
        this.hr4r.yScale = 1.0F+HF*0.6F+Math.abs(SW_R4)*0.5F-LIMP*0.3F;
        this.hr5l.zRot = -0.6F-HF*0.7F-Math.abs(SW_R5)*0.7F+Mth.sin(age*0.2F+6.5F)*0.08F+Mth.sin(age*2.5F+5F)*HF*0.12F+U*0.5F;
        this.hr5r.zRot = 0.6F+HF*0.7F+Math.abs(SW_R5)*0.7F-Mth.sin(age*0.2F+4.5F)*0.08F-Mth.sin(age*2.5F+7F)*HF*0.12F-U*0.5F;
        this.hr5l.yScale = 1.0F+HF*0.6F+Math.abs(SW_R5)*0.5F-LIMP*0.3F;
        this.hr5r.yScale = 1.0F+HF*0.6F+Math.abs(SW_R5)*0.5F-LIMP*0.3F;
        this.hr6l.zRot = -0.6F-HF*0.7F-Math.abs(SW_R6)*0.7F+Mth.sin(age*0.2F+7.8F)*0.08F+Mth.sin(age*2.5F+6F)*HF*0.12F+U*0.5F;
        this.hr6r.zRot = 0.6F+HF*0.7F+Math.abs(SW_R6)*0.7F-Mth.sin(age*0.2F+5.4F)*0.08F-Mth.sin(age*2.5F+8F)*HF*0.12F-U*0.5F;
        this.hr6l.yScale = 1.0F+HF*0.6F+Math.abs(SW_R6)*0.5F-LIMP*0.3F;
        this.hr6r.yScale = 1.0F+HF*0.6F+Math.abs(SW_R6)*0.5F-LIMP*0.3F;
        this.hr7l.zRot = -0.6F-HF*0.7F-Math.abs(SW_R7)*0.7F+Mth.sin(age*0.2F+9.1F)*0.08F+Mth.sin(age*2.5F+7F)*HF*0.12F+U*0.5F;
        this.hr7r.zRot = 0.6F+HF*0.7F+Math.abs(SW_R7)*0.7F-Mth.sin(age*0.2F+6.3F)*0.08F-Mth.sin(age*2.5F+9F)*HF*0.12F-U*0.5F;
        this.hr7l.yScale = 1.0F+HF*0.6F+Math.abs(SW_R7)*0.5F-LIMP*0.3F;
        this.hr7r.yScale = 1.0F+HF*0.6F+Math.abs(SW_R7)*0.5F-LIMP*0.3F;
        this.hr8l.zRot = -0.6F-HF*0.7F-Math.abs(SW_R8)*0.7F+Mth.sin(age*0.2F+10.4F)*0.08F+Mth.sin(age*2.5F+8F)*HF*0.12F+U*0.5F;
        this.hr8r.zRot = 0.6F+HF*0.7F+Math.abs(SW_R8)*0.7F-Mth.sin(age*0.2F+7.2F)*0.08F-Mth.sin(age*2.5F+10F)*HF*0.12F-U*0.5F;
        this.hr8l.yScale = 1.0F+HF*0.6F+Math.abs(SW_R8)*0.5F-LIMP*0.3F;
        this.hr8r.yScale = 1.0F+HF*0.6F+Math.abs(SW_R8)*0.5F-LIMP*0.3F;
        this.hr9l.zRot = -0.6F-HF*0.7F-Math.abs(SW_R9)*0.7F+Mth.sin(age*0.2F+11.7F)*0.08F+Mth.sin(age*2.5F+9F)*HF*0.12F+U*0.5F;
        this.hr9r.zRot = 0.6F+HF*0.7F+Math.abs(SW_R9)*0.7F-Mth.sin(age*0.2F+8.1F)*0.08F-Mth.sin(age*2.5F+11F)*HF*0.12F-U*0.5F;
        this.hr9l.yScale = 1.0F+HF*0.6F+Math.abs(SW_R9)*0.5F-LIMP*0.3F;
        this.hr9r.yScale = 1.0F+HF*0.6F+Math.abs(SW_R9)*0.5F-LIMP*0.3F;
        this.hr10l.zRot = -0.6F-HF*0.7F-Math.abs(SW_R10)*0.7F+Mth.sin(age*0.2F+13.0F)*0.08F+Mth.sin(age*2.5F+10F)*HF*0.12F+U*0.5F;
        this.hr10r.zRot = 0.6F+HF*0.7F+Math.abs(SW_R10)*0.7F-Mth.sin(age*0.2F+9.0F)*0.08F-Mth.sin(age*2.5F+12F)*HF*0.12F-U*0.5F;
        this.hr10l.yScale = 1.0F+HF*0.6F+Math.abs(SW_R10)*0.5F-LIMP*0.3F;
        this.hr10r.yScale = 1.0F+HF*0.6F+Math.abs(SW_R10)*0.5F-LIMP*0.3F;
        this.hr11l.zRot = -0.6F-HF*0.7F-Math.abs(SW_R11)*0.7F+Mth.sin(age*0.2F+14.3F)*0.08F+Mth.sin(age*2.5F+11F)*HF*0.12F+U*0.5F;
        this.hr11r.zRot = 0.6F+HF*0.7F+Math.abs(SW_R11)*0.7F-Mth.sin(age*0.2F+9.9F)*0.08F-Mth.sin(age*2.5F+13F)*HF*0.12F-U*0.5F;
        this.hr11l.yScale = 1.0F+HF*0.6F+Math.abs(SW_R11)*0.5F-LIMP*0.3F;
        this.hr11r.yScale = 1.0F+HF*0.6F+Math.abs(SW_R11)*0.5F-LIMP*0.3F;
        this.hf0l.zRot = -0.6F-HF*0.7F-Math.abs(SW_F0)*0.7F+Mth.sin(age*0.2F+15.6F)*0.08F+Mth.sin(age*2.5F+12F)*HF*0.12F+U*0.5F;
        this.hf0r.zRot = 0.6F+HF*0.7F+Math.abs(SW_F0)*0.7F-Mth.sin(age*0.2F+10.8F)*0.08F-Mth.sin(age*2.5F+14F)*HF*0.12F-U*0.5F;
        this.hf0l.yScale = 1.0F+HF*0.6F+Math.abs(SW_F0)*0.5F-LIMP*0.3F;
        this.hf0r.yScale = 1.0F+HF*0.6F+Math.abs(SW_F0)*0.5F-LIMP*0.3F;
        this.hf1l.zRot = -0.6F-HF*0.7F-Math.abs(SW_F1)*0.7F+Mth.sin(age*0.2F+16.9F)*0.08F+Mth.sin(age*2.5F+13F)*HF*0.12F+U*0.5F;
        this.hf1r.zRot = 0.6F+HF*0.7F+Math.abs(SW_F1)*0.7F-Mth.sin(age*0.2F+11.7F)*0.08F-Mth.sin(age*2.5F+15F)*HF*0.12F-U*0.5F;
        this.hf1l.yScale = 1.0F+HF*0.6F+Math.abs(SW_F1)*0.5F-LIMP*0.3F;
        this.hf1r.yScale = 1.0F+HF*0.6F+Math.abs(SW_F1)*0.5F-LIMP*0.3F;
        this.hf2l.zRot = -0.6F-HF*0.7F-Math.abs(SW_F2)*0.7F+Mth.sin(age*0.2F+18.2F)*0.08F+Mth.sin(age*2.5F+14F)*HF*0.12F+U*0.5F;
        this.hf2r.zRot = 0.6F+HF*0.7F+Math.abs(SW_F2)*0.7F-Mth.sin(age*0.2F+12.6F)*0.08F-Mth.sin(age*2.5F+16F)*HF*0.12F-U*0.5F;
        this.hf2l.yScale = 1.0F+HF*0.6F+Math.abs(SW_F2)*0.5F-LIMP*0.3F;
        this.hf2r.yScale = 1.0F+HF*0.6F+Math.abs(SW_F2)*0.5F-LIMP*0.3F;
        this.hf3l.zRot = -0.6F-HF*0.7F-Math.abs(SW_F3)*0.7F+Mth.sin(age*0.2F+19.5F)*0.08F+Mth.sin(age*2.5F+15F)*HF*0.12F+U*0.5F;
        this.hf3r.zRot = 0.6F+HF*0.7F+Math.abs(SW_F3)*0.7F-Mth.sin(age*0.2F+13.5F)*0.08F-Mth.sin(age*2.5F+17F)*HF*0.12F-U*0.5F;
        this.hf3l.yScale = 1.0F+HF*0.6F+Math.abs(SW_F3)*0.5F-LIMP*0.3F;
        this.hf3r.yScale = 1.0F+HF*0.6F+Math.abs(SW_F3)*0.5F-LIMP*0.3F;
        this.hhdl.zRot = -0.6F-HF*0.7F-Math.abs(SW_H)*0.7F+Mth.sin(age*0.2F+20.8F)*0.08F+Mth.sin(age*2.5F+16F)*HF*0.12F+U*0.5F;
        this.hhdr.zRot = 0.6F+HF*0.7F+Math.abs(SW_H)*0.7F-Mth.sin(age*0.2F+14.4F)*0.08F-Mth.sin(age*2.5F+18F)*HF*0.12F-U*0.5F;
        this.hhdl.yScale = 1.0F+HF*0.6F+Math.abs(SW_H)*0.5F-LIMP*0.3F;
        this.hhdr.yScale = 1.0F+HF*0.6F+Math.abs(SW_H)*0.5F-LIMP*0.3F;
    }

    @Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        this.root.render(matrices, vertices, light, overlay, color);
    }
}
