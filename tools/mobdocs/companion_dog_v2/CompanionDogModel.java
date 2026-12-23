package com.example.encroach.client.model;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/**
 * 반려견 (companion_dog) 모델 v2 — tools/dog/build_dog.py 가 만든 모양 + 절차 애니메이션.
 * 부위 34개: 가슴 · 허리 · 엉덩이 / 목 · 목줄 · 머리(두개 · 볼 · 주둥이 · 코) · 아래턱 · 혀 / 선 귀 · 늘어진 귀 (각 2마디)
 *           / 앞다리 3마디(위팔 · 아래팔 · 발) · 뒷다리 4마디(허벅지 · 정강이 · 발허리 · 발) / 꼬리 4마디
 * 텍스처: textures/entity/companion_dog_<견종>.png (128×128, UV 64×64 의 2배 해상도). 모델링 파일: tools/mobdocs/companion_dog_v2/companion_dog.bbmodel
 * 자세(앉기 · 엎드림 · 배 · 짖기 · 으르렁 · 먹기 · 마시기 · 낑낑 · 냄새 · 경계 · 쓰다듬기 · 헥헥 · 달리기)는 가중치로 섞어서 자연스럽게 넘어감.
 */
public class CompanionDogModel<T extends Entity & CompanionDogModel.Animated> extends HierarchicalModel<T> {
	public interface Animated {
		State dogAnim();
		String breed();               // jindo_white · jindo_yellow · husky · retriever · beagle
		boolean isTame();
	}

	public static final ModelLayerLocation LAYER_LOCATION =
			new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "companion_dog"), "main");
	private final ModelPart root;
	public final ModelPart body;
	public final ModelPart loin;
	public final ModelPart hips;
	public final ModelPart hind_r_thigh;
	public final ModelPart hind_r_gaskin;
	public final ModelPart hind_r_meta;
	public final ModelPart hind_r_paw;
	public final ModelPart hind_l_thigh;
	public final ModelPart hind_l_gaskin;
	public final ModelPart hind_l_meta;
	public final ModelPart hind_l_paw;
	public final ModelPart tail1;
	public final ModelPart tail2;
	public final ModelPart tail3;
	public final ModelPart tail4;
	public final ModelPart neck;
	public final ModelPart collar;
	public final ModelPart head;
	public final ModelPart jaw;
	public final ModelPart tongue;
	public final ModelPart ear_r_up;
	public final ModelPart ear_r_up_tip;
	public final ModelPart ear_l_up;
	public final ModelPart ear_l_up_tip;
	public final ModelPart ear_r_flop;
	public final ModelPart ear_r_flop_tip;
	public final ModelPart ear_l_flop;
	public final ModelPart ear_l_flop_tip;
	public final ModelPart front_r_upper;
	public final ModelPart front_r_fore;
	public final ModelPart front_r_paw;
	public final ModelPart front_l_upper;
	public final ModelPart front_l_fore;
	public final ModelPart front_l_paw;

	public CompanionDogModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.loin = this.body.getChild("loin");
		this.hips = this.loin.getChild("hips");
		this.hind_r_thigh = this.hips.getChild("hind_r_thigh");
		this.hind_r_gaskin = this.hind_r_thigh.getChild("hind_r_gaskin");
		this.hind_r_meta = this.hind_r_gaskin.getChild("hind_r_meta");
		this.hind_r_paw = this.hind_r_meta.getChild("hind_r_paw");
		this.hind_l_thigh = this.hips.getChild("hind_l_thigh");
		this.hind_l_gaskin = this.hind_l_thigh.getChild("hind_l_gaskin");
		this.hind_l_meta = this.hind_l_gaskin.getChild("hind_l_meta");
		this.hind_l_paw = this.hind_l_meta.getChild("hind_l_paw");
		this.tail1 = this.hips.getChild("tail1");
		this.tail2 = this.tail1.getChild("tail2");
		this.tail3 = this.tail2.getChild("tail3");
		this.tail4 = this.tail3.getChild("tail4");
		this.neck = this.body.getChild("neck");
		this.collar = this.neck.getChild("collar");
		this.head = this.neck.getChild("head");
		this.jaw = this.head.getChild("jaw");
		this.tongue = this.jaw.getChild("tongue");
		this.ear_r_up = this.head.getChild("ear_r_up");
		this.ear_r_up_tip = this.ear_r_up.getChild("ear_r_up_tip");
		this.ear_l_up = this.head.getChild("ear_l_up");
		this.ear_l_up_tip = this.ear_l_up.getChild("ear_l_up_tip");
		this.ear_r_flop = this.head.getChild("ear_r_flop");
		this.ear_r_flop_tip = this.ear_r_flop.getChild("ear_r_flop_tip");
		this.ear_l_flop = this.head.getChild("ear_l_flop");
		this.ear_l_flop_tip = this.ear_l_flop.getChild("ear_l_flop_tip");
		this.front_r_upper = this.body.getChild("front_r_upper");
		this.front_r_fore = this.front_r_upper.getChild("front_r_fore");
		this.front_r_paw = this.front_r_fore.getChild("front_r_paw");
		this.front_l_upper = this.body.getChild("front_l_upper");
		this.front_l_fore = this.front_l_upper.getChild("front_l_fore");
		this.front_l_paw = this.front_l_fore.getChild("front_l_paw");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-3F, -4F, -6F, 6F, 7F, 7F)
				.texOffs(12, 33).addBox(-2.5F, -1F, -7F, 5F, 5F, 1F),
				PartPose.offsetAndRotation(0F, 13.2F, -1F, 0.0000F, 0.0000F, 0.0000F));
		PartDefinition loin = body.addOrReplaceChild("loin", CubeListBuilder.create()
				.texOffs(40, 14).addBox(-2.5F, -2.6F, 0F, 5F, 5F, 4F),
				PartPose.offsetAndRotation(0F, -1.4F, 0F, 0.0000F, 0.0000F, 0.0000F));
		PartDefinition hips = loin.addOrReplaceChild("hips", CubeListBuilder.create()
				.texOffs(26, 0).addBox(-3F, -2.6F, -0.5F, 6F, 6F, 5F),
				PartPose.offsetAndRotation(0F, 0F, 3.8F, 0.0000F, 0.0000F, 0.0000F));
		PartDefinition hind_r_thigh = hips.addOrReplaceChild("hind_r_thigh", CubeListBuilder.create()
				.texOffs(0, 24).addBox(-1.5F, -1F, -2F, 3F, 5F, 4F),
				PartPose.offsetAndRotation(-2.2F, 1.5F, 2.6F, -0.2443F, 0.0000F, 0.0000F));
		PartDefinition hind_r_gaskin = hind_r_thigh.addOrReplaceChild("hind_r_gaskin", CubeListBuilder.create()
				.texOffs(24, 33).addBox(-1F, 0F, -1F, 2F, 4F, 2F),
				PartPose.offsetAndRotation(0F, 3.8F, -0.4F, 0.7330F, 0.0000F, 0.0000F));
		PartDefinition hind_r_meta = hind_r_gaskin.addOrReplaceChild("hind_r_meta", CubeListBuilder.create()
				.texOffs(24, 41).addBox(-1F, 0F, -1F, 2F, 3F, 2F),
				PartPose.offsetAndRotation(0F, 3.6F, 0F, -0.4887F, 0.0000F, 0.0000F));
		PartDefinition hind_r_paw = hind_r_meta.addOrReplaceChild("hind_r_paw", CubeListBuilder.create()
				.texOffs(48, 47).addBox(-1.5F, 0F, -2.2F, 3F, 1F, 3F),
				PartPose.offsetAndRotation(0F, 2.8F, 0.2F, 0.0000F, 0.0000F, 0.0000F));
		PartDefinition hind_l_thigh = hips.addOrReplaceChild("hind_l_thigh", CubeListBuilder.create()
				.texOffs(14, 24).addBox(-1.5F, -1F, -2F, 3F, 5F, 4F),
				PartPose.offsetAndRotation(2.2F, 1.5F, 2.6F, -0.2443F, 0.0000F, 0.0000F));
		PartDefinition hind_l_gaskin = hind_l_thigh.addOrReplaceChild("hind_l_gaskin", CubeListBuilder.create()
				.texOffs(32, 33).addBox(-1F, 0F, -1F, 2F, 4F, 2F),
				PartPose.offsetAndRotation(0F, 3.8F, -0.4F, 0.7330F, 0.0000F, 0.0000F));
		PartDefinition hind_l_meta = hind_l_gaskin.addOrReplaceChild("hind_l_meta", CubeListBuilder.create()
				.texOffs(32, 41).addBox(-1F, 0F, -1F, 2F, 3F, 2F),
				PartPose.offsetAndRotation(0F, 3.6F, 0F, -0.4887F, 0.0000F, 0.0000F));
		PartDefinition hind_l_paw = hind_l_meta.addOrReplaceChild("hind_l_paw", CubeListBuilder.create()
				.texOffs(0, 52).addBox(-1.5F, 0F, -2.2F, 3F, 1F, 3F),
				PartPose.offsetAndRotation(0F, 2.8F, 0.2F, 0.0000F, 0.0000F, 0.0000F));
		PartDefinition tail1 = hips.addOrReplaceChild("tail1", CubeListBuilder.create()
				.texOffs(40, 41).addBox(-1F, -1F, 0F, 2F, 2F, 3F),
				PartPose.offsetAndRotation(0F, -2.3F, 4.3F, 0.4887F, 0.0000F, 0.0000F));
		PartDefinition tail2 = tail1.addOrReplaceChild("tail2", CubeListBuilder.create()
				.texOffs(50, 41).addBox(-1F, -1F, 0F, 2F, 2F, 3F),
				PartPose.offsetAndRotation(0F, 0F, 2.8F, 0.1396F, 0.0000F, 0.0000F));
		PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create()
				.texOffs(12, 52).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F),
				PartPose.offsetAndRotation(0F, 0F, 2.8F, 0.1047F, 0.0000F, 0.0000F));
		PartDefinition tail4 = tail3.addOrReplaceChild("tail4", CubeListBuilder.create()
				.texOffs(12, 56).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F),
				PartPose.offsetAndRotation(0F, 0F, 2.8F, 0.0000F, 0.0000F, 0.0000F));
		PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create()
				.texOffs(0, 14).addBox(-2F, -4F, -2.5F, 4F, 5F, 5F),
				PartPose.offsetAndRotation(0F, -3.0F, -5.6F, 0.6981F, 0.0000F, 0.0000F));
		PartDefinition collar = neck.addOrReplaceChild("collar", CubeListBuilder.create()
				.texOffs(28, 24).addBox(-2.5F, -1F, -3F, 5F, 2F, 6F),
				PartPose.offsetAndRotation(0F, -1.2F, 0.2F, 0.0000F, 0.0000F, 0.0000F));
		PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(18, 14).addBox(-3F, -2.6F, -3F, 6F, 5F, 5F)
				.texOffs(0, 47).addBox(-3F, 0.4F, -2.6F, 6F, 2F, 3F)
				.texOffs(40, 33).addBox(-1.5F, -0.4F, -6.6F, 3F, 2F, 4F)
				.texOffs(26, 56).addBox(-1F, -0.75F, -7.2F, 2F, 1F, 1F),
				PartPose.offsetAndRotation(0F, -3.6F, -0.6F, -0.6981F, 0.0000F, 0.0000F));
		PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
				.texOffs(18, 47).addBox(-1.5F, 0F, -3.6F, 3F, 1F, 4F),
				PartPose.offsetAndRotation(0F, 1.6F, -2.8F, 0.0000F, 0.0000F, 0.0000F));
		PartDefinition tongue = jaw.addOrReplaceChild("tongue", CubeListBuilder.create()
				.texOffs(20, 52).addBox(-1F, -0.2F, -3F, 2F, 1F, 3F),
				PartPose.offsetAndRotation(0F, -0.1F, -0.6F, 0.0000F, 0.0000F, 0.0000F));
		PartDefinition ear_r_up = head.addOrReplaceChild("ear_r_up", CubeListBuilder.create()
				.texOffs(30, 52).addBox(-1F, -3F, -0.5F, 2F, 3F, 1F),
				PartPose.offsetAndRotation(-1.9F, -2.6F, 0.2F, -0.1396F, 0.0000F, -0.1745F));
		PartDefinition ear_r_up_tip = ear_r_up.addOrReplaceChild("ear_r_up_tip", CubeListBuilder.create()
				.texOffs(18, 56).addBox(-0.5F, -1.5F, -0.5F, 1F, 2F, 1F),
				PartPose.offsetAndRotation(0F, -3F, 0F, 0.0000F, 0.0000F, 0.0000F));
		PartDefinition ear_l_up = head.addOrReplaceChild("ear_l_up", CubeListBuilder.create()
				.texOffs(36, 52).addBox(-1F, -3F, -0.5F, 2F, 3F, 1F),
				PartPose.offsetAndRotation(1.9F, -2.6F, 0.2F, -0.1396F, 0.0000F, 0.1745F));
		PartDefinition ear_l_up_tip = ear_l_up.addOrReplaceChild("ear_l_up_tip", CubeListBuilder.create()
				.texOffs(22, 56).addBox(-0.5F, -1.5F, -0.5F, 1F, 2F, 1F),
				PartPose.offsetAndRotation(0F, -3F, 0F, 0.0000F, 0.0000F, 0.0000F));
		PartDefinition ear_r_flop = head.addOrReplaceChild("ear_r_flop", CubeListBuilder.create()
				.texOffs(54, 33).addBox(-0.5F, -0.5F, -1.5F, 1F, 3F, 3F),
				PartPose.offsetAndRotation(-2.9F, -2.4F, 0.3F, 0.0000F, 0.0000F, 0.1396F));
		PartDefinition ear_r_flop_tip = ear_r_flop.addOrReplaceChild("ear_r_flop_tip", CubeListBuilder.create()
				.texOffs(32, 47).addBox(-0.5F, 0F, -1.5F, 1F, 2F, 3F),
				PartPose.offsetAndRotation(0F, 2.5F, 0F, 0.0000F, 0.0000F, 0.0000F));
		PartDefinition ear_l_flop = head.addOrReplaceChild("ear_l_flop", CubeListBuilder.create()
				.texOffs(0, 41).addBox(-0.5F, -0.5F, -1.5F, 1F, 3F, 3F),
				PartPose.offsetAndRotation(2.9F, -2.4F, 0.3F, 0.0000F, 0.0000F, -0.1396F));
		PartDefinition ear_l_flop_tip = ear_l_flop.addOrReplaceChild("ear_l_flop_tip", CubeListBuilder.create()
				.texOffs(40, 47).addBox(-0.5F, 0F, -1.5F, 1F, 2F, 3F),
				PartPose.offsetAndRotation(0F, 2.5F, 0F, 0.0000F, 0.0000F, 0.0000F));
		PartDefinition front_r_upper = body.addOrReplaceChild("front_r_upper", CubeListBuilder.create()
				.texOffs(50, 24).addBox(-1.5F, -1.5F, -1.5F, 3F, 5F, 3F),
				PartPose.offsetAndRotation(-2.0F, 1.2F, -4.6F, 0.1396F, 0.0000F, 0.0000F));
		PartDefinition front_r_fore = front_r_upper.addOrReplaceChild("front_r_fore", CubeListBuilder.create()
				.texOffs(8, 41).addBox(-1F, 0F, -1F, 2F, 4F, 2F),
				PartPose.offsetAndRotation(0F, 3.4F, 0.1F, -0.1396F, 0.0000F, 0.0000F));
		PartDefinition front_r_paw = front_r_fore.addOrReplaceChild("front_r_paw", CubeListBuilder.create()
				.texOffs(42, 52).addBox(-1.5F, 0F, -2.2F, 3F, 1F, 3F),
				PartPose.offsetAndRotation(0F, 3.6F, 0F, 0.0000F, 0.0000F, 0.0000F));
		PartDefinition front_l_upper = body.addOrReplaceChild("front_l_upper", CubeListBuilder.create()
				.texOffs(0, 33).addBox(-1.5F, -1.5F, -1.5F, 3F, 5F, 3F),
				PartPose.offsetAndRotation(2.0F, 1.2F, -4.6F, 0.1396F, 0.0000F, 0.0000F));
		PartDefinition front_l_fore = front_l_upper.addOrReplaceChild("front_l_fore", CubeListBuilder.create()
				.texOffs(16, 41).addBox(-1F, 0F, -1F, 2F, 4F, 2F),
				PartPose.offsetAndRotation(0F, 3.4F, 0.1F, -0.1396F, 0.0000F, 0.0000F));
		PartDefinition front_l_paw = front_l_fore.addOrReplaceChild("front_l_paw", CubeListBuilder.create()
				.texOffs(0, 56).addBox(-1.5F, 0F, -2.2F, 3F, 1F, 3F),
				PartPose.offsetAndRotation(0F, 3.6F, 0F, 0.0000F, 0.0000F, 0.0000F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override public ModelPart root() { return this.root; }

	// ════════════════════════════════════════════════ 절차 애니메이션 (tools/dog/dog_anim.py 와 같은 계산)
	private static final float D = Mth.DEG_TO_RAD, TAU = Mth.TWO_PI;
	private static void add(ModelPart p, float rx, float ry, float rz, float dx, float dy, float dz) { p.xRot += rx; p.yRot += ry; p.zRot += rz; p.x += dx; p.y += dy; p.z += dz; }
	private static void rx(ModelPart p, float v) { p.xRot += v; }

	@Override
	public void setupAnim(T e, float limb, float amtIn, float age, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		String br = e.breed();
		boolean up = br.equals("jindo_white") || br.equals("jindo_yellow") || br.equals("husky");
		ear_r_up.visible = up; ear_l_up.visible = up; ear_r_flop.visible = !up; ear_l_flop.visible = !up;
		collar.visible = e.isTame();
		State st = e.dogAnim();
		float pt = age - e.tickCount;
		float sit = st.get(State.SIT, pt), lie = st.get(State.LIE, pt), belly = st.get(State.BELLY, pt), bark = st.get(State.BARK, pt), growl = st.get(State.GROWL, pt);
		float eat = st.get(State.EAT, pt), drink = st.get(State.DRINK, pt), whine = st.get(State.WHINE, pt), sniff = st.get(State.SNIFF, pt), wary = st.get(State.WARY, pt);
		float pet = st.get(State.PET, pt), pant = st.get(State.PANT, pt), run = st.get(State.RUN, pt), lvl = st.get(State.LVL, pt);
		float pulse = st.pulse(e.tickCount + pt), bite = st.bite(e.tickCount + pt);
		float down = Math.max(sit, Math.max(lie, belly));
		float amt = Math.min(1F, amtIn) * (1 - down);

		// ───────── 걸음: 걷기(측대보 4박) → 속보(대각) → 질주(회전 갤럽)
		float gal = run * Math.min(1F, amt * 1.5F), walk = 1 - gal;
		float trot = walk * Mth.clamp((amt - 0.35F) / 0.35F, 0F, 1F);
		float ph = limb * 0.105F * (1 + 0.45F * gal);
		leg(true, front_l_upper, front_l_fore, front_l_paw, null, mixOff(0.25F, 0.5F, 0.5F, trot, gal), ph, amt, gal);
		leg(true, front_r_upper, front_r_fore, front_r_paw, null, mixOff(0.75F, 0.0F, 0.58F, trot, gal), ph, amt, gal);
		leg(false, hind_l_thigh, hind_l_gaskin, hind_l_meta, hind_l_paw, mixOff(0.0F, 0.5F, 0.0F, trot, gal), ph, amt, gal);
		leg(false, hind_r_thigh, hind_r_gaskin, hind_r_meta, hind_r_paw, mixOff(0.5F, 0.5F, 0.08F, trot, gal), ph, amt, gal);
		float bob = Math.abs(Mth.sin(TAU * ph * 2)) * amt;
		add(body, 0, 0, Mth.sin(TAU * ph) * 2.5F * D * walk * amt, 0, -bob * (0.35F + 0.9F * gal), 0);
		float flex = Mth.sin(TAU * ph) * gal;
		rx(body, flex * 5 * D); rx(loin, -flex * 9 * D); rx(hips, -flex * 8 * D);
		rx(neck, -flex * 8 * D + bob * 4 * D); rx(head, flex * 6 * D);
		add(tail1, gal * -10 * D, Mth.sin(TAU * ph) * 8 * D * amt, 0, 0, 0, 0);

		// ───────── 숨 · 헥헥 · 귀 · 꼬리
		float brth = Mth.sin(age * 0.11F);
		body.y += brth * 0.12F; rx(neck, brth * 1.2F * D);
		float pantOpen = pant * (0.6F + 0.4F * Mth.sin(age * 0.9F));
		rx(jaw, 22 * D * pantOpen);
		add(tongue, 25 * D * pant + Mth.sin(age * 0.9F) * 6 * D * pant, 0, 0, 0, 0.7F * pant, -1.6F * pant);
		float flat = Math.max(wary, Math.max(whine * 0.8F, Math.max(growl * 0.7F, pet * 0.5F))), alert = Math.max(bark, sniff * 0.3F);
		float tw1 = ((int) age % 97) < 4 ? 1 : 0, tw2 = ((int) (age + 41) % 113) < 4 ? 1 : 0;
		ear(ear_r_up, ear_r_up_tip, ear_r_flop, ear_r_flop_tip, -1, tw1, flat, alert, age, amt, ph);
		ear(ear_l_up, ear_l_up_tip, ear_l_flop, ear_l_flop_tip, 1, tw2, flat, alert, age, amt, ph);
		float happy = Math.max(pet, pant * 0.4F);
		float wagAmp = 10 * D + 30 * D * happy + 6 * D * whine - 14 * D * wary - 8 * D * bark;
		float wag = Mth.sin(age * (0.25F + 0.75F * happy + 0.2F * whine) * 2.2F) * Math.max(0F, wagAmp);
		add(tail1, -100 * D * wary - 25 * D * whine - 20 * D * growl + 15 * D * bark, wag, 0, 0, 0, 0);
		add(tail2, -45 * D * wary, wag * 0.6F, 0, 0, 0, 0);
		add(tail3, -35 * D * wary, wag * 0.4F, 0, 0, 0, 0);

		// ───────── 앉기
		add(body, -32 * D * sit, 0, 0, 0, 1.1F * sit, 1.0F * sit);
		rx(hips, -10 * D * sit);
		for (int s = 0; s < 2; s++) {
			rx(s == 0 ? hind_r_thigh : hind_l_thigh, -38 * D * sit); rx(s == 0 ? hind_r_gaskin : hind_l_gaskin, 78 * D * sit);
			rx(s == 0 ? hind_r_meta : hind_l_meta, -38 * D * sit); rx(s == 0 ? hind_r_paw : hind_l_paw, 42 * D * sit);
			rx(s == 0 ? front_r_upper : front_l_upper, 34 * D * sit); rx(s == 0 ? front_r_fore : front_l_fore, -2 * D * sit);
		}
		rx(neck, -6 * D * sit); rx(head, 32 * D * sit); rx(tail1, -40 * D * sit);

		// ───────── 엎드리기
		body.y += 4.9F * lie;
		for (int s = 0; s < 2; s++) {
			rx(s == 0 ? front_r_upper : front_l_upper, -78 * D * lie); rx(s == 0 ? front_r_fore : front_l_fore, -10 * D * lie); rx(s == 0 ? front_r_paw : front_l_paw, 88 * D * lie);
			rx(s == 0 ? hind_r_thigh : hind_l_thigh, -62 * D * lie); rx(s == 0 ? hind_r_gaskin : hind_l_gaskin, 100 * D * lie);
			rx(s == 0 ? hind_r_meta : hind_l_meta, -60 * D * lie); rx(s == 0 ? hind_r_paw : hind_l_paw, 22 * D * lie);
		}
		rx(neck, -8 * D * lie); rx(head, 10 * D * lie); rx(tail1, -34 * D * lie);

		// ───────── 배 보이기
		add(body, 0, 0, -150 * D * belly, 0, 1.0F * belly, 0);
		float pad = Mth.sin(age * 0.8F);
		for (int s = 0; s < 2; s++) {
			float sg = s == 0 ? 1 : -1;
			rx(s == 0 ? front_r_upper : front_l_upper, -50 * D * belly + pad * 12 * D * belly * sg); rx(s == 0 ? front_r_fore : front_l_fore, 70 * D * belly);
			rx(s == 0 ? hind_r_thigh : hind_l_thigh, -40 * D * belly - pad * 18 * D * belly * sg); rx(s == 0 ? hind_r_gaskin : hind_l_gaskin, 40 * D * belly);
		}
		add(neck, -30 * D * belly, 0, 30 * D * belly, 0, 0, 0); rx(head, -10 * D * belly);
		rx(jaw, 18 * D * belly); add(tongue, 0, 0, 20 * D * belly, 0, 0.6F * belly, -1.8F * belly);

		// ───────── 짖기 (세기 lvl 0~3 · 짖을 때마다 맥박)
		float k = bark * (0.7F + 0.1F * lvl), p = pulse * bark;
		add(body, 4 * D * k - 5 * D * p, 0, 0, 0, 0.4F * k, 0.6F * k + 0.8F * p);
		for (int s = 0; s < 2; s++) {
			float sg = s == 0 ? -1 : 1;
			add(s == 0 ? front_r_upper : front_l_upper, -14 * D * k + 6 * D * p, 0, sg * 7 * D * k, 0, 0, 0);
			rx(s == 0 ? front_r_fore : front_l_fore, 10 * D * k);
			rx(s == 0 ? hind_r_thigh : hind_l_thigh, -8 * D * k); rx(s == 0 ? hind_r_gaskin : hind_l_gaskin, 14 * D * k); rx(s == 0 ? hind_r_meta : hind_l_meta, -6 * D * k);
		}
		rx(neck, 8 * D * k - 10 * D * p); rx(head, -10 * D * k + 8 * D * p); rx(jaw, 10 * D * k + 38 * D * p); tongue.y += 0.3F * p;

		// ───────── 으르렁
		float trem = Mth.sin(age * 3.1F) * 1.2F * D * growl;
		add(body, 6 * D * growl, 0, 0, 0, 0.6F * growl, 0);
		for (int s = 0; s < 2; s++) {
			rx(s == 0 ? front_r_upper : front_l_upper, -18 * D * growl); rx(s == 0 ? front_r_fore : front_l_fore, 28 * D * growl);
			rx(s == 0 ? hind_r_thigh : hind_l_thigh, -18 * D * growl); rx(s == 0 ? hind_r_gaskin : hind_l_gaskin, 34 * D * growl); rx(s == 0 ? hind_r_meta : hind_l_meta, -18 * D * growl);
		}
		rx(neck, 20 * D * growl + trem); rx(head, -14 * D * growl); rx(jaw, 9 * D * growl + Math.abs(trem));

		// ───────── 먹기 · 마시기
		float dn = Math.max(eat, drink);
		rx(neck, 62 * D * dn); rx(head, 28 * D * dn); rx(front_r_upper, -6 * D * dn); rx(front_l_upper, -6 * D * dn);
		float chew = Math.max(0F, Mth.sin(age * 1.3F)) * eat, lap = Math.max(0F, Mth.sin(age * 1.9F)) * drink;
		rx(jaw, 16 * D * chew + 10 * D * lap); tongue.z += -1.2F * lap; tongue.y += 0.5F * lap; rx(head, 5 * D * chew);

		// ───────── 낑낑
		add(neck, 18 * D * whine, Mth.sin(age * 0.15F) * 8 * D * whine, 0, 0, 0, 0);
		add(head, 10 * D * whine, 0, Mth.sin(age * 0.12F) * 10 * D * whine, 0, 0, 0);
		rx(front_r_upper, -6 * D * whine * Math.max(0F, Mth.sin(age * 0.3F))); rx(front_l_upper, -6 * D * whine * Math.max(0F, -Mth.sin(age * 0.3F)));

		// ───────── 냄새
		add(neck, 55 * D * sniff, Mth.sin(age * 0.35F) * 16 * D * sniff, 0, 0, 0, 0);
		add(head, 30 * D * sniff, Mth.sin(age * 0.35F + 0.6F) * 10 * D * sniff, 0, 0, 0, 0);
		rx(jaw, Math.max(0F, Mth.sin(age * 3.2F)) * 3 * D * sniff);

		// ───────── 경계 (떠돌이)
		add(body, -4 * D * wary, 0, 0, 0, 0.8F * wary, 0);
		for (int s = 0; s < 2; s++) {
			rx(s == 0 ? hind_r_thigh : hind_l_thigh, -22 * D * wary); rx(s == 0 ? hind_r_gaskin : hind_l_gaskin, 36 * D * wary); rx(s == 0 ? hind_r_meta : hind_l_meta, -14 * D * wary);
			rx(s == 0 ? front_r_fore : front_l_fore, 10 * D * wary);
		}
		rx(neck, 12 * D * wary); rx(head, 4 * D * wary);

		// ───────── 쓰다듬기
		float rub = Mth.sin(age * 0.45F);
		add(neck, -14 * D * pet, 0, 12 * D * pet * rub, 0, 0, 0);
		add(head, -12 * D * pet, 0, 22 * D * pet * rub, 0, 0, 0);
		rx(jaw, 20 * D * pet); tongue.z += -1.4F * pet; tongue.y += 0.6F * pet;
		hips.yRot += Mth.sin(age * 0.9F) * 7 * D * pet; loin.yRot += Mth.sin(age * 0.9F) * 4 * D * pet;

		// ───────── 물기 (달려들기)
		add(body, -14 * D * bite, 0, 0, 0, -1.5F * bite, -1.5F * bite);
		for (int s = 0; s < 2; s++) { rx(s == 0 ? front_r_upper : front_l_upper, -40 * D * bite); rx(s == 0 ? front_r_fore : front_l_fore, 50 * D * bite); }
		rx(neck, -10 * D * bite); rx(head, 10 * D * bite); rx(jaw, 42 * D * bite);

		// ───────── 머리 돌려 보기
		float focus = 1 - Math.max(Math.max(eat, drink), Math.max(sniff, belly));
		float yaw = Mth.clamp(netHeadYaw, -60, 60);
		neck.yRot += yaw * D * 0.45F * focus;
		head.yRot += yaw * D * 0.55F * focus; head.xRot += headPitch * D * 0.8F * focus;

		// 견종 꼬리 기본 각도 (+ = 위로 말림)
		float[] tb = switch (br) {
			case "jindo_white", "jindo_yellow" -> new float[]{55, 55, 45, 30};
			case "husky" -> new float[]{20, 8, 0, 0};
			case "retriever" -> new float[]{-48, -10, -5, 0};
			case "beagle" -> new float[]{35, 12, 0, 0};
			default -> new float[]{0, 0, 0, 0};
		};
		float unc = 1 - 0.75F * wary;                                         // 겁먹으면 말린 꼬리를 풀어 내림
		tail1.xRot += tb[0] * D * unc; tail2.xRot += tb[1] * D * unc; tail3.xRot += tb[2] * D * unc; tail4.xRot += tb[3] * D * unc;
		tongue.visible = Math.max(pant, Math.max(pet, Math.max(belly, Math.max(pulse * bark, drink)))) > 0.05F;
	}

	private static float mixOff(float w, float t, float g, float trot, float gal) { return (w * (1 - trot) + t * trot) * (1 - gal) + g * gal; }
	private static void leg(boolean front, ModelPart a, ModelPart b, ModelPart c, ModelPart d, float off, float ph, float amt, float gal) {
		float ang = TAU * (ph + off);
		float amp = (front ? 26 : 24) * D * (1 + 0.5F * gal) * amt;
		float swing = Mth.sin(ang) * amp;
		float lift = Math.max(0F, Mth.cos(ang)) * amt * (1 + 0.6F * gal);
		a.xRot += -swing;
		if (front) { b.xRot += lift * 55 * D; c.xRot += lift * 35 * D; }
		else { b.xRot += lift * 30 * D; c.xRot += -lift * 38 * D; d.xRot += lift * 25 * D; }
	}
	private static void ear(ModelPart upE, ModelPart upTip, ModelPart flop, ModelPart flopTip, float sg, float tw, float flat, float alert, float age, float amt, float ph) {
		upE.xRot += -35 * D * flat + 8 * D * alert + 10 * D * tw * Mth.sin(age * 2); upE.zRot += sg * 18 * D * flat;
		upTip.xRot += -10 * D * flat;
		flop.zRot += sg * -12 * D * alert + sg * 10 * D * flat; flop.xRot += 10 * D * tw * Mth.sin(age * 2) - 6 * D * amt * Mth.sin(TAU * ph * 2);
		flopTip.xRot += -8 * D * amt * Mth.sin(TAU * ph * 2 + 1);
	}

	/** 클라 쪽 자세 가중치 (엔티티가 들고 있음): 매 틱 목표로 부드럽게 다가가고, 그리기는 틱 사이를 보간 */
	public static final class State {
		public static final int SIT = 0, LIE = 1, BELLY = 2, BARK = 3, GROWL = 4, EAT = 5, DRINK = 6, WHINE = 7, SNIFF = 8, WARY = 9, PET = 10, PANT = 11, RUN = 12, LVL = 13, N = 14;
		private final float[] cur = new float[N], prev = new float[N];
		public final float[] target = new float[N];
		public float barkAt = -100, biteAt = -100;
		public void tick() {
			for (int i = 0; i < N; i++) {
				prev[i] = cur[i];
				float r = i == RUN ? 0.35F : i == BELLY || i == LIE || i == SIT ? 0.16F : 0.22F;
				cur[i] += (target[i] - cur[i]) * r;
			}
		}
		public float get(int i, float pt) { return Mth.lerp(pt, prev[i], cur[i]); }
		/** 짖는 순간 1 → 5틱 동안 0 */
		public float pulse(float now) { float t = now - barkAt; return t < 0 || t > 5 ? 0 : t < 1 ? t : 1 - (t - 1) / 4; }
		/** 달려들어 물기: 10틱 동안 */
		public float bite(float now) { float t = now - biteAt; return t < 0 || t > 10 ? 0 : Mth.sin(t / 10 * Mth.PI); }
	}
}
