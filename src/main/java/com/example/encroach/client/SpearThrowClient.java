package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.entity.ThrownSpearEntity;
import com.example.encroach.network.SpearPayloads;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * 나무 창 던지기 입력 (요구 #305): 나무 창을 든 채 LR '특수 공격' 키(기본 오른쪽 클릭)를 누르면 LR 강공격 대신
 * 어깨 위로 들어 겨누는 동작(melee_3)을 틀고, 0.5초 이상 누르고 있다 놓으면 서버에 던지기를 보냄 (1초 누르면 최대 힘).
 * LR 은 MouseButton.Post 에서 키 클릭을 소비하므로, Pre 에서 먼저 막음 (키가 눌린 것으로 기록되지 않음).
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class SpearThrowClient {
    private SpearThrowClient() {}
    private static boolean charging; private static long start;
    private static KeyMapping special; private static boolean looked;

    private static KeyMapping special() {
        if (!looked) {
            looked = true;
            try { special = (KeyMapping) Class.forName("me.xjqsh.lrtactical.client.input.AttackKeys").getField("SPECIAL_ATTACK").get(null); }
            catch (Throwable ignored) {}
        }
        return special;
    }

    private static boolean matches(int button) {
        KeyMapping k = special();
        if (k != null) return k.matchesMouse(button);
        return button == GLFW.GLFW_MOUSE_BUTTON_RIGHT;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void mouse(InputEvent.MouseButton.Pre e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.screen != null || !matches(e.getButton())) return;
        ItemStack hand = mc.player.getMainHandItem();
        if (!ThrownSpearEntity.isSpear(hand)) { charging = false; return; }
        if (e.getAction() == GLFW.GLFW_PRESS && !charging) {
            charging = true; start = mc.level.getGameTime();
            trigger(hand, "attack_right");                                  // 어깨 위로 들어 겨누기 (melee_3, 누르는 동안 버팀)
            e.setCanceled(true);
        } else if (e.getAction() == GLFW.GLFW_RELEASE && charging) {
            charging = false;
            int t = (int) (mc.level.getGameTime() - start);
            if (t >= 10) { PacketDistributor.sendToServer(new SpearPayloads.Throw(t)); mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND); }
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (charging && (mc.player == null || !ThrownSpearEntity.isSpear(mc.player.getMainHandItem()) || mc.screen != null)) charging = false;
    }

    /** LR 근접무기 렌더러(TaCZ AnimateGeoItemRenderer)에 동작 입력 — 모드 클래스를 직접 부르지 않음 */
    private static void trigger(ItemStack st, String input) {
        try {
            Object r = net.neoforged.neoforge.client.extensions.common.IClientItemExtensions.of(st).getCustomRenderer();
            if (r != null) r.getClass().getMethod("triggerAnimation", ItemStack.class, String.class).invoke(r, st, input);
        } catch (Throwable ignored) {}
    }
}
