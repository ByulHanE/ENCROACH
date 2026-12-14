package com.example.encroach.ai;

import com.example.encroach.AiConfig;
import com.example.encroach.core.NoiseEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 2-4 D 몸 쌓기 (월드워 Z 식) — 대상이 3칸 이상 위 · 가로 3칸 안 · 닿는 길 없음(부분 경로)이 2초 이어지면 (막힘 횟수와 상관없이) 감염 인간 계열이 대상 아래에 모여 서로 밟고 쌓임.
 * 테스트 1차 A-1: 한 마리씩 차례로 아래 개체 등 · 어깨를 짚고(10틱) 올라서서 웅크려 발판이 됨 (한 마리 1~2초, 위층일수록 느림 · 한꺼번에 순간이동 없음).
 * 모인 수(반경 6) 4·8·15·25·40 → 1~5단, 한 단 = 약 1.5칸, 한 단에 2초. 아래 층이 넓은 더미, 꼭대기 개체가 대상 높이에 닿으면 기어올라 공격.
 * 쌓인 개체는 움직임을 멈춘 '발판'(AI 정지 · 중력 없음 · 웅크림)으로 자리 고정. 꼭대기 이동은 기어오름 10틱 → 끌어올리듯 5틱 보간.
 * 더미에 끼는 몹: 감염 인간 · 기는 · 머리 없는 · 갈라진 · 담즙 짐꾼(바닥 층만, 꼭대기 불가). 지키닌키는 자기 CLIMB · VAULT 를 써서 빠짐. 죽거나 넉백을 받으면 그 위 층이 모두 떨어짐(낙하 + 2초 넘어짐),
 * 폭발은 더미 전체를 무너뜨림. 대상 하나당 더미 1개, 최대 40마리.
 */
public final class BodyPile {
    public static final String KEY = "encroach_pile";
    static final Map<UUID, BodyPile> PILES = new HashMap<>();

    final ServerLevel level;
    final UUID target;
    final Vec3 base;                       // 더미 가운데 (땅 높이)
    final List<Mob> members = new ArrayList<>();
    final Map<Mob, Integer> layer = new HashMap<>();   // 발판이 된 개체 → 층 (0 = 바닥)
    int tiers; long nextTier, nextCall, nextClimb;
    Mob climber; int climbT; Vec3 climbFrom, climbTop, climbLedge;   // 꼭대기 이동: 기어오름 10틱 → 끌어올리듯 5틱 보간

    private BodyPile(ServerLevel l, UUID t, Vec3 base) { this.level = l; this.target = t; this.base = base; }

    boolean puppeted(Mob m) { return layer.containsKey(m) || m == climber; }

    static void join(Mob m, AiMind d, LivingEntity t, long now) {
        BodyPile p = PILES.get(t.getUUID());
        if (p == null) {
            Vec3 dir = m.position().subtract(t.position()).multiply(1, 0, 1);
            dir = dir.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : dir.normalize();
            Vec3 b = new Vec3(t.getX() + dir.x * 1.3, m.getY(), t.getZ() + dir.z * 1.3);
            p = new BodyPile((ServerLevel) m.level(), t.getUUID(), b);
            p.nextTier = now + ticksPerTier();
            PILES.put(t.getUUID(), p);
        }
        if (p.members.size() >= AiConfig.PILE_LIMIT.get() || p.members.contains(m)) return;
        p.members.add(m);
        d.pile = p; d.pendingReason = "몸 쌓기";
        for (Mob o : m.level().getEntitiesOfClass(Mob.class, m.getBoundingBox().inflate(AiConfig.PILE_RADIUS.get()), x -> x != m && x.isAlive() && EncroachAi.pileMember(x) && x.getTarget() == t)) {
            AiMind od = EncroachAi.mind(o);
            if (od.pile == null && p.members.size() < AiConfig.PILE_LIMIT.get()) { p.members.add(o); od.pile = p; od.pendingReason = "몸 쌓기"; }
        }
    }

    static int ticksPerTier() { return (int) Math.round(AiConfig.PILE_SECONDS.get() * 20); }
    static int tiersFor(int n) {
        List<?> c = AiConfig.PILE_COUNTS.get();
        int t = 0;
        for (int i = 0; i < c.size() && i < AiConfig.PILE_MAX.get(); i++) if (c.get(i) instanceof Number need && n >= need.intValue()) t = i + 1;
        return t;
    }

    static void serverTick(long now) {
        for (Iterator<BodyPile> it = PILES.values().iterator(); it.hasNext(); ) {
            BodyPile p = it.next();
            if (!p.tick(now)) { p.dissolve(false); it.remove(); }
        }
    }

    boolean tick(long now) {
        Entity te = level.getEntity(target);
        if (!(te instanceof LivingEntity t) || !t.isAlive() || !AiConfig.PILE.get()) return false;
        members.removeIf(m -> { if (!m.isAlive() || m.isRemoved() || m.getTarget() != t && !layer.containsKey(m) && m != mover) { release(m, false); return true; } return false; });
        double h = t.getY() - base.y;
        double dx = t.getX() - base.x, dz = t.getZ() - base.z;
        if (h < AiConfig.PILE_MIN_HEIGHT.get() - 0.6 || dx * dx + dz * dz > 16 || members.isEmpty()) return false;
        int can = tiersFor(members.size());
        int need = Math.max(1, (int) Math.ceil((h - 1.5) / 1.5));
        int needCount = countFor(Math.min(need, AiConfig.PILE_MAX.get()));
        int full = fullTiers();
        String dbg = "PILE 대기 " + members.size() + "/필요 " + needCount + " · 단 " + full;
        for (Mob m : members) { AiMind md = EncroachAi.peek(m); if (md != null) md.debugExtra = dbg; }
        if (can < 1) {                                                                       // 못 쌓음: 기둥 주위를 맴돌며 올려다봄 + 동료 부르기
            for (Mob m : members) { m.getLookControl().setLookAt(t, 30, 60); if ((m.tickCount & 31) == 0) m.getNavigation().moveTo(base.x + m.getRandom().nextGaussian(), base.y, base.z + m.getRandom().nextGaussian(), 1.0); }
            call(now); return true;
        }
        tiers = Math.min(can, need);
        if (can < need) call(now);                                                          // 수가 모자라 대기 — 비명으로 동료를 부름
        // 층 배정: 위로 갈수록 적게 (층 k 는 tiers − k 마리), 남는 수는 바닥에. 기어오를 개체 하나는 발판에 넣지 않음 (담즙 짐꾼은 꼭대기 불가)
        List<Mob> sorted = new ArrayList<>(members);
        sorted.remove(climber);
        sorted.sort((a, b) -> Double.compare(a.distanceToSqr(base), b.distanceToSqr(base)));
        Mob reserve = null;
        for (int i = sorted.size() - 1; i >= 0; i--) if (EncroachAi.pileClimber(sorted.get(i)) && !layer.containsKey(sorted.get(i)) && sorted.get(i) != mover) { reserve = sorted.get(i); break; }
        if (reserve == null) for (int i = sorted.size() - 1; i >= 0; i--) if (EncroachAi.pileClimber(sorted.get(i)) && sorted.get(i) != mover) { reserve = sorted.get(i); break; }
        if (reserve != null) sorted.remove(reserve);
        // 이미 자리 잡은 개체는 그 층을 지킴 (다시 배정하면 순간이동처럼 보임)
        Map<Mob, Integer> want = new HashMap<>();
        int[] quota = new int[tiers];
        for (int k = 0; k < tiers; k++) quota[k] = k == 0 ? 0 : tiers - k;
        int fixedUpper = 0; for (int k = 1; k < tiers; k++) fixedUpper += quota[k];
        quota[0] = Math.max(1, sorted.size() - fixedUpper);
        for (var e : layer.entrySet()) if (e.getValue() < tiers && quota[e.getValue()] > 0 && sorted.contains(e.getKey())) { want.put(e.getKey(), e.getValue()); quota[e.getValue()]--; }
        if (mover != null && moverLayer < tiers && quota[moverLayer] > 0) { want.put(mover, moverLayer); quota[moverLayer]--; }
        for (Mob m : sorted) {
            if (want.containsKey(m)) continue;
            for (int k = 0; k < tiers; k++) if (quota[k] > 0) { want.put(m, k); quota[k]--; break; }
        }
        if (reserve != null) sorted.add(reserve);
        for (Mob m : new ArrayList<>(layer.keySet())) if (!want.containsKey(m)) release(m, false);
        if (mover != null && !want.containsKey(mover)) { release(mover, false); mover = null; }
        Vec3 out = new Vec3(base.x - t.getX(), 0, base.z - t.getZ()).normalize();
        // 자리 계산 (층 안 순서는 배정 순)
        Map<Integer, Integer> seat = new HashMap<>();
        Map<Mob, Vec3> spot = new HashMap<>();
        for (var e : want.entrySet()) {
            Mob m = e.getKey(); int k = e.getValue();
            int i = seat.merge(k, 1, Integer::sum) - 1;
            int per = Math.max(1, tiers - k);
            double spread = (i - (per - 1) / 2.0) * 0.55 + (k == 0 ? (i / Math.max(1, per)) * 0.3 : 0);
            Vec3 side = new Vec3(-out.z, 0, out.x);
            spot.put(m, base.add(side.scale(spread)).add(out.scale(k == 0 ? (i / per) * 0.6 : -k * 0.1)).add(0, k * 1.5, 0));
        }
        // 자리 잡은 발판은 고정, 아직 안 올라간 개체는 더미 옆으로 걸어 옴
        for (var e : want.entrySet()) {
            Mob m = e.getKey();
            if (layer.containsKey(m)) { hold(m, spot.get(m), t); layer.put(m, e.getValue()); }
            else if (m != mover) {
                m.getLookControl().setLookAt(t, 30, 60);
                if ((m.tickCount + m.getId()) % 20 == 0) m.getNavigation().moveTo(base.x + out.x * 1.2, base.y, base.z + out.z * 1.2, 1.0);
            }
        }
        // 한 마리씩: 아래 층이 다 찬 가장 낮은 층의 빈자리로 — 짚고 기어오르기 10틱 → 올라서서 웅크림 (위로 갈수록 느림)
        if (mover != null) moverTick(t, spot.get(mover));
        else if (now >= nextMove) {
            Mob pick = null; int pk = Integer.MAX_VALUE;
            for (var e : want.entrySet()) {
                Mob m = e.getKey(); int k = e.getValue();
                if (layer.containsKey(m) || k > pk) continue;
                if (k > 0 && seated(k - 1) < (k - 1 == 0 ? 1 : tiers - (k - 1))) continue;
                if (k < pk || pick == null || m.distanceToSqr(base) < pick.distanceToSqr(base)) { pick = m; pk = k; }
            }
            if (pick != null && pick.position().subtract(base).multiply(1, 0, 1).length() < 3.5) startMove(pick, pk, spot.get(pick));
        }
        // 꼭대기가 대상 높이에 닿으면: 남은(발판이 아닌) 개체 하나가 더미를 기어올라(10틱) 끌어올리듯 대상 곁으로(5틱)
        full = fullTiers();
        if (climber != null) climbTick(t, out);
        else if (mover == null && full >= need && now >= nextClimb) {
            for (Mob m : sorted) {
                if (layer.containsKey(m) || !EncroachAi.pileClimber(m)) continue;
                climber = m; climbT = 0; climbFrom = m.position();
                climbTop = base.add(0, full * 1.5, 0);
                climbLedge = t.position().add(out.scale(0.6));
                if (!m.getPersistentData().getBoolean(KEY)) { m.getPersistentData().putBoolean(KEY, true); m.setNoAi(true); m.setNoGravity(true); }
                AiMind md = EncroachAi.peek(m);
                if (md != null) md.pendingReason = "더미를 기어오름";
                break;
            }
        }
        return true;
    }

    // ---- 한 마리씩 올라가기
    Mob mover; int moverT, moverDur, moverLayer; Vec3 moverFrom; long nextMove;
    int seated(int k) { int c = 0; for (int v : layer.values()) if (v == k) c++; return c; }
    int fullTiers() {
        int f = 0;
        for (int k = 0; k < tiers; k++) { if (seated(k) >= (k == 0 ? 1 : tiers - k)) f = k + 1; else break; }
        return f;
    }
    static int countFor(int tier) {
        List<?> c = AiConfig.PILE_COUNTS.get();
        return tier <= 0 || c.isEmpty() ? 0 : c.get(Math.min(tier, c.size()) - 1) instanceof Number n ? n.intValue() : 0;
    }
    void startMove(Mob m, int k, Vec3 to) {
        mover = m; moverT = 0; moverLayer = k; moverFrom = m.position();
        double sec = AiConfig.PILE_SECONDS.get() * (1 + 0.25 * k);                             // 한 마리 1~2초, 위로 갈수록 조금 느림
        moverDur = Math.max(12, Math.min(40, (int) Math.round(sec * 20)));
        if (!m.getPersistentData().getBoolean(KEY)) { m.getPersistentData().putBoolean(KEY, true); m.setNoAi(true); m.setNoGravity(true); }
        AiMind md = EncroachAi.peek(m);
        if (md != null) md.pendingReason = k == 0 ? "더미 바닥에 웅크림" : "동료를 밟고 " + (k + 1) + "층으로";
    }
    void moverTick(LivingEntity t, Vec3 to) {
        Mob m = mover;
        if (!m.isAlive() || m.isRemoved() || to == null) { mover = null; return; }
        moverT++;
        Vec3 at;
        int grab = Math.min(10, moverDur / 2);
        if (moverT <= grab) {                                                               // 아래 개체 등 · 어깨를 손으로 짚음 (제자리에서 몸을 붙이며 팔 휘젓기)
            double k = moverT / (double) grab;
            Vec3 near = new Vec3(to.x, moverFrom.y, to.z).lerp(moverFrom, 0.45);
            at = moverFrom.lerp(near, k).add(0, Math.sin(k * Math.PI) * 0.15, 0);
            m.setPose(Pose.STANDING);
            if (moverT % 3 == 0) m.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        } else {                                                                            // 몸을 끌어올려 그 위에 올라섬
            double k = (moverT - grab) / (double) Math.max(1, moverDur - grab);
            k = Math.min(1, k); double e = k * k * (3 - 2 * k);
            Vec3 near = new Vec3(to.x, moverFrom.y, to.z).lerp(moverFrom, 0.45);
            at = near.lerp(to, e).add(0, Math.sin(e * Math.PI) * 0.35, 0);
            m.setPose(k > 0.6 ? Pose.CROUCHING : Pose.STANDING);
            if (moverT % 4 == 0) m.swing(net.minecraft.world.InteractionHand.OFF_HAND);
        }
        m.setPos(at.x, at.y, at.z);
        m.setDeltaMovement(Vec3.ZERO);
        m.getLookControl().setLookAt(t, 30, 60);
        if (moverT >= moverDur) {
            layer.put(m, moverLayer);
            m.setPose(Pose.CROUCHING);
            level.playSound(null, m.blockPosition(), SoundEvents.ZOMBIE_STEP, SoundSource.HOSTILE, 1.0F, 0.6F);
            mover = null; nextMove = level.getGameTime() + 2;
        }
    }
    void hold(Mob m, Vec3 at, LivingEntity t) {
        if (!m.getPersistentData().getBoolean(KEY)) { m.getPersistentData().putBoolean(KEY, true); m.setNoAi(true); m.setNoGravity(true); }
        m.setPose(Pose.CROUCHING);
        Vec3 cur = m.position();
        Vec3 step = cur.distanceTo(at) > 0.05 ? cur.add(at.subtract(cur).scale(0.2)) : at;   // 아래가 무너져 자리가 바뀌면 천천히 맞춤
        m.setPos(step.x, step.y, step.z);
        m.setDeltaMovement(Vec3.ZERO);
        m.setYRot((float) (Mth.atan2(t.getZ() - m.getZ(), t.getX() - m.getX()) * Mth.RAD_TO_DEG) - 90);
    }

    void climbTick(LivingEntity t, Vec3 out) {
        Mob m = climber;
        if (!m.isAlive() || m.isRemoved()) { climber = null; return; }
        climbT++;
        Vec3 at;
        if (climbT <= 10) {                                                                  // 기어오름: 더미 몸을 짚으며 위로 (팔 휘젓기)
            double k = climbT / 10.0;
            at = climbFrom.lerp(climbTop, k).add(0, Math.sin(k * Math.PI) * 0.3, 0);
            m.setPose(Pose.CROUCHING);
            if (climbT % 3 == 0) m.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        } else {                                                                            // 끌어올리듯 대상 곁으로 (5틱 보간)
            double k = Math.min(1, (climbT - 10) / 5.0);
            k = k * k * (3 - 2 * k);
            at = climbTop.lerp(new Vec3(climbLedge.x, t.getY(), climbLedge.z), k);
            m.setPose(Pose.STANDING);
        }
        m.setPos(at.x, at.y, at.z);
        m.setDeltaMovement(Vec3.ZERO);
        m.getLookControl().setLookAt(t, 30, 60);
        if (climbT >= 15) {                                                                  // 내려섬 → 풀어 주고 공격
            m.getPersistentData().remove(KEY); m.setNoAi(false); m.setNoGravity(false);
            AiMind md = EncroachAi.peek(m);
            if (md != null) { md.pile = null; md.pendingReason = "더미를 타고 올라감"; }
            members.remove(m);
            level.playSound(null, m.blockPosition(), SoundEvents.ZOMBIE_INFECT, SoundSource.HOSTILE, 1.0F, 0.7F);
            climber = null; nextClimb = level.getGameTime() + 40;
        }
    }

    void call(long now) {
        if (now < nextCall) return;
        nextCall = now + 100;
        level.playSound(null, base.x, base.y, base.z, SoundEvents.ZOMBIE_VILLAGER_AMBIENT, SoundSource.HOSTILE, 1.8F, 0.5F);
        Entity any = members.isEmpty() ? null : members.get(0);
        NoiseEvents.emit(level, base.add(0, 1, 0), AiConfig.PILE_CALL.get(), NoiseEvents.Kind.SCREAM, any);
    }

    void puppet(Mob m, Vec3 at, LivingEntity t) {
        if (!m.getPersistentData().getBoolean(KEY)) { m.getPersistentData().putBoolean(KEY, true); m.setNoAi(true); m.setNoGravity(true); }
        m.setPose(Pose.CROUCHING);
        Vec3 cur = m.position();
        Vec3 step = cur.distanceTo(at) > 0.4 ? cur.add(at.subtract(cur).scale(0.25)) : at;   // 기어오르며 자리 잡음
        m.setPos(step.x, step.y, step.z);
        m.setDeltaMovement(Vec3.ZERO);
        m.getLookControl().setLookAt(t, 30, 60);
        m.setYRot((float) (Mth.atan2(t.getZ() - m.getZ(), t.getX() - m.getX()) * Mth.RAD_TO_DEG) - 90);
    }

    void release(Mob m, boolean fall) {
        if (m.getPersistentData().getBoolean(KEY)) { m.getPersistentData().remove(KEY); m.setNoAi(false); m.setNoGravity(false); m.setPose(Pose.STANDING); }
        layer.remove(m);
        if (m == mover) mover = null;
        AiMind d = EncroachAi.peek(m);
        if (d != null) {
            d.debugExtra = null;
            if (d.pile == this) d.pile = null;
            if (fall) { d.stunUntil = level.getGameTime() + 40; d.pendingReason = "더미 무너짐 — 넘어짐"; }
        }
        if (fall) m.setDeltaMovement(m.getRandom().nextGaussian() * 0.25, 0.1, m.getRandom().nextGaussian() * 0.25);
    }

    /** 이 개체가 죽거나 넉백 → 그 위 층 모두 떨어짐 */
    void collapseAbove(Mob hit) {
        Integer k = layer.get(hit);
        if (k == null) return;
        for (Mob m : new ArrayList<>(layer.keySet())) if (layer.get(m) > k) { release(m, true); members.remove(m); }
        if (climber != null) { release(climber, true); members.remove(climber); climber = null; }
        if (mover != null && moverLayer > k) { Mob mv = mover; release(mv, true); members.remove(mv); }
        nextMove = level.getGameTime() + 20;
    }
    void dissolve(boolean fall) {
        if (climber != null) { release(climber, fall); climber = null; }
        if (mover != null) { Mob mv = mover; release(mv, fall); }
        for (Mob m : new ArrayList<>(members)) release(m, fall && layer.containsKey(m));
        members.clear();
    }

    static BodyPile of(Mob m) { AiMind d = EncroachAi.peek(m); return d == null ? null : d.pile; }
    /** 폭발: 반경 안 더미 전체가 무너짐 */
    static void explosion(ServerLevel l, Vec3 c, double r) {
        for (Iterator<BodyPile> it = PILES.values().iterator(); it.hasNext(); ) {
            BodyPile p = it.next();
            if (p.level == l && p.base.distanceTo(c) <= r * 2 + 3) { p.dissolve(true); it.remove(); }
        }
    }
}
