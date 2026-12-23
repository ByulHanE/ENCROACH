package com.example.encroach.voice.client;

import com.example.encroach.voice.core.VoicePack;
import com.mojang.logging.LogUtils;
import net.minecraft.Util;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.concurrent.CompletableFuture;

/**
 * 외부 팩 파일 하나를 엔티티 위치에서 재생(엔티티를 따라감). 리소스팩 · sounds.json 없이 파일을 바로 스트리밍.
 * resolve 에서 소리 정보를 직접 만들고, NeoForge 의 getStream 확장으로 파일을 엶.
 */
final class VoiceSoundInstance extends AbstractTickableSoundInstance {
    private static final Logger LOG = LogUtils.getLogger();

    private final Entity entity;
    private final VoicePack.Entry entry;
    private final int range;
    @Nullable private final String subtitle;

    VoiceSoundInstance(Entity entity, VoicePack.Entry entry, SoundSource source, float volume, float pitch, int range, @Nullable String subtitle) {
        super(SoundEvent.createVariableRangeEvent(location(entry.id())), source, SoundInstance.createUnseededRandom());
        this.entity = entity;
        this.entry = entry;
        this.range = Math.max(1, range);
        this.subtitle = subtitle;
        this.volume = volume;
        this.pitch = pitch;
        this.looping = false;
        this.delay = 0;
        this.relative = false;
        this.attenuation = SoundInstance.Attenuation.LINEAR;
        follow();
    }

    static ResourceLocation location(String voiceId) {
        String p = voiceId.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9_./-]", "_");
        return ResourceLocation.fromNamespaceAndPath("encroach", "voice/" + p);
    }

    @Override
    public WeighedSoundEvents resolve(SoundManager manager) {
        // 스트리밍(파일을 조금씩 읽음) · 감쇠 거리 = 서버가 보낸 거리
        this.sound = new Sound(this.location, ConstantFloat.of(1.0F), ConstantFloat.of(1.0F), 1, Sound.Type.FILE, true, false, range);
        return new WeighedSoundEvents(this.location, subtitle);   // 자막 키 = 자막 글자(번역이 없으면 글자가 그대로 보임)
    }

    @Override
    public CompletableFuture<AudioStream> getStream(SoundBufferLibrary soundBuffers, Sound sound, boolean looping) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return VoiceStreams.open(entry);
            } catch (Exception ex) {
                LOG.warn("[encroach voice] 음성 파일을 열지 못함: {} ({})", entry.file(), ex.toString());
                return new VoiceStreams.Silent();
            }
        }, Util.backgroundExecutor());
    }

    @Override
    public void tick() {
        if (!entity.isRemoved()) follow();   // 엔티티가 사라지면 마지막 자리에서 끝까지 재생
    }

    private void follow() {
        this.x = entity.getX();
        this.y = entity.getEyeY();
        this.z = entity.getZ();
    }

    @Override
    public boolean canStartSilent() { return true; }
}
