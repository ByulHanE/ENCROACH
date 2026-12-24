package com.example.encroach.ai.feed;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * 서버 → 클라이언트: "이 감염체의 먹기 단계가 바뀜". 동작은 클라이언트가 단계 · 경과 틱으로 직접 그림.
 *
 * @param phase   0 없음 · 1 꿇어앉기(EAT_IN) · 2 먹기(EAT, 반복) · 3 고개 들기(LOOK) · 4 일어서기(EAT_OUT)
 * @param elapsed 그 단계가 시작된 뒤 지난 틱(나중에 보이기 시작한 플레이어도 동작을 맞추려고)
 */
public record FeedPayload(int entityId, int phase, int elapsed) implements CustomPacketPayload {
    public static final Type<FeedPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("encroach", "corpse_feed"));
    public static final StreamCodec<ByteBuf, FeedPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, FeedPayload::entityId,
            ByteBufCodecs.VAR_INT, FeedPayload::phase,
            ByteBufCodecs.VAR_INT, FeedPayload::elapsed,
            FeedPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
