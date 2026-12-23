package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.item.GaugeItem;
import com.example.encroach.item.MapChipItem;
import com.example.encroach.item.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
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
import org.joml.Matrix4f;

/**
 * 지역 지도 칩 업로드 1인칭 동작 (요구 #187). 꽂기 · 빼기는 데이터칩과 같고, 가운데가 다름:
 *   0.00~0.27  측정기를 들고 칩을 옆 슬롯에 꽂음 (0.24 딸깍)
 *   0.27~0.31  측정기를 얼굴 쪽으로 기울여 들어 올림 (화면을 들여다봄)
 *   0.31~0.45  검지를 화면 아래쪽에 대고 왼쪽 → 오른쪽으로 밈 (지도 넘기기)
 *   0.49~0.62  오른쪽 가장자리를 위 → 아래로 밈 (지도 내리기)
 *   0.645~0.68 오른쪽 아래를 톡 (확인)
 *   0.70~0.74  측정기를 원래 높이로 → 0.74~0.86 칩 빼기 → 내림
 * 측정기 화면: 내려받는 지도가 위에서부터 한 줄씩 그려짐 (지도 그림은 RegionMapTex — 세계 생성기로 만든 그 도시 지도) + 진행률.
 * 키프레임: tools/mapchip/map_anim.py (꽂기 · 빼기 자세는 데이터칩 값 그대로, 화면 터치 자세만 새로 풂).
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class MapAnim {
    private MapAnim() {}

    private static final float[][] KF_L = {
            {0.000F, -0.1307F, -1.0346F, -0.1606F, 187.9211F, 81.4464F, 1.9723F},
            {0.100F, -0.0507F, -0.4846F, -0.1606F, 187.9211F, 81.4464F, 1.9723F},
            {0.235F, -0.0507F, -0.4846F, -0.1606F, 187.9211F, 81.4464F, 1.9723F},
            {0.245F, -0.0627F, -0.4846F, -0.1686F, 187.9211F, 81.4464F, 1.9723F},
            {0.270F, -0.0507F, -0.4846F, -0.1606F, 187.9211F, 81.4464F, 1.9723F},
            {0.310F, -0.0618F, -0.4142F, -0.0470F, 182.9753F, 82.2870F, 2.2534F},
            {0.700F, -0.0618F, -0.4142F, -0.0470F, 182.9753F, 82.2870F, 2.2534F},
            {0.740F, -0.0507F, -0.4846F, -0.1606F, 187.9211F, 81.4464F, 1.9723F},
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
            {0.310F, 0.3408F, -0.4635F, -0.4330F, -96.3345F, 55.3000F, 156.1289F},
            {0.340F, 0.3393F, -0.4642F, -0.4594F, -96.8140F, 55.3571F, 156.1242F},
            {0.420F, 0.4369F, -0.4763F, -0.4647F, -96.9407F, 54.4717F, 156.1364F},
            {0.450F, 0.4383F, -0.4757F, -0.4384F, -96.4515F, 54.4105F, 156.1412F},
            {0.490F, 0.4421F, -0.3787F, -0.4439F, -96.5728F, 52.6653F, 156.1661F},
            {0.510F, 0.4407F, -0.3794F, -0.4704F, -97.0553F, 52.7283F, 156.1612F},
            {0.590F, 0.4464F, -0.4746F, -0.4654F, -96.9566F, 54.3296F, 156.1383F},
            {0.620F, 0.4479F, -0.4740F, -0.4391F, -96.4667F, 54.2679F, 156.1432F},
            {0.645F, 0.4286F, -0.4744F, -0.4379F, -96.4397F, 54.5015F, 156.1400F},
            {0.660F, 0.4271F, -0.4751F, -0.4651F, -96.9436F, 54.5643F, 156.1350F},
            {0.680F, 0.4286F, -0.4744F, -0.4379F, -96.4397F, 54.5015F, 156.1400F},
            {0.740F, 0.4793F, -0.6520F, -0.4686F, -111.5115F, 36.1260F, 170.0000F},
            {0.780F, 0.4000F, -0.6200F, -0.5000F, -111.5115F, 36.1260F, 170.0000F},
            {0.860F, 0.7895F, -0.6134F, -0.5262F, -111.5115F, 36.1260F, 170.0000F},
            {0.900F, 0.8495F, -0.5734F, -0.4662F, -111.5115F, 36.1260F, 170.0000F},
            {1.000F, 0.9838F, -1.2415F, -0.3982F, -111.5115F, 36.1260F, 195.0000F}};
    private static final float T_IN = 0.27F, T_OUT = 0.74F, CLICK = 0.24F;
    private static final float[][] EASE_IN = {{0.19F, 0.24F}, {0.31F, 0.34F}, {0.49F, 0.51F}, {0.645F, 0.66F}};

    public static float progress(LivingEntity e, float pt) {
        if (e == null || !e.isUsingItem() || !(e.getUseItem().getItem() instanceof MapChipItem)) return -1;
        ItemStack st = e.getUseItem();
        int dur = st.getUseDuration(e);
        return MapChipItem.phase(dur - e.getUseItemRemainingTicks() + Mth.clamp(pt, 0, 1), dur);
    }
    static float reading(LivingEntity e, float pt) {
        ItemStack st = e.getUseItem();
        int dur = st.getUseDuration(e);
        return MapChipItem.upload(dur - e.getUseItemRemainingTicks() + Mth.clamp(pt, 0, 1), dur);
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
        ItemStack chip = p.getUseItem();

        ps.pushPose();
        armPose(ps, pl, s);
        drawArm(ps, buf, light, offArm, offSleeve, skin);
        handToItem(ps, rightHanded);
        ir.renderItem(p, terminal(p), rightHanded ? ItemDisplayContext.THIRD_PERSON_LEFT_HAND : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, rightHanded, ps, buf, light);
        termModelSpace(ps);
        if (t >= T_IN && t <= T_OUT) {
            ps.pushPose();
            ps.translate(3.4F / 16, 14.0F / 16, 0.4F / 16);
            ps.mulPose(Axis.ZP.rotationDegrees(-90));
            ps.translate(0.5F, 0.5F, 0.5F);
            mc.getItemRenderer().renderStatic(chip, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, ps, buf, p.level(), 0);
            ps.popPose();
        }
        if (t >= CLICK && t <= 0.82F) screen(ps, buf, mc.font, t, reading(p, pt), p.tickCount + pt, MapChipItem.cityId(chip));
        ps.popPose();

        ps.pushPose();
        armPose(ps, pr, s);
        drawArm(ps, buf, light, useArm, useSleeve, skin);
        if (t < T_IN || t > T_OUT) {
            handToItem(ps, !rightHanded);
            ir.renderItem(p, chip, rightHanded ? ItemDisplayContext.THIRD_PERSON_RIGHT_HAND : ItemDisplayContext.THIRD_PERSON_LEFT_HAND, !rightHanded, ps, buf, light);
        }
        ps.popPose();
    }

    /** 측정기 화면(모델 x 6~10, y 5.5~10, 앞면 z 9.6): 내려받은 줄까지 지도 + 맨 위 상태 글자 */
    private static void screen(PoseStack ps, MultiBufferSource buf, Font font, float t, float read, float time, int city) {
        float x0 = 6.05F / 16, x1 = 9.95F / 16, y0 = 5.6F / 16, y1 = 9.45F / 16, z = 9.635F / 16;
        ResourceLocation tex = RegionMapTex.texture(city);
        if (tex != null && t >= 0.30F) {
            float k = Mth.clamp(read, 0, 1), yc = y1 - (y1 - y0) * k;                     // 위에서부터 아래로 그려짐
            Matrix4f mat = ps.last().pose();
            VertexConsumer vc = buf.getBuffer(RenderType.text(tex));
            int a = 255;
            vc.addVertex(mat, x0, yc, z).setColor(255, 255, 255, a).setUv(0, k).setLight(0xF000F0);
            vc.addVertex(mat, x1, yc, z).setColor(255, 255, 255, a).setUv(1, k).setLight(0xF000F0);
            vc.addVertex(mat, x1, y1, z).setColor(255, 255, 255, a).setUv(1, 0).setLight(0xF000F0);
            vc.addVertex(mat, x0, y1, z).setColor(255, 255, 255, a).setUv(0, 0).setLight(0xF000F0);
            if (k < 1) {                                                                 // 지금 그려지는 줄 (밝은 선)
                VertexConsumer ln = buf.getBuffer(RenderType.textBackground());
                float h = 0.12F / 16;
                ln.addVertex(mat, x0, yc - h, z + 0.0005F).setColor(140, 255, 180, 220).setLight(0xF000F0);
                ln.addVertex(mat, x1, yc - h, z + 0.0005F).setColor(140, 255, 180, 220).setLight(0xF000F0);
                ln.addVertex(mat, x1, yc, z + 0.0005F).setColor(140, 255, 180, 220).setLight(0xF000F0);
                ln.addVertex(mat, x0, yc, z + 0.0005F).setColor(140, 255, 180, 220).setLight(0xF000F0);
            }
        }
        ps.pushPose();
        ps.translate(6.25F / 16, 9.95F / 16, 9.64F / 16);
        float k = 0.0040F;
        ps.scale(k, -k, k);
        boolean recog = t < 0.30F, done = read >= 1;
        int cyan = done ? 0xFF7CFFB0 : 0xFF8AF0FF;
        String l1 = recog ? ((int) (time / 4) % 2 == 0 ? "MAP CHIP" : "") : done ? "MAP OK" : "MAP " + Math.round(read * 100) + "%";
        font.drawInBatch(l1, 0, 0, cyan, false, ps.last().pose(), buf, Font.DisplayMode.POLYGON_OFFSET, 0x99000000, 0xF000F0);
        if (recog) font.drawInBatch("SCAN..", 0, 30, 0xFF3A98AC, false, ps.last().pose(), buf, Font.DisplayMode.POLYGON_OFFSET, 0, 0xF000F0);
        ps.popPose();
    }

    @SubscribeEvent
    public static void camera(ViewportEvent.ComputeCameraAngles e) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.options.getCameraType() != CameraType.FIRST_PERSON) return;
        float t = progress(p, (float) e.getPartialTick());
        if (t < 0) return;
        float k = 0;
        if (t >= CLICK - 0.005F && t <= CLICK + 0.04F) { float w = (t - (CLICK - 0.005F)) / 0.045F; k = Mth.sin(w * Mth.PI) * (1 - w); }
        e.setPitch(e.getPitch() + k * 1.2F + Mth.clamp((t - 0.27F) / 0.04F, 0, 1) * Mth.clamp((0.74F - t) / 0.04F, 0, 1) * 2.5F);   // 화면을 들여다보며 고개를 살짝 숙임
        e.setRoll(e.getRoll() + k * 1.0F);
    }

    private static final IClientItemExtensions EXT = new IClientItemExtensions() {
        @Override
        public HumanoidModel.ArmPose getArmPose(LivingEntity e, InteractionHand hand, ItemStack stack) {
            return e.isUsingItem() && e.getUsedItemHand() == hand ? HumanoidModel.ArmPose.CROSSBOW_HOLD : null;
        }
    };
    @SubscribeEvent
    public static void registerExtensions(RegisterClientExtensionsEvent e) { e.registerItem(EXT, ModItems.MAP_CHIP.get()); }
}
