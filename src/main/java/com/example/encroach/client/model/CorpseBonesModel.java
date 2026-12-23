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

/**
 * 뼈 무더기 모델 (텍스처 32x64).
 * Blockbench 에서 "Java Entity (Mojang mappings)"로 내보낸 코드의 createBodyLayer() 로
 * 교체할 수 있습니다. 부위 이름을 똑같이 맞추면 아래 애니메이션(setupAnim)도 그대로 작동합니다.
 */
public class CorpseBonesModel extends EntityModel<CorpseEntity> {
    private final ModelPart root;
    private final ModelPart base;
    private final ModelPart leg0;
    private final ModelPart leg1;
    private final ModelPart leg2;
    private final ModelPart leg3;

    public CorpseBonesModel(ModelPart root) {
        this.root = root;
        this.base = root.getChild("base");
        this.leg0 = this.base.getChild("leg0");
        this.leg1 = this.base.getChild("leg1");
        this.leg2 = this.base.getChild("leg2");
        this.leg3 = this.base.getChild("leg3");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition r = modelData.getRoot();
        PartDefinition baseData = r.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -1.0F, -6.0F, 1.0F, 1.0F, 12.0F).texOffs(0, 27).addBox(-2.0F, -3.0F, -9.0F, 4.0F, 3.0F, 3.5F).texOffs(14, 41).addBox(-1.5F, -2.5F, -9.6F, 1.0F, 1.0F, 0.6F).texOffs(16, 41).addBox(0.5F, -2.5F, -9.6F, 1.0F, 1.0F, 0.6F).texOffs(24, 37).addBox(-1.5F, -0.8F, -10.5F, 3.0F, 0.8F, 1.5F).texOffs(16, 33).addBox(-2.5F, -1.5F, 6.0F, 5.0F, 1.5F, 2.0F).texOffs(14, 27).addBox(-3.5F, -3.0F, -3.0F, 1.0F, 3.0F, 1.0F).texOffs(18, 27).addBox(-3.5F, -3.0F, -1.0F, 1.0F, 3.0F, 1.0F).texOffs(22, 27).addBox(-3.5F, -3.0F, 1.0F, 1.0F, 3.0F, 1.0F).texOffs(26, 27).addBox(-3.5F, -3.0F, 3.0F, 1.0F, 3.0F, 1.0F).texOffs(0, 33).addBox(2.5F, -3.0F, -3.0F, 1.0F, 3.0F, 1.0F).texOffs(4, 33).addBox(2.5F, -3.0F, -1.0F, 1.0F, 3.0F, 1.0F).texOffs(8, 33).addBox(2.5F, -3.0F, 1.0F, 1.0F, 3.0F, 1.0F).texOffs(12, 33).addBox(2.5F, -3.0F, 3.0F, 1.0F, 3.0F, 1.0F).texOffs(0, 39).addBox(-3.0F, -3.5F, -3.0F, 6.0F, 1.0F, 1.0F).texOffs(14, 39).addBox(-3.0F, -3.5F, -1.0F, 6.0F, 1.0F, 1.0F).texOffs(0, 41).addBox(-3.0F, -3.5F, 1.0F, 6.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.00F, 0.00F, 0.00F));
        PartDefinition leg0Data = baseData.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(0, 13).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 6.0F).texOffs(0, 37).addBox(-1.0F, -1.0F, 5.5F, 2.0F, 1.5F, 1.0F),
                PartPose.offsetAndRotation(-3.0F, -0.5F, -2.0F, 0.00F, -0.90F, 0.00F));
        PartDefinition leg1Data = baseData.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(14, 13).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 6.0F).texOffs(6, 37).addBox(-1.0F, -1.0F, 5.5F, 2.0F, 1.5F, 1.0F),
                PartPose.offsetAndRotation(3.0F, -0.5F, -2.5F, 0.00F, 1.10F, 0.00F));
        PartDefinition leg2Data = baseData.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(0, 20).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 6.0F).texOffs(12, 37).addBox(-1.0F, -1.0F, 5.5F, 2.0F, 1.5F, 1.0F),
                PartPose.offsetAndRotation(-2.5F, -0.5F, 5.0F, 0.00F, -0.40F, 0.00F));
        PartDefinition leg3Data = baseData.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(14, 20).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 6.0F).texOffs(18, 37).addBox(-1.0F, -1.0F, 5.5F, 2.0F, 1.5F, 1.0F),
                PartPose.offsetAndRotation(3.0F, -0.5F, 6.0F, 0.00F, 0.60F, 0.00F));
        return LayerDefinition.create(modelData, 32, 64);
    }

    @Override
    public void setupAnim(CorpseEntity entity, float limbAngle, float limbDistance,
                          float age, float headYaw, float headPitch) {
        float attack = entity.getAggroAnim(age - entity.tickCount); // 0~1, 부드럽게 올라가고 내려감
        float strike = attack;
        float hurt = 0.0F;
        float death = 0.0F;
        float swing = this.attackTime;
    }

    @Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        this.root.render(matrices, vertices, light, overlay, color);
    }
}
