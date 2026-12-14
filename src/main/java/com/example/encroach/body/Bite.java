package com.example.encroach.body;

import com.example.encroach.core.EncroachEvents;
import com.example.encroach.network.BitePayloads;
import com.example.encroach.quarantine.QuarantineConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 물린 상처 · 교상 (12/11, 방역 봉쇄선 검문의 단서). 감염체의 '물기' 근접 공격(설정 biters 목록 · 확률)에 맞은 플레이어 부위에 남음.
 * 단계: 1 생상처(빨갛게 피 맺힘) → 2 딱지(검붉음) → 3 흉터(옅은 자국) → 사라짐. 붕대(가벼운 출혈 치료 아이템)를 감으면 빨리 낫고 붕대가 상처를 덮음.
 * 다시 물리면 그 부위는 생상처부터 다시. 몸에 그리는 건 client.BiteLayer (그 부위 장비 칸이 비어 있을 때만 보임 — 검문소도 같은 기준).
 * 묶음 값(packed): 부위마다 3비트 = 단계(0~3) | 붕대(4).
 */
public final class Bite {
    private Bite() {}
    public static final int NONE = 0, FRESH = 1, SCAB = 2, SCAR = 3;

    // ---------------------------------------------------------------- 무는 몹
    private static List<? extends String> lastList; private static Map<String, Double> table = Map.of();
    static Map<String, Double> table() {
        List<? extends String> l = QuarantineConfig.BITERS.get();
        if (l != lastList) {
            Map<String, Double> m = new HashMap<>();
            for (String s : l) {
                int i = s.indexOf('=');
                if (i <= 0) continue;
                try { m.put(s.substring(0, i).trim(), Double.parseDouble(s.substring(i + 1).trim())); } catch (NumberFormatException ignored) {}
            }
            lastList = l; table = m;
        }
        return table;
    }
    /** 이 근접 공격이 물기인가 (감염체 · 목록 확률) */
    public static boolean rolls(Entity attacker, LivingEntity victim) {
        if (!QuarantineConfig.BITE_ON.get() || attacker == null || !EncroachEvents.isInfected(attacker)) return false;
        Double c = table().get(BuiltInRegistries.ENTITY_TYPE.getKey(attacker.getType()).toString());
        return c != null && victim.getRandom().nextDouble() < c;
    }

    // ---------------------------------------------------------------- 상태
    public static void record(BodyState s, BodyPart p) {
        int i = p.ordinal();
        s.biteMask |= p.bit(); s.bandaged &= ~p.bit(); s.biteAge[i] = 0;
        if (QuarantineConfig.BLEED.get() && !s.has(s.heavyBleed, p)) s.lightBleed |= p.bit();
        s.dirty = true;
    }
    public static int stage(BodyState s, BodyPart p) {
        if (!s.has(s.biteMask, p)) return NONE;
        int a = s.biteAge[p.ordinal()], f = QuarantineConfig.FRESH.get(), sc = QuarantineConfig.SCAB.get();
        return a < f ? FRESH : a < f + sc ? SCAB : SCAR;
    }
    public static boolean bandaged(BodyState s, BodyPart p) { return s.has(s.bandaged, p) && stage(s, p) != NONE; }
    /** 붕대로 덮을 수 있는가 (흉터가 되기 전, 아직 안 감음) */
    public static boolean coverable(BodyState s, BodyPart p) { int st = stage(s, p); return (st == FRESH || st == SCAB) && !s.has(s.bandaged, p); }
    public static void bandage(BodyState s, BodyPart p) { if (coverable(s, p)) { s.bandaged |= p.bit(); s.dirty = true; } }

    /** 1초마다 (플레이어 틱): 나이 먹이기 · 흉터가 되면 붕대 풀림 · 다 나으면 지움 */
    public static void tick(BodyState s) {
        if (s.biteMask == 0) return;
        int end = QuarantineConfig.FRESH.get() + QuarantineConfig.SCAB.get() + QuarantineConfig.SCAR.get();
        for (BodyPart p : BodyPart.ALL) {
            if (!s.has(s.biteMask, p)) continue;
            int i = p.ordinal(), before = stage(s, p);
            double mul = s.has(s.bandaged, p) ? QuarantineConfig.BANDAGE_MUL.get() : 1;
            s.biteAge[i] = (int) Math.min(Integer.MAX_VALUE - 100, s.biteAge[i] + Math.round(20 * mul));
            int after = stage(s, p);
            if (after == SCAR && s.has(s.bandaged, p)) s.bandaged &= ~p.bit();
            if (s.biteAge[i] >= end) { s.biteMask &= ~p.bit(); s.bandaged &= ~p.bit(); s.biteAge[i] = 0; after = NONE; }
            if (after != before) s.dirty = true;
        }
    }

    public static int packed(BodyState s) {
        int v = 0;
        for (BodyPart p : BodyPart.ALL) {
            int st = stage(s, p);
            if (st == NONE) continue;
            v |= (st | (bandaged(s, p) ? 4 : 0)) << (p.ordinal() * 3);
        }
        return v;
    }
    /** 부위마다 다음 단계까지 남은 틱 (붕대면 빠르기 반영, 없으면 0) — 상세 창 설명용 */
    public static int[] nextLeft(BodyState s) {
        int[] out = new int[BodyPart.N];
        int f = QuarantineConfig.FRESH.get(), sc = QuarantineConfig.SCAB.get(), end = f + sc + QuarantineConfig.SCAR.get();
        for (BodyPart p : BodyPart.ALL) {
            int st = stage(s, p);
            if (st == NONE) continue;
            int a = s.biteAge[p.ordinal()], goal = st == FRESH ? f : st == SCAB ? f + sc : end;
            double mul = s.has(s.bandaged, p) ? QuarantineConfig.BANDAGE_MUL.get() : 1;
            out[p.ordinal()] = (int) Math.ceil((goal - a) / mul);
        }
        return out;
    }
    public static int stageOf(int packed, int part) { return (packed >> (part * 3)) & 3; }
    public static boolean bandOf(int packed, int part) { return ((packed >> (part * 3)) & 4) != 0; }

    // ---------------------------------------------------------------- 보이는가 (장비 칸)
    public static EquipmentSlot cover(BodyPart p) {
        return switch (p) {
            case HEAD -> EquipmentSlot.HEAD;
            case LEFT_LEG, RIGHT_LEG -> EquipmentSlot.LEGS;
            default -> EquipmentSlot.CHEST;
        };
    }
    public static boolean covered(LivingEntity e, BodyPart p) { return !e.getItemBySlot(cover(p)).isEmpty(); }

    /** 검문소가 보는 것: 드러난 부위 중 가장 나쁜 상처 — 생상처 > 붕대 > 딱지 > 흉터 (반환: FRESH · SCAB(붕대 포함) · SCAR · NONE) */
    public static int visibleWorst(Player pl) {
        if (!Body.tracked(pl)) return NONE;
        BodyState s = Body.state(pl);
        int worst = NONE;
        for (BodyPart p : BodyPart.ALL) {
            if (covered(pl, p)) continue;
            int st = stage(s, p);
            if (st == NONE) continue;
            int sev = bandaged(s, p) ? SCAB : st;
            if (worst == NONE || sev < worst) worst = sev;
        }
        return worst;
    }

    // ---------------------------------------------------------------- 남들에게 보내기
    /** 바뀌었으면 이 플레이어를 보는 모든 사람(본인 포함)에게 */
    public static void broadcast(ServerPlayer p, BodyState s, boolean force) {
        int v = packed(s);
        if (!force && v == s.bitePackSent) return;
        s.bitePackSent = v;
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, new BitePayloads.Sync(p.getId(), v));
    }
    /** 새로 보이기 시작한 플레이어의 상처를 보는 사람에게 */
    public static void sendTo(ServerPlayer viewer, ServerPlayer target) {
        if (!Body.tracked(target)) return;
        PacketDistributor.sendToPlayer(viewer, new BitePayloads.Sync(target.getId(), packed(Body.state(target))));
    }
}
