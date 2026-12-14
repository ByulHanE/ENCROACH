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
import com.example.encroach.client.animation.RopenAnimations;

/**
 * ropen — 자동 생성 모델 (Blockbench 좌표 → NeoForge 1.21.1).
 * 같은 폴더의 ropen.bbmodel 과 내용이 같다. 텍스처: textures/ropen.png (256x256).
 * 뼈 이름·회전 중심은 README.md 의 표를 따른다. 애니메이션은 setupAnim 에서 이 뼈들을 움직여 구현한다.
 * modid(LAYER_LOCATION 네임스페이스)와 패키지는 실제 모드에 맞게 바꿀 것.
 */
public class RopenModel<T extends Entity & RopenModel.Animated> extends HierarchicalModel<T> {
	/** 엔티티가 구현할 것. 상태는 서버가 동작을 시작하는 그 틱에 엔티티 이벤트로 클라이언트에서 start(tickCount). */
	public interface Animated {
		AnimationState flyState();
		AnimationState glideState();
		AnimationState diveState();
		AnimationState rakeState();
		AnimationState grab_carryState();
		AnimationState bombState();
		AnimationState gustState();
		AnimationState stingState();
		AnimationState hurtState();
		AnimationState deathState();
		AnimationState evolveState();
		/** 살아 있는 등 포자 주머니 (비트 1 오른쪽 · 2 가운데 · 4 왼쪽) — 터진 것은 안 그림 */
		default int sacMask() { return 7; }
	}

	public static final ModelLayerLocation LAYER_LOCATION =
			new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "ropen"), "main");
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart sac_r;
	private final ModelPart sac_m;
	private final ModelPart sac_l;
	private final ModelPart neck;
	private final ModelPart head;
	private final ModelPart jaw;
	private final ModelPart crest_1;
	private final ModelPart crest_1_tip;
	private final ModelPart crest_2;
	private final ModelPart wing_r_1;
	private final ModelPart wing_r_2;
	private final ModelPart wing_r_3;
	private final ModelPart wing_l_1;
	private final ModelPart wing_l_2;
	private final ModelPart wing_l_3;
	private final ModelPart claw_r_1;
	private final ModelPart claw_r_2;
	private final ModelPart claw_r_f1;
	private final ModelPart claw_r_f2;
	private final ModelPart claw_r_f3;
	private final ModelPart claw_l_1;
	private final ModelPart claw_l_2;
	private final ModelPart claw_l_f1;
	private final ModelPart claw_l_f2;
	private final ModelPart claw_l_f3;
	private final ModelPart tail_1;
	private final ModelPart tail_2;
	private final ModelPart tail_3;
	private final ModelPart tail_4;
	private final ModelPart stinger;

	public RopenModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.sac_r = this.body.getChild("sac_r");
		this.sac_m = this.body.getChild("sac_m");
		this.sac_l = this.body.getChild("sac_l");
		this.neck = this.body.getChild("neck");
		this.head = this.neck.getChild("head");
		this.jaw = this.head.getChild("jaw");
		this.crest_1 = this.head.getChild("crest_1");
		this.crest_1_tip = this.crest_1.getChild("crest_1_tip");
		this.crest_2 = this.head.getChild("crest_2");
		this.wing_r_1 = this.body.getChild("wing_r_1");
		this.wing_r_2 = this.wing_r_1.getChild("wing_r_2");
		this.wing_r_3 = this.wing_r_2.getChild("wing_r_3");
		this.wing_l_1 = this.body.getChild("wing_l_1");
		this.wing_l_2 = this.wing_l_1.getChild("wing_l_2");
		this.wing_l_3 = this.wing_l_2.getChild("wing_l_3");
		this.claw_r_1 = this.body.getChild("claw_r_1");
		this.claw_r_2 = this.claw_r_1.getChild("claw_r_2");
		this.claw_r_f1 = this.claw_r_2.getChild("claw_r_f1");
		this.claw_r_f2 = this.claw_r_2.getChild("claw_r_f2");
		this.claw_r_f3 = this.claw_r_2.getChild("claw_r_f3");
		this.claw_l_1 = this.body.getChild("claw_l_1");
		this.claw_l_2 = this.claw_l_1.getChild("claw_l_2");
		this.claw_l_f1 = this.claw_l_2.getChild("claw_l_f1");
		this.claw_l_f2 = this.claw_l_2.getChild("claw_l_f2");
		this.claw_l_f3 = this.claw_l_2.getChild("claw_l_f3");
		this.tail_1 = this.body.getChild("tail_1");
		this.tail_2 = this.tail_1.getChild("tail_2");
		this.tail_3 = this.tail_2.getChild("tail_3");
		this.tail_4 = this.tail_3.getChild("tail_4");
		this.stinger = this.tail_4.getChild("stinger");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-5F, -3F, -9F, 10F, 5F, 18F, new CubeDeformation(0F))
				.texOffs(0, 23).addBox(-3F, 2F, -7F, 6F, 2F, 12F, new CubeDeformation(0F))
				.texOffs(90, 52).addBox(-0.5F, -4F, -7F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(96, 52).addBox(-0.5F, -4F, -4F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(102, 52).addBox(-0.5F, -4F, -1F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(108, 52).addBox(-0.5F, -4F, 2F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(114, 52).addBox(-0.5F, -4F, 5F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(196, 45).addBox(-5.5F, -4F, -6F, 3F, 2F, 4F, new CubeDeformation(0F))
				.texOffs(242, 45).addBox(3.5F, -1F, 3F, 2F, 2F, 3F, new CubeDeformation(0F))
				.texOffs(120, 52).addBox(2F, 2F, -3F, 2F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 8F, 0F, 0F, 0F, 0F));
		PartDefinition sac_r = body.addOrReplaceChild("sac_r", CubeListBuilder.create()
				.texOffs(142, 23).addBox(-2.5F, -4F, -2.5F, 5F, 4F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-3.5F, -3F, -1F, 0F, 0F, 0F));
		PartDefinition sac_m = body.addOrReplaceChild("sac_m", CubeListBuilder.create()
				.texOffs(216, 23).addBox(-2F, -4F, -2F, 4F, 4F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -3F, 3F, 0F, 0F, 0F));
		PartDefinition sac_l = body.addOrReplaceChild("sac_l", CubeListBuilder.create()
				.texOffs(210, 45).addBox(-1.5F, -3F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3.5F, -3F, 6F, 0F, 0F, 0F));
		PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create()
				.texOffs(228, 37).addBox(-3F, -2F, 0F, 6F, 4F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -0.5F, -9F, -3.1416F, 0F, 3.1416F));
		PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(36, 23).addBox(-4F, -2.5F, 0F, 8F, 3F, 9F, new CubeDeformation(0F))
				.texOffs(128, 52).addBox(2.5F, 0F, 2F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(132, 52).addBox(0.9F, 0F, 6F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(136, 52).addBox(-0.7F, 0F, 6F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(140, 52).addBox(-2.3F, 0F, 6F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(144, 52).addBox(-3.9F, 0F, 2F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(148, 52).addBox(2.5F, 0F, 8F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(152, 52).addBox(0.9F, 0F, 8F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(156, 52).addBox(-0.7F, 0F, 8F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(160, 52).addBox(-2.3F, 0F, 8F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(164, 52).addBox(-3.9F, 0F, 8F, 1F, 2F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -0.5F, 3F, -0.1194F, 0F, 0F));
		PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
				.texOffs(92, 23).addBox(-3.5F, 0F, 0F, 7F, 2F, 8F, new CubeDeformation(0F))
				.texOffs(168, 52).addBox(1.8F, -2F, 6F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(172, 52).addBox(0F, -2F, 6F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(176, 52).addBox(-1.8F, -2F, 6F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(180, 52).addBox(-3.6F, -2F, 6F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(222, 45).addBox(-2.5F, -1F, 1F, 5F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0.5F, 1F, -0.3442F, 0F, 0F));
		PartDefinition crest_1 = head.addOrReplaceChild("crest_1", CubeListBuilder.create()
				.texOffs(0, 52).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.5F, -2.5F, 3F, -2.2727F, 0.4601F, 3.0821F));
		PartDefinition crest_1_tip = crest_1.addOrReplaceChild("crest_1_tip", CubeListBuilder.create()
				.texOffs(10, 52).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.1533F, -0.4646F, 0F, 0F));
		PartDefinition crest_2 = head.addOrReplaceChild("crest_2", CubeListBuilder.create()
				.texOffs(20, 52).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(2F, -2.5F, 5F, -2.5718F, -0.5362F, -3.0702F));
		PartDefinition wing_r_1 = body.addOrReplaceChild("wing_r_1", CubeListBuilder.create()
				.texOffs(192, 0).addBox(-1F, -1F, 0F, 2F, 2F, 13F, new CubeDeformation(0F))
				.texOffs(0, 45).addBox(1F, -0.5F, 0F, 12F, 1F, 6F, new CubeDeformation(0F))
				.texOffs(36, 45).addBox(1F, -0.5F, 7F, 10F, 1F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-5F, -2F, -4F, 0.1136F, -1.4181F, 0F));
		PartDefinition wing_r_2 = wing_r_1.addOrReplaceChild("wing_r_2", CubeListBuilder.create()
				.texOffs(56, 0).addBox(-1F, -1F, 0F, 2F, 2F, 15F, new CubeDeformation(0F))
				.texOffs(0, 37).addBox(1F, -0.5F, 0F, 10F, 1F, 7F, new CubeDeformation(0F))
				.texOffs(34, 37).addBox(1F, -0.5F, 8F, 8F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 13.2382F, -0.1488F, 0.1248F, -0.0143F));
		PartDefinition wing_r_3 = wing_r_2.addOrReplaceChild("wing_r_3", CubeListBuilder.create()
				.texOffs(90, 0).addBox(-1F, -1F, 0F, 2F, 2F, 15F, new CubeDeformation(0F))
				.texOffs(64, 37).addBox(1F, -0.5F, 0F, 8F, 1F, 7F, new CubeDeformation(0F))
				.texOffs(94, 37).addBox(1F, -0.5F, 8F, 5F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 14.5688F, -0.0993F, 0.0647F, 0.0022F));
		PartDefinition wing_l_1 = body.addOrReplaceChild("wing_l_1", CubeListBuilder.create()
				.texOffs(222, 0).addBox(-1F, -1F, 0F, 2F, 2F, 13F, new CubeDeformation(0F))
				.texOffs(68, 45).addBox(-13F, -0.5F, 0F, 12F, 1F, 6F, new CubeDeformation(0F))
				.texOffs(104, 45).addBox(-11F, -0.5F, 7F, 10F, 1F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(5F, -2F, -4F, 0.1136F, 1.4181F, 0F));
		PartDefinition wing_l_2 = wing_l_1.addOrReplaceChild("wing_l_2", CubeListBuilder.create()
				.texOffs(124, 0).addBox(-1F, -1F, 0F, 2F, 2F, 15F, new CubeDeformation(0F))
				.texOffs(136, 45).addBox(-11F, -0.5F, 0F, 10F, 1F, 6F, new CubeDeformation(0F))
				.texOffs(118, 37).addBox(-9F, -0.5F, 8F, 8F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 13.2382F, -0.1488F, -0.1248F, 0.0143F));
		PartDefinition wing_l_3 = wing_l_2.addOrReplaceChild("wing_l_3", CubeListBuilder.create()
				.texOffs(158, 0).addBox(-1F, -1F, 0F, 2F, 2F, 15F, new CubeDeformation(0F))
				.texOffs(148, 37).addBox(-9F, -0.5F, 0F, 8F, 1F, 7F, new CubeDeformation(0F))
				.texOffs(178, 37).addBox(-3F, -0.5F, 8F, 2F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 14.5688F, -0.0993F, -0.0647F, -0.0022F));
		PartDefinition claw_r_1 = body.addOrReplaceChild("claw_r_1", CubeListBuilder.create()
				.texOffs(196, 37).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-3F, 3F, -6F, -1.2141F, -1.1071F, 0F));
		PartDefinition claw_r_2 = claw_r_1.addOrReplaceChild("claw_r_2", CubeListBuilder.create()
				.texOffs(70, 23).addBox(-1F, -1F, 0F, 2F, 2F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.4031F, 1.1981F, -0.3068F, -2.1255F));
		PartDefinition claw_r_f1 = claw_r_2.addOrReplaceChild("claw_r_f1", CubeListBuilder.create()
				.texOffs(30, 52).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.2F, 0F, 7F, -0.1969F, -0.1845F, -0.1167F));
		PartDefinition claw_r_f2 = claw_r_2.addOrReplaceChild("claw_r_f2", CubeListBuilder.create()
				.texOffs(40, 52).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 7F, -0.2268F, 0.053F, 0.0331F));
		PartDefinition claw_r_f3 = claw_r_2.addOrReplaceChild("claw_r_f3", CubeListBuilder.create()
				.texOffs(50, 52).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.2F, 0F, 7F, -0.1805F, 0.2892F, 0.1867F));
		PartDefinition claw_l_1 = body.addOrReplaceChild("claw_l_1", CubeListBuilder.create()
				.texOffs(212, 37).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3F, 3F, -6F, -1.2141F, 1.1071F, 0F));
		PartDefinition claw_l_2 = claw_l_1.addOrReplaceChild("claw_l_2", CubeListBuilder.create()
				.texOffs(162, 23).addBox(-1F, -1F, 0F, 2F, 2F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.4031F, 1.2999F, 0.3029F, 2.1469F));
		PartDefinition claw_l_f1 = claw_l_2.addOrReplaceChild("claw_l_f1", CubeListBuilder.create()
				.texOffs(60, 52).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.2F, 0F, 6F, -0.2757F, -0.3239F, -0.1681F));
		PartDefinition claw_l_f2 = claw_l_2.addOrReplaceChild("claw_l_f2", CubeListBuilder.create()
				.texOffs(70, 52).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6F, -0.3218F, -0.0744F, -0.0371F));
		PartDefinition claw_l_f3 = claw_l_2.addOrReplaceChild("claw_l_f3", CubeListBuilder.create()
				.texOffs(80, 52).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.2F, 0F, 6F, -0.2954F, 0.1763F, 0.0889F));
		PartDefinition tail_1 = body.addOrReplaceChild("tail_1", CubeListBuilder.create()
				.texOffs(122, 23).addBox(-2F, -2F, 0F, 4F, 4F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -0.5F, 9F, 0.0831F, 0F, 0F));
		PartDefinition tail_2 = tail_1.addOrReplaceChild("tail_2", CubeListBuilder.create()
				.texOffs(180, 23).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.0208F, -0.1663F, -0.0829F, 0.0069F));
		PartDefinition tail_3 = tail_2.addOrReplaceChild("tail_3", CubeListBuilder.create()
				.texOffs(198, 23).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.0415F, -0.0806F, 0.1657F, 0.0139F));
		PartDefinition tail_4 = tail_3.addOrReplaceChild("tail_4", CubeListBuilder.create()
				.texOffs(168, 45).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.1033F, 0.0654F, 0.0163F, 0.0027F));
		PartDefinition stinger = tail_4.addOrReplaceChild("stinger", CubeListBuilder.create()
				.texOffs(182, 45).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.0498F, -0.2808F, -0.0992F, -0.0099F));

		return LayerDefinition.create(meshdefinition, 256, 256);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(T e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		int sm = e.sacMask(); this.sac_r.visible = (sm & 1) != 0; this.sac_m.visible = (sm & 2) != 0; this.sac_l.visible = (sm & 4) != 0;
		if (e.deathState().isStarted()) { this.animate(e.deathState(), RopenAnimations.DEATH, ageInTicks); return; }
		if (e.evolveState().isStarted()) { this.animate(e.evolveState(), RopenAnimations.EVOLVE, ageInTicks); return; }
		if (e.grab_carryState().isStarted()) { this.animate(e.grab_carryState(), RopenAnimations.GRAB_CARRY, ageInTicks); return; }
		boolean busy = e.diveState().isStarted() || e.rakeState().isStarted() || e.bombState().isStarted() || e.gustState().isStarted() || e.stingState().isStarted();
		if (!busy) { if (e.glideState().isStarted()) this.animate(e.glideState(), RopenAnimations.GLIDE, ageInTicks); else this.animate(e.flyState(), RopenAnimations.FLY, ageInTicks); }
		this.animate(e.diveState(), RopenAnimations.DIVE, ageInTicks);
		this.animate(e.rakeState(), RopenAnimations.RAKE, ageInTicks);
		this.animate(e.bombState(), RopenAnimations.BOMB, ageInTicks);
		this.animate(e.gustState(), RopenAnimations.GUST, ageInTicks);
		this.animate(e.stingState(), RopenAnimations.STING, ageInTicks);
		this.animate(e.hurtState(), RopenAnimations.HURT, ageInTicks);
	}
}
