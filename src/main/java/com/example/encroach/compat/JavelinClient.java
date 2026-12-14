package com.example.encroach.compat;

import com.example.encroach.EncroachConfig;
import com.example.encroach.EncroachMod;
import com.example.encroach.network.JavelinPayloads;
import com.mojang.blaze3d.systems.RenderSystem;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.item.IGun;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Vector3f;

/**
 * 재블린 클라 쪽 (요구 #263 · #265 · #267): 잠금(록온) 판정 + 삐 소리 + 조준 장치(CLU) 화면.
 * 조준 장치 화면은 SBW 재블린 화면을 바탕으로 한 그림(textures/gui/javelin, 요구 #269).
 * 사격 키 누르고 있기 (SBW 방식, 요구 #267): 앞 덮개를 벗긴 관에서 사격 키를 누르면 바로 쏘지 않고 잠금을 시작함
 *   → 누른 채 조준하고 대상을 가운데(10° 안)에 두면 설정 시간(기본 1초) 뒤 잠김 → 서버에 알림. 14° 밖으로 0.5초 벗어나면 놓침.
 *   → 사격 키를 떼면 발사. 잠기지 않았으면 쏘지 않음 (요구 #268).
 * 조준 중에는 1인칭 총 그리기를 건너뛰고 CLU 화면(가운데 창 + 둘레 단추)이 화면을 덮음.
 */
public final class JavelinClient {
    private JavelinClient() {}
    // 조준 장치 화면 그림 (요구 #269): Superb Warfare 재블린 화면(GPL-3.0)을 바탕으로 아주 조금 바꾼 것 — tools/gundocs/jav_hud_sbw.py
    private static ResourceLocation tex(String n) { return EncroachMod.id("textures/gui/javelin/" + n + ".png"); }
    private static final ResourceLocation HUD = tex("hud"), TOP = tex("top"), DIR = tex("dir"), SEEK = tex("seek"),
            MSL_OK = tex("missile_ok"), MSL_NO = tex("missile_no"), FR = tex("frame"), FR_TARGET = tex("frame_target"), FR_LOCK = tex("frame_lock");
    /** 화면에 흰 틀로 보여 줄 후보 대상 (매 틱 고름) */
    private static final java.util.List<Integer> candidates = new java.util.ArrayList<>();

    public static int seekId = -1, lockId = -1, seekTicks, lostTicks, sent = -1;
    public static float aim;
    static boolean holdFire, firing;                 // 사격 키를 누르고 있는 중 · 뗄 때 우리가 직접 쏘는 중
    public static float fov = 70;

    static boolean holding(LocalPlayer p) { return p != null && JavelinRule.is(p.getMainHandItem()); }
    public static float aimProgress(LocalPlayer p, float pt) {
        return holding(p) ? IClientPlayerGunOperator.fromLocalPlayer(p).getClientAimingProgress(pt) : 0;
    }
    /** 조준 장치 화면이 덮을 만큼 조준했나 (1인칭 총 그리기 건너뜀) */
    public static boolean scoped(float pt) { return aimProgress(Minecraft.getInstance().player, pt) >= 0.92F; }

    private static int lockTicksNeeded() { return Math.max(4, (int) Math.round(EncroachConfig.JAVELIN_LOCK_SECONDS.get() * 20)); }
    public static float seekFrac() { return seekId < 0 ? 0 : Mth.clamp(seekTicks / (float) lockTicksNeeded(), 0, 1); }

    private static void send(int id) {
        if (sent == id) return;
        sent = id;
        PacketDistributor.sendToServer(new JavelinPayloads.Lock(id));
    }
    private static void clear() {
        seekId = -1; seekTicks = 0; lostTicks = 0;
        if (lockId >= 0) { lockId = -1; }
        send(-1);
    }
    private static void beep(float pitch, float vol, boolean pling) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(
                (pling ? SoundEvents.NOTE_BLOCK_PLING : SoundEvents.NOTE_BLOCK_BIT).value(), pitch, vol));
    }

    private static void snd(net.minecraft.sounds.SoundEvent e, float vol) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(e, 1.0F, vol));
    }
    private static double angleTo(LocalPlayer p, Entity e) {
        Vec3 to = e.getBoundingBox().getCenter().subtract(p.getEyePosition());
        double d = to.length();
        if (d < 1e-4) return 0;
        return Math.toDegrees(Math.acos(Mth.clamp(to.scale(1 / d).dot(p.getLookAngle()), -1, 1)));
    }
    private static boolean visible(LocalPlayer p, Entity e) {
        Vec3 eye = p.getEyePosition(), c = e.getBoundingBox().getCenter();
        HitResult r = p.level().clip(new ClipContext(eye, c, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        return r.getType() == HitResult.Type.MISS || r.getLocation().distanceTo(eye) >= c.distanceTo(eye) - 0.6;
    }
    /** 앞 덮개를 벗겨 발사 준비가 된 관 */
    static boolean ready(ItemStack st) {
        IGun g = IGun.getIGunOrNull(st);
        return g != null && g.hasBulletInBarrel(st);
    }
    /** TaCZ 사격 처리(LocalPlayerShoot.shoot) 맨 앞에서 부름 (mixin.tacz.LocalPlayerShootMixin). true = 이번 사격은 막음 (누르고 있기 시작) */
    public static boolean interceptShoot(LocalPlayer p) {
        if (firing || !holding(p) || !ready(p.getMainHandItem())) return false;      // 덮개가 씌워져 있으면 TaCZ 가 장전 단계(덮개 벗기기)를 함
        if (!holdFire) { holdFire = true; seekId = -1; seekTicks = 0; lostTicks = 0; }
        return true;
    }
    private static boolean valid(LocalPlayer p, Entity e) {
        return e instanceof LivingEntity le && le.isAlive() && e != p && !e.isSpectator() && e.distanceTo(p) <= EncroachConfig.JAVELIN_RANGE.get();
    }

    /** 매 틱 (클라) */
    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) { seekId = lockId = -1; sent = -1; holdFire = false; return; }
        aim = aimProgress(p, 1.0F);
        ItemStack st = p.getMainHandItem();
        candidates.clear();
        if (holding(p) && aim >= 0.8F) {                                // 시야 안(10°) 대상에 흰 틀 (SBW 처럼)
            for (Entity e : mc.level.entitiesForRendering()) {
                if (candidates.size() >= 16) break;
                if (valid(p, e) && angleTo(p, e) <= 10 && visible(p, e)) candidates.add(e.getId());
            }
        }
        if (!holding(p) || !ready(st)) { holdFire = false; if (seekId >= 0 || lockId >= 0 || sent >= 0) clear(); return; }
        if (holdFire && !com.tacz.guns.client.input.ShootKey.SHOOT_KEY.isDown()) {     // 사격 키를 뗌
            holdFire = false;
            if (lockId >= 0) {                                         // 잠겼을 때만 발사 (요구 #268)
                send(lockId);
                firing = true;
                try { IClientPlayerGunOperator.fromLocalPlayer(p).shoot(); } finally { firing = false; }
            } else beep(0.5F, 0.5F, false);                              // 안 잠김 → 안 쏨 (낮은 삐)
            seekId = -1; seekTicks = 0; lockId = -1;
            return;
        }
        if (!holdFire || aim < 0.85F) { if (seekId >= 0 || lockId >= 0) { seekId = -1; seekTicks = 0; lockId = -1; send(-1); } return; }
        if (lockId >= 0) {                                              // 잠김 유지
            Entity t = mc.level.getEntity(lockId);
            if (t != null && valid(p, t) && angleTo(p, t) <= 14 && visible(p, t)) {
                lostTicks = 0;
                if (p.tickCount % 2 == 0) snd(com.example.encroach.sound.ModSounds.JAVELIN_LOCKED.get(), 0.7F);   // 잠김: 짧은 삐가 이어짐 (SBW 소리)
            } else if (++lostTicks > 10) { lockId = -1; seekId = -1; seekTicks = 0; send(-1); }
            return;
        }
        Entity best = null; double bestA = 10.0;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!valid(p, e)) continue;
            double a = angleTo(p, e);
            if (a < bestA) { bestA = a; best = e; }
        }
        if (best != null && !visible(p, best)) best = null;
        if (best == null) { seekId = -1; seekTicks = 0; return; }
        if (best.getId() != seekId) { seekId = best.getId(); seekTicks = 0; }
        seekTicks++;
        if (seekTicks % 22 == 1) snd(com.example.encroach.sound.ModSounds.JAVELIN_LOCKING.get(), 0.8F);   // 잠그는 중 (SBW 소리, 1.1초)
        if (seekTicks >= lockTicksNeeded()) { lockId = seekId; send(lockId); snd(com.example.encroach.sound.ModSounds.JAVELIN_LOCKED.get(), 1.0F); }
    }

    // ---------------------------------------------------------------- 화면
    /** 세계 좌표 → 화면 (GUI 좌표), 뒤에 있으면 null */
    private static float[] project(Vec3 w, int W, int H) {
        Camera cam = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vec3 c = cam.getPosition();
        Vector3f f = cam.getLookVector(), u = cam.getUpVector(), l = cam.getLeftVector();
        double vx = w.x - c.x, vy = w.y - c.y, vz = w.z - c.z;
        double z = vx * f.x() + vy * f.y() + vz * f.z();
        if (z < 0.05) return null;
        double x = -(vx * l.x() + vy * l.y() + vz * l.z()), y = vx * u.x() + vy * u.y() + vz * u.z();
        double t = Math.tan(Math.toRadians(fov) / 2);
        return new float[]{(float) (W / 2.0 + x / z / t * (H / 2.0)), (float) (H / 2.0 - y / z / t * (H / 2.0)), (float) z};
    }

    public static void render(GuiGraphics g, DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null || mc.options.hideGui || !mc.options.getCameraType().isFirstPerson()) return;
        float pt = dt.getGameTimeDeltaPartialTick(true);
        float a = Mth.clamp((aimProgress(p, pt) - 0.8F) / 0.12F, 0, 1);
        if (a <= 0) return;
        int W = g.guiWidth(), H = g.guiHeight();
        ItemStack st = p.getMainHandItem();
        // 정사각 화면 (높이의 1.35배, 가운데) + 양옆 검게
        int S = (int) (Math.min(W, H) * 1.35F), x0 = (W - S) / 2, y0 = (H - S) / 2;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1, 1, 1, a);
        g.blit(HUD, x0, y0, S, S, 0, 0, 512, 512, 512, 512);
        boolean seeking = seekId >= 0 || lockId >= 0;
        g.blit(JavelinRule.direct(st) ? DIR : TOP, x0, y0, S, S, 0, 0, 512, 512, 512, 512);
        g.blit(ready(st) ? MSL_OK : MSL_NO, x0, y0, S, S, 0, 0, 512, 512, 512, 512);
        if (lockId >= 0 || (seeking && (p.tickCount / 3) % 2 == 0)) g.blit(SEEK, x0, y0, S, S, 0, 0, 512, 512, 512, 512);
        int black = (int) (a * 255) << 24;
        if (x0 > 0) { g.fill(0, 0, x0, H, black); g.fill(x0 + S, 0, W, H, black); }
        if (y0 > 0) { g.fill(0, 0, W, y0, black); g.fill(0, y0 + S, W, H, black); }
        // 대상 틀 24×24: 후보 = 흰 틀, 잠그는 대상 = 호박색 + 삼각형, 잠김 = LOCK
        for (int id : candidates) {
            if (id == seekId || id == lockId) continue;
            frame(g, mc.level.getEntity(id), FR, pt, W, H);
        }
        if (lockId >= 0) frame(g, mc.level.getEntity(lockId), FR_LOCK, pt, W, H);
        else if (seekId >= 0) frame(g, mc.level.getEntity(seekId), FR_TARGET, pt, W, H);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.disableBlend();
    }

    private static void frame(GuiGraphics g, Entity e, ResourceLocation tex, float pt, int W, int H) {
        if (e == null) return;
        float[] s = project(e.getPosition(pt).add(0, e.getBbHeight() / 2, 0), W, H);
        if (s == null) return;
        g.blit(tex, (int) s[0] - 12, (int) s[1] - 12, 24, 24, 0, 0, 64, 64, 64, 64);
    }

    private static int withA(int argb, float a) { return ((int) (((argb >>> 24) & 0xFF) * a) << 24) | (argb & 0xFFFFFF); }

}
