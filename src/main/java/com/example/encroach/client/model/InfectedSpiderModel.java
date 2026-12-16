package com.example.encroach.client.model;

import com.example.encroach.client.animation.InfectedSpiderAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;

/**
 * 잠식(Encroach) 감염 거미(infected_spider) — 새 모델(모델링 v2 승인본) · 모션 v3 8상태판. 몬스터 담당 Claude, 2026-12-16.
 * 박스 66 · 파트 49 · 텍스처 128x128. 다리 하나 = 벌림 leg → 허벅지 fem → 정강이 tib → 발끝 tar ×8, 배 abd1 → abd2(갈라진 반쪽 abd2_r/l) → abd3 → 꽁무니 spin_r/l.
 * Animated 인터페이스 · LAYER_LOCATION · 제네릭은 기존 엔티티 · 렌더러가 그대로 컴파일되도록 기존과 같게 둠.
 * 기존 모델의 mouth_eye 뼈는 새 모델에 없음 → setupAnim 에서 뺌(엔티티 · 렌더러는 부르지 않음).
 */
public class InfectedSpiderModel<T extends Entity & InfectedSpiderModel.Animated> extends HierarchicalModel<T> {
	/** 엔티티가 구현할 것. 상태는 서버가 동작을 시작하는 그 틱에 엔티티 이벤트로 클라이언트에서 start(tickCount). */
	public interface Animated {
		AnimationState idleState();      // 멈춰 있을 때 반복 (움직이면 stop)
		AnimationState biteState();      // 공격① BITE_HIT_TICK 에 판정
		AnimationState stabState();      // 공격② STAB_HIT_TICK 에 판정
		AnimationState webState();       // 공격③ WEB_FIRE_TICK 에 투사체 발사
		AnimationState hoistState();     // 공격④ 천장 끌어올리기 (반복, 끝나면 stop)
		AnimationState cocoonState();    // 고치 감싸기 (반복, 끝나면 stop)
		AnimationState hurtState();      // 피격 (hurt 이벤트마다 start)
		AnimationState deathState();     // 사망 (마지막 자세 유지)
		boolean isRunning();             // 추격·돌진 중 → RUN
		boolean isClimbing();            // 벽·천장에 붙어 있음 → CLIMB (렌더러가 몸을 면 쪽으로 세움)
	}

    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "infected_spider"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart mand_r;
    private final ModelPart mand_l;
    private final ModelPart abd1;
    private final ModelPart abd2;
    private final ModelPart abd2_r;
    private final ModelPart abd2_l;
    private final ModelPart abd3;
    private final ModelPart abd3_r;
    private final ModelPart spinx_r;
    private final ModelPart spin_r;
    private final ModelPart abd3_l;
    private final ModelPart spinx_l;
    private final ModelPart spin_l;
    private final ModelPart leg_l0;
    private final ModelPart fem_l0;
    private final ModelPart tib_l0;
    private final ModelPart tar_l0;
    private final ModelPart leg_l1;
    private final ModelPart fem_l1;
    private final ModelPart tib_l1;
    private final ModelPart tar_l1;
    private final ModelPart leg_l2;
    private final ModelPart fem_l2;
    private final ModelPart tib_l2;
    private final ModelPart tar_l2;
    private final ModelPart leg_l3;
    private final ModelPart fem_l3;
    private final ModelPart tib_l3;
    private final ModelPart tar_l3;

    public InfectedSpiderModel(ModelPart root) {
        this.root = root.getChild("root");
        this.body = this.root.getChild("body");
        this.head = this.root.getChild("body").getChild("head");
        this.mand_r = this.root.getChild("body").getChild("head").getChild("mand_r");
        this.mand_l = this.root.getChild("body").getChild("head").getChild("mand_l");
        this.abd1 = this.root.getChild("body").getChild("abd1");
        this.abd2 = this.root.getChild("body").getChild("abd1").getChild("abd2");
        this.abd2_r = this.root.getChild("body").getChild("abd1").getChild("abd2").getChild("abd2_r");
        this.abd2_l = this.root.getChild("body").getChild("abd1").getChild("abd2").getChild("abd2_l");
        this.abd3 = this.root.getChild("body").getChild("abd1").getChild("abd2").getChild("abd3");
        this.abd3_r = this.root.getChild("body").getChild("abd1").getChild("abd2").getChild("abd3").getChild("abd3_r");
        this.spinx_r = this.root.getChild("body").getChild("abd1").getChild("abd2").getChild("abd3").getChild("spinx_r");
        this.spin_r = this.root.getChild("body").getChild("abd1").getChild("abd2").getChild("abd3").getChild("spinx_r").getChild("spin_r");
        this.abd3_l = this.root.getChild("body").getChild("abd1").getChild("abd2").getChild("abd3").getChild("abd3_l");
        this.spinx_l = this.root.getChild("body").getChild("abd1").getChild("abd2").getChild("abd3").getChild("spinx_l");
        this.spin_l = this.root.getChild("body").getChild("abd1").getChild("abd2").getChild("abd3").getChild("spinx_l").getChild("spin_l");
        this.leg_l0 = this.root.getChild("body").getChild("leg_l0");
        this.fem_l0 = this.root.getChild("body").getChild("leg_l0").getChild("fem_l0");
        this.tib_l0 = this.root.getChild("body").getChild("leg_l0").getChild("fem_l0").getChild("tib_l0");
        this.tar_l0 = this.root.getChild("body").getChild("leg_l0").getChild("fem_l0").getChild("tib_l0").getChild("tar_l0");
        this.leg_l1 = this.root.getChild("body").getChild("leg_l1");
        this.fem_l1 = this.root.getChild("body").getChild("leg_l1").getChild("fem_l1");
        this.tib_l1 = this.root.getChild("body").getChild("leg_l1").getChild("fem_l1").getChild("tib_l1");
        this.tar_l1 = this.root.getChild("body").getChild("leg_l1").getChild("fem_l1").getChild("tib_l1").getChild("tar_l1");
        this.leg_l2 = this.root.getChild("body").getChild("leg_l2");
        this.fem_l2 = this.root.getChild("body").getChild("leg_l2").getChild("fem_l2");
        this.tib_l2 = this.root.getChild("body").getChild("leg_l2").getChild("fem_l2").getChild("tib_l2");
        this.tar_l2 = this.root.getChild("body").getChild("leg_l2").getChild("fem_l2").getChild("tib_l2").getChild("tar_l2");
        this.leg_l3 = this.root.getChild("body").getChild("leg_l3");
        this.fem_l3 = this.root.getChild("body").getChild("leg_l3").getChild("fem_l3");
        this.tib_l3 = this.root.getChild("body").getChild("leg_l3").getChild("fem_l3").getChild("tib_l3");
        this.tar_l3 = this.root.getChild("body").getChild("leg_l3").getChild("fem_l3").getChild("tib_l3").getChild("tar_l3");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(32, 22).addBox(-5.0F, -3.0F, -6.0F, 10.0F, 6.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(32, 52).addBox(-4.0F, -4.0F, -5.0F, 8.0F, 1.4F, 7.0F, new CubeDeformation(0.0F)).texOffs(0, 52).addBox(-3.6F, 2.8F, -5.6F, 7.2F, 0.6F, 7.6F, new CubeDeformation(0.0F)).texOffs(106, 80).addBox(-3.8F, 3.3F, -4.6F, 7.6F, 0.6F, 0.7F, new CubeDeformation(0.0F)).texOffs(26, 84).addBox(-3.8F, 3.3F, -2.8F, 7.6F, 0.6F, 0.7F, new CubeDeformation(0.0F)).texOffs(44, 84).addBox(-3.8F, 3.3F, -1.0F, 7.6F, 0.6F, 0.7F, new CubeDeformation(0.0F)).texOffs(62, 84).addBox(-3.8F, 3.3F, 0.8F, 7.6F, 0.6F, 0.7F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -12.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 40).addBox(-4.0F, -3.0F, -5.4F, 8.0F, 5.6F, 5.6F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, -6.0F, 0.1396F, 0.0F, 0.0F));
        PartDefinition mand_r = head.addOrReplaceChild("mand_r", CubeListBuilder.create().texOffs(86, 40).addBox(-1.3F, -1.2F, -5.4F, 2.6F, 3.6F, 5.6F, new CubeDeformation(0.0F)).texOffs(122, 40).addBox(1.2F, 1.1F, -5.0F, 1.0F, 0.9F, 1.0F, new CubeDeformation(0.0F)).texOffs(122, 68).addBox(1.2F, -0.1F, -3.8F, 1.0F, 0.9F, 1.0F, new CubeDeformation(0.0F)).texOffs(124, 80).addBox(1.2F, -1.3F, -2.6F, 1.0F, 0.9F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.6F, 0.8F, -4.6F, 0.0F, 0.2443F, 0.0F));
        PartDefinition mand_l = head.addOrReplaceChild("mand_l", CubeListBuilder.create().texOffs(104, 40).addBox(-1.3F, -1.2F, -5.4F, 2.6F, 3.6F, 5.6F, new CubeDeformation(0.0F)).texOffs(8, 88).addBox(-2.2F, 1.1F, -5.0F, 1.0F, 0.9F, 1.0F, new CubeDeformation(0.0F)).texOffs(12, 88).addBox(-2.2F, -0.1F, -3.8F, 1.0F, 0.9F, 1.0F, new CubeDeformation(0.0F)).texOffs(16, 88).addBox(-2.2F, -1.3F, -2.6F, 1.0F, 0.9F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.6F, 0.8F, -4.6F, 0.0F, -0.2443F, 0.0F));
        PartDefinition abd1 = body.addOrReplaceChild("abd1", CubeListBuilder.create().texOffs(48, 40).addBox(-3.5F, -3.0F, -0.4F, 7.0F, 6.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -0.4F, 3.0F, -0.3142F, 0.0F, 0.0F));
        PartDefinition abd2 = abd1.addOrReplaceChild("abd2", CubeListBuilder.create().texOffs(0, 22).addBox(-3.0F, -3.8F, 0.2F, 6.0F, 8.0F, 9.4F, new CubeDeformation(0.0F)).texOffs(88, 61).addBox(-0.8F, -5.6F, 1.8F, 2.2F, 2.2F, 2.2F, new CubeDeformation(0.0F)).texOffs(114, 68).addBox(-2.0F, -5.4F, 5.0F, 1.8F, 1.8F, 1.8F, new CubeDeformation(0.0F)).texOffs(110, 72).addBox(-1.0F, -5.3F, 7.2F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -0.2F, 4.2F, 0.1047F, 0.0F, 0.0F));
        PartDefinition abd2_r = abd2.addOrReplaceChild("abd2_r", CubeListBuilder.create().texOffs(0, 0).addBox(-5.7F, -11.0F, -5.4F, 5.7F, 11.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(68, 0).addBox(-0.5F, -10.6F, -4.8F, 0.5F, 10.0F, 9.8F, new CubeDeformation(0.0F)).texOffs(72, 40).addBox(-6.0F, -7.4F, -3.0F, 0.5F, 5.0F, 5.6F, new CubeDeformation(0.0F)).texOffs(78, 52).addBox(-6.3F, -3.6F, -3.2F, 0.7F, 0.6F, 6.0F, new CubeDeformation(0.0F)).texOffs(92, 52).addBox(-6.3F, -5.2F, -3.2F, 0.7F, 0.6F, 6.0F, new CubeDeformation(0.0F)).texOffs(106, 52).addBox(-6.3F, -6.8F, -3.2F, 0.7F, 0.6F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.8F, 5.0F, 4.8F, 0.0F, 0.0F, 0.3142F));
        PartDefinition abd2_l = abd2.addOrReplaceChild("abd2_l", CubeListBuilder.create().texOffs(34, 0).addBox(0.0F, -11.0F, -5.4F, 5.7F, 11.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(90, 0).addBox(0.0F, -10.6F, -4.8F, 0.5F, 10.0F, 9.8F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.8F, 5.0F, 4.8F, 0.0F, 0.0F, -0.3142F));
        PartDefinition abd2_l_r2 = abd2_l.addOrReplaceChild("abd2_l_r2", CubeListBuilder.create().texOffs(62, 52).addBox(-1.6F, -1.5F, -1.7F, 3.2F, 3.0F, 3.4F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.4F, -7.9F, -0.3F, 0.0F, 0.0F, 0.3142F));
        PartDefinition abd3 = abd2.addOrReplaceChild("abd3", CubeListBuilder.create().texOffs(28, 40).addBox(-2.0F, -2.6F, -0.2F, 4.0F, 5.6F, 5.6F, new CubeDeformation(0.0F)).texOffs(120, 52).addBox(-1.0F, -0.6F, 5.6F, 2.0F, 2.4F, 1.6F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.4F, 10.2F, 0.2443F, 0.0F, 0.0F));
        PartDefinition abd3_r = abd3.addOrReplaceChild("abd3_r", CubeListBuilder.create().texOffs(70, 22).addBox(-3.9F, -7.6F, -3.2F, 3.9F, 7.6F, 6.4F, new CubeDeformation(0.0F)).texOffs(112, 0).addBox(-0.5F, -7.2F, -2.8F, 0.5F, 6.6F, 5.6F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.6F, 3.6F, 2.6F, 0.0F, 0.0F, 0.4189F));
        PartDefinition spinx_r = abd3.addOrReplaceChild("spinx_r", CubeListBuilder.create(), PartPose.offsetAndRotation(-0.4F, 0.6F, 5.4F, 0.2793F, 0.0F, 0.0F));
        PartDefinition spin_r = spinx_r.addOrReplaceChild("spin_r", CubeListBuilder.create().texOffs(0, 61).addBox(-2.5F, -2.0F, 0.0F, 2.5F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5585F));
        PartDefinition abd3_l = abd3.addOrReplaceChild("abd3_l", CubeListBuilder.create().texOffs(92, 22).addBox(0.0F, -7.6F, -3.2F, 3.9F, 7.6F, 6.4F, new CubeDeformation(0.0F)).texOffs(114, 22).addBox(0.0F, -7.2F, -2.8F, 0.5F, 6.6F, 5.6F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.6F, 3.6F, 2.6F, 0.0F, 0.0F, -0.4189F));
        PartDefinition spinx_l = abd3.addOrReplaceChild("spinx_l", CubeListBuilder.create(), PartPose.offsetAndRotation(0.4F, 0.6F, 5.4F, 0.2793F, 0.0F, 0.0F));
        PartDefinition spin_l = spinx_l.addOrReplaceChild("spin_l", CubeListBuilder.create().texOffs(12, 61).addBox(0.0F, -2.0F, 0.0F, 2.5F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5585F));
        PartDefinition leg_r0 = body.addOrReplaceChild("leg_r0", CubeListBuilder.create(), PartPose.offsetAndRotation(-4.8F, 0.0F, -4.8F, 0.0F, -0.8727F, 0.0F));
        PartDefinition fem_r0 = leg_r0.addOrReplaceChild("fem_r0", CubeListBuilder.create().texOffs(28, 80).addBox(-11.0F, -0.8F, -0.8F, 11.0F, 1.6F, 1.6F, new CubeDeformation(0.0F)).texOffs(24, 61).addBox(-5.0F, -2.2F, -1.6F, 4.0F, 1.6F, 3.2F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5236F));
        PartDefinition tib_r0 = fem_r0.addOrReplaceChild("tib_r0", CubeListBuilder.create().texOffs(38, 72).addBox(-15.9285F, -0.64F, -0.64F, 15.9285F, 1.28F, 1.28F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-11.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.6406F));
        PartDefinition tar_r0 = tib_r0.addOrReplaceChild("tar_r0", CubeListBuilder.create().texOffs(118, 72).addBox(-3.0F, -0.45F, -0.45F, 3.0F, 0.9F, 0.9F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-15.9285F, 0.0F, 0.0F, 0.0F, 0.0F, -0.3491F));
        PartDefinition leg_r1 = body.addOrReplaceChild("leg_r1", CubeListBuilder.create(), PartPose.offsetAndRotation(-4.8F, 0.0F, -2.4F, 0.0F, -0.3142F, 0.0F));
        PartDefinition fem_r1 = leg_r1.addOrReplaceChild("fem_r1", CubeListBuilder.create().texOffs(100, 61).addBox(-12.0F, -0.85F, -0.85F, 12.0F, 1.7F, 1.7F, new CubeDeformation(0.0F)).texOffs(40, 61).addBox(-5.0F, -2.25F, -1.6F, 4.0F, 1.6F, 3.2F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5934F));
        PartDefinition tib_r1 = fem_r1.addOrReplaceChild("tib_r1", CubeListBuilder.create().texOffs(0, 68).addBox(-16.9961F, -0.68F, -0.68F, 16.9961F, 1.36F, 1.36F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-12.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.7453F));
        PartDefinition tar_r1 = tib_r1.addOrReplaceChild("tar_r1", CubeListBuilder.create().texOffs(80, 84).addBox(-3.0F, -0.45F, -0.45F, 3.0F, 0.9F, 0.9F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-16.9961F, 0.0F, 0.0F, 0.0F, 0.0F, -0.3142F));
        PartDefinition leg_r2 = body.addOrReplaceChild("leg_r2", CubeListBuilder.create(), PartPose.offsetAndRotation(-4.8F, 0.0F, 0.0F, 0.0F, 0.2443F, 0.0F));
        PartDefinition fem_r2 = leg_r2.addOrReplaceChild("fem_r2", CubeListBuilder.create().texOffs(72, 76).addBox(-12.0F, -0.85F, -0.85F, 12.0F, 1.7F, 1.7F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5934F));
        PartDefinition tib_r2 = fem_r2.addOrReplaceChild("tib_r2", CubeListBuilder.create().texOffs(38, 68).addBox(-16.9961F, -0.68F, -0.68F, 16.9961F, 1.36F, 1.36F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-12.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.7453F));
        PartDefinition tar_r2 = tib_r2.addOrReplaceChild("tar_r2", CubeListBuilder.create().texOffs(88, 84).addBox(-3.0F, -0.45F, -0.45F, 3.0F, 0.9F, 0.9F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-16.9961F, 0.0F, 0.0F, 0.0F, 0.0F, -0.3142F));
        PartDefinition leg_r3 = body.addOrReplaceChild("leg_r3", CubeListBuilder.create(), PartPose.offsetAndRotation(-4.8F, 0.0F, 2.4F, 0.0F, 0.8029F, 0.0F));
        PartDefinition fem_r3 = leg_r3.addOrReplaceChild("fem_r3", CubeListBuilder.create().texOffs(54, 80).addBox(-11.0F, -0.8F, -0.8F, 11.0F, 1.6F, 1.6F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5236F));
        PartDefinition tib_r3 = fem_r3.addOrReplaceChild("tib_r3", CubeListBuilder.create().texOffs(74, 72).addBox(-15.9285F, -0.64F, -0.64F, 15.9285F, 1.28F, 1.28F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-11.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.6406F));
        PartDefinition tar_r3 = tib_r3.addOrReplaceChild("tar_r3", CubeListBuilder.create().texOffs(96, 84).addBox(-3.0F, -0.45F, -0.45F, 3.0F, 0.9F, 0.9F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-15.9285F, 0.0F, 0.0F, 0.0F, 0.0F, -0.3491F));
        PartDefinition leg_l0 = body.addOrReplaceChild("leg_l0", CubeListBuilder.create(), PartPose.offsetAndRotation(4.8F, 0.0F, -4.8F, 0.0F, 0.8727F, 0.0F));
        PartDefinition fem_l0 = leg_l0.addOrReplaceChild("fem_l0", CubeListBuilder.create().texOffs(80, 80).addBox(0.0F, -0.8F, -0.8F, 11.0F, 1.6F, 1.6F, new CubeDeformation(0.0F)).texOffs(56, 61).addBox(1.0F, -2.2F, -1.6F, 4.0F, 1.6F, 3.2F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5236F));
        PartDefinition tib_l0 = fem_l0.addOrReplaceChild("tib_l0", CubeListBuilder.create().texOffs(0, 76).addBox(0.0F, -0.64F, -0.64F, 15.9285F, 1.28F, 1.28F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(11.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.6406F));
        PartDefinition tar_l0 = tib_l0.addOrReplaceChild("tar_l0", CubeListBuilder.create().texOffs(104, 84).addBox(0.0F, -0.45F, -0.45F, 3.0F, 0.9F, 0.9F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(15.9285F, 0.0F, 0.0F, 0.0F, 0.0F, 0.3491F));
        PartDefinition leg_l1 = body.addOrReplaceChild("leg_l1", CubeListBuilder.create(), PartPose.offsetAndRotation(4.8F, 0.0F, -2.4F, 0.0F, 0.3142F, 0.0F));
        PartDefinition fem_l1 = leg_l1.addOrReplaceChild("fem_l1", CubeListBuilder.create().texOffs(100, 76).addBox(0.0F, -0.85F, -0.85F, 12.0F, 1.7F, 1.7F, new CubeDeformation(0.0F)).texOffs(72, 61).addBox(1.0F, -2.25F, -1.6F, 4.0F, 1.6F, 3.2F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5934F));
        PartDefinition tib_l1 = fem_l1.addOrReplaceChild("tib_l1", CubeListBuilder.create().texOffs(76, 68).addBox(0.0F, -0.68F, -0.68F, 16.9961F, 1.36F, 1.36F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(12.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.7453F));
        PartDefinition tar_l1 = tib_l1.addOrReplaceChild("tar_l1", CubeListBuilder.create().texOffs(112, 84).addBox(0.0F, -0.45F, -0.45F, 3.0F, 0.9F, 0.9F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(16.9961F, 0.0F, 0.0F, 0.0F, 0.0F, 0.3142F));
        PartDefinition leg_l2 = body.addOrReplaceChild("leg_l2", CubeListBuilder.create(), PartPose.offsetAndRotation(4.8F, 0.0F, 0.0F, 0.0F, -0.2443F, 0.0F));
        PartDefinition fem_l2 = leg_l2.addOrReplaceChild("fem_l2", CubeListBuilder.create().texOffs(0, 80).addBox(0.0F, -0.85F, -0.85F, 12.0F, 1.7F, 1.7F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5934F));
        PartDefinition tib_l2 = fem_l2.addOrReplaceChild("tib_l2", CubeListBuilder.create().texOffs(0, 72).addBox(0.0F, -0.68F, -0.68F, 16.9961F, 1.36F, 1.36F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(12.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.7453F));
        PartDefinition tar_l2 = tib_l2.addOrReplaceChild("tar_l2", CubeListBuilder.create().texOffs(120, 84).addBox(0.0F, -0.45F, -0.45F, 3.0F, 0.9F, 0.9F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(16.9961F, 0.0F, 0.0F, 0.0F, 0.0F, 0.3142F));
        PartDefinition leg_l3 = body.addOrReplaceChild("leg_l3", CubeListBuilder.create(), PartPose.offsetAndRotation(4.8F, 0.0F, 2.4F, 0.0F, -0.8029F, 0.0F));
        PartDefinition fem_l3 = leg_l3.addOrReplaceChild("fem_l3", CubeListBuilder.create().texOffs(0, 84).addBox(0.0F, -0.8F, -0.8F, 11.0F, 1.6F, 1.6F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5236F));
        PartDefinition tib_l3 = fem_l3.addOrReplaceChild("tib_l3", CubeListBuilder.create().texOffs(36, 76).addBox(0.0F, -0.64F, -0.64F, 15.9285F, 1.28F, 1.28F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(11.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.6406F));
        PartDefinition tar_l3 = tib_l3.addOrReplaceChild("tar_l3", CubeListBuilder.create().texOffs(0, 88).addBox(0.0F, -0.45F, -0.45F, 3.0F, 0.9F, 0.9F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(15.9285F, 0.0F, 0.0F, 0.0F, 0.0F, 0.3491F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        if (entity.deathState().isStarted()) {           // 사망은 단독 (렌더러의 기본 사망 회전은 끔 — 사망 애니가 직접 뒤집혀 쓰러짐)
            this.animate(entity.deathState(), InfectedSpiderAnimations.DEATH, ageInTicks);
            return;
        }
        if (entity.isClimbing()) this.animateWalk(InfectedSpiderAnimations.CLIMB, limbSwing, limbSwingAmount, 1.6F, 2.5F);
        else if (entity.isRunning()) this.animateWalk(InfectedSpiderAnimations.RUN, limbSwing, limbSwingAmount, 1.0F, 2.5F);
        else this.animateWalk(InfectedSpiderAnimations.WALK, limbSwing, limbSwingAmount, 1.6F, 2.5F);
        this.animate(entity.idleState(), InfectedSpiderAnimations.IDLE, ageInTicks);
        this.animate(entity.cocoonState(), InfectedSpiderAnimations.COCOON, ageInTicks);
        this.animate(entity.hoistState(), InfectedSpiderAnimations.HOIST, ageInTicks);
        this.animate(entity.biteState(), InfectedSpiderAnimations.BITE, ageInTicks);
        this.animate(entity.stabState(), InfectedSpiderAnimations.STAB, ageInTicks);
        this.animate(entity.webState(), InfectedSpiderAnimations.SHOOT_WEB, ageInTicks);
        this.animate(entity.hurtState(), InfectedSpiderAnimations.HURT, ageInTicks);
        this.head.yRot += netHeadYaw * ((float) Math.PI / 180F) * 0.25F;   // 머리는 살짝만 따라 봄 (몸 전체가 돌아감)
        this.head.xRot += headPitch * ((float) Math.PI / 180F) * 0.2F;
    }

    @Override
    public ModelPart root() {
        return this.root;
    }
}
