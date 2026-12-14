package com.example.encroach.entity.npc;

import com.example.encroach.core.EncroachEvents;
import com.example.encroach.core.NoiseEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/**
 * 사람 NPC 공통 바탕 (12/11, 기획서 'NPC AI 공통 바탕'): 보고 듣고 → 기억하고 → 사기와 성향으로 판단.
 *  - 감각: 앞쪽 120도만 봄(코앞 2.5칸은 알아챔) · 어두운 곳의 표적은 거리 절반 · 발소리(뛰면 12 · 걸으면 6 · 웅크리면 2칸) · 총소리 · 폭발
 *  - 기억: 놓친 적의 마지막 자리 30초(PmcSquad.forget) · 들은 소리 쪽을 살피고 무장 인원은 확인하러 감
 *  - 사기 0~100: 동료 · 분대장 쓰러짐 · 맞음 · 포위 · 수적 열세로 떨어지고, 적을 쓰러뜨림 · 수적 우위 · 엄폐 · 시간으로 오름. 용기가 높을수록 덜 떨어짐
 *    꺾이면(20 아래): 무장 인원은 적을 보며 엄폐 자리로 물러남, 시민은 도망. (갱단 흩어짐은 갱단 단계에서)
 *  - 개인 성향 5수치(용기 · 공격성 · 규율 · 협동 · 탐욕): 세력 평균 ± 흩어짐, 시민은 예전 성격이 초깃값을 정함
 *    지금 쓰는 곳: 용기 = 사기 떨어지는 폭 · 공격성 = 처음 마주쳤을 때 뒷걸음 여부 · 규율 = 연사 길이 · 탄 퍼짐. 협동 · 탐욕은 다음 단계(군인 · 갱단 AI)에서
 *  - 판단 0.5초마다 (엔티티 번호로 틱을 흩음), 엄폐 자리는 찾은 뒤 5초 기억
 */
public final class NpcMind {
    public static final int COURAGE = 0, AGGRESSION = 1, DISCIPLINE = 2, TEAMWORK = 3, GREED = 4;
    public static final String[] KEYS = {"courage", "aggression", "discipline", "teamwork", "greed"};
    /** 세력 평균 (기획서 표): 군인 · 경찰 · 시민 · 갱단 · ACR */
    static final int[] SOLDIER = {70, 50, 85, 80, 15}, POLICE = {60, 40, 75, 70, 20}, CIVILIAN = {30, 20, 30, 50, 40}, GANG = {50, 75, 20, 30, 80}, ACR = {75, 60, 90, 85, 10};

    public final int[] traits = {50, 50, 50, 50, 50};
    public float morale = 60;
    boolean init, broken;
    /** 들은 소리: 자리 · 언제까지 살필지 · 무슨 소리 */
    public Vec3 heard; long heardUntil; NoiseEvents.Kind heardKind;
    /** 엄폐 자리 기억 (5초) */
    private Vec3 cover; private long coverUntil; private LivingEntity coverFrom; private Vec3 coverFromAt;
    /** 마지막으로 바뀐 사기 이유 (npc info) */
    String lastWhy = "";

    public static void init() { NeoForge.EVENT_BUS.addListener(NpcMind::onDeath); }
    public static boolean on() { return NpcConfig.ON.get(); }

    // ================================================================== 성향
    static int[] avg(PmcEntity m) {
        return switch (m.role) {
            case SOLDIER, SOLDIER_MG -> SOLDIER;
            case POLICE, POLICE_RIOT -> POLICE;
            case CITIZEN, TRADER -> CIVILIAN;
            case GANG_LEADER -> new int[]{75, 70, 45, 40, 70};                  // 우두머리 (잿빛 이빨 기획표)
            case GANG_GUNNER, GANG_RUSHER, GANG_MELEE, GANG_DECOY -> GANG;
            case WHEEL_LEADER -> new int[]{65, 55, 55, 50, 85};                 // 녹슨 바퀴 대장 (기획표 5장)
            case WHEEL_GUNNER, WHEEL_TOOL, WHEEL_SNIPER -> new int[]{50, 60, 40, 45, 85};
            case FANG_LEADER -> new int[]{65, 65, 55, 70, 55};                  // 굶주린 송곳니 우두머리 (기획표 5장)
            case VIGIL_PRIEST -> new int[]{90, 40, 90, 80, 5};                   // 비질리아 사제 (기획표): 흔들림 없는 믿음 · 탐욕 거의 없음
            case VIGIL_GUIDE, VIGIL_KEEPER, VIGIL_FOLLOWER -> new int[]{70, 45, 75, 70, 10};
            case FANG_BEATER, FANG_TRAPPER, FANG_SHOOTER -> new int[]{45, 70, 35, 65, 60};   // 몰이 · 둘러싸기 → 협동 높음, 용기 낮음 (불빛 · 총소리에 흩어짐)   // 녹슨 바퀴: 규율 · 협동이 잿빛 이빨보다 조금 높음, 탐욕 매우 높음
            default -> ACR;
        };
    }
    /** 처음 한 번: 세력 평균 ± 흩어짐 (시민은 예전 성격으로 용기 · 공격성 · 규율을 정함) */
    void roll(PmcEntity m) {
        RandomSource r = m.getRandom();
        int[] a = avg(m);
        double sd = NpcConfig.SPREAD.get();
        for (int i = 0; i < 5; i++) traits[i] = Mth.clamp((int) Math.round(a[i] + r.nextGaussian() * sd), 0, 100);
        if (m.civilian()) {
            int[] cd = switch (m.personality) {                          // {용기, 공격성, 규율}
                case TIMID -> new int[]{15, 10, 30};
                case NORMAL -> new int[]{30, 20, 30};
                case BRAVE -> new int[]{65, 45, 40};
                case HOTHEAD -> new int[]{55, 85, 15};
                case FEARFUL -> new int[]{8, 5, 25};
                case ARMED -> new int[]{60, 50, 45};
            };
            for (int i = 0; i < 3; i++) traits[i] = Mth.clamp((int) Math.round(cd[i] + r.nextGaussian() * sd * 0.5), 0, 100);
        }
        morale = baseline();
        init = true;
    }
    public int t(int i) { return traits[i]; }
    /** 평소 사기: 용기가 높을수록 높음 (용기 70 → 68, 30 → 52) */
    public float baseline() { return 40 + traits[COURAGE] * 0.4F; }
    /** 사기 떨어지는 폭 배율: 용기 100 → 0.5 · 0 → 1.5 */
    float fearMul() { return 1.5F - traits[COURAGE] / 100F; }
    public boolean broken() { return on() && broken; }

    void add(float v, String why) {
        if (!on() || v == 0) return;
        morale = Mth.clamp(morale + v, 0, 100);
        if (Math.abs(v) >= 2) lastWhy = why;
    }
    void drop(float v, String why) { add(-v * fearMul(), why); }

    // ================================================================== 감각
    /** 새로 알아채는가: 시야각 · 어둠 거리 · 블록 가림 (range = 이 표적을 알아챌 최대 거리) */
    public static boolean notices(PmcEntity m, LivingEntity t, double range) {
        if (t == null || !t.isAlive()) return false;
        double d = m.distanceTo(t);
        if (!on()) return d <= range && m.sees(t);
        if (d <= NpcConfig.NEAR.get()) return m.sees(t) || d < 1.5;
        if (dark(t)) range *= NpcConfig.DARK_MUL.get();
        if (d > range || !inCone(m, t.position())) return false;
        return m.sees(t);
    }
    static boolean dark(LivingEntity t) { return t.level().getMaxLocalRawBrightness(t.blockPosition().above()) <= 7 && !t.isCurrentlyGlowing() && !t.isOnFire(); }
    static boolean inCone(PmcEntity m, Vec3 p) {
        double half = NpcConfig.FOV.get() / 2.0;
        if (half >= 180) return true;
        double dx = p.x - m.getX(), dz = p.z - m.getZ();
        float to = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        return Math.abs(Mth.wrapDegrees(to - m.yHeadRot)) <= half;
    }

    /** 소리를 들음 (NoiseEvents.emit · 발소리) */
    void hear(PmcEntity m, Vec3 pos, NoiseEvents.Kind kind, Entity source, long now) {
        heard = pos; heardKind = kind; heardUntil = now + NpcConfig.LISTEN.get();
        if (m.civilian() && (kind == NoiseEvents.Kind.GUNFIRE || kind == NoiseEvents.Kind.EXPLOSION || kind == NoiseEvents.Kind.SCREAM) && m.distanceToSqr(pos) < 24 * 24)
            drop((float) (double) NpcConfig.GUNFIRE.get(), "gunfire");
        if (m.fang()) Fang.heard(m, kind, pos);                                 // 굶주린 송곳니: 총소리 · 폭발에 약함 (12/12)
    }
    /** 소리가 난 곳 둘레의 NPC 가 들음 (감염체와 같은 반경) */
    public static void hearAll(ServerLevel l, Vec3 pos, double radius, NoiseEvents.Kind kind, Entity source) {
        if (!on() || radius <= 0) return;
        long now = l.getGameTime();
        for (PmcEntity m : l.getEntitiesOfClass(PmcEntity.class, new AABB(pos, pos).inflate(radius), x -> x.isAlive() && x != source && !x.downed())) {
            if (m.distanceToSqr(pos) > radius * radius) continue;
            if (source instanceof PmcEntity o && o.role.faction == m.role.faction && kind == NoiseEvents.Kind.GUNFIRE) continue;   // 같은 편 총소리는 신경 안 씀
            m.mind.hear(m, pos, kind, source, now);
        }
    }
    /** 지금 살피는 곳 (들은 소리, 없으면 null) */
    public Vec3 attention(long now) { return on() && heard != null && now < heardUntil ? heard : null; }

    // ================================================================== 엄폐 자리 기억
    Vec3 cover(PmcEntity m, LivingEntity threat) {
        long now = m.level().getGameTime();
        if (cover != null && now < coverUntil && threat == coverFrom && coverFromAt != null && threat.position().distanceToSqr(coverFromAt) < 16) return cover;
        cover = m.safeSpot(m.position(), threat); coverFrom = threat; coverFromAt = threat.position(); coverUntil = now + 100;
        return cover;
    }

    // ================================================================== 판단 (0.5초마다)
    void think(PmcEntity m, long now) {
        if (!init) roll(m);
        if (!on()) return;
        ServerLevel l = (ServerLevel) m.level();
        // 발소리: 안 보이는 쪽에서 나는 소리를 듣고 돌아봄
        double far = NpcConfig.STEP_RUN.get();
        for (Player p : l.players()) {
            if (p.isSpectator() || p.isCreative() || p.distanceToSqr(m) > far * far) continue;
            double r = p.isSprinting() ? far : p.isShiftKeyDown() ? NpcConfig.STEP_SNEAK.get() : p.getDeltaMovement().horizontalDistanceSqr() > 0.0004 ? NpcConfig.STEP_WALK.get() : 0;
            if (r > 0 && p.distanceTo(m) <= r && !inCone(m, p.position())) hear(m, p.position(), NoiseEvents.Kind.STEP, p, now);
        }
        if ((now + m.getId()) % 20 >= 10) return;                                        // 사기는 1초마다
        PmcSquad sq = m.squad();
        int enemies = 0, near = 0;
        LivingEntity threat = null; double td = 1e9;
        if (sq != null) {
            for (PmcSquad.Track tr : sq.known.values()) {
                if (now - tr.seen > 60 || !tr.e.isAlive() || !m.enemyOf(tr.e)) continue;
                enemies++;
                double d = tr.e.distanceTo(m);
                if (d < 8) near++;
                if (d < td) { td = d; threat = tr.e; }
            }
        } else {
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(16), x -> x.isAlive() && (EncroachEvents.isInfected(x) || x == m.angerTarget || x == m.fleeFrom))) {
                if (!m.sees(e)) continue;
                enemies++;
                double d = e.distanceTo(m);
                if (d < 8) near++;
                if (d < td) { td = d; threat = e; }
            }
        }
        int allies = sq == null ? 1 : sq.ableCount(null) ;
        if (near >= 3) drop((float) (double) NpcConfig.SURROUND.get(), "surrounded");
        if (enemies > allies * 2) drop((float) (double) NpcConfig.OUTNUMBER.get(), "outnumbered");
        else if (enemies > 0 && allies > enemies) add((float) (double) NpcConfig.ADVANTAGE.get(), "advantage");
        if (threat != null && !NpcSight.clear(l, threat.getEyePosition(), m.getEyePosition())) add((float) (double) NpcConfig.COVER.get(), "cover");
        if (enemies == 0) {                                                               // 조용함: 평소 값으로
            float b = baseline(), c = (float) (double) NpcConfig.CALM.get();
            morale = morale < b ? Math.min(b, morale + c) : Math.max(b, morale - c);
        }
        // 꺾임
        boolean was = broken;
        broken = morale < NpcConfig.BREAK.get();
        if (broken && !was) {
            if (m.civilian()) { if (threat != null) m.fleeFromT(threat, 300); m.voice("cv_scream"); }
            else m.voice(m.gang() ? "gt_flee" : "fallback");                                   // 갱단은 흩어짐 (Gang.Brain)
        }
        if (broken && m.civilian() && threat != null && m.fleeFrom == null) m.fleeFromT(threat, 200);
    }

    // ================================================================== 사건
    void onHurt(PmcEntity m, float amount) { if (on() && amount > 0) drop((float) (amount * NpcConfig.HURT.get()), "hurt"); }
    /** 동료가 쓰러짐 (빈사 · 죽음): 24칸 안 같은 세력 */
    static void allyFell(PmcEntity v, boolean died) {
        if (!on() || !(v.level() instanceof ServerLevel l)) return;
        PmcSquad sq = v.squad();
        boolean leader = sq != null && sq.leader() == v || v.slot == 0 && !v.civilian();
        for (PmcEntity o : l.getEntitiesOfClass(PmcEntity.class, v.getBoundingBox().inflate(24), x -> x != v && x.isAlive() && !x.downed() && x.role.faction == v.role.faction)) {
            float base = (float) (double) (leader ? NpcConfig.LEADER_DOWN.get() : NpcConfig.ALLY_DOWN.get());
            if (v.role == PmcEntity.Role.GANG_LEADER) base = (float) (double) NpcConfig.GANG_LEADER_DOWN.get();   // 갱단: 우두머리가 쓰러지면 크게 무너짐
            o.mind.drop(died ? base : base * 0.7F, leader ? "leader_down" : "ally_down");
        }
    }
    static void onDeath(LivingDeathEvent e) {
        if (e.isCanceled() || e.getEntity().level().isClientSide) return;
        if (e.getSource().getEntity() instanceof PmcEntity k && k.isAlive() && k != e.getEntity() && k.enemyOf(e.getEntity())) k.mind.add((float) (double) NpcConfig.KILL.get(), "kill");
        if (e.getEntity() instanceof PmcEntity v) allyFell(v, true);
    }

    // ================================================================== 저장
    CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putIntArray("Traits", traits.clone()); t.putFloat("Morale", morale); t.putBoolean("Init", init);
        return t;
    }
    void load(CompoundTag t) {
        int[] a = t.getIntArray("Traits");
        for (int i = 0; i < 5 && i < a.length; i++) traits[i] = a[i];
        morale = t.getFloat("Morale"); init = t.getBoolean("Init") && a.length == 5;
    }

    // ================================================================== /encroach npc info
    /** 바라보는(24칸) 또는 가장 가까운(8칸) NPC 의 수치를 채팅으로 */
    public static int info(ServerPlayer p) {
        Vec3 eye = p.getEyePosition(), end = eye.add(p.getLookAngle().scale(24));
        EntityHitResult hit = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(p.level(), p, eye, end, p.getBoundingBox().expandTowards(p.getLookAngle().scale(24)).inflate(1), x -> x instanceof PmcEntity);
        PmcEntity m = hit != null && hit.getEntity() instanceof PmcEntity pe ? pe : null;
        if (m == null) {
            double bd = 64;
            for (PmcEntity x : p.level().getEntitiesOfClass(PmcEntity.class, p.getBoundingBox().inflate(8))) { double d = x.distanceToSqr(p); if (d < bd) { bd = d; m = x; } }
        }
        if (m == null) { p.sendSystemMessage(Component.translatable("npc.encroach.info.none").withStyle(ChatFormatting.GRAY)); return 0; }
        NpcMind n = m.mind;
        if (!n.init) n.roll(m);
        long now = p.level().getGameTime();
        String name = m.hasCustomName() ? m.getCustomName().getString() : m.getName().getString();
        p.sendSystemMessage(Component.literal("── ").append(Component.literal(name).withStyle(ChatFormatting.WHITE, ChatFormatting.BOLD))
                .append(Component.literal("  " + m.role.name().toLowerCase() + (m.civilian() ? " · " + m.personality.name().toLowerCase() : "")).withStyle(ChatFormatting.GRAY)));
        ChatFormatting mc = n.morale < NpcConfig.BREAK.get() ? ChatFormatting.RED : n.morale < 45 ? ChatFormatting.GOLD : ChatFormatting.GREEN;
        MutableComponent mor = Component.translatable("npc.encroach.info.morale").append(" ").append(bar(n.morale, mc)).append(Component.literal(" " + Math.round(n.morale) + " / " + Math.round(n.baseline())).withStyle(mc));
        if (n.broken()) mor.append(Component.literal("  ").append(Component.translatable("npc.encroach.info.broken").withStyle(ChatFormatting.RED)));
        if (!n.lastWhy.isEmpty()) mor.append(Component.literal("  (").append(Component.translatable("npc.encroach.why." + n.lastWhy)).append(")").withStyle(ChatFormatting.DARK_GRAY));
        p.sendSystemMessage(mor);
        for (int i = 0; i < 5; i++)
            p.sendSystemMessage(Component.literal("  ").append(Component.translatable("npc.encroach.trait." + KEYS[i])).append(" ").append(bar(n.traits[i], ChatFormatting.AQUA)).append(Component.literal(" " + n.traits[i]).withStyle(ChatFormatting.AQUA)));
        LivingEntity tg = m.getTarget();
        MutableComponent s = Component.translatable("npc.encroach.info.sees", notices(m, p, 64) ? Component.translatable("npc.encroach.yes") : Component.translatable("npc.encroach.no"),
                tg == null ? Component.literal("-") : tg.getDisplayName());
        p.sendSystemMessage(s.withStyle(ChatFormatting.GRAY));
        PmcSquad sq = m.squad();
        if (sq != null && !sq.known.isEmpty()) {
            for (PmcSquad.Track tr : sq.known.values()) {
                long ago = (now - tr.seen) / 20;
                p.sendSystemMessage(Component.translatable("npc.encroach.info.memory", tr.e.getDisplayName(), ago, Math.round(tr.last.x), Math.round(tr.last.y), Math.round(tr.last.z)).withStyle(ChatFormatting.DARK_GRAY));
            }
        }
        Vec3 h = n.attention(now);
        if (h != null) p.sendSystemMessage(Component.translatable("npc.encroach.info.heard", Component.translatable("npc.encroach.sound." + n.heardKind.name().toLowerCase()), Math.round(h.x), Math.round(h.y), Math.round(h.z), (n.heardUntil - now) / 20).withStyle(ChatFormatting.DARK_GRAY));
        return 1;
    }
    private static Component bar(float v, ChatFormatting c) {
        int n = Math.round(Mth.clamp(v, 0, 100) / 10);
        return Component.literal("■".repeat(n)).withStyle(c).append(Component.literal("■".repeat(10 - n)).withStyle(ChatFormatting.DARK_GRAY));
    }
}
