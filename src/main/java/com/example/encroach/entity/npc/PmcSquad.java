package com.example.encroach.entity.npc;

import com.example.encroach.core.EncroachEvents;
import com.example.encroach.entity.infected.ColonyMotherEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * ACR 분대: 표적 정하기, 순찰, 그리고 플레이어 '가두리'.
 * 가두리: 플레이어 둘레 반지름 26칸 고리로 퍼졌다가 2초에 1칸씩 조여 9칸까지. 고리의 한쪽(약 110°)은 비워 둠 —
 * 그 '틈'은 감염체가 가장 많은 쪽(없으면 군체의 어머니 쪽)을 향함. 틈 쪽으로 움직이면 위협 사격(크게 빗나감),
 * 다른 쪽으로 빠져나가려 하면 정밀 사격 → 플레이어는 점점 더 험한 곳으로 밀려남.
 */
public final class PmcSquad {
    private static final Map<UUID, PmcSquad> ALL = new HashMap<>();
    final UUID id;
    final List<PmcEntity> members = new ArrayList<>();
    LivingEntity focus;
    long engagedAt, lastSeen;
    float gap;                                  // 틈 방향 (라디안, 플레이어 기준)
    Vec3 waypoint, lastPlayerPos, playerVel = Vec3.ZERO;
    BlockPos home;
    private long lastThink;
    long nadeAt, pushUntil;                     // 분대 수류탄 간격 / 섬광 뒤 돌입 시한
    private final Map<String, Long> said = new HashMap<>();
    final List<PmcEntity> casualties = new ArrayList<>();
    /** 국가 세력 분대: 이 분대가 적대 중인 플레이어 → 마지막으로 적대가 갱신된 시각 (3분 동안 못 보면 풀림) */
    private final Map<UUID, Long> hostile = new HashMap<>();
    BlockPos alert; long alertUntil;            // 신고·무전을 받고 달려갈 곳
    public static final long HOSTILE_TICKS = 3600;

    // ---------------------------------------------------------------- 식별한 적 기억
    /** 추격 종료 거리: 분대원 누구와도 이보다 멀어지면 놓침 */
    public static final double CHASE = 40;
    /** 거점에서 이보다 멀리 끌려 나가면 추격을 접고 복귀 */
    public static final double LEASH = 72;
    /** 이만큼(틱) 못 보면 잊음 — 공통 바탕 기억 30초 (12/11, NpcConfig.memoryTicks) */
    public static long forget() { return NpcConfig.ON.get() ? NpcConfig.MEMORY.get() : 900; }

    /** 분대가 식별한 적 하나: 마지막으로 본 시각과 위치(추격 지점) */
    static final class Track {
        final LivingEntity e; long seen; Vec3 last;
        Track(LivingEntity e, long now) { this.e = e; this.seen = now; this.last = e.position(); }
    }
    final Map<LivingEntity, Track> known = new IdentityHashMap<>();

    /** 적을 봤음 (또는 맞아서 위치를 알게 됨) */
    public void spot(LivingEntity e, long now) {
        if (e == null || !e.isAlive()) return;
        Track t = known.get(e);
        if (t == null) known.put(e, new Track(e, now));
        else { t.seen = now; t.last = e.position(); }
    }

    boolean knows(LivingEntity e) { return e != null && known.containsKey(e); }

    long seenAt(LivingEntity e) { Track t = known.get(e); return t == null ? Long.MIN_VALUE / 2 : t.seen; }

    /** 안 보이는 적을 쫓을 지점: 마지막으로 본 곳. 거기까지 왔는데도 안 보이면 흔적(현재 위치)을 따라감 */
    Vec3 chasePoint(PmcEntity m, LivingEntity e) {
        Track t = known.get(e);
        if (t == null) return e.position();
        if (m.position().distanceToSqr(t.last) < 2.5 * 2.5) t.last = e.position();
        return t.last;
    }

    private boolean anySees(LivingEntity e) {
        for (PmcEntity m : members) if (m.isAlive() && !m.downed() && m.distanceTo(e) < 64 && m.sees(e)) return true;
        return false;
    }

    /** 추격을 끝낼 때인지: 죽었거나, 분대원 누구와도 CHASE 칸 넘게 멀어졌거나, 거점에서 너무 멀거나, 오래 못 봄 */
    private boolean lost(LivingEntity e, long seen, long now) {
        if (!e.isAlive() || e.isRemoved()) return true;
        if (e instanceof Player p && (p.isCreative() || p.isSpectator())) return true;
        double nd = 1e9;
        for (PmcEntity m : members) if (m.isAlive()) nd = Math.min(nd, m.distanceTo(e));
        if (nd > CHASE) return true;
        if (home != null && e.distanceToSqr(Vec3.atCenterOf(home)) > LEASH * LEASH) return true;
        return now - seen > forget();
    }

    private void prune(long now) {
        known.values().removeIf(t -> lost(t.e, t.seen, now));
    }

    /** 추격 종료 → 거점으로 복귀 */
    private void dropFocus(PmcEntity lead, boolean radio) {
        if (radio && lead != null) lead.radio("clear");
        if (focus != null) known.remove(focus);
        focus = null;
        if (home != null) waypoint = Vec3.atBottomCenterOf(home);
    }

    /** 분대원들이 지금 보는 적을 기억에 올림 (+ 방금 자기를 때린 상대) */
    private void observe(ServerLevel sl, long now) {
        boolean state = faction() == PmcEntity.Faction.STATE, gang = faction() == PmcEntity.Faction.GANG || faction() == PmcEntity.Faction.WHEEL || faction() == PmcEntity.Faction.FANG || faction() == PmcEntity.Faction.VIGIL;
        double rInf = state ? 24 : 20;
        for (PmcEntity m : members) {
            if (!m.isAlive() || m.downed()) continue;
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(40, 16, 40), x -> x != m && x.isAlive() && !knowsFresh(x, now))) {
                boolean cand; double lim;                                        // lim = 알아챌 수 있는 최대 거리 (어두우면 절반 · 시야각 120도 — NpcMind)
                if (EncroachEvents.isInfected(e)) { cand = !(e instanceof ColonyMotherEntity); lim = rInf; }
                else if (e instanceof PmcEntity o) { cand = !o.downed() && !o.crow() && (gang ? o.role.faction != faction() && !o.civilian()
                        : state ? o.role.faction == PmcEntity.Faction.ACR || o.gang() : o.role.faction == PmcEntity.Faction.STATE || o.gang()); lim = state ? 40 : 36; }   // 갱단은 모두와 적대 (시민은 겁만 줌)
                else if (e instanceof Player p) { cand = !p.isCreative() && !p.isSpectator() && (!state || hostileTo(p, now) || StateLaw.wanted(p, now)); lim = state ? 32 : 40; }
                else { cand = false; lim = 0; }
                if (cand && (known.containsKey(e) ? e.distanceTo(m) < lim && m.sees(e) : m.notices(e, lim))) spot(e, now);   // 이미 아는 적은 시야각 없이 계속 따라봄
            }
            LivingEntity hb = m.getLastHurtByMob();
            if (hb != null && hb.isAlive() && m.tickCount - m.getLastHurtByMobTimestamp() < 60 && m.enemyOf(hb)) spot(hb, now);
        }
    }

    private boolean knowsFresh(LivingEntity e, long now) { Track t = known.get(e); return t != null && t.seen == now; }

    /** 기억 중인 적 가운데, 막 본(2초 이내) 가장 가까운 것 */
    private LivingEntity nearestKnown(PmcEntity lead, long now, double r, java.util.function.Predicate<LivingEntity> f) {
        LivingEntity best = null; double bd = r * r;
        for (Track t : known.values()) {
            if (now - t.seen > 40 || !f.test(t.e)) continue;
            for (PmcEntity m : members) {
                double d = t.e.distanceToSqr(m);
                if (d < bd) { bd = d; best = t.e; }
            }
        }
        return best;
    }

    /**
     * 대원 한 명이 지금 쏠 상대. 분대 표적 하나만 쫓지 않고, 기억 중인 적 모두를
     * 거리·보이는지·누구를 노리는지·체력·이미 몇 명이 쏘는지로 점수 매겨 고름 (낮을수록 우선).
     */
    LivingEntity pickFor(PmcEntity m) {
        long now = m.level().getGameTime();
        LivingEntity best = null; double bs = 1e9;
        boolean state = faction() == PmcEntity.Faction.STATE;
        for (Track tr : known.values()) {
            LivingEntity e = tr.e;
            if (!e.isAlive() || !m.enemyOf(e)) continue;
            if (e instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
            double d = m.distanceTo(e);
            if (d > CHASE + 8) continue;
            boolean inf = EncroachEvents.isInfected(e);
            boolean vis = m.sees(e);
            double s = d;
            if (!vis) s += now - tr.seen < 40 ? 6 : 14;                                   // 안 보이는 적은 뒤로
            if (e == focus) s -= 6;                                                       // 분대 표적
            if (e == m.lastTarget) s -= 4;                                                // 이미 쏘던 상대 (잦은 전환 방지)
            if (e instanceof Mob mb && mb.getTarget() instanceof PmcEntity pe && pe.squadId != null && pe.squadId.equals(id))
                s -= mb.getTarget() == m ? 9 : 4;                                         // 나·동료를 노리는 적
            if (m.getLastHurtByMob() == e && m.tickCount - m.getLastHurtByMobTimestamp() < 100) s -= 8;
            if (inf && d < 6) s -= 14;                                                    // 코앞 감염체
            s -= 4 * (1 - e.getHealth() / Math.max(1, e.getMaxHealth()));                // 다 죽어가는 적 마무리
            int shared = 0;
            for (PmcEntity o : members) if (o != m && o.isAlive() && o.lastTarget == e) shared++;
            boolean ring = !state && e == focus && e instanceof Player;                   // 가두리 중인 플레이어는 모두가 맡음
            if (!ring) s += 2.5 * Math.max(0, shared - (inf && d < 10 ? 2 : 1));          // 화력 분산
            if (state) { if (e instanceof Player) s += 6; else if (!inf) s += 3; }        // 국가: 감염체 > ACR > 플레이어
            else if (e instanceof Player && e != focus) s += 4;
            if (!state && e instanceof PmcEntity o && o.civilian()) s += 8;                // 시민은 무장 인원보다 뒤
            if (m.role == PmcEntity.Role.SNIPER) s -= Math.min(d, 30) * 0.5;              // 저격수는 먼 적
            else if (m.role.shotgun() || m.role == PmcEntity.Role.PURIFIER) s += Math.max(0, d - m.role.far) * 0.5;
            if (s < bs) { bs = s; best = e; }
        }
        return best;
    }

    public PmcEntity.Faction faction() { return members.isEmpty() ? PmcEntity.Faction.ACR : members.get(0).role.faction; }

    public boolean hostileTo(Player p, long now) {
        Long t = hostile.get(p.getUUID());
        if (t == null) return false;
        if (now - t > HOSTILE_TICKS) { hostile.remove(p.getUUID()); return false; }
        return true;
    }

    /** 이 분대만 적대로 바뀜. 처음이면 무전 */
    public void markHostile(Player p, long now, String radioKey) {
        boolean first = !hostileTo(p, now);
        hostile.put(p.getUUID(), now);
        if (focus == null || first) { focus = p; engagedAt = now; lastSeen = now; }
        spot(p, now);
        if (first) { PmcEntity l = leader(); if (l != null && radioKey != null) l.radio(radioKey); }
    }

    public void sendTo(BlockPos at, long now) { alert = at; alertUntil = now + 900; waypoint = null; }

    static Iterable<PmcSquad> all() { return new ArrayList<>(ALL.values()); }

    private PmcSquad(UUID id) { this.id = id; }

    public static PmcSquad get(UUID id) { return ALL.get(id); }
    /** 까마귀 우편 (12/11): 근처 갱단 정보 */
    public static java.util.Collection<PmcSquad> allSquads() { return new ArrayList<>(ALL.values()); }
    public List<PmcEntity> members() { return members; }

    /** 새 분대를 꾸림 (순찰대·전초기지·공수 이벤트) */
    public static PmcSquad form(List<PmcEntity> list, BlockPos home) {
        PmcSquad s = new PmcSquad(UUID.randomUUID());
        s.home = home;
        ALL.put(s.id, s);
        for (int i = 0; i < list.size(); i++) { PmcEntity e = list.get(i); e.squadId = s.id; e.slot = i; s.members.add(e); }
        return s;
    }

    /** 월드 생성 중(전초기지): 분대 번호만 나눠 줌 — 실제 분대는 대원들이 월드에서 처음 움직일 때 다시 모임 */
    public static void assign(List<PmcEntity> list, BlockPos home) {
        UUID id = UUID.randomUUID();
        for (int i = 0; i < list.size(); i++) { list.get(i).squadId = id; list.get(i).slot = i; }
    }

    /** 분대 없이 나온 대원(생성 알 등): 16칸 안 다른 대원의 분대에 들어가거나, 없으면 그 자리를 거점으로 새 분대 */
    static void adopt(PmcEntity e) {
        for (PmcEntity o : e.level().getEntitiesOfClass(PmcEntity.class, e.getBoundingBox().inflate(16), x -> x != e && x.isAlive() && x.squadId != null && x.role.faction == e.role.faction && !x.civilian())) {   // 같은 세력 분대에만
            PmcSquad s = ALL.get(o.squadId);
            if (s == null || s.members.size() >= 8) continue;
            e.squadId = s.id; e.slot = s.members.size(); s.members.add(e);
            if (e.theme < 0) e.theme = o.theme;
            return;
        }
        form(new ArrayList<>(List.of(e)), e.blockPosition());
    }

    /** 저장했다 불러온 대원이 자기 분대에 다시 들어감 */
    static void join(PmcEntity e) {
        PmcSquad s = ALL.computeIfAbsent(e.squadId, PmcSquad::new);
        s.members.removeIf(m -> !m.isAlive() || m.isRemoved());
        if (!s.members.isEmpty() && !s.members.contains(e) && s.members.get(0).role.faction != e.role.faction) {   // 예전에 다른 세력과 섞인 분대: 떼어 냄
            e.squadId = null; adopt(e); return;
        }
        if (!s.members.contains(e)) { s.members.add(e); if (s.home == null) s.home = e.home; }
        if (s.leader() == e) s.think((ServerLevel) e.level());
    }

    PmcEntity leader() {
        members.removeIf(m -> !m.isAlive() || m.isRemoved());
        if (members.isEmpty()) { ALL.remove(id); return null; }
        return members.get(0);
    }

    /** 1초마다 지휘 대원이 판단 */
    private void think(ServerLevel sl) {
        long now = sl.getGameTime();
        if (now - lastThink < 20) return;
        lastThink = now;
        PmcEntity lead = leader();
        if (lead == null) return;
        if (faction() == PmcEntity.Faction.STATE) { thinkState(sl, lead, now); return; }
        if (faction() == PmcEntity.Faction.GANG || faction() == PmcEntity.Faction.WHEEL || faction() == PmcEntity.Faction.FANG || faction() == PmcEntity.Faction.VIGIL) { thinkGang(sl, lead, now); return; }   // 녹슨 바퀴도 (12/12, 도로 검문은 AI 단계)   // 갱단 (12/11): 표적 고르기는 대원마다 Gang.Brain
        // 블록에 가려진 적은 못 봄 (유리 너머는 보임). 한번 식별한 적은 못 봐도 쫓다가, 멀어지면 놓고 복귀
        observe(sl, now);
        if (focus != null) {
            if (anySees(focus)) { lastSeen = now; spot(focus, now); }
            else if (!knows(focus)) spot(focus, lastSeen);
            if (lost(focus, lastSeen, now)) dropFocus(lead, focus instanceof Player && focus.isAlive());
        }
        prune(now);
        // 감염체가 분대 가까이(20칸) 보이면 가차 없이 먼저 처리, 아니면 보이는 국가 세력 → 플레이어
        LivingEntity infected = nearestKnown(lead, now, 20, x -> EncroachEvents.isInfected(x) && !(x instanceof ColonyMotherEntity));
        if (infected != null && !(focus instanceof Player pl && pl.distanceTo(lead) < 14)) { focus = infected; lastSeen = now; return; }
        if (focus == null) {                                         // 국가 세력 무장 인원 → 보이는 플레이어 → 시민 순
            LivingEntity st = nearestVisible(sl, PmcEntity.Faction.STATE, 36, true);
            if (st != null) { focus = st; engagedAt = now; lastSeen = now; lead.radio("contact"); return; }
        }
        if (focus == null) {
            LivingEntity p = nearestKnown(lead, now, 40, x -> x instanceof Player);
            if (p instanceof Player pp) engage(pp, sl);
        }
        if (focus instanceof Player p) {
            if (lastPlayerPos != null) playerVel = p.position().subtract(lastPlayerPos).multiply(1, 0, 1);
            lastPlayerPos = p.position();
            if ((now - engagedAt) % 200 == 0) gap = pickGap(sl, p);
            if ((now - engagedAt) == 140) lead.radio("tighten");
        }
    }

    /** 국가 세력(경찰·방역군) 분대 판단: 감염체 > ACR > 적대 플레이어. 수배 중인 플레이어를 발견하면 이 분대도 적대로 바뀜 */
    private void thinkState(ServerLevel sl, PmcEntity lead, long now) {
        observe(sl, now);
        if (focus != null) {
            boolean seen = anySees(focus);
            if (seen) {
                lastSeen = now; spot(focus, now);
                if (focus instanceof Player p) { hostile.put(p.getUUID(), now); StateLaw.refresh(p, now); }
            } else if (!knows(focus)) spot(focus, lastSeen);
            boolean drop = lost(focus, lastSeen, now);
            if (focus instanceof Player p && !hostileTo(p, now)) drop = true;
            if (drop) dropFocus(lead, focus instanceof Player && focus.isAlive());
        }
        prune(now);
        known.keySet().removeIf(e -> e instanceof Player p && !hostileTo(p, now) && !StateLaw.wanted(p, now));
        LivingEntity infected = nearestKnown(lead, now, 24, x -> EncroachEvents.isInfected(x) && !(x instanceof ColonyMotherEntity));
        if (infected != null && !(focus instanceof Player pl && pl.distanceTo(lead) < 10)) {
            if (focus != infected) { focus = infected; engagedAt = now; lead.radio("infected"); }
            lastSeen = now; return;
        }
        if (focus == null) {
            LivingEntity acr = nearestVisible(sl, PmcEntity.Faction.ACR, 40, false);
            if (acr != null) { focus = acr; engagedAt = now; lastSeen = now; lead.radio("acr"); return; }
        }
        if (focus == null) {
            LivingEntity p = nearestKnown(lead, now, 32, x -> x instanceof Player pp && (hostileTo(pp, now) || StateLaw.wanted(pp, now)));
            if (p instanceof Player pp) { markHostile(pp, now, hostileTo(pp, now) ? "contact" : "suspect"); return; }
        }
        if (alert != null && now > alertUntil) alert = null;
    }

    /** 갱단 분대 (12/11): 보고 기억만 — 누구를 칠지 · 위협만 할지는 Gang.Brain. 적대로 정한 플레이어는 보이는 동안 적대 유지 */
    private void thinkGang(ServerLevel sl, PmcEntity lead, long now) {
        observe(sl, now);
        for (LivingEntity e : new ArrayList<>(known.keySet()))
            if (e instanceof Player p && hostileTo(p, now) && anySees(p)) hostile.put(p.getUUID(), now);
        if (focus != null && lost(focus, lastSeen, now)) focus = null;
        prune(now);
        if (alert != null && now > alertUntil) alert = null;
    }
    /** 갱단: 이 플레이어를 적대로 정했는가 */
    public boolean hostileNow(Player p) { return hostileTo(p, p.level().getGameTime()); }

    /** 분대원 누구에게든 보이는 가장 가까운 해당 세력 사람 (armedFirst: 시민은 무장 인원이 없을 때만) */
    private LivingEntity nearestVisible(ServerLevel sl, PmcEntity.Faction f, double r, boolean armedFirst) {
        PmcEntity best = null, civ = null; double bd = r * r, cd = r * r;
        for (PmcEntity m : members)
            for (PmcEntity e : sl.getEntitiesOfClass(PmcEntity.class, m.getBoundingBox().inflate(r), x -> x.isAlive() && x.role.faction == f && !x.downed())) {
                double d = e.distanceToSqr(m);
                if (!m.sees(e)) continue;
                if (e.civilian()) { if (d < cd) { cd = d; civ = e; } }
                else if (d < bd) { bd = d; best = e; }
            }
        return best != null ? best : civ;
    }

    private void engage(Player p, ServerLevel sl) {
        focus = p; engagedAt = sl.getGameTime(); lastSeen = engagedAt; lastPlayerPos = p.position();
        spot(p, engagedAt);
        gap = pickGap(sl, p);
        PmcEntity l = leader();
        if (l != null) l.radio("contact");
    }

    /** 틈 방향: 플레이어 둘레 8방향 중 감염체가 가장 많은 쪽, 없으면 군체의 어머니 쪽, 그것도 없으면 지금 틈 유지 */
    private float pickGap(ServerLevel sl, Player p) {
        int[] cnt = new int[8];
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(56, 16, 56), x -> x.isAlive() && EncroachEvents.isInfected(x))) {
            double a = Math.atan2(e.getZ() - p.getZ(), e.getX() - p.getX());
            cnt[(int) Math.floorMod(Math.round(a / (Math.PI / 4)), 8)] += e instanceof ColonyMotherEntity ? 20 : 1;
        }
        int bi = -1, bv = 0;
        for (int i = 0; i < 8; i++) if (cnt[i] > bv) { bv = cnt[i]; bi = i; }
        if (bi >= 0) return (float) (bi * Math.PI / 4);
        List<ColonyMotherEntity> moms = sl.getEntitiesOfClass(ColonyMotherEntity.class, p.getBoundingBox().inflate(160, 64, 160));
        if (!moms.isEmpty()) return (float) Math.atan2(moms.get(0).getZ() - p.getZ(), moms.get(0).getX() - p.getX());
        return focus != null && engagedAt != sl.getGameTime() ? gap : sl.random.nextFloat() * Mth.TWO_PI;
    }

    /** 같은 말을 분대에서 짧은 시간에 되풀이하지 않음 */
    boolean mayTalk(String key, long now) {
        Long t = said.get(key);
        if (t != null && now - t < (key.equals("covering") ? 200 : 60)) return false;
        said.put(key, now);
        return true;
    }

    /** 움직일 수 있는 대원 수 (빈사·구출 중 제외) */
    int ableCount(PmcEntity except) {
        int n = 0;
        for (PmcEntity e : members) if (e != except && e.isAlive() && !e.downed() && e.rescueStage == 0) n++;
        return n;
    }

    boolean rescueActive() {
        casualties.removeIf(c -> !c.isAlive() || !c.downed());
        return !casualties.isEmpty();
    }

    /** 쓰러진 대원 구출 요청: 가장 가까운 멀쩡한 대원이 달려가고, 위협이 있으면 연막을 하나 던짐 */
    void requestRescue(PmcEntity patient) {
        if (!casualties.contains(patient)) casualties.add(patient);
        if (patient.buddy != null) return;
        PmcEntity best = null; double bd = 1e9;
        for (PmcEntity e : members) {
            if (e == patient || !e.isAlive() || e.downed() || e.rescueStage > 0 || e.buddy != null) continue;
            if (e.role == PmcEntity.Role.SNIPER && members.size() > 2) continue;             // 저격수는 자리 지키며 엄호
            double d = e.distanceToSqr(patient);
            if (d < bd) { bd = d; best = e; }
        }
        if (best == null) return;
        LivingEntity threat = focus != null && focus.isAlive() ? focus : null;
        Vec3 dest = best.safeSpot(patient.position(), threat);
        best.startRescue(patient, dest);
        if (threat != null) {                                                                  // 연막: 위협과 환자 사이
            Vec3 mid = patient.position().add(threat.position().subtract(patient.position()).scale(0.35));
            for (PmcEntity e : members) {
                if (e == best || e == patient || !e.able() || e.nades[3] <= 0) continue;
                if (e.startThrow(3, mid)) break;
            }
        }
    }

    float radius(long now) { return Math.max(9.0F, 26.0F - (now - engagedAt) / 40.0F); }

    /** 가두리에서 이 대원이 설 자리 */
    Vec3 ringSlot(PmcEntity m, Player p) {
        long now = m.level().getGameTime();
        float R = radius(now);
        List<PmcEntity> ring = new ArrayList<>();
        List<PmcEntity> shot = new ArrayList<>();
        for (PmcEntity e : members) {
            if (e.role == PmcEntity.Role.SNIPER || !e.isAlive() || e.downed() || e.rescueStage > 0) continue;   // 쓰러졌거나 구출 중인 대원은 포위 자리에서 뺌
            if (e.role == PmcEntity.Role.SHOTGUNNER) shot.add(e); else ring.add(e);
        }
        double arc0 = gap + Math.toRadians(55), arc1 = gap + Math.toRadians(305);
        double a; float r = R;
        if (m.role == PmcEntity.Role.SNIPER) {
            a = gap + Math.PI + (m.slot % 2 == 0 ? 0.5 : -0.5);
            r = Mth.clamp(R + 16, 30, 46);
            return highGround(m, p, a, r);
        } else if (m.role == PmcEntity.Role.SHOTGUNNER) {
            int i = shot.indexOf(m);                                       // 틈 양옆 끝에서 안쪽으로 파고듦
            a = i % 2 == 0 ? arc0 + 0.15 * (i / 2) : arc1 - 0.15 * (i / 2);
            if (now - engagedAt > 300) r = R * 0.75F;
            if (now < pushUntil) r = 4.0F;                                  // 섬광 뒤 돌입
        } else {
            int i = ring.indexOf(m), n = Math.max(1, ring.size());          // 소총수·정화병: 틈 맞은편을 고르게 채움
            double inner0 = arc0 + 0.35, inner1 = arc1 - 0.35;
            a = n == 1 ? (inner0 + inner1) / 2 : inner0 + (inner1 - inner0) * i / (n - 1);
            if (m.role == PmcEntity.Role.PURIFIER) r = R + 2;
        }
        return surface(m, p.getX() + Math.cos(a) * r, p.getZ() + Math.sin(a) * r);
    }

    /** 저격수: 정한 방향 근처 몇 곳 중 가장 높은 곳 */
    private Vec3 highGround(PmcEntity m, Player p, double a, float r) {
        Vec3 best = null;
        for (int k = -2; k <= 2; k++) {
            double aa = a + k * 0.15;
            Vec3 v = surface(m, p.getX() + Math.cos(aa) * r, p.getZ() + Math.sin(aa) * r);
            if (best == null || v.y > best.y) best = v;
        }
        return best;
    }

    private static Vec3 surface(PmcEntity m, double x, double z) {
        int y = m.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(x), Mth.floor(z));
        BlockPos h = m.home != null ? m.home : null;
        if (h == null) { PmcSquad s = m.squad(); if (s != null) h = s.home; }
        if (h != null && y > h.getY() + 4) y = h.getY();                               // 지하 거점(대피소): 땅 위로 나가지 않음
        return new Vec3(x, y, z);
    }

    /**
     * 사격 정확도(퍼짐 각도). 플레이어가 틈 쪽으로 가면 위협 사격(크게 빗나감),
     * 고리를 뚫고 다른 쪽으로 빠져나가려 하면 정밀 사격.
     */
    float spreadFor(PmcEntity m, Player p) {
        if (faction() == PmcEntity.Faction.STATE) return 1.8F;                          // 국가 세력: 몰이 없이 그냥 쏨
        double sp = playerVel.length();
        if (sp < 0.6) return m.role == PmcEntity.Role.SNIPER ? 0.6F : 3.5F;             // 멈춰 있으면: 견제 + 저격수는 정확
        double va = Math.atan2(playerVel.z, playerVel.x);
        double diff = Math.abs(Mth.wrapDegrees(Math.toDegrees(va - gap)));
        if (diff < 60) return 9.0F;                                                    // 틈 쪽으로 감 → 일부러 빗맞혀 몰아감
        return diff > 110 ? 0.8F : 2.5F;                                               // 고리를 뚫으려 함 → 정밀
    }

    /** 순찰: 지휘 대원은 경유지로, 나머지는 쐐기 대형으로 따라감 */
    Vec3 patrolSpot(PmcEntity m) {
        PmcEntity lead = leader();
        if (lead == null) return null;
        if (m == lead && alert != null) return Vec3.atBottomCenterOf(alert);               // 신고 받은 곳으로
        if (m == lead) {
            if (waypoint == null || waypoint.distanceToSqr(m.position()) < 16 || m.getRandom().nextInt(20) == 0) {
                Vec3 c = home != null ? Vec3.atBottomCenterOf(home) : m.position();
                boolean under = home != null && m.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, home.getX(), home.getZ()) > home.getY() + 4;
                double a = m.getRandom().nextDouble() * Mth.TWO_PI, r = under ? 1 + m.getRandom().nextDouble() * 4 : home != null ? 4 + m.getRandom().nextDouble() * 10 : 24 + m.getRandom().nextDouble() * 24;
                waypoint = surface(m, c.x + Math.cos(a) * r, c.z + Math.sin(a) * r);
            }
            return waypoint;
        }
        int i = Math.max(1, members.indexOf(m));
        float yaw = lead.getYRot() * Mth.DEG_TO_RAD;
        Vec3 back = new Vec3(Mth.sin(yaw), 0, -Mth.cos(yaw));                          // 지휘 대원 뒤쪽
        Vec3 side = new Vec3(Mth.cos(yaw), 0, Mth.sin(yaw));
        int row = (i + 1) / 2; double s = i % 2 == 0 ? 1 : -1;
        Vec3 g = lead.position().add(back.scale(2.5 * row)).add(side.scale(2.2 * row * s));
        return surface(m, g.x, g.z);
    }

    /** 분대 없는 대원이 혼자 적을 찾음 */
    static LivingEntity scan(PmcEntity m) {
        if (m.role.faction == PmcEntity.Faction.STATE) {
            LivingEntity inf = null; double best = 24 * 24;
            for (LivingEntity e : m.level().getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(24), x -> x.isAlive() && m.enemyOf(x) && !(x instanceof ColonyMotherEntity))) {
                if (!m.sees(e)) continue;
                double d = e.distanceToSqr(m); if (d < best) { best = d; inf = e; }
            }
            return inf;
        }
        LivingEntity inf = null; double best = 24 * 24;
        for (LivingEntity e : m.level().getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(24), x -> x.isAlive() && EncroachEvents.isInfected(x) && !(x instanceof ColonyMotherEntity))) {
            double d = e.distanceToSqr(m); if (d < best && m.sees(e)) { best = d; inf = e; }
        }
        if (inf != null) return inf;
        for (PmcEntity e : m.level().getEntitiesOfClass(PmcEntity.class, m.getBoundingBox().inflate(28), x -> x.isAlive() && x.role.faction != m.role.faction && !x.downed() && m.sees(x)))
            return e;
        return m.level().getNearestPlayer(m.getX(), m.getY(), m.getZ(), 32, x -> x instanceof Player p && !p.isCreative() && !p.isSpectator() && m.sees(p));
    }

    private static AABB box(Vec3 p, double r) { return new AABB(p, p).inflate(r); }
}
