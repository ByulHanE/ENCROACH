package com.example.encroach.network;

import com.example.encroach.EncroachMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** 재블린 잠금 (요구 #263): 클라가 대상을 잠그거나 놓치면 서버에 알림 (targetId −1 = 풀림) */
public final class JavelinPayloads {
    private JavelinPayloads() {}

    public record Lock(int targetId) implements CustomPacketPayload {
        public static final Type<Lock> TYPE = new Type<>(EncroachMod.id("javelin_lock"));
        public static final StreamCodec<ByteBuf, Lock> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Lock::targetId, Lock::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }
}
