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
import com.example.encroach.client.animation.AlpMiteAnimations;

/**
 * alp_mite — 자동 생성 모델 (Blockbench 좌표 → NeoForge 1.21.1).
 * 같은 폴더의 alp_mite.bbmodel 과 내용이 같다. 텍스처: textures/alp_mite.png (64x64).
 * 뼈 이름·회전 중심은 README.md 의 표를 따른다. 애니메이션은 setupAnim 에서 이 뼈들을 움직여 구현한다.
 * modid(LAYER_LOCATION 네임스페이스)와 패키지는 실제 모드에 맞게 바꿀 것.
 */
public class AlpMiteModel<T extends Entity & AlpMiteModel.Animated> extends HierarchicalModel<T> {
	/** 엔티티가 구현할 것. 상태는 서버가 동작을 시작하는 그 틱에 엔티티 이벤트로 클라이언트에서 start(tickCount). */
	public interface Animated {
		AnimationState hideState();
		AnimationState crouchState();
		AnimationState leapState();
		AnimationState latchedState();
		AnimationState scratchState();
		AnimationState struggleState();
		AnimationState burstState();
		boolean isLatchedLayer();   // 숙주 레이어로 그리는 중인가 (레이어 렌더러가 임시 엔티티/상태 객체로 넘김)
		int stage();                 // 기생 단계 1~4
	}

	public static final ModelLayerLocation LAYER_LOCATION =
			new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "alp_mite"), "main");
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart abdomen;
	private final ModelPart thread_r_1;
	private final ModelPart thread_r_2;
	private final ModelPart thread_r_3;
	private final ModelPart thread_r_4;
	private final ModelPart thread_l_1;
	private final ModelPart thread_l_2;
	private final ModelPart head;
	private final ModelPart chel_r;
	private final ModelPart chel_r_tip;
	private final ModelPart chel_l;
	private final ModelPart chel_l_tip;
	private final ModelPart leg_r1_a;
	private final ModelPart leg_r1_b;
	private final ModelPart leg_l1_a;
	private final ModelPart leg_l1_b;
	private final ModelPart leg_r2_a;
	private final ModelPart leg_r2_b;
	private final ModelPart leg_l2_a;
	private final ModelPart leg_l2_b;
	private final ModelPart leg_r3_a;
	private final ModelPart leg_r3_b;
	private final ModelPart leg_l3_a;
	private final ModelPart leg_l3_b;

	public AlpMiteModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.abdomen = this.body.getChild("abdomen");
		this.thread_r_1 = this.abdomen.getChild("thread_r_1");
		this.thread_r_2 = this.thread_r_1.getChild("thread_r_2");
		this.thread_r_3 = this.thread_r_2.getChild("thread_r_3");
		this.thread_r_4 = this.thread_r_3.getChild("thread_r_4");
		this.thread_l_1 = this.abdomen.getChild("thread_l_1");
		this.thread_l_2 = this.thread_l_1.getChild("thread_l_2");
		this.head = this.body.getChild("head");
		this.chel_r = this.head.getChild("chel_r");
		this.chel_r_tip = this.chel_r.getChild("chel_r_tip");
		this.chel_l = this.head.getChild("chel_l");
		this.chel_l_tip = this.chel_l.getChild("chel_l_tip");
		this.leg_r1_a = this.body.getChild("leg_r1_a");
		this.leg_r1_b = this.leg_r1_a.getChild("leg_r1_b");
		this.leg_l1_a = this.body.getChild("leg_l1_a");
		this.leg_l1_b = this.leg_l1_a.getChild("leg_l1_b");
		this.leg_r2_a = this.body.getChild("leg_r2_a");
		this.leg_r2_b = this.leg_r2_a.getChild("leg_r2_b");
		this.leg_l2_a = this.body.getChild("leg_l2_a");
		this.leg_l2_b = this.leg_l2_a.getChild("leg_l2_b");
		this.leg_r3_a = this.body.getChild("leg_r3_a");
		this.leg_r3_b = this.leg_r3_a.getChild("leg_r3_b");
		this.leg_l3_a = this.body.getChild("leg_l3_a");
		this.leg_l3_b = this.leg_l3_a.getChild("leg_l3_b");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-5F, -2F, -6F, 10F, 4F, 12F, new CubeDeformation(0F))
				.texOffs(28, 16).addBox(-4F, -3F, -4F, 8F, 1F, 8F, new CubeDeformation(0F))
				.texOffs(16, 52).addBox(-6F, -3F, -5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(20, 52).addBox(5F, -3F, -5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(24, 52).addBox(-6F, -3F, -2F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(28, 52).addBox(5F, -3F, -2F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(32, 52).addBox(-6F, -3F, 1F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(36, 52).addBox(5F, -3F, 1F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(40, 52).addBox(-6F, -3F, 4F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(44, 52).addBox(5F, -3F, 4F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(28, 34).addBox(-3F, 2F, -3F, 6F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 20F, 0F, 0F, 0F, 0F));
		PartDefinition abdomen = body.addOrReplaceChild("abdomen", CubeListBuilder.create()
				.texOffs(0, 16).addBox(-4F, -3F, 0F, 8F, 5F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition thread_r_1 = abdomen.addOrReplaceChild("thread_r_1", CubeListBuilder.create()
				.texOffs(10, 47).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.5F, -1F, 6F, 0F, -0.2606F, 0F));
		PartDefinition thread_r_2 = thread_r_1.addOrReplaceChild("thread_r_2", CubeListBuilder.create()
				.texOffs(18, 47).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.1048F, 0.1295F, -0.1199F, 0F));
		PartDefinition thread_r_3 = thread_r_2.addOrReplaceChild("thread_r_3", CubeListBuilder.create()
				.texOffs(26, 47).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.2584F, 0.0027F, -0.1085F, 0.0142F));
		PartDefinition thread_r_4 = thread_r_3.addOrReplaceChild("thread_r_4", CubeListBuilder.create()
				.texOffs(48, 41).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.4303F, -0.114F, -0.0972F, 0.013F));
		PartDefinition thread_l_1 = abdomen.addOrReplaceChild("thread_l_1", CubeListBuilder.create()
				.texOffs(34, 47).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.5F, -1F, 6F, 0F, 0.2606F, 0F));
		PartDefinition thread_l_2 = thread_l_1.addOrReplaceChild("thread_l_2", CubeListBuilder.create()
				.texOffs(42, 47).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.1048F, 0.1295F, 0.1199F, 0F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(50, 34).addBox(-2F, -1.5F, 0F, 4F, 3F, 3F, new CubeDeformation(0F))
				.texOffs(60, 52).addBox(-0.5F, 0.5F, 3F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, -6F, 3.0419F, 0F, 3.1416F));
		PartDefinition chel_r = head.addOrReplaceChild("chel_r", CubeListBuilder.create()
				.texOffs(50, 47).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.2F, 0.5F, 3F, -0.2594F, 0.3081F, 0.0318F));
		PartDefinition chel_r_tip = chel_r.addOrReplaceChild("chel_r_tip", CubeListBuilder.create()
				.texOffs(48, 52).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 2.8089F, 0.3483F, -0.8921F, -0.492F));
		PartDefinition chel_l = head.addOrReplaceChild("chel_l", CubeListBuilder.create()
				.texOffs(0, 52).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.2F, 0.5F, 3F, -0.2594F, -0.3081F, -0.0318F));
		PartDefinition chel_l_tip = chel_l.addOrReplaceChild("chel_l_tip", CubeListBuilder.create()
				.texOffs(54, 52).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 2.8089F, 0.3483F, 0.8921F, 0.492F));
		PartDefinition leg_r1_a = body.addOrReplaceChild("leg_r1_a", CubeListBuilder.create()
				.texOffs(0, 41).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-5F, 0.5F, -4F, -2.7211F, -1.1071F, 3.1416F));
		PartDefinition leg_r1_b = leg_r1_a.addOrReplaceChild("leg_r1_b", CubeListBuilder.create()
				.texOffs(0, 27).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.899F, -1.4437F, 0F, 0F));
		PartDefinition leg_l1_a = body.addOrReplaceChild("leg_l1_a", CubeListBuilder.create()
				.texOffs(12, 41).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(5F, 0.5F, -4F, -2.7211F, 1.1071F, 3.1416F));
		PartDefinition leg_l1_b = leg_l1_a.addOrReplaceChild("leg_l1_b", CubeListBuilder.create()
				.texOffs(14, 27).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.899F, -1.4437F, 0F, 0F));
		PartDefinition leg_r2_a = body.addOrReplaceChild("leg_r2_a", CubeListBuilder.create()
				.texOffs(0, 47).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-5F, 0.5F, 0F, 0.4636F, -1.5708F, 0F));
		PartDefinition leg_r2_b = leg_r2_a.addOrReplaceChild("leg_r2_b", CubeListBuilder.create()
				.texOffs(28, 27).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.4721F, -1.5351F, 0F, 0F));
		PartDefinition leg_l2_a = body.addOrReplaceChild("leg_l2_a", CubeListBuilder.create()
				.texOffs(8, 52).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(5F, 0.5F, 0F, 0.7854F, 1.5708F, 0F));
		PartDefinition leg_l2_b = leg_l2_a.addOrReplaceChild("leg_l2_b", CubeListBuilder.create()
				.texOffs(42, 27).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 2.8284F, -2.1763F, 0F, 0F));
		PartDefinition leg_r3_a = body.addOrReplaceChild("leg_r3_a", CubeListBuilder.create()
				.texOffs(24, 41).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-5F, 0.5F, 3F, 0.4205F, -1.1071F, 0F));
		PartDefinition leg_r3_b = leg_r3_a.addOrReplaceChild("leg_r3_b", CubeListBuilder.create()
				.texOffs(0, 34).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.899F, -1.4437F, 0F, 0F));
		PartDefinition leg_l3_a = body.addOrReplaceChild("leg_l3_a", CubeListBuilder.create()
				.texOffs(36, 41).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(5F, 0.5F, 3F, 0.4205F, 1.1071F, 0F));
		PartDefinition leg_l3_b = leg_l3_a.addOrReplaceChild("leg_l3_b", CubeListBuilder.create()
				.texOffs(14, 34).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.899F, -1.4437F, 0F, 0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(T e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		if (e.burstState().isStarted()) { this.animate(e.burstState(), AlpMiteAnimations.BURST, ageInTicks); return; }
		if (e.isLatchedLayer()) {                         // 숙주 목덜미 레이어로 그릴 때
			if (e.struggleState().isStarted()) this.animate(e.struggleState(), AlpMiteAnimations.STRUGGLE, ageInTicks);
			else { this.animate(e.latchedState(), AlpMiteAnimations.LATCHED, ageInTicks); this.animate(e.scratchState(), AlpMiteAnimations.SCRATCH, ageInTicks); }
			float sw = 1.0F + 0.27F * (e.stage() - 1);      // 피를 빤 정도: 1단계 ×1.0 → 4단계 ×1.8
			this.abdomen.xScale = sw; this.abdomen.yScale = sw; this.abdomen.zScale = sw;
			return;
		}
		if (!e.crouchState().isStarted() && !e.leapState().isStarted()) this.animateWalk(AlpMiteAnimations.CRAWL, limbSwing, limbSwingAmount, 4.0F, 4.0F);
		this.animate(e.hideState(), AlpMiteAnimations.HIDE, ageInTicks);
		this.animate(e.crouchState(), AlpMiteAnimations.CROUCH, ageInTicks);
		this.animate(e.leapState(), AlpMiteAnimations.LEAP, ageInTicks);
	}
}
