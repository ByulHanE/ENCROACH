package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import com.example.encroach.sound.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * 비가 올 때 들리는 빗소리 앰비언스 루프 (클라이언트 전용).
 * 소리 파일: assets/encroach/sounds/ambient/rain.ogg · 등록: ModSounds.RAIN_AMBIENT
 * 비 세기(getRainLevel)에 따라 음량이 부드럽게 들고나며, 지붕 아래에서는 작게 들린다.
 * 바닐라 빗소리는 그대로 두고 그 위에 겹친다.
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class RainAmbience {
    private RainAmbience() {}

    private static RainLoop current;

    @SubscribeEvent
    public static void clientTick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) { current = null; return; }
        boolean want = mc.level.getRainLevel(1.0F) > 0.02F && mc.level.dimensionType().hasSkyLight();
        if (want) {
            if (current == null || current.isStopped()) {
                current = new RainLoop();
                mc.getSoundManager().play(current);
            }
        } else if (current != null && current.isStopped()) {
            current = null;
        }
    }

    /** 비가 오는 동안만 도는 루프. 비가 그치면 스스로 멈춘다. */
    static final class RainLoop extends AbstractTickableSoundInstance {
        RainLoop() {
            super(ModSounds.RAIN_AMBIENT.get(), SoundSource.WEATHER, SoundInstance.createUnseededRandom());
            this.looping = true;
            this.delay = 0;
            this.volume = 0.0F;
            this.pitch = 1.0F;
            this.relative = true;                           // 플레이어 기준 — 비지향성
            this.attenuation = SoundInstance.Attenuation.NONE;
            this.x = 0.0D;
            this.y = 0.0D;
            this.z = 0.0D;
        }

        @Override
        public void tick() {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null) { stop(); return; }
            float rain = mc.level.getRainLevel(1.0F);
            if (rain <= 0.02F || !mc.level.dimensionType().hasSkyLight()) { stop(); return; }
            boolean sky = mc.level.canSeeSky(mc.player.blockPosition());
            float target = rain * (sky ? 0.9F : 0.4F);      // 트인 하늘이면 크게, 지붕 아래면 작게
            this.volume = Mth.lerp(0.06F, this.volume, target);
        }
    }
}
