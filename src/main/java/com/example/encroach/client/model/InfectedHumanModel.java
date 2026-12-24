// 잠식(Encroach) 첫 몬스터 — 감염 인간(가칭) 모델
// 몬스터 담당 Claude 작성 · NeoForge 1.21.1 (Mojang 이름) · 바닐라 LayerDefinition 형식
// 이름 · 등록 ID · 패키지는 아직 정해지지 않음 → 아래 TODO 칸만 바꾸면 됨
// 박스 58개 · 파트 36개 · 텍스처 128x64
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
    private final ModelPart body_lower;
    private final ModelPart body_waist;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart left_arm;
    private final ModelPart left_arm_elbow;
    private final ModelPart left_arm_lower;
    private final ModelPart l_finger_0;
    private final ModelPart l_finger_0_claw;
    private final ModelPart l_finger_1;
    private final ModelPart l_finger_1_claw;
    private final ModelPart l_finger_2;
    private final ModelPart l_finger_2_claw;
    private final ModelPart right_arm;
    private final ModelPart right_arm_elbow;
    private final ModelPart right_arm_lower;
    private final ModelPart right_leg;
    private final ModelPart right_leg_knee;
    private final ModelPart right_leg_lower;
    private final ModelPart left_leg;
    private final ModelPart left_leg_knee;
    private final ModelPart left_leg_lower;

    public InfectedHumanModel(ModelPart root) {
        this.root = root.getChild("root");
        this.body_lower = this.root.getChild("body_lower");
        this.body_waist = this.root.getChild("body_lower").getChild("body_waist");
        this.body = this.root.getChild("body_lower").getChild("body");
        this.head = this.root.getChild("body_lower").getChild("body").getChild("head");
        this.jaw = this.root.getChild("body_lower").getChild("body").getChild("head").getChild("jaw");
        this.left_arm = this.root.getChild("body_lower").getChild("body").getChild("left_arm");
        this.left_arm_elbow = this.root.getChild("body_lower").getChild("body").getChild("left_arm").getChild("left_arm_elbow");
        this.left_arm_lower = this.root.getChild("body_lower").getChild("body").getChild("left_arm").getChild("left_arm_lower");
        this.l_finger_0 = this.root.getChild("body_lower").getChild("body").getChild("left_arm").getChild("left_arm_lower").getChild("l_finger_0");
        this.l_finger_0_claw = this.root.getChild("body_lower").getChild("body").getChild("left_arm").getChild("left_arm_lower").getChild("l_finger_0").getChild("l_finger_0_claw");
        this.l_finger_1 = this.root.getChild("body_lower").getChild("body").getChild("left_arm").getChild("left_arm_lower").getChild("l_finger_1");
        this.l_finger_1_claw = this.root.getChild("body_lower").getChild("body").getChild("left_arm").getChild("left_arm_lower").getChild("l_finger_1").getChild("l_finger_1_claw");
        this.l_finger_2 = this.root.getChild("body_lower").getChild("body").getChild("left_arm").getChild("left_arm_lower").getChild("l_finger_2");
        this.l_finger_2_claw = this.root.getChild("body_lower").getChild("body").getChild("left_arm").getChild("left_arm_lower").getChild("l_finger_2").getChild("l_finger_2_claw");
        this.right_arm = this.root.getChild("body_lower").getChild("body").getChild("right_arm");
        this.right_arm_elbow = this.root.getChild("body_lower").getChild("body").getChild("right_arm").getChild("right_arm_elbow");
        this.right_arm_lower = this.root.getChild("body_lower").getChild("body").getChild("right_arm").getChild("right_arm_lower");
        this.right_leg = this.root.getChild("right_leg");
        this.right_leg_knee = this.root.getChild("right_leg").getChild("right_leg_knee");
        this.right_leg_lower = this.root.getChild("right_leg").getChild("right_leg_lower");
        this.left_leg = this.root.getChild("left_leg");
        this.left_leg_knee = this.root.getChild("left_leg").getChild("left_leg_knee");
        this.left_leg_lower = this.root.getChild("left_leg").getChild("left_leg_lower");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition body_lower = root.addOrReplaceChild("body_lower", CubeListBuilder.create().texOffs(64, 0).addBox(-4.0F, -6.0F, -2.0F, 8.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(62, 31).addBox(-3.0F, -4.0F, -3.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -12.0F, 0.0F));
        PartDefinition body_waist = body_lower.addOrReplaceChild("body_waist", CubeListBuilder.create().texOffs(88, 0).addBox(-3.9F, -1.9F, -1.9F, 7.8F, 3.8F, 3.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, -0.0873F, 0.0F, -0.0349F));
        PartDefinition body = body_lower.addOrReplaceChild("body", CubeListBuilder.create().texOffs(88, 0).addBox(-4.0F, -6.0F, -2.0F, 8.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(98, 24).addBox(1.5F, -5.0F, -3.0F, 3.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(72, 24).addBox(-3.0F, -5.5F, 2.0F, 5.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(76, 36).addBox(1.5F, -5.5F, -2.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(70, 31).addBox(-4.0F, -5.0F, 1.5F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(44, 36).addBox(1.5F, -5.0F, 2.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, -0.1745F, 0.0F, -0.0698F));
        PartDefinition body_r3 = body.addOrReplaceChild("body_r3", CubeListBuilder.create().texOffs(0, 31).addBox(-1.5F, -1.0F, -1.0F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, -6.0F, 0.0F, 0.0F, -0.3491F, 0.0F));
        PartDefinition body_r5 = body.addOrReplaceChild("body_r5", CubeListBuilder.create().texOffs(64, 36).addBox(-0.5F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, -2.5F, -3.0F, 0.0F, 0.0F, 0.1745F));
        PartDefinition body_r6 = body.addOrReplaceChild("body_r6", CubeListBuilder.create().texOffs(70, 36).addBox(-0.5F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, -4.5F, -3.0F, 0.0F, 0.0F, -0.1745F));
        PartDefinition body_r8 = body.addOrReplaceChild("body_r8", CubeListBuilder.create().texOffs(78, 31).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -4.5F, 3.5F, -0.6109F, 0.0F, 0.0F));
        PartDefinition body_r9 = body.addOrReplaceChild("body_r9", CubeListBuilder.create().texOffs(32, 36).addBox(-1.0F, -0.5F, 0.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.5F, 3.5F, -0.3491F, 0.0F, 0.0F));
        PartDefinition body_r10 = body.addOrReplaceChild("body_r10", CubeListBuilder.create().texOffs(38, 36).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.0F, 3.5F, -0.1745F, 0.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(0, 24).addBox(-4.0F, -2.0F, -4.0F, 8.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(108, 24).addBox(-3.0F, -3.0F, -2.0F, 6.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(50, 36).addBox(-4.5F, -7.0F, -4.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(24, 36).addBox(1.0F, -9.0F, 1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(110, 31).addBox(3.5F, -4.0F, -3.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, -0.2793F, -0.1745F, 0.2094F));
        PartDefinition head_r3 = head.addOrReplaceChild("head_r3", CubeListBuilder.create().texOffs(12, 31).addBox(-2.0F, -1.0F, -2.0F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, -8.0F, 0.0F, 0.0F, -0.2618F, -0.1745F));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(48, 14).addBox(-3.5F, 0.0F, -6.5F, 7.0F, 2.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(28, 24).addBox(-3.5F, -1.0F, -6.5F, 7.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.0F, 2.0F, 0.5236F, 0.0F, 0.1047F));
        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(48, 0).addBox(-1.0F, -1.0F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(34, 31).addBox(2.0F, 3.0F, 0.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.0F, -4.0F, 0.0F, 0.3491F, 0.0F, 0.1396F));
        PartDefinition left_arm_r1 = left_arm.addOrReplaceChild("left_arm_r1", CubeListBuilder.create().texOffs(24, 31).addBox(-2.0F, -2.0F, -1.5F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, 1.0F, -1.0F, 0.2182F, 0.0F, 0.0F));
        PartDefinition left_arm_elbow = left_arm.addOrReplaceChild("left_arm_elbow", CubeListBuilder.create().texOffs(32, 0).addBox(-1.9F, -1.9F, -1.9F, 3.8F, 3.8F, 3.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, 6.0F, 0.0F, 0.2182F, 0.0F, -0.0524F));
        PartDefinition left_arm_lower = left_arm.addOrReplaceChild("left_arm_lower", CubeListBuilder.create().texOffs(32, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(86, 24).addBox(0.0F, 1.0F, -2.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(86, 31).addBox(-2.0F, 1.0F, 0.5F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(56, 36).addBox(-1.5F, 5.0F, -2.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(102, 31).addBox(0.5F, 5.0F, 0.5F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, 6.0F, 0.0F, 0.4363F, 0.0F, -0.1047F));
        PartDefinition left_arm_lower_r3 = left_arm_lower.addOrReplaceChild("left_arm_lower_r3", CubeListBuilder.create().texOffs(94, 31).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5F, 0.5F, 1.5F, 0.4363F, 0.3491F, 0.0F));
        PartDefinition l_finger_0 = left_arm_lower.addOrReplaceChild("l_finger_0", CubeListBuilder.create().texOffs(0, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.5F, 8.0F, -1.5F, -0.1745F, 0.0F, -0.1396F));
        PartDefinition l_finger_0_claw = l_finger_0.addOrReplaceChild("l_finger_0_claw", CubeListBuilder.create().texOffs(50, 31).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, -0.6109F, 0.0F, 0.0F));
        PartDefinition l_finger_1 = left_arm_lower.addOrReplaceChild("l_finger_1", CubeListBuilder.create().texOffs(4, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 8.0F, -1.5F, -0.1745F, 0.0F, 0.0F));
        PartDefinition l_finger_1_claw = l_finger_1.addOrReplaceChild("l_finger_1_claw", CubeListBuilder.create().texOffs(54, 31).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
        PartDefinition l_finger_2 = left_arm_lower.addOrReplaceChild("l_finger_2", CubeListBuilder.create().texOffs(8, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.5F, 8.0F, -1.0F, -0.1745F, 0.0F, 0.1745F));
        PartDefinition l_finger_2_claw = l_finger_2.addOrReplaceChild("l_finger_2_claw", CubeListBuilder.create().texOffs(58, 31).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, -0.5236F, 0.0F, 0.0F));
        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(112, 0).addBox(-3.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(116, 31).addBox(-3.5F, 2.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.0F, -4.0F, 0.0F, 0.1396F, 0.0F, -0.1047F));
        PartDefinition right_arm_elbow = right_arm.addOrReplaceChild("right_arm_elbow", CubeListBuilder.create().texOffs(0, 14).addBox(-1.9F, -1.9F, -1.9F, 3.8F, 3.8F, 3.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, 6.0F, 0.0F, 0.1047F, 0.0F, 0.0262F));
        PartDefinition right_arm_lower = right_arm.addOrReplaceChild("right_arm_lower", CubeListBuilder.create().texOffs(0, 14).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, 6.0F, 0.0F, 0.2094F, 0.0F, 0.0524F));
        PartDefinition right_arm_lower_r1 = right_arm_lower.addOrReplaceChild("right_arm_lower_r1", CubeListBuilder.create().texOffs(12, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, 6.0F, -1.5F, -0.1745F, 0.0F, 0.0F));
        PartDefinition right_arm_lower_r2 = right_arm_lower.addOrReplaceChild("right_arm_lower_r2", CubeListBuilder.create().texOffs(16, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5F, 6.0F, -1.5F, -0.3142F, 0.0F, 0.0F));
        PartDefinition right_arm_lower_r3 = right_arm_lower.addOrReplaceChild("right_arm_lower_r3", CubeListBuilder.create().texOffs(20, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.5F, 6.0F, 1.0F, -0.1047F, 0.0F, 0.0F));
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(16, 14).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(60, 36).addBox(-2.5F, 1.0F, 0.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, -12.0F, 0.0F, -0.1047F, 0.0F, 0.0F));
        PartDefinition right_leg_knee = right_leg.addOrReplaceChild("right_leg_knee", CubeListBuilder.create().texOffs(76, 14).addBox(-1.9F, -1.9F, -1.9F, 3.8F, 3.8F, 3.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.0349F, 0.0F, 0.0F));
        PartDefinition right_leg_lower = right_leg.addOrReplaceChild("right_leg_lower", CubeListBuilder.create().texOffs(76, 14).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(108, 14).addBox(-2.0F, 4.0F, -3.0F, 4.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.0698F, 0.0F, 0.0F));
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(32, 14).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(42, 31).addBox(1.0F, 1.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, -12.0F, 0.0F, 0.1047F, 0.0F, 0.0F));
        PartDefinition left_leg_knee = left_leg.addOrReplaceChild("left_leg_knee", CubeListBuilder.create().texOffs(92, 14).addBox(-1.9F, -1.9F, -1.9F, 3.8F, 3.8F, 3.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -0.0698F, 0.0F, 0.0F));
        PartDefinition left_leg_lower = left_leg.addOrReplaceChild("left_leg_lower", CubeListBuilder.create().texOffs(92, 14).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(54, 24).addBox(-2.0F, 4.0F, -3.0F, 4.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(122, 31).addBox(1.5F, 1.0F, 0.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -0.1396F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        // 시선: 바라보는 방향을 따라감, 기본 자세의 기울기에 더함 (SRP 0.016 rad/도 ≈ 92%)
        this.head.yRot += netHeadYaw * ((float) Math.PI / 180F) * 0.92F;
        this.head.xRot += headPitch * ((float) Math.PI / 180F) * 0.92F;
        // 걷기: 이동 속도(limbSwing)에 맞춰 재생. 쫓는 중(aggro)이면 흥분 걷기
        boolean aggro = entity instanceof InfectedHumanAnimated g && g.aggroAnimationState().isStarted();
        this.animateWalk(aggro ? InfectedHumanAnimations.WALK_AGGRO : InfectedHumanAnimations.WALK, limbSwing, limbSwingAmount, 2.0F, 2.5F);
        if (entity instanceof InfectedHumanAnimated a) {
            this.animate(a.idleAnimationState(), InfectedHumanAnimations.IDLE, ageInTicks);
            // 공격은 공격 태세 자세에서 시작해 그 자세로 끝나도록 짜여 있음 → 공격 길이 안에서는 태세를 멈춰 두 자세가 겹치지 않게
            boolean attacking = a.attackAnimationState().isStarted()
                    && a.attackAnimationState().getAccumulatedTime() < (long) (InfectedHumanAnimations.ATTACK.lengthInSeconds() * 1000F);
            if (!attacking) {
                this.animate(a.aggroAnimationState(), InfectedHumanAnimations.AGGRO, ageInTicks);
            }
            this.animate(a.attackAnimationState(), InfectedHumanAnimations.ATTACK, ageInTicks);
            this.animate(a.hurtAnimationState(), InfectedHumanAnimations.HURT, ageInTicks);
            this.animate(a.deathAnimationState(), InfectedHumanAnimations.DEATH, ageInTicks);
        }
        com.example.encroach.ai.feed.client.CorpseFeedClient.animate(this, entity, ageInTicks);   // 감염체 시체 먹기 모션
    }

    @Override
    public ModelPart root() {
        return this.root;
    }
}
