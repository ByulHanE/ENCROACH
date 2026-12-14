package com.example.encroach.entity.infected.land;

import com.example.encroach.EncroachMod;
import com.example.encroach.GluttonConfig;
import com.example.encroach.effect.MyceliumEffect;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.entity.infected.CorpseEntity;
import com.example.encroach.entity.infected.InfectedHumanEntity;
import com.example.encroach.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.EnumSet;

/**
 * 지키닌키 (corpse_glutton, 구 탐식자 · 별명 '시체 청소부') — 굶주림에 먹힌 사람의 껍데기. 모든 시체(동족까지)를 먹고 10단계까지 자람.
 *  평소엔 고개를 뚝뚝 꺾으며 어슬렁 → 먹잇감 발견: 비명 → 네 발 원숭이 질주(머리가 거꾸로) → 3~6칸에서 덮치기.
 *  쫓던 대상은 죽거나 48칸 밖에 3분 있기 전엔 놓치지 않음(냄새로 방향을 앎). 길이 막히면 1~2칸 벽은 넘고(VAULT) 높으면 타고 올라
 *  벽에서 떨어지며 덮침(WALL_DROP). 성장: 단계당 체력 +3.6% · 공격 +1.2% · 크기 +2% (속도 그대로). 모델 동작: 받은 패키지 setupAnim 그대로.
 *  (아래는 이전 판 설명 — 먹기 타임라인·B·C·D 는 그대로)
 * 탐식자 (corpse_glutton) — 시체를 먹고 자라는 2.1칸 키의 굶주린 꼽추 인간형. 지상 · 중간 등급, 잠식 3단계부터.
 *  빠진 아래턱, 귀까지 찢어진 입, 탁한 눈, 배에 세로로 갈라진 아가리(이빨처럼 맞물리는 갈비뼈 문 두 짝).
 *  시체 냄새: 벽 너머 16칸 안의 시체를 맡고 네 발로 기어가 먹음(+30% 속도) → 군체의 어머니 재탄생과 시체를 두고 경쟁.
 *  먹기 160틱: 냄새 0~20 · 무릎 꿇고 들어 올림 20~30 · 네 입(한 입마다 3 회복) 30~110 · 배 아가리에 뼈를 밀어 넣음 110~140 · 트림 140~160
 *   먹는 동안 받는 피해 ×1.3, 한 번에 6 이상 맞으면 멈추고 노려보며 분노(5초, 다음 공격 +50%). 30틱 전에 끊기면 시체는 그대로, 뒤면 뼈만 남음.
 *  먹이 스택(최대 3, 영구): 체력 +8 · 공격 +1 · 크기 +8% · 속도 -5%. 다 차면 시체를 무시.
 *  공격: 할퀴기 연타(4×2, 20% 균사) · 물기(6 + 3 회복) · 배 아가리 돌진(스택 1+, 8 + 붙잡힘 + 균사) · 토하기(스택 2+, 부채꼴, 1스택 소모)
 *  사망: 배를 움켜쥐고 무릎 → 고꾸라짐 → 경련 → 먹은 게 있으면 배가 터지며 스택당 알구더기. 자기 시체도 남고 다른 탐식자가 먹을 수 있음 (모든 시체를 먹음). 드롭 없음.
 *  모든 수치: config/encroach-glutton.toml
 */
public class CorpseGluttonEntity extends LandInfected {
    public static final int FX_CLAW = 0, FX_BITE = 1, FX_MAW = 2, FX_VOMIT = 3, FX_GLARE = 4, FX_SNAP = 5, FX_EAT = 6, FX_SCREAM = 7;
    private static final int K_NONE = -1, K_CLAW = 0, K_BITE = 1, K_MAW = 2, K_VOMIT = 3;
    /** 모델 타임라인 (틱) */
    public static final float TL = 160.0F;

    private static final EntityDataAccessor<Integer> STACKS = SynchedEntityData.defineId(CorpseGluttonEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> EATING = SynchedEntityData.defineId(CorpseGluttonEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> EAT_LEN = SynchedEntityData.defineId(CorpseGluttonEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CRAWL = SynchedEntityData.defineId(CorpseGluttonEntity.class, EntityDataSerializers.BOOLEAN);
    /** 네 발 질주 중 (적을 발견하고 쫓을 때) */
    private static final EntityDataAccessor<Boolean> RUN = SynchedEntityData.defineId(CorpseGluttonEntity.class, EntityDataSerializers.BOOLEAN);
    /** 벽에 붙어 타는 중 */
    private static final EntityDataAccessor<Boolean> CLIMB_WALL = SynchedEntityData.defineId(CorpseGluttonEntity.class, EntityDataSerializers.BOOLEAN);
    /** 새 동작 타이머 (LandInfected 의 fxStart 8칸이 다 차서 따로): 0 덮치기 · 1 벽 넘기 · 2 벽에서 떨어지며 덮치기 */
    public static final int EX_POUNCE = 0, EX_VAULT = 1, EX_DROP = 2;

    private static final ResourceLocation M_HEALTH = EncroachMod.id("glutton_stack_health");
    private static final ResourceLocation M_DAMAGE = EncroachMod.id("glutton_stack_damage");
    private static final ResourceLocation M_SPEED = EncroachMod.id("glutton_stack_speed");
    private static final ResourceLocation M_SCALE = EncroachMod.id("glutton_stack_scale");

    private static final DustParticleOptions WARN = new DustParticleOptions(new Vector3f(0.85F, 0.05F, 0.05F), 1.1F);
    private static final DustParticleOptions PUS = new DustParticleOptions(new Vector3f(0.72F, 0.66F, 0.28F), 1.5F);
    private static final DustParticleOptions DEBUG = new DustParticleOptions(new Vector3f(1.0F, 0.9F, 0.1F), 0.7F);
    private static final DustParticleOptions RAGE = new DustParticleOptions(new Vector3f(0.6F, 0.0F, 0.05F), 0.9F);

    private int kind = K_NONE, biteCd, mawCd, vomitCd, clawCd, rageT, glareT;
    private float crawlA, crawlAO, runA, runAO;
    private int screamT, screamCd;
    private LivingEntity lastTarget;
    // 새 동작 · 추적 (서버)
    private final int[] exStart = {-10000, -10000, -10000, -10000};
    private float climbA, climbAO;
    private int pounceT = -1, pounceCd, vaultT = -1, dropT = -1, stuckT, lostT, retryHit = -1, retrySide;
    private boolean exHit;
    private LivingEntity chase;
    private Vec3 lastPos = Vec3.ZERO;
    // 먹기 (서버)
    private CorpseEntity meal;
    private int eatT = -1;
    private boolean lowHpHunt;

    public CorpseGluttonEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 10;
        stats(GluttonConfig.HEALTH.get(), GluttonConfig.DAMAGE.get(), GluttonConfig.SPEED.get());
        var a = this.getAttribute(Attributes.ARMOR); if (a != null) a.setBaseValue(GluttonConfig.ARMOR.get());
        var f = this.getAttribute(Attributes.FOLLOW_RANGE); if (f != null) f.setBaseValue(GluttonConfig.FOLLOW.get());
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 34.0).add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.ATTACK_DAMAGE, 5.0).add(Attributes.FOLLOW_RANGE, 48.0).add(Attributes.ARMOR, 2.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.25);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(STACKS, 0);
        b.define(EATING, false);
        b.define(EAT_LEN, 160);
        b.define(CRAWL, false);
        b.define(RUN, false);
        b.define(CLIMB_WALL, false);
    }

    @Override protected net.minecraft.world.entity.ai.navigation.PathNavigation createNavigation(Level level) { return new net.minecraft.world.entity.ai.navigation.WallClimberNavigation(this, level); }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new EatCorpseGoal(this));
        this.goalSelector.addGoal(2, new SmellGoal(this));
        if (ai()) {                                                                            // 3단계 대상 고르기: 플레이어 > NPC > 주민 (그 밖의 먹잇감은 맨 뒤)
            this.targetSelector.getAvailableGoals().removeIf(w -> w.getGoal() instanceof net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal);
            this.targetSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(this, net.minecraft.world.entity.player.Player.class, 10, true, false, InfectedHumanEntity::isPrey));
            this.targetSelector.addGoal(3, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(this, com.example.encroach.entity.npc.PmcEntity.class, 10, true, false, InfectedHumanEntity::isPrey));
            this.targetSelector.addGoal(4, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(this, net.minecraft.world.entity.npc.AbstractVillager.class, 10, true, false, InfectedHumanEntity::isPrey));
            this.targetSelector.addGoal(5, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false, InfectedHumanEntity::isPrey));
        }
    }

    // ---------------------------------------------------------------- 3단계 AI 상세: 냄새 추적 (SNIFF)
    private Vec3 smellPos; private long smellUntil; private String smellWhy;
    private int rageMoveT;
    /** 냄새가 나는 자리로 감 (Q-021 전투 뒤 시체 냄새 · 피 흘리는 대상 · 다친 동족 · 놓친 대상). 시체 냄새 사건은 성장 단계 상관없이 */
    public void smellAt(Vec3 p, int ticks, String why) {
        if (eatT >= 0) return;
        smellPos = p; smellUntil = this.level().getGameTime() + ticks; smellWhy = why;
    }
    public boolean sniffing() { return smellPos != null && this.level().getGameTime() < smellUntil; }
    static boolean ai() { return com.example.encroach.AiConfig.ENABLED.get(); }
    /** Q-020: 군체의 어머니 24칸 안의 시체는 포기 */
    private static boolean nearMother(CorpseEntity c) {
        double R = com.example.encroach.AiConfig.GL_MOTHER_RANGE.get();
        return ai() && R > 0 && !c.level().getEntitiesOfClass(com.example.encroach.entity.infected.ColonyMotherEntity.class, c.getBoundingBox().inflate(R),
                m -> m.isAlive() && m.distanceToSqr(c) <= R * R).isEmpty();
    }

    /** SNIFF: 대상 없이 냄새 쪽으로 네 발로 기어감 */
    static class SmellGoal extends Goal {
        private final CorpseGluttonEntity g; private int repath;
        SmellGoal(CorpseGluttonEntity g) { this.g = g; this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() { return ai() && g.sniffing() && g.getTarget() == null && g.eatT < 0 && !g.striking(); }
        @Override public boolean canContinueToUse() { return canUse(); }
        @Override public void start() { repath = 0; g.playSound(ModSounds.GLUTTON_SNIFF.get(), 1.0F, 0.9F); }
        @Override public void stop() { g.entityData.set(CRAWL, false); g.getNavigation().stop(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void tick() {
            Vec3 p = g.smellPos;
            if (p == null) return;
            double d = g.position().distanceTo(p);
            if (d < 4) { g.smellPos = null; return; }                                          // 다 왔음 → 시체 먹기 / 배회
            g.entityData.set(CRAWL, true);
            if (--repath <= 0) { repath = 20; g.getNavigation().moveTo(p.x, p.y, p.z, 1.0 + GluttonConfig.CRAWL_BONUS.get()); }
            if (g.tickCount % 30 == 0) g.playSound(ModSounds.GLUTTON_SNIFF.get(), 0.8F, 1.0F + g.random.nextFloat() * 0.2F);
            com.example.encroach.ai.AiMind m = com.example.encroach.ai.EncroachAi.peek(g);
            if (m != null && m.pendingReason == null && g.smellWhy != null) m.pendingReason = "냄새: " + g.smellWhy;
        }
    }

    // ---------------------------------------------------------------- 모델이 읽는 값
    public int getStacks() { return this.entityData.get(STACKS); }
    public boolean isEating() { return this.entityData.get(EATING); }
    /** 먹기 타임라인 0~160 (모델 기준, 설정한 먹는 시간에 맞춰 늘어남). 안 먹으면 10000 */
    public float getEatT(float pt) {
        if (!isEating()) return 10000.0F;
        float t = getFxT(FX_EAT, pt) * TL / Math.max(1, this.entityData.get(EAT_LEN));
        return t >= TL ? 10000.0F : t;
    }
    public float getCrawl(float pt) { return Mth.lerp(Mth.clamp(pt, 0, 1), crawlAO, crawlA); }
    public float getRun(float pt) { return Mth.lerp(Mth.clamp(pt, 0, 1), runAO, runA); }
    public float getClimb(float pt) { return Mth.lerp(Mth.clamp(pt, 0, 1), climbAO, climbA); }
    public float getExT(int i, float pt) { return Math.min(10000.0F, this.tickCount - exStart[i] + Mth.clamp(pt, 0, 1)); }
    protected void exPulse(int i) { this.level().broadcastEntityEvent(this, (byte) (90 + i)); }
    @Override
    public void handleEntityEvent(byte id) {
        if (id >= 90 && id < 94) exStart[id - 90] = this.tickCount;
        else super.handleEntityEvent(id);
    }
    /** 비명 · 덮치기 · 벽 넘기 · 벽 덮치기 동안은 StrikeGoal 이 움직이지도 다른 공격을 시작하지도 않음 */
    @Override public boolean striking() { return super.striking() || screamT > 0 || pounceT >= 0 || vaultT >= 0 || dropT >= 0; }
    @Override public boolean onClimbable() { return this.entityData.get(CLIMB_WALL) || super.onClimbable(); }
    @Override public boolean causeFallDamage(float d, float m, DamageSource s) { return dropT >= 0 || pounceT >= 0 || vaultT >= 0 ? false : super.causeFallDamage(d, m, s); }

    // ---------------------------------------------------------------- 먹이 스택
    private void setStacks(int n) {
        n = Mth.clamp(n, 0, Math.max(0, GluttonConfig.STACK_MAX.get()));
        float oldMax = this.getMaxHealth();
        this.entityData.set(STACKS, n);
        applyStacks();
        float d = this.getMaxHealth() - oldMax;
        if (d > 0) this.heal(d);
        else if (this.getHealth() > this.getMaxHealth()) this.setHealth(this.getMaxHealth());
    }
    private void applyStacks() {
        int n = getStacks();
        mod(Attributes.MAX_HEALTH, M_HEALTH, n * GluttonConfig.STACK_HEALTH.get(), AttributeModifier.Operation.ADD_VALUE);
        mod(Attributes.ATTACK_DAMAGE, M_DAMAGE, n * GluttonConfig.STACK_DAMAGE.get(), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        mod(Attributes.MOVEMENT_SPEED, M_SPEED, -n * GluttonConfig.STACK_SLOW.get(), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        mod(Attributes.SCALE, M_SCALE, n * GluttonConfig.STACK_SIZE.get(), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }
    private void mod(Holder<Attribute> attr, ResourceLocation id, double v, AttributeModifier.Operation op) {
        var inst = this.getAttribute(attr);
        if (inst == null) return;
        inst.removeModifier(id);
        if (v != 0) inst.addPermanentModifier(new AttributeModifier(id, v, op));
    }
    /** 성장 배율: 모든 공격 피해 × (1 + 단계당 0.012 × 단계) */
    private float grow() { return 1.0F + (float) (getStacks() * GluttonConfig.STACK_DAMAGE.get()); }
    /** 분노 중이면 다음 공격 하나에 배율 (쓰면 사라짐) */
    private float rageMult() {
        if (rageT <= 0) return 1.0F;
        rageT = 0;
        return GluttonConfig.RAGE_MULT.get().floatValue();
    }

    // ---------------------------------------------------------------- 공격 고르기
    @Override
    protected double strikeStart() {
        double r = GluttonConfig.CLAW_RANGE.get();
        int s = getStacks();
        if (biteCd <= 0) r = Math.max(r, GluttonConfig.BITE_RANGE.get());
        if (mawCd <= 0 && s >= GluttonConfig.MAW_MIN_STACK.get()) r = Math.max(r, GluttonConfig.MAW_RANGE.get());
        if (vomitCd <= 0 && s >= GluttonConfig.VOMIT_MIN_STACK.get()) r = Math.max(r, GluttonConfig.VOMIT_MAX.get());
        return r;
    }
    @Override protected int strikeWindup() { return kind == K_VOMIT ? 16 : kind == K_MAW ? 14 : kind == K_BITE ? 12 : 8; }
    @Override protected int strikeRecover() { return kind == K_VOMIT ? 16 : kind == K_MAW ? 14 : kind == K_BITE ? 10 : 18; }   // 할퀴기: 2타가 19틱
    @Override protected int strikeCooldown() { return 12; }

    @Override
    protected void beginStrike(LivingEntity t) {
        double d = this.distanceTo(t);
        int s = getStacks();
        kind = K_NONE;
        if (vomitCd <= 0 && s >= GluttonConfig.VOMIT_MIN_STACK.get() && d >= GluttonConfig.VOMIT_MIN.get() && d <= GluttonConfig.VOMIT_MAX.get()
                && this.random.nextDouble() < GluttonConfig.VOMIT_CHANCE.get()) kind = K_VOMIT;
        else if (mawCd <= 0 && s >= GluttonConfig.MAW_MIN_STACK.get() && d <= GluttonConfig.MAW_RANGE.get() + 0.2
                && this.random.nextDouble() < GluttonConfig.MAW_CHANCE.get()) kind = K_MAW;
        else if (biteCd <= 0 && d <= GluttonConfig.BITE_RANGE.get() + 0.2 && this.random.nextDouble() < GluttonConfig.BITE_CHANCE.get()) kind = K_BITE;
        else if (clawCd <= 0 && d <= GluttonConfig.CLAW_RANGE.get() + 0.2) kind = K_CLAW;
        if (kind == K_NONE) { strikeT = -1; strikeTarget = null; strikeCd = 6; return; }   // 쓸 수 있는 공격이 없음 → 더 다가감
        switch (kind) {
            case K_VOMIT -> { vomitCd = GluttonConfig.VOMIT_COOLDOWN.get(); pulse(FX_VOMIT); this.playSound(ModSounds.GLUTTON_RAGE.get(), 1.0F, 1.3F); }
            case K_MAW -> { mawCd = GluttonConfig.MAW_COOLDOWN.get(); pulse(FX_MAW); this.playSound(ModSounds.GLUTTON_STUFF.get(), 1.0F, 1.2F); }
            case K_BITE -> { biteCd = GluttonConfig.BITE_COOLDOWN.get(); pulse(FX_BITE); this.playSound(ModSounds.GLUTTON_RAGE.get(), 0.9F, 1.5F); }
            default -> { clawCd = GluttonConfig.CLAW_COOLDOWN.get(); pulse(FX_CLAW); }
        }
    }

    @Override
    protected void strikeTick(LivingEntity t, int tick) {
        if (!(this.level() instanceof ServerLevel sl)) return;
        boolean tg = GluttonConfig.TELEGRAPH.get();
        float sc = this.getScale();
        // 방향: 예비 동안 대상 쪽으로, 타격 3틱 전부터 고정 (할퀴기는 2타 예비 9~16틱에 다시 돎)
        int lock = switch (kind) { case K_CLAW -> tick <= 8 ? 5 : 16; case K_BITE -> 9; case K_MAW -> 11; case K_VOMIT -> 13; default -> 0; };
        if (t != null && t.isAlive() && (tick < lock && !(kind == K_CLAW && tick > 5 && tick <= 8))) faceTo(t);
        if (tick == 1) retryHit = -1;
        if (tick == retryHit) {
            retryHit = -1;
            switch (retrySide) { case -1 -> clawHit(sl, -1); case 1 -> clawHit(sl, 1); case 2 -> biteHit(sl); case 3 -> mawHit(sl); default -> {} }
        }
        switch (kind) {
            case K_CLAW -> {
                if (tg && tick < 8 && tick % 2 == 1) cone(sl, (GluttonConfig.CLAW_FORWARD.get() + GluttonConfig.CLAW_RADIUS.get()) * sc, 45.0);
                if (tick == 7 || tick == 18) this.playSound(ModSounds.GLUTTON_CLAW.get(), 1.0F, 0.9F + this.random.nextFloat() * 0.3F);
                if (tick == 19 && !clawHit(sl, -1)) retry(-1);                                 // 왼손 19틱 (오른손은 판정 순간 8틱) — 두 타 사이 11틱
            }
            case K_BITE -> {
                if (tg && tick < 12 && tick % 3 == 0) { Vec3 c = local(GluttonConfig.BITE_FORWARD.get() * sc, GluttonConfig.BITE_UP.get() * sc, 0); sl.sendParticles(WARN, c.x, c.y, c.z, 3, 0.15, 0.1, 0.15, 0); }
            }
            case K_MAW -> {
                if (tg && tick < 14 && tick % 3 == 0) ring(sl, local(GluttonConfig.MAW_FORWARD.get() * sc, 0, 0), GluttonConfig.MAW_RADIUS.get() * sc);
                if (tick % 4 == 0 && tick < 14) blood(local(0.5 * sc, 1.0 * sc, 0), 3, 0.15);                 // 열린 배에서 피가 뚝뚝
            }
            case K_VOMIT -> {
                if (tick < 16) {
                    if (tg && tick % 3 == 0) cone(sl, GluttonConfig.VOMIT_LENGTH.get(), GluttonConfig.VOMIT_ANGLE.get());
                    if (tick % 4 == 0) sl.sendParticles(PUS, this.getX(), this.getY() + 1.0 * sc, this.getZ(), 2, 0.25, 0.2, 0.25, 0);
                } else if (tick <= 26) {                                                       // 입에서 쏟아지는 고름 줄기
                    Vec3 m = local(0.8 * sc, 0.95 * sc, 0), f = forward();                 // 입 (새 모델 실측)
                    double A = Math.toRadians(GluttonConfig.VOMIT_ANGLE.get());
                    for (int i = 0; i < 7; i++) {
                        Vec3 dv = rot(f, (this.random.nextDouble() - 0.5) * 2 * A).scale(0.4 + this.random.nextDouble() * 0.35).add(0, -0.1, 0);
                        sl.sendParticles(PUS, m.x, m.y, m.z, 0, dv.x, dv.y, dv.z, 1.0);
                    }
                    if (tick % 2 == 0) blood(m, 2, 0.1);
                }
            }
            default -> {}
        }
    }

    @Override
    protected void strikeImpact(LivingEntity t) {
        if (!(this.level() instanceof ServerLevel sl)) return;
        float sc = this.getScale();
        switch (kind) {
            case K_CLAW -> { if (!clawHit(sl, 1)) retry(1); }                                  // 오른손 8틱 (빗나가면 +1틱에 한 번 더)
            case K_BITE -> { this.playSound(ModSounds.GLUTTON_BITE.get(), 1.2F, 0.9F); if (!biteHit(sl)) retry(2); }
            case K_MAW -> { this.playSound(ModSounds.GLUTTON_MAW.get(), 1.4F, 0.9F); if (!mawHit(sl)) retry(3); }
            case K_VOMIT -> {
                this.playSound(ModSounds.GLUTTON_VOMIT.get(), 1.4F, 1.0F);
                double R = GluttonConfig.VOMIT_LENGTH.get(), cosA = Math.cos(Math.toRadians(GluttonConfig.VOMIT_ANGLE.get()));
                Vec3 o = local(0.3, 0, 0), f = forward();
                float dmg = GluttonConfig.VOMIT_DAMAGE.get().floatValue() * grow() * rageMult();
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(R + 1), this::isFoe)) {
                    Vec3 dv = e.position().subtract(o).multiply(1, 0, 1);
                    double len = dv.length();
                    if (len > R + e.getBbWidth() * 0.5 || (len > 0.6 && dv.normalize().dot(f) < cosA) || e.getY() > this.getY() + 2.8) continue;
                    if (e.hurt(this.damageSources().mobAttack(this), dmg)) {
                        int n = GluttonConfig.VOMIT_NAUSEA.get();
                        if (n > 0) e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, n, 0));
                    }
                }
                int pt = GluttonConfig.VOMIT_PUDDLE.get();                                        // 고름 웅덩이 (메스꺼움 · 느려짐)
                if (pt > 0) for (double s : new double[]{R * 0.4, R * 0.75}) {
                    Vec3 p = o.add(f.scale(s));
                    AreaEffectCloud cloud = new AreaEffectCloud(sl, p.x, this.getY(), p.z);
                    cloud.setOwner(this);
                    cloud.setRadius((float) (R * 0.22 + 0.4)); cloud.setRadiusPerTick(0); cloud.setWaitTime(0); cloud.setDuration(pt);
                    cloud.setParticle(PUS);
                    cloud.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 60, 0));
                    cloud.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0));
                    sl.addFreshEntity(cloud);
                }
                if (GluttonConfig.VOMIT_CONSUMES.get()) setStacks(getStacks() - 1);              // (설정) 먹은 걸 게워 내 한 단계 소모 — 기본은 성장 영구
            }
            default -> {}
        }
    }

    /** 판정이 아무도 못 맞혔으면 다음 틱에 한 번 더 (서버 지연 보정). k: -1 왼손 · 1 오른손 · 2 물기 · 3 배 아가리 */
    private void retry(int k) { retryHit = strikeT + 1; retrySide = k; }
    private boolean clawHit(ServerLevel sl, int side) {
        float sc = this.getScale();
        Vec3 c = local(GluttonConfig.CLAW_FORWARD.get() * sc, GluttonConfig.CLAW_UP.get() * sc, side * GluttonConfig.CLAW_SIDE.get() * sc);
        float dmg = GluttonConfig.CLAW_DAMAGE.get().floatValue() * grow() * (side < 0 ? 1.0F : rageMult());
        boolean any = false;
        for (LivingEntity e : sphere(sl, c, GluttonConfig.CLAW_RADIUS.get() * sc)) {
            if (side < 0) e.invulnerableTime = 0;                                           // 2타는 무적 시간에 막히지 않게
            if (!e.hurt(this.damageSources().mobAttack(this), dmg)) continue;
            any = true;
            blood(e.position().add(0, e.getBbHeight() * 0.6, 0), 8, 0.2);
            if (this.random.nextDouble() < GluttonConfig.CLAW_INFECT.get()) MyceliumEffect.stack(e);
        }
        return any;
    }
    private boolean biteHit(ServerLevel sl) {
        float sc = this.getScale();
        Vec3 c = local(GluttonConfig.BITE_FORWARD.get() * sc, GluttonConfig.BITE_UP.get() * sc, 0);
        float dmg = GluttonConfig.BITE_DAMAGE.get().floatValue() * grow() * rageMult();
        boolean any = false;
        for (LivingEntity e : sphere(sl, c, GluttonConfig.BITE_RADIUS.get() * sc))
            if (e.hurt(this.damageSources().mobAttack(this), dmg)) { any = true; blood(e.position().add(0, e.getBbHeight() * 0.6, 0), 10, 0.2); }
        if (any) this.heal(GluttonConfig.BITE_LIFESTEAL.get().floatValue());
        return any;
    }
    private boolean mawHit(ServerLevel sl) {
        float sc = this.getScale();
        Vec3 c = local(GluttonConfig.MAW_FORWARD.get() * sc, GluttonConfig.MAW_UP.get() * sc, 0);
        float dmg = GluttonConfig.MAW_DAMAGE.get().floatValue() * grow() * rageMult();
        boolean any = false;
        for (LivingEntity e : sphere(sl, c, GluttonConfig.MAW_RADIUS.get() * sc)) {
            if (!e.hurt(this.damageSources().mobAttack(this), dmg)) continue;
            any = true;
            int hold = GluttonConfig.MAW_HOLD.get();
            if (hold > 0) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, hold, GluttonConfig.MAW_SLOW_LEVEL.get() - 1));
            for (int i = 0; i < GluttonConfig.MAW_INFECT.get(); i++) MyceliumEffect.stack(e);
            blood(e.position().add(0, e.getBbHeight() * 0.5, 0), 18, 0.3);
        }
        return any;
    }
    /** 대상 쪽으로 몸을 돌림 (예비 동작 동안, 타격 3틱 전부터는 고정) */
    private void faceTo(Entity t) {
        float yaw = (float) (Mth.atan2(t.getZ() - this.getZ(), t.getX() - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
        this.setYRot(yaw); this.yBodyRot = yaw; this.yHeadRot = yaw;
    }

    /** 판정 상자: 중심 c 기준 가로 반경 R, 세로 아래 0.5 ~ 위 1.8 (키 큰 대상·한 칸 위아래도) — 겹친 적 */
    private java.util.List<LivingEntity> sphere(ServerLevel sl, Vec3 c, double R) {
        AABB box = new AABB(c.x - R, c.y - 0.5, c.z - R, c.x + R, c.y + 1.8, c.z + R);
        if (GluttonConfig.DEBUG_HITBOX.get())
            for (double y = box.minY; y <= box.maxY + 0.01; y += 0.46) for (int i = 0; i < 12; i++) { double a = i * Math.PI / 6; sl.sendParticles(DEBUG, c.x + Math.cos(a) * R, y, c.z + Math.sin(a) * R, 1, 0, 0, 0, 0); }
        return sl.getEntitiesOfClass(LivingEntity.class, box.inflate(0.5), e -> isFoe(e) && e.getBoundingBox().intersects(box));
    }
    @SuppressWarnings("unused")
    private java.util.List<LivingEntity> sphereOld(ServerLevel sl, Vec3 c, double R) {
        return sl.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(R + 1.5), e -> {
            if (!isFoe(e)) return false;
            AABB b = e.getBoundingBox();
            double x = Mth.clamp(c.x, b.minX, b.maxX), y = Mth.clamp(c.y, b.minY, b.maxY), z = Mth.clamp(c.z, b.minZ, b.maxZ);
            return c.distanceToSqr(x, y, z) <= R * R;
        });
    }
    private boolean isFoe(LivingEntity e) { return e != this && e.isAlive() && InfectedHumanEntity.isPrey(e); }
    private static Vec3 rot(Vec3 v, double a) { double c = Math.cos(a), s = Math.sin(a); return new Vec3(v.x * c - v.z * s, 0, v.x * s + v.z * c); }
    private void ring(ServerLevel sl, Vec3 c, double R) {
        int n = Math.max(8, (int) (R * 10));
        for (int i = 0; i < n; i++) { double a = i * Math.PI * 2 / n; sl.sendParticles(WARN, c.x + Math.cos(a) * R, c.y + 0.12, c.z + Math.sin(a) * R, 1, 0, 0, 0, 0); }
    }
    private void cone(ServerLevel sl, double R, double deg) {
        double A = Math.toRadians(deg);
        Vec3 o = local(0.3, 0, 0), f = forward();
        for (int e = -1; e <= 1; e += 2) { Vec3 d = rot(f, e * A); for (double s = 0.6; s <= R; s += 0.5) sl.sendParticles(WARN, o.x + d.x * s, o.y + 0.12, o.z + d.z * s, 1, 0, 0, 0, 0); }
        for (int i = 0; i <= 8; i++) { Vec3 d = rot(f, -A + 2 * A * i / 8); sl.sendParticles(WARN, o.x + d.x * R, o.y + 0.12, o.z + d.z * R, 1, 0, 0, 0, 0); }
    }

    // ---------------------------------------------------------------- 먹기
    /** 먹을 시체를 찾음 (벽 너머도 냄새로) */
    private CorpseEntity findCorpse() { return findCorpse(GluttonConfig.SCENT_RADIUS.get()); }
    private CorpseEntity findCorpse(double R) {
        int maxAge = GluttonConfig.CORPSE_MAX_AGE.get();
        CorpseEntity best = null; double bd = Double.MAX_VALUE;
        for (CorpseEntity c : this.level().getEntitiesOfClass(CorpseEntity.class, this.getBoundingBox().inflate(R), c -> c.eatableBy(this, maxAge) && !nearMother(c))) {
            double d = c.distanceToSqr(this);
            if (d < bd && d <= R * R) { bd = d; best = c; }
        }
        return best;
    }
    private boolean hungry() { return getStacks() < GluttonConfig.STACK_MAX.get(); }
    /** 다른 지키닌키가 먹고 있는 가까운 시체 (기다릴 것) */
    private CorpseEntity kinMeal() {
        double R = com.example.encroach.AiConfig.GL_CORPSE_FIRST.get();
        for (CorpseEntity c : this.level().getEntitiesOfClass(CorpseEntity.class, this.getBoundingBox().inflate(R), c -> c.isAlive() && c.eaterId() >= 0 && c.eaterId() != this.getId()))
            if (this.level().getEntity(c.eaterId()) instanceof CorpseGluttonEntity) return c;
        return null;
    }
    private boolean lowHp() { return this.getHealth() <= this.getMaxHealth() * GluttonConfig.COMBAT_EAT_HEALTH.get(); }

    private void startEating(CorpseEntity c) {
        meal = c; eatT = 0;
        c.claim(this);
        this.entityData.set(EAT_LEN, GluttonConfig.EAT_TICKS.get());
        this.entityData.set(EATING, true);
        pulse(FX_EAT);
        this.playSound(ModSounds.GLUTTON_SNIFF.get(), 1.0F, 1.0F);
    }
    /** 먹기를 멈춤. 30틱(모델 기준) 전이면 시체는 그대로, 뒤면 뼈만 남음 (CorpseEntity.release) */
    private void stopEating() {
        if (meal != null && meal.isAlive()) meal.release();
        meal = null; eatT = -1;
        this.entityData.set(EATING, false);
    }

    private void tickEating(ServerLevel sl) {
        CorpseEntity c = meal;
        int len = Math.max(1, this.entityData.get(EAT_LEN));
        float prev = eatT * TL / len;
        if (c == null ? prev < 132 : (!c.isAlive() || c.eaterId() != this.getId() || !c.takeableBy(this))) { stopEating(); return; }   // 다 먹기 전에 시체가 사라짐 · 어머니가 가져감 (Q-020)
        this.getNavigation().stop();
        this.setDeltaMovement(this.getDeltaMovement().multiply(0, 1, 0));
        if (c != null) {
            c.claim(this);
            if (glareT <= 0) this.getLookControl().setLookAt(c.getX(), c.getY() + 0.2, c.getZ(), 40, 40);
        }
        eatT++;
        float tl = eatT * TL / len;
        float sc = this.getScale();
        Vec3 mouth = local(0.55 * sc, 1.15 * sc, 0);
        if (c != null && cross(prev, tl, 24)) c.setHeld(true);                                 // 무릎 꿇고 들어 올림 → 시체가 손으로
        if (c != null && cross(prev, tl, 30)) c.markBitten();                                              // 3단계: 여기부터 끊기면 뼈만 남음
        for (int k = 0; k < 4; k++) {
            float b = 30 + 20 * k;
            if (cross(prev, tl, b + 1)) this.playSound(ModSounds.GLUTTON_BITE.get(), 0.9F, 0.9F + this.random.nextFloat() * 0.2F);
            if (cross(prev, tl, b + 7)) {                                                     // 물어 뜯어냄: 피 + 회복
                this.playSound(ModSounds.GLUTTON_RIP.get(), 1.0F, 0.9F + this.random.nextFloat() * 0.2F);
                blood(mouth, 14, 0.2);
                sl.sendParticles(ParticleTypes.DAMAGE_INDICATOR, mouth.x, mouth.y, mouth.z, 2, 0.1, 0.1, 0.1, 0.05);
                this.heal(GluttonConfig.BITE_HEAL.get().floatValue());
            }
            if (cross(prev, tl, b + 11)) this.playSound(ModSounds.GLUTTON_CHEW.get(), 0.9F, 0.9F + this.random.nextFloat() * 0.2F);
            if (tl > b + 10 && tl < b + 20 && this.tickCount % 3 == 0) blood(mouth, 2, 0.08);
        }
        if (cross(prev, tl, 111)) this.playSound(ModSounds.GLUTTON_STUFF.get(), 1.1F, 1.0F);    // 갈비뼈 문이 열리고 뼈를 밀어 넣음
        if (tl > 112 && tl < 132 && this.tickCount % 2 == 0) blood(local(0.45 * sc, 0.95 * sc, 0), 3, 0.12);
        if (c != null && cross(prev, tl, 132)) {                                               // 문이 닫힘: 시체가 사라지고 스택 +1
            c.discard(); meal = null;
            setStacks(getStacks() + 1);
            sl.sendParticles(ParticleTypes.ASH, this.getX(), this.getY() + 0.9 * sc, this.getZ(), 8, 0.3, 0.3, 0.3, 0.01);
        }
        if (cross(prev, tl, 148)) this.playSound(ModSounds.GLUTTON_BURP.get(), 1.3F, 0.9F + this.random.nextFloat() * 0.15F);
        if (tl >= TL) { meal = null; eatT = -1; this.entityData.set(EATING, false); }
    }
    private static boolean cross(float a, float b, float x) { return a < x && b >= x; }

    /** 시체를 쫓아 먹는 행동: 싸우지 않을 때, 또는 싸우다 체력이 절반 이하일 때 */
    static class EatCorpseGoal extends Goal {
        private final CorpseGluttonEntity g; private CorpseEntity c; private int repath, search;
        EatCorpseGoal(CorpseGluttonEntity g) { this.g = g; this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP)); }
        private CorpseEntity wait; private int growl;                                          // 동족이 먹는 시체 둘레에서 맴돎
        @Override public boolean canUse() {
            if (g.striking() || !g.hungry() || g.rageT > 0) return false;
            if (--search > 0) return false;
            search = 10;
            LivingEntity t = g.getTarget();
            if (t != null && !g.lowHp()) {                                                     // 3단계: 성장 < 최대이고 시체가 16칸 안이면 사냥보다 시체 (대상이 6칸 안이면 사냥)
                if (!ai() || g.distanceTo(t) <= com.example.encroach.AiConfig.GL_HUNT_CLOSE.get()) return false;
                c = g.findCorpse(com.example.encroach.AiConfig.GL_CORPSE_FIRST.get());
                if (c != null) { g.lowHpHunt = false; return true; }
                return false;
            }
            c = g.findCorpse();
            wait = null;
            if (c == null && ai() && t == null) wait = g.kinMeal();
            return c != null || wait != null;
        }
        @Override public boolean canContinueToUse() {
            if (g.eatT >= 0) return true;
            if (wait != null) return g.getTarget() == null && g.hungry() && wait.isAlive() && g.eatT < 0;
            return c != null && !nearMother(c) && c.eatableBy(g, GluttonConfig.CORPSE_MAX_AGE.get()) && g.hungry() && g.rageT <= 0
                    && (g.getTarget() == null || g.lowHp() || g.lowHpHunt);
        }
        @Override public void start() {
            g.lowHpHunt = g.getTarget() != null;
            if (g.lowHpHunt) g.setTarget(null);                                                // 대상을 버리고 시체로
            g.smellPos = null;
            repath = 0;
            g.playSound(ModSounds.GLUTTON_SNIFF.get(), 1.0F, 1.1F);
        }
        @Override public void stop() {
            if (g.eatT >= 0) g.stopEating();
            g.entityData.set(CRAWL, false);
            g.lowHpHunt = false; c = null;
            g.getNavigation().stop();
        }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void tick() {
            if (g.getTarget() != null && g.rageT <= 0) g.setTarget(null);                       // 먹는 데 정신이 팔림
            if (!(g.level() instanceof ServerLevel sl)) return;
            if (g.eatT >= 0) { g.entityData.set(CRAWL, false); g.tickEating(sl); return; }
            if (wait != null) {                                                                // 동족이 먹는 중: 3칸 밖에서 맴돌며 으르렁 → 비면 먹음
                if (wait.takeableBy(g)) { c = wait; wait = null; repath = 0; return; }
                double ring = com.example.encroach.AiConfig.GL_KIN_RING.get();
                g.getLookControl().setLookAt(wait.getX(), wait.getY() + 0.2, wait.getZ(), 30, 30);
                if (--repath <= 0) {
                    repath = 25;
                    double a = Math.atan2(g.getZ() - wait.getZ(), g.getX() - wait.getX()) + 0.6;
                    g.getNavigation().moveTo(wait.getX() + Math.cos(a) * ring, wait.getY(), wait.getZ() + Math.sin(a) * ring, 0.8);
                }
                if (++growl % 40 == 0) g.playSound(ModSounds.GLUTTON_IDLE.get(), 1.0F, 0.7F);
                return;
            }
            if (c == null) return;
            if (ai()) c.reserve(g);                                                            // Q-020 노리는 동안 예약 (짐꾼은 양보)
            g.getLookControl().setLookAt(c.getX(), c.getY() + 0.2, c.getZ(), 40, 40);          // 고개는 시체 쪽에 고정
            double d = g.distanceTo(c);
            if (d <= 1.4 + g.getBbWidth() * 0.5) {
                g.getNavigation().stop(); g.entityData.set(CRAWL, false);
                g.setYRot((float) (Mth.atan2(c.getZ() - g.getZ(), c.getX() - g.getX()) * Mth.RAD_TO_DEG) - 90.0F);
                g.yBodyRot = g.getYRot(); g.yHeadRot = g.getYRot();
                g.startEating(c);
                return;
            }
            g.entityData.set(CRAWL, d > 2.5);
            if (--repath <= 0) {
                repath = 8;
                g.getNavigation().moveTo(c, d > 2.5 ? 1.0 + GluttonConfig.CRAWL_BONUS.get() : 1.0);
            }
            if (g.tickCount % 30 == 0) g.playSound(ModSounds.GLUTTON_SNIFF.get(), 0.8F, 1.0F + g.random.nextFloat() * 0.2F);
        }
    }

    /** 근처에서 무언가 죽음: 냄새 반경 안 탐식자가 고개를 홱 (EncroachEvents 에서 부름) */
    public static void onDeathNearby(ServerLevel level, LivingEntity dead) {
        if (!GluttonConfig.SNAP_TO_DEATH.get()) return;                                     // 동족의 죽음에도 고개를 홱 (먹을 것)
        double R = GluttonConfig.SCENT_RADIUS.get();
        for (CorpseGluttonEntity g : level.getEntitiesOfClass(CorpseGluttonEntity.class, dead.getBoundingBox().inflate(R), e -> e != dead && e.isAlive() && !e.isEating())) {
            g.pulse(FX_SNAP);
            g.getLookControl().setLookAt(dead, 60, 60);
            g.playSound(ModSounds.GLUTTON_SNIFF.get(), 1.0F, 1.2F);
        }
    }

    // ---------------------------------------------------------------- 틱 · 피해 · 사망
    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) {
            crawlAO = crawlA;
            crawlA += ((this.entityData.get(CRAWL) ? 1.0F : 0.0F) - crawlA) * 0.2F;
            runAO = runA;
            runA += ((this.entityData.get(RUN) ? 1.0F : 0.0F) - runA) * 0.15F;
            climbAO = climbA;
            climbA += ((this.entityData.get(CLIMB_WALL) ? 1.0F : 0.0F) - climbA) * 0.25F;
            if (this.isAlive() && getStacks() > 0 && this.random.nextInt(40 - getStacks() * 8) == 0)        // 부푼 배에서 피가 뚝
                this.level().addParticle(ParticleTypes.DRIPPING_DRIPSTONE_LAVA, this.getX() + this.random.nextGaussian() * 0.15, this.getY() + 0.8 * this.getScale(), this.getZ() + this.random.nextGaussian() * 0.15, 0, 0, 0);
            return;
        }
        tickHunt();
        if (biteCd > 0) biteCd--;
        if (mawCd > 0) mawCd--;
        if (vomitCd > 0) vomitCd--;
        if (clawCd > 0) clawCd--;
        if (glareT > 0) glareT--;
        if (rageT > 0) {
            rageT--;
            if (this.tickCount % 4 == 0 && this.level() instanceof ServerLevel sl)
                sl.sendParticles(RAGE, this.getX(), this.getY() + 1.9 * this.getScale(), this.getZ(), 2, 0.25, 0.15, 0.25, 0);
        }
    }

    /**
     * 원숭이 걸음: 평소엔 느리게 어슬렁 (speed × idleSpeedMult). 새 적을 발견하면 멈춰 서서 비명(screamTicks) →
     * 네 발로 질주 (runSpeed, 도망치는 시민보다 빠름) → runStopDistance 안에서 일어서서 공격
     */
    private void tickHunt() {
        if (screamCd > 0) screamCd--;
        if (pounceCd > 0) pounceCd--;
        // 놓치지 않는 추적: 정한 대상은 죽거나 추적 거리 밖에 giveUpTicks 동안 있을 때까지 붙잡음 (안 보여도 냄새로 방향을 앎)
        LivingEntity cur = this.getTarget();
        if (chase != null && (!chase.isAlive() || chase.isRemoved() || chase.level() != this.level() || !this.canAttack(chase))) { chase = null; lostT = 0; }
        boolean fresh = false;
        if (cur != null && cur.isAlive() && cur != chase) { chase = cur; lostT = 0; fresh = true; }
        if (chase != null) {
            lostT = this.distanceTo(chase) > GluttonConfig.FOLLOW.get() ? lostT + 1 : 0;
            if (lostT >= (ai() ? com.example.encroach.AiConfig.GL_MEMORY.get() * 20 : GluttonConfig.LOST_TICKS.get())) { chase = null; lostT = 0; }
            else if (cur == null) {
                if (ai()) com.example.encroach.ai.EncroachAi.forceTarget(this, chase);          // 기억 3분: 안 보여도 냄새로 쫓음 (거르기 없이)
                else this.setTarget(chase);
            }
        }
        tickMoves();
        LivingEntity t = this.getTarget();
        boolean eating = eatT >= 0;
        if (fresh && t != null && t != lastTarget && t.isAlive() && !eating && screamCd <= 0 && !super.striking() && this.isAlive()) {   // 새 대상 발견!
            screamT = GluttonConfig.SCREAM_TICKS.get();
            screamCd = GluttonConfig.SCREAM_COOLDOWN.get();
            if (screamT > 0) {
                this.getNavigation().stop();
                pulse(FX_SCREAM);
                this.playSound(ModSounds.GLUTTON_RAGE.get(), 2.5F, 0.75F + this.random.nextFloat() * 0.1F);
            }
            double R = GluttonConfig.SCREAM_ALERT.get();
            if (R > 0) for (net.minecraft.world.entity.Mob m : this.level().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, this.getBoundingBox().inflate(R),
                    e -> e != this && e.isAlive() && InfectedHumanEntity.isInfected(e) && e.getTarget() == null)) m.setTarget(t);
        }
        lastTarget = t;
        if (screamT > 0) {
            screamT--;
            this.getNavigation().stop();
            this.setDeltaMovement(this.getDeltaMovement().multiply(0, 1, 0));
            if (t != null) this.getLookControl().setLookAt(t, 30, 30);
            if (screamT % 4 == 0 && this.level() instanceof ServerLevel sl) blood(local(0.6 * this.getScale(), 1.6 * this.getScale(), 0), 3, 0.12);   // 침·피가 튐
        }
        boolean climbing = this.entityData.get(CLIMB_WALL);
        boolean run = t != null && t.isAlive() && !eating && screamT <= 0 && !climbing && pounceT < 0 && vaultT < 0 && dropT < 0 && this.distanceTo(t) > GluttonConfig.RUN_STOP.get();
        if (this.entityData.get(RUN) != run) this.entityData.set(RUN, run);
        // 속도: 질주 / 대상 있음 · 시체로 기어감 / 평소 어슬렁
        double sp = run ? GluttonConfig.RUN_SPEED.get() / 1.15                                   // StrikeGoal 이 ×1.15 로 쫓음
                : t != null || this.entityData.get(CRAWL) || eating ? GluttonConfig.SPEED.get()
                : GluttonConfig.SPEED.get() * GluttonConfig.IDLE_MULT.get();
        if (rageMoveT > 0) { rageMoveT--; sp *= 1.0 + com.example.encroach.AiConfig.GL_RAGE_SPEED.get(); }
        var a = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (a != null && Math.abs(a.getBaseValue() - sp) > 1.0E-4) a.setBaseValue(sp);
    }

    // ---------------------------------------------------------------- ★ 덮치기 · 벽 넘기 · 벽 타기 · E 벽에서 덮치기
    private final java.util.Set<Integer> exHitIds = new java.util.HashSet<>();
    private int climbOff;

    private static Vec3 flat(Vec3 v) { Vec3 h = new Vec3(v.x, 0, v.z); return h.lengthSqr() < 1.0E-6 ? Vec3.ZERO : h.normalize(); }
    private Vec3 toChase() { return chase == null ? forward() : flat(chase.position().subtract(this.position())); }
    private void stopFeet() { this.getNavigation().stop(); Vec3 d = this.getDeltaMovement(); this.setDeltaMovement(0, d.y, 0); }

    /** 덮치기·벽 덮치기 공통 판정: 중심 (앞 1.1, 위 0.6) 반경 R — 대상마다 한 번 */
    private boolean exHit(ServerLevel sl, double R, float dmg, double infect) {
        float sc = this.getScale();
        boolean any = false;
        for (LivingEntity e : sphere(sl, local(1.1 * sc, 0.6 * sc, 0), R * sc)) any |= exDamage(e, dmg, infect);
        return any;
    }
    private boolean exDamage(LivingEntity e, float dmg, double infect) {
        if (!exHitIds.add(e.getId())) return false;
        if (!e.hurt(this.damageSources().mobAttack(this), dmg)) { exHitIds.remove(e.getId()); return false; }
        int kd = GluttonConfig.KNOCKDOWN_TICKS.get();
        if (kd > 0) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, kd, 2));                // 넘어뜨림: 구속 III
        if (this.random.nextDouble() < infect) MyceliumEffect.stack(e);
        blood(e.position().add(0, e.getBbHeight() * 0.5, 0), 16, 0.3);
        return true;
    }

    /** 앞(대상 쪽) 벽 높이: 발 높이부터 위로 막힌 칸 수 (0 = 벽 없음) */
    private int wallAhead(Vec3 dir) {
        BlockPos base = BlockPos.containing(this.getX() + dir.x * (this.getBbWidth() * 0.5 + 0.6), this.getY() + 0.1, this.getZ() + dir.z * (this.getBbWidth() * 0.5 + 0.6));
        int h = 0;
        while (h < 6 && !this.level().getBlockState(base.above(h)).getCollisionShape(this.level(), base.above(h)).isEmpty()) h++;
        if (h == 1 && this.level().getBlockState(base).getCollisionShape(this.level(), base).max(net.minecraft.core.Direction.Axis.Y) > 1.0) h = 2;   // 울타리·담
        return h;
    }

    private void tickMoves() {
        if (!(this.level() instanceof ServerLevel sl)) return;
        float sc = this.getScale();
        LivingEntity c = chase != null && chase == this.getTarget() ? chase : null;
        // ★ 덮치기 (22틱): 0~7 몸 낮춤(6틱까지 대상 쪽으로) → 8 도약 → 8~16 몸통 닿으면 명중 → 14 판정 → 22 끝
        if (pounceT >= 0) {
            pounceT++;
            float dmg = GluttonConfig.POUNCE_DAMAGE.get().floatValue() * grow() * rageMult();
            double inf = GluttonConfig.POUNCE_INFECT.get();
            if (pounceT < 8) { stopFeet(); if (c != null && pounceT < 6) faceTo(c); }
            if (pounceT == 8) {
                Vec3 d = c != null ? toChase() : forward();
                double v = GluttonConfig.POUNCE_SPEED.get();
                this.setDeltaMovement(d.x * v, GluttonConfig.POUNCE_LIFT.get(), d.z * v);
                this.hasImpulse = true;
                this.playSound(ModSounds.GLUTTON_RAGE.get(), 1.6F, 1.3F);
            }
            if (pounceT >= 8 && pounceT <= 16)
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.15), this::isFoe)) exDamage(e, dmg, inf);
            if (pounceT == 14 && !exHit(sl, GluttonConfig.POUNCE_RADIUS.get(), dmg, inf)) retryHit = -14;        // 빗나가면 15틱에 한 번 더
            if (pounceT == 15 && retryHit == -14) { retryHit = -1; exHit(sl, GluttonConfig.POUNCE_RADIUS.get(), dmg, inf); }
            if (pounceT >= 22) { pounceT = -1; pounceCd = GluttonConfig.POUNCE_COOLDOWN.get(); this.fallDistance = 0; }
            return;
        }
        // E 벽에서 떨어지며 덮치기 (16틱): 0~4 벽을 놓고 대상 쪽으로 → 10 판정 → 16 끝, 낙하 피해 없음
        if (dropT >= 0) {
            dropT++;
            float dmg = GluttonConfig.DROP_DAMAGE.get().floatValue() * grow() * rageMult();
            if (c != null && dropT < 7) faceTo(c);
            if (dropT <= 4) {
                Vec3 d = c != null ? c.position().subtract(this.position()).normalize() : forward();
                this.setDeltaMovement(d.scale(0.5));
                this.hasImpulse = true;
            }
            if (dropT == 10 && !exHit(sl, GluttonConfig.POUNCE_RADIUS.get(), dmg, GluttonConfig.POUNCE_INFECT.get())) retryHit = -10;
            if (dropT == 11 && retryHit == -10) { retryHit = -1; exHit(sl, GluttonConfig.POUNCE_RADIUS.get(), dmg, GluttonConfig.POUNCE_INFECT.get()); }
            this.fallDistance = 0;
            if (dropT >= 16) dropT = -1;
            return;
        }
        // 벽 넘기 (16틱, 공격 아님): 4틱에 위 0.55 + 앞 0.35 → 12틱 착지
        if (vaultT >= 0) {
            vaultT++;
            Vec3 d = c != null ? toChase() : forward();
            if (vaultT < 4) stopFeet();
            if (vaultT == 4) { this.setDeltaMovement(d.x * 0.35, 0.55, d.z * 0.35); this.hasImpulse = true; }
            else if (vaultT > 4 && vaultT <= 12) { Vec3 m = this.getDeltaMovement(); this.setDeltaMovement(d.x * 0.35, m.y, d.z * 0.35); }
            if (vaultT >= 16) { vaultT = -1; stuckT = 0; this.fallDistance = 0; }
            return;
        }
        if (c == null || eatT >= 0) {
            if (this.entityData.get(CLIMB_WALL)) this.entityData.set(CLIMB_WALL, false);
            stuckT = 0; lastPos = this.position();
            return;
        }
        Vec3 dir = toChase();
        double dist = this.distanceTo(c);
        // 벽에 붙어 있음
        if (this.entityData.get(CLIMB_WALL)) {
            double below = this.getY() - c.getY();
            double side = Math.sqrt(Math.pow(c.getX() - this.getX(), 2) + Math.pow(c.getZ() - this.getZ(), 2));
            if (below >= 0 && below <= GluttonConfig.DROP_BELOW.get() && side <= GluttonConfig.DROP_SIDE.get() + this.getBbWidth() * 0.5) {
                this.entityData.set(CLIMB_WALL, false);
                dropT = 0; exHitIds.clear(); retryHit = -1;
                exPulse(EX_DROP);
                this.playSound(ModSounds.GLUTTON_RAGE.get(), 1.8F, 1.2F);
                return;
            }
            if (this.horizontalCollision) {
                climbOff = 0;
                this.setDeltaMovement(dir.x * 0.12, GluttonConfig.CLIMB_SPEED.get(), dir.z * 0.12);
                if (this.tickCount % 6 == 0) this.playSound(ModSounds.GLUTTON_SNIFF.get(), 0.5F, 0.6F);
            } else if (++climbOff > 3 || this.onGround()) {                                  // 벽 꼭대기를 넘었거나 떨어짐
                this.entityData.set(CLIMB_WALL, false);
                climbOff = 0;
                if (!this.onGround()) this.setDeltaMovement(dir.x * 0.3, Math.max(0.2, this.getDeltaMovement().y), dir.z * 0.3);
            }
            return;
        }
        // ★ 덮치기 시작: 질주 중 3~6칸, 보임, 땅 위
        if (this.entityData.get(RUN) && pounceCd <= 0 && !super.striking() && screamT <= 0 && this.onGround()
                && dist >= GluttonConfig.POUNCE_MIN.get() && dist <= GluttonConfig.POUNCE_MAX.get() && this.hasLineOfSight(c)) {
            pounceT = 0; exHitIds.clear(); retryHit = -1;
            if (this.entityData.get(RUN)) this.entityData.set(RUN, false);
            stopFeet();
            exPulse(EX_POUNCE);
            return;
        }
        // 길 막힘 판단: 쫓는 중인데 제자리 · 벽에 부딪힘
        boolean moving = this.position().subtract(lastPos).horizontalDistance() > 0.03;
        lastPos = this.position();
        boolean chasing = !super.striking() && screamT <= 0 && dist > GluttonConfig.RUN_STOP.get();
        if (chasing && (this.horizontalCollision || !moving)) stuckT++; else stuckT = 0;
        boolean above = c.getY() > this.getY() + 1.5;
        if (chasing && !this.horizontalCollision && stuckT >= GluttonConfig.STUCK_TICKS.get() && this.onGround()) {   // 길을 못 찾고 서 있음 → 대상 쪽으로 몸을 밀어 벽에 붙음
            Vec3 m = this.getDeltaMovement(); this.setDeltaMovement(dir.x * 0.2, m.y, dir.z * 0.2);
        }
        if (chasing && this.horizontalCollision && (stuckT >= GluttonConfig.STUCK_TICKS.get() || (above && stuckT >= 4) || stuckT >= 6)) {
            int h = wallAhead(dir);
            if (h >= 1 && h <= 2 && this.onGround()) {
                BlockPos top = BlockPos.containing(this.getX() + dir.x * (this.getBbWidth() * 0.5 + 0.6), this.getY() + 0.1 + h, this.getZ() + dir.z * (this.getBbWidth() * 0.5 + 0.6));
                if (this.level().getBlockState(top).getCollisionShape(this.level(), top).isEmpty() && this.level().getBlockState(top.above()).getCollisionShape(this.level(), top.above()).isEmpty()) {
                    vaultT = 0; stuckT = 0;
                    faceTo(c);
                    exPulse(EX_VAULT);
                    return;
                }
            }
            if (h >= 3 || (h >= 1 && above)) { this.entityData.set(CLIMB_WALL, true); climbOff = 0; stuckT = 0; }
        }
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean eating = eatT >= 0;
        if (eating) amount *= GluttonConfig.EAT_DAMAGE_MULT.get().floatValue();
        boolean ok = super.hurt(src, amount);
        if (!ok || this.level().isClientSide || !this.isAlive()) return ok;
        if (eating) {
            pulse(FX_GLARE); glareT = 24;
            if (src.getEntity() instanceof LivingEntity a) this.getLookControl().setLookAt(a, 60, 60);
            if (amount >= GluttonConfig.INTERRUPT_DAMAGE.get() || ai() && com.example.encroach.AiConfig.GL_EAT_ANY_HIT.get()) {   // 먹기 중단 → 노려보며 분노
                stopEating();
                rageT = GluttonConfig.RAGE_TICKS.get();
                if (ai()) rageMoveT = com.example.encroach.AiConfig.GL_RAGE_TICKS.get();     // 3단계: 분노 — 이동 +10% 10초
                this.playSound(ModSounds.GLUTTON_RAGE.get(), 1.4F, 0.9F);
                if (src.getEntity() instanceof LivingEntity a && InfectedHumanEntity.isPrey(a)) this.setTarget(a);
            }
        }
        return ok;
    }

    @Override protected int deathTicks() { return 40; }
    @Override
    protected void tickDeath() {
        if (this.deathTime == 0 && eatT >= 0) stopEating();
        super.tickDeath();
        if (!(this.level() instanceof ServerLevel sl)) return;
        int s = getStacks();
        if (this.deathTime == 36 && s > 0) {                                                       // 배 아가리가 터짐
            float sc = this.getScale();
            this.playSound(ModSounds.GLUTTON_MAW.get(), 1.6F, 0.6F);
            Vec3 b = local(0.6 * sc, 0.5 * sc, 0);
            blood(b, 40 + 15 * s, 0.5);
            sl.sendParticles(ParticleTypes.ITEM_SLIME, b.x, b.y, b.z, 10, 0.4, 0.2, 0.4, 0.1);
            int n = (s / 3) * GluttonConfig.MAGGOTS_PER_STACK.get();                     // 성장 3단계마다
            Player near = sl.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 24, true);
            for (int i = 0; i < n; i++) {
                Mob m = ModEntities.BROOD_MAGGOT.get().create(sl);
                if (m == null) break;
                m.moveTo(b.x + (this.random.nextDouble() - 0.5) * 0.4, this.getY() + 0.2, b.z + (this.random.nextDouble() - 0.5) * 0.4, this.random.nextFloat() * 360, 0);
                m.finalizeSpawn(sl, sl.getCurrentDifficultyAt(this.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
                m.setDeltaMovement((this.random.nextDouble() - 0.5) * 0.35, 0.3, (this.random.nextDouble() - 0.5) * 0.35);
                sl.addFreshEntity(m);
                if (near != null && !near.isCreative() && !near.isSpectator()) m.setTarget(near);
            }
        }
        if (this.deathTime == deathTicks() - 1 && GluttonConfig.LEAVE_CORPSE.get() && !this.isInWater())   // 자기 시체 (다른 탐식자도 먹을 수 있음)
            CorpseEntity.spawnFrom(sl, this);
    }
    @Override protected boolean shouldDropLoot() { return false; }

    @Override protected SoundEvent getAmbientSound() { return isEating() ? null : ModSounds.GLUTTON_IDLE.get(); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return ModSounds.GLUTTON_HURT.get(); }
    @Override protected SoundEvent getDeathSound() { return ModSounds.GLUTTON_DEATH.get(); }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Stacks", getStacks());
    }
    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(STACKS, Mth.clamp(tag.getInt("Stacks"), 0, 20));
        applyStacks();
    }

    /** 자연 스폰: 밤(지상) 또는 하늘이 안 보이는 동굴 입구 · 지하. 근처 시체 3구 이상이면 ×2, 마을 근처면 ×1.5 */
    public static boolean spawnRule(EntityType<CorpseGluttonEntity> t, ServerLevelAccessor l, MobSpawnType r, BlockPos p, RandomSource rnd) {
        if (l.getDifficulty() == Difficulty.PEACEFUL || !Monster.checkMonsterSpawnRules(t, l, r, p, rnd)) return false;
        if (r != MobSpawnType.NATURAL && r != MobSpawnType.CHUNK_GENERATION) return true;
        if (GluttonConfig.NIGHT_ONLY.get() && l.canSeeSky(p) && l.getLevel().isDay()) return false;
        double chance = GluttonConfig.CHANCE.get();
        double R = GluttonConfig.CORPSE_SEARCH.get();
        AABB box = new AABB(p).inflate(R);
        if (l.getEntitiesOfClass(CorpseEntity.class, box, c -> !c.isBones()).size() >= GluttonConfig.CORPSE_COUNT.get()) chance *= GluttonConfig.CORPSE_BONUS.get();
        if (!l.getEntitiesOfClass(AbstractVillager.class, new AABB(p).inflate(48)).isEmpty()) chance *= GluttonConfig.VILLAGE_BONUS.get();
        return rnd.nextDouble() < chance;
    }
}
