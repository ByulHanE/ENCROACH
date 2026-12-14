package com.example.encroach.smoke;

import com.example.encroach.SmokeConfig;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.sound.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 튕겨 버린 꽁초: 포물선으로 날며 빙글빙글 → 땅에 '톡' 닿아 한두 번 튀고 구르다 멈춤 → 잠시 연기 → 얼마 뒤 사라짐.
 * 서버 · 클라가 같은 물리(처음 속도는 생성 패킷)로 움직이고, 회전 · 연기는 클라에서만 그림.
 */
public class CigaretteButtEntity extends Entity {
    public float spin, spinO, spinSpeed;      // 굴러가는 회전 (도)
    public float yawR;                        // 누운 방향
    public int landedAt = -1;

    public CigaretteButtEntity(EntityType<? extends CigaretteButtEntity> t, Level l) { super(t, l); this.noCulling = false; }
    public CigaretteButtEntity(Level l, Vec3 pos, Vec3 vel) {
        this(ModEntities.CIGARETTE_BUTT.get(), l);
        this.setPos(pos);
        this.setDeltaMovement(vel);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {}
    @Override protected void readAdditionalSaveData(CompoundTag t) { this.tickCount = t.getInt("Age"); this.landedAt = t.getInt("Landed"); }
    @Override protected void addAdditionalSaveData(CompoundTag t) { t.putInt("Age", this.tickCount); t.putInt("Landed", this.landedAt); }
    @Override public boolean isPickable() { return false; }
    @Override public boolean isPushable() { return false; }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount == 1) {
            Vec3 v = this.getDeltaMovement();
            this.yawR = (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG);
            this.spinSpeed = 38 + this.random.nextFloat() * 20;
        }
        this.spinO = this.spin;
        Vec3 v = this.getDeltaMovement().add(0, -0.04, 0);
        boolean was = this.onGround();
        this.setDeltaMovement(v);
        this.move(MoverType.SELF, v);
        Vec3 after = this.getDeltaMovement();
        if (this.onGround()) {
            if (!was && v.y < -0.08) {                                            // 톡 튀어 오름
                after = new Vec3(after.x * 0.55, -v.y * 0.35, after.z * 0.55);
                if (landedAt < 0) {
                    landedAt = this.tickCount;
                    this.level().playSound(null, getX(), getY(), getZ(), ModSounds.SMOKE.get("land").get(), SoundSource.PLAYERS, 0.5F, 0.9F + random.nextFloat() * 0.2F);
                    if (this.level().isClientSide) for (int i = 0; i < 4; i++)
                        this.level().addParticle(ParticleTypes.ASH, getX(), getY() + 0.03, getZ(), 0, 0, 0);
                }
            } else after = new Vec3(after.x * 0.6, 0, after.z * 0.6);              // 구르다 멈춤
            this.spinSpeed *= 0.7F;
        } else after = after.scale(0.98);
        this.setDeltaMovement(after);
        this.spin += this.spinSpeed;
        if (this.onGround() && Math.abs(this.spinSpeed) < 2) {                 // 멈추면 옆으로 누운 각도로 맞춤
            this.spinSpeed = 0;
            this.spin = Math.round(this.spin / 180F) * 180F; this.spinO = this.spin;
        }
        if (this.level().isClientSide) {
            int smolder = SmokeConfig.SMOLDER_TICKS.get();
            int lifeSmoke = landedAt < 0 ? 0 : this.tickCount - landedAt;
            if (landedAt < 0 ? this.tickCount % 2 == 0 : lifeSmoke < smolder && this.random.nextInt(1 + lifeSmoke / 15) == 0 && this.tickCount % 3 == 0)
                this.level().addParticle(ParticleTypes.WHITE_SMOKE, getX(), getY() + 0.04, getZ(), 0, 0.012, 0);
        } else if (this.tickCount > SmokeConfig.LIFE_TICKS.get()) this.discard();
    }

    /** 0~1: 불씨가 아직 빨간지 (렌더러가 끝을 밝게) */
    public float ember() {
        if (landedAt < 0) return 1;
        return Mth.clamp(1 - (this.tickCount - landedAt) / (float) Math.max(1, SmokeConfig.SMOLDER_TICKS.get()), 0, 1);
    }
}
