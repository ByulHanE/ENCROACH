package com.example.encroach.client.sound;

import com.example.encroach.entity.prop.TowTruckEntity;
import com.example.encroach.sound.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

import java.util.Map;
import java.util.WeakHashMap;

/** 녹슨 바퀴 견인차 엔진 공회전 (클라이언트, 12/12): 차마다 되풀이 소리 하나 — 차를 따라다니고 32칸 밖이면 끄고, 들어오면 다시 켬. 들리는 거리 24칸 (sounds.json) */
public final class TruckSounds {
    private TruckSounds() {}
    private static final Map<TowTruckEntity, Idle> PLAYING = new WeakHashMap<>();

    public static void tick(TowTruckEntity e) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || e.tickCount % 10 != 0) return;
        Idle cur = PLAYING.get(e);
        boolean near = mc.player.distanceToSqr(e) < 32 * 32;
        if (near && (cur == null || cur.isStopped() || !mc.getSoundManager().isActive(cur))) {
            Idle s = new Idle(e);
            PLAYING.put(e, s);
            mc.getSoundManager().play(s);
        }
    }

    static final class Idle extends AbstractTickableSoundInstance {
        final TowTruckEntity truck;
        Idle(TowTruckEntity t) {
            super(ModSounds.TRUCK_IDLE.get(), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
            this.truck = t; this.looping = true; this.delay = 0; this.volume = 0.9F; this.pitch = 0.96F + (t.getId() % 7) * 0.012F;
            this.attenuation = SoundInstance.Attenuation.LINEAR;
            this.x = t.getX(); this.y = t.getY() + 1.0; this.z = t.getZ();
        }
        @Override public void tick() {
            var mc = Minecraft.getInstance();
            if (truck.isRemoved() || mc.player == null || mc.player.distanceToSqr(truck) > 34 * 34) { this.stop(); return; }
            this.x = truck.getX(); this.y = truck.getY() + 1.0; this.z = truck.getZ();
            this.pitch = Mth.lerp(0.02F, this.pitch, 0.96F + (truck.getId() % 7) * 0.012F);
        }
    }
}
