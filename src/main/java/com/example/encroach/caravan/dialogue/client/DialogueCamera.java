package com.example.encroach.caravan.dialogue.client;

import net.minecraft.Util;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;

/**
 * 폴아웃 4식 대화 카메라 (12/10 · 77) — tools/caravan/dialog_camera.py 와 같은 수치 (px → 칸: /16).
 * 샷: A 상인 · 내 어깨 너머 / B 나 · 상인 어깨 너머 / C 상인 얼굴 가까이 / D 옆에서 둘 다 / E 넓게.
 * 한 샷 안: 천천히 다가감(8%) · 옆으로 미끄러짐(0.05칸/초) · 손에 든 듯 작은 흔들림. 말하는 사람이 바뀌면 바로 컷(DialogueScreen 이 정함).
 * 180도 규칙: 시작할 때 고른 한쪽(side)에서만 찍음. 샷이 블록에 가려지면 다음 후보 샷, 카메라가 벽에 박히면 앞으로 당김.
 * 시작 · 끝: 지금 시점(1인칭 눈 또는 3인칭 카메라)에서 0.7초 동안 부드럽게 날아감. 대화 동안 3인칭으로 바꿔 내 몸이 보이게, 끝나면 원래대로.
 */
public final class DialogueCamera {
    private DialogueCamera() {}
    static final double GLIDE = 0.7;
    private static boolean active, out;
    private static int merchant;
    private static CameraType prevType;
    private static Vec3 startPos; private static float startYaw, startPitch;
    private static double tBegin, tOut, tShot;
    private static char shot = 'A';
    private static int seed;
    private static double side = 1;
    private static Vec3 lastPos; private static float lastYaw, lastPitch;
    private static Runnable onDone;

    public static void init() {
        NeoForge.EVENT_BUS.addListener(DialogueCamera::hud);
        NeoForge.EVENT_BUS.addListener(DialogueCamera::fov);
        NeoForge.EVENT_BUS.addListener(DialogueCamera::nameTag);
    }
    static double now() { return Util.getMillis() / 1000.0; }
    public static boolean active() { return active; }
    public static int merchant() { return merchant; }

    /** 0~1: 검은 띠 · 시야각이 따라가는 정도 */
    public static double letter() {
        if (!active) return 0;
        double k = out ? 1 - (now() - tOut) / GLIDE : (now() - tBegin) / GLIDE;
        return smooth(Mth.clamp(k, 0, 1));
    }
    static double smooth(double k) { return k * k * (3 - 2 * k); }

    public static void begin(int merchantId) {
        Minecraft mc = Minecraft.getInstance();
        if (active && merchant == merchantId && !out) return;
        merchant = merchantId; active = true; out = false; onDone = null;
        if (!(mc.level != null && mc.level.getEntity(merchantId) != null)) { active = false; return; }
        prevType = mc.options.getCameraType();
        var cam = mc.gameRenderer.getMainCamera();
        startPos = cam.getPosition(); startYaw = cam.getYRot(); startPitch = cam.getXRot();
        if (prevType.isFirstPerson() && mc.player != null) { startPos = mc.player.getEyePosition(); startYaw = mc.player.getYRot(); startPitch = mc.player.getXRot(); }
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        Entity m = mc.level.getEntity(merchantId);
        Player p = mc.player;
        if (p != null) {                                                                      // 상인을 마주 봄
            Vec3 d = m.getEyePosition().subtract(p.getEyePosition());
            float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
            p.setYRot(yaw); p.setYHeadRot(yaw); p.setYBodyRot(yaw); p.setXRot(8F); p.yRotO = yaw; p.xRotO = 8F;
        }
        side = pickSide();
        tBegin = now(); shot = 'A'; tShot = now(); seed = 0;
    }
    /** 컷 (같은 샷이 이어지면 미끄러짐 방향만 바꿈). 가려지면 다음 후보 */
    public static void cut(char want) {
        if (!active || out) return;
        char[] order = switch (want) {
            case 'B' -> new char[]{'B', 'D', 'E'};
            case 'C' -> new char[]{'C', 'A', 'D', 'E'};
            case 'D' -> new char[]{'D', 'A', 'B', 'E'};
            case 'E' -> new char[]{'E', 'D', 'A'};
            default -> new char[]{'A', 'C', 'D', 'E'};
        };
        char pick = want;
        for (char k : order) if (!blocked(k)) { pick = k; break; }
        seed++;
        shot = pick; tShot = now();
    }
    /** 대화 끝: 원래 시점으로 날아간 뒤 done 실행 */
    public static void finish(Runnable done) {
        if (!active) { if (done != null) done.run(); return; }
        if (out) return;
        out = true; tOut = now(); onDone = done;
    }
    /** 강제로 바로 끝 (화면이 닫힘 등) */
    public static void stop() {
        if (!active) return;
        active = false;
        Minecraft mc = Minecraft.getInstance();
        if (prevType != null) mc.options.setCameraType(prevType);
        Runnable r = onDone; onDone = null;
        if (r != null) mc.tell(r);                                                          // 렌더 도중이 아닌 다음 틱에 (화면 닫기 등)
    }

    // ---------------------------------------------------------------- 샷 계산 (칸)
    record Pose(Vec3 pos, Vec3 target) {}
    static Vec3[] heads(float pt) {
        Minecraft mc = Minecraft.getInstance();
        Entity m = mc.level == null ? null : mc.level.getEntity(merchant);
        if (m == null || mc.player == null) return null;
        return new Vec3[]{m.getEyePosition(pt), mc.player.getEyePosition(pt)};
    }
    static Pose shot(char k, Vec3 pm, Vec3 pp, double sd) {
        Vec3 u = new Vec3(pm.x - pp.x, 0, pm.z - pp.z);
        u = u.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : u.normalize();
        Vec3 s = u.cross(new Vec3(0, 1, 0)).normalize().scale(sd), up = new Vec3(0, 1, 0), mid = pm.add(pp).scale(0.5);
        double q = 1 / 16.0;
        return switch (k) {
            case 'B' -> new Pose(pm.add(u.scale(17 * q)).add(s.scale(14 * q)).add(up.scale(3 * q)), pp.add(u.scale(4 * q)).subtract(up.scale(5 * q)).add(s.scale(2 * q)));
            case 'C' -> new Pose(pm.subtract(u.scale(26 * q)).add(s.scale(9 * q)).add(up.scale(q)), pm.subtract(u.scale(3 * q)).subtract(up.scale(2 * q)));
            case 'D' -> new Pose(mid.add(s.scale(30 * q)).add(u.scale(6 * q)).add(up.scale(2 * q)), mid.subtract(up.scale(5 * q)));
            case 'E' -> new Pose(mid.add(s.scale(66 * q)).subtract(u.scale(34 * q)).add(up.scale(34 * q)), mid.subtract(up.scale(16 * q)));
            default -> new Pose(pp.subtract(u.scale(11 * q)).add(s.scale(19 * q)).add(up.scale(3 * q)), pm.subtract(u.scale(4 * q)).subtract(up.scale(5 * q)).subtract(s.scale(q)));
        };
    }
    static Pose moving(char k, Vec3 pm, Vec3 pp, double t, int sd) {
        Pose b = shot(k, pm, pp, side);
        double kk = Math.min(1, t / 4.0), ease = smooth(kk) * 0.5 + kk * 0.5;
        Vec3 d = b.target.subtract(b.pos);
        Vec3 cam = b.pos.add(d.scale(0.08 * ease));
        Vec3 lat = d.cross(new Vec3(0, 1, 0)).normalize();
        cam = cam.add(lat.scale(0.05 * Math.min(t, 6) * (sd % 2 == 0 ? 1 : -1)));
        Vec3 sway = new Vec3(Math.sin(t * 1.3 + sd) * 0.022, Math.sin(t * 1.7 + sd * 2) * 0.016, 0);
        return new Pose(cam.add(sway), b.target.add(sway.scale(0.5)));
    }
    static boolean blockedRay(Vec3 a, Vec3 b) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return false;
        BlockHitResult h = mc.level.clip(new ClipContext(a, b, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player));
        return h.getType() != HitResult.Type.MISS && h.getLocation().distanceToSqr(b) > 0.09;
    }
    static boolean blocked(char k) {
        Vec3[] h = heads(1F);
        if (h == null) return false;
        Pose p = shot(k, h[0], h[1], side);
        return blockedRay(p.pos, h[0]) || blockedRay(p.pos, h[1]);
    }
    static double pickSide() {
        Vec3[] h = heads(1F);
        if (h == null) return 1;
        int a = 0, b = 0;
        for (char k : new char[]{'A', 'B', 'D'}) {
            Pose p1 = shot(k, h[0], h[1], 1), p2 = shot(k, h[0], h[1], -1);
            if (blockedRay(p1.pos, h[0]) || blockedRay(p1.pos, h[1])) a++;
            if (blockedRay(p2.pos, h[0]) || blockedRay(p2.pos, h[1])) b++;
        }
        return b < a ? -1 : 1;
    }
    /** 벽 · 천장에 박히면 앞으로 당김 */
    static Vec3 unclip(Vec3 cam, Vec3 target) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return cam;
        BlockHitResult h = mc.level.clip(new ClipContext(target, cam, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player));
        if (h.getType() == HitResult.Type.MISS) return cam;
        Vec3 dir = target.subtract(cam).normalize();
        return h.getLocation().add(dir.scale(0.15));
    }

    // ---------------------------------------------------------------- 카메라 (CameraDialogueMixin 이 setup 끝에서 부름)
    /** {x, y, z, yaw, pitch} 또는 null (그대로) */
    public static double[] apply(float pt) {
        if (!active) return null;
        Minecraft mc = Minecraft.getInstance();
        Vec3[] h = heads(pt);
        if (h == null) { stop(); return null; }
        double t = now();
        Pose sp = moving(shot, h[0], h[1], t - tShot, seed);
        Vec3 cam = unclip(sp.pos, sp.target);
        Vec3 dir = sp.target.subtract(cam).normalize();
        float yaw = (float) Math.toDegrees(Math.atan2(-dir.x, dir.z)), pitch = (float) -Math.toDegrees(Math.asin(Mth.clamp(dir.y, -1, 1)));
        double gin = Mth.clamp((t - tBegin) / GLIDE, 0, 1);
        if (gin < 1) {                                                                      // 날아 들어감
            double k = smooth(gin);
            cam = startPos.lerp(cam, k);
            yaw = startYaw + Mth.wrapDegrees(yaw - startYaw) * (float) k; pitch = Mth.lerp((float) k, startPitch, pitch);
        }
        if (out) {                                                                          // 원래 시점으로
            double k = smooth(Mth.clamp((t - tOut) / GLIDE, 0, 1));
            Vec3 home; float hy, hp;
            if (prevType != null && prevType.isFirstPerson() && mc.player != null) { home = mc.player.getEyePosition(pt); hy = mc.player.getViewYRot(pt); hp = mc.player.getViewXRot(pt); }
            else { home = startPos; hy = startYaw; hp = startPitch; }
            Vec3 from = lastPos == null ? cam : lastPos;
            if (k >= 1) { stop(); return null; }
            cam = from.lerp(home, k); yaw = lastYaw + Mth.wrapDegrees(hy - lastYaw) * (float) k; pitch = Mth.lerp((float) k, lastPitch, hp);
            return new double[]{cam.x, cam.y, cam.z, yaw, pitch};
        }
        lastPos = cam; lastYaw = yaw; lastPitch = pitch;
        return new double[]{cam.x, cam.y, cam.z, yaw, pitch};
    }

    // ---------------------------------------------------------------- 화면 표시 숨김 · 시야각 · 이름표
    static void hud(RenderGuiLayerEvent.Pre e) { if (active) e.setCanceled(true); }
    static void fov(ViewportEvent.ComputeFov e) {
        if (!active) return;
        double k = letter();
        e.setFOV(Mth.lerp(k, e.getFOV(), 62.0));
    }
    static void nameTag(RenderNameTagEvent e) { if (active) e.setCanRender(TriState.FALSE); }
}
