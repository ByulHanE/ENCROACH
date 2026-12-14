package com.example.encroach.client.npc;

import com.example.encroach.EncroachMod;
import com.example.encroach.entity.npc.GangArmor;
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
 * 갱단 방탄복 (12/12 · 2판) — 졸개는 판 방탄복(플레이트 캐리어), 우두머리는 갱단 상징 갑옷, 굶주린 송곳니는 가죽 · 나무 · 덫 철판. 몸통 뼈에 붙음.
 * 반 픽셀 모델: 상자 · 텍스처를 2배로 만들고 그릴 때 0.5배 (모서리 깎은 판 · 버클 · 몰리 끈 · 주머니 덮개 같은 작은 디테일).
 * 어느 갑옷인지는 GangArmor.of(역할). 상자 목록 · UV 는 tools/mobdocs/gangs/gang_armor.py 가 만듦 — 손으로 고치지 말고 스크립트를 고칠 것.
 */
public class GangArmorLayer extends RenderLayer<PmcEntity, PmcRenderer.PmcModel> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(EncroachMod.id("gang_armor"), "main");
    public static final ResourceLocation TEX = EncroachMod.id("textures/entity/gang/armor.png");

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartDefinition body = r.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_pf_m", CubeListBuilder.create().texOffs(6, 74).addBox(-7.5F, 4.25F, -6.25F, 15, 14, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_pf_t", CubeListBuilder.create().texOffs(160, 183).addBox(-5F, 2.25F, -6.25F, 10, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_pf_cl", CubeListBuilder.create().texOffs(16, 204).addBox(-6.12F, 3.38F, -6.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_pf_cr", CubeListBuilder.create().texOffs(22, 204).addBox(5.12F, 3.38F, -6.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_pb_m", CubeListBuilder.create().texOffs(40, 74).addBox(-7.5F, 4.25F, 4.25F, 15, 14, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_pb_t", CubeListBuilder.create().texOffs(184, 183).addBox(-5F, 2.25F, 4.25F, 10, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_pb_cl", CubeListBuilder.create().texOffs(28, 204).addBox(-6.12F, 3.38F, 4.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_pb_cr", CubeListBuilder.create().texOffs(34, 204).addBox(5.12F, 3.38F, 4.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_ut0", CubeListBuilder.create().texOffs(234, 197).addBox(-5.65F, 6.8F, -6.9F, 1, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_ut1", CubeListBuilder.create().texOffs(32, 183).addBox(-3.9F, 6.55F, -6.9F, 1, 4, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_ut2", CubeListBuilder.create().texOffs(238, 197).addBox(-2.15F, 6.8F, -6.9F, 1, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_ut3", CubeListBuilder.create().texOffs(242, 197).addBox(-0.4F, 6.8F, -6.9F, 1, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_ut4", CubeListBuilder.create().texOffs(246, 197).addBox(1.35F, 6.8F, -6.9F, 1, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_ut5", CubeListBuilder.create().texOffs(36, 183).addBox(3.1F, 6.55F, -6.9F, 1, 4, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_ut6", CubeListBuilder.create().texOffs(250, 197).addBox(4.85F, 6.8F, -6.9F, 1, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_lt0", CubeListBuilder.create().texOffs(24, 207).addBox(-4.85F, 10.8F, -6.9F, 1, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_lt1", CubeListBuilder.create().texOffs(28, 207).addBox(-3.1F, 10.8F, -6.9F, 1, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_lt2", CubeListBuilder.create().texOffs(32, 207).addBox(-1.35F, 10.8F, -6.9F, 1, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_lt3", CubeListBuilder.create().texOffs(36, 207).addBox(0.4F, 10.8F, -6.9F, 1, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_lt4", CubeListBuilder.create().texOffs(40, 207).addBox(2.15F, 10.8F, -6.9F, 1, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_lt5", CubeListBuilder.create().texOffs(44, 207).addBox(3.9F, 10.8F, -6.9F, 1, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_fr0", CubeListBuilder.create().texOffs(84, 197).addBox(-6.25F, 18F, -6.05F, 2, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_ft0", CubeListBuilder.create().texOffs(56, 207).addBox(-5.75F, 19.75F, -6.05F, 1, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_fr1", CubeListBuilder.create().texOffs(90, 197).addBox(-2.75F, 18F, -6.05F, 2, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_ft1", CubeListBuilder.create().texOffs(60, 207).addBox(-2.25F, 19.75F, -6.05F, 1, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_fr2", CubeListBuilder.create().texOffs(96, 197).addBox(1.25F, 18F, -6.05F, 2, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_ft2", CubeListBuilder.create().texOffs(64, 207).addBox(1.75F, 19.75F, -6.05F, 1, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_fr3", CubeListBuilder.create().texOffs(102, 197).addBox(4.75F, 18F, -6.05F, 2, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_ft3", CubeListBuilder.create().texOffs(68, 207).addBox(5.25F, 19.75F, -6.05F, 1, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_rv0", CubeListBuilder.create().texOffs(112, 207).addBox(-6.75F, 4.75F, -6.75F, 2, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_rv1", CubeListBuilder.create().texOffs(118, 207).addBox(4.75F, 4.75F, -6.75F, 2, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_rv2", CubeListBuilder.create().texOffs(124, 207).addBox(-6.75F, 15.25F, -6.75F, 2, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_rv3", CubeListBuilder.create().texOffs(130, 207).addBox(4.75F, 15.25F, -6.75F, 2, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_ch0", CubeListBuilder.create().texOffs(124, 210).addBox(-8F, 3.25F, -7.05F, 2, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_ch1", CubeListBuilder.create().texOffs(40, 204).addBox(-5.75F, 2.75F, -7.05F, 1, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_ch2", CubeListBuilder.create().texOffs(130, 210).addBox(-4.4F, 3.25F, -7.05F, 2, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_ch3", CubeListBuilder.create().texOffs(44, 204).addBox(-2.15F, 2.75F, -7.05F, 1, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_ch4", CubeListBuilder.create().texOffs(136, 210).addBox(-0.8F, 3.25F, -7.05F, 2, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_ch5", CubeListBuilder.create().texOffs(48, 204).addBox(1.45F, 2.75F, -7.05F, 1, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_ch6", CubeListBuilder.create().texOffs(142, 210).addBox(2.8F, 3.25F, -7.05F, 2, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_ch7", CubeListBuilder.create().texOffs(52, 204).addBox(5.05F, 2.75F, -7.05F, 1, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_ch8", CubeListBuilder.create().texOffs(148, 210).addBox(6.4F, 3.25F, -7.05F, 2, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_tr_r", CubeListBuilder.create().texOffs(96, 90).addBox(-6.25F, -1.2F, -6F, 4, 2, 12), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_trf_r", CubeListBuilder.create().texOffs(240, 183).addBox(-6.25F, 0.8F, -6.4F, 4, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_trb_r", CubeListBuilder.create().texOffs(0, 189).addBox(-6.25F, 0.8F, 4.4F, 4, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_tr_l", CubeListBuilder.create().texOffs(128, 90).addBox(2.25F, -1.2F, -6F, 4, 2, 12), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_trf_l", CubeListBuilder.create().texOffs(12, 189).addBox(2.25F, 0.8F, -6.4F, 4, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_trb_l", CubeListBuilder.create().texOffs(24, 189).addBox(2.25F, 0.8F, 4.4F, 4, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_tp_r", CubeListBuilder.create().texOffs(148, 40).addBox(-9.25F, 10F, -5.5F, 2, 5, 11), PartPose.ZERO);
        body.addOrReplaceChild("ash_leader_tp_l", CubeListBuilder.create().texOffs(174, 40).addBox(7.25F, 10F, -5.5F, 2, 5, 11), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_pf_m", CubeListBuilder.create().texOffs(126, 74).addBox(-7F, 4F, -6.25F, 14, 13, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_pf_t", CubeListBuilder.create().texOffs(36, 189).addBox(-5F, 2F, -6.25F, 10, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_pf_cl", CubeListBuilder.create().texOffs(56, 204).addBox(-6F, 3F, -6.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_pf_cr", CubeListBuilder.create().texOffs(62, 204).addBox(5F, 3F, -6.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_velcro", CubeListBuilder.create().texOffs(0, 201).addBox(-3.5F, 4.25F, -6.65F, 7, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_pb_m", CubeListBuilder.create().texOffs(16, 58).addBox(-7F, 4F, 4.25F, 14, 14, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_pb_t", CubeListBuilder.create().texOffs(60, 189).addBox(-5F, 2F, 4.25F, 10, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_pb_cl", CubeListBuilder.create().texOffs(68, 204).addBox(-6F, 3F, 4.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_pb_cr", CubeListBuilder.create().texOffs(74, 204).addBox(5F, 3F, 4.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_drag", CubeListBuilder.create().texOffs(132, 197).addBox(-2F, 0.75F, 5.25F, 4, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_hyd", CubeListBuilder.create().texOffs(96, 130).addBox(-5F, 5.5F, 6F, 10, 10, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_sh_pad_r", CubeListBuilder.create().texOffs(32, 105).addBox(-6.25F, -1.5F, -5F, 4, 2, 10), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_sh_f_r", CubeListBuilder.create().texOffs(232, 170).addBox(-6.25F, -0.25F, -6.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_bk_f_r", CubeListBuilder.create().texOffs(136, 207).addBox(-5.25F, 2.65F, -6.95F, 2, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_sh_b_r", CubeListBuilder.create().texOffs(244, 170).addBox(-6.25F, -0.25F, 4.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_sh_pad_l", CubeListBuilder.create().texOffs(60, 105).addBox(2.25F, -1.5F, -5F, 4, 2, 10), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_sh_f_l", CubeListBuilder.create().texOffs(0, 177).addBox(2.25F, -0.25F, -6.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_bk_f_l", CubeListBuilder.create().texOffs(142, 207).addBox(3.25F, 2.65F, -6.95F, 2, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_sh_b_l", CubeListBuilder.create().texOffs(12, 177).addBox(2.25F, -0.25F, 4.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_cb_r", CubeListBuilder.create().texOffs(0, 0).addBox(-9.25F, 8.25F, -5.75F, 2, 8, 12), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_cb_l", CubeListBuilder.create().texOffs(28, 0).addBox(7.25F, 8.25F, -5.75F, 2, 8, 12), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_el_r", CubeListBuilder.create().texOffs(44, 162).addBox(-9.55F, 11.25F, -2F, 1, 2, 4), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_el_l", CubeListBuilder.create().texOffs(54, 162).addBox(8.55F, 11.25F, -2F, 1, 2, 4), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_sbk_r", CubeListBuilder.create().texOffs(84, 189).addBox(-9.65F, 9.25F, -5.2F, 1, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_sbk_l", CubeListBuilder.create().texOffs(90, 189).addBox(8.65F, 9.25F, -5.2F, 1, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_radio", CubeListBuilder.create().texOffs(0, 142).addBox(9F, 8.75F, -2.5F, 2, 6, 4), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_ant", CubeListBuilder.create().texOffs(72, 170).addBox(9.5F, 2.75F, -1F, 1, 6, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_placard", CubeListBuilder.create().texOffs(188, 142).addBox(-7F, 9.5F, -7F, 14, 8, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_mp0", CubeListBuilder.create().texOffs(68, 142).addBox(-6.5F, 9.75F, -9F, 4, 8, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_mf0", CubeListBuilder.create().texOffs(40, 183).addBox(-6.5F, 9.4F, -9.1F, 4, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_tab0", CubeListBuilder.create().texOffs(174, 210).addBox(-5F, 11.5F, -9.8F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_mp1", CubeListBuilder.create().texOffs(80, 142).addBox(-2F, 9.75F, -9F, 4, 8, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_mf1", CubeListBuilder.create().texOffs(52, 183).addBox(-2F, 9.4F, -9.1F, 4, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_tab1", CubeListBuilder.create().texOffs(178, 210).addBox(-0.5F, 11.5F, -9.8F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_mp2", CubeListBuilder.create().texOffs(92, 142).addBox(2.5F, 9.75F, -9F, 4, 8, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_mf2", CubeListBuilder.create().texOffs(64, 183).addBox(2.5F, 9.4F, -9.1F, 4, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_tab2", CubeListBuilder.create().texOffs(182, 210).addBox(4F, 11.5F, -9.8F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_gunner_admin", CubeListBuilder.create().texOffs(16, 201).addBox(-3.5F, 7F, -6.9F, 7, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_pf_m", CubeListBuilder.create().texOffs(158, 74).addBox(-7F, 4F, -6.25F, 14, 13, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_pf_t", CubeListBuilder.create().texOffs(96, 189).addBox(-5F, 2F, -6.25F, 10, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_pf_cl", CubeListBuilder.create().texOffs(80, 204).addBox(-6F, 3F, -6.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_pf_cr", CubeListBuilder.create().texOffs(86, 204).addBox(5F, 3F, -6.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_velcro", CubeListBuilder.create().texOffs(32, 201).addBox(-3.5F, 4.25F, -6.65F, 7, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_pb_m", CubeListBuilder.create().texOffs(48, 58).addBox(-7F, 4F, 4.25F, 14, 14, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_pb_t", CubeListBuilder.create().texOffs(120, 189).addBox(-5F, 2F, 4.25F, 10, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_pb_cl", CubeListBuilder.create().texOffs(92, 204).addBox(-6F, 3F, 4.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_pb_cr", CubeListBuilder.create().texOffs(98, 204).addBox(5F, 3F, 4.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_drag", CubeListBuilder.create().texOffs(144, 197).addBox(-2F, 0.75F, 5.25F, 4, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_hyd", CubeListBuilder.create().texOffs(118, 130).addBox(-5F, 5.5F, 6F, 10, 10, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_sh_pad_r", CubeListBuilder.create().texOffs(88, 105).addBox(-6.25F, -1.5F, -5F, 4, 2, 10), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_sh_f_r", CubeListBuilder.create().texOffs(24, 177).addBox(-6.25F, -0.25F, -6.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_bk_f_r", CubeListBuilder.create().texOffs(148, 207).addBox(-5.25F, 2.65F, -6.95F, 2, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_sh_b_r", CubeListBuilder.create().texOffs(36, 177).addBox(-6.25F, -0.25F, 4.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_sh_pad_l", CubeListBuilder.create().texOffs(116, 105).addBox(2.25F, -1.5F, -5F, 4, 2, 10), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_sh_f_l", CubeListBuilder.create().texOffs(48, 177).addBox(2.25F, -0.25F, -6.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_bk_f_l", CubeListBuilder.create().texOffs(154, 207).addBox(3.25F, 2.65F, -6.95F, 2, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_sh_b_l", CubeListBuilder.create().texOffs(60, 177).addBox(2.25F, -0.25F, 4.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_cb_r", CubeListBuilder.create().texOffs(56, 0).addBox(-9.25F, 8.25F, -5.75F, 2, 8, 12), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_cb_l", CubeListBuilder.create().texOffs(84, 0).addBox(7.25F, 8.25F, -5.75F, 2, 8, 12), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_el_r", CubeListBuilder.create().texOffs(64, 162).addBox(-9.55F, 11.25F, -2F, 1, 2, 4), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_el_l", CubeListBuilder.create().texOffs(74, 162).addBox(8.55F, 11.25F, -2F, 1, 2, 4), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_sbk_r", CubeListBuilder.create().texOffs(144, 189).addBox(-9.65F, 9.25F, -5.2F, 1, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_sbk_l", CubeListBuilder.create().texOffs(150, 189).addBox(8.65F, 9.25F, -5.2F, 1, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_placard", CubeListBuilder.create().texOffs(218, 142).addBox(-7F, 9.5F, -7F, 14, 8, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_loop", CubeListBuilder.create().texOffs(208, 183).addBox(-6.5F, 11.5F, -8F, 13, 3, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_shell0", CubeListBuilder.create().texOffs(84, 162).addBox(-5.9F, 9.25F, -8.1F, 1, 6, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_shell1", CubeListBuilder.create().texOffs(88, 162).addBox(-4.1F, 9.25F, -8.1F, 1, 6, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_shell2", CubeListBuilder.create().texOffs(92, 162).addBox(-2.3F, 9.25F, -8.1F, 1, 6, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_shell3", CubeListBuilder.create().texOffs(96, 162).addBox(-0.5F, 9.25F, -8.1F, 1, 6, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_shell4", CubeListBuilder.create().texOffs(100, 162).addBox(1.3F, 9.25F, -8.1F, 1, 6, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_shell5", CubeListBuilder.create().texOffs(104, 162).addBox(3.1F, 9.25F, -8.1F, 1, 6, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_shell6", CubeListBuilder.create().texOffs(108, 162).addBox(4.9F, 9.25F, -8.1F, 1, 6, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_admin", CubeListBuilder.create().texOffs(48, 201).addBox(-3.5F, 7F, -6.9F, 7, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_side_r", CubeListBuilder.create().texOffs(200, 40).addBox(-9.5F, 7F, -3.5F, 1, 9, 7), PartPose.ZERO);
        body.addOrReplaceChild("ash_rusher_side_l", CubeListBuilder.create().texOffs(216, 40).addBox(8.5F, 7F, -3.5F, 1, 9, 7), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_pf_m", CubeListBuilder.create().texOffs(32, 130).addBox(-7F, 5F, -6.25F, 14, 10, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_pf_t", CubeListBuilder.create().texOffs(156, 189).addBox(-5F, 3F, -6.25F, 10, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_pf_cl", CubeListBuilder.create().texOffs(104, 204).addBox(-6F, 4F, -6.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_pf_cr", CubeListBuilder.create().texOffs(110, 204).addBox(5F, 4F, -6.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_velcro", CubeListBuilder.create().texOffs(64, 201).addBox(-3.5F, 5.25F, -6.65F, 7, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_pb_m", CubeListBuilder.create().texOffs(216, 90).addBox(-7F, 5F, 4.25F, 14, 11, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_pb_t", CubeListBuilder.create().texOffs(180, 189).addBox(-5F, 3F, 4.25F, 10, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_pb_cl", CubeListBuilder.create().texOffs(116, 204).addBox(-6F, 4F, 4.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_pb_cr", CubeListBuilder.create().texOffs(122, 204).addBox(5F, 4F, 4.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_drag", CubeListBuilder.create().texOffs(156, 197).addBox(-2F, 1.75F, 5.25F, 4, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_hyd", CubeListBuilder.create().texOffs(0, 162).addBox(-5F, 6.5F, 6F, 10, 7, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_sh_pad_r", CubeListBuilder.create().texOffs(144, 105).addBox(-6.25F, -1.5F, -5F, 4, 2, 10), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_sh_f_r", CubeListBuilder.create().texOffs(232, 162).addBox(-6.25F, 0.25F, -6.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_bk_f_r", CubeListBuilder.create().texOffs(160, 207).addBox(-5.25F, 3.65F, -6.95F, 2, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_sh_b_r", CubeListBuilder.create().texOffs(244, 162).addBox(-6.25F, 0.25F, 4.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_sh_pad_l", CubeListBuilder.create().texOffs(172, 105).addBox(2.25F, -1.5F, -5F, 4, 2, 10), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_sh_f_l", CubeListBuilder.create().texOffs(0, 170).addBox(2.25F, 0.25F, -6.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_bk_f_l", CubeListBuilder.create().texOffs(166, 207).addBox(3.25F, 3.65F, -6.95F, 2, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_sh_b_l", CubeListBuilder.create().texOffs(12, 170).addBox(2.25F, 0.25F, 4.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_cb_r", CubeListBuilder.create().texOffs(112, 0).addBox(-9.25F, 6.25F, -5.75F, 2, 8, 12), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_cb_l", CubeListBuilder.create().texOffs(140, 0).addBox(7.25F, 6.25F, -5.75F, 2, 8, 12), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_el_r", CubeListBuilder.create().texOffs(112, 162).addBox(-9.55F, 9.25F, -2F, 1, 2, 4), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_el_l", CubeListBuilder.create().texOffs(122, 162).addBox(8.55F, 9.25F, -2F, 1, 2, 4), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_sbk_r", CubeListBuilder.create().texOffs(204, 189).addBox(-9.65F, 7.25F, -5.2F, 1, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_sbk_l", CubeListBuilder.create().texOffs(210, 189).addBox(8.65F, 7.25F, -5.2F, 1, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_placard", CubeListBuilder.create().texOffs(0, 152).addBox(-7F, 7.5F, -7F, 14, 8, 1), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_tw_r", CubeListBuilder.create().texOffs(160, 90).addBox(-9.25F, 9.75F, -6F, 2, 2, 12), PartPose.ZERO);
        body.addOrReplaceChild("ash_melee_tw_l", CubeListBuilder.create().texOffs(188, 90).addBox(7.25F, 9.75F, -6F, 2, 2, 12), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_pf_m", CubeListBuilder.create().texOffs(80, 58).addBox(-7.5F, 5F, -6.25F, 15, 14, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_pf_t", CubeListBuilder.create().texOffs(216, 189).addBox(-5.5F, 3F, -6.25F, 11, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_pf_cl", CubeListBuilder.create().texOffs(128, 204).addBox(-6.5F, 4F, -6.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_pf_cr", CubeListBuilder.create().texOffs(134, 204).addBox(5.5F, 4F, -6.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_pb_m", CubeListBuilder.create().texOffs(64, 40).addBox(-7.5F, 5F, 4.25F, 15, 15, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_pb_t", CubeListBuilder.create().texOffs(0, 193).addBox(-5.5F, 3F, 4.25F, 11, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_pb_cl", CubeListBuilder.create().texOffs(140, 204).addBox(-6.5F, 4F, 4.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_pb_cr", CubeListBuilder.create().texOffs(146, 204).addBox(5.5F, 4F, 4.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_crease", CubeListBuilder.create().texOffs(44, 213).addBox(-7.5F, 6.5F, -6.75F, 15, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_handle", CubeListBuilder.create().texOffs(186, 210).addBox(2.75F, 8.5F, -6.8F, 4, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_hub_o", CubeListBuilder.create().texOffs(30, 152).addBox(-4F, 9F, -7F, 8, 8, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_hub_i", CubeListBuilder.create().texOffs(188, 170).addBox(-2.5F, 10.5F, -7.85F, 5, 5, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_hub_c", CubeListBuilder.create().texOffs(18, 207).addBox(-1F, 12F, -8.45F, 2, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_lug0", CubeListBuilder.create().texOffs(154, 210).addBox(-0.5F, 9.3F, -7.7F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_lug1", CubeListBuilder.create().texOffs(158, 210).addBox(2.54F, 11.51F, -7.7F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_lug2", CubeListBuilder.create().texOffs(162, 210).addBox(1.38F, 15.09F, -7.7F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_lug3", CubeListBuilder.create().texOffs(166, 210).addBox(-2.38F, 15.09F, -7.7F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_lug4", CubeListBuilder.create().texOffs(170, 210).addBox(-3.54F, 11.51F, -7.7F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_bolt0", CubeListBuilder.create().texOffs(172, 207).addBox(-7.05F, 5.25F, -6.75F, 2, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_bolt1", CubeListBuilder.create().texOffs(178, 207).addBox(5.05F, 5.25F, -6.75F, 2, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_bolt2", CubeListBuilder.create().texOffs(184, 207).addBox(-7.05F, 16.75F, -6.75F, 2, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_bolt3", CubeListBuilder.create().texOffs(190, 207).addBox(5.05F, 16.75F, -6.75F, 2, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_tire_f", CubeListBuilder.create().texOffs(88, 170).addBox(-8.5F, -0.75F, -6.75F, 17, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_tire_b", CubeListBuilder.create().texOffs(126, 170).addBox(-8.5F, -0.75F, 4.75F, 17, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_tire_r", CubeListBuilder.create().texOffs(196, 20).addBox(-9.5F, -0.75F, -7F, 2, 4, 14), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_tire_l", CubeListBuilder.create().texOffs(0, 40).addBox(7.5F, -0.75F, -7F, 2, 4, 14), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_lt_r", CubeListBuilder.create().texOffs(74, 74).addBox(-9.25F, 11F, -5.5F, 2, 4, 11), PartPose.ZERO);
        body.addOrReplaceChild("wheel_leader_lt_l", CubeListBuilder.create().texOffs(100, 74).addBox(7.25F, 11F, -5.5F, 2, 4, 11), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_pf_m", CubeListBuilder.create().texOffs(190, 74).addBox(-7F, 4F, -6.25F, 14, 13, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_pf_t", CubeListBuilder.create().texOffs(26, 193).addBox(-5F, 2F, -6.25F, 10, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_pf_cl", CubeListBuilder.create().texOffs(152, 204).addBox(-6F, 3F, -6.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_pf_cr", CubeListBuilder.create().texOffs(158, 204).addBox(5F, 3F, -6.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_velcro", CubeListBuilder.create().texOffs(80, 201).addBox(-3.5F, 4.25F, -6.65F, 7, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_pb_m", CubeListBuilder.create().texOffs(114, 58).addBox(-7F, 4F, 4.25F, 14, 14, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_pb_t", CubeListBuilder.create().texOffs(50, 193).addBox(-5F, 2F, 4.25F, 10, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_pb_cl", CubeListBuilder.create().texOffs(164, 204).addBox(-6F, 3F, 4.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_pb_cr", CubeListBuilder.create().texOffs(170, 204).addBox(5F, 3F, 4.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_drag", CubeListBuilder.create().texOffs(168, 197).addBox(-2F, 0.75F, 5.25F, 4, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_hyd", CubeListBuilder.create().texOffs(140, 130).addBox(-5F, 5.5F, 6F, 10, 10, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_sh_pad_r", CubeListBuilder.create().texOffs(200, 105).addBox(-6.25F, -1.5F, -5F, 4, 2, 10), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_sh_f_r", CubeListBuilder.create().texOffs(72, 177).addBox(-6.25F, -0.25F, -6.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_bk_f_r", CubeListBuilder.create().texOffs(196, 207).addBox(-5.25F, 2.65F, -6.95F, 2, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_sh_b_r", CubeListBuilder.create().texOffs(84, 177).addBox(-6.25F, -0.25F, 4.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_sh_pad_l", CubeListBuilder.create().texOffs(228, 105).addBox(2.25F, -1.5F, -5F, 4, 2, 10), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_sh_f_l", CubeListBuilder.create().texOffs(96, 177).addBox(2.25F, -0.25F, -6.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_bk_f_l", CubeListBuilder.create().texOffs(202, 207).addBox(3.25F, 2.65F, -6.95F, 2, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_sh_b_l", CubeListBuilder.create().texOffs(108, 177).addBox(2.25F, -0.25F, 4.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_cb_r", CubeListBuilder.create().texOffs(168, 0).addBox(-9.25F, 8.25F, -5.75F, 2, 8, 12), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_cb_l", CubeListBuilder.create().texOffs(196, 0).addBox(7.25F, 8.25F, -5.75F, 2, 8, 12), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_el_r", CubeListBuilder.create().texOffs(132, 162).addBox(-9.55F, 11.25F, -2F, 1, 2, 4), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_el_l", CubeListBuilder.create().texOffs(142, 162).addBox(8.55F, 11.25F, -2F, 1, 2, 4), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_sbk_r", CubeListBuilder.create().texOffs(74, 193).addBox(-9.65F, 9.25F, -5.2F, 1, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_sbk_l", CubeListBuilder.create().texOffs(80, 193).addBox(8.65F, 9.25F, -5.2F, 1, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_radio", CubeListBuilder.create().texOffs(12, 142).addBox(9F, 8.75F, -2.5F, 2, 6, 4), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_ant", CubeListBuilder.create().texOffs(76, 170).addBox(9.5F, 2.75F, -1F, 1, 6, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_placard", CubeListBuilder.create().texOffs(48, 152).addBox(-7F, 9.5F, -7F, 14, 8, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_mp0", CubeListBuilder.create().texOffs(104, 142).addBox(-6.5F, 9.75F, -9F, 4, 8, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_mf0", CubeListBuilder.create().texOffs(76, 183).addBox(-6.5F, 9.4F, -9.1F, 4, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_tab0", CubeListBuilder.create().texOffs(196, 210).addBox(-5F, 11.5F, -9.8F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_mp1", CubeListBuilder.create().texOffs(116, 142).addBox(-2F, 9.75F, -9F, 4, 8, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_mf1", CubeListBuilder.create().texOffs(88, 183).addBox(-2F, 9.4F, -9.1F, 4, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_tab1", CubeListBuilder.create().texOffs(200, 210).addBox(-0.5F, 11.5F, -9.8F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_mp2", CubeListBuilder.create().texOffs(128, 142).addBox(2.5F, 9.75F, -9F, 4, 8, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_mf2", CubeListBuilder.create().texOffs(100, 183).addBox(2.5F, 9.4F, -9.1F, 4, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_tab2", CubeListBuilder.create().texOffs(204, 210).addBox(4F, 11.5F, -9.8F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_gunner_admin", CubeListBuilder.create().texOffs(96, 201).addBox(-3.5F, 7F, -6.9F, 7, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_pf_m", CubeListBuilder.create().texOffs(222, 74).addBox(-7F, 4F, -6.25F, 14, 13, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_pf_t", CubeListBuilder.create().texOffs(86, 193).addBox(-5F, 2F, -6.25F, 10, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_pf_cl", CubeListBuilder.create().texOffs(176, 204).addBox(-6F, 3F, -6.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_pf_cr", CubeListBuilder.create().texOffs(182, 204).addBox(5F, 3F, -6.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_velcro", CubeListBuilder.create().texOffs(112, 201).addBox(-3.5F, 4.25F, -6.65F, 7, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_pb_m", CubeListBuilder.create().texOffs(146, 58).addBox(-7F, 4F, 4.25F, 14, 14, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_pb_t", CubeListBuilder.create().texOffs(110, 193).addBox(-5F, 2F, 4.25F, 10, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_pb_cl", CubeListBuilder.create().texOffs(188, 204).addBox(-6F, 3F, 4.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_pb_cr", CubeListBuilder.create().texOffs(194, 204).addBox(5F, 3F, 4.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_drag", CubeListBuilder.create().texOffs(180, 197).addBox(-2F, 0.75F, 5.25F, 4, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_hyd", CubeListBuilder.create().texOffs(162, 130).addBox(-5F, 5.5F, 6F, 10, 10, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_sh_pad_r", CubeListBuilder.create().texOffs(0, 118).addBox(-6.25F, -1.5F, -5F, 4, 2, 10), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_sh_f_r", CubeListBuilder.create().texOffs(120, 177).addBox(-6.25F, -0.25F, -6.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_bk_f_r", CubeListBuilder.create().texOffs(208, 207).addBox(-5.25F, 2.65F, -6.95F, 2, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_sh_b_r", CubeListBuilder.create().texOffs(132, 177).addBox(-6.25F, -0.25F, 4.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_sh_pad_l", CubeListBuilder.create().texOffs(28, 118).addBox(2.25F, -1.5F, -5F, 4, 2, 10), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_sh_f_l", CubeListBuilder.create().texOffs(144, 177).addBox(2.25F, -0.25F, -6.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_bk_f_l", CubeListBuilder.create().texOffs(214, 207).addBox(3.25F, 2.65F, -6.95F, 2, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_sh_b_l", CubeListBuilder.create().texOffs(156, 177).addBox(2.25F, -0.25F, 4.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_cb_r", CubeListBuilder.create().texOffs(224, 0).addBox(-9.25F, 8.25F, -5.75F, 2, 8, 12), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_cb_l", CubeListBuilder.create().texOffs(0, 20).addBox(7.25F, 8.25F, -5.75F, 2, 8, 12), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_el_r", CubeListBuilder.create().texOffs(152, 162).addBox(-9.55F, 11.25F, -2F, 1, 2, 4), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_el_l", CubeListBuilder.create().texOffs(162, 162).addBox(8.55F, 11.25F, -2F, 1, 2, 4), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_sbk_r", CubeListBuilder.create().texOffs(134, 193).addBox(-9.65F, 9.25F, -5.2F, 1, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_sbk_l", CubeListBuilder.create().texOffs(140, 193).addBox(8.65F, 9.25F, -5.2F, 1, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_placard", CubeListBuilder.create().texOffs(78, 152).addBox(-7F, 9.5F, -7F, 14, 8, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_tp", CubeListBuilder.create().texOffs(48, 142).addBox(-6.5F, 9.75F, -9.25F, 8, 8, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_wr", CubeListBuilder.create().texOffs(12, 183).addBox(-5.5F, 6.5F, -8.8F, 1, 4, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_wr_h", CubeListBuilder.create().texOffs(228, 197).addBox(-6F, 5.25F, -8.8F, 2, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_sd", CubeListBuilder.create().texOffs(236, 183).addBox(-1F, 7.5F, -8.7F, 1, 3, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_mp_r", CubeListBuilder.create().texOffs(140, 142).addBox(2.5F, 9.75F, -9F, 4, 8, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_tool_mf_r", CubeListBuilder.create().texOffs(112, 183).addBox(2.5F, 9.4F, -9.1F, 4, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_pf_m", CubeListBuilder.create().texOffs(64, 130).addBox(-7F, 5F, -6.25F, 14, 10, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_pf_t", CubeListBuilder.create().texOffs(146, 193).addBox(-5F, 3F, -6.25F, 10, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_pf_cl", CubeListBuilder.create().texOffs(200, 204).addBox(-6F, 4F, -6.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_pf_cr", CubeListBuilder.create().texOffs(206, 204).addBox(5F, 4F, -6.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_velcro", CubeListBuilder.create().texOffs(128, 201).addBox(-3.5F, 5.25F, -6.65F, 7, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_pb_m", CubeListBuilder.create().texOffs(0, 105).addBox(-7F, 5F, 4.25F, 14, 11, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_pb_t", CubeListBuilder.create().texOffs(170, 193).addBox(-5F, 3F, 4.25F, 10, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_pb_cl", CubeListBuilder.create().texOffs(212, 204).addBox(-6F, 4F, 4.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_pb_cr", CubeListBuilder.create().texOffs(218, 204).addBox(5F, 4F, 4.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_drag", CubeListBuilder.create().texOffs(192, 197).addBox(-2F, 1.75F, 5.25F, 4, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_hyd", CubeListBuilder.create().texOffs(22, 162).addBox(-5F, 6.5F, 6F, 10, 7, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_sh_pad_r", CubeListBuilder.create().texOffs(56, 118).addBox(-6.25F, -1.5F, -5F, 4, 2, 10), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_sh_f_r", CubeListBuilder.create().texOffs(24, 170).addBox(-6.25F, 0.25F, -6.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_bk_f_r", CubeListBuilder.create().texOffs(220, 207).addBox(-5.25F, 3.65F, -6.95F, 2, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_sh_b_r", CubeListBuilder.create().texOffs(36, 170).addBox(-6.25F, 0.25F, 4.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_sh_pad_l", CubeListBuilder.create().texOffs(84, 118).addBox(2.25F, -1.5F, -5F, 4, 2, 10), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_sh_f_l", CubeListBuilder.create().texOffs(48, 170).addBox(2.25F, 0.25F, -6.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_bk_f_l", CubeListBuilder.create().texOffs(226, 207).addBox(3.25F, 3.65F, -6.95F, 2, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_sh_b_l", CubeListBuilder.create().texOffs(60, 170).addBox(2.25F, 0.25F, 4.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_cb_r", CubeListBuilder.create().texOffs(28, 20).addBox(-9.25F, 6.25F, -5.75F, 2, 8, 12), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_cb_l", CubeListBuilder.create().texOffs(56, 20).addBox(7.25F, 6.25F, -5.75F, 2, 8, 12), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_el_r", CubeListBuilder.create().texOffs(172, 162).addBox(-9.55F, 9.25F, -2F, 1, 2, 4), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_el_l", CubeListBuilder.create().texOffs(182, 162).addBox(8.55F, 9.25F, -2F, 1, 2, 4), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_sbk_r", CubeListBuilder.create().texOffs(194, 193).addBox(-9.65F, 7.25F, -5.2F, 1, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_sbk_l", CubeListBuilder.create().texOffs(200, 193).addBox(8.65F, 7.25F, -5.2F, 1, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_radio", CubeListBuilder.create().texOffs(24, 142).addBox(9F, 6.75F, -2.5F, 2, 6, 4), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_ant", CubeListBuilder.create().texOffs(80, 170).addBox(9.5F, 0.75F, -1F, 1, 6, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_placard", CubeListBuilder.create().texOffs(108, 152).addBox(-7F, 7.5F, -7F, 14, 8, 1), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_mp0", CubeListBuilder.create().texOffs(138, 152).addBox(-2F, 7.75F, -8.75F, 4, 8, 2), PartPose.ZERO);
        body.addOrReplaceChild("wheel_sniper_mf0", CubeListBuilder.create().texOffs(72, 197).addBox(-2F, 7.3F, -8.8F, 4, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("fang_leader_pf_m", CubeListBuilder.create().texOffs(98, 40).addBox(-7.5F, 4F, -5.55F, 15, 15, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_leader_pf_t", CubeListBuilder.create().texOffs(108, 197).addBox(-5.5F, 2F, -5.55F, 11, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_leader_pf_cl", CubeListBuilder.create().texOffs(48, 207).addBox(-6.5F, 3F, -5.55F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_leader_pf_cr", CubeListBuilder.create().texOffs(52, 207).addBox(5.5F, 3F, -5.55F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_leader_bs0_0", CubeListBuilder.create().texOffs(232, 207).addBox(-6.9F, 5.1F, -6.5F, 3, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_leader_bs0_1", CubeListBuilder.create().texOffs(240, 207).addBox(-3.4F, 5.1F, -6.5F, 3, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_leader_bs0_2", CubeListBuilder.create().texOffs(248, 207).addBox(0.1F, 5.1F, -6.5F, 3, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_leader_bs0_3", CubeListBuilder.create().texOffs(0, 210).addBox(3.6F, 5.1F, -6.5F, 3, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_leader_bs1_0", CubeListBuilder.create().texOffs(44, 210).addBox(-5.2F, 8.6F, -6.5F, 3, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_leader_bs1_1", CubeListBuilder.create().texOffs(52, 210).addBox(-1.7F, 8.6F, -6.5F, 3, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_leader_bs1_2", CubeListBuilder.create().texOffs(60, 210).addBox(1.8F, 8.6F, -6.5F, 3, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_leader_bs2_0", CubeListBuilder.create().texOffs(68, 210).addBox(-6.9F, 12.1F, -6.5F, 3, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_leader_bs2_1", CubeListBuilder.create().texOffs(76, 210).addBox(-3.4F, 12.1F, -6.5F, 3, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_leader_bs2_2", CubeListBuilder.create().texOffs(84, 210).addBox(0.1F, 12.1F, -6.5F, 3, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_leader_bs2_3", CubeListBuilder.create().texOffs(92, 210).addBox(3.6F, 12.1F, -6.5F, 3, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_leader_bs3_0", CubeListBuilder.create().texOffs(100, 210).addBox(-5.2F, 15.6F, -6.5F, 3, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_leader_bs3_1", CubeListBuilder.create().texOffs(108, 210).addBox(-1.7F, 15.6F, -6.5F, 3, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_leader_bs3_2", CubeListBuilder.create().texOffs(116, 210).addBox(1.8F, 15.6F, -6.5F, 3, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_leader_lace_r", CubeListBuilder.create().texOffs(32, 40).addBox(-8.5F, 6F, -5.1F, 1, 10, 7), PartPose.ZERO);
        body.addOrReplaceChild("fang_leader_lace_l", CubeListBuilder.create().texOffs(48, 40).addBox(7.5F, 6F, -5.1F, 1, 10, 7), PartPose.ZERO);
        body.addOrReplaceChild("fang_beater_sl0", CubeListBuilder.create().texOffs(130, 40).addBox(-7F, 3.5F, -5.55F, 2, 15, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_beater_sl1", CubeListBuilder.create().texOffs(64, 90).addBox(-5F, 4.5F, -5.55F, 2, 13, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_beater_sl2", CubeListBuilder.create().texOffs(136, 40).addBox(-3F, 3.5F, -5.55F, 2, 15, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_beater_sl3", CubeListBuilder.create().texOffs(242, 58).addBox(-1F, 3.5F, -5.55F, 2, 14, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_beater_sl4", CubeListBuilder.create().texOffs(248, 58).addBox(1F, 4.5F, -5.55F, 2, 14, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_beater_sl5", CubeListBuilder.create().texOffs(0, 74).addBox(3F, 3.5F, -5.55F, 2, 14, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_beater_sl6", CubeListBuilder.create().texOffs(142, 40).addBox(5F, 3.5F, -5.55F, 2, 15, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_beater_cord1", CubeListBuilder.create().texOffs(208, 210).addBox(-7.5F, 6F, -6.4F, 15, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_beater_cord2", CubeListBuilder.create().texOffs(0, 213).addBox(-7.5F, 14.5F, -6.4F, 15, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_beater_tie_r", CubeListBuilder.create().texOffs(210, 152).addBox(-8.5F, 6F, -5.1F, 1, 1, 7), PartPose.ZERO);
        body.addOrReplaceChild("fang_beater_tie_l", CubeListBuilder.create().texOffs(226, 152).addBox(7.5F, 6F, -5.1F, 1, 1, 7), PartPose.ZERO);
        body.addOrReplaceChild("fang_trapper_pf_m", CubeListBuilder.create().texOffs(224, 118).addBox(-6F, 5.75F, -5.55F, 12, 10, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_trapper_pf_t", CubeListBuilder.create().texOffs(144, 201).addBox(-4.5F, 3.75F, -5.55F, 9, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_trapper_pf_cl", CubeListBuilder.create().texOffs(96, 207).addBox(-5.38F, 4.62F, -5.55F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_trapper_pf_cr", CubeListBuilder.create().texOffs(100, 207).addBox(4.38F, 4.62F, -5.55F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_trapper_str_r", CubeListBuilder.create().texOffs(0, 130).addBox(-5F, -0.65F, -5.25F, 2, 5, 6), PartPose.ZERO);
        body.addOrReplaceChild("fang_trapper_str_l", CubeListBuilder.create().texOffs(16, 130).addBox(3F, -0.65F, -5.25F, 2, 5, 6), PartPose.ZERO);
        body.addOrReplaceChild("fang_shooter_pf_m", CubeListBuilder.create().texOffs(70, 90).addBox(-6F, 4.75F, -5.55F, 12, 12, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_shooter_pf_t", CubeListBuilder.create().texOffs(164, 201).addBox(-4.5F, 2.75F, -5.55F, 9, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_shooter_pf_cl", CubeListBuilder.create().texOffs(104, 207).addBox(-5.38F, 3.62F, -5.55F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_shooter_pf_cr", CubeListBuilder.create().texOffs(108, 207).addBox(4.38F, 3.62F, -5.55F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_shooter_tt0", CubeListBuilder.create().texOffs(72, 207).addBox(-5.5F, 17.1F, -5.55F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_shooter_tt1", CubeListBuilder.create().texOffs(76, 207).addBox(-3.5F, 17.1F, -5.55F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_shooter_tt2", CubeListBuilder.create().texOffs(80, 207).addBox(-1.5F, 17.1F, -5.55F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_shooter_tt3", CubeListBuilder.create().texOffs(84, 207).addBox(0.5F, 17.1F, -5.55F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_shooter_tt4", CubeListBuilder.create().texOffs(88, 207).addBox(2.5F, 17.1F, -5.55F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_shooter_tt5", CubeListBuilder.create().texOffs(92, 207).addBox(4.5F, 17.1F, -5.55F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_shooter_cord", CubeListBuilder.create().texOffs(184, 201).addBox(-7F, 1.65F, -6.15F, 14, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("fang_shooter_hole_r", CubeListBuilder.create().texOffs(76, 213).addBox(-4.5F, 4.5F, -6.2F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("fang_shooter_hole_l", CubeListBuilder.create().texOffs(80, 213).addBox(3.5F, 4.5F, -6.2F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_pf_m", CubeListBuilder.create().texOffs(0, 90).addBox(-7F, 4F, -6.25F, 14, 13, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_pf_t", CubeListBuilder.create().texOffs(206, 193).addBox(-5F, 2F, -6.25F, 10, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_pf_cl", CubeListBuilder.create().texOffs(224, 204).addBox(-6F, 3F, -6.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_pf_cr", CubeListBuilder.create().texOffs(230, 204).addBox(5F, 3F, -6.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_velcro", CubeListBuilder.create().texOffs(216, 201).addBox(-3.5F, 4.25F, -6.65F, 7, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_pb_m", CubeListBuilder.create().texOffs(178, 58).addBox(-7F, 4F, 4.25F, 14, 14, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_pb_t", CubeListBuilder.create().texOffs(230, 193).addBox(-5F, 2F, 4.25F, 10, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_pb_cl", CubeListBuilder.create().texOffs(236, 204).addBox(-6F, 3F, 4.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_pb_cr", CubeListBuilder.create().texOffs(242, 204).addBox(5F, 3F, 4.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_drag", CubeListBuilder.create().texOffs(204, 197).addBox(-2F, 0.75F, 5.25F, 4, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_hyd", CubeListBuilder.create().texOffs(184, 130).addBox(-5F, 5.5F, 6F, 10, 10, 1), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_sh_pad_r", CubeListBuilder.create().texOffs(112, 118).addBox(-6.25F, -1.5F, -5F, 4, 2, 10), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_sh_f_r", CubeListBuilder.create().texOffs(168, 177).addBox(-6.25F, -0.25F, -6.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_bk_f_r", CubeListBuilder.create().texOffs(8, 210).addBox(-5.25F, 2.65F, -6.95F, 2, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_sh_b_r", CubeListBuilder.create().texOffs(180, 177).addBox(-6.25F, -0.25F, 4.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_sh_pad_l", CubeListBuilder.create().texOffs(140, 118).addBox(2.25F, -1.5F, -5F, 4, 2, 10), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_sh_f_l", CubeListBuilder.create().texOffs(192, 177).addBox(2.25F, -0.25F, -6.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_bk_f_l", CubeListBuilder.create().texOffs(14, 210).addBox(3.25F, 2.65F, -6.95F, 2, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_sh_b_l", CubeListBuilder.create().texOffs(204, 177).addBox(2.25F, -0.25F, 4.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_cb_r", CubeListBuilder.create().texOffs(84, 20).addBox(-9.25F, 8.25F, -5.75F, 2, 8, 12), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_cb_l", CubeListBuilder.create().texOffs(112, 20).addBox(7.25F, 8.25F, -5.75F, 2, 8, 12), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_el_r", CubeListBuilder.create().texOffs(192, 162).addBox(-9.55F, 11.25F, -2F, 1, 2, 4), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_el_l", CubeListBuilder.create().texOffs(202, 162).addBox(8.55F, 11.25F, -2F, 1, 2, 4), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_sbk_r", CubeListBuilder.create().texOffs(0, 197).addBox(-9.65F, 9.25F, -5.2F, 1, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_sbk_l", CubeListBuilder.create().texOffs(6, 197).addBox(8.65F, 9.25F, -5.2F, 1, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_placard", CubeListBuilder.create().texOffs(150, 152).addBox(-7F, 9.5F, -7F, 14, 8, 1), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_throat", CubeListBuilder.create().texOffs(164, 170).addBox(-5F, -1.75F, -6.65F, 10, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_side_r", CubeListBuilder.create().texOffs(232, 40).addBox(-9.5F, 7F, -3.5F, 1, 9, 7), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_side_l", CubeListBuilder.create().texOffs(0, 58).addBox(8.5F, 7F, -3.5F, 1, 9, 7), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_ex0", CubeListBuilder.create().texOffs(206, 130).addBox(-5.75F, 9.5F, -9F, 4, 8, 3), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_exf0", CubeListBuilder.create().texOffs(200, 170).addBox(-6.25F, 9F, -9.1F, 5, 2, 3), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_exr0", CubeListBuilder.create().texOffs(20, 210).addBox(-4.75F, 10.75F, -9.75F, 2, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_ex1", CubeListBuilder.create().texOffs(220, 130).addBox(1.75F, 9.5F, -9F, 4, 8, 3), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_exf1", CubeListBuilder.create().texOffs(216, 170).addBox(1.25F, 9F, -9.1F, 5, 2, 3), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_exr1", CubeListBuilder.create().texOffs(26, 210).addBox(2.75F, 10.75F, -9.75F, 2, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("vigil_boss_admin", CubeListBuilder.create().texOffs(16, 183).addBox(-3.5F, 5F, -6.9F, 7, 4, 1), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_pf_m", CubeListBuilder.create().texOffs(32, 90).addBox(-7F, 4F, -6.25F, 14, 13, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_pf_t", CubeListBuilder.create().texOffs(12, 197).addBox(-5F, 2F, -6.25F, 10, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_pf_cl", CubeListBuilder.create().texOffs(248, 204).addBox(-6F, 3F, -6.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_pf_cr", CubeListBuilder.create().texOffs(0, 207).addBox(5F, 3F, -6.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_velcro", CubeListBuilder.create().texOffs(232, 201).addBox(-3.5F, 4.25F, -6.65F, 7, 2, 1), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_pb_m", CubeListBuilder.create().texOffs(210, 58).addBox(-7F, 4F, 4.25F, 14, 14, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_pb_t", CubeListBuilder.create().texOffs(36, 197).addBox(-5F, 2F, 4.25F, 10, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_pb_cl", CubeListBuilder.create().texOffs(6, 207).addBox(-6F, 3F, 4.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_pb_cr", CubeListBuilder.create().texOffs(12, 207).addBox(5F, 3F, 4.25F, 1, 1, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_drag", CubeListBuilder.create().texOffs(216, 197).addBox(-2F, 0.75F, 5.25F, 4, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_hyd", CubeListBuilder.create().texOffs(234, 130).addBox(-5F, 5.5F, 6F, 10, 10, 1), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_sh_pad_r", CubeListBuilder.create().texOffs(168, 118).addBox(-6.25F, -1.5F, -5F, 4, 2, 10), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_sh_f_r", CubeListBuilder.create().texOffs(216, 177).addBox(-6.25F, -0.25F, -6.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_bk_f_r", CubeListBuilder.create().texOffs(32, 210).addBox(-5.25F, 2.65F, -6.95F, 2, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_sh_b_r", CubeListBuilder.create().texOffs(228, 177).addBox(-6.25F, -0.25F, 4.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_sh_pad_l", CubeListBuilder.create().texOffs(196, 118).addBox(2.25F, -1.5F, -5F, 4, 2, 10), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_sh_f_l", CubeListBuilder.create().texOffs(240, 177).addBox(2.25F, -0.25F, -6.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_bk_f_l", CubeListBuilder.create().texOffs(38, 210).addBox(3.25F, 2.65F, -6.95F, 2, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_sh_b_l", CubeListBuilder.create().texOffs(0, 183).addBox(2.25F, -0.25F, 4.55F, 4, 4, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_cb_r", CubeListBuilder.create().texOffs(140, 20).addBox(-9.25F, 8.25F, -5.75F, 2, 8, 12), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_cb_l", CubeListBuilder.create().texOffs(168, 20).addBox(7.25F, 8.25F, -5.75F, 2, 8, 12), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_el_r", CubeListBuilder.create().texOffs(212, 162).addBox(-9.55F, 11.25F, -2F, 1, 2, 4), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_el_l", CubeListBuilder.create().texOffs(222, 162).addBox(8.55F, 11.25F, -2F, 1, 2, 4), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_sbk_r", CubeListBuilder.create().texOffs(60, 197).addBox(-9.65F, 9.25F, -5.2F, 1, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_sbk_l", CubeListBuilder.create().texOffs(66, 197).addBox(8.65F, 9.25F, -5.2F, 1, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_radio", CubeListBuilder.create().texOffs(36, 142).addBox(9F, 8.75F, -2.5F, 2, 6, 4), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_ant", CubeListBuilder.create().texOffs(84, 170).addBox(9.5F, 2.75F, -1F, 1, 6, 1), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_placard", CubeListBuilder.create().texOffs(180, 152).addBox(-7F, 9.5F, -7F, 14, 8, 1), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_mp0", CubeListBuilder.create().texOffs(152, 142).addBox(-6.5F, 9.75F, -9F, 4, 8, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_mf0", CubeListBuilder.create().texOffs(124, 183).addBox(-6.5F, 9.4F, -9.1F, 4, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_tab0", CubeListBuilder.create().texOffs(32, 213).addBox(-5F, 11.5F, -9.8F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_mp1", CubeListBuilder.create().texOffs(164, 142).addBox(-2F, 9.75F, -9F, 4, 8, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_mf1", CubeListBuilder.create().texOffs(136, 183).addBox(-2F, 9.4F, -9.1F, 4, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_tab1", CubeListBuilder.create().texOffs(36, 213).addBox(-0.5F, 11.5F, -9.8F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_mp2", CubeListBuilder.create().texOffs(176, 142).addBox(2.5F, 9.75F, -9F, 4, 8, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_mf2", CubeListBuilder.create().texOffs(148, 183).addBox(2.5F, 9.4F, -9.1F, 4, 2, 2), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_tab2", CubeListBuilder.create().texOffs(40, 213).addBox(4F, 11.5F, -9.8F, 1, 1, 1), PartPose.ZERO);
        body.addOrReplaceChild("vigil_follower_admin", CubeListBuilder.create().texOffs(0, 204).addBox(-3.5F, 7F, -6.9F, 7, 2, 1), PartPose.ZERO);
        return LayerDefinition.create(mesh, 256, 256);
    }

    private static final String[][] INDEX = {
            {"ash_leader_pf_m", "0"},
            {"ash_leader_pf_t", "0"},
            {"ash_leader_pf_cl", "0"},
            {"ash_leader_pf_cr", "0"},
            {"ash_leader_pb_m", "0"},
            {"ash_leader_pb_t", "0"},
            {"ash_leader_pb_cl", "0"},
            {"ash_leader_pb_cr", "0"},
            {"ash_leader_ut0", "0"},
            {"ash_leader_ut1", "0"},
            {"ash_leader_ut2", "0"},
            {"ash_leader_ut3", "0"},
            {"ash_leader_ut4", "0"},
            {"ash_leader_ut5", "0"},
            {"ash_leader_ut6", "0"},
            {"ash_leader_lt0", "0"},
            {"ash_leader_lt1", "0"},
            {"ash_leader_lt2", "0"},
            {"ash_leader_lt3", "0"},
            {"ash_leader_lt4", "0"},
            {"ash_leader_lt5", "0"},
            {"ash_leader_fr0", "0"},
            {"ash_leader_ft0", "0"},
            {"ash_leader_fr1", "0"},
            {"ash_leader_ft1", "0"},
            {"ash_leader_fr2", "0"},
            {"ash_leader_ft2", "0"},
            {"ash_leader_fr3", "0"},
            {"ash_leader_ft3", "0"},
            {"ash_leader_rv0", "0"},
            {"ash_leader_rv1", "0"},
            {"ash_leader_rv2", "0"},
            {"ash_leader_rv3", "0"},
            {"ash_leader_ch0", "0"},
            {"ash_leader_ch1", "0"},
            {"ash_leader_ch2", "0"},
            {"ash_leader_ch3", "0"},
            {"ash_leader_ch4", "0"},
            {"ash_leader_ch5", "0"},
            {"ash_leader_ch6", "0"},
            {"ash_leader_ch7", "0"},
            {"ash_leader_ch8", "0"},
            {"ash_leader_tr_r", "0"},
            {"ash_leader_trf_r", "0"},
            {"ash_leader_trb_r", "0"},
            {"ash_leader_tr_l", "0"},
            {"ash_leader_trf_l", "0"},
            {"ash_leader_trb_l", "0"},
            {"ash_leader_tp_r", "0"},
            {"ash_leader_tp_l", "0"},
            {"ash_gunner_pf_m", "1"},
            {"ash_gunner_pf_t", "1"},
            {"ash_gunner_pf_cl", "1"},
            {"ash_gunner_pf_cr", "1"},
            {"ash_gunner_velcro", "1"},
            {"ash_gunner_pb_m", "1"},
            {"ash_gunner_pb_t", "1"},
            {"ash_gunner_pb_cl", "1"},
            {"ash_gunner_pb_cr", "1"},
            {"ash_gunner_drag", "1"},
            {"ash_gunner_hyd", "1"},
            {"ash_gunner_sh_pad_r", "1"},
            {"ash_gunner_sh_f_r", "1"},
            {"ash_gunner_bk_f_r", "1"},
            {"ash_gunner_sh_b_r", "1"},
            {"ash_gunner_sh_pad_l", "1"},
            {"ash_gunner_sh_f_l", "1"},
            {"ash_gunner_bk_f_l", "1"},
            {"ash_gunner_sh_b_l", "1"},
            {"ash_gunner_cb_r", "1"},
            {"ash_gunner_cb_l", "1"},
            {"ash_gunner_el_r", "1"},
            {"ash_gunner_el_l", "1"},
            {"ash_gunner_sbk_r", "1"},
            {"ash_gunner_sbk_l", "1"},
            {"ash_gunner_radio", "1"},
            {"ash_gunner_ant", "1"},
            {"ash_gunner_placard", "1"},
            {"ash_gunner_mp0", "1"},
            {"ash_gunner_mf0", "1"},
            {"ash_gunner_tab0", "1"},
            {"ash_gunner_mp1", "1"},
            {"ash_gunner_mf1", "1"},
            {"ash_gunner_tab1", "1"},
            {"ash_gunner_mp2", "1"},
            {"ash_gunner_mf2", "1"},
            {"ash_gunner_tab2", "1"},
            {"ash_gunner_admin", "1"},
            {"ash_rusher_pf_m", "2"},
            {"ash_rusher_pf_t", "2"},
            {"ash_rusher_pf_cl", "2"},
            {"ash_rusher_pf_cr", "2"},
            {"ash_rusher_velcro", "2"},
            {"ash_rusher_pb_m", "2"},
            {"ash_rusher_pb_t", "2"},
            {"ash_rusher_pb_cl", "2"},
            {"ash_rusher_pb_cr", "2"},
            {"ash_rusher_drag", "2"},
            {"ash_rusher_hyd", "2"},
            {"ash_rusher_sh_pad_r", "2"},
            {"ash_rusher_sh_f_r", "2"},
            {"ash_rusher_bk_f_r", "2"},
            {"ash_rusher_sh_b_r", "2"},
            {"ash_rusher_sh_pad_l", "2"},
            {"ash_rusher_sh_f_l", "2"},
            {"ash_rusher_bk_f_l", "2"},
            {"ash_rusher_sh_b_l", "2"},
            {"ash_rusher_cb_r", "2"},
            {"ash_rusher_cb_l", "2"},
            {"ash_rusher_el_r", "2"},
            {"ash_rusher_el_l", "2"},
            {"ash_rusher_sbk_r", "2"},
            {"ash_rusher_sbk_l", "2"},
            {"ash_rusher_placard", "2"},
            {"ash_rusher_loop", "2"},
            {"ash_rusher_shell0", "2"},
            {"ash_rusher_shell1", "2"},
            {"ash_rusher_shell2", "2"},
            {"ash_rusher_shell3", "2"},
            {"ash_rusher_shell4", "2"},
            {"ash_rusher_shell5", "2"},
            {"ash_rusher_shell6", "2"},
            {"ash_rusher_admin", "2"},
            {"ash_rusher_side_r", "2"},
            {"ash_rusher_side_l", "2"},
            {"ash_melee_pf_m", "3"},
            {"ash_melee_pf_t", "3"},
            {"ash_melee_pf_cl", "3"},
            {"ash_melee_pf_cr", "3"},
            {"ash_melee_velcro", "3"},
            {"ash_melee_pb_m", "3"},
            {"ash_melee_pb_t", "3"},
            {"ash_melee_pb_cl", "3"},
            {"ash_melee_pb_cr", "3"},
            {"ash_melee_drag", "3"},
            {"ash_melee_hyd", "3"},
            {"ash_melee_sh_pad_r", "3"},
            {"ash_melee_sh_f_r", "3"},
            {"ash_melee_bk_f_r", "3"},
            {"ash_melee_sh_b_r", "3"},
            {"ash_melee_sh_pad_l", "3"},
            {"ash_melee_sh_f_l", "3"},
            {"ash_melee_bk_f_l", "3"},
            {"ash_melee_sh_b_l", "3"},
            {"ash_melee_cb_r", "3"},
            {"ash_melee_cb_l", "3"},
            {"ash_melee_el_r", "3"},
            {"ash_melee_el_l", "3"},
            {"ash_melee_sbk_r", "3"},
            {"ash_melee_sbk_l", "3"},
            {"ash_melee_placard", "3"},
            {"ash_melee_tw_r", "3"},
            {"ash_melee_tw_l", "3"},
            {"wheel_leader_pf_m", "4"},
            {"wheel_leader_pf_t", "4"},
            {"wheel_leader_pf_cl", "4"},
            {"wheel_leader_pf_cr", "4"},
            {"wheel_leader_pb_m", "4"},
            {"wheel_leader_pb_t", "4"},
            {"wheel_leader_pb_cl", "4"},
            {"wheel_leader_pb_cr", "4"},
            {"wheel_leader_crease", "4"},
            {"wheel_leader_handle", "4"},
            {"wheel_leader_hub_o", "4"},
            {"wheel_leader_hub_i", "4"},
            {"wheel_leader_hub_c", "4"},
            {"wheel_leader_lug0", "4"},
            {"wheel_leader_lug1", "4"},
            {"wheel_leader_lug2", "4"},
            {"wheel_leader_lug3", "4"},
            {"wheel_leader_lug4", "4"},
            {"wheel_leader_bolt0", "4"},
            {"wheel_leader_bolt1", "4"},
            {"wheel_leader_bolt2", "4"},
            {"wheel_leader_bolt3", "4"},
            {"wheel_leader_tire_f", "4"},
            {"wheel_leader_tire_b", "4"},
            {"wheel_leader_tire_r", "4"},
            {"wheel_leader_tire_l", "4"},
            {"wheel_leader_lt_r", "4"},
            {"wheel_leader_lt_l", "4"},
            {"wheel_gunner_pf_m", "5"},
            {"wheel_gunner_pf_t", "5"},
            {"wheel_gunner_pf_cl", "5"},
            {"wheel_gunner_pf_cr", "5"},
            {"wheel_gunner_velcro", "5"},
            {"wheel_gunner_pb_m", "5"},
            {"wheel_gunner_pb_t", "5"},
            {"wheel_gunner_pb_cl", "5"},
            {"wheel_gunner_pb_cr", "5"},
            {"wheel_gunner_drag", "5"},
            {"wheel_gunner_hyd", "5"},
            {"wheel_gunner_sh_pad_r", "5"},
            {"wheel_gunner_sh_f_r", "5"},
            {"wheel_gunner_bk_f_r", "5"},
            {"wheel_gunner_sh_b_r", "5"},
            {"wheel_gunner_sh_pad_l", "5"},
            {"wheel_gunner_sh_f_l", "5"},
            {"wheel_gunner_bk_f_l", "5"},
            {"wheel_gunner_sh_b_l", "5"},
            {"wheel_gunner_cb_r", "5"},
            {"wheel_gunner_cb_l", "5"},
            {"wheel_gunner_el_r", "5"},
            {"wheel_gunner_el_l", "5"},
            {"wheel_gunner_sbk_r", "5"},
            {"wheel_gunner_sbk_l", "5"},
            {"wheel_gunner_radio", "5"},
            {"wheel_gunner_ant", "5"},
            {"wheel_gunner_placard", "5"},
            {"wheel_gunner_mp0", "5"},
            {"wheel_gunner_mf0", "5"},
            {"wheel_gunner_tab0", "5"},
            {"wheel_gunner_mp1", "5"},
            {"wheel_gunner_mf1", "5"},
            {"wheel_gunner_tab1", "5"},
            {"wheel_gunner_mp2", "5"},
            {"wheel_gunner_mf2", "5"},
            {"wheel_gunner_tab2", "5"},
            {"wheel_gunner_admin", "5"},
            {"wheel_tool_pf_m", "6"},
            {"wheel_tool_pf_t", "6"},
            {"wheel_tool_pf_cl", "6"},
            {"wheel_tool_pf_cr", "6"},
            {"wheel_tool_velcro", "6"},
            {"wheel_tool_pb_m", "6"},
            {"wheel_tool_pb_t", "6"},
            {"wheel_tool_pb_cl", "6"},
            {"wheel_tool_pb_cr", "6"},
            {"wheel_tool_drag", "6"},
            {"wheel_tool_hyd", "6"},
            {"wheel_tool_sh_pad_r", "6"},
            {"wheel_tool_sh_f_r", "6"},
            {"wheel_tool_bk_f_r", "6"},
            {"wheel_tool_sh_b_r", "6"},
            {"wheel_tool_sh_pad_l", "6"},
            {"wheel_tool_sh_f_l", "6"},
            {"wheel_tool_bk_f_l", "6"},
            {"wheel_tool_sh_b_l", "6"},
            {"wheel_tool_cb_r", "6"},
            {"wheel_tool_cb_l", "6"},
            {"wheel_tool_el_r", "6"},
            {"wheel_tool_el_l", "6"},
            {"wheel_tool_sbk_r", "6"},
            {"wheel_tool_sbk_l", "6"},
            {"wheel_tool_placard", "6"},
            {"wheel_tool_tp", "6"},
            {"wheel_tool_wr", "6"},
            {"wheel_tool_wr_h", "6"},
            {"wheel_tool_sd", "6"},
            {"wheel_tool_mp_r", "6"},
            {"wheel_tool_mf_r", "6"},
            {"wheel_sniper_pf_m", "7"},
            {"wheel_sniper_pf_t", "7"},
            {"wheel_sniper_pf_cl", "7"},
            {"wheel_sniper_pf_cr", "7"},
            {"wheel_sniper_velcro", "7"},
            {"wheel_sniper_pb_m", "7"},
            {"wheel_sniper_pb_t", "7"},
            {"wheel_sniper_pb_cl", "7"},
            {"wheel_sniper_pb_cr", "7"},
            {"wheel_sniper_drag", "7"},
            {"wheel_sniper_hyd", "7"},
            {"wheel_sniper_sh_pad_r", "7"},
            {"wheel_sniper_sh_f_r", "7"},
            {"wheel_sniper_bk_f_r", "7"},
            {"wheel_sniper_sh_b_r", "7"},
            {"wheel_sniper_sh_pad_l", "7"},
            {"wheel_sniper_sh_f_l", "7"},
            {"wheel_sniper_bk_f_l", "7"},
            {"wheel_sniper_sh_b_l", "7"},
            {"wheel_sniper_cb_r", "7"},
            {"wheel_sniper_cb_l", "7"},
            {"wheel_sniper_el_r", "7"},
            {"wheel_sniper_el_l", "7"},
            {"wheel_sniper_sbk_r", "7"},
            {"wheel_sniper_sbk_l", "7"},
            {"wheel_sniper_radio", "7"},
            {"wheel_sniper_ant", "7"},
            {"wheel_sniper_placard", "7"},
            {"wheel_sniper_mp0", "7"},
            {"wheel_sniper_mf0", "7"},
            {"fang_leader_pf_m", "8"},
            {"fang_leader_pf_t", "8"},
            {"fang_leader_pf_cl", "8"},
            {"fang_leader_pf_cr", "8"},
            {"fang_leader_bs0_0", "8"},
            {"fang_leader_bs0_1", "8"},
            {"fang_leader_bs0_2", "8"},
            {"fang_leader_bs0_3", "8"},
            {"fang_leader_bs1_0", "8"},
            {"fang_leader_bs1_1", "8"},
            {"fang_leader_bs1_2", "8"},
            {"fang_leader_bs2_0", "8"},
            {"fang_leader_bs2_1", "8"},
            {"fang_leader_bs2_2", "8"},
            {"fang_leader_bs2_3", "8"},
            {"fang_leader_bs3_0", "8"},
            {"fang_leader_bs3_1", "8"},
            {"fang_leader_bs3_2", "8"},
            {"fang_leader_lace_r", "8"},
            {"fang_leader_lace_l", "8"},
            {"fang_beater_sl0", "9"},
            {"fang_beater_sl1", "9"},
            {"fang_beater_sl2", "9"},
            {"fang_beater_sl3", "9"},
            {"fang_beater_sl4", "9"},
            {"fang_beater_sl5", "9"},
            {"fang_beater_sl6", "9"},
            {"fang_beater_cord1", "9"},
            {"fang_beater_cord2", "9"},
            {"fang_beater_tie_r", "9"},
            {"fang_beater_tie_l", "9"},
            {"fang_trapper_pf_m", "10"},
            {"fang_trapper_pf_t", "10"},
            {"fang_trapper_pf_cl", "10"},
            {"fang_trapper_pf_cr", "10"},
            {"fang_trapper_str_r", "10"},
            {"fang_trapper_str_l", "10"},
            {"fang_shooter_pf_m", "11"},
            {"fang_shooter_pf_t", "11"},
            {"fang_shooter_pf_cl", "11"},
            {"fang_shooter_pf_cr", "11"},
            {"fang_shooter_tt0", "11"},
            {"fang_shooter_tt1", "11"},
            {"fang_shooter_tt2", "11"},
            {"fang_shooter_tt3", "11"},
            {"fang_shooter_tt4", "11"},
            {"fang_shooter_tt5", "11"},
            {"fang_shooter_cord", "11"},
            {"fang_shooter_hole_r", "11"},
            {"fang_shooter_hole_l", "11"},
            {"vigil_boss_pf_m", "12"},
            {"vigil_boss_pf_t", "12"},
            {"vigil_boss_pf_cl", "12"},
            {"vigil_boss_pf_cr", "12"},
            {"vigil_boss_velcro", "12"},
            {"vigil_boss_pb_m", "12"},
            {"vigil_boss_pb_t", "12"},
            {"vigil_boss_pb_cl", "12"},
            {"vigil_boss_pb_cr", "12"},
            {"vigil_boss_drag", "12"},
            {"vigil_boss_hyd", "12"},
            {"vigil_boss_sh_pad_r", "12"},
            {"vigil_boss_sh_f_r", "12"},
            {"vigil_boss_bk_f_r", "12"},
            {"vigil_boss_sh_b_r", "12"},
            {"vigil_boss_sh_pad_l", "12"},
            {"vigil_boss_sh_f_l", "12"},
            {"vigil_boss_bk_f_l", "12"},
            {"vigil_boss_sh_b_l", "12"},
            {"vigil_boss_cb_r", "12"},
            {"vigil_boss_cb_l", "12"},
            {"vigil_boss_el_r", "12"},
            {"vigil_boss_el_l", "12"},
            {"vigil_boss_sbk_r", "12"},
            {"vigil_boss_sbk_l", "12"},
            {"vigil_boss_placard", "12"},
            {"vigil_boss_throat", "12"},
            {"vigil_boss_side_r", "12"},
            {"vigil_boss_side_l", "12"},
            {"vigil_boss_ex0", "12"},
            {"vigil_boss_exf0", "12"},
            {"vigil_boss_exr0", "12"},
            {"vigil_boss_ex1", "12"},
            {"vigil_boss_exf1", "12"},
            {"vigil_boss_exr1", "12"},
            {"vigil_boss_admin", "12"},
            {"vigil_follower_pf_m", "13"},
            {"vigil_follower_pf_t", "13"},
            {"vigil_follower_pf_cl", "13"},
            {"vigil_follower_pf_cr", "13"},
            {"vigil_follower_velcro", "13"},
            {"vigil_follower_pb_m", "13"},
            {"vigil_follower_pb_t", "13"},
            {"vigil_follower_pb_cl", "13"},
            {"vigil_follower_pb_cr", "13"},
            {"vigil_follower_drag", "13"},
            {"vigil_follower_hyd", "13"},
            {"vigil_follower_sh_pad_r", "13"},
            {"vigil_follower_sh_f_r", "13"},
            {"vigil_follower_bk_f_r", "13"},
            {"vigil_follower_sh_b_r", "13"},
            {"vigil_follower_sh_pad_l", "13"},
            {"vigil_follower_sh_f_l", "13"},
            {"vigil_follower_bk_f_l", "13"},
            {"vigil_follower_sh_b_l", "13"},
            {"vigil_follower_cb_r", "13"},
            {"vigil_follower_cb_l", "13"},
            {"vigil_follower_el_r", "13"},
            {"vigil_follower_el_l", "13"},
            {"vigil_follower_sbk_r", "13"},
            {"vigil_follower_sbk_l", "13"},
            {"vigil_follower_radio", "13"},
            {"vigil_follower_ant", "13"},
            {"vigil_follower_placard", "13"},
            {"vigil_follower_mp0", "13"},
            {"vigil_follower_mf0", "13"},
            {"vigil_follower_tab0", "13"},
            {"vigil_follower_mp1", "13"},
            {"vigil_follower_mf1", "13"},
            {"vigil_follower_tab1", "13"},
            {"vigil_follower_mp2", "13"},
            {"vigil_follower_mf2", "13"},
            {"vigil_follower_tab2", "13"},
            {"vigil_follower_admin", "13"}
    };
    private final ModelPart body;
    private final ModelPart[] parts;
    private final int[] armor;

    public GangArmorLayer(RenderLayerParent<PmcEntity, PmcRenderer.PmcModel> parent, EntityModelSet models) {
        super(parent);
        ModelPart root = models.bakeLayer(LAYER);
        this.body = root.getChild("body");
        this.parts = new ModelPart[INDEX.length];
        this.armor = new int[INDEX.length];
        for (int i = 0; i < INDEX.length; i++) { parts[i] = body.getChild(INDEX[i][0]); armor[i] = Integer.parseInt(INDEX[i][1]); }
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buf, int light, PmcEntity e, float ls, float la, float pt, float age, float hy, float hp) {
        if (e.isInvisible()) return;
        int a = GangArmor.of(e.role);
        if (a < 0) return;
        PmcRenderer.PmcModel m = this.getParentModel();
        if (!m.body.visible) return;
        for (int i = 0; i < parts.length; i++) parts[i].visible = armor[i] == a;
        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(TEX));
        pose.pushPose();
        m.body.translateAndRotate(pose);
        pose.scale(0.5F, 0.5F, 0.5F);                                            // 반 픽셀 모델 → 실제 크기
        body.render(pose, vc, light, LivingEntityRenderer.getOverlayCoords(e, 0.0F));
        pose.popPose();
    }
}
