package com.example.encroach.entity.infected;

import com.example.encroach.MotherConfig;
import com.example.encroach.block.Infestation;
import com.example.encroach.entity.infected.land.LandInfected;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.UUID;

/**
 * 잠식 종양 — 군체의 어머니가 산란관으로 심는 무릎 높이(0.8칸)의 부푼 살 혹. 꼭대기 꽃봉오리 틈새로 노란빛이 맥동, 뿌리 같은 핏줄이 땅으로 뻗음.
 *  - 반경 9칸을 감염 지대로 바꾸고 유지 (어머니의 이동·재생 조건)
 *  - 2페이즈: 어머니가 종양 사이를 잠행으로 이동 / 4페이즈: 살아 있는 종양 하나당 어머니 초당 회복
 *  - 체력 20, 공격하지 않음. 부수면 터지며 고름 웅덩이(4초). 어머니가 죽거나 사라지면 시들어 사라짐
 */
public class EncroachTumorEntity extends LandInfected {
    public static final int FX_EMERGE = 0;
    private static final DustParticleOptions PUS = new DustParticleOptions(new Vector3f(0.78F, 0.7F, 0.3F), 1.4F);
    private UUID owner;
    private int orphan;
    private boolean withered;

    public EncroachTumorEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.setNoAi(true);
        this.xpReward = 2;
        var h = this.getAttribute(Attributes.MAX_HEALTH);
        if (h != null) { h.setBaseValue(MotherConfig.TUMOR_HEALTH.get()); this.setHealth((float) h.getBaseValue()); }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.MOVEMENT_SPEED, 0.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.ATTACK_DAMAGE, 0.0);
    }

    @Override protected void registerGoals() {}
    @Override public boolean isPushable() { return false; }
    @Override public void push(Entity e) {}
    @Override public void knockback(double s, double x, double z) {}
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override protected int deathTicks() { return 20; }

    public void setOwner(UUID id) { owner = id; }
    public UUID owner() { return owner; }
    public boolean ownedBy(Entity e) { return owner != null && owner.equals(e.getUUID()); }
    /** 어머니가 솟아오르거나 잠겨 들 때 꽃잎이 활짝 */
    public void emerge() { pulse(FX_EMERGE); }
    /** 어머니가 죽음 → 시들어 사라짐 (고름 웅덩이 없이) */
    public void wither() {
        if (!this.isAlive()) return;
        withered = true;
        this.hurt(this.damageSources().genericKill(), Float.MAX_VALUE);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            if (this.isAlive() && this.random.nextInt(8) == 0)
                this.level().addParticle(ParticleTypes.DRIPPING_HONEY, this.getX() + this.random.nextGaussian() * 0.12, this.getY() + 0.85, this.getZ() + this.random.nextGaussian() * 0.12, 0, 0, 0);
            return;
        }
        if (!(this.level() instanceof ServerLevel sl) || !this.isAlive()) return;
        this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
        if (this.tickCount % 10 == 0) {                                                        // 반경 안을 감염 지대로 바꾸고 유지
            int R = MotherConfig.TUMOR_RADIUS.get();
            if (R > 0) for (int k = 0; k < 3; k++) {
                int dx = this.random.nextInt(R * 2 + 1) - R, dz = this.random.nextInt(R * 2 + 1) - R;
                if (dx * dx + dz * dz > R * R) continue;
                BlockPos top = sl.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, this.blockPosition().offset(dx, 0, dz)).below();
                if (Math.abs(top.getY() - this.getBlockY()) > 4) continue;
                if (Infestation.tryConvert(sl, top, this.random) && this.random.nextInt(4) == 0) Infestation.decorate(sl, top.above(), this.random);
            }
        }
        if (this.tickCount % 20 == 0) {                                                        // 어머니가 없으면 시듦
            Entity m = owner == null ? null : sl.getEntity(owner);
            if (m == null || !m.isAlive()) { if (++orphan >= 5) wither(); } else orphan = 0;
        }
        if (this.tickCount % 30 == 0) sl.playSound(null, this.blockPosition(), SoundEvents.SLIME_SQUISH_SMALL, this.getSoundSource(), 0.4F, 0.5F);
    }

    @Override
    public void die(DamageSource src) {
        super.die(src);
        if (!(this.level() instanceof ServerLevel sl)) return;
        if (withered) {
            sl.sendParticles(ParticleTypes.ASH, this.getX(), this.getY() + 0.4, this.getZ(), 20, 0.3, 0.3, 0.3, 0.01);
            return;
        }
        Vec3 c = this.position().add(0, 0.5, 0);                                                // 터지며 고름 웅덩이
        sl.sendParticles(PUS, c.x, c.y, c.z, 40, 0.4, 0.3, 0.4, 0);
        sl.sendParticles(ParticleTypes.ITEM_SLIME, c.x, c.y, c.z, 14, 0.3, 0.2, 0.3, 0.15);
        sl.playSound(null, this.blockPosition(), SoundEvents.SLIME_BLOCK_BREAK, this.getSoundSource(), 1.3F, 0.5F);
        int t = MotherConfig.TUMOR_PUDDLE.get();
        if (t > 0) {
            AreaEffectCloud cloud = new AreaEffectCloud(sl, this.getX(), this.getY(), this.getZ());
            cloud.setRadius(1.6F); cloud.setRadiusPerTick(0); cloud.setWaitTime(0); cloud.setDuration(t);
            cloud.setParticle(PUS);
            cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 40, 0));
            cloud.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 60, 0));
            sl.addFreshEntity(cloud);
        }
    }
    @Override protected boolean shouldDropLoot() { return false; }

    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.SLIME_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.SLIME_DEATH; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (owner != null) tag.putUUID("Owner", owner);
    }
    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) owner = tag.getUUID("Owner");
    }
}
