// 잠식(Encroach) 감염 늑대(가칭) 모델 — SRP 전체 참고 · 바이러스 감염(자기 몸 조직 변이) · 털 많이 · 맹수 얼굴
// 몬스터 담당 Claude 작성 · NeoForge 1.21.1 (Mojang 이름) · 바닐라 LayerDefinition 형식
// 이름 · 등록 ID · 패키지는 아직 정해지지 않음 → 아래 TODO 칸만 바꾸면 됨
// 박스 67개 · 파트 32개 · 텍스처 128x64
package com.example.encroach.client.model;
import com.example.encroach.entity.infected.land.InfectedWolfAnimated;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class InfectedWolfModel<T extends Entity> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "infected_wolf"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart body_lower;
    private final ModelPart pop_y0;
    private final ModelPart pop_y1;
    private final ModelPart pop_y2;
    private final ModelPart pop_x0;
    private final ModelPart pop_x1;
    private final ModelPart tail;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart right_front_leg;
    private final ModelPart right_front_leg_lower;
    private final ModelPart left_front_leg;
    private final ModelPart left_front_leg_lower;
    private final ModelPart right_hind_leg;
    private final ModelPart right_hind_leg_lower;
    private final ModelPart left_hind_leg;
    private final ModelPart left_hind_leg_lower;

    public InfectedWolfModel(ModelPart root) {
        this.root = root.getChild("root");
        this.body = this.root.getChild("body");
        this.body_lower = this.root.getChild("body").getChild("body_lower");
        this.pop_y0 = this.root.getChild("body").getChild("body_lower").getChild("pop_y0");
        this.pop_y1 = this.root.getChild("body").getChild("body_lower").getChild("pop_y1");
        this.pop_y2 = this.root.getChild("body").getChild("body_lower").getChild("pop_y2");
        this.pop_x0 = this.root.getChild("body").getChild("body_lower").getChild("pop_x0");
        this.pop_x1 = this.root.getChild("body").getChild("body_lower").getChild("pop_x1");
        this.tail = this.root.getChild("body").getChild("body_lower").getChild("tail");
        this.head = this.root.getChild("body").getChild("head");
        this.jaw = this.root.getChild("body").getChild("head").getChild("jaw");
        this.right_front_leg = this.root.getChild("right_front_leg");
        this.right_front_leg_lower = this.root.getChild("right_front_leg").getChild("right_front_leg_lower");
        this.left_front_leg = this.root.getChild("left_front_leg");
        this.left_front_leg_lower = this.root.getChild("left_front_leg").getChild("left_front_leg_lower");
        this.right_hind_leg = this.root.getChild("right_hind_leg");
        this.right_hind_leg_lower = this.root.getChild("right_hind_leg").getChild("right_hind_leg_lower");
        this.left_hind_leg = this.root.getChild("left_hind_leg");
        this.left_hind_leg_lower = this.root.getChild("left_hind_leg").getChild("left_hind_leg_lower");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -4.0F, -6.6F, 7.0F, 7.3F, 7.2F, new CubeDeformation(0.0F)).texOffs(78, 0).addBox(-4.2F, -4.4F, -7.6F, 8.4F, 6.8F, 2.6F, new CubeDeformation(0.0F)).texOffs(104, 16).addBox(-2.5F, -3.0F, -8.6F, 5.0F, 4.4F, 2.4F, new CubeDeformation(0.0F)).texOffs(28, 45).addBox(0.5F, 3.4F, -3.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -10.0F, 0.0F));
        PartDefinition body_r2 = body.addOrReplaceChild("body_r2", CubeListBuilder.create().texOffs(60, 16).addBox(-3.2F, -1.6F, -2.7F, 6.4F, 1.6F, 5.4F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -3.6F, -3.7F, 0.1047F, 0.0F, 0.0F));
        PartDefinition body_r4 = body.addOrReplaceChild("body_r4", CubeListBuilder.create().texOffs(34, 34).addBox(-1.5F, -1.3F, -1.4F, 3.0F, 2.6F, 2.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.2F, -2.3F, -4.0F, 0.0F, -0.2094F, -0.4189F));
        PartDefinition body_r5 = body.addOrReplaceChild("body_r5", CubeListBuilder.create().texOffs(122, 0).addBox(-0.5F, -2.6F, -0.5F, 1.0F, 2.6F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.6F, -3.8F, -5.6F, -0.6632F, 0.0F, 0.0F));
        PartDefinition body_r6 = body.addOrReplaceChild("body_r6", CubeListBuilder.create().texOffs(124, 34).addBox(-0.5F, -2.3F, -0.5F, 1.0F, 2.3F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.6F, -3.8F, -4.4F, -0.8029F, 0.0F, 0.0F));
        PartDefinition body_r7 = body.addOrReplaceChild("body_r7", CubeListBuilder.create().texOffs(98, 40).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.4F, -3.8F, -2.9F, -0.9076F, 0.0F, 0.0F));
        PartDefinition body_r8 = body.addOrReplaceChild("body_r8", CubeListBuilder.create().texOffs(102, 40).addBox(-0.5F, -1.7F, -0.5F, 1.0F, 1.7F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.8F, -3.8F, -1.6F, -0.7679F, 0.0F, 0.0F));
        PartDefinition body_lower = body.addOrReplaceChild("body_lower", CubeListBuilder.create().texOffs(30, 0).addBox(-2.7F, -2.6F, -0.6F, 5.4F, 5.2F, 5.2F, new CubeDeformation(0.0F)).texOffs(24, 26).addBox(-2.2F, 2.4F, -0.2F, 4.4F, 1.2F, 4.6F, new CubeDeformation(0.0F)).texOffs(54, 0).addBox(-3.3F, -3.0F, 4.0F, 6.6F, 6.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(44, 26).addBox(-2.8F, -2.6F, 8.8F, 5.6F, 4.8F, 1.8F, new CubeDeformation(0.0F)).texOffs(12, 16).addBox(-4.1F, -1.4F, 4.6F, 1.2F, 4.2F, 3.8F, new CubeDeformation(0.0F)).texOffs(24, 16).addBox(2.9F, -1.4F, 4.6F, 1.2F, 4.2F, 3.8F, new CubeDeformation(0.0F)).texOffs(4, 45).addBox(-3.8F, 0.8F, 2.6F, 1.4F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(10, 45).addBox(2.4F, 0.0F, 0.2F, 1.4F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(106, 40).addBox(-2.2F, -3.6F, 5.4F, 1.0F, 1.4F, 1.0F, new CubeDeformation(0.0F)).texOffs(32, 45).addBox(-2.5F, 3.4F, 6.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition body_lower_r6 = body_lower.addOrReplaceChild("body_lower_r6", CubeListBuilder.create().texOffs(18, 34).addBox(-1.8F, -1.3F, -1.7F, 3.6F, 1.3F, 3.4F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.4F, 1.3F, -0.1396F, 0.0F, -0.0698F));
        PartDefinition body_lower_r7 = body_lower.addOrReplaceChild("body_lower_r7", CubeListBuilder.create().texOffs(0, 34).addBox(-2.1F, -1.3F, -1.8F, 4.2F, 1.3F, 3.6F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.8F, 6.0F, 0.0873F, 0.0F, 0.0698F));
        PartDefinition pop_y0 = body_lower.addOrReplaceChild("pop_y0", CubeListBuilder.create().texOffs(110, 40).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(1.0F, -3.2F, 1.7F));
        PartDefinition pop_y1 = body_lower.addOrReplaceChild("pop_y1", CubeListBuilder.create().texOffs(114, 40).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-0.8F, -3.4F, 3.1F));
        PartDefinition pop_y2 = body_lower.addOrReplaceChild("pop_y2", CubeListBuilder.create().texOffs(118, 40).addBox(-0.5F, -0.9F, -0.5F, 1.0F, 1.8F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.6F, -3.5F, 7.1F));
        PartDefinition pop_x0 = body_lower.addOrReplaceChild("pop_x0", CubeListBuilder.create().texOffs(64, 40).addBox(-1.0F, -0.8F, -0.8F, 2.0F, 1.6F, 1.6F, new CubeDeformation(0.0F)), PartPose.offset(-3.4F, 0.2F, 1.4F));
        PartDefinition pop_x1 = body_lower.addOrReplaceChild("pop_x1", CubeListBuilder.create().texOffs(16, 45).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(3.4F, -0.7F, 2.5F));
        PartDefinition tail = body_lower.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 16).addBox(-1.1F, 0.0F, -1.1F, 2.2F, 6.2F, 2.2F, new CubeDeformation(0.0F)).texOffs(96, 34).addBox(-1.3F, 5.6F, -1.3F, 2.6F, 1.6F, 2.6F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.6F, 9.0F, 0.6632F, 0.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(102, 0).addBox(-3.0F, -2.5F, -2.5F, 6.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(80, 40).addBox(-3.1F, -1.5F, -3.1F, 6.2F, 1.0F, 1.2F, new CubeDeformation(0.0F)).texOffs(36, 16).addBox(-3.8F, -1.1F, -2.0F, 1.2F, 4.4F, 3.4F, new CubeDeformation(0.0F)).texOffs(48, 16).addBox(2.6F, -1.1F, -2.0F, 1.2F, 4.4F, 3.4F, new CubeDeformation(0.0F)).texOffs(100, 26).addBox(-2.6F, -3.2F, -1.8F, 5.2F, 1.1F, 3.2F, new CubeDeformation(0.0F)).texOffs(86, 16).addBox(-1.6F, 0.3F, -7.2F, 3.2F, 2.2F, 4.8F, new CubeDeformation(0.0F)).texOffs(22, 45).addBox(-0.8F, 0.0F, -7.6F, 1.6F, 0.9F, 1.0F, new CubeDeformation(0.0F)).texOffs(46, 34).addBox(-1.8F, 2.4F, -6.8F, 0.6F, 0.9F, 4.2F, new CubeDeformation(0.0F)).texOffs(58, 34).addBox(1.2F, 2.4F, -6.8F, 0.6F, 0.9F, 4.2F, new CubeDeformation(0.0F)).texOffs(36, 45).addBox(0.05F, 2.5F, -7.0F, 0.9F, 0.9F, 0.9F, new CubeDeformation(0.0F)).texOffs(40, 45).addBox(-0.85F, 2.5F, -7.0F, 0.9F, 0.9F, 0.9F, new CubeDeformation(0.0F)).texOffs(44, 45).addBox(-1.8F, 2.6F, -4.8F, 0.8F, 0.9F, 0.8F, new CubeDeformation(0.0F)).texOffs(48, 45).addBox(1.0F, 2.6F, -4.8F, 0.8F, 0.9F, 0.8F, new CubeDeformation(0.0F)).texOffs(52, 45).addBox(-1.8F, 2.6F, -3.6F, 0.8F, 0.9F, 0.8F, new CubeDeformation(0.0F)).texOffs(56, 45).addBox(1.0F, 2.6F, -3.6F, 0.8F, 0.9F, 0.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.5F, -8.2F, 0.1396F, 0.0F, 0.0F));
        PartDefinition head_r6 = head.addOrReplaceChild("head_r6", CubeListBuilder.create().texOffs(70, 34).addBox(-1.2F, -0.8F, -3.8F, 2.4F, 0.8F, 3.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.3F, -2.6F, -0.1396F, 0.0F, 0.0F));
        PartDefinition head_r10 = head.addOrReplaceChild("head_r10", CubeListBuilder.create().texOffs(108, 34).addBox(-1.1F, -3.6F, -0.5F, 2.2F, 3.6F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.4F, -1.9F, -0.9F, -0.1745F, 0.0F, 0.1396F));
        PartDefinition head_r11 = head.addOrReplaceChild("head_r11", CubeListBuilder.create().texOffs(116, 34).addBox(-1.1F, -3.6F, -0.5F, 2.2F, 3.6F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.4F, -1.9F, -0.9F, -0.1745F, 0.0F, -0.1396F));
        PartDefinition head_r14 = head.addOrReplaceChild("head_r14", CubeListBuilder.create().texOffs(72, 40).addBox(-0.45F, 0.0F, -0.4F, 0.9F, 2.1F, 0.9F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.45F, 2.5F, -5.8F, 0.1047F, -0.9599F, 0.0F));
        PartDefinition head_r15 = head.addOrReplaceChild("head_r15", CubeListBuilder.create().texOffs(76, 40).addBox(-0.45F, 0.0F, -0.4F, 0.9F, 2.1F, 0.9F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.45F, 2.5F, -5.8F, 0.1047F, 0.9599F, 0.0F));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(60, 26).addBox(-1.4F, 0.2F, -4.4F, 2.8F, 1.2F, 4.6F, new CubeDeformation(0.0F)).texOffs(84, 34).addBox(-0.9F, -0.2F, -3.4F, 1.8F, 0.4F, 3.2F, new CubeDeformation(0.0F)).texOffs(122, 40).addBox(-1.8F, -1.4F, -4.2F, 0.9F, 1.7F, 0.9F, new CubeDeformation(0.0F)).texOffs(0, 45).addBox(0.9F, -1.4F, -4.2F, 0.9F, 1.7F, 0.9F, new CubeDeformation(0.0F)).texOffs(60, 45).addBox(0.05F, -0.6F, -4.3F, 0.9F, 0.9F, 0.9F, new CubeDeformation(0.0F)).texOffs(64, 45).addBox(-0.85F, -0.6F, -4.3F, 0.9F, 0.9F, 0.9F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.9F, -2.4F, 0.5585F, 0.0F, 0.0F));
        PartDefinition right_front_leg = root.addOrReplaceChild("right_front_leg", CubeListBuilder.create().texOffs(76, 26).addBox(-1.3F, 0.0F, -1.3F, 2.6F, 3.2F, 2.6F, new CubeDeformation(0.0F)), PartPose.offset(-1.6F, -8.0F, -3.6F));
        PartDefinition right_front_leg_lower = right_front_leg.addOrReplaceChild("right_front_leg_lower", CubeListBuilder.create().texOffs(120, 16).addBox(-0.6F, 0.0F, -0.6F, 1.2F, 3.9F, 1.2F, new CubeDeformation(0.0F)).texOffs(16, 40).addBox(-1.05F, 3.9F, -1.4F, 2.1F, 0.9F, 2.4F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 3.2F, 0.0F));
        PartDefinition left_front_leg = root.addOrReplaceChild("left_front_leg", CubeListBuilder.create().texOffs(88, 26).addBox(-1.3F, 0.0F, -1.3F, 2.6F, 3.2F, 2.6F, new CubeDeformation(0.0F)), PartPose.offset(1.6F, -8.0F, -3.6F));
        PartDefinition left_front_leg_lower = left_front_leg.addOrReplaceChild("left_front_leg_lower", CubeListBuilder.create().texOffs(120, 26).addBox(-0.6F, 0.0F, -0.6F, 1.2F, 3.9F, 1.2F, new CubeDeformation(0.0F)).texOffs(28, 40).addBox(-1.05F, 3.9F, -1.4F, 2.1F, 0.9F, 2.4F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 3.2F, 0.0F));
        PartDefinition right_hind_leg = root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create().texOffs(0, 26).addBox(-1.3F, 0.0F, -1.3F, 2.6F, 4.8F, 2.6F, new CubeDeformation(0.0F)), PartPose.offset(-1.6F, -8.6F, 6.8F));
        PartDefinition right_hind_leg_lower = right_hind_leg.addOrReplaceChild("right_hind_leg_lower", CubeListBuilder.create().texOffs(0, 40).addBox(-0.6F, 0.0F, -0.6F, 1.2F, 2.9F, 1.2F, new CubeDeformation(0.0F)).texOffs(40, 40).addBox(-1.05F, 2.9F, -1.4F, 2.1F, 0.9F, 2.4F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 4.8F, 0.0F));
        PartDefinition left_hind_leg = root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create().texOffs(12, 26).addBox(-1.3F, 0.0F, -1.3F, 2.6F, 4.8F, 2.6F, new CubeDeformation(0.0F)), PartPose.offset(1.6F, -8.6F, 6.8F));
        PartDefinition left_hind_leg_lower = left_hind_leg.addOrReplaceChild("left_hind_leg_lower", CubeListBuilder.create().texOffs(8, 40).addBox(-0.6F, 0.0F, -0.6F, 1.2F, 2.9F, 1.2F, new CubeDeformation(0.0F)).texOffs(52, 40).addBox(-1.05F, 2.9F, -1.4F, 2.1F, 0.9F, 2.4F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 4.8F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        // 시선: 바라보는 방향을 따라감, 기본 자세의 기울기에 더함 (SRP 0.016 rad/도 ≈ 92%)
        this.head.yRot += netHeadYaw * ((float) Math.PI / 180F) * 0.92F;
        this.head.xRot += headPitch * ((float) Math.PI / 180F) * 0.92F;
        // 걷기: 이동 속도(limbSwing)에 맞춰 재생. 쫓는 중(aggro)이면 흥분 걷기
        boolean aggro = entity instanceof InfectedWolfAnimated g && g.aggroAnimationState().isStarted();
        this.animateWalk(aggro ? InfectedWolfAnimations.WALK_AGGRO : InfectedWolfAnimations.WALK, limbSwing, limbSwingAmount, 2.0F, 2.5F);
        if (entity instanceof InfectedWolfAnimated a) {
            this.animate(a.idleAnimationState(), InfectedWolfAnimations.IDLE, ageInTicks);
            // 공격은 공격 태세 자세에서 시작해 그 자세로 끝나도록 짜여 있음 → 공격 길이 안에서는 태세를 멈춰 두 자세가 겹치지 않게
            boolean attacking = a.attackAnimationState().isStarted()
                    && a.attackAnimationState().getAccumulatedTime() < (long) (InfectedWolfAnimations.ATTACK.lengthInSeconds() * 1000F);
            if (!attacking) {
                this.animate(a.aggroAnimationState(), InfectedWolfAnimations.AGGRO, ageInTicks);
            }
            this.animate(a.attackAnimationState(), InfectedWolfAnimations.ATTACK, ageInTicks);
            this.animate(a.hurtAnimationState(), InfectedWolfAnimations.HURT, ageInTicks);
            this.animate(a.deathAnimationState(), InfectedWolfAnimations.DEATH, ageInTicks);
        }
    }

    @Override
    public ModelPart root() {
        return this.root;
    }
}
