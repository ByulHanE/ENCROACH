package com.example.encroach.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import com.example.encroach.client.animation.BlackDivisionWedgeAnimations;

/**
 * black_division_wedge — 자동 생성 모델 (Blockbench 좌표 → NeoForge 1.21.1).
 * 같은 폴더의 black_division_wedge.bbmodel 과 내용이 같다. 텍스처: textures/black_division_wedge.png (128x64).
 * 뼈 이름·회전 중심은 README.md 의 표를 따른다. 애니메이션은 setupAnim 에서 이 뼈들을 움직여 구현한다.
 */
public class BlackDivisionWedgeModel<T extends Entity & BlackDivisionWedgeModel.Animated> extends HierarchicalModel<T> implements ArmedModel {
	/** 엔티티가 구현할 것. 상태는 서버가 동작을 시작하는 그 틱에 엔티티 이벤트로 클라이언트에서 start(tickCount). */
	public interface Animated {
		AnimationState idleState();
		AnimationState runState();
		AnimationState aimState();
		AnimationState fireState();
		AnimationState leanLeftState();
		AnimationState leanRightState();
		AnimationState reloadState();
		AnimationState throwState();
		AnimationState meleeState();
		AnimationState hurtState();
		AnimationState deathState();
		AnimationState signalState();
		AnimationState tauntLaughState();
		AnimationState healState();
		AnimationState coughState();
		AnimationState jamClearState();
		AnimationState inspectState();
	}

	public static final ModelLayerLocation LAYER_LOCATION =
			new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "black_division_wedge"), "main");
	private final ModelPart root;
	private final ModelPart body_lower;
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart face_detail;
	private final ModelPart right_arm;
	private final ModelPart right_arm_lower;
	private final ModelPart left_arm;
	private final ModelPart left_arm_lower;
	private final ModelPart right_leg;
	private final ModelPart right_leg_lower;
	private final ModelPart left_leg;
	private final ModelPart left_leg_lower;

	public BlackDivisionWedgeModel(ModelPart root) {
		this.root = root;
		this.body_lower = root.getChild("body_lower");
		this.body = this.body_lower.getChild("body");
		this.head = this.body.getChild("head");
		this.face_detail = this.head.getChild("face_detail");
		this.right_arm = this.body.getChild("right_arm");
		this.right_arm_lower = this.right_arm.getChild("right_arm_lower");
		this.left_arm = this.body.getChild("left_arm");
		this.left_arm_lower = this.left_arm.getChild("left_arm_lower");
		this.right_leg = this.body_lower.getChild("right_leg");
		this.right_leg_lower = this.right_leg.getChild("right_leg_lower");
		this.left_leg = this.body_lower.getChild("left_leg");
		this.left_leg_lower = this.left_leg.getChild("left_leg_lower");
		this.buildGearPaths();   // TacGear 장비 층용 뼈 경로 · 바닐라 자리 보정
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition body_lower = partdefinition.addOrReplaceChild("body_lower", CubeListBuilder.create()
				.texOffs(32, 0).addBox(-4F, -6F, -2F, 8F, 6F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
		PartDefinition body = body_lower.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(56, 0).addBox(-4F, -6F, -2F, 8F, 6F, 4F, new CubeDeformation(0F))
				.texOffs(80, 16).addBox(-3.1F, -1F, -1.9F, 7F, 2F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -6F, 0F, 0F, 0F, 0F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-4F, -8F, -4F, 8F, 8F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -6F, 0F, 0F, 0F, 0F));
		PartDefinition face_detail = head.addOrReplaceChild("face_detail", CubeListBuilder.create()
				.texOffs(42, 26).addBox(1F, -6F, -5F, 3F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(50, 26).addBox(-4F, -6F, -5F, 3F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(36, 26).addBox(-1F, -4F, -5F, 2F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(58, 26).addBox(-3F, -2F, -5F, 6F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(72, 26).addBox(2F, -1F, -5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(76, 26).addBox(-3F, -1F, -5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(24, 26).addBox(-4.5F, -5F, -1F, 1F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(30, 26).addBox(3.5F, -5F, -1F, 1F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(80, 0).addBox(-2F, 0F, -2F, 4F, 6F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-6F, -6F, 0F, 0F, 0F, 0F));
		PartDefinition right_arm_lower = right_arm.addOrReplaceChild("right_arm_lower", CubeListBuilder.create()
				.texOffs(96, 0).addBox(-2F, 0F, -2F, 4F, 6F, 4F, new CubeDeformation(0F))
				.texOffs(100, 16).addBox(-1.1F, -1F, -1.9F, 3F, 2F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 6F, 0F, 0F, 0F, 0F));
		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(112, 0).addBox(-2F, 0F, -2F, 4F, 6F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(6F, -6F, 0F, 0F, 0F, 0F));
		PartDefinition left_arm_lower = left_arm.addOrReplaceChild("left_arm_lower", CubeListBuilder.create()
				.texOffs(0, 16).addBox(-2F, 0F, -2F, 4F, 6F, 4F, new CubeDeformation(0F))
				.texOffs(112, 16).addBox(-1.1F, -1F, -1.9F, 3F, 2F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 6F, 0F, 0F, 0F, 0F));
		PartDefinition right_leg = body_lower.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(16, 16).addBox(-2F, 0F, -2F, 4F, 6F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-2F, 0F, 0F, 0F, 0F, 0F));
		PartDefinition right_leg_lower = right_leg.addOrReplaceChild("right_leg_lower", CubeListBuilder.create()
				.texOffs(32, 16).addBox(-2F, 0F, -2F, 4F, 6F, 4F, new CubeDeformation(0F))
				.texOffs(0, 26).addBox(-1.1F, -1F, -1.9F, 3F, 2F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 6F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = body_lower.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(48, 16).addBox(-2F, 0F, -2F, 4F, 6F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(2F, 0F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg_lower = left_leg.addOrReplaceChild("left_leg_lower", CubeListBuilder.create()
				.texOffs(64, 16).addBox(-2F, 0F, -2F, 4F, 6F, 4F, new CubeDeformation(0F))
				.texOffs(12, 26).addBox(-1.1F, -1F, -1.9F, 3F, 2F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 6F, 0F, 0F, 0F, 0F));

		return LayerDefinition.create(meshdefinition, 128, 64);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(T e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		if (e.deathState().isStarted()) { this.animate(e.deathState(), BlackDivisionWedgeAnimations.DEATH, ageInTicks); return; }
		// 다리 층 — 달리기 상태면 달리기, 아니면 이동량(limbSwing)으로 걷기
		if (e.runState().isStarted()) this.animate(e.runState(), BlackDivisionWedgeAnimations.RUN, ageInTicks);
		else this.animateWalk(BlackDivisionWedgeAnimations.WALK, limbSwing, limbSwingAmount, 2.0F, 2.5F);
		// 상체 층 — 한 번 동작(사격 · 재장전 · 투척 · 근접) → 린 · 조준(유지) → 대기
		if (playing(e.fireState(), BlackDivisionWedgeAnimations.FIRE, ageInTicks)) this.animate(e.fireState(), BlackDivisionWedgeAnimations.FIRE, ageInTicks);
		else if (playing(e.reloadState(), BlackDivisionWedgeAnimations.RELOAD, ageInTicks)) this.animate(e.reloadState(), BlackDivisionWedgeAnimations.RELOAD, ageInTicks);
		else if (playing(e.throwState(), BlackDivisionWedgeAnimations.THROW, ageInTicks)) this.animate(e.throwState(), BlackDivisionWedgeAnimations.THROW, ageInTicks);
		else if (playing(e.meleeState(), BlackDivisionWedgeAnimations.MELEE, ageInTicks)) this.animate(e.meleeState(), BlackDivisionWedgeAnimations.MELEE, ageInTicks);
		else if (playing(e.jamClearState(), BlackDivisionWedgeAnimations.JAM_CLEAR, ageInTicks)) this.animate(e.jamClearState(), BlackDivisionWedgeAnimations.JAM_CLEAR, ageInTicks);
		else if (playing(e.healState(), BlackDivisionWedgeAnimations.HEAL, ageInTicks)) this.animate(e.healState(), BlackDivisionWedgeAnimations.HEAL, ageInTicks);
		else if (playing(e.coughState(), BlackDivisionWedgeAnimations.COUGH, ageInTicks)) this.animate(e.coughState(), BlackDivisionWedgeAnimations.COUGH, ageInTicks);
		else if (playing(e.signalState(), BlackDivisionWedgeAnimations.SIGNAL, ageInTicks)) this.animate(e.signalState(), BlackDivisionWedgeAnimations.SIGNAL, ageInTicks);
		else if (playing(e.tauntLaughState(), BlackDivisionWedgeAnimations.TAUNT_LAUGH, ageInTicks)) this.animate(e.tauntLaughState(), BlackDivisionWedgeAnimations.TAUNT_LAUGH, ageInTicks);
		else if (playing(e.inspectState(), BlackDivisionWedgeAnimations.INSPECT, ageInTicks)) this.animate(e.inspectState(), BlackDivisionWedgeAnimations.INSPECT, ageInTicks);
		else if (e.leanLeftState().isStarted()) this.animate(e.leanLeftState(), BlackDivisionWedgeAnimations.LEAN_LEFT, ageInTicks);
		else if (e.leanRightState().isStarted()) this.animate(e.leanRightState(), BlackDivisionWedgeAnimations.LEAN_RIGHT, ageInTicks);
		else if (e.aimState().isStarted()) this.animate(e.aimState(), BlackDivisionWedgeAnimations.AIM, ageInTicks);
		else this.animate(e.idleState(), BlackDivisionWedgeAnimations.IDLE, ageInTicks);
		this.animate(e.hurtState(), BlackDivisionWedgeAnimations.HURT, ageInTicks);
		// 고개 — 바라보는 방향
		this.head.yRot += netHeadYaw * Mth.DEG_TO_RAD;
		this.head.xRot += headPitch * Mth.DEG_TO_RAD;
		// 얼굴 큐브(눈썹뼈 · 코 · 콧수염 · 귀) — 헬멧 · 방독면을 쓰고 있으면 숨김(장비는 플레이어 머리 크기 그대로 · 방법 A)
		this.face_detail.visible = !this.headGearWorn;
	}

	/** 상태가 시작됐고 아직 동작 길이가 안 지났는가. */
	private static boolean playing(AnimationState s, AnimationDefinition d, float ageInTicks) {
		if (!s.isStarted()) return false;
		s.updateTime(ageInTicks, 1.0F);
		return s.getAccumulatedTime() < (long) (d.lengthInSeconds() * 1000.0F);
	}

	/** TaCZ 총 · 토마호크 등 손에 든 아이템 위치(ItemInHandLayer 가 부름). 아래팔은 팔꿈치 기준이라 어깨 높이로 되돌려 줌. */
	@Override
	public void translateToHand(HumanoidArm arm, PoseStack pose) {
		boolean r = arm == HumanoidArm.RIGHT;
		this.root.translateAndRotate(pose);
		this.body_lower.translateAndRotate(pose);
		this.body.translateAndRotate(pose);
		(r ? this.right_arm : this.left_arm).translateAndRotate(pose);
		(r ? this.right_arm_lower : this.left_arm_lower).translateAndRotate(pose);
		ModelPart fix = this.gearFix.get(r ? "right_arm_lower" : "left_arm_lower");   // 바닐라 팔 자리(어깨 피벗)로 — 손 아이템 위치가 바닐라와 같아짐
		pose.translate(fix.x / 16.0F, fix.y / 16.0F, fix.z / 16.0F);
	}

	// ── TacGear 장비 층(BdGearLayer, 안 A)용 — 뿌리부터 그 뼈까지 ModelPart 목록 + 끝에 "바닐라 자리 보정" 조각
	// 장비 좌표는 바닐라 사람 윗부위 기준(머리 · 몸 (0,0,0) · 오른팔 (-5,2,0) · 왼팔 (5,2,0) · 다리 (∓1.9,12,0)).
	// 우리 뼈 위치(가만히 선 자세)가 그와 다르므로, 그 차이만큼 옮기는 빈 조각을 마지막에 붙임 — 뼈가 움직이면 같이 따라감.
	// 아랫마디(_lower)는 윗마디 기준 좌표라 (보정 − 아랫마디 초기 위치)를 쓰고, 층이 빼는 초기 위치는 0(빈 조각).
	private static final java.util.Map<String, float[]> VANILLA = java.util.Map.of(
			"head", new float[]{0F, 0F, 0F}, "body", new float[]{0F, 0F, 0F}, "body_lower", new float[]{0F, 0F, 0F},
			"right_arm", new float[]{-5F, 2F, 0F}, "left_arm", new float[]{5F, 2F, 0F},
			"right_leg", new float[]{-1.9F, 12F, 0F}, "left_leg", new float[]{1.9F, 12F, 0F});
	private final java.util.Map<String, java.util.List<ModelPart>> gearChain = new java.util.HashMap<>();
	private final java.util.Map<String, ModelPart> gearFix = new java.util.HashMap<>();

	private void buildGearPaths() {
		java.util.Map<String, ModelPart> parts = new java.util.LinkedHashMap<>();
		parts.put("body_lower", this.body_lower); parts.put("body", this.body); parts.put("head", this.head);
		parts.put("right_arm", this.right_arm); parts.put("right_arm_lower", this.right_arm_lower);
		parts.put("left_arm", this.left_arm); parts.put("left_arm_lower", this.left_arm_lower);
		parts.put("right_leg", this.right_leg); parts.put("right_leg_lower", this.right_leg_lower);
		parts.put("left_leg", this.left_leg); parts.put("left_leg_lower", this.left_leg_lower);
		java.util.Map<String, String> parent = new java.util.HashMap<>();
		String[] pairs = {"body_lower", "", "body", "body_lower", "head", "body", "right_arm", "body", "left_arm", "body",
				"right_arm_lower", "right_arm", "left_arm_lower", "left_arm", "right_leg", "body_lower", "left_leg", "body_lower",
				"right_leg_lower", "right_leg", "left_leg_lower", "left_leg"};
		for (int i = 0; i < pairs.length; i += 2) parent.put(pairs[i], pairs[i + 1]);
		for (String bone : parts.keySet()) {
			java.util.List<ModelPart> chain = new java.util.ArrayList<>();
			for (String b = bone; !b.isEmpty(); b = parent.get(b)) chain.add(0, parts.get(b));
			chain.add(0, this.root);
			gearChain.put(bone, chain);
		}
		for (String bone : parts.keySet()) {
			boolean lower = bone.endsWith("_lower") && !bone.equals("body_lower");   // body_lower 는 우리 모델에선 뿌리(몸통 아래) — 바닐라 몸 기준 그대로
			String upper = lower ? bone.substring(0, bone.length() - 6) : bone;
			float[] v = VANILLA.get(upper);
			float ax = 0, ay = 0, az = 0;                       // 윗마디의 가만히 선 자세 절대 위치
			for (ModelPart p : gearChain.get(upper)) { PartPose ip = p.getInitialPose(); ax += ip.x; ay += ip.y; az += ip.z; }
			float fx = v[0] - ax, fy = v[1] - ay, fz = v[2] - az;
			if (lower) { PartPose lp = parts.get(bone).getInitialPose(); fx -= lp.x; fy -= lp.y; fz -= lp.z; }
			ModelPart fix = new ModelPart(java.util.List.of(), java.util.Map.of());
			fix.setPos(fx, fy, fz);
			gearFix.put(bone, fix);
		}
	}

	/** TacGear BdGearLayer 의 BdRig: (model, bone) -> model.path(bone). 그 뼈가 없으면 null. 마지막 조각의 visible = 그 뼈의 visible. */
	@org.jetbrains.annotations.Nullable
	public java.util.List<ModelPart> path(String bone) {
		java.util.List<ModelPart> chain = gearChain.get(bone);
		if (chain == null) return null;
		ModelPart fix = gearFix.get(bone);
		boolean vis = true;
		for (ModelPart p : chain) vis &= p.visible;
		fix.visible = vis;
		java.util.List<ModelPart> out = new java.util.ArrayList<>(chain);
		out.add(fix);
		return out;
	}

	/** 렌더러가 그리기 전에 부름: 머리 장비(헬멧 · 방독면)를 쓰고 있는가. true 면 얼굴 큐브를 숨김. */
	private boolean headGearWorn = false;

	public void setHeadGearWorn(boolean worn) {
		this.headGearWorn = worn;
	}
}
