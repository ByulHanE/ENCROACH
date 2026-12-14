package com.example.encroach.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import com.example.encroach.client.animation.NachzehrerAnimations;

/**
 * nachzehrer — 자동 생성 모델 (Blockbench 좌표 → NeoForge 1.21.1).
 * 같은 폴더의 nachzehrer.bbmodel 과 내용이 같다. 텍스처: textures/nachzehrer.png (128x128).
 * 뼈 이름·회전 중심은 README.md 의 표를 따른다. 애니메이션은 setupAnim 에서 이 뼈들을 움직여 구현한다.
 * modid(LAYER_LOCATION 네임스페이스)와 패키지는 실제 모드에 맞게 바꿀 것.
 */
public class NachzehrerModel<T extends Entity & NachzehrerModel.Animated> extends HierarchicalModel<T> {
	/** 엔티티(NachzehrerEntity)가 구현할 것 — 애니메이션 상태는 서버가 보낸 엔티티 이벤트로 클라이언트에서 시작한다. */
	public interface Animated {
		boolean isFeigning();                 // 시체 흉내 중 (동기화 데이터)
		AnimationState idleState();
		AnimationState wakeState();
		AnimationState attackAState();
		AnimationState attackBState();
		AnimationState attackCState();
		AnimationState hurtState();
		AnimationState deathState();
	}

	public static final ModelLayerLocation LAYER_LOCATION =
			new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "nachzehrer"), "main");
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart helmet;
	private final ModelPart right_arm;
	private final ModelPart left_arm;
	private final ModelPart right_leg;
	private final ModelPart left_leg;
	private final ModelPart maw_right;
	private final ModelPart maw_left;
	private final ModelPart eye_bulb;
	private final ModelPart front_right_leg_1;
	private final ModelPart front_right_leg_2;
	private final ModelPart front_right_leg_3;
	private final ModelPart hind_right_leg_1;
	private final ModelPart hind_right_leg_2;
	private final ModelPart hind_right_leg_3;
	private final ModelPart front_left_leg_1;
	private final ModelPart front_left_leg_2;
	private final ModelPart front_left_leg_3;
	private final ModelPart hind_left_leg_1;
	private final ModelPart hind_left_leg_2;
	private final ModelPart hind_left_leg_3;
	private final ModelPart tendril_right_1;
	private final ModelPart tendril_right_2;
	private final ModelPart tendril_right_3;
	private final ModelPart tendril_left_1;
	private final ModelPart tendril_left_2;
	private final ModelPart tendril_left_3;

	public NachzehrerModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.head = this.body.getChild("head");
		this.helmet = this.head.getChild("helmet");
		this.right_arm = this.body.getChild("right_arm");
		this.left_arm = this.body.getChild("left_arm");
		this.right_leg = this.body.getChild("right_leg");
		this.left_leg = this.body.getChild("left_leg");
		this.maw_right = this.body.getChild("maw_right");
		this.maw_left = this.body.getChild("maw_left");
		this.eye_bulb = this.body.getChild("eye_bulb");
		this.front_right_leg_1 = this.body.getChild("front_right_leg_1");
		this.front_right_leg_2 = this.front_right_leg_1.getChild("front_right_leg_2");
		this.front_right_leg_3 = this.front_right_leg_2.getChild("front_right_leg_3");
		this.hind_right_leg_1 = this.body.getChild("hind_right_leg_1");
		this.hind_right_leg_2 = this.hind_right_leg_1.getChild("hind_right_leg_2");
		this.hind_right_leg_3 = this.hind_right_leg_2.getChild("hind_right_leg_3");
		this.front_left_leg_1 = this.body.getChild("front_left_leg_1");
		this.front_left_leg_2 = this.front_left_leg_1.getChild("front_left_leg_2");
		this.front_left_leg_3 = this.front_left_leg_2.getChild("front_left_leg_3");
		this.hind_left_leg_1 = this.body.getChild("hind_left_leg_1");
		this.hind_left_leg_2 = this.hind_left_leg_1.getChild("hind_left_leg_2");
		this.hind_left_leg_3 = this.hind_left_leg_2.getChild("hind_left_leg_3");
		this.tendril_right_1 = this.body.getChild("tendril_right_1");
		this.tendril_right_2 = this.body.getChild("tendril_right_2");
		this.tendril_right_3 = this.body.getChild("tendril_right_3");
		this.tendril_left_1 = this.body.getChild("tendril_left_1");
		this.tendril_left_2 = this.body.getChild("tendril_left_2");
		this.tendril_left_3 = this.body.getChild("tendril_left_3");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-4F, -3F, -6F, 8F, 5F, 13F, new CubeDeformation(0F))
				.texOffs(84, 75).addBox(-6F, -1F, 1F, 2F, 2F, 3F, new CubeDeformation(0F))
				.texOffs(102, 75).addBox(3.5F, -2F, -3F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(110, 75).addBox(-5F, -4F, -6F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(42, 81).addBox(-1F, -4F, 5F, 3F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(42, 0).addBox(-4F, -4F, -8F, 8F, 8F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -1F, -6F, 0.2094F, 0F, 0.2443F));
		PartDefinition helmet = head.addOrReplaceChild("helmet", CubeListBuilder.create()
				.texOffs(80, 49).addBox(-4.5F, -5F, -8.5F, 9F, 3F, 9F, new CubeDeformation(0F))
				.texOffs(0, 81).addBox(-5F, -2F, -9.5F, 10F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(52, 81).addBox(-1F, -4F, -9.5F, 2F, 2F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(0, 34).addBox(-1.5F, 0F, -1.5F, 3F, 12F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-6F, -1F, -4F, -0.2443F, 0F, -0.1047F));
		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(42, 34).addBox(-1.5F, 0F, -1.5F, 3F, 11F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(6F, -1F, -3F, -0.4189F, 0F, 0.1571F));
		PartDefinition right_leg = body.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(54, 34).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 11F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-2F, 0.5F, 6F, -0.9076F, 0F, -0.0698F));
		PartDefinition left_leg = body.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(100, 63).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F, new CubeDeformation(0F))
				.texOffs(26, 81).addBox(-0.5F, 0F, 6F, 1F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(34, 81).addBox(-1.5F, -1.5F, 6F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(2F, 0.5F, 6F, -0.6632F, 0F, 0.1745F));
		PartDefinition maw_right = body.addOrReplaceChild("maw_right", CubeListBuilder.create()
				.texOffs(48, 63).addBox(-3F, -1F, -4.5F, 3F, 1F, 10F, new CubeDeformation(0F))
				.texOffs(58, 81).addBox(-4.5F, -1F, -3F, 2F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(64, 81).addBox(-4.5F, -1F, 0F, 2F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(70, 81).addBox(-4.5F, -1F, 3F, 2F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(76, 81).addBox(-1F, -2F, -4F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(80, 81).addBox(-1F, -2F, -1.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(84, 81).addBox(-1F, -2F, 1F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(88, 81).addBox(-1F, -2F, 3.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1F, -3F, 0F, 0F, 0F, -0.6632F));
		PartDefinition maw_left = body.addOrReplaceChild("maw_left", CubeListBuilder.create()
				.texOffs(74, 63).addBox(0F, -1F, -4.5F, 3F, 1F, 10F, new CubeDeformation(0F))
				.texOffs(92, 81).addBox(2.5F, -1F, -2F, 2F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(98, 81).addBox(2.5F, -1F, 1F, 2F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(104, 81).addBox(0F, -2F, -3.3F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(108, 81).addBox(0F, -2F, -0.8F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(112, 81).addBox(0F, -2F, 1.7F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(116, 81).addBox(0F, -2F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1F, -3F, 0F, 0F, 0F, 0.5585F));
		PartDefinition eye_bulb = body.addOrReplaceChild("eye_bulb", CubeListBuilder.create()
				.texOffs(0, 75).addBox(-1.5F, -5F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F))
				.texOffs(94, 75).addBox(-1F, -2F, -1F, 2F, 3F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -3F, -1F, 0F, 0F, 0F));
		PartDefinition front_right_leg_1 = body.addOrReplaceChild("front_right_leg_1", CubeListBuilder.create()
				.texOffs(74, 0).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 13F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-3F, -3F, -3F, 0.7328F, -2.2143F, 0F));
		PartDefinition front_right_leg_2 = front_right_leg_1.addOrReplaceChild("front_right_leg_2", CubeListBuilder.create()
				.texOffs(0, 18).addBox(-1F, -1F, 0F, 2F, 2F, 14F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 13F, -1.1627F, -3.0307F, 0F));
		PartDefinition front_right_leg_3 = front_right_leg_2.addOrReplaceChild("front_right_leg_3", CubeListBuilder.create()
				.texOffs(28, 49).addBox(-1F, -1F, 0F, 2F, 2F, 11F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 14F, 0F, 0F, 0F));
		PartDefinition hind_right_leg_1 = body.addOrReplaceChild("hind_right_leg_1", CubeListBuilder.create()
				.texOffs(12, 34).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 12F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-3F, -3F, 4F, 0.7033F, -1.0122F, 0F));
		PartDefinition hind_right_leg_2 = hind_right_leg_1.addOrReplaceChild("hind_right_leg_2", CubeListBuilder.create()
				.texOffs(32, 18).addBox(-1F, -1F, 0F, 2F, 2F, 14F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 12F, -1.221F, 2.8671F, 0F));
		PartDefinition hind_right_leg_3 = hind_right_leg_2.addOrReplaceChild("hind_right_leg_3", CubeListBuilder.create()
				.texOffs(0, 63).addBox(-1F, -1F, 0F, 2F, 2F, 10F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 14F, 0.1557F, 0.0351F, 0F));
		PartDefinition front_left_leg_1 = body.addOrReplaceChild("front_left_leg_1", CubeListBuilder.create()
				.texOffs(64, 18).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 13F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3F, -3F, -3F, 0.7328F, 2.2143F, 0F));
		PartDefinition front_left_leg_2 = front_left_leg_1.addOrReplaceChild("front_left_leg_2", CubeListBuilder.create()
				.texOffs(96, 18).addBox(-1F, -1F, 0F, 2F, 2F, 14F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 13F, -1.1627F, 3.0307F, 0F));
		PartDefinition front_left_leg_3 = front_left_leg_2.addOrReplaceChild("front_left_leg_3", CubeListBuilder.create()
				.texOffs(54, 49).addBox(-1F, -1F, 0F, 2F, 2F, 11F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 14F, 0F, 0F, 0F));
		PartDefinition hind_left_leg_1 = body.addOrReplaceChild("hind_left_leg_1", CubeListBuilder.create()
				.texOffs(82, 34).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 11F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3F, -3F, 4F, 0.5665F, 1.0122F, 0F));
		PartDefinition hind_left_leg_2 = hind_left_leg_1.addOrReplaceChild("hind_left_leg_2", CubeListBuilder.create()
				.texOffs(0, 49).addBox(-1F, -1F, 0F, 2F, 2F, 12F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 11F, -1.3023F, -2.7429F, 0F));
		PartDefinition hind_left_leg_3 = hind_left_leg_2.addOrReplaceChild("hind_left_leg_3", CubeListBuilder.create()
				.texOffs(24, 63).addBox(-1F, -1F, 0F, 2F, 2F, 10F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 12F, 0F, 0F, 0F));
		PartDefinition tendril_right_1 = body.addOrReplaceChild("tendril_right_1", CubeListBuilder.create()
				.texOffs(12, 75).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.5F, -3.5F, 5.5F, -0.2284F, -0.9505F, 0F));
		PartDefinition tendril_right_2 = body.addOrReplaceChild("tendril_right_2", CubeListBuilder.create()
				.texOffs(24, 75).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-5F, -2.5F, 8F, -0.9505F, -0.9273F, 0F));
		PartDefinition tendril_right_3 = body.addOrReplaceChild("tendril_right_3", CubeListBuilder.create()
				.texOffs(36, 75).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-7F, 1F, 9.5F, -1.3714F, -2.3562F, 0F));
		PartDefinition tendril_left_1 = body.addOrReplaceChild("tendril_left_1", CubeListBuilder.create()
				.texOffs(48, 75).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.5F, -3.5F, -5F, -0.1173F, 2.3562F, 0F));
		PartDefinition tendril_left_2 = body.addOrReplaceChild("tendril_left_2", CubeListBuilder.create()
				.texOffs(60, 75).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(4.5F, -3F, -8F, -0.8761F, 2.2143F, 0F));
		PartDefinition tendril_left_3 = body.addOrReplaceChild("tendril_left_3", CubeListBuilder.create()
				.texOffs(72, 75).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(6.5F, 0F, -9.5F, -1.3714F, 0.7854F, 0F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(T e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		boolean waking = e.wakeState().isStarted();
		boolean hideLegs = e.isFeigning() && !waking;
		for (ModelPart leg : new ModelPart[]{front_right_leg_1, front_left_leg_1, hind_right_leg_1, hind_left_leg_1}) leg.visible = !hideLegs && !com.example.encroach.client.Comfort.arachno();   // 편의 설정 · 거미 공포증 완화
		eye_bulb.visible = !hideLegs;
		if (e.deathState().isStarted()) {                       // 사망이 모든 것보다 우선
			this.animate(e.deathState(), NachzehrerAnimations.DEATH, ageInTicks);
			return;
		}
		if (hideLegs) {                                        // 시체 흉내: 고정 자세
			this.applyStatic(NachzehrerAnimations.FEIGN);
			return;
		}
		if (waking) {
			this.animate(e.wakeState(), NachzehrerAnimations.WAKE, ageInTicks);
			return;
		}
		boolean attacking = e.attackAState().isStarted() || e.attackBState().isStarted() || e.attackCState().isStarted();
		if (!attacking) this.animateWalk(NachzehrerAnimations.WALK, limbSwing, limbSwingAmount, 2.0F, 2.5F);   // 이동 거리 기준
		this.animate(e.idleState(), NachzehrerAnimations.IDLE, ageInTicks);
		this.animate(e.attackAState(), NachzehrerAnimations.ATTACK_A, ageInTicks);
		this.animate(e.attackBState(), NachzehrerAnimations.ATTACK_B, ageInTicks);
		this.animate(e.attackCState(), NachzehrerAnimations.ATTACK_C, ageInTicks);
		this.animate(e.hurtState(), NachzehrerAnimations.HURT, ageInTicks);
		// 등의 눈이 대상을 따라봄 (머리 대신)
		eye_bulb.yRot += netHeadYaw * ((float) Math.PI / 180F) * 0.6F;
		eye_bulb.xRot += headPitch * ((float) Math.PI / 180F) * 0.4F;
	}
}
