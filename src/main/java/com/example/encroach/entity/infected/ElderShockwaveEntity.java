package com.example.encroach.entity.infected;

import com.example.encroach.effect.MyceliumEffect;
import com.example.encroach.entity.ModEntities;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.Set;

/**
 * 심연의 장로의 파동 공격 (한 클래스, 종류 4가지). 한 대상은 한 파동에 한 번만 맞음. 감염체·주인은 맞지 않음.
 *  SONIC  음파: 입에서 앞으로 퍼져 나가는 고리. 틱당 0.9칸, 반지름 1 → 5칸, 34틱(약 30칸).
 *         고리 두께 안에 든 적: 피해 10 + 진행 방향으로 크게 밀림 + 메스꺼움 4초 + 구속 2초
 *  SPARK  스파크 충격파: 조준(warm) 동안 대상을 추적, 고정 후 틱당 2.6칸으로 일직선 비행(18틱, 약 47칸). 폭 0.9.
 *         피해 22 + 나약함 5초 + 구속 3초 + 50% 균사 침투. 블록에 닿으면 터짐
 *  RED    붉은 파동(2페이즈 돌입): 제자리에서 수평으로 퍼지는 붉은 고리, 20틱 동안 반지름 0 → 18칸.
 *         고리가 지나가는 적: 피해 8 + 바깥으로 밀쳐냄 + 어둠 3초
 *  TIDE   해일(고래 도약 착수): 수평으로 퍼지는 거대한 물결, 16틱 동안 반지름 0 → 16칸.
 *         피해 14 + 크게 밀쳐 띄움 + 바닐라 디버프 8종(구속·채굴 피로·나약함·메스꺼움·실명·어둠·허기·독) + 균사 침투
 */
public class ElderShockwaveEntity extends Projectile {
    public static final int SONIC = 0, SPARK = 1, RED = 2, TIDE = 3;
    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(ElderShockwaveEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3f> DIR = SynchedEntityData.defineId(ElderShockwaveEntity.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Integer> WARM = SynchedEntityData.defineId(ElderShockwaveEntity.class, EntityDataSerializers.INT);
    private LivingEntity target;
    private int flown;
    private final Set<Integer> hit = new HashSet<>();

    public ElderShockwaveEntity(EntityType<? extends ElderShockwaveEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public static ElderShockwaveEntity create(ServerLevel level, LivingEntity owner, int kind, Vec3 pos, Vec3 dir, LivingEntity target, int warm) {
        ElderShockwaveEntity w = new ElderShockwaveEntity(ModEntities.ELDER_SHOCKWAVE.get(), level);
        w.setOwner(owner);
        w.target = target;
        w.setPos(pos.x, pos.y, pos.z);
        w.entityData.set(KIND, kind);
        w.setDir(dir);
        w.entityData.set(WARM, warm);
        return w;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(KIND, SONIC);
        b.define(DIR, new Vector3f(0, 0, 1));
        b.define(WARM, 0);
    }

    public int kind() { return this.entityData.get(KIND); }
    public Vec3 dir() { Vector3f d = this.entityData.get(DIR); return new Vec3(d.x(), d.y(), d.z()); }
    public boolean firing() { return this.entityData.get(WARM) <= 0; }
    private void setDir(Vec3 d) { d = d.normalize(); this.entityData.set(DIR, new Vector3f((float) d.x, (float) d.y, (float) d.z)); }

    /** 지금 고리 반지름 (렌더러도 같은 식) */
    public float radius(float pt) {
        float t = this.tickCount + pt;
        return switch (kind()) {
            case SONIC -> Math.min(5.0F, 1.0F + t * 0.12F);
            case RED -> Math.min(18.0F, t * 0.9F);
            case TIDE -> Math.min(16.0F, t * 1.0F);
            default -> 0.45F;
        };
    }

    private int life() { return switch (kind()) { case SONIC -> 34; case SPARK -> 18; case RED -> 22; default -> 18; }; }

    @Override
    public void tick() {
        super.tick();
        int k = kind();
        if (k == SPARK && !firing()) {                                                  // 조준: 대상 추적, 고정 6틱 전부터는 방향 고정
            if (!this.level().isClientSide) {
                int w = this.entityData.get(WARM) - 1;
                if (w > 6 && target != null && target.isAlive()) setDir(target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(this.position()));
                this.entityData.set(WARM, w);
            }
            return;
        }
        if (k == SONIC || k == SPARK) {
            double sp = k == SONIC ? 0.9 : 2.6;
            Vec3 start = this.position(), end = start.add(dir().scale(sp));
            if (!this.level().isClientSide && k == SPARK) {
                HitResult bh = this.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
                if (bh.getType() == HitResult.Type.BLOCK) {
                    Vec3 p = bh.getLocation();
                    ((ServerLevel) this.level()).sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 30, 0.6, 0.6, 0.6, 0.3);
                    ((ServerLevel) this.level()).sendParticles(ParticleTypes.EXPLOSION, p.x, p.y, p.z, 1, 0, 0, 0, 0);
                    hitAround(start, end);
                    this.discard();
                    return;
                }
            }
            if (!this.level().isClientSide) hitAround(start, end);
            this.setPos(end.x, end.y, end.z);
        } else if (!this.level().isClientSide) hitRing();
        if (!this.level().isClientSide && ++flown > life()) this.discard();
    }

    private boolean valid(Entity e) {
        return e instanceof LivingEntity && e.isAlive() && e != this.getOwner() && !InfectedHumanEntity.isInfected(e) && !e.isSpectator() && !hit.contains(e.getId());
    }

    /** 음파(고리 원통) · 스파크(가는 원통) 판정 */
    private void hitAround(Vec3 start, Vec3 end) {
        double r = kind() == SONIC ? radius(0) : 0.9;
        Vec3 d = dir();
        for (Entity e : this.level().getEntities(this, new AABB(start, end).inflate(r + 1.0), this::valid)) {
            Vec3 c = e.position().add(0, e.getBbHeight() * 0.5, 0);
            Vec3 rel = c.subtract(start);
            double along = rel.dot(d), seg = end.subtract(start).length();
            if (along < -1.0 || along > seg + 1.0) continue;
            double perp = rel.subtract(d.scale(along)).length();
            if (perp > r + e.getBbWidth() * 0.5) continue;
            hit.add(e.getId());
            apply((LivingEntity) e, d);
        }
    }

    /** 붉은 파동 · 해일: 수평으로 퍼지는 고리가 지나가는 적 */
    private void hitRing() {
        double r = radius(0);
        for (Entity e : this.level().getEntities(this, this.getBoundingBox().inflate(r + 2.0, 5.0, r + 2.0), this::valid)) {
            double dx = e.getX() - this.getX(), dz = e.getZ() - this.getZ();
            double hd = Math.sqrt(dx * dx + dz * dz);
            if (Math.abs(hd - r) > 1.6 + e.getBbWidth() * 0.5 || Math.abs(e.getY() - this.getY()) > 5.0) continue;
            hit.add(e.getId());
            apply((LivingEntity) e, hd < 1.0E-3 ? new Vec3(1, 0, 0) : new Vec3(dx / hd, 0, dz / hd));
        }
    }

    private void apply(LivingEntity e, Vec3 push) {
        Entity owner = this.getOwner();
        var src = this.damageSources().mobProjectile(this, owner instanceof LivingEntity le ? le : null);
        ServerLevel sl = (ServerLevel) this.level();
        switch (kind()) {
            case SONIC -> {
                e.hurt(src, 10.0F);
                e.push(push.x * 1.5, push.y * 1.5 + 0.3, push.z * 1.5);
                e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80, 0));
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
                sl.sendParticles(ParticleTypes.SONIC_BOOM, e.getX(), e.getY() + e.getBbHeight() * 0.5, e.getZ(), 1, 0, 0, 0, 0);
            }
            case SPARK -> {
                e.hurt(src, 22.0F);
                e.push(push.x * 0.8, 0.2, push.z * 0.8);
                e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0));
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                if (this.random.nextFloat() < 0.5F) MyceliumEffect.stack(e);
                sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, e.getX(), e.getY() + e.getBbHeight() * 0.5, e.getZ(), 25, 0.4, 0.6, 0.4, 0.2);
            }
            case RED -> {
                e.hurt(src, 8.0F);
                e.push(push.x * 2.0, 0.5, push.z * 2.0);
                e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0));
                sl.sendParticles(new DustParticleOptions(new Vector3f(0.9F, 0.05F, 0.05F), 2.0F), e.getX(), e.getY() + 1, e.getZ(), 15, 0.4, 0.6, 0.4, 0);
            }
            default -> {                                                                // TIDE
                e.hurt(src, 14.0F);
                e.push(push.x * 2.6, 0.9, push.z * 2.6);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 1));
                e.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 300, 1));
                e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 0));
                e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160, 0));
                e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
                e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 160, 0));
                e.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 1));
                e.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
                MyceliumEffect.stack(e);
            }
        }
        e.hurtMarked = true;
    }

    @Override protected void onHit(HitResult r) {}
    @Override public boolean isPickable() { return false; }
    @Override public boolean isNoGravity() { return true; }
    @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 160 * 160; }
    @Override protected void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); }
    @Override protected void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag); this.discard(); }
}
