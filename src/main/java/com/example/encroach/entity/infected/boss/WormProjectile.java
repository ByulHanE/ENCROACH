package com.example.encroach.entity.infected.boss;

import com.example.encroach.BossConfig;
import com.example.encroach.effect.ModEffects;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.entity.infected.InfectedHumanEntity;
import com.example.encroach.entity.infected.land.BristleLarvaEntity;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * 그라프비트니르의 투사체 둘 (BeamRenderer 가 그림).
 *  털 (BRISTLE): 가늘고 빠른 털. 맞으면 피해 + 독 3~4초 + 가시털 박힘 3~4초. 상대를 못 맞히고 땅에 떨어지면 일정 확률로 가시털 유충이 깨어남
 *  산성 덩어리 (ACID): 포물선으로 날아감. 직격 피해 + 떨어진 자리에 산성 웅덩이 (밟으면 산성 화상)
 */
public class WormProjectile extends Projectile {
    public static final int BRISTLE = 0, ACID = 1;
    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(WormProjectile.class, EntityDataSerializers.INT);
    private int life;

    public WormProjectile(EntityType<? extends WormProjectile> type, Level level) { super(type, level); }

    public static WormProjectile shoot(ServerLevel level, LivingEntity owner, int kind, Vec3 pos, Vec3 vel) {
        WormProjectile p = new WormProjectile(ModEntities.WORM_PROJECTILE.get(), level);
        p.entityData.set(KIND, kind);
        p.setOwner(owner);
        p.setPos(pos.x, pos.y, pos.z);
        p.setDeltaMovement(vel);
        p.updateRotation();
        level.addFreshEntity(p);
        return p;
    }

    public int kind() { return this.entityData.get(KIND); }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(KIND, BRISTLE); }

    @Override
    public void tick() {
        super.tick();
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hit.getType() != HitResult.Type.MISS) this.hitTargetOrDeflectSelf(hit);
        if (this.isRemoved()) return;
        Vec3 v = this.getDeltaMovement();
        this.setPos(this.getX() + v.x, this.getY() + v.y, this.getZ() + v.z);
        this.setDeltaMovement(v.scale(0.99).add(0, kind() == ACID ? -0.045 : -0.03, 0));
        this.updateRotation();
        if (this.level().isClientSide && kind() == ACID && this.tickCount % 2 == 0)
            this.level().addParticle(new DustParticleOptions(new Vector3f(0.55F, 0.7F, 0.1F), 1.2F), this.getX(), this.getY(), this.getZ(), 0, 0, 0);
        if (!this.level().isClientSide && ++life > 100) this.discard();
    }

    @Override
    protected boolean canHitEntity(Entity e) {
        return super.canHitEntity(e) && e instanceof LivingEntity && !InfectedHumanEntity.isInfected(e) && !(e instanceof GiantParasiteEntity);
    }

    @Override
    protected void onHitEntity(EntityHitResult r) {
        if (this.level().isClientSide) return;
        Entity e = r.getEntity(), owner = this.getOwner();
        if (kind() == BRISTLE) {
            if (e.hurt(this.damageSources().thrown(this, owner != null ? owner : this), BossConfig.HAIR_DAMAGE.get().floatValue()) && e instanceof LivingEntity le) {
                int lo = BossConfig.HAIR_POISON_MIN.get(), hi = Math.max(lo, BossConfig.HAIR_POISON_MAX.get());
                int t = lo + this.random.nextInt(hi - lo + 1);
                if (t > 0) { le.addEffect(new MobEffectInstance(MobEffects.POISON, t, 0)); le.addEffect(new MobEffectInstance(ModEffects.BRISTLED, t, 0)); }
            }
        } else {
            e.hurt(this.damageSources().thrown(this, owner != null ? owner : this), BossConfig.ACID_DAMAGE.get().floatValue());
            puddle();
        }
        this.discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult r) {
        super.onHitBlock(r);
        if (this.level().isClientSide) return;
        if (kind() == BRISTLE) {
            if (this.level() instanceof ServerLevel sl && this.random.nextDouble() < BossConfig.LARVA_CHANCE.get()
                    && sl.getEntitiesOfClass(BristleLarvaEntity.class, new AABB(this.blockPosition()).inflate(32)).size() < BossConfig.LARVA_MAX.get()) {
                BristleLarvaEntity l = ModEntities.BRISTLE_LARVA.get().create(sl);
                if (l != null) {
                    Vec3 p = r.getLocation();
                    l.moveTo(p.x, Math.floor(p.y) + (r.getDirection() == net.minecraft.core.Direction.UP ? 0.0 : 0.05), p.z, this.random.nextFloat() * 360, 0);
                    l.finalizeSpawn(sl, sl.getCurrentDifficultyAt(l.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
                    sl.addFreshEntity(l);
                    sl.playSound(null, p.x, p.y, p.z, SoundEvents.SILVERFISH_AMBIENT, this.getSoundSource(), 0.8F, 0.6F);
                }
            }
        } else puddle();
        this.discard();
    }

    private void puddle() {
        if (this.getOwner() instanceof GiantParasiteEntity boss) boss.addPuddle(this.position());
        else if (this.level() instanceof ServerLevel sl) GiantParasiteEntity.orphanPuddle(sl, this.position());
    }

    @Override protected void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putInt("Kind", kind()); }
    @Override protected void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag); this.entityData.set(KIND, tag.getInt("Kind")); }
}
