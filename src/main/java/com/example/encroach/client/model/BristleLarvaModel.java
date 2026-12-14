package com.example.encroach.client.model;

import com.example.encroach.entity.infected.land.BristleLarvaEntity;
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
 * 가시털 유충 모델 (텍스처 32x32).
 * Blockbench 에서 "Java Entity (Mojang mappings)"로 내보낸 코드의 createBodyLayer() 로
 * 교체할 수 있습니다. 부위 이름을 똑같이 맞추면 아래 애니메이션(setupAnim)도 그대로 작동합니다.
 */
public class BristleLarvaModel extends EntityModel<BristleLarvaEntity> {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart lhead;
    private final ModelPart lju;
    private final ModelPart ljl;
    private final ModelPart s0;
    private final ModelPart lh0;
    private final ModelPart s1;
    private final ModelPart lh1;
    private final ModelPart s2;
    private final ModelPart lh2;
    private final ModelPart s3;
    private final ModelPart lh3;
    private final ModelPart s4;
    private final ModelPart lh4;

    public BristleLarvaModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.lhead = this.body.getChild("lhead");
        this.lju = this.lhead.getChild("lju");
        this.ljl = this.lhead.getChild("ljl");
        this.s0 = this.body.getChild("s0");
        this.lh0 = this.s0.getChild("lh0");
        this.s1 = this.s0.getChild("s1");
        this.lh1 = this.s1.getChild("lh1");
        this.s2 = this.s1.getChild("s2");
        this.lh2 = this.s2.getChild("lh2");
        this.s3 = this.s2.getChild("s3");
        this.lh3 = this.s3.getChild("lh3");
        this.s4 = this.s3.getChild("s4");
        this.lh4 = this.s4.getChild("lh4");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition r = modelData.getRoot();
        PartDefinition bodyData = r.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 22.5F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition lheadData = bodyData.addOrReplaceChild("lhead", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -2.0F, -3.5F, 5.0F, 4.0F, 3.5F).texOffs(12, 25).addBox(0.5F, -3.0F, -2.5F, 1.5F, 1.5F, 1.5F).texOffs(16, 25).addBox(-1.0F, -3.2F, -1.5F, 1.5F, 1.5F, 1.5F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition ljuData = lheadData.addOrReplaceChild("lju", CubeListBuilder.create().texOffs(0, 14).addBox(-1.5F, -1.5F, -5.0F, 3.0F, 1.5F, 5.0F).texOffs(8, 29).addBox(-0.5F, -0.5F, -5.0F, 1.0F, 0.8F, 0.8F).texOffs(10, 29).addBox(0.5F, -0.2F, -3.0F, 0.6F, 0.8F, 0.6F),
                PartPose.offsetAndRotation(0.0F, -0.5F, -3.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition ljlData = lheadData.addOrReplaceChild("ljl", CubeListBuilder.create().texOffs(0, 20).addBox(-1.5F, 0.0F, -4.5F, 3.0F, 1.0F, 4.5F).texOffs(10, 29).addBox(-0.5F, -0.6F, -4.3F, 0.6F, 0.8F, 0.6F),
                PartPose.offsetAndRotation(0.0F, -0.5F, -3.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition s0Data = bodyData.addOrReplaceChild("s0", CubeListBuilder.create().texOffs(16, 0).addBox(-2.0F, -1.5F, 0.0F, 4.0F, 3.0F, 4.3F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition lh0Data = s0Data.addOrReplaceChild("lh0", CubeListBuilder.create().texOffs(24, 20).addBox(-1.5F, -3.0F, 0.0F, 1.0F, 3.0F, 1.0F).texOffs(20, 25).addBox(0.5F, -2.0F, -1.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -1.5F, 2.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition s1Data = s0Data.addOrReplaceChild("s1", CubeListBuilder.create().texOffs(0, 7).addBox(-2.0F, -1.5F, 0.0F, 4.0F, 3.0F, 4.3F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 4.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition lh1Data = s1Data.addOrReplaceChild("lh1", CubeListBuilder.create().texOffs(28, 20).addBox(-1.5F, -3.0F, 0.0F, 1.0F, 3.0F, 1.0F).texOffs(24, 25).addBox(0.5F, -2.0F, -1.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -1.5F, 2.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition s2Data = s1Data.addOrReplaceChild("s2", CubeListBuilder.create().texOffs(16, 7).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 4.3F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 4.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition lh2Data = s2Data.addOrReplaceChild("lh2", CubeListBuilder.create().texOffs(0, 25).addBox(-1.5F, -3.0F, 0.0F, 1.0F, 3.0F, 1.0F).texOffs(28, 25).addBox(0.5F, -2.0F, -1.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -1.5F, 2.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition s3Data = s2Data.addOrReplaceChild("s3", CubeListBuilder.create().texOffs(16, 14).addBox(-1.5F, -1.0F, 0.0F, 3.0F, 2.0F, 4.3F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 4.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition lh3Data = s3Data.addOrReplaceChild("lh3", CubeListBuilder.create().texOffs(4, 25).addBox(-1.5F, -3.0F, 0.0F, 1.0F, 3.0F, 1.0F).texOffs(0, 29).addBox(0.5F, -2.0F, -1.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 2.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition s4Data = s3Data.addOrReplaceChild("s4", CubeListBuilder.create().texOffs(14, 20).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 3.3F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 4.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition lh4Data = s4Data.addOrReplaceChild("lh4", CubeListBuilder.create().texOffs(8, 25).addBox(-1.5F, -3.0F, 0.0F, 1.0F, 3.0F, 1.0F).texOffs(4, 29).addBox(0.5F, -2.0F, -1.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 1.5F, 0.00F, 0.00F, 0.00F));
        return LayerDefinition.create(modelData, 32, 32);
    }

    @Override
    public void setupAnim(BristleLarvaEntity entity, float limbAngle, float limbDistance,
                          float age, float headYaw, float headPitch) {
        float attack = entity.isAggressive() ? 1.0F : 0.0F;
        float strike = attack;
        float hurt = entity.hurtTime > 0 ? entity.hurtTime / 10.0F : 0.0F;
        float death = Math.min(1.0F, entity.deathTime / 20.0F);
        float swing = this.attackTime;
        float walk = Math.min(1.0F, limbDistance);
        float dth = entity.getDeathAnim(age - entity.tickCount);
        float bt = entity.getFxT(0, age - entity.tickCount);
        float CR = limbAngle*0.9F;
        float BW = Curve.ease(bt, 0F,0F, 6F,1F, 7F,0F);
        float BS = Curve.ease(bt, 6F,0F, 8F,1F, 10F,1F, 14F,0F);
        float LIMP = Math.min(1.0F, dth*1.5F);
        this.body.xRot = -BW*0.25F+BS*0.1F;
        this.body.zRot = LIMP*2.6F;
        this.body.y = 22.5F-BW*1.0F-LIMP*0.5F;
        this.lhead.xRot = -BW*0.5F+BS*0.35F+Mth.sin(age*0.2F)*0.05F;
        this.lhead.yRot = Mth.sin(age*0.3F+CR)*0.2F*(0.3F+walk);
        this.lju.xRot = -BW*0.4F-dth*0.3F;
        this.ljl.xRot = BW*0.8F+Math.abs(Mth.sin(age*0.25F))*0.1F+dth*0.4F;
        this.s0.yRot = Mth.sin(age*0.3F+CR-0.0F)*0.35F*(0.3F+walk)+LIMP*0.4F;
        this.lh0.zRot = Mth.sin(age*0.25F+0F)*0.2F;
        this.s1.yRot = Mth.sin(age*0.3F+CR-0.9F)*0.35F*(0.3F+walk)+LIMP*0.4F;
        this.lh1.zRot = Mth.sin(age*0.25F+1F)*0.2F;
        this.s2.yRot = Mth.sin(age*0.3F+CR-1.8F)*0.35F*(0.3F+walk)+LIMP*0.4F;
        this.lh2.zRot = Mth.sin(age*0.25F+2F)*0.2F;
        this.s3.yRot = Mth.sin(age*0.3F+CR-2.7F)*0.35F*(0.3F+walk)+LIMP*0.4F;
        this.lh3.zRot = Mth.sin(age*0.25F+3F)*0.2F;
        this.s4.yRot = Mth.sin(age*0.3F+CR-3.6F)*0.35F*(0.3F+walk)+LIMP*0.4F;
        this.lh4.zRot = Mth.sin(age*0.25F+4F)*0.2F;
    }

    @Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        this.root.render(matrices, vertices, light, overlay, color);
    }
}
