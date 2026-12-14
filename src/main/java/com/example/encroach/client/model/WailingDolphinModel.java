package com.example.encroach.client.model;

import com.example.encroach.entity.infected.sea.WailingDolphinEntity;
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
 * 울음 돌고래 모델 (텍스처 128x32).
 * Blockbench 에서 "Java Entity (Mojang mappings)"로 내보낸 코드의 createBodyLayer() 로
 * 교체할 수 있습니다. 부위 이름을 똑같이 맞추면 아래 애니메이션(setupAnim)도 그대로 작동합니다.
 */
public class WailingDolphinModel extends EntityModel<WailingDolphinEntity> {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart body0;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart melon;
    private final ModelPart jawU;
    private final ModelPart jawD;
    private final ModelPart body1;
    private final ModelPart body2;
    private final ModelPart tail0;
    private final ModelPart tail1;
    private final ModelPart fluke;
    private final ModelPart dorsal;
    private final ModelPart pfl;
    private final ModelPart pfr;

    public WailingDolphinModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.body0 = this.body.getChild("body0");
        this.neck = this.body0.getChild("neck");
        this.head = this.neck.getChild("head");
        this.melon = this.head.getChild("melon");
        this.jawU = this.head.getChild("jaw_u");
        this.jawD = this.head.getChild("jaw_d");
        this.body1 = this.body0.getChild("body1");
        this.body2 = this.body1.getChild("body2");
        this.tail0 = this.body2.getChild("tail0");
        this.tail1 = this.tail0.getChild("tail1");
        this.fluke = this.tail1.getChild("fluke");
        this.dorsal = this.body0.getChild("dorsal");
        this.pfl = this.body0.getChild("pfl");
        this.pfr = this.body0.getChild("pfr");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition r = modelData.getRoot();
        PartDefinition bodyData = r.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 19.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition body0Data = bodyData.addOrReplaceChild("body0", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -5.0F, 8.0F, 8.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition neckData = body0Data.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(104, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, -5.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition headData = neckData.addOrReplaceChild("head", CubeListBuilder.create().texOffs(62, 0).addBox(-3.0F, -3.0F, -5.0F, 6.0F, 6.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -3.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition melonData = headData.addOrReplaceChild("melon", CubeListBuilder.create().texOffs(82, 18).addBox(-3.0F, -2.0F, -2.0F, 6.0F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -2.0F, -4.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition jawUData = headData.addOrReplaceChild("jaw_u", CubeListBuilder.create().texOffs(10, 18).addBox(-2.0F, -1.0F, -6.0F, 4.0F, 2.0F, 6.0F).texOffs(28, 27).addBox(-2.0F, 1.0F, -6.0F, 1.0F, 1.0F, 1.0F).texOffs(32, 27).addBox(1.0F, 1.0F, -6.0F, 1.0F, 1.0F, 1.0F).texOffs(36, 27).addBox(-2.0F, 1.0F, -4.0F, 1.0F, 1.0F, 1.0F).texOffs(40, 27).addBox(1.0F, 1.0F, -4.0F, 1.0F, 1.0F, 1.0F).texOffs(44, 27).addBox(-2.0F, 1.0F, -2.0F, 1.0F, 1.0F, 1.0F).texOffs(48, 27).addBox(1.0F, 1.0F, -2.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -5.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition jawDData = headData.addOrReplaceChild("jaw_d", CubeListBuilder.create().texOffs(62, 18).addBox(-2.0F, 0.0F, -6.0F, 4.0F, 1.0F, 6.0F).texOffs(112, 18).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 1.0F, 4.0F).texOffs(52, 27).addBox(-2.0F, -1.0F, -5.0F, 1.0F, 1.0F, 1.0F).texOffs(56, 27).addBox(1.0F, -1.0F, -5.0F, 1.0F, 1.0F, 1.0F).texOffs(60, 27).addBox(-2.0F, -1.0F, -3.0F, 1.0F, 1.0F, 1.0F).texOffs(64, 27).addBox(1.0F, -1.0F, -3.0F, 1.0F, 1.0F, 1.0F).texOffs(68, 27).addBox(-2.0F, -1.0F, -1.0F, 1.0F, 1.0F, 1.0F).texOffs(72, 27).addBox(1.0F, -1.0F, -1.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, -5.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition body1Data = body0Data.addOrReplaceChild("body1", CubeListBuilder.create().texOffs(36, 0).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 7.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition body2Data = body1Data.addOrReplaceChild("body2", CubeListBuilder.create().texOffs(84, 0).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 5.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 7.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail0Data = body2Data.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(30, 18).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 6.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition tail1Data = tail0Data.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(100, 18).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition flukeData = tail1Data.addOrReplaceChild("fluke", CubeListBuilder.create().texOffs(0, 27).addBox(-5.0F, 0.0F, 0.0F, 10.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 4.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition dorsalData = body0Data.addOrReplaceChild("dorsal", CubeListBuilder.create().texOffs(0, 18).addBox(0.0F, -5.0F, 0.0F, 1.0F, 5.0F, 4.0F).texOffs(76, 27).addBox(0.0F, -6.0F, 2.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -4.0F, 1.0F, -0.30F, 0.00F, 0.00F));
        PartDefinition pflData = body0Data.addOrReplaceChild("pfl", CubeListBuilder.create().texOffs(46, 18).addBox(0.0F, 0.0F, -1.0F, 1.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(4.0F, 2.0F, -2.0F, 0.40F, 0.00F, -0.90F));
        PartDefinition pfrData = body0Data.addOrReplaceChild("pfr", CubeListBuilder.create().texOffs(54, 18).addBox(0.0F, 0.0F, -1.0F, 1.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(-4.0F, 2.0F, -2.0F, 0.40F, 0.00F, 0.90F));
        return LayerDefinition.create(modelData, 128, 32);
    }

    @Override
    public void setupAnim(WailingDolphinEntity entity, float limbAngle, float limbDistance,
                          float age, float headYaw, float headPitch) {
        float attack = entity.getAggroAnim(age - entity.tickCount); // 0~1, 부드럽게 올라가고 내려감
        float strike = attack;
        float hurt = entity.hurtTime > 0 ? entity.hurtTime / 10.0F : 0.0F;
        float death = Math.min(1.0F, entity.deathTime / 20.0F);
        float swing = this.attackTime;
        float swim = entity.getSwimAnim(age - entity.tickCount);
        float land = entity.getLandAnim(age - entity.tickCount);
        float bank = entity.getBankAnim(age - entity.tickCount);
        float dth = entity.getDeathAnim(age - entity.tickCount);
        float dt = entity.getFxT(0, age - entity.tickCount);
        float tt = entity.getFxT(1, age - entity.tickCount);
        float st = entity.getFxT(2, age - entity.tickCount);
        float DW = Curve.ease(dt, 0F,0F, 6F,1F, 8F,0.2F, 10F,0F);
        float DS = Curve.ease(dt, 6F,0F, 8F,1F, 13F,0F);
        float TW = Curve.ease(tt, 0F,0F, 8F,1F, 10F,0F);
        float TS = Curve.ease(tt, 8F,0F, 10F,1F, 16F,0F);
        float SC = Curve.ease(st, 0F,0F, 30F,1F, 32F,1.2F, 36F,0F);
        float UND = Mth.sin(age*(0.25F+swim*0.25F));
        float LIMP = Math.min(1.0F, dth*1.4F);
        float WOB = Mth.sin(age*1.6F)*hurt;
        this.body.zRot = bank*0.55F+LIMP*2.4F+Mth.sin(age*0.5F)*land*0.6F;
        this.body.xRot = Mth.sin(age*0.12F)*0.05F*(1.0F-swim)+headPitch*0.0175F*0.4F+LIMP*0.2F;
        this.body.y = 19.0F+LIMP*3.0F+Mth.sin(age*0.12F)*0.5F;
        this.body0.z = -DS*4.0F+DW*1.0F;
        this.body0.xRot = UND*0.05F*(0.4F+swim)-TW*0.15F+TS*0.2F;
        this.neck.xRot = -UND*0.05F-DW*0.15F+LIMP*0.2F;
        this.neck.yRot = WOB*0.3F;
        this.head.yRot = WOB*0.35F+Mth.sin(age*3.0F)*SC*0.04F;
        this.head.xRot = -SC*0.1F+DS*0.1F+LIMP*0.3F;
        this.melon.xScale = 1.0F+SC*0.85F+Mth.sin(age*0.09F)*0.03F;
        this.melon.yScale = 1.0F+SC*0.85F+Mth.sin(age*0.09F)*0.03F;
        this.melon.zScale = 1.0F+SC*0.85F+Mth.sin(age*0.09F)*0.03F;
        this.jawU.xRot = -(0.02F+DW*0.45F+SC*0.08F*Math.max(0.0F, st-30.0F)+attack*0.05F);
        this.jawD.xRot = 0.03F+DW*0.75F-DS*0.2F+Math.min(0.6F, Math.max(0.0F, st-31.0F)*0.3F)*(1.0F-Math.min(1.0F, Math.max(0.0F, st-36.0F)))+LIMP*0.6F+attack*0.05F;
        this.body1.xRot = UND*0.12F*(0.4F+swim)+TW*0.25F-TS*0.35F+LIMP*0.08F;
        this.body2.xRot = Mth.sin(age*(0.25F+swim*0.25F)-0.9F)*0.18F*(0.4F+swim)+TW*0.4F-TS*0.5F+LIMP*0.1F;
        this.tail0.xRot = Mth.sin(age*(0.25F+swim*0.25F)-1.8F)*0.24F*(0.4F+swim)+TW*0.5F-TS*0.6F;
        this.tail1.xRot = Mth.sin(age*(0.25F+swim*0.25F)-2.6F)*0.3F*(0.4F+swim)+TW*0.4F-TS*0.5F;
        this.fluke.xRot = Mth.sin(age*(0.25F+swim*0.25F)-3.3F)*0.35F*(0.4F+swim);
        this.pfl.zRot = 1F*(-0.9F-Mth.sin(age*0.4F)*0.15F+bank*1F*0.3F+LIMP*0.5F);
        this.pfr.zRot = -1F*(-0.9F-Mth.sin(age*0.4F)*0.15F+bank*-1F*0.3F+LIMP*0.5F);
    }

    @Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        this.root.render(matrices, vertices, light, overlay, color);
    }
}
