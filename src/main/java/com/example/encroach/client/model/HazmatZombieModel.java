// 잠식(Encroach) 첫 몬스터 — 감염 인간(가칭) 모델
// 몬스터 담당 Claude 작성 · NeoForge 1.21.1 (Mojang 이름) · 바닐라 LayerDefinition 형식
// 이름 · 등록 ID · 패키지는 아직 정해지지 않음 → 아래 TODO 칸만 바꾸면 됨
// 박스 51개 · 파트 29개 · 텍스처 128x64
package com.example.encroach.client.model;
import com.example.encroach.entity.infected.HazmatZombieAnimated;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class HazmatZombieModel<T extends Entity> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "hazmat_zombie"), "main");

    private final ModelPart root;
    private final ModelPart right_leg;
    private final ModelPart right_leg_knee;
    private final ModelPart right_leg_lower;
    private final ModelPart left_leg;
    private final ModelPart left_leg_knee;
    private final ModelPart left_leg_lower;
    private final ModelPart body_lower;
    private final ModelPart body_waist;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart filter_l;
    private final ModelPart hose_r;
    private final ModelPart right_arm;
    private final ModelPart right_arm_elbow;
    private final ModelPart right_arm_lower;
    private final ModelPart left_arm;
    private final ModelPart left_arm_elbow;
    private final ModelPart left_arm_lower;

    public HazmatZombieModel(ModelPart root) {
        this.root = root.getChild("root");
        this.right_leg = this.root.getChild("right_leg");
        this.right_leg_knee = this.root.getChild("right_leg").getChild("right_leg_knee");
        this.right_leg_lower = this.root.getChild("right_leg").getChild("right_leg_lower");
        this.left_leg = this.root.getChild("left_leg");
        this.left_leg_knee = this.root.getChild("left_leg").getChild("left_leg_knee");
        this.left_leg_lower = this.root.getChild("left_leg").getChild("left_leg_lower");
        this.body_lower = this.root.getChild("body_lower");
        this.body_waist = this.root.getChild("body_lower").getChild("body_waist");
        this.body = this.root.getChild("body_lower").getChild("body");
        this.head = this.root.getChild("body_lower").getChild("body").getChild("head");
        this.filter_l = this.root.getChild("body_lower").getChild("body").getChild("head").getChild("filter_l");
        this.hose_r = this.root.getChild("body_lower").getChild("body").getChild("head").getChild("hose_r");
        this.right_arm = this.root.getChild("body_lower").getChild("body").getChild("right_arm");
        this.right_arm_elbow = this.root.getChild("body_lower").getChild("body").getChild("right_arm").getChild("right_arm_elbow");
        this.right_arm_lower = this.root.getChild("body_lower").getChild("body").getChild("right_arm").getChild("right_arm_lower");
        this.left_arm = this.root.getChild("body_lower").getChild("body").getChild("left_arm");
        this.left_arm_elbow = this.root.getChild("body_lower").getChild("body").getChild("left_arm").getChild("left_arm_elbow");
        this.left_arm_lower = this.root.getChild("body_lower").getChild("body").getChild("left_arm").getChild("left_arm_lower");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(28, 17).addBox(-2.0F, -0.6F, -2.0F, 4.0F, 6.4F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, -12.0F, 0.0F));
        PartDefinition right_leg_knee = right_leg.addOrReplaceChild("right_leg_knee", CubeListBuilder.create().texOffs(44, 17).addBox(-1.9F, -1.9F, -1.9F, 3.8F, 3.8F, 3.8F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 5.8F, 0.0F));
        PartDefinition right_leg_lower = right_leg.addOrReplaceChild("right_leg_lower", CubeListBuilder.create().texOffs(44, 17).addBox(-2.0F, -0.2F, -2.0F, 4.0F, 6.4F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 5.8F, 0.0F));
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(60, 17).addBox(-2.0F, -0.6F, -2.0F, 4.0F, 6.4F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(2.0F, -12.0F, 0.0F));
        PartDefinition left_leg_knee = left_leg.addOrReplaceChild("left_leg_knee", CubeListBuilder.create().texOffs(76, 17).addBox(-1.9F, -1.9F, -1.9F, 3.8F, 3.8F, 3.8F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 5.8F, 0.0F));
        PartDefinition left_leg_lower = left_leg.addOrReplaceChild("left_leg_lower", CubeListBuilder.create().texOffs(76, 17).addBox(-2.0F, -0.2F, -2.0F, 4.0F, 6.4F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 5.8F, 0.0F));
        PartDefinition body_lower = root.addOrReplaceChild("body_lower", CubeListBuilder.create().texOffs(96, 0).addBox(-4.0F, -4.8F, -3.0F, 8.0F, 5.2F, 6.0F, new CubeDeformation(0.0F)).texOffs(16, 29).addBox(-4.2F, -1.8F, -3.2F, 8.4F, 1.0F, 6.4F, new CubeDeformation(0.0F)).texOffs(124, 0).addBox(-3.4F, -10.0F, -3.3F, 0.8F, 8.6F, 0.4F, new CubeDeformation(0.0F)).texOffs(124, 17).addBox(2.6F, -10.0F, -3.3F, 0.8F, 8.6F, 0.4F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -11.6F, 0.0F, 0.1745F, 0.0F, 0.0F));
        PartDefinition body_lower_r2 = body_lower.addOrReplaceChild("body_lower_r2", CubeListBuilder.create().texOffs(34, 0).addBox(-2.5F, -10.0F, -0.8F, 5.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.4F, 4.0F, 0.0698F, 0.0F, 0.0F));
        PartDefinition body_lower_r3 = body_lower.addOrReplaceChild("body_lower_r3", CubeListBuilder.create().texOffs(30, 39).addBox(-1.5F, -11.0F, 0.2F, 3.0F, 1.2F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.4F, 4.0F, 0.0698F, 0.0F, 0.0F));
        PartDefinition body_waist = body_lower.addOrReplaceChild("body_waist", CubeListBuilder.create().texOffs(0, 17).addBox(-3.9F, -2.0F, -2.9F, 7.8F, 4.0F, 5.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -4.6F, 0.0F, 0.1309F, 0.0F, 0.0F));
        PartDefinition body = body_lower.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 17).addBox(-4.0F, -5.8F, -3.0F, 8.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(54, 0).addBox(-4.2F, -5.2F, -3.6F, 3.2F, 5.6F, 7.0F, new CubeDeformation(0.0F)).texOffs(76, 0).addBox(2.0F, -5.2F, -3.6F, 2.2F, 5.6F, 7.0F, new CubeDeformation(0.0F)).texOffs(86, 39).addBox(-1.0F, -4.6F, -3.8F, 3.0F, 2.2F, 1.0F, new CubeDeformation(0.0F)).texOffs(118, 29).addBox(0.2F, -3.6F, -4.3F, 3.8F, 3.6F, 0.5F, new CubeDeformation(0.0F)).texOffs(60, 45).addBox(0.6F, -2.8F, -4.6F, 3.4F, 0.6F, 0.6F, new CubeDeformation(0.0F)).texOffs(70, 45).addBox(0.8F, -1.6F, -4.6F, 3.0F, 0.6F, 0.6F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -4.6F, 0.0F, 0.2618F, 0.0F, 0.0F));
        PartDefinition body_r7 = body.addOrReplaceChild("body_r7", CubeListBuilder.create().texOffs(94, 29).addBox(-1.3F, -1.3F, -1.3F, 2.6F, 2.6F, 2.6F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.3F, -0.1F, -4.1F, 0.3491F, 0.2618F, -0.1745F));
        PartDefinition body_r8 = body.addOrReplaceChild("body_r8", CubeListBuilder.create().texOffs(94, 39).addBox(-0.9F, -0.9F, -0.9F, 1.8F, 1.8F, 1.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5F, -4.1F, -3.7F, -0.1745F, -0.3491F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -8.6F, -4.0F, 9.0F, 9.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(48, 29).addBox(-3.5F, -7.4F, -3.8F, 7.0F, 6.6F, 0.4F, new CubeDeformation(0.0F)).texOffs(20, 45).addBox(-4.5F, -8.6F, -5.0F, 9.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(40, 45).addBox(-4.5F, -0.6F, -5.0F, 9.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(70, 29).addBox(-4.5F, -7.6F, -5.0F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(74, 29).addBox(3.5F, -7.6F, -5.0F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(64, 29).addBox(-3.5F, -7.6F, -4.6F, 2.0F, 7.0F, 0.2F, new CubeDeformation(0.0F)).texOffs(64, 39).addBox(1.5F, -7.6F, -4.6F, 2.0F, 4.0F, 0.2F, new CubeDeformation(0.0F)).texOffs(102, 39).addBox(0.5F, -7.6F, -4.6F, 1.0F, 3.0F, 0.2F, new CubeDeformation(0.0F)).texOffs(110, 39).addBox(0.5F, -2.6F, -4.6F, 3.0F, 2.0F, 0.2F, new CubeDeformation(0.0F)).texOffs(12, 39).addBox(-3.2F, -2.4F, -6.4F, 6.4F, 2.6F, 1.4F, new CubeDeformation(0.0F)).texOffs(118, 39).addBox(2.2F, -1.8F, -6.8F, 2.6F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 45).addBox(-4.8F, -1.8F, -6.8F, 2.6F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -5.4F, -0.6F, -0.1396F, 0.0F, 0.0F));
        PartDefinition filter_l = head.addOrReplaceChild("filter_l", CubeListBuilder.create().texOffs(106, 29).addBox(-1.4F, -1.6F, -2.8F, 2.8F, 2.8F, 2.8F, new CubeDeformation(0.0F)).texOffs(54, 39).addBox(-1.6F, -1.8F, -3.4F, 3.2F, 3.2F, 0.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.0F, -0.6F, -6.8F, 0.0F, 0.5236F, 0.0F));
        PartDefinition hose_r = head.addOrReplaceChild("hose_r", CubeListBuilder.create().texOffs(70, 39).addBox(-0.4F, 0.0F, -0.4F, 0.8F, 3.6F, 0.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.0F, -0.2F, -6.6F, 0.1396F, 0.0F, 0.0698F));
        PartDefinition hose_r_r1 = hose_r.addOrReplaceChild("hose_r_r1", CubeListBuilder.create().texOffs(106, 39).addBox(-0.4F, -0.2F, -0.4F, 0.8F, 2.4F, 0.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.2F, 3.6F, -0.2F, 0.0F, 0.0F, -0.3142F));
        PartDefinition hose_r_r2 = hose_r.addOrReplaceChild("hose_r_r2", CubeListBuilder.create().texOffs(0, 39).addBox(-1.2F, 0.0F, -1.2F, 2.4F, 2.4F, 2.4F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.2F, 5.8F, -0.2F, 0.2443F, 0.0F, -0.384F));
        PartDefinition hose_r_r3 = hose_r.addOrReplaceChild("hose_r_r3", CubeListBuilder.create().texOffs(74, 39).addBox(-1.4F, 2.2F, -1.4F, 2.8F, 0.8F, 2.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.2F, 5.8F, -0.2F, 0.2443F, 0.0F, -0.384F));
        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(92, 17).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 5.2F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.5F, -4.6F, -1.0F, -0.2443F, 0.0F, 0.1047F));
        PartDefinition right_arm_elbow = right_arm.addOrReplaceChild("right_arm_elbow", CubeListBuilder.create().texOffs(108, 17).addBox(-1.9F, -1.9F, -1.9F, 3.8F, 3.8F, 3.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.2F, 0.0F, -0.1745F, 0.0F, -0.0175F));
        PartDefinition right_arm_lower = right_arm.addOrReplaceChild("right_arm_lower", CubeListBuilder.create().texOffs(108, 17).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 5.2F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.2F, 0.0F, -0.3491F, 0.0F, -0.0349F));
        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 29).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 5.2F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.5F, -4.6F, -1.0F, -0.1047F, 0.0F, -0.1396F));
        PartDefinition left_arm_elbow = left_arm.addOrReplaceChild("left_arm_elbow", CubeListBuilder.create().texOffs(78, 29).addBox(-1.9F, -1.9F, -1.9F, 3.8F, 3.8F, 3.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.2F, 0.0F, -0.2269F, 0.0F, 0.0349F));
        PartDefinition left_arm_lower = left_arm.addOrReplaceChild("left_arm_lower", CubeListBuilder.create().texOffs(78, 29).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(42, 39).addBox(-1.3F, 2.8F, -1.7F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.2F, 0.0F, -0.4538F, 0.0F, 0.0698F));
        PartDefinition left_arm_lower_r2 = left_arm_lower.addOrReplaceChild("left_arm_lower_r2", CubeListBuilder.create().texOffs(8, 45).addBox(-0.4F, -0.2F, -0.4F, 0.8F, 1.8F, 0.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.1F, 4.8F, -1.4F, -0.2793F, 0.0F, 0.0F));
        PartDefinition left_arm_lower_r3 = left_arm_lower.addOrReplaceChild("left_arm_lower_r3", CubeListBuilder.create().texOffs(12, 45).addBox(-0.4F, -0.2F, -0.4F, 0.8F, 1.8F, 0.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.1F, 4.8F, -1.4F, -0.2793F, 0.0F, 0.0F));
        PartDefinition left_arm_lower_r4 = left_arm_lower.addOrReplaceChild("left_arm_lower_r4", CubeListBuilder.create().texOffs(16, 45).addBox(-0.4F, -0.2F, -0.4F, 0.8F, 1.8F, 0.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.9F, 4.8F, -1.4F, -0.2793F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        // 시선: 바라보는 방향을 따라감, 기본 자세의 기울기에 더함 (SRP 0.016 rad/도 ≈ 92%)
        this.head.yRot += netHeadYaw * ((float) Math.PI / 180F) * 0.92F;
        this.head.xRot += headPitch * ((float) Math.PI / 180F) * 0.92F;
        // 걷기: 이동 속도(limbSwing)에 맞춰 재생. 쫓는 중(aggro)이면 흥분 걷기
        boolean aggro = entity instanceof HazmatZombieAnimated g && g.aggroAnimationState().isStarted();
        this.animateWalk(aggro ? HazmatZombieAnimations.WALK_AGGRO : HazmatZombieAnimations.WALK, limbSwing, limbSwingAmount, 2.0F, 2.5F);
        if (entity instanceof HazmatZombieAnimated a) {
            this.animate(a.idleAnimationState(), HazmatZombieAnimations.IDLE, ageInTicks);
            // 공격은 공격 태세 자세에서 시작해 그 자세로 끝나도록 짜여 있음 → 공격 길이 안에서는 태세를 멈춰 두 자세가 겹치지 않게
            boolean attacking = a.attackAnimationState().isStarted()
                    && a.attackAnimationState().getAccumulatedTime() < (long) (HazmatZombieAnimations.ATTACK.lengthInSeconds() * 1000F);
            if (!attacking) {
                this.animate(a.aggroAnimationState(), HazmatZombieAnimations.AGGRO, ageInTicks);
            }
            this.animate(a.attackAnimationState(), HazmatZombieAnimations.ATTACK, ageInTicks);
            this.animate(a.hurtAnimationState(), HazmatZombieAnimations.HURT, ageInTicks);
            this.animate(a.deathAnimationState(), HazmatZombieAnimations.DEATH, ageInTicks);
        }
        com.example.encroach.ai.feed.client.CorpseFeedClient.animate(this, entity, ageInTicks);   // 감염체 시체 먹기 모션
    }

    @Override
    public ModelPart root() {
        return this.root;
    }
}
