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
import com.example.encroach.client.animation.MutantPillar4Animations;

/**
 * mutant_pillar_4 — 자동 생성 모델 (Blockbench 좌표 → NeoForge 1.21.1).
 * 같은 폴더의 mutant_pillar_4.bbmodel 과 내용이 같다. 텍스처: textures/mutant_pillar_4.png (256x256).
 * 뼈 이름·회전 중심은 README.md 의 표를 따른다. 애니메이션은 setupAnim 에서 이 뼈들을 움직여 구현한다.
 */
public class MutantPillar4Model<T extends Entity & MutantPillar4Model.Animated> extends HierarchicalModel<T> {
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
			new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "mutant_pillar_4"), "main");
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
	private final ModelPart root6_1;
	private final ModelPart root6_2;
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
	private final ModelPart sprout9_1;
	private final ModelPart sprout9_2;
	private final ModelPart sprout9_3;
	private final ModelPart sprout10_1;
	private final ModelPart sprout10_2;
	private final ModelPart sprout10_3;
	private final ModelPart stem_1;
	private final ModelPart stem_2;
	private final ModelPart stem_3;
	private final ModelPart stem_4;
	private final ModelPart stem_5;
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
	private final ModelPart petal6_1;
	private final ModelPart petal6_2;
	private final ModelPart petal6_3;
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
	private final ModelPart stamen5_1;
	private final ModelPart stamen5_2;
	private final ModelPart anther5;
	private final ModelPart leaf2_0_1;
	private final ModelPart leaf2_0_2;
	private final ModelPart leaf2_0_3;
	private final ModelPart leaf2_1_1;
	private final ModelPart leaf2_1_2;
	private final ModelPart leaf2_1_3;
	private final ModelPart leaf2_2_1;
	private final ModelPart leaf2_2_2;
	private final ModelPart leaf2_2_3;
	private final ModelPart leaf3_0_1;
	private final ModelPart leaf3_0_2;
	private final ModelPart leaf3_0_3;
	private final ModelPart leaf3_1_1;
	private final ModelPart leaf3_1_2;
	private final ModelPart leaf3_1_3;
	private final ModelPart leaf3_2_1;
	private final ModelPart leaf3_2_2;
	private final ModelPart leaf3_2_3;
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

	public MutantPillar4Model(ModelPart root) {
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
		this.root6_1 = this.base.getChild("root6_1");
		this.root6_2 = this.root6_1.getChild("root6_2");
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
		this.sprout9_1 = this.base.getChild("sprout9_1");
		this.sprout9_2 = this.sprout9_1.getChild("sprout9_2");
		this.sprout9_3 = this.sprout9_2.getChild("sprout9_3");
		this.sprout10_1 = this.base.getChild("sprout10_1");
		this.sprout10_2 = this.sprout10_1.getChild("sprout10_2");
		this.sprout10_3 = this.sprout10_2.getChild("sprout10_3");
		this.stem_1 = this.base.getChild("stem_1");
		this.stem_2 = this.stem_1.getChild("stem_2");
		this.stem_3 = this.stem_2.getChild("stem_3");
		this.stem_4 = this.stem_3.getChild("stem_4");
		this.stem_5 = this.stem_4.getChild("stem_5");
		this.cup = this.stem_5.getChild("cup");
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
		this.petal6_1 = this.cup.getChild("petal6_1");
		this.petal6_2 = this.petal6_1.getChild("petal6_2");
		this.petal6_3 = this.petal6_2.getChild("petal6_3");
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
		this.stamen5_1 = this.cup.getChild("stamen5_1");
		this.stamen5_2 = this.stamen5_1.getChild("stamen5_2");
		this.anther5 = this.stamen5_2.getChild("anther5");
		this.leaf2_0_1 = this.stem_4.getChild("leaf2_0_1");
		this.leaf2_0_2 = this.leaf2_0_1.getChild("leaf2_0_2");
		this.leaf2_0_3 = this.leaf2_0_2.getChild("leaf2_0_3");
		this.leaf2_1_1 = this.stem_4.getChild("leaf2_1_1");
		this.leaf2_1_2 = this.leaf2_1_1.getChild("leaf2_1_2");
		this.leaf2_1_3 = this.leaf2_1_2.getChild("leaf2_1_3");
		this.leaf2_2_1 = this.stem_4.getChild("leaf2_2_1");
		this.leaf2_2_2 = this.leaf2_2_1.getChild("leaf2_2_2");
		this.leaf2_2_3 = this.leaf2_2_2.getChild("leaf2_2_3");
		this.leaf3_0_1 = this.stem_4.getChild("leaf3_0_1");
		this.leaf3_0_2 = this.leaf3_0_1.getChild("leaf3_0_2");
		this.leaf3_0_3 = this.leaf3_0_2.getChild("leaf3_0_3");
		this.leaf3_1_1 = this.stem_4.getChild("leaf3_1_1");
		this.leaf3_1_2 = this.leaf3_1_1.getChild("leaf3_1_2");
		this.leaf3_1_3 = this.leaf3_1_2.getChild("leaf3_1_3");
		this.leaf3_2_1 = this.stem_4.getChild("leaf3_2_1");
		this.leaf3_2_2 = this.leaf3_2_1.getChild("leaf3_2_2");
		this.leaf3_2_3 = this.leaf3_2_2.getChild("leaf3_2_3");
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
				.texOffs(0, 27).addBox(-9.5F, -1F, -9.5F, 19F, 1F, 19F, new CubeDeformation(0F))
				.texOffs(76, 27).addBox(-9.5F, -2F, -9.5F, 19F, 1F, 19F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
		PartDefinition root0_1 = base.addOrReplaceChild("root0_1", CubeListBuilder.create()
				.texOffs(200, 197).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-4.3467F, -2F, 1.1647F, 0.251F, -1.309F, 0F));
		PartDefinition root0_2 = root0_1.addOrReplaceChild("root0_2", CubeListBuilder.create()
				.texOffs(234, 188).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.0262F, -0.5781F, 0F, 0F));
		PartDefinition root1_1 = base.addOrReplaceChild("root1_1", CubeListBuilder.create()
				.texOffs(0, 197).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.7995F, -2F, 4.1245F, 0.3737F, -0.4114F, 0F));
		PartDefinition root1_2 = root1_1.addOrReplaceChild("root1_2", CubeListBuilder.create()
				.texOffs(124, 178).addBox(-1F, -1F, 0F, 2F, 2F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.4781F, -0.7992F, 0F, 0F));
		PartDefinition root2_1 = base.addOrReplaceChild("root2_1", CubeListBuilder.create()
				.texOffs(214, 197).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(2.1027F, -2F, 3.9785F, 0.251F, 0.4862F, 0F));
		PartDefinition root2_2 = root2_1.addOrReplaceChild("root2_2", CubeListBuilder.create()
				.texOffs(16, 197).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.0262F, -0.5781F, 0F, 0F));
		PartDefinition root3_1 = base.addOrReplaceChild("root3_1", CubeListBuilder.create()
				.texOffs(32, 197).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(4.4215F, -2F, 0.8366F, 0.3737F, 1.3838F, 0F));
		PartDefinition root3_2 = root3_1.addOrReplaceChild("root3_2", CubeListBuilder.create()
				.texOffs(142, 178).addBox(-1F, -1F, 0F, 2F, 2F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.4781F, -0.7992F, 0F, 0F));
		PartDefinition root4_1 = base.addOrReplaceChild("root4_1", CubeListBuilder.create()
				.texOffs(228, 197).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3.4109F, -2F, -2.9353F, -2.8906F, 0.8602F, 3.1416F));
		PartDefinition root4_2 = root4_1.addOrReplaceChild("root4_2", CubeListBuilder.create()
				.texOffs(48, 197).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.0262F, -0.5781F, 0F, 0F));
		PartDefinition root5_1 = base.addOrReplaceChild("root5_1", CubeListBuilder.create()
				.texOffs(64, 197).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-0.1683F, -2F, -4.4969F, -2.7679F, -0.0374F, 3.1416F));
		PartDefinition root5_2 = root5_1.addOrReplaceChild("root5_2", CubeListBuilder.create()
				.texOffs(160, 178).addBox(-1F, -1F, 0F, 2F, 2F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.4781F, -0.7992F, 0F, 0F));
		PartDefinition root6_1 = base.addOrReplaceChild("root6_1", CubeListBuilder.create()
				.texOffs(242, 197).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-3.6207F, -2F, -2.6722F, -2.8906F, -0.935F, 3.1416F));
		PartDefinition root6_2 = root6_1.addOrReplaceChild("root6_2", CubeListBuilder.create()
				.texOffs(80, 197).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.0262F, -0.5781F, 0F, 0F));
		PartDefinition sprout0_1 = base.addOrReplaceChild("sprout0_1", CubeListBuilder.create()
				.texOffs(112, 205).addBox(-1F, -0.5F, 0F, 2F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-6.3F, -1.5F, 0F, 1.2252F, -1.5708F, 0F));
		PartDefinition sprout0_2 = sprout0_1.addOrReplaceChild("sprout0_2", CubeListBuilder.create()
				.texOffs(48, 212).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.3141F, -0.3115F, 0F, 0F));
		PartDefinition sprout0_3 = sprout0_2.addOrReplaceChild("sprout0_3", CubeListBuilder.create()
				.texOffs(132, 212).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.4204F, -1.4541F, 0F, 0F));
		PartDefinition sprout1_1 = base.addOrReplaceChild("sprout1_1", CubeListBuilder.create()
				.texOffs(0, 205).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-5.6144F, -1.5F, 4.6657F, 1.2252F, -0.8774F, 0F));
		PartDefinition sprout1_2 = sprout1_1.addOrReplaceChild("sprout1_2", CubeListBuilder.create()
				.texOffs(126, 205).addBox(-1F, -0.5F, 0F, 2F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.377F, -0.3115F, 0F, 0F));
		PartDefinition sprout1_3 = sprout1_2.addOrReplaceChild("sprout1_3", CubeListBuilder.create()
				.texOffs(58, 212).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.3045F, -1.4541F, 0F, 0F));
		PartDefinition sprout2_1 = base.addOrReplaceChild("sprout2_1", CubeListBuilder.create()
				.texOffs(96, 197).addBox(-1F, -0.5F, 0F, 2F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.519F, -1.5F, 8.1598F, 1.2252F, -0.1841F, 0F));
		PartDefinition sprout2_2 = sprout2_1.addOrReplaceChild("sprout2_2", CubeListBuilder.create()
				.texOffs(18, 205).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 7.4398F, -0.3115F, 0F, 0F));
		PartDefinition sprout2_3 = sprout2_2.addOrReplaceChild("sprout2_3", CubeListBuilder.create()
				.texOffs(140, 205).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.1886F, -1.4541F, 0F, 0F));
		PartDefinition sprout3_1 = base.addOrReplaceChild("sprout3_1", CubeListBuilder.create()
				.texOffs(152, 205).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3.0718F, -1.5F, 5.5004F, 1.2252F, 0.5093F, 0F));
		PartDefinition sprout3_2 = sprout3_1.addOrReplaceChild("sprout3_2", CubeListBuilder.create()
				.texOffs(68, 212).addBox(-1F, -0.5F, 0F, 2F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.3141F, -0.3115F, 0F, 0F));
		PartDefinition sprout3_3 = sprout3_2.addOrReplaceChild("sprout3_3", CubeListBuilder.create()
				.texOffs(140, 212).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.4204F, -1.4541F, 0F, 0F));
		PartDefinition sprout4_1 = base.addOrReplaceChild("sprout4_1", CubeListBuilder.create()
				.texOffs(32, 205).addBox(-1F, -0.5F, 0F, 2F, 1F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(6.811F, -1.5F, 2.6269F, 1.2252F, 1.2027F, 0F));
		PartDefinition sprout4_2 = sprout4_1.addOrReplaceChild("sprout4_2", CubeListBuilder.create()
				.texOffs(168, 205).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.377F, -0.3115F, 0F, 0F));
		PartDefinition sprout4_3 = sprout4_2.addOrReplaceChild("sprout4_3", CubeListBuilder.create()
				.texOffs(80, 212).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.3045F, -1.4541F, 0F, 0F));
		PartDefinition sprout5_1 = base.addOrReplaceChild("sprout5_1", CubeListBuilder.create()
				.texOffs(114, 197).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(7.8648F, -1.5F, -2.6524F, -1.9164F, 1.2455F, 3.1416F));
		PartDefinition sprout5_2 = sprout5_1.addOrReplaceChild("sprout5_2", CubeListBuilder.create()
				.texOffs(48, 205).addBox(-1F, -0.5F, 0F, 2F, 1F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 7.4398F, -0.3115F, 0F, 0F));
		PartDefinition sprout5_3 = sprout5_2.addOrReplaceChild("sprout5_3", CubeListBuilder.create()
				.texOffs(180, 205).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.1886F, -1.4541F, 0F, 0F));
		PartDefinition sprout6_1 = base.addOrReplaceChild("sprout6_1", CubeListBuilder.create()
				.texOffs(192, 205).addBox(-1F, -0.5F, 0F, 2F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3.3045F, -1.5F, -5.3638F, -1.9164F, 0.5522F, 3.1416F));
		PartDefinition sprout6_2 = sprout6_1.addOrReplaceChild("sprout6_2", CubeListBuilder.create()
				.texOffs(90, 212).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.3141F, -0.3115F, 0F, 0F));
		PartDefinition sprout6_3 = sprout6_2.addOrReplaceChild("sprout6_3", CubeListBuilder.create()
				.texOffs(148, 212).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.4204F, -1.4541F, 0F, 0F));
		PartDefinition sprout7_1 = base.addOrReplaceChild("sprout7_1", CubeListBuilder.create()
				.texOffs(64, 205).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.0274F, -1.5F, -7.2273F, -1.9164F, -0.1412F, 3.1416F));
		PartDefinition sprout7_2 = sprout7_1.addOrReplaceChild("sprout7_2", CubeListBuilder.create()
				.texOffs(206, 205).addBox(-1F, -0.5F, 0F, 2F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.377F, -0.3115F, 0F, 0F));
		PartDefinition sprout7_3 = sprout7_2.addOrReplaceChild("sprout7_3", CubeListBuilder.create()
				.texOffs(100, 212).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.3045F, -1.4541F, 0F, 0F));
		PartDefinition sprout8_1 = base.addOrReplaceChild("sprout8_1", CubeListBuilder.create()
				.texOffs(134, 197).addBox(-1F, -0.5F, 0F, 2F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-6.1504F, -1.5F, -5.5733F, -1.9164F, -0.8346F, 3.1416F));
		PartDefinition sprout8_2 = sprout8_1.addOrReplaceChild("sprout8_2", CubeListBuilder.create()
				.texOffs(82, 205).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 7.4398F, -0.3115F, 0F, 0F));
		PartDefinition sprout8_3 = sprout8_2.addOrReplaceChild("sprout8_3", CubeListBuilder.create()
				.texOffs(220, 205).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.1886F, -1.4541F, 0F, 0F));
		PartDefinition sprout9_1 = base.addOrReplaceChild("sprout9_1", CubeListBuilder.create()
				.texOffs(232, 205).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-6.2942F, -1.5F, -0.2698F, -1.9164F, -1.528F, 3.1416F));
		PartDefinition sprout9_2 = sprout9_1.addOrReplaceChild("sprout9_2", CubeListBuilder.create()
				.texOffs(110, 212).addBox(-1F, -0.5F, 0F, 2F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.3141F, -0.3115F, 0F, 0F));
		PartDefinition sprout9_3 = sprout9_2.addOrReplaceChild("sprout9_3", CubeListBuilder.create()
				.texOffs(156, 212).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.4204F, -1.4541F, 0F, 0F));
		PartDefinition sprout10_1 = base.addOrReplaceChild("sprout10_1", CubeListBuilder.create()
				.texOffs(96, 205).addBox(-1F, -0.5F, 0F, 2F, 1F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-5.8091F, -1.5F, 4.421F, 1.2252F, -0.9203F, 0F));
		PartDefinition sprout10_2 = sprout10_1.addOrReplaceChild("sprout10_2", CubeListBuilder.create()
				.texOffs(0, 212).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.377F, -0.3115F, 0F, 0F));
		PartDefinition sprout10_3 = sprout10_2.addOrReplaceChild("sprout10_3", CubeListBuilder.create()
				.texOffs(122, 212).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.3045F, -1.4541F, 0F, 0F));
		PartDefinition stem_1 = base.addOrReplaceChild("stem_1", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-4.5F, -4.5F, 0F, 9F, 9F, 18F, new CubeDeformation(0F))
				.texOffs(152, 27).addBox(-5.5F, -1F, 0F, 2F, 2F, 18F, new CubeDeformation(0F))
				.texOffs(120, 47).addBox(3.9961F, -0.6871F, 1F, 1F, 1F, 17F, new CubeDeformation(0F))
				.texOffs(212, 212).addBox(-1F, 4.5F, 1F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(220, 212).addBox(-1F, 4.5F, 4F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(228, 212).addBox(-1F, 4.5F, 7F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(236, 212).addBox(-1F, 4.5F, 10F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(244, 212).addBox(-1F, 4.5F, 13F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(0, 218).addBox(-1F, 4.5F, 16F, 2F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -1.5F, 0F, 1.5042F, 0F, 0F));
		PartDefinition stem_2 = stem_1.addOrReplaceChild("stem_2", CubeListBuilder.create()
				.texOffs(54, 0).addBox(-4F, -4F, 0F, 8F, 8F, 18F, new CubeDeformation(0F))
				.texOffs(192, 27).addBox(0.2932F, -4.7852F, 0F, 2F, 2F, 18F, new CubeDeformation(0F))
				.texOffs(156, 47).addBox(-1.6346F, 3.3357F, 1F, 1F, 1F, 17F, new CubeDeformation(0F))
				.texOffs(8, 218).addBox(-1F, 4F, 1F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(16, 218).addBox(-1F, 4F, 4F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(24, 218).addBox(-1F, 4F, 7F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(32, 218).addBox(-1F, 4F, 10F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(40, 218).addBox(-1F, 4F, 13F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(48, 218).addBox(-1F, 4F, 16F, 2F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 18.04F, -0.1779F, -0.0608F, 1.9919F));
		PartDefinition stem_3 = stem_2.addOrReplaceChild("stem_3", CubeListBuilder.create()
				.texOffs(106, 0).addBox(-3.5F, -3.5F, 0F, 7F, 7F, 18F, new CubeDeformation(0F))
				.texOffs(0, 47).addBox(1.7684F, 1.1415F, 0F, 2F, 2F, 18F, new CubeDeformation(0F))
				.texOffs(192, 47).addBox(-3.355F, -2.5245F, 1F, 1F, 1F, 17F, new CubeDeformation(0F))
				.texOffs(56, 218).addBox(-1F, 3.5F, 1F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(64, 218).addBox(-1F, 3.5F, 4F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(72, 218).addBox(-1F, 3.5F, 7F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(80, 218).addBox(-1F, 3.5F, 10F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(88, 218).addBox(-1F, 3.5F, 13F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(96, 218).addBox(-1F, 3.5F, 16F, 2F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 18.2063F, -0.0356F, -0.1463F, 1.3279F));
		PartDefinition stem_4 = stem_3.addOrReplaceChild("stem_4", CubeListBuilder.create()
				.texOffs(156, 0).addBox(-3F, -3F, 0F, 6F, 6F, 18F, new CubeDeformation(0F))
				.texOffs(40, 47).addBox(-3.5041F, 0.6521F, 0F, 2F, 2F, 18F, new CubeDeformation(0F))
				.texOffs(0, 67).addBox(1.9333F, -2.2548F, 1F, 1F, 1F, 17F, new CubeDeformation(0F))
				.texOffs(104, 218).addBox(-1F, 3F, 1F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(112, 218).addBox(-1F, 3F, 4F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(120, 218).addBox(-1F, 3F, 7F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(128, 218).addBox(-1F, 3F, 10F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(136, 218).addBox(-1F, 3F, 13F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(144, 218).addBox(-1F, 3F, 16F, 2F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 18.0464F, -0.1686F, -0.0709F, 1.724F));
		PartDefinition stem_5 = stem_4.addOrReplaceChild("stem_5", CubeListBuilder.create()
				.texOffs(204, 0).addBox(-2.5F, -2.5F, 0F, 5F, 5F, 18F, new CubeDeformation(0F))
				.texOffs(80, 47).addBox(-1.6281F, -3.4198F, 0F, 2F, 2F, 18F, new CubeDeformation(0F))
				.texOffs(36, 67).addBox(0.2282F, 1.8916F, 1F, 1F, 1F, 17F, new CubeDeformation(0F))
				.texOffs(152, 218).addBox(-1F, 2.5F, 1F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(160, 218).addBox(-1F, 2.5F, 4F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(168, 218).addBox(-1F, 2.5F, 7F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(176, 218).addBox(-1F, 2.5F, 10F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(184, 218).addBox(-1F, 2.5F, 13F, 2F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(192, 218).addBox(-1F, 2.5F, 16F, 2F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 18.2262F, 0.0085F, -0.036F, 0.2282F));
		PartDefinition cup = stem_5.addOrReplaceChild("cup", CubeListBuilder.create()
				.texOffs(180, 155).addBox(-4.5F, -1.3F, -4.5F, 9F, 2F, 9F, new CubeDeformation(0F))
				.texOffs(188, 85).addBox(-6.5F, -3.3F, -6.5F, 13F, 2F, 13F, new CubeDeformation(0F))
				.texOffs(0, 85).addBox(-7F, -5.3F, -7F, 14F, 2F, 14F, new CubeDeformation(0F))
				.texOffs(166, 130).addBox(-5F, -7.3F, -5F, 10F, 2F, 10F, new CubeDeformation(0F))
				.texOffs(178, 178).addBox(-4F, -8F, -4F, 8F, 1F, 8F, new CubeDeformation(0F))
				.texOffs(200, 218).addBox(3F, -9F, -5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(204, 218).addBox(3F, -9F, 4F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(208, 218).addBox(4F, -9F, -4F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(212, 218).addBox(-5F, -9F, -4F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(216, 218).addBox(1.5F, -9F, -5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(220, 218).addBox(1.5F, -9F, 4F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(224, 218).addBox(4F, -9F, -2.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(228, 218).addBox(-5F, -9F, -2.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(232, 218).addBox(0F, -9F, -5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(236, 218).addBox(0F, -9F, 4F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(240, 218).addBox(4F, -9F, -1F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(244, 218).addBox(-5F, -9F, -1F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(248, 218).addBox(-1.5F, -9F, -5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(252, 218).addBox(-1.5F, -9F, 4F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(0, 221).addBox(4F, -9F, 0.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(4, 221).addBox(-5F, -9F, 0.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(8, 221).addBox(-3F, -9F, -5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(12, 221).addBox(-3F, -9F, 4F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(16, 221).addBox(4F, -9F, 2F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(20, 221).addBox(-5F, -9F, 2F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(24, 221).addBox(-4.5F, -9F, -5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(28, 221).addBox(-4.5F, -9F, 4F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(32, 221).addBox(4F, -9F, 3.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(36, 221).addBox(-5F, -9F, 3.5F, 1F, 2F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 18.1911F, -1.4929F, -0.1225F, 1.0023F));
		PartDefinition petal0_1 = cup.addOrReplaceChild("petal0_1", CubeListBuilder.create()
				.texOffs(206, 130).addBox(-5F, -0.5F, 0F, 10F, 1F, 11F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-4.8256F, -6.3F, 0.8509F, 0.6947F, -1.3963F, 0F));
		PartDefinition petal0_2 = petal0_1.addOrReplaceChild("petal0_2", CubeListBuilder.create()
				.texOffs(210, 178).addBox(-3.5F, -0.5F, 0F, 7F, 1F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.9343F, -0.8746F, 0F, 0F));
		PartDefinition petal0_3 = petal0_2.addOrReplaceChild("petal0_3", CubeListBuilder.create()
				.texOffs(122, 167).addBox(-2F, -0.5F, 0F, 4F, 1F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 7.8262F, -0.7162F, 0F, 0F));
		PartDefinition petal1_1 = cup.addOrReplaceChild("petal1_1", CubeListBuilder.create()
				.texOffs(0, 143).addBox(-5F, -0.5F, 0F, 10F, 1F, 11F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-2.3434F, -6.3F, 4.3033F, 0.6947F, -0.4987F, 0F));
		PartDefinition petal1_2 = petal1_1.addOrReplaceChild("petal1_2", CubeListBuilder.create()
				.texOffs(0, 188).addBox(-3.5F, -0.5F, 0F, 7F, 1F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.9343F, -0.8746F, 0F, 0F));
		PartDefinition petal1_3 = petal1_2.addOrReplaceChild("petal1_3", CubeListBuilder.create()
				.texOffs(148, 167).addBox(-2F, -0.5F, 0F, 4F, 1F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 7.8262F, -0.7162F, 0F, 0F));
		PartDefinition petal2_1 = cup.addOrReplaceChild("petal2_1", CubeListBuilder.create()
				.texOffs(42, 143).addBox(-5F, -0.5F, 0F, 10F, 1F, 11F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.9033F, -6.3F, 4.5152F, 0.6947F, 0.3989F, 0F));
		PartDefinition petal2_2 = petal2_1.addOrReplaceChild("petal2_2", CubeListBuilder.create()
				.texOffs(30, 188).addBox(-3.5F, -0.5F, 0F, 7F, 1F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.9343F, -0.8746F, 0F, 0F));
		PartDefinition petal2_3 = petal2_2.addOrReplaceChild("petal2_3", CubeListBuilder.create()
				.texOffs(174, 167).addBox(-2F, -0.5F, 0F, 4F, 1F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 7.8262F, -0.7162F, 0F, 0F));
		PartDefinition petal3_1 = cup.addOrReplaceChild("petal3_1", CubeListBuilder.create()
				.texOffs(84, 143).addBox(-5F, -0.5F, 0F, 10F, 1F, 11F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(4.7169F, -6.3F, 1.3271F, 0.6947F, 1.2965F, 0F));
		PartDefinition petal3_2 = petal3_1.addOrReplaceChild("petal3_2", CubeListBuilder.create()
				.texOffs(60, 188).addBox(-3.5F, -0.5F, 0F, 7F, 1F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.9343F, -0.8746F, 0F, 0F));
		PartDefinition petal3_3 = petal3_2.addOrReplaceChild("petal3_3", CubeListBuilder.create()
				.texOffs(200, 167).addBox(-2F, -0.5F, 0F, 4F, 1F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 7.8262F, -0.7162F, 0F, 0F));
		PartDefinition petal4_1 = cup.addOrReplaceChild("petal4_1", CubeListBuilder.create()
				.texOffs(126, 143).addBox(-5F, -0.5F, 0F, 10F, 1F, 11F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3.9785F, -6.3F, -2.8603F, -2.4469F, 0.9475F, 3.1416F));
		PartDefinition petal4_2 = petal4_1.addOrReplaceChild("petal4_2", CubeListBuilder.create()
				.texOffs(90, 188).addBox(-3.5F, -0.5F, 0F, 7F, 1F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.9343F, -0.8746F, 0F, 0F));
		PartDefinition petal4_3 = petal4_2.addOrReplaceChild("petal4_3", CubeListBuilder.create()
				.texOffs(226, 167).addBox(-2F, -0.5F, 0F, 4F, 1F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 7.8262F, -0.7162F, 0F, 0F));
		PartDefinition petal5_1 = cup.addOrReplaceChild("petal5_1", CubeListBuilder.create()
				.texOffs(168, 143).addBox(-5F, -0.5F, 0F, 10F, 1F, 11F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0.2442F, -6.3F, -4.8939F, -2.4469F, 0.0499F, 3.1416F));
		PartDefinition petal5_2 = petal5_1.addOrReplaceChild("petal5_2", CubeListBuilder.create()
				.texOffs(120, 188).addBox(-3.5F, -0.5F, 0F, 7F, 1F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.9343F, -0.8746F, 0F, 0F));
		PartDefinition petal5_3 = petal5_2.addOrReplaceChild("petal5_3", CubeListBuilder.create()
				.texOffs(0, 178).addBox(-2F, -0.5F, 0F, 4F, 1F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 7.8262F, -0.7162F, 0F, 0F));
		PartDefinition petal6_1 = cup.addOrReplaceChild("petal6_1", CubeListBuilder.create()
				.texOffs(210, 143).addBox(-5F, -0.5F, 0F, 10F, 1F, 11F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-3.6739F, -6.3F, -3.2423F, -2.4469F, -0.8477F, 3.1416F));
		PartDefinition petal6_2 = petal6_1.addOrReplaceChild("petal6_2", CubeListBuilder.create()
				.texOffs(150, 188).addBox(-3.5F, -0.5F, 0F, 7F, 1F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.9343F, -0.8746F, 0F, 0F));
		PartDefinition petal6_3 = petal6_2.addOrReplaceChild("petal6_3", CubeListBuilder.create()
				.texOffs(26, 178).addBox(-2F, -0.5F, 0F, 4F, 1F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 7.8262F, -0.7162F, 0F, 0F));
		PartDefinition stamen0_1 = cup.addOrReplaceChild("stamen0_1", CubeListBuilder.create()
				.texOffs(180, 188).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-0.866F, -7F, 0.5F, 1.2514F, -1.0472F, 0F));
		PartDefinition stamen0_2 = stamen0_1.addOrReplaceChild("stamen0_2", CubeListBuilder.create()
				.texOffs(12, 212).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 7.9626F, -0.0754F, 0F, 0F));
		PartDefinition anther0 = stamen0_2.addOrReplaceChild("anther0", CubeListBuilder.create()
				.texOffs(164, 212).addBox(-1F, -2F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.46F, -1.3654F, 0.3396F, -1.0119F));
		PartDefinition stamen1_1 = cup.addOrReplaceChild("stamen1_1", CubeListBuilder.create()
				.texOffs(216, 155).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 10F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -7F, 1F, 1.3277F, 0F, 0F));
		PartDefinition stamen1_2 = stamen1_1.addOrReplaceChild("stamen1_2", CubeListBuilder.create()
				.texOffs(152, 197).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.3854F, -0.0598F, 0F, 0F));
		PartDefinition anther1 = stamen1_2.addOrReplaceChild("anther1", CubeListBuilder.create()
				.texOffs(172, 212).addBox(-1F, -2F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 7.0405F, -1.2679F, 0F, 0F));
		PartDefinition stamen2_1 = cup.addOrReplaceChild("stamen2_1", CubeListBuilder.create()
				.texOffs(198, 188).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0.866F, -7F, 0.5F, 1.2514F, 1.0472F, 0F));
		PartDefinition stamen2_2 = stamen2_1.addOrReplaceChild("stamen2_2", CubeListBuilder.create()
				.texOffs(24, 212).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 7.9626F, -0.0754F, 0F, 0F));
		PartDefinition anther2 = stamen2_2.addOrReplaceChild("anther2", CubeListBuilder.create()
				.texOffs(180, 212).addBox(-1F, -2F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.46F, -1.3654F, -0.3396F, 1.0119F));
		PartDefinition stamen3_1 = cup.addOrReplaceChild("stamen3_1", CubeListBuilder.create()
				.texOffs(0, 167).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 10F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0.866F, -7F, -0.5F, -1.8139F, 1.0472F, 3.1416F));
		PartDefinition stamen3_2 = stamen3_1.addOrReplaceChild("stamen3_2", CubeListBuilder.create()
				.texOffs(168, 197).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.3854F, -0.0598F, 0F, 0F));
		PartDefinition anther3 = stamen3_2.addOrReplaceChild("anther3", CubeListBuilder.create()
				.texOffs(188, 212).addBox(-1F, -2F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 7.0405F, -1.7258F, -0.2613F, 2.1148F));
		PartDefinition stamen4_1 = cup.addOrReplaceChild("stamen4_1", CubeListBuilder.create()
				.texOffs(216, 188).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -7F, -1F, -1.8902F, 0F, 3.1416F));
		PartDefinition stamen4_2 = stamen4_1.addOrReplaceChild("stamen4_2", CubeListBuilder.create()
				.texOffs(36, 212).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 7.9626F, -0.0754F, 0F, 0F));
		PartDefinition anther4 = stamen4_2.addOrReplaceChild("anther4", CubeListBuilder.create()
				.texOffs(196, 212).addBox(-1F, -2F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.46F, -1.9656F, 0F, 3.1416F));
		PartDefinition stamen5_1 = cup.addOrReplaceChild("stamen5_1", CubeListBuilder.create()
				.texOffs(22, 167).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 10F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-0.866F, -7F, -0.5F, -1.8139F, -1.0472F, 3.1416F));
		PartDefinition stamen5_2 = stamen5_1.addOrReplaceChild("stamen5_2", CubeListBuilder.create()
				.texOffs(184, 197).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.3854F, -0.0598F, 0F, 0F));
		PartDefinition anther5 = stamen5_2.addOrReplaceChild("anther5", CubeListBuilder.create()
				.texOffs(204, 212).addBox(-1F, -2F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 7.0405F, -1.7258F, 0.2613F, -2.1148F));
		PartDefinition leaf2_0_1 = stem_4.addOrReplaceChild("leaf2_0_1", CubeListBuilder.create()
				.texOffs(0, 101).addBox(-3.5F, -0.5F, 0F, 7F, 1F, 14F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-0.4029F, 3.3986F, 2.3631F, -0.2568F, -0.0026F, 0.0161F));
		PartDefinition leaf2_0_2 = leaf2_0_1.addOrReplaceChild("leaf2_0_2", CubeListBuilder.create()
				.texOffs(108, 116).addBox(-2.5F, -0.5F, 0F, 5F, 1F, 12F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 13.6281F, -0.3415F, 0F, 0F));
		PartDefinition leaf2_0_3 = leaf2_0_2.addOrReplaceChild("leaf2_0_3", CubeListBuilder.create()
				.texOffs(44, 167).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 10F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 12.001F, -1.3552F, 0F, 0F));
		PartDefinition leaf2_1_1 = stem_4.addOrReplaceChild("leaf2_1_1", CubeListBuilder.create()
				.texOffs(42, 101).addBox(-3.5F, -0.5F, 0F, 7F, 1F, 14F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0.6655F, 1.6379F, 2.0831F, -0.4916F, 0.1377F, -2.0834F));
		PartDefinition leaf2_1_2 = leaf2_1_1.addOrReplaceChild("leaf2_1_2", CubeListBuilder.create()
				.texOffs(142, 116).addBox(-2.5F, -0.5F, 0F, 5F, 1F, 12F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 13.6281F, -0.3415F, 0F, 0F));
		PartDefinition leaf2_1_3 = leaf2_1_2.addOrReplaceChild("leaf2_1_3", CubeListBuilder.create()
				.texOffs(70, 167).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 10F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 12.001F, -1.3552F, 0F, 0F));
		PartDefinition leaf2_2_1 = stem_4.addOrReplaceChild("leaf2_2_1", CubeListBuilder.create()
				.texOffs(84, 101).addBox(-3.5F, -0.5F, 0F, 7F, 1F, 14F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.4127F, 1.6044F, 2.0778F, -0.4961F, -0.1351F, 2.1162F));
		PartDefinition leaf2_2_2 = leaf2_2_1.addOrReplaceChild("leaf2_2_2", CubeListBuilder.create()
				.texOffs(176, 116).addBox(-2.5F, -0.5F, 0F, 5F, 1F, 12F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 13.6281F, -0.3415F, 0F, 0F));
		PartDefinition leaf2_2_3 = leaf2_2_2.addOrReplaceChild("leaf2_2_3", CubeListBuilder.create()
				.texOffs(96, 167).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 10F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 12.001F, -1.3552F, 0F, 0F));
		PartDefinition leaf3_0_1 = stem_4.addOrReplaceChild("leaf3_0_1", CubeListBuilder.create()
				.texOffs(210, 116).addBox(-3.5F, -0.5F, 0F, 7F, 1F, 12F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0.7374F, 0.3755F, 16.4633F, -0.3577F, 0.1472F, -1.2012F));
		PartDefinition leaf3_0_2 = leaf3_0_1.addOrReplaceChild("leaf3_0_2", CubeListBuilder.create()
				.texOffs(0, 155).addBox(-2.5F, -0.5F, 0F, 5F, 1F, 11F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 12.3302F, -0.3415F, 0F, 0F));
		PartDefinition leaf3_0_3 = leaf3_0_2.addOrReplaceChild("leaf3_0_3", CubeListBuilder.create()
				.texOffs(52, 178).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.858F, -1.3552F, 0F, 0F));
		PartDefinition leaf3_1_1 = stem_4.addOrReplaceChild("leaf3_1_1", CubeListBuilder.create()
				.texOffs(0, 130).addBox(-3.5F, -0.5F, 0F, 7F, 1F, 12F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-0.5724F, -1.2183F, 16.2098F, -0.5703F, -0.0247F, 2.9853F));
		PartDefinition leaf3_1_2 = leaf3_1_1.addOrReplaceChild("leaf3_1_2", CubeListBuilder.create()
				.texOffs(32, 155).addBox(-2.5F, -0.5F, 0F, 5F, 1F, 11F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 12.3302F, -0.3415F, 0F, 0F));
		PartDefinition leaf3_1_3 = leaf3_1_2.addOrReplaceChild("leaf3_1_3", CubeListBuilder.create()
				.texOffs(76, 178).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.858F, -1.3552F, 0F, 0F));
		PartDefinition leaf3_2_1 = stem_4.addOrReplaceChild("leaf3_2_1", CubeListBuilder.create()
				.texOffs(38, 130).addBox(-3.5F, -0.5F, 0F, 7F, 1F, 12F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.3151F, 0.6989F, 16.5147F, -0.3146F, -0.1222F, 0.8829F));
		PartDefinition leaf3_2_2 = leaf3_2_1.addOrReplaceChild("leaf3_2_2", CubeListBuilder.create()
				.texOffs(64, 155).addBox(-2.5F, -0.5F, 0F, 5F, 1F, 11F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 12.3302F, -0.3415F, 0F, 0F));
		PartDefinition leaf3_2_3 = leaf3_2_2.addOrReplaceChild("leaf3_2_3", CubeListBuilder.create()
				.texOffs(100, 178).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.858F, -1.3552F, 0F, 0F));
		PartDefinition leaf1_0_1 = stem_3.addOrReplaceChild("leaf1_0_1", CubeListBuilder.create()
				.texOffs(56, 85).addBox(-3.5F, -0.5F, 0F, 7F, 1F, 15F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-2.6547F, -1.0359F, 5.3395F, -0.4851F, -0.0128F, 2.9621F));
		PartDefinition leaf1_0_2 = leaf1_0_1.addOrReplaceChild("leaf1_0_2", CubeListBuilder.create()
				.texOffs(0, 116).addBox(-2.5F, -0.5F, 0F, 5F, 1F, 13F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 14.926F, -0.3415F, 0F, 0F));
		PartDefinition leaf1_0_3 = leaf1_0_2.addOrReplaceChild("leaf1_0_3", CubeListBuilder.create()
				.texOffs(96, 155).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 11F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 13.144F, -1.3552F, 0F, 0F));
		PartDefinition leaf1_1_1 = stem_3.addOrReplaceChild("leaf1_1_1", CubeListBuilder.create()
				.texOffs(100, 85).addBox(-3.5F, -0.5F, 0F, 7F, 1F, 15F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-3.3549F, 0.916F, 5.4798F, -0.368F, -0.0547F, 0.866F));
		PartDefinition leaf1_1_2 = leaf1_1_1.addOrReplaceChild("leaf1_1_2", CubeListBuilder.create()
				.texOffs(36, 116).addBox(-2.5F, -0.5F, 0F, 5F, 1F, 13F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 14.926F, -0.3415F, 0F, 0F));
		PartDefinition leaf1_1_3 = leaf1_1_2.addOrReplaceChild("leaf1_1_3", CubeListBuilder.create()
				.texOffs(124, 155).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 11F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 13.144F, -1.3552F, 0F, 0F));
		PartDefinition leaf1_2_1 = stem_3.addOrReplaceChild("leaf1_2_1", CubeListBuilder.create()
				.texOffs(144, 85).addBox(-3.5F, -0.5F, 0F, 7F, 1F, 15F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1.31F, 0.5449F, 5.4531F, -0.3903F, 0.0676F, -1.2264F));
		PartDefinition leaf1_2_2 = leaf1_2_1.addOrReplaceChild("leaf1_2_2", CubeListBuilder.create()
				.texOffs(72, 116).addBox(-2.5F, -0.5F, 0F, 5F, 1F, 13F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 14.926F, -0.3415F, 0F, 0F));
		PartDefinition leaf1_2_3 = leaf1_2_2.addOrReplaceChild("leaf1_2_3", CubeListBuilder.create()
				.texOffs(152, 155).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 11F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 13.144F, -1.3552F, 0F, 0F));
		PartDefinition leaf0_0_1 = stem_2.addOrReplaceChild("leaf0_0_1", CubeListBuilder.create()
				.texOffs(72, 67).addBox(-3.5F, -0.5F, 0F, 7F, 1F, 16F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-0.2608F, -0.0148F, 9.1009F, -0.3059F, 0.1046F, -0.7636F));
		PartDefinition leaf0_0_2 = leaf0_0_1.addOrReplaceChild("leaf0_0_2", CubeListBuilder.create()
				.texOffs(126, 101).addBox(-2.5F, -0.5F, 0F, 5F, 1F, 14F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 16.2239F, -0.3415F, 0F, 0F));
		PartDefinition leaf0_0_3 = leaf0_0_2.addOrReplaceChild("leaf0_0_3", CubeListBuilder.create()
				.texOffs(76, 130).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 12F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 14.2869F, -1.3552F, 0F, 0F));
		PartDefinition leaf0_1_1 = stem_2.addOrReplaceChild("leaf0_1_1", CubeListBuilder.create()
				.texOffs(118, 67).addBox(-3.5F, -0.5F, 0F, 7F, 1F, 16F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-0.7664F, -2.008F, 8.7983F, -0.5595F, 0.0412F, -2.8667F));
		PartDefinition leaf0_1_2 = leaf0_1_1.addOrReplaceChild("leaf0_1_2", CubeListBuilder.create()
				.texOffs(164, 101).addBox(-2.5F, -0.5F, 0F, 5F, 1F, 14F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 16.2239F, -0.3415F, 0F, 0F));
		PartDefinition leaf0_1_3 = leaf0_1_2.addOrReplaceChild("leaf0_1_3", CubeListBuilder.create()
				.texOffs(106, 130).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 12F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 14.2869F, -1.3552F, 0F, 0F));
		PartDefinition leaf0_2_1 = stem_2.addOrReplaceChild("leaf0_2_1", CubeListBuilder.create()
				.texOffs(164, 67).addBox(-3.5F, -0.5F, 0F, 7F, 1F, 16F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-2.2595F, -0.5785F, 9.0153F, -0.3776F, -0.1461F, 1.3224F));
		PartDefinition leaf0_2_2 = leaf0_2_1.addOrReplaceChild("leaf0_2_2", CubeListBuilder.create()
				.texOffs(202, 101).addBox(-2.5F, -0.5F, 0F, 5F, 1F, 14F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 16.2239F, -0.3415F, 0F, 0F));
		PartDefinition leaf0_2_3 = leaf0_2_2.addOrReplaceChild("leaf0_2_3", CubeListBuilder.create()
				.texOffs(136, 130).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 12F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 14.2869F, -1.3552F, 0F, 0F));

		return LayerDefinition.create(meshdefinition, 256, 256);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(T e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		if (e.deathState().isStarted()) { this.animate(e.deathState(), MutantPillar4Animations.DEATH, ageInTicks); return; }
		// 공격 동작은 온몸 자세를 다 갖고 있으므로 단독 재생(겹치면 판정 위치가 어긋남).
		if (playing(e.spawnState(), MutantPillar4Animations.SPAWN, ageInTicks)) this.animate(e.spawnState(), MutantPillar4Animations.SPAWN, ageInTicks);
		else if (playing(e.pullState(), MutantPillar4Animations.PULL, ageInTicks)) this.animate(e.pullState(), MutantPillar4Animations.PULL, ageInTicks);
		else if (e.aggroState().isStarted()) this.animate(e.aggroState(), MutantPillar4Animations.AGGRO, ageInTicks);
		else this.animate(e.idleState(), MutantPillar4Animations.IDLE, ageInTicks);
		this.animate(e.hurtState(), MutantPillar4Animations.HURT, ageInTicks);
	}

	/** 상태가 시작됐고 아직 동작 길이가 안 지났는가. */
	private static boolean playing(AnimationState s, AnimationDefinition d, float ageInTicks) {
		if (!s.isStarted()) return false;
		s.updateTime(ageInTicks, 1.0F);
		return s.getAccumulatedTime() < (long) (d.lengthInSeconds() * 1000.0F);
	}
}
