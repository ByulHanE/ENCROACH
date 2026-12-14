package com.example.encroach.entity.infected;

import com.example.encroach.entity.ModEntities;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** 감염된 철골렘이 땅에서 뜯어 던지는 바위. 맞으면 큰 피해와 함께 튕겨 나가고, 떨어진 자리 주변도 조금 다침. 블록은 부수지 않음. */
public class GolemRockEntity extends ThrowableProjectile {
    public GolemRockEntity(EntityType<? extends GolemRockEntity> type, Level level) {
        super(type, level);
    }

    public GolemRockEntity(Level level, LivingEntity owner) {
        super(ModEntities.GOLEM_ROCK.get(), owner, level);
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
    }

    @Override
    protected double getDefaultGravity() {
        return 0.05;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide && this.tickCount % 2 == 0) {
            this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COBBLESTONE.defaultBlockState()),
                    this.getX(), this.getY(), this.getZ(), 0, 0, 0);
        }
    }

    /** 바위가 실제로 몸에 닿았을 때만 맞음 (충돌 판정 = 보이는 바위 크기). 맞으면 크게 튕겨 나가고 잠시 휘청거림 */
    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (hit.getEntity() instanceof LivingEntity e && !InfectedHumanEntity.isInfected(e)) {
            e.hurt(this.damageSources().thrown(this, this.getOwner()), 11.0F);
            Vec3 v = this.getDeltaMovement().multiply(1, 0, 1).normalize();
            e.setDeltaMovement(e.getDeltaMovement().add(v.x * 1.5, 0.55, v.z * 1.5));
            e.hurtMarked = true;
            e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 50, 2));   // 휘청
            e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.CONFUSION, 80, 0));           // 머리가 핑 돎
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.DAMAGE_INDICATOR, e.getX(), e.getY(0.6), e.getZ(), 12, 0.4, 0.4, 0.4, 0.2);
                sl.sendParticles(ParticleTypes.CRIT, e.getX(), e.getY(0.6), e.getZ(), 20, 0.5, 0.5, 0.5, 0.5);
                sl.playSound(null, e.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, this.getSoundSource(), 1.5F, 0.5F);
                sl.playSound(null, e.blockPosition(), SoundEvents.ANVIL_LAND, this.getSoundSource(), 0.8F, 0.6F);
            }
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COBBLESTONE.defaultBlockState()),
                    this.getX(), this.getY(), this.getZ(), 60, 0.6, 0.4, 0.6, 0.2);
            sl.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY(), this.getZ(), 1, 0, 0, 0, 0);
            this.playSound(SoundEvents.STONE_BREAK, 2.0F, 0.6F);
            this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.6F, 1.2F);
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(2.5),
                    e -> InfectedHumanEntity.isPrey(e) && e != this.getOwner())) {
                e.hurt(this.damageSources().thrown(this, this.getOwner()), 4.0F);       // 파편
            }
            this.discard();
        }
    }
}
