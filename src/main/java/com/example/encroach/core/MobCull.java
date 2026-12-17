package com.example.encroach.core;

import com.example.encroach.EncroachConfig;
import com.example.encroach.ai.EncroachAi;
import com.example.encroach.entity.infected.CommanderEntity;
import com.example.encroach.entity.infected.MutantEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * 감염체 수 조절 (프레임 저하 대응 · 최적화 제안 A).
 * ① 스폰 막기: 주변 감염체가 (기본 40 + 플레이어당 5) 보다 많으면 새 자연 스폰을 건너뜀.
 * ② 주기 정리: 60초마다 한 차원의 '정리 대상' 감염체가 80 을 넘으면 초과분을 플레이어에게서 먼 것부터 바로 삭제.
 * 정리 대상 = INFECTED 태그 감염체 중, 아래 보호를 받지 않는 것:
 *   이름표 · 보스(지휘체 포함) · 변이체(고정 스포너) · 교전 중(대상 있음) · 영속 몹 · 수동 소환(스폰 알 · /summon · 디스펜서 · 양동이).
 * 수동 소환은 생성 시점에 생성 이유를 몹 NBT 에 기록해 두고 그 값으로 보호한다(바닐라는 스폰 알에 영속 플래그를 안 붙이므로).
 * (이벤트/호드/구조물 스폰은 막지 않음 — 자연 스폰만.)
 */
public final class MobCull {
    private MobCull() {}
    private static final String KEEP = "EncroachCullKeep";   // 수동 소환 보호 표시(몹 NBT)

    public static void init() {
        NeoForge.EVENT_BUS.addListener(MobCull::onFinalizeSpawn);
        NeoForge.EVENT_BUS.addListener(MobCull::onServerTick);
    }

    /** 수 조절 대상인 '감염체'인가 — INFECTED 태그로 판별(새 몹도 태그에 넣으면 자동 포함). */
    static boolean isInfected(Entity e) { return EncroachAi.infected(e); }

    /** 정리에서 보호할 몹. */
    static boolean protectedMob(Mob m) {
        return m.hasCustomName() || m.isPersistenceRequired() || m.getTarget() != null
                || EncroachAi.boss(m) || m instanceof CommanderEntity || m instanceof MutantEntity
                || m.getPersistentData().getBoolean(KEEP);
    }

    private static boolean manualSpawn(MobSpawnType t) {
        return t == MobSpawnType.SPAWN_EGG || t == MobSpawnType.COMMAND
                || t == MobSpawnType.DISPENSER || t == MobSpawnType.BUCKET;
    }

    // ── ① 스폰 막기 + 수동 소환 보호 기록 ──
    static void onFinalizeSpawn(FinalizeSpawnEvent e) {
        if (!EncroachConfig.MC_ENABLED.get()) return;
        Mob m = e.getEntity();
        if (!isInfected(m)) return;
        MobSpawnType t = e.getSpawnType();
        if (manualSpawn(t)) {                                 // 스폰 알 · /summon 등 → 생성 이유 기록(정리에서 보호)
            m.getPersistentData().putBoolean(KEEP, true);
            return;
        }
        if (!EncroachConfig.MC_SPAWN_BLOCK.get()) return;
        if (t != MobSpawnType.NATURAL && t != MobSpawnType.CHUNK_GENERATION
                && t != MobSpawnType.SPAWNER && t != MobSpawnType.REINFORCEMENT) return;   // 자연 스폰만
        if (!(e.getLevel() instanceof ServerLevel sl)) return;
        int radius = EncroachConfig.MC_CHECK_RADIUS.get();
        AABB box = m.getBoundingBox().inflate(radius);
        int players = Math.max(1, sl.getEntitiesOfClass(Player.class, box).size());
        int cap = EncroachConfig.MC_CAP_BASE.get() + EncroachConfig.MC_CAP_PER_PLAYER.get() * players;
        int near = sl.getEntitiesOfClass(Mob.class, box, MobCull::isInfected).size();
        if (near >= cap) e.setSpawnCancelled(true);
    }

    // ── ② 주기 정리 ──
    private static int tick = 0;
    static void onServerTick(ServerTickEvent.Post e) {
        if (!EncroachConfig.MC_ENABLED.get() || !EncroachConfig.MC_CLEANUP.get()) return;
        if (++tick < EncroachConfig.MC_INTERVAL.get()) return;
        tick = 0;
        int cap = EncroachConfig.MC_WORLD_CAP.get();
        for (ServerLevel sl : e.getServer().getAllLevels()) cleanup(sl, cap);
    }

    static void cleanup(ServerLevel sl, int cap) {
        List<ServerPlayer> players = sl.players();
        if (players.isEmpty()) return;
        List<Mob> list = new ArrayList<>();
        for (Entity en : sl.getAllEntities())
            if (en instanceof Mob mob && isInfected(mob) && !protectedMob(mob)) list.add(mob);
        if (list.size() <= cap) return;
        list.sort((a, b) -> Double.compare(minDistSqr(b, players), minDistSqr(a, players)));   // 먼 것 먼저
        int remove = list.size() - cap;
        for (int i = 0; i < remove; i++) list.get(i).discard();
    }

    /** 몹에게서 가장 가까운 플레이어까지의 거리² (멀티플레이: 특정 1명이 아니라 '가장 가까운' 플레이어 기준). */
    static double minDistSqr(Mob m, List<ServerPlayer> ps) {
        double best = Double.MAX_VALUE;
        for (ServerPlayer p : ps) { double d = m.distanceToSqr(p); if (d < best) best = d; }
        return best;
    }
}
