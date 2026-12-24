// 잠식(Encroach) 첫 몬스터 — 감염 인간(가칭) 모델
// 몬스터 담당 Claude 작성 · NeoForge 1.21.1 (Mojang 이름) · 바닐라 LayerDefinition 형식
// 이름 · 등록 ID · 패키지는 아직 정해지지 않음 → 아래 TODO 칸만 바꾸면 됨
// 박스 61개 · 파트 30개 · 텍스처 128x64
package com.example.encroach.client.model;
import com.example.encroach.entity.infected.SoldierZombieAnimated;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class SoldierZombieModel<T extends Entity> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "soldier_zombie"), "main");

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
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart right_arm;
    private final ModelPart right_arm_elbow;
    private final ModelPart right_arm_lower;
    private final ModelPart right_hand;
    private final ModelPart left_arm;
    private final ModelPart left_arm_elbow;
    private final ModelPart left_arm_lower;
    private final ModelPart left_hand;
    private final ModelPart fing_l0;
    private final ModelPart fing_l1;
    private final ModelPart fing_l2;
    private final ModelPart fing_l3;

    public SoldierZombieModel(ModelPart root) {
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
        this.neck = this.root.getChild("body_lower").getChild("body").getChild("neck");
        this.head = this.root.getChild("body_lower").getChild("body").getChild("neck").getChild("head");
        this.jaw = this.root.getChild("body_lower").getChild("body").getChild("neck").getChild("head").getChild("jaw");
        this.right_arm = this.root.getChild("body_lower").getChild("body").getChild("right_arm");
        this.right_arm_elbow = this.root.getChild("body_lower").getChild("body").getChild("right_arm").getChild("right_arm_elbow");
        this.right_arm_lower = this.root.getChild("body_lower").getChild("body").getChild("right_arm").getChild("right_arm_lower");
        this.right_hand = this.root.getChild("body_lower").getChild("body").getChild("right_arm").getChild("right_arm_lower").getChild("right_hand");
        this.left_arm = this.root.getChild("body_lower").getChild("body").getChild("left_arm");
        this.left_arm_elbow = this.root.getChild("body_lower").getChild("body").getChild("left_arm").getChild("left_arm_elbow");
        this.left_arm_lower = this.root.getChild("body_lower").getChild("body").getChild("left_arm").getChild("left_arm_lower");
        this.left_hand = this.root.getChild("body_lower").getChild("body").getChild("left_arm").getChild("left_arm_lower").getChild("left_hand");
        this.fing_l0 = this.root.getChild("body_lower").getChild("body").getChild("left_arm").getChild("left_arm_lower").getChild("left_hand").getChild("fing_l0");
        this.fing_l1 = this.root.getChild("body_lower").getChild("body").getChild("left_arm").getChild("left_arm_lower").getChild("left_hand").getChild("fing_l1");
        this.fing_l2 = this.root.getChild("body_lower").getChild("body").getChild("left_arm").getChild("left_arm_lower").getChild("left_hand").getChild("fing_l2");
        this.fing_l3 = this.root.getChild("body_lower").getChild("body").getChild("left_arm").getChild("left_arm_lower").getChild("left_hand").getChild("fing_l3");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(60, 16).addBox(-1.8F, -0.3F, -1.6F, 3.6F, 6.2F, 3.6F, new CubeDeformation(0.0F)), PartPose.offset(-2.2F, -12.3F, 0.4F));
        PartDefinition right_leg_knee = right_leg.addOrReplaceChild("right_leg_knee", CubeListBuilder.create().texOffs(102, 0).addBox(-1.7F, -1.7F, -1.5F, 3.4F, 3.4F, 3.4F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 5.7F, 0.0F));
        PartDefinition right_leg_lower = right_leg.addOrReplaceChild("right_leg_lower", CubeListBuilder.create().texOffs(102, 0).addBox(-2.05F, 0.0F, -2.05F, 4.1F, 6.6F, 4.1F, new CubeDeformation(0.0F)).texOffs(0, 54).addBox(-1.55F, -0.9F, -2.7F, 3.1F, 2.6F, 0.6F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 5.7F, 0.0F));
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(76, 16).addBox(-1.8F, -0.3F, -1.6F, 3.6F, 6.2F, 3.6F, new CubeDeformation(0.0F)), PartPose.offset(2.2F, -12.3F, 0.4F));
        PartDefinition left_leg_knee = left_leg.addOrReplaceChild("left_leg_knee", CubeListBuilder.create().texOffs(0, 16).addBox(-1.7F, -1.7F, -1.5F, 3.4F, 3.4F, 3.4F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 5.7F, 0.0F));
        PartDefinition left_leg_lower = left_leg.addOrReplaceChild("left_leg_lower", CubeListBuilder.create().texOffs(0, 16).addBox(-2.05F, 0.0F, -2.05F, 4.1F, 6.6F, 4.1F, new CubeDeformation(0.0F)).texOffs(10, 54).addBox(-1.55F, -0.9F, -2.7F, 3.1F, 2.6F, 0.6F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 5.7F, 0.0F));
        PartDefinition body_lower = root.addOrReplaceChild("body_lower", CubeListBuilder.create().texOffs(0, 39).addBox(-3.5F, -1.3F, -1.9F, 7.0F, 2.2F, 5.0F, new CubeDeformation(0.0F)).texOffs(76, 39).addBox(-3.7F, -1.5F, -2.1F, 7.4F, 1.0F, 5.4F, new CubeDeformation(0.0F)).texOffs(36, 54).addBox(1.4F, -1.3F, -2.9F, 1.8F, 1.8F, 1.0F, new CubeDeformation(0.0F)).texOffs(42, 54).addBox(-3.2F, -1.3F, -2.9F, 1.8F, 1.8F, 1.0F, new CubeDeformation(0.0F)).texOffs(32, 28).addBox(-3.5F, -6.5F, -2.0F, 7.0F, 5.8F, 4.0F, new CubeDeformation(0.0F)).texOffs(122, 0).addBox(1.6F, -6.3F, -4.15F, 2.0F, 2.6F, 1.0F, new CubeDeformation(0.0F)).texOffs(122, 47).addBox(-1.0F, -6.3F, -4.15F, 2.0F, 2.6F, 1.0F, new CubeDeformation(0.0F)).texOffs(30, 54).addBox(-3.6F, -6.3F, -4.15F, 2.0F, 2.6F, 1.0F, new CubeDeformation(0.0F)).texOffs(20, 54).addBox(-1.4F, -3.7F, -2.4F, 3.2F, 2.2F, 0.5F, new CubeDeformation(0.0F)).texOffs(48, 54).addBox(-2.0F, -3.5F, -2.9F, 1.8F, 1.8F, 1.0F, new CubeDeformation(0.0F)).texOffs(90, 47).addBox(-0.9F, -4.6F, 2.7F, 3.1F, 2.7F, 1.1F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -12.3F, 0.5F, 0.1571F, 0.0F, 0.0F));
        PartDefinition body_waist = body_lower.addOrReplaceChild("body_waist", CubeListBuilder.create().texOffs(72, 0).addBox(-3.4F, -1.9F, -1.9F, 6.8F, 3.8F, 3.8F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -6.2F, 0.0F));
        PartDefinition body = body_lower.addOrReplaceChild("body", CubeListBuilder.create().texOffs(72, 0).addBox(-4.25F, -5.7F, -2.3F, 8.5F, 5.8F, 5.4F, new CubeDeformation(0.0F)).texOffs(86, 28).addBox(-4.1F, -4.6F, -3.15F, 8.2F, 7.3F, 1.0F, new CubeDeformation(0.0F)).texOffs(106, 28).addBox(-4.1F, -4.6F, 3.1F, 8.2F, 6.9F, 0.85F, new CubeDeformation(0.0F)).texOffs(24, 39).addBox(-3.7F, -5.4F, -3.0F, 1.3F, 0.9F, 6.4F, new CubeDeformation(0.0F)).texOffs(42, 39).addBox(2.4F, -5.4F, -3.0F, 1.3F, 0.9F, 6.4F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -6.2F, 0.0F));
        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(60, 39).addBox(-2.0F, -2.6F, -2.0F, 4.0F, 3.4F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -5.1F, 0.3F, -0.0087F, 0.0F, 0.0F));
        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -7.3F, -4.2F, 8.0F, 7.1F, 8.0F, new CubeDeformation(0.0F)).texOffs(120, 39).addBox(-1.0F, -2.0F, -5.8F, 2.0F, 3.0F, 1.6F, new CubeDeformation(0.0F)).texOffs(42, 47).addBox(-4.0F, -0.4F, -0.2F, 8.0F, 1.8F, 4.0F, new CubeDeformation(0.0F)).texOffs(32, 0).addBox(-4.6F, -8.7F, -4.8F, 9.2F, 2.2F, 9.2F, new CubeDeformation(0.0F)).texOffs(20, 16).addBox(-5.0F, -6.7F, -5.2F, 10.0F, 1.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(54, 28).addBox(-5.0F, -5.8F, -3.6F, 0.9F, 2.8F, 6.6F, new CubeDeformation(0.0F)).texOffs(70, 28).addBox(4.1F, -5.8F, -3.6F, 0.9F, 2.8F, 6.6F, new CubeDeformation(0.0F)).texOffs(102, 47).addBox(-4.2F, -5.7F, 3.8F, 8.4F, 2.9F, 0.85F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.2F, 0.0F, -0.0175F, 0.0F, -0.1047F));
        PartDefinition head_r8 = head.addOrReplaceChild("head_r8", CubeListBuilder.create().texOffs(124, 16).addBox(-0.2F, 0.0F, -0.3F, 0.4F, 2.8F, 0.6F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.1F, -3.2F, -1.7F, 0.0F, 0.0F, -0.2094F));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 47).addBox(-3.6F, -0.2F, -5.0F, 7.2F, 1.8F, 5.0F, new CubeDeformation(0.0F)).texOffs(86, 54).addBox(2.0F, -1.1F, -5.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(90, 54).addBox(0.6F, -1.1F, -5.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(94, 54).addBox(-1.6F, -1.1F, -5.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(98, 54).addBox(-3.0F, -1.1F, -5.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(102, 54).addBox(2.9F, -1.1F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(106, 54).addBox(-3.9F, -1.1F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(110, 54).addBox(-0.5F, -1.1F, -5.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -0.2F, 0.2F, 0.2443F, 0.0F, 0.0F));
        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(104, 39).addBox(-1.3F, -1.4F, -1.9F, 3.2F, 3.0F, 3.8F, new CubeDeformation(0.0F)).texOffs(92, 16).addBox(-1.55F, 0.0F, -1.55F, 3.1F, 6.2F, 3.1F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.7F, -3.3F, 0.3F, -0.1396F, 0.0F, 0.2269F));
        PartDefinition right_arm_elbow = right_arm.addOrReplaceChild("right_arm_elbow", CubeListBuilder.create().texOffs(108, 16).addBox(-1.45F, -1.45F, -1.45F, 2.9F, 2.9F, 2.9F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.9F, 0.0F, -0.1658F, 0.0F, -0.0524F));
        PartDefinition right_arm_lower = right_arm.addOrReplaceChild("right_arm_lower", CubeListBuilder.create().texOffs(108, 16).addBox(-1.75F, 0.0F, -1.75F, 3.5F, 6.5F, 3.5F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.9F, 0.0F, -0.3316F, 0.0F, -0.1047F));
        PartDefinition right_hand = right_arm_lower.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(66, 47).addBox(-1.5F, -0.2F, -1.5F, 3.0F, 2.2F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 6.3F, 0.0F, -0.1745F, 0.0F, 0.0F));
        PartDefinition fing_r0 = right_hand.addOrReplaceChild("fing_r0", CubeListBuilder.create().texOffs(54, 54).addBox(-0.4F, 0.0F, -0.4F, 0.8F, 1.6F, 0.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.9F, 1.8F, -0.9F, -0.2793F, 0.0F, 0.0698F));
        PartDefinition fing_r1 = right_hand.addOrReplaceChild("fing_r1", CubeListBuilder.create().texOffs(58, 54).addBox(-0.4F, 0.0F, -0.4F, 0.8F, 1.6F, 0.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.3F, 1.8F, -0.3F, -0.2793F, 0.0F, 0.0175F));
        PartDefinition fing_r2 = right_hand.addOrReplaceChild("fing_r2", CubeListBuilder.create().texOffs(62, 54).addBox(-0.4F, 0.0F, -0.4F, 0.8F, 1.6F, 0.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.3F, 1.8F, 0.3F, -0.2793F, 0.0F, -0.0349F));
        PartDefinition fing_r3 = right_hand.addOrReplaceChild("fing_r3", CubeListBuilder.create().texOffs(66, 54).addBox(-0.4F, 0.0F, -0.4F, 0.8F, 1.6F, 0.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.9F, 1.8F, 0.9F, -0.2793F, 0.0F, -0.0873F));
        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(26, 47).addBox(-1.9F, -1.4F, -1.9F, 3.2F, 3.0F, 3.8F, new CubeDeformation(0.0F)).texOffs(0, 28).addBox(-1.55F, 0.0F, -1.55F, 3.1F, 6.2F, 3.1F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.7F, -3.3F, 0.3F, -0.1396F, 0.0F, -0.2269F));
        PartDefinition left_arm_elbow = left_arm.addOrReplaceChild("left_arm_elbow", CubeListBuilder.create().texOffs(16, 28).addBox(-1.45F, -1.45F, -1.45F, 2.9F, 2.9F, 2.9F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.9F, 0.0F, -0.1658F, 0.0F, 0.0524F));
        PartDefinition left_arm_lower = left_arm.addOrReplaceChild("left_arm_lower", CubeListBuilder.create().texOffs(16, 28).addBox(-1.75F, 0.0F, -1.75F, 3.5F, 6.5F, 3.5F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.9F, 0.0F, -0.3316F, 0.0F, 0.1047F));
        PartDefinition left_hand = left_arm_lower.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(78, 47).addBox(-1.5F, -0.2F, -1.5F, 3.0F, 2.2F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 6.3F, 0.0F, -0.1745F, 0.0F, 0.0F));
        PartDefinition fing_l0 = left_hand.addOrReplaceChild("fing_l0", CubeListBuilder.create().texOffs(70, 54).addBox(-0.4F, 0.0F, -0.4F, 0.8F, 1.6F, 0.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.9F, 1.8F, -0.9F, -0.2793F, 0.0F, -0.0698F));
        PartDefinition fing_l1 = left_hand.addOrReplaceChild("fing_l1", CubeListBuilder.create().texOffs(74, 54).addBox(-0.4F, 0.0F, -0.4F, 0.8F, 1.6F, 0.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.3F, 1.8F, -0.3F, -0.2793F, 0.0F, -0.0175F));
        PartDefinition fing_l2 = left_hand.addOrReplaceChild("fing_l2", CubeListBuilder.create().texOffs(78, 54).addBox(-0.4F, 0.0F, -0.4F, 0.8F, 1.6F, 0.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.3F, 1.8F, 0.3F, -0.2793F, 0.0F, 0.0349F));
        PartDefinition fing_l3 = left_hand.addOrReplaceChild("fing_l3", CubeListBuilder.create().texOffs(82, 54).addBox(-0.4F, 0.0F, -0.4F, 0.8F, 1.6F, 0.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.9F, 1.8F, 0.9F, -0.2793F, 0.0F, 0.0873F));

        return LayerDefinition.create(meshdefinition, 128, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        // 시선: 바라보는 방향을 따라감, 기본 자세의 기울기에 더함 (SRP 0.016 rad/도 ≈ 92%)
        this.head.yRot += netHeadYaw * ((float) Math.PI / 180F) * 0.92F;
        this.head.xRot += headPitch * ((float) Math.PI / 180F) * 0.92F;
        // 걷기: 이동 속도(limbSwing)에 맞춰 재생. 쫓는 중(aggro)이면 흥분 걷기
        boolean aggro = entity instanceof SoldierZombieAnimated g && g.aggroAnimationState().isStarted();
        this.animateWalk(aggro ? SoldierZombieAnimations.WALK_AGGRO : SoldierZombieAnimations.WALK, limbSwing, limbSwingAmount, 2.0F, 2.5F);
        if (entity instanceof SoldierZombieAnimated a) {
            this.animate(a.idleAnimationState(), SoldierZombieAnimations.IDLE, ageInTicks);
            // 공격은 공격 태세 자세에서 시작해 그 자세로 끝나도록 짜여 있음 → 공격 길이 안에서는 태세를 멈춰 두 자세가 겹치지 않게
            boolean attacking = a.attackAnimationState().isStarted()
                    && a.attackAnimationState().getAccumulatedTime() < (long) (SoldierZombieAnimations.ATTACK.lengthInSeconds() * 1000F);
            if (!attacking) {
                this.animate(a.aggroAnimationState(), SoldierZombieAnimations.AGGRO, ageInTicks);
            }
            this.animate(a.attackAnimationState(), SoldierZombieAnimations.ATTACK, ageInTicks);
            this.animate(a.hurtAnimationState(), SoldierZombieAnimations.HURT, ageInTicks);
            this.animate(a.deathAnimationState(), SoldierZombieAnimations.DEATH, ageInTicks);
        }
        com.example.encroach.ai.feed.client.CorpseFeedClient.animate(this, entity, ageInTicks);   // 감염체 시체 먹기 모션
    }

    @Override
    public ModelPart root() {
        return this.root;
    }
}
