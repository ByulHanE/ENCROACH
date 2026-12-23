package com.example.encroach.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/** 재블린 미사일 (요구 #263): 길이 약 1.1칸 몸통 + 가운데 날개 8 + 꼬리 날개 4 (X 모양), 앞이 +z */
public class JavelinMissileModel extends Model {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "javelin_missile"), "main");
    private final ModelPart root;

    public JavelinMissileModel(ModelPart root) {
        super(RenderType::entityCutoutNoCull);
        this.root = root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartDefinition body = r.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, -1.5F, -9.0F, 3, 3, 16)          // 몸통
                .texOffs(40, 0).addBox(-1.0F, -1.0F, 7.0F, 2, 2, 2)           // 탐색기 머리
                .texOffs(40, 6).addBox(-1.0F, -1.0F, -10.0F, 2, 2, 1),        // 꼬리 분사구
                PartPose.ZERO);
        // 가운데 날개 8장 = 두 겹 X (얇은 판)
        for (int i = 0; i < 4; i++) {
            body.addOrReplaceChild("wing" + i, CubeListBuilder.create().texOffs(0, 24).addBox(-4.5F, 0.0F, -1.0F, 9, 0, 4),
                    PartPose.offsetAndRotation(0, 0, 0, 0, 0, (float) Math.toRadians(22.5 + i * 45)));
        }
        // 꼬리 날개 4장
        for (int i = 0; i < 2; i++) {
            body.addOrReplaceChild("fin" + i, CubeListBuilder.create().texOffs(0, 32).addBox(-4.0F, 0.0F, -9.0F, 8, 0, 3),
                    PartPose.offsetAndRotation(0, 0, 0, 0, 0, (float) Math.toRadians(45 + i * 90)));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void renderToBuffer(PoseStack ps, VertexConsumer vc, int light, int overlay, int color) {
        root.render(ps, vc, light, overlay, color);
    }
}
