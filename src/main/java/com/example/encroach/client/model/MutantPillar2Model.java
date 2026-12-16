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
import com.example.encroach.client.animation.MutantPillar2Animations;

/**
 * mutant_pillar_2 — 자동 생성 모델 (Blockbench 좌표 → NeoForge 1.21.1).
 * 같은 폴더의 mutant_pillar_2.bbmodel 과 내용이 같다. 텍스처: textures/mutant_pillar_2.png (128x128).
 * 뼈 이름·회전 중심은 README.md 의 표를 따른다. 애니메이션은 setupAnim 에서 이 뼈들을 움직여 구현한다.
 */
public class MutantPillar2Model<T extends Entity & MutantPillar2Model.Animated> extends HierarchicalModel<T> {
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
			new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "mutant_pillar_2"), "main");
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
	private final ModelPart stem_1;
	private final ModelPart stem_2;
	private final ModelPart stem_3;
	private final ModelPart leaf1_0_1;
	private final ModelPart leaf1_0_2;
	private final ModelPart leaf1_0_3;
	private final ModelPart leaf1_1_1;
	private final ModelPart leaf1_1_2;
	private final ModelPart leaf1_1_3;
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
	private final ModelPart stamen0_1;
	private final ModelPart stamen0_2;
	private final ModelPart anther0;
	private final ModelPart stamen1_1;
	private final ModelPart stamen1_2;
	private final ModelPart anther1;
	private final ModelPart stamen2_1;
	private final ModelPart stamen2_2;
	private final ModelPart anther2;
	private final ModelPart leaf0_0_1;
	private final ModelPart leaf0_0_2;
	private final ModelPart leaf0_0_3;
	private final ModelPart leaf0_1_1;
	private final ModelPart leaf0_1_2;
	private final ModelPart leaf0_1_3;

	public MutantPillar2Model(ModelPart root) {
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
		this.stem_1 = this.base.getChild("stem_1");
		this.stem_2 = this.stem_1.getChild("stem_2");
		this.stem_3 = this.stem_2.getChild("stem_3");
		this.leaf1_0_1 = this.stem_3.getChild("leaf1_0_1");
		this.leaf1_0_2 = this.leaf1_0_1.getChild("leaf1_0_2");
		this.leaf1_0_3 = this.leaf1_0_2.getChild("leaf1_0_3");
		this.leaf1_1_1 = this.stem_3.getChild("leaf1_1_1");
		this.leaf1_1_2 = this.leaf1_1_1.getChild("leaf1_1_2");
		this.leaf1_1_3 = this.leaf1_1_2.getChild("leaf1_1_3");
		this.cup = this.stem_3.getChild("cup");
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
		this.stamen0_1 = this.cup.getChild("stamen0_1");
		this.stamen0_2 = this.stamen0_1.getChild("stamen0_2");
		this.anther0 = this.stamen0_2.getChild("anther0");
		this.stamen1_1 = this.cup.getChild("stamen1_1");
		this.stamen1_2 = this.stamen1_1.getChild("stamen1_2");
		this.anther1 = this.stamen1_2.getChild("anther1");
		this.stamen2_1 = this.cup.getChild("stamen2_1");
		this.stamen2_2 = this.stamen2_1.getChild("stamen2_2");
		this.anther2 = this.stamen2_2.getChild("anther2");
		this.leaf0_0_1 = this.stem_2.getChild("leaf0_0_1");
		this.leaf0_0_2 = this.leaf0_0_1.getChild("leaf0_0_2");
		this.leaf0_0_3 = this.leaf0_0_2.getChild("leaf0_0_3");
		this.leaf0_1_1 = this.stem_2.getChild("leaf0_1_1");
		this.leaf0_1_2 = this.leaf0_1_1.getChild("leaf0_1_2");
		this.leaf0_1_3 = this.leaf0_1_2.getChild("leaf0_1_3");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition base = partdefinition.addOrReplaceChild("base", CubeListBuilder.create()
				.texOffs(0, 33).addBox(-6F, -1F, -6F, 12F, 1F, 12F, new CubeDeformation(0F))
				.texOffs(48, 33).addBox(-6F, -2F, -6F, 12F, 1F, 12F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
		PartDefinition root0_1 = base.addOrReplaceChild("root0_1", CubeListBuilder.create()
				.texOffs(0, 84).addBox(-1F, -1F, 0F, 2F, 2F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-2.4148F, -2F, 0.647F, 0.4101F, -1.309F, 0F));
		PartDefinition root0_2 = root0_1.addOrReplaceChild("root0_2", CubeListBuilder.create()
				.texOffs(10, 84).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 2.508F, -0.9459F, 0F, 0F));
		PartDefinition root1_1 = base.addOrReplaceChild("root1_1", CubeListBuilder.create()
				.texOffs(0, 78).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-0.1308F, -2F, 2.4966F, 0.5191F, -0.0524F, 0F));
		PartDefinition root1_2 = root1_1.addOrReplaceChild("root1_2", CubeListBuilder.create()
				.texOffs(12, 78).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.0311F, -1.1465F, 0F, 0F));
		PartDefinition root2_1 = base.addOrReplaceChild("root2_1", CubeListBuilder.create()
				.texOffs(20, 84).addBox(-1F, -1F, 0F, 2F, 2F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(2.334F, -2F, 0.8959F, 0.4101F, 1.2043F, 0F));
		PartDefinition root2_2 = root2_1.addOrReplaceChild("root2_2", CubeListBuilder.create()
				.texOffs(30, 84).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 2.508F, -0.9459F, 0F, 0F));
		PartDefinition root3_1 = base.addOrReplaceChild("root3_1", CubeListBuilder.create()
				.texOffs(24, 78).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.5733F, -2F, -1.9429F, -2.6224F, 0.6807F, 3.1416F));
		PartDefinition root3_2 = root3_1.addOrReplaceChild("root3_2", CubeListBuilder.create()
				.texOffs(36, 78).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.0311F, -1.1465F, 0F, 0F));
		PartDefinition root4_1 = base.addOrReplaceChild("root4_1", CubeListBuilder.create()
				.texOffs(40, 84).addBox(-1F, -1F, 0F, 2F, 2F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.3616F, -2F, -2.0967F, -2.7315F, -0.576F, 3.1416F));
		PartDefinition root4_2 = root4_1.addOrReplaceChild("root4_2", CubeListBuilder.create()
				.texOffs(50, 84).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 2.508F, -0.9459F, 0F, 0F));
		PartDefinition sprout0_1 = base.addOrReplaceChild("sprout0_1", CubeListBuilder.create()
				.texOffs(60, 84).addBox(-1F, -0.5F, 0F, 2F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-3.5F, -1.5F, 0F, 1.2252F, -1.5708F, 0F));
		PartDefinition sprout0_2 = sprout0_1.addOrReplaceChild("sprout0_2", CubeListBuilder.create()
				.texOffs(72, 84).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.2513F, -0.3115F, 0F, 0F));
		PartDefinition sprout0_3 = sprout0_2.addOrReplaceChild("sprout0_3", CubeListBuilder.create()
				.texOffs(38, 94).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.5363F, -1.4541F, 0F, 0F));
		PartDefinition sprout1_1 = base.addOrReplaceChild("sprout1_1", CubeListBuilder.create()
				.texOffs(48, 78).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-2.356F, -1.5F, 3.8339F, 1.2252F, -0.551F, 0F));
		PartDefinition sprout1_2 = sprout1_1.addOrReplaceChild("sprout1_2", CubeListBuilder.create()
				.texOffs(82, 84).addBox(-1F, -0.5F, 0F, 2F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.3141F, -0.3115F, 0F, 0F));
		PartDefinition sprout1_3 = sprout1_2.addOrReplaceChild("sprout1_3", CubeListBuilder.create()
				.texOffs(46, 94).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.4204F, -1.4541F, 0F, 0F));
		PartDefinition sprout2_1 = base.addOrReplaceChild("sprout2_1", CubeListBuilder.create()
				.texOffs(94, 69).addBox(-1F, -0.5F, 0F, 2F, 1F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(2.4847F, -1.5F, 4.9067F, 1.2252F, 0.4687F, 0F));
		PartDefinition sprout2_2 = sprout2_1.addOrReplaceChild("sprout2_2", CubeListBuilder.create()
				.texOffs(64, 78).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.377F, -0.3115F, 0F, 0F));
		PartDefinition sprout2_3 = sprout2_2.addOrReplaceChild("sprout2_3", CubeListBuilder.create()
				.texOffs(94, 84).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.3045F, -1.4541F, 0F, 0F));
		PartDefinition sprout3_1 = base.addOrReplaceChild("sprout3_1", CubeListBuilder.create()
				.texOffs(104, 84).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3.4882F, -1.5F, 0.2877F, 1.2252F, 1.4885F, 0F));
		PartDefinition sprout3_2 = sprout3_1.addOrReplaceChild("sprout3_2", CubeListBuilder.create()
				.texOffs(0, 89).addBox(-1F, -0.5F, 0F, 2F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.2513F, -0.3115F, 0F, 0F));
		PartDefinition sprout3_3 = sprout3_2.addOrReplaceChild("sprout3_3", CubeListBuilder.create()
				.texOffs(54, 94).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.5363F, -1.4541F, 0F, 0F));
		PartDefinition sprout4_1 = base.addOrReplaceChild("sprout4_1", CubeListBuilder.create()
				.texOffs(76, 78).addBox(-1F, -0.5F, 0F, 2F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(2.6632F, -1.5F, -3.6273F, -1.9164F, 0.6333F, 3.1416F));
		PartDefinition sprout4_2 = sprout4_1.addOrReplaceChild("sprout4_2", CubeListBuilder.create()
				.texOffs(12, 89).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.3141F, -0.3115F, 0F, 0F));
		PartDefinition sprout4_3 = sprout4_2.addOrReplaceChild("sprout4_3", CubeListBuilder.create()
				.texOffs(62, 94).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.4204F, -1.4541F, 0F, 0F));
		PartDefinition sprout5_1 = base.addOrReplaceChild("sprout5_1", CubeListBuilder.create()
				.texOffs(110, 69).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-2.073F, -1.5F, -5.0944F, -1.9164F, -0.3865F, 3.1416F));
		PartDefinition sprout5_2 = sprout5_1.addOrReplaceChild("sprout5_2", CubeListBuilder.create()
				.texOffs(90, 78).addBox(-1F, -0.5F, 0F, 2F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.377F, -0.3115F, 0F, 0F));
		PartDefinition sprout5_3 = sprout5_2.addOrReplaceChild("sprout5_3", CubeListBuilder.create()
				.texOffs(22, 89).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.3045F, -1.4541F, 0F, 0F));
		PartDefinition sprout6_1 = base.addOrReplaceChild("sprout6_1", CubeListBuilder.create()
				.texOffs(32, 89).addBox(-1F, -0.5F, 0F, 2F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-3.4527F, -1.5F, -0.5734F, -1.9164F, -1.4062F, 3.1416F));
		PartDefinition sprout6_2 = sprout6_1.addOrReplaceChild("sprout6_2", CubeListBuilder.create()
				.texOffs(44, 89).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.2513F, -0.3115F, 0F, 0F));
		PartDefinition sprout6_3 = sprout6_2.addOrReplaceChild("sprout6_3", CubeListBuilder.create()
				.texOffs(70, 94).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.5363F, -1.4541F, 0F, 0F));
		PartDefinition stem_1 = base.addOrReplaceChild("stem_1", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-2.5F, -2.5F, 0F, 5F, 5F, 13F, new CubeDeformation(0F))
				.texOffs(0, 18).addBox(-3.5F, -1F, 0F, 2F, 2F, 13F, new CubeDeformation(0F))
				.texOffs(96, 33).addBox(1.9978F, -0.604F, 1F, 1F, 1F, 12F, new CubeDeformation(0F))
				.texOffs(16, 99).addBox(-1F, 2.5F, 1F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(24, 99).addBox(-1F, 2.5F, 4F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(32, 99).addBox(-1F, 2.5F, 7F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(40, 99).addBox(-1F, 2.5F, 10F, 2F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -1.5F, 0F, 1.5109F, 0F, 0F));
		PartDefinition stem_2 = stem_1.addOrReplaceChild("stem_2", CubeListBuilder.create()
				.texOffs(36, 0).addBox(-2F, -2F, 0F, 4F, 4F, 13F, new CubeDeformation(0F))
				.texOffs(30, 18).addBox(-0.3534F, -2.8926F, 0F, 2F, 2F, 13F, new CubeDeformation(0F))
				.texOffs(0, 46).addBox(-1.0673F, 1.4178F, 1F, 1F, 1F, 12F, new CubeDeformation(0F))
				.texOffs(48, 99).addBox(-1F, 2F, 1F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(56, 99).addBox(-1F, 2F, 4F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(64, 99).addBox(-1F, 2F, 7F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(72, 99).addBox(-1F, 2F, 10F, 2F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 13.3573F, -0.1571F, -0.0544F, 2.0054F));
		PartDefinition stem_3 = stem_2.addOrReplaceChild("stem_3", CubeListBuilder.create()
				.texOffs(70, 0).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 13F, new CubeDeformation(0F))
				.texOffs(60, 18).addBox(0.1865F, -0.0822F, 0F, 2F, 2F, 13F, new CubeDeformation(0F))
				.texOffs(26, 46).addBox(-1.7236F, -1.3677F, 1F, 1F, 1F, 12F, new CubeDeformation(0F))
				.texOffs(80, 99).addBox(-1F, 1.5F, 1F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(88, 99).addBox(-1F, 1.5F, 4F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(96, 99).addBox(-1F, 1.5F, 7F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(104, 99).addBox(-1F, 1.5F, 10F, 2F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 13.45F, -0.0304F, -0.1274F, 1.3083F));
		PartDefinition leaf1_0_1 = stem_3.addOrReplaceChild("leaf1_0_1", CubeListBuilder.create()
				.texOffs(0, 59).addBox(-2F, -0.5F, 0F, 4F, 1F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.7776F, -1.0622F, 3.2717F, -0.4781F, -0.0111F, 2.9683F));
		PartDefinition leaf1_0_2 = leaf1_0_1.addOrReplaceChild("leaf1_0_2", CubeListBuilder.create()
				.texOffs(100, 59).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 9.0461F, -0.3415F, 0F, 0F));
		PartDefinition leaf1_0_3 = leaf1_0_2.addOrReplaceChild("leaf1_0_3", CubeListBuilder.create()
				.texOffs(22, 69).addBox(-1F, -0.5F, 0F, 2F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 7.966F, -1.3552F, 0F, 0F));
		PartDefinition leaf1_1_1 = stem_3.addOrReplaceChild("leaf1_1_1", CubeListBuilder.create()
				.texOffs(26, 59).addBox(-2F, -0.5F, 0F, 4F, 1F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.3629F, 1.2968F, 3.4241F, -0.3509F, 0.0111F, -0.1733F));
		PartDefinition leaf1_1_2 = leaf1_1_1.addOrReplaceChild("leaf1_1_2", CubeListBuilder.create()
				.texOffs(0, 69).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 9.0461F, -0.3415F, 0F, 0F));
		PartDefinition leaf1_1_3 = leaf1_1_2.addOrReplaceChild("leaf1_1_3", CubeListBuilder.create()
				.texOffs(40, 69).addBox(-1F, -0.5F, 0F, 2F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 7.966F, -1.3552F, 0F, 0F));
		PartDefinition cup = stem_3.addOrReplaceChild("cup", CubeListBuilder.create()
				.texOffs(54, 89).addBox(-2F, -0.75F, -2F, 4F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(104, 78).addBox(-2.5F, -1.75F, -2.5F, 5F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(70, 89).addBox(-2F, -2.75F, -2F, 4F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(78, 94).addBox(-1.5F, -3.5F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(112, 99).addBox(0.5F, -4.5F, -2.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(116, 99).addBox(0.5F, -4.5F, 1.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(120, 99).addBox(1.5F, -4.5F, -1.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(124, 99).addBox(-2.5F, -4.5F, -1.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(0, 103).addBox(-1F, -4.5F, -2.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(4, 103).addBox(-1F, -4.5F, 1.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(8, 103).addBox(1.5F, -4.5F, 0F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(12, 103).addBox(-2.5F, -4.5F, 0F, 1F, 2F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 13.3611F, -1.6344F, -0.0111F, 2.9683F));
		PartDefinition petal0_1 = cup.addOrReplaceChild("petal0_1", CubeListBuilder.create()
				.texOffs(86, 89).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.7234F, -2.25F, 0.3039F, 1.0966F, -1.3963F, 0F));
		PartDefinition petal0_2 = petal0_1.addOrReplaceChild("petal0_2", CubeListBuilder.create()
				.texOffs(28, 103).addBox(-1F, -0.5F, 0F, 2F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.7233F, -1.1077F, 0F, 0F));
		PartDefinition petal0_3 = petal0_2.addOrReplaceChild("petal0_3", CubeListBuilder.create()
				.texOffs(34, 103).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.1251F, -0.7858F, 0F, 0F));
		PartDefinition petal1_1 = cup.addOrReplaceChild("petal1_1", CubeListBuilder.create()
				.texOffs(100, 89).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-0.2436F, -2.25F, 1.733F, 1.0966F, -0.1396F, 0F));
		PartDefinition petal1_2 = petal1_1.addOrReplaceChild("petal1_2", CubeListBuilder.create()
				.texOffs(38, 103).addBox(-1F, -0.5F, 0F, 2F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.7233F, -1.1077F, 0F, 0F));
		PartDefinition petal1_3 = petal1_2.addOrReplaceChild("petal1_3", CubeListBuilder.create()
				.texOffs(44, 103).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.1251F, -0.7858F, 0F, 0F));
		PartDefinition petal2_1 = cup.addOrReplaceChild("petal2_1", CubeListBuilder.create()
				.texOffs(114, 89).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.5729F, -2.25F, 0.7671F, 1.0966F, 1.117F, 0F));
		PartDefinition petal2_2 = petal2_1.addOrReplaceChild("petal2_2", CubeListBuilder.create()
				.texOffs(48, 103).addBox(-1F, -0.5F, 0F, 2F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.7233F, -1.1077F, 0F, 0F));
		PartDefinition petal2_3 = petal2_2.addOrReplaceChild("petal2_3", CubeListBuilder.create()
				.texOffs(54, 103).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.1251F, -0.7858F, 0F, 0F));
		PartDefinition petal3_1 = cup.addOrReplaceChild("petal3_1", CubeListBuilder.create()
				.texOffs(0, 94).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.2157F, -2.25F, -1.2588F, -2.045F, 0.7679F, 3.1416F));
		PartDefinition petal3_2 = petal3_1.addOrReplaceChild("petal3_2", CubeListBuilder.create()
				.texOffs(58, 103).addBox(-1F, -0.5F, 0F, 2F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.7233F, -1.1077F, 0F, 0F));
		PartDefinition petal3_3 = petal3_2.addOrReplaceChild("petal3_3", CubeListBuilder.create()
				.texOffs(64, 103).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.1251F, -0.7858F, 0F, 0F));
		PartDefinition petal4_1 = cup.addOrReplaceChild("petal4_1", CubeListBuilder.create()
				.texOffs(14, 94).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-0.8216F, -2.25F, -1.5452F, -2.045F, -0.4887F, 3.1416F));
		PartDefinition petal4_2 = petal4_1.addOrReplaceChild("petal4_2", CubeListBuilder.create()
				.texOffs(68, 103).addBox(-1F, -0.5F, 0F, 2F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.7233F, -1.1077F, 0F, 0F));
		PartDefinition petal4_3 = petal4_2.addOrReplaceChild("petal4_3", CubeListBuilder.create()
				.texOffs(74, 103).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.1251F, -0.7858F, 0F, 0F));
		PartDefinition stamen0_1 = cup.addOrReplaceChild("stamen0_1", CubeListBuilder.create()
				.texOffs(90, 94).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-0.866F, -2.5F, 0.5F, 1.4785F, -1.0472F, 0F));
		PartDefinition stamen0_2 = stamen0_1.addOrReplaceChild("stamen0_2", CubeListBuilder.create()
				.texOffs(16, 103).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 2.7115F, -0.3025F, 0F, 0F));
		PartDefinition anther0 = stamen0_2.addOrReplaceChild("anther0", CubeListBuilder.create()
				.texOffs(98, 94).addBox(-1F, -2F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.95F, -1.3654F, 0.3396F, -1.0119F));
		PartDefinition stamen1_1 = cup.addOrReplaceChild("stamen1_1", CubeListBuilder.create()
				.texOffs(28, 94).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0.866F, -2.5F, 0.5F, 1.5015F, 1.0472F, 0F));
		PartDefinition stamen1_2 = stamen1_1.addOrReplaceChild("stamen1_2", CubeListBuilder.create()
				.texOffs(106, 94).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.6087F, -0.2336F, 0F, 0F));
		PartDefinition anther1 = stamen1_2.addOrReplaceChild("anther1", CubeListBuilder.create()
				.texOffs(114, 94).addBox(-1F, -2F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 2.5145F, -1.4158F, -0.2613F, 1.0268F));
		PartDefinition stamen2_1 = cup.addOrReplaceChild("stamen2_1", CubeListBuilder.create()
				.texOffs(0, 99).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -2.5F, -1F, -1.6631F, 0F, 3.1416F));
		PartDefinition stamen2_2 = stamen2_1.addOrReplaceChild("stamen2_2", CubeListBuilder.create()
				.texOffs(22, 103).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 2.7115F, -0.3025F, 0F, 0F));
		PartDefinition anther2 = stamen2_2.addOrReplaceChild("anther2", CubeListBuilder.create()
				.texOffs(8, 99).addBox(-1F, -2F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 1.95F, -1.9656F, 0F, 3.1416F));
		PartDefinition leaf0_0_1 = stem_2.addOrReplaceChild("leaf0_0_1", CubeListBuilder.create()
				.texOffs(52, 46).addBox(-2F, -0.5F, 0F, 4F, 1F, 10F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0.1207F, 0.5632F, 4.7822F, -0.3208F, 0.0929F, -0.7787F));
		PartDefinition leaf0_0_2 = leaf0_0_1.addOrReplaceChild("leaf0_0_2", CubeListBuilder.create()
				.texOffs(52, 59).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 9.8327F, -0.3415F, 0F, 0F));
		PartDefinition leaf0_0_3 = leaf0_0_2.addOrReplaceChild("leaf0_0_3", CubeListBuilder.create()
				.texOffs(58, 69).addBox(-1F, -0.5F, 0F, 2F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 8.6587F, -1.3552F, 0F, 0F));
		PartDefinition leaf0_1_1 = stem_2.addOrReplaceChild("leaf0_1_1", CubeListBuilder.create()
				.texOffs(80, 46).addBox(-2F, -0.5F, 0F, 4F, 1F, 10F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.5724F, -1.1232F, 4.5586F, -0.5082F, -0.0929F, 2.3629F));
		PartDefinition leaf0_1_2 = leaf0_1_1.addOrReplaceChild("leaf0_1_2", CubeListBuilder.create()
				.texOffs(76, 59).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 9.8327F, -0.3415F, 0F, 0F));
		PartDefinition leaf0_1_3 = leaf0_1_2.addOrReplaceChild("leaf0_1_3", CubeListBuilder.create()
				.texOffs(76, 69).addBox(-1F, -0.5F, 0F, 2F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 8.6587F, -1.3552F, 0F, 0F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(T e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		if (e.deathState().isStarted()) { this.animate(e.deathState(), MutantPillar2Animations.DEATH, ageInTicks); return; }
		// 공격 동작은 온몸 자세를 다 갖고 있으므로 단독 재생(겹치면 판정 위치가 어긋남).
		if (playing(e.spawnState(), MutantPillar2Animations.SPAWN, ageInTicks)) this.animate(e.spawnState(), MutantPillar2Animations.SPAWN, ageInTicks);
		else if (playing(e.pullState(), MutantPillar2Animations.PULL, ageInTicks)) this.animate(e.pullState(), MutantPillar2Animations.PULL, ageInTicks);
		else if (e.aggroState().isStarted()) this.animate(e.aggroState(), MutantPillar2Animations.AGGRO, ageInTicks);
		else this.animate(e.idleState(), MutantPillar2Animations.IDLE, ageInTicks);
		this.animate(e.hurtState(), MutantPillar2Animations.HURT, ageInTicks);
	}

	/** 상태가 시작됐고 아직 동작 길이가 안 지났는가. */
	private static boolean playing(AnimationState s, AnimationDefinition d, float ageInTicks) {
		if (!s.isStarted()) return false;
		s.updateTime(ageInTicks, 1.0F);
		return s.getAccumulatedTime() < (long) (d.lengthInSeconds() * 1000.0F);
	}
}
