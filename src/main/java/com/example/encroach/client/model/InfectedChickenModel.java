package com.example.encroach.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.AnimationState;
import com.example.encroach.client.animation.InfectedChickenAnimations;

/**
 * 코카트리스(infected_chicken) — 초기 감염 닭 디자인(11월 22일, tools/inf_chicken.py)을 바탕으로 만든 모델.
 * 바닐라 닭 몸 · 비틀려 꺾인 목에 매달린 머리 · 뼈 날개 + 배 주머니(감염 알 3) · 꼬리 촉수 · 찢긴 볏 · 부리 안 이빨 · 발목이 뒤로 꺾인 다리.
 * 텍스처: textures/infected_chicken.png (64x32), 발광: textures/infected_chicken_eyes.png (오른쪽 눈만).
 * 원본 데이터: model_src/cockatrice.py (inflib) — 고칠 때는 원본을 고쳐 다시 만들 것. modid · 패키지는 실제 모드에 맞게 바꿀 것.
 */
public class InfectedChickenModel<T extends Entity & InfectedChickenModel.Animated> extends HierarchicalModel<T> {
	/** 엔티티가 구현할 것. 상태는 서버가 동작을 시작하는 그 틱에 엔티티 이벤트로 클라이언트에서 start(tickCount). */
	public interface Animated {
		AnimationState idleState();        // 멈춰 있을 때 (움직이면 stop)
		AnimationState scratchPeckState(); // 평상시 먹이 찾기
		AnimationState peckState();        // 기술① PECK_HIT_TICK
		AnimationState pounceState();      // 기술② POUNCE_HIT_TICK
		AnimationState kickState();        // 기술⑤ KICK_HIT_TICK
		AnimationState tailWrapState();    // 기술⑥ TAIL_HIT_TICK
		AnimationState alarmState();       // 기술⑦
		AnimationState startleState();     // 깜짝 놀람
		AnimationState dustBathState();    // 흙 목욕 (반복)
		AnimationState layEggState();      // 기술③ EGG_SPAWN_TICK 에 알 엔티티 생성
		AnimationState buryEggState();     // 기술④
		AnimationState playDeadState();    // 기술⑨ (반복, 단독)
		AnimationState roostState();       // 밤 높은 곳 (반복)
		AnimationState deathState();       // 사망 (단독, 마지막 자세 유지)
		boolean isRunning();
		/** 배 주머니 차오름 0.6(막 낳음) ~ 1.0(가득) — 2분에 걸쳐 다시 참 */
		float sacFill();
		/** 주머니 속에 보이는 알 수 0~3 */
		int eggsShown();
	}

	public static final ModelLayerLocation LAYER_LOCATION =
			new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "infected_chicken"), "main");
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart neck;
	private final ModelPart head;
	private final ModelPart beak_upper;
	private final ModelPart beak_low;
	private final ModelPart wattle;
	private final ModelPart wing_r_1;
	private final ModelPart wing_r_2;
	private final ModelPart wing_l;
	private final ModelPart belly_sac;
	private final ModelPart egg_1;
	private final ModelPart egg_2;
	private final ModelPart egg_3;
	private final ModelPart tail_1;
	private final ModelPart tail_2;
	private final ModelPart tail_3;
	private final ModelPart tail_4;
	private final ModelPart leg_r_thigh;
	private final ModelPart leg_r_shin;
	private final ModelPart leg_r_foot;
	private final ModelPart leg_l_thigh;
	private final ModelPart leg_l_shin;
	private final ModelPart leg_l_foot;

	public InfectedChickenModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.neck = root.getChild("neck");
		this.head = this.neck.getChild("head");
		this.beak_upper = this.head.getChild("beak_upper");
		this.beak_low = this.head.getChild("beak_low");
		this.wattle = this.head.getChild("wattle");
		this.wing_r_1 = root.getChild("wing_r_1");
		this.wing_r_2 = this.wing_r_1.getChild("wing_r_2");
		this.wing_l = root.getChild("wing_l");
		this.belly_sac = root.getChild("belly_sac");
		this.egg_1 = this.belly_sac.getChild("egg_1");
		this.egg_2 = this.belly_sac.getChild("egg_2");
		this.egg_3 = this.belly_sac.getChild("egg_3");
		this.tail_1 = root.getChild("tail_1");
		this.tail_2 = this.tail_1.getChild("tail_2");
		this.tail_3 = this.tail_2.getChild("tail_3");
		this.tail_4 = this.tail_3.getChild("tail_4");
		this.leg_r_thigh = root.getChild("leg_r_thigh");
		this.leg_r_shin = this.leg_r_thigh.getChild("leg_r_shin");
		this.leg_r_foot = this.leg_r_shin.getChild("leg_r_foot");
		this.leg_l_thigh = root.getChild("leg_l_thigh");
		this.leg_l_shin = this.leg_l_thigh.getChild("leg_l_shin");
		this.leg_l_foot = this.leg_l_shin.getChild("leg_l_foot");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition modelData = new MeshDefinition();
		PartDefinition r = modelData.getRoot();
		PartDefinition bodyData = r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -4.0F, -3.0F, 6.0F, 8.0F, 6.0F).texOffs(52, 24).addBox(-3.6F, -1.5F, -1.2F, 1.0F, 1.0F, 1.0F).texOffs(56, 24).addBox(2.6F, 0.5F, 0.2F, 1.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, 1.57F, 0.00F, 0.00F));
		PartDefinition neckData = r.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(52, 0).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F).texOffs(60, 24).addBox(-0.5F, -2.5F, 0.6F, 1.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 13.0F, -3.0F, -0.60F, 0.00F, 0.20F));
		PartDefinition headData = neckData.addOrReplaceChild("head", CubeListBuilder.create().texOffs(38, 0).addBox(-2.0F, -5.0F, -2.0F, 4.0F, 5.0F, 3.0F).texOffs(52, 20).addBox(-1.5F, -6.0F, -1.0F, 1.0F, 1.0F, 2.0F).texOffs(0, 27).addBox(0.5F, -6.0F, -0.5F, 1.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 1.10F, 0.00F, 1.00F));
		PartDefinition beakUpperData = headData.addOrReplaceChild("beak_upper", CubeListBuilder.create().texOffs(0, 24).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 1.0F, 2.0F),
				PartPose.offsetAndRotation(0.0F, -3.0F, -2.0F, -0.20F, 0.00F, 0.00F));
		PartDefinition beakLowData = headData.addOrReplaceChild("beak_low", CubeListBuilder.create().texOffs(12, 24).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 1.0F, 2.0F).texOffs(4, 27).addBox(-1.3F, -1.0F, -1.9F, 1.0F, 1.0F, 1.0F).texOffs(8, 27).addBox(0.3F, -1.0F, -1.9F, 1.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, -2.0F, -2.0F, 0.60F, 0.00F, 0.00F));
		PartDefinition wattleData = headData.addOrReplaceChild("wattle", CubeListBuilder.create().texOffs(22, 24).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, -1.0F, -2.0F, 0.00F, 0.00F, 0.00F));
		PartDefinition wingR1Data = r.addOrReplaceChild("wing_r_1", CubeListBuilder.create().texOffs(0, 14).addBox(-1.0F, 0.0F, -2.5F, 1.0F, 1.0F, 5.0F),
				PartPose.offsetAndRotation(-3.0F, 13.0F, 0.0F, 0.00F, 0.00F, 0.50F));
		PartDefinition wingR2Data = wingR1Data.addOrReplaceChild("wing_r_2", CubeListBuilder.create().texOffs(44, 14).addBox(-1.0F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F).texOffs(12, 27).addBox(-1.0F, 2.0F, -1.5F, 1.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.20F, 0.00F, 0.15F));
		PartDefinition wingLData = r.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(24, 0).addBox(0.0F, 0.0F, -3.0F, 1.0F, 4.0F, 6.0F),
				PartPose.offsetAndRotation(3.0F, 13.0F, 0.0F, 0.00F, 0.00F, -0.10F));
		PartDefinition bellySacData = r.addOrReplaceChild("belly_sac", CubeListBuilder.create().texOffs(12, 14).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 2.0F, 4.0F).texOffs(16, 27).addBox(-2.3F, -0.2F, -2.3F, 1.0F, 1.0F, 1.0F).texOffs(20, 27).addBox(1.3F, -0.2F, -2.3F, 1.0F, 1.0F, 1.0F).texOffs(24, 27).addBox(-0.5F, 1.4F, -2.4F, 1.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 19.0F, -1.5F, 0.15F, 0.00F, 0.00F));
		PartDefinition egg1Data = bellySacData.addOrReplaceChild("egg_1", CubeListBuilder.create().texOffs(48, 14).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
				PartPose.offsetAndRotation(-0.8F, 0.6F, -2.0F, 0.25F, 0.35F, 0.10F));
		PartDefinition egg2Data = bellySacData.addOrReplaceChild("egg_2", CubeListBuilder.create().texOffs(56, 14).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
				PartPose.offsetAndRotation(0.9F, 1.4F, -0.2F, -0.20F, 0.60F, -0.15F));
		PartDefinition egg3Data = bellySacData.addOrReplaceChild("egg_3", CubeListBuilder.create().texOffs(0, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
				PartPose.offsetAndRotation(-1.2F, 1.3F, 1.0F, 0.10F, 0.20F, 0.30F));
		PartDefinition tail1Data = r.addOrReplaceChild("tail_1", CubeListBuilder.create().texOffs(28, 14).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F),
				PartPose.offsetAndRotation(0.0F, 14.5F, 4.0F, -0.90F, 0.00F, 0.15F));
		PartDefinition tail2Data = tail1Data.addOrReplaceChild("tail_2", CubeListBuilder.create().texOffs(36, 14).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F).texOffs(8, 20).addBox(-1.5F, -2.0F, -1.5F, 3.0F, 1.0F, 3.0F),
				PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.55F, 0.00F, -0.35F));
		PartDefinition tail3Data = tail2Data.addOrReplaceChild("tail_3", CubeListBuilder.create().texOffs(20, 20).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F).texOffs(28, 24).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 1.0F, 2.0F),
				PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.60F, 0.00F, 0.45F));
		PartDefinition tail4Data = tail3Data.addOrReplaceChild("tail_4", CubeListBuilder.create().texOffs(24, 20).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, -0.50F, 0.00F, -0.30F));
		PartDefinition legRThighData = r.addOrReplaceChild("leg_r_thigh", CubeListBuilder.create().texOffs(36, 24).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
				PartPose.offsetAndRotation(-1.5F, 19.0F, 1.0F, -0.25F, 0.00F, 0.00F));
		PartDefinition legRShinData = legRThighData.addOrReplaceChild("leg_r_shin", CubeListBuilder.create().texOffs(40, 24).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F).texOffs(28, 27).addBox(-0.5F, -0.4F, 0.3F, 1.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.50F, 0.00F, 0.00F));
		PartDefinition legRFootData = legRShinData.addOrReplaceChild("leg_r_foot", CubeListBuilder.create().texOffs(28, 20).addBox(-1.0F, 0.0F, -2.0F, 3.0F, 1.0F, 3.0F).texOffs(32, 27).addBox(-0.5F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.25F, 0.00F, 0.00F));
		PartDefinition legLThighData = r.addOrReplaceChild("leg_l_thigh", CubeListBuilder.create().texOffs(44, 24).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
				PartPose.offsetAndRotation(1.5F, 19.0F, 1.0F, -0.25F, 0.00F, 0.00F));
		PartDefinition legLShinData = legLThighData.addOrReplaceChild("leg_l_shin", CubeListBuilder.create().texOffs(48, 24).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F).texOffs(36, 27).addBox(-0.5F, -0.4F, 0.3F, 1.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.50F, 0.00F, 0.00F));
		PartDefinition legLFootData = legLShinData.addOrReplaceChild("leg_l_foot", CubeListBuilder.create().texOffs(40, 20).addBox(-1.0F, 0.0F, -2.0F, 3.0F, 1.0F, 3.0F).texOffs(40, 27).addBox(-0.5F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.25F, 0.00F, 0.00F));
				return LayerDefinition.create(modelData, 64, 32);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		if (entity.deathState().isStarted()) { this.animate(entity.deathState(), InfectedChickenAnimations.DEATH, ageInTicks); return; }
		if (entity.playDeadState().isStarted()) { this.animate(entity.playDeadState(), InfectedChickenAnimations.PLAY_DEAD, ageInTicks); return; }
		if (entity.roostState().isStarted()) this.animate(entity.roostState(), InfectedChickenAnimations.ROOST, ageInTicks);
		else {
			this.animateWalk(entity.isRunning() ? InfectedChickenAnimations.RUN : InfectedChickenAnimations.WALK, limbSwing, limbSwingAmount, 2.0F, 2.5F);
			this.animateWalk(InfectedChickenAnimations.HEAD_LOCK, limbSwing, limbSwingAmount, 2.0F, 2.5F);   // 머리 고정 (걸을 때만)
		}
		this.animate(entity.idleState(), InfectedChickenAnimations.IDLE, ageInTicks);
		this.animate(entity.scratchPeckState(), InfectedChickenAnimations.SCRATCH_PECK, ageInTicks);
		this.animate(entity.dustBathState(), InfectedChickenAnimations.DUST_BATH, ageInTicks);
		this.animate(entity.layEggState(), InfectedChickenAnimations.LAY_EGG, ageInTicks);
		this.animate(entity.buryEggState(), InfectedChickenAnimations.BURY_EGG, ageInTicks);
		this.animate(entity.alarmState(), InfectedChickenAnimations.ALARM, ageInTicks);
		this.animate(entity.startleState(), InfectedChickenAnimations.STARTLE, ageInTicks);
		this.animate(entity.peckState(), InfectedChickenAnimations.PECK, ageInTicks);
		this.animate(entity.pounceState(), InfectedChickenAnimations.POUNCE, ageInTicks);
		this.animate(entity.kickState(), InfectedChickenAnimations.SPUR_KICK, ageInTicks);
		this.animate(entity.tailWrapState(), InfectedChickenAnimations.TAIL_WRAP, ageInTicks);
		// 한쪽 눈으로 노려봄: 머리를 대상 쪽으로 돌리되 오른쪽(발광) 눈이 향하게 조금 더 비틂
		this.head.yRot += netHeadYaw * ((float) Math.PI / 180F) * 0.5F;
		this.head.zRot += headPitch * ((float) Math.PI / 180F) * 0.3F;
		// 배 주머니 · 알 (알 낳은 뒤 2분에 걸쳐 다시 차오름)
		float f = Math.max(0.6F, Math.min(1.0F, entity.sacFill()));
		this.belly_sac.xScale *= f; this.belly_sac.yScale *= f; this.belly_sac.zScale *= f;
		int n = entity.eggsShown();
		this.egg_1.visible = n >= 3; this.egg_2.visible = n >= 2; this.egg_3.visible = n >= 1;
	}
}
