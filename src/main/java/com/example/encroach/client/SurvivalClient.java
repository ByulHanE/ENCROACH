package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.network.SurvivalPayloads;
import com.example.encroach.survival.Survival;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 요구 #220 지구력 · 수분 — 클라: 서버 값 받기(Survival.client* 거울, 멀티는 서버 설정 값), 달리기 키 두 번 = 빠른 달리기 요청(#234),
 * 빈손으로 물 블록 우클릭 → 서버에 '마심' 알림 (서버가 다시 확인).
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class SurvivalClient {
    private SurvivalClient() {}
    public static boolean staminaOn = true, hydrationOn = true;

    public static void receive(CompoundTag t) {
        Survival.clientStamina = t.getFloat("S"); Survival.clientStaminaMax = Math.max(1, t.getFloat("SM"));
        Survival.clientHydration = t.getFloat("H"); Survival.clientHydrationMax = Math.max(1, t.getFloat("HM"));
        Survival.clientExhausted = t.getBoolean("X");
        staminaOn = t.getBoolean("SE"); hydrationOn = t.getBoolean("HE");
        Survival.clientStaminaOn = staminaOn;
        Survival.clientBoosting = t.getBoolean("B");
        if (t.contains("J")) { Survival.clientJumpCost = t.getFloat("J"); Survival.clientJumpMul = t.getFloat("JM"); }
        if (t.contains("PK")) com.example.encroach.survival.Parkour.receive(t.getCompound("PK"));      // 파쿠르 (요구 #237)
        Survival.clientHas = true;
    }

    // ---------------------------------------------------------------- 빠른 달리기 (요구 #234): 달리기 키를 빠르게 두 번 이상 → 서버에 켜기 요청
    static boolean wasDown, want;
    static long lastTap;
    static int taps, notRunning;

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) {
        var mc = Minecraft.getInstance();
        var p = mc.player;
        if (p == null || !Survival.clientHas) { wasDown = false; want = false; return; }
        boolean down = mc.options.keySprint.isDown();
        if (down && !wasDown && mc.screen == null && staminaOn) {
            long now = System.currentTimeMillis();
            taps = now - lastTap <= com.example.encroach.BodyConfig.FAST_RUN_TAP_MS.get() ? taps + 1 : 1;
            lastTap = now;
            if (taps >= 2 && !want) { want = true; notRunning = 0; PacketDistributor.sendToServer(new SurvivalPayloads.Boost(true)); }
        }
        wasDown = down;
        if (want) {
            if (p.isSprinting()) notRunning = 0;
            else if (++notRunning > 8) { want = false; Survival.clientBoosting = false; PacketDistributor.sendToServer(new SurvivalPayloads.Boost(false)); }
        }
    }

    /** 빠른 달리기 걸음 진동: 발걸음에 맞춰 시점이 좌우로 기울고 아래로 툭툭 (설정 fastRunShake) */
    @SubscribeEvent
    public static void camera(net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles e) {
        var mc = Minecraft.getInstance();
        var p = mc.player;
        if (p == null || !Survival.clientBoosting || !p.onGround() || !mc.options.getCameraType().isFirstPerson()) return;
        double k = com.example.encroach.BodyConfig.FAST_RUN_SHAKE.get();
        if (k <= 0) return;
        float w = (float) (net.minecraft.util.Mth.lerp(e.getPartialTick(), p.walkDistO, p.walkDist) * Math.PI);
        e.setRoll(e.getRoll() + (float) (Math.sin(w) * 0.9 * k));
        e.setPitch(e.getPitch() + (float) (Math.abs(Math.cos(w)) * 0.6 * k));
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut e) { Survival.clientHas = false; Survival.clientBoosting = false; want = false; }

    @SubscribeEvent
    public static void interact(InputEvent.InteractionKeyMappingTriggered e) {
        if (!e.isUseItem() || e.getHand() != InteractionHand.MAIN_HAND || !Survival.clientHas || !hydrationOn) return;
        var mc = Minecraft.getInstance();
        var p = mc.player;
        if (p == null || mc.level == null || !p.getMainHandItem().isEmpty() || Survival.clientHydration >= Survival.clientHydrationMax) return;
        HitResult hit = p.pick(4.5, 0, true);
        if (!(hit instanceof BlockHitResult bh) || hit.getType() != HitResult.Type.BLOCK || !mc.level.getFluidState(bh.getBlockPos()).is(FluidTags.WATER)) return;
        PacketDistributor.sendToServer(new SurvivalPayloads.Drink());
        e.setCanceled(true);
        e.setSwingHand(true);
    }
}
