package com.example.encroach.compat;

import com.example.encroach.EncroachConfig;
import com.example.encroach.EncroachMod;
import com.example.encroach.entity.JavelinMissileEntity;
import com.example.encroach.network.JavelinPayloads;
import com.mojang.blaze3d.systems.RenderSystem;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.item.IGun;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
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

import java.util.ArrayList;
import java.util.List;

/**
 * 9K38 이글라 클라 쪽 (요구 #273, SBW 이글라 방식): 조준(오른쪽 클릭)을 유지하면 시야 20° 안의 <b>날아다니는 대상</b>을 찾아
 * 설정 시간(기본 1.5초) 뒤 잠김 → 서버에 알림. 25° 밖으로 0.5초 벗어나면 놓침. 잠겼을 때만 사격 키로 발사 (안 잠기면 TaCZ 사격을 막고 낮은 삐).
 * 조준 화면: SBW 이글라 조준경 그림 바탕(textures/gui/igla/scope.png) + 대상 틀(흰 = 후보, 호박 + 삼각형 = 잠그는 중, LOCK = 잠김).
 */
public final class IglaClient {
    private IglaClient() {}
    private static final ResourceLocation SCOPE = EncroachMod.id("textures/gui/igla/scope.png");
    private static final ResourceLocation FR = EncroachMod.id("textures/gui/javelin/frame.png"), FR_TARGET = EncroachMod.id("textures/gui/javelin/frame_target.png"),
            FR_LOCK = EncroachMod.id("textures/gui/javelin/frame_lock.png");
    public static int seekId = -1, lockId = -1, seekTicks, lostTicks, sent = -1;
    private static final List<Integer> candidates = new ArrayList<>();

    static boolean holding(LocalPlayer p) { return p != null && IglaRule.is(p.getMainHandItem()); }
    public static float aimProgress(LocalPlayer p, float pt) {
        return holding(p) ? IClientPlayerGunOperator.fromLocalPlayer(p).getClientAimingProgress(pt) : 0;
    }
    public static boolean scoped(float pt) { return aimProgress(Minecraft.getInstance().player, pt) >= 0.92F; }
    static boolean loaded(ItemStack st) {
        IGun g = IGun.getIGunOrNull(st);
        return g != null && (g.hasBulletInBarrel(st) || g.getCurrentAmmoCount(st) > 0);
    }
    private static int lockTicksNeeded() { return Math.max(4, (int) Math.round(EncroachConfig.IGLA_LOCK_SECONDS.get() * 20)); }

    private static void send(int id) {
        if (sent == id) return;
        sent = id;
        PacketDistributor.sendToServer(new JavelinPayloads.Lock(id));
    }
    private static void clear() { seekId = -1; lockId = -1; seekTicks = 0; lostTicks = 0; send(-1); }
    private static void snd(SoundEvent e, float vol) { Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(e, 1.0F, vol)); }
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
    private static boolean valid(LocalPlayer p, Entity e) {
        return e instanceof LivingEntity le && le.isAlive() && e != p && !e.isSpectator()
                && e.distanceTo(p) <= EncroachConfig.IGLA_RANGE.get() && JavelinMissileEntity.airborne(e);
    }

    /** TaCZ 사격 처리 맨 앞 (mixin.tacz.LocalPlayerShootMixin). true = 막음 — 잠기지 않았으면 쏘지 않음 */
    public static boolean interceptShoot(LocalPlayer p) {
        if (!holding(p) || !loaded(p.getMainHandItem())) return false;
        if (lockId >= 0) { send(lockId); return false; }
        snd(SoundEvents.NOTE_BLOCK_BIT.value(), 0.5F);
        return true;
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        candidates.clear();
        if (p == null || mc.level == null) { seekId = lockId = -1; sent = -1; return; }
        float aim = aimProgress(p, 1.0F);
        if (!holding(p) || aim < 0.85F || !loaded(p.getMainHandItem())) { if (seekId >= 0 || lockId >= 0 || sent >= 0) clear(); return; }
        for (Entity e : mc.level.entitiesForRendering()) {
            if (candidates.size() >= 16) break;
            if (valid(p, e) && angleTo(p, e) <= 20 && visible(p, e)) candidates.add(e.getId());
        }
        if (lockId >= 0) {                                                  // 잠김 유지
            Entity t = mc.level.getEntity(lockId);
            if (t != null && valid(p, t) && angleTo(p, t) <= 25 && visible(p, t)) {
                lostTicks = 0;
                if (p.tickCount % 2 == 0) snd(com.example.encroach.sound.ModSounds.IGLA_LOCKED.get(), 0.7F);
            } else if (++lostTicks > 10) clear();
            return;
        }
        Entity best = null; double bestA = 20.0;
        for (int id : candidates) {
            Entity e = mc.level.getEntity(id);
            if (e == null) continue;
            double a = angleTo(p, e);
            if (a < bestA) { bestA = a; best = e; }
        }
        if (best == null) { seekId = -1; seekTicks = 0; return; }
        if (best.getId() != seekId) { seekId = best.getId(); seekTicks = 0; }
        seekTicks++;
        if (seekTicks % 39 == 1) snd(com.example.encroach.sound.ModSounds.IGLA_LOCKING.get(), 0.8F);   // 잠그는 중 (SBW 소리 2초)
        if (seekTicks >= lockTicksNeeded()) { lockId = seekId; send(lockId); snd(com.example.encroach.sound.ModSounds.IGLA_LOCKED.get(), 1.0F); }
    }

    // ---------------------------------------------------------------- 화면
    private static float[] project(Vec3 w, int W, int H) {
        Camera cam = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vec3 c = cam.getPosition();
        Vector3f f = cam.getLookVector(), u = cam.getUpVector(), l = cam.getLeftVector();
        double vx = w.x - c.x, vy = w.y - c.y, vz = w.z - c.z;
        double z = vx * f.x() + vy * f.y() + vz * f.z();
        if (z < 0.05) return null;
        double x = -(vx * l.x() + vy * l.y() + vz * l.z()), y = vx * u.x() + vy * u.y() + vz * u.z();
        double t = Math.tan(Math.toRadians(JavelinClient.fov) / 2);
        return new float[]{(float) (W / 2.0 + x / z / t * (H / 2.0)), (float) (H / 2.0 - y / z / t * (H / 2.0))};
    }
    public static void render(GuiGraphics g, DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null || mc.options.hideGui || !mc.options.getCameraType().isFirstPerson()) return;
        float pt = dt.getGameTimeDeltaPartialTick(true);
        float a = Mth.clamp((aimProgress(p, pt) - 0.83F) / 0.09F, 0, 1);
        if (a <= 0) return;
        int W = g.guiWidth(), H = g.guiHeight();
        int S = (int) (Math.min(W, H) * 1.5F), x0 = (W - S) / 2, y0 = (H - S) / 2;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1, 1, 1, a);
        g.blit(SCOPE, x0, y0, S, S, 0, 0, 1024, 1024, 1024, 1024);
        for (int id : candidates) if (id != seekId && id != lockId) frame(g, mc.level.getEntity(id), FR, pt, W, H);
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
}
