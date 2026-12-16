package com.example.encroach.entity.infected;

import com.example.encroach.ai.EncroachAi;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.horde.HordeCompose;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** 변이체 공용 바탕 — 고정형 스포너(돌아다니지 않음). 주기적으로 감염체를 내보내고(spawn), 시체를 끌어당겨(pull) 성장한다. */
public abstract class MutantEntity extends Monster {
    protected static final int SPAWN_LEN = 44, SPAWN_BIRTH = 26, PULL_LEN = 30, PULL_GRAB = 12;
    private static final EntityDataAccessor<Integer> SPAWN = SynchedEntityData.defineId(MutantEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PULL = SynchedEntityData.defineId(MutantEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> AGGRO = SynchedEntityData.defineId(MutantEntity.class, EntityDataSerializers.BOOLEAN);

    private final AnimationState idle = new AnimationState(), aggro = new AnimationState(), spawnA = new AnimationState(),
            pullA = new AnimationState(), hurt = new AnimationState(), death = new AnimationState();
    private boolean prevSpawnOn, prevPullOn; private int prevHurtTime;
    private int spawnCd = 200, pullCd = 120, growth;

    protected MutantEntity(EntityType<? extends Monster> type, Level level) { super(type, level); this.xpReward = 10; }

    @Override protected void registerGoals() { this.goalSelector.addGoal(0, new FloatGoal(this)); }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b); b.define(SPAWN, 0); b.define(PULL, 0); b.define(AGGRO, false);
    }

    public AnimationState idleState() { return idle; }
    public AnimationState aggroState() { return aggro; }
    public AnimationState spawnState() { return spawnA; }
    public AnimationState pullState() { return pullA; }
    public AnimationState hurtState() { return hurt; }
    public AnimationState deathState() { return death; }

    protected abstract int deathLen();
    protected abstract int composeStage();                        // HordeCompose 용 0~8
    @Nullable protected abstract EntityType<? extends MutantEntity> nextStage();
    protected boolean grows() { return nextStage() != null; }
    protected int growthThreshold() { return 2400; }              // 시간 경과 성장(2분)
    protected int spawnCount() { return 1 + composeStage() / 3; }

    @Override public boolean isPushable() { return false; }
    @Override protected void pushEntities() {}

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel sl = (ServerLevel) this.level();
        Player near = sl.getNearestPlayer(this, 32);
        this.entityData.set(AGGRO, near != null && this.distanceTo(near) < 14);

        int sp = this.entityData.get(SPAWN), pl = this.entityData.get(PULL);
        if (sp > 0) { if (sp == SPAWN_LEN - SPAWN_BIRTH) doBirth(sl); this.entityData.set(SPAWN, sp - 1); return; }
        if (pl > 0) { if (pl == PULL_LEN - PULL_GRAB) doGrab(sl); this.entityData.set(PULL, pl - 1); return; }

        if (grows() && ++growth >= growthThreshold()) { grow(sl); return; }

        if (near == null) return;                                 // 플레이어 없으면 가동 안 함
        if (spawnCd > 0) spawnCd--;
        if (pullCd > 0) pullCd--;
        if (spawnCd <= 0) { this.entityData.set(SPAWN, SPAWN_LEN); spawnCd = 300; }
        else if (pullCd <= 0) { this.entityData.set(PULL, PULL_LEN); pullCd = 200; }
    }

    /** 감염체 내보내기(단계별 구성). */
    private void doBirth(ServerLevel sl) {
        if (sl.getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(16)).size() >= 24) return;
        Player tgt = sl.getNearestPlayer(this, 32);
        List<EntityType<? extends Mob>> types = HordeCompose.rollWave(composeStage(), this.random, spawnCount());
        for (EntityType<? extends Mob> t : types) {
            double a = this.random.nextDouble() * Math.PI * 2, r = 1.5 + this.random.nextDouble() * 2.0;
            int x = Mth.floor(this.getX() + Math.cos(a) * r), z = Mth.floor(this.getZ() + Math.sin(a) * r);
            if (!sl.hasChunkAt(new BlockPos(x, 0, z))) continue;
            int y = sl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            Mob m = t.create(sl);
            if (m == null) continue;
            m.moveTo(x + 0.5, y, z + 0.5, this.random.nextFloat() * 360F, 0);
            m.finalizeSpawn(sl, sl.getCurrentDifficultyAt(m.blockPosition()), MobSpawnType.EVENT, null);
            sl.addFreshEntity(m);
            if (tgt != null) EncroachAi.forceTarget(m, tgt);
        }
    }

    /** 주변 시체(CORPSE)를 끌어당겨 삼키고 성장치를 올린다. 유일한 '공격'. */
    private void doGrab(ServerLevel sl) {
        Vec3 c = this.position().add(0, this.getBbHeight() * 0.4, 0);
        for (Entity e : sl.getEntities(this, this.getBoundingBox().inflate(12), x -> x.getType() == ModEntities.CORPSE.get() && x.isAlive())) {
            Vec3 pull = c.subtract(e.position());
            if (pull.length() < 2.0) { e.discard(); if (grows()) growth += 600; }
            else e.setDeltaMovement(e.getDeltaMovement().scale(0.6).add(pull.normalize().scale(0.35)));
        }
    }

    private void grow(ServerLevel sl) {
        EntityType<? extends MutantEntity> n = nextStage();
        if (n == null) return;
        MutantEntity next = n.create(sl);
        if (next == null) return;
        next.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0);
        sl.addFreshEntity(next);
        this.discard();
    }

    @Override public void addAdditionalSaveData(CompoundTag t) { super.addAdditionalSaveData(t); t.putInt("Growth", growth); }
    @Override public void readAdditionalSaveData(CompoundTag t) { super.readAdditionalSaveData(t); growth = t.getInt("Growth"); }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.idle.startIfStopped(this.tickCount);
            if (this.entityData.get(AGGRO)) this.aggro.startIfStopped(this.tickCount); else this.aggro.stop();
            boolean sp = this.entityData.get(SPAWN) > 0, pu = this.entityData.get(PULL) > 0;
            if (sp && !prevSpawnOn) this.spawnA.start(this.tickCount);
            prevSpawnOn = sp;
            if (pu && !prevPullOn) this.pullA.start(this.tickCount);
            prevPullOn = pu;
            if (this.hurtTime > 0 && prevHurtTime == 0) this.hurt.start(this.tickCount);
            prevHurtTime = this.hurtTime;
            if (this.deathTime == 1) this.death.start(this.tickCount);
        }
    }

    @Override
    protected void tickDeath() {
        this.deathTime++;
        if (this.deathTime >= deathLen() && !this.level().isClientSide() && !this.isRemoved()) {
            this.remove(RemovalReason.KILLED);
            this.level().broadcastEntityEvent(this, (byte) 60);
        }
    }

    protected static AttributeSupplier.Builder base(double hp, double armor) {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, hp).add(Attributes.MOVEMENT_SPEED, 0.0)
                .add(Attributes.ARMOR, armor).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 24.0);
    }
}
