package com.example.encroach.client.model;

import com.example.encroach.entity.infected.EncroachTumorEntity;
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
 * 잠식 종양 모델 (텍스처 64x64).
 * Blockbench 에서 "Java Entity (Mojang mappings)"로 내보낸 코드의 createBodyLayer() 로
 * 교체할 수 있습니다. 부위 이름을 똑같이 맞추면 아래 애니메이션(setupAnim)도 그대로 작동합니다.
 */
public class EncroachTumorModel extends EntityModel<EncroachTumorEntity> {
    private final ModelPart root;
    private final ModelPart base;
    private final ModelPart bulb;
    private final ModelPart pt0;
    private final ModelPart pt1;
    private final ModelPart pt2;
    private final ModelPart pt3;
    private final ModelPart rt00;
    private final ModelPart rt01;
    private final ModelPart rt10;
    private final ModelPart rt11;
    private final ModelPart rt20;
    private final ModelPart rt21;
    private final ModelPart rt30;
    private final ModelPart rt31;

    public EncroachTumorModel(ModelPart root) {
        this.root = root;
        this.base = root.getChild("base");
        this.bulb = this.base.getChild("bulb");
        this.pt0 = this.bulb.getChild("pt0");
        this.pt1 = this.bulb.getChild("pt1");
        this.pt2 = this.bulb.getChild("pt2");
        this.pt3 = this.bulb.getChild("pt3");
        this.rt00 = this.base.getChild("rt0_0");
        this.rt01 = this.rt00.getChild("rt0_1");
        this.rt10 = this.base.getChild("rt1_0");
        this.rt11 = this.rt10.getChild("rt1_1");
        this.rt20 = this.base.getChild("rt2_0");
        this.rt21 = this.rt20.getChild("rt2_1");
        this.rt30 = this.base.getChild("rt3_0");
        this.rt31 = this.rt30.getChild("rt3_1");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition r = modelData.getRoot();
        PartDefinition baseData = r.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 16).addBox(-6.0F, -1.5F, -6.0F, 12.0F, 1.5F, 12.0F),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition bulbData = baseData.addOrReplaceChild("bulb", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -7.5F, -4.5F, 9.0F, 7.5F, 9.0F).texOffs(0, 29).addBox(-3.5F, -9.0F, -3.5F, 7.0F, 1.6F, 7.0F).texOffs(38, 37).addBox(-1.0F, -11.0F, -1.0F, 2.0F, 3.0F, 2.0F).texOffs(28, 29).addBox(4.0F, -5.5F, -2.0F, 1.6F, 3.2F, 3.2F).texOffs(32, 37).addBox(-5.6F, -4.2F, 0.2F, 1.6F, 2.6F, 2.6F).texOffs(46, 37).addBox(-2.0F, -6.2F, 4.0F, 3.2F, 3.0F, 1.4F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition pt0Data = bulbData.addOrReplaceChild("pt0", CubeListBuilder.create().texOffs(0, 37).addBox(-1.8F, -4.5F, -0.5F, 3.6F, 4.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -7.5F, -1.6F, 0.00F, 0.00F, 0.00F));
        PartDefinition pt1Data = bulbData.addOrReplaceChild("pt1", CubeListBuilder.create().texOffs(8, 37).addBox(-1.8F, -4.5F, -0.5F, 3.6F, 4.5F, 1.0F),
                PartPose.offsetAndRotation(1.6F, -7.5F, 0.0F, 0.00F, -1.57F, 0.00F));
        PartDefinition pt2Data = bulbData.addOrReplaceChild("pt2", CubeListBuilder.create().texOffs(16, 37).addBox(-1.8F, -4.5F, -0.5F, 3.6F, 4.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -7.5F, 1.6F, 0.00F, 3.14F, 0.00F));
        PartDefinition pt3Data = bulbData.addOrReplaceChild("pt3", CubeListBuilder.create().texOffs(24, 37).addBox(-1.8F, -4.5F, -0.5F, 3.6F, 4.5F, 1.0F),
                PartPose.offsetAndRotation(-1.6F, -7.5F, 0.0F, 0.00F, 1.57F, 0.00F));
        PartDefinition rt00Data = baseData.addOrReplaceChild("rt0_0", CubeListBuilder.create().texOffs(36, 29).addBox(-0.7F, -0.5F, -0.5F, 1.4F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -0.5F, 0.0F, 1.50F, 0.30F, 0.00F));
        PartDefinition rt01Data = rt00Data.addOrReplaceChild("rt0_1", CubeListBuilder.create().texOffs(52, 29).addBox(-0.5F, -0.5F, -0.4F, 1.0F, 5.0F, 0.8F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition rt10Data = baseData.addOrReplaceChild("rt1_0", CubeListBuilder.create().texOffs(40, 29).addBox(-0.7F, -0.5F, -0.5F, 1.4F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -0.5F, 0.0F, 1.50F, 1.90F, 0.00F));
        PartDefinition rt11Data = rt10Data.addOrReplaceChild("rt1_1", CubeListBuilder.create().texOffs(54, 29).addBox(-0.5F, -0.5F, -0.4F, 1.0F, 5.0F, 0.8F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition rt20Data = baseData.addOrReplaceChild("rt2_0", CubeListBuilder.create().texOffs(44, 29).addBox(-0.7F, -0.5F, -0.5F, 1.4F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -0.5F, 0.0F, 1.50F, 3.50F, 0.00F));
        PartDefinition rt21Data = rt20Data.addOrReplaceChild("rt2_1", CubeListBuilder.create().texOffs(56, 29).addBox(-0.5F, -0.5F, -0.4F, 1.0F, 5.0F, 0.8F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition rt30Data = baseData.addOrReplaceChild("rt3_0", CubeListBuilder.create().texOffs(48, 29).addBox(-0.7F, -0.5F, -0.5F, 1.4F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -0.5F, 0.0F, 1.50F, 5.10F, 0.00F));
        PartDefinition rt31Data = rt30Data.addOrReplaceChild("rt3_1", CubeListBuilder.create().texOffs(58, 29).addBox(-0.5F, -0.5F, -0.4F, 1.0F, 5.0F, 0.8F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        return LayerDefinition.create(modelData, 64, 64);
    }

    @Override
    public void setupAnim(EncroachTumorEntity entity, float limbAngle, float limbDistance,
                          float age, float headYaw, float headPitch) {
        float attack = entity.isAggressive() ? 1.0F : 0.0F;
        float strike = attack;
        float hurt = entity.hurtTime > 0 ? entity.hurtTime / 10.0F : 0.0F;
        float death = Math.min(1.0F, entity.deathTime / 20.0F);
        float swing = this.attackTime;
        float dth = entity.getDeathAnim(age - entity.tickCount);
        float em = entity.getFxT(0, age - entity.tickCount);
        float PUL = Math.abs(Mth.sin(age*0.14F));
        float EM = Curve.ease(em, 0F,0F, 4F,1F, 20F,1F, 30F,0F);
        float POP = Curve.ease(dth, 0F,0F, 0.4F,1F, 0.6F,0.2F);
        float FLAT = Curve.ease(dth, 0.45F,0F, 1.0F,1F);
        this.bulb.xScale = 1.0F+PUL*0.06F+POP*0.35F-FLAT*0.4F;
        this.bulb.zScale = 1.0F+PUL*0.06F+POP*0.35F-FLAT*0.4F;
        this.bulb.yScale = 1.0F+PUL*0.04F+POP*0.2F-FLAT*0.75F;
        this.pt0.xRot = -0.35F-PUL*0.12F+EM*1.5F+POP*1.1F;
        this.pt1.xRot = -0.35F-PUL*0.12F+EM*1.5F+POP*1.1F;
        this.pt2.xRot = -0.35F-PUL*0.12F+EM*1.5F+POP*1.1F;
        this.pt3.xRot = -0.35F-PUL*0.12F+EM*1.5F+POP*1.1F;
        this.rt00.xRot = 1.5F+Mth.sin(age*0.1F+0F)*0.04F;
        this.rt01.xRot = -0.15F+Mth.sin(age*0.12F+0.0F)*0.08F;
        this.rt10.xRot = 1.5F+Mth.sin(age*0.1F+1F)*0.04F;
        this.rt11.xRot = -0.15F+Mth.sin(age*0.12F+1.3F)*0.08F;
        this.rt20.xRot = 1.5F+Mth.sin(age*0.1F+2F)*0.04F;
        this.rt21.xRot = -0.15F+Mth.sin(age*0.12F+2.6F)*0.08F;
        this.rt30.xRot = 1.5F+Mth.sin(age*0.1F+3F)*0.04F;
        this.rt31.xRot = -0.15F+Mth.sin(age*0.12F+3.9F)*0.08F;
    }

    @Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        this.root.render(matrices, vertices, light, overlay, color);
    }
}
