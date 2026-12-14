package com.example.encroach.entity;

import com.example.encroach.EncroachConfig;
import com.example.encroach.core.NoiseEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * FGM-148 재블린 미사일 (요구 #263). TaCZ 탄을 쓰지 않고 이 엔티티가 직접 날아감.
 * ① 소프트 런치: 관에서 툭 밀려 나와 약 3칸 (8틱) → ② 점화: 연기 줄을 그리며 점점 빨라짐 (최대 초당 약 60칸)
 * ③ 잠금 대상이 있으면 유도 — 톱 어택(B안): 55°로 솟아 최고 높이(거리×0.35, 8~40칸) → 유지 → 50°로 내리꽂힘
 *                                 다이렉트: 30°로 낮게 (거리×0.12, 3~12칸) → 곧장. 위가 막혔으면(실내 · 다리 밑) 자동으로 다이렉트.
 *    잠금이 없으면 곧게 날아감. ④ 맞으면 폭발: 맞은 대상 90 + 반경 3칸 25 (설정). 블록 파괴는 설정(기본 끔).
 * 9K38 이글라 미사일(요구 #273)도 이 엔티티 (IGLA 표시): 점화하자마자 날아다니는 대상을 곧장 쫓음 (더 빠르고 더 잘 꺾임), 피해 260 + 90 r6.
 */
public class JavelinMissileEntity extends Projectile {
    /** 플레이어별 잠금 대상 (클라가 잠그면 알려 줌 — 서버가 거리 · 방향을 다시 확인) */
    public static final Map<UUID, Integer> LOCKS = new ConcurrentHashMap<>();
    public static final int EJECT_TICKS = 8;
    public static final int LIFE = 320;

    private int targetId = -1;
    private boolean direct;
    private int phase;            // 0 상승 · 1 유지 · 2 내리꽂힘 (톱) / 0 상승 · 2 곧장 (다이렉트)
    private double cruiseY, speed;
    private double climbDeg = 55, diveDeg = 50;
    private int life;

    public JavelinMissileEntity(EntityType<? extends JavelinMissileEntity> type, Level level) { super(type, level); }

    /** 잠금 받기 (네트워크): 서버가 대략 확인만 하고 저장, 발사 때 다시 확인 */
    public static void setLock(ServerPlayer p, int id) {
        if (id < 0) { LOCKS.remove(p.getUUID()); return; }
        Entity e = p.level().getEntity(id);
        double range = Math.max(EncroachConfig.JAVELIN_RANGE.get(), EncroachConfig.IGLA_RANGE.get());
        if (e instanceof LivingEntity le && le.isAlive() && e.distanceTo(p) <= range + 16) LOCKS.put(p.getUUID(), id);
        else LOCKS.remove(p.getUUID());
    }

    /** 발사 (서버). shooter 의 눈앞 오른쪽(오른 어깨 발사관)에서 바라보는 방향으로 툭 밀어냄 */
    public static JavelinMissileEntity launch(ServerLevel level, LivingEntity shooter, boolean direct) {
        JavelinMissileEntity m = new JavelinMissileEntity(ModEntities.JAVELIN_MISSILE.get(), level);
        m.setOwner(shooter);
        Vec3 look = shooter.getLookAngle();
        Vec3 right = look.cross(new Vec3(0, 1, 0));
        right = right.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : right.normalize();
        Vec3 pos = shooter.getEyePosition().add(look.scale(1.1)).add(right.scale(0.28)).add(0, -0.12, 0);
        m.setPos(pos.x, pos.y, pos.z);
        m.setDeltaMovement(look.scale(0.42));
        m.speed = 0.42;
        m.direct = direct;
        // 잠금 대상 확인: 살아 있음 · 사거리 안 · 바라보는 방향에서 25° 안
        Integer id = LOCKS.remove(shooter.getUUID());
        if (id != null) {
            Entity t = level.getEntity(id);
            if (t instanceof LivingEntity le && le.isAlive() && t.distanceTo(shooter) <= EncroachConfig.JAVELIN_RANGE.get() + 16) {
                Vec3 to = t.getBoundingBox().getCenter().subtract(shooter.getEyePosition()).normalize();
                if (to.dot(look) > Math.cos(Math.toRadians(25))) m.targetId = id;
            }
        }
        m.updateRotation();
        level.addFreshEntity(m);
        level.sendParticles(ParticleTypes.POOF, pos.x, pos.y, pos.z, 10, 0.15, 0.15, 0.15, 0.04);
        return m;
    }

    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> IGLA =
            SynchedEntityData.defineId(JavelinMissileEntity.class, net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(IGLA, false); }
    public boolean isIgla() { return this.entityData.get(IGLA); }

    /** 날아다니는 대상 (이글라 잠금): 땅에 있지 않고, 날아다니는 몹이거나 아래 3칸이 비어 있음 */
    public static boolean airborne(Entity e) {
        if (!(e instanceof LivingEntity) || e.onGround() || e.isInWater() || e.isPassenger()) return false;
        if (e instanceof net.minecraft.world.entity.FlyingMob || e instanceof net.minecraft.world.entity.animal.FlyingAnimal
                || e instanceof net.minecraft.world.entity.ambient.Bat) return true;
        Vec3 c = e.position();
        HitResult h = e.level().clip(new ClipContext(c, c.add(0, -3.0, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, e));
        return h.getType() == HitResult.Type.MISS;
    }

    /** 이글라 발사 (서버, 요구 #273): 잠금 대상이 날아다니고 사거리 · 방향(30°) 안이어야 함 — 아니면 null (클라가 잠겨야만 쏘게 막음) */
    public static JavelinMissileEntity launchIgla(ServerLevel level, LivingEntity shooter) {
        Integer id = LOCKS.remove(shooter.getUUID());
        Entity t = id == null ? null : level.getEntity(id);
        Vec3 look = shooter.getLookAngle();
        if (!(t instanceof LivingEntity le) || !le.isAlive() || t.distanceTo(shooter) > EncroachConfig.IGLA_RANGE.get() + 16) return null;
        Vec3 to = t.getBoundingBox().getCenter().subtract(shooter.getEyePosition()).normalize();
        if (to.dot(look) < Math.cos(Math.toRadians(30))) return null;
        JavelinMissileEntity m = new JavelinMissileEntity(ModEntities.JAVELIN_MISSILE.get(), level);
        m.entityData.set(IGLA, true);
        m.setOwner(shooter);
        Vec3 right = look.cross(new Vec3(0, 1, 0));
        right = right.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : right.normalize();
        Vec3 pos = shooter.getEyePosition().add(look.scale(1.3)).add(right.scale(0.3)).add(0, -0.1, 0);
        m.setPos(pos.x, pos.y, pos.z);
        m.setDeltaMovement(look.scale(0.6)); m.speed = 0.6;
        m.direct = true; m.phase = 2; m.targetId = id;
        m.updateRotation();
        level.addFreshEntity(m);
        level.sendParticles(ParticleTypes.POOF, pos.x, pos.y, pos.z, 12, 0.15, 0.15, 0.15, 0.05);
        return m;
    }

    public boolean ignited() { return this.tickCount >= EJECT_TICKS; }

    private Entity target() {
        if (targetId < 0) return null;
        Entity e = this.level().getEntity(targetId);
        if (e == null || !e.isAlive()) { targetId = -1; return null; }
        return e;
    }

    /** 점화 순간: 대상까지 거리로 최고 높이 · 각도 정함 (B안), 위가 막히면 다이렉트 */
    private void plan(Entity t) {
        if (isIgla()) { phase = 2; return; }
        Vec3 tp = t.getBoundingBox().getCenter();
        double dist = Math.sqrt(Mth.square(tp.x - getX()) + Mth.square(tp.z - getZ()));
        double apex;
        if (!direct) {
            apex = Mth.clamp(dist * 0.35, 8, 40);
            // 위가 막혔으면 (실내 · 다리 밑) 다이렉트로
            BlockHitResult up = this.level().clip(new ClipContext(position(), position().add(0, Math.min(apex, 12), 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (up.getType() != HitResult.Type.MISS) direct = true;
        }
        if (direct) { apex = Mth.clamp(dist * 0.12, 3, 12); climbDeg = 30; diveDeg = 25; }
        else { apex = Mth.clamp(dist * 0.35, 8, 40); climbDeg = 55; diveDeg = 50; }
        cruiseY = Math.max(getY(), tp.y) + apex;
        if (dist < 10 || direct) phase = 2;                         // 다이렉트(직선 공격) · 아주 가까우면: 점화하자마자 대상으로 곧장 (요구 #270)
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 v = this.getDeltaMovement();
        if (!this.level().isClientSide) {
            life++;
            Entity t = target();
            if (life == EJECT_TICKS) {
                if (t != null) plan(t);
                this.level().playSound(null, getX(), getY(), getZ(), (isIgla() ? com.example.encroach.sound.ModSounds.IGLA_FAR : com.example.encroach.sound.ModSounds.JAVELIN_FAR).get(), SoundSource.PLAYERS, 6.0F, 1.0F);   // 점화 (SBW 소리, 멀리까지)
            }
            if (life < EJECT_TICKS) {
                v = v.scale(0.97).add(0, -0.012, 0);                // 툭 밀려 나와 살짝 처짐
            } else {
                speed = Math.min((isIgla() ? EncroachConfig.IGLA_SPEED.get() : EncroachConfig.JAVELIN_SPEED.get()) / 20.0, speed + (isIgla() ? 0.35 : 0.22));
                Vec3 dir = v.lengthSqr() < 1e-6 ? this.getLookAngle() : v.normalize();
                Vec3 want = dir;
                double turn = 6;
                if (t != null) {
                    Vec3 tp = t.getBoundingBox().getCenter().add(t.getDeltaMovement().scale(4));   // 움직이는 대상은 조금 앞을 노림
                    Vec3 flat = new Vec3(tp.x - getX(), 0, tp.z - getZ());
                    double hd = flat.length();
                    Vec3 fd = hd < 1e-4 ? new Vec3(dir.x, 0, dir.z).normalize() : flat.scale(1 / hd);
                    if (phase == 0) {                                   // 상승
                        double a = Math.toRadians(climbDeg);
                        want = fd.scale(Math.cos(a)).add(0, Math.sin(a), 0);
                        turn = 9;
                        if (getY() >= cruiseY - 1.0) phase = direct ? 2 : 1;
                        if (direct && hd < (getY() - tp.y + 2) / Math.tan(Math.toRadians(diveDeg)) + 4) phase = 2;
                    }
                    if (phase == 1) {                                   // 유지 (수평)
                        double dy = cruiseY - getY();
                        want = fd.add(0, Mth.clamp(dy * 0.08, -0.2, 0.2), 0).normalize();
                        turn = 7;
                        if (hd <= Math.max(2.0, (getY() - tp.y) / Math.tan(Math.toRadians(diveDeg)))) phase = 2;
                    }
                    if (phase == 2) {                                   // 내리꽂힘 / 곧장
                        want = tp.subtract(position()).normalize();
                        turn = isIgla() ? 20 : 16;
                    }
                }
                Vec3 nd = turnToward(dir, want, Math.toRadians(turn));
                v = nd.scale(speed);
            }
            this.setDeltaMovement(v);
            HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
            if (hit.getType() != HitResult.Type.MISS) { this.hitTargetOrDeflectSelf(hit); if (this.isRemoved()) return; }
            if (life > LIFE) { detonate(position(), null); return; }
        }
        this.setPos(getX() + v.x, getY() + v.y, getZ() + v.z);
        this.updateRotation();
        if (this.level().isClientSide) trail(v);
    }

    /** 방향 a 를 b 쪽으로 최대 maxRad 만큼 돌림 */
    private static Vec3 turnToward(Vec3 a, Vec3 b, double maxRad) {
        double cos = Mth.clamp(a.dot(b), -1, 1);
        double ang = Math.acos(cos);
        if (ang <= maxRad || ang < 1e-5) return b.normalize();
        double t = maxRad / ang;
        // 구면 보간
        double s = Math.sin(ang);
        Vec3 r = a.scale(Math.sin((1 - t) * ang) / s).add(b.scale(Math.sin(t * ang) / s));
        return r.normalize();
    }

    private void trail(Vec3 v) {
        Level lv = this.level();
        Vec3 back = v.lengthSqr() < 1e-6 ? Vec3.ZERO : v.normalize().scale(-0.6);
        if (!ignited()) {
            if (this.tickCount % 2 == 0) lv.addParticle(ParticleTypes.SMOKE, getX() + back.x, getY() + back.y, getZ() + back.z, 0, 0, 0);
            return;
        }
        int n = (int) Math.max(2, Math.min(8, v.length() * 3));
        for (int i = 0; i < n; i++) {                                       // 이동 사이를 메우는 연기 줄
            double f = i / (double) n;
            double x = getX() - v.x * f + back.x, y = getY() - v.y * f + back.y, z = getZ() - v.z * f + back.z;
            lv.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, x, y, z, (random.nextDouble() - 0.5) * 0.02, 0.01, (random.nextDouble() - 0.5) * 0.02);
        }
        lv.addParticle(ParticleTypes.FLAME, getX() + back.x, getY() + back.y, getZ() + back.z, -v.x * 0.05, -v.y * 0.05, -v.z * 0.05);
        if (this.tickCount % 2 == 0) lv.addParticle(ParticleTypes.LARGE_SMOKE, getX() + back.x * 1.5, getY() + back.y * 1.5, getZ() + back.z * 1.5, 0, 0.02, 0);
    }

    @Override
    protected boolean canHitEntity(Entity e) {
        if (e == this.getOwner() && life < 30) return false;               // 쏜 사람에게 바로 부딪히지 않게
        return super.canHitEntity(e) && !(e instanceof JavelinMissileEntity);
    }

    @Override protected void onHitEntity(EntityHitResult r) { if (!this.level().isClientSide) detonate(r.getLocation(), r.getEntity()); }
    @Override protected void onHitBlock(BlockHitResult r) { if (!this.level().isClientSide) detonate(r.getLocation(), null); }

    /** 폭발: 맞은 대상 직접 피해 + 반경 피해 (거리에 따라 줄어듦) · 폭발 연출 · 블록 파괴는 설정 */
    private void detonate(Vec3 at, Entity directHit) {
        if (!(this.level() instanceof ServerLevel sl) || this.isRemoved()) return;
        Entity owner = this.getOwner();
        DamageSource src = this.damageSources().explosion(this, owner);
        boolean ig = isIgla();
        float direct = (float) (double) (ig ? EncroachConfig.IGLA_DIRECT_DAMAGE : EncroachConfig.JAVELIN_DIRECT_DAMAGE).get();
        float splash = (float) (double) (ig ? EncroachConfig.IGLA_SPLASH_DAMAGE : EncroachConfig.JAVELIN_SPLASH_DAMAGE).get();
        double radius = (ig ? EncroachConfig.IGLA_SPLASH_RADIUS : EncroachConfig.JAVELIN_SPLASH_RADIUS).get();
        Entity hit = directHit instanceof com.example.encroach.entity.infected.MotherPart mp ? mp.getParent() : directHit;
        if (hit != null) { hit.invulnerableTime = 0; hit.hurt(src, direct); }
        AABB box = new AABB(at, at).inflate(radius);
        for (Entity e : sl.getEntities(this, box, x -> x instanceof LivingEntity && x.isAlive())) {
            if (e == hit) continue;
            double d = e.getBoundingBox().getCenter().distanceTo(at);
            if (d > radius + e.getBbWidth() * 0.5) continue;
            float f = (float) Mth.clamp(1.0 - d / (radius + 1.0) * 0.6, 0.3, 1.0);
            e.invulnerableTime = 0;
            e.hurt(src, splash * f);
        }
        boolean breakBlocks = EncroachConfig.JAVELIN_BREAK_BLOCKS.get();
        ExplosionDamageCalculator calc = new ExplosionDamageCalculator() {
            @Override public boolean shouldDamageEntity(Explosion ex, Entity e) { return false; }      // 피해는 위에서 따로 줌
            @Override public boolean shouldBlockExplode(Explosion ex, BlockGetter g, BlockPos p, BlockState s, float power) { return breakBlocks && super.shouldBlockExplode(ex, g, p, s, power); }
        };
        sl.explode(this, src, calc, at.x, at.y, at.z, (float) Math.max(3.0, radius), false,
                breakBlocks ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE);
        // 착탄 폭발 연출 (요구 #268): 큰 폭발 + 불꽃 + 연기 기둥 + 멀리서도 들리는 소리
        sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y, at.z, 2, 0.4, 0.3, 0.4, 0);
        sl.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y, at.z, 12, 1.4, 0.9, 1.4, 0);
        sl.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 40, 0.8, 0.6, 0.8, 0.12);
        sl.sendParticles(ParticleTypes.LAVA, at.x, at.y, at.z, 10, 0.5, 0.3, 0.5, 0);
        sl.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 50, 1.6, 1.0, 1.6, 0.04);
        sl.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, at.x, at.y + 0.5, at.z, 14, 0.8, 0.4, 0.8, 0.02);
        sl.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 6.0F, 0.75F);
        NoiseEvents.emit(sl, at, 64, NoiseEvents.Kind.EXPLOSION, owner);
        this.discard();
    }

    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Igla", isIgla());
        tag.putInt("Life", life); tag.putBoolean("Direct", direct); tag.putInt("Phase", phase); tag.putDouble("Cruise", cruiseY); tag.putDouble("Speed", speed);
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        life = tag.getInt("Life"); direct = tag.getBoolean("Direct"); phase = tag.getInt("Phase"); cruiseY = tag.getDouble("Cruise"); speed = tag.getDouble("Speed");
        targetId = -1;
    }
}
