// 잠식(Encroach) 감염 돼지(가칭) 모델 — SRP InfPig 식 · 바이러스 감염(자기 몸 조직 변이)
// 몬스터 담당 Claude 작성 · NeoForge 1.21.1 (Mojang 이름) · 바닐라 LayerDefinition 형식
// 이름 · 등록 ID · 패키지는 아직 정해지지 않음 → 아래 TODO 칸만 바꾸면 됨
// 박스 41개 · 파트 22개 · 텍스처 64x64
package com.example.encroach.client.model;
import com.example.encroach.entity.infected.land.InfectedHogAnimated;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class InfectedHogModel<T extends Entity> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "infected_hog"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart body_lower;
    private final ModelPart pop_x0;
    private final ModelPart pop_x1;
    private final ModelPart pop_x2;
    private final ModelPart pop_x3;
    private final ModelPart pop_y0;
    private final ModelPart pop_y1;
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

    public InfectedHogModel(ModelPart root) {
        this.root = root.getChild("root");
        this.body = this.root.getChild("body");
        this.body_lower = this.root.getChild("body").getChild("body_lower");
        this.pop_x0 = this.root.getChild("body").getChild("body_lower").getChild("pop_x0");
        this.pop_x1 = this.root.getChild("body").getChild("body_lower").getChild("pop_x1");
        this.pop_x2 = this.root.getChild("body").getChild("body_lower").getChild("pop_x2");
        this.pop_x3 = this.root.getChild("body").getChild("body_lower").getChild("pop_x3");
        this.pop_y0 = this.root.getChild("body").getChild("body_lower").getChild("pop_y0");
        this.pop_y1 = this.root.getChild("body").getChild("body_lower").getChild("pop_y1");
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
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(26, 32).addBox(-3.5F, -4.0F, -7.5F, 7.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(54, 59).addBox(3.1F, 4.0F, -4.9F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -10.0F, 0.0F));
        PartDefinition body_r0 = body.addOrReplaceChild("body_r0", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -9.0F, -7.0F, 10.0F, 9.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 4.0F, 1.0F, -0.1396F, 0.0F, 0.0F));
        PartDefinition body_r2 = body.addOrReplaceChild("body_r2", CubeListBuilder.create().texOffs(0, 48).addBox(-1.0F, -1.5F, -1.5F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.0F, -1.5F, -2.0F, -0.4189F, 0.0F, 0.0F));
        PartDefinition body_lower = body.addOrReplaceChild("body_lower", CubeListBuilder.create().texOffs(32, 16).addBox(-4.0F, -3.0F, 0.0F, 8.0F, 6.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(34, 0).addBox(-4.5F, -3.5F, 4.5F, 9.0F, 8.0F, 4.5F, new CubeDeformation(0.0F)).texOffs(22, 59).addBox(-1.5F, -4.4F, 1.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(58, 59).addBox(2.6F, 4.0F, 7.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 62).addBox(-3.3F, 4.0F, 0.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition pop_x0 = body_lower.addOrReplaceChild("pop_x0", CubeListBuilder.create().texOffs(30, 59).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.0F, -2.0F, 3.7F));
        PartDefinition pop_x1 = body_lower.addOrReplaceChild("pop_x1", CubeListBuilder.create().texOffs(36, 59).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.0F, 0.5F, 7.0F));
        PartDefinition pop_x2 = body_lower.addOrReplaceChild("pop_x2", CubeListBuilder.create().texOffs(42, 59).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(5.0F, 2.0F, 4.0F));
        PartDefinition pop_x3 = body_lower.addOrReplaceChild("pop_x3", CubeListBuilder.create().texOffs(48, 59).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(5.0F, -0.5F, 7.5F));
        PartDefinition pop_y0 = body_lower.addOrReplaceChild("pop_y0", CubeListBuilder.create().texOffs(60, 54).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.2F, -4.0F, 3.5F));
        PartDefinition pop_y1 = body_lower.addOrReplaceChild("pop_y1", CubeListBuilder.create().texOffs(6, 59).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(1.9F, -4.5F, 6.5F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 16).addBox(-4.0F, -5.0F, -8.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(50, 54).addBox(-2.0F, -0.5F, -9.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 59).addBox(1.5F, -2.2F, -8.8F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.0F, -6.5F, -0.1745F, 0.0F, 0.0F));
        PartDefinition head_r3 = head.addOrReplaceChild("head_r3", CubeListBuilder.create().texOffs(48, 40).addBox(-2.5F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 3.0F, -3.0F, 0.4363F, 0.0F, 0.0F));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 32).addBox(-3.5F, 0.0F, -6.0F, 7.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(4, 62).addBox(2.4F, -1.0F, -6.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(10, 59).addBox(1.0F, -1.4F, -6.0F, 1.0F, 1.4F, 1.0F, new CubeDeformation(0.0F)).texOffs(8, 62).addBox(-0.5F, -1.0F, -6.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(14, 59).addBox(-2.0F, -1.4F, -6.0F, 1.0F, 1.4F, 1.0F, new CubeDeformation(0.0F)).texOffs(12, 62).addBox(-3.4F, -1.0F, -6.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(18, 59).addBox(2.5F, -1.4F, -4.3F, 1.0F, 1.4F, 1.0F, new CubeDeformation(0.0F)).texOffs(16, 62).addBox(-3.5F, -1.0F, -4.3F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(20, 62).addBox(-3.4F, 1.8F, -5.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 3.0F, -1.5F, 0.4887F, 0.0F, 0.0F));
        PartDefinition right_front_leg = root.addOrReplaceChild("right_front_leg", CubeListBuilder.create().texOffs(46, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.0F, -7.0F, -5.5F, -0.1047F, 0.0F, 0.0F));
        PartDefinition right_front_leg_lower = right_front_leg.addOrReplaceChild("right_front_leg_lower", CubeListBuilder.create().texOffs(52, 48).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(10, 48).addBox(-1.5F, 2.0F, -1.8F, 3.0F, 1.0F, 3.3F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.1396F, 0.0F, 0.0F));
        PartDefinition left_front_leg = root.addOrReplaceChild("left_front_leg", CubeListBuilder.create().texOffs(0, 40).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(58, 16).addBox(1.3F, 1.5F, -1.5F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, -7.0F, -5.5F, 0.0698F, 0.0F, 0.0F));
        PartDefinition left_front_leg_lower = left_front_leg.addOrReplaceChild("left_front_leg_lower", CubeListBuilder.create().texOffs(14, 54).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(24, 48).addBox(-1.5F, 2.0F, -1.8F, 3.0F, 1.0F, 3.3F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -0.0698F, 0.0F, 0.0F));
        PartDefinition right_hind_leg = root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create().texOffs(16, 40).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.5F, -7.0F, 6.5F, 0.0873F, 0.0F, 0.0F));
        PartDefinition right_hind_leg_lower = right_hind_leg.addOrReplaceChild("right_hind_leg_lower", CubeListBuilder.create().texOffs(26, 54).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(38, 48).addBox(-1.5F, 2.0F, -1.8F, 3.0F, 1.0F, 3.3F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -0.1047F, 0.0F, 0.0F));
        PartDefinition left_hind_leg = root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create().texOffs(32, 40).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.5F, -7.0F, 6.5F, -0.1396F, 0.0F, 0.0F));
        PartDefinition left_hind_leg_lower = left_hind_leg.addOrReplaceChild("left_hind_leg_lower", CubeListBuilder.create().texOffs(38, 54).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(0, 54).addBox(-1.5F, 2.0F, -1.8F, 3.0F, 1.0F, 3.3F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.1047F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        // 시선: 바라보는 방향을 따라감, 기본 자세의 기울기에 더함 (SRP 0.016 rad/도 ≈ 92%)
        this.head.yRot += netHeadYaw * ((float) Math.PI / 180F) * 0.92F;
        this.head.xRot += headPitch * ((float) Math.PI / 180F) * 0.92F;
        // 걷기: 이동 속도(limbSwing)에 맞춰 재생. 쫓는 중(aggro)이면 흥분 걷기
        boolean aggro = entity instanceof InfectedHogAnimated g && g.aggroAnimationState().isStarted();
        this.animateWalk(aggro ? InfectedHogAnimations.WALK_AGGRO : InfectedHogAnimations.WALK, limbSwing, limbSwingAmount, 2.0F, 2.5F);
        if (entity instanceof InfectedHogAnimated a) {
            this.animate(a.idleAnimationState(), InfectedHogAnimations.IDLE, ageInTicks);
            // 공격은 공격 태세 자세에서 시작해 그 자세로 끝나도록 짜여 있음 → 공격 길이 안에서는 태세를 멈춰 두 자세가 겹치지 않게
            boolean attacking = a.attackAnimationState().isStarted()
                    && a.attackAnimationState().getAccumulatedTime() < (long) (InfectedHogAnimations.ATTACK.lengthInSeconds() * 1000F);
            if (!attacking) {
                this.animate(a.aggroAnimationState(), InfectedHogAnimations.AGGRO, ageInTicks);
            }
            this.animate(a.attackAnimationState(), InfectedHogAnimations.ATTACK, ageInTicks);
            this.animate(a.hurtAnimationState(), InfectedHogAnimations.HURT, ageInTicks);
            this.animate(a.deathAnimationState(), InfectedHogAnimations.DEATH, ageInTicks);
        }
    }

    @Override
    public ModelPart root() {
        return this.root;
    }
}
