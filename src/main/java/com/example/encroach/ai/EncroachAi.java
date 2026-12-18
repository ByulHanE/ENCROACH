package com.example.encroach.ai;

import com.example.encroach.AiConfig;
import com.example.encroach.core.EncroachData;
import com.example.encroach.core.ModTags;
import com.example.encroach.core.NoiseEvents;
import com.example.encroach.entity.infected.LandInfectedHooks;
import com.example.encroach.entity.infected.ai.InvestigateNoiseGoal;
import com.example.encroach.skill.Skill;
import com.example.encroach.skill.Skills;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * 몹 데이터 통합 문서 2-4절 'AI 공통 규칙 A~L' — 모든 감염체(태그 encroach:infected)에 얹는 공통 틀.
 *
 * 각 몹은 자기 Goal(공격 동작 · 고유 행동)을 그대로 쓰고, 이 틀이 그 위에서
 *  A 상태 기록 · B 감지(시야각 · 웅크림 · 빛 · 밤 · 은신 · 단계) + 소리 + 경보 · C 기억 · 위협 점수 · 대상 고정 · 세력 교전
 *  D 막힘 · 문 두드리기/부수기 · 유리 깨기 · 몸 쌓기 · E 공격 토큰 · 포위 자리 · 우두머리 · G 추적 포기 · 포위 대기 · 창문 연출
 *  H 헤엄 · 보트 뒤집기 · 가축 재탄생 · K 잠식 단계 배율 · L 맞은 부위 반응 · J debug_ai · /encroach ai
 * 를 맡는다. 대상 고르기는 LivingChangeTargetEvent 에서 거르고(감지 · 반응 지연 · 고정), 나머지는 몹 틱 뒤에 처리.
 */
public final class EncroachAi {
    private EncroachAi() {}

    static final Map<Mob, AiMind> MINDS = new WeakHashMap<>();
    static int stage;                                                    // 이번 틱 잠식 단계 (0~8)
    static Mob bypass;                                                   // 이 몹의 다음 setTarget 은 거르지 않음 (경보 · 반응 지연 끝 · 우두머리 호출)

    // ---------------------------------------------------------------- 몹 분류 (엔티티 id)
    /** 감염 인간 계열 — 유리 깨기 · 우두머리 따르기 */
    static final Set<String> HUMANOID = Set.of("infected_human", "infected_crawler", "headless", "splitface", "bile_porter", "corpse_glutton");
    /** 몸 쌓기 더미에 끼는 몹 (지키닌키는 자기 CLIMB · VAULT 를 써서 빠짐) */
    static final Set<String> PILE_MEMBERS = Set.of("infected_human", "infected_crawler", "headless", "splitface", "bile_porter");
    /** 더미 꼭대기(기어오르는 쪽)가 될 수 있는 몹 (담즙 짐꾼은 바닥 층만) */
    static final Set<String> PILE_CLIMBERS = Set.of("infected_human", "infected_crawler", "headless", "splitface");
    static final Set<String> BOSSES = Set.of("colony_mother", "giant_parasite", "abyssal_elder");
    /** 대상 고르기를 몹이 직접 하는 것 (붙기 · 떼 · 의태 · 덩어리) — 감지 거르기 · 반응 지연 · 고정 제외 */
    static final Set<String> OWN_TARGETING = Set.of("alp_mite", "encroach_tumor", "flesh_chunk", "brood_maggot", "mimic_axolotl", "nachzehrer", "flesh_amalgam");
    static final Set<String> NO_LEGS = Set.of("spore_puffer", "infected_bat", "infected_phantom", "ropen", "tsuchikorobi", "brood_maggot", "gutted_salmon",
            "tidemaw", "wailing_dolphin", "tentacle_binder", "head_crawler", "split_head", "alp_mite", "encroach_tumor", "screamer", "brood_carrier", "flesh_chunk", "flesh_amalgam");
    static final Set<String> NO_ARMS = Set.of("infected_creeper", "spore_puffer", "infected_bat", "infected_phantom", "ropen", "brood_maggot", "gutted_salmon", "tidemaw",
            "wailing_dolphin", "rotmine_turtle", "mimic_axolotl", "head_crawler", "split_head", "alp_mite", "encroach_tumor", "screamer", "brood_carrier", "tsuchikorobi", "flesh_chunk", "infected_spider", "infected_chicken", "infected_pig", "spore_drifter");
    static final Set<String> DARK_MOBS = Set.of("nachzehrer", "infected_spider");
    /** 접촉 감지(touch_sense) 제외: 응집체(진동으로만 감지) · 머리 없는 감염체(자기 1.5칸 진동 규칙) */
    static final Set<String> NO_TOUCH = Set.of("flesh_amalgam", "headless");
    static final Set<String> BOAT_RAMMERS = Set.of("tentacle_binder", "tidemaw", "wailing_dolphin", "abyssal_elder");

    public static String id(Entity e) { ResourceLocation k = EntityType.getKey(e.getType()); return k.getNamespace().equals("encroach") ? k.getPath() : k.toString(); }
    public static boolean infected(Entity e) { return e.getType().is(ModTags.INFECTED); }
    public static boolean boss(Entity e) { return BOSSES.contains(id(e)); }
    public static boolean humanoid(Entity e) { return HUMANOID.contains(id(e)); }
    public static boolean pileMember(Entity e) { return PILE_MEMBERS.contains(id(e)); }
    public static boolean pileClimber(Entity e) { return PILE_CLIMBERS.contains(id(e)); }
    static boolean ground(Mob m) { return m.getNavigation() instanceof GroundPathNavigation; }
    static boolean on() { return AiConfig.ENABLED.get(); }

    public static AiMind mind(Mob m) { return MINDS.computeIfAbsent(m, k -> new AiMind()); }
    public static AiMind peek(Mob m) { return MINDS.get(m); }

    public static void init() {
        NeoForge.EVENT_BUS.addListener(EncroachAi::onJoin);
        NeoForge.EVENT_BUS.addListener(EncroachAi::onChangeTarget);
        NeoForge.EVENT_BUS.addListener(EncroachAi::onMobTick);
        NeoForge.EVENT_BUS.addListener(EncroachAi::onServerTick);
        AiWorld.init();
        AiReact.init();
    }

    // ================================================================== K. 잠식 단계 표
    static int st() { return AiConfig.STAGE.get() ? Mth.clamp(stage, 0, 8) : 3; }
    /** 설정 목록 칸 (TOML 숫자는 Long/Double 로 올 수 있어 Number 로 읽음) */
    static double kd(List<?> l, double def) { int s = st(); return s < l.size() && l.get(s) instanceof Number n ? n.doubleValue() : def; }
    static int ki(List<?> l, int def) { int s = st(); return s < l.size() && l.get(s) instanceof Number n ? n.intValue() : def; }
    public static int stage() { return st(); }
    public static double senseMul() { return kd(AiConfig.K_SENSE.get(), 1.0); }
    public static int reactTicks() { return ki(AiConfig.K_REACT.get(), 9); }
    public static double memoryMul() { return kd(AiConfig.K_MEMORY.get(), 1.0); }
    public static int meleeTokens() { return ki(AiConfig.K_TOKENS.get(), 3); }
    public static int alertRadius() { return ki(AiConfig.K_ALERT.get(), 16); }
    /** K 공격 재사용 대기 배율 × L 팔 맞음 배율 — 공격 동작을 가진 몹이 재사용 대기를 정할 때 곱함 */
    public static double cooldownMul(Mob m) {
        double k = on() ? kd(AiConfig.K_COOLDOWN.get(), 1.0) : 1.0;
        AiMind d = peek(m);
        if (d != null && on() && AiConfig.HIT_ZONES.get() && m.level().getGameTime() < d.armUntil) k *= AiConfig.ARM_CD.get();
        return k;
    }
    /** L 팔 맞음: 예비 동작 +틱 */
    public static int windupExtra(Mob m) {
        AiMind d = peek(m);
        return d != null && on() && AiConfig.HIT_ZONES.get() && m.level().getGameTime() < d.armUntil ? AiConfig.ARM_WINDUP.get() : 0;
    }
    /** L 헤드샷 경직 · 몸 쌓기 등으로 지금 움직이거나 공격하면 안 되는지 */
    public static boolean frozen(Mob m) {
        AiMind d = peek(m);
        return d != null && (m.level().getGameTime() < d.stunUntil || d.pile != null && d.pile.puppeted(m));
    }

    // ================================================================== B. 감지
    static boolean night(Level l) { long t = l.getDayTime() % 24000L; return t >= 13000 && t < 23000; }
    static boolean bright(LivingEntity t) {
        if (t.level().getBrightness(LightLayer.BLOCK, t.blockPosition()) >= AiConfig.BRIGHT_LIGHT.get()) return true;
        return glows(t.getMainHandItem()) || glows(t.getOffhandItem());
    }
    static boolean glows(ItemStack s) { return !s.isEmpty() && s.getItem() instanceof BlockItem bi && bi.getBlock().defaultBlockState().getLightEmission() > 0; }
    static int stealth(LivingEntity t) {
        if (!(t instanceof Player p)) return 0;
        try { return Math.min(AiConfig.STEALTH_MAX.get(), Skills.level(p, Skill.STEALTH)); } catch (Throwable ex) { return 0; }
    }
    static double followRange(Mob m) { var a = m.getAttribute(Attributes.FOLLOW_RANGE); return a != null ? a.getValue() : AiConfig.SIGHT_RANGE.get(); }

    /** 시야 감지 거리 (대상 상태 · 빛 · 밤 · 은신 · 단계 반영) */
    public static double sightRange(Mob m, LivingEntity t) {
        double r = MobAi.sightBase(m) * senseMul();
        if (t.isCrouching()) r *= st() >= AiConfig.K_CROUCH.get() ? AiConfig.K_CROUCH_MUL.get() : AiConfig.CROUCH_MUL.get();
        boolean dark = m.level().getMaxLocalRawBrightness(t.blockPosition()) <= AiConfig.DARK_LIGHT.get();
        if (dark && !DARK_MOBS.contains(id(m))) r *= AiConfig.DARK_MUL.get();
        if (t.isInvisible()) r *= AiConfig.INVIS_MUL.get();
        if ((night(m.level()) || com.example.encroach.entity.infected.SporeDrifterEntity.veiled(m.level(), t.position())) && !bright(t)) r *= AiConfig.NIGHT_SIGHT.get();   // 포자 장막 아래 = 밤
        r *= Math.max(0, 1 - stealth(t) * AiConfig.STEALTH_SIGHT.get());
        return r;
    }

    /** 대상이 지금 보이는지: 거리 · 시야각(달리기 · 총 쏘기 중이면 무시) · 막힘. 1.5칸 안은 몸이 닿아 알아챔 */
    /** 하늘 몹 (날개 · 비행 길찾기 · 중력 없음) */
    public static boolean flier(Mob m) {
        return m instanceof net.minecraft.world.entity.FlyingMob || m.getNavigation() instanceof net.minecraft.world.entity.ai.navigation.FlyingPathNavigation || m.isNoGravity();
    }
    /** 비행 몹이 L 경직을 받는 순간 (하던 공격 취소 등) */
    public interface FlyingStun { void onAiStun(); }

    public static boolean canSee(Mob m, LivingEntity t) {
        if (t instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        if (t.getTags().contains("encroach:ignore")) return false;
        double dist = m.distanceTo(t);
        if (AiConfig.TOUCH_SENSE.get() && dist <= AiConfig.TOUCH_RANGE.get() && !NO_TOUCH.contains(id(m))) return true;   // (문서 밖) 몸이 닿음
        if (dist > sightRange(m, t)) return false;
        AiMind d = peek(m);
        long now = m.level().getGameTime();
        AiMind.Mem mem = d != null ? d.memory.get(t.getUUID()) : null;
        boolean loud = t.isSprinting() || mem != null && mem.gunUntil > now;
        boolean flier = m instanceof net.minecraft.world.entity.FlyingMob || m.getNavigation() instanceof net.minecraft.world.entity.ai.navigation.FlyingPathNavigation || m.isNoGravity();
        if (!loud && !flier) {                                                            // 하늘 몹은 맴돌며 옆을 보므로 시야각을 쓰지 않음 (거리 · 막힘만)
            Vec3 to = t.getEyePosition().subtract(m.getEyePosition());
            float yaw = m.getYHeadRot() * Mth.DEG_TO_RAD;
            Vec3 look = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
            Vec3 flat = new Vec3(to.x, 0, to.z);
            if (flat.lengthSqr() > 1e-4) {
                double cos = look.dot(flat.normalize());
                if (cos < Math.cos(Math.toRadians(MobAi.fov(m)))) return false;
            }
        }
        return m.hasLineOfSight(t);
    }

    /** 소리를 듣는 최대 배율 (검색 상자 크기용) */
    public static double maxHearingMul(ServerLevel l) { return senseMul() * Math.max(1, AiConfig.NIGHT_HEARING.get()); }

    /** 2-4 B 청각: 이 몹이 pos 의 소리를 듣는지 (밤 · 벽 · 물 · 은신 · 단계) — 들으면 기억 · 상태도 갱신 */
    public static boolean hears(PathfinderMob m, Vec3 pos, double radius, NoiseEvents.Kind kind, Entity source) {
        double r = radius * senseMul() * MobAi.hearingMul(m, kind);
        if (kind == NoiseEvents.Kind.STEP && source instanceof LivingEntity le) r *= Math.max(0, 1 - stealth(le) * AiConfig.STEALTH_STEP.get());
        if (night(m.level())) {
            boolean lit = source instanceof LivingEntity le ? bright(le) : m.level().getBrightness(LightLayer.BLOCK, BlockPos.containing(pos)) >= AiConfig.BRIGHT_LIGHT.get();
            if (!lit) r *= AiConfig.NIGHT_HEARING.get();
        }
        boolean srcWet = !m.level().getFluidState(BlockPos.containing(pos)).isEmpty();
        if (srcWet != m.isInWater() && (srcWet || m.isUnderWater())) return false;        // 물속 소리는 물속 몹만 (물 위 소리는 물속 몹이 못 들음)
        double d = m.position().distanceTo(pos);
        if (d > r) return false;
        int walls = walls(m.level(), pos, m.getEyePosition(), 6);
        if (walls > 0) r *= Math.pow(1 - AiConfig.WALL_LOSS.get(), walls);
        if (d > r) return false;
        if (!on()) return true;
        AiMind mind = mind(m);
        long now = m.level().getGameTime();
        if (m.getTarget() == null) { mind.alertedAt = now; mind.pendingReason = "소리: " + kind.name().toLowerCase(); }
        if (kind == NoiseEvents.Kind.GUNFIRE && source instanceof LivingEntity le) {
            AiMind.Mem mem = remember(mind, le, now);
            mem.gunUntil = now + 200;
        }
        if (source instanceof LivingEntity le) AiWorld.siegeHeard(m, mind, le, pos);
        MobAi.heard(m, mind, kind, source, pos, now);
        return true;
    }
    /** a → b 사이 단단한 블록 겹 수 (최대 cap) */
    static int walls(Level l, Vec3 a, Vec3 b, int cap) {
        int n = 0; BlockPos last = null;
        double len = a.distanceTo(b); int steps = (int) Math.ceil(len / 0.5);
        for (int i = 1; i < steps && n < cap; i++) {
            BlockPos p = BlockPos.containing(a.lerp(b, i / (double) steps));
            if (p.equals(last)) continue;
            last = p;
            if (l.getBlockState(p).isSolidRender(l, p)) n++;
        }
        return n;
    }

    // ================================================================== C. 기억 · 위협 점수
    static AiMind.Mem remember(AiMind d, LivingEntity t, long now) {
        AiMind.Mem mem = d.memory.get(t.getUUID());
        if (mem == null) {
            if (d.memory.size() >= AiConfig.MEMORY_SLOTS.get()) {                       // 가장 오래 못 본 대상을 지움
                UUID old = null; long oldest = Long.MAX_VALUE;
                for (var e : d.memory.entrySet()) if (e.getValue().lastSeen < oldest) { oldest = e.getValue().lastSeen; old = e.getKey(); }
                if (old != null) d.memory.remove(old);
            }
            mem = new AiMind.Mem(); mem.lastSeen = now; mem.lastPos = t.position();
            d.memory.put(t.getUUID(), mem);
        }
        return mem;
    }
    /** 위협 점수 = 준 피해 ×2 + 가까움(10 − 거리) + 소음(총성 +5, 10초) + 낮은 체력 +3 + 표식 +20 */
    public static double threat(Mob m, LivingEntity t) {
        AiMind d = peek(m);
        long now = m.level().getGameTime();
        AiMind.Mem mem = d != null ? d.memory.get(t.getUUID()) : null;
        double s = Math.max(0, AiConfig.T_NEAR.get() - m.distanceTo(t));
        if (mem != null) { s += mem.damage * AiConfig.T_DAMAGE.get(); if (mem.gunUntil > now) s += AiConfig.T_GUN.get(); }
        if (t.getHealth() <= t.getMaxHealth() * 0.5F) s += AiConfig.T_LOWHP.get();
        if (t.getPersistentData().getLong("encroach_mark_until") > now) s += AiConfig.T_MARK.get();
        return s + MobAi.threatBonus(m, t, now);
    }
    static boolean attacking(Mob m) { return LandInfectedHooks.striking(m); }

    // ================================================================== 대상 고르기 거르기 (B 감지 · K 반응 지연 · C 고정 · 세력 교전 · E 흩어짐)
    private static void onChangeTarget(LivingChangeTargetEvent e) {
        if (!on() || !(e.getEntity() instanceof Mob mob) || mob.level().isClientSide || !infected(mob)) return;
        if (e.getTargetType() != LivingChangeTargetEvent.LivingTargetType.MOB_TARGET) return;
        LivingEntity t = e.getNewAboutToBeSetTarget();
        AiMind d = mind(mob);
        long now = mob.level().getGameTime();
        LivingEntity cur = mob.getTarget();
        if (t == null) {                                                                   // 놓침 → SEARCH 준비
            if (cur != null && cur.isAlive()) AiWorld.lost(mob, d, cur, now);
            return;
        }
        if (infected(t)) { e.setCanceled(true); return; }                                  // 감염체끼리는 서로를 대상으로 삼지 않음 (바닐라 물려받은 목표 · 보복 · 경보 · 소리 · 포식 모두 여기서 걸림)
        if (bypass == mob) { bypass = null; accept(mob, d, t, cur, now, false); return; }
        if (t instanceof com.example.encroach.entity.npc.PmcEntity && !AiConfig.FACTION_WAR.get()) { e.setCanceled(true); return; }
        if (now < d.scatterUntil) { e.setCanceled(true); return; }
        if (cur == t) return;
        String id = id(mob);
        boolean own = OWN_TARGETING.contains(id) || boss(mob);
        boolean hurtBy = mob.getLastHurtByMob() == t;
        if (cur != null && cur.isAlive()) {
            if (attacking(mob)) { e.setCanceled(true); return; }                            // 공격 도중 대상 안 바꿈
            if (!own && now < d.lockUntil) { e.setCanceled(true); return; }
            if (!own && !hurtBy && threat(mob, t) < AiConfig.SWITCH_RATIO.get() * threat(mob, cur)) { e.setCanceled(true); return; }
        }
        if (!own && !hurtBy) {
            if (!canSee(mob, t)) { e.setCanceled(true); return; }
            if (!d.memory.containsKey(t.getUUID()) && cur == null) {                       // 처음 본 대상: 알아채는 동작 뒤 추격
                if (!t.getUUID().equals(d.pendingId)) {
                    d.pendingId = t.getUUID(); d.pendingAt = now + reactTicks();
                    d.pendingReason = "알아챔";
                    e.setCanceled(true); return;
                }
                if (now < d.pendingAt) { e.setCanceled(true); return; }
            }
        }
        accept(mob, d, t, cur, now, true);
    }

    static void accept(Mob mob, AiMind d, LivingEntity t, LivingEntity cur, long now, boolean alertOthers) {
        boolean first = !d.memory.containsKey(t.getUUID());
        AiMind.Mem mem = remember(d, t, now);
        mem.lastSeen = now; mem.lastPos = t.position();
        d.pendingId = null;
        d.lostAt = -1; d.giveupSince = 0; d.stuckFails = 0; d.detourTried = false;
        d.siegeTarget = null; d.scare = false;
        if (cur != null && cur != t) d.lockUntil = now + AiConfig.SWITCH_LOCK.get();
        d.pendingReason = cur == null ? (first ? "대상 발견" : "다시 봄") : "대상 바꿈 (위협 점수)";
        if (alertOthers && first && AiConfig.ALERT.get()) AiGroup.alert(mob, t, now);
    }

    /** 다른 코드(경보 · 우두머리 호출)가 거르기 없이 대상을 정함 */
    public static void forceTarget(Mob m, LivingEntity t) { bypass = m; m.setTarget(t); bypass = null; }

    // ================================================================== 몹 틱
    private static void onJoin(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide || !(e.getEntity() instanceof Mob m) || !infected(m)) return;
        CompoundTag pd = m.getPersistentData();
        if (pd.getBoolean(BodyPile.KEY)) { pd.remove(BodyPile.KEY); m.setNoAi(false); m.setNoGravity(false); }     // 몸 쌓기 도중 저장된 몹 풀기
        if (pd.contains(AiDebug.ORIG) && !AiConfig.DEBUG_AI.get()) AiDebug.restore(m, null);                  // debug_ai 켠 채 저장된 몹: 원래 디스폰 값으로
        if (!on()) return;
        if (m instanceof PathfinderMob pm && ground(m)) {
            boolean has = pm.goalSelector.getAvailableGoals().stream().anyMatch(w -> w.getGoal() instanceof InvestigateNoiseGoal);
            if (!has) pm.goalSelector.addGoal(6, new InvestigateNoiseGoal(pm));        // 모든 감염체가 소리 · 경보를 조사
            if (m.getNavigation() instanceof GroundPathNavigation gn) gn.setCanOpenDoors(true);   // 나무 문으로 길을 냄 (문은 못 열고 두드림)
            m.setPathfindingMalus(PathType.WATER, 8.0F);                               // D 노드 비용: 물 +8 · 가시덤불 +4
            m.setPathfindingMalus(PathType.DAMAGE_OTHER, 4.0F);
        }
    }

    private static void onServerTick(ServerTickEvent.Post e) {
        if (e.getServer().overworld() != null) stage = EncroachData.get(e.getServer()).phase();
        AiWorld.serverTick(e.getServer());
    }

    private static void onMobTick(EntityTickEvent.Post e) {
        if (!(e.getEntity() instanceof Mob m) || !(m.level() instanceof ServerLevel sl) || !m.isAlive() || !on() || !infected(m)) return;
        AiMind d = mind(m);
        long now = sl.getGameTime();
        // L 경직: 매 틱 움직임 멈춤
        if (now < d.stunUntil) {
            if (flier(m)) {                                                                  // 비행 몹: 공중에서 딱 멈추지 않게 — 경직이 걸린 순간 속도 ×0.3 한 번, 하던 공격 취소
                if (d.stunSeen != d.stunUntil) {
                    d.stunSeen = d.stunUntil;
                    m.setDeltaMovement(m.getDeltaMovement().scale(AiConfig.FLIER_STUN_SPEED.get()));
                    if (m instanceof FlyingStun fs) fs.onAiStun();
                }
            } else { m.getNavigation().stop(); m.setDeltaMovement(0, m.getDeltaMovement().y, 0); LandInfectedHooks.cancel(m); }
        }
        AiReact.tickBody(m, d, now);
        LivingEntity t = m.getTarget();
        // I 성능: 대상 없는 몹은 2틱(멀면 4틱)에 한 번
        if (t == null) {
            int every = sl.getNearestPlayer(m, AiConfig.FAR_PLAYER.get()) == null ? 4 : 2;
            if ((m.tickCount + m.getId()) % every != 0) { derive(m, d, now); return; }
        }
        if (t != null && t.isAlive()) {
            AiMind.Mem mem = remember(d, t, now);
            if (m.getSensing().hasLineOfSight(t)) { mem.lastSeen = now; mem.lastPos = t.position(); d.lastTargetVel = t.getDeltaMovement(); }
            d.lastTargetId = t.getUUID(); d.lastTargetPos = t.position();
            if (!boss(m)) AiWorld.tickChase(m, d, t, now);
        } else {
            if (d.pendingId != null && now >= d.pendingAt) {                              // 반응 지연 끝
                Entity pe = sl.getEntity(d.pendingId);
                if (pe instanceof LivingEntity le && le.isAlive() && canSee(m, le)) forceTarget(m, le);
                d.pendingId = null;
            } else if (d.pendingId != null) {
                Entity pe = sl.getEntity(d.pendingId);
                if (pe != null) m.getLookControl().setLookAt(pe, 40, 40);                // 고개 돌림 · 멈칫
                m.getNavigation().stop();
            }
            AiWorld.tickIdle(m, d, now);
        }
        // 기억 정리 (30초 × 단계)
        long keep = (long) (MobAi.memorySeconds(m) * 20 * memoryMul());
        d.memory.values().removeIf(mm -> now - mm.lastSeen > keep);
        MobAi.tick(m, d, now);
        derive(m, d, now);
        if (AiConfig.DEBUG_AI.get() || d.debugNamed || m.getPersistentData().contains(AiDebug.ORIG)) AiDebug.tick(m, d, now);
    }

    // ================================================================== A. 상태 (몹의 행동에서 읽어 기록 — 동작은 각 몹 Goal)
    static void derive(Mob m, AiMind d, long now) {
        AiState s;
        LivingEntity t = m.getTarget();
        CompoundTag pd = m.getPersistentData();
        boolean noise = pd.contains(NoiseEvents.KEY_UNTIL) && pd.getLong(NoiseEvents.KEY_UNTIL) > now;
        if (now < d.stunUntil) s = AiState.STUNNED;
        else if (d.pile != null || d.scare || d.doorPos != null || d.glassPos != null) s = AiState.SPECIAL;
        else if (t != null && attacking(m)) s = AiState.ATTACK;
        else if (t != null) s = AiState.CHASE;
        else if (d.siegeTarget != null) s = AiState.SEARCH;
        else if (d.lostAt >= 0 && now - d.lostAt < MobAi.searchSeconds(m) * 20 * memoryMul()) s = AiState.SEARCH;
        else if (noise && d.alertedAt >= 0 && now - d.alertedAt < 10) s = AiState.ALERT;
        else if (noise) s = AiState.INVESTIGATE;
        else if (m.getNavigation().isInProgress()) s = AiState.WANDER;
        else s = AiState.IDLE;
        if (s != d.state) {
            d.log(now, d.state, s, d.pendingReason);
            d.pendingReason = null;
            d.state = s; d.stateSince = now;
        }
    }
}
