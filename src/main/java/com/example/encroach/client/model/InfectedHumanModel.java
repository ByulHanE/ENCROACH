// 잠식(Encroach) 감염 인간(infected_human) — 새 모델 "인간 감염체" (기존 엔티티 · 스탯 · AI 위에 모델만 교체)
// 몬스터 담당 Claude 작성 · NeoForge 1.21.1 (Mojang 이름) · 바닐라 LayerDefinition 형식
// 등록 ID = infected_human (기존). 패키지만 기존 감염 인간 클래스가 있는 곳으로 바꾸면 됨(TODO_PACKAGE)
// 박스 53개 · 파트 31개 · 텍스처 128x64
package com.example.encroach.client.model;

import com.example.encroach.entity.infected.InfectedHumanAnimated;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class InfectedHumanModel<T extends Entity> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "infected_human"), "main");

    private final ModelPart root;
    private final ModelPart waist;
    private final ModelPart chest;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart l_arm;
    private final ModelPart l_forearm;
    private final ModelPart l_finger_0;
    private final ModelPart l_finger_0_claw;
    private final ModelPart l_finger_1;
    private final ModelPart l_finger_1_claw;
    private final ModelPart l_finger_2;
    private final ModelPart l_finger_2_claw;
    private final ModelPart r_arm;
    private final ModelPart r_forearm;
    private final ModelPart r_leg;
    private final ModelPart r_shin;
    private final ModelPart l_leg;
    private final ModelPart l_shin;

    public InfectedHumanModel(ModelPart root) {
        this.root = root.getChild("root");
        this.waist = this.root.getChild("waist");
        this.chest = this.root.getChild("waist").getChild("chest");
        this.head = this.root.getChild("waist").getChild("chest").getChild("head");
        this.jaw = this.root.getChild("waist").getChild("chest").getChild("head").getChild("jaw");
        this.l_arm = this.root.getChild("waist").getChild("chest").getChild("l_arm");
        this.l_forearm = this.root.getChild("waist").getChild("chest").getChild("l_arm").getChild("l_forearm");
        this.l_finger_0 = this.root.getChild("waist").getChild("chest").getChild("l_arm").getChild("l_forearm").getChild("l_finger_0");
        this.l_finger_0_claw = this.root.getChild("waist").getChild("chest").getChild("l_arm").getChild("l_forearm").getChild("l_finger_0").getChild("l_finger_0_claw");
        this.l_finger_1 = this.root.getChild("waist").getChild("chest").getChild("l_arm").getChild("l_forearm").getChild("l_finger_1");
        this.l_finger_1_claw = this.root.getChild("waist").getChild("chest").getChild("l_arm").getChild("l_forearm").getChild("l_finger_1").getChild("l_finger_1_claw");
        this.l_finger_2 = this.root.getChild("waist").getChild("chest").getChild("l_arm").getChild("l_forearm").getChild("l_finger_2");
        this.l_finger_2_claw = this.root.getChild("waist").getChild("chest").getChild("l_arm").getChild("l_forearm").getChild("l_finger_2").getChild("l_finger_2_claw");
        this.r_arm = this.root.getChild("waist").getChild("chest").getChild("r_arm");
        this.r_forearm = this.root.getChild("waist").getChild("chest").getChild("r_arm").getChild("r_forearm");
        this.r_leg = this.root.getChild("r_leg");
        this.r_shin = this.root.getChild("r_leg").getChild("r_shin");
        this.l_leg = this.root.getChild("l_leg");
        this.l_shin = this.root.getChild("l_leg").getChild("l_shin");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition waist = root.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(64, 0).addBox(-4.0F, -6.0F, -2.0F, 8.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(62, 31).addBox(-3.0F, -4.0F, -3.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -12.0F, 0.0F));
        PartDefinition chest = waist.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(88, 0).addBox(-4.0F, -6.0F, -2.0F, 8.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(98, 24).addBox(1.5F, -5.0F, -3.0F, 3.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(72, 24).addBox(-3.0F, -5.5F, 2.0F, 5.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(76, 36).addBox(1.5F, -5.5F, -2.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(70, 31).addBox(-4.0F, -5.0F, 1.5F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(44, 36).addBox(1.5F, -5.0F, 2.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, -0.1745F, 0.0F, -0.0698F));
        PartDefinition chest_r3 = chest.addOrReplaceChild("chest_r3", CubeListBuilder.create().texOffs(0, 31).addBox(-1.5F, -1.0F, -1.0F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, -6.0F, 0.0F, 0.0F, -0.3491F, 0.0F));
        PartDefinition chest_r5 = chest.addOrReplaceChild("chest_r5", CubeListBuilder.create().texOffs(64, 36).addBox(-0.5F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, -2.5F, -3.0F, 0.0F, 0.0F, 0.1745F));
        PartDefinition chest_r6 = chest.addOrReplaceChild("chest_r6", CubeListBuilder.create().texOffs(70, 36).addBox(-0.5F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, -4.5F, -3.0F, 0.0F, 0.0F, -0.1745F));
        PartDefinition chest_r8 = chest.addOrReplaceChild("chest_r8", CubeListBuilder.create().texOffs(78, 31).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -4.5F, 3.5F, -0.6109F, 0.0F, 0.0F));
        PartDefinition chest_r9 = chest.addOrReplaceChild("chest_r9", CubeListBuilder.create().texOffs(32, 36).addBox(-1.0F, -0.5F, 0.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.5F, 3.5F, -0.3491F, 0.0F, 0.0F));
        PartDefinition chest_r10 = chest.addOrReplaceChild("chest_r10", CubeListBuilder.create().texOffs(38, 36).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.0F, 3.5F, -0.1745F, 0.0F, 0.0F));
        PartDefinition head = chest.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(0, 24).addBox(-4.0F, -2.0F, -4.0F, 8.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(108, 24).addBox(-3.0F, -3.0F, -2.0F, 6.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(50, 36).addBox(-4.5F, -7.0F, -4.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(24, 36).addBox(1.0F, -9.0F, 1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(110, 31).addBox(3.5F, -4.0F, -3.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, -0.2793F, -0.1745F, 0.2094F));
        PartDefinition head_r3 = head.addOrReplaceChild("head_r3", CubeListBuilder.create().texOffs(12, 31).addBox(-2.0F, -1.0F, -2.0F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, -8.0F, 0.0F, 0.0F, -0.2618F, -0.1745F));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(48, 14).addBox(-3.5F, 0.0F, -6.5F, 7.0F, 2.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(28, 24).addBox(-3.5F, -1.0F, -6.5F, 7.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.0F, 2.0F, 0.5236F, 0.0F, 0.1047F));
        PartDefinition l_arm = chest.addOrReplaceChild("l_arm", CubeListBuilder.create().texOffs(48, 0).addBox(-1.0F, -1.0F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(34, 31).addBox(2.0F, 3.0F, 0.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.0F, -4.0F, 0.0F, 0.3491F, 0.0F, 0.1396F));
        PartDefinition l_arm_r1 = l_arm.addOrReplaceChild("l_arm_r1", CubeListBuilder.create().texOffs(24, 31).addBox(-2.0F, -2.0F, -1.5F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, 1.0F, -1.0F, 0.2182F, 0.0F, 0.0F));
        PartDefinition l_forearm = l_arm.addOrReplaceChild("l_forearm", CubeListBuilder.create().texOffs(32, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(86, 24).addBox(0.0F, 1.0F, -2.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(86, 31).addBox(-2.0F, 1.0F, 0.5F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(56, 36).addBox(-1.5F, 5.0F, -2.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(102, 31).addBox(0.5F, 5.0F, 0.5F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, 6.0F, 0.0F, 0.4363F, 0.0F, -0.1047F));
        PartDefinition l_forearm_r3 = l_forearm.addOrReplaceChild("l_forearm_r3", CubeListBuilder.create().texOffs(94, 31).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5F, 0.5F, 1.5F, 0.4363F, 0.3491F, 0.0F));
        PartDefinition l_finger_0 = l_forearm.addOrReplaceChild("l_finger_0", CubeListBuilder.create().texOffs(0, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.5F, 8.0F, -1.5F, -0.1745F, 0.0F, -0.1396F));
        PartDefinition l_finger_0_claw = l_finger_0.addOrReplaceChild("l_finger_0_claw", CubeListBuilder.create().texOffs(50, 31).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, -0.6109F, 0.0F, 0.0F));
        PartDefinition l_finger_1 = l_forearm.addOrReplaceChild("l_finger_1", CubeListBuilder.create().texOffs(4, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 8.0F, -1.5F, -0.1745F, 0.0F, 0.0F));
        PartDefinition l_finger_1_claw = l_finger_1.addOrReplaceChild("l_finger_1_claw", CubeListBuilder.create().texOffs(54, 31).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
        PartDefinition l_finger_2 = l_forearm.addOrReplaceChild("l_finger_2", CubeListBuilder.create().texOffs(8, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.5F, 8.0F, -1.0F, -0.1745F, 0.0F, 0.1745F));
        PartDefinition l_finger_2_claw = l_finger_2.addOrReplaceChild("l_finger_2_claw", CubeListBuilder.create().texOffs(58, 31).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, -0.5236F, 0.0F, 0.0F));
        PartDefinition r_arm = chest.addOrReplaceChild("r_arm", CubeListBuilder.create().texOffs(112, 0).addBox(-3.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(116, 31).addBox(-3.5F, 2.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.0F, -4.0F, 0.0F, 0.1396F, 0.0F, -0.1047F));
        PartDefinition r_forearm = r_arm.addOrReplaceChild("r_forearm", CubeListBuilder.create().texOffs(0, 14).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, 6.0F, 0.0F, 0.2094F, 0.0F, 0.0524F));
        PartDefinition r_forearm_r1 = r_forearm.addOrReplaceChild("r_forearm_r1", CubeListBuilder.create().texOffs(12, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, 6.0F, -1.5F, -0.1745F, 0.0F, 0.0F));
        PartDefinition r_forearm_r2 = r_forearm.addOrReplaceChild("r_forearm_r2", CubeListBuilder.create().texOffs(16, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5F, 6.0F, -1.5F, -0.3142F, 0.0F, 0.0F));
        PartDefinition r_forearm_r3 = r_forearm.addOrReplaceChild("r_forearm_r3", CubeListBuilder.create().texOffs(20, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.5F, 6.0F, 1.0F, -0.1047F, 0.0F, 0.0F));
        PartDefinition r_leg = root.addOrReplaceChild("r_leg", CubeListBuilder.create().texOffs(16, 14).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(60, 36).addBox(-2.5F, 1.0F, 0.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, -12.0F, 0.0F, -0.1047F, 0.0F, 0.0F));
        PartDefinition r_shin = r_leg.addOrReplaceChild("r_shin", CubeListBuilder.create().texOffs(76, 14).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(108, 14).addBox(-2.0F, 4.0F, -3.0F, 4.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.0698F, 0.0F, 0.0F));
        PartDefinition l_leg = root.addOrReplaceChild("l_leg", CubeListBuilder.create().texOffs(32, 14).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(42, 31).addBox(1.0F, 1.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, -12.0F, 0.0F, 0.1047F, 0.0F, 0.0F));
        PartDefinition l_shin = l_leg.addOrReplaceChild("l_shin", CubeListBuilder.create().texOffs(92, 14).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(54, 24).addBox(-2.0F, 4.0F, -3.0F, 4.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(122, 31).addBox(1.5F, 1.0F, 0.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -0.1396F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        // 시선: 바라보는 방향의 90% 를 따라감 (SRP 92% · Spore 100%), 기본 자세의 기울기에 더함
        this.head.yRot += netHeadYaw * ((float) Math.PI / 180F) * 0.9F;
        this.head.xRot += headPitch * ((float) Math.PI / 180F) * 0.9F;
        // 걷기: 이동 속도(limbSwing)에 맞춰 재생
        this.animateWalk(InfectedHumanAnimations.WALK, limbSwing, limbSwingAmount, 2.0F, 2.5F);
        if (entity instanceof InfectedHumanAnimated a) {
            this.animate(a.idleAnimationState(), InfectedHumanAnimations.IDLE, ageInTicks);
            // 공격 중에는 공격 태세를 멈춤 — 공격 애니메이션이 공격 태세 자세에서 시작해 그 자세로 끝나도록 짜여 있음
            // (AnimationState 는 stop() 전까지 '시작됨'으로 남으므로, 공격 길이 0.5초 안에 있을 때만 공격 중으로 봄)
            boolean attacking = a.attackAnimationState().isStarted()
                    && a.attackAnimationState().getAccumulatedTime() < (long) (InfectedHumanAnimations.ATTACK.lengthInSeconds() * 1000F);
            if (!attacking) {
                this.animate(a.aggroAnimationState(), InfectedHumanAnimations.AGGRO, ageInTicks);
            }
            this.animate(a.attackAnimationState(), InfectedHumanAnimations.ATTACK, ageInTicks);
            this.animate(a.hurtAnimationState(), InfectedHumanAnimations.HURT, ageInTicks);
            this.animate(a.deathAnimationState(), InfectedHumanAnimations.DEATH, ageInTicks);
        }
    }

    @Override
    public ModelPart root() {
        return this.root;
    }
}
