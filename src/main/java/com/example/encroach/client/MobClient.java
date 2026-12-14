package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.client.model.AlpMiteModel;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.entity.infected.AlpMiteEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 신규 몹 클라이언트 쪽.
 *  알프: 숙주 목덜미 렌더 레이어 · 이동 키 반전 · 목 긁기(손 멈춤) · 경고(가장자리 붉게) · 악몽 시야 · 떼기 진행 막대 · 몸부림 화면 흔들림
 *  반려견: 짖어서 알린 적에게 주인 화면에서만 테두리 빛 (mixin.MinecraftGlowMixin)
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class MobClient {
    private MobClient() {}

    // ================================================================ 받은 상태
    public static final class Alp { int n, stage; boolean rev, str, trace; long warnUntil, scratchAt = -999, burstAt = -999; float prog = -1; }
    private static final Map<Integer, Alp> ALP = new HashMap<>();
    private static final Map<Integer, Long> SPOTTED = new HashMap<>();
    private static float progress = -1; private static long shakeUntil;

    public static void receive(CompoundTag t) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        long now = mc.level.getGameTime();
        switch (t.getString("k")) {
            case "alp" -> {
                int id = t.getInt("id");
                Alp a = ALP.computeIfAbsent(id, k -> new Alp());
                if (t.contains("n")) { a.n = t.getInt("n"); a.stage = t.getInt("st"); a.rev = t.getBoolean("rev"); a.str = t.getBoolean("str"); a.trace = t.getBoolean("trace"); }
                if (t.getBoolean("warn")) a.warnUntil = now + 22;
                if (t.getBoolean("scratch")) a.scratchAt = now;
                if (t.getBoolean("burst")) a.burstAt = now;
                if (t.contains("prog")) progress = t.getFloat("prog");
                if (t.getBoolean("shake")) shakeUntil = now + 8;
                if (a.n == 0 && !a.trace && !t.contains("prog")) ALP.remove(id);
            }
            case "dog" -> SPOTTED.put(t.getInt("id"), now + t.getInt("ticks"));
            case "smoke" -> SmokeClient.receive(t);
            case "sanity" -> SanityClient.receive(t);
            case "ai" -> AiDebugClient.receive(t, now);                                   // 2-4 J debug_ai 머리 위 글자
            default -> {}
        }
    }
    public static Alp alp(Entity e) { return e == null ? null : ALP.get(e.getId()); }
    /** 반려견이 알린 적 (주인 화면에서만 빛남) */
    public static boolean spotted(Entity e) {
        Long until = SPOTTED.get(e.getId());
        var l = Minecraft.getInstance().level;
        return until != null && l != null && l.getGameTime() < until;
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut e) { ALP.clear(); SPOTTED.clear(); progress = -1; }

    // ================================================================ 알프: 키 반전 · 손 멈춤 · 화면
    private static Alp me() { var p = Minecraft.getInstance().player; return p == null ? null : ALP.get(p.getId()); }

    /** 개밥 체기: 3초마다 헛구역질 — 0.4초 멈춤 · 화면 살짝 흔들림 · 소리 */
    private static boolean retching() {
        var p = Minecraft.getInstance().player;
        return p != null && p.hasEffect(com.example.encroach.effect.ModEffects.KIBBLE_GUT) && p.level().getGameTime() % 60 < 8;
    }
    @SubscribeEvent
    public static void input(MovementInputUpdateEvent e) {
        if (retching()) {
            var in = e.getInput();
            in.forwardImpulse = 0; in.leftImpulse = 0; in.up = in.down = in.left = in.right = false; in.jumping = false;
            var p = Minecraft.getInstance().player;
            if (p != null && p.level().getGameTime() % 60 == 0) p.playSound(net.minecraft.sounds.SoundEvents.PLAYER_BURP, 0.8F, 0.6F);
        }
        Alp a = me();
        if (a == null || !a.rev) return;
        var in = e.getInput();
        in.forwardImpulse = -in.forwardImpulse; in.leftImpulse = -in.leftImpulse;
        boolean u = in.up, l = in.left; in.up = in.down; in.down = u; in.left = in.right; in.right = l;
    }
    @SubscribeEvent
    public static void interact(InputEvent.InteractionKeyMappingTriggered e) {
        Alp a = me();
        var lv = Minecraft.getInstance().level;
        if (a != null && lv != null && lv.getGameTime() - a.scratchAt < 10) { e.setCanceled(true); e.setSwingHand(false); }   // 목을 긁는 0.5초
    }
    @SubscribeEvent
    public static void shake(ViewportEvent.ComputeCameraAngles e) {
        var lv = Minecraft.getInstance().level;
        if (lv == null || com.example.encroach.client.Comfort.motion()) return;
        Alp a = me();
        boolean s = lv.getGameTime() < shakeUntil || (a != null && lv.getGameTime() - a.scratchAt < 10) || retching();
        if (!s) return;
        double t = (lv.getGameTime() + e.getPartialTick()) * 2.7;
        e.setYaw(e.getYaw() + (float) Math.sin(t) * 1.2F); e.setRoll(e.getRoll() + (float) Math.cos(t * 1.3) * 1.5F);
    }

    @SubscribeEvent
    public static void gui(RegisterGuiLayersEvent e) { e.registerAboveAll(EncroachMod.id("alp"), MobClient::hud); }
    private static void hud(GuiGraphics g, net.minecraft.client.DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) return;
        int w = g.guiWidth(), h = g.guiHeight();
        long now = mc.level.getGameTime();
        Alp a = me();
        if (a != null && a.stage >= 3) {                                                 // 악몽 시야: 가장자리 어두워짐
            int al = a.stage >= 4 ? 0xB0 : 0x80;
            edges(g, w, h, 46, al << 24, 0x00000000);
        }
        if (a != null && now < a.warnUntil && (now / 3) % 2 == 0) edges(g, w, h, 30, 0x90C01010, 0x00C01010);   // 반전 1초 전 경고
        if (a != null && a.rev) edges(g, w, h, 12, 0x40C01010, 0x00C01010);
        if (progress >= 0) {                                                             // 떼기 진행 막대
            int bw = 120, x = (w - bw) / 2, y = h / 2 + 18;
            g.fill(x - 1, y - 1, x + bw + 1, y + 7, 0xC0000000);
            g.fill(x, y, x + (int) (bw * Math.min(1, progress)), y + 6, 0xFFC04030);
            Component c = Component.translatable("hud.encroach.alp.removing");
            g.drawString(mc.font, c, (w - mc.font.width(c)) / 2, y - 11, 0xFFE8D8C8, true);
        }
    }
    private static void edges(GuiGraphics g, int w, int h, int s, int c0, int c1) {
        g.fillGradient(0, 0, w, s, c0, c1);
        g.fillGradient(0, h - s, w, h, c1, c0);
        for (int i = 0; i < s; i++) {
            int a = (int) (((c0 >>> 24) & 255) * (1 - i / (float) s));
            int col = (a << 24) | (c0 & 0xFFFFFF);
            g.fill(i, s, i + 1, h - s, col); g.fill(w - i - 1, s, w - i, h - s, col);
        }
    }

    // ================================================================ 알프: 숙주 목덜미 렌더 레이어
    @SubscribeEvent
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void layers(EntityRenderersEvent.AddLayers e) {
        for (var skin : e.getSkins()) {
            if (e.getSkin(skin) instanceof LivingEntityRenderer lr) lr.addLayer(new AlpLayer(lr, e.getEntityModels()));
        }
        for (EntityType<?> type : e.getEntityTypes()) {
            var r = e.getRenderer(type);
            if (r instanceof LivingEntityRenderer lr && lr.getModel() instanceof HeadedModel) lr.addLayer(new AlpLayer(lr, e.getEntityModels()));
        }
    }

    public static final class AlpLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
        private static final ResourceLocation TEX = EncroachMod.id("textures/entity/alp_mite.png"), EYES = EncroachMod.id("textures/entity/alp_mite_eyes.png");
        private final AlpMiteModel<AlpMiteEntity> model;
        private static final Map<Integer, AlpMiteEntity> DUMMY = new HashMap<>();
        public AlpLayer(RenderLayerParent<T, M> parent, net.minecraft.client.model.geom.EntityModelSet set) {
            super(parent);
            this.model = new AlpMiteModel<>(set.bakeLayer(AlpMiteModel.LAYER_LOCATION));
        }
        @Override
        public void render(PoseStack ps, MultiBufferSource buf, int light, T host, float limb, float limbAmt, float pt, float age, float yaw, float pitch) {
            Alp a = ALP.get(host.getId());
            var lv = host.level();
            if (a == null || lv == null) return;
            long now = lv.getGameTime();
            boolean bursting = now - a.burstAt < 8;
            if (a.n <= 0 && !bursting) return;
            if (!(this.getParentModel() instanceof HeadedModel hm)) return;
            int n = Math.max(1, a.n);
            for (int i = 0; i < n; i++) {
                AlpMiteEntity d = DUMMY.computeIfAbsent(host.getId() * 4 + i, k -> ModEntities.ALP_MITE.get().create(lv));
                if (d == null) return;
                d.layer = true; d.layerStage = Math.max(1, a.stage);
                d.latched.startIfStopped(i * 7);
                if (a.str) d.struggle.startIfStopped((int) age); else d.struggle.stop();
                if (now - a.scratchAt < 10) d.scratch.startIfStopped((int) age); else d.scratch.stop();
                if (bursting) d.burst.startIfStopped((int) age); else d.burst.stop();
                ps.pushPose();
                hm.getHead().translateAndRotate(ps);
                ps.translate((i - (n - 1) / 2.0) * 0.14, 0.02 - i * 0.03, 0.26);              // 목덜미 뒤 (머리 뼈 기준)
                ps.mulPose(Axis.XP.rotationDegrees(-90));                                     // 배가 목에 붙고 머리는 위로
                float s = 0.3F + 0.2F * (d.layerStage - 1) / 3F;                               // 1단계 0.3 → 4단계 0.5
                ps.scale(s, s, s);
                ps.translate(0, -1.25, 0);                                                    // 모델 몸통(발 위 4픽셀)을 원점으로
                this.model.setupAnim(d, 0, 0, age, 0, 0);
                this.model.renderToBuffer(ps, buf.getBuffer(RenderType.entityCutoutNoCull(TEX)), light, OverlayTexture.NO_OVERLAY);
                this.model.renderToBuffer(ps, buf.getBuffer(RenderType.eyes(EYES)), 0xF000F0, OverlayTexture.NO_OVERLAY);
                ps.popPose();
            }
        }
    }
    @SubscribeEvent
    public static void cleanup(ClientTickEvent.Post e) {
        var lv = Minecraft.getInstance().level;
        if (lv == null || lv.getGameTime() % 200 != 0) return;
        AlpLayer.DUMMY.keySet().removeIf(id -> !ALP.containsKey(id / 4));
        SPOTTED.values().removeIf(u -> u < lv.getGameTime());
    }
}
