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
import com.example.encroach.client.animation.MutantPillar1Animations;

/**
 * mutant_pillar_1 — 자동 생성 모델 (Blockbench 좌표 → NeoForge 1.21.1).
 * 같은 폴더의 mutant_pillar_1.bbmodel 과 내용이 같다. 텍스처: textures/mutant_pillar_1.png (128x128).
 * 뼈 이름·회전 중심은 README.md 의 표를 따른다. 애니메이션은 setupAnim 에서 이 뼈들을 움직여 구현한다.
 */
public class MutantPillar1Model<T extends Entity & MutantPillar1Model.Animated> extends HierarchicalModel<T> {
	/** 엔티티가 구현할 것. 상태는 서버가 동작을 시작하는 그 틱에 엔티티 이벤트로 클라이언트에서 start(tickCount). */
	public interface Animated {
		AnimationState idleState();
		AnimationState aggroState();
		AnimationState spawnState();
		AnimationState pullState();
		AnimationState hurtState();
		AnimationState deathState();
	}

	public static final ModelLayerLocation LAYER_LOCATION =
			new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "mutant_pillar_1"), "main");
	private final ModelPart root;
	private final ModelPart base;
	private final ModelPart root0_1;
	private final ModelPart root0_2;
	private final ModelPart root1_1;
	private final ModelPart root1_2;
	private final ModelPart root2_1;
	private final ModelPart root2_2;
	private final ModelPart root3_1;
	private final ModelPart root3_2;
	private final ModelPart sprout0_1;
	private final ModelPart sprout0_2;
	private final ModelPart sprout0_3;
	private final ModelPart sprout1_1;
	private final ModelPart sprout1_2;
	private final ModelPart sprout1_3;
	private final ModelPart sprout2_1;
	private final ModelPart sprout2_2;
	private final ModelPart sprout2_3;
	private final ModelPart sprout3_1;
	private final ModelPart sprout3_2;
	private final ModelPart sprout3_3;
	private final ModelPart sprout4_1;
	private final ModelPart sprout4_2;
	private final ModelPart sprout4_3;
	private final ModelPart stem_1;
	private final ModelPart stem_2;
	private final ModelPart leaf0_0_1;
	private final ModelPart leaf0_0_2;
	private final ModelPart leaf0_0_3;
	private final ModelPart leaf0_1_1;
	private final ModelPart leaf0_1_2;
	private final ModelPart leaf0_1_3;
	private final ModelPart bud_leaf0_1;
	private final ModelPart bud_leaf0_2;
	private final ModelPart bud_leaf0_3;
	private final ModelPart bud_leaf1_1;
	private final ModelPart bud_leaf1_2;
	private final ModelPart bud_leaf1_3;

	public MutantPillar1Model(ModelPart root) {
		this.root = root;
		this.base = root.getChild("base");
		this.root0_1 = this.base.getChild("root0_1");
		this.root0_2 = this.root0_1.getChild("root0_2");
		this.root1_1 = this.base.getChild("root1_1");
		this.root1_2 = this.root1_1.getChild("root1_2");
		this.root2_1 = this.base.getChild("root2_1");
		this.root2_2 = this.root2_1.getChild("root2_2");
		this.root3_1 = this.base.getChild("root3_1");
		this.root3_2 = this.root3_1.getChild("root3_2");
		this.sprout0_1 = this.base.getChild("sprout0_1");
		this.sprout0_2 = this.sprout0_1.getChild("sprout0_2");
		this.sprout0_3 = this.sprout0_2.getChild("sprout0_3");
		this.sprout1_1 = this.base.getChild("sprout1_1");
		this.sprout1_2 = this.sprout1_1.getChild("sprout1_2");
		this.sprout1_3 = this.sprout1_2.getChild("sprout1_3");
		this.sprout2_1 = this.base.getChild("sprout2_1");
		this.sprout2_2 = this.sprout2_1.getChild("sprout2_2");
		this.sprout2_3 = this.sprout2_2.getChild("sprout2_3");
		this.sprout3_1 = this.base.getChild("sprout3_1");
		this.sprout3_2 = this.sprout3_1.getChild("sprout3_2");
		this.sprout3_3 = this.sprout3_2.getChild("sprout3_3");
		this.sprout4_1 = this.base.getChild("sprout4_1");
		this.sprout4_2 = this.sprout4_1.getChild("sprout4_2");
		this.sprout4_3 = this.sprout4_2.getChild("sprout4_3");
		this.stem_1 = this.base.getChild("stem_1");
		this.stem_2 = this.stem_1.getChild("stem_2");
		this.leaf0_0_1 = this.stem_2.getChild("leaf0_0_1");
		this.leaf0_0_2 = this.leaf0_0_1.getChild("leaf0_0_2");
		this.leaf0_0_3 = this.leaf0_0_2.getChild("leaf0_0_3");
		this.leaf0_1_1 = this.stem_2.getChild("leaf0_1_1");
		this.leaf0_1_2 = this.leaf0_1_1.getChild("leaf0_1_2");
		this.leaf0_1_3 = this.leaf0_1_2.getChild("leaf0_1_3");
		this.bud_leaf0_1 = this.stem_2.getChild("bud_leaf0_1");
		this.bud_leaf0_2 = this.bud_leaf0_1.getChild("bud_leaf0_2");
		this.bud_leaf0_3 = this.bud_leaf0_2.getChild("bud_leaf0_3");
		this.bud_leaf1_1 = this.stem_2.getChild("bud_leaf1_1");
		this.bud_leaf1_2 = this.bud_leaf1_1.getChild("bud_leaf1_2");
		this.bud_leaf1_3 = this.bud_leaf1_2.getChild("bud_leaf1_3");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition base = partdefinition.addOrReplaceChild("base", CubeListBuilder.create()
				.texOffs(0, 14).addBox(-5F, -1F, -5F, 10F, 1F, 10F, new CubeDeformation(0F))
				.texOffs(40, 14).addBox(-5F, -2F, -5F, 10F, 1F, 10F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
		PartDefinition root0_1 = base.addOrReplaceChild("root0_1", CubeListBuilder.create()
				.texOffs(54, 39).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.9319F, -2F, 0.5176F, 0.5586F, -1.309F, 0F));
		PartDefinition root0_2 = root0_1.addOrReplaceChild("root0_2", CubeListBuilder.create()
				.texOffs(62, 39).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.8868F, -1.2282F, 0F, 0F));
		PartDefinition root1_1 = base.addOrReplaceChild("root1_1", CubeListBuilder.create()
				.texOffs(38, 33).addBox(-1F, -1F, 0F, 2F, 2F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0.5176F, -2F, 1.9319F, 0.6202F, 0.2618F, 0F));
		PartDefinition root1_2 = root1_1.addOrReplaceChild("root1_2", CubeListBuilder.create()
				.texOffs(48, 33).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.4409F, -1.3565F, 0F, 0F));
		PartDefinition root2_1 = base.addOrReplaceChild("root2_1", CubeListBuilder.create()
				.texOffs(70, 39).addBox(-1F, -1F, 0F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.9319F, -2F, -0.5176F, -2.583F, 1.309F, 3.1416F));
		PartDefinition root2_2 = root2_1.addOrReplaceChild("root2_2", CubeListBuilder.create()
				.texOffs(78, 39).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.8868F, -1.2282F, 0F, 0F));
		PartDefinition root3_1 = base.addOrReplaceChild("root3_1", CubeListBuilder.create()
				.texOffs(58, 33).addBox(-1F, -1F, 0F, 2F, 2F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-0.5176F, -2F, -1.9319F, -2.5213F, -0.2618F, 3.1416F));
		PartDefinition root3_2 = root3_1.addOrReplaceChild("root3_2", CubeListBuilder.create()
				.texOffs(68, 33).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.4409F, -1.3565F, 0F, 0F));
		PartDefinition sprout0_1 = base.addOrReplaceChild("sprout0_1", CubeListBuilder.create()
				.texOffs(78, 33).addBox(-1F, -0.5F, 0F, 2F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-2.8F, -1.5F, 0F, 1.2252F, -1.5708F, 0F));
		PartDefinition sprout0_2 = sprout0_1.addOrReplaceChild("sprout0_2", CubeListBuilder.create()
				.texOffs(86, 39).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.7199F, -0.3115F, 0F, 0F));
		PartDefinition sprout0_3 = sprout0_2.addOrReplaceChild("sprout0_3", CubeListBuilder.create()
				.texOffs(8, 44).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.0943F, -1.4541F, 0F, 0F));
		PartDefinition sprout1_1 = base.addOrReplaceChild("sprout1_1", CubeListBuilder.create()
				.texOffs(88, 25).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-0.7251F, -1.5F, 3.7302F, 1.2252F, -0.192F, 0F));
		PartDefinition sprout1_2 = sprout1_1.addOrReplaceChild("sprout1_2", CubeListBuilder.create()
				.texOffs(90, 33).addBox(-1F, -0.5F, 0F, 2F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.7827F, -0.3115F, 0F, 0F));
		PartDefinition sprout1_3 = sprout1_2.addOrReplaceChild("sprout1_3", CubeListBuilder.create()
				.texOffs(94, 39).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.9784F, -1.4541F, 0F, 0F));
		PartDefinition sprout2_1 = base.addOrReplaceChild("sprout2_1", CubeListBuilder.create()
				.texOffs(40, 25).addBox(-1F, -0.5F, 0F, 2F, 1F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(4.4505F, -1.5F, 1.7981F, 1.2252F, 1.1868F, 0F));
		PartDefinition sprout2_2 = sprout2_1.addOrReplaceChild("sprout2_2", CubeListBuilder.create()
				.texOffs(104, 25).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.8455F, -0.3115F, 0F, 0F));
		PartDefinition sprout2_3 = sprout2_2.addOrReplaceChild("sprout2_3", CubeListBuilder.create()
				.texOffs(102, 33).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.8624F, -1.4541F, 0F, 0F));
		PartDefinition sprout3_1 = base.addOrReplaceChild("sprout3_1", CubeListBuilder.create()
				.texOffs(112, 33).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.525F, -1.5F, -2.3483F, -1.9164F, 0.576F, 3.1416F));
		PartDefinition sprout3_2 = sprout3_1.addOrReplaceChild("sprout3_2", CubeListBuilder.create()
				.texOffs(102, 39).addBox(-1F, -0.5F, 0F, 2F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.7199F, -0.3115F, 0F, 0F));
		PartDefinition sprout3_3 = sprout3_2.addOrReplaceChild("sprout3_3", CubeListBuilder.create()
				.texOffs(14, 44).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.0943F, -1.4541F, 0F, 0F));
		PartDefinition sprout4_1 = base.addOrReplaceChild("sprout4_1", CubeListBuilder.create()
				.texOffs(0, 33).addBox(-1F, -0.5F, 0F, 2F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-2.7335F, -1.5F, -2.6397F, -1.9164F, -0.8029F, 3.1416F));
		PartDefinition sprout4_2 = sprout4_1.addOrReplaceChild("sprout4_2", CubeListBuilder.create()
				.texOffs(0, 39).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.7827F, -0.3115F, 0F, 0F));
		PartDefinition sprout4_3 = sprout4_2.addOrReplaceChild("sprout4_3", CubeListBuilder.create()
				.texOffs(112, 39).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.9784F, -1.4541F, 0F, 0F));
		PartDefinition stem_1 = base.addOrReplaceChild("stem_1", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-2F, -2F, 0F, 4F, 4F, 10F, new CubeDeformation(0F))
				.texOffs(54, 0).addBox(-3F, -1F, 0F, 2F, 2F, 10F, new CubeDeformation(0F))
				.texOffs(80, 14).addBox(1.4983F, -0.5832F, 1F, 1F, 1F, 9F, new CubeDeformation(0F))
				.texOffs(20, 44).addBox(-1F, 2F, 1F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(28, 44).addBox(-1F, 2F, 4F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(36, 44).addBox(-1F, 2F, 7F, 2F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -1.5F, 0F, 1.5109F, 0F, 0F));
		PartDefinition stem_2 = stem_1.addOrReplaceChild("stem_2", CubeListBuilder.create()
				.texOffs(28, 0).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 10F, new CubeDeformation(0F))
				.texOffs(78, 0).addBox(-0.5151F, -2.4195F, 0F, 2F, 2F, 10F, new CubeDeformation(0F))
				.texOffs(100, 14).addBox(-0.9255F, 0.9384F, 1F, 1F, 1F, 9F, new CubeDeformation(0F))
				.texOffs(44, 44).addBox(-1F, 1.5F, 1F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(52, 44).addBox(-1F, 1.5F, 4F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(60, 44).addBox(-1F, 1.5F, 7F, 2F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.018F, -0.1539F, -0.054F, 2.02F));
		PartDefinition leaf0_0_1 = stem_2.addOrReplaceChild("leaf0_0_1", CubeListBuilder.create()
				.texOffs(0, 25).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0.3182F, 0.8343F, 2.1237F, -0.3249F, 0.0914F, -0.7935F));
		PartDefinition leaf0_0_2 = leaf0_0_1.addOrReplaceChild("leaf0_0_2", CubeListBuilder.create()
				.texOffs(56, 25).addBox(-1F, -0.5F, 0F, 2F, 1F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.5551F, -0.3415F, 0F, 0F));
		PartDefinition leaf0_0_3 = leaf0_0_2.addOrReplaceChild("leaf0_0_3", CubeListBuilder.create()
				.texOffs(14, 33).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.7725F, -1.3552F, 0F, 0F));
		PartDefinition leaf0_1_1 = stem_2.addOrReplaceChild("leaf0_1_1", CubeListBuilder.create()
				.texOffs(20, 25).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.3995F, -0.8283F, 1.91F, -0.5041F, -0.0914F, 2.3481F));
		PartDefinition leaf0_1_2 = leaf0_1_1.addOrReplaceChild("leaf0_1_2", CubeListBuilder.create()
				.texOffs(72, 25).addBox(-1F, -0.5F, 0F, 2F, 1F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.5551F, -0.3415F, 0F, 0F));
		PartDefinition leaf0_1_3 = leaf0_1_2.addOrReplaceChild("leaf0_1_3", CubeListBuilder.create()
				.texOffs(26, 33).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.7725F, -1.3552F, 0F, 0F));
		PartDefinition bud_leaf0_1 = stem_2.addOrReplaceChild("bud_leaf0_1", CubeListBuilder.create()
				.texOffs(10, 39).addBox(-1F, -0.5F, 0F, 2F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.0823F, -0.1251F, 0.1055F, -0.9683F));
		PartDefinition bud_leaf0_2 = bud_leaf0_1.addOrReplaceChild("bud_leaf0_2", CubeListBuilder.create()
				.texOffs(120, 39).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.5693F, -0.2075F, 0F, 0F));
		PartDefinition bud_leaf0_3 = bud_leaf0_2.addOrReplaceChild("bud_leaf0_3", CubeListBuilder.create()
				.texOffs(22, 39).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 2.6655F, -1.7063F, 0F, 0F));
		PartDefinition bud_leaf1_1 = stem_2.addOrReplaceChild("bud_leaf1_1", CubeListBuilder.create()
				.texOffs(32, 39).addBox(-1F, -0.5F, 0F, 2F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.0823F, -0.2697F, -0.1055F, 2.1733F));
		PartDefinition bud_leaf1_2 = bud_leaf1_1.addOrReplaceChild("bud_leaf1_2", CubeListBuilder.create()
				.texOffs(0, 44).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.5693F, -0.2075F, 0F, 0F));
		PartDefinition bud_leaf1_3 = bud_leaf1_2.addOrReplaceChild("bud_leaf1_3", CubeListBuilder.create()
				.texOffs(44, 39).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 2.6655F, -1.7063F, 0F, 0F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(T e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		if (e.deathState().isStarted()) { this.animate(e.deathState(), MutantPillar1Animations.DEATH, ageInTicks); return; }
		// 공격 동작은 온몸 자세를 다 갖고 있으므로 단독 재생(겹치면 판정 위치가 어긋남).
		if (playing(e.spawnState(), MutantPillar1Animations.SPAWN, ageInTicks)) this.animate(e.spawnState(), MutantPillar1Animations.SPAWN, ageInTicks);
		else if (playing(e.pullState(), MutantPillar1Animations.PULL, ageInTicks)) this.animate(e.pullState(), MutantPillar1Animations.PULL, ageInTicks);
		else if (e.aggroState().isStarted()) this.animate(e.aggroState(), MutantPillar1Animations.AGGRO, ageInTicks);
		else this.animate(e.idleState(), MutantPillar1Animations.IDLE, ageInTicks);
		this.animate(e.hurtState(), MutantPillar1Animations.HURT, ageInTicks);
	}

	/** 상태가 시작됐고 아직 동작 길이가 안 지났는가. */
	private static boolean playing(AnimationState s, AnimationDefinition d, float ageInTicks) {
		if (!s.isStarted()) return false;
		s.updateTime(ageInTicks, 1.0F);
		return s.getAccumulatedTime() < (long) (d.lengthInSeconds() * 1000.0F);
	}
}
