package com.example.encroach.survival;

import com.example.encroach.AiConfig;
import com.example.encroach.BodyConfig;
import com.example.encroach.core.NoiseEvents;
import com.example.encroach.body.Body;
import com.example.encroach.body.BodyPart;
import com.example.encroach.effect.ModEffects;
import com.example.encroach.network.SurvivalPayloads;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 요구 #237 파쿠르 (ParCool! 참고) — 지구력과 연동. 서버 규칙.
 *  움직임(속도 · 위치)은 클라(ParkourClient)가 바로 처리하고, 서버는 '해도 되는가'(지구력 · 지침 · 팔다리 부상)를 다시 보고
 *  지구력을 깎고 · 소리 · 감염체가 듣는 소음 · 다른 플레이어에게 3인칭 동작을 알림. 안 되면 Deny 를 돌려보내 클라가 멈춤(지구력 줄이 붉게 깜빡).
 *  동작: 뛰어넘기 · 매달리기(매달린 동안 계속 닳음) → 기어오르기 / 놓기 · 벽 차기(공중 최대 N번) · 낙법 구르기(낙하 피해 줄임) · 슬라이딩(몸 낮춤).
 */
public final class Parkour {
    private Parkour() {}
    // 클라 → 서버 동작 번호 (서버 → 클라 3인칭 동작도 같은 번호)
    public static final int VAULT = 1, GRAB = 2, CLIMB = 3, DROP = 4, WALL_JUMP = 5, ROLL_ARM = 6, SLIDE = 7, SLIDE_END = 8, ROLL = 9;

    /** 클라 쪽 거울 (서버가 보낸 값 — 멀티는 서버 설정이 기준) */
    public static boolean cOn = true, cVault = true, cClimb = true, cWall = true, cRoll = true, cSlide = true, cLegsOk = true, cArmsOk = true;
    public static float cVaultCost = 5, cGrabCost = 4, cClimbCost = 9, cWallCost = 8, cRollCost = 6, cSlideCost = 8, cHangDrain = 8, cHangMax = 8, cSlideSpeed = 0.55F, cMul = 1;
    public static int cWallMax = 2, cSlideTicks = 14;

    public static void init() {
        NeoForge.EVENT_BUS.addListener(Parkour::onTick);
        NeoForge.EVENT_BUS.addListener(Parkour::onFall);
    }

    // ---------------------------------------------------------------- 판정 (서버 · 클라 공용 값)
    static boolean painless(Player p) { return p.hasEffect(ModEffects.PAINLESS) && BodyConfig.FAST_RUN_PAINKILLER.get(); }
    /** 다리로 하는 동작이 되는가: 다리 마비 없음 + (골절 없음 또는 진통제) */
    public static boolean legsOk(Player p) {
        if (!Body.tracked(p)) return true;
        var b = Body.state(p);
        for (BodyPart bp : BodyPart.ALL) if (bp.leg()) {
            if (b.blacked(bp)) return false;
            if (b.has(b.fracture, bp) && !painless(p)) return false;
        }
        return true;
    }
    /** 팔로 매달리는 동작이 되는가 */
    public static boolean armsOk(Player p) {
        if (!Body.tracked(p)) return true;
        var b = Body.state(p);
        for (BodyPart bp : BodyPart.ALL) if (bp.arm()) {
            if (b.blacked(bp)) return false;
            if (b.has(b.fracture, bp) && !painless(p)) return false;
        }
        return true;
    }
    /** 파쿠르 지구력 배율: 다리 부상(진통제로 하는 중) · 아드레날린 · 에너지/수분 부족 */
    public static float costMul(Player p, SurvivalState s) {
        float m = 1;
        if (SurvivalEvents.legHurt(p)) m *= (float) (double) SurvivalConfig.ST_LEG_MUL.get();
        if (p.hasEffect(ModEffects.ADRENALINE)) m *= (float) (double) SurvivalConfig.ST_ADRENALINE.get();
        double low = SurvivalConfig.ST_LOW.get(), lc = SurvivalConfig.PK_LOW_COST.get();
        if (Survival.energy(p) < low) m *= (float) lc;
        if (SurvivalConfig.HYDRATION.get() && s.hydration / Survival.maxHydration() * 100 < low) m *= (float) lc;
        return m;
    }
    public static CompoundTag syncTag(boolean legs, boolean arms, float mul) {
        CompoundTag t = new CompoundTag();
        t.putBoolean("on", SurvivalConfig.PK.get());
        t.putBoolean("v", SurvivalConfig.PK_VAULT.get()); t.putBoolean("c", SurvivalConfig.PK_CLIMB.get()); t.putBoolean("w", SurvivalConfig.PK_WALL.get());
        t.putBoolean("r", SurvivalConfig.PK_ROLL.get()); t.putBoolean("s", SurvivalConfig.PK_SLIDE.get());
        t.putFloat("vc", f(SurvivalConfig.PK_VAULT_COST.get())); t.putFloat("gc", f(SurvivalConfig.PK_GRAB_COST.get())); t.putFloat("cc", f(SurvivalConfig.PK_CLIMB_COST.get()));
        t.putFloat("wc", f(SurvivalConfig.PK_WALL_COST.get())); t.putFloat("rc", f(SurvivalConfig.PK_ROLL_COST.get())); t.putFloat("sc", f(SurvivalConfig.PK_SLIDE_COST.get()));
        t.putFloat("hd", f(SurvivalConfig.PK_HANG_DRAIN.get())); t.putFloat("hm", f(SurvivalConfig.PK_HANG_MAX.get())); t.putFloat("ss", f(SurvivalConfig.PK_SLIDE_SPEED.get()));
        t.putInt("wm", SurvivalConfig.PK_WALL_MAX.get()); t.putInt("st", SurvivalConfig.PK_SLIDE_TICKS.get());
        t.putBoolean("lg", legs); t.putBoolean("ar", arms); t.putFloat("mul", mul);
        return t;
    }
    private static float f(double d) { return (float) d; }
    /** 클라: 서버 값 받기 */
    public static void receive(CompoundTag t) {
        cOn = t.getBoolean("on"); cVault = t.getBoolean("v"); cClimb = t.getBoolean("c"); cWall = t.getBoolean("w"); cRoll = t.getBoolean("r"); cSlide = t.getBoolean("s");
        cVaultCost = t.getFloat("vc"); cGrabCost = t.getFloat("gc"); cClimbCost = t.getFloat("cc"); cWallCost = t.getFloat("wc"); cRollCost = t.getFloat("rc"); cSlideCost = t.getFloat("sc");
        cHangDrain = t.getFloat("hd"); cHangMax = t.getFloat("hm"); cSlideSpeed = t.getFloat("ss"); cWallMax = t.getInt("wm"); cSlideTicks = t.getInt("st");
        cLegsOk = t.getBoolean("lg"); cArmsOk = t.getBoolean("ar"); cMul = t.getFloat("mul");
    }

    static double cost(int kind) {
        return switch (kind) {
            case VAULT -> SurvivalConfig.PK_VAULT_COST.get();
            case GRAB -> SurvivalConfig.PK_GRAB_COST.get();
            case CLIMB -> SurvivalConfig.PK_CLIMB_COST.get();
            case WALL_JUMP -> SurvivalConfig.PK_WALL_COST.get();
            case ROLL_ARM, ROLL -> SurvivalConfig.PK_ROLL_COST.get();
            case SLIDE -> SurvivalConfig.PK_SLIDE_COST.get();
            default -> 0;
        };
    }
    static boolean enabled(int kind) {
        if (!SurvivalConfig.PK.get()) return false;
        return switch (kind) {
            case VAULT -> SurvivalConfig.PK_VAULT.get();
            case GRAB, CLIMB -> SurvivalConfig.PK_CLIMB.get();
            case WALL_JUMP -> SurvivalConfig.PK_WALL.get();
            case ROLL_ARM, ROLL -> SurvivalConfig.PK_ROLL.get();
            case SLIDE -> SurvivalConfig.PK_SLIDE.get();
            default -> true;
        };
    }
    /** 이 동작을 지금 해도 되는가 (지구력 · 지침 · 팔다리) */
    static boolean allowed(ServerPlayer p, SurvivalState s, int kind) {
        if (!enabled(kind) || p.isSpectator() || p.isPassenger() || p.getAbilities().flying || p.isFallFlying()) return false;
        boolean legs = kind == VAULT || kind == CLIMB || kind == WALL_JUMP || kind == SLIDE;
        boolean arms = kind == GRAB || kind == CLIMB;
        if (legs && !legsOk(p)) return false;
        if (arms && !armsOk(p)) return false;
        if (SurvivalEvents.exempt(p) || !SurvivalConfig.STAMINA.get()) return true;
        if (s.exhausted) return false;
        return s.stamina >= cost(kind) * costMul(p, s);
    }

    // ---------------------------------------------------------------- 클라 → 서버
    public static void action(ServerPlayer p, int kind) {
        SurvivalState s = Survival.state(p);
        if (kind == DROP) { stopHang(p, s, false); return; }
        if (kind == SLIDE_END) { endSlide(p, s); return; }
        if (!allowed(p, s, kind)) {
            if (kind == GRAB || s.hanging) stopHang(p, s, true);
            if (kind == SLIDE) endSlide(p, s);
            PacketDistributor.sendToPlayer(p, new SurvivalPayloads.ParkourDeny(kind));
            Survival.sync(p, s, true);
            return;
        }
        ServerLevel sl = p.serverLevel();
        float c = (float) (cost(kind) * costMul(p, s));
        switch (kind) {
            case VAULT -> { spend(p, s, c); sound(p, SoundEvents.ARMOR_EQUIP_LEATHER.value(), 0.7F, 1.3F); noise(p, AiConfig.N_PARKOUR.get()); p.resetFallDistance(); }
            case GRAB -> { spend(p, s, c); s.hanging = true; s.hangTicks = 0; p.resetFallDistance(); sound(p, SoundEvents.ARMOR_EQUIP_GENERIC.value(), 0.6F, 1.4F); }
            case CLIMB -> { spend(p, s, c); s.hanging = false; p.resetFallDistance(); sound(p, SoundEvents.ARMOR_EQUIP_LEATHER.value(), 0.8F, 0.9F); noise(p, AiConfig.N_PARKOUR.get()); }
            case WALL_JUMP -> {
                int max = SurvivalConfig.PK_WALL_MAX.get();
                if (s.wallJumps >= max) { PacketDistributor.sendToPlayer(p, new SurvivalPayloads.ParkourDeny(kind)); return; }
                s.wallJumps++; spend(p, s, c); p.resetFallDistance();
                sound(p, stepSound(p), 0.9F, 0.8F); noise(p, AiConfig.N_PARKOUR.get());
            }
            case ROLL_ARM -> { s.rollArmedUntil = sl.getGameTime() + 14; return; }                 // 지구력은 실제로 구를 때(착지) 깎음
            case SLIDE -> {
                spend(p, s, c); s.sliding = true; s.slideTicks = 0;
                p.setForcedPose(Pose.SWIMMING);                                                    // 몸 높이 0.6 — 1칸 틈 통과 (끝나면 막혀 있어도 바닐라가 기어가기로 바꿈)
                sound(p, stepSound(p), 1.0F, 0.6F); noise(p, AiConfig.N_SLIDE.get());
            }
            default -> { return; }
        }
        broadcast(p, kind);
        Survival.sync(p, s, true);
    }
    static void spend(ServerPlayer p, SurvivalState s, float c) {
        if (SurvivalEvents.exempt(p) || !SurvivalConfig.STAMINA.get()) return;
        Survival.spend(p, s, c);
    }
    static void stopHang(ServerPlayer p, SurvivalState s, boolean tell) {
        if (!s.hanging && !tell) { broadcast(p, DROP); return; }
        s.hanging = false; s.hangTicks = 0;
        broadcast(p, DROP);
        if (tell) PacketDistributor.sendToPlayer(p, new SurvivalPayloads.ParkourDeny(GRAB));    // 클라에게 '놓쳤음'
    }
    static void endSlide(ServerPlayer p, SurvivalState s) {
        if (s.sliding || p.getForcedPose() == Pose.SWIMMING) p.setForcedPose(null);
        s.sliding = false;
        broadcast(p, SLIDE_END);
    }
    static void broadcast(ServerPlayer p, int kind) {
        PacketDistributor.sendToPlayersTrackingEntity(p, new SurvivalPayloads.ParkourAnim(p.getId(), kind));
    }
    static void sound(ServerPlayer p, SoundEvent ev, float vol, float pitch) {
        p.serverLevel().playSound(null, p.getX(), p.getY(), p.getZ(), ev, SoundSource.PLAYERS, vol, pitch + p.getRandom().nextFloat() * 0.15F);
    }
    static SoundEvent stepSound(ServerPlayer p) {
        BlockPos b = p.getOnPos();
        var st = p.level().getBlockState(b);
        return st.isAir() ? SoundEvents.PLAYER_SMALL_FALL : st.getSoundType().getStepSound();
    }
    static void noise(ServerPlayer p, double r) {
        if (r <= 0 || p.isCreative() || !AiConfig.ENABLED.get()) return;
        NoiseEvents.emit(p.serverLevel(), p.position(), r, NoiseEvents.Kind.STEP, p);
    }

    // ---------------------------------------------------------------- 매 틱: 매달림 지구력 · 시간 · 슬라이딩 끝 · 벽 차기 횟수
    static void onTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        SurvivalState s = Survival.state(p);
        if (p.onGround() || p.isInWater() || p.onClimbable()) s.wallJumps = 0;
        if (s.hanging) {
            s.hangTicks++;
            p.resetFallDistance();
            if (!SurvivalEvents.exempt(p) && SurvivalConfig.STAMINA.get()) Survival.spend(p, s, (float) (SurvivalConfig.PK_HANG_DRAIN.get() / 20 * costMul(p, s)));
            boolean out = !p.isAlive() || p.onGround() || p.isInWater() || p.isPassenger() || !armsOk(p)
                    || s.hangTicks > SurvivalConfig.PK_HANG_MAX.get() * 20 + 10
                    || (SurvivalConfig.STAMINA.get() && !SurvivalEvents.exempt(p) && s.stamina <= 0);
            if (out) stopHang(p, s, !p.onGround());
        }
        if (s.sliding && ++s.slideTicks > SurvivalConfig.PK_SLIDE_TICKS.get() + 20) endSlide(p, s);          // 클라가 끝을 못 알렸을 때 안전장치
        if (!s.sliding && !s.hanging && p.getForcedPose() == Pose.SWIMMING && !p.isInWater() && s.slideTicks > 0) { p.setForcedPose(null); s.slideTicks = 0; }
    }

    // ---------------------------------------------------------------- 낙법 구르기: 착지 직전에 준비했으면 낙하 피해 줄임
    static void onFall(LivingFallEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        SurvivalState s = Survival.state(p);
        if (s.hanging) { e.setCanceled(true); return; }
        if (s.rollArmedUntil < p.serverLevel().getGameTime()) return;
        s.rollArmedUntil = 0;
        if (e.getDistance() < 2.5F || !allowed(p, s, ROLL)) return;
        float reduce = (float) (double) SurvivalConfig.PK_ROLL_REDUCE.get();
        if (SurvivalEvents.legHurt(p)) reduce *= 0.5F;
        e.setDistance(Math.max(0, e.getDistance() - reduce));
        e.setDamageMultiplier(e.getDamageMultiplier() * (float) (double) SurvivalConfig.PK_ROLL_MUL.get());
        spend(p, s, (float) (cost(ROLL) * costMul(p, s)));
        sound(p, stepSound(p), 0.9F, 0.7F);
        broadcast(p, ROLL);
        PacketDistributor.sendToPlayer(p, new SurvivalPayloads.ParkourAnim(p.getId(), ROLL));   // 본인 클라: 서버가 인정한 구르기
        Survival.sync(p, s, true);
    }
}
