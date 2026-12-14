package com.example.encroach.client.model;

import com.example.encroach.entity.infected.FleshChunkEntity;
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
 * 살점 모델 (텍스처 32x32).
 * Blockbench 에서 "Java Entity (Mojang mappings)"로 내보낸 코드의 createBodyLayer() 로
 * 교체할 수 있습니다. 부위 이름을 똑같이 맞추면 아래 애니메이션(setupAnim)도 그대로 작동합니다.
 */
public class FleshChunkModel extends EntityModel<FleshChunkEntity> {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart heart;
    private final ModelPart feeler01;
    private final ModelPart feeler02;
    private final ModelPart feeler03;
    private final ModelPart feeler11;
    private final ModelPart feeler12;
    private final ModelPart feeler13;
    private final ModelPart feeler21;
    private final ModelPart feeler22;
    private final ModelPart feeler23;

    public FleshChunkModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.heart = this.body.getChild("heart");
        this.feeler01 = this.body.getChild("feeler01");
        this.feeler02 = this.feeler01.getChild("feeler02");
        this.feeler03 = this.feeler02.getChild("feeler03");
        this.feeler11 = this.body.getChild("feeler11");
        this.feeler12 = this.feeler11.getChild("feeler12");
        this.feeler13 = this.feeler12.getChild("feeler13");
        this.feeler21 = this.body.getChild("feeler21");
        this.feeler22 = this.feeler21.getChild("feeler22");
        this.feeler23 = this.feeler22.getChild("feeler23");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition r = modelData.getRoot();
        PartDefinition bodyData = r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -3.0F, -2.0F, 5.0F, 3.0F, 4.0F).texOffs(18, 0).addBox(1.5F, -2.0F, -1.5F, 2.0F, 2.0F, 3.0F).texOffs(0, 7).addBox(-3.5F, -2.0F, -0.5F, 1.0F, 2.0F, 2.0F).texOffs(14, 7).addBox(-2.0F, -3.5F, -1.5F, 2.0F, 1.0F, 2.0F).texOffs(22, 7).addBox(-1.5F, -4.0F, 1.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition heartData = bodyData.addOrReplaceChild("heart", CubeListBuilder.create().texOffs(6, 7).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 2.0F).texOffs(0, 14).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 1.0F, 1.0F).texOffs(4, 14).addBox(0.5F, -2.5F, 0.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.5F, -2.5F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition feeler01Data = bodyData.addOrReplaceChild("feeler01", CubeListBuilder.create().texOffs(26, 7).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-2.0F, -1.0F, -1.5F, -0.73F, 0.00F, 1.11F));
        PartDefinition feeler02Data = feeler01Data.addOrReplaceChild("feeler02", CubeListBuilder.create().texOffs(0, 11).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition feeler03Data = feeler02Data.addOrReplaceChild("feeler03", CubeListBuilder.create().texOffs(4, 11).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition feeler11Data = bodyData.addOrReplaceChild("feeler11", CubeListBuilder.create().texOffs(8, 11).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(2.0F, -1.0F, -1.5F, -0.73F, 0.00F, -1.11F));
        PartDefinition feeler12Data = feeler11Data.addOrReplaceChild("feeler12", CubeListBuilder.create().texOffs(12, 11).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition feeler13Data = feeler12Data.addOrReplaceChild("feeler13", CubeListBuilder.create().texOffs(16, 11).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition feeler21Data = bodyData.addOrReplaceChild("feeler21", CubeListBuilder.create().texOffs(20, 11).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 1.8F, 1.22F, 0.00F, -0.28F));
        PartDefinition feeler22Data = feeler21Data.addOrReplaceChild("feeler22", CubeListBuilder.create().texOffs(24, 11).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.20F, 0.00F, 0.00F));
        PartDefinition feeler23Data = feeler22Data.addOrReplaceChild("feeler23", CubeListBuilder.create().texOffs(28, 11).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.20F, 0.00F, 0.00F));
        return LayerDefinition.create(modelData, 32, 32);
    }

    @Override
    public void setupAnim(FleshChunkEntity entity, float limbAngle, float limbDistance,
                          float age, float headYaw, float headPitch) {
        float attack = entity.getAggroAnim(age - entity.tickCount); // 0~1, 부드럽게 올라가고 내려감
        float strike = attack;
        float hurt = entity.hurtTime > 0 ? entity.hurtTime / 10.0F : 0.0F;
        float death = Math.min(1.0F, entity.deathTime / 20.0F);
        float swing = this.attackTime;
        this.heart.xScale = 1.0F+((Math.max(0.0F,Mth.sin(age*0.4F+0.0F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F))+0.6F*Math.max(0.0F,Mth.sin(age*0.4F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F-0.9F)))*(1.0F-attack)+(Math.max(0.0F,Mth.sin(age*1.0F+0.0F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F))+0.6F*Math.max(0.0F,Mth.sin(age*1.0F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F-0.9F)))*attack)*0.35F;
        this.heart.yScale = 1.0F+((Math.max(0.0F,Mth.sin(age*0.4F+0.0F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F))+0.6F*Math.max(0.0F,Mth.sin(age*0.4F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F-0.9F)))*(1.0F-attack)+(Math.max(0.0F,Mth.sin(age*1.0F+0.0F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F))+0.6F*Math.max(0.0F,Mth.sin(age*1.0F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F-0.9F)))*attack)*0.4F;
        this.heart.zScale = 1.0F+((Math.max(0.0F,Mth.sin(age*0.4F+0.0F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F))+0.6F*Math.max(0.0F,Mth.sin(age*0.4F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F-0.9F)))*(1.0F-attack)+(Math.max(0.0F,Mth.sin(age*1.0F+0.0F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F))+0.6F*Math.max(0.0F,Mth.sin(age*1.0F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F-0.9F)))*attack)*0.35F;
        this.body.yScale = 1.0F+((Math.max(0.0F,Mth.sin(age*0.4F+0.0F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F))+0.6F*Math.max(0.0F,Mth.sin(age*0.4F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F-0.9F)))*(1.0F-attack)+(Math.max(0.0F,Mth.sin(age*1.0F+0.0F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F))+0.6F*Math.max(0.0F,Mth.sin(age*1.0F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F-0.9F)))*attack)*0.06F-Math.abs(Mth.sin(limbAngle*0.6662F*1.5F))*0.15F*limbDistance-attack*Math.abs(Mth.sin(age*0.9F))*0.18F;
        this.body.zScale = 1.0F+Math.abs(Mth.sin(limbAngle*0.6662F*1.5F))*0.2F*limbDistance;
        this.body.xScale = 1.0F+((Math.max(0.0F,Mth.sin(age*0.4F+0.0F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F))+0.6F*Math.max(0.0F,Mth.sin(age*0.4F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*0.4F+0.0F-0.9F)))*(1.0F-attack)+(Math.max(0.0F,Mth.sin(age*1.0F+0.0F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F))+0.6F*Math.max(0.0F,Mth.sin(age*1.0F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F-0.9F))*Math.max(0.0F,Mth.sin(age*1.0F+0.0F-0.9F)))*attack)*0.05F;
        this.body.yRot = Mth.sin(age*0.05F)*0.08F+Mth.sin(limbAngle*0.6662F*1.5F)*0.15F*limbDistance+Mth.sin(age*0.7F)*0.15F*attack;
        { // feeler0: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] feeler0Segs = {this.feeler02, this.feeler03};
            float tw = twitch(age, 0.00F) * 0.50F;
            for (int i = 0; i < feeler0Segs.length; i++) {
                float f = (i + 1) / (float) feeler0Segs.length;
                float wave = Mth.sin(age * 0.360F - i * 0.55F + 0.00F);
                float live = (0.20F + (0.50F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.90F * f) * 1.000F;
                feeler0Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                feeler0Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.252F - i * 0.55F + 0.00F);
            }
            this.feeler01.xRot = -0.73F + Mth.sin(age * 0.180F + 0.00F) * 0.1F + tw * 0.05F;
            this.feeler01.zRot = 1.11F + Mth.cos(age * 0.144F + 0.00F) * 0.08F;
        }
        { // feeler1: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] feeler1Segs = {this.feeler12, this.feeler13};
            float tw = twitch(age, 1.90F) * 0.50F;
            for (int i = 0; i < feeler1Segs.length; i++) {
                float f = (i + 1) / (float) feeler1Segs.length;
                float wave = Mth.sin(age * 0.360F - i * 0.55F + 1.90F);
                float live = (0.20F + (0.50F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.90F * f) * 1.000F;
                feeler1Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                feeler1Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.252F - i * 0.55F + 1.90F);
            }
            this.feeler11.xRot = -0.73F + Mth.sin(age * 0.180F + 1.90F) * 0.1F + tw * 0.05F;
            this.feeler11.zRot = -1.11F + Mth.cos(age * 0.144F + 1.90F) * 0.08F;
        }
        { // feeler2: 뿌리에서 끝으로 퍼지는 물결 + 가끔 움찔하는 경련
            ModelPart[] feeler2Segs = {this.feeler22, this.feeler23};
            float tw = twitch(age, 3.80F) * 0.50F;
            for (int i = 0; i < feeler2Segs.length; i++) {
                float f = (i + 1) / (float) feeler2Segs.length;
                float wave = Mth.sin(age * 0.360F - i * 0.55F + 3.80F);
                float live = (0.20F + (0.50F * (0.4F + f) * (1.0F + hurt * 0.8F + death * 1.5F) + tw * 0.08F) * wave - strike * 0.90F * f) * 1.000F;
                feeler2Segs[i].xRot = live * (1.0F - death * death) + death * death * 0.3F;
                feeler2Segs[i].zRot = 0.16F * f * Mth.cos(age * 0.252F - i * 0.55F + 3.80F);
            }
            this.feeler21.xRot = 1.22F + Mth.sin(age * 0.180F + 3.80F) * 0.1F + tw * 0.05F;
            this.feeler21.zRot = -0.28F + Mth.cos(age * 0.144F + 3.80F) * 0.08F;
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
