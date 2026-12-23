package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;

/** 2-4 J debug_ai: 서버가 보낸 '상태 · 대상 · 위협 점수 · 고정' 글자를 몹 머리 위에 그림 (이름표를 쓰지 않음) */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class AiDebugClient {
    private AiDebugClient() {}
    record Line(String txt, long until) {}
    static final Map<Integer, Line> LINES = new HashMap<>();

    static void receive(CompoundTag t, long now) { LINES.put(t.getInt("id"), new Line(t.getString("txt"), now + t.getInt("ticks"))); }

    @SubscribeEvent
    public static void render(RenderLivingEvent.Post<?, ?> e) {
        if (LINES.isEmpty()) return;
        LivingEntity ent = e.getEntity();
        Line l = LINES.get(ent.getId());
        Minecraft mc = Minecraft.getInstance();
        if (l == null || mc.level == null) return;
        if (mc.level.getGameTime() > l.until()) { LINES.remove(ent.getId()); return; }
        PoseStack ps = e.getPoseStack();
        ps.pushPose();
        ps.translate(0, ent.getBbHeight() + 0.75, 0);
        ps.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
        ps.scale(0.022F, -0.022F, 0.022F);
        Matrix4f mat = ps.last().pose();
        Font f = mc.font;
        Component c = Component.literal(l.txt());
        float x = -f.width(c) / 2.0F;
        f.drawInBatch(c, x, 0, 0xFFFFE070, false, mat, e.getMultiBufferSource(), Font.DisplayMode.SEE_THROUGH, 0x60000000, e.getPackedLight());
        ps.popPose();
    }
}
