package com.example.encroach.entity.infected.sea;

import com.example.encroach.SeaConfig;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.entity.infected.InfectedHumanEntity;
import com.example.encroach.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 촉수 포박충 — 체력 30 / 공격력 4 / 일반 등급. 바다·강의 수심 8칸 이상, 밤에 많이 나옴.
 *  관절: 몸통(머리 주머니 — 앞쪽이 세로로 갈라져 양쪽으로 열리는 두 짝 포함) + 촉수 8개 × 6마디(끝마디 뼈 갈고리). 반투명 살갗.
 *  모드 감염체 질감: 멍든 보랏빛 썩은 살 + 찢긴 생살 + 감염 핏줄, 갈라지면 이빨 아가리와 기생체 핵의 붉은 눈이 드러남
 *  패턴 (판정 위치는 모델에서 잰 값: 잡는 촉수 뼈 갈고리 끝 = 앞 3.0, 위 0.5):
 *  1) 잡기: 머리 주머니가 갈라지며 앞 촉수 둘을 높이 쳐들어 감았다가(예비 0.45초) 12틱째 채찍처럼 뻗어 잡음. 3초 동안 최대 5칸 깊이까지 끌고 내려가고,
 *     잡혀 있는 동안 산소가 2배로 빨리 줄어듦. 보트에 탄 상대는 보트에서 끌어내림
 *  2) 조이기: 잡은 상대를 감아 1초마다 피해
 *     대응: 잡혀 있는 동안 2번 때리면 촉수가 풀림
 *  3) 먹물: 체력이 절반 아래로 떨어지면(위험할 때) 연막을 뿌려 3초 실명시키고 잡은 것을 놓고 달아남 (15초 대기)
 *  4) 위장 매복: 상대가 없으면 바닥에 납작 엎드려 바닥 블록 색으로 숨음. 4칸 안으로 오면 확 펼치며 덮쳐 잡기
 *  + 연어 떼가 곁에 오래 붙어 있으면 합체해 조수 아가리가 됨
 */
public class TentacleBinderEntity extends SeaInfected {
    private static final EntityDataAccessor<Integer> GRAB = SynchedEntityData.defineId(TentacleBinderEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CAMO = SynchedEntityData.defineId(TentacleBinderEntity.class, EntityDataSerializers.BOOLEAN);
    public static final int FX_GRAB = 0, FX_INK = 1, FX_AMBUSH = 2;

    private int grabT, grabHits, inkCd = 100, inkT = -1, fleeT, stillT, fuseT;
    private double grabFloor;
    private LivingEntity grabbed;
    private float grabA, grabAO, camoA, camoAO;
    private int camoCol = -1, camoScan;

    public TentacleBinderEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 8;
        stats(SeaConfig.OCT_HEALTH.get(), SeaConfig.OCT_DAMAGE.get());
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 30.0).add(Attributes.MOVEMENT_SPEED, 1.1)
                .add(Attributes.ATTACK_DAMAGE, 4.0).add(Attributes.FOLLOW_RANGE, 20.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.3);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(GRAB, -1); b.define(CAMO, false); }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new ReturnToWaterGoal(this, 1.4));
        this.goalSelector.addGoal(2, new StrikeGoal(this, 1.3));
        this.goalSelector.addGoal(6, new RandomSwimmingGoal(this, 0.8, 40) {
            @Override public boolean canUse() { return !camo() && super.canUse(); }
        });
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false, InfectedHumanEntity::isPrey));
    }

    public boolean camo() { return this.entityData.get(CAMO); }
    private void setCamo(boolean b) { this.entityData.set(CAMO, b); }

    // ---- 1) 잡기 (모델: gt 0~9 예비, 12틱째 판정)
    @Override protected double strikeStart() { return 4.2; }   // 촉수 1.5배: 손 끝까지 잰 잡기 사거리 (앞 3.8~4.4 + 손가락)
    @Override protected int strikeWindup() { return 12; }
    @Override protected Vec3 strikePoint() { return local(4.0, 0.3, 0); }
    @Override protected double strikeReach() { return 0.9; }
    @Override protected int strikeCooldown() { return 50; }
    @Override protected boolean canStrike(LivingEntity t) { return grabT <= 0 && fleeT <= 0; }
    @Override protected boolean busy() { return grabT > 0 || fleeT > 0 || camo(); }

    @Override
    protected void beginStrike(LivingEntity t) {
        pulse(FX_GRAB);
        this.playSound(ModSounds.SEA_TENTACLE_LASH.get(), 1.0F, 0.9F + this.random.nextFloat() * 0.2F);
    }

    @Override
    protected void strikeHit(LivingEntity t) {
        if (!this.doHurtTarget(t)) return;
        if (t.getVehicle() instanceof Boat) t.stopRiding();                      // 보트에서 끌어내림
        grabbed = t; grabT = SeaConfig.OCT_GRAB_TICKS.get(); grabHits = 0;
        grabFloor = this.getY() - SeaConfig.OCT_GRAB_DEPTH.get();
        this.entityData.set(GRAB, t.getId());
        this.playSound(ModSounds.SEA_GRAB.get(), 1.0F, 1.0F);
    }

    private void release() {
        if (grabT > 0) strikeCd = 40;
        grabT = 0; grabbed = null; this.entityData.set(GRAB, -1);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel sl) || !this.isAlive()) return;
        if (inkCd > 0) inkCd--;
        if (inkT >= 0 && ++inkT >= 7) { inkT = -1; inkBurst(); }
        LivingEntity t = this.getTarget();
        // ---- 잡고 끌고 내려가며 조이기
        if (grabT > 0) {
            LivingEntity g = grabbed;
            if (g == null || !g.isAlive() || g.distanceTo(this) > 6 || g.getVehicle() != null) { release(); return; }
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.5, 0, 0.5).add(0, this.getY() > grabFloor && this.isInWater() ? -0.07 : 0.0, 0));
            holdAt(g, 1.1, 0.4, 0.55);
            if (g.isUnderWater()) g.setAirSupply(Math.max(-19, g.getAirSupply() - SeaConfig.OCT_AIR_EXTRA.get()));   // 산소가 2배로 빨리 줄어듦
            int every = SeaConfig.OCT_SQUEEZE_EVERY.get();
            if (grabT % every == every / 2) {
                g.invulnerableTime = 0;
                if (g.hurt(this.damageSources().mobAttack(this), SeaConfig.OCT_SQUEEZE.get().floatValue())) blood(g.position().add(0, g.getBbHeight() * 0.5, 0), 5, 0.2);
            }
            if (--grabT <= 0) release();
            return;
        }
        // ---- 먹물 뒤 달아나기
        if (fleeT > 0) {
            fleeT--;
            if (t != null) {
                Vec3 away = this.position().subtract(t.position()).normalize();
                this.getNavigation().moveTo(this.getX() + away.x * 8, this.getY() + away.y * 4, this.getZ() + away.z * 8, 1.6);
            }
            return;
        }
        // ---- 위장 매복
        if (camo()) {
            this.getNavigation().stop();
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.2, 1.0, 0.2));
            if (t != null && t.isAlive() && this.distanceTo(t) < SeaConfig.OCT_AMBUSH_RANGE.get() && this.hasLineOfSight(t)) ambush(t);
        } else if (t == null && this.isInWater()) {
            boolean floor = this.onGround() || !this.level().getFluidState(this.blockPosition().below()).isSource();
            stillT = floor && this.getDeltaMovement().horizontalDistanceSqr() < 0.004 ? stillT + 1 : 0;
            if (stillT > 60) { setCamo(true); stillT = 0; }
        }
        // ---- 합체: 곁에 찢긴 연어가 오래 붙어 있으면 조수 아가리로
        if (this.tickCount % 20 == 0) {
            List<GuttedSalmonEntity> near = sl.getEntitiesOfClass(GuttedSalmonEntity.class, this.getBoundingBox().inflate(3.0), e -> e.isAlive() && e.getTarget() == null);
            fuseT = near.size() >= SeaConfig.TM_FUSE_SALMON.get() ? fuseT + 20 : 0;
            if (fuseT >= SeaConfig.TM_FUSE_TICKS.get()) fuse(sl, near);
        }
    }

    private void ambush(LivingEntity t) {
        setCamo(false);
        pulse(FX_AMBUSH);
        this.playSound(ModSounds.SEA_TENTACLE_LASH.get(), 1.3F, 0.7F);
        dashAt(t, 0.7);
        strikeT = 5; strikeTarget = t; strikeCd = strikeCooldown();               // 펼치며 덮침 → 7틱 뒤 잡기 판정
    }

    /** 먹물: 몸통을 쥐어짜며 아가리를 활짝 열고(예비 0.35초) 7틱째 연막을 뿜음 */
    private void ink(LivingEntity from) {
        inkCd = SeaConfig.OCT_INK_COOLDOWN.get(); inkT = 0;
        release(); setCamo(false);
        pulse(FX_INK);
        this.playSound(ModSounds.SEA_INK.get(), 1.2F, 0.8F);
    }

    private void inkBurst() {
        fleeT = 50;
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 1.0, this.getZ(), 140, 1.3, 1.0, 1.3, 0.06);
            for (Player p : sl.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(5.0)))
                if (InfectedHumanEntity.isPrey(p)) p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, SeaConfig.OCT_INK_BLIND.get(), 0));
        }
    }

    private void fuse(ServerLevel sl, List<GuttedSalmonEntity> near) {
        TidemawEntity m = ModEntities.TIDEMAW.get().create(sl);
        if (m == null) return;
        m.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0);
        m.finalizeSpawn(sl, sl.getCurrentDifficultyAt(this.blockPosition()), MobSpawnType.CONVERSION, null);
        int n = 0;
        for (GuttedSalmonEntity s : near) { if (n++ >= SeaConfig.TM_FUSE_SALMON.get()) break; s.discard(); }
        sl.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, this.getX(), this.getY() + 1, this.getZ(), 80, 1.0, 1.0, 1.0, 0.1);
        blood(this.position().add(0, 1, 0), 40, 0.8);
        sl.addFreshEntity(m);
        m.playSound(ModSounds.SEA_FUSE.get(), 2.0F, 1.0F);
        this.discard();
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean ok = super.hurt(src, amount);
        if (!ok || this.level().isClientSide) return ok;
        if (camo()) setCamo(false);
        stillT = 0;
        if (grabT > 0 && ++grabHits >= SeaConfig.OCT_RELEASE_HITS.get()) release();   // 잡은 촉수를 2번 때리면 풀림
        if (this.isAlive() && inkCd <= 0 && this.getHealth() < this.getMaxHealth() * SeaConfig.OCT_INK_HEALTH.get())
            ink(src.getEntity() instanceof LivingEntity l ? l : null);
        return ok;
    }

    /** 분사 헤엄: 모델의 몸통 수축 박동(JET)과 같은 주기로 빨라졌다 느려짐 */
    @Override protected float speedPulse() { return 0.55F + 0.9F * (0.5F + 0.5F * Mth.sin(this.tickCount * 0.35F)); }
    @Override protected int deathTicks() { return 50; }
    @Override protected double deathBuoyancy() { return -0.02; }

    // ---------------------------------------------------------------- 클라이언트
    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            grabAO = grabA; camoAO = camoA;
            grabA += ((this.entityData.get(GRAB) >= 0 ? 1.0F : 0.0F) - grabA) * 0.3F;
            camoA += ((camo() ? 1.0F : 0.0F) - camoA) * 0.08F;
            if (--camoScan <= 0) {                                                        // 바닥 블록 색 (10틱마다)
                camoScan = 10;
                BlockPos fp = floorBelow();
                BlockState st = this.level().getBlockState(fp);
                MapColor mc = st.getMapColor(this.level(), fp);
                camoCol = mc == MapColor.NONE ? -1 : 0xFF000000 | mc.col;
            }
        }
    }

    @Override
    protected void onPulse(int i) {
        if (i == FX_AMBUSH) for (int k = 0; k < 16; k++)
            this.level().addParticle(ParticleTypes.BUBBLE, this.getRandomX(1.0), this.getY() + this.random.nextDouble(), this.getRandomZ(1.0), 0, 0.15, 0);
    }

    public float getGrabAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0, 1), grabAO, grabA); }
    public float getCamoAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0, 1), camoAO, camoA); }
    /** 위장 색: 하양(원래 색) → 바닥 블록 지도 색 (반쯤 밝게) */
    public int getCamoTint(float pt) {
        float c = getCamoAnim(pt);
        if (c < 0.01F || camoCol == -1) return -1;
        int r = (camoCol >> 16) & 255, g = (camoCol >> 8) & 255, b = camoCol & 255;
        r = (int) Mth.lerp(c, 255, Math.min(255, r + 40)); g = (int) Mth.lerp(c, 255, Math.min(255, g + 40)); b = (int) Mth.lerp(c, 255, Math.min(255, b + 40));
        return FastColor.ARGB32.color(255, r, g, b);
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putBoolean("Camo", camo()); }
    @Override public void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag); setCamo(tag.getBoolean("Camo")); }

    @Override protected SoundEvent getAmbientSound() { return ModSounds.SEA_GURGLE.get(); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.SQUID_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.SQUID_DEATH; }
    @Override public float getVoicePitch() { return super.getVoicePitch() * 0.6F; }

    /** 자연 스폰: 수심 8칸 이상, 밤엔 항상 · 낮엔 설정 확률 */
    public static boolean spawnRule(EntityType<TentacleBinderEntity> t, ServerLevelAccessor l, MobSpawnType r, BlockPos p, RandomSource rnd) {
        if (l.getDifficulty() == Difficulty.PEACEFUL || !l.getFluidState(p).is(net.minecraft.tags.FluidTags.WATER)) return false;
        int depth = 0;
        while (depth < 8 && l.getFluidState(p.above(depth + 1)).is(net.minecraft.tags.FluidTags.WATER)) depth++;
        if (depth < 8) return false;
        boolean night = l.getLevel().isNight();
        return night || rnd.nextDouble() < SeaConfig.OCT_DAY_SPAWN.get();
    }

    static boolean entityGone(Entity e) { return e == null || e.isRemoved(); }
}
