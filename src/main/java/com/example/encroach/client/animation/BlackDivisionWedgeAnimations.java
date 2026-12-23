package com.example.encroach.client.animation;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

/**
 * 블랙 디비전 보스 웨지(black_division_wedge) 애니메이션 18개 — 사람 NPC(변이체 아님).
 * 자동 생성 — 동작 그림(anim/*.png)·틱 표(*_애니메이션.md)·.bbmodel 애니메이션과 같은 원본 데이터.
 * 값은 모델 기본 자세에 '더하는' 값. *_TICK 상수 = 서버에서 판정·발사·이벤트를 넣을 틱(애니메이션 시작 기준).
 */
public final class BlackDivisionWedgeAnimations {
	private BlackDivisionWedgeAnimations() {}

	public static final int IDLE_LENGTH_TICKS = 80;
	public static final int WALK_LENGTH_TICKS = 20;
	public static final int RUN_LENGTH_TICKS = 12;
	public static final int AIM_LENGTH_TICKS = 40;
	public static final int FIRE_LENGTH_TICKS = 6;
	public static final int LEAN_LEFT_LENGTH_TICKS = 20;
	public static final int LEAN_RIGHT_LENGTH_TICKS = 20;
	public static final int RELOAD_LENGTH_TICKS = 40;
	public static final int THROW_LENGTH_TICKS = 22;
	public static final int MELEE_LENGTH_TICKS = 16;
	public static final int HURT_LENGTH_TICKS = 8;
	public static final int DEATH_LENGTH_TICKS = 40;
	public static final int SIGNAL_LENGTH_TICKS = 24;
	public static final int TAUNT_LAUGH_LENGTH_TICKS = 30;
	public static final int HEAL_LENGTH_TICKS = 60;
	public static final int COUGH_LENGTH_TICKS = 30;
	public static final int JAM_CLEAR_LENGTH_TICKS = 30;
	public static final int INSPECT_LENGTH_TICKS = 40;
	public static final int FIRE_SHOT_TICK = 0;
	public static final int RELOAD_MAG_OUT_TICK = 10;
	public static final int RELOAD_MAG_IN_TICK = 26;
	public static final int THROW_RELEASE_TICK = 12;
	public static final int MELEE_HIT_TICK = 8;
	public static final int SIGNAL_POINT_TICK = 6;
	public static final int HEAL_HEALED_TICK = 48;
	public static final int JAM_CLEAR_TAP_TICK = 7;
	public static final int JAM_CLEAR_RACK_TICK = 15;

	/** 대기(반복 4초, 상체 층): 총을 비스듬히 아래로 든 로우 레디 · 숨쉬기 · 머리를 좌우로 살피며 둘러봄. */
	public static final AnimationDefinition IDLE = idle_0(AnimationDefinition.Builder.withLength(4F).looping()).build();

	/** 걷기(반복 1초, 다리 층 · 이동량으로 재생): 다리를 번갈아 내딛고 무릎을 뒤로 굽힘 · 엉덩이가 살짝 틀어지며 오르내림. 팔은 상체 층(대기 · 조준)이 맡음. */
	public static final AnimationDefinition WALK = walk_0(AnimationDefinition.Builder.withLength(1F).looping()).build();

	/** 달리기(반복 0.6초, 다리 층): 몸 전체를 앞으로 숙이고 크게 내딛고 무릎을 높이 굽힘 · 엉덩이가 더 크게 틀어지고 오르내림. 상체 층 조준 · 사격과 겹치면 달리며 사격(원문: 빠르게 이동하며 선제공격 · 분대 러시). */
	public static final AnimationDefinition RUN = run_0(AnimationDefinition.Builder.withLength(0.6F).looping()).build();

	/** 조준(반복 2초, 상체 층): 총을 어깨에 견착하고 두 팔을 앞으로 · 몸을 살짝 숙이고 머리를 조준선에 붙임 · 흔들림은 아주 작게(원문: 초인적 반응 · 머리를 노림). */
	public static final AnimationDefinition AIM = aim_0(AnimationDefinition.Builder.withLength(2F).looping()).build();

	/** 사격(6틱, 상체 층): 0틱 발사(◆ SHOT) — 총구가 튀어 올라 팔 · 몸이 뒤로 밀림 → 6틱 조준 자세로 복귀. 연사는 발사마다 다시 시작. */
	public static final AnimationDefinition FIRE = fire_0(AnimationDefinition.Builder.withLength(0.3F)).build();

	/** 린 왼쪽(반복 1초, 상체 층): 조준 자세로 상체를 왼쪽으로 크게 기울여 엄폐물 모서리 밖으로 각을 엶 · 머리는 반대로 세워 수평 유지(원문: 공격적 피킹). 다리는 다리 층. */
	public static final AnimationDefinition LEAN_LEFT = lean_left_0(AnimationDefinition.Builder.withLength(1F).looping()).build();

	/** 린 오른쪽(반복 1초, 상체 층): 조준 자세로 상체를 오른쪽으로 크게 기울여 엄폐물 모서리 밖으로 각을 엶 · 머리는 반대로 세워 수평 유지(원문: 공격적 피킹). 다리는 다리 층. */
	public static final AnimationDefinition LEAN_RIGHT = lean_right_0(AnimationDefinition.Builder.withLength(1F).looping()).build();

	/** 재장전(40틱, 상체 층): 0~6 총을 내려 비스듬히 눕히고 탄창을 봄 → 10틱 빈 탄창을 뽑아 버림(◆ MAG_OUT) → 18틱 왼손을 허리(벨트)로 내려 새 탄창 → 26틱 끼움(◆ MAG_IN) → 32~40 다시 견착. */
	public static final AnimationDefinition RELOAD = reload_0(AnimationDefinition.Builder.withLength(2F)).build();

	/** 수류탄 투척(22틱, 상체 층): 0~4 총을 왼쪽으로 돌리고 오른손으로 수류탄을 뽑음 → 9틱 몸을 틀며 오른팔을 머리 뒤로 젖힘(예비동작) → 12틱 앞으로 던짐(◆ RELEASE, LINEAR) → 16~22 팔로스루 후 로우 레디(원문: 섬광탄 · 최루탄 먼저 투척 → 분대 러시). */
	public static final AnimationDefinition THROW = throw_0(AnimationDefinition.Builder.withLength(1.1F)).build();

	/** 근접(16틱, 상체 층): 0~5 토마호크를 든 오른팔을 머리 위로 치켜들고 몸을 틈(예비동작) → 8틱 앞으로 내려찍음(◆ HIT, LINEAR) · 몸이 앞으로 숙여짐 → 11~16 로우 레디로. 토마호크는 TacGear 아이템을 오른손에(총 대신). */
	public static final AnimationDefinition MELEE = melee_0(AnimationDefinition.Builder.withLength(0.8F)).build();

	/** 피격(8틱, 맨 위에 겹침): 맞은 순간 상체가 뒤로 젖혀지고 머리가 꺾였다 돌아옴. */
	public static final AnimationDefinition HURT = hurt_0(AnimationDefinition.Builder.withLength(0.4F)).build();

	/** 사망(40틱 · 유지, 단독): 0~6 총을 맞고 휘청(상체 · 머리 젖혀짐) → 16틱 왼무릎이 앞으로 꺾이며 주저앉음 → 28~32틱 뒤로 쓰러져 등을 대고 누움(32틱 땅에 닿음) · 왼무릎은 세우고 오른다리는 뻗음 · 팔은 옆으로 벌어짐 → 40틱 턱이 가슴 쪽으로 숙여지고 고개가 옆으로 돌아간 채 굳음(머리가 몸통보다 두꺼워 머리 뒤통수가 바닥에 닿고 몸통은 2px 뜸). 총은 엔티티가 떨어뜨림. */
	public static final AnimationDefinition DEATH = death_0(AnimationDefinition.Builder.withLength(2F)).build();

	/** 손짓 지시(24틱, 상체 층): 오른손은 총을 견착한 채, 왼손을 총에서 떼어 6틱 앞을 가리킴(◆ POINT — 대사 시작) · 고개도 그쪽 → 9~17틱 손을 앞으로 두 번 흔들어 "가 · 움직여" 신호 → 24틱 다시 총을 잡음. 대사: 이동 · 측면 · 위치 사수 · 엄호 · 적 발견 보고 · 오인 사격 중지. */
	public static final AnimationDefinition SIGNAL = signal_0(AnimationDefinition.Builder.withLength(1.2F)).build();

	/** 도발 웃음(30틱, 상체 층): 총을 로우 레디로 든 채 고개를 뒤로 젖히고 어깨 · 가슴이 2틱마다 들썩임(웃음) → 30틱 로우 레디. 대사: 웃음 소리 · "Goodbye boys." 같은 도발. */
	public static final AnimationDefinition TAUNT_LAUGH = taunt_laugh_0(AnimationDefinition.Builder.withLength(1.5F)).build();

	/** 치료(60틱, 상체 층): 0~8 총을 오른쪽 아래로 내리고 몸 · 고개를 숙임 → 12~44틱 왼손으로 허벅지에 붕대를 감는 듯 원을 그리며 움직임 → 48틱 다 감음(◆ HEALED — 체력 회복 시점) → 54~60 로우 레디. 대사: "Patching up." · "Healing." · "Need a medkit!" 등. */
	public static final AnimationDefinition HEAL = heal_0(AnimationDefinition.Builder.withLength(3F)).build();

	/** 가스 기침(30틱, 상체 층): 왼손을 올려 입을 가리고 7 · 13 · 19틱에 몸이 앞으로 꺾이며 기침(세 번) → 30틱 로우 레디. 방독면(M53A1)을 쓰고 있지 않을 때만 재생(사용자 확정 — 엔티티가 판단). */
	public static final AnimationDefinition COUGH = cough_0(AnimationDefinition.Builder.withLength(1.5F)).build();

	/** 고장 조치(30틱, 상체 층): 0~4 총을 살짝 눕혀 내려 보고 → 7틱 왼손으로 탄창 밑을 침(◆ TAP) → 11틱 장전 손잡이를 잡고 → 15틱 뒤로 당김(◆ RACK) → 30틱 다시 견착. 대사: "Weapon's jammed!" · "Malfunction!" · "Clearing jam!" 등. */
	public static final AnimationDefinition JAM_CLEAR = jam_clear_0(AnimationDefinition.Builder.withLength(1.5F)).build();

	/** 시체 확인(40틱, 상체 층): 0~8 총구를 발밑으로 향하고 몸을 숙여 내려다봄 → 20~30틱 고개를 좌우로 돌려 살핌 → 40틱 로우 레디. 대사: "Body here." · "Got a corpse." · "Check the body." 등. */
	public static final AnimationDefinition INSPECT = inspect_0(AnimationDefinition.Builder.withLength(2F)).build();

	private static AnimationDefinition.Builder idle_0(AnimationDefinition.Builder b) {
		return b
			.addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(0.705F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(1.141F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(1.141F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(0.705F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(-0.705F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.8F, KeyframeAnimations.degreeVec(-1.141F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(3.2F, KeyframeAnimations.degreeVec(-1.141F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(3.6F, KeyframeAnimations.degreeVec(-0.705F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-0.882F, -3.804F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-1.427F, -2.351F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(-1.427F, 2.351F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(-0.882F, 3.804F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(0.882F, -3.804F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.8F, KeyframeAnimations.degreeVec(1.427F, -2.351F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(3.2F, KeyframeAnimations.degreeVec(1.427F, 2.351F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(3.6F, KeyframeAnimations.degreeVec(0.882F, 3.804F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-34F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-34.882F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-35.427F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(-35.427F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(-34.882F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-34F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(-33.118F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.8F, KeyframeAnimations.degreeVec(-32.573F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(3.2F, KeyframeAnimations.degreeVec(-32.573F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(3.6F, KeyframeAnimations.degreeVec(-33.118F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(4F, KeyframeAnimations.degreeVec(-34F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.8F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(3.2F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(3.6F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(4F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-42F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-42.882F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-43.427F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(-43.427F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(-42.882F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-42F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(-41.118F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.8F, KeyframeAnimations.degreeVec(-40.573F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(3.2F, KeyframeAnimations.degreeVec(-40.573F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(3.6F, KeyframeAnimations.degreeVec(-41.118F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(4F, KeyframeAnimations.degreeVec(-42F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.8F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(3.2F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(3.6F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(4F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)));
	}

	private static AnimationDefinition.Builder walk_0(AnimationDefinition.Builder b) {
		return b
			.addAnimation("body_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(0F, -1.763F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(0F, -2.853F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(0F, -2.853F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, -1.763F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(0F, 1.763F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, 2.853F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, 2.853F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(0F, 1.763F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("body_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
				new Keyframe(0F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.1F, KeyframeAnimations.posVec(0F, -0.276F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.posVec(0F, -0.724F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.posVec(0F, -0.724F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.posVec(0F, -0.276F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.posVec(0F, -0.276F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.7F, KeyframeAnimations.posVec(0F, -0.724F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.posVec(0F, -0.724F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.9F, KeyframeAnimations.posVec(0F, -0.276F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(-16.458F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-26.63F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-26.63F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-16.458F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(16.458F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(26.63F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(26.63F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(16.458F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_leg_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(31.417F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(30.988F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(24.835F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(15.306F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(6.043F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.583F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(1.012F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(7.165F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(16.694F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(25.957F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(31.417F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(16.458F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(26.63F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(26.63F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(16.458F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-16.458F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(-26.63F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-26.63F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(-16.458F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_leg_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0.583F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(1.012F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(7.165F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(16.694F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(25.957F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(31.417F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(30.988F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(24.835F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(15.306F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(6.043F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(0.583F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)));
	}

	private static AnimationDefinition.Builder run_0(AnimationDefinition.Builder b) {
		return b
			.addAnimation("body_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.05F, KeyframeAnimations.degreeVec(8F, -2.5F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(8F, -4.33F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.15F, KeyframeAnimations.degreeVec(8F, -5F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(8F, -4.33F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(8F, -2.5F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.35F, KeyframeAnimations.degreeVec(8F, 2.5F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(8F, 4.33F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.45F, KeyframeAnimations.degreeVec(8F, 5F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(8F, 4.33F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.55F, KeyframeAnimations.degreeVec(8F, 2.5F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("body_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
				new Keyframe(0F, KeyframeAnimations.posVec(0F, 0F, -0.6F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.05F, KeyframeAnimations.posVec(0F, -0.45F, -0.6F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.1F, KeyframeAnimations.posVec(0F, -1.35F, -0.6F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.15F, KeyframeAnimations.posVec(0F, -1.8F, -0.6F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.posVec(0F, -1.35F, -0.6F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.posVec(0F, -0.45F, -0.6F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.posVec(0F, 0F, -0.6F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.35F, KeyframeAnimations.posVec(0F, -0.45F, -0.6F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.posVec(0F, -1.35F, -0.6F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.45F, KeyframeAnimations.posVec(0F, -1.8F, -0.6F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.posVec(0F, -1.35F, -0.6F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.55F, KeyframeAnimations.posVec(0F, -0.45F, -0.6F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.posVec(0F, 0F, -0.6F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.05F, KeyframeAnimations.degreeVec(-31F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(-47.837F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.15F, KeyframeAnimations.degreeVec(-54F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-47.837F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-31F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.35F, KeyframeAnimations.degreeVec(15F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(31.837F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.45F, KeyframeAnimations.degreeVec(38F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(31.837F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.55F, KeyframeAnimations.degreeVec(15F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_leg_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(59.563F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.05F, KeyframeAnimations.degreeVec(58.152F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(49.198F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.15F, KeyframeAnimations.degreeVec(35.099F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(19.634F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(6.947F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(0.437F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.35F, KeyframeAnimations.degreeVec(1.848F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(10.802F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.45F, KeyframeAnimations.degreeVec(24.901F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(40.366F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.55F, KeyframeAnimations.degreeVec(53.053F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(59.563F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.05F, KeyframeAnimations.degreeVec(15F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(31.837F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.15F, KeyframeAnimations.degreeVec(38F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(31.837F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(15F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.35F, KeyframeAnimations.degreeVec(-31F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-47.837F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.45F, KeyframeAnimations.degreeVec(-54F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-47.837F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.55F, KeyframeAnimations.degreeVec(-31F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_leg_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0.437F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.05F, KeyframeAnimations.degreeVec(1.848F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(10.802F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.15F, KeyframeAnimations.degreeVec(24.901F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(40.366F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(53.053F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(59.563F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.35F, KeyframeAnimations.degreeVec(58.152F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(49.198F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.45F, KeyframeAnimations.degreeVec(35.099F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(19.634F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.55F, KeyframeAnimations.degreeVec(6.947F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(0.437F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)));
	}

	private static AnimationDefinition.Builder aim_0(AnimationDefinition.Builder b) {
		return b
			.addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(3.571F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(3.353F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(2.647F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(2.429F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(-3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(-3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-86F, -6.6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-86.761F, -6.185F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-86.47F, -5.515F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(-85.53F, -5.515F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(-85.239F, -6.185F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-86F, -6.6F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-82F, 38F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-82.761F, 38F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-82.47F, 38F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(-81.53F, 38F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(-81.239F, 38F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-82F, 38F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)));
	}

	private static AnimationDefinition.Builder fire_0(AnimationDefinition.Builder b) {
		return b
			.addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0.5F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.05F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-5F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.05F, KeyframeAnimations.degreeVec(-5F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-91F, -6F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.05F, KeyframeAnimations.degreeVec(-92F, -6F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-86F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.05F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-86F, 38F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.05F, KeyframeAnimations.degreeVec(-87F, 38F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-82F, 38F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.05F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)));
	}

	private static AnimationDefinition.Builder lean_left_0(AnimationDefinition.Builder b) {
		return b
			.addAnimation("body_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 5F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(0F, 0F, 5F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(0F, 0F, 5F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(0F, 0F, 5F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(0F, 0F, 5F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(3F, 6F, 24F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(3F, 6F, 24.6F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(3F, 6F, 24F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(3F, 6F, 23.4F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(3F, 6F, 24F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-3F, -4F, -16F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-3F, -4F, -16F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-3F, -4F, -16F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-3F, -4F, -16F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-3F, -4F, -16F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-86F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-86.6F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-86F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-85.4F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-86F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-82F, 38F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-82F, 38F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-82F, 38F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-82F, 38F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-82F, 38F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, -5F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(0F, 0F, -5F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(0F, 0F, -5F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(0F, 0F, -5F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(0F, 0F, -5F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, -5F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(0F, 0F, -5F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(0F, 0F, -5F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(0F, 0F, -5F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(0F, 0F, -5F), AnimationChannel.Interpolations.CATMULLROM)));
	}

	private static AnimationDefinition.Builder lean_right_0(AnimationDefinition.Builder b) {
		return b
			.addAnimation("body_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, -5F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(0F, 0F, -5F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(0F, 0F, -5F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(0F, 0F, -5F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(0F, 0F, -5F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(3F, -6F, -24F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(3F, -6F, -23.4F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(3F, -6F, -24F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(3F, -6F, -24.6F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(3F, -6F, -24F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-3F, 4F, 16F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-3F, 4F, 16F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-3F, 4F, 16F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-3F, 4F, 16F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-3F, 4F, 16F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-86F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-86.6F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-86F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-85.4F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-86F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-82F, 38F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-82F, 38F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-82F, 38F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-82F, 38F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-82F, 38F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 5F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(0F, 0F, 5F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(0F, 0F, 5F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(0F, 0F, 5F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(0F, 0F, 5F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 5F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(0F, 0F, 5F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(0F, 0F, 5F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(0F, 0F, 5F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(0F, 0F, 5F), AnimationChannel.Interpolations.CATMULLROM)));
	}

	private static AnimationDefinition.Builder reload_0(AnimationDefinition.Builder b) {
		return b
			.addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(3F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.3F, KeyframeAnimations.degreeVec(3F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-15F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-17F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(-19F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.3F, KeyframeAnimations.degreeVec(-15F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(-7F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-86F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-58F, -12F, -12F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-56F, -12F, -14F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(-56F, -12F, -14F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.3F, KeyframeAnimations.degreeVec(-58F, -12F, -12F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(-78F, -8F, -4F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-86F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-22F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(-22F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.3F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-82F, 38F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-52F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-20F, 18F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(-12F, 14F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.3F, KeyframeAnimations.degreeVec(-48F, 28F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(-76F, 38F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-82F, 38F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-22F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-42F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(-52F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.3F, KeyframeAnimations.degreeVec(-28F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)));
	}

	private static AnimationDefinition.Builder throw_0(AnimationDefinition.Builder b) {
		return b
			.addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-2F, -10F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.45F, KeyframeAnimations.degreeVec(-6F, -24F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(12F, 16F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(8F, 10F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.1F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.45F, KeyframeAnimations.degreeVec(0F, 16F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-4F, -10F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.1F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-34F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-20F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.45F, KeyframeAnimations.degreeVec(-160F, 10F, 8F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-78F, -6F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-40F, -8F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.1F, KeyframeAnimations.degreeVec(-34F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.45F, KeyframeAnimations.degreeVec(-50F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-4F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.1F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-42F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-50F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.45F, KeyframeAnimations.degreeVec(-70F, 20F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-20F, 10F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-24F, 16F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.1F, KeyframeAnimations.degreeVec(-42F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.45F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-26F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.1F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)));
	}

	private static AnimationDefinition.Builder melee_0(AnimationDefinition.Builder b) {
		return b
			.addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-5F, -14F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(16F, 10F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.55F, KeyframeAnimations.degreeVec(12F, 8F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(4F, 8F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-8F, -6F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.55F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-34F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-168F, -6F, 6F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-34F, -2F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.55F, KeyframeAnimations.degreeVec(-24F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-34F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-36F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.55F, KeyframeAnimations.degreeVec(-6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-42F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-30F, 20F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-20F, 10F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.55F, KeyframeAnimations.degreeVec(-22F, 12F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-42F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.25F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.55F, KeyframeAnimations.degreeVec(-24F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)));
	}

	private static AnimationDefinition.Builder hurt_0(AnimationDefinition.Builder b) {
		return b
			.addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(-7F, -4F, -3F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(-9F, 6F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(6F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.1F, KeyframeAnimations.degreeVec(6F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)));
	}

	private static AnimationDefinition.Builder death_0(AnimationDefinition.Builder b) {
		return b
			.addAnimation("body_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.1F, KeyframeAnimations.degreeVec(-50F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.3F, KeyframeAnimations.degreeVec(-75F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.4F, KeyframeAnimations.degreeVec(-86F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(-90F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-90F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("body_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
				new Keyframe(0F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.posVec(0F, 0.4F, 1F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.1F, KeyframeAnimations.posVec(0F, -2.6F, 2.4F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.3F, KeyframeAnimations.posVec(0F, -6.8F, 3.4F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.4F, KeyframeAnimations.posVec(0F, -7.6F, 4F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.posVec(0F, -8F, 4F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2F, KeyframeAnimations.posVec(0F, -8F, 4F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-10F, -8F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-14F, -8F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.1F, KeyframeAnimations.degreeVec(-10F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.3F, KeyframeAnimations.degreeVec(-6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.4F, KeyframeAnimations.degreeVec(-4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-14F, -10F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-16F, -12F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.1F, KeyframeAnimations.degreeVec(-14F, -18F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.3F, KeyframeAnimations.degreeVec(-12F, -22F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.4F, KeyframeAnimations.degreeVec(14F, -14F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(26F, -10F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2F, KeyframeAnimations.degreeVec(30F, -10F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(10F, 0F, 10F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(30F, 0F, 20F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.1F, KeyframeAnimations.degreeVec(20F, 0F, 26F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.3F, KeyframeAnimations.degreeVec(12F, 0F, 30F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.4F, KeyframeAnimations.degreeVec(10F, 0F, 30F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(8F, 0F, 32F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2F, KeyframeAnimations.degreeVec(8F, 0F, 33F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(14F, 0F, -10F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(30F, 0F, -20F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.1F, KeyframeAnimations.degreeVec(24F, 0F, -24F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.3F, KeyframeAnimations.degreeVec(18F, 0F, -28F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.4F, KeyframeAnimations.degreeVec(16F, 0F, -28F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(12F, 0F, -30F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2F, KeyframeAnimations.degreeVec(12F, 0F, -31F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.1F, KeyframeAnimations.degreeVec(0F, 0F, 2F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.3F, KeyframeAnimations.degreeVec(-2F, 0F, 3F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.4F, KeyframeAnimations.degreeVec(-2F, 0F, 3F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(-2F, 0F, 3F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-2F, 0F, 3F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_leg_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.1F, KeyframeAnimations.degreeVec(2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.3F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-40F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.1F, KeyframeAnimations.degreeVec(-38F, 0F, -2F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.3F, KeyframeAnimations.degreeVec(-36F, 0F, -4F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.4F, KeyframeAnimations.degreeVec(-36F, 0F, -4F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(-34F, 0F, -4F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-30F, 0F, -4F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_leg_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(70F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.1F, KeyframeAnimations.degreeVec(66F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.3F, KeyframeAnimations.degreeVec(62F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.4F, KeyframeAnimations.degreeVec(62F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(60F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2F, KeyframeAnimations.degreeVec(54F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)));
	}

	private static AnimationDefinition.Builder signal_0(AnimationDefinition.Builder b) {
		return b
			.addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(3F, -6F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.45F, KeyframeAnimations.degreeVec(3F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.55F, KeyframeAnimations.degreeVec(3F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.65F, KeyframeAnimations.degreeVec(3F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(3F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.85F, KeyframeAnimations.degreeVec(3F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-3F, -8F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-3F, -12F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.45F, KeyframeAnimations.degreeVec(-3F, -12F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.55F, KeyframeAnimations.degreeVec(-3F, -12F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.65F, KeyframeAnimations.degreeVec(-3F, -12F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-3F, -12F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.85F, KeyframeAnimations.degreeVec(-3F, -12F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(-3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-86F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-86F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-86F, -6F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.45F, KeyframeAnimations.degreeVec(-86F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.55F, KeyframeAnimations.degreeVec(-86F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.65F, KeyframeAnimations.degreeVec(-86F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-86F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.85F, KeyframeAnimations.degreeVec(-86F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(-86F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.45F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.55F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.65F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.85F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-82F, 38F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-92F, 8F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-100F, -14F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.45F, KeyframeAnimations.degreeVec(-100F, -14F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.55F, KeyframeAnimations.degreeVec(-74F, -14F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.65F, KeyframeAnimations.degreeVec(-100F, -14F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-74F, -14F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.85F, KeyframeAnimations.degreeVec(-100F, -14F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(-82F, 38F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.45F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.55F, KeyframeAnimations.degreeVec(-24F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.65F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-24F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.85F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)));
	}

	private static AnimationDefinition.Builder taunt_laugh_0(AnimationDefinition.Builder b) {
		return b
			.addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.1F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(18F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(26F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(18F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(26F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(18F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(26F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(18F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(26F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(18F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.1F, KeyframeAnimations.degreeVec(26F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(18F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-34F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-37F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-31F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-37F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-31F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-37F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(-31F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-37F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(-31F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-37F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.1F, KeyframeAnimations.degreeVec(-31F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(-37F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-34F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.1F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-42F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-45F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-39F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-45F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-39F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-45F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(-39F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-45F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(-39F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-45F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.1F, KeyframeAnimations.degreeVec(-39F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(-45F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-42F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.3F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.5F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.7F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.9F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.1F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)));
	}

	private static AnimationDefinition.Builder heal_0(AnimationDefinition.Builder b) {
		return b
			.addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.4F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.8F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.2F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.7F, KeyframeAnimations.degreeVec(6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(3F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.4F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.8F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.2F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.7F, KeyframeAnimations.degreeVec(-8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(3F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-34F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-14F, 0F, 14F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-14F, 0F, 14F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-14F, 0F, 14F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-14F, 0F, 14F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(-14F, 0F, 14F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.4F, KeyframeAnimations.degreeVec(-14F, 0F, 14F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(-14F, 0F, 14F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.8F, KeyframeAnimations.degreeVec(-14F, 0F, 14F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-14F, 0F, 14F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.2F, KeyframeAnimations.degreeVec(-14F, 0F, 14F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(-14F, 0F, 14F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.7F, KeyframeAnimations.degreeVec(-34F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(3F, KeyframeAnimations.degreeVec(-34F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.4F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.8F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.2F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.7F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(3F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-42F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-10F, 16F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(2F, 4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-18F, 24F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(2F, 4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(-18F, 24F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.4F, KeyframeAnimations.degreeVec(2F, 4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(-18F, 24F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.8F, KeyframeAnimations.degreeVec(2F, 4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-18F, 24F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.2F, KeyframeAnimations.degreeVec(2F, 4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(-8F, 14F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.7F, KeyframeAnimations.degreeVec(-42F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(3F, KeyframeAnimations.degreeVec(-42F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-24F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.6F, KeyframeAnimations.degreeVec(-34F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.8F, KeyframeAnimations.degreeVec(-18F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-34F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.2F, KeyframeAnimations.degreeVec(-18F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.4F, KeyframeAnimations.degreeVec(-34F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.6F, KeyframeAnimations.degreeVec(-18F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.8F, KeyframeAnimations.degreeVec(-34F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-18F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.2F, KeyframeAnimations.degreeVec(-34F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2.4F, KeyframeAnimations.degreeVec(-24F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(2.7F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(3F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)));
	}

	private static AnimationDefinition.Builder cough_0(AnimationDefinition.Builder b) {
		return b
			.addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.35F, KeyframeAnimations.degreeVec(20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.45F, KeyframeAnimations.degreeVec(8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.65F, KeyframeAnimations.degreeVec(20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.95F, KeyframeAnimations.degreeVec(20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.05F, KeyframeAnimations.degreeVec(8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.3F, KeyframeAnimations.degreeVec(4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.35F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.45F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.65F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.95F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.05F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.3F, KeyframeAnimations.degreeVec(-6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-34F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-34F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.35F, KeyframeAnimations.degreeVec(-30F, -4F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.45F, KeyframeAnimations.degreeVec(-34F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.65F, KeyframeAnimations.degreeVec(-30F, -4F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-34F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.95F, KeyframeAnimations.degreeVec(-30F, -4F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.05F, KeyframeAnimations.degreeVec(-34F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.3F, KeyframeAnimations.degreeVec(-34F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-34F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.35F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.45F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.65F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.95F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.05F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.3F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-42F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-108F, 72F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.35F, KeyframeAnimations.degreeVec(-108F, 72F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.45F, KeyframeAnimations.degreeVec(-108F, 72F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.65F, KeyframeAnimations.degreeVec(-108F, 72F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-108F, 72F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.95F, KeyframeAnimations.degreeVec(-108F, 72F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.05F, KeyframeAnimations.degreeVec(-108F, 72F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.3F, KeyframeAnimations.degreeVec(-42F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-42F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-148F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.35F, KeyframeAnimations.degreeVec(-148F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.45F, KeyframeAnimations.degreeVec(-148F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.65F, KeyframeAnimations.degreeVec(-148F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-148F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.95F, KeyframeAnimations.degreeVec(-148F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(1.05F, KeyframeAnimations.degreeVec(-148F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.3F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)));
	}

	private static AnimationDefinition.Builder jam_clear_0(AnimationDefinition.Builder b) {
		return b
			.addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.35F, KeyframeAnimations.degreeVec(4F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.55F, KeyframeAnimations.degreeVec(4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(4F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.95F, KeyframeAnimations.degreeVec(4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.35F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.55F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.95F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-86F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-70F, -10F, -16F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.35F, KeyframeAnimations.degreeVec(-70F, -10F, -16F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.55F, KeyframeAnimations.degreeVec(-70F, -10F, -16F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-70F, -10F, -16F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.95F, KeyframeAnimations.degreeVec(-70F, -10F, -16F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-86F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.35F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.55F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.95F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-82F, 38F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-40F, 20F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.35F, KeyframeAnimations.degreeVec(-56F, 26F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.55F, KeyframeAnimations.degreeVec(-84F, 14F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-70F, 8F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.95F, KeyframeAnimations.degreeVec(-70F, 20F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-82F, 38F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.2F, KeyframeAnimations.degreeVec(-50F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.35F, KeyframeAnimations.degreeVec(-62F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.55F, KeyframeAnimations.degreeVec(-40F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.75F, KeyframeAnimations.degreeVec(-60F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
				new Keyframe(0.95F, KeyframeAnimations.degreeVec(-30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)));
	}

	private static AnimationDefinition.Builder inspect_0(AnimationDefinition.Builder b) {
		return b
			.addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(34F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(36F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(34F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-34F, 6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-36F, -12F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-34F, 10F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-34F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-52F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-52F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-52F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-34F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("right_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-42F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-56F, 32F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-56F, 32F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-56F, 32F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-42F, 30F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("left_arm_lower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
				new Keyframe(0F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(0.4F, KeyframeAnimations.degreeVec(-26F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1F, KeyframeAnimations.degreeVec(-26F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(1.5F, KeyframeAnimations.degreeVec(-26F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
				new Keyframe(2F, KeyframeAnimations.degreeVec(-44F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)));
	}
}
