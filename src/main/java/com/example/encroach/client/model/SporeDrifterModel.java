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
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import com.example.encroach.client.animation.SporeDrifterAnimations;

/**
 * spore_drifter — 자동 생성 모델 (Blockbench 좌표 → NeoForge 1.21.1).
 * 같은 폴더의 spore_drifter.bbmodel 과 내용이 같다. 텍스처: textures/spore_drifter.png (512x512).
 * 뼈 이름·회전 중심은 README.md 의 표를 따른다. 애니메이션은 setupAnim 에서 이 뼈들을 움직여 구현한다.
 * modid(LAYER_LOCATION 네임스페이스)와 패키지는 실제 모드에 맞게 바꿀 것.
 */
public class SporeDrifterModel<T extends Entity & SporeDrifterModel.Animated> extends HierarchicalModel<T> {
	/** 엔티티가 구현할 것. 상태는 서버가 동작을 시작하는 그 틱에 엔티티 이벤트로 클라이언트에서 start(tickCount). */
	public interface Animated {
		AnimationState driftState();
		AnimationState descendState();
		AnimationState spore_rainState();
		AnimationState stingState();
		AnimationState liftState();
		AnimationState drop_cargoState();
		AnimationState jetState();
		AnimationState hurtState();
		AnimationState burningState();
		AnimationState deathState();
		/** 매달린 알구더기 덩어리 수 0~3 (촉수 3 · 4 · 7 순서로 보임) */
		int cargoShown();
	}

	public static final ModelLayerLocation LAYER_LOCATION =
			new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "spore_drifter"), "main");
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart sac_top;
	private final ModelPart eye;
	private final ModelPart mouth;
	private final ModelPart vent_1;
	private final ModelPart vent_2;
	private final ModelPart vent_3;
	private final ModelPart vent_4;
	private final ModelPart vent_5;
	private final ModelPart vent_6;
	private final ModelPart fin_f_1;
	private final ModelPart fin_f_2;
	private final ModelPart fin_b_1;
	private final ModelPart fin_b_2;
	private final ModelPart fin_l_1;
	private final ModelPart fin_l_2;
	private final ModelPart fin_r_1;
	private final ModelPart fin_r_2;
	private final ModelPart tentacle_1_1;
	private final ModelPart tentacle_1_2;
	private final ModelPart tentacle_1_3;
	private final ModelPart tentacle_1_4;
	private final ModelPart tentacle_1_5;
	private final ModelPart tentacle_2_1;
	private final ModelPart tentacle_2_2;
	private final ModelPart tentacle_2_3;
	private final ModelPart tentacle_2_4;
	private final ModelPart tentacle_3_1;
	private final ModelPart tentacle_3_2;
	private final ModelPart tentacle_3_3;
	private final ModelPart tentacle_3_4;
	private final ModelPart tentacle_3_5;
	private final ModelPart tentacle_4_1;
	private final ModelPart tentacle_4_2;
	private final ModelPart tentacle_4_3;
	private final ModelPart tentacle_4_4;
	private final ModelPart tentacle_4_5;
	private final ModelPart tentacle_5_1;
	private final ModelPart tentacle_5_2;
	private final ModelPart tentacle_5_3;
	private final ModelPart tentacle_5_4;
	private final ModelPart tentacle_5_5;
	private final ModelPart tentacle_6_1;
	private final ModelPart tentacle_6_2;
	private final ModelPart tentacle_6_3;
	private final ModelPart tentacle_6_4;
	private final ModelPart tentacle_7_1;
	private final ModelPart tentacle_7_2;
	private final ModelPart tentacle_7_3;
	private final ModelPart tentacle_7_4;
	private final ModelPart tentacle_7_5;
	private final ModelPart tentacle_8_1;
	private final ModelPart tentacle_8_2;
	private final ModelPart tentacle_8_3;
	private final ModelPart tentacle_8_4;
	private final ModelPart tentacle_8_5;

	private final ModelPart[] cargo = new ModelPart[3];

	public SporeDrifterModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.sac_top = this.body.getChild("sac_top");
		this.eye = this.body.getChild("eye");
		this.mouth = this.body.getChild("mouth");
		this.vent_1 = this.body.getChild("vent_1");
		this.vent_2 = this.body.getChild("vent_2");
		this.vent_3 = this.body.getChild("vent_3");
		this.vent_4 = this.body.getChild("vent_4");
		this.vent_5 = this.body.getChild("vent_5");
		this.vent_6 = this.body.getChild("vent_6");
		this.fin_f_1 = this.body.getChild("fin_f_1");
		this.fin_f_2 = this.fin_f_1.getChild("fin_f_2");
		this.fin_b_1 = this.body.getChild("fin_b_1");
		this.fin_b_2 = this.fin_b_1.getChild("fin_b_2");
		this.fin_l_1 = this.body.getChild("fin_l_1");
		this.fin_l_2 = this.fin_l_1.getChild("fin_l_2");
		this.fin_r_1 = this.body.getChild("fin_r_1");
		this.fin_r_2 = this.fin_r_1.getChild("fin_r_2");
		this.tentacle_1_1 = this.body.getChild("tentacle_1_1");
		this.tentacle_1_2 = this.tentacle_1_1.getChild("tentacle_1_2");
		this.tentacle_1_3 = this.tentacle_1_2.getChild("tentacle_1_3");
		this.tentacle_1_4 = this.tentacle_1_3.getChild("tentacle_1_4");
		this.tentacle_1_5 = this.tentacle_1_4.getChild("tentacle_1_5");
		this.tentacle_2_1 = this.body.getChild("tentacle_2_1");
		this.tentacle_2_2 = this.tentacle_2_1.getChild("tentacle_2_2");
		this.tentacle_2_3 = this.tentacle_2_2.getChild("tentacle_2_3");
		this.tentacle_2_4 = this.tentacle_2_3.getChild("tentacle_2_4");
		this.tentacle_3_1 = this.body.getChild("tentacle_3_1");
		this.tentacle_3_2 = this.tentacle_3_1.getChild("tentacle_3_2");
		this.tentacle_3_3 = this.tentacle_3_2.getChild("tentacle_3_3");
		this.cargo[0] = this.tentacle_3_3.getChild("cargo_3");
		this.tentacle_3_4 = this.tentacle_3_3.getChild("tentacle_3_4");
		this.tentacle_3_5 = this.tentacle_3_4.getChild("tentacle_3_5");
		this.tentacle_4_1 = this.body.getChild("tentacle_4_1");
		this.tentacle_4_2 = this.tentacle_4_1.getChild("tentacle_4_2");
		this.tentacle_4_3 = this.tentacle_4_2.getChild("tentacle_4_3");
		this.cargo[1] = this.tentacle_4_3.getChild("cargo_4");
		this.tentacle_4_4 = this.tentacle_4_3.getChild("tentacle_4_4");
		this.tentacle_4_5 = this.tentacle_4_4.getChild("tentacle_4_5");
		this.tentacle_5_1 = this.body.getChild("tentacle_5_1");
		this.tentacle_5_2 = this.tentacle_5_1.getChild("tentacle_5_2");
		this.tentacle_5_3 = this.tentacle_5_2.getChild("tentacle_5_3");
		this.tentacle_5_4 = this.tentacle_5_3.getChild("tentacle_5_4");
		this.tentacle_5_5 = this.tentacle_5_4.getChild("tentacle_5_5");
		this.tentacle_6_1 = this.body.getChild("tentacle_6_1");
		this.tentacle_6_2 = this.tentacle_6_1.getChild("tentacle_6_2");
		this.tentacle_6_3 = this.tentacle_6_2.getChild("tentacle_6_3");
		this.tentacle_6_4 = this.tentacle_6_3.getChild("tentacle_6_4");
		this.tentacle_7_1 = this.body.getChild("tentacle_7_1");
		this.tentacle_7_2 = this.tentacle_7_1.getChild("tentacle_7_2");
		this.tentacle_7_3 = this.tentacle_7_2.getChild("tentacle_7_3");
		this.cargo[2] = this.tentacle_7_3.getChild("cargo_7");
		this.tentacle_7_4 = this.tentacle_7_3.getChild("tentacle_7_4");
		this.tentacle_7_5 = this.tentacle_7_4.getChild("tentacle_7_5");
		this.tentacle_8_1 = this.body.getChild("tentacle_8_1");
		this.tentacle_8_2 = this.tentacle_8_1.getChild("tentacle_8_2");
		this.tentacle_8_3 = this.tentacle_8_2.getChild("tentacle_8_3");
		this.tentacle_8_4 = this.tentacle_8_3.getChild("tentacle_8_4");
		this.tentacle_8_5 = this.tentacle_8_4.getChild("tentacle_8_5");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 66).addBox(-5F, 12F, -4F, 10F, 3F, 8F, new CubeDeformation(0F))
				.texOffs(412, 38).addBox(-4F, 12F, -5F, 8F, 3F, 10F, new CubeDeformation(0F))
				.texOffs(304, 38).addBox(-9F, 8F, -7F, 18F, 4F, 14F, new CubeDeformation(0F))
				.texOffs(168, 38).addBox(-7F, 8F, -9F, 14F, 4F, 18F, new CubeDeformation(0F))
				.texOffs(416, 0).addBox(-13F, 2F, -11F, 26F, 6F, 22F, new CubeDeformation(0F))
				.texOffs(224, 0).addBox(-11F, 2F, -13F, 22F, 6F, 26F, new CubeDeformation(0F))
				.texOffs(112, 0).addBox(-15F, -6F, -13F, 30F, 8F, 26F, new CubeDeformation(0F))
				.texOffs(0, 0).addBox(-13F, -6F, -15F, 26F, 8F, 30F, new CubeDeformation(0F))
				.texOffs(0, 38).addBox(-13F, -12F, -11F, 26F, 6F, 22F, new CubeDeformation(0F))
				.texOffs(320, 0).addBox(-11F, -12F, -13F, 22F, 6F, 26F, new CubeDeformation(0F))
				.texOffs(232, 38).addBox(-10F, -15F, -8F, 20F, 3F, 16F, new CubeDeformation(0F))
				.texOffs(96, 38).addBox(-8F, -15F, -10F, 16F, 3F, 20F, new CubeDeformation(0F))
				.texOffs(448, 38).addBox(-6F, -17F, -5F, 12F, 2F, 10F, new CubeDeformation(0F))
				.texOffs(368, 38).addBox(-5F, -17F, -6F, 10F, 2F, 12F, new CubeDeformation(0F))
				.texOffs(92, 89).addBox(1F, 8F, -15.6F, 2F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(98, 89).addBox(1F, 7F, -15.6F, 2F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(104, 89).addBox(1F, 6F, -15.6F, 2F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(110, 89).addBox(1F, 5F, -15.6F, 2F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(116, 89).addBox(1F, 4F, -15.6F, 2F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(122, 89).addBox(0.5F, 3F, -15.6F, 3F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(130, 89).addBox(0.5F, 2F, -15.6F, 3F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(138, 89).addBox(0.5F, 1F, -15.6F, 3F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(146, 89).addBox(0.5F, 0F, -15.6F, 3F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(154, 89).addBox(0.5F, -1F, -15.6F, 3F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(162, 89).addBox(0.5F, -2F, -15.6F, 3F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(170, 89).addBox(0.5F, -3F, -15.6F, 3F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(178, 89).addBox(0.5F, -4F, -15.6F, 3F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(186, 89).addBox(0.5F, -5F, -15.6F, 3F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(194, 89).addBox(1F, -6F, -15.6F, 2F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(200, 89).addBox(1F, -7F, -15.6F, 2F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(206, 89).addBox(1F, -8F, -15.6F, 2F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(212, 89).addBox(1F, -9F, -15.6F, 2F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(218, 89).addBox(3.5F, 8F, -16F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(222, 89).addBox(-0.5F, 7F, -16F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(226, 89).addBox(3.5F, 5F, -16F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(230, 89).addBox(-0.5F, 4F, -16F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(234, 89).addBox(3.5F, 2F, -16F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(238, 89).addBox(-0.5F, 1F, -16F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(242, 89).addBox(3.5F, -1F, -16F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(246, 89).addBox(-0.5F, -2F, -16F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(250, 89).addBox(3.5F, -4F, -16F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(254, 89).addBox(-0.5F, -5F, -16F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(258, 89).addBox(3.5F, -7F, -16F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(262, 89).addBox(-0.5F, -8F, -16F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(420, 84).addBox(-16.6F, 5F, -2F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(426, 84).addBox(-16.6F, 4F, -2F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(432, 84).addBox(-16.6F, 3F, -2F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(438, 84).addBox(-16.6F, 2F, -2F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(444, 84).addBox(-16.6F, 1F, -2F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(160, 84).addBox(-16.6F, 0F, -2.5F, 1F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(168, 84).addBox(-16.6F, -1F, -2.5F, 1F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(176, 84).addBox(-16.6F, -2F, -2.5F, 1F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(184, 84).addBox(-16.6F, -3F, -2.5F, 1F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(192, 84).addBox(-16.6F, -4F, -2.5F, 1F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(450, 84).addBox(-16.6F, -5F, -2F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(456, 84).addBox(-16.6F, -6F, -2F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(462, 84).addBox(-16.6F, -7F, -2F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(468, 84).addBox(-16.6F, -8F, -2F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(266, 89).addBox(-17F, 5F, -3.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(270, 89).addBox(-17F, 4F, 0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(274, 89).addBox(-17F, 2F, -3.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(278, 89).addBox(-17F, 1F, 0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(282, 89).addBox(-17F, -1F, -3.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(286, 89).addBox(-17F, -2F, 0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(290, 89).addBox(-17F, -4F, -3.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(294, 89).addBox(-17F, -5F, 0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(298, 89).addBox(-17F, -7F, -3.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(302, 89).addBox(-17F, -8F, 0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(306, 89).addBox(-2F, 7F, 14.6F, 2F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(312, 89).addBox(-2F, 6F, 14.6F, 2F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(318, 89).addBox(-2F, 5F, 14.6F, 2F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(324, 89).addBox(-2F, 4F, 14.6F, 2F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(330, 89).addBox(-2F, 3F, 14.6F, 2F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(336, 89).addBox(-2.5F, 2F, 14.6F, 3F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(344, 89).addBox(-2.5F, 1F, 14.6F, 3F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(352, 89).addBox(-2.5F, 0F, 14.6F, 3F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(360, 89).addBox(-2.5F, -1F, 14.6F, 3F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(368, 89).addBox(-2.5F, -2F, 14.6F, 3F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(376, 89).addBox(-2.5F, -3F, 14.6F, 3F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(384, 89).addBox(-2.5F, -4F, 14.6F, 3F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(392, 89).addBox(-2F, -5F, 14.6F, 2F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(398, 89).addBox(-2F, -6F, 14.6F, 2F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(404, 89).addBox(-2F, -7F, 14.6F, 2F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(410, 89).addBox(-2F, -8F, 14.6F, 2F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(416, 89).addBox(0.5F, 7F, 15F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(420, 89).addBox(-3.5F, 6F, 15F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(424, 89).addBox(0.5F, 4F, 15F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(428, 89).addBox(-3.5F, 3F, 15F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(432, 89).addBox(0.5F, 1F, 15F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(436, 89).addBox(-3.5F, 0F, 15F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(440, 89).addBox(0.5F, -2F, 15F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(444, 89).addBox(-3.5F, -3F, 15F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(448, 89).addBox(0.5F, -5F, 15F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(452, 89).addBox(-3.5F, -6F, 15F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(456, 89).addBox(0.5F, -8F, 15F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(460, 89).addBox(-3.5F, -9F, 15F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(68, 66).addBox(-9.5F, 11F, 0.5F, 3F, 5F, 3F, new CubeDeformation(0F))
				.texOffs(80, 66).addBox(-6.5F, 11F, 5.5F, 3F, 5F, 3F, new CubeDeformation(0F))
				.texOffs(92, 66).addBox(0.5F, 11F, 6.5F, 3F, 5F, 3F, new CubeDeformation(0F))
				.texOffs(104, 66).addBox(5.5F, 11F, 3.5F, 3F, 5F, 3F, new CubeDeformation(0F))
				.texOffs(116, 66).addBox(6.5F, 11F, -3.5F, 3F, 5F, 3F, new CubeDeformation(0F))
				.texOffs(128, 66).addBox(3.5F, 11F, -8.5F, 3F, 5F, 3F, new CubeDeformation(0F))
				.texOffs(140, 66).addBox(-3.5F, 11F, -9.5F, 3F, 5F, 3F, new CubeDeformation(0F))
				.texOffs(152, 66).addBox(-8.5F, 11F, -6.5F, 3F, 5F, 3F, new CubeDeformation(0F))
				.texOffs(200, 84).addBox(1F, -4F, -16.5F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(208, 84).addBox(-17.8F, 2F, 2F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(216, 84).addBox(-1F, 13.5F, 4F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(224, 84).addBox(-11F, 9F, -9F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(232, 84).addBox(9F, -11F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -20F, 0F, 0F, 0F, 0F));
		PartDefinition sac_top = body.addOrReplaceChild("sac_top", CubeListBuilder.create()
				.texOffs(430, 66).addBox(0F, -6F, -2F, 4F, 3F, 4F, new CubeDeformation(0F))
				.texOffs(240, 84).addBox(0.5F, -7F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(0, 84).addBox(-4F, -5F, -5F, 3F, 2F, 3F, new CubeDeformation(0F))
				.texOffs(474, 84).addBox(-3.5F, -6F, -4.5F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(164, 66).addBox(-4F, -6F, 2F, 5F, 3F, 5F, new CubeDeformation(0F))
				.texOffs(12, 84).addBox(-3.5F, -7F, 2.5F, 4F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(446, 66).addBox(-6F, -7F, 1F, 3F, 4F, 3F, new CubeDeformation(0F))
				.texOffs(482, 84).addBox(-5.5F, -8F, 1.5F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(28, 84).addBox(3F, -5F, 3F, 3F, 2F, 3F, new CubeDeformation(0F))
				.texOffs(490, 84).addBox(3.5F, -6F, 3.5F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(252, 84).addBox(-6F, -5F, -2F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(464, 89).addBox(-5.5F, -6F, -1.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(260, 84).addBox(1F, -5F, -6F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(468, 89).addBox(1.5F, -6F, -5.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(40, 84).addBox(-2F, -6F, 5F, 2F, 3F, 2F, new CubeDeformation(0F))
				.texOffs(472, 89).addBox(-1.5F, -7F, 5.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -14F, 0F, 0F, 0F, 0F));
		PartDefinition eye = body.addOrReplaceChild("eye", CubeListBuilder.create()
				.texOffs(268, 84).addBox(-1.8F, -1F, -1F, 1F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(184, 66).addBox(-1.4F, -2F, -2F, 1F, 4F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-15F, -2F, 0F, 0F, 0F, 0F));
		PartDefinition mouth = body.addOrReplaceChild("mouth", CubeListBuilder.create()
				.texOffs(36, 66).addBox(-4F, 0F, -4F, 8F, 1F, 8F, new CubeDeformation(0F))
				.texOffs(458, 66).addBox(-3F, 0.5F, -3F, 6F, 1F, 6F, new CubeDeformation(0F))
				.texOffs(498, 84).addBox(-3.7F, 0.5F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(476, 89).addBox(-2.3F, 1.2F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(502, 84).addBox(-3.2713F, 0.5F, 1.1F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(506, 84).addBox(-2.1F, 0.5F, 2.2713F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(480, 89).addBox(-1.4F, 1.2F, 1.0588F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(0, 89).addBox(-0.5F, 0.5F, 2.7F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(4, 89).addBox(1.1F, 0.5F, 2.2713F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(484, 89).addBox(0.4F, 1.2F, 1.0588F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(8, 89).addBox(2.2713F, 0.5F, 1.1F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(12, 89).addBox(2.7F, 0.5F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(488, 89).addBox(1.3F, 1.2F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(16, 89).addBox(2.2713F, 0.5F, -2.1F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(20, 89).addBox(1.1F, 0.5F, -3.2713F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(492, 89).addBox(0.4F, 1.2F, -2.0588F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(24, 89).addBox(-0.5F, 0.5F, -3.7F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(28, 89).addBox(-2.1F, 0.5F, -3.2713F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(496, 89).addBox(-1.4F, 1.2F, -2.0588F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(32, 89).addBox(-3.2713F, 0.5F, -2.1F, 1F, 2F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 15F, 0F, 0F, 0F, 0F));
		PartDefinition vent_1 = body.addOrReplaceChild("vent_1", CubeListBuilder.create()
				.texOffs(194, 66).addBox(-0.5F, -2F, -2F, 2F, 4F, 4F, new CubeDeformation(0F))
				.texOffs(274, 84).addBox(0.8F, -1F, -1F, 1F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(15F, -4F, -6F, 0F, 0F, 0F));
		PartDefinition vent_2 = body.addOrReplaceChild("vent_2", CubeListBuilder.create()
				.texOffs(206, 66).addBox(-0.5F, -2F, -2F, 2F, 4F, 4F, new CubeDeformation(0F))
				.texOffs(280, 84).addBox(0.8F, -1F, -1F, 1F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(15F, -1F, 7F, 0F, 0F, 0F));
		PartDefinition vent_3 = body.addOrReplaceChild("vent_3", CubeListBuilder.create()
				.texOffs(218, 66).addBox(-1.5F, -2F, -2F, 2F, 4F, 4F, new CubeDeformation(0F))
				.texOffs(286, 84).addBox(-1.8F, -1F, -1F, 1F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-14F, -8F, 8F, 0F, 0F, 0F));
		PartDefinition vent_4 = body.addOrReplaceChild("vent_4", CubeListBuilder.create()
				.texOffs(300, 77).addBox(-2F, -2F, -1.5F, 4F, 4F, 2F, new CubeDeformation(0F))
				.texOffs(36, 89).addBox(-1F, -1F, -1.8F, 2F, 2F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(6F, -8F, -14F, 0F, 0F, 0F));
		PartDefinition vent_5 = body.addOrReplaceChild("vent_5", CubeListBuilder.create()
				.texOffs(312, 77).addBox(-2F, -2F, -0.5F, 4F, 4F, 2F, new CubeDeformation(0F))
				.texOffs(42, 89).addBox(-1F, -1F, 0.8F, 2F, 2F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-7F, -3F, 14F, 0F, 0F, 0F));
		PartDefinition vent_6 = body.addOrReplaceChild("vent_6", CubeListBuilder.create()
				.texOffs(48, 84).addBox(-2F, -1F, -2F, 4F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(48, 89).addBox(-1F, -1.3F, -1F, 2F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-3F, -17F, -3F, 0F, 0F, 0F));
		PartDefinition fin_f_1 = body.addOrReplaceChild("fin_f_1", CubeListBuilder.create()
				.texOffs(230, 66).addBox(-4F, -0.5F, 0F, 8F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 8.4F, -12F, 2.6012F, 0F, 3.1416F));
		PartDefinition fin_f_2 = fin_f_1.addOrReplaceChild("fin_f_2", CubeListBuilder.create()
				.texOffs(64, 84).addBox(-4F, -0.5F, 0F, 8F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(500, 89).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.9971F, 0.1816F, 0F, 0F));
		PartDefinition fin_b_1 = body.addOrReplaceChild("fin_b_1", CubeListBuilder.create()
				.texOffs(260, 66).addBox(-4F, -0.5F, 0F, 8F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 8.4F, 12F, -0.5404F, 0F, 0F));
		PartDefinition fin_b_2 = fin_b_1.addOrReplaceChild("fin_b_2", CubeListBuilder.create()
				.texOffs(88, 84).addBox(-4F, -0.5F, 0F, 8F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(504, 89).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.9971F, 0.1816F, 0F, 0F));
		PartDefinition fin_l_1 = body.addOrReplaceChild("fin_l_1", CubeListBuilder.create()
				.texOffs(290, 66).addBox(-4F, -0.5F, 0F, 8F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(12F, 8.4F, 0F, -0.5404F, 1.5708F, 0F));
		PartDefinition fin_l_2 = fin_l_1.addOrReplaceChild("fin_l_2", CubeListBuilder.create()
				.texOffs(112, 84).addBox(-4F, -0.5F, 0F, 8F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(508, 89).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.9971F, 0.1816F, 0F, 0F));
		PartDefinition fin_r_1 = body.addOrReplaceChild("fin_r_1", CubeListBuilder.create()
				.texOffs(320, 66).addBox(-4F, -0.5F, 0F, 8F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-12F, 8.4F, 0F, -0.5404F, -1.5708F, 0F));
		PartDefinition fin_r_2 = fin_r_1.addOrReplaceChild("fin_r_2", CubeListBuilder.create()
				.texOffs(136, 84).addBox(-4F, -0.5F, 0F, 8F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(0, 92).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.9971F, 0.1816F, 0F, 0F));
		PartDefinition tentacle_1_1 = body.addOrReplaceChild("tentacle_1_1", CubeListBuilder.create()
				.texOffs(350, 66).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-8.3306F, 14F, 1.6887F, -1.3257F, -0.9861F, 0F));
		PartDefinition tentacle_1_2 = tentacle_1_1.addOrReplaceChild("tentacle_1_2", CubeListBuilder.create()
				.texOffs(482, 66).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(292, 84).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5664F, -0.0661F, 0.0539F, 0.2175F));
		PartDefinition tentacle_1_3 = tentacle_1_2.addOrReplaceChild("tentacle_1_3", CubeListBuilder.create()
				.texOffs(324, 77).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(300, 84).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.482F, -0.052F, 0.1018F, 0.6236F));
		PartDefinition tentacle_1_4 = tentacle_1_3.addOrReplaceChild("tentacle_1_4", CubeListBuilder.create()
				.texOffs(336, 77).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(4, 92).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.4212F, 0.0131F, 0.0464F, 0.5521F));
		PartDefinition tentacle_1_5 = tentacle_1_4.addOrReplaceChild("tentacle_1_5", CubeListBuilder.create()
				.texOffs(348, 77).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(8, 92).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.4211F, 0.0527F, -0.0442F, -0.5234F));
		PartDefinition tentacle_2_1 = body.addOrReplaceChild("tentacle_2_1", CubeListBuilder.create()
				.texOffs(366, 66).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-4.6965F, 14F, 7.0847F, -1.2462F, -0.7357F, 0F));
		PartDefinition tentacle_2_2 = tentacle_2_1.addOrReplaceChild("tentacle_2_2", CubeListBuilder.create()
				.texOffs(496, 66).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(360, 77).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.8535F, -0.0222F, 0.2815F, 1.0339F));
		PartDefinition tentacle_2_3 = tentacle_2_2.addOrReplaceChild("tentacle_2_3", CubeListBuilder.create()
				.texOffs(0, 77).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(308, 84).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.6465F, 0.0272F, 0.0342F, 0.2422F));
		PartDefinition tentacle_2_4 = tentacle_2_3.addOrReplaceChild("tentacle_2_4", CubeListBuilder.create()
				.texOffs(14, 77).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(316, 84).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(12, 92).addBox(-1.5F, -0.5F, 4F, 3F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(56, 89).addBox(-0.5F, -0.5F, 4.5F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.6631F, 0.0586F, -0.0747F, -0.4673F));
		PartDefinition tentacle_3_1 = body.addOrReplaceChild("tentacle_3_1", CubeListBuilder.create()
				.texOffs(28, 77).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.6887F, 14F, 8.3306F, -1.4079F, -0.1017F, 0F));
		PartDefinition tentacle_3_2 = tentacle_3_1.addOrReplaceChild("tentacle_3_2", CubeListBuilder.create()
				.texOffs(42, 77).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(324, 84).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.4725F, 0.0946F, 0.1397F, 1.027F));
		PartDefinition tentacle_3_3 = tentacle_3_2.addOrReplaceChild("tentacle_3_3", CubeListBuilder.create()
				.texOffs(372, 77).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(332, 84).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.4873F, 0.034F, -0.0887F, -0.5148F));
		tentacle_3_3.addOrReplaceChild("cargo_3", CubeListBuilder.create()
					.texOffs(56, 77).addBox(-2F, -1.5F, 1F, 4F, 3F, 4F, new CubeDeformation(0F))
					.texOffs(62, 89).addBox(-1.5F, -1F, 4.5F, 3F, 2F, 1F, new CubeDeformation(0F)), PartPose.ZERO);   // 매달린 알구더기 덩어리 (투하하면 숨김)
		PartDefinition tentacle_3_4 = tentacle_3_3.addOrReplaceChild("tentacle_3_4", CubeListBuilder.create()
				.texOffs(72, 77).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F, new CubeDeformation(0F))
				.texOffs(20, 92).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.4982F, 0.0985F, -0.0975F, -0.5361F));
		PartDefinition tentacle_3_5 = tentacle_3_4.addOrReplaceChild("tentacle_3_5", CubeListBuilder.create()
				.texOffs(86, 77).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F, new CubeDeformation(0F))
				.texOffs(24, 92).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5893F, 0.0734F, -0.0466F, -0.1756F));
		PartDefinition tentacle_4_1 = body.addOrReplaceChild("tentacle_4_1", CubeListBuilder.create()
				.texOffs(100, 77).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(7.0847F, 14F, 4.6965F, -1.3877F, 1.3489F, 0F));
		PartDefinition tentacle_4_2 = tentacle_4_1.addOrReplaceChild("tentacle_4_2", CubeListBuilder.create()
				.texOffs(114, 77).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(340, 84).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.4918F, 0.0096F, -0.0917F, -0.5197F));
		PartDefinition tentacle_4_3 = tentacle_4_2.addOrReplaceChild("tentacle_4_3", CubeListBuilder.create()
				.texOffs(128, 77).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F, new CubeDeformation(0F))
				.texOffs(348, 84).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.4773F, 0.0845F, -0.1158F, -0.7542F));
		tentacle_4_3.addOrReplaceChild("cargo_4", CubeListBuilder.create()
					.texOffs(142, 77).addBox(-2F, -1.5F, 1F, 4F, 3F, 4F, new CubeDeformation(0F))
					.texOffs(70, 89).addBox(-1.5F, -1F, 4.5F, 3F, 2F, 1F, new CubeDeformation(0F)), PartPose.ZERO);   // 매달린 알구더기 덩어리 (투하하면 숨김)
		PartDefinition tentacle_4_4 = tentacle_4_3.addOrReplaceChild("tentacle_4_4", CubeListBuilder.create()
				.texOffs(158, 77).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F, new CubeDeformation(0F))
				.texOffs(28, 92).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5176F, 0.0651F, -0.0491F, -0.2365F));
		PartDefinition tentacle_4_5 = tentacle_4_4.addOrReplaceChild("tentacle_4_5", CubeListBuilder.create()
				.texOffs(172, 77).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F, new CubeDeformation(0F))
				.texOffs(32, 92).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.597F, -0.0038F, 0.0335F, 0.1234F));
		PartDefinition tentacle_5_1 = body.addOrReplaceChild("tentacle_5_1", CubeListBuilder.create()
				.texOffs(382, 66).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(8.3306F, 14F, -1.6887F, 1.8108F, 1.3382F, 3.1416F));
		PartDefinition tentacle_5_2 = tentacle_5_1.addOrReplaceChild("tentacle_5_2", CubeListBuilder.create()
				.texOffs(186, 77).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(356, 84).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5593F, 0.1429F, -0.2388F, -1.673F));
		PartDefinition tentacle_5_3 = tentacle_5_2.addOrReplaceChild("tentacle_5_3", CubeListBuilder.create()
				.texOffs(384, 77).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(364, 84).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.4382F, 0.0659F, -0.0391F, -0.334F));
		PartDefinition tentacle_5_4 = tentacle_5_3.addOrReplaceChild("tentacle_5_4", CubeListBuilder.create()
				.texOffs(396, 77).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(36, 92).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.4867F, -0.003F, 0.0449F, 0.2526F));
		PartDefinition tentacle_5_5 = tentacle_5_4.addOrReplaceChild("tentacle_5_5", CubeListBuilder.create()
				.texOffs(408, 77).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(40, 92).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.4783F, 0.04F, 0.1093F, 0.6977F));
		PartDefinition tentacle_6_1 = body.addOrReplaceChild("tentacle_6_1", CubeListBuilder.create()
				.texOffs(398, 66).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(4.6965F, 14F, -7.0847F, 1.7157F, 1.0461F, 3.1416F));
		PartDefinition tentacle_6_2 = tentacle_6_1.addOrReplaceChild("tentacle_6_2", CubeListBuilder.create()
				.texOffs(200, 77).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(420, 77).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.6487F, 0.2739F, -0.0479F, -2.8066F));
		PartDefinition tentacle_6_3 = tentacle_6_2.addOrReplaceChild("tentacle_6_3", CubeListBuilder.create()
				.texOffs(214, 77).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(372, 84).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.6436F, -0.023F, 0.0606F, 0.4557F));
		PartDefinition tentacle_6_4 = tentacle_6_3.addOrReplaceChild("tentacle_6_4", CubeListBuilder.create()
				.texOffs(228, 77).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(380, 84).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(44, 92).addBox(-1.5F, -0.5F, 4F, 3F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(78, 89).addBox(-0.5F, -0.5F, 4.5F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.6231F, 0.0987F, 0.0988F, 1.4175F));
		PartDefinition tentacle_7_1 = body.addOrReplaceChild("tentacle_7_1", CubeListBuilder.create()
				.texOffs(242, 77).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.6887F, 14F, -8.3306F, -1.4664F, -1.4892F, 0F));
		PartDefinition tentacle_7_2 = tentacle_7_1.addOrReplaceChild("tentacle_7_2", CubeListBuilder.create()
				.texOffs(256, 77).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(388, 84).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.4296F, -0.0105F, 0.0341F, 0.3312F));
		PartDefinition tentacle_7_3 = tentacle_7_2.addOrReplaceChild("tentacle_7_3", CubeListBuilder.create()
				.texOffs(432, 77).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(396, 84).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.4211F, 0.1166F, 0.0229F, 2.88F));
		tentacle_7_3.addOrReplaceChild("cargo_7", CubeListBuilder.create()
					.texOffs(270, 77).addBox(-2F, -1.5F, 1F, 4F, 3F, 4F, new CubeDeformation(0F))
					.texOffs(84, 89).addBox(-1.5F, -1F, 4.5F, 3F, 2F, 1F, new CubeDeformation(0F)), PartPose.ZERO);   // 매달린 알구더기 덩어리 (투하하면 숨김)
		PartDefinition tentacle_7_4 = tentacle_7_3.addOrReplaceChild("tentacle_7_4", CubeListBuilder.create()
				.texOffs(444, 77).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(52, 92).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.4026F, 0.0773F, 0.0033F, 0.105F));
		PartDefinition tentacle_7_5 = tentacle_7_4.addOrReplaceChild("tentacle_7_5", CubeListBuilder.create()
				.texOffs(456, 77).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(56, 92).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.4319F, -0.0184F, -0.0309F, -0.2877F));
		PartDefinition tentacle_8_1 = body.addOrReplaceChild("tentacle_8_1", CubeListBuilder.create()
				.texOffs(414, 66).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-7.0847F, 14F, -4.6965F, -1.3328F, -1.2071F, 0F));
		PartDefinition tentacle_8_2 = tentacle_8_1.addOrReplaceChild("tentacle_8_2", CubeListBuilder.create()
				.texOffs(286, 77).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(404, 84).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5566F, -0.213F, -0.0599F, -0.2497F));
		PartDefinition tentacle_8_3 = tentacle_8_2.addOrReplaceChild("tentacle_8_3", CubeListBuilder.create()
				.texOffs(468, 77).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(412, 84).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.4008F, 0.0667F, -0.0019F, -3.0307F));
		PartDefinition tentacle_8_4 = tentacle_8_3.addOrReplaceChild("tentacle_8_4", CubeListBuilder.create()
				.texOffs(480, 77).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(60, 92).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.4066F, 0.0184F, -0.0467F, -1.2439F));
		PartDefinition tentacle_8_5 = tentacle_8_4.addOrReplaceChild("tentacle_8_5", CubeListBuilder.create()
				.texOffs(492, 77).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(64, 92).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.4032F, 0.1264F, -0.032F, -1.2061F));

		return LayerDefinition.create(meshdefinition, 512, 512);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(T e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		int cg = e.cargoShown();
		for (int i = 0; i < 3; i++) this.cargo[i].visible = i < cg;
		if (e.deathState().isStarted()) { this.animate(e.deathState(), SporeDrifterAnimations.DEATH, ageInTicks); return; }
		if (e.burningState().isStarted()) { this.animate(e.burningState(), SporeDrifterAnimations.BURNING, ageInTicks); return; }
		if (e.liftState().isStarted()) { this.animate(e.liftState(), SporeDrifterAnimations.LIFT, ageInTicks); return; }
		// 공격 동작은 온몸 자세를 다 갖고 있으므로 '단독' 재생(떠다니기 위에 더하면 촉수가 두 번 흔들리고 판정 위치가 어긋남).
		if (playing(e.spore_rainState(), SporeDrifterAnimations.SPORE_RAIN, ageInTicks)) this.animate(e.spore_rainState(), SporeDrifterAnimations.SPORE_RAIN, ageInTicks);
		else if (playing(e.stingState(), SporeDrifterAnimations.STING, ageInTicks)) this.animate(e.stingState(), SporeDrifterAnimations.STING, ageInTicks);
		else if (playing(e.drop_cargoState(), SporeDrifterAnimations.DROP_CARGO, ageInTicks)) this.animate(e.drop_cargoState(), SporeDrifterAnimations.DROP_CARGO, ageInTicks);
		else if (playing(e.jetState(), SporeDrifterAnimations.JET, ageInTicks)) this.animate(e.jetState(), SporeDrifterAnimations.JET, ageInTicks);
		else if (e.descendState().isStarted()) this.animate(e.descendState(), SporeDrifterAnimations.DESCEND, ageInTicks);
		else this.animate(e.driftState(), SporeDrifterAnimations.DRIFT, ageInTicks);
		// 피격은 변화량만 갖고 있어 위에 겹쳐 재생.
		this.animate(e.hurtState(), SporeDrifterAnimations.HURT, ageInTicks);
	}

	/** 상태가 시작됐고 아직 동작 길이가 안 지났는가(한 번 재생 동작이 끝나면 떠다니기로 자동 복귀). */
	private static boolean playing(AnimationState s, AnimationDefinition d, float ageInTicks) {
		if (!s.isStarted()) return false;
		s.updateTime(ageInTicks, 1.0F);
		return s.getAccumulatedTime() < (long) (d.lengthInSeconds() * 1000.0F);
	}
}
