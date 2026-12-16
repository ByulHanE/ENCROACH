// 잠식(Encroach) 감염 말(가칭) 모델 — 바탕 SRP 감염 말 + 5개 모드 요소 조금씩 · 바이러스 감염(자기 몸 조직 변이) · v4 목뼈 삭제 · 어깨 생살 줄임 · 텍스처 새로
// 몬스터 담당 Claude 작성 · NeoForge 1.21.1 (Mojang 이름) · 바닐라 LayerDefinition 형식
// 이름 · 등록 ID · 패키지는 아직 정해지지 않음 → 아래 TODO 칸만 바꾸면 됨
// 박스 50개 · 파트 23개 · 텍스처 128x128
package com.example.encroach.client.model;
import com.example.encroach.entity.infected.land.InfectedHorseAnimated;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class InfectedHorseModel<T extends Entity> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "infected_horse"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart body_lower;
    private final ModelPart pop_x0;
    private final ModelPart pop_x1;
    private final ModelPart pop_y0;
    private final ModelPart tail;
    private final ModelPart flap_r;
    private final ModelPart flap_l;
    private final ModelPart neck;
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

    public InfectedHorseModel(ModelPart root) {
        this.root = root.getChild("root");
        this.body = this.root.getChild("body");
        this.body_lower = this.root.getChild("body").getChild("body_lower");
        this.pop_x0 = this.root.getChild("body").getChild("body_lower").getChild("pop_x0");
        this.pop_x1 = this.root.getChild("body").getChild("body_lower").getChild("pop_x1");
        this.pop_y0 = this.root.getChild("body").getChild("body_lower").getChild("pop_y0");
        this.tail = this.root.getChild("body").getChild("body_lower").getChild("tail");
        this.flap_r = this.root.getChild("body").getChild("flap_r");
        this.flap_l = this.root.getChild("body").getChild("flap_l");
        this.neck = this.root.getChild("body").getChild("neck");
        this.head = this.root.getChild("body").getChild("neck").getChild("head");
        this.jaw = this.root.getChild("body").getChild("neck").getChild("head").getChild("jaw");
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
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5.5F, -6.6F, -10.0F, 11.0F, 12.4F, 9.4F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -17.0F, 0.0F));
        PartDefinition body_lower = body.addOrReplaceChild("body_lower", CubeListBuilder.create().texOffs(42, 0).addBox(-4.2F, -4.0F, -1.1F, 8.4F, 9.6F, 10.4F, new CubeDeformation(0.0F)).texOffs(82, 0).addBox(-5.5F, -5.0F, 7.9F, 11.0F, 11.2F, 6.4F, new CubeDeformation(0.0F)).texOffs(102, 51).addBox(-4.9F, -2.0F, 0.9F, 0.9F, 6.0F, 0.9F, new CubeDeformation(0.0F)).texOffs(106, 51).addBox(-4.9F, -2.0F, 3.3F, 0.9F, 6.0F, 0.9F, new CubeDeformation(0.0F)).texOffs(110, 51).addBox(-4.9F, -2.0F, 5.7F, 0.9F, 6.0F, 0.9F, new CubeDeformation(0.0F)).texOffs(0, 59).addBox(0.0F, -6.2F, -1.4F, 4.4F, 1.8F, 3.6F, new CubeDeformation(0.0F)).texOffs(18, 59).addBox(-5.3F, -5.8F, 8.4F, 4.0F, 1.2F, 4.0F, new CubeDeformation(0.0F)).texOffs(56, 59).addBox(4.4F, 2.0F, 6.5F, 1.4F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(62, 59).addBox(4.4F, 0.0F, 6.3F, 1.4F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(68, 59).addBox(-6.0F, 3.8F, 10.5F, 1.4F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -1.5F));
        PartDefinition body_lower_r7 = body_lower.addOrReplaceChild("body_lower_r7", CubeListBuilder.create().texOffs(60, 41).addBox(-2.5F, -3.4F, -2.3F, 5.0F, 3.4F, 4.6F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.3F, -3.6F, 10.9F, 0.0F, 0.0F, -0.2443F));
        PartDefinition pop_x0 = body_lower.addOrReplaceChild("pop_x0", CubeListBuilder.create().texOffs(34, 59).addBox(-1.0F, -0.8F, -0.6F, 1.6F, 1.6F, 1.4F, new CubeDeformation(0.0F)), PartPose.offset(-4.6F, 1.0F, 7.7F));
        PartDefinition pop_x1 = body_lower.addOrReplaceChild("pop_x1", CubeListBuilder.create().texOffs(42, 59).addBox(-0.8F, -0.8F, -0.7F, 1.6F, 1.6F, 1.4F, new CubeDeformation(0.0F)), PartPose.offset(4.6F, 2.0F, 2.5F));
        PartDefinition pop_y0 = body_lower.addOrReplaceChild("pop_y0", CubeListBuilder.create().texOffs(114, 51).addBox(-0.7F, -0.8F, -0.7F, 1.4F, 2.2F, 1.4F, new CubeDeformation(0.0F)), PartPose.offset(-0.8F, -5.4F, 3.0F));
        PartDefinition tail = body_lower.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(110, 41).addBox(-1.1F, 0.0F, -1.0F, 2.2F, 5.0F, 2.2F, new CubeDeformation(0.0F)).texOffs(122, 41).addBox(-0.5F, 5.0F, -0.4F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -3.6F, 14.1F, 0.5585F, 0.0F, 0.0F));
        PartDefinition flap_r = body.addOrReplaceChild("flap_r", CubeListBuilder.create().texOffs(112, 23).addBox(-0.8F, -2.4F, -2.4F, 1.6F, 4.8F, 4.8F, new CubeDeformation(0.0F)), PartPose.offset(-5.0F, -1.0F, -4.0F));
        PartDefinition flap_l = body.addOrReplaceChild("flap_l", CubeListBuilder.create().texOffs(46, 41).addBox(-0.8F, -2.4F, -2.4F, 1.6F, 4.8F, 4.8F, new CubeDeformation(0.0F)), PartPose.offset(5.0F, -1.0F, -4.0F));
        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(0, 23).addBox(-2.5F, -12.0F, -2.2F, 5.0F, 12.5F, 4.4F, new CubeDeformation(0.0F)).texOffs(22, 51).addBox(-2.4F, -12.1F, -3.6F, 4.8F, 3.6F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -3.5F, -8.0F, 0.5934F, 0.0F, 0.0F));
        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(20, 23).addBox(-3.0F, -2.8F, -6.6F, 6.0F, 5.2F, 7.2F, new CubeDeformation(0.0F)).texOffs(24, 41).addBox(-2.5F, -0.2F, -12.4F, 5.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(74, 59).addBox(1.1F, 2.9F, -12.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(78, 59).addBox(-0.5F, 2.9F, -12.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(82, 59).addBox(-2.1F, 2.9F, -12.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(86, 59).addBox(-2.5F, 2.9F, -10.4F, 0.9F, 1.0F, 0.9F, new CubeDeformation(0.0F)).texOffs(90, 59).addBox(1.6F, 2.9F, -10.4F, 0.9F, 1.0F, 0.9F, new CubeDeformation(0.0F)).texOffs(94, 59).addBox(-2.5F, 2.9F, -8.8F, 0.9F, 1.0F, 0.9F, new CubeDeformation(0.0F)).texOffs(98, 59).addBox(1.6F, 2.9F, -8.8F, 0.9F, 1.0F, 0.9F, new CubeDeformation(0.0F)).texOffs(0, 41).addBox(-2.9F, 2.2F, -6.4F, 5.8F, 3.2F, 5.6F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -11.5F, -0.6F, -0.3491F, 0.0F, 0.0F));
        PartDefinition head_r2 = head.addOrReplaceChild("head_r2", CubeListBuilder.create().texOffs(122, 51).addBox(-1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.9F, -2.6F, -0.9F, -0.1396F, 0.0F, 0.1745F));
        PartDefinition head_r3 = head.addOrReplaceChild("head_r3", CubeListBuilder.create().texOffs(50, 59).addBox(-1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.9F, -2.6F, -0.9F, -0.1396F, 0.0F, -0.1745F));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 51).addBox(-2.5F, 0.0F, -5.6F, 5.0F, 1.8F, 5.6F, new CubeDeformation(0.0F)).texOffs(102, 59).addBox(1.0F, -1.0F, -5.2F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(106, 59).addBox(-0.5F, -1.0F, -5.2F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(110, 59).addBox(-2.0F, -1.0F, -5.2F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(114, 59).addBox(-0.5F, 1.8F, -4.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.6F, -6.4F, 0.4538F, 0.0F, 0.0F));
        PartDefinition right_front_leg = root.addOrReplaceChild("right_front_leg", CubeListBuilder.create().texOffs(84, 23).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.6F, -16.0F, -8.6F));
        PartDefinition right_front_leg_lower = right_front_leg.addOrReplaceChild("right_front_leg_lower", CubeListBuilder.create().texOffs(118, 0).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 5.9F, 3.0F, new CubeDeformation(0.0F)).texOffs(38, 51).addBox(-2.0F, 5.5F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 7.5F, 0.0F));
        PartDefinition left_front_leg = root.addOrReplaceChild("left_front_leg", CubeListBuilder.create().texOffs(98, 23).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(3.6F, -16.0F, -8.6F));
        PartDefinition left_front_leg_lower = left_front_leg.addOrReplaceChild("left_front_leg_lower", CubeListBuilder.create().texOffs(80, 41).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 5.9F, 3.0F, new CubeDeformation(0.0F)).texOffs(54, 51).addBox(-2.0F, 5.5F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 7.5F, 0.0F));
        PartDefinition right_hind_leg = root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create().texOffs(48, 23).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 8.9F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.8F, -17.0F, 11.2F));
        PartDefinition right_hind_leg_lower = right_hind_leg.addOrReplaceChild("right_hind_leg_lower", CubeListBuilder.create().texOffs(90, 41).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(70, 51).addBox(-2.0F, 5.6F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 8.4F, 0.0F));
        PartDefinition left_hind_leg = root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create().texOffs(66, 23).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 8.9F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(3.8F, -17.0F, 11.2F));
        PartDefinition left_hind_leg_lower = left_hind_leg.addOrReplaceChild("left_hind_leg_lower", CubeListBuilder.create().texOffs(100, 41).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(86, 51).addBox(-2.0F, 5.6F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 8.4F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        // 시선: 바라보는 방향을 따라감, 기본 자세의 기울기에 더함 (SRP 0.016 rad/도 ≈ 92%)
        this.head.yRot += netHeadYaw * ((float) Math.PI / 180F) * 0.92F;
        this.head.xRot += headPitch * ((float) Math.PI / 180F) * 0.92F;
        // 걷기: 이동 속도(limbSwing)에 맞춰 재생. 쫓는 중(aggro)이면 흥분 걷기
        boolean aggro = entity instanceof InfectedHorseAnimated g && g.aggroAnimationState().isStarted();
        this.animateWalk(aggro ? InfectedHorseAnimations.WALK_AGGRO : InfectedHorseAnimations.WALK, limbSwing, limbSwingAmount, 2.0F, 2.5F);
        if (entity instanceof InfectedHorseAnimated a) {
            this.animate(a.idleAnimationState(), InfectedHorseAnimations.IDLE, ageInTicks);
            // 공격은 공격 태세 자세에서 시작해 그 자세로 끝나도록 짜여 있음 → 공격 길이 안에서는 태세를 멈춰 두 자세가 겹치지 않게
            boolean attacking = a.attackAnimationState().isStarted()
                    && a.attackAnimationState().getAccumulatedTime() < (long) (InfectedHorseAnimations.ATTACK.lengthInSeconds() * 1000F);
            if (!attacking) {
                this.animate(a.aggroAnimationState(), InfectedHorseAnimations.AGGRO, ageInTicks);
            }
            this.animate(a.attackAnimationState(), InfectedHorseAnimations.ATTACK, ageInTicks);
            this.animate(a.hurtAnimationState(), InfectedHorseAnimations.HURT, ageInTicks);
            this.animate(a.deathAnimationState(), InfectedHorseAnimations.DEATH, ageInTicks);
        }
    }

    @Override
    public ModelPart root() {
        return this.root;
    }
}
