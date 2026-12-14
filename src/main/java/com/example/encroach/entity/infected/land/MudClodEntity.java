package com.example.encroach.entity.infected.land;

import com.example.encroach.PigConfig;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.entity.infected.InfectedHumanEntity;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** 토르크 트리아스 ⑤ 흙 뿌리기: 뒷발로 찬 젖은 흙덩이 — 맞으면 피해 + 잠깐 실명 */
public class MudClodEntity extends ThrowableItemProjectile {
    public MudClodEntity(EntityType<? extends MudClodEntity> type, Level level) { super(type, level); }
    public MudClodEntity(Level level, LivingEntity owner) { super(ModEntities.MUD_CLOD.get(), owner, level); }

    @Override protected Item getDefaultItem() { return Items.MUD; }
    @Override protected double getDefaultGravity() { return 0.05; }
    @Override protected boolean canHitEntity(Entity e) { return super.canHitEntity(e) && !InfectedHumanEntity.isInfected(e); }
    @Override public void tick() { super.tick(); if (!this.level().isClientSide && this.tickCount > 60) this.discard(); }

    @Override
    protected void onHitEntity(EntityHitResult r) {
        super.onHitEntity(r);
        if (r.getEntity() instanceof LivingEntity e && this.level() instanceof ServerLevel) {
            e.hurt(this.damageSources().mobProjectile(this, this.getOwner() instanceof LivingEntity o ? o : null), (float) (double) PigConfig.DIRT_DMG.get());
            if (PigConfig.DIRT_BLIND.get() > 0) e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, PigConfig.DIRT_BLIND.get(), 0));
        }
    }
    @Override
    protected void onHit(HitResult r) {
        super.onHit(r);
        if (!(this.level() instanceof ServerLevel sl) || this.isRemoved()) return;
        sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MUD.defaultBlockState()), this.getX(), this.getY(), this.getZ(), 10, 0.15, 0.15, 0.15, 0.05);
        sl.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.MUD_HIT, SoundSource.HOSTILE, 0.9F, 0.8F);
        this.discard();
    }
}
