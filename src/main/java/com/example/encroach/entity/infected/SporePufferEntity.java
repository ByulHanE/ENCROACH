package com.example.encroach.entity.infected;

import com.example.encroach.effect.MyceliumEffect;
import com.example.encroach.entity.ModEntities;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

/**
 * 포자 복어 (감염된 복어). 체력 12 — 바닐라 복어 3, 비슷한 크기의 감염 박쥐 6·구더기 7보다 조금 질기게.
 *  패턴 (위치는 블록 단위, 몸 중심 기준. 모델에서 잰 값):
 *  1) 팽창 가시: 대상이 3칸 안이면 부풀어 3초 유지. 부푼 동안 가시 끝까지 반지름 0.95칸 안에 닿은 적: 피해 3 + 독 3초 + 20% 균사 침투
 *     (같은 대상은 1초에 한 번). 부푼 동안은 느려짐
 *  2) 가시 사출: 3~12칸, 4.5초마다. 5틱 동안 몸을 오므렸다가 7틱째 확 부풀며 가시 5발을 부채꼴(±16°)로 쏨
 *  3) 포자 폭발: 체력이 30% 아래로 떨어지면 한 번: 14틱 동안 터질 듯 부풀다가 스스로 터짐
 *     → 반지름 3.5 포자 구름(독·메스꺼움 5초) + 사방으로 가시 10발. 자기도 죽음
 */
public class SporePufferEntity extends AquaticInfected {
    private static final EntityDataAccessor<Boolean> INFLATED = SynchedEntityData.defineId(SporePufferEntity.class, EntityDataSerializers.BOOLEAN);
    public static final int FX_VOLLEY = 0, FX_BURST = 1;
    private static final double SPIKE_R = 0.95;
    private int inflateT, volleyCd = 60, volleyT = -1, burstT = -1;
    private boolean burstUsed;
    private final Map<Integer, Integer> touched = new HashMap<>();
    private float infA, infAO;

    public SporePufferEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 12.0)
                .add(Attributes.MOVEMENT_SPEED, 0.9)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.FOLLOW_RANGE, 16.0);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(INFLATED, false); }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new ReturnToWaterGoal(this, 1.3));
        this.goalSelector.addGoal(2, new StrikeGoal(this, 1.1));
        this.goalSelector.addGoal(6, new RandomSwimmingGoal(this, 1.0, 20));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false, AquaticInfected::waterPrey));
    }

    @Override protected boolean canStrike(LivingEntity t) { return false; }        // 근접은 몸통 가시로만
    @Override protected boolean busy() { return volleyT >= 0 || burstT >= 0; }
    public boolean inflated() { return this.entityData.get(INFLATED); }
    private Vec3 center() { return this.position().add(0, 0.3, 0); }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel sl)) return;
        LivingEntity t = this.getTarget();
        // ---- 3) 포자 폭발
        if (burstT >= 0) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
            if (++burstT == 14) burst(sl);
            return;
        }
        // ---- 1) 팽창
        if (t != null && this.distanceTo(t) < 3.0) inflateT = 60;
        if (inflateT > 0) inflateT--;
        boolean inf = inflateT > 0 || volleyT >= 0;
        if (inf != inflated()) {
            this.entityData.set(INFLATED, inf);
            this.playSound(inf ? SoundEvents.PUFFER_FISH_BLOW_UP : SoundEvents.PUFFER_FISH_BLOW_OUT, 1.0F, 0.6F);
        }
        if (inf) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.85));
            Vec3 c = center();
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(SPIKE_R),
                    x -> x != this && x.isAlive() && !InfectedHumanEntity.isInfected(x))) {
                if (e.getBoundingBox().distanceToSqr(c) > SPIKE_R * SPIKE_R) continue;
                Integer last = touched.get(e.getId());
                if (last != null && this.tickCount - last < 20) continue;
                touched.put(e.getId(), this.tickCount);
                if (e.hurt(this.damageSources().thorns(this), 3.0F)) {
                    e.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
                    if (this.random.nextFloat() < 0.2F) MyceliumEffect.stack(e);
                    this.playSound(SoundEvents.PUFFER_FISH_STING, 1.0F, 0.7F);
                }
            }
        }
        // ---- 2) 가시 사출 (예비 5틱 → 7틱째 발사)
        if (volleyCd > 0) volleyCd--;
        if (volleyT >= 0) {
            if (t != null) this.getLookControl().setLookAt(t, 60, 60);
            if (++volleyT == 7 && t != null) {
                Vec3 c = center();
                Vec3 to = t.position().add(0, t.getBbHeight() * 0.5, 0).subtract(c).normalize();
                for (int i = -2; i <= 2; i++) {
                    Vec3 d = to.yRot(i * 0.28F).add(0, (this.random.nextDouble() - 0.5) * 0.1, 0).normalize();
                    sl.addFreshEntity(SpineDartEntity.shoot(sl, this, c.add(d.scale(0.6)), d));
                }
                this.playSound(SoundEvents.PUFFER_FISH_STING, 1.2F, 1.4F);
            }
            if (volleyT > 14) { volleyT = -1; volleyCd = 90; }
        } else if (t != null && volleyCd <= 0) {
            double d = this.distanceTo(t);
            if (d > 3 && d < 12 && this.hasLineOfSight(t)) { volleyT = 0; pulse(FX_VOLLEY); this.getNavigation().stop(); }
        }
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean ok = super.hurt(src, amount);
        if (ok && !this.level().isClientSide && this.isAlive()) {
            inflateT = Math.max(inflateT, 40);                                         // 맞으면 일단 부풂
            if (!burstUsed && this.getHealth() <= this.getMaxHealth() * 0.3F) {
                burstUsed = true; burstT = 0; pulse(FX_BURST);
                this.playSound(SoundEvents.PUFFER_FISH_BLOW_UP, 1.5F, 0.4F);
            }
        }
        return ok;
    }

    private void burst(ServerLevel sl) {
        Vec3 c = center();
        AreaEffectCloud cloud = new AreaEffectCloud(sl, c.x, c.y - 0.5, c.z);
        cloud.setRadius(3.5F);
        cloud.setDuration(100);
        cloud.setRadiusPerTick(-0.02F);
        cloud.setParticle(new DustParticleOptions(new Vector3f(0.75F, 0.95F, 0.35F), 1.5F));
        cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
        cloud.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0));
        cloud.setOwner(this);
        sl.addFreshEntity(cloud);
        for (int i = 0; i < 10; i++) {
            double a = i / 10.0 * Math.PI * 2;
            Vec3 d = new Vec3(Math.cos(a), (this.random.nextDouble() - 0.3) * 0.6, Math.sin(a)).normalize();
            sl.addFreshEntity(SpineDartEntity.shoot(sl, this, c.add(d.scale(0.6)), d));
        }
        sl.sendParticles(new DustParticleOptions(new Vector3f(0.75F, 0.95F, 0.35F), 2.0F), c.x, c.y, c.z, 60, 1.2, 1.2, 1.2, 0.05);
        sl.sendParticles(ParticleTypes.BUBBLE, c.x, c.y, c.z, 30, 0.8, 0.8, 0.8, 0.1);
        this.playSound(SoundEvents.SLIME_SQUISH, 2.0F, 0.5F);
        this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.8F, 1.5F);
        this.hurt(this.damageSources().generic(), Float.MAX_VALUE);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            infAO = infA;
            infA += ((inflated() ? 1.0F : 0.0F) - infA) * 0.35F;                    // 빠르게 부풂
        }
    }

    @Override
    protected void clientEffects() {
        if (this.random.nextInt(inflated() ? 3 : 10) == 0)
            this.level().addParticle(new DustParticleOptions(new Vector3f(0.75F, 0.95F, 0.35F), 0.6F), this.getRandomX(0.6), this.getY() + 0.3, this.getRandomZ(0.6), 0, 0.02, 0);
    }

    public float getInflateAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0.0F, 1.0F), infAO, infA); }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.PUFFER_FISH_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.PUFFER_FISH_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.PUFFER_FISH_DEATH; }
    @Override public float getVoicePitch() { return super.getVoicePitch() * 0.6F; }
}
