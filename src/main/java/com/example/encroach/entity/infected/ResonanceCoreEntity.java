package com.example.encroach.entity.infected;

import com.example.encroach.entity.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * 심연의 공명체 — 광폭화 파훼용 상호작용 오브젝트.
 * 심연의 장로가 광폭화하면 둘레 12~16칸 물속에 3개가 떠오름 (희미하게 빛나는 뼈 껍질 속의 푸른 핵).
 *  - 우클릭하면 그 플레이어가 공명을 시작: 2초(40틱) 동안 공명체 4칸 안에 머물러야 함. 멀어지거나 죽으면 처음부터
 *  - 다 차면 활성화(위로 빛 기둥). 3개가 모두 활성화되면 장로에게 공명 파동이 꽂혀 광폭화가 깨짐 → 장로 5초 기절
 *  - 부서지지 않음(공격 무시). 광폭화가 끝나면 사라짐
 */
public class ResonanceCoreEntity extends Entity {
    public static final int IDLE = 0, CHARGING = 1, ACTIVE = 2, CHARGE_TICKS = 40;
    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(ResonanceCoreEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CHARGE = SynchedEntityData.defineId(ResonanceCoreEntity.class, EntityDataSerializers.INT);
    private UUID charger;

    public ResonanceCoreEntity(EntityType<? extends ResonanceCoreEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public static ResonanceCoreEntity spawn(ServerLevel level, Vec3 pos) {
        ResonanceCoreEntity c = new ResonanceCoreEntity(ModEntities.RESONANCE_CORE.get(), level);
        c.setPos(pos.x, pos.y, pos.z);
        level.addFreshEntity(c);
        level.sendParticles(ParticleTypes.END_ROD, pos.x, pos.y + 0.5, pos.z, 30, 0.4, 0.6, 0.4, 0.05);
        level.playSound(null, c.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 1.5F, 0.6F);
        return c;
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(STATE, IDLE); b.define(CHARGE, 0); }

    public int state() { return this.entityData.get(STATE); }
    public int charge() { return this.entityData.get(CHARGE); }
    public boolean active() { return state() == ACTIVE; }

    @Override
    public InteractionResult interact(Player p, InteractionHand hand) {
        if (state() != IDLE) return InteractionResult.PASS;
        if (!this.level().isClientSide) {
            charger = p.getUUID();
            this.entityData.set(STATE, CHARGING);
            this.entityData.set(CHARGE, 0);
            p.displayClientMessage(Component.translatable("boss.encroach.core_charging"), true);
            this.playSound(SoundEvents.BEACON_AMBIENT, 1.5F, 0.8F);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    @Override
    public void tick() {
        super.tick();
        this.setDeltaMovement(Vec3.ZERO);
        if (this.level().isClientSide) {
            int s = state();
            if (s == IDLE && this.random.nextInt(4) == 0)
                this.level().addParticle(ParticleTypes.BUBBLE, this.getRandomX(0.6), this.getY() + 0.5, this.getRandomZ(0.6), 0, 0.05, 0);
            if (s == CHARGING) {
                double a = this.tickCount * 0.4, r = 1.6 - charge() / (double) CHARGE_TICKS;
                this.level().addParticle(ParticleTypes.ELECTRIC_SPARK, this.getX() + Math.cos(a) * r, this.getY() + 0.5, this.getZ() + Math.sin(a) * r, 0, 0, 0);
            }
            if (s == ACTIVE && this.tickCount % 2 == 0)
                for (int i = 0; i < 4; i++) this.level().addParticle(ParticleTypes.END_ROD, this.getX(), this.getY() + 1 + i * 1.5, this.getZ(), 0, 0.15, 0);
            return;
        }
        if (state() == CHARGING) {
            Player p = charger == null ? null : this.level().getPlayerByUUID(charger);
            if (p == null || !p.isAlive() || p.distanceToSqr(this) > 4 * 4) {             // 멀어지면 처음부터
                this.entityData.set(STATE, IDLE);
                this.entityData.set(CHARGE, 0);
                if (p != null) p.displayClientMessage(Component.translatable("boss.encroach.core_lost"), true);
                return;
            }
            int c = charge() + 1;
            this.entityData.set(CHARGE, c);
            if (c % 10 == 0) this.playSound(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.5F, 0.5F + c / (float) CHARGE_TICKS);
            if (c >= CHARGE_TICKS) {
                this.entityData.set(STATE, ACTIVE);
                this.playSound(SoundEvents.BEACON_POWER_SELECT, 2.0F, 1.2F);
                ((ServerLevel) this.level()).sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.5, this.getZ(), 40, 0.5, 1.5, 0.5, 0.1);
            }
        }
        if (this.tickCount > 1200) this.discard();                                      // 안전장치 (광폭화 최대 30초)
    }

    @Override public boolean hurt(DamageSource src, float amount) { return false; }
    @Override public boolean isPickable() { return true; }
    @Override public boolean isPushable() { return false; }
    @Override public boolean isNoGravity() { return true; }
    @Override protected void readAdditionalSaveData(CompoundTag tag) { this.discard(); }     // 저장했다 불러오면 사라짐
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
}
