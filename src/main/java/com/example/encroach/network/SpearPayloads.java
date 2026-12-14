package com.example.encroach.network;

import com.example.encroach.EncroachMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** 나무 창 던지기 (요구 #305): 클라가 오른쪽을 놓으면 누른 틱을 서버에 보냄 */
public final class SpearPayloads {
    private SpearPayloads() {}

    public record Throw(int charge) implements CustomPacketPayload {
        public static final Type<Throw> TYPE = new Type<>(EncroachMod.id("spear_throw"));
        public static final StreamCodec<ByteBuf, Throw> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Throw::charge, Throw::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }
}
