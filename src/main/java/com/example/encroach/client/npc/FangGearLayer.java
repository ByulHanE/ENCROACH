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
 * 갱단 '굶주린 송곳니' 덧붙는 모델 (12/12 모델 단계) — 짐승 가죽 망토(등판 · 어깨 털 · 털 깃, 사슴 · 멧돼지 · 염소) · 풀잎 위장 덮개 ·
 * 천 마스크 매듭 · 깡통 방독면 · 털모자 방울 · 뼈 장식(목 · 허리) · 우두머리 송곳니 목걸이 · 뿔나팔 · 몰이 깡통 · 덫 사슬 · 끈 다발.
 * 상자 목록 · UV · 비트 표는 tools/mobdocs/gangs/fang_model.py 가 만듦(3면도를 그대로 옮김) — 손으로 고치지 말고 스크립트를 고칠 것.
 * 그릴 상자는 엔티티 gangGear 비트 (스폰 때 FangLook.gear(스킨) 로 정함 — 사람마다 3면도 그대로).
 */
public class FangGearLayer extends RenderLayer<PmcEntity, PmcRenderer.PmcModel> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(EncroachMod.id("fang_gear"), "main");
    public static final ResourceLocation TEX = EncroachMod.id("textures/entity/gang/hungry_fang/gear.png");
    public static ResourceLocation skin(String role, int n) { return EncroachMod.id("textures/entity/gang/hungry_fang/" + role + "_" + n + ".png"); }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartDefinition head = r.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild("cloth_tail1_15", CubeListBuilder.create().texOffs(122, 34).addBox(-1.05F, -3.1F, 3.95F, 1, 3, 1), PartPose.ZERO);   // cloth_khaki
        head.addOrReplaceChild("cloth_tail2_16", CubeListBuilder.create().texOffs(30, 42).addBox(0.15F, -2.9F, 3.95F, 1, 2, 1), PartPose.ZERO);   // cloth_khaki
        head.addOrReplaceChild("can_27", CubeListBuilder.create().texOffs(38, 34).addBox(-1.5F, -2.9F, -6.5F, 3, 3, 2), PartPose.ZERO);   // canmask
        head.addOrReplaceChild("can_rim_28", CubeListBuilder.create().texOffs(108, 34).addBox(-2F, -2.9F, -4.9F, 4, 3, 1), PartPose.ZERO);   // canmask
        head.addOrReplaceChild("can_tape_29", CubeListBuilder.create().texOffs(54, 42).addBox(-1.5F, -1.9F, -6.15F, 3, 1, 2), PartPose.ZERO);   // canmask
        head.addOrReplaceChild("cap_bobble_30", CubeListBuilder.create().texOffs(8, 42).addBox(-1F, -9.5F, -1F, 2, 1, 2), PartPose.ZERO);   // cap_5a4a38
        head.addOrReplaceChild("cloth_tail1_37", CubeListBuilder.create().texOffs(0, 42).addBox(-1.05F, -3.1F, 3.95F, 1, 3, 1), PartPose.ZERO);   // cloth_char
        head.addOrReplaceChild("cloth_tail2_38", CubeListBuilder.create().texOffs(34, 42).addBox(0.15F, -2.9F, 3.95F, 1, 2, 1), PartPose.ZERO);   // cloth_char
        head.addOrReplaceChild("ghillie_head_40", CubeListBuilder.create().texOffs(88, 0).addBox(-4.5F, -9.3F, -3.8F, 9, 1, 8), PartPose.ZERO);   // ghillie
        head.addOrReplaceChild("cloth_tail1_45", CubeListBuilder.create().texOffs(4, 42).addBox(-1.05F, -3.1F, 3.95F, 1, 3, 1), PartPose.ZERO);   // cloth_mud
        head.addOrReplaceChild("cloth_tail2_46", CubeListBuilder.create().texOffs(38, 42).addBox(0.15F, -2.9F, 3.95F, 1, 2, 1), PartPose.ZERO);   // cloth_mud
        head.addOrReplaceChild("cap_bobble_47", CubeListBuilder.create().texOffs(16, 42).addBox(-1F, -9.5F, -1F, 2, 1, 2), PartPose.ZERO);   // cap_3e4234
        PartDefinition body = r.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        body.addOrReplaceChild("cape_back_0", CubeListBuilder.create().texOffs(0, 0).addBox(-5F, -0.5F, 2.3F, 10, 17, 1), PartPose.ZERO);   // cape_boar_long
        body.addOrReplaceChild("cape_collar_3", CubeListBuilder.create().texOffs(0, 26).addBox(-4.5F, -1.5F, -2.7F, 9, 2, 6), PartPose.ZERO);   // cape_boar_long
        body.addOrReplaceChild("bone_b0_4", CubeListBuilder.create().texOffs(118, 34).addBox(-3.7F, 10.5F, -2.98F, 1, 3, 1), PartPose.ZERO);   // bone_b0
        body.addOrReplaceChild("bone_b1_5", CubeListBuilder.create().texOffs(64, 34).addBox(-1.3F, 10.5F, -2.98F, 1, 4, 1), PartPose.ZERO);   // bone_b1
        body.addOrReplaceChild("fang0_6", CubeListBuilder.create().texOffs(64, 42).addBox(-2.45F, 2.5F, -3.02F, 1, 2, 1), PartPose.ZERO);   // fangs
        body.addOrReplaceChild("fang1_7", CubeListBuilder.create().texOffs(92, 42).addBox(-1.45F, 3.3F, -3.02F, 1, 1, 1), PartPose.ZERO);   // fangs
        body.addOrReplaceChild("fang2_8", CubeListBuilder.create().texOffs(76, 42).addBox(-0.45F, 3.4F, -3.02F, 1, 2, 1), PartPose.ZERO);   // fangs
        body.addOrReplaceChild("fang3_9", CubeListBuilder.create().texOffs(96, 42).addBox(0.55F, 3.3F, -3.02F, 1, 1, 1), PartPose.ZERO);   // fangs
        body.addOrReplaceChild("fang4_10", CubeListBuilder.create().texOffs(68, 42).addBox(1.55F, 2.5F, -3.02F, 1, 2, 1), PartPose.ZERO);   // fangs
        body.addOrReplaceChild("horn_0_11", CubeListBuilder.create().texOffs(68, 34).addBox(1.6F, 8.8F, -4.1F, 2, 2, 2), PartPose.ZERO);   // horn
        body.addOrReplaceChild("horn_1_12", CubeListBuilder.create().texOffs(24, 42).addBox(0.2F, 7.3F, -3.4F, 2, 2, 1), PartPose.ZERO);   // horn
        body.addOrReplaceChild("horn_2_13", CubeListBuilder.create().texOffs(48, 42).addBox(-1.2F, 6.6F, -3.3F, 2, 1, 1), PartPose.ZERO);   // horn
        body.addOrReplaceChild("horn_3_14", CubeListBuilder.create().texOffs(72, 42).addBox(-1.8F, 5.7F, -3.25F, 1, 1, 1), PartPose.ZERO);   // horn
        body.addOrReplaceChild("cape_back_17", CubeListBuilder.create().texOffs(22, 0).addBox(-5F, -0.75F, 2.3F, 10, 14, 1), PartPose.ZERO);   // cape_deer
        body.addOrReplaceChild("cape_collar_20", CubeListBuilder.create().texOffs(30, 26).addBox(-4.5F, -1.5F, -2.7F, 9, 2, 6), PartPose.ZERO);   // cape_deer
        body.addOrReplaceChild("bone_n0_21", CubeListBuilder.create().texOffs(80, 42).addBox(-1.8F, 2F, -2.98F, 1, 2, 1), PartPose.ZERO);   // bone_n0
        body.addOrReplaceChild("bone_n1_22", CubeListBuilder.create().texOffs(88, 42).addBox(-0.5F, 2.6F, -2.98F, 1, 2, 1), PartPose.ZERO);   // bone_n1
        body.addOrReplaceChild("can_b0_23", CubeListBuilder.create().texOffs(84, 34).addBox(-4.85F, 11.2F, -2.4F, 2, 2, 2), PartPose.ZERO);   // can0
        body.addOrReplaceChild("can_cord0_24", CubeListBuilder.create().texOffs(100, 42).addBox(-4.55F, 9.8F, -1.9F, 1, 1, 1), PartPose.ZERO);   // can0
        body.addOrReplaceChild("can_b1_25", CubeListBuilder.create().texOffs(92, 34).addBox(3.85F, 11.2F, -2.4F, 2, 2, 2), PartPose.ZERO);   // can1
        body.addOrReplaceChild("can_cord1_26", CubeListBuilder.create().texOffs(104, 42).addBox(4.15F, 9.8F, -1.9F, 1, 1, 1), PartPose.ZERO);   // can1
        body.addOrReplaceChild("cape_back_31", CubeListBuilder.create().texOffs(44, 0).addBox(-5F, -0.75F, 2.3F, 10, 14, 1), PartPose.ZERO);   // cape_goat
        body.addOrReplaceChild("cape_collar_34", CubeListBuilder.create().texOffs(60, 26).addBox(-4.5F, -1.5F, -2.7F, 9, 2, 6), PartPose.ZERO);   // cape_goat
        body.addOrReplaceChild("can_b2_35", CubeListBuilder.create().texOffs(100, 34).addBox(-4.85F, 11.2F, -0.4F, 2, 2, 2), PartPose.ZERO);   // can2
        body.addOrReplaceChild("can_cord2_36", CubeListBuilder.create().texOffs(108, 42).addBox(-4.55F, 9.8F, 0.1F, 1, 1, 1), PartPose.ZERO);   // can2
        body.addOrReplaceChild("ghillie_back_39", CubeListBuilder.create().texOffs(66, 0).addBox(-5F, -1F, 2.45F, 10, 12, 1), PartPose.ZERO);   // ghillie
        body.addOrReplaceChild("chain_coil_43", CubeListBuilder.create().texOffs(20, 34).addBox(4F, 9.6F, -1.5F, 1, 3, 3), PartPose.ZERO);   // trapgear
        body.addOrReplaceChild("cord_bundle_44", CubeListBuilder.create().texOffs(48, 34).addBox(-5F, 9.4F, -1F, 1, 3, 2), PartPose.ZERO);   // trapgear
        body.addOrReplaceChild("bone_n2_48", CubeListBuilder.create().texOffs(84, 42).addBox(0.8F, 2F, -2.98F, 1, 2, 1), PartPose.ZERO);   // bone_n2
        PartDefinition rarm = r.addOrReplaceChild("rarm", CubeListBuilder.create(), PartPose.ZERO);
        rarm.addOrReplaceChild("cape_sh_r_1", CubeListBuilder.create().texOffs(0, 18).addBox(-3.6F, -3.4F, -2.5F, 5, 3, 5), PartPose.ZERO);   // cape_boar_long
        rarm.addOrReplaceChild("cape_sh_r_18", CubeListBuilder.create().texOffs(40, 18).addBox(-3.6F, -3.4F, -2.5F, 5, 3, 5), PartPose.ZERO);   // cape_deer
        rarm.addOrReplaceChild("cape_sh_r_32", CubeListBuilder.create().texOffs(80, 18).addBox(-3.6F, -3.4F, -2.5F, 5, 3, 5), PartPose.ZERO);   // cape_goat
        rarm.addOrReplaceChild("ghillie_sh_r_41", CubeListBuilder.create().texOffs(90, 26).addBox(-3.6F, -3.4F, -2.5F, 5, 3, 5), PartPose.ZERO);   // ghillie
        PartDefinition larm = r.addOrReplaceChild("larm", CubeListBuilder.create(), PartPose.ZERO);
        larm.addOrReplaceChild("cape_sh_l_2", CubeListBuilder.create().texOffs(20, 18).addBox(-1.4F, -3.4F, -2.5F, 5, 3, 5), PartPose.ZERO);   // cape_boar_long
        larm.addOrReplaceChild("cape_sh_l_19", CubeListBuilder.create().texOffs(60, 18).addBox(-1.4F, -3.4F, -2.5F, 5, 3, 5), PartPose.ZERO);   // cape_deer
        larm.addOrReplaceChild("cape_sh_l_33", CubeListBuilder.create().texOffs(100, 18).addBox(-1.4F, -3.4F, -2.5F, 5, 3, 5), PartPose.ZERO);   // cape_goat
        larm.addOrReplaceChild("ghillie_sh_l_42", CubeListBuilder.create().texOffs(0, 34).addBox(-1.4F, -3.4F, -2.5F, 5, 3, 5), PartPose.ZERO);   // ghillie
        PartDefinition lhand = r.addOrReplaceChild("lhand", CubeListBuilder.create(), PartPose.ZERO);
        lhand.addOrReplaceChild("horn_h0", CubeListBuilder.create().texOffs(42, 42).addBox(0.4F, 5.1F, -1.1F, 1, 1, 2), PartPose.ZERO);   // horn_held
        lhand.addOrReplaceChild("horn_h1", CubeListBuilder.create().texOffs(76, 34).addBox(0.4F, 4.8F, -3.75F, 1, 1, 3), PartPose.ZERO);   // horn_held
        lhand.addOrReplaceChild("horn_h2", CubeListBuilder.create().texOffs(54, 34).addBox(-0.1F, 3.8F, -6.35F, 2, 2, 3), PartPose.ZERO);   // horn_held
        lhand.addOrReplaceChild("horn_h3", CubeListBuilder.create().texOffs(28, 34).addBox(-0.1F, 2.7F, -8.95F, 2, 3, 3), PartPose.ZERO);   // horn_held
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static final String[][] GROUP = {
            {"head", "cloth_tail1_15", "32"},
            {"head", "cloth_tail2_16", "32"},
            {"head", "can_27", "2048"},
            {"head", "can_rim_28", "2048"},
            {"head", "can_tape_29", "2048"},
            {"head", "cap_bobble_30", "4096"},
            {"head", "cloth_tail1_37", "32768"},
            {"head", "cloth_tail2_38", "32768"},
            {"head", "ghillie_head_40", "65536"},
            {"head", "cloth_tail1_45", "262144"},
            {"head", "cloth_tail2_46", "262144"},
            {"head", "cap_bobble_47", "524288"},
            {"body", "cape_back_0", "1"},
            {"body", "cape_collar_3", "1"},
            {"body", "bone_b0_4", "2"},
            {"body", "bone_b1_5", "4"},
            {"body", "fang0_6", "8"},
            {"body", "fang1_7", "8"},
            {"body", "fang2_8", "8"},
            {"body", "fang3_9", "8"},
            {"body", "fang4_10", "8"},
            {"body", "horn_0_11", "16"},
            {"body", "horn_1_12", "16"},
            {"body", "horn_2_13", "16"},
            {"body", "horn_3_14", "16"},
            {"body", "cape_back_17", "64"},
            {"body", "cape_collar_20", "64"},
            {"body", "bone_n0_21", "128"},
            {"body", "bone_n1_22", "256"},
            {"body", "can_b0_23", "512"},
            {"body", "can_cord0_24", "512"},
            {"body", "can_b1_25", "1024"},
            {"body", "can_cord1_26", "1024"},
            {"body", "cape_back_31", "8192"},
            {"body", "cape_collar_34", "8192"},
            {"body", "can_b2_35", "16384"},
            {"body", "can_cord2_36", "16384"},
            {"body", "ghillie_back_39", "65536"},
            {"body", "chain_coil_43", "131072"},
            {"body", "cord_bundle_44", "131072"},
            {"body", "bone_n2_48", "1048576"},
            {"rarm", "cape_sh_r_1", "1"},
            {"rarm", "cape_sh_r_18", "64"},
            {"rarm", "cape_sh_r_32", "8192"},
            {"rarm", "ghillie_sh_r_41", "65536"},
            {"larm", "cape_sh_l_2", "1"},
            {"larm", "cape_sh_l_19", "64"},
            {"larm", "cape_sh_l_33", "8192"},
            {"larm", "ghillie_sh_l_42", "65536"},
            {"lhand", "horn_h0", "2097152"},
            {"lhand", "horn_h1", "2097152"},
            {"lhand", "horn_h2", "2097152"},
            {"lhand", "horn_h3", "2097152"}};
    private final ModelPart head, body, rarm, larm, lhand;
    static final int HORN_BIT = 16, HELD_BIT = 2097152;
    /** 우두머리가 뿔나팔을 왼손에 든 구간 (tools/mobdocs/gangs/gang_anim.py FANG_HORN_HELD) — 그동안 배 앞 뿔은 숨김 */
    static boolean hornHeld(PmcEntity e) {
        if (e.action() != com.example.encroach.entity.npc.PmcAction.GANG_FANG_HORN) return false;
        float t = e.actionTime(0.0F);
        return t >= 6 && t <= 50;
    }
    private final ModelPart[] parts = new ModelPart[GROUP.length];
    private final int[] bits = new int[GROUP.length];
    public FangGearLayer(RenderLayerParent<PmcEntity, PmcRenderer.PmcModel> p, EntityModelSet set) {
        super(p);
        ModelPart root = set.bakeLayer(LAYER);
        head = root.getChild("head"); body = root.getChild("body"); rarm = root.getChild("rarm"); larm = root.getChild("larm"); lhand = root.getChild("lhand");
        for (int i = 0; i < GROUP.length; i++) { parts[i] = root.getChild(GROUP[i][0]).getChild(GROUP[i][1]); bits[i] = Integer.parseInt(GROUP[i][2]); }
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buf, int light, PmcEntity e, float ls, float la, float pt, float age, float hy, float hp) {
        if (e.isInvisible() || !e.fang()) return;
        int g = e.gangGear();
        if (g == 0) return;
        boolean held = (g & HORN_BIT) != 0 && hornHeld(e);
        for (int i = 0; i < parts.length; i++) parts[i].visible = bits[i] == HELD_BIT ? held : (g & bits[i]) != 0 && !(held && bits[i] == HORN_BIT);
        PmcRenderer.PmcModel m = this.getParentModel();
        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(TEX));
        int ov = LivingEntityRenderer.getOverlayCoords(e, 0.0F);
        draw(pose, vc, light, ov, head, m.head);
        draw(pose, vc, light, ov, body, m.body);
        draw(pose, vc, light, ov, rarm, m.rightArm);
        draw(pose, vc, light, ov, larm, m.leftArm);
        if (held && m.leftArm.visible) {                                        // 왼손에 든 뿔나팔: 어깨 → 아래팔 순으로
            pose.pushPose();
            m.leftArm.translateAndRotate(pose); m.lArmLo.translateAndRotate(pose);
            lhand.render(pose, vc, light, ov);
            pose.popPose();
        }
    }
    private static void draw(PoseStack pose, VertexConsumer vc, int light, int ov, ModelPart mine, ModelPart bone) {
        if (!bone.visible) return;
        pose.pushPose();
        bone.translateAndRotate(pose);
        mine.render(pose, vc, light, ov);
        pose.popPose();
    }
}
