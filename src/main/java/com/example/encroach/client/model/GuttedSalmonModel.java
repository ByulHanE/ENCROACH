package com.example.encroach.client.model;

import com.example.encroach.entity.infected.sea.GuttedSalmonEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * 아귀어 (gutted_salmon) 모델 — 사용자가 전달한 모델 파일(gutted_salmon.bbmodel / GuttedSalmonModel.java)의 큐브·뼈를 그대로 씀.
 * createBodyLayer() 는 전달받은 그대로 (텍스처 64x64). 아래 setupAnim 만 프롬프트대로 새로 작성:
 *  - 헤엄 물결: 이동 거리(limbSwing) 기준, 머리 ±3° → 몸 ±6° → 꼬리자루 → 꼬리지느러미 순서로 1.5틱씩 늦게. 위아래로 튀지 않음
 *  - 빠른 헤엄 1.3배 · 대기(30틱 느린 물결 0.4배, 40틱 오르내림, 배고픈 입질) · 방향 전환 때 꼬리가 늦게 따라옴
 *  - 가슴지느러미 반대 박자 ±15°, 촉수 실은 3~5틱 늦게 뒤로 나부낌(끝마디가 더 크게)
 *  - 마리마다 물결 박자를 0~6틱 어긋나게
 *  - 히트앤런(S자 예비 → 7틱 물기 → C자 급선회) · 소용돌이(몸을 안쪽으로 기울임) · 매달려 뜯기(뒤로 젖힘 → 매달려 좌우로 흔듦)
 *  - 무리 신호(몸을 떨며 턱을 쩍) · 피격 C자 · 사망(경련 → 배 뒤집힘 → 촉수 실 꿈틀대다 멈춤) · 물 밖(옆으로 누워 퍼덕, 뻐끔, 점점 바램)
 */
public class GuttedSalmonModel extends HierarchicalModel<GuttedSalmonEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "gutted_salmon"), "main");
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart fin_right;
    private final ModelPart fin_left;
    private final ModelPart tail;
    private final ModelPart tail_fin;
    private final ModelPart fin_ray_1;
    private final ModelPart fin_ray_2;
    private final ModelPart thread_1a;
    private final ModelPart thread_1b;
    private final ModelPart thread_2a;
    private final ModelPart thread_2b;
    private final ModelPart thread_3a;
    private final ModelPart thread_3b;

    public GuttedSalmonModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.fin_right = this.body.getChild("fin_right");
        this.fin_left = this.body.getChild("fin_left");
        this.tail = this.body.getChild("tail");
        this.tail_fin = this.tail.getChild("tail_fin");
        this.fin_ray_1 = this.tail_fin.getChild("fin_ray_1");
        this.fin_ray_2 = this.tail_fin.getChild("fin_ray_2");
        this.thread_1a = this.body.getChild("thread_1a");
        this.thread_1b = this.body.getChild("thread_1b");
        this.thread_2a = this.body.getChild("thread_2a");
        this.thread_2b = this.body.getChild("thread_2b");
        this.thread_3a = this.body.getChild("thread_3a");
        this.thread_3b = this.body.getChild("thread_3b");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2F, -3F, -6F, 4F, 4F, 5F, new CubeDeformation(0F))
                .texOffs(38, 9).addBox(-1F, -4F, -5F, 2F, 1F, 3F, new CubeDeformation(0F))
                .texOffs(0, 19).addBox(-2F, 1F, -5F, 4F, 2F, 1F, new CubeDeformation(0F))
                .texOffs(10, 19).addBox(-2F, 1F, -3F, 4F, 2F, 1F, new CubeDeformation(0F))
                .texOffs(18, 0).addBox(-1.5F, -2.5F, -1F, 3F, 3F, 5F, new CubeDeformation(0F))
                .texOffs(20, 19).addBox(-1.5F, 0F, 0F, 3F, 2F, 1F, new CubeDeformation(0F))
                .texOffs(28, 19).addBox(-1.5F, 0F, 2F, 3F, 2F, 1F, new CubeDeformation(0F))
                .texOffs(36, 19).addBox(-0.5F, -4.5F, 0F, 1F, 2F, 1F, new CubeDeformation(0F))
                .texOffs(40, 19).addBox(-0.5F, -4.5F, 1.8F, 1F, 2F, 1F, new CubeDeformation(0F))
                .texOffs(54, 19).addBox(-0.5F, -3.5F, 3.4F, 1F, 1F, 1F, new CubeDeformation(0F))
                .texOffs(44, 19).addBox(-2.6F, 1F, -4.5F, 1F, 1F, 2F, new CubeDeformation(0F))
                .texOffs(58, 19).addBox(1.6F, 1F, -2.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, 20F, 0F, 0F, 0F, 0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(34, 0).addBox(-2F, -3F, -4F, 4F, 4F, 4F, new CubeDeformation(0F))
                .texOffs(0, 22).addBox(-1F, 1F, -4.6F, 2F, 1F, 1F, new CubeDeformation(0F))
                .texOffs(6, 22).addBox(1.7F, -2F, -3F, 1F, 1F, 1F, new CubeDeformation(0F))
                .texOffs(50, 19).addBox(-2.7F, -1.4F, -0.8F, 1F, 2F, 1F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, 0F, -6F, 0F, 0F, 0F));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(12, 9).addBox(-2F, 0F, -4F, 4F, 1F, 4F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, 1F, 0F, 0.3142F, 0F, 0F));
        PartDefinition fin_right = body.addOrReplaceChild("fin_right", CubeListBuilder.create()
                .texOffs(48, 9).addBox(-1F, -0.5F, -1F, 1F, 1F, 3F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(-2F, 1F, -4.5F, 0F, 0F, -0.6109F));
        PartDefinition fin_left = body.addOrReplaceChild("fin_left", CubeListBuilder.create()
                .texOffs(56, 9).addBox(0F, -0.5F, -1F, 1F, 1F, 3F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(2F, 1F, -4.5F, 0F, 0F, 0.6109F));
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(0, 9).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, -1F, 4F, 0F, 0F, 0F));
        PartDefinition tail_fin = tail.addOrReplaceChild("tail_fin", CubeListBuilder.create()
                .texOffs(50, 0).addBox(-0.5F, -4F, 0F, 1F, 4F, 3F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, 0F, 4F, -0.3491F, 0F, 0F));
        PartDefinition fin_ray_1 = tail_fin.addOrReplaceChild("fin_ray_1", CubeListBuilder.create()
                .texOffs(0, 15).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, 0.4F, 0.4F, -0.9151F, 0F, 0F));
        PartDefinition fin_ray_2 = tail_fin.addOrReplaceChild("fin_ray_2", CubeListBuilder.create()
                .texOffs(8, 15).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, 0.4F, 1.6F, -0.7854F, 0F, 0F));
        PartDefinition thread_1a = body.addOrReplaceChild("thread_1a", CubeListBuilder.create()
                .texOffs(16, 15).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0.5F, 1F, -4F, -0.8268F, 0.0907F, 0F));
        PartDefinition thread_1b = body.addOrReplaceChild("thread_1b", CubeListBuilder.create()
                .texOffs(24, 15).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0.7F, 3.4F, -1.8F, -0.6525F, -0.1149F, 0F));
        PartDefinition thread_2a = body.addOrReplaceChild("thread_2a", CubeListBuilder.create()
                .texOffs(28, 9).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(-0.6F, 1F, -1.5F, -0.7838F, -0.0798F, 0F));
        PartDefinition thread_2b = body.addOrReplaceChild("thread_2b", CubeListBuilder.create()
                .texOffs(32, 15).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(-0.8F, 3.5F, 1F, -0.6525F, 0.1149F, 0F));
        PartDefinition thread_3a = body.addOrReplaceChild("thread_3a", CubeListBuilder.create()
                .texOffs(40, 15).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, 1F, 1.5F, -0.7613F, -0.0867F, 0F));
        PartDefinition thread_3b = body.addOrReplaceChild("thread_3b", CubeListBuilder.create()
                .texOffs(48, 15).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(-0.2F, 3.2F, 3.8F, -0.6147F, 0.0831F, 0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    private static final float D = Mth.DEG_TO_RAD;
    private float dim = 1.0F;

    private static float ease(float t, float... kv) {
        if (t <= kv[0]) return kv[1];
        for (int i = 2; i < kv.length; i += 2) {
            if (t <= kv[i]) {
                float a = kv[i - 2], b = kv[i], s = (t - a) / Math.max(1.0E-4F, b - a);
                s = s * s * (3 - 2 * s);
                return kv[i - 1] + (kv[i + 1] - kv[i - 1]) * s;
            }
        }
        return kv[kv.length - 1];
    }

    @Override
    public void setupAnim(GuttedSalmonEntity e, float limbSwing, float limbSwingAmount, float age, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        float pt = age - e.tickCount;
        float swim = e.getSwimAnim(pt), land = e.getLandAnim(pt), dth = e.getDeathAnim(pt);
        float orb = e.getOrbitAnim(pt), latch = e.getLatchAnim(pt), turn = e.getTurnAnim(pt);
        float bt = e.getFxT(GuttedSalmonEntity.FX_BITE, pt), lt = e.getFxT(GuttedSalmonEntity.FX_LATCH, pt);
        float sg = e.getFxT(GuttedSalmonEntity.FX_SIGNAL, pt), ct = e.getFxT(GuttedSalmonEntity.FX_TURN, pt);
        float hurt = e.hurtTime > 0 ? (e.hurtTime - pt) / 10.0F : 0.0F;
        float off = e.wavePhase();                                                  // 마리마다 0~6틱 어긋남 (12틱 주기 기준 라디안)
        float water = 1.0F - land;
        dim = 1.0F - 0.1F * e.getDryAnim(pt);                                      // 물 밖에서 말라 갈수록 바램 (−10%)

        // ---- 물결: 헤엄(이동 거리 기준 12틱 주기) + 대기(30틱 느린 물결 0.4배)
        float fast = Mth.clamp((limbSwingAmount - 0.75F) * 4.0F, 0.0F, 1.0F);
        float ph = limbSwing * 0.654F + off;
        float A = swim * (1.0F + 0.3F * fast) * water;
        float idle = (1.0F - swim) * water * (1.0F - dth);
        float iph = age * 0.2094F + off;
        float conv = ease(dth, 0.0F, 0.0F, 0.05F, 1.0F, 0.25F, 1.0F, 0.3F, 0.0F);       // 사망 0~10틱 경련 (물결 3배 빠르게)
        float[] w = new float[4];
        for (int k = 0; k < 4; k++)
            w[k] = A * Mth.sin(ph - k * 0.785F) + idle * 0.4F * Mth.sin(iph - k * 0.785F) + conv * 1.6F * Mth.sin(age * 2.4F - k * 0.9F);

        // ---- 공격 · 신호 · 피격 가중치
        float sCurl = ease(bt, 0, 0, 5, 1, 6, 1, 7, 0);                                // 히트앤런 예비 (S자 + 턱 쩍)
        float snap = ease(bt, 6, 0, 7, 1, 9, 1, 11, 0);                                // 7틱 물기 (턱이 닫힘)
        float cTurn = ct < 6.0F ? Mth.sin(ct / 6.0F * Mth.PI) : 0.0F;                  // C자로 접었다 폄 (급선회 6틱)
        float lw = ease(lt, 0, 0, 6, 1, 7, 1, 8, 0);                                   // 매달리기 예비 (턱 최대 + 뒤로 젖힘)
        float shake = latch * Mth.sin(age * 1.6F);
        float sig = ease(sg, 0, 0, 2, 1, 8, 1, 10, 0);                                 // 무리 신호 (몸을 떪)
        float cHurt = Mth.clamp(hurt, 0.0F, 1.0F) * ease(10.0F - hurt * 10.0F, 0, 0, 1, 1, 4, 1, 6, 0);

        // ---- 몸 (body): 물결 ±6° + 방향 전환 때 꼬리 쪽이 늦게 + 공격 자세
        body.yRot = 6 * D * w[1] - turn * 0.25F + sCurl * 0.35F + cTurn * 0.45F + shake * 0.45F + sig * 0.12F * Mth.sin(age * 3.0F) + cHurt * 0.3F;
        body.xRot = -lw * 0.35F;
        body.y += idle * Mth.sin(age * 0.157F + off) * 1.0F + A * 0.3F * Mth.sin(ph * 2.0F);   // 40틱 천천히 오르내림 · 헤엄은 ±0.5px 미만
        body.zRot = orb * 0.35F                                                          // 소용돌이: 안쪽으로 기울어 돎
                + Mth.PI * ease(dth, 0.25F, 0.0F, 0.625F, 1.0F)                          // 사망: 10~25틱 배를 위로 뒤집음
                + land * (1.0F - dth) * Mth.HALF_PI;                                     // 물 밖: 옆으로 누움
        if (land > 0.01F) {                                                             // 물 밖 퍼덕임: 몸 전체를 좌우로 빠르게
            float fl = land * (1.0F - dth);
            body.yRot += Mth.sin(age * 1.3F) * 0.45F * fl;
            w[2] += Mth.sin(age * 1.3F - 1.0F) * 3.0F * fl;
            w[3] += Mth.sin(age * 1.3F - 1.8F) * 3.0F * fl;
        }
        // ---- 머리 (거의 고정, 목표를 봄) · 아래턱 (기본 18° 벌림, 입질 · 물기 40° · 매달리기 최대)
        head.yRot = 3 * D * w[0] - body.yRot * 0.5F;
        head.xRot = -lw * 0.2F;
        float gape = idle * 0.15F * Math.max(0.0F, Mth.sin(age * 0.12F + off))        // 배고픈 입질
                + sCurl * 0.4F + lw * 0.6F + sig * 0.5F + land * 0.3F * Math.max(0.0F, Mth.sin(age * 0.5F)) + dth * 0.3F;
        jaw.xRot = (jaw.xRot + gape) * (1.0F - snap) * (1.0F - latch * 0.85F);
        // ---- 꼬리자루 · 꼬리지느러미 (물결이 끝으로 갈수록 크게)
        tail.yRot = 14 * D * w[2] - turn * 0.6F - sCurl * 0.6F + cTurn * 0.9F + latch * 0.7F * Mth.sin(age * 1.6F - 0.8F) + cHurt * 0.5F;
        tail_fin.yRot = 18 * D * w[3] - turn * 0.4F + sCurl * 0.5F + cTurn * 0.6F;
        // ---- 가슴지느러미: 몸 물결과 반대 박자 ±15° (물 밖에선 파닥)
        float fin = 15 * D * (A + idle * 0.5F) * Mth.sin(ph + Mth.PI) + land * 0.4F * Mth.sin(age * 1.1F);
        fin_right.zRot -= fin; fin_left.zRot += fin;
        fin_right.yRot = -sCurl * 0.3F; fin_left.yRot = sCurl * 0.3F;
        // ---- 빈 배 속 촉수 실 (a·b 세 쌍): 몸보다 3~5틱 늦게 뒤로 나부낌, b 가 더 크게. 빠르면 거의 수평으로 끌림
        ModelPart[] ta = {thread_1a, thread_2a, thread_3a}, tb = {thread_1b, thread_2b, thread_3b};
        float tw = 1.0F - ease(dth, 0.625F, 0.0F, 1.0F, 1.0F);                         // 사망 끝에 멈춤
        float twitch = ease(dth, 0.6F, 0.0F, 0.65F, 1.0F) * tw;
        for (int i = 0; i < 3; i++) {
            float lag = ph - 2.5F - i * 0.6F, lagI = iph - 2.5F - i * 0.6F;
            float flow = A * (0.3F + 0.35F * fast) + orb * 0.3F;
            float wav = A * Mth.sin(lag) + idle * 0.5F * Mth.sin(lagI) + cHurt * Mth.sin(age * 2.0F + i);
            ta[i].xRot += flow + 0.12F * wav + twitch * 0.35F * Mth.sin(age * 1.7F + i);
            ta[i].yRot += 0.15F * wav - body.yRot * 0.4F;
            tb[i].xRot += flow * 1.3F + 0.2F * Mth.sin(lag - 0.8F) * (A + idle * 0.5F) + twitch * 0.5F * Mth.sin(age * 1.9F + i);
            tb[i].yRot += 0.25F * Mth.sin(lag - 0.8F) * (A + idle * 0.6F) - body.yRot * 0.6F + shake * 0.3F;
        }
        fin_ray_1.xRot += 0.15F * Mth.sin(ph - 3.0F) * A; fin_ray_2.xRot += 0.18F * Mth.sin(ph - 3.4F) * A;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer vc, int light, int overlay, int color) {
        if (dim < 0.999F) {                                                            // 물 밖에서 말라 바램
            int a = color >>> 24, r = (int) (((color >> 16) & 255) * dim), g = (int) (((color >> 8) & 255) * dim), b = (int) ((color & 255) * dim);
            color = a << 24 | r << 16 | g << 8 | b;
        }
        super.renderToBuffer(pose, vc, light, overlay, color);
    }
}
