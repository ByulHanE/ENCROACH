package com.example.encroach.client.gun;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** 카타나: 3인칭 레이어 등록 · 들고 바꿀 때 상태 · 칼을 뽑은 동안 우클릭(거합) 막기 / 소방도끼 등 잠식 관절 근접무기 레이어 */
@EventBusSubscriber(modid = "encroach", value = Dist.CLIENT)
public final class KatanaClient {
    private static KeyMapping special;
    private static boolean specialTried;

    private KatanaClient() {}

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.AddLayers ev) {
        for (PlayerSkin.Model m : ev.getSkins())
            if (ev.getSkin(m) instanceof PlayerRenderer r) {
                r.addLayer(new KatanaLayer(r));
                r.addLayer(new JointMeleeLayer(r));     // 소방도끼 등 잠식 관절 근접무기
            }
    }

    /** 카타나를 막 든 사람 → 칼집 자세부터 / 내려놓은 사람 → 상태 지움 */
    @SubscribeEvent
    public static void tick(ClientTickEvent.Post ev) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        MeleeAnim.hook();                    // LR 공격 사건 받기 (관절이 꺼져 3인칭 자세를 안 거쳐도)
        List<Integer> seen = new ArrayList<>();
        for (AbstractClientPlayer p : mc.level.players()) {
            String wid = MeleeAnim.weaponId(p.getMainHandItem());
            if (wid == null || !JointMelee.has(wid)) JointMelee.forget(p.getId());
            boolean kat = KatanaAnim.ID.equals(wid);
            if (!kat) {
                KatanaAnim.forget(p.getId());
                continue;
            }
            seen.add(p.getId());
            if (!KatanaAnim.tracked(p.getId())) KatanaAnim.equip(p, p.tickCount);
        }
        KatanaAnim.retain(seen);
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut ev) {
        KatanaAnim.forgetAll();
    }

    /** LR 의 특수 공격(우클릭) 키 — 없으면 마우스 오른쪽 */
    private static boolean isSpecial(int button) {
        if (!specialTried) {
            specialTried = true;
            try {
                Object k = Class.forName("me.xjqsh.lrtactical.client.input.AttackKeys").getField("SPECIAL_ATTACK").get(null);
                if (k instanceof KeyMapping km) special = km;
            } catch (Throwable ignored) {
            }
        }
        return special != null ? special.matchesMouse(button) : button == GLFW.GLFW_MOUSE_BUTTON_RIGHT;
    }

    /** 거합은 칼집 자세에서만 — 칼을 뽑은 동안(마지막 공격 뒤 5초) 우클릭을 LR 에 넘기지 않음 */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void mouse(InputEvent.MouseButton.Pre ev) {
        Minecraft mc = Minecraft.getInstance();
        Player p = mc.player;
        if (p == null || mc.screen != null || ev.getAction() != GLFW.GLFW_PRESS) return;
        if (!KatanaAnim.ID.equals(MeleeAnim.weaponId(p.getMainHandItem())) || !isSpecial(ev.getButton())) return;
        if (KatanaAnim.blocksRight(p, p.tickCount + mc.getTimer().getGameTimeDeltaPartialTick(true)))
            ev.setCanceled(true);
    }
}
