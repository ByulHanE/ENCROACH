package com.example.encroach.client.npc;

import com.example.encroach.EncroachMod;
import com.example.encroach.entity.npc.PmcAction;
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
 * 까마귀 우편 '까마귀 단말기' (12/11 모델 단계) — 정보상 5명(사용자 스킨 1~5)이 지니는 고유 장비. NPC 장비 · 아이템 아님 · 드롭 없음.
 * 상자 · UV · 다는 자리는 tools/mobdocs/gangs/crow_terminal.py 가 만듦 — 손으로 고치지 말고 스크립트를 고칠 것.
 * 4배 해상도: 상자는 4배 단위, 그릴 때 0.25배 (몸에선 3.25 × 5.5 × 1.25 px).
 * STYLE = 스킨 번호(1~5), HELD = 단말기를 손에 든 구간(그땐 다는 자리 대신 오른손), NOTE = 왼손 쪽지 구간.
 */
public class CrowTerminalLayer extends RenderLayer<PmcEntity, PmcRenderer.PmcModel> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(EncroachMod.id("crow_terminal"), "main");
    public static final ResourceLocation TEX = EncroachMod.id("textures/entity/gang/crow_post/terminal.png");
    /** 사람(스킨) 번호 1~5 = 변형 + 1, 까마귀가 아니면 0 */
    public static java.util.function.ToIntFunction<PmcEntity> STYLE = e -> e.crow() ? Math.floorMod(e.variant(), 5) + 1 : 0;
    /** 단말기를 손에 든 구간 (tools/mobdocs/gangs/gang_anim.py CROW_HELD) */
    public static java.util.function.Predicate<PmcEntity> HELD = e -> e.crow() && (in(e, PmcAction.GANG_CROW_CHECK, 3, 36) || in(e, PmcAction.GANG_CROW_WAIT, 38, 60));
    /** 왼손에 쪽지를 쥔 구간 (gang_anim.py CROW_NOTE) */
    public static java.util.function.Predicate<PmcEntity> NOTE = e -> e.crow() && (in(e, PmcAction.GANG_CROW_CHECK, 38, 60));
    private static boolean in(PmcEntity e, PmcAction a, int from, int to) {
        if (e.action() != a) return false;
        float t = e.actionTime(0.0F);
        int i = a.ordinal();
        if (PmcAnimTable.LOOP[i] && PmcAnimTable.LEN[i] > 0) t = t % PmcAnimTable.LEN[i];
        return t >= from && t <= to;
    }
    /** 사람별 다는 자리: 뼈(0 몸 · 1 오른 아래팔 · 2 왼 아래팔 — 팔꿈치 기준), 뼈 기준 위치 px, 줄(0 목걸이 · 1 클립 · 2 손목 · −1 없음) */
    private static final float[][] PLACE = {
            {0, 0.4F, 3.4F, -2.9F, 0},   // 1: 목걸이 줄 — 가슴
            {0, 2.0F, 2.4F, -2.9F, 1},   // 2: 재킷 왼가슴 주머니에 클립
            {0, -0.6F, 4.0F, -2.9F, 1},   // 3: 크로스백 끈에 클립
            {1, -1.0F, 3.8F, -2.9F, -1},   // 4: 오른손에 들고 다님
            {2, 1.0F, 6.8F, -0.2F, 2},   // 5: 왼손목 끈에 매달림
    };
    /** 손에 들 때 (오른 아래팔 기준, 화면이 아래팔 앞 = 팔을 들면 얼굴 쪽) */
    private static final float[] HOLD = {-1.0F, 7.0F, -2.9F};

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartDefinition t = r.addOrReplaceChild("terminal", CubeListBuilder.create(), PartPose.ZERO);
        r.addOrReplaceChild("note", CubeListBuilder.create().texOffs(0, 40).addBox(-4F, 0F, -10F, 8F, 1F, 10F), PartPose.ZERO);
        t.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6F, 2F, -2F, 12F, 18F, 4F), PartPose.ZERO);
        t.addOrReplaceChild("bump_top", CubeListBuilder.create().texOffs(0, 22).addBox(-6.5F, 0.5F, -2.5F, 13F, 3F, 5F), PartPose.ZERO);
        t.addOrReplaceChild("bump_bot", CubeListBuilder.create().texOffs(0, 30).addBox(-6.5F, 19F, -2.5F, 13F, 3F, 5F), PartPose.ZERO);
        t.addOrReplaceChild("antenna", CubeListBuilder.create().texOffs(36, 22).addBox(3F, -4.5F, -1F, 2F, 5F, 2F), PartPose.ZERO);
        t.addOrReplaceChild("ant_tip", CubeListBuilder.create().texOffs(44, 22).addBox(2.5F, -5.5F, -1.5F, 3F, 1F, 3F), PartPose.ZERO);
        t.addOrReplaceChild("ring", CubeListBuilder.create().texOffs(36, 30).addBox(-5F, -1F, -0.5F, 3F, 2F, 1F), PartPose.ZERO);
        t.addOrReplaceChild("side_btn", CubeListBuilder.create().texOffs(44, 30).addBox(6F, 6F, -1F, 1F, 3F, 2F), PartPose.ZERO);
        PartDefinition x_lanyard = r.addOrReplaceChild("x_lanyard", CubeListBuilder.create(), PartPose.ZERO);
        x_lanyard.addOrReplaceChild("cord_l0", CubeListBuilder.create().texOffs(56, 22).addBox(-4.0F, -3.0F, -0.5F, 1F, 2F, 1F), PartPose.ZERO);
        x_lanyard.addOrReplaceChild("cord_l1", CubeListBuilder.create().texOffs(56, 22).addBox(-5.4F, -5.0F, -0.5F, 1F, 2F, 1F), PartPose.ZERO);
        x_lanyard.addOrReplaceChild("cord_l2", CubeListBuilder.create().texOffs(56, 22).addBox(-6.800000000000001F, -7.0F, -0.5F, 1F, 2F, 1F), PartPose.ZERO);
        x_lanyard.addOrReplaceChild("cord_l3", CubeListBuilder.create().texOffs(56, 22).addBox(-8.200000000000001F, -9.0F, -0.5F, 1F, 2F, 1F), PartPose.ZERO);
        x_lanyard.addOrReplaceChild("cord_l4", CubeListBuilder.create().texOffs(56, 22).addBox(-9.600000000000001F, -11.0F, -0.5F, 1F, 2F, 1F), PartPose.ZERO);
        x_lanyard.addOrReplaceChild("cord_l5", CubeListBuilder.create().texOffs(56, 22).addBox(-11.000000000000002F, -13.0F, -0.5F, 1F, 2F, 1F), PartPose.ZERO);
        x_lanyard.addOrReplaceChild("cord_r0", CubeListBuilder.create().texOffs(56, 22).addBox(-4.0F, -3.0F, -0.5F, 1F, 2F, 1F), PartPose.ZERO);
        x_lanyard.addOrReplaceChild("cord_r1", CubeListBuilder.create().texOffs(56, 22).addBox(-1.6F, -5.0F, -0.5F, 1F, 2F, 1F), PartPose.ZERO);
        x_lanyard.addOrReplaceChild("cord_r2", CubeListBuilder.create().texOffs(56, 22).addBox(0.7999999999999998F, -7.0F, -0.5F, 1F, 2F, 1F), PartPose.ZERO);
        x_lanyard.addOrReplaceChild("cord_r3", CubeListBuilder.create().texOffs(56, 22).addBox(3.1999999999999997F, -9.0F, -0.5F, 1F, 2F, 1F), PartPose.ZERO);
        x_lanyard.addOrReplaceChild("cord_r4", CubeListBuilder.create().texOffs(56, 22).addBox(5.6F, -11.0F, -0.5F, 1F, 2F, 1F), PartPose.ZERO);
        x_lanyard.addOrReplaceChild("cord_r5", CubeListBuilder.create().texOffs(56, 22).addBox(8.0F, -13.0F, -0.5F, 1F, 2F, 1F), PartPose.ZERO);
        PartDefinition x_clip = r.addOrReplaceChild("x_clip", CubeListBuilder.create(), PartPose.ZERO);
        x_clip.addOrReplaceChild("clip", CubeListBuilder.create().texOffs(36, 30).addBox(-1F, 1F, 2F, 2F, 6F, 1F), PartPose.ZERO);
        PartDefinition x_wrist = r.addOrReplaceChild("x_wrist", CubeListBuilder.create(), PartPose.ZERO);
        x_wrist.addOrReplaceChild("strap0", CubeListBuilder.create().texOffs(52, 30).addBox(-4F, -3F, -0.5F, 1F, 2F, 1F), PartPose.ZERO);
        x_wrist.addOrReplaceChild("strap1", CubeListBuilder.create().texOffs(52, 30).addBox(-4F, -5F, -0.5F, 1F, 2F, 1F), PartPose.ZERO);
        x_wrist.addOrReplaceChild("strap2", CubeListBuilder.create().texOffs(52, 30).addBox(-4F, -7F, -0.5F, 1F, 2F, 1F), PartPose.ZERO);
        x_wrist.addOrReplaceChild("strap3", CubeListBuilder.create().texOffs(52, 30).addBox(-4F, -9F, -0.5F, 1F, 2F, 1F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    private final ModelPart terminal, note;
    private final ModelPart[] extra = new ModelPart[3];
    public CrowTerminalLayer(RenderLayerParent<PmcEntity, PmcRenderer.PmcModel> p, EntityModelSet set) {
        super(p);
        ModelPart root = set.bakeLayer(LAYER);
        terminal = root.getChild("terminal"); note = root.getChild("note");
        extra[0] = root.getChild("x_lanyard"); extra[1] = root.getChild("x_clip"); extra[2] = root.getChild("x_wrist");
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buf, int light, PmcEntity e, float ls, float la, float pt, float age, float hy, float hp) {
        if (e.isInvisible()) return;
        int s = STYLE.applyAsInt(e);
        if (s < 1 || s > PLACE.length) return;
        PmcRenderer.PmcModel m = this.getParentModel();
        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(TEX));
        int ov = LivingEntityRenderer.getOverlayCoords(e, 0.0F);
        boolean held = HELD.test(e);
        float[] p = held ? HOLD : PLACE[s - 1];
        int bone = held ? 1 : (int) p[0];
        int ex = held ? -1 : (int) p[4];
        float ox = held ? p[0] : p[1], oy = held ? p[1] : p[2], oz = held ? p[2] : p[3];
        ModelPart b = bone == 0 ? m.body : bone == 1 ? m.rightArm : m.leftArm;
        if (!b.visible) return;
        pose.pushPose();
        b.translateAndRotate(pose);
        if (bone == 1) m.rArmLo.translateAndRotate(pose); else if (bone == 2) m.lArmLo.translateAndRotate(pose);
        pose.translate(ox / 16.0F, oy / 16.0F, oz / 16.0F);
        if (held) pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(180.0F));   // 손에 들 땐 위(안테나)가 손끝 쪽 — 들고 내려다볼 때 바로 읽힘
        pose.scale(0.25F, 0.25F, 0.25F);
        terminal.render(pose, vc, light, ov);
        if (ex >= 0) extra[ex].render(pose, vc, light, ov);
        pose.popPose();
        if (NOTE.test(e) && m.leftArm.visible) {                                   // 왼손 쪽지
            pose.pushPose();
            m.leftArm.translateAndRotate(pose); m.lArmLo.translateAndRotate(pose);
            pose.translate(1.0F / 16.0F, 5.2F / 16.0F, -1.0F / 16.0F);
            pose.scale(0.25F, 0.25F, 0.25F);
            note.render(pose, vc, light, ov);
            pose.popPose();
        }
    }
}
