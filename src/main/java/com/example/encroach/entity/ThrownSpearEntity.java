package com.example.encroach.entity;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 던진 나무 창 (요구 #305) — 근접무기 나무 창(lrtactical:melee + MeleeWeaponId encroach_gun:wood_spear)을
 * 오른쪽 누르고 있다 놓으면 이 엔티티가 됨. 삼지창처럼 날아가 박히고, 맞으면 피해 9(설정), 땅 · 몸에서 다시 주워 옴(같은 아이템 그대로).
 */
public class ThrownSpearEntity extends AbstractArrow {
    public static final String SPEAR_ID = "encroach_gun:wood_spear";
    private static final EntityDataAccessor<ItemStack> ITEM = SynchedEntityData.defineId(ThrownSpearEntity.class, EntityDataSerializers.ITEM_STACK);
    private boolean dealtDamage;

    public ThrownSpearEntity(EntityType<? extends ThrownSpearEntity> type, Level level) { super(type, level); }

    public ThrownSpearEntity(Level level, LivingEntity owner, ItemStack stack) {
        super(ModEntities.THROWN_SPEAR.get(), owner, level, stack.copyWithCount(1), null);
        this.entityData.set(ITEM, stack.copyWithCount(1));
    }

    /** 손에 든 것이 나무 창인가 */
    public static boolean isSpear(ItemStack s) {
        if (s.isEmpty() || !"lrtactical:melee".equals(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).toString())) return false;
        CustomData cd = s.get(DataComponents.CUSTOM_DATA);
        return cd != null && SPEAR_ID.equals(cd.copyTag().getString("MeleeWeaponId"));
    }

    /** 서버: 플레이어가 창을 던짐 (charge = 누른 틱, 10틱 이상만) */
    public static void throwFrom(ServerPlayer p, int charge) {
        ItemStack hand = p.getMainHandItem();
        if (!isSpear(hand) || charge < 10 || p.isSpectator()) return;
        float power = Math.min(1.0F, charge / 20.0F);
        ThrownSpearEntity e = new ThrownSpearEntity(p.level(), p, hand);
        e.shootFromRotation(p, p.getXRot(), p.getYRot(), 0.0F, 1.6F + 1.0F * power, 1.0F);
        e.damage = 5.0 + 4.0 * power;
        if (p.getAbilities().instabuild) e.pickup = Pickup.CREATIVE_ONLY;
        p.level().addFreshEntity(e);
        p.level().playSound(null, p, SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 0.9F, 0.75F);
        if (!p.getAbilities().instabuild) p.getInventory().removeItem(hand);
    }
    private double damage = 9.0;
    /** 굶주린 송곳니가 던지는 창 (12/12): 피해를 정해 줌 */
    public void setDamage(double d) { this.damage = d; }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(ITEM, ItemStack.EMPTY); }
    public ItemStack getItem() { return this.entityData.get(ITEM); }

    @Override protected ItemStack getDefaultPickupItem() { return ItemStack.EMPTY; }

    @Override
    protected EntityHitResult findHitEntity(Vec3 a, Vec3 b) { return this.dealtDamage ? null : super.findHitEntity(a, b); }

    @Override
    protected void onHitEntity(EntityHitResult r) {
        Entity target = r.getEntity();
        Entity owner = this.getOwner();
        DamageSource src = this.damageSources().thrown(this, owner == null ? this : owner);
        this.dealtDamage = true;
        if (target.hurt(src, (float) this.damage) && target instanceof LivingEntity le) {
            Vec3 v = this.getDeltaMovement().multiply(1, 0, 1).normalize();
            le.knockback(0.35, -v.x, -v.z);
        }
        this.setDeltaMovement(this.getDeltaMovement().multiply(-0.01, -0.1, -0.01));
        this.playSound(SoundEvents.TRIDENT_HIT, 1.0F, 0.8F);
    }

    @Override protected SoundEvent getDefaultHitGroundSoundEvent() { return SoundEvents.TRIDENT_HIT_GROUND; }

    @Override
    protected boolean tryPickup(Player p) {
        return super.tryPickup(p) || this.isNoPhysics() && this.ownedBy(p) && p.getInventory().add(this.getPickupItem());
    }

    @Override public void tickDespawn() { if (this.pickup != Pickup.ALLOWED) super.tickDespawn(); }

    @Override
    public void addAdditionalSaveData(CompoundTag t) { super.addAdditionalSaveData(t); t.putBoolean("DealtDamage", this.dealtDamage); }
    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t); this.dealtDamage = t.getBoolean("DealtDamage");
        this.entityData.set(ITEM, this.getPickupItemStackOrigin().copy());
    }
}
