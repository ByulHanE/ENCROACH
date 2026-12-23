package com.encroach.client.model;

import net.minecraft.util.Mth;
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
import com.encroach.client.animation.CompanionDogAnimations;

/**
 * companion_dog — 자동 생성 모델 (Blockbench 좌표 → NeoForge 1.21.1).
 * 같은 폴더의 companion_dog.bbmodel 과 내용이 같다. 텍스처: textures/companion_dog.png (64x64).
 * 뼈 이름·회전 중심은 README.md 의 표를 따른다. 애니메이션은 setupAnim 에서 이 뼈들을 움직여 구현한다.
 * modid(LAYER_LOCATION 네임스페이스)와 패키지는 실제 모드에 맞게 바꿀 것.
 */
public class CompanionDogModel<T extends Entity & CompanionDogModel.Animated> extends HierarchicalModel<T> {
	/** 엔티티가 구현할 것. 상태는 서버가 동작을 시작하는 그 틱에 엔티티 이벤트로 클라이언트에서 start(tickCount). */
	public interface Animated {
		AnimationState idleState();
		AnimationState sitState();
		AnimationState lieState();
		AnimationState bellyState();
		AnimationState petState();
		AnimationState barkState();
		AnimationState growlState();
		AnimationState eatState();
		AnimationState drinkState();
		AnimationState whineState();
		AnimationState sniffState();
		String breed();               // jindo_white · jindo_yellow · husky · retriever · beagle
		boolean isTame();
		boolean isSprinting();
	}

	public static final ModelLayerLocation LAYER_LOCATION =
			new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "companion_dog"), "main");
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart loin;
	private final ModelPart hind_r_thigh;
	private final ModelPart hind_r_lower;
	private final ModelPart hind_r_paw;
	private final ModelPart hind_l_thigh;
	private final ModelPart hind_l_lower;
	private final ModelPart hind_l_paw;
	private final ModelPart tail_1;
	private final ModelPart tail_2;
	private final ModelPart tail_3;
	private final ModelPart neck;
	private final ModelPart collar;
	private final ModelPart head;
	private final ModelPart jaw;
	private final ModelPart ear_r_up;
	private final ModelPart ear_r_flop;
	private final ModelPart ear_l_up;
	private final ModelPart ear_l_flop;
	private final ModelPart front_r_upper;
	private final ModelPart front_r_lower;
	private final ModelPart front_r_paw;
	private final ModelPart front_l_upper;
	private final ModelPart front_l_lower;
	private final ModelPart front_l_paw;

	public CompanionDogModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.loin = this.body.getChild("loin");
		this.hind_r_thigh = this.loin.getChild("hind_r_thigh");
		this.hind_r_lower = this.hind_r_thigh.getChild("hind_r_lower");
		this.hind_r_paw = this.hind_r_lower.getChild("hind_r_paw");
		this.hind_l_thigh = this.loin.getChild("hind_l_thigh");
		this.hind_l_lower = this.hind_l_thigh.getChild("hind_l_lower");
		this.hind_l_paw = this.hind_l_lower.getChild("hind_l_paw");
		this.tail_1 = this.loin.getChild("tail_1");
		this.tail_2 = this.tail_1.getChild("tail_2");
		this.tail_3 = this.tail_2.getChild("tail_3");
		this.neck = this.body.getChild("neck");
		this.collar = this.neck.getChild("collar");
		this.head = this.neck.getChild("head");
		this.jaw = this.head.getChild("jaw");
		this.ear_r_up = this.head.getChild("ear_r_up");
		this.ear_r_flop = this.head.getChild("ear_r_flop");
		this.ear_l_up = this.head.getChild("ear_l_up");
		this.ear_l_flop = this.head.getChild("ear_l_flop");
		this.front_r_upper = this.body.getChild("front_r_upper");
		this.front_r_lower = this.front_r_upper.getChild("front_r_lower");
		this.front_r_paw = this.front_r_lower.getChild("front_r_paw");
		this.front_l_upper = this.body.getChild("front_l_upper");
		this.front_l_lower = this.front_l_upper.getChild("front_l_lower");
		this.front_l_paw = this.front_l_lower.getChild("front_l_paw");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-3F, -3F, -7F, 6F, 7F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
		PartDefinition loin = body.addOrReplaceChild("loin", CubeListBuilder.create()
				.texOffs(26, 0).addBox(-2.5F, -2.5F, 0F, 5F, 5F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -0.5F, 0F, 0F, 0F, 0F));
		PartDefinition hind_r_thigh = loin.addOrReplaceChild("hind_r_thigh", CubeListBuilder.create()
				.texOffs(22, 14).addBox(-1.5F, 0F, -1.5F, 3F, 5F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-2F, 0.5F, 5F, 0F, 0F, 0F));
		PartDefinition hind_r_lower = hind_r_thigh.addOrReplaceChild("hind_r_lower", CubeListBuilder.create()
				.texOffs(34, 14).addBox(-1F, 0F, -1F, 2F, 6F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 5F, 0.5F, 0F, 0F, 0F));
		PartDefinition hind_r_paw = hind_r_lower.addOrReplaceChild("hind_r_paw", CubeListBuilder.create()
				.texOffs(0, 38).addBox(-1F, 0F, -1.5F, 2F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 6F, 0F, 0F, 0F, 0F));
		PartDefinition hind_l_thigh = loin.addOrReplaceChild("hind_l_thigh", CubeListBuilder.create()
				.texOffs(42, 14).addBox(-1.5F, 0F, -1.5F, 3F, 5F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(2F, 0.5F, 5F, 0F, 0F, 0F));
		PartDefinition hind_l_lower = hind_l_thigh.addOrReplaceChild("hind_l_lower", CubeListBuilder.create()
				.texOffs(54, 14).addBox(-1F, 0F, -1F, 2F, 6F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 5F, 0.5F, 0F, 0F, 0F));
		PartDefinition hind_l_paw = hind_l_lower.addOrReplaceChild("hind_l_paw", CubeListBuilder.create()
				.texOffs(10, 38).addBox(-1F, 0F, -1.5F, 2F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 6F, 0F, 0F, 0F, 0F));
		PartDefinition tail_1 = loin.addOrReplaceChild("tail_1", CubeListBuilder.create()
				.texOffs(30, 32).addBox(-1F, -1F, 0F, 2F, 2F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -1.5F, 7F, 0.4636F, 0F, 0F));
		PartDefinition tail_2 = tail_1.addOrReplaceChild("tail_2", CubeListBuilder.create()
				.texOffs(40, 32).addBox(-1F, -1F, 0F, 2F, 2F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.3541F, -0.1419F, 0F, 0F));
		PartDefinition tail_3 = tail_2.addOrReplaceChild("tail_3", CubeListBuilder.create()
				.texOffs(20, 38).addBox(-0.25F, -0.25F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.1623F, -0.1244F, 0F, 0F));
		PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create()
				.texOffs(0, 24).addBox(-2F, -2F, 0F, 4F, 4F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -2F, -6F, -2.2143F, 0F, 3.1416F));
		PartDefinition collar = neck.addOrReplaceChild("collar", CubeListBuilder.create()
				.texOffs(48, 24).addBox(-2.5F, -2.5F, 0F, 5F, 5F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1F, 0F, 0F, 0F));
		PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(0, 14).addBox(-3F, -3F, -4F, 6F, 5F, 5F, new CubeDeformation(0F))
				.texOffs(0, 32).addBox(-1.5F, -0.5F, -8F, 3F, 2F, 4F, new CubeDeformation(0F))
				.texOffs(10, 42).addBox(-1F, -1F, -8.5F, 2F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -0.1F, 4.3F, -2.2143F, 0F, -3.1416F));
		PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
				.texOffs(50, 32).addBox(-1.5F, 0F, -4F, 3F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(28, 38).addBox(-1F, -1F, -3.5F, 2F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2F, 4.5F, 0F, 0F, 0F));
		PartDefinition ear_r_up = head.addOrReplaceChild("ear_r_up", CubeListBuilder.create()
				.texOffs(38, 38).addBox(-1F, -3F, -0.5F, 2F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-2F, -2.5F, -1F, 0F, 0F, 0F));
		PartDefinition ear_r_flop = head.addOrReplaceChild("ear_r_flop", CubeListBuilder.create()
				.texOffs(16, 24).addBox(-1F, 0F, -1.5F, 1F, 4F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-3F, -2.5F, -1F, 0F, 0F, 0F));
		PartDefinition ear_l_up = head.addOrReplaceChild("ear_l_up", CubeListBuilder.create()
				.texOffs(44, 38).addBox(-1F, -3F, -0.5F, 2F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(2F, -2.5F, -1F, 0F, 0F, 0F));
		PartDefinition ear_l_flop = head.addOrReplaceChild("ear_l_flop", CubeListBuilder.create()
				.texOffs(24, 24).addBox(0F, 0F, -1.5F, 1F, 4F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3F, -2.5F, -1F, 0F, 0F, 0F));
		PartDefinition front_r_upper = body.addOrReplaceChild("front_r_upper", CubeListBuilder.create()
				.texOffs(32, 24).addBox(-1F, 0F, -1F, 2F, 5F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-2F, 2F, -5F, 0F, 0F, 0F));
		PartDefinition front_r_lower = front_r_upper.addOrReplaceChild("front_r_lower", CubeListBuilder.create()
				.texOffs(14, 32).addBox(-1F, 0F, -1F, 2F, 4F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 5F, 0F, 0F, 0F, 0F));
		PartDefinition front_r_paw = front_r_lower.addOrReplaceChild("front_r_paw", CubeListBuilder.create()
				.texOffs(50, 38).addBox(-1F, 0F, -1.5F, 2F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 4F, 0F, 0F, 0F, 0F));
		PartDefinition front_l_upper = body.addOrReplaceChild("front_l_upper", CubeListBuilder.create()
				.texOffs(40, 24).addBox(-1F, 0F, -1F, 2F, 5F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(2F, 2F, -5F, 0F, 0F, 0F));
		PartDefinition front_l_lower = front_l_upper.addOrReplaceChild("front_l_lower", CubeListBuilder.create()
				.texOffs(22, 32).addBox(-1F, 0F, -1F, 2F, 4F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 5F, 0F, 0F, 0F, 0F));
		PartDefinition front_l_paw = front_l_lower.addOrReplaceChild("front_l_paw", CubeListBuilder.create()
				.texOffs(0, 42).addBox(-1F, 0F, -1.5F, 2F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 4F, 0F, 0F, 0F, 0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(T e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		// 견종: 귀 모양 · 꼬리 기본 각도 (텍스처는 렌더러가 견종별로 고름, 크기 = 견종 배율)
		String br = e.breed();
		boolean up = br.equals("jindo_white") || br.equals("jindo_yellow") || br.equals("husky");
		this.ear_r_up.visible = up; this.ear_l_up.visible = up; this.ear_r_flop.visible = !up; this.ear_l_flop.visible = !up;
		this.collar.visible = e.isTame();
		boolean pose = e.sitState().isStarted() || e.lieState().isStarted() || e.bellyState().isStarted() || e.eatState().isStarted() || e.drinkState().isStarted();
		if (!pose) {
			if (e.isSprinting()) this.animateWalk(CompanionDogAnimations.GALLOP, limbSwing, limbSwingAmount, 1.6F, 2.0F);
			else this.animateWalk(CompanionDogAnimations.WALK, limbSwing, limbSwingAmount, 2.2F, 2.5F);
		}
		this.animate(e.idleState(), CompanionDogAnimations.IDLE, ageInTicks);
		this.animate(e.sitState(), CompanionDogAnimations.SIT, ageInTicks);
		this.animate(e.lieState(), CompanionDogAnimations.LIE, ageInTicks);
		this.animate(e.bellyState(), CompanionDogAnimations.BELLY, ageInTicks);
		this.animate(e.petState(), CompanionDogAnimations.PET, ageInTicks);
		this.animate(e.barkState(), CompanionDogAnimations.BARK, ageInTicks);
		this.animate(e.growlState(), CompanionDogAnimations.GROWL, ageInTicks);
		this.animate(e.eatState(), CompanionDogAnimations.EAT, ageInTicks);
		this.animate(e.drinkState(), CompanionDogAnimations.DRINK, ageInTicks);
		this.animate(e.whineState(), CompanionDogAnimations.WHINE, ageInTicks);
		this.animate(e.sniffState(), CompanionDogAnimations.SNIFF, ageInTicks);
		float[] tb = switch (br) {
			case "jindo_white" -> new float[]{-55F, -55F, -45F};
			case "jindo_yellow" -> new float[]{-55F, -55F, -45F};
			case "husky" -> new float[]{-25F, -10F, 0F};
			case "retriever" -> new float[]{50F, 10F, 5F};
			case "beagle" -> new float[]{-35F, -10F, 0F};
			default -> new float[]{0F, 0F, 0F};
		};
		this.tail_1.xRot -= tb[0] * Mth.DEG_TO_RAD; this.tail_2.xRot -= tb[1] * Mth.DEG_TO_RAD; this.tail_3.xRot -= tb[2] * Mth.DEG_TO_RAD;   // 값은 Blockbench 각도(− = 위로 말림), Java xRot 는 부호 반대
	}
}
