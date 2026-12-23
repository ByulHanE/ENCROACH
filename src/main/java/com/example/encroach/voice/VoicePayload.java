package com.example.encroach.voice;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** 서버 → 클라이언트: "이 엔티티가 이 음성 ID 를 말함". 소리 데이터는 보내지 않음(각자 자기 외부 팩에서 찾음). */
public record VoicePayload(int entityId, String speaker, String situation, String voiceId, float range) implements CustomPacketPayload {
    public static final Type<VoicePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(EncroachVoice.MODID, "voice"));
    public static final StreamCodec<ByteBuf, VoicePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, VoicePayload::entityId,
            ByteBufCodecs.STRING_UTF8, VoicePayload::speaker,
            ByteBufCodecs.STRING_UTF8, VoicePayload::situation,
            ByteBufCodecs.STRING_UTF8, VoicePayload::voiceId,
            ByteBufCodecs.FLOAT, VoicePayload::range,
            VoicePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
