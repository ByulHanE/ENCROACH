package com.example.encroach.ai;

import com.example.encroach.AiConfig;
import com.example.encroach.EncroachMod;
import com.example.encroach.core.NoiseEvents;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.entity.infected.LandInfectedHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 2-4 C 같은 편 피해 없음 · 위협(준 피해) / B 소리 사건(발소리 · 착지 · 블록 부수기 · 문 · 폭발) / L 맞은 부위 반응
 * / H 헤엄 · 가축 재탄생 / E 우두머리 죽음 / F 보스 원거리 · 근접 플레이어 / 몸 쌓기 무너짐.
 */
public final class AiReact {
    private AiReact() {}

    static final ResourceLocation LEG = EncroachMod.id("ai_leg_slow"), SWIM = EncroachMod.id("ai_swim_slow");
    /** 같은 편 공격 예외: 지키닌키의 시체 포식 · 장로의 광폭화 삼키기 (+ 보스 · 츠치코로비 흡수) */
    static final Set<String> FRIENDLY_FIRE_OK = Set.of("corpse_glutton", "abyssal_elder", "colony_mother", "giant_parasite", "tsuchikorobi");

    static void init() {
        NeoForge.EVENT_BUS.addListener(AiReact::onIncoming);
        NeoForge.EVENT_BUS.addListener(AiReact::onDamaged);
        NeoForge.EVENT_BUS.addListener(AiReact::onDeath);
        NeoForge.EVENT_BUS.addListener(AiReact::onExplode);
        NeoForge.EVENT_BUS.addListener(AiReact::onBreak);
        NeoForge.EVENT_BUS.addListener(AiReact::onInteract);
        NeoForge.EVENT_BUS.addListener(AiReact::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(AiReact::onFall);
    }
    static boolean on() { return AiConfig.ENABLED.get(); }

    // ================================================================== C 같은 편끼리 공격 판정 · 폭발 · 가스 피해 없음
    private static void onIncoming(LivingIncomingDamageEvent e) {
        if (!on() || e.getEntity().level().isClientSide) return;
        Entity src = e.getSource().getEntity();
        if (src == null || src == e.getEntity() || !EncroachAi.infected(src) || !EncroachAi.infected(e.getEntity())) return;
        if (FRIENDLY_FIRE_OK.contains(EncroachAi.id(src))) return;
        e.setCanceled(true);
    }

    // ================================================================== 맞음: 위협 · L 부위 · 몸 쌓기 무너짐 · F 보스
    static final Map<Integer, Map<UUID, long[]>> BOSS_HITS = new HashMap<>();             // 보스 id → (플레이어 → [틱, 거리×10])

    private static void onDamaged(LivingDamageEvent.Post e) {
        if (!on() || !(e.getEntity() instanceof Mob m) || !(m.level() instanceof ServerLevel sl) || !EncroachAi.infected(m) || e.getNewDamage() <= 0) return;
        long now = sl.getGameTime();
        AiMind d = EncroachAi.mind(m);
        DamageSource src = e.getSource();
        if (src.getEntity() instanceof LivingEntity att) {
            AiMind.Mem mem = EncroachAi.remember(d, att, now);
            mem.damage += e.getNewDamage();
            if (EncroachAi.boss(m) && att instanceof ServerPlayer)
                BOSS_HITS.computeIfAbsent(m.getId(), k -> new HashMap<>()).put(att.getUUID(), new long[]{now, (long) (m.distanceTo(att) * 10)});
        }
        BodyPile pile = BodyPile.of(m);
        if (pile != null && src.getEntity() != null) pile.collapseAbove(m);
        if (AiConfig.HIT_ZONES.get() && !EncroachAi.boss(m)) hitZone(m, d, src, now);
    }

    // ---------------------------------------------------------------- L 맞은 부위
    enum Zone { HEAD, ARM, TORSO, LEG }

    static Zone zoneOf(Mob m, DamageSource src) {
        AABB bb = m.getBoundingBox();
        Vec3 p = null;
        Entity direct = src.getDirectEntity();
        if (direct != null && !(direct instanceof LivingEntity)) p = direct.position();     // 총알(TaCZ) · 화살: 맞은 순간 위치
        else if (src.getEntity() instanceof LivingEntity att) {                               // 근접: 시선이 히트박스에 닿는 점
            Vec3 eye = att.getEyePosition();
            p = bb.inflate(0.1).clip(eye, eye.add(att.getLookAngle().scale(8))).orElse(null);
        }
        if (p == null) return Zone.TORSO;
        double h = Mth.clamp((p.y - bb.minY) / Math.max(0.1, bb.getYsize()), 0, 1);
        if (h >= 1 - AiConfig.HEAD_FRACTION.get()) return Zone.HEAD;
        if (h < AiConfig.LEG_FRACTION.get()) return Zone.LEG;
        float yr = m.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 right = new Vec3(-Mth.cos(yr), 0, -Mth.sin(yr));
        double lat = p.subtract(bb.getCenter()).dot(right) / Math.max(0.05, m.getBbWidth() * 0.5);
        if (Math.abs(lat) > 1 - 2 * AiConfig.ARM_FRACTION.get()) return Zone.ARM;
        return Zone.TORSO;
    }

    static void hitZone(Mob m, AiMind d, DamageSource src, long now) {
        if (src.getEntity() == null && src.getDirectEntity() == null) return;
        Zone z = zoneOf(m, src);
        String id = EncroachAi.id(m);
        if (z == Zone.LEG && EncroachAi.NO_LEGS.contains(id)) z = Zone.TORSO;
        if (z == Zone.ARM && EncroachAi.NO_ARMS.contains(id)) z = Zone.TORSO;
        long dur = (long) (AiConfig.ZONE_SECONDS.get() * 20);
        switch (z) {
            case HEAD -> {                                                                   // 경직 0.5초 (3초 동안 다시 안 걸림) · 공격 취소
                if (now < d.headImmuneUntil) return;
                d.stunUntil = now + AiConfig.HEADSHOT_STUN.get();
                d.headImmuneUntil = d.stunUntil + AiConfig.HEADSHOT_IMMUNE.get();
                d.pendingReason = "헤드샷 경직";
                LandInfectedHooks.cancel(m);
                m.getNavigation().stop();
            }
            case ARM -> d.armUntil = now + dur;                                              // 공격 재사용 +25% · 예비 +3틱
            case LEG -> {                                                                    // 절뚝임 −30% (다시 맞으면 −40%)
                d.legLevel = now < d.legUntil ? AiConfig.LEG_SLOW_MAX.get() : AiConfig.LEG_SLOW.get();
                d.legUntil = now + dur;
                AttributeInstance sp = m.getAttribute(Attributes.MOVEMENT_SPEED);
                if (sp != null) { sp.removeModifier(LEG); sp.addTransientModifier(new AttributeModifier(LEG, -d.legLevel, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)); }
            }
            default -> {}
        }
    }

    /** 매 틱: 다리 반응 끝 · H 지상 감염체 헤엄 ×0.5 */
    static void tickBody(Mob m, AiMind d, long now) {
        AttributeInstance sp = m.getAttribute(Attributes.MOVEMENT_SPEED);
        if (sp == null) return;
        if (d.legUntil > 0 && now >= d.legUntil) { d.legUntil = 0; sp.removeModifier(LEG); }
        boolean swim = EncroachAi.ground(m) && m.isInWater() && !EncroachAi.boss(m);
        if (swim != d.swimMod) {
            d.swimMod = swim;
            sp.removeModifier(SWIM);
            if (swim) sp.addTransientModifier(new AttributeModifier(SWIM, AiConfig.SWIM_MUL.get() - 1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    // ================================================================== F 보스 — 거리별 기술 가중 (보스 기술 고르기에서 부름)
    /** 멀리서 쏘는 플레이어(10칸 밖, 5초 안에 맞힘) → 원거리 기술 ×2, 붙은 플레이어(4칸 안) → 근접 기술 ×2. 원거리 기술이 없는 보스는 돌진 · 이동 ×2 */
    public static double bossWeight(Mob boss, LivingEntity t, boolean ranged, boolean gapCloser) {
        if (!on()) return 1;
        double dist = boss.distanceTo(t);
        if (dist <= AiConfig.BOSS_NEAR.get()) return ranged ? 1 : AiConfig.BOSS_WEIGHT.get();
        long now = boss.level().getGameTime();
        Map<UUID, long[]> h = BOSS_HITS.get(boss.getId());
        long[] r = h == null ? null : h.get(t.getUUID());
        boolean sniper = r != null && now - r[0] <= 100 && r[1] / 10.0 >= AiConfig.BOSS_FAR.get();
        if (sniper && (ranged || gapCloser)) return AiConfig.BOSS_WEIGHT.get();
        return 1;
    }
    /** 원거리 기술 차례에 노릴 '멀리서 쏘는 플레이어' (없으면 null) */
    public static LivingEntity bossSniper(Mob boss) {
        Map<UUID, long[]> h = BOSS_HITS.get(boss.getId());
        if (h == null || !(boss.level() instanceof ServerLevel sl)) return null;
        long now = sl.getGameTime();
        for (var e : h.entrySet()) if (now - e.getValue()[0] <= 100 && e.getValue()[1] / 10.0 >= AiConfig.BOSS_FAR.get() && sl.getEntity(e.getKey()) instanceof LivingEntity le && le.isAlive()) return le;
        return null;
    }

    // ================================================================== 죽음: 가축 재탄생 · 우두머리 · 몸 쌓기
    record Rebirth(ResourceKey<Level> dim, Vec3 pos, int kind, long at, float yRot) {}
    static final List<Rebirth> REBIRTH = new ArrayList<>();

    private static void onDeath(LivingDeathEvent e) {
        if (!on() || !(e.getEntity().level() instanceof ServerLevel sl) || e.isCanceled()) return;
        LivingEntity dead = e.getEntity();
        if (dead instanceof Mob m && EncroachAi.infected(m)) {
            BodyPile pile = BodyPile.of(m);
            if (pile != null) pile.collapseAbove(m);
            if (EncroachAi.id(m).equals("infected_golem")) AiGroup.leaderDied(m);
            BOSS_HITS.remove(m.getId());
            return;
        }
        // H 가축 재탄생: 감염체에게 죽은 양 · 소 · 돼지 · 닭만 (플레이어 · NPC 가 죽인 것은 아님)
        Entity killer = e.getSource().getEntity();
        if (!AiConfig.LIVESTOCK.get() || killer == null || !EncroachAi.infected(killer)) return;
        EntityType<?> t = dead.getType();
        int kind = t == EntityType.SHEEP ? 0 : t == EntityType.COW ? 1 : t == EntityType.PIG ? 2 : t == EntityType.CHICKEN ? 3 : -1;
        if (kind < 0) return;
        double chance = Math.min(AiConfig.LIVESTOCK_MAX.get(), AiConfig.LIVESTOCK_CHANCE.get() + AiConfig.LIVESTOCK_PER.get() * EncroachAi.st());
        if (dead.getRandom().nextDouble() >= chance) return;
        REBIRTH.add(new Rebirth(sl.dimension(), dead.position(), kind, sl.getGameTime() + AiConfig.LIVESTOCK_DELAY.get(), dead.getYRot()));
    }

    static void serverTick(MinecraftServer server, long now) {
        for (Iterator<Rebirth> it = REBIRTH.iterator(); it.hasNext(); ) {
            Rebirth r = it.next();
            ServerLevel l = server.getLevel(r.dim());
            if (l == null || !l.isLoaded(BlockPos.containing(r.pos()))) { it.remove(); continue; }
            if (now < r.at()) {                                                              // 3초 경련: 피 · 진홍 촉수 입자
                if ((now & 3) == 0) l.sendParticles(new DustParticleOptions(new Vector3f(0.5F, 0.02F, 0.06F), 1.2F), r.pos().x, r.pos().y + 0.4, r.pos().z, 4, 0.3, 0.2, 0.3, 0);
                continue;
            }
            it.remove();
            EntityType<? extends Mob> type = switch (r.kind()) {
                case 0 -> ModEntities.INFECTED_SHEEP.get(); case 1 -> ModEntities.INFECTED_COW.get();
                case 2 -> ModEntities.INFECTED_HOG.get(); default -> ModEntities.INFECTED_CHICKEN.get();
            };
            Mob m = type.create(l);
            if (m == null) continue;
            m.moveTo(r.pos().x, r.pos().y, r.pos().z, r.yRot(), 0);
            l.addFreshEntity(m);
            l.playSound(null, m.blockPosition(), net.minecraft.sounds.SoundEvents.ZOMBIE_VILLAGER_CURE, net.minecraft.sounds.SoundSource.HOSTILE, 1.0F, 0.6F);
        }
    }

    // ================================================================== B 소리 사건
    private static void onExplode(ExplosionEvent.Detonate e) {
        if (!on() || !(e.getLevel() instanceof ServerLevel sl)) return;
        Vec3 c = e.getExplosion().center();
        NoiseEvents.emit(sl, c, AiConfig.N_EXPLOSION.get(), NoiseEvents.Kind.EXPLOSION, e.getExplosion().getDirectSourceEntity());
        BodyPile.explosion(sl, c, e.getExplosion().radius());                                 // 폭발은 더미 전체를 무너뜨림
    }
    private static void onBreak(BlockEvent.BreakEvent e) {
        if (!on() || !(e.getLevel() instanceof ServerLevel sl) || e.getPlayer() == null) return;
        NoiseEvents.emit(sl, Vec3.atCenterOf(e.getPos()), AiConfig.N_BREAK.get(), NoiseEvents.Kind.BLOCK_BREAK, e.getPlayer());
    }
    private static void onInteract(PlayerInteractEvent.RightClickBlock e) {
        if (!on() || !(e.getLevel() instanceof ServerLevel sl)) return;
        var b = sl.getBlockState(e.getPos()).getBlock();
        if (b instanceof DoorBlock || b instanceof TrapDoorBlock || b instanceof FenceGateBlock)
            NoiseEvents.emit(sl, Vec3.atCenterOf(e.getPos()), AiConfig.N_DOOR.get(), NoiseEvents.Kind.DOOR, e.getEntity());
    }
    static final Map<UUID, Vec3> STEP = new HashMap<>();
    /** 발소리: 빠른 달리기 14(6틱마다) · 달리기 8 · 걷기 4(10틱마다) · 웅크림 0 (은신은 hears 에서) */
    private static void onPlayerTick(PlayerTickEvent.Post e) {
        if (!on() || !(e.getEntity() instanceof ServerPlayer p)) return;
        boolean fast = com.example.encroach.survival.Survival.fastRunning(p);
        if (p.tickCount % (fast ? 6 : 10) != 0) return;
        Vec3 last = STEP.put(p.getUUID(), p.position());
        if (last == null || !p.onGround() || p.isCrouching() || p.isSpectator() || p.isCreative()) return;
        double moved = last.subtract(p.position()).horizontalDistance();
        if (moved < (fast ? 0.2 : 0.3)) return;
        double r = fast ? AiConfig.N_FASTRUN.get() : p.isSprinting() ? AiConfig.N_SPRINT.get() : AiConfig.N_WALK.get();
        NoiseEvents.emit(p.serverLevel(), p.position(), r, NoiseEvents.Kind.STEP, p);
    }
    private static void onFall(LivingFallEvent e) {
        if (!on() || !(e.getEntity() instanceof ServerPlayer p) || e.getDistance() < 3 || p.isCrouching()) return;
        NoiseEvents.emit(p.serverLevel(), p.position(), AiConfig.N_LAND.get(), NoiseEvents.Kind.STEP, p);
    }
}
