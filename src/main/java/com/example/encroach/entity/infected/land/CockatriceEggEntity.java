package com.example.encroach.entity.infected.land;

import com.example.encroach.CockatriceConfig;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.entity.infected.BroodMaggotEntity;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 코카트리스 감염 알: 땅 위 작은 엔티티(한 대에 깨짐). EGG_HATCH 초 뒤 알구더기(brood_maggot)로 부화.
 * 묻힌 알은 거의 안 보이고 4칸 안에서 꿈틀거림만 보임(렌더러). 옆(1.5칸)에 일반 닭이 BROOD 초 있으면 그 닭이 코카트리스로 변함.
 * 깨지면 8칸 안 코카트리스가 광란.
 */
public class CockatriceEggEntity extends Entity {
    private static final EntityDataAccessor<Boolean> BURIED = SynchedEntityData.defineId(CockatriceEggEntity.class, EntityDataSerializers.BOOLEAN);
    private int age;
    private final Map<UUID, Integer> brood = new HashMap<>();

    public CockatriceEggEntity(EntityType<? extends CockatriceEggEntity> type, Level level) { super(type, level); }

    public static CockatriceEggEntity lay(ServerLevel sl, Vec3 at, LivingEntity mother) {
        CockatriceEggEntity e = new CockatriceEggEntity(ModEntities.COCKATRICE_EGG.get(), sl);
        e.moveTo(at.x, at.y, at.z, sl.random.nextFloat() * 360F, 0);
        sl.addFreshEntity(e);
        sl.playSound(null, at.x, at.y, at.z, SoundEvents.CHICKEN_EGG, SoundSource.HOSTILE, 0.8F, 0.5F);
        return e;
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(BURIED, false); }
    public boolean isBuried() { return this.entityData.get(BURIED); }
    public void setBuried(boolean b) { this.entityData.set(BURIED, b); }
    public int age() { return age; }

    @Override public boolean isPickable() { return !this.isRemoved(); }
    @Override public boolean isAttackable() { return true; }
    @Override public boolean canBeCollidedWith() { return false; }

    @Override
    public void tick() {
        super.tick();
        age++;
        if (!this.isNoGravity()) this.setDeltaMovement(this.getDeltaMovement().add(0, -0.04, 0));
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.5, 0.98, 0.5));
        if (this.onGround()) this.setDeltaMovement(this.getDeltaMovement().multiply(0.5, -0.5, 0.5));
        if (!(this.level() instanceof ServerLevel sl)) return;
        if (age >= CockatriceConfig.EGG_HATCH.get() * 20) { hatch(sl); return; }
        if (age % 20 == 0) tickBrood(sl);
    }

    private void hatch(ServerLevel sl) {
        BroodMaggotEntity m = ModEntities.BROOD_MAGGOT.get().create(sl);
        if (m != null) {
            m.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0);
            m.finalizeSpawn(sl, sl.getCurrentDifficultyAt(this.blockPosition()), MobSpawnType.BREEDING, null);
            sl.addFreshEntity(m);
        }
        crack(sl);
    }

    /** 일반 닭이 옆에서 품으면 코카트리스로 변함 */
    private void tickBrood(ServerLevel sl) {
        int need = CockatriceConfig.BROOD.get();
        var near = sl.getEntitiesOfClass(Chicken.class, this.getBoundingBox().inflate(1.5), c -> c.isAlive() && !c.isBaby());
        brood.keySet().removeIf(id -> near.stream().noneMatch(c -> c.getUUID().equals(id)));
        for (Chicken c : near) {
            int s = brood.merge(c.getUUID(), 1, Integer::sum);
            if (s % 5 == 0) sl.sendParticles(ParticleTypes.CRIMSON_SPORE, c.getX(), c.getY() + 0.4, c.getZ(), 6, 0.2, 0.2, 0.2, 0);
            if (s >= need) {
                brood.remove(c.getUUID());
                InfectedChickenEntity n = c.convertTo(ModEntities.INFECTED_CHICKEN.get(), false);
                if (n != null) sl.playSound(null, n.blockPosition(), SoundEvents.ZOMBIE_VILLAGER_CURE, SoundSource.HOSTILE, 0.8F, 1.4F);
            }
        }
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (this.isInvulnerableTo(src) || this.isRemoved()) return false;
        if (this.level() instanceof ServerLevel sl) {
            InfectedChickenEntity.nestAttacked(sl, this.position(), src.getEntity() instanceof LivingEntity le ? le : null);
            crack(sl);
        }
        return true;
    }
    private void crack(ServerLevel sl) {
        sl.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.EGG)), this.getX(), this.getY() + 0.1, this.getZ(), 10, 0.1, 0.1, 0.1, 0.06);
        sl.sendParticles(ParticleTypes.CRIMSON_SPORE, this.getX(), this.getY() + 0.1, this.getZ(), 8, 0.15, 0.1, 0.15, 0);
        sl.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.TURTLE_EGG_CRACK, SoundSource.HOSTILE, 0.9F, 1.1F);
        this.discard();
    }

    @Override protected void readAdditionalSaveData(CompoundTag t) { age = t.getInt("Age"); setBuried(t.getBoolean("Buried")); }
    @Override protected void addAdditionalSaveData(CompoundTag t) { t.putInt("Age", age); t.putBoolean("Buried", isBuried()); }
}
