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
import com.example.encroach.client.animation.MutantPillar3Animations;

/**
 * mutant_pillar_3 — 자동 생성 모델 (Blockbench 좌표 → NeoForge 1.21.1).
 * 같은 폴더의 mutant_pillar_3.bbmodel 과 내용이 같다. 텍스처: textures/mutant_pillar_3.png (256x256).
 * 뼈 이름·회전 중심은 README.md 의 표를 따른다. 애니메이션은 setupAnim 에서 이 뼈들을 움직여 구현한다.
 */
public class MutantPillar3Model<T extends Entity & MutantPillar3Model.Animated> extends HierarchicalModel<T> {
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
			new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "mutant_pillar_3"), "main");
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
	private final ModelPart root4_1;
	private final ModelPart root4_2;
	private final ModelPart root5_1;
	private final ModelPart root5_2;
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
	private final ModelPart sprout5_1;
	private final ModelPart sprout5_2;
	private final ModelPart sprout5_3;
	private final ModelPart sprout6_1;
	private final ModelPart sprout6_2;
	private final ModelPart sprout6_3;
	private final ModelPart sprout7_1;
	private final ModelPart sprout7_2;
	private final ModelPart sprout7_3;
	private final ModelPart sprout8_1;
	private final ModelPart sprout8_2;
	private final ModelPart sprout8_3;
	private final ModelPart stem_1;
	private final ModelPart stem_2;
	private final ModelPart stem_3;
	private final ModelPart stem_4;
	private final ModelPart leaf2_0_1;
	private final ModelPart leaf2_0_2;
	private final ModelPart leaf2_0_3;
	private final ModelPart leaf2_1_1;
	private final ModelPart leaf2_1_2;
	private final ModelPart leaf2_1_3;
	private final ModelPart leaf2_2_1;
	private final ModelPart leaf2_2_2;
	private final ModelPart leaf2_2_3;
	private final ModelPart cup;
	private final ModelPart petal0_1;
	private final ModelPart petal0_2;
	private final ModelPart petal0_3;
	private final ModelPart petal1_1;
	private final ModelPart petal1_2;
	private final ModelPart petal1_3;
	private final ModelPart petal2_1;
	private final ModelPart petal2_2;
	private final ModelPart petal2_3;
	private final ModelPart petal3_1;
	private final ModelPart petal3_2;
	private final ModelPart petal3_3;
	private final ModelPart petal4_1;
	private final ModelPart petal4_2;
	private final ModelPart petal4_3;
	private final ModelPart petal5_1;
	private final ModelPart petal5_2;
	private final ModelPart petal5_3;
	private final ModelPart stamen0_1;
	private final ModelPart stamen0_2;
	private final ModelPart anther0;
	private final ModelPart stamen1_1;
	private final ModelPart stamen1_2;
	private final ModelPart anther1;
	private final ModelPart stamen2_1;
	private final ModelPart stamen2_2;
	private final ModelPart anther2;
	private final ModelPart stamen3_1;
	private final ModelPart stamen3_2;
	private final ModelPart anther3;
	private final ModelPart stamen4_1;
	private final ModelPart stamen4_2;
	private final ModelPart anther4;
	private final ModelPart leaf1_0_1;
	private final ModelPart leaf1_0_2;
	private final ModelPart leaf1_0_3;
	private final ModelPart leaf1_1_1;
	private final ModelPart leaf1_1_2;
	private final ModelPart leaf1_1_3;
	private final ModelPart leaf1_2_1;
	private final ModelPart leaf1_2_2;
	private final ModelPart leaf1_2_3;
	private final ModelPart leaf0_0_1;
	private final ModelPart leaf0_0_2;
	private final ModelPart leaf0_0_3;
	private final ModelPart leaf0_1_1;
	private final ModelPart leaf0_1_2;
	private final ModelPart leaf0_1_3;
	private final ModelPart leaf0_2_1;
	private final ModelPart leaf0_2_2;
	private final ModelPart leaf0_2_3;

	public MutantPillar3Model(ModelPart root) {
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
		this.root4_1 = this.base.getChild("root4_1");
		this.root4_2 = this.root4_1.getChild("root4_2");
		this.root5_1 = this.base.getChild("root5_1");
		this.root5_2 = this.root5_1.getChild("root5_2");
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
		this.sprout5_1 = this.base.getChild("sprout5_1");
		this.sprout5_2 = this.sprout5_1.getChild("sprout5_2");
		this.sprout5_3 = this.sprout5_2.getChild("sprout5_3");
		this.sprout6_1 = this.base.getChild("sprout6_1");
		this.sprout6_2 = this.sprout6_1.getChild("sprout6_2");
		this.sprout6_3 = this.sprout6_2.getChild("sprout6_3");
		this.sprout7_1 = this.base.getChild("sprout7_1");
		this.sprout7_2 = this.sprout7_1.getChild("sprout7_2");
		this.sprout7_3 = this.sprout7_2.getChild("sprout7_3");
		this.sprout8_1 = this.base.getChild("sprout8_1");
		this.sprout8_2 = this.sprout8_1.getChild("sprout8_2");
		this.sprout8_3 = this.sprout8_2.getChild("sprout8_3");
		this.stem_1 = this.base.getChild("stem_1");
		this.stem_2 = this.stem_1.getChild("stem_2");
		this.stem_3 = this.stem_2.getChild("stem_3");
		this.stem_4 = this.stem_3.getChild("stem_4");
		this.leaf2_0_1 = this.stem_4.getChild("leaf2_0_1");
		this.leaf2_0_2 = this.leaf2_0_1.getChild("leaf2_0_2");
		this.leaf2_0_3 = this.leaf2_0_2.getChild("leaf2_0_3");
		this.leaf2_1_1 = this.stem_4.getChild("leaf2_1_1");
		this.leaf2_1_2 = this.leaf2_1_1.getChild("leaf2_1_2");
		this.leaf2_1_3 = this.leaf2_1_2.getChild("leaf2_1_3");
		this.leaf2_2_1 = this.stem_4.getChild("leaf2_2_1");
		this.leaf2_2_2 = this.leaf2_2_1.getChild("leaf2_2_2");
		this.leaf2_2_3 = this.leaf2_2_2.getChild("leaf2_2_3");
		this.cup = this.stem_4.getChild("cup");
		this.petal0_1 = this.cup.getChild("petal0_1");
		this.petal0_2 = this.petal0_1.getChild("petal0_2");
		this.petal0_3 = this.petal0_2.getChild("petal0_3");
		this.petal1_1 = this.cup.getChild("petal1_1");
		this.petal1_2 = this.petal1_1.getChild("petal1_2");
		this.petal1_3 = this.petal1_2.getChild("petal1_3");
		this.petal2_1 = this.cup.getChild("petal2_1");
		this.petal2_2 = this.petal2_1.getChild("petal2_2");
		this.petal2_3 = this.petal2_2.getChild("petal2_3");
		this.petal3_1 = this.cup.getChild("petal3_1");
		this.petal3_2 = this.petal3_1.getChild("petal3_2");
		this.petal3_3 = this.petal3_2.getChild("petal3_3");
		this.petal4_1 = this.cup.getChild("petal4_1");
		this.petal4_2 = this.petal4_1.getChild("petal4_2");
		this.petal4_3 = this.petal4_2.getChild("petal4_3");
		this.petal5_1 = this.cup.getChild("petal5_1");
		this.petal5_2 = this.petal5_1.getChild("petal5_2");
		this.petal5_3 = this.petal5_2.getChild("petal5_3");
		this.stamen0_1 = this.cup.getChild("stamen0_1");
		this.stamen0_2 = this.stamen0_1.getChild("stamen0_2");
		this.anther0 = this.stamen0_2.getChild("anther0");
		this.stamen1_1 = this.cup.getChild("stamen1_1");
		this.stamen1_2 = this.stamen1_1.getChild("stamen1_2");
		this.anther1 = this.stamen1_2.getChild("anther1");
		this.stamen2_1 = this.cup.getChild("stamen2_1");
		this.stamen2_2 = this.stamen2_1.getChild("stamen2_2");
		this.anther2 = this.stamen2_2.getChild("anther2");
		this.stamen3_1 = this.cup.getChild("stamen3_1");
		this.stamen3_2 = this.stamen3_1.getChild("stamen3_2");
		this.anther3 = this.stamen3_2.getChild("anther3");
		this.stamen4_1 = this.cup.getChild("stamen4_1");
		this.stamen4_2 = this.stamen4_1.getChild("stamen4_2");
		this.anther4 = this.stamen4_2.getChild("anther4");
		this.leaf1_0_1 = this.stem_3.getChild("leaf1_0_1");
		this.leaf1_0_2 = this.leaf1_0_1.getChild("leaf1_0_2");
		this.leaf1_0_3 = this.leaf1_0_2.getChild("leaf1_0_3");
		this.leaf1_1_1 = this.stem_3.getChild("leaf1_1_1");
		this.leaf1_1_2 = this.leaf1_1_1.getChild("leaf1_1_2");
		this.leaf1_1_3 = this.leaf1_1_2.getChild("leaf1_1_3");
		this.leaf1_2_1 = this.stem_3.getChild("leaf1_2_1");
		this.leaf1_2_2 = this.leaf1_2_1.getChild("leaf1_2_2");
		this.leaf1_2_3 = this.leaf1_2_2.getChild("leaf1_2_3");
		this.leaf0_0_1 = this.stem_2.getChild("leaf0_0_1");
		this.leaf0_0_2 = this.leaf0_0_1.getChild("leaf0_0_2");
		this.leaf0_0_3 = this.leaf0_0_2.getChild("leaf0_0_3");
		this.leaf0_1_1 = this.stem_2.getChild("leaf0_1_1");
		this.leaf0_1_2 = this.leaf0_1_1.getChild("leaf0_1_2");
		this.leaf0_1_3 = this.leaf0_1_2.getChild("leaf0_1_3");
		this.leaf0_2_1 = this.stem_2.getChild("leaf0_2_1");
		this.leaf0_2_2 = this.leaf0_2_1.getChild("leaf0_2_2");
		this.leaf0_2_3 = this.leaf0_2_2.getChild("leaf0_2_3");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition base = partdefinition.addOrReplaceChild("base", CubeListBuilder.create()
				.texOffs(72, 23).addBox(-8F, -1F, -8F, 16F, 1F, 16F, new CubeDeformation(0F))
				.texOffs(136, 23).addBox(-8F, -2F, -8F, 16F, 1F, 16F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
		PartDefinition root0_1 = base.addOrReplaceChild("root0_1", CubeListBuilder.create()
				.texOffs(48, 109).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-3.3807F, -2F, 0.9059F, 0.312F, -1.309F, 0F));
		PartDefinition root0_2 = root0_1.addOrReplaceChild("root0_2", CubeListBuilder.create()
				.texOffs(162, 101).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.2573F, -0.7197F, 0F, 0F));
		PartDefinition root1_1 = base.addOrReplaceChild("root1_1", CubeListBuilder.create()
				.texOffs(32, 92).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-0.9059F, -2F, 3.3807F, 0.4354F, -0.2618F, 0F));
		PartDefinition root1_2 = root1_1.addOrReplaceChild("root1_2", CubeListBuilder.create()
				.texOffs(48, 92).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.7424F, -0.9441F, 0F, 0F));
		PartDefinition root2_1 = base.addOrReplaceChild("root2_1", CubeListBuilder.create()
				.texOffs(60, 109).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(2.4749F, -2F, 2.4749F, 0.312F, 0.7854F, 0F));
		PartDefinition root2_2 = root2_1.addOrReplaceChild("root2_2", CubeListBuilder.create()
				.texOffs(176, 101).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.2573F, -0.7197F, 0F, 0F));
		PartDefinition root3_1 = base.addOrReplaceChild("root3_1", CubeListBuilder.create()
				.texOffs(64, 92).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3.3807F, -2F, -0.9059F, -2.7062F, 1.309F, 3.1416F));
		PartDefinition root3_2 = root3_1.addOrReplaceChild("root3_2", CubeListBuilder.create()
				.texOffs(80, 92).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.7424F, -0.9441F, 0F, 0F));
		PartDefinition root4_1 = base.addOrReplaceChild("root4_1", CubeListBuilder.create()
				.texOffs(72, 109).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0.9059F, -2F, -3.3807F, -2.8296F, 0.2618F, 3.1416F));
		PartDefinition root4_2 = root4_1.addOrReplaceChild("root4_2", CubeListBuilder.create()
				.texOffs(190, 101).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.2573F, -0.7197F, 0F, 0F));
		PartDefinition root5_1 = base.addOrReplaceChild("root5_1", CubeListBuilder.create()
				.texOffs(96, 92).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-2.4749F, -2F, -2.4749F, -2.7062F, -0.7854F, 3.1416F));
		PartDefinition root5_2 = root5_1.addOrReplaceChild("root5_2", CubeListBuilder.create()
				.texOffs(112, 92).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.7424F, -0.9441F, 0F, 0F));
		PartDefinition sprout0_1 = base.addOrReplaceChild("sprout0_1", CubeListBuilder.create()
				.texOffs(84, 109).addBox(-1F, -0.5F, 0F, 2F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-4.9F, -1.5F, 0F, 1.2252F, -1.5708F, 0F));
		PartDefinition sprout0_2 = sprout0_1.addOrReplaceChild("sprout0_2", CubeListBuilder.create()
				.texOffs(48, 116).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.7827F, -0.3115F, 0F, 0F));
		PartDefinition sprout0_3 = sprout0_2.addOrReplaceChild("sprout0_3", CubeListBuilder.create()
				.texOffs(74, 122).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.9784F, -1.4541F, 0F, 0F));
		PartDefinition sprout1_1 = base.addOrReplaceChild("sprout1_1", CubeListBuilder.create()
				.texOffs(204, 101).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-4.0238F, -1.5F, 4.315F, 1.2252F, -0.7505F, 0F));
		PartDefinition sprout1_2 = sprout1_1.addOrReplaceChild("sprout1_2", CubeListBuilder.create()
				.texOffs(98, 109).addBox(-1F, -0.5F, 0F, 2F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.8455F, -0.3115F, 0F, 0F));
		PartDefinition sprout1_3 = sprout1_2.addOrReplaceChild("sprout1_3", CubeListBuilder.create()
				.texOffs(58, 116).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.8624F, -1.4541F, 0F, 0F));
		PartDefinition sprout2_1 = base.addOrReplaceChild("sprout2_1", CubeListBuilder.create()
				.texOffs(128, 92).addBox(-1F, -0.5F, 0F, 2F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0.4813F, -1.5F, 6.8832F, 1.2252F, 0.0698F, 0F));
		PartDefinition sprout2_2 = sprout2_1.addOrReplaceChild("sprout2_2", CubeListBuilder.create()
				.texOffs(222, 101).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.9084F, -0.3115F, 0F, 0F));
		PartDefinition sprout2_3 = sprout2_2.addOrReplaceChild("sprout2_3", CubeListBuilder.create()
				.texOffs(112, 109).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.7465F, -1.4541F, 0F, 0F));
		PartDefinition sprout3_1 = base.addOrReplaceChild("sprout3_1", CubeListBuilder.create()
				.texOffs(124, 109).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3.808F, -1.5F, 3.0837F, 1.2252F, 0.8901F, 0F));
		PartDefinition sprout3_2 = sprout3_1.addOrReplaceChild("sprout3_2", CubeListBuilder.create()
				.texOffs(68, 116).addBox(-1F, -0.5F, 0F, 2F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.7827F, -0.3115F, 0F, 0F));
		PartDefinition sprout3_3 = sprout3_2.addOrReplaceChild("sprout3_3", CubeListBuilder.create()
				.texOffs(82, 122).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.9784F, -1.4541F, 0F, 0F));
		PartDefinition sprout4_1 = base.addOrReplaceChild("sprout4_1", CubeListBuilder.create()
				.texOffs(236, 101).addBox(-1F, -0.5F, 0F, 2F, 1F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(5.8426F, -1.5F, -0.8211F, -1.9164F, 1.4312F, 3.1416F));
		PartDefinition sprout4_2 = sprout4_1.addOrReplaceChild("sprout4_2", CubeListBuilder.create()
				.texOffs(140, 109).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.8455F, -0.3115F, 0F, 0F));
		PartDefinition sprout4_3 = sprout4_2.addOrReplaceChild("sprout4_3", CubeListBuilder.create()
				.texOffs(80, 116).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.8624F, -1.4541F, 0F, 0F));
		PartDefinition sprout5_1 = base.addOrReplaceChild("sprout5_1", CubeListBuilder.create()
				.texOffs(146, 92).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3.9577F, -1.5F, -5.6521F, -1.9164F, 0.6109F, 3.1416F));
		PartDefinition sprout5_2 = sprout5_1.addOrReplaceChild("sprout5_2", CubeListBuilder.create()
				.texOffs(0, 109).addBox(-1F, -0.5F, 0F, 2F, 1F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.9084F, -0.3115F, 0F, 0F));
		PartDefinition sprout5_3 = sprout5_2.addOrReplaceChild("sprout5_3", CubeListBuilder.create()
				.texOffs(152, 109).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.7465F, -1.4541F, 0F, 0F));
		PartDefinition sprout6_1 = base.addOrReplaceChild("sprout6_1", CubeListBuilder.create()
				.texOffs(164, 109).addBox(-1F, -0.5F, 0F, 2F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.0188F, -1.5F, -4.7929F, -1.9164F, -0.2094F, 3.1416F));
		PartDefinition sprout6_2 = sprout6_1.addOrReplaceChild("sprout6_2", CubeListBuilder.create()
				.texOffs(90, 116).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.7827F, -0.3115F, 0F, 0F));
		PartDefinition sprout6_3 = sprout6_2.addOrReplaceChild("sprout6_3", CubeListBuilder.create()
				.texOffs(90, 122).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.9784F, -1.4541F, 0F, 0F));
		PartDefinition sprout7_1 = base.addOrReplaceChild("sprout7_1", CubeListBuilder.create()
				.texOffs(16, 109).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-5.0573F, -1.5F, -3.0387F, -1.9164F, -1.0297F, 3.1416F));
		PartDefinition sprout7_2 = sprout7_1.addOrReplaceChild("sprout7_2", CubeListBuilder.create()
				.texOffs(178, 109).addBox(-1F, -0.5F, 0F, 2F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.8455F, -0.3115F, 0F, 0F));
		PartDefinition sprout7_3 = sprout7_2.addOrReplaceChild("sprout7_3", CubeListBuilder.create()
				.texOffs(100, 116).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.8624F, -1.4541F, 0F, 0F));
		PartDefinition sprout8_1 = base.addOrReplaceChild("sprout8_1", CubeListBuilder.create()
				.texOffs(166, 92).addBox(-1F, -0.5F, 0F, 2F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-6.6327F, -1.5F, 1.9019F, 1.2252F, -1.2915F, 0F));
		PartDefinition sprout8_2 = sprout8_1.addOrReplaceChild("sprout8_2", CubeListBuilder.create()
				.texOffs(34, 109).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.9084F, -0.3115F, 0F, 0F));
		PartDefinition sprout8_3 = sprout8_2.addOrReplaceChild("sprout8_3", CubeListBuilder.create()
				.texOffs(192, 109).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.7465F, -1.4541F, 0F, 0F));
		PartDefinition stem_1 = base.addOrReplaceChild("stem_1", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-3.5F, -3.5F, 0F, 7F, 7F, 16F, new CubeDeformation(0F))
				.texOffs(172, 0).addBox(-4.5F, -1F, 0F, 2F, 2F, 16F, new CubeDeformation(0F))
				.texOffs(200, 23).addBox(2.997F, -0.6455F, 1F, 1F, 1F, 15F, new CubeDeformation(0F))
				.texOffs(138, 122).addBox(-1F, 3.5F, 1F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(146, 122).addBox(-1F, 3.5F, 4F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(154, 122).addBox(-1F, 3.5F, 7F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(162, 122).addBox(-1F, 3.5F, 10F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(170, 122).addBox(-1F, 3.5F, 13F, 2F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -1.5F, 0F, 1.5084F, 0F, 0F));
		PartDefinition stem_2 = stem_1.addOrReplaceChild("stem_2", CubeListBuilder.create()
				.texOffs(46, 0).addBox(-3F, -3F, 0F, 6F, 6F, 16F, new CubeDeformation(0F))
				.texOffs(208, 0).addBox(-0.0301F, -3.8389F, 0F, 2F, 2F, 16F, new CubeDeformation(0F))
				.texOffs(0, 41).addBox(-1.351F, 2.3768F, 1F, 1F, 1F, 15F, new CubeDeformation(0F))
				.texOffs(178, 122).addBox(-1F, 3F, 1F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(186, 122).addBox(-1F, 3F, 4F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(194, 122).addBox(-1F, 3F, 7F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(202, 122).addBox(-1F, 3F, 10F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(210, 122).addBox(-1F, 3F, 13F, 2F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 16.0312F, -0.1655F, -0.0568F, 1.9972F));
		PartDefinition stem_3 = stem_2.addOrReplaceChild("stem_3", CubeListBuilder.create()
				.texOffs(90, 0).addBox(-2.5F, -2.5F, 0F, 5F, 5F, 16F, new CubeDeformation(0F))
				.texOffs(0, 23).addBox(0.9774F, 0.5296F, 0F, 2F, 2F, 16F, new CubeDeformation(0F))
				.texOffs(32, 41).addBox(-2.5393F, -1.9461F, 1F, 1F, 1F, 15F, new CubeDeformation(0F))
				.texOffs(218, 122).addBox(-1F, 2.5F, 1F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(226, 122).addBox(-1F, 2.5F, 4F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(234, 122).addBox(-1F, 2.5F, 7F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(242, 122).addBox(-1F, 2.5F, 10F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(0, 127).addBox(-1F, 2.5F, 13F, 2F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 16.1575F, -0.0327F, -0.1354F, 1.3203F));
		PartDefinition stem_4 = stem_3.addOrReplaceChild("stem_4", CubeListBuilder.create()
				.texOffs(132, 0).addBox(-2F, -2F, 0F, 4F, 4F, 16F, new CubeDeformation(0F))
				.texOffs(36, 23).addBox(-2.6694F, 0.1014F, 0F, 2F, 2F, 16F, new CubeDeformation(0F))
				.texOffs(64, 41).addBox(1.1222F, -1.6698F, 1F, 1F, 1F, 15F, new CubeDeformation(0F))
				.texOffs(8, 127).addBox(-1F, 2F, 1F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(16, 127).addBox(-1F, 2F, 4F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(24, 127).addBox(-1F, 2F, 7F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(32, 127).addBox(-1F, 2F, 10F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(40, 127).addBox(-1F, 2F, 13F, 2F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 16.0363F, -0.1569F, -0.0664F, 1.7309F));
		PartDefinition leaf2_0_1 = stem_4.addOrReplaceChild("leaf2_0_1", CubeListBuilder.create()
				.texOffs(72, 57).addBox(-3F, -0.5F, 0F, 6F, 1F, 11F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-0.3332F, 3.2473F, 0.478F, -0.2684F, -0.0017F, 0.0117F));
		PartDefinition leaf2_0_2 = leaf2_0_1.addOrReplaceChild("leaf2_0_2", CubeListBuilder.create()
				.texOffs(114, 70).addBox(-2F, -0.5F, 0F, 4F, 1F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.5721F, -0.3415F, 0F, 0F));
		PartDefinition leaf2_0_3 = leaf2_0_2.addOrReplaceChild("leaf2_0_3", CubeListBuilder.create()
				.texOffs(180, 82).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 9.3099F, -1.3552F, 0F, 0F));
		PartDefinition leaf2_1_1 = stem_4.addOrReplaceChild("leaf2_1_1", CubeListBuilder.create()
				.texOffs(106, 57).addBox(-3F, -0.5F, 0F, 6F, 1F, 11F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0.7273F, 1.4788F, 0.2177F, -0.4865F, 0.1273F, -2.0871F));
		PartDefinition leaf2_1_2 = leaf2_1_1.addOrReplaceChild("leaf2_1_2", CubeListBuilder.create()
				.texOffs(140, 70).addBox(-2F, -0.5F, 0F, 4F, 1F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.5721F, -0.3415F, 0F, 0F));
		PartDefinition leaf2_1_3 = leaf2_1_2.addOrReplaceChild("leaf2_1_3", CubeListBuilder.create()
				.texOffs(202, 82).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 9.3099F, -1.3552F, 0F, 0F));
		PartDefinition leaf2_2_1 = stem_4.addOrReplaceChild("leaf2_2_1", CubeListBuilder.create()
				.texOffs(140, 57).addBox(-3F, -0.5F, 0F, 6F, 1F, 11F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.351F, 1.4544F, 0.2141F, -0.4895F, -0.1256F, 2.111F));
		PartDefinition leaf2_2_2 = leaf2_2_1.addOrReplaceChild("leaf2_2_2", CubeListBuilder.create()
				.texOffs(166, 70).addBox(-2F, -0.5F, 0F, 4F, 1F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.5721F, -0.3415F, 0F, 0F));
		PartDefinition leaf2_2_3 = leaf2_2_2.addOrReplaceChild("leaf2_2_3", CubeListBuilder.create()
				.texOffs(224, 82).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 9.3099F, -1.3552F, 0F, 0F));
		PartDefinition cup = stem_4.addOrReplaceChild("cup", CubeListBuilder.create()
				.texOffs(204, 109).addBox(-2.5F, -0.55F, -2.5F, 5F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(0, 92).addBox(-4F, -1.55F, -4F, 8F, 1F, 8F, new CubeDeformation(0F))
				.texOffs(192, 70).addBox(-4.5F, -2.55F, -4.5F, 9F, 1F, 9F, new CubeDeformation(0F))
				.texOffs(0, 82).addBox(-4.5F, -3.55F, -4.5F, 9F, 1F, 9F, new CubeDeformation(0F))
				.texOffs(184, 92).addBox(-3.5F, -4.55F, -3.5F, 7F, 1F, 7F, new CubeDeformation(0F))
				.texOffs(224, 109).addBox(-2.5F, -5.5F, -2.5F, 5F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(48, 127).addBox(1.5F, -6.5F, -3.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(52, 127).addBox(1.5F, -6.5F, 2.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(56, 127).addBox(2.5F, -6.5F, -2.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(60, 127).addBox(-3.5F, -6.5F, -2.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(64, 127).addBox(0F, -6.5F, -3.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(68, 127).addBox(0F, -6.5F, 2.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(72, 127).addBox(2.5F, -6.5F, -1F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(76, 127).addBox(-3.5F, -6.5F, -1F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(80, 127).addBox(-1.5F, -6.5F, -3.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(84, 127).addBox(-1.5F, -6.5F, 2.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(88, 127).addBox(2.5F, -6.5F, 0.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(92, 127).addBox(-3.5F, -6.5F, 0.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(96, 127).addBox(-3F, -6.5F, -3.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(100, 127).addBox(-3F, -6.5F, 2.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(104, 127).addBox(2.5F, -6.5F, 2F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(108, 127).addBox(-3.5F, -6.5F, 2F, 1F, 2F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 16.1724F, -1.5221F, -0.1379F, 1.2302F));
		PartDefinition petal0_1 = cup.addOrReplaceChild("petal0_1", CubeListBuilder.create()
				.texOffs(212, 92).addBox(-3F, -0.5F, 0F, 6F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-3.1021F, -4.05F, 0.547F, 0.8134F, -1.3963F, 0F));
		PartDefinition petal0_2 = petal0_1.addOrReplaceChild("petal0_2", CubeListBuilder.create()
				.texOffs(110, 116).addBox(-2F, -0.5F, 0F, 4F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.8121F, -0.9677F, 0F, 0F));
		PartDefinition petal0_3 = petal0_2.addOrReplaceChild("petal0_3", CubeListBuilder.create()
				.texOffs(126, 116).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.0987F, -0.7322F, 0F, 0F));
		PartDefinition petal1_1 = cup.addOrReplaceChild("petal1_1", CubeListBuilder.create()
				.texOffs(0, 101).addBox(-3F, -0.5F, 0F, 6F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.0774F, -4.05F, 2.96F, 0.8134F, -0.3491F, 0F));
		PartDefinition petal1_2 = petal1_1.addOrReplaceChild("petal1_2", CubeListBuilder.create()
				.texOffs(140, 116).addBox(-2F, -0.5F, 0F, 4F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.8121F, -0.9677F, 0F, 0F));
		PartDefinition petal1_3 = petal1_2.addOrReplaceChild("petal1_3", CubeListBuilder.create()
				.texOffs(156, 116).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.0987F, -0.7322F, 0F, 0F));
		PartDefinition petal2_1 = cup.addOrReplaceChild("petal2_1", CubeListBuilder.create()
				.texOffs(26, 101).addBox(-3F, -0.5F, 0F, 6F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(2.0248F, -4.05F, 2.413F, 0.8134F, 0.6981F, 0F));
		PartDefinition petal2_2 = petal2_1.addOrReplaceChild("petal2_2", CubeListBuilder.create()
				.texOffs(170, 116).addBox(-2F, -0.5F, 0F, 4F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.8121F, -0.9677F, 0F, 0F));
		PartDefinition petal2_3 = petal2_2.addOrReplaceChild("petal2_3", CubeListBuilder.create()
				.texOffs(186, 116).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.0987F, -0.7322F, 0F, 0F));
		PartDefinition petal3_1 = cup.addOrReplaceChild("petal3_1", CubeListBuilder.create()
				.texOffs(52, 101).addBox(-3F, -0.5F, 0F, 6F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3.1021F, -4.05F, -0.547F, -2.3282F, 1.3963F, 3.1416F));
		PartDefinition petal3_2 = petal3_1.addOrReplaceChild("petal3_2", CubeListBuilder.create()
				.texOffs(200, 116).addBox(-2F, -0.5F, 0F, 4F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.8121F, -0.9677F, 0F, 0F));
		PartDefinition petal3_3 = petal3_2.addOrReplaceChild("petal3_3", CubeListBuilder.create()
				.texOffs(216, 116).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.0987F, -0.7322F, 0F, 0F));
		PartDefinition petal4_1 = cup.addOrReplaceChild("petal4_1", CubeListBuilder.create()
				.texOffs(78, 101).addBox(-3F, -0.5F, 0F, 6F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.0774F, -4.05F, -2.96F, -2.3282F, 0.3491F, 3.1416F));
		PartDefinition petal4_2 = petal4_1.addOrReplaceChild("petal4_2", CubeListBuilder.create()
				.texOffs(230, 116).addBox(-2F, -0.5F, 0F, 4F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.8121F, -0.9677F, 0F, 0F));
		PartDefinition petal4_3 = petal4_2.addOrReplaceChild("petal4_3", CubeListBuilder.create()
				.texOffs(0, 122).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.0987F, -0.7322F, 0F, 0F));
		PartDefinition petal5_1 = cup.addOrReplaceChild("petal5_1", CubeListBuilder.create()
				.texOffs(104, 101).addBox(-3F, -0.5F, 0F, 6F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-2.0248F, -4.05F, -2.413F, -2.3282F, -0.6981F, 3.1416F));
		PartDefinition petal5_2 = petal5_1.addOrReplaceChild("petal5_2", CubeListBuilder.create()
				.texOffs(14, 122).addBox(-2F, -0.5F, 0F, 4F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.8121F, -0.9677F, 0F, 0F));
		PartDefinition petal5_3 = petal5_2.addOrReplaceChild("petal5_3", CubeListBuilder.create()
				.texOffs(30, 122).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.0987F, -0.7322F, 0F, 0F));
		PartDefinition stamen0_1 = cup.addOrReplaceChild("stamen0_1", CubeListBuilder.create()
				.texOffs(244, 109).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-0.866F, -4.5F, 0.5F, 1.3191F, -1.0472F, 0F));
		PartDefinition stamen0_2 = stamen0_1.addOrReplaceChild("stamen0_2", CubeListBuilder.create()
				.texOffs(44, 122).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.0182F, -0.143F, 0F, 0F));
		PartDefinition anther0 = stamen0_2.addOrReplaceChild("anther0", CubeListBuilder.create()
				.texOffs(98, 122).addBox(-1F, -2F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.51F, -1.3654F, 0.3396F, -1.0119F));
		PartDefinition stamen1_1 = cup.addOrReplaceChild("stamen1_1", CubeListBuilder.create()
				.texOffs(130, 101).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0.2079F, -4.5F, 0.9781F, 1.3802F, 0.2094F, 0F));
		PartDefinition stamen1_2 = stamen1_1.addOrReplaceChild("stamen1_2", CubeListBuilder.create()
				.texOffs(0, 116).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.5995F, -0.1123F, 0F, 0F));
		PartDefinition anther1 = stamen1_2.addOrReplaceChild("anther1", CubeListBuilder.create()
				.texOffs(106, 122).addBox(-1F, -2F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.526F, -1.2741F, -0.0621F, 0.2002F));
		PartDefinition stamen2_1 = cup.addOrReplaceChild("stamen2_1", CubeListBuilder.create()
				.texOffs(12, 116).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0.9945F, -4.5F, 0.1045F, 1.3191F, 1.4661F, 0F));
		PartDefinition stamen2_2 = stamen2_1.addOrReplaceChild("stamen2_2", CubeListBuilder.create()
				.texOffs(54, 122).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.0182F, -0.143F, 0F, 0F));
		PartDefinition anther2 = stamen2_2.addOrReplaceChild("anther2", CubeListBuilder.create()
				.texOffs(114, 122).addBox(-1F, -2F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.51F, -1.5273F, -0.3925F, 1.4574F));
		PartDefinition stamen3_1 = cup.addOrReplaceChild("stamen3_1", CubeListBuilder.create()
				.texOffs(146, 101).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0.4067F, -4.5F, -0.9135F, -1.7614F, 0.4189F, 3.1416F));
		PartDefinition stamen3_2 = stamen3_1.addOrReplaceChild("stamen3_2", CubeListBuilder.create()
				.texOffs(24, 116).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.5995F, -0.1123F, 0F, 0F));
		PartDefinition anther3 = stamen3_2.addOrReplaceChild("anther3", CubeListBuilder.create()
				.texOffs(122, 122).addBox(-1F, -2F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.526F, -1.8489F, -0.1216F, 2.7398F));
		PartDefinition stamen4_1 = cup.addOrReplaceChild("stamen4_1", CubeListBuilder.create()
				.texOffs(36, 116).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-0.7431F, -4.5F, -0.6691F, -1.8225F, -0.8378F, 3.1416F));
		PartDefinition stamen4_2 = stamen4_1.addOrReplaceChild("stamen4_2", CubeListBuilder.create()
				.texOffs(64, 122).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.0182F, -0.143F, 0F, 0F));
		PartDefinition anther4 = stamen4_2.addOrReplaceChild("anther4", CubeListBuilder.create()
				.texOffs(130, 122).addBox(-1F, -2F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.51F, -1.8427F, 0.2899F, -2.3438F));
		PartDefinition leaf1_0_1 = stem_3.addOrReplaceChild("leaf1_0_1", CubeListBuilder.create()
				.texOffs(210, 41).addBox(-3F, -0.5F, 0F, 6F, 1F, 12F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-2.2169F, -0.963F, 3.1424F, -0.4807F, -0.0119F, 2.9645F));
		PartDefinition leaf1_0_2 = leaf1_0_1.addOrReplaceChild("leaf1_0_2", CubeListBuilder.create()
				.texOffs(30, 70).addBox(-2F, -0.5F, 0F, 4F, 1F, 10F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 11.579F, -0.3415F, 0F, 0F));
		PartDefinition leaf1_0_3 = leaf1_0_2.addOrReplaceChild("leaf1_0_3", CubeListBuilder.create()
				.texOffs(36, 82).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.1965F, -1.3552F, 0F, 0F));
		PartDefinition leaf1_1_1 = stem_3.addOrReplaceChild("leaf1_1_1", CubeListBuilder.create()
				.texOffs(0, 57).addBox(-3F, -0.5F, 0F, 6F, 1F, 12F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-2.9221F, 0.9877F, 3.2738F, -0.3711F, -0.0514F, 0.8686F));
		PartDefinition leaf1_1_2 = leaf1_1_1.addOrReplaceChild("leaf1_1_2", CubeListBuilder.create()
				.texOffs(58, 70).addBox(-2F, -0.5F, 0F, 4F, 1F, 10F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 11.579F, -0.3415F, 0F, 0F));
		PartDefinition leaf1_1_3 = leaf1_1_2.addOrReplaceChild("leaf1_1_3", CubeListBuilder.create()
				.texOffs(60, 82).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.1965F, -1.3552F, 0F, 0F));
		PartDefinition leaf1_2_1 = stem_3.addOrReplaceChild("leaf1_2_1", CubeListBuilder.create()
				.texOffs(36, 57).addBox(-3F, -0.5F, 0F, 6F, 1F, 12F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-0.8763F, 0.6217F, 3.2491F, -0.3917F, 0.0633F, -1.2239F));
		PartDefinition leaf1_2_2 = leaf1_2_1.addOrReplaceChild("leaf1_2_2", CubeListBuilder.create()
				.texOffs(86, 70).addBox(-2F, -0.5F, 0F, 4F, 1F, 10F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 11.579F, -0.3415F, 0F, 0F));
		PartDefinition leaf1_2_3 = leaf1_2_2.addOrReplaceChild("leaf1_2_3", CubeListBuilder.create()
				.texOffs(84, 82).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.1965F, -1.3552F, 0F, 0F));
		PartDefinition leaf0_0_1 = stem_2.addOrReplaceChild("leaf0_0_1", CubeListBuilder.create()
				.texOffs(96, 41).addBox(-3F, -0.5F, 0F, 6F, 1F, 13F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-0.0714F, 0.3666F, 6.5146F, -0.3143F, 0.0976F, -0.7698F));
		PartDefinition leaf0_0_2 = leaf0_0_1.addOrReplaceChild("leaf0_0_2", CubeListBuilder.create()
				.texOffs(174, 57).addBox(-2F, -0.5F, 0F, 4F, 1F, 11F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 12.5858F, -0.3415F, 0F, 0F));
		PartDefinition leaf0_0_3 = leaf0_0_2.addOrReplaceChild("leaf0_0_3", CubeListBuilder.create()
				.texOffs(108, 82).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 11.0832F, -1.3552F, 0F, 0F));
		PartDefinition leaf0_1_1 = stem_2.addOrReplaceChild("leaf0_1_1", CubeListBuilder.create()
				.texOffs(134, 41).addBox(-3F, -0.5F, 0F, 6F, 1F, 13F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-0.5878F, -1.627F, 6.2341F, -0.5492F, 0.0375F, -2.8716F));
		PartDefinition leaf0_1_2 = leaf0_1_1.addOrReplaceChild("leaf0_1_2", CubeListBuilder.create()
				.texOffs(204, 57).addBox(-2F, -0.5F, 0F, 4F, 1F, 11F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 12.5858F, -0.3415F, 0F, 0F));
		PartDefinition leaf0_1_3 = leaf0_1_2.addOrReplaceChild("leaf0_1_3", CubeListBuilder.create()
				.texOffs(132, 82).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 11.0832F, -1.3552F, 0F, 0F));
		PartDefinition leaf0_2_1 = stem_2.addOrReplaceChild("leaf0_2_1", CubeListBuilder.create()
				.texOffs(172, 41).addBox(-3F, -0.5F, 0F, 6F, 1F, 13F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-2.0731F, -0.1873F, 6.4367F, -0.3796F, -0.1353F, 1.3173F));
		PartDefinition leaf0_2_2 = leaf0_2_1.addOrReplaceChild("leaf0_2_2", CubeListBuilder.create()
				.texOffs(0, 70).addBox(-2F, -0.5F, 0F, 4F, 1F, 11F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 12.5858F, -0.3415F, 0F, 0F));
		PartDefinition leaf0_2_3 = leaf0_2_2.addOrReplaceChild("leaf0_2_3", CubeListBuilder.create()
				.texOffs(156, 82).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 11.0832F, -1.3552F, 0F, 0F));

		return LayerDefinition.create(meshdefinition, 256, 256);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(T e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		if (e.deathState().isStarted()) { this.animate(e.deathState(), MutantPillar3Animations.DEATH, ageInTicks); return; }
		// 공격 동작은 온몸 자세를 다 갖고 있으므로 단독 재생(겹치면 판정 위치가 어긋남).
		if (playing(e.spawnState(), MutantPillar3Animations.SPAWN, ageInTicks)) this.animate(e.spawnState(), MutantPillar3Animations.SPAWN, ageInTicks);
		else if (playing(e.pullState(), MutantPillar3Animations.PULL, ageInTicks)) this.animate(e.pullState(), MutantPillar3Animations.PULL, ageInTicks);
		else if (e.aggroState().isStarted()) this.animate(e.aggroState(), MutantPillar3Animations.AGGRO, ageInTicks);
		else this.animate(e.idleState(), MutantPillar3Animations.IDLE, ageInTicks);
		this.animate(e.hurtState(), MutantPillar3Animations.HURT, ageInTicks);
	}

	/** 상태가 시작됐고 아직 동작 길이가 안 지났는가. */
	private static boolean playing(AnimationState s, AnimationDefinition d, float ageInTicks) {
		if (!s.isStarted()) return false;
		s.updateTime(ageInTicks, 1.0F);
		return s.getAccumulatedTime() < (long) (d.lengthInSeconds() * 1000.0F);
	}
}
