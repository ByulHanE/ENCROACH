// 잠식(Encroach) 지휘체(가칭) 모델 — 6발 긴 살덩어리 + 허리 아래가 파묻힌 고도 비만 사람 + 우리 몹 머리 다섯
// 몬스터 담당 Claude 작성 · NeoForge 1.21.1 (Mojang 이름) · 바닐라 LayerDefinition 형식
// 이름 · 등록 ID · 패키지는 아직 정해지지 않음 → 아래 TODO 칸만 바꾸면 됨
// 박스 122개 · 파트 49개 · 텍스처 256x128
package com.example.encroach.client.model;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class CommanderModel<T extends Entity> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "commander"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart leg_fr;
    private final ModelPart knee_fr;
    private final ModelPart shin_fr;
    private final ModelPart leg_mr;
    private final ModelPart knee_mr;
    private final ModelPart shin_mr;
    private final ModelPart leg_br;
    private final ModelPart knee_br;
    private final ModelPart shin_br;
    private final ModelPart leg_fl;
    private final ModelPart knee_fl;
    private final ModelPart shin_fl;
    private final ModelPart leg_ml;
    private final ModelPart knee_ml;
    private final ModelPart shin_ml;
    private final ModelPart leg_bl;
    private final ModelPart knee_bl;
    private final ModelPart shin_bl;
    private final ModelPart torso;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart right_arm;
    private final ModelPart right_elbow;
    private final ModelPart right_arm_lower;
    private final ModelPart left_arm;
    private final ModelPart left_elbow;
    private final ModelPart left_arm_lower;
    private final ModelPart belly_face;
    private final ModelPart belly_head;
    private final ModelPart belly_jaw;
    private final ModelPart shoulder_face;
    private final ModelPart shoulder_head;
    private final ModelPart shoulder_jaw;
    private final ModelPart side_face;
    private final ModelPart side_head;
    private final ModelPart side_jaw;
    private final ModelPart back_face;
    private final ModelPart back_head;
    private final ModelPart back_jaw;

    public CommanderModel(ModelPart root) {
        this.root = root.getChild("root");
        this.body = this.root.getChild("body");
        this.leg_fr = this.root.getChild("body").getChild("leg_fr");
        this.knee_fr = this.root.getChild("body").getChild("leg_fr").getChild("knee_fr");
        this.shin_fr = this.root.getChild("body").getChild("leg_fr").getChild("shin_fr");
        this.leg_mr = this.root.getChild("body").getChild("leg_mr");
        this.knee_mr = this.root.getChild("body").getChild("leg_mr").getChild("knee_mr");
        this.shin_mr = this.root.getChild("body").getChild("leg_mr").getChild("shin_mr");
        this.leg_br = this.root.getChild("body").getChild("leg_br");
        this.knee_br = this.root.getChild("body").getChild("leg_br").getChild("knee_br");
        this.shin_br = this.root.getChild("body").getChild("leg_br").getChild("shin_br");
        this.leg_fl = this.root.getChild("body").getChild("leg_fl");
        this.knee_fl = this.root.getChild("body").getChild("leg_fl").getChild("knee_fl");
        this.shin_fl = this.root.getChild("body").getChild("leg_fl").getChild("shin_fl");
        this.leg_ml = this.root.getChild("body").getChild("leg_ml");
        this.knee_ml = this.root.getChild("body").getChild("leg_ml").getChild("knee_ml");
        this.shin_ml = this.root.getChild("body").getChild("leg_ml").getChild("shin_ml");
        this.leg_bl = this.root.getChild("body").getChild("leg_bl");
        this.knee_bl = this.root.getChild("body").getChild("leg_bl").getChild("knee_bl");
        this.shin_bl = this.root.getChild("body").getChild("leg_bl").getChild("shin_bl");
        this.torso = this.root.getChild("body").getChild("torso");
        this.head = this.root.getChild("body").getChild("torso").getChild("head");
        this.jaw = this.root.getChild("body").getChild("torso").getChild("head").getChild("jaw");
        this.right_arm = this.root.getChild("body").getChild("torso").getChild("right_arm");
        this.right_elbow = this.root.getChild("body").getChild("torso").getChild("right_arm").getChild("right_elbow");
        this.right_arm_lower = this.root.getChild("body").getChild("torso").getChild("right_arm").getChild("right_arm_lower");
        this.left_arm = this.root.getChild("body").getChild("torso").getChild("left_arm");
        this.left_elbow = this.root.getChild("body").getChild("torso").getChild("left_arm").getChild("left_elbow");
        this.left_arm_lower = this.root.getChild("body").getChild("torso").getChild("left_arm").getChild("left_arm_lower");
        this.belly_face = this.root.getChild("body").getChild("torso").getChild("belly_face");
        this.belly_head = this.root.getChild("body").getChild("torso").getChild("belly_face").getChild("belly_head");
        this.belly_jaw = this.root.getChild("body").getChild("torso").getChild("belly_face").getChild("belly_head").getChild("belly_jaw");
        this.shoulder_face = this.root.getChild("body").getChild("torso").getChild("shoulder_face");
        this.shoulder_head = this.root.getChild("body").getChild("torso").getChild("shoulder_face").getChild("shoulder_head");
        this.shoulder_jaw = this.root.getChild("body").getChild("torso").getChild("shoulder_face").getChild("shoulder_head").getChild("shoulder_jaw");
        this.side_face = this.root.getChild("body").getChild("torso").getChild("side_face");
        this.side_head = this.root.getChild("body").getChild("torso").getChild("side_face").getChild("side_head");
        this.side_jaw = this.root.getChild("body").getChild("torso").getChild("side_face").getChild("side_head").getChild("side_jaw");
        this.back_face = this.root.getChild("body").getChild("torso").getChild("back_face");
        this.back_head = this.root.getChild("body").getChild("torso").getChild("back_face").getChild("back_head");
        this.back_jaw = this.root.getChild("body").getChild("torso").getChild("back_face").getChild("back_head").getChild("back_jaw");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(46, 28).addBox(-6.0F, -4.0F, -14.0F, 12.0F, 9.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(76, 0).addBox(-7.5F, -6.5F, -5.0F, 15.0F, 12.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(0, 28).addBox(-6.5F, -4.0F, 5.5F, 13.0F, 9.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(84, 75).addBox(-4.0F, -6.5F, -11.0F, 8.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(0, 75).addBox(-5.0F, -9.5F, -3.0F, 10.0F, 3.5F, 7.0F, new CubeDeformation(0.0F)).texOffs(140, 75).addBox(-3.5F, -6.5F, 8.0F, 7.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(120, 62).addBox(-9.5F, -3.0F, -2.0F, 3.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -13.52F, 0.0F));
        PartDefinition leg_fr = body.addOrReplaceChild("leg_fr", CubeListBuilder.create().texOffs(76, 47).addBox(-1.7F, -0.6F, -1.7F, 3.4F, 9.6F, 3.4F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.0F, 1.0F, -13.6F, 0.0F, 0.6981F, 2.0071F));
        PartDefinition knee_fr = leg_fr.addOrReplaceChild("knee_fr", CubeListBuilder.create().texOffs(244, 62).addBox(-1.3F, -1.3F, -1.3F, 2.6F, 2.6F, 2.6F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, -0.9163F));
        PartDefinition shin_fr = leg_fr.addOrReplaceChild("shin_fr", CubeListBuilder.create().texOffs(144, 0).addBox(-1.4F, -0.4F, -1.4F, 2.8F, 18.531F, 2.8F, new CubeDeformation(0.0F)).texOffs(154, 86).addBox(-1.6F, 17.731F, -2.3F, 3.2F, 1.2F, 4.2F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, -1.8326F));
        PartDefinition leg_mr = body.addOrReplaceChild("leg_mr", CubeListBuilder.create().texOffs(56, 62).addBox(-1.5F, -0.6F, -1.5F, 3.0F, 9.1F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-7.5F, 1.0F, 0.0F, 0.0F, 0.0F, 2.0071F));
        PartDefinition knee_mr = leg_mr.addOrReplaceChild("knee_mr", CubeListBuilder.create().texOffs(88, 94).addBox(-1.1F, -1.1F, -1.1F, 2.2F, 2.2F, 2.2F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 8.5F, 0.0F, 0.0F, 0.0F, -0.9163F));
        PartDefinition shin_mr = leg_mr.addOrReplaceChild("shin_mr", CubeListBuilder.create().texOffs(90, 28).addBox(-1.2F, -0.4F, -1.2F, 2.4F, 15.713F, 2.4F, new CubeDeformation(0.0F)).texOffs(32, 94).addBox(-1.4F, 14.913F, -2.1F, 2.8F, 1.2F, 3.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 8.5F, 0.0F, 0.0F, 0.0F, -1.8326F));
        PartDefinition leg_br = body.addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(92, 47).addBox(-1.9F, -0.6F, -1.9F, 3.8F, 9.6F, 3.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.5F, 1.0F, 15.0F, 0.0F, -0.6981F, 2.0071F));
        PartDefinition knee_br = leg_br.addOrReplaceChild("knee_br", CubeListBuilder.create().texOffs(46, 94).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, -0.9163F));
        PartDefinition shin_br = leg_br.addOrReplaceChild("shin_br", CubeListBuilder.create().texOffs(128, 0).addBox(-1.6F, -0.4F, -1.6F, 3.2F, 18.041F, 3.2F, new CubeDeformation(0.0F)).texOffs(172, 86).addBox(-1.8F, 17.241F, -2.5F, 3.6F, 1.2F, 4.6F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, -1.8326F));
        PartDefinition leg_fl = body.addOrReplaceChild("leg_fl", CubeListBuilder.create().texOffs(68, 62).addBox(-1.5F, -0.6F, -1.5F, 3.0F, 9.1F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(6.0F, 1.0F, -13.6F, 0.0F, -0.6981F, -2.0071F));
        PartDefinition knee_fl = leg_fl.addOrReplaceChild("knee_fl", CubeListBuilder.create().texOffs(100, 94).addBox(-1.1F, -1.1F, -1.1F, 2.2F, 2.2F, 2.2F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 8.5F, 0.0F, 0.0F, 0.0F, 0.9163F));
        PartDefinition shin_fl = leg_fl.addOrReplaceChild("shin_fl", CubeListBuilder.create().texOffs(156, 0).addBox(-1.2F, -0.4F, -1.2F, 2.4F, 18.47F, 2.4F, new CubeDeformation(0.0F)).texOffs(60, 94).addBox(-1.4F, 17.67F, -2.1F, 2.8F, 1.2F, 3.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 8.5F, 0.0F, 0.0F, 0.0F, 1.8326F));
        PartDefinition leg_ml = body.addOrReplaceChild("leg_ml", CubeListBuilder.create().texOffs(40, 62).addBox(-2.0F, -0.6F, -2.0F, 4.0F, 8.6F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(7.5F, 1.0F, 0.0F, 0.0F, 0.0F, -2.0071F));
        PartDefinition knee_ml = leg_ml.addOrReplaceChild("knee_ml", CubeListBuilder.create().texOffs(26, 86).addBox(-1.6F, -1.6F, -1.6F, 3.2F, 3.2F, 3.2F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, 0.9163F));
        PartDefinition shin_ml = leg_ml.addOrReplaceChild("shin_ml", CubeListBuilder.create().texOffs(236, 0).addBox(-1.7F, -0.4F, -1.7F, 3.4F, 15.411F, 3.4F, new CubeDeformation(0.0F)).texOffs(190, 86).addBox(-1.9F, 14.611F, -2.6F, 3.8F, 1.2F, 4.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, 1.8326F));
        PartDefinition leg_bl = body.addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(0, 47).addBox(-1.6F, -0.6F, -1.6F, 3.2F, 10.1F, 3.2F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(6.5F, 1.0F, 15.0F, 0.0F, 0.6981F, -2.0071F));
        PartDefinition knee_bl = leg_bl.addOrReplaceChild("knee_bl", CubeListBuilder.create().texOffs(112, 94).addBox(-1.2F, -1.2F, -1.2F, 2.4F, 2.4F, 2.4F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 9.5F, 0.0F, 0.0F, 0.0F, 0.9163F));
        PartDefinition shin_bl = leg_bl.addOrReplaceChild("shin_bl", CubeListBuilder.create().texOffs(168, 0).addBox(-1.3F, -0.4F, -1.3F, 2.6F, 18.604F, 2.6F, new CubeDeformation(0.0F)).texOffs(74, 94).addBox(-1.5F, 17.804F, -2.2F, 3.0F, 1.2F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 9.5F, 0.0F, 0.0F, 0.0F, 1.8326F));
        PartDefinition torso = body.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(0, 0).addBox(-10.5F, -10.0F, -9.5F, 21.0F, 10.5F, 17.0F, new CubeDeformation(0.0F)).texOffs(164, 47).addBox(-8.5F, -9.0F, -13.0F, 17.0F, 8.5F, 3.6F, new CubeDeformation(0.0F)).texOffs(166, 75).addBox(-6.0F, -7.5F, -14.6F, 12.0F, 6.0F, 1.8F, new CubeDeformation(0.0F)).texOffs(108, 47).addBox(-9.5F, -0.4F, -12.6F, 19.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(180, 0).addBox(10.4F, -8.5F, -7.0F, 1.8F, 8.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(208, 0).addBox(-12.2F, -8.5F, -7.0F, 1.8F, 8.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(198, 28).addBox(-6.6F, -14.2F, -5.0F, 13.2F, 4.6F, 10.0F, new CubeDeformation(0.0F)).texOffs(138, 62).addBox(-8.2F, -16.0F, -4.0F, 16.4F, 2.6F, 8.0F, new CubeDeformation(0.0F)).texOffs(34, 75).addBox(-4.2F, -17.8F, -3.6F, 8.4F, 2.0F, 7.2F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -7.0F, 4.0F));
        PartDefinition torso_r7 = torso.addOrReplaceChild("torso_r7", CubeListBuilder.create().texOffs(154, 94).addBox(-8.0F, 0.0F, -2.0F, 16.0F, 2.4F, 0.6F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -10.0F, -9.0F, 0.4189F, 0.0F, 0.0F));
        PartDefinition head = torso.addOrReplaceChild("head", CubeListBuilder.create().texOffs(16, 47).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(74, 86).addBox(-4.0F, -2.0F, -4.0F, 8.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(124, 94).addBox(-3.0F, -3.0F, -2.0F, 6.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(18, 100).addBox(-4.5F, -7.0F, -4.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(246, 94).addBox(1.0F, -9.0F, 1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(232, 94).addBox(3.5F, -4.0F, -3.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -15.6F, 0.0F, -0.4538F, -0.1745F, 0.1396F));
        PartDefinition head_r3 = head.addOrReplaceChild("head_r3", CubeListBuilder.create().texOffs(142, 94).addBox(-2.0F, -1.0F, -2.0F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, -8.0F, 0.0F, 0.0F, -0.2618F, -0.1745F));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(112, 75).addBox(-3.5F, 0.0F, -6.5F, 7.0F, 2.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(102, 86).addBox(-3.5F, -1.0F, -6.5F, 7.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.0F, 2.0F, 0.5236F, 0.0F, 0.1047F));
        PartDefinition right_arm = torso.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 62).addBox(-2.3F, -1.4F, -2.3F, 4.6F, 7.9F, 4.6F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-10.4F, -14.6F, -4.0F, -0.2793F, 0.0F, -0.5236F));
        PartDefinition right_elbow = right_arm.addOrReplaceChild("right_elbow", CubeListBuilder.create().texOffs(42, 86).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 6.5F, 0.0F, -0.2618F, 0.0F, 0.0F));
        PartDefinition right_arm_lower = right_arm.addOrReplaceChild("right_arm_lower", CubeListBuilder.create().texOffs(80, 62).addBox(-2.1F, 0.0F, -2.1F, 4.2F, 6.5F, 4.2F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 6.5F, 0.0F, -0.5236F, 0.0F, 0.0F));
        PartDefinition left_arm = torso.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(20, 62).addBox(-2.3F, -1.4F, -2.3F, 4.6F, 7.9F, 4.6F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(10.4F, -14.6F, -4.0F, -0.384F, 0.0F, 0.5585F));
        PartDefinition left_elbow = left_arm.addOrReplaceChild("left_elbow", CubeListBuilder.create().texOffs(58, 86).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 6.5F, 0.0F, -0.2094F, 0.0F, 0.0F));
        PartDefinition left_arm_lower = left_arm.addOrReplaceChild("left_arm_lower", CubeListBuilder.create().texOffs(100, 62).addBox(-2.1F, 0.0F, -2.1F, 4.2F, 6.5F, 4.2F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 6.5F, 0.0F, -0.4189F, 0.0F, 0.0F));
        PartDefinition belly_face = torso.addOrReplaceChild("belly_face", CubeListBuilder.create(), PartPose.offset(0.0F, -4.6F, -16.2F));
        PartDefinition belly_head = belly_face.addOrReplaceChild("belly_head", CubeListBuilder.create().texOffs(102, 28).addBox(-4.0F, -9.6F, -4.6F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(246, 28).addBox(-1.0F, -2.6F, -6.6F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(208, 86).addBox(-4.0F, -1.7F, -0.4F, 8.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(30, 100).addBox(2.6F, -1.6F, -4.5F, 1.0F, 1.4F, 1.0F, new CubeDeformation(0.0F)).texOffs(34, 100).addBox(1.3F, -1.6F, -4.5F, 1.0F, 1.1F, 1.0F, new CubeDeformation(0.0F)).texOffs(38, 100).addBox(-2.3F, -1.6F, -4.5F, 1.0F, 1.2F, 1.0F, new CubeDeformation(0.0F)).texOffs(42, 100).addBox(-3.6F, -1.6F, -4.5F, 1.0F, 1.5F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 5.6F, 4.6F));
        PartDefinition belly_head_r2 = belly_head.addOrReplaceChild("belly_head_r2", CubeListBuilder.create().texOffs(94, 100).addBox(-3.2F, -0.6F, -0.5F, 6.4F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -5.6F, -4.7F, 0.0F, 0.0F, 0.1047F));
        PartDefinition belly_jaw = belly_head.addOrReplaceChild("belly_jaw", CubeListBuilder.create().texOffs(194, 75).addBox(-3.5F, 0.0F, -5.0F, 7.0F, 2.0F, 5.2F, new CubeDeformation(0.0F)).texOffs(46, 100).addBox(2.4F, -1.2F, -5.4F, 1.0F, 1.2F, 1.0F, new CubeDeformation(0.0F)).texOffs(50, 100).addBox(1.1F, -1.2F, -5.4F, 1.0F, 1.2F, 1.0F, new CubeDeformation(0.0F)).texOffs(54, 100).addBox(-2.1F, -1.2F, -5.4F, 1.0F, 1.2F, 1.0F, new CubeDeformation(0.0F)).texOffs(58, 100).addBox(-3.4F, -1.2F, -5.4F, 1.0F, 1.2F, 1.0F, new CubeDeformation(0.0F)).texOffs(62, 100).addBox(3.4F, -1.2F, -4.0F, 1.0F, 1.2F, 1.0F, new CubeDeformation(0.0F)).texOffs(66, 100).addBox(-4.4F, -1.2F, -4.0F, 1.0F, 1.2F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.2F, 0.2F, 0.5236F, 0.0F, 0.0F));
        PartDefinition shoulder_face = torso.addOrReplaceChild("shoulder_face", CubeListBuilder.create(), PartPose.offsetAndRotation(11.6F, -16.2F, 0.2F, 0.0F, -1.5708F, 0.3142F));
        PartDefinition shoulder_head = shoulder_face.addOrReplaceChild("shoulder_head", CubeListBuilder.create().texOffs(134, 28).addBox(-4.0F, -7.3F, -4.2F, 8.0F, 7.1F, 8.0F, new CubeDeformation(0.0F)).texOffs(246, 75).addBox(-1.0F, -2.0F, -5.8F, 2.0F, 3.0F, 1.6F, new CubeDeformation(0.0F)).texOffs(232, 86).addBox(-4.0F, -0.4F, -0.2F, 8.0F, 1.8F, 4.0F, new CubeDeformation(0.0F)).texOffs(206, 47).addBox(-4.6F, -8.7F, -4.8F, 9.2F, 2.2F, 9.2F, new CubeDeformation(0.0F)).texOffs(188, 62).addBox(-5.0F, -6.7F, -5.2F, 10.0F, 1.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(228, 62).addBox(-5.0F, -5.8F, -3.6F, 0.9F, 2.8F, 6.6F, new CubeDeformation(0.0F)).texOffs(68, 75).addBox(4.1F, -5.8F, -3.6F, 0.9F, 2.8F, 6.6F, new CubeDeformation(0.0F)).texOffs(188, 94).addBox(-4.2F, -5.7F, 3.8F, 8.4F, 2.9F, 0.85F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 3.75F, 4.2F));
        PartDefinition shoulder_head_r8 = shoulder_head.addOrReplaceChild("shoulder_head_r8", CubeListBuilder.create().texOffs(252, 0).addBox(-0.2F, 0.0F, -0.3F, 0.4F, 2.8F, 0.6F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.1F, -3.2F, -1.7F, 0.0F, 0.0F, -0.2094F));
        PartDefinition shoulder_jaw = shoulder_head.addOrReplaceChild("shoulder_jaw", CubeListBuilder.create().texOffs(128, 86).addBox(-3.6F, -0.2F, -5.0F, 7.2F, 1.8F, 5.0F, new CubeDeformation(0.0F)).texOffs(110, 100).addBox(2.0F, -1.1F, -5.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(114, 100).addBox(0.6F, -1.1F, -5.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(118, 100).addBox(-1.6F, -1.1F, -5.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(122, 100).addBox(-3.0F, -1.1F, -5.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(126, 100).addBox(2.9F, -1.1F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(130, 100).addBox(-3.9F, -1.1F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(134, 100).addBox(-0.5F, -1.1F, -5.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -0.2F, 0.2F, 0.2443F, 0.0F, 0.0F));
        PartDefinition side_face = torso.addOrReplaceChild("side_face", CubeListBuilder.create(), PartPose.offsetAndRotation(-13.8F, -4.4F, -1.0F, 0.0F, 1.5708F, 0.1047F));
        PartDefinition side_head = side_face.addOrReplaceChild("side_head", CubeListBuilder.create().texOffs(48, 47).addBox(-4.0F, -5.0F, -6.0F, 8.0F, 8.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(208, 94).addBox(-3.0F, -0.5F, -7.0F, 6.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(138, 100).addBox(2.5F, 2.8F, -5.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(142, 100).addBox(1.0F, 2.8F, -5.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(146, 100).addBox(-0.5F, 2.8F, -5.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(150, 100).addBox(-2.0F, 2.8F, -5.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(154, 100).addBox(-3.5F, 2.8F, -5.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 100).addBox(-3.7F, -2.6F, -6.2F, 7.4F, 1.8F, 0.8F, new CubeDeformation(0.0F)).texOffs(246, 47).addBox(1.0F, -4.0F, -7.5F, 3.0F, 3.0F, 1.5F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 1.0F, 6.0F));
        PartDefinition side_head_r2 = side_head.addOrReplaceChild("side_head_r2", CubeListBuilder.create().texOffs(238, 94).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.5F, -3.0F, -2.5F, 0.0F, 0.0F, 0.4363F));
        PartDefinition side_head_r3 = side_head.addOrReplaceChild("side_head_r3", CubeListBuilder.create().texOffs(242, 94).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.5F, -3.0F, -2.5F, 0.0F, 0.0F, -0.4363F));
        PartDefinition side_head_r4 = side_head.addOrReplaceChild("side_head_r4", CubeListBuilder.create().texOffs(0, 94).addBox(-2.5F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 3.5F, -2.5F, 0.4363F, 0.0F, 0.0F));
        PartDefinition side_jaw = side_head.addOrReplaceChild("side_jaw", CubeListBuilder.create().texOffs(220, 75).addBox(-3.5F, 0.0F, -5.5F, 7.0F, 2.0F, 5.5F, new CubeDeformation(0.0F)).texOffs(158, 100).addBox(2.4F, -1.0F, -5.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(70, 100).addBox(1.0F, -1.4F, -5.5F, 1.0F, 1.4F, 1.0F, new CubeDeformation(0.0F)).texOffs(162, 100).addBox(-0.5F, -1.0F, -5.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(74, 100).addBox(-2.0F, -1.4F, -5.5F, 1.0F, 1.4F, 1.0F, new CubeDeformation(0.0F)).texOffs(166, 100).addBox(-3.4F, -1.0F, -5.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(78, 100).addBox(2.5F, -1.4F, -3.5F, 1.0F, 1.4F, 1.0F, new CubeDeformation(0.0F)).texOffs(170, 100).addBox(-3.5F, -1.0F, -3.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(174, 100).addBox(-3.4F, 1.8F, -5.1F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.5F, -0.5F, 0.384F, 0.0F, 0.0F));
        PartDefinition back_face = torso.addOrReplaceChild("back_face", CubeListBuilder.create(), PartPose.offsetAndRotation(1.8F, -5.0F, 9.1F, 0.0F, -3.1416F, 0.1396F));
        PartDefinition back_head = back_face.addOrReplaceChild("back_head", CubeListBuilder.create().texOffs(166, 28).addBox(-4.0F, -5.0F, -8.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(222, 94).addBox(-2.0F, -0.5F, -9.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(24, 100).addBox(1.5F, -2.2F, -8.8F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 1.0F, 8.0F));
        PartDefinition back_head_r3 = back_head.addOrReplaceChild("back_head_r3", CubeListBuilder.create().texOffs(16, 94).addBox(-2.5F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 3.0F, -3.0F, 0.4363F, 0.0F, 0.0F));
        PartDefinition back_jaw = back_head.addOrReplaceChild("back_jaw", CubeListBuilder.create().texOffs(0, 86).addBox(-3.5F, 0.0F, -6.0F, 7.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(178, 100).addBox(2.4F, -1.0F, -6.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(82, 100).addBox(1.0F, -1.4F, -6.0F, 1.0F, 1.4F, 1.0F, new CubeDeformation(0.0F)).texOffs(182, 100).addBox(-0.5F, -1.0F, -6.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(86, 100).addBox(-2.0F, -1.4F, -6.0F, 1.0F, 1.4F, 1.0F, new CubeDeformation(0.0F)).texOffs(186, 100).addBox(-3.4F, -1.0F, -6.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(90, 100).addBox(2.5F, -1.4F, -4.3F, 1.0F, 1.4F, 1.0F, new CubeDeformation(0.0F)).texOffs(190, 100).addBox(-3.5F, -1.0F, -4.3F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(194, 100).addBox(-3.4F, 1.8F, -5.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 3.0F, -1.5F, 0.4887F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 256, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        // 시선: 맨 위 감염 인간 머리가 바라보는 방향을 따라감(기본 기울기에 더함)
        this.head.yRot += netHeadYaw * ((float) Math.PI / 180F) * 0.6F;
        this.head.xRot += headPitch * ((float) Math.PI / 180F) * 0.6F;
        if (entity instanceof CommanderAnimated a) {
            boolean roaring = a.roarAnimationState().isStarted()
                    && a.roarAnimationState().getAccumulatedTime() < (long) (CommanderAnimations.ROAR.lengthInSeconds() * 1000F);
            boolean aggro = a.aggroAnimationState().isStarted();
            // 걷기: 이동 속도(limbSwing)에 맞춰 재생. 쫓는 중(aggro)이면 흥분 걷기. 포효 중엔 멈춤(다리가 포효 자세를 씀)
            if (!roaring) this.animateWalk(aggro ? CommanderAnimations.WALK_AGGRO : CommanderAnimations.WALK, limbSwing, limbSwingAmount, 2.0F, 2.5F);
            this.animate(a.idleAnimationState(), CommanderAnimations.IDLE, ageInTicks);
            // 공격은 공격 태세 자세에서 시작해 그 자세로 끝나도록 짜여 있음 → 공격 · 포효 길이 안에서는 태세를 멈춰 두 자세가 겹치지 않게
            boolean attacking = a.attackAnimationState().isStarted()
                    && a.attackAnimationState().getAccumulatedTime() < (long) (CommanderAnimations.ATTACK.lengthInSeconds() * 1000F);
            if (!attacking && !roaring) this.animate(a.aggroAnimationState(), CommanderAnimations.AGGRO, ageInTicks);
            this.animate(a.attackAnimationState(), CommanderAnimations.ATTACK, ageInTicks);
            this.animate(a.roarAnimationState(), CommanderAnimations.ROAR, ageInTicks);
            this.animate(a.hurtAnimationState(), CommanderAnimations.HURT, ageInTicks);
            this.animate(a.deathAnimationState(), CommanderAnimations.DEATH, ageInTicks);
        }
    }

    @Override
    public ModelPart root() {
        return this.root;
    }
}
