package com.example.encroach.entity.infected;

import com.example.encroach.entity.ModEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/**
 * 숙주체 '감염 인간'. 좀비 AI 를 쓰되 아기·장비·물 변신 없음, 가축도 사냥함.
 * 때리면 균사 침투가 쌓이고(EncroachEvents), 총소리를 들으면 몰려옴(hears_gunfire 태그).
 * 감염된 채 죽은 플레이어와 주민은 이 몹으로 되살아남(Reanimation).
 */
public class InfectedHumanEntity extends Zombie implements InfectedHumanAnimated {
    public InfectedHumanEntity(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
        this.setCanPickUpLoot(false);
    }

    // 새 모델(2026-12-14 교체) 애니메이션 상태 — 클라이언트에서 재생
    private final net.minecraft.world.entity.AnimationState idleState = new net.minecraft.world.entity.AnimationState();
    private final net.minecraft.world.entity.AnimationState aggroState = new net.minecraft.world.entity.AnimationState();
    private final net.minecraft.world.entity.AnimationState attackState = new net.minecraft.world.entity.AnimationState();
    private final net.minecraft.world.entity.AnimationState hurtState = new net.minecraft.world.entity.AnimationState();
    private final net.minecraft.world.entity.AnimationState deathState = new net.minecraft.world.entity.AnimationState();
    private boolean prevSwinging;   // 공격 휘두름 시작 감지용
    private int prevHurtTime;       // 피격 시작 감지용

    /** 클라이언트 애니메이션용: 공격 자세(0~1)를 몇 틱에 걸쳐 부드럽게 (변종 모델들이 씀) */
    private float aggroAnim, aggroAnimO;
    public float getAggroAnim(float partialTick) {
        return net.minecraft.util.Mth.lerp(net.minecraft.util.Mth.clamp(partialTick, 0.0F, 1.0F), aggroAnimO, aggroAnim);
    }

    @Override public net.minecraft.world.entity.AnimationState idleAnimationState() { return idleState; }
    @Override public net.minecraft.world.entity.AnimationState aggroAnimationState() { return aggroState; }
    @Override public net.minecraft.world.entity.AnimationState attackAnimationState() { return attackState; }
    @Override public net.minecraft.world.entity.AnimationState hurtAnimationState() { return hurtState; }
    @Override public net.minecraft.world.entity.AnimationState deathAnimationState() { return deathState; }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            // 변종 모델용 공격 자세 부드러움
            aggroAnimO = aggroAnim;
            aggroAnim += ((this.isAggressive() ? 1.0F : 0.0F) - aggroAnim) * 0.12F;
            // 살아 있는 동안 기본(idle) · 쫓을 때 공격 태세(aggro)
            this.idleState.startIfStopped(this.tickCount);
            if (this.isAggressive()) this.aggroState.startIfStopped(this.tickCount);
            else this.aggroState.stop();
            // 휘두르기 시작 틱에 공격 애니메이션 (서버가 보낸 휘두름이 클라에서 swinging 으로 켜짐)
            if (this.swinging && !this.prevSwinging) this.attackState.start(this.tickCount);
            this.prevSwinging = this.swinging;
            // 피격 시작 틱에 피격 애니메이션
            if (this.hurtTime > 0 && this.prevHurtTime == 0) this.hurtState.start(this.tickCount);
            this.prevHurtTime = this.hurtTime;
            // 죽는 순간 사망 애니메이션 (몸이 3초 남음 → tickDeath)
            if (this.deathTime == 1) this.deathState.start(this.tickCount);
        }
    }

    // 사망 동작(46틱)이 끝까지 보이도록 몸을 3초(60틱) 남김
    @Override
    protected void tickDeath() {
        ++this.deathTime;
        if (this.deathTime >= 60 && !this.level().isClientSide() && !this.isRemoved()) {
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.remove(net.minecraft.world.entity.Entity.RemovalReason.KILLED);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Zombie.createAttributes()
                .add(Attributes.MAX_HEALTH, 26.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.ARMOR, 2.0)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    protected com.example.encroach.entity.infected.ai.SearchLastKnownGoal searchGoal;

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // 좀비 기본 공격 AI 를 감염체용 추격 AI 로 바꿈 (멀면 달리고 가까우면 걷기, 둘러싸기, 막히면 다른 길)
        this.goalSelector.getAvailableGoals().removeIf(w -> w.getGoal() instanceof net.minecraft.world.entity.ai.goal.ZombieAttackGoal);
        this.goalSelector.addGoal(2, createChaseGoal());
        this.searchGoal = new com.example.encroach.entity.infected.ai.SearchLastKnownGoal(this);
        this.goalSelector.addGoal(4, this.searchGoal);
        if (com.example.encroach.AiConfig.ENABLED.get()) {
            // 2단계 AI 상세 — 대상 우선순위: 플레이어 > 무장 NPC > 주민 · 시민 > 가축(플레이어가 10칸 안에 없을 때만)
            this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, net.minecraft.world.entity.player.Player.class, 10, true, false, InfectedHumanEntity::isPrey));
            this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, com.example.encroach.entity.npc.PmcEntity.class, 10, true, false,
                    e -> isPrey(e) && !((com.example.encroach.entity.npc.PmcEntity) e).civilian()));
            this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
                    e -> isPrey(e) && (e instanceof net.minecraft.world.entity.npc.AbstractVillager || e instanceof com.example.encroach.entity.npc.PmcEntity p && p.civilian())));
            this.targetSelector.addGoal(6, new NearestAttackableTargetGoal<>(this, net.minecraft.world.entity.animal.Animal.class, 10, true, false,
                    e -> isPrey(e) && isLivestock(e) && this.level().getNearestPlayer(this, com.example.encroach.AiConfig.H_LIVESTOCK_FREE.get()) == null));
        } else {
            // 감염체가 아닌 모든 생물을 먼저 공격함 (동물, 주민, 다른 몬스터까지). 같은 감염체끼리는 공격하지 않음
            this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
                    InfectedHumanEntity::isPrey));
        }
    }

    static boolean isLivestock(LivingEntity e) {
        return e instanceof net.minecraft.world.entity.animal.Sheep || e instanceof net.minecraft.world.entity.animal.Cow
                || e instanceof net.minecraft.world.entity.animal.Pig || e instanceof net.minecraft.world.entity.animal.Chicken;
    }

    /** 몹 표에 공격 시작 거리가 있는 몹 (감염된 철골렘 · 크리퍼는 자기 공격 규칙) */
    static final java.util.Set<String> TABLE_REACH = java.util.Set.of("infected_human", "infected_crawler", "headless");

    /** 2단계 AI 상세: 근접 공격 시작 거리 (내 몸 중심 → 대상 몸 가장자리). 몹마다 덮어씀 */
    protected double meleeStart() { return com.example.encroach.AiConfig.H_START.get(); }

    @Override
    public boolean isWithinMeleeAttackRange(LivingEntity t) {
        if (!com.example.encroach.AiConfig.ENABLED.get() || !TABLE_REACH.contains(com.example.encroach.ai.EncroachAi.id(this))) return super.isWithinMeleeAttackRange(t);
        double dx = t.getX() - this.getX(), dz = t.getZ() - this.getZ();
        double reach = meleeStart() + t.getBbWidth() * 0.5;
        return dx * dx + dz * dz <= reach * reach && t.getY() < this.getY() + this.getBbHeight() + 0.5 && t.getY() + t.getBbHeight() > this.getY() - 0.5;
    }

    /** 2-4 D: 좀비의 '혼자 문 부수기'를 쓰지 않음 — 문은 공통 AI 의 '3마리 모여 30초 두드리기'로만 부서짐 */
    @Override
    protected boolean supportsBreakDoorGoal() { return !com.example.encroach.AiConfig.ENABLED.get() && super.supportsBreakDoorGoal(); }

    /** ATTACK 모션에서 왼팔이 가장 멀리 뻗는 때(0.30초)와 그때 손끝까지의 거리(1.77칸). */
    private static final int ARM_HIT_TICK = 6;
    private static final double ARM_REACH = 1.75;

    /** 몹마다 추격 속도·거리를 다르게 쓰려면 덮어씀 */
    protected net.minecraft.world.entity.ai.goal.Goal createChaseGoal() {
        if (!com.example.encroach.ai.EncroachAi.id(this).equals("infected_human")) {
            return new com.example.encroach.entity.infected.ai.InfectedChaseGoal(this);
        }
        return new com.example.encroach.entity.infected.ai.InfectedChaseGoal(this) {
            @Override
            protected int hitDelay() {
                return ARM_HIT_TICK;
            }

            @Override
            protected boolean strikeLands(LivingEntity t) {
                return InfectedHumanEntity.this.armReaches(t);
            }
        };
    }

    /** 몸 중심에서 대상 몸 가장자리까지가 팔 길이 안인지. */
    private boolean armReaches(LivingEntity t) {
        net.minecraft.world.phys.AABB b = t.getBoundingBox();
        double dx = Math.max(Math.max(b.minX - this.getX(), this.getX() - b.maxX), 0.0);
        double dz = Math.max(Math.max(b.minZ - this.getZ(), this.getZ() - b.maxZ), 0.0);
        return dx * dx + dz * dz <= ARM_REACH * ARM_REACH && b.minY < this.getY() + (double)this.getBbHeight() + 0.5 && b.maxY > this.getY() - 0.5;
    }

    private int alertCooldown;

    /** 새 상대를 발견하면 근처(16칸)의 한가한 동료들에게도 알림 → 무리로 몰려옴 */
    @Override
    public void setTarget(LivingEntity target) {
        LivingEntity before = this.getTarget();
        super.setTarget(target);
        if (com.example.encroach.AiConfig.ENABLED.get()) return;                       // 2-4 B 경보는 공통 AI 가 (받은 개체는 ALERT → 조사)
        if (target != null && before == null && !this.level().isClientSide && alertCooldown <= 0 && isPrey(target)) {
            alertCooldown = 100;
            for (InfectedHumanEntity ally : this.level().getEntitiesOfClass(InfectedHumanEntity.class, this.getBoundingBox().inflate(16.0),
                    e -> e != this && e.getTarget() == null && e.isAlive())) {
                ally.alertCooldown = 100;                                       // 연쇄로 맵 전체가 깨지지 않게
                ally.setTarget(target);
            }
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide) {
            if (alertCooldown > 0) alertCooldown--;
            if (searchGoal != null) searchGoal.track();
        }
    }

    /** 공격 대상: 감염체가 아닌 살아 있는 생물 (갑옷 거치대 등 생물이 아닌 것과 크리에이티브·관전 플레이어는 제외) */
    public static boolean isPrey(LivingEntity e) {
        if (com.example.encroach.ai.InfectedSide.is(e)) return false;
        if (e instanceof net.minecraft.world.entity.decoration.ArmorStand) return false;
        if (e instanceof net.minecraft.world.entity.player.Player p && (p.isCreative() || p.isSpectator())) return false;
        return e.isAlive() && e.attackable();
    }

    public static boolean isInfected(net.minecraft.world.entity.Entity e) {
        return com.example.encroach.ai.InfectedSide.is(e);
    }

    /** 감염체끼리는 같은 편: 서로 노리지 않고, 실수로 맞아도 반격하지 않음 */
    @Override
    public boolean isAlliedTo(net.minecraft.world.entity.Entity other) {
        return isInfected(other) || super.isAlliedTo(other);
    }

    /** 다른 몹에게 맞으면 그 몹을 반격 대상으로 삼되, 같은 감염체끼리는 싸우지 않음 */
    @Override
    public boolean canAttack(LivingEntity target) {
        return !com.example.encroach.ai.InfectedSide.is(target) && super.canAttack(target);
    }

    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity other) {
        return true;   // 주민을 좀비 주민으로 바꾸지 않음(되살리기는 균사 침투로만)
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && this.level() instanceof ServerLevel level) Gore.bleed(level, this, amount);
        return hurt;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel level) {
            Gore.burst(level, this);
        }
    }

    /** 머리가 없는 변종 구분용 (남는 하위 클래스 오버라이드 유지) */
    protected boolean shouldDropHeadCrawler() {
        return false;
    }

    @Override public void setBaby(boolean baby) {}
    @Override protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {}
    @Override protected boolean convertsInWater() { return false; }
    @Override protected boolean isSunSensitive() { return false; }
}
