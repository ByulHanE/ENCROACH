package com.example.encroach.ai;

import com.example.encroach.AiConfig;
import com.example.encroach.core.NoiseEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 2-4 B 경보 · E 공격 토큰 · 포위 자리 · 우두머리(감염된 철골렘) */
public final class AiGroup {
    private AiGroup() {}

    // ================================================================== B 경보 (K: 반경 · 사슬 2단)
    static void alert(Mob from, LivingEntity t, long now) {
        if (!(from.level() instanceof ServerLevel sl)) return;
        double r = MobAi.alertRadius(from, EncroachAi.alertRadius());
        Set<Mob> done = new HashSet<>();
        done.add(from);
        List<Mob> hop = relay(sl, from.position(), r, t, now, done);
        if (EncroachAi.st() >= AiConfig.K_CHAIN.get())
            for (Mob m : new ArrayList<>(hop)) relay(sl, m.position(), r, t, now, done);
    }
    private static List<Mob> relay(ServerLevel sl, Vec3 at, double r, LivingEntity t, long now, Set<Mob> done) {
        List<Mob> got = new ArrayList<>();
        BlockPos tp = t.blockPosition();
        for (Mob m : sl.getEntitiesOfClass(Mob.class, new AABB(at, at).inflate(r), x -> x.isAlive() && EncroachAi.infected(x) && x.getTarget() == null && x.distanceToSqr(at) <= r * r && !EncroachAi.id(x).startsWith("flesh_"))) {   // 살점 · 응집체는 경보(소리)를 못 받음
            if (!done.add(m) || done.size() > 80) continue;
            CompoundTag pd = m.getPersistentData();
            pd.putLong(NoiseEvents.KEY_POS, tp.asLong());
            pd.putLong(NoiseEvents.KEY_UNTIL, now + 200);
            AiMind d = EncroachAi.mind(m);
            d.alertedAt = now; d.pendingReason = "경보 받음";
            got.add(m);
        }
        return got;
    }

    // ================================================================== E 공격 토큰 (근접: K 표 2~5, 큰 몹 · 보스 2개) · 가장 오래 기다린 개체 먼저
    static final Map<Integer, Map<Integer, Long>> TOKENS = new HashMap<>();          // 대상 id → (몹 id → 만료 틱)
    static final Map<Integer, Map<Integer, Long>> WAIT = new HashMap<>();            // 대상 id → (몹 id → 기다리기 시작)

    static int cost(Mob m) { return m.getBbWidth() >= AiConfig.TOKEN_LARGE_WIDTH.get() || EncroachAi.boss(m) || EncroachAi.id(m).equals("infected_golem") ? 2 : 1; }   // 골렘 토큰 2

    /** 이 몹이 대상에게 지금 근접 공격해도 되는지 (토큰을 받거나 갖고 있으면 true, 40틱 유지) */
    public static boolean meleeToken(Mob m, LivingEntity t) {
        if (!AiConfig.ENABLED.get()) return true;
        if (EncroachAi.id(m).equals("brood_maggot")) return true;                          // 알구더기: 토큰 제한 없음 (작아서 — 대신 동시 도약 3마리)
        long now = m.level().getGameTime();
        Map<Integer, Long> h = TOKENS.computeIfAbsent(t.getId(), k -> new HashMap<>());
        h.entrySet().removeIf(e -> e.getValue() < now || !(m.level().getEntity(e.getKey()) instanceof Mob x) || !x.isAlive() || x.getTarget() != t);
        Map<Integer, Long> w = WAIT.computeIfAbsent(t.getId(), k -> new HashMap<>());
        w.entrySet().removeIf(e -> now - e.getValue() > 200);
        if (h.containsKey(m.getId())) { h.put(m.getId(), now + 40); w.remove(m.getId()); return true; }
        int used = 0;
        for (int id : h.keySet()) used += m.level().getEntity(id) instanceof Mob x ? cost(x) : 1;
        int limit = EncroachAi.meleeTokens();
        if (used + cost(m) <= limit) {
            long mine = w.getOrDefault(m.getId(), now);
            for (var e : w.entrySet()) if (e.getKey() != m.getId() && e.getValue() < mine - 2 && m.level().getEntity(e.getKey()) instanceof Mob x && x.isAlive() && x.getTarget() == t) {
                w.putIfAbsent(m.getId(), now); return false;                           // 더 오래 기다린 개체가 받음
            }
            h.put(m.getId(), now + 40); w.remove(m.getId());
            return true;
        }
        w.putIfAbsent(m.getId(), now);
        return false;
    }

    // ================================================================== E 포위 자리 (K: 2단계부터) — 대상 둘레를 쫓는 수로 나눠 각자 가장 가까운 빈 자리
    static final Map<Integer, long[]> SLOT_T = new HashMap<>();
    static final Map<Integer, List<Integer>> SLOT_ORDER = new HashMap<>();

    /** 대상 둘레 반경 r 의 내 자리. 혼자거나 포위 단계가 아니면 null (정면으로) */
    public static Vec3 slot(Mob m, LivingEntity t, double r) {
        if (!AiConfig.ENABLED.get()) return null;
        if (EncroachAi.id(m).equals("infected_golem") && leaderOn()) return null;          // Q-014: 골렘 = 정면 돌격
        if (EncroachAi.id(m).equals("brood_maggot")) return null;                          // 알구더기: 포위 자리 없이 떼로 몰려듦
        AiMind md = EncroachAi.peek(m);
        boolean follower = md != null && md.leaderId >= 0 && leaderOn();                    // 따르는 무리 = 포위 자리 우선 (포위 단계 전이어도)
        if (!follower && EncroachAi.st() < AiConfig.K_SURROUND.get()) return null;
        long now = m.level().getGameTime();
        long[] last = SLOT_T.get(t.getId());
        List<Integer> order = SLOT_ORDER.get(t.getId());
        if (last == null || now - last[0] >= 10 || order == null || !order.contains(m.getId())) {   // 대상마다 10틱에 한 번만 계산해 공유
            List<Mob> ch = m.level().getEntitiesOfClass(Mob.class, t.getBoundingBox().inflate(24), x -> x.isAlive() && x.getTarget() == t && EncroachAi.infected(x));
            ch.sort((a, b) -> Double.compare(ang(a, t), ang(b, t)));
            order = new ArrayList<>();
            for (Mob x : ch) order.add(x.getId());
            SLOT_ORDER.put(t.getId(), order);
            SLOT_T.put(t.getId(), new long[]{now});
        }
        int n = order.size(), i = order.indexOf(m.getId());
        if (n < 2 || i < 0) return null;
        if (EncroachAi.id(m).equals("splitface")) {                                         // 갈라진 감염체: 정면 자리를 먼저 차지 (다른 감염체는 옆으로)
            Vec3 f = t.getLookAngle().multiply(1, 0, 1);
            if (f.lengthSqr() > 1e-4) { f = f.normalize(); return new Vec3(t.getX() + f.x * r, t.getY(), t.getZ() + f.z * r); }
        }
        double base = ang(m.level().getEntity(order.get(0)) instanceof Mob first ? first : m, t);
        double a = base + Math.PI * 2 * i / n;
        return new Vec3(t.getX() + Math.cos(a) * r, t.getY(), t.getZ() + Math.sin(a) * r);
    }
    private static double ang(Mob a, LivingEntity t) { return Math.atan2(a.getZ() - t.getZ(), a.getX() - t.getX()); }

    static void serverTick(long now) {
        if (now % 200 == 0) { TOKENS.clear(); WAIT.clear(); SLOT_T.clear(); SLOT_ORDER.clear(); }
    }

    // ================================================================== E 우두머리 — 감염된 철골렘 (잠식 4단계부터)
    static boolean leaderOn() { return EncroachAi.st() >= AiConfig.LEADER_STAGE.get(); }

    /** 골렘이 새 대상을 보고 포효 → 따르는 무리 전원이 그 대상을 추격 (경보 반경 32) */
    public static void leaderCall(Mob golem, LivingEntity t) {
        if (!leaderOn() || !(golem.level() instanceof ServerLevel sl)) return;
        sl.playSound(null, golem.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.6F, 0.7F);
        double r = AiConfig.LEADER_CALL.get();
        int n = 0;
        for (Mob m : sl.getEntitiesOfClass(Mob.class, golem.getBoundingBox().inflate(r), x -> x != golem && x.isAlive() && EncroachAi.humanoid(x) && x.getTarget() == null)) {
            if (n++ >= AiConfig.LEADER_FOLLOWERS.get()) break;
            AiMind d = EncroachAi.mind(m);
            d.leaderId = golem.getId();
            d.pendingReason = "우두머리 호출";
            EncroachAi.forceTarget(m, t);
        }
    }

    /** 대상 없는 감염 인간 계열: 가까운 골렘 둘레 4~10칸에 모여 같이 이동 */
    static void follow(Mob m, AiMind d, long now) {
        if (!leaderOn() || !EncroachAi.humanoid(m) || (m.tickCount + m.getId()) % 40 != 0 || now < d.scatterUntil) return;
        Mob golem = m.level().getEntity(d.leaderId) instanceof Mob g && g.isAlive() && g.distanceTo(m) <= AiConfig.LEADER_RADIUS.get() ? g : null;
        if (golem == null) {
            double best = Double.MAX_VALUE;
            for (Mob g : m.level().getEntitiesOfClass(Mob.class, m.getBoundingBox().inflate(AiConfig.LEADER_RADIUS.get()), x -> x.isAlive() && EncroachAi.id(x).equals("infected_golem"))) {
                long n = m.level().getEntitiesOfClass(Mob.class, g.getBoundingBox().inflate(AiConfig.LEADER_RADIUS.get()), x -> { AiMind xd = EncroachAi.peek(x); return xd != null && xd.leaderId == g.getId(); }).size();
                if (n >= AiConfig.LEADER_FOLLOWERS.get()) continue;
                double dd = g.distanceToSqr(m);
                if (dd < best) { best = dd; golem = g; }
            }
            if (golem == null) { d.leaderId = -1; return; }
            d.leaderId = golem.getId();
        }
        double dist = m.distanceTo(golem);
        if (dist > 10 || dist < 4) {
            double a = (m.getId() * 2.399) % (Math.PI * 2), r = 4 + (m.getId() % 7);
            Vec3 p = golem.position().add(Math.cos(a) * r, 0, Math.sin(a) * r);
            m.getNavigation().moveTo(p.x, p.y, p.z, 1.0);
        }
    }

    /** 우두머리가 죽으면 무리가 5초 동안 흩어짐 (두리번, 토큰 반납, 추격 멈춤) */
    static void leaderDied(Mob golem) {
        if (!leaderOn() || !(golem.level() instanceof ServerLevel sl)) return;
        long until = sl.getGameTime() + (long) (AiConfig.LEADER_DEATH_SCATTER.get() * 20);
        for (Mob m : sl.getEntitiesOfClass(Mob.class, golem.getBoundingBox().inflate(AiConfig.LEADER_RADIUS.get()), x -> { AiMind xd = EncroachAi.peek(x); return xd != null && xd.leaderId == golem.getId(); })) {
            AiMind d = EncroachAi.mind(m);
            d.scatterUntil = until; d.leaderId = -1; d.pendingReason = "우두머리 죽음 — 흩어짐";
            m.setTarget(null);
            m.getNavigation().stop();
        }
        TOKENS.values().forEach(h -> h.keySet().removeIf(id -> sl.getEntity(id) instanceof Mob x && x.getTarget() == null));
    }
}
