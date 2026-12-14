package com.example.encroach.client.animation;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

/**
 * 알프(alp_mite) 애니메이션 8개. 모델은 × 0.25 로 렌더(땅) / × 0.3~0.5 (숙주 목덜미 레이어).
 * 자동 생성 — 동작 그림(anim/*.png)·틱 표(*_애니메이션.md)·.bbmodel 애니메이션과 같은 원본 데이터.
 * 값은 모델 기본 자세에 '더하는' 값. *_TICK 상수 = 서버에서 판정·발사·이벤트를 넣을 틱(애니메이션 시작 기준).
 */
public final class AlpMiteAnimations {
	private AlpMiteAnimations() {}

	public static final int HIDE_LENGTH_TICKS = 60;
	public static final int CRAWL_LENGTH_TICKS = 8;
	public static final int CROUCH_LENGTH_TICKS = 10;
	public static final int LEAP_LENGTH_TICKS = 10;
	public static final int LATCHED_LENGTH_TICKS = 40;
	public static final int SCRATCH_LENGTH_TICKS = 10;
	public static final int STRUGGLE_LENGTH_TICKS = 20;
	public static final int BURST_LENGTH_TICKS = 8;
	public static final int LEAP_JUMP_TICK = 1;
	public static final int LATCHED_SUCK_TICK = 10;
	public static final int STRUGGLE_SNAP_TICK = 6;

	/** 숨기(반복): 다리를 몸 밑에 바짝 접고 납작 엎드림. 50틱쯤 다리 하나가 한 번 꿈틀, 실 촉수만 아주 천천히 흔들림. */
	public static final AnimationDefinition HIDE = hide_1(hide_0(AnimationDefinition.Builder.withLength(3F).looping())).build();

	/** 종종걸음(걸음 기준): 세 다리씩 번갈아(오른1·왼2·오른3 ↔ 반대) 빠르게 들어 옮김, 집게 턱이 바르르 떨림. */
	public static final AnimationDefinition CRAWL = crawl_0(AnimationDefinition.Builder.withLength(0.4F).looping()).build();

	/** 웅크리기(예비 10틱): 몸을 바닥에 붙이고 다리를 접어 힘을 모음, 집게 턱을 활짝 벌림, 배를 들어 올림. */
	public static final AnimationDefinition CROUCH = crouch_0(AnimationDefinition.Builder.withLength(0.5F)).build();

	/** 뛰어오르기: 1틱에 다리를 한꺼번에 펴며 튐(서버가 엔티티를 대상 목덜미로 쏨) → 날아가는 동안 여섯 다리를 앞으로 뻗어 움켜쥘 자세, 집게 턱 최대로 벌림. */
	public static final AnimationDefinition LEAP = leap_0(AnimationDefinition.Builder.withLength(0.5F)).build();

	/** 숙주 목덜미에 붙어 빨기(반복, 숙주 렌더 레이어): 다리 여섯을 피부에 박고 머리를 숙여 집게 턱을 박음, 10·30틱에 턱을 오므려 빨며 배가 펌프질. 배 크기는 코드가 단계별로 키움(×1.0~1.8). */
	public static final AnimationDefinition LATCHED = latched_1(latched_0(AnimationDefinition.Builder.withLength(2F).looping())).build();

	/** 숙주가 목을 긁을 때: 진드기가 몸을 납작 웅크렸다(3틱) 다시 박음. */
	public static final AnimationDefinition SCRATCH = scratch_0(AnimationDefinition.Builder.withLength(0.5F)).build();

	/** 발악(반복, 누가 떼는 동안): 몸을 좌우로 거칠게 비틀고 다리를 번갈아 허우적, 3번에 1번 집게 턱을 쩍 벌려 손을 물려 함(6틱 근처 = 물기 굴림 시점), 실 촉수가 채찍처럼 휘둘림. */
	public static final AnimationDefinition STRUGGLE = struggle_2(struggle_1(struggle_0(AnimationDefinition.Builder.withLength(1F).looping()))).build();

	/** 떼어져 터짐: 2틱에 다리를 활짝 펴며 경련 → 6틱 다리를 안으로 말며 쪼그라듦(서버: 피 입자, 엔티티 제거). */
	public static final AnimationDefinition BURST = burst_0(AnimationDefinition.Builder.withLength(0.4F)).build();

	private static AnimationDefinition.Builder hide_0(AnimationDefinition.Builder b) {
		return b
			.addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
				new Keyframe(0F, KeyframeAnimations.posVec(0F, 2.526F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.posVec(0F, 2.526F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.posVec(0F, 2.526F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.posVec(0F, 2.526F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.5F, KeyframeAnimations.posVec(0F, 2.526F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.6F, KeyframeAnimations.posVec(0F, 2.526F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(3F, KeyframeAnimations.posVec(0F, 2.526F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("thread_r_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(2.02F, 4.7F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(2.02F, 4.7F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(2.02F, 4.7F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(-2.396F, -5.995F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.5F, KeyframeAnimations.degreeVec(-2.02F, -4.7F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.6F, KeyframeAnimations.degreeVec(-0.872F, -1.61F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(3F, KeyframeAnimations.degreeVec(2.02F, 4.7F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("thread_r_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(2.182F, 5.843F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(2.182F, 5.843F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(2.182F, 5.843F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(-1.178F, -3.926F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.5F, KeyframeAnimations.degreeVec(-2.182F, -5.843F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.6F, KeyframeAnimations.degreeVec(-2.353F, -5.528F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(3F, KeyframeAnimations.degreeVec(2.182F, 5.843F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("thread_r_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0.339F, 2.564F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(0.339F, 2.564F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(0.339F, 2.564F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(1.123F, 1.114F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.5F, KeyframeAnimations.degreeVec(-0.339F, -2.564F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.6F, KeyframeAnimations.degreeVec(-1.671F, -5.263F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(3F, KeyframeAnimations.degreeVec(0.339F, 2.564F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("thread_l_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(2.02F, 4.7F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(2.02F, 4.7F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(2.02F, 4.7F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(-2.396F, -5.995F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.5F, KeyframeAnimations.degreeVec(-2.02F, -4.7F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.6F, KeyframeAnimations.degreeVec(-0.872F, -1.61F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(3F, KeyframeAnimations.degreeVec(2.02F, 4.7F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("chel_r", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 5F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(0F, 5F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(0F, 5F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(0F, 5F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.5F, KeyframeAnimations.degreeVec(0F, 5F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.6F, KeyframeAnimations.degreeVec(0F, 5F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(3F, KeyframeAnimations.degreeVec(0F, 5F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("chel_l", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, -5F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(0F, -5F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(0F, -5F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(0F, -5F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.5F, KeyframeAnimations.degreeVec(0F, -5F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.6F, KeyframeAnimations.degreeVec(0F, -5F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(3F, KeyframeAnimations.degreeVec(0F, -5F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r1_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.5F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.6F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(3F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r1_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.5F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.6F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(3F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l1_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.5F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.6F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(3F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l1_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.5F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.6F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(3F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r2_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.5F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.6F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(3F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r2_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.5F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.6F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(3F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l2_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.5F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.6F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(3F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l2_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.5F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.6F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(3F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r3_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.5F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.6F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(3F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r3_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.5F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.6F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(3F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)));
	}

	private static AnimationDefinition.Builder hide_1(AnimationDefinition.Builder b) {
		return b
			.addAnimation("leg_l3_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.5F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.6F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(3F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l3_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.5F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.6F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(3F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)));
	}

	private static AnimationDefinition.Builder crawl_0(AnimationDefinition.Builder b) {
		return b
			.addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
				new Keyframe(0F, KeyframeAnimations.posVec(0F, 0.493F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.1F, KeyframeAnimations.posVec(0F, 0.007F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.posVec(0F, 0.493F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.posVec(0F, 0.493F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.posVec(0F, 0.493F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("thread_r_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(5.049F, 11.75F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(-1.523F, -5.237F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-5.99F, -14.986F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-2.179F, -4.025F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(4.643F, 12.499F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("thread_r_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(5.456F, 14.608F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(4.061F, 7.755F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-2.946F, -9.815F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-5.881F, -13.821F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-0.689F, 1.273F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("thread_r_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0.847F, 6.411F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(5.911F, 14.878F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(2.806F, 2.785F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-4.176F, -13.157F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-5.388F, -10.916F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("thread_l_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(5.049F, 11.75F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(-1.523F, -5.237F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-5.99F, -14.986F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-2.179F, -4.025F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(4.643F, 12.499F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r1_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, -22F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(14F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(0F, 22F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, -22F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l1_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, -22F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(0F, 22F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(14F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, -22F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r2_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 22F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(0F, -22F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(14F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, 22F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l2_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 22F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(14F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(0F, -22F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, 22F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r3_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, -22F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(14F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(0F, 22F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, -22F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l3_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, -22F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(0F, 22F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(14F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, -22F, 0F), AnimationChannel.Interpolations.CATMULLROM)));
	}

	private static AnimationDefinition.Builder crouch_0(AnimationDefinition.Builder b) {
		return b
			.addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
				new Keyframe(0F, KeyframeAnimations.posVec(0F, 0.493F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.posVec(0F, 2.277F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("abdomen", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-15F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("chel_r", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(0F, -25F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("chel_l", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(0F, 25F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r1_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-30F, -10F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r1_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-35F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l1_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-30F, 10F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l1_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-35F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r2_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r2_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-35F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l2_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l2_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-35F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r3_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-30F, 10F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r3_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-35F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l3_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-30F, -10F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l3_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-35F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)));
	}

	private static AnimationDefinition.Builder leap_0(AnimationDefinition.Builder b) {
		return b
			.addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.05F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(15F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
				new Keyframe(0F, KeyframeAnimations.posVec(0F, -1.5F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.05F, KeyframeAnimations.posVec(0F, 1F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.25F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("abdomen", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-15F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.05F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("chel_r", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.05F, KeyframeAnimations.degreeVec(0F, -30F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(0F, -35F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(0F, -35F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("chel_l", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.05F, KeyframeAnimations.degreeVec(0F, 30F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(0F, 35F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(0F, 35F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r1_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-30F, -10F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.05F, KeyframeAnimations.degreeVec(-35F, -15F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-10F, -35F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-10F, -30F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r1_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-35F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.05F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l1_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-30F, 10F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.05F, KeyframeAnimations.degreeVec(-35F, 15F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-10F, 35F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-10F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l1_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-35F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.05F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r2_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.05F, KeyframeAnimations.degreeVec(-35F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-10F, -10F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-10F, -10F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r2_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-35F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.05F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l2_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.05F, KeyframeAnimations.degreeVec(-35F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-10F, 10F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-10F, 10F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l2_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-35F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.05F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r3_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-30F, 10F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.05F, KeyframeAnimations.degreeVec(-35F, 15F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-10F, 15F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-10F, -10F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r3_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-35F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.05F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l3_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-30F, -10F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.05F, KeyframeAnimations.degreeVec(-35F, -15F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-10F, -15F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-10F, 10F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l3_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-35F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.05F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)));
	}

	private static AnimationDefinition.Builder latched_0(AnimationDefinition.Builder b) {
		return b
			.addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(0F, 0F, 3F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(0F, 0F, -3F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.25F, KeyframeAnimations.degreeVec(0F, 0F, 3F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.75F, KeyframeAnimations.degreeVec(0F, 0F, -3F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("abdomen", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.25F, KeyframeAnimations.degreeVec(6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.75F, KeyframeAnimations.degreeVec(-6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("abdomen", new AnimationChannel(AnimationChannel.Targets.POSITION,
				new Keyframe(0F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.posVec(0F, 0.4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.posVec(0F, -0.4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.25F, KeyframeAnimations.posVec(0F, 0.4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.75F, KeyframeAnimations.posVec(0F, -0.4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("thread_r_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(3.366F, 7.833F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-2.161F, -6.216F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-3.366F, -7.833F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(2.161F, 6.216F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(3.366F, 7.833F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.25F, KeyframeAnimations.degreeVec(-2.161F, -6.216F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-3.366F, -7.833F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.75F, KeyframeAnimations.degreeVec(2.161F, 6.216F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(3.366F, 7.833F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("thread_r_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(3.637F, 9.738F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(1.665F, 2.272F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-3.637F, -9.738F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-1.665F, -2.272F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(3.637F, 9.738F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.25F, KeyframeAnimations.degreeVec(1.665F, 2.272F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-3.637F, -9.738F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.75F, KeyframeAnimations.degreeVec(-1.665F, -2.272F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(3.637F, 9.738F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("thread_r_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0.564F, 4.274F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(3.96F, 9.041F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-0.564F, -4.274F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-3.96F, -9.041F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(0.564F, 4.274F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.25F, KeyframeAnimations.degreeVec(3.96F, 9.041F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-0.564F, -4.274F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.75F, KeyframeAnimations.degreeVec(-3.96F, -9.041F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(0.564F, 4.274F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("thread_l_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(3.366F, 7.833F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-2.161F, -6.216F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-3.366F, -7.833F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(2.161F, 6.216F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(3.366F, 7.833F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.25F, KeyframeAnimations.degreeVec(-2.161F, -6.216F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-3.366F, -7.833F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.75F, KeyframeAnimations.degreeVec(2.161F, 6.216F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(3.366F, 7.833F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.25F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.75F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("chel_r", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, -25F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(0F, -25F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(0F, -10F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(0F, -25F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(0F, -25F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.25F, KeyframeAnimations.degreeVec(0F, -25F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(0F, -10F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.75F, KeyframeAnimations.degreeVec(0F, -25F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(0F, -25F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("chel_l", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 25F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(0F, 25F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(0F, 10F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(0F, 25F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(0F, 25F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.25F, KeyframeAnimations.degreeVec(0F, 25F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(0F, 10F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.75F, KeyframeAnimations.degreeVec(0F, 25F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(0F, 25F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r1_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.25F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.75F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r1_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.25F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.75F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l1_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.25F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.75F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)));
	}

	private static AnimationDefinition.Builder latched_1(AnimationDefinition.Builder b) {
		return b
			.addAnimation("leg_l1_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.25F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.75F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r2_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.25F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.75F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r2_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.25F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.75F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l2_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.25F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.75F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l2_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.25F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.75F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r3_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.25F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.75F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r3_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.25F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.75F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l3_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.25F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.75F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l3_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.25F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.75F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)));
	}

	private static AnimationDefinition.Builder scratch_0(AnimationDefinition.Builder b) {
		return b
			.addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
				new Keyframe(0F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.15F, KeyframeAnimations.posVec(0F, -1F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.15F, KeyframeAnimations.degreeVec(-35F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("chel_r", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.15F, KeyframeAnimations.degreeVec(0F, -5F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("chel_l", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.15F, KeyframeAnimations.degreeVec(0F, 5F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r1_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.15F, KeyframeAnimations.degreeVec(40F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r1_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.15F, KeyframeAnimations.degreeVec(-50F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l1_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.15F, KeyframeAnimations.degreeVec(40F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l1_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.15F, KeyframeAnimations.degreeVec(-50F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r2_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.15F, KeyframeAnimations.degreeVec(40F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r2_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.15F, KeyframeAnimations.degreeVec(-50F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l2_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.15F, KeyframeAnimations.degreeVec(40F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l2_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.15F, KeyframeAnimations.degreeVec(-50F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r3_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.15F, KeyframeAnimations.degreeVec(40F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_r3_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.15F, KeyframeAnimations.degreeVec(-50F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l3_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.15F, KeyframeAnimations.degreeVec(40F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("leg_l3_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.15F, KeyframeAnimations.degreeVec(-50F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)));
	}

	private static AnimationDefinition.Builder struggle_0(AnimationDefinition.Builder b) {
		return b
			.addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(8F, 15F, -20F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(-8F, -15F, 20F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(8F, 15F, -20F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-8F, -15F, 20F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(8F, 15F, -20F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-8F, -15F, 20F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(8F, 15F, -20F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(-8F, -15F, 20F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(8F, 15F, -20F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(-8F, -15F, 20F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1F, KeyframeAnimations.degreeVec(8F, 15F, -20F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
				new Keyframe(0F, KeyframeAnimations.posVec(0.6F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.posVec(-0.6F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.2F, KeyframeAnimations.posVec(0.6F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.posVec(-0.6F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.4F, KeyframeAnimations.posVec(0.6F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.posVec(-0.6F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.6F, KeyframeAnimations.posVec(0.6F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.7F, KeyframeAnimations.posVec(-0.6F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.8F, KeyframeAnimations.posVec(0.6F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.9F, KeyframeAnimations.posVec(-0.6F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1F, KeyframeAnimations.posVec(0.6F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("abdomen", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(15F, 10F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(-15F, -10F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(15F, 10F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-15F, -10F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(15F, 10F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-15F, -10F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(15F, 10F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(-15F, -10F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(15F, 10F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(-15F, -10F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1F, KeyframeAnimations.degreeVec(15F, 10F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("thread_r_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(11.781F, 27.416F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(-10.834F, -29.164F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-5.085F, -9.392F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(13.977F, 34.968F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-3.554F, -12.219F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-11.781F, -27.416F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(10.834F, 29.164F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(5.085F, 9.392F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-13.977F, -34.968F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(3.554F, 12.219F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1F, KeyframeAnimations.degreeVec(11.781F, 27.416F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("thread_r_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(12.73F, 34.085F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(1.607F, -2.97F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-13.723F, -32.249F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(6.874F, 22.901F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(9.475F, 18.096F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-12.73F, -34.085F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-1.607F, 2.97F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(13.723F, 32.249F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-6.874F, -22.901F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(-9.475F, -18.096F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1F, KeyframeAnimations.degreeVec(12.73F, 34.085F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("thread_r_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(1.976F, 14.958F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(12.571F, 25.471F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-9.745F, -30.701F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-6.548F, -6.497F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(13.792F, 34.716F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-1.976F, -14.958F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-12.571F, -25.471F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(9.745F, 30.701F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(6.548F, 6.497F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(-13.792F, -34.716F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1F, KeyframeAnimations.degreeVec(1.976F, 14.958F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("thread_l_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(11.781F, 27.416F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(-10.834F, -29.164F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-5.085F, -9.392F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(13.977F, 34.968F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-3.554F, -12.219F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-11.781F, -27.416F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(10.834F, 29.164F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(5.085F, 9.392F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-13.977F, -34.968F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(3.554F, 12.219F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1F, KeyframeAnimations.degreeVec(11.781F, 27.416F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("chel_r", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, -35F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(0F, -35F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(0F, -35F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(0F, -35F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("chel_l", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 35F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(0F, 35F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(0F, 35F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(0F, 35F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("leg_r1_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-5F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(45F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-5F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(45F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-5F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(45F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-5F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(45F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-5F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(45F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-5F, 25F, 0F), AnimationChannel.Interpolations.LINEAR)));
	}

	private static AnimationDefinition.Builder struggle_1(AnimationDefinition.Builder b) {
		return b
			.addAnimation("leg_r1_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("leg_l1_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(45F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(-5F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(45F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-5F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(45F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-5F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(45F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(-5F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(45F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(-5F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1F, KeyframeAnimations.degreeVec(45F, -25F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("leg_l1_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("leg_r2_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(45F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(-5F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(45F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-5F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(45F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-5F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(45F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(-5F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(45F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(-5F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1F, KeyframeAnimations.degreeVec(45F, 25F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("leg_r2_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("leg_l2_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-5F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(45F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-5F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(45F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-5F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(45F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-5F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(45F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-5F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(45F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-5F, -25F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("leg_l2_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("leg_r3_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-5F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(45F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-5F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(45F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-5F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(45F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-5F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(45F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-5F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(45F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-5F, 25F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("leg_r3_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("leg_l3_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(45F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(-5F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(45F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-5F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(45F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-5F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(45F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(-5F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(45F, -25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(-5F, 25F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1F, KeyframeAnimations.degreeVec(45F, -25F, 0F), AnimationChannel.Interpolations.LINEAR)));
	}

	private static AnimationDefinition.Builder struggle_2(AnimationDefinition.Builder b) {
		return b
			.addAnimation("leg_l3_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)));
	}

	private static AnimationDefinition.Builder burst_0(AnimationDefinition.Builder b) {
		return b
			.addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
				new Keyframe(0F, KeyframeAnimations.posVec(0F, 0.493F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.posVec(0F, 3.225F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.posVec(0F, 1F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.posVec(0F, 1F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("abdomen", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("chel_r", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(0F, -40F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(0F, 10F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, 10F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("chel_l", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(0F, 40F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(0F, -10F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, -10F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("leg_r1_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(-40F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(60F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(60F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("leg_r1_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(40F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-80F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-80F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("leg_l1_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(-40F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(60F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(60F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("leg_l1_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(40F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-80F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-80F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("leg_r2_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(-40F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(60F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(60F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("leg_r2_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(40F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-80F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-80F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("leg_l2_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(-40F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(60F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(60F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("leg_l2_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(40F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-80F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-80F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("leg_r3_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(-40F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(60F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(60F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("leg_r3_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(40F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-80F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-80F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("leg_l3_a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(-40F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(60F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(60F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("leg_l3_b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(40F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-80F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-80F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)));
	}
}
