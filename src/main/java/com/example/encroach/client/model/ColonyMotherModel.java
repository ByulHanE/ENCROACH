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
import com.example.encroach.client.animation.ColonyMotherAnimations;

/**
 * colony_mother — 자동 생성 모델 (Blockbench 좌표 → NeoForge 1.21.1).
 * 같은 폴더의 colony_mother.bbmodel 과 내용이 같다. 텍스처: textures/colony_mother.png (256x256).
 * 뼈 이름·회전 중심은 README.md 의 표를 따른다. 애니메이션은 setupAnim 에서 이 뼈들을 움직여 구현한다.
 * modid(LAYER_LOCATION 네임스페이스)와 패키지는 실제 모드에 맞게 바꿀 것.
 */
public class ColonyMotherModel<T extends Entity & ColonyMotherModel.Animated> extends HierarchicalModel<T> {
	/** 엔티티(ColonyMotherEntity)가 구현할 것. 상태는 서버가 동작을 시작하는 그 틱에 엔티티 이벤트로 클라이언트에서 start(tickCount). */
	public interface Animated {
		int phase();          // 1~4 (동기화 데이터)
		int gait();           // 0 걷기, 1 속보(페이즈 3), 2 절뚝(감염 지대 밖)
		AnimationState idleState();      AnimationState nuzzleState();
		AnimationState noticeRoarState(); AnimationState rageRoarState();
		AnimationState attackAState();   AnimationState attackALeftState();
		AnimationState attackBState();   AnimationState attackCState();   AnimationState attackDState();
		AnimationState healInjectState(); AnimationState ovipositState(); AnimationState protectState();
		AnimationState climbState();    AnimationState hurtState();      AnimationState deathState();   AnimationState nestState();
	}

	public static final ModelLayerLocation LAYER_LOCATION =
			new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "colony_mother"), "main");
	private final ModelPart root;
	private final ModelPart right_front_upper;
	private final ModelPart right_front_fore;
	private final ModelPart right_front_paw;
	private final ModelPart right_claw_1;
	private final ModelPart right_claw_1_tip;
	private final ModelPart right_claw_2;
	private final ModelPart right_claw_2_tip;
	private final ModelPart right_claw_3;
	private final ModelPart right_claw_3_tip;
	private final ModelPart right_claw_4;
	private final ModelPart right_claw_4_tip;
	private final ModelPart left_front_upper;
	private final ModelPart left_front_fore;
	private final ModelPart left_front_paw;
	private final ModelPart left_claw_1;
	private final ModelPart left_claw_1_tip;
	private final ModelPart left_claw_2;
	private final ModelPart left_claw_2_tip;
	private final ModelPart left_claw_3;
	private final ModelPart left_claw_3_tip;
	private final ModelPart left_claw_4;
	private final ModelPart left_claw_4_tip;
	private final ModelPart right_hind_thigh;
	private final ModelPart right_hind_shin;
	private final ModelPart right_hind_ankle;
	private final ModelPart right_hind_foot;
	private final ModelPart right_hind_toe_1;
	private final ModelPart right_hind_toe_2;
	private final ModelPart right_hind_toe_3;
	private final ModelPart left_hind_thigh;
	private final ModelPart left_hind_shin;
	private final ModelPart left_hind_ankle;
	private final ModelPart left_hind_foot;
	private final ModelPart left_hind_toe_1;
	private final ModelPart left_hind_toe_2;
	private final ModelPart left_hind_toe_3;
	private final ModelPart chest;
	private final ModelPart hind_body;
	private final ModelPart womb;
	private final ModelPart umbilical_1_1;
	private final ModelPart umbilical_1_2;
	private final ModelPart umbilical_1_3;
	private final ModelPart umbilical_2_1;
	private final ModelPart umbilical_2_2;
	private final ModelPart umbilical_2_3;
	private final ModelPart umbilical_3_1;
	private final ModelPart umbilical_3_2;
	private final ModelPart umbilical_3_3;
	private final ModelPart umbilical_4_1;
	private final ModelPart umbilical_4_2;
	private final ModelPart umbilical_4_3;
	private final ModelPart tail_1;
	private final ModelPart tail_2;
	private final ModelPart tail_3;
	private final ModelPart tail_4;
	private final ModelPart tail_5;
	private final ModelPart tail_6;
	private final ModelPart ovipositor;
	private final ModelPart ovipositor_petal_1;
	private final ModelPart ovipositor_petal_2;
	private final ModelPart ovipositor_petal_3;
	private final ModelPart fused_torso;
	private final ModelPart fused_head;
	private final ModelPart fused_arm_right_1;
	private final ModelPart fused_arm_right_2;
	private final ModelPart fused_hand_right_1;
	private final ModelPart fused_hand_right_2;
	private final ModelPart fused_hand_right_3;
	private final ModelPart fused_arm_left_1;
	private final ModelPart fused_arm_left_2;
	private final ModelPart fused_hand_left_1;
	private final ModelPart fused_hand_left_2;
	private final ModelPart fused_hand_left_3;
	private final ModelPart brood_3;
	private final ModelPart brood_4;
	private final ModelPart ribcage_right;
	private final ModelPart ribcage_left;
	private final ModelPart heart_right;
	private final ModelPart heart_left;
	private final ModelPart neck_1;
	private final ModelPart neck_2;
	private final ModelPart head;
	private final ModelPart jaw_upper;
	private final ModelPart jaw_left;
	private final ModelPart jaw_right;
	private final ModelPart injector_1;
	private final ModelPart injector_2;
	private final ModelPart injector_3;
	private final ModelPart injector_4;
	private final ModelPart right_cradle_arm;
	private final ModelPart right_cradle_hand;
	private final ModelPart right_finger_1_1;
	private final ModelPart right_finger_1_2;
	private final ModelPart right_finger_1_3;
	private final ModelPart right_finger_2_1;
	private final ModelPart right_finger_2_2;
	private final ModelPart right_finger_2_3;
	private final ModelPart right_finger_3_1;
	private final ModelPart right_finger_3_2;
	private final ModelPart right_finger_3_3;
	private final ModelPart left_cradle_arm;
	private final ModelPart left_cradle_hand;
	private final ModelPart left_finger_1_1;
	private final ModelPart left_finger_1_2;
	private final ModelPart left_finger_1_3;
	private final ModelPart left_finger_2_1;
	private final ModelPart left_finger_2_2;
	private final ModelPart left_finger_2_3;
	private final ModelPart left_finger_3_1;
	private final ModelPart left_finger_3_2;
	private final ModelPart left_finger_3_3;
	private final ModelPart mantle_right_1;
	private final ModelPart mantle_right_1_lower;
	private final ModelPart mantle_right_2;
	private final ModelPart mantle_right_2_lower;
	private final ModelPart mantle_right_3;
	private final ModelPart mantle_right_3_lower;
	private final ModelPart mantle_left_1;
	private final ModelPart mantle_left_1_lower;
	private final ModelPart mantle_left_2;
	private final ModelPart mantle_left_2_lower;
	private final ModelPart mantle_left_3;
	private final ModelPart mantle_left_3_lower;
	private final ModelPart spines_right;
	private final ModelPart spines_left;
	private final ModelPart brood_1;
	private final ModelPart brood_2;
	private final ModelPart vestigial_arm_right_1;
	private final ModelPart vestigial_arm_right_2;
	private final ModelPart vestigial_hand_right_1;
	private final ModelPart vestigial_hand_right_2;
	private final ModelPart vestigial_hand_right_3;
	private final ModelPart vestigial_arm_left_1;
	private final ModelPart vestigial_arm_left_2;
	private final ModelPart vestigial_hand_left_1;
	private final ModelPart vestigial_hand_left_2;
	private final ModelPart vestigial_hand_left_3;
	private final ModelPart throne_vessel_1_1;
	private final ModelPart throne_vessel_1_2;
	private final ModelPart throne_vessel_1_3;
	private final ModelPart throne_vessel_2_1;
	private final ModelPart throne_vessel_2_2;
	private final ModelPart throne_vessel_2_3;
	private final ModelPart throne_vessel_3_1;
	private final ModelPart throne_vessel_3_2;
	private final ModelPart throne_vessel_3_3;

	public ColonyMotherModel(ModelPart root) {
		this.root = root;
		this.right_front_upper = root.getChild("right_front_upper");
		this.right_front_fore = this.right_front_upper.getChild("right_front_fore");
		this.right_front_paw = this.right_front_fore.getChild("right_front_paw");
		this.right_claw_1 = this.right_front_paw.getChild("right_claw_1");
		this.right_claw_1_tip = this.right_front_paw.getChild("right_claw_1_tip");
		this.right_claw_2 = this.right_front_paw.getChild("right_claw_2");
		this.right_claw_2_tip = this.right_front_paw.getChild("right_claw_2_tip");
		this.right_claw_3 = this.right_front_paw.getChild("right_claw_3");
		this.right_claw_3_tip = this.right_front_paw.getChild("right_claw_3_tip");
		this.right_claw_4 = this.right_front_paw.getChild("right_claw_4");
		this.right_claw_4_tip = this.right_front_paw.getChild("right_claw_4_tip");
		this.left_front_upper = root.getChild("left_front_upper");
		this.left_front_fore = this.left_front_upper.getChild("left_front_fore");
		this.left_front_paw = this.left_front_fore.getChild("left_front_paw");
		this.left_claw_1 = this.left_front_paw.getChild("left_claw_1");
		this.left_claw_1_tip = this.left_front_paw.getChild("left_claw_1_tip");
		this.left_claw_2 = this.left_front_paw.getChild("left_claw_2");
		this.left_claw_2_tip = this.left_front_paw.getChild("left_claw_2_tip");
		this.left_claw_3 = this.left_front_paw.getChild("left_claw_3");
		this.left_claw_3_tip = this.left_front_paw.getChild("left_claw_3_tip");
		this.left_claw_4 = this.left_front_paw.getChild("left_claw_4");
		this.left_claw_4_tip = this.left_front_paw.getChild("left_claw_4_tip");
		this.right_hind_thigh = root.getChild("right_hind_thigh");
		this.right_hind_shin = this.right_hind_thigh.getChild("right_hind_shin");
		this.right_hind_ankle = this.right_hind_shin.getChild("right_hind_ankle");
		this.right_hind_foot = this.right_hind_ankle.getChild("right_hind_foot");
		this.right_hind_toe_1 = this.right_hind_foot.getChild("right_hind_toe_1");
		this.right_hind_toe_2 = this.right_hind_foot.getChild("right_hind_toe_2");
		this.right_hind_toe_3 = this.right_hind_foot.getChild("right_hind_toe_3");
		this.left_hind_thigh = root.getChild("left_hind_thigh");
		this.left_hind_shin = this.left_hind_thigh.getChild("left_hind_shin");
		this.left_hind_ankle = this.left_hind_shin.getChild("left_hind_ankle");
		this.left_hind_foot = this.left_hind_ankle.getChild("left_hind_foot");
		this.left_hind_toe_1 = this.left_hind_foot.getChild("left_hind_toe_1");
		this.left_hind_toe_2 = this.left_hind_foot.getChild("left_hind_toe_2");
		this.left_hind_toe_3 = this.left_hind_foot.getChild("left_hind_toe_3");
		this.chest = root.getChild("chest");
		this.hind_body = this.chest.getChild("hind_body");
		this.womb = this.hind_body.getChild("womb");
		this.umbilical_1_1 = this.womb.getChild("umbilical_1_1");
		this.umbilical_1_2 = this.womb.getChild("umbilical_1_2");
		this.umbilical_1_3 = this.womb.getChild("umbilical_1_3");
		this.umbilical_2_1 = this.womb.getChild("umbilical_2_1");
		this.umbilical_2_2 = this.womb.getChild("umbilical_2_2");
		this.umbilical_2_3 = this.womb.getChild("umbilical_2_3");
		this.umbilical_3_1 = this.womb.getChild("umbilical_3_1");
		this.umbilical_3_2 = this.womb.getChild("umbilical_3_2");
		this.umbilical_3_3 = this.womb.getChild("umbilical_3_3");
		this.umbilical_4_1 = this.womb.getChild("umbilical_4_1");
		this.umbilical_4_2 = this.womb.getChild("umbilical_4_2");
		this.umbilical_4_3 = this.womb.getChild("umbilical_4_3");
		this.tail_1 = this.hind_body.getChild("tail_1");
		this.tail_2 = this.tail_1.getChild("tail_2");
		this.tail_3 = this.tail_2.getChild("tail_3");
		this.tail_4 = this.tail_3.getChild("tail_4");
		this.tail_5 = this.tail_4.getChild("tail_5");
		this.tail_6 = this.tail_5.getChild("tail_6");
		this.ovipositor = this.tail_6.getChild("ovipositor");
		this.ovipositor_petal_1 = this.ovipositor.getChild("ovipositor_petal_1");
		this.ovipositor_petal_2 = this.ovipositor.getChild("ovipositor_petal_2");
		this.ovipositor_petal_3 = this.ovipositor.getChild("ovipositor_petal_3");
		this.fused_torso = this.hind_body.getChild("fused_torso");
		this.fused_head = this.fused_torso.getChild("fused_head");
		this.fused_arm_right_1 = this.fused_torso.getChild("fused_arm_right_1");
		this.fused_arm_right_2 = this.fused_torso.getChild("fused_arm_right_2");
		this.fused_hand_right_1 = this.fused_torso.getChild("fused_hand_right_1");
		this.fused_hand_right_2 = this.fused_torso.getChild("fused_hand_right_2");
		this.fused_hand_right_3 = this.fused_torso.getChild("fused_hand_right_3");
		this.fused_arm_left_1 = this.fused_torso.getChild("fused_arm_left_1");
		this.fused_arm_left_2 = this.fused_torso.getChild("fused_arm_left_2");
		this.fused_hand_left_1 = this.fused_torso.getChild("fused_hand_left_1");
		this.fused_hand_left_2 = this.fused_torso.getChild("fused_hand_left_2");
		this.fused_hand_left_3 = this.fused_torso.getChild("fused_hand_left_3");
		this.brood_3 = this.hind_body.getChild("brood_3");
		this.brood_4 = this.hind_body.getChild("brood_4");
		this.ribcage_right = this.chest.getChild("ribcage_right");
		this.ribcage_left = this.chest.getChild("ribcage_left");
		this.heart_right = this.chest.getChild("heart_right");
		this.heart_left = this.chest.getChild("heart_left");
		this.neck_1 = this.chest.getChild("neck_1");
		this.neck_2 = this.neck_1.getChild("neck_2");
		this.head = this.neck_2.getChild("head");
		this.jaw_upper = this.head.getChild("jaw_upper");
		this.jaw_left = this.head.getChild("jaw_left");
		this.jaw_right = this.head.getChild("jaw_right");
		this.injector_1 = this.head.getChild("injector_1");
		this.injector_2 = this.head.getChild("injector_2");
		this.injector_3 = this.head.getChild("injector_3");
		this.injector_4 = this.head.getChild("injector_4");
		this.right_cradle_arm = this.chest.getChild("right_cradle_arm");
		this.right_cradle_hand = this.right_cradle_arm.getChild("right_cradle_hand");
		this.right_finger_1_1 = this.right_cradle_hand.getChild("right_finger_1_1");
		this.right_finger_1_2 = this.right_cradle_hand.getChild("right_finger_1_2");
		this.right_finger_1_3 = this.right_cradle_hand.getChild("right_finger_1_3");
		this.right_finger_2_1 = this.right_cradle_hand.getChild("right_finger_2_1");
		this.right_finger_2_2 = this.right_cradle_hand.getChild("right_finger_2_2");
		this.right_finger_2_3 = this.right_cradle_hand.getChild("right_finger_2_3");
		this.right_finger_3_1 = this.right_cradle_hand.getChild("right_finger_3_1");
		this.right_finger_3_2 = this.right_cradle_hand.getChild("right_finger_3_2");
		this.right_finger_3_3 = this.right_cradle_hand.getChild("right_finger_3_3");
		this.left_cradle_arm = this.chest.getChild("left_cradle_arm");
		this.left_cradle_hand = this.left_cradle_arm.getChild("left_cradle_hand");
		this.left_finger_1_1 = this.left_cradle_hand.getChild("left_finger_1_1");
		this.left_finger_1_2 = this.left_cradle_hand.getChild("left_finger_1_2");
		this.left_finger_1_3 = this.left_cradle_hand.getChild("left_finger_1_3");
		this.left_finger_2_1 = this.left_cradle_hand.getChild("left_finger_2_1");
		this.left_finger_2_2 = this.left_cradle_hand.getChild("left_finger_2_2");
		this.left_finger_2_3 = this.left_cradle_hand.getChild("left_finger_2_3");
		this.left_finger_3_1 = this.left_cradle_hand.getChild("left_finger_3_1");
		this.left_finger_3_2 = this.left_cradle_hand.getChild("left_finger_3_2");
		this.left_finger_3_3 = this.left_cradle_hand.getChild("left_finger_3_3");
		this.mantle_right_1 = this.chest.getChild("mantle_right_1");
		this.mantle_right_1_lower = this.mantle_right_1.getChild("mantle_right_1_lower");
		this.mantle_right_2 = this.chest.getChild("mantle_right_2");
		this.mantle_right_2_lower = this.mantle_right_2.getChild("mantle_right_2_lower");
		this.mantle_right_3 = this.chest.getChild("mantle_right_3");
		this.mantle_right_3_lower = this.mantle_right_3.getChild("mantle_right_3_lower");
		this.mantle_left_1 = this.chest.getChild("mantle_left_1");
		this.mantle_left_1_lower = this.mantle_left_1.getChild("mantle_left_1_lower");
		this.mantle_left_2 = this.chest.getChild("mantle_left_2");
		this.mantle_left_2_lower = this.mantle_left_2.getChild("mantle_left_2_lower");
		this.mantle_left_3 = this.chest.getChild("mantle_left_3");
		this.mantle_left_3_lower = this.mantle_left_3.getChild("mantle_left_3_lower");
		this.spines_right = this.chest.getChild("spines_right");
		this.spines_left = this.chest.getChild("spines_left");
		this.brood_1 = this.chest.getChild("brood_1");
		this.brood_2 = this.chest.getChild("brood_2");
		this.vestigial_arm_right_1 = this.chest.getChild("vestigial_arm_right_1");
		this.vestigial_arm_right_2 = this.chest.getChild("vestigial_arm_right_2");
		this.vestigial_hand_right_1 = this.chest.getChild("vestigial_hand_right_1");
		this.vestigial_hand_right_2 = this.chest.getChild("vestigial_hand_right_2");
		this.vestigial_hand_right_3 = this.chest.getChild("vestigial_hand_right_3");
		this.vestigial_arm_left_1 = this.chest.getChild("vestigial_arm_left_1");
		this.vestigial_arm_left_2 = this.chest.getChild("vestigial_arm_left_2");
		this.vestigial_hand_left_1 = this.chest.getChild("vestigial_hand_left_1");
		this.vestigial_hand_left_2 = this.chest.getChild("vestigial_hand_left_2");
		this.vestigial_hand_left_3 = this.chest.getChild("vestigial_hand_left_3");
		this.throne_vessel_1_1 = this.chest.getChild("throne_vessel_1_1");
		this.throne_vessel_1_2 = this.chest.getChild("throne_vessel_1_2");
		this.throne_vessel_1_3 = this.chest.getChild("throne_vessel_1_3");
		this.throne_vessel_2_1 = this.chest.getChild("throne_vessel_2_1");
		this.throne_vessel_2_2 = this.chest.getChild("throne_vessel_2_2");
		this.throne_vessel_2_3 = this.chest.getChild("throne_vessel_2_3");
		this.throne_vessel_3_1 = this.chest.getChild("throne_vessel_3_1");
		this.throne_vessel_3_2 = this.chest.getChild("throne_vessel_3_2");
		this.throne_vessel_3_3 = this.chest.getChild("throne_vessel_3_3");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition right_front_upper = partdefinition.addOrReplaceChild("right_front_upper", CubeListBuilder.create()
				.texOffs(140, 42).addBox(-3.5F, 0F, -3.5F, 7F, 14F, 7F, new CubeDeformation(0F))
				.texOffs(214, 137).addBox(-4.2F, 4F, -2F, 1F, 6F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-9F, -14F, -12F, -0.1047F, 0F, 0F));
		PartDefinition right_front_fore = right_front_upper.addOrReplaceChild("right_front_fore", CubeListBuilder.create()
				.texOffs(230, 0).addBox(-3F, 0F, -3F, 6F, 20F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 14F, 0F, 0.1396F, 0F, 0F));
		PartDefinition right_front_paw = right_front_fore.addOrReplaceChild("right_front_paw", CubeListBuilder.create()
				.texOffs(44, 137).addBox(-4F, 1F, -3F, 8F, 3F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 20F, 0F, -0.0349F, 0F, 0F));
		PartDefinition right_claw_1 = right_front_paw.addOrReplaceChild("right_claw_1", CubeListBuilder.create()
				.texOffs(32, 166).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(2.6F, 2.2F, -2.6F, 0.1609F, 3.0359F, 0F));
		PartDefinition right_claw_1_tip = right_front_paw.addOrReplaceChild("right_claw_1_tip", CubeListBuilder.create()
				.texOffs(76, 174).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3.12F, 1.4F, -7.5F, -0.2439F, 3.0444F, 0F));
		PartDefinition right_claw_2 = right_front_paw.addOrReplaceChild("right_claw_2", CubeListBuilder.create()
				.texOffs(46, 166).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2.2F, -2.6F, 0.1618F, -3.1416F, 0F));
		PartDefinition right_claw_2_tip = right_front_paw.addOrReplaceChild("right_claw_2_tip", CubeListBuilder.create()
				.texOffs(88, 174).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 1.4F, -7.5F, -0.245F, -3.1416F, 0F));
		PartDefinition right_claw_3 = right_front_paw.addOrReplaceChild("right_claw_3", CubeListBuilder.create()
				.texOffs(60, 166).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-2.6F, 2.2F, -2.6F, 0.1609F, -3.0359F, 0F));
		PartDefinition right_claw_3_tip = right_front_paw.addOrReplaceChild("right_claw_3_tip", CubeListBuilder.create()
				.texOffs(100, 174).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-3.12F, 1.4F, -7.5F, -0.2439F, -3.0444F, 0F));
		PartDefinition right_claw_4 = right_front_paw.addOrReplaceChild("right_claw_4", CubeListBuilder.create()
				.texOffs(112, 174).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3.6F, 2.6F, -0.5F, 0.0554F, 2.5536F, 0F));
		PartDefinition right_claw_4_tip = right_front_paw.addOrReplaceChild("right_claw_4_tip", CubeListBuilder.create()
				.texOffs(54, 181).addBox(-1F, -1F, 0F, 2F, 2F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(5.6F, 2.4F, -3.5F, -0.0312F, 2.889F, 0F));
		PartDefinition left_front_upper = partdefinition.addOrReplaceChild("left_front_upper", CubeListBuilder.create()
				.texOffs(168, 42).addBox(-3.5F, 0F, -3.5F, 7F, 14F, 7F, new CubeDeformation(0F))
				.texOffs(124, 174).addBox(3F, 7F, -3F, 2F, 3F, 3F, new CubeDeformation(0F))
				.texOffs(200, 181).addBox(3F, 4F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(9F, -14F, -12F, -0.1745F, 0F, 0F));
		PartDefinition left_front_fore = left_front_upper.addOrReplaceChild("left_front_fore", CubeListBuilder.create()
				.texOffs(0, 42).addBox(-3F, 0F, -3F, 6F, 20F, 6F, new CubeDeformation(0F))
				.texOffs(64, 181).addBox(2.6F, 7F, -1F, 1F, 3F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 14F, 0F, 0.2094F, 0F, 0F));
		PartDefinition left_front_paw = left_front_fore.addOrReplaceChild("left_front_paw", CubeListBuilder.create()
				.texOffs(74, 137).addBox(-4F, 1F, -3F, 8F, 3F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 20F, 0F, -0.0349F, 0F, 0F));
		PartDefinition left_claw_1 = left_front_paw.addOrReplaceChild("left_claw_1", CubeListBuilder.create()
				.texOffs(74, 166).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(2.6F, 2.2F, -2.6F, 0.1609F, 3.0359F, 0F));
		PartDefinition left_claw_1_tip = left_front_paw.addOrReplaceChild("left_claw_1_tip", CubeListBuilder.create()
				.texOffs(134, 174).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3.12F, 1.4F, -7.5F, -0.2439F, 3.0444F, 0F));
		PartDefinition left_claw_2 = left_front_paw.addOrReplaceChild("left_claw_2", CubeListBuilder.create()
				.texOffs(88, 166).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2.2F, -2.6F, 0.1618F, -3.1416F, 0F));
		PartDefinition left_claw_2_tip = left_front_paw.addOrReplaceChild("left_claw_2_tip", CubeListBuilder.create()
				.texOffs(146, 174).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 1.4F, -7.5F, -0.245F, -3.1416F, 0F));
		PartDefinition left_claw_3 = left_front_paw.addOrReplaceChild("left_claw_3", CubeListBuilder.create()
				.texOffs(102, 166).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-2.6F, 2.2F, -2.6F, 0.1609F, -3.0359F, 0F));
		PartDefinition left_claw_3_tip = left_front_paw.addOrReplaceChild("left_claw_3_tip", CubeListBuilder.create()
				.texOffs(158, 174).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-3.12F, 1.4F, -7.5F, -0.2439F, -3.0444F, 0F));
		PartDefinition left_claw_4 = left_front_paw.addOrReplaceChild("left_claw_4", CubeListBuilder.create()
				.texOffs(170, 174).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-3.6F, 2.6F, -0.5F, 0.0554F, -2.5536F, 0F));
		PartDefinition left_claw_4_tip = left_front_paw.addOrReplaceChild("left_claw_4_tip", CubeListBuilder.create()
				.texOffs(70, 181).addBox(-1F, -1F, 0F, 2F, 2F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-5.6F, 2.4F, -3.5F, -0.0312F, -2.889F, 0F));
		PartDefinition right_hind_thigh = partdefinition.addOrReplaceChild("right_hind_thigh", CubeListBuilder.create()
				.texOffs(72, 42).addBox(-4F, 0F, -4.5F, 8F, 14F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-8F, -10F, 15F, -0.5236F, 0F, 0F));
		PartDefinition right_hind_shin = right_hind_thigh.addOrReplaceChild("right_hind_shin", CubeListBuilder.create()
				.texOffs(124, 68).addBox(-2.5F, 0F, -2.5F, 5F, 14F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 14F, 0F, 1.117F, 0F, 0F));
		PartDefinition right_hind_ankle = right_hind_shin.addOrReplaceChild("right_hind_ankle", CubeListBuilder.create()
				.texOffs(122, 108).addBox(-2F, 0F, -2F, 4F, 9F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 14F, 0F, -0.6981F, 0F, 0F));
		PartDefinition right_hind_foot = right_hind_ankle.addOrReplaceChild("right_hind_foot", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0F, 9F, 0F, 0.1047F, 0F, 0F));
		PartDefinition right_hind_toe_1 = right_hind_foot.addOrReplaceChild("right_hind_toe_1", CubeListBuilder.create()
				.texOffs(222, 137).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -0.4F, 0F, 0F, -2.618F, 0F));
		PartDefinition right_hind_toe_2 = right_hind_foot.addOrReplaceChild("right_hind_toe_2", CubeListBuilder.create()
				.texOffs(0, 148).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -0.4F, 0F, 0F, -3.1416F, 0F));
		PartDefinition right_hind_toe_3 = right_hind_foot.addOrReplaceChild("right_hind_toe_3", CubeListBuilder.create()
				.texOffs(18, 148).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -0.4F, 0F, 0F, 2.618F, 0F));
		PartDefinition left_hind_thigh = partdefinition.addOrReplaceChild("left_hind_thigh", CubeListBuilder.create()
				.texOffs(106, 42).addBox(-4F, 0F, -4.5F, 8F, 14F, 9F, new CubeDeformation(0F))
				.texOffs(72, 157).addBox(3.6F, 4F, -2F, 1F, 5F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(8F, -10F, 15F, -0.4538F, 0F, 0F));
		PartDefinition left_hind_shin = left_hind_thigh.addOrReplaceChild("left_hind_shin", CubeListBuilder.create()
				.texOffs(144, 68).addBox(-2.5F, 0F, -2.5F, 5F, 14F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 14F, 0F, 1.0472F, 0F, 0F));
		PartDefinition left_hind_ankle = left_hind_shin.addOrReplaceChild("left_hind_ankle", CubeListBuilder.create()
				.texOffs(138, 108).addBox(-2F, 0F, -2F, 4F, 9F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 14F, 0F, -0.6981F, 0F, 0F));
		PartDefinition left_hind_foot = left_hind_ankle.addOrReplaceChild("left_hind_foot", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0F, 9F, 0F, 0.1047F, 0F, 0F));
		PartDefinition left_hind_toe_1 = left_hind_foot.addOrReplaceChild("left_hind_toe_1", CubeListBuilder.create()
				.texOffs(36, 148).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -0.4F, 0F, 0F, -2.618F, 0F));
		PartDefinition left_hind_toe_2 = left_hind_foot.addOrReplaceChild("left_hind_toe_2", CubeListBuilder.create()
				.texOffs(54, 148).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -0.4F, 0F, 0F, -3.1416F, 0F));
		PartDefinition left_hind_toe_3 = left_hind_foot.addOrReplaceChild("left_hind_toe_3", CubeListBuilder.create()
				.texOffs(72, 148).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -0.4F, 0F, 0F, 2.618F, 0F));
		PartDefinition chest = partdefinition.addOrReplaceChild("chest", CubeListBuilder.create()
				.texOffs(164, 68).addBox(-12F, -14F, -13F, 9F, 4F, 15F, new CubeDeformation(0F))
				.texOffs(0, 89).addBox(3F, -14F, -13F, 9F, 4F, 15F, new CubeDeformation(0F))
				.texOffs(0, 0).addBox(-10F, -10F, -14F, 20F, 20F, 22F, new CubeDeformation(0F))
				.texOffs(102, 195).addBox(3F, 6F, -15F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(106, 195).addBox(-4F, 5F, -15F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(110, 195).addBox(3F, 4F, -15F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(114, 195).addBox(-4F, 3F, -15F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(118, 195).addBox(3F, 2F, -15F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(122, 195).addBox(-4F, 1F, -15F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(126, 195).addBox(3F, 0F, -15F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(130, 195).addBox(-4F, -1F, -15F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(134, 195).addBox(3F, -2F, -15F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(138, 195).addBox(-4F, -3F, -15F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(142, 195).addBox(3F, -4F, -15F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(146, 195).addBox(-4F, -5F, -15F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -10F, -6F, 0F, 0F, 0F));
		PartDefinition hind_body = chest.addOrReplaceChild("hind_body", CubeListBuilder.create()
				.texOffs(84, 0).addBox(-8F, -6F, 0F, 16F, 14F, 18F, new CubeDeformation(0F))
				.texOffs(116, 166).addBox(-7F, -9F, 1F, 14F, 3F, 4F, new CubeDeformation(0F))
				.texOffs(152, 166).addBox(-6.5F, -9F, 7F, 13F, 3F, 4F, new CubeDeformation(0F))
				.texOffs(186, 166).addBox(-6F, -9F, 13F, 12F, 3F, 4F, new CubeDeformation(0F))
				.texOffs(208, 181).addBox(-1F, -9.5F, -1F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(216, 181).addBox(-1F, -9.5F, 5F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(224, 181).addBox(-1F, -9.5F, 11F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(232, 181).addBox(-1F, -9F, 17F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2F, 8F, -0.0524F, 0F, 0F));
		PartDefinition womb = hind_body.addOrReplaceChild("womb", CubeListBuilder.create()
				.texOffs(152, 0).addBox(-8.5F, 6F, -11F, 17F, 8F, 22F, new CubeDeformation(0F))
				.texOffs(0, 68).addBox(-6.5F, 3F, -9F, 13F, 3F, 18F, new CubeDeformation(0F))
				.texOffs(206, 108).addBox(-4F, 2F, -5.5F, 8F, 1F, 11F, new CubeDeformation(0F))
				.texOffs(62, 68).addBox(-6.5F, 14F, -9F, 13F, 3F, 18F, new CubeDeformation(0F))
				.texOffs(0, 125).addBox(-4F, 17F, -5.5F, 8F, 1F, 11F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 8F, 7F, 0F, 0F, 0F));
		PartDefinition umbilical_1_1 = womb.addOrReplaceChild("umbilical_1_1", CubeListBuilder.create()
				.texOffs(240, 181).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(4F, 16.8F, -6F, -1.2027F, 2.3562F, 0F));
		PartDefinition umbilical_1_2 = womb.addOrReplaceChild("umbilical_1_2", CubeListBuilder.create()
				.texOffs(248, 181).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(4.6F, 19F, -6.6F, -0.3659F, -0.2915F, 0F));
		PartDefinition umbilical_1_3 = womb.addOrReplaceChild("umbilical_1_3", CubeListBuilder.create()
				.texOffs(0, 187).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(4F, 19.8F, -4.6F, 0.5097F, -0.4636F, 0F));
		PartDefinition umbilical_2_1 = womb.addOrReplaceChild("umbilical_2_1", CubeListBuilder.create()
				.texOffs(8, 187).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-4F, 16.8F, -6F, -1.2027F, -2.3562F, 0F));
		PartDefinition umbilical_2_2 = womb.addOrReplaceChild("umbilical_2_2", CubeListBuilder.create()
				.texOffs(16, 187).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-4.6F, 19F, -6.6F, -0.3659F, 0.2915F, 0F));
		PartDefinition umbilical_2_3 = womb.addOrReplaceChild("umbilical_2_3", CubeListBuilder.create()
				.texOffs(24, 187).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-4F, 19.8F, -4.6F, 0.5097F, 0.4636F, 0F));
		PartDefinition umbilical_3_1 = womb.addOrReplaceChild("umbilical_3_1", CubeListBuilder.create()
				.texOffs(32, 187).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(4F, 16.8F, 4F, -1.2027F, 2.3562F, 0F));
		PartDefinition umbilical_3_2 = womb.addOrReplaceChild("umbilical_3_2", CubeListBuilder.create()
				.texOffs(40, 187).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(4.6F, 19F, 3.4F, -0.3659F, -0.2915F, 0F));
		PartDefinition umbilical_3_3 = womb.addOrReplaceChild("umbilical_3_3", CubeListBuilder.create()
				.texOffs(48, 187).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(4F, 19.8F, 5.4F, 0.5097F, -0.4636F, 0F));
		PartDefinition umbilical_4_1 = womb.addOrReplaceChild("umbilical_4_1", CubeListBuilder.create()
				.texOffs(56, 187).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-4F, 16.8F, 4F, -1.2027F, -2.3562F, 0F));
		PartDefinition umbilical_4_2 = womb.addOrReplaceChild("umbilical_4_2", CubeListBuilder.create()
				.texOffs(64, 187).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-4.6F, 19F, 3.4F, -0.3659F, 0.2915F, 0F));
		PartDefinition umbilical_4_3 = womb.addOrReplaceChild("umbilical_4_3", CubeListBuilder.create()
				.texOffs(72, 187).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-4F, 19.8F, 5.4F, 0.5097F, 0.4636F, 0F));
		PartDefinition tail_1 = hind_body.addOrReplaceChild("tail_1", CubeListBuilder.create()
				.texOffs(82, 125).addBox(-4.5F, -2F, -0.5F, 9F, 4F, 7F, new CubeDeformation(0F))
				.texOffs(80, 157).addBox(-3.5F, -4F, 0F, 7F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(80, 181).addBox(-2F, -5F, 1F, 4F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(106, 157).addBox(-3.5F, 2F, 0F, 7F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(96, 181).addBox(-2F, 4F, 1F, 4F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2F, 18F, -0.5934F, 0F, 0F));
		PartDefinition tail_2 = tail_1.addOrReplaceChild("tail_2", CubeListBuilder.create()
				.texOffs(104, 137).addBox(-4F, -1.5F, -0.5F, 8F, 3F, 7F, new CubeDeformation(0F))
				.texOffs(218, 166).addBox(-3F, -2.5F, 0F, 6F, 1F, 6F, new CubeDeformation(0F))
				.texOffs(112, 181).addBox(-1.5F, -3.5F, 1F, 3F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(0, 174).addBox(-3F, 1.5F, 0F, 6F, 1F, 6F, new CubeDeformation(0F))
				.texOffs(126, 181).addBox(-1.5F, 2.5F, 1F, 3F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0.5F, 6F, -0.1745F, 0F, 0F));
		PartDefinition tail_3 = tail_2.addOrReplaceChild("tail_3", CubeListBuilder.create()
				.texOffs(90, 148).addBox(-3.5F, -1.5F, -0.5F, 7F, 3F, 6F, new CubeDeformation(0F))
				.texOffs(182, 174).addBox(-2.5F, -2.5F, 0F, 5F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(80, 187).addBox(-1.5F, -3.5F, 1F, 3F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(202, 174).addBox(-2.5F, 1.5F, 0F, 5F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(92, 187).addBox(-1.5F, 2.5F, 1F, 3F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0.5F, 6F, -0.1396F, 0F, 0F));
		PartDefinition tail_4 = tail_3.addOrReplaceChild("tail_4", CubeListBuilder.create()
				.texOffs(132, 157).addBox(-3F, -1F, -0.5F, 6F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(222, 174).addBox(-2F, -2F, 0F, 4F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(104, 187).addBox(-1.5F, -3F, 1F, 3F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(0, 181).addBox(-2F, 1F, 0F, 4F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(116, 187).addBox(-1.5F, 2F, 1F, 3F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0.5F, 5F, -0.1047F, 0F, 0F));
		PartDefinition tail_5 = tail_4.addOrReplaceChild("tail_5", CubeListBuilder.create()
				.texOffs(24, 174).addBox(-2.5F, -1F, -0.5F, 5F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(140, 181).addBox(-2F, -2F, 0F, 4F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(128, 187).addBox(-1F, -3F, 0.5F, 2F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(156, 181).addBox(-2F, 1F, 0F, 4F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(138, 187).addBox(-1F, 2F, 0.5F, 2F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0.5F, 5F, -0.0698F, 0F, 0F));
		PartDefinition tail_6 = tail_5.addOrReplaceChild("tail_6", CubeListBuilder.create()
				.texOffs(44, 174).addBox(-2F, -1F, -0.5F, 4F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(172, 181).addBox(-1.5F, -2F, 0F, 3F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(148, 187).addBox(-1F, -3F, 0.5F, 2F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(186, 181).addBox(-1.5F, 1F, 0F, 3F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(158, 187).addBox(-1F, 2F, 0.5F, 2F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0.5F, 4F, -0.0349F, 0F, 0F));
		PartDefinition ovipositor = tail_6.addOrReplaceChild("ovipositor", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0F, 0.5F, 4F, 0F, 0F, 0F));
		PartDefinition ovipositor_petal_1 = ovipositor.addOrReplaceChild("ovipositor_petal_1", CubeListBuilder.create()
				.texOffs(168, 187).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -1.1F, 0F, 0F, 0F, 0F));
		PartDefinition ovipositor_petal_2 = ovipositor.addOrReplaceChild("ovipositor_petal_2", CubeListBuilder.create()
				.texOffs(176, 187).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.1F, 0.7F, 0F, 0F, 0F, 0F));
		PartDefinition ovipositor_petal_3 = ovipositor.addOrReplaceChild("ovipositor_petal_3", CubeListBuilder.create()
				.texOffs(184, 187).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.1F, 0.7F, 0F, 0F, 0F, 0F));
		PartDefinition fused_torso = hind_body.addOrReplaceChild("fused_torso", CubeListBuilder.create()
				.texOffs(38, 125).addBox(-3F, -8F, -2F, 6F, 8F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -8F, 15F, -0.4189F, 0F, 0.1047F));
		PartDefinition fused_head = fused_torso.addOrReplaceChild("fused_head", CubeListBuilder.create()
				.texOffs(134, 137).addBox(-2.5F, -5F, -2.5F, 5F, 5F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -8F, 0F, -0.4887F, 0F, -0.2793F));
		PartDefinition fused_arm_right_1 = fused_torso.addOrReplaceChild("fused_arm_right_1", CubeListBuilder.create()
				.texOffs(116, 148).addBox(-1F, -1F, 0F, 2F, 2F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-3F, -7F, 0F, 1.0857F, -1.249F, 0F));
		PartDefinition fused_arm_right_2 = fused_torso.addOrReplaceChild("fused_arm_right_2", CubeListBuilder.create()
				.texOffs(156, 157).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-6F, -13F, 1F, 1.3131F, -2.8198F, 0F));
		PartDefinition fused_hand_right_1 = fused_torso.addOrReplaceChild("fused_hand_right_1", CubeListBuilder.create()
				.texOffs(192, 187).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-6.5F, -19F, -0.5F, 1.176F, -1.5708F, 0F));
		PartDefinition fused_hand_right_2 = fused_torso.addOrReplaceChild("fused_hand_right_2", CubeListBuilder.create()
				.texOffs(88, 191).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-6.5F, -19F, -0.5F, 1.3258F, -3.1416F, 0F));
		PartDefinition fused_hand_right_3 = fused_torso.addOrReplaceChild("fused_hand_right_3", CubeListBuilder.create()
				.texOffs(200, 187).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-6.5F, -19F, -0.5F, 1.176F, 1.5708F, 0F));
		PartDefinition fused_arm_left_1 = fused_torso.addOrReplaceChild("fused_arm_left_1", CubeListBuilder.create()
				.texOffs(172, 157).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3F, -7F, 0F, 0.9582F, 1.249F, 0F));
		PartDefinition fused_arm_left_2 = fused_torso.addOrReplaceChild("fused_arm_left_2", CubeListBuilder.create()
				.texOffs(188, 157).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(6F, -11.5F, 1F, 1.231F, 2.3562F, 0F));
		PartDefinition fused_hand_left_1 = fused_torso.addOrReplaceChild("fused_hand_left_1", CubeListBuilder.create()
				.texOffs(208, 187).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(7.5F, -17.5F, -0.5F, 1.176F, 1.5708F, 0F));
		PartDefinition fused_hand_left_2 = fused_torso.addOrReplaceChild("fused_hand_left_2", CubeListBuilder.create()
				.texOffs(94, 191).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(7.5F, -17.5F, -0.5F, 1.3258F, -3.1416F, 0F));
		PartDefinition fused_hand_left_3 = fused_torso.addOrReplaceChild("fused_hand_left_3", CubeListBuilder.create()
				.texOffs(216, 187).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(7.5F, -17.5F, -0.5F, 1.176F, -1.5708F, 0F));
		PartDefinition brood_3 = hind_body.addOrReplaceChild("brood_3", CubeListBuilder.create()
				.texOffs(134, 148).addBox(-1.5F, -3F, -3F, 3F, 3F, 6F, new CubeDeformation(0F))
				.texOffs(224, 187).addBox(-1F, -2F, -5F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3F, -7F, 6F, 0F, 0.2618F, 0F));
		PartDefinition brood_4 = hind_body.addOrReplaceChild("brood_4", CubeListBuilder.create()
				.texOffs(152, 148).addBox(-1.5F, -3F, -3F, 3F, 3F, 6F, new CubeDeformation(0F))
				.texOffs(232, 187).addBox(-1F, -2F, -5F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-4F, -7F, 11F, 0F, -0.6109F, 0F));
		PartDefinition ribcage_right = chest.addOrReplaceChild("ribcage_right", CubeListBuilder.create()
				.texOffs(100, 191).addBox(-5F, 4F, -2.4F, 6F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(116, 191).addBox(-5F, 1.6F, -2.4F, 6F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(132, 191).addBox(-5F, -0.8F, -2.4F, 6F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(148, 191).addBox(-5F, -3.2F, -2.4F, 6F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-3F, 3F, -14F, 0F, 0.1745F, 0F));
		PartDefinition ribcage_left = chest.addOrReplaceChild("ribcage_left", CubeListBuilder.create()
				.texOffs(164, 191).addBox(-1F, 4F, -2.4F, 6F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(180, 191).addBox(-1F, 1.6F, -2.4F, 6F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(196, 191).addBox(-1F, -0.8F, -2.4F, 6F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(212, 191).addBox(-1F, -3.2F, -2.4F, 6F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3F, 3F, -14F, 0F, -0.1745F, 0F));
		PartDefinition heart_right = chest.addOrReplaceChild("heart_right", CubeListBuilder.create()
				.texOffs(62, 174).addBox(-2.5F, -3F, -2.5F, 4F, 4F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.5F, 3F, -14F, 0F, 0F, 0F));
		PartDefinition heart_left = chest.addOrReplaceChild("heart_left", CubeListBuilder.create()
				.texOffs(18, 181).addBox(-0.5F, -2F, -2F, 3F, 3F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.5F, 6F, -14F, 0F, 0F, 0F));
		PartDefinition neck_1 = chest.addOrReplaceChild("neck_1", CubeListBuilder.create()
				.texOffs(18, 108).addBox(-4F, -4F, -6F, 8F, 8F, 6F, new CubeDeformation(0F))
				.texOffs(204, 157).addBox(-4.5F, -5F, -6F, 9F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -6F, -14F, 0.1745F, 0F, 0F));
		PartDefinition neck_2 = neck_1.addOrReplaceChild("neck_2", CubeListBuilder.create()
				.texOffs(46, 108).addBox(-4F, -4F, -6F, 8F, 8F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2F, -6F, 0.1047F, 0F, 0F));
		PartDefinition head = neck_2.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(24, 42).addBox(-5F, -5F, -14F, 10F, 10F, 14F, new CubeDeformation(0F))
				.texOffs(114, 125).addBox(-3F, -1F, -20F, 6F, 5F, 6F, new CubeDeformation(0F))
				.texOffs(240, 187).addBox(5F, -4F, -12F, 1F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(246, 187).addBox(5F, 1F, -10F, 1F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(0, 191).addBox(5F, -4F, -6F, 1F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(6, 191).addBox(5F, 1F, -3F, 1F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(12, 191).addBox(-6F, -5F, -8F, 1F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(18, 191).addBox(-6F, 1F, -5F, 1F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(228, 191).addBox(1F, -6F, -6F, 2F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 1F, -6F, 0F, 0F, 0F));
		PartDefinition jaw_upper = head.addOrReplaceChild("jaw_upper", CubeListBuilder.create()
				.texOffs(138, 125).addBox(-4F, -1F, -8F, 8F, 3F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -4F, -14F, -0.2094F, 0F, 0F));
		PartDefinition jaw_left = head.addOrReplaceChild("jaw_left", CubeListBuilder.create()
				.texOffs(74, 108).addBox(-4F, -3F, -8F, 4F, 6F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(5F, 2F, -14F, 0F, -0.2443F, 0F));
		PartDefinition jaw_right = head.addOrReplaceChild("jaw_right", CubeListBuilder.create()
				.texOffs(98, 108).addBox(0F, -3F, -8F, 4F, 6F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-5F, 2F, -14F, 0F, 0.2443F, 0F));
		PartDefinition injector_1 = head.addOrReplaceChild("injector_1", CubeListBuilder.create()
				.texOffs(236, 191).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 1.5F, -15F, -0.245F, -3.1416F, 0F));
		PartDefinition injector_2 = head.addOrReplaceChild("injector_2", CubeListBuilder.create()
				.texOffs(242, 191).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2F, -17F, 0.4516F, -2.8966F, 0F));
		PartDefinition injector_3 = head.addOrReplaceChild("injector_3", CubeListBuilder.create()
				.texOffs(150, 195).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-0.4F, 1.2F, -18.6F, 1.0857F, 2.8198F, 0F));
		PartDefinition injector_4 = head.addOrReplaceChild("injector_4", CubeListBuilder.create()
				.texOffs(154, 195).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-0.2F, 0F, -19.2F, 0.2898F, 0.4636F, 0F));
		PartDefinition right_cradle_arm = chest.addOrReplaceChild("right_cradle_arm", CubeListBuilder.create()
				.texOffs(170, 125).addBox(-1.5F, 0F, -1.5F, 3F, 8F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-5F, 9F, -2F, 0.8378F, 0F, 0.1047F));
		PartDefinition right_cradle_hand = right_cradle_arm.addOrReplaceChild("right_cradle_hand", CubeListBuilder.create()
				.texOffs(30, 181).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 8F, 0F, 0.5934F, 0F, 0F));
		PartDefinition right_finger_1_1 = right_cradle_hand.addOrReplaceChild("right_finger_1_1", CubeListBuilder.create()
				.texOffs(248, 191).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0.9F, 2.8F, 0F, -0.9963F, 0.2637F, 0F));
		PartDefinition right_finger_1_2 = right_cradle_hand.addOrReplaceChild("right_finger_1_2", CubeListBuilder.create()
				.texOffs(0, 195).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.17F, 4.4F, 1F, -0.7086F, 0F, 0F));
		PartDefinition right_finger_1_3 = right_cradle_hand.addOrReplaceChild("right_finger_1_3", CubeListBuilder.create()
				.texOffs(6, 195).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.17F, 5.6F, 2.4F, -0.2417F, -0.1672F, 0F));
		PartDefinition right_finger_2_1 = right_cradle_hand.addOrReplaceChild("right_finger_2_1", CubeListBuilder.create()
				.texOffs(12, 195).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2.8F, 0F, -1.0122F, 0F, 0F));
		PartDefinition right_finger_2_2 = right_cradle_hand.addOrReplaceChild("right_finger_2_2", CubeListBuilder.create()
				.texOffs(18, 195).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 4.4F, 1F, -0.7086F, 0F, 0F));
		PartDefinition right_finger_2_3 = right_cradle_hand.addOrReplaceChild("right_finger_2_3", CubeListBuilder.create()
				.texOffs(24, 195).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 5.6F, 2.4F, -0.245F, 0F, 0F));
		PartDefinition right_finger_3_1 = right_cradle_hand.addOrReplaceChild("right_finger_3_1", CubeListBuilder.create()
				.texOffs(30, 195).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-0.9F, 2.8F, 0F, -0.9963F, -0.2637F, 0F));
		PartDefinition right_finger_3_2 = right_cradle_hand.addOrReplaceChild("right_finger_3_2", CubeListBuilder.create()
				.texOffs(36, 195).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.17F, 4.4F, 1F, -0.7086F, 0F, 0F));
		PartDefinition right_finger_3_3 = right_cradle_hand.addOrReplaceChild("right_finger_3_3", CubeListBuilder.create()
				.texOffs(42, 195).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.17F, 5.6F, 2.4F, -0.2417F, 0.1672F, 0F));
		PartDefinition left_cradle_arm = chest.addOrReplaceChild("left_cradle_arm", CubeListBuilder.create()
				.texOffs(182, 125).addBox(-1.5F, 0F, -1.5F, 3F, 8F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(5F, 9F, -2F, 0.8378F, 0F, -0.1047F));
		PartDefinition left_cradle_hand = left_cradle_arm.addOrReplaceChild("left_cradle_hand", CubeListBuilder.create()
				.texOffs(42, 181).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 8F, 0F, 0.5934F, 0F, 0F));
		PartDefinition left_finger_1_1 = left_cradle_hand.addOrReplaceChild("left_finger_1_1", CubeListBuilder.create()
				.texOffs(48, 195).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0.9F, 2.8F, 0F, -0.9963F, 0.2637F, 0F));
		PartDefinition left_finger_1_2 = left_cradle_hand.addOrReplaceChild("left_finger_1_2", CubeListBuilder.create()
				.texOffs(54, 195).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.17F, 4.4F, 1F, -0.7086F, 0F, 0F));
		PartDefinition left_finger_1_3 = left_cradle_hand.addOrReplaceChild("left_finger_1_3", CubeListBuilder.create()
				.texOffs(60, 195).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.17F, 5.6F, 2.4F, -0.2417F, -0.1672F, 0F));
		PartDefinition left_finger_2_1 = left_cradle_hand.addOrReplaceChild("left_finger_2_1", CubeListBuilder.create()
				.texOffs(66, 195).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2.8F, 0F, -1.0122F, 0F, 0F));
		PartDefinition left_finger_2_2 = left_cradle_hand.addOrReplaceChild("left_finger_2_2", CubeListBuilder.create()
				.texOffs(72, 195).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 4.4F, 1F, -0.7086F, 0F, 0F));
		PartDefinition left_finger_2_3 = left_cradle_hand.addOrReplaceChild("left_finger_2_3", CubeListBuilder.create()
				.texOffs(78, 195).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 5.6F, 2.4F, -0.245F, 0F, 0F));
		PartDefinition left_finger_3_1 = left_cradle_hand.addOrReplaceChild("left_finger_3_1", CubeListBuilder.create()
				.texOffs(84, 195).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-0.9F, 2.8F, 0F, -0.9963F, -0.2637F, 0F));
		PartDefinition left_finger_3_2 = left_cradle_hand.addOrReplaceChild("left_finger_3_2", CubeListBuilder.create()
				.texOffs(90, 195).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.17F, 4.4F, 1F, -0.7086F, 0F, 0F));
		PartDefinition left_finger_3_3 = left_cradle_hand.addOrReplaceChild("left_finger_3_3", CubeListBuilder.create()
				.texOffs(96, 195).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.17F, 5.6F, 2.4F, -0.2417F, 0.1672F, 0F));
		PartDefinition mantle_right_1 = chest.addOrReplaceChild("mantle_right_1", CubeListBuilder.create()
				.texOffs(120, 89).addBox(-1F, 0F, -3.5F, 2F, 10F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-11F, -10F, -10F, 0F, 0F, -0.1745F));
		PartDefinition mantle_right_1_lower = mantle_right_1.addOrReplaceChild("mantle_right_1_lower", CubeListBuilder.create()
				.texOffs(138, 89).addBox(-1F, 0F, -3.5F, 2F, 10F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, -0.0698F));
		PartDefinition mantle_right_2 = chest.addOrReplaceChild("mantle_right_2", CubeListBuilder.create()
				.texOffs(156, 89).addBox(-1F, 0F, -3.5F, 2F, 10F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-11F, -10F, -3F, 0F, 0F, -0.1745F));
		PartDefinition mantle_right_2_lower = mantle_right_2.addOrReplaceChild("mantle_right_2_lower", CubeListBuilder.create()
				.texOffs(84, 89).addBox(-1F, 0F, -3.5F, 2F, 11F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, -0.0698F));
		PartDefinition mantle_right_3 = chest.addOrReplaceChild("mantle_right_3", CubeListBuilder.create()
				.texOffs(174, 89).addBox(-1F, 0F, -3.5F, 2F, 10F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-11F, -10F, 4F, 0F, 0F, -0.1745F));
		PartDefinition mantle_right_3_lower = mantle_right_3.addOrReplaceChild("mantle_right_3_lower", CubeListBuilder.create()
				.texOffs(48, 89).addBox(-1F, 0F, -3.5F, 2F, 12F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, -0.0698F));
		PartDefinition mantle_left_1 = chest.addOrReplaceChild("mantle_left_1", CubeListBuilder.create()
				.texOffs(192, 89).addBox(-1F, 0F, -3.5F, 2F, 10F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(11F, -10F, -10F, 0F, 0F, 0.1745F));
		PartDefinition mantle_left_1_lower = mantle_left_1.addOrReplaceChild("mantle_left_1_lower", CubeListBuilder.create()
				.texOffs(210, 89).addBox(-1F, 0F, -3.5F, 2F, 10F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0.0698F));
		PartDefinition mantle_left_2 = chest.addOrReplaceChild("mantle_left_2", CubeListBuilder.create()
				.texOffs(228, 89).addBox(-1F, 0F, -3.5F, 2F, 10F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(11F, -10F, -3F, 0F, 0F, 0.1745F));
		PartDefinition mantle_left_2_lower = mantle_left_2.addOrReplaceChild("mantle_left_2_lower", CubeListBuilder.create()
				.texOffs(102, 89).addBox(-1F, 0F, -3.5F, 2F, 11F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0.0698F));
		PartDefinition mantle_left_3 = chest.addOrReplaceChild("mantle_left_3", CubeListBuilder.create()
				.texOffs(0, 108).addBox(-1F, 0F, -3.5F, 2F, 10F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(11F, -10F, 4F, 0F, 0F, 0.1745F));
		PartDefinition mantle_left_3_lower = mantle_left_3.addOrReplaceChild("mantle_left_3_lower", CubeListBuilder.create()
				.texOffs(66, 89).addBox(-1F, 0F, -3.5F, 2F, 12F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0.0698F));
		PartDefinition spines_right = chest.addOrReplaceChild("spines_right", CubeListBuilder.create()
				.texOffs(154, 108).addBox(-1F, -1F, 0F, 2F, 2F, 11F, new CubeDeformation(0F))
				.texOffs(194, 125).addBox(-2.6F, -2F, 0F, 2F, 2F, 9F, new CubeDeformation(0F))
				.texOffs(170, 148).addBox(0.4F, -2.2F, 0F, 2F, 2F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-6F, -13F, -8F, 0.8378F, 0F, -0.2443F));
		PartDefinition spines_left = chest.addOrReplaceChild("spines_left", CubeListBuilder.create()
				.texOffs(180, 108).addBox(-1F, -1F, 0F, 2F, 2F, 11F, new CubeDeformation(0F))
				.texOffs(216, 125).addBox(0.6F, -2F, 0F, 2F, 2F, 9F, new CubeDeformation(0F))
				.texOffs(188, 148).addBox(-2.4F, -2.2F, 0F, 2F, 2F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(6F, -13F, -8F, 0.7679F, 0F, 0.2443F));
		PartDefinition brood_1 = chest.addOrReplaceChild("brood_1", CubeListBuilder.create()
				.texOffs(206, 148).addBox(-1.5F, -3F, -3F, 3F, 3F, 6F, new CubeDeformation(0F))
				.texOffs(24, 191).addBox(-1F, -2F, -5F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(4F, -10F, 2F, 0F, -0.3491F, 0F));
		PartDefinition brood_2 = chest.addOrReplaceChild("brood_2", CubeListBuilder.create()
				.texOffs(224, 148).addBox(-1.5F, -3F, -3F, 3F, 3F, 6F, new CubeDeformation(0F))
				.texOffs(32, 191).addBox(-1F, -2F, -5F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-4F, -10F, -4F, 0F, 0.5236F, 0F));
		PartDefinition vestigial_arm_right_1 = chest.addOrReplaceChild("vestigial_arm_right_1", CubeListBuilder.create()
				.texOffs(154, 137).addBox(-1F, -1F, 0F, 2F, 2F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-10.5F, 3F, -13F, -0.8548F, -2.8501F, 0F));
		PartDefinition vestigial_arm_right_2 = chest.addOrReplaceChild("vestigial_arm_right_2", CubeListBuilder.create()
				.texOffs(0, 157).addBox(-1F, -1F, 0F, 2F, 2F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-12F, 9F, -18F, -1.0857F, 2.8198F, 0F));
		PartDefinition vestigial_hand_right_1 = chest.addOrReplaceChild("vestigial_hand_right_1", CubeListBuilder.create()
				.texOffs(40, 191).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-11F, 15F, -21F, -1.0014F, -2.5703F, 0F));
		PartDefinition vestigial_hand_right_2 = chest.addOrReplaceChild("vestigial_hand_right_2", CubeListBuilder.create()
				.texOffs(48, 191).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-11F, 15F, -21F, -1.1384F, -3.1416F, 0F));
		PartDefinition vestigial_hand_right_3 = chest.addOrReplaceChild("vestigial_hand_right_3", CubeListBuilder.create()
				.texOffs(56, 191).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-11F, 15F, -21F, -1.0014F, 2.5703F, 0F));
		PartDefinition vestigial_arm_left_1 = chest.addOrReplaceChild("vestigial_arm_left_1", CubeListBuilder.create()
				.texOffs(18, 157).addBox(-1F, -1F, 0F, 2F, 2F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(10.5F, 3F, -13F, -0.7639F, 2.8501F, 0F));
		PartDefinition vestigial_arm_left_2 = chest.addOrReplaceChild("vestigial_arm_left_2", CubeListBuilder.create()
				.texOffs(36, 157).addBox(-1F, -1F, 0F, 2F, 2F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(12F, 8F, -18F, -0.9471F, -2.9078F, 0F));
		PartDefinition vestigial_hand_left_1 = chest.addOrReplaceChild("vestigial_hand_left_1", CubeListBuilder.create()
				.texOffs(64, 191).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(11F, 14F, -22.2F, -1.0014F, 2.5703F, 0F));
		PartDefinition vestigial_hand_left_2 = chest.addOrReplaceChild("vestigial_hand_left_2", CubeListBuilder.create()
				.texOffs(72, 191).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(11F, 14F, -22.2F, -1.1384F, -3.1416F, 0F));
		PartDefinition vestigial_hand_left_3 = chest.addOrReplaceChild("vestigial_hand_left_3", CubeListBuilder.create()
				.texOffs(80, 191).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(11F, 14F, -22.2F, -1.0014F, -2.5703F, 0F));
		PartDefinition throne_vessel_1_1 = chest.addOrReplaceChild("throne_vessel_1_1", CubeListBuilder.create()
				.texOffs(0, 137).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(4F, -11F, 3F, 0.8934F, 0.5937F, 0F));
		PartDefinition throne_vessel_1_2 = chest.addOrReplaceChild("throne_vessel_1_2", CubeListBuilder.create()
				.texOffs(174, 137).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(6.7F, -17F, 7F, 0.6947F, 0.9332F, 0F));
		PartDefinition throne_vessel_1_3 = chest.addOrReplaceChild("throne_vessel_1_3", CubeListBuilder.create()
				.texOffs(234, 157).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(10.75F, -21.2F, 10F, 0.3738F, 0.5124F, 0F));
		PartDefinition throne_vessel_2_1 = chest.addOrReplaceChild("throne_vessel_2_1", CubeListBuilder.create()
				.texOffs(58, 125).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -11F, 3F, 1.1071F, 0F, 0F));
		PartDefinition throne_vessel_2_2 = chest.addOrReplaceChild("throne_vessel_2_2", CubeListBuilder.create()
				.texOffs(54, 157).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -19F, 7F, 1.079F, 0F, 0F));
		PartDefinition throne_vessel_2_3 = chest.addOrReplaceChild("throne_vessel_2_3", CubeListBuilder.create()
				.texOffs(0, 166).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -24.6F, 10F, 0.5404F, 0F, 0F));
		PartDefinition throne_vessel_3_1 = chest.addOrReplaceChild("throne_vessel_3_1", CubeListBuilder.create()
				.texOffs(22, 137).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-4F, -11F, 3F, 0.8934F, -0.5937F, 0F));
		PartDefinition throne_vessel_3_2 = chest.addOrReplaceChild("throne_vessel_3_2", CubeListBuilder.create()
				.texOffs(194, 137).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-6.7F, -17F, 7F, 0.6947F, -0.9332F, 0F));
		PartDefinition throne_vessel_3_3 = chest.addOrReplaceChild("throne_vessel_3_3", CubeListBuilder.create()
				.texOffs(16, 166).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-10.75F, -21.2F, 10F, 0.3738F, -0.5124F, 0F));

		return LayerDefinition.create(meshdefinition, 256, 256);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(T e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		int phase = e.phase();
		// 페이즈별로 보이는 부위: 2페이즈부터 등의 새끼가 내려감, 3페이즈부터 아래 망토가 찢겨 떨어짐
		boolean brood = phase < 2;
		brood_1.visible = brood; brood_2.visible = brood; brood_3.visible = brood; brood_4.visible = brood;
		boolean lower = phase < 3;
		for (ModelPart m : new ModelPart[]{mantle_right_1_lower, mantle_right_2_lower, mantle_right_3_lower, mantle_left_1_lower, mantle_left_2_lower, mantle_left_3_lower}) m.visible = lower;

		if (e.deathState().isStarted()) {                     // 사망이 모든 것보다 우선 (마지막 자세 유지)
			this.animate(e.deathState(), ColonyMotherAnimations.DEATH, ageInTicks);
			return;
		}
		boolean busy = e.attackAState().isStarted() || e.attackALeftState().isStarted() || e.attackBState().isStarted()
				|| e.attackCState().isStarted() || e.attackDState().isStarted() || e.healInjectState().isStarted()
				|| e.ovipositState().isStarted() || e.protectState().isStarted() || e.climbState().isStarted()
				|| e.noticeRoarState().isStarted() || e.rageRoarState().isStarted();
		if (phase >= 4) {
			this.animate(e.nestState(), ColonyMotherAnimations.NEST, ageInTicks);   // 둥지 자세 유지, 이동 없음
		} else if (!busy) {
			switch (e.gait()) {                                // 이동 거리(limbSwing) 기준
				case 1 -> this.animateWalk(ColonyMotherAnimations.TROT, limbSwing, limbSwingAmount, 1.5F, 2.0F);
				case 2 -> this.animateWalk(ColonyMotherAnimations.LIMP, limbSwing, limbSwingAmount, 1.5F, 2.0F);
				default -> this.animateWalk(ColonyMotherAnimations.WALK, limbSwing, limbSwingAmount, 1.5F, 2.0F);
			}
		}
		if (phase < 4) this.animate(e.idleState(), ColonyMotherAnimations.IDLE, ageInTicks);
		this.animate(e.nuzzleState(), ColonyMotherAnimations.NUZZLE, ageInTicks);
		this.animate(e.noticeRoarState(), ColonyMotherAnimations.NOTICE_ROAR, ageInTicks);
		this.animate(e.rageRoarState(), ColonyMotherAnimations.RAGE_ROAR, ageInTicks);
		this.animate(e.attackAState(), ColonyMotherAnimations.ATTACK_A, ageInTicks);
		this.animate(e.attackALeftState(), ColonyMotherAnimations.ATTACK_A_LEFT, ageInTicks);
		this.animate(e.attackBState(), ColonyMotherAnimations.ATTACK_B, ageInTicks);
		this.animate(e.attackCState(), ColonyMotherAnimations.ATTACK_C, ageInTicks);
		this.animate(e.attackDState(), ColonyMotherAnimations.ATTACK_D, ageInTicks);
		this.animate(e.healInjectState(), ColonyMotherAnimations.HEAL_INJECT, ageInTicks);
		this.animate(e.ovipositState(), ColonyMotherAnimations.OVIPOSIT, ageInTicks);
		this.animate(e.protectState(), ColonyMotherAnimations.PROTECT, ageInTicks);
		this.animate(e.climbState(), ColonyMotherAnimations.CLIMB, ageInTicks);
		this.animate(e.hurtState(), ColonyMotherAnimations.HURT, ageInTicks);
		// 머리가 대상을 봄 — 목 두 마디와 머리에 나눠서
		float yaw = netHeadYaw * ((float) Math.PI / 180F), pitch = headPitch * ((float) Math.PI / 180F);
		neck_1.yRot += yaw * 0.3F; neck_2.yRot += yaw * 0.3F; head.yRot += yaw * 0.4F;
		head.xRot += pitch * 0.6F;
	}
}
