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
import com.example.encroach.client.animation.InfectedPigAnimations;

/**
 * infected_pig — 자동 생성 모델 (Blockbench 좌표 → NeoForge 1.21.1).
 * 같은 폴더의 infected_pig.bbmodel 과 내용이 같다. 텍스처: textures/infected_pig.png (256x256).
 * 뼈 이름·회전 중심은 README.md 의 표를 따른다. 애니메이션은 setupAnim 에서 이 뼈들을 움직여 구현한다.
 * modid(LAYER_LOCATION 네임스페이스)와 패키지는 실제 모드에 맞게 바꿀 것.
 */
public class InfectedPigModel<T extends Entity & InfectedPigModel.Animated> extends HierarchicalModel<T> {
	/** 엔티티가 구현할 것. 상태는 서버가 동작을 시작하는 그 틱에 엔티티 이벤트로 클라이언트에서 start(tickCount). */
	public interface Animated {
		AnimationState idleState();       // 멈춰 있을 때 (움직이면 stop)
		AnimationState sniffState();      // 공기 냄새 맡기
		AnimationState listenState();     // 멈춰 듣기
		AnimationState threatState();     // 위협 (앞발 구르기)
		AnimationState chargePrepState(); // 돌진 준비 (땅 긁기)
		AnimationState skidState();       // 급선회
		AnimationState goreState();       // 기술① GORE_HIT_TICK
		AnimationState sweepState();      // 기술③ SWEEP_HIT_TICK
		AnimationState trampleState();    // 기술④ TRAMPLE_HIT_TICK · TRAMPLE_HIT2_TICK
		AnimationState dirtKickState();   // 기술⑤ DIRT_HIT_TICK
		AnimationState rubState();        // 몸 비비기 (반복)
		AnimationState wallowState();     // 뒹굴기 (반복, 단독)
		AnimationState shakeState();      // 몸 털기
		AnimationState squealState();     // 기술⑨ 꽥
		AnimationState rageState();       // 분노 폭주 (반복, 걸음 위에 덧씌움)
		AnimationState eatState();        // 먹기 (반복)
		AnimationState ambushState();     // 진흙탕 매복 (반복, 단독)
		AnimationState pantState();       // 헐떡임 (반복)
		AnimationState hurtState();       // 맞음
		AnimationState deathState();      // 사망 (단독, 마지막 자세 유지)
		/** 걸음 종류: 0 걷기 · 1 달리기 · 2 돌진 · 3 냄새 추적 · 4 파헤치기 */
		int gaitKind();
		/** 흙 갑옷 겹수 0~3 */
		int armorLayers();
	}

	public static final ModelLayerLocation LAYER_LOCATION =
			new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "infected_pig"), "main");
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart back_flesh;
	private final ModelPart spike_1;
	private final ModelPart spike_1b;
	private final ModelPart spike_1c;
	private final ModelPart spike_2;
	private final ModelPart spike_2b;
	private final ModelPart spike_2c;
	private final ModelPart spike_3;
	private final ModelPart spike_3b;
	private final ModelPart spike_3c;
	private final ModelPart spike_4;
	private final ModelPart spike_4b;
	private final ModelPart spike_4c;
	private final ModelPart spike_5;
	private final ModelPart spike_5b;
	private final ModelPart spike_5c;
	private final ModelPart spike_6;
	private final ModelPart spike_6b;
	private final ModelPart spike_6c;
	private final ModelPart spike_7;
	private final ModelPart spike_7b;
	private final ModelPart spike_7c;
	private final ModelPart spike_8;
	private final ModelPart spike_8b;
	private final ModelPart spike_8c;
	private final ModelPart back_t1_1;
	private final ModelPart back_t1_2;
	private final ModelPart back_t1_3;
	private final ModelPart back_t2_1;
	private final ModelPart back_t2_2;
	private final ModelPart back_t2_3;
	private final ModelPart back_t3_1;
	private final ModelPart back_t3_2;
	private final ModelPart back_t3_3;
	private final ModelPart head;
	private final ModelPart jaw;
	private final ModelPart tusk_l_1;
	private final ModelPart tusk_l_2;
	private final ModelPart tusk_l_3;
	private final ModelPart tusk_r_1;
	private final ModelPart tusk_r_2;
	private final ModelPart tusk_r_3;
	private final ModelPart snout;
	private final ModelPart ear_l;
	private final ModelPart ear_r;
	private final ModelPart hspike_1;
	private final ModelPart hspike_1b;
	private final ModelPart hspike_2;
	private final ModelPart hspike_2b;
	private final ModelPart hspike_3;
	private final ModelPart hspike_3b;
	private final ModelPart horn_l_1;
	private final ModelPart horn_l_2;
	private final ModelPart horn_l_3;
	private final ModelPart horn_r_1;
	private final ModelPart horn_r_2;
	private final ModelPart horn_r_3;
	private final ModelPart armor_1;
	private final ModelPart armor_2;
	private final ModelPart armor_3;
	private final ModelPart leg_fl_up;
	private final ModelPart leg_fl_low;
	private final ModelPart leg_fr_up;
	private final ModelPart leg_fr_low;
	private final ModelPart leg_hl_up;
	private final ModelPart leg_hl_low;
	private final ModelPart leg_hr_up;
	private final ModelPart leg_hr_low;
	private final ModelPart belly_t1_1;
	private final ModelPart belly_t1_2;
	private final ModelPart belly_t1_3;
	private final ModelPart belly_t2_1;
	private final ModelPart belly_t2_2;
	private final ModelPart belly_t2_3;
	private final ModelPart tail_1;
	private final ModelPart tail_2;
	private final ModelPart tail_3;

	public InfectedPigModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.back_flesh = this.body.getChild("back_flesh");
		this.spike_1 = this.back_flesh.getChild("spike_1");
		this.spike_1b = this.spike_1.getChild("spike_1b");
		this.spike_1c = this.spike_1b.getChild("spike_1c");
		this.spike_2 = this.back_flesh.getChild("spike_2");
		this.spike_2b = this.spike_2.getChild("spike_2b");
		this.spike_2c = this.spike_2b.getChild("spike_2c");
		this.spike_3 = this.back_flesh.getChild("spike_3");
		this.spike_3b = this.spike_3.getChild("spike_3b");
		this.spike_3c = this.spike_3b.getChild("spike_3c");
		this.spike_4 = this.back_flesh.getChild("spike_4");
		this.spike_4b = this.spike_4.getChild("spike_4b");
		this.spike_4c = this.spike_4b.getChild("spike_4c");
		this.spike_5 = this.back_flesh.getChild("spike_5");
		this.spike_5b = this.spike_5.getChild("spike_5b");
		this.spike_5c = this.spike_5b.getChild("spike_5c");
		this.spike_6 = this.back_flesh.getChild("spike_6");
		this.spike_6b = this.spike_6.getChild("spike_6b");
		this.spike_6c = this.spike_6b.getChild("spike_6c");
		this.spike_7 = this.back_flesh.getChild("spike_7");
		this.spike_7b = this.spike_7.getChild("spike_7b");
		this.spike_7c = this.spike_7b.getChild("spike_7c");
		this.spike_8 = this.back_flesh.getChild("spike_8");
		this.spike_8b = this.spike_8.getChild("spike_8b");
		this.spike_8c = this.spike_8b.getChild("spike_8c");
		this.back_t1_1 = this.back_flesh.getChild("back_t1_1");
		this.back_t1_2 = this.back_t1_1.getChild("back_t1_2");
		this.back_t1_3 = this.back_t1_2.getChild("back_t1_3");
		this.back_t2_1 = this.back_flesh.getChild("back_t2_1");
		this.back_t2_2 = this.back_t2_1.getChild("back_t2_2");
		this.back_t2_3 = this.back_t2_2.getChild("back_t2_3");
		this.back_t3_1 = this.back_flesh.getChild("back_t3_1");
		this.back_t3_2 = this.back_t3_1.getChild("back_t3_2");
		this.back_t3_3 = this.back_t3_2.getChild("back_t3_3");
		this.head = this.body.getChild("head");
		this.jaw = this.head.getChild("jaw");
		this.tusk_l_1 = this.jaw.getChild("tusk_l_1");
		this.tusk_l_2 = this.tusk_l_1.getChild("tusk_l_2");
		this.tusk_l_3 = this.tusk_l_2.getChild("tusk_l_3");
		this.tusk_r_1 = this.jaw.getChild("tusk_r_1");
		this.tusk_r_2 = this.tusk_r_1.getChild("tusk_r_2");
		this.tusk_r_3 = this.tusk_r_2.getChild("tusk_r_3");
		this.snout = this.head.getChild("snout");
		this.ear_l = this.head.getChild("ear_l");
		this.ear_r = this.head.getChild("ear_r");
		this.hspike_1 = this.head.getChild("hspike_1");
		this.hspike_1b = this.hspike_1.getChild("hspike_1b");
		this.hspike_2 = this.head.getChild("hspike_2");
		this.hspike_2b = this.hspike_2.getChild("hspike_2b");
		this.hspike_3 = this.head.getChild("hspike_3");
		this.hspike_3b = this.hspike_3.getChild("hspike_3b");
		this.horn_l_1 = this.head.getChild("horn_l_1");
		this.horn_l_2 = this.horn_l_1.getChild("horn_l_2");
		this.horn_l_3 = this.horn_l_2.getChild("horn_l_3");
		this.horn_r_1 = this.head.getChild("horn_r_1");
		this.horn_r_2 = this.horn_r_1.getChild("horn_r_2");
		this.horn_r_3 = this.horn_r_2.getChild("horn_r_3");
		this.armor_1 = this.body.getChild("armor_1");
		this.armor_2 = this.body.getChild("armor_2");
		this.armor_3 = this.body.getChild("armor_3");
		this.leg_fl_up = this.body.getChild("leg_fl_up");
		this.leg_fl_low = this.leg_fl_up.getChild("leg_fl_low");
		this.leg_fr_up = this.body.getChild("leg_fr_up");
		this.leg_fr_low = this.leg_fr_up.getChild("leg_fr_low");
		this.leg_hl_up = this.body.getChild("leg_hl_up");
		this.leg_hl_low = this.leg_hl_up.getChild("leg_hl_low");
		this.leg_hr_up = this.body.getChild("leg_hr_up");
		this.leg_hr_low = this.leg_hr_up.getChild("leg_hr_low");
		this.belly_t1_1 = this.body.getChild("belly_t1_1");
		this.belly_t1_2 = this.belly_t1_1.getChild("belly_t1_2");
		this.belly_t1_3 = this.belly_t1_2.getChild("belly_t1_3");
		this.belly_t2_1 = this.body.getChild("belly_t2_1");
		this.belly_t2_2 = this.belly_t2_1.getChild("belly_t2_2");
		this.belly_t2_3 = this.belly_t2_2.getChild("belly_t2_3");
		this.tail_1 = this.body.getChild("tail_1");
		this.tail_2 = this.tail_1.getChild("tail_2");
		this.tail_3 = this.tail_2.getChild("tail_3");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-8F, -13F, -13F, 16F, 13F, 13F, new CubeDeformation(0F))
				.texOffs(132, 0).addBox(-6.5F, -10F, 0F, 13F, 10F, 14F, new CubeDeformation(0F))
				.texOffs(216, 54).addBox(-5F, -8F, 14F, 10F, 7F, 1F, new CubeDeformation(0F))
				.texOffs(58, 0).addBox(-6F, 0F, -12F, 12F, 1F, 25F, new CubeDeformation(0F))
				.texOffs(140, 26).addBox(3F, -14F, -12F, 5F, 1F, 11F, new CubeDeformation(0F))
				.texOffs(172, 26).addBox(-8F, -14F, -12F, 5F, 1F, 11F, new CubeDeformation(0F))
				.texOffs(72, 26).addBox(2.5F, -11F, 0F, 4F, 1F, 13F, new CubeDeformation(0F))
				.texOffs(106, 26).addBox(-6.5F, -11F, 0F, 4F, 1F, 13F, new CubeDeformation(0F))
				.texOffs(178, 83).addBox(2.5F, -14F, -12F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(182, 83).addBox(-3.5F, -14F, -11F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(186, 83).addBox(2.5F, -14F, -8F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(190, 83).addBox(-3.5F, -14F, -7F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(194, 83).addBox(2.5F, -14F, -4F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(198, 83).addBox(-3.5F, -14F, -3F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(202, 83).addBox(2.5F, -11F, 1F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(206, 83).addBox(-3.5F, -11F, 2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(210, 83).addBox(2.5F, -11F, 5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(214, 83).addBox(-3.5F, -11F, 6F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(218, 83).addBox(2.5F, -11F, 9F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(222, 83).addBox(-3.5F, -11F, 10F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(226, 0).addBox(7.5F, -11F, -10F, 1F, 8F, 8F, new CubeDeformation(0F))
				.texOffs(194, 42).addBox(8.2F, -5F, -10.5F, 1F, 1F, 9F, new CubeDeformation(0F))
				.texOffs(214, 42).addBox(8.2F, -7.5F, -10.5F, 1F, 1F, 9F, new CubeDeformation(0F))
				.texOffs(234, 42).addBox(8.2F, -10F, -10.5F, 1F, 1F, 9F, new CubeDeformation(0F))
				.texOffs(0, 54).addBox(-8.5F, -7F, -6F, 1F, 5F, 5F, new CubeDeformation(0F))
				.texOffs(104, 64).addBox(-9.2F, -4F, -6.5F, 1F, 1F, 6F, new CubeDeformation(0F))
				.texOffs(118, 64).addBox(-9.2F, -6.5F, -6.5F, 1F, 1F, 6F, new CubeDeformation(0F))
				.texOffs(132, 64).addBox(8F, -12F, -12F, 1F, 3F, 4F, new CubeDeformation(0F))
				.texOffs(148, 54).addBox(-9F, -12F, -11F, 1F, 5F, 4F, new CubeDeformation(0F))
				.texOffs(238, 54).addBox(6.5F, -6F, 3F, 1F, 4F, 4F, new CubeDeformation(0F))
				.texOffs(0, 64).addBox(-7.5F, -6F, 4F, 1F, 4F, 4F, new CubeDeformation(0F))
				.texOffs(204, 26).addBox(-1.5F, 0.5F, -7F, 3F, 1F, 11F, new CubeDeformation(0F))
				.texOffs(102, 78).addBox(7F, -9F, 2F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(110, 78).addBox(-10F, -4F, -10F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(118, 78).addBox(0F, -16F, -5F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(126, 78).addBox(-8F, -10F, 4F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(134, 78).addBox(5.5F, -7F, 10F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 14F, 0F, 0F, 0F, 0F));
		PartDefinition back_flesh = body.addOrReplaceChild("back_flesh", CubeListBuilder.create()
				.texOffs(36, 26).addBox(-3F, -3F, -9F, 6F, 3F, 12F, new CubeDeformation(0F))
				.texOffs(12, 54).addBox(-2F, -4F, -8F, 4F, 1F, 9F, new CubeDeformation(0F))
				.texOffs(0, 26).addBox(-2.5F, 0F, 3F, 5F, 3F, 13F, new CubeDeformation(0F))
				.texOffs(18, 42).addBox(-1.5F, -1F, 4F, 3F, 1F, 10F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -11F, -3F, 0F, 0F, 0F));
		PartDefinition spike_1 = back_flesh.addOrReplaceChild("spike_1", CubeListBuilder.create()
				.texOffs(156, 64).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -3.5F, -8.5F, 1.4621F, 0F, 0F));
		PartDefinition spike_1b = spike_1.addOrReplaceChild("spike_1b", CubeListBuilder.create()
				.texOffs(142, 78).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 2.7663F, -0.4304F, 0F, 3.1416F));
		PartDefinition spike_1c = spike_1b.addOrReplaceChild("spike_1c", CubeListBuilder.create()
				.texOffs(226, 83).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.5811F, -0.4292F, 0F, 0F));
		PartDefinition spike_2 = back_flesh.addOrReplaceChild("spike_2", CubeListBuilder.create()
				.texOffs(168, 64).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -3.5F, -5.5F, 1.4719F, 0F, 0F));
		PartDefinition spike_2b = spike_2.addOrReplaceChild("spike_2b", CubeListBuilder.create()
				.texOffs(150, 78).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.0398F, -0.3931F, 0F, 3.1416F));
		PartDefinition spike_2c = spike_2b.addOrReplaceChild("spike_2c", CubeListBuilder.create()
				.texOffs(230, 83).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.7241F, -0.4094F, 0F, 0F));
		PartDefinition spike_3 = back_flesh.addOrReplaceChild("spike_3", CubeListBuilder.create()
				.texOffs(180, 64).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -3.5F, -2.5F, 1.4719F, 0F, 0F));
		PartDefinition spike_3b = spike_3.addOrReplaceChild("spike_3b", CubeListBuilder.create()
				.texOffs(158, 78).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.0398F, -0.3931F, 0F, 3.1416F));
		PartDefinition spike_3c = spike_3b.addOrReplaceChild("spike_3c", CubeListBuilder.create()
				.texOffs(234, 83).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.7241F, -0.4094F, 0F, 0F));
		PartDefinition spike_4 = back_flesh.addOrReplaceChild("spike_4", CubeListBuilder.create()
				.texOffs(192, 64).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -3F, 0.5F, 1.4621F, 0F, 0F));
		PartDefinition spike_4b = spike_4.addOrReplaceChild("spike_4b", CubeListBuilder.create()
				.texOffs(166, 78).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 2.7663F, -0.4304F, 0F, 3.1416F));
		PartDefinition spike_4c = spike_4b.addOrReplaceChild("spike_4c", CubeListBuilder.create()
				.texOffs(238, 83).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.5811F, -0.4292F, 0F, 0F));
		PartDefinition spike_5 = back_flesh.addOrReplaceChild("spike_5", CubeListBuilder.create()
				.texOffs(142, 64).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -0.5F, 4F, 1.4871F, 0F, 0F));
		PartDefinition spike_5b = spike_5.addOrReplaceChild("spike_5b", CubeListBuilder.create()
				.texOffs(174, 78).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.5876F, -0.3347F, 0F, 3.1416F));
		PartDefinition spike_5c = spike_5b.addOrReplaceChild("spike_5c", CubeListBuilder.create()
				.texOffs(242, 83).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 2.0131F, -0.3717F, 0F, 0F));
		PartDefinition spike_6 = back_flesh.addOrReplaceChild("spike_6", CubeListBuilder.create()
				.texOffs(204, 64).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -0.5F, 7.3F, 1.4801F, 0F, 0F));
		PartDefinition spike_6b = spike_6.addOrReplaceChild("spike_6b", CubeListBuilder.create()
				.texOffs(182, 78).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.3136F, -0.3616F, 0F, 3.1416F));
		PartDefinition spike_6c = spike_6b.addOrReplaceChild("spike_6c", CubeListBuilder.create()
				.texOffs(246, 83).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.8682F, -0.3901F, 0F, 0F));
		PartDefinition spike_7 = back_flesh.addOrReplaceChild("spike_7", CubeListBuilder.create()
				.texOffs(216, 64).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -0.5F, 10.6F, 1.4719F, 0F, 0F));
		PartDefinition spike_7b = spike_7.addOrReplaceChild("spike_7b", CubeListBuilder.create()
				.texOffs(190, 78).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.0398F, -0.3931F, 0F, 3.1416F));
		PartDefinition spike_7c = spike_7b.addOrReplaceChild("spike_7c", CubeListBuilder.create()
				.texOffs(250, 83).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.7241F, -0.4094F, 0F, 0F));
		PartDefinition spike_8 = back_flesh.addOrReplaceChild("spike_8", CubeListBuilder.create()
				.texOffs(228, 64).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 14F, 1.4621F, 0F, 0F));
		PartDefinition spike_8b = spike_8.addOrReplaceChild("spike_8b", CubeListBuilder.create()
				.texOffs(198, 78).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 2.7663F, -0.4304F, 0F, 3.1416F));
		PartDefinition spike_8c = spike_8b.addOrReplaceChild("spike_8c", CubeListBuilder.create()
				.texOffs(0, 87).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.5811F, -0.4292F, 0F, 0F));
		PartDefinition back_t1_1 = back_flesh.addOrReplaceChild("back_t1_1", CubeListBuilder.create()
				.texOffs(168, 72).addBox(-1F, -1F, 0F, 2F, 2F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.5F, -1.5F, -4F, 0.8672F, 0.7854F, 0F));
		PartDefinition back_t1_2 = back_t1_1.addOrReplaceChild("back_t1_2", CubeListBuilder.create()
				.texOffs(178, 72).addBox(-1F, -1F, 0F, 2F, 2F, 3F, new CubeDeformation(0F))
				.texOffs(206, 78).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.2787F, -0.3022F, -0.2061F, 0.2489F));
		PartDefinition back_t1_3 = back_t1_2.addOrReplaceChild("back_t1_3", CubeListBuilder.create()
				.texOffs(120, 83).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(214, 78).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 2.6926F, -0.9616F, -0.571F, 0.4455F));
		PartDefinition back_t2_1 = back_flesh.addOrReplaceChild("back_t2_1", CubeListBuilder.create()
				.texOffs(188, 72).addBox(-1F, -1F, 0F, 2F, 2F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.5F, -1.5F, 2F, 0.8672F, -0.7854F, 0F));
		PartDefinition back_t2_2 = back_t2_1.addOrReplaceChild("back_t2_2", CubeListBuilder.create()
				.texOffs(198, 72).addBox(-1F, -1F, 0F, 2F, 2F, 3F, new CubeDeformation(0F))
				.texOffs(222, 78).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.2787F, -0.3022F, 0.2061F, -0.2489F));
		PartDefinition back_t2_3 = back_t2_2.addOrReplaceChild("back_t2_3", CubeListBuilder.create()
				.texOffs(126, 83).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(230, 78).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 2.6926F, -0.9616F, 0.571F, -0.4455F));
		PartDefinition back_t3_1 = back_flesh.addOrReplaceChild("back_t3_1", CubeListBuilder.create()
				.texOffs(208, 72).addBox(-1F, -1F, 0F, 2F, 2F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -1.5F, 8F, 1.0304F, 0F, 0F));
		PartDefinition back_t3_2 = back_t3_1.addOrReplaceChild("back_t3_2", CubeListBuilder.create()
				.texOffs(238, 78).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(246, 78).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 2.9155F, -0.3869F, 0F, 0F));
		PartDefinition back_t3_3 = back_t3_2.addOrReplaceChild("back_t3_3", CubeListBuilder.create()
				.texOffs(132, 83).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(0, 83).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 2.5F, -0.8885F, 0F, 0F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(186, 0).addBox(-5.5F, -3F, -9F, 11F, 9F, 9F, new CubeDeformation(0F))
				.texOffs(10, 64).addBox(-4F, -4F, -8F, 8F, 1F, 7F, new CubeDeformation(0F))
				.texOffs(218, 72).addBox(-6F, -2F, -10F, 12F, 2F, 3F, new CubeDeformation(0F))
				.texOffs(4, 87).addBox(-5F, 0F, -9F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(8, 87).addBox(4F, 0F, -9F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(248, 72).addBox(5F, 1F, -6F, 1F, 4F, 1F, new CubeDeformation(0F))
				.texOffs(8, 83).addBox(-1F, -4.5F, -5F, 2F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(12, 87).addBox(5F, 1.5F, -4.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(16, 87).addBox(-6F, 1.5F, -4.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -5F, -12F, 0F, 0F, 0F));
		PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
				.texOffs(38, 54).addBox(-3.5F, 1F, -11F, 7F, 2F, 8F, new CubeDeformation(0F))
				.texOffs(18, 83).addBox(-3F, 0F, -11.5F, 6F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(20, 87).addBox(2F, 0F, -12F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(24, 87).addBox(0.5F, 0F, -12F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(28, 87).addBox(-1F, 0F, -12F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(32, 87).addBox(-2.5F, 0F, -12F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(252, 72).addBox(1F, 3F, -11.5F, 1F, 4F, 1F, new CubeDeformation(0F))
				.texOffs(36, 83).addBox(-1F, 3F, -11.5F, 1F, 3F, 1F, new CubeDeformation(0F))
				.texOffs(138, 83).addBox(-3F, 3F, -11.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(36, 87).addBox(2.5F, 1F, -9.5F, 2F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(42, 87).addBox(-4.5F, 1F, -9.5F, 2F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 6F, -2F, 0F, 0F, 0F));
		PartDefinition tusk_l_1 = jaw.addOrReplaceChild("tusk_l_1", CubeListBuilder.create()
				.texOffs(158, 54).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3.5F, 1.5F, -9F, -2.5698F, 0.6178F, 3.1416F));
		PartDefinition tusk_l_2 = tusk_l_1.addOrReplaceChild("tusk_l_2", CubeListBuilder.create()
				.texOffs(240, 64).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5435F, 0.6112F, -0.2165F, 0.142F));
		PartDefinition tusk_l_3 = tusk_l_2.addOrReplaceChild("tusk_l_3", CubeListBuilder.create()
				.texOffs(0, 78).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.2942F, -0.8497F, -0.1138F, 2.8446F));
		PartDefinition tusk_r_1 = jaw.addOrReplaceChild("tusk_r_1", CubeListBuilder.create()
				.texOffs(176, 54).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-3.5F, 1.5F, -9F, -2.5698F, -0.6178F, 3.1416F));
		PartDefinition tusk_r_2 = tusk_r_1.addOrReplaceChild("tusk_r_2", CubeListBuilder.create()
				.texOffs(0, 72).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5435F, 0.6112F, 0.2165F, -0.142F));
		PartDefinition tusk_r_3 = tusk_r_2.addOrReplaceChild("tusk_r_3", CubeListBuilder.create()
				.texOffs(10, 78).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.2942F, -0.8497F, 0.1138F, -2.8446F));
		PartDefinition snout = head.addOrReplaceChild("snout", CubeListBuilder.create()
				.texOffs(194, 54).addBox(-3.5F, -2.5F, -4F, 7F, 5F, 4F, new CubeDeformation(0F))
				.texOffs(20, 78).addBox(-3F, -2F, -5F, 6F, 4F, 1F, new CubeDeformation(0F))
				.texOffs(34, 78).addBox(-3F, -2.5F, -4.5F, 1F, 3F, 2F, new CubeDeformation(0F))
				.texOffs(48, 87).addBox(1.5F, 2.5F, -5.3F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(52, 87).addBox(0F, 2.5F, -5.3F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(56, 87).addBox(-1.5F, 2.5F, -5.3F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(60, 87).addBox(-3F, 2.5F, -5.3F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 3.5F, -9F, 0F, 0F, 0F));
		PartDefinition ear_l = head.addOrReplaceChild("ear_l", CubeListBuilder.create()
				.texOffs(12, 72).addBox(-0.5F, -2F, -1F, 1F, 3F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(5.5F, -3F, -2F, 0F, 0F, 0F));
		PartDefinition ear_r = head.addOrReplaceChild("ear_r", CubeListBuilder.create()
				.texOffs(20, 72).addBox(-0.5F, -2F, -1F, 1F, 3F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-5.5F, -3F, -2F, 0F, 0F, 0F));
		PartDefinition hspike_1 = head.addOrReplaceChild("hspike_1", CubeListBuilder.create()
				.texOffs(40, 83).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -4F, -7F, 1.4056F, 0F, 0F));
		PartDefinition hspike_1b = hspike_1.addOrReplaceChild("hspike_1b", CubeListBuilder.create()
				.texOffs(142, 83).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.8248F, -0.8086F, 0F, 3.1416F));
		PartDefinition hspike_2 = head.addOrReplaceChild("hspike_2", CubeListBuilder.create()
				.texOffs(48, 83).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -4F, -4.5F, 1.4289F, 0F, 0F));
		PartDefinition hspike_2b = hspike_2.addOrReplaceChild("hspike_2b", CubeListBuilder.create()
				.texOffs(148, 83).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 2.1213F, -0.7132F, 0F, 3.1416F));
		PartDefinition hspike_3 = head.addOrReplaceChild("hspike_3", CubeListBuilder.create()
				.texOffs(56, 83).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -4F, -2F, 1.4464F, 0F, 0F));
		PartDefinition hspike_3b = hspike_3.addOrReplaceChild("hspike_3b", CubeListBuilder.create()
				.texOffs(154, 83).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 2.4187F, -0.6367F, 0F, 3.1416F));
		PartDefinition horn_l_1 = head.addOrReplaceChild("horn_l_1", CubeListBuilder.create()
				.texOffs(28, 72).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(5.5F, 2F, -4F, -2.7403F, 0.7854F, 3.1416F));
		PartDefinition horn_l_2 = horn_l_1.addOrReplaceChild("horn_l_2", CubeListBuilder.create()
				.texOffs(40, 78).addBox(-1F, -1F, 0F, 2F, 2F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.8406F, 0.5122F, 0.1018F, -0.0434F));
		PartDefinition horn_l_3 = horn_l_2.addOrReplaceChild("horn_l_3", CubeListBuilder.create()
				.texOffs(160, 83).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.1528F, -1.128F, -0.1776F, 2.9058F));
		PartDefinition horn_r_1 = head.addOrReplaceChild("horn_r_1", CubeListBuilder.create()
				.texOffs(40, 72).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-5.5F, 2F, -4F, -2.7403F, -0.7854F, 3.1416F));
		PartDefinition horn_r_2 = horn_r_1.addOrReplaceChild("horn_r_2", CubeListBuilder.create()
				.texOffs(50, 78).addBox(-1F, -1F, 0F, 2F, 2F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.8406F, 0.5122F, -0.1018F, 0.0434F));
		PartDefinition horn_r_3 = horn_r_2.addOrReplaceChild("horn_r_3", CubeListBuilder.create()
				.texOffs(166, 83).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.1528F, -1.128F, 0.1776F, -2.9058F));
		PartDefinition armor_1 = body.addOrReplaceChild("armor_1", CubeListBuilder.create()
				.texOffs(232, 26).addBox(6.5F, -4F, -4F, 3F, 6F, 6F, new CubeDeformation(0F))
				.texOffs(44, 42).addBox(-10F, -5F, -3F, 3F, 6F, 5F, new CubeDeformation(0F))
				.texOffs(52, 72).addBox(4F, -9F, -1F, 3F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -5F, -8F, 0F, 0F, 0F));
		PartDefinition armor_2 = body.addOrReplaceChild("armor_2", CubeListBuilder.create()
				.texOffs(60, 42).addBox(7F, -2F, -3F, 2F, 6F, 5F, new CubeDeformation(0F))
				.texOffs(74, 42).addBox(-10F, -1F, -1F, 3F, 6F, 5F, new CubeDeformation(0F))
				.texOffs(66, 72).addBox(-6F, -9F, -4F, 3F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -5F, -1F, 0F, 0F, 0F));
		PartDefinition armor_3 = body.addOrReplaceChild("armor_3", CubeListBuilder.create()
				.texOffs(0, 42).addBox(6F, -2F, 0F, 2F, 5F, 7F, new CubeDeformation(0F))
				.texOffs(90, 42).addBox(-8.5F, -2F, 1F, 2F, 5F, 6F, new CubeDeformation(0F))
				.texOffs(60, 78).addBox(2F, -6.5F, 3F, 3F, 2F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -5F, 6F, 0F, 0F, 0F));
		PartDefinition leg_fl_up = body.addOrReplaceChild("leg_fl_up", CubeListBuilder.create()
				.texOffs(106, 42).addBox(-2.5F, -2.5F, 0F, 5F, 5F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(5F, -1F, -9F, 1.7152F, 0F, 3.1416F));
		PartDefinition leg_fl_low = leg_fl_up.addOrReplaceChild("leg_fl_low", CubeListBuilder.create()
				.texOffs(68, 54).addBox(-2F, -2F, 0F, 4F, 4F, 6F, new CubeDeformation(0F))
				.texOffs(40, 64).addBox(-2F, -2F, -2F, 4F, 4F, 4F, new CubeDeformation(0F))
				.texOffs(80, 72).addBox(-2.5F, -2.5F, 5F, 5F, 5F, 1F, new CubeDeformation(0F))
				.texOffs(92, 72).addBox(-0.5F, -2.5F, 5F, 1F, 5F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5579F, 0.2889F, 0F, 3.1416F));
		PartDefinition leg_fr_up = body.addOrReplaceChild("leg_fr_up", CubeListBuilder.create()
				.texOffs(128, 42).addBox(-2.5F, -2.5F, 0F, 5F, 5F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-5F, -1F, -9F, 1.7152F, 0F, 3.1416F));
		PartDefinition leg_fr_low = leg_fr_up.addOrReplaceChild("leg_fr_low", CubeListBuilder.create()
				.texOffs(88, 54).addBox(-2F, -2F, 0F, 4F, 4F, 6F, new CubeDeformation(0F))
				.texOffs(56, 64).addBox(-2F, -2F, -2F, 4F, 4F, 4F, new CubeDeformation(0F))
				.texOffs(96, 72).addBox(-2.5F, -2.5F, 5F, 5F, 5F, 1F, new CubeDeformation(0F))
				.texOffs(108, 72).addBox(-0.5F, -2.5F, 5F, 1F, 5F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5579F, 0.2889F, 0F, 3.1416F));
		PartDefinition leg_hl_up = body.addOrReplaceChild("leg_hl_up", CubeListBuilder.create()
				.texOffs(150, 42).addBox(-2.5F, -2.5F, 0F, 5F, 5F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(4.5F, -1F, 10F, -1.356F, 0F, 0F));
		PartDefinition leg_hl_low = leg_hl_up.addOrReplaceChild("leg_hl_low", CubeListBuilder.create()
				.texOffs(108, 54).addBox(-2F, -2F, 0F, 4F, 4F, 6F, new CubeDeformation(0F))
				.texOffs(72, 64).addBox(-2F, -2F, -2F, 4F, 4F, 4F, new CubeDeformation(0F))
				.texOffs(112, 72).addBox(-2.5F, -2.5F, 5F, 5F, 5F, 1F, new CubeDeformation(0F))
				.texOffs(124, 72).addBox(-0.5F, -2.5F, 5F, 1F, 5F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.6294F, 0.4296F, 0F, -3.1416F));
		PartDefinition leg_hr_up = body.addOrReplaceChild("leg_hr_up", CubeListBuilder.create()
				.texOffs(172, 42).addBox(-2.5F, -2.5F, 0F, 5F, 5F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-4.5F, -1F, 10F, -1.356F, 0F, 0F));
		PartDefinition leg_hr_low = leg_hr_up.addOrReplaceChild("leg_hr_low", CubeListBuilder.create()
				.texOffs(128, 54).addBox(-2F, -2F, 0F, 4F, 4F, 6F, new CubeDeformation(0F))
				.texOffs(88, 64).addBox(-2F, -2F, -2F, 4F, 4F, 4F, new CubeDeformation(0F))
				.texOffs(128, 72).addBox(-2.5F, -2.5F, 5F, 5F, 5F, 1F, new CubeDeformation(0F))
				.texOffs(140, 72).addBox(-0.5F, -2.5F, 5F, 1F, 5F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.6294F, 0.4296F, 0F, -3.1416F));
		PartDefinition belly_t1_1 = body.addOrReplaceChild("belly_t1_1", CubeListBuilder.create()
				.texOffs(144, 72).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1F, 1F, -4F, -1.0949F, 0.245F, 0F));
		PartDefinition belly_t1_2 = belly_t1_1.addOrReplaceChild("belly_t1_2", CubeListBuilder.create()
				.texOffs(72, 78).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(64, 83).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.5F, 0.3177F, -0.0365F, -0.071F));
		PartDefinition belly_t1_3 = belly_t1_2.addOrReplaceChild("belly_t1_3", CubeListBuilder.create()
				.texOffs(72, 83).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(64, 87).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.272F, 0.2943F, 0F, 0F));
		PartDefinition belly_t2_1 = body.addOrReplaceChild("belly_t2_1", CubeListBuilder.create()
				.texOffs(156, 72).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1F, 1F, 3F, -1.0949F, -0.245F, 0F));
		PartDefinition belly_t2_2 = belly_t2_1.addOrReplaceChild("belly_t2_2", CubeListBuilder.create()
				.texOffs(82, 78).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(80, 83).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.5F, 0.229F, 0.0218F, 0.0423F));
		PartDefinition belly_t2_3 = belly_t2_2.addOrReplaceChild("belly_t2_3", CubeListBuilder.create()
				.texOffs(88, 83).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(68, 87).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.937F, 0.3824F, 0.0209F, 0.0246F));
		PartDefinition tail_1 = body.addOrReplaceChild("tail_1", CubeListBuilder.create()
				.texOffs(92, 78).addBox(-1F, -1F, 0F, 2F, 2F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -7F, 15F, 0.7854F, 0F, 0F));
		PartDefinition tail_2 = tail_1.addOrReplaceChild("tail_2", CubeListBuilder.create()
				.texOffs(96, 83).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(104, 83).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 2.8284F, -0.7238F, -0.5236F, 0.6155F));
		PartDefinition tail_3 = tail_2.addOrReplaceChild("tail_3", CubeListBuilder.create()
				.texOffs(172, 83).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(112, 83).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 2.1794F, -1.5708F, -0.7591F, 0.2255F));

		return LayerDefinition.create(meshdefinition, 256, 256);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		int armor = entity.armorLayers();
		this.armor_1.visible = armor >= 1; this.armor_2.visible = armor >= 2; this.armor_3.visible = armor >= 3;
		if (entity.deathState().isStarted()) { this.animate(entity.deathState(), InfectedPigAnimations.DEATH, ageInTicks); showArmor(armor); return; }
		if (entity.wallowState().isStarted()) { this.animate(entity.wallowState(), InfectedPigAnimations.WALLOW, ageInTicks); return; }
		if (entity.ambushState().isStarted()) { this.animate(entity.ambushState(), InfectedPigAnimations.AMBUSH, ageInTicks); return; }
		var gait = switch (entity.gaitKind()) {
			case 1 -> InfectedPigAnimations.RUN;
			case 2 -> InfectedPigAnimations.CHARGE;
			case 3 -> InfectedPigAnimations.TRACK;
			case 4 -> InfectedPigAnimations.ROOT;
			default -> InfectedPigAnimations.WALK;
		};
		this.animateWalk(gait, limbSwing, limbSwingAmount, 1.6F, 2.5F);
		this.animate(entity.idleState(), InfectedPigAnimations.IDLE, ageInTicks);
		this.animate(entity.rageState(), InfectedPigAnimations.RAGE, ageInTicks);
		this.animate(entity.pantState(), InfectedPigAnimations.PANT, ageInTicks);
		this.animate(entity.eatState(), InfectedPigAnimations.EAT, ageInTicks);
		this.animate(entity.rubState(), InfectedPigAnimations.RUB, ageInTicks);
		this.animate(entity.sniffState(), InfectedPigAnimations.SNIFF_AIR, ageInTicks);
		this.animate(entity.listenState(), InfectedPigAnimations.LISTEN, ageInTicks);
		this.animate(entity.threatState(), InfectedPigAnimations.THREAT, ageInTicks);
		this.animate(entity.chargePrepState(), InfectedPigAnimations.CHARGE_PREP, ageInTicks);
		this.animate(entity.skidState(), InfectedPigAnimations.SKID_TURN, ageInTicks);
		this.animate(entity.shakeState(), InfectedPigAnimations.SHAKE, ageInTicks);
		this.animate(entity.squealState(), InfectedPigAnimations.SQUEAL, ageInTicks);
		this.animate(entity.goreState(), InfectedPigAnimations.GORE, ageInTicks);
		this.animate(entity.sweepState(), InfectedPigAnimations.TUSK_SWEEP, ageInTicks);
		this.animate(entity.trampleState(), InfectedPigAnimations.TRAMPLE, ageInTicks);
		this.animate(entity.dirtKickState(), InfectedPigAnimations.DIRT_KICK, ageInTicks);
		this.animate(entity.hurtState(), InfectedPigAnimations.HURT, ageInTicks);
		// 노려봄: 머리를 대상 쪽으로 (낮게 박은 머리라 위아래는 조금만)
		this.head.yRot += netHeadYaw * ((float) Math.PI / 180F) * 0.45F;
		this.head.xRot += headPitch * ((float) Math.PI / 180F) * 0.25F;
	}
	/** 사망: 남아 있던 겹수만큼 흙 갑옷이 떨어짐 (애니메이션이 떨어뜨림) */
	private void showArmor(int armor) { this.armor_1.visible = armor >= 1; this.armor_2.visible = armor >= 2; this.armor_3.visible = armor >= 3; }
}
