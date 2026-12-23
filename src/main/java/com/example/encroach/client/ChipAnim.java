package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.item.GaugeItem;
import com.example.encroach.item.ModItems;
import com.example.encroach.item.SkillChipItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/**
 * 데이터칩 읽기 1인칭 동작 (단계는 SkillChipItem.phase: 앞 0.30·뒤 0.26 은 고정 시간, 가운데 읽는 구간만 칩 길이에 맞춰 늘어남)
 *   0.00~0.10  왼손이 잠식 측정기를 들어 화면을 내 쪽으로, 오른손은 칩을 들어 올림
 *   0.10~0.19  칩 접점을 단말기 오른쪽 옆 슬롯 입구에 맞춤
 *   0.19~0.24  꾹 밀어 넣음 → 0.24 딸깍 (단말기가 살짝 밀리고 화면이 움찔)
 *   0.24~0.30  손을 떼고 앞 버튼 쪽으로 (칩은 슬롯에 꽂힌 채 4px 튀어나와 라벨이 보임)
 *   0.30~0.74  버튼을 세 번 누르며 기다림 — 단말기 화면에 'UPLOAD' 와 진행 막대·% (끝나면 DONE)
 *   0.74~0.86  칩 손잡이를 다시 잡아 빼냄 → 0.86~1.00 들어 보고 양팔 내림
 * 키프레임은 tools/chip/anim.py 에서 게임과 같은 변환 순서로 풀어 낸 값 (칩이 슬롯 축에 정확히 맞물림).
 * 3인칭: 양손 모아 드는 자세.
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class ChipAnim {
    private ChipAnim() {}

    private static final float[][] KF_L = {
            {0.000F, -0.1307F, -1.0346F, -0.1606F, 187.9211F, 81.4464F, 1.9723F},
            {0.100F, -0.0507F, -0.4846F, -0.1606F, 187.9211F, 81.4464F, 1.9723F},
            {0.235F, -0.0507F, -0.4846F, -0.1606F, 187.9211F, 81.4464F, 1.9723F},
            {0.245F, -0.0627F, -0.4846F, -0.1686F, 187.9211F, 81.4464F, 1.9723F},
            {0.270F, -0.0507F, -0.4846F, -0.1606F, 187.9211F, 81.4464F, 1.9723F},
            {0.800F, -0.0507F, -0.4846F, -0.1606F, 187.9211F, 81.4464F, 1.9723F},
            {0.820F, -0.0627F, -0.4846F, -0.1686F, 187.9211F, 81.4464F, 1.9723F},
            {0.850F, -0.0507F, -0.4846F, -0.1606F, 187.9211F, 81.4464F, 1.9723F},
            {0.900F, -0.0507F, -0.4846F, -0.1606F, 187.9211F, 81.4464F, 1.9723F},
            {1.000F, -0.1307F, -1.0346F, -0.1606F, 187.9211F, 81.4464F, 1.9723F}};
    private static final float[][] KF_R = {
            {0.000F, 0.9838F, -1.2415F, -0.3982F, -111.5115F, 36.1260F, 195.0000F},
            {0.100F, 0.8338F, -0.6915F, -0.4482F, -111.5115F, 36.1260F, 195.0000F},
            {0.160F, 0.7338F, -0.6315F, -0.5482F, -111.5115F, 36.1260F, 170.0000F},
            {0.190F, 0.6411F, -0.6283F, -0.5348F, -111.5115F, 36.1260F, 170.0000F},
            {0.240F, 0.4000F, -0.6200F, -0.5000F, -111.5115F, 36.1260F, 170.0000F},
            {0.270F, 0.4793F, -0.6520F, -0.4686F, -111.5115F, 36.1260F, 170.0000F},
            {0.300F, 0.3835F, -0.6105F, -0.5004F, -97.5801F, 57.5844F, 156.0851F},
            {0.360F, 0.3777F, -0.6073F, -0.5022F, -102.1223F, 59.5228F, 171.8847F},
            {0.400F, 0.3835F, -0.6105F, -0.5004F, -97.5801F, 57.5844F, 156.0851F},
            {0.480F, 0.3835F, -0.6105F, -0.5004F, -97.5801F, 57.5844F, 156.0851F},
            {0.520F, 0.3777F, -0.6073F, -0.5022F, -102.1223F, 59.5228F, 171.8847F},
            {0.560F, 0.3835F, -0.6105F, -0.5004F, -97.5801F, 57.5844F, 156.0851F},
            {0.640F, 0.3835F, -0.6105F, -0.5004F, -97.5801F, 57.5844F, 156.0851F},
            {0.670F, 0.3777F, -0.6073F, -0.5022F, -102.1223F, 59.5228F, 171.8847F},
            {0.700F, 0.3835F, -0.6105F, -0.5004F, -97.5801F, 57.5844F, 156.0851F},
            {0.740F, 0.4793F, -0.6520F, -0.4686F, -111.5115F, 36.1260F, 170.0000F},
            {0.780F, 0.4000F, -0.6200F, -0.5000F, -111.5115F, 36.1260F, 170.0000F},
            {0.860F, 0.7895F, -0.6134F, -0.5262F, -111.5115F, 36.1260F, 170.0000F},
            {0.900F, 0.8495F, -0.5734F, -0.4662F, -111.5115F, 36.1260F, 170.0000F},
            {1.000F, 0.9838F, -1.2415F, -0.3982F, -111.5115F, 36.1260F, 195.0000F}};
    private static final float T_IN = 0.27F, T_OUT = 0.74F, CLICK = 0.24F;
    private static final float[][] EASE_IN = {{0.19F, 0.24F}, {0.30F, 0.36F}, {0.48F, 0.52F}, {0.64F, 0.67F}};

    /** 동작 진행 0~1 (사용 중이 아니면 -1) */
    public static float progress(LivingEntity e, float pt) {
        if (e == null || !e.isUsingItem() || !(e.getUseItem().getItem() instanceof SkillChipItem)) return -1;
        ItemStack st = e.getUseItem();
        int dur = st.getUseDuration(e);
        return SkillChipItem.phase(dur - e.getUseItemRemainingTicks() + Mth.clamp(pt, 0, 1), dur);
    }
    /** 업로드 진행률 0~1 (화면 표시용) */
    private static float reading(LivingEntity e, float pt) {
        ItemStack st = e.getUseItem();
        int dur = st.getUseDuration(e);
        return SkillChipItem.upload(dur - e.getUseItemRemainingTicks() + Mth.clamp(pt, 0, 1), dur);
    }

    private static boolean easeIn(float t0, float t1) {
        for (float[] e : EASE_IN) if (Math.abs(t0 - e[0]) < 1.0E-3F && Math.abs(t1 - e[1]) < 1.0E-3F) return true;
        return false;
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

    private static void armPose(PoseStack ps, float[] p, int s) {
        ps.translate(p[0] * s, p[1], p[2]);
        ps.mulPose(Axis.YP.rotationDegrees(p[3] * s));
        ps.mulPose(Axis.XP.rotationDegrees(p[4]));
        ps.mulPose(Axis.YP.rotationDegrees(p[5] * s));
    }
    private static void handToItem(PoseStack ps, boolean left) {
        ps.mulPose(Axis.XP.rotationDegrees(-90.0F));
        ps.mulPose(Axis.YP.rotationDegrees(180.0F));
        ps.translate((left ? -1 : 1) / 16.0F, 0.125F, -0.625F);
    }
    /** 단말기 모델의 3인칭 손 표시 자세(thirdperson_*hand: 이동 0,2.5,1.5 / 회전 -10,0,0 / 크기 0.6) → 모델 블록 좌표(0~1) */
    private static void termModelSpace(PoseStack ps) {
        ps.translate(0, 2.5F / 16, 1.5F / 16);
        ps.mulPose(Axis.XP.rotationDegrees(-10));
        ps.scale(0.6F, 0.6F, 0.6F);
        ps.translate(-0.5F, -0.5F, -0.5F);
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

    /** 칩을 꽂을 단말기: 잠식 측정기 (의료 단말기는 손목시계라 칩 슬롯이 없음) */
    private static ItemStack terminal(LocalPlayer p) {
        for (ItemStack s : p.getInventory().items) if (s.getItem() instanceof GaugeItem) return s;
        for (ItemStack s : p.getInventory().offhand) if (s.getItem() instanceof GaugeItem) return s;
        return new ItemStack(ModItems.GAUGE.get());
    }

    @SubscribeEvent
    public static void onHand(RenderHandEvent e) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        float pt = e.getPartialTick();
        float t = progress(p, pt);
        if (t < 0) return;
        e.setCanceled(true);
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
        float[] pl = sample(KF_L, t), pr = sample(KF_R, t);
        var ir = mc.getEntityRenderDispatcher().getItemInHandRenderer();

        // 단말기를 든 팔 + 단말기
        ps.pushPose();
        armPose(ps, pl, s);
        drawArm(ps, buf, light, offArm, offSleeve, skin);
        handToItem(ps, rightHanded);
        ItemStack term = terminal(p);
        ir.renderItem(p, term, rightHanded ? ItemDisplayContext.THIRD_PERSON_LEFT_HAND : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, rightHanded, ps, buf, light);
        termModelSpace(ps);
        if (t >= T_IN && t <= T_OUT) {                                                      // 슬롯에 꽂힌 칩 (6px 들어가고 손잡이 쪽 4px 튀어나옴)
            ps.pushPose();
            ps.translate(3.4F / 16, 14.0F / 16, 0.4F / 16);
            ps.mulPose(Axis.ZP.rotationDegrees(-90));
            ps.translate(0.5F, 0.5F, 0.5F);
            mc.getItemRenderer().renderStatic(p.getUseItem(), ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, ps, buf, p.level(), 0);
            ps.popPose();
        }
        if (t >= CLICK && t <= 0.82F) screen(ps, buf, mc.font, t, reading(p, pt), p.tickCount + pt);
        ps.popPose();

        // 칩을 든 팔 + 칩 (꽂혀 있는 동안엔 빈손)
        ps.pushPose();
        armPose(ps, pr, s);
        drawArm(ps, buf, light, useArm, useSleeve, skin);
        if (t < T_IN || t > T_OUT) {
            handToItem(ps, !rightHanded);
            ir.renderItem(p, p.getUseItem(), rightHanded ? ItemDisplayContext.THIRD_PERSON_RIGHT_HAND : ItemDisplayContext.THIRD_PERSON_LEFT_HAND, !rightHanded, ps, buf, light);
        }
        ps.popPose();
    }

    /** 단말기 화면(모델 x 6~10, y 5.5~10, 앞면 z 9.6) 위에 읽기 상태를 글자로 */
    private static void screen(PoseStack ps, MultiBufferSource buf, Font font, float t, float read, float time) {
        ps.pushPose();
        ps.translate(6.25F / 16, 9.75F / 16, 9.63F / 16);
        float k = 0.0048F;                                                                    // 화면 폭(4px)에 글자 약 8자
        ps.scale(k, -k, k);
        int cyan = 0xFF8AF0FF, dim = 0xFF3A98AC;
        boolean recog = t < 0.30F;
        boolean done = read >= 1;
        if (done) cyan = 0xFF7CFFB0;
        String l1 = recog ? ((int) (time / 4) % 2 == 0 ? "CHIP" : "") : done ? "DONE" : "UPLOAD";
        int pct = Math.round(read * 100);
        int bars = Math.round(read * 7);
        String l2 = recog ? "SCAN.." : "#".repeat(bars) + "-".repeat(7 - bars);
        String l3 = recog ? "" : done ? "OK" : pct + "%";
        font.drawInBatch(l1, 0, 0, cyan, false, ps.last().pose(), buf, Font.DisplayMode.POLYGON_OFFSET, 0, 0xF000F0);
        font.drawInBatch(l2, 0, 11, recog ? dim : cyan, false, ps.last().pose(), buf, Font.DisplayMode.POLYGON_OFFSET, 0, 0xF000F0);
        font.drawInBatch(l3, 0, 22, cyan, false, ps.last().pose(), buf, Font.DisplayMode.POLYGON_OFFSET, 0, 0xF000F0);
        ps.popPose();
    }

    /** 꽂는 순간 화면 움찔 */
    @SubscribeEvent
    public static void camera(ViewportEvent.ComputeCameraAngles e) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.options.getCameraType() != CameraType.FIRST_PERSON) return;
        float t = progress(p, (float) e.getPartialTick());
        if (t < CLICK - 0.005F || t > CLICK + 0.04F) return;
        float w = (t - (CLICK - 0.005F)) / 0.045F;
        float k = Mth.sin(w * Mth.PI) * (1 - w);
        e.setPitch(e.getPitch() + k * 1.2F);
        e.setRoll(e.getRoll() + k * 1.0F);
    }

    private static final IClientItemExtensions EXT = new IClientItemExtensions() {
        @Override
        public HumanoidModel.ArmPose getArmPose(LivingEntity e, InteractionHand hand, ItemStack stack) {
            return e.isUsingItem() && e.getUsedItemHand() == hand ? HumanoidModel.ArmPose.CROSSBOW_HOLD : null;
        }
    };

    @SubscribeEvent
    public static void registerExtensions(RegisterClientExtensionsEvent e) { e.registerItem(EXT, ModItems.SKILL_CHIP.get()); }
}
