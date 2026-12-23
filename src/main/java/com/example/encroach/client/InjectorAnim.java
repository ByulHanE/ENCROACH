package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.item.InjectorItem;
import com.example.encroach.item.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * 인젝터 1인칭 동작 (사용 시간 2.8초를 0~1 로):
 *   0.00~0.13  왼팔뚝을 앞으로 내밀며 안쪽(손바닥 쪽) 피부가 오른쪽 위를 보게 비틀고, 오른손은 인젝터를 들어 올림
 *   0.13~0.24  인젝터를 옆으로 들고 엄지로 안전 뚜껑을 튕김
 *   0.24~0.41  팔 안쪽에 겨눠 피부에 수직으로 대고 → 꾹 찌름 (가속) + 화면 움찔
 *   0.41~0.70  누른 채 약물 주입 (손 떨림, 0.55 부터 약물 창이 빔)
 *   0.70~0.83  떼어 들어 올림
 *   0.83~0.88  손목을 젖혔다가 휙 → 0.865 에 손을 떠난 인젝터가 빙글빙글 날아감
 *   0.88~1.00  양팔 내림
 * 팔은 플레이어 스킨으로 직접 그림(RenderHandEvent 를 가로챔). 키프레임은 tools/injector/anim2.py 에서
 * 같은 변환 순서로 시뮬레이션해, 바늘 끝이 왼팔 안쪽 면에 수직으로 닿도록 풀어 낸 값.
 * 3인칭: 양손 모아 드는 자세.
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class InjectorAnim {
    private InjectorAnim() {}

    /** {t, x, y, z, yaw, pitch, roll} — 위치는 시점 기준(블록), 회전은 Y(yaw)·X(pitch)·Y(roll) 순서. 오른손잡이 기준 */
    private static final float[][] KF_L = {
            {0.000F, -0.3891F, -0.9512F, -0.3470F, 163.4762F, 70.8860F, 331.5000F},
            {0.130F, -0.2891F, -0.4012F, -0.3970F, 163.4762F, 70.8860F, 331.5000F},
            {0.390F, -0.2891F, -0.4012F, -0.3970F, 163.4762F, 70.8860F, 331.5000F},
            {0.420F, -0.2951F, -0.4112F, -0.3970F, 163.4762F, 70.8860F, 331.5000F},
            {0.720F, -0.2951F, -0.4112F, -0.3970F, 163.4762F, 70.8860F, 331.5000F},
            {0.800F, -0.2891F, -0.4012F, -0.3970F, 163.4762F, 70.8860F, 331.5000F},
            {0.880F, -0.2891F, -0.4012F, -0.3970F, 163.4762F, 70.8860F, 331.5000F},
            {1.000F, -0.3891F, -0.9512F, -0.3470F, 163.4762F, 70.8860F, 331.5000F}};
    private static final float[][] KF_R = {
            {0.000F, 0.6771F, -1.4328F, -0.5362F, -294.1405F, 332.1622F, 135.5895F},
            {0.130F, 0.3126F, -0.6720F, -0.6173F, -175.7154F, 379.3823F, 67.7222F},
            {0.190F, 0.3126F, -0.6720F, -0.6173F, -175.7154F, 379.3823F, 67.7222F},
            {0.210F, 0.3126F, -0.6720F, -0.6173F, -175.7154F, 379.3823F, 83.7222F},
            {0.240F, 0.3126F, -0.6720F, -0.6173F, -175.7154F, 379.3823F, 67.7222F},
            {0.310F, 0.4470F, -0.5727F, -0.5294F, -82.8953F, 389.8486F, -34.9013F},
            {0.370F, 0.4043F, -0.5914F, -0.5593F, -86.6010F, 389.2900F, -26.6090F},
            {0.410F, 0.3714F, -0.6134F, -0.5755F, -86.5706F, 389.9208F, -26.5705F},
            {0.450F, 0.3655F, -0.6162F, -0.5784F, -86.6476F, 389.9978F, -26.4943F},
            {0.700F, 0.3655F, -0.6162F, -0.5784F, -86.6476F, 389.9978F, -26.4943F},
            {0.770F, 0.4668F, -0.5617F, -0.5287F, -85.7243F, 388.4607F, -27.4803F},
            {0.830F, 0.2302F, -0.6730F, -0.7500F, -78.7028F, 343.3669F, -42.6507F},
            {0.880F, 0.2011F, -0.5501F, -0.5089F, -199.4466F, 408.7021F, -39.6838F},
            {1.000F, 0.4398F, -1.1075F, -0.2688F, -164.7382F, 424.8834F, -47.2358F}};
    private static final float T_REL = 0.865F, EMPTY_AT = 0.55F, JAB = 0.41F;
    /** 손 기준 틀에서 인젝터 몸통 가운데 (모델 display thirdperson 값으로 계산) */
    private static final Vector3f ITEM_CENTER = new Vector3f(0.0F, -0.125F, 0.0625F);

    public static float progress(LivingEntity e, float pt) {
        if (e == null || !e.isUsingItem() || !(e.getUseItem().getItem() instanceof InjectorItem)) return -1;
        return Mth.clamp((InjectorItem.USE_TICKS - e.getUseItemRemainingTicks() + pt) / InjectorItem.USE_TICKS, 0.0F, 1.0F);
    }

    private static boolean easeIn(float t0, float t1) {
        return Math.abs(t0 - 0.37F) < 1.0E-3F && Math.abs(t1 - 0.41F) < 1.0E-3F || Math.abs(t0 - 0.83F) < 1.0E-3F && Math.abs(t1 - 0.88F) < 1.0E-3F;
    }

    private static float[] sample(float[][] kf, float t) {
        float[] o = new float[6];
        for (int i = 0; i < kf.length - 1; i++) {
            float[] a = kf[i], b = kf[i + 1];
            if (t <= b[0] || i == kf.length - 2) {
                float u = b[0] == a[0] ? 0 : Mth.clamp((t - a[0]) / (b[0] - a[0]), 0, 1);
                u = easeIn(a[0], b[0]) ? u * u : u * u * (3 - 2 * u);
                for (int j = 0; j < 6; j++) o[j] = Mth.lerp(u, a[j + 1], b[j + 1]);
                return o;
            }
        }
        return o;
    }

    private static float[] right(float t) {
        float[] p = sample(KF_R, t);
        if (t > 0.45F && t < 0.70F) { float w = t * 120; p[0] += Mth.sin(w * 1.7F) * 0.0016F; p[1] += Mth.sin(w * 2.3F) * 0.0016F; }
        return p;
    }

    /** 팔 자세 (s = 1 오른손잡이, -1 왼손잡이: 좌우 거울) */
    private static void armPose(PoseStack ps, float[] p, int s) {
        ps.translate(p[0] * s, p[1], p[2]);
        ps.mulPose(Axis.YP.rotationDegrees(p[3] * s));
        ps.mulPose(Axis.XP.rotationDegrees(p[4]));
        ps.mulPose(Axis.YP.rotationDegrees(p[5] * s));
    }

    private static void armPose(Matrix4f m, float[] p, int s) {
        m.translate(p[0] * s, p[1], p[2]);
        m.rotate(Axis.YP.rotationDegrees(p[3] * s));
        m.rotate(Axis.XP.rotationDegrees(p[4]));
        m.rotate(Axis.YP.rotationDegrees(p[5] * s));
    }

    /** 손 → 쥔 물건 (3인칭 ItemInHandLayer 와 같음) */
    private static void handToItem(PoseStack ps, boolean left) {
        ps.mulPose(Axis.XP.rotationDegrees(-90.0F));
        ps.mulPose(Axis.YP.rotationDegrees(180.0F));
        ps.translate((left ? -1 : 1) / 16.0F, 0.125F, -0.625F);
    }

    private static void drawArm(PoseStack ps, MultiBufferSource buf, int light, ModelPart arm, ModelPart sleeve, ResourceLocation skin) {
        float x = arm.x, y = arm.y, z = arm.z, xr = arm.xRot, yr = arm.yRot, zr = arm.zRot;
        float sx = sleeve.x, sy = sleeve.y, sz = sleeve.z, sxr = sleeve.xRot, syr = sleeve.yRot, szr = sleeve.zRot;
        arm.setPos(0, 0, 0); arm.setRotation(0, 0, 0);
        sleeve.setPos(0, 0, 0); sleeve.setRotation(0, 0, 0);
        arm.render(ps, buf.getBuffer(RenderType.entitySolid(skin)), light, OverlayTexture.NO_OVERLAY);
        sleeve.render(ps, buf.getBuffer(RenderType.entityTranslucent(skin)), light, OverlayTexture.NO_OVERLAY);
        arm.setPos(x, y, z); arm.setRotation(xr, yr, zr);
        sleeve.setPos(sx, sy, sz); sleeve.setRotation(sxr, syr, szr);
    }

    @SubscribeEvent
    public static void onHand(RenderHandEvent e) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        float t = progress(p, e.getPartialTick());
        if (t < 0) return;
        e.setCanceled(true);                                                       // 두 손 모두 바닐라 대신 직접 그림
        if (e.getHand() != InteractionHand.MAIN_HAND) return;
        if (!(mc.getEntityRenderDispatcher().getRenderer(p) instanceof PlayerRenderer r)) return;
        PlayerModel<AbstractClientPlayer> m = r.getModel();
        ResourceLocation skin = p.getSkin().texture();
        PoseStack ps = e.getPoseStack();
        MultiBufferSource buf = e.getMultiBufferSource();
        int light = e.getPackedLight();
        boolean rightHanded = p.getMainArm() == HumanoidArm.RIGHT;
        int s = rightHanded ? 1 : -1;
        ModelPart useArm = rightHanded ? m.rightArm : m.leftArm, useSleeve = rightHanded ? m.rightSleeve : m.leftSleeve;
        ModelPart offArm = rightHanded ? m.leftArm : m.rightArm, offSleeve = rightHanded ? m.leftSleeve : m.rightSleeve;

        ps.pushPose();                                                             // 주사 맞는 팔
        armPose(ps, sample(KF_L, t), s);
        drawArm(ps, buf, light, offArm, offSleeve, skin);
        ps.popPose();

        float[] pr = right(t);
        ps.pushPose();                                                             // 주사 놓는 팔
        armPose(ps, pr, s);
        drawArm(ps, buf, light, useArm, useSleeve, skin);
        ps.popPose();

        ItemStack stack = p.getUseItem();
        HumanoidArm side = rightHanded ? HumanoidArm.RIGHT : HumanoidArm.LEFT;
        ps.pushPose();
        if (t < T_REL) {
            armPose(ps, pr, s);
            handToItem(ps, !rightHanded);
        } else {                                                                   // 손을 떠나 날아가는 인젝터
            float dt = (t - T_REL) * InjectorItem.USE_TICKS / 20.0F;
            Matrix4f rel = new Matrix4f();
            armPose(rel, right(T_REL), s);
            rel.rotate(Axis.XP.rotationDegrees(-90.0F)).rotate(Axis.YP.rotationDegrees(180.0F)).translate((rightHanded ? 1 : -1) / 16.0F, 0.125F, -0.625F);
            Vector3f c = rel.transformPosition(new Vector3f(ITEM_CENTER));
            ps.translate(1.5F * dt * s, 1.1F * dt - 4.9F * dt * dt, -0.35F * dt);
            ps.translate(c.x, c.y, c.z);
            ps.mulPose(Axis.ZP.rotationDegrees(-1100.0F * dt * s));
            ps.mulPose(Axis.XP.rotationDegrees(300.0F * dt));
            ps.translate(-c.x, -c.y, -c.z);
            armPose(ps, right(T_REL), s);
            handToItem(ps, !rightHanded);
        }
        mc.getEntityRenderDispatcher().getItemInHandRenderer().renderItem(p, stack,
                rightHanded ? ItemDisplayContext.THIRD_PERSON_RIGHT_HAND : ItemDisplayContext.THIRD_PERSON_LEFT_HAND, !rightHanded, ps, buf, light);
        ps.popPose();
    }

    /** 찌르는 순간 화면 움찔 */
    @SubscribeEvent
    public static void camera(ViewportEvent.ComputeCameraAngles e) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.options.getCameraType() != CameraType.FIRST_PERSON) return;
        float t = progress(p, (float) e.getPartialTick());
        if (t < JAB - 0.01F || t > JAB + 0.08F) return;
        float w = (t - (JAB - 0.01F)) / 0.09F;
        float k = Mth.sin(w * Mth.PI) * (1 - w);
        e.setPitch(e.getPitch() + k * 2.6F);
        e.setRoll(e.getRoll() - k * 2.0F);
    }

    private static Item[] items() { return ModItems.injectors().stream().map(d -> (Item) d.get()).toArray(Item[]::new); }

    private static final IClientItemExtensions EXT = new IClientItemExtensions() {
        @Override
        public HumanoidModel.ArmPose getArmPose(LivingEntity e, InteractionHand hand, ItemStack stack) {
            return e.isUsingItem() && e.getUsedItemHand() == hand ? HumanoidModel.ArmPose.CROSSBOW_HOLD : null;
        }
    };

    @SubscribeEvent
    public static void registerExtensions(RegisterClientExtensionsEvent e) { e.registerItem(EXT, items()); }

    /** 약물 창: 주입이 반쯤 지나면 빔 (모델 overrides encroach:dose) */
    @SubscribeEvent
    public static void setup(FMLClientSetupEvent e) {
        e.enqueueWork(() -> {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(EncroachMod.MOD_ID, "dose");
            for (Item it : items())
                ItemProperties.register(it, id, (stack, level, ent, seed) -> {
                    if (ent == null || !ent.isUsingItem() || ent.getUseItem() != stack && ent.getItemInHand(ent.getUsedItemHand()) != stack) return 0;
                    return progress(ent, 0) >= EMPTY_AT ? 1 : 0;
                });
        });
    }
}
