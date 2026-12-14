package com.example.encroach.entity.infected.sea;

import com.example.encroach.SeaConfig;
import com.example.encroach.core.RedMoon;
import com.example.encroach.entity.infected.InfectedHumanEntity;
import com.example.encroach.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

/**
 * 조수 아가리 (문어·연어 합체) — 체력 80 / 공격력 10 / 상급.
 *  생성: 촉수 포박충 곁에 찢긴 연어 무리가 오래 붙어 있으면 합체. 레드 문 때는 자연 스폰도 됨.
 *  관절: 문어 몸통 + 박힌 연어 몸통 3 + 촉수 8개 × 6마디 + 세로로 갈라지는 턱 2개. 합체 몹이라 물 밖까지도 쫓아옴(도약)
 *  패턴 (판정 위치는 모델에서 잰 값):
 *  1) 매복 물기: 수면 아래에서 촉수만 내민 채 숨어 있다가, 물가 6칸 안의 플레이어를 앞 촉수 둘로 잡아(예비 0.5초, 13틱째)
 *     물속으로 끌어들임. 가까워지면 세로 턱을 좌우로 쩍 벌렸다가(0.4초) 10틱째 콱 묾 — 물리면 2초 기절
 *  2) 수면 도약: 물 밖으로 뛰어올라 물가의 상대를 덮친 뒤 물로 돌아감 (8초 대기)
 *  대응: 촉수마다 체력이 따로 있어 끊을 수 있음. 맞은 방향의 촉수가 피해를 받고(몸통은 절반), 앞 촉수 둘이 다 끊기면 잡지 못함
 */
public class TidemawEntity extends SeaInfected {
    private static final EntityDataAccessor<Integer> SEVERED = SynchedEntityData.defineId(TidemawEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GRAB = SynchedEntityData.defineId(TidemawEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> LURK = SynchedEntityData.defineId(TidemawEntity.class, EntityDataSerializers.BOOLEAN);
    public static final int FX_GRAB = 0, FX_BITE = 1, FX_LEAP = 2;
    private final float[] tentHp = new float[8];
    private int grabWind = -1, pullT, leapCd = 100, leapT = -1, mode;     // mode: 0 물기, 1 물가 잡기
    private LivingEntity pulled;
    private float grabA, grabAO, lurkA, lurkAO;

    public TidemawEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 30;
        stats(SeaConfig.TM_HEALTH.get(), SeaConfig.TM_DAMAGE.get());
        java.util.Arrays.fill(tentHp, SeaConfig.TM_TENTACLE_HEALTH.get().floatValue());
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 80.0).add(Attributes.MOVEMENT_SPEED, 1.0)
                .add(Attributes.ATTACK_DAMAGE, 10.0).add(Attributes.FOLLOW_RANGE, 28.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.7)
                .add(Attributes.ARMOR, 4.0);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(SEVERED, 0); b.define(GRAB, -1); b.define(LURK, true); }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new ReturnToWaterGoal(this, 1.3));
        this.goalSelector.addGoal(2, new StrikeGoal(this, 1.1));
        this.goalSelector.addGoal(6, new RandomSwimmingGoal(this, 0.6, 60));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, false, false, InfectedHumanEntity::isPrey));
    }

    // ---- 물기 (모델: bt 0~8 턱 벌림, 10틱째 판정 — 턱 끝 = 앞 0.75, 위 2.0)
    @Override protected double strikeStart() { return 2.6; }
    @Override protected int strikeWindup() { return 10; }
    @Override protected Vec3 strikePoint() { return local(1.1, 1.6, 0); }
    @Override protected double strikeReach() { return 1.1; }
    @Override protected int strikeCooldown() { return 36; }
    @Override protected boolean busy() { return grabWind >= 0 || pullT > 0 || leapT >= 0; }
    @Override protected boolean canStrike(LivingEntity t) { return !busy(); }

    @Override
    protected void beginStrike(LivingEntity t) {
        pulse(FX_BITE);
        this.playSound(ModSounds.SEA_ROAR.get(), 1.6F, 0.8F + this.random.nextFloat() * 0.15F);
    }

    @Override
    protected void strikeHit(LivingEntity t) {
        if (!this.doHurtTarget(t)) return;
        this.playSound(ModSounds.SEA_BITE.get(), 1.5F, 0.6F);
        blood(t.position().add(0, t.getBbHeight() * 0.5, 0), 20, 0.4);
        int stun = SeaConfig.TM_STUN.get();                                                 // 2초 기절
        t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, stun, 9, false, false, true));
        t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, stun, 4, false, false, true));
        t.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, stun, 4, false, false, true));
        t.addEffect(new MobEffectInstance(MobEffects.CONFUSION, stun + 20, 0, false, false, false));
    }

    /** 합체 몹: 물 밖 상대도 노림 (물가 잡기·도약용) */
    @Override public boolean mayEngage(LivingEntity t) { return !returning() && (this.isInWaterOrBubble() ? t.isInWaterOrBubble() || t.getVehicle() instanceof Boat || this.distanceTo(t) < strikeStart() + 0.5 : true); }
    @Override protected double surfaceGap() { return this.entityData.get(LURK) ? 1.2 : 2.0; }

    private boolean canGrab() { int s = this.entityData.get(SEVERED); return (s & (1 << 3)) == 0 || (s & (1 << 4)) == 0; }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel sl) || !this.isAlive()) return;
        if (leapCd > 0) leapCd--;
        LivingEntity t = this.getTarget();
        this.entityData.set(LURK, t == null && this.isInWater());
        // ---- 수면 도약 중
        if (leapT >= 0) {
            leapT++;
            if (t != null && leapT > 4 && this.getBoundingBox().inflate(0.5).intersects(t.getBoundingBox())) {
                this.doHurtTarget(t); t.knockback(1.2, this.getX() - t.getX(), this.getZ() - t.getZ());
                leapT = -1; return;
            }
            if (leapT > 30 || (leapT > 6 && this.isInWater())) leapT = -1;
            return;
        }
        // ---- 물가 잡기: 예비 → 13틱째 판정 → 끌어들임
        if (grabWind >= 0) {
            grabWind++;
            if (t != null) this.getLookControl().setLookAt(t, 60, 60);
            if (grabWind == 13) {
                if (t != null && t.isAlive() && this.distanceTo(t) < SeaConfig.TM_SHORE_RANGE.get() + 1.5 && this.hasLineOfSight(t) && canGrab()) {
                    pulled = t; pullT = 40; this.entityData.set(GRAB, t.getId());
                    if (t.getVehicle() != null) t.stopRiding();
                    this.playSound(ModSounds.SEA_GRAB.get(), 1.4F, 0.7F);
                }
            }
            if (grabWind > 22) grabWind = -1;
            return;
        }
        if (pullT > 0) {
            LivingEntity g = pulled;
            if (g == null || !g.isAlive() || g.distanceTo(this) > SeaConfig.TM_SHORE_RANGE.get() + 4) { endPull(); return; }
            Vec3 want = local(1.6, 1.0, 0);
            Vec3 d = want.subtract(g.position());
            g.setDeltaMovement(d.normalize().scale(Math.min(0.55, d.length() * 0.25)).add(0, 0.05, 0));
            g.hurtMarked = true;
            if (this.distanceTo(g) < 2.4 || --pullT <= 0) {                               // 끌려오면 바로 물기
                endPull();
                if (strikeT < 0) { strikeT = 0; strikeTarget = g; strikeCd = strikeCooldown(); beginStrike(g); }
            }
            return;
        }
        if (t == null || !t.isAlive() || strikeT >= 0) return;
        boolean onShore = !t.isInWaterOrBubble() && !(t.getVehicle() instanceof Boat);
        double dist = this.distanceTo(t);
        // ---- 수면 도약: 물가의 상대에게 뛰어오름
        if (onShore && this.isInWater() && leapCd <= 0 && dist < 9 && waterAbove(this.blockPosition(), 4) <= 2 && this.random.nextInt(20) == 0) {
            leapCd = SeaConfig.TM_LEAP_COOLDOWN.get(); leapT = 0; pulse(FX_LEAP);
            Vec3 d = t.position().subtract(this.position());
            Vec3 h = new Vec3(d.x, 0, d.z).normalize();
            this.setDeltaMovement(h.scale(Math.min(1.1, Math.sqrt(d.x * d.x + d.z * d.z) * 0.16)).add(0, 0.85, 0));
            this.hasImpulse = true;
            this.playSound(ModSounds.SEA_ROAR.get(), 2.0F, 0.7F);
            this.playSound(SoundEvents.GENERIC_SPLASH, 1.5F, 0.7F);
            return;
        }
        // ---- 물가 잡기 시작
        if (onShore && this.isInWater() && dist < SeaConfig.TM_SHORE_RANGE.get() + 1.0 && canGrab() && strikeCd <= 0 && this.hasLineOfSight(t)) {
            grabWind = 0; strikeCd = 80; pulse(FX_GRAB);
            this.playSound(ModSounds.SEA_TENTACLE_LASH.get(), 1.5F, 0.6F);
        }
    }

    private void endPull() { pullT = 0; pulled = null; this.entityData.set(GRAB, -1); }

    // ---------------------------------------------------------------- 촉수 끊기
    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (this.level().isClientSide || !this.isAlive()) return super.hurt(src, amount);
        Vec3 from = src.getSourcePosition();
        int sev = this.entityData.get(SEVERED);
        if (from != null && sev != 0xFF && !src.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            // 맞은 방향 → 그 쪽 촉수 (모델 각도 (i+0.5)×45°, 모델 -z = 앞, +x = 왼쪽)
            float yr = this.yBodyRot * Mth.DEG_TO_RAD;
            Vec3 fwd = new Vec3(-Mth.sin(yr), 0, Mth.cos(yr)), left = new Vec3(Mth.cos(yr), 0, Mth.sin(yr));
            Vec3 d = from.subtract(this.position());
            double a = Math.atan2(d.dot(left), -d.dot(fwd));
            int best = -1; double bd = 1e9;
            for (int i = 0; i < 8; i++) {
                if ((sev & (1 << i)) != 0) continue;
                double ai = (i + 0.5) * Math.PI / 4, dd = Math.abs(Mth.wrapDegrees((float) Math.toDegrees(a - ai)));
                if (dd < bd) { bd = dd; best = i; }
            }
            if (best >= 0 && bd < 70) {
                tentHp[best] -= amount;
                if (tentHp[best] <= 0) sever(best);
                amount *= SeaConfig.TM_BODY_SHARE.get().floatValue();
            }
        }
        boolean ok = super.hurt(src, amount);
        if (ok && grabWind >= 0 && grabWind < 13 && amount >= 4) grabWind = -1;               // 크게 맞으면 잡기 예비가 끊김
        return ok;
    }

    private void sever(int i) {
        this.entityData.set(SEVERED, this.entityData.get(SEVERED) | (1 << i));
        float a = (i + 0.5F) * Mth.PI / 4, yr = this.yBodyRot * Mth.DEG_TO_RAD;
        double lx = Mth.sin(a) * 1.2, lz = -Mth.cos(a) * 1.2;                                  // 모델 → 몸 기준(왼쪽, 앞)
        Vec3 at = this.position().add(lx * Mth.cos(yr) - lz * Mth.sin(yr), 0.4, lx * Mth.sin(yr) + lz * Mth.cos(yr));
        blood(at, 40, 0.4);
        this.playSound(ModSounds.SEA_SEVER.get(), 1.5F, 0.9F);
        if ((this.entityData.get(SEVERED) & 0x18) == 0x18) endPull();
    }

    public float severedAnim(int i) { return (this.entityData.get(SEVERED) & (1 << i)) != 0 ? 1.0F : 0.0F; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Severed", this.entityData.get(SEVERED));
        ListTag l = new ListTag(); for (float f : tentHp) l.add(FloatTag.valueOf(f)); tag.put("TentHp", l);
    }
    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(SEVERED, tag.getInt("Severed"));
        ListTag l = tag.getList("TentHp", 5);
        for (int i = 0; i < Math.min(8, l.size()); i++) tentHp[i] = l.getFloat(i);
    }

    @Override protected int deathTicks() { return 60; }
    @Override protected double deathBuoyancy() { return -0.025; }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            grabAO = grabA; lurkAO = lurkA;
            grabA += ((this.entityData.get(GRAB) >= 0 ? 1.0F : 0.0F) - grabA) * 0.3F;
            lurkA += ((this.entityData.get(LURK) && this.getSwimAnim(1) < 0.4F ? 1.0F : 0.0F) - lurkA) * 0.05F;
        }
    }

    @Override
    protected void onPulse(int i) {
        if (i == FX_LEAP) for (int k = 0; k < 30; k++)
            this.level().addParticle(ParticleTypes.SPLASH, this.getRandomX(1.2), this.getY() + 1.0, this.getRandomZ(1.2), 0, 0.3, 0);
    }

    public float getGrabAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0, 1), grabAO, grabA); }
    public float getLurkAnim(float pt) { return Mth.lerp(Mth.clamp(pt, 0, 1), lurkAO, lurkA); }

    @Override protected SoundEvent getAmbientSound() { return ModSounds.SEA_GURGLE.get(); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return ModSounds.SEA_FLESH_HURT.get(); }
    @Override protected SoundEvent getDeathSound() { return ModSounds.SEA_ROAR.get(); }
    @Override public float getVoicePitch() { return super.getVoicePitch() * 0.55F; }
    @Override protected float getSoundVolume() { return 1.6F; }

    /** 자연 스폰: 레드 문일 때만 */
    public static boolean spawnRule(EntityType<TidemawEntity> t, ServerLevelAccessor l, MobSpawnType r, BlockPos p, RandomSource rnd) {
        return l.getDifficulty() != Difficulty.PEACEFUL && RedMoon.active() && l.getFluidState(p).is(net.minecraft.tags.FluidTags.WATER)
                && l.getFluidState(p.above(2)).is(net.minecraft.tags.FluidTags.WATER);
    }
}
