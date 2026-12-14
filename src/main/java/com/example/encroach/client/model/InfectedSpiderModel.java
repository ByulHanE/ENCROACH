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
import com.example.encroach.client.animation.InfectedSpiderAnimations;

/**
 * infected_spider — 자동 생성 모델 (Blockbench 좌표 → NeoForge 1.21.1).
 * 같은 폴더의 infected_spider.bbmodel 과 내용이 같다. 텍스처: textures/infected_spider.png (256x256).
 * 뼈 이름·회전 중심은 README.md 의 표를 따른다. 애니메이션은 InfectedSpiderAnimations(키프레임)를 setupAnim 에서 재생한다.
 * modid(LAYER_LOCATION 네임스페이스)와 패키지는 실제 모드에 맞게 바꿀 것.
 */
public class InfectedSpiderModel<T extends Entity & InfectedSpiderModel.Animated> extends HierarchicalModel<T> {
	/** 엔티티가 구현할 것. 상태는 서버가 동작을 시작하는 그 틱에 엔티티 이벤트로 클라이언트에서 start(tickCount). */
	public interface Animated {
		AnimationState idleState();      // 멈춰 있을 때 반복 (움직이면 stop)
		AnimationState biteState();      // 공격① BITE_HIT_TICK 에 판정
		AnimationState stabState();      // 공격② STAB_HIT_TICK 에 판정
		AnimationState webState();       // 공격③ WEB_FIRE_TICK 에 투사체 발사
		AnimationState hoistState();     // 공격④ 천장 끌어올리기 (반복, 끝나면 stop)
		AnimationState cocoonState();    // 고치 감싸기 (반복, 끝나면 stop)
		AnimationState hurtState();      // 피격 (hurt 이벤트마다 start)
		AnimationState deathState();     // 사망 (마지막 자세 유지)
		boolean isRunning();             // 추격·돌진 중 → RUN
		boolean isClimbing();            // 벽·천장에 붙어 있음 → CLIMB (렌더러가 몸을 면 쪽으로 세움)
	}

	public static final ModelLayerLocation LAYER_LOCATION =
			new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "infected_spider"), "main");
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart mouth_eye;
	private final ModelPart chLo;
	private final ModelPart chLi;
	private final ModelPart chRi;
	private final ModelPart chRo;
	private final ModelPart palp_l_1;
	private final ModelPart palp_l_2;
	private final ModelPart palp_r_1;
	private final ModelPart palp_r_2;
	private final ModelPart abdomen;
	private final ModelPart back_flesh;
	private final ModelPart bt0_1;
	private final ModelPart bt0_2;
	private final ModelPart bt0_3;
	private final ModelPart bt1_1;
	private final ModelPart bt1_2;
	private final ModelPart bt1_3;
	private final ModelPart bt2_1;
	private final ModelPart bt2_2;
	private final ModelPart bt2_3;
	private final ModelPart bt3_1;
	private final ModelPart bt3_2;
	private final ModelPart bt3_3;
	private final ModelPart bt4_1;
	private final ModelPart bt4_2;
	private final ModelPart bt4_3;
	private final ModelPart bt5_1;
	private final ModelPart bt5_2;
	private final ModelPart bt5_3;
	private final ModelPart sp0_1;
	private final ModelPart sp0_2;
	private final ModelPart sp1_1;
	private final ModelPart sp1_2;
	private final ModelPart sp2_1;
	private final ModelPart sp2_2;
	private final ModelPart sp3_1;
	private final ModelPart sp3_2;
	private final ModelPart leg_r4_coxa;
	private final ModelPart leg_r4_femur;
	private final ModelPart leg_r4_patella;
	private final ModelPart leg_r4_tibia;
	private final ModelPart leg_r4_meta;
	private final ModelPart leg_r4_tarsus;
	private final ModelPart leg_l4_coxa;
	private final ModelPart leg_l4_femur;
	private final ModelPart leg_l4_patella;
	private final ModelPart leg_l4_tibia;
	private final ModelPart leg_l4_meta;
	private final ModelPart leg_l4_tarsus;
	private final ModelPart leg_l4_vine_1;
	private final ModelPart leg_l4_vine_2;
	private final ModelPart leg_l4_vine_3;
	private final ModelPart leg_l4_vine_4;
	private final ModelPart leg_r3_coxa;
	private final ModelPart leg_r3_femur;
	private final ModelPart leg_r3_patella;
	private final ModelPart leg_r3_tibia;
	private final ModelPart leg_r3_meta;
	private final ModelPart leg_r3_tarsus;
	private final ModelPart leg_r3_vine_1;
	private final ModelPart leg_r3_vine_2;
	private final ModelPart leg_r3_vine_3;
	private final ModelPart leg_r3_vine_4;
	private final ModelPart leg_l3_coxa;
	private final ModelPart leg_l3_femur;
	private final ModelPart leg_l3_patella;
	private final ModelPart leg_l3_tibia;
	private final ModelPart leg_l3_meta;
	private final ModelPart leg_l3_tarsus;
	private final ModelPart leg_r2_coxa;
	private final ModelPart leg_r2_femur;
	private final ModelPart leg_r2_patella;
	private final ModelPart leg_r2_tibia;
	private final ModelPart leg_r2_meta;
	private final ModelPart leg_r2_tarsus;
	private final ModelPart leg_l2_coxa;
	private final ModelPart leg_l2_femur;
	private final ModelPart leg_l2_patella;
	private final ModelPart leg_l2_tibia;
	private final ModelPart leg_l2_meta;
	private final ModelPart leg_l2_tarsus;
	private final ModelPart leg_l2_vine_1;
	private final ModelPart leg_l2_vine_2;
	private final ModelPart leg_l2_vine_3;
	private final ModelPart leg_l2_vine_4;
	private final ModelPart leg_r1_coxa;
	private final ModelPart leg_r1_femur;
	private final ModelPart leg_r1_patella;
	private final ModelPart leg_r1_tibia;
	private final ModelPart leg_r1_meta;
	private final ModelPart leg_r1_tarsus;
	private final ModelPart leg_r1_vine_1;
	private final ModelPart leg_r1_vine_2;
	private final ModelPart leg_r1_vine_3;
	private final ModelPart leg_r1_vine_4;
	private final ModelPart leg_l1_coxa;
	private final ModelPart leg_l1_femur;
	private final ModelPart leg_l1_patella;
	private final ModelPart leg_l1_tibia;
	private final ModelPart leg_l1_meta;
	private final ModelPart leg_l1_tarsus;

	public InfectedSpiderModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.head = this.body.getChild("head");
		this.mouth_eye = this.head.getChild("mouth_eye");
		this.chLo = this.head.getChild("chLo");
		this.chLi = this.head.getChild("chLi");
		this.chRi = this.head.getChild("chRi");
		this.chRo = this.head.getChild("chRo");
		this.palp_l_1 = this.head.getChild("palp_l_1");
		this.palp_l_2 = this.palp_l_1.getChild("palp_l_2");
		this.palp_r_1 = this.head.getChild("palp_r_1");
		this.palp_r_2 = this.palp_r_1.getChild("palp_r_2");
		this.abdomen = this.body.getChild("abdomen");
		this.back_flesh = this.abdomen.getChild("back_flesh");
		this.bt0_1 = this.back_flesh.getChild("bt0_1");
		this.bt0_2 = this.bt0_1.getChild("bt0_2");
		this.bt0_3 = this.bt0_2.getChild("bt0_3");
		this.bt1_1 = this.back_flesh.getChild("bt1_1");
		this.bt1_2 = this.bt1_1.getChild("bt1_2");
		this.bt1_3 = this.bt1_2.getChild("bt1_3");
		this.bt2_1 = this.back_flesh.getChild("bt2_1");
		this.bt2_2 = this.bt2_1.getChild("bt2_2");
		this.bt2_3 = this.bt2_2.getChild("bt2_3");
		this.bt3_1 = this.back_flesh.getChild("bt3_1");
		this.bt3_2 = this.bt3_1.getChild("bt3_2");
		this.bt3_3 = this.bt3_2.getChild("bt3_3");
		this.bt4_1 = this.back_flesh.getChild("bt4_1");
		this.bt4_2 = this.bt4_1.getChild("bt4_2");
		this.bt4_3 = this.bt4_2.getChild("bt4_3");
		this.bt5_1 = this.back_flesh.getChild("bt5_1");
		this.bt5_2 = this.bt5_1.getChild("bt5_2");
		this.bt5_3 = this.bt5_2.getChild("bt5_3");
		this.sp0_1 = this.abdomen.getChild("sp0_1");
		this.sp0_2 = this.sp0_1.getChild("sp0_2");
		this.sp1_1 = this.abdomen.getChild("sp1_1");
		this.sp1_2 = this.sp1_1.getChild("sp1_2");
		this.sp2_1 = this.abdomen.getChild("sp2_1");
		this.sp2_2 = this.sp2_1.getChild("sp2_2");
		this.sp3_1 = this.abdomen.getChild("sp3_1");
		this.sp3_2 = this.sp3_1.getChild("sp3_2");
		this.leg_r4_coxa = this.body.getChild("leg_r4_coxa");
		this.leg_r4_femur = this.leg_r4_coxa.getChild("leg_r4_femur");
		this.leg_r4_patella = this.leg_r4_femur.getChild("leg_r4_patella");
		this.leg_r4_tibia = this.leg_r4_patella.getChild("leg_r4_tibia");
		this.leg_r4_meta = this.leg_r4_tibia.getChild("leg_r4_meta");
		this.leg_r4_tarsus = this.leg_r4_meta.getChild("leg_r4_tarsus");
		this.leg_l4_coxa = this.body.getChild("leg_l4_coxa");
		this.leg_l4_femur = this.leg_l4_coxa.getChild("leg_l4_femur");
		this.leg_l4_patella = this.leg_l4_femur.getChild("leg_l4_patella");
		this.leg_l4_tibia = this.leg_l4_patella.getChild("leg_l4_tibia");
		this.leg_l4_meta = this.leg_l4_tibia.getChild("leg_l4_meta");
		this.leg_l4_tarsus = this.leg_l4_meta.getChild("leg_l4_tarsus");
		this.leg_l4_vine_1 = this.leg_l4_femur.getChild("leg_l4_vine_1");
		this.leg_l4_vine_2 = this.leg_l4_vine_1.getChild("leg_l4_vine_2");
		this.leg_l4_vine_3 = this.leg_l4_vine_2.getChild("leg_l4_vine_3");
		this.leg_l4_vine_4 = this.leg_l4_vine_3.getChild("leg_l4_vine_4");
		this.leg_r3_coxa = this.body.getChild("leg_r3_coxa");
		this.leg_r3_femur = this.leg_r3_coxa.getChild("leg_r3_femur");
		this.leg_r3_patella = this.leg_r3_femur.getChild("leg_r3_patella");
		this.leg_r3_tibia = this.leg_r3_patella.getChild("leg_r3_tibia");
		this.leg_r3_meta = this.leg_r3_tibia.getChild("leg_r3_meta");
		this.leg_r3_tarsus = this.leg_r3_meta.getChild("leg_r3_tarsus");
		this.leg_r3_vine_1 = this.leg_r3_femur.getChild("leg_r3_vine_1");
		this.leg_r3_vine_2 = this.leg_r3_vine_1.getChild("leg_r3_vine_2");
		this.leg_r3_vine_3 = this.leg_r3_vine_2.getChild("leg_r3_vine_3");
		this.leg_r3_vine_4 = this.leg_r3_vine_3.getChild("leg_r3_vine_4");
		this.leg_l3_coxa = this.body.getChild("leg_l3_coxa");
		this.leg_l3_femur = this.leg_l3_coxa.getChild("leg_l3_femur");
		this.leg_l3_patella = this.leg_l3_femur.getChild("leg_l3_patella");
		this.leg_l3_tibia = this.leg_l3_patella.getChild("leg_l3_tibia");
		this.leg_l3_meta = this.leg_l3_tibia.getChild("leg_l3_meta");
		this.leg_l3_tarsus = this.leg_l3_meta.getChild("leg_l3_tarsus");
		this.leg_r2_coxa = this.body.getChild("leg_r2_coxa");
		this.leg_r2_femur = this.leg_r2_coxa.getChild("leg_r2_femur");
		this.leg_r2_patella = this.leg_r2_femur.getChild("leg_r2_patella");
		this.leg_r2_tibia = this.leg_r2_patella.getChild("leg_r2_tibia");
		this.leg_r2_meta = this.leg_r2_tibia.getChild("leg_r2_meta");
		this.leg_r2_tarsus = this.leg_r2_meta.getChild("leg_r2_tarsus");
		this.leg_l2_coxa = this.body.getChild("leg_l2_coxa");
		this.leg_l2_femur = this.leg_l2_coxa.getChild("leg_l2_femur");
		this.leg_l2_patella = this.leg_l2_femur.getChild("leg_l2_patella");
		this.leg_l2_tibia = this.leg_l2_patella.getChild("leg_l2_tibia");
		this.leg_l2_meta = this.leg_l2_tibia.getChild("leg_l2_meta");
		this.leg_l2_tarsus = this.leg_l2_meta.getChild("leg_l2_tarsus");
		this.leg_l2_vine_1 = this.leg_l2_femur.getChild("leg_l2_vine_1");
		this.leg_l2_vine_2 = this.leg_l2_vine_1.getChild("leg_l2_vine_2");
		this.leg_l2_vine_3 = this.leg_l2_vine_2.getChild("leg_l2_vine_3");
		this.leg_l2_vine_4 = this.leg_l2_vine_3.getChild("leg_l2_vine_4");
		this.leg_r1_coxa = this.body.getChild("leg_r1_coxa");
		this.leg_r1_femur = this.leg_r1_coxa.getChild("leg_r1_femur");
		this.leg_r1_patella = this.leg_r1_femur.getChild("leg_r1_patella");
		this.leg_r1_tibia = this.leg_r1_patella.getChild("leg_r1_tibia");
		this.leg_r1_meta = this.leg_r1_tibia.getChild("leg_r1_meta");
		this.leg_r1_tarsus = this.leg_r1_meta.getChild("leg_r1_tarsus");
		this.leg_r1_vine_1 = this.leg_r1_femur.getChild("leg_r1_vine_1");
		this.leg_r1_vine_2 = this.leg_r1_vine_1.getChild("leg_r1_vine_2");
		this.leg_r1_vine_3 = this.leg_r1_vine_2.getChild("leg_r1_vine_3");
		this.leg_r1_vine_4 = this.leg_r1_vine_3.getChild("leg_r1_vine_4");
		this.leg_l1_coxa = this.body.getChild("leg_l1_coxa");
		this.leg_l1_femur = this.leg_l1_coxa.getChild("leg_l1_femur");
		this.leg_l1_patella = this.leg_l1_femur.getChild("leg_l1_patella");
		this.leg_l1_tibia = this.leg_l1_patella.getChild("leg_l1_tibia");
		this.leg_l1_meta = this.leg_l1_tibia.getChild("leg_l1_meta");
		this.leg_l1_tarsus = this.leg_l1_meta.getChild("leg_l1_tarsus");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(180, 0).addBox(-4F, -3F, -4F, 8F, 5F, 7F, new CubeDeformation(0F))
				.texOffs(218, 41).addBox(-5F, -2F, -3F, 10F, 3F, 5F, new CubeDeformation(0F))
				.texOffs(118, 51).addBox(-1F, -4F, -3F, 4F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(40, 41).addBox(-5F, -6F, -3F, 5F, 4F, 5F, new CubeDeformation(0F))
				.texOffs(90, 65).addBox(-4F, -7F, -2F, 3F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(54, 78).addBox(-1F, -4F, -4F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(58, 78).addBox(-3F, -4F, -4F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(62, 78).addBox(-5F, -4F, -4F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(136, 51).addBox(-5F, -2F, -0.2071F, 3F, 3F, 3F, new CubeDeformation(0F))
				.texOffs(56, 74).addBox(-4.5F, -3F, 0.2929F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(148, 51).addBox(2F, -2F, -0.2071F, 3F, 3F, 3F, new CubeDeformation(0F))
				.texOffs(64, 74).addBox(2.5F, -3F, 0.2929F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(160, 51).addBox(-4.7278F, -2.0072F, -0.8827F, 3F, 3F, 3F, new CubeDeformation(0F))
				.texOffs(72, 74).addBox(-4.2278F, -3.0072F, -0.3827F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(172, 51).addBox(1.7278F, -2.0072F, -0.8827F, 3F, 3F, 3F, new CubeDeformation(0F))
				.texOffs(80, 74).addBox(2.2278F, -3.0072F, -0.3827F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(184, 51).addBox(-4.7278F, -2.0072F, -1.1173F, 3F, 3F, 3F, new CubeDeformation(0F))
				.texOffs(88, 74).addBox(-4.2278F, -3.0072F, -0.6173F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(196, 51).addBox(1.7278F, -2.0072F, -1.1173F, 3F, 3F, 3F, new CubeDeformation(0F))
				.texOffs(96, 74).addBox(2.2278F, -3.0072F, -0.6173F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(208, 51).addBox(-5F, -2F, -1.7929F, 3F, 3F, 3F, new CubeDeformation(0F))
				.texOffs(104, 74).addBox(-4.5F, -3F, -1.2929F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(220, 51).addBox(2F, -2F, -1.7929F, 3F, 3F, 3F, new CubeDeformation(0F))
				.texOffs(112, 74).addBox(2.5F, -3F, -1.2929F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(102, 65).addBox(-6F, 1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 15F, 0F, 0F, 0F, 0F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(72, 0).addBox(-4F, -4F, -7F, 8F, 7F, 7F, new CubeDeformation(0F))
				.texOffs(232, 51).addBox(-3F, -5F, -6F, 6F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(240, 29).addBox(-5F, -6F, -8F, 4F, 6F, 4F, new CubeDeformation(0F))
				.texOffs(192, 59).addBox(-5F, -5F, -9F, 3F, 4F, 1F, new CubeDeformation(0F))
				.texOffs(72, 29).addBox(-6F, -5F, -7F, 2F, 6F, 5F, new CubeDeformation(0F))
				.texOffs(66, 78).addBox(-2F, -2F, -9F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(70, 78).addBox(-2F, -4F, -9F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(74, 78).addBox(-2F, -6F, -9F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(110, 65).addBox(-3F, 0F, -8F, 6F, 3F, 1F, new CubeDeformation(0F))
				.texOffs(120, 74).addBox(-1F, 1F, -9F, 2F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(126, 74).addBox(1F, -3F, -8F, 2F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(78, 78).addBox(0F, -2F, -8F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(82, 78).addBox(2F, -4F, -8F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(86, 78).addBox(0F, -4F, -8F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(90, 78).addBox(2F, -6F, -5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 1F, -4F, 0F, 0F, 0F));
		PartDefinition mouth_eye = head.addOrReplaceChild("mouth_eye", CubeListBuilder.create()
				.texOffs(94, 78).addBox(-0.5F, -1F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(98, 78).addBox(-1.5F, 0F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0.5F, 2F, -9.5F, 0F, 0F, 0F));
		PartDefinition chLo = head.addOrReplaceChild("chLo", CubeListBuilder.create()
				.texOffs(0, 51).addBox(-1F, 0F, -4F, 2F, 4F, 4F, new CubeDeformation(0F))
				.texOffs(200, 59).addBox(-2F, 0F, -3F, 1F, 3F, 2F, new CubeDeformation(0F))
				.texOffs(102, 78).addBox(-2F, 0F, -4F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(106, 78).addBox(-2F, 2F, -4F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(110, 78).addBox(0F, 4F, -4F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(114, 78).addBox(-1F, 5F, -4F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3F, 1F, -7F, -0.6632F, 0F, -0.2443F));
		PartDefinition chLi = head.addOrReplaceChild("chLi", CubeListBuilder.create()
				.texOffs(12, 51).addBox(-1F, 0F, -4F, 2F, 4F, 4F, new CubeDeformation(0F))
				.texOffs(206, 59).addBox(-2F, 0F, -3F, 1F, 3F, 2F, new CubeDeformation(0F))
				.texOffs(118, 78).addBox(-2F, 0F, -4F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(122, 78).addBox(-2F, 2F, -4F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(126, 78).addBox(0F, 4F, -4F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(130, 78).addBox(-1F, 5F, -4F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1F, 1F, -7F, -0.6632F, 0F, -0.0698F));
		PartDefinition chRi = head.addOrReplaceChild("chRi", CubeListBuilder.create()
				.texOffs(24, 51).addBox(-1F, 0F, -4F, 2F, 4F, 4F, new CubeDeformation(0F))
				.texOffs(212, 59).addBox(1F, 0F, -3F, 1F, 3F, 2F, new CubeDeformation(0F))
				.texOffs(134, 78).addBox(1F, 0F, -4F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(138, 78).addBox(1F, 2F, -4F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(142, 78).addBox(-1F, 4F, -4F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(146, 78).addBox(0F, 5F, -4F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1F, 1F, -7F, -0.6632F, 0F, 0.0698F));
		PartDefinition chRo = head.addOrReplaceChild("chRo", CubeListBuilder.create()
				.texOffs(36, 51).addBox(-1F, 0F, -4F, 2F, 4F, 4F, new CubeDeformation(0F))
				.texOffs(218, 59).addBox(1F, 0F, -3F, 1F, 3F, 2F, new CubeDeformation(0F))
				.texOffs(150, 78).addBox(1F, 0F, -4F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(154, 78).addBox(1F, 2F, -4F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(158, 78).addBox(-1F, 4F, -4F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(162, 78).addBox(0F, 5F, -4F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-3F, 1F, -7F, -0.6632F, 0F, 0.2443F));
		PartDefinition palp_l_1 = head.addOrReplaceChild("palp_l_1", CubeListBuilder.create()
				.texOffs(132, 74).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(4.5F, 0F, -7F, 2.7211F, 0.4636F, 3.1416F));
		PartDefinition palp_l_2 = palp_l_1.addOrReplaceChild("palp_l_2", CubeListBuilder.create()
				.texOffs(138, 74).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 2.4495F, -0.4205F, 0.8188F, 0.4985F));
		PartDefinition palp_r_1 = head.addOrReplaceChild("palp_r_1", CubeListBuilder.create()
				.texOffs(144, 74).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-4.5F, 0F, -7F, 2.7211F, -0.4636F, 3.1416F));
		PartDefinition palp_r_2 = palp_r_1.addOrReplaceChild("palp_r_2", CubeListBuilder.create()
				.texOffs(150, 74).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 2.4495F, -0.4205F, -0.8188F, -0.4985F));
		PartDefinition abdomen = body.addOrReplaceChild("abdomen", CubeListBuilder.create()
				.texOffs(48, 51).addBox(-3F, -3F, 0F, 6F, 6F, 2F, new CubeDeformation(0F))
				.texOffs(0, 0).addBox(-5F, -2F, 2F, 10F, 7F, 10F, new CubeDeformation(0F))
				.texOffs(80, 51).addBox(-4F, -1F, 12F, 8F, 6F, 1F, new CubeDeformation(0F))
				.texOffs(60, 41).addBox(-4F, 5F, 3F, 8F, 1F, 8F, new CubeDeformation(0F))
				.texOffs(210, 0).addBox(3F, -4F, 2F, 2F, 2F, 10F, new CubeDeformation(0F))
				.texOffs(0, 17).addBox(-5F, -4F, 2F, 2F, 2F, 10F, new CubeDeformation(0F))
				.texOffs(166, 78).addBox(-5F, -7F, 4F, 10F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(156, 74).addBox(4F, -6F, 4F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(160, 74).addBox(-5F, -6F, 4F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(188, 78).addBox(-5F, -7F, 8F, 10F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(164, 74).addBox(4F, -6F, 8F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(168, 74).addBox(-5F, -6F, 8F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(210, 78).addBox(2F, -5F, 2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(214, 78).addBox(-3F, -5F, 2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(218, 78).addBox(2F, -5F, 11F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(222, 78).addBox(-3F, -5F, 11F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(226, 78).addBox(0F, -5F, 2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(124, 65).addBox(4F, -1F, 6F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(132, 65).addBox(-6F, 0F, 9F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(230, 78).addBox(1F, -8F, 6F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(234, 78).addBox(-4F, -8F, 4F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(140, 65).addBox(2F, 1F, 12F, 1F, 3F, 1F, new CubeDeformation(0F))
				.texOffs(224, 59).addBox(-3F, 1F, 12F, 1F, 4F, 1F, new CubeDeformation(0F))
				.texOffs(172, 74).addBox(-1F, 1F, 12F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(144, 65).addBox(4F, -1F, 3F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(152, 65).addBox(-7F, -3F, 8F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(160, 65).addBox(4F, -4F, 9F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3F, 0F, 0F, 0F));
		PartDefinition back_flesh = abdomen.addOrReplaceChild("back_flesh", CubeListBuilder.create()
				.texOffs(40, 0).addBox(-3F, -3F, -5F, 6F, 5F, 10F, new CubeDeformation(0F))
				.texOffs(98, 51).addBox(-2F, -4F, -3F, 4F, 1F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -3F, 7F, 0F, 0F, 0F));
		PartDefinition bt0_1 = back_flesh.addOrReplaceChild("bt0_1", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-1F, -0.5F, -1F, 2F, 3F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-2.1F, -3F, -3F, -0.2518F, 0F, 2.601F));
		PartDefinition bt0_2 = bt0_1.addOrReplaceChild("bt0_2", CubeListBuilder.create()
				.texOffs(30, 0).addBox(-1F, -0.5F, -1F, 2F, 3F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2F, 0F, 0.0621F, 0.0682F, -0.2689F));
		PartDefinition bt0_3 = bt0_2.addOrReplaceChild("bt0_3", CubeListBuilder.create()
				.texOffs(39, 0).addBox(-0.5F, -0.5F, -0.5F, 1F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2F, 0F, 0.0703F, 0.0431F, -0.2386F));
		PartDefinition bt1_1 = back_flesh.addOrReplaceChild("bt1_1", CubeListBuilder.create()
				.texOffs(62, 0).addBox(-1F, -0.5F, -1F, 2F, 3F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-0.7F, -4F, -1F, 0.2861F, 0F, 2.944F));
		PartDefinition bt1_2 = bt1_1.addOrReplaceChild("bt1_2", CubeListBuilder.create()
				.texOffs(95, 0).addBox(-1F, -0.5F, -1F, 2F, 3F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2F, 0F, 0.438F, -0.0406F, -0.1384F));
		PartDefinition bt1_3 = bt1_2.addOrReplaceChild("bt1_3", CubeListBuilder.create()
				.texOffs(44, 0).addBox(-0.5F, -0.5F, -0.5F, 1F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2F, 0F, 0.3113F, -0.1283F, -0.1473F));
		PartDefinition bt2_1 = back_flesh.addOrReplaceChild("bt2_1", CubeListBuilder.create()
				.texOffs(104, 0).addBox(-1F, -0.5F, -1F, 2F, 3F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.05F, -3.5F, -2.5F, -0.1836F, 0F, -2.761F));
		PartDefinition bt2_2 = bt2_1.addOrReplaceChild("bt2_2", CubeListBuilder.create()
				.texOffs(116, 0).addBox(-1F, -0.5F, -1F, 2F, 3F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2F, 0F, 0.1243F, -0.043F, 0.2338F));
		PartDefinition bt2_3 = bt2_2.addOrReplaceChild("bt2_3", CubeListBuilder.create()
				.texOffs(71, 0).addBox(-0.5F, -0.5F, -0.5F, 1F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2F, 0F, 0.1414F, -0.0136F, 0.2533F));
		PartDefinition bt3_1 = back_flesh.addOrReplaceChild("bt3_1", CubeListBuilder.create()
				.texOffs(125, 0).addBox(-1F, -0.5F, -1F, 2F, 3F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(2.1F, -2.5F, 1F, 0.3888F, 0F, -2.531F));
		PartDefinition bt3_2 = bt3_1.addOrReplaceChild("bt3_2", CubeListBuilder.create()
				.texOffs(142, 0).addBox(-1F, -0.5F, -1F, 2F, 3F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2F, 0F, 0.3211F, 0.1061F, 0.263F));
		PartDefinition bt3_3 = bt3_2.addOrReplaceChild("bt3_3", CubeListBuilder.create()
				.texOffs(134, 0).addBox(-0.5F, -0.5F, -0.5F, 1F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2F, 0F, 0.1645F, 0.1461F, 0.1771F));
		PartDefinition bt4_1 = back_flesh.addOrReplaceChild("bt4_1", CubeListBuilder.create()
				.texOffs(151, 0).addBox(-1F, -0.5F, -1F, 2F, 3F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.75F, -2.5F, 3F, 0.6211F, 0F, 2.678F));
		PartDefinition bt4_2 = bt4_1.addOrReplaceChild("bt4_2", CubeListBuilder.create()
				.texOffs(168, 0).addBox(-1F, -0.5F, -1F, 2F, 3F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2F, 0F, 0.3608F, -0.1519F, -0.2156F));
		PartDefinition bt4_3 = bt4_2.addOrReplaceChild("bt4_3", CubeListBuilder.create()
				.texOffs(160, 0).addBox(-0.5F, -0.5F, -0.5F, 1F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2F, 0F, 0.167F, -0.2066F, -0.1456F));
		PartDefinition bt5_1 = back_flesh.addOrReplaceChild("bt5_1", CubeListBuilder.create()
				.texOffs(177, 0).addBox(-1F, -0.5F, -1F, 2F, 3F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0.35F, -3.5F, 2.5F, 0.3788F, 0F, -3.042F));
		PartDefinition bt5_2 = bt5_1.addOrReplaceChild("bt5_2", CubeListBuilder.create()
				.texOffs(203, 0).addBox(-1F, -0.5F, -1F, 2F, 3F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2F, 0F, 0.4623F, 0.0282F, 0.0709F));
		PartDefinition bt5_3 = bt5_2.addOrReplaceChild("bt5_3", CubeListBuilder.create()
				.texOffs(212, 0).addBox(-0.5F, -0.5F, -0.5F, 1F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2F, 0F, 0.3017F, 0.0842F, 0.0757F));
		PartDefinition sp0_1 = abdomen.addOrReplaceChild("sp0_1", CubeListBuilder.create()
				.texOffs(192, 65).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.2F, 0F, 12F, -0.3116F, 0.2606F, 0F));
		PartDefinition sp0_2 = sp0_1.addOrReplaceChild("sp0_2", CubeListBuilder.create()
				.texOffs(200, 65).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.2619F, -0.4634F, -0.0602F, -0.0194F));
		PartDefinition sp1_1 = abdomen.addOrReplaceChild("sp1_1", CubeListBuilder.create()
				.texOffs(208, 65).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2F, 12F, -0.3218F, 0F, 0F));
		PartDefinition sp1_2 = sp1_1.addOrReplaceChild("sp1_2", CubeListBuilder.create()
				.texOffs(216, 65).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.1623F, -0.4636F, 0F, 0F));
		PartDefinition sp2_1 = abdomen.addOrReplaceChild("sp2_1", CubeListBuilder.create()
				.texOffs(224, 65).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.2F, 1F, 12F, -0.3116F, -0.2606F, 0F));
		PartDefinition sp2_2 = sp2_1.addOrReplaceChild("sp2_2", CubeListBuilder.create()
				.texOffs(232, 65).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.2619F, -0.4634F, 0.0602F, 0.0194F));
		PartDefinition sp3_1 = abdomen.addOrReplaceChild("sp3_1", CubeListBuilder.create()
				.texOffs(240, 65).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0.6F, -1F, 12F, -0.3191F, 0.1326F, 0F));
		PartDefinition sp3_2 = sp3_1.addOrReplaceChild("sp3_2", CubeListBuilder.create()
				.texOffs(248, 65).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.1875F, -0.4636F, -0.0312F, -0.0103F));
		PartDefinition leg_r4_coxa = body.addOrReplaceChild("leg_r4_coxa", CubeListBuilder.create()
				.texOffs(228, 59).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-4.5F, 0F, 1.8F, 0.3588F, -0.8378F, 0F));
		PartDefinition leg_r4_femur = leg_r4_coxa.addOrReplaceChild("leg_r4_femur", CubeListBuilder.create()
				.texOffs(24, 17).addBox(-1F, -1F, 0F, 2F, 2F, 10F, new CubeDeformation(0F))
				.texOffs(0, 59).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F))
				.texOffs(92, 41).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.7088F, 0.7666F, 0F, 0F));
		PartDefinition leg_r4_patella = leg_r4_femur.addOrReplaceChild("leg_r4_patella", CubeListBuilder.create()
				.texOffs(0, 70).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(8, 70).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 9.6895F, -0.8916F, 0F, 0F));
		PartDefinition leg_r4_tibia = leg_r4_patella.addOrReplaceChild("leg_r4_tibia", CubeListBuilder.create()
				.texOffs(86, 29).addBox(-1F, -1F, 0F, 2F, 2F, 9F, new CubeDeformation(0F))
				.texOffs(16, 70).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(24, 70).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.727F, -1.161F, 0F, 0F));
		PartDefinition leg_r4_meta = leg_r4_tibia.addOrReplaceChild("leg_r4_meta", CubeListBuilder.create()
				.texOffs(48, 17).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 11F, new CubeDeformation(0F))
				.texOffs(32, 70).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 8.75F, -0.2405F, 0F, 0F));
		PartDefinition leg_r4_tarsus = leg_r4_meta.addOrReplaceChild("leg_r4_tarsus", CubeListBuilder.create()
				.texOffs(224, 74).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(12, 81).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(16, 81).addBox(-0.5F, -0.5F, 1F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 11.2448F, 0.6407F, 0F, 0F));
		PartDefinition leg_l4_coxa = body.addOrReplaceChild("leg_l4_coxa", CubeListBuilder.create()
				.texOffs(238, 59).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(4.5F, 0F, 1.8F, 0.3588F, 0.8378F, 0F));
		PartDefinition leg_l4_femur = leg_l4_coxa.addOrReplaceChild("leg_l4_femur", CubeListBuilder.create()
				.texOffs(72, 17).addBox(-1F, -1F, 0F, 2F, 2F, 10F, new CubeDeformation(0F))
				.texOffs(12, 59).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F))
				.texOffs(110, 41).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.7088F, 0.7774F, 0F, 0F));
		PartDefinition leg_l4_patella = leg_l4_femur.addOrReplaceChild("leg_l4_patella", CubeListBuilder.create()
				.texOffs(40, 70).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(48, 70).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 9.9155F, -0.9024F, 0F, 0F));
		PartDefinition leg_l4_tibia = leg_l4_patella.addOrReplaceChild("leg_l4_tibia", CubeListBuilder.create()
				.texOffs(108, 29).addBox(-1F, -1F, 0F, 2F, 2F, 9F, new CubeDeformation(0F))
				.texOffs(56, 70).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(64, 70).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.727F, -1.161F, 0F, 0F));
		PartDefinition leg_l4_meta = leg_l4_tibia.addOrReplaceChild("leg_l4_meta", CubeListBuilder.create()
				.texOffs(96, 17).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 11F, new CubeDeformation(0F))
				.texOffs(72, 70).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 8.75F, -0.249F, 0F, 0F));
		PartDefinition leg_l4_tarsus = leg_l4_meta.addOrReplaceChild("leg_l4_tarsus", CubeListBuilder.create()
				.texOffs(230, 74).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(20, 81).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(24, 81).addBox(-0.5F, -0.5F, 1F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 11.475F, 0.6492F, 0F, 0F));
		PartDefinition leg_l4_vine_1 = leg_l4_femur.addOrReplaceChild("leg_l4_vine_1", CubeListBuilder.create()
				.texOffs(0, 65).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(28, 81).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -1.2F, 0F, -0.6722F, -0.2461F, 0.5717F));
		PartDefinition leg_l4_vine_2 = leg_l4_vine_1.addOrReplaceChild("leg_l4_vine_2", CubeListBuilder.create()
				.texOffs(24, 59).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(32, 81).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.9198F, -1.1874F, 1.018F, -1.8387F));
		PartDefinition leg_l4_vine_3 = leg_l4_vine_2.addOrReplaceChild("leg_l4_vine_3", CubeListBuilder.create()
				.texOffs(36, 59).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(36, 81).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.1034F, -1.5115F, -0.0434F, 3.111F));
		PartDefinition leg_l4_vine_4 = leg_l4_vine_3.addOrReplaceChild("leg_l4_vine_4", CubeListBuilder.create()
				.texOffs(236, 74).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(40, 81).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.1034F, -2.7476F, 0.5001F, -2.0593F));
		PartDefinition leg_r3_coxa = body.addOrReplaceChild("leg_r3_coxa", CubeListBuilder.create()
				.texOffs(10, 65).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-4.5F, 0F, 0.2F, 0.3588F, -1.3265F, 0F));
		PartDefinition leg_r3_femur = leg_r3_coxa.addOrReplaceChild("leg_r3_femur", CubeListBuilder.create()
				.texOffs(120, 17).addBox(-1F, -1F, 0F, 2F, 2F, 10F, new CubeDeformation(0F))
				.texOffs(48, 59).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F))
				.texOffs(128, 41).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.7088F, 0.8818F, 0F, 0F));
		PartDefinition leg_r3_patella = leg_r3_femur.addOrReplaceChild("leg_r3_patella", CubeListBuilder.create()
				.texOffs(242, 74).addBox(-1F, -1F, 0F, 2F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(80, 70).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 9.9925F, -0.9638F, 0F, 0F));
		PartDefinition leg_r3_tibia = leg_r3_patella.addOrReplaceChild("leg_r3_tibia", CubeListBuilder.create()
				.texOffs(0, 41).addBox(-1F, -1F, 0F, 2F, 2F, 8F, new CubeDeformation(0F))
				.texOffs(88, 70).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(96, 70).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.4637F, -1.2864F, 0F, 0F));
		PartDefinition leg_r3_meta = leg_r3_tibia.addOrReplaceChild("leg_r3_meta", CubeListBuilder.create()
				.texOffs(102, 0).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 12F, new CubeDeformation(0F))
				.texOffs(104, 70).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 8.268F, -0.2385F, 0F, 0F));
		PartDefinition leg_r3_tarsus = leg_r3_meta.addOrReplaceChild("leg_r3_tarsus", CubeListBuilder.create()
				.texOffs(248, 74).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(44, 81).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(48, 81).addBox(-0.5F, -0.5F, 1F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 11.6542F, 0.6411F, 0F, 0F));
		PartDefinition leg_r3_vine_1 = leg_r3_femur.addOrReplaceChild("leg_r3_vine_1", CubeListBuilder.create()
				.texOffs(20, 65).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(52, 81).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -1.2F, 0F, -0.7692F, -0.1285F, 0.3867F));
		PartDefinition leg_r3_vine_2 = leg_r3_vine_1.addOrReplaceChild("leg_r3_vine_2", CubeListBuilder.create()
				.texOffs(60, 59).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(56, 81).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.2072F, -1.4371F, 0.9029F, -2.3844F));
		PartDefinition leg_r3_vine_3 = leg_r3_vine_2.addOrReplaceChild("leg_r3_vine_3", CubeListBuilder.create()
				.texOffs(72, 59).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(60, 81).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.1217F, -1.5047F, 0.0455F, -3.0921F));
		PartDefinition leg_r3_vine_4 = leg_r3_vine_3.addOrReplaceChild("leg_r3_vine_4", CubeListBuilder.create()
				.texOffs(0, 78).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(64, 81).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.1217F, -2.5046F, 0.762F, -1.5802F));
		PartDefinition leg_l3_coxa = body.addOrReplaceChild("leg_l3_coxa", CubeListBuilder.create()
				.texOffs(30, 65).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(4.5F, 0F, 0.2F, 0.3588F, 1.3265F, 0F));
		PartDefinition leg_l3_femur = leg_l3_coxa.addOrReplaceChild("leg_l3_femur", CubeListBuilder.create()
				.texOffs(130, 29).addBox(-1F, -1F, 0F, 2F, 2F, 9F, new CubeDeformation(0F))
				.texOffs(84, 59).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F))
				.texOffs(64, 51).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.7088F, 0.8486F, 0F, 0F));
		PartDefinition leg_l3_patella = leg_l3_femur.addOrReplaceChild("leg_l3_patella", CubeListBuilder.create()
				.texOffs(6, 78).addBox(-1F, -1F, 0F, 2F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(112, 70).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 9.1144F, -0.9306F, 0F, 0F));
		PartDefinition leg_l3_tibia = leg_l3_patella.addOrReplaceChild("leg_l3_tibia", CubeListBuilder.create()
				.texOffs(20, 41).addBox(-1F, -1F, 0F, 2F, 2F, 8F, new CubeDeformation(0F))
				.texOffs(120, 70).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(128, 70).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.4637F, -1.2864F, 0F, 0F));
		PartDefinition leg_l3_meta = leg_l3_tibia.addOrReplaceChild("leg_l3_meta", CubeListBuilder.create()
				.texOffs(144, 17).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 11F, new CubeDeformation(0F))
				.texOffs(136, 70).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 8.268F, -0.211F, 0F, 0F));
		PartDefinition leg_l3_tarsus = leg_l3_meta.addOrReplaceChild("leg_l3_tarsus", CubeListBuilder.create()
				.texOffs(12, 78).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(68, 81).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(72, 81).addBox(-0.5F, -0.5F, 1F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.773F, 0.6136F, 0F, 0F));
		PartDefinition leg_r2_coxa = body.addOrReplaceChild("leg_r2_coxa", CubeListBuilder.create()
				.texOffs(40, 65).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-4.5F, 0F, -1.4F, -2.7828F, -1.1868F, 3.1416F));
		PartDefinition leg_r2_femur = leg_r2_coxa.addOrReplaceChild("leg_r2_femur", CubeListBuilder.create()
				.texOffs(168, 17).addBox(-1F, -1F, 0F, 2F, 2F, 10F, new CubeDeformation(0F))
				.texOffs(96, 59).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F))
				.texOffs(146, 41).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.7088F, 0.7936F, 0F, 0F));
		PartDefinition leg_r2_patella = leg_r2_femur.addOrReplaceChild("leg_r2_patella", CubeListBuilder.create()
				.texOffs(144, 70).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(152, 70).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 9.5994F, -0.9074F, 0F, 0F));
		PartDefinition leg_r2_tibia = leg_r2_patella.addOrReplaceChild("leg_r2_tibia", CubeListBuilder.create()
				.texOffs(152, 29).addBox(-1F, -1F, 0F, 2F, 2F, 9F, new CubeDeformation(0F))
				.texOffs(160, 70).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(168, 70).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.6492F, -1.1955F, 0F, 0F));
		PartDefinition leg_r2_meta = leg_r2_tibia.addOrReplaceChild("leg_r2_meta", CubeListBuilder.create()
				.texOffs(192, 17).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 11F, new CubeDeformation(0F))
				.texOffs(176, 70).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 8.6023F, -0.2355F, 0F, 0F));
		PartDefinition leg_r2_tarsus = leg_r2_meta.addOrReplaceChild("leg_r2_tarsus", CubeListBuilder.create()
				.texOffs(18, 78).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(76, 81).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(80, 81).addBox(-0.5F, -0.5F, 1F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 11.1896F, 0.6375F, 0F, 0F));
		PartDefinition leg_l2_coxa = body.addOrReplaceChild("leg_l2_coxa", CubeListBuilder.create()
				.texOffs(50, 65).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(4.5F, 0F, -1.4F, -2.7828F, 1.1868F, 3.1416F));
		PartDefinition leg_l2_femur = leg_l2_coxa.addOrReplaceChild("leg_l2_femur", CubeListBuilder.create()
				.texOffs(216, 17).addBox(-1F, -1F, 0F, 2F, 2F, 10F, new CubeDeformation(0F))
				.texOffs(108, 59).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F))
				.texOffs(164, 41).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.7088F, 0.8099F, 0F, 0F));
		PartDefinition leg_l2_patella = leg_l2_femur.addOrReplaceChild("leg_l2_patella", CubeListBuilder.create()
				.texOffs(184, 70).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(192, 70).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 9.9641F, -0.9237F, 0F, 0F));
		PartDefinition leg_l2_tibia = leg_l2_patella.addOrReplaceChild("leg_l2_tibia", CubeListBuilder.create()
				.texOffs(174, 29).addBox(-1F, -1F, 0F, 2F, 2F, 9F, new CubeDeformation(0F))
				.texOffs(200, 70).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(208, 70).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.6492F, -1.1955F, 0F, 0F));
		PartDefinition leg_l2_meta = leg_l2_tibia.addOrReplaceChild("leg_l2_meta", CubeListBuilder.create()
				.texOffs(128, 0).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 12F, new CubeDeformation(0F))
				.texOffs(216, 70).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 8.6023F, -0.2484F, 0F, 0F));
		PartDefinition leg_l2_tarsus = leg_l2_meta.addOrReplaceChild("leg_l2_tarsus", CubeListBuilder.create()
				.texOffs(24, 78).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(84, 81).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(88, 81).addBox(-0.5F, -0.5F, 1F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 11.5592F, 0.6504F, 0F, 0F));
		PartDefinition leg_l2_vine_1 = leg_l2_femur.addOrReplaceChild("leg_l2_vine_1", CubeListBuilder.create()
				.texOffs(224, 70).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(92, 81).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -1.2F, 0F, -0.3743F, -0.322F, 0.9015F));
		PartDefinition leg_l2_vine_2 = leg_l2_vine_1.addOrReplaceChild("leg_l2_vine_2", CubeListBuilder.create()
				.texOffs(120, 59).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(96, 81).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.3856F, -1.0376F, 0.6059F, -1.3305F));
		PartDefinition leg_l2_vine_3 = leg_l2_vine_2.addOrReplaceChild("leg_l2_vine_3", CubeListBuilder.create()
				.texOffs(132, 59).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(100, 81).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.115F, -1.4903F, 0.6605F, -2.8122F));
		PartDefinition leg_l2_vine_4 = leg_l2_vine_3.addOrReplaceChild("leg_l2_vine_4", CubeListBuilder.create()
				.texOffs(30, 78).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(104, 81).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.115F, -2.9096F, -0.1208F, 2.8723F));
		PartDefinition leg_r1_coxa = body.addOrReplaceChild("leg_r1_coxa", CubeListBuilder.create()
				.texOffs(60, 65).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-4.5F, 0F, -3F, -2.7828F, -0.6632F, 3.1416F));
		PartDefinition leg_r1_femur = leg_r1_coxa.addOrReplaceChild("leg_r1_femur", CubeListBuilder.create()
				.texOffs(0, 29).addBox(-1F, -1F, 0F, 2F, 2F, 10F, new CubeDeformation(0F))
				.texOffs(144, 59).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F))
				.texOffs(182, 41).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.7088F, 0.7146F, 0F, 0F));
		PartDefinition leg_r1_patella = leg_r1_femur.addOrReplaceChild("leg_r1_patella", CubeListBuilder.create()
				.texOffs(232, 70).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(240, 70).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 9.5564F, -0.8538F, 0F, 0F));
		PartDefinition leg_r1_tibia = leg_r1_patella.addOrReplaceChild("leg_r1_tibia", CubeListBuilder.create()
				.texOffs(196, 29).addBox(-1F, -1F, 0F, 2F, 2F, 9F, new CubeDeformation(0F))
				.texOffs(248, 70).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(0, 74).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.8361F, -1.1157F, 0F, 0F));
		PartDefinition leg_r1_meta = leg_r1_tibia.addOrReplaceChild("leg_r1_meta", CubeListBuilder.create()
				.texOffs(24, 29).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 11F, new CubeDeformation(0F))
				.texOffs(8, 74).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 8.9644F, -0.235F, 0F, 0F));
		PartDefinition leg_r1_tarsus = leg_r1_meta.addOrReplaceChild("leg_r1_tarsus", CubeListBuilder.create()
				.texOffs(36, 78).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(108, 81).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(112, 81).addBox(-0.5F, -0.5F, 1F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 11.0496F, 0.6316F, 0F, 0F));
		PartDefinition leg_r1_vine_1 = leg_r1_femur.addOrReplaceChild("leg_r1_vine_1", CubeListBuilder.create()
				.texOffs(70, 65).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(116, 81).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -1.2F, 0F, -0.8187F, -0.115F, 0.2143F));
		PartDefinition leg_r1_vine_2 = leg_r1_vine_1.addOrReplaceChild("leg_r1_vine_2", CubeListBuilder.create()
				.texOffs(156, 59).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(120, 81).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.2242F, -1.6002F, 1.0765F, -2.6091F));
		PartDefinition leg_r1_vine_3 = leg_r1_vine_2.addOrReplaceChild("leg_r1_vine_3", CubeListBuilder.create()
				.texOffs(168, 59).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(124, 81).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.0187F, -1.5434F, -0.1192F, 2.9728F));
		PartDefinition leg_r1_vine_4 = leg_r1_vine_3.addOrReplaceChild("leg_r1_vine_4", CubeListBuilder.create()
				.texOffs(42, 78).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(128, 81).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.0187F, -2.0285F, 0.841F, -0.9731F));
		PartDefinition leg_l1_coxa = body.addOrReplaceChild("leg_l1_coxa", CubeListBuilder.create()
				.texOffs(80, 65).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(4.5F, 0F, -3F, -2.7828F, 0.6632F, 3.1416F));
		PartDefinition leg_l1_femur = leg_l1_coxa.addOrReplaceChild("leg_l1_femur", CubeListBuilder.create()
				.texOffs(48, 29).addBox(-1F, -1F, 0F, 2F, 2F, 10F, new CubeDeformation(0F))
				.texOffs(180, 59).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F))
				.texOffs(200, 41).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.7088F, 0.7506F, 0F, 0F));
		PartDefinition leg_l1_patella = leg_l1_femur.addOrReplaceChild("leg_l1_patella", CubeListBuilder.create()
				.texOffs(16, 74).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(24, 74).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.2419F, -0.8898F, 0F, 0F));
		PartDefinition leg_l1_tibia = leg_l1_patella.addOrReplaceChild("leg_l1_tibia", CubeListBuilder.create()
				.texOffs(218, 29).addBox(-1F, -1F, 0F, 2F, 2F, 9F, new CubeDeformation(0F))
				.texOffs(32, 74).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(40, 74).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.8361F, -1.1157F, 0F, 0F));
		PartDefinition leg_l1_meta = leg_l1_tibia.addOrReplaceChild("leg_l1_meta", CubeListBuilder.create()
				.texOffs(154, 0).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 12F, new CubeDeformation(0F))
				.texOffs(48, 74).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 8.9644F, -0.263F, 0F, 0F));
		PartDefinition leg_l1_tarsus = leg_l1_meta.addOrReplaceChild("leg_l1_tarsus", CubeListBuilder.create()
				.texOffs(48, 78).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(132, 81).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(136, 81).addBox(-0.5F, -0.5F, 1F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 11.7532F, 0.6595F, 0F, 0F));

		return LayerDefinition.create(meshdefinition, 256, 256);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		if (entity.deathState().isStarted()) {           // 사망은 단독 (렌더러의 기본 사망 회전은 끌 것)
			this.animate(entity.deathState(), InfectedSpiderAnimations.DEATH, ageInTicks);
			return;
		}
		if (entity.isClimbing()) this.animateWalk(InfectedSpiderAnimations.CLIMB, limbSwing, limbSwingAmount, 1.6F, 2.5F);
		else if (entity.isRunning()) this.animateWalk(InfectedSpiderAnimations.RUN, limbSwing, limbSwingAmount, 1.0F, 2.5F);
		else this.animateWalk(InfectedSpiderAnimations.WALK, limbSwing, limbSwingAmount, 1.6F, 2.5F);
		this.animate(entity.idleState(), InfectedSpiderAnimations.IDLE, ageInTicks);
		this.animate(entity.cocoonState(), InfectedSpiderAnimations.COCOON, ageInTicks);
		this.animate(entity.hoistState(), InfectedSpiderAnimations.HOIST, ageInTicks);
		this.animate(entity.biteState(), InfectedSpiderAnimations.BITE, ageInTicks);
		this.animate(entity.stabState(), InfectedSpiderAnimations.STAB, ageInTicks);
		this.animate(entity.webState(), InfectedSpiderAnimations.SHOOT_WEB, ageInTicks);
		this.animate(entity.hurtState(), InfectedSpiderAnimations.HURT, ageInTicks);
		this.head.yRot += netHeadYaw * ((float) Math.PI / 180F) * 0.25F;   // 머리는 살짝만 따라 봄 (몸 전체가 돌아감)
		this.head.xRot += headPitch * ((float) Math.PI / 180F) * 0.2F;
		this.mouth_eye.x += Math.max(-0.6F, Math.min(0.6F, -netHeadYaw / 60F));   // 입 속 붉은 눈이 대상 쪽으로 굴러감 (프롬프트 4장)
		this.mouth_eye.y += Math.max(-0.4F, Math.min(0.4F, headPitch / 60F));
	}
}
