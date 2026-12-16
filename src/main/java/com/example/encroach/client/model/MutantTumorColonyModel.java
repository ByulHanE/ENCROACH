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
import com.example.encroach.client.animation.MutantTumorColonyAnimations;

/**
 * mutant_tumor_colony — 자동 생성 모델 (Blockbench 좌표 → NeoForge 1.21.1).
 * 같은 폴더의 mutant_tumor_colony.bbmodel 과 내용이 같다. 텍스처: textures/mutant_tumor_colony.png (512x512).
 * 뼈 이름·회전 중심은 README.md 의 표를 따른다. 애니메이션은 setupAnim 에서 이 뼈들을 움직여 구현한다.
 */
public class MutantTumorColonyModel<T extends Entity & MutantTumorColonyModel.Animated> extends HierarchicalModel<T> {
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
			new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "mutant_tumor_colony"), "main");
	private final ModelPart root;
	private final ModelPart base;
	private final ModelPart root0_1;
	private final ModelPart root0_2;
	private final ModelPart root0_3;
	private final ModelPart root1_1;
	private final ModelPart root1_2;
	private final ModelPart root1_3;
	private final ModelPart root2_1;
	private final ModelPart root2_2;
	private final ModelPart root2_3;
	private final ModelPart root3_1;
	private final ModelPart root3_2;
	private final ModelPart root3_3;
	private final ModelPart root4_1;
	private final ModelPart root4_2;
	private final ModelPart root4_3;
	private final ModelPart root5_1;
	private final ModelPart root5_2;
	private final ModelPart root5_3;
	private final ModelPart root6_1;
	private final ModelPart root6_2;
	private final ModelPart root6_3;
	private final ModelPart mass;
	private final ModelPart pod0;
	private final ModelPart pod1;
	private final ModelPart pod2;
	private final ModelPart crown;
	private final ModelPart rib0_1;
	private final ModelPart rib0_2;
	private final ModelPart rib1_1;
	private final ModelPart rib1_2;
	private final ModelPart rib2_1;
	private final ModelPart rib2_2;
	private final ModelPart rib3_1;
	private final ModelPart rib3_2;
	private final ModelPart rib4_1;
	private final ModelPart rib4_2;
	private final ModelPart rib5_1;
	private final ModelPart rib5_2;
	private final ModelPart rib6_1;
	private final ModelPart rib6_2;
	private final ModelPart rib7_1;
	private final ModelPart rib7_2;
	private final ModelPart rib8_1;
	private final ModelPart rib8_2;
	private final ModelPart bark0_1;
	private final ModelPart bark0_2;
	private final ModelPart bark0_3;
	private final ModelPart bark1_1;
	private final ModelPart bark1_2;
	private final ModelPart bark1_3;
	private final ModelPart bark2_1;
	private final ModelPart bark2_2;
	private final ModelPart bark2_3;
	private final ModelPart bark3_1;
	private final ModelPart bark3_2;
	private final ModelPart bark3_3;
	private final ModelPart bark4_1;
	private final ModelPart bark4_2;
	private final ModelPart bark4_3;
	private final ModelPart bark5_1;
	private final ModelPart bark5_2;
	private final ModelPart bark5_3;
	private final ModelPart branch0_1;
	private final ModelPart branch0_2;
	private final ModelPart branch0_3;
	private final ModelPart branch0_hook;
	private final ModelPart twig0_1_1;
	private final ModelPart twig0_0_1;
	private final ModelPart branch1_1;
	private final ModelPart branch1_2;
	private final ModelPart branch1_3;
	private final ModelPart branch1_hook;
	private final ModelPart twig1_1_1;
	private final ModelPart twig1_0_1;
	private final ModelPart branch2_1;
	private final ModelPart branch2_2;
	private final ModelPart branch2_3;
	private final ModelPart branch2_hook;
	private final ModelPart twig2_1_1;
	private final ModelPart twig2_0_1;
	private final ModelPart branch3_1;
	private final ModelPart branch3_2;
	private final ModelPart branch3_3;
	private final ModelPart branch3_hook;
	private final ModelPart twig3_1_1;
	private final ModelPart twig3_0_1;
	private final ModelPart branch4_1;
	private final ModelPart branch4_2;
	private final ModelPart branch4_3;
	private final ModelPart branch4_hook;
	private final ModelPart twig4_1_1;
	private final ModelPart twig4_0_1;
	private final ModelPart branch5_1;
	private final ModelPart branch5_2;
	private final ModelPart branch5_3;
	private final ModelPart branch5_hook;
	private final ModelPart twig5_1_1;
	private final ModelPart twig5_0_1;
	private final ModelPart feeler0_1;
	private final ModelPart feeler0_2;
	private final ModelPart feeler0_3;
	private final ModelPart feeler0_hook;
	private final ModelPart feeler1_1;
	private final ModelPart feeler1_2;
	private final ModelPart feeler1_3;
	private final ModelPart feeler1_hook;
	private final ModelPart feeler2_1;
	private final ModelPart feeler2_2;
	private final ModelPart feeler2_3;
	private final ModelPart feeler2_hook;
	private final ModelPart mass_spike0_1;
	private final ModelPart mass_spike1_1;
	private final ModelPart mass_spike2_1;
	private final ModelPart mass_spike3_1;
	private final ModelPart mass_spike4_1;
	private final ModelPart mass_spike5_1;
	private final ModelPart face0;
	private final ModelPart face0_jaw;
	private final ModelPart face1;
	private final ModelPart face2;
	private final ModelPart face3;
	private final ModelPart face4;
	private final ModelPart skull0;
	private final ModelPart skull1;
	private final ModelPart skull2;
	private final ModelPart skull3;
	private final ModelPart skull4;

	public MutantTumorColonyModel(ModelPart root) {
		this.root = root;
		this.base = root.getChild("base");
		this.root0_1 = this.base.getChild("root0_1");
		this.root0_2 = this.root0_1.getChild("root0_2");
		this.root0_3 = this.root0_2.getChild("root0_3");
		this.root1_1 = this.base.getChild("root1_1");
		this.root1_2 = this.root1_1.getChild("root1_2");
		this.root1_3 = this.root1_2.getChild("root1_3");
		this.root2_1 = this.base.getChild("root2_1");
		this.root2_2 = this.root2_1.getChild("root2_2");
		this.root2_3 = this.root2_2.getChild("root2_3");
		this.root3_1 = this.base.getChild("root3_1");
		this.root3_2 = this.root3_1.getChild("root3_2");
		this.root3_3 = this.root3_2.getChild("root3_3");
		this.root4_1 = this.base.getChild("root4_1");
		this.root4_2 = this.root4_1.getChild("root4_2");
		this.root4_3 = this.root4_2.getChild("root4_3");
		this.root5_1 = this.base.getChild("root5_1");
		this.root5_2 = this.root5_1.getChild("root5_2");
		this.root5_3 = this.root5_2.getChild("root5_3");
		this.root6_1 = this.base.getChild("root6_1");
		this.root6_2 = this.root6_1.getChild("root6_2");
		this.root6_3 = this.root6_2.getChild("root6_3");
		this.mass = this.base.getChild("mass");
		this.pod0 = this.mass.getChild("pod0");
		this.pod1 = this.mass.getChild("pod1");
		this.pod2 = this.mass.getChild("pod2");
		this.crown = this.mass.getChild("crown");
		this.rib0_1 = this.crown.getChild("rib0_1");
		this.rib0_2 = this.rib0_1.getChild("rib0_2");
		this.rib1_1 = this.crown.getChild("rib1_1");
		this.rib1_2 = this.rib1_1.getChild("rib1_2");
		this.rib2_1 = this.crown.getChild("rib2_1");
		this.rib2_2 = this.rib2_1.getChild("rib2_2");
		this.rib3_1 = this.crown.getChild("rib3_1");
		this.rib3_2 = this.rib3_1.getChild("rib3_2");
		this.rib4_1 = this.crown.getChild("rib4_1");
		this.rib4_2 = this.rib4_1.getChild("rib4_2");
		this.rib5_1 = this.crown.getChild("rib5_1");
		this.rib5_2 = this.rib5_1.getChild("rib5_2");
		this.rib6_1 = this.crown.getChild("rib6_1");
		this.rib6_2 = this.rib6_1.getChild("rib6_2");
		this.rib7_1 = this.crown.getChild("rib7_1");
		this.rib7_2 = this.rib7_1.getChild("rib7_2");
		this.rib8_1 = this.crown.getChild("rib8_1");
		this.rib8_2 = this.rib8_1.getChild("rib8_2");
		this.bark0_1 = this.mass.getChild("bark0_1");
		this.bark0_2 = this.bark0_1.getChild("bark0_2");
		this.bark0_3 = this.bark0_2.getChild("bark0_3");
		this.bark1_1 = this.mass.getChild("bark1_1");
		this.bark1_2 = this.bark1_1.getChild("bark1_2");
		this.bark1_3 = this.bark1_2.getChild("bark1_3");
		this.bark2_1 = this.mass.getChild("bark2_1");
		this.bark2_2 = this.bark2_1.getChild("bark2_2");
		this.bark2_3 = this.bark2_2.getChild("bark2_3");
		this.bark3_1 = this.mass.getChild("bark3_1");
		this.bark3_2 = this.bark3_1.getChild("bark3_2");
		this.bark3_3 = this.bark3_2.getChild("bark3_3");
		this.bark4_1 = this.mass.getChild("bark4_1");
		this.bark4_2 = this.bark4_1.getChild("bark4_2");
		this.bark4_3 = this.bark4_2.getChild("bark4_3");
		this.bark5_1 = this.mass.getChild("bark5_1");
		this.bark5_2 = this.bark5_1.getChild("bark5_2");
		this.bark5_3 = this.bark5_2.getChild("bark5_3");
		this.branch0_1 = this.mass.getChild("branch0_1");
		this.branch0_2 = this.branch0_1.getChild("branch0_2");
		this.branch0_3 = this.branch0_2.getChild("branch0_3");
		this.branch0_hook = this.branch0_3.getChild("branch0_hook");
		this.twig0_1_1 = this.branch0_2.getChild("twig0_1_1");
		this.twig0_0_1 = this.branch0_1.getChild("twig0_0_1");
		this.branch1_1 = this.mass.getChild("branch1_1");
		this.branch1_2 = this.branch1_1.getChild("branch1_2");
		this.branch1_3 = this.branch1_2.getChild("branch1_3");
		this.branch1_hook = this.branch1_3.getChild("branch1_hook");
		this.twig1_1_1 = this.branch1_2.getChild("twig1_1_1");
		this.twig1_0_1 = this.branch1_1.getChild("twig1_0_1");
		this.branch2_1 = this.mass.getChild("branch2_1");
		this.branch2_2 = this.branch2_1.getChild("branch2_2");
		this.branch2_3 = this.branch2_2.getChild("branch2_3");
		this.branch2_hook = this.branch2_3.getChild("branch2_hook");
		this.twig2_1_1 = this.branch2_2.getChild("twig2_1_1");
		this.twig2_0_1 = this.branch2_1.getChild("twig2_0_1");
		this.branch3_1 = this.mass.getChild("branch3_1");
		this.branch3_2 = this.branch3_1.getChild("branch3_2");
		this.branch3_3 = this.branch3_2.getChild("branch3_3");
		this.branch3_hook = this.branch3_3.getChild("branch3_hook");
		this.twig3_1_1 = this.branch3_2.getChild("twig3_1_1");
		this.twig3_0_1 = this.branch3_1.getChild("twig3_0_1");
		this.branch4_1 = this.mass.getChild("branch4_1");
		this.branch4_2 = this.branch4_1.getChild("branch4_2");
		this.branch4_3 = this.branch4_2.getChild("branch4_3");
		this.branch4_hook = this.branch4_3.getChild("branch4_hook");
		this.twig4_1_1 = this.branch4_2.getChild("twig4_1_1");
		this.twig4_0_1 = this.branch4_1.getChild("twig4_0_1");
		this.branch5_1 = this.mass.getChild("branch5_1");
		this.branch5_2 = this.branch5_1.getChild("branch5_2");
		this.branch5_3 = this.branch5_2.getChild("branch5_3");
		this.branch5_hook = this.branch5_3.getChild("branch5_hook");
		this.twig5_1_1 = this.branch5_2.getChild("twig5_1_1");
		this.twig5_0_1 = this.branch5_1.getChild("twig5_0_1");
		this.feeler0_1 = this.mass.getChild("feeler0_1");
		this.feeler0_2 = this.feeler0_1.getChild("feeler0_2");
		this.feeler0_3 = this.feeler0_2.getChild("feeler0_3");
		this.feeler0_hook = this.feeler0_3.getChild("feeler0_hook");
		this.feeler1_1 = this.mass.getChild("feeler1_1");
		this.feeler1_2 = this.feeler1_1.getChild("feeler1_2");
		this.feeler1_3 = this.feeler1_2.getChild("feeler1_3");
		this.feeler1_hook = this.feeler1_3.getChild("feeler1_hook");
		this.feeler2_1 = this.mass.getChild("feeler2_1");
		this.feeler2_2 = this.feeler2_1.getChild("feeler2_2");
		this.feeler2_3 = this.feeler2_2.getChild("feeler2_3");
		this.feeler2_hook = this.feeler2_3.getChild("feeler2_hook");
		this.mass_spike0_1 = this.mass.getChild("mass_spike0_1");
		this.mass_spike1_1 = this.mass.getChild("mass_spike1_1");
		this.mass_spike2_1 = this.mass.getChild("mass_spike2_1");
		this.mass_spike3_1 = this.mass.getChild("mass_spike3_1");
		this.mass_spike4_1 = this.mass.getChild("mass_spike4_1");
		this.mass_spike5_1 = this.mass.getChild("mass_spike5_1");
		this.face0 = this.mass.getChild("face0");
		this.face0_jaw = this.face0.getChild("face0_jaw");
		this.face1 = this.mass.getChild("face1");
		this.face2 = this.mass.getChild("face2");
		this.face3 = this.mass.getChild("face3");
		this.face4 = this.mass.getChild("face4");
		this.skull0 = this.mass.getChild("skull0");
		this.skull1 = this.mass.getChild("skull1");
		this.skull2 = this.mass.getChild("skull2");
		this.skull3 = this.mass.getChild("skull3");
		this.skull4 = this.mass.getChild("skull4");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition base = partdefinition.addOrReplaceChild("base", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-14F, -2F, -13F, 28F, 2F, 26F, new CubeDeformation(0F))
				.texOffs(0, 148).addBox(7F, -1F, 3F, 10F, 1F, 10F, new CubeDeformation(0F))
				.texOffs(40, 148).addBox(-16F, -1F, -14F, 10F, 1F, 10F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
		PartDefinition root0_1 = base.addOrReplaceChild("root0_1", CubeListBuilder.create()
				.texOffs(76, 159).addBox(-2.5F, -2.5F, 0F, 5F, 5F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-8.8033F, -8F, 1.8712F, -0.5191F, -1.3614F, 0F));
		PartDefinition root0_2 = root0_1.addOrReplaceChild("root0_2", CubeListBuilder.create()
				.texOffs(434, 122).addBox(-2F, -2F, 0F, 4F, 4F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.0311F, 0.1386F, 0F, 0F));
		PartDefinition root0_3 = root0_2.addOrReplaceChild("root0_3", CubeListBuilder.create()
				.texOffs(0, 169).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 8.0777F, 0.1075F, 0F, 0F));
		PartDefinition root1_1 = base.addOrReplaceChild("root1_1", CubeListBuilder.create()
				.texOffs(312, 148).addBox(-2.5F, -2.5F, 0F, 5F, 5F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-4.0859F, -8F, 8.0191F, -0.3805F, -0.4712F, 0F));
		PartDefinition root1_2 = root1_1.addOrReplaceChild("root1_2", CubeListBuilder.create()
				.texOffs(28, 122).addBox(-2F, -2F, 0F, 4F, 4F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.3852F, 0.0375F, 0F, 0F));
		PartDefinition root1_3 = root1_2.addOrReplaceChild("root1_3", CubeListBuilder.create()
				.texOffs(94, 159).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 8.9196F, 0.098F, 0F, 0F));
		PartDefinition root2_1 = base.addOrReplaceChild("root2_1", CubeListBuilder.create()
				.texOffs(458, 122).addBox(-2.5F, -2.5F, 0F, 5F, 5F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3.6606F, -8F, 8.2219F, -0.2985F, 0.4189F, 0F));
		PartDefinition root2_2 = root2_1.addOrReplaceChild("root2_2", CubeListBuilder.create()
				.texOffs(422, 92).addBox(-2F, -2F, 0F, 4F, 4F, 10F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.8007F, -0.0135F, 0F, 0F));
		PartDefinition root2_3 = root2_2.addOrReplaceChild("root2_3", CubeListBuilder.create()
				.texOffs(112, 159).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 9.7719F, 0.09F, 0F, 0F));
		PartDefinition root3_1 = base.addOrReplaceChild("root3_1", CubeListBuilder.create()
				.texOffs(130, 159).addBox(-2.5F, -2.5F, 0F, 5F, 5F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(8.6933F, -8F, 2.3294F, -0.5191F, 1.309F, 0F));
		PartDefinition root3_2 = root3_1.addOrReplaceChild("root3_2", CubeListBuilder.create()
				.texOffs(482, 122).addBox(-2F, -2F, 0F, 4F, 4F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.0311F, 0.1386F, 0F, 0F));
		PartDefinition root3_3 = root3_2.addOrReplaceChild("root3_3", CubeListBuilder.create()
				.texOffs(16, 169).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 8.0777F, 0.1075F, 0F, 0F));
		PartDefinition root4_1 = base.addOrReplaceChild("root4_1", CubeListBuilder.create()
				.texOffs(332, 148).addBox(-2.5F, -2.5F, 0F, 5F, 5F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(7.2812F, -8F, -5.2901F, 2.7611F, 0.9425F, 3.1416F));
		PartDefinition root4_2 = root4_1.addOrReplaceChild("root4_2", CubeListBuilder.create()
				.texOffs(54, 122).addBox(-2F, -2F, 0F, 4F, 4F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.3852F, 0.0375F, 0F, 0F));
		PartDefinition root4_3 = root4_2.addOrReplaceChild("root4_3", CubeListBuilder.create()
				.texOffs(148, 159).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 8.9196F, 0.098F, 0F, 0F));
		PartDefinition root5_1 = base.addOrReplaceChild("root5_1", CubeListBuilder.create()
				.texOffs(0, 136).addBox(-2.5F, -2.5F, 0F, 5F, 5F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0.471F, -8F, -8.9877F, 2.8431F, 0.0524F, 3.1416F));
		PartDefinition root5_2 = root5_1.addOrReplaceChild("root5_2", CubeListBuilder.create()
				.texOffs(450, 92).addBox(-2F, -2F, 0F, 4F, 4F, 10F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.8007F, -0.0135F, 0F, 0F));
		PartDefinition root5_3 = root5_2.addOrReplaceChild("root5_3", CubeListBuilder.create()
				.texOffs(166, 159).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 9.7719F, 0.09F, 0F, 0F));
		PartDefinition root6_1 = base.addOrReplaceChild("root6_1", CubeListBuilder.create()
				.texOffs(184, 159).addBox(-2.5F, -2.5F, 0F, 5F, 5F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-6.6883F, -8F, -6.0222F, 2.6224F, -0.8378F, 3.1416F));
		PartDefinition root6_2 = root6_1.addOrReplaceChild("root6_2", CubeListBuilder.create()
				.texOffs(24, 136).addBox(-2F, -2F, 0F, 4F, 4F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.0311F, 0.1386F, 0F, 0F));
		PartDefinition root6_3 = root6_2.addOrReplaceChild("root6_3", CubeListBuilder.create()
				.texOffs(32, 169).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 8.0777F, 0.1075F, 0F, 0F));
		PartDefinition mass = base.addOrReplaceChild("mass", CubeListBuilder.create()
				.texOffs(80, 122).addBox(-6F, 0F, -4.5F, 12F, 2F, 11F, new CubeDeformation(0F))
				.texOffs(116, 52).addBox(-9.5F, -2F, -7.5F, 19F, 2F, 17F, new CubeDeformation(0F))
				.texOffs(96, 28).addBox(-11F, -4F, -9F, 22F, 2F, 20F, new CubeDeformation(0F))
				.texOffs(108, 0).addBox(-12F, -6F, -10F, 24F, 2F, 22F, new CubeDeformation(0F))
				.texOffs(200, 0).addBox(-12F, -8F, -10F, 24F, 2F, 22F, new CubeDeformation(0F))
				.texOffs(180, 28).addBox(-11F, -10F, -9F, 22F, 2F, 20F, new CubeDeformation(0F))
				.texOffs(188, 52).addBox(-9.5F, -12F, -7.5F, 19F, 2F, 17F, new CubeDeformation(0F))
				.texOffs(126, 122).addBox(-6F, -14F, -4.5F, 12F, 2F, 11F, new CubeDeformation(0F))
				.texOffs(352, 148).addBox(-3.5F, -13F, -3F, 9F, 2F, 8F, new CubeDeformation(0F))
				.texOffs(0, 108).addBox(-6F, -15F, -5F, 14F, 2F, 12F, new CubeDeformation(0F))
				.texOffs(68, 74).addBox(-7.5F, -17F, -6.5F, 17F, 2F, 15F, new CubeDeformation(0F))
				.texOffs(298, 52).addBox(-8F, -19F, -7F, 18F, 2F, 16F, new CubeDeformation(0F))
				.texOffs(366, 52).addBox(-8F, -21F, -7F, 18F, 2F, 16F, new CubeDeformation(0F))
				.texOffs(132, 74).addBox(-7.5F, -23F, -6.5F, 17F, 2F, 15F, new CubeDeformation(0F))
				.texOffs(52, 108).addBox(-6F, -25F, -5F, 14F, 2F, 12F, new CubeDeformation(0F))
				.texOffs(386, 148).addBox(-3.5F, -27F, -3F, 9F, 2F, 8F, new CubeDeformation(0F))
				.texOffs(202, 159).addBox(-5F, -26F, -3.5F, 8F, 2F, 7F, new CubeDeformation(0F))
				.texOffs(172, 122).addBox(-7F, -28F, -5.5F, 12F, 2F, 11F, new CubeDeformation(0F))
				.texOffs(68, 92).addBox(-8.5F, -30F, -6.5F, 15F, 2F, 13F, new CubeDeformation(0F))
				.texOffs(230, 74).addBox(-9F, -32F, -7F, 16F, 2F, 14F, new CubeDeformation(0F))
				.texOffs(290, 74).addBox(-9F, -34F, -7F, 16F, 2F, 14F, new CubeDeformation(0F))
				.texOffs(124, 92).addBox(-8.5F, -36F, -6.5F, 15F, 2F, 13F, new CubeDeformation(0F))
				.texOffs(218, 122).addBox(-7F, -38F, -5.5F, 12F, 2F, 11F, new CubeDeformation(0F))
				.texOffs(232, 159).addBox(-5F, -40F, -3.5F, 8F, 2F, 7F, new CubeDeformation(0F))
				.texOffs(262, 159).addBox(-4F, -40F, -2.5F, 8F, 2F, 7F, new CubeDeformation(0F))
				.texOffs(264, 122).addBox(-6F, -42F, -4.5F, 12F, 2F, 11F, new CubeDeformation(0F))
				.texOffs(180, 92).addBox(-7F, -44F, -5.5F, 14F, 2F, 13F, new CubeDeformation(0F))
				.texOffs(350, 74).addBox(-7.5F, -46F, -6F, 15F, 2F, 14F, new CubeDeformation(0F))
				.texOffs(234, 92).addBox(-7F, -48F, -5.5F, 14F, 2F, 13F, new CubeDeformation(0F))
				.texOffs(310, 122).addBox(-6F, -50F, -4.5F, 12F, 2F, 11F, new CubeDeformation(0F))
				.texOffs(292, 159).addBox(-4F, -52F, -2.5F, 8F, 2F, 7F, new CubeDeformation(0F))
				.texOffs(322, 159).addBox(-5F, -52F, -3.5F, 8F, 2F, 7F, new CubeDeformation(0F))
				.texOffs(48, 136).addBox(-7F, -54F, -5F, 12F, 2F, 10F, new CubeDeformation(0F))
				.texOffs(104, 108).addBox(-8F, -56F, -6F, 14F, 2F, 12F, new CubeDeformation(0F))
				.texOffs(156, 108).addBox(-8F, -58F, -6F, 14F, 2F, 12F, new CubeDeformation(0F))
				.texOffs(92, 136).addBox(-7F, -60F, -5F, 12F, 2F, 10F, new CubeDeformation(0F))
				.texOffs(352, 159).addBox(-5F, -62F, -3.5F, 8F, 2F, 7F, new CubeDeformation(0F))
				.texOffs(48, 169).addBox(-11.5F, -8F, 3F, 7F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(80, 148).addBox(-13F, -10F, 1.5F, 10F, 2F, 9F, new CubeDeformation(0F))
				.texOffs(136, 136).addBox(-14F, -12F, 1F, 12F, 2F, 10F, new CubeDeformation(0F))
				.texOffs(180, 136).addBox(-14F, -14F, 1F, 12F, 2F, 10F, new CubeDeformation(0F))
				.texOffs(118, 148).addBox(-13F, -16F, 1.5F, 10F, 2F, 9F, new CubeDeformation(0F))
				.texOffs(74, 169).addBox(-11.5F, -18F, 3F, 7F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(100, 169).addBox(6F, -21F, -7F, 6F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(156, 148).addBox(4.5F, -23F, -8.5F, 9F, 2F, 9F, new CubeDeformation(0F))
				.texOffs(224, 136).addBox(4F, -25F, -9F, 10F, 2F, 10F, new CubeDeformation(0F))
				.texOffs(264, 136).addBox(4F, -27F, -9F, 10F, 2F, 10F, new CubeDeformation(0F))
				.texOffs(192, 148).addBox(4.5F, -29F, -8.5F, 9F, 2F, 9F, new CubeDeformation(0F))
				.texOffs(124, 169).addBox(6F, -31F, -7F, 6F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(474, 177).addBox(-9.5F, -36F, 1.5F, 5F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(382, 159).addBox(-10.5F, -38F, 0.5F, 7F, 2F, 7F, new CubeDeformation(0F))
				.texOffs(420, 148).addBox(-11F, -40F, 0F, 8F, 2F, 8F, new CubeDeformation(0F))
				.texOffs(410, 159).addBox(-10.5F, -42F, 0.5F, 7F, 2F, 7F, new CubeDeformation(0F))
				.texOffs(0, 185).addBox(-9.5F, -44F, 1.5F, 5F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(314, 185).addBox(3F, -48F, -5F, 4F, 2F, 4F, new CubeDeformation(0F))
				.texOffs(148, 169).addBox(2F, -50F, -6F, 6F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(172, 169).addBox(2F, -52F, -6F, 6F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(330, 185).addBox(3F, -54F, -5F, 4F, 2F, 4F, new CubeDeformation(0F))
				.texOffs(346, 185).addBox(-7F, -59F, 1F, 4F, 2F, 4F, new CubeDeformation(0F))
				.texOffs(196, 169).addBox(-8F, -61F, 0F, 6F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(362, 185).addBox(-7F, -63F, 1F, 4F, 2F, 4F, new CubeDeformation(0F))
				.texOffs(96, 198).addBox(6.5F, -29F, -7.5F, 3F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(316, 192).addBox(6F, -30F, -8F, 4F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(332, 192).addBox(6F, -31F, -8F, 4F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(108, 198).addBox(6.5F, -32F, -7.5F, 3F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(120, 198).addBox(-11.5F, -19F, -5.5F, 3F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(348, 192).addBox(-12F, -20F, -6F, 4F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(364, 192).addBox(-12F, -21F, -6F, 4F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(132, 198).addBox(-11.5F, -22F, -5.5F, 3F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(144, 198).addBox(-5.5F, -15F, -12.5F, 3F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(380, 192).addBox(-6F, -16F, -13F, 4F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(396, 192).addBox(-6F, -17F, -13F, 4F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(156, 198).addBox(-5.5F, -18F, -12.5F, 3F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(168, 198).addBox(-6.5F, -49F, 2.5F, 3F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(412, 192).addBox(-7F, -50F, 2F, 4F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(428, 192).addBox(-7F, -51F, 2F, 4F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(180, 198).addBox(-6.5F, -52F, 2.5F, 3F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(192, 198).addBox(2.5F, -57F, -6.5F, 3F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(444, 192).addBox(2F, -58F, -7F, 4F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(460, 192).addBox(2F, -59F, -7F, 4F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(204, 198).addBox(2.5F, -60F, -6.5F, 3F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -2F, 0F, 0F, 0F, 0F));
		PartDefinition pod0 = mass.addOrReplaceChild("pod0", CubeListBuilder.create()
				.texOffs(378, 185).addBox(-2.5F, 3F, -2F, 5F, 2F, 4F, new CubeDeformation(0F))
				.texOffs(20, 185).addBox(-3.5F, 1F, -2.5F, 7F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(220, 169).addBox(-4F, -1F, -3F, 8F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(44, 185).addBox(-3.5F, -3F, -2.5F, 7F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(396, 185).addBox(-2.5F, -5F, -2F, 5F, 2F, 4F, new CubeDeformation(0F))
				.texOffs(476, 192).addBox(-1.6F, 4F, -1.8F, 4F, 2F, 3F, new CubeDeformation(0F))
				.texOffs(508, 198).addBox(1.5F, 2F, -3.8F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(0, 203).addBox(-2.5F, 2F, -3.8F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(4, 203).addBox(1.5F, 0.5F, -3.8F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(8, 203).addBox(-2.5F, 0.5F, -3.8F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(12, 203).addBox(1.5F, -1F, -3.8F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(16, 203).addBox(-2.5F, -1F, -3.8F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(20, 203).addBox(1.5F, -2.5F, -3.8F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(24, 203).addBox(-2.5F, -2.5F, -3.8F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3F, -9F, -12F, 0F, 0F, 0F));
		PartDefinition pod1 = mass.addOrReplaceChild("pod1", CubeListBuilder.create()
				.texOffs(414, 185).addBox(-2F, 2F, -2F, 4F, 2F, 4F, new CubeDeformation(0F))
				.texOffs(248, 169).addBox(-3F, 0F, -3F, 6F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(272, 169).addBox(-3F, -2F, -3F, 6F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(430, 185).addBox(-2F, -4F, -2F, 4F, 2F, 4F, new CubeDeformation(0F))
				.texOffs(490, 192).addBox(-1.2F, 3F, -1.8F, 3F, 2F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-12F, -7F, 3F, 0F, 0F, 0F));
		PartDefinition pod2 = mass.addOrReplaceChild("pod2", CubeListBuilder.create()
				.texOffs(446, 185).addBox(-2F, 2F, -2F, 4F, 2F, 4F, new CubeDeformation(0F))
				.texOffs(296, 169).addBox(-3F, 0F, -3F, 6F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(320, 169).addBox(-3F, -2F, -3F, 6F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(462, 185).addBox(-2F, -4F, -2F, 4F, 2F, 4F, new CubeDeformation(0F))
				.texOffs(0, 198).addBox(-1.2F, 3F, -1.8F, 3F, 2F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-2F, -38F, 8F, 0F, 0F, 0F));
		PartDefinition crown = mass.addOrReplaceChild("crown", CubeListBuilder.create()
				.texOffs(434, 52).addBox(-8F, 0F, -8F, 16F, 2F, 16F, new CubeDeformation(0F))
				.texOffs(288, 92).addBox(-6.5F, 5F, -6.5F, 13F, 2F, 13F, new CubeDeformation(0F))
				.texOffs(44, 52).addBox(-9F, 3F, -9F, 18F, 2F, 18F, new CubeDeformation(0F))
				.texOffs(340, 92).addBox(-6.5F, 1F, -6.5F, 13F, 2F, 13F, new CubeDeformation(0F))
				.texOffs(478, 185).addBox(-11.4075F, -1.5F, -0.6779F, 4F, 2F, 4F, new CubeDeformation(0F))
				.texOffs(344, 169).addBox(-12.4075F, -3.5F, -1.6779F, 6F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(68, 185).addBox(-11.9075F, -5.5F, -1.1779F, 5F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(390, 198).addBox(-9.9075F, -7.5F, 0.8221F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(494, 185).addBox(-9.7653F, -2F, 5.016F, 5F, 2F, 4F, new CubeDeformation(0F))
				.texOffs(368, 169).addBox(-10.7653F, -4F, 4.016F, 7F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(394, 169).addBox(-10.7653F, -6F, 4.016F, 7F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(0, 192).addBox(-9.7653F, -8F, 5.016F, 5F, 2F, 4F, new CubeDeformation(0F))
				.texOffs(18, 192).addBox(-3.858F, -0.5F, 8.5374F, 4F, 2F, 4F, new CubeDeformation(0F))
				.texOffs(420, 169).addBox(-4.858F, -2.5F, 7.5374F, 6F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(444, 169).addBox(-4.858F, -4.5F, 7.5374F, 6F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(88, 185).addBox(-4.358F, -6.5F, 8.0374F, 5F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(34, 192).addBox(1.6645F, -2.5F, 6.5385F, 5F, 2F, 4F, new CubeDeformation(0F))
				.texOffs(468, 169).addBox(0.6645F, -4.5F, 5.5385F, 7F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(108, 185).addBox(1.1645F, -6.5F, 6.0385F, 6F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(394, 198).addBox(3.6645F, -8.5F, 8.0385F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(52, 192).addBox(6.9178F, -1F, 2.7417F, 4F, 2F, 4F, new CubeDeformation(0F))
				.texOffs(0, 177).addBox(5.9178F, -3F, 1.7417F, 6F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(24, 177).addBox(5.9178F, -5F, 1.7417F, 6F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(68, 192).addBox(6.9178F, -7F, 2.7417F, 4F, 2F, 4F, new CubeDeformation(0F))
				.texOffs(84, 192).addBox(8.5959F, -1.5F, -3.4892F, 4F, 2F, 4F, new CubeDeformation(0F))
				.texOffs(48, 177).addBox(7.0959F, -3.5F, -4.4892F, 7F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(74, 177).addBox(7.0959F, -5.5F, -4.4892F, 7F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(130, 185).addBox(7.5959F, -7.5F, -3.9892F, 6F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(100, 192).addBox(4.8337F, -1.5F, -8.5993F, 4F, 2F, 4F, new CubeDeformation(0F))
				.texOffs(100, 177).addBox(3.8337F, -3.5F, -9.5993F, 6F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(152, 185).addBox(4.3337F, -5.5F, -9.0993F, 5F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(398, 198).addBox(6.3337F, -7.5F, -7.0993F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(116, 192).addBox(-0.7462F, -2F, -11.9466F, 5F, 2F, 4F, new CubeDeformation(0F))
				.texOffs(124, 177).addBox(-1.7462F, -4F, -12.9466F, 7F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(150, 177).addBox(-1.7462F, -6F, -12.9466F, 7F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(134, 192).addBox(-0.7462F, -8F, -11.9466F, 5F, 2F, 4F, new CubeDeformation(0F))
				.texOffs(152, 192).addBox(-6.6906F, -0.5F, -11.6171F, 4F, 2F, 4F, new CubeDeformation(0F))
				.texOffs(176, 177).addBox(-7.6906F, -2.5F, -12.6171F, 6F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(200, 177).addBox(-7.6906F, -4.5F, -12.6171F, 6F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(172, 185).addBox(-7.1906F, -6.5F, -12.1171F, 5F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(168, 192).addBox(-10.888F, -2.5F, -6.46F, 5F, 2F, 4F, new CubeDeformation(0F))
				.texOffs(224, 177).addBox(-11.888F, -4.5F, -7.46F, 7F, 2F, 6F, new CubeDeformation(0F))
				.texOffs(192, 185).addBox(-11.388F, -6.5F, -6.96F, 6F, 2F, 5F, new CubeDeformation(0F))
				.texOffs(402, 198).addBox(-8.888F, -8.5F, -4.96F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(406, 198).addBox(-7.3F, -6.5F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(410, 198).addBox(-6.389F, -7.5F, 2.9F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(414, 198).addBox(-3.9F, -6.5F, 5.389F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(418, 198).addBox(-0.5F, -7.5F, 6.3F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(422, 198).addBox(2.9F, -6.5F, 5.389F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(426, 198).addBox(5.389F, -7.5F, 2.9F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(430, 198).addBox(6.3F, -6.5F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(434, 198).addBox(5.389F, -7.5F, -3.9F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(438, 198).addBox(2.9F, -6.5F, -6.389F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(442, 198).addBox(-0.5F, -7.5F, -7.3F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(446, 198).addBox(-3.9F, -6.5F, -6.389F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(450, 198).addBox(-6.389F, -7.5F, -3.9F, 1F, 2F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-1F, -61F, 0F, 0F, 0F, 0F));
		PartDefinition rib0_1 = crown.addOrReplaceChild("rib0_1", CubeListBuilder.create()
				.texOffs(186, 192).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-9.3969F, -7F, 3.4202F, 0.9828F, -1.2217F, 0F));
		PartDefinition rib0_2 = rib0_1.addOrReplaceChild("rib0_2", CubeListBuilder.create()
				.texOffs(216, 198).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.6056F, -0.1974F, 0F, 0F));
		PartDefinition rib1_1 = crown.addOrReplaceChild("rib1_1", CubeListBuilder.create()
				.texOffs(214, 185).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-5F, -7F, 8.6603F, 1.1903F, -0.5236F, 0F));
		PartDefinition rib1_2 = rib1_1.addOrReplaceChild("rib1_2", CubeListBuilder.create()
				.texOffs(454, 198).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.3852F, -0.7266F, 0F, 0F));
		PartDefinition rib2_1 = crown.addOrReplaceChild("rib2_1", CubeListBuilder.create()
				.texOffs(198, 192).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.7365F, -7F, 9.8481F, 0.9828F, 0.1745F, 0F));
		PartDefinition rib2_2 = rib2_1.addOrReplaceChild("rib2_2", CubeListBuilder.create()
				.texOffs(12, 198).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.6056F, 0.1244F, 0F, 0F));
		PartDefinition rib3_1 = crown.addOrReplaceChild("rib3_1", CubeListBuilder.create()
				.texOffs(228, 185).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(7.6604F, -7F, 6.4279F, 1.1903F, 0.8727F, 0F));
		PartDefinition rib3_2 = rib3_1.addOrReplaceChild("rib3_2", CubeListBuilder.create()
				.texOffs(460, 198).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.3852F, -1.1903F, 0F, 0F));
		PartDefinition rib4_1 = crown.addOrReplaceChild("rib4_1", CubeListBuilder.create()
				.texOffs(210, 192).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(10F, -7F, 0F, 0.9828F, 1.5708F, 0F));
		PartDefinition rib4_2 = rib4_1.addOrReplaceChild("rib4_2", CubeListBuilder.create()
				.texOffs(22, 198).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.6056F, 0F, 0F, 0F));
		PartDefinition rib5_1 = crown.addOrReplaceChild("rib5_1", CubeListBuilder.create()
				.texOffs(242, 185).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(7.6604F, -7F, -6.4279F, -1.9513F, 0.8727F, 3.1416F));
		PartDefinition rib5_2 = rib5_1.addOrReplaceChild("rib5_2", CubeListBuilder.create()
				.texOffs(224, 198).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.3852F, -0.4049F, 0F, 0F));
		PartDefinition rib6_1 = crown.addOrReplaceChild("rib6_1", CubeListBuilder.create()
				.texOffs(222, 192).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.7365F, -7F, -9.8481F, -2.1588F, 0.1745F, 3.1416F));
		PartDefinition rib6_2 = rib6_1.addOrReplaceChild("rib6_2", CubeListBuilder.create()
				.texOffs(232, 198).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.6056F, -0.1974F, 0F, 0F));
		PartDefinition rib7_1 = crown.addOrReplaceChild("rib7_1", CubeListBuilder.create()
				.texOffs(256, 185).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-5F, -7F, -8.6603F, -1.9513F, -0.5236F, 3.1416F));
		PartDefinition rib7_2 = rib7_1.addOrReplaceChild("rib7_2", CubeListBuilder.create()
				.texOffs(466, 198).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.3852F, -0.7266F, 0F, 0F));
		PartDefinition rib8_1 = crown.addOrReplaceChild("rib8_1", CubeListBuilder.create()
				.texOffs(234, 192).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-9.3969F, -7F, -3.4202F, -2.1588F, -1.2217F, 3.1416F));
		PartDefinition rib8_2 = rib8_1.addOrReplaceChild("rib8_2", CubeListBuilder.create()
				.texOffs(32, 198).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 3.6056F, 0.1244F, 0F, 0F));
		PartDefinition bark0_1 = mass.addOrReplaceChild("bark0_1", CubeListBuilder.create()
				.texOffs(292, 0).addBox(-1F, -1F, 0F, 2F, 2F, 22F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-9.9694F, -2F, 4.2262F, -1.6944F, 1.1906F, 3.1416F));
		PartDefinition bark0_2 = bark0_1.addOrReplaceChild("bark0_2", CubeListBuilder.create()
				.texOffs(264, 28).addBox(-1F, -1F, 0F, 2F, 2F, 20F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 22.1691F, 0.0934F, 0.0069F, -0.0557F));
		PartDefinition bark0_3 = bark0_2.addOrReplaceChild("bark0_3", CubeListBuilder.create()
				.texOffs(208, 108).addBox(-1F, -1F, 0F, 2F, 2F, 12F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 20.009F, -0.02F, 0F, 0F));
		PartDefinition bark1_1 = mass.addOrReplaceChild("bark1_1", CubeListBuilder.create()
				.texOffs(340, 0).addBox(-1F, -1F, 0F, 2F, 2F, 22F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-0.9587F, -2F, 9.9619F, -1.6796F, 0.1017F, 3.1416F));
		PartDefinition bark1_2 = bark1_1.addOrReplaceChild("bark1_2", CubeListBuilder.create()
				.texOffs(308, 28).addBox(-1F, -1F, 0F, 2F, 2F, 20F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 22.1309F, 0.0788F, 0.0016F, -0.0144F));
		PartDefinition bark1_3 = bark1_2.addOrReplaceChild("bark1_3", CubeListBuilder.create()
				.texOffs(236, 108).addBox(-1F, -1F, 0F, 2F, 2F, 12F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 20.009F, -0.02F, 0F, 0F));
		PartDefinition bark2_1 = mass.addOrReplaceChild("bark2_1", CubeListBuilder.create()
				.texOffs(388, 0).addBox(-1F, -1F, 0F, 2F, 2F, 22F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(9.0107F, -2F, 5.7358F, -1.6918F, -1.0302F, 3.1416F));
		PartDefinition bark2_2 = bark2_1.addOrReplaceChild("bark2_2", CubeListBuilder.create()
				.texOffs(352, 28).addBox(-1F, -1F, 0F, 2F, 2F, 20F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 22.162F, 0.0907F, -0.0085F, 0.0698F));
		PartDefinition bark2_3 = bark2_2.addOrReplaceChild("bark2_3", CubeListBuilder.create()
				.texOffs(264, 108).addBox(-1F, -1F, 0F, 2F, 2F, 12F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 20.009F, -0.02F, 0F, 0F));
		PartDefinition bark3_1 = mass.addOrReplaceChild("bark3_1", CubeListBuilder.create()
				.texOffs(436, 0).addBox(-1F, -1F, 0F, 2F, 2F, 22F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(9.9694F, -2F, -4.2262F, 1.4472F, -1.1906F, 0F));
		PartDefinition bark3_2 = bark3_1.addOrReplaceChild("bark3_2", CubeListBuilder.create()
				.texOffs(396, 28).addBox(-1F, -1F, 0F, 2F, 2F, 20F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 22.1691F, 0.0934F, 0.0069F, -0.0557F));
		PartDefinition bark3_3 = bark3_2.addOrReplaceChild("bark3_3", CubeListBuilder.create()
				.texOffs(292, 108).addBox(-1F, -1F, 0F, 2F, 2F, 12F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 20.009F, -0.02F, 0F, 0F));
		PartDefinition bark4_1 = mass.addOrReplaceChild("bark4_1", CubeListBuilder.create()
				.texOffs(0, 28).addBox(-1F, -1F, 0F, 2F, 2F, 22F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0.9587F, -2F, -9.9619F, 1.462F, -0.1017F, 0F));
		PartDefinition bark4_2 = bark4_1.addOrReplaceChild("bark4_2", CubeListBuilder.create()
				.texOffs(440, 28).addBox(-1F, -1F, 0F, 2F, 2F, 20F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 22.1309F, 0.0788F, 0.0016F, -0.0144F));
		PartDefinition bark4_3 = bark4_2.addOrReplaceChild("bark4_3", CubeListBuilder.create()
				.texOffs(320, 108).addBox(-1F, -1F, 0F, 2F, 2F, 12F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 20.009F, -0.02F, 0F, 0F));
		PartDefinition bark5_1 = mass.addOrReplaceChild("bark5_1", CubeListBuilder.create()
				.texOffs(48, 28).addBox(-1F, -1F, 0F, 2F, 2F, 22F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-9.0107F, -2F, -5.7358F, 1.4498F, 1.0302F, 0F));
		PartDefinition bark5_2 = bark5_1.addOrReplaceChild("bark5_2", CubeListBuilder.create()
				.texOffs(0, 52).addBox(-1F, -1F, 0F, 2F, 2F, 20F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 22.162F, 0.0907F, -0.0085F, 0.0698F));
		PartDefinition bark5_3 = bark5_2.addOrReplaceChild("bark5_3", CubeListBuilder.create()
				.texOffs(348, 108).addBox(-1F, -1F, 0F, 2F, 2F, 12F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 20.009F, -0.02F, 0F, 0F));
		PartDefinition branch0_1 = mass.addOrReplaceChild("branch0_1", CubeListBuilder.create()
				.texOffs(408, 74).addBox(-2F, -2F, 0F, 4F, 4F, 12F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-7.9734F, -56F, 0.6101F, 1.0304F, -1.4835F, 0F));
		PartDefinition branch0_2 = branch0_1.addOrReplaceChild("branch0_2", CubeListBuilder.create()
				.texOffs(376, 108).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 11F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 11.6619F, -0.0476F, 0F, 0F));
		PartDefinition branch0_3 = branch0_2.addOrReplaceChild("branch0_3", CubeListBuilder.create()
				.texOffs(270, 185).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.8167F, -0.3393F, 0F, 0F));
		PartDefinition branch0_hook = branch0_3.addOrReplaceChild("branch0_hook", CubeListBuilder.create()
				.texOffs(240, 198).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(28, 203).addBox(-0.5F, 0.5F, 2.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5F, -0.6435F, 0F, 0F));
		PartDefinition twig0_1_1 = branch0_2.addOrReplaceChild("twig0_1_1", CubeListBuilder.create()
				.texOffs(250, 177).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.8167F, -0.44F, 0.5191F, -1.0297F));
		PartDefinition twig0_0_1 = branch0_1.addOrReplaceChild("twig0_0_1", CubeListBuilder.create()
				.texOffs(266, 177).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 11.6619F, -0.4676F, 0.4782F, -1.0429F));
		PartDefinition branch1_1 = mass.addOrReplaceChild("branch1_1", CubeListBuilder.create()
				.texOffs(0, 74).addBox(-2F, -2F, 0F, 4F, 4F, 14F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-3.9583F, -58F, 6.3442F, 0.945F, -0.4363F, 0F));
		PartDefinition branch1_2 = branch1_1.addOrReplaceChild("branch1_2", CubeListBuilder.create()
				.texOffs(404, 108).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 11F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 13.5721F, -0.0859F, 0F, 0F));
		PartDefinition branch1_3 = branch1_2.addOrReplaceChild("branch1_3", CubeListBuilder.create()
				.texOffs(282, 177).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.5646F, -0.1433F, 0F, 0F));
		PartDefinition branch1_hook = branch1_3.addOrReplaceChild("branch1_hook", CubeListBuilder.create()
				.texOffs(248, 198).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(32, 203).addBox(-0.5F, 0.5F, 2.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.0959F, -0.6414F, 0F, 0F));
		PartDefinition twig1_1_1 = branch1_2.addOrReplaceChild("twig1_1_1", CubeListBuilder.create()
				.texOffs(298, 177).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.5646F, -0.3616F, 0.6239F, -0.9872F));
		PartDefinition twig1_0_1 = branch1_1.addOrReplaceChild("twig1_0_1", CubeListBuilder.create()
				.texOffs(314, 177).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 13.5721F, -0.4171F, 0.5514F, -1.018F));
		PartDefinition branch2_1 = mass.addOrReplaceChild("branch2_1", CubeListBuilder.create()
				.texOffs(304, 136).addBox(-2F, -2F, 0F, 4F, 4F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(3.015F, -60F, 5.7341F, 0.7854F, 0.6109F, 0F));
		PartDefinition branch2_2 = branch2_1.addOrReplaceChild("branch2_2", CubeListBuilder.create()
				.texOffs(196, 74).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 14F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 8.4853F, 0.353F, 0F, 0F));
		PartDefinition branch2_3 = branch2_2.addOrReplaceChild("branch2_3", CubeListBuilder.create()
				.texOffs(246, 192).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 14.3178F, -1.3834F, 0F, 0F));
		PartDefinition branch2_hook = branch2_3.addOrReplaceChild("branch2_hook", CubeListBuilder.create()
				.texOffs(256, 198).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(36, 203).addBox(-0.5F, 0.5F, 2.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.1231F, -0.4701F, 0F, 0F));
		PartDefinition twig2_1_1 = branch2_2.addOrReplaceChild("twig2_1_1", CubeListBuilder.create()
				.texOffs(330, 177).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 14.3178F, -0.5262F, 0.3842F, -1.0674F));
		PartDefinition twig2_0_1 = branch2_1.addOrReplaceChild("twig2_0_1", CubeListBuilder.create()
				.texOffs(346, 177).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 8.4853F, -0.3092F, 0.6847F, -0.9553F));
		PartDefinition branch3_1 = mass.addOrReplaceChild("branch3_1", CubeListBuilder.create()
				.texOffs(260, 52).addBox(-2F, -2F, 0F, 4F, 4F, 15F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(5.9734F, -56F, -0.6101F, -2.1197F, 1.4835F, 3.1416F));
		PartDefinition branch3_2 = branch3_1.addOrReplaceChild("branch3_2", CubeListBuilder.create()
				.texOffs(328, 136).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 15.2382F, -0.3062F, 0F, 0F));
		PartDefinition branch3_3 = branch3_2.addOrReplaceChild("branch3_3", CubeListBuilder.create()
				.texOffs(452, 148).addBox(-1F, -1F, 0F, 2F, 2F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 9.1439F, 0.201F, 0F, 0F));
		PartDefinition branch3_hook = branch3_3.addOrReplaceChild("branch3_hook", CubeListBuilder.create()
				.texOffs(264, 198).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(40, 203).addBox(-0.5F, 0.5F, 2.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 7.5604F, -0.6086F, 0F, 0F));
		PartDefinition twig3_1_1 = branch3_2.addOrReplaceChild("twig3_1_1", CubeListBuilder.create()
				.texOffs(362, 177).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 9.1439F, -0.2547F, 0.7409F, -0.9197F));
		PartDefinition twig3_0_1 = branch3_1.addOrReplaceChild("twig3_0_1", CubeListBuilder.create()
				.texOffs(378, 177).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 15.2382F, -0.4628F, 0.4855F, -1.0407F));
		PartDefinition branch4_1 = mass.addOrReplaceChild("branch4_1", CubeListBuilder.create()
				.texOffs(432, 108).addBox(-2F, -2F, 0F, 4F, 4F, 10F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1.9583F, -58F, -6.3442F, -2.2143F, 0.4363F, 3.1416F));
		PartDefinition branch4_2 = branch4_1.addOrReplaceChild("branch4_2", CubeListBuilder.create()
				.texOffs(440, 74).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 13F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10F, 0.1442F, 0F, 0F));
		PartDefinition branch4_3 = branch4_2.addOrReplaceChild("branch4_3", CubeListBuilder.create()
				.texOffs(258, 192).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 12.53F, -0.8265F, 0F, 0F));
		PartDefinition branch4_hook = branch4_3.addOrReplaceChild("branch4_hook", CubeListBuilder.create()
				.texOffs(272, 198).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(44, 203).addBox(-0.5F, 0.5F, 2.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 4.1231F, -0.598F, 0F, 0F));
		PartDefinition twig4_1_1 = branch4_2.addOrReplaceChild("twig4_1_1", CubeListBuilder.create()
				.texOffs(394, 177).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 12.53F, -0.4905F, 0.4426F, -1.0531F));
		PartDefinition twig4_0_1 = branch4_1.addOrReplaceChild("twig4_0_1", CubeListBuilder.create()
				.texOffs(410, 177).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10F, -0.4061F, 0.5665F, -1.0122F));
		PartDefinition branch5_1 = mass.addOrReplaceChild("branch5_1", CubeListBuilder.create()
				.texOffs(472, 74).addBox(-2F, -2F, 0F, 4F, 4F, 12F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-5.015F, -60F, -5.7341F, -2.2943F, -0.6109F, 3.1416F));
		PartDefinition branch5_2 = branch5_1.addOrReplaceChild("branch5_2", CubeListBuilder.create()
				.texOffs(392, 92).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 12F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 12.0084F, 0.1195F, 0F, 0F));
		PartDefinition branch5_3 = branch5_2.addOrReplaceChild("branch5_3", CubeListBuilder.create()
				.texOffs(284, 185).addBox(-1F, -1F, 0F, 2F, 2F, 5F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 12.1495F, -0.5567F, 0F, 0F));
		PartDefinition branch5_hook = branch5_3.addOrReplaceChild("branch5_hook", CubeListBuilder.create()
				.texOffs(280, 198).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(48, 203).addBox(-0.5F, 0.5F, 2.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 5.016F, -0.6262F, 0F, 0F));
		PartDefinition twig5_1_1 = branch5_2.addOrReplaceChild("twig5_1_1", CubeListBuilder.create()
				.texOffs(426, 177).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 12.1495F, -0.4304F, 0.5328F, -1.0249F));
		PartDefinition twig5_0_1 = branch5_1.addOrReplaceChild("twig5_0_1", CubeListBuilder.create()
				.texOffs(442, 177).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 12.0084F, -0.3535F, 0.6337F, -0.9825F));
		PartDefinition feeler0_1 = mass.addOrReplaceChild("feeler0_1", CubeListBuilder.create()
				.texOffs(352, 136).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-10.6252F, -12F, 2.847F, 0.7383F, -1.309F, 0F));
		PartDefinition feeler0_2 = feeler0_1.addOrReplaceChild("feeler0_2", CubeListBuilder.create()
				.texOffs(376, 136).addBox(-1F, -1F, 0F, 2F, 2F, 10F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 9.4645F, 0.4001F, 0F, 0F));
		PartDefinition feeler0_3 = feeler0_2.addOrReplaceChild("feeler0_3", CubeListBuilder.create()
				.texOffs(438, 159).addBox(-1F, -1F, 0F, 2F, 2F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.0225F, -0.8465F, 0F, 3.1416F));
		PartDefinition feeler0_hook = feeler0_3.addOrReplaceChild("feeler0_hook", CubeListBuilder.create()
				.texOffs(288, 198).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(52, 203).addBox(-0.5F, 0.5F, 2.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.9582F, -0.4918F, 0F, 0F));
		PartDefinition feeler1_1 = mass.addOrReplaceChild("feeler1_1", CubeListBuilder.create()
				.texOffs(356, 122).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 10F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(5.5F, -8F, 9.5263F, 0.6987F, 0.5236F, 0F));
		PartDefinition feeler1_2 = feeler1_1.addOrReplaceChild("feeler1_2", CubeListBuilder.create()
				.texOffs(400, 136).addBox(-1F, -1F, 0F, 2F, 2F, 10F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 9.7949F, 0.4085F, 0F, 0F));
		PartDefinition feeler1_3 = feeler1_2.addOrReplaceChild("feeler1_3", CubeListBuilder.create()
				.texOffs(456, 159).addBox(-1F, -1F, 0F, 2F, 2F, 7F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 10.0623F, -0.9081F, 0F, -3.1416F));
		PartDefinition feeler1_hook = feeler1_3.addOrReplaceChild("feeler1_hook", CubeListBuilder.create()
				.texOffs(296, 198).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(56, 203).addBox(-0.5F, 0.5F, 2.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.9778F, -0.5127F, 0F, 0F));
		PartDefinition feeler2_1 = mass.addOrReplaceChild("feeler2_1", CubeListBuilder.create()
				.texOffs(228, 148).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 8F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-7.7942F, -20F, -4.5F, -2.3663F, -1.0472F, 3.1416F));
		PartDefinition feeler2_2 = feeler2_1.addOrReplaceChild("feeler2_2", CubeListBuilder.create()
				.texOffs(250, 148).addBox(-1F, -1F, 0F, 2F, 2F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 8.4009F, 0.3906F, 0F, 0F));
		PartDefinition feeler2_3 = feeler2_2.addOrReplaceChild("feeler2_3", CubeListBuilder.create()
				.texOffs(458, 177).addBox(-1F, -1F, 0F, 2F, 2F, 6F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 9.1389F, -0.7924F, 0F, 3.1416F));
		PartDefinition feeler2_hook = feeler2_3.addOrReplaceChild("feeler2_hook", CubeListBuilder.create()
				.texOffs(304, 198).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(60, 203).addBox(-0.5F, 0.5F, 2.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 0F, 6.3509F, -0.4717F, 0F, 0F));
		PartDefinition mass_spike0_1 = mass.addOrReplaceChild("mass_spike0_1", CubeListBuilder.create()
				.texOffs(472, 148).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-8.1568F, -22F, 3.8036F, 0.4636F, -1.1345F, 0F));
		PartDefinition mass_spike1_1 = mass.addOrReplaceChild("mass_spike1_1", CubeListBuilder.create()
				.texOffs(424, 136).addBox(-1F, -1F, 0F, 2F, 2F, 10F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-0.7844F, -24F, 8.9658F, 0.6435F, -0.0873F, 0F));
		PartDefinition mass_spike2_1 = mass.addOrReplaceChild("mass_spike2_1", CubeListBuilder.create()
				.texOffs(492, 148).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(7.3724F, -26F, 5.1622F, 0.4636F, 0.9599F, 0F));
		PartDefinition mass_spike3_1 = mass.addOrReplaceChild("mass_spike3_1", CubeListBuilder.create()
				.texOffs(448, 136).addBox(-1F, -1F, 0F, 2F, 2F, 10F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(8.1568F, -22F, -3.8036F, -2.4981F, 1.1345F, 3.1416F));
		PartDefinition mass_spike4_1 = mass.addOrReplaceChild("mass_spike4_1", CubeListBuilder.create()
				.texOffs(0, 159).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 9F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0.7844F, -24F, -8.9658F, -2.6779F, 0.0873F, 3.1416F));
		PartDefinition mass_spike5_1 = mass.addOrReplaceChild("mass_spike5_1", CubeListBuilder.create()
				.texOffs(472, 136).addBox(-1F, -1F, 0F, 2F, 2F, 10F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-7.3724F, -26F, -5.1622F, -2.4981F, -0.9599F, 3.1416F));
		PartDefinition face0 = mass.addOrReplaceChild("face0", CubeListBuilder.create()
				.texOffs(0, 92).addBox(-4.5F, -4.5F, -4.5F, 9F, 7F, 9F, new CubeDeformation(0F))
				.texOffs(64, 203).addBox(-4F, -3.5F, -5.5F, 8F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(472, 198).addBox(-0.5F, -1.5F, -5.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(82, 203).addBox(-3F, 1.5F, -4.9F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(86, 203).addBox(-1.5F, 1.5F, -4.9F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(90, 203).addBox(0F, 1.5F, -4.9F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(94, 203).addBox(1.5F, 1.5F, -4.9F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(1F, -20F, -4.5F, 0F, 0F, 0F));
		PartDefinition face0_jaw = face0.addOrReplaceChild("face0_jaw", CubeListBuilder.create()
				.texOffs(20, 159).addBox(-4F, 0.5F, -4.5F, 8F, 2F, 8F, new CubeDeformation(0F))
				.texOffs(98, 203).addBox(-3F, -0.4F, -3.9F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(102, 203).addBox(-1.5F, -0.4F, -3.9F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(106, 203).addBox(0F, -0.4F, -3.9F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(110, 203).addBox(1.5F, -0.4F, -3.9F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, 2.5F, 0F, 0F, 0F, 0F));
		PartDefinition face1 = mass.addOrReplaceChild("face1", CubeListBuilder.create()
				.texOffs(36, 92).addBox(-4F, -4F, -4F, 8F, 8F, 8F, new CubeDeformation(0F))
				.texOffs(474, 159).addBox(-5F, -2.5F, -3F, 1F, 3F, 6F, new CubeDeformation(0F))
				.texOffs(272, 148).addBox(-4.5F, -3F, -3.5F, 1F, 4F, 7F, new CubeDeformation(0F))
				.texOffs(312, 198).addBox(-6F, 1.5F, -1F, 2F, 2F, 2F, new CubeDeformation(0F))
				.texOffs(320, 198).addBox(-6.5F, 3F, -1.5F, 1F, 1F, 3F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-7F, -33F, -1F, 0F, 0F, 0F));
		PartDefinition face2 = mass.addOrReplaceChild("face2", CubeListBuilder.create()
				.texOffs(36, 74).addBox(-4F, -6F, -4F, 8F, 10F, 8F, new CubeDeformation(0F))
				.texOffs(114, 203).addBox(-3.5F, -4F, 4F, 7F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(270, 192).addBox(-1F, -2.5F, 4F, 2F, 4F, 2F, new CubeDeformation(0F))
				.texOffs(130, 203).addBox(1.5F, 2.5F, 3.4F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(134, 203).addBox(0F, 2.5F, 3.4F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(138, 203).addBox(-1.5F, 2.5F, 3.4F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(142, 203).addBox(-3F, 2.5F, 3.4F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(4F, -9F, 10F, 0F, 0F, 0F));
		PartDefinition face3 = mass.addOrReplaceChild("face3", CubeListBuilder.create()
				.texOffs(460, 108).addBox(-3.5F, -3.5F, -3.5F, 7F, 7F, 7F, new CubeDeformation(0F))
				.texOffs(298, 185).addBox(3.5F, 0F, -2F, 4F, 3F, 4F, new CubeDeformation(0F))
				.texOffs(476, 198).addBox(6.5F, 0F, -1F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(146, 203).addBox(4F, 2F, -2.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(150, 203).addBox(4F, 2F, 1.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(154, 203).addBox(6F, 2F, -2.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(158, 203).addBox(6F, 2F, 1.5F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(328, 198).addBox(3F, 4F, -1.5F, 4F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(482, 198).addBox(5.5F, 3.1F, -1F, 1F, 1F, 2F, new CubeDeformation(0F))
				.texOffs(42, 198).addBox(-1F, -6.5F, -3.5F, 1F, 3F, 2F, new CubeDeformation(0F))
				.texOffs(342, 198).addBox(-1F, -5.5F, 1.5F, 1F, 2F, 2F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(5F, -46F, 1F, 0F, 0F, 0F));
		PartDefinition face4 = mass.addOrReplaceChild("face4", CubeListBuilder.create()
				.texOffs(0, 122).addBox(-3.5F, -3.5F, -3.5F, 7F, 7F, 7F, new CubeDeformation(0F))
				.texOffs(48, 198).addBox(-2F, -1F, 3.5F, 4F, 3F, 2F, new CubeDeformation(0F))
				.texOffs(488, 198).addBox(1.6F, 1F, 3.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(492, 198).addBox(-2.6F, 1F, 3.5F, 1F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(496, 198).addBox(1.5F, -4.5F, 0.5F, 2F, 2F, 1F, new CubeDeformation(0F))
				.texOffs(502, 198).addBox(-3.5F, -4.5F, 0.5F, 2F, 2F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -55F, 4.5F, 0F, 0F, 0F));
		PartDefinition skull0 = mass.addOrReplaceChild("skull0", CubeListBuilder.create()
				.texOffs(382, 122).addBox(-3.5F, -3.5F, -3.5F, 7F, 6F, 7F, new CubeDeformation(0F))
				.texOffs(278, 192).addBox(-3F, 2.5F, -3F, 6F, 1F, 5F, new CubeDeformation(0F))
				.texOffs(162, 203).addBox(-2.5F, 2.9F, -2.7F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(166, 203).addBox(-1.3F, 2.9F, -2.7F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(170, 203).addBox(-0.1F, 2.9F, -2.7F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(174, 203).addBox(1.1F, 2.9F, -2.7F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(178, 203).addBox(2.3F, 2.9F, -2.7F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-7F, -2F, -10.5F, 0F, 0F, 0F));
		PartDefinition skull1 = mass.addOrReplaceChild("skull1", CubeListBuilder.create()
				.texOffs(52, 159).addBox(-3F, -3F, -3F, 6F, 4F, 6F, new CubeDeformation(0F))
				.texOffs(300, 192).addBox(-7F, -0.5F, -1.5F, 5F, 3F, 3F, new CubeDeformation(0F))
				.texOffs(348, 198).addBox(0F, -2F, 3F, 1F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(356, 198).addBox(0F, -5F, 5F, 1F, 3F, 1F, new CubeDeformation(0F))
				.texOffs(360, 198).addBox(0F, -2F, -6F, 1F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(368, 198).addBox(0F, -5F, -6F, 1F, 3F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-12.5F, -1.5F, -5F, 0F, 0F, 0F));
		PartDefinition skull2 = mass.addOrReplaceChild("skull2", CubeListBuilder.create()
				.texOffs(488, 159).addBox(-2.5F, -2.5F, -2.5F, 5F, 4F, 5F, new CubeDeformation(0F))
				.texOffs(372, 198).addBox(-2F, 1.5F, -2F, 4F, 1F, 3F, new CubeDeformation(0F))
				.texOffs(182, 203).addBox(-1.5F, 1.9F, -1.7F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(186, 203).addBox(-0.3F, 1.9F, -1.7F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(190, 203).addBox(0.9F, 1.9F, -1.7F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(-10F, -8F, -8.5F, 0F, 0F, 0F));
		PartDefinition skull3 = mass.addOrReplaceChild("skull3", CubeListBuilder.create()
				.texOffs(410, 122).addBox(-3F, -5F, -3F, 6F, 7F, 6F, new CubeDeformation(0F))
				.texOffs(60, 198).addBox(-2.5F, 2F, -2F, 5F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(386, 198).addBox(-0.5F, -1.5F, 3F, 1F, 3F, 1F, new CubeDeformation(0F))
				.texOffs(194, 203).addBox(1F, 2.4F, 1.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(198, 203).addBox(-0.2F, 2.4F, 1.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(202, 203).addBox(-1.4F, 2.4F, 1.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(206, 203).addBox(-2.6F, 2.4F, 1.2F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(7F, -1.5F, 10F, 0F, 0F, 0F));
		PartDefinition skull4 = mass.addOrReplaceChild("skull4", CubeListBuilder.create()
				.texOffs(288, 148).addBox(-3F, -3F, -3F, 6F, 5F, 6F, new CubeDeformation(0F))
				.texOffs(78, 198).addBox(-2.5F, 2F, -2.5F, 5F, 1F, 4F, new CubeDeformation(0F))
				.texOffs(210, 203).addBox(-2F, 2.4F, -2.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(214, 203).addBox(-0.8F, 2.4F, -2.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(218, 203).addBox(0.4F, 2.4F, -2.2F, 1F, 1F, 1F, new CubeDeformation(0F))
				.texOffs(222, 203).addBox(1.6F, 2.4F, -2.2F, 1F, 1F, 1F, new CubeDeformation(0F)),
				PartPose.offsetAndRotation(0F, -64F, -1F, 0F, 0F, 0F));

		return LayerDefinition.create(meshdefinition, 512, 512);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(T e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		if (e.deathState().isStarted()) { this.animate(e.deathState(), MutantTumorColonyAnimations.DEATH, ageInTicks); return; }
		// 공격 동작은 온몸 자세를 다 갖고 있으므로 단독 재생(겹치면 판정 위치가 어긋남).
		if (playing(e.spawnState(), MutantTumorColonyAnimations.SPAWN, ageInTicks)) this.animate(e.spawnState(), MutantTumorColonyAnimations.SPAWN, ageInTicks);
		else if (playing(e.pullState(), MutantTumorColonyAnimations.PULL, ageInTicks)) this.animate(e.pullState(), MutantTumorColonyAnimations.PULL, ageInTicks);
		else if (e.aggroState().isStarted()) this.animate(e.aggroState(), MutantTumorColonyAnimations.AGGRO, ageInTicks);
		else this.animate(e.idleState(), MutantTumorColonyAnimations.IDLE, ageInTicks);
		this.animate(e.hurtState(), MutantTumorColonyAnimations.HURT, ageInTicks);
	}

	/** 상태가 시작됐고 아직 동작 길이가 안 지났는가. */
	private static boolean playing(AnimationState s, AnimationDefinition d, float ageInTicks) {
		if (!s.isStarted()) return false;
		s.updateTime(ageInTicks, 1.0F);
		return s.getAccumulatedTime() < (long) (d.lengthInSeconds() * 1000.0F);
	}
}
