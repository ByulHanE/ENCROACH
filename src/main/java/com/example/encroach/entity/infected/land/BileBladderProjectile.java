package com.example.encroach.entity.infected.land;

import com.example.encroach.ContaminationConfig;
import com.example.encroach.core.Contamination;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.entity.infected.InfectedHumanEntity;
import com.example.encroach.item.ModItems;
import com.example.encroach.sound.ModSounds;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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

/** 담즙 짐꾼이 뜯어 던진 작은 방광: 포물선으로 날아가 떨어진 자리에서 터짐 (반지름 2.5 피해 · 메스꺼움 · 음식 오염 확률 · 담즙 웅덩이) */
public class BileBladderProjectile extends ThrowableItemProjectile {
    private static final DustParticleOptions TRAIL = new DustParticleOptions(new Vector3f(0.498F, 0.561F, 0.180F), 1.2F);

    public BileBladderProjectile(EntityType<? extends BileBladderProjectile> type, Level level) { super(type, level); }
    public BileBladderProjectile(Level level, LivingEntity owner) { super(ModEntities.BILE_BLADDER.get(), owner, level); }

    @Override protected Item getDefaultItem() { return ModItems.BILE_BLADDER.get(); }

    /** 대상 지점에 떨어지도록 발사 속도 계산 (중력 0.03, 공기 저항 0.99 를 대략 보정) */
    public void lobAt(Vec3 target) {
        Vec3 d = target.subtract(this.position());
        double h = Math.sqrt(d.x * d.x + d.z * d.z);
        double T = Math.max(10, 12 + h * 1.1);
        double drag = (1 - Math.pow(0.99, T)) / (0.01 * T);
        double g = this.getDefaultGravity();
        this.setDeltaMovement(d.x / T / drag, (d.y + 0.5 * g * T * T) / T / drag, d.z / T / drag);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide && this.tickCount % 2 == 0)
            this.level().addParticle(TRAIL, this.getX(), this.getY(), this.getZ(), 0, -0.02, 0);
        if (!this.level().isClientSide && this.tickCount > 200) this.discard();
    }

    @Override protected boolean canHitEntity(Entity e) { return super.canHitEntity(e) && !InfectedHumanEntity.isInfected(e); }

    @Override
    protected void onHit(HitResult r) {
        super.onHit(r);
        if (!(this.level() instanceof ServerLevel sl) || this.isRemoved()) return;
        Vec3 c = r.getLocation();
        double R = ContaminationConfig.THROW_RADIUS.get();
        sl.playSound(null, c.x, c.y, c.z, ModSounds.BILE_SPLAT.get(), SoundSource.HOSTILE, 1.4F, 0.9F + this.random.nextFloat() * 0.2F);
        sl.sendParticles(ParticleTypes.ITEM_SLIME, c.x, c.y + 0.3, c.z, 30, R * 0.35, 0.2, R * 0.35, 0.2);
        sl.sendParticles(TRAIL, c.x, c.y + 0.4, c.z, 50, R * 0.4, 0.3, R * 0.4, 0);
        Entity own = this.getOwner();
        BilePorterEntity porter = own instanceof BilePorterEntity bp ? bp : null;
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(R, 2.0, R),
                x -> x.isAlive() && InfectedHumanEntity.isPrey(x) && x.position().distanceTo(c) <= R + x.getBbWidth() * 0.5)) {
            var src = own instanceof LivingEntity le ? this.damageSources().mobProjectile(this, le) : this.damageSources().thrown(this, null);
            if (!e.hurt(src, ContaminationConfig.THROW_DAMAGE.get().floatValue())) continue;
            int n = ContaminationConfig.THROW_NAUSEA.get();
            if (n > 0) e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, n, 0));
            int k = Contamination.onContaminatingHit(e, this.random);
            if (k > 0 && porter != null && porter.isAlive()) porter.feedFromFood(k);
        }
        BilePuddles.add(sl, c, ContaminationConfig.PUDDLE_THROW_R.get(), ContaminationConfig.PUDDLE_THROW_T.get());
        this.discard();
    }
}
