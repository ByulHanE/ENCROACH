package com.example.encroach.entity.infected;

import net.minecraft.world.phys.Vec3;

import com.example.encroach.core.HostTakeover;
import com.example.encroach.entity.ModEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.EnumSet;
import java.util.List;

/**
 * 머리 기생체: 숙주가 죽을 때 떨어져 나온 머리가 촉수 다리로 기어 다님.
 * 빠르지만 사람을 공격하지 않음. 플레이어를 피해 도망가며 새 숙주(주민, 떠돌이 상인)를 찾아,
 * 닿으면 파고들어 사라지고, 그 숙주는 5초 뒤 감염 인간이 됨 (HostTakeover).
 */
public class HeadCrawlerEntity extends Monster {
    public HeadCrawlerEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 8.0)
                .add(Attributes.MOVEMENT_SPEED, 0.34)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.ATTACK_DAMAGE, 0.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        if (com.example.encroach.AiConfig.ENABLED.get()) {
            // 2단계 AI 상세: 싸우지 않음 — SEEK(숙주 쪽) ↔ FLEE(위협 6칸 안: 위협 반대 + 숙주 쪽 섞음) → INFEST, 숙주가 없으면 어두운 곳에 숨어 대기
            this.goalSelector.addGoal(1, new FleeMixGoal(this));
            this.goalSelector.addGoal(2, new SeekHostGoal(this));
            this.goalSelector.addGoal(3, new HideGoal(this));
        } else {
            // 플레이어가 가까이(6칸) 오면 도망. 숙주를 쫓는 중에도 플레이어가 바짝 붙으면 일단 피함
            this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Player.class, 6.0F, 1.0, 1.4,
                    p -> !((Player) p).isCreative() && !p.isSpectator()));
            this.goalSelector.addGoal(2, new SeekHostGoal(this));
            this.goalSelector.addGoal(3, new SeekVillageGoal(this));
        }
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.9));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
    }

    /** 위협: 플레이어(크리에이티브 · 관전 제외) · 무장 NPC (쓰러져 숙주 후보가 된 NPC 는 위협이 아님) */
    public static boolean isThreat(LivingEntity e) {
        if (e instanceof Player p) return !p.isCreative() && !p.isSpectator() && p.isAlive();
        return e instanceof com.example.encroach.entity.npc.PmcEntity n && n.isAlive() && !n.civilian() && !isHost(e);
    }

    /** 갈라진 머리 기생체는 숙주가 이 거리 안이면 위협이 있어도 돌진 */
    protected double chargeRange() { return 0; }

    LivingEntity nearestHost(double r) {
        LivingEntity best = null; double bd = r * r;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(r, 8, r), e -> isHost(e) && !isIgnored(e))) {
            double d = this.distanceToSqr(e);
            if (d < bd && (d < 64 || this.hasLineOfSight(e))) { bd = d; best = e; }
        }
        return best;
    }

    /** FLEE: 위협이 6칸 안이면 위협 반대쪽 + 숙주 쪽을 섞은 방향으로 (12칸 안 위협만 셈) */
    static class FleeMixGoal extends Goal {
        private final HeadCrawlerEntity mob; private LivingEntity threat; private int repath;
        FleeMixGoal(HeadCrawlerEntity mob) { this.mob = mob; setFlags(EnumSet.of(Flag.MOVE)); }
        @Override public boolean canUse() {
            double r = com.example.encroach.AiConfig.HC_THREAT.get(), flee = com.example.encroach.AiConfig.HC_FLEE.get();
            threat = null; double bd = flee * flee;
            for (LivingEntity e : mob.level().getEntitiesOfClass(LivingEntity.class, mob.getBoundingBox().inflate(r), HeadCrawlerEntity::isThreat)) {
                double d = mob.distanceToSqr(e);
                if (d < bd) { bd = d; threat = e; }
            }
            if (threat == null) return false;
            double charge = mob.chargeRange();
            if (charge > 0 && mob.nearestHost(charge) != null) return false;               // 갈라진 머리 기생체: 숙주 돌진 우선
            return true;
        }
        @Override public boolean canContinueToUse() { return threat != null && threat.isAlive() && mob.distanceTo(threat) < com.example.encroach.AiConfig.HC_FLEE.get() + 2; }
        @Override public void start() { repath = 0; }
        @Override public void tick() {
            if (--repath > 0) return;
            repath = 8;
            Vec3 away = mob.position().subtract(threat.position()).multiply(1, 0, 1);
            away = away.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : away.normalize();
            LivingEntity host = mob.nearestHost(com.example.encroach.AiConfig.HC_HOST.get());
            Vec3 dir = away;
            if (host != null) {
                Vec3 to = host.position().subtract(mob.position()).multiply(1, 0, 1);
                if (to.lengthSqr() > 1e-4) { double k = com.example.encroach.AiConfig.HC_FLEE_HOST.get(); dir = away.scale(1 - k).add(to.normalize().scale(k)).normalize(); }
            }
            Vec3 goal = mob.position().add(dir.scale(6));
            mob.getNavigation().moveTo(goal.x, goal.y, goal.z, 1.4);
        }
        @Override public void stop() { threat = null; }
    }

    /** 숙주 후보가 없으면 어두운 곳(빛 4 이하)에 숨어 대기 — 말라 죽지 않음 (Q-019) */
    static class HideGoal extends Goal {
        private final HeadCrawlerEntity mob; private net.minecraft.core.BlockPos spot; private int cd;
        HideGoal(HeadCrawlerEntity mob) { this.mob = mob; setFlags(EnumSet.of(Flag.MOVE)); }
        @Override public boolean canUse() {
            if (--cd > 0) return false;
            cd = 100;
            if (mob.nearestHost(com.example.encroach.AiConfig.HC_HOST.get()) != null) return false;
            int lim = com.example.encroach.AiConfig.HC_HIDE_LIGHT.get();
            if (mob.level().getMaxLocalRawBrightness(mob.blockPosition()) <= lim) { spot = mob.blockPosition(); return true; }   // 이미 숨음
            int r = com.example.encroach.AiConfig.HC_HIDE_RADIUS.get();
            for (int i = 0; i < 24; i++) {
                net.minecraft.core.BlockPos p = mob.blockPosition().offset(mob.getRandom().nextInt(r * 2 + 1) - r, mob.getRandom().nextInt(7) - 3, mob.getRandom().nextInt(r * 2 + 1) - r);
                if (mob.level().getBlockState(p).isAir() && mob.level().getBlockState(p.below()).isSolid() && mob.level().getMaxLocalRawBrightness(p) <= lim) { spot = p; return true; }
            }
            return false;
        }
        @Override public boolean canContinueToUse() { return spot != null && mob.nearestHost(com.example.encroach.AiConfig.HC_HOST.get()) == null; }
        @Override public void start() { mob.getNavigation().moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 1.0); }
        @Override public void tick() { if (mob.getNavigation().isDone()) mob.getNavigation().stop(); }        // 도착하면 꼼짝 않고 기다림 (IDLE)
        @Override public void stop() { spot = null; }
    }

    /** 감염체끼리는 같은 편 */
    @Override
    public boolean isAlliedTo(net.minecraft.world.entity.Entity other) {
        return InfectedHumanEntity.isInfected(other) || super.isAlliedTo(other);
    }

    /** 이 기생체가 파고든 숙주가 무엇으로 변하는지 */
    protected EntityType<? extends net.minecraft.world.entity.Mob> hostInto() {
        return ModEntities.INFECTED_HUMAN.get();
    }

    /** 모델 애니메이션용 (공격 자세가 없어서 항상 0) */
    public float getAggroAnim(float partialTick) { return 0.0F; }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && this.level() instanceof ServerLevel level) Gore.bleed(level, this, amount);
        return hurt;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel level) Gore.burst(level, this);
    }

    /** 갈 길이 없어 포기한 숙주 (30초 동안 무시) */
    private final java.util.Map<java.util.UUID, Long> ignored = new java.util.HashMap<>();
    void ignore(LivingEntity e) { ignored.put(e.getUUID(), this.level().getGameTime() + 600); }
    boolean isIgnored(LivingEntity e) {
        Long until = ignored.get(e.getUUID());
        return until != null && until > this.level().getGameTime();
    }

    /**
     * 근처(48칸)에 숙주가 없으면 마을 쪽으로 이동: 128칸 안의 가장 가까운 침대(주민의 집)를 향해 감.
     * 마을도 없으면 평소처럼 배회.
     */
    static class SeekVillageGoal extends Goal {
        private final HeadCrawlerEntity mob;
        private net.minecraft.core.BlockPos target;
        private int cooldown;

        SeekVillageGoal(HeadCrawlerEntity mob) {
            this.mob = mob;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (--cooldown > 0 || !(mob.level() instanceof ServerLevel level)) return false;
            cooldown = 200;
            target = level.getPoiManager().findClosest(h -> h.is(net.minecraft.world.entity.ai.village.poi.PoiTypes.HOME),
                    mob.blockPosition(), 128, net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy.ANY).orElse(null);
            return target != null && !target.closerThan(mob.blockPosition(), 12);
        }

        @Override
        public boolean canContinueToUse() {
            return target != null && !mob.getNavigation().isDone() && !target.closerThan(mob.blockPosition(), 12);
        }

        @Override
        public void start() {
            mob.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 1.0);
        }

        @Override
        public void stop() {
            target = null;
        }
    }

    /** 새 숙주가 될 수 있는 생물: 주민 · 떠돌이 상인 · 시민 NPC · (Q-018) 체력 30% 이하로 쓰러진 무장 NPC */
    public static boolean isHost(LivingEntity e) {
        if (!e.isAlive() || HostTakeover.isTaken(e)) return false;
        if (e instanceof AbstractVillager) return true;
        if (!com.example.encroach.AiConfig.ENABLED.get()) return false;
        if (e instanceof com.example.encroach.entity.npc.PmcEntity n)
            return n.civilian() || n.getHealth() <= n.getMaxHealth() * com.example.encroach.AiConfig.HC_NPC_HP.get();
        return false;
    }

    /** 가장 가까운 숙주에게 달려가 닿으면 파고듦 */
    static class SeekHostGoal extends Goal {
        private final HeadCrawlerEntity mob;
        private LivingEntity host;
        private int repath, searchCooldown, stuckTicks;
        private double lastDist;

        SeekHostGoal(HeadCrawlerEntity mob) {
            this.mob = mob;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (--searchCooldown > 0) return false;      // 약 1초마다 주변 48칸을 훑어봄
            searchCooldown = 10;
            double hr = com.example.encroach.AiConfig.ENABLED.get() ? com.example.encroach.AiConfig.HC_HOST.get() : 48.0;   // 2단계: 숙주 후보 24칸 (시야)
            List<LivingEntity> list = mob.level().getEntitiesOfClass(LivingEntity.class, mob.getBoundingBox().inflate(hr, 16.0, hr),
                    e -> isHost(e) && !mob.isIgnored(e) && (!com.example.encroach.AiConfig.ENABLED.get() || mob.distanceToSqr(e) < 64 || mob.hasLineOfSight(e)));
            host = null;
            double best = Double.MAX_VALUE;
            for (LivingEntity e : list) {
                double d = mob.distanceToSqr(e);
                if (d < best) { best = d; host = e; }
            }
            return host != null;
        }

        @Override
        public void start() {
            repath = 0; stuckTicks = 0; lastDist = Double.MAX_VALUE;
        }

        @Override
        public boolean canContinueToUse() {
            return host != null && isHost(host) && mob.distanceToSqr(host) < 56 * 56 && !mob.isIgnored(host);
        }

        @Override
        public void tick() {
            mob.getLookControl().setLookAt(host, 30, 30);
            if (--repath <= 0) {
                repath = 10;
                mob.getNavigation().moveTo(host, 1.2);
                // 5초 동안 전혀 가까워지지 못하면(갈 길이 없음) 그 숙주는 30초 동안 포기
                double d = mob.distanceToSqr(host);
                if (d < lastDist - 0.5) { lastDist = d; stuckTicks = 0; } else if ((stuckTicks += 10) >= 100) { mob.ignore(host); return; }
            }
            if (mob.distanceToSqr(host) < 1.4 * 1.4 && mob.level() instanceof ServerLevel level) {
                HostTakeover.begin(level, host, mob.hostInto());
                level.playSound(null, host.blockPosition(), SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, 1.2F, 0.6F);
                Gore.bleed(level, host, 4.0F);
                mob.discard();                                       // 숙주 안으로 파고들어 사라짐
            }
        }

        @Override
        public void stop() {
            host = null;
            mob.getNavigation().stop();
        }
    }
}
