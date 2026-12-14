package com.example.encroach.entity.npc;

import com.example.encroach.entity.ModEntities;
import com.example.encroach.wheel.WheelDialogue;
import com.example.encroach.wheel.WheelMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 갱단 3 '녹슨 바퀴' 검문소 사람들 (12/12 AI 단계). 이벤트 · 대화는 wheel 패키지, 여기는 몸 쓰는 쪽 (Gang.Brain 이 부름).
 *  우두머리: 길목에 서서, 안 낸 사람이 10칸 안에 오면 손바닥을 내밀어 막음(BLOCK) · 대화 중 흥정(HAGGLE) · 내면 손짓(WAVE) · 안 내면 신호(SIGNAL).
 *  총잡이: 차 뒤에 서서 오가는 사람을 지켜봄. 정비공: 견인차 · 차 옆에서 렌치질(FIX). 맞으면 차 뒤로 숨음(COVER).
 *  저격수: 40~60칸 높은 곳. 지켜볼 땐 가끔 렌즈가 번쩍, 쏠 땐 2초 겨누는 동안 계속 번쩍인 뒤 한 발(SNIPE) — 볼트를 당기는 동안 다시 겨눔.
 *  안 낸 사람을 그냥 두는 것: 적대는 '건너는 것을 봤을 때'만 (WheelMod 가 판정).
 */
public final class Wheel {
    private Wheel() {}

    /** 자리: 검문소 번호 · 맡은 일 · 설 곳 · 볼 방향 */
    public record Post(long cp, int kind, BlockPos pos, float yaw) {}
    public static final int LEADER = 0, GUNNER = 1, TOOL = 2, SNIPER = 3;
    /** 사람 UUID → 자리 (WheelMod 가 저장 자료에서 채움) */
    public static final Map<UUID, Post> POSTS = new HashMap<>();
    /** 신호를 보내는 중: 신호수 UUID → 대상 플레이어 */
    static final Map<UUID, UUID> SIGNAL_FOR = new HashMap<>();
    static final Map<UUID, Long> NEXT = new HashMap<>();

    public static Post post(PmcEntity m) { return POSTS.get(m.getUUID()); }
    static double range() { return WheelMod.sniperRange(); }
    /** 다른 패키지(대화 · 이벤트)에서 동작을 시킬 때 */
    public static void act(PmcEntity m, PmcAction a) { m.setAction(a); }

    // ================================================================ 스폰
    public static PmcEntity spawn(ServerLevel l, int kind, BlockPos at, float yaw) {
        var type = switch (kind) {
            case LEADER -> ModEntities.WHEEL_LEADER.get(); case TOOL -> ModEntities.WHEEL_TOOL.get();
            case SNIPER -> ModEntities.WHEEL_SNIPER.get(); default -> ModEntities.WHEEL_GUNNER.get();
        };
        PmcEntity e = type.create(l);
        if (e == null) return null;
        e.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, yaw, 0);
        e.setYHeadRot(yaw); e.yBodyRot = yaw;
        e.finalizeSpawn(l, l.getCurrentDifficultyAt(at), MobSpawnType.EVENT, null);
        e.home = at;
        e.setPersistenceRequired();                                              // 검문이 끝날 때 WheelMod 가 치움
        return e;
    }
    public static void form(ServerLevel l, List<PmcEntity> crew, BlockPos home) {
        List<PmcEntity> squad = new ArrayList<>();
        for (PmcEntity e : crew) if (e.role != PmcEntity.Role.WHEEL_SNIPER) squad.add(e);
        PmcSquad.form(squad, home);
        for (PmcEntity e : crew)
            if (!l.addFreshEntity(e)) com.mojang.logging.LogUtils.getLogger().warn("[encroach] Rusty Wheel: crew {} could not be added at {}", e.role, e.blockPosition().toShortString());   // 진단 (12/12)
    }

    // ================================================================ 적대
    public static boolean hostile(PmcEntity m, Player p, long now) {
        PmcSquad sq = m.squad();
        if (sq != null && sq.hostileNow(p)) return true;
        Post po = post(m);
        return po != null && WheelMod.hostile(po.cp(), p, now);
    }
    public static void markHostile(PmcEntity m, Player p, long now) {
        Post po = post(m);
        if (po != null) WheelMod.markHostile(po.cp(), p, now);
        PmcSquad sq = m.squad();
        if (sq != null) sq.markHostile(p, now, null);
    }

    /** 신호: 이 사람이 손을 들어 '저 놈' — 동작의 mark 틱에 검문소 전체가 적대 */
    public static void signal(PmcEntity m, Player p) {
        SIGNAL_FOR.put(m.getUUID(), p.getUUID());
        m.getNavigation().stop(); m.lookAt(p, 60, 60); m.yBodyRot = m.getYRot();
        m.setAction(PmcAction.GANG_WHEEL_SIGNAL);
        m.voice("rw_signal");
    }
    static void signalFired(PmcEntity m) {
        UUID pu = SIGNAL_FOR.remove(m.getUUID());
        if (pu == null || !(m.level() instanceof ServerLevel sl)) return;
        Player p = sl.getPlayerByUUID(pu);
        if (p != null) markHostile(m, p, sl.getGameTime());
    }

    // ================================================================ 평소 (자리 지키기)
    /** Gang.Brain.idle 앞에서: 검문소 사람이면 자리를 지키고 true */
    static boolean idle(Gang.Brain b, PmcEntity m, long now) {
        Post po = post(m);
        if (po == null || !(m.level() instanceof ServerLevel sl)) return false;
        m.setGangPose(0); m.setAimFlag(false);
        Vec3 at = Vec3.atBottomCenterOf(po.pos());
        double off = m.position().distanceToSqr(at.x, m.getY(), at.z);
        if (off > (po.kind() == SNIPER ? 1.0 : 2.25)) {
            if (--b.repath <= 0) { b.repath = 20; m.getNavigation().moveTo(at.x, at.y, at.z, 0.9); }
            return true;
        }
        m.getNavigation().stop();
        Player near = nearestPlayer(sl, m, po.kind() == SNIPER ? 72 : po.kind() == LEADER ? 12 : 16);
        long next = NEXT.getOrDefault(m.getUUID(), 0L);
        switch (po.kind()) {
            case LEADER -> {
                if (near != null) {
                    m.getLookControl().setLookAt(near, 30, 30);
                    boolean owes = !WheelMod.paid(po.cp(), near, sl) && !(near instanceof ServerPlayer sp && WheelDialogue.talking(sp));
                    if (owes && m.distanceTo(near) < 10 && now >= next && m.sees(near)) {
                        NEXT.put(m.getUUID(), now + 200);
                        m.lookAt(near, 60, 60); m.yBodyRot = m.getYRot();
                        m.setAction(PmcAction.GANG_WHEEL_BLOCK);
                        m.voice("rw_block");
                    }
                } else face(m, po.yaw());
            }
            case TOOL -> {
                if (near != null && m.distanceTo(near) < 6) { m.getLookControl().setLookAt(near, 30, 30); return true; }
                face(m, po.yaw());
                if (now >= next) { NEXT.put(m.getUUID(), now + 100 + m.getRandom().nextInt(200)); m.setAction(PmcAction.GANG_WHEEL_FIX); }
            }
            case SNIPER -> {
                if (near != null && m.sees(near)) {
                    m.getLookControl().setLookAt(near, 10, 10);
                    if (now >= next) { NEXT.put(m.getUUID(), now + 60 + m.getRandom().nextInt(80)); glint(sl, m, near); }   // 지켜보는 중: 가끔 번쩍
                } else face(m, po.yaw());
            }
            default -> { if (near != null) m.getLookControl().setLookAt(near, 30, 30); else face(m, po.yaw()); }
        }
        return true;
    }
    static void face(PmcEntity m, float yaw) {
        float y = Mth.approachDegrees(m.getYRot(), yaw, 8);
        m.setYRot(y); m.yBodyRot = y; m.setYHeadRot(y);
    }
    static Player nearestPlayer(ServerLevel sl, PmcEntity m, double r) {
        Player best = null; double bd = r * r;
        for (Player p : sl.players()) {
            if (p.isCreative() || p.isSpectator() || !p.isAlive()) continue;
            double d = p.distanceToSqr(m);
            if (d < bd) { bd = d; best = p; }
        }
        return best;
    }

    // ================================================================ 저격
    /** 렌즈 반짝임: 그 플레이어에게만 (멀리서도 보이게 force) */
    static void glint(ServerLevel sl, PmcEntity m, LivingEntity t) {
        if (!(t instanceof ServerPlayer sp)) return;
        Vec3 eye = m.getEyePosition();
        Vec3 to = t.getEyePosition().subtract(eye).normalize();
        Vec3 g = eye.add(to.scale(0.7)).add(0, -0.05, 0);
        sl.sendParticles(sp, ParticleTypes.FLASH, true, g.x, g.y, g.z, 1, 0, 0, 0, 0);         // 멀리서도 보이는 번쩍 (12/12: 작은 입자는 50칸 밖에서 안 보였음)
        sl.sendParticles(sp, ParticleTypes.END_ROD, true, g.x, g.y, g.z, 2, 0.03, 0.03, 0.03, 0);
    }
    /** 싸움 중 저격수: 자리에서 안 움직임 · 2초 겨누며 번쩍 → SNIPE (mark 에 발사) */
    static void snipe(Gang.Brain b, PmcEntity m, LivingEntity t, double d, boolean see) {
        if (see) m.getNavigation().stop();
        else if (d < WheelMod.sniperRange() && --b.repath <= 0) { b.repath = 20; edge(m, t); }   // 지붕에 가려 아래가 안 보이면: 자리 둘레 4칸 안에서 보이는 칸(지붕 끝)으로 (12/12)
        m.getLookControl().setLookAt(t, 30, 30);
        m.lookAt(t, 30, 30); m.yBodyRot = m.getYRot();
        boolean ok = see && d < WheelMod.sniperRange();
        b.holdAim(ok);
        if (!ok || m.reloadT > 0) { b.aimT = Math.max(0, b.aimT - 2); return; }
        b.aimT++;
        if (b.aimT % 8 == 1 && m.level() instanceof ServerLevel sl) glint(sl, m, t);
        if (b.aimT >= WheelMod.aimTicks()) { b.aimT = 0; m.setAction(PmcAction.GANG_WHEEL_SNIPE); }
    }

    /** 같은 높이(자리 둘레 4칸)에서 표적이 보이는 칸 중 가장 가까운 곳으로 걸어감 — 떨어지지 않게 높이가 같은 칸만 */
    static void edge(PmcEntity m, LivingEntity t) {
        Post po = post(m);
        BlockPos base = po != null ? po.pos() : m.blockPosition();
        BlockPos best = null; double bd = 1e9;
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) {
            BlockPos c = base.offset(dx, 0, dz);
            if (!NpcSight.standable(m.level(), c)) continue;
            Vec3 eye = Vec3.atBottomCenterOf(c).add(0, m.getEyeHeight(), 0);
            if (!NpcSight.sees(m.level(), eye, t)) continue;
            double dd = c.distSqr(m.blockPosition());
            if (dd < bd) { bd = dd; best = c; }
        }
        if (best != null) m.getNavigation().moveTo(best.getX() + 0.5, best.getY(), best.getZ() + 0.5, 0.8);
    }

    /** 저격수 표적: 보이는 적대 플레이어 (사거리 안) → 48칸 안 보이는 감염체 (검문소로 오는 것) */
    static LivingEntity sniperPick(PmcEntity m, long now) {
        if (!(m.level() instanceof ServerLevel sl)) return null;
        double r = WheelMod.sniperRange();
        LivingEntity best = null; double bd = r * r;
        for (Player p : sl.players()) {
            if (p.isCreative() || p.isSpectator() || !p.isAlive()) continue;
            double d = p.distanceToSqr(m);
            if (d < bd && hostile(m, p, now) && m.sees(p)) { bd = d; best = p; }
        }
        if (best != null) return best;
        LivingEntity inf = null; double id = 48 * 48;
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(48), x -> x.isAlive() && com.example.encroach.core.EncroachEvents.isInfected(x))) {
            double d = e.distanceToSqr(m);
            if (d < id && m.sees(e)) { id = d; inf = e; }
        }
        return inf;
    }

    /** 맞으면 차 뒤로 (총잡이 · 우두머리 · 정비공) */
    static boolean cover(Gang.Brain b, PmcEntity m) {
        if (m.role == PmcEntity.Role.WHEEL_SNIPER || b.coverCd > 0) return false;
        if (m.getLastHurtByMob() == null || m.tickCount - m.getLastHurtByMobTimestamp() > 2) return false;
        b.coverCd = 160 + m.getRandom().nextInt(120);
        if (m.getRandom().nextFloat() > 0.45F) return false;
        m.getNavigation().stop();
        m.setAction(PmcAction.GANG_WHEEL_COVER);
        m.voice("rw_cover");
        return true;
    }

    // ================================================================ 녹슨 바퀴 동작 진행 (Gang.Brain.runAction)
    /** true = 처리함 (끝 검사도 여기서) */
    static boolean run(Gang.Brain b, PmcEntity m, PmcAction a, int t) {
        switch (a) {
            case GANG_WHEEL_BLOCK, GANG_WHEEL_WAVE -> {
                m.getNavigation().stop();
                if (m.level() instanceof ServerLevel sl) { Player p = nearestPlayer(sl, m, 12); if (p != null) m.getLookControl().setLookAt(p, 30, 30); }
            }
            case GANG_WHEEL_HAGGLE -> {
                m.getNavigation().stop();
                if (m.tradePartner != null) m.getLookControl().setLookAt(m.tradePartner, 30, 30);
                if (m.tradePartner == null || m.level().getGameTime() > m.tradeUntil) m.setAction(PmcAction.NONE);
                return true;                                                     // 대화가 끝날 때까지 되풀이
            }
            case GANG_WHEEL_SIGNAL -> { m.getNavigation().stop(); if (t == a.mark) signalFired(m); }
            case GANG_WHEEL_COVER -> m.getNavigation().stop();
            case GANG_WHEEL_SNIPE -> {
                m.getNavigation().stop();
                LivingEntity tg = b.target;
                if (tg != null) { m.getLookControl().setLookAt(tg, 30, 30); if (t <= a.mark) { m.lookAt(tg, 30, 30); m.yBodyRot = m.getYRot(); } }
                if (t == a.mark && tg != null && tg.isAlive()) m.fireAt(tg, 0.5F);
            }
            case GANG_WHEEL_FIX -> {
                m.getNavigation().stop();
                if (t % 10 == 0 && m.level() instanceof ServerLevel sl && (nearestPlayer(sl, m, 5) != null || m.getLastHurtByMob() != null && m.tickCount - m.getLastHurtByMobTimestamp() < 40)) { m.setAction(PmcAction.NONE); return true; }
                if (t % 16 == 8 && m.level() instanceof ServerLevel sl)
                    sl.playSound(null, m.getX(), m.getY(), m.getZ(), net.minecraft.sounds.SoundEvents.ANVIL_STEP, net.minecraft.sounds.SoundSource.NEUTRAL, 0.25F, 1.6F + m.getRandom().nextFloat() * 0.3F);
                if (t >= a.len * 3) m.setAction(PmcAction.NONE);
                return true;
            }
            default -> { return false; }
        }
        if (t >= a.len) m.setAction(PmcAction.NONE);
        return true;
    }

    /** 은퇴한 사람(끝난 검문소에서 못 치운 사람)은 다시 불러오면 사라짐 */
    static boolean retired(PmcEntity m) {
        return WheelMod.consumeRetired(m);
    }
}
