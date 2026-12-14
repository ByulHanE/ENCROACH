package com.example.encroach.entity.infected;

import com.example.encroach.effect.MyceliumEffect;
import net.minecraft.core.particles.DustParticleOptions;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * 의태 아홀로틀 (감염된 아홀로틀). 물·뭍 겸용, 무성한 동굴 물웅덩이. 체력 20 — 바닐라 아홀로틀 14의 약 1.4배.
 * 멀리선 평범한 분홍 아홀로틀처럼 보임(의태). 다가가면 아래턱째 머리가 갈라지고 붉은 아가미 촉수를 휘두름.
 *  패턴 (위치는 블록 단위, 몸 기준 앞/위. 모델에서 잰 값):
 *  1) 아가미 채찍: 1.8칸 안에서 아가미 6가닥을 뒤로 젖혔다(0~4틱) 머리 위로 넘겨 앞을 후려침. 6틱째 촉수 끝 부근(앞 0.95, 위 0.35)
 *     반지름 0.8 안의 적 모두: 피해 4 + 구속 2초
 *  2) 혀 낚아채기: 2.5~4.2칸, 6초마다: 입을 쩍 벌리고(0~4틱) 혀를 4칸까지 쏨. 6틱째 혀 끝 선 위(앞으로 30° 안)의 대상을 입 앞으로 확 끌어당기고
 *     이어서 물어뜯기(3틱째 판정, 입 앞 0.45칸): 피해 6 + 30% 균사 침투
 *  3) 죽은 척: 체력이 절반 아래가 되면(20초 대기) 배를 뒤집고 4초 동안 누움: 0.5초마다 체력 1 회복.
 *     그 사이 적이 2.5칸 안으로 다가오면 벌떡 덮쳐 바로 물어뜯음
 */
public class MimicAxolotlEntity extends AquaticInfected {
    private static final EntityDataAccessor<Boolean> DEAD = SynchedEntityData.defineId(MimicAxolotlEntity.class, EntityDataSerializers.BOOLEAN);
    public static final int FX_WHIP = 0, FX_TONGUE = 1, FX_BITE = 2;
    private int tongueT = -1, tongueCd = 80, biteT = -1, deadT, deadCd;
    private LivingEntity pulled;
    private float deadA, deadAO;

    public MimicAxolotlEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.4)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.FOLLOW_RANGE, 16.0);
    }

    @Override protected boolean amphibious() { return true; }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(DEAD, false); }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new ReturnToWaterGoal(this, 1.4));
        this.goalSelector.addGoal(2, new StrikeGoal(this, 1.3));
        this.goalSelector.addGoal(6, new net.minecraft.world.entity.ai.goal.RandomSwimmingGoal(this, 0.8, 40));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false, InfectedHumanEntity::isPrey));
    }

    // ---- 1) 아가미 채찍 (모델: gt 0~4 젖힘, 4~6 후려침, 6틱째)
    @Override protected double strikeStart() { return 1.8; }
    @Override protected int strikeWindup() { return 6; }
    @Override protected Vec3 strikePoint() { return local(0.95, 0.35, 0); }
    @Override protected double strikeReach() { return 0.8; }
    @Override protected int strikeCooldown() { return 24; }
    @Override protected boolean busy() { return deadT > 0 || tongueT >= 0 || biteT >= 0; }

    @Override
    protected void beginStrike(LivingEntity t) {
        pulse(FX_WHIP);
        this.playSound(SoundEvents.AXOLOTL_ATTACK, 1.0F, 0.6F);
    }

    @Override
    protected void strikeHit(LivingEntity first) {
        if (!(this.level() instanceof ServerLevel sl)) return;
        Vec3 p = strikePoint();
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(p, p).inflate(0.8 + 1.0),
                x -> x != this && x.isAlive() && !InfectedHumanEntity.isInfected(x) && x.getBoundingBox().inflate(0.8).contains(p))) {
            if (e.hurt(this.damageSources().mobAttack(this), (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE)))
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
        }
        sl.sendParticles(new DustParticleOptions(new Vector3f(0.8F, 0.1F, 0.2F), 1.2F), p.x, p.y, p.z, 10, 0.4, 0.2, 0.4, 0);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel sl)) return;
        if (tongueCd > 0) tongueCd--;
        if (deadCd > 0) deadCd--;
        LivingEntity t = this.getTarget();
        // ---- 3) 죽은 척
        if (deadT > 0) {
            this.getNavigation().stop();
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.2, 1.0, 0.2));
            if (deadT % 10 == 0) this.heal(1.0F);
            if (t != null && this.distanceTo(t) < 2.5 && deadT < 70) {                // 덮침
                endDead();
                Vec3 d = t.position().subtract(this.position()).normalize();
                this.setDeltaMovement(d.x * 0.6, 0.35, d.z * 0.6);
                startBite();
                return;
            }
            if (--deadT == 0) endDead();
            return;
        }
        // ---- 물어뜯기 (3틱째)
        if (biteT >= 0) {
            if (t != null) this.getLookControl().setLookAt(t, 90, 90);
            if (++biteT == 3 && t != null && t.getBoundingBox().inflate(0.6).contains(local(0.45, 0.2, 0))) {
                if (this.doHurtTarget(t) && this.random.nextFloat() < 0.3F) MyceliumEffect.stack(t);
            }
            if (biteT > 6) biteT = -1;
            return;
        }
        // ---- 2) 혀 낚아채기 (6틱째 혀 끝까지)
        if (tongueT >= 0) {
            tongueT++;
            if (t != null) this.getLookControl().setLookAt(t, 90, 90);
            if (tongueT == 6 && t != null && t.isAlive()) {
                Vec3 eye = local(0.3, 0.3, 0);
                Vec3 to = t.position().add(0, t.getBbHeight() * 0.5, 0).subtract(eye);
                Vec3 fwd = local(1, 0.3, 0).subtract(eye).normalize();
                if (to.length() < 4.4 && to.normalize().dot(fwd) > Math.cos(Math.toRadians(30))) {
                    pulled = t;
                    Vec3 pull = eye.add(fwd.scale(0.9)).subtract(t.position()).scale(0.32);
                    t.setDeltaMovement(pull.x, Math.max(0.15, pull.y), pull.z);
                    t.hurtMarked = true;
                    this.playSound(SoundEvents.FISHING_BOBBER_RETRIEVE, 1.2F, 0.5F);
                }
            }
            if (tongueT >= 12) {
                tongueT = -1;
                if (pulled != null) { pulled = null; startBite(); }
            }
            return;
        }
        if (t != null && tongueCd <= 0 && strikeT < 0) {
            double d = this.distanceTo(t);
            if (d > 2.5 && d < 4.2 && this.hasLineOfSight(t)) {
                tongueT = 0; tongueCd = 120;
                pulse(FX_TONGUE);
                this.getNavigation().stop();
                this.playSound(SoundEvents.AXOLOTL_SPLASH, 1.0F, 0.5F);
            }
        }
    }

    private void startBite() { biteT = 0; pulse(FX_BITE); this.playSound(SoundEvents.AXOLOTL_ATTACK, 1.2F, 0.4F); }
    private void endDead() { deadT = 0; this.entityData.set(DEAD, false); }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean ok = super.hurt(src, amount);
        if (ok && !this.level().isClientSide && this.isAlive() && deadT <= 0 && deadCd <= 0 && this.getHealth() < this.getMaxHealth() * 0.5F) {
            deadT = 80; deadCd = 400; strikeT = -1; tongueT = -1; biteT = -1;
            this.entityData.set(DEAD, true);
            this.playSound(SoundEvents.AXOLOTL_DEATH, 1.0F, 0.8F);                      // 죽는 소리까지 흉내냄
        }
        return ok;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            deadAO = deadA;
            deadA += ((this.entityData.get(DEAD) ? 1.0F : 0.0F) - deadA) * 0.3F;
        }
    }

    public float getDeadAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0.0F, 1.0F), deadAO, deadA); }

    @Override protected SoundEvent getAmbientSound() { return this.getTarget() == null ? SoundEvents.AXOLOTL_IDLE_WATER : SoundEvents.AXOLOTL_HURT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.AXOLOTL_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.AXOLOTL_DEATH; }
    @Override public float getVoicePitch() { return super.getVoicePitch() * (this.getTarget() == null ? 1.0F : 0.6F); }
}
