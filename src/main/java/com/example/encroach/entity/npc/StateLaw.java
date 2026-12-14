package com.example.encroach.entity.npc;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 국가 세력의 '법': 플레이어와는 기본 중립.
 * - 경찰·방역군을 공격하면 공격받은 그 분대만 적대가 되고 플레이어는 '수배'됨.
 * - 수배된 플레이어를 순찰 중이던 다른 분대가 발견하면 그 분대도 적대로 바뀜.
 * - 시민을 공격하는 장면을 본 분대는 바로 적대, 주변 분대는 신고를 받고 그쪽으로 이동.
 * - 3분 동안 아무 분대에도 안 보이면 수배·적대가 풀림.
 */
public final class StateLaw {
    private static final Map<UUID, Long> WANTED = new HashMap<>();
    private StateLaw() {}

    public static boolean wanted(Player p, long now) {
        if (com.example.encroach.rep.Reputation.hostile(p)) return true;            // 평판 '적대'(−60 이하): 늘 수배와 같음 (12/10 · 77)
        Long t = WANTED.get(p.getUUID());
        if (t == null) return false;
        if (now - t > PmcSquad.HOSTILE_TICKS) { WANTED.remove(p.getUUID()); return false; }
        return true;
    }

    /** 방역 봉쇄선 검문 (12/11): 도주 · 검사 거부 · 감염자 · 무단 통과 → 수배 */
    public static void flag(Player p, long now) { if (!p.isCreative() && !p.isSpectator()) WANTED.put(p.getUUID(), now); }

    static void refresh(Player p, long now) { if (WANTED.containsKey(p.getUUID())) WANTED.put(p.getUUID(), now); }

    /** 경찰·방역군이 플레이어에게 맞음 */
    static void assault(PmcEntity victim, Player p) {
        if (p.isCreative() || p.isSpectator()) return;
        long now = victim.level().getGameTime();
        WANTED.put(p.getUUID(), now);
        if (p instanceof net.minecraft.server.level.ServerPlayer sp) com.example.encroach.rep.Reputation.add(sp, -10, "assault:" + victim.getId(), 400);   // 평판 −10
        PmcSquad sq = victim.squad();
        if (sq != null) sq.markHostile(p, now, "warn");
    }

    /** 시민이 플레이어에게 맞거나 죽음: 본 분대는 적대, 64칸 안 다른 분대는 신고를 받고 출동 */
    static void crime(LivingEntity victim, Player p, boolean killed) {
        if (p.isCreative() || p.isSpectator() || !(victim.level() instanceof ServerLevel sl)) return;
        long now = sl.getGameTime();
        WANTED.put(p.getUUID(), now);
        if (p instanceof net.minecraft.server.level.ServerPlayer sp)                 // 평판: 때림 −5 · 죽임 −20 (같은 대상은 20초에 한 번)
            com.example.encroach.rep.Reputation.add(sp, killed ? -20 : -5, (killed ? "kill:" : "crime:") + victim.getId(), killed ? 1 : 400);
        for (PmcSquad sq : PmcSquad.all()) {
            if (sq.faction() != PmcEntity.Faction.STATE) continue;
            PmcEntity l = sq.leader();
            if (l == null || l.level() != sl) continue;
            boolean witness = false;
            for (PmcEntity m : sq.members)
                if (m.isAlive() && (m.notices(p, 32) || m.notices(victim, 32))) { witness = true; break; }   // 앞을 보고 있어야 목격 (12/11)
            if (witness) sq.markHostile(p, now, killed ? "warn" : "suspect");
            else if (l.distanceTo(victim) < 64) { sq.sendTo(victim.blockPosition(), now); l.radio("moving"); }
        }
    }
}
