package com.example.encroach.core;

import com.example.encroach.EncroachConfig;
import com.example.encroach.ai.EncroachAi;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.entity.infected.CommanderEntity;
import com.example.encroach.entity.infected.MutantEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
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
 * ② 주기 정리: 60초마다 한 차원의 감염체가 80 을 넘으면 초과분을 플레이어에게서 먼 것부터 바로 삭제.
 *    보호: 이름표 · 보스(지휘체 포함) · 교전 중(대상 있음) · 영속(스폰 알 · 명령 소환 · 세이프룸 등).
 *    (이벤트/호드/스폰알 스폰은 막지 않음 — 자연 스폰만.)
 */
public final class MobCull {
    private MobCull() {}

    public static void init() {
        NeoForge.EVENT_BUS.addListener(MobCull::onFinalizeSpawn);
        NeoForge.EVENT_BUS.addListener(MobCull::onServerTick);
    }

    /** 수 조절 대상인 '감염체'인가 — 태그 감염체 + 태그에 없는 신규 전투 감염체. */
    static boolean isInfected(Entity e) {
        if (EncroachAi.infected(e)) return true;
        EntityType<?> t = e.getType();
        return t == ModEntities.INFECTED_WOLF.get() || t == ModEntities.INFECTED_HORSE.get()
                || t == ModEntities.INFECTED_VILLAGER.get() || t == ModEntities.SOLDIER_ZOMBIE.get()
                || t == ModEntities.HAZMAT_ZOMBIE.get();
    }

    /** 정리에서 보호할 몹. */
    static boolean protectedMob(Mob m) {
        return m.hasCustomName() || m.isPersistenceRequired() || m.getTarget() != null
                || EncroachAi.boss(m) || m instanceof CommanderEntity || m instanceof MutantEntity;
    }

    // ── ① 스폰 막기 ──
    static void onFinalizeSpawn(FinalizeSpawnEvent e) {
        if (!EncroachConfig.MC_ENABLED.get() || !EncroachConfig.MC_SPAWN_BLOCK.get()) return;
        Mob m = e.getEntity();
        if (!isInfected(m)) return;
        MobSpawnType t = e.getSpawnType();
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

    static double minDistSqr(Mob m, List<ServerPlayer> ps) {
        double best = Double.MAX_VALUE;
        for (ServerPlayer p : ps) { double d = m.distanceToSqr(p); if (d < best) best = d; }
        return best;
    }
}
