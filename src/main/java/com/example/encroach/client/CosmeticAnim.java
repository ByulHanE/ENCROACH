package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.cosmetic.CosmeticItem;
import com.example.encroach.cosmetic.Cosmetics;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.*;

/**
 * 치장 움직임 (12/8 · 47) — 모든 치장은 움직임이 있어야 함.
 *  묶음(Group)의 anim 설정:
 *   spring {fwd, side, up, turn, turnY, walk, max, k, d} : 몸 움직임을 따라 출렁 (앞으로 달리면 뒤로 날림 · 돌면 옆으로 · 걸음마다 통통)
 *   hang 1 : 고개 · 몸을 숙여도 아래로 늘어짐 (끈 · 꼬리)
 *   wiggle [x, y, z, 빠르기, 늦춤] : 살아 있는 듯 꿈틀 (촉수 · 바람에 펄럭)
 *   breathe [세기, 빠르기, 늦춤] (scale [x, y, z] 축 비율) : 숨 쉬듯 부풀었다 줄었다
 *   twitch [x, y, z, 주기 초, 길이 틱] : 가끔 씰룩 (토끼 귀)
 *   blink [주기 초, 길이 틱, 늦춤 초] : 가끔 사라짐 (눈 깜빡) · lid [같은 값] : 그때만 보임 (눈꺼풀)
 *  입을 때: 톡 튀어나오며 커지고 반짝이 · 벗을 때: 줄어들며 사라짐.
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class CosmeticAnim {
    private CosmeticAnim() {}

    static final class Spring { float x, y, z, vx, vy, vz, px, py, pz; }
    static final class State {
        final Map<String, Spring> springs = new HashMap<>();
        Vec3 lastPos; float lastYaw; boolean seen;
        final String[] ids = new String[4]; final long[] changed = new long[4];
        final CosmeticClient.Baked[] ghost = new CosmeticClient.Baked[4]; final long[] ghostAt = new long[4];
        float fwd, side, up, turn;
    }
    private static final Map<Integer, State> STATES = new HashMap<>();
    public static final int POP = 8, FADE = 6;

    static State state(Player p) { return STATES.computeIfAbsent(p.getId(), k -> new State()); }

    // ---------------------------------------------------------------- 틱: 몸 움직임 → 출렁임, 입고 벗기 감지
    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused()) { if (mc.level == null) STATES.clear(); return; }
        long now = mc.level.getGameTime();
        Set<Integer> alive = new HashSet<>();
        for (Player p : mc.level.players()) {
            if (p.distanceToSqr(mc.gameRenderer.getMainCamera().getPosition()) > 64 * 64) continue;
            alive.add(p.getId());
            State s = state(p);
            // 입고 벗기
            ItemStack[] w = Cosmetics.worn(p);
            for (int i = 0; i < 4; i++) {
                String id = w[i].getItem() instanceof CosmeticItem ci ? ci.id : null;
                if (!Objects.equals(id, s.ids[i])) {
                    if (s.seen) {
                        if (s.ids[i] != null) { s.ghost[i] = CosmeticClient.model(s.ids[i]); s.ghostAt[i] = now; }
                        if (id != null) { s.changed[i] = now; sparkle(p, i); }
                    }
                    s.ids[i] = id;
                }
            }
            s.seen = true;
            // 몸 움직임
            Vec3 pos = p.position();
            float yaw = p.yBodyRot;
            if (s.lastPos == null) { s.lastPos = pos; s.lastYaw = yaw; }
            Vec3 v = pos.subtract(s.lastPos);
            float r = yaw * Mth.DEG_TO_RAD;
            double fx = -Mth.sin(r), fz = Mth.cos(r);
            s.fwd = Mth.lerp(0.5F, s.fwd, (float) (v.x * fx + v.z * fz));
            s.side = Mth.lerp(0.5F, s.side, (float) (v.x * fz - v.z * fx));
            s.up = Mth.lerp(0.5F, s.up, (float) v.y);
            s.turn = Mth.lerp(0.4F, s.turn, Mth.wrapDegrees(yaw - s.lastYaw));
            s.lastPos = pos; s.lastYaw = yaw;
            float walkPos = p.walkAnimation.position(), walkAmt = p.walkAnimation.speed();
            for (int i = 0; i < 4; i++) {
                if (s.ids[i] == null) continue;
                CosmeticClient.Baked b = CosmeticClient.model(s.ids[i]);
                if (b == null) continue;
                for (CosmeticClient.Group g : b.groups().values()) {
                    if (!g.anim.has("spring")) continue;
                    JsonObject sp = g.anim.getAsJsonObject("spring");
                    Spring st = s.springs.computeIfAbsent(s.ids[i] + "/" + g.name, k -> new Spring());
                    float max = f(sp, "max", 70), k = f(sp, "k", 0.28F), d = f(sp, "d", 0.32F);
                    float bob = Mth.sin(walkPos * 0.6662F * 2F) * walkAmt;               // 걸음 박자 (한 걸음에 한 번)
                    float tx = s.fwd * f(sp, "fwd", 0) + s.up * f(sp, "up", 0) + bob * f(sp, "walk", 0) + Mth.abs(s.fwd) * f(sp, "speed", 0);
                    float tz = s.side * f(sp, "side", 0) + s.turn * f(sp, "turn", 0) + Mth.cos(walkPos * 0.6662F) * walkAmt * f(sp, "sway", 0);
                    float ty = s.turn * f(sp, "turnY", 0);
                    st.px = st.x; st.py = st.y; st.pz = st.z;
                    st.vx += k * (Mth.clamp(tx, -max, max) - st.x) - d * st.vx; st.x += st.vx;
                    st.vy += k * (Mth.clamp(ty, -max, max) - st.y) - d * st.vy; st.y += st.vy;
                    st.vz += k * (Mth.clamp(tz, -max, max) - st.z) - d * st.vz; st.z += st.vz;
                }
            }
            for (int i = 0; i < 4; i++) if (s.ghost[i] != null && now - s.ghostAt[i] > FADE) s.ghost[i] = null;
        }
        STATES.keySet().retainAll(alive);
    }
    /** 입을 때 반짝이 (그 칸 근처) */
    private static void sparkle(Player p, int slot) {
        var l = p.level();
        double y = switch (slot) { case 0 -> p.getEyeHeight() + 0.35; case 1 -> p.getEyeHeight(); case 2 -> p.getBbHeight() * 0.65; default -> p.getBbHeight() * 0.5; };
        int n = slot == 3 ? 18 : 9;
        var rnd = p.getRandom();
        for (int i = 0; i < n; i++) {
            double a = rnd.nextDouble() * Math.PI * 2, rr = 0.35 + rnd.nextDouble() * (slot == 3 ? 0.35 : 0.15);
            double yy = slot == 3 ? rnd.nextDouble() * p.getBbHeight() : y + (rnd.nextDouble() - 0.5) * 0.3;
            l.addParticle(i % 3 == 0 ? ParticleTypes.END_ROD : ParticleTypes.WAX_ON, p.getX() + Math.cos(a) * rr, p.getY() + yy, p.getZ() + Math.sin(a) * rr,
                    Math.cos(a) * 0.02, 0.03 + rnd.nextDouble() * 0.03, Math.sin(a) * 0.02);
        }
    }

    // ---------------------------------------------------------------- 그리기 직전: 묶음마다 자세 정하기
    /** 이 치장 모델의 묶음 자세를 지금 시각으로 맞춤 */
    static void pose(Player p, String id, CosmeticClient.Baked b, PlayerModel<?> m, float pt) {
        State s = state(p);
        float t = p.tickCount + pt;
        long seed = p.getUUID().getLeastSignificantBits();
        for (CosmeticClient.Group g : b.groups().values()) {
            JsonObject a = g.anim;
            float rx = 0, ry = 0, rz = 0, sc = 1, sx = 1, sy = 1, sz = 1;
            boolean vis = true;
            Spring st = s.springs.get(id + "/" + g.name);
            if (st != null) { rx += Mth.lerp(pt, st.px, st.x); ry += Mth.lerp(pt, st.py, st.y); rz += Mth.lerp(pt, st.pz, st.z); }
            if (a.has("wiggle")) {
                JsonArray w = a.getAsJsonArray("wiggle");
                float sp = w.get(3).getAsFloat(), ph = w.size() > 4 ? w.get(4).getAsFloat() : 0;
                float k = Mth.sin(t * sp + ph);
                rx += w.get(0).getAsFloat() * k; ry += w.get(1).getAsFloat() * Mth.sin(t * sp * 0.73F + ph + 1.3F); rz += w.get(2).getAsFloat() * Mth.cos(t * sp * 0.91F + ph);
            }
            if (a.has("twitch")) {
                JsonArray w = a.getAsJsonArray("twitch");
                float period = w.get(3).getAsFloat() * 20, len = w.get(4).getAsFloat();
                float off = (float) ((seed >>> 8 & 0xFFFF) % (int) Math.max(1, period));
                float ph = (t + off + g.name.hashCode() % 37) % period;
                if (ph < len) { float k = Mth.sin(ph / len * Mth.PI) ; rx += w.get(0).getAsFloat() * k; ry += w.get(1).getAsFloat() * k; rz += w.get(2).getAsFloat() * k; }
            }
            if (a.has("breathe")) {
                JsonArray w = a.getAsJsonArray("breathe");
                float k = w.get(0).getAsFloat() * Mth.sin(t * w.get(1).getAsFloat() + (w.size() > 2 ? w.get(2).getAsFloat() : 0));
                JsonArray ax = a.has("scale") ? a.getAsJsonArray("scale") : null;
                sx = 1 + k * (ax == null ? 1 : ax.get(0).getAsFloat()); sy = 1 + k * (ax == null ? 1 : ax.get(1).getAsFloat()); sz = 1 + k * (ax == null ? 1 : ax.get(2).getAsFloat());
            }
            if (a.has("blink")) {
                JsonArray w = a.getAsJsonArray("blink");
                float period = w.get(0).getAsFloat() * 20, len = w.get(1).getAsFloat(), ph = w.size() > 2 ? w.get(2).getAsFloat() * 20 : 0;
                if ((t + ph) % period < len) vis = false;
            }
            if (a.has("lid")) {                                                           // 눈꺼풀: 깜빡하는 동안만 보임 (blink 와 반대)
                JsonArray w = a.getAsJsonArray("lid");
                float period = w.get(0).getAsFloat() * 20, len = w.get(1).getAsFloat(), ph = w.size() > 2 ? w.get(2).getAsFloat() * 20 : 0;
                vis = (t + ph) % period < len;
            }
            if (a.has("hang") && g.parent == null) {                                   // 숙여도 아래로 늘어짐
                ModelPart bone = switch (g.bone) { case "head" -> m.head; case "body", "waist" -> m.body; default -> null; };
                if (bone != null) rx -= bone.xRot * Mth.RAD_TO_DEG * a.get("hang").getAsFloat();
            }
            for (ModelPart part : g.parts) {
                part.xRot = g.base.xRot + rx * Mth.DEG_TO_RAD; part.yRot = g.base.yRot + ry * Mth.DEG_TO_RAD; part.zRot = g.base.zRot + rz * Mth.DEG_TO_RAD;
                part.xScale = sx; part.yScale = sy; part.zScale = sz;
                part.visible = vis;
            }
        }
    }
    /** 발광 세기 (0~1) */
    static float glow(Player p, JsonObject g, float pt) {
        float t = p.tickCount + pt;
        float v = g.has("base") ? g.get("base").getAsFloat() : 1F;
        if (g.has("pulse")) { JsonArray a = g.getAsJsonArray("pulse"); v += a.get(0).getAsFloat() * Mth.sin(t * a.get(1).getAsFloat() + (a.size() > 2 ? a.get(2).getAsFloat() : 0)); }
        if (g.has("flash")) {                                                         // 주기마다 한 번 반짝 (빛이 렌즈를 스치고 지나감)
            JsonArray a = g.getAsJsonArray("flash");
            float period = a.get(0).getAsFloat() * 20, len = a.get(1).getAsFloat() * 20, ph = a.size() > 2 ? a.get(2).getAsFloat() * 20 : 0;
            float x = ((t - ph) % period + period) % period;
            v += x < len ? Mth.sin(x / len * Mth.PI) * (a.size() > 3 ? a.get(3).getAsFloat() : 1F) : 0;
        }
        if (g.has("blink")) {
            JsonArray a = g.getAsJsonArray("blink");
            float period = a.get(0).getAsFloat() * 20, len = a.get(1).getAsFloat(), ph = a.size() > 2 ? a.get(2).getAsFloat() * 20 : 0;
            if ((t + ph) % period < len) v = 0;
        }
        return Mth.clamp(v, 0F, 1F);
    }
    /** 입은 지 얼마 안 됐으면 톡 튀어나오는 크기 (1 = 보통) */
    static float popScale(Player p, int slot, float pt) {
        State s = STATES.get(p.getId());
        if (s == null || s.changed[slot] == 0) return 1F;
        float x = (p.level().getGameTime() - s.changed[slot] + pt) / POP;
        if (x >= 1F || x < 0) return 1F;
        float c1 = 2.2F, c3 = c1 + 1;                                                      // easeOutBack
        float k = 1 + c3 * (float) Math.pow(x - 1, 3) + c1 * (float) Math.pow(x - 1, 2);
        return 0.35F + 0.65F * k;
    }
    /** 벗는 중인 치장 (줄어들며 사라짐) */
    static CosmeticClient.Baked ghost(Player p, int slot) { State s = STATES.get(p.getId()); return s == null ? null : s.ghost[slot]; }
    static float ghostScale(Player p, int slot, float pt) {
        State s = STATES.get(p.getId());
        if (s == null || s.ghost[slot] == null) return 0;
        float x = (p.level().getGameTime() - s.ghostAt[slot] + pt) / FADE;
        return x >= 1 ? 0 : (1 - x) * (1 - x);
    }
    static String ghostId(Player p, int slot) { return "ghost" + slot; }
    /** 거울 (치장 창): 방금 입었으면 한 바퀴 돌며 보여 줌 — 돌 각도 (도), 아니면 -1 */
    public static float showOff(Player p, float pt) {
        State s = STATES.get(p.getId());
        if (s == null) return -1;
        long last = 0; for (long c : s.changed) last = Math.max(last, c);
        if (last == 0) return -1;
        float x = (p.level().getGameTime() - last + pt) / 26F;
        if (x < 0 || x >= 1) return -1;
        float k = x < 0.5F ? 4 * x * x * x : 1 - (float) Math.pow(-2 * x + 2, 3) / 2;      // easeInOutCubic
        return k * 360F;
    }
    private static float f(JsonObject o, String k, float d) { return o.has(k) ? o.get(k).getAsFloat() : d; }
}
