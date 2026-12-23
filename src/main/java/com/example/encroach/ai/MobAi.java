package com.example.encroach.ai;

import com.example.encroach.AiConfig;
import com.example.encroach.core.NoiseEvents;
import com.example.encroach.entity.infected.HeadlessEntity;
import com.example.encroach.entity.infected.InfectedCrawlerEntity;
import com.example.encroach.entity.infected.InfectedHumanEntity;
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
    static int memorySeconds(Mob m) { return AiConfig.MEMORY_SECONDS.get(); }
    static boolean ownGiveup(Mob m) { return false; }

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
    }
}
