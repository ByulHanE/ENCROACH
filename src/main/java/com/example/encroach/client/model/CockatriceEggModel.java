package com.example.encroach.client.model;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

/** 코카트리스 감염 알: 상아색 알(4×5×4) + 둥근 윗부분(2×1×2) + 진홍 얼룩. 텍스처 16×16 */
public final class CockatriceEggModel {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "cockatrice_egg"), "main");

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("egg", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.0F, -5.0F, -2.0F, 4.0F, 5.0F, 4.0F)
                .texOffs(0, 9).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 1.0F, 2.0F)
                .texOffs(0, 12).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 1.0F, 3.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 16, 16);
    }
    private CockatriceEggModel() {}
    public static ModelPart egg(ModelPart root) { return root.getChild("egg"); }
}
