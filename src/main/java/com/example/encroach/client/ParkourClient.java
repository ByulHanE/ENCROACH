package com.example.encroach.client;

import com.example.encroach.BodyConfig;
import com.example.encroach.EncroachMod;
import com.example.encroach.network.SurvivalPayloads;
import com.example.encroach.survival.Parkour;
import com.example.encroach.survival.Survival;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;

/**
 * 요구 #237 파쿠르 (ParCool! 참고) — 클라: 동작 판정 · 움직임 · 1인칭 시점 연출 · 3인칭 자세.
 *  뛰어넘기   : 달리는 중 1칸 높이 장애물에 부딪힘 (뒤 위쪽이 비어 있음) → 짚고 넘어감
 *  매달리기   : 공중에서 점프 키를 누른 채 앞의 벽 끝(발에서 1.3~2.3칸 위)을 잡음 → 점프 키를 다시 누르면 기어오름, 웅크리기 = 놓음
 *  벽 차기    : 공중에서 벽에 붙은 채 점프 키를 새로 누름 → 벽 반대쪽 위로 뜀 (땅에 닿기 전 최대 N번)
 *  낙법 구르기: 떨어지는 중 웅크리기 키 → 착지하면 앞으로 구름 (서버가 낙하 피해를 줄임)
 *  슬라이딩   : 달리는 중 웅크리기 키 → 몸을 낮춰 미끄러짐 (1칸 틈 통과)
 *  지구력: 서버가 보낸 값(Survival.client* · Parkour.c*)으로 미리 보고, 모자라면 하지 않고 지구력 줄을 붉게 깜빡임. 서버가 다시 확인.
 *  화면 안내 문구는 띄우지 않음 (직접 해 보며 알게 — 요구 2026-12-02 방향).
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class ParkourClient {
    private ParkourClient() {}
    static final int NONE = 0, HANG = 1, CLIMB = 2, VAULT = 3, SLIDE = 4, ROLL = 5, WALL = 6;
    /** 동작별 길이(틱) — 1인칭 연출 · 3인칭 자세 진행도 */
    static int len(int s) { return switch (s) { case CLIMB -> 12; case VAULT -> 10; case ROLL -> 10; case WALL -> 8; case SLIDE -> Math.max(4, Parkour.cSlideTicks); default -> 20; }; }

    static int state = NONE, stateTick, startAge;
    static double ax, ay, az, fx, fz = 1, side = 1;
    static boolean jumpWas, sneakWas, jumpReleased, wasOnGround = true, sprintPrev;
    static int grabCooldown, wallCooldown, wallJumps, airTicks, rollArmed;
    static float maxFall;
    static long denyUntil, lastDenyFlash;

    /** 다른 플레이어의 동작 (서버가 알려 줌): 엔티티 id → (동작, 시작 tickCount) */
    record Anim(int kind, int start) {}
    static final Map<Integer, Anim> REMOTE = new HashMap<>();

    // ================================================================ 판정 도우미
    static float cost(int kind) {
        return switch (kind) {
            case Parkour.VAULT -> Parkour.cVaultCost; case Parkour.GRAB -> Parkour.cGrabCost; case Parkour.CLIMB -> Parkour.cClimbCost;
            case Parkour.WALL_JUMP -> Parkour.cWallCost; case Parkour.ROLL_ARM, Parkour.ROLL -> Parkour.cRollCost; case Parkour.SLIDE -> Parkour.cSlideCost;
            default -> 0;
        } * Math.max(0.01F, Parkour.cMul);
    }
    static boolean enabled(int kind) {
        if (!Survival.clientHas || !Parkour.cOn) return false;
        return switch (kind) {
            case Parkour.VAULT -> Parkour.cVault; case Parkour.GRAB, Parkour.CLIMB -> Parkour.cClimb; case Parkour.WALL_JUMP -> Parkour.cWall;
            case Parkour.ROLL_ARM, Parkour.ROLL -> Parkour.cRoll; case Parkour.SLIDE -> Parkour.cSlide; default -> true;
        };
    }
    /** 해도 되는가 (서버 값 기준). loud = 직접 누른 동작이라 안 되면 지구력 줄을 깜빡임 */
    static boolean can(Player p, int kind, boolean loud) {
        if (!enabled(kind)) return false;
        boolean legs = kind == Parkour.VAULT || kind == Parkour.CLIMB || kind == Parkour.WALL_JUMP || kind == Parkour.SLIDE;
        boolean arms = kind == Parkour.GRAB || kind == Parkour.CLIMB;
        if ((legs && !Parkour.cLegsOk) || (arms && !Parkour.cArmsOk)) { if (loud) flash(); return false; }
        if (p.getAbilities().instabuild || !Survival.clientStaminaOn) return true;
        if (Survival.clientExhausted || Survival.clientStamina < cost(kind)) { if (loud) flash(); return false; }
        return true;
    }
    static void flash() { long now = System.currentTimeMillis(); if (now - lastDenyFlash > 250) { denyUntil = now + 650; lastDenyFlash = now; } }
    /** 지구력 줄: 파쿠르가 막혔음 (StatusHud 가 붉게 깜빡임) */
    public static boolean denyFlash() { return System.currentTimeMillis() < denyUntil; }
    /** 보내고 서버 값이 오기 전까지 지구력을 미리 깎아 둠 (연속 동작 방지) */
    static void send(Player p, int kind) {
        PacketDistributor.sendToServer(new SurvivalPayloads.ParkourAct(kind));
        if (kind != Parkour.ROLL_ARM && kind != Parkour.DROP && kind != Parkour.SLIDE_END && !p.getAbilities().instabuild && Survival.clientStaminaOn)
            Survival.clientStamina = Math.max(0, Survival.clientStamina - cost(kind));
    }
    static void enter(Player p, int s) { state = s; stateTick = 0; startAge = p.tickCount; }
    static void look(Player p) {
        float yaw = p.getYRot() * Mth.DEG_TO_RAD;
        fx = -Mth.sin(yaw); fz = Mth.cos(yaw);
    }
    static boolean forward(LocalPlayer p) { return p.input != null && p.input.forwardImpulse > 0.5F; }
    static boolean free(Player p, AABB box) { return p.level().noCollision(p, box); }

    // ================================================================ 매 틱 (본인)
    @SubscribeEvent
    public static void pre(PlayerTickEvent.Pre e) {
        var mc = Minecraft.getInstance();
        if (!(e.getEntity() instanceof LocalPlayer p) || p != mc.player) return;
        boolean jump = mc.screen == null && mc.options.keyJump.isDown();
        boolean sneak = mc.screen == null && mc.options.keyShift.isDown();
        boolean jumpPress = jump && !jumpWas, sneakPress = sneak && !sneakWas;
        jumpWas = jump; sneakWas = sneak;
        if (grabCooldown > 0) grabCooldown--;
        if (wallCooldown > 0) wallCooldown--;
        boolean ground = p.onGround();
        if (ground) { airTicks = 0; wallJumps = 0; } else airTicks++;
        if (!ground) maxFall = Math.max(maxFall, p.fallDistance);
        boolean blocked = !p.isAlive() || p.isSpectator() || p.getAbilities().flying || p.isPassenger() || p.isFallFlying() || p.isInWater() || p.isInLava()
                || p.onClimbable() || p.isSleeping() || !Survival.clientHas || !Parkour.cOn;
        if (blocked) {
            if (state == HANG) drop(p, true);
            if (state == SLIDE) endSlide(p, true);
            state = NONE; rollArmed = 0; wasOnGround = ground; return;
        }
        stateTick++;
        Vec3 v = p.getDeltaMovement();
        switch (state) {
            case HANG -> {
                if (!jump) jumpReleased = true;
                if (sneakPress || !wallAhead(p, 0.45) || (Survival.clientStaminaOn && !p.getAbilities().instabuild && Survival.clientStamina <= 0)
                        || stateTick > Parkour.cHangMax * 20) { drop(p, true); grabCooldown = 10; }
                else if (jumpPress && jumpReleased) {
                    if (can(p, Parkour.CLIMB, true)) { enter(p, CLIMB); p.setDeltaMovement(fx * 0.04, 0.62, fz * 0.04); send(p, Parkour.CLIMB); }
                }
            }
            case CLIMB -> {
                if (stateTick <= 9) p.setDeltaMovement(fx * 0.22, v.y, fz * 0.22);                 // 머리가 벽 끝을 넘으면 앞으로 올라섬
                if (stateTick > len(CLIMB) || (ground && stateTick > 3)) state = NONE;
            }
            case VAULT -> {
                if (stateTick <= 5) p.setDeltaMovement(fx * 0.38, v.y, fz * 0.38);
                if (stateTick > len(VAULT) || (ground && stateTick > 4)) state = NONE;
            }
            case SLIDE -> slideTick(p, v, ground);
            case ROLL -> {
                if (ground && stateTick <= 8) { double sp = 0.34 * (1 - stateTick / 10.0) + 0.06; p.setDeltaMovement(fx * sp, v.y, fz * sp); }
                if (stateTick >= len(ROLL)) state = NONE;
            }
            case WALL -> { if (stateTick > len(WALL)) state = NONE; }
            default -> {}
        }
        boolean running = p.isSprinting() || sprintPrev;                                           // 벽에 부딪힌 틱에 바닐라가 달리기를 끄므로 직전 틱 값도 봄
        sprintPrev = p.isSprinting();
        if (state == NONE || state == WALL) {
            if (ground) {
                if (sneakPress && running && forward(p) && can(p, Parkour.SLIDE, true)) startSlide(p);
                else if (state == NONE && running && p.horizontalCollision && forward(p) && !p.isCrouching()) tryVault(p);
            } else {
                if (rollArmed > 0) rollArmed--;
                if (sneakPress && v.y < -0.2 && p.fallDistance > 1.2F && enabled(Parkour.ROLL_ARM)) { rollArmed = 12; send(p, Parkour.ROLL_ARM); }
                if (jump && grabCooldown == 0 && airTicks > 1 && !sneak && tryGrab(p, jumpPress)) {}
                else if (jumpPress && airTicks > 2 && wallCooldown == 0 && wallJumps < Parkour.cWallMax) tryWallJump(p);
            }
        }
        if (ground && !wasOnGround && rollArmed > 0 && maxFall >= 2.5F && state != ROLL && can(p, Parkour.ROLL, false)) {    // 착지 = 구르기 (서버가 피해를 줄임)
            look(p); enter(p, ROLL);
            if (!p.getAbilities().instabuild && Survival.clientStaminaOn) Survival.clientStamina = Math.max(0, Survival.clientStamina - cost(Parkour.ROLL));
        }
        if (ground) { maxFall = 0; rollArmed = 0; }
        wasOnGround = ground;
    }
    /** 매달림: 움직임이 끝난 뒤 잡은 자리로 되돌림 (중력 · 입력 무시) — 다음 틱 시작 위치도 같아서 화면이 떨리지 않음 */
    @SubscribeEvent
    public static void post(PlayerTickEvent.Post e) {
        var mc = Minecraft.getInstance();
        if (!(e.getEntity() instanceof LocalPlayer p) || p != mc.player || state != HANG) return;
        p.setPos(ax, ay, az);
        p.setDeltaMovement(Vec3.ZERO);
        p.resetFallDistance();
        p.setSprinting(false);
    }

    // ---------------------------------------------------------------- 뛰어넘기
    static void tryVault(LocalPlayer p) {
        if (!enabled(Parkour.VAULT)) return;
        look(p);
        var lv = p.level();
        double px = p.getX() + fx * 0.8, pz = p.getZ() + fz * 0.8;
        BlockPos b = BlockPos.containing(px, p.getY() + 0.5, pz);
        VoxelShape sh = lv.getBlockState(b).getCollisionShape(lv, b);
        if (sh.isEmpty()) return;
        double top = b.getY() + sh.max(Direction.Axis.Y), h = top - p.getY();
        if (h < 0.55 || h > 1.3) return;
        AABB bb = p.getBoundingBox();
        if (!free(p, bb.move(0, h + 0.05, 0)) || !free(p, bb.move(fx * 0.9, h + 0.05, fz * 0.9))) return;     // 위 · 넘어간 자리가 비어 있음
        if (!can(p, Parkour.VAULT, false)) { flash(); return; }
        enter(p, VAULT);
        side = (p.tickCount & 1) == 0 ? 1 : -1;
        p.setDeltaMovement(fx * 0.38, 0.40 + Math.max(0, h - 1.0) * 0.25, fz * 0.38);
        send(p, Parkour.VAULT);
    }

    // ---------------------------------------------------------------- 매달리기 → 기어오르기
    static boolean wallAhead(Player p, double d) { return !free(p, p.getBoundingBox().move(fx * d, 0, fz * d).deflate(0.02, 0.1, 0.02)); }
    static boolean tryGrab(LocalPlayer p, boolean press) {
        if (!enabled(Parkour.GRAB)) return false;
        look(p);
        if (!wallAhead(p, 0.35)) return false;
        var lv = p.level();
        double px = p.getX() + fx * 0.75, pz = p.getZ() + fz * 0.75;
        for (int yb = Mth.floor(p.getY() + 0.8); yb <= Mth.floor(p.getY() + 2.4); yb++) {
            BlockPos b = BlockPos.containing(px, yb, pz);
            VoxelShape sh = lv.getBlockState(b).getCollisionShape(lv, b);
            if (sh.isEmpty()) continue;
            double top = b.getY() + sh.max(Direction.Axis.Y), rel = top - p.getY();
            if (rel < 1.3 || rel > 2.3) continue;
            AABB above = new AABB(px - 0.3, top + 0.01, pz - 0.3, px + 0.3, top + 1.5, pz + 0.3);          // 올라설 자리 (웅크린 높이 이상)
            if (!free(p, above)) continue;
            double ny = top - 2.05;
            if (Math.abs(ny - p.getY()) > 0.7) return false;
            if (!free(p, p.getBoundingBox().move(0, ny - p.getY(), 0))) return false;
            if (!can(p, Parkour.GRAB, press)) return false;
            ax = p.getX(); ay = ny; az = p.getZ();
            enter(p, HANG); jumpReleased = false;
            p.setDeltaMovement(Vec3.ZERO);
            send(p, Parkour.GRAB);
            return true;
        }
        return false;
    }
    static void drop(Player p, boolean tell) {
        if (state == HANG && tell) send(p, Parkour.DROP);
        state = NONE;
    }

    // ---------------------------------------------------------------- 벽 차기
    static void tryWallJump(LocalPlayer p) {
        if (!enabled(Parkour.WALL_JUMP)) return;
        AABB bb = p.getBoundingBox().deflate(0, 0.2, 0);
        double best = -9, nx = 0, nz = 0;
        float yaw = p.getYRot() * Mth.DEG_TO_RAD;
        double lx = -Mth.sin(yaw), lz = Mth.cos(yaw);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (free(p, bb.move(d.getStepX() * 0.3, 0, d.getStepZ() * 0.3))) continue;
            double score = -(d.getStepX() * lx + d.getStepZ() * lz);                                // 벽에서 멀어지는 쪽을 보고 있을수록
            if (score > best) { best = score; nx = -d.getStepX(); nz = -d.getStepZ(); }
        }
        if (best < -8) return;
        if (!can(p, Parkour.WALL_JUMP, true)) return;
        double fwd = Math.max(0, lx * nx + lz * nz) * 0.12 + 0.06;
        p.setDeltaMovement(nx * 0.38 + lx * fwd, 0.52, nz * 0.38 + lz * fwd);
        side = (nx * lz - nz * lx) >= 0 ? 1 : -1;
        fx = lx; fz = lz;
        enter(p, WALL); wallJumps++; wallCooldown = 6;
        p.resetFallDistance(); maxFall = 0;
        send(p, Parkour.WALL_JUMP);
    }

    // ---------------------------------------------------------------- 슬라이딩
    static void startSlide(LocalPlayer p) {
        look(p);
        enter(p, SLIDE);
        p.setForcedPose(Pose.SWIMMING);
        Vec3 v = p.getDeltaMovement();
        p.setDeltaMovement(fx * Parkour.cSlideSpeed, v.y, fz * Parkour.cSlideSpeed);
        send(p, Parkour.SLIDE);
    }
    static void slideTick(LocalPlayer p, Vec3 v, boolean ground) {
        int n = len(SLIDE);
        if (ground) {
            double sp = Parkour.cSlideSpeed * (1 - stateTick / (double) n) + 0.08;
            p.setDeltaMovement(fx * sp, v.y, fz * sp);
        }
        if (stateTick >= n || (p.horizontalCollision && stateTick > 2)) endSlide(p, true);
    }
    static void endSlide(Player p, boolean tell) {
        if (p.getForcedPose() == Pose.SWIMMING) p.setForcedPose(null);        // 막혀 있으면 바닐라가 알아서 기어가기 자세로
        if (tell) send(p, Parkour.SLIDE_END);
        state = NONE;
    }

    // ================================================================ 서버에서 온 것
    public static void deny(int kind) {
        flash();
        var p = Minecraft.getInstance().player;
        if (p == null) return;
        if ((kind == Parkour.GRAB || kind == Parkour.CLIMB) && state == HANG) { state = NONE; grabCooldown = 10; }
        if (kind == Parkour.SLIDE && state == SLIDE) endSlide(p, false);
        if (kind == Parkour.ROLL_ARM) rollArmed = 0;
    }
    public static void remote(int id, int kind) {
        var mc = Minecraft.getInstance();
        if (mc.level == null) return;
        var ent = mc.level.getEntity(id);
        if (ent == null) return;
        if (ent == mc.player) {
            if (kind == Parkour.ROLL && state != ROLL && mc.player.onGround()) { look(mc.player); enter(mc.player, ROLL); }
            if (kind == Parkour.DROP && state == HANG) state = NONE;
            return;
        }
        if (kind == Parkour.DROP || kind == Parkour.SLIDE_END) { REMOTE.remove(id); return; }
        REMOTE.put(id, new Anim(kind, ent.tickCount));
    }
    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut e) { REMOTE.clear(); state = NONE; }

    /** 그릴 동작 (본인 = 지금 상태, 남 = 서버가 알려 준 것) → {동작, 진행 틱} */
    static int[] animOf(LivingEntity e, float age) {
        var mc = Minecraft.getInstance();
        if (e == mc.player) return state == NONE ? null : new int[]{state, 0};
        Anim a = REMOTE.get(e.getId());
        if (a == null) return null;
        int s = switch (a.kind) { case Parkour.GRAB -> HANG; case Parkour.CLIMB -> CLIMB; case Parkour.VAULT -> VAULT; case Parkour.SLIDE -> SLIDE;
            case Parkour.ROLL -> ROLL; case Parkour.WALL_JUMP -> WALL; default -> NONE; };
        float t = age - a.start;
        if (s == NONE || (s != HANG && t > len(s) + 2) || (s == HANG && (t > 400 || e.onGround()))) { REMOTE.remove(e.getId()); return null; }
        return new int[]{s, 0};
    }
    static float progress(LivingEntity e, int s, float age) {
        var mc = Minecraft.getInstance();
        float t = e == mc.player ? (stateTick + (age - Mth.floor(age))) : age - REMOTE.get(e.getId()).start;
        return Mth.clamp(t / len(s), 0, 1);
    }

    // ================================================================ 1인칭 시점 연출
    @SubscribeEvent
    public static void camera(ViewportEvent.ComputeCameraAngles e) {
        var mc = Minecraft.getInstance();
        var p = mc.player;
        if (p == null || state == NONE || !mc.options.getCameraType().isFirstPerson()) return;
        double k = BodyConfig.PARKOUR_CAMERA.get();
        float t = (float) ((stateTick + e.getPartialTick()) / len(state));
        float u = Mth.clamp(t, 0, 1), s = Mth.sin(u * Mth.PI);
        switch (state) {
            case HANG -> e.setPitch(e.getPitch() + (float) (Mth.sin((p.tickCount + (float) e.getPartialTick()) * 0.12F) * 0.6 * k));
            case CLIMB -> e.setPitch(e.getPitch() + (float) (s * 14 * k));
            case VAULT -> { e.setRoll(e.getRoll() + (float) (s * 9 * k * side)); e.setPitch(e.getPitch() + (float) (s * 6 * k)); }
            case WALL -> e.setRoll(e.getRoll() + (float) (s * 10 * k * side));
            case SLIDE -> { e.setRoll(e.getRoll() + (float) (Math.min(1, u * 5) * (1 - u) * 6 * k)); e.setPitch(e.getPitch() - (float) (s * 3 * k)); }
            case ROLL -> {
                if (BodyConfig.PARKOUR_ROLL_SPIN.get()) { float q = u * u * (3 - 2 * u); e.setPitch(e.getPitch() + q * 360F); }
                else e.setPitch(e.getPitch() + (float) (s * 25 * k));
            }
            default -> {}
        }
    }

    // ================================================================ 3인칭 자세 (PlayerModelSmokeMixin → setupAnim 끝)
    public static void pose(PlayerModel<?> m, LivingEntity e, float age) {
        if (e.hasEffect(com.example.encroach.effect.ModEffects.PARACHUTING)) {        // 넝마 낙하산: 양팔 위로 벌려 줄을 잡는 자세
            arm(m, true, -2.5F, 0, -0.35F, 0.12F);
            arm(m, false, -2.5F, 0, 0.35F, 0.12F);
            m.leftSleeve.copyFrom(m.leftArm); m.rightSleeve.copyFrom(m.rightArm);
            return;
        }
        int[] a = animOf(e, age);
        if (a == null) return;
        int s = a[0];
        if (s == SLIDE) return;                                                                   // 슬라이딩 = 바닐라 엎드린 자세
        float u = progress(e, s, age), sn = Mth.sin(u * Mth.PI);
        switch (s) {
            case HANG -> {
                float sw = Mth.sin(age * 0.15F) * 0.08F;
                arm(m, true, -2.95F, 0, 0.12F, 0.25F); arm(m, false, -2.95F, 0, -0.12F, 0.25F);
                leg(m, true, 0.15F + sw, 0.05F, 0.35F); leg(m, false, -0.05F - sw, -0.05F, 0.5F);
                m.body.xRot = 0; m.head.xRot = Math.min(m.head.xRot, -0.35F);
            }
            case CLIMB -> {
                float ar = Mth.lerp(u, -2.7F, -0.35F);
                arm(m, true, ar, 0, 0.2F, 0.4F * (1 - u)); arm(m, false, ar, 0, -0.2F, 0.4F * (1 - u));
                leg(m, true, -1.3F * sn, 0, 1.6F * sn); leg(m, false, 0.3F * sn, 0, 0.6F * sn);
                m.body.xRot = 0.45F * sn;
            }
            case VAULT -> {
                arm(m, true, -0.55F, 0, 0.1F, 0.1F); arm(m, false, -1.5F * sn, 0, -0.9F * sn, 0.3F);
                leg(m, true, -1.2F * sn, 0.5F * sn, 1.4F * sn); leg(m, false, -1.0F * sn, 0.5F * sn, 1.2F * sn);
                m.body.xRot = 0.3F * sn;
            }
            case WALL -> {
                arm(m, true, -0.9F * sn, 0, 1.1F * sn, 0.4F); arm(m, false, -0.9F * sn, 0, -1.1F * sn, 0.4F);
                leg(m, true, 0.7F * sn, 0, 0.9F * sn); leg(m, false, -0.7F * sn, 0, 0.2F);
            }
            case ROLL -> {                                                                        // 몸을 말고 (회전은 roll() 에서 PoseStack 으로)
                float k = sn > 0.05F ? 1 : sn * 20;
                arm(m, true, -1.0F * k, 0, 0.3F * k, 1.3F * k); arm(m, false, -1.0F * k, 0, -0.3F * k, 1.3F * k);
                leg(m, true, -1.7F * k, 0, 2.1F * k); leg(m, false, -1.6F * k, 0, 2.0F * k);
                m.head.xRot = 0.7F * k; m.body.xRot = 0.5F * k;
            }
            default -> {}
        }
        m.leftSleeve.copyFrom(m.leftArm); m.rightSleeve.copyFrom(m.rightArm);
        m.leftPants.copyFrom(m.leftLeg); m.rightPants.copyFrom(m.rightLeg);
        m.jacket.copyFrom(m.body); m.hat.copyFrom(m.head);
    }
    static void arm(PlayerModel<?> m, boolean right, float x, float y, float z, float elbow) {
        ModelPart a = right ? m.rightArm : m.leftArm;
        a.xRot = x; a.yRot = y; a.zRot = z;
        PlayerJoints.bendPart(a, -elbow); PlayerJoints.bendPart(right ? m.rightSleeve : m.leftSleeve, -elbow);
    }
    static void leg(PlayerModel<?> m, boolean right, float x, float z, float knee) {
        ModelPart l = right ? m.rightLeg : m.leftLeg;
        l.xRot = x; l.yRot = 0; l.zRot = right ? -z : z;
        PlayerJoints.bendPart(l, knee); PlayerJoints.bendPart(right ? m.rightPants : m.leftPants, knee);
    }

    /** 구르기: 몸 전체를 앞으로 한 바퀴 (3인칭 · 다른 플레이어) */
    static final ArrayDeque<Boolean> PUSHED = new ArrayDeque<>();
    @SubscribeEvent
    public static void renderPre(RenderPlayerEvent.Pre e) {
        Player p = e.getEntity();
        float age = p.tickCount + e.getPartialTick();
        int[] a = animOf(p, age);
        if (a == null || a[0] != ROLL) { PUSHED.push(false); return; }
        float u = progress(p, ROLL, age), q = u * u * (3 - 2 * u);
        float yaw = Mth.rotLerp(e.getPartialTick(), p.yBodyRotO, p.yBodyRot) * Mth.DEG_TO_RAD;
        var ps = e.getPoseStack();
        ps.pushPose();
        ps.translate(0, 0.55, 0);
        ps.mulPose(new org.joml.Quaternionf().rotateAxis(q * Mth.TWO_PI, Mth.cos(yaw), 0, Mth.sin(yaw)));
        ps.translate(0, -0.55, 0);
        PUSHED.push(true);
    }
    @SubscribeEvent
    public static void renderPost(RenderPlayerEvent.Post e) {
        if (!PUSHED.isEmpty() && PUSHED.pop()) e.getPoseStack().popPose();
    }
}
