package com.example.encroach.entity.infected;

import com.example.encroach.core.EncroachEvents;
import com.example.encroach.core.Reanimation;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.sound.ModSounds;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import org.joml.Vector3f;

/**
 * 죽은 몹이 남기는 시체 오브젝트 (아직 파밍 불가).
 *  - 처음 1분: 원래 몹 모습 그대로 옆으로 쓰러져 있음 → 군체의 어머니가 지정하면 재탄생시킬 수 있음
 *  - 1분이 지나면 뼈만 남음 (재탄생 불가) → 다시 20초 뒤 사라짐
 * 재탄생: 어머니가 시체를 붙잡고 있는 동안 진행도가 오름 —
 *   땅에서 핏줄이 번지고 촉수가 솟아 시체를 휘감고(시체가 경련), 살 껍질이 꽃잎처럼 일어나 고치로 덮은 뒤
 *   심장처럼 쿵쿵 뛰다가 터지며 감염체가 기어 나옴.
 *   결과: 그 몹의 감염체(표에 있으면 70%)  또는 오리지널 감염체(작으면 알구더기 떼, 중간은 산란 운반체·응집체, 크면 응집체)
 */
public class CorpseEntity extends Entity {
    private static final EntityDataAccessor<String> SOURCE = SynchedEntityData.defineId(CorpseEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> BONES = SynchedEntityData.defineId(CorpseEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> REVIVE = SynchedEntityData.defineId(CorpseEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BURST = SynchedEntityData.defineId(CorpseEntity.class, EntityDataSerializers.INT);
    /** 탐식자가 먹는 중: 먹는 몹의 엔티티 id (-1 = 없음) · 손에 들려 있음(렌더러가 숨김) */
    private static final EntityDataAccessor<Integer> EATER = SynchedEntityData.defineId(CorpseEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> HELD = SynchedEntityData.defineId(CorpseEntity.class, EntityDataSerializers.BOOLEAN);

    public static final int FRESH_TICKS = 1200;      // 1분 뒤 뼈만 남음
    public static final int BONES_TICKS = 400;       // 다시 20초 뒤 사라짐
    public static final int REVIVE_TICKS = 140;      // 어머니가 7초 동안 붙잡고 있으면 재탄생
    private static final int BURST_TICKS = 14;

    private int life, lastFed = -100, burstTimer, lastClaim = -100;
    private boolean bitten;
    private float growO, grow, shake, shakeO, burstA, burstAO;
    /** 클라이언트 렌더러가 쓰는 '원래 몹' 모형 (서버에선 항상 null) */
    public Entity clientDummy;
    public String clientDummyType;

    public CorpseEntity(EntityType<? extends CorpseEntity> type, Level level) {
        super(type, level);
        this.noCulling = false;
    }

    /** 죽은 몹 자리에 시체를 남긴다 */
    public static CorpseEntity spawnFrom(ServerLevel level, LivingEntity dead) {
        CorpseEntity c = ModEntities.CORPSE.get().create(level);
        if (c == null) return null;
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(dead.getType());
        c.entityData.set(SOURCE, id.toString());
        c.moveTo(dead.getX(), dead.getY(), dead.getZ(), dead.yBodyRot, 0.0F);
        c.refreshDimensions();
        level.addFreshEntity(c);
        return c;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(SOURCE, "minecraft:pig");
        b.define(BONES, false);
        b.define(REVIVE, 0);
        b.define(BURST, 0);
        b.define(EATER, -1);
        b.define(HELD, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (SOURCE.equals(key)) this.refreshDimensions();
    }

    public EntityType<?> sourceType() {
        ResourceLocation id = ResourceLocation.tryParse(this.entityData.get(SOURCE));
        return id == null ? EntityType.PIG : BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(EntityType.PIG);
    }

    public boolean isBones() { return this.entityData.get(BONES); }
    public boolean isBursting() { return this.entityData.get(BURST) > 0; }
    public int reviveTicks() { return this.entityData.get(REVIVE); }
    /** 어머니가 재탄생시킬 수 있는 상태인가 */
    public boolean revivable() { return !isBones() && !isBursting() && this.isAlive() && eaterId() < 0 && !sourceType().is(com.example.encroach.core.ModTags.INFECTED); }   // 감염체 시체는 탐식자 먹이로만

    // ---------------------------------------------------------------- 탐식자 (먹기)
    public int eaterId() { return this.entityData.get(EATER); }
    public boolean isHeld() { return this.entityData.get(HELD); }
    /** 죽은 뒤 지난 틱 (서버) */
    public int age() { return life; }
    /** 이 탐식자가 먹을 수 있는 시체인가: 뼈 아님, 어머니가 쓰는 중 아님, 다른 탐식자가 먹는 중 아님, 오래되지 않음, 탐식자 시체 아님 */
    public boolean eatableBy(Entity glutton, int maxAge) {
        return this.isAlive() && !isBursting() && reviveTicks() == 0 && (maxAge <= 0 || life < maxAge)   // 모든 시체: 종류(감염체·탐식자 포함)·뼈 상관없이
                && takeableBy(glutton);
    }

    // ---------------------------------------------------------------- Q-020 시체 쟁탈: 군체의 어머니 > 지키닌키 > 담즙 짐꾼
    private int resId = -1, resPri;
    private long resUntil;
    /** 시체를 쓰는 몹의 우선순위 (높을수록 먼저) */
    public static int priority(Entity e) {
        if (e instanceof ColonyMotherEntity) return 3;
        if (e instanceof com.example.encroach.entity.infected.land.CorpseGluttonEntity) return 2;
        if (e instanceof com.example.encroach.entity.infected.land.BilePorterEntity) return 1;
        return 0;
    }
    /** 이 몹이 가져갈 수 있는가: 비어 있음 / 자기 것 / 먹는 중·예약한 몹보다 우선순위가 높음 (같으면 먼저 잡은 쪽) */
    public boolean takeableBy(Entity m) {
        int e = eaterId();
        if (!com.example.encroach.AiConfig.GL_PRIORITY.get()) return e < 0 || e == m.getId();
        int p = priority(m);
        if (resId >= 0 && resId != m.getId() && this.level().getGameTime() < resUntil && resPri >= p) return false;
        if (e >= 0 && e != m.getId()) {
            Entity o = this.level().getEntity(e);
            if (o != null && o.isAlive() && priority(o) >= p) return false;
        }
        return true;
    }
    /** 노리는 동안 매 틱 다시 예약 — 우선순위가 낮은 몹은 양보, 높은 몹이 오면 넘겨줌 */
    public void reserve(Entity m) {
        if (!takeableBy(m)) return;
        resId = m.getId(); resPri = priority(m);
        resUntil = this.level().getGameTime() + com.example.encroach.AiConfig.GL_RESERVE.get();
        int e = eaterId();
        if (e >= 0 && e != m.getId()) release();                                            // 낮은 쪽이 먹던 중이면 놓게 함
    }
    public boolean reservedByOther(Entity m) { return resId >= 0 && resId != m.getId() && this.level().getGameTime() < resUntil; }
    /** 재탄생에 쓸 수 있는가 (어머니): 먹던 몹이 우선순위가 낮으면 가져감 */
    public boolean revivableBy(Entity m) {
        return !isBones() && !isBursting() && this.isAlive() && takeableBy(m) && !sourceType().is(com.example.encroach.core.ModTags.INFECTED);
    }
    /** 탐식자가 먹기 시작 / 매 틱 유지. 10틱 동안 유지가 없으면 저절로 풀림 */
    public void claim(Entity glutton) { this.entityData.set(EATER, glutton.getId()); lastClaim = this.tickCount; if (resId != glutton.getId()) { resId = glutton.getId(); resPri = priority(glutton); } resUntil = this.level().getGameTime() + 20; }
    public void setHeld(boolean h) { if (isHeld() != h) this.entityData.set(HELD, h); }
    /** 한 입이라도 뜯겼음 → 먹다 끊기면 뼈만 남음 */
    public void markBitten() { bitten = true; }
    public void release() {
        this.entityData.set(EATER, -1); setHeld(false);
        if (bitten) toBones();
    }
    public void toBones() {
        if (isBones()) return;
        this.entityData.set(BONES, true);
        life = Math.max(life, FRESH_TICKS);
        if (this.level() instanceof ServerLevel sl)
            sl.sendParticles(ParticleTypes.ASH, this.getX(), this.getY() + 0.3, this.getZ(), 12, this.getBbWidth() * 0.4, 0.2, this.getBbWidth() * 0.4, 0.01);
    }
    /** 원래 몹의 크기 (렌더러가 뼈·고치 크기를 맞출 때) */
    public float srcWidth() { return sourceType().getWidth(); }
    public float srcHeight() { return sourceType().getHeight(); }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        float w = sourceType().getWidth(), h = sourceType().getHeight();
        float len = Mth.clamp(Math.max(w, h), 0.4F, 3.0F);                     // 옆으로 누운 몸 길이
        return EntityDimensions.fixed(len, Mth.clamp(Math.min(w, h) * 0.7F, 0.25F, 1.6F));
    }

    /** 어머니가 이번 틱에 시체를 붙잡고 기운을 불어넣음. 다 차면 true */
    public boolean feed(ServerLevel sl) {
        if (!revivable()) return false;
        lastFed = this.tickCount;
        int r = reviveTicks() + 1;
        this.entityData.set(REVIVE, r);
        if (r % 20 == 0) sl.playSound(null, this.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 1.2F, 0.7F + r / (float) REVIVE_TICKS * 0.6F);
        if (r == 10) sl.playSound(null, this.blockPosition(), SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 1.5F, 0.6F);
        if (r == 60) sl.playSound(null, this.blockPosition(), SoundEvents.SLIME_BLOCK_PLACE, SoundSource.HOSTILE, 1.5F, 0.5F);
        if (r >= REVIVE_TICKS) { startBurst(sl); return true; }
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        // 바닥으로 떨어짐
        if (!this.onGround()) this.setDeltaMovement(this.getDeltaMovement().add(0, -0.04, 0));
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.5, 0.98, 0.5));
        if (this.level().isClientSide) { clientTick(); return; }
        if (!(this.level() instanceof ServerLevel sl)) return;
        life++;
        if (eaterId() >= 0 && this.tickCount - lastClaim > 10) release();                               // 먹던 탐식자가 사라짐
        int b = this.entityData.get(BURST);
        if (b > 0) {
            this.entityData.set(BURST, b + 1);
            if (b + 1 == 4) finishRevive(sl);
            if (b + 1 >= BURST_TICKS) this.discard();
            return;
        }
        int r = reviveTicks();
        if (r > 0 && this.tickCount - lastFed > 20) this.entityData.set(REVIVE, Math.max(0, r - 2));   // 어머니가 놓치면 고치가 시듦
        if (r > 0 && this.tickCount % 3 == 0) {
            double p = r / (double) REVIVE_TICKS;
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.NETHER_WART_BLOCK.defaultBlockState()),
                    this.getX(), this.getY() + 0.1, this.getZ(), 2 + (int) (p * 4), this.getBbWidth() * 0.4, 0.05, this.getBbWidth() * 0.4, 0.05);
            sl.sendParticles(ParticleTypes.CRIMSON_SPORE, this.getX(), this.getY() + 0.3, this.getZ(), 2, this.getBbWidth() * 0.4, 0.3, this.getBbWidth() * 0.4, 0.01);
        }
        if (!isBones() && r == 0 && life >= FRESH_TICKS && eaterId() < 0) {
            this.entityData.set(BONES, true);
            sl.sendParticles(ParticleTypes.ASH, this.getX(), this.getY() + 0.3, this.getZ(), 20, this.getBbWidth() * 0.4, 0.2, this.getBbWidth() * 0.4, 0.01);
        }
        if (isBones() && life >= FRESH_TICKS + BONES_TICKS) this.discard();
        if (!isBones() && r == 0 && this.random.nextInt(60) == 0) {                                   // 썩은 시체 위를 맴도는 파리
            sl.sendParticles(ParticleTypes.MYCELIUM, this.getX(), this.getY() + 0.4, this.getZ(), 3, this.getBbWidth() * 0.3, 0.2, this.getBbWidth() * 0.3, 0.0);
        }
    }

    private void startBurst(ServerLevel sl) {
        this.entityData.set(BURST, 1);
        sl.playSound(null, this.blockPosition(), ModSounds.CORPSE_BURST.get(), SoundSource.HOSTILE, 2.0F, 0.9F + this.random.nextFloat() * 0.2F);
    }

    /** 고치가 터지며 감염체가 기어 나옴 */
    private void finishRevive(ServerLevel sl) {
        double x = this.getX(), y = this.getY() + 0.4, z = this.getZ();
        float s = Math.max(1.0F, this.getBbWidth());
        sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.NETHER_WART_BLOCK.defaultBlockState()), x, y, z, (int) (60 * s), 0.4 * s, 0.4, 0.4 * s, 0.35);
        sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SLIME_BLOCK.defaultBlockState()), x, y, z, (int) (25 * s), 0.3 * s, 0.3, 0.3 * s, 0.25);
        sl.sendParticles(new DustParticleOptions(new Vector3f(0.55F, 0.05F, 0.08F), 1.6F), x, y, z, (int) (40 * s), 0.6 * s, 0.4, 0.6 * s, 0.1);
        sl.sendParticles(ParticleTypes.EXPLOSION, x, y, z, 1, 0, 0, 0, 0);
        sl.playSound(null, this.blockPosition(), SoundEvents.SLIME_BLOCK_BREAK, SoundSource.HOSTILE, 1.5F, 0.5F);

        EntityType<?> src = sourceType();
        EntityType<? extends Mob> host = Reanimation.target(src);
        float vol = src.getWidth() * src.getWidth() * src.getHeight();
        Player near = sl.getNearestPlayer(x, y, z, 24, true);
        if (host != null && this.random.nextFloat() < 0.7F) {
            spawn(sl, host, 1, near);                                                   // 그 몹의 감염체
        } else if (vol < 0.35F) {
            spawn(sl, ModEntities.BROOD_MAGGOT.get(), 3 + this.random.nextInt(2), near);  // 작은 몹: 알구더기 떼
        } else if (vol < 1.6F) {
            if (this.random.nextBoolean()) spawn(sl, ModEntities.BROOD_CARRIER.get(), 1, near);
            else spawn(sl, ModEntities.FLESH_AMALGAM.get(), 1, near);
        } else {
            spawn(sl, ModEntities.FLESH_AMALGAM.get(), 1, near);                        // 큰 몹: 응집체
            spawn(sl, ModEntities.BROOD_MAGGOT.get(), 2, near);
        }
        com.example.encroach.block.Infestation.seed(sl, this.blockPosition().below(), 2, this.random);
    }

    private void spawn(ServerLevel sl, EntityType<? extends Mob> type, int n, Player near) {
        for (int i = 0; i < n; i++) {
            Mob mob = type.create(sl);
            if (mob == null) return;
            mob.moveTo(this.getX() + (this.random.nextDouble() - 0.5) * 0.4, this.getY() + 0.1, this.getZ() + (this.random.nextDouble() - 0.5) * 0.4,
                    this.getYRot(), 0.0F);
            mob.finalizeSpawn(sl, sl.getCurrentDifficultyAt(this.blockPosition()), MobSpawnType.CONVERSION, null);
            mob.setDeltaMovement((this.random.nextDouble() - 0.5) * 0.3, 0.35, (this.random.nextDouble() - 0.5) * 0.3);
            sl.addFreshEntity(mob);
            if (near != null && !near.isCreative() && !near.isSpectator() && EncroachEvents.isInfected(mob)) mob.setTarget(near);
        }
    }

    // ---------------------------------------------------------------- 클라이언트 애니메이션
    private void clientTick() {
        growO = grow; shakeO = shake; burstAO = burstA;
        float target = Math.min(1.0F, reviveTicks() / (float) REVIVE_TICKS);
        if (isBursting()) target = 1.0F;
        grow += (target - grow) * 0.25F;
        // 경련: 촉수가 휘감기 시작할 때(0.1~0.45) 가장 심하고, 터지기 직전(0.85~) 다시 요동
        float sh = grow < 0.05F ? 0.0F : (grow < 0.45F ? 1.0F : (grow < 0.85F ? 0.35F : 1.0F));
        shake += (sh - shake) * 0.2F;
        burstA += ((isBursting() ? 1.0F : 0.0F) - burstA) * 0.5F;
        if (reviveTicks() > 0 && this.random.nextInt(3) == 0) {
            this.level().addParticle(ParticleTypes.DRIPPING_DRIPSTONE_LAVA, this.getRandomX(0.5), this.getY() + this.getBbHeight() * (0.3 + grow), this.getRandomZ(0.5), 0, 0, 0);
        }
    }

    public float getGrow(float pt) { return Mth.lerp(Mth.clamp(pt, 0.0F, 1.0F), growO, grow); }
    public float getShake(float pt) { return Mth.lerp(Mth.clamp(pt, 0.0F, 1.0F), shakeO, shake); }
    public float getBurst(float pt) { return Mth.lerp(Mth.clamp(pt, 0.0F, 1.0F), burstAO, burstA); }
    public float getAggroAnim(float pt) { return 0.0F; }

    /** 재탄생 중(고치가 자라는 중)엔 맞힐 수 있음 → 맞을 때마다 진행도가 줄어듦 */
    @Override public boolean isPickable() { return reviveTicks() > 0 && !isBursting(); }
    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource src, float amount) {
        if (this.level().isClientSide || reviveTicks() <= 0 || isBursting() || this.isInvulnerableTo(src)) return false;
        this.entityData.set(REVIVE, Math.max(0, reviveTicks() - com.example.encroach.MotherConfig.REVIVE_HIT_LOSS.get()));
        if (this.level() instanceof ServerLevel sl)
            sl.sendParticles(new DustParticleOptions(new Vector3f(0.55F, 0.05F, 0.08F), 1.4F), this.getX(), this.getY() + 0.4, this.getZ(), 10, 0.3, 0.2, 0.3, 0);
        this.playSound(SoundEvents.SLIME_HURT, 1.0F, 0.6F);
        return true;
    }
    @Override public boolean isPushable() { return false; }
    @Override public boolean shouldBeSaved() { return !isBursting() && super.shouldBeSaved(); }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("Source")) this.entityData.set(SOURCE, tag.getString("Source"));
        this.entityData.set(BONES, tag.getBoolean("Bones"));
        life = tag.getInt("Life");
        bitten = tag.getBoolean("Bitten");
        this.refreshDimensions();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putString("Source", this.entityData.get(SOURCE));
        tag.putBoolean("Bones", isBones());
        tag.putInt("Life", life);
        if (bitten) tag.putBoolean("Bitten", true);
    }
}
