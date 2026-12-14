package com.example.encroach.client.model;

import com.example.encroach.entity.infected.land.CorpseGluttonEntity;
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
 * 지키닌키(탐식자, corpse_glutton) 모델 (텍스처 64x128).
 * createBodyLayer() — 모양·텍스처 좌표는 원본 그대로(수정 없음). setupAnim 끝에 지키닌키 동작(덮치기·벽 타기·벽 넘기·벽에서 덮치기·기괴한 고개 꺾임·질주 중 거꾸로 머리)을 덧붙이고, 할퀴기 2타를 19틱으로 옮김.
 * Blockbench 에서 "Java Entity (Mojang mappings)"로 내보낸 코드의 createBodyLayer() 로
 * 교체할 수 있습니다. 부위 이름을 똑같이 맞추면 아래 애니메이션(setupAnim)도 그대로 작동합니다.
 */
public class CorpseGluttonModel extends EntityModel<CorpseGluttonEntity> {
    private final ModelPart root;
    private final ModelPart hips;
    private final ModelPart legl0;
    private final ModelPart legl1;
    private final ModelPart footl;
    private final ModelPart legr0;
    private final ModelPart legr1;
    private final ModelPart footr;
    private final ModelPart waist;
    private final ModelPart belly;
    private final ModelPart ribl;
    private final ModelPart ribr;
    private final ModelPart chest;
    private final ModelPart neck0;
    private final ModelPart neck1;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart tongue0;
    private final ModelPart tongue1;
    private final ModelPart thd0;
    private final ModelPart thd1;
    private final ModelPart shl;
    private final ModelPart arml0;
    private final ModelPart arml1;
    private final ModelPart handl;
    private final ModelPart fgl0;
    private final ModelPart fgl0t;
    private final ModelPart fgl1;
    private final ModelPart fgl1t;
    private final ModelPart sockl;
    private final ModelPart shr;
    private final ModelPart armr0;
    private final ModelPart armr1;
    private final ModelPart handr;
    private final ModelPart fgr0;
    private final ModelPart fgr0t;
    private final ModelPart fgr1;
    private final ModelPart fgr1t;
    private final ModelPart sockr;
    private final ModelPart carc;
    private final ModelPart cmeat;
    private final ModelPart chalf;
    private final ModelPart cbone;
    private final ModelPart tsh0;
    private final ModelPart tsh1;
    private final ModelPart tbk00;
    private final ModelPart tbk01;
    private final ModelPart tbk02;
    private final ModelPart tbk03;
    private final ModelPart tbk04;
    private final ModelPart tbk10;
    private final ModelPart tbk11;
    private final ModelPart tbk12;
    private final ModelPart tbk13;
    private final ModelPart tbk14;

    public CorpseGluttonModel(ModelPart root) {
        this.root = root;
        this.hips = root.getChild("hips");
        this.legl0 = this.hips.getChild("legl_0");
        this.legl1 = this.legl0.getChild("legl_1");
        this.footl = this.legl1.getChild("footl");
        this.legr0 = this.hips.getChild("legr_0");
        this.legr1 = this.legr0.getChild("legr_1");
        this.footr = this.legr1.getChild("footr");
        this.waist = this.hips.getChild("waist");
        this.belly = this.waist.getChild("belly");
        this.ribl = this.belly.getChild("ribl");
        this.ribr = this.belly.getChild("ribr");
        this.chest = this.waist.getChild("chest");
        this.neck0 = this.chest.getChild("neck_0");
        this.neck1 = this.neck0.getChild("neck_1");
        this.head = this.neck1.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.tongue0 = this.jaw.getChild("tongue_0");
        this.tongue1 = this.tongue0.getChild("tongue_1");
        this.thd0 = this.head.getChild("thd_0");
        this.thd1 = this.thd0.getChild("thd_1");
        this.shl = this.chest.getChild("shl");
        this.arml0 = this.shl.getChild("arml_0");
        this.arml1 = this.arml0.getChild("arml_1");
        this.handl = this.arml1.getChild("handl");
        this.fgl0 = this.handl.getChild("fgl0");
        this.fgl0t = this.fgl0.getChild("fgl0t");
        this.fgl1 = this.handl.getChild("fgl1");
        this.fgl1t = this.fgl1.getChild("fgl1t");
        this.sockl = this.handl.getChild("sockl");
        this.shr = this.chest.getChild("shr");
        this.armr0 = this.shr.getChild("armr_0");
        this.armr1 = this.armr0.getChild("armr_1");
        this.handr = this.armr1.getChild("handr");
        this.fgr0 = this.handr.getChild("fgr0");
        this.fgr0t = this.fgr0.getChild("fgr0t");
        this.fgr1 = this.handr.getChild("fgr1");
        this.fgr1t = this.fgr1.getChild("fgr1t");
        this.sockr = this.handr.getChild("sockr");
        this.carc = this.sockr.getChild("carc");
        this.cmeat = this.carc.getChild("cmeat");
        this.chalf = this.carc.getChild("chalf");
        this.cbone = this.carc.getChild("cbone");
        this.tsh0 = this.shr.getChild("tsh_0");
        this.tsh1 = this.tsh0.getChild("tsh_1");
        this.tbk00 = this.chest.getChild("tbk0_0");
        this.tbk01 = this.tbk00.getChild("tbk0_1");
        this.tbk02 = this.tbk01.getChild("tbk0_2");
        this.tbk03 = this.tbk02.getChild("tbk0_3");
        this.tbk04 = this.tbk03.getChild("tbk0_4");
        this.tbk10 = this.chest.getChild("tbk1_0");
        this.tbk11 = this.tbk10.getChild("tbk1_1");
        this.tbk12 = this.tbk11.getChild("tbk1_2");
        this.tbk13 = this.tbk12.getChild("tbk1_3");
        this.tbk14 = this.tbk13.getChild("tbk1_4");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition r = modelData.getRoot();
        PartDefinition hipsData = r.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(0, 45).addBox(-3.6F, -1.6F, -2.1F, 7.2F, 3.2F, 4.2F),
                PartPose.offsetAndRotation(0.0F, 8.9F, 0.4F, 0.00F, 0.00F, 0.00F));
        PartDefinition legl0Data = hipsData.addOrReplaceChild("legl_0", CubeListBuilder.create().texOffs(0, 24).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 8.0F, 3.0F).texOffs(38, 77).addBox(0.6F, 3.0F, -1.9F, 1.4F, 1.6F, 0.8F),
                PartPose.offsetAndRotation(2.1F, 1.0F, 0.0F, -0.45F, 0.00F, 0.00F));
        PartDefinition legl1Data = legl0Data.addOrReplaceChild("legl_1", CubeListBuilder.create().texOffs(24, 24).addBox(-1.2F, -0.5F, -1.2F, 2.4F, 8.0F, 2.4F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition footlData = legl1Data.addOrReplaceChild("footl", CubeListBuilder.create().texOffs(12, 52).addBox(-1.4F, -0.6F, -4.2F, 2.8F, 1.2F, 5.2F).texOffs(2, 79).addBox(-1.4F, -0.4F, -5.2F, 1.0F, 1.0F, 1.2F).texOffs(6, 79).addBox(0.4F, -0.4F, -5.2F, 1.0F, 1.0F, 1.2F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, -0.15F, 0.00F, 0.00F));
        PartDefinition legr0Data = hipsData.addOrReplaceChild("legr_0", CubeListBuilder.create().texOffs(12, 24).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offsetAndRotation(-2.1F, 1.0F, 0.0F, -0.45F, 0.00F, 0.00F));
        PartDefinition legr1Data = legr0Data.addOrReplaceChild("legr_1", CubeListBuilder.create().texOffs(32, 24).addBox(-1.2F, -0.5F, -1.2F, 2.4F, 8.0F, 2.4F).texOffs(8, 77).addBox(-1.6F, 1.0F, -1.5F, 1.2F, 2.2F, 0.6F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition footrData = legr1Data.addOrReplaceChild("footr", CubeListBuilder.create().texOffs(26, 52).addBox(-1.4F, -0.6F, -4.2F, 2.8F, 1.2F, 5.2F).texOffs(10, 79).addBox(-1.4F, -0.4F, -5.2F, 1.0F, 1.0F, 1.2F).texOffs(14, 79).addBox(0.4F, -0.4F, -5.2F, 1.0F, 1.0F, 1.2F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, -0.15F, 0.00F, 0.00F));
        PartDefinition waistData = hipsData.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(40, 24).addBox(-3.1F, -6.2F, -1.8F, 6.2F, 6.4F, 3.8F).texOffs(36, 83).addBox(-0.5F, -5.5F, 1.8F, 1.0F, 0.9F, 0.8F).texOffs(38, 83).addBox(-0.5F, -3.6F, 1.8F, 1.0F, 0.9F, 0.8F).texOffs(40, 83).addBox(-0.5F, -1.7F, 1.8F, 1.0F, 0.9F, 0.8F).texOffs(24, 73).addBox(-3.5F, -4.0F, 0.2F, 0.6F, 2.4F, 1.4F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.45F, 0.00F, 0.00F));
        PartDefinition bellyData = waistData.addOrReplaceChild("belly", CubeListBuilder.create().texOffs(40, 35).addBox(-3.2F, -3.0F, -1.7F, 6.4F, 6.2F, 2.4F),
                PartPose.offsetAndRotation(0.0F, -3.0F, -1.6F, 0.00F, 0.00F, 0.00F));
        PartDefinition riblData = bellyData.addOrReplaceChild("ribl", CubeListBuilder.create().texOffs(40, 52).addBox(-2.8F, -2.8F, -0.6F, 2.8F, 5.6F, 0.6F).texOffs(30, 79).addBox(-3.0F, -2.6F, -1.5F, 3.2F, 1.0F, 1.0F).texOffs(38, 79).addBox(-3.0F, -1.0F, -1.5F, 3.2F, 1.0F, 1.0F).texOffs(46, 79).addBox(-3.0F, 0.6F, -1.5F, 3.2F, 1.0F, 1.0F).texOffs(54, 79).addBox(-3.0F, 2.0F, -1.5F, 3.2F, 1.0F, 1.0F).texOffs(0, 81).addBox(-3.8F, -1.8F, -1.3F, 1.0F, 1.0F, 1.0F).texOffs(4, 81).addBox(-3.8F, -0.2F, -1.3F, 1.0F, 1.0F, 1.0F).texOffs(8, 81).addBox(-3.8F, 1.3F, -1.3F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(2.8F, 0.0F, -1.6F, 0.00F, 0.00F, 0.00F));
        PartDefinition ribrData = bellyData.addOrReplaceChild("ribr", CubeListBuilder.create().texOffs(44, 52).addBox(0.0F, -2.8F, -0.6F, 2.8F, 5.6F, 0.6F).texOffs(12, 81).addBox(-0.2F, -1.8F, -1.5F, 3.2F, 1.0F, 1.0F).texOffs(20, 81).addBox(-0.2F, -0.2F, -1.5F, 3.2F, 1.0F, 1.0F).texOffs(28, 81).addBox(-0.2F, 1.3F, -1.5F, 3.2F, 1.0F, 1.0F).texOffs(36, 81).addBox(2.8F, -2.6F, -1.3F, 1.0F, 1.0F, 1.0F).texOffs(40, 81).addBox(2.8F, -1.0F, -1.3F, 1.0F, 1.0F, 1.0F).texOffs(44, 81).addBox(2.8F, 0.6F, -1.3F, 1.0F, 1.0F, 1.0F).texOffs(48, 81).addBox(2.8F, 2.0F, -1.3F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-2.8F, 0.0F, -1.6F, 0.00F, 0.00F, 0.00F));
        PartDefinition chestData = waistData.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(28, 0).addBox(-4.5F, -7.0F, -2.6F, 9.0F, 7.0F, 5.2F).texOffs(54, 63).addBox(-3.6F, -6.4F, 2.2F, 2.4F, 4.0F, 1.0F).texOffs(0, 68).addBox(1.2F, -6.4F, 2.2F, 2.4F, 4.0F, 1.0F).texOffs(52, 81).addBox(-0.5F, -6.3F, 2.4F, 1.0F, 1.0F, 1.0F).texOffs(56, 81).addBox(-0.5F, -4.6F, 2.4F, 1.0F, 1.0F, 1.0F).texOffs(60, 81).addBox(-0.5F, -2.9F, 2.4F, 1.0F, 1.0F, 1.0F).texOffs(0, 83).addBox(-0.5F, -1.2F, 2.4F, 1.0F, 1.0F, 1.0F).texOffs(4, 83).addBox(0.6F, -6.0F, -3.4F, 3.6F, 1.0F, 1.0F).texOffs(12, 83).addBox(0.6F, -4.6F, -3.4F, 3.6F, 1.0F, 1.0F).texOffs(20, 83).addBox(0.6F, -3.2F, -3.4F, 3.6F, 1.0F, 1.0F).texOffs(52, 68).addBox(0.4F, -5.6F, -3.0F, 1.4F, 3.6F, 0.6F).texOffs(18, 79).addBox(2.6F, -2.4F, -3.1F, 1.6F, 1.4F, 0.8F).texOffs(10, 77).addBox(-3.8F, -5.2F, -3.2F, 1.8F, 1.6F, 1.0F).texOffs(20, 79).addBox(1.4F, -3.4F, 2.9F, 1.8F, 1.4F, 0.8F),
                PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, 0.30F, 0.00F, 0.00F));
        PartDefinition neck0Data = chestData.addOrReplaceChild("neck_0", CubeListBuilder.create().texOffs(6, 68).addBox(-1.2F, -2.1F, -1.2F, 2.4F, 2.6F, 2.4F),
                PartPose.offsetAndRotation(0.0F, -7.0F, -0.6F, -0.35F, 0.00F, 0.00F));
        PartDefinition neck1Data = neck0Data.addOrReplaceChild("neck_1", CubeListBuilder.create().texOffs(32, 68).addBox(-1.1F, -2.1F, -1.1F, 2.2F, 2.6F, 2.2F),
                PartPose.offsetAndRotation(0.0F, -1.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition headData = neck1Data.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 13).addBox(-3.0F, -6.2F, -3.6F, 6.0F, 5.8F, 6.2F).texOffs(42, 83).addBox(-3.2F, -4.4F, -3.9F, 6.4F, 1.0F, 0.6F).texOffs(20, 58).addBox(-2.6F, -1.0F, -3.6F, 5.2F, 0.8F, 5.0F).texOffs(16, 63).addBox(-3.2F, -6.6F, -1.0F, 3.4F, 1.0F, 4.2F).texOffs(4, 77).addBox(1.2F, -6.9F, 0.2F, 1.6F, 1.2F, 1.8F).texOffs(40, 77).addBox(-2.6F, -5.0F, 2.4F, 1.4F, 1.6F, 0.8F).texOffs(18, 77).addBox(-2.7F, -1.2F, -3.8F, 1.1F, 1.5F, 1.0F).texOffs(22, 77).addBox(-1.4F, -1.2F, -3.8F, 1.1F, 1.5F, 1.0F).texOffs(26, 77).addBox(-0.2F, -1.2F, -3.8F, 1.1F, 1.5F, 1.0F).texOffs(30, 77).addBox(1.1F, -1.2F, -3.8F, 1.1F, 1.5F, 1.0F).texOffs(34, 77).addBox(2.0F, -1.2F, -3.8F, 1.1F, 1.5F, 1.0F).texOffs(58, 77).addBox(-3.1F, -1.1F, -2.5F, 0.8F, 1.3F, 1.0F).texOffs(60, 77).addBox(-3.1F, -1.1F, -1.2F, 0.8F, 1.3F, 1.0F).texOffs(62, 77).addBox(2.3F, -1.1F, -2.5F, 0.8F, 1.3F, 1.0F).texOffs(0, 79).addBox(2.3F, -1.1F, -1.2F, 0.8F, 1.3F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -1.6F, 0.0F, -0.35F, 0.00F, 0.00F));
        PartDefinition jawData = headData.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(22, 45).addBox(-2.8F, 0.0F, -5.2F, 5.6F, 1.6F, 5.4F).texOffs(42, 77).addBox(-2.4F, -1.3F, -5.1F, 1.1F, 1.4F, 1.0F).texOffs(46, 77).addBox(-1.1F, -1.3F, -5.1F, 1.1F, 1.4F, 1.0F).texOffs(50, 77).addBox(0.1F, -1.3F, -5.1F, 1.1F, 1.4F, 1.0F).texOffs(54, 77).addBox(1.3F, -1.3F, -5.1F, 1.1F, 1.4F, 1.0F).texOffs(22, 79).addBox(-2.8F, -1.2F, -3.8F, 0.8F, 1.2F, 1.0F).texOffs(24, 79).addBox(-2.8F, -1.2F, -2.5F, 0.8F, 1.2F, 1.0F).texOffs(26, 79).addBox(2.0F, -1.2F, -3.8F, 0.8F, 1.2F, 1.0F).texOffs(28, 79).addBox(2.0F, -1.2F, -2.5F, 0.8F, 1.2F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -0.6F, 1.8F, 0.25F, 0.00F, 0.00F));
        PartDefinition tongue0Data = jawData.addOrReplaceChild("tongue_0", CubeListBuilder.create().texOffs(20, 73).addBox(-0.8F, -0.5F, -0.5F, 1.6F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.4F, -2.5F, 0.50F, 0.00F, 0.00F));
        PartDefinition tongue1Data = tongue0Data.addOrReplaceChild("tongue_1", CubeListBuilder.create().texOffs(26, 73).addBox(-0.6F, -0.5F, -0.4F, 1.2F, 3.0F, 0.8F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition thd0Data = headData.addOrReplaceChild("thd_0", CubeListBuilder.create().texOffs(48, 68).addBox(-0.6F, -2.7F, -0.6F, 1.1F, 3.2F, 1.1F),
                PartPose.offsetAndRotation(1.8F, -6.6F, 1.0F, -0.50F, 0.00F, 0.60F));
        PartDefinition thd1Data = thd0Data.addOrReplaceChild("thd_1", CubeListBuilder.create().texOffs(54, 68).addBox(-0.5F, -2.7F, -0.5F, 1.0F, 3.2F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -2.2F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition shlData = chestData.addOrReplaceChild("shl", CubeListBuilder.create().texOffs(0, 58).addBox(-1.3F, -1.2F, -1.6F, 2.6F, 2.6F, 3.2F).texOffs(28, 83).addBox(-0.2F, -1.6F, -0.6F, 1.2F, 0.8F, 1.2F),
                PartPose.offsetAndRotation(4.4F, -6.0F, 0.2F, 0.00F, 0.00F, 0.00F));
        PartDefinition arml0Data = shlData.addOrReplaceChild("arml_0", CubeListBuilder.create().texOffs(24, 13).addBox(-1.3F, -0.5F, -1.3F, 2.6F, 9.0F, 2.6F).texOffs(28, 73).addBox(0.9F, 2.0F, -1.6F, 1.0F, 2.6F, 1.2F).texOffs(42, 83).addBox(1.0F, 2.4F, -0.6F, 0.9F, 0.8F, 0.9F),
                PartPose.offsetAndRotation(1.0F, 0.6F, 0.0F, 0.15F, 0.00F, -0.12F));
        PartDefinition arml1Data = arml0Data.addOrReplaceChild("arml_1", CubeListBuilder.create().texOffs(40, 13).addBox(-1.1F, -0.5F, -1.1F, 2.2F, 9.0F, 2.2F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition handlData = arml1Data.addOrReplaceChild("handl", CubeListBuilder.create().texOffs(38, 63).addBox(-1.4F, -0.3F, -1.2F, 2.8F, 2.8F, 2.4F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition fgl0Data = handlData.addOrReplaceChild("fgl0", CubeListBuilder.create().texOffs(58, 68).addBox(-1.3F, -0.3F, -0.5F, 1.0F, 3.2F, 1.0F).texOffs(0, 73).addBox(0.3F, -0.3F, -0.5F, 1.0F, 3.2F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.4F, -0.5F, 0.35F, 0.00F, 0.00F));
        PartDefinition fgl0tData = fgl0Data.addOrReplaceChild("fgl0t", CubeListBuilder.create().texOffs(32, 73).addBox(-1.3F, -0.2F, -0.5F, 1.0F, 2.8F, 1.0F).texOffs(36, 73).addBox(0.3F, -0.2F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.90F, 0.00F, 0.00F));
        PartDefinition fgl1Data = handlData.addOrReplaceChild("fgl1", CubeListBuilder.create().texOffs(4, 73).addBox(-0.5F, -0.3F, -0.5F, 1.0F, 3.2F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.4F, 0.7F, 0.35F, 0.00F, 0.00F));
        PartDefinition fgl1tData = fgl1Data.addOrReplaceChild("fgl1t", CubeListBuilder.create().texOffs(40, 73).addBox(-0.5F, -0.2F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.70F, 0.00F, 0.00F));
        PartDefinition socklData = handlData.addOrReplaceChild("sockl", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 2.6F, -1.4F, 0.00F, 0.00F, 0.00F));
        PartDefinition shrData = chestData.addOrReplaceChild("shr", CubeListBuilder.create().texOffs(10, 58).addBox(-1.3F, -1.2F, -1.6F, 2.6F, 2.6F, 3.2F).texOffs(32, 83).addBox(-1.0F, -1.6F, -0.6F, 1.2F, 0.8F, 1.2F).texOffs(14, 77).addBox(-1.6F, -1.9F, -1.0F, 1.8F, 1.0F, 1.6F),
                PartPose.offsetAndRotation(-4.4F, -6.0F, 0.2F, 0.00F, 0.00F, 0.00F));
        PartDefinition armr0Data = shrData.addOrReplaceChild("armr_0", CubeListBuilder.create().texOffs(32, 13).addBox(-1.3F, -0.5F, -1.3F, 2.6F, 9.0F, 2.6F),
                PartPose.offsetAndRotation(-1.0F, 0.6F, 0.0F, 0.15F, 0.00F, 0.12F));
        PartDefinition armr1Data = armr0Data.addOrReplaceChild("armr_1", CubeListBuilder.create().texOffs(48, 13).addBox(-1.1F, -0.5F, -1.1F, 2.2F, 9.0F, 2.2F).texOffs(0, 77).addBox(-1.9F, 3.0F, -0.8F, 1.0F, 1.4F, 1.8F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition handrData = armr1Data.addOrReplaceChild("handr", CubeListBuilder.create().texOffs(46, 63).addBox(-1.4F, -0.3F, -1.2F, 2.8F, 2.8F, 2.4F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition fgr0Data = handrData.addOrReplaceChild("fgr0", CubeListBuilder.create().texOffs(8, 73).addBox(-1.3F, -0.3F, -0.5F, 1.0F, 3.2F, 1.0F).texOffs(12, 73).addBox(0.3F, -0.3F, -0.5F, 1.0F, 3.2F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.4F, -0.5F, 0.35F, 0.00F, 0.00F));
        PartDefinition fgr0tData = fgr0Data.addOrReplaceChild("fgr0t", CubeListBuilder.create().texOffs(44, 73).addBox(-1.3F, -0.2F, -0.5F, 1.0F, 2.8F, 1.0F).texOffs(48, 73).addBox(0.3F, -0.2F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.90F, 0.00F, 0.00F));
        PartDefinition fgr1Data = handrData.addOrReplaceChild("fgr1", CubeListBuilder.create().texOffs(16, 73).addBox(-0.5F, -0.3F, -0.5F, 1.0F, 3.2F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.4F, 0.7F, 0.35F, 0.00F, 0.00F));
        PartDefinition fgr1tData = fgr1Data.addOrReplaceChild("fgr1t", CubeListBuilder.create().texOffs(52, 73).addBox(-0.5F, -0.2F, -0.5F, 1.0F, 2.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.70F, 0.00F, 0.00F));
        PartDefinition sockrData = handrData.addOrReplaceChild("sockr", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 2.6F, -1.4F, 0.00F, 0.00F, 0.00F));
        PartDefinition carcData = sockrData.addOrReplaceChild("carc", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition cmeatData = carcData.addOrReplaceChild("cmeat", CubeListBuilder.create().texOffs(0, 0).addBox(-2.6F, -2.0F, -4.5F, 5.2F, 4.0F, 9.0F).texOffs(42, 45).addBox(-2.0F, -1.6F, -7.5F, 4.0F, 3.4F, 3.2F).texOffs(48, 52).addBox(1.8F, -1.0F, -3.5F, 1.6F, 1.6F, 4.5F).texOffs(0, 52).addBox(-3.4F, -1.0F, 1.0F, 1.6F, 1.6F, 5.0F).texOffs(56, 73).addBox(-0.6F, -2.4F, 3.0F, 1.2F, 1.2F, 2.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition chalfData = carcData.addOrReplaceChild("chalf", CubeListBuilder.create().texOffs(20, 35).addBox(-2.4F, -1.6F, -3.5F, 4.8F, 3.2F, 6.0F).texOffs(40, 58).addBox(-1.8F, -1.4F, -6.5F, 3.6F, 2.8F, 3.0F).texOffs(14, 68).addBox(-0.5F, -0.5F, 2.5F, 1.0F, 1.0F, 4.0F).texOffs(54, 83).addBox(-2.8F, -1.2F, -3.0F, 5.6F, 0.6F, 0.5F).texOffs(0, 85).addBox(-2.8F, -1.2F, -1.6F, 5.6F, 0.6F, 0.5F).texOffs(10, 85).addBox(-2.8F, -1.2F, -0.2F, 5.6F, 0.6F, 0.5F).texOffs(20, 85).addBox(-2.8F, -1.2F, 1.2F, 5.6F, 0.6F, 0.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition cboneData = carcData.addOrReplaceChild("cbone", CubeListBuilder.create().texOffs(0, 35).addBox(-0.6F, -0.6F, -4.5F, 1.2F, 1.2F, 9.0F).texOffs(24, 68).addBox(-1.4F, -1.2F, -7.0F, 2.8F, 2.4F, 2.6F).texOffs(30, 85).addBox(-2.4F, -1.0F, -3.4F, 4.8F, 0.5F, 0.5F).texOffs(38, 85).addBox(-2.4F, -1.0F, -1.9F, 4.8F, 0.5F, 0.5F).texOffs(46, 85).addBox(-2.4F, -1.0F, -0.4F, 4.8F, 0.5F, 0.5F).texOffs(54, 85).addBox(-2.4F, -1.0F, 1.1F, 4.8F, 0.5F, 0.5F).texOffs(30, 79).addBox(-2.6F, -0.5F, -3.4F, 0.5F, 1.6F, 0.5F).texOffs(30, 79).addBox(-2.6F, -0.5F, -1.9F, 0.5F, 1.6F, 0.5F).texOffs(30, 79).addBox(-2.6F, -0.5F, -0.4F, 0.5F, 1.6F, 0.5F).texOffs(30, 79).addBox(-2.6F, -0.5F, 1.1F, 0.5F, 1.6F, 0.5F).texOffs(30, 79).addBox(2.1F, -0.5F, -3.4F, 0.5F, 1.6F, 0.5F).texOffs(30, 79).addBox(2.1F, -0.5F, -1.9F, 0.5F, 1.6F, 0.5F).texOffs(30, 79).addBox(2.1F, -0.5F, -0.4F, 0.5F, 1.6F, 0.5F).texOffs(30, 79).addBox(2.1F, -0.5F, 1.1F, 0.5F, 1.6F, 0.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tsh0Data = shrData.addOrReplaceChild("tsh_0", CubeListBuilder.create().texOffs(40, 68).addBox(-0.6F, -3.1F, -0.6F, 1.2F, 3.6F, 1.2F),
                PartPose.offsetAndRotation(0.2F, -1.0F, 0.6F, 0.25F, 0.00F, -0.50F));
        PartDefinition tsh1Data = tsh0Data.addOrReplaceChild("tsh_1", CubeListBuilder.create().texOffs(44, 68).addBox(-0.5F, -3.1F, -0.5F, 1.1F, 3.6F, 1.1F),
                PartPose.offsetAndRotation(0.0F, -2.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tbk00Data = chestData.addOrReplaceChild("tbk0_0", CubeListBuilder.create().texOffs(58, 52).addBox(-0.8F, -3.9F, -0.8F, 1.5F, 4.4F, 1.5F),
                PartPose.offsetAndRotation(1.6F, -5.2F, 2.6F, -1.25F, 0.00F, -0.75F));
        PartDefinition tbk01Data = tbk00Data.addOrReplaceChild("tbk0_1", CubeListBuilder.create().texOffs(52, 58).addBox(-0.7F, -3.9F, -0.7F, 1.4F, 4.4F, 1.4F),
                PartPose.offsetAndRotation(0.0F, -3.4F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tbk02Data = tbk01Data.addOrReplaceChild("tbk0_2", CubeListBuilder.create().texOffs(56, 58).addBox(-0.6F, -3.9F, -0.6F, 1.2F, 4.4F, 1.2F),
                PartPose.offsetAndRotation(0.0F, -3.4F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tbk03Data = tbk02Data.addOrReplaceChild("tbk0_3", CubeListBuilder.create().texOffs(0, 63).addBox(-0.5F, -3.9F, -0.5F, 1.1F, 4.4F, 1.1F),
                PartPose.offsetAndRotation(0.0F, -3.4F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tbk04Data = tbk03Data.addOrReplaceChild("tbk0_4", CubeListBuilder.create().texOffs(8, 63).addBox(-0.5F, -3.9F, -0.5F, 1.0F, 4.4F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -3.4F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tbk10Data = chestData.addOrReplaceChild("tbk1_0", CubeListBuilder.create().texOffs(60, 58).addBox(-0.7F, -3.7F, -0.7F, 1.4F, 4.2F, 1.4F),
                PartPose.offsetAndRotation(-1.4F, -4.4F, 2.6F, -1.10F, 0.00F, 0.65F));
        PartDefinition tbk11Data = tbk10Data.addOrReplaceChild("tbk1_1", CubeListBuilder.create().texOffs(4, 63).addBox(-0.6F, -3.7F, -0.6F, 1.2F, 4.2F, 1.2F),
                PartPose.offsetAndRotation(0.0F, -3.2F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tbk12Data = tbk11Data.addOrReplaceChild("tbk1_2", CubeListBuilder.create().texOffs(12, 63).addBox(-0.5F, -3.7F, -0.5F, 1.1F, 4.2F, 1.1F),
                PartPose.offsetAndRotation(0.0F, -3.2F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tbk13Data = tbk12Data.addOrReplaceChild("tbk1_3", CubeListBuilder.create().texOffs(30, 63).addBox(-0.5F, -3.7F, -0.5F, 1.0F, 4.2F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -3.2F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tbk14Data = tbk13Data.addOrReplaceChild("tbk1_4", CubeListBuilder.create().texOffs(34, 63).addBox(-0.5F, -3.7F, -0.5F, 1.0F, 4.2F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -3.2F, 0.0F, 0.00F, 0.00F, 0.00F));
        return LayerDefinition.create(modelData, 64, 128);
    }

    @Override
    public void setupAnim(CorpseGluttonEntity entity, float limbAngle, float limbDistance,
                          float age, float headYaw, float headPitch) {
        float attack = entity.isAggressive() ? 1.0F : 0.0F;
        float strike = attack;
        float hurt = entity.hurtTime > 0 ? entity.hurtTime / 10.0F : 0.0F;
        float death = Math.min(1.0F, entity.deathTime / 20.0F);
        float swing = this.attackTime;
        float walk = Math.min(1.0F, limbDistance);
        float dth = entity.getDeathAnim(age - entity.tickCount);
        float stk = (float) entity.getStacks();
        float crw = entity.getCrawl(age - entity.tickCount);
        float et = entity.getEatT(age - entity.tickCount);
        float run = entity.getRun(age - entity.tickCount);
        float cl = entity.getFxT(0, age - entity.tickCount);
        float bt = entity.getFxT(1, age - entity.tickCount);
        float mw = entity.getFxT(2, age - entity.tickCount);
        float vm = entity.getFxT(3, age - entity.tickCount);
        float gl = entity.getFxT(4, age - entity.tickCount);
        float sn = entity.getFxT(5, age - entity.tickCount);
        float sc = entity.getFxT(7, age - entity.tickCount);
        float CR = limbAngle*0.6662F;
        float SCR = Curve.ease(sc, 0F,0F, 4F,1F, 18F,1F, 24F,0F);
        float crawl = Math.max(crw, Math.min(1.0F, Math.max(0.0F, walk*1.6F)))*(1.0F-SCR);
        float RN = run*crawl;
        float KW = crawl*walk*(1.0F-RN);
        float GR = limbAngle*0.42F;
        float WK = walk*(1.0F-crawl);
        float EAT = Math.min(1.0F, Math.max(0.0F, (160.0F-et)*0.25F));
        float SNF = Curve.ease(et, 0F,0F, 4F,1F, 17F,1F, 22F,0F);
        float KN = Curve.ease(et, 12F,0F, 24F,1F, 138F,1F, 150F,0F);
        float LIFT = Curve.ease(et, 20F,0F, 30F,1F, 108F,1F, 114F,0F);
        float BWIN = Math.min(1.0F, Math.max(0.0F, (et-30.0F)*0.5F))*Math.min(1.0F, Math.max(0.0F, (110.0F-et)*0.5F));
        float U = (et-30.0F)%20.0F;
        float BITE = BWIN*Curve.ease(U, 0F,0F, 4F,1F, 6F,1F, 8F,0.4F, 10F,0F);
        float JO = BWIN*Curve.ease(U, 0F,0F, 3F,1F, 5F,1F, 6F,0F);
        float RIP = BWIN*Curve.ease(U, 6F,0F, 8F,1F, 10F,0F);
        float CHEW = BWIN*Math.min(1.0F, Math.max(0.0F, (U-10.0F)*2.0F))*Math.abs(Mth.sin((U-10.0F)*0.9425F));
        float DOOR = Curve.ease(et, 110F,0F, 116F,1F, 132F,1F, 136F,0F);
        float PUSH = Curve.ease(et, 116F,0F, 122F,1F, 124F,0.6F, 128F,1F, 132F,0F);
        float BULGE = Curve.ease(et, 134F,0F, 137F,1F, 140F,0.3F, 148F,0F);
        float HOB = Curve.ease(et, 138F,0F, 143F,1F, 155F,1F, 160F,0F);
        float BURP = Curve.ease(et, 146F,0F, 149F,1F, 152F,1F, 157F,0F);
        float HOLD = Math.min(1.0F, Math.max(0.0F, (et-24.0F)*0.5F))*Math.min(1.0F, Math.max(0.0F, (130.0F-et)*0.5F));
        float MV = HOLD*Math.min(1.0F, Math.max(0.0F, (60.5F-et)*0.5F));
        float HV = HOLD*Math.min(1.0F, Math.max(0.0F, (et-60.5F)*0.5F))*Math.min(1.0F, Math.max(0.0F, (100.5F-et)*0.5F));
        float BV = HOLD*Math.min(1.0F, Math.max(0.0F, (et-100.5F)*0.5F));
        float MSZ = 1.0F-Math.min(1.0F, Math.max(0.0F, (et-38.0F)*0.25F))*0.18F;
        float INB = Curve.ease(et, 118F,0F, 128F,1F);
        float CW = Curve.ease(cl, 0F,0F, 6F,1F, 7F,1F, 8F,0F);
        float CRS = Curve.ease(cl, 7F,0F, 8F,1F, 10F,0.4F, 14F,0F);
        float CW2 = Curve.ease(cl, 12F,0F, 17F,1F, 18F,1F, 19F,0F);        // 2타 젖힘 (지키닌키: 19틱 판정)
        float CLS = Curve.ease(cl, 18F,0F, 19F,1F, 21F,0.4F, 27F,0F);
        float BW = Curve.ease(bt, 0F,0F, 10F,1F, 11F,1F, 12F,0F);
        float BS = Curve.ease(bt, 11F,0F, 12F,1F, 15F,1F, 22F,0F);
        float MW = Curve.ease(mw, 0F,0F, 11F,1F, 13F,1F, 14F,0F);
        float MS = Curve.ease(mw, 13F,0F, 14F,1F, 20F,1F, 28F,0F);
        float MCL = Curve.ease(mw, 13F,0F, 15F,1F, 24F,1F, 30F,0F);
        float VW = Curve.ease(vm, 0F,0F, 15F,1F, 16F,0F);
        float VS = Curve.ease(vm, 15F,0F, 17F,1F, 28F,1F, 34F,0F);
        float VH = VW*Math.abs(Mth.sin(vm*1.1F));
        float GL = Curve.ease(gl, 0F,0F, 3F,1F, 22F,1F, 28F,0F);
        float SN = Curve.ease(sn, 0F,0F, 2F,1F, 12F,1F, 18F,0F);
        float D1 = Curve.ease(dth, 0F,0F, 0.3F,1F);
        float D2 = Curve.ease(dth, 0.3F,0F, 0.55F,1F);
        float CV = Mth.sin(age*2.8F)*Curve.ease(dth, 0.55F,0F, 0.6F,1F, 0.82F,1F, 0.86F,0F);
        float BST = Curve.ease(dth, 0.85F,0F, 0.9F,1F, 1.0F,1F)*Math.min(1.0F, stk);
        float KNT = Math.max(KN, D1);
        float SNW = Math.max(0.0F, Mth.sin(age*0.031F)-0.6F)*2.5F;
        float SNIFF = Mth.sin(age*0.55F)*0.03F*SNW*(1.0F-EAT)*(1.0F-walk)*(1.0F-attack)*(1.0F-crawl);
        float ARMLAG = Mth.sin(CR-1.57F)*0.35F*WK;
        float CRA = 0.0F;
        float CPI = 2.4F;
        float CYA = 1.5F;
        float STF = 1.0F+Math.min(stk, 10.0F)*0.036F;                         // 성장 10단계 → 배 +36%
        float BLG = STF+BULGE*0.18F+VH*0.08F-VS*0.06F+BST*0.5F;
        this.hips.y = 8.9F+Math.abs(Mth.sin(CR))*-0.5F*WK+KNT*5.5F+crawl*3.0F+D2*1.5F+MS*0.6F+Math.abs(Mth.sin(CR))*-0.4F*KW-Math.max(0.0F, Mth.sin(GR+1.2F))*1.1F*RN+RN*0.5F;
        this.hips.z = 0.4F-MS*4.5F+crawl*1.0F;
        this.hips.zRot = Mth.sin(CR)*0.05F*WK+CV*0.04F+Mth.sin(CR)*0.07F*KW;
        this.hips.yRot = Mth.sin(CR)*0.08F*KW;
        this.legl0.xRot = -0.45F+Mth.sin(CR)*0.7F*WK-KNT*0.9F+crawl*0.1F-MS*0.3F+Mth.sin(CR)*0.6F*KW+Mth.sin(GR+0.0F)*0.85F*RN-RN*0.25F;
        this.legl1.xRot = 0.6F+Math.max(0.0F, -1.0F*Mth.sin(CR))*0.6F*WK+KNT*1.75F-crawl*0.1F+Math.max(0.0F, -1.0F*Mth.sin(CR))*0.55F*KW+Math.max(0.0F, -Mth.sin(GR+0.0F))*0.8F*RN;
        this.footl.xRot = -0.15F-Mth.sin(CR)*0.7F*WK*0.3F-KNT*0.85F;
        this.legr0.xRot = -0.45F+Mth.sin(CR)*-0.7F*WK-KNT*0.9F+crawl*0.1F-MS*0.3F+Mth.sin(CR)*-0.6F*KW+Mth.sin(GR+0.35F)*0.85F*RN-RN*0.25F;
        this.legr1.xRot = 0.6F+Math.max(0.0F, 1.0F*Mth.sin(CR))*0.6F*WK+KNT*1.75F-crawl*0.1F+Math.max(0.0F, 1.0F*Mth.sin(CR))*0.55F*KW+Math.max(0.0F, -Mth.sin(GR+0.35F))*0.8F*RN;
        this.footr.xRot = -0.15F-Mth.sin(CR)*-0.7F*WK*0.3F-KNT*0.85F;
        this.waist.xRot = 0.45F+Mth.sin(age*0.08F)*0.02F+Math.abs(Mth.sin(CR))*0.05F*WK+crawl*0.75F+RN*0.15F+Mth.sin(GR+0.8F)*0.14F*RN-SCR*0.55F+SNF*0.35F+KN*0.1F-HOB*0.25F-MW*0.55F+MS*0.5F-VW*0.15F+VS*0.35F+D1*0.25F+D2*0.75F+CV*0.08F+hurt*-0.15F+CW*-0.1F+CRS*0.2F+CLS*0.2F;
        this.waist.yRot = Mth.sin(CR)*0.08F*WK-Mth.sin(CR)*0.1F*KW-CW*0.25F+CRS*0.35F+CW2*0.3F-CLS*0.35F;
        this.chest.xRot = 0.3F+crawl*0.25F-SCR*0.35F+SNF*0.2F-BURP*0.3F-MW*0.2F+MS*0.2F+VS*0.15F+D2*0.2F-hurt*0.1F;
        this.chest.zRot = CV*0.1F;
        this.belly.xScale = BLG;
        this.belly.yScale = BLG;
        this.belly.zScale = BLG+VH*0.06F;
        this.ribl.yRot = -1.35F*Math.max(Math.max(DOOR, MW*1.0F), Math.max(VS*0.35F, BST))*(1.0F-MCL*0.0F)+MCL*0.0F;
        this.ribr.yRot = 1.35F*Math.max(Math.max(DOOR, MW*1.0F), Math.max(VS*0.35F, BST))*(1.0F-MCL*0.0F);
        this.neck0.xRot = -0.35F-crawl*0.5F-RN*0.15F-SCR*0.25F+SNF*0.3F-SN*0.4F+BITE*0.35F-RIP*0.25F-BW*0.25F+BS*0.35F-BURP*0.3F-VW*0.2F+VS*0.3F+D1*0.3F+GL*-0.15F;
        this.neck0.yRot = Mth.sin(age*0.05F)*0.08F+SN*0.5F+GL*0.45F+RIP*0.25F;
        this.neck1.xRot = -0.1F-crawl*0.35F+SNIFF+BITE*0.3F-BW*0.2F+BS*0.25F;
        this.head.xRot = -0.35F+SNIFF*1.2F-crawl*0.35F-Mth.sin(GR+0.8F)*0.12F*RN-SCR*0.55F+SNF*(0.35F+Mth.sin(age*1.6F)*0.12F)+BITE*0.4F-RIP*0.3F+CHEW*0.06F-BW*0.45F+BS*0.3F-BURP*0.55F-VW*0.35F+VS*0.4F-hurt*0.35F+D1*0.4F-SN*0.3F;
        this.head.yRot = SN*0.4F+GL*0.5F;
        this.head.zRot = Mth.sin(age*0.06F)*0.06F+RIP*0.4F+CV*0.3F+GL*0.15F;
        this.jaw.xRot = 0.25F+Mth.sin(age*0.1F)*0.08F+SCR*(1.5F+Mth.sin(age*2.2F)*0.12F)+RN*0.35F+JO*0.9F+CHEW*0.45F+BW*1.45F-BS*0.2F+BURP*0.9F+VS*1.4F+VW*0.3F+GL*0.4F+dth*0.6F+SN*0.3F+MW*0.4F;
        this.jaw.zRot = Mth.sin(age*0.08F)*0.1F*(1.0F-EAT);
        this.jaw.y = -0.6F+SCR*1.4F+VS*1.2F+BURP*0.6F+dth*1.0F;
        this.tongue0.xRot = 0.5F+Mth.sin(age*0.12F)*0.2F+VS*0.8F+BW*0.5F;
        this.tongue1.xRot = 0.3F+Mth.sin(age*0.15F+1.0F)*0.25F;
        this.shl.y = -6.0F-hurt*1.2F+GL*-0.6F;
        this.shr.y = -6.0F-hurt*1.2F+GL*-0.6F;
        this.shl.zRot = -hurt*0.25F;
        this.shr.zRot = hurt*0.25F;
        this.arml0.xRot = -0.85F+ARMLAG-crawl*1.0F-Mth.sin(CR)*0.55F*KW-Mth.sin(GR+3.14F)*0.6F*RN-RN*0.3F-SCR*0.6F-LIFT*1.0F+BITE*0.15F+PUSH*0.35F+HOB*0.25F-CW2*2.45F-CLS*1.4F+MW*0.5F+MS*-1.6F+VW*0.3F+D1*0.3F-D2*0.5F-SNF*0.7F-KN*0.2F;
        this.arml0.zRot = -0.12F-LIFT*0.45F-PUSH*0.35F-HOB*0.4F-CW2*0.3F-CLS*0.3F+MW*-0.8F-VW*0.4F-D1*0.35F;
        this.arml1.xRot = -0.3F-crawl*0.2F-Math.max(0.0F, Mth.cos(CR))*0.45F*KW-(0.5F+0.5F*Mth.sin(GR+1.6F))*0.45F*RN-SCR*0.5F-LIFT*1.3F-PUSH*1.5F-HOB*1.5F-CW2*0.5F+CLS*0.1F-VW*1.5F-D1*1.5F+D2*0.8F+Mth.sin(age*0.2F)*0.04F;
        this.armr0.xRot = -0.85F-ARMLAG-crawl*1.0F+Mth.sin(CR)*0.55F*KW-Mth.sin(GR+3.44F)*0.6F*RN-RN*0.3F-SCR*0.6F-LIFT*1.0F+BITE*0.15F+RIP*0.3F+PUSH*0.35F+HOB*0.05F-CW*2.45F-CRS*1.4F+MW*0.5F+MS*-1.6F+VW*0.3F+D1*0.3F-D2*0.5F-SNF*0.7F-KN*0.2F;
        this.armr0.zRot = 0.12F+SCR*0.85F+LIFT*0.45F+RIP*0.3F+PUSH*0.35F+CW*0.3F+CRS*0.3F+MW*0.8F+VW*0.4F+D1*0.35F;
        this.armr1.xRot = -0.3F-crawl*0.2F-Math.max(0.0F, -Mth.cos(CR))*0.45F*KW-(0.5F+0.5F*Mth.sin(GR+1.9F))*0.45F*RN-SCR*0.5F-LIFT*1.3F-PUSH*1.5F-HOB*0.9F-CW*0.5F+CRS*0.1F-VW*1.5F-D1*1.5F+D2*0.8F+Mth.sin(age*0.2F+1.0F)*0.04F;
        this.handl.xRot = 0.1F+crawl*0.9F+LIFT*0.2F;
        this.fgl0.xRot = 0.35F+Mth.sin(age*0.9F+0.0F)*0.18F*Math.max(0.0F, Mth.sin(age*0.13F+0.0F))*(1.0F-crawl)+(LIFT*0.6F+HOB*0.2F+PUSH*0.3F-CW*0.6F-CW2*0.6F+CRS*0.4F+CLS*0.4F+D1*0.4F)-crawl*0.25F;
        this.fgl0t.xRot = 0.9F+Mth.sin(age*0.9F+0.0F)*0.18F*Math.max(0.0F, Mth.sin(age*0.13F+0.0F))*(1.0F-crawl)*0.8F+(LIFT*0.6F+HOB*0.2F+PUSH*0.3F-CW*0.6F-CW2*0.6F+CRS*0.4F+CLS*0.4F+D1*0.4F)*0.8F;
        this.fgl1.xRot = -0.35F+Mth.sin(age*0.9F+1.7F)*0.18F*Math.max(0.0F, Mth.sin(age*0.13F+1.0F))*(1.0F-crawl)-(LIFT*0.6F+HOB*0.2F+PUSH*0.3F-CW*0.6F-CW2*0.6F+CRS*0.4F+CLS*0.4F+D1*0.4F)-crawl*0.25F;
        this.fgl1t.xRot = -0.7F+Mth.sin(age*0.9F+1.7F)*0.18F*Math.max(0.0F, Mth.sin(age*0.13F+1.0F))*(1.0F-crawl)*0.8F-(LIFT*0.6F+HOB*0.2F+PUSH*0.3F-CW*0.6F-CW2*0.6F+CRS*0.4F+CLS*0.4F+D1*0.4F)*0.8F;
        this.handr.xRot = 0.1F+crawl*0.9F+LIFT*0.2F;
        this.fgr0.xRot = 0.35F+Mth.sin(age*0.9F+0.6F)*0.18F*Math.max(0.0F, Mth.sin(age*0.13F+1.0F))*(1.0F-crawl)+(LIFT*0.6F+HOB*0.2F+PUSH*0.3F-CW*0.6F-CW2*0.6F+CRS*0.4F+CLS*0.4F+D1*0.4F)-crawl*0.25F;
        this.fgr0t.xRot = 0.9F+Mth.sin(age*0.9F+0.6F)*0.18F*Math.max(0.0F, Mth.sin(age*0.13F+1.0F))*(1.0F-crawl)*0.8F+(LIFT*0.6F+HOB*0.2F+PUSH*0.3F-CW*0.6F-CW2*0.6F+CRS*0.4F+CLS*0.4F+D1*0.4F)*0.8F;
        this.fgr1.xRot = -0.35F+Mth.sin(age*0.9F+2.3F)*0.18F*Math.max(0.0F, Mth.sin(age*0.13F+2.0F))*(1.0F-crawl)-(LIFT*0.6F+HOB*0.2F+PUSH*0.3F-CW*0.6F-CW2*0.6F+CRS*0.4F+CLS*0.4F+D1*0.4F)-crawl*0.25F;
        this.fgr1t.xRot = -0.7F+Mth.sin(age*0.9F+2.3F)*0.18F*Math.max(0.0F, Mth.sin(age*0.13F+2.0F))*(1.0F-crawl)*0.8F-(LIFT*0.6F+HOB*0.2F+PUSH*0.3F-CW*0.6F-CW2*0.6F+CRS*0.4F+CLS*0.4F+D1*0.4F)*0.8F;
        this.carc.xRot = CPI-RIP*0.3F;
        this.carc.yRot = CYA;
        this.carc.zRot = RIP*0.3F;
        this.cmeat.xScale = MV*MSZ;
        this.cmeat.yScale = MV*MSZ;
        this.cmeat.zScale = MV*MSZ;
        this.chalf.xScale = HV;
        this.chalf.yScale = HV;
        this.chalf.zScale = HV;
        this.cbone.xScale = BV*(1.0F-INB*0.85F);
        this.cbone.yScale = BV*(1.0F-INB*0.85F);
        this.cbone.zScale = BV*(1.0F-INB*0.85F);
        this.tbk00.xRot = Mth.sin(age*0.09F+0.0F)*0.12F+GL*0.15F+BW*0.1F-crawl*0.1F+-1.25F;
        this.tbk00.zRot = Mth.sin(age*0.07F+0.0F)*0.10F+-0.75F;
        this.tbk01.xRot = Mth.sin(age*0.09F+0.8F)*0.17F+GL*0.15F+BW*0.1F-crawl*0.1F-0.3F;
        this.tbk01.zRot = Mth.sin(age*0.07F+1.1F)*0.16F;
        this.tbk02.xRot = Mth.sin(age*0.09F+1.6F)*0.22F+GL*0.15F+BW*0.1F-crawl*0.1F-0.3F;
        this.tbk02.zRot = Mth.sin(age*0.07F+2.2F)*0.22F;
        this.tbk03.xRot = Mth.sin(age*0.09F+2.4F)*0.27F+GL*0.15F+BW*0.1F-crawl*0.1F-0.3F;
        this.tbk03.zRot = Mth.sin(age*0.07F+3.3F)*0.28F;
        this.tbk04.xRot = Mth.sin(age*0.09F+3.2F)*0.32F+GL*0.15F+BW*0.1F-crawl*0.1F-0.3F;
        this.tbk04.zRot = Mth.sin(age*0.07F+4.4F)*0.34F;
        this.tbk10.xRot = Mth.sin(age*0.09F+1.7F)*0.12F+GL*0.15F+BW*0.1F-crawl*0.1F+-1.1F;
        this.tbk10.zRot = Mth.sin(age*0.07F+1.7F)*0.10F+0.65F;
        this.tbk11.xRot = Mth.sin(age*0.09F+2.5F)*0.17F+GL*0.15F+BW*0.1F-crawl*0.1F-0.3F;
        this.tbk11.zRot = Mth.sin(age*0.07F+2.8F)*0.16F;
        this.tbk12.xRot = Mth.sin(age*0.09F+3.3F)*0.22F+GL*0.15F+BW*0.1F-crawl*0.1F-0.3F;
        this.tbk12.zRot = Mth.sin(age*0.07F+3.9F)*0.22F;
        this.tbk13.xRot = Mth.sin(age*0.09F+4.1F)*0.27F+GL*0.15F+BW*0.1F-crawl*0.1F-0.3F;
        this.tbk13.zRot = Mth.sin(age*0.07F+5.0F)*0.28F;
        this.tbk14.xRot = Mth.sin(age*0.09F+4.9F)*0.32F+GL*0.15F+BW*0.1F-crawl*0.1F-0.3F;
        this.tbk14.zRot = Mth.sin(age*0.07F+6.1F)*0.34F;
        this.thd0.xRot = Mth.sin(age*0.09F+0.9F)*0.12F+GL*0.15F+BW*0.1F-crawl*0.1F+-0.5F;
        this.thd0.zRot = Mth.sin(age*0.07F+0.9F)*0.10F+0.4F;
        this.thd1.xRot = Mth.sin(age*0.09F+1.7F)*0.17F+GL*0.15F+BW*0.1F-crawl*0.1F+0.35F;
        this.thd1.zRot = Mth.sin(age*0.07F+2.0F)*0.16F;
        this.tsh0.xRot = Mth.sin(age*0.09F+2.4F)*0.12F+GL*0.15F+BW*0.1F-crawl*0.1F+0.25F;
        this.tsh0.zRot = Mth.sin(age*0.07F+2.4F)*0.10F+-0.5F;
        this.tsh1.xRot = Mth.sin(age*0.09F+3.2F)*0.17F+GL*0.15F+BW*0.1F-crawl*0.1F+0.35F;
        this.tsh1.zRot = Mth.sin(age*0.07F+3.5F)*0.16F;

        // ================================================================ 지키닌키 추가 동작 (모델 모양은 그대로, 각도만 덧붙임)
        float PI = 3.14159265F;
        float CLB = entity.getClimb(age - entity.tickCount);                    // 벽 타기 0~1
        float PT = entity.getExT(0, age - entity.tickCount);                    // ★ 덮치기 22틱 (LEAP 8 · HIT 14)
        float VT = entity.getExT(1, age - entity.tickCount);                    // 벽 넘기 16틱
        float DT = entity.getExT(2, age - entity.tickCount);                    // E 벽에서 떨어지며 덮치기 16틱 (HIT 10)
        float PC = Curve.ease(PT, 0F,0F, 5F,1F, 7F,1F, 8F,0F);                   // 몸을 바짝 낮춤
        float PL = Math.max(Curve.ease(PT, 6F,0F, 8F,1F, 11F,1F, 13F,0F), Curve.ease(DT, 0F,0F, 3F,1F, 7F,1F, 9F,0F));   // 공중 — 팔을 앞으로 쭉
        float PH = Math.max(Curve.ease(PT, 11F,0F, 14F,1F, 17F,1F, 22F,0F), Curve.ease(DT, 7F,0F, 10F,1F, 12F,1F, 16F,0F)); // 내려꽂아 움켜쥠
        float VA = Curve.ease(VT, 0F,0F, 4F,1F, 7F,1F, 9F,0F);                   // 두 손으로 벽 위를 짚음
        float VB = Curve.ease(VT, 4F,0F, 7F,1F, 10F,1F, 12F,0F);                 // 몸을 비틀어 다리를 휘둘러 넘김
        float VC = Curve.ease(VT, 10F,0F, 12F,1F, 14F,1F, 16F,0F);               // 쪼그려 착지
        // 대기: 가끔(약 10~14초에 한 번, 몹마다 다른 때) 고개가 2틱 만에 '뚝' 한쪽으로 꺾였다 천천히 돌아옴
        // (계속 반복하면 먹은 뒤 끄덕이는 것처럼 보여서 드물게, 한 번만)
        float IDL = (1.0F-walk)*(1.0F-attack)*(1.0F-EAT)*(1.0F-CLB)*(1.0F-dth);
        int eid = entity.getId();
        float per = 200.0F + (eid * 37 % 80);
        float ph = (age + eid * 53) % per;
        float sd = ((int) ((age + eid * 53) / per) + eid) % 2 == 0 ? 1.0F : -1.0F;
        float SNZ = Curve.ease(ph, 20F,0F, 22F,0.45F, 40F,0.45F, 52F,0F)*sd;
        float SNY = Curve.ease(ph, 20F,0F, 22F,0.25F, 40F,0.25F, 52F,0F)*sd;
        this.head.zRot += SNZ*IDL;
        this.head.yRot += SNY*IDL;
        // 기어가기: 세 걸음째마다 머리가 옆으로 90° 뚝 꺾였다 돌아옴
        float stepI = (float) Math.floor(CR / PI);
        float stepF = CR / PI - stepI;
        float THIRD = (((int) stepI % 3 + 3) % 3 == 2) ? Curve.ease(stepF, 0.1F,0F, 0.25F,1F, 0.7F,1F, 0.85F,0F) : 0.0F;
        this.head.zRot += THIRD*1.57F*KW;
        // 네 발 질주: 머리가 거꾸로(180°) 돌아간 채 먹잇감을 봄, 팔꿈치가 바깥으로 꺾임
        this.head.zRot += PI*RN;
        this.arml0.zRot += -0.45F*RN;
        this.armr0.zRot += 0.45F*RN;
        this.arml1.zRot += 0.55F*RN;
        this.armr1.zRot += -0.55F*RN;
        // 네 발 자세에서 손가락이 땅에 박히지 않도록 팔을 조금 더 앞으로 뻗음
        this.hips.y += -5.0F*crawl;
        this.arml0.xRot += -0.3F*crawl; this.armr0.xRot += -0.3F*crawl;
        this.arml1.xRot += 0.25F*crawl; this.armr1.xRot += 0.25F*crawl;
        // ★ 덮치기 / E 벽에서 떨어지며 덮치기
        this.hips.y += PC*3.0F - PL*1.0F + PH*1.5F;
        this.waist.xRot += PC*0.25F - PL*0.35F + PH*0.2F;
        this.neck0.xRot += PL*0.35F;
        this.head.xRot += PL*0.45F - PH*0.2F;
        this.jaw.xRot += PL*1.2F + PH*0.4F;
        this.arml0.xRot += PC*0.9F - PL*1.35F - PH*0.75F;
        this.armr0.xRot += PC*0.9F - PL*1.35F - PH*0.75F;
        this.arml0.zRot += -PL*0.35F - PH*0.25F;
        this.armr0.zRot += PL*0.35F + PH*0.25F;
        this.arml1.xRot += PC*0.5F + PL*0.6F + PH*0.5F;
        this.armr1.xRot += PC*0.5F + PL*0.6F + PH*0.5F;
        this.legl0.xRot += -PC*0.5F + PL*1.0F;
        this.legr0.xRot += -PC*0.5F + PL*1.0F;
        this.legl1.xRot += PC*0.6F - PL*0.5F;
        this.legr1.xRot += PC*0.6F - PL*0.5F;
        this.fgl0.xRot += PH*0.7F; this.fgr0.xRot += PH*0.7F; this.fgl1.xRot -= PH*0.7F; this.fgr1.xRot -= PH*0.7F;
        // 벽 넘기 묘기
        this.hips.y += -VA*2.0F;
        this.waist.xRot += VA*-0.5F + VC*0.3F;
        this.hips.zRot += VB*0.7F;
        this.hips.yRot += VB*0.5F;
        this.arml0.xRot += -VA*1.6F - VB*1.0F;
        this.armr0.xRot += -VA*1.6F - VB*1.0F;
        this.arml1.xRot += VA*0.7F;
        this.armr1.xRot += VA*0.7F;
        this.legl0.xRot += -VB*1.1F; this.legr0.xRot += -VB*0.7F;
        this.legl0.zRot = VB*0.5F; this.legr0.zRot = VB*0.6F;
        this.legl1.xRot += VB*0.9F; this.legr1.xRot += VB*0.7F;
        this.arml0.xRot += -VC*0.4F; this.armr0.xRot += -VC*0.4F;
        // 벽 타기: 거미처럼 사지를 벌려 대각선으로 번갈아 짚음, 머리는 등 뒤로 180° 돌아가 아래(먹잇감)를 내려다봄
        if (CLB > 0.0F) {
            float cs = Mth.sin(GR*1.4F), cc = Mth.cos(GR*1.4F);
            this.hips.y = Mth.lerp(CLB, this.hips.y, 9.5F);
            this.hips.zRot = Mth.lerp(CLB, this.hips.zRot, cs*0.12F);
            this.waist.xRot = Mth.lerp(CLB, this.waist.xRot, 0.25F + cc*0.05F);
            this.waist.yRot = Mth.lerp(CLB, this.waist.yRot, cs*0.15F);
            this.chest.xRot = Mth.lerp(CLB, this.chest.xRot, 0.1F);
            this.arml0.xRot = Mth.lerp(CLB, this.arml0.xRot, -2.5F + cs*0.45F);
            this.armr0.xRot = Mth.lerp(CLB, this.armr0.xRot, -2.5F - cs*0.45F);
            this.arml0.zRot = Mth.lerp(CLB, this.arml0.zRot, -0.6F);
            this.armr0.zRot = Mth.lerp(CLB, this.armr0.zRot, 0.6F);
            this.arml1.xRot = Mth.lerp(CLB, this.arml1.xRot, -0.5F - Math.max(0.0F, -cs)*0.5F);
            this.armr1.xRot = Mth.lerp(CLB, this.armr1.xRot, -0.5F - Math.max(0.0F, cs)*0.5F);
            this.legl0.xRot = Mth.lerp(CLB, this.legl0.xRot, -0.9F - cs*0.45F);
            this.legr0.xRot = Mth.lerp(CLB, this.legr0.xRot, -0.9F + cs*0.45F);
            this.legl0.zRot = Mth.lerp(CLB, this.legl0.zRot, 0.45F);
            this.legr0.zRot = Mth.lerp(CLB, this.legr0.zRot, -0.45F);
            this.legl1.xRot = Mth.lerp(CLB, this.legl1.xRot, 1.3F + Math.max(0.0F, cs)*0.4F);
            this.legr1.xRot = Mth.lerp(CLB, this.legr1.xRot, 1.3F + Math.max(0.0F, -cs)*0.4F);
            this.neck0.yRot = Mth.lerp(CLB, this.neck0.yRot, 1.4F);
            this.neck0.xRot = Mth.lerp(CLB, this.neck0.xRot, -0.2F);
            this.head.yRot = Mth.lerp(CLB, this.head.yRot, 1.6F);
            this.head.xRot = Mth.lerp(CLB, this.head.xRot, 0.5F);
            this.head.zRot = Mth.lerp(CLB, this.head.zRot, 0.0F);
            this.jaw.xRot = Mth.lerp(CLB, this.jaw.xRot, 0.6F + Mth.sin(age*0.3F)*0.15F);
        }
    }

    @Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        this.root.render(matrices, vertices, light, overlay, color);
    }
}
