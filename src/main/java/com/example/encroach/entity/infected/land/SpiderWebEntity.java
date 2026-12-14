package com.example.encroach.entity.infected.land;

import com.example.encroach.SpiderConfig;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.entity.infected.InfectedHumanEntity;
import net.minecraft.core.BlockPos;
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

/** 조로구모가 배 끝에서 쏜 거미줄 덩어리: 맞은 생물을 묶음(이동 거의 0), 땅에 맞으면 잠깐 거미줄 블록 (20초 뒤 사라짐은 바닐라 처리 없음 → 직접 지움) */
public class SpiderWebEntity extends ThrowableItemProjectile {
    public SpiderWebEntity(EntityType<? extends SpiderWebEntity> type, Level level) { super(type, level); }
    public SpiderWebEntity(Level level, LivingEntity owner) { super(ModEntities.SPIDER_WEB.get(), owner, level); }

    @Override protected Item getDefaultItem() { return Items.COBWEB; }
    @Override protected double getDefaultGravity() { return 0.02; }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide && this.tickCount % 2 == 0) this.level().addParticle(ParticleTypes.WHITE_ASH, this.getX(), this.getY(), this.getZ(), 0, 0, 0);
        if (!this.level().isClientSide && this.tickCount > 100) this.discard();
    }

    @Override protected boolean canHitEntity(Entity e) { return super.canHitEntity(e) && !InfectedHumanEntity.isInfected(e); }

    @Override
    protected void onHitEntity(EntityHitResult r) {
        super.onHitEntity(r);
        if (r.getEntity() instanceof LivingEntity e && this.level() instanceof ServerLevel sl) {
            int t = SpiderConfig.WEB_ROOT.get();
            if (t > 0) {
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, t, 6));      // 묶임: 물기 피해 ×1.5
            }
            e.hurt(this.damageSources().mobProjectile(this, this.getOwner() instanceof LivingEntity o ? o : null), 0.5F);
            sl.sendParticles(ParticleTypes.WHITE_ASH, e.getX(), e.getY() + e.getBbHeight() * 0.5, e.getZ(), 24, 0.3, 0.4, 0.3, 0);
        }
    }

    @Override
    protected void onHit(HitResult r) {
        super.onHit(r);
        if (!(this.level() instanceof ServerLevel sl) || this.isRemoved()) return;
        if (r.getType() == HitResult.Type.BLOCK) {
            BlockPos p = BlockPos.containing(r.getLocation().subtract(this.getDeltaMovement().normalize().scale(0.3)));
            if (sl.isEmptyBlock(p) && sl.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(p)).isEmpty()) {
                sl.setBlockAndUpdate(p, Blocks.COBWEB.defaultBlockState());
                WebDecay.add(sl, p, 400);
            }
        }
        sl.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SLIME_SQUISH_SMALL, SoundSource.HOSTILE, 0.8F, 0.6F);
        this.discard();
    }

    /** 땅에 붙은 거미줄은 20초 뒤 걷힘 */
    public static final class WebDecay {
        private static final java.util.Map<ServerLevel, java.util.Map<BlockPos, Long>> AT = new java.util.WeakHashMap<>();
        static void add(ServerLevel sl, BlockPos p, int ticks) { AT.computeIfAbsent(sl, k -> new java.util.HashMap<>()).put(p.immutable(), sl.getGameTime() + ticks); }
        public static void onServerTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post e) {
            if (AT.isEmpty()) return;
            for (var lv : AT.entrySet()) {
                ServerLevel sl = lv.getKey();
                if (sl.getGameTime() % 20 != 0) continue;
                long now = sl.getGameTime();
                lv.getValue().entrySet().removeIf(en -> {
                    if (en.getValue() > now) return false;
                    if (sl.isLoaded(en.getKey()) && sl.getBlockState(en.getKey()).is(Blocks.COBWEB)) sl.removeBlock(en.getKey(), false);
                    return true;
                });
            }
        }
    }
}
