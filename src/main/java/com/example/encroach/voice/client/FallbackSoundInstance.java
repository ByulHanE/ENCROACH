package com.example.encroach.voice.client;

import net.minecraft.client.resources.sounds.EntityBoundSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/** 팩에 음성이 없을 때 대신 내는 기본 소리 — 자막만 우리 것(화자: 상황 이름)으로 바꿈. */
final class FallbackSoundInstance extends EntityBoundSoundInstance {
    @Nullable private final String subtitle;

    FallbackSoundInstance(SoundEvent event, SoundSource source, float volume, Entity entity, long seed, @Nullable String subtitle) {
        super(event, source, volume, 1.0F, entity, seed);
        this.subtitle = subtitle;
    }

    @Override
    public WeighedSoundEvents resolve(SoundManager manager) {
        WeighedSoundEvents w = super.resolve(manager);
        if (w == null || subtitle == null) return w;
        return new WeighedSoundEvents(this.location, subtitle);
    }
}
