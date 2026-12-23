package com.example.encroach.client.npc;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.HumanRig;
import com.example.encroach.compat.ZcGear;
import com.example.encroach.entity.npc.PmcEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

/**
 * ACR 대원: 사람 모델(머리·몸통·양팔·양다리) + 관절 애니메이션(PmcAnimTable, tools/pmc_anim.py 와 같은 계산)
 *  + 병과마다 4종 스킨 + ZeroContact 장비(헬멧·방탄복은 갑옷 층, 마스크·리그·배낭·전투복은 Curios 렌더러).
 * 관절: HumanRig.Skeleton 계층( — Root·Torso·Chest·Head·Shoulder·Arm·Hand·Tool·Thigh·Leg) — 몸통 위·아래 두 덩어리 · 팔꿈치 ×2 · 엉덩이·무릎 ×2 · 몸 전체 — 팔·다리는 6px 두 마디(스킨 배치는 플레이어 형식 그대로).
 * 전투복은 스킨이 맡고(관절 따라 굽음), ZeroContact 는 헬멧·방탄복·마스크·리그·배낭·판·완장만 입음.
 */
public class PmcRenderer extends HumanoidMobRenderer<PmcEntity, PmcRenderer.PmcModel> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(EncroachMod.id("acr"), "main");

    /** 바닐라 사람 + 팔·다리를 위·아래 마디로 (아래 마디는 위 마디의 자식, 팔꿈치 4px·무릎 6px 아래) */
    public static LayerDefinition createLayer() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        CubeDeformation J = new CubeDeformation(-0.05F), JU = new CubeDeformation(-0.08F, -0.05F, -0.05F), LO = new CubeDeformation(-0.02F, 0, 0);
        // 관절(요구 #178): 위 · 아래 마디가 서로 2px 씩 파고드는 채움 상자(JU 위 마디 · J 아래 마디)로 굽힐 때 틈을 메우고, 아래 마디는 좌우를 살짝 안으로(LO, 겹침 깜빡임 없앰)
        PartDefinition ra = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-3, -2, -2, 4, 6, 4).texOffs(40, 22).addBox(-3, 4, -2, 4, 2, 4, JU), PartPose.offset(-5, 2, 0));
        ra.addOrReplaceChild("lower", CubeListBuilder.create().texOffs(40, 22).addBox(-3, 0, -2, 4, 6, 4, LO).texOffs(40, 20).addBox(-3, -2, -2, 4, 2, 4, J), PartPose.offset(0, 4, 0));
        PartDefinition la = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 48).addBox(-1, -2, -2, 4, 6, 4).texOffs(32, 54).addBox(-1, 4, -2, 4, 2, 4, JU), PartPose.offset(5, 2, 0));
        la.addOrReplaceChild("lower", CubeListBuilder.create().texOffs(32, 54).addBox(-1, 0, -2, 4, 6, 4, LO).texOffs(32, 52).addBox(-1, -2, -2, 4, 2, 4, J), PartPose.offset(0, 4, 0));
        PartDefinition rl = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2, 0, -2, 4, 6, 4).texOffs(0, 22).addBox(-2, 6, -2, 4, 2, 4, JU), PartPose.offset(-1.9F, 12, 0));
        rl.addOrReplaceChild("lower", CubeListBuilder.create().texOffs(0, 22).addBox(-2, 0, -2, 4, 6, 4, LO).texOffs(0, 20).addBox(-2, -2, -2, 4, 2, 4, J), PartPose.offset(0, 6, 0));
        PartDefinition ll = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 48).addBox(-2, 0, -2, 4, 6, 4).texOffs(16, 54).addBox(-2, 6, -2, 4, 2, 4, JU), PartPose.offset(1.9F, 12, 0));
        ll.addOrReplaceChild("lower", CubeListBuilder.create().texOffs(16, 54).addBox(-2, 0, -2, 4, 6, 4, LO).texOffs(16, 52).addBox(-2, -2, -2, 4, 2, 4, J), PartPose.offset(0, 6, 0));
        HumanRig.splitBody(root, "body", 16, 16, CubeDeformation.NONE);   // 가슴 관절 (요구 #242)
        return LayerDefinition.create(mesh, 64, 64);
    }

    public PmcRenderer(EntityRendererProvider.Context c) {
        super(c, new PmcModel(c.bakeLayer(LAYER)), 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this, new HumanoidModel<>(c.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                new HumanoidModel<>(c.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), c.getModelManager()));
        this.addLayer(new CurioGear(this));
        this.addLayer(caravan = new CaravanPackLayer(this, c.getModelSet()));   // 캐러밴 상인(상인 변형 2) 배낭 · 필터 · 어깨받이
        this.addLayer(new GangGearLayer(this, c.getModelSet()));               // 갱단 두건 매듭 · 깡통 방독면 · 타이어 보호대 (12/11)
        this.addLayer(new WheelGearLayer(this, c.getModelSet()));              // 갱단 녹슨 바퀴 고글 · 방독면 · 공구 · 휠캡 (12/12)
        this.addLayer(new FangGearLayer(this, c.getModelSet()));
        this.addLayer(new VigiliaGearLayer(this, c.getModelSet()));
        this.addLayer(new VigiliaRobeLayer(this, c.getModelSet()));
        this.addLayer(new GangArmorLayer(this, c.getModelSet()));              // 갱단 방탄복: 갱단 · 역할마다 다른 사제 갑옷 (12/12)               // 갱단 굶주린 송곳니 가죽 망토 · 뼈 · 뿔나팔 · 풀잎 덮개 (12/12)
        this.addLayer(new BossHelmetLayer(this, c.getModelSet()));
        this.addLayer(new SlungGunLayer(this));                                // 비다: 수류탄 던질 때 등에 멘 총 (12/13)             // 보스 헬멧 (12/13 — 비다 = B)
        this.addLayer(new CrowTerminalLayer(this, c.getModelSet()));           // 까마귀 우편 단말기 · 쪽지 (12/11)
    }
    private final CaravanPackLayer caravan;

    @Override
    public void render(PmcEntity e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
        super.render(e, yaw, pt, pose, buf, light);
        caravan.renderGround(e, pt, pose, buf, light);                  // 캐러밴 상인: 땅에 내려놓은 배낭
    }

    @Override
    public ResourceLocation getTextureLocation(PmcEntity e) {
        if (CaravanPackLayer.wears(e) && !e.masked()) return CaravanPackLayer.SKIN_NOMASK;   // 캐러밴 상인이 방독면을 벗음 (12/11)
        if (e.wheel()) return WheelGearLayer.skin(e.look(), Math.floorMod(e.variant(), e.role.variants));   // 갱단 녹슨 바퀴 (12/12)
        if (e.fang()) return FangGearLayer.skin(e.look(), Math.floorMod(e.variant(), e.role.variants));    // 갱단 굶주린 송곳니 (12/12)
        if (e.vigil()) return VigiliaGearLayer.skin(e.look(), Math.floorMod(e.variant(), e.role.variants));   // 갱단 비질리아 (12/12)
        if (e.gang()) return GangGearLayer.skin(e.look(), Math.floorMod(e.variant(), e.role.variants));   // 갱단 잿빛 이빨 (12/11)
        return EncroachMod.id("textures/entity/" + e.role.dir + "/" + e.role.name().toLowerCase() + "_" + Math.floorMod(e.variant(), e.role.variants) + ".png");
    }

    /** 보스 비다: 머리 위 이름표를 절대 안 그림 (겨눠도 · 이름표를 붙여도) — 12/13 사용자 */
    @Override
    protected boolean shouldShowName(PmcEntity e) { return !e.boss() && super.shouldShowName(e); }

    /** 죽을 때 바닐라는 옆으로 90° 넘어짐 — 비다는 쓰러짐 동작(GANG_VIDA_FALL)으로 앞으로 엎어지므로 끔 (12/13) */
    @Override
    protected float getFlipDegrees(PmcEntity e) { return e.boss() ? 0.0F : super.getFlipDegrees(e); }

    /** 몸 전체(루트) 채널: 눕기·업히기·무릎 꿇기 */
    @Override
    protected void setupRotations(PmcEntity e, PoseStack pose, float bob, float yBodyRot, float pt, float scale) {
        super.setupRotations(e, pose, bob, yBodyRot, pt, scale);
        float[] ch = PmcPose.channels(e, pt, 0, 0, e.tickCount + pt, 0, 0);
        this.model.cached = ch;
        float pitch = ch[18], roll = ch[19], dy = ch[20], dz = ch[21], yaw = ch[22];
        if (pitch == 0 && roll == 0 && dy == 0 && dz == 0 && yaw == 0) return;
        pose.translate(0, dy / 16.0F, -dz / 16.0F);
        if (yaw != 0) pose.mulPose(Axis.YP.rotationDegrees(-yaw));
        if (pitch != 0) pose.mulPose(Axis.XP.rotationDegrees(-pitch));
        if (roll != 0) pose.mulPose(Axis.ZP.rotationDegrees(-roll));
    }

    public static class PmcModel extends HumanoidModel<PmcEntity> {
        float[] cached;
        final ModelPart rArmLo, lArmLo, rLegLo, lLegLo;
        public PmcModel(ModelPart root) {
            super(root);
            rArmLo = this.rightArm.getChild("lower"); lArmLo = this.leftArm.getChild("lower");
            rLegLo = this.rightLeg.getChild("lower"); lLegLo = this.leftLeg.getChild("lower");
        }

        /** 손에 든 것(총·수류탄·약)은 아래팔 끝에 — 바닐라는 어깨에서 10px 를 가정하므로 팔꿈치(4px)에서 4px 되돌려 맞춤 */
        @Override
        public void translateToHand(HumanoidArm side, PoseStack pose) {
            boolean r = side == HumanoidArm.RIGHT;
            (r ? this.rightArm : this.leftArm).translateAndRotate(pose);
            (r ? rArmLo : lArmLo).translateAndRotate(pose);
            pose.translate(0.0F, -4.0F / 16.0F, 0.0F);
        }

        @Override
        public void setupAnim(PmcEntity e, float ls, float la, float age, float headYaw, float headPitch) {
            super.setupAnim(e, ls, la, age, headYaw, headPitch);
            this.hat.visible = BossHelmetLayer.helmetOf(e) < 0;                    // 보스 헬멧이 머리 겉 층(모자층)을 덮음 (12/13)
            float[] ch = PmcPose.channels(e, age - e.tickCount, ls, la, age, headYaw, headPitch);
            apply(ch);
        }

        /** 채널(도) → EF 관절 계층(HumanRig.Skeleton) → 순운동학 → 모델 부위 (요구 #243). tools 미리보기(acr.py frame)와 같은 계산 */
        void apply(float[] ch) {
            HumanRig.Skeleton sk = HumanRig.Skeleton.fromChannels(ch, false);
            sk.apply(this.head, this.body, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
            com.example.encroach.client.SkinnedBody.set(this, sk);                 // 살 메시로 그림 (요구 #248)
            this.hat.copyFrom(this.head);
        }
    }

    /**
     * ZeroContact Curios 장비(마스크·리그·배낭·판·전투복·완장) 그리기.
     * Curios 가 이미 이 렌더러에 자기 층을 붙였으면(모든 생물에 붙이는 설정) 겹치지 않게 아무것도 안 함.
     */
    static class CurioGear extends RenderLayer<PmcEntity, PmcModel> {
        private final PmcRenderer owner;
        private Boolean foreign;
        private static Method getRenderer, render;
        private static Constructor<?> slotCtx;
        private static boolean broken;
        CurioGear(PmcRenderer p) { super(p); this.owner = p; }

        @Override
        public void render(PoseStack pose, MultiBufferSource buf, int light, PmcEntity e, float ls, float la, float pt, float age, float hy, float hp) {
            if (broken || !ZcGear.loaded()) return;
            if (foreign == null) foreign = owner.layers.stream().anyMatch(l -> l != this && l.getClass().getName().toLowerCase().contains("curio"));
            if (foreign) return;
            try {
                if (getRenderer == null) {
                    Class<?> reg = Class.forName("top.theillusivec4.curios.api.client.CuriosRendererRegistry");
                    getRenderer = reg.getMethod("getRenderer", Item.class);
                    Class<?> sc = Class.forName("top.theillusivec4.curios.api.SlotContext");
                    slotCtx = sc.getConstructor(String.class, LivingEntity.class, int.class, boolean.class, boolean.class);
                    Class<?> cr = Class.forName("top.theillusivec4.curios.api.client.ICurioRenderer");
                    for (Method m : cr.getMethods()) if (m.getName().equals("render") && m.getParameterCount() == 12) render = m;
                }
                for (String slot : ZcGear.CURIO_SLOTS) {
                    ItemStack s = ZcGear.get(e, slot);
                    if (s.isEmpty()) continue;
                    Optional<?> r = (Optional<?>) getRenderer.invoke(null, s.getItem());
                    if (r.isEmpty()) continue;
                    Object ctx = slotCtx.newInstance(slot, e, 0, false, true);
                    pose.pushPose();
                    render.invoke(r.get(), s, ctx, pose, (RenderLayerParent<?, ?>) owner, buf, light, ls, la, pt, age, hy, hp);
                    pose.popPose();
                }
            } catch (Throwable t) {
                broken = true;
                com.mojang.logging.LogUtils.getLogger().warn("ACR: Curios 장비 그리기 실패 — 꺼 둠 ({})", t.toString());
            }
        }
    }
}
