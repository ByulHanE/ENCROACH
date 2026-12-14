package com.example.encroach.client.model;

import com.example.encroach.entity.infected.sea.RotmineTurtleEntity;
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
 * 아스피도켈론 모델 (텍스처 128x256).
 * Blockbench 에서 "Java Entity (Mojang mappings)"로 내보낸 코드의 createBodyLayer() 로
 * 교체할 수 있습니다. 부위 이름을 똑같이 맞추면 아래 애니메이션(setupAnim)도 그대로 작동합니다.
 */
public class RotmineTurtleModel extends EntityModel<RotmineTurtleEntity> {
    private final ModelPart root;
    private final ModelPart shell;
    private final ModelPart plL;
    private final ModelPart plR;
    private final ModelPart fplate;
    private final ModelPart neck0;
    private final ModelPart neck1;
    private final ModelPart neck2;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart thr0;
    private final ModelPart thr1;
    private final ModelPart thr2;
    private final ModelPart ffl0;
    private final ModelPart ffl1;
    private final ModelPart ffl2;
    private final ModelPart ffr0;
    private final ModelPart ffr1;
    private final ModelPart ffr2;
    private final ModelPart rfl0;
    private final ModelPart rfl1;
    private final ModelPart rfr0;
    private final ModelPart rfr1;
    private final ModelPart tail0;
    private final ModelPart tail1;
    private final ModelPart tth0;
    private final ModelPart tth1;
    private final ModelPart tth2;
    private final ModelPart tth3;
    private final ModelPart sock0;
    private final ModelPart sac0;
    private final ModelPart gas0;
    private final ModelPart valve0;
    private final ModelPart torn0;
    private final ModelPart lift0;
    private final ModelPart sock1;
    private final ModelPart sac1;
    private final ModelPart gas1;
    private final ModelPart valve1;
    private final ModelPart torn1;
    private final ModelPart lift1;
    private final ModelPart sock2;
    private final ModelPart sac2;
    private final ModelPart gas2;
    private final ModelPart valve2;
    private final ModelPart torn2;
    private final ModelPart lift2;
    private final ModelPart sock3;
    private final ModelPart sac3;
    private final ModelPart gas3;
    private final ModelPart valve3;
    private final ModelPart torn3;
    private final ModelPart lift3;

    public RotmineTurtleModel(ModelPart root) {
        this.root = root;
        this.shell = root.getChild("shell");
        this.plL = this.shell.getChild("plL");
        this.plR = this.shell.getChild("plR");
        this.fplate = this.shell.getChild("fplate");
        this.neck0 = this.shell.getChild("neck_0");
        this.neck1 = this.neck0.getChild("neck_1");
        this.neck2 = this.neck1.getChild("neck_2");
        this.head = this.neck2.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.thr0 = this.jaw.getChild("thr_0");
        this.thr1 = this.thr0.getChild("thr_1");
        this.thr2 = this.thr1.getChild("thr_2");
        this.ffl0 = this.shell.getChild("ffl_0");
        this.ffl1 = this.ffl0.getChild("ffl_1");
        this.ffl2 = this.ffl1.getChild("ffl_2");
        this.ffr0 = this.shell.getChild("ffr_0");
        this.ffr1 = this.ffr0.getChild("ffr_1");
        this.ffr2 = this.ffr1.getChild("ffr_2");
        this.rfl0 = this.shell.getChild("rfl_0");
        this.rfl1 = this.rfl0.getChild("rfl_1");
        this.rfr0 = this.shell.getChild("rfr_0");
        this.rfr1 = this.rfr0.getChild("rfr_1");
        this.tail0 = this.shell.getChild("tail_0");
        this.tail1 = this.tail0.getChild("tail_1");
        this.tth0 = this.tail1.getChild("tth_0");
        this.tth1 = this.tth0.getChild("tth_1");
        this.tth2 = this.tth1.getChild("tth_2");
        this.tth3 = this.tth2.getChild("tth_3");
        this.sock0 = this.shell.getChild("sock0");
        this.sac0 = this.sock0.getChild("sac0");
        this.gas0 = this.sac0.getChild("gas0");
        this.valve0 = this.sac0.getChild("valve0");
        this.torn0 = this.sock0.getChild("torn0");
        this.lift0 = this.sock0.getChild("lift0");
        this.sock1 = this.shell.getChild("sock1");
        this.sac1 = this.sock1.getChild("sac1");
        this.gas1 = this.sac1.getChild("gas1");
        this.valve1 = this.sac1.getChild("valve1");
        this.torn1 = this.sock1.getChild("torn1");
        this.lift1 = this.sock1.getChild("lift1");
        this.sock2 = this.shell.getChild("sock2");
        this.sac2 = this.sock2.getChild("sac2");
        this.gas2 = this.sac2.getChild("gas2");
        this.valve2 = this.sac2.getChild("valve2");
        this.torn2 = this.sock2.getChild("torn2");
        this.lift2 = this.sock2.getChild("lift2");
        this.sock3 = this.shell.getChild("sock3");
        this.sac3 = this.sock3.getChild("sac3");
        this.gas3 = this.sac3.getChild("gas3");
        this.valve3 = this.sac3.getChild("valve3");
        this.torn3 = this.sock3.getChild("torn3");
        this.lift3 = this.sock3.getChild("lift3");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition r = modelData.getRoot();
        PartDefinition shellData = r.addOrReplaceChild("shell", CubeListBuilder.create().texOffs(0, 0).addBox(-10.5F, -1.0F, -13.0F, 21.0F, 3.0F, 26.0F).texOffs(0, 29).addBox(-8.5F, -5.0F, -11.0F, 17.0F, 4.0F, 22.0F).texOffs(0, 78).addBox(-5.0F, -7.0F, -8.0F, 10.0F, 2.0F, 16.0F).texOffs(82, 155).addBox(-1.0F, -7.6F, 0.5F, 2.0F, 1.0F, 1.4F).texOffs(88, 155).addBox(-1.0F, -7.6F, 2.6F, 2.0F, 1.0F, 1.4F).texOffs(94, 155).addBox(-1.0F, -7.6F, 4.7F, 2.0F, 1.0F, 1.4F).texOffs(100, 155).addBox(-1.0F, -7.6F, 6.8F, 2.0F, 1.0F, 1.4F).texOffs(8, 158).addBox(-7.0F, -6.4F, 1.4F, 6.0F, 1.0F, 1.0F).texOffs(22, 158).addBox(-7.0F, -6.4F, 3.6F, 6.0F, 1.0F, 1.0F).texOffs(36, 158).addBox(-7.0F, -6.4F, 5.8F, 6.0F, 1.0F, 1.0F).texOffs(0, 116).addBox(-7.2F, -6.0F, 0.4F, 6.4F, 1.0F, 7.6F).texOffs(116, 143).addBox(2.0F, -6.2F, -8.8F, 3.0F, 2.0F, 2.4F).texOffs(82, 148).addBox(-4.4F, -5.8F, -7.4F, 2.0F, 1.2F, 2.0F).texOffs(0, 148).addBox(4.6F, -5.4F, 2.0F, 2.6F, 1.4F, 3.0F).texOffs(74, 155).addBox(5.4F, -6.4F, 2.6F, 1.6F, 1.2F, 1.6F),
                PartPose.offsetAndRotation(0.0F, 19.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition plLData = shellData.addOrReplaceChild("plL", CubeListBuilder.create().texOffs(0, 55).addBox(0.0F, 0.0F, -11.0F, 9.0F, 1.4F, 22.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition plRData = shellData.addOrReplaceChild("plR", CubeListBuilder.create().texOffs(62, 55).addBox(-9.0F, 0.0F, -11.0F, 9.0F, 1.4F, 22.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition fplateData = shellData.addOrReplaceChild("fplate", CubeListBuilder.create().texOffs(32, 143).addBox(-6.5F, -1.6F, -3.5F, 13.0F, 1.6F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -4.2F, -10.5F, -0.35F, 0.00F, 0.00F));
        PartDefinition neck0Data = shellData.addOrReplaceChild("neck_0", CubeListBuilder.create().texOffs(0, 124).addBox(-2.1F, -0.5F, -2.1F, 4.2F, 3.6F, 4.2F),
                PartPose.offsetAndRotation(0.0F, -0.6F, -12.0F, -1.75F, 0.00F, 0.00F));
        PartDefinition neck1Data = neck0Data.addOrReplaceChild("neck_1", CubeListBuilder.create().texOffs(16, 124).addBox(-1.9F, -0.5F, -1.9F, 3.8F, 3.6F, 3.8F),
                PartPose.offsetAndRotation(0.0F, 2.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition neck2Data = neck1Data.addOrReplaceChild("neck_2", CubeListBuilder.create().texOffs(28, 124).addBox(-1.7F, -0.5F, -1.7F, 3.4F, 3.6F, 3.4F),
                PartPose.offsetAndRotation(0.0F, 2.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition headData = neck2Data.addOrReplaceChild("head", CubeListBuilder.create().texOffs(76, 78).addBox(-3.0F, -4.2F, -6.5F, 6.0F, 4.8F, 7.5F).texOffs(66, 143).addBox(-2.6F, -2.2F, -9.4F, 5.2F, 2.4F, 3.2F).texOffs(90, 148).addBox(0.4F, -3.2F, -8.8F, 2.0F, 1.2F, 2.0F).texOffs(50, 158).addBox(-2.2F, -0.4F, -8.9F, 4.4F, 1.0F, 1.0F).texOffs(60, 158).addBox(-3.4F, -3.0F, -4.6F, 1.0F, 1.0F, 1.0F).texOffs(64, 158).addBox(2.4F, -3.0F, -4.6F, 1.0F, 1.0F, 1.0F).texOffs(66, 155).addBox(-1.0F, -4.8F, -3.0F, 2.4F, 1.0F, 2.0F).texOffs(106, 155).addBox(-2.0F, -0.6F, -8.4F, 1.0F, 1.2F, 1.0F).texOffs(110, 155).addBox(-0.8F, -0.6F, -8.4F, 1.0F, 1.2F, 1.0F).texOffs(114, 155).addBox(0.4F, -0.6F, -8.4F, 1.0F, 1.2F, 1.0F).texOffs(68, 158).addBox(1.4F, -0.4F, -8.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.5F, 0.0F, 1.75F, 0.00F, 0.00F));
        PartDefinition jawData = headData.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(34, 116).addBox(-2.4F, 0.0F, -6.8F, 4.8F, 1.4F, 6.8F).texOffs(118, 155).addBox(-1.7F, -1.1F, -6.4F, 1.0F, 1.2F, 1.0F).texOffs(122, 155).addBox(-0.5F, -1.1F, -6.4F, 1.0F, 1.2F, 1.0F).texOffs(0, 158).addBox(0.7F, -1.1F, -6.4F, 1.0F, 1.2F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.6F, -2.5F, 0.45F, 0.00F, 0.00F));
        PartDefinition thr0Data = jawData.addOrReplaceChild("thr_0", CubeListBuilder.create().texOffs(104, 143).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.6F, 1.0F),
                PartPose.offsetAndRotation(0.4F, 0.2F, -6.0F, 1.10F, 0.00F, 0.15F));
        PartDefinition thr1Data = thr0Data.addOrReplaceChild("thr_1", CubeListBuilder.create().texOffs(108, 143).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition thr2Data = thr1Data.addOrReplaceChild("thr_2", CubeListBuilder.create().texOffs(112, 143).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.6F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition ffl0Data = shellData.addOrReplaceChild("ffl_0", CubeListBuilder.create().texOffs(102, 78).addBox(-0.8F, -0.5F, -2.6F, 1.6F, 6.0F, 5.2F),
                PartPose.offsetAndRotation(9.6F, 0.6F, -7.5F, 0.00F, 0.00F, -1.57F));
        PartDefinition ffl1Data = ffl0Data.addOrReplaceChild("ffl_1", CubeListBuilder.create().texOffs(52, 78).addBox(-0.7F, -0.5F, -2.8F, 1.4F, 7.0F, 5.6F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition ffl2Data = ffl1Data.addOrReplaceChild("ffl_2", CubeListBuilder.create().texOffs(96, 96).addBox(-0.6F, -0.5F, -2.3F, 1.2F, 6.0F, 4.6F).texOffs(98, 148).addBox(-0.5F, 5.6F, -1.8F, 1.0F, 2.2F, 1.0F).texOffs(102, 148).addBox(-0.5F, 5.6F, -0.2F, 1.0F, 2.2F, 1.0F).texOffs(106, 148).addBox(-0.5F, 5.6F, 1.4F, 1.0F, 2.2F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition ffr0Data = shellData.addOrReplaceChild("ffr_0", CubeListBuilder.create().texOffs(114, 78).addBox(-0.8F, -0.5F, -2.6F, 1.6F, 6.0F, 5.2F),
                PartPose.offsetAndRotation(-9.6F, 0.6F, -7.5F, 0.00F, 0.00F, 1.57F));
        PartDefinition ffr1Data = ffr0Data.addOrReplaceChild("ffr_1", CubeListBuilder.create().texOffs(64, 78).addBox(-0.7F, -0.5F, -2.8F, 1.4F, 7.0F, 5.6F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition ffr2Data = ffr1Data.addOrReplaceChild("ffr_2", CubeListBuilder.create().texOffs(106, 96).addBox(-0.6F, -0.5F, -2.3F, 1.2F, 6.0F, 4.6F).texOffs(110, 148).addBox(-0.5F, 5.6F, -1.8F, 1.0F, 2.2F, 1.0F).texOffs(114, 148).addBox(-0.5F, 5.6F, -0.2F, 1.0F, 2.2F, 1.0F).texOffs(118, 148).addBox(-0.5F, 5.6F, 1.4F, 1.0F, 2.2F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition rfl0Data = shellData.addOrReplaceChild("rfl_0", CubeListBuilder.create().texOffs(116, 96).addBox(-0.7F, -0.5F, -2.1F, 1.4F, 5.0F, 4.2F),
                PartPose.offsetAndRotation(8.2F, 1.0F, 9.5F, 0.00F, 0.00F, -1.57F));
        PartDefinition rfl1Data = rfl0Data.addOrReplaceChild("rfl_1", CubeListBuilder.create().texOffs(26, 116).addBox(-0.6F, -0.5F, -1.8F, 1.2F, 5.0F, 3.6F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition rfr0Data = shellData.addOrReplaceChild("rfr_0", CubeListBuilder.create().texOffs(0, 107).addBox(-0.7F, -0.5F, -2.1F, 1.4F, 5.0F, 4.2F),
                PartPose.offsetAndRotation(-8.2F, 1.0F, 9.5F, 0.00F, 0.00F, 1.57F));
        PartDefinition rfr1Data = rfr0Data.addOrReplaceChild("rfr_1", CubeListBuilder.create().texOffs(82, 143).addBox(-0.6F, -0.5F, -1.2F, 1.2F, 3.0F, 2.4F).texOffs(78, 155).addBox(-0.6F, 1.4F, -1.4F, 1.2F, 1.4F, 1.2F).texOffs(4, 158).addBox(-0.5F, 2.6F, 0.2F, 1.0F, 1.2F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail0Data = shellData.addOrReplaceChild("tail_0", CubeListBuilder.create().texOffs(40, 124).addBox(-1.8F, -0.5F, -1.3F, 3.6F, 4.0F, 2.6F),
                PartPose.offsetAndRotation(0.0F, 0.4F, 12.5F, 1.57F, 0.00F, 0.00F));
        PartDefinition tail1Data = tail0Data.addOrReplaceChild("tail_1", CubeListBuilder.create().texOffs(14, 137).addBox(-1.2F, -0.5F, -1.0F, 2.4F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tth0Data = tail1Data.addOrReplaceChild("tth_0", CubeListBuilder.create().texOffs(88, 143).addBox(-0.6F, -0.5F, -0.6F, 1.2F, 4.0F, 1.2F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tth1Data = tth0Data.addOrReplaceChild("tth_1", CubeListBuilder.create().texOffs(92, 143).addBox(-0.5F, -0.5F, -0.5F, 1.1F, 4.0F, 1.1F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tth2Data = tth1Data.addOrReplaceChild("tth_2", CubeListBuilder.create().texOffs(96, 143).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tth3Data = tth2Data.addOrReplaceChild("tth_3", CubeListBuilder.create().texOffs(100, 143).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition sock0Data = shellData.addOrReplaceChild("sock0", CubeListBuilder.create().texOffs(50, 124).addBox(-2.8F, -0.6F, -2.8F, 5.6F, 1.0F, 5.6F),
                PartPose.offsetAndRotation(5.6F, -5.4F, -6.6F, 0.00F, 0.00F, 0.00F));
        PartDefinition sac0Data = sock0Data.addOrReplaceChild("sac0", CubeListBuilder.create().texOffs(0, 96).addBox(-3.0F, -6.0F, -3.0F, 6.0F, 5.0F, 6.0F).texOffs(22, 137).addBox(-2.2F, -7.0F, -2.2F, 4.4F, 1.2F, 4.4F).texOffs(38, 137).addBox(-2.2F, -1.2F, -2.2F, 4.4F, 1.2F, 4.4F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition gas0Data = sac0Data.addOrReplaceChild("gas0", CubeListBuilder.create().texOffs(54, 116).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -3.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition valve0Data = sac0Data.addOrReplaceChild("valve0", CubeListBuilder.create().texOffs(34, 148).addBox(-1.0F, -1.4F, -1.0F, 2.0F, 1.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition torn0Data = sock0Data.addOrReplaceChild("torn0", CubeListBuilder.create().texOffs(10, 107).addBox(-3.2F, -2.2F, -3.2F, 6.4F, 2.2F, 6.4F).texOffs(10, 148).addBox(-3.6F, -1.0F, -1.0F, 1.0F, 1.6F, 2.4F).texOffs(42, 148).addBox(2.6F, -1.4F, -2.0F, 1.0F, 2.0F, 1.6F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition lift0Data = sock0Data.addOrReplaceChild("lift0", CubeListBuilder.create().texOffs(0, 152).addBox(-4.6F, -1.2F, -4.6F, 9.2F, 1.2F, 2.0F).texOffs(22, 152).addBox(-4.6F, -1.2F, 2.6F, 9.2F, 1.2F, 2.0F).texOffs(20, 131).addBox(-4.6F, -1.2F, -2.6F, 2.0F, 1.2F, 5.2F).texOffs(34, 131).addBox(2.6F, -1.2F, -2.6F, 2.0F, 1.2F, 5.2F),
                PartPose.offsetAndRotation(0.0F, 0.4F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition sock1Data = shellData.addOrReplaceChild("sock1", CubeListBuilder.create().texOffs(70, 124).addBox(-2.8F, -0.6F, -2.8F, 5.6F, 1.0F, 5.6F),
                PartPose.offsetAndRotation(-5.6F, -5.4F, -6.6F, 0.00F, 0.00F, 0.00F));
        PartDefinition sac1Data = sock1Data.addOrReplaceChild("sac1", CubeListBuilder.create().texOffs(24, 96).addBox(-3.0F, -6.0F, -3.0F, 6.0F, 5.0F, 6.0F).texOffs(54, 137).addBox(-2.2F, -7.0F, -2.2F, 4.4F, 1.2F, 4.4F).texOffs(70, 137).addBox(-2.2F, -1.2F, -2.2F, 4.4F, 1.2F, 4.4F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition gas1Data = sac1Data.addOrReplaceChild("gas1", CubeListBuilder.create().texOffs(70, 116).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -3.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition valve1Data = sac1Data.addOrReplaceChild("valve1", CubeListBuilder.create().texOffs(46, 148).addBox(-1.0F, -1.4F, -1.0F, 2.0F, 1.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition torn1Data = sock1Data.addOrReplaceChild("torn1", CubeListBuilder.create().texOffs(34, 107).addBox(-3.2F, -2.2F, -3.2F, 6.4F, 2.2F, 6.4F).texOffs(16, 148).addBox(-3.6F, -1.0F, -1.0F, 1.0F, 1.6F, 2.4F).texOffs(54, 148).addBox(2.6F, -1.4F, -2.0F, 1.0F, 2.0F, 1.6F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition lift1Data = sock1Data.addOrReplaceChild("lift1", CubeListBuilder.create().texOffs(44, 152).addBox(-4.6F, -1.2F, -4.6F, 9.2F, 1.2F, 2.0F).texOffs(66, 152).addBox(-4.6F, -1.2F, 2.6F, 9.2F, 1.2F, 2.0F).texOffs(48, 131).addBox(-4.6F, -1.2F, -2.6F, 2.0F, 1.2F, 5.2F).texOffs(62, 131).addBox(2.6F, -1.2F, -2.6F, 2.0F, 1.2F, 5.2F),
                PartPose.offsetAndRotation(0.0F, 0.4F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition sock2Data = shellData.addOrReplaceChild("sock2", CubeListBuilder.create().texOffs(90, 124).addBox(-2.8F, -0.6F, -2.8F, 5.6F, 1.0F, 5.6F),
                PartPose.offsetAndRotation(5.6F, -5.4F, 6.6F, 0.00F, 0.00F, 0.00F));
        PartDefinition sac2Data = sock2Data.addOrReplaceChild("sac2", CubeListBuilder.create().texOffs(48, 96).addBox(-3.0F, -6.0F, -3.0F, 6.0F, 5.0F, 6.0F).texOffs(86, 137).addBox(-2.2F, -7.0F, -2.2F, 4.4F, 1.2F, 4.4F).texOffs(102, 137).addBox(-2.2F, -1.2F, -2.2F, 4.4F, 1.2F, 4.4F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition gas2Data = sac2Data.addOrReplaceChild("gas2", CubeListBuilder.create().texOffs(86, 116).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -3.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition valve2Data = sac2Data.addOrReplaceChild("valve2", CubeListBuilder.create().texOffs(58, 148).addBox(-1.0F, -1.4F, -1.0F, 2.0F, 1.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition torn2Data = sock2Data.addOrReplaceChild("torn2", CubeListBuilder.create().texOffs(58, 107).addBox(-3.2F, -2.2F, -3.2F, 6.4F, 2.2F, 6.4F).texOffs(22, 148).addBox(-3.6F, -1.0F, -1.0F, 1.0F, 1.6F, 2.4F).texOffs(66, 148).addBox(2.6F, -1.4F, -2.0F, 1.0F, 2.0F, 1.6F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition lift2Data = sock2Data.addOrReplaceChild("lift2", CubeListBuilder.create().texOffs(88, 152).addBox(-4.6F, -1.2F, -4.6F, 9.2F, 1.2F, 2.0F).texOffs(0, 155).addBox(-4.6F, -1.2F, 2.6F, 9.2F, 1.2F, 2.0F).texOffs(76, 131).addBox(-4.6F, -1.2F, -2.6F, 2.0F, 1.2F, 5.2F).texOffs(90, 131).addBox(2.6F, -1.2F, -2.6F, 2.0F, 1.2F, 5.2F),
                PartPose.offsetAndRotation(0.0F, 0.4F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition sock3Data = shellData.addOrReplaceChild("sock3", CubeListBuilder.create().texOffs(0, 131).addBox(-2.8F, -0.6F, -2.8F, 5.6F, 1.0F, 5.6F),
                PartPose.offsetAndRotation(-5.6F, -5.4F, 6.6F, 0.00F, 0.00F, 0.00F));
        PartDefinition sac3Data = sock3Data.addOrReplaceChild("sac3", CubeListBuilder.create().texOffs(72, 96).addBox(-3.0F, -6.0F, -3.0F, 6.0F, 5.0F, 6.0F).texOffs(0, 143).addBox(-2.2F, -7.0F, -2.2F, 4.4F, 1.2F, 4.4F).texOffs(16, 143).addBox(-2.2F, -1.2F, -2.2F, 4.4F, 1.2F, 4.4F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition gas3Data = sac3Data.addOrReplaceChild("gas3", CubeListBuilder.create().texOffs(102, 116).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -3.6F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition valve3Data = sac3Data.addOrReplaceChild("valve3", CubeListBuilder.create().texOffs(70, 148).addBox(-1.0F, -1.4F, -1.0F, 2.0F, 1.6F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition torn3Data = sock3Data.addOrReplaceChild("torn3", CubeListBuilder.create().texOffs(82, 107).addBox(-3.2F, -2.2F, -3.2F, 6.4F, 2.2F, 6.4F).texOffs(28, 148).addBox(-3.6F, -1.0F, -1.0F, 1.0F, 1.6F, 2.4F).texOffs(78, 148).addBox(2.6F, -1.4F, -2.0F, 1.0F, 2.0F, 1.6F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition lift3Data = sock3Data.addOrReplaceChild("lift3", CubeListBuilder.create().texOffs(22, 155).addBox(-4.6F, -1.2F, -4.6F, 9.2F, 1.2F, 2.0F).texOffs(44, 155).addBox(-4.6F, -1.2F, 2.6F, 9.2F, 1.2F, 2.0F).texOffs(104, 131).addBox(-4.6F, -1.2F, -2.6F, 2.0F, 1.2F, 5.2F).texOffs(0, 137).addBox(2.6F, -1.2F, -2.6F, 2.0F, 1.2F, 5.2F),
                PartPose.offsetAndRotation(0.0F, 0.4F, 0.0F, 0.00F, 0.00F, 0.00F));
        return LayerDefinition.create(modelData, 128, 256);
    }

    @Override
    public void setupAnim(RotmineTurtleEntity entity, float limbAngle, float limbDistance,
                          float age, float headYaw, float headPitch) {
        float attack = entity.isAggressive() ? 1.0F : 0.0F;
        float strike = attack;
        float hurt = entity.hurtTime > 0 ? entity.hurtTime / 10.0F : 0.0F;
        float death = Math.min(1.0F, entity.deathTime / 20.0F);
        float swing = this.attackTime;
        float swim = entity.getSwimAnim(age - entity.tickCount);
        float land = entity.getLandAnim(age - entity.tickCount);
        float dth = entity.getDeathAnim(age - entity.tickCount);
        float ret = entity.getRetractAnim(age - entity.tickCount);
        float tired = entity.getTiredAnim(age - entity.tickCount);
        float spin = entity.getSpinAnim(age - entity.tickCount);
        float spa = entity.getSpinAngle(age - entity.tickCount);
        float camo = entity.getCamoAnim(age - entity.tickCount);
        float stun = entity.getStunAnim(age - entity.tickCount);
        float s0 = entity.getSacFill(0, age - entity.tickCount);
        float w0 = entity.getSacSwell(0, age - entity.tickCount);
        float s1 = entity.getSacFill(1, age - entity.tickCount);
        float w1 = entity.getSacSwell(1, age - entity.tickCount);
        float s2 = entity.getSacFill(2, age - entity.tickCount);
        float w2 = entity.getSacSwell(2, age - entity.tickCount);
        float s3 = entity.getSacFill(3, age - entity.tickCount);
        float w3 = entity.getSacSwell(3, age - entity.tickCount);
        float aim = entity.getFxT(0, age - entity.tickCount);
        float att = entity.getFxT(1, age - entity.tickCount);
        float bl = entity.getFxT(2, age - entity.tickCount);
        float pop = entity.getFxT(3, age - entity.tickCount);
        float ST = age*0.035F;
        float SW = age*0.32F;
        float STR = Mth.sin(SW)*swim*(1.0F-ret)*(1.0F-tired);
        float IDL = Mth.sin(ST)*(1.0F-swim)*(1.0F-ret);
        float FOLD = Math.max(ret, Math.max(camo, spin));
        float REC = Curve.ease(bl, 0F,0F, 2F,1F, 8F,0.4F, 14F,0F);
        float AT = Curve.ease(att, 0F,0F, 3F,1F, 15F,1F, 17F,0F);
        float FLIP = tired;
        float FLAIL = Mth.sin(age*0.9F)*tired;
        float LIMP = Curve.ease(dth, 0F,0F, 0.2F,1F);
        float SINK = Curve.ease(dth, 0.6F,0F, 1.0F,1F);
        float SHK = Mth.sin(age*1.3F)*0.35F*stun;
        this.shell.y = 19.0F+Mth.sin(age*0.05F)*0.4F*(1.0F-camo)+camo*1.5F+SINK*1.0F-FLIP*2.0F;
        this.shell.zRot = FLIP*3.1416F+FLAIL*0.06F+Mth.sin(SW*0.5F)*0.05F*swim;
        this.shell.xRot = -REC*0.3F+Mth.sin(SW)*0.05F*swim+land*0.05F+LIMP*0.08F;
        this.shell.yRot = spa;
        this.plL.zRot = -FLIP*0.28F;
        this.plR.zRot = FLIP*0.28F;
        this.fplate.xRot = -0.35F-AT*0.25F-Math.max(w0, w1)*0.15F+Curve.ease(dth, 0.5F,0F, 0.8F,1F)*0.9F;
        this.fplate.y = -4.2F+Curve.ease(dth, 0.5F,0F, 0.9F,1F)*6.0F;
        this.neck0.z = -12.0F+FOLD*6.5F+hurt*3.0F-AT*1.5F;
        this.neck0.xRot = -1.75F+Mth.sin(age*0.04F)*0.06F+LIMP*0.9F-FOLD*0.2F+FLAIL*0.3F;
        this.neck0.yRot = Mth.sin(age*0.025F)*0.25F*(1.0F-FOLD)+SHK;
        this.neck1.xRot = Mth.sin(age*0.04F+0.8F)*0.06F+LIMP*0.3F;
        this.neck2.xRot = Mth.sin(age*0.04F+1.6F)*0.05F+LIMP*0.3F;
        this.head.xRot = 1.75F-FOLD*0.1F+LIMP*0.2F;
        this.head.yRot = SHK*1.2F;
        this.jaw.xRot = 0.45F+Mth.sin(age*0.07F)*0.08F+AT*0.35F+REC*0.3F+LIMP*0.4F;
        this.thr0.xRot = 1.1F+Mth.sin(age*0.13F+0.0F)*0.35F+swim*0.25F;
        this.thr0.zRot = Mth.sin(age*0.1F+0.0F)*0.3F;
        this.thr1.xRot = Mth.sin(age*0.13F+0.9F)*0.35F+swim*0.25F;
        this.thr1.zRot = Mth.sin(age*0.1F+1.3F)*0.3F;
        this.thr2.xRot = Mth.sin(age*0.13F+1.8F)*0.35F+swim*0.25F;
        this.thr2.zRot = Mth.sin(age*0.1F+2.6F)*0.3F;
        this.ffl0.zRot = -1.0F*1.57F+(1.0F)*(Mth.sin(SW)*0.75F*swim*(1.0F-FOLD)+Mth.sin(ST+0.00F)*0.22F*(1.0F-swim)*(1.0F-FOLD)-AT*0.25F+FLAIL*0.7F-LIMP*0.5F+land*0.35F+FOLD*0.15F);
        this.ffl0.xRot = 0.15F+FOLD*1.15F-AT*0.6F+Mth.sin(SW+1.2F)*0.3F*swim+LIMP*0.3F;
        this.ffl1.zRot = (1.0F)*(Mth.sin(SW-0.9F)*0.35F*swim+Mth.sin(ST-0.9F+0.00F)*0.12F*(1.0F-swim)+AT*0.5F+FLAIL*0.4F-LIMP*0.3F);
        this.ffl1.xRot = FOLD*0.25F-AT*0.3F;
        this.ffl2.zRot = (1.0F)*(Mth.sin(SW-1.8F)*0.4F*swim+Mth.sin(ST-1.8F+0.00F)*0.12F*(1.0F-swim)+AT*0.7F);
        this.ffr0.zRot = 1.0F*1.57F+(-1.0F)*(Mth.sin(SW)*0.75F*swim*(1.0F-FOLD)+Mth.sin(ST+3.14F)*0.22F*(1.0F-swim)*(1.0F-FOLD)-AT*0.25F+FLAIL*0.7F-LIMP*0.5F+land*0.35F+FOLD*0.15F);
        this.ffr0.xRot = 0.15F+FOLD*1.15F-AT*0.6F+Mth.sin(SW+1.2F)*0.3F*swim+LIMP*0.3F;
        this.ffr1.zRot = (-1.0F)*(Mth.sin(SW-0.9F)*0.35F*swim+Mth.sin(ST-0.9F+3.14F)*0.12F*(1.0F-swim)+AT*0.5F+FLAIL*0.4F-LIMP*0.3F);
        this.ffr1.xRot = FOLD*0.25F-AT*0.3F;
        this.ffr2.zRot = (-1.0F)*(Mth.sin(SW-1.8F)*0.4F*swim+Mth.sin(ST-1.8F+3.14F)*0.12F*(1.0F-swim)+AT*0.7F);
        this.rfl0.zRot = -1.0F*1.57F+(1.0F)*(Mth.sin(SW+1.6F)*0.35F*swim+FLAIL*0.6F-LIMP*0.3F+FOLD*0.1F);
        this.rfl0.xRot = 0.7F+FOLD*0.7F;
        this.rfl1.zRot = (1.0F)*(Mth.sin(SW+0.7F)*0.3F*swim);
        this.rfr0.zRot = 1.0F*1.57F+(-1.0F)*(Mth.sin(SW+1.6F)*0.35F*swim+FLAIL*0.6F-LIMP*0.3F+FOLD*0.1F);
        this.rfr0.xRot = 0.7F+FOLD*0.7F;
        this.rfr1.zRot = (-1.0F)*(Mth.sin(SW+0.7F)*0.3F*swim);
        this.tail0.xRot = 1.57F+Mth.sin(SW)*0.12F*swim+FOLD*0.3F;
        this.tail0.yRot = Mth.sin(age*0.06F)*0.15F+Mth.sin(SW)*0.2F*swim;
        this.tth0.xRot = Mth.sin(age*0.1F-0.0F)*0.25F+swim*0.15F;
        this.tth0.zRot = Mth.sin(age*0.08F-0.0F)*0.3F;
        this.tth1.xRot = Mth.sin(age*0.1F-0.8F)*0.25F+swim*0.15F;
        this.tth1.zRot = Mth.sin(age*0.08F-1.1F)*0.3F;
        this.tth2.xRot = Mth.sin(age*0.1F-1.6F)*0.25F+swim*0.15F;
        this.tth2.zRot = Mth.sin(age*0.08F-2.2F)*0.3F;
        this.tth3.xRot = Mth.sin(age*0.1F-2.4F)*0.25F+swim*0.15F;
        this.tth3.zRot = Mth.sin(age*0.08F-3.3F)*0.3F;
        this.sac0.xScale = s0*(1.0F+Math.max(0.0F, Mth.sin(age*0.1F-0.000F))*0.08F+w0*0.6F+Mth.sin(SW)*0.04F*swim-land*0.2F);
        this.sac0.yScale = s0*(1.0F+Math.max(0.0F, Mth.sin(age*0.1F-0.000F))*0.08F+w0*0.6F+Mth.sin(SW)*0.04F*swim-land*0.2F);
        this.sac0.zScale = s0*(1.0F+Math.max(0.0F, Mth.sin(age*0.1F-0.000F))*0.08F+w0*0.6F+Mth.sin(SW)*0.04F*swim-land*0.2F);
        this.gas0.yRot = age*0.15F+0F;
        this.valve0.y = -7.0F+w0*-0.5F;
        this.torn0.xScale = (1.0F-s0);
        this.torn0.yScale = (1.0F-s0);
        this.torn0.zScale = (1.0F-s0);
        this.lift0.y = 0.4F-w0*1.2F-Math.max(0.0F, Mth.sin(age*0.1F-0.000F))*0.08F*4.0F;
        this.lift0.xRot = w0*0.15F*1F;
        this.sac1.xScale = s1*(1.0F+Math.max(0.0F, Mth.sin(age*0.1F-1.571F))*0.08F+w1*0.6F+Mth.sin(SW)*0.04F*swim-land*0.2F);
        this.sac1.yScale = s1*(1.0F+Math.max(0.0F, Mth.sin(age*0.1F-1.571F))*0.08F+w1*0.6F+Mth.sin(SW)*0.04F*swim-land*0.2F);
        this.sac1.zScale = s1*(1.0F+Math.max(0.0F, Mth.sin(age*0.1F-1.571F))*0.08F+w1*0.6F+Mth.sin(SW)*0.04F*swim-land*0.2F);
        this.gas1.yRot = age*0.15F+1F;
        this.valve1.y = -7.0F+w1*-0.5F;
        this.torn1.xScale = (1.0F-s1);
        this.torn1.yScale = (1.0F-s1);
        this.torn1.zScale = (1.0F-s1);
        this.lift1.y = 0.4F-w1*1.2F-Math.max(0.0F, Mth.sin(age*0.1F-1.571F))*0.08F*4.0F;
        this.lift1.xRot = w1*0.15F*-1F;
        this.sac2.xScale = s2*(1.0F+Math.max(0.0F, Mth.sin(age*0.1F-4.713F))*0.08F+w2*0.6F+Mth.sin(SW)*0.04F*swim-land*0.2F);
        this.sac2.yScale = s2*(1.0F+Math.max(0.0F, Mth.sin(age*0.1F-4.713F))*0.08F+w2*0.6F+Mth.sin(SW)*0.04F*swim-land*0.2F);
        this.sac2.zScale = s2*(1.0F+Math.max(0.0F, Mth.sin(age*0.1F-4.713F))*0.08F+w2*0.6F+Mth.sin(SW)*0.04F*swim-land*0.2F);
        this.gas2.yRot = age*0.15F+2F;
        this.valve2.y = -7.0F+w2*-0.5F;
        this.torn2.xScale = (1.0F-s2);
        this.torn2.yScale = (1.0F-s2);
        this.torn2.zScale = (1.0F-s2);
        this.lift2.y = 0.4F-w2*1.2F-Math.max(0.0F, Mth.sin(age*0.1F-4.713F))*0.08F*4.0F;
        this.lift2.xRot = w2*0.15F*1F;
        this.sac3.xScale = s3*(1.0F+Math.max(0.0F, Mth.sin(age*0.1F-3.142F))*0.08F+w3*0.6F+Mth.sin(SW)*0.04F*swim-land*0.2F);
        this.sac3.yScale = s3*(1.0F+Math.max(0.0F, Mth.sin(age*0.1F-3.142F))*0.08F+w3*0.6F+Mth.sin(SW)*0.04F*swim-land*0.2F);
        this.sac3.zScale = s3*(1.0F+Math.max(0.0F, Mth.sin(age*0.1F-3.142F))*0.08F+w3*0.6F+Mth.sin(SW)*0.04F*swim-land*0.2F);
        this.gas3.yRot = age*0.15F+3F;
        this.valve3.y = -7.0F+w3*-0.5F;
        this.torn3.xScale = (1.0F-s3);
        this.torn3.yScale = (1.0F-s3);
        this.torn3.zScale = (1.0F-s3);
        this.lift3.y = 0.4F-w3*1.2F-Math.max(0.0F, Mth.sin(age*0.1F-3.142F))*0.08F*4.0F;
        this.lift3.xRot = w3*0.15F*-1F;
    }

    @Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        this.root.render(matrices, vertices, light, overlay, color);
    }
}
