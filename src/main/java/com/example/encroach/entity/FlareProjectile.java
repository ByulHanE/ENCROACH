package com.example.encroach.entity;

import com.example.encroach.horde.HordeManager;
import com.example.encroach.item.ModItems;
import com.example.encroach.supply.Supply;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * 신호 플레어 발사체 — 바라보는 방향에서 조금 위로 쏘아 올라가 붉게 타며 날아가고, 아주 천천히 떨어진다.
 * 블록에 닿으면 그 자리에 빛나는 플레어(광원 · 붉은 연막, 보급 플레어 블록 재사용)를 남기고 감염체를 끌어모은다.
 * 공중에서는 지향성 없이 붉은 입자·불똥·신호 연기를 뿜고, 타는 소리를 낸다.
 */
public class FlareProjectile extends ThrowableItemProjectile {
    static final Vector3f RED = new Vector3f(1F, 0.15F, 0.1F);

    public FlareProjectile(EntityType<? extends FlareProjectile> type, Level level) { super(type, level); }
    public FlareProjectile(Level level, LivingEntity owner) { super(ModEntities.FLARE_PROJECTILE.get(), owner, level); }

    @Override protected Item getDefaultItem() { return ModItems.HORDE_FLARE.get(); }
    @Override protected double getDefaultGravity() { return 0.006D; }                 // 아주 천천히 뜨고 내림
    @Override protected boolean canHitEntity(Entity e) { return false; }              // 몹은 통과 — 블록에만 착지

    @Override public void tick() {
        super.tick();
        // 낙하산식: 내려갈 때 아주 천천히
        Vec3 v = this.getDeltaMovement();
        if (v.y < -0.1D) { this.setDeltaMovement(v.x * 0.98D, -0.1D, v.z * 0.98D); this.hasImpulse = true; }

        Level l = this.level();
        double x = this.getX(), y = this.getY(), z = this.getZ();
        if (l.isClientSide) {
            for (int i = 0; i < 2; i++)
                l.addParticle(new DustParticleOptions(RED, 2.2F), x, y, z,
                        (this.random.nextDouble() - .5) * .05, (this.random.nextDouble() - .5) * .05, (this.random.nextDouble() - .5) * .05);
            l.addParticle(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, x, y + .1, z, 0, .02, 0);
            if (this.random.nextInt(2) == 0) l.addParticle(ParticleTypes.FLAME, x, y, z, 0, 0, 0);
            if (this.random.nextInt(6) == 0) l.addParticle(ParticleTypes.LAVA, x, y, z, 0, 0, 0);
        } else {
            if ((this.tickCount % 5) == 0)                                           // 날아갈 때 타는 소리
                l.playSound(null, x, y, z, SoundEvents.FIRE_AMBIENT, SoundSource.PLAYERS, 0.8F, 1.6F + this.random.nextFloat() * 0.2F);
            if (this.tickCount > 600) this.discard();                               // 안전장치 (30초)
        }
    }

    @Override protected void onHitBlock(BlockHitResult r) {
        super.onHitBlock(r);
        land(r.getBlockPos().relative(r.getDirection()));
    }

    private void land(BlockPos pos) {
        if (!(this.level() instanceof ServerLevel sl) || this.isRemoved()) return;
        BlockState cur = sl.getBlockState(pos);
        if (cur.canBeReplaced())                                                     // 빈 자리에만 빛나는 플레어를 남김
            sl.setBlockAndUpdate(pos, Supply.FLARE.get().defaultBlockState());
        double cx = pos.getX() + .5, cy = pos.getY() + .4, cz = pos.getZ() + .5;
        sl.sendParticles(ParticleTypes.LAVA, cx, cy, cz, 14, .3, .2, .3, 0);
        sl.sendParticles(new DustParticleOptions(RED, 3F), cx, cy + .2, cz, 40, .5, .6, .5, 0);
        sl.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.2F, 0.7F);
        if (this.getOwner() instanceof ServerPlayer sp) HordeManager.playerHorde(sl, sp);   // 불빛에 감염체가 몰려듦
        this.discard();
    }
}
