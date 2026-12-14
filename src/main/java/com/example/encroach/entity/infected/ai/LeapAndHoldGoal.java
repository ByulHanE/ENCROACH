package com.example.encroach.entity.infected.ai;

import com.example.encroach.effect.MyceliumEffect;
import com.example.encroach.entity.infected.Gore;
import com.example.encroach.entity.infected.HeadlessEntity;
import com.example.encroach.network.StrugglePayloads;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 머리 없는 감염체의 덮치기.
 *  1) 웅크림 0.4초 → 2) 튀어 올라 포물선으로 날아듦
 *  3) 닿으면 끌어안고 붙잡음
 *     - 플레이어: 힘겨루기 미니게임. 스페이스 연타(또는 붙잡은 놈을 때리기)로 게이지를 밀어내면 뿌리침.
 *       게이지가 바닥나거나 시간(8초)이 다 되면 물어뜯겨 균사 침투가 2단계 쌓임.
 *       붙잡힌 동안 2초마다 약하게(0.5칸) 물어뜯김.
 *     - 주민·동물: 3초 붙잡음, 3대 맞으면 놓침.
 *  4) 빗나가거나 붙잡기가 끝나면 앞으로 고꾸라짐(1초) → 5) 팔로 바닥을 짚고 천천히 일어남(2초) — 이동 · 공격 없음
 */
public class LeapAndHoldGoal extends Goal {
    private static final int CROUCH_TIME = 8, AIR_TIME = 20, HOLD_TIME_MOB = 60, STRUGGLE_TIME = 160;
    private static final int FALLEN_TIME = 20, GETUP_TIME = 40, STAGGER_TIME = 40, COOLDOWN = 100;
    private static final float BITE_DAMAGE = 1.0F, LOSE_DAMAGE = 3.0F;
    private static final float START = 0.4F, MASH = 0.055F, HIT = 0.06F, PRESSURE = 0.009F;
    /** 지금 힘겨루기 중인 플레이어 → 붙잡은 감염체의 목표 (연타 패킷 전달용) */
    private static final Map<UUID, LeapAndHoldGoal> ACTIVE = new HashMap<>();

    private final HeadlessEntity mob;
    private LivingEntity victim;
    private int phase, ticks, cooldown, lastMash = -100, hitsTaken;
    private float meter;

    public LeapAndHoldGoal(HeadlessEntity mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (cooldown > 0) { cooldown--; return false; }
        LivingEntity t = mob.getTarget();
        if (t == null || !t.isAlive() || !mob.onGround()) return false;
        if (t instanceof Player p && (p.isCreative() || p.isSpectator() || ACTIVE.containsKey(p.getUUID()))) return false;
        double d = mob.distanceToSqr(t);
        if (com.example.encroach.AiConfig.ENABLED.get()) {                                    // 2단계 AI 상세: 2.5~5칸 · 높이 차 ±1.5
            double lo = com.example.encroach.AiConfig.HL_LEAP_MIN.get(), hi = com.example.encroach.AiConfig.HL_LEAP_MAX.get();
            return d <= hi * hi && d >= lo * lo && Math.abs(t.getY() - mob.getY()) <= com.example.encroach.AiConfig.HL_LEAP_DY.get();
        }
        return d < 5.0 * 5.0 && d > 1.2 * 1.2;
    }

    @Override
    public boolean canContinueToUse() {
        if (phase == 0 || !mob.isAlive()) return false;
        if (phase >= 4) return true;                              // 넘어짐·일어남·휘청은 끝까지
        boolean ok = victim != null && victim.isAlive() && mob.distanceToSqr(victim) < 8 * 8
                && !(victim instanceof Player p && (p.isCreative() || p.isSpectator()));
        if (!ok && phase == 3) { endStruggle(); fallAfterHold(); return true; }   // 붙잡은 대상이 죽음·사라짐 → 그래도 고꾸라짐
        return ok;
    }

    @Override
    public void start() {
        victim = mob.getTarget();
        hitsTaken = 0;
        setPhase(1);
        mob.getNavigation().stop();
        mob.level().playSound(null, mob.blockPosition(), SoundEvents.WARDEN_SNIFF, SoundSource.HOSTILE, 0.8F, 1.4F);
    }

    /** 2단계 보완: 붙잡기가 끝나면(뿌리침 · 물어뜯기 성공 · 시간 끝 · 놓침) 고꾸라짐 1초 → 일어남 2초. 이 3초 동안 이동 · 공격 없음 (STUNNED) */
    private void fallAfterHold() {
        boolean ai = com.example.encroach.AiConfig.ENABLED.get();
        int fall = ai ? com.example.encroach.AiConfig.HL_FALL_TICKS.get() : FALLEN_TIME;
        int up = ai ? com.example.encroach.AiConfig.HL_GETUP_TICKS.get() : GETUP_TIME;
        fallLen = fall; upLen = up;
        mob.setDeltaMovement(mob.getDeltaMovement().multiply(0.2, 1.0, 0.2));
        setPhase(4);
        if (ai) {
            com.example.encroach.ai.AiMind d = com.example.encroach.ai.EncroachAi.mind(mob);
            d.stunUntil = Math.max(d.stunUntil, mob.level().getGameTime() + fall + up);
            d.pendingReason = "붙잡기 끝 — 고꾸라짐";
        }
        mob.level().playSound(null, mob.blockPosition(), SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, SoundSource.HOSTILE, 0.5F, 0.6F);
        if (mob.level() instanceof ServerLevel level)
            level.sendParticles(ParticleTypes.POOF, mob.getX(), mob.getY() + 0.1, mob.getZ(), 10, 0.5, 0.05, 0.5, 0.02);
    }
    private int fallLen = FALLEN_TIME, upLen = GETUP_TIME;

    /** 1 웅크림 2 공중 3 붙잡음 4 넘어짐 5 일어남 6 휘청(뿌리쳐진 뒤) — 모델에는 1~5만 보냄 */
    private void setPhase(int p) {
        phase = p; ticks = 0;
        mob.setPounce(p <= 5 ? p : 0);
    }

    @Override
    public boolean requiresUpdateEveryTick() { return true; }

    @Override
    public void tick() {
        ticks++;
        switch (phase) {
            case 1 -> crouch();
            case 2 -> flying();
            case 3 -> { holding(); if (victim != null && victim.isAlive()) com.example.encroach.ai.AiGroup.meleeToken(mob, victim); }   // 붙잡는 동안 토큰 1개 차지
            case 4 -> { mob.getNavigation().stop(); if (ticks >= fallLen) setPhase(5); }
            case 5 -> { mob.getNavigation().stop(); if (ticks >= upLen) setPhase(0); }
            case 6 -> { mob.getNavigation().stop(); if (ticks >= STAGGER_TIME) setPhase(0); }
            default -> {}
        }
    }

    private void crouch() {
        mob.getNavigation().stop();
        mob.getLookControl().setLookAt(victim, 90, 90);
        mob.setYRot(mob.yHeadRot); mob.yBodyRot = mob.yHeadRot;
        if (ticks < CROUCH_TIME) return;
        Vec3 to = victim.position().subtract(mob.position());
        double dist = Math.sqrt(to.x * to.x + to.z * to.z);
        Vec3 dir = new Vec3(to.x, 0, to.z).normalize();
        double power = Math.min(1.15, 0.45 + dist * 0.16);
        mob.setDeltaMovement(dir.x * power, 0.42 + dist * 0.03, dir.z * power);
        mob.hasImpulse = true;
        setPhase(2);
        mob.level().playSound(null, mob.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 0.7F, 1.7F);
        if (mob.level() instanceof ServerLevel level)
            level.sendParticles(ParticleTypes.POOF, mob.getX(), mob.getY(), mob.getZ(), 8, 0.3, 0.05, 0.3, 0.02);
    }

    private void flying() {
        mob.getLookControl().setLookAt(victim, 90, 90);
        if (mob.distanceToSqr(victim) < 1.8 * 1.8) {               // 덮침 성공 → 붙잡기
            setPhase(3);
            meter = START;
            mob.level().playSound(null, victim.blockPosition(), SoundEvents.SLIME_ATTACK, SoundSource.HOSTILE, 1.0F, 0.5F);
            if (victim instanceof ServerPlayer p) {
                ACTIVE.put(p.getUUID(), this);
                p.displayClientMessage(Component.translatable("message.encroach.held").withStyle(ChatFormatting.RED), true);
                sendState(true);
            }
        } else if ((mob.onGround() && ticks > 4) || ticks > AIR_TIME) { // 빗나감 → 앞으로 고꾸라짐
            mob.setDeltaMovement(mob.getDeltaMovement().multiply(0.2, 1.0, 0.2));
            fallLen = FALLEN_TIME; upLen = GETUP_TIME;
            setPhase(4);
            mob.level().playSound(null, mob.blockPosition(), SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, SoundSource.HOSTILE, 0.5F, 0.6F);
            if (mob.level() instanceof ServerLevel level)
                level.sendParticles(ParticleTypes.POOF, mob.getX(), mob.getY() + 0.1, mob.getZ(), 10, 0.5, 0.05, 0.5, 0.02);
        }
    }

    private void holding() {
        mob.getNavigation().stop();
        mob.getLookControl().setLookAt(victim, 60, 60);
        Vec3 front = mob.position().add(Vec3.directionFromRotation(0, mob.yBodyRot).scale(0.7));
        Vec3 pull = front.subtract(victim.position()).scale(0.3);
        victim.setDeltaMovement(pull.x, Math.min(victim.getDeltaMovement().y, 0.0), pull.z);
        victim.hurtMarked = true;
        victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 5, false, false, false));
        if (ticks % 40 == 20) {                                    // 2초마다 약하게 물어뜯음
            victim.hurt(mob.damageSources().mobAttack(mob), BITE_DAMAGE);
            if (mob.level() instanceof ServerLevel level) Gore.bleed(level, victim, 0.5F);
        }
        if (victim instanceof ServerPlayer) {
            meter -= PRESSURE * (1.0F + ticks / (float) STRUGGLE_TIME * 0.6F);   // 시간이 갈수록 조금씩 세게 밀어붙임
            meter = Mth.clamp(meter, 0.0F, 1.0F);
            if (ticks % 2 == 0) sendState(true);
            if (meter >= 1.0F) { breakFree(); return; }
            if (meter <= 0.0F || ticks >= STRUGGLE_TIME) { overpowered(); }
        } else if (ticks >= HOLD_TIME_MOB) {
            fallAfterHold();
        }
    }

    /** 힘겨루기 승리: 뿌리침 → 감염체는 밀려나 휘청 */
    private void breakFree() {
        Vec3 away = mob.position().subtract(victim.position()).normalize();
        mob.knockback(1.0, -away.x, -away.z);
        if (mob.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.CRIT, mob.getX(), mob.getY(0.6), mob.getZ(), 20, 0.3, 0.4, 0.3, 0.4);
            level.playSound(null, mob.blockPosition(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.PLAYERS, 1.2F, 0.7F);
        }
        if (victim instanceof ServerPlayer p)
            p.displayClientMessage(Component.translatable("message.encroach.broke_free").withStyle(ChatFormatting.GOLD), true);
        endStruggle();
        fallAfterHold();                                              // 뿌리쳐짐 → 밀려나며 고꾸라짐 (반격 틈)
    }

    /** 힘겨루기 패배: 깊게 물어뜯겨 균사 침투 2단계 */
    private void overpowered() {
        victim.hurt(mob.damageSources().mobAttack(mob), LOSE_DAMAGE);
        MyceliumEffect.stack(victim);
        MyceliumEffect.stack(victim);
        if (mob.level() instanceof ServerLevel level) {
            Gore.bleed(level, victim, 3.0F);
            level.playSound(null, victim.blockPosition(), SoundEvents.ZOMBIE_VILLAGER_CONVERTED, SoundSource.HOSTILE, 0.8F, 0.6F);
        }
        if (victim instanceof ServerPlayer p)
            p.displayClientMessage(Component.translatable("message.encroach.overpowered").withStyle(ChatFormatting.DARK_RED), true);
        endStruggle();
        fallAfterHold();
    }

    private void endStruggle() {
        sendState(false);
        if (victim != null) ACTIVE.remove(victim.getUUID(), this);
    }

    @Override
    public void stop() {
        if (phase == 3) endStruggle();
        cooldown = com.example.encroach.AiConfig.ENABLED.get() ? com.example.encroach.AiConfig.HL_LEAP_CD.get() : COOLDOWN;   // 재사용 6초
        phase = 0;
        mob.setPounce(0);
        if (victim != null) ACTIVE.remove(victim.getUUID(), this);
        victim = null;
    }

    private void sendState(boolean active) {
        if (victim instanceof ServerPlayer p && !p.hasDisconnected())
            PacketDistributor.sendToPlayer(p, new StrugglePayloads.State(active, meter, 1.0F - ticks / (float) STRUGGLE_TIME));
    }

    /** 플레이어가 스페이스를 눌렀을 때 (초당 최대 10회 인정) */
    public static void onMash(ServerPlayer player) {
        LeapAndHoldGoal g = ACTIVE.get(player.getUUID());
        if (g == null || g.victim != player || g.phase != 3) return;
        if (g.ticks - g.lastMash < 2) return;
        g.lastMash = g.ticks;
        g.meter = Math.min(1.0F, g.meter + MASH);
    }

    /** 붙잡은 놈이 맞았을 때: 플레이어는 게이지가 밀리고, 주민·동물은 3대 맞으면 놓침 */
    public void onHolderDamaged(float amount) {
        if (phase != 3) return;
        if (victim instanceof ServerPlayer) {
            meter = Math.min(1.0F, meter + amount * HIT);
        } else if (++hitsTaken >= 3) {
            fallAfterHold();
        }
    }
}
