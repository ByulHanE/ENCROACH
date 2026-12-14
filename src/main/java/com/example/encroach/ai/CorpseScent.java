package com.example.encroach.ai;

import com.example.encroach.AiConfig;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.entity.infected.CorpseEntity;
import com.example.encroach.entity.infected.land.CorpseGluttonEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Q-021 전투 뒤 시체 냄새 — 16칸 안에 시체 5구 이상이 1분 넘게 쌓여 있으면 그 자리에 강한 냄새 사건
 * (반경 64칸 + 기준을 넘는 1구당 8칸, 최대 96, 벽 통과, 비 ×0.7). 반경 안 지키닌키가 성장 단계 상관없이 모두 그쪽으로 몰려옴 (SNIFF).
 * 시체를 치우거나(태우기 · 묻기 · 먹힘) 5구 아래로 줄면 사건이 멈춤. 2초(40틱)마다 검사.
 */
public final class CorpseScent {
    private CorpseScent() {}

    static final class Site { Vec3 c; long since; int n; boolean seen; }
    static final Map<ServerLevel, List<Site>> SITES = new HashMap<>();

    static void serverTick(MinecraftServer server, long now) {
        if (now % 40 != 0 || !AiConfig.GL_BATTLE_SMELL.get()) return;
        for (ServerLevel l : server.getAllLevels()) tick(l, now);
    }

    static void tick(ServerLevel l, long now) {
        int need = AiConfig.GL_BS_COUNT.get();
        double R = AiConfig.GL_BS_CLUSTER.get();
        List<CorpseEntity> all = new ArrayList<>(l.getEntities(ModEntities.CORPSE.get(), c -> c.isAlive() && !c.isBones() && !c.isBursting()));
        List<Site> sites = SITES.computeIfAbsent(l, k -> new ArrayList<>());
        if (all.size() < need) { sites.clear(); return; }
        for (Site s : sites) s.seen = false;
        boolean[] used = new boolean[all.size()];
        for (int i = 0; i < all.size(); i++) {
            if (used[i]) continue;
            CorpseEntity a = all.get(i);
            List<Integer> grp = new ArrayList<>();
            for (int j = 0; j < all.size(); j++) if (!used[j] && all.get(j).distanceToSqr(a) <= R * R) grp.add(j);
            if (grp.size() < need) continue;
            Vec3 c = Vec3.ZERO;
            for (int j : grp) { used[j] = true; c = c.add(all.get(j).position()); }
            c = c.scale(1.0 / grp.size());
            Site hit = null;
            for (Site s : sites) if (!s.seen && s.c.distanceToSqr(c) <= 8 * 8) { hit = s; break; }
            if (hit == null) { hit = new Site(); hit.since = now; sites.add(hit); }
            hit.c = c; hit.n = grp.size(); hit.seen = true;
        }
        sites.removeIf(s -> !s.seen);                                                       // 치웠거나 5구 아래로 줄어듦 → 사건 멈춤
        int age = AiConfig.GL_BS_TICKS.get();
        for (Site s : sites) {
            if (now - s.since < age) continue;
            double rad = Math.min(AiConfig.GL_BS_MAX.get(), AiConfig.GL_BS_RADIUS.get() + AiConfig.GL_BS_PER.get() * (s.n - need));
            if (l.isRainingAt(net.minecraft.core.BlockPos.containing(s.c))) rad *= AiConfig.GL_RAIN.get();
            final double rr = rad;
            for (CorpseGluttonEntity g : l.getEntitiesOfClass(CorpseGluttonEntity.class, new net.minecraft.world.phys.AABB(s.c, s.c).inflate(rr),
                    g -> g.isAlive() && g.getTarget() == null && !g.isEating() && g.position().distanceToSqr(s.c) <= rr * rr))
                g.smellAt(s.c, 120, "전투 뒤 시체 " + s.n + "구");
        }
    }

    /** 디버그 · 명령어용: 지금 냄새를 내는 자리 수 */
    public static int active(ServerLevel l) {
        List<Site> s = SITES.get(l);
        if (s == null) return 0;
        long now = l.getGameTime(); int n = 0;
        for (Site x : s) if (now - x.since >= AiConfig.GL_BS_TICKS.get()) n++;
        return n;
    }
}
