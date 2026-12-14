package com.example.encroach.entity;

import com.example.encroach.sound.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 다 쓰고 던진 빈 인젝터. 주울 수 없는 장식용 엔티티.
 *  - 던져지면 앞뒤로 빙글빙글 돌며 포물선으로 날아감
 *  - 바닥에 닿으면 튕김(속도의 38%) → 튕길 때마다 회전이 줄고 '탁' 소리(세기에 따라 크기·음높이)
 *  - 튕김이 잦아들면 옆으로 눕고, 남은 속도만큼 몸통 축으로 데굴데굴 구르다 멈춤
 *  - 20초 뒤 사라짐, 저장되지 않음
 * 물리는 서버·클라이언트 양쪽에서 같이 돌리고(아이템 엔티티처럼), 회전 표시는 클라이언트에서 계산.
 */
public class SpentInjectorEntity extends Entity {
    private static final EntityDataAccessor<Integer> OWNER = SynchedEntityData.defineId(SpentInjectorEntity.class, EntityDataSerializers.INT);
    public static final int LIFE = 400;

    // 클라이언트 표시용 회전
    public float tumble, tumbleO, roll, rollO, lie, lieO, spin;
    public final float yaw0;
    private int landCd;
    private boolean resting;

    public SpentInjectorEntity(EntityType<? extends SpentInjectorEntity> type, Level level) {
        super(type, level);
        this.yaw0 = this.random.nextFloat() * 360.0F;
        this.spin = 28.0F + this.random.nextFloat() * 14.0F;
    }

    public SpentInjectorEntity(Level level, Player owner, Vec3 at, Vec3 v) {
        this(ModEntities.SPENT_INJECTOR.get(), level);
        this.setPos(at.x, at.y, at.z);
        this.setDeltaMovement(v);
        this.entityData.set(OWNER, owner.getId());
        this.setYRot(owner.getYRot());
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(OWNER, -1); }
    public int ownerId() { return this.entityData.get(OWNER); }

    @Override
    public void tick() {
        super.tick();
        tumbleO = tumble; rollO = roll; lieO = lie;
        if (!this.level().isClientSide && this.tickCount > LIFE) { this.discard(); return; }
        if (landCd > 0) landCd--;

        Vec3 v = this.getDeltaMovement();
        if (!resting) {
            v = v.add(0, -0.045, 0);
            this.move(MoverType.SELF, v);
            Vec3 nv = v.multiply(0.985, 0.985, 0.985);
            if (this.horizontalCollision) nv = new Vec3(-nv.x * 0.35, nv.y, -nv.z * 0.35);              // 벽에 맞고 튕겨 나옴
            if (this.verticalCollision && v.y < 0) {
                double impact = -v.y;
                if (impact > 0.11) {                                                                    // 튕김
                    nv = new Vec3(v.x * 0.62, impact * 0.38, v.z * 0.62);
                    spin *= 0.5F;
                } else nv = new Vec3(v.x * 0.7, 0, v.z * 0.7);                                         // 바닥에 붙음 → 미끄러지며 구름
                if (!this.level().isClientSide && impact > 0.05 && landCd == 0) {
                    float vol = (float) Mth.clamp(impact * 3.2, 0.12, 0.9);
                    this.level().playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.INJECTOR_LAND.get(), SoundSource.PLAYERS,
                            vol, 0.9F + this.random.nextFloat() * 0.25F + (float) (0.2 - impact));
                    landCd = 3;
                }
            } else if (this.verticalCollision && v.y > 0) nv = new Vec3(nv.x, 0, nv.z);
            if (this.onGround()) nv = new Vec3(nv.x * 0.86, nv.y, nv.z * 0.86);
            this.setDeltaMovement(nv);
            if (this.onGround() && nv.horizontalDistanceSqr() < 1.0E-5 && Math.abs(nv.y) < 0.01) { resting = true; this.setDeltaMovement(Vec3.ZERO); }
        } else if (!this.onGround()) resting = false;                                                  // 밑이 꺼지면 다시 떨어짐

        if (this.level().isClientSide) {                                                                // 표시용 회전
            boolean ground = this.onGround() || resting;
            if (!ground) tumble += spin;
            else {
                spin *= 0.6F;
                float target = Math.round((tumble - 90.0F) / 180.0F) * 180.0F + 90.0F;                 // 가장 가까운 '누운' 각도로
                tumble += Mth.clamp(target - tumble, -14.0F, 14.0F) * 0.6F + spin;
                double hv = Math.sqrt(this.getDeltaMovement().horizontalDistanceSqr());
                roll += (float) (hv / 0.055 * Mth.RAD_TO_DEG);                                           // 몸통 축으로 구름 (반지름 ≈ 0.055칸)
            }
            lie += ((ground ? 1.0F : 0.0F) - lie) * 0.35F;
        }
    }

    @Override public boolean shouldBeSaved() { return false; }
    @Override public boolean isPickable() { return false; }
    @Override public boolean isPushable() { return false; }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
}
