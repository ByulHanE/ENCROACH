// 잠식(Encroach) 감염 양(가칭) 모델 — SRP 전체 참고 · 바이러스 감염(자기 몸 조직 변이) · 털 군데군데 빠짐 · 세로로 갈라진 턱
// 몬스터 담당 Claude 작성 · NeoForge 1.21.1 (Mojang 이름) · 바닐라 LayerDefinition 형식
// 이름 · 등록 ID · 패키지는 아직 정해지지 않음 → 아래 TODO 칸만 바꾸면 됨
// 박스 66개 · 파트 23개 · 텍스처 128x64
package com.example.encroach.client.model;
import com.example.encroach.entity.infected.land.InfectedSheepAnimated;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class InfectedSheepModel<T extends Entity> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "infected_sheep"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart pop_y0;
    private final ModelPart pop_y1;
    private final ModelPart pop_y2;
    private final ModelPart pop_x0;
    private final ModelPart pop_x1;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart jaw_r;
    private final ModelPart jaw_l;
    private final ModelPart leg_fr;
    private final ModelPart shin_fr;
    private final ModelPart leg_fl;
    private final ModelPart shin_fl;
    private final ModelPart leg_br;
    private final ModelPart shin_br;
    private final ModelPart leg_bl;
    private final ModelPart shin_bl;

    public InfectedSheepModel(ModelPart root) {
        this.root = root.getChild("root");
        this.body = this.root.getChild("body");
        this.pop_y0 = this.root.getChild("body").getChild("pop_y0");
        this.pop_y1 = this.root.getChild("body").getChild("pop_y1");
        this.pop_y2 = this.root.getChild("body").getChild("pop_y2");
        this.pop_x0 = this.root.getChild("body").getChild("pop_x0");
        this.pop_x1 = this.root.getChild("body").getChild("pop_x1");
        this.head = this.root.getChild("body").getChild("head");
        this.jaw = this.root.getChild("body").getChild("head").getChild("jaw");
        this.jaw_r = this.root.getChild("body").getChild("head").getChild("jaw").getChild("jaw_r");
        this.jaw_l = this.root.getChild("body").getChild("head").getChild("jaw").getChild("jaw_l");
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
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -9.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(32, 0).addBox(-3.0F, -2.7F, -2.0F, 6.0F, 6.4F, 8.0F, new CubeDeformation(0.0F)).texOffs(60, 0).addBox(-4.0F, -3.7F, 4.4F, 8.0F, 6.6F, 4.4F, new CubeDeformation(0.0F)).texOffs(84, 27).addBox(-2.5F, -5.0F, -10.5F, 5.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(48, 27).addBox(3.0F, -1.0F, -7.0F, 1.6F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(100, 36).addBox(0.8F, -4.0F, 0.0F, 1.0F, 1.5F, 1.0F, new CubeDeformation(0.0F)).texOffs(104, 36).addBox(-1.6F, -4.5F, 2.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(108, 36).addBox(-0.6F, -4.0F, 5.5F, 1.0F, 1.5F, 1.0F, new CubeDeformation(0.0F)).texOffs(82, 42).addBox(-3.0F, -4.5F, 6.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(112, 36).addBox(2.0F, -5.0F, 7.2F, 1.0F, 1.5F, 1.0F, new CubeDeformation(0.0F)).texOffs(40, 42).addBox(-4.0F, 0.0F, 0.5F, 1.5F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(46, 42).addBox(-4.0F, 1.5F, 3.5F, 1.5F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(52, 42).addBox(2.5F, 0.5F, 2.0F, 1.5F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(58, 42).addBox(3.5F, -1.5F, 5.5F, 1.5F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(64, 42).addBox(-5.0F, -2.5F, 6.0F, 1.5F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(122, 16).addBox(0.0F, 0.5F, 8.5F, 1.0F, 1.0F, 1.5F, new CubeDeformation(0.0F)).texOffs(122, 27).addBox(-2.2F, -2.0F, 8.5F, 1.0F, 1.0F, 1.2F, new CubeDeformation(0.0F)).texOffs(86, 42).addBox(-2.5F, 3.8F, -7.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(90, 42).addBox(1.0F, 3.3F, 2.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(94, 42).addBox(-3.0F, 3.3F, 7.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -15.0F, 0.0F));
        PartDefinition body_r4 = body.addOrReplaceChild("body_r4", CubeListBuilder.create().texOffs(88, 36).addBox(-1.5F, -2.0F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, -3.5F, -7.0F, 0.0F, 0.0F, -0.2094F));
        PartDefinition body_r5 = body.addOrReplaceChild("body_r5", CubeListBuilder.create().texOffs(64, 36).addBox(-1.5F, -1.6F, -2.0F, 3.0F, 1.6F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.5F, -3.6F, -4.0F, -0.1396F, 0.0F, 0.1047F));
        PartDefinition body_r7 = body.addOrReplaceChild("body_r7", CubeListBuilder.create().texOffs(46, 16).addBox(-1.5F, -2.5F, -2.5F, 3.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.9F, 0.0F, -5.0F, -0.2094F, 0.0F, 0.0F));
        PartDefinition pop_y0 = body.addOrReplaceChild("pop_y0", CubeListBuilder.create().texOffs(116, 36).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -3.5F, -1.0F));
        PartDefinition pop_y1 = body.addOrReplaceChild("pop_y1", CubeListBuilder.create().texOffs(120, 36).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-1.8F, -4.5F, 5.3F));
        PartDefinition pop_y2 = body.addOrReplaceChild("pop_y2", CubeListBuilder.create().texOffs(124, 36).addBox(-0.5F, -0.9F, -0.5F, 1.0F, 1.8F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(2.1F, -4.4F, 5.9F));
        PartDefinition pop_x0 = body.addOrReplaceChild("pop_x0", CubeListBuilder.create().texOffs(70, 42).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.5F, -1.0F, 2.5F));
        PartDefinition pop_x1 = body.addOrReplaceChild("pop_x1", CubeListBuilder.create().texOffs(76, 42).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(4.5F, 0.5F, 6.5F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(86, 0).addBox(-3.0F, -5.0F, -6.5F, 6.0F, 5.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(16, 16).addBox(-3.6F, -5.9F, -5.2F, 7.2F, 2.8F, 6.2F, new CubeDeformation(0.0F)).texOffs(62, 16).addBox(-3.8F, -3.5F, -4.6F, 1.2F, 3.2F, 5.2F, new CubeDeformation(0.0F)).texOffs(98, 27).addBox(-3.4F, -4.5F, -0.4F, 4.0F, 4.2F, 1.2F, new CubeDeformation(0.0F)).texOffs(98, 42).addBox(1.9F, -0.1F, -6.2F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(102, 42).addBox(0.7F, -0.1F, -6.2F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(106, 42).addBox(-0.5F, -0.1F, -6.2F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(110, 42).addBox(-1.7F, -0.1F, -6.2F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(114, 42).addBox(-2.9F, -0.1F, -6.2F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 42).addBox(2.3F, -0.1F, -5.0F, 1.0F, 1.3F, 1.0F, new CubeDeformation(0.0F)).texOffs(4, 42).addBox(-3.3F, -0.1F, -5.0F, 1.0F, 1.3F, 1.0F, new CubeDeformation(0.0F)).texOffs(8, 42).addBox(2.3F, -0.1F, -3.6F, 1.0F, 1.3F, 1.0F, new CubeDeformation(0.0F)).texOffs(12, 42).addBox(-3.3F, -0.1F, -3.6F, 1.0F, 1.3F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.5F, -10.0F, 0.1396F, 0.0F, 0.0F));
        PartDefinition head_r4 = head.addOrReplaceChild("head_r4", CubeListBuilder.create().texOffs(78, 36).addBox(-1.5F, -1.0F, -1.0F, 1.5F, 2.5F, 2.5F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.6F, -3.5F, -1.0F, 0.0F, 0.0F, 0.2618F));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(110, 27).addBox(-0.4F, 0.2F, -5.0F, 0.8F, 1.6F, 4.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.192F, 0.0F, 0.0F));
        PartDefinition jaw_r = jaw.addOrReplaceChild("jaw_r", CubeListBuilder.create().texOffs(12, 27).addBox(-2.85F, -1.0F, -5.5F, 3.0F, 2.0F, 5.5F, new CubeDeformation(0.0F)).texOffs(16, 42).addBox(-0.85F, -2.2F, -5.3F, 1.0F, 1.2F, 1.0F, new CubeDeformation(0.0F)).texOffs(20, 42).addBox(-0.85F, -2.5F, -3.9F, 1.0F, 1.5F, 1.0F, new CubeDeformation(0.0F)).texOffs(24, 42).addBox(-0.85F, -2.2F, -2.5F, 1.0F, 1.2F, 1.0F, new CubeDeformation(0.0F)).texOffs(118, 42).addBox(-2.05F, -2.0F, -5.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(122, 42).addBox(-2.3F, 0.9F, -5.2F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.3F, 1.0F, 0.0F, 0.2793F, 0.384F, 0.2094F));
        PartDefinition jaw_l = jaw.addOrReplaceChild("jaw_l", CubeListBuilder.create().texOffs(30, 27).addBox(-0.15F, -1.0F, -5.5F, 3.0F, 2.0F, 5.5F, new CubeDeformation(0.0F)).texOffs(28, 42).addBox(-0.15F, -2.2F, -5.3F, 1.0F, 1.2F, 1.0F, new CubeDeformation(0.0F)).texOffs(32, 42).addBox(-0.15F, -2.5F, -3.9F, 1.0F, 1.5F, 1.0F, new CubeDeformation(0.0F)).texOffs(36, 42).addBox(-0.15F, -2.2F, -2.5F, 1.0F, 1.2F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 45).addBox(1.05F, -2.0F, -5.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.3F, 1.0F, 0.0F, 0.0698F, -0.3316F, -0.2094F));
        PartDefinition leg_fr = root.addOrReplaceChild("leg_fr", CubeListBuilder.create().texOffs(78, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.8F, -13.0F, -5.2F, -0.0873F, 0.0F, 0.0F));
        PartDefinition shin_fr = leg_fr.addOrReplaceChild("shin_fr", CubeListBuilder.create().texOffs(110, 16).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.8F, 3.0F, new CubeDeformation(0.0F)).texOffs(0, 36).addBox(-1.7F, 5.8F, -1.9F, 3.4F, 1.2F, 3.4F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.1047F, 0.0F, 0.0F));
        PartDefinition leg_fl = root.addOrReplaceChild("leg_fl", CubeListBuilder.create().texOffs(94, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.8F, -13.0F, -5.2F, 0.0698F, 0.0F, 0.0F));
        PartDefinition shin_fl = leg_fl.addOrReplaceChild("shin_fl", CubeListBuilder.create().texOffs(0, 27).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.8F, 3.0F, new CubeDeformation(0.0F)).texOffs(16, 36).addBox(-1.7F, 5.8F, -1.9F, 3.4F, 1.2F, 3.4F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -0.0524F, 0.0F, 0.0F));
        PartDefinition leg_br = root.addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(112, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.0F, -13.0F, 6.9F, 0.0698F, 0.0F, 0.0F));
        PartDefinition shin_br = leg_br.addOrReplaceChild("shin_br", CubeListBuilder.create().texOffs(60, 27).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 4.8F, 3.0F, new CubeDeformation(0.0F)).texOffs(32, 36).addBox(-1.7F, 4.8F, -1.9F, 3.4F, 1.2F, 3.4F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, -0.0873F, 0.0F, 0.0F));
        PartDefinition leg_bl = root.addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, -13.0F, 6.9F, -0.1047F, 0.0F, 0.0F));
        PartDefinition shin_bl = leg_bl.addOrReplaceChild("shin_bl", CubeListBuilder.create().texOffs(72, 27).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 4.8F, 3.0F, new CubeDeformation(0.0F)).texOffs(48, 36).addBox(-1.7F, 4.8F, -1.9F, 3.4F, 1.2F, 3.4F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.1222F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        // 시선: 바라보는 방향을 따라감, 기본 자세의 기울기에 더함
        this.head.yRot += netHeadYaw * ((float) Math.PI / 180F) * 0.92F;   // SRP InfSheep: 0.016 rad/도 ≈ 92%
        this.head.xRot += headPitch * ((float) Math.PI / 180F) * 0.92F;
        // 걷기: 이동 속도(limbSwing)에 맞춰 재생. 쫓는 중(aggro)이면 흥분 걷기
        boolean aggro = entity instanceof InfectedSheepAnimated g && g.aggroAnimationState().isStarted();
        this.animateWalk(aggro ? InfectedSheepAnimations.WALK_AGGRO : InfectedSheepAnimations.WALK, limbSwing, limbSwingAmount, 2.0F, 2.5F);
        if (entity instanceof InfectedSheepAnimated a) {
            this.animate(a.idleAnimationState(), InfectedSheepAnimations.IDLE, ageInTicks);
            // 공격 중에는 공격 태세를 멈춤 — 공격 애니메이션은 기본 자세 기준으로 짜여 있어 둘이 겹치면 턱 · 고개가 과하게 꺾임
            // (AnimationState 는 stop() 전까지 '시작됨'으로 남으므로, 공격 길이 0.5초 안에 있을 때만 공격 중으로 봄)
            boolean attacking = a.attackAnimationState().isStarted()
                    && a.attackAnimationState().getAccumulatedTime() < (long) (InfectedSheepAnimations.ATTACK.lengthInSeconds() * 1000F);
            if (!attacking) {
                this.animate(a.aggroAnimationState(), InfectedSheepAnimations.AGGRO, ageInTicks);
            }
            this.animate(a.attackAnimationState(), InfectedSheepAnimations.ATTACK, ageInTicks);
            this.animate(a.hurtAnimationState(), InfectedSheepAnimations.HURT, ageInTicks);
            this.animate(a.deathAnimationState(), InfectedSheepAnimations.DEATH, ageInTicks);
        }
    }

    @Override
    public ModelPart root() {
        return this.root;
    }
}
