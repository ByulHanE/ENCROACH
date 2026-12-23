package com.example.encroach.client.npc;

import com.example.encroach.EncroachMod;
import com.example.encroach.entity.npc.PmcEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * 캐러밴 상인(상인 변형 2) 추가 모델 — 방독면 필터 통(머리, 벗으면 목에 내려 검) · 타이어 고무 어깨받이(오른팔) · 철근 틀 배낭(가슴) · 덜그럭 깡통(흔들림 마디).
 * 상자 목록 · UV 는 tools/mobdocs/caravan_merchant/pack_model.py 가 만듦(3면도 v2 를 그대로 옮김) — 손으로 고치지 말고 스크립트를 고칠 것.
 * 각 부분은 사람 NPC 관절(HumanRig 뼈대가 맞춘 head · rightArm · body 부위 자세)을 따름.
 */
public class CaravanPackLayer extends RenderLayer<PmcEntity, PmcRenderer.PmcModel> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(EncroachMod.id("caravan_pack"), "main");
    public static final ResourceLocation TEX = EncroachMod.id("textures/entity/state/caravan_pack.png");
    /** 상인 변형 번호 (textures/entity/state/trader_2.png) */
    public static final int VARIANT = 2;

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartDefinition hd = r.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(10, 32).addBox(-3F, -3.2F, -5.2F, 6, 3, 1, new CubeDeformation(0.1F)) /* mask_body */
                .texOffs(38, 32).addBox(-1F, -2.6F, -5.9F, 2, 2, 1) /* mask_snout */
                .texOffs(44, 32).addBox(-3.8F, -2.4F, -5.6F, 2, 2, 1) /* mask_port_r */
                .texOffs(50, 32).addBox(2.2F, -2.4F, -5.6F, 2, 2, 1) /* mask_port_l */, PartPose.ZERO);
        hd.addOrReplaceChild("mfr", CubeListBuilder.create()
                .texOffs(30, 26).addBox(-1.5F, -1.5F, -1.6F, 3, 3, 2) /* filter_r */, PartPose.offsetAndRotation(-3.6F, -1.3F, -4.5F, 0.2618F, 0.733F, 0F));
        hd.addOrReplaceChild("mfl", CubeListBuilder.create()
                .texOffs(40, 26).addBox(-1.5F, -1.5F, -1.6F, 3, 3, 2) /* filter_l */, PartPose.offsetAndRotation(3.6F, -1.3F, -4.5F, 0.2618F, -0.733F, 0F));
        r.addOrReplaceChild("arm", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-3.5F, -2.6F, -2.5F, 5, 3, 5, new CubeDeformation(0.15F)) /* pauldron */, PartPose.ZERO);
        PartDefinition b = r.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(8, 0).addBox(-4.5F, 0.5F, 2F, 9, 10, 4) /* pack */
                .texOffs(20, 18).addBox(-4F, 1.2F, 6F, 8, 6, 1) /* sign */
                .texOffs(0, 26).addBox(-6F, -2.5F, 2.5F, 12, 3, 3) /* tarp */
                .texOffs(0, 0).addBox(-4.5F, -6F, 7F, 1, 17, 1) /* rebar_r */
                .texOffs(4, 0).addBox(3.5F, -6F, 7F, 1, 17, 1) /* rebar_l */
                .texOffs(20, 37).addBox(-3.5F, -6F, 7F, 7, 1, 1) /* rebar_top */
                .texOffs(42, 0).addBox(4.5F, 4F, 2.5F, 3, 6, 3) /* jerry */
                .texOffs(36, 37).addBox(5.5F, 3F, 3.5F, 1, 1, 1) /* jerry_cap */
                .texOffs(38, 18).addBox(-7.5F, 1.5F, 3F, 3, 4, 3) /* wire */
                .texOffs(34, 0).addBox(-5.5F, -3F, 6F, 1, 13, 1, new CubeDeformation(-0.1F)) /* crowbar */
                .texOffs(40, 37).addBox(-6.5F, -3F, 6F, 1, 1, 1, new CubeDeformation(-0.1F)) /* crowbar_tip */
                .texOffs(38, 0).addBox(5.25F, -8F, 6.5F, 1, 9, 1, new CubeDeformation(-0.05F)) /* gun_barrel */
                .texOffs(44, 37).addBox(5.25F, -3F, 6.5F, 1, 1, 1, new CubeDeformation(0.12F)) /* gun_tape */
                .texOffs(54, 0).addBox(5.25F, 1F, 6.5F, 1, 8, 1, new CubeDeformation(0.22F)) /* gun_stock */, PartPose.ZERO);
        b.addOrReplaceChild("dangle", CubeListBuilder.create()
                .texOffs(12, 37).addBox(-2.75F, 0F, -0.5F, 1, 2, 1, new CubeDeformation(0.25F)) /* can1 */
                .texOffs(48, 37).addBox(-0.25F, 0F, -0.5F, 1, 1, 1, new CubeDeformation(0.25F)) /* can2 */
                .texOffs(16, 37).addBox(2.25F, 0F, -0.5F, 1, 2, 1, new CubeDeformation(0.25F)) /* can3 */, PartPose.offset(0, 10.5F, 4.5F));
        PartDefinition nk = r.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(24, 32).addBox(-3F, 0.4F, -2.9F, 6, 3, 1, new CubeDeformation(0.1F)) /* neck_body */
                .texOffs(56, 32).addBox(-1F, 1F, -3.6F, 2, 2, 1) /* neck_snout */
                .texOffs(0, 37).addBox(-3.8F, 1.2F, -3.3F, 2, 2, 1) /* neck_port_r */
                .texOffs(6, 37).addBox(2.2F, 1.2F, -3.3F, 2, 2, 1) /* neck_port_l */, PartPose.ZERO);
        nk.addOrReplaceChild("nfr", CubeListBuilder.create()
                .texOffs(50, 26).addBox(-1.5F, -1.5F, -1.6F, 3, 3, 2) /* neck_filter_r */, PartPose.offsetAndRotation(-3.2F, 1.9F, -2.6F, 0.6981F, 0.6109F, 0F));
        nk.addOrReplaceChild("nfl", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-1.5F, -1.5F, -1.6F, 3, 3, 2) /* neck_filter_l */, PartPose.offsetAndRotation(3.2F, 1.9F, -2.6F, 0.6981F, -0.6109F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    private final ModelPart head, arm, body, dangle, neck;
    public CaravanPackLayer(RenderLayerParent<PmcEntity, PmcRenderer.PmcModel> p, EntityModelSet set) {
        super(p);
        ModelPart root = set.bakeLayer(LAYER);
        head = root.getChild("head"); arm = root.getChild("arm"); body = root.getChild("body"); dangle = body.getChild("dangle"); neck = root.getChild("neck");
    }

    public static boolean wears(PmcEntity e) {
        return e.role == PmcEntity.Role.TRADER && Math.floorMod(e.variant(), e.role.variants) == VARIANT;
    }
    /** 방독면을 벗은 스킨 (12/11) — PmcRenderer.getTextureLocation 이 씀 */
    public static final ResourceLocation SKIN_NOMASK = EncroachMod.id("textures/entity/state/trader_2_unmasked.png");

    @Override
    public void render(PoseStack pose, MultiBufferSource buf, int light, PmcEntity e, float ls, float la, float pt, float age, float hy, float hp) {
        if (!wears(e) || e.isInvisible()) return;
        PmcRenderer.PmcModel m = this.getParentModel();
        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(TEX));
        int ov = LivingEntityRenderer.getOverlayCoords(e, 0.0F);
        // 깡통: 걸음에 맞춰 앞뒤로 덜그럭 (±10°) + 서 있을 때 살짝 흔들림
        dangle.xRot = Mth.cos(ls * 0.6662F * 2.0F) * 0.17F * Math.min(1.0F, la) + Mth.sin(age * 0.08F) * 0.03F;
        dangle.zRot = Mth.sin(ls * 0.6662F) * 0.12F * Math.min(1.0F, la);
        boolean mask = e.masked();                                     // 방독면: 쓰면 머리에 필터 통, 벗으면 목에 내려 검 (12/11)
        if (mask && m.head.visible) { pose.pushPose(); m.head.translateAndRotate(pose); head.render(pose, vc, light, ov); pose.popPose(); }
        if (!mask && m.body.visible) { pose.pushPose(); m.body.translateAndRotate(pose); neck.render(pose, vc, light, ov); pose.popPose(); }
        if (m.rightArm.visible) { pose.pushPose(); m.rightArm.translateAndRotate(pose); arm.render(pose, vc, light, ov); pose.popPose(); }
        float[] st = CaravanAnim.onBody(e, pt);                         // null = 배낭을 땅에 내려놓음 (PmcRenderer.render 가 땅에 그림)
        if (m.body.visible && st != null) {
            float[] ch = m.cached;
            float lean = ch == null ? 0F : (ch[3] + ch[27]) * st[2];        // 앞으로 돌린 동안 허리+가슴 숙임을 되돌려 똑바로
            pose.pushPose(); m.body.translateAndRotate(pose); CaravanAnim.apply(pose, st[0], st[1], lean); body.render(pose, vc, light, ov); pose.popPose();
        }
    }

    /** 땅에 내려놓은 배낭 — 엔티티 렌더 원점(보간 위치) 기준. 놓은 자리 · 방향은 엔티티가 기억(PACK_POS · PACK_YAW) */
    public void renderGround(PmcEntity e, float pt, PoseStack pose, MultiBufferSource buf, int light) {
        if (!wears(e) || e.isInvisible() || CaravanAnim.onBody(e, pt) != null) return;
        org.joml.Vector3f p = e.packPos();
        double ex = Mth.lerp(pt, e.xo, e.getX()), ey = Mth.lerp(pt, e.yo, e.getY()), ez = Mth.lerp(pt, e.zo, e.getZ());
        float yaw = e.packYaw();
        if (!e.packedDown()) { p = new org.joml.Vector3f((float) ex, (float) ey, (float) ez); yaw = Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot); }   // 동기화 전 한두 틱
        pose.pushPose();
        pose.translate(p.x - ex, p.y - ey, p.z - ez);
        pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180.0F - yaw));
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.translate(0.0F, -1.501F, 0.0F);
        CaravanAnim.ground(pose);
        body.render(pose, buf.getBuffer(RenderType.entityCutoutNoCull(TEX)), light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
