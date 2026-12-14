package com.example.encroach.entity.npc;

import com.example.encroach.entity.ModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 보스 '비다'의 시체 (12/13 사용자: 쓰러진 모습 · 그 위치 그대로 시체를 남김).
 *  - 쓰러짐 동작(GANG_VIDA_FALL)이 끝나는 순간 그 자리 · 그 방향에 생기고, 렌더러(VidaCorpseRenderer)가 쓰러짐 마지막 자세 그대로 그림
 *    (원본 스킨 · 헬멧 B · 손에 쥐고 있던 RPK-16 까지) — 바닐라처럼 옆으로 넘어가거나 연기로 사라지지 않음
 *  - 10분 뒤 사라짐 · 아무것도 안 떨굼 (NPC 규칙) · 줍기 · 부수기 없음 · 감염체 재탄생 · 탐식자 먹이 대상 아님 (감염 시체 CorpseEntity 와 따로)
 *  - 저장 · 불러오기 해도 남음 (남은 시간 · 총 · 방향)
 */
public class VidaCorpseEntity extends Entity {
    private static final EntityDataAccessor<ItemStack> GUN = SynchedEntityData.defineId(VidaCorpseEntity.class, EntityDataSerializers.ITEM_STACK);
    public static final int LIFE = 12000;                         // 10분
    private int life;
    /** 클라이언트 렌더러가 쓰는 '쓰러진 비다' 모형 (서버에선 null) */
    public PmcEntity clientDummy;

    public VidaCorpseEntity(EntityType<? extends VidaCorpseEntity> type, Level level) { super(type, level); }

    /** 쓰러진 비다 자리에 시체를 남김 */
    public static void spawnFrom(ServerLevel sl, PmcEntity dead) {
        VidaCorpseEntity c = ModEntities.VIDA_CORPSE.get().create(sl);
        if (c == null) return;
        ItemStack g = dead.getMainHandItem();
        c.entityData.set(GUN, g.isEmpty() ? ItemStack.EMPTY : g.copy());
        c.moveTo(dead.getX(), dead.getY(), dead.getZ(), dead.yBodyRot, 0.0F);
        sl.addFreshEntity(c);
    }

    public ItemStack gun() { return this.entityData.get(GUN); }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(GUN, ItemStack.EMPTY); }

    @Override public void tick() {
        super.tick();
        if (!this.onGround() || this.getDeltaMovement().lengthSqr() > 1.0E-6) {        // 발밑이 꺼지면 떨어짐 (바닥에 붙어 있음)
            this.setDeltaMovement(this.getDeltaMovement().add(0, -0.04, 0).multiply(0.98, 0.98, 0.98));
            this.move(MoverType.SELF, this.getDeltaMovement());
            if (this.onGround()) this.setDeltaMovement(Vec3.ZERO);
        }
        if (!this.level().isClientSide && ++life >= LIFE) this.discard();
    }

    @Override public boolean isPickable() { return false; }
    @Override public boolean isPushable() { return false; }
    @Override public boolean hurt(DamageSource s, float a) { return false; }
    @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 128 * 128; }

    @Override protected void readAdditionalSaveData(CompoundTag t) {
        life = t.getInt("Life");
        if (t.contains("Gun", Tag.TAG_COMPOUND)) this.entityData.set(GUN, ItemStack.parseOptional(this.registryAccess(), t.getCompound("Gun")));
    }
    @Override protected void addAdditionalSaveData(CompoundTag t) {
        t.putInt("Life", life);
        ItemStack g = gun();
        if (!g.isEmpty()) t.put("Gun", g.save(this.registryAccess()));
    }
}
