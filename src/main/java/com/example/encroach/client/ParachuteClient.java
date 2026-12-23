package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.effect.ModEffects;
import com.example.encroach.supply.client.SupplyClient;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

/**
 * 넝마 낙하산 연출 (클라이언트).
 *  - 3인칭: 머리 위에 캐노피를 그림 (보급 낙하산 그림 SupplyClient.chute 재사용).
 *  - 1인칭: 낙하산을 쓰는 동안 손(아이템)을 그리지 않음 — 양팔은 위로 올라가 화면 밖에 있음.
 * 양팔을 벌려 줄을 잡는 3인칭 팔 자세는 ParkourClient.pose 에서 setupAnim 뒤에 적용한다.
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class ParachuteClient {
    private ParachuteClient() {}

    @SubscribeEvent
    public static void canopy(RenderPlayerEvent.Post e) {
        Player p = e.getEntity();
        if (!p.hasEffect(ModEffects.PARACHUTING)) return;
        PoseStack ps = e.getPoseStack();
        MultiBufferSource buf = e.getMultiBufferSource();
        float t = p.tickCount + e.getPartialTick();
        ps.pushPose();
        ps.translate(0, 0.8, 0);                                                      // 줄이 올린 손 높이에 닿도록
        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(SupplyClient.WHITE));
        SupplyClient.chute(vc, ps.last(), false, t, e.getPackedLight());
        ps.popPose();
    }

    @SubscribeEvent
    public static void firstPerson(RenderHandEvent e) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p != null && p.hasEffect(ModEffects.PARACHUTING)) e.setCanceled(true);
    }
}
