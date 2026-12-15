// 잠식(Encroach) 감염 소(가칭) 모델 — 5개 모드 참고 · 바이러스 감염(자기 몸 조직 변이)
// 몬스터 담당 Claude 작성 · NeoForge 1.21.1 (Mojang 이름) · 바닐라 LayerDefinition 형식
// 이름 · 등록 ID · 패키지는 아직 정해지지 않음 → 아래 TODO 칸만 바꾸면 됨
// 박스 55개 · 파트 26개 · 텍스처 128x64
package com.example.encroach.client.model;
import com.example.encroach.entity.infected.land.InfectedCowAnimated;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class InfectedCowModel<T extends Entity> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "infected_cow"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart pop_x0;
    private final ModelPart pop_x1;
    private final ModelPart pop_x2;
    private final ModelPart pop_y0;
    private final ModelPart pop_y1;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart leg_fr;
    private final ModelPart shin_fr;
    private final ModelPart leg_fl;
    private final ModelPart shin_fl;
    private final ModelPart leg_br;
    private final ModelPart shin_br;
    private final ModelPart leg_bl;
    private final ModelPart shin_bl;

    public InfectedCowModel(ModelPart root) {
        this.root = root.getChild("root");
        this.body = this.root.getChild("body");
        this.pop_x0 = this.root.getChild("body").getChild("pop_x0");
        this.pop_x1 = this.root.getChild("body").getChild("pop_x1");
        this.pop_x2 = this.root.getChild("body").getChild("pop_x2");
        this.pop_y0 = this.root.getChild("body").getChild("pop_y0");
        this.pop_y1 = this.root.getChild("body").getChild("pop_y1");
        this.head = this.root.getChild("body").getChild("head");
        this.jaw = this.root.getChild("body").getChild("head").getChild("jaw");
        this.leg_fr = this.root.getChild("leg_fr");
        this.shin_fr = this.root.getChild("leg_fr").getChild("shin_fr");
        this.leg_fl = this.root.getChild("leg_fl");
        this.shin_fl = this.root.getChild("leg_fl").getChild("shin_fl");
        this.leg_br = this.root.getChild("leg_br");
        this.shin_br = this.root.getChild("leg_br").getChild("shin_br");
        this.leg_bl = this.root.getChild("leg_bl");
        this.shin_bl = this.root.getChild("leg_bl").getChild("shin_bl");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(38, 0).addBox(-4.5F, -4.5F, -2.5F, 9.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(92, 0).addBox(-6.0F, -5.0F, 5.0F, 12.0F, 9.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(0, 32).addBox(-3.5F, -6.5F, -11.0F, 7.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(72, 0).addBox(5.5F, -4.0F, -7.5F, 1.0F, 7.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(118, 18).addBox(6.0F, -2.5F, -5.5F, 1.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(30, 40).addBox(-2.0F, 3.5F, 3.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(6, 47).addBox(0.5F, 5.5F, 3.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(10, 47).addBox(-1.5F, 5.5F, 5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(14, 47).addBox(-4.0F, 4.6F, -6.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(18, 47).addBox(3.5F, 4.6F, 8.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(22, 47).addBox(-3.0F, 3.4F, 1.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -16.0F, 0.0F));
        PartDefinition body_r0 = body.addOrReplaceChild("body_r0", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -11.0F, -7.0F, 12.0F, 11.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.0F, -2.5F, -0.0873F, 0.0F, 0.0F));
        PartDefinition body_r6 = body.addOrReplaceChild("body_r6", CubeListBuilder.create().texOffs(42, 32).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.5F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(6.7F, -3.7F, -6.5F, 0.0F, 0.0F, -0.1396F));
        PartDefinition body_r7 = body.addOrReplaceChild("body_r7", CubeListBuilder.create().texOffs(46, 32).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.5F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(6.7F, -3.7F, -4.5F, 0.0F, 0.0F, -0.0349F));
        PartDefinition body_r8 = body.addOrReplaceChild("body_r8", CubeListBuilder.create().texOffs(50, 32).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.5F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(6.7F, -3.7F, -2.5F, 0.0F, 0.0F, 0.0698F));
        PartDefinition body_r9 = body.addOrReplaceChild("body_r9", CubeListBuilder.create().texOffs(54, 32).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.5F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(6.7F, -3.7F, -0.5F, 0.0F, 0.0F, 0.1571F));
        PartDefinition body_r10 = body.addOrReplaceChild("body_r10", CubeListBuilder.create().texOffs(62, 40).addBox(-1.0F, -1.5F, -1.5F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.5F, 0.5F, -6.0F, -0.3491F, 0.0F, 0.0F));
        PartDefinition pop_x0 = body.addOrReplaceChild("pop_x0", CubeListBuilder.create().texOffs(116, 40).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-7.0F, -1.5F, -3.5F));
        PartDefinition pop_x1 = body.addOrReplaceChild("pop_x1", CubeListBuilder.create().texOffs(122, 40).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-7.0F, 1.0F, 2.0F));
        PartDefinition pop_x2 = body.addOrReplaceChild("pop_x2", CubeListBuilder.create().texOffs(0, 47).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-7.0F, -2.5F, 7.5F));
        PartDefinition pop_y0 = body.addOrReplaceChild("pop_y0", CubeListBuilder.create().texOffs(96, 40).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, -7.0F, -4.5F));
        PartDefinition pop_y1 = body.addOrReplaceChild("pop_y1", CubeListBuilder.create().texOffs(100, 40).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(2.0F, -6.0F, 7.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 18).addBox(-4.0F, -5.0F, -6.0F, 8.0F, 8.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(72, 40).addBox(-3.0F, -0.5F, -7.0F, 6.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(26, 47).addBox(2.5F, 2.8F, -5.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(30, 47).addBox(1.0F, 2.8F, -5.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(34, 47).addBox(-0.5F, 2.8F, -5.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(38, 47).addBox(-2.0F, 2.8F, -5.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(42, 47).addBox(-3.5F, 2.8F, -5.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(92, 14).addBox(-3.7F, -2.6F, -6.2F, 7.4F, 1.8F, 0.8F, new CubeDeformation(0.0F)).texOffs(31, 0).addBox(1.0F, -4.0F, -7.5F, 3.0F, 3.0F, 1.5F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -4.0F, -10.0F, 0.2618F, 0.0F, 0.0F));
        PartDefinition head_r2 = head.addOrReplaceChild("head_r2", CubeListBuilder.create().texOffs(124, 32).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.5F, -3.0F, -2.5F, 0.0F, 0.0F, 0.4363F));
        PartDefinition head_r3 = head.addOrReplaceChild("head_r3", CubeListBuilder.create().texOffs(86, 40).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.5F, -3.0F, -2.5F, 0.0F, 0.0F, -0.4363F));
        PartDefinition head_r4 = head.addOrReplaceChild("head_r4", CubeListBuilder.create().texOffs(46, 40).addBox(-2.5F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 3.5F, -2.5F, 0.4363F, 0.0F, 0.0F));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(92, 18).addBox(-3.5F, 0.0F, -5.5F, 7.0F, 2.0F, 5.5F, new CubeDeformation(0.0F)).texOffs(46, 47).addBox(2.4F, -1.0F, -5.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(104, 40).addBox(1.0F, -1.4F, -5.5F, 1.0F, 1.4F, 1.0F, new CubeDeformation(0.0F)).texOffs(50, 47).addBox(-0.5F, -1.0F, -5.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(108, 40).addBox(-2.0F, -1.4F, -5.5F, 1.0F, 1.4F, 1.0F, new CubeDeformation(0.0F)).texOffs(54, 47).addBox(-3.4F, -1.0F, -5.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(112, 40).addBox(2.5F, -1.4F, -3.5F, 1.0F, 1.4F, 1.0F, new CubeDeformation(0.0F)).texOffs(58, 47).addBox(-3.5F, -1.0F, -3.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(62, 47).addBox(-3.4F, 1.8F, -5.1F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.5F, -0.5F, 0.384F, 0.0F, 0.0F));
        PartDefinition leg_fr = root.addOrReplaceChild("leg_fr", CubeListBuilder.create().texOffs(60, 18).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.8F, -13.0F, -6.0F, -0.0873F, 0.0F, 0.0F));
        PartDefinition shin_fr = leg_fr.addOrReplaceChild("shin_fr", CubeListBuilder.create().texOffs(18, 32).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(58, 32).addBox(-2.0F, 5.0F, -2.2F, 4.0F, 2.0F, 4.2F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.1047F, 0.0F, 0.0F));
        PartDefinition leg_fl = root.addOrReplaceChild("leg_fl", CubeListBuilder.create().texOffs(76, 18).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.8F, -13.0F, -6.0F, 0.0698F, 0.0F, 0.0F));
        PartDefinition shin_fl = leg_fl.addOrReplaceChild("shin_fl", CubeListBuilder.create().texOffs(30, 32).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(76, 32).addBox(-2.0F, 5.0F, -2.2F, 4.0F, 2.0F, 4.2F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -0.0524F, 0.0F, 0.0F));
        PartDefinition leg_br = root.addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(28, 18).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.8F, -13.0F, 7.5F, 0.0698F, 0.0F, 0.0F));
        PartDefinition shin_br = leg_br.addOrReplaceChild("shin_br", CubeListBuilder.create().texOffs(112, 32).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(94, 32).addBox(-2.0F, 4.0F, -2.2F, 4.0F, 2.0F, 4.2F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, -0.0873F, 0.0F, 0.0F));
        PartDefinition leg_bl = root.addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(44, 18).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.8F, -13.0F, 7.5F, -0.1047F, 0.0F, 0.0F));
        PartDefinition shin_bl = leg_bl.addOrReplaceChild("shin_bl", CubeListBuilder.create().texOffs(18, 40).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(0, 40).addBox(-2.0F, 4.0F, -2.2F, 4.0F, 2.0F, 4.2F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.1222F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        // 시선: 바라보는 방향을 따라감, 기본 자세의 기울기에 더함
        this.head.yRot += netHeadYaw * ((float) Math.PI / 180F) * 0.92F;   // SRP InfCow: 0.016 rad/도 ≈ 92%
        this.head.xRot += headPitch * ((float) Math.PI / 180F) * 0.92F;
        // 걷기: 이동 속도(limbSwing)에 맞춰 재생. 쫓는 중(aggro)이면 흥분 걷기
        boolean aggro = entity instanceof InfectedCowAnimated g && g.aggroAnimationState().isStarted();
        this.animateWalk(aggro ? InfectedCowAnimations.WALK_AGGRO : InfectedCowAnimations.WALK, limbSwing, limbSwingAmount, 2.0F, 2.5F);
        if (entity instanceof InfectedCowAnimated a) {
            this.animate(a.idleAnimationState(), InfectedCowAnimations.IDLE, ageInTicks);
            // 공격 중에는 공격 태세를 멈춤 — 공격 애니메이션은 기본 자세 기준으로 짜여 있어 둘이 겹치면 턱 · 고개가 과하게 꺾임
            // (AnimationState 는 stop() 전까지 '시작됨'으로 남으므로, 공격 길이 0.5초 안에 있을 때만 공격 중으로 봄)
            boolean attacking = a.attackAnimationState().isStarted()
                    && a.attackAnimationState().getAccumulatedTime() < (long) (InfectedCowAnimations.ATTACK.lengthInSeconds() * 1000F);
            if (!attacking) {
                this.animate(a.aggroAnimationState(), InfectedCowAnimations.AGGRO, ageInTicks);
            }
            this.animate(a.attackAnimationState(), InfectedCowAnimations.ATTACK, ageInTicks);
            this.animate(a.hurtAnimationState(), InfectedCowAnimations.HURT, ageInTicks);
            this.animate(a.deathAnimationState(), InfectedCowAnimations.DEATH, ageInTicks);
        }
    }

    @Override
    public ModelPart root() {
        return this.root;
    }
}
