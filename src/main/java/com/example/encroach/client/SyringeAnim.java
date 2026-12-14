package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.item.AntidoteItem;
import com.example.encroach.item.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/**
 * 주사기 약(균사 억제제·해독제·고농축 해독제·재생 촉진제) 1인칭 사용 동작.
 * 사용 시간 전체를 0~1 로 나눠:
 *   0.00~0.12  주사기를 화면 가운데로 들어 올림 (바늘이 위)
 *   0.12~0.32  바늘 쪽을 손가락으로 두 번 튕겨 기포 빼기 (흔들림)
 *   0.32~0.45  손목을 뒤집어 바늘을 아래로 겨눔
 *   0.45~0.52  찌름 (화면 아래 팔뚝으로 빠르게) + 화면이 살짝 흔들림
 *   0.55~0.88  밀대를 누름 — 모델의 밀대·약물이 단계적으로 줄어듦 (아이템 속성 encroach:dose)
 *   0.88~1.00  뽑아서 내림
 * 3인칭: 팔을 얼굴 앞으로 올린 자세(목·어깨에 놓는 모습).
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class SyringeAnim {
    private SyringeAnim() {}

    /** 키프레임: t, 오른쪽 이동 x, 위 y, 앞(+는 뒤쪽) z, 회전 x·y·z(도) — 오른손 기준, 왼손은 좌우 반전 */
    private static final float[][] KF = {
            {0.00F, 0, 0, 0, 0, 0, 0},
            {0.12F, -0.22F, 0.20F, 0.05F, 12, 0, 24},
            {0.32F, -0.24F, 0.22F, 0.05F, 16, 0, 30},
            {0.45F, -0.20F, 0.30F, 0.00F, -10, 0, 150},
            {0.52F, -0.24F, 0.18F, 0.02F, -10, 0, 155},
            {0.88F, -0.24F, 0.18F, 0.02F, -10, 0, 155},
            {0.95F, -0.18F, 0.30F, 0.00F, -8, 0, 145},
            {1.00F, -0.06F, 0.05F, 0.00F, 0, 0, 60}};

    public static final float JAB = 0.52F, PRESS0 = 0.55F, PRESS1 = 0.88F;

    private static Item[] items() {
        return new Item[]{ModItems.MYCELIUM_SUPPRESSANT.get(), ModItems.ANTIDOTE.get(), ModItems.CONCENTRATED_ANTIDOTE.get(), ModItems.REGEN_STIMULANT.get(), ModItems.DETOX_INJECTION.get()};
    }

    /** 이 생물이 이 주사기를 쓰는 중이면 진행도 0~1, 아니면 -1 */
    public static float progress(LivingEntity e, ItemStack stack, float pt) {
        if (e == null || !e.isUsingItem() || !(stack.getItem() instanceof AntidoteItem)) return -1;
        if (e.getUseItem() != stack && e.getItemInHand(e.getUsedItemHand()) != stack) return -1;
        int dur = stack.getUseDuration(e);
        if (dur <= 0) return -1;
        return Mth.clamp((dur - e.getUseItemRemainingTicks() + pt) / dur, 0.0F, 1.0F);
    }

    private static float smooth(float x) { return x * x * (3 - 2 * x); }

    private static float[] sample(float t) {
        float[] out = new float[6];
        for (int k = 0; k < KF.length - 1; k++) {
            float[] a = KF[k], b = KF[k + 1];
            if (t > b[0] && k < KF.length - 2) continue;
            float u = b[0] - a[0] < 1.0E-4F ? 1 : Mth.clamp((t - a[0]) / (b[0] - a[0]), 0, 1);
            u = k == 3 ? u * u : smooth(u);                                       // 찌르는 구간은 가속
            for (int i = 0; i < 6; i++) out[i] = Mth.lerp(u, a[i + 1], b[i + 1]);
            break;
        }
        if (t > 0.14F && t < 0.30F) {                                             // 바늘 튕기기 두 번
            float w = (t - 0.14F) / 0.16F;
            float tap = Mth.sin(w * Mth.TWO_PI * 2) * (1 - w * 0.3F);
            out[5] += tap * 7; out[0] += tap * 0.012F;
        }
        if (t > PRESS0 && t < PRESS1) {                                           // 누르는 동안 손 떨림
            float w = (t - PRESS0) * 60;
            out[0] += Mth.sin(w * 1.7F) * 0.004F; out[1] += Mth.sin(w * 2.3F) * 0.004F - (t - PRESS0) * 0.03F;
        }
        return out;
    }

    private static final IClientItemExtensions EXT = new IClientItemExtensions() {
        @Override
        public boolean applyForgeHandTransform(PoseStack ps, LocalPlayer player, HumanoidArm arm, ItemStack stack, float pt, float equip, float swing) {
            float t = progress(player, stack, pt);
            if (t < 0) return false;                                              // 평소엔 바닐라 그대로
            int i = arm == HumanoidArm.RIGHT ? 1 : -1;
            ps.translate(i * 0.56F, -0.52F, -0.72F);                               // 바닐라 손 위치
            float[] k = sample(t);
            ps.translate(i * k[0], k[1], k[2]);
            ps.mulPose(Axis.YP.rotationDegrees(i * k[4]));
            ps.mulPose(Axis.XP.rotationDegrees(k[3]));
            ps.mulPose(Axis.ZP.rotationDegrees(i * k[5]));
            return true;
        }

        @Override
        public HumanoidModel.ArmPose getArmPose(LivingEntity e, InteractionHand hand, ItemStack stack) {
            return e.isUsingItem() && e.getUsedItemHand() == hand ? HumanoidModel.ArmPose.SPYGLASS : null;
        }
    };

    @SubscribeEvent
    public static void registerExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(EXT, items());
    }

    /** 밀대 눌린 정도 0~1 (모델 overrides 로 밀대·약물 길이 바뀜) */
    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(EncroachMod.MOD_ID, "dose");
            for (Item it : items())
                ItemProperties.register(it, id, (stack, level, e, seed) -> {
                    float t = progress(e, stack, 0);
                    return t < 0 ? 0 : Mth.clamp((t - PRESS0) / (PRESS1 - PRESS0), 0, 1);
                });
        });
    }

    /** 찌르는 순간 화면이 살짝 움찔 (1인칭일 때만) */
    @SubscribeEvent
    public static void camera(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.options.getCameraType() != CameraType.FIRST_PERSON || !p.isUsingItem()) return;
        float t = progress(p, p.getUseItem(), (float) event.getPartialTick());
        if (t < JAB - 0.02F || t > JAB + 0.12F) return;
        float w = (t - (JAB - 0.02F)) / 0.14F;
        float k = Mth.sin(w * Mth.PI) * (1 - w);
        event.setPitch(event.getPitch() + k * 2.2F);
        event.setRoll(event.getRoll() + k * 1.6F * (p.getUsedItemHand() == InteractionHand.MAIN_HAND ? 1 : -1));
    }
}
