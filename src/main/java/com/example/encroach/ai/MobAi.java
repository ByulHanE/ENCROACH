package com.example.encroach.ai;

import com.example.encroach.AiConfig;
import com.example.encroach.core.NoiseEvents;
import com.example.encroach.entity.infected.HeadlessEntity;
import com.example.encroach.entity.infected.InfectedCrawlerEntity;
import com.example.encroach.entity.infected.InfectedHumanEntity;
import com.example.encroach.entity.infected.land.CorpseGluttonEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 2단계: 몹별 'AI 상세' 표 중 공통 틀에 걸치는 값 (지상 기본 감염체).
 * 몹 고유 동작(매복 · 덮치기 · 공격 고르기 · 갭 클로저 · 숙주 찾기)은 각 몹 클래스에 있고, 여기는 감지 · 찾기 · 경보 · 위협 보정.
 */
public final class MobAi {
    private MobAi() {}

    /** 시야 기본 거리 (몹 표) — 없으면 followRange */
    static double sightBase(Mob m) {
        return switch (EncroachAi.id(m)) {
            case "infected_human" -> AiConfig.H_SIGHT.get();
            case "infected_crawler" -> AiConfig.C_SIGHT.get();
            case "splitface" -> AiConfig.S_SIGHT.get();
            case "headless" -> 0;                                                               // 눈 없음
            case "corpse_glutton" -> AiConfig.GL_SIGHT.get();
            case "nachzehrer" -> AiConfig.NZ_SIGHT.get();
            case "tsuchikorobi" -> AiConfig.TS_SIGHT.get();
            case "spore_drifter" -> com.example.encroach.SporeDrifterConfig.SIGHT.get();       // 마나낭갈: 아래쪽 원뿔
            case "infected_pig" -> com.example.encroach.PigConfig.SIGHT.get();                 // 토르크 트리아스: 눈은 약함 (냄새 · 소리가 주 감각)
            case "infected_spider" -> com.example.encroach.SpiderConfig.HUNT.get();          // 조로구모: 덫 · 진동이 주 감각
            case "infected_chicken" -> m.level().isNight() ? Math.min(6, com.example.encroach.CockatriceConfig.SIGHT.get()) : com.example.encroach.CockatriceConfig.SIGHT.get();   // 코카트리스: 눈으로 사는 떼 (밤 6칸)
            case "infected_creeper" -> AiConfig.CR_SIGHT.get();                                 // 4단계
            case "infected_golem" -> AiConfig.GO_SIGHT.get();
            case "brood_maggot" -> AiConfig.BM_SIGHT.get();
            case "flesh_amalgam", "flesh_chunk" -> 0;                                           // 눈 없음 (응집체는 진동만 · Q-029)
            default -> EncroachAi.followRange(m);
        };
    }
    /** 추적 거리 (포기 판정 기준) */
    static double chaseRange(Mob m) { return m instanceof HeadlessEntity ? AiConfig.HL_FOLLOW.get() : sightBase(m); }
    static double fov(Mob m) {
        return switch (EncroachAi.id(m)) {
            case "splitface" -> AiConfig.S_FOV.get();
            case "tsuchikorobi" -> 180;                                                         // 머리 14개 — 시야각 360°
            case "infected_chicken" -> 150;                                                     // 닭 눈 — 주변 300° (바로 뒤 60°만 사각)
            default -> AiConfig.SIGHT_HALF_ANGLE.get();
        };
    }
    /** 기억 유지 (초) — 지키닌키 3분 */
    static int memorySeconds(Mob m) { return m instanceof CorpseGluttonEntity ? AiConfig.GL_MEMORY.get() : AiConfig.MEMORY_SECONDS.get(); }
    /** 자기 추적 포기 규칙을 쓰는 몹 (공통 G '너무 멂' 포기 안 함) — 지키닌키: 48칸 넘어도 3분 동안 냄새로 추적 */
    static boolean ownGiveup(Mob m) { return m instanceof CorpseGluttonEntity || m instanceof com.example.encroach.entity.infected.FleshAmalgamEntity; }   // 응집체: 느려서 포기 없음 (24칸 밖이면 제자리 대기)

    public static int searchSeconds(Mob m) {
        return switch (EncroachAi.id(m)) {
            case "infected_crawler" -> AiConfig.C_SEARCH.get();
            case "headless" -> AiConfig.HL_SEARCH.get();
            default -> AiConfig.SEARCH_SECONDS.get();
        };
    }

    /** 경보 반경: 감염 인간은 3마리 이상 모이면 최소 16칸 */
    static double alertRadius(Mob m, double r) {
        if (!EncroachAi.id(m).equals("infected_human")) return r;
        int n = m.level().getEntitiesOfClass(InfectedHumanEntity.class, m.getBoundingBox().inflate(8), x -> x.isAlive() && EncroachAi.id(x).equals("infected_human")).size();
        return n >= AiConfig.H_SWARM_MOBS.get() ? Math.max(r, AiConfig.H_SWARM_RADIUS.get()) : r;
    }

    /** 소리 반경 배율 (머리 없는 감염체: 발소리 ×1.5) */
    static double hearingMul(Mob m, NoiseEvents.Kind kind) {
        String id = EncroachAi.id(m);
        if (id.equals("flesh_chunk")) return 0;                                               // 살점: 소리를 듣지 못함
        if (id.equals("flesh_amalgam"))                                                       // 응집체: 소리 · 총성 못 들음, 폭발만 '진동'으로 12칸
            return kind == NoiseEvents.Kind.EXPLOSION ? AiConfig.AM_VIBRATION.get() / Math.max(1.0, AiConfig.N_EXPLOSION.get()) : 0;
        if (kind == NoiseEvents.Kind.GUNFIRE) {
            double g = switch (id) {
                case "nachzehrer" -> AiConfig.NZ_GUN.get();                                   // 나흐체러: 총성 32 (동굴 울림)
                case "infected_creeper" -> AiConfig.CR_GUN.get();
                case "infected_golem" -> AiConfig.GO_GUN.get();
                case "brood_maggot" -> AiConfig.BM_GUN.get();
                default -> -1;
            };
            if (g >= 0) return g / Math.max(1.0, AiConfig.N_GUN.get());
        }
        return kind == NoiseEvents.Kind.STEP && m instanceof HeadlessEntity ? AiConfig.HL_STEP_MUL.get() : 1.0;
    }

    /** 들었을 때 몹별 반응: 머리 없는 감염체는 '들린' 대상을 바로 쫓음 · 기는 감염체 매복은 6칸 안 발소리에 깸 */
    static void heard(Mob m, AiMind d, NoiseEvents.Kind kind, Entity source, Vec3 pos, long now) {
        if (m instanceof InfectedCrawlerEntity c && c.ambushing() && pos.distanceTo(m.position()) <= AiConfig.C_WAKE.get()) c.wake();
        if (m instanceof HeadlessEntity && source instanceof LivingEntity le && InfectedHumanEntity.isPrey(le) && le != m) {
            if (m.getTarget() == le) { d.heardAt = now; d.heardPos = le.position(); return; }
            if (m.getTarget() == null && m.distanceTo(le) <= AiConfig.HL_FOLLOW.get()) {
                d.heardAt = now; d.heardPos = le.position();
                d.pendingReason = "소리 쪽으로 몸을 돌림";
                EncroachAi.forceTarget(m, le);
            }
        }
    }

    /** 위협 점수 보정: 머리 없는 감염체에 붙잡힌 대상 +10 (같이 몰려옴) */
    static double threatBonus(Mob m, LivingEntity t, long now) {
        return t.getPersistentData().getLong("encroach_held_until") > now ? AiConfig.HL_HELD_THREAT.get() : 0;
    }

    /** 몹 틱 (공통 틀 뒤) */
    static void tick(Mob m, AiMind d, long now) {
        String id = EncroachAi.id(m);
        LivingEntity t = m.getTarget();
        if (m instanceof CorpseGluttonEntity g && t == null && !g.isEating() && (m.tickCount + m.getId()) % 20 == 0) gluttonSmell(g, d);
        if (m instanceof HeadlessEntity h) {
            if (t != null) {
                if (d.heardAt == 0) { d.heardAt = now; d.heardPos = t.position(); }             // 맞아서 생긴 대상: 그 순간 위치를 앎
                if (m.distanceTo(t) <= AiConfig.HL_VIBRATION.get()) { d.heardAt = now; d.heardPos = t.position(); }   // 1.5칸 안: 진동으로 항상 감지 (Q-016)
                else if (d.heardAt > 0 && now - d.heardAt > AiConfig.HL_LOSE.get() && h.getPounce() == 0 && m.getLastHurtByMob() != t) {
                    d.pendingReason = "소리 끊김 — 위치 잃음";
                    m.setTarget(null);                                                         // 마지막 들린 자리에서 두리번 (SEARCH 6초)
                } else if (d.heardPos != null && !m.getSensing().hasLineOfSight(t)) {
                    m.getNavigation().moveTo(d.heardPos.x, d.heardPos.y, d.heardPos.z, 1.2);   // 마지막 '들린' 위치로
                }
                if (h.getPounce() == 3) t.getPersistentData().putLong("encroach_held_until", now + 10);
            } else d.heardAt = 0;
        }
        if (id.equals("infected_human") && (m.tickCount + m.getId()) % 10 == 0 && EncroachAi.st() >= com.example.encroach.TsuchikorobiConfig.SPAWN_PHASE.get()) {
            List<InfectedHumanEntity> near = m.level().getEntitiesOfClass(InfectedHumanEntity.class, m.getBoundingBox().inflate(AiConfig.H_MERGE_RADIUS.get()),
                    x -> x.isAlive() && EncroachAi.id(x).equals("infected_human"));
            if (near.size() >= AiConfig.H_MERGE_MOBS.get()) {                                  // 츠치코로비 합체 후보: 서로 가까이 붙으려는 약한 힘
                Vec3 c = Vec3.ZERO;
                for (InfectedHumanEntity x : near) c = c.add(x.position());
                c = c.scale(1.0 / near.size());
                Vec3 to = c.subtract(m.position()).multiply(1, 0, 1);
                if (to.lengthSqr() > 0.04) m.setDeltaMovement(m.getDeltaMovement().add(to.normalize().scale(AiConfig.H_MERGE_PULL.get())));
            }
        }
    }

    /** 지키닌키 냄새 (벽 통과, 비 ×0.7): ① 피 흘리는 대상(체력 50% 이하) ② 다친 동족 — 대상이 없을 때 그쪽으로 기어감 (SNIFF) */
    static void gluttonSmell(CorpseGluttonEntity g, AiMind d) {
        if (g.sniffing()) return;
        double R = AiConfig.GL_SMELL.get() * (g.level().isRainingAt(g.blockPosition()) ? AiConfig.GL_RAIN.get() : 1.0);
        if (R <= 0) return;
        double hp = AiConfig.GL_SMELL_LOWHP.get();
        LivingEntity best = null; double bd = R * R;
        for (LivingEntity e : g.level().getEntitiesOfClass(LivingEntity.class, g.getBoundingBox().inflate(R),
                x -> x.isAlive() && x.getHealth() <= x.getMaxHealth() * hp && InfectedHumanEntity.isPrey(x))) {
            if (e instanceof net.minecraft.world.entity.player.Player p && (p.isCreative() || p.isSpectator())) continue;
            double dd = e.distanceToSqr(g);
            if (dd < bd) { bd = dd; best = e; }
        }
        if (best != null) { g.smellAt(best.position(), 60, "피 냄새"); return; }
        for (Mob e : g.level().getEntitiesOfClass(Mob.class, g.getBoundingBox().inflate(R),
                x -> x != g && x.isAlive() && EncroachAi.infected(x) && x.getHealth() <= x.getMaxHealth() * hp && x.getLastHurtByMob() != null)) {
            double dd = e.distanceToSqr(g);
            if (dd < bd) { bd = dd; best = e; }
        }
        if (best != null) g.smellAt(best.position(), 60, "다친 동족");
    }
}
