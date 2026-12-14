package com.example.encroach.survival;

import com.example.encroach.body.Body;
import com.example.encroach.body.BodyPart;
import com.example.encroach.effect.ModEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 요구 #220 지구력 · 수분 · 에너지 — 서버 규칙.
 *  매 틱: 달리기 · 헤엄 = 지구력 닳음(다리 부상 배율 · 아드레날린 배율) → 쉬면 1초 뒤부터 참(가만히 > 걷기, 에너지 · 수분 부족이면 느림).
 *         지구력 0 = 지침: 다시 exhaustedResume 만큼 찰 때까지 달리기 끔. 수분은 시간 · 달리기 · 더위로 닳고 0 이면 탈수 피해.
 *         에너지(바닐라 허기)는 가만히 있어도 조금씩 닳음(포만감부터).
 *  점프 · 근접 공격 = 지구력 한 번에 닳음 (모자라면 점프 낮아짐 — 클라에서도 같은 값으로 처리).
 *  먹기/마시기 끝 = 표의 양만큼 수분 · 지구력. 빈손으로 물 블록 우클릭 = 떠 마시기(배탈 확률).
 */
public final class SurvivalEvents {
    private SurvivalEvents() {}

    public static void init() {
        NeoForge.EVENT_BUS.addListener(SurvivalEvents::onTick);
        NeoForge.EVENT_BUS.addListener(SurvivalEvents::onJump);
        NeoForge.EVENT_BUS.addListener(SurvivalEvents::onAttack);
        NeoForge.EVENT_BUS.addListener(SurvivalEvents::onUseFinish);
        NeoForge.EVENT_BUS.addListener(SurvivalEvents::onLogin);
        NeoForge.EVENT_BUS.addListener(SurvivalEvents::onRespawn);
        NeoForge.EVENT_BUS.addListener(SurvivalEvents::onDimension);
    }

    static boolean exempt(Player p) { return p.getAbilities().instabuild || p.isSpectator(); }

    static void onTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !p.isAlive()) return;
        SurvivalState s = Survival.state(p);
        if (s.drinkCooldown > 0) s.drinkCooldown--;
        // ---- 지구력 (요구 #234: 일반 달리기는 바닐라 그대로, 달리기 키 두 번 = 빠른 달리기일 때만 닳음)
        if (!SurvivalConfig.STAMINA.get() || exempt(p)) { s.stamina = Survival.maxStamina(); s.exhausted = false; s.boosting = false; }
        else {
            if (p.isSprinting()) s.wantTimer = 0;
            else if (s.boostWant && ++s.wantTimer > 10) s.boostWant = false;                    // 달리기를 멈추면 빠른 달리기 요청도 끝
            s.boosting = s.boostWant && p.isSprinting() && !s.exhausted && s.stamina > 0 && canFastRun(p);
            float drain = 0;
            if (p.isSwimming()) drain = (float) (SurvivalConfig.ST_SWIM.get() / 20);
            else if (s.boosting) drain = (float) (SurvivalConfig.ST_FAST_DRAIN.get() / 20);
            else if (p.isSprinting()) drain = (float) (SurvivalConfig.ST_SPRINT.get() / 20);
            if (drain > 0) {
                if (legHurt(p)) drain *= (float) (double) SurvivalConfig.ST_LEG_MUL.get();
                if (p.hasEffect(ModEffects.ADRENALINE)) drain *= (float) (double) SurvivalConfig.ST_ADRENALINE.get();
                Survival.spend(p, s, drain);
                if (s.stamina <= 0) s.boosting = false;
            } else if (s.regenWait > 0) s.regenWait--;
            else {
                boolean moving = p.getDeltaMovement().horizontalDistanceSqr() > 0.0004;
                double base = p.isSprinting() ? SurvivalConfig.ST_REGEN_RUN.get() : moving ? SurvivalConfig.ST_REGEN_WALK.get() : SurvivalConfig.ST_REGEN_STAND.get();
                float r = (float) (base / 20);
                double low = SurvivalConfig.ST_LOW.get(), lm = SurvivalConfig.ST_LOW_MUL.get();
                if (Survival.energy(p) < low) r *= (float) lm;
                if (SurvivalConfig.HYDRATION.get() && s.hydration / Survival.maxHydration() * 100 < low) r *= (float) lm;
                if (r > 0) Survival.addStamina(s, r);
            }
        }
        fastRunSpeed(p, s.boosting);
        // ---- 수분
        if (SurvivalConfig.HYDRATION.get() && !exempt(p)) {
            double d = SurvivalConfig.HY_DRAIN.get() / 1200.0;
            if (s.boosting) d *= SurvivalConfig.HY_SPRINT.get();                                      // 빠른 달리기만 (일반 달리기는 바닐라처럼)
            if (hot(p)) d *= SurvivalConfig.HY_HOT.get();
            Survival.addHydration(s, (float) -d);
            if (s.hydration <= 0 && SurvivalConfig.HY_DMG.get() > 0) {
                if (++s.dehydrationTimer >= SurvivalConfig.HY_DMG_EVERY.get()) {
                    s.dehydrationTimer = 0;
                    p.hurt(Survival.dehydration(p.serverLevel()), (float) (double) SurvivalConfig.HY_DMG.get());
                }
            } else s.dehydrationTimer = 0;
        }
        // ---- 에너지 (바닐라 허기): 가만히 있어도 조금씩 — 에너지 5 = 허기 1칸 = 소모 4
        double en = SurvivalConfig.EN_PASSIVE.get();
        if (en > 0 && !exempt(p)) p.causeFoodExhaustion((float) (en / 5.0 * 4.0 / 1200.0));
        Survival.sync(p, s, false);
    }

    /** 빠른 달리기가 되는 상태인가: 웅크림 · 아이템 사용 · 물속 · TaCZ 조준 · 다리 마비 · (진통제 없는) 다리 골절이면 안 됨 */
    static boolean canFastRun(Player p) {
        if (p.isCrouching() || p.isUsingItem() || p.isInWater() || p.isPassenger() || p.isFallFlying()) return false;
        if (com.example.encroach.EncroachMod.TACZ) { try { if (com.example.encroach.compat.TaczPmc.aiming(p)) return false; } catch (Throwable ignored) {} }
        if (Body.tracked(p)) {
            var b = Body.state(p);
            boolean painless = p.hasEffect(ModEffects.PAINLESS);
            for (BodyPart bp : BodyPart.ALL) if (bp.leg()) {
                if (b.blacked(bp)) return false;
                if (b.has(b.fracture, bp) && !(painless && com.example.encroach.BodyConfig.FAST_RUN_PAINKILLER.get())) return false;
            }
        }
        return true;
    }
    /** 빠른 달리기 속도 (이동 속도 × (1 + 보너스)) — 서버에서 붙이면 클라로 자동 전달 */
    static void fastRunSpeed(Player p, boolean on) {
        var at = p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        if (at == null) return;
        double amt = SurvivalConfig.ST_FAST_SPEED.get();
        var cur = at.getModifier(Survival.FAST_RUN);
        if (!on || amt <= 0) { if (cur != null) at.removeModifier(Survival.FAST_RUN); return; }
        if (cur != null && cur.amount() == amt) return;
        if (cur != null) at.removeModifier(Survival.FAST_RUN);
        at.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(Survival.FAST_RUN, amt,
                net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
    /** 클라 → 서버: 달리기 키를 빠르게 두 번 눌렀음(켜기) / 달리기를 멈춤(끄기) */
    public static void boost(ServerPlayer p, boolean on) {
        SurvivalState s = Survival.state(p);
        s.boostWant = on; s.wantTimer = 0;
        if (!on) s.boosting = false;
    }

    static boolean legHurt(Player p) {
        if (!Body.tracked(p)) return false;
        var b = Body.state(p);
        for (BodyPart bp : BodyPart.ALL) if (bp.leg() && (b.blacked(bp) || b.has(b.fracture, bp))) return true;
        return false;
    }
    static boolean hot(Player p) {
        if (p.level().dimensionType().ultraWarm()) return true;
        return p.level().getBiome(p.blockPosition()).value().getBaseTemperature() >= 1.0F && p.level().isDay();
    }

    /** 점프: 서버는 지구력을 깎고, 양쪽 모두 모자라면 점프를 낮춤 (클라는 받은 값으로) */
    static void onJump(LivingEvent.LivingJumpEvent e) {
        if (!(e.getEntity() instanceof Player p) || exempt(p)) return;
        boolean low; double mul;
        if (p.level().isClientSide) {                                                       // 클라: 서버가 보낸 설정 값으로 (멀티에서 서버 기준)
            if (!Survival.clientHas || !Survival.clientStaminaOn) return;
            low = Survival.clientExhausted || Survival.clientStamina < Survival.clientJumpCost;
            mul = Survival.clientJumpMul;
        } else {
            if (!SurvivalConfig.STAMINA.get()) return;
            float cost = (float) (double) SurvivalConfig.ST_JUMP.get();
            SurvivalState s = Survival.state(p);
            low = s.exhausted || s.stamina < cost;
            mul = SurvivalConfig.ST_JUMP_MUL.get();
            Survival.spend(p, s, cost);
        }
        if (low) {
            Vec3 v = p.getDeltaMovement();
            p.setDeltaMovement(v.x, v.y * mul, v.z);
        }
    }

    static void onAttack(AttackEntityEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && SurvivalConfig.STAMINA.get())
            Survival.spend(p, Survival.state(p), (float) (double) SurvivalConfig.ST_ATTACK.get());
    }

    static void onUseFinish(LivingEntityUseItemEvent.Finish e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        SurvivalState s = Survival.state(p);
        if (SurvivalConfig.HYDRATION.get()) {
            float v = Survival.drinkValue(e.getItem());
            if (v != 0) Survival.addHydration(s, v);
        }
        if (SurvivalConfig.STAMINA.get()) {
            float v = Survival.staminaValue(e.getItem());
            if (v != 0) Survival.addStamina(s, v);
        }
        Survival.sync(p, s, true);
    }

    /** 클라가 '빈손으로 물 우클릭'을 알림 → 서버에서 다시 확인 (빈손 · 4.5칸 안 물 원천 · 대기 시간) */
    public static void drinkFromSource(ServerPlayer p) {
        if (!SurvivalConfig.HYDRATION.get() || !SurvivalConfig.HY_SOURCE.get() || !p.getMainHandItem().isEmpty()) return;
        SurvivalState s = Survival.state(p);
        if (s.drinkCooldown > 0 || s.hydration >= Survival.maxHydration()) return;
        Vec3 eye = p.getEyePosition(), end = eye.add(p.getViewVector(1).scale(4.5));
        BlockHitResult hit = p.level().clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.SOURCE_ONLY, p));
        if (hit.getType() != HitResult.Type.BLOCK || !p.level().getFluidState(hit.getBlockPos()).is(FluidTags.WATER)) return;
        s.drinkCooldown = SurvivalConfig.HY_SOURCE_COOLDOWN.get();
        com.example.encroach.water.FiniteWater.take(p.level(), hit.getBlockPos(), 1);   // 유한한 물: 한 모금 = 1칸 (12/10 · 70)
        Survival.addHydration(s, (float) (double) SurvivalConfig.HY_SOURCE_AMOUNT.get());
        ServerLevel sl = p.serverLevel();
        sl.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.6F, 0.9F + sl.random.nextFloat() * 0.2F);
        p.swing(InteractionHand.MAIN_HAND, true);
        if (sl.random.nextDouble() < SurvivalConfig.HY_SOURCE_SICK.get() && SurvivalConfig.HY_SOURCE_SICK_SEC.get() > 0)
            p.addEffect(new MobEffectInstance(MobEffects.HUNGER, SurvivalConfig.HY_SOURCE_SICK_SEC.get() * 20, 0));
        Survival.sync(p, s, true);
    }

    static void onLogin(PlayerEvent.PlayerLoggedInEvent e) { if (e.getEntity() instanceof ServerPlayer p) Survival.sync(p, Survival.state(p), true); }
    static void onRespawn(PlayerEvent.PlayerRespawnEvent e) { if (e.getEntity() instanceof ServerPlayer p) Survival.sync(p, Survival.state(p), true); }
    static void onDimension(PlayerEvent.PlayerChangedDimensionEvent e) { if (e.getEntity() instanceof ServerPlayer p) Survival.sync(p, Survival.state(p), true); }
}
