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
 * 갱단 '녹슨 바퀴' 덧붙는 모델 (12/12 모델 단계) — 고글(이마 · 눈, 렌즈 2색) · 방독면 코 · 필터 · 저격수 챙 · 타이어 어깨받이 ·
 * 허리 공구(렌치 · 드라이버 · 망치 · 파우치) · 대장 휠캡 · 묶은 소매 · 견인 사슬 · 고리 · 저격수 위장망.
 * 상자 목록 · UV · 비트 표는 tools/mobdocs/gangs/rusty_wheel_model.py 가 만듦(3면도를 그대로 옮김) — 손으로 고치지 말고 스크립트를 고칠 것.
 * 그릴 상자는 엔티티 gangGear 비트 (스폰 때 WheelLook.gear(스킨) 로 정함 — 사람마다 3면도 그대로).
 */
public class WheelGearLayer extends RenderLayer<PmcEntity, PmcRenderer.PmcModel> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(EncroachMod.id("wheel_gear"), "main");
    public static final ResourceLocation TEX = EncroachMod.id("textures/entity/gang/rusty_wheel/gear.png");
    public static ResourceLocation skin(String role, int n) { return EncroachMod.id("textures/entity/gang/rusty_wheel/" + role + "_" + n + ".png"); }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartDefinition head = r.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild("goggles_0", CubeListBuilder.create().texOffs(20, 28).addBox(-3.5F, -7.7F, -5.05F, 7, 2, 1), PartPose.ZERO);   // goggles_up_amber
        head.addOrReplaceChild("goggles_9", CubeListBuilder.create().texOffs(36, 28).addBox(-3.5F, -7.7F, -5.05F, 7, 2, 1), PartPose.ZERO);   // goggles_up_clear
        head.addOrReplaceChild("mask_snout_10", CubeListBuilder.create().texOffs(0, 24).addBox(-2F, -3.5F, -5.3F, 4, 3, 1), PartPose.ZERO);   // mask
        head.addOrReplaceChild("mask_can_11", CubeListBuilder.create().texOffs(10, 24).addBox(-1.5F, -2.6F, -7.2F, 3, 2, 2), PartPose.ZERO);   // mask
        head.addOrReplaceChild("goggles_16", CubeListBuilder.create().texOffs(4, 28).addBox(-3.5F, -5.5F, -5.05F, 7, 2, 1), PartPose.ZERO);   // goggles_eyes_amber
        head.addOrReplaceChild("cap_brim_23", CubeListBuilder.create().texOffs(32, 24).addBox(-4.5F, -6.4F, -7.1F, 9, 1, 3), PartPose.ZERO);   // cap_brim
        PartDefinition body = r.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        body.addOrReplaceChild("wrenchm4_6m1_2_2", CubeListBuilder.create().texOffs(20, 18).addBox(-5.35F, 9.1F, -1.7F, 1, 5, 1), PartPose.ZERO);   // wrench_m46m12
        body.addOrReplaceChild("wrench_hm4_6m1_2_3", CubeListBuilder.create().texOffs(52, 28).addBox(-5.35F, 13.6F, -1.7F, 1, 1, 1), PartPose.ZERO);   // wrench_m46m12
        body.addOrReplaceChild("hubcap_4", CubeListBuilder.create().texOffs(36, 18).addBox(-2.5F, 1.7F, -2.95F, 5, 5, 1), PartPose.ZERO);   // leader
        body.addOrReplaceChild("sleeves_5", CubeListBuilder.create().texOffs(20, 10).addBox(-4.5F, 8.9F, -2.5F, 9, 2, 5), PartPose.ZERO);   // leader
        body.addOrReplaceChild("sleeve_knot_6", CubeListBuilder.create().texOffs(56, 24).addBox(-1F, 9.4F, -3.35F, 2, 2, 1), PartPose.ZERO);   // leader
        body.addOrReplaceChild("tow_chain_7", CubeListBuilder.create().texOffs(48, 10).addBox(2F, -1F, -2.5F, 3, 2, 5), PartPose.ZERO);   // leader
        body.addOrReplaceChild("tow_hook_8", CubeListBuilder.create().texOffs(0, 28).addBox(-4.3F, 10.7F, -3.05F, 1, 2, 1), PartPose.ZERO);   // leader
        body.addOrReplaceChild("pouchm4_6m1_2_13", CubeListBuilder.create().texOffs(52, 18).addBox(-5.35F, 9.6F, -2.2F, 1, 2, 2), PartPose.ZERO);   // pouch_m46m12
        body.addOrReplaceChild("wrenchm4_60_6_14", CubeListBuilder.create().texOffs(24, 18).addBox(-5.35F, 9.1F, 0.1F, 1, 5, 1), PartPose.ZERO);   // wrench_m4606
        body.addOrReplaceChild("wrench_hm4_60_6_15", CubeListBuilder.create().texOffs(56, 28).addBox(-5.35F, 13.6F, 0.1F, 1, 1, 1), PartPose.ZERO);   // wrench_m4606
        body.addOrReplaceChild("drvm4_60_6_17", CubeListBuilder.create().texOffs(48, 18).addBox(-5.35F, 9.3F, 0.1F, 1, 4, 1), PartPose.ZERO);   // drv_m4606
        body.addOrReplaceChild("ham4_6m1_2_18", CubeListBuilder.create().texOffs(28, 18).addBox(4.35F, 9.6F, -1.7F, 1, 5, 1), PartPose.ZERO);   // ham_46m12
        body.addOrReplaceChild("ham_h4_6m1_2_19", CubeListBuilder.create().texOffs(20, 24).addBox(4.35F, 9.1F, -2.2F, 1, 1, 2), PartPose.ZERO);   // ham_46m12
        body.addOrReplaceChild("pouch4_60_6_20", CubeListBuilder.create().texOffs(58, 18).addBox(4.35F, 9.6F, -0.4F, 1, 2, 2), PartPose.ZERO);   // pouch_4606
        body.addOrReplaceChild("hamm4_6m1_2_21", CubeListBuilder.create().texOffs(32, 18).addBox(-5.35F, 9.6F, -1.7F, 1, 5, 1), PartPose.ZERO);   // ham_m46m12
        body.addOrReplaceChild("ham_hm4_6m1_2_22", CubeListBuilder.create().texOffs(26, 24).addBox(-5.35F, 9.1F, -2.2F, 1, 1, 2), PartPose.ZERO);   // ham_m46m12
        body.addOrReplaceChild("net_back_24", CubeListBuilder.create().texOffs(0, 10).addBox(-4.5F, -0.2F, 2.05F, 9, 7, 1), PartPose.ZERO);   // net
        PartDefinition rarm = r.addOrReplaceChild("rarm", CubeListBuilder.create(), PartPose.ZERO);
        rarm.addOrReplaceChild("pad_r_12", CubeListBuilder.create().texOffs(24, 0).addBox(-4.15F, -3.15F, -3F, 6, 4, 6), PartPose.ZERO);   // pad_r
        rarm.addOrReplaceChild("net_sh_r_25", CubeListBuilder.create().texOffs(0, 18).addBox(-3.6F, -2.5F, -2.5F, 5, 1, 5), PartPose.ZERO);   // net
        PartDefinition larm = r.addOrReplaceChild("larm", CubeListBuilder.create(), PartPose.ZERO);
        larm.addOrReplaceChild("pad_l_1", CubeListBuilder.create().texOffs(0, 0).addBox(-1.85F, -3.15F, -3F, 6, 4, 6), PartPose.ZERO);   // pad_l
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static final String[][] GROUP = {
            {"head", "goggles_0", "1"},
            {"head", "goggles_9", "16"},
            {"head", "mask_snout_10", "32"},
            {"head", "mask_can_11", "32"},
            {"head", "goggles_16", "512"},
            {"head", "cap_brim_23", "16384"},
            {"body", "wrenchm4_6m1_2_2", "4"},
            {"body", "wrench_hm4_6m1_2_3", "4"},
            {"body", "hubcap_4", "8"},
            {"body", "sleeves_5", "8"},
            {"body", "sleeve_knot_6", "8"},
            {"body", "tow_chain_7", "8"},
            {"body", "tow_hook_8", "8"},
            {"body", "pouchm4_6m1_2_13", "128"},
            {"body", "wrenchm4_60_6_14", "256"},
            {"body", "wrench_hm4_60_6_15", "256"},
            {"body", "drvm4_60_6_17", "1024"},
            {"body", "ham4_6m1_2_18", "2048"},
            {"body", "ham_h4_6m1_2_19", "2048"},
            {"body", "pouch4_60_6_20", "4096"},
            {"body", "hamm4_6m1_2_21", "8192"},
            {"body", "ham_hm4_6m1_2_22", "8192"},
            {"body", "net_back_24", "32768"},
            {"rarm", "pad_r_12", "64"},
            {"rarm", "net_sh_r_25", "32768"},
            {"larm", "pad_l_1", "2"}};
    private final ModelPart head, body, rarm, larm;
    private final ModelPart[] parts = new ModelPart[GROUP.length];
    private final int[] bits = new int[GROUP.length];
    public WheelGearLayer(RenderLayerParent<PmcEntity, PmcRenderer.PmcModel> p, EntityModelSet set) {
        super(p);
        ModelPart root = set.bakeLayer(LAYER);
        head = root.getChild("head"); body = root.getChild("body"); rarm = root.getChild("rarm"); larm = root.getChild("larm");
        for (int i = 0; i < GROUP.length; i++) { parts[i] = root.getChild(GROUP[i][0]).getChild(GROUP[i][1]); bits[i] = Integer.parseInt(GROUP[i][2]); }
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buf, int light, PmcEntity e, float ls, float la, float pt, float age, float hy, float hp) {
        if (e.isInvisible() || !e.wheel()) return;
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
