package com.example.encroach.impact;

import com.example.encroach.network.ImpactPayloads;
import com.tacz.guns.api.event.server.AmmoHitBlockEvent;
import com.tacz.guns.entity.EntityKineticBullet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/** 서버: TaCZ 총알이 블록에 맞으면 근처(64칸) 플레이어에게 알림 → 클라가 재질별 피탄 입자 · 소리 (요구 #245) */
public final class BulletImpact {
    private BulletImpact() {}
    public static void onHit(AmmoHitBlockEvent e) {
        if (!(e.getLevel() instanceof ServerLevel sl)) return;
        BlockHitResult r = e.getHitResult();
        Vec3 p = r.getLocation();
        EntityKineticBullet b = e.getAmmo();
        CompoundTag t = new CompoundTag();
        t.putDouble("x", p.x); t.putDouble("y", p.y); t.putDouble("z", p.z);
        t.putByte("face", (byte) r.getDirection().get3DDataValue());
        t.putInt("state", Block.getId(e.getState()));
        if (b != null) {
            if (b.getAmmoId() != null) t.putString("ammo", b.getAmmoId().toString());
            if (b.getGunId() != null) t.putString("gun", b.getGunId().toString());
        }
        PacketDistributor.sendToPlayersNear(sl, null, p.x, p.y, p.z, 64, new ImpactPayloads.Hit(t));
    }
}
