package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.PlayerJointConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

/**
 * 플레이어 관절 애니메이션 (요구 #174 — 사람 NPC(PmcRenderer)와 같은 팔꿈치 · 무릎).
 *  모델: PlayerModel.createMesh 끝에서(PlayerModelMeshMixin) 팔 · 소매 · 다리 · 바지를 위 · 아래 마디(6px)로 나눔 — 아래 마디 = 자식 "lower"
 *        (팔꿈치는 어깨 회전 중심에서 4px 아래, 무릎은 6px 아래, 스킨 배치는 플레이어 형식 그대로).
 *  자세: setupAnim 끝에서(PlayerModelSmokeMixin) 걸음 · 달리기 · 웅크림 · 점프 · 탈것 · 손에 든 것에 따라 굽힘. 활 · 쇠뇌 · 총(TaCZ) 조준처럼 팔을 곧게 뻗는 자세면 팔꿈치 0.
 *  손에 든 아이템은 아래팔 끝으로(PlayerModelHandMixin).
 *  관절 계층 = HumanRig.Skeleton (요구 #242 · #243 · #248) — finish() 에서 순운동학으로 위치 계산.
 *  3인칭 · 다른 플레이어 · 인벤토리 화면에서만 굽힘: RenderPlayerEvent.Pre ~ Post 사이에서만 계산하고 Post 에서 0 으로 되돌림
 *  → 1인칭 손(바닐라 · 다른 모드가 팔을 그대로 그리는 경우)은 곧은 팔 그대로.
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class PlayerJoints {
    private PlayerJoints() {}
    public static final String LOWER = "lower";
    /** 관절 채움(요구 #178): 위 · 아래 마디가 서로 2px 씩 파고드는 상자 — 굽힐 때 팔꿈치 · 무릎 뒤로 벌어지는 틈(속이 비쳐 보이던 곳)을
     *  이어지는 스킨 줄 무늬로 채움. 곧을 땐 상대 마디 속에 숨도록 FILL 만큼 안으로 (같은 면 겹침 깜빡임 없음) */
    private static final float FILL = 0.05F, FILL_UP = 0.08F;
    /** 아래 마디 좌우 면을 살짝 안으로: 굽힌 안쪽에서 위 · 아래 마디가 겹칠 때 같은 면이 깜빡이던 것(z-fighting) 없앰 */
    private static final float INSET = 0.02F;
    private static int depth;

    // ---------------------------------------------------------------- 모델: 팔 · 다리를 두 마디로
    public static void split(MeshDefinition mesh, CubeDeformation g, boolean slim) {
        PartDefinition root = mesh.getRoot();
        int w = slim ? 3 : 4;
        float ay = slim ? 2.5F : 2.0F;
        CubeDeformation s = g.extend(0.25F);
        arm(root, "right_arm", 40, 16, slim ? -2 : -3, w, -5, ay, g);
        arm(root, "left_arm", 32, 48, -1, w, 5, ay, g);
        arm(root, "right_sleeve", 40, 32, slim ? -2 : -3, w, -5, ay, s);
        arm(root, "left_sleeve", 48, 48, -1, w, 5, ay, s);
        leg(root, "right_leg", 0, 16, -1.9F, g);
        leg(root, "left_leg", 16, 48, 1.9F, g);
        leg(root, "right_pants", 0, 32, -1.9F, s);
        leg(root, "left_pants", 0, 48, 1.9F, s);
        HumanRig.splitBody(root, "body", 16, 16, g);                    // 가슴 관절 (요구 #242)
        HumanRig.splitBody(root, "jacket", 16, 32, s);
    }
    private static void arm(PartDefinition root, String name, int u, int v, float x0, int w, float px, float py, CubeDeformation g) {
        PartDefinition up = root.addOrReplaceChild(name, CubeListBuilder.create().texOffs(u, v).addBox(x0, -2, -2, w, 6, 4, g)
                .texOffs(u, v + 6).addBox(x0, 4, -2, w, 2, 4, g.extend(-FILL_UP, -FILL, -FILL)), PartPose.offset(px, py, 0));
        up.addOrReplaceChild(LOWER, CubeListBuilder.create().texOffs(u, v + 6).addBox(x0, 0, -2, w, 6, 4, g.extend(-INSET, 0, 0))
                .texOffs(u, v + 4).addBox(x0, -2, -2, w, 2, 4, g.extend(-FILL)), PartPose.offset(0, 4, 0));
    }
    private static void leg(PartDefinition root, String name, int u, int v, float px, CubeDeformation g) {
        PartDefinition up = root.addOrReplaceChild(name, CubeListBuilder.create().texOffs(u, v).addBox(-2, 0, -2, 4, 6, 4, g)
                .texOffs(u, v + 6).addBox(-2, 6, -2, 4, 2, 4, g.extend(-FILL_UP, -FILL, -FILL)), PartPose.offset(px, 12, 0));
        up.addOrReplaceChild(LOWER, CubeListBuilder.create().texOffs(u, v + 6).addBox(-2, 0, -2, 4, 6, 4, g.extend(-INSET, 0, 0))
                .texOffs(u, v + 4).addBox(-2, -2, -2, 4, 2, 4, g.extend(-FILL)), PartPose.offset(0, 6, 0));
    }
    public static ModelPart lower(ModelPart p) { return p.hasChild(LOWER) ? p.getChild(LOWER) : null; }
    /** 아래 마디 굽힘. 위치 · 크기도 처음대로 되돌림 (#274: 3인칭 관절 계층(HumanRig.apply)이 아래 마디 위치를 옮겨 놓은 채로 남아,
     *  그 뒤 1인칭 팔(TaCZ 총 · 바닐라 손)을 그릴 때 아래팔 · 손이 엉뚱한 곳에 떠 있던 것 — 셰이더 그림자 · 인벤토리 미리보기 등에서 3인칭을 먼저 그림) */
    private static void bend(ModelPart p, float rad) { ModelPart lo = lower(p); if (lo != null) { lo.resetPose(); lo.xRot = rad; lo.yRot = 0; lo.zRot = 0; } }
    /** 한 팔 · 다리(또는 소매 · 바지)의 아래 마디 굽힘 (파쿠르 자세 등, 라디안) */
    public static void bendPart(ModelPart p, float rad) { bend(p, rad); }
    /** 아래 마디를 모두 곧게 */
    public static void straighten(PlayerModel<?> m) {
        bend(m.rightArm, 0); bend(m.leftArm, 0); bend(m.rightSleeve, 0); bend(m.leftSleeve, 0);
        bend(m.rightLeg, 0); bend(m.leftLeg, 0); bend(m.rightPants, 0); bend(m.leftPants, 0);
        straightBody(m.body); straightBody(m.jacket);
    }

    // ---------------------------------------------------------------- 관절 계층 (요구 #242 · #243, HumanRig)
    /**
     * 자세 계산 마지막(파쿠르 · 담배 뒤, 3인칭만): 지금 부위 각도를 관절 계층(HumanRig.Skeleton)으로 옮겨
     * 순운동학으로 위치를 다시 냄 — 팔은 어깨(가슴)에, 머리는 목(가슴)에, 다리는 엉덩이(루트)에 매달려 따라감.
     * pose: 관절 회전을 더 얹는 곳(총 자세 등, 없으면 null). 소매 · 바지 · 모자 · 겉옷 층도 맞춤.
     */
    public static void finish(PlayerModel<?> m, LivingEntity e) { finish(m, e, null); }
    /** + 3인칭 총기 동작(요구 #244, client.gun.GunAnim) — age · 시선(도)은 setupAnim 인자 그대로 */
    public static void finish(PlayerModel<?> m, LivingEntity e, float age, float headYaw, float headPitch) {
        if (depth > 0 && PedalAnim.riding(e)) {                                          // 페달 자전거 (12/10 · 69): 다리 = 페달 · 손 = 손잡이
            finish(m, e, sk -> PedalAnim.pose(e, sk));
            return;
        }
        if (depth > 0 && com.example.encroach.client.gun.MedAnim.active(e)) {              // 의료품 사용 동작 (요구 #304)
            if (com.example.encroach.EncroachMod.TACZ) com.example.encroach.client.gun.GunAnim.dropTool(m);
            finish(m, e, sk -> com.example.encroach.client.gun.MedAnim.pose(e, sk, age, headYaw, headPitch));
            return;
        }
        if (depth > 0 && com.example.encroach.EncroachMod.TACZ && com.example.encroach.client.gun.MeleeAnim.active(e)) {   // 잠식 근접무기 3인칭 관절 동작 (12/7)
            finish(m, e, sk -> com.example.encroach.client.gun.MeleeAnim.pose(e, sk, age, m, headYaw, headPitch));
            return;
        }
        if (!com.example.encroach.EncroachMod.TACZ) { finish(m, e, null); return; }      // TaCZ 없으면 총기 동작 클래스를 안 건드림
        finish(m, e, sk -> com.example.encroach.client.gun.GunAnim.pose(e, sk, age, m, headYaw, headPitch));
    }
    public static void finish(PlayerModel<?> m, LivingEntity e, java.util.function.Consumer<HumanRig.Skeleton> pose) {
        if (depth == 0 || lower(m.rightArm) == null || lower(m.body) == null || !PlayerJointConfig.ENABLED.get()) { SkinnedBody.clear(m); return; }
        boolean slim = e instanceof net.minecraft.client.player.AbstractClientPlayer p && p.getSkin().model() == net.minecraft.client.resources.PlayerSkin.Model.SLIM;
        HumanRig.Skeleton sk = HumanRig.Skeleton.fromModel(m.head, m.body, m.rightArm, m.leftArm, m.rightLeg, m.leftLeg, slim);
        if (pose != null) pose.accept(sk);
        sk.apply(m.head, m.body, m.rightArm, m.leftArm, m.rightLeg, m.leftLeg);
        SkinnedBody.set(m, sk);                                                  // 살 메시로 그림 (요구 #248)
        m.hat.copyFrom(m.head);
        sync(m.jacket, m.body);
        sync(m.rightSleeve, m.rightArm); sync(m.leftSleeve, m.leftArm);
        sync(m.rightPants, m.rightLeg); sync(m.leftPants, m.leftLeg);
    }
    private static void sync(ModelPart outer, ModelPart part) {
        outer.copyFrom(part);
        ModelPart a = lower(part), b = lower(outer);
        if (a != null && b != null) b.loadPose(a.storePose());
    }
    private static void straightBody(ModelPart body) {
        ModelPart lo = lower(body);
        if (lo != null) { lo.setPos(0, 6, 0); lo.xRot = 0; lo.yRot = 0; lo.zRot = 0; }
    }

    // ---------------------------------------------------------------- 3인칭에서만
    @SubscribeEvent
    public static void pre(RenderPlayerEvent.Pre e) { depth++; }
    /** 3인칭 플레이어를 그리는 중 */
    public static boolean active() { return depth > 0; }
    @SubscribeEvent
    public static void post(RenderPlayerEvent.Post e) {
        depth = Math.max(0, depth - 1);
        straighten(e.getRenderer().getModel());
        SkinnedBody.clear(e.getRenderer().getModel());
    }

    // ---------------------------------------------------------------- 자세
    public static void apply(PlayerModel<?> m, LivingEntity e, float ls, float la, float age) {
        if (lower(m.rightArm) == null) return;
        straightBody(m.body); straightBody(m.jacket);                           // 몸통 아랫덩어리는 매 프레임 곧게 시작
        if (depth == 0 || !PlayerJointConfig.ENABLED.get()) { straighten(m); return; }
        if (e.isSleeping() || e.isFallFlying() || e.isVisuallySwimming() || e.isAutoSpinAttack()) { straighten(m); return; }
        float run = e.isSprinting() ? 1 : 0, walk = Math.min(1, la);
        float c = Mth.cos(ls * 0.6662F), sn = Mth.sin(ls * 0.6662F);
        double idle = PlayerJointConfig.ELBOW_IDLE.get(), wk = PlayerJointConfig.ELBOW_WALK.get(), sp = PlayerJointConfig.ELBOW_SPRINT.get(), back = PlayerJointConfig.ELBOW_SWING.get();
        // 오른팔은 -c 로 흔들림(앞 = 음수 xRot): 뒤로 갈 때(c 음수 → 오른팔 뒤) 더 굽힘
        float eR = (float) (idle + walk * (wk + run * sp) + walk * back * Math.max(0, -c) * (1 + run));
        float eL = (float) (idle + walk * (wk + run * sp) + walk * back * Math.max(0, c) * (1 + run));
        double hold = PlayerJointConfig.ELBOW_HOLD.get();
        HumanoidArm main = e.getMainArm();
        if (!e.getMainHandItem().isEmpty()) { if (main == HumanoidArm.RIGHT) eR += hold; else eL += hold; }
        if (!e.getOffhandItem().isEmpty()) { if (main == HumanoidArm.RIGHT) eL += hold; else eR += hold; }
        if (m.attackTime > 0) {                                                          // 휘두를 때는 뻗음
            float k = 1 - Mth.sin(Mth.sqrt(m.attackTime) * Mth.PI);
            boolean rightSwing = (e.swingingArm == InteractionHand.MAIN_HAND) == (main == HumanoidArm.RIGHT);
            if (rightSwing) eR *= k; else eL *= k;
        }
        if (straightArm(m.rightArmPose) || gun(e)) eR = 0;
        if (straightArm(m.leftArmPose) || gun(e)) eL = 0;
        double kw = PlayerJointConfig.KNEE_WALK.get(), ks = PlayerJointConfig.KNEE_SPRINT.get();
        float kR = (float) (walk * (kw * Math.max(0, sn) + run * ks * (0.4 + 0.6 * Math.max(0, -c))));     // 앞으로 나올 때 + 달리면 뒤로 차올림
        float kL = (float) (walk * (kw * Math.max(0, -sn) + run * ks * (0.4 + 0.6 * Math.max(0, c))));
        if (m.crouching) { kR += PlayerJointConfig.KNEE_CROUCH.get().floatValue(); kL += PlayerJointConfig.KNEE_CROUCH.get().floatValue(); }
        if (!e.onGround() && !e.isInWater() && !e.isPassenger() && !(e instanceof net.minecraft.world.entity.player.Player pl && pl.getAbilities().flying)) { kR += PlayerJointConfig.KNEE_AIR.get().floatValue(); kL += PlayerJointConfig.KNEE_AIR.get().floatValue(); }
        if (m.riding) { kR = kL = PlayerJointConfig.KNEE_RIDE.get().floatValue(); }
        float sw = 1 - m.swimAmount;
        float d = Mth.DEG_TO_RAD * sw;
        bend(m.rightArm, -eR * d); bend(m.rightSleeve, -eR * d);
        bend(m.leftArm, -eL * d); bend(m.leftSleeve, -eL * d);
        bend(m.rightLeg, kR * d); bend(m.rightPants, kR * d);
        bend(m.leftLeg, kL * d); bend(m.leftPants, kL * d);
    }
    /** 팔을 곧게 뻗어 겨누는 자세 */
    private static boolean straightArm(HumanoidModel.ArmPose p) {
        return p != HumanoidModel.ArmPose.EMPTY && p != HumanoidModel.ArmPose.ITEM;
    }
    /** TaCZ 총을 들고 있음 (총 자세는 TaCZ 가 팔을 직접 잡음) */
    private static boolean gun(LivingEntity e) { return tacz(e.getMainHandItem()) || tacz(e.getOffhandItem()); }
    private static boolean tacz(ItemStack s) { return !s.isEmpty() && "tacz".equals(BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace()); }

    /** 손에 든 아이템: 아래팔 끝으로 (바닐라는 위팔 틀에서 10px 아래를 가정 → 팔꿈치(4px)에서 4px 되돌림) */
    public static void toHand(PlayerModel<?> m, HumanoidArm side, PoseStack pose) {
        ModelPart lo = lower(side == HumanoidArm.RIGHT ? m.rightArm : m.leftArm);
        if (lo == null) return;
        lo.translateAndRotate(pose);
        float[] tq = depth > 0 ? com.example.encroach.client.gun.GunAnim.tool(m, side == HumanoidArm.RIGHT) : null;
        if (tq != null) {                                                    // 총기 동작의 손잡이(Tool) 회전: 손잡이 점을 축으로 (요구 #244)
            float[] g = HumanRig.grip(side == HumanoidArm.RIGHT, false);
            pose.translate(g[0] / 16.0F, g[1] / 16.0F, g[2] / 16.0F);
            pose.mulPose(new org.joml.Quaternionf(tq[0], tq[1], tq[2], tq[3]));
            float k = com.example.encroach.client.gun.GunAnim.meleeTool(m) ? 1.0F : PlayerJointConfig.GUN_SCALE.get().floatValue();   // 총 크기: 손잡이 점 기준으로 줄임 (견착 비율, 요구 #252) — 근접무기는 그대로
            if (k != 1.0F) pose.scale(k, k, k);
            pose.translate(-g[0] / 16.0F, -g[1] / 16.0F, -g[2] / 16.0F);
        }
        pose.translate(0.0F, -4.0F / 16.0F, 0.0F);
    }
}
