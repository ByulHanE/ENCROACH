package com.example.encroach.client.model;

import com.example.encroach.entity.infected.land.BilePorterEntity;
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
 * 담즙 짐꾼 (bile_porter) 모델 v2 — 사용자가 전달한 모델 파일(bile_porter.bbmodel / BilePorterModel.java)의 큐브·뼈·기본 자세를 그대로 씀.
 * createBodyLayer() 는 전달받은 그대로 (텍스처 128x128). 아래 setupAnim 만 프롬프트대로 새로 작성 (기본 자세에 더하는 방식):
 *  - 걷기: 이동 거리 기준, 좌우 반대 박자, 다리는 IK 로 디딘 발이 땅에 붙음(미끄러짐 없음), 골반은 디딤마다 아래로만 1.5px · 좌우 ±5°,
 *          가슴 ±4°, 지게·방광 3~4틱 늦게, 오른팔 반대 박자 ±10°, 머리 끄덕 ±2°. 짐 내린 뒤엔 상체를 세우고 보폭·발 들기·팔 휘두름 크게
 *  - 대기: 30틱 숨, 방광 30/22/26틱 출렁, 80틱 끈 고쳐 잡기, 200틱 지게 추스르기
 *  - 스킬: 담즙 손바닥 · 담즙 분사 · 방광 투척 · 지게 들이받기 · 보급 · 짐 내리기 · 맨손 연타 / 피격 · 사망 2종
 */
public class BilePorterModel extends HierarchicalModel<BilePorterEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "bile_porter"), "main");
    private final ModelPart root;
    private final ModelPart right_thigh;
    private final ModelPart right_shin;
    private final ModelPart right_foot;
    private final ModelPart left_thigh;
    private final ModelPart left_shin;
    private final ModelPart left_foot;
    private final ModelPart pelvis;
    private final ModelPart waist;
    private final ModelPart chest;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart tube_a4;
    private final ModelPart tube_a5;
    private final ModelPart stub_1;
    private final ModelPart stub_2;
    private final ModelPart right_upper_arm;
    private final ModelPart right_forearm;
    private final ModelPart right_hand;
    private final ModelPart right_fingers;
    private final ModelPart tube_b4;
    private final ModelPart tube_b5;
    private final ModelPart tube_b6;
    private final ModelPart left_upper_arm;
    private final ModelPart left_forearm;
    private final ModelPart left_hand;
    private final ModelPart left_bent_fingers;
    private final ModelPart frame;
    private final ModelPart bladder_main;
    private final ModelPart bladder_right;
    private final ModelPart bladder_left;
    private final ModelPart tube_a1;
    private final ModelPart tube_b1;
    private final ModelPart pole_r;
    private final ModelPart pole_l;
    private final ModelPart strap_r_1;
    private final ModelPart strap_r_2;
    private final ModelPart strap_l_1;
    private final ModelPart strap_l_2;
    private final ModelPart tube_a2;
    private final ModelPart tube_a3;
    private final ModelPart tube_b2;
    private final ModelPart tube_b3;
    private final ModelPart strap_r_3;
    private final ModelPart strap_l_3;
    private final ModelPart strap_w_1;
    private final ModelPart strap_w_2;
    private final ModelPart strap_w_3;
    private final ModelPart strap_b_1;
    private final ModelPart strap_b_2;
    private final ModelPart strap_b_3;

    public BilePorterModel(ModelPart root) {
        this.root = root;
        this.right_thigh = root.getChild("right_thigh");
        this.right_shin = this.right_thigh.getChild("right_shin");
        this.right_foot = this.right_shin.getChild("right_foot");
        this.left_thigh = root.getChild("left_thigh");
        this.left_shin = this.left_thigh.getChild("left_shin");
        this.left_foot = this.left_shin.getChild("left_foot");
        this.pelvis = root.getChild("pelvis");
        this.waist = this.pelvis.getChild("waist");
        this.chest = this.waist.getChild("chest");
        this.neck = this.chest.getChild("neck");
        this.head = this.neck.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.tube_a4 = this.head.getChild("tube_a4");
        this.tube_a5 = this.head.getChild("tube_a5");
        this.stub_1 = this.head.getChild("stub_1");
        this.stub_2 = this.head.getChild("stub_2");
        this.right_upper_arm = this.chest.getChild("right_upper_arm");
        this.right_forearm = this.right_upper_arm.getChild("right_forearm");
        this.right_hand = this.right_forearm.getChild("right_hand");
        this.right_fingers = this.right_hand.getChild("right_fingers");
        this.tube_b4 = this.right_hand.getChild("tube_b4");
        this.tube_b5 = this.right_hand.getChild("tube_b5");
        this.tube_b6 = this.right_hand.getChild("tube_b6");
        this.left_upper_arm = this.chest.getChild("left_upper_arm");
        this.left_forearm = this.left_upper_arm.getChild("left_forearm");
        this.left_hand = this.left_forearm.getChild("left_hand");
        this.left_bent_fingers = this.left_hand.getChild("left_bent_fingers");
        this.frame = this.chest.getChild("frame");
        this.bladder_main = this.frame.getChild("bladder_main");
        this.bladder_right = this.frame.getChild("bladder_right");
        this.bladder_left = this.frame.getChild("bladder_left");
        this.tube_a1 = this.frame.getChild("tube_a1");
        this.tube_b1 = this.frame.getChild("tube_b1");
        this.pole_r = this.frame.getChild("pole_r");
        this.pole_l = this.frame.getChild("pole_l");
        this.strap_r_1 = this.chest.getChild("strap_r_1");
        this.strap_r_2 = this.chest.getChild("strap_r_2");
        this.strap_l_1 = this.chest.getChild("strap_l_1");
        this.strap_l_2 = this.chest.getChild("strap_l_2");
        this.tube_a2 = this.chest.getChild("tube_a2");
        this.tube_a3 = this.chest.getChild("tube_a3");
        this.tube_b2 = this.chest.getChild("tube_b2");
        this.tube_b3 = this.chest.getChild("tube_b3");
        this.strap_r_3 = this.waist.getChild("strap_r_3");
        this.strap_l_3 = this.waist.getChild("strap_l_3");
        this.strap_w_1 = this.pelvis.getChild("strap_w_1");
        this.strap_w_2 = this.pelvis.getChild("strap_w_2");
        this.strap_w_3 = this.pelvis.getChild("strap_w_3");
        this.strap_b_1 = this.pelvis.getChild("strap_b_1");
        this.strap_b_2 = this.pelvis.getChild("strap_b_2");
        this.strap_b_3 = this.pelvis.getChild("strap_b_3");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition right_thigh = partdefinition.addOrReplaceChild("right_thigh", CubeListBuilder.create()
                .texOffs(94, 31).addBox(-2F, 0F, -2F, 4F, 6F, 4F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(-2F, 11F, 0F, -0.4363F, 0F, 0F));
        PartDefinition right_shin = right_thigh.addOrReplaceChild("right_shin", CubeListBuilder.create()
                .texOffs(20, 44).addBox(-2F, 0F, -2F, 4F, 5F, 4F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, 6F, 0F, 0.7854F, 0F, 0F));
        PartDefinition right_foot = right_shin.addOrReplaceChild("right_foot", CubeListBuilder.create()
                .texOffs(68, 54).addBox(-2F, 0F, -3F, 4F, 2F, 5F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, 5F, 0F, -0.3491F, 0F, 0F));
        PartDefinition left_thigh = partdefinition.addOrReplaceChild("left_thigh", CubeListBuilder.create()
                .texOffs(110, 31).addBox(-2F, 0F, -2F, 4F, 6F, 4F, new CubeDeformation(0F))
                .texOffs(106, 82).addBox(-1F, 4F, -3F, 2F, 2F, 1F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(2F, 11F, 0F, -0.5411F, 0F, 0F));
        PartDefinition left_shin = left_thigh.addOrReplaceChild("left_shin", CubeListBuilder.create()
                .texOffs(36, 44).addBox(-2F, 0F, -2F, 4F, 5F, 4F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, 6F, 0F, 0.9076F, 0F, 0F));
        PartDefinition left_foot = left_shin.addOrReplaceChild("left_foot", CubeListBuilder.create()
                .texOffs(86, 54).addBox(-2F, 0F, -3F, 4F, 2F, 5F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, 5F, 0F, -0.3665F, 0F, 0F));
        PartDefinition pelvis = partdefinition.addOrReplaceChild("pelvis", CubeListBuilder.create()
                .texOffs(104, 54).addBox(-4F, -3F, -2F, 8F, 3F, 4F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, 11F, 0F, 0.0873F, 0F, 0F));
        PartDefinition waist = pelvis.addOrReplaceChild("waist", CubeListBuilder.create()
                .texOffs(16, 54).addBox(-4F, -4F, -2F, 8F, 4F, 4F, new CubeDeformation(0F))
                .texOffs(46, 87).addBox(1F, -4F, -3F, 2F, 1F, 1F, new CubeDeformation(0F))
                .texOffs(16, 82).addBox(-1F, -3.5F, -3.4F, 2F, 2F, 2F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, -3F, 0F, 0.2094F, 0F, 0F));
        PartDefinition chest = waist.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(52, 44).addBox(-4F, -5F, -2F, 8F, 5F, 4F, new CubeDeformation(0F))
                .texOffs(52, 87).addBox(-3F, -3F, -3F, 2F, 1F, 1F, new CubeDeformation(0F))
                .texOffs(58, 87).addBox(1F, -3F, -3F, 2F, 1F, 1F, new CubeDeformation(0F))
                .texOffs(64, 87).addBox(-3F, -1.6F, -3F, 2F, 1F, 1F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, -4F, 0F, 0.2269F, 0F, 0F));
        PartDefinition neck = chest.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(0, 70).addBox(-2F, -2F, -2F, 4F, 2F, 4F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, -5F, 0F, -0.2094F, 0F, 0F));
        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 31).addBox(-4F, -8F, -4F, 8F, 5F, 8F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, -2F, 0F, -0.4189F, 0F, 0F));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(62, 31).addBox(-4F, 0F, -8F, 8F, 3F, 8F, new CubeDeformation(0F))
                .texOffs(70, 87).addBox(0F, 3F, -8.6F, 1F, 1F, 1F, new CubeDeformation(0F))
                .texOffs(74, 87).addBox(-1F, 4F, -8.4F, 1F, 1F, 1F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, -3F, 4F, 0.4538F, 0F, 0F));
        PartDefinition tube_a4 = head.addOrReplaceChild("tube_a4", CubeListBuilder.create()
                .texOffs(112, 82).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(2.6F, -0.4F, -3.6F, 0.9505F, -2.4981F, 0F));
        PartDefinition tube_a5 = head.addOrReplaceChild("tube_a5", CubeListBuilder.create()
                .texOffs(78, 87).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(2F, -1.8F, -4.4F, 0.9275F, -1.8158F, 0F));
        PartDefinition stub_1 = head.addOrReplaceChild("stub_1", CubeListBuilder.create()
                .texOffs(118, 82).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(-2.2F, -8F, -0.6F, 1.1503F, -0.4636F, 0F));
        PartDefinition stub_2 = head.addOrReplaceChild("stub_2", CubeListBuilder.create()
                .texOffs(0, 87).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(-2.6F, -10F, 0.2F, 0.941F, -0.5404F, 0F));
        PartDefinition right_upper_arm = chest.addOrReplaceChild("right_upper_arm", CubeListBuilder.create()
                .texOffs(76, 44).addBox(-2F, 0F, -2F, 4F, 5F, 4F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(-6F, -4F, 0F, -0.6632F, 0F, -0.0524F));
        PartDefinition right_forearm = right_upper_arm.addOrReplaceChild("right_forearm", CubeListBuilder.create()
                .texOffs(92, 44).addBox(-2F, 0F, -2F, 4F, 5F, 4F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, 5F, 0F, -0.1745F, 0F, 0F));
        PartDefinition right_hand = right_forearm.addOrReplaceChild("right_hand", CubeListBuilder.create()
                .texOffs(16, 70).addBox(-2F, 0F, -2F, 4F, 2F, 4F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, 5F, 0F, -0.0698F, 0F, 0F));
        PartDefinition right_fingers = right_hand.addOrReplaceChild("right_fingers", CubeListBuilder.create()
                .texOffs(24, 82).addBox(-2F, 0F, -1F, 4F, 2F, 2F, new CubeDeformation(0F))
                .texOffs(82, 87).addBox(0F, 2.2F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, 2F, -1F, -0.2793F, 0F, 0F));
        PartDefinition tube_b4 = right_hand.addOrReplaceChild("tube_b4", CubeListBuilder.create()
                .texOffs(86, 87).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, -1F, 2.5F, -1.4995F, 0F, 0F));
        PartDefinition tube_b5 = right_hand.addOrReplaceChild("tube_b5", CubeListBuilder.create()
                .texOffs(90, 87).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, 0.4F, 2.6F, -0.9687F, 2.8966F, 0F));
        PartDefinition tube_b6 = right_hand.addOrReplaceChild("tube_b6", CubeListBuilder.create()
                .texOffs(6, 87).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0.2F, 1.6F, 1.8F, -0.629F, 2.8966F, 0F));
        PartDefinition left_upper_arm = chest.addOrReplaceChild("left_upper_arm", CubeListBuilder.create()
                .texOffs(108, 44).addBox(-2F, 0F, -2F, 4F, 5F, 4F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(6F, -4F, 0F, -0.7679F, 0F, 0.1047F));
        PartDefinition left_forearm = left_upper_arm.addOrReplaceChild("left_forearm", CubeListBuilder.create()
                .texOffs(0, 54).addBox(-2F, 0F, -2F, 4F, 5F, 4F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, 5F, 0F, -1.6755F, 0.4887F, 0F));
        PartDefinition left_hand = left_forearm.addOrReplaceChild("left_hand", CubeListBuilder.create()
                .texOffs(32, 70).addBox(-2F, 0F, -2F, 4F, 2F, 4F, new CubeDeformation(0F))
                .texOffs(12, 87).addBox(-2F, 2F, -2F, 2F, 2F, 1F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, 5F, 0F, -0.1745F, 0F, 0F));
        PartDefinition left_bent_fingers = left_hand.addOrReplaceChild("left_bent_fingers", CubeListBuilder.create()
                .texOffs(18, 87).addBox(-1F, 0F, -1F, 2F, 2F, 1F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(1F, 2F, -1F, -1.0472F, 0F, 0F));
        PartDefinition frame = chest.addOrReplaceChild("frame", CubeListBuilder.create()
                .texOffs(94, 87).addBox(-4F, 5F, 0F, 8F, 1F, 1F, new CubeDeformation(0F))
                .texOffs(112, 87).addBox(-3.5F, -5F, 0F, 7F, 1F, 1F, new CubeDeformation(0F))
                .texOffs(0, 90).addBox(-3F, -15F, 0F, 6F, 1F, 1F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, -4F, 3F, 0F, 0F, 0F));
        PartDefinition bladder_main = frame.addOrReplaceChild("bladder_main", CubeListBuilder.create()
                .texOffs(84, 76).addBox(-3F, 6F, -2F, 6F, 1F, 4F, new CubeDeformation(0F))
                .texOffs(40, 54).addBox(-4F, 4F, -3F, 8F, 2F, 6F, new CubeDeformation(0F))
                .texOffs(32, 31).addBox(-4F, -2F, -3.5F, 8F, 6F, 7F, new CubeDeformation(0F))
                .texOffs(0, 63).addBox(-4F, -3F, -3F, 8F, 1F, 6F, new CubeDeformation(0F))
                .texOffs(48, 70).addBox(-3F, -4F, -2.5F, 6F, 1F, 5F, new CubeDeformation(0F))
                .texOffs(36, 82).addBox(-2F, -5F, -1.5F, 4F, 1F, 3F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0F, -4F, 4.5F, 0F, 0F, 0F));
        PartDefinition bladder_right = frame.addOrReplaceChild("bladder_right", CubeListBuilder.create()
                .texOffs(14, 90).addBox(-0.5F, 3.4F, 0F, 1F, 1F, 1F, new CubeDeformation(0F))
                .texOffs(50, 82).addBox(-1.5F, 3F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0F))
                .texOffs(70, 70).addBox(-2.5F, 1F, -2F, 5F, 2F, 4F, new CubeDeformation(0F))
                .texOffs(28, 63).addBox(-2.5F, -1F, -2.5F, 5F, 2F, 5F, new CubeDeformation(0F))
                .texOffs(104, 76).addBox(-2F, -2F, -2F, 4F, 1F, 4F, new CubeDeformation(0F))
                .texOffs(24, 87).addBox(-1F, -3F, -1F, 2F, 1F, 2F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(-4.5F, 7F, 3.5F, 0F, 0F, 0F));
        PartDefinition bladder_left = frame.addOrReplaceChild("bladder_left", CubeListBuilder.create()
                .texOffs(18, 90).addBox(-0.5F, 3.6F, 0F, 1F, 1F, 1F, new CubeDeformation(0F))
                .texOffs(62, 82).addBox(-1.5F, 3F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0F))
                .texOffs(88, 70).addBox(-2.5F, 1F, -2F, 5F, 2F, 4F, new CubeDeformation(0F))
                .texOffs(48, 63).addBox(-2.5F, -1F, -2.5F, 5F, 2F, 5F, new CubeDeformation(0F))
                .texOffs(0, 82).addBox(-2F, -2F, -2F, 4F, 1F, 4F, new CubeDeformation(0F))
                .texOffs(32, 87).addBox(-1F, -3F, -1F, 2F, 1F, 2F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(4.5F, 7F, 3.5F, 0F, 0F, 0F));
        PartDefinition tube_a1 = frame.addOrReplaceChild("tube_a1", CubeListBuilder.create()
                .texOffs(106, 70).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(1F, -9.4F, 4.5F, -0.7125F, 2.6666F, 0F));
        PartDefinition tube_b1 = frame.addOrReplaceChild("tube_b1", CubeListBuilder.create()
                .texOffs(0, 76).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(-1F, -9.4F, 4.5F, -0.7007F, -2.6224F, 0F));
        PartDefinition pole_r = frame.addOrReplaceChild("pole_r", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 30F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(-4.4F, 11F, 0.4F, 1.5175F, 1.5708F, 0F));
        PartDefinition pole_l = frame.addOrReplaceChild("pole_l", CubeListBuilder.create()
                .texOffs(62, 0).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 30F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(4.4F, 11F, 0.4F, 1.5175F, -1.5708F, 0F));
        PartDefinition strap_r_1 = chest.addOrReplaceChild("strap_r_1", CubeListBuilder.create()
                .texOffs(68, 63).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(-3.6F, -5.4F, 3F, 0.0357F, -3.1237F, 0F));
        PartDefinition strap_r_2 = chest.addOrReplaceChild("strap_r_2", CubeListBuilder.create()
                .texOffs(82, 63).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(-3.7F, -5F, -2.6F, -0.9343F, 1.5708F, 0F));
        PartDefinition strap_l_1 = chest.addOrReplaceChild("strap_l_1", CubeListBuilder.create()
                .texOffs(96, 63).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(3.6F, -5.4F, 3F, 0.0357F, 3.1237F, 0F));
        PartDefinition strap_l_2 = chest.addOrReplaceChild("strap_l_2", CubeListBuilder.create()
                .texOffs(110, 63).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(3.7F, -5F, -2.6F, -0.9343F, -1.5708F, 0F));
        PartDefinition tube_a2 = chest.addOrReplaceChild("tube_a2", CubeListBuilder.create()
                .texOffs(12, 76).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(2.8F, -10F, 4F, -0.7785F, 2.9764F, 0F));
        PartDefinition tube_a3 = chest.addOrReplaceChild("tube_a3", CubeListBuilder.create()
                .texOffs(74, 82).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(3.4F, -6.4F, 0.4F, -0.2379F, -2.8966F, 0F));
        PartDefinition tube_b2 = chest.addOrReplaceChild("tube_b2", CubeListBuilder.create()
                .texOffs(24, 76).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(-3F, -10F, 4F, -0.7169F, -2.6292F, 0F));
        PartDefinition tube_b3 = chest.addOrReplaceChild("tube_b3", CubeListBuilder.create()
                .texOffs(40, 87).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(-4.8F, -6.8F, 0.8F, -1.2027F, -2.3562F, 0F));
        PartDefinition strap_r_3 = waist.addOrReplaceChild("strap_r_3", CubeListBuilder.create()
                .texOffs(36, 76).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(-0.3F, -4F, -2.6F, -0.7724F, 1.5708F, 0F));
        PartDefinition strap_l_3 = waist.addOrReplaceChild("strap_l_3", CubeListBuilder.create()
                .texOffs(48, 76).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(0.3F, -4F, -2.6F, -0.7724F, -1.5708F, 0F));
        PartDefinition strap_w_1 = pelvis.addOrReplaceChild("strap_w_1", CubeListBuilder.create()
                .texOffs(82, 82).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(4.6F, -2F, -2.6F, 0F, -1.5708F, 0F));
        PartDefinition strap_w_2 = pelvis.addOrReplaceChild("strap_w_2", CubeListBuilder.create()
                .texOffs(90, 82).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(1.4F, -2F, -2.6F, 0F, -1.5708F, 0F));
        PartDefinition strap_w_3 = pelvis.addOrReplaceChild("strap_w_3", CubeListBuilder.create()
                .texOffs(98, 82).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(-1.6F, -2F, -2.6F, 0F, -1.5708F, 0F));
        PartDefinition strap_b_1 = pelvis.addOrReplaceChild("strap_b_1", CubeListBuilder.create()
                .texOffs(60, 76).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(4.6F, -2F, -2.4F, 0F, 0F, 0F));
        PartDefinition strap_b_2 = pelvis.addOrReplaceChild("strap_b_2", CubeListBuilder.create()
                .texOffs(0, 44).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 9F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(4.6F, -2F, 2.6F, 0F, -1.5708F, 0F));
        PartDefinition strap_b_3 = pelvis.addOrReplaceChild("strap_b_3", CubeListBuilder.create()
                .texOffs(72, 76).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
                PartPose.offsetAndRotation(-4.6F, -2F, 2.6F, 0F, -3.1416F, 0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public ModelPart root() { return this.root; }
    public ModelPart frame() { return this.frame; }

    private static final float L1 = 6.0F, L2 = 5.0F;                                   // 허벅지 · 정강이 길이 (모델 그대로)
    private static final float DOWN = 0.9F;                                            // 모델 발바닥을 땅에 맞춤 (오른발 기준)
    private final float[] restR = new float[2], restL = new float[2];                  // 쉬는 자세의 발목 위치 (앞 z, 아래 y) — 모델 기본 각도에서 계산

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
    private static float cl(float v) { return Mth.clamp(v, 0.0F, 1.0F); }
    private static float bump(float u, float c, float w) { float d = ((u - c + 0.5F) % 1.0F + 1.0F) % 1.0F - 0.5F; return (float) Math.exp(-(d / w) * (d / w)); }
    private static void ankle(float t1, float t2, float[] out) {
        out[0] = L1 * Mth.sin(t1) + L2 * Mth.sin(t1 + t2);
        out[1] = L1 * Mth.cos(t1) + L2 * Mth.cos(t1 + t2);
    }
    /** 두 마디 다리 IK: 엉덩관절 기준 발목 목표(앞 z, 아래 y) → 허벅지 · 정강이 · 발 (발은 땅과 평행). 무릎은 앞으로 */
    private static void ik(ModelPart thigh, ModelPart shin, ModelPart foot, float z, float y) {
        float D = Mth.clamp(Mth.sqrt(z * z + y * y), 1.0F, L1 + L2 - 0.02F);
        float phi = (float) Math.atan2(z, y);
        float a = (float) Math.acos(Mth.clamp((L1 * L1 + D * D - L2 * L2) / (2 * L1 * D), -1.0F, 1.0F));
        float k = (float) Math.acos(Mth.clamp((L1 * L1 + L2 * L2 - D * D) / (2 * L1 * L2), -1.0F, 1.0F));
        float t1 = phi - a, t2 = Mth.PI - k;
        thigh.xRot = t1; shin.xRot = t2; foot.xRot = -(t1 + t2);
    }
    /** 걸음 위상 u(0~1)에서 발목 위치: 디딤(0~0.62) 동안 엉덩이에 대해 뒤로 미끄러짐 없이, 떼기·옮기기 동안 들어 올려 앞으로 */
    private static void step(float u, float S, float lift, float[] out) {
        float st = 0.62F;
        if (u <= st) { out[0] = -S / 2 + S * (u / st); out[1] = 0.0F; }
        else { float s = (u - st) / (1 - st), s2 = s * s * (3 - 2 * s); out[0] = S / 2 - S * s2; out[1] = -lift * Mth.sin(Mth.PI * s); }
    }

    @Override
    public void setupAnim(BilePorterEntity e, float limbSwing, float limbAmt, float age, float netHeadYaw, float headPitch) {
        for (ModelPart p : this.root().getAllParts().toList()) { p.resetPose(); p.xScale = 1.0F; p.yScale = 1.0F; p.zScale = 1.0F; p.visible = true; }
        if (restR[1] == 0.0F) { ankle(right_thigh.xRot, right_shin.xRot, restR); ankle(left_thigh.xRot, left_shin.xRot, restL); }
        float pt = age - e.tickCount;
        float dth = e.getDeathAnim(pt), bile = e.getBileAnim(pt), smL = e.getSmallAnim(0, pt), smR = e.getSmallAnim(1, pt);
        float bare = e.getBareAnim(pt), sup = e.getSupplyAnim(pt), tlag = e.getTurnLag(pt);
        float pm = e.getFxT(0, pt), sp = e.getFxT(1, pt), th = e.getFxT(2, pt), rm = e.getFxT(3, pt), rs = e.getFxT(4, pt), dp = e.getFxT(5, pt), cw = e.getFxT(6, pt), gp = e.getFxT(7, pt);
        float hurt = e.hurtTime > 0 ? Mth.clamp((e.hurtTime - pt) / 10.0F, 0.0F, 1.0F) : 0.0F;
        float LD = 1.0F - bare;

        // ---------------- 걸음 (이동 거리 기준, 점프 없음, 좌우 반대 박자). 짐 진 상태: 한 주기 = 두 걸음 0.875칸 · 내린 뒤 1.125칸
        float CYC = limbSwing * (1.7952F - 0.3990F * bare);
        float WK = Math.min(1.0F, limbAmt) * (1.0F - sup) * (1.0F - Math.min(1.0F, dth * 4.0F));
        float UL = ((CYC / Mth.TWO_PI) % 1.0F + 1.0F) % 1.0F, UR = (UL + 0.5F) % 1.0F;
        float S = 7.0F * LD + 9.0F * bare, LIFT = 2.4F * LD + 4.8F * bare;
        float drop = (1.5F * LD + 1.0F * bare) * (bump(UL, 0.08F, 0.07F) + bump(UL, 0.58F, 0.07F)) * WK;   // 디딤마다 골반이 아래로만
        float SWAY = Mth.sin(CYC) * WK, LAG = Mth.sin(CYC - 0.75F) * WK;              // 지게·방광은 몸보다 3~4틱 늦게
        float BRE = Mth.sin(age * 0.2094F);                                           // 30틱 숨
        float idle = 1.0F - WK;
        float HITCH = ease(age % 200.0F, 0, 0, 4, 1, 8, -0.4F, 14, 0.2F, 16, 0) * idle * LD;   // 200틱마다 지게 추스르기
        float FIX = ease(age % 80.0F, 0, 0, 6, 1, 14, 1, 20, 0) * idle * LD;                   // 80틱마다 왼손으로 끈을 고쳐 잡음

        // ---------------- 공격 · 특수 동작 가중치 (예비 → 판정 → 복귀)
        float PW = ease(pm, 0, 0, 8, 1, 9, 1, 10, 0), P1 = ease(pm, 9, 0, 10, 1, 12, 1, 15, 0);
        float P2W = ease(pm, 12, 0, 16, 1, 17, 1, 18, 0), P2 = ease(pm, 17, 0, 18, 1, 21, 1, 28, 0), PG = ease(pm, 0, 0, 4, 1, 8, 1, 10, 0);
        float SW = ease(sp, 0, 0, 12, 1, 14, 1, 16, 0), SS = ease(sp, 13, 0, 16, 1, 32, 1, 38, 0);
        float SYAW = Mth.sin((sp - 14.0F) * 0.3142F) * SS, SG = SW * Math.abs(Mth.sin(sp * 0.7F));
        float TR = ease(th, 0, 0, 6, 1, 12, 0), TU = ease(th, 6, 0, 12, 1, 16, 1, 18, 0), TT = ease(th, 16, 0, 18, 1, 22, 1, 28, 0);
        float HB = ease(th, 5.5F, 0, 6, 1, 16, 1, 16.5F, 0);                          // 뜯어낸 작은 방광이 손에
        float RW = ease(rm, 0, 0, 9, 1, 10, 0), RH = ease(rm, 9, 0, 11, 1, 14, 1, 22, 0);
        float RK = ease(rs, 0, 0, 10, 1, 90, 1, 100, 0) * sup, RT = ease(rs, 10, 0, 20, 1, 88, 1, 96, 0) * sup;
        float RP = RT * cl((rs - 20.0F) * 0.2F) * cl((90.0F - rs) * 0.2F) * Math.max(0.0F, Mth.sin(rs * 0.6F));
        float RN = ease(rs, 18, 0, 26, 1, 86, 1, 94, 0) * sup;
        float DG = ease(dp, 0, 0, 6, 1, 12, 1, 14, 0), DT = ease(dp, 10, 0, 12, 1, 44, 1, 46, 0);
        float DF = ease(dp, 12, 0, 20, 1, 22, 1, 26, 0), DL = ease(dp, 20, 0, 30, 1, 32, 1, 36, 0), DS = ease(dp, 32, 0, 36, 1, 40, 1, 44, 0);
        float SCR = ease(dp, 0, 0, 3, 1, 12, 1, 16, 0);
        float CWU = ease(cw, 0, 0, 6, 1, 7, 1, 8, 0), C1 = ease(cw, 7, 0, 8, 1, 10, 0.3F, 13, 0), C2 = ease(cw, 12, 0, 14, 1, 16, 0.3F, 19, 0), C3 = ease(cw, 18, 0, 20, 1, 23, 1, 28, 0);
        float GP = ease(gp, 0, 0, 3, 1, 10, 0);
        float DK = ease(dth, 0, 0, 0.3F, 1), DP = ease(dth, 0.25F, 0, 0.5F, 1), DB = ease(dth, 0.5F, 0, 0.9F, 1);
        float DCV = Mth.sin(age * 3.1F) * ease(dth, 0.88F, 0, 0.92F, 1, 0.98F, 1, 1.0F, 0);
        float BK = ease(dth, 0, 0, 0.4F, 1), BF = ease(dth, 0.4F, 0, 0.7F, 1), BCV = Mth.sin(age * 2.9F) * ease(dth, 0.68F, 0, 0.72F, 1, 0.96F, 1, 1.0F, 0);
        float DTH1 = DK * LD + BK * bare, DTH2 = DP * LD + BF * bare;
        float KNEE = Math.max(Math.max(RK, RW * 0.6F), DTH1);
        float HUNCH = LD * (1.0F - DL * 0.6F);

        // ---------------- 골반 · 다리 (IK: 디딘 발은 땅에 붙음 · 무릎 굽혀 무게를 받음)
        float hipDown = DOWN + drop + BRE * 0.25F * idle + HITCH * 0.8F + KNEE * 5.6F + DTH2 * 3.0F + RW * 0.8F;
        pelvis.y += hipDown; right_thigh.y += hipDown; left_thigh.y += hipDown;
        pelvis.z += -DTH2 * 3.0F - RH * 0.6F - DS * 1.0F;
        right_thigh.z += -DTH2 * 3.0F; left_thigh.z += -DTH2 * 3.0F;
        pelvis.zRot += SWAY * 0.087F + BCV * 0.05F + DCV * 0.05F;
        pelvis.yRot += RH * 0.5F - DL * 0.4F;
        float[] g = new float[2];
        step(UL, S, LIFT, g);
        ik(left_thigh, left_shin, left_foot, restL[0] + g[0] * WK, restL[1] - (hipDown - DOWN) + g[1] * WK);
        step(UR, S, LIFT, g);
        ik(right_thigh, right_shin, right_foot, restR[0] + g[0] * WK, restR[1] - (hipDown - DOWN) + g[1] * WK);
        right_thigh.zRot += SWAY * 0.087F; left_thigh.zRot += SWAY * 0.087F;
        left_foot.xRot += DTH2 * 0.6F; right_foot.xRot += DTH2 * 0.6F;

        // ---------------- 허리 · 가슴 (기본 30° 숙임, 걸음 박자에 ±4°)
        waist.xRot += -0.12F * bare + BRE * 0.012F + HITCH * 0.05F - SW * 0.35F + SS * 0.15F + RW * 0.3F - RH * 0.45F - RN * 0.2F + RK * 0.15F
                + DTH2 * 0.75F + DK * 0.2F - DF * 0.1F - DL * 0.35F + DS * 0.55F + hurt * 0.12F - PW * 0.1F + P1 * 0.25F - TU * 0.25F + TT * 0.4F - CWU * 0.2F + C1 * 0.2F + C3 * 0.25F;
        waist.yRot += SWAY * 0.07F - PW * 0.3F + P1 * 0.2F + P2W * 0.35F - P2 * 0.55F + RH * 1.1F - TR * 0.35F + TT * 0.2F - DL * 0.9F + DS * 0.6F + SYAW * 0.1F;
        waist.zRot += -SWAY * 0.035F + hurt * 0.08F;
        chest.xRot += -0.12F * bare + BRE * 0.02F + HITCH * 0.06F - SW * 0.15F + SS * 0.1F + RW * 0.1F - RH * 0.2F + DTH2 * 0.35F - DL * 0.25F + DS * 0.3F - hurt * 0.1F - SCR * 0.15F;
        chest.zRot += SWAY * 0.07F + DCV * 0.08F + BCV * 0.1F;                         // 걸음 박자에 좌우 ±4°
        chest.y += -BRE * 0.5F * idle - SG * 0.2F;                                     // 숨: 몸통 위아래 1px (30틱)

        // ---------------- 목 · 머리 · 턱
        neck.xRot += Mth.sin(CYC * 2.0F) * 0.035F * WK * LD - SW * 0.25F + SS * 0.35F - RN * 0.6F + DTH2 * 0.2F - SCR * 0.4F + DS * 0.2F;
        neck.yRot += SYAW * 0.2F;
        head.xRot += 0.08F * bare - SW * 0.3F + SS * 0.25F - RN * 0.4F - BK * 0.3F + DTH2 * 0.3F - SCR * 0.3F - hurt * 0.25F;
        head.yRot += SYAW * 0.22F + P2 * 0.2F;
        head.zRot += Mth.sin(age * 0.05F) * 0.05F + DCV * 0.25F + BCV * 0.3F;
        head.xScale = 1.0F + SG * 0.08F; head.zScale = 1.0F + SG * 0.06F;              // 볼이 부풂
        neck.xScale = 1.0F + SG * 0.25F + BK * 0.1F; neck.zScale = 1.0F + SG * 0.25F;
        jaw.xRot += Mth.sin(age * 0.11F) * 0.06F + SS * 0.55F - SG * 0.2F + SCR * 0.6F + RN * 0.3F + BK * 0.4F + dth * 0.3F + C1 * 0.2F + C3 * 0.2F + GP * 0.25F;
        jaw.zRot += Mth.sin(age * 0.07F) * 0.08F;
        stub_1.xRot += Mth.sin(age * 0.09F) * 0.15F + SCR * 0.3F; stub_2.xRot += Mth.sin(age * 0.09F + 0.8F) * 0.15F;

        // ---------------- 팔: 왼손은 가슴 앞 끈을 붙잡고 거의 고정 · 오른팔은 축 늘어져 걸음 반대 박자 ±10°
        float HOLDL = LD * (1.0F - SW) * (1.0F - DL) * (1.0F - DS) * (1.0F - RT) * (1.0F - DTH1) * (1.0F - DG * 0.5F);
        right_upper_arm.y += -hurt * 0.8F - HITCH * 0.8F; left_upper_arm.y += -hurt * 0.8F - HITCH * 0.8F;
        right_upper_arm.xRot += Mth.sin(CYC) * (0.17F * LD + 0.75F * bare) * WK - PW * 2.4F - P1 * 0.9F - P2W * 1.1F - P2 * 1.1F - TR * 2.6F - TU * 2.4F - TT * 0.8F
                - RH * 0.4F - DL * 2.4F - DS * 0.9F - RT * 0.3F - CWU * 2.4F - C1 * 0.9F - C3 * 1.0F + DTH1 * 0.3F - DTH2 * 0.9F - BK * 1.6F;
        right_upper_arm.zRot += PW * 0.4F - P1 * 0.2F + P2W * 0.9F - P2 * 0.9F + TR * 0.4F - TU * 0.1F - DL * 0.2F + CWU * 0.3F - C1 * 0.3F - C3 * 0.3F - BK * 0.4F;
        right_upper_arm.yRot += -TR * 0.6F + P2 * 0.4F;
        right_forearm.xRot += -Mth.sin(CYC + 0.5F) * 0.1F * WK - PW * 1.0F - P1 * 0.2F - P2W * 0.6F - P2 * 0.2F - TR * 1.4F - TU * 0.6F - TT * 0.1F - DL * 0.2F - CWU * 0.4F - BK * 1.3F;
        right_hand.xRot += Mth.sin(age * 0.13F) * 0.04F - PW * 0.4F + P1 * 0.3F;
        right_fingers.xRot += Mth.sin(age * 0.4F) * 0.25F * Math.max(0.0F, Mth.sin(age * 0.05F)) + PW * 0.5F;   // 손가락 사이로 담즙을 털어냄
        left_upper_arm.xRot += (1.0F - HOLDL) * 0.35F * LD + bare * Mth.sin(CYC + Mth.PI) * 0.75F * WK - FIX * 0.25F - SW * 2.0F - DG * 0.3F - DL * 2.4F - DS * 0.9F
                - RT * 0.6F - CWU * 2.4F - C2 * 0.9F + DTH1 * 0.3F - DTH2 * 0.9F - BK * 1.6F - bare * 0.15F;
        left_upper_arm.zRot += -SW * 0.5F - DG * 0.3F + DL * 0.2F - CWU * 0.3F + C2 * 0.3F + BK * 0.4F;
        left_forearm.xRot += (1.0F - HOLDL) * 1.25F + FIX * 0.4F - SW * 0.8F - DG * 0.9F - CWU * 0.3F - BK * 1.2F;
        left_forearm.yRot *= HOLDL;
        left_bent_fingers.xRot += -DG * 0.4F;

        // ---------------- 지게 (몸보다 늦게 흔들림 · 돌 때 반 박자 늦게) · 짐 내리기
        frame.xRot += LAG * 0.05F - HITCH * 0.12F + hurt * 0.08F + RW * 0.2F + RH * 0.55F - RT * 0.05F + DF * 0.9F - DL * 1.2F + DS * 0.5F + DP * 0.25F - DTH2 * 0.2F;
        frame.yRot += -tlag * 0.04F + RH * 0.3F;
        frame.zRot += LAG * 0.06F + hurt * 0.06F;
        frame.y += -HITCH * 1.0F + DF * 7.0F - DL * 16.0F + DS * 12.0F - DP * 1.0F;
        frame.z += DF * 6.0F - DL * 8.0F - DS * 14.0F + DP * 1.5F;
        frame.visible = bare < 0.5F;
        // 방광 크기 = 담즙량 (30 이하면 쪼그라듦, 0 이면 축 늘어짐) · 서로 다른 박자로 출렁 (30/22/26틱) · 사망 때 하나씩 부풀다 터짐
        float full = 0.35F + 0.65F * bile;
        bladder(bladder_main, 1.0F, full, bile, 30.0F, 0, SG * -0.15F + RP * 0.06F + GP * 0.05F + DB * 0.6F * ease(dth, 0.5F, 0, 0.6F, 1, 0.62F, 0), 0.6F, dth, LD, LAG, hurt, RH, RW, age);
        bladder(bladder_left, smL, full, bile, 22.0F, 1, RP * 0.08F + DB * 0.6F * ease(dth, 0.68F, 0, 0.76F, 1, 0.78F, 0), 0.76F, dth, LD, LAG, hurt, RH, RW, age);
        bladder(bladder_right, smR, full, bile, 26.0F, 2, RP * 0.08F + DB * 0.6F * ease(dth, 0.76F, 0, 0.84F, 1, 0.86F, 0), 0.84F, dth, LD, LAG, hurt, RH, RW, age);
        if (HB > 0.01F) {                                                              // 방광 투척: 뜯어낸 작은 방광이 손을 따라 머리 위로
            bladder_right.visible = true;
            float k = Math.max(TU, 0.0F);
            bladder_right.x += 2.5F * k; bladder_right.y += -17.0F * k - 4.0F * (HB - k); bladder_right.z += -7.5F * k - 3.0F * (HB - k);
            float sc = 0.9F; bladder_right.xScale = sc; bladder_right.yScale = sc; bladder_right.zScale = sc;
        }
        // 관: 담즙을 쓸 때 · 빨아들일 때 · 오염시켜 빨아들일 때 꿀렁 (마디마다 늦게). 보급 때 관 A 끝을 입에서 빼서 바닥에 꽂음
        ModelPart[] ta = {tube_a1, tube_a2, tube_a3, tube_a4, tube_a5}, tb = {tube_b1, tube_b2, tube_b3, tube_b4, tube_b5, tube_b6};
        for (int k = 0; k < ta.length; k++) {
            float pul = 1.0F + SG * 0.4F + RP * 0.5F * Math.max(0.0F, Mth.sin(rs * 0.6F - k * 0.7F)) + GP * 0.4F * Math.max(0.0F, Mth.sin(gp * 0.9F - k * 0.6F));
            ta[k].xScale = pul; ta[k].yScale = pul;
            ta[k].visible = bare < 0.5F;
        }
        for (int k = 0; k < tb.length; k++) {
            float pul = 1.0F + PG * 0.5F * Math.max(0.0F, Mth.sin(pm * 1.1F - k * 0.8F)) + GP * 0.3F;
            tb[k].xScale = pul; tb[k].yScale = pul;
            tb[k].visible = bare < 0.5F;
        }
        tube_a3.xRot += RT * 1.1F;
        if (RT > 0.5F) { tube_a4.visible = false; tube_a5.visible = false; }
        // 촉수 끈: 숨쉬듯 조임 · 짐 내리기 때 찢겨 사라짐
        ModelPart[] st = {strap_r_1, strap_r_2, strap_r_3, strap_l_1, strap_l_2, strap_l_3, strap_w_1, strap_w_2, strap_w_3, strap_b_1, strap_b_2, strap_b_3};
        boolean torn = DT > 0.5F || bare > 0.5F;
        for (int k = 0; k < st.length; k++) {
            float sq = 1.0F + Mth.sin(age * 0.15F + k * 0.7F) * 0.06F;
            st[k].xScale = sq; st[k].yScale = sq;
            st[k].visible = !torn;
        }
    }

    private static void bladder(ModelPart b, float present, float full, float bile, float period, int side, float extra, float burstAt,
                                float dth, float LD, float LAG, float hurt, float RH, float RW, float age) {
        float slosh = Mth.sin(age * (Mth.TWO_PI / period) + side * 1.3F);
        float burst = 1.0F - 0.8F * ease(dth, burstAt, 0.0F, burstAt + 0.02F, 1.0F) * LD;   // 터진 뒤엔 찢긴 막만 쪼그라져 남음
        float sz = present * full * (1.0F + extra) * burst;
        b.xScale = sz * (1.0F + 0.04F * slosh);
        b.zScale = sz;
        b.yScale = present * (0.55F + 0.45F * bile) * (1.0F - 0.04F * slosh) * burst * (1.0F + extra);
        b.xRot += slosh * 0.05F + LAG * 0.12F + hurt * 0.25F + Math.abs(LAG) * 0.05F + RH * 0.4F - RW * 0.1F;
        b.zRot += Mth.sin(age * (Mth.TWO_PI / period) + side * 2.1F + 0.7F) * 0.04F + LAG * 0.08F;
        b.visible = present > 0.02F;
    }
}
