package com.example.encroach.compat.create.electric;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 페달 자전거 안장 (12/10 · 69) — 보이지 않는 탈것. 페달 발전기를 우클릭하면 생겨서 플레이어가 앉고, 내리면 사라짐.
 *  서버: 탄 사람이 W(앞으로 = zza > 0)를 누르는 동안 DeviceBE.pedalTick → 발전 · 지구력. 결과를 PEDALING 으로 모두에게 알림.
 *  클라: PEDALING 이면 크랭크 각도(crank)를 돌림 → 페달(ElecClient) · 다리 동작(client.PedalAnim)이 같은 각도를 씀.
 *  자리: 안장 위 엉덩이가 오도록 (모델 안장 윗면 13.2px · 플레이어 엉덩이 높이 12px × 0.9375).
 */
public class PedalSeat extends Entity {
    private static final EntityDataAccessor<Boolean> PEDALING = SynchedEntityData.defineId(PedalSeat.class, EntityDataSerializers.BOOLEAN);
    /** 안장 · 크랭크 (모델 px, 북쪽 = 앞 = 손잡이) — client.PedalAnim · ElecClient 와 같은 값 */
    public static final float SEAT_Y = 13.2F, SEAT_Z = 10.8F, CRANK_Y = 5F, CRANK_Z = 7F, CRANK_R = 2.6F, GRIP_Y = 17F, GRIP_Z = 2.7F, GRIP_X = 5.6F;
    /** 플레이어 모델 크기 (PlayerRenderer.scale) */
    public static final float SCALE = 0.9375F;
    /** 크랭크 속도 (라디안/틱, 약 1초에 1바퀴) */
    public static final float SPEED = 0.34F;

    BlockPos bike;
    public float crank, crankO;

    public PedalSeat(EntityType<?> t, Level l) { super(t, l); noPhysics = true; }

    /** 자전거 자리에 맞춰 놓음 */
    public void setup(BlockPos p, Direction facing) {
        bike = p.immutable();
        double[] o = offset(facing, 8, SEAT_Z);
        setPos(p.getX() + 0.5 + o[0], p.getY() + (SEAT_Y - 12F * SCALE) / 16.0, p.getZ() + 0.5 + o[1]);
        setYRot(facing.toYRot()); yRotO = getYRot();
    }
    /** 모델 px(북쪽 기준) → 블록 가운데 기준 세계 오프셋(블록) — 블록 상태 회전과 같음 */
    public static double[] offset(Direction facing, double mx, double mz) {
        double th = Math.toRadians(180 - facing.toYRot()), x = (mx - 8) / 16.0, z = (mz - 8) / 16.0;
        return new double[]{x * Math.cos(th) + z * Math.sin(th), -x * Math.sin(th) + z * Math.cos(th)};
    }

    public boolean pedaling() { return entityData.get(PEDALING); }
    public BlockPos bike() { return bike; }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(PEDALING, false); }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            crankO = crank;
            if (pedaling()) crank += SPEED;
            return;
        }
        if (bike == null || !(level().getBlockEntity(bike) instanceof DeviceBE be) || be.kind != DeviceBlock.Kind.PEDAL_GEN || getPassengers().isEmpty()) {
            ejectPassengers(); discard(); return;
        }
        boolean ped = getFirstPassenger() instanceof Player p && p.zza > 0.1F && be.pedalTick(p);
        if (ped != pedaling()) entityData.set(PEDALING, ped);
    }

    // ---------------------------------------------------------------- 탄 사람
    @Override protected boolean canAddPassenger(Entity e) { return getPassengers().isEmpty(); }
    @Override
    protected void positionRider(Entity e, MoveFunction f) {
        if (!hasPassenger(e)) return;
        f.accept(e, getX(), getY(), getZ());
        clamp(e);
    }
    @Override public void onPassengerTurned(Entity e) { clamp(e); }
    /** 몸은 자전거 방향으로 고정 · 고개만 좌우 100도까지 */
    private void clamp(Entity e) {
        if (e instanceof LivingEntity le) { le.setYBodyRot(getYRot()); le.yBodyRotO = getYRot(); }
        float f = Mth.wrapDegrees(e.getYRot() - getYRot()), g = Mth.clamp(f, -100.0F, 100.0F);
        e.yRotO += g - f; e.setYRot(e.getYRot() + g - f); e.setYHeadRot(e.getYRot());
    }
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity e) {
        if (bike != null) {
            Direction f = Direction.fromYRot(getYRot());
            for (Direction d : new Direction[]{f.getClockWise(), f.getCounterClockWise(), f.getOpposite(), f}) {
                Vec3 v = DismountHelper.findSafeDismountLocation(e.getType(), level(), bike.relative(d), true);
                if (v != null) return v;
            }
        }
        return super.getDismountLocationForPassenger(e);
    }

    // ---------------------------------------------------------------- 그 밖
    @Override public boolean isPickable() { return false; }
    @Override public boolean shouldBeSaved() { return false; }                 // 저장 안 함 (다시 들어오면 새로 앉음)
    @Override protected void readAdditionalSaveData(CompoundTag t) { NbtUtils.readBlockPos(t, "bike").ifPresent(p -> bike = p); }
    @Override protected void addAdditionalSaveData(CompoundTag t) { if (bike != null) t.put("bike", NbtUtils.writeBlockPos(bike)); }
}
