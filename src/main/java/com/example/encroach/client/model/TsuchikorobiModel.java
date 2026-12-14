package com.example.encroach.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.util.Mth;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import com.example.encroach.client.animation.TsuchikorobiAnimations;

/**
 * tsuchikorobi — 자동 생성 모델 (Blockbench 좌표 → NeoForge 1.21.1).
 * 같은 폴더의 tsuchikorobi.bbmodel 과 내용이 같다. 텍스처: textures/tsuchikorobi.png (256x512).
 * 뼈 이름·회전 중심은 README.md 의 표를 따른다. 애니메이션은 setupAnim 에서 이 뼈들을 움직여 구현한다.
 * modid(LAYER_LOCATION 네임스페이스)와 패키지는 실제 모드에 맞게 바꿀 것.
 */
public class TsuchikorobiModel<T extends Entity & TsuchikorobiModel.Animated> extends HierarchicalModel<T> {
	/** 엔티티가 구현할 것. 상태는 서버가 동작을 시작하는 그 틱에 엔티티 이벤트로 클라이언트에서 start(tickCount). */
	// ── 코드 동작 상수 (모델 치수에서 잰 값) ──
	private static final float[] RING_TH = {22.5000F, 67.5000F, 112.5000F, 157.5000F, 202.5000F, 247.5000F, 292.5000F, 337.5000F};   // 링 몸 방향(위 0° → 앞 90°), 도
	private static final int[] RING_BODY = {1, 2, 3, 4, 5, 6, 7, 8};
	private static final float RING_YZ = 0.9854F, RING_HD = 20.0F, LEG_A = 5.0F, LEG_B = 6.5F, GROUND0 = 26.3F, BALL_Y0 = -4.0F;
	private static final float GRAV = 1.6F, MAXANG = 1.3963F;
	/** 팔다리 피벗 56개: 몸 번호(1~14), 다리 여부, 쉬는 방향(몸 로컬, Blockbench 좌표 x,y,z) */
	private static final int[] LIMB_BODY = {1, 1, 1, 1, 2, 2, 2, 2, 3, 3, 3, 3, 4, 4, 4, 4, 5, 5, 5, 5, 6, 6, 6, 6, 7, 7, 7, 7, 8, 8, 8, 8, 9, 9, 9, 9, 10, 10, 10, 10, 11, 11, 11, 11, 12, 12, 12, 12, 13, 13, 13, 13, 14, 14, 14, 14};
	private static final boolean[] LIMB_LEG = {false, true, false, true, false, true, false, true, false, true, false, true, false, true, false, true, false, true, false, true, false, true, false, true, false, true, false, true, false, true, false, true, false, true, false, true, false, true, false, true, false, true, false, true, false, true, false, true, false, true, false, true, false, true, false, true};
	private static final float[] LIMB_V0 = {0.8000F, 0.0000F, 0.6000F, 0.0000F, -0.0000F, 1.0000F, -0.8000F, 0.0000F, 0.6000F, 0.0000F, -0.0000F, 1.0000F, 0.8000F, -0.0000F, 0.6000F, 0.0000F, -0.0000F, 1.0000F, -0.8000F, -0.0000F, 0.6000F, 0.0000F, -0.0000F, 1.0000F, 0.8000F, -0.0000F, 0.6000F, -0.0000F, -0.0000F, 1.0000F, -0.8000F, -0.0000F, 0.6000F, -0.0000F, -0.0000F, 1.0000F, 0.8000F, -0.0000F, 0.6000F, 0.0000F, -0.0000F, 1.0000F, -0.8000F, -0.0000F, 0.6000F, 0.0000F, -0.0000F, 1.0000F, 0.8000F, 0.0000F, 0.6000F, -0.0000F, -0.0000F, 1.0000F, -0.8000F, 0.0000F, 0.6000F, -0.0000F, -0.0000F, 1.0000F, 0.8000F, -0.0000F, 0.6000F, -0.0000F, -0.0000F, 1.0000F, -0.8000F, -0.0000F, 0.6000F, -0.0000F, -0.0000F, 1.0000F, 0.8000F, -0.0000F, 0.6000F, 0.0000F, 0.0000F, 1.0000F, -0.8000F, -0.0000F, 0.6000F, 0.0000F, 0.0000F, 1.0000F, 0.8000F, 0.0000F, 0.6000F, 0.0000F, -0.0000F, 1.0000F, -0.8000F, -0.0000F, 0.6000F, 0.0000F, -0.0000F, 1.0000F, 0.8000F, 0.0000F, 0.6000F, 0.0000F, -0.0000F, 1.0000F, -0.8000F, 0.0000F, 0.6000F, 0.0000F, -0.0000F, 1.0000F, 0.8000F, 0.0000F, 0.6000F, -0.0000F, -0.0000F, 1.0000F, -0.8000F, 0.0000F, 0.6000F, -0.0000F, -0.0000F, 1.0000F, 0.8000F, -0.0000F, 0.6000F, 0.0000F, -0.0000F, 1.0000F, -0.8000F, -0.0000F, 0.6000F, 0.0000F, -0.0000F, 1.0000F, 0.8000F, 0.0000F, 0.6000F, 0.0000F, 0.0000F, 1.0000F, -0.8000F, -0.0000F, 0.6000F, 0.0000F, 0.0000F, 1.0000F, 0.8000F, -0.0000F, 0.6000F, -0.0000F, -0.0000F, 1.0000F, -0.8000F, -0.0000F, 0.6000F, -0.0000F, -0.0000F, 1.0000F, 0.8000F, -0.0000F, 0.6000F, 0.0000F, 0.0000F, 1.0000F, -0.8000F, -0.0000F, 0.6000F, 0.0000F, 0.0000F, 1.0000F};
	/** 몸 14개의 방향 행렬(공 좌표계 열 벡터 x,y,z 순, 행 우선 9개씩) */
	private static final float[] BODY_W = {0.9854F, 0.0000F, 0.1701F, -0.1572F, -0.3827F, 0.9104F, 0.0651F, -0.9239F, -0.3771F, 0.9854F, -0.0000F, -0.1701F, 0.0651F, -0.9239F, 0.3771F, -0.1572F, -0.3827F, -0.9104F, 0.9854F, -0.0000F, 0.1701F, 0.0651F, -0.9239F, -0.3771F, 0.1572F, 0.3827F, -0.9104F, 0.9854F, 0.0000F, -0.1701F, -0.1572F, -0.3827F, -0.9104F, -0.0651F, 0.9239F, -0.3771F, 0.9854F, -0.0000F, 0.1701F, 0.1572F, 0.3827F, -0.9104F, -0.0651F, 0.9239F, 0.3771F, 0.9854F, -0.0000F, -0.1701F, -0.0651F, 0.9239F, -0.3771F, 0.1572F, 0.3827F, 0.9104F, 0.9854F, 0.0000F, 0.1701F, -0.0651F, 0.9239F, 0.3771F, -0.1572F, -0.3827F, 0.9104F, 0.9854F, 0.0000F, -0.1701F, 0.1572F, 0.3827F, 0.9104F, 0.0651F, -0.9239F, 0.3771F, 0.5447F, -0.2516F, 0.8000F, -0.8386F, -0.1634F, 0.5196F, -0.0000F, -0.9539F, -0.3000F, -0.5447F, -0.2516F, 0.8000F, -0.8386F, 0.1634F, -0.5196F, 0.0000F, -0.9539F, -0.3000F, -0.0000F, 0.6000F, 0.8000F, -1.0000F, -0.0000F, -0.0000F, 0.0000F, -0.8000F, 0.6000F, 0.0000F, 0.6000F, -0.8000F, 1.0000F, -0.0000F, 0.0000F, -0.0000F, -0.8000F, -0.6000F, -0.5447F, -0.2516F, -0.8000F, 0.8386F, -0.1634F, -0.5196F, -0.0000F, -0.9539F, 0.3000F, 0.5447F, -0.2516F, -0.8000F, 0.8386F, 0.1634F, 0.5196F, -0.0000F, -0.9539F, 0.3000F};
	private ModelPart[] limbPv, limbB, legA, legB;
	public interface Animated {
		AnimationState idleState();
		AnimationState rollState();
		AnimationState roll_screamState();
		AnimationState grabState();
		AnimationState holdState();
		AnimationState bounceState();
		AnimationState screamState();
		AnimationState hurtState();
		AnimationState deathState();
		AnimationState fuseState();
		float rollAngle(float partialTick);   // 누적 구르기 각(라디안)
	}

	public static final ModelLayerLocation LAYER_LOCATION =
			new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "tsuchikorobi"), "main");
	private final ModelPart root;
	private final ModelPart ball;
	private final ModelPart head_1;
	private final ModelPart jaw_1;
	private final ModelPart head_2;
	private final ModelPart jaw_2;
	private final ModelPart head_3;
	private final ModelPart jaw_3;
	private final ModelPart head_4;
	private final ModelPart jaw_4;
	private final ModelPart head_5;
	private final ModelPart jaw_5;
	private final ModelPart head_6;
	private final ModelPart jaw_6;
	private final ModelPart head_7;
	private final ModelPart jaw_7;
	private final ModelPart head_8;
	private final ModelPart jaw_8;
	private final ModelPart head_9;
	private final ModelPart jaw_9;
	private final ModelPart head_10;
	private final ModelPart jaw_10;
	private final ModelPart head_11;
	private final ModelPart jaw_11;
	private final ModelPart head_12;
	private final ModelPart jaw_12;
	private final ModelPart head_13;
	private final ModelPart jaw_13;
	private final ModelPart head_14;
	private final ModelPart jaw_14;
	private final ModelPart body_1;
	private final ModelPart body_1_arm_r;
	private final ModelPart body_1_arm_r_a;
	private final ModelPart body_1_arm_r_b;
	private final ModelPart body_1_leg_r;
	private final ModelPart body_1_leg_r_a;
	private final ModelPart body_1_leg_r_b;
	private final ModelPart body_1_arm_l;
	private final ModelPart body_1_arm_l_a;
	private final ModelPart body_1_arm_l_b;
	private final ModelPart body_1_leg_l;
	private final ModelPart body_1_leg_l_a;
	private final ModelPart body_1_leg_l_b;
	private final ModelPart body_2;
	private final ModelPart body_2_tendril_1;
	private final ModelPart body_2_tendril_2;
	private final ModelPart body_2_arm_r;
	private final ModelPart body_2_arm_r_a;
	private final ModelPart body_2_arm_r_b;
	private final ModelPart body_2_leg_r;
	private final ModelPart body_2_leg_r_a;
	private final ModelPart body_2_leg_r_b;
	private final ModelPart body_2_arm_l;
	private final ModelPart body_2_arm_l_a;
	private final ModelPart body_2_arm_l_b;
	private final ModelPart body_2_leg_l;
	private final ModelPart body_2_leg_l_a;
	private final ModelPart body_2_leg_l_b;
	private final ModelPart body_3;
	private final ModelPart body_3_arm_r;
	private final ModelPart body_3_arm_r_a;
	private final ModelPart body_3_arm_r_b;
	private final ModelPart body_3_leg_r;
	private final ModelPart body_3_leg_r_a;
	private final ModelPart body_3_leg_r_b;
	private final ModelPart body_3_arm_l;
	private final ModelPart body_3_arm_l_a;
	private final ModelPart body_3_arm_l_b;
	private final ModelPart body_3_leg_l;
	private final ModelPart body_3_leg_l_a;
	private final ModelPart body_3_leg_l_b;
	private final ModelPart body_4;
	private final ModelPart body_4_arm_r;
	private final ModelPart body_4_arm_r_a;
	private final ModelPart body_4_arm_r_b;
	private final ModelPart body_4_leg_r;
	private final ModelPart body_4_leg_r_a;
	private final ModelPart body_4_leg_r_b;
	private final ModelPart body_4_arm_l;
	private final ModelPart body_4_arm_l_a;
	private final ModelPart body_4_arm_l_b;
	private final ModelPart body_4_leg_l;
	private final ModelPart body_4_leg_l_a;
	private final ModelPart body_4_leg_l_b;
	private final ModelPart body_5;
	private final ModelPart body_5_arm_r;
	private final ModelPart body_5_arm_r_a;
	private final ModelPart body_5_arm_r_b;
	private final ModelPart body_5_leg_r;
	private final ModelPart body_5_leg_r_a;
	private final ModelPart body_5_leg_r_b;
	private final ModelPart body_5_arm_l;
	private final ModelPart body_5_arm_l_a;
	private final ModelPart body_5_arm_l_b;
	private final ModelPart body_5_leg_l;
	private final ModelPart body_5_leg_l_a;
	private final ModelPart body_5_leg_l_b;
	private final ModelPart body_6;
	private final ModelPart body_6_tendril_1;
	private final ModelPart body_6_tendril_2;
	private final ModelPart body_6_arm_r;
	private final ModelPart body_6_arm_r_a;
	private final ModelPart body_6_arm_r_b;
	private final ModelPart body_6_leg_r;
	private final ModelPart body_6_leg_r_a;
	private final ModelPart body_6_leg_r_b;
	private final ModelPart body_6_arm_l;
	private final ModelPart body_6_arm_l_a;
	private final ModelPart body_6_arm_l_b;
	private final ModelPart body_6_leg_l;
	private final ModelPart body_6_leg_l_a;
	private final ModelPart body_6_leg_l_b;
	private final ModelPart body_7;
	private final ModelPart body_7_arm_r;
	private final ModelPart body_7_arm_r_a;
	private final ModelPart body_7_arm_r_b;
	private final ModelPart body_7_leg_r;
	private final ModelPart body_7_leg_r_a;
	private final ModelPart body_7_leg_r_b;
	private final ModelPart body_7_arm_l;
	private final ModelPart body_7_arm_l_a;
	private final ModelPart body_7_arm_l_b;
	private final ModelPart body_7_leg_l;
	private final ModelPart body_7_leg_l_a;
	private final ModelPart body_7_leg_l_b;
	private final ModelPart body_8;
	private final ModelPart body_8_arm_r;
	private final ModelPart body_8_arm_r_a;
	private final ModelPart body_8_arm_r_b;
	private final ModelPart body_8_leg_r;
	private final ModelPart body_8_leg_r_a;
	private final ModelPart body_8_leg_r_b;
	private final ModelPart body_8_arm_l;
	private final ModelPart body_8_arm_l_a;
	private final ModelPart body_8_arm_l_b;
	private final ModelPart body_8_leg_l;
	private final ModelPart body_8_leg_l_a;
	private final ModelPart body_8_leg_l_b;
	private final ModelPart body_9;
	private final ModelPart body_9_arm_r;
	private final ModelPart body_9_arm_r_a;
	private final ModelPart body_9_arm_r_b;
	private final ModelPart body_9_leg_r;
	private final ModelPart body_9_leg_r_a;
	private final ModelPart body_9_leg_r_b;
	private final ModelPart body_9_arm_l;
	private final ModelPart body_9_arm_l_a;
	private final ModelPart body_9_arm_l_b;
	private final ModelPart body_9_leg_l;
	private final ModelPart body_9_leg_l_a;
	private final ModelPart body_9_leg_l_b;
	private final ModelPart body_10;
	private final ModelPart body_10_tendril_1;
	private final ModelPart body_10_tendril_2;
	private final ModelPart body_10_arm_r;
	private final ModelPart body_10_arm_r_a;
	private final ModelPart body_10_arm_r_b;
	private final ModelPart body_10_leg_r;
	private final ModelPart body_10_leg_r_a;
	private final ModelPart body_10_leg_r_b;
	private final ModelPart body_10_arm_l;
	private final ModelPart body_10_arm_l_a;
	private final ModelPart body_10_arm_l_b;
	private final ModelPart body_10_leg_l;
	private final ModelPart body_10_leg_l_a;
	private final ModelPart body_10_leg_l_b;
	private final ModelPart body_11;
	private final ModelPart body_11_arm_r;
	private final ModelPart body_11_arm_r_a;
	private final ModelPart body_11_arm_r_b;
	private final ModelPart body_11_leg_r;
	private final ModelPart body_11_leg_r_a;
	private final ModelPart body_11_leg_r_b;
	private final ModelPart body_11_arm_l;
	private final ModelPart body_11_arm_l_a;
	private final ModelPart body_11_arm_l_b;
	private final ModelPart body_11_leg_l;
	private final ModelPart body_11_leg_l_a;
	private final ModelPart body_11_leg_l_b;
	private final ModelPart body_12;
	private final ModelPart body_12_arm_r;
	private final ModelPart body_12_arm_r_a;
	private final ModelPart body_12_arm_r_b;
	private final ModelPart body_12_leg_r;
	private final ModelPart body_12_leg_r_a;
	private final ModelPart body_12_leg_r_b;
	private final ModelPart body_12_arm_l;
	private final ModelPart body_12_arm_l_a;
	private final ModelPart body_12_arm_l_b;
	private final ModelPart body_12_leg_l;
	private final ModelPart body_12_leg_l_a;
	private final ModelPart body_12_leg_l_b;
	private final ModelPart body_13;
	private final ModelPart body_13_arm_r;
	private final ModelPart body_13_arm_r_a;
	private final ModelPart body_13_arm_r_b;
	private final ModelPart body_13_leg_r;
	private final ModelPart body_13_leg_r_a;
	private final ModelPart body_13_leg_r_b;
	private final ModelPart body_13_arm_l;
	private final ModelPart body_13_arm_l_a;
	private final ModelPart body_13_arm_l_b;
	private final ModelPart body_13_leg_l;
	private final ModelPart body_13_leg_l_a;
	private final ModelPart body_13_leg_l_b;
	private final ModelPart body_14;
	private final ModelPart body_14_tendril_1;
	private final ModelPart body_14_tendril_2;
	private final ModelPart body_14_arm_r;
	private final ModelPart body_14_arm_r_a;
	private final ModelPart body_14_arm_r_b;
	private final ModelPart body_14_leg_r;
	private final ModelPart body_14_leg_r_a;
	private final ModelPart body_14_leg_r_b;
	private final ModelPart body_14_arm_l;
	private final ModelPart body_14_arm_l_a;
	private final ModelPart body_14_arm_l_b;
	private final ModelPart body_14_leg_l;
	private final ModelPart body_14_leg_l_a;
	private final ModelPart body_14_leg_l_b;

	public TsuchikorobiModel(ModelPart root) {
		this.root = root;
		this.ball = root.getChild("ball");
		this.head_1 = this.ball.getChild("head_1");
		this.jaw_1 = this.head_1.getChild("jaw_1");
		this.head_2 = this.ball.getChild("head_2");
		this.jaw_2 = this.head_2.getChild("jaw_2");
		this.head_3 = this.ball.getChild("head_3");
		this.jaw_3 = this.head_3.getChild("jaw_3");
		this.head_4 = this.ball.getChild("head_4");
		this.jaw_4 = this.head_4.getChild("jaw_4");
		this.head_5 = this.ball.getChild("head_5");
		this.jaw_5 = this.head_5.getChild("jaw_5");
		this.head_6 = this.ball.getChild("head_6");
		this.jaw_6 = this.head_6.getChild("jaw_6");
		this.head_7 = this.ball.getChild("head_7");
		this.jaw_7 = this.head_7.getChild("jaw_7");
		this.head_8 = this.ball.getChild("head_8");
		this.jaw_8 = this.head_8.getChild("jaw_8");
		this.head_9 = this.ball.getChild("head_9");
		this.jaw_9 = this.head_9.getChild("jaw_9");
		this.head_10 = this.ball.getChild("head_10");
		this.jaw_10 = this.head_10.getChild("jaw_10");
		this.head_11 = this.ball.getChild("head_11");
		this.jaw_11 = this.head_11.getChild("jaw_11");
		this.head_12 = this.ball.getChild("head_12");
		this.jaw_12 = this.head_12.getChild("jaw_12");
		this.head_13 = this.ball.getChild("head_13");
		this.jaw_13 = this.head_13.getChild("jaw_13");
		this.head_14 = this.ball.getChild("head_14");
		this.jaw_14 = this.head_14.getChild("jaw_14");
		this.body_1 = this.ball.getChild("body_1");
		this.body_1_arm_r = this.body_1.getChild("body_1_arm_r");
		this.body_1_arm_r_a = this.body_1_arm_r.getChild("body_1_arm_r_a");
		this.body_1_arm_r_b = this.body_1_arm_r_a.getChild("body_1_arm_r_b");
		this.body_1_leg_r = this.body_1.getChild("body_1_leg_r");
		this.body_1_leg_r_a = this.body_1_leg_r.getChild("body_1_leg_r_a");
		this.body_1_leg_r_b = this.body_1_leg_r_a.getChild("body_1_leg_r_b");
		this.body_1_arm_l = this.body_1.getChild("body_1_arm_l");
		this.body_1_arm_l_a = this.body_1_arm_l.getChild("body_1_arm_l_a");
		this.body_1_arm_l_b = this.body_1_arm_l_a.getChild("body_1_arm_l_b");
		this.body_1_leg_l = this.body_1.getChild("body_1_leg_l");
		this.body_1_leg_l_a = this.body_1_leg_l.getChild("body_1_leg_l_a");
		this.body_1_leg_l_b = this.body_1_leg_l_a.getChild("body_1_leg_l_b");
		this.body_2 = this.ball.getChild("body_2");
		this.body_2_tendril_1 = this.body_2.getChild("body_2_tendril_1");
		this.body_2_tendril_2 = this.body_2_tendril_1.getChild("body_2_tendril_2");
		this.body_2_arm_r = this.body_2.getChild("body_2_arm_r");
		this.body_2_arm_r_a = this.body_2_arm_r.getChild("body_2_arm_r_a");
		this.body_2_arm_r_b = this.body_2_arm_r_a.getChild("body_2_arm_r_b");
		this.body_2_leg_r = this.body_2.getChild("body_2_leg_r");
		this.body_2_leg_r_a = this.body_2_leg_r.getChild("body_2_leg_r_a");
		this.body_2_leg_r_b = this.body_2_leg_r_a.getChild("body_2_leg_r_b");
		this.body_2_arm_l = this.body_2.getChild("body_2_arm_l");
		this.body_2_arm_l_a = this.body_2_arm_l.getChild("body_2_arm_l_a");
		this.body_2_arm_l_b = this.body_2_arm_l_a.getChild("body_2_arm_l_b");
		this.body_2_leg_l = this.body_2.getChild("body_2_leg_l");
		this.body_2_leg_l_a = this.body_2_leg_l.getChild("body_2_leg_l_a");
		this.body_2_leg_l_b = this.body_2_leg_l_a.getChild("body_2_leg_l_b");
		this.body_3 = this.ball.getChild("body_3");
		this.body_3_arm_r = this.body_3.getChild("body_3_arm_r");
		this.body_3_arm_r_a = this.body_3_arm_r.getChild("body_3_arm_r_a");
		this.body_3_arm_r_b = this.body_3_arm_r_a.getChild("body_3_arm_r_b");
		this.body_3_leg_r = this.body_3.getChild("body_3_leg_r");
		this.body_3_leg_r_a = this.body_3_leg_r.getChild("body_3_leg_r_a");
		this.body_3_leg_r_b = this.body_3_leg_r_a.getChild("body_3_leg_r_b");
		this.body_3_arm_l = this.body_3.getChild("body_3_arm_l");
		this.body_3_arm_l_a = this.body_3_arm_l.getChild("body_3_arm_l_a");
		this.body_3_arm_l_b = this.body_3_arm_l_a.getChild("body_3_arm_l_b");
		this.body_3_leg_l = this.body_3.getChild("body_3_leg_l");
		this.body_3_leg_l_a = this.body_3_leg_l.getChild("body_3_leg_l_a");
		this.body_3_leg_l_b = this.body_3_leg_l_a.getChild("body_3_leg_l_b");
		this.body_4 = this.ball.getChild("body_4");
		this.body_4_arm_r = this.body_4.getChild("body_4_arm_r");
		this.body_4_arm_r_a = this.body_4_arm_r.getChild("body_4_arm_r_a");
		this.body_4_arm_r_b = this.body_4_arm_r_a.getChild("body_4_arm_r_b");
		this.body_4_leg_r = this.body_4.getChild("body_4_leg_r");
		this.body_4_leg_r_a = this.body_4_leg_r.getChild("body_4_leg_r_a");
		this.body_4_leg_r_b = this.body_4_leg_r_a.getChild("body_4_leg_r_b");
		this.body_4_arm_l = this.body_4.getChild("body_4_arm_l");
		this.body_4_arm_l_a = this.body_4_arm_l.getChild("body_4_arm_l_a");
		this.body_4_arm_l_b = this.body_4_arm_l_a.getChild("body_4_arm_l_b");
		this.body_4_leg_l = this.body_4.getChild("body_4_leg_l");
		this.body_4_leg_l_a = this.body_4_leg_l.getChild("body_4_leg_l_a");
		this.body_4_leg_l_b = this.body_4_leg_l_a.getChild("body_4_leg_l_b");
		this.body_5 = this.ball.getChild("body_5");
		this.body_5_arm_r = this.body_5.getChild("body_5_arm_r");
		this.body_5_arm_r_a = this.body_5_arm_r.getChild("body_5_arm_r_a");
		this.body_5_arm_r_b = this.body_5_arm_r_a.getChild("body_5_arm_r_b");
		this.body_5_leg_r = this.body_5.getChild("body_5_leg_r");
		this.body_5_leg_r_a = this.body_5_leg_r.getChild("body_5_leg_r_a");
		this.body_5_leg_r_b = this.body_5_leg_r_a.getChild("body_5_leg_r_b");
		this.body_5_arm_l = this.body_5.getChild("body_5_arm_l");
		this.body_5_arm_l_a = this.body_5_arm_l.getChild("body_5_arm_l_a");
		this.body_5_arm_l_b = this.body_5_arm_l_a.getChild("body_5_arm_l_b");
		this.body_5_leg_l = this.body_5.getChild("body_5_leg_l");
		this.body_5_leg_l_a = this.body_5_leg_l.getChild("body_5_leg_l_a");
		this.body_5_leg_l_b = this.body_5_leg_l_a.getChild("body_5_leg_l_b");
		this.body_6 = this.ball.getChild("body_6");
		this.body_6_tendril_1 = this.body_6.getChild("body_6_tendril_1");
		this.body_6_tendril_2 = this.body_6_tendril_1.getChild("body_6_tendril_2");
		this.body_6_arm_r = this.body_6.getChild("body_6_arm_r");
		this.body_6_arm_r_a = this.body_6_arm_r.getChild("body_6_arm_r_a");
		this.body_6_arm_r_b = this.body_6_arm_r_a.getChild("body_6_arm_r_b");
		this.body_6_leg_r = this.body_6.getChild("body_6_leg_r");
		this.body_6_leg_r_a = this.body_6_leg_r.getChild("body_6_leg_r_a");
		this.body_6_leg_r_b = this.body_6_leg_r_a.getChild("body_6_leg_r_b");
		this.body_6_arm_l = this.body_6.getChild("body_6_arm_l");
		this.body_6_arm_l_a = this.body_6_arm_l.getChild("body_6_arm_l_a");
		this.body_6_arm_l_b = this.body_6_arm_l_a.getChild("body_6_arm_l_b");
		this.body_6_leg_l = this.body_6.getChild("body_6_leg_l");
		this.body_6_leg_l_a = this.body_6_leg_l.getChild("body_6_leg_l_a");
		this.body_6_leg_l_b = this.body_6_leg_l_a.getChild("body_6_leg_l_b");
		this.body_7 = this.ball.getChild("body_7");
		this.body_7_arm_r = this.body_7.getChild("body_7_arm_r");
		this.body_7_arm_r_a = this.body_7_arm_r.getChild("body_7_arm_r_a");
		this.body_7_arm_r_b = this.body_7_arm_r_a.getChild("body_7_arm_r_b");
		this.body_7_leg_r = this.body_7.getChild("body_7_leg_r");
		this.body_7_leg_r_a = this.body_7_leg_r.getChild("body_7_leg_r_a");
		this.body_7_leg_r_b = this.body_7_leg_r_a.getChild("body_7_leg_r_b");
		this.body_7_arm_l = this.body_7.getChild("body_7_arm_l");
		this.body_7_arm_l_a = this.body_7_arm_l.getChild("body_7_arm_l_a");
		this.body_7_arm_l_b = this.body_7_arm_l_a.getChild("body_7_arm_l_b");
		this.body_7_leg_l = this.body_7.getChild("body_7_leg_l");
		this.body_7_leg_l_a = this.body_7_leg_l.getChild("body_7_leg_l_a");
		this.body_7_leg_l_b = this.body_7_leg_l_a.getChild("body_7_leg_l_b");
		this.body_8 = this.ball.getChild("body_8");
		this.body_8_arm_r = this.body_8.getChild("body_8_arm_r");
		this.body_8_arm_r_a = this.body_8_arm_r.getChild("body_8_arm_r_a");
		this.body_8_arm_r_b = this.body_8_arm_r_a.getChild("body_8_arm_r_b");
		this.body_8_leg_r = this.body_8.getChild("body_8_leg_r");
		this.body_8_leg_r_a = this.body_8_leg_r.getChild("body_8_leg_r_a");
		this.body_8_leg_r_b = this.body_8_leg_r_a.getChild("body_8_leg_r_b");
		this.body_8_arm_l = this.body_8.getChild("body_8_arm_l");
		this.body_8_arm_l_a = this.body_8_arm_l.getChild("body_8_arm_l_a");
		this.body_8_arm_l_b = this.body_8_arm_l_a.getChild("body_8_arm_l_b");
		this.body_8_leg_l = this.body_8.getChild("body_8_leg_l");
		this.body_8_leg_l_a = this.body_8_leg_l.getChild("body_8_leg_l_a");
		this.body_8_leg_l_b = this.body_8_leg_l_a.getChild("body_8_leg_l_b");
		this.body_9 = this.ball.getChild("body_9");
		this.body_9_arm_r = this.body_9.getChild("body_9_arm_r");
		this.body_9_arm_r_a = this.body_9_arm_r.getChild("body_9_arm_r_a");
		this.body_9_arm_r_b = this.body_9_arm_r_a.getChild("body_9_arm_r_b");
		this.body_9_leg_r = this.body_9.getChild("body_9_leg_r");
		this.body_9_leg_r_a = this.body_9_leg_r.getChild("body_9_leg_r_a");
		this.body_9_leg_r_b = this.body_9_leg_r_a.getChild("body_9_leg_r_b");
		this.body_9_arm_l = this.body_9.getChild("body_9_arm_l");
		this.body_9_arm_l_a = this.body_9_arm_l.getChild("body_9_arm_l_a");
		this.body_9_arm_l_b = this.body_9_arm_l_a.getChild("body_9_arm_l_b");
		this.body_9_leg_l = this.body_9.getChild("body_9_leg_l");
		this.body_9_leg_l_a = this.body_9_leg_l.getChild("body_9_leg_l_a");
		this.body_9_leg_l_b = this.body_9_leg_l_a.getChild("body_9_leg_l_b");
		this.body_10 = this.ball.getChild("body_10");
		this.body_10_tendril_1 = this.body_10.getChild("body_10_tendril_1");
		this.body_10_tendril_2 = this.body_10_tendril_1.getChild("body_10_tendril_2");
		this.body_10_arm_r = this.body_10.getChild("body_10_arm_r");
		this.body_10_arm_r_a = this.body_10_arm_r.getChild("body_10_arm_r_a");
		this.body_10_arm_r_b = this.body_10_arm_r_a.getChild("body_10_arm_r_b");
		this.body_10_leg_r = this.body_10.getChild("body_10_leg_r");
		this.body_10_leg_r_a = this.body_10_leg_r.getChild("body_10_leg_r_a");
		this.body_10_leg_r_b = this.body_10_leg_r_a.getChild("body_10_leg_r_b");
		this.body_10_arm_l = this.body_10.getChild("body_10_arm_l");
		this.body_10_arm_l_a = this.body_10_arm_l.getChild("body_10_arm_l_a");
		this.body_10_arm_l_b = this.body_10_arm_l_a.getChild("body_10_arm_l_b");
		this.body_10_leg_l = this.body_10.getChild("body_10_leg_l");
		this.body_10_leg_l_a = this.body_10_leg_l.getChild("body_10_leg_l_a");
		this.body_10_leg_l_b = this.body_10_leg_l_a.getChild("body_10_leg_l_b");
		this.body_11 = this.ball.getChild("body_11");
		this.body_11_arm_r = this.body_11.getChild("body_11_arm_r");
		this.body_11_arm_r_a = this.body_11_arm_r.getChild("body_11_arm_r_a");
		this.body_11_arm_r_b = this.body_11_arm_r_a.getChild("body_11_arm_r_b");
		this.body_11_leg_r = this.body_11.getChild("body_11_leg_r");
		this.body_11_leg_r_a = this.body_11_leg_r.getChild("body_11_leg_r_a");
		this.body_11_leg_r_b = this.body_11_leg_r_a.getChild("body_11_leg_r_b");
		this.body_11_arm_l = this.body_11.getChild("body_11_arm_l");
		this.body_11_arm_l_a = this.body_11_arm_l.getChild("body_11_arm_l_a");
		this.body_11_arm_l_b = this.body_11_arm_l_a.getChild("body_11_arm_l_b");
		this.body_11_leg_l = this.body_11.getChild("body_11_leg_l");
		this.body_11_leg_l_a = this.body_11_leg_l.getChild("body_11_leg_l_a");
		this.body_11_leg_l_b = this.body_11_leg_l_a.getChild("body_11_leg_l_b");
		this.body_12 = this.ball.getChild("body_12");
		this.body_12_arm_r = this.body_12.getChild("body_12_arm_r");
		this.body_12_arm_r_a = this.body_12_arm_r.getChild("body_12_arm_r_a");
		this.body_12_arm_r_b = this.body_12_arm_r_a.getChild("body_12_arm_r_b");
		this.body_12_leg_r = this.body_12.getChild("body_12_leg_r");
		this.body_12_leg_r_a = this.body_12_leg_r.getChild("body_12_leg_r_a");
		this.body_12_leg_r_b = this.body_12_leg_r_a.getChild("body_12_leg_r_b");
		this.body_12_arm_l = this.body_12.getChild("body_12_arm_l");
		this.body_12_arm_l_a = this.body_12_arm_l.getChild("body_12_arm_l_a");
		this.body_12_arm_l_b = this.body_12_arm_l_a.getChild("body_12_arm_l_b");
		this.body_12_leg_l = this.body_12.getChild("body_12_leg_l");
		this.body_12_leg_l_a = this.body_12_leg_l.getChild("body_12_leg_l_a");
		this.body_12_leg_l_b = this.body_12_leg_l_a.getChild("body_12_leg_l_b");
		this.body_13 = this.ball.getChild("body_13");
		this.body_13_arm_r = this.body_13.getChild("body_13_arm_r");
		this.body_13_arm_r_a = this.body_13_arm_r.getChild("body_13_arm_r_a");
		this.body_13_arm_r_b = this.body_13_arm_r_a.getChild("body_13_arm_r_b");
		this.body_13_leg_r = this.body_13.getChild("body_13_leg_r");
		this.body_13_leg_r_a = this.body_13_leg_r.getChild("body_13_leg_r_a");
		this.body_13_leg_r_b = this.body_13_leg_r_a.getChild("body_13_leg_r_b");
		this.body_13_arm_l = this.body_13.getChild("body_13_arm_l");
		this.body_13_arm_l_a = this.body_13_arm_l.getChild("body_13_arm_l_a");
		this.body_13_arm_l_b = this.body_13_arm_l_a.getChild("body_13_arm_l_b");
		this.body_13_leg_l = this.body_13.getChild("body_13_leg_l");
		this.body_13_leg_l_a = this.body_13_leg_l.getChild("body_13_leg_l_a");
		this.body_13_leg_l_b = this.body_13_leg_l_a.getChild("body_13_leg_l_b");
		this.body_14 = this.ball.getChild("body_14");
		this.body_14_tendril_1 = this.body_14.getChild("body_14_tendril_1");
		this.body_14_tendril_2 = this.body_14_tendril_1.getChild("body_14_tendril_2");
		this.body_14_arm_r = this.body_14.getChild("body_14_arm_r");
		this.body_14_arm_r_a = this.body_14_arm_r.getChild("body_14_arm_r_a");
		this.body_14_arm_r_b = this.body_14_arm_r_a.getChild("body_14_arm_r_b");
		this.body_14_leg_r = this.body_14.getChild("body_14_leg_r");
		this.body_14_leg_r_a = this.body_14_leg_r.getChild("body_14_leg_r_a");
		this.body_14_leg_r_b = this.body_14_leg_r_a.getChild("body_14_leg_r_b");
		this.body_14_arm_l = this.body_14.getChild("body_14_arm_l");
		this.body_14_arm_l_a = this.body_14_arm_l.getChild("body_14_arm_l_a");
		this.body_14_arm_l_b = this.body_14_arm_l_a.getChild("body_14_arm_l_b");
		this.body_14_leg_l = this.body_14.getChild("body_14_leg_l");
		this.body_14_leg_l_a = this.body_14_leg_l.getChild("body_14_leg_l_a");
		this.body_14_leg_l_b = this.body_14_leg_l_a.getChild("body_14_leg_l_b");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition ball = partdefinition.addOrReplaceChild("ball", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-7F, -7F, -7F, 14F, 14F, 14F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -4F, 0F, 0F, 0F, 0F));
		PartDefinition head_1 = ball.addOrReplaceChild("head_1", CubeListBuilder.create()
				.texOffs(56, 0).addBox(-3.5F, -3.5F, -1F, 7F, 7F, 6F, new CubeDeformation(0F))
				.texOffs(174, 132).addBox(1.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(178, 132).addBox(0.5F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(182, 132).addBox(-0.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(186, 132).addBox(-1.7F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(190, 132).addBox(-2.8F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -6.5F, 0F, 1.5708F, 0F, 0F));
		PartDefinition jaw_1 = head_1.addOrReplaceChild("jaw_1", CubeListBuilder.create()
				.texOffs(68, 119).addBox(-3F, -0.5F, -1F, 6F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(194, 132).addBox(1.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(198, 132).addBox(0.5F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(202, 132).addBox(-0.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(206, 132).addBox(-1.7F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(210, 132).addBox(-2.8F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2.5F, 4.5F, 0F, 0F, 0F));
		PartDefinition head_2 = ball.addOrReplaceChild("head_2", CubeListBuilder.create()
				.texOffs(82, 0).addBox(-3.5F, -3.5F, -1F, 7F, 7F, 6F, new CubeDeformation(0F))
				.texOffs(214, 132).addBox(1.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(218, 132).addBox(0.5F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(222, 132).addBox(-0.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(226, 132).addBox(-1.7F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(230, 132).addBox(-2.8F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 6.5F, 0F, 1.5708F, 0F, 3.1416F));
		PartDefinition jaw_2 = head_2.addOrReplaceChild("jaw_2", CubeListBuilder.create()
				.texOffs(84, 119).addBox(-3F, -0.5F, -1F, 6F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(234, 132).addBox(1.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(238, 132).addBox(0.5F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(242, 132).addBox(-0.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(246, 132).addBox(-1.7F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(250, 132).addBox(-2.8F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2.5F, 4.5F, 0F, 0F, 0F));
		PartDefinition head_3 = ball.addOrReplaceChild("head_3", CubeListBuilder.create()
				.texOffs(108, 0).addBox(-3.5F, -3.5F, -1F, 7F, 7F, 6F, new CubeDeformation(0F))
				.texOffs(0, 136).addBox(1.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(4, 136).addBox(0.5F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(8, 136).addBox(-0.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(12, 136).addBox(-1.7F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(16, 136).addBox(-2.8F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-6.5F, 0F, 0F, 0F, -1.5708F, 0F));
		PartDefinition jaw_3 = head_3.addOrReplaceChild("jaw_3", CubeListBuilder.create()
				.texOffs(100, 119).addBox(-3F, -0.5F, -1F, 6F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(20, 136).addBox(1.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(24, 136).addBox(0.5F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(28, 136).addBox(-0.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(32, 136).addBox(-1.7F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(36, 136).addBox(-2.8F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2.5F, 4.5F, 0F, 0F, 0F));
		PartDefinition head_4 = ball.addOrReplaceChild("head_4", CubeListBuilder.create()
				.texOffs(134, 0).addBox(-3.5F, -3.5F, -1F, 7F, 7F, 6F, new CubeDeformation(0F))
				.texOffs(40, 136).addBox(1.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(44, 136).addBox(0.5F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(48, 136).addBox(-0.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(52, 136).addBox(-1.7F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(56, 136).addBox(-2.8F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(6.5F, 0F, 0F, 0F, 1.5708F, 0F));
		PartDefinition jaw_4 = head_4.addOrReplaceChild("jaw_4", CubeListBuilder.create()
				.texOffs(116, 119).addBox(-3F, -0.5F, -1F, 6F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(60, 136).addBox(1.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(64, 136).addBox(0.5F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(68, 136).addBox(-0.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(72, 136).addBox(-1.7F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(76, 136).addBox(-2.8F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2.5F, 4.5F, 0F, 0F, 0F));
		PartDefinition head_5 = ball.addOrReplaceChild("head_5", CubeListBuilder.create()
				.texOffs(160, 0).addBox(-3.5F, -3.5F, -1F, 7F, 7F, 6F, new CubeDeformation(0F))
				.texOffs(80, 136).addBox(1.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(84, 136).addBox(0.5F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(88, 136).addBox(-0.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(92, 136).addBox(-1.7F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(96, 136).addBox(-2.8F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, -6.5F, -3.1416F, 0F, 3.1416F));
		PartDefinition jaw_5 = head_5.addOrReplaceChild("jaw_5", CubeListBuilder.create()
				.texOffs(132, 119).addBox(-3F, -0.5F, -1F, 6F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(100, 136).addBox(1.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(104, 136).addBox(0.5F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(108, 136).addBox(-0.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(112, 136).addBox(-1.7F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(116, 136).addBox(-2.8F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2.5F, 4.5F, 0F, 0F, 0F));
		PartDefinition head_6 = ball.addOrReplaceChild("head_6", CubeListBuilder.create()
				.texOffs(186, 0).addBox(-3.5F, -3.5F, -1F, 7F, 7F, 6F, new CubeDeformation(0F))
				.texOffs(120, 136).addBox(1.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(124, 136).addBox(0.5F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(128, 136).addBox(-0.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(132, 136).addBox(-1.7F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(136, 136).addBox(-2.8F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.5F, 0F, 0F, 0F));
		PartDefinition jaw_6 = head_6.addOrReplaceChild("jaw_6", CubeListBuilder.create()
				.texOffs(148, 119).addBox(-3F, -0.5F, -1F, 6F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(140, 136).addBox(1.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(144, 136).addBox(0.5F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(148, 136).addBox(-0.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(152, 136).addBox(-1.7F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(156, 136).addBox(-2.8F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2.5F, 4.5F, 0F, 0F, 0F));
		PartDefinition head_7 = ball.addOrReplaceChild("head_7", CubeListBuilder.create()
				.texOffs(212, 0).addBox(-3.5F, -3.5F, -1F, 7F, 7F, 6F, new CubeDeformation(0F))
				.texOffs(160, 136).addBox(1.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(164, 136).addBox(0.5F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(168, 136).addBox(-0.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(172, 136).addBox(-1.7F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(176, 136).addBox(-2.8F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-3.7528F, -3.7528F, 3.7528F, 0.6155F, -0.7854F, 0F));
		PartDefinition jaw_7 = head_7.addOrReplaceChild("jaw_7", CubeListBuilder.create()
				.texOffs(164, 119).addBox(-3F, -0.5F, -1F, 6F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(180, 136).addBox(1.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(184, 136).addBox(0.5F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(188, 136).addBox(-0.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(192, 136).addBox(-1.7F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(196, 136).addBox(-2.8F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2.5F, 4.5F, 0F, 0F, 0F));
		PartDefinition head_8 = ball.addOrReplaceChild("head_8", CubeListBuilder.create()
				.texOffs(0, 28).addBox(-3.5F, -3.5F, -1F, 7F, 7F, 6F, new CubeDeformation(0F))
				.texOffs(200, 136).addBox(1.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(204, 136).addBox(0.5F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(208, 136).addBox(-0.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(212, 136).addBox(-1.7F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(216, 136).addBox(-2.8F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-3.7528F, -3.7528F, -3.7528F, -2.5261F, -0.7854F, 3.1416F));
		PartDefinition jaw_8 = head_8.addOrReplaceChild("jaw_8", CubeListBuilder.create()
				.texOffs(180, 119).addBox(-3F, -0.5F, -1F, 6F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(220, 136).addBox(1.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(224, 136).addBox(0.5F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(228, 136).addBox(-0.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(232, 136).addBox(-1.7F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(236, 136).addBox(-2.8F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2.5F, 4.5F, 0F, 0F, 0F));
		PartDefinition head_9 = ball.addOrReplaceChild("head_9", CubeListBuilder.create()
				.texOffs(26, 28).addBox(-3.5F, -3.5F, -1F, 7F, 7F, 6F, new CubeDeformation(0F))
				.texOffs(240, 136).addBox(1.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(244, 136).addBox(0.5F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(248, 136).addBox(-0.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(252, 136).addBox(-1.7F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(0, 138).addBox(-2.8F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-3.7528F, 3.7528F, 3.7528F, -0.6155F, -0.7854F, 0F));
		PartDefinition jaw_9 = head_9.addOrReplaceChild("jaw_9", CubeListBuilder.create()
				.texOffs(196, 119).addBox(-3F, -0.5F, -1F, 6F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(4, 138).addBox(1.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(8, 138).addBox(0.5F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(12, 138).addBox(-0.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(16, 138).addBox(-1.7F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(20, 138).addBox(-2.8F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2.5F, 4.5F, 0F, 0F, 0F));
		PartDefinition head_10 = ball.addOrReplaceChild("head_10", CubeListBuilder.create()
				.texOffs(52, 28).addBox(-3.5F, -3.5F, -1F, 7F, 7F, 6F, new CubeDeformation(0F))
				.texOffs(24, 138).addBox(1.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(28, 138).addBox(0.5F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(32, 138).addBox(-0.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(36, 138).addBox(-1.7F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(40, 138).addBox(-2.8F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-3.7528F, 3.7528F, -3.7528F, 2.5261F, -0.7854F, 3.1416F));
		PartDefinition jaw_10 = head_10.addOrReplaceChild("jaw_10", CubeListBuilder.create()
				.texOffs(212, 119).addBox(-3F, -0.5F, -1F, 6F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(44, 138).addBox(1.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(48, 138).addBox(0.5F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(52, 138).addBox(-0.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(56, 138).addBox(-1.7F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(60, 138).addBox(-2.8F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2.5F, 4.5F, 0F, 0F, 0F));
		PartDefinition head_11 = ball.addOrReplaceChild("head_11", CubeListBuilder.create()
				.texOffs(78, 28).addBox(-3.5F, -3.5F, -1F, 7F, 7F, 6F, new CubeDeformation(0F))
				.texOffs(64, 138).addBox(1.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(68, 138).addBox(0.5F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(72, 138).addBox(-0.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(76, 138).addBox(-1.7F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(80, 138).addBox(-2.8F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3.7528F, -3.7528F, 3.7528F, 0.6155F, 0.7854F, 0F));
		PartDefinition jaw_11 = head_11.addOrReplaceChild("jaw_11", CubeListBuilder.create()
				.texOffs(228, 119).addBox(-3F, -0.5F, -1F, 6F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(84, 138).addBox(1.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(88, 138).addBox(0.5F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(92, 138).addBox(-0.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(96, 138).addBox(-1.7F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(100, 138).addBox(-2.8F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2.5F, 4.5F, 0F, 0F, 0F));
		PartDefinition head_12 = ball.addOrReplaceChild("head_12", CubeListBuilder.create()
				.texOffs(104, 28).addBox(-3.5F, -3.5F, -1F, 7F, 7F, 6F, new CubeDeformation(0F))
				.texOffs(104, 138).addBox(1.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(108, 138).addBox(0.5F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(112, 138).addBox(-0.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(116, 138).addBox(-1.7F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(120, 138).addBox(-2.8F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3.7528F, -3.7528F, -3.7528F, -2.5261F, 0.7854F, 3.1416F));
		PartDefinition jaw_12 = head_12.addOrReplaceChild("jaw_12", CubeListBuilder.create()
				.texOffs(0, 124).addBox(-3F, -0.5F, -1F, 6F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(124, 138).addBox(1.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(128, 138).addBox(0.5F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(132, 138).addBox(-0.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(136, 138).addBox(-1.7F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(140, 138).addBox(-2.8F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2.5F, 4.5F, 0F, 0F, 0F));
		PartDefinition head_13 = ball.addOrReplaceChild("head_13", CubeListBuilder.create()
				.texOffs(130, 28).addBox(-3.5F, -3.5F, -1F, 7F, 7F, 6F, new CubeDeformation(0F))
				.texOffs(144, 138).addBox(1.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(148, 138).addBox(0.5F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(152, 138).addBox(-0.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(156, 138).addBox(-1.7F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(160, 138).addBox(-2.8F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3.7528F, 3.7528F, 3.7528F, -0.6155F, 0.7854F, 0F));
		PartDefinition jaw_13 = head_13.addOrReplaceChild("jaw_13", CubeListBuilder.create()
				.texOffs(16, 124).addBox(-3F, -0.5F, -1F, 6F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(164, 138).addBox(1.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(168, 138).addBox(0.5F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(172, 138).addBox(-0.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(176, 138).addBox(-1.7F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(180, 138).addBox(-2.8F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2.5F, 4.5F, 0F, 0F, 0F));
		PartDefinition head_14 = ball.addOrReplaceChild("head_14", CubeListBuilder.create()
				.texOffs(156, 28).addBox(-3.5F, -3.5F, -1F, 7F, 7F, 6F, new CubeDeformation(0F))
				.texOffs(184, 138).addBox(1.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(188, 138).addBox(0.5F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(192, 138).addBox(-0.6F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(196, 138).addBox(-1.7F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(200, 138).addBox(-2.8F, 1.6F, 4.2F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3.7528F, 3.7528F, -3.7528F, 2.5261F, 0.7854F, 3.1416F));
		PartDefinition jaw_14 = head_14.addOrReplaceChild("jaw_14", CubeListBuilder.create()
				.texOffs(32, 124).addBox(-3F, -0.5F, -1F, 6F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(204, 138).addBox(1.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(208, 138).addBox(0.5F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(212, 138).addBox(-0.6F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(216, 138).addBox(-1.7F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(220, 138).addBox(-2.8F, -1.3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2.5F, 4.5F, 0F, 0F, 0F));
		PartDefinition body_1 = ball.addOrReplaceChild("body_1", CubeListBuilder.create()
				.texOffs(24, 50).addBox(-3.5F, -2F, 0F, 7F, 4F, 4F, new CubeDeformation(0F))
				.texOffs(182, 28).addBox(-3F, -1.25F, 4.5F, 6F, 3F, 6F, new CubeDeformation(0F))
				.texOffs(48, 124).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(14, 112).addBox(-2F, -2.6F, 1F, 4F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(134, 132).addBox(-2.5F, -3.2F, 2F, 2F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.531F, -8.1937F, -3.394F, 1.9583F, 0.0651F, -0.1582F));
		PartDefinition body_1_arm_r = body_1.addOrReplaceChild("body_1_arm_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_1_arm_r_a = body_1_arm_r.addOrReplaceChild("body_1_arm_r_a", CubeListBuilder.create()
				.texOffs(46, 50).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, -0.8797F, 0.3442F, 1.843F));
		PartDefinition body_1_arm_r_b = body_1_arm_r_a.addOrReplaceChild("body_1_arm_r_b", CubeListBuilder.create()
				.texOffs(62, 50).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(58, 124).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_1_leg_r = body_1.addOrReplaceChild("body_1_leg_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_1_leg_r_a = body_1_leg_r.addOrReplaceChild("body_1_leg_r_a", CubeListBuilder.create()
				.texOffs(172, 83).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.7519F));
		PartDefinition body_1_leg_r_b = body_1_leg_r_a.addOrReplaceChild("body_1_leg_r_b", CubeListBuilder.create()
				.texOffs(186, 83).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(66, 124).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition body_1_arm_l = body_1.addOrReplaceChild("body_1_arm_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_1_arm_l_a = body_1_arm_l.addOrReplaceChild("body_1_arm_l_a", CubeListBuilder.create()
				.texOffs(200, 83).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, -0.8514F, -0.4262F, -1.9182F));
		PartDefinition body_1_arm_l_b = body_1_arm_l_a.addOrReplaceChild("body_1_arm_l_b", CubeListBuilder.create()
				.texOffs(78, 50).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(74, 124).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_1_leg_l = body_1.addOrReplaceChild("body_1_leg_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_1_leg_l_a = body_1_leg_l.addOrReplaceChild("body_1_leg_l_a", CubeListBuilder.create()
				.texOffs(214, 83).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.7519F));
		PartDefinition body_1_leg_l_b = body_1_leg_l_a.addOrReplaceChild("body_1_leg_l_b", CubeListBuilder.create()
				.texOffs(228, 83).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(82, 124).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition body_2 = ball.addOrReplaceChild("body_2", CubeListBuilder.create()
				.texOffs(94, 50).addBox(-3.5F, -2F, 0F, 7F, 4F, 4F, new CubeDeformation(0F))
				.texOffs(206, 28).addBox(-3F, -1.25F, 4.5F, 6F, 3F, 6F, new CubeDeformation(0F))
				.texOffs(90, 124).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(30, 112).addBox(-2F, -2.6F, 1F, 4F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.531F, -3.394F, -8.1937F, 2.7437F, -0.1578F, 0.066F));
		PartDefinition body_2_tendril_1 = body_2.addOrReplaceChild("body_2_tendril_1", CubeListBuilder.create()
				.texOffs(46, 112).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1F, 2F, 3F, 0.959F, -0.262F, -2.9618F));
		PartDefinition body_2_tendril_2 = body_2_tendril_1.addOrReplaceChild("body_2_tendril_2", CubeListBuilder.create()
				.texOffs(56, 112).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.6056F, -0.6083F, 0.1811F, -1.028F));
		PartDefinition body_2_arm_r = body_2.addOrReplaceChild("body_2_arm_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_2_arm_r_a = body_2_arm_r.addOrReplaceChild("body_2_arm_r_a", CubeListBuilder.create()
				.texOffs(116, 50).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, -0.3496F, 0.8781F, 2.6991F));
		PartDefinition body_2_arm_r_b = body_2_arm_r_a.addOrReplaceChild("body_2_arm_r_b", CubeListBuilder.create()
				.texOffs(132, 50).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(100, 124).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_2_leg_r = body_2.addOrReplaceChild("body_2_leg_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_2_leg_r_a = body_2_leg_r.addOrReplaceChild("body_2_leg_r_a", CubeListBuilder.create()
				.texOffs(242, 83).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -3.0712F));
		PartDefinition body_2_leg_r_b = body_2_leg_r_a.addOrReplaceChild("body_2_leg_r_b", CubeListBuilder.create()
				.texOffs(0, 91).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(108, 124).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition body_2_arm_l = body_2.addOrReplaceChild("body_2_arm_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_2_arm_l_a = body_2_arm_l.addOrReplaceChild("body_2_arm_l_a", CubeListBuilder.create()
				.texOffs(148, 50).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, -0.4323F, -0.8489F, -2.5904F));
		PartDefinition body_2_arm_l_b = body_2_arm_l_a.addOrReplaceChild("body_2_arm_l_b", CubeListBuilder.create()
				.texOffs(164, 50).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(116, 124).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_2_leg_l = body_2.addOrReplaceChild("body_2_leg_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_2_leg_l_a = body_2_leg_l.addOrReplaceChild("body_2_leg_l_a", CubeListBuilder.create()
				.texOffs(14, 91).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -3.0712F));
		PartDefinition body_2_leg_l_b = body_2_leg_l_a.addOrReplaceChild("body_2_leg_l_b", CubeListBuilder.create()
				.texOffs(28, 91).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(124, 124).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition body_3 = ball.addOrReplaceChild("body_3", CubeListBuilder.create()
				.texOffs(180, 50).addBox(-3.5F, -2F, 0F, 7F, 4F, 4F, new CubeDeformation(0F))
				.texOffs(230, 28).addBox(-3F, -1.25F, 4.5F, 6F, 3F, 6F, new CubeDeformation(0F))
				.texOffs(132, 124).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(66, 112).addBox(-2F, -2.6F, 1F, 4F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.531F, 3.394F, -8.1937F, -2.7437F, 0.1578F, 0.066F));
		PartDefinition body_3_arm_r = body_3.addOrReplaceChild("body_3_arm_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_3_arm_r_a = body_3_arm_r.addOrReplaceChild("body_3_arm_r_a", CubeListBuilder.create()
				.texOffs(202, 50).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0.4323F, 0.8489F, -2.5904F));
		PartDefinition body_3_arm_r_b = body_3_arm_r_a.addOrReplaceChild("body_3_arm_r_b", CubeListBuilder.create()
				.texOffs(218, 50).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(142, 124).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_3_leg_r = body_3.addOrReplaceChild("body_3_leg_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_3_leg_r_a = body_3_leg_r.addOrReplaceChild("body_3_leg_r_a", CubeListBuilder.create()
				.texOffs(42, 91).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -3.0712F));
		PartDefinition body_3_leg_r_b = body_3_leg_r_a.addOrReplaceChild("body_3_leg_r_b", CubeListBuilder.create()
				.texOffs(56, 91).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(150, 124).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition body_3_arm_l = body_3.addOrReplaceChild("body_3_arm_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_3_arm_l_a = body_3_arm_l.addOrReplaceChild("body_3_arm_l_a", CubeListBuilder.create()
				.texOffs(234, 50).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0.3496F, -0.8781F, 2.6991F));
		PartDefinition body_3_arm_l_b = body_3_arm_l_a.addOrReplaceChild("body_3_arm_l_b", CubeListBuilder.create()
				.texOffs(0, 59).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(158, 124).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_3_leg_l = body_3.addOrReplaceChild("body_3_leg_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_3_leg_l_a = body_3_leg_l.addOrReplaceChild("body_3_leg_l_a", CubeListBuilder.create()
				.texOffs(70, 91).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -3.0712F));
		PartDefinition body_3_leg_l_b = body_3_leg_l_a.addOrReplaceChild("body_3_leg_l_b", CubeListBuilder.create()
				.texOffs(84, 91).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(166, 124).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition body_4 = ball.addOrReplaceChild("body_4", CubeListBuilder.create()
				.texOffs(16, 59).addBox(-3.5F, -2F, 0F, 7F, 4F, 4F, new CubeDeformation(0F))
				.texOffs(0, 41).addBox(-3F, -1.25F, 4.5F, 6F, 3F, 6F, new CubeDeformation(0F))
				.texOffs(174, 124).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(82, 112).addBox(-2F, -2.6F, 1F, 4F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(142, 132).addBox(-2.5F, -3.2F, 2F, 2F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.531F, 8.1937F, -3.394F, -1.9583F, -0.0651F, -0.1582F));
		PartDefinition body_4_arm_r = body_4.addOrReplaceChild("body_4_arm_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_4_arm_r_a = body_4_arm_r.addOrReplaceChild("body_4_arm_r_a", CubeListBuilder.create()
				.texOffs(38, 59).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0.8514F, 0.4262F, -1.9182F));
		PartDefinition body_4_arm_r_b = body_4_arm_r_a.addOrReplaceChild("body_4_arm_r_b", CubeListBuilder.create()
				.texOffs(54, 59).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(184, 124).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_4_leg_r = body_4.addOrReplaceChild("body_4_leg_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_4_leg_r_a = body_4_leg_r.addOrReplaceChild("body_4_leg_r_a", CubeListBuilder.create()
				.texOffs(98, 91).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.7519F));
		PartDefinition body_4_leg_r_b = body_4_leg_r_a.addOrReplaceChild("body_4_leg_r_b", CubeListBuilder.create()
				.texOffs(112, 91).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(192, 124).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition body_4_arm_l = body_4.addOrReplaceChild("body_4_arm_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_4_arm_l_a = body_4_arm_l.addOrReplaceChild("body_4_arm_l_a", CubeListBuilder.create()
				.texOffs(70, 59).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0.8797F, -0.3442F, 1.843F));
		PartDefinition body_4_arm_l_b = body_4_arm_l_a.addOrReplaceChild("body_4_arm_l_b", CubeListBuilder.create()
				.texOffs(86, 59).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(200, 124).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_4_leg_l = body_4.addOrReplaceChild("body_4_leg_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_4_leg_l_a = body_4_leg_l.addOrReplaceChild("body_4_leg_l_a", CubeListBuilder.create()
				.texOffs(126, 91).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.7519F));
		PartDefinition body_4_leg_l_b = body_4_leg_l_a.addOrReplaceChild("body_4_leg_l_b", CubeListBuilder.create()
				.texOffs(140, 91).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(208, 124).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition body_5 = ball.addOrReplaceChild("body_5", CubeListBuilder.create()
				.texOffs(102, 59).addBox(-3.5F, -2F, 0F, 7F, 4F, 4F, new CubeDeformation(0F))
				.texOffs(24, 41).addBox(-3F, -1.25F, 4.5F, 6F, 3F, 6F, new CubeDeformation(0F))
				.texOffs(216, 124).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(98, 112).addBox(-2F, -2.6F, 1F, 4F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.531F, 8.1937F, 3.394F, -1.1833F, -0.0651F, 0.1582F));
		PartDefinition body_5_arm_r = body_5.addOrReplaceChild("body_5_arm_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_5_arm_r_a = body_5_arm_r.addOrReplaceChild("body_5_arm_r_a", CubeListBuilder.create()
				.texOffs(124, 59).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0.8797F, -0.3442F, -1.2986F));
		PartDefinition body_5_arm_r_b = body_5_arm_r_a.addOrReplaceChild("body_5_arm_r_b", CubeListBuilder.create()
				.texOffs(140, 59).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(226, 124).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_5_leg_r = body_5.addOrReplaceChild("body_5_leg_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_5_leg_r_a = body_5_leg_r.addOrReplaceChild("body_5_leg_r_a", CubeListBuilder.create()
				.texOffs(154, 91).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.3897F));
		PartDefinition body_5_leg_r_b = body_5_leg_r_a.addOrReplaceChild("body_5_leg_r_b", CubeListBuilder.create()
				.texOffs(168, 91).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(234, 124).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition body_5_arm_l = body_5.addOrReplaceChild("body_5_arm_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_5_arm_l_a = body_5_arm_l.addOrReplaceChild("body_5_arm_l_a", CubeListBuilder.create()
				.texOffs(156, 59).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0.8514F, 0.4262F, 1.2233F));
		PartDefinition body_5_arm_l_b = body_5_arm_l_a.addOrReplaceChild("body_5_arm_l_b", CubeListBuilder.create()
				.texOffs(172, 59).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(242, 124).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_5_leg_l = body_5.addOrReplaceChild("body_5_leg_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_5_leg_l_a = body_5_leg_l.addOrReplaceChild("body_5_leg_l_a", CubeListBuilder.create()
				.texOffs(182, 91).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.3897F));
		PartDefinition body_5_leg_l_b = body_5_leg_l_a.addOrReplaceChild("body_5_leg_l_b", CubeListBuilder.create()
				.texOffs(196, 91).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(0, 128).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition body_6 = ball.addOrReplaceChild("body_6", CubeListBuilder.create()
				.texOffs(188, 59).addBox(-3.5F, -2F, 0F, 7F, 4F, 4F, new CubeDeformation(0F))
				.texOffs(48, 41).addBox(-3F, -1.25F, 4.5F, 6F, 3F, 6F, new CubeDeformation(0F))
				.texOffs(8, 128).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(114, 112).addBox(-2F, -2.6F, 1F, 4F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.531F, 3.394F, 8.1937F, -0.3979F, 0.1578F, -0.066F));
		PartDefinition body_6_tendril_1 = body_6.addOrReplaceChild("body_6_tendril_1", CubeListBuilder.create()
				.texOffs(130, 112).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1F, 2F, 3F, -0.959F, 0.262F, 0.1798F));
		PartDefinition body_6_tendril_2 = body_6_tendril_1.addOrReplaceChild("body_6_tendril_2", CubeListBuilder.create()
				.texOffs(140, 112).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.6056F, 0.6083F, -0.1811F, -1.028F));
		PartDefinition body_6_arm_r = body_6.addOrReplaceChild("body_6_arm_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_6_arm_r_a = body_6_arm_r.addOrReplaceChild("body_6_arm_r_a", CubeListBuilder.create()
				.texOffs(210, 59).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0.3496F, -0.8781F, -0.4424F));
		PartDefinition body_6_arm_r_b = body_6_arm_r_a.addOrReplaceChild("body_6_arm_r_b", CubeListBuilder.create()
				.texOffs(226, 59).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(18, 128).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_6_leg_r = body_6.addOrReplaceChild("body_6_leg_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_6_leg_r_a = body_6_leg_r.addOrReplaceChild("body_6_leg_r_a", CubeListBuilder.create()
				.texOffs(210, 91).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.0703F));
		PartDefinition body_6_leg_r_b = body_6_leg_r_a.addOrReplaceChild("body_6_leg_r_b", CubeListBuilder.create()
				.texOffs(224, 91).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(26, 128).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition body_6_arm_l = body_6.addOrReplaceChild("body_6_arm_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_6_arm_l_a = body_6_arm_l.addOrReplaceChild("body_6_arm_l_a", CubeListBuilder.create()
				.texOffs(0, 67).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0.4323F, 0.8489F, 0.5512F));
		PartDefinition body_6_arm_l_b = body_6_arm_l_a.addOrReplaceChild("body_6_arm_l_b", CubeListBuilder.create()
				.texOffs(16, 67).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(34, 128).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_6_leg_l = body_6.addOrReplaceChild("body_6_leg_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_6_leg_l_a = body_6_leg_l.addOrReplaceChild("body_6_leg_l_a", CubeListBuilder.create()
				.texOffs(238, 91).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.0703F));
		PartDefinition body_6_leg_l_b = body_6_leg_l_a.addOrReplaceChild("body_6_leg_l_b", CubeListBuilder.create()
				.texOffs(0, 98).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(42, 128).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition body_7 = ball.addOrReplaceChild("body_7", CubeListBuilder.create()
				.texOffs(32, 67).addBox(-3.5F, -2F, 0F, 7F, 4F, 4F, new CubeDeformation(0F))
				.texOffs(72, 41).addBox(-3F, -1.25F, 4.5F, 6F, 3F, 6F, new CubeDeformation(0F))
				.texOffs(50, 128).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(150, 112).addBox(-2F, -2.6F, 1F, 4F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(150, 132).addBox(-2.5F, -3.2F, 2F, 2F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.531F, -3.394F, 8.1937F, 0.3979F, -0.1578F, -0.066F));
		PartDefinition body_7_arm_r = body_7.addOrReplaceChild("body_7_arm_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_7_arm_r_a = body_7_arm_r.addOrReplaceChild("body_7_arm_r_a", CubeListBuilder.create()
				.texOffs(54, 67).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, -0.4323F, -0.8489F, 0.5512F));
		PartDefinition body_7_arm_r_b = body_7_arm_r_a.addOrReplaceChild("body_7_arm_r_b", CubeListBuilder.create()
				.texOffs(70, 67).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(60, 128).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_7_leg_r = body_7.addOrReplaceChild("body_7_leg_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_7_leg_r_a = body_7_leg_r.addOrReplaceChild("body_7_leg_r_a", CubeListBuilder.create()
				.texOffs(14, 98).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.0703F));
		PartDefinition body_7_leg_r_b = body_7_leg_r_a.addOrReplaceChild("body_7_leg_r_b", CubeListBuilder.create()
				.texOffs(28, 98).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(68, 128).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition body_7_arm_l = body_7.addOrReplaceChild("body_7_arm_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_7_arm_l_a = body_7_arm_l.addOrReplaceChild("body_7_arm_l_a", CubeListBuilder.create()
				.texOffs(86, 67).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, -0.3496F, 0.8781F, -0.4424F));
		PartDefinition body_7_arm_l_b = body_7_arm_l_a.addOrReplaceChild("body_7_arm_l_b", CubeListBuilder.create()
				.texOffs(102, 67).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(76, 128).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_7_leg_l = body_7.addOrReplaceChild("body_7_leg_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_7_leg_l_a = body_7_leg_l.addOrReplaceChild("body_7_leg_l_a", CubeListBuilder.create()
				.texOffs(42, 98).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.0703F));
		PartDefinition body_7_leg_l_b = body_7_leg_l_a.addOrReplaceChild("body_7_leg_l_b", CubeListBuilder.create()
				.texOffs(56, 98).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(84, 128).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition body_8 = ball.addOrReplaceChild("body_8", CubeListBuilder.create()
				.texOffs(118, 67).addBox(-3.5F, -2F, 0F, 7F, 4F, 4F, new CubeDeformation(0F))
				.texOffs(96, 41).addBox(-3F, -1.25F, 4.5F, 6F, 3F, 6F, new CubeDeformation(0F))
				.texOffs(92, 128).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(166, 112).addBox(-2F, -2.6F, 1F, 4F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.531F, -8.1937F, 3.394F, 1.1833F, 0.0651F, 0.1582F));
		PartDefinition body_8_arm_r = body_8.addOrReplaceChild("body_8_arm_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_8_arm_r_a = body_8_arm_r.addOrReplaceChild("body_8_arm_r_a", CubeListBuilder.create()
				.texOffs(140, 67).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, -0.8514F, -0.4262F, 1.2233F));
		PartDefinition body_8_arm_r_b = body_8_arm_r_a.addOrReplaceChild("body_8_arm_r_b", CubeListBuilder.create()
				.texOffs(156, 67).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(102, 128).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_8_leg_r = body_8.addOrReplaceChild("body_8_leg_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_8_leg_r_a = body_8_leg_r.addOrReplaceChild("body_8_leg_r_a", CubeListBuilder.create()
				.texOffs(70, 98).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.3897F));
		PartDefinition body_8_leg_r_b = body_8_leg_r_a.addOrReplaceChild("body_8_leg_r_b", CubeListBuilder.create()
				.texOffs(84, 98).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(110, 128).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition body_8_arm_l = body_8.addOrReplaceChild("body_8_arm_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_8_arm_l_a = body_8_arm_l.addOrReplaceChild("body_8_arm_l_a", CubeListBuilder.create()
				.texOffs(172, 67).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, -0.8797F, 0.3442F, -1.2986F));
		PartDefinition body_8_arm_l_b = body_8_arm_l_a.addOrReplaceChild("body_8_arm_l_b", CubeListBuilder.create()
				.texOffs(188, 67).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(118, 128).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_8_leg_l = body_8.addOrReplaceChild("body_8_leg_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_8_leg_l_a = body_8_leg_l.addOrReplaceChild("body_8_leg_l_a", CubeListBuilder.create()
				.texOffs(98, 98).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.3897F));
		PartDefinition body_8_leg_l_b = body_8_leg_l_a.addOrReplaceChild("body_8_leg_l_b", CubeListBuilder.create()
				.texOffs(112, 98).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(126, 128).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition body_9 = ball.addOrReplaceChild("body_9", CubeListBuilder.create()
				.texOffs(204, 67).addBox(-3.5F, -2F, 0F, 7F, 4F, 4F, new CubeDeformation(0F))
				.texOffs(120, 41).addBox(-3F, -1.25F, 4.5F, 6F, 3F, 6F, new CubeDeformation(0F))
				.texOffs(134, 128).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(182, 112).addBox(-2F, -2.6F, 1F, 4F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-7.2F, -4.6765F, -2.7F, 1.8755F, 0F, -0.9948F));
		PartDefinition body_9_arm_r = body_9.addOrReplaceChild("body_9_arm_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_9_arm_r_a = body_9_arm_r.addOrReplaceChild("body_9_arm_r_a", CubeListBuilder.create()
				.texOffs(226, 67).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, -0.9198F, 0.1405F, 1.6771F));
		PartDefinition body_9_arm_r_b = body_9_arm_r_a.addOrReplaceChild("body_9_arm_r_b", CubeListBuilder.create()
				.texOffs(0, 75).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(144, 128).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_9_leg_r = body_9.addOrReplaceChild("body_9_leg_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_9_leg_r_a = body_9_leg_r.addOrReplaceChild("body_9_leg_r_a", CubeListBuilder.create()
				.texOffs(126, 98).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.7632F));
		PartDefinition body_9_leg_r_b = body_9_leg_r_a.addOrReplaceChild("body_9_leg_r_b", CubeListBuilder.create()
				.texOffs(140, 98).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(152, 128).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition body_9_arm_l = body_9.addOrReplaceChild("body_9_arm_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_9_arm_l_a = body_9_arm_l.addOrReplaceChild("body_9_arm_l_a", CubeListBuilder.create()
				.texOffs(16, 75).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0.5617F, -0.7828F, 2.4131F));
		PartDefinition body_9_arm_l_b = body_9_arm_l_a.addOrReplaceChild("body_9_arm_l_b", CubeListBuilder.create()
				.texOffs(32, 75).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(160, 128).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_9_leg_l = body_9.addOrReplaceChild("body_9_leg_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_9_leg_l_a = body_9_leg_l.addOrReplaceChild("body_9_leg_l_a", CubeListBuilder.create()
				.texOffs(154, 98).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.7632F));
		PartDefinition body_9_leg_l_b = body_9_leg_l_a.addOrReplaceChild("body_9_leg_l_b", CubeListBuilder.create()
				.texOffs(168, 98).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(168, 128).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition body_10 = ball.addOrReplaceChild("body_10", CubeListBuilder.create()
				.texOffs(48, 75).addBox(-3.5F, -2F, 0F, 7F, 4F, 4F, new CubeDeformation(0F))
				.texOffs(144, 41).addBox(-3F, -1.25F, 4.5F, 6F, 3F, 6F, new CubeDeformation(0F))
				.texOffs(176, 128).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(198, 112).addBox(-2F, -2.6F, 1F, 4F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(158, 132).addBox(-2.5F, -3.2F, 2F, 2F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-7.2F, 4.6765F, -2.7F, 1.8755F, 0F, -2.1468F));
		PartDefinition body_10_tendril_1 = body_10.addOrReplaceChild("body_10_tendril_1", CubeListBuilder.create()
				.texOffs(214, 112).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1F, 2F, 3F, 0.515F, 0.8797F, 2.2043F));
		PartDefinition body_10_tendril_2 = body_10_tendril_1.addOrReplaceChild("body_10_tendril_2", CubeListBuilder.create()
				.texOffs(224, 112).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.6056F, -0.5923F, -0.2332F, -0.1115F));
		PartDefinition body_10_arm_r = body_10.addOrReplaceChild("body_10_arm_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_10_arm_r_a = body_10_arm_r.addOrReplaceChild("body_10_arm_r_a", CubeListBuilder.create()
				.texOffs(70, 75).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, -0.5617F, -0.7828F, 0.7285F));
		PartDefinition body_10_arm_r_b = body_10_arm_r_a.addOrReplaceChild("body_10_arm_r_b", CubeListBuilder.create()
				.texOffs(86, 75).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(186, 128).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_10_leg_r = body_10.addOrReplaceChild("body_10_leg_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_10_leg_r_a = body_10_leg_r.addOrReplaceChild("body_10_leg_r_a", CubeListBuilder.create()
				.texOffs(182, 98).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.3784F));
		PartDefinition body_10_leg_r_b = body_10_leg_r_a.addOrReplaceChild("body_10_leg_r_b", CubeListBuilder.create()
				.texOffs(196, 98).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(194, 128).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition body_10_arm_l = body_10.addOrReplaceChild("body_10_arm_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_10_arm_l_a = body_10_arm_l.addOrReplaceChild("body_10_arm_l_a", CubeListBuilder.create()
				.texOffs(210, 98).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0.9198F, 0.1405F, 1.4645F));
		PartDefinition body_10_arm_l_b = body_10_arm_l_a.addOrReplaceChild("body_10_arm_l_b", CubeListBuilder.create()
				.texOffs(102, 75).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(202, 128).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_10_leg_l = body_10.addOrReplaceChild("body_10_leg_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_10_leg_l_a = body_10_leg_l.addOrReplaceChild("body_10_leg_l_a", CubeListBuilder.create()
				.texOffs(224, 98).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.3784F));
		PartDefinition body_10_leg_l_b = body_10_leg_l_a.addOrReplaceChild("body_10_leg_l_b", CubeListBuilder.create()
				.texOffs(238, 98).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(210, 128).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition body_11 = ball.addOrReplaceChild("body_11", CubeListBuilder.create()
				.texOffs(118, 75).addBox(-3.5F, -2F, 0F, 7F, 4F, 4F, new CubeDeformation(0F))
				.texOffs(168, 41).addBox(-3F, -1.25F, 4.5F, 6F, 3F, 6F, new CubeDeformation(0F))
				.texOffs(218, 128).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(234, 112).addBox(-2F, -2.6F, 1F, 4F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-7.2F, 0F, 5.4F, 0.9273F, 0F, -1.5708F));
		PartDefinition body_11_arm_r = body_11.addOrReplaceChild("body_11_arm_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_11_arm_r_a = body_11_arm_r.addOrReplaceChild("body_11_arm_r_a", CubeListBuilder.create()
				.texOffs(140, 75).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, -0.9273F, 0F, 1.5708F));
		PartDefinition body_11_arm_r_b = body_11_arm_r_a.addOrReplaceChild("body_11_arm_r_b", CubeListBuilder.create()
				.texOffs(156, 75).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(228, 128).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_11_leg_r = body_11.addOrReplaceChild("body_11_leg_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_11_leg_r_a = body_11_leg_r.addOrReplaceChild("body_11_leg_r_a", CubeListBuilder.create()
				.texOffs(0, 105).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.5708F));
		PartDefinition body_11_leg_r_b = body_11_leg_r_a.addOrReplaceChild("body_11_leg_r_b", CubeListBuilder.create()
				.texOffs(14, 105).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(236, 128).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition body_11_arm_l = body_11.addOrReplaceChild("body_11_arm_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_11_arm_l_a = body_11_arm_l.addOrReplaceChild("body_11_arm_l_a", CubeListBuilder.create()
				.texOffs(28, 105).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0.9273F, 0F, 1.5708F));
		PartDefinition body_11_arm_l_b = body_11_arm_l_a.addOrReplaceChild("body_11_arm_l_b", CubeListBuilder.create()
				.texOffs(172, 75).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(244, 128).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_11_leg_l = body_11.addOrReplaceChild("body_11_leg_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_11_leg_l_a = body_11_leg_l.addOrReplaceChild("body_11_leg_l_a", CubeListBuilder.create()
				.texOffs(42, 105).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.5708F));
		PartDefinition body_11_leg_l_b = body_11_leg_l_a.addOrReplaceChild("body_11_leg_l_b", CubeListBuilder.create()
				.texOffs(56, 105).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(0, 132).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition body_12 = ball.addOrReplaceChild("body_12", CubeListBuilder.create()
				.texOffs(188, 75).addBox(-3.5F, -2F, 0F, 7F, 4F, 4F, new CubeDeformation(0F))
				.texOffs(192, 41).addBox(-3F, -1.25F, 4.5F, 6F, 3F, 6F, new CubeDeformation(0F))
				.texOffs(8, 132).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(0, 119).addBox(-2F, -2.6F, 1F, 4F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(7.2F, 0F, -5.4F, 2.2143F, 0F, 1.5708F));
		PartDefinition body_12_arm_r = body_12.addOrReplaceChild("body_12_arm_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_12_arm_r_a = body_12_arm_r.addOrReplaceChild("body_12_arm_r_a", CubeListBuilder.create()
				.texOffs(70, 105).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0.9273F, 0F, -1.5708F));
		PartDefinition body_12_arm_r_b = body_12_arm_r_a.addOrReplaceChild("body_12_arm_r_b", CubeListBuilder.create()
				.texOffs(210, 75).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(18, 132).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_12_leg_r = body_12.addOrReplaceChild("body_12_leg_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_12_leg_r_a = body_12_leg_r.addOrReplaceChild("body_12_leg_r_a", CubeListBuilder.create()
				.texOffs(84, 105).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -1.5708F));
		PartDefinition body_12_leg_r_b = body_12_leg_r_a.addOrReplaceChild("body_12_leg_r_b", CubeListBuilder.create()
				.texOffs(98, 105).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(26, 132).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition body_12_arm_l = body_12.addOrReplaceChild("body_12_arm_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_12_arm_l_a = body_12_arm_l.addOrReplaceChild("body_12_arm_l_a", CubeListBuilder.create()
				.texOffs(112, 105).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, -0.9273F, 0F, -1.5708F));
		PartDefinition body_12_arm_l_b = body_12_arm_l_a.addOrReplaceChild("body_12_arm_l_b", CubeListBuilder.create()
				.texOffs(226, 75).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(34, 132).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_12_leg_l = body_12.addOrReplaceChild("body_12_leg_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_12_leg_l_a = body_12_leg_l.addOrReplaceChild("body_12_leg_l_a", CubeListBuilder.create()
				.texOffs(126, 105).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -1.5708F));
		PartDefinition body_12_leg_l_b = body_12_leg_l_a.addOrReplaceChild("body_12_leg_l_b", CubeListBuilder.create()
				.texOffs(140, 105).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(42, 132).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition body_13 = ball.addOrReplaceChild("body_13", CubeListBuilder.create()
				.texOffs(0, 83).addBox(-3.5F, -2F, 0F, 7F, 4F, 4F, new CubeDeformation(0F))
				.texOffs(216, 41).addBox(-3F, -1.25F, 4.5F, 6F, 3F, 6F, new CubeDeformation(0F))
				.texOffs(50, 132).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(16, 119).addBox(-2F, -2.6F, 1F, 4F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(166, 132).addBox(-2.5F, -3.2F, 2F, 2F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(7.2F, 4.6765F, 2.7F, 1.2661F, 0F, 2.1468F));
		PartDefinition body_13_arm_r = body_13.addOrReplaceChild("body_13_arm_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_13_arm_r_a = body_13_arm_r.addOrReplaceChild("body_13_arm_r_a", CubeListBuilder.create()
				.texOffs(22, 83).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0.9198F, 0.1405F, -1.6771F));
		PartDefinition body_13_arm_r_b = body_13_arm_r_a.addOrReplaceChild("body_13_arm_r_b", CubeListBuilder.create()
				.texOffs(38, 83).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(60, 132).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_13_leg_r = body_13.addOrReplaceChild("body_13_leg_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_13_leg_r_a = body_13_leg_r.addOrReplaceChild("body_13_leg_r_a", CubeListBuilder.create()
				.texOffs(154, 105).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -1.7632F));
		PartDefinition body_13_leg_r_b = body_13_leg_r_a.addOrReplaceChild("body_13_leg_r_b", CubeListBuilder.create()
				.texOffs(168, 105).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(68, 132).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition body_13_arm_l = body_13.addOrReplaceChild("body_13_arm_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_13_arm_l_a = body_13_arm_l.addOrReplaceChild("body_13_arm_l_a", CubeListBuilder.create()
				.texOffs(54, 83).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, -0.5617F, -0.7828F, -2.4131F));
		PartDefinition body_13_arm_l_b = body_13_arm_l_a.addOrReplaceChild("body_13_arm_l_b", CubeListBuilder.create()
				.texOffs(70, 83).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(76, 132).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_13_leg_l = body_13.addOrReplaceChild("body_13_leg_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_13_leg_l_a = body_13_leg_l.addOrReplaceChild("body_13_leg_l_a", CubeListBuilder.create()
				.texOffs(182, 105).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -1.7632F));
		PartDefinition body_13_leg_l_b = body_13_leg_l_a.addOrReplaceChild("body_13_leg_l_b", CubeListBuilder.create()
				.texOffs(196, 105).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(84, 132).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition body_14 = ball.addOrReplaceChild("body_14", CubeListBuilder.create()
				.texOffs(86, 83).addBox(-3.5F, -2F, 0F, 7F, 4F, 4F, new CubeDeformation(0F))
				.texOffs(0, 50).addBox(-3F, -1.25F, 4.5F, 6F, 3F, 6F, new CubeDeformation(0F))
				.texOffs(92, 132).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(32, 119).addBox(-2F, -2.6F, 1F, 4F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(7.2F, -4.6765F, 2.7F, 1.2661F, 0F, 0.9948F));
		PartDefinition body_14_tendril_1 = body_14.addOrReplaceChild("body_14_tendril_1", CubeListBuilder.create()
				.texOffs(48, 119).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1F, 2F, 3F, -0.6709F, -0.7839F, -0.727F));
		PartDefinition body_14_tendril_2 = body_14_tendril_1.addOrReplaceChild("body_14_tendril_2", CubeListBuilder.create()
				.texOffs(58, 119).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.6056F, 0.6303F, 0.0401F, -0.0062F));
		PartDefinition body_14_arm_r = body_14.addOrReplaceChild("body_14_arm_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_14_arm_r_a = body_14_arm_r.addOrReplaceChild("body_14_arm_r_a", CubeListBuilder.create()
				.texOffs(108, 83).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0.5617F, -0.7828F, -0.7285F));
		PartDefinition body_14_arm_r_b = body_14_arm_r_a.addOrReplaceChild("body_14_arm_r_b", CubeListBuilder.create()
				.texOffs(124, 83).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(102, 132).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_14_leg_r = body_14.addOrReplaceChild("body_14_leg_r", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_14_leg_r_a = body_14_leg_r.addOrReplaceChild("body_14_leg_r_a", CubeListBuilder.create()
				.texOffs(210, 105).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -1.3784F));
		PartDefinition body_14_leg_r_b = body_14_leg_r_a.addOrReplaceChild("body_14_leg_r_b", CubeListBuilder.create()
				.texOffs(224, 105).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(110, 132).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition body_14_arm_l = body_14.addOrReplaceChild("body_14_arm_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(3.9F, 0F, 1.6F, 0F, 0F, 0F));
		PartDefinition body_14_arm_l_a = body_14_arm_l.addOrReplaceChild("body_14_arm_l_a", CubeListBuilder.create()
				.texOffs(140, 83).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, -0.9198F, 0.1405F, -1.4645F));
		PartDefinition body_14_arm_l_b = body_14_arm_l_a.addOrReplaceChild("body_14_arm_l_b", CubeListBuilder.create()
				.texOffs(156, 83).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(118, 132).addBox(-0.75F, -0.75F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F));
		PartDefinition body_14_leg_l = body_14.addOrReplaceChild("body_14_leg_l", CubeListBuilder.create(),
				PartPose.offsetAndRotation(1.6F, 0F, 11F, 0F, 0F, 0F));
		PartDefinition body_14_leg_l_a = body_14_leg_l.addOrReplaceChild("body_14_leg_l_a", CubeListBuilder.create()
				.texOffs(238, 105).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -1.3784F));
		PartDefinition body_14_leg_l_b = body_14_leg_l_a.addOrReplaceChild("body_14_leg_l_b", CubeListBuilder.create()
				.texOffs(0, 112).addBox(-0.75F, -0.75F, 0F, 2F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(126, 132).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));

		return LayerDefinition.create(meshdefinition, 256, 512);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(T e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		if (e.deathState().isStarted()) this.animate(e.deathState(), TsuchikorobiAnimations.DEATH, ageInTicks);
		else if (e.fuseState().isStarted()) this.animate(e.fuseState(), TsuchikorobiAnimations.FUSE, ageInTicks);
		else {
			boolean busy = e.grabState().isStarted() || e.bounceState().isStarted() || e.screamState().isStarted();
			if (!busy) {
				if (limbSwingAmount > 0.05F) this.animate(e.rollState(), TsuchikorobiAnimations.ROLL, ageInTicks, 0.6F + limbSwingAmount * 1.4F);
				else this.animate(e.idleState(), TsuchikorobiAnimations.IDLE, ageInTicks);
			}
			this.animate(e.roll_screamState(), TsuchikorobiAnimations.ROLL_SCREAM, ageInTicks);
			this.animate(e.grabState(), TsuchikorobiAnimations.GRAB, ageInTicks);
			this.animate(e.holdState(), TsuchikorobiAnimations.HOLD, ageInTicks);
			this.animate(e.bounceState(), TsuchikorobiAnimations.BOUNCE, ageInTicks);
			this.animate(e.screamState(), TsuchikorobiAnimations.SCREAM, ageInTicks);
			this.animate(e.hurtState(), TsuchikorobiAnimations.HURT, ageInTicks);
		}
		// ═══ 코드 동작 (애니메이션 위에 더함) ═══
		if (this.limbPv == null) {
			this.limbPv = new ModelPart[]{this.body_1_arm_r, this.body_1_leg_r, this.body_1_arm_l, this.body_1_leg_l, this.body_2_arm_r, this.body_2_leg_r, this.body_2_arm_l, this.body_2_leg_l, this.body_3_arm_r, this.body_3_leg_r, this.body_3_arm_l, this.body_3_leg_l, this.body_4_arm_r, this.body_4_leg_r, this.body_4_arm_l, this.body_4_leg_l, this.body_5_arm_r, this.body_5_leg_r, this.body_5_arm_l, this.body_5_leg_l, this.body_6_arm_r, this.body_6_leg_r, this.body_6_arm_l, this.body_6_leg_l, this.body_7_arm_r, this.body_7_leg_r, this.body_7_arm_l, this.body_7_leg_l, this.body_8_arm_r, this.body_8_leg_r, this.body_8_arm_l, this.body_8_leg_l, this.body_9_arm_r, this.body_9_leg_r, this.body_9_arm_l, this.body_9_leg_l, this.body_10_arm_r, this.body_10_leg_r, this.body_10_arm_l, this.body_10_leg_l, this.body_11_arm_r, this.body_11_leg_r, this.body_11_arm_l, this.body_11_leg_l, this.body_12_arm_r, this.body_12_leg_r, this.body_12_arm_l, this.body_12_leg_l, this.body_13_arm_r, this.body_13_leg_r, this.body_13_arm_l, this.body_13_leg_l, this.body_14_arm_r, this.body_14_leg_r, this.body_14_arm_l, this.body_14_leg_l};
			this.limbB = new ModelPart[]{this.body_1_arm_r_b, this.body_1_leg_r_b, this.body_1_arm_l_b, this.body_1_leg_l_b, this.body_2_arm_r_b, this.body_2_leg_r_b, this.body_2_arm_l_b, this.body_2_leg_l_b, this.body_3_arm_r_b, this.body_3_leg_r_b, this.body_3_arm_l_b, this.body_3_leg_l_b, this.body_4_arm_r_b, this.body_4_leg_r_b, this.body_4_arm_l_b, this.body_4_leg_l_b, this.body_5_arm_r_b, this.body_5_leg_r_b, this.body_5_arm_l_b, this.body_5_leg_l_b, this.body_6_arm_r_b, this.body_6_leg_r_b, this.body_6_arm_l_b, this.body_6_leg_l_b, this.body_7_arm_r_b, this.body_7_leg_r_b, this.body_7_arm_l_b, this.body_7_leg_l_b, this.body_8_arm_r_b, this.body_8_leg_r_b, this.body_8_arm_l_b, this.body_8_leg_l_b, this.body_9_arm_r_b, this.body_9_leg_r_b, this.body_9_arm_l_b, this.body_9_leg_l_b, this.body_10_arm_r_b, this.body_10_leg_r_b, this.body_10_arm_l_b, this.body_10_leg_l_b, this.body_11_arm_r_b, this.body_11_leg_r_b, this.body_11_arm_l_b, this.body_11_leg_l_b, this.body_12_arm_r_b, this.body_12_leg_r_b, this.body_12_arm_l_b, this.body_12_leg_l_b, this.body_13_arm_r_b, this.body_13_leg_r_b, this.body_13_arm_l_b, this.body_13_leg_l_b, this.body_14_arm_r_b, this.body_14_leg_r_b, this.body_14_arm_l_b, this.body_14_leg_l_b};
			this.legA = new ModelPart[]{this.body_1_leg_r_a, this.body_1_leg_l_a, this.body_2_leg_r_a, this.body_2_leg_l_a, this.body_3_leg_r_a, this.body_3_leg_l_a, this.body_4_leg_r_a, this.body_4_leg_l_a, this.body_5_leg_r_a, this.body_5_leg_l_a, this.body_6_leg_r_a, this.body_6_leg_l_a, this.body_7_leg_r_a, this.body_7_leg_l_a, this.body_8_leg_r_a, this.body_8_leg_l_a};
			this.legB = new ModelPart[]{this.body_1_leg_r_b, this.body_1_leg_l_b, this.body_2_leg_r_b, this.body_2_leg_l_b, this.body_3_leg_r_b, this.body_3_leg_l_b, this.body_4_leg_r_b, this.body_4_leg_l_b, this.body_5_leg_r_b, this.body_5_leg_l_b, this.body_6_leg_r_b, this.body_6_leg_l_b, this.body_7_leg_r_b, this.body_7_leg_l_b, this.body_8_leg_r_b, this.body_8_leg_l_b};
		}
		float roll = e.rollAngle(ageInTicks - (int) ageInTicks);
		this.ball.xRot += roll;                                         // ① 굴러감 (Blockbench x 회전 −roll 과 같음)
		float ground = GROUND0 - (this.ball.y - BALL_Y0);
		float[] legW = new float[15];
		for (int i = 0; i < RING_TH.length; i++) {                     // ② 아래로 온 링 몸의 다리를 접어 땅을 디딤
			float c = -Mth.cos(RING_TH[i] * Mth.DEG_TO_RAD + roll) * RING_YZ;
			float w = smooth(0.45F, 0.7F, c); legW[RING_BODY[i]] = w;
			float need = c > 0.001F ? ground / c : 1.0E9F;
			float c2 = Mth.clamp(need - RING_HD, Math.abs(LEG_A - LEG_B) + 0.5F, LEG_A + LEG_B);
			float bend = (float) Math.acos(Mth.clamp((c2 * c2 - LEG_A * LEG_A - LEG_B * LEG_B) / (2F * LEG_A * LEG_B), -1F, 1F));
			float al = (float) Math.asin(Mth.clamp(LEG_B * Mth.sin(bend) / c2, -1F, 1F));
			for (int s = 0; s < 2; s++) { this.legA[i * 2 + s].xRot += al * w; this.legB[i * 2 + s].xRot -= bend * w; }
		}
		// ③ 팔다리가 중력 방향으로 늘어지고 제각각 다른 박자로 흐느적
		float gy = -Mth.cos(roll), gz = -Mth.sin(roll);                // 공 좌표계의 '아래' (0, gy, gz)
		boolean grabbing = e.grabState().isStarted() || e.holdState().isStarted();
		for (int i = 0; i < this.limbPv.length; i++) {
			int bk = LIMB_BODY[i];
			float wd = LIMB_LEG[i] ? 1F - legW[bk] : 1F;
			if (grabbing && bk <= 4) wd = 0F;
			if (e.deathState().isStarted() || e.fuseState().isStarted()) wd = 0F;
			if (wd <= 0F) continue;
			int o = (bk - 1) * 9;                                       // 아래 방향을 몸 로컬로: g = Wᵀ (0, gy, gz)
			float gx = BODY_W[o + 3] * gy + BODY_W[o + 6] * gz, gyl = BODY_W[o + 4] * gy + BODY_W[o + 7] * gz, gzl = BODY_W[o + 5] * gy + BODY_W[o + 8] * gz;
			float vx = LIMB_V0[i * 3], vy = LIMB_V0[i * 3 + 1], vz = LIMB_V0[i * 3 + 2];
			float ax = vx + GRAV * gx, ay = vy + GRAV * gyl, az = vz + GRAV * gzl;
			float n = Mth.sqrt(ax * ax + ay * ay + az * az); ax /= n; ay /= n; az /= n;
			float sx = ay * gzl - az * gyl, sy = az * gx - ax * gzl, sz = ax * gyl - ay * gx, sn = Mth.sqrt(sx * sx + sy * sy + sz * sz);
			float f = 0.09F + 0.035F * (i % 5), ph = i * 1.7F, sw = 0.35F * Mth.sin(f * ageInTicks + ph);
			if (sn > 1.0E-4F) { ax += sx / sn * sw; ay += sy / sn * sw; az += sz / sn * sw; n = Mth.sqrt(ax * ax + ay * ay + az * az); ax /= n; ay /= n; az /= n; }
			float dot = vx * ax + vy * ay + vz * az;
			if (Math.acos(Mth.clamp(dot, -1F, 1F)) > MAXANG) {             // 최대 80°까지만
				float px = ax - vx * dot, py = ay - vy * dot, pz = az - vz * dot, pn = Mth.sqrt(px * px + py * py + pz * pz);
				ax = vx * Mth.cos(MAXANG) + px / pn * Mth.sin(MAXANG); ay = vy * Mth.cos(MAXANG) + py / pn * Mth.sin(MAXANG); az = vz * Mth.cos(MAXANG) + pz / pn * Mth.sin(MAXANG);
			}
			if (wd < 1F) { ax = vx * (1 - wd) + ax * wd; ay = vy * (1 - wd) + ay * wd; az = vz * (1 - wd) + az * wd; n = Mth.sqrt(ax * ax + ay * ay + az * az); ax /= n; ay /= n; az /= n; }
			setRotBetween(this.limbPv[i], vx, vy, vz, ax, ay, az);
			this.limbB[i].xRot -= wd * 22F * Mth.DEG_TO_RAD * Mth.sin(f * 1.6F * ageInTicks + ph * 0.7F + 1.0F);   // 아래 마디 따로 흐느적
		}
	}

	private static float smooth(float a, float b, float x) { float t = Mth.clamp((x - a) / (b - a), 0F, 1F); return t * t * (3F - 2F * t); }
	/** v0 → v1 회전을 (Blockbench 좌표) ZYX 오일러로 바꿔 Java 회전(x·y 부호 반대)으로 더함 */
	private static void setRotBetween(ModelPart p, float ux, float uy, float uz, float vx, float vy, float vz) {
		float cx = uy * vz - uz * vy, cy = uz * vx - ux * vz, cz = ux * vy - uy * vx, s = Mth.sqrt(cx * cx + cy * cy + cz * cz), c = ux * vx + uy * vy + uz * vz;
		if (s < 1.0E-6F) return;
		cx /= s; cy /= s; cz /= s; float ang = (float) Math.atan2(s, c), sa = Mth.sin(ang), ca = 1F - Mth.cos(ang);
		float r10 = cz * sa + ca * cx * cy, r00 = 1F + ca * (cx * cx - 1F), r20 = -cy * sa + ca * cx * cz, r21 = cx * sa + ca * cy * cz, r22 = 1F + ca * (cz * cz - 1F);
		float b = (float) Math.asin(Mth.clamp(-r20, -1F, 1F)), a = (float) Math.atan2(r21, r22), z = (float) Math.atan2(r10, r00);
		p.xRot -= a; p.yRot -= b; p.zRot += z;
	}
}
