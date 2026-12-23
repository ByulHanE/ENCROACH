package com.example.encroach.client.npc;

import com.example.encroach.EncroachMod;
import com.example.encroach.entity.npc.PmcEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

/**
 * 갱단 '비질리아' 덧붙는 모델 (12/12 · 2판) — 가면 덧붙이(새 부리 · 고양이 귀 · 자루 끈 · 인형 리본 · 천 유령 자락 · 호박 꼭지) ·
 * 피 병 · 칼집 · 보스 목 종 · 오른손 큰 초. 로브 치장은 VigiliaRobeLayer, 방탄복은 GangArmorLayer.
 * 상자 목록 · UV · 비트 표는 tools/mobdocs/gangs/vigilia_model.py 가 만듦(3면도를 그대로 옮김) — 손으로 고치지 말고 스크립트를 고칠 것.
 * 그릴 상자는 엔티티 gangGear 비트 (스폰 때 VigiliaLook.gear(스킨) 로 정함 — 사람마다 3면도 그대로).
 */
public class VigiliaGearLayer extends RenderLayer<PmcEntity, PmcRenderer.PmcModel> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(EncroachMod.id("vigilia_gear"), "main");
    public static final ResourceLocation TEX = EncroachMod.id("textures/entity/gang/vigilia/gear.png");
    public static ResourceLocation skin(String role, int n) { return EncroachMod.id("textures/entity/gang/vigilia/" + role + "_" + n + ".png"); }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartDefinition head = r.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition body = r.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        body.addOrReplaceChild("bottle0_0", CubeListBuilder.create().texOffs(14, 0).addBox(1F, 9.75F, -4.65F, 1, 2, 1), PartPose.ZERO);   // bottle0
        body.addOrReplaceChild("bell_1", CubeListBuilder.create().texOffs(26, 0).addBox(-1F, 2.38F, -4.6F, 2, 2, 1), PartPose.ZERO);   // bell
        body.addOrReplaceChild("bell_cord_2", CubeListBuilder.create().texOffs(32, 0).addBox(-0.5F, 0.5F, -4.1F, 1, 2, 1), PartPose.ZERO);   // bell
        body.addOrReplaceChild("bottle1_5", CubeListBuilder.create().texOffs(18, 0).addBox(2.5F, 9.75F, -4.65F, 1, 2, 1), PartPose.ZERO);   // bottle1
        body.addOrReplaceChild("sheath_6", CubeListBuilder.create().texOffs(8, 0).addBox(5.62F, 8.25F, -1.75F, 1, 6, 2), PartPose.ZERO);   // sheath
        body.addOrReplaceChild("bottle2_7", CubeListBuilder.create().texOffs(22, 0).addBox(4F, 9.75F, -4.65F, 1, 2, 1), PartPose.ZERO);   // bottle2
        PartDefinition rarm = r.addOrReplaceChild("rarm", CubeListBuilder.create(), PartPose.ZERO);
        rarm.addOrReplaceChild("candle_3", CubeListBuilder.create().texOffs(0, 0).addBox(-2.25F, 2.75F, -4.75F, 2, 6, 2), PartPose.ZERO);   // candle
        rarm.addOrReplaceChild("wick_4", CubeListBuilder.create().texOffs(36, 0).addBox(-1.75F, 1.62F, -4.25F, 1, 1, 1), PartPose.ZERO);   // candle
        PartDefinition larm = r.addOrReplaceChild("larm", CubeListBuilder.create(), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static final String[][] GROUP = {
            {"body", "bottle0_0", "1"},
            {"body", "bell_1", "2"},
            {"body", "bell_cord_2", "2"},
            {"body", "bottle1_5", "8"},
            {"body", "sheath_6", "16"},
            {"body", "bottle2_7", "32"},
            {"rarm", "candle_3", "4"},
            {"rarm", "wick_4", "4"}};
    private final ModelPart head, body, rarm, larm;
    private final ModelPart[] parts = new ModelPart[GROUP.length];
    private final int[] bits = new int[GROUP.length];
    public VigiliaGearLayer(RenderLayerParent<PmcEntity, PmcRenderer.PmcModel> p, EntityModelSet set) {
        super(p);
        ModelPart root = set.bakeLayer(LAYER);
        head = root.getChild("head"); body = root.getChild("body"); rarm = root.getChild("rarm"); larm = root.getChild("larm");
        for (int i = 0; i < GROUP.length; i++) { parts[i] = root.getChild(GROUP[i][0]).getChild(GROUP[i][1]); bits[i] = Integer.parseInt(GROUP[i][2]); }
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buf, int light, PmcEntity e, float ls, float la, float pt, float age, float hy, float hp) {
        if (e.isInvisible() || !e.vigil()) return;
        int g = e.gangGear();
        if (g == 0) return;
        for (int i = 0; i < parts.length; i++) parts[i].visible = (g & bits[i]) != 0;
        PmcRenderer.PmcModel m = this.getParentModel();
        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(TEX));
        int ov = LivingEntityRenderer.getOverlayCoords(e, 0.0F);
        draw(pose, vc, light, ov, head, m.head);
        draw(pose, vc, light, ov, body, m.body);
        draw(pose, vc, light, ov, rarm, m.rightArm);
        draw(pose, vc, light, ov, larm, m.leftArm);
    }
    private static void draw(PoseStack pose, VertexConsumer vc, int light, int ov, ModelPart mine, ModelPart bone) {
        if (!bone.visible) return;
        pose.pushPose();
        bone.translateAndRotate(pose);
        mine.render(pose, vc, light, ov);
        pose.popPose();
    }
}
