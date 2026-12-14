package com.example.encroach.entity.npc;

import com.example.encroach.EncroachMod;
import com.example.encroach.core.EncroachData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 갱단 5 '비질리아' 밤의 매복 무리 (12/12 AI 단계) — Gang.Brain 이 부름. 기획표: tools/mobdocs/gangs/비질리아_기획표.md 3 · 5장.
 *  잠복(PROWL): 밤에 무리 지어 천천히 돌아다님 → 플레이어를 보면(24칸) 무리 전체가 그 자리에 엎드림(HIDE, 자세 prone · 낮은 몸통).
 *  기습: 엎드린 무리 쪽으로 6칸 안에 오면 가장 가까운 2~3명이 튀어 일어나(RISE) 아주 빠르게 달려들어 칼로 찌름(LUNGE). 나머지는 그대로 엎드림.
 *  경계 태세(ALERT): 누구 하나라도 맞음 · 근처 4칸 탄착 · 2초 넘게 총구에 겨눠짐 · 엎드린 신도 곁에서 웅크려 다가옴 · 기습한 신도가 절반 넘게 다침
 *    → 무리 전체가 총을 꺼냄(DRAW) · 탐지 96칸(벽 너머라도 소리 쪽으로) · 끝까지 추격(죽거나 160칸 넘게 벌어질 때까지) ·
 *      곧장 오지 않고 둘레 12~20칸을 좌우로 나눠 돌아서(slink) 옆 · 뒤에서 나타나 견착 사격(aim) · 안 보이면 마지막 본 곳을 둘러싸듯 좁혀 옴.
 *  보스가 먼저 쓰러지면: 신도들은 3초 무너짐(COLLAPSE) → 광신 (숨지 않고 더 빠르게 달려듦).
 *  보스 혼자 남으면: 몇 걸음 다가가 마지막 말 → 폭약을 발밑에 내리꽂고(SELFDESTRUCT) → 폭발 (블록은 안 부숨) · 시체도 안 남음.
 *  새벽(23000~)이 되면 경계 태세가 아닌 무리는 흩어져 사라짐.
 *  공통: 매우 빠름(이동 0.42) · 발소리 · 착지 소리 없음 · 보스만 말함(PmcEntity) · 강한 탄 ×1.8 + 방탄 절반만 인정(TaczCompat · GangArmorHit) · 숨긴 방탄 75 / 80%.
 */
public final class Vigil {
    private Vigil() {}

    static final int PROWL = 0, HIDE = 1, ALERT = 2;
    /** 신도마다 하는 일 (Gang.Brain.vgMode) */
    static final int M_NONE = 0, M_AMBUSH = 1;
    static final double SPOT = 24, AMBUSH = 6, ALERT_RANGE = 96, GIVE_UP = 160;
    static final String[] MELEE = {"box_cutter", "sashimi", "machete", "claw_hammer"};   // 커터칼 · 사시미 · 마체테 · 장도리
    static final int CANDLE_BIT = 4;                                                    // VigiliaLook 큰 초 (총을 꺼내면 숨김)

    /** 무리 하나의 상태 (분대 id 마다) */
    static final class Cult {
        int phase = PROWL;
        Player prey;
        Vec3 last; long lastSeen;
        long aimedSince = -1;
        boolean bossSeen, bossDown, finale, retire;
        long collapseUntil, zealSince = -1, retireAt;
        long bornTod = -1;                                                              // 처음 본 시각 (밤에 나온 무리만 새벽에 사라짐 — 시험 명령으로 낮에 부른 무리는 남음)
        long tick;
    }
    static final Map<UUID, Cult> CULTS = new HashMap<>();
    static Cult cult(PmcSquad sq) { return CULTS.computeIfAbsent(sq.id, k -> new Cult()); }

    // ================================================================ 등장: 밤에 매복 무리
    /** 1분마다: 잠식 2단계부터, 밤(13000~22000)에 플레이어 40~64칸 밖에 한 무리. 근처(128칸)에 이미 있으면 안 만듦 */
    public static void tick(MinecraftServer server) {
        if (server.getTickCount() % 1200 != 450) return;
        CULTS.keySet().removeIf(id -> PmcSquad.get(id) == null);                         // 없어진 무리 상태 치움
        if (!GangConfig.ON.get()) return;
        ServerLevel l = server.overworld();
        if (EncroachData.get(server).phase() < 2) return;
        long tod = l.getDayTime() % 24000;
        if (tod < 13000 || tod > 22000) return;
        for (ServerPlayer p : l.players()) {
            if (p.isSpectator() || p.isCreative()) continue;
            if (!l.getEntitiesOfClass(PmcEntity.class, p.getBoundingBox().inflate(128, 64, 128), PmcEntity::vigil).isEmpty()) continue;
            if (l.random.nextDouble() >= 0.12) continue;
            BlockPos at = null;
            for (int k = 0; k < 10 && at == null; k++) {
                double a = l.random.nextDouble() * Math.PI * 2, r = 40 + l.random.nextDouble() * 24;
                at = PmcSpawns.surface(l, p.getX() + Math.cos(a) * r, p.getZ() + Math.sin(a) * r);
            }
            if (at != null) Gang.spawnVigil(l, at, l.random);
        }
    }

    /** 무기: 신도마다 커터칼 · 사시미 · 마체테 · 장도리 중 하나 (총은 경계 태세에서 꺼냄) · 보스는 맨손 + 큰 초 */
    static void equip(PmcEntity m) {
        m.meleeId = m.role == PmcEntity.Role.VIGIL_PRIEST ? null : MELEE[m.getRandom().nextInt(MELEE.length)];
    }

    // ================================================================ 판단 (Gang.Brain.tick 에서 매 틱)
    static boolean control(Gang.Brain b, PmcEntity m, long now) {
        if (!(m.level() instanceof ServerLevel sl)) return false;
        com.example.encroach.vigil.VigilMod.Post po = com.example.encroach.vigil.VigilMod.post(m);
        if (po != null && shelterCrew(b, m, sl, po, now)) return true;                   // 쉼터 신도 (쉼터 방송)
        PmcSquad sq = m.squad();
        if (sq == null) return false;
        Cult c = cult(sq);
        if (c.tick != now) { c.tick = now; think(sl, sq, c, now); }
        if (c.retire) { retire(b, m, c, now); return true; }
        // 보스: 혼자 남음 → 폭사
        if (m.role == PmcEntity.Role.VIGIL_PRIEST && c.finale) { finale(b, m, c, now); return true; }
        // 신도: 보스가 쓰러진 뒤 3초 무너짐
        if (m.role != PmcEntity.Role.VIGIL_PRIEST && now < c.collapseUntil) {
            m.getNavigation().stop(); m.setGangPose(0); m.setAimFlag(false);
            if (m.action() != PmcAction.GANG_VIGIL_COLLAPSE) m.setAction(PmcAction.GANG_VIGIL_COLLAPSE);
            return true;
        }
        if (m.action() == PmcAction.GANG_VIGIL_COLLAPSE) m.setAction(PmcAction.NONE);
        boolean zeal = c.zealSince >= 0;
        // 플레이어가 아닌 것(감염체 · 다른 세력)에게 맞으면 그것부터 처리
        LivingEntity hb = m.getLastHurtByMob();
        if (hb != null && hb.isAlive() && !(hb instanceof Player) && m.tickCount - m.getLastHurtByMobTimestamp() < 100 && m.enemyOf(hb)) {
            b.target = hb; m.setTarget(hb);
            if (b.vgGun) b.fightGun(sq, hb, m.distanceTo(hb), m.sees(hb)); else b.fightMelee(hb, m.distanceTo(hb), m.sees(hb));
            return true;
        }
        switch (c.phase) {
            case PROWL -> prowl(b, m, sq, now);
            case HIDE -> hide(b, m, sq, c, now, zeal);
            default -> alert(b, m, sq, c, now, zeal);
        }
        return true;
    }

    /** 무리 판단 (한 틱에 한 번): 발견 · 경계 태세 · 보스 · 새벽 */
    static void think(ServerLevel sl, PmcSquad sq, Cult c, long now) {
        List<PmcEntity> ms = new ArrayList<>(sq.members());
        ms.removeIf(x -> !x.isAlive() || x.isRemoved());
        PmcEntity boss = null; int followers = 0;
        for (PmcEntity x : ms) if (x.role == PmcEntity.Role.VIGIL_PRIEST) boss = x; else followers++;
        if (boss != null) c.bossSeen = true;
        if (c.bossSeen && boss == null && !c.bossDown && followers > 0) {                       // 보스가 먼저 쓰러짐 → 무너짐 → 광신
            c.bossDown = true; c.collapseUntil = now + 60; c.zealSince = now + 60;
            if (c.phase != ALERT) toAlert(sq, c, c.prey, now);
        }
        if (boss != null && followers == 0 && (c.phase == ALERT || c.prey != null) && !c.finale) c.finale = true;   // 혼자 남음 → 폭사
        // 새벽: 경계 태세가 아니면 흩어져 사라짐 (밤에 나온 무리만)
        long tod = sl.getDayTime() % 24000;
        if (c.bornTod < 0) c.bornTod = tod;
        boolean nightBorn = c.bornTod >= 13000 && c.bornTod < 23000;
        if (nightBorn && !c.retire && c.phase != ALERT && (tod >= 23000 || tod < 12500)) { c.retire = true; c.retireAt = now; }
        // 잠복 · 엎드림 중 누구든 맞음 → 경계 태세 (안 보이는 데서 쏴도)
        if (c.phase != ALERT) for (PmcEntity x : ms) {
            LivingEntity hb = x.getLastHurtByMob();
            if (hb instanceof Player hp && x.tickCount - x.getLastHurtByMobTimestamp() < 10 && !hp.isCreative() && !hp.isSpectator()) { toAlert(sq, c, hp, now); c.retire = false; return; }
        }
        if (c.phase == ALERT) {
            Player p = c.prey;
            if (p == null || !p.isAlive() || p.isSpectator() || p.isCreative()) { calm(c); return; }
            double near = 1e9; boolean seen = false;
            for (PmcEntity x : ms) { near = Math.min(near, x.distanceTo(p)); if (!seen && x.distanceTo(p) < ALERT_RANGE && x.sees(p)) seen = true; }
            if (near > GIVE_UP) { calm(c); return; }
            if (seen) { c.last = p.position(); c.lastSeen = now; }
            else if (near < ALERT_RANGE && (now - c.lastSeen) % 60 == 0) {                         // 벽 너머: 소리 쪽으로 (몇 칸 어긋나게)
                c.last = p.position().add(sl.random.nextGaussian() * 4, 0, sl.random.nextGaussian() * 4);
            }
            sq.markHostile(p, now, null);
            return;
        }
        // 잠복 · 엎드림: 누구든 24칸 안 플레이어를 알아채면 무리 전체가 엎드림
        if (c.phase == PROWL) {
            for (PmcEntity x : ms) for (Player p : sl.getEntitiesOfClass(Player.class, x.getBoundingBox().inflate(SPOT), pp -> !pp.isCreative() && !pp.isSpectator())) {
                if (x.notices(p, SPOT)) { c.phase = HIDE; c.prey = p; c.last = p.position(); c.lastSeen = now; if (boss != null) boss.voice("vg_hide"); return; }
            }
            return;
        }
        // HIDE: 경계 태세로 바뀌는 때
        Player p = c.prey;
        if (p == null || !p.isAlive() || p.isSpectator() || p.isCreative()) { c.phase = PROWL; c.prey = null; return; }
        for (PmcEntity x : ms) {
            if (x.getHealth() < x.getMaxHealth() * 0.5F) { toAlert(sq, c, p, now); return; }                                          // 크게 다침
            if (x.gangPose() == 5 && p.isShiftKeyDown() && p.distanceTo(x) < 8 && looksAt(p, x, 0.9)) { toAlert(sq, c, p, now); return; }   // 알아채고 웅크려 다가옴
        }
        boolean aimed = false;                                                                  // 2초 넘게 총구에 겨눠짐
        if (EncroachMod.TACZ && com.example.encroach.compat.TaczPmc.isGun(p.getMainHandItem()))
            for (PmcEntity x : ms) if (p.distanceTo(x) < 48 && looksAt(p, x, 0.985)) { aimed = true; break; }
        if (aimed) { if (c.aimedSince < 0) c.aimedSince = now; else if (now - c.aimedSince > 40) { toAlert(sq, c, p, now); return; } }
        else c.aimedSince = -1;
        double near = 1e9; for (PmcEntity x : ms) near = Math.min(near, x.distanceTo(p));
        if (near > 48 && now - c.lastSeen > 600) { c.phase = PROWL; c.prey = null; }             // 멀어지고 30초 → 다시 돌아다님
        else if (near < SPOT) { c.last = p.position(); c.lastSeen = now; }
    }
    static void calm(Cult c) { c.phase = PROWL; c.prey = null; c.aimedSince = -1; }
    static void toAlert(PmcSquad sq, Cult c, Player p, long now) {
        if (p == null) return;
        boolean first = c.phase != ALERT;
        c.phase = ALERT; c.prey = p; c.last = p.position(); c.lastSeen = now;
        sq.markHostile(p, now, null);
        if (first) for (PmcEntity x : sq.members()) if (x.role == PmcEntity.Role.VIGIL_PRIEST && x.isAlive()) x.voice("vg_alert");
    }
    /** 근처 4칸 탄착 (TaczCompat 탄이 블록에 맞을 때) — 쏜 사람이 플레이어면 그 무리를 경계 태세로 */
    public static void onImpact(ServerLevel sl, Vec3 at, net.minecraft.world.entity.Entity shooter) {
        if (!(shooter instanceof Player p)) return;
        for (PmcEntity x : sl.getEntitiesOfClass(PmcEntity.class, new net.minecraft.world.phys.AABB(at, at).inflate(4), PmcEntity::vigil)) {
            PmcSquad sq = x.squad();
            if (sq != null) toAlert(sq, cult(sq), p, sl.getGameTime());
            return;
        }
    }
    /** 이 사람이 저 몸을 똑바로 보고 있는가 (cos 문턱) */
    static boolean looksAt(Player p, LivingEntity x, double cos) {
        Vec3 to = x.position().add(0, x.getBbHeight() * 0.5, 0).subtract(p.getEyePosition());
        return to.lengthSqr() > 1e-4 && p.getViewVector(1.0F).dot(to.normalize()) > cos;
    }

    // ---------------------------------------------------------------- 잠복: 천천히 함께 돌아다님
    static void prowl(Gang.Brain b, PmcEntity m, PmcSquad sq, long now) {
        b.vgMode = M_NONE; b.target = null;
        m.setGangPose(0); m.setAimFlag(false);
        if (--b.repath > 0) return;
        b.repath = 50 + m.getRandom().nextInt(40);
        PmcEntity lead = sq.leader();
        if (lead != null && lead != m) {
            double a = m.slot * 1.7;
            m.getNavigation().moveTo(lead.getX() + Math.cos(a) * 2.5, lead.getY(), lead.getZ() + Math.sin(a) * 2.5, 0.55);
            return;
        }
        if (m.home == null) m.home = m.blockPosition();
        Vec3 g = Vec3.atBottomCenterOf(m.home).add(m.getRandom().nextInt(33) - 16, 0, m.getRandom().nextInt(33) - 16);
        m.getNavigation().moveTo(g.x, g.y, g.z, 0.45);
    }

    // ---------------------------------------------------------------- 엎드림 · 기습
    static void hide(Gang.Brain b, PmcEntity m, PmcSquad sq, Cult c, long now, boolean zeal) {
        Player p = c.prey;
        if (p == null) { prowl(b, m, sq, now); return; }
        double d = m.distanceTo(p);
        if (b.vgMode == M_AMBUSH || zeal) { ambush(b, m, p, d); return; }
        // 엎드려 기다림 (보스는 무릎 꿇고 지켜봄)
        m.getNavigation().stop(); m.setAimFlag(false);
        m.setGangPose(m.role == PmcEntity.Role.VIGIL_PRIEST ? 0 : 5);
        m.getLookControl().setLookAt(p, 10, 10);
        if (m.role == PmcEntity.Role.VIGIL_PRIEST) return;
        // 6칸 안: 가장 가까운 2~3명이 튀어 일어남
        if (d < AMBUSH) {
            int rank = 0, already = 0;
            for (PmcEntity x : sq.members()) {
                if (x == m || !x.isAlive() || x.role == PmcEntity.Role.VIGIL_PRIEST) continue;
                if (x.brain != null && x.brain.vgMode == M_AMBUSH) already++;
                else if (x.distanceTo(p) < d) rank++;
            }
            int limit = 2 + (int) (m.getUUID().getLeastSignificantBits() & 1);
            if (rank + already < limit) { b.vgMode = M_AMBUSH; m.setGangPose(2); m.setAction(PmcAction.GANG_VIGIL_RISE); }
        }
    }
    /** 근접 기습: 아주 빠르게 달려들어 찌름 (LUNGE) */
    static void ambush(Gang.Brain b, PmcEntity m, LivingEntity t, double d) {
        b.target = t; m.setTarget(t); m.setAimFlag(false);
        float[] st = Gang.MELEE.getOrDefault(m.meleeId, new float[]{4.7F, 10, 3.0F});
        double reach = Math.max(2.2, st[2] - 0.5);
        m.setGangPose(d > 4.5 ? 6 : 2);
        m.getLookControl().setLookAt(t, 30, 30);
        if (d > reach - 0.3) { if (--b.repath <= 0) { b.repath = 4; m.getNavigation().moveTo(t, 1.35); } }
        else m.getNavigation().stop();
        if (d <= reach + 0.8 && m.sees(t) && b.atkCd <= 0) {
            b.atkCd = (int) st[1] + 8;
            m.lookAt(t, 60, 30); m.yBodyRot = m.getYRot();
            m.setAction(PmcAction.GANG_VIGIL_LUNGE);
        }
    }

    // ---------------------------------------------------------------- 경계 태세: 총 · 우회 · 포위
    static void alert(Gang.Brain b, PmcEntity m, PmcSquad sq, Cult c, long now, boolean zeal) {
        Player p = c.prey;
        if (p == null) { prowl(b, m, sq, now); return; }
        b.target = p; m.setTarget(p); m.lastTarget = p;
        if (!b.vgGun) {                                                               // 총부터 꺼냄 (칼은 허리에)
            m.getNavigation().stop(); m.setGangPose(0);
            m.getLookControl().setLookAt(p, 30, 30);
            m.setAction(PmcAction.GANG_VIGIL_DRAW);
            return;
        }
        double d = m.distanceTo(p);
        boolean see = m.sees(p);
        Vec3 last = c.last == null ? p.position() : c.last;
        long lost = now - c.lastSeen;
        if (b.vgSide == 0) b.vgSide = (m.slot % 2 == 0) ? 1 : -1;
        // 보이고 사선이 열림 → 멈춰 견착 사격 (한 번에 오래 머물지 않고 다시 돌아 들어감)
        if (see && d < 40 && b.vgShoot > 0) {
            b.vgShoot--;
            m.getNavigation().stop(); m.lookAt(p, 30, 30); m.yBodyRot = m.getYRot();
            m.setGangPose(7); m.setAimFlag(true);
            m.getLookControl().setLookAt(p, 30, 30);
            if (d < 5) m.getMoveControl().strafe(-0.4F, b.vgSide * 0.3F);
            if (m.reloadT <= 0 && m.fireCd <= 0) {
                if (m.burst <= 0) m.burst = 3 + m.getRandom().nextInt(3);
                if (m.fireAt(p, 1.0F) && --m.burst <= 0) m.fireCd = 10 + m.getRandom().nextInt(10);
            }
            if (b.vgShoot == 0) { b.vgFlank = null; b.vgSide = -b.vgSide; }             // 쏘고 나면 반대쪽으로 돌아 들어감
            return;
        }
        m.setAimFlag(false);
        if (see && d < 40 && b.vgFlank == null) { b.vgShoot = 50 + m.getRandom().nextInt(40); return; }
        // 우회: 표적 둘레 12~20칸을 좌우로 돌아 옆 · 뒤 자리로 (안 보인 지 오래면 둘러싸듯 좁혀 옴)
        if (b.vgFlank == null || m.position().distanceToSqr(b.vgFlank) < 4 || --b.repath <= 0) {
            b.repath = 30;
            Vec3 from = m.position().subtract(last).multiply(1, 0, 1);
            double a0 = from.lengthSqr() < 1e-4 ? m.getRandom().nextDouble() * Math.PI * 2 : Math.atan2(from.z, from.x);
            double r = lost > 120 ? Math.max(4, 14 - (lost - 120) / 40.0) : 12 + m.getRandom().nextDouble() * 8;
            double a = a0 + b.vgSide * (lost > 120 ? 0.9 + m.slot * 0.6 : 1.1 + m.getRandom().nextDouble() * 0.6);
            Vec3 g = last.add(Math.cos(a) * r, 0, Math.sin(a) * r);
            BlockPos s = PmcSpawns.surface((ServerLevel) m.level(), g.x, g.z);
            b.vgFlank = s == null ? g : Vec3.atBottomCenterOf(s);
            if (d < 14 && see) b.vgShoot = 40;
        }
        m.setGangPose(6);
        m.getLookControl().setLookAt(last.x, last.y + 1.5, last.z, 20, 20);
        m.getNavigation().moveTo(b.vgFlank.x, b.vgFlank.y, b.vgFlank.z, zeal ? 1.45 : 1.3);
        if (see && d < 30 && m.getRandom().nextFloat() < 0.04F) b.vgShoot = 40 + m.getRandom().nextInt(30);
        if (m.role == PmcEntity.Role.VIGIL_PRIEST && m.getRandom().nextFloat() < 0.004F) m.voice("vg_threat" + (1 + m.getRandom().nextInt(3)));
    }

    // ---------------------------------------------------------------- 보스 폭사
    static void finale(Gang.Brain b, PmcEntity m, Cult c, long now) {
        Player p = c.prey;
        if (b.vgFinaleT == 0) { b.vgFinaleT = 1; m.voice("vg_last"); }
        b.vgFinaleT++;
        m.setAimFlag(false); m.setGangPose(0);
        if (p != null) m.getLookControl().setLookAt(p, 30, 30);
        if (b.vgFinaleT < 50 && p != null && m.distanceTo(p) > 7) {                     // 몇 걸음 다가감
            if (--b.repath <= 0) { b.repath = 10; m.getNavigation().moveTo(p, 0.7); }
            return;
        }
        m.getNavigation().stop();
        if (p != null) { m.lookAt(p, 30, 30); m.yBodyRot = m.getYRot(); }
        m.setAction(PmcAction.GANG_VIGIL_SELFDESTRUCT);
    }

    // ---------------------------------------------------------------- 새벽: 흩어져 사라짐
    static void retire(Gang.Brain b, PmcEntity m, Cult c, long now) {
        m.setGangPose(0); m.setAimFlag(false);
        Player near = m.level().getNearestPlayer(m, 48);
        if (near == null || now - c.retireAt > 600) { m.discard(); return; }
        if (--b.repath <= 0) {
            b.repath = 40;
            Vec3 away = m.position().subtract(near.position()).multiply(1, 0, 1);
            away = away.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : away.normalize();
            Vec3 g = m.position().add(away.scale(30));
            m.getNavigation().moveTo(g.x, g.y, g.z, 1.0);
        }
    }

    // ================================================================ 쉼터 신도 (쉼터 방송, vigil.VigilMod)
    public static void act(PmcEntity m, PmcAction a) { m.setAction(a); }

    /** 쉼터 사람들: 사제 · 인도자 · 사슬지기 · 신도 (맡은 자리에 · 무기는 소매 속) */
    public static List<PmcEntity> spawnShelterCrew(ServerLevel l, List<Integer> kinds, List<BlockPos> posts, BlockPos home) {
        List<PmcEntity> out = new ArrayList<>();
        List<Integer> masks = new ArrayList<>();
        for (int i = 0; i < kinds.size(); i++) {
            int k = kinds.get(i);
            var type = switch (k) {
                case com.example.encroach.vigil.VigilData.PRIEST -> com.example.encroach.entity.ModEntities.VIGIL_PRIEST.get();
                case com.example.encroach.vigil.VigilData.GUIDER -> com.example.encroach.entity.ModEntities.VIGIL_GUIDE.get();
                case com.example.encroach.vigil.VigilData.KEEPER -> com.example.encroach.entity.ModEntities.VIGIL_KEEPER.get();
                default -> com.example.encroach.entity.ModEntities.VIGIL_FOLLOWER.get();
            };
            PmcEntity e = type.create(l);
            if (e == null) continue;
            BlockPos s = posts.get(i);
            e.moveTo(s.getX() + 0.5, s.getY(), s.getZ() + 0.5, l.random.nextFloat() * 360, 0);
            e.finalizeSpawn(l, l.getCurrentDifficultyAt(s), net.minecraft.world.entity.MobSpawnType.EVENT, null);
            if (e.role != PmcEntity.Role.VIGIL_PRIEST) {
                if (masks.isEmpty()) { for (int mi = 0; mi < e.role.variants; mi++) masks.add(mi); java.util.Collections.shuffle(masks, new java.util.Random(l.random.nextLong())); }
                e.setVariant(masks.remove(0));
                e.setGangGear(VigiliaLook.gear(e.look(), Math.floorMod(e.variant(), e.role.variants)));
            }
            e.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);                     // 칼은 소매 속에 (싸움이 나면 총을 꺼냄)
            e.home = home;
            e.setPersistenceRequired();                                                 // 쉼터가 끝날 때 VigilMod 가 치움
            out.add(e);
        }
        PmcSquad.form(out, home);
        for (PmcEntity e : out) l.addFreshEntity(e);
        return out;
    }
    /** 쉼터에서 싸움이 남 → 무리 전체 경계 태세 (총 · 우회 추격) */
    public static void shelterFight(List<PmcEntity> crew, Player p, long now) {
        for (PmcEntity m : crew) { PmcSquad sq = m.squad(); if (sq != null) { toAlert(sq, cult(sq), p, now); cult(sq).bornTod = 12000; return; } }
    }

    static void goTo(Gang.Brain b, PmcEntity m, BlockPos at, double speed) {
        Vec3 c = Vec3.atBottomCenterOf(at);
        if (m.position().distanceToSqr(c) > 1.3 * 1.3) { if (--b.repath <= 0) { b.repath = 15; m.getNavigation().moveTo(c.x, c.y, c.z, speed); } }
        else m.getNavigation().stop();
    }
    static boolean shelterCrew(Gang.Brain b, PmcEntity m, ServerLevel l, com.example.encroach.vigil.VigilMod.Post po, long now) {
        com.example.encroach.vigil.VigilData.Shelter h = com.example.encroach.vigil.VigilMod.shelter(po.shelter());
        if (h == null || h.state == com.example.encroach.vigil.VigilData.FIGHT) { com.example.encroach.vigil.VigilMod.POSTS.remove(m.getUUID()); return false; }
        Player prey = h.prey == null ? null : l.getPlayerByUUID(h.prey);
        b.target = prey;
        m.setAimFlag(false); m.setGangPose(0);
        int kind = po.kind();
        final int PRIEST = com.example.encroach.vigil.VigilData.PRIEST, GUIDER = com.example.encroach.vigil.VigilData.GUIDER, KEEPER = com.example.encroach.vigil.VigilData.KEEPER;
        switch (h.state) {
            case com.example.encroach.vigil.VigilData.GUIDE -> {
                if (kind == GUIDER && prey != null) {                                       // 앞장서 제단 쪽으로 · 너무 떨어지면 기다리며 돌아봄
                    if (m.distanceTo(prey) > 7) { m.getNavigation().stop(); m.getLookControl().setLookAt(prey, 30, 30); }
                    else if (m.position().distanceToSqr(Vec3.atBottomCenterOf(h.stand())) > 3.5 * 3.5) goTo(b, m, h.stand(), 0.5);
                    else { m.getNavigation().stop(); m.getLookControl().setLookAt(prey, 30, 30); }
                    return true;
                }
                idlePost(b, m, h, po, prey, kind);
            }
            case com.example.encroach.vigil.VigilData.TRIAL -> {                              // 문이 닫힘: 사슬지기는 문을 막아섬 · 모두 일어나 지켜봄
                if (m.action() == PmcAction.GANG_VIGIL_PRAY) m.setAction(PmcAction.NONE);
                BlockPos at = kind == KEEPER ? h.door() : po.post();
                goTo(b, m, at, 0.6);
                if (prey != null) m.getLookControl().setLookAt(prey, 30, 30);
            }
            case com.example.encroach.vigil.VigilData.RIOT -> {
                if (prey == null) return true;
                if (kind == PRIEST) { m.getNavigation().stop(); m.getLookControl().setLookAt(prey, 30, 30); return true; }
                if (kind == KEEPER && !h.released && h.cage != 0) {                         // 우리로 가서 사슬을 풂
                    BlockPos cg = h.cage();
                    if (m.position().distanceToSqr(Vec3.atBottomCenterOf(po.post())) > 1.6 * 1.6) { goTo(b, m, po.post(), 1.1); return true; }
                    m.getNavigation().stop(); m.getLookControl().setLookAt(cg.getX() + 1, cg.getY() + 1, cg.getZ() + 1, 30, 30);
                    if (b.vgRiot == 0) { b.vgRiot = 1; m.setAction(PmcAction.GANG_VIGIL_UNCHAIN); }
                    return true;
                }
                // 신도 · 인도자: 뒤로 물러나 감염된 피 병을 던짐
                if (b.vgBottles < 0) b.vgBottles = 1 + m.getRandom().nextInt(3);
                double d = m.distanceTo(prey);
                m.getLookControl().setLookAt(prey, 30, 30);
                if (d < 6) {
                    BlockPos best = null; double bd = -1;
                    for (long c : h.room) { BlockPos q = BlockPos.of(c); double dq = q.distToCenterSqr(prey.position()); if (q.distToCenterSqr(m.position()) < 144 && dq > bd) { bd = dq; best = q; } }
                    if (best != null) goTo(b, m, best, 1.2);
                } else m.getNavigation().stop();
                if (d < 14 && b.atkCd <= 0 && b.vgBottles > 0 && m.sees(prey)) {
                    b.atkCd = 45 + m.getRandom().nextInt(30); b.vgBottles--;
                    m.lookAt(prey, 60, 30); m.yBodyRot = m.getYRot();
                    m.setAction(PmcAction.GANG_VIGIL_THROW);
                }
            }
            default -> idlePost(b, m, h, po, prey, kind);
        }
        return true;
    }
    /** 평소 (문 열고 기다림 · 그날 문 닫음 · 내려놓고 간 뒤): 사제는 제단 앞 설교 · 인도자는 문가 · 나머지는 무릎 꿇고 기도 */
    static void idlePost(Gang.Brain b, PmcEntity m, com.example.encroach.vigil.VigilData.Shelter h, com.example.encroach.vigil.VigilMod.Post po, Player prey, int kind) {
        goTo(b, m, po.post(), 0.5);
        if (m.getNavigation().isInProgress()) return;
        if (kind == com.example.encroach.vigil.VigilData.GUIDER) {                         // 문가에서 바깥을 봄
            BlockPos o = h.out();
            m.getLookControl().setLookAt(o.getX() + 0.5, o.getY() + 1.5, o.getZ() + 0.5, 20, 20);
            return;
        }
        if (kind == com.example.encroach.vigil.VigilData.PRIEST) { if (m.action() == PmcAction.NONE && m.getRandom().nextFloat() < 0.02F) m.setAction(PmcAction.GANG_VIGIL_PREACH); return; }
        if (m.action() == PmcAction.NONE) m.setAction(PmcAction.GANG_VIGIL_PRAY);
    }
    /** 감염된 피 병: 붉은 물이 든 작은 유리병을 던짐 (깨지면 VigilMod 가 붉은 물 · 시야 · 감염) */
    static void throwBottle(PmcEntity m, LivingEntity t) {
        if (t == null) return;
        net.minecraft.world.entity.projectile.ThrownPotion tp = new net.minecraft.world.entity.projectile.ThrownPotion(m.level(), m);
        ItemStack st = new ItemStack(Items.SPLASH_POTION);
        st.set(net.minecraft.core.component.DataComponents.POTION_CONTENTS, new net.minecraft.world.item.alchemy.PotionContents(java.util.Optional.empty(), java.util.Optional.of(0x7A0A12), List.of()));
        tp.setItem(st);
        tp.getPersistentData().putBoolean(com.example.encroach.vigil.VigilMod.BLOOD, true);
        Vec3 v = t.getDeltaMovement();
        double dx = t.getX() + v.x * 8 - m.getX(), dy = t.getEyeY() - 1.1 - m.getY(), dz = t.getZ() + v.z * 8 - m.getZ();
        double hz = Math.sqrt(dx * dx + dz * dz);
        tp.setXRot(tp.getXRot() + 20.0F);
        tp.shoot(dx, dy + hz * 0.2, dz, 0.75F, 6.0F);
        m.level().addFreshEntity(tp);
    }

    // ================================================================ 동작 진행 (Gang.Brain.runAction)
    static boolean run(Gang.Brain b, PmcEntity m, PmcAction a, int t) {
        LivingEntity tg = b.target;
        switch (a) {
            case GANG_VIGIL_THROW -> { if (t == a.mark) throwBottle(m, tg); return false; }              // 소리 · 끝은 Gang.Brain (의식 동작)
            case GANG_VIGIL_UNCHAIN -> {
                if (t == a.mark && m.level() instanceof ServerLevel sl) {
                    com.example.encroach.vigil.VigilMod.Post po = com.example.encroach.vigil.VigilMod.post(m);
                    var h = po == null ? null : com.example.encroach.vigil.VigilMod.shelter(po.shelter());
                    if (h != null) com.example.encroach.vigil.VigilMod.release(sl, h);
                }
                return false;
            }
            case GANG_VIGIL_RISE -> {                                                     // 튀어 일어남 → 바로 달려듦
                m.getNavigation().stop();
                if (tg != null) { m.lookAt(tg, 30, 30); m.yBodyRot = m.getYRot(); }
                if (t >= a.mark && tg != null) { m.setAction(PmcAction.NONE); m.setGangPose(6); m.getNavigation().moveTo(tg, 1.35); }
                return true;
            }
            case GANG_VIGIL_LUNGE -> {
                if (tg != null) {
                    if (t < a.mark) { m.lookAt(tg, 30, 30); m.yBodyRot = m.getYRot(); }
                    if (t <= a.mark) {                                                    // 튀어 나가며 앞으로
                        Vec3 to = tg.position().subtract(m.position()).multiply(1, 0, 1);
                        if (to.lengthSqr() > 1.2) m.setDeltaMovement(m.getDeltaMovement().add(to.normalize().scale(0.09)));
                    }
                    if (t == a.mark && tg.isAlive()) {
                        float[] st = Gang.MELEE.getOrDefault(m.meleeId, new float[]{4.7F, 10, 3.0F});
                        float yaw = m.yBodyRot * Mth.DEG_TO_RAD;
                        Vec3 to = tg.position().subtract(m.position());
                        double fwd = -Math.sin(yaw) * to.x + Math.cos(yaw) * to.z;
                        if (m.distanceTo(tg) <= st[2] + 0.8 && fwd > 0) {
                            tg.hurt(m.damageSources().mobAttack(m), st[0] * 1.2F);              // 기습은 조금 더 깊게
                            tg.knockback(0.25, Math.sin(yaw), -Math.cos(yaw));
                        }
                        m.level().playSound(null, m.getX(), m.getY(), m.getZ(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 0.6F, 1.3F);
                    }
                }
                if (t >= a.len) m.setAction(PmcAction.NONE);
                return true;
            }
            case GANG_VIGIL_DRAW -> {                                                     // 칼을 넣고 등의 총을 꺼냄 (● 12틱 = 손에 듦)
                m.getNavigation().stop();
                if (tg != null) { m.lookAt(tg, 30, 30); m.yBodyRot = m.getYRot(); }
                if (t == 6) m.level().playSound(null, m.getX(), m.getY(), m.getZ(), SoundEvents.ARMOR_EQUIP_CHAIN.value(), SoundSource.HOSTILE, 0.5F, 1.4F);
                if (t == a.mark && !b.vgGun) arm(b, m);
                if (t >= a.len) m.setAction(PmcAction.NONE);
                return true;
            }
            case GANG_VIGIL_SELFDESTRUCT -> {
                m.getNavigation().stop();
                if (t == 12) m.level().playSound(null, m.getX(), m.getY(), m.getZ(), SoundEvents.TRIPWIRE_CLICK_OFF, SoundSource.HOSTILE, 1.0F, 1.6F);   // 핀
                if (t == 24) m.level().playSound(null, m.getX(), m.getY(), m.getZ(), SoundEvents.TNT_PRIMED, SoundSource.HOSTILE, 1.2F, 1.1F);           // 치익 — 피할 틈
                if (t >= 24 && t < a.mark && m.level() instanceof ServerLevel sl)
                    sl.sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE, m.getX() - 0.1, m.getY() + 0.1, m.getZ() - 0.25, 1, 0.02, 0.02, 0.02, 0.01);
                if (t == a.mark) {
                    m.level().explode(m, m.getX(), m.getY() + 0.3, m.getZ(), 3.0F, Level.ExplosionInteraction.NONE);   // 수류탄 정도 · 블록 안 부숨
                    m.discard();                                                          // 시체도 남지 않음
                }
                return true;
            }
            default -> { return false; }
        }
    }

    /** 총으로 바꿈: PK-9 카빈 (강한 탄은 피해 쪽에서) · 칼은 허리에 · 보스는 초를 내려놓음 */
    static void arm(Gang.Brain b, PmcEntity m) {
        b.vgGun = true;
        b.vgMelee = m.meleeId;
        m.meleeId = null;
        ItemStack hand = ItemStack.EMPTY;
        m.mag = 20;
        if (EncroachMod.TACZ) try { hand = com.example.encroach.compat.TaczPmc.makeGun("encroach_gun:pk9", 20, Map.of(), m.registryAccess()); } catch (Throwable ignored) {}
        if (hand.isEmpty()) hand = new ItemStack(Items.CROSSBOW);
        m.setItemSlot(EquipmentSlot.MAINHAND, hand);
        m.gunReady = false;
        if (m.role == PmcEntity.Role.VIGIL_PRIEST) m.setGangGear(m.gangGear() & ~CANDLE_BIT);
    }
}
