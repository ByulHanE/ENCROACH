package com.example.encroach.entity.npc;

import com.example.encroach.core.NoiseEvents;
import com.example.encroach.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 보스 '비다'의 수류탄 (12/13 사용자: 각폭) — 핀을 뽑고 손에 쥐고 기다렸다(쿠킹) 던져 날아가는 시간 = 남은 신관.
 *  AIR    : 상대 머리 바로 앞(비다 쪽 1칸 · 눈높이)에 닿는 순간 공중에서 터짐 — 엄폐물 위에서 터져 넘어 들어감
 *           가는 길에 상대 머리 1.2칸 안에 들면 그 자리에서 · 블록에 먼저 닿으면 그 자리에서
 *  GROUND : 상대 발밑을 향해 던져 땅(블록) · 몸에 닿는 순간 터짐 (구르지 않음)
 * 피해: 터진 곳에서 7칸 안 · 가까울수록 큼 (중심 20 · 1칸 ≈16 · 3칸 ≈10 · 6칸 ≈2) × 가려진 정도 (바닐라 폭발과 같은 계산) · 블록은 안 부숨
 * 손에 보이는 모양: lrtactical M67 (있으면 · id 로만 부름) — 없으면 바닐라 폭죽 별.
 */
public class VidaGrenadeEntity extends ThrowableItemProjectile {
    public static final double G = 0.03, K = 0.99;                    // ThrowableProjectile: 중력 0.03 · 공기 0.99/틱
    static final double RADIUS = 7.0, MAX_DMG = 20.0;
    int fuse = 40; boolean air; Vec3 aim; int targetId = -1;

    public VidaGrenadeEntity(EntityType<? extends VidaGrenadeEntity> type, Level level) { super(type, level); }
    public VidaGrenadeEntity(Level level, LivingEntity owner) { super(ModEntities.VIDA_GRENADE.get(), owner, level); }

    @Override protected Item getDefaultItem() { return Items.FIREWORK_STAR; }
    @Override protected double getDefaultGravity() { return G; }
    @Override protected boolean canHitEntity(Entity e) { return super.canHitEntity(e) && !(e instanceof PmcEntity p && p.boss()); }

    /** n 틱 뒤 a → b 에 닿는 초속 (공기 0.99 · 중력 0.03 을 그대로 풀어 정확히) */
    public static Vec3 launch(Vec3 a, Vec3 b, int n) {
        double s = (1 - Math.pow(K, n)) / (1 - K);
        Vec3 d = b.subtract(a);
        return new Vec3(d.x / s, (d.y + G / (1 - K) * (n - s)) / s, d.z / s);
    }
    /** 그 초속으로 n 틱 날아간 길이 블록에 걸리지 않는지 (끝 1.5칸은 봐 줌 — 표적 앞 엄폐물 위로 넘기는 것) */
    public static boolean clear(Level lv, Entity src, Vec3 a, Vec3 v, int n, Vec3 b) {
        Vec3 p = a;
        for (int i = 0; i < n; i++) {
            Vec3 q = p.add(v);
            if (q.distanceToSqr(b) > 2.25 && p.distanceToSqr(b) > 2.25) {
                if (lv.clip(new ClipContext(p, q, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, src)).getType() != HitResult.Type.MISS) return false;
            }
            v = new Vec3(v.x * K, v.y * K - G, v.z * K);
            p = q;
        }
        return true;
    }

    @Override public void tick() {
        super.tick();
        if (this.level().isClientSide || this.isRemoved()) return;
        if ((this.tickCount & 1) == 0 && this.level() instanceof ServerLevel sl)
            sl.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.1, this.getZ(), 1, 0.01, 0.01, 0.01, 0.0);   // 타들어 가는 신관
        if (air && targetId >= 0 && this.level().getEntity(targetId) instanceof LivingEntity t && t.isAlive()
                && this.position().distanceTo(t.getEyePosition()) < 1.2) { burst(); return; }   // 머리 바로 앞
        if (this.tickCount >= fuse) burst();
        else if (this.tickCount > 120) this.discard();
    }

    @Override protected void onHitEntity(EntityHitResult r) { burst(); }
    @Override protected void onHitBlock(BlockHitResult r) { super.onHitBlock(r); burst(); }   // 땅 · 벽에 닿으면 그 자리 (AIR 도 블록에 먼저 걸리면)
    @Override protected void onHit(HitResult r) { super.onHit(r); }

    void burst() {
        if (!(this.level() instanceof ServerLevel sl) || this.isRemoved()) return;
        Vec3 at = this.position().add(0, 0.1, 0);
        Entity owner = this.getOwner();
        DamageSource src = this.damageSources().explosion(this, owner);
        for (Entity e : sl.getEntities(this, new AABB(at, at).inflate(RADIUS), x -> x instanceof LivingEntity && x.isAlive() && x != owner)) {
            double d = e.getBoundingBox().getCenter().distanceTo(at);
            double dd = Math.min(d, e.getEyePosition().distanceTo(at));
            if (dd > RADIUS) continue;
            float seen = Explosion.getSeenPercent(at, e);
            if (seen <= 0) continue;
            float dmg = (float) (MAX_DMG * Math.pow(1.0 - dd / RADIUS, 1.3) * seen);
            if (dmg < 0.5F) continue;
            e.invulnerableTime = 0;
            e.hurt(src, dmg);
        }
        ExplosionDamageCalculator calc = new ExplosionDamageCalculator() {
            @Override public boolean shouldDamageEntity(Explosion ex, Entity e) { return false; }   // 피해는 위에서
            @Override public boolean shouldBlockExplode(Explosion ex, BlockGetter g, BlockPos p, BlockState s, float power) { return false; }
        };
        sl.explode(this, src, calc, at.x, at.y, at.z, 2.5F, false, Level.ExplosionInteraction.NONE);
        sl.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y, at.z, 4, 0.5, 0.4, 0.5, 0);
        sl.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 24, 0.9, 0.6, 0.9, 0.03);
        sl.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 40, 1.4, 1.0, 1.4, 0.6);   // 파편
        sl.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 4.0F, 0.95F + this.random.nextFloat() * 0.1F);
        NoiseEvents.emit(sl, at, 64, NoiseEvents.Kind.EXPLOSION, owner);
        this.discard();
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Fuse", fuse); tag.putBoolean("Air", air);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        fuse = tag.getInt("Fuse"); air = tag.getBoolean("Air"); targetId = -1;
    }
}
