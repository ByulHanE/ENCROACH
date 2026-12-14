package com.example.encroach.entity.infected;

import com.example.encroach.effect.MyceliumEffect;
import com.example.encroach.entity.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** 포자 복어의 뼈 가시: 초속 20칸(틱당 1.0)으로 날아가며 물속에선 조금씩 느려짐. 피해 3 + 독 2초 + 15% 균사 침투. 2초 뒤 사라짐 */
public class SpineDartEntity extends Projectile {
    public static final float DAMAGE = 3.0F;
    private int life;
    /** 쏜 쪽이 바꿀 수 있는 값 (군체의 어머니 뼈 바늘: 피해 5 · 독 2초) */
    public float damage = DAMAGE, infectChance = 0.15F;
    public int poison = 40;

    public SpineDartEntity(EntityType<? extends SpineDartEntity> type, Level level) { super(type, level); }

    public static SpineDartEntity shoot(ServerLevel level, LivingEntity owner, Vec3 pos, Vec3 dir) {
        SpineDartEntity d = new SpineDartEntity(ModEntities.SPINE_DART.get(), level);
        d.setOwner(owner);
        d.setPos(pos.x, pos.y, pos.z);
        d.setDeltaMovement(dir.normalize().scale(1.0));
        d.updateRotation();
        return d;
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {}

    @Override
    public void tick() {
        super.tick();
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hit.getType() != HitResult.Type.MISS) this.hitTargetOrDeflectSelf(hit);
        if (this.isRemoved()) return;
        Vec3 v = this.getDeltaMovement();
        this.setPos(this.getX() + v.x, this.getY() + v.y, this.getZ() + v.z);
        this.setDeltaMovement(v.scale(this.isInWater() ? 0.93 : 0.99).add(0, -0.01, 0));
        this.updateRotation();
        if (this.level().isClientSide && this.tickCount % 2 == 0) this.level().addParticle(this.isInWater() ? ParticleTypes.BUBBLE : ParticleTypes.CRIMSON_SPORE, this.getX(), this.getY(), this.getZ(), 0, 0, 0);
        if (!this.level().isClientSide && ++life > 40) this.discard();
    }

    @Override
    protected boolean canHitEntity(Entity e) {
        return super.canHitEntity(e) && e instanceof LivingEntity && !InfectedHumanEntity.isInfected(e);
    }

    @Override
    protected void onHitEntity(EntityHitResult r) {
        Entity e = r.getEntity();
        Entity owner = this.getOwner();
        if (e.hurt(this.damageSources().thrown(this, owner != null ? owner : this), damage) && e instanceof LivingEntity le) {
            if (poison > 0) le.addEffect(new MobEffectInstance(MobEffects.POISON, poison, 0));
            if (this.random.nextFloat() < infectChance) MyceliumEffect.stack(le);
        }
        if (!this.level().isClientSide) this.discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult r) {
        super.onHitBlock(r);
        if (!this.level().isClientSide) this.discard();
    }

    @Override protected void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); }
    @Override protected void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag); }
}
