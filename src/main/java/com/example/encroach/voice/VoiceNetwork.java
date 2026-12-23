package com.example.encroach.voice;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.function.Consumer;

/** 음성 패킷 등록. 클라이언트 처리기는 클라이언트 쪽이 넣음(서버에서 클라이언트 클래스를 읽지 않게). */
public final class VoiceNetwork {
    static volatile Consumer<VoicePayload> clientHandler = p -> {};

    private VoiceNetwork() {}

    public static void setClientHandler(Consumer<VoicePayload> h) { clientHandler = h; }

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(VoicePayload.TYPE, VoicePayload.STREAM_CODEC, VoiceNetwork::handle);   // 기본: 메인 스레드에서 처리
    }

    private static void handle(VoicePayload payload, IPayloadContext context) {
        clientHandler.accept(payload);
    }
}
