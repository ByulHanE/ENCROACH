package com.example.encroach.entity.infected;

import com.example.encroach.RopenConfig;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.item.ModItems;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** 로펜의 포자 덩어리: 등 주머니에서 떨어져 땅에 닿으면 터짐 → 직격 피해 + 포자 구름 (RopenClouds) */
public class RopenSporeProjectile extends ThrowableItemProjectile {
    private static final DustParticleOptions TRAIL = new DustParticleOptions(new Vector3f(0.75F, 0.12F, 0.22F), 1.3F);

    public RopenSporeProjectile(EntityType<? extends RopenSporeProjectile> type, Level level) { super(type, level); }
    public RopenSporeProjectile(Level level, LivingEntity owner) { super(ModEntities.ROPEN_SPORE.get(), owner, level); }

    @Override protected Item getDefaultItem() { return ModItems.ROPEN_SPORE_SAC.get(); }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) this.level().addParticle(TRAIL, this.getX(), this.getY() + 0.2, this.getZ(), 0, 0.02, 0);
        else if (this.tickCount > 240) this.discard();
    }

    @Override protected boolean canHitEntity(Entity e) { return super.canHitEntity(e) && !InfectedHumanEntity.isInfected(e); }

    @Override
    protected void onHit(HitResult r) {
        super.onHit(r);
        if (!(this.level() instanceof ServerLevel sl) || this.isRemoved()) return;
        Vec3 c = r.getLocation();
        sl.playSound(null, c.x, c.y, c.z, SoundEvents.SLIME_DEATH, SoundSource.HOSTILE, 1.6F, 0.5F);
        sl.sendParticles(ParticleTypes.CRIMSON_SPORE, c.x, c.y + 0.4, c.z, 60, 1.0, 0.4, 1.0, 0.04);
        sl.sendParticles(TRAIL, c.x, c.y + 0.4, c.z, 30, 0.8, 0.3, 0.8, 0);
        Entity own = this.getOwner();
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(1.2, 1.5, 1.2),
                x -> x.isAlive() && InfectedHumanEntity.isPrey(x))) {
            var src = own instanceof LivingEntity le ? this.damageSources().mobProjectile(this, le) : this.damageSources().thrown(this, null);
            e.hurt(src, RopenConfig.BOMB_DAMAGE.get().floatValue());
        }
        RopenClouds.add(sl, c, RopenConfig.CLOUD_RADIUS.get(), RopenConfig.CLOUD_TICKS.get());
        this.discard();
    }
}
